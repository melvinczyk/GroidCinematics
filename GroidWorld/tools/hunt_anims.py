#!/usr/bin/env python3
"""The Hunt's reaction set (docs/beasts/HUNT.md section 2): how a beast takes a blow, reels, falls, limps, flees, rests and dies.

Templates over a beast's bone roles (tools/gen_beast_anims.py ROLES; a role `root` is the model's top bone, so a whole beast can lie on its side even where
its legs hang off the root and not the body). Written into the beast's own animation file by gen_beast_anims.py for every role marked `hunt=True`.

Unlike the attack templates these are authored in **real seconds** (no FLOW). One-shots play on the beast's procedure controller at its TEMPO (role
`tempo`, 1.7 for M3H and Unnamed), so their files are stretched by it and play in game at the authored length; loops play on the movement controller
at 1 (or a limp at its walking pace), unstretched.

One-shots: g_flinch_front, g_flinch_left, g_flinch_right, g_flinch_rear, g_head_toss, g_break_reel, g_stagger, g_knockdown (ends lying, held),
g_get_up (from lying), g_enrage_roar, g_flee_start, g_rest_down (ends resting, held), g_wake (from resting), g_last_stand, g_death (ends dead, held).
Loops: g_down_struggle (lying), g_limp_fore_l/r, g_limp_hind_l/r, g_limp_run, g_bleed_idle, g_sleep (resting).

Rotations as in gen_beast_anims: -x swings a hanging limb forward, +x tips a forward part down and a backward part up, z rolls, y yaws.
Left bones sit at +x in these models.
"""
import math

from gen_kotm_anims import A, R  # noqa: F401
from gen_beast_anims import env, UP, DN, side_bones, g_gait


def legs(r):
    """(bone, lower, side, front) for each of the four (or two) legs."""
    out = []
    if r['kind'] == 'quad':
        out += [(r.get('armL'), r.get('foreL'), -1, True), (r.get('armR'), r.get('foreR'), 1, True)]
    out += [(r.get('legL'), r.get('kneeL'), -1, False), (r.get('legR'), r.get('kneeR'), 1, False)]
    return [x for x in out if x[0]]


def paws(r):
    """(paw bone, side, front): the foot below each lower leg, where the model has one (roles pawFL, pawFR, pawHL, pawHR)."""
    out = [(r.get('pawFL'), -1, True), (r.get('pawFR'), 1, True), (r.get('pawHL'), -1, False), (r.get('pawHR'), 1, False)]
    return [x for x in out if x[0]]


def torso(r):
    """The bone that carries body, neck and head but not the legs (a crouch sinks it between them), else the body. None where the legs hang off
    the body itself (the M3H rigs): lowering it would sink the feet into the ground, so a crouch there bends the knees only."""
    if r.get('torso'):
        return r['torso']
    return None if r.get('legs_under') else r.get('body')


def trunk(r):
    """The bone that carries the whole beast: the root where the legs hang off it, else the body."""
    return r.get('root') or r.get('body')


def flat_paws(a, r, k=0.85):
    """Standing clips: each paw turned back against its lower leg's bend, so the sole stays on the ground instead of the toes digging in."""
    pairs = [(r.get('foreL'), r.get('pawFL')), (r.get('foreR'), r.get('pawFR')), (r.get('kneeL'), r.get('pawHL')), (r.get('kneeR'), r.get('pawHR'))]
    for low, paw in pairs:
        f = a.ch.get((low, 'rotation')) if low else None
        if f and paw:
            a.rot(paw, lambda t, f=f: R(-k * f(t)[0]))
    return a


# ---------------------------------------------------------------------------------------------------------------- poses (weight w: 0 standing, 1 full)

def pose_rest(a, r, w):
    """Lying on its belly, legs folded under, head down on the ground in front (a sphinx with its chin down)."""
    S = r['S']
    a.pos(trunk(r), lambda t: R(0, -9.8 * S * w(t), 0))
    for bone, low, s, front in legs(r):
        if front:   # forelegs laid forward along the ground
            a.rot(bone, lambda t: R(-62 * w(t), 0, -s * 4 * w(t)))
            a.rot(low, lambda t: R(-20 * w(t)))
        else:       # hind legs folded under the haunch
            a.rot(bone, lambda t: R(-70 * w(t), 0, s * 10 * w(t)))
            a.rot(low, lambda t: R(150 * w(t)))
    for paw, s, front in paws(r):   # hind paws laid flat behind the folded leg
        if not front:
            a.rot(paw, lambda t: R(-80 * w(t)))
    a.rot(r.get('neck'), lambda t: R(4 * w(t), 0, 0))
    a.rot(r.get('head'), lambda t: R(-4 * w(t), 0, 0))
    for i, tb in enumerate(r['tail']):   # the tail curled round one flank on the ground
        a.rot(tb, lambda t, i=i: R(-(14 if i == 0 else 4) * w(t), (24 + 12 * i) * w(t), 0))


DOWN = 25


def pose_side(a, r, w, side=1):
    """Thrown on its side (side 1: its left flank down), legs out, head on the ground."""
    S = r['S']
    a.rot(trunk(r), lambda t: R(0, 0, side * 78 * w(t)))
    a.pos(trunk(r), lambda t: R(side * -3 * S * w(t), 8.6 * S * w(t), 0))
    for bone, low, s, front in legs(r):   # the legs underneath are pushed out along the ground, the upper ones lie across them
        down = s == -side
        a.rot(bone, lambda t, f=front, d=down: R((-14 if f else 18) * w(t), 0, (DOWN if d else -side * 10) * w(t)))
        a.rot(low, lambda t: R(12 * w(t)))
    a.rot(r.get('neck'), lambda t: R(-6 * w(t), 0, -side * 22 * w(t)))
    a.rot(r.get('head'), lambda t: R(0, 0, -side * 18 * w(t)))
    a.rot(r.get('jaw'), lambda t: R(16 * w(t)))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(-6 * w(t), 0, -side * 10 * w(t)))


def pose_dead(a, r, w):
    """Death: on its side like a knockdown, but slack: the head and tail laid out, the jaw open, the legs limp."""
    pose_side(a, r, w, 1)
    a.rot(r.get('neck'), lambda t: R(10 * w(t), 0, -12 * w(t)))
    a.rot(r.get('jaw'), lambda t: R(14 * w(t)))
    for bone, low, s, front in legs(r):
        a.rot(low, lambda t: R(10 * w(t)))


# ----------------------------------------------------------------------------------------------------------------- one-shots

