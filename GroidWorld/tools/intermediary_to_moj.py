#!/usr/bin/env python3
"""Renames Fabric intermediary names (class_1297, method_5643, field_6002) in decompiled Fabric sources to Mojang's names, so a Fabric mod can be ported
to Forge like any other decompiled mod (tools/port_mebahel.py). Intermediary method and field names are unique across the game, so a token-for-token
replacement is exact.

    python tools/intermediary_to_moj.py --build <intermediary mappings.tiny> <client_mappings.txt> <out.tsv>     (once)
    python tools/intermediary_to_moj.py <out.tsv> <source dir>                                                     (rewrites .java in place)

mappings.tiny is inside intermediary-1.20.1.jar (net/fabricmc/intermediary); client_mappings.txt is ForgeGradle's (caches/forge_gradle/minecraft_repo/versions/1.20.1).
"""
import os
import re
import sys

PRIM = {'void': 'V', 'boolean': 'Z', 'byte': 'B', 'char': 'C', 'short': 'S', 'int': 'I', 'long': 'J', 'float': 'F', 'double': 'D'}


def _proguard(path):
    """named class -> official class; (official owner, official member, official desc-or-None) -> named member."""
    cls, members, cur = {}, [], None
    for line in open(path, encoding='utf-8'):
        if line.startswith('#') or not line.strip():
            continue
        if not line.startswith(' '):
            named, off = line.rstrip(':\n').split(' -> ')
            cls[named] = off
            cur = (named, off)
            continue
        left, off_name = line.strip().split(' -> ')
        left = re.sub(r'^\d+:\d+:', '', left)
        members.append((cur, left, off_name))
    return cls, members


def _desc(t, n2o):
    arr = ''
    while t.endswith('[]'):
        arr += '['
        t = t[:-2]
    if t in PRIM:
        return arr + PRIM[t]
    return arr + 'L' + n2o.get(t, t).replace('.', '/') + ';'


def build(tiny, client, out):
    n2o, members = _proguard(client)
    o2n = {o: n for n, o in n2o.items()}
    meth, fld = {}, {}
    for (named_cls, off_cls), left, off_name in members:
        if '(' in left:
            ret, rest = left.split(' ', 1)
            name, args = rest.split('(', 1)
            args = args.rstrip(')')
            d = '(' + ''.join(_desc(a, n2o) for a in args.split(',') if a) + ')' + _desc(ret, n2o)
            meth[(off_cls, off_name, d)] = name
        else:
            name = left.split(' ', 1)[1]
            fld[(off_cls, off_name)] = name
    rows = []
    for line in open(tiny, encoding='utf-8'):
        p = line.rstrip('\n').split('\t')
        if p[0] == 'CLASS':
            n = o2n.get(p[1].replace('/', '.'))
            if n:
                rows.append(('C', p[2].split('/')[-1].split('$')[-1], n.split('.')[-1].split('$')[-1], n))
        elif p[0] == 'METHOD':
            n = meth.get((p[1].replace('/', '.'), p[3], p[2]))
            if n and p[4].startswith('method_'):
                rows.append(('M', p[4], n, ''))
        elif p[0] == 'FIELD':
            n = fld.get((p[1].replace('/', '.'), p[3]))
            if n and p[4].startswith('field_'):
                rows.append(('F', p[4], n, ''))
    # full intermediary class paths for imports
    full = {}
    for line in open(tiny, encoding='utf-8'):
        p = line.rstrip('\n').split('\t')
        if p[0] == 'CLASS' and p[1].replace('/', '.') in o2n:
            full[p[2]] = o2n[p[1].replace('/', '.')]
    with open(out, 'w', encoding='utf-8') as f:
        for r in rows:
            f.write('\t'.join(r) + '\n')
        for k, v in full.items():
            f.write('P\t' + k.replace('/', '.') + '\t' + v + '\t\n')
    print(f'{len(rows)} names, {len(full)} class paths -> {out}')


def apply(tsv, root):
    simple, paths = {}, {}
    for line in open(tsv, encoding='utf-8'):
        k, a, b, c = line.rstrip('\n').split('\t')
        if k == 'P':
            paths[a] = b
        else:
            simple[a] = b
    # fully qualified first: net.minecraft.class_1297$class_123 -> named (with $ as .)
    path_re = re.compile(r'net\.minecraft\.(class_\d+(?:\$class_\d+)*)')

    def qual(m):
        key = 'net.minecraft.' + m.group(1)
        v = paths.get(key)
        return v.replace('$', '.') if v else m.group(0)
    tok = re.compile(r'\b(class|method|field|comp)_\d+\b')
    n = 0
    for dp, _, fs in os.walk(root):
        for fn in fs:
            if not fn.endswith('.java'):
                continue
            p = os.path.join(dp, fn)
            s = open(p, encoding='utf-8').read()
            t = path_re.sub(qual, s)
            t = tok.sub(lambda m: simple.get(m.group(0), m.group(0)), t)
            if t != s:
                open(p, 'w', encoding='utf-8').write(t)
                n += 1
    print(f'{n} files renamed')


if __name__ == '__main__':
    if sys.argv[1] == '--build':
        build(*sys.argv[2:5])
    else:
        apply(sys.argv[1], sys.argv[2])
