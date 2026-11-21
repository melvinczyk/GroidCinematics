#!/usr/bin/env python3
"""The ported beasts' (M3H, Unnamed Monster) extra attack animations: the close fighting their originals lacked, written over each model's own bones.

    python tools/gen_beast_anims.py              # every beast
    python tools/gen_beast_anims.py um/zinogre   # one

Each beast had 3-6 attack clips. These templates (bone roles in ROLES) give every one the same body language, in its own shape:

  g_claw_l / g_claw_r     leans in and rakes a forelimb down across (a wyvern its wing, a biped with stub arms its foot)   hit 0.40
  g_bite_low              drops its head to the ground and snaps                                                           hit 0.42
  g_headbutt              rears its head back, then rams it down and forward, the body lunging                             hit 0.44
  g_kick_l / g_kick_r     pitches forward and kicks a hind leg out behind                                                  hit 0.43
  g_tail_l / g_tail_r     winds its hips and whips the tail round one flank, root to tip                                   hit 0.50
  g_hip_l / g_hip_r       sinks, then throws its trunk sideways                                                            hit 0.41
  g_stomp                 rears its front (a biped: lifts a foot) and crashes down                                         hit 0.50
  g_rear_slam             rears up high and slams its whole fore body onto the ground ahead                                hit 0.51
  g_spin                  low, limbs and tail flung out: the pose of a full turn (the entity turns in Java)                hit 0.21
  g_pounce                crouches, springs: stretched in the air                                                         hit 0.33
  g_hop_l / g_hop_r       a quick crouch and sideways hop (repositioning; the entity moves in Java)                        hit 0.32

The hit fractions are fixed per template: BeastKits uses them. Lengths are authored seconds; the "procedure" controller plays them at the
family's TEMPO (1.7) after FLOW (0.7): a claw is 0.62 s from start to rest and lands at 0.25 s. Motion never stops at a key (env: Catmull-Rom), and the head and tail lag the body. Rotations in Bedrock's sense (tools/gen_kotm_anims.py): -x swings a hanging limb forward,
+x tips a forward part down (head, jaw, the body's front) and a backward one up (the tail), z rolls, y yaws. Clips go into each beast's own animation file (its rig reads that file on
the server, so the hit zones follow these poses), one line each, named g_* (M3H) or animation.<model>.g_* (Unnamed); a rerun replaces them and leaves
the original clips byte for byte. Check them in Blockbench: python tools/bb_beast.py strip <out.png> <model> <clip>.
"""
import json
import math
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from gen_kotm_anims import A, R  # noqa: E402

FLOW = 0.7   # every clip is played in this much of its authored time (and the procedure controller's TEMPO on top)


def env(t, keys):
    """A curve through [(time, value)] that keeps moving through its keys (Catmull-Rom: each key's slope from its neighbours), at rest only at its
    first and last. GROID 0.199: smoothstep between keys stopped the motion dead at every key: the beasts paused before, during and after each blow."""
    if t <= keys[0][0]:
        return keys[0][1]
    if t >= keys[-1][0]:
        return keys[-1][1]
    n = len(keys)

    def slope(i):
        if i == 0 or i == n - 1:
            return 0.0
        return (keys[i + 1][1] - keys[i - 1][1]) / max(1e-6, keys[i + 1][0] - keys[i - 1][0])
    for i in range(1, n):
        t0, v0 = keys[i - 1]
        t1, v1 = keys[i]
        if t <= t1:
            h = max(1e-6, t1 - t0)
            u = (t - t0) / h
            m0, m1 = slope(i - 1) * h, slope(i) * h
            return (2 * u ** 3 - 3 * u ** 2 + 1) * v0 + (u ** 3 - 2 * u ** 2 + u) * m0 + (-2 * u ** 3 + 3 * u ** 2) * v1 + (u ** 3 - u ** 2) * m1
    return keys[-1][1]

ROOT = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics')

# kind: quad (four legs: arm = foreleg), biped (stub or no arms: claws are foot rakes), wyvern (wings are its arms)
REACT = ('g_alert', 'g_flinch', 'g_hop_l', 'g_hop_r')   # with `only`: these clips and every loop (trot, strafe, back, turn, the idles)