def h_flinch(r, d, L=0.7):
    """A blow it felt. d: 'front' (thrown back), 'left' / 'right' (the side struck: it recoils away), 'rear' (its hindquarters jolt and it whips round)."""
    a = A(L)
    S = r['S']
    k = [(0, 0), (0.08, 1), (0.3, 0.55), (L, 0)]
    e = lambda t: env(t, k)
    if d == 'front':
        a.pos(torso(r), lambda t: R(0, 0.3 * S * e(t), 1.6 * S * e(t)))
        a.rot(r.get('body'), lambda t: R(-8 * e(t), 0, 0))
        a.rot(r.get('neck'), lambda t: R(-24 * e(t), 0, 0))
        a.rot(r.get('head'), lambda t: R(-14 * e(t), 0, 0))
        for bone, low, s, front in legs(r):
            a.rot(bone, lambda t, f=front: R((10 if f else 6) * e(t)))
    elif d in ('left', 'right'):
        s = 1 if d == 'left' else -1   # struck on its left (+x): pushed toward -x, rolls away, head swings away
        a.pos(torso(r), lambda t: R(-s * 1.4 * S * e(t), 0, 0))
        a.rot(r.get('body'), lambda t: R(0, s * 8 * e(t), -s * 9 * e(t)))
        a.rot(r.get('neck'), lambda t: R(-8 * e(t), -s * 24 * e(t), 0))
        a.rot(r.get('head'), lambda t: R(0, -s * 14 * e(t), -s * 8 * e(t)))
        for bone, low, ls, front in legs(r):
            a.rot(bone, lambda t, ls=ls: R(0, 0, -s * 9 * e(t) * (1.4 if ls == -s else 0.6)))
            a.rot(low, lambda t, ls=ls: R(16 * e(t) if ls == s else 0))
        for i, tb in enumerate(r['tail']):
            a.rot(tb, lambda t, i=i: R(0, s * (12 + 6 * i) * e(t), 0))
    else:   # rear
        a.rot(r.get('hips') or r.get('body'), lambda t: R(10 * e(t), 0, 0))
        a.pos(torso(r), lambda t: R(0, -0.5 * S * e(t), -0.8 * S * e(t)))
        for bone, low, s, front in legs(r):
            if not front:
                a.rot(low, lambda t: R(28 * e(t)))
                a.rot(bone, lambda t: R(-10 * e(t)))
        a.rot(r.get('neck'), lambda t: R(-10 * e(t), 34 * e(t), 0))
        a.rot(r.get('head'), lambda t: R(0, 22 * e(t), 0))
        for i, tb in enumerate(r['tail']):
            a.rot(tb, lambda t, i=i: R(-22 * e(t), 10 * e(t) * math.sin(t * 22 - i), 0))
    a.rot(r.get('jaw'), lambda t: R(24 * e(t)))
    return flat_paws(a, r)


def h_head_toss(r, L=0.9):
    """Struck on the head: it is thrown up and aside, then shaken off."""
    a = A(L)
    k = [(0, 0), (0.1, 1), (0.35, 0.6), (0.75, 0.15), (L, 0)]
    sh = [(0, 0), (0.25, 0), (0.35, 1), (0.7, 1), (L, 0)]
    e, h = (lambda t: env(t, k)), (lambda t: env(t, sh))
    a.rot(r.get('neck'), lambda t: R(-30 * e(t), 14 * e(t) + 10 * h(t) * math.sin(t * 34), 0))
    a.rot(r.get('head'), lambda t: R(-18 * e(t), 10 * e(t), 12 * e(t) + 14 * h(t) * math.sin(t * 34 - 0.6)))
    a.rot(r.get('jaw'), lambda t: R(30 * e(t)))
    a.rot(r.get('body'), lambda t: R(-5 * e(t), 0, 0))
    a.pos(torso(r), lambda t: R(0, 0, 0.8 * r['S'] * e(t)))
    return flat_paws(a, r)


def h_break_reel(r, L=1.6):
    """A part broken: the big one. Rears back from the pain, two staggering steps back, a roar of pain with the head thrown about."""
    a = A(L)
    S = r['S']
    k = [(0, 0), (0.12, 1), (0.55, 0.85), (1.0, 0.45), (L, 0)]
    step = lambda t: env(t, [(0, 0), (0.3, 0), (0.45, 1), (0.6, 0), (0.75, 1), (0.9, 0), (L, 0)])
    e = lambda t: env(t, k)
    a.rot(r.get('body'), lambda t: R(-18 * e(t), 0, 4 * math.sin(t * 9) * e(t)))
    a.pos(torso(r), lambda t: R(0, 0.8 * S * e(t), 2.6 * S * env(t, [(0, 0), (0.2, 0.5), (0.9, 1), (L, 0)])))
    for bone, low, s, front in legs(r):
        ph = 0 if (s > 0) == front else 0.15
        a.rot(bone, lambda t, f=front, ph=ph: R((-30 if f else 14) * e(t) + 12 * step(t - ph)))
        a.rot(low, lambda t, ph=ph: R(26 * step(t - ph)))
    a.rot(r.get('neck'), lambda t: R(-38 * e(t), 18 * math.sin(t * 11) * e(t), 0))
    a.rot(r.get('head'), lambda t: R(-20 * e(t), 0, 14 * math.sin(t * 13 - 0.5) * e(t)))
    a.rot(r.get('jaw'), lambda t: R(42 * env(t, [(0, 0), (0.15, 1), (0.9, 0.9), (L, 0)])))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(12 * e(t), (14 + 6 * i) * math.sin(t * 10 - i) * e(t), 0))
    return flat_paws(a, r)


def h_stagger(r, L=2.0):
    """Its stance broken: it reels, legs splayed and buckling, head low and weaving, about to fall; it catches itself at the end."""
    a = A(L)
    S = r['S']
    k = [(0, 0), (0.18, 1), (1.5, 0.9), (L, 0)]
    e = lambda t: env(t, k)
    sway = lambda t: math.sin(t * 5.5)
    a.pos(torso(r), lambda t: R(1.2 * S * sway(t) * e(t), -2.2 * S * e(t), 0))
    a.rot(torso(r), lambda t: R(0, 0, -7 * sway(t) * e(t)))
    for bone, low, s, front in legs(r):
        a.rot(bone, lambda t, s=s, f=front: R((-8 if f else 8) * e(t), 0, s * (14 + 6 * sway(t) * s) * e(t)))   # splayed
        a.rot(low, lambda t, s=s, f=front: R((30 if (f and s < 0) else 14) * e(t) * (1 + 0.4 * sway(t) * s)))       # one foreleg buckles
    a.rot(r.get('neck'), lambda t: R(16 * e(t), 16 * math.sin(t * 3.4) * e(t), 0))
    a.rot(r.get('head'), lambda t: R(0, 10 * math.sin(t * 3.4 - 0.6) * e(t), 8 * math.sin(t * 4) * e(t)))
    a.rot(r.get('jaw'), lambda t: R(22 * e(t)))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(14 * e(t), 10 * math.sin(t * 5.5 - 0.8 - i) * e(t), 0))
    return flat_paws(a, r)


