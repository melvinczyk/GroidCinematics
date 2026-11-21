#!/usr/bin/env python3
"""The shared generator of the Unnamed Monster beasts (0.271): Zinogre's movement, idles, reactions and Hunt acts (tools/zinogre_anims.py, the UM
pilot), made from controls only, so one file serves every UM body plan (a quadruped or a two-legged wyvern). Each beast's generator
(tools/<beast>_anims.py) calls setup() with its rig and speeds, adds its own attacks, and runs main().

    python tools/<beast>_anims.py [--check | --hits | --names]
    python tools/regen_beast.py um/<beast> <beast>_anims.py        # the chain + the gate (docs/beasts/PITFALLS.md)

What it never writes (docs/beasts/BASE_CLIPS.md): the mod's own clips (idle, walk, run, sprint, sleep, its attacks: restored by the chain), the
death and the down set (built from the mod's own lying pose by restore_base_clips.py). Our gaits are g_walk / g_run (beastrig.BASE_NAMES).
Rules: no default crouch (P1), small drops in loops (gate LOW), one clip per idea, every control moving in an attack (BEAST_PLAYBOOK).
"""
import json
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beastrig as br  # noqa: E402
from beastrig import B, ease_keys  # noqa: E402

C = {}           # the beast's config (setup)
HITS = {}        # full clip name -> its blow as a fraction of its length (BeastKits' hit), printed by --hits
ATTACKS = []     # the beast's attacks() (one function returning {name: clip})


def setup(**cfg):
    """P: the clip prefix ('animation.<beast>.'); N: the br.Beast; quad: four legs; walk/run: blocks a second; jaw; tails: the tail bones;
    spine: bones head -> tail for the shake wave; paw: the leg that scrapes; old: names this generator replaces (the old generic set)."""
    C.update(cfg)
    C.setdefault('quad', any(l.end == 'fore' for l in cfg['N'].legs))
    C.setdefault('paw', 'rf' if C['quad'] else 'rh')
    C.setdefault('ears', ())
    C.setdefault('old', [])


def N():
    return C['N']


# ------------------------------------------------------------------------------------------------------------------------ helpers

def snap(*poses):
    out = [(0, 0)]
    for a, b, v in poses:
        out += [(a, v), (b, v)]
    return out


def pp(L, *poses, tail=0.2):
    """Pose to pose: (t, {control: value}[, snap]) -> beats; a snapped pose holds the one before until 0.05 s before it."""
    ctl = {}
    for p in poses:
        for k, v in p[1].items():
            ctl.setdefault(k, []).append((p[0], v, len(p) > 2 and p[2]))
    out = {}
    for k, pts in ctl.items():
        beats = [(0, 0)]
        for t, v, sn in pts:
            if sn:
                beats.append((max(beats[-1][0] + 0.01, t - 0.05), beats[-1][1]))
            beats.append((t, v))
        if beats[-1][0] < L - tail:
            beats.append((L - tail, 0))
        beats.append((L, 0))
        out[k] = B(*sorted({t: v for t, v in beats}.items()))
    return out


def shake(t0, t1, amp, period=0.08):
    return [(t0 + k * period, amp if k % 2 else -amp) for k in range(int((t1 - t0) / period))] + [(t1, 0)]


def step(leg, t, up=8, dz=-10, dur=0.22, back=0.0):
    """One quick step of a paw during a blow: lifted `up`, set down `dz` forward (- is forward), stepping back home at `back`."""
    back = back or t + 0.45
    y = [(t - dur, 0), (t - dur * 0.5, up), (t, 0), (back + 0.05, 0), (back + 0.15, up * 0.6), (back + 0.3, 0)]
    z = [(t - dur, 0), (t, dz), (back, dz), (back + 0.3, 0)]
    return {leg + '_y': y, leg + '_z': z}


def merge(*parts):
    out = {}
    for p in parts:
        for k, v in p.items():
            out.setdefault(k, []).extend(v)
    return {k: sorted({t: x for t, x in v}.items()) for k, v in out.items()}


def mk(a, name, L, H, beats):
    a[name] = br.act(N(), L, beats)
    HITS[C['P'] + name] = H / L
    return a[name]


def jaw(c, t, v):
    if C.get('jaw'):
        c.add(C['jaw'], 'rotation', t, 0, v)


def ears(c, t, ax, v):
    for i, e in enumerate(C['ears']):
        c.add(e, 'rotation', t, ax, v * (1 if i % 2 == 0 else -1) if ax == 2 else v)


def feet(**kw):
    """Paw offsets for br.stand: only the legs this beast has."""
    names = {l.name for l in N().legs}
    return {k: v for k, v in kw.items() if k in names}


def hind():
    return [l.name for l in N().legs if l.end == 'hind']


# ------------------------------------------------------------------------------------------------------------------------ movement

