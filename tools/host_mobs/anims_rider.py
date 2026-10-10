"""Animations of the Soul Riders (see rider.py; GeckoLib, additive to each bone's rest rotation).

Nothing here is a pose held still: every loop is layered sines whose phases lag down the chain (body -> neck -> head -> jaw, cloak ->
cloak2 -> cloak3, tail -> tail2 -> tail3), so the weight appears to travel; every strike has an anticipation, an overshoot and a settle.
Timings are shared with the server (geckolib.host.SoulRider / RiderKnight: *_AT constants): change both together.
Conventions: -X lifts a hanging limb forward / raises a body's front; +X drops a muzzle or jaw; Y turns; Z rolls (a right arm out = +Z).
"""
from anims2 import anim, pack, rot, pos, scl, m, wave   # noqa: F401


def mx(f, amp, ph=0.0, off=0.0):
    """Only the positive half of a sine (a knee that flexes while the leg swings forward, never the other way)."""
    s = 'math.max(0, math.sin(query.anim_time * %g + %g)) * %g' % (360 * f, ph, amp)
    return '%g + %s' % (off, s) if off else s


def sw(f, amp, ph=0.0, off=0.0):
    return wave(f, amp, ph, off)


# ---------------------------------------------------------------- the mounted Soul Rider

def _gait(f, fa, ha, kf, ph):
    """Four legs of the nightmare: upper swing, knee flex while swinging forward, the hock kicking back, the hoof flicking."""
    lf, rf, lh, rh = ph
    out = {}
    for name, p in (('left_front', lf), ('right_front', rf)):
        out[name + '_leg'] = {'rotation': [sw(f, fa, p), 0, 0]}
        out[name + '_lower'] = {'rotation': [mx(f, kf * 1.3, p - 135), 0, 0]}
    for name, p in (('left_hind', lh), ('right_hind', rh)):
        out[name + '_leg'] = {'rotation': [sw(f, ha, p), 0, 0]}
        out[name + '_lower'] = {'rotation': [mx(f, kf, p - 120), 0, 0]}
        out[name + '_cannon'] = {'rotation': [sw(f, ha * 0.45, p + 100), 0, 0]}
        out[name + '_hoof'] = {'rotation': [mx(f, kf * 0.5, p - 40), 0, 0]}
    return out


def _alive(f=1.0, gust=0.0):
    """What never stops: the mane's fire, the tail's chain lagging link on link, the drapes breathing, the cloak, the plume."""
    return {
        'mane': {'rotation': [sw(f * 1.3, 6, 0, gust * 0.5), sw(f * 0.7, 5, 40), 0], 'scale': [1, sw(f * 2.3, 0.12, 0, 1), 1]},
        'mane2': {'rotation': [sw(f * 1.5, 10, 70, gust * 0.8), sw(f * 0.9, 7, 20), 0], 'scale': [1, sw(f * 2.9, 0.15, 30, 1), 1]},
        'tail': {'rotation': [sw(f * 0.9, 6, 0, gust * 0.6), sw(f * 0.55, 12, 20), 0]},
        'tail2': {'rotation': [sw(f * 0.9, 9, 55, gust * 0.5), sw(f * 0.55, 16, 80), 0]},
        'tail3': {'rotation': [sw(f * 0.9, 12, 110, gust * 0.4), sw(f * 0.55, 20, 140), 0]},
        'drape_l': {'rotation': [sw(f * 0.8, 2.5, 0, gust * 0.4), 0, sw(f * 0.5, 2.0, 30)]},
        'drape_l2': {'rotation': [sw(f * 0.8, 4, 50, gust * 0.6), 0, sw(f * 0.5, 3.0, 80)]},
        'drape_r': {'rotation': [sw(f * 0.8, 2.5, 25, gust * 0.4), 0, sw(f * 0.5, -2.0, 60)]},
        'drape_r2': {'rotation': [sw(f * 0.8, 4, 75, gust * 0.6), 0, sw(f * 0.5, -3.0, 110)]},
        'drape_b': {'rotation': [sw(f * 0.9, 4, 40, gust), 0, sw(f * 0.45, 4, 0)]},
        'cloak': {'rotation': [sw(f * 0.8, 3, 0, gust * 0.5), sw(f * 0.4, 3, 10), sw(f * 0.5, 2, 30)]},
        'cloak2': {'rotation': [sw(f * 0.8, 5, 55, gust * 0.8), sw(f * 0.4, 5, 70), sw(f * 0.5, 3, 80)]},
        'cloak3': {'rotation': [sw(f * 0.8, 8, 110, gust), sw(f * 0.4, 8, 130), sw(f * 0.5, 5, 140)]},
        'plume': {'rotation': [sw(f * 1.1, 5, 0, gust * 0.7), sw(f * 0.6, 4, 40), 0]},
        'plume2': {'rotation': [sw(f * 1.1, 9, 60, gust), sw(f * 0.6, 6, 90), 0]},
        'rider_glaive': {'rotation': [sw(f * 0.7, 1.5, 20, -4), 0, sw(f * 0.45, 1.5)]},
    }


SEAT = {'rider_right_leg': {'rotation': [-72, 16, 8]}, 'rider_left_leg': {'rotation': [-72, -16, -8]}}
HOLD_R, HOLD_L = [-28, -4, 8], [-52, 6, -14]


def _rider(f=1.0, torso=None, head=None, bounce=None):
    """The knight in the saddle: his weight rides the horse's (he lags it), his head stays steadier than his shoulders."""
    return {
        **SEAT,
        'rider_all': {'position': bounce or [0, sw(f * 0.5, 0.35, 120), 0]},
        'rider_torso': {'rotation': torso or [sw(f * 0.5, 1.5, 150, 2), sw(f * 0.25, 2), sw(f * 0.25, 1.5, 60)]},
        'rider_head': {'rotation': head or [sw(f * 0.5, 2, 180, -2), sw(f * 0.2, 7, 40), sw(f * 0.25, 2)]},
        'rider_right_arm': {'rotation': list(HOLD_R)},
        'rider_left_arm': {'rotation': [sw(f * 0.5, 3, 90, HOLD_L[0]), HOLD_L[1], HOLD_L[2]]},
    }