def h_knockdown(r, L=1.0):
    """Down: its legs go from under it and it crashes onto its left flank (held: g_down_struggle loops, g_get_up follows)."""
    a = A(L)
    w = lambda t: env(t, [(0, 0), (0.15, -0.15), (0.55, 1.08), (0.7, 0.96), (L, 1)])
    pose_side(a, r, w, 1)
    kick = lambda t: env(t, [(0, 0), (0.45, 0), (0.6, 1), (L, 0)])
    for bone, low, s, front in legs(r):
        a.rot(bone, lambda t, f=front: R((-26 if f else 22) * kick(t)))
    a.rot(r.get('jaw'), lambda t: R(26 * env(t, [(0, 0), (0.3, 1), (0.6, 0.4), (L, 0.4)])))
    return a


def h_down_struggle(r, L=1.6):
    """Lying on its side: legs paddle, the head lifts and falls, the tail beats (loop)."""
    a = A(L, loop=True)
    pose_side(a, r, lambda t: 1.0, 1)
    w = lambda t: 2 * math.pi * t / L
    for i, (bone, low, s, front) in enumerate(legs(r)):
        a.rot(bone, lambda t, i=i, f=front: R((14 if f else -14) * math.sin(w(t) + i * 1.3)))
        a.rot(low, lambda t, i=i: R(12 * max(0.0, math.sin(w(t) + i * 1.3 + 0.6))))
    a.rot(r.get('neck'), lambda t: R(-10 * max(0.0, math.sin(w(t))), 0, -8 * max(0.0, math.sin(w(t)))))
    a.rot(r.get('head'), lambda t: R(-6 * max(0.0, math.sin(w(t) - 0.4)), 0, 0))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(0, 0, 8 * math.sin(2 * w(t) - i)))
    return a


def h_get_up(r, L=1.4):
    """From its side back onto its feet: rolls onto its belly, forelegs plant, heaves up, a shake."""
    a = A(L)
    w = lambda t: env(t, [(0, 1), (0.35, 0.55), (0.9, 0.08), (L, 0)])
    pose_side(a, r, w, 1)
    push = lambda t: env(t, [(0, 0), (0.3, 1), (0.8, 0.6), (L, 0)])
    for bone, low, s, front in legs(r):
        if front:
            a.rot(bone, lambda t: R(-20 * push(t)))
            a.rot(low, lambda t: R(-14 * push(t)))
    sh = lambda t: env(t, [(0, 0), (0.95, 0), (1.05, 1), (1.3, 1), (L, 0)])
    a.rot(r.get('neck'), lambda t: R(-12 * push(t), 14 * sh(t) * math.sin(t * 30), 0))
    a.rot(r.get('head'), lambda t: R(0, 10 * sh(t) * math.sin(t * 30 - 0.6), 0))
    return a


def h_enrage_roar(r, L=2.0):
    """Rage: it rears its front, throws its head to the sky and roars, the body shuddering; comes down braced."""
    a = A(L)
    S = r['S']
    rise = lambda t: env(t, [(0, 0), (0.45, 1), (1.5, 1), (L, 0)])
    roar = lambda t: env(t, [(0, 0), (0.5, 0), (0.6, 1), (1.45, 1), (1.6, 0), (L, 0)])
    a.rot(torso(r), lambda t: R(-14 * rise(t), 0, 0))
    a.pos(torso(r), lambda t: R(0, 1.5 * S * rise(t), 1.0 * S * rise(t)))
    for bone, low, s, front in legs(r):
        if front:
            a.rot(bone, lambda t: R(-10 * rise(t)))
        else:
            a.rot(bone, lambda t: R(14 * rise(t)))
            a.rot(low, lambda t: R(10 * rise(t)))
    a.rot(r.get('neck'), lambda t: R(-36 * rise(t) + 3 * roar(t) * math.sin(t * 40), 0, 0))
    a.rot(r.get('head'), lambda t: R(-22 * rise(t), 0, 2 * roar(t) * math.sin(t * 46)))
    a.rot(r.get('jaw'), lambda t: R(50 * roar(t)))
    a.rot(r.get('body'), lambda t: R(0, 0, 2.5 * roar(t) * math.sin(t * 38)))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(14 * rise(t), 4 * roar(t) * math.sin(t * 30 - i), 0))
    return flat_paws(a, r)


def h_flee_start(r, L=0.9):
    """It breaks off: ducks its head, wheels away and springs off (the entity turns and runs in Java)."""
    a = A(L)
    S = r['S']
    c = [(0, 0), (0.3, -1), (0.45, 1), (0.75, 0.4), (L, 0)]
    e = lambda t: env(t, c)
    a.pos(torso(r), lambda t: R(0, -1.4 * S * DN(e(t)) + 0.6 * S * UP(e(t)), 0))
    a.rot(torso(r), lambda t: R(0, 18 * env(t, [(0, 0), (0.4, 1), (L, 0)]), 0))
    for bone, low, s, front in legs(r):
        a.rot(low, lambda t: R(26 * DN(e(t))))
        a.rot(bone, lambda t, f=front: R((-30 if f else 30) * UP(e(t))))
    a.rot(r.get('neck'), lambda t: R(22 * DN(e(t)) + 6 * UP(e(t)), 20 * env(t, [(0, 0), (0.35, 1), (L, 0)]), 0))
    a.rot(r.get('head'), lambda t: R(10 * DN(e(t)), 0, 0))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(10 * DN(e(t)), -16 * e(t), 0))   # tail tucked low
    return flat_paws(a, r)


def h_rest_down(r, L=1.6):
    """At its den: circles a step, sinks onto its belly, lays its head down (held: g_sleep loops)."""
    a = A(L)
    pose_rest(a, r, lambda t: env(t, [(0, 0), (0.4, 0.15), (1.2, 0.98), (L, 1)]))
    turn = lambda t: env(t, [(0, 0), (0.35, 1), (0.8, 0)])
    a.rot(r.get('neck'), lambda t: R(0, 22 * turn(t), 0))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(0, -14 * turn(t), 0))
    return a