def movement():
    n, W, R, q = N(), C['walk'], C['run'], C['quad']
    WS = C.get('walk_seq') or ({'lh': 0.0, 'lf': 0.25, 'rh': 0.5, 'rf': 0.75} if q else {'lh': 0.0, 'rh': 0.5})
    TS = C.get('trot_seq') or ({'lh': 0.0, 'rf': 0.0, 'rh': 0.5, 'lf': 0.5} if q else {'lh': 0.0, 'rh': 0.5})
    RS = C.get('run_seq') or ({'lh': 0.0, 'rh': 0.1, 'rf': 0.45, 'lf': 0.55} if q else {'lh': 0.0, 'rh': 0.5})
    C['_seq'] = (WS, TS, RS)
    g = C.get('gait', {})
    m = {}
    m['walk'] = br.gait(n, g.get('walk_len', 1.4), W, 0.66, 8, WS, drop=2, bob=1.0, roll=3, head_low=-4, tail_amp=4, tail_lift=4, spine=4)
    m['g_prowl'] = br.gait(n, g.get('walk_len', 1.4) * 1.4, W * 0.6, 0.72, 5, WS, drop=2.5, bob=0.6, roll=2, head_low=14, tail_amp=2, tail_lift=-3, spine=5)
    m['g_trot'] = br.gait(n, 0.8, W * 1.9, 0.52, 9, TS, drop=2, lean=2, bob=1.4, roll=3, head_low=4, tail_amp=3, tail_lift=5, spine=3)
    if q:
        m['g_gallop'] = br.gait(n, 0.6, (W + R) / 2, 0.42, 11, RS, drop=2, lean=4, bob=2.0, roll=2, head_low=8, tail_amp=2, tail_lift=7, flex=10, spine=2)
    m['run'] = br.gait(n, g.get('run_len', 0.5 if q else 0.7), R, 0.34 if q else 0.4, 12, RS, drop=2 if q else 1, lean=6, bob=2.2 if q else 1.4, roll=2, head_low=10, tail_amp=2,
                       tail_lift=8, flex=14 if q else 0, fore_duty=0.8)
    m['g_back'] = br.gait(n, 1.6, W * 0.7, 0.66, 7, WS, back=True, drop=2, lean=-2, head_low=8, tail_amp=4, tail_lift=3)
    for name, d in (('g_strafe_l', -1), ('g_strafe_r', 1)):
        def ex(c, t, p, d=d):
            for k, b in enumerate(n.neck):
                c.add(b, 'rotation', t, 1, (-16 if k == 0 else -10) * d)
            if n.tail:
                c.add(n.tail[0], 'rotation', t, 1, 8 * d)
        m[name] = br.gait(n, 1.4, 0.4, 0.62, 8, TS, drop=2, bob=1.2, roll=4, head_low=8, tail_amp=6, tail_lift=3, extra=ex)
    for name, d in (('g_turn_l', -1), ('g_turn_r', 1)):
        def ex(c, t, p, d=d):
            if n.chest:
                c.add(n.chest, 'rotation', t, 1, 10 * d)
            for k, b in enumerate(n.neck):
                c.add(b, 'rotation', t, 1, (16 if k == 0 else 10) * d)
            if n.tail:
                c.add(n.tail[0], 'rotation', t, 1, -10 * d)
        m[name] = br.gait(n, 1.3, 0.5, 0.6, 7, TS, drop=2, bob=0.8, roll=2, tail_amp=6, extra=ex)
    for name, d in (('g_circle_l', -1), ('g_circle_r', 1)):
        def ex(c, t, p, d=d):
            for k, b in enumerate(n.neck):
                c.add(b, 'rotation', t, 1, (-24 if k == 0 else -12) * d)
            if n.tail:
                c.add(n.tail[0], 'rotation', t, 1, 12 * d)
        m[name] = br.gait(n, 1.5, W, 0.64, 7, WS, drop=2.5, bob=0.8, roll=3, head_low=10, tail_amp=6, tail_lift=6, extra=ex)
    m['g_wade'] = br.gait(n, 2.0, W * 0.7, 0.66, 14, WS, drop=0, lean=-3, head_low=-8, tail_amp=6, tail_lift=12)

    def charge_lean(c, t, p):   # the charge's run: head low and level, the chest leading
        if n.chest:
            c.add(n.chest, 'rotation', t, 0, 6)
        if n.neck:
            c.add(n.neck[0], 'rotation', t, 0, 12)
    m['charge_run'] = br.gait(n, g.get('run_len', 0.5 if q else 0.7), R, 0.34 if q else 0.4, 11, RS, drop=2.5, lean=8, bob=2.0, roll=3, head_low=14,
                              tail_amp=2, tail_lift=10, flex=12 if q else 0, fore_duty=0.8, extra=charge_lean)
    return m


# ------------------------------------------------------------------------------------------------------------------------ idles

def spine_wave():
    n = N()
    s = ([n.head] if n.head else []) + list(reversed(n.neck)) + [b for b in (n.chest, n.hips, n.pelvis) if b] + list(n.tail)
    return s


def idle_calm(c, t, p):
    n = N()
    shift = ease_keys([(0, 0), (2, 0.5), (4, 0.5), (5.5, -0.4), (7.5, -0.4), (8, 0)], t)
    yaw = ease_keys([(0, 0), (1.5, 20), (3.5, 20), (5, -16), (7, -16), (8, 0)], t)
    b_ = br.stand(n, c, t, crouch=0.5, shift=shift, bend=0.35 * yaw, arch=-2)
    br.look(n, c, t, yaw, 6 + 1.5 * b_)
    br.tail_sway(n, c, t, 4.0, rate=0.15, lift=4)
    jaw(c, t, 1 + max(0, b_))


