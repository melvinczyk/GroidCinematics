"""Animations for Helvar's host (GeckoLib .animation.json).

Every mob built on one of his castle's soldiers keeps that soldier's own idle, walk and attack (Block Factory's Bosses' keyframes,
read by derive.Derived.base_anims) and gains its moves here. Keyframes carry GeckoLib easings; loops that never repeat exactly
(cloth, flame, bobbing) are Molang on query.anim_time.

Conventions (Bedrock file values, both rigs after derive straightens the Soul Skeleton's arms): +X pitches a bone forward and
down (a hanging arm swings back), -X lifts an arm forward; Y turns; Z rolls. Props hang from the fist and are counter-rotated
to stay upright. Timings match the server windups in geckolib.host (named *_AT / *_WIND there): change both together.
"""
import json


# ---------------------------------------------------------------- helpers

def k(t, v, ease=None):
    out = {'vector': list(v)}
    if ease:
        out['easing'] = ease
    key = '%g' % round(t, 4)
    if '.' not in key:            # "1" is an integer-like key: JavaScript enumerates those first and Blockbench then interpolates
        key += '.0'               # between the wrong keyframes. "1.0" keeps the file order everywhere.
    return key, out


def track(*frames, ease='easeInOutSine'):
    """track((t, [x, y, z]) | (t, [..], 'easing'), ...) -> {time: keyframe}."""
    out = {}
    for f in frames:
        t, v = f[0], f[1]
        e = f[2] if len(f) > 2 else ease
        key, val = k(t, v, e if t > 0 else None)
        out[key] = val
    return out


def rot(*frames, ease='easeInOutSine'):
    return {'rotation': track(*frames, ease=ease)}


def pos(*frames, ease='easeInOutSine'):
    return {'position': track(*frames, ease=ease)}


def scl(*frames, ease='easeInOutSine'):
    return {'scale': track(*frames, ease=ease)}


def m(*parts):
    """Joins channel dicts ({'rotation': ..}, {'position': ..}) into one bone entry."""
    out = {}
    for p in parts:
        out.update(p)
    return out


def wave(freq, amp, phase=0.0, off=0.0):
    s = 'math.sin(query.anim_time * %g + %g) * %g' % (360 * freq, phase, amp)
    return s if not off else '%g + %s' % (off, s)


def anim(length, loop, bones):
    return {'loop': True if loop is True else ('hold_on_last_frame' if loop == 'hold' else False), 'animation_length': length, 'bones': bones}


def pack(ident, anims):
    return {'format_version': '1.8.0', 'animations': {'animation.%s.%s' % (ident, n): a for n, a in anims.items()}}


def base(d):
    return pack(d.ident, d.base_anims())


def overlay(a, bones):
    """Adds (or replaces) bone channels on a copy of a base animation."""
    a = json.loads(json.dumps(a))
    for b, ch in bones.items():
        a['bones'].setdefault(b, {}).update(ch)
    return a


def hold(t):
    """A one-shot that ends where it began after t seconds."""
    return t


# ---------------------------------------------------------------- shared moves

def death(extra=None, length=1.6):
    """To the knees, a slump, and down on the face; the ledger opens over it (KeptFx) while this plays."""
    b = {
        'all': m(pos((0, [0, 0, 0]), (0.35, [0, -4, 0], 'easeInQuad'), (0.55, [0, -7.5, -1], 'easeOutBounce'),
                     (1.15, [0, -8, -2]), (1.45, [0, -1.5, -3], 'easeInQuart'), (length, [0, -1, -3.5], 'easeOutQuad')),
                 rot((0, [0, 0, 0]), (0.55, [6, 0, 3]), (1.15, [10, 4, 4]), (1.45, [72, 6, 6], 'easeInQuart'), (length, [84, 6, 6]))),
        'right_leg': rot((0, [0, 0, 0]), (0.45, [-70, 6, 4]), (0.6, [-88, 8, 6], 'easeOutBack'), (1.15, [-88, 8, 6]), (1.45, [-12, 8, 6], 'easeInQuart'), (length, [-8, 8, 6])),
        'left_leg': rot((0, [0, 0, 0]), (0.5, [-60, -6, -4]), (0.65, [-85, -8, -6], 'easeOutBack'), (1.15, [-85, -8, -6]), (1.45, [-14, -8, -6], 'easeInQuart'), (length, [-10, -8, -6])),
        'torso': rot((0, [0, 0, 0]), (0.2, [-12, 0, 0]), (0.55, [22, -6, 0]), (1.15, [30, 0, 4]), (length, [12, 0, 0])),
        'head': rot((0, [0, 0, 0]), (0.2, [-25, 0, 0], 'easeOutQuad'), (0.6, [35, 10, 0]), (1.2, [40, 18, 8]), (length, [20, 22, 10])),
        'left_arm': rot((0, [0, 0, 0]), (0.2, [-35, 0, -20]), (0.6, [-10, 0, -8]), (1.15, [-25, 0, -10]), (1.45, [-150, 0, -20], 'easeInQuart'), (length, [-160, 0, -24])),
        'right_arm': rot((0, [0, 0, 0]), (0.2, [-30, 0, 20]), (0.6, [-8, 0, 8]), (1.15, [-20, 0, 10]), (1.45, [-145, 0, 20], 'easeInQuart'), (length, [-158, 0, 24])),
    }
    b.update(extra or {})
    return anim(length, 'hold', b)


def rise(extra=None, length=2.4):
    """Out of the ground: it claws up through the soil, hauls itself out, straightens, and its head comes up last."""
    b = {
        'all': m(pos((0, [0, -36, 0]), (0.6, [0, -24, 0], 'easeOutQuad'), (1.0, [0, -14, -1]), (1.5, [0, -5, -1], 'easeOutQuad'),
                     (1.9, [0, -1, 0]), (length, [0, 0, 0], 'easeOutBack')),
                 rot((0, [-20, 0, 0]), (1.0, [25, 0, 0]), (1.5, [18, 0, 0]), (length, [0, 0, 0]))),
        'left_arm': rot((0, [-175, 0, -15]), (0.5, [-160, 0, -25]), (1.0, [-110, 0, -10]), (1.5, [-40, 0, -12]), (length, [0, 0, 0])),
        'right_arm': rot((0, [-170, 0, 15]), (0.6, [-150, 0, 22]), (1.1, [-95, 0, 12]), (1.6, [-35, 0, 10]), (length, [0, 0, 0])),
        'torso': rot((0, [30, 0, 0]), (1.0, [35, 8, 0]), (1.6, [15, -4, 0]), (length, [0, 0, 0])),
        'head': rot((0, [40, 0, 0]), (1.2, [45, -10, 0]), (1.9, [10, 0, 0]), (2.1, [-15, 0, 0], 'easeOutQuad'), (length, [0, 0, 0])),
        'right_leg': rot((0, [-40, 0, 0]), (1.2, [-60, 0, 0]), (1.8, [-15, 0, 0]), (length, [0, 0, 0])),
        'left_leg': rot((0, [0, 0, 0]), (1.0, [10, 0, 0]), (1.7, [-10, 0, 0]), (length, [0, 0, 0])),
    }
    b.update(extra or {})
    return anim(length, False, b)


