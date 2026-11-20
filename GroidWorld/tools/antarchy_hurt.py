#!/usr/bin/env python3
"""Hand-crafted hurt reactions for Antarchy's small ten (docs/beasts/ANTARCHY.md, "Hurt animations by hand").

tools/antarchy_hunt_anims.py writes one generic set (body, neck, head, jaw, tail only) for all ten. A beast listed in CRAFTED here gets its own instead:
every limb, wing, claw and shell of that body takes the blow. antarchy_hunt_anims.py calls `crafted(name, A, out)` last, so the order never matters.

Authoring rules (ANIMATION_STYLE section 10): anticipation, the hit, overshoot, settle; a chain lags down its length (neck, head, jaws; each tail
segment later than the last); weight shifts onto the legs that are not hit; no limb sits unkeyed while the trunk moves. Times are real seconds (the
Hunt plays them at tempo 1.0). Every clip starts and ends on the idle's first frame for the bones it keys (Clip.build); -z is the front.

Run through antarchy_hunt_anims.py:   python tools/antarchy_hunt_anims.py hercules_beetle
"""
import copy
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from gen_antarchy_anims import Clip  # noqa: E402


# ---------------------------------------------------------------------------------------------------------------------------------------------------
# Hercules Beetle (650 hp, 3 x 4, a wrestler in armour). Faces -z. Six single-bone legs splayed in the idle (yaw +-44 front, +-33 rear, roll +-17):
# on a RIGHT leg a positive z roll lifts it (its own `cry` raises the front pair with z +41), on a LEFT leg a negative one. The wingcases are its armour:
# y +-47 opens them, and they clack shut. Lower mandible opens with a NEGATIVE x. Its own knocked_down / get_up / cry stand in for knockdown, get-up and
# the roars (antarchy_hunt_anims.MOBS 'own'): not replaced here.
# ---------------------------------------------------------------------------------------------------------------------------------------------------
HB_RIGHT = ('right_leg', 'right_leg2', 'right_leg3')
HB_LEFT = ('left_leg', 'left_leg2', 'left_leg3')


def hb_lift(c, t, front=0, mid=0, rear=0, side='both', roll=1.0):
    """Lift (positive degrees) or press down (negative) a pair of legs by rolling them out of the splay; `roll` scales it."""
    for i, deg in enumerate((front, mid, rear)):
        if not deg:
            continue
        if side in ('both', 'right'):
            c.key(t, HB_RIGHT[i], rot=[0, 0, deg * roll])
        if side in ('both', 'left'):
            c.key(t, HB_LEFT[i], rot=[0, 0, -deg * roll])


def hb_cases(c, t, deg, lift=0.0):
    """The wingcases open (deg of yaw, out) and tip up a little (x)."""
    c.key(t, 'left_wingcase', rot=[lift, deg, deg * 0.1])
    c.key(t, 'right_wingcase', rot=[lift, -deg, -deg * 0.1])


def hb_jaws(c, t, deg, upper=0.4):
    """Mandibles: deg opens the lower one (its x runs negative), the upper lifts a share of it."""
    c.key(t, 'lower_mandibule', rot=[-deg, 0, 0])
    c.key(t, 'upper_mandibule', rot=[-deg * upper, 0, 0])


def hb_head(c, t, pitch, yaw=0.0, roll=0.0, lagged=True):
    """Head and neck together: the neck leads, the head follows a little later (a lag of one frame is baked into the key time)."""
    c.key(t, 'neck', rot=[pitch * 0.45, yaw * 0.5, roll * 0.4])
    c.key(t + (0.04 if lagged else 0), 'head', rot=[pitch * 0.55, yaw * 0.5, roll * 0.6])


def hercules_beetle(A, out):
    idle = A['idle']
    R = {}

    def clip(n):
        return Clip(idle, n)

    # -- flinch from the front: it takes the blow on its brow, rocks back on the hind legs, the front pair come off the ground and stamp it back down,
    #    the armour flares and claps, the mandibles snap at the air.
    c = clip(0.7)
    c.key(0.07, 'torso', rot=[-9, 0, 0], pos=[0, 0.5, 5])
    c.key(0.07, 'Hercules_beetle', pos=[0, 1.2, 3])
    hb_head(c, 0.07, -16)
    hb_jaws(c, 0.08, 24)
    hb_cases(c, 0.08, 15, 8)
    hb_lift(c, 0.08, front=14, mid=-3, rear=-4)
    c.key(0.2, 'torso', rot=[3, 0, 0], pos=[0, 0, -1.5])
    c.key(0.2, 'Hercules_beetle', pos=[0, -0.8, -1])
    hb_head(c, 0.2, 7)
    hb_jaws(c, 0.2, -2)
    hb_cases(c, 0.22, 0)
    hb_lift(c, 0.2, front=-5, mid=0, rear=0)
    c.key(0.4, 'torso', rot=[-1, 0, 0], pos=[0, 0, 0.3])
    hb_head(c, 0.4, -2)
    hb_cases(c, 0.4, 5, 2)
    R['g_flinch_front'] = c.build()

    # -- flinch from a side (+x is 'left'): it is shoved off its feet toward the far side, the near legs fold and the far legs dig in and push back; the head
    #    snaps round to the blow and the near shell pops open.
    for side, s in (('left', 1), ('right', -1)):
        c = clip(0.7)
        near, far = ('left', 'right') if s == 1 else ('right', 'left')
        c.key(0.08, 'torso', rot=[-2, -7 * s, 8 * s], pos=[-3 * s, 0, 0.5])
        c.key(0.08, 'Hercules_beetle', pos=[-2.5 * s, 0.4, 0], rot=[0, -3 * s, 0])
        hb_head(c, 0.08, -4, yaw=15 * s, roll=5 * s)
        hb_jaws(c, 0.09, 14)
        hb_cases(c, 0.1, 6, 2)
        c.key(0.1, '%s_wingcase' % near, rot=[6, 22 * s, 2 * s])
        hb_lift(c, 0.08, front=14, mid=10, rear=6, side=near)
        hb_lift(c, 0.08, front=-6, mid=-5, rear=-4, side=far)
        c.key(0.22, 'torso', rot=[0, 2 * s, -3 * s], pos=[0.8 * s, 0, 0])
        c.key(0.22, 'Hercules_beetle', pos=[0.8 * s, -0.6, 0], rot=[0, 1.5 * s, 0])
        hb_head(c, 0.22, 0, yaw=-5 * s)
        hb_lift(c, 0.22, front=-4, mid=-3, rear=-2, side=near)
        hb_lift(c, 0.22, front=3, mid=2, rear=2, side=far)
        hb_cases(c, 0.25, 0)
        c.key(0.42, 'torso', rot=[0, 0, 1 * s])
        R['g_flinch_' + side] = c.build()

    # -- flinch from behind: it lurches forward onto its horn, the shell takes the hit and bursts open, the hind legs kick out and the head ducks under.
    c = clip(0.75)
    c.key(0.07, 'torso', rot=[8, 0, 0], pos=[0, -0.5, -5])
    c.key(0.07, 'Hercules_beetle', pos=[0, 0.6, -2.5])
    hb_head(c, 0.07, 12)
    hb_jaws(c, 0.08, 12)
    hb_cases(c, 0.07, 30, 14)
    hb_lift(c, 0.08, front=-4, mid=4, rear=24)
    c.key(0.22, 'torso', rot=[-3, 0, 0], pos=[0, 0, 1])
    c.key(0.22, 'Hercules_beetle', pos=[0, -0.6, 0.8])
    hb_head(c, 0.22, -9)
    hb_jaws(c, 0.22, 20)
    hb_cases(c, 0.28, 8, 4)
    hb_lift(c, 0.22, front=0, mid=0, rear=-5)
    c.key(0.42, 'torso', rot=[1, 0, 0])
    hb_head(c, 0.42, 1)
    hb_cases(c, 0.45, 0)
    R['g_flinch_rear'] = c.build()

    # -- head toss: the beast ducks its horns to the ground, hooks up, and throws its whole head to either side to shake off what hit it. It is the horn
    #    that does the work: the neck loads low, the weight goes to the hind legs and the front pair lifts with the throw.
    c = clip(1.0)
    c.key(0.16, 'torso', rot=[6, 0, 0], pos=[0, -0.8, -1.5])
    hb_head(c, 0.16, 22, lagged=False)
    hb_jaws(c, 0.16, 4)
    hb_lift(c, 0.16, front=-6)
    c.key(0.34, 'torso', rot=[-9, 0, 0], pos=[0, 1, 3])
    c.key(0.34, 'Hercules_beetle', pos=[0, 0.8, 1.5])
    hb_head(c, 0.34, -34, lagged=False)
    hb_jaws(c, 0.34, 26)
    hb_lift(c, 0.34, front=17, mid=2, rear=-3)
    hb_cases(c, 0.34, 6, 3)
    hb_head(c, 0.52, -26, yaw=-20, roll=-8)
    c.key(0.52, 'torso', rot=[-6, 0, 3])
    hb_head(c, 0.68, -22, yaw=18, roll=7)
    c.key(0.68, 'torso', rot=[-4, 0, -3])
    hb_jaws(c, 0.52, 14)
    hb_jaws(c, 0.68, 20)
    hb_head(c, 0.84, -8, yaw=-5)
    hb_lift(c, 0.84, front=3)
    c.key(0.84, 'torso', rot=[-1, 0, 0])
    hb_cases(c, 0.86, 0)
    R['g_head_toss'] = c.build()

    # -- break reel: a part of it has been torn off. It rears away with the shell burst open and the front legs scrabbling, the horn flung back, jaws
    #    wide; then it comes down hard on the front legs, the shell clapping shut, and sags to gather itself.
    c = clip(1.5)
    c.key(0.2, 'torso', rot=[-24, 0, 0], pos=[0, 4, 9])
    c.key(0.2, 'Hercules_beetle', pos=[0, 3.5, 5])
    hb_head(c, 0.2, -30)
    hb_jaws(c, 0.2, 38)
    hb_cases(c, 0.2, 44, 22)
    hb_lift(c, 0.2, front=52, mid=14, rear=-8)
    c.key(0.2, 'right_leg', rot=[-26, 0, 0])
    c.key(0.2, 'left_leg', rot=[-26, 0, 0])
    # the front legs scrabble: out of step with each other
    c.key(0.36, 'right_leg', rot=[-34, 10, 62])
    c.key(0.36, 'left_leg', rot=[-14, -6, -46])
    c.key(0.52, 'right_leg', rot=[-14, -6, 40])
    c.key(0.52, 'left_leg', rot=[-34, 10, -64])
    c.key(0.36, 'torso', rot=[-22, 0, 4], pos=[0, 3.8, 8])
    c.key(0.52, 'torso', rot=[-20, 0, -4], pos=[0, 3.2, 7])
    hb_head(c, 0.36, -26, yaw=10)
    hb_head(c, 0.52, -22, yaw=-10)
    hb_jaws(c, 0.36, 30)
    hb_jaws(c, 0.52, 34)
    hb_cases(c, 0.5, 36, 18)
    c.key(0.78, 'torso', rot=[9, 0, 0], pos=[0, -1.8, -3])      # comes down hard
    c.key(0.78, 'Hercules_beetle', pos=[0, -2.2, -1.5])
    hb_head(c, 0.78, 16)
    hb_jaws(c, 0.78, 4)
    hb_cases(c, 0.8, 2)
    hb_lift(c, 0.78, front=-8, mid=-5, rear=-4)
    c.key(0.78, 'right_leg', rot=[4, 0, 0])
    c.key(0.78, 'left_leg', rot=[4, 0, 0])
    c.key(1.1, 'torso', rot=[5, 0, 0], pos=[0, -1.2, -1.5])
    c.key(1.1, 'Hercules_beetle', pos=[0, -1.4, -0.5])
    hb_head(c, 1.1, 9)
    hb_lift(c, 1.1, front=-4, mid=-3, rear=-2)
    R['g_break_reel'] = c.build()

    # -- stagger: dazed. It sways its whole body from side to side, the legs shuffle one after another to hold it up, the head hangs and lolls, the jaws
    #    slack, one shell slightly ajar.
    c = clip(1.8)
    for t, sgn in ((0.35, 1), (0.9, -1), (1.4, 1)):
        c.key(t, 'torso', rot=[5, 5 * sgn, 8 * sgn], pos=[-2 * sgn, -1.2, 0])
        c.key(t, 'Hercules_beetle', pos=[-2 * sgn, -1.5, 0], rot=[0, 3 * sgn, 0])
        hb_head(c, t, 18, yaw=-10 * sgn, roll=-6 * sgn)
        hb_jaws(c, t, -5 + 4 * sgn)
        hb_cases(c, t + 0.05, 5 if sgn > 0 else 2, 3)
    # legs: each lifts and re-plants a step behind the lean, in turn (front right, mid left, rear right, front left, mid right, rear left)
    seq = [('right_leg', 0.2), ('left_leg2', 0.4), ('right_leg3', 0.6), ('left_leg', 0.8), ('right_leg2', 1.0), ('left_leg3', 1.2), ('right_leg', 1.4)]
    for name, t in seq:
        sg = 1 if name.startswith('right') else -1
        c.key(t, name, rot=[-6, 8 * sg, 20 * sg])
        c.key(t + 0.14, name, rot=[2, 0, -3 * sg])
    R['g_stagger'] = c.build()

    # -- last stand: the beast gathers itself low, then rears to its full height and hammers the ground with its front legs, shell wide open and shivering,
    #    mandibles clacking. A final slam.
    c = clip(2.0)
    c.key(0.35, 'torso', rot=[10, 0, 0], pos=[0, -2.5, -2])
    c.key(0.35, 'Hercules_beetle', pos=[0, -3, -1])
    hb_head(c, 0.35, 16)
    hb_jaws(c, 0.35, 2)
    hb_lift(c, 0.35, front=-10, mid=-8, rear=-8)
    c.key(0.7, 'torso', rot=[-26, 0, 0], pos=[0, 5, 10])
    c.key(0.7, 'Hercules_beetle', pos=[0, 4, 5.5])
    hb_head(c, 0.7, -34)
    hb_jaws(c, 0.7, 40)
    hb_cases(c, 0.7, 46, 24)
    hb_lift(c, 0.7, front=0, mid=12, rear=-8)
    c.key(0.7, 'right_leg', rot=[-30, 0, 55])
    c.key(0.7, 'left_leg', rot=[-30, 0, -55])
    # hammering: the pair beats down and up three times, out of step
    for i, t in enumerate((0.95, 1.2, 1.45)):
        up, dn = (60, 6) if i % 2 == 0 else (6, 60)
        c.key(t, 'right_leg', rot=[-10 if up > dn else -34, 0, up])
        c.key(t, 'left_leg', rot=[-10 if dn > up else -34, 0, -dn])
        hb_jaws(c, t, 40 if i != 1 else 14)
        hb_cases(c, t, 40 + 6 * (i % 2), 22)
        c.key(t, 'torso', rot=[-26 + 2 * (i % 2), 0, 0], pos=[0, 5, 10])
    c.key(1.7, 'torso', rot=[8, 0, 0], pos=[0, -2, -3])                # the slam
    c.key(1.7, 'Hercules_beetle', pos=[0, -2.6, -1.5])
    hb_head(c, 1.7, 14)
    hb_jaws(c, 1.7, 6)
    hb_cases(c, 1.72, 4)
    hb_lift(c, 1.7, front=-8, mid=-6, rear=-5)
    c.key(1.7, 'right_leg', rot=[4, 0, 0])
    c.key(1.7, 'left_leg', rot=[4, 0, 0])
    R['g_last_stand'] = c.build()
    return R