def idle_look(c, t, p):
    n = N()
    yaw = ease_keys([(0, 0), (0.6, 40), (2.0, 40), (2.5, 0), (4.6, 0), (5.2, -42), (6.6, -42), (7.2, 0)], t)
    br.stand(n, c, t, crouch=ease_keys([(0, 0.5), (2.4, 0.5), (2.8, -0.5), (4.6, -0.5), (5, 0.5)], t), bend=0.45 * yaw, arch=-3)
    pitch = ease_keys([(0, 0), (0.6, 6), (2.2, 4), (2.8, 24), (4.4, 24), (5.2, 0), (6.6, -12), (7.2, 0)], t)
    br.look(n, c, t, yaw, pitch, roll=-yaw * 0.2)
    br.tail_sway(n, c, t, 4, lift=5)


def idle_sniff(c, t, p):
    n = N()
    down = ease_keys([(0, 0), (1.2, 1), (4.8, 1), (6, 0)], t)
    br.stand(n, c, t, crouch=2 * down, lean=5 * down, arch=8 * down, bend=10 * math.sin(2 * math.pi * 0.3 * t) * down,
             feet=feet(rf=(0, -5 * down)))
    sw = 14 * math.sin(2 * math.pi * 0.3 * t) * (1 if 1.4 < t < 4.6 else 0)
    br.look(n, c, t, sw, -26 * down + 3 * math.sin(2 * math.pi * 3 * t) * down)
    jaw(c, t, 3 * max(0, math.sin(2 * math.pi * 3 * t)) * down)
    br.tail_sway(n, c, t, 5, rate=0.3, lift=6 * down)


def idle_shake(c, t, p):
    """A dog's shake: legs planted wide, a wave running from its nose to its tail tip."""
    n = N()
    br.stand(n, c, t, crouch=1 + 1.5 * ease_keys([(0, 0), (0.6, 1), (2.6, 1), (3.0, 0)], t), feet=feet(lf=(0, 0, 3), rf=(0, 0, 3)))
    for k, b in enumerate(spine_wave()):
        lag = 0.045 * k
        env = ease_keys([(0, 0), (0.7 + lag, 0), (0.9 + lag, 1), (2.0 + lag, 1), (2.4 + lag, 0)], t)
        c.add(b, 'rotation', t, 2, (16 if k < 3 else 9 if k < 6 else 14) * math.sin(2 * math.pi * 4.2 * (t - lag)) * env)
        c.add(b, 'rotation', t, 1, (6 if k < 6 else 12) * math.sin(2 * math.pi * 4.2 * (t - lag) + 1.2) * env)
    env = ease_keys([(0, 0), (0.7, 0), (0.9, 1), (2.0, 1), (2.4, 0)], t)
    br.look(n, c, t, 0, -4)
    jaw(c, t, 8 * env)


def idle_growl(c, t, p):        # fight: low, the back humped, head low, a rumbling snarl, tail stiff
    n = N()
    b_ = br.stand(n, c, t, crouch=2.5, breathe=2, rate=2, lean=4, arch=12)
    br.look(n, c, t, 4 * math.sin(2 * math.pi * 0.3 * t), -14 + 2 * b_)
    jaw(c, t, 12 + 4 * math.sin(2 * math.pi * 7 * t) * ease_keys([(0, 0), (0.6, 1), (2.6, 1), (3.0, 0), (3.4, 0)], t))
    br.tail_sway(n, c, t, 3, rate=0.5, lift=10)


def idle_scrape(c, t, p):       # fight: head low, it rakes the ground back with a paw (a fore paw, or a hind foot on a biped), twice, like a bull
    n = N()
    paw = C['paw']
    lift = ease_keys([(0, 0), (0.4, 0), (0.6, 1), (1.0, 1), (1.3, 0), (1.6, 0), (1.8, 1), (2.2, 1), (2.5, 0)], t)
    drag = ease_keys([(0, 0), (0.6, -12), (1.0, -12), (1.3, 9), (1.8, -12), (2.2, -12), (2.5, 9), (3.0, 0)], t)
    br.stand(n, c, t, crouch=2, shift=(-0.6 if paw.startswith('r') else 0.6) * lift, lean=4, arch=8, bend=6 * lift,
             feet={paw: (10 * lift, drag, 2 * lift)})
    br.look(n, c, t, 8 * lift, -16, roll=-6 * lift)
    jaw(c, t, 14 + 8 * lift)
    br.tail_sway(n, c, t, 5, rate=0.5, lift=10)


def idle_lash(c, t, p):         # fight: the tail lashing in big travelling waves, the spine answering
    n = N()
    br.stand(n, c, t, crouch=2, breathe=1.5, rate=1.6, bend=-10 * math.sin(2 * math.pi * 0.9 * t), arch=5)
    for i, b in enumerate(n.tail):
        c.add(b, 'rotation', t, 1, 10 * (1 + 0.35 * i) * math.sin(2 * math.pi * 0.9 * t - i * 0.55))
        c.add(b, 'rotation', t, 0, 8 if i == 0 else 3)
    if n.chest:
        c.add(n.chest, 'rotation', t, 1, -5 * math.sin(2 * math.pi * 0.9 * t))
    br.look(n, c, t, 5 * math.sin(2 * math.pi * 0.9 * t), -8)
    jaw(c, t, 6)


