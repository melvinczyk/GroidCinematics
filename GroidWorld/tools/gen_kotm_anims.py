#!/usr/bin/env python3
"""The KOTM mobs' animation files: the original mods' animations smoothed, plus the new ones written here (attacks for the combat brain, living walks).

    python3 tools/gen_kotm_anims.py                 # every mob; first run saves the originals to tools/data/kotm_original/ (never overwritten), later runs read those
    python3 tools/gen_kotm_anims.py kc/gumpzilla    # one

Smoothing: the originals' keyframed channels were linear between keys (a jolt at every key) or eased with bounce, elastic and back curves (shudder). Each
keyframed channel is read as a Catmull-Rom curve through its keys (explicit eases kept, bounce/elastic/back/step swapped for a sine ease), sampled at
20 Hz and written back as plain keys (tools/gen_mech_anims.py's baking). Channels written in Molang (math.cos(query.anim_time ...)) are smooth already
and kept as written.

New animations come from templates over bone roles (ROLES: which bone is each mob's body, chest, head, jaw, arms, legs, knees, tail): walk and run cycles
that move the whole body (hips rolling and twisting, chest counter-turning, arms swinging, knees bending, head steadied, tail following), and the attack
poses k_slam, k_swipe, k_breath, k_stomp, k_leap, k_cast, k_spin, k_lunge. Rotations are in the file's (Bedrock) sense: -x swings a hanging limb forward
or raises an arm, +x tips a forward part (head, jaw) down, z rolls. Check them with tools/bb_kotm.py strip/sheet.
"""
import gzip
import json
import math
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from gen_mech_anims import _clean, _ease, bake, STEP  # noqa: E402

RES = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics', 'animations', 'kotm')
ORIG = os.path.join(HERE, 'data', 'kotm_original')

# role -> bone (or list for chains); S: the model's size (pixels of its standing height / 32), scales positions; ARMS/LEGS amplitudes; quad: four legs
ROLES = {
    'kc/gumpzilla': dict(root='grumps', body='body', chest='upper_body', neck='neck', head='head', jaw='lower_jaw', armL='left_arm', armR='right_arm',
                         legL='left_leg', legR='right_leg', kneeL='left_knee', kneeR='right_knee', tail=['tail', 'tail2', 'tail3', 'tail4'], S=2.2, biped=True),
    'kc/vissiyah': dict(root='root', body='lower_body', chest='upper_body', neck='neck', head='head', jaw='jaw', armL='left_arm', armR='right_arm',
                        legL='left_leg', legR='right_leg', tail=['tail', 'tail_2', 'tail_3', 'tail_4', 'tail_5'], wingL='left_wing', wingR='right_wing', S=2.6, biped=True),
    'grug/grugantuar': dict(root='root', chest='upper_body', head='head', armL='left_arm', armR='right_arm', foreL='left_middle_arm', foreR='right_middle_arm',
                            legL='left_leg', legR='right_leg', S=2.0, biped=True),
    'kc/oxuwar': dict(root='oxuar', body='tower_torso', chest='upper_torso', head='head', jaw='jaw', armL='left_arm', armR='right_arm', foreL='left_elbow',
                      foreR='right_elbow', legL='left_leg', legR='right_leg', kneeL='left_knee', kneeR='right_knee', S=1.4, biped=True),
    'kc/kinghog': dict(root='king_hog', chest='body', head='head', armL='left_arm', armR='right_arm', legL='left_leg', legR='right_leg', S=1.8, biped=True),
    'sharp/thedragan': dict(root='dragan', body='lower_body', chest='upper_body', neck='neck', head='head', jaw='jaw', armL='left_arm', armR='right_arm',
                            arm2L='left_arm2', arm2R='right_arm2', legL='left_leg', legR='right_leg', kneeL='lower_left_leg', kneeR='lower_right_leg',
                            tail=['tail', 'tail2', 'tail3', 'tail_tip'], wingL='left_wing', wingR='right_wing', S=1.8, biped=True),
    'earth/anglopine': dict(root='root', body='body', head='head', jaw='jaw', armL='left_arm', armR='right_arm', legL='left_leg', legR='right_leg',
                            tail=['tail', 'lower_tail'], S=1.6, biped=True),
    'earth/titanosalmon': dict(root='salmon', body='body', neck='neck', head='head', jaw='jaw', armL='left_arm', armR='right_arm', legL='left_leg',
                               legR='right_leg', tail=['tail', 'tail2', 'tail3', 'tail4'], S=2.4, biped=True),
    'kc/nostarioncompletecherry': dict(root='Nostarion', body='Torso', chest='upper_Body', neck='neck', head='head', jaw='Bottom', armL='left_leg', armR='right_leg',
                                       foreL='left_knee', foreR='right_knee', legL='back_left_leg', legR='back_right_leg', tail=['tail'], S=2.0, biped=False),
    'kc/anguirus_fish': dict(root='root', body='body', chest='chest', head='head', jaw='mouth', armL='left_leg', armR='right_leg', legL='left_leg3', legR='right_leg3',
                             tail=['tail', 'tail_2'], S=1.6, biped=False),
    'kc/fish_nectra': dict(root='root', body='body', head='head', chest='thorax', tail=['stinger'], wingL='left_wing', wingR='right_wing', armL='l_leg_1', armR='r_leg_1', S=1.6, flier=True),
    'sharp/nectra': dict(root='root', body='body', head='head', chest='thorax', tail=['stinger'], wingL='left_wing', wingR='right_wing', armL='l_leg_1', armR='r_leg_1', S=1.6, flier=True),
    'kc/lucimus': dict(root='lucimus', body='Body', chest='upperhalf', neck='neck', head='head', jaw='Jaw', armL='Larm', armR='Rarm', wingL='Left', wingR='Right',
                       tail=['neck4', 'neck5'], S=3.0, flier=True),
    'kom/caligan': dict(root='caligan', S=2.0, append=True),
    'kom/edit_skewdan': dict(root='skewdan', S=1.4, append=True),
    'kom/titanoserpant': dict(root='titanoserpant', S=1.2, append=True),     # its own clips and its gait (g_*) are kept as they are: only the new poses are added
    'kc/vissiyah_one': dict(root='phase_one', body='body', neck='neck', head='head', armL='left_arm', armR='right_arm', legL='left_leg', legR='right_leg', tail=['tail'], S=0.8, biped=True),
    'kc/vissiyah_two': dict(root='phase_two', body='body', neck='neck', head='head', armL='left_arm', armR='right_arm', legL='left_leg', legR='right_leg', tail=['tail'], S=1.2, biped=False),
    'kc/vissiyah_three': dict(root='des_three', body='body', head='head', jaw='jaw', wingL='l_wing', wingR='r_wing', tail=['tail', 'tail_two', 'tail_three', 'tail_four'], S=1.4, flier=True),
}

# which new animations each mob gets (name: template(args)); lengths in seconds, tied to the attack's busy time in Java
PLAN = {
    'kc/gumpzilla': ['k_stomp', 'k_sow', 'walk', 'run', 'k_tail_l', 'k_tail_r', 'k_tongue', 'k_stagger', 'k_rake', 'k_bite', 'k_belly'],   # docs/KOTM_OVERHAUL.md: only its own poses
    'kc/vissiyah': ['k_stomp', 'k_snatch', 'walk', 'run', 'k_breath:4.6', 'k_slam', 'k_spines', 'k_recall', 'k_mend', 'k_broken', 'k_strafe', 'k_pounce', 'k_claws', 'k_wingslam', 'k_impale', 'k_vtail_r', 'k_vtail_l'],   # docs/KOTM_OVERHAUL.md: her own poses; the slam is her landing
    'grug/grugantuar': ['k_stomp', 'k_rails:4.0', 'k_mortar:2.4', 'walk', 'run', 'k_piston', 'k_vent', 'k_siege', 'k_siege_fire', 'k_shoulder'],   # docs/KOTM_OVERHAUL.md: only its own poses
    'kc/oxuwar': ['k_stomp', 'k_hook', 'walk', 'run', 'k_fist_r', 'k_fist_l', 'k_hover', 'k_eject', 'k_slam', 'k_lunge', 'k_cross', 'k_jetpunch'],   # docs/KOTM_OVERHAUL.md: its own poses; the slam is its landing, the lunge its dash
    'kc/kinghog': ['k_club', 'k_grab', 'k_beat', 'k_throw', 'walk', 'run', 'k_slam', 'k_swipe', 'k_stomp', 'k_leap', 'k_cast:2.5', 'k_lunge'],
    'sharp/thedragan': ['k_stomp', 'k_guillotine', 'walk', 'run', 'k_upper', 'k_lower', 'k_saw_throw', 'k_saber_throw', 'k_parry', 'k_winded', 'k_catch', 'k_dash'],   # docs/KOTM_OVERHAUL.md: only its own poses
    'earth/anglopine': ['k_stomp', 'walk', 'run', 'k_onback', 'k_lure', 'k_burrow', 'k_emerge', 'k_bristle'],   # docs/KOTM_OVERHAUL.md: only its own poses
    'earth/titanosalmon': ['walk', 'run', 'k_stomp', 'k_tailslap', 'k_dive', 'k_breach', 'k_strand', 'k_spawn', 'k_snap'],   # docs/KOTM_OVERHAUL.md: its own poses; the stomp calls its geysers
    'kc/nostarioncompletecherry': ['k_stomp', 'k_rear', 'run', 'k_antler', 'k_plant', 'k_snare', 'k_reel'],   # docs/KOTM_OVERHAUL.md: only its own poses
    'kc/anguirus_fish': ['k_stomp', 'k_heave', 'run', 'k_sniff', 'k_spoil', 'k_under', 'k_surface', 'k_tipped', 'k_backspines'],   # docs/KOTM_OVERHAUL.md: only its own poses
    'kc/fish_nectra': ['k_sigil', 'k_mirror', 'k_stingdive', 'k_pin'],   # docs/KOTM_OVERHAUL.md: the hexer's own poses
    'sharp/nectra': ['k_build', 'k_command', 'k_seal', 'k_stingdive', 'k_jab'],   # docs/KOTM_OVERHAUL.md: the queen's own poses
    'kc/lucimus': ['k_orrery', 'k_seize', 'k_divebite'],   # docs/KOTM_OVERHAUL.md: only its own poses
    'kom/caligan': ['k_sawlunge', 'k_sawthrow', 'k_sawsweep'],
    'kom/edit_skewdan': ['k_stail_r', 'k_stail_l', 'k_wgrab'],
    'kom/titanoserpant': ['k_lungebite', 'k_coil', 'k_tlash_r', 'k_tlash_l'],
    'kc/vissiyah_one': ['walk', 'k_lunge'],
    'kc/vissiyah_two': ['k_lunge', 'k_cast:2.0'],
    'kc/vissiyah_three': ['k_dive', 'k_breath:2.5'],
}


# ---- reading the originals ---------------------------------------------------------------------------------------------------------

MOLANG = re.compile(r'[a-z_]+\.')


def molang(expr, t):
    """A Molang number at anim_time t (math.* in degrees as Bedrock has them)."""
    if not isinstance(expr, str):
        return expr
    e = expr.replace('query.anim_time', '(%r)' % t).replace('q.anim_time', '(%r)' % t)
    env = {'math': type('M', (), {'cos': staticmethod(lambda d: math.cos(math.radians(d))), 'sin': staticmethod(lambda d: math.sin(math.radians(d))),
                                   'abs': staticmethod(abs), 'clamp': staticmethod(lambda v, a, b: max(a, min(b, v))), 'pow': staticmethod(pow),
                                   'sqrt': staticmethod(math.sqrt), 'pi': math.pi, 'lerp': staticmethod(lambda a, b, k: a + (b - a) * k),
                                   'floor': staticmethod(math.floor), 'round': staticmethod(round), 'min': staticmethod(min), 'max': staticmethod(max),
                                   'random': staticmethod(lambda a, b: (a + b) / 2), 'mod': staticmethod(lambda a, b: a % b)})}
    try:
        return float(eval(e, {'__builtins__': {}}, env))
    except Exception:
        return 0.0


def is_molang(chan):
    return 'query.' in json.dumps(chan) or 'q.anim_time' in json.dumps(chan) or 'math.' in json.dumps(chan)


def keys_of(chan):
    """[(t, vec, easing)] of a keyframed channel; a single vector is a key at 0."""
    if isinstance(chan, list):
        return [(0.0, [molang(x, 0) for x in chan], None)]
    if 'vector' in chan:
        return [(0.0, [molang(x, 0) for x in chan['vector']], chan.get('easing'))]
    out = []
    for t, k in chan.items():
        if t in ('lerp_mode', 'easing'):
            continue
        if isinstance(k, dict):
            vec = k.get('vector') or k.get('post') or k.get('pre')
            ease = k.get('easing')
            if k.get('lerp_mode') == 'catmullrom':
                ease = 'catmullrom'
        else:
            vec, ease = k, None
        if isinstance(vec, list):
            out.append((float(t), [molang(x, float(t)) for x in vec], ease))
    return sorted(out, key=lambda a: a[0])


class Smooth:
    """A keyframed channel as a curve: a monotone cubic (Fritsch-Carlson) through the keys where the segment was linear, so motion flows through each key
    without the jolt of a corner and never overshoots a key; the key's own ease where it named one (bounce, elastic, back, step become a sine ease)."""

    def __init__(self, keys):
        self.k = keys
        n = len(keys)
        self.m = [[0.0] * 3 for _ in range(n)]
        for j in range(3):
            d = [(keys[i + 1][1][j] - keys[i][1][j]) / max(1e-6, keys[i + 1][0] - keys[i][0]) for i in range(n - 1)]
            for i in range(n):
                if i == 0 or i == n - 1:
                    self.m[i][j] = 0.0                       # rest at the ends of the curve
                elif d[i - 1] * d[i] <= 0:
                    self.m[i][j] = 0.0                       # a turning point: hold it
                else:
                    h0, h1 = keys[i][0] - keys[i - 1][0], keys[i + 1][0] - keys[i][0]
                    w1, w2 = 2 * h1 + h0, h1 + 2 * h0
                    self.m[i][j] = (w1 + w2) / (w1 / d[i - 1] + w2 / d[i])   # weighted harmonic mean: monotone

    def at(self, t):
        k = self.k
        if len(k) == 1 or t <= k[0][0]:
            return list(k[0][1])
        if t >= k[-1][0]:
            return list(k[-1][1])
        for i in range(1, len(k)):
            if t <= k[i][0]:
                t0, v0, _ = k[i - 1]
                t1, v1, e = k[i]
                h = max(1e-6, t1 - t0)
                u = (t - t0) / h
                e = _clean(e) if e not in (None, 'linear', 'catmullrom') else e
                if e in (None, 'linear', 'catmullrom'):
                    h00, h10, h01, h11 = 2 * u ** 3 - 3 * u * u + 1, u ** 3 - 2 * u * u + u, -2 * u ** 3 + 3 * u * u, u ** 3 - u * u
                    return [h00 * v0[j] + h10 * h * self.m[i - 1][j] + h01 * v1[j] + h11 * h * self.m[i][j] for j in range(3)]
                f = _ease(e, u)
                return [a + (b - a) * f for a, b in zip(v0, v1)]


def smooth_anim(a):
    length = a.get('animation_length')
    loop = a.get('loop') is True
    if length is None:          # poses with no length (a held pose): leave
        return a
    out = {k: v for k, v in a.items() if k != 'bones'}
    bones = {}
    for bone, chans in a.get('bones', {}).items():
        nb = {}
        for ch in ('rotation', 'position', 'scale'):
            c = chans.get(ch)
            if c is None:
                continue
            if is_molang(c):
                nb[ch] = c
                continue
            keys = keys_of(c)
            if len(keys) <= 1 or any(abs(x) > 3600 for _, v, _ in keys for x in v):     # one key, or the original's junk numbers: as written
                nb[ch] = c
                continue
            if ch == 'rotation' and max(abs(a - b) for a, b in zip(keys[0][1], keys[-1][1])) > 90:     # a spin (a full turn or more): steady, as written
                nb[ch] = c
                continue
            baked = bake(Smooth(keys), length, ch, loop)
            if baked:
                nb[ch] = baked
        if nb:
            bones[bone] = nb
    out['bones'] = bones
    return out


# ---- writing new ones ----------------------------------------------------------------------------------------------------------------------

class A:
    """An animation built from functions of time per bone channel, sampled at 20 Hz."""

    def __init__(self, length, loop=False):
        self.length, self.loop, self.ch, self.sc = length, loop, {}, {}

    def scl(self, bone, fn):
        """A scale channel [x, y, z] (1 is rest), written as plain keys at 20 Hz."""
        self.sc[bone] = fn

    def f(self, bone, chan, fn):
        if bone is None:
            return
        prev = self.ch.get((bone, chan))
        if prev:
            old = prev
            self.ch[(bone, chan)] = lambda t, o=old, n=fn: [x + y for x, y in zip(o(t), n(t))]
        else:
            self.ch[(bone, chan)] = fn

    def rot(self, bone, fn):
        self.f(bone, 'rotation', fn)

    def pos(self, bone, fn):
        self.f(bone, 'position', fn)

    def build(self):
        class C:
            def __init__(s, fn):
                s.fn = fn

            def at(s, t):
                return s.fn(t)
        bones = {}
        for (bone, chan), fn in self.ch.items():
            b = bake(C(fn), self.length, chan, self.loop)
            if b:
                bones.setdefault(bone, {})[chan] = b
        for bone, fn in self.sc.items():
            n = int(round(self.length * 20))
            bones.setdefault(bone, {})['scale'] = {('%.2f' % (i / 20)): [round(v, 3) for v in fn(i / 20)] for i in range(n + 1)}
        out = {'animation_length': self.length, 'bones': bones}
        if self.loop:
            out['loop'] = True
        return out


def sm(x):
    x = max(0.0, min(1.0, x))
    return x * x * (3 - 2 * x)


FAST = 0.2      # a segment this short (s) that moves this far (of the envelope's -1..1) is a strike, not a pose change
FAST_MOVE = 0.6


def _fast(keys, i):
    return keys[i][0] - keys[i - 1][0] <= FAST and abs(keys[i][1] - keys[i - 1][1]) >= FAST_MOVE


def env(t, keys):
    """An envelope through [(time, value)], held at the ends. A slow segment (a wind-up, a recovery) eases in and out; a strike (a short, large
    segment) accelerates all the way into its key, so the blow lands at full speed instead of easing to a stop, and the hold after it carries a
    small overshoot that settles (the follow-through of a heavy limb). Key times are unchanged, so the Java hit ticks still match the poses."""
    if t <= keys[0][0]:
        return keys[0][1]
    for i in range(1, len(keys)):
        t0, v0 = keys[i - 1]
        t1, v1 = keys[i]
        if t <= t1:
            u = (t - t0) / max(1e-6, t1 - t0)
            if _fast(keys, i):
                return v0 + (v1 - v0) * u * u
            v = v0 + (v1 - v0) * sm(u)
            if i >= 2 and _fast(keys, i - 1):
                d = keys[i - 1][1] - keys[i - 2][1]
                w = min(1.0, (t - t0) / 0.35)
                v += d * 0.14 * math.sin(math.pi * w) * (1 - w)
            return v
    return keys[-1][1]


def R(x=0.0, y=0.0, z=0.0):
    return [x, y, z]


def walk(r, L, run=False):
    """A walk (or run) that moves the whole body. L: cycle length (the original walk's, so the feet keep pace with the ground)."""
    a = A(L, loop=True)
    S = r['S']
    k = 1.45 if run else 1.0
    leg, arm = 26 * k, 20 * k
    w = lambda t: 2 * math.pi * t / L
    if r.get('biped', True):
        a.rot(r.get('legL'), lambda t: R(-leg * math.sin(w(t))))
        a.rot(r.get('legR'), lambda t: R(leg * math.sin(w(t))))
        a.rot(r.get('kneeL'), lambda t: R(34 * k * max(0, math.cos(w(t))) ** 1.5))
        a.rot(r.get('kneeR'), lambda t: R(34 * k * max(0, -math.cos(w(t))) ** 1.5))
        a.pos(r.get('legL'), lambda t: R(0, 1.2 * S * max(0, math.cos(w(t))) ** 2, 0))
        a.pos(r.get('legR'), lambda t: R(0, 1.2 * S * max(0, -math.cos(w(t))) ** 2, 0))
        hips = r.get('body') or r.get('chest')
        a.rot(hips, lambda t: R(4 * k if run else 2, 5 * math.sin(w(t)), 3.5 * math.sin(w(t))))
        a.pos(hips, lambda t: R(0, -0.6 * S * k + 0.6 * S * k * math.cos(2 * w(t)), 0))
        a.rot(r.get('chest') if r.get('body') else None, lambda t: R(3 * k, -8 * math.sin(w(t)), -2 * math.sin(w(t))))
        a.rot(r.get('armL'), lambda t: R(arm * math.sin(w(t)) - (8 if run else 0), 0, -3 - 2 * math.cos(w(t))))
        a.rot(r.get('armR'), lambda t: R(-arm * math.sin(w(t)) - (8 if run else 0), 0, 3 + 2 * math.cos(w(t))))
        a.rot(r.get('foreL'), lambda t: R(-10 - 8 * k * max(0, math.sin(w(t)))))
        a.rot(r.get('foreR'), lambda t: R(-10 - 8 * k * max(0, -math.sin(w(t)))))
    else:
        # four legs: front pair (armL/armR, foreL/foreR knees) and back pair (legL/legR) in a walking trot
        a.rot(r.get('armL'), lambda t: R(-leg * math.sin(w(t))))
        a.rot(r.get('armR'), lambda t: R(leg * math.sin(w(t))))
        a.rot(r.get('legL'), lambda t: R(leg * math.sin(w(t))))
        a.rot(r.get('legR'), lambda t: R(-leg * math.sin(w(t))))
        a.rot(r.get('foreL'), lambda t: R(30 * k * max(0, math.cos(w(t)))))
        a.rot(r.get('foreR'), lambda t: R(30 * k * max(0, -math.cos(w(t)))))
        a.rot(r.get('body') or r.get('chest'), lambda t: R(2 * math.sin(2 * w(t)) * k, 3 * math.sin(w(t)), 2.5 * math.sin(w(t))))
        a.pos(r.get('body') or r.get('chest'), lambda t: R(0, 0.5 * S * k * math.cos(2 * w(t)), 0))
    # the head steadied against the bob and turn
    a.rot(r.get('head'), lambda t: R(-1.5 * k * math.cos(2 * w(t)), -3 * math.sin(w(t)), -1.5 * math.sin(w(t))))
    a.rot(r.get('neck'), lambda t: R(2 * math.cos(2 * w(t)), -2 * math.sin(w(t)), 0))
    for i, tb in enumerate(r.get('tail', [])):
        a.rot(tb, lambda t, i=i: R(2.5 * math.cos(2 * w(t) - i * 0.6), (7 + 3 * i) * k * math.sin(w(t) - 0.7 - i * 0.6), 0))
    for side, wb in (('L', r.get('wingL')), ('R', r.get('wingR'))):
        a.rot(wb, lambda t, s=side: R(0, 0, (1 if s == 'L' else -1) * 6 * math.sin(2 * w(t))))
    return a