# ---------------------------------------------------------------------------------------------------------------------------------------------------
# Emperor Scorpion (420 hp, 6 x 3, an armoured duelist). Faces -z. Eight two-bone legs (upper leg z roll: negative on a LEFT leg, positive on a right,
# raises it toward a fan; knee `leg2`/`leg4`... z +-90 folded). Claws: arm (shoulder), arm2 (elbow), claw, claw_open (the movable finger: right y -32 open,
# +8 shut; left 40 open, 15 shut). Mandibles open with a big negative x and y +-47 apart. Tail: tail_base x 0 (90 throws it over the head), tail 55 and
# tail2 92 curled over the back, smaller = reaching out. Its own `agro` stands in for the roars.
# ---------------------------------------------------------------------------------------------------------------------------------------------------
SC_LEFT = ('left_leg', 'left_leg3', 'left_leg_back', 'left_leg_back3')
SC_RIGHT = ('right_leg', 'right_leg3', 'right_leg_back', 'right_leg_back3')
SC_KNEE_L = ('left_leg2', 'left_leg4', 'left_leg_back2', 'left_leg_back4')
SC_KNEE_R = ('right_leg2', 'right_leg4', 'right_leg_back2', 'right_leg_back4')


def sc_legs(c, t, fan=0.0, knee=0.0, which=(0, 1, 2, 3), side='both'):
    """fan: positive raises the legs out and up (the belly drops toward the floor), negative stands them steeper; knee: positive straightens... see ANTARCHY.md."""
    for i in which:
        if side in ('both', 'left'):
            c.key(t, SC_LEFT[i], rot=[0, 0, -fan])
            c.key(t, SC_KNEE_L[i], rot=[0, 0, knee])
        if side in ('both', 'right'):
            c.key(t, SC_RIGHT[i], rot=[0, 0, fan])
            c.key(t, SC_KNEE_R[i], rot=[0, 0, -knee])


def sc_claws(c, t, shut=0.0, sweep=0.0, reach=0.0, side='both'):
    """shut: 0 as at rest, 1 shut tight, -1 flung open; sweep: the arms swung out (+) or across the front (-); reach: the elbows straightened."""
    for sd, sg in (('right', 1), ('left', -1)):
        if side not in ('both', sd):
            continue
        c.key(t, '%s_claw_open' % sd, rot=[0, sg * 40 * shut, 0])
        c.key(t, '%s_arm' % sd, rot=[0, sg * sweep, sg * sweep * 0.5])
        c.key(t, '%s_arm2' % sd, rot=[reach * 0.4, -sg * reach, -sg * reach * 0.4])


def sc_mandibles(c, t, deg):
    c.key(t, 'right_mandibule', rot=[-deg * 1.0, deg * 0.5, 0])
    c.key(t, 'left_mandibule', rot=[-deg * 1.0, -deg * 0.5, 0])


def sc_tail(c, t, curl=0.0, yaw=0.0, throw=0.0):
    """curl: negative reaches the tail out, positive curls it tighter; yaw swings the whole tail; throw: tail_base over the head."""
    c.key(t, 'tail_base', rot=[throw, yaw * 0.5, 0])
    c.key(t + 0.04, 'tail', rot=[curl, yaw * 0.7, 0])
    c.key(t + 0.08, 'tail2', rot=[curl * 1.4, yaw, 0])