def idles():
    n = N()
    out = {'idle': br.idle(n, 8.0, idle_calm), 'g_idle_look': br.idle(n, 7.6, idle_look), 'g_idle_sniff': br.idle(n, 6.4, idle_sniff),
           'g_idle_shake': br.idle(n, 3.4, idle_shake), 'g_idle_breathe': br.idle(n, 3.4, idle_growl), 'g_idle_paw': br.idle(n, 3.2, idle_scrape),
           'g_idle_lash': br.idle(n, 3.4, idle_lash)}

    def listen(c, t, p):    # a sound far off: it freezes, head cocked one way then the other
        s = ease_keys([(0, 0), (0.3, 1), (3.0, 1), (3.6, 0)], t)
        br.stand(n, c, t, crouch=-0.5 * s, breathe=0.3, arch=-5 * s)
        br.look(n, c, t, ease_keys([(0, 0), (0.3, 26), (1.5, 26), (1.8, -24), (3.0, -24), (3.6, 0)], t), 8 * s, roll=16 * s)
        br.tail_sway(n, c, t, 2, lift=6)

    def yawn(c, t, p):
        s = ease_keys([(0, 0), (0.8, 1), (2.2, 1), (2.8, 0)], t)
        br.stand(n, c, t, crouch=1, arch=-5 * s)
        br.look(n, c, t, 0, 22 * s)
        jaw(c, t, 60 * s)
        if n.head:
            c.add(n.head, 'rotation', t, 2, 8 * s)
        br.tail_sway(n, c, t, 4, lift=4)

    def sway(c, t, p):      # fight: side to side, eyes locked, weight shifting
        sw = math.sin(2 * math.pi * 0.5 * t)
        br.stand(n, c, t, crouch=2.5, shift=0.8 * sw, breathe=1.8, rate=1.8, bend=12 * sw, arch=6,
                 feet=feet(lf=(3 * max(0, -sw), 0), rf=(3 * max(0, sw), 0)))
        br.look(n, c, t, -12 * sw, -8)
        jaw(c, t, 10)
        br.tail_sway(n, c, t, 8, rate=0.5, lift=10)

    def snarl(c, t, p):     # fight: head thrust out, jaws wide, a rattling snarl (thrust OUT, not down: PITFALLS P3)
        h = ease_keys([(0, 0), (0.4, 1), (2.4, 1), (2.9, 0)], t)
        br.stand(n, c, t, crouch=2 * h, lean=3 * h, arch=12 * h, bend=8 * h)
        jaw(c, t, 40 * h + 4 * math.sin(2 * math.pi * 9 * t) * h)
        br.look(n, c, t, 0, -6 * h)
        br.tail_sway(n, c, t, 3, rate=0.8, lift=14 * h)

    out.update({'g_idle_listen': br.idle(n, 4.0, listen), 'g_idle_yawn': br.idle(n, 3.2, yawn), 'g_idle_rain': br.idle(n, 3.4, idle_shake),
                'g_idle_sway': br.idle(n, 4.0, sway), 'g_idle_hiss': br.idle(n, 3.0, snarl)})
    if C['quad']:
        def stretch(c, t, p):   # the play bow: fore paws reach out, chest low, haunches high, a yawn
            s = ease_keys([(0, 0), (1.0, 1), (3.0, 1), (3.8, 0)], t)
            br.stand(n, c, t, crouch=0, lean=6 * s, arch=-10 * s, feet=feet(lf=(0, -10 * s), rf=(0, -10 * s)))
            if n.chest:
                c.add(n.chest, 'rotation', t, 0, 8 * s)
            br.look(n, c, t, 0, 8 * s + 18 * ease_keys([(0, 0), (1.6, 0), (2.2, 1), (2.8, 0)], t))
            jaw(c, t, 50 * ease_keys([(0, 0), (1.5, 0), (2.0, 1), (2.6, 1), (3.0, 0)], t))
            br.tail_sway(n, c, t, 6, rate=0.5, lift=12 * s)
        out['g_idle_stretch'] = br.idle(n, 5.0, stretch)
    return out


# ------------------------------------------------------------------------------------------------------------------------ the world, reactions, the Hunt

def environment():
    n, q = N(), C['quad']
    f = {'crouch': B((0, -2)), 'lean': B((0, -6), (0.5, -9), (1, -6)), 'lh_z': B((0, 6)), 'rh_z': B((0, 6)), 'tailp': B((0, 18), (0.5, 24), (1, 18)),
         'neck': B((0, -10)), 'jaw': B((0, 20)), 'arch': B((0, -10), (0.5, -14), (1, -10))}
    if q:
        f.update({'lf_y': B((0, 8)), 'rf_y': B((0, 8)), 'lf_z': B((0, -10)), 'rf_z': B((0, -10))})
    return {'g_fall': br.act(n, 1.0, f, loop=True),
            'g_land': br.act(n, 0.9, {'crouch': B((0, 0), (0.08, 9), (0.35, 4), (0.8, 0)), 'lean': B((0, 0), (0.08, 6), (0.8, 0)),
                                      'arch': B((0, 0), (0.08, 12), (0.4, 4), (0.8, 0)),
                                      'neck': B((0, 0), (0.08, 16), (0.3, -8), (0.8, 0)), 'tailp': B((0, 0), (0.08, -14), (0.3, 10), (0.8, 0))})}