def h_sleep(r, L=4.0):
    """Asleep: the resting pose, slow deep breaths, an ear-twitch of the head now and then (loop)."""
    a = A(L, loop=True)
    pose_rest(a, r, lambda t: 1.0)
    br = lambda t: math.sin(2 * math.pi * t / L * 2)
    a.pos(r.get('body'), lambda t: R(0, 0.35 * r['S'] * br(t), 0))
    a.rot(r.get('body'), lambda t: R(-1.2 * br(t), 0, 0))
    a.rot(r.get('head'), lambda t: R(0, 0, 3 * env(t, [(0, 0), (2.6, 0), (2.8, 1), (3.0, 0), (L, 0)])))
    return a


def h_wake(r, L=1.0):
    """Woken: the head snaps up, it scrambles to its feet and faces the threat."""
    a = A(L)
    pose_rest(a, r, lambda t: env(t, [(0, 1), (0.2, 0.9), (0.7, 0.05), (L, 0)]))
    snap = lambda t: env(t, [(0, 0), (0.12, 1), (0.6, 0.6), (L, 0)])
    a.rot(r.get('neck'), lambda t: R(-34 * snap(t), 0, 0))
    a.rot(r.get('head'), lambda t: R(-10 * snap(t), 0, 0))
    a.rot(r.get('jaw'), lambda t: R(28 * snap(t)))
    return a


def h_last_stand(r, L=2.0):
    """Cornered: crouched low, hackles up, head down with the jaw bared; a hard stamp of both forelegs; it will not run again."""
    a = A(L)
    S = r['S']
    low = lambda t: env(t, [(0, 0), (0.4, 1), (1.6, 1), (L, 0.6)])
    stamp = lambda t: env(t, [(0, 0), (0.9, 0), (1.15, 1), (1.3, -1), (1.55, 0), (L, 0)])
    a.pos(torso(r), lambda t: R(0, -1.8 * S * low(t) + 0.8 * S * UP(stamp(t)), 0))
    a.rot(torso(r), lambda t: R(6 * low(t) - 8 * UP(stamp(t)), 0, 0))
    for bone, low_, s, front in legs(r):
        if front:
            a.rot(bone, lambda t: R(-12 * low(t) - 30 * UP(stamp(t)), 0, s * 8 * low(t)))
            a.rot(low_, lambda t: R(-10 * UP(stamp(t))))
        else:
            a.rot(low_, lambda t: R(22 * low(t)))
    a.rot(r.get('neck'), lambda t: R(12 * low(t), 6 * math.sin(t * 7) * low(t), 0))
    a.rot(r.get('head'), lambda t: R(-14 * low(t), 0, 0))
    a.rot(r.get('jaw'), lambda t: R(20 * low(t) + 18 * UP(stamp(t))))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(18 * low(t), 6 * math.sin(t * 9 - i) * low(t), 0))
    return flat_paws(a, r)


def h_death(r, L=2.2):
    """Death: a last lurch, the legs give, it falls onto its side and goes still (held)."""
    a = A(L)
    w = lambda t: env(t, [(0, 0), (0.5, -0.1), (1.2, 1.06), (1.45, 0.97), (L, 1)])
    pose_dead(a, r, w)
    lurch = lambda t: env(t, [(0, 0), (0.35, 1), (0.8, 0)])
    a.rot(r.get('neck'), lambda t: R(-26 * lurch(t), 0, 0))
    a.rot(r.get('jaw'), lambda t: R(30 * lurch(t)))
    return a


# ------------------------------------------------------------------------------------------------------------------------------- loops

def h_limp(r, L, hurt_front, hurt_side, amp=1.0):
    """A walk that spares one leg: it barely touches down, the step is short and quick, the body drops onto the good legs and the head bobs on it."""
    if r.get('walk'):   # planted feet (gen_beast_anims.g_gait): the good legs carry it, the bad one dabs
        spare = r.get(('arm' if hurt_front else 'leg') + ('L' if hurt_side < 0 else 'R')) if r['kind'] == 'quad' or not hurt_front else None
        a = g_gait(r, L, fwd=1.0, speed=r['walk'] * (1.6 if amp > 1 else 0.8), beta=0.5 if amp > 1 else 0.62, spare=spare)
        S = r['S']
        a.rot(trunk(r), lambda t: R((3 if hurt_front else -3) * amp, 0, -hurt_side * 5 * amp))
        a.rot(r.get('neck'), lambda t: R(10 * amp + 8 * amp * max(0.0, math.sin(4 * math.pi * t / L + 0.4)), 0, 0))
        return flat_paws(a, r)
    a = A(L, loop=True)
    S = r['S']
    w = lambda t: 2 * math.pi * t / L
    for bone, low, s, front in legs(r):
        hurt = front == hurt_front and s == hurt_side
        ph = (0.0 if (front == (s < 0)) else math.pi) if r['kind'] == 'quad' else (0.0 if s < 0 else math.pi)
        if hurt:   # held lifted and forward, only dabbed down
            a.rot(bone, lambda t, ph=ph: R(-14 * amp - 8 * amp * math.sin(w(t) + ph), 0, 0))
            a.rot(low, lambda t: R(34 * amp))
            a.pos(bone, lambda t: R(0, 0.9 * S * amp, 0))
        else:
            a.rot(bone, lambda t, ph=ph: R(-22 * amp * math.sin(w(t) + ph), 0, 0))
            a.rot(low, lambda t, ph=ph: R(26 * amp * max(0.0, math.sin(w(t) + ph)) ** 1.2))
            a.pos(bone, lambda t, ph=ph: R(0, 1.0 * S * amp * max(0.0, math.sin(w(t) + ph)) ** 1.5, 0))
    # the body sags toward the bad leg and drops hard each time the good leg on that end takes the weight
    a.rot(torso(r), lambda t: R((3 if hurt_front else -3) * amp, 0, -hurt_side * 5 * amp))
    a.pos(torso(r), lambda t: R(0, -0.9 * S * amp * max(0.0, math.sin(2 * w(t))), 0))
    a.rot(r.get('neck'), lambda t: R(10 * amp + 8 * amp * max(0.0, math.sin(2 * w(t) + 0.4)), 0, 0))
    a.rot(r.get('head'), lambda t: R(4 * amp * math.sin(2 * w(t)), 0, 0))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(-6, 6 * math.sin(w(t) - 0.8 - i * 0.6), 0))
    return flat_paws(a, r)