ROLES = {
    'um/anjanath': dict(kind='biped', body='body', hips='body2', neck='neck', head='head', jaw='down_jaw', armL='left_arm', armR='right_arm',
                        legL='left_leg', legR='right_leg', kneeL='left_leg2', kneeR='right_leg2', tail=['tail', 'tail2']),
    'um/barroth': dict(kind='quad', body='body', hips='body2', neck='neck', head='head', jaw='down_jaw', armL='left_arm', armR='right_arm',
                       foreL='left_arm2', foreR='right_arm2', legL='left_leg', legR='right_leg', kneeL='left_leg2', kneeR='right_leg2', tail=['tail', 'tail2', 'tail3']),
    'um/great_girros': dict(kind='quad', body='body', hips='body2', neck='neck', head='head', jaw='downjaw', armL='front_left_leg', armR='front_right_leg',
                            legL='back_left_leg', legR='back_right_leg', kneeL='back_left_leg2', kneeR='back_right_leg2', tail=['tail', 'tail2']),
    'um/great_jagras': dict(kind='quad', body='body', hips='body2', neck='neck', head='head', jaw='down_jaw', armL='front_left_leg', armR='front_right_leg',
                            foreL='front_left_leg2', foreR='front_right_leg2', legL='back_left_leg', legR='back_right_leg', kneeL='back_left_leg2',
                            kneeR='back_right_leg2', tail=['tail', 'tail2', 'tail3']),
    'um/jyuratodus': dict(kind='biped', body='body', neck='neck', head='head', jaw='downjaw', armL='left_arm', armR='right_arm', legL='left_leg', legR='right_leg',
                          kneeL='left_leg2', kneeR='right_leg2', tail=['tail', 'tail2']),
    # MHEF (CC0) and Dinosauria: their attacks are their own, hand-made; only the reactions and the ways of moving between them are generated (`only`)
    'mhef/anjanath': dict(kind='biped', body='body', neck='neck', head='Head_Main', jaw='Jaw', armL='Arm_left', armR='Arm_right',
                          legL='LegLeft', legR='LegRight', kneeL='kneeleft', kneeR='kneeright', tail=['Tail1', 'Tail_2', 'Tail_3'], only=REACT),
    'mhef/rathalos': dict(kind='wyvern', body='body', neck='Neck', head='head', jaw='jaw', armL='leftarm', armR='rightarm', foreL='lefteibow',
                          foreR='righteibow', legL='legleft', legR='legright', kneeL='kneeleft', kneeR='kneeright', tail=['tail1vertical', 'tail2', 'tail3'], only=REACT),
    'dino/torvosaurus': dict(kind='biped', body='body', neck='neck', head='head', jaw='jaw', armL='armleft', armR='armright', legL='legleft',
                             legR='legright', kneeL='kneeleft', kneeR='kneeright', tail=['tail1', 'tail2'], only=REACT),
    # KOTM (added/kotm): the same reactions and ways of moving for the brain-driven beasts, over their own attack clips (KotmBeast.movement plays them)
    'kotm/kom/caligan': dict(kind='biped', body='upper_body', hips='lower_body', neck='neck', head='head', jaw='jaw', armL='left_arm', armR='right_arm',
                             foreL='lower_left_arm', foreR='lower_right_arm', legL='left_leg', legR='right_leg', kneeL='left_calf', kneeR='right_calf',
                             tail=['tail', 'tail2', 'tail3'], only=REACT),
    'kotm/kom/edit_skewdan': dict(kind='biped', body='upperbody', hips='lowerbody', neck='neck', head='head', jaw='jaw', armL='left_arm', armR='right_arm',
                                  foreL='left_bow', foreR='right_bow', legL='left_leg', legR='right_leg', kneeL='left_calf', kneeR='right_calf',
                                  tail=['tail', 'tail1', 'tail2', 'tail4'], only=REACT),
    'kotm/kom/titanoserpant': dict(kind='quad', body='upperbody', hips='lowerbody', neck='neck', head='head', jaw='lowerjaw', armL='left_arm', armR='right_arm',
                                   foreL='llowerarm', foreR='rlowerarm', legL='left_leg', legR='right_leg', kneeL='llowerfoot', kneeR='rlowerleg',
                                   tail=['tail', 'tail2', 'tail3', 'tail4', 'tail5'], only=REACT),
    'kotm/grug/grugantuar': dict(kind='biped', body='upper_body', head='head', armL='left_arm', armR='right_arm', foreL='left_middle_arm',
                                 foreR='right_middle_arm', legL='left_leg', legR='right_leg', tail=[], only=REACT),
    'kotm/kc/gumpzilla': dict(kind='biped', body='upper_body', hips='body', neck='neck', head='head', jaw='lower_jaw', armL='left_arm', armR='right_arm',
                              legL='left_leg', legR='right_leg', kneeL='left_knee', kneeR='right_knee', tail=['tail', 'tail2', 'tail3', 'tail4'], only=REACT),
    'kotm/kc/kinghog': dict(kind='quad', body='body', head='head', armL='left_arm', armR='right_arm', legL='left_leg', legR='right_leg', tail=[], only=REACT),
    'kotm/kc/anguirus_fish': dict(kind='quad', body='body', head='head', armL='left_leg', armR='right_leg', legL='left_leg3', legR='right_leg3',
                                  tail=['tail', 'tail_2'], only=REACT),
    'kotm/kc/nostarioncompletecherry': dict(kind='quad', body='Torso', neck='neck', head='head', armL='left_leg', armR='right_leg', foreL='left_knee',
                                            foreR='right_knee', legL='back_left_leg', legR='back_right_leg', kneeL='back_leg_knee', kneeR='back_right_knee',
                                            tail=['tail'], only=REACT),
    'kotm/kc/oxuwar': dict(kind='biped', body='upper_torso', hips='tower_torso', head='head', jaw='jaw', armL='left_arm', armR='right_arm', legL='left_leg',
                           legR='right_leg', kneeL='left_knee', kneeR='right_knee', tail=[], only=REACT),
    'kotm/sharp/thedragan': dict(kind='biped', body='upper_body', hips='lower_body', neck='neck', head='head', jaw='jaw', armL='left_arm', armR='right_arm',
                                 legL='left_leg', legR='right_leg', kneeL='lower_left_leg', kneeR='lower_right_leg', tail=['tail3', 'tail2', 'tail', 'tail_tip'], only=REACT),
    'kotm/kc/vissiyah': dict(kind='biped', body='upper_body', hips='lower_body', neck='neck', head='head', jaw='jaw', armL='left_arm', armR='right_arm',
                             legL='left_leg', legR='right_leg', tail=['tail', 'tail_2', 'tail_3', 'tail_4', 'tail_5'], only=REACT),
    'kotm/earth/anglopine': dict(kind='quad', body='body', head='head', jaw='jaw', armL='left_arm', armR='right_arm', legL='left_leg', legR='right_leg',
                                 tail=['tail', 'lower_tail'], only=REACT),
    'kotm/earth/titanosalmon': dict(kind='biped', body='body', neck='neck', head='head', jaw='jaw', armL='left_arm', armR='right_arm', legL='left_leg',
                                    legR='right_leg', tail=['tail', 'tail2', 'tail3', 'tail4'], only=REACT),
    'um/rathalos': dict(kind='wyvern', body='body', hips='body2', neck='neck', head='head', jaw='down_jaw', armL='left_wing', armR='right_wing',
                        foreL='left_wing2', foreR='right_wing2', legL='left_leg', legR='right_leg', kneeL='left_leg2', kneeR='right_leg2', tail=['tail', 'tail2', 'tail3']),
    'um/zinogre': dict(kind='quad', body='body', hips='body2', neck='neck', head='head', jaw='lowerjaw', armL='front_left_leg', armR='front_right_leg',
                       foreL='front_left_leg2', foreR='front_right_leg2', legL='back_left_leg', legR='back_right_leg', kneeL='back_left_leg2',
                       kneeR='back_right_leg2', tail=['tail', 'tail2'], root='zinogre', torso='bone2', draw=1.4 * 1.0, walk=3.1, pawFL='front_left_foot', pawFR='front_right_foot', pawHL='back_left_foot', pawHR='back_right_foot', hunt=True),
    'm3h/arzurosremaster': dict(kind='quad', body='body', head='head', jaw='jaw', armL='leftarm', armR='rightarm', foreL='lowerleftarm', foreR='lowerrightarm',
                                legL='leftleg', legR='rightleg', kneeL='lowerleftleg', kneeR='lowerrightleg', tail=[]),
    'm3h/bariothremaster': dict(kind='quad', body='body', hips='lowerbody', neck='neck', head='head', jaw='jaw', armL='leftarm', armR='rightarm',
                                foreL='lowerleftarm', foreR='lowerrightarm', legL='leftleg', legR='rightleg', kneeL='lowerleftleg', kneeR='lowerrightleg', tail=['tail', 'tail2']),
    'm3h/basariosremaster': dict(kind='quad', body='body', neck='neck', head='head', jaw='mouth', armL='leftarm', armR='rightarm', foreL='leftarm2', foreR='rightarm2',
                                 legL='leftleg', legR='rightleg', kneeL='lowerleftleg', kneeR='lowerrightleg', tail=['tail', 'tail2']),
    'm3h/nargacugaremaster': dict(kind='quad', body='body', neck='neck', head='head', jaw='jaw', armL='leftarm', armR='rightarm', foreL='lowerleftarm',
                                  foreR='lowerrightarm', legL='leftleg', legR='rightleg', kneeL='lowerleftleg', kneeR='lowerrightleg', tail=['tail', 'tail2', 'tail3']),
    'm3h/rhenokaikaremaster': dict(kind='quad', body='body', neck='neck', head='head', jaw='jaw', armL='leftarm', armR='rightarm', foreL='lowerleftarm',
                                   foreR='lowerrightarm', legL='leftleg', legR='rightleg', kneeL='lowerleftleg', kneeR='lowerrightleg', tail=['tail', 'tail2']),
    'm3h/tetsucabraremaster': dict(kind='quad', body='body', head='head', jaw='jaw', armL='leftarm', armR='rightarm', foreL='lowerleftarm', foreR='lowerrightarm',
                                   legL='leftleg', legR='rightleg', kneeL='lowerleftleg', kneeR='lowerrightleg', tail=['tail', 'tail2']),
    'm3h/uragaanremaster': dict(kind='quad', body='body', neck='neck', head='head', jaw='jaw', armL='leftarm', armR='rightarm', legL='leftleg', legR='rightleg',
                                kneeL='lowerleftleg', kneeR='lowerrightleg', tail=['tail']),
    'm3h/zamtriosremaster': dict(kind='quad', body='body', head='head', jaw='jaw', armL='leftarm', armR='rightarm', foreL='lowerleftarm', foreR='lowerrightarm',
                                 legL='leftleg', legR='rightleg', kneeL='lowerleftleg', kneeR='lowerrightleg', tail=['tail1', 'tail2']),
    'm3h/blangongaremaster': dict(kind='quad', body='body', head='head', jaw='jaw', armL='leftarm', armR='rightarm', foreL='lowerleftarm', foreR='lowerrightarm',
                                  legL='leftleg', legR='rightleg', kneeL='lowerleftleg', kneeR='lowerrightleg', tail=['tail', 'tail2']),
    'm3h/khezuremaster': dict(kind='quad', body='body', neck='neck', head='head', jaw='jaw', armL='leftarm', armR='rightarm', foreL='lowerleftarm', foreR='lowerrightarm',
                              legL='leftleg', legR='rightleg', kneeL='lowerleftleg', kneeR='lowerrightleg', tail=['tail', 'tail2', 'tail3']),
    'm3h/somnacanthremaster': dict(kind='quad', body='body', neck='neck', head='head', jaw='jaw', armL='leftarm', armR='rightarm', foreL='lowerleftarm', foreR='lowerrightarm',
                                   legL='leftleg', legR='rightleg', kneeL='lowerleftleg', kneeR='lowerrightleg', tail=['tail', 'tail2', 'tail3']),
    'm3h/plesiothremaster': dict(kind='biped', body='body', neck='neck', head='head', jaw='jaw', armL='leftfin', armR='rightfin', legL='leftleg', legR='rightleg',
                                 kneeL='lowerleftleg', kneeR='lowerrightleg', tail=['tail', 'tail2']),
}

