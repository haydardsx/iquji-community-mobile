"""从原生令牌、组件目录和唯一规范生成双语站点资料。"""
import json
import re
import tomllib


def generated(root):
    site = root / "site"
    theme = root / "modules/ui/theme/src/commonMain/kotlin/com/iquji/mobile/community/component/theme"
    source = (theme / "IqujiThemePreset.kt").read_text()
    names = dict(re.findall(r'^    (\w+)\("([a-z0-9-]+)"\)', source, re.M))
    colors = {}
    for name, raw in re.findall(r'IqujiThemePreset\.(\w+) -> PresetPalette\(([^)]+)\)', (theme / "PresetColors.kt").read_text()):
        values = re.findall(r"0xFF([0-9A-F]{6})", raw)
        colors[names[name]] = dict(zip(("action", "paper", "ink", "night", "raised", "bright"),
                                       ["#" + value for value in values], strict=True))
    shape_rules = re.findall(r"IqujiThemePreset\.(\w+)\s+->\s+style\((\d+), (\d+),([^)]+)\)", source)
    assert len(shape_rules) == len(names), "missing preset shapes"
    for name, radius, panel, args in shape_rules:
        elevation = re.search(r"elevation = ([\d.]+)f", args)
        scale = float(elevation[1]) if elevation else 1.0
        shadow = 5 if scale == 0 and "offset =" in args else int(scale * 5 + 0.5)
        colors[names[name]].update(radius=int(radius), panelRadius=int(panel), shadow=shadow)
    catalog = (site / "src/catalog.ts").read_text().split("export const MOBILE_COMPONENTS:")[1]
    components = [{"id": slug, "symbol": symbol, "path": "/ui/" + slug}
                  for slug, symbol in re.findall(r"id: '([^']+)', symbol: '([^']+)'", catalog)]
    ids = list(names.values())
    labels = re.findall(r"id: '([^']+)'", (site / "src/theme/presets.ts").read_text())
    assert len(names) == 16 and labels == ids == list(colors), "preset mismatch"
    guides = (root / "UI.md").read_text().split("<!-- zh-CN -->")
    modules = (root / "gradle/public-modules.txt").read_text().split()
    version = tomllib.loads((root / "gradle/libs.versions.toml").read_text())["versions"]["mobile"]
    coordinates = ["com.iquji.mobile.community.component:" + module + ":" + version for module in modules]
    index = {"version": version, "artifacts": coordinates, "components": components, "presets": ids,
             "guidelines": ["/guide", "/zh/guide"], "tokens": "IqujiThemeTokens",
             "tokenGroups": ["colors", "typography", "spacing", "shapes", "style"],
             "defaults": {key: {"actionPrimary": c["action"], "lightCanvas": c["paper"], "darkCanvas": c["night"],
                                "controlRadiusDp": c["radius"], "panelRadiusDp": c["panelRadius"],
                                "shadowIntensity": c["shadow"]}
                          for key, c in colors.items()}}

    yield site / ".cache/preset-colors.json", json.dumps(colors, indent=2) + "\n"
    yield site / "docs/public/design.json", json.dumps(index, indent=2) + "\n"
    for lang, guide in zip(("en", "zh"), guides, strict=True):
        zh = lang == "zh"
        prefix = "/zh" if zh else ""
        directory = site / "docs" / lang
        assert re.findall(r"^- [^\n]+ `([a-z0-9-]+)`$", guide, re.M) == ids, "stale UI.md"
        description = "组件选择、主题约定与交互验收。" if zh else "Component selection, theme contract and interaction checks."
        yield directory / "guide.md", f"---\ndescription: {description}\n---\n\n{guide.strip()}\n"
        title = "风格与令牌" if zh else "Presets and tokens"
        intro = ("右上角可切换风格与明暗模式，调整材质、密度、圆角、阴影和主色。下表列出各风格默认值。"
                 if zh else "Adjust style, mode, material, density, radius, shadow and accent at the top right. The table lists preset defaults.")
        header = "枚举 | ID | 主操作 | 浅色背景 | 深色背景 | 控件圆角 | 阴影" if zh else "Enum | ID | Action | Light canvas | Dark canvas | Control radius | Shadow"
        rows = [f"| `{name}` | `{key}` | `{c['action']}` | `{c['paper']}` | `{c['night']}` | {c['radius']} dp | {c['shadow']}/10 |"
                for name, key in names.items() for c in [colors[key]]]
        yield directory / "styles.md", (
            f"---\ndescription: {intro}\n---\n\n# {title}\n\n{intro}\n\n"
            f"[IqujiThemePreset]({prefix}/ui/theme) · [IqujiThemeTokens]({prefix}/guide)\n\n"
            f"| {header} |\n| --- | --- | --- | --- | --- | --- | --- |\n" + "\n".join(rows) + "\n")
        title = "模块与平台" if zh else "Modules and platforms"
        intro = ("完整包包含下列五个基础模块。16 种风格来自 theme，只需引入一次。支持 Android 10（API 29）和 iOS 16，Wasm 仅用于预览。"
                 if zh else "The suite includes the five modules below. All 16 styles ship in theme. Supports Android 10 (API 29) and iOS 16 or later. Wasm is for previews only.")
        links = [f"- [`{coord}`]({prefix}/ui{'' if module.startswith('iquji-') else '/' + module})"
                 for module, coord in zip(modules, coordinates)]
        yield directory / "reference.md", (
            f"---\ndescription: {intro}\n---\n\n# {title}\n\n{intro}\n\n" +
            "\n".join(links) + "\n\n<a href='/design.json' download>design.json</a>\n")