def flinch(side, L=0.9):
    lat, fwd = {'front': (0, 1), 'left': (1, 0), 'right': (-1, 0), 'rear': (0, -1)}[side]
    return {'bend': B((0, 0), (0.1, -22 * lat), (0.3, -14 * lat), (L - 0.1, 0)), 'curl': B((0, 0), (0.1, -10 * lat), (L - 0.1, 0)),
            'arch': B((0, 0), (0.1, 14 * max(fwd, 0) - 10 * max(-fwd, 0)), (L - 0.1, 0)),
            'hipz': B((0, 0), (0.12, 4 * fwd), (L - 0.1, 0)), 'lean': B((0, 0), (0.1, -9 * fwd), (L - 0.1, 0)),
            'roll': B((0, 0), (0.1, -12 * lat), (L - 0.1, 0)), 'twist': B((0, 0), (0.12, 10 * lat), (L - 0.1, 0)),
            'neck': B((0, 0), (0.08, -22 * max(fwd, 0) + 8 * max(-fwd, 0)), (L - 0.1, 0)), 'yaw': B((0, 0), (0.1, 24 * lat), (L - 0.1, 0)),
            'jaw': B((0, 0), (0.06, 34), (L - 0.1, 0)), 'crouch': B((0, 0), (0.12, 4), (L - 0.1, 0)),
            'tail': B((0, 0), (0.12, -18 * lat + (12 if side == 'rear' else 0)), (L, 0)), 'tailp': B((0, 0), (0.12, 10), (L - 0.1, 0))}


def roar(H, L, rear=1.0):
    """It gathers low, then rears its forequarters and throws its head back, jaws wide, the head trembling."""
    end = H + (L - H) * 0.6
    trem = [(H + k * 0.06, (5 if k % 2 == 0 else -5)) for k in range(int((end - H) / 0.06))]
    out = {'crouch': B((0, 0), (H - 0.6, 5), (H - 0.1, -1), (end, -1), (L - 0.3, 0)),
           'rear': B((0, 0), (H - 0.6, 0), (H - 0.1, (12 if C['quad'] else 6) * rear), (end, (10 if C['quad'] else 5) * rear), (L - 0.3, 0)),
           'arch': B((0, 0), (H - 0.6, 12), (H - 0.1, -14), (end, -12), (L - 0.3, 0)),
           'neck': B((0, 0), (H - 0.6, 26), (H - 0.1, -40 * rear), (end, -36 * rear), (L - 0.3, 0)),
           'head': B((0, 0), (H - 0.6, 8), (H - 0.1, -12 * rear), (end, -10 * rear), (end + 0.3, 6), (L - 0.2, 0)),
           'jaw': B((0, 0), (H - 0.6, 6), (H - 0.05, 60), (end, 56), (end + 0.25, 8), (L - 0.2, 0)), 'hroll': B((0, 0), *trem, (end + 0.05, 0)),
           'tailp': B((0, 0), (H - 0.6, -4), (H, 26), (end, 22), (L - 0.3, 0)),
           'tail': B((0, 0), *[(H + k * 0.4, (14 if k % 2 == 0 else -14)) for k in range(int((end - H) / 0.4))], (end + 0.2, 0))}
    if C['quad']:
        out.update({'lf_y': B((0, 0), (H - 0.45, 0), (H - 0.3, 16), (H - 0.1, 0)), 'rf_y': B((0, 0), (H - 0.4, 0), (H - 0.25, 16), (H - 0.05, 0))})
    return out


def reactions():
    n = N()
    r = {}
    for s in ('front', 'left', 'right', 'rear'):
        r['g_flinch_' + s] = br.act(n, 0.9, flinch(s))
    r['g_flinch'] = r['g_flinch_front']
    r['g_head_toss'] = br.act(n, 1.0, {'neck': B((0, 0), (0.1, -30), (0.4, -10), (0.9, 0)), 'hroll': B((0, 0), (0.4, 0), (0.5, 16), (0.6, -16), (0.7, 0)),
                                       'jaw': B((0, 0), (0.1, 44), (0.9, 0)), 'lean': B((0, 0), (0.1, -7), (0.9, 0)), 'crouch': B((0, 0), (0.15, 3), (0.9, 0))})
    r['g_break_reel'] = br.act(n, 2.0, {'lean': B((0, 0), (0.15, -14), (0.7, -7), (1.1, 8), (1.9, 0)), 'neck': B((0, 0), (0.15, -32), (1.1, 24), (1.9, 0)),
                                        'jaw': B((0, 0), (0.12, 60), (0.8, 40), (1.0, 10), (1.9, 0)), 'hipz': B((0, 0), (0.4, 6), (1.9, 0)),
                                        'arch': B((0, 0), (0.15, -12), (1.1, 14), (1.9, 0)),
                                        'tail': B((0, 0), (0.3, 18), (0.6, -18), (0.9, 10), (1.2, 0)), 'tailp': B((0, 0), (0.2, 18), (1.9, 0)),
                                        'hroll': B((0, 0), (1.2, 0), (1.32, 16), (1.44, -16), (1.56, 0))})
    sway = [(0.15 + k * 0.32, (12 if k % 2 == 0 else -12)) for k in range(7)]
    r['g_stagger'] = br.act(n, 2.6, {'roll': B((0, 0), *sway, (2.45, 0)), 'shift': B((0, 0), *[(t, v / 12 * 0.7) for t, v in sway], (2.45, 0)),
                                     'neck': B((0, 0), (0.2, 22), (2.3, 18), (2.5, 0)), 'jaw': B((0, 0), (0.2, 24), (2.4, 0)),
                                     'yaw': B((0, 0), *[(t + 0.1, -v) for t, v in sway], (2.5, 0)), 'crouch': B((0, 0), (0.2, 4), (2.4, 0)),
                                     'bend': B((0, 0), *[(t + 0.05, v * 0.8) for t, v in sway], (2.5, 0)),
                                     'tail': B((0, 0), *[(t + 0.2, v) for t, v in sway], (2.6, 0))})
    return r


