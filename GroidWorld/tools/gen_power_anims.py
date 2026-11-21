#!/usr/bin/env python3
"""The armor powers' player animations, for Player Animator (armor/power/client/PowerAnims):
writes GroidWorld/src/main/resources/assets/groidcinematics/player_animation/powers.json.

  python tools/gen_power_anims.py

GeckoLib (bedrock 1.8) format, as Player Animator reads it (core/data/gson/GeckoLibSerializer):
  * bones: body (the whole player: x/y rotation and x position mirrored, position in pixels), torso, head, right_arm,
    left_arm, right_leg, left_leg; degrees; arm x -90 points the arm ahead, right arm +z (left arm -z) lifts it out sideways;
    body/torso x + leans forward; leg x - swings the leg ahead.
  * every keyframe carries its own easing, which is how it moves on to the NEXT key ("step" would hold, as bare arrays do);
  * times are snapped to ticks (0.05 s).
Each animation's beats match the server's timing for its move (the comments give the tick each beat lands on).
"""
import json
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'src/main/resources/assets/groidcinematics/player_animation/powers.json')

BONES = ['body', 'torso', 'head', 'right_arm', 'left_arm', 'right_leg', 'left_leg']
EASE = 'easeInOutSine'


def snap(t):
    return round(round(t * 20) / 20, 2)


class Anim:
    def __init__(self, length, loop=False):
        self.length = length
        self.loop = loop
        self.rot = {b: {} for b in BONES}
        self.pos = {b: {} for b in BONES}

    def r(self, bone, t, x=0, y=0, z=0, ease=EASE):
        self.rot[bone][snap(t)] = ([x, y, z], ease)
        return self

    def p(self, bone, t, x=0, y=0, z=0, ease=EASE):
        self.pos[bone][snap(t)] = ([x, y, z], ease)
        return self

    def pose(self, t, ease=EASE, **bones):
        """Several bones at once: pose(t, right_arm=(x, y, z), body_pos=(x, y, z), ...)."""
        for k, v in bones.items():
            if k.endswith('_pos'):
                self.p(k[:-4], t, *v, ease=ease)
            else:
                self.r(k, t, *v, ease=ease)
        return self

    def rest(self, t, ease=EASE, bones=None):
        """Every bone that moved goes back to rest at t."""
        for b in bones or BONES:
            if self.rot[b]:
                self.r(b, t, ease=ease)
            if self.pos[b]:
                self.p(b, t, ease=ease)
        return self

    def json(self):
        bones = {}
        for b in BONES:
            node = {}
            for kind, keys in (('rotation', self.rot[b]), ('position', self.pos[b])):
                if not keys:
                    continue
                node[kind] = {('%.2f' % t).rstrip('0').rstrip('.') if t else '0.0': {'vector': v, 'easing': e} for t, (v, e) in sorted(keys.items())}
            if node:
                bones[b] = node
        out = {'animation_length': self.length, 'bones': bones}
        if self.loop:
            out['loop'] = True
        return out


A = {}

# ---------------------------------------------------------------- the Harbinger
# Wither Missiles: six missiles leave the arm launchers at ticks 6, 9 ... 21 (0.30 s, then every 0.15 s), right arm first.
a = Anim(1.5)
a.pose(0, torso=(0, 0, 0), right_arm=(0, 0, 0), left_arm=(0, 0, 0), head=(0, 0, 0), body=(0, 0, 0))
a.pose(0.25, ease='easeOutQuad', torso=(-6, 0, 0), right_arm=(-88, -8, 0), left_arm=(-88, 8, 0), head=(-4, 0, 0),
       right_leg=(-8, 0, 4), left_leg=(10, 0, -4))
for i in range(6):
    t = 0.30 + i * 0.15
    right = i % 2 == 0
    kick = dict(right_arm=(-70 if right else -90, -8, 6 if right else 0), left_arm=(-90 if right else -70, 8, 0 if right else -6),
                torso=(-9, 3 if right else -3, 0))
    a.pose(t, ease='easeOutQuad', **kick)
    a.pose(t + 0.08, right_arm=(-88, -8, 0), left_arm=(-88, 8, 0), torso=(-6, 0, 0))
a.rest(1.5)
A['harbinger_barrage'] = a

# Death Laser: braced, both launchers forward together, shaking with the beam (loops until the beam ends; the fade-in poses it).
a = Anim(0.6, loop=True)
for t, j in ((0, 0), (0.15, 1), (0.3, -1), (0.45, 0.5), (0.6, 0)):
    a.pose(t, ease='linear', torso=(-12 + j, j, 0), head=(6, 0, 0), right_arm=(-84 + j * 2, -16, 0), left_arm=(-84 - j * 2, 16, 0),
           right_leg=(-14, 0, 6), left_leg=(16, 0, -6), body_pos=(0, -1 + j * 0.2, 0))
A['harbinger_laser'] = a

# Thrusters: hanging off the jets, legs trailing, arms out for balance, a slow bob (loops while they burn).
a = Anim(1.6, loop=True)
for t, s in ((0, 0), (0.8, 1), (1.6, 0)):
    a.pose(t, body=(8 + 2 * s, 0, 0), torso=(4, 0, 0), head=(-10, 0, 0), right_arm=(14 - 4 * s, 0, 22 + 4 * s), left_arm=(14 - 4 * s, 0, -22 - 4 * s),
           right_leg=(12 + 6 * s, 0, 6), left_leg=(22 - 6 * s, 0, -6), body_pos=(0, 1.5 * s, 0))
A['harbinger_hover'] = a

# ---------------------------------------------------------------- the Roaring Knight
# Dark Step: an instant through the dark (tick 0), the draw already done; the cut lands at tick 7 (0.35 s).
a = Anim(1.0)
a.pose(0, ease='easeOutExpo', body=(28, 0, 0), body_pos=(0, -3, 0), torso=(10, -30, 0), head=(-20, 25, 0),
       right_arm=(-30, -40, 95), left_arm=(-20, 0, -30), right_leg=(-40, 0, 5), left_leg=(45, 0, -5))
a.pose(0.3, body=(24, 0, 0), body_pos=(0, -2.5, 0), torso=(12, -36, 0), right_arm=(-26, -45, 100))
a.pose(0.35, ease='easeOutQuad', torso=(8, 18, 0), right_arm=(-95, 30, 40), left_arm=(-10, 0, -40), head=(-18, -10, 0))
a.pose(0.6, torso=(6, 20, 0), right_arm=(-90, 35, 50))
a.rest(1.0)
A['roaring_step'] = a

# Roaring: drawing the dark in (0..26 ticks), the roar at 1.30 s, six rounds of cuts to 2.5 s, the last cut at 2.80 s.
a = Anim(3.3)
a.pose(0, torso=(0, 0, 0), right_arm=(0, 0, 0), left_arm=(0, 0, 0), head=(0, 0, 0), body=(0, 0, 0))
a.pose(0.4, torso=(22, 0, 0), head=(25, 0, 0), right_arm=(-70, 40, -10), left_arm=(-70, -40, 10), body=(10, 0, 0),
       body_pos=(0, -2, 0), right_leg=(-20, 0, 8), left_leg=(20, 0, -8))
a.pose(1.2, ease='easeInQuad', torso=(30, 0, 0), head=(30, 0, 0), right_arm=(-60, 55, -15), left_arm=(-60, -55, 15), body=(14, 0, 0),
       body_pos=(0, -3, 0))
a.pose(1.35, ease='easeOutBack', torso=(-22, 0, 0), head=(-45, 0, 0), right_arm=(-150, 0, 70), left_arm=(-150, 0, -70), body=(-6, 0, 0),
       body_pos=(0, 0, 0), right_leg=(-12, 0, 14), left_leg=(12, 0, -14))
for i in range(6):
    t = 1.55 + i * 0.2
    s = 1 if i % 2 == 0 else -1
    a.pose(t, ease='easeOutQuad', torso=(-14, 8 * s, 0), head=(-30, 0, 0), right_arm=(-140 + 6 * s, 0, 75), left_arm=(-140 - 6 * s, 0, -75))
a.pose(2.6, torso=(-10, -30, 0), right_arm=(-160, -20, 30), left_arm=(-30, 0, -40), head=(-15, -20, 0))
a.pose(2.8, ease='easeOutQuad', torso=(24, 30, 0), right_arm=(-40, 50, -20), left_arm=(-10, 0, -50), head=(10, 20, 0), body_pos=(0, -1.5, 0))
a.pose(3.0, torso=(22, 32, 0), right_arm=(-38, 52, -18))
a.rest(3.3)
A['roaring_roar'] = a

# ---------------------------------------------------------------- the Possessed Paladin
# Soul Rend: the sword up and driven into the floor at tick 9 (0.45 s).
a = Anim(1.1)
a.pose(0, right_arm=(0, 0, 0), left_arm=(0, 0, 0), torso=(0, 0, 0), head=(0, 0, 0), body=(0, 0, 0))
a.pose(0.3, ease='easeInQuad', right_arm=(-170, 10, -8), left_arm=(-165, -10, 8), torso=(-16, 0, 0), head=(-14, 0, 0),
       right_leg=(-10, 0, 0), left_leg=(8, 0, 0))
a.pose(0.45, ease='easeOutQuad', right_arm=(-50, 10, -6), left_arm=(-48, -10, 6), torso=(30, 0, 0), head=(16, 0, 0), body=(10, 0, 0),
       body_pos=(0, -3, 0), right_leg=(-40, 0, 4), left_leg=(30, 0, -4))
