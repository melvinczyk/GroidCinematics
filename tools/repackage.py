#!/usr/bin/env python3
"""One-off package restructure (docs/RESTRUCTURE_STATUS.md). Moves Java packages/classes and rewrites every reference.

usage: python3 tools/repackage.py [--dry]
Whole packages map exactly (a subpackage has its own entry); single classes listed in CLASSES move on their own and get
the imports their old package-mates relied on. Run ./gradlew compileJava test afterwards.
"""
import os, re, subprocess, sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "src/main/java")
B = "com.groid.cinematics"

PACKAGES = {
    "lore.helvar.wisp": "wisp",
    "lore.helvar": "helvar",
    "lore.helvar.army": "helvar.army",
    "lore.helvar.clone": "helvar.clone",
    "lore.helvar.eye": "helvar.eye",
    "geckolib.host": "helvar.host",
    "geckolib.host.client": "helvar.host.client",
    "armor": "gear.armor", "armor.client": "gear.armor.client", "armor.power": "gear.armor.power", "armor.power.client": "gear.armor.power.client",
    "weapon": "gear.weapon", "weapon.client": "gear.weapon.client",
    "scene": "cinema.scene", "perform": "cinema.perform",
    "client": "cinema.client", "client.fx": "cinema.fx", "client.dev": "cinema.dev",
    "net": "core.net", "command": "core.command",
}
for mod in ["alexscaves", "azazel", "bark", "bfb", "cataclysm", "dnl", "eeeab", "hadean", "legendary", "mutantmonsters", "mutantmore", "roaring", "simplyswords"]:
    for d, _, fs in os.walk(os.path.join(SRC, "com/groid/cinematics", mod)):
        if any(f.endswith(".java") for f in fs):
            old = os.path.relpath(d, os.path.join(SRC, "com/groid/cinematics")).replace(os.sep, ".")
            PACKAGES[old] = "compat." + old

CLASSES = {  # old package . class -> new package
    **{"client." + c: "wisp.client" for c in ["WispRenderer", "WispClicks", "WispPhotoFx"]},
    **{"client." + c: "helvar.client" for c in ["HelvarBannerRender", "HelvarClient", "HelvarFxDraw", "HelvarLayers", "HelvarScale"]},
    **{"client." + c: "lore.client" for c in ["LoreQuotes", "LoreTooltips"]},
    **{"client." + c: "helvar.client" for c in ["CampSky", "ClerkFx", "DreamFx", "EyeFx", "FetchingFx", "HostReskins", "KeptFx", "KingStirFx",
                                                 "LedgerDawnFx", "PaleOmenFx", "SoulCloneRenderer", "SoulFxRenderer", "TreacherousCandleRenderer"]},
    "client.SealVeil": "compat.azazel.client",
}

def new_pkg_of(old_pkg, cls):
    return CLASSES.get(old_pkg + "." + cls) or PACKAGES.get(old_pkg, old_pkg)

def files(exts, dirs):
    for top in dirs:
        for d, _, fs in os.walk(os.path.join(ROOT, top)):
            if "/build" in d or "/run" in d: continue
            for f in fs:
                if os.path.splitext(f)[1] in exts: yield os.path.join(d, f)

# every class: old package -> simple names
java = list(files({".java"}, ["src/main/java"]))
where = {}  # path -> (old_pkg, cls)
for p in java:
    rel = os.path.relpath(p, os.path.join(SRC, "com/groid/cinematics"))
    where[p] = (os.path.dirname(rel).replace(os.sep, "."), os.path.splitext(os.path.basename(rel))[0])

