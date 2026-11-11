#!/usr/bin/env python3
"""The Antarchy bosses' clips (docs/ANTARCHY_OVERHAUL.md): the originals kept as Antarchy made them (saved once to tools/data/antarchy_original/,
never overwritten; later runs start from those), fixes to them, and the new clips the overhaul's moves play. Every new clip starts and ends on the
idle's first frame for the bones it moves, so the main controller's blend in and out is clean.

    python3 tools/gen_antarchy_anims.py           # all
    python3 tools/gen_antarchy_anims.py kraken

Rotations in the file's (Bedrock) sense: -x swings a hanging limb forward (toward -z, the front), +x tips the body's top forward, z rolls.
Check them: python3 tools/bb_antarchy.py strip <out.png> kraken <clip>.
"""
import gzip
import math
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics', 'animations', 'antarchy')
ORIG = os.path.join(HERE, 'data', 'antarchy_original')


def load(name):
    os.makedirs(ORIG, exist_ok=True)
    keep = os.path.join(ORIG, name + '.animation.json.gz')
    if not os.path.exists(keep):
        with gzip.open(keep, 'wt') as f:
            f.write(open(os.path.join(RES, name + '.animation.json')).read())
    with gzip.open(keep, 'rt') as f:
        return json.load(f)


def save(name, data):
    json.dump(data, open(os.path.join(RES, name + '.animation.json'), 'w'), indent=1)


def first(channel):
    """The value of a Bedrock channel at t = 0."""
    if isinstance(channel, list):
        return channel
    if 'vector' in channel and not any(k[0].isdigit() for k in channel):
        return channel['vector']
    k = sorted(channel, key=float)[0]
    v = channel[k]
    if isinstance(v, list):
        return v
    for f in ('post', 'pre', 'vector'):
        if f in v:
            return v[f]['vector'] if isinstance(v[f], dict) else v[f]
    return [0, 0, 0]


class Clip:
    """A clip built from poses: key(t, bone, rot=, pos=, scale=), each bone's channel starting and ending at the rest (idle) pose."""

    def __init__(self, idle, length, loop=False):
        self.idle, self.length, self.loop = idle, length, loop
        self.ch = {}

    def rest(self, bone, chan):
        b = self.idle['bones'].get(bone, {})
        return list(first(b[chan])) if chan in b else ([1, 1, 1] if chan == 'scale' else [0, 0, 0])

    def key(self, t, bone, rot=None, pos=None, scale=None, add=True):
        """add: rot/pos are offsets from rest (scale multiplies)."""
        for chan, v in (('rotation', rot), ('position', pos), ('scale', scale)):
            if v is None:
                continue
            r = self.rest(bone, chan)
            if add:
                v = [r[i] * v[i] for i in range(3)] if chan == 'scale' else [r[i] + v[i] for i in range(3)]
            self.ch.setdefault(bone, {}).setdefault(chan, {})[t] = v

    def build(self):
        bones = {}
        for b, chans in self.ch.items():
            for chan, keys in chans.items():
                r = self.rest(b, chan)
                if 0 not in keys:
                    keys[0] = r
                if not self.loop and self.length not in keys:
                    keys[self.length] = r
                bones.setdefault(b, {})[chan] = {('%g' % round(t, 4)): {'post': {'vector': [round(x, 3) for x in keys[t]]}, 'lerp_mode': 'catmullrom'}
                                                  for t in sorted(keys)}
        a = {'animation_length': self.length, 'bones': bones}
        if self.loop:
            a['loop'] = True
        return a


TENT = ['center_tentacule', 'center_tentacule_back', 'l_back_tentacule', 'r_back_tentacule', 'r_tentacule', 'l_tentacule']
FRONT = {'center_tentacule': -1, 'r_tentacule': -1, 'l_tentacule': -1, 'center_tentacule_back': 1, 'l_back_tentacule': 1, 'r_back_tentacule': 1}
SIDE = {'l_tentacule': 1, 'l_back_tentacule': 1, 'r_tentacule': -1, 'r_back_tentacule': -1, 'center_tentacule': 0, 'center_tentacule_back': 0}


def chain(root, n=6):
    return [root] + ['%s%d' % (root, i) for i in range(2, n + 1)]