a.pose(0.8, right_arm=(-52, 10, -6), left_arm=(-50, -10, 6), torso=(28, 0, 0), body_pos=(0, -2.8, 0))
a.rest(1.1)
A['paladin_rend'] = a

# Fractured Omen: a backflip (thrown back and up at tick 0), landing at tick 16 (0.80 s) with the arms flung out as the blades burst.
a = Anim(1.3)
a.pose(0, body=(0, 0, 0), body_pos=(0, 0, 0), right_arm=(0, 0, 0), left_arm=(0, 0, 0), right_leg=(0, 0, 0), left_leg=(0, 0, 0), head=(0, 0, 0))
a.pose(0.1, ease='easeInOutQuad', body=(14, 0, 0), body_pos=(0, -2, 0), right_arm=(30, 0, 20), left_arm=(30, 0, -20), right_leg=(-20, 0, 0),
       left_leg=(-20, 0, 0))
a.pose(0.2, ease='linear', body=(-60, 0, 0), body_pos=(0, 6, 0), right_arm=(-160, 0, 20), left_arm=(-160, 0, -20), right_leg=(-70, 0, 0),
       left_leg=(-70, 0, 0), head=(-30, 0, 0))
a.pose(0.4, ease='linear', body=(-180, 0, 0), body_pos=(0, 12, 0), right_arm=(-60, 0, -20), left_arm=(-60, 0, 20), right_leg=(-110, 0, 0),
       left_leg=(-110, 0, 0), head=(20, 0, 0))
a.pose(0.6, ease='easeOutQuad', body=(-300, 0, 0), body_pos=(0, 6, 0), right_arm=(-30, 0, 30), left_arm=(-30, 0, -30), right_leg=(-60, 0, 0),
       left_leg=(-60, 0, 0), head=(0, 0, 0))
a.pose(0.75, body=(-350, 0, 0), body_pos=(0, -2, 0), right_leg=(-30, 0, 6), left_leg=(-10, 0, -6))
a.pose(0.82, ease='easeOutQuad', body=(-345, 0, 0), body_pos=(0, -4, 0), right_arm=(-20, 0, 85), left_arm=(-20, 0, -85), right_leg=(-60, 0, 10),
       left_leg=(30, 0, -10), head=(-10, 0, 0), torso=(14, 0, 0))
a.pose(1.05, body=(-350, 0, 0), body_pos=(0, -3.5, 0), right_arm=(-25, 0, 80), left_arm=(-25, 0, -80))
a.pose(1.3, body=(-360, 0, 0), body_pos=(0, 0, 0), right_arm=(0, 0, 0), left_arm=(0, 0, 0), right_leg=(0, 0, 0), left_leg=(0, 0, 0), head=(0, 0, 0),
       torso=(0, 0, 0))
A['paladin_backflip'] = a

# ---------------------------------------------------------------- Helvar
# Grasp of the Kept: the hand out at what is to be taken; the tentacle grips at about 2.2 s and the hand closes and drags it in.
a = Anim(3.0)
a.pose(0, right_arm=(0, 0, 0), left_arm=(0, 0, 0), torso=(0, 0, 0), head=(0, 0, 0))
a.pose(0.35, ease='easeOutQuad', right_arm=(-92, -6, 6), left_arm=(10, 0, -12), torso=(10, -14, 0), head=(4, -6, 0), right_leg=(-14, 0, 2),
       left_leg=(14, 0, -2))
for i in range(6):
    t = 0.6 + i * 0.25
    j = 1 if i % 2 == 0 else -1
    a.pose(t, ease='linear', right_arm=(-94 + j * 1.5, -6 + j, 6), torso=(12, -15, 0))
a.pose(2.1, ease='easeInQuad', right_arm=(-100, -10, 8), torso=(14, -16, 0))
a.pose(2.3, ease='easeOutBack', right_arm=(-55, 10, -10), torso=(-8, 12, 0), head=(-4, 8, 0), left_arm=(14, 0, -20))
a.pose(2.6, right_arm=(-58, 10, -8), torso=(-6, 10, 0))
a.rest(3.0)
A['helvar_grasp'] = a

# Soul Nova: arms raised slowly through the wind (36 ticks, 1.8 s) as the souls pour round; at 1.8 s they are flung down and it bursts.
a = Anim(2.5)
a.pose(0, right_arm=(0, 0, 0), left_arm=(0, 0, 0), head=(0, 0, 0), torso=(0, 0, 0), body=(0, 0, 0))
a.pose(0.3, right_arm=(-10, 0, 40), left_arm=(-10, 0, -40), head=(10, 0, 0), right_leg=(0, 0, 6), left_leg=(0, 0, -6))
a.pose(1.7, ease='easeInQuad', right_arm=(-20, 0, 155), left_arm=(-20, 0, -155), head=(-40, 0, 0), torso=(-14, 0, 0), right_leg=(10, 0, 8),
       left_leg=(10, 0, -8))
a.pose(1.85, ease='easeOutQuad', right_arm=(-30, 0, 65), left_arm=(-30, 0, -65), head=(14, 0, 0), torso=(22, 0, 0), body_pos=(0, -2, 0),
       right_leg=(-30, 0, 10), left_leg=(20, 0, -10))
a.pose(2.2, right_arm=(-28, 0, 62), left_arm=(-28, 0, -62), torso=(20, 0, 0), body_pos=(0, -1.8, 0))
a.rest(2.5)
A['helvar_nova'] = a

# The ledger read aloud: the book held open, the other hand raised over the ground; the kept rise from 0.7 s.
a = Anim(2.2)
a.pose(0, left_arm=(0, 0, 0), right_arm=(0, 0, 0), head=(0, 0, 0), torso=(0, 0, 0))
a.pose(0.3, left_arm=(-62, 26, 0), head=(26, 10, 0), right_arm=(-10, 0, 10))
a.pose(0.7, ease='easeOutQuad', left_arm=(-64, 28, 0), head=(-6, -10, 0), right_arm=(-110, -20, 20), torso=(-6, -8, 0))
a.pose(1.6, left_arm=(-62, 26, 0), right_arm=(-118, -24, 24), torso=(-8, -10, 0), head=(-8, -12, 0))
a.rest(2.2)
A['helvar_ledger'] = a

# ---------------------------------------------------------------- the Fairkeepers
# Ouros, Vertex Orbs: two fingers to the temple, then the orbs at ticks 7, 11, 15 (0.35, 0.55, 0.75 s), one hand and then the other.
a = Anim(1.2)
a.pose(0, right_arm=(0, 0, 0), left_arm=(0, 0, 0), head=(0, 0, 0), torso=(0, 0, 0))
a.pose(0.2, right_arm=(-135, -40, 0), head=(-8, 0, 0), torso=(-4, 10, 0))
for i, t in enumerate((0.35, 0.55, 0.75)):
    r = i % 2 == 0
    a.pose(t, ease='easeOutQuad', right_arm=(-92, 0, 0) if r else (-50, 0, 10), left_arm=(-50, 0, -10) if r else (-92, 0, 0),
           torso=(6, -12 if r else 12, 0), head=(6, 0, 0))
    a.pose(t + 0.1, head=(0, 0, 0))
a.rest(1.2)
A['ouros_cast'] = a

# Ouros, Vertex Storm: arms flung wide and a slow turn as the orbs pour out in a spiral (ticks 8..47, 0.4..2.35 s).
a = Anim(2.7)
a.pose(0, body=(0, 0, 0), right_arm=(0, 0, 0), left_arm=(0, 0, 0), head=(0, 0, 0))
a.pose(0.4, ease='linear', body=(0, 0, 0), right_arm=(-100, 0, 80), left_arm=(-100, 0, -80), head=(-20, 0, 0), body_pos=(0, 1, 0))
a.pose(1.4, ease='linear', body=(0, -180, 0), body_pos=(0, 2, 0), right_arm=(-110, 0, 85), left_arm=(-110, 0, -85))
a.pose(2.35, ease='easeOutQuad', body=(0, -360, 0), body_pos=(0, 1, 0), right_arm=(-100, 0, 80), left_arm=(-100, 0, -80))
a.pose(2.7, body=(0, -360, 0), body_pos=(0, 0, 0), right_arm=(0, 0, 0), left_arm=(0, 0, 0), head=(0, 0, 0))
A['ouros_storm'] = a

# Boros, Serpent's Breath: thrown forward into the fire, arms back, shaking with it (loops for the 2 s of the breath).
a = Anim(0.4, loop=True)
for t, j in ((0, 0), (0.1, 1), (0.2, -1), (0.3, 0.5), (0.4, 0)):
    a.pose(t, ease='linear', torso=(22 + j, 0, 0), head=(-14 + j, 0, 0), right_arm=(28, 0, 22), left_arm=(28, 0, -22),
           right_leg=(-18, 0, 4), left_leg=(18, 0, -4), body_pos=(0, -1, 0))
A['boros_breath'] = a