# The Hunt (tools/hunt_anims.py, docs/beasts/HUNT.md): every beast that gets the reaction set, its moves and the planted gaits, with its renderer's
# scale (x BeastScale.K = the drawn scale) and its walk's speed in blocks a second (BeastGait's table; 0: a swimmer, no planted gaits)
HUNT = {
    'um/zinogre': (1.4, 3.1), 'um/anjanath': (1.3, 3.15), 'um/barroth': (1.2, 3.7), 'um/great_girros': (1.1, 2.3), 'um/great_jagras': (1.4, 4.3),
    'um/jyuratodus': (1.1, 1.9), 'um/rathalos': (1.5, 4.3),
    'm3h/arzurosremaster': (1.0, 1.1), 'm3h/bariothremaster': (1.0, 1.5), 'm3h/basariosremaster': (1.0, 1.3), 'm3h/nargacugaremaster': (1.0, 2.3),
    'm3h/rhenokaikaremaster': (1.0, 1.4), 'm3h/tetsucabraremaster': (1.0, 3.0), 'm3h/uragaanremaster': (1.0, 1.4), 'm3h/zamtriosremaster': (1.0, 2.5),
    'm3h/plesiothremaster': (1.0, 0.0),
    'm3h/blangongaremaster': (1 / 1.75, 0.74), 'm3h/khezuremaster': (1 / 1.75, 1.69), 'm3h/somnacanthremaster': (1.0, 0.0),   # 0.255: the second batch, drawn at BeastScale.K 1.0 (the x1.75 below cancels)
    'mhef/anjanath': (1.0, 6.3), 'mhef/rathalos': (0.85, 3.1), 'dino/torvosaurus': (1.1, 4.6),
}

UP = lambda w: max(0.0, w)
DN = lambda w: max(0.0, -w)


def side_bones(r, s):
    """(arm, fore, leg, knee) of side s (+1 right, -1 left) and the other side's arm."""
    k = 'R' if s > 0 else 'L'
    o = 'L' if s > 0 else 'R'
    return r.get('arm' + k), r.get('fore' + k), r.get('leg' + k), r.get('knee' + k), r.get('arm' + o), r.get('leg' + o)


def g_claw(r, s, L=1.5):
    a = A(L)
    w = [(0, 0), (0.42, 1), (0.6, -1), (0.85, -0.7), (L, 0)]   # 1 raised, -1 raked down and across
    arm, fore, leg, knee, arm2, leg2 = side_bones(r, s)
    body = r.get('body')
    if r['kind'] == 'quad':
        a.rot(arm, lambda t: R(-80 * UP(env(t, w)) + 28 * DN(env(t, w)), s * 22 * DN(env(t, w)), -s * 22 * UP(env(t, w))))
        a.rot(fore, lambda t: R(-45 * UP(env(t, w)) + 10 * DN(env(t, w))))
        a.rot(arm2, lambda t: R(12 * abs(env(t, w))))
        a.rot(body, lambda t: R(-6 * UP(env(t, w)) + 14 * DN(env(t, w)), -s * 12 * env(t, w), s * 7 * env(t, w)))
        a.rot(r.get('kneeL'), lambda t: R(10 * abs(env(t, w))))
        a.rot(r.get('kneeR'), lambda t: R(10 * abs(env(t, w))))
    elif r['kind'] == 'wyvern':
        a.rot(arm, lambda t: R(-55 * UP(env(t, w)) + 35 * DN(env(t, w)), s * 30 * DN(env(t, w)), -s * (35 * UP(env(t, w)) - 15 * DN(env(t, w)))))
        a.rot(fore, lambda t: R(-25 * UP(env(t, w)), 0, -s * 20 * UP(env(t, w))))
        a.rot(body, lambda t: R(-10 * UP(env(t, w)) + 16 * DN(env(t, w)), -s * 14 * env(t, w), s * 8 * env(t, w)))
    else:   # a biped with stub arms rakes with its foot: the leg swung up and forward, then stamped down and back across
        a.rot(leg, lambda t: R(-55 * UP(env(t, w)) + 18 * DN(env(t, w)), s * 12 * DN(env(t, w)), 0))
        a.rot(knee, lambda t: R(45 * UP(env(t, w))))
        a.rot(leg2, lambda t: R(10 * UP(env(t, w))))
        a.rot(arm, lambda t: R(-40 * UP(env(t, w)) + 20 * DN(env(t, w))))
        a.rot(body, lambda t: R(-8 * UP(env(t, w)) + 12 * DN(env(t, w)), -s * 10 * env(t, w), s * 5 * env(t, w)))
    a.rot(r.get('neck'), lambda t: R(8 * DN(env(t, w)), -s * 10 * env(t, w), 0))
    a.rot(r.get('head'), lambda t: R(-10 * UP(env(t, w)) + 12 * DN(env(t, w)), -s * 12 * env(t, w), 0))
    a.rot(r.get('jaw'), lambda t: R(25 * env(t, [(0, 0), (0.45, 1), (0.75, 0.6), (1.0, 0)])))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(4 * env(t, w), s * 10 * env(t, w) * (1 + 0.3 * i), 0))
    return a


def g_bite_low(r, L=1.3):
    a = A(L)
    k = [(0, 0), (0.35, -1), (0.55, 1), (0.8, 0.7), (L, 0)]   # -1 drawn back, 1 down at the ground
    has_neck = r.get('neck') is not None
    a.rot(r.get('neck'), lambda t: R(55 * UP(env(t, k)) - 20 * DN(env(t, k))))
    a.rot(r.get('head'), lambda t: R((35 if has_neck else 60) * UP(env(t, k)) - (12 if has_neck else 25) * DN(env(t, k))))
    a.rot(r.get('jaw'), lambda t: R(40 * env(t, [(0, 0), (0.35, 1), (0.5, 0.9), (0.58, 0), (L, 0)])))
    a.rot(r.get('body'), lambda t: R(12 * UP(env(t, k)) - 5 * DN(env(t, k))))
    a.pos(r.get('body'), lambda t: R(0, -1.0 * r['S'] * UP(env(t, k)), -2.5 * r['S'] * UP(env(t, k))))
    if r['kind'] == 'quad':
        for b in (r.get('armL'), r.get('armR')):
            a.rot(b, lambda t: R(-10 * UP(env(t, k)), 0, 0))
    for b in (r.get('kneeL'), r.get('kneeR')):
        a.rot(b, lambda t: R(15 * UP(env(t, k))))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(8 * UP(env(t, k)), 0, 0))
    return a


def g_headbutt(r, L=1.4):
    a = A(L)
    k = [(0, 0), (0.42, -1), (0.62, 1), (0.9, 0.6), (L, 0)]
    has_neck = r.get('neck') is not None
    a.rot(r.get('neck'), lambda t: R(-32 * DN(env(t, k)) + 45 * UP(env(t, k))))
    a.rot(r.get('head'), lambda t: R(-(18 if has_neck else 40) * DN(env(t, k)) + (35 if has_neck else 58) * UP(env(t, k))))
    a.rot(r.get('body'), lambda t: R(-10 * DN(env(t, k)) + 12 * UP(env(t, k))))
    a.pos(r.get('body'), lambda t: R(0, 0.8 * r['S'] * DN(env(t, k)) - 0.8 * r['S'] * UP(env(t, k)), 1.5 * r['S'] * DN(env(t, k)) - 3.5 * r['S'] * UP(env(t, k))))
    for b in (r.get('legL'), r.get('legR')):
        a.rot(b, lambda t: R(-8 * DN(env(t, k)) + 18 * UP(env(t, k))))
    if r['kind'] == 'quad':
        for b in (r.get('armL'), r.get('armR')):
            a.rot(b, lambda t: R(15 * DN(env(t, k)) - 25 * UP(env(t, k))))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(-8 * DN(env(t, k)) + 10 * UP(env(t, k)), 0, 0))
    return a


def g_kick(r, s, L=1.4):
    a = A(L)
    k = [(0, 0), (0.4, -0.5), (0.6, 1), (0.88, 0.6), (L, 0)]   # -0.5 a crouch, 1 the leg thrown out behind
    arm, fore, leg, knee, arm2, leg2 = side_bones(r, s)
    a.rot(leg, lambda t: R(75 * UP(env(t, k)) - 15 * DN(env(t, k)), 0, s * 8 * UP(env(t, k))))
    a.rot(knee, lambda t: R(-25 * UP(env(t, k)) + 30 * DN(env(t, k))))
    a.rot(leg2, lambda t: R(-10 * UP(env(t, k))))
    a.rot(r.get('body'), lambda t: R(16 * UP(env(t, k)), s * 6 * UP(env(t, k)), 0))
    a.rot(r.get('hips'), lambda t: R(-10 * UP(env(t, k)), 0, -s * 6 * UP(env(t, k))))
    a.pos(r.get('body'), lambda t: R(0, -1.2 * r['S'] * DN(env(t, k)), 0))
    a.rot(r.get('neck'), lambda t: R(10 * UP(env(t, k))))
    a.rot(r.get('head'), lambda t: R(10 * UP(env(t, k)), s * 15 * UP(env(t, k)), 0))
    if r['kind'] == 'quad':
        for b in (r.get('armL'), r.get('armR')):
            a.rot(b, lambda t: R(-12 * UP(env(t, k))))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(14 * UP(env(t, k)), -s * 10 * UP(env(t, k)), 0))
    return a


