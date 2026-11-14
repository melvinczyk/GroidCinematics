"""The Frozen Prison wave's animations (docs/delve/FROZEN_WAVE.md; models: tools/frozen_models.py), keyed in Blockbench editor values
(docs/MOB_ART.md pitfall 1) and built by tools/bb_variants.py.

The rig is Cataclysm's draugr: root > body (pivot at the hips) > head, left_arm (at -x), right_arm (at +x); legs under root. Front is -z.
Editor signs: an arm or leg forward/up +x; the right arm (at +x) lifts outward +z and the left (at -x) -z; the body leans forward -x and
turns its right shoulder forward at -y; the head looks up +x. Parts hung from a pivot (chains, lantern) swing forward and up at +x
(pitfall 10). Root position z negative is a step forward.

Every attack keys the whole body (pitfall 4); loops end where they start; one-shots end at rest; deaths hold their last frame. Strike
times are the Java moves' hit ticks / 20 (memory/delve/frozen)."""
from dwemer_anims import A, blockbench, hold, pose, wave  # noqa: F401  (blockbench: bb_variants builds the keys with it)

Z = [0, 0, 0]
ARMS = ('left_arm', 'right_arm')
LEGS = ('left_leg', 'right_leg')
OUT = {'left_arm': -1, 'right_arm': 1}


def merge(*parts):
    out = {}
    for p in parts:
        for b, ch in p.items():
            out.setdefault(b, {}).update(ch)
    return out


def rest(*bones, L=1.0):
    return {b: {'rotation': hold(Z, L)} for b in bones}


def stride(L, amp=28, arm=16, lean=0.0, bob=-0.6, cycles=1):
    return {'left_leg': {'rotation': wave([amp, 0, 0], L, cycles)}, 'right_leg': {'rotation': wave([-amp, 0, 0], L, cycles)},
            'left_arm': {'rotation': wave([-arm, 0, 0], L, cycles, base=(0, 0, -3))},
            'right_arm': {'rotation': wave([arm, 0, 0], L, cycles, base=(0, 0, 3))},
            'body': {'rotation': wave([2, 4, 0], L, cycles, base=(lean, 0, 0))},
            'root': {'position': wave([0, bob, 0], L, cycles * 2, phase=1.57)}}


def flinch(L=0.5, side=1):
    return {'body': {'rotation': pose((0, Z), (0.08, [12, 10 * side, 4 * side]), (0.25, [5, 4 * side, 2 * side]), (L, Z))},
            'head': {'rotation': pose((0, Z), (0.08, [16, -10 * side, 0]), (0.3, [4, -4 * side, 0]), (L, Z))},
            'left_arm': {'rotation': pose((0, Z), (0.08, [-18, 0, -16]), (0.3, [-6, 0, -6]), (L, Z))},
            'right_arm': {'rotation': pose((0, Z), (0.08, [-18, 0, 16]), (0.3, [-6, 0, 6]), (L, Z))},
            'root': {'position': pose((0, Z), (0.1, [0, 0, 1.0]), (L, Z))}}


def fall(L=2.0, side=1):
    """Death: buckles at the knees, falls forward onto its face, lies still (held)."""
    return {'root': {'position': pose((0, Z), (0.4, [0, -1, 0]), (1.0, [0, -6, -3]), (1.5, [0, -10, -6]), (L, [0, -10, -6]))},
            'body': {'rotation': pose((0, Z), (0.4, [-14, 0, 0]), (1.0, [-40, 6 * side, 4 * side]), (1.5, [-80, 6 * side, 6 * side]),
                                      (L, [-82, 6 * side, 6 * side]))},
            'head': {'rotation': pose((0, Z), (0.4, [-16, 0, 0]), (1.3, [20, 14 * side, 0]), (L, [24, 20 * side, 6 * side]))},
            'left_arm': {'rotation': pose((0, Z), (0.4, [20, 0, -10]), (1.2, [60, 0, -24]), (L, [70, 0, -30]))},
            'right_arm': {'rotation': pose((0, Z), (0.4, [20, 0, 10]), (1.2, [60, 0, 24]), (L, [70, 0, 30]))},
            'left_leg': {'rotation': pose((0, Z), (1.0, [-50, 0, -4]), (1.5, [-12, 0, -6]), (L, [-10, 0, -6]))},
            'right_leg': {'rotation': pose((0, Z), (1.0, [-46, 0, 4]), (1.5, [-8, 0, 6]), (L, [-8, 0, 6]))}}


