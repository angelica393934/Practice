#!/usr/bin/env python3
"""
Generate Kotlin design tokens for :coreUi from a Figma variables export.

Usage:
    python scripts/design-tokens/generate_tokens.py "<path to exported *.tokens.json folder>"

Expected files in the folder (Figma "Export variables" output):
    Mode 1.tokens.json        primitives (Neutral, Gray, Red, Orange, Yellow, Green, Blue, Base)
    Default.tokens.json       project colors (Brand, Secondary)
    Light.tokens.json         semantic colors (BG, State, Text, Icons, Border, Etc, Interaction, Gradient Button)
    Sans Serif.tokens.json    typography sizes (Head H1..H6, Body Text XL..XXXS)
    "<Name> - <n>.tokens.json" corner radius modes (e.g. "Medium - 14.tokens.json")

Output (overwritten, deterministic):
    coreUi/src/main/java/com/bsb/newmobile/coreui/theme/tokens/PrimitiveTokens.kt
    coreUi/src/main/java/com/bsb/newmobile/coreui/theme/tokens/ColorTokens.kt
    coreUi/src/main/java/com/bsb/newmobile/coreui/theme/tokens/TypographyTokens.kt
    coreUi/src/main/java/com/bsb/newmobile/coreui/theme/tokens/RadiusTokens.kt

Standard library only.
"""
import glob
import json
import os
import re
import sys

REPO_ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
OUT_DIR = os.path.join(
    REPO_ROOT, "coreUi", "src", "main", "java", "com", "bsb", "newmobile", "coreui", "theme", "tokens"
)
PACKAGE = "com.bsb.newmobile.coreui.theme.tokens"

# Colors still used by the app that have no Figma token. Kept so the migration is pixel-identical;
# designers should either add a token or replace these. Name -> hex.
LEGACY_PRIMITIVES = {
    "LegacyPrimary1": "#0386CD",
    "LegacyPrimary3": "#31AFF0",
    "LegacyPrimary5": "#7DD2FC",
    "LegacyLightOrange": "#FE9041",
    "LegacyBlack1A": "#1A1A1A",
    "LegacyGray4D": "#4D4D4D",
    "LegacyGray666": "#666666",
    "LegacySparklingSilver": "#E3E8EF",
}

# Prefixes stripped from semantic token leaf names to keep accessors short.
STRIP_PREFIXES = {"Gradient Button": "Gr-btn-"}


def pascal(name: str) -> str:
    parts = re.split(r"[^A-Za-z0-9]+", name)
    out = "".join(p[:1].upper() + p[1:].lower() if p.isupper() and len(p) > 1 and not p.isdigit() else p[:1].upper() + p[1:] for p in parts if p)
    return out


def kotlin_ident(path_parts) -> str:
    ident = "".join(pascal(p) for p in path_parts)
    if ident[:1].isdigit():
        ident = "N" + ident
    return ident


def load(folder, name):
    with open(os.path.join(folder, name), encoding="utf-8") as f:
        return json.load(f)


def walk(node, path=()):
    """Yield (path_tuple, token_dict) for every leaf token, preserving file order."""
    for key, value in node.items():
        if key.startswith("$"):
            continue
        if isinstance(value, dict) and "$type" in value:
            yield path + (key,), value
        elif isinstance(value, dict):
            yield from walk(value, path + (key,))


def color_literal(hex_value: str, alpha: float = 1.0) -> str:
    h = hex_value.lstrip("#").upper()
    if len(h) == 8:  # RRGGBBAA
        h, a = h[:6], h[6:]
    else:
        a = "%02X" % round(alpha * 255)
    return "Color(0x%s%s)" % (a, h)


def token_hex(token):
    v = token["$value"]
    return v["hex"].upper(), float(v.get("alpha", 1))


def gen_primitives(folder):
    """Returns (kotlin_source, {figma alias name -> (ident, hex)})."""
    lookup = {}
    lines = []
    for fname, title in (("Mode 1.tokens.json", "Primitive"), ("Default.tokens.json", "Project Color")):
        lines.append("    // --- %s (%s) ---" % (title, fname))
        for path, tok in walk(load(folder, fname)):
            if tok["$type"] != "color":
                continue
            ident = kotlin_ident(path)
            hx, alpha = token_hex(tok)
            lookup["/".join(path)] = (ident, hx)
            lines.append("    val %s = %s" % (ident, color_literal(hx, alpha)))
    lines.append("")
    lines.append("    // --- Legacy (not in Figma; kept for pixel-identical migration, ask design for a token) ---")
    for ident, hx in LEGACY_PRIMITIVES.items():
        lines.append("    val %s = %s" % (ident, color_literal(hx)))

    src = (
        "package %s\n\n" % PACKAGE
        + "import androidx.compose.ui.graphics.Color\n\n"
        + '@Suppress("PropertyName", "MagicNumber")\n'
        + "object BsbPrimitive {\n"
        + "\n".join(lines)
        + "\n}\n"
    )
    return src, lookup