def k_slam(r, L=1.8):
    """Both arms up and back, the chest rearing, then everything down onto the ground in front (the blow lands at 0.75)."""
    a = A(L)
    S = r['S']
    up = [(0, 0), (0.6, 1), (0.72, 1), (0.8, -0.45), (1.25, -0.45), (L, 0)]
    a.rot(r.get('armL'), lambda t: R(-150 * max(0, env(t, up)) + 40 * min(0, env(t, up)) * -1, 0, -18 * max(0, env(t, up))))
    a.rot(r.get('armR'), lambda t: R(-150 * max(0, env(t, up)) + 40 * min(0, env(t, up)) * -1, 0, 18 * max(0, env(t, up))))
    a.rot(r.get('foreL'), lambda t: R(-25 * max(0, env(t, up))))
    a.rot(r.get('foreR'), lambda t: R(-25 * max(0, env(t, up))))
    a.rot(r.get('chest') or r.get('body'), lambda t: R(-16 * max(0, env(t, up)) - 30 * min(0, env(t, up)), 0, 0))
    a.pos(r.get('body') or r.get('chest'), lambda t: R(0, 1.5 * S * max(0, env(t, up)) + 3.5 * S * min(0, env(t, up)), 0))
    a.rot(r.get('head'), lambda t: R(-18 * max(0, env(t, up)) + 10 * min(0, env(t, up)) * -1, 0, 0))
    a.rot(r.get('jaw'), lambda t: R(22 * env(t, [(0, 0), (0.55, 1), (0.85, 1), (1.2, 0)])))
    knee = lambda t: R(28 * max(0, -env(t, up)))
    a.rot(r.get('kneeL'), knee)
    a.rot(r.get('kneeR'), knee)
    a.rot(r.get('legL'), lambda t: R(-14 * max(0, -env(t, up))))
    a.rot(r.get('legR'), lambda t: R(-14 * max(0, -env(t, up))))
    for i, tb in enumerate(r.get('tail', [])):
        a.rot(tb, lambda t, i=i: R(-3.5 * env(t, up), 0, 0))
    return a


def k_swipe(r, L=1.2):
    """A wide sweep of the right arm across the body, the chest twisting into it (the blow passes the middle at 0.5)."""
    a = A(L)
    wind = [(0, 0), (0.35, 1), (0.42, 1), (0.6, -1), (0.8, -1), (L, 0)]
    a.rot(r.get('armR'), lambda t: R(-80 * abs(env(t, wind)) - 10, 0, 60 * max(0, env(t, wind)) - 20 * min(0, env(t, wind))))
    a.rot(r.get('foreR'), lambda t: R(-30 * abs(env(t, wind))))
    a.rot(r.get('armL'), lambda t: R(15 * env(t, wind), 0, -10))
    a.rot(r.get('chest') or r.get('body'), lambda t: R(6 * abs(env(t, wind)), 34 * env(t, wind), -6 * env(t, wind)))
    a.rot(r.get('head'), lambda t: R(0, -20 * env(t, wind), 0))
    a.rot(r.get('jaw'), lambda t: R(15 * abs(env(t, wind))))
    for i, tb in enumerate(r.get('tail', [])):
        a.rot(tb, lambda t, i=i: R(0, -14 * env(t, [(0, 0), (0.45, 1), (0.75, -1), (L, 0)]) * (1 + i * 0.25), 0))
    for side, wb in (('L', r.get('wingL')), ('R', r.get('wingR'))):
        a.rot(wb, lambda t, s=side: R(0, 0, (1 if s == 'L' else -1) * 25 * abs(env(t, wind))))
    return a


def k_breath(r, L=4.0):
    """The beam: rear back and draw in (0-0.8), head thrown forward and jaw wide as it fires, held burning with a tremor, then closing (the last 0.6)."""
    a = A(L)
    S = r['S']
    draw = [(0, 0), (0.75, 1), (0.95, -0.35), (L - 0.6, -0.35), (L, 0)]
    fire = [(0, 0), (0.7, 0), (0.95, 1), (L - 0.6, 1), (L, 0)]
    trem = lambda t: math.sin(t * 50) * 1.6 * env(t, fire)
    a.rot(r.get('chest') or r.get('body'), lambda t: R(-22 * max(0, env(t, draw)) + 12 * min(0, env(t, draw)) * -1 + trem(t) * 0.4, 0, 0))
    a.pos(r.get('body') or r.get('chest'), lambda t: R(0, 1.2 * S * max(0, env(t, draw)) - 1.2 * S * env(t, fire), 0))
    a.rot(r.get('neck'), lambda t: R(-20 * max(0, env(t, draw)) + 10 * env(t, fire), 0, 0))
    a.rot(r.get('head'), lambda t: R(-28 * max(0, env(t, draw)) + 14 * env(t, fire) + trem(t), trem(t) * 0.6, 0))
    a.rot(r.get('jaw'), lambda t: R(8 * env(t, draw) * 0 + 38 * env(t, fire)))
    a.rot(r.get('armL'), lambda t: R(-35 * env(t, fire) + 20 * max(0, env(t, draw)), 0, -30 * env(t, fire)))
    a.rot(r.get('armR'), lambda t: R(-35 * env(t, fire) + 20 * max(0, env(t, draw)), 0, 30 * env(t, fire)))
    knees = lambda t: R(20 * env(t, fire))
    a.rot(r.get('kneeL'), knees)
    a.rot(r.get('kneeR'), knees)
    a.rot(r.get('legL'), lambda t: R(-10 * env(t, fire)))
    a.rot(r.get('legR'), lambda t: R(-10 * env(t, fire)))
    for i, tb in enumerate(r.get('tail', [])):
        a.rot(tb, lambda t, i=i: R(-2.5 * env(t, fire), 6 * math.sin(t * 3 - i), 0))
    for side, wb in (('L', r.get('wingL')), ('R', r.get('wingR'))):
        a.rot(wb, lambda t, s=side: R(0, 0, (1 if s == 'L' else -1) * (-30 * env(t, fire) + 20 * max(0, env(t, draw)))))
    return a


def k_stomp(r, L=1.5):
    """A foot (or the front of a four-legged body) raised high and brought down (it lands at 0.7): the ground quake."""
    a = A(L)
    S = r['S']
    up = [(0, 0), (0.55, 1), (0.65, 1), (0.72, -0.25), (1.0, -0.25), (L, 0)]
    if r.get('biped', True):
        a.rot(r.get('legR'), lambda t: R(-55 * max(0, env(t, up)), 0, 10 * max(0, env(t, up))))
        a.rot(r.get('kneeR'), lambda t: R(50 * max(0, env(t, up))))
        a.rot(r.get('body') or r.get('chest'), lambda t: R(-6 * max(0, env(t, up)) + 10 * max(0, -env(t, up)), 0, -10 * max(0, env(t, up))))
        a.pos(r.get('body') or r.get('chest'), lambda t: R(0, 1.0 * S * max(0, env(t, up)) - 2.5 * S * max(0, -env(t, up)), 0))
        a.rot(r.get('armL'), lambda t: R(-30 * max(0, env(t, up)), 0, -40 * max(0, env(t, up))))
        a.rot(r.get('armR'), lambda t: R(-30 * max(0, env(t, up)), 0, 40 * max(0, env(t, up))))
    else:
        # rear up on the hind legs, front legs high, then down
        a.rot(r.get('body') or r.get('chest'), lambda t: R(-35 * max(0, env(t, up)) + 8 * max(0, -env(t, up)), 0, 0))
        a.pos(r.get('body') or r.get('chest'), lambda t: R(0, 3 * S * max(0, env(t, up)) - 1.5 * S * max(0, -env(t, up)), 0))
        a.rot(r.get('armL'), lambda t: R(-70 * max(0, env(t, up))))
        a.rot(r.get('armR'), lambda t: R(-80 * max(0, env(t, up))))
        a.rot(r.get('foreL'), lambda t: R(60 * max(0, env(t, up))))
        a.rot(r.get('foreR'), lambda t: R(60 * max(0, env(t, up))))
        a.rot(r.get('legL'), lambda t: R(30 * max(0, env(t, up))))
        a.rot(r.get('legR'), lambda t: R(30 * max(0, env(t, up))))
    a.rot(r.get('head'), lambda t: R(-15 * max(0, env(t, up)) + 12 * max(0, -env(t, up)), 0, 0))
    a.rot(r.get('jaw'), lambda t: R(30 * env(t, [(0, 0), (0.6, 1), (0.9, 1), (1.2, 0)])))
    for i, tb in enumerate(r.get('tail', [])):
        a.rot(tb, lambda t, i=i: R(4 * env(t, up), 0, 0))
    return a


def k_leap(r, L=1.6):
    """Crouch (0-0.35), spring (0.45), tucked in the air, arms high to come down with (lands at about 1.1), the landing taken low."""
    a = A(L)
    S = r['S']
    crouch = [(0, 0), (0.35, 1), (0.45, -0.6), (0.9, -0.6), (1.1, 1.2), (1.35, 1.2), (L, 0)]
    arms = [(0, 0), (0.35, 0.3), (0.55, 1), (1.0, 1), (1.12, -0.4), (1.35, -0.4), (L, 0)]
    a.pos(r.get('body') or r.get('chest') or r.get('root'), lambda t: R(0, -3 * S * max(0, env(t, crouch)), 0))
    a.rot(r.get('body') or r.get('chest'), lambda t: R(14 * max(0, env(t, crouch)) - 10 * max(0, -env(t, crouch)), 0, 0))
    knee = lambda t: R(45 * max(0, env(t, crouch)) + 30 * max(0, -env(t, crouch)))
    a.rot(r.get('kneeL'), knee)
    a.rot(r.get('kneeR'), knee)
    hip = lambda t: R(-35 * max(0, env(t, crouch)) - 25 * max(0, -env(t, crouch)))
    a.rot(r.get('legL'), hip)
    a.rot(r.get('legR'), hip)
    if r.get('biped', True):
        a.rot(r.get('armL'), lambda t: R(-140 * max(0, env(t, arms)) + 30 * max(0, -env(t, arms)), 0, -15))
        a.rot(r.get('armR'), lambda t: R(-140 * max(0, env(t, arms)) + 30 * max(0, -env(t, arms)), 0, 15))
    else:
        a.rot(r.get('armL'), lambda t: R(-45 * max(0, -env(t, crouch)) + 30 * max(0, env(t, crouch))))
        a.rot(r.get('armR'), lambda t: R(-45 * max(0, -env(t, crouch)) + 30 * max(0, env(t, crouch))))
    a.rot(r.get('head'), lambda t: R(-12 * max(0, -env(t, crouch)) + 8 * max(0, env(t, crouch)), 0, 0))
    a.rot(r.get('jaw'), lambda t: R(25 * env(t, [(0, 0), (0.4, 1), (0.6, 0.3), (1.05, 1), (1.3, 0)])))
    for i, tb in enumerate(r.get('tail', [])):
        a.rot(tb, lambda t, i=i: R(-5 * env(t, crouch), 0, 0))
    for side, wb in (('L', r.get('wingL')), ('R', r.get('wingR'))):
        a.rot(wb, lambda t, s=side: R(0, 0, (1 if s == 'L' else -1) * -45 * max(0, -env(t, crouch))))
    return a


def k_cast(r, L=3.0):
    """Calling down power: arms flung up and out, chest arched, head to the sky, held shaking (0.5 to L-0.5), then down hard."""
    a = A(L)
    S = r['S']
    up = [(0, 0), (0.5, 1), (L - 0.5, 1), (L - 0.35, -0.3), (L, 0)]
    shake = lambda t: math.sin(t * 40) * 1.2 * max(0, env(t, up))
    a.rot(r.get('armL'), lambda t: R(-165 * max(0, env(t, up)) + shake(t), 0, -35 * max(0, env(t, up))))
    a.rot(r.get('armR'), lambda t: R(-165 * max(0, env(t, up)) - shake(t), 0, 35 * max(0, env(t, up))))
    a.rot(r.get('foreL'), lambda t: R(-15 * max(0, env(t, up))))
    a.rot(r.get('foreR'), lambda t: R(-15 * max(0, env(t, up))))
    a.rot(r.get('chest') or r.get('body'), lambda t: R(-20 * max(0, env(t, up)) + 18 * max(0, -env(t, up)) + shake(t) * 0.5, 0, 0))
    a.pos(r.get('body') or r.get('chest'), lambda t: R(0, 1.5 * S * max(0, env(t, up)) - 2 * S * max(0, -env(t, up)), 0))
    a.rot(r.get('neck'), lambda t: R(-20 * max(0, env(t, up)), 0, 0))
    a.rot(r.get('head'), lambda t: R(-30 * max(0, env(t, up)) + shake(t), 0, 0))
    a.rot(r.get('jaw'), lambda t: R(35 * max(0, env(t, up))))
    for side, wb in (('L', r.get('wingL')), ('R', r.get('wingR'))):
        a.rot(wb, lambda t, s=side: R(0, 0, (1 if s == 'L' else -1) * (-50 * max(0, env(t, up)) + 8 * math.sin(t * 9))))
    for i, tb in enumerate(r.get('tail', [])):
        a.rot(tb, lambda t, i=i: R(-4 * max(0, env(t, up)), 5 * math.sin(t * 6 - i), 0))
    return a


def k_spin(r, L=1.3):
    """The pose of a full turn (the entity itself turns, in Java): arms flung out, tail whipping, body low; the hit is 0.35 to 0.95."""
    a = A(L)
    a.rot(r.get('body') or r.get('chest'), lambda t: R(10 * env(t, [(0, 0), (0.3, 1), (0.95, 1), (L, 0)]), 0, 0))
    for i, tb in enumerate(r.get('tail', [])):
        a.rot(tb, lambda t, i=i: R(-6, 25 * env(t, [(0, 0), (0.3, -1), (0.6, 1), (0.95, 0.4), (L, 0)]) * (1 + i * 0.3), 0))
    for side, ab in (('L', r.get('armL')), ('R', r.get('armR'))):
        a.rot(ab, lambda t, s=side: R(-30 * env(t, [(0, 0), (0.3, 1), (0.95, 1), (L, 0)]), 0, (1 if s == 'R' else -1) * 70 * env(t, [(0, 0), (0.3, 1), (0.95, 1), (L, 0)])))
    return a


def k_lunge(r, L=1.2):
    """Head down, a coiled lean back, then the whole body thrown forward (the blow at 0.55)."""
    a = A(L)
    S = r['S']
    k = [(0, 0), (0.35, -1), (0.5, 1), (0.75, 1), (L, 0)]
    a.rot(r.get('body') or r.get('chest'), lambda t: R(14 * env(t, k), 0, 0))
    a.pos(r.get('body') or r.get('chest') or r.get('root'), lambda t: R(0, -1.0 * S * abs(env(t, k)), -3 * S * env(t, k)))
    a.rot(r.get('head'), lambda t: R(12 * env(t, k), 0, 0))
    a.rot(r.get('jaw'), lambda t: R(35 * max(0, env(t, k))))
    a.rot(r.get('armL'), lambda t: R(-70 * max(0, env(t, k)) + 30 * max(0, -env(t, k)), 0, -10))
    a.rot(r.get('armR'), lambda t: R(-70 * max(0, env(t, k)) + 30 * max(0, -env(t, k)), 0, 10))
    a.rot(r.get('legL'), lambda t: R(-20 * max(0, env(t, k))))
    a.rot(r.get('legR'), lambda t: R(25 * max(0, env(t, k))))
    for i, tb in enumerate(r.get('tail', [])):
        a.rot(tb, lambda t, i=i: R(-3.5 * env(t, k), 0, 0))
    return a


def k_dive(r, L=1.6):
    """A flier's dive: wings swept back and the body pitched down (0.3 to 1.0), then pulled up with a great beat."""
    a = A(L)
    k = [(0, 0), (0.3, 1), (1.0, 1), (1.25, -0.6), (L, 0)]
    a.rot(r.get('body') or r.get('root'), lambda t: R(35 * env(t, k), 0, 0))
    for side, wb in (('L', r.get('wingL')), ('R', r.get('wingR'))):
        a.rot(wb, lambda t, s=side: R(0, (1 if s == 'L' else -1) * 50 * max(0, env(t, k)), (1 if s == 'L' else -1) * -60 * max(0, -env(t, k))))
    a.rot(r.get('head'), lambda t: R(-20 * env(t, k), 0, 0))
    a.rot(r.get('jaw'), lambda t: R(30 * max(0, env(t, k))))
    a.rot(r.get('armL'), lambda t: R(-60 * max(0, env(t, k))))
    a.rot(r.get('armR'), lambda t: R(-60 * max(0, env(t, k))))
    for i, tb in enumerate(r.get('tail', [])):
        a.rot(tb, lambda t, i=i: R(-7 * env(t, k), 0, 0))
    return a


def k_rails(r, L=4.0):
    """Grugantuar's back guns: the rails swing up and over the shoulders to point ahead (0-0.6), the lids open, held firing with a recoil judder, then
    back down onto its back (the last 0.6). Its rails stand on its back from a pivot at the shoulder blades: +x on such an upright bone tips its top forward."""
    a = A(L)
    out = [(0, 0), (0.55, 1), (L - 0.6, 1), (L, 0)]
    fire = [(0, 0), (0.6, 0), (0.7, 1), (L - 0.65, 1), (L - 0.5, 0)]
    kick = lambda t: math.sin(t * 38) * 2.2 * env(t, fire)
    for side, rail, top, bot in (('R', 'right_rail', 'right_top_lid', 'right_bottom_lid'), ('L', 'left_rail', 'left_top_lid', 'left_bottom_lid')):
        sgn = 1 if side == 'R' else -1
        a.rot(rail, lambda t, s=sgn: R(98 * env(t, out) + kick(t), 0, s * 6 * env(t, out)))
        a.pos(rail, lambda t: R(0, 3 * env(t, out), -2 * env(t, out) - 0.8 * abs(kick(t))))
        a.rot(top, lambda t, s=sgn: R(0, 0, s * 55 * env(t, [(0, 0), (0.4, 0), (0.65, 1), (L - 0.6, 1), (L, 0)])))
        a.rot(bot, lambda t, s=sgn: R(0, 0, -s * 55 * env(t, [(0, 0), (0.4, 0), (0.65, 1), (L - 0.6, 1), (L, 0)])))
    a.rot('upper_body', lambda t: R(-6 * env(t, fire) + kick(t) * 0.3, 0, 0))
    a.rot('right_arm', lambda t: R(-25 * env(t, out), 0, 12 * env(t, out)))
    a.rot('left_arm', lambda t: R(-25 * env(t, out), 0, -12 * env(t, out)))
    a.rot('right_leg', lambda t: R(-12 * env(t, out)))
    a.rot('left_leg', lambda t: R(10 * env(t, out)))
    a.rot('head', lambda t: R(6 * env(t, out), 0, 0))
    return a


def k_mortar(r, L=2.4):
    """Grugantuar's mortar: the rails tilt up and back over its head, the lids open, and it bucks as each shell goes (0.5 to L-0.5)."""
    a = A(L)
    out = [(0, 0), (0.45, 1), (L - 0.45, 1), (L, 0)]
    fire = [(0, 0), (0.5, 0), (0.55, 1), (L - 0.5, 1), (L - 0.4, 0)]
    buck = lambda t: max(0.0, math.sin(t * 22)) * 4 * env(t, fire)
    for side, rail, top in (('R', 'right_rail', 'right_top_lid'), ('L', 'left_rail', 'left_top_lid')):
        sgn = 1 if side == 'R' else -1
        a.rot(rail, lambda t, s=sgn: R(28 * env(t, out) - buck(t), 0, s * 10 * env(t, out)))
        a.rot(top, lambda t, s=sgn: R(0, 0, s * 60 * env(t, out)))
    a.rot('upper_body', lambda t: R(-4 * env(t, out) + buck(t) * 0.5, 0, 0))
    a.pos('upper_body', lambda t: R(0, -buck(t) * 0.4, 0))
    return a


def k_piston(r, L=1.6):
    """Grugantuar's piston fist: the right shoulder is drawn back (0-0.45), the arm snaps level and the forearm drives out on its rod to 6 blocks
    (0.55-0.65; the hit is at 0.65), holds, and is hauled back in (1.0-1.5). `right_piston` is the rod, hidden inside the forearm at rest."""
    a = A(L)
    wind = [(0, 0), (0.42, 1), (0.52, 1), (0.62, 0)]
    level = [(0, 0), (0.5, 0), (0.6, 1), (1.05, 1), (1.5, 0)]
    ext = [(0, 0), (0.54, 0), (0.65, 1), (1.0, 1), (1.45, 0)]
    jolt = lambda t: math.sin((t - 0.65) * 60) * math.exp(-(t - 0.65) * 9) if t >= 0.65 else 0.0
    a.rot('right_arm', lambda t: R(30 * env(t, wind) - 90 * env(t, level), 0, 6 * env(t, wind)))
    a.pos('right_middle_arm', lambda t: R(0, -96 * env(t, ext), 0))
    a.scl('right_piston', lambda t: [1, 1 + 6.2 * env(t, ext), 1])
    a.rot('right_hand', lambda t: R(-8 * env(t, wind), 0, 0))
    a.rot('upper_body', lambda t: R(-6 * env(t, wind) + 12 * env(t, level) + 2 * jolt(t), 22 * env(t, wind) - 26 * env(t, level), 0))
    a.pos('upper_body', lambda t: R(0, -3 * env(t, level), 3 * env(t, wind) - 8 * env(t, level) + 2 * jolt(t)))
    a.rot('left_arm', lambda t: R(-28 * env(t, wind) + 22 * env(t, level), 0, -10 * env(t, level)))
    a.rot('left_middle_arm', lambda t: R(-35 * env(t, wind), 0, 0))
    a.rot('head', lambda t: R(-6 * env(t, level), 22 * env(t, level) - 14 * env(t, wind), 0))
    a.rot('right_leg', lambda t: R(18 * env(t, level) - 8 * env(t, wind), 0, 0))
    a.rot('left_leg', lambda t: R(-22 * env(t, level) + 6 * env(t, wind), 0, 0))
    return a


