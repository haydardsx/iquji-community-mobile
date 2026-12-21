"""从根目录发行记录生成站点页面，避免双份内容发生漂移。"""
from pathlib import Path


def page_content(root, language):
    filename = "CHANGELOG.md" if language == "en" else "CHANGELOG.zh-CN.md"
    description = ("Release notes, compatibility changes and distribution updates for Community Mobile."
                   if language == "en" else "Community Mobile 的发行说明、兼容性变化与分发更新。")
    content = (root / filename).read_text()
    content = content.replace("(CHANGELOG.zh-CN.md)", "(/zh/changelog)").replace("(CHANGELOG.md)", "(/changelog)")
    return f"---\ndescription: {description}\n---\n\n" + content


if __name__ == "__main__":
    root = Path(__file__).resolve().parents[1]
    for language in ("en", "zh"):
        (root / f"site/docs/{language}/changelog.md").write_text(page_content(root, language))
    from guides import generated
    for path, text in generated(root):
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(text)