def flutter(bone, f, amp, ph=0.0, axis=0, off=0.0):
    v = [0, 0, 0]
    v[axis] = wave(f, amp, ph, off)
    return {bone: {'rotation': v}}


def _fire(bone):
    """Soul fire flickering (a scale on Y, two sines that never line up)."""
    return {bone: {'scale': ['1', '1 + math.sin(query.anim_time * 1300) * 0.1 + math.sin(query.anim_time * 2990) * 0.05', '1']}}


def _cape(f, amp, base):
    return {'cape': {'rotation': [wave(f, amp * 0.6, 0, base * 0.6), 0, wave(f * 0.5, 2, 30)]},
            'cape2': {'rotation': [wave(f, amp, 60, base * 0.4), 0, wave(f * 0.5, 3, 80)]}}


# ---------------------------------------------------------------- the Legionary (Soul Knight + tower shield)

GUARD_ARM_L = [-76, 28, -4]          # +Y turns a raised arm toward the mob's right: across the body (measured, moves._probe)
GUARD_SHIELD = [76, -10, 0]
GUARD_ARM_R = [-116, 2, 4]
GUARD_SWORD = [106, 0, 0]          # net -10: the blade over the shield's rim, a little raised


def legionary(d):
    a = d.base_anims()
    a['idle'] = overlay(a['idle'], {**_fire('crest'), **_cape(0.3, 5, 6)})
    a['walk'] = overlay(a['walk'], {**_fire('crest'), **_cape(1.0, 7, 18)})
    guard_pose = {
        'all': pos((0, [0, -1.5, 0])),
        'torso': rot((0, [8, -6, 0])),
        'head': rot((0, [-6, 14, 0])),
        'left_arm': rot((0, GUARD_ARM_L)), 'shield': rot((0, GUARD_SHIELD)),
        'right_arm': rot((0, GUARD_ARM_R)), 'sword': rot((0, GUARD_SWORD)),
        'right_leg': rot((0, [22, 0, 4])), 'left_leg': rot((0, [-16, 0, -4])),
    }
    # the wall: shield up in front, sword laid over its rim; it breathes
    guard = anim(2.0, True, {
        **guard_pose,
        'all': {'position': [0, wave(0.5, 0.25, 0, -1.5), 0]},
        'torso': {'rotation': [wave(0.5, 1.2, 90, 8), -6, 0]},
        **_fire('crest'), **_cape(0.4, 4, 12),
    })
    raise_shield = anim(0.4, 'hold', {
        'all': pos((0, [0, 0, 0]), (0.4, [0, -1.5, 0], 'easeOutBack')),
        'torso': rot((0, [0, 0, 0]), (0.4, [8, -6, 0], 'easeOutBack')),
        'head': rot((0, [0, 0, 0]), (0.4, [-6, 14, 0])),
        'left_arm': rot((0, [0, 0, 0]), (0.4, GUARD_ARM_L, 'easeOutBack')), 'shield': rot((0, [0, 0, 0]), (0.4, GUARD_SHIELD, 'easeOutBack')),
        'right_arm': rot((0, [0, 0, 0]), (0.4, GUARD_ARM_R)), 'sword': rot((0, [0, 0, 0]), (0.4, GUARD_SWORD)),
        'right_leg': rot((0, [0, 0, 0]), (0.4, [22, 0, 4])), 'left_leg': rot((0, [0, 0, 0]), (0.4, [-16, 0, -4])),
    })
    # over the shield: a short stab (lands at 0.45 s = THRUST_AT 9 ticks)
    thrust = anim(1.0, False, {
        'all': pos((0, [0, -1.5, 0]), (0.3, [0, -1.5, 2], 'easeOutQuad'), (0.45, [0, -2.2, -3.5], 'easeOutExpo'), (0.7, [0, -2, -3]), (1.0, [0, -1.5, 0])),
        'torso': rot((0, [8, -6, 0]), (0.3, [2, -24, 0]), (0.45, [16, 4, 0], 'easeOutExpo'), (0.7, [14, 2, 0]), (1.0, [8, -6, 0])),
        'head': rot((0, [-6, 14, 0]), (0.45, [-10, 0, 0]), (1.0, [-6, 14, 0])),
        'left_arm': rot((0, GUARD_ARM_L), (1.0, GUARD_ARM_L)), 'shield': rot((0, GUARD_SHIELD), (1.0, GUARD_SHIELD)),
        'right_arm': rot((0, GUARD_ARM_R), (0.3, [-80, -20, 10]), (0.45, [-96, 4, -4], 'easeOutExpo'), (0.7, [-94, 4, -4]), (1.0, GUARD_ARM_R)),
        'sword': rot((0, GUARD_SWORD), (0.3, [80, 0, 0]), (0.45, [92, 0, 0], 'easeOutExpo'), (1.0, GUARD_SWORD)),
        'right_leg': rot((0, [22, 0, 4]), (0.45, [32, 0, 4]), (1.0, [22, 0, 4])),
        'left_leg': rot((0, [-16, 0, -4]), (0.45, [-28, 0, -4]), (1.0, [-16, 0, -4])),
    })
    # the shield driven into you (lands at 0.4 s = BASH_AT 8 ticks)
    bash = anim(1.0, False, {
        'all': pos((0, [0, -1.5, 0]), (0.25, [0, -1.5, 2.5], 'easeOutQuad'), (0.4, [0, -1, -6], 'easeOutExpo'), (0.65, [0, -1.2, -5]), (1.0, [0, -1.5, 0])),
        'torso': rot((0, [8, -6, 0]), (0.25, [-4, -30, 0]), (0.4, [14, 10, 0], 'easeOutExpo'), (1.0, [8, -6, 0])),
        'left_arm': rot((0, GUARD_ARM_L), (0.25, [-60, 10, -10]), (0.4, [-92, 38, 0], 'easeOutExpo'), (0.65, [-90, 36, 0]), (1.0, GUARD_ARM_L)),
        'shield': rot((0, GUARD_SHIELD), (0.4, [90, -20, 0], 'easeOutExpo'), (1.0, GUARD_SHIELD)),
        'right_arm': rot((0, GUARD_ARM_R), (0.4, [-60, 10, 20]), (1.0, GUARD_ARM_R)), 'sword': rot((0, GUARD_SWORD), (1.0, GUARD_SWORD)),
        'right_leg': rot((0, [22, 0, 4]), (0.4, [36, 0, 4]), (1.0, [22, 0, 4])),
        'left_leg': rot((0, [-16, 0, -4]), (0.4, [-30, 0, -4]), (1.0, [-16, 0, -4])),
        'crest': rot((0, [0, 0, 0]), (0.4, [-20, 0, 0], 'easeOutExpo'), (0.7, [14, 0, 0]), (1.0, [0, 0, 0])),
    })
    # the wall broken (an axe, a heavy blow from the side): the shield flung wide, he reels for STAGGER ticks
    stagger = anim(1.6, False, {
        'all': m(pos((0, [0, -1.5, 0]), (0.15, [0, -1, 3.5], 'easeOutExpo'), (0.6, [0, -2.5, 4]), (1.6, [0, 0, 0])),
                 rot((0, [0, 0, 0]), (0.15, [-10, 0, -6], 'easeOutExpo'), (0.6, [-6, 0, 4]), (1.6, [0, 0, 0]))),
        'torso': rot((0, [8, -6, 0]), (0.15, [-22, 20, -8], 'easeOutExpo'), (0.7, [10, 6, 6]), (1.6, [0, 0, 0])),
        'head': rot((0, [-6, 14, 0]), (0.15, [-30, -20, 0], 'easeOutExpo'), (0.7, [20, 10, 0]), (1.6, [0, 0, 0])),
        'left_arm': rot((0, GUARD_ARM_L), (0.15, [-60, 30, -80], 'easeOutExpo'), (0.8, [-20, 10, -45]), (1.6, [0, 0, 0])),
        'shield': rot((0, GUARD_SHIELD), (0.15, [40, 30, -20], 'easeOutExpo'), (1.6, [0, 0, 0])),
        'right_arm': rot((0, GUARD_ARM_R), (0.2, [-40, 0, 50], 'easeOutExpo'), (0.8, [-10, 0, 25]), (1.6, [0, 0, 0])),
        'sword': rot((0, GUARD_SWORD), (0.3, [40, 0, 0]), (1.6, [0, 0, 0])),
        'right_leg': rot((0, [22, 0, 4]), (0.3, [-20, 0, 8]), (0.8, [10, 0, 4]), (1.6, [0, 0, 0])),
        'left_leg': rot((0, [-16, 0, -4]), (0.3, [20, 0, -8]), (0.8, [-6, 0, 0]), (1.6, [0, 0, 0])),
    })
    lower = anim(0.4, False, {b: {ch: {'0.0': {'vector': next(iter(v[ch].values()))['vector']}, '0.4': {'vector': [0, 0, 0], 'easing': 'easeInOutSine'}}
                                  for ch in v} for b, v in guard_pose.items()})
    a.update({'guard': guard, 'raise_shield': raise_shield, 'lower_shield': lower, 'thrust': thrust, 'bash': bash, 'stagger': stagger,
              'death': death({'shield': rot((0, [0, 0, 0]), (0.6, [0, 0, 20]), (1.45, [60, 0, 30], 'easeInQuart'))}),
              'rise': rise()})
    return pack(d.ident, a)


