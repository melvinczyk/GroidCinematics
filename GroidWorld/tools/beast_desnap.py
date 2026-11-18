"""Spreads a limb's one-key jump in our stepping loops and idles over the keys round it (0.1 s each side, eased), so no leg snaps.

    python tools/beast_desnap.py m3h/<model>

Why (owner, 2026-11-15: "its right leg tends to snap or drastically move from one spot to another"): the IK switches regime between two keys
(the thigh held at its limit, then a valid solve 35 degrees away; a knee taking its other side) and the jump lands in ONE key. The library is
fixed where the cause was found (the stance-swing heel hand-off, the continuous retry in Beast.ik); this catches the rest. Only OUR clips matching
beast_fidelity.STEPLOOP (attacks may strike fast on purpose). A jump: over 15 degrees in one key under 0.05 s, 3 times what its neighbours move.
The gate's SNAP check uses the same rule. docs/beasts/BASE_CLIPS.md.
"""
import json, os, sys
import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beast_fidelity as bf

W = 0.1


def _isnum(k):
    try:
        float(k)
        return True
    except ValueError:
        return False


def smooth(x):
    x = min(1.0, max(0.0, x))
    return x * x * (3 - 2 * x)


def fix_channel(ch):
    keys = sorted((k for k in ch if _isnum(k)), key=float) if isinstance(ch, dict) else []
    if len(keys) < 4 or not all(isinstance(ch[k], list) and all(isinstance(x, (int, float)) for x in ch[k]) for k in keys):
        return 0
    ts = [float(k) for k in keys]
    vs = [np.array(ch[k], float) for k in keys]
    n = 0
    for _ in range(6):
        hit = None
        for i in range(1, len(vs)):
            if ts[i] - ts[i - 1] > 0.05:
                continue
            d = bf._qa(bf._q(vs[i - 1]), bf._q(vs[i]))
            near = max(bf._qa(bf._q(vs[i]), bf._q(vs[i + 1])) if i + 1 < len(vs) else 0.0,
                       bf._qa(bf._q(vs[i - 2]), bf._q(vs[i - 1])) if i >= 2 else 0.0)
            if d > 15 and d > 3 * near:
                hit = i
                break
        if hit is None:
            break
        i = hit
        # the jump less the motion its neighbours carry on with
        slope = ((vs[i - 1] - vs[i - 2]) if i >= 2 else (vs[i + 1] - vs[i])) * 0.5 + ((vs[i + 1] - vs[i]) if i + 1 < len(vs) else (vs[i - 1] - vs[i - 2])) * 0.5
        jump = vs[i] - vs[i - 1] - slope
        tm = (ts[i - 1] + ts[i]) / 2
        for j in range(len(vs)):
            dt = ts[j] - tm
            if abs(dt) >= W:
                continue
            h = 0.5 * smooth(1 - abs(dt) / W)
            vs[j] = vs[j] + (jump * h if dt < 0 else -jump * h)
        n += 1
    for k, v in zip(keys, vs):
        ch[k] = [round(float(x), 3) for x in v]
    return n


def run(fm):
    fam, name = fm.rsplit('/', 1)
    path = os.path.join(bf.RES, 'animations', fam, name + '.animation.json')
    _, S = bf.unprefix(json.load(open(os.path.join(bf.SRC, name + '.animation.json')))['animations'])
    data = json.load(open(path))
    done = []
    for k, a in bf.unprefix(data['animations'])[1].items():
        if not bf.STEPLOOP.match(k) or bf.mod_clip(name, k, S):
            continue
        n = 0
        for bn, chs in a.get('bones', {}).items():
            if bf.LIMB.search(bn) and isinstance(chs.get('rotation'), dict):
                n += fix_channel(chs['rotation'])
        if n:
            done.append('%s(%d)' % (k, n))
    json.dump(data, open(path, 'w'), separators=(',', ':'))
    print('%s: %d clips de-snapped: %s' % (fm, len(done), ' '.join(done)))


if __name__ == '__main__':
    for m in sys.argv[1:]:
        run(m)