def g_tail(r, s, L=1.6):
    a = A(L)
    wind = [(0, 0), (0.4, 1), (0.55, 0)]
    hips = [(0, 0), (0.45, 0.1), (0.8, 1), (1.1, 0.6), (L, 0)]
    for i, tb in enumerate(r['tail']):
        d = i * 0.05
        whip = [(0, 0), (0.45 + d, -0.2), (0.8 + d, 1), (1.1 + d, 0.5), (L, 0)]
        a.rot(tb, lambda t, w=whip, i=i: R(-4 * env(t, w), s * (-16 * env(t, wind) + (34 + 8 * i) * env(t, w)), 0))
    a.rot(r.get('hips') or r.get('body'), lambda t: R(0, s * (-12 * env(t, wind) + 30 * env(t, hips)), 0))
    if r.get('hips'):
        a.rot(r.get('body'), lambda t: R(4 * env(t, hips), -s * 14 * env(t, hips), 0))
    a.rot(r.get('neck'), lambda t: R(0, -s * 12 * env(t, hips), 0))
    a.rot(r.get('head'), lambda t: R(0, -s * 10 * env(t, hips), 0))
    a.rot(r.get('legL'), lambda t: R(s * 10 * env(t, hips), 0, 0))
    a.rot(r.get('legR'), lambda t: R(-s * 10 * env(t, hips), 0, 0))
    return a


def g_hip(r, s, L=1.4):
    a = A(L)
    k = [(0, 0), (0.38, -1), (0.58, 1), (0.85, 0.6), (L, 0)]   # -1 sunk and leaning away, 1 thrown into the side
    trunk = r.get('hips') or r.get('body')
    a.pos(r.get('body'), lambda t: R(-s * 3.0 * r['S'] * env(t, k), -1.0 * r['S'] * DN(env(t, k)), 0))
    a.rot(r.get('body'), lambda t: R(0, 0, -s * 16 * env(t, k)))
    a.rot(trunk if trunk != r.get('body') else None, lambda t: R(0, s * 12 * env(t, k), 0))
    a.rot(r.get('legL'), lambda t: R(0, 0, -12 * abs(env(t, k))))
    a.rot(r.get('legR'), lambda t: R(0, 0, 12 * abs(env(t, k))))
    a.rot(r.get('kneeL'), lambda t: R(18 * DN(env(t, k))))
    a.rot(r.get('kneeR'), lambda t: R(18 * DN(env(t, k))))
    a.rot(r.get('neck'), lambda t: R(0, s * 14 * env(t, k), s * 6 * env(t, k)))
    a.rot(r.get('head'), lambda t: R(6 * UP(env(t, k)), s * 10 * env(t, k), 0))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(0, -s * (10 + 6 * i) * env(t, k), 0))
    return a


def g_stomp(r, L=1.5):
    a = A(L)
    w = [(0, 0), (0.55, 1), (0.75, -1), (1.0, -0.6), (L, 0)]
    if r['kind'] in ('quad', 'wyvern'):   # rears its front and crashes down on both forelimbs
        a.rot(r.get('body'), lambda t: R(-22 * UP(env(t, w)) + 8 * DN(env(t, w))))
        a.pos(r.get('body'), lambda t: R(0, 2.0 * r['S'] * UP(env(t, w)) - 0.8 * r['S'] * DN(env(t, w)), 0))
        for b in (r.get('armL'), r.get('armR')):
            a.rot(b, lambda t: R(-55 * UP(env(t, w)) + 12 * DN(env(t, w))))
        for b in (r.get('foreL'), r.get('foreR')):
            a.rot(b, lambda t: R(-30 * UP(env(t, w))))
        for b in (r.get('kneeL'), r.get('kneeR')):
            a.rot(b, lambda t: R(20 * UP(env(t, w))))
    else:   # lifts its right foot high and stamps it
        a.rot(r.get('legR'), lambda t: R(-50 * UP(env(t, w)) + 8 * DN(env(t, w))))
        a.rot(r.get('kneeR'), lambda t: R(55 * UP(env(t, w))))
        a.rot(r.get('legL'), lambda t: R(8 * UP(env(t, w))))
        a.rot(r.get('body'), lambda t: R(-8 * UP(env(t, w)) + 8 * DN(env(t, w)), 0, -6 * UP(env(t, w))))
        a.pos(r.get('body'), lambda t: R(0, 0.8 * r['S'] * UP(env(t, w)) - 0.6 * r['S'] * DN(env(t, w)), 0))
    a.rot(r.get('neck'), lambda t: R(-12 * UP(env(t, w)) + 14 * DN(env(t, w))))
    a.rot(r.get('head'), lambda t: R(-8 * UP(env(t, w)) + 10 * DN(env(t, w))))
    a.rot(r.get('jaw'), lambda t: R(30 * env(t, [(0, 0), (0.6, 0), (0.8, 1), (1.1, 0)])))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(-10 * UP(env(t, w)) + 8 * DN(env(t, w)), 0, 0))
    return a


def g_rear_slam(r, L=1.8):
    a = A(L)
    w = [(0, 0), (0.7, 1), (0.92, -1), (1.25, -0.6), (L, 0)]
    if r['kind'] in ('quad', 'wyvern'):
        a.rot(r.get('body'), lambda t: R(-38 * UP(env(t, w)) + 14 * DN(env(t, w))))
        a.pos(r.get('body'), lambda t: R(0, 4.0 * r['S'] * UP(env(t, w)) - 1.2 * r['S'] * DN(env(t, w)), 1.5 * r['S'] * UP(env(t, w)) - 2.0 * r['S'] * DN(env(t, w))))
        for b in (r.get('armL'), r.get('armR')):
            a.rot(b, lambda t: R(-95 * UP(env(t, w)) + 20 * DN(env(t, w)), 0, 0))
        for b in (r.get('foreL'), r.get('foreR')):
            a.rot(b, lambda t: R(-35 * UP(env(t, w))))
        for b in (r.get('kneeL'), r.get('kneeR')):
            a.rot(b, lambda t: R(30 * UP(env(t, w))))
        for b in (r.get('legL'), r.get('legR')):
            a.rot(b, lambda t: R(25 * UP(env(t, w))))
    else:   # a biped rears its head and neck high and drives them down into the ground
        a.rot(r.get('body'), lambda t: R(-18 * UP(env(t, w)) + 22 * DN(env(t, w))))
        a.pos(r.get('body'), lambda t: R(0, 1.2 * r['S'] * UP(env(t, w)) - 1.5 * r['S'] * DN(env(t, w)), -1.5 * r['S'] * DN(env(t, w))))
        for b in (r.get('kneeL'), r.get('kneeR')):
            a.rot(b, lambda t: R(25 * DN(env(t, w))))
    a.rot(r.get('neck'), lambda t: R(-30 * UP(env(t, w)) + 40 * DN(env(t, w))))
    a.rot(r.get('head'), lambda t: R(-15 * UP(env(t, w)) + 28 * DN(env(t, w))))
    a.rot(r.get('jaw'), lambda t: R(35 * env(t, [(0, 0), (0.6, 1), (0.85, 0.7), (1.1, 0)])))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(-18 * UP(env(t, w)) + 10 * DN(env(t, w)), 0, 0))
    return a


def g_spin(r, L=1.4):
    a = A(L)
    e = [(0, 0), (0.3, 1), (0.8, 0.85), (1.2, 0.7), (L, 0)]
    a.rot(r.get('body'), lambda t: R(8 * env(t, e), 0, 0))
    a.pos(r.get('body'), lambda t: R(0, -1.0 * r['S'] * env(t, e), 0))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(-6, 22 * env(t, [(0, 0), (0.35, -1), (0.75, 1), (1.25, 0.4), (L, 0)]) * (1 + 0.3 * i), 0))
    for s, ab in ((-1, r.get('armL')), (1, r.get('armR'))):
        a.rot(ab, lambda t, s=s: R(-30 * env(t, e), 0, s * (60 if r['kind'] == 'wyvern' else 30) * env(t, e)))
    a.rot(r.get('neck'), lambda t: R(10 * env(t, e), 0, 0))
    a.rot(r.get('jaw'), lambda t: R(25 * env(t, e)))
    return a


