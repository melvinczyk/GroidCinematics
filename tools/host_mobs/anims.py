"""Animations for Helvar's host (GeckoLib / Bedrock .animation.json).

Loops are Molang on query.anim_time, so a cycle is exact and cheap; one-shot moves are keyframes, timed to the server's
windups in army/Abilities (the steed rears for SLASH_WIND 16 ticks, the beast roars for ROAR_WIND 24, the clerk draws for
STEAL_WIND 30). Deaths last one second (vanilla removes the body at 20 ticks).

Bedrock rotation here: +X tips a bone's front down (a hanging limb swings back), -X lifts it; Y turns it, Z rolls it.
"""


def wave(freq, amp, phase=0.0, off=0.0, fn='sin'):
    """Molang: off + amp * sin(360 * freq * t + phase)."""
    s = 'math.%s(query.anim_time * %g + %g) * %g' % (fn, 360 * freq, phase, amp)
    return s if not off else '%g + %s' % (off, s)


def lift(freq, amp, phase=0.0):
    """Only the positive half of a wave (a knee that bends one way)."""
    return 'math.max(0, math.sin(query.anim_time * %g + %g)) * %g' % (360 * freq, phase, amp)


def rot(x=0, y=0, z=0):
    return {'rotation': [x, y, z]}


def keys(*frames, smooth=True, channel='rotation'):
    out = {}
    for t, v in frames:
        out['%g' % t] = {'post': v, 'lerp_mode': 'catmullrom'} if smooth else v
    return {channel: out}


def merge(*parts):
    out = {}
    for p in parts:
        out.update(p)
    return out


def anim(length, loop, bones):
    return {'loop': True if loop else 'hold_on_last_frame', 'animation_length': length, 'bones': bones}


def pack(name, anims):
    return {'format_version': '1.8.0', 'animations': {'animation.%s.%s' % (name, k): v for k, v in anims.items()}}


# ------------------------------------------------------------------ the Wither Steed