def hunt():
    n, W = N(), C['walk']
    WS, TS, RS = C['_seq'] if '_seq' in C else movement_seqs()
    h = {}
    limps = (('lh', 'g_limp_hind_l'), ('rh', 'g_limp_hind_r')) + ((('lf', 'g_limp_fore_l'), ('rf', 'g_limp_fore_r')) if C['quad'] else ())
    for leg, nm in limps:
        h[nm] = br.gait(n, 1.8, W * 0.8, 0.64, 6, WS, limp=leg, drop=2, head_low=8, roll=5, bob=0.8, tail_amp=5)
    h['g_limp_run'] = br.gait(n, 1.0, W * 1.7, 0.52, 8, TS, limp='rh', drop=2 if C['quad'] else 1, lean=4, head_low=8, roll=5, bob=1.4 if C['quad'] else 1.0, tail_amp=4)
    h['g_limp_heavy'] = br.gait(n, 2.2, W * 0.6, 0.66, 5, WS, limp='rh', drop=2, head_low=14, roll=6, bob=0.8, tail_amp=2, tail_lift=-8)

    def bleed(c, t, p):
        b_ = br.stand(n, c, t, crouch=2.5, shift=-0.7, breathe=2.4, rate=1.8, arch=8, bend=-8)
        br.look(n, c, t, 6 * math.sin(2 * math.pi * 0.2 * t), -18 + 3 * b_)
        jaw(c, t, 12 + 6 * max(0, -b_))
        br.tail_sway(n, c, t, 1.5, rate=0.12, lift=-6)
    h['g_bleed_idle'] = br.idle(n, 4.0, bleed)

    def exhausted(c, t, p):
        b_ = br.stand(n, c, t, crouch=2.5, breathe=3.0, rate=2.6, lean=5, arch=-8)
        br.look(n, c, t, 4 * math.sin(2 * math.pi * 0.15 * t), -24 + 4 * b_)
        jaw(c, t, 24 + 10 * max(0, -b_))
        br.tail_sway(n, c, t, 1.0, rate=0.1, lift=-12)
    h['g_exhausted'] = br.idle(n, 4.4, exhausted)
    h['g_flee_start'] = br.act(n, 1.6, {'neck': B((0, 0), (0.3, -22), (0.8, -16), (1.1, 14)), 'jaw': B((0, 0), (0.3, 50), (0.9, 30), (1.1, 6)),
                                        'yaw': B((0, 0), (1.0, 0), (1.5, 34)), 'twist': B((0, 0), (1.0, 0), (1.5, 18)), 'tail': B((0, 0), (1.0, 0), (1.6, -22)),
                                        'crouch': B((0, 0), (0.9, 4), (1.5, 2)), 'bend': B((0, 0), (1.0, 0), (1.5, 16))})
    h['g_alert'] = br.act(n, 1.6, {'neck': B((0, 0), (0.2, -16), (1.2, -12), (1.5, 0)), 'yaw': B((0, 0), (0.2, 26), (1.2, 22), (1.5, 0)),
                                   'crouch': B((0, 0), (0.2, 3), (1.3, 3), (1.5, 0)), 'arch': B((0, 0), (0.2, 10), (1.3, 10), (1.5, 0)),
                                   'tailp': B((0, 0), (0.3, 12), (1.4, 0))})
    h['g_enrage_roar'] = br.act(n, 3.0, roar(1.1, 3.0))
    h['g_last_stand'] = br.act(n, 3.0, roar(1.1, 3.0, rear=1.4))
    return h


def movement_seqs():
    q = C['quad']
    return (C.get('walk_seq') or ({'lh': 0.0, 'lf': 0.25, 'rh': 0.5, 'rf': 0.75} if q else {'lh': 0.0, 'rh': 0.5}),
            C.get('trot_seq') or ({'lh': 0.0, 'rf': 0.0, 'rh': 0.5, 'lf': 0.5} if q else {'lh': 0.0, 'rh': 0.5}),
            C.get('run_seq') or ({'lh': 0.0, 'rh': 0.1, 'rf': 0.45, 'lf': 0.55} if q else {'lh': 0.0, 'rh': 0.5}))