# ---------------------------------------------------------------- the Standard-Bearer

CARRY_R = [-28, 0, 6]
CARRY_S = [28, 0, -6]


def _cloth(f=0.45, amp=8, gust=0.0):
    return {
        'cloth': {'rotation': [wave(f, amp, 0, gust), wave(f * 0.5, amp * 0.6, 40), 0]},
        'cloth2': {'rotation': [wave(f * 1.3, amp * 1.4, 60, gust * 1.2), wave(f * 0.7, amp, 90), 0]},
        'tail0': {'rotation': [wave(f * 2.1, amp * 2, 30, gust), 0, wave(f * 1.7, amp * 1.4, 0)]},
        'tail1': {'rotation': [wave(f * 2.3, amp * 2, 120, gust), 0, wave(f * 1.5, amp * 1.4, 90)]},
    }


def standard(d):
    a = d.base_anims()
    carry = {'right_arm': {'rotation': CARRY_R}, 'standard': {'rotation': CARRY_S}, 'sword': {'rotation': [0, 0, 0]}}
    a['idle'] = overlay(a['idle'], {**carry, **_cloth()})
    a['walk'] = overlay(a['walk'], {**carry, **_cloth(0.9, 12, 16)})
    # the pole brought down on you like a mace (lands 0.55 s = POLE_AT 11 ticks)
    a['attack'] = anim(1.2, False, {
        **_cloth(1.2, 14, 10),
        'torso': rot((0, [0, 0, 0]), (0.35, [-14, 24, 0]), (0.55, [22, -16, 0], 'easeInExpo'), (0.85, [18, -14, 0]), (1.2, [0, 0, 0])),
        'right_arm': rot((0, CARRY_R), (0.35, [-170, 10, 10], 'easeOutQuad'), (0.55, [-70, -10, 0], 'easeInExpo'), (0.85, [-65, -8, 0]), (1.2, CARRY_R)),
        'standard': rot((0, CARRY_S), (0.35, [10, 0, 0]), (0.55, [-30, 0, 0], 'easeInExpo'), (0.85, [-25, 0, 0]), (1.2, CARRY_S)),
        'left_arm': rot((0, [0, 0, 0]), (0.35, [-120, 0, -10]), (0.55, [-60, 0, 0], 'easeInExpo'), (1.2, [0, 0, 0])),
        'all': pos((0, [0, 0, 0]), (0.55, [0, -1.5, -2], 'easeInExpo'), (1.2, [0, 0, 0])),
    })
    # the horn: to the lips, a long call (HORN_AT 14 ticks), the head thrown back
    a['horn'] = anim(3.0, False, {
        **carry, **_cloth(0.8, 12, 8),
        'left_arm': rot((0, [0, 0, 0]), (0.5, [-150, -30, -20], 'easeOutBack'), (2.5, [-155, -30, -20]), (3.0, [0, 0, 0])),
        'horn': m(pos((0, [0, 0, 0]), (0.5, [-4, 14.5, -3], 'easeOutBack'), (2.5, [-4, 15, -3]), (3.0, [0, 0, 0])),
                  rot((0, [0, 0, 0]), (0.5, [-70, 0, -60]), (2.5, [-80, 0, -60]), (3.0, [0, 0, 0]))),
        'head': rot((0, [0, 0, 0]), (0.5, [-10, 0, 0]), (0.8, [-28, 0, 0]), (2.5, [-34, 0, 0]), (3.0, [0, 0, 0])),
        'torso': rot((0, [0, 0, 0]), (0.8, [-10, 0, 0]), (2.5, [-14, 0, 0]), (3.0, [0, 0, 0])),
    })
    # raising the standard over the host (RALLY_AT 20 ticks): the pole high in both hands, then held aloft
    a['rally'] = anim(2.5, False, {
        **_cloth(1.0, 16, 12),
        'right_arm': rot((0, CARRY_R), (0.6, [-150, 0, 10], 'easeOutBack'), (2.0, [-160, 0, 10]), (2.5, CARRY_R)),
        'standard': rot((0, CARRY_S), (0.6, [150, 0, -10], 'easeOutBack'), (2.0, [160, 0, -10]), (2.5, CARRY_S)),
        'left_arm': rot((0, [0, 0, 0]), (0.6, [-140, 0, -20]), (2.0, [-150, 0, -20]), (2.5, [0, 0, 0])),
        'head': rot((0, [0, 0, 0]), (0.6, [-30, 0, 0]), (2.0, [-35, 0, 0]), (2.5, [0, 0, 0])),
        'all': pos((0, [0, 0, 0]), (0.6, [0, 1.5, 0], 'easeOutBack'), (2.0, [0, 1, 0]), (2.5, [0, 0, 0])),
    })
    # planting it (PLANT_AT 50 ticks): lifted high, driven into the ground with his whole weight, then he kneels to it
    a['plant'] = anim(3.5, 'hold', {
        **_cloth(0.6, 10),
        'right_arm': rot((0, CARRY_R), (1.2, [-165, 0, 10], 'easeOutQuad'), (2.5, [-70, 0, 0], 'easeInExpo'), (3.5, [-80, 0, 0])),
        'standard': rot((0, CARRY_S), (1.2, [165, 0, -10]), (2.5, [70, 0, 0], 'easeInExpo'), (3.5, [80, 0, 0])),
        'left_arm': rot((0, [0, 0, 0]), (1.2, [-160, 0, -10]), (2.5, [-80, 0, 0], 'easeInExpo'), (3.5, [-85, 0, 0])),
        'all': pos((0, [0, 0, 0]), (1.2, [0, 2, 0]), (2.5, [0, -5, -1], 'easeInExpo'), (3.5, [0, -6, -1])),
        'right_leg': rot((0, [0, 0, 0]), (2.5, [-80, 0, 0], 'easeInExpo'), (3.5, [-85, 0, 0])),
        'left_leg': rot((0, [0, 0, 0]), (2.5, [20, 0, 0], 'easeInExpo'), (3.5, [25, 0, 0])),
        'head': rot((0, [0, 0, 0]), (1.2, [-30, 0, 0]), (2.5, [20, 0, 0]), (3.5, [25, 0, 0])),
    })
    a['planted'] = anim(4.0, True, {
        **_cloth(0.4, 12, 4),
        'right_arm': {'rotation': [-80, 0, 0]}, 'standard': {'rotation': [80, 0, 0]}, 'left_arm': {'rotation': [-85, 0, 0]},
        'all': {'position': [0, wave(0.25, 0.3, 0, -6), -1]}, 'right_leg': {'rotation': [-85, 0, 0]}, 'left_leg': {'rotation': [25, 0, 0]},
        'head': {'rotation': [wave(0.25, 3, 0, 25), 0, 0]},
    })
    a['death'] = death({'standard': rot((0, CARRY_S), (0.6, [10, 0, -40]), (1.45, [-20, 0, -85], 'easeInQuart'), (1.6, [-20, 0, -90]))})
    a['rise'] = rise({**carry})
    return pack(d.ident, a)