# ================================================================ the Frostbound Prisoner ================================================================
# Encased: arms locked inside the ice (held at rest: the block hides them), the head bowed, the block rocking on short steps.

BOW = [-22, 0, 0]


def prisoner():
    arms = rest(*ARMS, L=2.4)
    idle_bound = merge(arms, {'body': {'rotation': wave([0, 0, 3], 2.4, base=(0, 0, 0))},
                              'head': {'rotation': wave([3, 12, 0], 2.4, phase=0.8, base=BOW)},
                              'root': {'position': wave([0, -0.3, 0], 2.4, cycles=2)}}, rest(*LEGS, L=2.4))
    shuffle = merge(rest(*ARMS, L=1.4), {'left_leg': {'rotation': wave([14, 0, 0], 1.4)}, 'right_leg': {'rotation': wave([-14, 0, 0], 1.4)},
                                         'body': {'rotation': wave([0, 0, 6], 1.4, base=(-4, 0, 0))},           # rocking side to side
                                         'head': {'rotation': wave([0, 6, 2], 1.4, phase=1.0, base=BOW)},
                                         'root': {'position': wave([0, -0.5, 0], 1.4, cycles=2, phase=1.57)}})
    shove = merge(rest(*ARMS, L=1.1), {                                                     # hit at 0.55 s (tick 11)
        'body': {'rotation': pose((0, Z), (0.35, [10, 0, 0]), (0.55, [-14, 0, 0]), (0.75, [-10, 0, 0]), (1.1, Z))},
        'head': {'rotation': pose((0, BOW), (0.35, [-10, 0, 0]), (0.55, [-24, 0, 0]), (1.1, BOW))},
        'root': {'position': pose((0, Z), (0.35, [0, 0, 1.0]), (0.55, [0, 0, -1.8]), (0.8, [0, 0, -1.4]), (1.1, Z))},
        'left_leg': {'rotation': pose((0, Z), (0.35, [-10, 0, 0]), (0.55, [24, 0, 0]), (1.1, Z))},
        'right_leg': {'rotation': pose((0, Z), (0.35, [8, 0, 0]), (0.55, [-20, 0, 0]), (1.1, Z))}})
    crack = merge(rest(*ARMS, L=0.6), rest(*LEGS, L=0.6), {                                 # a shudder as the ice gives
        'body': {'rotation': pose((0, Z), (0.06, [3, 0, -4]), (0.12, [-2, 0, 4]), (0.2, [2, 0, -3]), (0.3, [-1, 0, 2]), (0.6, Z))},
        'head': {'rotation': pose((0, BOW), (0.1, [-8, 8, 0]), (0.3, [-18, -4, 0]), (0.6, BOW))}})
    shatter = {                                                                             # 1.0 s; the block is hidden at 0.3 s (code)
        'body': {'rotation': pose((0, Z), (0.2, [-12, 0, 0]), (0.35, [18, 0, 0]), (0.6, [6, 0, 0]), (1.0, [-12, 0, 0]))},
        'head': {'rotation': pose((0, BOW), (0.2, [-30, 0, 0]), (0.35, [30, 0, 0]), (0.7, [10, 0, 0]), (1.0, [4, 0, 0]))},
        'left_arm': {'rotation': pose((0, Z), (0.25, [10, 0, -6]), (0.35, [70, 0, -60]), (0.6, [40, 0, -40]), (1.0, [12, 0, -6]))},
        'right_arm': {'rotation': pose((0, Z), (0.25, [10, 0, 6]), (0.35, [70, 0, 60]), (0.6, [40, 0, 40]), (1.0, [12, 0, 6]))},
        'root': {'position': pose((0, Z), (0.2, [0, -1, 0]), (0.35, [0, 1.2, 0]), (0.6, Z), (1.0, Z))},
        'left_leg': {'rotation': pose((0, Z), (0.35, [-10, 0, -6]), (1.0, [-6, 0, -3]))},
        'right_leg': {'rotation': pose((0, Z), (0.35, [12, 0, 6]), (1.0, [8, 0, 3]))}}
    # freed: feral, hunched, quick
    HUNCH = [-16, 0, 0]
    idle = merge({'body': {'rotation': wave([2, 4, 0], 2.0, base=HUNCH)}, 'head': {'rotation': wave([4, 14, 0], 2.0, phase=0.6, base=(14, 0, 0))},
                  'left_arm': {'rotation': wave([6, 0, 3], 2.0, base=(18, 0, -6))}, 'right_arm': {'rotation': wave([6, 0, 3], 2.0, phase=1.4, base=(18, 0, 6))},
                  'root': {'position': wave([0, -0.4, 0], 2.0, cycles=2)}}, rest(*LEGS, L=2.0))
    run = merge(stride(0.6, amp=42, arm=26, lean=-22, bob=-1.0), {'head': {'rotation': hold([18, 0, 0], 0.6)}})
    lunge = {                                                                               # swipes hit at 0.4 s and 0.8 s (ticks 8, 16)
        'body': {'rotation': pose((0, HUNCH), (0.25, [-6, 24, 0]), (0.4, [-26, -24, 0]), (0.62, [-8, -26, 0]), (0.8, [-28, 24, 0]),
                                  (1.2, HUNCH))},
        'right_arm': {'rotation': pose((0, [18, 0, 6]), (0.25, [150, 0, 30]), (0.4, [20, 0, 10]), (0.8, [-10, 0, 8]), (1.2, [18, 0, 6]))},
        'left_arm': {'rotation': pose((0, [18, 0, -6]), (0.4, [-10, 0, -8]), (0.62, [150, 0, -30]), (0.8, [20, 0, -10]), (1.2, [18, 0, -6]))},
        'head': {'rotation': pose((0, [14, 0, 0]), (0.4, [6, 14, 0]), (0.8, [6, -14, 0]), (1.2, [14, 0, 0]))},
        'root': {'position': pose((0, Z), (0.25, [0, 0, 0.6]), (0.4, [0, 0, -2.2]), (0.8, [0, 0, -3.4]), (1.2, Z))},
        'left_leg': {'rotation': pose((0, Z), (0.4, [30, 0, 0]), (0.8, [-20, 0, 0]), (1.2, Z))},
        'right_leg': {'rotation': pose((0, Z), (0.4, [-24, 0, 0]), (0.8, [30, 0, 0]), (1.2, Z))}}
    death_bound = merge(rest(*ARMS, L=1.6), rest(*LEGS, L=1.6), {                           # the block topples forward, it with it
        'root': {'rotation': pose((0, Z), (0.3, [6, 0, 0]), (0.9, [-60, 0, 0]), (1.2, [-88, 0, 0]), (1.4, [-84, 0, 0]), (1.6, [-88, 0, 0])),
                 'position': pose((0, Z), (1.2, [0, 0, -2]), (1.6, [0, 0, -2]))},
        'head': {'rotation': hold(BOW, 1.6)}})
    return [
        A('idle_bound', 2.4, True, idle_bound),
        A('shuffle', 1.4, True, shuffle),
        A('shove', 1.1, False, shove),
        A('crack', 0.6, False, crack),
        A('shatter', 1.0, False, shatter),
        A('death_bound', 1.6, 'hold', death_bound),
        A('idle', 2.0, True, idle),
        A('walk', 0.9, True, merge(stride(0.9, amp=30, arm=18, lean=-14), {'head': {'rotation': hold([10, 0, 0], 0.9)}})),
        A('run', 0.6, True, run),
        A('lunge', 1.2, False, lunge),
        A('hurt', 0.5, False, flinch()),
        A('death', 2.2, 'hold', fall(2.2)),
    ]


