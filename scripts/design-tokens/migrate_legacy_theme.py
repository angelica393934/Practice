#!/usr/bin/env python3
"""
Migrate Kotlin code from the legacy theme API to the Figma semantic tokens.

    Bsb.Font.text6                    -> Bsb.Font.BodyS.Bold
    Bsb.Color.baseColor.gray950       -> Bsb.Color.Text.Neutral950   (role picked from the call site)
    val colors = Bsb.Color.baseColor  -> removed, `colors.gray950` inlined as above

Usage (from the repo root):
    python scripts/design-tokens/migrate_legacy_theme.py                 # dry run over every module
    python scripts/design-tokens/migrate_legacy_theme.py --apply         # rewrite files
    python scripts/design-tokens/migrate_legacy_theme.py --apply path/to/File.kt other/module/

Color roles are inferred from the argument and enclosing call:
    Text(color=), SpanStyle, textColor/contentColor/label/placeholder/cursor -> Text
    Icon(tint=), *tint*, *icon*                                            -> Icons
    background(), Surface/Card color, container/bg/track/thumb             -> BG (or State for success/danger fills)
    border(), BorderStroke, dividers, *border*/*stroke*/*outline*          -> Border
If the semantic group has no token with the same hex, it falls back to Bsb.Color.Primitive.* (pixel-identical).
Anything it cannot classify is left untouched and listed under UNKNOWN: fix those by hand (they will not compile).
Always review the diff: the role is a heuristic, the hex value is guaranteed identical.

See agents/skills/core/design_tokens_migration.md.
"""
import argparse, collections, glob, os, re, sys

REPO_ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
TOKENS = os.path.join(REPO_ROOT, "coreUi/src/main/java/com/bsb/newmobile/coreui/theme/tokens")

FONT_MAP = {
    "text1": "BodyM.Regular", "text2": "BodyM.Medium", "text3": "BodyM.Bold",
    "text4": "BodyS.Regular", "text5": "BodyS.Medium", "text6": "BodyS.Bold", "button2": "BodyS.Bold",
    "caption1": "BodyXS.Regular", "caption2": "BodyXS.Medium", "caption3": "BodyXS.Bold",
    "button1": "BodyXS.Bold", "button3": "BodyXS.Bold",
    "text7": "BodyXXS.Medium", "text8": "BodyXXS.Bold",
    "heading1": "Heading6.Bold", "heading2": "BodyXL.Bold", "heading3": "BodyM.Bold",
}
FONT_PAT = re.compile(r"Bsb\.Font\.(%s)\b" % "|".join(FONT_MAP))

# ---- token tables (parsed from the generated Kotlin so they never drift) ----
prim = {m.group(1): m.group(2) for m in re.finditer(
    r"val (\w+) = Color\(0x(\w{8})\)", open(os.path.join(TOKENS, "PrimitiveTokens.kt"), encoding="utf-8").read())}
groups = collections.OrderedDict(); _cur = None
for _line in open(os.path.join(TOKENS, "ColorTokens.kt"), encoding="utf-8"):
    _m = re.match(r"data class (\w+)Colors", _line)
    if _m:
        _cur = _m.group(1); groups[_cur] = []; continue
    _m = re.match(r"\s+val (\w+): Color = (?:BsbPrimitive\.(\w+)|Color\(0x(\w{8})\))", _line)
    if _m and _cur:
        groups[_cur].append((_m.group(1), prim[_m.group(2)] if _m.group(2) else _m.group(3)))
GROUP_ACCESSOR = {"Bg": "BG", "Text": "Text", "Icons": "Icons", "Border": "Border", "State": "State"}