def gen_semantic(folder, primitives):
    data = load(folder, "Light.tokens.json")
    classes = []
    groups = []
    for group, node in data.items():
        if group.startswith("$"):
            continue
        cls = kotlin_ident([group]) + "Colors"
        props = []
        for path, tok in walk(node):
            if tok["$type"] != "color":
                continue
            leaf = list(path)
            prefix = STRIP_PREFIXES.get(group)
            if prefix and leaf[-1].startswith(prefix):
                leaf[-1] = leaf[-1][len(prefix):]
            ident = kotlin_ident(leaf)
            hx, alpha = token_hex(tok)
            alias = tok.get("$extensions", {}).get("com.figma.aliasData", {}).get("targetVariableName")
            if alias and alias in primitives and primitives[alias][1] == hx:
                value = "BsbPrimitive.%s" % primitives[alias][0]
            else:
                value = color_literal(hx, alpha)
            comment = " // %s%s" % ("/".join((group,) + path), (" -> " + alias) if alias else "")
            props.append("    val %s: Color = %s,%s" % (ident, value, comment))
        classes.append(
            "@Immutable\n@Suppress(\"PropertyName\")\ndata class %s(\n%s\n)\n" % (cls, "\n".join(props))
        )
        groups.append((kotlin_ident([group]), cls))

    src = (
        "package %s\n\n" % PACKAGE
        + "import androidx.compose.runtime.Immutable\n"
        + "import androidx.compose.ui.graphics.Color\n\n"
        + "\n".join(classes)
    )
    return src, groups


def gen_typography(folder):
    data = load(folder, "Sans Serif.tokens.json")
    lines = []
    family = data["Family"]["Body"]["$value"]
    lines.append('    const val FAMILY = "%s"' % family)
    for section, prefix in (("Head", "Heading"), ("Body Text", "Body")):
        for key, tok in data[section].items():
            if key.startswith("$"):
                continue
            name = key.replace("H", "") if section == "Head" else key.replace("Text ", "")
            lines.append("    val %s%s = %s.sp" % (prefix, name, tok["$value"]))
    return (
        "package %s\n\n" % PACKAGE
        + "import androidx.compose.ui.unit.sp\n\n"
        + '@Suppress("PropertyName", "MagicNumber")\n'
        + "object BsbTextSize {\n"
        + "\n".join(lines)
        + "\n}\n"
    )


def gen_radius(folder):
    entries = []
    for path in glob.glob(os.path.join(folder, "* - *.tokens.json")):
        data = json.load(open(path, encoding="utf-8"))
        if "Corner Radius" not in data:
            continue
        mode = data["$extensions"]["com.figma.modeName"]
        name = kotlin_ident([mode.split(" - ")[0]])
        entries.append((data["Corner Radius"]["$value"], name, mode))
    entries.sort()
    lines = ["    val %s = %s.dp // %s" % (n, v, m) for v, n, m in entries]
    return (
        "package %s\n\n" % PACKAGE
        + "import androidx.compose.ui.unit.dp\n\n"
        + '@Suppress("PropertyName", "MagicNumber")\n'
        + "object BsbRadius {\n"
        + "\n".join(lines)
        + "\n}\n"
    )


def write(name, content):
    os.makedirs(OUT_DIR, exist_ok=True)
    with open(os.path.join(OUT_DIR, name), "w", encoding="utf-8", newline="\n") as f:
        f.write(content)
    print("wrote", os.path.relpath(os.path.join(OUT_DIR, name), REPO_ROOT))


def main():
    if len(sys.argv) != 2:
        print(__doc__)
        sys.exit(1)
    folder = sys.argv[1]
    prim_src, prim_lookup = gen_primitives(folder)
    sem_src, groups = gen_semantic(folder, prim_lookup)
    write("PrimitiveTokens.kt", prim_src)
    write("ColorTokens.kt", sem_src)
    write("TypographyTokens.kt", gen_typography(folder))
    write("RadiusTokens.kt", gen_radius(folder))
    print("semantic groups:", ", ".join("%s=%s" % g for g in groups))


if __name__ == "__main__":
    main()