def hurt2():
    n = N()
    h = {}
    h['g_break_head'] = br.act(n, 2.0, {
        'neck': B((0, 0), (0.1, -36), (0.5, 18), (0.8, -10), (1.8, 0)),
        'hroll': B((0, 0), *[(0.5 + i * 0.08, 18 if i % 2 else -18) for i in range(10)], (1.4, 0)),
        'jaw': B((0, 0), (0.1, 66), (1.0, 20), (1.8, 0)), 'crouch': B((0, 0), (0.2, 5), (1.8, 0)), 'lean': B((0, 0), (0.1, -9), (0.6, 8), (1.8, 0)),
        'arch': B((0, 0), (0.1, -12), (0.6, 12), (1.8, 0))})
    h['g_break_tail_tip'] = br.act(n, 2.8, {   # the tail tip cut: it whirls after the stump, snapping, then roars
        'rootyaw': B((0, 0), (0.2, 0), (0.9, 200), (1.5, 360), (2.6, 360)),
        'yaw': B((0, 0), (0.2, 50), (1.4, 50), (1.8, 0)), 'bend': B((0, 0), (0.2, 22), (1.4, 22), (1.8, 0)),
        'neck': B((0, 0), (0.2, 16), (1.4, 16), (1.8, -24), (2.5, -20), (2.8, 0)),
        'jaw': B((0, 0), (0.4, 50), (0.6, 0), (0.9, 50), (1.1, 0), (1.8, 60), (2.5, 56), (2.8, 0)), 'tail': B((0, 0), (0.2, -36), (1.4, -36), (2.0, 0)),
        'crouch': B((0, 0), (0.2, 4), (1.5, 4), (2.6, 0)), 'lean': B((0, 0), (1.5, 0), (1.8, -10), (2.5, -8), (2.8, 0))})
    trip = {'lean': B((0, 0), (0.2, 7), (0.5, 10), (1.6, 8), (2.2, 0)), 'crouch': B((0, 0), (0.25, 8), (1.6, 8), (2.1, 0)),
            'rootz': B((0, 0), (0.6, -24), (2.2, 0)), 'neck': B((0, 0), (0.3, -24), (0.6, -16), (1.6, -18), (2.2, 0)), 'jaw': B((0, 0), (0.3, 50), (1.6, 20), (2.2, 0)),
            'tailp': B((0, 0), (0.3, 34), (1.0, 18), (2.2, 0)), 'lh_y': B((0, 0), (1.4, 0), (1.6, 6), (1.8, 0)), 'rh_y': B((0, 0), (1.6, 0), (1.8, 6), (2.0, 0))}
    if C['quad']:
        trip.update({'lf_z': B((0, 0), (0.3, -12), (1.6, -12), (2.0, 0)), 'rf_z': B((0, 0), (0.3, -9), (1.6, -9), (2.0, 0))})
    h['g_trip'] = br.act(n, 2.4, trip)
    return h


def world2():
    n = N()
    e = {'g_shake_water': br.idle(n, 3.4, idle_shake)}
    e['g_startle'] = br.act(n, 1.5, {
        'rooty': B((0, 0), (0.05, 0), (0.22, 12), (0.42, 0)), 'rootx': B((0, 0), (0.05, 0), (0.42, -16), (1.4, 0)),
        'rootyaw': B((0, 0), (0.42, 30), (1.4, 0)), 'crouch': B((0, 0), (0.05, -3), (0.42, 8), (1.2, 5), (1.5, 0)),
        'jaw': B((0, 0), (0.42, 50), (1.2, 36), (1.5, 0)), 'tailp': B((0, 0), (0.3, 26), (1.2, 22), (1.5, 0)), 'neck': B((0, 0), (0.42, -10), (1.5, 0)),
        'arch': B((0, 0), (0.1, -8), (0.42, 20), (1.2, 16), (1.5, 0)), 'bend': B((0, 0), (0.42, -18), (1.2, -14), (1.5, 0))})
    e['g_sonic_reel'] = br.act(n, 2.4, {
        'crouch': B((0, 0), (0.12, 6), (1.9, 5), (2.3, 0)), 'neck': B((0, 0), (0.12, 14), (1.9, 12), (2.2, -14), (2.4, 0)),
        'hroll': B((0, 0), *[(0.2 + i * 0.09, 16 if i % 2 else -16) for i in range(18)], (1.9, 0)),
        'jaw': B((0, 0), (0.1, 40), (0.5, 20), (2.0, 10), (2.2, 50), (2.4, 0)), 'arch': B((0, 0), (0.12, 18), (1.9, 14), (2.3, 0))})
    up = [(0, 0), (0.6, 1), (2.8, 1), (3.4, 0)]
    e['g_turf_threat'] = br.act(n, 3.4, {
        'crouch': B(*[(t, 2 * v) for t, v in up]), 'arch': B(*[(t, 18 * v) for t, v in up]), 'bend': B(*[(t, -12 * v) for t, v in up]),
        'yaw': B((0, 0), (0.5, 28), (2.8, 28), (3.3, 0)), 'neck': B(*[(t, 6 * v) for t, v in up]),
        'jaw': B((0, 0), (0.8, 0), (1.0, 40), (2.6, 40), (3.0, 0)), 'tailp': B(*[(t, 30 * v) for t, v in up])})
    e['g_victory'] = br.act(n, 3.2, roar(1.2, 3.2))
    e['g_eat'] = br.act(n, 4.4, {   # it tears at a kill: head down, wrenching back, chewing (the neck pitch capped: PITFALLS P3)
        'crouch': B((0, 0), (0.6, 4), (4.0, 4), (4.4, 0)), 'lean': B((0, 0), (0.6, 7), (4.0, 7), (4.4, 0)),
        'neck': B((0, 0), (0.6, 18), *sum([[(1.0 + i * 0.9, 20), (1.35 + i * 0.9, 4), (1.6 + i * 0.9, 18)] for i in range(3)], []), (4.4, 0)),
        'hroll': B((0, 0), *sum([[(1.35 + i * 0.9, 14 if i % 2 else -14), (1.55 + i * 0.9, 0)] for i in range(3)], [])),
        'jaw': B((0, 0), *[(0.7 + i * 0.12, 30 if i % 2 else 4) for i in range(30)], (4.4, 0)),
        'tail': B((0, 0), (1.0, 14), (2.5, -14), (4.0, 10), (4.4, 0)), 'hipz': B((0, 0), *sum([[(1.35 + i * 0.9, 5), (1.6 + i * 0.9, 0)] for i in range(3)], []))})
    e['g_drink'] = br.act(n, 4.0, {
        'crouch': B((0, 0), (0.6, 4), (3.4, 4), (4.0, 0)), 'lean': B((0, 0), (0.6, 7), (3.4, 7), (4.0, 0)),
        'neck': B((0, 0), (0.6, 20), *[(0.8 + i * 0.14, 24 if i % 2 else 16) for i in range(12)], (2.6, 20), (2.9, 0), (3.2, 20), (3.4, 20), (4.0, 0)),
        'jaw': B((0, 0), *[(0.8 + i * 0.14, 12 if i % 2 else 2) for i in range(12)], (4.0, 0)), 'yaw': B((0, 0), (2.6, 0), (2.9, 30), (3.2, 0))})
    e['g_hot_hop'] = br.act(n, 1.6, {
        'rooty': B((0, 0), (0.1, 0), (0.3, 10), (0.55, 0)), 'rootx': B((0, 0), (0.55, 12), (1.5, 0)), 'crouch': B((0, 0), (0.1, 5), (0.6, 5), (1.4, 0)),
        'jaw': B((0, 0), (0.3, 40), (1.0, 10), (1.6, 0)), 'tailp': B((0, 0), (0.3, 26), (1.4, 0))})
    return e