# ---------------------------------------------------------------- the Dirge Drummer

READY_L = [-42, 0, -10]
READY_R = [-42, 0, 10]


def drummer(d):
    a = d.base_anims()
    ready = {'left_arm': {'rotation': READY_L}, 'right_arm': {'rotation': READY_R}, 'sword': {'rotation': [0, 0, 0]}}
    a['idle'] = overlay(a['idle'], ready)
    # it drums as it marches: left, right, left, right (the slow march cadence)
    a['walk'] = overlay(a['walk'], {
        'left_arm': rot((0, READY_L), (0.2, [-80, 0, -12], 'easeOutQuad'), (0.25, [-32, 0, -10], 'easeInExpo'), (0.5, READY_L), (1.0, READY_L)),
        'right_arm': rot((0, READY_R), (0.5, READY_R), (0.7, [-80, 0, 12], 'easeOutQuad'), (0.75, [-32, 0, 10], 'easeInExpo'), (1.0, READY_R)),
        'drum': rot((0, [0, 0, 0]), (0.25, [3, 0, 2], 'easeOutExpo'), (0.5, [0, 0, 0]), (0.75, [3, 0, -2], 'easeOutExpo'), (1.0, [0, 0, 0])),
    })
    # one great beat, both sticks (BEAT_AT 10 ticks): the host's pulse
    a['beat'] = anim(1.0, False, {
        'left_arm': rot((0, READY_L), (0.35, [-150, 0, -25], 'easeOutQuad'), (0.5, [-28, 0, -8], 'easeInExpo'), (1.0, READY_L)),
        'right_arm': rot((0, READY_R), (0.35, [-150, 0, 25], 'easeOutQuad'), (0.5, [-28, 0, 8], 'easeInExpo'), (1.0, READY_R)),
        'torso': rot((0, [0, 0, 0]), (0.35, [-14, 0, 0]), (0.5, [16, 0, 0], 'easeInExpo'), (1.0, [0, 0, 0])),
        'head': rot((0, [0, 0, 0]), (0.35, [-25, 0, 0]), (0.5, [20, 0, 0], 'easeInExpo'), (1.0, [0, 0, 0])),
        'all': pos((0, [0, 0, 0]), (0.35, [0, 1.5, 0]), (0.5, [0, -1.5, 0], 'easeInExpo'), (1.0, [0, 0, 0])),
        'drum': m(scl((0, [1, 1, 1]), (0.5, [1, 1, 1]), (0.55, [1.06, 1.06, 0.92], 'easeOutExpo'), (0.8, [1, 1, 1])),
                  rot((0, [0, 0, 0]), (0.5, [6, 0, 0], 'easeOutExpo'), (1.0, [0, 0, 0]))),
    })
    # the war-beat (loop): faster and faster, its head thrown back between strikes
    a['warbeat'] = anim(1.0, True, {
        'left_arm': rot((0, READY_L), (0.12, [-95, 0, -14], 'easeOutQuad'), (0.18, [-30, 0, -10], 'easeInExpo'), (0.5, READY_L),
                        (0.62, [-95, 0, -14], 'easeOutQuad'), (0.68, [-30, 0, -10], 'easeInExpo'), (1.0, READY_L)),
        'right_arm': rot((0, READY_R), (0.25, READY_R), (0.37, [-95, 0, 14], 'easeOutQuad'), (0.43, [-30, 0, 10], 'easeInExpo'),
                         (0.75, READY_R), (0.87, [-95, 0, 14], 'easeOutQuad'), (0.93, [-30, 0, 10], 'easeInExpo'), (1.0, READY_R)),
        'head': {'rotation': [wave(2, 14, 0, -6), 0, 0]},
        'torso': {'rotation': [wave(2, 5, 60, 2), wave(1, 6), 0]},
        'drum': {'rotation': [wave(4, 2), 0, wave(2, 2)]},
    })
    # it swings the drum itself at you (SLAM_AT 12 ticks)
    a['attack'] = anim(1.2, False, {
        'torso': rot((0, [0, 0, 0]), (0.4, [-18, 30, 0], 'easeOutQuad'), (0.6, [24, -30, 0], 'easeInExpo'), (0.9, [20, -26, 0]), (1.2, [0, 0, 0])),
        'left_arm': rot((0, READY_L), (0.4, [-110, 0, -30]), (0.6, [-60, 0, 0], 'easeInExpo'), (1.2, READY_L)),
        'right_arm': rot((0, READY_R), (0.4, [-110, 0, 30]), (0.6, [-60, 0, 0], 'easeInExpo'), (1.2, READY_R)),
        'all': pos((0, [0, 0, 0]), (0.6, [0, -1, -3], 'easeInExpo'), (1.2, [0, 0, 0])),
    })
    a['death'] = death({'drum': rot((0, [0, 0, 0]), (1.45, [-30, 0, 0], 'easeInQuart'))})
    a['rise'] = rise()
    return pack(d.ident, a)


