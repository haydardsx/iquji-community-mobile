"""检查双语页面、UI 组件库与基础模块侧栏结构、iPhone 17 手机视图预览与链接完整性。"""
from html.parser import HTMLParser
import argparse
from pathlib import Path
import re
import tomllib
from urllib.parse import unquote, urljoin, urlsplit
from xml.etree import ElementTree
from changelog import page_content
from guides import generated

SITE = Path(__file__).resolve().parent
DIST = SITE / "dist"
ORIGIN = "https://community-mobile.iquji.com"


class Page(HTMLParser):
    def __init__(self):
        super().__init__()
        self.links = []
        self.anchors = set()
        self.frames = []
        self.examples = set()
        self.canonical = []
        self.description = ""
        self.text = []

    def handle_starttag(self, tag, attrs):
        attrs = dict(attrs)
        if attrs.get("id"):
            self.anchors.add(attrs["id"])
        if tag == "a" and attrs.get("name"):
            self.anchors.add(attrs["name"])
        if tag in ("a", "link") and attrs.get("href"):
            self.links.append(attrs["href"])
        if attrs.get("src"):
            self.links.append(attrs["src"])
        if tag == "iframe" and attrs.get("src"):
            self.frames.append(attrs["src"])
        if attrs.get("data-example"):
            self.examples.add(attrs["data-example"])
        if tag == "link" and attrs.get("rel") == "canonical":
            self.canonical.append(attrs.get("href"))
        if tag == "meta" and attrs.get("name") == "description":
            self.description = attrs.get("content", "")

    def handle_data(self, data):
        self.text.append(data)


def page_file(route):
    path = DIST / unquote(route).lstrip("/")
    if path.is_dir():
        return path / "index.html"
    return path if path.suffix else path.with_suffix(".html")


def normalized(route):
    return route.removesuffix(".html").removesuffix("/index").rstrip("/") or "/"


def catalog_component_ids():
    source = (SITE / "src/catalog.ts").read_text()
    start = source.index("MOBILE_COMPONENTS")
    return re.findall(r"\{\s*id:\s*'([^']+)'", source[start:])


def read_pages():
    pages = {}
    for path in DIST.rglob("*.html"):
        page = Page()
        page.feed(path.read_text())
        pages[path] = page
    for path, page in pages.items():
        route = "/" + path.relative_to(DIST).as_posix()
        for href in page.links:
            url = urlsplit(urljoin(ORIGIN + route, href))
            if url.netloc != urlsplit(ORIGIN).netloc:
                continue
            target = page_file(url.path)
            assert target.is_file(), (route, href)
            if url.fragment and target in pages:
                assert unquote(url.fragment) in pages[target].anchors, (route, href)
    return pages


def assert_page_meta(route, pages, indexed):
    page = pages[page_file(route)]
    assert len(page.canonical) == 1 and page.canonical[0].startswith(ORIGIN + "/"), route
    assert normalized(urlsplit(page.canonical[0]).path) == route, page.canonical
    assert route in indexed and page.description, route
    return page


def main():
    sitemap = ElementTree.parse(DIST / "sitemap.xml")
    indexed = {normalized(urlsplit(loc.text).path) for loc in sitemap.findall(".//{*}loc")}
    names = (SITE.parent / "gradle/public-modules.txt").read_text().splitlines()
    version = tomllib.loads((SITE.parent / "gradle/libs.versions.toml").read_text())["versions"]["mobile"]
    modules = {}
    for name in names:
        name = name.strip()
        if not name:
            continue
        is_ui_root = name == "iquji-community-mobile-component"
        slug = "ui" if is_ui_root else f"ui/{name}"
        modules[slug] = f"com.iquji.mobile.community.component:{name}:{version}"
    assert (DIST / "CNAME").read_text().strip() == urlsplit(ORIGIN).hostname
    assert (DIST / "favicon.svg").is_file(), "missing favicon.svg"
    showcase = DIST / "showcase"
    assert (showcase / "index.html").is_file() and (showcase / "showcase.js").is_file()
    assert (showcase / "noto-sans-sc.otf").is_file(), "missing bundled CJK showcase font"
    font_license = SITE / "showcase/src/wasmJsMain/resources/noto-sans-sc.LICENSE.txt"
    assert (showcase / "noto-sans-sc.LICENSE.txt").read_bytes() == font_license.read_bytes(), "missing or changed bundled font license"
    assert any(showcase.glob("*.wasm")), "missing Compose Wasm bundle"
    expected_components = catalog_component_ids()
    assert len(expected_components) >= 40, f"unexpected component count: {len(expected_components)}"
    for source, content in generated(SITE.parent):
        assert source.read_text() == content, f"stale generated source: {source.name}"
        if source.name == "design.json":
            assert (DIST / source.name).read_text() == content, "stale design.json"
    registry = (SITE / "showcase/src/wasmJsMain/kotlin/Main.kt").read_text()
    examples = dict(re.findall(r'"example-([a-z-]+)" -> (\w+)\(', registry))
    assert len(examples) >= 9, "missing screen examples"
    pages = read_pages()
    for locale in ("", "/zh"):
        lang = "zh" if locale else "en"
        assert (SITE / f"docs/{lang}/changelog.md").read_text() == page_content(SITE.parent, lang), "stale changelog page"
        changelog = assert_page_meta(normalized(f"{locale}/changelog"), pages, indexed)
        released = re.findall(r"^## \[(\d+\.\d+\.\d+)\]", page_content(SITE.parent, lang), re.M)
        assert released and all(version in "".join(changelog.text) for version in released), "missing release notes"
        home = assert_page_meta(normalized(locale or "/"), pages, indexed)
        assert any(f"/showcase/index.html?lang={lang}&component=hero" in f for f in home.frames), locale

        for slug in ("guide", "styles", "reference", "examples"):
            assert_page_meta(f"{locale}/{slug}", pages, indexed)
        sources = {page.stem for page in (SITE / "docs" / lang / "examples").glob("*.mdx")} - {"index"}
        assert sources == set(examples), (lang, sources ^ set(examples))
        for slug, composable in examples.items():
            page = assert_page_meta(f"{locale}/examples/{slug}", pages, indexed)
            assert f"example-{slug}" in page.examples and f"fun {composable}(" in "".join(page.text), slug
            assert any(f"/showcase/index.html?lang={lang}&component=example-{slug}" in f for f in page.frames), slug

        for slug, coord in modules.items():
            route = normalized(f"{locale}/{slug}")
            page = assert_page_meta(route, pages, indexed)
            assert coord in "".join(page.text), route

        for comp_id in expected_components:
            route = normalized(f"{locale}/ui/{comp_id}")
            page = assert_page_meta(route, pages, indexed)
            assert comp_id in page.examples, (route, comp_id)
            assert any(f"/showcase/index.html?lang={lang}&component={comp_id}" in f for f in page.frames), route
    print(f"Verified {len(indexed)} indexed bilingual pages with {len(expected_components)} component previews and {len(examples)} screen examples per language.")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--site", type=Path, default=SITE)
    arguments = parser.parse_args()
    SITE = arguments.site.resolve()
    DIST = SITE / "dist"
    main()
