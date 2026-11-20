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
}


def crafted(name, A, out):
    """Replace the generic clips in `out` (the Hunt's set for `name`) with the hand-made ones, if the beast has any."""
    fn = CRAFTED.get(name)
    if fn:
        out.update(fn(A, out))
    return out