def kraken():
    d = load('kraken')
    A = d['animations']
    idle = A['idle']
    for n in ('swing_left', 'swing_right'):
        A[n].pop('loop', None)              # they looped: a held swing replayed itself

    # reel: the right arm cocks back, drives straight out at the target with its segments sliding apart, the hand opens, closes on what it hit and
    # hauls it in to the beak. Contact 0.5-0.75 s. The entity adds the aim pitch to r_shoulder (KrakenModel).
    c = Clip(idle, 1.8)
    c.key(0.35, 'r_shoulder', rot=[34, 0, 6])
    c.key(0.55, 'r_shoulder', rot=[-96, 0, -8])
    c.key(0.85, 'r_shoulder', rot=[-92, 0, -10])
    c.key(1.25, 'r_shoulder', rot=[-58, 0, -4])
    c.key(1.55, 'r_shoulder', rot=[-18, 0, 0])
    for i, b in enumerate(['r_arm', 'r_arm2', 'r_arm3', 'r_arm4']):
        c.key(0.35, b, rot=[18 + 4 * i, 0, 0])
        c.key(0.55 + 0.02 * i, b, rot=[-2, 0, 0], scale=[1, 1.28, 1])
        c.key(0.85, b, rot=[0, 0, 0], scale=[1, 1.24, 1])
        c.key(1.25 + 0.03 * i, b, rot=[-22 - 4 * i, 0, 0], scale=[1, 1.05, 1])
        c.key(1.55, b, scale=[1, 1, 1])
    c.key(0.35, 'r_hand2', rot=[0, 0, 10])
    c.key(0.55, 'r_hand2', rot=[0, 0, -34])
    c.key(0.72, 'r_hand2', rot=[0, 0, 28])
    c.key(1.4, 'r_hand2', rot=[0, 0, 24])
    c.key(0.35, 'body', rot=[-6, 8, 0], pos=[0, 4, 6])
    c.key(0.55, 'body', rot=[9, -10, 0], pos=[0, -2, -10])
    c.key(1.2, 'body', rot=[4, -4, 0], pos=[0, 0, -4])
    c.key(1.25, 'jaw', rot=[0, 0, 0])
    c.key(1.45, 'jaw', rot=[-30, 0, 0])
    c.key(1.6, 'jaw', rot=[4, 0, 0])
    A['reel'] = c.build()

    # undertow: it rears up, every tentacle cocked high, then drives them all straight down into the deep (the tentacles that come up round the
    # target are these). Contact 0.75 s.
    c = Clip(idle, 1.8)
    c.key(0.45, 'body', rot=[-14, 0, 0], pos=[0, 24, 0], scale=[1.04, 1.06, 1.04])
    c.key(0.75, 'body', rot=[14, 0, 0], pos=[0, -16, 0], scale=[1.06, 0.92, 1.06])
    c.key(1.1, 'body', rot=[4, 0, 0], pos=[0, -6, 0])
    for t in TENT:
        f, s = FRONT[t], SIDE[t]
        segs = chain(t)
        c.key(0.45, t, rot=[-60 if f < 0 else 55, 0, 22 * s])
        c.key(0.75, t, rot=[6 * f, 0, 4 * s])
        c.key(1.3, t, rot=[-4 * f, 0, 0])
        for i, b in enumerate(segs[1:]):
            c.key(0.45, b, rot=[(-14 if f < 0 else 14) * (1 + i * 0.2), 0, 0])
            c.key(0.72 + 0.02 * i, b, rot=[0, 0, 0], scale=[1, 1.14, 1])
            c.key(1.0, b, rot=[(6 if f < 0 else -6), 0, 0], scale=[1, 1, 1])
    for side, sh in ((1, 'l_shoulder'), (-1, 'r_shoulder')):
        c.key(0.45, sh, rot=[0, 0, -48 * side])
        c.key(0.75, sh, rot=[0, 0, 12 * side])
    A['undertow'] = c.build()

    # spin: stirring the maelstrom. The body turns a full circle every two seconds, the arms flung out, the tentacles splayed and trailing.
    c = Clip(idle, 2.0, loop=True)
    for tt in (0, 2.0):
        c.key(tt, 'body', rot=[1.3, -180 * tt, 0], add=False)
    c.key(1.0, 'body', rot=[1.3, -180, 0], add=False)
    c.key(0.5, 'body', rot=[1.3, -90, 0], add=False)
    c.key(1.5, 'body', rot=[1.3, -270, 0], add=False)
    for side, sh in ((1, 'l_shoulder'), (-1, 'r_shoulder')):
        for tt in (0, 1.0, 2.0):
            c.key(tt, sh, rot=[(-8 if tt == 1.0 else 8), 0, -62 * side])
    for t in TENT:
        s, f = SIDE[t], FRONT[t]
        for tt in (0, 0.5, 1.0, 1.5, 2.0):
            wob = 6 if int(tt * 2) % 2 else -6
            c.key(tt, t, rot=[22 * f + wob, 0, 34 * s if s else 0])
            c.key(tt, t + '3', rot=[18 + wob, 0, 0])
            c.key(tt, t + '5', rot=[24 - wob, 0, 0])
    A['spin'] = c.build()

    # spew: the mantle swells, it rears and throws its head forward, jaw wide: the ink leaves at 0.75 s.
    c = Clip(idle, 1.6)
    c.key(0.5, 'body', rot=[-18, 0, 0], pos=[0, 8, 10], scale=[1.08, 1.04, 1.08])
    c.key(0.75, 'body', rot=[22, 0, 0], pos=[0, -4, -12], scale=[0.96, 0.98, 0.96])
    c.key(1.1, 'body', rot=[8, 0, 0], pos=[0, -2, -4])
    c.key(0.5, 'mouth', scale=[1.12, 1.22, 1.12])
    c.key(0.78, 'mouth', scale=[0.9, 0.86, 0.9])
    c.key(1.1, 'mouth', scale=[1, 1, 1])
    c.key(0.55, 'jaw', rot=[-8, 0, 0])
    c.key(0.75, 'jaw', rot=[-42, 0, 0])
    c.key(1.0, 'jaw', rot=[-36, 0, 0])
    c.key(1.3, 'jaw', rot=[0, 0, 0])
    for side, sh in ((1, 'l_shoulder'), (-1, 'r_shoulder')):
        c.key(0.5, sh, rot=[20, 0, 22 * side])
        c.key(0.75, sh, rot=[-26, 0, -10 * side])
    A['spew'] = c.build()

    # flinch: struck hard or its grip broken: the body jerks back and up, the arms and tentacles snatch in, and it sags.
    c = Clip(idle, 0.9)
    c.key(0.12, 'body', rot=[-13, 0, 4], pos=[0, 10, 12])
    c.key(0.4, 'body', rot=[6, 0, -2], pos=[0, -6, 2])
    c.key(0.65, 'body', rot=[2, 0, 0], pos=[0, -2, 0])
    for side, sh in ((1, 'l_shoulder'), (-1, 'r_shoulder')):
        c.key(0.12, sh, rot=[26, 0, 16 * side])
        c.key(0.45, sh, rot=[6, 0, 4 * side])
    for t in TENT:
        c.key(0.15, t, rot=[18 * (1 if FRONT[t] < 0 else -1), 0, 0])
        c.key(0.15, t + '3', rot=[22, 0, 0])
        c.key(0.5, t, rot=[-4 * (1 if FRONT[t] < 0 else -1), 0, 0])
    A['flinch'] = c.build()
    save('kraken', d)


