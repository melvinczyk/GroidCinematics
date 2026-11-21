#!/usr/bin/env python3
"""Kinghog's added clips (docs/beasts/KOTM_OVERHAUL.md): plain keyframes on the mod's own bones, in the style of the mod's own attacks.

The mod's animations are NEVER replaced (owner, 2026-11-17): this file only adds clips under new `g_` names to the shipped animation file and leaves every other
clip byte for byte as it was. No re-rig: the legs and gauntlets are single static blocks and stay so. Only body, head and arms are ever keyed, exactly the bones
the mod's own idle / roar / attack_1 key (its legs, ears and gauntlets are never moved by a clip of ours). Values are file degrees as the mod writes them:
body 30 / arms -30 is its hunched stance, arms -170 are overhead, a positive body x pitches the front down.

    python tools/kinghog_fk.py            # writes the clips into animations/kotm/kc/kinghog.animation.json
    python tools/kinghog_fk.py --check    # lists them and their hit times

A pose is P(time, snap, B=body, H=head, A=both arms / AL / AR, By=body yaw, Bz=body roll, body_pos=[x, y, z]): what a pose does not name keeps its last value
(the stance at first); `snap` makes the move INTO this pose accelerate (a blow lands at speed), otherwise it eases in and out.
"""
import json
import os
import sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fk_polish import polish

HERE = os.path.dirname(os.path.abspath(__file__))
ANIM = os.path.join(HERE, '..', 'src/main/resources/assets/groidcinematics/animations/kotm/kc/kinghog.animation.json')

STANCE = {'body': [30, 0, 0], 'head': [0, 0, 0], 'left_arm': [-30, 0, 0], 'right_arm': [-30, 0, 0], 'body.pos': [0, 0, 0]}
FPS = 40


def P(t, snap=False, B=None, H=None, A=None, AL=None, AR=None, By=0, Bz=0, **pos):
    """One pose: B body pitch, H head pitch, A both arms (AL / AR one), By body yaw, Bz body roll; body_pos the body's offset."""
    d = {}
    if B is not None or By or Bz:
        d['body'] = [30 if B is None else B, By, Bz]
    if H is not None:
        d['head'] = [H, 0, 0]
    if A is not None or AL is not None:
        d['left_arm'] = [AL if AL is not None else A, 0, 0]
    if A is not None or AR is not None:
        d['right_arm'] = [AR if AR is not None else A, 0, 0]
    for k, v in pos.items():
        d[k.replace('_', '.')] = v
    return t, d, snap


def sample(L, poses):
    """{bone: {'rotation'|'position': {time: [x, y, z]}}} for the bones the poses name, eased between them (a snap pose accelerates in)."""
    used = {b for _, d, _ in poses for b in d}
    state = {k: list(v) for k, v in STANCE.items()}
    keys = [(0.0, {k: list(v) for k, v in state.items()}, False)]
    for t, d, snap in poses:
        for k, v in d.items():
            state[k] = list(v)
        keys.append((t, {k: list(v) for k, v in state.items()}, snap))
    keys.append((L, {k: list(v) for k, v in STANCE.items()}, False))
    out = {}
    n = int(round(L * FPS))
    for i in range(n + 1):
        t = L * i / n
        j = min(max(k for k in range(len(keys)) if keys[k][0] <= t + 1e-9), len(keys) - 2)
        (t0, a, _), (t1, b, snap) = keys[j], keys[j + 1]
        u = 0.0 if t1 <= t0 else min(1.0, max(0.0, (t - t0) / (t1 - t0)))
        e = u ** 3 if snap else u * u * (3 - 2 * u)
        for bone in a:
            if bone not in used:
                continue   # never named by the clip: left to the mod's own motion
            v = [a[bone][c] + (b[bone][c] - a[bone][c]) * e for c in range(3)]
            name, ch = (bone[:-4], 'position') if bone.endswith('.pos') else (bone, 'rotation')
            out.setdefault(name, {}).setdefault(ch, {})['%.4f' % t] = [round(x, 3) for x in v]
    return out


def clip(L, *poses):
    return {'animation_length': L, 'bones': sample(L, polish(list(poses), STANCE, L))}


HITS = {}


def hit(name, *ts):
    HITS[name] = ts