# ---------------------------------------------------------------- the Archer

AIM_L = [-88, -12, 0]
AIM_BOW = [88, 0, 0]
DRAW_R = [-88, 32, 0]


def archer(d):
    a = d.base_anims()
    a['idle'] = overlay(a['idle'], {'sword': {'rotation': [0, 0, 0]}})
    # nock, draw, loose (LOOSE_AT 22 ticks): the bow comes up level, the string to the cheek, then released
    a['draw'] = anim(1.6, False, {
        'torso': rot((0, [0, 0, 0]), (0.4, [0, -40, 0]), (1.1, [0, -45, 0]), (1.6, [0, 0, 0])),
        'head': rot((0, [0, 0, 0]), (0.4, [0, 36, 0]), (1.1, [0, 42, 0]), (1.6, [0, 0, 0])),
        'left_arm': rot((0, [0, 0, 0]), (0.4, AIM_L, 'easeOutBack'), (1.1, AIM_L), (1.25, [-84, -12, 0]), (1.6, [0, 0, 0])),
        'bow': rot((0, [0, 0, 0]), (0.4, AIM_BOW, 'easeOutBack'), (1.6, [0, 0, 0])),
        'right_arm': rot((0, [0, 0, 0]), (0.4, [-88, 10, 0]), (1.05, DRAW_R, 'easeInQuad'), (1.12, [-70, 70, 20], 'easeOutExpo'), (1.6, [0, 0, 0])),
        'string': m(pos((0, [0, 0, 0]), (0.4, [0, 0, 0]), (1.05, [0, 0, 4], 'easeInQuad'), (1.1, [0, 0, -0.6], 'easeOutBounce'), (1.3, [0, 0, 0]))),
    })
    # a volley at the sky (VOLLEY_AT 30 ticks), all of them together: arrows that come down where the soul-marks burn
    a['volley'] = anim(2.2, False, {
        'all': rot((0, [0, 0, 0]), (0.5, [-12, 0, 0]), (1.6, [-14, 0, 0]), (2.2, [0, 0, 0])),
        'torso': rot((0, [0, 0, 0]), (0.5, [-18, -30, 0]), (1.6, [-20, -34, 0]), (2.2, [0, 0, 0])),
        'head': rot((0, [0, 0, 0]), (0.5, [-40, 26, 0]), (1.6, [-45, 30, 0]), (2.2, [0, 0, 0])),
        'left_arm': rot((0, [0, 0, 0]), (0.5, [-140, -12, 0], 'easeOutBack'), (1.5, [-140, -12, 0]), (1.6, [-135, -12, 0]), (2.2, [0, 0, 0])),
        'bow': rot((0, [0, 0, 0]), (0.5, [88, 0, 0], 'easeOutBack'), (2.2, [0, 0, 0])),
        'right_arm': rot((0, [0, 0, 0]), (0.5, [-140, 12, 0]), (1.45, [-130, 40, 0], 'easeInQuad'), (1.52, [-110, 80, 20], 'easeOutExpo'), (2.2, [0, 0, 0])),
        'string': pos((0, [0, 0, 0]), (0.5, [0, 0, 0]), (1.45, [0, 0, 4], 'easeInQuad'), (1.5, [0, 0, -0.6], 'easeOutBounce'), (1.7, [0, 0, 0])),
    })
    a['attack'] = a['draw']
    a['death'] = death()
    a['rise'] = rise()
    return pack(d.ident, a)


# ---------------------------------------------------------------- the Scroll Binder