# Boros, Arrow Hail: the arm thrown up as the volley goes into the sky, then brought down on the marks (they land from 0.7 s).
a = Anim(1.4)
a.pose(0, right_arm=(0, 0, 0), left_arm=(0, 0, 0), torso=(0, 0, 0), head=(0, 0, 0))
a.pose(0.25, ease='easeOutQuad', right_arm=(-178, 0, -6), left_arm=(-20, 0, -20), torso=(-14, 0, 0), head=(-40, 0, 0))
a.pose(0.55, right_arm=(-175, 0, -5), head=(-36, 0, 0))
a.pose(0.75, ease='easeOutQuad', right_arm=(-70, 0, 0), torso=(10, 0, 0), head=(8, 0, 0))
a.pose(1.0, right_arm=(-72, 0, 0), torso=(8, 0, 0))
a.rest(1.4)
A['boros_volley'] = a

# ---------------------------------------------------------------- the Nameless Guardian
# Guardian Blades: both fists down at tick 8 (0.40 s), then the right fist swept across at tick 17 (0.85 s).
a = Anim(1.4)
a.pose(0, right_arm=(0, 0, 0), left_arm=(0, 0, 0), torso=(0, 0, 0), head=(0, 0, 0), body=(0, 0, 0))
a.pose(0.3, ease='easeInQuad', right_arm=(-165, 0, -10), left_arm=(-165, 0, 10), torso=(-12, 0, 0))
a.pose(0.4, ease='easeOutQuad', right_arm=(-30, 0, -6), left_arm=(-30, 0, 6), torso=(28, 0, 0), body_pos=(0, -3, 0), right_leg=(-30, 0, 6),
       left_leg=(26, 0, -6))
a.pose(0.65, ease='easeInQuad', right_arm=(-140, -30, 40), left_arm=(-20, 0, -20), torso=(4, -30, 0), body_pos=(0, -1, 0))
a.pose(0.85, ease='easeOutQuad', right_arm=(-50, 40, -30), torso=(16, 30, 0), body_pos=(0, -2, 0))
a.pose(1.1, right_arm=(-48, 42, -28), torso=(14, 28, 0))
a.rest(1.4)
A['nameless_cleave'] = a

# Guardian Laser: chest thrown out to the beam out of the eyes, arms down and back, braced (loops while it burns).
a = Anim(0.5, loop=True)
for t, j in ((0, 0), (0.15, 1), (0.3, -1), (0.5, 0)):
    a.pose(t, ease='linear', torso=(-16 + j, 0, 0), head=(-2 + j * 0.5, 0, 0), right_arm=(24, 0, 28 + j), left_arm=(24, 0, -28 - j),
           right_leg=(-14, 0, 8), left_leg=(14, 0, -8), body_pos=(0, -1, 0))
A['nameless_laser'] = a

# ---------------------------------------------------------------- the Realm Warden
# Booster Charge: shoulder down and into it for the nine ticks of the charge.
a = Anim(0.9)
a.pose(0, ease='easeOutQuad', torso=(30, -24, 0), head=(-20, 18, 0), right_arm=(-40, 0, 10), left_arm=(36, 0, -16), body=(18, 0, 0),
       right_leg=(-40, 0, 0), left_leg=(36, 0, 0), body_pos=(0, -1.5, 0))
a.pose(0.25, ease='linear', right_leg=(36, 0, 0), left_leg=(-40, 0, 0))
a.pose(0.45, ease='linear', right_leg=(-40, 0, 0), left_leg=(36, 0, 0), torso=(32, -26, 0))
a.rest(0.9)
A['realm_charge'] = a

# Realm Breaker: a crouch, the booster throws them at tick 6 (0.30 s), both fists high through the air; held until the landing
# (realm_slam plays then).
a = Anim(0.8)
a.loop = 'hold'
a.pose(0, right_arm=(0, 0, 0), left_arm=(0, 0, 0), torso=(0, 0, 0), body=(0, 0, 0), right_leg=(0, 0, 0), left_leg=(0, 0, 0))
a.pose(0.25, ease='easeOutQuad', right_arm=(40, 0, 20), left_arm=(40, 0, -20), torso=(26, 0, 0), body_pos=(0, -4, 0), right_leg=(-40, 0, 8),
       left_leg=(-40, 0, -8))
a.pose(0.35, ease='easeOutQuad', right_arm=(-175, 0, 12), left_arm=(-175, 0, -12), torso=(-10, 0, 0), body_pos=(0, 0, 0), right_leg=(10, 0, 4),
       left_leg=(14, 0, -4))
a.pose(0.8, right_arm=(-170, 0, -8), left_arm=(-170, 0, 8), torso=(-6, 0, 0), right_leg=(-30, 0, 4), left_leg=(-20, 0, -4))
A['realm_smash'] = a

a = Anim(0.9)
a.pose(0, right_arm=(-170, 0, -8), left_arm=(-170, 0, 8), torso=(-6, 0, 0), right_leg=(-30, 0, 4), left_leg=(-20, 0, -4))
a.pose(0.1, ease='easeOutQuad', right_arm=(-20, 0, -4), left_arm=(-20, 0, 4), torso=(34, 0, 0), body_pos=(0, -4, 0), right_leg=(-50, 0, 10),
       left_leg=(30, 0, -10), head=(16, 0, 0))
a.pose(0.5, right_arm=(-22, 0, -4), left_arm=(-22, 0, 4), torso=(32, 0, 0), body_pos=(0, -3.6, 0))
a.rest(0.9)
A['realm_slam'] = a


# ---------------------------------------------------------------- third moves
# Roaring Knight, Knives of the Dark World: the blades called up (they hang from 0.8 s), the arm swept out to send them (they fall from
# 0.8 s, one every 0.15 s), the star shards after them from 1.5 s.
a = Anim(2.6)
a.pose(0, right_arm=(0, 0, 0), left_arm=(0, 0, 0), torso=(0, 0, 0), head=(0, 0, 0))
a.pose(0.5, ease='easeOutQuad', right_arm=(-170, 0, 20), left_arm=(-170, 0, -20), torso=(-12, 0, 0), head=(-30, 0, 0))
a.pose(0.8, right_arm=(-165, 0, 25), left_arm=(-165, 0, -25), torso=(-14, 0, 0))
a.pose(1.0, ease='easeOutQuad', right_arm=(-90, -30, 0), left_arm=(-20, 0, -30), torso=(10, -20, 0), head=(4, -10, 0))
a.pose(1.5, ease='easeOutQuad', right_arm=(-95, 30, 10), left_arm=(-90, 0, -10), torso=(8, 15, 0))
a.pose(2.2, right_arm=(-92, 28, 10), left_arm=(-88, 0, -10), torso=(8, 12, 0))
a.rest(2.6)
A['roaring_swarm'] = a

# Possessed Paladin, Soul Bulwark: the shield arm thrown up and across, then both brought down as the shields rise at tick 8 (0.40 s).
a = Anim(1.3)
a.pose(0, right_arm=(0, 0, 0), left_arm=(0, 0, 0), torso=(0, 0, 0), body=(0, 0, 0))
a.pose(0.25, ease='easeInQuad', left_arm=(-120, 40, 0), right_arm=(-140, -20, 0), torso=(-10, 0, 0))
a.pose(0.4, ease='easeOutQuad', left_arm=(-20, 0, -60), right_arm=(-20, 0, 60), torso=(20, 0, 0), body_pos=(0, -2.5, 0), right_leg=(-30, 0, 10),
       left_leg=(20, 0, -10))
a.pose(0.9, left_arm=(-22, 0, -58), right_arm=(-22, 0, 58), torso=(18, 0, 0), body_pos=(0, -2.2, 0))
a.rest(1.3)
A['paladin_shield'] = a

# Realm Warden, EMP Overload: fists brought together and shaking with the charge, the discharge at tick 20 (1.0 s), arms flung out.
a = Anim(1.6)
a.pose(0, right_arm=(0, 0, 0), left_arm=(0, 0, 0), torso=(0, 0, 0), body=(0, 0, 0))
a.pose(0.3, right_arm=(-70, 40, 0), left_arm=(-70, -40, 0), torso=(14, 0, 0), body_pos=(0, -1.5, 0), right_leg=(-10, 0, 8), left_leg=(10, 0, -8))
for i in range(6):
    t = 0.4 + i * 0.1
    j = 1 if i % 2 == 0 else -1
    a.pose(t, ease='linear', right_arm=(-72 + j * 2, 42, j), left_arm=(-72 - j * 2, -42, -j), torso=(16, j, 0))
a.pose(1.0, ease='easeOutBack', right_arm=(-30, 0, 110), left_arm=(-30, 0, -110), torso=(-16, 0, 0), head=(-20, 0, 0), body_pos=(0, 0, 0))
a.pose(1.3, right_arm=(-32, 0, 105), left_arm=(-32, 0, -105), torso=(-14, 0, 0))
a.rest(1.6)
A['realm_emp'] = a

# Enforcer, Flamesoul Skulls: three volleys at ticks 8, 12, 16, thrown from the chest with both hands.
a = Anim(1.2)
a.pose(0, right_arm=(0, 0, 0), left_arm=(0, 0, 0), torso=(0, 0, 0))
a.pose(0.3, right_arm=(-40, 30, 0), left_arm=(-40, -30, 0), torso=(-10, 0, 0))
for i, t in enumerate((0.4, 0.6, 0.8)):
    a.pose(t, ease='easeOutQuad', right_arm=(-95, -10, 0), left_arm=(-95, 10, 0), torso=(10, 0, 0))
    a.pose(t + 0.1, right_arm=(-60, 20, 0), left_arm=(-60, -20, 0), torso=(0, 0, 0))
a.rest(1.2)
A['enforcer_skulls'] = a