# ================================================================ the Cellmaster ================================================================

CHAINS = ('chain_c', 'chain_r', 'chain_l')


def chains(L, amp=4, base=(0, 0, 0)):
    """The chains on his back swaying (each a little out of step)."""
    return {c: {'rotation': wave([amp, 0, amp / 2], L, phase=k * 0.9, base=base)} for k, c in enumerate(CHAINS)}


def cellmaster():
    idle = merge({'body': {'rotation': wave([2, 3, 0], 3.0, base=(-6, 0, 0))}, 'head': {'rotation': wave([3, 8, 0], 3.0, phase=0.7, base=(-4, 0, 0))},
                  'left_arm': {'rotation': wave([3, 0, 2], 3.0, base=(4, 0, -4))}, 'right_arm': {'rotation': wave([3, 0, 2], 3.0, phase=1.2, base=(4, 0, 4))},
                  'lantern': {'rotation': wave([4, 0, 3], 3.0, phase=0.4)}, 'root': {'position': wave([0, -0.3, 0], 3.0, cycles=2)}},
                 chains(3.0), rest(*LEGS, L=3.0))
    watch = merge(idle, {'head': {'rotation': pose((0, [-4, 0, 0]), (0.8, [-10, 50, 0]), (1.8, [-10, 50, 0]), (2.6, [-8, -45, 0]),
                                                   (3.6, [-8, -45, 0]), (4.2, [-4, 0, 0]))},
                         'body': {'rotation': pose((0, [-6, 0, 0]), (0.8, [-6, 14, 0]), (2.6, [-6, -12, 0]), (4.2, [-6, 0, 0]))}})
    for k in ('left_arm', 'right_arm', 'lantern', 'root', 'chain_c', 'chain_r', 'chain_l'):
        watch[k] = {ch: [(round(t * 4.2 / 3.0, 4), v) for t, v in keys] for ch, keys in idle[k].items()}
    walk = merge(stride(1.3, amp=24, arm=14, lean=-8), chains(1.3, amp=10, base=(-6, 0, 0)), {'lantern': {'rotation': wave([10, 0, 4], 1.3)},
                                                                                           'head': {'rotation': hold([-4, 0, 0], 1.3)}})
    run = merge(stride(0.8, amp=38, arm=24, lean=-16, bob=-0.9), chains(0.8, amp=16, base=(-22, 0, 0)),
                {'lantern': {'rotation': wave([16, 0, 6], 0.8)}, 'head': {'rotation': hold([8, 0, 0], 0.8)}})
    # chain sweep: he plants, winds the chains back round to one side, sweeps them round low (hit 0.8 s), recovers
    sweep = {
        'body': {'rotation': pose((0, Z), (0.5, [-10, -50, 0]), (0.8, [-14, 40, 0]), (1.0, [-10, 60, 0]), (1.6, Z))},
        'right_arm': {'rotation': pose((0, Z), (0.5, [40, 0, 60]), (0.8, [70, 0, 30]), (1.0, [60, 0, 10]), (1.6, Z))},
        'left_arm': {'rotation': pose((0, Z), (0.5, [20, 0, -20]), (0.8, [50, 0, -50]), (1.0, [40, 0, -60]), (1.6, Z))},
        'head': {'rotation': pose((0, Z), (0.5, [0, 40, 0]), (0.8, [-4, -20, 0]), (1.6, Z))},
        'root': {'position': pose((0, Z), (0.5, [0, -1.4, 0]), (0.8, [0, -2.0, 0]), (1.0, [0, -1.6, 0]), (1.6, Z))},
        'left_leg': {'rotation': pose((0, Z), (0.5, [20, 0, -14]), (1.0, [16, 0, -14]), (1.6, Z))},
        'right_leg': {'rotation': pose((0, Z), (0.5, [-16, 0, 14]), (1.0, [-12, 0, 14]), (1.6, Z))},
        'chain_c': {'rotation': pose((0, Z), (0.5, [-30, 0, -60]), (0.8, [-80, 0, 70]), (1.0, [-50, 0, 80]), (1.6, Z))},
        'chain_r': {'rotation': pose((0, Z), (0.5, [-20, 0, -40]), (0.8, [-70, 0, 80]), (1.0, [-40, 0, 70]), (1.6, Z))},
        'chain_l': {'rotation': pose((0, Z), (0.5, [-40, 0, -70]), (0.8, [-80, 0, 50]), (1.0, [-50, 0, 60]), (1.6, Z))},
        'lantern': {'rotation': pose((0, Z), (0.5, [0, 0, -20]), (0.8, [10, 0, 30]), (1.6, Z))}}
    # lantern flare: he lifts the lantern off its hook toward you; it brightens; the flare at 1.0 s
    flare = merge(chains(1.6, amp=3), {
        'right_arm': {'rotation': pose((0, Z), (0.3, [40, 0, 4]), (0.6, [90, 0, 4]), (1.0, [110, 0, 2]), (1.3, [100, 0, 2]), (1.6, Z))},
        'left_arm': {'rotation': pose((0, Z), (0.6, [-10, 0, -20]), (1.0, [-20, 0, -30]), (1.6, Z))},
        'lantern': {'rotation': pose((0, Z), (0.3, [40, 0, 0]), (0.6, [96, 0, 0]), (1.0, [112, 0, 0]), (1.3, [100, 0, 0]), (1.6, Z)),
                    'position': pose((0, Z), (0.6, [1.8, 4, -3]), (1.0, [2.2, 6, -5]), (1.3, [2.0, 5, -4]), (1.6, Z))},
        'body': {'rotation': pose((0, Z), (0.6, [6, -10, 0]), (1.0, [-8, -12, 0]), (1.6, Z))},
        'head': {'rotation': pose((0, Z), (0.6, [8, 6, 0]), (1.0, [-4, 0, 0]), (1.6, Z))},
        'root': {'position': pose((0, Z), (1.0, [0, 0, -1.0]), (1.6, Z))}}, rest(*LEGS, L=1.6))
    # key cast: the keys snatched from the belt and flung (release at 0.6 s)
    cast = merge(chains(1.2, amp=6), {
        'right_arm': {'rotation': pose((0, Z), (0.15, [-20, 0, 10]), (0.4, [-50, 0, 30]), (0.6, [120, 0, 10]), (0.8, [80, 0, 6]), (1.2, Z))},
        'left_arm': {'rotation': pose((0, Z), (0.4, [30, 0, -14]), (0.6, [-30, 0, -10]), (1.2, Z))},
        'body': {'rotation': pose((0, Z), (0.4, [8, 30, 0]), (0.6, [-14, -30, 0]), (0.8, [-10, -20, 0]), (1.2, Z))},
        'head': {'rotation': pose((0, Z), (0.4, [0, -24, 0]), (0.6, [-4, 20, 0]), (1.2, Z))},
        'root': {'position': pose((0, Z), (0.4, [0, 0, 0.8]), (0.6, [0, 0, -1.6]), (1.2, Z))},
        'right_leg': {'rotation': pose((0, Z), (0.4, [-14, 0, 0]), (0.6, [20, 0, 0]), (1.2, Z))},
        'left_leg': {'rotation': pose((0, Z), (0.4, [14, 0, 0]), (0.6, [-18, 0, 0]), (1.2, Z))}}, rest('lantern', L=1.2))

    def snap(chain, side):
        """A chain parts: it jerks back, he staggers toward it."""
        return merge(chains(1.0, amp=2), {
            chain: {'rotation': pose((0, Z), (0.1, [-70, 0, 30 * side]), (0.4, [-30, 0, 10 * side]), (1.0, Z))},
            'body': {'rotation': pose((0, Z), (0.1, [14, 18 * side, 10 * side]), (0.5, [6, 8 * side, 4 * side]), (1.0, Z))},
            'head': {'rotation': pose((0, Z), (0.1, [20, -16 * side, 0]), (1.0, Z))},
            'left_arm': {'rotation': pose((0, Z), (0.1, [-30, 0, -26]), (1.0, Z))},
            'right_arm': {'rotation': pose((0, Z), (0.1, [-30, 0, 26]), (1.0, Z))},
            'root': {'position': pose((0, Z), (0.15, [0.8 * side, 0, 1.4]), (1.0, Z))},
            'lantern': {'rotation': pose((0, Z), (0.15, [30, 0, 10 * side]), (0.5, [-14, 0, -6 * side]), (1.0, Z))}}, rest(*LEGS, L=1.0))
    # unkept: he reaches back over his shoulders, tears the chains free and brings them forward over his head (2.4 s)
    unkept = {
        'right_arm': {'rotation': pose((0, Z), (0.6, [170, 0, 20]), (1.0, [190, 0, 20]), (1.5, [110, 0, 30]), (2.0, [40, 0, 20]), (2.4, [20, 0, 10]))},
        'left_arm': {'rotation': pose((0, Z), (0.6, [170, 0, -20]), (1.0, [190, 0, -20]), (1.5, [110, 0, -30]), (2.0, [40, 0, -20]), (2.4, [20, 0, -10]))},
        'body': {'rotation': pose((0, Z), (0.6, [14, 0, 0]), (1.0, [20, 0, 0]), (1.5, [-24, 0, 0]), (2.0, [-10, 0, 0]), (2.4, [-8, 0, 0]))},
        'head': {'rotation': pose((0, Z), (0.6, [30, 0, 0]), (1.5, [-6, 0, 0]), (2.4, [6, 0, 0]))},
        'chain_c': {'rotation': pose((0, Z), (1.0, [-20, 0, 0]), (1.5, [150, 0, 0]), (2.0, [60, 0, 0]), (2.4, [30, 0, 0]))},
        'chain_r': {'rotation': pose((0, Z), (1.0, [-20, 0, 10]), (1.5, [140, 0, 30]), (2.0, [50, 0, 20]), (2.4, [24, 0, 10]))},
        'chain_l': {'rotation': pose((0, Z), (1.0, [-20, 0, -10]), (1.5, [140, 0, -30]), (2.0, [50, 0, -20]), (2.4, [24, 0, -10]))},
        'root': {'position': pose((0, Z), (1.0, [0, 0.6, 0]), (1.5, [0, -1.4, 0]), (2.4, [0, -0.6, 0]))},
        'left_leg': {'rotation': pose((0, Z), (1.5, [16, 0, -6]), (2.4, [8, 0, -4]))},
        'right_leg': {'rotation': pose((0, Z), (1.5, [-14, 0, 6]), (2.4, [-6, 0, 4]))},
        'lantern': {'rotation': pose((0, Z), (1.0, [-20, 0, 0]), (1.5, [30, 0, 0]), (2.4, [10, 0, 0]))}}
    # flail (Unkept): the chains whipped overhead and down (hit 0.75 s)
    flail = {
        'right_arm': {'rotation': pose((0, [20, 0, 10]), (0.4, [170, 0, 20]), (0.75, [30, 0, 10]), (1.4, [20, 0, 10]))},
        'left_arm': {'rotation': pose((0, [20, 0, -10]), (0.4, [150, 0, -20]), (0.75, [40, 0, -10]), (1.4, [20, 0, -10]))},
        'body': {'rotation': pose((0, [-8, 0, 0]), (0.4, [14, 0, 0]), (0.75, [-30, 0, 0]), (1.0, [-24, 0, 0]), (1.4, [-8, 0, 0]))},
        'head': {'rotation': pose((0, [6, 0, 0]), (0.4, [20, 0, 0]), (0.75, [-10, 0, 0]), (1.4, [6, 0, 0]))},
        'chain_c': {'rotation': pose((0, [30, 0, 0]), (0.4, [-60, 0, 0]), (0.75, [200, 0, 0]), (1.0, [150, 0, 0]), (1.4, [30, 0, 0]))},
        'chain_r': {'rotation': pose((0, [24, 0, 10]), (0.4, [-50, 0, 20]), (0.75, [190, 0, 20]), (1.0, [140, 0, 20]), (1.4, [24, 0, 10]))},
        'chain_l': {'rotation': pose((0, [24, 0, -10]), (0.4, [-50, 0, -20]), (0.75, [190, 0, -20]), (1.0, [140, 0, -20]), (1.4, [24, 0, -10]))},
        'root': {'position': pose((0, Z), (0.4, [0, 0, 0.8]), (0.75, [0, -1.0, -2.0]), (1.4, Z))},
        'left_leg': {'rotation': pose((0, Z), (0.75, [22, 0, 0]), (1.4, Z))},
        'right_leg': {'rotation': pose((0, Z), (0.75, [-18, 0, 0]), (1.4, Z))},
        'lantern': {'rotation': pose((0, [10, 0, 0]), (0.4, [-30, 0, 0]), (0.75, [50, 0, 0]), (1.4, [10, 0, 0]))}}
    # haul (Unkept): a chain wound back over the shoulder, then yanked (the pull at 0.9 s)
    haul = merge(rest('lantern', L=1.6), {
        'right_arm': {'rotation': pose((0, [20, 0, 10]), (0.5, [-40, 0, 40]), (0.9, [80, 0, 10]), (1.1, [-30, 0, 20]), (1.6, [20, 0, 10]))},
        'left_arm': {'rotation': pose((0, [20, 0, -10]), (0.5, [40, 0, -20]), (0.9, [-20, 0, -10]), (1.6, [20, 0, -10]))},
        'body': {'rotation': pose((0, [-8, 0, 0]), (0.5, [6, 34, 0]), (0.9, [-16, -20, 0]), (1.1, [10, -30, 0]), (1.6, [-8, 0, 0]))},
        'chain_r': {'rotation': pose((0, [24, 0, 10]), (0.5, [-60, 0, 50]), (0.9, [120, 0, 10]), (1.1, [60, 0, 0]), (1.6, [24, 0, 10]))},
        'chain_c': {'rotation': wave([10, 0, 6], 1.6, base=(30, 0, 0))}, 'chain_l': {'rotation': wave([10, 0, 6], 1.6, phase=1, base=(24, 0, -10))},
        'head': {'rotation': pose((0, [6, 0, 0]), (0.5, [0, -30, 0]), (0.9, [-4, 14, 0]), (1.6, [6, 0, 0]))},
        'root': {'position': pose((0, Z), (0.9, [0, 0, 1.2]), (1.1, [0, 0, 1.6]), (1.6, Z))},
        'left_leg': {'rotation': pose((0, Z), (0.9, [-20, 0, 0]), (1.6, Z))},
        'right_leg': {'rotation': pose((0, Z), (0.9, [16, 0, 0]), (1.6, Z))}})
    intro = merge({                                                                         # 2.6 s: the lantern lifted, the chains go taut
        'right_arm': {'rotation': pose((0, Z), (0.8, [60, 0, 6]), (1.4, [100, 0, 4]), (2.0, [100, 0, 4]), (2.6, Z))},
        'lantern': {'rotation': pose((0, Z), (0.8, [60, 0, 0]), (1.4, [102, 0, 0]), (2.0, [102, 0, 0]), (2.6, Z)),
                    'position': pose((0, Z), (1.4, [2.0, 5, -4]), (2.0, [2.0, 5, -4]), (2.6, Z))},
        'head': {'rotation': pose((0, Z), (0.8, [-14, 0, 0]), (1.4, [20, 0, 0]), (2.0, [24, 0, 0]), (2.6, Z))},
        'body': {'rotation': pose((0, Z), (1.4, [10, 0, 0]), (2.0, [12, 0, 0]), (2.6, Z))},
        'chain_c': {'rotation': pose((0, Z), (1.2, Z), (1.5, [-40, 0, 0]), (2.0, [-38, 0, 0]), (2.6, Z))},
        'chain_r': {'rotation': pose((0, Z), (1.2, Z), (1.5, [-36, 0, 24]), (2.0, [-34, 0, 22]), (2.6, Z))},
        'chain_l': {'rotation': pose((0, Z), (1.2, Z), (1.5, [-36, 0, -24]), (2.0, [-34, 0, -22]), (2.6, Z))}}, rest('left_arm', *LEGS, L=2.6))
    stagger = merge({'body': {'rotation': wave([3, 6, 4], 2.0, base=(-20, 0, 0))}, 'head': {'rotation': wave([5, 10, 6], 2.0, phase=1.0, base=(-18, 0, 0))},
                     'left_arm': {'rotation': wave([6, 0, 3], 2.0, base=(14, 0, -6))}, 'right_arm': {'rotation': wave([6, 0, 3], 2.0, phase=2.0, base=(14, 0, 6))},
                     'left_leg': {'rotation': hold([20, 0, -4], 2.0)}, 'right_leg': {'rotation': hold([-8, 0, 3], 2.0)},
                     'root': {'position': wave([0, 0.4, 0], 2.0, base=(0, -2.0, 0))}, 'lantern': {'rotation': wave([10, 0, 8], 2.0)}},
                    chains(2.0, amp=8, base=(10, 0, 0)))
    death = merge(fall(2.4), {'lantern': {'rotation': pose((0, Z), (1.0, [40, 0, 0]), (1.6, [80, 0, 20]), (2.4, [86, 0, 24]))}},
                  chains(2.4, amp=0, base=(0, 0, 0)))
    return [
        A('intro', 2.6, False, intro),
        A('idle', 3.0, True, idle),
        A('idle_watch', 4.2, True, watch),
        A('walk', 1.3, True, walk),
        A('run', 0.8, True, run),
        A('chain_sweep', 1.6, False, sweep),
        A('lantern_flare', 1.6, False, flare),
        A('key_cast', 1.2, False, cast),
        A('snap_c', 1.0, False, snap('chain_c', 0)),
        A('snap_r', 1.0, False, snap('chain_r', 1)),
        A('snap_l', 1.0, False, snap('chain_l', -1)),
        A('unkept', 2.4, False, unkept),
        A('flail', 1.4, False, flail),
        A('haul', 1.6, False, haul),
        A('hurt', 0.5, False, merge(flinch(), chains(0.5, amp=6))),
        A('stagger', 2.0, True, stagger),
        A('death', 2.4, 'hold', death),
    ]


ANIMS = {'frostbound_prisoner': prisoner, 'cellmaster': cellmaster}

if __name__ == '__main__':
    import frozen_models as F
    for k, f in ANIMS.items():
        names = {b['name'] for b in F.MODELS[k]().g['bones']}
        cl = f()
        bad = sorted({b for _, _, _, bones in cl for b in bones if b not in names})
        print(k, len(cl), 'clips', 'MISSING BONES %s' % bad if bad else 'bones ok')