def binder(d):
    a = d.base_anims()
    robe = {'robe': {'rotation': [wave(0.4, 3), 0, wave(0.3, 2)]}, 'robe_back': {'rotation': [wave(0.4, 4, 60, 3), 0, 0]},
            'sheet': {'scale': [1, 0.05, 1]}, 'sword': {'rotation': [0, 0, 0]}}
    a['idle'] = overlay(a['idle'], robe)
    a['walk'] = overlay(a['walk'], {**robe, 'robe': {'rotation': [wave(1, 6, 0, 6), 0, 0]}, 'robe_back': {'rotation': [wave(1, 6, 60, 10), 0, 0]}})
    # reading a Summoner Scroll (READ_WIND 50 ticks): the scroll opened and held out, the sheet unrolling, the free hand raised;
    # at the end it spreads its arms and what it read stands up
    a['read'] = anim(3.0, False, {
        **{k: v for k, v in robe.items() if k != 'sheet'},
        'right_arm': rot((0, [0, 0, 0]), (0.5, [-75, -10, 0], 'easeOutBack'), (2.5, [-80, -8, 0]), (2.65, [-150, 0, 30], 'easeOutExpo'), (3.0, [0, 0, 0])),
        'scroll': rot((0, [0, 0, 0]), (0.5, [75, 0, 0]), (2.5, [80, 0, 0]), (3.0, [0, 0, 0])),
        'sheet': m(scl((0, [1, 0.05, 1]), (0.5, [1, 0.05, 1]), (1.4, [1, 1, 1], 'easeOutBounce'), (2.55, [1, 1, 1]), (2.7, [1, 0.05, 1], 'easeInExpo'), (3.0, [1, 0.05, 1])),
                   rot((0, [0, 0, 0]), (1.4, [0, 0, 0]), (2.0, [8, 0, 0]), (2.5, [-6, 0, 0]))),
        'left_arm': rot((0, [0, 0, 0]), (0.8, [-110, 0, -40]), (2.5, [-120, 0, -45]), (2.65, [-160, 0, -60], 'easeOutExpo'), (3.0, [0, 0, 0])),
        'head': rot((0, [0, 0, 0]), (0.5, [24, 0, 0]), (2.5, [28, 0, 0]), (2.65, [-30, 0, 0], 'easeOutExpo'), (3.0, [0, 0, 0])),
        'torso': rot((0, [0, 0, 0]), (0.5, [8, 0, 0]), (2.5, [10, 0, 0]), (2.65, [-16, 0, 0], 'easeOutExpo'), (3.0, [0, 0, 0])),
    })
    # interrupted: the scroll torn out of its reading (it reels, its hands clutch at the shreds)
    a['tear'] = anim(1.4, False, {
        'right_arm': rot((0, [-80, -8, 0]), (0.15, [-30, 40, 60], 'easeOutExpo'), (0.7, [-40, 10, 20]), (1.4, [0, 0, 0])),
        'scroll': rot((0, [80, 0, 0]), (0.15, [40, 0, 90], 'easeOutExpo'), (1.4, [0, 0, 0])),
        'sheet': scl((0, [1, 1, 1]), (0.12, [1, 0.3, 1.4], 'easeOutExpo'), (0.3, [1, 0.05, 1], 'easeInQuad'), (1.4, [1, 0.05, 1])),
        'left_arm': rot((0, [-120, 0, -45]), (0.2, [-60, 0, -70], 'easeOutExpo'), (1.4, [0, 0, 0])),
        'torso': rot((0, [10, 0, 0]), (0.15, [-25, -20, 0], 'easeOutExpo'), (0.7, [20, 10, 0]), (1.4, [0, 0, 0])),
        'head': rot((0, [28, 0, 0]), (0.15, [-35, 20, 10], 'easeOutExpo'), (0.7, [30, -10, 0]), (1.4, [0, 0, 0])),
        'all': pos((0, [0, 0, 0]), (0.15, [0, 0, 3], 'easeOutExpo'), (1.4, [0, 0, 0])),
    })
    a['death'] = death({'sheet': scl((0, [1, 0.05, 1]), (1.6, [1, 0.05, 1]))})
    a['rise'] = rise({'sheet': scl((0, [1, 0.05, 1]), (2.4, [1, 0.05, 1]))})
    return pack(d.ident, a)


# ---------------------------------------------------------------- the Soul Clerk

LEDGER_L = [-62, -18, 0]
LEDGER_B = [62, 18, 0]
QUILL_R = [-58, 26, 0]


def clerk(d):
    float_ = {'all': {'position': [0, wave(1 / 3, 1.2, 0, 4), 0]},
              'robe': {'rotation': [wave(1 / 3, 4), 0, wave(1 / 6, 3)]}, 'robe2': {'rotation': [wave(1 / 3, 6, 60), 0, wave(1 / 6, 4, 40)]},
              'robe3': {'rotation': [wave(1 / 3, 9, 120), 0, wave(1 / 6, 6, 80)]}, 'keys': {'rotation': [wave(2 / 3, 10), 0, wave(1 / 3, 6)]},
              'left_arm': {'rotation': LEDGER_L}, 'ledger': {'rotation': LEDGER_B}}
    idle = anim(3.0, True, {
        **float_,
        'right_arm': {'rotation': [wave(4 / 3, 4, 0, QUILL_R[0]), QUILL_R[1], 0]},
        'quill': {'rotation': [wave(4, 10), 0, 0]},
        'head': {'rotation': [wave(1 / 3, 3, 120, 22), wave(1 / 6, 10), 0]},
        'torso': {'rotation': [wave(1 / 3, 2, 90, 12), 0, 0]},
    })
    move = anim(2.0, True, {
        **float_, 'all': {'position': [0, wave(0.5, 1.4, 0, 5), 0]},
        'torso': {'rotation': [wave(0.5, 2, 90, 18), 0, 0]},
        'robe': {'rotation': [wave(0.5, 4, 0, 14), 0, 0]}, 'robe2': {'rotation': [wave(0.5, 6, 60, 18), 0, 0]},
        'robe3': {'rotation': [wave(0.5, 8, 120, 26), 0, 0]},
        'right_arm': {'rotation': QUILL_R},
    })
    # drawing a soul out of you (STEAL_WIND 30 ticks): it rises, the quill points at you, the ledger opens toward you; then it writes you in
    steal = anim(2.0, False, {
        **{k: v for k, v in float_.items() if k not in ('all', 'left_arm', 'ledger')},
        'all': pos((0, [0, 4, 0]), (0.5, [0, 8, 0], 'easeOutBack'), (1.5, [0, 8.5, 0]), (2.0, [0, 4, 0])),
        'right_arm': rot((0, QUILL_R), (0.4, [-110, -10, 0], 'easeOutBack'), (1.45, [-115, -12, 0]), (1.55, ['-60 + math.sin(query.anim_time * 2200) * 15', 20, 0]),
                         (1.9, ['-60 + math.sin(query.anim_time * 2200) * 15', 20, 0]), (2.0, QUILL_R)),
        'left_arm': rot((0, LEDGER_L), (0.4, [-95, 20, 0]), (1.5, [-98, 22, 0]), (2.0, LEDGER_L)),
        'ledger': rot((0, LEDGER_B), (0.4, [95, -20, 0]), (2.0, LEDGER_B)),
        'head': rot((0, [22, 0, 0]), (0.4, [-15, 0, 0]), (1.5, [-18, 0, 0]), (1.6, [30, 0, 0]), (2.0, [22, 0, 0])),
        'torso': rot((0, [12, 0, 0]), (0.4, [-10, 0, 0]), (1.5, [-12, 0, 0]), (2.0, [12, 0, 0])),
    })
    die = death({'all': m(pos((0, [0, 4, 0]), (0.3, [0, 7, 0]), (1.6, [0, -6, 0], 'easeInQuad')),
                         scl((0, [1, 1, 1]), (0.3, [1.05, 1.1, 1.05]), (1.6, [0.2, 0.05, 0.2], 'easeInQuad')))})
    # up out of the ground: it does not climb, it drifts up through the soil, robe last, then lifts its ledger (RISE_TICKS 48)
    rise_ = anim(2.4, False, {
        'all': m(pos((0, [0, -38, 0]), (1.6, [0, -6, 0], 'easeOutQuad'), (2.1, [0, 5, 0], 'easeOutBack'), (2.4, [0, 4, 0]))),
        'robe': rot((0, [-30, 0, 0]), (1.6, [-20, 0, 0]), (2.4, [0, 0, 0])),
        'robe2': rot((0, [-40, 0, 0]), (1.8, [-25, 0, 0]), (2.4, [0, 0, 0])),
        'robe3': rot((0, [-50, 0, 0]), (2.0, [-30, 0, 0]), (2.4, [0, 0, 0])),
        'head': rot((0, [40, 0, 0]), (1.6, [30, 0, 0]), (2.2, [-10, 0, 0]), (2.4, [0, 0, 0])),
        'left_arm': rot((0, [-170, 0, -20]), (1.4, [-120, 0, -15]), (2.4, LEDGER_L)),
        'ledger': rot((0, [0, 0, 0]), (1.4, [40, 0, 0]), (2.4, LEDGER_B)),
    })
    return pack(d.ident, {'idle': idle, 'move': move, 'steal': steal, 'death': die, 'rise': rise_})