# Enforcer, Flame Tornado: arms out like the arms of a top, the whole body turning (loops while the spin lasts).
a = Anim(0.5, loop=True)
a.pose(0, ease='linear', body=(0, 0, 0), right_arm=(-90, 0, 85), left_arm=(-90, 0, -85), torso=(6, 0, 0), right_leg=(0, 0, 8), left_leg=(0, 0, -8))
a.pose(0.25, ease='linear', body=(0, -180, 0))
a.pose(0.5, ease='linear', body=(0, -360, 0))
A['enforcer_spin'] = a

# Enforcer, Hellfire Uppercut: the fist up from the hip as they are thrown up; held through the air until the landing (enforcer_slam).
a = Anim(0.7)
a.loop = 'hold'
a.pose(0, right_arm=(0, 0, 0), left_arm=(0, 0, 0), torso=(0, 0, 0), body=(0, 0, 0))
a.pose(0.1, ease='easeInQuad', right_arm=(30, 0, 20), torso=(20, 20, 0), body_pos=(0, -3, 0), right_leg=(-30, 0, 4), left_leg=(-20, 0, -4))
a.pose(0.25, ease='easeOutQuad', right_arm=(-175, 0, -10), left_arm=(20, 0, -20), torso=(-14, -20, 0), body_pos=(0, 0, 0), right_leg=(10, 0, 4),
       left_leg=(30, 0, -4), head=(-20, 0, 0))
a.pose(0.7, right_arm=(-160, 0, -10), left_arm=(-150, 0, 10), torso=(-4, 0, 0), right_leg=(-40, 0, 4), left_leg=(-30, 0, -4), head=(10, 0, 0))
A['enforcer_uppercut'] = a

a = Anim(0.8)
a.pose(0, right_arm=(-160, 0, -10), left_arm=(-150, 0, 10), torso=(-4, 0, 0), right_leg=(-40, 0, 4), left_leg=(-30, 0, -4))
a.pose(0.1, ease='easeOutQuad', right_arm=(-15, 0, -6), left_arm=(-15, 0, 6), torso=(36, 0, 0), body_pos=(0, -4, 0), right_leg=(-60, 0, 10),
       left_leg=(30, 0, -10), head=(14, 0, 0))
a.pose(0.45, right_arm=(-18, 0, -6), left_arm=(-18, 0, 6), torso=(34, 0, 0), body_pos=(0, -3.6, 0))
a.rest(0.8)
A['enforcer_slam'] = a

# ================================================================ the boss weapons (weapon/Weapons): held in the right hand
# ---------------------------------------------------------------- Helvar's sword
# Rending Fissure: raised in both hands, driven into the floor at tick 10 (0.5 s), held there while the floor splits.
a = Anim(1.4)
a.pose(0, right_arm=(0, 0, 0), left_arm=(0, 0, 0), torso=(0, 0, 0), body=(0, 0, 0), head=(0, 0, 0))
a.pose(0.35, ease='easeOutQuad', right_arm=(-175, 0, -8), left_arm=(-165, 25, 0), torso=(-14, 0, 0), head=(-12, 0, 0),
       right_leg=(-6, 0, 4), left_leg=(8, 0, -4))
a.pose(0.5, ease='easeInQuad', right_arm=(-38, 0, 0), left_arm=(-40, 28, 0), torso=(34, 0, 0), head=(12, 0, 0), body_pos=(0, -3.5, 0),
       right_leg=(-34, 0, 5), left_leg=(28, 0, -5))
a.pose(0.95, right_arm=(-40, 0, 0), left_arm=(-42, 28, 0), torso=(32, 0, 0), body_pos=(0, -3, 0))
a.rest(1.4)
A['helvar_sword_rend'] = a

# Leaping Ruin: a crouch, thrown up at tick 4, the sword up over the head through the air (held until helvar_sword_land).
a = Anim(0.6)
a.loop = 'hold'
a.pose(0, right_arm=(0, 0, 0), left_arm=(0, 0, 0), torso=(0, 0, 0), body=(0, 0, 0))
a.pose(0.15, ease='easeInQuad', right_arm=(-40, 0, 10), left_arm=(-30, 0, -10), torso=(24, 0, 0), body_pos=(0, -3, 0),
       right_leg=(-40, 0, 4), left_leg=(-30, 0, -4))
a.pose(0.35, ease='easeOutQuad', right_arm=(-170, 0, -6), left_arm=(-160, 20, 0), torso=(-16, 0, 0), body_pos=(0, 0, 0),
       right_leg=(20, 0, 4), left_leg=(-30, 0, -4), head=(-20, 0, 0))
a.pose(0.6, right_arm=(-175, 0, -4), left_arm=(-165, 22, 0), torso=(-10, 0, 0), right_leg=(-30, 0, 4), left_leg=(-20, 0, -4), head=(-6, 0, 0))
A['helvar_sword_leap'] = a

# ... and down, sword first into the floor.
a = Anim(0.9)
a.pose(0, right_arm=(-175, 0, -4), left_arm=(-165, 22, 0), torso=(-10, 0, 0), right_leg=(-30, 0, 4), left_leg=(-20, 0, -4))
a.pose(0.08, ease='easeOutQuad', right_arm=(-30, 0, 0), left_arm=(-32, 28, 0), torso=(38, 0, 0), body_pos=(0, -4.5, 0), head=(16, 0, 0),
       right_leg=(-60, 0, 10), left_leg=(30, 0, -10))
a.pose(0.5, right_arm=(-32, 0, 0), left_arm=(-34, 28, 0), torso=(34, 0, 0), body_pos=(0, -4, 0))
a.rest(0.9)
A['helvar_sword_land'] = a

# Soul Blades: the sword raised to the sky as the blades rise over the head, then pointed at the marks as each is thrown (ticks 10, 13, 16).
a = Anim(1.3)
a.pose(0, right_arm=(0, 0, 0), left_arm=(0, 0, 0), torso=(0, 0, 0), head=(0, 0, 0))
a.pose(0.35, ease='easeOutQuad', right_arm=(-178, 0, -12), left_arm=(-20, 0, -25), torso=(-10, 0, 0), head=(-25, 0, 0))
for i, t in enumerate((0.5, 0.65, 0.8)):
    a.pose(t, ease='easeOutQuad', right_arm=(-95 - i * 4, 8 - i * 8, 0), torso=(6, -6 + i * 6, 0), head=(0, 0, 0))
a.pose(0.9, right_arm=(-92, -8, 0), torso=(5, 6, 0))
a.rest(1.3)
A['helvar_sword_blades'] = a

# Spectral Lance: drawn back, the thrust at tick 8 (0.4 s), held out while the lance strikes through (tick 12).
a = Anim(1.2)
a.pose(0, right_arm=(0, 0, 0), left_arm=(0, 0, 0), torso=(0, 0, 0), body=(0, 0, 0))
a.pose(0.3, ease='easeOutQuad', right_arm=(-70, 35, 0), left_arm=(-40, -20, 0), torso=(-4, -32, 0), head=(0, 28, 0),
       right_leg=(14, 0, 4), left_leg=(-18, 0, -4))
a.pose(0.4, ease='easeOutExpo', right_arm=(-92, -6, 0), left_arm=(-10, 0, -30), torso=(14, 26, 0), head=(-6, -22, 0), body_pos=(0, -1.5, 0),
       right_leg=(-36, 0, 6), left_leg=(30, 0, -6))
a.pose(0.8, right_arm=(-90, -4, 0), torso=(12, 24, 0), body_pos=(0, -1.2, 0))
a.rest(1.2)
A['helvar_sword_lance'] = a

# Turning the blade: held up before the face, a breath, lowered.
a = Anim(0.9)
a.pose(0, right_arm=(0, 0, 0), left_arm=(0, 0, 0), head=(0, 0, 0))
a.pose(0.2, ease='easeOutQuad', right_arm=(-115, -35, 0), left_arm=(-60, 25, 20), head=(6, 0, 0))
a.pose(0.55, right_arm=(-118, -38, 0), left_arm=(-62, 28, 22))
a.rest(0.9)
A['helvar_sword_form'] = a

# ---------------------------------------------------------------- the Roaring Blade
# Dark Slash: three wide cuts, thrown at ticks 3, 8 and 13: across, back, and down.
a = Anim(1.1)
a.pose(0, right_arm=(0, 0, 0), torso=(0, 0, 0), head=(0, 0, 0))
cuts = (((-100, 70, 0), (-6, 30, 0)), ((-95, -60, 0), (6, -30, 0)), ((-150, 10, 0), (-10, 0, 0)))
ends = (((-85, -55, 0), (6, -30, 0)), ((-80, 55, 0), (-4, 28, 0)), ((-30, -10, 0), (24, 0, 0)))
for i, t in enumerate((0.05, 0.3, 0.55)):
    a.pose(t, ease='easeInQuad', right_arm=cuts[i][0], torso=cuts[i][1])
    a.pose(t + 0.1, ease='easeOutQuad', right_arm=ends[i][0], torso=ends[i][1], left_arm=(-20, 0, -30))
a.pose(0.85, right_arm=(-32, -8, 0), torso=(20, 0, 0))
a.rest(1.1)
A['roaring_blade_slash'] = a

