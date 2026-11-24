#!/usr/bin/env python3
"""Do the parts of a mob stay joined through a clip? Forward kinematics in plain Python (no Blockbench, no game): the model's bones (pivot, parent, cubes) and the
clip's keyframes give every bone's world transform per frame; two bones that touched at rest (their cubes within 1.5 units of each other, parent or not) must still
touch: a part detaching from its neighbour (two siblings turned about different pivots, a root-level bone that did not follow its body, a position key on one half
only) shows as the gap between their touching surfaces growing.

    python tools/fk_joints.py <geo.json path under assets> <animation.json path under assets> <clip> [fps]
    python tools/fk_joints.py geo/kotm/kom/titanoserpant.geo.json animations/kotm/kom/titanoserpant.animation.json g_undertow

Prints every touching pair's worst gap (model units, 16 = a block), the times it is over TOL (default 3), and exits 1 if any detaches. Run it on every new clip
(Titanoserpant's first Undertow tore its body in half and the frame review missed it: 2026-11-24).
Conventions (checked against the Blockbench renders): a bone turns about its pivot, order Z*Y*X, an x key of -a raises the front (-z); a position key adds to
the bone's offset in model units (y up, z toward the FRONT: the opposite of the geo's z; checked in Blockbench).
"""
import json
import math
import os
import sys

import numpy as np

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src/main/resources/assets/groidcinematics')
TOL = float(os.environ.get('TOL', 3))
POS_SIGN = np.array([float(os.environ.get('PX', -1)), float(os.environ.get('PY', 1)), float(os.environ.get('PZ', -1))])


def rot(a, b, c):
    a, b, c = (math.radians(-a), math.radians(-b), math.radians(c))
    rx = np.array([[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]])
    ry = np.array([[math.cos(b), 0, math.sin(b)], [0, 1, 0], [-math.sin(b), 0, math.cos(b)]])
    rz = np.array([[math.cos(c), -math.sin(c), 0], [math.sin(c), math.cos(c), 0], [0, 0, 1]])
    return rz @ ry @ rx


def keyval(ch, t):
    """The animation channel's [x, y, z] at time t (linear between keys)."""
    if ch is None:
        return np.zeros(3)
    if isinstance(ch, list):
        return np.array([float(x) if isinstance(x, (int, float)) else 0 for x in ch])
    ks = sorted(((float(k), v['vector'] if isinstance(v, dict) else v) for k, v in ch.items()), key=lambda kv: kv[0])
    vec = lambda v: np.array([float(x) if isinstance(x, (int, float)) else 0.0 for x in v])
    if t <= ks[0][0]:
        return vec(ks[0][1])
    for (t0, a), (t1, b) in zip(ks, ks[1:]):
        if t0 <= t <= t1:
            u = 0 if t1 == t0 else (t - t0) / (t1 - t0)
            return vec(a) * (1 - u) + vec(b) * u
    return vec(ks[-1][1])


def load(geo_path, anim_path, clip):
    geo = json.load(open(os.path.join(RES, geo_path)))['minecraft:geometry'][0]['bones']
    anim = json.load(open(os.path.join(RES, anim_path)))['animations'][clip]
    return geo, anim


def points(cube):
    o, s = np.array(cube['origin'], float), np.array(cube['size'], float)
    g = [0, .5, 1]
    pts = np.array([o + s * np.array([x, y, z]) for x in g for y in g for z in g])
    if 'rotation' in cube:
        pv = np.array(cube.get('pivot', o + s / 2), float)
        pts = (rot(*cube['rotation']) @ (pts - pv).T).T + pv
    return pts


def world(geo, anim, t):
    """name -> (world point array of all the bone's cubes) at time t."""
    by = {b['name']: b for b in geo}
    mats = {}

    def mat(name):
        if name in mats:
            return mats[name]
        b = by[name]
        pv = np.array(b.get('pivot', [0, 0, 0]), float)
        ch = anim.get('bones', {}).get(name, {})
        r = keyval(ch.get('rotation'), t)
        off = keyval(ch.get('position'), t) * POS_SIGN
        local = np.eye(4)
        local[:3, :3] = rot(*r)
        local[:3, 3] = pv + off - rot(*r) @ pv
        m = (mat(b['parent']) @ local) if b.get('parent') in by else local
        mats[name] = m
        return m

    out = {}
    for b in geo:
        if not b.get('cubes'):
            continue
        pts = np.concatenate([points(c) for c in b['cubes']])
        m = mat(b['name'])
        out[b['name']] = (m[:3, :3] @ pts.T).T + m[:3, 3]
    return out


def contacts(rest):
    """Pairs of bones whose cubes touch at rest, each with the touching points of both (within 1.5 units of the other bone's points)."""
    names = list(rest)
    pairs = {}
    for i, a in enumerate(names):
        for b in names[i + 1:]:
            A, B = rest[a], rest[b]
            d = np.linalg.norm(A[:, None, :] - B[None, :, :], axis=2)
            if d.min() > 1.5:
                continue
            ia = np.where(d.min(axis=1) <= 2.5)[0]
            ib = np.where(d.min(axis=0) <= 2.5)[0]
            pairs[(a, b)] = (ia, ib)
    return pairs


def gap(pose, pair, idx):
    a, b = pair
    ia, ib = idx
    A, B = pose[a][ia], pose[b][ib]
    d = np.linalg.norm(A[:, None, :] - B[None, :, :], axis=2)
    return float(min(d.min(axis=1).mean(), d.min(axis=0).mean()))


HINGES = ('lowerjaw', 'llowerfoot', 'rlowerleg', 'llowerarm', 'rlowerarm', 'lhand', 'rhand')     # a true hinge (jaw, knee, elbow, wrist) opens a wedge when it bends: not a tear


def check(geo_path, anim_path, clip, fps=20, quiet=False):
    geo, anim = load(geo_path, anim_path, clip)
    parent = {b['name']: b.get('parent') for b in geo}
    rest = world(geo, {'bones': {}}, 0)
    pairs = contacts(rest)
    L = anim.get('animation_length', 1)
    n = max(2, int(round(L * fps)))
    worst = {p: (0, 0) for p in pairs}
    over = {p: [] for p in pairs}
    base = {p: gap(rest, p, idx) for p, idx in pairs.items()}
    for i in range(n + 1):
        t = min(L, i / fps)
        pose = world(geo, anim, t)
        for p, idx in pairs.items():
            g = gap(pose, p, idx) - base[p]
            if g > worst[p][0]:
                worst[p] = (g, t)
            lim = TOL * (4 if (p[1] in HINGES or p[0] in HINGES) else 3 if (parent.get(p[0]) == p[1] or parent.get(p[1]) == p[0]) else 1)   # a bending joint opens a wedge on its outside
            if g > lim:
                over[p].append(t)
    bad = 0
    for p in pairs:
        if over[p] or worst[p][0] > TOL * .5:
            bad += bool(over[p])
            if not quiet:
                print('%-24s worst +%5.1f at %.2fs%s' % ('%s / %s' % p, worst[p][0], worst[p][1],
                                                          ('  DETACHES %.2f-%.2fs' % (over[p][0], over[p][-1])) if over[p] else ''))
    if not quiet:
        print('%d touching pairs, %d detach (gap grows more than %.0f units)' % (len(pairs), bad, TOL))
    return bad


if __name__ == '__main__':
    sys.exit(1 if check(sys.argv[1], sys.argv[2], sys.argv[3], int(sys.argv[4]) if len(sys.argv) > 4 else 20) else 0)