def emperor_scorpion(A, out):
    idle = A['idle']
    R = {}

    def clip(n):
        return Clip(idle, n)

    # -- flinch front: it rocks back on its hind legs, the claws slam shut in front of its face to guard it and the tail whips forward over its head.
    c = clip(0.7)
    c.key(0.07, 'torso', rot=[-9, 0, 0], pos=[0, 1, 4])
    c.key(0.07, 'body', pos=[0, 0.5, 1.5])
    c.key(0.08, 'head', rot=[-14, 0, 0])
    sc_mandibles(c, 0.08, 40)
    sc_claws(c, 0.07, shut=1.0, sweep=-14, reach=0)
    sc_tail(c, 0.07, curl=-14, throw=14)
    sc_legs(c, 0.08, fan=0, knee=0)
    sc_legs(c, 0.08, fan=-6, which=(0, 1), side='both')
    c.key(0.22, 'torso', rot=[3, 0, 0], pos=[0, -1.4, -1])
    c.key(0.22, 'body', pos=[0, -1.5, -0.5])
    c.key(0.22, 'head', rot=[6, 0, 0])
    sc_mandibles(c, 0.22, 0)
    sc_claws(c, 0.22, shut=-0.3, sweep=4)
    sc_tail(c, 0.2, curl=6, throw=-4)
    sc_legs(c, 0.22, fan=5, knee=-6)
    c.key(0.42, 'torso', rot=[-1, 0, 0])
    R['g_flinch_front'] = c.build()

    # -- flinch from the side: shoved away from the blow, the near claw sweeps across to catch it, the far legs dig in, the tail swings to balance.
    for side, s in (('left', 1), ('right', -1)):
        near = 'left' if s == 1 else 'right'
        far = 'right' if s == 1 else 'left'
        c = clip(0.7)
        c.key(0.08, 'torso', rot=[-1, -8 * s, 8 * s], pos=[-3 * s, 0, 0.5])
        c.key(0.08, 'body', pos=[-2 * s, 0, 0], rot=[0, -3 * s, 0])
        c.key(0.08, 'head', rot=[-5, 14 * s, 0])
        sc_mandibles(c, 0.1, 24)
        sc_claws(c, 0.08, shut=0.9, sweep=-14, side=near)
        sc_claws(c, 0.08, shut=-0.4, sweep=10, side=far)
        sc_tail(c, 0.08, curl=0, yaw=22 * s)
        sc_legs(c, 0.08, fan=7, knee=-4, side=near)
        sc_legs(c, 0.08, fan=-6, side=far)
        c.key(0.24, 'torso', rot=[0, 2 * s, -2 * s], pos=[1 * s, 0, 0])
        c.key(0.24, 'body', pos=[0.8 * s, -1, 0])
        c.key(0.24, 'head', rot=[2, -4 * s, 0])
        sc_claws(c, 0.24, shut=0, sweep=-3, side=near)
        sc_tail(c, 0.24, yaw=-10 * s)
        sc_legs(c, 0.24, fan=-2, side=near)
        sc_mandibles(c, 0.26, 0)
        c.key(0.45, 'torso', rot=[0, 0, 1 * s])
        R['g_flinch_' + side] = c.build()

    # -- flinch from behind: the stinger takes it: the tail thrown out sideways and back, the body lurches forward onto its front legs, the claws flare open
    #    in alarm.
    c = clip(0.75)
    c.key(0.07, 'torso', rot=[7, 0, 0], pos=[0, -0.5, -4])
    c.key(0.07, 'body', pos=[0, 0.5, -2])
    c.key(0.08, 'head', rot=[10, 0, 0])
    sc_mandibles(c, 0.1, 20)
    sc_claws(c, 0.08, shut=-0.8, sweep=16, reach=10)
    sc_tail(c, 0.06, curl=-22, yaw=-24, throw=30)
    sc_legs(c, 0.08, fan=-8, which=(2, 3))
    sc_legs(c, 0.08, fan=5, which=(0,))
    c.key(0.2, 'torso', rot=[-3, 0, 0], pos=[0, 0, 1])
    c.key(0.2, 'body', pos=[0, -1.2, 0.8])
    sc_tail(c, 0.2, curl=8, yaw=20, throw=-8)
    sc_claws(c, 0.2, shut=0.2, sweep=-4)
    sc_legs(c, 0.22, fan=0)
    sc_tail(c, 0.34, curl=-3, yaw=-8)
    R['g_flinch_rear'] = c.build()

    # -- head toss: the mandibles gape and clack, the claws are thrown up and apart and hammered shut, the tail quivers high.
    c = clip(1.0)
    c.key(0.18, 'torso', rot=[-11, 0, 0], pos=[0, 2.5, 1.5])
    c.key(0.18, 'head', rot=[-26, 0, 0])
    sc_mandibles(c, 0.18, 70)
    sc_claws(c, 0.18, shut=-1.0, sweep=22, reach=20)
    sc_tail(c, 0.18, curl=-10, throw=20)
    sc_legs(c, 0.18, fan=-4)
    for t, m, sh in ((0.34, 8, 1.0), (0.5, 66, -1.0), (0.66, 10, 1.0)):
        sc_mandibles(c, t, m)
        sc_claws(c, t, shut=sh, sweep=20 if sh < 0 else 6, reach=14 if sh < 0 else 0)
        c.key(t, 'head', rot=[-20 + 6 * sh, 5 * sh, 0])
        sc_tail(c, t, curl=-8, yaw=8 * sh, throw=18)
    c.key(0.86, 'torso', rot=[-2, 0, 0])
    R['g_head_toss'] = c.build()

    # -- break reel: the break has hurt it badly. It rears on its hind legs with the front pairs clawing at the air, claws flung wide, tail thrown over, then
    #    slams down and sags.
    c = clip(1.5)
    c.key(0.2, 'torso', rot=[-24, 0, 0], pos=[0, 7, 4])
    c.key(0.2, 'body', pos=[0, 4, 2])
    c.key(0.22, 'head', rot=[-30, 0, 0])
    sc_mandibles(c, 0.22, 85)
    sc_claws(c, 0.2, shut=-1.2, sweep=30, reach=24)
    sc_tail(c, 0.2, curl=-24, throw=60)
    sc_legs(c, 0.2, fan=22, knee=-10, which=(0, 1))
    sc_legs(c, 0.2, fan=-6, which=(2, 3))
    for t, sg in ((0.4, 1), (0.6, -1)):
        sc_legs(c, t, fan=26 if sg > 0 else 12, knee=-14, which=(0, 1), side='left')
        sc_legs(c, t, fan=12 if sg > 0 else 26, knee=-14, which=(0, 1), side='right')
        sc_claws(c, t, shut=-1.0 + 0.5 * sg, sweep=26, reach=18)
        sc_tail(c, t, curl=-20, yaw=18 * sg, throw=56)
        c.key(t, 'torso', rot=[-22, 0, 3 * sg], pos=[0, 6.5, 4])
        c.key(t + 0.02, 'head', rot=[-28, 8 * sg, 0])
    c.key(0.82, 'torso', rot=[8, 0, 0], pos=[0, -2.5, -3])        # the slam
    c.key(0.82, 'body', pos=[0, -2.5, -1.5])
    c.key(0.84, 'head', rot=[12, 0, 0])
    sc_mandibles(c, 0.84, 6)
    sc_claws(c, 0.82, shut=0.7, sweep=-6)
    sc_tail(c, 0.8, curl=10, yaw=0, throw=-8)
    sc_legs(c, 0.82, fan=8, knee=-8)
    c.key(1.15, 'torso', rot=[5, 0, 0], pos=[0, -1.6, -1])
    c.key(1.15, 'body', pos=[0, -1.4, 0])
    sc_legs(c, 1.15, fan=4, knee=-4)
    R['g_break_reel'] = c.build()

    # -- stagger: dazed. The body sways side to side, legs buckle and re-plant one after another, claws droop open, the tail lolls, the head hangs.
    c = clip(1.8)
    for t, sg in ((0.35, 1), (0.9, -1), (1.4, 1)):
        c.key(t, 'torso', rot=[6, 4 * sg, 9 * sg], pos=[-2 * sg, -1.5, 0])
        c.key(t, 'body', pos=[-2 * sg, -2, 0], rot=[0, 3 * sg, 0])
        c.key(t, 'head', rot=[16, -12 * sg, -5 * sg])
        sc_claws(c, t, shut=-0.5, sweep=6 * sg, reach=-6)
        sc_tail(c, t, curl=4, yaw=-16 * sg)
        sc_mandibles(c, t, 8)
    for i, t in enumerate((0.25, 0.5, 0.75, 1.0, 1.25, 1.5)):
        pair = i % 4
        for sd in ('left', 'right'):
            if (i + (sd == 'right')) % 2 == 0:
                sc_legs(c, t, fan=14, knee=-8, which=(pair,), side=sd)
                sc_legs(c, t + 0.16, fan=0, which=(pair,), side=sd)
    R['g_stagger'] = c.build()

    # -- knockdown: the legs give way and fan out, the belly comes down, the whole body rolls onto its side; the claws and tail fall limp. Held.
    c = clip(1.2)
    c.key(0.3, 'torso', rot=[4, 0, 10], pos=[0, -2, 0])
    c.key(0.3, 'body', pos=[0, -3, 0])
    sc_legs(c, 0.3, fan=14, knee=-12)
    sc_claws(c, 0.3, shut=-0.8, sweep=8, reach=-10)
    sc_tail(c, 0.3, curl=14, yaw=10, throw=-6)
    c.key(0.3, 'head', rot=[12, 0, 0])
    c.key(0.75, 'torso', rot=[8, 0, 26], pos=[0, -4, 0])
    c.key(0.75, 'body', pos=[0, -5, 0], rot=[0, 0, 6])
    sc_legs(c, 0.75, fan=24, knee=-20)
    sc_legs(c, 0.75, fan=34, knee=-26, side='right')
    sc_claws(c, 0.75, shut=-1.0, sweep=14, reach=-16)
    sc_tail(c, 0.75, curl=24, yaw=26, throw=-12)
    c.key(0.75, 'head', rot=[22, 0, 8])
    sc_mandibles(c, 0.75, 22)
    a = c.build()
    a['loop'] = 'hold_on_last_frame'
    R['g_knockdown'] = a
    R['g_get_up'] = _get_up(idle, a)
    return R


# ---------------------------------------------------------------------------------------------------------------------------------------------------
# Nightmare (380 hp, flies; bat-winged dream beast). Faces -z. torso x -16 at rest (the roar arches it to -26, the lunge to -37); head -x lifts it, jaw +x
# opens; wings: L_Wing y +18 rest, +38 spread, R mirrored; Wing3 (the outer finger) y -30 rest, -55 unfolded on the left (+ on the right). Legs tuck
# (Tight x -20, leg 42). Tail 3 segments, yaw swings. It hangs in the air: the fall is a nose-down tumble with the wings crumpled.
# ---------------------------------------------------------------------------------------------------------------------------------------------------
def nm_wings(c, t, spread=0.0, fold=0.0, flap=0.0, side='both', lag=0.0):
    """spread: the main wing swung out (+) or swept back (-) by that many degrees; fold: the outer finger unfolded (+) or tucked (-); flap: z (down +)."""
    for sd, sg in (('L', 1), ('R', -1)):
        if side not in ('both', sd):
            continue
        c.key(t, '%s_Wing' % sd, rot=[0, sg * spread, sg * flap * -1])
        c.key(t + 0.03 + lag, '%s_Wing2' % sd, rot=[0, sg * spread * 0.4, sg * flap * -0.8])
        c.key(t + 0.06 + lag, '%s_Wing3' % sd, rot=[0, -sg * fold, sg * flap * -0.6])


def nm_legs(c, t, tuck=0.0, kick=0.0):
    for sd in ('L', 'R'):
        c.key(t, '%s_Tight' % sd, rot=[tuck, 0, 0])
        c.key(t, '%s_leg' % sd, rot=[kick, 0, 0])
        c.key(t, '%s_foot' % sd, rot=[kick * 0.5, 0, 0])


def nm_tail(c, t, pitch=0.0, yaw=0.0, lag=0.05):
    for i, b in enumerate(('Tail', 'Tail2', 'Tail3')):
        c.key(t + i * lag, b, rot=[pitch * (1 + 0.4 * i), yaw * (1 + 0.5 * i), 0])


def nm_head(c, t, pitch, yaw=0.0, roll=0.0):
    c.key(t, 'neck', rot=[pitch * 0.5, yaw * 0.5, roll * 0.4])
    c.key(t + 0.04, 'head', rot=[pitch * 0.5, yaw * 0.5, roll * 0.6])