def g_pounce(r, L=1.8):
    a = A(L)
    c = [(0, 0), (0.5, -1), (0.6, 1), (1.3, 0.8), (L, 0)]   # -1 crouched, 1 stretched in the air
    a.pos(r.get('body'), lambda t: R(0, -2.0 * r['S'] * DN(env(t, c)), 0))
    a.rot(r.get('body'), lambda t: R(8 * DN(env(t, c)) - 12 * UP(env(t, c))))
    for b in (r.get('armL'), r.get('armR')):
        a.rot(b, lambda t: R(25 * DN(env(t, c)) - 70 * UP(env(t, c))))
    for b in (r.get('legL'), r.get('legR')):
        a.rot(b, lambda t: R(-20 * DN(env(t, c)) + 45 * UP(env(t, c))))
    for b in (r.get('kneeL'), r.get('kneeR')):
        a.rot(b, lambda t: R(40 * DN(env(t, c)) - 10 * UP(env(t, c))))
    a.rot(r.get('neck'), lambda t: R(10 * DN(env(t, c)) - 12 * UP(env(t, c))))
    a.rot(r.get('head'), lambda t: R(10 * DN(env(t, c)) - 8 * UP(env(t, c))))
    a.rot(r.get('jaw'), lambda t: R(35 * UP(env(t, c))))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(8 * UP(env(t, c)) - 6 * DN(env(t, c)), 0, 0))
    return a


def g_hop(r, s, L=1.0):
    a = A(L)
    c = [(0, 0), (0.25, -1), (0.32, 1), (0.6, 0.6), (L, 0)]
    a.pos(r.get('body'), lambda t: R(0, -1.5 * r['S'] * DN(env(t, c)) + 0.8 * r['S'] * UP(env(t, c)), 0))
    a.rot(r.get('body'), lambda t: R(0, 0, s * 10 * UP(env(t, c))))
    for b in (r.get('kneeL'), r.get('kneeR')):
        a.rot(b, lambda t: R(30 * DN(env(t, c)) + 15 * UP(env(t, c))))
    for b in (r.get('legL'), r.get('legR')):
        a.rot(b, lambda t: R(-10 * UP(env(t, c)), 0, s * 10 * UP(env(t, c))))
    a.rot(r.get('neck'), lambda t: R(6 * DN(env(t, c)), -s * 12 * UP(env(t, c)), 0))
    a.rot(r.get('head'), lambda t: R(0, -s * 10 * UP(env(t, c)), 0))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(0, s * 14 * UP(env(t, c)), 0))
    return a


# ---- 0.199: locomotion and life. Loops (played by the "movement" controller at the speed the body really moves: BeastGait), never FLOW-compressed.

def stride(u, beta):
    """One leg's cycle at phase u (0-1): (reach, lift). Planted for the first {@code beta} of it, the foot sweeping back at an even speed (reach 1 to
    -1: the ground goes by under it at the body's speed, no slide); then lifted and carried forward to plant again (lift 0-1)."""
    u %= 1.0
    if u < beta:
        return 1.0 - 2.0 * u / beta, 0.0
    v = (u - beta) / (1.0 - beta)
    sv = v * v * (3 - 2 * v)
    return -1.0 + 2.0 * sv, math.sin(math.pi * v)


def reach_deg(r, bone, speed, L, beta):
    """Half the swing (degrees) a leg needs so its planted foot sweeps back at {@code speed} blocks a second through a cycle of {@code L} s: the
    sweep (speed x planted time) over the leg's drawn length (its hip's height in the model, at the drawn scale)."""
    leg = max(4.0, r['LL'].get(bone, 20.0)) / 16.0 * r['draw']
    return math.degrees(min(1.2, speed * beta * L / leg)) / 2.0


def g_gait(r, L, fwd=0.0, side=0.0, turn=0.0, speed=None, beta=0.6, lift=1.0, crouch=0.0, spare=None, bound=False):
    """A planted stepping loop (GROID, the Hunt): every foot lands, sweeps back under the body at the clip's ground speed {@code speed} (blocks a
    second at the drawn size) and lifts to come forward again; quadrupeds in a diagonal walk. {@code fwd}/{@code side}/{@code turn} the way it goes,
    {@code crouch} lowers the body (a prowl), {@code spare} a leg (bone) it only dabs down (a limp)."""
    a = A(L, loop=True)
    S = r['S']
    v = speed if speed is not None else r['walk']
    w = lambda t: 2 * math.pi * t / L
    legs = []
    if r['kind'] == 'quad':
        legs = [(r.get('armL'), r.get('foreL'), 0.0, -1), (r.get('legR'), r.get('kneeR'), 0.1, 1), (r.get('armR'), r.get('foreR'), 0.5, 1), (r.get('legL'), r.get('kneeL'), 0.6, -1)]
        if bound:   # a gallop: the forelegs land together, then the hind legs drive together
            legs = [(r.get('armL'), r.get('foreL'), 0.0, -1), (r.get('armR'), r.get('foreR'), 0.08, 1), (r.get('legR'), r.get('kneeR'), 0.5, 1), (r.get('legL'), r.get('kneeL'), 0.58, -1)]
    else:
        legs = [(r.get('legL'), r.get('kneeL'), 0.0, -1), (r.get('legR'), r.get('kneeR'), 0.5, 1)]
    for bone, knee, ph, sg in legs:
        if not bone:
            continue
        spared = bone == spare
        deg = reach_deg(r, bone, v, L, beta) * (0.35 if spared else 1.0)
        reach = lambda t, ph=ph: stride(t / L + ph, beta)[0]
        up = lambda t, ph=ph: stride(t / L + ph, beta)[1]
        # forward/back: rotation about x (-x swings it forward); sideways: about z, outward for the leg on that side; a turn: feet sweep round
        a.rot(bone, lambda t, deg=deg, reach=reach, sg=sg: R(-deg * fwd * reach(t) + (-14 if spared else 0), turn * deg * 0.8 * reach(t) * sg,
                                                         sg * deg * side * reach(t)))
        a.pos(bone, lambda t, up=up, spared=spared: R(0, (1.4 if spared else 1.1) * S * lift * up(t) + (0.8 * S if spared else 0), 0))
        a.rot(knee, lambda t, up=up, spared=spared: R(34 * lift * up(t) + (30 if spared else 0) + 18 * crouch))
    a.pos(r.get('torso') or (None if r.get('legs_under') else r.get('body')), lambda t: R(0, -1.6 * S * crouch - 0.4 * S * (1 - math.cos(2 * w(t))) * 0.5, 0))   # (legs under the body: the knees do the crouch)
    a.rot(r.get('body'), lambda t: R(1.2 * math.sin(2 * w(t)), turn * 5 * math.sin(w(t)), 2.5 * math.sin(w(t)) + 3 * side))
    a.rot(r.get('neck'), lambda t: R(-1.2 * math.sin(2 * w(t)) + 10 * crouch, turn * 8 - side * 4, -1.5 * math.sin(w(t))))
    a.rot(r.get('head'), lambda t: R(-1.0 * math.sin(2 * w(t)) - 8 * crouch, turn * 6, 0))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(1.5 * math.cos(2 * w(t) - i * 0.7) - 4 * crouch, (5 + 3 * i) * math.sin(w(t) - 0.8 - i * 0.6) - turn * (8 + 4 * i), 0))
    return a


