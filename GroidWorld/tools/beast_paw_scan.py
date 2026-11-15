#!/usr/bin/env python3
"""Fore paws held high: every clip's paw heights over the ground (FK of the written clip, the root's position included).

    python tools/beast_paw_scan.py <beast>_anims [clip ...]

Reports, per clip, the highest fore paw (px over its rest ground) and the share of the clip a fore paw is over LIFT px while both hind paws
are on the ground (a body that stands but holds a fore leg up: owner, 2026-11-15 on Zinogre's g_trip and g_break_tail_tip).
"""
import importlib, json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beastrig as br  # noqa
import beast_range_audit as au  # noqa

LIFT, N = 12.0, 48


def paw_y(beast, leg, rots, car):
    M = beast.fk3(leg.bones[-1], rots, car)[leg.bones[-1]]
    p = getattr(leg, 'paw3', None) or beast.bones[leg.bones[-1]]['pivot']
    return br._apply(M, p)[1]


def scan(beast, clip):
    L = float(clip.get('animation_length', 1.0))
    bones = clip.get('bones', {})
    root = beast.root if hasattr(beast, 'root') else beast.chain(beast.legs[0].bones[0])[0]
    rest = {l.name: paw_y(beast, l, {}, None) for l in beast.legs}
    top, held = 0.0, 0
    for i in range(N + 1):
        t = L * i / N
        rots = au.rots_at(beast, bones, t)
        pos = au.sample(bones.get(root, {}).get('position'), t)
        car = {root: (0.0, pos[1], pos[2])}
        h = {l.name: paw_y(beast, l, rots, car) - rest[l.name] for l in beast.legs}
        fore = max(h[l.name] for l in beast.legs if l.end == 'fore')
        hind = max(h[l.name] for l in beast.legs if l.end == 'hind')
        top = max(top, fore)
        held += fore > LIFT and hind < 4
    return top, held / (N + 1)


if __name__ == '__main__':
    mod = importlib.import_module(sys.argv[1])
    A = json.load(open(mod.ANIM))['animations']
    names = sys.argv[2:] or [k for k in A if not k.endswith('_src')]
    rows = sorted(((scan(mod.N, A[n]), n) for n in names), key=lambda r: -r[0][1])
    for (top, held), n in rows:
        print('%-40s top %5.1f px  held %3.0f%%' % (n, top, 100 * held))