def _kneel(a, k, deep):
    """Grugantuar down on a braced stride: one leg forward, one back, the hips dropped to match, the fists toward the ground."""
    a.rot('left_leg', lambda t: R(-32 * deep * k(t), 0, -4 * k(t)))
    a.rot('right_leg', lambda t: R(30 * deep * k(t), 0, 4 * k(t)))
    a.pos('root', lambda t: R(0, -5.5 * deep * k(t), 0))
    a.rot('right_arm', lambda t: R(-22 * k(t), 0, 14 * k(t)))
    a.rot('left_arm', lambda t: R(-22 * k(t), 0, -14 * k(t)))
    a.rot('right_middle_arm', lambda t: R(-24 * k(t), 0, 0))
    a.rot('left_middle_arm', lambda t: R(-24 * k(t), 0, 0))


def k_vent(r, L=4.0):
    """Grugantuar overheated: it drops onto a stride and hangs its head (0-0.5), the rails fall open backward with their lids thrown wide and shake as
    the steam goes (0.5 to L-0.7), then it hauls itself up."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.5, 1), (L - 0.7, 1), (L, 0)])
    hiss = lambda t: math.sin(t * 47) * 1.4 * env(t, [(0, 0), (0.5, 0), (0.7, 1), (L - 0.9, 1), (L - 0.7, 0)])
    heave = lambda t: math.sin(t * 3.4) * 2.0 * k(t)
    _kneel(a, k, 1.25)
    a.rot('upper_body', lambda t: R(36 * k(t) + heave(t) + hiss(t) * 0.3, 0, 0))
    a.pos('upper_body', lambda t: R(0, -6 * k(t), -4 * k(t)))
    a.rot('head', lambda t: R(30 * k(t) + heave(t), 0, 5 * math.sin(t * 2.1) * k(t)))
    for arm, s in (('right_arm', 1), ('left_arm', -1)):        # the arms hang off the slumped chest, fists toward the ground, swaying
        a.rot(arm, lambda t, s=s: R(-30 * k(t) + heave(t) * 1.5, 0, s * 16 * k(t)))
    for rail, top, bot, sgn in (('right_rail', 'right_top_lid', 'right_bottom_lid', 1), ('left_rail', 'left_top_lid', 'left_bottom_lid', -1)):
        a.rot(rail, lambda t, s=sgn: R(-30 * k(t) + hiss(t), 0, -s * 32 * k(t) + s * hiss(t) * 0.6))
        a.rot(top, lambda t, s=sgn: R(0, 0, s * 80 * k(t)))
        a.rot(bot, lambda t, s=sgn: R(0, 0, -s * 80 * k(t)))
    return a


def k_siege(r, L=2.0, fire=False):
    """Grugantuar deployed: braced on a stride with its rails laid over its head at the mortar's angle, lids open; breathing as a loop, bucking with each
    shell as `k_siege_fire` (the pose is held from the first frame: it is only played out of the loop)."""
    a = A(L, loop=not fire)
    k = lambda t: 1.0
    buck = (lambda t: max(0.0, math.sin(t * 22)) * 4 * env(t, [(0, 0), (0.5, 0), (0.55, 1), (L - 0.5, 1), (L - 0.4, 0)])) if fire else (lambda t: 0.0)
    br = lambda t: math.sin(t * math.pi * 2 / L) if not fire else 0.0
    _kneel(a, k, 0.8)
    a.rot('upper_body', lambda t: R(6 + br(t) + buck(t) * 0.5, 0, 0))
    a.pos('upper_body', lambda t: R(0, -2 - buck(t) * 0.4, 0))
    a.rot('head', lambda t: R(-4 - br(t), 0, 0))
    for rail, top, sgn in (('right_rail', 'right_top_lid', 1), ('left_rail', 'left_top_lid', -1)):
        a.rot(rail, lambda t, s=sgn: R(30 - buck(t) + br(t) * 0.6, 0, s * 10))
        a.rot(top, lambda t, s=sgn: R(0, 0, s * 60))
    return a


def k_tail(r, L=1.5, side=1):
    """Grumpzilla's tail brought round one flank (side 1: its right): the hips wind the other way (0-0.4), then the four joints whip round in turn, root
    first and tip last (0.4-0.75; the hit is at 0.6), and it settles. The chest and head counter-turn so it keeps its eyes ahead."""
    a = A(L)
    wind = [(0, 0), (0.38, 1), (0.5, 0)]
    for i, bone in enumerate(['tail', 'tail2', 'tail3', 'tail4']):
        d = i * 0.05
        whip = [(0, 0), (0.4 + d, 0), (0.62 + d, 1), (0.85 + d, 0.9), (L, 0)]
        a.rot(bone, lambda t, w=whip, i=i: R(-3 * env(t, w), side * (-14 * env(t, wind) + (30 + 6 * i) * env(t, w)), 0))
    hips = [(0, 0), (0.4, 0), (0.62, 1), (0.9, 0.8), (L, 0)]
    a.rot('body', lambda t: R(0, side * (-12 * env(t, wind) + 34 * env(t, hips)), 0))
    a.rot('upper_body', lambda t: R(4 * env(t, hips), -side * 22 * env(t, hips), 0))
    a.rot('neck', lambda t: R(0, -side * 10 * env(t, hips), 0))
    a.rot('left_leg', lambda t: R(side * 10 * env(t, hips), 0, 0))
    a.rot('right_leg', lambda t: R(-side * 10 * env(t, hips), 0, 0))
    a.rot('left_arm', lambda t: R(-20 * env(t, hips), 0, -18 * env(t, hips)))
    a.rot('right_arm', lambda t: R(-20 * env(t, hips), 0, 18 * env(t, hips)))
    return a


def k_tongue(r, L=1.8):
    """Grumpzilla's tongue lash: the head drops and the jaw falls open (0-0.45), the tongue shoots out to six times its length (0.5-0.65), holds a beat,
    is reeled back in (0.8-1.3) and the jaws snap shut on what it brought (1.4)."""
    a = A(L)
    gape = [(0, 0), (0.42, 1), (1.32, 1), (1.4, -0.15), (1.55, 0), (L, 0)]
    out = [(0, 0), (0.5, 0), (0.65, 1), (0.8, 1), (1.3, 0)]
    low = [(0, 0), (0.45, 1), (1.3, 1), (L, 0)]
    a.rot('lower_jaw', lambda t: R(38 * env(t, gape), 0, 0))
    a.rot('upper_jaw', lambda t: R(-10 * env(t, gape), 0, 0))
    a.scl('tounge', lambda t: [1, 1, 1 + 5.5 * env(t, out)])
    a.rot('tounge', lambda t: R(-38 * env(t, gape) + math.sin(t * 40) * 2 * env(t, out), math.sin(t * 31) * 3 * env(t, out), 0))     # the jaw's drop taken back out: it flies level with the head
    a.rot('neck', lambda t: R(12 * env(t, low), 0, 0))
    a.rot('head', lambda t: R(6 * env(t, low) - 14 * (1 if 1.38 < t < 1.5 else 0), 0, 0))
    a.rot('upper_body', lambda t: R(10 * env(t, low), 0, 0))
    a.rot('left_arm', lambda t: R(18 * env(t, low), 0, -10 * env(t, low)))
    a.rot('right_arm', lambda t: R(18 * env(t, low), 0, 10 * env(t, low)))
    for i, bone in enumerate(['tail', 'tail2', 'tail3', 'tail4']):
        a.rot(bone, lambda t: R(-5 * env(t, low), 0, 0))
    return a


def k_stagger(r, L=3.0):
    """Grumpzilla's breath broken in its throat: the head is thrown back and aside (0-0.3), it reels on its feet with its jaw hanging (to L-0.6), recovers."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.25, 1), (L - 0.6, 1), (L, 0)])
    sway = lambda t: math.sin(t * 4.2) * k(t)
    a.rot('neck', lambda t: R(-30 * k(t) + 6 * sway(t), 18 * sway(t), 0))
    a.rot('head', lambda t: R(-12 * k(t), 0, 14 * sway(t)))
    a.rot('lower_jaw', lambda t: R(26 * k(t), 0, 0))
    a.rot('upper_body', lambda t: R(-12 * k(t) + 4 * sway(t), 0, 6 * sway(t)))
    a.rot('body', lambda t: R(0, 0, 4 * sway(t)))
    a.rot('left_arm', lambda t: R(-10 * k(t), 0, -30 * k(t) + 8 * sway(t)))
    a.rot('right_arm', lambda t: R(-10 * k(t), 0, 30 * k(t) + 8 * sway(t)))
    for i, bone in enumerate(['tail', 'tail2', 'tail3', 'tail4']):
        a.rot(bone, lambda t, i=i: R(4 * k(t), 10 * math.sin(t * 4.2 - i * 0.6) * k(t), 0))
    return a


def k_beat(r, L=2.2):
    """Chest beats: the arms come in by turns on the chest four times (0.35, 0.75, 1.15, 1.55), the head thrown back."""
    a = A(L)
    S = r['S']
    hold = [(0, 0), (0.25, 1), (L - 0.4, 1), (L, 0)]
    beat = lambda t, ph: max(0.0, math.sin((t - 0.25) * math.pi / 0.4 + ph)) * env(t, hold)
    a.rot(r.get('armR'), lambda t: R(-70 * env(t, hold) - 25 * beat(t, 0), 0, -35 * env(t, hold) * (0.4 + 0.6 * beat(t, 0))))
    a.rot(r.get('armL'), lambda t: R(-70 * env(t, hold) - 25 * beat(t, math.pi), 0, 35 * env(t, hold) * (0.4 + 0.6 * beat(t, math.pi))))
    a.rot(r.get('chest') or r.get('body'), lambda t: R(-10 * env(t, hold) - 3 * (beat(t, 0) + beat(t, math.pi)), 0, 0))
    a.pos(r.get('body') or r.get('chest'), lambda t: R(0, 0.8 * S * env(t, hold), 0))
    a.rot(r.get('head'), lambda t: R(-22 * env(t, hold), 0, 0))
    a.rot(r.get('jaw'), lambda t: R(35 * env(t, hold)))
    return a


def k_throw(r, L=1.9):
    """Tearing up a boulder and hurling it: down to the ground with both arms (0-0.55), the rock heaved up over the head (to 1.0), thrown forward (1.1)."""
    a = A(L)
    S = r['S']
    k = [(0, 0), (0.55, -1), (0.75, -1), (1.0, 1), (1.12, -0.5), (1.4, -0.5), (L, 0)]
    a.rot(r.get('armL'), lambda t: R(-60 * max(0, -env(t, k)) * 0 - 165 * max(0, env(t, k)) - 70 * max(0, -env(t, k)), 0, -15))
    a.rot(r.get('armR'), lambda t: R(-165 * max(0, env(t, k)) - 70 * max(0, -env(t, k)), 0, 15))
    a.rot(r.get('chest') or r.get('body'), lambda t: R(35 * max(0, -env(t, k)) - 18 * max(0, env(t, k)), 0, 0))
    a.pos(r.get('body') or r.get('chest'), lambda t: R(0, -2.2 * S * max(0, -env(t, k)) + 0.8 * S * max(0, env(t, k)), 0))
    knee = lambda t: R(35 * max(0, -env(t, k)))
    a.rot(r.get('kneeL'), knee)
    a.rot(r.get('kneeR'), knee)
    a.rot(r.get('legL'), lambda t: R(-20 * max(0, -env(t, k))))
    a.rot(r.get('legR'), lambda t: R(-20 * max(0, -env(t, k))))
    a.rot(r.get('head'), lambda t: R(15 * max(0, -env(t, k)) - 15 * max(0, env(t, k)), 0, 0))
    a.rot(r.get('jaw'), lambda t: R(30 * abs(env(t, k))))
    return a


def k_rise(r, L=3.0):
    """A flier rearing up: great slow wing beats, body upright, head and arms raised, calling down what follows (0.5 to L-0.4)."""
    a = A(L)
    up = [(0, 0), (0.5, 1), (L - 0.4, 1), (L, 0)]
    beat = lambda t: math.sin(t * math.pi * 2 / 0.9)
    a.rot(r.get('body') or r.get('root'), lambda t: R(-35 * env(t, up), 0, 0))
    a.pos(r.get('body') or r.get('root'), lambda t: R(0, 3 * r['S'] * env(t, up) + 1.2 * beat(t) * env(t, up), 0))
    for side, wb in (('L', r.get('wingL')), ('R', r.get('wingR'))):
        a.rot(wb, lambda t, s=side: R(0, 0, (1 if s == 'L' else -1) * (-20 + 55 * beat(t)) * env(t, up)))
    a.rot(r.get('head'), lambda t: R(-25 * env(t, up), 0, 0))
    a.rot(r.get('jaw'), lambda t: R(30 * env(t, up)))
    a.rot(r.get('armL'), lambda t: R(-120 * env(t, up), 0, -25 * env(t, up)))
    a.rot(r.get('armR'), lambda t: R(-120 * env(t, up), 0, 25 * env(t, up)))
    for i, tb in enumerate(r.get('tail', [])):
        a.rot(tb, lambda t, i=i: R(5 * env(t, up), 8 * math.sin(t * 4 - i), 0))
    return a


def k_grab(r, L=2.2):
    """A grab: both arms thrust out (0.25), closed on the victim and hauled up overhead (0.6), held there shaking (to 1.65), flung forward (1.8)."""
    a = A(L)
    S = r['S']
    k = [(0, 0), (0.25, 0.55), (0.6, 1), (1.6, 1), (1.78, 0.35), (1.95, 0.35), (L, 0)]
    shake = lambda t: math.sin(t * 30) * 2.5 * (1 if 0.6 < t < 1.6 else 0)
    arm = lambda t: R(-90 * min(1, env(t, k) / 0.55) - 80 * max(0, env(t, k) - 0.55) / 0.45 + shake(t), 0, 0)
    a.rot(r.get('armL'), lambda t: [arm(t)[0], 0, -12 + 18 * max(0, env(t, k) - 0.55)])
    a.rot(r.get('armR'), lambda t: [arm(t)[0], 0, 12 - 18 * max(0, env(t, k) - 0.55)])
    a.rot(r.get('foreL'), lambda t: R(-20 * env(t, k)))
    a.rot(r.get('foreR'), lambda t: R(-20 * env(t, k)))
    a.rot(r.get('chest') or r.get('body'), lambda t: R(12 * env(t, [(0, 0), (0.25, 1), (0.6, -0.6), (1.6, -0.6), (1.78, 1), (L, 0)]) + shake(t) * 0.3, 0, 0))
    a.pos(r.get('body') or r.get('chest'), lambda t: R(0, -0.8 * S * env(t, [(0, 0), (0.25, 1), (0.6, 0), (1.78, 1), (L, 0)]), 0))
    a.rot(r.get('head'), lambda t: R(-15 * max(0, env(t, k) - 0.55) / 0.45, 0, 0))
    a.rot(r.get('jaw'), lambda t: R(30 * env(t, k)))
    a.rot(r.get('legL'), lambda t: R(-12 * env(t, k)))
    a.rot(r.get('legR'), lambda t: R(14 * env(t, k)))
    return a


def k_brace(r, L=3.2):
    """A guard: down low behind crossed arms, head tucked, held with a slow breath while its shield stands, then thrown open (the burst, L-0.3)."""
    a = A(L)
    S = r['S']
    g = [(0, 0), (0.35, 1), (L - 0.45, 1), (L - 0.25, -0.6), (L, 0)]
    br = lambda t: math.sin(t * 2.5) * 0.4 * max(0, env(t, g))
    a.rot(r.get('armL'), lambda t: R(-75 * max(0, env(t, g)) + 25 * max(0, -env(t, g)), 30 * max(0, env(t, g)), -60 * max(0, -env(t, g))))
    a.rot(r.get('armR'), lambda t: R(-75 * max(0, env(t, g)) + 25 * max(0, -env(t, g)), -30 * max(0, env(t, g)), 60 * max(0, -env(t, g))))
    a.rot(r.get('chest') or r.get('body'), lambda t: R(20 * max(0, env(t, g)) - 15 * max(0, -env(t, g)) + br(t) * 3, 0, 0))
    a.pos(r.get('body') or r.get('chest') or r.get('root'), lambda t: R(0, -2.0 * S * max(0, env(t, g)) + br(t) * S, 0))
    knee = lambda t: R(35 * max(0, env(t, g)))
    a.rot(r.get('kneeL'), knee)
    a.rot(r.get('kneeR'), knee)
    a.rot(r.get('legL'), lambda t: R(-20 * max(0, env(t, g))))
    a.rot(r.get('legR'), lambda t: R(-20 * max(0, env(t, g))))
    a.rot(r.get('head'), lambda t: R(18 * max(0, env(t, g)) - 25 * max(0, -env(t, g)), 0, 0))
    a.rot(r.get('jaw'), lambda t: R(35 * max(0, -env(t, g))))
    for side, wb in (('L', r.get('wingL')), ('R', r.get('wingR'))):
        a.rot(wb, lambda t, s=side: R(0, (1 if s == 'L' else -1) * -40 * max(0, env(t, g)), (1 if s == 'L' else -1) * 50 * max(0, -env(t, g))))
    for i, tb in enumerate(r.get('tail', [])):
        a.rot(tb, lambda t, i=i: R(0, 12 * max(0, env(t, g)), 0))
    return a


# ---- the Dragan (docs/KOTM_OVERHAUL.md): four sabers on four arms. Upper pair left_arm2/right_arm2 (elbows l_bow2/r_bow2), lower pair left_arm/right_arm.

def _dragan_arms(a, pair, fn):
    """fn(t, s) -> (shoulder [x, y, z], elbow x) for the side s (+1 its right_* bones, -1 its left_*); pair '2' the upper arms, '' the lower."""
    for side, s in (('right', 1), ('left', -1)):
        a.rot('%s_arm%s' % (side, pair), lambda t, s=s: fn(t, s)[0])
        a.rot('%s_bow%s' % (side[0], pair), lambda t, s=s: R(fn(t, s)[1]))


def k_upper(r, L=1.0):
    """The upper pair's cross-cut: both upper sabers thrown up and wide (0-0.3), brought down and across each other (0.3-0.45; the hit is at 0.4), the
    chest following them down, then drawn back apart."""
    a = A(L)
    up = lambda t: env(t, [(0, 0), (0.28, 1), (0.34, 1), (0.45, 0), (L, 0)])
    cut = lambda t: env(t, [(0, 0), (0.32, 0), (0.45, 1), (0.62, 1), (L, 0)])
    _dragan_arms(a, '2', lambda t, s: (R(-70 * up(t) + 38 * cut(t), s * (-50 * up(t) + 62 * cut(t)), s * 30 * up(t)), -25 * up(t) + 20 * cut(t)))
    _dragan_arms(a, '', lambda t, s: (R(14 * up(t) - 10 * cut(t), 0, -s * 16 * up(t)), 0))
    a.rot('upper_body', lambda t: R(-14 * up(t) + 20 * cut(t), 0, 0))
    a.rot('neck', lambda t: R(-10 * up(t) + 6 * cut(t), 0, 0))
    a.rot('jaw', lambda t: R(24 * cut(t), 0, 0))
    for wing, s in (('left_wing', -1), ('right_wing', 1)):
        a.rot(wing, lambda t, s=s: R(0, s * (26 * up(t) - 18 * cut(t)), 0))
    for i, bone in enumerate(['tail3', 'tail2', 'tail']):
        a.rot(bone, lambda t, i=i: R(4 * up(t) - 5 * cut(t), 0, 0))
    return a


def k_lower(r, L=1.0):
    """The lower pair's scissor: the lower sabers swept out flat to either side as it leans in (0-0.32), then shut on what stands between them
    (0.36-0.48; the hit is at 0.45) and held shut a beat."""
    a = A(L)
    out = lambda t: env(t, [(0, 0), (0.3, 1), (0.36, 1), (0.48, 0), (L, 0)])
    shut = lambda t: env(t, [(0, 0), (0.36, 0), (0.48, 1), (0.7, 1), (L, 0)])
    _dragan_arms(a, '', lambda t, s: (R(-22 * out(t) - 30 * shut(t), s * (-72 * out(t) + 44 * shut(t)), 0), 18 * out(t) - 12 * shut(t)))
    _dragan_arms(a, '2', lambda t, s: (R(-30 * out(t), s * -24 * out(t), s * 16 * out(t)), 0))
    a.rot('upper_body', lambda t: R(16 * out(t) + 24 * shut(t), 0, 0))
    a.pos('body_top', lambda t: R(0, -5 * (out(t) + shut(t)), -6 * shut(t)))
    a.rot('neck', lambda t: R(-12 * (out(t) + shut(t)), 0, 0))
    a.rot('jaw', lambda t: R(20 * shut(t), 0, 0))
    a.rot('l_mandi', lambda t: R(0, -20 * out(t) + 12 * shut(t), 0))
    a.rot('r_mandi', lambda t: R(0, 20 * out(t) - 12 * shut(t), 0))
    for i, bone in enumerate(['tail3', 'tail2', 'tail']):
        a.rot(bone, lambda t, i=i: R(-4 * (out(t) + shut(t)), 0, 0))
    return a


def k_saw_throw(r, L=1.6):
    """The saw thrown from the waist: the whole trunk winds to its left with the arms drawn clear (0-0.5), then whips round the other way (0.5-0.65;
    the saw leaves at 0.6 and is hidden from then), and it stands open, arms wide, watching it run."""
    a = A(L)
    wind = lambda t: env(t, [(0, 0), (0.46, 1), (0.52, 1), (0.66, 0), (L, 0)])
    whip = lambda t: env(t, [(0, 0), (0.52, 0), (0.66, 1), (1.1, 0.7), (L, 0)])
    a.rot('body_top', lambda t: R(8 * wind(t) - 6 * whip(t), 48 * wind(t) - 40 * whip(t), 0))
    a.rot('buzz_saw', lambda t: R(0, -720 * env(t, [(0, 0), (0.6, 1)]) ** 2, 0))
    a.pos('buzz_saw', lambda t: R(0, 0, -10 * env(t, [(0, 0), (0.5, 0), (0.6, 1)])))
    _dragan_arms(a, '', lambda t, s: (R(-30 * wind(t) - 14 * whip(t), -s * 30 * whip(t), s * 26 * wind(t)), 0))
    _dragan_arms(a, '2', lambda t, s: (R(-40 * wind(t) - 20 * whip(t), -s * 40 * whip(t), s * 30 * wind(t)), 0))
    a.rot('neck', lambda t: R(0, -30 * wind(t) + 24 * whip(t), 0))
    a.rot('jaw', lambda t: R(28 * whip(t), 0, 0))
    for wing, s in (('left_wing', -1), ('right_wing', 1)):
        a.rot(wing, lambda t, s=s: R(0, s * 30 * whip(t), 0))
    for i, bone in enumerate(['tail3', 'tail2', 'tail']):
        a.rot(bone, lambda t, i=i: R(0, (-16 * wind(t) + 22 * whip(t)) * (1 + 0.3 * i), 0))
    return a