# ---------------------------------------------------------------- the Cavalier (skeleton horse + Soul Knight rider)

RIDE = {'rider_right_leg': {'rotation': [-75, 18, 8]}, 'rider_left_leg': {'rotation': [-75, -18, -8]}}


def _legs(f, amp, knee_ph):
    return {
        'left_front_leg': {'rotation': [wave(f, amp, knee_ph[0]), 0, 0]}, 'right_front_leg': {'rotation': [wave(f, amp, knee_ph[1]), 0, 0]},
        'left_hind_leg': {'rotation': [wave(f, amp, knee_ph[2]), 0, 0]}, 'right_hind_leg': {'rotation': [wave(f, amp, knee_ph[3]), 0, 0]},
    }


def cavalier(d):
    r = d.merged['rider_'].base_anims()

    def rider(anim_name):
        out = {}
        for b, ch in r[anim_name]['bones'].items():
            if b in ('right_leg', 'left_leg', 'all'):
                continue
            out['rider_' + b] = ch
        return out

    flame = {'soul_mane': {'scale': [1, wave(2.3, 0.12, 0, 1), 1]}, 'soul_tail': {'scale': [1, wave(2.1, 0.12, 50, 1), 1], 'rotation': [wave(1, 6), wave(0.5, 10), 0]}}
    idle = anim(3.5, True, {**rider('idle'), **RIDE, **flame,
                            'head_parts': {'rotation': [wave(1 / 3.5, 4), wave(1 / 7, 6), 0]},
                            'body': {'position': [0, wave(2 / 3.5, 0.25), 0]}})
    walk = anim(1.0, True, {**rider('idle'), **RIDE, **flame, **_legs(1, 24, (0, 180, 180, 0)),
                            'body': {'rotation': [wave(2, 1.5), 0, 0], 'position': [0, wave(2, 0.5, 90), 0]},
                            'head_parts': {'rotation': [wave(2, 4, 40), 0, 0]}, 'rider_torso': {'rotation': [wave(2, 3, 90, 4), 0, 0]}})
    gallop = anim(0.6, True, {**rider('idle'), **RIDE, **flame, **_legs(1 / 0.6, 46, (0, 35, 190, 225)),
                              'body': {'rotation': [wave(1 / 0.6, 7, 100), 0, 0], 'position': [0, wave(1 / 0.6, 1.4, 190, 0.6), 0]},
                              'head_parts': {'rotation': [wave(1 / 0.6, 9, 140, 8), 0, 0]},
                              'rider_torso': {'rotation': [wave(1 / 0.6, 6, 160, 14), 0, 0]}, 'rider_head': {'rotation': [wave(1 / 0.6, 4, 200, -10), 0, 0]}})
    # rearing while the rider raises his sword, then down with the cut (SLASH_WIND 16 ticks = 0.8 s)
    rear = anim(1.3, False, {
        **RIDE, **flame,
        'body': rot((0, [0, 0, 0]), (0.5, [-36, 0, 0], 'easeOutQuad'), (0.75, [-32, 0, 0]), (0.85, [6, 0, 0], 'easeInExpo'), (1.3, [0, 0, 0])),
        'left_hind_leg': rot((0, [0, 0, 0]), (0.5, [36, 0, 0]), (0.85, [-6, 0, 0], 'easeInExpo'), (1.3, [0, 0, 0])),
        'right_hind_leg': rot((0, [0, 0, 0]), (0.5, [34, 0, 0]), (0.85, [-6, 0, 0], 'easeInExpo'), (1.3, [0, 0, 0])),
        'left_front_leg': rot((0, [0, 0, 0]), (0.3, [-70, 0, 0]), (0.45, [-40, 0, 0]), (0.65, [-75, 0, 0]), (0.85, [10, 0, 0], 'easeInExpo'), (1.3, [0, 0, 0])),
        'right_front_leg': rot((0, [0, 0, 0]), (0.35, [-45, 0, 0]), (0.5, [-75, 0, 0]), (0.7, [-45, 0, 0]), (0.85, [10, 0, 0], 'easeInExpo'), (1.3, [0, 0, 0])),
        'head_parts': rot((0, [0, 0, 0]), (0.5, [-30, 10, 0]), (0.85, [20, 0, 0], 'easeInExpo'), (1.3, [0, 0, 0])),
        'rider_torso': rot((0, [0, 0, 0]), (0.5, [20, 30, 0]), (0.8, [24, 34, 0]), (0.9, [10, -40, 0], 'easeInExpo'), (1.3, [0, 0, 0])),
        'rider_right_arm': rot((0, [0, 0, 0]), (0.5, [-170, 0, 20], 'easeOutBack'), (0.8, [-175, 0, 22]), (0.9, [-60, 0, -40], 'easeInExpo'), (1.3, [0, 0, 0])),
        'rider_sword': rot((0, [0, 0, 0]), (0.5, [60, 0, 0]), (0.9, [90, 0, 0], 'easeInExpo'), (1.3, [0, 0, 0])),
        'rider_left_arm': rot((0, [0, 0, 0]), (0.5, [-40, 0, -30]), (1.3, [0, 0, 0])),
    })
    # lowered for the charge (CHARGE_WIND 20 ticks): head down, the rider's sword levelled like a lance
    charge = anim(1.0, True, {**RIDE, **flame, **_legs(1 / 0.5, 50, (0, 35, 190, 225)),
                              'body': {'rotation': [wave(2, 8, 100, 4), 0, 0], 'position': [0, wave(2, 1.6, 190, 0.4), 0]},
                              'head_parts': {'rotation': [wave(2, 6, 140, 26), 0, 0]},
                              'rider_torso': {'rotation': [28, -10, 0]}, 'rider_head': {'rotation': [-20, 10, 0]},
                              'rider_right_arm': {'rotation': [-90, -8, 0]}, 'rider_sword': {'rotation': [90, 0, 0]},
                              'rider_left_arm': {'rotation': [-30, 0, -20]}})
    die = anim(1.6, 'hold', {
        **RIDE,
        'body': m(rot((0, [0, 0, 0]), (0.3, [-22, 0, 0]), (1.0, [0, 0, 86], 'easeInQuad'), (1.6, [0, 0, 90], 'easeOutBounce')),
                  pos((0, [0, 0, 0]), (1.0, [0, -5, 0], 'easeInQuad'), (1.6, [0, -6, 0]))),
        'head_parts': rot((0, [0, 0, 0]), (0.3, [-30, 0, 0]), (1.6, [30, 0, -20])),
        'left_front_leg': rot((0, [0, 0, 0]), (0.3, [-50, 0, 0]), (1.6, [-20, 0, 0])),
        'right_front_leg': rot((0, [0, 0, 0]), (0.3, [-40, 0, 0]), (1.6, [-30, 0, 0])),
        'soul_mane': scl((0, [1, 1, 1]), (1.6, [1, 0.05, 1])), 'soul_tail': scl((0, [1, 1, 1]), (1.6, [1, 0.05, 1])),
        'rider_torso': rot((0, [0, 0, 0]), (0.4, [-30, 0, 0]), (1.6, [20, 0, -30])),
        'rider_right_arm': rot((0, [0, 0, 0]), (0.4, [-150, 0, 30]), (1.6, [-30, 0, 40])),
    })
    attack = anim(1.0, False, {**RIDE, **flame, **rider('attack')})
    # up out of the ground (RISE_TICKS 48): the horse's head and forelegs break the soil first, it hauls the rest up and rears free
    rise_ = anim(2.4, False, {
        **RIDE, **flame,
        'body': m(pos((0, [0, -34, 0]), (0.9, [0, -22, 0], 'easeOutQuad'), (1.6, [0, -8, 0]), (2.0, [0, 1, 0], 'easeOutQuad'), (2.4, [0, 0, 0])),
                  rot((0, [-40, 0, 0]), (1.0, [-34, 0, 0]), (1.7, [-28, 0, 0]), (2.05, [-14, 0, 0]), (2.4, [0, 0, 0], 'easeOutBounce'))),
        'head_parts': rot((0, [-20, 0, 0]), (1.0, [-30, 0, 0]), (1.8, [-10, 0, 0]), (2.4, [0, 0, 0])),
        'left_front_leg': rot((0, [-110, 0, 0]), (0.8, [-80, 0, 0]), (1.4, [-120, 0, 0]), (2.0, [-60, 0, 0]), (2.4, [0, 0, 0])),
        'right_front_leg': rot((0, [-90, 0, 0]), (0.9, [-120, 0, 0]), (1.5, [-70, 0, 0]), (2.1, [-50, 0, 0]), (2.4, [0, 0, 0])),
        'left_hind_leg': rot((0, [40, 0, 0]), (2.4, [0, 0, 0])), 'right_hind_leg': rot((0, [30, 0, 0]), (2.4, [0, 0, 0])),
        'rider_right_arm': rot((0, [-160, 0, 20]), (1.8, [-150, 0, 20]), (2.4, [0, 0, 0])),
        'rider_torso': rot((0, [20, 0, 0]), (2.0, [-15, 0, 0]), (2.4, [0, 0, 0])),
    })
    return pack(d.ident, {'idle': idle, 'walk': walk, 'gallop': gallop, 'rear': rear, 'charge': charge, 'death': die, 'attack': attack, 'rise': rise_})