def steed():
    flick = lambda ph: {'scale': [1, wave(2.3, 0.1, ph, 1), 1]}
    idle = anim(3, True, {
        'neck': rot(wave(1 / 3, 3)),
        'head': rot(wave(1 / 3, 3, 60), wave(1 / 6, 6)),
        'jaw': rot(wave(1 / 3, 2, 90, 2)),
        'mane': merge(rot(wave(1, 5)), flick(0)),
        'tail': rot(wave(1 / 3, 4), wave(1 / 3, 10, 40)),
        'tail2': merge(rot(wave(2 / 3, 8, 90), wave(1 / 3, 12, 100)), flick(40)),
        'body': {'position': [0, wave(1 / 3, 0.25), 0]},
    })
    legs = lambda f, amp, knee, ph: {
        'leg_f_l': rot(wave(f, amp, ph[0])), 'leg_f_low_l': rot(lift(f, knee, ph[0] + 180)),
        'leg_f_r': rot(wave(f, amp, ph[1])), 'leg_f_low_r': rot(lift(f, knee, ph[1] + 180)),
        'leg_b_l': rot(wave(f, amp, ph[2])), 'leg_b_low_l': rot(lift(f, -knee * 0.8, ph[2])),
        'leg_b_r': rot(wave(f, amp, ph[3])), 'leg_b_low_r': rot(lift(f, -knee * 0.8, ph[3])),
    }
    walk = anim(1, True, merge(legs(1, 26, 38, (0, 180, 180, 0)), {
        'body': merge(rot(wave(2, 1.5)), {'position': [0, wave(2, 0.5, 90, 0.2), 0]}),
        'neck': rot(wave(2, 4, 40, 4)),
        'head': rot(wave(2, 3, 80)),
        'mane': merge(rot(wave(2, 6, 0, 8)), flick(0)),
        'tail': rot(wave(2, 5, 0, 12), wave(1, 8)),
        'tail2': merge(rot(wave(2, 8, 60, 10)), flick(30)),
    }))
    gallop = anim(0.6, True, merge(legs(1 / 0.6, 48, 70, (0, 35, 190, 225)), {
        'body': merge(rot(wave(1 / 0.6, 7, 100)), {'position': [0, wave(1 / 0.6, 1.4, 190, 0.6), 0]}),
        'neck': rot(wave(1 / 0.6, 9, 140, 14)),
        'head': rot(wave(1 / 0.6, 6, 200, -8)),
        'jaw': rot(wave(1 / 0.6, 6, 0, 8)),
        'mane': merge(rot(wave(1 / 0.6, 8, 0, 30)), flick(0)),
        'tail': rot(wave(1 / 0.6, 8, 0, 55), wave(0.5 / 0.6, 10)),
        'tail2': merge(rot(wave(1 / 0.6, 12, 90, 25)), flick(40)),
    }))
    # rearing: up on the hind legs, front hooves pawing, the rider's sword raised above it (16 ticks), then it comes down with the cut
    rear = anim(1.0, False, {
        'root': keys((0, [0, 0, 0]), (0.45, [-38, 0, 0]), (0.7, [-34, 0, 0]), (0.82, [6, 0, 0]), (1.0, [0, 0, 0])),
        'leg_b_l': keys((0, [0, 0, 0]), (0.45, [38, 0, 0]), (0.7, [34, 0, 0]), (0.82, [-6, 0, 0]), (1.0, [0, 0, 0])),
        'leg_b_r': keys((0, [0, 0, 0]), (0.45, [36, 0, 0]), (0.7, [32, 0, 0]), (0.82, [-6, 0, 0]), (1.0, [0, 0, 0])),
        'leg_f_l': keys((0, [0, 0, 0]), (0.3, [-70, 0, 0]), (0.45, [-40, 0, 0]), (0.6, [-75, 0, 0]), (0.82, [10, 0, 0]), (1.0, [0, 0, 0])),
        'leg_f_low_l': keys((0, [0, 0, 0]), (0.3, [80, 0, 0]), (0.45, [50, 0, 0]), (0.6, [85, 0, 0]), (0.82, [0, 0, 0])),
        'leg_f_r': keys((0, [0, 0, 0]), (0.35, [-45, 0, 0]), (0.5, [-75, 0, 0]), (0.65, [-45, 0, 0]), (0.82, [10, 0, 0]), (1.0, [0, 0, 0])),
        'leg_f_low_r': keys((0, [0, 0, 0]), (0.35, [55, 0, 0]), (0.5, [85, 0, 0]), (0.65, [55, 0, 0]), (0.82, [0, 0, 0])),
        'neck': keys((0, [0, 0, 0]), (0.45, [-25, 0, 0]), (0.7, [-20, 0, 0]), (0.82, [18, 0, 0]), (1.0, [0, 0, 0])),
        'head': keys((0, [0, 0, 0]), (0.45, [-25, 12, 0]), (0.7, [-20, -10, 0]), (0.82, [15, 0, 0]), (1.0, [0, 0, 0])),
        'jaw': keys((0, [0, 0, 0]), (0.4, [32, 0, 0]), (0.7, [28, 0, 0]), (0.82, [5, 0, 0])),
        'tail': keys((0, [0, 0, 0]), (0.45, [40, 0, 0]), (0.82, [-10, 0, 0]), (1.0, [0, 0, 0])),
        'mane': merge(keys((0, [0, 0, 0]), (0.45, [25, 0, 0]), (0.82, [-15, 0, 0]), (1.0, [0, 0, 0])), flick(0)),
    })
    death = anim(1.0, False, {
        'root': merge(keys((0, [0, 0, 0]), (0.25, [-20, 0, 0]), (0.75, [0, 0, 88]), (1.0, [0, 0, 90])),
                      keys((0, [0, 0, 0]), (0.75, [0, -4, 0]), (1.0, [0, -6, 0]), channel='position')),
        'neck': keys((0, [0, 0, 0]), (0.25, [-30, 0, 0]), (0.8, [20, 0, -20]), (1.0, [25, 0, -25])),
        'head': keys((0, [0, 0, 0]), (0.25, [-20, 0, 0]), (1.0, [30, 0, 0])),
        'jaw': keys((0, [0, 0, 0]), (0.25, [35, 0, 0]), (1.0, [25, 0, 0])),
        'leg_f_l': keys((0, [0, 0, 0]), (0.25, [-50, 0, 0]), (1.0, [-20, 0, 0])),
        'leg_f_r': keys((0, [0, 0, 0]), (0.25, [-40, 0, 0]), (1.0, [-30, 0, 0])),
        'leg_b_l': keys((0, [0, 0, 0]), (1.0, [25, 0, 0])),
        'mane': {'scale': keys((0, [1, 1, 1]), (1.0, [1, 0.05, 1]), channel='scale')['scale']},
        'tail2': {'scale': keys((0, [1, 1, 1]), (1.0, [1, 0.05, 1]), channel='scale')['scale']},
    })
    return pack('wither_steed', {'idle': idle, 'walk': walk, 'gallop': gallop, 'rear': rear, 'death': death})


# ------------------------------------------------------------------ the Soul Clerk

