"""Uragaan's rolling locomotion, cut from the mod's own roll (`leap`: 0-1.5 s it curls into a ball, 1.5-6 s `controlbone` spins it ~620 deg/s with a dust
trail on `specialfx1`, 6-7 s it uncurls). Writes roll_start (the curl), roll_loop (the ball, one turn per 0.55 s, looping) and roll_end (the uncurl).

    python tools/uragaan_roll_clips.py

Owner, 2026-11-15: "Uragaan should prefer to roll everywhere ... an unstoppable force". Played by UragaanRoll (server) and UragaanEntity.ownLoop (client).
Run after tools/restore_base_clips.py (it reads the restored `leap`). docs/beasts/URAGAAN.md.
"""
import json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beastrig as br

ANIM = os.path.join(br.RES, 'animations/m3h/uragaanremaster.animation.json')
FPS = 20
CURL, UNCURL, END = 1.5, 6.0, 7.0
PERIOD = 0.55   # s a turn: the mod's own spin is 2780 deg over 4.5 s


def sample(leap, t):
    return {(b, ch): br._sample_channel(k, t) for b, chs in leap['bones'].items() for ch, k in chs.items() if ch in ('rotation', 'position', 'scale')}


def build(leap, t0, t1, fn=None, loop=False):
    n = max(2, int(round((t1 - t0) * FPS)))
    bones = {}
    for i in range(n + 1):
        t = (t1 - t0) * i / n
        for (b, ch), v in sample(leap, t0 + t).items():
            if fn:
                v = fn(b, ch, v, t)
            bones.setdefault(b, {}).setdefault(ch, {})['%.4f' % t] = [round(float(x), 3) for x in v]
    out = {'animation_length': round(t1 - t0, 4), 'bones': bones}
    if loop:
        out['loop'] = True
    return out


if __name__ == '__main__':
    data = json.load(open(ANIM))
    A = data['animations']
    leap = A['leap']
    held = sample(leap, 3.0)   # the ball as the mod holds it (and its dust at full size)
    spin0 = sample(leap, CURL)[('controlbone', 'rotation')][0]
    A['roll_start'] = build(leap, 0.0, CURL)

    def ball(b, ch, v, t):
        v = held.get((b, ch), v)
        if b == 'controlbone' and ch == 'rotation':
            return [spin0 + 360.0 * t / PERIOD, v[1], v[2]]
        return v
    A['roll_loop'] = build(leap, 0.0, PERIOD, ball, loop=True)
    end_spin = sample(leap, UNCURL)[('controlbone', 'rotation')][0]
    turns = 360.0 * round(end_spin / 360.0)

    def uncurl(b, ch, v, t):
        if b == 'controlbone' and ch == 'rotation':
            return [v[0] - turns, v[1], v[2]]   # whole turns off: it ends on 0, as the clip does
        return v
    A['roll_end'] = build(leap, UNCURL, END, uncurl)
    json.dump(data, open(ANIM, 'w'), separators=(',', ':'))
    print('roll_start %.2f s, roll_loop %.2f s (one turn), roll_end %.2f s' % (CURL, PERIOD, END - UNCURL))