def nightmare(A, out):
    idle = A['idle']
    R = {}

    def clip(n):
        return Clip(idle, n)

    c = clip(0.7)                        # front: thrown back, wings snap wide, jaws gape, legs draw up, the tail lashes
    c.key(0.07, 'torso', rot=[-13, 0, 0])
    c.key(0.07, 'body', pos=[0, 1, 3])
    nm_head(c, 0.07, -22)
    c.key(0.09, 'jaw', rot=[26, 0, 0])
    nm_wings(c, 0.07, spread=20, fold=18, flap=-14)
    nm_legs(c, 0.08, tuck=-10, kick=14)
    nm_tail(c, 0.07, pitch=-10, yaw=14)
    c.key(0.22, 'torso', rot=[4, 0, 0])
    c.key(0.22, 'body', pos=[0, -1, -1])
    nm_head(c, 0.22, 6)
    c.key(0.22, 'jaw', rot=[-6, 0, 0])
    nm_wings(c, 0.22, spread=-6, fold=-6, flap=10)
    nm_legs(c, 0.22, tuck=4, kick=-4)
    nm_tail(c, 0.22, pitch=6, yaw=-10)
    c.key(0.42, 'torso', rot=[-1, 0, 0])
    R['g_flinch_front'] = c.build()

    for side, s in (('left', 1), ('right', -1)):        # sides: rolled away, the near wing snaps in to shield, the far wing flares, the head whips round
        near = 'L' if s == 1 else 'R'
        far = 'R' if s == 1 else 'L'
        c = clip(0.7)
        c.key(0.08, 'torso', rot=[-3, -6 * s, 14 * s])
        c.key(0.08, 'body', pos=[-3 * s, 0.5, 0], rot=[0, 0, 6 * s])
        nm_head(c, 0.08, -5, yaw=22 * s, roll=6 * s)
        c.key(0.1, 'jaw', rot=[16, 0, 0])
        nm_wings(c, 0.08, spread=-18, fold=-14, flap=16, side=near)
        nm_wings(c, 0.08, spread=24, fold=14, flap=-10, side=far)
        nm_legs(c, 0.08, tuck=-8, kick=8)
        nm_tail(c, 0.08, yaw=26 * s)
        c.key(0.24, 'torso', rot=[0, 2 * s, -4 * s])
        c.key(0.24, 'body', pos=[1 * s, -0.5, 0], rot=[0, 0, -2 * s])
        nm_head(c, 0.24, 2, yaw=-6 * s)
        nm_wings(c, 0.24, spread=4, fold=2, flap=-3)
        nm_tail(c, 0.24, yaw=-12 * s)
        c.key(0.45, 'torso', rot=[0, 0, 1 * s])
        R['g_flinch_' + side] = c.build()

    c = clip(0.75)                        # rear: pitched forward, wings slammed back, the tail whips up, the legs kick out
    c.key(0.07, 'torso', rot=[9, 0, 0])
    c.key(0.07, 'body', pos=[0, -1, -4])
    nm_head(c, 0.07, 14)
    c.key(0.09, 'jaw', rot=[20, 0, 0])
    nm_wings(c, 0.07, spread=-22, fold=-18, flap=18)
    nm_legs(c, 0.08, tuck=8, kick=-14)
    nm_tail(c, 0.06, pitch=-26, yaw=16, lag=0.04)
    c.key(0.22, 'torso', rot=[-4, 0, 0])
    c.key(0.22, 'body', pos=[0, 0.8, 1])
    nm_head(c, 0.22, -8)
    nm_wings(c, 0.22, spread=14, fold=12, flap=-10)
    nm_tail(c, 0.22, pitch=8, yaw=-12)
    nm_legs(c, 0.22, tuck=-3, kick=4)
    c.key(0.45, 'torso', rot=[1, 0, 0])
    R['g_flinch_rear'] = c.build()

    c = clip(1.0)                         # head toss: it flings its head from side to side with its jaws open, the wings half spread and beating
    c.key(0.18, 'torso', rot=[-10, 0, 0])
    nm_head(c, 0.18, -28)
    c.key(0.2, 'jaw', rot=[40, 0, 0])
    nm_wings(c, 0.18, spread=16, fold=12, flap=-10)
    for t, sg in ((0.36, 1), (0.54, -1), (0.72, 1)):
        nm_head(c, t, -18, yaw=26 * sg, roll=10 * sg)
        c.key(t, 'torso', rot=[-8, 4 * sg, 4 * sg])
        c.key(t + 0.02, 'jaw', rot=[34 if sg > 0 else 14, 0, 0])
        nm_wings(c, t, spread=10 * sg + 8, fold=6, flap=-8 * sg)
        nm_tail(c, t, yaw=-16 * sg)
    nm_head(c, 0.9, -4)
    R['g_head_toss'] = c.build()

    c = clip(1.5)                         # break reel: a shriek with the wings flung fully open and the body arched; then they crumple in
    c.key(0.2, 'torso', rot=[-26, 0, 0])
    c.key(0.2, 'body', pos=[0, 3, 4])
    nm_head(c, 0.2, -38)
    c.key(0.22, 'jaw', rot=[52, 0, 0])
    nm_wings(c, 0.2, spread=30, fold=28, flap=-22)
    nm_legs(c, 0.2, tuck=-14, kick=20)
    nm_tail(c, 0.2, pitch=-14, yaw=20)
    for t, sg in ((0.4, 1), (0.6, -1)):
        c.key(t, 'torso', rot=[-24, 0, 4 * sg])
        nm_wings(c, t, spread=32, fold=30, flap=-26 + 8 * sg)
        nm_head(c, t, -34, yaw=10 * sg)
        nm_tail(c, t, pitch=-12, yaw=-24 * sg)
    c.key(0.88, 'torso', rot=[8, 0, 0])
    c.key(0.88, 'body', pos=[0, -2.5, -2])
    nm_head(c, 0.88, 18)
    c.key(0.9, 'jaw', rot=[2, 0, 0])
    nm_wings(c, 0.88, spread=-14, fold=-24, flap=18)
    nm_legs(c, 0.88, tuck=6, kick=-8)
    nm_tail(c, 0.88, pitch=10, yaw=0)
    c.key(1.2, 'torso', rot=[4, 0, 0])
    c.key(1.2, 'body', pos=[0, -1.2, -1])
    nm_wings(c, 1.2, spread=-5, fold=-8, flap=6)
    R['g_break_reel'] = c.build()

    c = clip(1.8)                         # stagger: reeling in the air, listing side to side, wings beating out of time, head hanging, tail dragging
    for t, sg in ((0.35, 1), (0.9, -1), (1.4, 1)):
        c.key(t, 'torso', rot=[8, 4 * sg, 14 * sg])
        c.key(t, 'body', pos=[-3 * sg, -2.4, 0], rot=[0, 0, 7 * sg])
        nm_head(c, t, 20, yaw=-14 * sg, roll=-8 * sg)
        nm_wings(c, t, spread=-8 + 24 * sg, fold=-10 + 14 * sg, flap=-8 * sg, side='L')
        nm_wings(c, t, spread=-8 - 24 * sg, fold=-10 - 14 * sg, flap=8 * sg, side='R')
        nm_legs(c, t, tuck=6, kick=-6)
        nm_tail(c, t, pitch=10, yaw=-18 * sg)
        c.key(t + 0.02, 'jaw', rot=[10, 0, 0])
    R['g_stagger'] = c.build()

    c = clip(1.2)                          # knockdown: it drops: nose first, the wings crumpled up behind, the legs hanging. Held.
    c.key(0.35, 'torso', rot=[26, 0, 16])
    c.key(0.35, 'body', pos=[0, -5, 2], rot=[0, 0, 8])
    nm_head(c, 0.35, 26, yaw=-12, roll=-10)
    nm_wings(c, 0.35, spread=-20, fold=-24, flap=-10)
    nm_legs(c, 0.35, tuck=10, kick=-10)
    nm_tail(c, 0.35, pitch=14, yaw=18)
    c.key(0.8, 'torso', rot=[20, 0, 24])
    c.key(0.8, 'body', pos=[0, -8, 3], rot=[0, 0, 14])
    nm_head(c, 0.8, 30, yaw=-14, roll=-14)
    c.key(0.82, 'jaw', rot=[22, 0, 0])
    nm_wings(c, 0.8, spread=-30, fold=-34, flap=-18, side='L')
    nm_wings(c, 0.8, spread=-18, fold=-34, flap=-26, side='R')
    nm_legs(c, 0.8, tuck=12, kick=-14)
    nm_tail(c, 0.8, pitch=18, yaw=24)
    a = c.build()
    a['loop'] = 'hold_on_last_frame'
    R['g_knockdown'] = a
    R['g_get_up'] = _get_up(idle, a)
    return R


# ---------------------------------------------------------------------------------------------------------------------------------------------------
# Basilisk (320 hp, a serpent: upper body, a four-part neck, a head with brows, a jaw and a three-part tongue, a five-part tail coiled in a spiral).
# Faces -z. Pitch: negative rears the front back and up (its Strike coils at upper_body -28), positive throws it forward and down. The tail spiral's
# rest yaws are tail -32, tail_2 70, tail_3 72, tail_4 48, tail_5 50: more of each tightens the coil, less lets it loose.
# ---------------------------------------------------------------------------------------------------------------------------------------------------
BS_NECK = ('neck', 'neck_1', 'neck_2', 'neck_3')
BS_TAIL = ('tail', 'tail_2', 'tail_3', 'tail_4', 'tail_5')
BS_TAIL_SIGN = (-1, 1, 1, 1, 1)


def bs_neck(c, t, pitch=0.0, yaw=0.0, roll=0.0, head=None, lag=0.03):
    """Along the neck: the pitch shared out (the base takes most), the yaw rising toward the head, each part a little later than the one before."""
    w = (0.3, 0.3, 0.2, 0.2)
    for i, b in enumerate(BS_NECK):
        c.key(t + i * lag, b, rot=[pitch * w[i], yaw * (0.15 + 0.3 * i / 3), roll * 0.25])
    c.key(t + 4 * lag, 'head', rot=[pitch * 0.3 if head is None else head, yaw * 0.4, roll * 0.3])


def bs_tail(c, t, tighten=0.0, wave=0.0, lag=0.05):
    """tighten: more coil (+) or looser (-); wave: a sideways travelling kick down the tail."""
    for i, b in enumerate(BS_TAIL):
        c.key(t + i * lag, b, rot=[0, BS_TAIL_SIGN[i] * tighten + wave * (1 + 0.25 * i) * (1 if i % 2 == 0 else -1) * 0.6, 0])


def bs_mouth(c, t, jaw=0.0, tongue=0.0):
    c.key(t, 'jaw', rot=[jaw, 0, 0])
    c.key(t, 'tongue_2', rot=[-tongue * 0.4, 0, 0])
    c.key(t, 'tongue_3', rot=[-tongue, 0, 0])


