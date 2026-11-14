#!/usr/bin/env python3
"""Geometry check for a mob of ours at rest (docs/MOB_ART.md rules 11, 13; pitfall 6).

    python tools/model_check.py <geo.json> [--ignore <bone,...>]

  floating   an added-looking cube (any cube) that touches no cube of its own bone, its parent chain or its children: a part in the air
  clipping   a cube that cuts into a cube of another limb (bones that move apart: arms, legs, head versus body), more than 0.3 deep on every axis
Rotated cubes and bones are taken by their unrotated boxes (a near check: look at the sheet for those). Bones named in --ignore (a hidden
state, like an ice block that is drawn only while encased) are skipped.
"""
import json, sys


def boxes(g):
    out = []
    for b in g['bones']:
        for c in b.get('cubes', []):
            o, s, inf = c['origin'], c['size'], c.get('inflate', 0)
            lo = [o[i] - inf for i in range(3)]
            hi = [o[i] + s[i] + inf for i in range(3)]
            out.append((b['name'], lo, hi))
    return out


def gap(a, b):
    """Largest separation along any axis (<= 0: they touch or overlap)."""
    return max(max(a[1][i] - b[2][i], b[1][i] - a[2][i]) for i in range(3))


def depth(a, b):
    """Overlap depth on the shallowest axis (> 0 only when they overlap on all three)."""
    return min(min(a[2][i], b[2][i]) - max(a[1][i], b[1][i]) for i in range(3))


def limb(bones, n):
    """The moving limb a bone belongs to: the first ancestor (or itself) that is an arm, leg or head; else 'body'."""
    while n:
        low = n.lower()
        for k in ('arm', 'leg', 'head'):
            if k in low:
                side = 'r' if ('right' in low or low.endswith('_r') or '_r_' in low) else 'l' if ('left' in low or low.endswith('_l') or '_l_' in low) else ''
                return k + side
        n = bones[n].get('parent')
    return 'body'


def family(bones, n):
    out, m = {n}, n
    while bones[m].get('parent'):
        m = bones[m]['parent']
        out.add(m)
    kids = [b for b in bones if n in family_up(bones, b)]
    return out | set(kids)


def family_up(bones, n):
    out = set()
    while n:
        out.add(n)
        n = bones[n].get('parent')
    return out


def check(path, ignore=()):
    g = json.load(open(path))['minecraft:geometry'][0]
    bones = {b['name']: b for b in g['bones']}
    bx = [b for b in boxes(g) if not any(i in family_up(bones, b[0]) for i in ignore)]
    floating, clipping = [], []
    for i, a in enumerate(bx):
        fam = family(bones, a[0])
        near = [b for j, b in enumerate(bx) if j != i and b[0] in fam]
        if near and min(gap(a, b) for b in near) > 0.1:
            floating.append((a[0], [round(x, 1) for x in a[1]], round(min(gap(a, b) for b in near), 2)))
        la = limb(bones, a[0])
        for b in bx[i + 1:]:
            lb = limb(bones, b[0])
            if la != lb and depth(a, b) > 0.3:
                clipping.append((a[0], la, b[0], lb, round(depth(a, b), 2)))
    return floating, clipping


if __name__ == '__main__':
    args = sys.argv[1:]
    ign = ()
    if '--ignore' in args:
        k = args.index('--ignore'); ign = tuple(args[k + 1].split(',')); del args[k:k + 2]
    fl, cl = check(args[0], ign)
    for f in fl:
        print('floating', *f)
    seen = set()
    for c in cl:
        key = (c[0], c[2])
        if key not in seen:
            seen.add(key)
            print('clipping', *c)
    print(f'{len(fl)} floating, {len(seen)} clipping pairs')