def hops():
    """Side hops and a back hop (a boxer's footwork: the kits' HOP moves)."""
    a = {}
    for nm, d in (('hop_l', -1), ('hop_r', 1), ('hop_back', 0)):
        L = 1.2
        side = d != 0
        beats = pp(L, (0.18, {'crouch': 6, 'lean': 4 if side else -6, 'bend': -8 * d, 'neck': 8}),
                   (0.42, {'crouch': -2, 'rooty': 10, 'rootx': 16 * d if side else 0, 'rootz': 0 if side else 16, 'roll': 10 * d, 'neck': -6}, True),
                   (0.62, {'crouch': 7, 'rooty': 0, 'rootx': 26 * d if side else 0, 'rootz': 0 if side else 26, 'roll': -4 * d, 'neck': 10}),
                   (0.95, {'crouch': 2, 'rootx': 26 * d if side else 0, 'rootz': 0 if side else 26}))
        beats['tail'] = B((0, 0), (0.42, -20 * d), (0.7, 12 * d), (L, 0))
        beats['rootx'] = B((0, 0), (0.18, 0), (0.42, 16 * d), (0.62, 26 * d), (L, 26 * d)) if side else B((0, 0), (L, 0))
        beats['rootz'] = B((0, 0), (0.18, 0), (0.42, 16), (0.62, 26), (L, 26)) if not side else B((0, 0), (L, 0))
        a[nm] = br.act(N(), L, beats)
        HITS[C['P'] + nm] = 0.3 / L
    return a


def attacks():
    out = {}
    for fn in ATTACKS:
        out.update(fn())
    out.update(hops())
    return out


GROUPS = ['movement', 'idles', 'environment', 'reactions', 'hunt', 'hurt2', 'world2', 'attacks']


def _group(name):
    HITS.clear()
    if name in ('hunt',):
        C['_seq'] = movement_seqs()
    return globals()[name](), dict(HITS)


def build(groups=GROUPS, parallel=True):
    clips = {}
    if parallel:
        from concurrent.futures import ProcessPoolExecutor
        with ProcessPoolExecutor() as ex:
            for out, hits in ex.map(_group, groups):
                clips.update(out)
                HITS.update(hits)
    else:
        for g in groups:
            out, hits = _group(g)
            clips.update(out)
            HITS.update(hits)
    return {C['P'] + k: v for k, v in clips.items()}


def main(geo, anim):
    P = C['P']
    clips = build()
    known = set(N().bones)
    for c in clips.values():   # only bones the model has (a helper written for another body plan keys nothing that is not there)
        if isinstance(c, br.Clip):
            for b in [b for b in c.bones if b not in known]:
                del c.bones[b]
    if '--hits' in sys.argv:
        for k, v in sorted(HITS.items()):
            print('%-40s L=%.2f hit=%.3f' % (k, clips[k].length, v))
        return
    if '--names' in sys.argv:
        print(' '.join(k[len(P):] for k in clips))
        return
    br.check(N(), clips, [P + n for n in ('walk', 'g_trot', 'g_gallop', 'run', 'g_prowl', 'g_circle_l', 'g_limp_heavy') if P + n in clips])
    if '--check' in sys.argv:
        return
    data = json.load(open(anim))
    for k in [k for k in data['animations'] if k[len(P):] in C['old'] or k[len(P):].startswith('zz_')]:
        del data['animations'][k]
    json.dump(data, open(anim, 'w'), separators=(',', ':'))
    n = br.write(anim, clips, keep_names=[])   # ours never take a mod clip's name (the originals come back in the chain)
    print('wrote %d clips to %s' % (n, anim))


OLD_GENERIC = ['g_claw_l', 'g_claw_r', 'g_bite_low', 'g_headbutt', 'g_kick_l', 'g_kick_r', 'g_tail_l', 'g_tail_r', 'g_hip_l', 'g_hip_r', 'g_stomp',
               'g_rear_slam', 'g_spin', 'g_pounce', 'g_hop_l', 'g_hop_r', 'g_flip_slam', 'g_double_slam', 'g_tail_slam', 'g_lunge_bite', 'g_claw_combo',
               'g_hop_slam', 'g_death', 'death', 'g_knockdown', 'g_down_struggle', 'g_get_up', 'g_sleep', 'g_rest_down', 'g_wake', 'g_idle_sit', 'g_idle_howl',
               'g_idle_coil', 'g_break_back', 'g_idle_stretch']   # the old generic set (tools/gen_beast_anims.py, hunt_anims.py); the down/sleep sets come back from the chain
