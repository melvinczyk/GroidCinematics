#!/usr/bin/env python3
"""The full-range gate (docs/beasts/BEAST_PLAYBOOK.md "Read this first"): how much each part of a beast visibly moves in each clip.

    python tools/beast_range_audit.py <generator module> [clip ...]      e.g. nargacuga_anims cutwing_barrage blade_cyclone

Measured as the eye sees it (on the generator's Beast, with beastrig's FK, which matches Blockbench):
  paws    each paw's path relative to its own shoulder or hip, in the body's frame (px: the extent of the path), so a whole-body spin
          with the arms held in a V scores ~0 for the arms
  neck    the whole chain's bend (neck bones + head summed per axis), degrees
  spine   chest against pelvis (the back's bend, summed per axis), degrees
  tail    the whole chain's bend, degrees
  held    the longest share of the clip in which a fore paw is away from its rest place and does not move relative to the body
A clip FAILs under the bar. The bar was set from the source's own nargawildassault and Anjanath's approved moves.

Owner, 2026-11-15, on Nargacuga round 3: "you didn't even bother bending the body or the head or the arms, you don't have to keep them in a
V position the entire time... you didn't bend more the legs". Nothing ships with a FAIL.
"""
import importlib
import json
import math
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import beastrig as br  # noqa: E402

BAR = {'fore': 28, 'hind': 14, 'neck': 45, 'spine': 25, 'tail': 60}
HELD_MAX = 0.35
N_SAMPLES = 36


def sample(ch, t):
    if ch is None:
        return [0.0, 0.0, 0.0]
    return br._sample_channel(ch, t)


def rots_at(beast, bones, t):
    out = {}
    for b in beast.bones:
        ch = bones.get(b, {}).get('rotation')
        if ch is None:
            continue
        v = sample(ch, t)
        out[b] = (-math.radians(v[0]), -math.radians(v[1]), math.radians(v[2]))
    return out


def chain_sum(bones, names, t):
    s = [0.0, 0.0, 0.0]
    for n in names:
        v = sample(bones.get(n, {}).get('rotation'), t)
        for i in range(3):
            s[i] += v[i]
    return s


def rng(seq):
    return max(max(x[i] for x in seq) - min(x[i] for x in seq) for i in range(3))


def paw_rel(beast, leg, rots, frame):
    """The paw's point in the frame of the bone the limb hangs from (its shoulder's parent: the chest; the hip's: the pelvis)."""
    M = beast.fk3(leg.bones[-1], rots)
    Mp = beast.fk3(frame, rots)[frame]
    p = br._apply(M[leg.bones[-1]], getattr(leg, 'paw3', None) or beast.bones[leg.bones[-1]]['pivot'])
    return br._apply(br._inv_rigid(Mp), p)


def audit(beast, clip):
    L = float(clip.get('animation_length', 1.0))
    bones = clip.get('bones', {})
    ts = [L * i / N_SAMPLES for i in range(N_SAMPLES + 1)]
    for leg in beast.legs:
        if not hasattr(leg, 'paw3'):
            beast._paw3(leg, {}, None)
    res = {}
    paths = {leg.name: [] for leg in beast.legs}
    neck, spine, tail = [], [], []
    vis = []
    rootb = beast.chain(beast.hips)[0]
    for t in ts:
        rots = rots_at(beast, bones, t)
        for leg in beast.legs:
            frame = beast.bones[leg.bones[0]].get('parent')
            paths[leg.name].append(paw_rel(beast, leg, rots, frame))
        neck.append(chain_sum(bones, beast.neck + [beast.head], t))
        c = sample(bones.get(beast.chest, {}).get('rotation'), t)
        p = sample(bones.get(beast.pelvis, {}).get('rotation'), t) if beast.pelvis else [0, 0, 0]
        spine.append([c[i] - p[i] for i in range(3)])
        tail.append(chain_sum(bones, beast.tail, t))
        sc = bones.get(rootb, {}).get('scale')
        vis.append(sample(sc, t)[0] if sc is not None else 1.0)
    rest = {leg.name: paw_rel(beast, leg, {}, beast.bones[leg.bones[0]].get('parent')) for leg in beast.legs}
    fore = [l for l in beast.legs if l.end == 'fore']
    hind = [l for l in beast.legs if l.end == 'hind']
    res['fore'] = min(rng(paths[l.name]) for l in fore) if fore else 99
    res['hind'] = min(rng(paths[l.name]) for l in hind) if hind else 99
    res['neck'], res['spine'], res['tail'] = rng(neck), rng(spine), rng(tail)
    held = 0.0
    for l in fore:   # the longest run of frames away from rest and not moving (seen frames only)
        run = best = 0
        for i in range(1, len(ts)):
            p, q = paths[l.name][i], paths[l.name][i - 1]
            away = math.dist(p, rest[l.name]) > 8
            still = math.dist(p, q) < 0.8
            if away and still and vis[i] > 0.5:
                run += 1
                best = max(best, run)
            else:
                run = 0
        held = max(held, best / len(ts))
    res['held'] = held
    fails = [k for k, v in BAR.items() if res[k] < v and (k != 'tail' or beast.tail)]   # a tailless beast has no tail bar
    if held > HELD_MAX:
        fails.append('held')
    return res, fails


def main():
    mod = importlib.import_module(sys.argv[1])
    beast, anim = mod.N, mod.ANIM
    A = json.load(open(anim))['animations']
    names = sys.argv[2:] or sorted(getattr(mod, 'HITS', {}).keys())
    print('%-22s %6s %6s %6s %6s %6s %5s  %s' % ('clip', 'fore', 'hind', 'neck', 'spine', 'tail', 'held', 'verdict'))
    bad = 0
    for n in names:
        if n not in A:
            print('%-22s missing' % n)
            continue
        r, f = audit(beast, A[n])
        bad += bool(f)
        print('%-22s %6.0f %6.0f %6.0f %6.0f %6.0f %4.0f%%  %s' % (n, r['fore'], r['hind'], r['neck'], r['spine'], r['tail'], 100 * r['held'],
                                                                  'FAIL ' + ','.join(f) if f else 'ok'))
    print('%d of %d clips fail (bar: paws fore %d / hind %d px, neck %d, spine %d, tail %d degrees, held under %d%%)' % (
        bad, len(names), BAR['fore'], BAR['hind'], BAR['neck'], BAR['spine'], BAR['tail'], 100 * HELD_MAX))


if __name__ == '__main__':
    main()
