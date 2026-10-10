"""The Soul Rider on foot (see rider.py): a huge knight with a chained flail, a cloak that pours behind him and a plume that streams.

Same rules as anims_rider: layered, lagging sines for everything that lives, anticipation / overshoot / settle for everything that
strikes. Server timings (geckolib.host.RiderKnight): SWEEP_AT 24 ticks (1.2 s), SMASH_AT 22 (1.1 s), HOOK_AT 14 (0.7 s), RIPOSTE_AT 7 (0.35 s).
The flail's haft is in the fist with the chain trailing from its foot, so with the arm raised the chain points up: droop() folds
it back under gravity, and a straight chain (links 0) is the arm's own line.
"""
from anims2 import anim, pack, rot, pos, scl, m, wave   # noqa: F401
from anims_rider import mx, sw


def chain(x=0.0, z=0.0, lag=None):
    """Chain links rotated together (x split over the four links, heavier near the ball)."""
    w = (0.2, 0.25, 0.25, 0.3)
    return {'chain%d' % (i + 1): {'rotation': [x * w[i], 0, z * w[i]]} for i in range(4)}


def droop(total):
    """The chain hanging back down after the arm has carried its root up: the links fold the other way."""
    return chain(total)


def swing(f, amp, base=0.0):
    """A chain pendulum: links lag the haft and each other."""
    return {'chain%d' % (i + 1): {'rotation': [sw(f, amp * (0.6 + i * 0.35), 30 * i, base / 4), 0, sw(f * 0.5, amp * 0.5, 50 * i)]} for i in range(4)}


def _alive(f=1.0, gust=0.0):
    return {
        'cloak': {'rotation': [sw(f * 0.8, 3, 0, 4 + gust * 0.5), sw(f * 0.4, 3, 10), sw(f * 0.5, 2, 30)]},
        'cloak2': {'rotation': [sw(f * 0.8, 5, 55, 4 + gust * 0.8), sw(f * 0.4, 5, 70), sw(f * 0.5, 3, 80)]},
        'cloak3': {'rotation': [sw(f * 0.8, 8, 110, 4 + gust), sw(f * 0.4, 8, 130), sw(f * 0.5, 5, 140)]},
        'tabard': {'rotation': [sw(f * 0.9, 4, 20, gust * 0.4), 0, sw(f * 0.5, 2)]},
        'tabard_b': {'rotation': [sw(f * 0.9, 5, 70, gust * 0.5), 0, sw(f * 0.5, 3, 50)]},
        'plume': {'rotation': [sw(f * 1.1, 5, 0, gust * 0.7), sw(f * 0.6, 4, 40), 0]},
        'plume2': {'rotation': [sw(f * 1.1, 9, 60, gust), sw(f * 0.6, 6, 90), 0]},
    }


