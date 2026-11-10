"""Rewrites SRG member names (m_123_, f_123_) in decompiled Forge 1.20.1 source to Mojang names, using the ForgeGradle cache's
tsrg2 (obf->srg) and client_mappings.txt (mojang->obf). Usage: python tools/srg_to_mojmap.py <dir of .java files> (in place)."""
import os, re, sys
V = os.path.expanduser("~/.gradle/caches/forge_gradle/minecraft_repo/versions/1.20.1/")
PRIM = {"void": "V", "int": "I", "long": "J", "float": "F", "double": "D", "boolean": "Z", "byte": "B", "short": "S", "char": "C"}

cls_m2o = {}
members = {}  # obfclass -> list of (kind, mojname, mojdesc_or_none, obfname)
cur = None
for line in open(V + "client_mappings.txt", encoding="utf-8"):
    if line.startswith("#"): continue
    if not line.startswith(" "):
        m = re.match(r"(\S+) -> (\S+):", line)
        cur = m.group(2); cls_m2o[m.group(1)] = cur; members[cur] = []
    else:
        s = line.strip()
        m = re.match(r"(?:\d+:\d+:)?(\S+) (\w+|<init>)\((.*)\) -> (\S+)", s)
        if m: members[cur].append(("m", m.group(2), (m.group(1), m.group(3)), m.group(4))); continue
        m = re.match(r"(\S+) (\w+) -> (\S+)", s)
        if m: members[cur].append(("f", m.group(2), None, m.group(3)))

def odesc(t):
    arr = 0
    while t.endswith("[]"): arr += 1; t = t[:-2]
    d = PRIM.get(t) or "L" + cls_m2o.get(t, t).replace(".", "/") + ";"
    return "[" * arr + d

def mdesc(ret, params):
    return "(" + "".join(odesc(p) for p in params.split(",") if p) + ")" + odesc(ret)

lookup = {}  # (obfclass, kind, obfname, desc) -> mojname
fallback = {}
for oc, lst in members.items():
    for kind, name, extra, on in lst:
        d = mdesc(*extra) if kind == "m" else None
        lookup[(oc, kind, on, d)] = name

# obf desc -> remapped? tsrg desc uses obf class names already, same as odesc output
srg2moj = {}
oc = None
pend = None
for line in open(V + "mcp_mappings.tsrg", encoding="utf-8"):
    if line.startswith("tsrg2"): continue
    if not line.startswith("\t"):
        oc = line.split()[0]; continue
    if line.startswith("\t\t"): continue
    p = line.strip().split()
    if len(p) == 3 and p[1].startswith("f_"):
        n = lookup.get((oc, "f", p[0], None))
        if n: srg2moj[p[1]] = n
    elif len(p) == 4 and p[2].startswith("m_"):
        n = lookup.get((oc, "m", p[0], p[1]))
        if n: srg2moj[p[2]] = n
print(len(srg2moj), "mappings", file=sys.stderr)

pat = re.compile(r"\b([mf]_\d+_)")
miss = set()
def sub(m):
    n = srg2moj.get(m.group(1))
    if n is None: miss.add(m.group(1)); return m.group(1)
    return n
for root, _, files in os.walk(sys.argv[1]):
    for f in files:
        if f.endswith(".java"):
            p = os.path.join(root, f)
            t = open(p, encoding="utf-8").read()
            open(p, "w", encoding="utf-8").write(pat.sub(sub, t))
print("unmapped:", sorted(miss)[:50], len(miss), file=sys.stderr)
