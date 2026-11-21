#!/usr/bin/env python3
"""The Hunt's reaction set for Antarchy's small ten (docs/beasts/ANTARCHY.md, "The Hunt for the small ten"; the pattern is tools/hunt_anims.py's, cut down
to what these bodies carry): how a beast takes a blow, reels from a break, staggers, falls and gets up, roars at the turn of a fight.

    python tools/antarchy_hunt_anims.py [mob ...]        # default: all ten
    python tools/bb_antarchy.py strip <out.png> <mob> g_flinch_front 6      # look at one (Blockbench)

One-shots, authored in real seconds (they play at tempo 1.0 on the `hunt_action` controller, HuntActor): g_flinch_front/left/right/rear, g_head_toss,
g_break_reel, g_stagger, g_knockdown (ends lying, held), g_get_up, g_enrage_roar, g_last_stand. A beast's own clip stands in where it has one (the
Hercules Beetle's knocked_down / get_up / cry, the Nightmare's roar, the Scorpion's agro): copied under the g_ name, never replaced.
Every clip starts and ends on the idle's first frame for the bones it moves. -z is the front: +x on a body bone tips its top forward, so a recoil is -x.
Rerun-safe: the g_ clips are rebuilt each run, nothing else is touched.
"""
import json
import math
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from gen_antarchy_anims import Clip, RES  # noqa: E402

# bone roles per beast: body carries chest and head (a recoil, a roll); head / neck / jaw; tail chain; fly: it hangs in the air (no lying on the ground)
MOBS = {
    'stratoshark': dict(body='torso', neck=[], head='head', jaw=['jaw'], tail=['tail', 'tail2'], fly=True, own={}),
    'basilisk': dict(body='upper_body', neck=['neck', 'neck_1', 'neck_2', 'neck_3'], head='head', jaw=['jaw'], tail=['tail', 'tail_2', 'tail_3', 'tail_4', 'tail_5'], fly=False, own={}),
    'nightmare': dict(body='torso', neck=['neck'], head='head', jaw=['jaw'], tail=['Tail', 'Tail2', 'Tail3'], fly=True, own={'g_enrage_roar': 'roar', 'g_last_stand': 'roar'}),
    'manticore': dict(body='torso', neck=[], head='head', jaw=['jaw'], tail=['tail', 'tail2', 'tail3'], fly=False, own={}),
    'mantis': dict(body='body', neck=['neck'], head='head', jaw=['rightJaw', 'leftJaw'], tail=['abdomen'], fly=False, own={}),
    'hercules_beetle': dict(body='torso', neck=['neck'], head='head', jaw=['lower_mandibule'], tail=[], fly=False,
                            own={'g_knockdown': 'knocked_down', 'g_get_up': 'get_up', 'g_enrage_roar': 'cry', 'g_last_stand': 'cry'}),
    'emperor_scorpion': dict(body='torso', neck=[], head='head', jaw=['right_mandibule', 'left_mandibule'], tail=['tail_base', 'tail', 'tail2'], fly=False,
                             own={'g_enrage_roar': 'agro', 'g_last_stand': 'agro'}),
    'spit_bug': dict(body='body', neck=[], head=None, jaw=['jaw'], tail=[], fly=False, own={}),
    'springbug': dict(body='torso', neck=[], head=None, jaw=[], tail=[], fly=False, own={}),
}
ONES = ['g_flinch_front', 'g_flinch_left', 'g_flinch_right', 'g_flinch_rear', 'g_head_toss', 'g_break_reel', 'g_stagger', 'g_knockdown', 'g_get_up',
        'g_enrage_roar', 'g_last_stand']


def jaw_sign(A, jaws):
    """+1 / -1: which way the jaw's x rotation opens it, read from the beast's own bite (the biggest swing in its attack-like clips), 0 if it never swings in x."""
    best = 0.0
    for n in ('attack', 'bite', 'snap', 'attack2', 'cry', 'roar', 'agro'):
        a = A.get(n)
        if not a:
            continue
        for j in jaws:
            ch = a.get('bones', {}).get(j, {}).get('rotation')
            if not ch:
                continue
            vals = ch if isinstance(ch, list) else [(v['post']['vector'] if isinstance(v, dict) and 'post' in v else v.get('vector', v) if isinstance(v, dict) else v) for v in ch.values()]
            for v in vals:
                if isinstance(v, list) and abs(v[0]) > abs(best):
                    best = v[0]
    return 0 if best == 0 else (1 if best > 0 else -1)


