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


GRAB_TILT, GRAB_PHI, GRAB_CURL = float(os.environ.get('GT', 40)), float(os.environ.get('GP', 15)), float(os.environ.get('GC', -3))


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

    # The arm moves, re-made to strike where the target stands. Antarchy's swings, slam and grab waved the arms 10 to 30 blocks over the ground
    # (the hits were discs round the body, so nobody saw); with the hits on the limb itself they must come down. The shoulder hangs 26 blocks up
    # and the arm is 30 long: tilted `theta` from straight down toward the bearing `phi` (0 the front, 90 its own side, negative across the body)
    # the hand rakes the ground about 15 blocks out.
    def tilt(side, theta, phi):
        return [-theta * math.cos(math.radians(phi)), 0, -side * theta * math.sin(math.radians(phi)) + side * 17.5]

    # swing: the arm hauls up and back (the tell, 0.4 s), drops, and scythes low from its own side right across the front (contact 0.5-0.85 s),
    # the segments trailing then whipping through; the body leans into it and follows the arm round; a long heavy recovery.
    for name, side, L in (('swing_left', 1, 'l'), ('swing_right', -1, 'r')):
        c = Clip(idle, 2.0)
        sh = L + '_shoulder'
        for t, th, ph in ((0.2, 52, 125), (0.4, 78, 140), (0.5, 42, 112), (0.62, 44, 60), (0.74, 44, 5), (0.85, 45, -42), (1.0, 64, -62), (1.35, 30, -10), (1.7, 8, 40)):
            c.key(t, sh, rot=tilt(side, th, ph))
        segs = [L + '_arm', L + '_arm2', L + '_arm3', L + '_arm4', L + '_hand']
        for i, b in enumerate(segs):
            c.key(0.4, b, rot=[10 + 3 * i, 0, -side * (6 + 2 * i)])               # cocked, curled back
            c.key(0.55 + 0.02 * i, b, rot=[4, 0, side * (5 + 2 * i)])              # trailing the shoulder
            c.key(0.8 + 0.03 * i, b, rot=[-3 - 2 * i, 0, -side * (4 + 3 * i)])     # whipping through
            c.key(1.1 + 0.04 * i, b, rot=[-6 - 3 * i, 0, -side * (8 + 2 * i)])     # carried on past
            c.key(1.6, b, rot=[0, 0, 0])
        c.key(0.4, 'body', rot=[-5, 14 * side, -4 * side], pos=[0, 14, 6])
        c.key(0.62, 'body', rot=[7, -4 * side, 3 * side], pos=[0, -30, -8])
        c.key(0.85, 'body', rot=[8, -20 * side, 5 * side], pos=[0, -34, -10])
        c.key(1.3, 'body', rot=[3, -10 * side, 2 * side], pos=[0, -10, -3])
        c.key(0.4, 'jaw', rot=[-18, 0, 0])
        c.key(0.9, 'jaw', rot=[2, 0, 0])
        A[name] = c.build()

    # slam: it rears, both arms thrown up and back over its head (0.75 s: a long tell), then the whole body drops and the arms come down together
    # on the ground in front (contact 0.95-1.15 s); they lie there a moment before it drags them back.
    c = Clip(idle, 2.0)
    for side, L in ((1, 'l'), (-1, 'r')):
        sh = L + '_shoulder'
        for t, th, ph in ((0.3, 60, 150), (0.75, 150, 172), (0.95, 60, 14), (1.02, 41, 10), (1.3, 40, 10), (1.6, 22, 30)):
            c.key(t, sh, rot=tilt(side, th, ph))
        for i, b in enumerate([L + '_arm', L + '_arm2', L + '_arm3', L + '_arm4', L + '_hand']):
            c.key(0.75, b, rot=[14 + 3 * i, 0, 0])
            c.key(0.93 + 0.015 * i, b, rot=[8 + 2 * i, 0, 0])
            c.key(1.04 + 0.015 * i, b, rot=[-4 - i, 0, 0], scale=[1, 1.06, 1])
            c.key(1.3, b, rot=[-2, 0, 0], scale=[1, 1, 1])
    c.key(0.3, 'body', rot=[-8, 0, 0], pos=[0, 12, 8])
    c.key(0.75, 'body', rot=[-20, 0, 0], pos=[0, 40, 22], scale=[0.96, 1.1, 0.96])
    c.key(1.02, 'body', rot=[16, 0, 0], pos=[0, -60, -16], scale=[1.1, 0.86, 1.1])
    c.key(1.3, 'body', rot=[10, 0, 0], pos=[0, -44, -10], scale=[1, 1, 1])
    c.key(1.7, 'body', rot=[2, 0, 0], pos=[0, -8, 0])
    c.key(0.7, 'jaw', rot=[-34, 0, 0])
    c.key(1.05, 'jaw', rot=[4, 0, 0])
    A['slam'] = c.build()

    # grab: Antarchy's reach passed 15 to 24 blocks up. The reach (0.5-0.875 s) now goes out low in front, the hooked hand at the target's height;
    # the lift, the hold overhead and the throw are theirs.
    g = A['grab']['bones']['l_shoulder']['rotation']
    for k in list(g):
        if 0.45 <= float(k) <= 0.9:
            g[k] = {'vector': [-GRAB_TILT * math.cos(math.radians(GRAB_PHI)), 0, -GRAB_TILT * math.sin(math.radians(GRAB_PHI))]}
    for b in ('l_arm', 'l_arm2', 'l_arm3'):
        g = A['grab']['bones'][b]['rotation']
        for k in list(g):
            if 0.35 <= float(k) <= 0.9:
                v = first({k: g[k]})
                g[k] = {'vector': [GRAB_CURL, v[1], v[2]]}
    kf = lambda keys: {('%g' % t): {'post': {'vector': v}, 'lerp_mode': 'catmullrom'} for t, v in keys}
    A['grab']['bones']['body'] = {       # it had none: the whole body now stoops on the reach, seven blocks, and heaves back up with its catch
        'position': kf([(0, [0, 218.48, 0]), (0.3, [0, 236, 8]), (0.55, [0, 140, -16]), (0.875, [0, 144, -14]), (1.35, [0, 232, 4]), (3.0, [0, 218.48, 0])]),
        'rotation': kf([(0, [1.3, 0, 0]), (0.3, [-7, 0, 0]), (0.55, [13, 0, 0]), (0.875, [12, 0, 0]), (1.35, [-4, 0, 0]), (3.0, [1.3, 0, 0])])}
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
