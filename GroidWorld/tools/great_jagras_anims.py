#!/usr/bin/env python3
"""Great Jagras (Unnamed Monster) on the shared UM generator (tools/um_base.py; Zinogre is the pilot: docs/beasts/ZINOGRE.md). docs/beasts/GREAT_JAGRAS.md.

THE BRIEF
  Body: a big iguana-like Fanged Wyvern on four sprawled legs, a long whip tail, a huge gullet: it swallows prey whole and its belly swells
  (`inflation`). Character: a bold pack leader, quick for its bulk: low and slinking, then a sudden lunge. Walk 2.2 b/s, run 8 (a lizard, not a cat).
  The mod's own (kept, restored by the chain): idle, walk, run, sleep, hit1 (the bloat and belly slam), hit2 (a hand swipe), hit3 (a tail slam).
  Ours (additions): Lunge Bite (in front), Hip Check (flanks); signatures: Belly Quake (gorged, it rears on its hind legs and flops its swollen
  belly down: stone pillars burst up in a ring, earth flung), Gorge Spit (it heaves and retches up a swallowed boulder at its prey).

  python tools/great_jagras_anims.py [--check | --hits | --names];  python tools/regen_beast.py um/great_jagras great_jagras_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beastrig as br  # noqa: E402
from beastrig import B  # noqa: E402
import um_base as ub  # noqa: E402
from um_base import pp, mk, step, merge, shake  # noqa: E402

P = 'animation.great_jagras.'
GEO = os.path.join(br.RES, 'geo/um/great_jagras.geo.json')
ANIM = os.path.join(br.RES, 'animations/um/great_jagras.animation.json')
LEGS = [br.Leg('lh', ['back_left_leg', 'back_left_leg2', 'back_left_leg3'], 'l', 'hind', 'ik', 'rest'),
        br.Leg('rh', ['back_right_leg', 'back_right_leg2', 'back_right_leg3'], 'r', 'hind', 'ik', 'rest'),
        br.Leg('lf', ['front_left_leg', 'front_left_leg2', 'front_left_leg3'], 'l', 'fore', 'ik', 'rest'),
        br.Leg('rf', ['front_right_leg', 'front_right_leg2', 'front_right_leg3'], 'r', 'fore', 'ik', 'rest')]
N = br.Beast(GEO, 1.4, LEGS, 'body', 'chest', ['neck'], 'head', 'down_jaw', ['tail', 'tail2', 'tail3'], pelvis='body2')
ub.setup(P=P, N=N, walk=2.2, run=8.0, jaw='down_jaw', old=ub.OLD_GENERIC)


# (no belly swell: the mod never scales `inflation`, a cube hidden inside the belly; scaled, it poked out as a flat box. 0.270)


def attacks():
    a = {}
    # Lunge Bite: it sinks low and slinks a half-step, then snaps forward the length of its neck, the fore paws stepping into it, the tail lashing late
    L, H = 1.6, 0.62
    beats = pp(L, (0.38, {'crouch': 5, 'lean': -4, 'arch': 8, 'neck': 6, 'jaw': 6, 'hipz': 3}),
               (H, {'crouch': 2, 'lean': 8, 'arch': -6, 'neck': -6, 'jaw': 52, 'hipz': -8, 'rootz': -10}, True),
               (H + 0.12, {'crouch': 3, 'lean': 6, 'neck': 2, 'jaw': 0, 'rootz': -12}), (H + 0.5, {'crouch': 2, 'rootz': -12, 'jaw': 10}), (L - 0.15, {}))
    beats['tail'] = B((0, 0), (0.38, 14), (H + 0.1, -18), (H + 0.4, 8), (L, 0))
    beats = merge(beats, step('lf', H, 7, -10, 0.2), step('rf', H + 0.08, 6, -9, 0.2))
    mk(a, 'lunge_bite', L, H, beats)
    # Hip Check: it swings its hips and the heavy root of its tail into whatever stands beside it
    L, H = 1.5, 0.6
    beats = pp(L, (0.35, {'crouch': 4, 'bend': 18, 'twist': 10, 'neck': 6, 'yaw': 12}),
               (H, {'crouch': 2, 'bend': -24, 'twist': -16, 'rootx': 8, 'yaw': -10, 'jaw': 20}, True), (H + 0.4, {'bend': -8, 'rootx': 8}), (L - 0.2, {}))
    beats['tail'] = B((0, 0), (0.35, 26), (H, -34), (H + 0.4, 12), (L, 0))
    beats = merge(beats, step('rh', H - 0.05, 6, 0, 0.18))
    mk(a, 'hip_check', L, H, beats)
    # Belly Quake (signature): gorged, it rears onto its hind legs, belly swelling, fore paws paddling, then throws its whole swollen weight down
    L, H = 3.2, 1.55
    beats = pp(L, (0.6, {'crouch': 4, 'lean': -3, 'neck': 10, 'jaw': 10}),
               (1.15, {'rear': 22, 'lean': -6, 'neck': -22, 'jaw': 40, 'arch': -10}), (H - 0.12, {'rear': 26, 'lean': -8, 'neck': -26, 'jaw': 46, 'arch': -12}),
               (H, {'rear': 0, 'lean': 10, 'crouch': 9, 'neck': 18, 'jaw': 8, 'arch': 14}, True), (H + 0.6, {'crouch': 5, 'lean': 4, 'neck': 8}), (L - 0.2, {}))
    beats['lf_y'] = B((0, 0), (1.0, 0), *[(1.1 + k * 0.1, 6 if k % 2 else 2) for k in range(4)], (H, 0), (L, 0))
    beats['rf_y'] = B((0, 0), (1.0, 0), *[(1.1 + k * 0.1, 2 if k % 2 else 6) for k in range(4)], (H, 0), (L, 0))
    beats['tail'] = B((0, 0), (1.15, -18), (H, 22), (H + 0.5, -8), (L, 0))
    beats['tailp'] = B((0, 0), (1.15, 18), (H, -12), (L, 0))
    a['belly_quake'] = br.act(N, L, beats)
    ub.HITS[P + 'belly_quake'] = H / L
    # Gorge Spit (signature): it gags, the gullet heaving twice up the neck, then retches a swallowed boulder out at its prey, recoiling
    L, H = 2.8, 1.35
    beats = pp(L, (0.4, {'crouch': 3, 'lean': 3, 'neck': 14, 'jaw': 6, 'arch': 10}), (0.75, {'neck': -6, 'jaw': 26, 'arch': -4, 'lean': -2}),
               (1.05, {'neck': 16, 'jaw': 8, 'arch': 12, 'lean': 4}), (H, {'neck': -22, 'jaw': 66, 'lean': -6, 'arch': -8, 'rootz': 6, 'crouch': 1}, True),
               (H + 0.35, {'neck': -8, 'jaw': 40, 'rootz': 6}), (H + 0.9, {'neck': 6, 'jaw': 6, 'rootz': 6}), (L - 0.2, {}))
    beats['hroll'] = B((0, 0), *shake(H + 0.4, H + 0.9, 8, 0.1), (L, 0))
    beats['tail'] = B((0, 0), (0.75, 10), (1.05, -10), (H, 14), (L, 0))
    a['gorge_spit'] = br.act(N, L, beats)
    ub.HITS[P + 'gorge_spit'] = H / L
    return a


ub.ATTACKS.append(attacks)

if __name__ == '__main__':
    ub.main(GEO, ANIM)