def basilisk(A, out):
    idle = A['idle']
    R = {}

    def clip(n):
        return Clip(idle, n)

    c = clip(0.7)                         # front: the head snaps back, the hood of the neck flares, hiss; the coil tightens in
    c.key(0.07, 'upper_body', rot=[-10, 0, 0])
    bs_neck(c, 0.07, pitch=-26, head=-14)
    bs_mouth(c, 0.08, jaw=26, tongue=40)
    bs_tail(c, 0.07, tighten=10, wave=0)
    c.key(0.2, 'upper_body', rot=[3, 0, 0])
    bs_neck(c, 0.2, pitch=9, head=4)
    bs_mouth(c, 0.2, jaw=-6, tongue=-8)
    bs_tail(c, 0.2, tighten=-6)
    c.key(0.42, 'upper_body', rot=[-1, 0, 0])
    R['g_flinch_front'] = c.build()

    for side, s in (('left', 1), ('right', -1)):
        c = clip(0.7)
        c.key(0.08, 'upper_body', rot=[-4, -12 * s, 6 * s])
        bs_neck(c, 0.08, pitch=-10, yaw=34 * s, roll=6 * s, head=-4)
        bs_mouth(c, 0.1, jaw=16, tongue=26)
        bs_tail(c, 0.08, tighten=4, wave=-26 * s)
        c.key(0.24, 'upper_body', rot=[0, 3 * s, -2 * s])
        bs_neck(c, 0.24, pitch=2, yaw=-10 * s)
        bs_tail(c, 0.24, tighten=-3, wave=12 * s)
        c.key(0.45, 'upper_body', rot=[0, 0, 1 * s])
        R['g_flinch_' + side] = c.build()

    c = clip(0.75)                        # rear: the tail takes the blow and whips loose from its coil; the front lurches forward
    c.key(0.07, 'upper_body', rot=[9, 0, 0])
    bs_neck(c, 0.07, pitch=18, head=10)
    bs_mouth(c, 0.08, jaw=22, tongue=20)
    bs_tail(c, 0.05, tighten=-18, wave=30, lag=0.05)
    c.key(0.22, 'upper_body', rot=[-3, 0, 0])
    bs_neck(c, 0.22, pitch=-8, head=-4)
    bs_tail(c, 0.2, tighten=8, wave=-22, lag=0.05)
    bs_tail(c, 0.38, tighten=-2, wave=8, lag=0.05)
    R['g_flinch_rear'] = c.build()

    c = clip(1.0)                         # head toss: the whole neck whips in an S, jaw wide, tongue lashing
    c.key(0.16, 'upper_body', rot=[-12, 0, 0])
    bs_neck(c, 0.16, pitch=-30, head=-18)
    bs_mouth(c, 0.18, jaw=44, tongue=50)
    for t, sg in ((0.34, 1), (0.52, -1), (0.7, 1)):
        c.key(t, 'upper_body', rot=[-8, -8 * sg, 5 * sg])
        bs_neck(c, t, pitch=-18, yaw=48 * sg, roll=8 * sg, head=-8)
        bs_mouth(c, t, jaw=30 if sg > 0 else 14, tongue=34)
        bs_tail(c, t, tighten=3, wave=-16 * sg)
    bs_neck(c, 0.88, pitch=-3, head=0)
    bs_mouth(c, 0.9, jaw=0, tongue=0)
    R['g_head_toss'] = c.build()

    c = clip(1.5)                         # break reel: rears high, jaw gaping and tongue out, the tail thrashing out of its coil
    c.key(0.2, 'upper_body', rot=[-28, 0, 0], pos=[0, 3, 2])
    bs_neck(c, 0.2, pitch=-44, head=-22)
    bs_mouth(c, 0.22, jaw=52, tongue=60)
    bs_tail(c, 0.2, tighten=-14, wave=26)
    for t, sg in ((0.42, 1), (0.64, -1)):
        c.key(t, 'upper_body', rot=[-26, 6 * sg, 4 * sg], pos=[0, 2.5, 2])
        bs_neck(c, t, pitch=-40, yaw=22 * sg, head=-16)
        bs_tail(c, t, tighten=-18, wave=-32 * sg)
    c.key(0.92, 'upper_body', rot=[12, 0, 0], pos=[0, -1.2, -2])
    bs_neck(c, 0.92, pitch=26, head=12)
    bs_mouth(c, 0.94, jaw=4, tongue=-4)
    bs_tail(c, 0.92, tighten=12, wave=0)
    c.key(1.2, 'upper_body', rot=[6, 0, 0], pos=[0, -0.8, -1])
    bs_neck(c, 1.2, pitch=14, head=6)
    R['g_break_reel'] = c.build()

    c = clip(1.8)                         # stagger: the neck weaves, the head heavy and low, the coil slack and shifting
    for t, sg in ((0.35, 1), (0.9, -1), (1.4, 1)):
        c.key(t, 'upper_body', rot=[6, 8 * sg, 8 * sg], pos=[0, -1, 0])
        bs_neck(c, t, pitch=22, yaw=-40 * sg, roll=-8 * sg, head=14)
        bs_tail(c, t, tighten=-8, wave=20 * sg)
        bs_mouth(c, t, jaw=14, tongue=-10)
    R['g_stagger'] = c.build()

    c = clip(1.2)                         # knockdown: the front drops flat, the neck lies out along the ground, the coil unwinds. Held.
    c.key(0.35, 'upper_body', rot=[16, 6, 14], pos=[0, -2, 0])
    bs_neck(c, 0.35, pitch=30, yaw=18, head=18)
    bs_mouth(c, 0.4, jaw=10, tongue=-12)
    bs_tail(c, 0.35, tighten=-22, wave=10)
    c.key(0.85, 'upper_body', rot=[24, 10, 28], pos=[0, -3.5, 0])
    bs_neck(c, 0.85, pitch=34, yaw=26, roll=16, head=22)
    bs_mouth(c, 0.9, jaw=24, tongue=-20)
    bs_tail(c, 0.85, tighten=-44, wave=18)
    a = c.build()
    a['loop'] = 'hold_on_last_frame'
    R['g_knockdown'] = a
    R['g_get_up'] = _get_up(idle, a)
    return R


# ---------------------------------------------------------------------------------------------------------------------------------------------------
# Manticore (60 hp, a winged lion with a scorpion's tail; the Queen's summon). Faces -z. Four legs (x swings them: -x forward), torso on body, head and jaw
# (+x opens) on the torso; wings folded at the bind, flared with x (+), y outward (right +, left -), z; tail tail/tail2/tail3/sting rests curled up
# (tail 30, tail3 52.5), its Sting throws tail +78 and sting -90.
# ---------------------------------------------------------------------------------------------------------------------------------------------------
MT_FRONT = ('left_leg', 'right_leg')
MT_BACK = ('back_leg_left', 'back_leg_right')


def mt_legs(c, t, front=0.0, back=0.0, spread=0.0, side='both'):
    for names, deg in ((MT_FRONT, front), (MT_BACK, back)):
        for n in names:
            sd = 'left' if 'left' in n else 'right'
            if side not in ('both', sd):
                continue
            c.key(t, n, rot=[deg, 0, spread * (1 if sd == 'right' else -1)])


def mt_wings(c, t, flare=0.0, side='both', lift=0.0):
    """The wings are SPREAD at the bind (probed in Blockbench): on the right wing z + flaps it up, z - droops it down and in, y + sweeps it forward.
    flare: flap (positive up, negative droop); lift: sweep forward (positive)."""
    for sd, sg in (('right', 1), ('left', -1)):
        if side not in ('both', sd):
            continue
        c.key(t, '%s_wing' % sd, rot=[0, sg * lift, sg * flare * 0.55])
        c.key(t + 0.04, '%s_wing2' % sd, rot=[0, sg * lift * 0.5, sg * flare * 0.25])


def mt_tail(c, t, raise_=0.0, yaw=0.0, sting=0.0, lag=0.05):
    c.key(t, 'tail', rot=[raise_, yaw * 0.5, 0])
    c.key(t + lag, 'tail2', rot=[raise_ * 0.3, yaw * 0.8, 0])
    c.key(t + 2 * lag, 'tail3', rot=[-raise_ * 0.4, yaw, 0])
    c.key(t + 3 * lag, 'sting', rot=[sting, 0, 0])


def mt_head(c, t, pitch, yaw=0.0, roll=0.0, jaw=None):
    c.key(t, 'head', rot=[pitch, yaw, roll])
    if jaw is not None:
        c.key(t, 'jaw', rot=[jaw, 0, 0])


def manticore(A, out):
    idle = A['idle']
    R = {}

    def clip(n):
        return Clip(idle, n)

    c = clip(0.65)                        # front: rocks back, front legs lift and paw, wings flick open, the tail snaps up
    c.key(0.07, 'torso', rot=[-9, 0, 0], pos=[0, 0.5, 2.5])
    c.key(0.07, 'body', pos=[0, 0.3, 1.2])
    mt_head(c, 0.08, -16, jaw=34)
    mt_legs(c, 0.08, front=-22, back=6)
    mt_wings(c, 0.08, flare=34)
    mt_tail(c, 0.07, raise_=36, sting=-22)
    c.key(0.2, 'torso', rot=[3, 0, 0], pos=[0, -0.5, -1])
    mt_head(c, 0.2, 6, jaw=0)
    mt_legs(c, 0.2, front=6, back=-3)
    mt_wings(c, 0.22, flare=0)
    mt_tail(c, 0.2, raise_=-8, sting=6)
    c.key(0.4, 'torso', rot=[-1, 0, 0])
    R['g_flinch_front'] = c.build()

    for side, s in (('left', 1), ('right', -1)):
        near = 'left' if s == 1 else 'right'
        far = 'right' if s == 1 else 'left'
        c = clip(0.65)
        c.key(0.08, 'torso', rot=[-2, -9 * s, 8 * s], pos=[-2.5 * s, 0, 0])
        c.key(0.08, 'body', pos=[-2 * s, 0.2, 0], rot=[0, -3 * s, 0])
        mt_head(c, 0.08, -4, yaw=16 * s, roll=4 * s, jaw=22)
        mt_wings(c, 0.08, flare=-50, side=near)
        mt_wings(c, 0.08, flare=26, side=far)
        mt_legs(c, 0.08, front=-8, back=6, spread=8, side=far)
        mt_legs(c, 0.08, front=8, back=-6, spread=-4, side=near)
        mt_tail(c, 0.08, raise_=12, yaw=28 * s)
        c.key(0.22, 'torso', rot=[0, 2 * s, -3 * s])
        mt_head(c, 0.22, 2, yaw=-5 * s, jaw=0)
        mt_wings(c, 0.24, flare=0)
        mt_legs(c, 0.22, front=0, back=0)
        mt_tail(c, 0.22, raise_=-4, yaw=-12 * s)
        R['g_flinch_' + side] = c.build()

    c = clip(0.7)                         # rear: the stinger takes the hit and lashes up and over; lurches onto its front legs; the wings snap open
    c.key(0.07, 'torso', rot=[7, 0, 0], pos=[0, -0.8, -3.5])
    c.key(0.07, 'body', pos=[0, 0.3, -1.5])
    mt_head(c, 0.08, 10, jaw=20)
    mt_legs(c, 0.08, front=14, back=-24)
    mt_wings(c, 0.07, flare=26, lift=26)
    mt_tail(c, 0.06, raise_=50, yaw=-14, sting=-38)
    c.key(0.22, 'torso', rot=[-3, 0, 0], pos=[0, 0, 1])
    mt_head(c, 0.22, -6, jaw=0)
    mt_legs(c, 0.22, front=-3, back=6)
    mt_wings(c, 0.26, flare=0)
    mt_tail(c, 0.22, raise_=-10, yaw=14, sting=10)
    mt_tail(c, 0.4, raise_=2, yaw=-4)
    R['g_flinch_rear'] = c.build()

    c = clip(0.95)                        # head toss: throws its head and mane, snarling; shakes its whole body, wings fluttering
    c.key(0.16, 'torso', rot=[-9, 0, 0], pos=[0, 1, 1.5])
    mt_head(c, 0.16, -28, jaw=44)
    mt_legs(c, 0.16, front=-10, back=4)
    mt_wings(c, 0.16, flare=30)
    for t, sg in ((0.34, 1), (0.5, -1), (0.66, 1)):
        mt_head(c, t, -18, yaw=26 * sg, roll=8 * sg, jaw=34 if sg > 0 else 14)
        c.key(t, 'torso', rot=[-6, 5 * sg, 4 * sg])
        mt_wings(c, t, flare=26 - 14 * sg)
        mt_tail(c, t, raise_=22, yaw=-18 * sg, sting=-20)
    c.key(0.84, 'torso', rot=[-1, 0, 0])
    R['g_head_toss'] = c.build()

    c = clip(1.4)                         # break reel: rears up, wings flung wide, forelegs raking the air, the tail arching high and lashing; slam
    c.key(0.2, 'torso', rot=[-26, 0, 0], pos=[0, 6, 6])
    c.key(0.2, 'body', pos=[0, 4, 3])
    mt_head(c, 0.2, -34, jaw=54)
    mt_wings(c, 0.2, flare=60)
    mt_tail(c, 0.2, raise_=58, sting=-54)
    mt_legs(c, 0.2, front=-40, back=14)
    for t, a, b in ((0.38, -42, -6), (0.56, -8, -44)):
        c.key(t, 'left_leg', rot=[a, 0, 0])
        c.key(t, 'right_leg', rot=[b, 0, 0])
        c.key(t, 'torso', rot=[-24, 0, 4 * (1 if a < b else -1)], pos=[0, 5.5, 6])
        mt_wings(c, t, flare=64)
        mt_tail(c, t, raise_=60, yaw=26 * (1 if a < b else -1), sting=-60)
    c.key(0.82, 'torso', rot=[8, 0, 0], pos=[0, -2, -3])
    c.key(0.82, 'body', pos=[0, -1.8, -1.5])
    mt_head(c, 0.84, 14, jaw=4)
    mt_wings(c, 0.84, flare=0)
    mt_legs(c, 0.82, front=8, back=-6)
    mt_tail(c, 0.82, raise_=-12, sting=12)
    c.key(1.1, 'torso', rot=[4, 0, 0], pos=[0, -1.2, -1])
    mt_head(c, 1.1, 8)
    R['g_break_reel'] = c.build()

    c = clip(1.7)                         # stagger: the body sways, the legs lift and re-plant one by one, wings dragging half open, head swinging low
    for t, sg in ((0.35, 1), (0.9, -1), (1.4, 1)):
        c.key(t, 'torso', rot=[6, 5 * sg, 8 * sg], pos=[-2 * sg, -1.5, 0])
        c.key(t, 'body', pos=[-1.5 * sg, -1.8, 0], rot=[0, 0, 3 * sg])
        mt_head(c, t, 20, yaw=-14 * sg, roll=-6 * sg, jaw=10)
        mt_wings(c, t, flare=-26 + 16 * sg, lift=-4)
        mt_tail(c, t, raise_=-14, yaw=-18 * sg, sting=8)
    for i, t in enumerate((0.25, 0.55, 0.85, 1.15, 1.45)):
        n = ('left_leg', 'back_leg_right', 'right_leg', 'back_leg_left', 'left_leg')[i]
        c.key(t, n, rot=[-18, 0, 0])
        c.key(t + 0.14, n, rot=[2, 0, 0])
    R['g_stagger'] = c.build()

    c = clip(1.2)                         # knockdown: collapses onto its flank, wings sprawled out on the ground, the tail slack. Held.
    c.key(0.3, 'torso', rot=[6, 0, 12], pos=[0, -2, 0])
    c.key(0.3, 'body', pos=[0, -3, 0], rot=[0, 0, 8])
    mt_head(c, 0.3, 16, yaw=-8, jaw=12)
    mt_legs(c, 0.3, front=8, back=-8, spread=10)
    mt_wings(c, 0.3, flare=-40)
    mt_tail(c, 0.3, raise_=-14, yaw=16, sting=10)
    c.key(0.8, 'torso', rot=[10, 0, 30], pos=[0, -4, 0])
    c.key(0.8, 'body', pos=[0, -6, 0], rot=[0, 0, 26])
    mt_head(c, 0.8, 24, yaw=-12, roll=-14, jaw=20)
    mt_legs(c, 0.8, front=14, back=-14, spread=20)
    mt_wings(c, 0.8, flare=-62)
    mt_tail(c, 0.8, raise_=-20, yaw=26, sting=18)
    a = c.build()
    a['loop'] = 'hold_on_last_frame'
    R['g_knockdown'] = a
    R['g_get_up'] = _get_up(idle, a)
    return R