# one regex: FQN class refs first (exact class), then exact packages (followed by .Upper, .*, ;, quote, space, paren)
cls_alt = "|".join(re.escape(k) for k in sorted(CLASSES, key=len, reverse=True))
pkg_alt = "|".join(re.escape(k) for k in sorted(PACKAGES, key=len, reverse=True))
rx_cls = re.compile(r"\b" + re.escape(B) + r"\.(" + cls_alt + r")\b")
rx_pkg = re.compile(r"\b" + re.escape(B) + r"\.(" + pkg_alt + r")(?=\.[A-Z*\"]|[;\"'\s)<>,]|$)", re.M)
# short names in comments ({@code lore.helvar.eye.Eye}, geckolib.host): only the unmistakable multi-part ones
SHORT = {k: v for k, v in PACKAGES.items() if k.startswith(("lore.helvar", "geckolib.host"))}
rx_short = re.compile(r"(?<![\w.])(" + "|".join(re.escape(k) for k in sorted(SHORT, key=len, reverse=True)) + r")(?=\.[A-Z]|[\s}),;]|$)", re.M)
rx_path = re.compile(r"com/groid/cinematics/(" + "|".join(re.escape(k.replace(".", "/")) for k in sorted(PACKAGES, key=len, reverse=True)) + r")(?=/[A-Z]|[\s)\"'`])")

def rewrite(text):
    text = rx_cls.sub(lambda m: f"{B}.{CLASSES[m.group(1)]}.{m.group(1).rsplit('.', 1)[1]}", text)
    text = rx_pkg.sub(lambda m: f"{B}.{PACKAGES[m.group(1)]}", text)
    text = rx_short.sub(lambda m: SHORT[m.group(1)], text)
    text = rx_path.sub(lambda m: "com/groid/cinematics/" + PACKAGES[m.group(1).replace("/", ".")].replace(".", "/"), text)
    return text

def add_imports(text, imports):
    imports = [i for i in imports if f"import {i};" not in text]
    if not imports: return text
    m = re.search(r"^package [^;]+;\n", text, re.M)
    return text[:m.end()] + "\n" + "".join(f"import {i};\n" for i in sorted(imports)) + text[m.end():]

dry = "--dry" in sys.argv
moved_simple = {}  # old_pkg -> {cls: new_pkg} for single-class moves
for k, v in CLASSES.items():
    op, c = k.rsplit(".", 1)
    moved_simple.setdefault(op, {})[c] = v

plan = []
for p, (op, c) in where.items():
    np = new_pkg_of(op, c)
    text = open(p, encoding="utf-8").read()
    new = rewrite(text)
    if np != op:
        new = re.sub(r"^package [^;]+;", f"package {B}.{np};", new, count=1, flags=re.M)
    extra = []
    # a class left behind that used a moved package-mate by simple name
    if op in moved_simple and (op + "." + c) not in CLASSES:
        for mc, mp in moved_simple[op].items():
            if re.search(r"\b" + mc + r"\b", text): extra.append(f"{B}.{mp}.{mc}")
    # a moved single class that used its old package-mates by simple name
    if (op + "." + c) in CLASSES:
        for p2, (op2, c2) in where.items():
            if op2 == op and c2 != c and re.search(r"\b" + c2 + r"\b", text):
                extra.append(f"{B}.{new_pkg_of(op2, c2)}.{c2}")
        extra = [e for e in extra if e.rsplit(".", 1)[0] != f"{B}.{np}"]
    new = add_imports(new, extra)
    dest = os.path.join(SRC, "com/groid/cinematics", *np.split("."), c + ".java")
    plan.append((p, dest, new))

others = list(files({".java", ".sh", ".txt", ".md", ".gradle", ".toml", ".py"}, ["src/test", "tools", "docs", "src/main/resources/META-INF"])) + [os.path.join(ROOT, "CLAUDE.md"), os.path.join(ROOT, "build.gradle")]
others = [o for o in others if not o.endswith("repackage.py")]
print(f"{sum(1 for p, d, _ in plan if p != d)} classes move; {len(others)} other files scanned")
if dry: sys.exit(0)

for p, dest, new in plan:
    if p != dest:
        os.makedirs(os.path.dirname(dest), exist_ok=True)
        subprocess.run(["git", "mv", p, dest], cwd=ROOT, check=True)
    open(dest, "w", encoding="utf-8").write(new)
for o in others:
    t = open(o, encoding="utf-8").read()
    n = rewrite(t)
    if n != t: open(o, "w", encoding="utf-8").write(n)
for d, _, fs in sorted(os.walk(SRC), reverse=True):  # drop emptied directories
    if not os.listdir(d): os.rmdir(d)