# Final Cut: his ultra slash. Raised behind the head as the dark is drawn in (to tick 28, 1.4 s), the great slashes fall at 2.4 s and 2.7 s.
a = Anim(3.2)
a.pose(0, right_arm=(0, 0, 0), left_arm=(0, 0, 0), torso=(0, 0, 0), head=(0, 0, 0), body=(0, 0, 0))
a.pose(0.5, right_arm=(-160, 40, -30), left_arm=(-80, -30, 10), torso=(-8, 35, 0), head=(-6, -30, 0), body_pos=(0, -1.5, 0),
       right_leg=(14, 0, 6), left_leg=(-20, 0, -6))
a.pose(1.35, ease='easeInQuad', right_arm=(-170, 50, -36), left_arm=(-90, -36, 12), torso=(-12, 42, 0), head=(-10, -36, 0), body_pos=(0, -2, 0))
a.pose(1.45, ease='easeOutExpo', right_arm=(-40, -60, 30), left_arm=(-20, 0, -40), torso=(26, -38, 0), head=(14, 30, 0), body_pos=(0, -3, 0),
       right_leg=(-40, 0, 6), left_leg=(30, 0, -6))
a.pose(1.75, right_arm=(-150, -40, 30), torso=(-6, -20, 0), head=(-12, 18, 0), body_pos=(0, -2, 0))
a.pose(1.85, ease='easeOutExpo', right_arm=(-40, 50, -20), torso=(24, 30, 0), head=(10, -20, 0), body_pos=(0, -3, 0))
a.pose(2.6, right_arm=(-42, 48, -20), torso=(22, 28, 0), body_pos=(0, -2.8, 0))
a.rest(3.2)
A['roaring_blade_ultra'] = a

# ---------------------------------------------------------------- Ember
# Hadean Sweep: across at tick 7, back at 14, overhead at 23 (the arcs show three ticks before each).
a = Anim(1.6)
a.pose(0, right_arm=(0, 0, 0), left_arm=(0, 0, 0), torso=(0, 0, 0), head=(0, 0, 0), body=(0, 0, 0))
a.pose(0.25, ease='easeInQuad', right_arm=(-95, 75, 0), torso=(-4, 40, 0), head=(0, -30, 0), right_leg=(10, 0, 4), left_leg=(-10, 0, -4))
a.pose(0.35, ease='easeOutQuad', right_arm=(-88, -60, 0), torso=(8, -35, 0), head=(0, 25, 0))
a.pose(0.6, ease='easeInQuad', right_arm=(-92, -70, 0), torso=(4, -40, 0))
a.pose(0.7, ease='easeOutQuad', right_arm=(-86, 60, 0), torso=(-6, 32, 0), head=(0, -22, 0))
a.pose(0.95, ease='easeInQuad', right_arm=(-175, 0, -6), left_arm=(-160, 22, 0), torso=(-14, 0, 0), head=(-12, 0, 0))
a.pose(1.15, ease='easeOutExpo', right_arm=(-36, 0, 0), left_arm=(-38, 26, 0), torso=(32, 0, 0), head=(12, 0, 0), body_pos=(0, -3, 0),
       right_leg=(-32, 0, 5), left_leg=(28, 0, -5))
a.pose(1.35, right_arm=(-38, 0, 0), left_arm=(-40, 26, 0), torso=(30, 0, 0), body_pos=(0, -2.6, 0))
a.rest(1.6)
A['ember_sweep'] = a

# Ember Rupture: the sword turned point down and raised (0.4 s), driven into the ground at tick 12; held while the spikes rise.
a = Anim(1.8)
a.pose(0, right_arm=(0, 0, 0), left_arm=(0, 0, 0), torso=(0, 0, 0), head=(0, 0, 0))
a.pose(0.4, ease='easeOutQuad', right_arm=(-165, 0, 10), left_arm=(-165, 0, -10), torso=(-10, 0, 0), head=(-15, 0, 0), body_pos=(0, 0.5, 0))
a.pose(0.6, ease='easeInQuad', right_arm=(-20, 0, 10), left_arm=(-20, 0, -10), torso=(38, 0, 0), head=(20, 0, 0), body_pos=(0, -4.5, 0),
       right_leg=(-60, 0, 8), left_leg=(20, 0, -8))
a.pose(1.4, right_arm=(-22, 0, 10), left_arm=(-22, 0, -10), torso=(36, 0, 0), body_pos=(0, -4, 0))
a.rest(1.8)
A['ember_rupture'] = a

# ---------------------------------------------------------------- the Tremorzilla
# Tail Swipe: wound up to the right, then a full turn on the heel that brings the tail round; it lands at tick 8 (0.40 s).
a = Anim(1.0)
a.pose(0, body=(0, 0, 0), torso=(0, 0, 0), right_arm=(0, 0, 0), left_arm=(0, 0, 0), right_leg=(0, 0, 0), left_leg=(0, 0, 0))
a.pose(0.2, ease='easeInQuad', body=(0, 50, 0), torso=(10, 0, 0), right_arm=(-30, 0, 40), left_arm=(-30, 0, -40), body_pos=(0, -1, 0),
       right_leg=(-14, 0, 6), left_leg=(14, 0, -6))
a.pose(0.55, ease='easeOutQuad', body=(0, -310, 0), torso=(16, 0, 0), right_arm=(-50, 0, 70), left_arm=(-50, 0, -70), body_pos=(0, -1.5, 0))
a.pose(0.75, body=(0, -360, 0), torso=(8, 0, 0), right_arm=(-20, 0, 30), left_arm=(-20, 0, -30), body_pos=(0, -0.5, 0))
a.pose(1.0, body=(0, -360, 0), torso=(0, 0, 0), right_arm=(0, 0, 0), left_arm=(0, 0, 0), right_leg=(0, 0, 0), left_leg=(0, 0, 0), body_pos=(0, 0, 0))
A['tremor_swipe'] = a

# Atomic Beam, the charge: the chest drawn up and back as the spines light (20 ticks, 1.0 s), the head kept near the aim; held until the beam pours.
a = Anim(1.0)
a.loop = 'hold'
a.pose(0, torso=(0, 0, 0), head=(0, 0, 0), right_arm=(0, 0, 0), left_arm=(0, 0, 0), right_leg=(0, 0, 0), left_leg=(0, 0, 0))
a.pose(0.8, torso=(-12, 0, 0), head=(4, 0, 0), right_arm=(20, 0, 34), left_arm=(20, 0, -34), right_leg=(-10, 0, 6), left_leg=(12, 0, -6),
       body_pos=(0, -0.5, 0))
a.pose(1.0, torso=(-13, 0, 0), head=(4, 0, 0), right_arm=(22, 0, 36), left_arm=(22, 0, -36))
A['tremor_charge'] = a

# Atomic Beam, firing: thrown forward into it, arms flung back, braced and shaking, the head held on the aim against the lean so the beam leaves
# the mouth where the wearer looks (loops for its 4 s).
a = Anim(0.4, loop=True)
for t, j in ((0, 0), (0.1, 1), (0.2, -1), (0.3, 0.5), (0.4, 0)):
    a.pose(t, ease='linear', torso=(18 + j, 0, 0), head=(-18 + j * 0.5, 0, 0), right_arm=(34, 0, 30 + j), left_arm=(34, 0, -30 - j),
           right_leg=(-20, 0, 6), left_leg=(18, 0, -6), body_pos=(0, -1.2, 0))
A['tremor_beam'] = a

# Quake Stomp: the right foot raised high, arms out for the weight of it, then brought down at tick 10 (0.50 s), the body dropping into it.
a = Anim(1.3)
a.pose(0, torso=(0, 0, 0), right_arm=(0, 0, 0), left_arm=(0, 0, 0), right_leg=(0, 0, 0), left_leg=(0, 0, 0), head=(0, 0, 0))
a.pose(0.4, ease='easeOutQuad', torso=(-12, 0, -6), head=(-10, 0, 0), right_arm=(-40, 0, 60), left_arm=(-40, 0, -60), right_leg=(-85, 0, 8),
       left_leg=(6, 0, -4), body_pos=(0, 1, 0))
a.pose(0.5, ease='easeOutQuad', torso=(26, 0, 0), head=(14, 0, 0), right_arm=(-10, 0, 40), left_arm=(-10, 0, -40), right_leg=(-30, 0, 6),
       left_leg=(30, 0, -6), body_pos=(0, -3.5, 0))
a.pose(0.9, torso=(24, 0, 0), right_arm=(-12, 0, 38), left_arm=(-12, 0, -38), body_pos=(0, -3.2, 0))
a.rest(1.3)
A['tremor_stomp'] = a

# ---------------------------------------------------------------- the Twisted Warden
# Sonic Boom: drawn back, the chest swelling, the head thrown back; then thrown forward at tick 14 (0.70 s), arms flung back, the boom loosed.
a = Anim(1.3)
a.pose(0, torso=(0, 0, 0), head=(0, 0, 0), right_arm=(0, 0, 0), left_arm=(0, 0, 0), right_leg=(0, 0, 0), left_leg=(0, 0, 0))
a.pose(0.6, ease='easeInQuad', torso=(-16, 0, 0), head=(-24, 0, 0), right_arm=(-30, 0, 50), left_arm=(-30, 0, -50), right_leg=(-8, 0, 4),
       left_leg=(10, 0, -4), body_pos=(0, -0.5, 0))
a.pose(0.75, ease='easeOutQuad', torso=(22, 0, 0), head=(-12, 0, 0), right_arm=(40, 0, 24), left_arm=(40, 0, -24), right_leg=(-18, 0, 6),
       left_leg=(18, 0, -6), body_pos=(0, -1.2, 0))