def k_saber_throw(r, L=1.4):
    """The upper sabers thrown: both upper arms cocked back over the shoulders as it rears (0-0.42), flung forward and out (0.45-0.55; they leave the
    hands at 0.5), the empty hands held out after them."""
    a = A(L)
    cock = lambda t: env(t, [(0, 0), (0.4, 1), (0.45, 1), (0.56, 0), (L, 0)])
    fling = lambda t: env(t, [(0, 0), (0.45, 0), (0.56, 1), (1.0, 0.8), (L, 0)])
    _dragan_arms(a, '2', lambda t, s: (R(-120 * cock(t) - 20 * fling(t), s * (-20 * cock(t) - 34 * fling(t)), s * 20 * cock(t)), -40 * cock(t) + 10 * fling(t)))
    _dragan_arms(a, '', lambda t, s: (R(20 * cock(t) - 12 * fling(t), 0, -s * 14 * cock(t)), 0))
    a.rot('upper_body', lambda t: R(-22 * cock(t) + 24 * fling(t), 0, 0))
    a.rot('neck', lambda t: R(-12 * cock(t) + 2 * fling(t), 0, 0))
    a.rot('jaw', lambda t: R(30 * fling(t), 0, 0))
    for wing, s in (('left_wing', -1), ('right_wing', 1)):
        a.rot(wing, lambda t, s=s: R(0, s * (30 * cock(t) - 26 * fling(t)), 0))
    return a


def k_parry(r, L=1.2):
    """The parry and riposte: all four sabers snapped across the chest (0-0.15), a beat, then the lower pair driven straight out (0.4-0.5; the hit is
    at 0.5) with the upper pair thrown wide."""
    a = A(L)
    cross = lambda t: env(t, [(0, 0), (0.14, 1), (0.38, 1), (0.5, 0), (L, 0)])
    thrust = lambda t: env(t, [(0, 0), (0.38, 0), (0.5, 1), (0.75, 1), (L, 0)])
    _dragan_arms(a, '', lambda t, s: (R(-40 * cross(t) - 58 * thrust(t), s * (46 * cross(t) + 10 * thrust(t)), 0), 20 * cross(t) - 14 * thrust(t)))
    _dragan_arms(a, '2', lambda t, s: (R(-20 * cross(t) - 30 * thrust(t), s * (58 * cross(t) - 44 * thrust(t)), 0), 24 * cross(t)))
    a.rot('upper_body', lambda t: R(-8 * cross(t) + 22 * thrust(t), 0, 0))
    a.pos('body_top', lambda t: R(0, -3 * thrust(t), 5 * cross(t) - 10 * thrust(t)))
    a.rot('neck', lambda t: R(10 * cross(t) - 12 * thrust(t), 0, 0))
    a.rot('jaw', lambda t: R(26 * thrust(t), 0, 0))
    return a


def k_winded(r, L=2.0):
    """Blown after a string: the four sabers hang, the chest heaves, the head is down (the opening)."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.3, 1), (L - 0.4, 1), (L, 0)])
    heave = lambda t: math.sin(t * 7.5) * k(t)
    _dragan_arms(a, '', lambda t, s: (R(26 * k(t) + 3 * heave(t), 0, -s * 8 * k(t)), 10 * k(t)))
    _dragan_arms(a, '2', lambda t, s: (R(34 * k(t) + 3 * heave(t), 0, -s * 12 * k(t)), 14 * k(t)))
    a.rot('upper_body', lambda t: R(22 * k(t) + 4 * heave(t), 0, 0))
    a.pos('body_top', lambda t: R(0, -4 * k(t) + heave(t), 0))
    a.rot('neck', lambda t: R(16 * k(t) - 3 * heave(t), 0, 0))
    a.rot('jaw', lambda t: R(16 * k(t) + 8 * max(0, heave(t)), 0, 0))
    for wing, s in (('left_wing', -1), ('right_wing', 1)):
        a.rot(wing, lambda t, s=s: R(0, -s * 18 * k(t), -s * 8 * k(t)))
    return a


def k_catch(r, L=0.8):
    """Catching what it threw: the upper arms shot up and out (0.2), closed (0.35), drawn back down."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.2, 1), (0.4, 0.8), (L, 0)])
    _dragan_arms(a, '2', lambda t, s: (R(-80 * k(t), -s * 22 * k(t), 0), -18 * k(t)))
    a.rot('upper_body', lambda t: R(-10 * k(t), 0, 0))
    a.rot('neck', lambda t: R(-10 * k(t), 0, 0))
    return a


# ---- Jet Oxuwar (docs/KOTM_OVERHAUL.md): arms right_arm > right_elbow > right_wrist (the fist block); legs right_leg > right_knee.

def k_fist(r, L=1.2, side=1):
    """The rocket fist: that arm is drawn back with the trunk turned away (0-0.35), thrown level (0.4; the fist leaves at 0.45 and is hidden from then),
    the empty arm kicked up by the recoil and held out, smoking, until it is lowered."""
    a = A(L)
    arm, bow = ('right_arm', 'right_elbow') if side > 0 else ('left_arm', 'left_elbow')
    other = 'left_arm' if side > 0 else 'right_arm'
    wind = lambda t: env(t, [(0, 0), (0.32, 1), (0.38, 1), (0.46, 0), (L, 0)])
    out = lambda t: env(t, [(0, 0), (0.36, 0), (0.46, 1), (0.9, 1), (L, 0)])
    kick = lambda t: math.exp(-(t - 0.45) * 7) * math.sin((t - 0.45) * 30) if t >= 0.45 else 0.0
    a.rot(arm, lambda t: R(40 * wind(t) - 92 * out(t) - 14 * kick(t), 0, side * 8 * wind(t)))
    a.rot(bow, lambda t: R(-50 * wind(t) + 4 * out(t), 0, 0))
    a.rot(other, lambda t: R(-20 * wind(t) + 26 * out(t), 0, -side * 10 * out(t)))
    a.rot('upper_torso', lambda t: R(-4 * wind(t) + 8 * out(t) - 3 * kick(t), side * (26 * wind(t) - 30 * out(t)), 0))
    a.pos('upper_torso', lambda t: R(0, 0, 2 * wind(t) - 4 * out(t) + 3 * kick(t)))
    a.rot('head', lambda t: R(0, side * (-20 * wind(t) + 24 * out(t)), 0))
    a.rot('right_leg', lambda t: R(side * (10 * wind(t) - 16 * out(t)), 0, 0))
    a.rot('left_leg', lambda t: R(side * (-10 * wind(t) + 16 * out(t)), 0, 0))
    return a


def k_hover(r, L=1.0):
    """On its jets (a loop): the trunk tipped forward over the target, knees drawn up behind, both arms pointed down its line of fire, the whole of it
    juddering on the thrust."""
    a = A(L, loop=True)
    w = lambda t: 2 * math.pi * t / L
    a.rot('oxuar', lambda t: R(16 + 2 * math.sin(w(t)), 0, 3 * math.sin(w(t))))
    a.pos('oxuar', lambda t: R(0, 3 * math.sin(2 * w(t)), 0))
    for leg, knee, s in (('right_leg', 'right_knee', 1), ('left_leg', 'left_knee', -1)):
        a.rot(leg, lambda t, s=s: R(-22 + 4 * math.sin(w(t) + s), 0, s * 6))
        a.rot(knee, lambda t, s=s: R(64 + 6 * math.sin(w(t) + s), 0, 0))
    for arm, bow, s in (('right_arm', 'right_elbow', 1), ('left_arm', 'left_elbow', -1)):
        a.rot(arm, lambda t, s=s: R(-58 + 3 * math.sin(4 * w(t) + s), 0, s * 10))
        a.rot(bow, lambda t: R(-14, 0, 0))
    a.rot('head', lambda t: R(22, 0, 0))
    return a


def k_rod(r, L=1.6):
    """The lightning rod: the right fist is driven straight up (0-0.55), the bolt takes it at 0.7 and the whole frame locks and shudders, then it
    brings the charged fist down in front of its face."""
    a = A(L)
    up = lambda t: env(t, [(0, 0), (0.5, 1), (1.1, 1), (L, 0)])
    hit = lambda t: math.exp(-(t - 0.7) * 3.5) * math.sin((t - 0.7) * 70) if t >= 0.7 else 0.0
    a.rot('right_arm', lambda t: R(-172 * up(t) + 5 * hit(t), 0, 6 * up(t)))
    a.rot('right_elbow', lambda t: R(-6 * up(t), 0, 0))
    a.rot('left_arm', lambda t: R(14 * up(t) + 5 * hit(t), 0, -22 * up(t)))
    a.rot('upper_torso', lambda t: R(-10 * up(t) + 3 * hit(t), 0, 3 * hit(t)))
    a.rot('head', lambda t: R(-26 * up(t) + 4 * hit(t), 0, 0))
    a.rot('jaw', lambda t: R(18 * up(t), 0, 0))
    a.rot('right_leg', lambda t: R(-8 * up(t), 0, 4 * up(t)))
    a.rot('left_leg', lambda t: R(8 * up(t), 0, -4 * up(t)))
    a.pos('oxuar', lambda t: R(0, -2 * up(t) + 1.5 * hit(t), 0))
    return a


def k_eject(r, L=1.6):
    """The captain bails: the mech staggers back with its arms thrown wide (0-0.4), the head snaps back as the seat goes (0.5: the head is hidden
    from then), and the frame sags forward, arms hanging, before it comes up again without him."""
    a = A(L)
    back = lambda t: env(t, [(0, 0), (0.38, 1), (0.55, 1), (0.8, 0), (L, 0)])
    sag = lambda t: env(t, [(0, 0), (0.55, 0), (0.85, 1), (1.3, 1), (L, 0)])
    a.rot('upper_torso', lambda t: R(-20 * back(t) + 34 * sag(t), 0, 4 * math.sin(t * 9) * sag(t)))
    a.rot('head', lambda t: R(-50 * back(t), 0, 0))
    for arm, s in (('right_arm', 1), ('left_arm', -1)):
        a.rot(arm, lambda t, s=s: R(-30 * back(t) + 30 * sag(t), 0, s * (60 * back(t) + 6 * sag(t))))
    for knee in ('right_knee', 'left_knee'):
        a.rot(knee, lambda t: R(26 * sag(t), 0, 0))
    for leg in ('right_leg', 'left_leg'):
        a.rot(leg, lambda t: R(-14 * sag(t), 0, 0))
    a.pos('oxuar', lambda t: R(0, -5 * sag(t), 4 * back(t)))
    return a


# ---- Vissiyah (docs/KOTM_OVERHAUL.md): wings left_wing/right_wing (outer joints bone2/bone), tail tail..tail_5, arms left_arm/right_arm.

VTAIL = ['tail', 'tail_2', 'tail_3', 'tail_4', 'tail_5']


def k_spines(r, L=1.5):
    """The tail spines loosed: she drops her chest and the tail is drawn up and back over her (0-0.6), then cracked forward over her head joint by
    joint (0.6-0.75; the spines leave at 0.7), and it comes down behind her again."""
    a = A(L)
    for i, bone in enumerate(VTAIL):
        d = i * 0.03
        up = lambda t, d=d: env(t, [(0, 0), (0.55 + d, 1), (0.62 + d, 1), (0.76 + d, -0.5), (1.0, -0.3), (L, 0)])
        a.rot(bone, lambda t, up=up, i=i: R((16 + 3 * i) * up(t), 0, 0))
    low = lambda t: env(t, [(0, 0), (0.5, 1), (0.9, 1), (L, 0)])
    a.rot('upper_body', lambda t: R(22 * low(t), 0, 0))
    a.rot('neck', lambda t: R(-16 * low(t), 0, 0))
    a.rot('jaw', lambda t: R(24 * low(t), 0, 0))
    a.pos('root', lambda t: R(0, -8 * low(t), 0))
    for arm, s in (('right_arm', 1), ('left_arm', -1)):
        a.rot(arm, lambda t, s=s: R(-30 * low(t), 0, s * 20 * low(t)))
    for wing, s in (('left_wing', -1), ('right_wing', 1)):
        a.rot(wing, lambda t, s=s: R(0, s * 22 * low(t), 0))
    return a


def k_recall(r, L=1.2):
    """Calling the spines home: both arms thrown out toward them (0-0.3), then dragged back to her chest as she leans away (0.4-0.6)."""
    a = A(L)
    out = lambda t: env(t, [(0, 0), (0.28, 1), (0.4, 1), (0.6, 0), (L, 0)])
    pull = lambda t: env(t, [(0, 0), (0.4, 0), (0.6, 1), (0.9, 1), (L, 0)])
    for arm, s in (('right_arm', 1), ('left_arm', -1)):
        a.rot(arm, lambda t, s=s: R(-88 * out(t) - 30 * pull(t), 0, s * (26 * out(t) - 10 * pull(t))))
    a.rot('upper_body', lambda t: R(12 * out(t) - 16 * pull(t), 0, 0))
    a.rot('neck', lambda t: R(-8 * out(t) + 10 * pull(t), 0, 0))
    a.rot('jaw', lambda t: R(20 * pull(t), 0, 0))
    for i, bone in enumerate(VTAIL):
        a.rot(bone, lambda t, i=i: R(0, 8 * math.sin(t * 9 - i) * pull(t), 0))
    return a


def k_mend(r, L=5.0):
    """Mending: she sinks down and folds both wings forward round herself (0-0.8), head tucked under them, and stays so, breathing slowly, until
    she opens them again (the last 0.6)."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.8, 1), (L - 0.6, 1), (L, 0)])
    br = lambda t: math.sin(t * 2.2) * k(t)
    for wing, tip, s in (('left_wing', 'bone2', -1), ('right_wing', 'bone', 1)):
        a.rot(wing, lambda t, s=s: R(0, s * (-78 * k(t) + 3 * br(t)), s * 10 * k(t)))
        a.rot(tip, lambda t, s=s: R(0, s * -40 * k(t), 0))
    a.rot('upper_body', lambda t: R(26 * k(t) + 2 * br(t), 0, 0))
    a.rot('neck', lambda t: R(30 * k(t), 0, 0))
    a.rot('head', lambda t: R(18 * k(t), 0, 0))
    a.pos('root', lambda t: R(0, -16 * k(t) + 1.5 * br(t), 0))
    for arm, s in (('right_arm', 1), ('left_arm', -1)):
        a.rot(arm, lambda t, s=s: R(-50 * k(t), s * -30 * k(t), 0))
    for leg in ('left_leg', 'right_leg'):
        a.rot(leg, lambda t: R(-18 * k(t), 0, 0))
    for i, bone in enumerate(VTAIL):
        a.rot(bone, lambda t, i=i: R(0, 14 * k(t), 0))
    return a


def k_broken(r, L=3.0):
    """The mending broken: the wings are thrown open and back, her head whips up and aside (0-0.3), and she reels with her jaw hanging (to L-0.6)."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.25, 1), (L - 0.6, 1), (L, 0)])
    sway = lambda t: math.sin(t * 4) * k(t)
    for wing, s in (('left_wing', -1), ('right_wing', 1)):
        a.rot(wing, lambda t, s=s: R(0, s * 30 * k(t), s * (-16 * k(t)) + 8 * sway(t)))
    a.rot('upper_body', lambda t: R(-14 * k(t) + 4 * sway(t), 0, 6 * sway(t)))
    a.rot('neck', lambda t: R(-26 * k(t), 16 * sway(t), 0))
    a.rot('head', lambda t: R(-10 * k(t), 0, 12 * sway(t)))
    a.rot('jaw', lambda t: R(28 * k(t), 0, 0))
    for arm, s in (('right_arm', 1), ('left_arm', -1)):
        a.rot(arm, lambda t, s=s: R(-12 * k(t), 0, s * 34 * k(t) + 8 * sway(t)))
    for i, bone in enumerate(VTAIL):
        a.rot(bone, lambda t, i=i: R(3 * k(t), 9 * math.sin(t * 4 - i * 0.6) * k(t), 0))
    return a


def k_buffet(r, L=1.5):
    """The wing buffet: both wings hauled back and high as she rears (0-0.6), then clapped forward together (0.62-0.75; the gust goes at 0.7)."""
    a = A(L)
    back = lambda t: env(t, [(0, 0), (0.55, 1), (0.62, 1), (0.76, 0), (L, 0)])
    clap = lambda t: env(t, [(0, 0), (0.62, 0), (0.76, 1), (1.05, 0.8), (L, 0)])
    for wing, tip, s in (('left_wing', 'bone2', -1), ('right_wing', 'bone', 1)):
        a.rot(wing, lambda t, s=s: R(0, s * (34 * back(t) - 62 * clap(t)), s * -14 * back(t)))
        a.rot(tip, lambda t, s=s: R(0, s * (10 * back(t) - 24 * clap(t)), 0))
    a.rot('upper_body', lambda t: R(-18 * back(t) + 20 * clap(t), 0, 0))
    a.rot('neck', lambda t: R(-10 * back(t) + 4 * clap(t), 0, 0))
    a.rot('jaw', lambda t: R(30 * clap(t), 0, 0))
    a.pos('root', lambda t: R(0, 4 * back(t) - 6 * clap(t), 0))
    for arm, s in (('right_arm', 1), ('left_arm', -1)):
        a.rot(arm, lambda t, s=s: R(-20 * back(t) - 40 * clap(t), 0, s * 30 * back(t)))
    return a


def k_strafe(r, L=1.0):
    """Breathing straight down in flight (a loop over `fly`'s own beat): neck and head hung down under her, jaw wide, arms swept back."""
    a = A(L, loop=True)
    w = lambda t: 2 * math.pi * t / L
    for wing, s in (('left_wing', -1), ('right_wing', 1)):
        a.rot(wing, lambda t, s=s: R(0, 0, s * (-8 + 30 * math.sin(w(t)))))
    a.rot('root', lambda t: R(24, 0, 0))
    a.pos('root', lambda t: R(0, 5 * math.sin(w(t)), 0))
    a.rot('neck', lambda t: R(38 + 2 * math.sin(w(t) * 6), 0, 0))
    a.rot('head', lambda t: R(26, 0, 0))
    a.rot('jaw', lambda t: R(38, 0, 0))
    for arm, s in (('right_arm', 1), ('left_arm', -1)):
        a.rot(arm, lambda t, s=s: R(40, 0, s * 16))
    for leg in ('left_leg', 'right_leg'):
        a.rot(leg, lambda t: R(40, 0, 0))
    for i, bone in enumerate(VTAIL):
        a.rot(bone, lambda t, i=i: R(-5, 6 * math.sin(w(t) - i * 0.7), 0))
    return a


# ---- the Anglopine (docs/KOTM_OVERHAUL.md): a squat quilled body on four short limbs (left_arm/right_arm before, left_leg/right_leg behind).

def k_onback(r, L=4.0):
    """Thrown onto its back by a wall: it goes over sideways (0-0.4), lies belly up with all four limbs kicking, rocks, and rights itself (the last 0.7)."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.4, 1), (L - 0.7, 1), (L, 0)])
    rock = lambda t: math.sin(t * 5) * k(t)
    a.rot('root', lambda t: R(0, 0, 172 * k(t) + 9 * rock(t)))
    a.pos('root', lambda t: R(0, 26 * k(t), 0))
    for i, limb in enumerate(['left_arm', 'right_arm', 'left_leg', 'right_leg']):
        a.rot(limb, lambda t, i=i: R(34 * math.sin(t * 11 + i * 1.7) * k(t), 0, 0))
    a.rot('jaw', lambda t: R(22 * k(t), 0, 0))
    a.rot('tail', lambda t: R(0, 18 * rock(t), 0))
    return a


def k_lure(r, L=5.0):
    """The lure: it crouches flat, head low and still, jaw just open, only its tail tip moving (held from 0.5 to L-0.5)."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.5, 1), (L - 0.4, 1), (L, 0)])
    a.pos('root', lambda t: R(0, -7 * k(t), 0))
    a.rot('head', lambda t: R(14 * k(t), 0, 0))
    a.rot('jaw', lambda t: R(12 * k(t), 0, 0))
    for limb, s in (('left_arm', -1), ('right_arm', 1), ('left_leg', -1), ('right_leg', 1)):
        a.rot(limb, lambda t, s=s: R(0, 0, s * 24 * k(t)))
    a.rot('lower_tail', lambda t: R(0, 20 * math.sin(t * 3) * k(t), 0))
    return a


def k_burrow(r, L=1.2):
    """Going under: the forelimbs dig (0-0.6) as the head goes down, and the whole body sinks out of sight (0.5-1.1); it stays under at the end."""
    a = A(L)
    dig = lambda t: env(t, [(0, 0), (0.15, 1), (0.9, 1), (L, 1)])
    sink = lambda t: env(t, [(0, 0), (0.4, 0), (1.1, 1), (L, 1)])
    a.rot('root', lambda t: R(30 * dig(t), 0, 0))
    a.pos('root', lambda t: R(0, -96 * sink(t), 0))
    a.rot('left_arm', lambda t: R(-50 * math.sin(t * 26) * dig(t), 0, 0))
    a.rot('right_arm', lambda t: R(50 * math.sin(t * 26) * dig(t), 0, 0))
    a.rot('head', lambda t: R(20 * dig(t), 0, 0))
    return a


def k_emerge(r, L=1.4):
    """Coming up under the target: it bursts from below jaws first and rearing (0-0.2), hangs at the top of it (0.35), and drops onto its feet."""
    a = A(L)
    up = lambda t: env(t, [(0, 1), (0.2, 0), (L, 0)])
    rear = lambda t: env(t, [(0, 1), (0.35, 1), (0.7, 0), (L, 0)])
    a.pos('root', lambda t: R(0, -96 * up(t) + 10 * rear(t), 0))
    a.rot('root', lambda t: R(-50 * rear(t), 0, 0))
    a.rot('jaw', lambda t: R(36 * rear(t), 0, 0))
    a.rot('head', lambda t: R(-16 * rear(t), 0, 0))
    for limb, s in (('left_arm', -1), ('right_arm', 1)):
        a.rot(limb, lambda t, s=s: R(-60 * rear(t), 0, s * 20 * rear(t)))
    a.rot('tail', lambda t: R(20 * rear(t), 0, 0))
    return a