def soul_rider(d):
    A = _alive
    f3 = 1 / 3.0
    idle = anim(3.0, True, {
        **A(f3), **_rider(f3),
        'body': {'rotation': [sw(2 * f3, 1.2, 0, 0), sw(f3, 1.0, 40), sw(f3, 1.4, 120)], 'position': [0, sw(2 * f3, 0.5, 90), 0]},
        'neck': {'rotation': [sw(f3, 3, 70), sw(f3 / 2, 5, 0), 0]},
        'head_parts': {'rotation': [sw(f3, 4, 130, 0), sw(f3 / 2, 9, 40), sw(1 / 4.0, 3)]},
        'jaw': {'rotation': [mx(f3, 5, 200), 0, 0]},
        # a weight shift: one foreleg paws, a hind hoof lifts and settles
        'left_front_leg': {'rotation': [mx(1 / 6.0, -16, 0), 0, 0]},
        'left_front_lower': {'rotation': [mx(1 / 6.0, 20, 0), 0, 0]},
        'right_hind_leg': {'rotation': [mx(1 / 9.0, 8, 160), 0, 0]},
        'right_hind_lower': {'rotation': [mx(1 / 9.0, 14, 160), 0, 0]},
    })
    f = 1 / 1.2
    walk = anim(1.2, True, {
        **A(f, 8), **_rider(f, bounce=[0, sw(2 * f, 0.9, 110), 0]),
        **_gait(f, 22, 20, 30, (0, 180, 270, 90)),
        'body': {'rotation': [sw(2 * f, 2.2, 100), sw(f, 2.5, 10), sw(f, 2.5, 40)], 'position': [0, sw(2 * f, 1.0, 110), 0]},
        'neck': {'rotation': [sw(2 * f, 4, 140), sw(f, 7, 60), 0]},
        'head_parts': {'rotation': [sw(2 * f, 6, 190, 4), sw(f, 6, 100), 0]},
        'jaw': {'rotation': [mx(f, 4, 200), 0, 0]},
    })
    f = 1 / 0.55
    gallop = anim(0.55, True, {
        **A(f * 0.5, 38), **_rider(f, torso=[sw(f, 5, 200, 14), sw(f * 0.5, 3), 0], head=[sw(f, 5, 250, -12), sw(f * 0.5, 4), 0], bounce=[0, sw(f, 2.2, 160), 0]),
        **_gait(f, 42, 40, 55, (0, 30, 175, 205)),
        'body': {'rotation': [sw(f, 7, 105, -3), sw(f * 0.5, 2.5), sw(f * 0.5, 3.5, 30)], 'position': [0, sw(f, 2.6, 190, 0.6), 0]},
        'neck': {'rotation': [sw(f, 7, 150, 8), 0, 0]},
        'head_parts': {'rotation': [sw(f, 9, 210, 8), sw(f * 0.5, 4), 0]},
        'jaw': {'rotation': [mx(f, 16, 230), 0, 0]},
        'cloak': {'rotation': [sw(f, 6, 40, 40), 0, sw(f * 0.5, 3)]},
        'cloak2': {'rotation': [sw(f, 9, 80, 38), 0, sw(f * 0.5, 4, 40)]},
        'cloak3': {'rotation': [sw(f, 14, 130, 34), 0, sw(f * 0.5, 6, 90)]},
        'rider_glaive': {'rotation': [sw(f, 3, 200, 8), 0, 0]},
    })
    f = 1 / 0.5
    charge = anim(0.5, True, {
        **A(f * 0.5, 55), **_rider(f, torso=[sw(f, 3, 200, 36), sw(f * 0.5, 2), 0], head=[sw(f, 4, 250, -30), 0, 0], bounce=[0, sw(f, 1.6, 160, -1), 0]),
        **_gait(f, 48, 46, 62, (0, 25, 170, 195)),
        'body': {'rotation': [sw(f, 6, 105, 7), 0, sw(f * 0.5, 2)], 'position': [0, sw(f, 2.2, 190, 0.2), 0]},
        'neck': {'rotation': [sw(f, 5, 150, 20), 0, 0]},
        'head_parts': {'rotation': [sw(f, 6, 210, 14), 0, 0]},
        'jaw': {'rotation': [24, 0, 0]},
        'rider_right_arm': {'rotation': [-86, -10, 4]}, 'rider_left_arm': {'rotation': [-60, 8, -10]},
        'rider_glaive': {'rotation': [84, 0, 0]},                       # couched like a lance
        'cloak': {'rotation': [sw(f, 6, 40, 52), 0, sw(f * 0.5, 3)]},
        'cloak2': {'rotation': [sw(f, 9, 80, 48), 0, sw(f * 0.5, 4, 40)]},
        'cloak3': {'rotation': [sw(f, 14, 130, 42), 0, sw(f * 0.5, 6, 90)]},
    })
    # the reaping (REAP_AT 22 ticks = 1.1 s): up on its hind legs while the glaive goes back over the shoulder, a held breath, then the
    # whole weight comes down and the blade rings round the horse in a circle
    reap = anim(2.0, False, {
        **A(1.0, 10), **SEAT,
        'body': m(rot((0, [0, 0, 0]), (0.25, [4, 0, 0], 'easeInQuad'), (0.7, [-38, 0, 0], 'easeOutBack'), (1.0, [-41, 0, 0]), (1.12, [9, 0, 0], 'easeInExpo'),
                      (1.4, [-3, 0, 0], 'easeOutBack'), (2.0, [0, 0, 0])),
                  pos((0, [0, 0, 0]), (0.25, [0, -1.4, 0]), (0.7, [0, 2.4, 3], 'easeOutQuad'), (1.0, [0, 3, 3]), (1.12, [0, -2.2, -3], 'easeInExpo'), (1.5, [0, 0, 0]))),
        'neck': rot((0, [0, 0, 0]), (0.25, [-8, 0, 0]), (0.7, [14, 0, 0]), (1.0, [18, 0, 0]), (1.12, [30, 0, 0], 'easeInExpo'), (1.7, [0, 0, 0])),
        'head_parts': rot((0, [0, 0, 0]), (0.25, [10, 0, 0]), (0.7, [-26, 4, 0]), (1.0, [-30, -6, 0]), (1.12, [32, 0, 0], 'easeInExpo'), (1.7, [0, 0, 0])),
        'jaw': rot((0, [0, 0, 0]), (0.6, [38, 0, 0]), (1.0, [42, 0, 0]), (1.12, [4, 0, 0], 'easeInExpo'), (1.6, [0, 0, 0])),
        'left_front_leg': rot((0, [0, 0, 0]), (0.25, [10, 0, 0]), (0.55, [-68, 0, 0], 'easeOutBack'), (0.85, [-44, 0, 0]), (1.0, [-76, 0, 0]), (1.12, [10, 0, 0], 'easeInExpo'), (1.6, [0, 0, 0])),
        'left_front_lower': rot((0, [0, 0, 0]), (0.55, [50, 0, 0]), (1.0, [64, 0, 0]), (1.12, [0, 0, 0]), (1.6, [0, 0, 0])),
        'right_front_leg': rot((0, [0, 0, 0]), (0.3, [14, 0, 0]), (0.62, [-52, 0, 0], 'easeOutBack'), (0.92, [-80, 0, 0]), (1.12, [8, 0, 0], 'easeInExpo'), (1.6, [0, 0, 0])),
        'right_front_lower': rot((0, [0, 0, 0]), (0.62, [58, 0, 0]), (1.0, [46, 0, 0]), (1.12, [0, 0, 0]), (1.6, [0, 0, 0])),
        'left_hind_leg': rot((0, [0, 0, 0]), (0.25, [-6, 0, 0]), (0.7, [30, 0, 0], 'easeOutBack'), (1.12, [-8, 0, 0], 'easeInExpo'), (1.6, [0, 0, 0])),
        'right_hind_leg': rot((0, [0, 0, 0]), (0.25, [-6, 0, 0]), (0.7, [26, 0, 0], 'easeOutBack'), (1.12, [-6, 0, 0], 'easeInExpo'), (1.6, [0, 0, 0])),
        'tail': rot((0, [0, 0, 0]), (0.7, [-30, 0, 0]), (1.12, [30, 0, 0]), (2.0, [0, 0, 0])),
        'tail2': rot((0, [0, 0, 0]), (0.8, [-30, 0, 0]), (1.22, [34, 0, 0]), (2.0, [0, 0, 0])),
        'rider_all': pos((0, [0, 0, 0]), (0.7, [0, 0.4, 2.2]), (1.12, [0, -0.6, -2], 'easeInExpo'), (1.6, [0, 0, 0])),
        'rider_torso': rot((0, [0, 0, 0]), (0.25, [8, 24, 0]), (0.7, [26, 52, 0], 'easeOutBack'), (1.0, [32, 62, 0]), (1.12, [-14, -88, 0], 'easeInExpo'), (1.5, [-6, -70, 0]), (2.0, [0, 0, 0])),
        'rider_head': rot((0, [0, 0, 0]), (0.7, [-24, -40, 0]), (1.0, [-26, -50, 0]), (1.12, [14, 60, 0], 'easeInExpo'), (1.7, [0, 0, 0])),
        'rider_right_arm': rot((0, HOLD_R), (0.25, [-60, 10, 20]), (0.7, [-176, 20, 30], 'easeOutBack'), (1.0, [-182, 20, 34]), (1.12, [-62, -60, -10], 'easeInExpo'),
                               (1.5, [-60, -66, -10]), (2.0, HOLD_R)),
        'rider_glaive': rot((0, [0, 0, 0]), (0.7, [-20, 0, 0]), (1.0, [-24, 0, 0]), (1.12, [92, 0, 0], 'easeInExpo'), (1.6, [90, 0, 0]), (2.0, [0, 0, 0])),
        'rider_left_arm': rot((0, HOLD_L), (0.7, [-70, 0, -50]), (1.12, [-20, 0, -30]), (2.0, HOLD_L)),
        'cloak': rot((0, [0, 0, 0]), (0.7, [-30, 0, 0]), (1.12, [60, 0, 0], 'easeInExpo'), (1.6, [10, 0, 0]), (2.0, [0, 0, 0])),
        'cloak2': rot((0, [0, 0, 0]), (0.8, [-24, 0, 0]), (1.22, [70, 0, 0]), (1.8, [8, 0, 0]), (2.0, [0, 0, 0])),
        'cloak3': rot((0, [0, 0, 0]), (0.9, [-20, 0, 0]), (1.32, [84, 0, 0]), (1.9, [10, 0, 0]), (2.0, [0, 0, 0])),
    })
    # the lunge (THRUST_AT 11 ticks = 0.55 s): the haft drawn back to the hip, the horse coils, then the whole mount surges and the blade runs out
    thrust = anim(1.3, False, {
        **A(1.0, 10), **SEAT,
        'body': m(rot((0, [0, 0, 0]), (0.45, [-10, 0, -4], 'easeOutQuad'), (0.55, [12, 0, 2], 'easeInExpo'), (0.8, [4, 0, 0]), (1.3, [0, 0, 0])),
                  pos((0, [0, 0, 0]), (0.45, [0, 0.4, 3.5], 'easeOutQuad'), (0.55, [0, -0.8, -6], 'easeInExpo'), (0.85, [0, 0, -4]), (1.3, [0, 0, 0]))),
        'neck': rot((0, [0, 0, 0]), (0.45, [-14, 0, 0]), (0.55, [18, 0, 0], 'easeInExpo'), (1.3, [0, 0, 0])),
        'head_parts': rot((0, [0, 0, 0]), (0.45, [-20, 0, 0]), (0.55, [22, 0, 0], 'easeInExpo'), (1.3, [0, 0, 0])),
        'jaw': rot((0, [0, 0, 0]), (0.45, [30, 0, 0]), (0.55, [4, 0, 0], 'easeInExpo'), (1.2, [0, 0, 0])),
        'left_front_leg': rot((0, [0, 0, 0]), (0.45, [24, 0, 0]), (0.55, [-46, 0, 0], 'easeInExpo'), (0.9, [-12, 0, 0]), (1.3, [0, 0, 0])),
        'right_front_leg': rot((0, [0, 0, 0]), (0.45, [-20, 0, 0]), (0.55, [-30, 0, 0], 'easeInExpo'), (0.9, [-6, 0, 0]), (1.3, [0, 0, 0])),
        'left_hind_leg': rot((0, [0, 0, 0]), (0.45, [12, 0, 0]), (0.55, [34, 0, 0], 'easeInExpo'), (1.0, [0, 0, 0])),
        'right_hind_leg': rot((0, [0, 0, 0]), (0.45, [10, 0, 0]), (0.55, [30, 0, 0], 'easeInExpo'), (1.0, [0, 0, 0])),
        'rider_all': pos((0, [0, 0, 0]), (0.45, [0, 0, 1.8]), (0.55, [0, -0.4, -4.4], 'easeInExpo'), (1.3, [0, 0, 0])),
        'rider_torso': rot((0, [0, 0, 0]), (0.45, [-8, 38, 0], 'easeOutQuad'), (0.55, [42, -22, 0], 'easeInExpo'), (0.85, [34, -14, 0]), (1.3, [0, 0, 0])),
        'rider_head': rot((0, [0, 0, 0]), (0.45, [-6, 24, 0]), (0.55, [-24, -14, 0]), (1.3, [0, 0, 0])),
        'rider_right_arm': rot((0, HOLD_R), (0.45, [-40, 20, 24], 'easeOutQuad'), (0.55, [-96, -8, 2], 'easeInExpo'), (0.9, [-92, -6, 2]), (1.3, HOLD_R)),
        'rider_glaive': rot((0, [0, 0, 0]), (0.45, [58, 0, 0]), (0.55, [82, 0, 0], 'easeInExpo'), (0.9, [82, 0, 0]), (1.3, [0, 0, 0])),
        'rider_left_arm': rot((0, HOLD_L), (0.55, [-90, 12, -10]), (1.3, HOLD_L)),
        'cloak': rot((0, [0, 0, 0]), (0.45, [-14, 0, 0]), (0.55, [48, 0, 0], 'easeInExpo'), (1.3, [0, 0, 0])),
        'cloak3': rot((0, [0, 0, 0]), (0.5, [-12, 0, 0]), (0.65, [70, 0, 0]), (1.3, [0, 0, 0])),
    })
    # the drinking (loop, held while it channels): it plants itself and rears its forequarters, head back, the cloak opening like wings,
    # the rider on his feet in the stirrups with both arms flung wide. Nothing about it is still: it shudders as it feeds.
    h8 = 1 / 0.8
    siphon = anim(1.6, True, {
        **A(1.6, 20), **SEAT,
        'body': {'rotation': [sw(h8, 1.5, 0, -16), sw(1 / 1.6, 2), sw(h8, 1.2, 70)], 'position': [0, sw(h8, 0.5, 40, 1.2), 0], 'scale': [sw(1 / 0.4, 0.012, 0, 1), sw(1 / 0.4, 0.012, 0, 1), 1]},
        'neck': {'rotation': [sw(h8, 3, 20, 10), sw(1 / 1.6, 5, 0), 0]},
        'head_parts': {'rotation': [sw(h8, 4, 90, -44), sw(1 / 1.6, 12, 40), sw(1 / 0.5, 2.5)]},
        'jaw': {'rotation': [sw(1 / 0.4, 5, 0, 46), 0, 0]},
        'left_front_leg': {'rotation': [sw(h8, 6, 0, -34), 0, 3]}, 'left_front_lower': {'rotation': [sw(h8, 5, 60, 34), 0, 0]},
        'right_front_leg': {'rotation': [sw(h8, 6, 120, -40), 0, -3]}, 'right_front_lower': {'rotation': [sw(h8, 5, 180, 38), 0, 0]},
        'left_hind_leg': {'rotation': [6, 0, 0]}, 'right_hind_leg': {'rotation': [6, 0, 0]},
        'mane': {'rotation': [sw(1 / 0.4, 6, 0, -14), sw(h8, 6), 0], 'scale': [1.15, sw(1 / 0.4, 0.2, 0, 1.4), 1.15]},
        'mane2': {'rotation': [sw(1 / 0.4, 10, 60, -20), sw(h8, 10, 30), 0], 'scale': [1.2, sw(1 / 0.35, 0.25, 30, 1.5), 1.2]},
        'drape_l': {'rotation': [0, 0, sw(h8, 3, 0, 22)]}, 'drape_l2': {'rotation': [sw(h8, 4, 60), 0, sw(h8, 5, 40, 26)]},
        'drape_r': {'rotation': [0, 0, sw(h8, -3, 30, -22)]}, 'drape_r2': {'rotation': [sw(h8, 4, 90), 0, sw(h8, -5, 70, -26)]},
        'rider_all': {'position': [0, sw(h8, 0.4, 120, 3.4), -1.2]},
        'rider_torso': {'rotation': [sw(h8, 2, 200, -22), sw(1 / 1.6, 4), 0]},
        'rider_head': {'rotation': [sw(h8, 3, 250, -26), sw(1 / 1.6, 8, 50), 0]},
        'rider_right_arm': {'rotation': [sw(h8, 5, 0, -40), 0, sw(h8, 6, 30, 72)]},
        'rider_left_arm': {'rotation': [sw(h8, 5, 90, -40), 0, sw(h8, 6, 120, -72)]},
        'rider_glaive': {'rotation': [sw(h8, 4, 10, -4), 0, sw(1 / 1.6, 3)]},
        'cloak': {'rotation': [sw(h8, 4, 0, -22), 0, sw(h8, 4, 20, 36)]},
        'cloak2': {'rotation': [sw(h8, 6, 50, -20), 0, sw(h8, 6, 70, 54)]},
        'cloak3': {'rotation': [sw(h8, 9, 110, -10), 0, sw(h8, 9, 130, 68)]},
    })
    # struck down out of its charge or its drinking (STAGGER 48 ticks): the forelegs buckle, the head drops, the rider lurches over the
    # horse's neck and hauls himself back; the cloak sags. It is open to everything now.
    stagger = anim(2.4, False, {
        **A(1.0, 4), **SEAT,
        'body': m(rot((0, [0, 0, 0]), (0.2, [-6, 0, 3], 'easeOutExpo'), (0.55, [18, 0, 3]), (1.6, [14, 0, 1]), (2.1, [-3, 0, 0], 'easeOutBack'), (2.4, [0, 0, 0])),
                  pos((0, [0, 0, 0]), (0.2, [0, 1.2, 3], 'easeOutExpo'), (0.55, [0, -4.5, -1]), (1.6, [0, -3.6, 0]), (2.1, [0, 0.4, 0]), (2.4, [0, 0, 0]))),
        'neck': rot((0, [0, 0, 0]), (0.2, [-14, 0, 0]), (0.6, [30, 0, 0]), (1.6, [24, 0, 0]), (2.2, [-4, 0, 0]), (2.4, [0, 0, 0])),
        'head_parts': rot((0, [0, 0, 0]), (0.2, [-34, 0, 8]), (0.6, [34, 0, -6]), (1.6, [30, 0, -4]), (2.2, [-6, 0, 0]), (2.4, [0, 0, 0])),
        'jaw': rot((0, [0, 0, 0]), (0.2, [44, 0, 0]), (0.7, [14, 0, 0]), (2.4, [0, 0, 0])),
        'left_front_leg': rot((0, [0, 0, 0]), (0.25, [-30, 0, 0]), (0.55, [18, 0, 0]), (1.6, [14, 0, 0]), (2.2, [-4, 0, 0]), (2.4, [0, 0, 0])),
        'left_front_lower': rot((0, [0, 0, 0]), (0.55, [-40, 0, 0]), (1.6, [-34, 0, 0]), (2.4, [0, 0, 0])),
        'right_front_leg': rot((0, [0, 0, 0]), (0.25, [-14, 0, 0]), (0.6, [22, 0, 0]), (1.6, [18, 0, 0]), (2.2, [-4, 0, 0]), (2.4, [0, 0, 0])),
        'right_front_lower': rot((0, [0, 0, 0]), (0.6, [-48, 0, 0]), (1.6, [-40, 0, 0]), (2.4, [0, 0, 0])),
        'rider_all': pos((0, [0, 0, 0]), (0.25, [0, 0.4, 2], 'easeOutExpo'), (0.6, [0, -1, -2.4]), (1.6, [0, -0.8, -2]), (2.2, [0, 0, 0])),
        'rider_torso': rot((0, [0, 0, 0]), (0.2, [-18, 0, 4]), (0.6, [42, 10, 0]), (1.6, [34, 6, 0]), (2.2, [-6, 0, 0], 'easeOutBack'), (2.4, [0, 0, 0])),
        'rider_head': rot((0, [0, 0, 0]), (0.2, [-20, 0, 0]), (0.6, [18, 0, 0]), (1.6, [10, 0, 0]), (2.4, [0, 0, 0])),
        'rider_right_arm': rot((0, HOLD_R), (0.2, [-80, 0, 40]), (0.6, [-12, 0, 20]), (1.6, [-10, 0, 20]), (2.4, HOLD_R)),
        'rider_glaive': rot((0, [0, 0, 0]), (0.2, [40, 0, 0]), (0.6, [10, 0, 0]), (2.4, [0, 0, 0])),
        'rider_left_arm': rot((0, HOLD_L), (0.6, [-30, 0, -30]), (2.4, HOLD_L)),
        'cloak': rot((0, [0, 0, 0]), (0.2, [-20, 0, 0]), (0.6, [30, 0, 0]), (2.4, [0, 0, 0])),
        'cloak3': rot((0, [0, 0, 0]), (0.3, [-20, 0, 0]), (0.8, [50, 0, 0]), (2.4, [0, 0, 0])),
    })
    # the roar (ROAR_AT 14 ticks): rears to its full height, forelegs pawing the air, the jaw wide and the whole body shaking with the cry
    roar = anim(2.4, False, {
        **A(1.0, 20), **SEAT,
        'body': m(rot((0, [0, 0, 0]), (0.3, [6, 0, 0]), (0.75, [-44, 0, 0], 'easeOutBack'), (1.7, [-46, 0, 0]), (2.1, [4, 0, 0], 'easeInQuad'), (2.4, [0, 0, 0])),
                  pos((0, [0, 0, 0]), (0.75, [0, 3.4, 4], 'easeOutQuad'), (1.7, [0, 3.2, 4]), (2.1, [0, -1.8, -2]), (2.4, [0, 0, 0]))),
        'neck': rot((0, [0, 0, 0]), (0.75, [24, 0, 0]), (1.7, [22, 0, 0]), (2.2, [0, 0, 0])),
        'head_parts': rot((0, [0, 0, 0]), (0.75, [-44, 0, 0], 'easeOutBack'), (1.7, [-42, 0, 0]), (2.2, [0, 0, 0])),
        'jaw': rot((0, [0, 0, 0]), (0.7, [56, 0, 0], 'easeOutBack'), (1.8, [56, 0, 0]), (2.2, [0, 0, 0])),
        'left_front_leg': rot((0, [0, 0, 0]), (0.75, [-70, 0, 0], 'easeOutBack'), (1.0, [-48, 0, 0]), (1.25, [-76, 0, 0]), (1.55, [-50, 0, 0]), (1.8, [-70, 0, 0]), (2.1, [10, 0, 0]), (2.4, [0, 0, 0])),
        'right_front_leg': rot((0, [0, 0, 0]), (0.8, [-50, 0, 0], 'easeOutBack'), (1.1, [-78, 0, 0]), (1.4, [-48, 0, 0]), (1.7, [-76, 0, 0]), (2.1, [10, 0, 0]), (2.4, [0, 0, 0])),
        'left_front_lower': rot((0, [0, 0, 0]), (0.75, [58, 0, 0]), (1.7, [60, 0, 0]), (2.1, [0, 0, 0])),
        'right_front_lower': rot((0, [0, 0, 0]), (0.8, [62, 0, 0]), (1.7, [56, 0, 0]), (2.1, [0, 0, 0])),
        'left_hind_leg': rot((0, [0, 0, 0]), (0.75, [34, 0, 0]), (2.1, [34, 0, 0]), (2.4, [0, 0, 0])),
        'right_hind_leg': rot((0, [0, 0, 0]), (0.75, [30, 0, 0]), (2.1, [30, 0, 0]), (2.4, [0, 0, 0])),
        'mane': {'scale': [1, wave(4, 0.3, 0, 1.6), 1]},
        'rider_all': pos((0, [0, 0, 0]), (0.75, [0, 0.5, 3]), (1.7, [0, 0.5, 3]), (2.1, [0, -0.5, -1.5]), (2.4, [0, 0, 0])),
        'rider_torso': rot((0, [0, 0, 0]), (0.75, [30, 0, 0]), (1.7, [30, 0, 0]), (2.2, [0, 0, 0])),
        'rider_right_arm': rot((0, HOLD_R), (0.8, [-170, 10, 14], 'easeOutBack'), (1.8, [-174, 10, 14]), (2.3, HOLD_R)),
        'rider_glaive': rot((0, [0, 0, 0]), (0.8, [-8, 0, 0]), (2.3, [0, 0, 0])),
        'rider_left_arm': rot((0, HOLD_L), (0.8, [-120, 0, -34]), (1.8, [-124, 0, -34]), (2.3, HOLD_L)),
        'rider_head': rot((0, [0, 0, 0]), (0.8, [-30, 0, 0]), (1.8, [-30, 0, 0]), (2.3, [0, 0, 0])),
        'cloak': rot((0, [0, 0, 0]), (0.75, [-34, 0, 0]), (1.7, [-30, 0, 0]), (2.2, [8, 0, 0]), (2.4, [0, 0, 0])),
    })
    # felled (DEATH_TICKS 44): the legs go from under it, it comes down on its chest and rolls onto its side; the knight is thrown over its
    # neck (the foot knight takes over at that moment, server-side), the cloak settling over the dead horse
    death = anim(2.2, 'hold', {
        **SEAT,
        'body': m(rot((0, [0, 0, 0]), (0.25, [-10, 0, 0], 'easeOutExpo'), (0.8, [16, 0, 0]), (1.3, [12, 0, 62], 'easeInQuad'), (1.7, [8, 0, 90], 'easeOutBounce'), (2.2, [6, 0, 92])),
                  pos((0, [0, 0, 0]), (0.25, [0, 1.5, 2]), (0.8, [0, -9, -1]), (1.3, [0, -14, 0], 'easeInQuad'), (1.7, [0, -26, 0], 'easeOutBounce'), (2.2, [0, -26, 0]))),
        'neck': rot((0, [0, 0, 0]), (0.25, [-18, 0, 0]), (0.8, [24, 0, 0]), (1.7, [34, 0, 14]), (2.2, [36, 0, 16])),
        'head_parts': rot((0, [0, 0, 0]), (0.25, [-30, 0, 0]), (0.9, [30, 0, 0]), (1.7, [34, 0, -10]), (2.2, [34, 0, -12])),
        'jaw': rot((0, [0, 0, 0]), (0.25, [52, 0, 0]), (1.0, [34, 0, 0]), (2.2, [24, 0, 0])),
        'left_front_leg': rot((0, [0, 0, 0]), (0.25, [-50, 0, 0]), (0.8, [28, 0, 0]), (1.7, [-30, 0, 20]), (2.2, [-34, 0, 22])),
        'left_front_lower': rot((0, [0, 0, 0]), (0.8, [-60, 0, 0]), (2.2, [-50, 0, 0])),
        'right_front_leg': rot((0, [0, 0, 0]), (0.3, [-30, 0, 0]), (0.9, [34, 0, 0]), (1.7, [-70, 0, -16]), (2.2, [-76, 0, -18])),
        'right_front_lower': rot((0, [0, 0, 0]), (0.9, [-66, 0, 0]), (2.2, [-60, 0, 0])),
        'left_hind_leg': rot((0, [0, 0, 0]), (0.3, [20, 0, 0]), (1.0, [-20, 0, 0]), (1.7, [-30, 0, 14]), (2.2, [-32, 0, 16])),
        'right_hind_leg': rot((0, [0, 0, 0]), (0.3, [16, 0, 0]), (1.0, [-14, 0, 0]), (1.7, [-22, 0, -12]), (2.2, [-24, 0, -14])),
        'mane': scl((0, [1, 1, 1]), (1.0, [1, 0.8, 1]), (2.2, [1, 0.05, 1])), 'mane2': scl((0, [1, 1, 1]), (2.2, [1, 0.05, 1])),
        'tail': rot((0, [0, 0, 0]), (0.8, [-24, 0, 0]), (1.7, [-10, 0, 40])),
        'rider_all': m(pos((0, [0, 0, 0]), (0.25, [0, 1.2, 1.4]), (0.7, [0, 6, -9], 'easeOutQuad'), (1.2, [0, -3, -24], 'easeInQuad'), (1.5, [0, -10, -26], 'easeOutBounce'), (2.2, [0, -10, -26])),
                       rot((0, [0, 0, 0]), (0.7, [-24, 0, 0]), (1.2, [60, 0, 10]), (1.5, [80, 0, 10]), (2.2, [84, 0, 12]))),
        'rider_right_arm': rot((0, HOLD_R), (0.4, [-150, 0, 30]), (1.4, [-30, 0, 40]), (2.2, [-24, 0, 44])),
        'rider_left_arm': rot((0, HOLD_L), (0.4, [-130, 0, -30]), (1.4, [-20, 0, -40])),
        'rider_glaive': rot((0, [0, 0, 0]), (0.5, [40, 0, 0]), (2.2, [80, 10, 20])),
        'cloak': rot((0, [0, 0, 0]), (0.4, [-30, 0, 0]), (1.6, [40, 0, 0])), 'cloak3': rot((0, [0, 0, 0]), (0.6, [-20, 0, 0]), (1.8, [52, 0, 0])),
        'drape_l': rot((0, [0, 0, 0]), (1.7, [0, 0, 20])), 'drape_r': rot((0, [0, 0, 0]), (1.7, [0, 0, -20])),
    })
    # up out of the ground (RISE_TICKS 48): the horns break the soil first, then it hauls its shoulders clear and rears free of the earth
    rise_ = anim(2.4, False, {
        **A(1.0, 10), **SEAT,
        'body': m(pos((0, [0, -52, 0]), (0.9, [0, -36, 0], 'easeOutQuad'), (1.7, [0, -10, 0]), (2.1, [0, 2, 0], 'easeOutBack'), (2.4, [0, 0, 0])),
                  rot((0, [-34, 0, 0]), (1.0, [-30, 0, 0]), (1.7, [-24, 0, 0]), (2.1, [-6, 0, 0]), (2.4, [0, 0, 0], 'easeOutBounce'))),
        'neck': rot((0, [20, 0, 0]), (1.0, [14, 0, 0]), (1.8, [-6, 0, 0]), (2.4, [0, 0, 0])),
        'head_parts': rot((0, [-30, 0, 0]), (1.0, [-34, 0, 0]), (1.8, [-8, 0, 0]), (2.4, [0, 0, 0])),
        'jaw': rot((0, [0, 0, 0]), (1.5, [50, 0, 0]), (2.0, [50, 0, 0]), (2.4, [0, 0, 0])),
        'left_front_leg': rot((0, [-120, 0, 0]), (0.9, [-90, 0, 0]), (1.5, [-120, 0, 0]), (2.0, [-50, 0, 0]), (2.4, [0, 0, 0])),
        'right_front_leg': rot((0, [-100, 0, 0]), (1.0, [-120, 0, 0]), (1.6, [-80, 0, 0]), (2.1, [-40, 0, 0]), (2.4, [0, 0, 0])),
        'rider_torso': rot((0, [24, 0, 0]), (2.0, [-12, 0, 0]), (2.4, [0, 0, 0])),
        'rider_right_arm': rot((0, [-160, 10, 20]), (1.8, [-150, 10, 20]), (2.4, HOLD_R)),
    })
    # the brand (BRAND 120 ticks on the server, this is the cast): up in the stirrups, the horse's head thrown high, and the glaive couched
    # out at whoever it names; held a long breath, then drawn back
    brand = anim(1.6, False, {
        **A(1.0, 14), **SEAT,
        'body': rot((0, [0, 0, 0]), (0.4, [-14, 0, 0], 'easeOutQuad'), (1.2, [-14, 0, 0]), (1.6, [0, 0, 0])),
        'neck': rot((0, [0, 0, 0]), (0.4, [12, 0, 0]), (1.2, [12, 0, 0]), (1.6, [0, 0, 0])),
        'head_parts': rot((0, [0, 0, 0]), (0.4, [-26, 0, 0]), (1.2, [-26, 0, 0]), (1.6, [0, 0, 0])),
        'jaw': rot((0, [0, 0, 0]), (0.4, [34, 0, 0]), (1.2, [34, 0, 0]), (1.6, [0, 0, 0])),
        'left_front_leg': rot((0, [0, 0, 0]), (0.4, [-44, 0, 0], 'easeOutBack'), (1.2, [-40, 0, 0]), (1.6, [0, 0, 0])),
        'left_front_lower': rot((0, [0, 0, 0]), (0.4, [52, 0, 0]), (1.2, [52, 0, 0]), (1.6, [0, 0, 0])),
        'right_front_leg': rot((0, [0, 0, 0]), (0.45, [-36, 0, 0], 'easeOutBack'), (1.2, [-34, 0, 0]), (1.6, [0, 0, 0])),
        'right_front_lower': rot((0, [0, 0, 0]), (0.45, [48, 0, 0]), (1.2, [48, 0, 0]), (1.6, [0, 0, 0])),
        'rider_all': pos((0, [0, 0, 0]), (0.4, [0, 1.6, 1.4]), (1.2, [0, 1.6, 1.4]), (1.6, [0, 0, 0])),
        'rider_torso': rot((0, [0, 0, 0]), (0.4, [10, 0, 0]), (0.65, [24, -10, 0], 'easeOutBack'), (1.2, [24, -10, 0]), (1.6, [0, 0, 0])),
        'rider_head': rot((0, [0, 0, 0]), (0.65, [-22, 8, 0]), (1.2, [-22, 8, 0]), (1.6, [0, 0, 0])),
        'rider_right_arm': rot((0, HOLD_R), (0.4, [-60, 10, 24], 'easeOutQuad'), (0.65, [-102, -4, 2], 'easeOutBack'), (1.2, [-102, -4, 2]), (1.6, HOLD_R)),
        'rider_glaive': rot((0, [0, 0, 0]), (0.65, [84, 0, 0], 'easeOutBack'), (1.2, [84, 0, 0]), (1.6, [0, 0, 0])),
        'rider_left_arm': rot((0, HOLD_L), (0.6, [-92, 12, -10]), (1.2, [-92, 12, -10]), (1.6, HOLD_L)),
        'cloak': rot((0, [0, 0, 0]), (0.4, [-16, 0, 0]), (1.2, [-16, 0, 0]), (1.6, [0, 0, 0])),
        'cloak3': rot((0, [0, 0, 0]), (0.5, [-20, 0, 0]), (1.2, [-20, 0, 0]), (1.6, [0, 0, 0])),
    })
    # the stomp (STOMP_WIND 12 ticks = 0.6 s to the slam): a short rear, the glaive raised, and the whole weight down on one blow that
    # opens the well; it holds there, hooves planted, as the ground drinks
    stomp = anim(1.8, False, {
        **A(1.0, 12), **SEAT,
        'body': m(rot((0, [0, 0, 0]), (0.2, [4, 0, 0]), (0.45, [-30, 0, 0], 'easeOutBack'), (0.58, [-31, 0, 0]), (0.64, [10, 0, 0], 'easeInExpo'), (0.9, [-2, 0, 0], 'easeOutBack'), (1.8, [0, 0, 0])),
                  pos((0, [0, 0, 0]), (0.2, [0, -1, 0]), (0.45, [0, 2, 2.4], 'easeOutQuad'), (0.64, [0, -2.4, -2.4], 'easeInExpo'), (0.9, [0, 0, 0]))),
        'neck': rot((0, [0, 0, 0]), (0.45, [16, 0, 0]), (0.64, [26, 0, 0], 'easeInExpo'), (1.2, [4, 0, 0]), (1.8, [0, 0, 0])),
        'head_parts': rot((0, [0, 0, 0]), (0.45, [-30, 0, 0]), (0.64, [28, 0, 0], 'easeInExpo'), (1.2, [4, 0, 0]), (1.8, [0, 0, 0])),
        'jaw': rot((0, [0, 0, 0]), (0.45, [40, 0, 0]), (0.64, [2, 0, 0], 'easeInExpo'), (1.8, [0, 0, 0])),
        'left_front_leg': rot((0, [0, 0, 0]), (0.45, [-62, 0, 0], 'easeOutBack'), (0.64, [14, 0, 0], 'easeInExpo'), (1.2, [4, 0, 0]), (1.8, [0, 0, 0])),
        'left_front_lower': rot((0, [0, 0, 0]), (0.45, [54, 0, 0]), (0.64, [0, 0, 0], 'easeInExpo'), (1.8, [0, 0, 0])),
        'right_front_leg': rot((0, [0, 0, 0]), (0.5, [-54, 0, 0], 'easeOutBack'), (0.66, [12, 0, 0], 'easeInExpo'), (1.2, [4, 0, 0]), (1.8, [0, 0, 0])),
        'right_front_lower': rot((0, [0, 0, 0]), (0.5, [50, 0, 0]), (0.66, [0, 0, 0], 'easeInExpo'), (1.8, [0, 0, 0])),
        'left_hind_leg': rot((0, [0, 0, 0]), (0.45, [24, 0, 0]), (0.64, [-6, 0, 0], 'easeInExpo'), (1.8, [0, 0, 0])),
        'right_hind_leg': rot((0, [0, 0, 0]), (0.45, [22, 0, 0]), (0.64, [-6, 0, 0], 'easeInExpo'), (1.8, [0, 0, 0])),
        'rider_all': pos((0, [0, 0, 0]), (0.45, [0, 0.4, 2]), (0.64, [0, -0.6, -2], 'easeInExpo'), (1.2, [0, 0, 0])),
        'rider_torso': rot((0, [0, 0, 0]), (0.45, [-14, 20, 0]), (0.64, [30, -8, 0], 'easeInExpo'), (1.2, [4, 0, 0]), (1.8, [0, 0, 0])),
        'rider_right_arm': rot((0, HOLD_R), (0.45, [-170, 14, 24], 'easeOutBack'), (0.64, [-40, -10, 6], 'easeInExpo'), (1.3, [-44, -10, 6]), (1.8, HOLD_R)),
        'rider_glaive': rot((0, [0, 0, 0]), (0.45, [-14, 0, 0]), (0.64, [96, 0, 0], 'easeInExpo'), (1.3, [96, 0, 0]), (1.8, [0, 0, 0])),
        'rider_left_arm': rot((0, HOLD_L), (0.45, [-90, 0, -30]), (0.64, [-30, 0, -20]), (1.8, HOLD_L)),
        'cloak': rot((0, [0, 0, 0]), (0.45, [-26, 0, 0]), (0.64, [50, 0, 0], 'easeInExpo'), (1.3, [6, 0, 0]), (1.8, [0, 0, 0])),
        'cloak3': rot((0, [0, 0, 0]), (0.55, [-22, 0, 0]), (0.78, [74, 0, 0]), (1.5, [8, 0, 0]), (1.8, [0, 0, 0])),
    })
    return pack(d.ident, {'idle': idle, 'walk': walk, 'gallop': gallop, 'charge': charge, 'reap': reap, 'thrust': thrust, 'siphon': siphon,
                          'stagger': stagger, 'roar': roar, 'death': death, 'rise': rise_, 'attack': thrust, 'brand': brand, 'stomp': stomp})


from anims_knight import rider_knight  # noqa: E402,F401