# ---------------------------------------------------------------- the War Banner (a prop of the camp)

def banner(d):
    live = {**_cloth(0.4, 7, 4), **_fire('finial'), **_fire('flames')}
    idle = anim(5.0, True, live)
    rise_ = anim(2.4, False, {
        'all': m(pos((0, [0, -74, 0]), (0.4, [0, -66, 0], 'easeOutQuad'), (1.8, [0, -6, 0], 'easeInOutSine'), (2.4, [0, 0, 0], 'easeOutBack')),
                 rot((0, [0, 0, 0]), (0.8, [3, 0, -2]), (1.4, [-2, 0, 3]), (2.0, [1, 0, -1]), (2.4, [0, 0, 0]))),
        'brazier': pos((0, [0, 0, 0]), (2.4, [0, 0, 0])),
        'flames': scl((0, [0, 0, 0]), (1.9, [0, 0, 0]), (2.2, [1.4, 1.4, 1.4], 'easeOutBack'), (2.4, [1, 1, 1])),
    })
    # torn down: it leans, cracks and topples away from you; the brazier's fire goes out (KeptMob death: 30 ticks)
    death_ = anim(1.5, 'hold', {
        'pole': rot((0, [0, 0, 0]), (0.25, [-6, 0, 4], 'easeOutQuad'), (0.45, [-4, 0, 3]), (1.15, [84, 0, 10], 'easeInQuad'),
                    (1.3, [78, 0, 9], 'easeOutQuad'), (1.5, [84, 0, 10], 'easeInQuad')),
        'cloth': rot((0, [0, 0, 0]), (1.15, [-40, 0, 0]), (1.5, [-20, 0, 0])),
        'finial': scl((0, [1, 1, 1]), (0.9, [0, 0, 0])),
        'flames': scl((0, [1, 1, 1]), (0.3, [1.6, 1.6, 1.6], 'easeOutQuad'), (0.8, [0, 0, 0], 'easeInQuad')),
        'brazier': rot((0, [0, 0, 0]), (0.9, [0, 0, 0]), (1.2, [0, 0, -24], 'easeInQuad'), (1.5, [0, 0, -20])),
    })
    return pack(d.ident, {'idle': idle, 'walk': idle, 'rise': rise_, 'death': death_})


# ---------------------------------------------------------------- the Soul Riders (anims_rider.py)
from anims_rider import soul_rider, rider_knight  # noqa: E402,F401