def g_cycle(r, L, fwd=0.0, side=0.0, turn=0.0, amp=1.0):
    if r.get('walk'):   # GROID (the Hunt): planted feet, at the speed BeastGait plays the clip for (its *_K share of the walk)
        k = {(1, 0, 0): 1.8 if amp > 1 else 1.0, (-1, 0, 0): 0.89, (0, 1, 0): 0.6, (0, -1, 0): 0.6}.get((int(round(fwd)) if fwd else 0, int(round(side)), 0), 0.5)
        return g_gait(r, L, fwd=fwd, side=side, turn=turn, speed=r['walk'] * k, beta=0.55 if amp > 1 else 0.62)
    """A stepping loop: fwd 1 forward (-1 back), side 1 to its right (-1 left), turn 1 clockwise (-1 counter): each leg lifts (knee bent) on its
    swing and plants on its stance, the stance foot moving against the way the body goes; quadrupeds in a diagonal trot. The trunk bobs twice a
    cycle and rolls with the stride, the head is steadied, the tail sways a beat behind."""
    a = A(L, loop=True)
    S = r['S']
    w = lambda t: 2 * math.pi * t / L
    sw = 24 * amp   # swing degrees fore and aft
    sd = 14 * amp   # out to the side
    tw = 12 * amp   # twist for a turn

    def leg(bone, knee, ph, sgn_side):
        # sin > 0: this leg's swing (lifted), < 0: its stance
        a.rot(bone, lambda t: R(-sw * fwd * math.sin(w(t) + ph), turn * tw * math.sin(w(t) + ph) * sgn_side,
                                sgn_side * sd * side * math.sin(w(t) + ph) * (1 if side * sgn_side >= 0 else 0.6)))
        a.pos(bone, lambda t: R(0, 1.1 * S * amp * max(0.0, math.sin(w(t) + ph)) ** 1.5, 0))
        a.rot(knee, lambda t: R(30 * amp * max(0.0, math.sin(w(t) + ph)) ** 1.2))
    if r['kind'] == 'quad':
        leg(r.get('armL'), r.get('foreL'), 0.0, -1)
        leg(r.get('legR'), r.get('kneeR'), 0.0, 1)
        leg(r.get('armR'), r.get('foreR'), math.pi, 1)
        leg(r.get('legL'), r.get('kneeL'), math.pi, -1)
    else:
        leg(r.get('legL'), r.get('kneeL'), 0.0, -1)
        leg(r.get('legR'), r.get('kneeR'), math.pi, 1)
        for s, ab in ((-1, r.get('armL')), (1, r.get('armR'))):   # stub arms / wings counter-swing a little
            a.rot(ab, lambda t, s=s: R(8 * fwd * math.sin(w(t) + (0 if s > 0 else math.pi)), 0, 0))
    a.pos(r.get('body'), lambda t: R(0, -0.5 * S * amp * (1 - math.cos(2 * w(t))) * 0.5, 0))
    a.rot(r.get('body'), lambda t: R(1.5 * amp * math.sin(2 * w(t)), turn * 5 * math.sin(w(t)), (3 * amp + 4 * abs(side)) * math.sin(w(t))))
    a.rot(r.get('neck'), lambda t: R(-1.5 * amp * math.sin(2 * w(t)), turn * 8 - side * 4, -2 * math.sin(w(t))))
    a.rot(r.get('head'), lambda t: R(-1.0 * amp * math.sin(2 * w(t)), turn * 6, 0))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(1.5 * math.cos(2 * w(t) - i * 0.7), (6 + 3 * i) * amp * math.sin(w(t) - 0.8 - i * 0.6) - turn * (8 + 4 * i), 0))
    return a


def g_idle(r, L, kind):
    """A living idle loop (rest at both ends): look (head and neck sweep round), sniff (head down, quick nods), shake (a shudder from neck to tail),
    breathe (heavy, after a fight: flanks heave, jaw ajar), paw (a forelimb or foot scrapes the ground), lash (an agitated tail)."""
    a = A(L, loop=True)
    S = r['S']
    e = lambda t, k: env(t, k)
    if kind == 'look':
        k = [(0, 0), (0.25 * L, 1), (0.5 * L, 0.2), (0.75 * L, -1), (L, 0)]
        a.rot(r.get('neck'), lambda t: R(-6 * abs(e(t, k)), 22 * e(t, k), 0))
        a.rot(r.get('head'), lambda t: R(-4 * abs(e(t, k)), 18 * e(t, k), 4 * e(t, k)))
    elif kind == 'sniff':
        k = [(0, 0), (0.3 * L, 1), (0.75 * L, 1), (L, 0)]
        a.rot(r.get('neck'), lambda t: R(30 * e(t, k), 0, 0))
        a.rot(r.get('head'), lambda t: R(15 * e(t, k) + 6 * e(t, k) * math.sin(t * 18), 6 * math.sin(t * 3) * e(t, k), 0))
        a.rot(r.get('body'), lambda t: R(6 * e(t, k), 0, 0))
    elif kind == 'shake':
        k = [(0, 0), (0.2 * L, 1), (0.7 * L, 1), (L, 0)]
        a.rot(r.get('body'), lambda t: R(0, 0, 9 * e(t, k) * math.sin(t * 26)))
        a.rot(r.get('neck'), lambda t: R(0, 10 * e(t, k) * math.sin(t * 26 - 0.6), 0))
        a.rot(r.get('head'), lambda t: R(0, 12 * e(t, k) * math.sin(t * 26 - 1.2), 0))
        for i, tb in enumerate(r['tail']):
            a.rot(tb, lambda t, i=i: R(0, 14 * e(t, k) * math.sin(t * 26 - 1.0 - 0.6 * i), 0))
    elif kind == 'breathe':
        w = lambda t: 2 * math.pi * t / (L / 3)
        a.pos(r.get('body'), lambda t: R(0, 0.4 * S * math.sin(w(t)), 0))
        a.rot(r.get('body'), lambda t: R(-2.5 * math.sin(w(t)), 0, 0))
        a.rot(r.get('neck'), lambda t: R(12 + 4 * math.sin(w(t) - 0.5), 0, 0))
        a.rot(r.get('head'), lambda t: R(6 - 3 * math.sin(w(t) - 0.8), 0, 0))
        a.rot(r.get('jaw'), lambda t: R(14 + 6 * math.sin(w(t))))
        for i, tb in enumerate(r['tail']):
            a.rot(tb, lambda t, i=i: R(4, 3 * math.sin(w(t) / 3 - i), 0))
        a.length, a.loop = L, True
        for key in list(a.ch):   # rest at the ends so it blends
            a.ch[key] = lambda t, f=a.ch[key]: [x * env(t, [(0, 0), (0.15 * L, 1), (0.85 * L, 1), (L, 0)]) for x in f(t)]
    elif kind == 'paw':
        k = [(0, 0), (0.15 * L, 1), (0.85 * L, 1), (L, 0)]
        limb, knee = (r.get('armR'), r.get('foreR')) if r['kind'] == 'quad' else (r.get('legR'), r.get('kneeR'))
        scrape = lambda t: math.sin(2 * math.pi * t / (L / 3))
        a.rot(limb, lambda t: R((-18 - 14 * scrape(t)) * e(t, k), 0, 0))
        a.rot(knee, lambda t: R(25 * max(0.0, scrape(t)) * e(t, k)))
        a.pos(limb, lambda t: R(0, 0.6 * S * max(0.0, scrape(t)) * e(t, k), 0))
        a.rot(r.get('neck'), lambda t: R(14 * e(t, k), 0, 0))
        a.rot(r.get('head'), lambda t: R(8 * e(t, k), 0, 0))
    elif kind == 'lash':
        for i, tb in enumerate(r['tail']):
            a.rot(tb, lambda t, i=i: R(-3, (14 + 6 * i) * math.sin(2 * math.pi * t / (L / 3) - 0.7 * i) * env(t, [(0, 0), (0.15 * L, 1), (0.85 * L, 1), (L, 0)]), 0))
        a.rot(r.get('body'), lambda t: R(0, 3 * math.sin(2 * math.pi * t / (L / 3)), 0))
        a.rot(r.get('neck'), lambda t: R(6, 0, 0))
    return a


def g_alert(r, L=1.2):
    """It spots its prey: head snaps up and round, the body draws up, the jaw opens on a short snarl, the tail lifts (one-shot)."""
    a = A(L)
    k = [(0, 0), (0.3, 1), (0.8, 0.8), (L, 0)]
    a.rot(r.get('neck'), lambda t: R(-22 * env(t, k), 0, 0))
    a.rot(r.get('head'), lambda t: R(-10 * env(t, k) + 4 * math.sin(t * 30) * env(t, k), 0, 0))
    a.rot(r.get('jaw'), lambda t: R(30 * env(t, [(0, 0), (0.35, 1), (0.85, 0.8), (L, 0)])))
    a.rot(r.get('body'), lambda t: R(-6 * env(t, k), 0, 0))
    a.pos(r.get('body'), lambda t: R(0, 0.8 * r['S'] * env(t, k), 0))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(10 * env(t, k), 6 * math.sin(t * 14 - i) * env(t, k), 0))
    return a


def g_flinch(r, L=1.4):
    """Struck hard (a part broken): thrown back and sideways, head jerked away, a stagger and a shake of the head (one-shot)."""
    a = A(L)
    k = [(0, 0), (0.12, 1), (0.6, 0.6), (L, 0)]
    a.rot(r.get('body'), lambda t: R(-12 * env(t, k), 8 * env(t, k), 10 * env(t, k)))
    a.pos(r.get('body'), lambda t: R(1.5 * r['S'] * env(t, k), -0.6 * r['S'] * env(t, k), 1.5 * r['S'] * env(t, k)))
    a.rot(r.get('neck'), lambda t: R(-25 * env(t, k), 20 * env(t, k), 0))
    a.rot(r.get('head'), lambda t: R(-15 * env(t, k), 14 * env(t, k) * math.cos(t * 20), 0))
    a.rot(r.get('jaw'), lambda t: R(30 * env(t, k)))
    for b, s in ((r.get('legL'), 1), (r.get('legR'), -1)):
        a.rot(b, lambda t, s=s: R(12 * s * env(t, k), 0, 0))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(12 * env(t, k), -14 * env(t, k) * math.sin(t * 16 - i), 0))
    return a