def king():
    d = load('king')
    A = d['animations']
    idle = A['idle']
    NECKS = {'L': ['L_neck', 'L_neck2', 'L_neck3', 'L_head'], 'R': ['R_neck', 'R_neck2', 'R_neck3', 'R_head'], 'C': ['neck', 'neck3', 'neck4', 'head']}
    TAIL = ['Tail', 'Tail2', 'Tail3', 'Tail4']

    # pincer: the side heads swing wide (closing the sidesteps) and strike in at 0.55 s; the centre head rears and drives down at 0.9 s
    c = Clip(idle, 1.6)
    for side, sgn in (('L', -1), ('R', 1)):
        n = NECKS[side]
        c.key(0.3, n[0], rot=[-12, 22 * sgn, 0])
        c.key(0.55, n[0], rot=[18, 22 * sgn, 0])
        c.key(0.75, n[0], rot=[12, 16 * sgn, 0])
        c.key(0.3, n[1], rot=[-8, 10 * sgn, 0])
        c.key(0.55, n[1], rot=[12, -14 * sgn, 0])
        c.key(0.3, n[3], rot=[-20, 0, 0])
        c.key(0.55, n[3], rot=[24, -10 * sgn, 0])
    n = NECKS['C']
    c.key(0.5, n[0], rot=[-22, 0, 0])
    c.key(0.9, n[0], rot=[30, 0, 0])
    c.key(1.15, n[0], rot=[22, 0, 0])
    c.key(0.5, n[1], rot=[-10, 0, 0])
    c.key(0.9, n[1], rot=[16, 0, 0])
    c.key(0.5, n[3], rot=[-30, 0, 0])
    c.key(0.9, n[3], rot=[20, 0, 0])
    c.key(0.5, 'jaw', rot=[-30, 0, 0])
    c.key(0.9, 'jaw', rot=[0, 0, 0])
    c.key(0.5, 'Torso', rot=[-6, 0, 0])
    c.key(0.9, 'Torso', rot=[8, 0, 0])
    A['pincer'] = c.build()

    # tail flail: the tail cocked to one side and raked across behind and round the flank, each joint a beat after the last; the torso counters
    for name, sgn in (('tail_flail_l', 1), ('tail_flail_r', -1)):
        c = Clip(idle, 1.6)
        for i, b in enumerate(TAIL):
            lag = 0.05 * i
            c.key(0.4, b, rot=[-6, 34 * sgn, 0])
            c.key(0.72 + lag, b, rot=[4, -48 * sgn, 0])
            c.key(1.0 + lag, b, rot=[0, -30 * sgn, 0])
        c.key(0.4, 'Torso', rot=[0, -10 * sgn, 0])
        c.key(0.72, 'Torso', rot=[0, 14 * sgn, 0])
        c.key(0.4, 'body', rot=[0, -6 * sgn, 0])
        c.key(0.75, 'body', rot=[0, 8 * sgn, 0])
        A[name] = c.build()

    # pin: he rears, the right foot comes up and down on whatever is before him (0.65 s), holds it there and the centre head bites (1.2 s)
    c = Clip(idle, 2.0)
    c.key(0.4, 'body', rot=[-10, 0, 0], pos=[0, 10, 0])
    c.key(0.65, 'body', rot=[8, 0, 0], pos=[0, -2, -6])
    c.key(1.5, 'body', rot=[6, 0, 0], pos=[0, -2, -6])
    c.key(0.42, 'R_tight', rot=[-58, 0, 0])
    c.key(0.65, 'R_tight', rot=[-34, 0, 0])
    c.key(1.5, 'R_tight', rot=[-32, 0, 0])
    c.key(0.42, 'R_leg', rot=[34, 0, 0])
    c.key(0.65, 'R_leg', rot=[10, 0, 0])
    c.key(1.5, 'R_leg', rot=[12, 0, 0])
    c.key(0.65, 'R_foot', rot=[22, 0, 0])
    n = NECKS['C']
    c.key(0.9, n[0], rot=[-14, 0, 0])
    c.key(1.2, n[0], rot=[34, 0, 0])
    c.key(1.4, n[0], rot=[26, 0, 0])
    c.key(0.95, n[3], rot=[-16, 0, 0])
    c.key(1.2, n[3], rot=[22, 0, 0])
    c.key(1.0, 'jaw', rot=[-34, 0, 0])
    c.key(1.2, 'jaw', rot=[0, 0, 0])
    A['pin'] = c.build()

    # charge (loop): head low, necks forward, a pounding run, the tail streaming
    c = Clip(idle, 0.8, loop=True)
    for tt in (0, 0.4, 0.8):
        ph = 1 if tt in (0, 0.8) else -1
        c.key(tt, 'body', rot=[12, 0, 0], pos=[0, 2 if ph > 0 else -1, 0])
        c.key(tt, 'L_tight', rot=[-34 * ph, 0, 0])
        c.key(tt, 'R_tight', rot=[34 * ph, 0, 0])
        c.key(tt, 'L_leg', rot=[20 if ph > 0 else 4, 0, 0])
        c.key(tt, 'R_leg', rot=[4 if ph > 0 else 20, 0, 0])
        for side in 'LRC':
            c.key(tt, NECKS[side][0], rot=[16, 0, 0])
        c.key(tt, 'Tail', rot=[-4, 8 * ph, 0])
        c.key(tt, 'Tail3', rot=[0, -10 * ph, 0])
    for tt, ph in ((0.2, 0), (0.6, 0)):
        c.key(tt, 'body', rot=[12, 0, 0], pos=[0, 4, 0])
    A['charge'] = c.build()

    # skid: brakes hard, the legs braced, then stands winded with the heads hanging (the opening)
    c = Clip(idle, 1.6)
    c.key(0.2, 'body', rot=[-14, 0, 0], pos=[0, -3, 0])
    c.key(0.5, 'body', rot=[6, 0, 0], pos=[0, -4, 0])
    c.key(1.3, 'body', rot=[4, 0, 0], pos=[0, -3, 0])
    for side in ('L_tight', 'R_tight'):
        c.key(0.2, side, rot=[-30, 0, 0])
        c.key(0.5, side, rot=[-8, 0, 0])
    for side in 'LRC':
        c.key(0.5, NECKS[side][0], rot=[30, 0, 0])
        c.key(1.2, NECKS[side][0], rot=[34, 0, 0])
        c.key(0.6, NECKS[side][3], rot=[18, 0, 0])
    A['skid'] = c.build()
    save('king', d)


def queen():
    d = load('queen')
    A = d['animations']
    idle = A['idle']
    NECKS = {'L': ['L_neck', 'L_neck2', 'L_neck3', 'L_head'], 'R': ['R_neck', 'R_neck2', 'R_neck3', 'R_head'], 'C': ['neck', 'neck3', 'neck4', 'head']}

    # hover cast: she leans back on the air, three heads raised and fanned, jaws wide, then thrown forward together at 0.7 s (the cast)
    c = Clip(idle, 1.4)
    c.key(0.45, 'body', rot=[-14, 0, 0], pos=[0, 6, 0])
    c.key(0.7, 'body', rot=[6, 0, 0], pos=[0, 2, 0])
    for side, sgn in (('L', -1), ('R', 1), ('C', 0)):
        n = NECKS[side]
        c.key(0.45, n[0], rot=[-26, 16 * sgn, 0])
        c.key(0.7, n[0], rot=[12, 6 * sgn, 0])
        c.key(0.45, n[3], rot=[-18, 0, 0])
        c.key(0.7, n[3], rot=[10, 0, 0])
    for jaw in ('jaw', 'L_jaw', 'R_jaw'):
        c.key(0.45, jaw, rot=[-28, 0, 0])
        c.key(0.8, jaw, rot=[-6, 0, 0])
    A['hover_cast'] = c.build()

    # blink: she folds in on herself (necks back, tail curled, the body drawn small) and is gone at 0.3 s; the same unfolding when she arrives
    c = Clip(idle, 0.6)
    c.key(0.3, 'body', scale=[0.82, 0.82, 0.82], rot=[-10, 0, 0])
    for side in 'LRC':
        c.key(0.3, NECKS[side][0], rot=[-36, 0, 0])
    c.key(0.3, 'Tail', rot=[-26, 0, 0])
    c.key(0.3, 'Tail3', rot=[-30, 0, 0])
    A['blink'] = c.build()

    # orbit cast: the heads weave round each other, tracing the orbit she bends, the body rolling with them
    c = Clip(idle, 1.6)
    for i, tt in enumerate((0.2, 0.5, 0.8, 1.1, 1.35)):
        ph = math.pi * i / 2
        c.key(tt, 'L_neck', rot=[-10 + 12 * math.sin(ph), -26 * math.cos(ph), 0])
        c.key(tt, 'R_neck', rot=[-10 - 12 * math.sin(ph), 26 * math.cos(ph), 0])
        c.key(tt, 'neck', rot=[-14 + 14 * math.cos(ph), 18 * math.sin(ph), 0])
        c.key(tt, 'body', rot=[-4, 0, 8 * math.sin(ph)])
    A['orbit_cast'] = c.build()
    save('queen', d)


