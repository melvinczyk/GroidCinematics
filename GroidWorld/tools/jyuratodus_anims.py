#!/usr/bin/env python3
"""Jyuratodus (Unnamed Monster) on the shared UM generator (tools/um_base.py). docs/beasts/JYURATODUS.md.

THE BRIEF
  Body: a two-legged Piscine Wyvern that swims through mud: a long fish's body with dorsal fins, small fin-arms, a long neck and a gaping, toothed
  jaw, a finned tail. Out of the mud it is ungainly: a heavy, rolling waddle. Walk 1.6 b/s, run 6.5 (owner rule 3). The mod's own (kept): idle,
  walk, sprint, sleep, mud (its mud-coat), on_mud_sub / on_mud_full, mud_hit1 (mud ball barrage), mud_hit2 (mud wave), hit1 (tail slam),
  hit2 (bite), hit3 (mud splash).
  Ours (additions): Hip Check (flanks), Belly Flop (it rears and drops its whole length on what is in front of it); signatures: Geyser Field (it
  rears and beats the ground with its tail: mud geysers burst up on and round its prey, one after another), Mud Dive (it dives head first into the
  ground, gone, and bursts up under its prey in a fountain of mud).

  python tools/jyuratodus_anims.py [--check | --hits | --names];  python tools/regen_beast.py um/jyuratodus jyuratodus_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beastrig as br  # noqa: E402
from beastrig import B  # noqa: E402
import um_base as ub  # noqa: E402
from um_base import pp, mk, step, merge, shake  # noqa: E402

P = 'animation.jyuratodus.'
GEO = os.path.join(br.RES, 'geo/um/jyuratodus.geo.json')
ANIM = os.path.join(br.RES, 'animations/um/jyuratodus.animation.json')
LEGS = [br.Leg('lh', ['left_leg', 'left_leg2', 'left_foot'], 'l', 'hind', 'ik', 'rest'),
        br.Leg('rh', ['right_leg', 'right_leg2', 'right_foot'], 'r', 'hind', 'ik', 'rest')]
N = br.Beast(GEO, 1.1, LEGS, 'body', 'chest', ['neck', 'neck2'], 'head', 'downjaw', ['tail', 'tail2'], pelvis='pelvis')
ub.setup(P=P, N=N, walk=1.6, run=6.5, jaw='downjaw', old=ub.OLD_GENERIC, gait={'walk_len': 1.6, 'run_len': 0.8})


def fins(beats, pts):
    """The fin-arms flared out (+, degrees) and the head fins spread with them."""
    beats['b:left_arm:z'] = B(*[(t, -v) for t, v in pts])
    beats['b:right_arm:z'] = B(*[(t, v) for t, v in pts])
    beats['b:left_headfin:y'] = B(*[(t, 0.5 * v) for t, v in pts])
    beats['b:right_headfin:y'] = B(*[(t, -0.5 * v) for t, v in pts])
    return beats


def attacks():
    a = {}
    # Hip Check: its whole heavy body swung sideways, the tail whipping round after it
    L, H = 1.8, 0.75
    beats = pp(L, (0.45, {'crouch': 3, 'bend': 18, 'twist': 12, 'neck': 6, 'yaw': 14, 'shift': 0.5}),
               (H, {'crouch': 2, 'bend': -24, 'twist': -18, 'rootx': 10, 'yaw': -12, 'jaw': 24, 'shift': -0.6}, True),
               (H + 0.45, {'bend': -8, 'rootx': 10}), (L - 0.2, {}))
    beats['tail'] = B((0, 0), (0.45, 30), (H, -38), (H + 0.45, 14), (L, 0))
    mk(a, 'hip_check', L, H, fins(merge(beats, step('rh', H - 0.05, 6, 0, 0.2)), [(0, 0), (0.45, 20), (H, 40), (L - 0.2, 0)]))
    # Belly Flop: it rears high on its hind legs, fins spread, and drops its whole length forward onto its belly, then shoves itself back up
    L, H = 2.6, 1.15
    beats = pp(L, (0.75, {'rear': 18, 'lean': -8, 'neck': -24, 'jaw': 40, 'arch': -10}), (H - 0.1, {'rear': 22, 'lean': -10, 'neck': -26, 'jaw': 46}),
               (H, {'rear': 0, 'lean': 18, 'crouch': 8, 'neck': 18, 'jaw': 6, 'arch': 12, 'rootz': -10}, True),
               (H + 0.7, {'crouch': 5, 'lean': 10, 'neck': 10, 'rootz': -10}), (L - 0.2, {'rootz': -10}))
    beats['rootz'] = B((0, 0), (H - 0.1, 0), (H, -10), (L, -10))
    beats['tail'] = B((0, 0), (0.75, -14), (H, 20), (H + 0.5, -6), (L, 0))
    beats['tailp'] = B((0, 0), (0.75, 18), (H, -14), (L, 0))
    mk(a, 'belly_flop', L, H, fins(beats, [(0, 0), (0.75, 50), (H, -10), (H + 0.6, 10), (L - 0.2, 0)]))
    # Geyser Field (signature): it rears, neck thrown back, and beats the ground three times with its tail; mud geysers answer round its prey
    L, H = 3.2, 1.0
    th = [H, H + 0.6, H + 1.2]
    poses = [(0.5, {'rear': 10, 'lean': -6, 'neck': -18, 'jaw': 30, 'arch': -6})]
    for t in th:
        poses += [(t - 0.25, {'rear': 14, 'neck': -22, 'jaw': 44, 'lean': -8}), (t, {'rear': 8, 'neck': -10, 'jaw': 20, 'lean': -2, 'crouch': 3}, True)]
    poses += [(th[-1] + 0.6, {'rear': 4, 'neck': -4, 'jaw': 10}), (L - 0.2, {})]
    beats = pp(L, *poses)
    beats['tailp'] = B((0, 0), *sum([[(t - 0.25, -30), (t, 22)] for t in th], []), (th[-1] + 0.5, 0), (L, 0))
    beats['tail'] = B((0, 0), *[(t, 14 if k % 2 else -14) for k, t in enumerate(th)], (L, 0))
    a['geyser_field'] = br.act(N, L, fins(beats, [(0, 0), (0.5, 46), (th[-1] + 0.5, 46), (L - 0.2, 0)]))
    ub.HITS[P + 'geyser_field'] = H / L
    # Mud Dive (signature): it rears, then pitches forward in a short arcing dive and is gone (vis 0) the instant its snout meets the ground, into a
    # burst of mud (Java: UmNewMoves.mudDive); it bursts up out of a mud geyser under its prey, arcs through the air and crashes down
    L, dive, gone, up = 3.6, 0.6, 1.0, 2.3
    beats = pp(L, (0.45, {'rear': 10, 'lean': -6, 'neck': -14, 'jaw': 20, 'crouch': 4}),
               (gone, {'rear': 0, 'lean': 24, 'neck': 20, 'jaw': 36, 'arch': -8, 'crouch': 0}, True),
               (up + 0.2, {'lean': -18, 'neck': -22, 'jaw': 56, 'arch': -12}), (up + 0.55, {'lean': 14, 'neck': 14, 'jaw': 10, 'crouch': 8}, True),
               (up + 0.95, {'crouch': 4, 'neck': 6}), (L - 0.2, {}))
    beats['rooty'] = B((0, 0), (dive, 0), (dive + 0.2, 8), (gone, 0), (up - 0.02, 0), (up, 20), (up + 0.25, 14), (up + 0.55, 0), (L, 0))
    beats['rootz'] = B((0, 0), (dive, 0), (gone, -16), (gone + 0.01, 0), (L, 0))
    beats['vis'] = B((0, 1), (gone - 0.02, 1), (gone, 0), (up - 0.02, 0), (up, 1), (L, 1))
    beats['tailp'] = B((0, 0), (dive, 20), (gone, 30), (up + 0.2, -20), (up + 0.55, 10), (L, 0))
    a['mud_dive'] = br.act(N, L, fins(beats, [(0, 0), (0.45, 30), (gone, -30), (up, 40), (up + 0.6, 10), (L - 0.2, 0)]))
    ub.HITS[P + 'mud_dive'] = gone / L
    return a


ub.ATTACKS.append(attacks)

if __name__ == '__main__':
    ub.main(GEO, ANIM)