LOOPS = {   # (name, template): the cycle lengths are the beast's own walk's (r['WL']), so the steps keep its cadence
    'g_trot': lambda r: g_cycle(r, r['WL'] * 0.7, fwd=1.0, amp=1.25),
    'g_strafe_l': lambda r: g_cycle(r, r['WL'], side=-1.0), 'g_strafe_r': lambda r: g_cycle(r, r['WL'], side=1.0),
    'g_back': lambda r: g_cycle(r, r['WL'] * 1.1, fwd=-0.8),
    'g_turn_l': lambda r: g_cycle(r, r['WL'] * 0.9, turn=-1.0, amp=0.8), 'g_turn_r': lambda r: g_cycle(r, r['WL'] * 0.9, turn=1.0, amp=0.8),
    'g_idle_look': lambda r: g_idle(r, 4.0, 'look'), 'g_idle_sniff': lambda r: g_idle(r, 3.5, 'sniff'), 'g_idle_shake': lambda r: g_idle(r, 2.0, 'shake'),
    'g_idle_breathe': lambda r: g_idle(r, 3.0, 'breathe'), 'g_idle_paw': lambda r: g_idle(r, 2.4, 'paw'), 'g_idle_lash': lambda r: g_idle(r, 2.4, 'lash'),
}

CLIPS = {
    'g_alert': g_alert, 'g_flinch': g_flinch,
    'g_claw_l': lambda r: g_claw(r, -1), 'g_claw_r': lambda r: g_claw(r, 1), 'g_bite_low': g_bite_low, 'g_headbutt': g_headbutt,
    'g_kick_l': lambda r: g_kick(r, -1), 'g_kick_r': lambda r: g_kick(r, 1), 'g_tail_l': lambda r: g_tail(r, -1), 'g_tail_r': lambda r: g_tail(r, 1),
    'g_hip_l': lambda r: g_hip(r, -1), 'g_hip_r': lambda r: g_hip(r, 1), 'g_stomp': g_stomp, 'g_rear_slam': g_rear_slam, 'g_spin': g_spin,
    'g_pounce': g_pounce, 'g_hop_l': lambda r: g_hop(r, -1), 'g_hop_r': lambda r: g_hop(r, 1),
}

END = '\n\t},\n\t"geckolib_format_version"'


# ---- the Hunt's ground solver: pose every sampled frame (the same sums as BeastRig / tools/beast_gait.py) and move the root so the lowest cube
# meets the ground. Templates are shaped on one body (Zinogre); on another they sank 5-200 px into the floor (pitfall 24 in docs/MOB_ART.md).

GROUNDED = {'g_knockdown', 'g_down_struggle', 'g_get_up', 'g_rest_down', 'g_sleep', 'g_wake', 'g_death'}   # lie on the ground: lowest point AT it


def _rig(geo):
    import numpy as np
    bones = {}
    for b in geo['bones']:
        p = b.get('pivot', [0, 0, 0])
        r0 = b.get('rotation', [0, 0, 0])
        pts = []
        for c in b.get('cubes', []):
            o, sz = c['origin'], c['size']
            cr = c.get('rotation')
            cp = c.get('pivot', [0, 0, 0])
            if cr:   # a cube turned about its own pivot (same sums as a bone: x and y negated, z then y then x)
                rx, ry, rz = math.radians(-cr[0]), math.radians(-cr[1]), math.radians(cr[2])
                pv = np.array([-cp[0] / 16, cp[1] / 16, cp[2] / 16])
            for dx in (0, 1):
                for dy in (0, 1):
                    for dz in (0, 1):
                        q = np.array([-(o[0] + sz[0] * dx) / 16, (o[1] + sz[1] * dy) / 16, (o[2] + sz[2] * dz) / 16])
                        if cr:
                            v = q - pv
                            v = np.array([v[0], v[1] * math.cos(rx) - v[2] * math.sin(rx), v[1] * math.sin(rx) + v[2] * math.cos(rx)])
                            v = np.array([v[0] * math.cos(ry) + v[2] * math.sin(ry), v[1], -v[0] * math.sin(ry) + v[2] * math.cos(ry)])
                            v = np.array([v[0] * math.cos(rz) - v[1] * math.sin(rz), v[0] * math.sin(rz) + v[1] * math.cos(rz), v[2]])
                            q = v + pv
                        pts.append([q[0], q[1], q[2], 1.0])
        bones[b['name']] = dict(parent=b.get('parent'), pivot=np.array([-p[0] / 16, p[1] / 16, p[2] / 16]),
                                rot=np.radians([-r0[0], -r0[1], r0[2]]), pts=np.array(pts) if pts else None)
    return bones


def _low(bones, ch, t):
    """Lowest point (blocks, model space) of every cube at time t of a clip given as channel functions {(bone, chan): f(t)}."""
    import numpy as np

    def Tm(v):
        m = np.eye(4)
        m[:3, 3] = v
        return m

    def Rm(axis, a):
        c, s_ = math.cos(a), math.sin(a)
        m = np.eye(4)
        if axis == 'x':
            m[1, 1], m[1, 2], m[2, 1], m[2, 2] = c, -s_, s_, c
        elif axis == 'y':
            m[0, 0], m[0, 2], m[2, 0], m[2, 2] = c, s_, -s_, c
        else:
            m[0, 0], m[0, 1], m[1, 0], m[1, 1] = c, -s_, s_, c
        return m
    memo = {}

    def pose(n):
        if n in memo:
            return memo[n]
        b = bones[n]
        m = pose(b['parent']).copy() if b['parent'] in bones else np.eye(4)
        rot = b['rot'].copy()
        f = ch.get((n, 'rotation'))
        if f:
            v = f(t)
            rot = rot + np.radians([-v[0], -v[1], v[2]])
        f = ch.get((n, 'position'))
        if f:
            v = f(t)
            m = m @ Tm([-v[0] / 16, v[1] / 16, v[2] / 16])
        m = m @ Tm(b['pivot']) @ Rm('z', rot[2]) @ Rm('y', rot[1]) @ Rm('x', rot[0]) @ Tm(-b['pivot'])
        memo[n] = m
        return m
    lo = 1e9
    for n, b in bones.items():
        if b['pts'] is not None:
            lo = min(lo, float((pose(n) @ b['pts'].T)[1].min()))
    return lo


def ground(a, r, bones, clip, rest_low):
    """Moves the root (position y, px) so the clip never goes below the ground; a lying clip is set down onto it exactly."""
    root = r.get('root')
    if not root or root not in bones:
        return
    n = max(2, int(round(a.length * 20)))
    ts = [a.length * i / n for i in range(n + 1)]
    lows = [_low(bones, a.ch, t) for t in ts]
    exact = clip in GROUNDED
    need = [(rest_low - lo) * 16 for lo in lows]   # px to add to the root's y
    need = [d if exact else max(0.0, d) for d in need]
    # smooth (a lift that follows the pose, never a jitter): widest need over 2 samples either side, then a short average
    wide = [max(need[max(0, i - 2):i + 3]) if not exact else need[i] for i in range(len(need))]
    sm = [sum(wide[max(0, i - 1):i + 2]) / len(wide[max(0, i - 1):i + 2]) for i in range(len(wide))]
    if max(abs(x) for x in sm) < 0.3:
        return
    L = a.length

    def corr(t, sm=sm, L=L, n=n):
        u = min(n, max(0.0, t / L * n))
        i = int(u)
        k = u - i
        return sm[i] if i >= n else sm[i] * (1 - k) + sm[i + 1] * k
    a.pos(root, lambda t: R(0, corr(t), 0))


def unwrap(built):
    """A rotation that jumps more than 180 degrees between two baked keys (a flip's 360 back to 0) becomes a step there (pre/post): read as a
    straight line it spun the body backwards through the floor in one key's time."""
    for chans in built['bones'].values():
        rot = chans.get('rotation')
        if not isinstance(rot, dict):
            continue
        ks = sorted(rot.items(), key=lambda kv: float(kv[0]))
        for (t0, v0), (t1, v1) in zip(ks, ks[1:]):
            a0 = v0 if isinstance(v0, list) else v0.get('vector', v0.get('post'))
            a1 = v1 if isinstance(v1, list) else v1.get('vector', v1.get('post'))
            if a0 is None or a1 is None:
                continue
            if any(abs(x - y) > 180 for x, y in zip(a0, a1)):
                rot[t1] = {'pre': a0, 'post': a1}