a.pose(1.0, torso=(18, 0, 0), head=(-10, 0, 0), right_arm=(36, 0, 22), left_arm=(36, 0, -22), body_pos=(0, -1, 0))
a.rest(1.3)
A['twisted_sonic'] = a

# Roar: hunched, then reared up with the arms flung wide and the maw thrust out, roaring from tick 12 (0.60 s) to tick 40, shaking with it.
a = Anim(2.4)
a.pose(0, torso=(0, 0, 0), head=(0, 0, 0), right_arm=(0, 0, 0), left_arm=(0, 0, 0), right_leg=(0, 0, 0), left_leg=(0, 0, 0))
a.pose(0.45, ease='easeInQuad', torso=(24, 0, 0), head=(20, 0, 0), right_arm=(-20, 0, 20), left_arm=(-20, 0, -20), body_pos=(0, -1.5, 0),
       right_leg=(-12, 0, 4), left_leg=(12, 0, -4))
for i, t in enumerate((0.6, 0.8, 1.0, 1.2, 1.4, 1.6, 1.8, 2.0)):
    j = 1.5 if i % 2 else -1.5
    a.pose(t, ease='linear' if i else 'easeOutQuad', torso=(-14 + j, 0, 0), head=(-26 + j, 0, 0), right_arm=(-60, 0, 95 + j), left_arm=(-60, 0, -95 - j),
           right_leg=(-10, 0, 8), left_leg=(10, 0, -8), body_pos=(0, 0, 0))
a.rest(2.4)
A['twisted_roar'] = a

# Soul Vomit: the maw on the chest turned on them: leaned forward, braced, arms held back out of its way (loops for its 3 s).
a = Anim(0.4, loop=True)
for t, j in ((0, 0), (0.1, 1), (0.2, -1), (0.3, 0.5), (0.4, 0)):
    a.pose(t, ease='linear', torso=(24 + j, 0, 0), head=(-20 + j * 0.5, 0, 0), right_arm=(40, 0, 26 + j), left_arm=(40, 0, -26 - j),
           right_leg=(-22, 0, 6), left_leg=(20, 0, -6), body_pos=(0, -1.4, 0))
A['twisted_vomit'] = a

# ---------------------------------------------------------------- the Paladin's blades: his own clips, retargeted (paladin_retarget.py)
# name: ([(his clip class, field, from s, to s)], speed over his pace, seconds the last frame is held). The server's beats for each move are
# his own ticks divided by the speed (see SoulGreatSwordArt, KnightSwordArt). Each clip runs as long as his goal for it does.
PALADIN_SPEED = 1.25
RETARGET = {
    'soul_sword_spin': ([('3', 'SideRollSpinSlash2', 0, 4.88)], PALADIN_SPEED, 0),
    'soul_sword_jump': ([('2', 'JumpPre', 0, 1.2), ('2', 'JumpFall', 0, 0)], PALADIN_SPEED, 2.5),
    'soul_sword_smash': ([('2', 'JumpSlamLonger', 0, 3.25)], PALADIN_SPEED, 0),
    'soul_sword_omen_slash': ([('1', 'DoubleSlashSlamVisual2', 0, 3.46)], PALADIN_SPEED, 0),
    'soul_sword_daggers': ([('3', 'throw5', 0, 3.5)], PALADIN_SPEED, 0),
    'knight_double_slash': ([('1', 'DoubleSlashVisualEnd4', 0, 3.4)], PALADIN_SPEED, 0),
    'knight_flip_smash': ([('2', 'flipSmashCut', 0, 1.63), ('2', 'flipSmashEnd', 0, 1.04)], PALADIN_SPEED, 0),
}


def retargeted(spec):
    import paladin_retarget as R
    parts, speed, hold = spec
    length, tracks = R.retarget(parts, speed, hold)
    a = Anim(length)
    for bone, keys in tracks.items():
        for t, v in keys:
            if bone == 'body_pos':
                a.p('body', t, *v, ease='linear')
            else:
                a.r(bone, t, *v, ease='linear')
    return a


for _name, _spec in RETARGET.items():
    A[_name] = retargeted(_spec)


# ---------------------------------------------------------------- Sirok, the Sandworm (its head worn as a helm)
# Poison Spit: the head reared back, then thrust out three times as the globs fly, at ticks 8, 12 and 16 (0.40, 0.60, 0.80 s).
a = Anim(1.3)
a.pose(0, torso=(0, 0, 0), head=(0, 0, 0), right_arm=(0, 0, 0), left_arm=(0, 0, 0))
a.pose(0.3, ease='easeInQuad', torso=(-10, 0, 0), head=(-26, 0, 0), right_arm=(10, 0, 20), left_arm=(10, 0, -20), body_pos=(0, -0.5, 0))
for t in (0.4, 0.6, 0.8):
    a.pose(t, ease='easeOutQuad', torso=(14, 0, 0), head=(16, 0, 0), right_arm=(24, 0, 24), left_arm=(24, 0, -24), body_pos=(0, -1, 0))
    a.pose(t + 0.1, torso=(4, 0, 0), head=(-6, 0, 0), right_arm=(16, 0, 22), left_arm=(16, 0, -22))
a.rest(1.3)
A['sandworm_spit'] = a

# Burrow Charge, under: dived into the ground head first, arms ahead of it, the whole wearer sunk out of sight while it runs (loops).
a = Anim(0.4, loop=True)
for t, j in ((0, 0), (0.2, 1.5), (0.4, 0)):
    a.pose(t, ease='linear', body=(70, 0, 0), right_arm=(-170, 0, 8), left_arm=(-170, 0, -8), right_leg=(8, 0, 0), left_leg=(8, 0, 0),
           body_pos=(0, -34 + j, 0))
A['sandworm_dive'] = a

# Burrow Charge, out: bursting up out of the ground at tick 6 (0.30 s), arms flung up with the column of sand, then down onto the feet.
a = Anim(1.3)
a.pose(0, body=(70, 0, 0), right_arm=(-170, 0, 8), left_arm=(-170, 0, -8), body_pos=(0, -34, 0))
a.pose(0.3, ease='easeOutQuad', body=(-10, 0, 0), torso=(-14, 0, 0), head=(-20, 0, 0), right_arm=(-160, 0, 30), left_arm=(-160, 0, -30),
       right_leg=(-10, 0, 4), left_leg=(10, 0, -4), body_pos=(0, 5, 0))
a.pose(0.7, ease='easeInQuad', body=(0, 0, 0), torso=(10, 0, 0), head=(6, 0, 0), right_arm=(-20, 0, 30), left_arm=(-20, 0, -30), body_pos=(0, -1.5, 0))
a.rest(1.3)
A['sandworm_emerge'] = a

# Devour: a lunge, the head driven forward into the bite at tick 5 (0.25 s), arms swept back out of the way.
a = Anim(0.8)
a.pose(0, torso=(0, 0, 0), head=(0, 0, 0), right_arm=(0, 0, 0), left_arm=(0, 0, 0), right_leg=(0, 0, 0), left_leg=(0, 0, 0))
a.pose(0.1, ease='easeInQuad', torso=(-8, 0, 0), head=(-20, 0, 0), right_arm=(20, 0, 20), left_arm=(20, 0, -20))
a.pose(0.25, ease='easeOutQuad', torso=(30, 0, 0), head=(10, 0, 0), right_arm=(50, 0, 26), left_arm=(50, 0, -26), right_leg=(-24, 0, 4),
       left_leg=(20, 0, -4), body_pos=(0, -1.5, 0))
a.rest(0.8)
A['sandworm_bite'] = a

# ---------------------------------------------------------------- Ashlord, the Infernal Dragon
# Fire Breath: leaned into it, the head held on the aim against the lean so the fire leaves the mouth where the wearer looks (loops for its 3 s).
a = Anim(0.4, loop=True)
for t, j in ((0, 0), (0.1, 1), (0.2, -1), (0.3, 0.5), (0.4, 0)):
    a.pose(t, ease='linear', torso=(16 + j, 0, 0), head=(-16 + j * 0.5, 0, 0), right_arm=(30, 0, 34 + j), left_arm=(30, 0, -34 - j),
           right_leg=(-18, 0, 6), left_leg=(16, 0, -6), body_pos=(0, -1, 0))
A['dragon_breath'] = a

# Fireball Volley: reared up with the wings flared, then the head snapped forward with each of the three fireballs, at ticks 10, 14 and 18.
a = Anim(1.5)
a.pose(0, torso=(0, 0, 0), head=(0, 0, 0), right_arm=(0, 0, 0), left_arm=(0, 0, 0))
a.pose(0.4, ease='easeInQuad', torso=(-14, 0, 0), head=(-24, 0, 0), right_arm=(-30, 0, 60), left_arm=(-30, 0, -60), body_pos=(0, 0.5, 0))
for t in (0.5, 0.7, 0.9):
    a.pose(t, ease='easeOutQuad', torso=(12, 0, 0), head=(14, 0, 0), right_arm=(-10, 0, 55), left_arm=(-10, 0, -55), body_pos=(0, -0.8, 0))
    a.pose(t + 0.1, torso=(2, 0, 0), head=(-8, 0, 0), right_arm=(-20, 0, 58), left_arm=(-20, 0, -58))
a.rest(1.5)
A['dragon_volley'] = a

# Tail Swipe: the Tremorzilla's turn on the heel, its tail brought round; it lands at tick 8 (0.40 s).
A['dragon_swipe'] = A['tremor_swipe']