def h_bleed_idle(r, L=3.0):
    """Badly hurt, standing: heavy fast breaths, head low, the jaw open, one foreleg held up off the ground, a tremble through it (loop)."""
    a = A(L, loop=True)
    S = r['S']
    br = lambda t: math.sin(2 * math.pi * t / L * 4)
    a.pos(torso(r), lambda t: R(0, -0.8 * S + 0.35 * S * br(t), 0))
    a.rot(r.get('body'), lambda t: R(-2 * br(t), 0, 1.2 * math.sin(t * 31)))
    a.rot(r.get('neck'), lambda t: R(17 + 4 * br(t), 0, 0))
    a.rot(r.get('head'), lambda t: R(6 - 3 * br(t), 0, 0))
    a.rot(r.get('jaw'), lambda t: R(20 + 6 * br(t)))
    held = r.get('armL') if r['kind'] == 'quad' else None
    a.rot(held, lambda t: R(-16, 0, 0))
    a.rot(r.get('foreL') if held else None, lambda t: R(30, 0, 0))
    a.pos(held, lambda t: R(0, 0.8 * S, 0))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(-8, 2 * math.sin(t * 2 - i), 0))
    return flat_paws(a, r)


CLIPS = {
    'g_flinch_front': lambda r: h_flinch(r, 'front'), 'g_flinch_left': lambda r: h_flinch(r, 'left'),
    'g_flinch_right': lambda r: h_flinch(r, 'right'), 'g_flinch_rear': lambda r: h_flinch(r, 'rear', 0.8),
    'g_head_toss': h_head_toss, 'g_break_reel': h_break_reel, 'g_stagger': h_stagger,
    'g_knockdown': h_knockdown, 'g_get_up': h_get_up, 'g_enrage_roar': h_enrage_roar, 'g_flee_start': h_flee_start,
    'g_rest_down': h_rest_down, 'g_wake': h_wake, 'g_last_stand': h_last_stand, 'g_death': h_death,
}
HELD = {'g_death'}   # end posed: hold_on_last_frame (knockdown and rest hand over to their loops on the movement controller)

LOOPS = {
    'g_down_struggle': h_down_struggle, 'g_sleep': h_sleep, 'g_bleed_idle': h_bleed_idle,
    'g_limp_fore_l': lambda r: h_limp(r, r['WL'] * 1.15, True, -1), 'g_limp_fore_r': lambda r: h_limp(r, r['WL'] * 1.15, True, 1),
    'g_limp_hind_l': lambda r: h_limp(r, r['WL'] * 1.15, False, -1), 'g_limp_hind_r': lambda r: h_limp(r, r['WL'] * 1.15, False, 1),
    'g_limp_run': lambda r: h_limp(r, r['WL'] * 0.75, False, -1, amp=1.35),
}


# ------------------------------------------------------------------------------------------------------------------- the hunt's ways of moving

def h_prowl(r, L):
    """Stalking its quarry in a fight: low, shoulders rolling, head level and forward, a slow deliberate stride (loop)."""
    if r.get('walk'):
        return flat_paws(g_gait(r, L, fwd=1.0, speed=r['walk'] * 0.6, beta=0.68, lift=0.8, crouch=1.0), r)
    a = A(L, loop=True)
    S = r['S']
    w = lambda t: 2 * math.pi * t / L
    for bone, low, s, front in legs(r):
        ph = (0.0 if (front == (s < 0)) else math.pi) if r['kind'] == 'quad' else (0.0 if s < 0 else math.pi)
        a.rot(bone, lambda t, ph=ph: R(-20 * math.sin(w(t) + ph), 0, 0))
        a.rot(low, lambda t, ph=ph: R(18 + 24 * max(0.0, math.sin(w(t) + ph)) ** 1.2))
        a.pos(bone, lambda t, ph=ph: R(0, 0.8 * S * max(0.0, math.sin(w(t) + ph)) ** 1.5, 0))
    a.pos(torso(r), lambda t: R(0, -1.6 * S - 0.3 * S * math.cos(2 * w(t)), 0))
    a.rot(torso(r), lambda t: R(0, 0, 2.5 * math.sin(w(t))))
    a.rot(r.get('neck'), lambda t: R(12, 3 * math.sin(w(t)), 0))
    a.rot(r.get('head'), lambda t: R(-10 - 1.5 * math.sin(2 * w(t)), 0, 0))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(-4, 7 * math.sin(w(t) - 0.8 - i * 0.6), 0))
    return flat_paws(a, r)


def h_circle(r, L, s):
    """Walking an arc round its quarry (s 1: turning right): the spine bent into the turn, the head turned in on the quarry, the inside legs short (loop)."""
    if r.get('walk'):
        a = g_gait(r, L, fwd=1.0, turn=0.35 * s, speed=r['walk'], beta=0.62)
        a.rot(r.get('body'), lambda t: R(0, -s * 10, -s * 4))
        a.rot(r.get('neck'), lambda t: R(6, -s * 26, 0))
        a.rot(r.get('head'), lambda t: R(-4, -s * 14, 0))
        return flat_paws(a, r)
    a = A(L, loop=True)
    S = r['S']
    w = lambda t: 2 * math.pi * t / L
    for bone, low, ls, front in legs(r):
        ph = (0.0 if (front == (ls < 0)) else math.pi) if r['kind'] == 'quad' else (0.0 if ls < 0 else math.pi)
        inside = ls == s
        k = 0.7 if inside else 1.15
        a.rot(bone, lambda t, ph=ph, k=k: R(-22 * k * math.sin(w(t) + ph), s * 6 * math.sin(w(t) + ph), 0))
        a.rot(low, lambda t, ph=ph: R(26 * max(0.0, math.sin(w(t) + ph)) ** 1.2))
        a.pos(bone, lambda t, ph=ph: R(0, 1.0 * S * max(0.0, math.sin(w(t) + ph)) ** 1.5, 0))
    a.pos(torso(r), lambda t: R(0, -0.6 * S - 0.4 * S * math.cos(2 * w(t)), 0))
    a.rot(r.get('body'), lambda t: R(0, -s * 10, -s * 4))
    a.rot(r.get('hips'), lambda t: R(0, s * 8, 0))
    a.rot(r.get('neck'), lambda t: R(6, -s * 26, 0))
    a.rot(r.get('head'), lambda t: R(-4, -s * 14, 0))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(-2, s * (10 + 6 * i) + 5 * math.sin(w(t) - 0.8 - i * 0.6), 0))
    return flat_paws(a, r)