# ---------------------------------------------------------------------------------------------------------------------------------------------------
# Mantis (50 hp, a stalker). Faces -z. Three-part trunk (waist x 30, body x 20, abdomen x 40: recoil is -x), neck and head, jaws (rightJaw y +, leftJaw y -
# opens), antennae with a bend (x + lashes them forward), raptorial arms folded at the bind (arm [12, +-23, -+14], elbow -115, claw 88; the Strike cocks them
# up and back to arm -55 / elbow -150), legs of thigh, knee and foot, folded wings (upper y -20, lower y -59 on the right).
# ---------------------------------------------------------------------------------------------------------------------------------------------------
def ma_arms(c, t, up=0.0, spread=0.0, bend=0.0, claw=0.0, side='both'):
    """up: the arms thrown up and back (negative x); spread: swung apart (+) or across (-); bend: elbow opened (+) or folded tighter (-); claw: claws flung open (+)."""
    for sd, sg in (('right', 1), ('left', -1)):
        if side not in ('both', sd):
            continue
        c.key(t, '%sArm' % sd, rot=[-up, sg * spread, -sg * spread * 0.5])
        c.key(t + 0.03, '%sElbow' % sd, rot=[-up * 0.5 + bend, 0, 0])
        c.key(t + 0.06, '%sClaw' % sd, rot=[claw, 0, 0])


def ma_head(c, t, pitch, yaw=0.0, roll=0.0, jaws=0.0):
    c.key(t, 'neck', rot=[pitch * 0.5, yaw * 0.5, roll * 0.4])
    c.key(t + 0.04, 'head', rot=[pitch * 0.5, yaw * 0.5, roll * 0.6])
    c.key(t + 0.05, 'rightJaw', rot=[0, jaws, 0])
    c.key(t + 0.05, 'leftJaw', rot=[0, -jaws, 0])


def ma_antennae(c, t, lash=0.0, splay=0.0):
    for sd, sg in (('right', 1), ('left', -1)):
        c.key(t, '%sAntenna' % sd, rot=[lash, sg * splay, 0])
        c.key(t + 0.04, '%sAntennaBend' % sd, rot=[lash * 1.3, 0, 0])


def ma_wings(c, t, open_=0.0, side='both'):
    for sd, sg in (('right', 1), ('left', -1)):
        if side not in ('both', sd):
            continue
        c.key(t, '%sUpperWing' % sd, rot=[0, -sg * open_ * 0.5, 0])
        c.key(t, '%sLowerWing' % sd, rot=[0, -sg * open_, 0])


def ma_legs(c, t, brace=0.0, which=('frontRight', 'frontLeft', 'backRight', 'backLeft')):
    """brace: thighs swung back (+) or forward (-) a little, the knees taking it up."""
    for n in which:
        c.key(t, n + 'Leg', rot=[brace, 0, 0])
        c.key(t, n + 'Knee', rot=[-brace * 0.6, 0, 0])


def mantis(A, out):
    idle = A['idle']
    R = {}

    def clip(n):
        return Clip(idle, n)

    c = clip(0.65)                        # front: throws its body back, arms fly up and open to ward it off, antennae whip, jaws spread
    c.key(0.07, 'waist', rot=[-8, 0, 0], pos=[0, 0.3, 1.5])
    c.key(0.07, 'body', rot=[-7, 0, 0])
    c.key(0.07, 'abdomen', rot=[8, 0, 0])
    ma_head(c, 0.07, -16, jaws=24)
    ma_arms(c, 0.07, up=48, spread=14, bend=-16, claw=44)
    ma_antennae(c, 0.07, lash=18, splay=8)
    ma_legs(c, 0.08, brace=-8)
    ma_wings(c, 0.08, open_=16)
    c.key(0.2, 'waist', rot=[3, 0, 0], pos=[0, -0.4, -0.6])
    c.key(0.2, 'body', rot=[3, 0, 0])
    ma_head(c, 0.2, 6, jaws=0)
    ma_arms(c, 0.2, up=-6, spread=-4, claw=-6)
    ma_antennae(c, 0.2, lash=-8)
    ma_legs(c, 0.2, brace=3)
    ma_wings(c, 0.22, open_=0)
    c.key(0.4, 'waist', rot=[-1, 0, 0])
    R['g_flinch_front'] = c.build()

    for side, s in (('left', 1), ('right', -1)):
        near = 'left' if s == 1 else 'right'
        far = 'right' if s == 1 else 'left'
        c = clip(0.65)
        c.key(0.08, 'waist', rot=[-2, -10 * s, 7 * s], pos=[-1.5 * s, 0, 0])
        c.key(0.08, 'body', rot=[0, -4 * s, 3 * s])
        c.key(0.08, 'abdomen', rot=[0, 14 * s, 0])
        ma_head(c, 0.08, -4, yaw=16 * s, jaws=14)
        ma_arms(c, 0.08, up=10, spread=-26, bend=-10, claw=10, side=near)
        ma_arms(c, 0.08, up=30, spread=26, bend=12, claw=40, side=far)
        ma_antennae(c, 0.08, lash=14, splay=10 * s)
        ma_legs(c, 0.08, brace=6)
        ma_wings(c, 0.1, open_=24, side=near)
        c.key(0.24, 'waist', rot=[0, 2 * s, -2 * s])
        ma_head(c, 0.24, 2, yaw=-5 * s, jaws=0)
        ma_arms(c, 0.24, up=0, spread=2)
        ma_wings(c, 0.26, open_=0)
        R['g_flinch_' + side] = c.build()

    c = clip(0.7)                         # rear: the abdomen takes it and whips up; it lurches forward, arms snapping out ahead, wings buzzing open
    c.key(0.07, 'waist', rot=[8, 0, 0], pos=[0, -0.5, -2.5])
    c.key(0.07, 'body', rot=[7, 0, 0])
    c.key(0.07, 'abdomen', rot=[-24, 0, 0])
    ma_head(c, 0.07, 12, jaws=18)
    ma_arms(c, 0.07, up=22, spread=6, bend=24, claw=30)
    ma_antennae(c, 0.07, lash=22, splay=6)
    ma_legs(c, 0.08, brace=10)
    ma_wings(c, 0.07, open_=34)
    c.key(0.2, 'waist', rot=[-2, 0, 0], pos=[0, 0, 0.8])
    c.key(0.2, 'body', rot=[-2, 0, 0])
    c.key(0.2, 'abdomen', rot=[8, 0, 0])
    ma_head(c, 0.2, -5, jaws=0)
    ma_arms(c, 0.2, up=-4)
    ma_legs(c, 0.2, brace=-2)
    ma_wings(c, 0.24, open_=0)
    R['g_flinch_rear'] = c.build()

    c = clip(0.95)                        # head toss: the head snaps and lunges at nothing, jaws clacking, arms raised and clapping together
    c.key(0.16, 'waist', rot=[-9, 0, 0], pos=[0, 0.6, 1])
    ma_head(c, 0.16, -26, jaws=30)
    ma_arms(c, 0.16, up=38, spread=18, bend=14, claw=36)
    ma_antennae(c, 0.16, lash=14, splay=10)
    for t, sg, jw, ar in ((0.34, 1, 4, -4), (0.5, -1, 32, 20), (0.66, 1, 4, -4)):
        ma_head(c, t, -14, yaw=24 * sg, roll=7 * sg, jaws=jw)
        ma_arms(c, t, up=34 + ar, spread=ar * 2, bend=0, claw=-4 if jw < 10 else 40)
        c.key(t, 'waist', rot=[-6, 4 * sg, 3 * sg])
        ma_antennae(c, t, lash=10, splay=-8 * sg)
    c.key(0.84, 'waist', rot=[-1, 0, 0])
    R['g_head_toss'] = c.build()

    c = clip(1.4)                         # break reel: rears on its hind legs, forelegs and arms clawing at the air, wings thrown open, then slams down
    c.key(0.2, 'waist', rot=[-22, 0, 0], pos=[0, 3.5, 3])
    c.key(0.2, 'body', rot=[-10, 0, 0])
    c.key(0.2, 'abdomen', rot=[14, 0, 0])
    ma_head(c, 0.2, -32, jaws=36)
    ma_arms(c, 0.2, up=62, spread=36, bend=26, claw=50)
    ma_antennae(c, 0.2, lash=24, splay=14)
    ma_legs(c, 0.2, brace=-14, which=('frontRight', 'frontLeft'))
    ma_legs(c, 0.2, brace=10, which=('backRight', 'backLeft'))
    ma_wings(c, 0.2, open_=40)
    for t, sg in ((0.4, 1), (0.6, -1)):
        ma_arms(c, t, up=54 + 10 * sg, spread=30, bend=18, claw=44)
        ma_head(c, t, -28, yaw=10 * sg, jaws=34)
        c.key(t, 'waist', rot=[-20, 0, 3 * sg], pos=[0, 3.2, 3])
        ma_wings(c, t, open_=36 + 6 * sg)
    c.key(0.84, 'waist', rot=[8, 0, 0], pos=[0, -1.8, -2.5])
    c.key(0.84, 'body', rot=[5, 0, 0])
    ma_head(c, 0.84, 14, jaws=2)
    ma_arms(c, 0.84, up=-10, spread=-10, claw=-10)
    ma_legs(c, 0.84, brace=6)
    ma_wings(c, 0.86, open_=0)
    c.key(1.1, 'waist', rot=[5, 0, 0], pos=[0, -1, -1])
    ma_head(c, 1.1, 8)
    R['g_break_reel'] = c.build()

    c = clip(1.8)                         # stagger: weaving, legs buckling and re-planting, arms hanging slack, the antennae drooping, head low
    for t, sg in ((0.35, 1), (0.9, -1), (1.4, 1)):
        c.key(t, 'waist', rot=[8, 5 * sg, 8 * sg], pos=[-1.5 * sg, -1.5, 0])
        c.key(t, 'body', rot=[3, 0, 3 * sg])
        ma_head(c, t, 20, yaw=-14 * sg, roll=-6 * sg, jaws=6)
        ma_arms(c, t, up=-12, spread=8 * sg, bend=26, claw=-14)
        ma_antennae(c, t, lash=-20, splay=-6)
    for i, t in enumerate((0.25, 0.5, 0.75, 1.0, 1.25, 1.5)):
        n = ('frontRight', 'backLeft', 'frontLeft', 'backRight', 'frontRight', 'backLeft')[i]
        ma_legs(c, t, brace=-16, which=(n,))
        ma_legs(c, t + 0.14, brace=2, which=(n,))
    R['g_stagger'] = c.build()

    c = clip(1.2)                         # knockdown: legs fold under, it tips onto its side, arms flung out, antennae limp, wings splayed. Held.
    c.key(0.3, 'waist', rot=[6, 0, 14], pos=[0, -3, 0])
    c.key(0.3, 'body', rot=[4, 0, 6])
    ma_head(c, 0.3, 16, yaw=-8, jaws=8)
    ma_arms(c, 0.3, up=14, spread=20, bend=30, claw=20)
    ma_antennae(c, 0.3, lash=-26)
    ma_legs(c, 0.3, brace=-10)
    c.key(0.8, 'waist', rot=[10, 0, 34], pos=[0, -6, 0])
    c.key(0.8, 'body', rot=[6, 0, 14])
    c.key(0.8, 'abdomen', rot=[-4, 0, 10])
    ma_head(c, 0.8, 24, yaw=-12, roll=-14, jaws=16)
    ma_arms(c, 0.8, up=24, spread=40, bend=40, claw=30)
    ma_antennae(c, 0.8, lash=-40, splay=14)
    ma_legs(c, 0.8, brace=-24)
    ma_wings(c, 0.8, open_=44)
    a = c.build()
    a['loop'] = 'hold_on_last_frame'
    R['g_knockdown'] = a
    R['g_get_up'] = _get_up(idle, a)
    return R