# Flight: laid forward along the wingbeats, arms back, legs trailing, rising and falling with each beat (loops while the wings carry them).
a = Anim(0.5, loop=True)
for t, j in ((0, 0), (0.25, 1.5), (0.5, 0)):
    a.pose(t, ease='easeInOutSine', body=(38, 0, 0), head=(-34, 0, 0), right_arm=(24, 0, 18), left_arm=(24, 0, -18), right_leg=(12, 0, 3),
           left_leg=(16, 0, -3), body_pos=(0, j, 0))
A['dragon_fly'] = a

# ---------------------------------------------------------------- the fourth moves (and the third of the sets that had two), 2026-10-28
Z = dict(torso=(0, 0, 0), head=(0, 0, 0), right_arm=(0, 0, 0), left_arm=(0, 0, 0), right_leg=(0, 0, 0), left_leg=(0, 0, 0))

# Tremorzilla, Atomic Bite: reared back with the jaws flung open, the lunge from tick 4 (0.20 s), the head driven in and snapped shut at tick 9
# (0.45 s), then two chews.
a = Anim(1.2)
a.pose(0, **Z)
a.pose(0.2, ease='easeOutQuad', torso=(-14, 0, 0), head=(-26, 0, 0), right_arm=(-30, 0, 30), left_arm=(-30, 0, -30), right_leg=(-10, 0, 4),
       left_leg=(14, 0, -4), body_pos=(0, -0.5, 0))
a.pose(0.45, ease='easeOutExpo', torso=(30, 0, 0), head=(-10, 0, 0), right_arm=(-70, 0, 14), left_arm=(-70, 0, -14), right_leg=(-30, 0, 4),
       left_leg=(26, 0, -4), body_pos=(0, -1.5, 0))
a.pose(0.6, torso=(26, 0, 0), head=(4, 0, 0), right_arm=(-50, 0, 18), left_arm=(-50, 0, -18))
a.pose(0.75, torso=(28, 0, 0), head=(-6, 0, 0))
a.pose(0.9, torso=(26, 0, 0), head=(4, 0, 0))
a.rest(1.2)
A['tremor_bite'] = a

# Twisted Warden, Soul Pull: arms flung out and the maw thrust forward (to tick 6, 0.30 s), held clawing as it drags (to tick 26), then the arms
# brought crashing together before it at tick 28 (1.40 s): the crush.
a = Anim(2.0)
a.pose(0, **Z)
a.pose(0.3, ease='easeOutQuad', torso=(16, 0, 0), head=(-14, 0, 0), right_arm=(-80, -30, 50), left_arm=(-80, 30, -50), right_leg=(-14, 0, 6),
       left_leg=(14, 0, -6), body_pos=(0, -1, 0))
for i, t in enumerate((0.45, 0.65, 0.85, 1.05, 1.25)):
    j = 4 if i % 2 else -4
    a.pose(t, ease='linear', torso=(-6 + j * 0.5, 0, 0), head=(-20, 0, 0), right_arm=(-60 + j, -10, 30), left_arm=(-60 - j, 10, -30), body_pos=(0, 0, 0))
a.pose(1.4, ease='easeOutExpo', torso=(28, 0, 0), head=(-14, 0, 0), right_arm=(-80, 30, -14), left_arm=(-80, -30, 14), right_leg=(-26, 0, 6),
       left_leg=(22, 0, -6), body_pos=(0, -2, 0))
a.rest(2.0)
A['twisted_pull'] = a

# Harbinger, Overdrive Charge: hunched on the jets (to tick 5, 0.25 s), then laid flat along the charge to tick 15 (0.75 s), arms swept back.
a = Anim(1.1)
a.pose(0, **Z)
a.pose(0.25, ease='easeInQuad', torso=(20, 0, 0), head=(-14, 0, 0), right_arm=(30, 0, 30), left_arm=(30, 0, -30), right_leg=(-30, 0, 4),
       left_leg=(20, 0, -4), body_pos=(0, -1.5, 0))
a.pose(0.3, ease='linear', body=(55, 0, 0), head=(-45, 0, 0), right_arm=(50, 0, 14), left_arm=(50, 0, -14), right_leg=(10, 0, 3), left_leg=(18, 0, -3))
a.pose(0.75, body=(55, 0, 0), head=(-45, 0, 0), right_arm=(50, 0, 14), left_arm=(50, 0, -14))
a.rest(1.1)
A['harbinger_charge'] = a

# Nameless Guardian, Guardian Pounce: crouched (to tick 6, 0.30 s), launched with both fists raised over the head, brought down as it lands
# (the slam is struck at landing, at the latest tick 26, 1.30 s; the clip strikes at 0.80 s and holds low).
a = Anim(1.6)
a.pose(0, **Z)
a.pose(0.3, ease='easeInQuad', torso=(24, 0, 0), head=(-14, 0, 0), right_arm=(30, 0, 20), left_arm=(30, 0, -20), right_leg=(-40, 0, 4),
       left_leg=(-40, 0, -4), body_pos=(0, -3, 0))
a.pose(0.5, ease='easeOutQuad', torso=(-14, 0, 0), head=(-10, 0, 0), right_arm=(-170, 0, -10), left_arm=(-170, 0, 10), right_leg=(-20, 0, 4),
       left_leg=(10, 0, -4), body_pos=(0, 0, 0))
a.pose(0.8, ease='easeOutExpo', torso=(34, 0, 0), head=(10, 0, 0), right_arm=(-40, 0, -6), left_arm=(-40, 0, 6), right_leg=(-40, 0, 4),
       left_leg=(30, 0, -4), body_pos=(0, -3.5, 0))
a.pose(1.2, torso=(30, 0, 0), right_arm=(-36, 0, -6), left_arm=(-36, 0, 6), body_pos=(0, -3, 0))
a.rest(1.6)
A['nameless_pounce'] = a

# Nameless Guardian, Earthshaker: three stamps, right, left, right, each with both fists hammered down (ticks 10, 22, 34: 0.50, 1.10, 1.70 s).
a = Anim(2.2)
a.pose(0, **Z)
for k, t in enumerate((0.5, 1.1, 1.7)):
    leg = 'right_leg' if k % 2 == 0 else 'left_leg'
    a.pose(t - 0.3, ease='easeOutQuad', **{leg: (-80, 0, 0), 'right_arm': (-150, 0, -14), 'left_arm': (-150, 0, 14), 'torso': (-10, 0, 0),
                                           'body_pos': (0, 0.8, 0)})
    a.pose(t, ease='easeOutExpo', **{leg: (-10, 0, 0), 'right_arm': (-30, 0, -10), 'left_arm': (-30, 0, 10), 'torso': (30, 0, 0), 'body_pos': (0, -3, 0)})
a.rest(2.2)
A['nameless_quake'] = a

# Helvar, Soul Pillars: the hand raised to the dark (to tick 8, 0.40 s), then thrust down at tick 10 (0.50 s); the seals close under the foes.
a = Anim(1.3)
a.pose(0, **Z)
a.pose(0.4, ease='easeOutQuad', right_arm=(-175, 0, -20), left_arm=(-20, 0, -30), torso=(-12, 0, 0), head=(-20, 0, 0))
a.pose(0.5, ease='easeOutExpo', right_arm=(-30, 0, -10), left_arm=(-10, 0, -20), torso=(24, 0, 0), head=(12, 0, 0), body_pos=(0, -2.5, 0),
       right_leg=(-20, 0, 4), left_leg=(18, 0, -4))
a.pose(1.0, right_arm=(-26, 0, -10), torso=(20, 0, 0), body_pos=(0, -2, 0))
a.rest(1.3)
A['helvar_pillars'] = a

# Helvar, Sink: he goes down into the floor (to tick 10, 0.50 s), and stands up out of it behind them (from tick 12, 0.60 s; the shockwave at 14).
a = Anim(1.4)
a.pose(0, **Z)
a.pose(0.5, ease='easeInQuad', torso=(30, 0, 0), head=(20, 0, 0), right_arm=(10, 0, 20), left_arm=(10, 0, -20), body_pos=(0, -26, 0))
a.pose(0.55, ease='linear', torso=(30, 0, 0), body_pos=(0, -26, 0))
a.pose(0.75, ease='easeOutExpo', torso=(-16, 0, 0), head=(-14, 0, 0), right_arm=(-100, 0, 70), left_arm=(-100, 0, -70), body_pos=(0, 0, 0))
a.rest(1.4)
A['helvar_sink'] = a

# Possessed Paladin, Soul Impale: the blade drawn back low (to tick 6), the dash and the thrust at tick 8 (0.40 s), the foe lifted on it (to tick 16,
# 0.80 s) and the blade hauled down over the shoulder, the slam at tick 22 (1.10 s).
a = Anim(1.6)
a.pose(0, **Z)
a.pose(0.3, ease='easeOutQuad', right_arm=(30, 20, 10), left_arm=(-20, 0, -30), torso=(-6, 30, 0), head=(0, -24, 0), right_leg=(-30, 0, 4),
       left_leg=(20, 0, -4), body_pos=(0, -2, 0))
a.pose(0.4, ease='easeOutExpo', right_arm=(-90, -10, 0), left_arm=(30, 0, -20), torso=(26, -10, 0), head=(-20, 10, 0), right_leg=(-44, 0, 4),
       left_leg=(34, 0, -4), body_pos=(0, -2.5, 0))