def h_gallop(r, L):
    """A bounding run: both forelegs reach together, then both hind legs drive, the back flexes and stretches, the head low and steady (loop)."""
    if r.get('walk'):
        a = g_gait(r, L, fwd=1.0, speed=r['walk'] * GALLOP_K, beta=0.38, lift=1.4, bound=True)
        S = r['S']
        w = lambda t: 2 * math.pi * t / L
        a.pos(trunk(r), lambda t: R(0, 1.2 * S * max(0.0, math.sin(w(t) - 0.6)), 0))
        a.rot(r.get('body'), lambda t: R(6 * math.sin(w(t)), 0, 0))
        a.rot(r.get('hips'), lambda t: R(-8 * math.sin(w(t)), 0, 0))
        return flat_paws(a, r)
    a = A(L, loop=True)
    S = r['S']
    w = lambda t: 2 * math.pi * t / L
    for bone, low, s, front in legs(r):
        ph = (0.0 if front else math.pi * 0.9) + (0.25 if s > 0 else 0.0)
        a.rot(bone, lambda t, ph=ph, f=front: R(-(38 if f else 34) * math.sin(w(t) + ph), 0, 0))
        a.rot(low, lambda t, ph=ph, f=front: R((40 if f else 30) * max(0.0, math.sin(w(t) + ph + 0.6)) ** 1.1))
        a.pos(bone, lambda t, ph=ph: R(0, 1.6 * S * max(0.0, math.sin(w(t) + ph)) ** 1.3, 0))
    a.pos(trunk(r), lambda t: R(0, 1.4 * S * max(0.0, math.sin(w(t) - 0.6)), 0))
    a.rot(r.get('body'), lambda t: R(6 * math.sin(w(t)), 0, 0))
    a.rot(r.get('hips'), lambda t: R(-8 * math.sin(w(t)), 0, 0))
    a.rot(r.get('neck'), lambda t: R(10 - 6 * math.sin(w(t)), 0, 0))
    a.rot(r.get('head'), lambda t: R(-6 + 5 * math.sin(w(t)), 0, 0))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(-8 + 8 * math.sin(w(t) - 1.0 - i * 0.5), 0, 0))
    return flat_paws(a, r)


# ------------------------------------------------------------------------------------------------------------------- the hunt's attacks (quadrupeds)
# hit fractions (of the clip's length) are in ATTACK_HITS: the kit's moves use them

def h_flip_slam(r, L=1.25, axis='x', way=1, height=1.0):
    """The flip (hit 0.62): a crouch, a spring, one whole turn in the air and a crash down on the spot. {@code axis} 'x' head over tail ({@code way} 1
    forward, -1 a backflip), 'z' a barrel roll to one side; {@code height} of the spring. Keys are fractions of L, so the hit stays at 0.62."""
    a = A(L)
    S = r['S']
    f = lambda x: x * L
    crouch = lambda t: env(t, [(0, 0), (f(0.2), 1), (f(0.28), 0), (L, 0)])
    rise = lambda t: env(t, [(0, 0), (f(0.26), 0), (f(0.42), 1), (f(0.56), 0.95), (f(0.62), 0), (L, 0)])
    flip = lambda t: env(t, [(0, 0), (f(0.27), 0), (f(0.62), 1), (L, 1)])
    land = lambda t: env(t, [(0, 0), (f(0.6), 0), (f(0.62), 1), (f(0.8), 0.6), (L, 0)])
    cy = r.get('cy', 20 * S)
    th = lambda t: math.radians(360 * flip(t))
    lift = lambda t: -2.0 * S * crouch(t) + 14 * S * height * rise(t) + cy * (1 - math.cos(th(t)))
    if axis == 'z':
        a.pos(trunk(r), lambda t: R(way * cy * math.sin(th(t)), lift(t), 0))
        a.rot(trunk(r), lambda t: R(0, 0, way * 360 * flip(t) * (1 if flip(t) < 0.999 else 0)))
    else:
        a.pos(trunk(r), lambda t: R(0, lift(t), -3 * S * way * flip(t) + way * cy * math.sin(th(t))))
        a.rot(trunk(r), lambda t: R(way * 360 * flip(t) * (1 if flip(t) < 0.999 else 0), 0, 0))
    for bone, low, s, front in legs(r):
        a.rot(bone, lambda t, fr=front: R((-30 if fr else 30) * rise(t) + 10 * land(t), 0, 0))
        a.rot(low, lambda t: R(40 * crouch(t) + 30 * rise(t)))
    a.rot(r.get('neck'), lambda t: R(20 * crouch(t) - 20 * rise(t) + 18 * land(t), 0, 0))
    a.rot(r.get('jaw'), lambda t: R(36 * land(t)))
    tuck = lambda t: env(t, [(0, 0), (f(0.3), 0), (f(0.47), -1), (f(0.54), -1), (f(0.58), 1), (f(0.72), 1), (f(0.85), 0), (L, 0)])
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(-20 * rise(t) + 40 * tuck(t) + 14 * land(t), 0, 0))
    return flat_paws(a, r)


def h_hop_slam(r, L=1.4, height=1.0, belly=True):
    """A leap straight up and a crash down flat on the belly (or the chest, {@code belly} False), limbs splayed (hit 0.58): the heavy beasts' drop."""
    a = A(L)
    S = r['S']
    f = lambda x: x * L
    crouch = lambda t: env(t, [(0, 0), (f(0.22), 1), (f(0.3), 0), (L, 0)])
    rise = lambda t: env(t, [(0, 0), (f(0.28), 0), (f(0.42), 1), (f(0.56), 0.4), (f(0.58), 0), (L, 0)])
    flat = lambda t: env(t, [(0, 0), (f(0.4), 0), (f(0.58), 1), (f(0.8), 1), (L, 0)])
    a.pos(trunk(r), lambda t: R(0, -2 * S * crouch(t) + 12 * S * height * rise(t) - 4 * S * flat(t), 0))
    a.rot(trunk(r), lambda t: R((6 if belly else -10) * flat(t) - 8 * rise(t), 0, 0))
    for bone, low, s, front in legs(r):
        a.rot(bone, lambda t, s=s, fr=front: R((-40 if fr else 40) * flat(t), 0, s * 30 * flat(t)))
        a.rot(low, lambda t: R(36 * crouch(t) - 10 * flat(t)))
    a.rot(r.get('neck'), lambda t: R(-20 * rise(t) + 14 * flat(t), 0, 0))
    a.rot(r.get('jaw'), lambda t: R(30 * flat(t)))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(-16 * rise(t) + 10 * flat(t), 0, 0))
    return flat_paws(a, r)


