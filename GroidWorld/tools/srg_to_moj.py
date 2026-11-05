#!/usr/bin/env python3
"""Maps 1.20.1 SRG member names (m_123_, f_123_) to Mojang's names, for remapping decompiled Forge mods (ports into added/<name>).

  python tools/srg_to_moj.py <out.json>        writes {"m_6075_": "tick", "f_19853_": "level", ...}
  python tools/srg_to_moj.py --apply <src dir>  rewrites every .java under it in place

Joins ForgeGradle's cached files (run a gradle build once so they exist): obf->srg (mcp_mappings.tsrg, tsrg2) and Mojang's client_mappings.txt (proguard)
on the obfuscated name and descriptor. Class names need nothing (Forge 1.20.1 mods already use Mojang's class names); parameters (p_123_) stay as they are.
"""
import json
import os
import re
import sys

V = os.path.expanduser('~/.gradle/caches/forge_gradle/minecraft_repo/versions/1.20.1/')
PRIM = {'int': 'I', 'long': 'J', 'float': 'F', 'double': 'D', 'boolean': 'Z', 'byte': 'B', 'short': 'S', 'char': 'C', 'void': 'V'}


def load_moj():
    """-> (mojclass -> obfclass, [(obfclass, mojname, obf name, obf desc or None for fields)])."""
    cls = {}
    raw = []
    cur = None
    for line in open(V + 'client_mappings.txt', encoding='utf8'):
        if line.startswith('#') or not line.strip():
            continue
        if not line.startswith(' '):
            moj, obf = line.strip().rstrip(':').split(' -> ')
            cls[moj] = obf
            cur = moj
        else:
            raw.append((cur, line.strip()))
    def desc_type(t):
        dims = t.count('[]')
        t = t.replace('[]', '')
        d = PRIM.get(t) or 'L' + cls.get(t, t).replace('.', '/') + ';'
        return '[' * dims + d
    out = []
    for c, s in raw:
        s = re.sub(r'^\d+:\d+:(?:\d+:\d+:)?', '', s)
        left, obf = s.split(' -> ')
        if '(' in left:
            ret, rest = left.split(' ', 1)
            name, args = rest.split('(', 1)
            args = args.rstrip(')')
            d = '(' + ''.join(desc_type(a) for a in args.split(',') if a) + ')' + desc_type(ret)
            out.append((cls[c], name, obf, d))
        else:
            _, name = left.split(' ')
            out.append((cls[c], name, obf, None))
    return cls, out


def load_srg():
    """-> {(obfclass, obf name, desc or None): srg name}."""
    m = {}
    cur = None
    for line in open(V + 'mcp_mappings.tsrg', encoding='utf8'):
        if not line.strip() or line.startswith('tsrg2'):
            continue
        if not line.startswith('\t'):
            cur = line.split()[0].replace('.', '/')
        elif line.startswith('\t\t'):
            continue
        else:
            p = line.strip().split(' ')
            if len(p) == 4 and p[1].startswith('('):      # name desc srg id
                m[(cur, p[0], p[1])] = p[2]
            elif len(p) == 3:                              # name srg id (field)
                m[(cur, p[0], None)] = p[1]
    return m


def build():
    _, moj = load_moj()
    srg = load_srg()
    res = {}
    for oc, name, obf, d in moj:
        s = srg.get((oc, obf, d))
        if s and re.match(r'[mf]_\d+_$', s) and name != s:
            res[s] = name
    return res


def apply(root, table):
    n = 0
    pat = re.compile(r'\b([mf]_\d+_)\b')
    for d, _, fs in os.walk(root):
        for f in fs:
            if f.endswith('.java'):
                p = os.path.join(d, f)
                t = open(p, encoding='utf8').read()
                u = pat.sub(lambda m: table.get(m.group(1), m.group(1)), t)
                if u != t:
                    open(p, 'w', encoding='utf8', newline='').write(u)
                    n += 1
    return n


if __name__ == '__main__':
    if sys.argv[1] == '--apply':
        t = build()
        print(apply(sys.argv[2], t), 'files remapped;', len(t), 'names known')
    else:
        t = build()
        json.dump(t, open(sys.argv[1], 'w'))
        print(len(t), 'names')