a.pose(0.8, right_arm=(-170, 0, -10), left_arm=(-150, 0, 10), torso=(-14, 0, 0), head=(-26, 0, 0), body_pos=(0, 0, 0), right_leg=(-6, 0, 4),
       left_leg=(6, 0, -4))
a.pose(1.1, ease='easeOutExpo', right_arm=(-30, 0, -6), left_arm=(-30, 0, 6), torso=(34, 0, 0), head=(14, 0, 0), body_pos=(0, -3, 0),
       right_leg=(-36, 0, 4), left_leg=(28, 0, -4))
a.rest(1.6)
A['paladin_impale'] = a

# Realm Warden, Gauntlet Sweep: the gauntlet drawn far back across the body (to tick 12, 0.60 s), swept round through 180 degrees at tick 14 (0.70 s).
a = Anim(1.3)
a.pose(0, **Z)
a.pose(0.6, ease='easeInQuad', right_arm=(-70, -70, 40), left_arm=(-20, 0, -40), torso=(6, 60, 0), head=(0, -40, 0), right_leg=(-14, 0, 6),
       left_leg=(14, 0, -6), body_pos=(0, -2, 0))
a.pose(0.7, ease='easeOutExpo', right_arm=(-90, 80, -30), left_arm=(-30, 0, -40), torso=(14, -70, 0), head=(-6, 40, 0), body_pos=(0, -2.5, 0))
a.pose(1.0, right_arm=(-80, 70, -26), torso=(12, -60, 0), head=(-4, 34, 0))
a.rest(1.3)
A['realm_sweep'] = a

# Infernal Dragon, Inferno Dive: tucked as the wings lift it (to tick 16, 0.80 s), then pitched head-down along the dive, wings back, until it
# strikes the ground (the clip holds the dive).
a = Anim(1.2)
a.loop = 'hold'
a.pose(0, **Z)
a.pose(0.5, ease='easeOutQuad', body=(-10, 0, 0), torso=(-10, 0, 0), right_arm=(-30, 0, 60), left_arm=(-30, 0, -60), right_leg=(-40, 0, 0),
       left_leg=(-40, 0, 0))
a.pose(0.8, ease='easeInQuad', body=(-10, 0, 0), right_arm=(-40, 0, 70), left_arm=(-40, 0, -70))
a.pose(1.0, ease='easeOutQuad', body=(70, 0, 0), head=(-60, 0, 0), torso=(0, 0, 0), right_arm=(40, 0, 16), left_arm=(40, 0, -16), right_leg=(10, 0, 3),
       left_leg=(14, 0, -3))
a.pose(1.2, body=(72, 0, 0), head=(-62, 0, 0), right_arm=(42, 0, 14), left_arm=(42, 0, -14))
A['dragon_dive'] = a

# Enforcer, Fist Barrage: guard up (to tick 6), then fists driven out in turn every two ticks to tick 26, and the last thrown upward at tick 30 (1.50 s).
a = Anim(1.9)
a.pose(0, **Z)
a.pose(0.3, ease='easeOutQuad', right_arm=(-80, 20, 0), left_arm=(-80, -20, 0), torso=(14, 0, 0), right_leg=(-26, 0, 4), left_leg=(20, 0, -4),
       body_pos=(0, -1.5, 0))
for k in range(10):
    t = 0.3 + k * 0.1
    r = k % 2 == 0
    a.pose(t + 0.05, ease='easeOutExpo', right_arm=(-95, 0, 0) if r else (-60, 30, 0), left_arm=(-60, -30, 0) if r else (-95, 0, 0),
           torso=(16, -14 if r else 14, 0))
a.pose(1.4, ease='easeInQuad', right_arm=(-20, 0, 10), torso=(22, 20, 0), body_pos=(0, -2.5, 0))
a.pose(1.5, ease='easeOutExpo', right_arm=(-175, 0, -6), left_arm=(-20, 0, -20), torso=(-14, -10, 0), head=(-16, 0, 0), body_pos=(0, 1, 0))
a.rest(1.9)
A['enforcer_barrage'] = a

# ---------------------------------------------------------------- Paimon (his normal shape and the gem dust shape)
# Royal Cleave: the arm drawn back across the body (to tick 8), the blink at tick 8, the cleave swept round at tick 12 (0.60 s).
a = Anim(1.2)
a.pose(0, **Z)
a.pose(0.4, ease='easeInQuad', right_arm=(-100, 60, 30), left_arm=(-20, 0, -30), torso=(0, 50, 0), head=(0, -36, 0), body_pos=(0, -1.5, 0))
a.pose(0.6, ease='easeOutExpo', right_arm=(-90, -80, -20), left_arm=(-10, 0, -40), torso=(14, -60, 0), head=(-4, 36, 0), right_leg=(-26, 0, 4),
       left_leg=(22, 0, -4), body_pos=(0, -2, 0))
a.pose(0.9, right_arm=(-80, -70, -18), torso=(12, -50, 0), head=(-4, 30, 0))
a.rest(1.2)
A['paimon_cleave'] = a

# Thousand-Facet Cut (the gem dust shape): three cleaves, alternating sides, at ticks 8, 16 and 24 (0.40, 0.80, 1.20 s).
a = Anim(1.6)
a.pose(0, **Z)
for k, t in enumerate((0.4, 0.8, 1.2)):
    s = 1 if k % 2 == 0 else -1
    a.pose(t - 0.15, ease='easeInQuad', right_arm=(-100, 60 * s, 30 * s), torso=(0, 46 * s, 0), head=(0, -30 * s, 0), body_pos=(0, -1.5, 0))
    a.pose(t, ease='easeOutExpo', right_arm=(-90, -70 * s, -20 * s), torso=(14, -50 * s, 0), head=(-4, 30 * s, 0), body_pos=(0, -2, 0),
           right_leg=(-20 * s, 0, 4), left_leg=(20 * s, 0, -4))
a.rest(1.6)
A['paimon_facet'] = a

# Crimson Cross: the right hand thrust out where the beam pours from it (loops while it pours, 3 s), the left held back.
a = Anim(0.4, loop=True)
for t, j in ((0, 0), (0.1, 1), (0.2, -1), (0.3, 0.5), (0.4, 0)):
    a.pose(t, ease='linear', right_arm=(-90 + j, 0, 0), left_arm=(-10, 0, -30 - j), torso=(6, 0, 0), head=(0, 0, 0), right_leg=(-14, 0, 4),
           left_leg=(14, 0, -4), body_pos=(0, -0.6, 0))
A['paimon_cross'] = a

# Black Star Cascade, Starfall Chain, Shardfall: both hands raised to the sky as what falls is called down (held to 1.7 s).
a = Anim(2.2)
a.pose(0, **Z)
a.pose(0.5, ease='easeOutQuad', right_arm=(-165, 0, -26), left_arm=(-165, 0, 26), torso=(-14, 0, 0), head=(-34, 0, 0), body_pos=(0, 0.5, 0))
for i, t in enumerate((0.8, 1.1, 1.4, 1.7)):
    j = 3 if i % 2 else -3
    a.pose(t, ease='linear', right_arm=(-165 + j, 0, -26), left_arm=(-165 - j, 0, 26), torso=(-14, 0, 0), head=(-34, 0, 0))
a.rest(2.2)
A['paimon_call'] = a

# Storm of the Throne: the arm raised to the halo and swung down at each spear's launch (ticks 22, 36, 50, 64, 78: the first at 1.10 s).
a = Anim(4.4)
a.pose(0, **Z)
a.pose(0.8, ease='easeOutQuad', right_arm=(-170, 0, -14), left_arm=(-30, 0, -30), torso=(-10, 0, 0), head=(-20, 0, 0))
for k in range(5):
    t = 1.1 + k * 0.7
    a.pose(t - 0.1, ease='easeInQuad', right_arm=(-170, 0, -14), torso=(-10, 0, 0))
    a.pose(t, ease='easeOutExpo', right_arm=(-80, 0, -6), torso=(12, 0, 0))
a.rest(4.4)
A['paimon_storm'] = a

# Apotheosis Nova: gathered in, arms crossed over the chest, the gem dust sun growing (to tick 40, 2.00 s), then flung wide as it bursts.
a = Anim(3.0)
a.pose(0, **Z)
a.pose(1.9, ease='easeInQuad', right_arm=(-60, 0, -50), left_arm=(-60, 0, 50), torso=(24, 0, 0), head=(20, 0, 0), right_leg=(-20, 0, 0),
       left_leg=(-20, 0, 0), body_pos=(0, -2, 0))
a.pose(2.0, ease='easeOutExpo', right_arm=(-120, 0, 100), left_arm=(-120, 0, -100), torso=(-20, 0, 0), head=(-30, 0, 0), right_leg=(-6, 0, 10),
       left_leg=(-6, 0, -10), body_pos=(0, 0.5, 0))
a.pose(2.6, right_arm=(-116, 0, 96), left_arm=(-116, 0, -96), torso=(-18, 0, 0))
a.rest(3.0)
A['paimon_nova'] = a


def main():
    out = {'format_version': '1.8.0', 'animations': {}}
    for name, anim in A.items():
        j = anim.json()
        if anim.loop == 'hold':
            j['loop'] = 'hold_on_last_frame'
        out['animations'][name] = j
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, 'w') as f:
        json.dump(out, f, indent=1)
        f.write('\n')
    print('wrote %d animations to %s' % (len(A), os.path.relpath(OUT, ROOT)))


if __name__ == '__main__':
    main()