def nightmare():
    """The Nightmare's new clips (docs/ANTARCHY_OVERHAUL.md, the Nightmare). Front -z; wings span x, tail runs +z. Its existing clips are kept."""
    d = load('nightmare')
    A = d['animations']
    idle = A['idle']
    TAIL = ['Tail', 'Tail2', 'Tail3']

    # tail spike (one per side, sgn +1: the target on its left, +x): it drops a shoulder away, the tail cocks round the far side, then whips across
    # and drives the hooked spike in at 0.5 s; the body follows through and settles.
    for name, sgn in (('tail_spike_l', 1), ('tail_spike_r', -1)):
        c = Clip(idle, 1.1)
        c.key(0.3, 'torso', rot=[0, 14 * sgn, -8 * sgn])
        c.key(0.5, 'torso', rot=[4, -22 * sgn, 10 * sgn])
        c.key(0.8, 'torso', rot=[0, -10 * sgn, 4 * sgn])
        for i, b in enumerate(TAIL):
            c.key(0.3, b, rot=[-10 - 6 * i, -40 * sgn, 0])
            c.key(0.5 - 0.04 * (2 - i), b, rot=[6, 58 * sgn, 0])
            c.key(0.62, b, rot=[2, 46 * sgn, 0])
            c.key(0.9, b, rot=[0, 10 * sgn, 0])
        c.key(0.3, 'neck', rot=[-8, -18 * sgn, 0])
        c.key(0.55, 'neck', rot=[4, 12 * sgn, 0])
        A[name] = c.build()

    # hag ride: it lands on the target, hind claws gripping, wings mantled and beating for balance, and the head drives down to bite twice
    # (contact 0.75 and 1.55 s); the jaw gapes before each.
    c = Clip(idle, 2.4)
    for tt in (0.2, 2.1):
        c.key(tt, 'torso', rot=[22, 0, 0], pos=[0, -2, -4])
    for leg, tg, ft in (('R_Tight', 'R_leg', 'R_foot'), ('L_Tight', 'L_leg', 'L_foot')):
        c.key(0.2, leg, rot=[-34, 0, 0])
        c.key(2.1, leg, rot=[-34, 0, 0])
        c.key(0.2, tg, rot=[26, 0, 0])
        c.key(2.1, tg, rot=[26, 0, 0])
        c.key(0.2, ft, rot=[30, 0, 0])
        c.key(2.1, ft, rot=[30, 0, 0])
    for side in (1, -1):
        w = 'L_Wing' if side > 0 else 'R_Wing'
        for i, tt in enumerate((0.2, 0.55, 0.9, 1.25, 1.6, 1.95)):
            up = i % 2 == 0
            c.key(tt, w, rot=[-10, 0, (-38 if up else 6) * side])
            c.key(tt, w + '3', rot=[0, 0, (-20 if up else 14) * side])
    for bite in (0.75, 1.55):
        c.key(bite - 0.25, 'neck', rot=[-24, 0, 0])
        c.key(bite - 0.25, 'head', rot=[-14, 0, 0])
        c.key(bite - 0.2, 'jaw', rot=[34, 0, 0])
        c.key(bite, 'neck', rot=[34, 0, 0])
        c.key(bite, 'head', rot=[24, 0, 0])
        c.key(bite + 0.04, 'jaw', rot=[-6, 0, 0])
        c.key(bite + 0.3, 'neck', rot=[10, 0, 0])
    for i, b in enumerate(TAIL):
        for k, tt in enumerate((0.4, 1.0, 1.6, 2.1)):
            c.key(tt, b, rot=[-8, (14 if k % 2 else -14) * (1 + 0.3 * i), 0])
    A['hag_ride'] = c.build()

    # eclipse: it rears, wings thrown wide, then sweeps them forward and down round what is in front of it until the tips meet (closed 0.8 to
    # 1.25 s); the head lunges into the dark it has made at 1.3 s.
    c = Clip(idle, 1.8)
    c.key(0.35, 'torso', rot=[-26, 0, 0], pos=[0, 4, 2])
    c.key(0.8, 'torso', rot=[18, 0, 0], pos=[0, -2, -6])
    c.key(1.3, 'torso', rot=[24, 0, 0], pos=[0, -3, -8])
    c.key(1.6, 'torso', rot=[6, 0, 0])
    for side in (1, -1):
        w = 'L_Wing' if side > 0 else 'R_Wing'
        c.key(0.35, w, rot=[-20, -10 * side, -50 * side])
        c.key(0.8, w, rot=[20, 70 * side, 30 * side])
        c.key(1.25, w, rot=[22, 74 * side, 34 * side])
        c.key(1.55, w, rot=[0, 20 * side, 0])
        c.key(0.35, w + '2', rot=[0, 0, -10 * side])
        c.key(0.8, w + '2', rot=[0, 40 * side, 20 * side])
        c.key(1.25, w + '2', rot=[0, 44 * side, 22 * side])
        c.key(0.8, w + '3', rot=[0, 50 * side, 30 * side])
        c.key(1.25, w + '3', rot=[0, 54 * side, 30 * side])
    c.key(0.35, 'neck', rot=[-30, 0, 0])
    c.key(1.1, 'neck', rot=[-10, 0, 0])
    c.key(1.3, 'neck', rot=[38, 0, 0])
    c.key(1.1, 'jaw', rot=[36, 0, 0])
    c.key(1.33, 'jaw', rot=[-6, 0, 0])
    A['eclipse'] = c.build()
    save('nightmare', d)