def k_bristle(r, L=3.2):
    """Bristling: it hunches and the whole quilled body swells and shivers (0.3 to L-0.4), head pulled in, then it lets the breath go."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.3, 1), (L - 0.4, 1), (L, 0)])
    a.scl('body', lambda t: [1 + (0.16 + 0.03 * math.sin(t * 45)) * k(t)] * 3)
    a.rot('body', lambda t: R(8 * k(t), 0, 2.5 * math.sin(t * 38) * k(t)))
    a.pos('root', lambda t: R(0, -4 * k(t), 0))
    a.rot('head', lambda t: R(16 * k(t), 0, 0))
    for limb, s in (('left_arm', -1), ('right_arm', 1), ('left_leg', -1), ('right_leg', 1)):
        a.rot(limb, lambda t, s=s: R(0, 0, s * 16 * k(t)))
    return a


# ---- the Titanosalmon (docs/KOTM_OVERHAUL.md): a fish on legs: body, neck, head, jaw, a tail of four joints (tail..tail4), small arms.

STAIL = ['tail', 'tail2', 'tail3', 'tail4']


def k_tailslap(r, L=1.4):
    """The tail slap: it swings its whole length side on (0-0.5), the tail cocked the far way, then the tail comes round flat and hard, root to tip
    (0.5-0.7; it strikes at 0.6), and it turns back to face."""
    a = A(L)
    turn = lambda t: env(t, [(0, 0), (0.45, 1), (0.85, 1), (L, 0)])
    a.rot('salmon', lambda t: R(0, 80 * turn(t), 0))
    for i, bone in enumerate(STAIL):
        d = i * 0.03
        w = lambda t, d=d: env(t, [(0, 0), (0.45 + d, -1), (0.52 + d, -1), (0.66 + d, 1), (0.9, 0.6), (L, 0)])
        a.rot(bone, lambda t, w=w, i=i: R(0, (20 + 5 * i) * w(t), 0))
    a.rot('neck', lambda t: R(0, -40 * turn(t), 0))
    a.rot('jaw', lambda t: R(20 * turn(t), 0, 0))
    return a


def k_dive(r, L=1.2):
    """Diving into its tide: head down, tail up, and gone under (it stays under at the end)."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.5, 1), (L, 1)])
    sink = lambda t: env(t, [(0, 0), (0.35, 0), (1.0, 1), (L, 1)])
    a.rot('salmon', lambda t: R(46 * k(t), 0, 0))
    a.pos('salmon', lambda t: R(0, 10 * math.sin(math.pi * min(1, t / 0.5)) - 110 * sink(t), 0))
    for i, bone in enumerate(STAIL):
        a.rot(bone, lambda t, i=i: R(0, 16 * math.sin(t * 20 - i) * k(t), 0))
    return a


def k_breach(r, L=1.8):
    """The breach: it comes up out of the tide arched like a leaping salmon, jaws wide (0-0.3), turns over at the top (0.6) and comes down belly
    first (1.0), flat on what is under it."""
    a = A(L)
    arch = lambda t: env(t, [(0, -1), (0.3, -0.6), (0.65, 0.2), (0.95, 1), (1.3, 0.3), (L, 0)])
    a.rot('salmon', lambda t: R(52 * arch(t), 0, 0))
    a.rot('neck', lambda t: R(-18 * abs(arch(t)), 0, 0))
    a.rot('jaw', lambda t: R(34 * env(t, [(0, 1), (0.9, 1), (1.1, 0)]), 0, 0))
    for i, bone in enumerate(STAIL):
        a.rot(bone, lambda t, i=i: R(-12 * arch(t), 14 * math.sin(t * 16 - i * 0.8) * env(t, [(0, 1), (1.0, 1), (1.2, 0)]), 0))
    for limb in ('left_arm', 'right_arm', 'left_leg', 'right_leg'):
        a.rot(limb, lambda t: R(40 * env(t, [(0, 1), (1.0, 1), (1.3, 0)]), 0, 0))
    return a


def k_jet(r, L=3.0):
    """The jet: it plants itself, neck out and level, jaw open, cheeks pumping (0.4 to L-0.4)."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.4, 1), (L - 0.4, 1), (L, 0)])
    pump = lambda t: math.sin(t * 24) * k(t)
    a.rot('neck', lambda t: R(-8 * k(t) + pump(t), 0, 0))
    a.pos('neck', lambda t: R(0, 0, -4 * k(t) + 1.2 * pump(t)))
    a.rot('jaw', lambda t: R(30 * k(t) + 3 * pump(t), 0, 0))
    a.pos('salmon', lambda t: R(0, -3 * k(t), 2 * k(t) + 0.6 * pump(t)))
    for limb, s in (('left_leg', -1), ('right_leg', 1)):
        a.rot(limb, lambda t, s=s: R(-14 * k(t), 0, s * 12 * k(t)))
    for i, bone in enumerate(STAIL):
        a.rot(bone, lambda t, i=i: R(0, 8 * math.sin(t * 5 - i) * k(t), 0))
    return a


def k_strand(r, L=4.0):
    """Stranded when its tide drains: it goes over on its side (0-0.4) and flops, tail and head beating the ground by turns, gills heaving, until it
    gets its legs under it (the last 0.7)."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.4, 1), (L - 0.7, 1), (L, 0)])
    flop = lambda t: math.sin(t * 9) * k(t)
    a.rot('salmon', lambda t: R(0, 0, 82 * k(t) + 6 * flop(t)))
    a.pos('salmon', lambda t: R(0, 4 * k(t) + 3 * abs(flop(t)), 0))
    for i, bone in enumerate(STAIL):
        a.rot(bone, lambda t, i=i: R(0, (18 + 5 * i) * math.sin(t * 9 - i * 0.5) * k(t), 0))
    a.rot('neck', lambda t: R(0, -16 * flop(t), 0))
    a.rot('jaw', lambda t: R(18 * k(t) + 12 * max(0, math.sin(t * 6)) * k(t), 0, 0))
    for limb in ('left_arm', 'right_arm', 'left_leg', 'right_leg'):
        a.rot(limb, lambda t: R(30 * math.sin(t * 13) * k(t), 0, 0))
    return a


def k_spawn(r, L=2.0):
    """Laying its roe: it squats low over the water, tail lifted and shivering (0.4 to L-0.5)."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.4, 1), (L - 0.5, 1), (L, 0)])
    a.pos('salmon', lambda t: R(0, -7 * k(t), 0))
    a.rot('salmon', lambda t: R(-10 * k(t), 0, 0))
    for i, bone in enumerate(STAIL):
        a.rot(bone, lambda t, i=i: R(8 * k(t), 6 * math.sin(t * 30 - i) * k(t), 0))
    for limb, s in (('left_leg', -1), ('right_leg', 1)):
        a.rot(limb, lambda t, s=s: R(-20 * k(t), 0, s * 18 * k(t)))
    a.rot('jaw', lambda t: R(14 * k(t), 0, 0))
    return a


# ---- the Anguirus (docs/KOTM_OVERHAUL.md): an armoured sniffer on six legs (left_leg, left_leg2, left_leg3 and the right ones), head with a nose, tail and tail_2.

ALEGS = [('left_leg', -1, 0), ('left_leg2', -1, 1), ('left_leg3', -1, 2), ('right_leg', 1, 0), ('right_leg2', 1, 1), ('right_leg3', 1, 2)]


def k_sniff(r, L=1.6):
    """Sniffing the target out: nose to the ground and swept side to side (0.2-1.2), ears pricked, then the head comes up at it."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.25, 1), (1.15, 1), (1.35, -0.4), (L, 0)])
    a.rot('head', lambda t: R(26 * k(t), 22 * math.sin(t * 9) * max(0, k(t)), 0))
    a.rot('nose', lambda t: R(8 * math.sin(t * 40) * max(0, k(t)), 0, 0))
    a.rot('left_ear', lambda t: R(0, 0, -24 * max(0, k(t))))
    a.rot('right_ear', lambda t: R(0, 0, 24 * max(0, k(t))))
    a.pos('root', lambda t: R(0, -3 * max(0, k(t)), 0))
    return a


def k_spoil(r, L=1.8):
    """Digging out its spoil: the front legs scrabble under its lowered head (0-0.9), then the head is thrown up and forward (1.0-1.15; the geode
    leaves at 1.1)."""
    a = A(L)
    dig = lambda t: env(t, [(0, 0), (0.2, 1), (0.9, 1), (1.05, 0), (L, 0)])
    toss = lambda t: env(t, [(0, 0), (0.95, 0), (1.12, 1), (1.4, 0.5), (L, 0)])
    a.rot('head', lambda t: R(30 * dig(t) - 46 * toss(t), 0, 0))
    a.rot('mouth', lambda t: R(22 * toss(t), 0, 0))
    a.rot('left_leg', lambda t: R(-46 * math.sin(t * 28) * dig(t), 0, 0))
    a.rot('right_leg', lambda t: R(46 * math.sin(t * 28) * dig(t), 0, 0))
    a.rot('body', lambda t: R(8 * dig(t) - 12 * toss(t), 0, 0))
    a.rot('tail', lambda t: R(-10 * toss(t), 0, 0))
    return a


def k_under(r, L=1.2):
    """Going under nose first: the front legs dig, the rump tips up, and it is gone (it stays under at the end)."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.4, 1), (L, 1)])
    sink = lambda t: env(t, [(0, 0), (0.35, 0), (1.05, 1), (L, 1)])
    a.rot('root', lambda t: R(34 * k(t), 0, 0))
    a.pos('root', lambda t: R(0, -90 * sink(t), -14 * sink(t)))
    a.rot('left_leg', lambda t: R(-50 * math.sin(t * 28) * k(t), 0, 0))
    a.rot('right_leg', lambda t: R(50 * math.sin(t * 28) * k(t), 0, 0))
    return a


def k_surface(r, L=1.4):
    """Coming up behind the target: out of the ground rearing on its hind legs (0-0.25), and down with both front feet (0.5: the blow)."""
    a = A(L)
    up = lambda t: env(t, [(0, 1), (0.22, 0), (L, 0)])
    rear = lambda t: env(t, [(0, 0.6), (0.3, 1), (0.42, 1), (0.52, -0.2), (0.8, -0.2), (L, 0)])
    a.pos('root', lambda t: R(0, -90 * up(t) + 8 * max(0, rear(t)), 0))
    a.rot('root', lambda t: R(-40 * rear(t), 0, 0))
    a.rot('head', lambda t: R(20 * max(0, rear(t)), 0, 0))
    a.rot('mouth', lambda t: R(24 * max(0, rear(t)), 0, 0))
    for leg, s, row in ALEGS:
        if row == 0:
            a.rot(leg, lambda t: R(-50 * max(0, rear(t)), 0, 0))
    return a


def k_tipped(r, L=4.5):
    """Tipped into its own pit: it pitches over its nose and lies on its back (0-0.5), belly showing, six legs working at the air, and heaves
    itself over again (the last 0.8)."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.5, 1), (L - 0.8, 1), (L, 0)])
    rock = lambda t: math.sin(t * 4.5) * k(t)
    a.rot('root', lambda t: R(0, 0, 176 * k(t) + 8 * rock(t)))
    a.pos('root', lambda t: R(0, 34 * k(t), 0))
    for leg, s, row in ALEGS:
        a.rot(leg, lambda t, s=s, row=row: R(36 * math.sin(t * 10 + row * 2 + s) * k(t), 0, s * 14 * k(t)))
    a.rot('head', lambda t: R(-20 * k(t), 14 * rock(t), 0))
    a.rot('mouth', lambda t: R(22 * k(t), 0, 0))
    a.rot('tail', lambda t: R(0, 20 * rock(t), 0))
    return a


def k_backspines(r, L=1.2):
    """The back spines loosed at what is behind it: it drops its nose and throws its rump up (0-0.4), the tail cocked over its back, and bucks
    (0.45: they go)."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.38, 1), (0.6, 1), (L, 0)])
    buck = lambda t: math.exp(-(t - 0.45) * 8) * math.sin((t - 0.45) * 40) if t >= 0.45 else 0.0
    a.rot('root', lambda t: R(22 * k(t) + 5 * buck(t), 0, 0))
    a.pos('root', lambda t: R(0, 5 * k(t), 0))
    a.rot('tail', lambda t: R(40 * k(t), 0, 0))
    a.rot('tail_2', lambda t: R(30 * k(t), 0, 0))
    a.rot('head', lambda t: R(16 * k(t), 0, 0))
    for leg, s, row in ALEGS:
        if row == 2:
            a.rot(leg, lambda t: R(-22 * k(t), 0, 0))
    return a


# ---- the Nostarion (docs/KOTM_OVERHAUL.md): a stag: neck, head with left_antler/right_antler, front legs left_leg/right_leg (knees left_knee/right_knee), hind legs back_left_leg/back_right_leg.

def k_antler(r, L=1.2):
    """The antler toss: the head goes down between the forelegs, antlers level with the ground (0-0.45), then is thrown up and back (0.5-0.62: the
    scoop lands at 0.5), forefeet leaving the ground with it."""
    a = A(L)
    low = lambda t: env(t, [(0, 0), (0.42, 1), (0.5, 1), (0.6, 0), (L, 0)])
    up = lambda t: env(t, [(0, 0), (0.5, 0), (0.62, 1), (0.85, 0.7), (L, 0)])
    a.rot('neck', lambda t: R(58 * low(t) - 40 * up(t), 0, 0))
    a.rot('head', lambda t: R(30 * low(t) - 24 * up(t), 0, 0))
    a.rot('upper_Body', lambda t: R(8 * low(t) - 14 * up(t), 0, 0))
    a.pos('upper_Body', lambda t: R(0, -3 * low(t) + 4 * up(t), -3 * low(t)))
    for leg, knee in (('left_leg', 'left_knee'), ('right_leg', 'right_knee')):
        a.rot(leg, lambda t: R(14 * low(t) - 30 * up(t), 0, 0))
        a.rot(knee, lambda t: R(40 * up(t), 0, 0))
    a.rot('tail', lambda t: R(-20 * up(t), 0, 0))
    return a


def k_plant(r, L=1.6):
    """Planting: it rears (0-0.5) and brings both front hooves down together (0.7: the sapling is set), head bowed over the place."""
    a = A(L)
    rear = lambda t: env(t, [(0, 0), (0.5, 1), (0.62, 1), (0.72, -0.25), (1.1, -0.25), (L, 0)])
    a.rot('upper_Body', lambda t: R(-32 * max(0, rear(t)) + 30 * max(0, -rear(t)), 0, 0))
    a.pos('upper_Body', lambda t: R(0, 6 * max(0, rear(t)), 0))
    for leg, knee in (('left_leg', 'left_knee'), ('right_leg', 'right_knee')):
        a.rot(leg, lambda t: R(-46 * max(0, rear(t)), 0, 0))
        a.rot(knee, lambda t: R(50 * max(0, rear(t)), 0, 0))
    a.rot('neck', lambda t: R(-10 * max(0, rear(t)) + 90 * max(0, -rear(t)), 0, 0))
    return a


def k_snare(r, L=1.2):
    """Calling the roots: one fore hoof lifted high (0-0.4) and struck down (0.5), the head turned along the ground toward the target."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.4, 1), (0.5, -0.2), (0.8, -0.2), (L, 0)])
    a.rot('right_leg', lambda t: R(-60 * max(0, k(t)), 0, 0))
    a.rot('right_knee', lambda t: R(70 * max(0, k(t)), 0, 0))
    a.rot('neck', lambda t: R(30 * abs(k(t)), 0, 0))
    a.pos('upper_Body', lambda t: R(0, -2 * max(0, -k(t)) * 5, 0))
    return a


def k_reel(r, L=2.0):
    """A tree of its grove felled: it throws its head up and staggers sideways on buckling legs (to L-0.5)."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.25, 1), (L - 0.5, 1), (L, 0)])
    sway = lambda t: math.sin(t * 5) * k(t)
    a.rot('neck', lambda t: R(-34 * k(t), 14 * sway(t), 0))
    a.rot('head', lambda t: R(-10 * k(t), 0, 10 * sway(t)))
    a.rot('upper_Body', lambda t: R(0, 0, 7 * sway(t)))
    a.pos('upper_Body', lambda t: R(3 * sway(t), -5 * k(t), 0))
    for knee in ('left_knee', 'right_knee', 'back_leg_knee', 'back_right_knee'):
        a.rot(knee, lambda t: R(22 * k(t), 0, 0))
    for leg in ('left_leg', 'right_leg', 'back_left_leg', 'back_right_leg'):
        a.rot(leg, lambda t: R(-12 * k(t), 0, 0))
    return a


# ---- the two Nectras (docs/KOTM_OVERHAUL.md): one body (antennae left_antenna/right_antenna, forelegs l_leg_1/r_leg_1, thorax, stinger, four wings), so no pose of one is the other's.

def _hover(a, L, amp=1.0):
    for wing, s in (('left_wing', -1), ('right_wing', 1), ('left_low_wing', -1), ('right_low_wing', 1)):
        a.rot(wing, lambda t, s=s: R(0, 0, s * 26 * amp * math.sin(t * 60)))


def k_command(r, L=2.0):
    """The queen ordering her drones: reared upright in the air, both forelegs out and beating time (0.3 to L-0.4), antennae thrown forward."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.3, 1), (L - 0.4, 1), (L, 0)])
    _hover(a, L)
    a.rot('root', lambda t: R(-34 * k(t), 0, 0))
    a.rot('l_leg_1', lambda t: R(-60 * k(t) - 18 * math.sin(t * 12) * k(t), 0, -20 * k(t)))
    a.rot('r_leg_1', lambda t: R(-60 * k(t) + 18 * math.sin(t * 12) * k(t), 0, 20 * k(t)))
    a.rot('left_antenna', lambda t: R(40 * k(t), 0, 0))
    a.rot('right_antenna', lambda t: R(40 * k(t), 0, 0))
    a.rot('head', lambda t: R(20 * k(t), 0, 0))
    return a


def k_seal(r, L=1.4):
    """Sealing the target in comb: she curls, bringing the tip of her abdomen under and forward (0-0.5), and squirts (0.6), then straightens."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.5, 1), (0.7, 1), (L, 0)])
    jolt = lambda t: math.exp(-(t - 0.6) * 9) * math.sin((t - 0.6) * 40) if t >= 0.6 else 0.0
    _hover(a, L)
    a.rot('root', lambda t: R(-20 * k(t), 0, 0))
    a.rot('thorax', lambda t: R(-64 * k(t) + 6 * jolt(t), 0, 0))
    a.rot('head', lambda t: R(24 * k(t), 0, 0))
    for leg, s in (('l_leg_1', -1), ('r_leg_1', 1), ('l_leg_2', -1), ('r_leg_2', 1)):
        a.rot(leg, lambda t, s=s: R(-30 * k(t), 0, s * 14 * k(t)))
    return a


def k_stingdive(r, L=1.6):
    """The sting dive: she tips over nose up with her abdomen swung under her, stinger first (0-0.4), holds it through the fall (to 1.0), and wrenches
    herself off the planted stinger (1.1)."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.4, 1), (1.0, 1), (1.15, -0.3), (L, 0)])
    _hover(a, L, 0.5)
    a.rot('root', lambda t: R(-58 * k(t), 0, 0))
    a.rot('thorax', lambda t: R(-36 * max(0, k(t)), 0, 0))
    for wing, s in (('left_wing', -1), ('right_wing', 1)):
        a.rot(wing, lambda t, s=s: R(0, s * 40 * max(0, k(t)), 0))
    for leg in ('l_leg_1', 'r_leg_1', 'l_leg_2', 'r_leg_2', 'l_leg_3', 'r_leg_3'):
        a.rot(leg, lambda t: R(30 * max(0, k(t)), 0, 0))
    return a


def k_sigil(r, L=1.6):
    """The hexer drawing a sigil: she hangs head down over the ground, antennae pointed at it, and they trace a circle (0.3 to L-0.4)."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.3, 1), (L - 0.4, 1), (L, 0)])
    _hover(a, L)
    a.rot('root', lambda t: R(30 * k(t), 0, 0))
    a.rot('head', lambda t: R(30 * k(t), 0, 0))
    a.rot('left_antenna', lambda t: R(50 * k(t) + 14 * math.sin(t * 10) * k(t), 14 * math.cos(t * 10) * k(t), 0))
    a.rot('right_antenna', lambda t: R(50 * k(t) + 14 * math.sin(t * 10) * k(t), 14 * math.cos(t * 10) * k(t), 0))
    return a


def k_mirror(r, L=1.6):
    """The mirror: all four wings thrown wide and held still for a beat (0.3-0.6: the flash), the body drawn up small, then she is one of several."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.3, 1), (0.65, 1), (L, 0)])
    for wing, s in (('left_wing', -1), ('right_wing', 1), ('left_low_wing', -1), ('right_low_wing', 1)):
        a.rot(wing, lambda t, s=s: R(0, s * -30 * k(t), s * (40 * k(t) + 26 * math.sin(t * 60) * (1 - k(t)))))
    a.rot('root', lambda t: R(-24 * k(t), 0, 0))
    a.rot('thorax', lambda t: R(-30 * k(t), 0, 0))
    for leg, s in (('l_leg_1', -1), ('r_leg_1', 1), ('l_leg_2', -1), ('r_leg_2', 1), ('l_leg_3', -1), ('r_leg_3', 1)):
        a.rot(leg, lambda t, s=s: R(0, 0, s * 30 * k(t)))
    return a