LEGACY = {
    "white": ("BaseFff", "gray"), "strokeGray": ("Neutral100", "gray"),
    "primary1": ("LegacyPrimary1", "brand"), "primary2": ("Brand500", "brand"), "primary3": ("LegacyPrimary3", "brand"),
    "primary5": ("LegacyPrimary5", "brand"), "primary6": ("Brand200", "brand"), "primary7": ("Brand100", "brand"),
    "primary8": ("Brand50", "brand"), "lightOrange": ("LegacyLightOrange", "orange"),
    "eerieBlack": ("LegacyBlack1A", "gray"), "neutralDarkGray": ("LegacyGray4D", "gray"),
    "tertiaryl3": ("LegacyGray666", "gray"), "boldGrey": ("LegacyGray666", "gray"),
    "sparklingSilver": ("LegacySparklingSilver", "gray"),
}


def old_to_prim(old):
    m = re.match(r"(gray|red|green|orange)(\d+)$", old)
    if m:
        fam = {"gray": "Neutral", "red": "Red", "green": "Green", "orange": "Secondary"}[m.group(1)]
        return fam + m.group(2), m.group(1)
    return LEGACY[old]


FAMILY_PREFIX = {"gray": ("Neutral", "Light", "Dark", "Others"), "brand": ("Brand",), "red": ("Danger",),
                 "green": ("Success",), "orange": ("Secondary", "Warning")}


def semantic(role, old):
    pname, fam = old_to_prim(old)
    if role != "Primitive":
        for g in [role] + (["State"] if role == "Bg" else []):
            for name, h in groups[g]:
                if h == prim[pname] and name.startswith(FAMILY_PREFIX[fam]):
                    return "Bsb.Color.%s.%s" % (GROUP_ACCESSOR[g], name), True
    return "Bsb.Color.Primitive.%s" % pname, False


TEXT_CALLS = {"Text", "TextStyle", "SpanStyle", "copy", "BasicText", "ClickableText", "withStyle"}
BORDER_CALLS = {"border", "BorderStroke", "HorizontalDivider", "VerticalDivider", "Divider", "drawLine"}
BG_CALLS = {"background", "Surface", "Card", "cardColors", "drawRect", "drawRoundRect", "drawCircle",
            "CircularProgressIndicator", "LinearProgressIndicator"}


def classify(s, idx):
    lineprefix = s[s.rfind("\n", 0, idx) + 1:idx]
    am = re.search(r"(\w+)\s*(?::\s*[\w.?]+\s*)?=\s*(?:if\s*\(.*\)\s*)?(?:.*\belse\s+)?$", lineprefix)
    arg = am.group(1) if am else ""
    depth, j, call = 0, idx - 1, ""
    while j >= 0:
        c = s[j]
        if c == ")":
            depth += 1
        elif c == "(":
            if depth == 0:
                cm = re.search(r"([\w.]+)\s*$", s[:j]); call = cm.group(1) if cm else ""; break
            depth -= 1
        elif c == "{" and depth == 0:
            break
        j -= 1
    if not arg or (arg == "color" and not call) or arg == "else":
        here = s[s.rfind("\n", 0, idx) + 1:s.find("\n", idx)]
        prev = s[:s.rfind("\n", 0, idx)].split("\n")[-12:]
        for l in reversed(prev + [here]):
            cm = re.match(r"\s*([A-Z]\w*)\(\s*$", l)
            if cm and arg == "color":
                call = cm.group(1); break
            vm = re.search(r"(?:val\s+)?(\(?[\w, ]+\)?)\s*=\s*(?:[\w.]+\s*\?:\s*)?(?:when|if|remember)\b", l)
            if vm:
                names = [n.strip() for n in vm.group(1).strip("()").split(",")]
                if len(names) == 2:
                    arg = names[1] if " to " in here[:idx - (s.rfind("\n", 0, idx) + 1)] else names[0]
                else:
                    arg = names[0].replace("val ", "")
                if arg == "color":
                    arg = ""
                if arg:
                    break
    a, last = arg.lower(), call.split(".")[-1]
    if last == "Shadow": return "Primitive"
    if any(k in a for k in ("bg", "background", "targetvalue", "activecolor", "basecolor")): return "Bg"
    if a in ("accent", "underlinecolor"): return "Border"
    if "arrow" in a: return "Icons"
    if any(k in a for k in ("value", "foreground", "amount", "highlighted")): return "Text"
    if "tint" in a or "icon" in a or last == "Icon": return "Icons"
    if any(k in a for k in ("border", "stroke", "divider", "outline")) or last in BORDER_CALLS: return "Border"
    if any(k in a for k in ("container", "surface", "track", "indicator", "thumb", "progress")) or last in BG_CALLS: return "Bg"
    if any(k in a for k in ("text", "content", "label", "title", "desc", "hint", "placeholder", "font", "cursor")) \
            or last in TEXT_CALLS: return "Text"
    return None


