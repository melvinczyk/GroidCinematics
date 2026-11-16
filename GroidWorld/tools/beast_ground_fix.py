"""Keeps a beast's generated ACTION clips out of the ground, in Python on the gate's own pose model (seconds; bb_ground_fix.py needed Blockbench, took
3-20 minutes a beast and judged a different pose than tools/beast_fidelity.py, so heads stayed in the floor after it "passed").

    python tools/beast_ground_fix.py m3h/<model> [clip ...]        # every generated action clip, or the named ones

Per frame, in this order (each smoothed: held +-0.15 s and eased, so nothing pops):
  1. the body (any cube that is not head or tail) under the ground: the trunk root (`body`, else the hips) is lifted;
  2. the tail under: the tail base pitches up (capped 40 deg);
  3. the head under: tools/beast_head_clamp.py's neck lift (capped 35 deg).
Never touched: the mod's own clips and the ones built from them, stepping loops (their IK plants the feet), lying clips (they rest on the ground).
docs/beasts/BASE_CLIPS.md, "The tools".
"""
import json, os, re, sys
import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beast_fidelity as bf
import beast_head_clamp as hc

FPS = 20
TOL = 0.5
STEP = re.compile(r'^(g_)?(walk|run|sprint|trot|prowl|gallop|back|wade|idle)$|^g_(limp|strafe|turn|circle|idle)')
TAILB = re.compile(r'^tail', re.I)


def lows(model, clip, t, hidden, parts):
    w = model.pose(clip, t)
    lo = 1e9
    for n in parts:
        b = model.bones[n]
        if b['pts'] is not None and n not in hidden:
            lo = min(lo, (w(n) @ b['pts'].T)[1].min())
    return lo


def solve(model, a, ground, parts, bone, ch, axis, sign, cap):
    """Per key, the least offset on bone.ch[axis] (sign: its direction) putting `parts` above the ground; smoothed; written as a dense channel."""
    clip, hidden = bf.channels(a)
    hidden |= {b for b in model.bones if b.startswith('specialfx')}
    L = bf.num(a.get('animation_length', 0)) or 1.0
    n = max(2, int(round(L * FPS)))
    ts = [L * i / n for i in range(n + 1)]
    rot, pos = clip
    tracks = rot if ch == 'rotation' else pos
    need = []
    for t in ts:
        if lows(model, clip, t, hidden, parts) >= ground - TOL:
            need.append(0.0)
            continue
        base = bf.at(tracks[bone], t) if bone in tracks else np.zeros(3)

        def under(d):
            tr = dict(tracks)
            v = base.copy()
            v[axis] += sign * d
            tr[bone] = [(0.0, v)]
            c2 = (tr, pos) if ch == 'rotation' else (rot, tr)
            return lows(model, c2, t, hidden, parts) < ground - TOL
        lo, hi = 0.0, cap
        if under(hi):
            need.append(cap)
            continue
        for _ in range(14):
            mid = (lo + hi) / 2
            lo, hi = (mid, hi) if under(mid) else (lo, mid)
        need.append(hi)
    need = np.array(need)
    if not need.any():
        return 0.0
    w = max(1, int(0.15 * FPS))
    mag = np.array([need[max(0, i - w):i + w + 1].max() for i in range(len(need))])
    k = np.hanning(2 * w + 1)
    k /= k.sum()
    mag = np.minimum(cap, np.maximum(mag, np.convolve(np.pad(mag, w, mode='edge'), k, mode='valid')))
    keys = {}
    for t, d in zip(ts, mag):
        v = (bf.at(tracks[bone], t) if bone in tracks else np.zeros(3)).copy()
        v[axis] += sign * d * 1.05
        keys['%.4f' % t] = [round(float(x), 3) for x in v]
    a.setdefault('bones', {}).setdefault(bone, {})[ch] = keys
    return float(mag.max())


def direction(model, a, ground, parts, bone, axis):
    """Which way of turning `bone` lifts `parts` (+1 or -1), tried on the clip's first frame."""
    clip, hidden = bf.channels(a)
    rot, pos = clip
    base = bf.at(rot[bone], 0) if bone in rot else np.zeros(3)
    out = []
    for s in (1, -1):
        v = base.copy()
        v[axis] += s * 15
        r2 = dict(rot)
        r2[bone] = [(0.0, v)]
        out.append((lows(model, (r2, pos), 0, hidden, parts), s))
    return max(out)[1]


def run(fm, names=None):
    fam, name = fm.split('/')
    path = os.path.join(bf.RES, 'animations', fam, name + '.animation.json')
    model = bf.Model(os.path.join(bf.RES, 'geo', fam, name + '.geo.json'))
    S = json.load(open(os.path.join(bf.SRC, name + '.animation.json')))['animations']
    data = json.load(open(path))
    A = data['animations']
    hidden0 = {b for b in model.bones if b.startswith('specialfx')}
    ground = model.lows(({}, {}), 0, hidden0)[0]
    tails = {n for n in model.bones if any(TAILB.match(m) for m in chain(model, n))}
    body = {n for n in model.bones if n not in model.head and n not in tails}
    root = 'body' if 'body' in model.bones else next(n for n, b in model.bones.items() if b['parent'] is None and not n.startswith('specialfx'))
    tail0 = next((n for n in model.bones if TAILB.match(n) and not TAILB.match(model.bones[n]['parent'] or '')), None)
    neck = hc.neck_bone(model)
    done = []
    for k, a in A.items():
        if names and k not in names:
            continue
        if (k in hc.FROM_SOURCE or k.endswith('_src') or (k in S and not k.startswith('g_')) or not a.get('bones')
                or bf.LYING.search(k) or re.search(r'^roll_|^g_death$', k)):
            continue
        stepping = bool(STEP.match(k))   # a stepping loop or an idle: its feet are planted by the IK: the body rises at most a paw's corner (5 px)
        d1 = solve(model, a, ground, body, root, 'position', 1, 1, 5.0 if stepping else 24.0)
        d2 = solve(model, a, ground, tails, tail0, 'rotation', 0, direction(model, a, ground, tails, tail0, 0), 40.0) if tail0 else 0.0
        d3 = hc.clamp_clip(model, a, ground, neck) if neck else 0.0
        if not stepping:   # a slam the neck cannot clear (capped 35 deg): the whole body rises the rest
            d1 = max(d1, solve(model, a, ground, model.head, root, 'position', 1, 1, 24.0))
        if d1 or d2 or d3:
            done.append('%s(%s)' % (k, ','.join(x for x in ('body %.0f' % d1 if d1 else '', 'tail %.0f' % d2 if d2 else '', 'head %.0f' % d3 if d3 else '') if x)))
    json.dump(data, open(path, 'w'), separators=(',', ':'))
    print('%s: %d clips fixed: %s' % (fm, len(done), ' '.join(done)))


def chain(model, n):
    out = []
    while n is not None:
        out.append(n)
        n = model.bones[n]['parent']
    return out


if __name__ == '__main__':
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    run(args[0], args[1:] or None)
