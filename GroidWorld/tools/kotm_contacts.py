#!/usr/bin/env python3
"""The contact frame of each KOTM animation: the tick at which its bones move fastest (summed rotation speed), which is where a blow lands. The
Java hit ticks (KotmStrike contact) are checked against this, so a blow lands when the limb does, not on a guessed delay.

    python3 tools/kotm_contacts.py kc/gumpzilla [anim ...]
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics', 'animations', 'kotm')


def sample(chan, t):
    if isinstance(chan, list):
        return [float(x) if not isinstance(x, str) else 0.0 for x in chan]
    if 'vector' in chan:
        return [float(x) if not isinstance(x, str) else 0.0 for x in chan['vector']]
    keys = sorted((float(k), v) for k, v in chan.items() if k not in ('lerp_mode', 'easing'))
    vec = lambda v: [float(x) if not isinstance(x, str) else 0.0 for x in (v.get('post') or v.get('vector') or v.get('pre')) ] if isinstance(v, dict) else [float(x) if not isinstance(x, str) else 0.0 for x in v]
    if not keys:
        return [0, 0, 0]
    if t <= keys[0][0]:
        return vec(keys[0][1])
    for (t0, a), (t1, b) in zip(keys, keys[1:]):
        if t <= t1:
            u = (t - t0) / max(1e-6, t1 - t0)
            va, vb = vec(a), vec(b)
            return [x + (y - x) * u for x, y in zip(va, vb)]
    return vec(keys[-1][1])


def contacts(model, names=None):
    data = json.load(open(os.path.join(RES, model + '.animation.json')))
    out = []
    for n, a in data['animations'].items():
        if names and n not in names:
            continue
        L = float(a.get('animation_length', 1.0))
        speeds = []
        for tick in range(1, int(L * 20) + 1):
            t0, t1 = (tick - 1) / 20, tick / 20
            s = 0.0
            for b in a.get('bones', {}).values():
                r = b.get('rotation')
                if r is None or 'query' in json.dumps(r) or 'math' in json.dumps(r):
                    continue
                p, q = sample(r, t0), sample(r, t1)
                s += sum(abs(x - y) for x, y in zip(p, q))
            speeds.append(s)
        if not speeds:
            continue
        peak = max(range(len(speeds)), key=lambda i: speeds[i]) + 1
        out.append((n, round(L * 20), peak, round(speeds[peak - 1], 1)))
    return out


if __name__ == '__main__':
    m = sys.argv[1]
    for n, ticks, peak, s in contacts(m, sys.argv[2:] or None):
        print(f'{n:22s} {ticks:4d} ticks  contact ~{peak:3d}  ({s} deg/tick)')