# ---------------------------------------------------------------------------------------------------------------------------------------------------
# Springbug (100 hp, ceiling ambusher) and Spit Bug (a lobbing artillery bug): one leg and arm rig, two bodies. Faces -z. Four legs of thigh / knee / leg /
# foot (probed in Blockbench: on the RIGHT side thigh z + splays the leg wider, knee z + folds it sharply; mirrored on the left), two arms (arm x - raises
# them, elbow, claw), grips (rightGrip y + opens, leftGrip y -), antennae (springbug), eyes and a jaw (spit bug: jaw +x opens). Springbug's legs and arms
# hang off `body`; the Spit Bug's off `root`, so only its arms, grips and jaw follow its trunk.
# ---------------------------------------------------------------------------------------------------------------------------------------------------
BUG_LEGS = ('frontRight', 'backRight', 'frontLeft', 'backLeft')


def bg_legs(c, t, crouch=0.0, splay=0.0, which=BUG_LEGS, swing=0.0):
    """crouch: knees folded (the body sinks); splay: thighs spread wide; swing: thighs swung forward (-) or back (+)."""
    for n in which:
        sg = 1 if 'Right' in n else -1
        c.key(t, n + 'Thigh', rot=[swing, 0, sg * splay])
        c.key(t, n + 'Knee', rot=[0, 0, sg * crouch])
        c.key(t, n + 'Leg', rot=[0, 0, sg * crouch * 0.5])
        c.key(t, n + 'Foot', rot=[0, 0, -sg * crouch * 0.4])


def bg_arms(c, t, up=0.0, bend=0.0, claw=0.0, spread=0.0, side='both'):
    for sd, sg in (('right', 1), ('left', -1)):
        if side not in ('both', sd):
            continue
        c.key(t, '%sArm' % sd, rot=[-up, sg * spread, 0])
        c.key(t + 0.03, '%sElbow' % sd, rot=[-up * 0.5 + bend, 0, 0])
        c.key(t + 0.06, '%sClaw' % sd, rot=[claw, 0, 0])


def bg_grips(c, t, open_=0.0):
    c.key(t, 'rightGrip', rot=[0, open_, 0])
    c.key(t, 'leftGrip', rot=[0, -open_, 0])


def bg_antennae(c, t, sweep=0.0):
    c.key(t, 'rightAntenna', rot=[0, -sweep, 0])
    c.key(t, 'leftAntenna', rot=[0, sweep, 0])


def springbug(A, out):
    idle = A['idle']
    R = {}

    def clip(n):
        return Clip(idle, n)

    c = clip(0.6)                         # front: it coils tight, as if to spring, the grips snap, the arms guard, the antennae lie back
    c.key(0.07, 'torso', rot=[-9, 0, 0], pos=[0, -1, 2])
    c.key(0.07, 'body', pos=[0, -1.5, 1])
    bg_legs(c, 0.08, crouch=18, splay=8)
    bg_arms(c, 0.07, up=32, bend=-12, claw=-30)
    bg_grips(c, 0.08, 26)
    bg_antennae(c, 0.07, 18)
    c.key(0.22, 'torso', rot=[3, 0, 0], pos=[0, 0.5, -1])
    c.key(0.22, 'body', pos=[0, 0.5, -0.5])
    bg_legs(c, 0.22, crouch=-4, splay=-2)
    bg_arms(c, 0.22, up=-4)
    bg_grips(c, 0.22, -6)
    bg_antennae(c, 0.22, -6)
    c.key(0.4, 'torso', rot=[-1, 0, 0])
    R['g_flinch_front'] = c.build()

    for side, s in (('left', 1), ('right', -1)):
        near = 'Left' if s == 1 else 'Right'
        far = 'Right' if s == 1 else 'Left'
        c = clip(0.6)
        c.key(0.08, 'torso', rot=[-2, -10 * s, 8 * s], pos=[-2 * s, -0.8, 0])
        c.key(0.08, 'body', pos=[-1.5 * s, -1, 0], rot=[0, -3 * s, 0])
        bg_legs(c, 0.08, crouch=24, splay=-6, which=('front' + near, 'back' + near))
        bg_legs(c, 0.08, crouch=6, splay=12, which=('front' + far, 'back' + far))
        bg_arms(c, 0.08, up=26, bend=-8, claw=-26, spread=-18, side=near.lower())
        bg_arms(c, 0.08, up=10, spread=16, side=far.lower())
        bg_grips(c, 0.1, 18)
        bg_antennae(c, 0.08, 12)
        c.key(0.24, 'torso', rot=[0, 2 * s, -2 * s])
        bg_legs(c, 0.24, crouch=0)
        bg_arms(c, 0.24, up=0)
        bg_grips(c, 0.26, 0)
        R['g_flinch_' + side] = c.build()

    c = clip(0.65)                        # rear: kicked forward in a startled hop, legs tucked, arms flung out
    c.key(0.08, 'torso', rot=[7, 0, 0], pos=[0, 3, -3.5])
    c.key(0.08, 'body', pos=[0, 3.5, -2])
    bg_legs(c, 0.1, crouch=30, splay=-4)
    bg_arms(c, 0.08, up=24, bend=16, claw=30, spread=14)
    bg_grips(c, 0.1, 20)
    bg_antennae(c, 0.08, -10)
    c.key(0.24, 'torso', rot=[-3, 0, 0], pos=[0, -1, 0.5])
    c.key(0.24, 'body', pos=[0, -1.2, 0.5])
    bg_legs(c, 0.24, crouch=14, splay=6)
    bg_arms(c, 0.24, up=-4, spread=-4)
    bg_grips(c, 0.26, 0)
    c.key(0.42, 'torso', rot=[1, 0, 0])
    R['g_flinch_rear'] = c.build()

    c = clip(0.9)                         # head toss: shakes its whole front, the grips clacking, antennae lashing, arms hammering
    c.key(0.16, 'torso', rot=[-12, 0, 0], pos=[0, 0.8, 1.2])
    bg_grips(c, 0.16, 34)
    bg_arms(c, 0.16, up=34, bend=0, claw=-20)
    bg_antennae(c, 0.16, 22)
    bg_legs(c, 0.16, crouch=8, splay=6)
    for t, sg, g, a in ((0.32, 1, 4, 30), (0.48, -1, 34, 10), (0.64, 1, 4, 30)):
        c.key(t, 'torso', rot=[-9, 8 * sg, 6 * sg])
        bg_grips(c, t, g)
        bg_arms(c, t, up=a, claw=-26 if g < 10 else 30)
        bg_antennae(c, t, 14 + 8 * sg)
    c.key(0.8, 'torso', rot=[-1, 0, 0])
    R['g_head_toss'] = c.build()

    c = clip(1.4)                         # break reel: rears onto its hind legs, forelegs and arms raking the air, grips wide; then crashes down
    c.key(0.2, 'torso', rot=[-32, 0, 0], pos=[0, 5, 4])
    c.key(0.2, 'body', pos=[0, 3, 2])
    bg_legs(c, 0.2, crouch=-6, splay=10, which=('backRight', 'backLeft'))
    bg_legs(c, 0.2, crouch=-10, splay=16, swing=-26, which=('frontRight', 'frontLeft'))
    bg_arms(c, 0.2, up=56, bend=14, claw=-34, spread=14)
    bg_grips(c, 0.2, 44)
    bg_antennae(c, 0.2, 26)
    for t, sg in ((0.4, 1), (0.6, -1)):
        c.key(t, 'torso', rot=[-30, 4 * sg, 4 * sg], pos=[0, 4.6, 4])
        bg_legs(c, t, crouch=-8, splay=16 + 6 * sg, swing=-24 - 8 * sg, which=('frontRight',))
        bg_legs(c, t, crouch=-8, splay=16 - 6 * sg, swing=-24 + 8 * sg, which=('frontLeft',))
        bg_arms(c, t, up=48 + 8 * sg, claw=-30, spread=18)
    c.key(0.84, 'torso', rot=[8, 0, 0], pos=[0, -2, -2.5])
    c.key(0.84, 'body', pos=[0, -2.2, -1])
    bg_legs(c, 0.84, crouch=20, splay=4)
    bg_arms(c, 0.84, up=-8)
    bg_grips(c, 0.86, 4)
    bg_antennae(c, 0.86, -6)
    c.key(1.1, 'torso', rot=[4, 0, 0], pos=[0, -1, -1])
    bg_legs(c, 1.1, crouch=8)
    R['g_break_reel'] = c.build()

    c = clip(1.7)                         # stagger: wobbling, the legs buckle and re-plant, the arms droop, the antennae sag
    for t, sg in ((0.35, 1), (0.9, -1), (1.4, 1)):
        c.key(t, 'torso', rot=[7, 5 * sg, 9 * sg], pos=[-1.5 * sg, -1.5, 0])
        c.key(t, 'body', pos=[-1.5 * sg, -2, 0], rot=[0, 0, 3 * sg])
        bg_arms(c, t, up=-10, bend=18, claw=14, spread=6 * sg)
        bg_antennae(c, t, -22)
        bg_grips(c, t, 10)
    for i, t in enumerate((0.25, 0.5, 0.75, 1.0, 1.25, 1.5)):
        n = (BUG_LEGS[i % 4],)
        bg_legs(c, t, crouch=26, which=n)
        bg_legs(c, t + 0.15, crouch=0, which=n)
    R['g_stagger'] = c.build()

    c = clip(1.3)                         # knockdown: it rolls onto its back, the legs curl up toward its body and tremble, the arms fold. Held.
    c.key(0.3, 'torso', rot=[-12, 0, 30], pos=[0, -2.5, 0])
    c.key(0.3, 'body', pos=[0, -3.5, 0], rot=[0, 0, 24])
    bg_legs(c, 0.3, crouch=24, splay=-8)
    bg_arms(c, 0.3, up=16, bend=26, claw=-10, spread=-6)
    bg_antennae(c, 0.3, -18)
    c.key(0.85, 'torso', rot=[-18, 0, 64], pos=[0, -5, 0])
    c.key(0.85, 'body', pos=[0, -7, 0], rot=[0, 0, 58])
    bg_legs(c, 0.85, crouch=40, splay=-18)
    bg_arms(c, 0.85, up=30, bend=34, claw=-20, spread=-14)
    bg_grips(c, 0.85, 14)
    bg_antennae(c, 0.85, -30)
    a = c.build()
    a['loop'] = 'hold_on_last_frame'
    R['g_knockdown'] = a
    R['g_get_up'] = _get_up(idle, a)
    return R