def h_double_slam(r, L=2.2, hits=2, alternate=False, height=1.0):
    """Rears and brings its forepaws down {@code hits} times, the last the hardest; {@code alternate}: one paw then the other (a pummel)."""
    a = A(L)
    S = r['S']
    keys = [(0, 0)]
    span = 0.8 / hits
    for h in range(hits):
        t0 = 0.1 + h * span
        keys += [(L * (t0 + span * 0.5), 1 if h == 0 else 0.8), (L * (t0 + span * 0.85), -0.4 - 0.2 * (h == hits - 1))]
    keys += [(L * 0.95, -0.2), (L, 0)]
    rear = lambda t: env(t, keys)
    tor = torso(r) or r.get('body')
    a.rot(tor, lambda t: R(-28 * height * UP(rear(t)) + 6 * DN(rear(t)), 0, 0))
    a.pos(torso(r), lambda t: R(0, 6 * S * height * UP(rear(t)) - 1.0 * S * DN(rear(t)), 1.5 * S * UP(rear(t))))
    for bone, low, s, front in legs(r):
        if front:
            k = (lambda t, s=s: 1.0) if not alternate else (lambda t, s=s: 1.0 if (int(t / (L * span)) % 2 == 0) == (s < 0) else 0.35)
            a.rot(bone, lambda t, k=k: R((-80 * UP(rear(t)) + 20 * DN(rear(t))) * k(t), 0, 0))
            a.rot(low, lambda t: R(-30 * UP(rear(t))))
            a.pos(bone, lambda t: R(0, 6 * S * height * UP(rear(t)), 1.5 * S * UP(rear(t))))
        else:
            a.rot(bone, lambda t: R(18 * UP(rear(t)), 0, 0))
            a.rot(low, lambda t: R(16 * UP(rear(t))))
    a.rot(r.get('neck'), lambda t: R(-24 * UP(rear(t)) + 26 * DN(rear(t)), 0, 0))
    a.rot(r.get('jaw'), lambda t: R(30 * DN(rear(t))))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(-10 * UP(rear(t)) + 12 * DN(rear(t)), 0, 0))
    return flat_paws(a, r)


def h_tail_slam(r, L=1.9, height=1.0, side=0):
    """Raises its tail high over itself and hammers it down behind (hit 0.55); {@code side} -1/1 brings it down across one flank instead."""
    a = A(L)
    S = r['S']
    f = lambda x: x * L
    lift = lambda t: env(t, [(0, 0), (f(0.45), 1), (f(0.55), -0.8), (f(0.74), -0.5), (L, 0)])
    tor = torso(r) or r.get('body')
    a.rot(tor, lambda t: R(10 * UP(lift(t)) - 6 * DN(lift(t)), side * 10 * UP(lift(t)), 0))
    a.pos(torso(r), lambda t: R(0, -1.4 * S * UP(lift(t)), 0))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(((55 + 20 * i) * UP(lift(t)) - (30 + 12 * i) * DN(lift(t))) * height, side * (20 + 10 * i) * DN(lift(t)), 0))
    a.rot(r.get('hips'), lambda t: R(-12 * UP(lift(t)) + 8 * DN(lift(t)), 0, 0))
    for bone, low, s, front in legs(r):
        if not front:
            a.rot(low, lambda t: R(24 * UP(lift(t))))
    a.rot(r.get('neck'), lambda t: R(16 * UP(lift(t)), -side * 20 * UP(lift(t)), 0))
    a.rot(r.get('head'), lambda t: R(-8 * UP(lift(t)), 0, 0))
    return flat_paws(a, r)


def h_lunge_bite(r, L=1.3, reach=1.0):
    """Gathers itself and lunges, jaws wide, snapping at the end of the reach (hit 0.48); {@code reach} how far the body throws itself."""
    a = A(L)
    S = r['S']
    f = lambda x: x * L
    c = lambda t: env(t, [(0, 0), (f(0.31), -1), (f(0.48), 1), (f(0.73), 0.5), (L, 0)])
    a.pos(trunk(r), lambda t: R(0, -1.4 * S * DN(c(t)) + 1.0 * S * UP(c(t)), -6 * S * reach * UP(c(t))))
    for bone, low, s, front in legs(r):
        a.rot(bone, lambda t, fr=front: (R(((-40 if fr else 30) * UP(c(t))) * reach + (8 if fr else -8) * DN(c(t)), 0, 0)))
        a.rot(low, lambda t: R(30 * DN(c(t))))
    a.rot(r.get('neck'), lambda t: R(10 * DN(c(t)) + 14 * UP(c(t)), 0, 0))
    a.rot(r.get('head'), lambda t: R(-10 * UP(c(t)), 0, 0))
    a.rot(r.get('jaw'), lambda t: R(48 * env(t, [(0, 0), (f(0.31), 1), (f(0.46), 1), (f(0.5), 0), (L, 0)])))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(10 * UP(c(t)), 0, 0))
    return flat_paws(a, r)


def h_claw_combo(r, L=1.9, hits=3, heavy=1.0):
    """Rakes, alternating forelimbs, {@code hits} of them (the last at 0.62 of the clip's middle third: the kit window covers them all); {@code heavy}
    how far each is wound up."""
    a = A(L)
    S = r['S']
    step = 0.85 / hits
    for s in (-1, 1):
        keys = [(0, 0)]
        for h in range(hits):
            if (h % 2 == 0) != (s < 0):
                continue
            t0 = 0.05 + h * step
            keys += [(L * (t0 + step * 0.45), 1.0 * heavy), (L * (t0 + step * 0.85), -1.0 * heavy), (L * (t0 + step * 1.2), 0)]
        keys = sorted(set((round(t, 4), v) for t, v in keys))
        keys.append((L, 0))
        arm, fore, leg, knee, arm2, leg2 = side_bones(r, s)
        e = lambda t, k=keys: env(t, k)
        a.rot(arm, lambda t, e=e, s=s: R(-75 * UP(e(t)) + 30 * DN(e(t)), s * 18 * DN(e(t)), -s * 20 * UP(e(t))))
        a.rot(fore, lambda t, e=e: R(-40 * UP(e(t)) + 8 * DN(e(t))))
        a.pos(arm, lambda t, e=e: R(0, 1.5 * S * UP(e(t)), 0))
    sway = lambda t: math.sin(math.pi * hits * t / L) * env(t, [(0, 0), (L * 0.1, 1), (L * 0.9, 1), (L, 0)])
    tor = torso(r) or r.get('body')
    a.rot(tor, lambda t: R(6 * abs(sway(t)), 8 * sway(t), 5 * sway(t)))
    a.rot(r.get('neck'), lambda t: R(8 * abs(sway(t)), 10 * sway(t), 0))
    a.rot(r.get('jaw'), lambda t: R(20 * abs(sway(t))))
    for i, tb in enumerate(r['tail']):
        a.rot(tb, lambda t, i=i: R(0, -12 * sway(t), 0))
    return flat_paws(a, r)