OLD = r"(white|lightOrange|strokeGray|primary\d|gray\d+|green\d+|orange\d+|red\d+|tertiaryl3|sparklingSilver|neutralDarkGray|eerieBlack|boldGrey)\b"
PAT = re.compile(r"Bsb\.Color\.baseColor\." + OLD)
PAT_ALIAS = re.compile(r"(?:Bsb\.Color\.baseColor|(?<![\w.])colors)\." + OLD)
ALIAS_LINE = re.compile(r"^[ \t]*val colors = Bsb\.Color\.baseColor[ \t]*\r?\n", re.M)
REMEMBER_KEY = re.compile(r"remember\([^)]*\bcolors\b")


def iter_files(paths):
    for p in paths or [REPO_ROOT]:
        p = os.path.abspath(p)
        if os.path.isfile(p):
            yield p
        else:
            yield from sorted(glob.glob(os.path.join(p, "**", "*.kt"), recursive=True))


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--apply", action="store_true", help="rewrite files (default: dry run)")
    ap.add_argument("paths", nargs="*", help="files or folders (default: whole repo)")
    args = ap.parse_args()

    stats, unknown, fallbacks, warnings = collections.Counter(), [], [], []
    for f in iter_files(args.paths):
        if os.sep + "build" + os.sep in f:
            continue
        raw = open(f, "rb").read().decode("utf-8")
        try:
            rel = os.path.relpath(f, REPO_ROOT).replace("\\", "/")
        except ValueError:  # different drive on Windows
            rel = f.replace("\\", "/")
        s, n = FONT_PAT.subn(lambda m: "Bsb.Font." + FONT_MAP[m.group(1)], raw)
        stats["Font"] += n
        has_alias = bool(ALIAS_LINE.search(s))
        if has_alias and REMEMBER_KEY.search(s):
            warnings.append("%s: `colors` is a remember() key; hoist the token into a local val first" % rel)
        out, last, file_unknown = [], 0, 0
        lines = s.splitlines()
        for m in (PAT_ALIAS if has_alias else PAT).finditer(s):
            old = m.group(1); line = s.count("\n", 0, m.start()) + 1
            role = classify(s, m.start())
            if role is None:
                unknown.append("%s:%d  %s  | %s" % (rel, line, old, lines[line - 1].strip())); file_unknown += 1
                continue
            new, ok = semantic(role, old)
            stats[role] += 1
            if not ok:
                fallbacks.append("%s:%d  %s -> %s (no %s token with that hex)" % (rel, line, old, new, role))
            out.append(s[last:m.start()]); out.append(new); last = m.end()
        out.append(s[last:])
        res = "".join(out)
        if has_alias and not file_unknown:
            res = ALIAS_LINE.sub("", res)
        if args.apply and res != raw:
            open(f, "wb").write(res.encode("utf-8"))

    print("%s: %s" % ("applied" if args.apply else "dry run", dict(stats)))
    print("\nUNKNOWN - fix by hand (%d):" % len(unknown)); print("\n".join(unknown) or "  none")
    print("\nPRIMITIVE FALLBACKS - consider asking design for a token (%d):" % len(fallbacks))
    print("\n".join(fallbacks) or "  none")
    if warnings:
        print("\nWARNINGS:"); print("\n".join(warnings))
    sys.exit(1 if unknown else 0)


if __name__ == "__main__":
    main()
