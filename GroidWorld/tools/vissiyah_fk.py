#!/usr/bin/env python3
"""Vissiyah's added clips (docs/beasts/CALAMITY_REDO.md): plain keyframes on her own bones; the mod's clips and the kotm_clips blends are untouched.

    python tools/vissiyah_fk.py            # writes the clips into animations/kotm/kc/vissiyah.animation.json
    python tools/vissiyah_fk.py --check

Stance: every bone at 0. Wings: left_wing z negative / right_wing z positive flare them out (k_breath). Rear back = upper_body/neck/head x negative; a leg lifts with x -55 (k_stomp).
"""
import json
import os
import sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fk_polish import polish

HERE = os.path.dirname(os.path.abspath(__file__))
ANIM = os.path.join(HERE, '..', 'src/main/resources/assets/groidcinematics/animations/kotm/kc/vissiyah.animation.json')
FPS = 40
ZERO = {b: [0, 0, 0] for b in ('upper_body', 'neck', 'head', 'jaw', 'left_arm', 'right_arm', 'left_leg', 'right_leg', 'lower_body', 'lower_body.pos', 'left_wing', 'right_wing', 'bone', 'bone2', 'tail', 'tail_2', 'tail_3', 'tail_4', 'tail_5')}


def P(t, snap=False, **b):
    d = {}
    for k, v in b.items():
        k = k.replace('_pos', '.pos')
        d[k] = [v, 0, 0] if isinstance(v, (int, float)) else list(v)
    return t, d, snap


def sample(L, poses):
    used = {b for _, d, _ in poses for b in d}
    zero = {b: [0, 0, 0] for b in used}
    state = {k: list(v) for k, v in zero.items()}
    keys = [(0.0, {k: list(v) for k, v in state.items()}, False)]
    for t, d, snap in poses:
        for k, v in d.items():
            state[k] = list(v)
        keys.append((t, {k: list(v) for k, v in state.items()}, snap))
    keys.append((L, {k: list(v) for k, v in zero.items()}, False))
    out = {}
    n = int(round(L * FPS))
    for i in range(n + 1):
        t = L * i / n
        j = min(max(k for k in range(len(keys)) if keys[k][0] <= t + 1e-9), len(keys) - 2)
        (t0, a, _), (t1, b, snap) = keys[j], keys[j + 1]
        u = 0.0 if t1 <= t0 else min(1.0, max(0.0, (t - t0) / (t1 - t0)))
        e = u ** 3 if snap else u * u * (3 - 2 * u)
        for bone in a:
            v = [a[bone][c] + (b[bone][c] - a[bone][c]) * e for c in range(3)]
            name, ch = (bone[:-4], 'position') if bone.endswith('.pos') else (bone, 'rotation')
            out.setdefault(name, {}).setdefault(ch, {})['%.4f' % t] = {'vector': [round(x, 3) for x in v]}
    return out


def clip(L, *poses):
    return {'animation_length': L, 'bones': sample(L, polish(list(poses), ZERO, L))}


HITS = {}


def hit(name, *ts):
    HITS[name] = ts


def shake(t0, t1, **amp):
    """Tremble: alternate +-amp on the named bones every 0.1 s between t0 and t1."""
    out, i, t = [], 0, t0
    while t < t1:
        s = 1 if i % 2 else -1
        out.append(P(t, **{k: ([v * s, 0, 0] if isinstance(v, (int, float)) else [v[0] * s, v[1] * s, v[2] * s]) for k, v in amp.items()}))
        i, t = i + 1, t + 0.1
    return out


def hold(t0, t1, a, b, amp, step=0.1):
    """A living hold: the pose drifts from a to b over t0-t1 while the named bones tremble by +-amp about it (shake() trembles about zero, which un-poses the brace)."""
    def v3(x):
        return [x, 0, 0] if isinstance(x, (int, float)) else list(x)
    out, i, t = [], 0, t0
    while t < t1 + 1e-9:
        u = (t - t0) / max(1e-9, t1 - t0)
        sgn = 1 if i % 2 else -1
        d = {}
        for k in set(a) | set(b):
            va, vb = v3(a.get(k, b.get(k))), v3(b.get(k, a.get(k)))
            base = [va[c] + (vb[c] - va[c]) * u for c in range(3)]
            m = v3(amp.get(k, 0))
            d[k] = [base[c] + sgn * m[c] for c in range(3)]
        out.append(P(t, **d))
        i, t = i + 1, t + step
    return out