def clerk():
    sway = lambda f, a, ph: {
        'skirt': rot(wave(f, a, ph)), 'skirt2': rot(wave(f, a * 1.5, ph + 60)), 'skirt3': rot(wave(f, a * 2, ph + 120)),
        'cape': rot(wave(f, a * 1.2, ph + 40, 4)), 'keys': rot(wave(f * 2, 10, ph), 0, wave(f, 6, ph)),
    }
    idle = anim(3, True, merge(sway(1 / 3, 3, 0), {
        'float': {'position': [0, wave(1 / 3, 1.2, 0, 3.5), 0]},
        'body': rot(wave(1 / 3, 2, 90)),
        'head': rot(wave(1 / 3, 3, 120), wave(1 / 6, 10), wave(1 / 3, 4, 200)),
        'arm_l': rot(wave(1 / 3, 4, 30), 0, wave(1 / 3, 3)),
        'arm_r': rot(wave(1 / 3, 4, 210), 0, wave(1 / 3, -3)),
        'hand_r': rot(wave(4 / 3, 3)),                                   # the quill never quite stops
        'quill': rot(wave(4 / 3, 8, 90)),
    }))
    move = anim(2, True, merge(sway(0.5, 4, 0), {
        'float': {'position': [0, wave(0.5, 1.4, 0, 4.5), 0]},
        'body': rot(wave(0.5, 2, 90, 14)),
        'skirt': rot(wave(0.5, 4, 0, 14)), 'skirt2': rot(wave(0.5, 6, 60, 20)), 'skirt3': rot(wave(0.5, 8, 120, 26)),
        'cape': rot(wave(0.5, 6, 40, 28)),
        'arm_l': rot(wave(0.5, 5, 30, 18)), 'arm_r': rot(wave(0.5, 5, 210, 18)),
        'head': rot(wave(0.5, 3, 120, -10)),
    }))
    # drawing a soul out (30 ticks): it rises, its left hand reaches out to you, its right writes you in, quickly
    steal = anim(1.5, False, {
        'float': keys((0, [0, 3.5, 0]), (0.5, [0, 7, 0]), (1.3, [0, 7.5, 0]), (1.5, [0, 3.5, 0]), channel='position'),
        'body': keys((0, [0, 0, 0]), (0.5, [-8, 15, 0]), (1.3, [-10, 18, 0]), (1.5, [0, 0, 0])),
        'arm_l': keys((0, [0, 0, 0]), (0.45, [-95, -10, -15]), (1.3, [-100, -15, -18]), (1.42, [-60, 0, 0]), (1.5, [0, 0, 0])),
        'hand_l': keys((0, [0, 0, 0]), (0.45, [-10, 0, 0]), (1.3, [-20, 0, 0]), (1.42, [30, 0, 0]), (1.5, [0, 0, 0])),
        'arm_r': keys((0, [0, 0, 0]), (0.4, [-40, 20, 20]), (1.5, [0, 0, 0])),
        'hand_r': merge(keys((0, [0, 0, 0]), (0.4, ['-20 + math.sin(query.anim_time * 2200) * 14', 0, 0]),
                             (1.3, ['-20 + math.sin(query.anim_time * 2200) * 14', 0, 0]), (1.5, [0, 0, 0]))),
        'quill': keys((0, [0, 0, 0]), (0.4, ['math.sin(query.anim_time * 2200 + 90) * 20', 0, 0]), (1.3, [0, 0, 0])),
        'head': keys((0, [0, 0, 0]), (0.4, [-12, -15, 12]), (1.3, [-15, -20, 14]), (1.5, [0, 0, 0])),
        'skirt2': keys((0, [0, 0, 0]), (0.5, [-12, 0, 0]), (1.3, [-16, 0, 0]), (1.5, [0, 0, 0])),
        'skirt3': keys((0, [0, 0, 0]), (0.5, [-22, 0, 0]), (1.3, [-28, 0, 0]), (1.5, [0, 0, 0])),
        'cape': keys((0, [0, 0, 0]), (0.5, [35, 0, 0]), (1.3, [40, 0, 0]), (1.5, [5, 0, 0])),
    })
    death = anim(1.0, False, {
        'float': merge(keys((0, [0, 3.5, 0]), (0.3, [0, 6, 0]), (1.0, [0, -4, 0]), channel='position'),
                       keys((0, [1, 1, 1]), (0.3, [1.05, 1.1, 1.05]), (1.0, [0.2, 0.05, 0.2]), channel='scale')),
        'body': keys((0, [0, 0, 0]), (0.3, [-25, 0, 0]), (1.0, [40, 0, 0])),
        'head': keys((0, [0, 0, 0]), (0.3, [-30, 0, 0]), (1.0, [20, 0, 0])),
        'arm_l': keys((0, [0, 0, 0]), (0.3, [-150, 0, -30]), (1.0, [-20, 0, -10])),
        'arm_r': keys((0, [0, 0, 0]), (0.3, [-150, 0, 30]), (1.0, [-20, 0, 10])),
    })
    return pack('soul_clerk', {'idle': idle, 'move': move, 'steal': steal, 'death': death})