def basilisk():
    """The Basilisk's new clips (docs/ANTARCHY_OVERHAUL.md, the Basilisk). Front -z, the neck rises from upper_body to the head; the tail (five
    segments) already lies curled to one side in its idle: the Coil closes that ring."""
    d = load('basilisk')
    A = d['animations']
    idle = A['idle']
    NECK = ['neck', 'neck_1', 'neck_2', 'neck_3']
    TAIL = ['tail', 'tail_2', 'tail_3', 'tail_4', 'tail_5']

    # strike: it draws the neck back into an S (0.2 to 0.55 s), then shoots it straight at the target, jaw wide, contact 0.75 s; it hangs
    # extended (the opening) and draws back.
    c = Clip(idle, 1.4)
    for i, b in enumerate(NECK):
        c.key(0.2, b, rot=[(-22, 30, -28, 24)[i] * 0.5, 0, 0])
        c.key(0.55, b, rot=[(-22, 30, -28, 24)[i], 0, 0])
        c.key(0.75, b, rot=[(26, -8, 12, -6)[i], 0, 0])
        c.key(1.0, b, rot=[(24, -6, 10, -4)[i], 0, 0])
    c.key(0.55, 'head', rot=[-18, 0, 0])
    c.key(0.75, 'head', rot=[-8, 0, 0])
    c.key(0.55, 'jaw', rot=[-10, 0, 0])
    c.key(0.7, 'jaw', rot=[28, 0, 0])
    c.key(0.8, 'jaw', rot=[-24, 0, 0])
    c.key(0.55, 'upper_body', rot=[-8, 0, 0], pos=[0, 0, 6])
    c.key(0.75, 'upper_body', rot=[10, 0, 0], pos=[0, 0, -12])
    c.key(1.0, 'upper_body', rot=[8, 0, 0], pos=[0, 0, -10])
    for i, b in enumerate(TAIL):
        c.key(0.55, b, rot=[0, -10, 0])
        c.key(0.8, b, rot=[0, 8, 0])
    for side in ('eye_brow_l', 'eye_brow_r'):
        c.key(0.5, side, rot=[-25, 0, 0])
    A['strike'] = c.build()

    # coil: the tail swings round and closes its ring tight and high (what it holds is pinned inside), the neck arching over it and the head
    # looking down into the ring; the squeeze pulses (0.9, 1.5, 2.1 s) and lets go at 2.6 s.
    c = Clip(idle, 3.0)
    for i, b in enumerate(TAIL):
        c.key(0.35, b, rot=[-6, 18, 0])
        for k, tt in enumerate((0.6, 0.9, 1.2, 1.5, 1.8, 2.1, 2.4)):
            tight = 1.0 if k % 2 else 0.85
            c.key(tt, b, rot=[-10 * tight, (22, 18, 16, 20, 22)[i] * tight, 0], pos=[0, 2 if i else 0, 0])
        c.key(2.6, b, rot=[0, -6, 0])
    c.key(0.6, 'upper_body', rot=[0, -26, 0])
    c.key(2.4, 'upper_body', rot=[0, -26, 0])
    for i, b in enumerate(NECK):
        c.key(0.6, b, rot=[(-6, 18, -10, 20)[i], (-12, -10, -8, 0)[i], 0])
        c.key(2.4, b, rot=[(-6, 18, -10, 20)[i], (-12, -10, -8, 0)[i], 0])
    c.key(0.6, 'head', rot=[24, -10, 0])
    for tt in (0.9, 1.5, 2.1):
        c.key(tt - 0.1, 'jaw', rot=[10, 0, 0])
        c.key(tt, 'jaw', rot=[-20, 0, 0])
    A['coil'] = c.build()

    # shed: a shudder down its length (the skin splits); it goes from head to tail in a wave
    c = Clip(idle, 0.8)
    for i, b in enumerate(['head'] + NECK[::-1] + ['upper_body'] + TAIL):
        t0 = 0.08 + 0.06 * i
        c.key(t0, b, rot=[0, 0, 8 if i % 2 else -8], scale=[1.06, 1.06, 1.06])
        c.key(t0 + 0.12, b, rot=[0, 0, 0], scale=[1, 1, 1])
    A['shed'] = c.build()
    save('basilisk', d)


def emperor_scorpion():
    """The Emperor Scorpion's new clips (docs/ANTARCHY_OVERHAUL.md). Front -z; claws on right_arm/right_arm2/right_claw (pincer jaw right_claw_open:
    y -32.5 open, +7.5 shut, as its own snap); the tail rises from tail_base over the back (sting swings tail_base 90 forward)."""
    d = load('emperor_scorpion')
    A = d['animations']
    idle = A['idle']
    REACH = {'right_arm': [36.3, 33.2, 61.3], 'right_arm2': [-7.5, -34.5, 8.6], 'right_claw': [-0.6, -29.9, 12.8]}     # its snap at full stretch
    LIFT = {'right_arm': [12.0, 30.0, 40.0], 'right_arm2': [-12.0, -40.0, 10.0], 'right_claw': [-0.6, -20.0, 12.6]}     # holding up what it caught

    # pin: the right claw shoots out open, shuts on the target at 0.45 s and lifts it; the tail comes over and stings what it holds at 1.0 and
    # 1.6 s; it lets go at 2.0 s.
    c = Clip(idle, 2.4)
    for b in REACH:
        c.key(0.3, b, rot=REACH[b], add=False)
        c.key(0.5, b, rot=REACH[b], add=False)
        c.key(0.8, b, rot=LIFT[b], add=False)
        c.key(1.9, b, rot=LIFT[b], add=False)
    c.key(0.3, 'right_claw_open', rot=[0, -40, 0], add=False)
    c.key(0.45, 'right_claw_open', rot=[0, 7.5, 0], add=False)
    c.key(1.95, 'right_claw_open', rot=[0, 7.5, 0], add=False)
    c.key(2.1, 'right_claw_open', rot=[0, -40, 0], add=False)
    for hit in (1.0, 1.6):
        c.key(hit - 0.3, 'tail_base', rot=[20, 0, 0], add=False)
        c.key(hit, 'tail_base', rot=[92, -18, 0], add=False)
        c.key(hit - 0.3, 'tail', rot=[30, 0, 0], add=False)
        c.key(hit, 'tail', rot=[25, 0, 0], add=False)
        c.key(hit - 0.3, 'tail2', rot=[42, 0, 0], add=False)
        c.key(hit, 'tail2', rot=[37, 0, 0], add=False)
        c.key(hit + 0.15, 'tail_base', rot=[70, -14, 0], add=False)
        c.key(hit - 0.3, 'torso', rot=[-22, 8, 0], add=False)
        c.key(hit, 'torso', rot=[30, 8, 0], add=False)
        c.key(hit + 0.2, 'torso', rot=[-6, 8, 0], add=False)
    A['pin'] = c.build()

    # tail sweep (sgn +1: the target on its left, +x): the tail drops flat and swings round from the far side, low along the ground, contact
    # 0.5 to 0.65 s; the body braces against it.
    for name, sgn in (('tail_sweep_l', 1), ('tail_sweep_r', -1)):
        c = Clip(idle, 1.2)
        c.key(0.3, 'tail_base', rot=[-14, -70 * sgn, 0], add=False)
        c.key(0.5, 'tail_base', rot=[-18, 25 * sgn, 0], add=False)
        c.key(0.65, 'tail_base', rot=[-16, 95 * sgn, 0], add=False)
        c.key(0.9, 'tail_base', rot=[-8, 75 * sgn, 0], add=False)
        c.key(0.3, 'tail', rot=[-5, 0, 0], add=False)
        c.key(0.65, 'tail', rot=[-2, 0, 0], add=False)
        c.key(0.3, 'tail2', rot=[10, 0, 0], add=False)
        c.key(0.65, 'tail2', rot=[6, 0, 0], add=False)
        c.key(0.3, 'torso', rot=[0, 12 * sgn, 0])
        c.key(0.6, 'torso', rot=[0, -14 * sgn, 0])
        A[name] = c.build()

    # burrow: it noses down and digs, the body sinking out of sight by 0.8 s (held); emerge: it bursts up through the ground claws high
    c = Clip(idle, 0.9)
    c.key(0.3, 'body', rot=[18, 0, 0], pos=[0, -6, 0])
    c.key(0.8, 'body', rot=[24, 0, 0], pos=[0, -46, 0])
    c.key(0.9, 'body', rot=[24, 0, 0], pos=[0, -46, 0])
    for b in ('right_arm', 'left_arm'):
        c.key(0.2, b, rot=[30, 0, 0])
        c.key(0.4, b, rot=[-10, 0, 0])
        c.key(0.6, b, rot=[30, 0, 0])
    a = c.build()
    a['loop'] = 'hold_on_last_frame'
    A['burrow'] = a
    c = Clip(idle, 1.1)
    c.key(0.0, 'body', rot=[-20, 0, 0], pos=[0, -46, 0])
    c.key(0.25, 'body', rot=[-28, 0, 0], pos=[0, 8, 0])
    c.key(0.6, 'body', rot=[-6, 0, 0], pos=[0, 0, 0])
    for b, sgn in (('right_arm', -1), ('left_arm', 1)):
        c.key(0.25, b, rot=[-40, 0, 30 * sgn])
        c.key(0.6, b, rot=[-10, 0, 10 * sgn])
    c.key(0.25, 'tail_base', rot=[-20, 0, 0])
    A['emerge'] = c.build()
    save('emperor_scorpion', d)