def generate(model):
    r = dict(ROLES[model])
    only = r.pop('only', None)
    hunt = r.pop('hunt', False) or model in HUNT
    if model in HUNT and 'draw' not in r and HUNT[model][1] > 0:
        r['draw'], r['walk'] = HUNT[model][0] * 1.0, HUNT[model][1]
    if 'draw' not in r:
        r.pop('walk', None)   # planted gaits need the drawn scale and the walk's speed
    tempo = r.pop('tempo', 1.7 if model.startswith(('um/', 'm3h/', 'mhef/', 'dino/')) else 1.0)
    fam, name = model.rsplit('/', 1)
    geo = json.load(open(os.path.join(ROOT, 'geo', fam, name + '.geo.json')))['minecraft:geometry'][0]
    r['S'] = geo['description'].get('visible_bounds_height', 4) * 16 / 48.0
    bones = {b['name'] for b in geo['bones']}
    r['LL'] = {b['name']: float(b.get('pivot', [0, 20, 0])[1]) for b in geo['bones']}   # each bone's height: a leg's length from its hip
    if hunt:   # the Hunt's rig, read from the model: the root the legs hang off, the torso above them, the paw under each lower leg
        par = {b['name']: b.get('parent') for b in geo['bones']}
        kids = {}
        for b, pa in par.items():
            kids.setdefault(pa, []).append(b)

        def chain(b):
            out = []
            while b:
                out.append(b)
                b = par.get(b)
            return out
        leg = r.get('legR') or r.get('armR')
        lc = chain(leg) if leg in par else []
        if lc:
            r.setdefault('root', lc[-1])
        r['legs_under'] = r.get('body') in lc
        if 'torso' not in r and not r['legs_under'] and r.get('body') in par:
            for b in chain(r['body']):
                if b not in lc:
                    r['torso'] = b
        for k, role in (('foreL', 'pawFL'), ('foreR', 'pawFR'), ('kneeL', 'pawHL'), ('kneeR', 'pawHR')):
            kb = r.get(k)
            if kb and role not in r:
                c = [x for x in kids.get(kb, []) if any(w in x.lower() for w in ('foot', 'hand', 'toe', 'feet', 'paw', 'leg3', 'claw'))]
                if c:
                    r[role] = c[0]
    for k, v in list(r.items()):   # a role named for a bone the model lacks is dropped (and said)
        if k in ('kind', 'S') or not isinstance(v, (str, list)) or v is None:
            continue
        if k == 'tail':
            r['tail'] = [b for b in v if b in bones]
        elif v not in bones:
            print('  %s: no bone %s for %s' % (model, v, k))
            r[k] = None
    path = os.path.join(ROOT, 'animations', fam, name + '.animation.json')
    text = open(path, encoding='utf-8').read()
    prefix = 'animation.%s.' % name if fam == 'um' else ''
    anims = json.loads(text)['animations']
    walk = [k for k in anims if k.endswith('walk') or k.endswith('swim')]
    r['WL'] = float(anims[walk[0]].get('animation_length', 2.0)) if walk else 2.0
    # the last run's: each one line, its comma before it (the comma at its end is the next one's)
    # (each value is cut by parsing it, so a closing brace that follows on the same line, as in the KOTM files, stays)
    dec = json.JSONDecoder()
    while True:
        m = re.search(r',\n\t\t"(?:animation\.[a-z_]+\.)?g_[a-z_0-9]+": ', text)
        if not m:
            break
        _, end = dec.raw_decode(text, m.end())
        text = text[:m.start()] + text[end:]
    # how far the trunk itself may pitch, roll and shift: where the legs hang off the model's root and not the body, a body that moves leaves its legs
    # behind (it lifted clean off them, the tail swinging up like a scorpion's); where they are the body's, the whole beast tips with it (feet off the ground)
    parent = {b['name']: b.get('parent') for b in geo['bones']}

    def under(b, top):
        while b:
            if b == top:
                return True
            b = parent.get(b)
        return False
    gain = 0.6 if r.get('legR') and r.get('body') and under(r['legR'], r['body']) else 0.3
    lines = []
    for clip, fn in CLIPS.items():
        if not r['tail'] and clip in ('g_tail_l', 'g_tail_r') or only is not None and clip not in only:
            continue
        a = fn(r)
        lag = {r.get('head'): 0.03, r.get('jaw'): 0.03}   # follow-through: the head a beat behind the neck, each tail joint behind the one before
        for i, tb in enumerate(r['tail']):
            lag[tb] = 0.04 * (i + 1)
        for key in list(a.ch):
            g = gain if key[0] in (r.get('body'), r.get('hips')) else 1.0
            dl = lag.get(key[0], 0.0)
            a.ch[key] = lambda t, f=a.ch[key], g=g, dl=dl, L=a.length: [x * g for x in f(min(L, max(0.0, t / FLOW - dl)))]
        a.length = round(a.length * FLOW, 3)
        lines.append(',\n\t\t' + json.dumps(prefix + clip) + ': ' + json.dumps(a.build(), separators=(',', ':')))
    for clip, fn in LOOPS.items():
        if not r['tail'] and clip == 'g_idle_lash':
            if only is None:
                continue
            fn = lambda r: g_idle(r, 2.4, 'breathe')   # no tail to lash: a fight idle all the same (BeastGait picks this name)
        a = fn(r)
        for key in list(a.ch):
            g = gain if key[0] in (r.get('body'), r.get('hips')) else 1.0
            a.ch[key] = lambda t, f=a.ch[key], g=g: [x * g for x in f(t)]
        lines.append(',\n\t\t' + json.dumps(prefix + clip) + ': ' + json.dumps(a.build(), separators=(',', ':')))
    if hunt:   # the Hunt's reaction set (tools/hunt_anims.py, docs/beasts/HUNT.md): real seconds, no FLOW; body and hips keep the same gain
        import hunt_anims
        rig = _rig(geo)
        rest_low = _low(rig, {}, 0.0)
        r.setdefault('cy', r['LL'].get(r.get('torso') or r.get('body'), 20.0))   # the body's middle above the root: a flip turns about it
        style = hunt_anims.STYLE.get(model, {})
        own = [(c, (lambda r, f=hunt_anims.ATTACKS[c], kw=kw: f(r, **kw))) for c, kw in style.items()]   # its own versions of the hunt moves
        for clip, fn in list(hunt_anims.CLIPS.items()) + own + list(hunt_anims.LOOPS.items()):
            a = fn(r)
            lag = {r.get('head'): 0.03, r.get('jaw'): 0.03}
            for i, tb in enumerate(r['tail']):
                lag[tb] = 0.04 * (i + 1)
            loop = clip in hunt_anims.LOOPS
            k = 1.0 if loop else tempo   # one-shots play on the procedure controller at its tempo: stretched so they last their authored time
            L0 = a.length
            for key in list(a.ch):
                g = gain if key[0] in (r.get('body'), r.get('hips')) else 1.0
                dl = 0.0 if loop else lag.get(key[0], 0.0)
                a.ch[key] = lambda t, f=a.ch[key], g=g, dl=dl, L=L0, k=k: [x * g for x in f(min(L, max(0.0, t / k - dl)))]
            a.length = round(L0 * k, 3)
            ground(a, r, rig, clip, rest_low)   # (a stepping loop is only ever lifted: its planted feet stay where they are)
            b = a.build()
            unwrap(b)
            if clip in hunt_anims.HELD:
                b['loop'] = 'hold_on_last_frame'
            lines.append(',\n\t\t' + json.dumps(prefix + clip) + ': ' + json.dumps(b, separators=(',', ':')))
    if END in text:
        i = text.rindex(END)
    elif '\n\t}\n}' in text:
        i = text.rindex('\n\t}\n}')   # (Great Jagras' file has no format version line)
    else:   # any other layout (the KOTM files): the brace that closes "animations", before the format version if there is one
        i = list(re.finditer(r'\}(\s*,\s*"geckolib_format_version"\s*:\s*[^,}\s]+)?\s*\}\s*$', text))[-1].start()
    text = text[:i] + ''.join(lines) + text[i:]
    json.loads(text)   # still JSON
    open(path, 'w', encoding='utf-8', newline='').write(text)
    return len(lines)


def main():
    for m in sys.argv[1:] or list(ROLES):
        print(m, generate(m), 'clips')


if __name__ == '__main__':
    main()