FLARE = dict(left_wing=[0, 0, -26], right_wing=[0, 0, 26], bone2=[0, 0, -10], bone=[0, 0, 10])


def attacks():
    c = {}
    # Lava Beam (4.2 s): she braces low, rears her head back as the light builds (0.3-1.6 s), the jaw drops and the beam burns 1.6-4.2 s with her trembling, then the head comes down.
    brace = dict(lower_body_pos=[0, -3, 0], left_leg=-9, right_leg=-9, upper_body=-8, left_arm=[-20, 0, -18], right_arm=[-20, 0, 18], tail=-4, **FLARE)
    # 0.3-1.5 s the light builds: she coils back, head thrown up, the jaw easing open; 1.6 s the head SNAPS down onto the target and the beam fires; 1.7-4.0 s she leans into it,
    # lowering and driving forward while the whole body shudders, the wings flutter and the tail lashes; the head lifts and she straightens 4.0-4.6 s.
    fire = dict(upper_body=5, neck=7, head=9, jaw=44, lower_body_pos=[0, -5, 0], left_leg=-14, right_leg=-14, left_arm=[-34, 0, -30], right_arm=[-34, 0, 30],
                left_wing=[0, 0, -42], right_wing=[0, 0, 42], bone2=[0, 0, -14], bone=[0, 0, 14], tail=-8, tail_2=-6, tail_3=-5)
    held = dict(upper_body=12, neck=10, head=12, jaw=46, lower_body_pos=[0, -6, 0], left_leg=-18, right_leg=-18, left_arm=[-40, 0, -34], right_arm=[-40, 0, 34],
                left_wing=[0, 0, -48], right_wing=[0, 0, 48], bone2=[0, 0, -18], bone=[0, 0, 18], tail=-11, tail_2=-9, tail_3=-8)
    amp = dict(upper_body=2.6, head=3.4, neck=1.8, lower_body_pos=[0, 0.9, 0], left_wing=[0, 0, 5], right_wing=[0, 0, -5], tail=[2, 0, 0], tail_2=[2.5, 0, 0], tail_3=[3, 0, 0],
               left_arm=[3, 0, 0], right_arm=[3, 0, 0], jaw=3)
    c['g_lava_beam'] = clip(4.6, P(0.3, **brace),
                            P(1.0, upper_body=-18, neck=-14, head=-22, jaw=14, lower_body_pos=[0, -4, 0], left_leg=-12, right_leg=-12),
                            P(1.45, upper_body=-28, neck=-22, head=-36, jaw=22, left_wing=[0, 0, -34], right_wing=[0, 0, 34], lower_body_pos=[0, -5, 0]),
                            P(1.6, True, **fire),
                            *hold(1.8, 4.0, fire, held, amp),
                            P(4.2, upper_body=-4, neck=-2, head=-6, jaw=10, lower_body_pos=[0, -2, 0], left_leg=-4, right_leg=-4),
                            P(4.45, True, upper_body=8, neck=6, head=10, jaw=0, left_wing=[0, 0, 0], right_wing=[0, 0, 0], lower_body_pos=[0, 0, 0]))
    hit('g_lava_beam', 1.6)
    # Nova Beam (5 s): wings spread wide, arms flung out, head level and jaw open: the beam sweeps all the way round her while she turns with it.
    c['g_nova_beam'] = clip(5.2, P(0.4, upper_body=-12, head=-10, jaw=12, left_arm=[-30, 0, -50], right_arm=[-30, 0, 50], lower_body_pos=[0, -2, 0], left_leg=-6, right_leg=-6,
                                   left_wing=[0, 0, -40], right_wing=[0, 0, 40], bone2=[0, 0, -14], bone=[0, 0, 14], tail=[-3, 0, 0]),
                            P(1.4, True, upper_body=-16, neck=-8, head=-12, jaw=40),
                            *shake(1.5, 4.6, upper_body=1.2, head=1.4, left_wing=[0, 0, -2], right_wing=[0, 0, 2]),
                            P(4.9, upper_body=2, head=0, jaw=0, left_wing=[0, 0, -4], right_wing=[0, 0, 4]))
    hit('g_nova_beam', 1.4)
    # Titan Stomp (2.4 s): right leg hauled up with the body rising and her arms thrown out (0-0.65 s), driven down at 0.7 s with the jaw cracking open and the tail cracking up; the left leg the same at 1.5 s.
    up = lambda leg, o: dict(**{leg: -72}, lower_body_pos=[0, 4, 0], upper_body=-18, head=-20, jaw=10, left_arm=[-36, 0, -32], right_arm=[-36, 0, 32], tail=5, tail_2=5, tail_3=5,
                             left_wing=[0, 0, -18], right_wing=[0, 0, 18])
    dn = lambda: dict(left_leg=0, right_leg=0, lower_body_pos=[0, -5, 0], upper_body=20, head=14, jaw=32, left_arm=[-8, 0, -4], right_arm=[-8, 0, 4], tail=-5, tail_2=-6, tail_3=-6,
                      left_wing=[0, 0, 10], right_wing=[0, 0, -10])
    c['g_titan_stomp'] = clip(2.6, P(0.3, upper_body=-8, lower_body_pos=[0, 1, 0]), P(0.55, **up('right_leg', 1)), P(0.64, **up('right_leg', 1)), P(0.7, True, **dn()), P(0.85, lower_body_pos=[0, 1.5, 0], upper_body=10), P(1.0, upper_body=4, head=0, jaw=4, lower_body_pos=[0, 0, 0], left_wing=[0, 0, 0], right_wing=[0, 0, 0]),
                              P(1.3, **up('left_leg', 1)), P(1.44, **up('left_leg', 1)), P(1.5, True, **dn()), P(1.7, lower_body_pos=[0, 1.5, 0], upper_body=10), P(2.1, upper_body=2, head=0, jaw=0, lower_body_pos=[0, 0, 0], left_wing=[0, 0, 0], right_wing=[0, 0, 0]))
    hit('g_titan_stomp', 0.7, 1.5)
    # Ember Rain (3.6 s): she rears back and beats her wings four times, each beat flinging embers up (0.6, 1.0, 1.4, 1.8 s), a last great beat and she comes down on her arms at 2.6 s as they fall.
    p = [P(0.3, upper_body=-26, neck=-14, head=-26, jaw=22, left_arm=[-38, 0, -20], right_arm=[-38, 0, 20], lower_body_pos=[0, 1, 0], tail=-5)]
    for i in range(4):
        t = 0.6 + i * 0.4
        p += [P(t, True, left_wing=[0, 0, 36], right_wing=[0, 0, -36], bone2=[0, 0, 20], bone=[0, 0, -20], lower_body_pos=[0, 3, 0]),
              P(t + 0.2, left_wing=[0, 0, -42], right_wing=[0, 0, 42], bone2=[0, 0, -18], bone=[0, 0, 18], lower_body_pos=[0, 0, 0])]
    p += [P(2.3, True, left_wing=[0, 0, 55], right_wing=[0, 0, -55], upper_body=-30, lower_body_pos=[0, 4, 0]),
          P(2.6, True, upper_body=22, neck=8, head=14, jaw=30, left_arm=[-10, 0, 0], right_arm=[-10, 0, 0], left_wing=[0, 0, -10], right_wing=[0, 0, 10], lower_body_pos=[0, -3, 0]),
          P(3.2, upper_body=4, head=2, jaw=0, lower_body_pos=[0, 0, 0], left_wing=[0, 0, 0], right_wing=[0, 0, 0])]
    c['g_ember_rain'] = clip(3.8, *p)
    hit('g_ember_rain', 0.6, 1.0, 1.4, 1.8, 2.6)
    return c


def build():
    data = json.load(open(ANIM))
    new = attacks()
    for k in [k for k in data['animations'] if k in new]:
        del data['animations'][k]
    data['animations'].update(new)
    json.dump(data, open(ANIM, 'w'), separators=(',', ':'))
    return new


if __name__ == '__main__':
    if '--check' in sys.argv:
        for k, v in attacks().items():
            print(k, v['animation_length'], 'hits', HITS.get(k))
    else:
        n = build()
        print('wrote %d clips: %s' % (len(n), ' '.join(n)))