def k_rays(r, L=3.0):
    """The antenna rays: head lowered, both antennae levelled at the target and juddering as the rays go (0.5 to L-0.4)."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.5, 1), (L - 0.4, 1), (L, 0)])
    kick = lambda t: math.sin(t * 50) * 3 * k(t)
    _hover(a, L)
    a.rot('head', lambda t: R(14 * k(t) + kick(t) * 0.4, 0, 0))
    a.rot('left_antenna', lambda t: R(62 * k(t) + kick(t), -8 * k(t), 0))
    a.rot('right_antenna', lambda t: R(62 * k(t) - kick(t), 8 * k(t), 0))
    a.rot('root', lambda t: R(8 * k(t), 0, 0))
    return a


# ---- the Lucimus (docs/KOTM_OVERHAUL.md): front tentacles RTen > bone31 > bone35 > bone34 and LTen > bone26 > bone27 > bone28; arms Larm/Rarm; Jaw.

def k_seize(r, L=3.4):
    """The tentacles: the front pair thrown forward and curled shut (0-0.4; they close at 0.4), then drawn up before its jaws and held, pulsing, as
    it feeds (to L-0.5), and let fall."""
    a = A(L)
    out = lambda t: env(t, [(0, 0), (0.3, 1), (0.42, 1), (0.7, 0.3), (L - 0.5, 0.3), (L, 0)])
    curl = lambda t: env(t, [(0, 0), (0.32, 0), (0.45, 1), (L - 0.5, 1), (L, 0)])
    feed = lambda t: math.sin(t * 9) * env(t, [(0, 0), (0.7, 0), (0.9, 1), (L - 0.5, 1), (L - 0.3, 0)])
    for root, chain, s in (('RTen', ['bone31', 'bone35', 'bone34'], 1), ('LTen', ['bone26', 'bone27', 'bone28'], -1)):
        a.rot(root, lambda t, s=s: R(-70 * out(t) - 36 * curl(t), s * -14 * curl(t), 0))
        for i, b in enumerate(chain):
            a.rot(b, lambda t, i=i, s=s: R((-10 - 6 * i) * out(t) + (34 + 10 * i) * curl(t) + 4 * feed(t), s * -10 * curl(t), 0))
    a.rot('neck4', lambda t: R(18 * curl(t), 0, 0))
    a.rot('head', lambda t: R(14 * curl(t) + 3 * feed(t), 0, 0))
    a.rot('Jaw', lambda t: R(26 * curl(t) + 8 * feed(t), 0, 0))
    a.rot('Larm', lambda t: R(0, 0, -24 * curl(t)))
    a.rot('Rarm', lambda t: R(0, 0, 24 * curl(t)))
    return a


def k_gate(r, L=3.2):
    """Firing through the gate: both arms flung wide to hold it open (0-0.5), the neck straightened and the jaws wide on it (0.6 to L-0.5), shaking."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.5, 1), (L - 0.5, 1), (L, 0)])
    fire = lambda t: math.sin(t * 46) * env(t, [(0, 0), (0.6, 0), (0.75, 1), (L - 0.6, 1), (L - 0.45, 0)])
    a.rot('Larm', lambda t: R(-40 * k(t), 0, -60 * k(t) + 2 * fire(t)))
    a.rot('Rarm', lambda t: R(-40 * k(t), 0, 60 * k(t) - 2 * fire(t)))
    a.rot('neck4', lambda t: R(-14 * k(t), 0, 0))
    a.rot('neck5', lambda t: R(-10 * k(t), 0, 0))
    a.rot('head', lambda t: R(10 * k(t) + 1.5 * fire(t), 0, 0))
    a.rot('Jaw', lambda t: R(34 * k(t), 0, 0))
    for root, s in (('RTen', 1), ('LTen', -1)):
        a.rot(root, lambda t, s=s: R(20 * k(t), s * 30 * k(t), 0))
    return a


# ---- round two (2026-11-10): the poses of the new signature moves (docs/KOTM_OVERHAUL.md, "Round two")

def k_sow(r, L=1.8):
    """Grumpzilla sowing its bells: it rears (0-0.5), drives both fists down into the ground (0.6; the bells come up at 0.65), holds them there while
    the sculk spreads, head cocked listening, and pulls them out."""
    a = A(L)
    up = lambda t: env(t, [(0, 0), (0.45, 1), (0.6, 0), (L, 0)])
    down = lambda t: env(t, [(0, 0), (0.45, 0), (0.6, 1), (L - 0.4, 1), (L, 0)])
    a.rot('upper_body', lambda t: R(-16 * up(t) + 34 * down(t), 0, 0))
    a.pos('grumps', lambda t: R(0, 3 * up(t) - 6 * down(t), 0))
    for arm, s in (('left_arm', -1), ('right_arm', 1)):
        a.rot(arm, lambda t, s=s: R(-110 * up(t) - 40 * down(t), 0, s * 12 * up(t)))
    a.rot('neck', lambda t: R(-10 * up(t) - 12 * down(t), 0, 0))
    a.rot('head', lambda t: R(0, 0, 18 * down(t) * env(t, [(0, 0), (0.9, 0), (1.1, 1), (L, 1)])))
    for leg, knee in (('left_leg', 'left_knee'), ('right_leg', 'right_knee')):
        a.rot(leg, lambda t: R(-24 * down(t), 0, 0))
        a.rot(knee, lambda t: R(34 * down(t), 0, 0))
    for i, b in enumerate(['tail', 'tail2', 'tail3', 'tail4']):
        a.rot(b, lambda t, i=i: R(-8 * up(t) + 6 * down(t), 0, 0))
    return a


def k_snatch(r, L=1.0):
    """Vissiyah carrying her prey (a loop over her flight): legs drawn up and clenched under her, neck curled down to watch it, wings beating hard."""
    a = A(L, loop=True)
    w = lambda t: 2 * math.pi * t / L
    for wing, s in (('left_wing', -1), ('right_wing', 1)):
        a.rot(wing, lambda t, s=s: R(0, 0, s * (-4 + 38 * math.sin(w(t)))))
    a.rot('root', lambda t: R(12, 0, 0))
    a.pos('root', lambda t: R(0, 4 * math.sin(w(t)), 0))
    for leg in ('left_leg', 'right_leg'):
        a.rot(leg, lambda t: R(-50, 0, 0))
    a.rot('neck', lambda t: R(46, 0, 0))
    a.rot('head', lambda t: R(30, 0, 0))
    for arm, s in (('right_arm', 1), ('left_arm', -1)):
        a.rot(arm, lambda t, s=s: R(-30, 0, s * 10))
    for i, b in enumerate(VTAIL):
        a.rot(b, lambda t, i=i: R(-8, 4 * math.sin(w(t) - i * 0.6), 0))
    return a


def k_hook(r, L=2.6):
    """Jet Oxuwar's grapple: the right arm levelled and braced on the left (0-0.35), the recoil at 0.4 when the claw leaves; then, the line taut, the
    whole trunk wound round twice as it swings what it caught (0.6 to 2.2), and the arm flung out on the release."""
    a = A(L)
    aim = lambda t: env(t, [(0, 0), (0.35, 1), (L - 0.3, 1), (L, 0)])
    kick = lambda t: math.exp(-(t - 0.4) * 8) * math.sin((t - 0.4) * 30) if t >= 0.4 else 0.0
    spin = lambda t: env(t, [(0, 0), (0.6, 0), (2.2, 1), (L, 1)])
    a.rot('right_arm', lambda t: R(-88 * aim(t) - 12 * kick(t), 0, 0))
    a.rot('right_elbow', lambda t: R(4 * aim(t), 0, 0))
    a.rot('left_arm', lambda t: R(-60 * aim(t), 0, -30 * aim(t)))
    a.rot('left_elbow', lambda t: R(-40 * aim(t), 0, 0))
    a.rot('upper_torso', lambda t: R(4 * kick(t), -720 * spin(t) * (1 if t < 2.2 else 0) + 10 * aim(t), 0))
    a.rot('head', lambda t: R(0, -10 * aim(t), 0))
    for leg, knee, s in (('left_leg', 'left_knee', -1), ('right_leg', 'right_knee', 1)):
        a.rot(leg, lambda t, s=s: R(-14 * aim(t), 0, s * 8 * aim(t)))
        a.rot(knee, lambda t: R(22 * aim(t), 0, 0))
    return a


def k_club(r, L=3.4):
    """Kinghog's club: raised over the right shoulder in both hands (0-0.4), a forehand down and across (0.55), back up and a backhand (1.35), a
    third overhead into the ground (2.25), and the throw (3.0)."""
    a = A(L)
    hits = [(0.55, 1), (1.35, -1), (2.25, 0)]
    def arms(t):
        if t < 0.4:
            k = sm(t / 0.4)
            return -150 * k, 30 * k, -10 * k
        for (h, side), nxt in zip(hits, [1.0, 1.9, 2.8]):
            if t < h:
                p = sm((t - (h - 0.15)) / 0.15) if t > h - 0.15 else 0
                pre = -150 if side >= 0 else -130
                return pre + 170 * p, side * (30 - 70 * p) if side else 0, 0
            if t < nxt:
                q = sm((t - h) / (nxt - h))
                return 20 - 170 * q, (-40 * side + 0 * q) if side else 0, 0
        k = sm((t - 2.8) / 0.2) if t < 3.0 else 1
        return -170 + 150 * k, 0, 0
    for arm, s in (('right_arm', 1), ('left_arm', -1)):
        a.rot(arm, lambda t, s=s: R(arms(t)[0], arms(t)[1] * 0.5, s * 14))
    a.rot('body', lambda t: R(-8 * math.sin(t * 7.4) + 14 * env(t, [(0, 0), (2.1, 0), (2.3, 1), (2.6, 0)]), arms(t)[1] * 0.6, 0))
    a.rot('head', lambda t: R(8 * env(t, [(0, 0), (2.1, 0), (2.3, 1), (2.6, 0)]), 0, 0))
    for leg, s in (('left_leg', -1), ('right_leg', 1)):
        a.rot(leg, lambda t, s=s: R(s * 14 * math.sin(t * 3.7), 0, 0))
    return a


def k_guillotine(r, L=2.2):
    """The Dragan's guillotine: wings thrown up, all four sabers crossed overhead (0-0.6) as it rises; held over the mark; the drop (1.4) with the
    four blades brought down through the cross; crouched low after it (1.5-2.0)."""
    a = A(L)
    up = lambda t: env(t, [(0, 0), (0.6, 1), (1.3, 1), (1.42, 0), (L, 0)])
    down = lambda t: env(t, [(0, 0), (1.3, 0), (1.42, 1), (2.0, 1), (L, 0)])
    for arm, s in (('left_arm', -1), ('right_arm', 1), ('left_arm2', -1), ('right_arm2', 1)):
        a.rot(arm, lambda t, s=s: R(-160 * up(t) + 30 * down(t), 0, s * (-20 * up(t) + 50 * down(t))))
    for bow in ('l_bow', 'r_bow', 'l_bow2', 'r_bow2'):
        a.rot(bow, lambda t: R(-30 * up(t), 0, 0))
    for wing, s in (('left_wing', -1), ('right_wing', 1)):
        a.rot(wing, lambda t, s=s: R(-30 * up(t), 0, s * 50 * up(t) - s * 20 * down(t)))
    a.rot('upper_body', lambda t: R(-14 * up(t) + 38 * down(t), 0, 0))
    a.rot('head', lambda t: R(-10 * up(t) + 10 * down(t), 0, 0))
    a.pos('dragan', lambda t: R(0, -8 * down(t), 0))
    for leg, low in (('left_leg', 'lower_left_leg'), ('right_leg', 'lower_right_leg')):
        a.rot(leg, lambda t: R(-50 * down(t), 0, 0))
        a.rot(low, lambda t: R(70 * down(t), 0, 0))
    for i, b in enumerate(['tail3', 'tail2', 'tail', 'tail_tip']):
        a.rot(b, lambda t, i=i: R(-14 * up(t) + 10 * down(t), 0, 0))
    return a


def k_rear(r, L=1.8):
    """Nostarion rearing: forelegs up and pawing (0-0.7), antlers back; it comes down on them (0.8; the brambles rise) and drives its head low."""
    a = A(L)
    up = lambda t: env(t, [(0, 0), (0.6, 1), (0.78, 0), (L, 0)])
    slam = lambda t: env(t, [(0, 0), (0.7, 0), (0.82, 1), (1.3, 1), (L, 0)])
    paw = lambda t: math.sin(t * 16) * env(t, [(0, 0), (0.25, 0), (0.4, 1), (0.6, 1), (0.7, 0)])
    a.rot('upper_Body', lambda t: R(-38 * up(t) + 8 * slam(t), 0, 0))
    a.pos('upper_Body', lambda t: R(0, 6 * up(t) - 2 * slam(t), 0))
    for leg, knee, s in (('left_leg', 'left_knee', 1), ('right_leg', 'right_knee', -1)):
        a.rot(leg, lambda t, s=s: R(-50 * up(t) + 24 * s * paw(t) + 10 * slam(t), 0, 0))
        a.rot(knee, lambda t: R(60 * up(t), 0, 0))
    a.rot('back_left_leg', lambda t: R(30 * up(t), 0, 0))
    a.rot('back_right_leg', lambda t: R(30 * up(t), 0, 0))
    a.rot('neck', lambda t: R(-20 * up(t) + 40 * slam(t), 0, 0))
    a.rot('head', lambda t: R(-10 * up(t) + 16 * slam(t), 0, 0))
    a.rot('tail', lambda t: R(30 * up(t), 0, 0))
    return a


def k_heave(r, L=1.6):
    """Anguirus heaving the ground: nose down and shoving under (0-0.55), the whole front end thrown up and back (0.6; the slab flips), and down."""
    a = A(L)
    under = lambda t: env(t, [(0, 0), (0.5, 1), (0.6, 0), (L, 0)])
    lift = lambda t: env(t, [(0, 0), (0.52, 0), (0.66, 1), (1.0, 0.6), (L, 0)])
    a.rot('body', lambda t: R(14 * under(t) - 26 * lift(t), 0, 0))
    a.pos('body', lambda t: R(0, -2 * under(t) + 3 * lift(t), -3 * under(t)))
    a.rot('head', lambda t: R(30 * under(t) - 40 * lift(t), 0, 0))
    a.rot('mouth', lambda t: R(18 * lift(t), 0, 0))
    for leg, s in (('left_leg', 1), ('right_leg', 1)):
        a.rot(leg, lambda t: R(30 * under(t) - 40 * lift(t), 0, 0))
    for leg in ('left_leg3', 'right_leg3'):
        a.rot(leg, lambda t: R(-20 * under(t) + 18 * lift(t), 0, 0))
    a.rot('tail', lambda t: R(-10 * under(t) + 20 * lift(t), 0, 0))
    return a


def k_build(r, L=2.4):
    """The queen building her hive: hung tail down over the ground, abdomen pumping wax (0.3 to L-0.4), forelegs shaping it."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.3, 1), (L - 0.4, 1), (L, 0)])
    pump = lambda t: math.sin(t * 14) * k(t)
    _hover(a, L)
    a.rot('root', lambda t: R(-24 * k(t), 0, 0))
    a.rot('thorax', lambda t: R(50 * k(t) + 12 * pump(t), 0, 0))
    a.rot('stinger', lambda t: R(20 * k(t) + 10 * pump(t), 0, 0))
    a.rot('l_leg_1', lambda t: R(30 * k(t) + 20 * pump(t), 0, -10 * k(t)))
    a.rot('r_leg_1', lambda t: R(30 * k(t) - 20 * pump(t), 0, 10 * k(t)))
    a.rot('head', lambda t: R(24 * k(t), 0, 0))
    return a


def k_doom(r, L=2.0):
    """The hexer pronouncing the doom: drawn up tall, antennae crossed and pointed at the doomed (0.3-1.4), a shudder at 1.0 as the rune is set."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.3, 1), (L - 0.5, 1), (L, 0)])
    set_ = lambda t: math.exp(-(t - 1.0) * 6) * math.sin((t - 1.0) * 40) if t >= 1.0 else 0.0
    _hover(a, L, 1.3)
    a.rot('root', lambda t: R(-20 * k(t) + 4 * set_(t), 0, 0))
    a.rot('head', lambda t: R(-10 * k(t), 0, 0))
    a.rot('left_antenna', lambda t: R(-30 * k(t), 18 * k(t), 0))
    a.rot('right_antenna', lambda t: R(-30 * k(t), -18 * k(t), 0))
    a.rot('thorax', lambda t: R(30 * k(t), 0, 0))
    a.rot('l_leg_1', lambda t: R(-50 * k(t), 0, -30 * k(t)))
    a.rot('r_leg_1', lambda t: R(-50 * k(t), 0, 30 * k(t)))
    return a


def k_orrery(r, L=3.0):
    """The Lucimus setting its worlds turning: all four wings spread wide (0-0.6), both four-fingered arms raised and turning slowly round each other
    over its head, head thrown back (to L-0.5)."""
    a = A(L)
    k = lambda t: env(t, [(0, 0), (0.6, 1), (L - 0.5, 1), (L, 0)])
    turn = lambda t: math.sin(t * 3) * k(t)
    a.rot('Larm', lambda t: R(-140 * k(t) + 20 * turn(t), 0, -20 * k(t)))
    a.rot('Rarm', lambda t: R(-140 * k(t) - 20 * turn(t), 0, 20 * k(t)))
    for w, s in (('TopLeft', -1), ('BottomLeft', -1), ('TopRight', 1), ('BottomRight', 1)):
        a.rot(w, lambda t, s=s: R(0, s * -24 * k(t), s * 30 * k(t)))
    a.rot('neck4', lambda t: R(-18 * k(t), 0, 0))
    a.rot('head', lambda t: R(-24 * k(t), 0, 0))
    a.rot('Jaw', lambda t: R(16 * k(t), 0, 0))
    a.rot('upperhalf', lambda t: R(-10 * k(t), 0, 0))
    return a


# ---- round five (0.206, docs/KOTM_OVERHAUL.md): the physical blows. Each names its contact time; the Java KotmStrike contact tick is that x 20,
# checked by tools/kotm_contacts.py (the tick of fastest motion). Signs as above; a y rotation swings a back-pointing part (tail) to the right and so a
# front-pointing part (head, chest) to the left.

def sgn_env(t, keys):
    return env(t, keys)


def gz_rake(r, L=1.2):
    """Grumpzilla's claw rake: the right arm drawn up and out, the chest turned to its right (0-0.4), raked down and across its front to its left
    (0.4-0.55: the claws cross its middle at 0.5, tick 10), the chest following through, and back."""
    a = A(L)
    k = [(0, 0), (0.4, -1), (0.44, -1), (0.55, 1), (0.8, 0.85), (L, 0)]
    a.rot('right_arm', lambda t: R(-140 * max(0, -env(t, k)) - 35 * max(0, env(t, k)), 0, 30 * max(0, -env(t, k)) - 28 * max(0, env(t, k))))
    a.rot('left_arm', lambda t: R(-25 * max(0, -env(t, k)) + 15 * max(0, env(t, k)), 0, -12 * abs(env(t, k))))
    a.rot('upper_body', lambda t: R(-6 * max(0, -env(t, k)) + 12 * max(0, env(t, k)), 20 * env(t, k), 0))
    a.rot('body', lambda t: R(6 * max(0, env(t, k)), 8 * env(t, k), 0))
    a.rot('neck', lambda t: R(8 * max(0, env(t, k)), -8 * env(t, k), 0))
    a.rot('lower_jaw', lambda t: R(30 * env(t, [(0, 0), (0.35, 1), (0.6, 1), (0.9, 0)])))
    a.rot('right_leg', lambda t: R(-14 * max(0, env(t, k))))
    a.rot('left_leg', lambda t: R(12 * max(0, env(t, k))))
    for i, tb in enumerate(['tail', 'tail2', 'tail3', 'tail4']):
        a.rot(tb, lambda t, i=i: R(0, -(6 + 3 * i) * env(t, k), 0))
    return a


def gz_bite(r, L=1.6):
    """Grumpzilla's lunging bite: it sinks back (0-0.45), throws itself forward head low with the jaws wide (0.45-0.6), the jaws slam shut at 0.6
    (tick 12), it wrenches its head to its left with what it holds (0.62-0.95) and slings it off at 1.05 (tick 21), then gathers itself."""
    a = A(L)
    S = r['S']
    k = [(0, 0), (0.45, -1), (0.6, 1), (1.05, 0.8), (L, 0)]
    gape = [(0, 0), (0.3, 1), (0.56, 1), (0.6, -0.15), (1.0, -0.15), (1.08, 0.5), (1.25, 0), (L, 0)]
    wrench = [(0, 0), (0.62, 0), (0.95, 1), (1.05, -0.5), (1.3, 0), (L, 0)]
    a.pos('body', lambda t: R(0, -1.2 * S * abs(env(t, k)), 1.5 * S * max(0, -env(t, k)) - 4 * S * max(0, env(t, k))))
    a.rot('body', lambda t: R(-8 * max(0, -env(t, k)) + 16 * max(0, env(t, k)), 0, 0))
    a.rot('upper_body', lambda t: R(12 * max(0, env(t, k)), 10 * env(t, wrench), 0))
    a.rot('neck', lambda t: R(-10 * max(0, -env(t, k)) + 22 * max(0, env(t, k)), 30 * env(t, wrench), 0))
    a.rot('head', lambda t: R(8 * max(0, env(t, k)), 0, 14 * env(t, wrench)))
    a.rot('lower_jaw', lambda t: R(42 * max(0, env(t, gape)) - 4 * max(0, -env(t, gape))))
    a.rot('upper_jaw', lambda t: R(-12 * max(0, env(t, gape))))
    a.rot('left_arm', lambda t: R(-55 * max(0, env(t, k)) + 20 * max(0, -env(t, k)), 0, -10))
    a.rot('right_arm', lambda t: R(-55 * max(0, env(t, k)) + 20 * max(0, -env(t, k)), 0, 10))
    a.rot('left_leg', lambda t: R(26 * max(0, env(t, k)) - 10 * max(0, -env(t, k))))
    a.rot('right_leg', lambda t: R(-22 * max(0, env(t, k)) - 10 * max(0, -env(t, k))))
    a.rot('left_knee', lambda t: R(20 * abs(env(t, k))))
    a.rot('right_knee', lambda t: R(30 * abs(env(t, k))))
    for i, tb in enumerate(['tail', 'tail2', 'tail3', 'tail4']):
        a.rot(tb, lambda t, i=i: R(-5 * env(t, k), -(8 + 4 * i) * env(t, wrench), 0))
    return a


def gz_belly(r, L=2.2):
    """Grumpzilla's belly slam: it rears back on its legs with its arms high (0-0.85), hangs (0.9), and throws its whole bulk forward and down onto
    its belly (0.9-1.05: it lands at 1.05, tick 21), lies a moment with its arms flung forward (to 1.6), and shoves itself back up."""
    a = A(L)
    S = r['S']
    k = [(0, 0), (0.85, -1), (0.9, -1), (1.05, 1), (1.6, 1), (L, 0)]
    a.rot('body', lambda t: R(-22 * max(0, -env(t, k)) + 62 * max(0, env(t, k)), 0, 0))
    a.pos('body', lambda t: R(0, 1.4 * S * max(0, -env(t, k)) - 2.6 * S * max(0, env(t, k)), -3.5 * S * max(0, env(t, k))))
    a.rot('upper_body', lambda t: R(-10 * max(0, -env(t, k)) + 14 * max(0, env(t, k)), 0, 0))
    a.rot('neck', lambda t: R(-16 * max(0, -env(t, k)) - 24 * max(0, env(t, k)), 0, 0))
    a.rot('head', lambda t: R(-10 * max(0, -env(t, k)) - 6 * max(0, env(t, k)), 0, 0))
    a.rot('lower_jaw', lambda t: R(36 * env(t, [(0, 0), (0.5, 1), (0.9, 1), (1.05, 0.3), (1.6, 0.3), (L, 0)])))
    a.rot('left_arm', lambda t: R(-150 * max(0, -env(t, k)) - 70 * max(0, env(t, k)), 0, -24 * max(0, -env(t, k))))
    a.rot('right_arm', lambda t: R(-150 * max(0, -env(t, k)) - 70 * max(0, env(t, k)), 0, 24 * max(0, -env(t, k))))
    a.rot('left_leg', lambda t: R(8 * max(0, -env(t, k)) + 30 * max(0, env(t, k))))
    a.rot('right_leg', lambda t: R(8 * max(0, -env(t, k)) + 30 * max(0, env(t, k))))
    a.rot('left_knee', lambda t: R(18 * max(0, -env(t, k))))
    a.rot('right_knee', lambda t: R(18 * max(0, -env(t, k))))
    for i, tb in enumerate(['tail', 'tail2', 'tail3', 'tail4']):
        a.rot(tb, lambda t, i=i: R(8 * max(0, -env(t, k)) - (10 + 3 * i) * max(0, env(t, k)), 0, 0))
    return a


