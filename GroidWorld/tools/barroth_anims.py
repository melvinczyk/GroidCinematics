#!/usr/bin/env python3
"""Barroth and Jade Barroth (Unnamed Monster: one model, one clip file) on the shared UM generator (tools/um_base.py). docs/beasts/BARROTH.md.

THE BRIEF
  Body: a Brute Wyvern on two thick legs, small fore arms, a huge mud-caked crown on its head, a heavy three-piece tail. It wallows in mud and
  wears it. Character: a stubborn, heavy rammer: slow to turn, unstoppable once going. Walk 1.6 b/s, run 7 (a brute: owner rule 3). The mod's
  own (kept): idle, walk, run, sleep, hit1 (head slam), hit2 (tail slam), hit3 (persecution: the long charge), hit4 (mud fling), hit5 (uppercut).
  Ours (additions): Hip Check (flanks), Quake Stomp (a stamp of one great foot under it); signatures: Mud Shake (it rears and shakes like a wet
  dog: clods of mud, or snow and ice on the Jade, flung all round it), Crown Plow (head down, crown in the dirt, it ploughs forward: a furrow of
  mud geysers bursting up behind its crown).

  python tools/barroth_anims.py [--check | --hits | --names];  python tools/regen_beast.py um/barroth barroth_anims.py
"""
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beastrig as br  # noqa: E402
from beastrig import B  # noqa: E402
import um_base as ub  # noqa: E402
from um_base import pp, mk, step, merge, shake  # noqa: E402

P = 'animation.barroth.'
GEO = os.path.join(br.RES, 'geo/um/barroth.geo.json')
ANIM = os.path.join(br.RES, 'animations/um/barroth.animation.json')
LEGS = [br.Leg('lh', ['left_leg', 'left_leg2', 'left_foot'], 'l', 'hind', 'ik', 'rest'),
        br.Leg('rh', ['right_leg', 'right_leg2', 'right_foot'], 'r', 'hind', 'ik', 'rest')]
N = br.Beast(GEO, 1.2, LEGS, 'body', 'chest', ['neck', 'neck2'], 'head', 'down_jaw', ['tail', 'tail2', 'tail3'], pelvis='body2')
ub.setup(P=P, N=N, walk=1.6, run=7.0, jaw='down_jaw', old=ub.OLD_GENERIC, gait={'walk_len': 1.6, 'run_len': 0.8})


def arms(beats, pts):
    """Both small arms raised (+ forward, degrees) together."""
    beats['b:left_arm:x'] = B(*[(t, -v) for t, v in pts])
    beats['b:right_arm:x'] = B(*[(t, -v) for t, v in pts])
    return beats


def attacks():
    a = {}
    # Hip Check: it swings its whole back half sideways into whatever is beside it, the tail following like a club
    L, H = 1.8, 0.75
    beats = pp(L, (0.45, {'crouch': 4, 'bend': 18, 'twist': 12, 'neck': 6, 'yaw': 14, 'shift': 0.5}),
               (H, {'crouch': 2, 'bend': -24, 'twist': -18, 'rootx': 10, 'yaw': -12, 'jaw': 24, 'shift': -0.6}, True),
               (H + 0.45, {'bend': -8, 'rootx': 10}), (L - 0.2, {}))
    beats['tail'] = B((0, 0), (0.45, 28), (H, -36), (H + 0.45, 14), (L, 0))
    mk(a, 'hip_check', L, H, merge(beats, step('rh', H - 0.05, 6, 0, 0.2)))
    # Quake Stomp: it leans onto one leg, hauls the other high, and stamps it down under itself
    L, H = 2.0, 0.9
    beats = pp(L, (0.5, {'crouch': 2, 'shift': -0.8, 'roll': -6, 'lean': -4, 'neck': -10, 'jaw': 20}),
               (H, {'crouch': 6, 'shift': 0.2, 'roll': 4, 'lean': 6, 'neck': 14, 'jaw': 4}, True), (H + 0.5, {'crouch': 3}), (L - 0.2, {}))
    beats['rh_y'] = B((0, 0), (0.25, 0), (0.6, 14), (H - 0.06, 14), (H, 0), (L, 0))
    beats['rh_z'] = B((0, 0), (0.6, -4), (H, -2), (L, 0))
    beats['tail'] = B((0, 0), (0.5, 12), (H, -10), (L, 0))
    mk(a, 'stomp', L, H, arms(beats, [(0, 0), (0.5, 30), (H, -10), (L - 0.2, 0)]))
    # Mud Shake (signature): it rears tall, then a wet dog's shake runs from the crown to the tail tip, mud flying off it all round
    L, H = 3.0, 1.2
    beats = pp(L, (0.6, {'crouch': 3, 'rear': 8, 'lean': -4, 'neck': -12, 'jaw': 30}), (H, {'rear': 10, 'neck': -14, 'jaw': 40}),
               (H + 1.1, {'rear': 8, 'neck': -10, 'jaw': 30}), (L - 0.3, {}))

    def wet(c, t, v):
        env = ub.ease_keys([(0, 0), (H - 0.1, 0), (H + 0.1, 1), (H + 1.0, 1), (H + 1.3, 0), (99, 0)], t)
        for k, b in enumerate(ub.spine_wave()):
            lag = 0.05 * k
            c.add(b, 'rotation', t, 2, (14 if k < 3 else 8 if k < 6 else 12) * math.sin(2 * math.pi * 5.0 * (t - lag)) * env)
    beats = arms(beats, [(0, 0), (0.6, 40), (H + 1.1, 40), (L - 0.3, 0)])
    a['mud_shake'] = br.act(N, L, beats, extra=wet)
    ub.HITS[P + 'mud_shake'] = (H + 0.2) / L
    # Crown Plow (signature, the wind-up of a DASH: its charge_run takes over): it lowers its crown to the ground, digs both feet in and drives
    L, H = 1.4, 0.8
    beats = pp(L, (0.5, {'crouch': 6, 'lean': 12, 'neck': 26, 'head': 10, 'jaw': 10, 'arch': 10}),
               (H, {'crouch': 4, 'lean': 16, 'neck': 30, 'head': 12, 'rootz': -8, 'arch': 6}, True), (L, {'crouch': 4, 'lean': 16, 'neck': 30, 'rootz': -10}), tail=0.01)
    beats['tail'] = B((0, 0), (0.5, -10), (L, 6))
    beats['tailp'] = B((0, 0), (0.5, 14), (L, 10))
    beats['lh_z'] = B((0, 0), (0.3, 0), (0.5, 4), (L, 4))
    mk(a, 'plow_windup', L, H, arms(beats, [(0, 0), (0.5, -20), (L, -20)]))
    return a


ub.ATTACKS.append(attacks)

if __name__ == '__main__':
    ub.main(GEO, ANIM)