def rider_knight(d):
    A = _alive
    f3 = 1 / 3.2
    idle = anim(3.2, True, {
        **A(f3), **swing(f3 * 1.2, 4, 0),
        'all': {'position': [sw(f3, 0.5, 0), sw(2 * f3, 0.35, 100), 0], 'rotation': [0, sw(f3 / 2, 2.5), 0]},
        'torso': {'rotation': [sw(2 * f3, 1.4, 130, 5), sw(f3, 3, 20), sw(f3, 2.2, 90)]},
        'head': {'rotation': [sw(2 * f3, 1.6, 200, 3), sw(f3 / 2, 14, 60), sw(f3, 1.5, 40)]},
        'right_arm': {'rotation': [sw(2 * f3, 2.0, 60, -4), 0, sw(f3, 2, 20, 8)]},
        'left_arm': {'rotation': [sw(2 * f3, 2.5, 140, 2), 0, sw(f3, 2, 90, -7)]},
        'flail': {'rotation': [sw(f3, 3, 0), 0, sw(f3, 2, 70)]},
        'right_leg': {'rotation': [-4, 0, 3]}, 'left_leg': {'rotation': [5, 0, -3]},
    })
    f = 1 / 1.1
    walk = anim(1.1, True, {
        **A(f, 14), **swing(f, 14, 0),
        'all': {'position': [sw(f, 0.7, 0), sw(2 * f, 1.1, 100), 0], 'rotation': [sw(2 * f, 1.5, 80), sw(f, 4), sw(f, 2.5, 30)]},
        'right_leg': {'rotation': [sw(f, 36, 0), 0, 2]}, 'left_leg': {'rotation': [sw(f, 36, 180), 0, -2]},
        'torso': {'rotation': [sw(2 * f, 2, 120, 9), sw(f, 9, 190), sw(f, 3, 60)]},
        'head': {'rotation': [sw(2 * f, 3, 200, -4), sw(f, 8, 20), 0]},
        'right_arm': {'rotation': [sw(f, 14, 180, -6), 0, 9]},
        'left_arm': {'rotation': [sw(f, 28, 0), 0, -8]},
        'flail': {'rotation': [sw(f, 10, 200), 0, 0]},
        'front_skirt': {'rotation': [sw(f, 14, 20), 0, 0]}, 'back_skirt': {'rotation': [sw(f, 10, 200), 0, 0]},
    })

    # the whirl (SWEEP_AT 24 ticks = 1.2 s): he coils to the right, drops, and the whole body goes round once with the chain at full
    # stretch; the cloak flies out behind him and he comes out of it low, dragging
    sweep = anim(2.1, False, {
        **A(1.0, 20),
        'all': m(rot((0, [0, 0, 0]), (0.5, [0, 28, 0], 'easeOutQuad'), (1.1, [-3, 62, 0], 'easeInQuad'), (1.55, [-6, -300, 0], 'easeInOutCubic'), (1.9, [0, -362, 0], 'easeOutBack'), (2.1, [0, -360, 0])),
                 pos((0, [0, 0, 0]), (0.5, [0, -2.5, 0]), (1.1, [0, -3.5, 1.5]), (1.25, [0, 1.2, 0], 'easeOutQuad'), (1.55, [0, 0.4, 0]), (1.9, [0, -1.6, -1]), (2.1, [0, 0, 0]))),
        'torso': rot((0, [0, 0, 0]), (0.5, [10, 24, 0]), (1.1, [14, 40, 0]), (1.3, [-6, -26, 0]), (1.9, [14, -8, 0]), (2.1, [0, 0, 0])),
        'head': rot((0, [0, 0, 0]), (0.5, [-8, -20, 0]), (1.1, [-10, -34, 0]), (1.4, [6, 20, 0]), (2.1, [0, 0, 0])),
        'right_arm': rot((0, [0, 0, 6]), (0.5, [-20, 0, 40], 'easeOutQuad'), (1.1, [-8, 20, 66]), (1.25, [0, 0, 90], 'easeOutBack'), (1.6, [0, 0, 90]), (1.9, [0, 0, 40]), (2.1, [0, 0, 6])),
        'left_arm': rot((0, [0, 0, -6]), (0.5, [-30, 0, -30]), (1.25, [-10, 0, -64]), (1.6, [-10, 0, -60]), (2.1, [0, 0, -6])),
        'right_leg': rot((0, [-4, 0, 3]), (0.5, [-18, 0, 14]), (1.1, [-30, 0, 18]), (1.55, [-22, 0, 10]), (2.1, [-4, 0, 3])),
        'left_leg': rot((0, [5, 0, -3]), (0.5, [14, 0, -12]), (1.1, [20, 0, -16]), (1.55, [12, 0, -8]), (2.1, [5, 0, -3])),
        **{f'chain{i + 1}': rot((0, [0, 0, 0]), (0.5, [14, 0, 0]), (1.1, [24, 0, 10]), (1.3, [0, 0, 0], 'easeOutBack'), (1.7, [0, 0, 0]), (2.0, [12, 0, 0]), (2.1, [0, 0, 0])) for i in range(4)},
        'cloak': rot((0, [0, 0, 0]), (1.1, [-6, 0, 0]), (1.3, [22, 0, 0]), (1.7, [30, 0, 0]), (2.1, [4, 0, 0])),
        'cloak2': rot((0, [0, 0, 0]), (1.1, [-10, 0, 0]), (1.4, [40, 0, 0]), (1.8, [50, 0, 0]), (2.1, [4, 0, 0])),
        'cloak3': rot((0, [0, 0, 0]), (1.1, [-14, 0, 0]), (1.5, [58, 0, 0]), (1.9, [66, 0, 0]), (2.1, [4, 0, 0])),
        'plume': rot((0, [0, 0, 0]), (1.1, [-10, 0, 0]), (1.5, [50, 0, 0]), (2.1, [0, 0, 0])),
    })

    # the overhead (SMASH_AT 22 ticks = 1.1 s): up on his toes with the flail high behind him in both hands, a held breath, then all his
    # weight down through it; the ball buries itself, the chain jumps and settles
    smash = anim(2.0, False, {
        **A(1.0, 16),
        'all': pos((0, [0, 0, 0]), (0.3, [0, -2.2, 0], 'easeOutQuad'), (0.75, [0, 1.6, 1.5], 'easeOutBack'), (1.0, [0, 2.0, 2], 'easeInOutSine'), (1.1, [0, -3.6, -4.5], 'easeInExpo'),
                   (1.3, [0, -2.4, -3.4]), (1.7, [0, -1, -1]), (2.0, [0, 0, 0])),
        'torso': rot((0, [0, 0, 0]), (0.3, [14, 0, 0]), (0.75, [-26, 0, 0], 'easeOutBack'), (1.0, [-30, 0, 0]), (1.1, [40, 0, 0], 'easeInExpo'), (1.3, [34, 0, 0]), (1.8, [8, 0, 0]), (2.0, [0, 0, 0])),
        'head': rot((0, [0, 0, 0]), (0.3, [10, 0, 0]), (0.75, [-20, 0, 0]), (1.1, [24, 0, 0], 'easeInExpo'), (1.8, [4, 0, 0]), (2.0, [0, 0, 0])),
        'right_arm': rot((0, [0, 0, 6]), (0.3, [-70, 0, 14], 'easeOutQuad'), (0.75, [-178, 0, 12], 'easeOutBack'), (1.0, [-184, 0, 10]), (1.1, [-58, 0, 0], 'easeInExpo'), (1.4, [-54, 0, 0]), (2.0, [0, 0, 6])),
        'left_arm': rot((0, [0, 0, -6]), (0.3, [-60, 0, -20]), (0.75, [-168, 0, -16], 'easeOutBack'), (1.0, [-172, 0, -14]), (1.1, [-56, 0, -4], 'easeInExpo'), (1.4, [-50, 0, -4]), (2.0, [0, 0, -6])),
        'right_leg': rot((0, [-4, 0, 3]), (0.3, [20, 0, 8]), (0.75, [12, 0, 6]), (1.1, [-44, 0, 6], 'easeInExpo'), (1.6, [-30, 0, 4]), (2.0, [-4, 0, 3])),
        'left_leg': rot((0, [5, 0, -3]), (0.3, [-12, 0, -8]), (0.75, [-6, 0, -6]), (1.1, [26, 0, -6], 'easeInExpo'), (1.6, [18, 0, -4]), (2.0, [5, 0, -3])),
        'chain1': rot((0, [0, 0, 0]), (0.75, [70, 0, 0]), (1.0, [75, 0, 0]), (1.1, [-6, 0, 0], 'easeInExpo'), (1.35, [34, 0, 0], 'easeOutQuad'), (1.7, [0, 0, 0]), (2.0, [0, 0, 0])),
        'chain2': rot((0, [0, 0, 0]), (0.75, [60, 0, 0]), (1.0, [64, 0, 0]), (1.1, [0, 0, 0], 'easeInExpo'), (1.35, [-26, 0, 0], 'easeOutQuad'), (1.7, [0, 0, 0]), (2.0, [0, 0, 0])),
        'chain3': rot((0, [0, 0, 0]), (0.75, [44, 0, 0]), (1.0, [46, 0, 0]), (1.1, [0, 0, 0], 'easeInExpo'), (1.35, [30, 0, 0], 'easeOutQuad'), (1.7, [0, 0, 0]), (2.0, [0, 0, 0])),
        'chain4': rot((0, [0, 0, 0]), (0.75, [20, 0, 0]), (1.0, [22, 0, 0]), (1.1, [0, 0, 0], 'easeInExpo'), (1.35, [-28, 0, 0], 'easeOutQuad'), (1.7, [0, 0, 0]), (2.0, [0, 0, 0])),
        'ball': rot((0, [0, 0, 0]), (1.1, [0, 0, 0]), (1.35, [30, 0, 0]), (1.8, [0, 0, 0])),
        'cloak': rot((0, [0, 0, 0]), (0.75, [-18, 0, 0]), (1.1, [32, 0, 0], 'easeInExpo'), (1.8, [4, 0, 0])),
        'cloak2': rot((0, [0, 0, 0]), (0.85, [-22, 0, 0]), (1.2, [44, 0, 0]), (1.9, [4, 0, 0])),
        'cloak3': rot((0, [0, 0, 0]), (0.95, [-26, 0, 0]), (1.3, [56, 0, 0]), (2.0, [4, 0, 0])),
        'plume': rot((0, [0, 0, 0]), (0.75, [-20, 0, 0]), (1.1, [40, 0, 0]), (1.9, [0, 0, 0])),
    })

    # the hook (HOOK_AT 14 ticks = 0.7 s): the ball swung in wide circles over his head, then thrown the length of its chain; he holds it
    # out, then hauls it back with his whole body (the server drags you with it)
    hook = anim(1.7, False, {
        **A(1.0, 14),
        'all': pos((0, [0, 0, 0]), (0.3, [0, -1.4, 0]), (0.62, [0, 0.4, 0.4]), (0.7, [0, -0.8, -2.4], 'easeInExpo'), (1.0, [0, -0.4, -1.4]), (1.25, [0, -1.4, 2.6], 'easeInQuad'), (1.7, [0, 0, 0])),
        'torso': rot((0, [0, 0, 0]), (0.3, [-6, 30, 0]), (0.62, [-12, -24, 0]), (0.7, [14, 0, 0], 'easeInExpo'), (1.0, [12, 0, 0]), (1.25, [-22, 8, 0], 'easeOutQuad'), (1.7, [0, 0, 0])),
        'head': rot((0, [0, 0, 0]), (0.62, [-10, 0, 0]), (0.7, [10, 0, 0]), (1.25, [-14, 0, 0]), (1.7, [0, 0, 0])),
        'right_arm': rot((0, [0, 0, 6]), (0.25, [-150, 30, 14], 'easeOutQuad'), (0.4, [-160, -40, 12]), (0.52, [-150, 40, 12]), (0.62, [-160, -30, 12]), (0.7, [-88, 0, 2], 'easeInExpo'),
                         (1.0, [-86, 0, 2]), (1.25, [-30, 0, 10], 'easeOutQuad'), (1.7, [0, 0, 6])),
        'left_arm': rot((0, [0, 0, -6]), (0.3, [-40, 0, -30]), (0.7, [-40, 12, -40]), (1.0, [-56, 20, -30]), (1.25, [-90, 10, -10]), (1.7, [0, 0, -6])),
        'right_leg': rot((0, [-4, 0, 3]), (0.3, [10, 0, 8]), (0.7, [-26, 0, 6], 'easeInExpo'), (1.25, [20, 0, 6]), (1.7, [-4, 0, 3])),
        'left_leg': rot((0, [5, 0, -3]), (0.3, [-8, 0, -8]), (0.7, [20, 0, -6]), (1.25, [-24, 0, -6]), (1.7, [5, 0, -3])),
        **{f'chain{i + 1}': rot((0, [0, 0, 0]), (0.25, [(60, 50, 40, 20)[i], 0, 0]), (0.62, [(60, 50, 40, 20)[i], 0, 0]), (0.7, [0, 0, 0], 'easeInExpo'), (1.0, [0, 0, 0]), (1.25, [(34, -20, 24, -16)[i], 0, 0], 'easeOutQuad'), (1.7, [0, 0, 0])) for i in range(4)},
        'cloak': rot((0, [0, 0, 0]), (0.62, [-12, 0, 0]), (0.7, [30, 0, 0]), (1.25, [-16, 0, 0]), (1.7, [4, 0, 0])),
        'cloak3': rot((0, [0, 0, 0]), (0.7, [-14, 0, 0]), (0.9, [50, 0, 0]), (1.4, [-20, 0, 0]), (1.7, [4, 0, 0])),
    })

    # the guard (loop): hunched behind the crossed forearms, the flail laid across his body, the cloak drawn round; he rocks on his heels
    f2 = 1 / 1.2
    guard = anim(1.2, True, {
        **A(f2 * 0.6), **swing(f2 * 1.4, 3, 8),
        'all': {'position': [sw(f2, 0.4), sw(2 * f2, 0.3, 100, -2.2), 0], 'scale': [1, 1, 1]},
        'torso': {'rotation': [sw(2 * f2, 1.5, 100, 16), sw(f2, 3), 0]},
        'head': {'rotation': [sw(2 * f2, 1.5, 200, 20), sw(f2, 4, 90), 0]},
        'right_arm': {'rotation': [sw(2 * f2, 2, 60, -78), 44, 12]}, 'left_arm': {'rotation': [sw(2 * f2, 2, 130, -80), -44, -12]},
        'right_leg': {'rotation': [-16, 0, 6]}, 'left_leg': {'rotation': [12, 0, -6]},
        'cloak': {'rotation': [sw(f2, 3, 0, -14), 0, 0]}, 'cloak2': {'rotation': [sw(f2, 4, 60, -10), 0, 0]},
    })

    # the riposte (RIPOSTE_AT 7 ticks = 0.35 s): his guard broke open on whatever struck it; a backhand lash with the chain trailing
    riposte = anim(0.9, False, {
        **A(1.0, 20),
        'all': m(rot((0, [0, 0, 0]), (0.2, [0, 24, 0]), (0.35, [0, -38, 0], 'easeInExpo'), (0.9, [0, 0, 0])),
                 pos((0, [0, 0, 0]), (0.2, [0, -1, 1]), (0.35, [0, -0.5, -3], 'easeInExpo'), (0.9, [0, 0, 0]))),
        'torso': rot((0, [0, 0, 0]), (0.2, [-6, 20, 0]), (0.35, [20, -24, 0], 'easeInExpo'), (0.9, [0, 0, 0])),
        'right_arm': rot((0, [0, 0, 6]), (0.2, [34, 0, 56]), (0.35, [-96, 0, 24], 'easeInExpo'), (0.6, [-84, 0, 20]), (0.9, [0, 0, 6])),
        'left_arm': rot((0, [0, 0, -6]), (0.35, [-60, 0, -30]), (0.9, [0, 0, -6])),
        **{f'chain{i + 1}': rot((0, [0, 0, 0]), (0.2, [-20, 0, 0]), (0.35, [0, 0, 0]), (0.5, [(30, -20, 24, -14)[i], 0, 0]), (0.9, [0, 0, 0])) for i in range(4)},
        'cloak3': rot((0, [0, 0, 0]), (0.2, [-18, 0, 0]), (0.4, [48, 0, 0]), (0.9, [4, 0, 0])),
    })

    # the drinking (loop, held while he channels): lifted a hand's breadth off the ground, arms flung wide, head back; the cloak and plume
    # stand out on the rising soul-light, and he trembles with what he takes
    h8 = 1 / 0.8
    siphon = anim(1.6, True, {
        **A(1.6, 30),
        'all': {'position': [0, sw(h8, 0.5, 0, 2.6), 0], 'rotation': [0, sw(1 / 1.6, 6), 0], 'scale': [sw(1 / 0.3, 0.008, 0, 1), sw(1 / 0.3, 0.008, 90, 1), sw(1 / 0.3, 0.008, 0, 1)]},
        'torso': {'rotation': [sw(h8, 2, 100, -20), sw(1 / 1.6, 4), 0]},
        'head': {'rotation': [sw(h8, 3, 150, -32), sw(1 / 1.6, 10, 60), 0]},
        'right_arm': {'rotation': [sw(h8, 6, 0, -34), 0, sw(h8, 5, 40, 78)]},
        'left_arm': {'rotation': [sw(h8, 6, 90, -34), 0, sw(h8, 5, 130, -78)]},
        'right_leg': {'rotation': [sw(h8, 3, 0, 6), 0, 6]}, 'left_leg': {'rotation': [sw(h8, 3, 90, 8), 0, -6]},
        'flail': {'rotation': [sw(h8, 8, 20), 0, 0]},
        **swing(h8, 10, -10),
        'cloak': {'rotation': [sw(h8, 4, 0, 18), 0, 0]}, 'cloak2': {'rotation': [sw(h8, 6, 40, 30), 0, 0]}, 'cloak3': {'rotation': [sw(h8, 9, 80, 42), 0, 0]},
        'plume': {'rotation': [sw(h8, 8, 0, 20), 0, 0]}, 'plume2': {'rotation': [sw(h8, 14, 60, 34), 0, 0]},
        'tabard': {'rotation': [sw(h8, 6, 30, -20), 0, 0]},
    })

    # struck out of his guard or his drinking (STAGGER 48 ticks): the flail flung wide, a knee gives, he hangs his head; he rises slowly
    stagger = anim(2.2, False, {
        **A(1.0, 4),
        'all': pos((0, [0, 0, 0]), (0.2, [0, 0.4, 3], 'easeOutExpo'), (0.7, [0, -6.6, 1]), (1.6, [0, -6.2, 1]), (2.0, [0, 0.6, 0], 'easeOutBack'), (2.2, [0, 0, 0])),
        'torso': rot((0, [0, 0, 0]), (0.2, [-30, 0, 12], 'easeOutExpo'), (0.7, [28, 6, 4]), (1.6, [24, 6, 4]), (2.0, [-6, 0, 0], 'easeOutBack'), (2.2, [0, 0, 0])),
        'head': rot((0, [0, 0, 0]), (0.2, [-36, 0, 10]), (0.7, [40, 0, 6]), (1.6, [36, 0, 6]), (2.1, [0, 0, 0])),
        'right_arm': rot((0, [0, 0, 6]), (0.2, [24, 0, 74], 'easeOutExpo'), (0.7, [-10, 0, 40]), (1.6, [-6, 0, 36]), (2.2, [0, 0, 6])),
        'left_arm': rot((0, [0, 0, -6]), (0.2, [-24, 0, -64], 'easeOutExpo'), (0.7, [-30, 0, -30]), (1.6, [-26, 0, -26]), (2.2, [0, 0, -6])),
        'right_leg': rot((0, [-4, 0, 3]), (0.3, [-26, 0, 6]), (0.7, [-62, 4, 8]), (1.6, [-60, 4, 8]), (2.0, [-10, 0, 3]), (2.2, [-4, 0, 3])),
        'left_leg': rot((0, [5, 0, -3]), (0.3, [20, 0, -6]), (0.7, [54, 0, -8]), (1.6, [52, 0, -8]), (2.0, [8, 0, -3]), (2.2, [5, 0, -3])),
        **{f'chain{i + 1}': rot((0, [0, 0, 0]), (0.3, [(24, -18, 20, -12)[i], 0, 0]), (0.9, [0, 0, 0]), (2.2, [0, 0, 0])) for i in range(4)},
        'cloak': rot((0, [0, 0, 0]), (0.2, [-22, 0, 0]), (0.7, [20, 0, 0]), (2.2, [4, 0, 0])), 'cloak3': rot((0, [0, 0, 0]), (0.3, [-24, 0, 0]), (0.9, [44, 0, 0]), (2.2, [4, 0, 0])),
    })

    # the roar (ROAR_AT 14 ticks): his whole body arches back and the cry shakes it, arms flung wide, the chain whipping
    roar = anim(2.2, False, {
        **A(1.0, 30),
        'all': pos((0, [0, 0, 0]), (0.3, [0, -2.2, 0], 'easeOutQuad'), (0.6, [0, 1.6, 0], 'easeOutBack'), (0.7, [0.3, 1.8, 0]), (0.8, [-0.3, 1.5, 0]), (0.9, [0.3, 1.8, 0]), (1.0, [-0.3, 1.5, 0]),
                   (1.1, [0.3, 1.8, 0]), (1.2, [-0.3, 1.5, 0]), (1.3, [0.3, 1.8, 0]), (1.4, [-0.2, 1.5, 0]), (1.7, [0, 1.2, 0]), (2.2, [0, 0, 0])),
        'torso': rot((0, [0, 0, 0]), (0.3, [20, 0, 0]), (0.6, [-30, 0, 0], 'easeOutBack'), (1.5, [-32, 0, 0]), (2.2, [0, 0, 0])),
        'head': rot((0, [0, 0, 0]), (0.3, [20, 0, 0]), (0.6, [-42, 0, 0], 'easeOutBack'), (1.5, [-44, 0, 0]), (2.2, [0, 0, 0])),
        'right_arm': rot((0, [0, 0, 6]), (0.3, [-40, 0, 20]), (0.6, [-24, 0, 82], 'easeOutBack'), (1.5, [-22, 0, 80]), (2.2, [0, 0, 6])),
        'left_arm': rot((0, [0, 0, -6]), (0.3, [-40, 0, -20]), (0.6, [-24, 0, -82], 'easeOutBack'), (1.5, [-22, 0, -80]), (2.2, [0, 0, -6])),
        'right_leg': rot((0, [-4, 0, 3]), (0.3, [10, 0, 10]), (0.6, [-6, 0, 14]), (1.8, [-6, 0, 14]), (2.2, [-4, 0, 3])),
        'left_leg': rot((0, [5, 0, -3]), (0.3, [-8, 0, -10]), (0.6, [8, 0, -14]), (1.8, [8, 0, -14]), (2.2, [5, 0, -3])),
        **{f'chain{i + 1}': {'rotation': [sw(2.2, 16, 40 * i, 0), 0, sw(1.4, 14, 50 * i)]} for i in range(4)},
        'cloak': rot((0, [0, 0, 0]), (0.3, [-20, 0, 0]), (0.7, [34, 0, 0]), (1.6, [30, 0, 0]), (2.2, [4, 0, 0])),
        'cloak2': rot((0, [0, 0, 0]), (0.4, [-24, 0, 0]), (0.8, [46, 0, 0]), (1.7, [42, 0, 0]), (2.2, [4, 0, 0])),
        'cloak3': rot((0, [0, 0, 0]), (0.5, [-26, 0, 0]), (0.9, [58, 0, 0]), (1.8, [54, 0, 0]), (2.2, [4, 0, 0])),
        'plume': rot((0, [0, 0, 0]), (0.6, [36, 0, 0]), (1.6, [34, 0, 0]), (2.2, [0, 0, 0])),
    })

    # off the horse (RISE_TICKS 48): flung over its neck he comes down on one knee, the flail dragging, and stays bowed as the ground rings;
    # then he stands, slowly, taller than he was, and the whole host feels it
    rise = anim(2.4, False, {
        **A(1.0, 20),
        'all': m(pos((0, [0, 22, 8]), (0.5, [0, 0, 0], 'easeInQuad'), (0.62, [0, -5.5, 0], 'easeOutBounce'), (1.2, [0, -5.2, 0]), (1.9, [0, 0.6, 0], 'easeOutBack'), (2.4, [0, 0, 0])),
                 rot((0, [-70, 0, 0]), (0.5, [14, 0, 0], 'easeInQuad'), (0.62, [8, 0, 0]), (1.2, [4, 0, 0]), (2.0, [-4, 0, 0]), (2.4, [0, 0, 0]))),
        'torso': rot((0, [30, 0, 0]), (0.5, [10, 0, 0]), (0.62, [24, 0, 0]), (1.3, [20, 0, 0]), (2.0, [-10, 0, 0], 'easeOutBack'), (2.4, [0, 0, 0])),
        'head': rot((0, [20, 0, 0]), (0.62, [36, 0, 0]), (1.3, [40, 0, 0]), (1.9, [-18, 0, 0], 'easeOutBack'), (2.4, [0, 0, 0])),
        'right_arm': rot((0, [-130, 0, 40]), (0.5, [-20, 0, 30]), (0.62, [20, 0, 20]), (1.3, [14, 0, 14]), (2.0, [-10, 0, 40]), (2.4, [0, 0, 6])),
        'left_arm': rot((0, [-150, 0, -30]), (0.5, [-40, 0, -30]), (0.62, [-60, 0, -10]), (1.3, [-50, 0, -10]), (2.0, [-20, 0, -40]), (2.4, [0, 0, -6])),
        'right_leg': rot((0, [-60, 0, 0]), (0.5, [-30, 0, 4]), (0.62, [-64, 4, 8]), (1.3, [-62, 4, 8]), (2.0, [-8, 0, 3]), (2.4, [-4, 0, 3])),
        'left_leg': rot((0, [30, 0, 0]), (0.5, [10, 0, -4]), (0.62, [58, 0, -8]), (1.3, [56, 0, -8]), (2.0, [8, 0, -3]), (2.4, [5, 0, -3])),
        **{f'chain{i + 1}': rot((0, [(30, 24, 20, 12)[i], 0, 0]), (0.62, [(-20, 24, -16, 10)[i], 0, 0]), (1.4, [0, 0, 0]), (2.4, [0, 0, 0])) for i in range(4)},
        'cloak': rot((0, [-30, 0, 0]), (0.5, [-40, 0, 0]), (0.65, [40, 0, 0]), (1.5, [10, 0, 0]), (2.4, [4, 0, 0])),
        'cloak2': rot((0, [-40, 0, 0]), (0.55, [-30, 0, 0]), (0.75, [60, 0, 0]), (1.7, [14, 0, 0]), (2.4, [4, 0, 0])),
        'cloak3': rot((0, [-50, 0, 0]), (0.6, [-30, 0, 0]), (0.85, [76, 0, 0]), (1.9, [20, 0, 0]), (2.4, [4, 0, 0])),
    })

    # fallen (DEATH_TICKS 60): the flail drops from his hand, a knee gives, he stays kneeling and bowed a long moment (the cloak settling,
    # the plume falling) and then goes forward onto his face; the soul-light leaves him (KeptFx)
    death = anim(3.0, 'hold', {
        'all': m(pos((0, [0, 0, 0]), (0.4, [0, -1, 1]), (1.0, [0, -6.8, 1], 'easeOutBounce'), (2.0, [0, -6.4, 1]), (2.35, [0, -4, -3], 'easeInQuad'), (2.8, [0, -9.5, -6], 'easeOutBounce'), (3.0, [0, -9.6, -6])),
                 rot((0, [0, 0, 0]), (0.4, [-6, 0, 3]), (1.0, [14, 0, 3]), (2.0, [20, 0, 4]), (2.35, [50, 0, 6], 'easeInQuad'), (2.8, [88, 0, 6], 'easeOutBounce'), (3.0, [90, 0, 6]))),
        'torso': rot((0, [0, 0, 0]), (0.4, [-22, 0, 8]), (1.0, [26, 0, 4]), (2.0, [30, 0, 4]), (2.8, [10, 0, 0])),
        'head': rot((0, [0, 0, 0]), (0.4, [-30, 0, 10]), (1.0, [42, 0, 6]), (2.0, [46, 0, 8]), (2.8, [20, 0, 10])),
        'right_arm': rot((0, [0, 0, 6]), (0.4, [20, 0, 60], 'easeOutExpo'), (1.0, [8, 0, 30]), (2.0, [10, 0, 26]), (2.8, [-150, 0, 20])),
        'left_arm': rot((0, [0, 0, -6]), (0.4, [-30, 0, -50]), (1.0, [-30, 0, -20]), (2.0, [-34, 0, -24]), (2.8, [-156, 0, -20])),
        'right_leg': rot((0, [-4, 0, 3]), (0.5, [-30, 0, 4]), (1.0, [-64, 4, 8]), (2.0, [-62, 4, 8]), (2.8, [-10, 8, 6])),
        'left_leg': rot((0, [5, 0, -3]), (0.5, [24, 0, -6]), (1.0, [56, 0, -8]), (2.0, [54, 0, -8]), (2.8, [-12, -8, -6])),
        'flail': rot((0, [0, 0, 0]), (0.5, [0, 0, 0]), (1.1, [-30, 0, 30]), (3.0, [-60, 0, 50])),
        **{f'chain{i + 1}': rot((0, [0, 0, 0]), (0.5, [(20, -14, 18, -10)[i], 0, 0]), (1.5, [0, 0, 0]), (3.0, [0, 0, 0])) for i in range(4)},
        'cloak': rot((0, [0, 0, 0]), (0.4, [-24, 0, 0]), (1.0, [34, 0, 0]), (1.8, [8, 0, 0]), (3.0, [4, 0, 0])),
        'cloak2': rot((0, [0, 0, 0]), (0.5, [-26, 0, 0]), (1.1, [48, 0, 0]), (2.0, [10, 0, 0]), (3.0, [4, 0, 0])),
        'cloak3': rot((0, [0, 0, 0]), (0.6, [-30, 0, 0]), (1.2, [60, 0, 0]), (2.2, [12, 0, 0]), (3.0, [4, 0, 0])),
        'plume': rot((0, [0, 0, 0]), (0.5, [-30, 0, 0]), (1.2, [44, 0, 0]), (3.0, [60, 0, 0])), 'plume2': rot((0, [0, 0, 0]), (1.2, [60, 0, 0]), (3.0, [80, 0, 0])),
    })
    # the gravefall (LEAP_WIND 10 ticks crouch + LEAP_FLY 20 ticks in the air = 1.5 s, then the landing): he sinks onto his heels with the flail
    # drawn back, springs, tucks in the air with both arms high, and comes down with all his weight through the ball; the chain jumps and settles
    leap = anim(2.0, False, {
        **A(1.0, 18),
        'all': pos((0, [0, 0, 0]), (0.3, [0, -3.4, 0], 'easeOutQuad'), (0.5, [0, -3.6, 0]), (0.62, [0, 1.2, 0], 'easeOutExpo'), (1.0, [0, 0.4, 0]), (1.46, [0, 0, 0], 'easeInQuad'),
                   (1.55, [0, -3.8, -2], 'easeOutExpo'), (1.8, [0, -1.2, 0]), (2.0, [0, 0, 0])),
        'torso': rot((0, [0, 0, 0]), (0.3, [22, 0, 0]), (0.5, [26, 0, 0]), (0.62, [-14, 0, 0], 'easeOutBack'), (1.2, [-8, 0, 0]), (1.46, [30, 0, 0], 'easeInQuad'), (1.55, [38, 0, 0], 'easeOutExpo'), (1.9, [6, 0, 0]), (2.0, [0, 0, 0])),
        'head': rot((0, [0, 0, 0]), (0.3, [14, 0, 0]), (0.62, [-20, 0, 0]), (1.46, [26, 0, 0]), (1.55, [30, 0, 0]), (2.0, [0, 0, 0])),
        'right_arm': rot((0, [0, 0, 6]), (0.3, [30, 0, 30]), (0.5, [34, 0, 30]), (0.62, [-160, 0, 16], 'easeOutBack'), (1.2, [-172, 0, 12]), (1.46, [-172, 0, 12]), (1.55, [-56, 0, 0], 'easeInExpo'), (1.8, [-50, 0, 0]), (2.0, [0, 0, 6])),
        'left_arm': rot((0, [0, 0, -6]), (0.3, [20, 0, -34]), (0.5, [24, 0, -34]), (0.62, [-150, 0, -16], 'easeOutBack'), (1.2, [-164, 0, -12]), (1.46, [-164, 0, -12]), (1.55, [-52, 0, -4], 'easeInExpo'), (1.8, [-46, 0, -4]), (2.0, [0, 0, -6])),
        'right_leg': rot((0, [-4, 0, 3]), (0.3, [-48, 0, 12]), (0.5, [-52, 0, 12]), (0.62, [20, 0, 6]), (1.0, [-40, 0, 6]), (1.46, [-34, 0, 4]), (1.55, [-62, 0, 8], 'easeOutExpo'), (1.9, [-14, 0, 3]), (2.0, [-4, 0, 3])),
        'left_leg': rot((0, [5, 0, -3]), (0.3, [52, 0, -12]), (0.5, [56, 0, -12]), (0.62, [-14, 0, -6]), (1.0, [34, 0, -6]), (1.46, [30, 0, -4]), (1.55, [58, 0, -8], 'easeOutExpo'), (1.9, [12, 0, -3]), (2.0, [5, 0, -3])),
        **{f'chain{i + 1}': rot((0, [0, 0, 0]), (0.5, [(40, 34, 28, 14)[i], 0, 0]), (0.62, [(-30, 20, -22, 16)[i], 0, 0]), (1.2, [(60, 50, 40, 20)[i], 0, 0]), (1.46, [(60, 50, 40, 20)[i], 0, 0]),
                               (1.55, [0, 0, 0], 'easeInExpo'), (1.8, [(34, -26, 30, -28)[i], 0, 0]), (2.0, [0, 0, 0])) for i in range(4)},
        'ball': rot((0, [0, 0, 0]), (1.55, [0, 0, 0]), (1.8, [30, 0, 0]), (2.0, [0, 0, 0])),
        'cloak': rot((0, [0, 0, 0]), (0.5, [-14, 0, 0]), (0.8, [40, 0, 0]), (1.46, [-24, 0, 0]), (1.6, [34, 0, 0]), (2.0, [4, 0, 0])),
        'cloak3': rot((0, [0, 0, 0]), (0.5, [-18, 0, 0]), (0.9, [60, 0, 0]), (1.46, [-30, 0, 0]), (1.7, [60, 0, 0]), (2.0, [4, 0, 0])),
        'plume': rot((0, [0, 0, 0]), (0.62, [44, 0, 0]), (1.46, [-30, 0, 0]), (2.0, [0, 0, 0])),
    })

    # the shade step cut (STEP_CUT 6 ticks = 0.3 s from his emerging): he comes out of the mark already turning, the flail whipped round
    # across his back and through you in one stroke; the chain follows a beat behind and he comes out of it low
    shade = anim(1.0, False, {
        **A(1.0, 22),
        'all': m(rot((0, [0, -34, 0]), (0.1, [0, -42, 0]), (0.3, [0, 56, 0], 'easeInExpo'), (0.7, [0, 40, 0]), (1.0, [0, 0, 0])),
                 pos((0, [0, -1.4, 1.2]), (0.1, [0, -1.6, 1.4]), (0.3, [0, -0.8, -3], 'easeInExpo'), (0.7, [0, -0.6, -1]), (1.0, [0, 0, 0]))),
        'torso': rot((0, [10, -40, 0]), (0.1, [8, -44, 0]), (0.3, [18, 54, 0], 'easeInExpo'), (0.7, [10, 30, 0]), (1.0, [0, 0, 0])),
        'head': rot((0, [-6, -20, 0]), (0.3, [6, 24, 0]), (1.0, [0, 0, 0])),
        'right_arm': rot((0, [30, 0, 70]), (0.1, [30, 0, 100]), (0.3, [-92, 0, 36], 'easeInExpo'), (0.6, [-84, 0, 30]), (1.0, [0, 0, 6])),
        'left_arm': rot((0, [-30, 0, -40]), (0.3, [-70, 0, -30]), (1.0, [0, 0, -6])),
        'right_leg': rot((0, [-22, 0, 8]), (0.3, [-40, 0, 8]), (0.7, [-16, 0, 4]), (1.0, [-4, 0, 3])),
        'left_leg': rot((0, [18, 0, -6]), (0.3, [30, 0, -8]), (0.7, [12, 0, -3]), (1.0, [5, 0, -3])),
        **{f'chain{i + 1}': rot((0, [(-30, 24, -20, 14)[i], 0, 0]), (0.3, [0, 0, 0], 'easeInExpo'), (0.5, [(34, -22, 28, -16)[i], 0, 0]), (1.0, [0, 0, 0])) for i in range(4)},
        'cloak3': rot((0, [-18, 0, 0]), (0.3, [-8, 0, 0]), (0.45, [58, 0, 0]), (1.0, [4, 0, 0])),
    })

    return pack(d.ident, {'idle': idle, 'walk': walk, 'sweep': sweep, 'smash': smash, 'hook': hook, 'guard': guard, 'riposte': riposte,
                          'siphon': siphon, 'stagger': stagger, 'roar': roar, 'rise': rise, 'death': death, 'attack': smash, 'leap': leap, 'shade': shade})