def vis_pounce(r, L=1.6):
    """Vissiyah's pounce: she crouches with her wings half open (0-0.4), springs low and long, arms reaching, wings swept back (0.4-0.7), and lands
    claws first at 0.8 (tick 16), driving them into the ground, then rises."""
    a = A(L)
    k = [(0, 0), (0.4, -1), (0.62, 0.4), (0.7, 0.4), (0.8, 1), (1.05, 1), (L, 0)]
    a.pos('root', lambda t: R(0, -7 * max(0, -env(t, k)) + 5 * env(t, [(0, 0), (0.4, 0), (0.55, 1), (0.72, 1), (0.8, -1), (1.1, -1), (L, 0)]), 0))
    a.rot('lower_body', lambda t: R(-10 * max(0, -env(t, k)) + 18 * max(0, env(t, k)), 0, 0))
    a.rot('upper_body', lambda t: R(16 * max(0, -env(t, k)) + 22 * max(0, env(t, k)), 0, 0))
    a.rot('neck', lambda t: R(-14 * max(0, env(t, k)), 0, 0))
    a.rot('jaw', lambda t: R(34 * env(t, [(0, 0), (0.45, 1), (0.85, 1), (1.2, 0)])))
    raise_ = [(0, 0), (0.4, 0), (0.62, 1), (0.72, 1), (0.8, 0), (L, 0)]      # overhead in the flight
    slam = [(0, 0), (0.72, 0), (0.8, 1), (1.05, 1), (L, 0)]                  # driven into the ground at 0.8
    for arm, s in (('right_arm', 1), ('left_arm', -1)):
        a.rot(arm, lambda t, s=s: R(-150 * env(t, raise_) - 45 * env(t, slam), 0, s * 18 * (env(t, raise_) + env(t, slam))))
    for leg in ('left_leg', 'right_leg'):
        a.rot(leg, lambda t: R(-20 * max(0, -env(t, k)) + 30 * env(t, [(0, 0), (0.4, 0), (0.55, 1), (0.75, 1), (0.85, 0), (L, 0)])))
    for wing, tip, s in (('left_wing', 'bone2', -1), ('right_wing', 'bone', 1)):
        a.rot(wing, lambda t, s=s: R(0, s * (16 * max(0, -env(t, k)) + 40 * max(0, env(t, k))), s * -22 * max(0, -env(t, k))))
    for i, bone in enumerate(VTAIL):
        a.rot(bone, lambda t, i=i: R(-(3 + i) * env(t, k), 0, 0))
    return a


def vis_claws(r, L=1.3):
    """Vissiyah's rake: the right arm raised high and out (0-0.3) and raked down across her front (0.3-0.45: tick 9), the left raised as the right
    goes (0.45-0.65) and raked back the other way (0.65-0.75: tick 15); the chest turns into each."""
    a = A(L)
    rk = [(0, 0), (0.3, -1), (0.33, -1), (0.45, 1), (0.7, 0.6), (1.0, 0), (L, 0)]
    lk = [(0, 0), (0.45, 0), (0.62, -1), (0.65, -1), (0.75, 1), (1.0, 0.6), (L, 0)]
    a.rot('right_arm', lambda t: R(-135 * max(0, -env(t, rk)) - 40 * max(0, env(t, rk)), 0, 32 * max(0, -env(t, rk)) - 30 * max(0, env(t, rk))))
    a.rot('left_arm', lambda t: R(-135 * max(0, -env(t, lk)) - 40 * max(0, env(t, lk)), 0, -32 * max(0, -env(t, lk)) + 30 * max(0, env(t, lk))))
    a.rot('upper_body', lambda t: R(10 * max(0, env(t, rk)) + 10 * max(0, env(t, lk)), 16 * env(t, rk) - 16 * env(t, lk), 0))
    a.rot('neck', lambda t: R(8 * max(0, env(t, rk) + env(t, lk)), -10 * env(t, rk) + 10 * env(t, lk), 0))
    a.rot('jaw', lambda t: R(26 * env(t, [(0, 0), (0.25, 1), (0.8, 1), (1.1, 0)])))
    a.pos('root', lambda t: R(0, -3 * abs(env(t, rk)) - 3 * abs(env(t, lk)), 0))
    for i, bone in enumerate(VTAIL):
        a.rot(bone, lambda t, i=i: R(0, -(5 + 2 * i) * (env(t, rk) - env(t, lk)), 0))
    return a


def vis_wingslam(r, L=1.6):
    """Vissiyah's wing slam: she rears with both wings hauled up and back (0-0.6), then brings them down before her like two hammers (0.6-0.75:
    they strike the ground at 0.75, tick 15), her chest following them down; she pushes back up."""
    a = A(L)
    k = [(0, 0), (0.6, -1), (0.64, -1), (0.75, 1), (1.05, 1), (L, 0)]
    for wing, tip, s in (('left_wing', 'bone2', -1), ('right_wing', 'bone', 1)):
        a.rot(wing, lambda t, s=s: R(0, s * (30 * max(0, -env(t, k)) - 58 * max(0, env(t, k))), s * (-55 * max(0, -env(t, k)) + 34 * max(0, env(t, k)))))
        a.rot(tip, lambda t, s=s: R(0, s * -20 * max(0, env(t, k)), s * (-20 * max(0, -env(t, k)) + 26 * max(0, env(t, k)))))
    a.rot('upper_body', lambda t: R(-20 * max(0, -env(t, k)) + 26 * max(0, env(t, k)), 0, 0))
    a.rot('neck', lambda t: R(-14 * max(0, -env(t, k)) + 6 * max(0, env(t, k)), 0, 0))
    a.rot('jaw', lambda t: R(36 * env(t, [(0, 0), (0.5, 1), (0.9, 1), (1.2, 0)])))
    a.pos('root', lambda t: R(0, 4 * max(0, -env(t, k)) - 7 * max(0, env(t, k)), 0))
    for arm, s in (('right_arm', 1), ('left_arm', -1)):
        a.rot(arm, lambda t, s=s: R(-30 * max(0, -env(t, k)) - 20 * max(0, env(t, k)), 0, s * 24 * max(0, -env(t, k))))
    for i, bone in enumerate(VTAIL):
        a.rot(bone, lambda t, i=i: R(-4 * env(t, k), 0, 0))
    return a


def vis_impale(r, L=1.8):
    """Vissiyah's tail impale: she drops her chest and cocks the tail up over her back, joint by joint (0-0.7), drives it over her head and down into
    the ground before her (0.7-0.85: it goes in at 0.85, tick 17), holds it there (to 1.25), and wrenches it free."""
    a = A(L)
    for i, bone in enumerate(VTAIL):
        d = i * 0.02
        k = [(0, 0), (0.62 + d, 0.3), (0.7, 0.3), (0.85, 1), (1.25, 1), (1.65, 0.3), (L, 0)]
        a.rot(bone, lambda t, k=k, i=i: R((34 + 7 * i) * env(t, k), 0, 0))
    low = [(0, 0), (0.6, 1), (1.3, 1), (L, 0)]
    a.rot('lower_body', lambda t: R(14 * env(t, low), 0, 0))
    a.rot('upper_body', lambda t: R(18 * env(t, low), 0, 0))
    a.rot('neck', lambda t: R(-22 * env(t, low), 0, 0))
    a.rot('jaw', lambda t: R(30 * env(t, [(0, 0), (0.7, 0.3), (0.85, 1), (1.2, 1), (1.5, 0)])))
    a.pos('root', lambda t: R(0, -6 * env(t, low), 0))
    for arm, s in (('right_arm', 1), ('left_arm', -1)):
        a.rot(arm, lambda t, s=s: R(-40 * env(t, low), 0, s * 26 * env(t, low)))
    for wing, s in (('left_wing', -1), ('right_wing', 1)):
        a.rot(wing, lambda t, s=s: R(0, s * 26 * env(t, low), s * -18 * env(t, low)))
    return a


def vis_tail(r, L=1.4, side=1):
    """Vissiyah's tail sweep (side 1: round her right): the hips wind the other way (0-0.4), the tail whips round that flank to behind, root first and
    tip last (0.4-0.65: it passes her flank at 0.5, tick 10), and settles; her chest counter-turns to keep her eyes ahead."""
    a = A(L)
    wind = [(0, 0), (0.38, 1), (0.5, 0)]
    for i, bone in enumerate(VTAIL):
        d = i * 0.04
        whip = [(0, 0), (0.4 + d, 0), (0.58 + d, 1), (0.85 + d, 0.85), (L, 0)]
        a.rot(bone, lambda t, w=whip, i=i: R(-2 * env(t, w), side * (-12 * env(t, wind) + (26 + 5 * i) * env(t, w)), 0))
    hips = [(0, 0), (0.4, 0), (0.58, 1), (0.9, 0.8), (L, 0)]
    a.rot('lower_body', lambda t: R(0, side * (-12 * env(t, wind) + 30 * env(t, hips)), 0))
    a.rot('upper_body', lambda t: R(4 * env(t, hips), -side * 20 * env(t, hips), 0))
    a.rot('neck', lambda t: R(0, -side * 10 * env(t, hips), 0))
    for wing, s in (('left_wing', -1), ('right_wing', 1)):
        a.rot(wing, lambda t, s=s: R(0, s * 14 * env(t, hips), 0))
    return a


def ox_cross(r, L=1.0):
    """Jet Oxuwar's cross: the right fist cocked by the ear with the torso turned away (0-0.3), driven across its front as the torso turns through
    and the weight goes onto the front foot (0.3-0.45: it lands at 0.45, tick 9), held, and back to guard."""
    a = A(L)
    k = [(0, 0), (0.3, -1), (0.33, -1), (0.45, 1), (0.65, 0.9), (L, 0)]
    a.rot('right_arm', lambda t: R(35 * max(0, -env(t, k)) - 88 * max(0, env(t, k)), 0, 10 * max(0, -env(t, k)) - 22 * max(0, env(t, k))))
    a.rot('right_elbow', lambda t: R(-62 * max(0, -env(t, k)) - 8 * max(0, env(t, k))))
    a.rot('left_arm', lambda t: R(-40 * abs(env(t, k)), 0, 0))
    a.rot('left_elbow', lambda t: R(-60 * abs(env(t, k))))
    a.rot('upper_torso', lambda t: R(8 * max(0, env(t, k)), 28 * max(0, -env(t, k)) - 30 * max(0, env(t, k)), 0))
    a.pos('upper_torso', lambda t: R(0, 0, 2 * max(0, -env(t, k)) - 3 * max(0, env(t, k))))
    a.rot('head', lambda t: R(0, -16 * max(0, -env(t, k)) + 18 * max(0, env(t, k)), 0))
    a.rot('right_leg', lambda t: R(12 * max(0, env(t, k)), 0, 0))
    a.rot('left_leg', lambda t: R(-16 * max(0, env(t, k)), 0, 0))
    a.rot('left_knee', lambda t: R(14 * max(0, env(t, k))))
    return a


def ox_jetpunch(r, L=1.4):
    """Jet Oxuwar's jet punch: it sinks and draws the right fist far back, torso wound right round, the elbow jet lighting (0-0.55), then fires the
    fist forward on the jet, its whole frame thrown in behind it (0.55-0.65: it lands at 0.65, tick 13), holds the follow-through, and recovers."""
    a = A(L)
    k = [(0, 0), (0.55, -1), (0.57, -1), (0.65, 1), (0.95, 0.9), (L, 0)]
    a.rot('right_arm', lambda t: R(52 * max(0, -env(t, k)) - 96 * max(0, env(t, k)), 0, 14 * max(0, -env(t, k)) - 6 * max(0, env(t, k))))
    a.rot('right_elbow', lambda t: R(-82 * max(0, -env(t, k))))
    a.rot('left_arm', lambda t: R(-55 * max(0, -env(t, k)) + 30 * max(0, env(t, k)), 0, -12 * max(0, env(t, k))))
    a.rot('left_elbow', lambda t: R(-50 * max(0, -env(t, k))))
    a.rot('upper_torso', lambda t: R(-8 * max(0, -env(t, k)) + 16 * max(0, env(t, k)), 36 * max(0, -env(t, k)) - 34 * max(0, env(t, k)), 0))
    a.pos('upper_torso', lambda t: R(0, -1.5 * max(0, -env(t, k)), 3 * max(0, -env(t, k)) - 5 * max(0, env(t, k))))
    a.pos('oxuar', lambda t: R(0, -3 * max(0, -env(t, k)), 0))
    a.rot('head', lambda t: R(6 * max(0, env(t, k)), -22 * max(0, -env(t, k)) + 20 * max(0, env(t, k)), 0))
    a.rot('right_leg', lambda t: R(-10 * max(0, -env(t, k)) + 22 * max(0, env(t, k)), 0, 0))
    a.rot('left_leg', lambda t: R(10 * max(0, -env(t, k)) - 28 * max(0, env(t, k)), 0, 0))
    a.rot('right_knee', lambda t: R(24 * max(0, -env(t, k))))
    a.rot('left_knee', lambda t: R(30 * max(0, -env(t, k)) + 18 * max(0, env(t, k))))
    return a


def dr_dash(r, L=1.6):
    """Dragan's saber dash: it sinks with all four sabers swept back and its wings folded (0-0.5), bursts forward at 0.5 (tick 10) with the lower pair
    thrust ahead like lances and the upper pair flung wide to cut either side, holds that through the dash (to 1.15), and comes out of it turning."""
    a = A(L)
    k = [(0, 0), (0.45, -1), (0.48, -1), (0.56, 1), (1.15, 1), (L, 0)]
    turn = [(0, 0), (1.15, 0), (1.35, 1), (L, 0)]
    _dragan_arms(a, '', lambda t, s: (R(40 * max(0, -env(t, k)) - 62 * max(0, env(t, k)), s * (12 * max(0, -env(t, k)) - 10 * max(0, env(t, k))), 0),
                                      -20 * max(0, -env(t, k))))
    _dragan_arms(a, '2', lambda t, s: (R(34 * max(0, -env(t, k)) - 20 * max(0, env(t, k)), s * (20 * max(0, -env(t, k)) - 58 * max(0, env(t, k))), s * 22 * max(0, env(t, k))),
                                       -10 * max(0, env(t, k))))
    a.rot('upper_body', lambda t: R(-8 * max(0, -env(t, k)) + 24 * max(0, env(t, k)), -14 * env(t, turn), 0))
    a.pos('body_top', lambda t: R(0, -6 * max(0, -env(t, k)) - 3 * max(0, env(t, k)), 4 * max(0, -env(t, k)) - 6 * max(0, env(t, k))))
    a.rot('neck', lambda t: R(-10 * max(0, env(t, k)), 10 * env(t, turn), 0))
    a.rot('jaw', lambda t: R(22 * max(0, env(t, k)), 0, 0))
    for wing, s in (('left_wing', -1), ('right_wing', 1)):
        a.rot(wing, lambda t, s=s: R(0, s * (-20 * max(0, -env(t, k)) + 34 * max(0, env(t, k))), 0))
    a.rot('left_leg', lambda t: R(-16 * max(0, -env(t, k)) + 26 * max(0, env(t, k)), 0, 0))
    a.rot('right_leg', lambda t: R(-16 * max(0, -env(t, k)) - 24 * max(0, env(t, k)), 0, 0))
    for i, bone in enumerate(['tail3', 'tail2', 'tail']):
        a.rot(bone, lambda t, i=i: R(-6 * env(t, k), 8 * env(t, turn), 0))
    return a


def gg_shoulder(r, L=2.3):
    """Grugantuar's shoulder charge: the right shoulder dropped and turned to lead, the head tucked behind it and both arms braced in (0-0.4), then a
    driving run on that line (0.4-2.0, a stride every 0.32 s, the body pitching with each), and it straightens."""
    a = A(L)
    k = [(0, 0), (0.4, 1), (2.0, 1), (L, 0)]
    run = lambda t: math.sin(2 * math.pi * (t - 0.4) / 0.64) * env(t, [(0, 0), (0.4, 0), (0.5, 1), (1.9, 1), (2.05, 0), (L, 0)])
    a.rot('upper_body', lambda t: R(20 * env(t, k) + 3 * abs(run(t)), 26 * env(t, k), -8 * env(t, k)))
    a.rot('head', lambda t: R(16 * env(t, k), -18 * env(t, k), 0))
    a.rot('right_arm', lambda t: R(-24 * env(t, k), 0, -14 * env(t, k)))
    a.rot('right_middle_arm', lambda t: R(-40 * env(t, k)))
    a.rot('left_arm', lambda t: R(-10 * env(t, k) - 18 * run(t), 0, 16 * env(t, k)))
    a.rot('left_middle_arm', lambda t: R(-60 * env(t, k)))
    a.rot('left_leg', lambda t: R(-38 * run(t), 0, 0))
    a.rot('right_leg', lambda t: R(38 * run(t), 0, 0))
    a.pos('root', lambda t: R(0, -1.2 * env(t, k) + 0.8 * abs(run(t)), 0))
    return a


def lu_divebite(r, L=2.0):
    """Lucimus's diving bite: it rears its head and chest up and back with its wings thrown high (0-0.5), then pitches over and goes down head first,
    wings swept back, jaws wide (0.5-0.75), and the jaws shut as it arrives (0.8, tick 16); it lies there with its wings spread on the ground and
    pushes itself up again (to 2.0)."""
    a = A(L)
    k = [(0, 0), (0.5, -1), (0.55, -1), (0.75, 1), (1.5, 1), (L, 0)]
    gape = [(0, 0), (0.3, 0.3), (0.72, 1), (0.8, -0.1), (1.2, -0.1), (L, 0)]
    a.rot('Body', lambda t: R(-20 * max(0, -env(t, k)) + 34 * max(0, env(t, k)), 0, 0))
    a.rot('upperhalf', lambda t: R(-14 * max(0, -env(t, k)) + 18 * max(0, env(t, k)), 0, 0))
    a.rot('neck', lambda t: R(-22 * max(0, -env(t, k)) + 24 * max(0, env(t, k)), 0, 0))
    a.rot('head', lambda t: R(-10 * max(0, -env(t, k)) + 12 * max(0, env(t, k)), 0, 0))
    a.rot('Jaw', lambda t: R(46 * max(0, env(t, gape)) - 4 * max(0, -env(t, gape))))
    for wing, s in (('Left', 1), ('Right', -1)):
        a.rot(wing, lambda t, s=s: R(0, s * 30 * max(0, env(t, k)), s * (-50 * max(0, -env(t, k)) + 22 * env(t, [(0, 0), (0.55, 0), (0.75, -1), (0.85, 1), (1.5, 1), (L, 0)]))))
    for arm, s in (('Larm', 1), ('Rarm', -1)):
        a.rot(arm, lambda t, s=s: R(30 * max(0, -env(t, k)) - 60 * max(0, env(t, k)), 0, s * 10 * env(t, k)))
    for i, tb in enumerate(['neck4', 'neck5']):
        a.rot(tb, lambda t, i=i: R(-8 * env(t, k), 0, 0))
    return a


def fn_stingdive(r, L=1.6):
    """The hexer's stinger dive: she rises tail high, abdomen cocked back over her (0-0.45), pitches over and drops, the abdomen swung under and
    forward so the stinger leads (0.45-0.7), and drives it home as she arrives (0.75, tick 15); she wrenches it free and rights herself."""
    a = A(L)
    k = [(0, 0), (0.45, -1), (0.5, -1), (0.75, 1), (1.05, 1), (1.25, -0.2), (L, 0)]
    _hover(a, L, 0.7)
    a.rot('root', lambda t: R(14 * max(0, -env(t, k)) - 40 * max(0, env(t, k)), 0, 0))
    a.rot('thorax', lambda t: R(30 * max(0, -env(t, k)) - 62 * max(0, env(t, k)), 0, 0))
    a.rot('stinger', lambda t: R(16 * max(0, -env(t, k)) - 30 * max(0, env(t, k)), 0, 0))
    a.rot('head', lambda t: R(-10 * max(0, -env(t, k)) + 14 * max(0, env(t, k)), 0, 0))
    for leg in ('l_leg_1', 'r_leg_1', 'l_leg_2', 'r_leg_2', 'l_leg_3', 'r_leg_3'):
        a.rot(leg, lambda t: R(-20 * max(0, -env(t, k)) + 34 * max(0, env(t, k)), 0, 0))
    return a


def fn_pin(r, L=2.4):
    """The hexer's leg pin: she drops on what is under her with all six legs spread (0-0.35), the legs snap shut round it (0.4, tick 8) and hold it
    pinned while the stinger comes under and stabs, three times (0.75, 1.15, 1.55), and she lets go and lifts (to 2.4)."""
    a = A(L)
    spread = [(0, 0), (0.3, 1), (0.34, 1), (0.4, -1), (2.0, -1), (L, 0)]
    stabs = [(0, 0), (0.55, 0)]
    for t0 in (0.75, 1.15, 1.55):
        stabs += [(t0 - 0.16, 0.2), (t0, 1), (t0 + 0.12, 0.3)]
    stabs += [(L, 0)]
    _hover(a, L, 0.4)
    for i, (l, rr) in enumerate((('l_leg_1', 'r_leg_1'), ('l_leg_2', 'r_leg_2'), ('l_leg_3', 'r_leg_3'))):
        a.rot(l, lambda t, i=i: R(-12 * max(0, env(t, spread)) + 30 * max(0, -env(t, spread)), 0, -36 * max(0, env(t, spread)) + 22 * max(0, -env(t, spread))))
        a.rot(rr, lambda t, i=i: R(-12 * max(0, env(t, spread)) + 30 * max(0, -env(t, spread)), 0, 36 * max(0, env(t, spread)) - 22 * max(0, -env(t, spread))))
    for low, s in (('l_low_leg_1', -1), ('r_low_leg_1', 1), ('l_low_leg_2', -1), ('r_low_leg_2', 1), ('l_low_leg_3', -1), ('r_low_leg_3', 1)):
        a.rot(low, lambda t, s=s: R(0, 0, s * 40 * max(0, -env(t, spread))))
    a.rot('thorax', lambda t: R(-40 * env(t, stabs) - 10 * max(0, -env(t, spread)), 0, 0))
    a.rot('stinger', lambda t: R(-36 * env(t, stabs), 0, 0))
    a.pos('root', lambda t: R(0, -6 * max(0, -env(t, spread)), 0))
    return a