def hercules_beetle():
    """The Hercules Beetle's new clips (docs/ANTARCHY_OVERHAUL.md: a wrestler; it moves you). Front -z; the long upper horn (upper_mandibule) and
    the lower horn close like a pincer; the golden wingcases open as in its open_wings (left 25.3/46.6/4.9), the wings are scaled 0 at rest."""
    d = load('hercules_beetle')
    A = d['animations']
    idle = A['idle']
    CASE_L, CASE_R = [25.3, 46.6, 4.9], [25.3, -46.6, -4.9]

    # horn lift: it dips the horns under the target (0.3 s), shuts them on it (0.45 s), rears up lifting it overhead (0.75 s) and flicks it back
    # over itself (1.0 s: the throw); then it settles.
    c = Clip(idle, 1.6)
    c.key(0.3, 'torso', rot=[10, 0, 0], pos=[0, -2, -4])
    c.key(0.3, 'neck', rot=[12, 0, 0])
    c.key(0.3, 'head', rot=[22, 0, 0])
    c.key(0.3, 'upper_mandibule', rot=[-12, 0, 0])
    c.key(0.3, 'lower_mandibule', rot=[-16, 0, 0])
    c.key(0.45, 'upper_mandibule', rot=[6, 0, 0])
    c.key(0.45, 'lower_mandibule', rot=[10, 0, 0])
    c.key(0.75, 'torso', rot=[-20, 0, 0], pos=[0, 3, 2])
    c.key(0.75, 'neck', rot=[-24, 0, 0])
    c.key(0.75, 'head', rot=[-42, 0, 0])
    c.key(0.95, 'upper_mandibule', rot=[6, 0, 0])
    c.key(1.0, 'head', rot=[-62, 0, 0])
    c.key(1.05, 'upper_mandibule', rot=[-14, 0, 0])
    c.key(1.05, 'lower_mandibule', rot=[-10, 0, 0])
    c.key(1.35, 'torso', rot=[2, 0, 0])
    c.key(1.35, 'head', rot=[-8, 0, 0])
    for w in ('left_wing', 'right_wing'):
        c.key(0.0, w, scale=[0, 0, 0], add=False)
        c.key(1.6, w, scale=[0, 0, 0], add=False)
    A['horn_lift'] = c.build()

    # wingcase gale: the cases snap open, the wings unfold and beat flat out at full speed (0.4 to 1.5 s), the body braced back against it
    c = Clip(idle, 1.8)
    c.key(0.15, 'left_wingcase', rot=[0, 0, 0], add=False)
    c.key(0.3, 'left_wingcase', rot=CASE_L, add=False)
    c.key(1.55, 'left_wingcase', rot=CASE_L, add=False)
    c.key(1.75, 'left_wingcase', rot=[0, 0, 0], add=False)
    c.key(0.15, 'right_wingcase', rot=[0, 0, 0], add=False)
    c.key(0.3, 'right_wingcase', rot=CASE_R, add=False)
    c.key(1.55, 'right_wingcase', rot=CASE_R, add=False)
    c.key(1.75, 'right_wingcase', rot=[0, 0, 0], add=False)
    for w, sgn in (('left_wing', 1), ('right_wing', -1)):
        c.key(0.25, w, scale=[0, 0, 0], add=False)
        c.key(0.35, w, scale=[1, 1, 1], add=False)
        c.key(1.5, w, scale=[1, 1, 1], add=False)
        c.key(1.65, w, scale=[0, 0, 0], add=False)
        t = 0.4
        k = 0
        while t <= 1.45:
            c.key(round(t, 4), w, rot=[(70 if k % 2 == 0 else -30), 22.5 * sgn, 0], add=False)
            t += 0.0625
            k += 1
    c.key(0.4, 'torso', rot=[-10, 0, 0], pos=[0, 0, 3])
    c.key(1.45, 'torso', rot=[-10, 0, 0], pos=[0, 0, 3])
    c.key(0.4, 'head', rot=[-8, 0, 0])
    a = c.build()
    a['bones']['left_wing']['scale']['0'] = {'post': {'vector': [0, 0, 0]}, 'lerp_mode': 'catmullrom'}
    a['bones']['right_wing']['scale']['0'] = {'post': {'vector': [0, 0, 0]}, 'lerp_mode': 'catmullrom'}
    A['gale'] = a

    # drop: hanging in the air over the target, wings beating (to 0.4 s), it folds them and falls nose down; impact 0.75 s, the body slammed flat
    c = Clip(idle, 1.3)
    c.key(0.0, 'left_wingcase', rot=CASE_L, add=False)
    c.key(0.45, 'left_wingcase', rot=CASE_L, add=False)
    c.key(0.6, 'left_wingcase', rot=[0, 0, 0], add=False)
    c.key(0.0, 'right_wingcase', rot=CASE_R, add=False)
    c.key(0.45, 'right_wingcase', rot=CASE_R, add=False)
    c.key(0.6, 'right_wingcase', rot=[0, 0, 0], add=False)
    for w, sgn in (('left_wing', 1), ('right_wing', -1)):
        for k, t in enumerate((0.0, 0.1, 0.2, 0.3, 0.4)):
            c.key(t, w, rot=[(70 if k % 2 == 0 else -30), 22.5 * sgn, 0], add=False, scale=[1, 1, 1])
        c.key(0.55, w, scale=[0, 0, 0], add=False)
    c.key(0.5, 'torso', rot=[18, 0, 0])
    c.key(0.75, 'torso', rot=[4, 0, 0], pos=[0, -4, 0], scale=[1.08, 0.86, 1.08])
    c.key(0.9, 'torso', rot=[-4, 0, 0], pos=[0, 1, 0], scale=[0.97, 1.04, 0.97])
    c.key(0.75, 'head', rot=[12, 0, 0])
    A['drop'] = c.build()
    save('hercules_beetle', d)