def sp_squash(c, t, y=1.0, xz=1.0):
    c.key(t, 'body', scale=[xz, y, xz])


def spit_bug(A, out):
    idle = A['idle']
    R = {}

    def clip(n):
        return Clip(idle, n)

    # the body is a bloated sac: it takes a blow like a bladder, squashing flat and wobbling back; the jaw gapes and the spit dribbles out.
    c = clip(0.7)
    c.key(0.07, 'body', rot=[-12, 0, 0], pos=[0, -0.8, 2.5], scale=[1.1, 0.88, 1.08])
    c.key(0.08, 'jaw', rot=[26, 0, 0])
    bg_grips(c, 0.08, 24)
    bg_arms(c, 0.07, up=28, bend=-8, claw=-26)
    c.key(0.08, 'rightEye', rot=[-14, 0, 0])
    c.key(0.08, 'leftEye', rot=[-14, 0, 0])
    bg_legs(c, 0.08, crouch=14, splay=8)
    c.key(0.2, 'body', rot=[4, 0, 0], pos=[0, 0.5, -1], scale=[0.96, 1.06, 0.97])
    c.key(0.2, 'jaw', rot=[-4, 0, 0])
    bg_grips(c, 0.2, -4)
    bg_legs(c, 0.2, crouch=-3)
    c.key(0.34, 'body', rot=[-2, 0, 0], scale=[1.02, 0.98, 1.02])
    c.key(0.48, 'body', rot=[1, 0, 0], scale=[1, 1, 1])
    R['g_flinch_front'] = c.build()

    for side, s in (('left', 1), ('right', -1)):
        near = 'Left' if s == 1 else 'Right'
        far = 'Right' if s == 1 else 'Left'
        c = clip(0.7)
        c.key(0.08, 'body', rot=[-2, -12 * s, 10 * s], pos=[-3 * s, -0.5, 0], scale=[0.9, 1.06, 1.06])
        c.key(0.1, 'jaw', rot=[14, 0, 0])
        bg_grips(c, 0.1, 16)
        bg_arms(c, 0.08, up=22, claw=-24, spread=-16, side=near.lower())
        bg_legs(c, 0.08, crouch=22, splay=-6, which=('front' + near, 'back' + near))
        bg_legs(c, 0.08, crouch=4, splay=12, which=('front' + far, 'back' + far))
        c.key(0.24, 'body', rot=[0, 4 * s, -4 * s], pos=[1 * s, 0, 0], scale=[1.04, 0.98, 0.98])
        bg_legs(c, 0.24, crouch=0)
        c.key(0.42, 'body', rot=[0, 0, 1 * s], scale=[1, 1, 1])
        R['g_flinch_' + side] = c.build()

    c = clip(0.7)
    c.key(0.07, 'body', rot=[9, 0, 0], pos=[0, 0.5, -3.5], scale=[1.04, 0.92, 1.1])
    c.key(0.1, 'jaw', rot=[20, 0, 0])
    bg_grips(c, 0.1, 20)
    bg_arms(c, 0.08, up=18, bend=14, claw=28, spread=12)
    bg_legs(c, 0.08, crouch=22, swing=-6)
    c.key(0.22, 'body', rot=[-3, 0, 0], pos=[0, 0, 1], scale=[0.98, 1.05, 0.96])
    bg_legs(c, 0.22, crouch=4)
    c.key(0.4, 'body', rot=[1, 0, 0], scale=[1, 1, 1])
    R['g_flinch_rear'] = c.build()

    c = clip(0.95)
    c.key(0.16, 'body', rot=[-14, 0, 0], pos=[0, 0.8, 1.5], scale=[0.96, 1.08, 0.98])
    c.key(0.18, 'jaw', rot=[38, 0, 0])
    bg_grips(c, 0.16, 30)
    bg_arms(c, 0.16, up=30, claw=-20)
    for t, sg in ((0.34, 1), (0.52, -1), (0.7, 1)):
        c.key(t, 'body', rot=[-9, 12 * sg, 8 * sg], scale=[1.04, 0.97, 1.0])
        c.key(t + 0.02, 'jaw', rot=[30 if sg > 0 else 10, 0, 0])
        bg_grips(c, t, 24 - 8 * sg)
    c.key(0.84, 'body', rot=[-1, 0, 0], scale=[1, 1, 1])
    R['g_head_toss'] = c.build()

    c = clip(1.4)                         # break reel: it balloons up and rears, arms flung wide, the spit spilling, then the whole sac slumps and splats
    c.key(0.22, 'body', rot=[-30, 0, 0], pos=[0, 4, 4], scale=[1.06, 1.12, 1.06])
    c.key(0.24, 'jaw', rot=[46, 0, 0])
    bg_grips(c, 0.22, 40)
    bg_arms(c, 0.22, up=56, bend=12, claw=-30, spread=16)
    c.key(0.24, 'rightEye', rot=[-20, 0, 0])
    c.key(0.24, 'leftEye', rot=[-20, 0, 0])
    bg_legs(c, 0.22, crouch=-8, splay=12)
    for t, sg in ((0.42, 1), (0.62, -1)):
        c.key(t, 'body', rot=[-28, 5 * sg, 4 * sg], pos=[0, 3.6, 4], scale=[1.04 + 0.02 * sg, 1.1, 1.04])
        bg_arms(c, t, up=48 + 8 * sg, spread=20)
    c.key(0.88, 'body', rot=[9, 0, 0], pos=[0, -3, -2], scale=[1.16, 0.78, 1.14])
    c.key(0.9, 'jaw', rot=[6, 0, 0])
    bg_grips(c, 0.9, 4)
    bg_arms(c, 0.88, up=-8)
    bg_legs(c, 0.88, crouch=26, splay=10)
    c.key(1.15, 'body', rot=[4, 0, 0], pos=[0, -1.5, -1], scale=[1.06, 0.94, 1.06])
    bg_legs(c, 1.15, crouch=10, splay=4)
    c.key(1.38, 'body', scale=[1, 1, 1])
    R['g_break_reel'] = c.build()

    c = clip(1.8)                         # stagger: it wobbles like a full bladder, the squash travelling through it, the legs shuffling
    for t, sg in ((0.35, 1), (0.9, -1), (1.4, 1)):
        c.key(t, 'body', rot=[8, 6 * sg, 12 * sg], pos=[-2 * sg, -1.5, 0], scale=[1.05 - 0.04 * sg, 0.95 + 0.04 * sg, 1.05])
        bg_arms(c, t, up=-10, bend=18, claw=14)
        c.key(t, 'jaw', rot=[10, 0, 0])
        bg_grips(c, t, 8)
    for i, t in enumerate((0.25, 0.5, 0.75, 1.0, 1.25, 1.5)):
        n = (BUG_LEGS[i % 4],)
        bg_legs(c, t, crouch=24, which=n)
        bg_legs(c, t + 0.15, crouch=0, which=n)
    R['g_stagger'] = c.build()

    c = clip(1.3)                         # knockdown: belly flop. The sac splays flat over its legs, the arms out, the jaw lolling. Held.
    c.key(0.3, 'body', rot=[8, 0, 12], pos=[0, -3, 0], scale=[1.1, 0.88, 1.1])
    bg_legs(c, 0.3, crouch=30, splay=14)
    bg_arms(c, 0.3, up=10, bend=26, claw=10, spread=14)
    c.key(0.32, 'jaw', rot=[16, 0, 0])
    c.key(0.85, 'body', rot=[12, 0, 24], pos=[0, -5, 0], scale=[1.18, 0.76, 1.18])
    bg_legs(c, 0.85, crouch=44, splay=22)
    bg_arms(c, 0.85, up=20, bend=36, claw=16, spread=22)
    c.key(0.87, 'jaw', rot=[24, 0, 0])
    bg_grips(c, 0.85, 12)
    a = c.build()
    a['loop'] = 'hold_on_last_frame'
    R['g_knockdown'] = a
    R['g_get_up'] = _get_up(idle, a)
    return R


def _get_up(idle, down, length=1.2, rock=0.45):
    """The way back from a held fall: every bone the fall moved starts on the fall's last pose, rocks (a lurch back toward the fall at `rock` of the
    length, 40 percent of the way to rest) and rises onto its legs; Clip.build ends it on the idle."""
    c = Clip(idle, length)
    for b, chans in down['bones'].items():
        for chn, keys in chans.items():
            last = sorted(keys, key=float)[-1]
            v = list(keys[last]['post']['vector'])
            r = c.rest(b, chn)
            c.ch.setdefault(b, {}).setdefault(chn, {})[0] = v
            c.ch[b][chn][length * rock] = [r[i] + (v[i] - r[i]) * 0.55 for i in range(3)]
            c.ch[b][chn][length * 0.78] = [r[i] + (v[i] - r[i]) * 0.12 for i in range(3)]
    return c.build()


CRAFTED = {
    'hercules_beetle': hercules_beetle,
    'emperor_scorpion': emperor_scorpion,
    'nightmare': nightmare,
    'basilisk': basilisk,
    'manticore': manticore,
    'mantis': mantis,
    'springbug': springbug,
    'spit_bug': spit_bug,
}


def crafted(name, A, out):
    """Replace the generic clips in `out` (the Hunt's set for `name`) with the hand-made ones, if the beast has any."""
    fn = CRAFTED.get(name)
    if fn:
        out.update(fn(A, out))
    return out
