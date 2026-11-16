#!/usr/bin/env python3
"""Great Girros (Unnamed Monster) on the shared UM generator (tools/um_base.py; Zinogre is the pilot). docs/beasts/GREAT_GIRROS.md.

THE BRIEF
  Body: a lean Fanged Wyvern on four long legs, a big paralytic-fanged head with a hooded neck pouch (`neck_down`) and side frills, a stiff tail.
  Character: a quick, twitchy pack leader, all darting feints and hops: walk 2.8 b/s, run 11 (agile: owner rule 3). The mod's own (kept): idle, walk,
  hit1 (bite), hit2 (tail whirl), hit3 (the long rampage), roar (calls the pack), sleep.
  Ours (additions): Lunge Bite (a long, low paralytic lunge), Tail Sweep (a half turn, the stiff tail swept through a flank); signatures: Venom
  Volley (frills flared, the pouch pumping, it lobs three globs of paralytic slime at marked spots round its prey), Ambush Leap (it crouches
  flat, springs high over the ground and lands fangs-first on its prey: a burst of earth and a paralysing bite).

  python tools/great_girros_anims.py [--check | --hits | --names];  python tools/regen_beast.py um/great_girros great_girros_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beastrig as br  # noqa: E402
from beastrig import B  # noqa: E402
import um_base as ub  # noqa: E402
from um_base import pp, mk, step, merge, shake  # noqa: E402

P = 'animation.great_girros.'
GEO = os.path.join(br.RES, 'geo/um/great_girros.geo.json')
ANIM = os.path.join(br.RES, 'animations/um/great_girros.animation.json')
LEGS = [br.Leg('lh', ['back_left_leg', 'back_left_leg2'], 'l', 'hind', 'ik', 'rest'),
        br.Leg('rh', ['back_right_leg', 'back_right_leg2'], 'r', 'hind', 'ik', 'rest'),
        br.Leg('lf', ['front_left_leg', 'front_left_leg2'], 'l', 'fore', 'ik', 'back'),
        br.Leg('rf', ['front_right_leg', 'front_right_leg2'], 'r', 'fore', 'ik', 'back')]
N = br.Beast(GEO, 1.1, LEGS, 'body', 'bone', ['neck', 'neck2'], 'head', 'downjaw', ['tail', 'tail2'], pelvis='body2')
ub.setup(P=P, N=N, walk=2.8, run=11.0, jaw='downjaw', old=ub.OLD_GENERIC)


def frills(beats, pts):
    """Both side frills flared out (+, degrees) and the throat pouch dropped with them."""
    beats['b:decoration:y'] = B(*[(t, -v) for t, v in pts])
    beats['b:decoration2:y'] = B(*[(t, v) for t, v in pts])
    beats['b:neck_down:x'] = B(*[(t, 0.4 * v) for t, v in pts])
    return beats


def attacks():
    a = {}
    # Lunge Bite: it drops its head level with the ground, gathers, and shoots forward a body length, jaws gaping, the fore paws striding into it
    L, H = 1.5, 0.55
    beats = pp(L, (0.32, {'crouch': 6, 'lean': -3, 'arch': 10, 'neck': 4, 'jaw': 10, 'hipz': 4}),
               (H, {'crouch': 1, 'lean': 7, 'arch': -8, 'neck': -10, 'jaw': 58, 'hipz': -10, 'rootz': -16}, True),
               (H + 0.1, {'crouch': 2, 'neck': 0, 'jaw': 0, 'rootz': -18}), (H + 0.5, {'crouch': 2, 'rootz': -18, 'jaw': 12}), (L - 0.15, {}))
    beats['tail'] = B((0, 0), (0.32, 12), (H + 0.1, -16), (H + 0.4, 8), (L, 0))
    beats = merge(beats, step('lf', H - 0.05, 8, -12, 0.2), step('rf', H + 0.05, 7, -12, 0.2))
    mk(a, 'lunge_bite', L, H, frills(beats, [(0, 0), (0.32, 20), (H + 0.3, 30), (L - 0.15, 0)]))
    # Tail Sweep: a hop-turn of a half circle on its fore paws, the stiff tail swept flat through whatever is at its flank
    L, H = 1.6, 0.68
    beats = pp(L, (0.35, {'crouch': 5, 'bend': 16, 'neck': 6, 'yaw': 14}), (H, {'crouch': 2, 'bend': -18, 'yaw': -12, 'jaw': 20}, True),
               (H + 0.4, {'crouch': 3, 'bend': -6}), (L - 0.2, {}))
    beats['rootyaw'] = B((0, 0), (0.35, -10), (H + 0.1, 150), (H + 0.5, 170), (L, 180))
    beats['tail'] = B((0, 0), (0.35, 30), (H, -40), (H + 0.4, -20), (L, 0))
    beats['tailp'] = B((0, 0), (0.35, -8), (H, 6), (L, 0))
    mk(a, 'tail_sweep', L, H, beats)
    # Venom Volley (signature): frills flared, the pouch pumping, three lobbing heaves of the head, a glob of paralytic slime thrown with each
    L, H = 3.0, 1.0
    th = [H, H + 0.55, H + 1.1]
    poses = [(0.5, {'crouch': 3, 'neck': 10, 'jaw': 10, 'arch': 8})]
    for t in th:
        poses += [(t - 0.28, {'neck': 14, 'jaw': 16, 'lean': 2, 'arch': 10}), (t, {'neck': -24, 'jaw': 60, 'lean': -6, 'arch': -6, 'crouch': 1}, True)]
    poses += [(th[-1] + 0.5, {'neck': 4, 'jaw': 18}), (L - 0.2, {})]
    beats = pp(L, *poses)
    beats['tail'] = B((0, 0), *[(t, 12 if k % 2 else -12) for k, t in enumerate(th)], (L, 0))
    a['venom_volley'] = br.act(N, L, frills(beats, [(0, 0), (0.5, 34), (th[-1] + 0.4, 34), (L - 0.2, 0)]))
    ub.HITS[P + 'venom_volley'] = H / L
    # Ambush Leap (signature, LEAP): flat to the ground, the hind legs bunched; a spring high and long, fore paws reaching, it lands fangs-first
    L, H, up = 2.4, 0.95, 0.5
    beats = pp(L, (0.38, {'crouch': 7, 'lean': 3, 'arch': 12, 'neck': 8, 'jaw': 6, 'hipz': 4}),
               (up, {'crouch': -2, 'lean': -10, 'arch': -10, 'neck': -14, 'jaw': 30}, True),
               (H - 0.05, {'crouch': 3, 'lean': 10, 'arch': 4, 'neck': 6, 'jaw': 60}), (H + 0.08, {'crouch': 7, 'lean': 8, 'neck': 14, 'jaw': 0}, True),
               (H + 0.6, {'crouch': 3, 'neck': 6, 'jaw': 10}), (L - 0.2, {}))
    beats['rooty'] = B((0, 0), (up, 0), (up + 0.22, 18), (H - 0.1, 6), (H, 0), (L, 0))
    beats['rootz'] = B((0, 0), (up, 0), (H, -40), (L, -40))
    beats['tail'] = B((0, 0), (up, -10), (H, 14), (H + 0.4, -6), (L, 0))
    beats['tailp'] = B((0, 0), (up, 16), (H, -10), (L, 0))
    beats['lf_z'] = B((0, 0), (up, 0), (up + 0.2, -10), (H, 0), (L, 0))
    beats['rf_z'] = B((0, 0), (up, 0), (up + 0.22, -10), (H, 0), (L, 0))
    a['ambush_leap'] = br.act(N, L, frills(beats, [(0, 0), (0.38, 26), (H + 0.3, 30), (L - 0.2, 0)]))
    ub.HITS[P + 'ambush_leap'] = up / L
    return a


ub.ATTACKS.append(attacks)

if __name__ == '__main__':
    ub.main(GEO, ANIM)