def stratoshark():
    """The Stratoshark's new clips (docs/ANTARCHY_OVERHAUL.md: a pack of sky sharks). Front -z; the jaw opens on +x; +x on `shark` dips the nose.
    The golden halo over its head is a weapon: `halo_throw` flicks it off (the halo hidden, held there) until `halo_catch` puts it back."""
    d = load('stratoshark')
    A = d['animations']
    idle = A['idle']

    # snap: two quick bites in the air, a short lunge with each
    c = Clip(idle, 0.6)
    c.key(0.1, 'head', rot=[-10, 0, 0])
    for t0 in (0.15, 0.35):
        c.key(t0, 'jaw', rot=[55, 0, 0], add=False)
        c.key(t0 + 0.07, 'jaw', rot=[-4, 0, 0], add=False)
        c.key(t0, 'shark', pos=[0, 0, 2])
        c.key(t0 + 0.07, 'shark', pos=[0, 0, -6])
    A['snap'] = c.build()

    # breach: it rears nose-up (0.2 s), tips over into a vertical dive with a barrel roll, wings folded back, jaw opening as it falls; bite 0.85 s
    c = Clip(idle, 1.2)
    c.key(0.2, 'shark', rot=[-30, 0, 0], add=False)
    c.key(0.45, 'shark', rot=[80, 0, 0], add=False)
    c.key(0.9, 'shark', rot=[80, 0, 0], add=False)
    c.key(1.15, 'shark', rot=[0, 0, 0], add=False)
    c.ch.setdefault('torso', {})['rotation'] = {0: [0, 0, 0], 0.45: [0, 0, 0], 0.65: [0, 0, 180], 0.85: [0, 0, 360], 1.2: [0, 0, 360]}
    for side, sgn in (('left', 1), ('right', -1)):
        for b in ('%s_wing' % side, '%s_wing_back' % side):
            c.key(0.4, b, rot=[0, 0, -80 * sgn], add=False)
            c.key(0.9, b, rot=[0, 0, -80 * sgn], add=False)
            c.key(1.15, b, rot=[0, 0, -47.5 * sgn], add=False)
    c.key(0.7, 'jaw', rot=[65, 0, 0], add=False)
    c.key(0.85, 'jaw', rot=[-5, 0, 0], add=False)
    a = c.build()
    a['bones']['torso']['rotation'] = {('%g' % t): {'vector': v} for t, v in sorted(c.ch['torso']['rotation'].items())}
    A['breach'] = a

    # halo throw: the head flicks up and over and the halo leaves (hidden from 0.35 s, held so until the catch)
    c = Clip(idle, 0.6)
    c.key(0.2, 'head', rot=[-24, 0, 0])
    c.key(0.35, 'head', rot=[18, 0, 0])
    c.key(0.55, 'head', rot=[0, 0, 0])
    c.key(0.3, 'halo', scale=[1.3, 1.3, 1.3], add=False)
    c.key(0.36, 'halo', scale=[0, 0, 0], add=False)
    c.key(0.6, 'halo', scale=[0, 0, 0], add=False)
    a = c.build()
    a['loop'] = 'hold_on_last_frame'
    a['bones']['halo']['scale']['0'] = {'post': {'vector': [1, 1, 1]}, 'lerp_mode': 'catmullrom'}
    A['halo_throw'] = a
    c = Clip(idle, 0.4)
    c.key(0.0, 'halo', scale=[0, 0, 0], add=False)
    c.key(0.1, 'halo', scale=[1.4, 1.4, 1.4], add=False)
    c.key(0.25, 'halo', scale=[1, 1, 1], add=False)
    c.key(0.1, 'head', rot=[-12, 0, 0])
    A['halo_catch'] = c.build()
    save('stratoshark', d)


def mantis():
    """The Mantis's new clips (docs/ANTARCHY_OVERHAUL.md: a stalker). Front -z; the raptorial arm is rightArm/rightElbow/rightClaw (and left), its
    rest folded (elbow -115, claw 87.5); its own `attack` throws them out (arm -55, elbow -72.5) and snaps the claw to 145."""
    d = load('mantis')
    A = d['animations']
    idle = A['idle']
    ARMS = (('right', 1), ('left', -1))

    # feint: half the strike: the arms flick out (0.15 s) and snap back folded (0.3 s): a dodge made for this is the wrong one
    c = Clip(idle, 0.5)
    for side, sgn in ARMS:
        c.key(0.15, side + 'Arm', rot=[-30, 0, 0])
        c.key(0.15, side + 'Elbow', rot=[30, 0, 0])
        c.key(0.3, side + 'Arm', rot=[4, 0, 0])
        c.key(0.3, side + 'Elbow', rot=[-6, 0, 0])
    c.key(0.15, 'body', rot=[-10, 0, 0])
    A['feint'] = c.build()

    # catch: both arms shoot straight out at full stretch (0.2 s), the claws snap shut (0.28 s) and haul back in (0.75 s) with what they hold
    c = Clip(idle, 1.1)
    for side, sgn in ARMS:
        for t in (0.2, 0.4):
            c.key(t, side + 'Arm', rot=[-12, 6 * sgn, -18 * sgn], add=False)
            c.key(t, side + 'Elbow', rot=[-8, 0, 0], scale=[1, 1, 1.7], add=False)
        c.key(0.2, side + 'Claw', rot=[20, 0, 0], add=False)
        c.key(0.28, side + 'Claw', rot=[140, 0, 0], add=False)
        c.key(0.75, side + 'Arm', rot=[0, 16 * sgn, -16 * sgn], add=False)
        c.key(0.75, side + 'Elbow', rot=[-95, 0, 0], scale=[1, 1, 1], add=False)
    c.key(0.2, 'body', rot=[-12, 0, 0])
    c.key(0.75, 'body', rot=[8, 0, 0])
    A['catch'] = c.build()

    # display: the threat: it rears upright, both pairs of wings flung wide and the arms raised and spread (held 0.4 to 1.3 s), then folds
    c = Clip(idle, 1.6)
    for t0, t1 in ((0.35, 1.3),):
        c.key(t0, 'body', rot=[-28, 0, 0])
        c.key(t1, 'body', rot=[-28, 0, 0])
        c.key(t0, 'neck', rot=[-12, 0, 0])
        c.key(t1, 'neck', rot=[-12, 0, 0])
        for side, sgn in ARMS:
            for b, rot in ((side + 'Arm', [-60, 0, 40 * sgn]), (side + 'Elbow', [40, 0, 0])):
                c.key(t0, b, rot=rot)
                c.key(t1, b, rot=rot)
            for b, rot in ((side + 'UpperWing', [-20, 80 * sgn, 30 * -sgn]), (side + 'LowerWing', [-10, 50 * sgn, 50 * -sgn])):
                c.key(t0, b, rot=rot)
                c.key(t0 + 0.08, b, rot=[r * 1.1 for r in rot])
                c.key(t1, b, rot=rot)
    A['display'] = c.build()
    save('mantis', d)


