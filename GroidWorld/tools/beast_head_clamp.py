"""Keeps a beast's head out of the ground in OUR clips: where the head/jaw cubes go under, the first neck bone pitches up just enough, eased in and out.

    python tools/beast_head_clamp.py m3h/nargacugaremaster [clip ...]     # every generated clip (not the mod's own) or the named ones
    python tools/beast_head_clamp.py --all

Never lying/trip/roll clips (a head on the ground is right there); a lift is capped at 35 deg (more means the body is wrong: the gate FAILs it).
Pure Python on tools/beast_fidelity.Model (seconds, no Blockbench). The mod's own clips and the ones built from them (idle, walk, run, sprint, death,
sleep, g_knockdown, g_down_struggle, g_get_up) are never touched: an original that dips is canon. Run after the generator, before the gate
(tools/regen_beast.py does). docs/beasts/BASE_CLIPS.md.
"""
import json, os, re, sys
import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beast_fidelity as bf

FROM_SOURCE = {'idle', 'walk', 'run', 'sprint', 'g_knockdown', 'g_down_struggle', 'g_get_up'}
TOL = 0.5      # px under the ground still allowed
CAP = 35.0     # deg: a head that needs more is a library fault (the body is too low or pitched): left for the gate to FAIL
FPS = 40   # 0.269: 20 missed short dips between samples (a paw on a quick limp hop)


def neck_bone(model):
    """The head's root joint: the highest bone of the head chain that is a neck, else the head."""
    for n in model.bones:
        if re.match(r'^neck\d*$', n, re.I) and not re.match(r'^neck', model.bones[n]['parent'] or '', re.I):
            return n
    return 'head' if 'head' in model.bones else None


def head_low(model, clip, t, hidden):
    return model.lows(clip, t, hidden)[1]


def clamp_clip(model, a, ground, neck):
    clip, hidden = bf.channels(a)
    hidden |= {b for b in model.bones if b.startswith('specialfx')}
    L = bf.num(a.get('animation_length', 0)) or 1.0
    n = max(2, int(round(L * FPS)))
    ts = [L * i / n for i in range(n + 1)]
    need = []
    off = bf.gone(a, model)
    for t in ts:
        lo = head_low(model, clip, t, hidden)
        if off(t) or lo >= ground - TOL:
            need.append(0.0)
            continue
        rot, pos = clip
        base = bf.at(rot[neck], t) if neck in rot else np.zeros(3)
        best = None
        for sign in (-1, 1):   # which way lifts the head depends on the rig: try both
            lo_d, hi_d = 0.0, 80.0
            def under(d):
                r2 = dict(rot)
                r2[neck] = [(0.0, base + np.array([sign * d, 0, 0]))]
                return head_low(model, (r2, pos), t, hidden) < ground - TOL
            if under(hi_d):
                continue
            for _ in range(14):
                mid = (lo_d + hi_d) / 2
                if under(mid):
                    lo_d = mid
                else:
                    hi_d = mid
            if best is None or hi_d < abs(best):
                best = sign * hi_d
        need.append(best if best is not None else 0.0)
    need = np.array(need)
    if not need.any():
        return 0.0
    # hold each lift a little either side and ease it (no pop), keeping the sign of the largest lift
    w = max(1, int(0.15 * FPS))
    mag = np.array([np.abs(need[max(0, i - w):i + w + 1]).max() for i in range(len(need))])
    sgn = np.sign(need[np.abs(need).argmax()])
    k = np.hanning(2 * w + 1)
    k /= k.sum()
    mag = np.minimum(CAP, np.maximum(mag, np.convolve(np.pad(mag, w, mode='edge'), k, mode='valid')))
    rot, _ = clip
    keys = {}
    for t, d in zip(ts, mag):
        base = bf.at(rot[neck], t) if neck in rot else np.zeros(3)
        v = base + np.array([sgn * d * 1.05, 0, 0])
        keys['%.4f' % t] = [round(float(x), 3) for x in v]
    a.setdefault('bones', {}).setdefault(neck, {})['rotation'] = keys
    return float(mag.max())


def run(fm, names=None):
    fam, name = fm.rsplit('/', 1)
    path = os.path.join(bf.RES, 'animations', fam, name + '.animation.json')
    model = bf.Model(os.path.join(bf.RES, 'geo', fam, name + '.geo.json'))
    S = json.load(open(os.path.join(bf.SRC, name + '.animation.json')))['animations']
    data = json.load(open(path))
    A = data['animations']
    ground = model.lows(({}, {}), 0, {b for b in model.bones if b.startswith('specialfx')})[0]
    neck = neck_bone(model)
    done = []
    for k, a in A.items():
        if names and k not in names:
            continue
        if bf.LYING.search(k) or re.search(r'trip|roll', k):
            continue   # a head resting on the ground is right when it lies or rolls
        if k in FROM_SOURCE or k.endswith('_src') or (k in S and not k.startswith('g_')) or not a.get('bones'):
            continue
        d = clamp_clip(model, a, ground, neck)
        if d:
            done.append('%s %.0f' % (k, d))
    json.dump(data, open(path, 'w'), separators=(',', ':'))
    print('%s (neck %s): %d clips lifted: %s' % (fm, neck, len(done), ', '.join(done)))


if __name__ == '__main__':
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    if '--all' in sys.argv:
        for f in sorted(os.listdir(bf.SRC)):
            if f.endswith('.animation.json'):
                run('m3h/' + f[:-len('.animation.json')])
    else:
        run(args[0], args[1:] or None)