def build(name, cfg, A):
    idle = A['idle']
    body, head, neck, jaws, tail, fly = cfg['body'], cfg['head'], cfg['neck'], cfg['jaw'], cfg['tail'], cfg['fly']
    js = jaw_sign(A, jaws)
    out = {}

    def jaw(c, t, deg):
        if js:
            for j in jaws:
                c.key(t, j, rot=[js * deg, 0, 0])

    def nodding(c, t, deg, share=(0.5, 0.3, 0.2)):
        """A head movement shared along the neck: the neck takes most of it, the head the rest (a bug with no head: the body)."""
        bones = neck + ([head] if head else [])
        if not bones:
            c.key(t, body, rot=[deg * 0.6, 0, 0])
            return
        w = [1.0 / len(bones)] * len(bones)
        for b, k in zip(bones, w):
            c.key(t, b, rot=[deg * k * 1.4, 0, 0])

    def swing_tail(c, t, deg, y=0.0, lag=0.05):
        for i, b in enumerate(tail):
            c.key(t + i * lag, b, rot=[deg * (1 + 0.2 * i), y * (1 + 0.3 * i), 0])

    def settle(c, t_end):
        pass

    def clip(length):
        return Clip(idle, length)

    # ---- flinches: the body rocks away from the blow, the head snaps, the tail answers late
    c = clip(0.55)
    c.key(0.09, body, rot=[-6, 0, 0], pos=[0, 0, 2])
    nodding(c, 0.09, -14)
    jaw(c, 0.09, 12)
    swing_tail(c, 0.1, 6)
    c.key(0.3, body, rot=[2, 0, 0], pos=[0, 0, -0.5])
    out['g_flinch_front'] = c.build()

    for side, sgn in (('left', 1), ('right', -1)):
        c = clip(0.55)
        c.key(0.09, body, rot=[-2, -6 * sgn, 7 * sgn], pos=[-sgn * 1.5, 0, 0.5])
        if head:
            c.key(0.09, head, rot=[-4, 12 * sgn, 0])
        for n in neck:
            c.key(0.09, n, rot=[0, 7 * sgn, 0])
        swing_tail(c, 0.1, 0, y=10 * sgn)
        c.key(0.3, body, rot=[0, 1.5 * sgn, -2 * sgn])
        out['g_flinch_' + side] = c.build()

    c = clip(0.6)
    c.key(0.09, body, rot=[7, 0, 0], pos=[0, 1.5, -2])
    nodding(c, 0.09, -12)
    jaw(c, 0.1, 15)
    swing_tail(c, 0.08, -8, y=14, lag=0.04)
    swing_tail(c, 0.24, -4, y=-9, lag=0.04)
    c.key(0.32, body, rot=[-2, 0, 0])
    out['g_flinch_rear'] = c.build()

    # ---- head toss: the head thrown up and shaken, the mouth open
    c = clip(0.9)
    nodding(c, 0.18, -26)
    jaw(c, 0.18, 38)
    c.key(0.18, body, rot=[-4, 0, 0])
    nodding(c, 0.38, 12)
    jaw(c, 0.38, 4)
    nodding(c, 0.55, -10)
    jaw(c, 0.55, 22)
    swing_tail(c, 0.2, 5, y=7)
    out['g_head_toss'] = c.build()

    # ---- break reel: the big one. Rears away, mouth wide, the tail whips, then it slumps and gathers
    c = clip(1.3)
    c.key(0.16, body, rot=[-13, 0, 0], pos=[0, 2.5 if not fly else 3, 4])
    nodding(c, 0.16, -34)
    jaw(c, 0.16, 50)
    swing_tail(c, 0.16, 10, y=22)
    c.key(0.45, body, rot=[-8, 4, 5], pos=[0, 1, 2])
    nodding(c, 0.45, -18)
    jaw(c, 0.45, 35)
    swing_tail(c, 0.45, 4, y=-22)
    c.key(0.85, body, rot=[5, -2, -3], pos=[0, -1, -1])
    nodding(c, 0.85, 14)
    jaw(c, 0.85, 6)
    out['g_break_reel'] = c.build()

    # ---- stagger: dazed, swaying, the head low
    c = clip(1.6)
    c.key(0.3, body, rot=[6, 5, 8], pos=[0, -1.5, 0])
    nodding(c, 0.3, 16)
    c.key(0.75, body, rot=[8, -5, -8], pos=[0, -2.2, 0])
    nodding(c, 0.75, 20)
    c.key(1.2, body, rot=[5, 3, 5], pos=[0, -1.2, 0])
    nodding(c, 1.2, 10)
    for n in neck:
        c.key(0.3, n, rot=[0, 9, 0])
        c.key(0.75, n, rot=[0, -9, 0])
        c.key(1.2, n, rot=[0, 5, 0])
    swing_tail(c, 0.3, 4, y=8, lag=0.06)
    swing_tail(c, 0.75, 4, y=-8, lag=0.06)
    out['g_stagger'] = c.build()

    # ---- knockdown: a heavy fall and held; the ground ones go over onto a shoulder (small: no body in the floor), the fliers tumble nose-down and drop
    c = clip(1.0)
    if fly:
        c.key(0.45, body, rot=[28, 0, 24], pos=[0, -7, 3])
        c.key(1.0, body, rot=[22, 0, 18], pos=[0, -9, 3])
    else:
        c.key(0.4, body, rot=[8, 0, 20], pos=[0, 0.5, 2])
        c.key(1.0, body, rot=[12, 0, 26], pos=[0, -1.5, 2])
    nodding(c, 0.45, 22)
    jaw(c, 0.45, 10)
    swing_tail(c, 0.5, 8, y=12)
    a = c.build()
    a['loop'] = 'hold_on_last_frame'
    out['g_knockdown'] = a
    c = clip(1.0)
    c.key(0.3, body, rot=[10, 0, 14], pos=[0, -1, 1])
    nodding(c, 0.3, 14)
    c.key(0.62, body, rot=[-6, 0, 2], pos=[0, 1, 0])
    nodding(c, 0.62, -12)
    jaw(c, 0.62, 14)
    out['g_get_up'] = c.build()
    # the held clip's first frame is the idle, the last the fall; get_up starts from the fall
    ga = out['g_get_up']
    for b, chans in ga['bones'].items():
        for ch, keys in chans.items():
            k0 = sorted(keys, key=float)[0]
            kd = out['g_knockdown']['bones'].get(b, {}).get(ch)
            if kd:
                last = sorted(kd, key=float)[-1]
                keys[k0] = kd[last]

    # ---- roars: the head up, the mouth wide, the body drawn tall, a shiver
    for nm, ln, big in (('g_enrage_roar', 1.4, 1.0), ('g_last_stand', 1.8, 1.25)):
        c = clip(ln)
        c.key(0.3, body, rot=[6 * big, 0, 0], pos=[0, -1, 1])
        nodding(c, 0.3, 12 * big)
        c.key(0.55, body, rot=[-9 * big, 0, 0], pos=[0, 1.5, 1])
        nodding(c, 0.55, -32 * big)
        jaw(c, 0.55, 55)
        for i, t in enumerate((0.7, 0.85, 1.0, 1.15)):
            c.key(t, body, rot=[-9 * big, 0, 2.0 * (1 if i % 2 == 0 else -1)], pos=[0, 1.5, 1])
            nodding(c, t, -32 * big)
            jaw(c, t, 55 - 6 * i)
        swing_tail(c, 0.6, 5, y=10 * big)
        out[nm] = c.build()

    # a beast's own clip stands in where it has one
    for g, own in cfg['own'].items():
        if own in A:
            import copy
            out[g] = copy.deepcopy(A[own])
            if g == 'g_knockdown':
                out[g]['loop'] = 'hold_on_last_frame'
            else:
                out[g].pop('loop', None)
    from antarchy_hurt import crafted   # hand-made sets override the generic ones (tools/antarchy_hurt.py)
    return crafted(name, A, out)


def main():
    names = sys.argv[1:] or list(MOBS)
    for n in names:
        p = os.path.join(RES, n + '.animation.json')
        d = json.load(open(p))
        A = d['animations']
        for k in [k for k in A if k.startswith('g_')]:
            del A[k]
        A.update(build(n, MOBS[n], A))
        json.dump(d, open(p, 'w'), indent=1)
        print(n, len([k for k in A if k.startswith('g_')]), 'hunt clips')


if __name__ == '__main__':
    main()