# Each beast's own versions of the hunt moves (gen_beast_anims passes STYLE[model]): which it has, and how it does them. Missing: it has none.
# Java (HuntBeasts) names and gives a move for each clip a beast has; the hit fractions are the templates' (ATTACK_HITS).
STYLE = {
    'um/zinogre': {'g_flip_slam': dict(L=1.15), 'g_double_slam': dict(), 'g_tail_slam': dict(), 'g_lunge_bite': dict(), 'g_claw_combo': dict()},
    'um/anjanath': {'g_lunge_bite': dict(L=1.6, reach=1.4), 'g_tail_slam': dict(L=2.3, height=0.7, side=1)},
    'um/barroth': {'g_hop_slam': dict(L=1.6, height=0.7, belly=False), 'g_double_slam': dict(L=1.8, hits=1, height=0.8), 'g_tail_slam': dict(L=2.0, side=-1)},
    'um/great_girros': {'g_lunge_bite': dict(L=0.95, reach=1.3), 'g_claw_combo': dict(L=1.3, hits=2), 'g_flip_slam': dict(L=1.1, axis='z', way=1, height=0.7)},
    'um/great_jagras': {'g_hop_slam': dict(L=1.5, height=0.8), 'g_tail_slam': dict(L=1.7, side=1), 'g_lunge_bite': dict(L=1.2, reach=1.2)},
    'um/jyuratodus': {'g_tail_slam': dict(L=1.7, height=1.2), 'g_lunge_bite': dict(L=1.4, reach=0.8)},
    'um/rathalos': {'g_flip_slam': dict(L=1.3, way=-1, height=1.2), 'g_lunge_bite': dict(L=1.3)},
    'm3h/arzurosremaster': {'g_double_slam': dict(L=2.0, hits=3, alternate=True, height=0.7), 'g_claw_combo': dict(L=2.2, hits=3, heavy=1.25), 'g_hop_slam': dict(L=1.5, height=0.6)},
    'm3h/bariothremaster': {'g_flip_slam': dict(L=1.0, axis='z', way=-1, height=0.9), 'g_lunge_bite': dict(L=1.1, reach=1.6), 'g_claw_combo': dict(L=1.4, hits=2)},
    'm3h/basariosremaster': {'g_hop_slam': dict(L=1.9, height=0.5), 'g_tail_slam': dict(L=2.2, height=0.8)},
    'm3h/nargacugaremaster': {'g_tail_slam': dict(L=1.3, height=1.4), 'g_flip_slam': dict(L=1.0, way=-1, height=1.3), 'g_lunge_bite': dict(L=1.0, reach=1.5)},
    'm3h/rhenokaikaremaster': {'g_claw_combo': dict(L=1.7, hits=2, heavy=1.2), 'g_tail_slam': dict(L=1.8, side=1), 'g_lunge_bite': dict(L=1.4)},
    'm3h/tetsucabraremaster': {'g_hop_slam': dict(L=1.3, height=1.3), 'g_lunge_bite': dict(L=1.2, reach=1.3)},
    'm3h/uragaanremaster': {'g_hop_slam': dict(L=1.8, height=0.6, belly=False), 'g_tail_slam': dict(L=2.0, height=0.7, side=-1)},
    'm3h/zamtriosremaster': {'g_hop_slam': dict(L=1.5, height=0.9), 'g_lunge_bite': dict(L=1.3, reach=1.4), 'g_claw_combo': dict(L=1.6, hits=2)},
    'm3h/blangongaremaster': {'g_claw_combo': dict(L=1.5, hits=2), 'g_lunge_bite': dict(L=1.2, reach=1.4), 'g_hop_slam': dict(L=1.4, height=0.8)},
    'm3h/khezuremaster': {'g_lunge_bite': dict(L=1.2, reach=1.6), 'g_tail_slam': dict(L=1.8, side=1, height=0.8)},
    'm3h/somnacanthremaster': {'g_tail_slam': dict(L=1.8, side=1), 'g_lunge_bite': dict(L=1.4, reach=1.1)},
    'm3h/plesiothremaster': {'g_tail_slam': dict(L=1.8, side=1), 'g_lunge_bite': dict(L=1.5, reach=1.1)},
    'mhef/anjanath': {'g_lunge_bite': dict(L=1.5, reach=1.5), 'g_tail_slam': dict(L=2.1, side=-1)},
    'mhef/rathalos': {'g_flip_slam': dict(L=1.4, way=-1, height=1.1), 'g_tail_slam': dict(L=1.8, side=1)},
    'dino/torvosaurus': {'g_lunge_bite': dict(L=1.2, reach=1.6), 'g_tail_slam': dict(L=1.9, side=1, height=0.8)},
}

GALLOP_K = 2.9   # the gallop's ground speed as a share of the walk (BeastGait.GALLOP_K)

ATTACKS = {'g_flip_slam': h_flip_slam, 'g_hop_slam': h_hop_slam, 'g_double_slam': h_double_slam, 'g_tail_slam': h_tail_slam, 'g_lunge_bite': h_lunge_bite, 'g_claw_combo': h_claw_combo}
ATTACK_HITS = {'g_flip_slam': 0.62, 'g_hop_slam': 0.58, 'g_double_slam': 0.78, 'g_tail_slam': 0.55, 'g_lunge_bite': 0.48, 'g_claw_combo': 0.3}

LOOPS.update({
    'g_prowl': lambda r: h_prowl(r, r['WL'] * 1.4),
    'g_circle_l': lambda r: h_circle(r, r['WL'] * 1.1, -1), 'g_circle_r': lambda r: h_circle(r, r['WL'] * 1.1, 1),
    'g_gallop': lambda r: h_gallop(r, r['WL'] * 0.42),
})