def attacks():
    c = {}
    # Overhand (k_slam's replacement): rears back with both gauntlets high, trembles, hammers down at 0.75 s.
    c['g_overhand'] = clip(1.8, P(0.25, B=10, H=-20, A=-110), P(0.55, B=-15, H=-35, A=-172), P(0.66, B=-17, H=-36, A=-175),
                           P(0.75, True, B=52, H=22, A=-8, body_pos=[0, -3, -4]), P(0.95, B=40, H=14, A=-22, body_pos=[0, -2, -2]), P(1.3, B=34, H=4, A=-28))
    hit('g_overhand', 0.75)
    # Grab and beat: a one-armed snatch at 0.5, hauled overhead, beaten into the ground at 1.35 and 2.25, thrown at 2.7.
    c['g_grab_beat'] = clip(2.9, P(0.3, B=45, H=10, AR=-75, AL=-50, By=-12), P(0.5, True, B=55, H=20, AR=-35, AL=-40, By=-8, body_pos=[0, -3, -3]),
                            P(1.1, B=-10, H=-30, AR=-165, AL=-160, By=0), P(1.35, True, B=55, H=22, A=-15, body_pos=[0, -3, -4]),
                            P(1.9, B=-10, H=-30, A=-165, body_pos=[0, 0, 0]), P(2.25, True, B=55, H=22, A=-15, body_pos=[0, -3, -4]),
                            P(2.55, B=-5, H=-25, A=-170, body_pos=[0, 0, 0]), P(2.7, True, B=40, H=12, A=-40, body_pos=[0, -2, -3]))
    hit('g_grab_beat', 0.5, 1.35, 2.25, 2.7)
    # Chest beat: up on its hind legs, fists on its chest four times (0.35, 0.75, 1.15, 1.55 s), a roar between.
    p = [P(0.15, B=-5, H=-25, A=-100)]
    for i, t in enumerate((0.35, 0.75, 1.15, 1.55)):
        s = 1 if i % 2 else -1
        p += [P(t, True, B=-12, H=-30 + 4 * i, A=-58, By=8 * s), P(t + 0.2, B=-18, H=-36, A=-140, By=0)]
    p += [P(1.9, B=20, H=0, A=-45)]
    c['g_chest_beat'] = clip(2.2, *p)
    hit('g_chest_beat', 0.35, 0.75, 1.15, 1.55)
    # Charge windup (k_lunge's replacement): rakes the ground with a gauntlet twice, drops its shoulders, bursts into the run at 0.5 s.
    c['g_charge_windup'] = clip(1.2, P(0.18, B=42, H=12, AL=-85, AR=-20), P(0.36, B=44, H=12, AR=-85, AL=-20), P(0.5, True, B=58, H=16, A=-45), P(0.7, B=52, A=-50))
    hit('g_charge_windup', 0.5)
    # Pillar toss (k_throw's replacement): bent double to tear it out (0.2 s), hauled overhead, thrown end first at 1.1 s.
    c['g_hurl'] = clip(1.9, P(0.2, B=62, H=25, A=-25), P(0.7, B=15, H=0, A=-120), P(1.0, B=-10, H=-25, A=-168), P(1.1, True, B=48, H=18, A=-40, body_pos=[0, -2, -3]), P(1.5, B=38, A=-25))
    hit('g_hurl', 1.1)
    # The club (k_club's replacement, 3.4 s): forehand at 0.55, backhand at 1.35, overhead at 2.25, thrown at 3.0.
    c['g_club'] = clip(3.4, P(0.2, B=25, H=-10, A=-110, By=38), P(0.55, True, B=38, H=10, A=-70, By=-35), P(0.95, B=30, A=-85, By=-28), P(1.35, True, B=38, H=10, A=-70, By=38),
                       P(1.85, B=-12, H=-30, A=-170, By=0), P(2.25, True, B=55, H=22, A=-12, body_pos=[0, -3, -4]), P(2.7, B=22, H=0, A=-120, By=20, body_pos=[0, 0, 0]),
                       P(3.0, True, B=45, H=12, A=-45, By=-28))
    hit('g_club', 0.55, 1.35, 2.25, 3.0)
    # Stamp (the move against whatever is under it): rears back with both gauntlets raised, then the whole weight comes down at 0.65 s (the legs stay planted, as in the mod's own attacks).
    c['g_stomp'] = clip(1.1, P(0.25, B=-5, H=-20, A=-110), P(0.65, True, B=45, H=20, A=-20, body_pos=[0, -3, -3]), P(0.9, B=36, A=-28))
    hit('g_stomp', 0.65)
    # Quake Drum (new): up on its hind legs, both gauntlets hammered into the ground (0.7, 1.2, 1.7 s: a fissure lane each), a great raise, and the crater blow at 2.3 s.
    c['g_quake_drum'] = clip(2.9, P(0.3, B=-5, H=-20, A=-100), P(0.7, True, B=50, H=20, A=-10, body_pos=[0, -3, -4]), P(0.95, B=-8, H=-22, A=-150, body_pos=[0, 0, 0]),
                             P(1.2, True, B=50, H=20, A=-10, body_pos=[0, -3, -4]), P(1.45, B=-10, H=-24, A=-155, body_pos=[0, 0, 0]), P(1.7, True, B=50, H=20, A=-10, body_pos=[0, -3, -4]),
                             P(2.0, B=-16, H=-32, A=-172, body_pos=[0, 0, 0]), P(2.3, True, B=60, H=26, A=-5, body_pos=[0, -4, -5]), P(2.6, B=40, A=-25))
    hit('g_quake_drum', 0.7, 1.2, 1.7, 2.3)
    # Anvil Toss (new): bent double to wrench the anvil out of the ground (0.4 s), hauled overhead, hurled at 1.4 s.
    c['g_anvil_toss'] = clip(2.5, P(0.4, B=62, H=25, A=-22), P(0.9, B=10, H=0, A=-120), P(1.3, B=-12, H=-28, A=-170), P(1.4, True, B=48, H=18, A=-40, body_pos=[0, -2, -3]), P(1.9, B=36, A=-25, body_pos=[0, 0, 0]))
    hit('g_anvil_toss', 1.4)
    # Skullcrack Dive (new): crouches (0.5 s), leaps (0.6 s) with its gauntlets high, and comes down knuckles first at 1.9 s.
    c['g_skullcrack'] = clip(3.4, P(0.5, B=60, H=22, A=-20, body_pos=[0, -4, 0]), P(0.6, True, B=-18, H=-30, A=-170, body_pos=[0, 4, 0]), P(1.0, B=-10, H=-20, A=-150), P(1.7, B=20, H=8, A=-110),
                           P(1.9, True, B=62, H=24, A=-8, body_pos=[0, -5, -6]), P(2.6, B=38, A=-25, body_pos=[0, 0, 0]))
    hit('g_skullcrack', 0.6, 1.9)
    # Nether Rend (new): both gauntlets raised wide, a claw down through the air at 1.0 s (the rift opens), raised again, a second rake at 1.6 s.
    c['g_nether_rend'] = clip(3.0, P(0.5, B=15, H=-10, A=-60), P(0.8, B=-8, H=-26, A=-168), P(1.0, True, B=48, H=16, A=-18, body_pos=[0, -3, -3]), P(1.3, B=-10, H=-26, A=-170, body_pos=[0, 0, 0]),
                              P(1.6, True, B=55, H=22, A=-12, body_pos=[0, -3, -4]), P(2.2, B=40, A=-25, body_pos=[0, 0, 0]))
    hit('g_nether_rend', 1.0, 1.6)
    # Ground Pound (3.0 s): both fists up, then driven down three times (0.6, 1.1, 1.55 s), each harder and with the body rocking further, a great overhead pound at 2.2 s.
    up = lambda k: dict(B=-2 - 3 * k, H=-24, A=-150 - 6 * k, body_pos=[0, 1.5, 0])
    dn = lambda k: dict(B=40 + 5 * k, H=14, A=-26, body_pos=[0, -3.5, -3.5 - k])
    c['g_pound'] = clip(3.0, P(0.3, **up(0)), P(0.6, True, **dn(0)), P(0.85, **up(1)), P(1.1, True, **dn(1)), P(1.3, **up(2)), P(1.55, True, **dn(2)),
                        P(1.95, B=-12, H=-34, A=-175, body_pos=[0, 3, 0]), P(2.2, True, B=52, H=22, A=-20, body_pos=[0, -4.5, -5]), P(2.7, B=34, H=0, A=-30, body_pos=[0, 0, 0]))
    hit('g_pound', 0.6, 1.1, 1.55, 2.2)
    # Tantrum (2.8 s): fists hammered alternately, left and right, six times (0.5 s on, 0.3 s apart) with the body twisting behind each.
    p = [P(0.2, B=36, H=-10, A=-120)]
    for i in range(6):
        t = 0.5 + 0.3 * i
        l = i % 2 == 0
        p += [P(t, True, B=44, By=(-12 if l else 12), H=14, AL=(-20 if l else -125), AR=(-125 if l else -20), body_pos=[0, -2.5, -2])]
    p += [P(2.5, B=34, By=0, H=0, A=-30, body_pos=[0, 0, 0])]
    c['g_tantrum'] = clip(2.8, *p)
    hit('g_tantrum', *[0.5 + 0.3 * i for i in range(6)])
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