def manticore():
    """The Manticore's new clips (docs/ANTARCHY_OVERHAUL.md). Front -z; the scorpion tail (tail, tail2, tail3, sting) curls up over its back
    (+x on each segment curls it forward); its own `sting` swings tail 77.5 and the sting -90."""
    d = load('manticore')
    A = d['animations']
    idle = A['idle']

    # quill volley: it plants its feet, cocks the tail far back (0.25 s) and whips it forward over its head (0.45 s: the quills leave) twice
    c = Clip(idle, 1.1)
    for t0 in (0.0, 0.45):
        c.key(t0 + 0.2, 'tail', rot=[-30, 0, 0])
        c.key(t0 + 0.2, 'tail2', rot=[-20, 0, 0])
        c.key(t0 + 0.2, 'tail3', rot=[-15, 0, 0])
        c.key(t0 + 0.35, 'tail', rot=[40, 0, 0])
        c.key(t0 + 0.35, 'tail2', rot=[10, 0, 0])
        c.key(t0 + 0.35, 'tail3', rot=[-25, 0, 0])
        c.key(t0 + 0.35, 'sting', rot=[-40, 0, 0])
    c.key(0.2, 'torso', rot=[-6, 0, 0])
    c.key(0.35, 'torso', rot=[8, 0, 0])
    for leg in ('left_leg', 'right_leg'):
        c.key(0.15, leg, rot=[-14, 0, 0])
        c.key(0.95, leg, rot=[-14, 0, 0])
    A['volley'] = c.build()

    # pounce: a crouch (0.2 s), the wings beat down once (0.35 s) and it springs, forelegs reaching (0.4 to 0.7 s), landing on what it hit
    c = Clip(idle, 1.0)
    c.key(0.2, 'torso', rot=[8, 0, 0], pos=[0, -4, 2])
    c.key(0.4, 'torso', rot=[-16, 0, 0], pos=[0, 2, -2])
    c.key(0.75, 'torso', rot=[10, 0, 0], pos=[0, -2, 0])
    for w, sgn in (('left_wing', 1), ('right_wing', -1)):
        c.key(0.2, w, rot=[0, 0, -60 * sgn])
        c.key(0.35, w, rot=[0, 0, 40 * sgn])
        c.key(0.6, w, rot=[0, 0, -20 * sgn])
    for leg in ('left_leg', 'right_leg'):
        c.key(0.2, leg, rot=[20, 0, 0])
        c.key(0.45, leg, rot=[-70, 0, 0])
        c.key(0.75, leg, rot=[-10, 0, 0])
    for leg in ('back_leg_left', 'back_leg_right'):
        c.key(0.2, leg, rot=[-20, 0, 0])
        c.key(0.45, leg, rot=[50, 0, 0])
    c.key(0.45, 'jaw', rot=[30, 0, 0])
    c.key(0.75, 'jaw', rot=[-4, 0, 0])
    A['pounce'] = c.build()
    save('manticore', d)


def springbug():
    """The Springbug's new clips (docs/ANTARCHY_OVERHAUL.md: a leaping ambusher). Front -z; long legs out to the sides (thigh, knee, leg, foot;
    +z on a right thigh lifts the leg), raptorial arms (rightArm/rightElbow/rightClaw) in front."""
    d = load('springbug')
    A = d['animations']
    idle = A['idle']
    SIDES = (('Right', 1), ('Left', -1))

    # stomp: it rears its front legs high (0.3 s) and drives them down together (0.42 s): the ground at its front shakes
    c = Clip(idle, 0.9)
    for side, sgn in SIDES:
        c.key(0.3, 'front%sThigh' % side, rot=[0, 0, 45 * sgn])
        c.key(0.3, 'front%sKnee' % side, rot=[0, 0, 20 * sgn])
        c.key(0.42, 'front%sThigh' % side, rot=[0, 0, -12 * sgn])
        c.key(0.42, 'front%sKnee' % side, rot=[0, 0, -8 * sgn])
        c.key(0.7, 'front%sThigh' % side, rot=[0, 0, 0])
    c.key(0.3, 'body', pos=[0, 6, 4])
    c.key(0.42, 'body', pos=[0, -5, -2])
    c.key(0.7, 'body', pos=[0, 0, 0])
    A['stomp'] = c.build()

    # haul: from the ceiling, both raptorial arms reach down (0.25 s), shut on what is below (0.35 s) and pull it up against the body (0.9 s);
    # held so (the drop comes from the entity)
    c = Clip(idle, 1.0)
    for side, sgn in SIDES:
        arm, elbow, claw = side.lower() + 'Arm', side.lower() + 'Elbow', side.lower() + 'Claw'
        c.key(0.25, arm, rot=[70, 0, 0])
        c.key(0.25, elbow, rot=[50, 0, 0])
        c.key(0.25, claw, rot=[-30, 0, 0])
        c.key(0.35, claw, rot=[25, 0, 0])
        c.key(0.9, arm, rot=[-15, 0, 0])
        c.key(0.9, elbow, rot=[-10, 0, 0])
        c.key(0.9, claw, rot=[25, 0, 0])
    a = c.build()
    a['loop'] = 'hold_on_last_frame'
    for b in a['bones'].values():
        for ch in b.values():
            ks = sorted(ch, key=float)
            ch[ks[-1]] = ch[ks[-2]]           # held at the pulled-in pose, not the rest
    A['haul'] = a
    save('springbug', d)


if __name__ == '__main__':
    which = sys.argv[1] if len(sys.argv) > 1 else 'all'
    if which in ('all', 'kraken'):
        kraken()
        print('kraken')
    if which in ('all', 'queen'):
        queen()
        print('queen')
    if which in ('all', 'king'):
        king()
        print('king')
    if which in ('all', 'springbug'):
        springbug()
        print('springbug')
    if which in ('all', 'manticore'):
        manticore()
        print('manticore')
    if which in ('all', 'mantis'):
        mantis()
        print('mantis')
    if which in ('all', 'stratoshark'):
        stratoshark()
        print('stratoshark')
    if which in ('all', 'hercules_beetle'):
        hercules_beetle()
        print('hercules_beetle')
    if which in ('all', 'emperor_scorpion'):
        emperor_scorpion()
        print('emperor_scorpion')
    if which in ('all', 'basilisk'):
        basilisk()
        print('basilisk')
    if which in ('all', 'nightmare'):
        nightmare()
        print('nightmare')