CTAIL = ['tail', 'tail2', 'tail3']


def cl_sawlunge(r, L=1.4):
    """Caligan's saw lunge: it sinks back with the saw at its waist spun up and its arms drawn in (0-0.45), then throws its whole length forward
    behind the saw, the lower arms driving it (0.45-0.65: it bites at 0.65, tick 13), grinds a moment, and draws back."""
    a = A(L)
    k = [(0, 0), (0.45, -1), (0.5, -1), (0.65, 1), (0.95, 0.9), (L, 0)]
    spin = lambda t: R(0, 0, 0) if t < 0.1 else R(0, -900 * (t - 0.1) * min(1, (t - 0.1) / 0.3), 0)
    a.rot('saw', spin)
    a.rot('lower_body', lambda t: R(-8 * max(0, -env(t, k)) + 16 * max(0, env(t, k)), 0, 0))
    a.rot('upper_body', lambda t: R(-12 * max(0, -env(t, k)) + 26 * max(0, env(t, k)), 0, 0))
    a.pos('caligan', lambda t: R(0, -1.5 * max(0, -env(t, k)), 2 * max(0, -env(t, k)) - 4 * max(0, env(t, k))))
    for arm, s in (('right_arm', 1), ('left_arm', -1)):
        a.rot(arm, lambda t, s=s: R(30 * max(0, -env(t, k)) - 70 * max(0, env(t, k)), 0, s * 12 * max(0, env(t, k))))
    for arm, s in (('right_arm_1', 1), ('left_arm_1', -1)):
        a.rot(arm, lambda t, s=s: R(-20 * max(0, env(t, k)), 0, s * 30 * max(0, env(t, k))))
    a.rot('neck', lambda t: R(-10 * max(0, env(t, k)), 0, 0))
    a.rot('jaw', lambda t: R(26 * env(t, [(0, 0), (0.4, 1), (0.9, 1), (1.2, 0)])))
    a.rot('left_leg', lambda t: R(-24 * max(0, env(t, k)), 0, 0))
    a.rot('right_leg', lambda t: R(20 * max(0, env(t, k)), 0, 0))
    for i, tb in enumerate(CTAIL):
        a.rot(tb, lambda t, i=i: R(-5 * env(t, k), 0, 0))
    return a


def cl_sawthrow(r, L=1.4):
    """Caligan's saw throw: the saw is wrenched off its waist into the right lower hand and the arm cocked back across its body as it turns away
    (0-0.5), then the arm whips round flat and lets it go (0.5-0.6: it leaves at 0.6, tick 12), and follows through."""
    a = A(L)
    k = [(0, 0), (0.5, -1), (0.52, -1), (0.6, 1), (0.85, 0.8), (L, 0)]
    a.rot('right_arm', lambda t: R(-30 * max(0, -env(t, k)) - 70 * max(0, env(t, k)), 50 * max(0, -env(t, k)) - 40 * max(0, env(t, k)), 20 * max(0, -env(t, k))))
    a.rot('lower_right_arm', lambda t: R(-50 * max(0, -env(t, k)), 0, 0))
    a.rot('upper_body', lambda t: R(6 * max(0, env(t, k)), 30 * max(0, -env(t, k)) - 30 * max(0, env(t, k)), 0))
    a.rot('neck', lambda t: R(0, -14 * max(0, -env(t, k)) + 12 * max(0, env(t, k)), 0))
    a.rot('left_arm', lambda t: R(-20 * abs(env(t, k)), 0, -16 * abs(env(t, k))))
    a.rot('right_leg', lambda t: R(16 * max(0, env(t, k)), 0, 0))
    a.rot('left_leg', lambda t: R(-18 * max(0, env(t, k)), 0, 0))
    for i, tb in enumerate(CTAIL):
        a.rot(tb, lambda t, i=i: R(0, -(8 + 4 * i) * env(t, k), 0))
    return a


def cl_sawsweep(r, L=1.2):
    """Caligan's saw sweep for whoever is under or behind it: the hips wind (0-0.35) and whip round, the waist saw and tail swinging low through a
    full turn (0.35-0.6: it passes its back at 0.5, tick 10), the chest held still to keep its eyes on the quarry."""
    a = A(L)
    k = [(0, 0), (0.35, -1), (0.38, -1), (0.6, 1), (0.85, 1), (L, 0)]
    a.rot('lower_body', lambda t: R(0, -30 * max(0, -env(t, k)) + 150 * max(0, env(t, k)), 0))
    a.rot('upper_body', lambda t: R(0, 22 * max(0, -env(t, k)) - 110 * max(0, env(t, k)), 0))
    a.rot('saw', lambda t: R(0, -1200 * max(0, t - 0.2), 0))
    for i, tb in enumerate(CTAIL):
        a.rot(tb, lambda t, i=i: R(-4 * abs(env(t, k)), (10 + 6 * i) * env(t, k), 0))
    a.pos('caligan', lambda t: R(0, -1.5 * abs(env(t, k)), 0))
    return a


STAIL = ['tail', 'tail1', 'tail2', 'tail4']


def sk_tailwhip(r, L=1.2, side=1):
    """Skewdan's tail whip (side 1: round its right): the hips wind the other way and the tail is drawn in (0-0.35), then the hips snap round and the
    tail cracks out round that flank to behind it, root first and tip last (0.35-0.55: it passes its flank at 0.5, tick 10), and settles."""
    a = A(L)
    wind = [(0, 0), (0.33, 1), (0.45, 0)]
    for i, bone in enumerate(STAIL):
        d = i * 0.03
        whip = [(0, 0), (0.35 + d, 0), (0.52 + d, 1), (0.75 + d, 0.8), (L, 0)]
        a.rot(bone, lambda t, w=whip, i=i: R(-3 * env(t, w), side * (-16 * env(t, wind) + (32 + 6 * i) * env(t, w)), 0))
    hips = [(0, 0), (0.35, 0), (0.52, 1), (0.8, 0.8), (L, 0)]
    a.rot('lowerbody', lambda t: R(0, side * (-14 * env(t, wind) + 40 * env(t, hips)), 0))
    a.rot('upperbody', lambda t: R(6 * env(t, hips), -side * 26 * env(t, hips), 0))
    a.rot('neck', lambda t: R(0, -side * 12 * env(t, hips), 0))
    for arm, s in (('left_arm', -1), ('right_arm', 1)):
        a.rot(arm, lambda t, s=s: R(-14 * env(t, hips), 0, s * 18 * env(t, hips)))
    return a


def sk_wgrab(r, L=1.6):
    """Skewdan's wing-claw grab: on the wing it swings its feet forward under it and spreads both wing-hands wide (0-0.5), then sweeps down and
    shuts them and its feet together on what is below it (0.5-0.6: tick 12), holds, and beats hard to climb with it (to 1.6)."""
    a = A(L)
    k = [(0, 0), (0.5, -1), (0.52, -1), (0.6, 1), (1.6, 1)]
    beat = lambda t: math.sin(max(0, t - 0.6) * 14) * env(t, [(0, 0), (0.6, 0), (0.7, 1), (L, 1)])
    for arm, bow, s in (('left_arm', 'left_bow', -1), ('right_arm', 'right_bow', 1)):
        a.rot(arm, lambda t, s=s: R(-30 * max(0, -env(t, k)) - 60 * max(0, env(t, k)), 0, s * (50 * max(0, -env(t, k)) - 20 * max(0, env(t, k)) + 30 * beat(t))))
        a.rot(bow, lambda t, s=s: R(-50 * max(0, env(t, k)), 0, 0))
    for leg, calf in (('left_leg', 'left_calf'), ('right_leg', 'right_calf')):
        a.rot(leg, lambda t: R(-60 * max(0, -env(t, k)) - 30 * max(0, env(t, k)), 0, 0))
        a.rot(calf, lambda t: R(30 * max(0, env(t, k)), 0, 0))
    a.rot('upperbody', lambda t: R(-16 * max(0, -env(t, k)) + 20 * max(0, env(t, k)), 0, 0))
    a.rot('neck', lambda t: R(16 * max(0, env(t, k)), 0, 0))
    a.rot('jaw', lambda t: R(30 * env(t, [(0, 0), (0.45, 1), (0.6, 1), (0.8, 0.2), (L, 0.2)])))
    for i, tb in enumerate(STAIL):
        a.rot(tb, lambda t, i=i: R(8 * max(0, -env(t, k)) - 6 * max(0, env(t, k)), 0, 0))
    return a


TSTAIL = ['tail', 'tail2', 'tail3', 'tail4', 'tail5', 'tail6', 'tail7', 'tail8']


def ts_lungebite(r, L=1.3):
    """Titanoserpant's striking bite: the neck drawn back into an S, head low and jaws parted (0-0.45), then the whole forebody thrown straight out
    and the jaws slammed shut at full stretch (0.45-0.6: tick 12), held a beat, and drawn back."""
    a = A(L)
    k = [(0, 0), (0.45, -1), (0.48, -1), (0.6, 1), (0.8, 0.8), (L, 0)]
    gape = [(0, 0), (0.4, 1), (0.56, 1), (0.6, -0.1), (0.9, 0), (L, 0)]
    a.rot('neck', lambda t: R(-24 * max(0, -env(t, k)) + 14 * max(0, env(t, k)), 0, 0))
    a.rot('upperneck', lambda t: R(30 * max(0, -env(t, k)) - 10 * max(0, env(t, k)), 0, 0))
    a.rot('head', lambda t: R(-14 * max(0, -env(t, k)) + 8 * max(0, env(t, k)), 0, 0))
    a.pos('neck', lambda t: R(0, 0, 3 * max(0, -env(t, k)) - 7 * max(0, env(t, k))))
    a.rot('lowerjaw', lambda t: R(44 * max(0, env(t, gape))))
    a.rot('upperbody', lambda t: R(-8 * max(0, -env(t, k)) + 10 * max(0, env(t, k)), 0, 0))
    for arm in ('left_arm', 'right_arm'):
        a.rot(arm, lambda t: R(20 * max(0, -env(t, k)) - 40 * max(0, env(t, k)), 0, 0))
    for i, tb in enumerate(TSTAIL):
        a.rot(tb, lambda t, i=i: R(0, 6 * math.sin(i * 0.9) * env(t, k), 0))
    return a


def ts_coil(r, L=3.0):
    """Titanoserpant's coil: it lunges low at what is before it (0-0.4, tick 8 it has it), throws its body round it, the tail bones curling in one
    after another until it is wrapped (to 0.8), squeezes in slow heaves (to 2.6), and uncoils."""
    a = A(L)
    wrap = [(0, 0), (0.35, 0.2), (0.8, 1), (2.6, 1), (L, 0)]
    heave = lambda t: math.sin(max(0, t - 0.8) * 7) * env(t, [(0, 0), (0.8, 0), (1.0, 1), (2.5, 1), (2.7, 0), (L, 0)])
    lunge = [(0, 0), (0.3, -0.6), (0.4, 1), (2.6, 0.6), (L, 0)]
    a.rot('neck', lambda t: R(16 * env(t, lunge), -40 * env(t, wrap), 0))
    a.rot('head', lambda t: R(10 * env(t, lunge), -30 * env(t, wrap), 0))
    a.rot('lowerjaw', lambda t: R(30 * env(t, [(0, 0), (0.3, 1), (0.42, 0.2), (2.6, 0.2), (L, 0)])))
    a.rot('body', lambda t: R(0, 30 * env(t, wrap), 0))
    for i, tb in enumerate(TSTAIL):
        d = i * 0.05
        a.rot(tb, lambda t, i=i, d=d: R(3 * heave(t), -(26 + 2 * i) * env(t, [(0, 0), (0.35 + d, 0), (0.75 + d, 1), (2.6, 1), (L, 0)]) - 4 * heave(t), 0))
    for arm in ('left_arm', 'right_arm'):
        a.rot(arm, lambda t: R(-50 * env(t, wrap), 0, 0))
    return a


def ts_lash(r, L=1.3, side=1):
    """Titanoserpant's tail lash (side 1: round its right): the long tail wound across behind it (0-0.4), then cracked round that flank to behind,
    a ripple running down its eight joints (0.4-0.65: the near half passes its flank at 0.5, tick 10), and it settles."""
    a = A(L)
    wind = [(0, 0), (0.38, 1), (0.48, 0)]
    for i, bone in enumerate(TSTAIL):
        d = i * 0.025
        whip = [(0, 0), (0.4 + d, 0), (0.55 + d, 1), (0.8 + d, 0.8), (L, 0)]
        a.rot(bone, lambda t, w=whip, i=i: R(0, side * (-10 * env(t, wind) + (16 + 2 * i) * env(t, w)), 0))
    hips = [(0, 0), (0.4, 0), (0.55, 1), (0.85, 0.8), (L, 0)]
    a.rot('lowerbody', lambda t: R(0, side * 24 * env(t, hips), 0))
    a.rot('upperbody', lambda t: R(0, -side * 16 * env(t, hips), 0))
    a.rot('neck', lambda t: R(0, -side * 10 * env(t, hips), 0))
    return a


def sa_snap(r, L=1.1):
    """Titanosalmon's snap: it draws its head back and up with the jaws gaping (0-0.38), then lunges its whole front forward and slams them shut
    (0.38-0.5: tick 10), the tail kicking to drive it, and draws back."""
    a = A(L)
    k = [(0, 0), (0.38, -1), (0.4, -1), (0.5, 1), (0.7, 0.8), (L, 0)]
    gape = [(0, 0), (0.3, 1), (0.47, 1), (0.5, -0.1), (0.8, 0), (L, 0)]
    a.rot('body', lambda t: R(-8 * max(0, -env(t, k)) + 10 * max(0, env(t, k)), 0, 0))
    a.pos('body', lambda t: R(0, 0, 2 * max(0, -env(t, k)) - 5 * max(0, env(t, k))))
    a.rot('neck', lambda t: R(-16 * max(0, -env(t, k)) + 12 * max(0, env(t, k)), 0, 0))
    a.rot('head', lambda t: R(-8 * max(0, -env(t, k)) + 6 * max(0, env(t, k)), 0, 0))
    a.rot('jaw', lambda t: R(48 * max(0, env(t, gape))))
    for i, tb in enumerate(['tail', 'tail2', 'tail3', 'tail4']):
        a.rot(tb, lambda t, i=i: R(0, (10 + 6 * i) * math.sin(t * 18 - i) * env(t, [(0, 0), (0.35, 1), (0.6, 1), (0.9, 0)]), 0))
    return a


def ne_jab(r, L=1.2):
    """Nectra's stinger jab: she rears back in the air with her abdomen drawn up behind her (0-0.4), then swings it under and forward and drives the
    stinger into what is before and below her (0.4-0.5: tick 10), holds, and draws it out."""
    a = A(L)
    k = [(0, 0), (0.4, -1), (0.42, -1), (0.5, 1), (0.75, 0.9), (L, 0)]
    _hover(a, L, 0.7)
    a.rot('root', lambda t: R(10 * max(0, -env(t, k)) - 24 * max(0, env(t, k)), 0, 0))
    a.rot('thorax', lambda t: R(36 * max(0, -env(t, k)) - 70 * max(0, env(t, k)), 0, 0))
    a.rot('stinger', lambda t: R(20 * max(0, -env(t, k)) - 34 * max(0, env(t, k)), 0, 0))
    a.rot('head', lambda t: R(-12 * max(0, -env(t, k)) + 10 * max(0, env(t, k)), 0, 0))
    for leg in ('l_leg_1', 'r_leg_1'):
        a.rot(leg, lambda t: R(-30 * max(0, env(t, k)), 0, 0))
    return a


TEMPLATES = {'k_sow': k_sow, 'k_snatch': k_snatch, 'k_hook': k_hook, 'k_club': k_club, 'k_guillotine': k_guillotine, 'k_rear': k_rear, 'k_heave': k_heave, 'k_build': k_build, 'k_doom': k_doom, 'k_orrery': k_orrery, 'k_seize': k_seize, 'k_gate': k_gate, 'k_command': k_command, 'k_seal': k_seal, 'k_stingdive': k_stingdive, 'k_sigil': k_sigil, 'k_mirror': k_mirror, 'k_rays': k_rays, 'k_antler': k_antler, 'k_plant': k_plant, 'k_snare': k_snare, 'k_reel': k_reel, 'k_sniff': k_sniff, 'k_spoil': k_spoil, 'k_under': k_under, 'k_surface': k_surface, 'k_tipped': k_tipped, 'k_backspines': k_backspines, 'k_tailslap': k_tailslap, 'k_dive': k_dive, 'k_breach': k_breach, 'k_jet': k_jet, 'k_strand': k_strand, 'k_spawn': k_spawn, 'k_onback': k_onback, 'k_lure': k_lure, 'k_burrow': k_burrow, 'k_emerge': k_emerge, 'k_bristle': k_bristle, 'k_spines': k_spines, 'k_recall': k_recall, 'k_mend': k_mend, 'k_broken': k_broken, 'k_buffet': k_buffet, 'k_strafe': k_strafe, 'k_fist_r': lambda r, L=1.2: k_fist(r, L, 1), 'k_fist_l': lambda r, L=1.2: k_fist(r, L, -1), 'k_hover': k_hover, 'k_rod': k_rod, 'k_eject': k_eject, 'k_upper': k_upper, 'k_lower': k_lower, 'k_saw_throw': k_saw_throw, 'k_saber_throw': k_saber_throw, 'k_parry': k_parry, 'k_winded': k_winded, 'k_catch': k_catch, 'k_tail_r': lambda r, L=1.5: k_tail(r, L, 1), 'k_tail_l': lambda r, L=1.5: k_tail(r, L, -1), 'k_tongue': k_tongue, 'k_stagger': k_stagger, 'k_piston': k_piston, 'k_vent': k_vent, 'k_siege': k_siege, 'k_siege_fire': lambda r, L=2.4: k_siege(r, L, fire=True), 'k_grab': k_grab, 'k_brace': k_brace, 'k_rails': k_rails, 'k_mortar': k_mortar, 'k_beat': k_beat, 'k_throw': k_throw, 'k_rise': k_rise, 'k_slam': k_slam, 'k_swipe': k_swipe, 'k_breath': k_breath, 'k_stomp': k_stomp, 'k_leap': k_leap, 'k_cast': k_cast, 'k_spin': k_spin,
             'k_lunge': k_lunge, 'k_dive': k_dive}
TEMPLATES.update({'k_jab@sharp/nectra': ne_jab,
                  'k_snap@earth/titanosalmon': sa_snap,
                  'k_lungebite@kom/titanoserpant': ts_lungebite, 'k_coil@kom/titanoserpant': ts_coil,
                  'k_tlash_r@kom/titanoserpant': lambda r, L=1.3: ts_lash(r, L, 1), 'k_tlash_l@kom/titanoserpant': lambda r, L=1.3: ts_lash(r, L, -1),
                  'k_stail_r@kom/edit_skewdan': lambda r, L=1.2: sk_tailwhip(r, L, 1), 'k_stail_l@kom/edit_skewdan': lambda r, L=1.2: sk_tailwhip(r, L, -1), 'k_wgrab@kom/edit_skewdan': sk_wgrab,
                  'k_sawlunge@kom/caligan': cl_sawlunge, 'k_sawthrow@kom/caligan': cl_sawthrow, 'k_sawsweep@kom/caligan': cl_sawsweep,
                  'k_stingdive@kc/fish_nectra': fn_stingdive, 'k_pin@kc/fish_nectra': fn_pin,
                  'k_divebite@kc/lucimus': lu_divebite,
                  'k_shoulder@grug/grugantuar': gg_shoulder,
                  'k_dash@sharp/thedragan': dr_dash,
                  'k_cross@kc/oxuwar': ox_cross, 'k_jetpunch@kc/oxuwar': ox_jetpunch,
                  'k_pounce@kc/vissiyah': vis_pounce, 'k_claws@kc/vissiyah': vis_claws, 'k_wingslam@kc/vissiyah': vis_wingslam, 'k_impale@kc/vissiyah': vis_impale,
                  'k_vtail_r@kc/vissiyah': lambda r, L=1.4: vis_tail(r, L, 1), 'k_vtail_l@kc/vissiyah': lambda r, L=1.4: vis_tail(r, L, -1),
                  'k_rake@kc/gumpzilla': gz_rake, 'k_bite@kc/gumpzilla': gz_bite, 'k_belly@kc/gumpzilla': gz_belly})


def generate(model):
    sub, name = model.split('/')
    path = os.path.join(RES, sub, name + '.animation.json')
    r = ROLES.get(model)
    if r and r.get('append'):
        data = json.load(open(path))
        before = len(data['animations'])
        for spec in PLAN.get(model, []):
            n, _, ln = spec.partition(':')
            fn = TEMPLATES.get(n + '@' + model) or TEMPLATES[n]
            data['animations'][n] = (fn(r, float(ln)) if ln else fn(r)).build()
        json.dump(data, open(path, 'w'), indent=1)
        return before, len(data['animations'])
    orig = os.path.join(ORIG, sub, name + '.animation.json.gz')
    if not os.path.exists(orig):
        os.makedirs(os.path.dirname(orig), exist_ok=True)
        with gzip.open(orig, 'wt') as f:
            f.write(open(path).read())
    data = json.load(gzip.open(orig, 'rt'))
    anims = data['animations']
    out = {n: smooth_anim(a) for n, a in anims.items()}
    r = ROLES.get(model)
    for spec in PLAN.get(model, []):
        n, _, ln = spec.partition(':')
        if n in ('walk', 'run'):
            base = anims.get('walk', {}).get('animation_length', 2.0)
            out[n] = walk(r, base * (0.62 if n == 'run' else 1.0), run=(n == 'run')).build()
        else:
            fn = TEMPLATES.get(n + '@' + model) or TEMPLATES[n]
            out[n] = (fn(r, float(ln)) if ln else fn(r)).build()
    data['animations'] = out
    json.dump(data, open(path, 'w'), indent=1)
    return len(anims), len(out)


def main():
    models = sys.argv[1:] or list(ROLES)
    for m in models:
        print(m, *generate(m))


if __name__ == '__main__':
    main()
