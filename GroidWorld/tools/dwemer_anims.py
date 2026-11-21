"""The Dwemer constructs' animations, built as Blockbench keyframes by tools/bb_dwemer.py (Blockbench editor coordinates: degrees, pixels).

Each mob's function returns [(name, seconds, loop, bones)]; bones maps a bone to channels (rotation, position, scale), each a list of
(time, [x, y, z]) or a dict {'keys': [...], 'interp': 'linear'} (default catmullrom). The base models' own animations come first (imported
from their files); these are added to them. Names here are the ones the entities play (memory/delve/dwemer)."""
import math

LIN = 'linear'


def spin(axis, length, turns=1.0, start=0.0):
    """A steady turn about one axis (linear keys every quarter turn so the interpolation never takes the short way round)."""
    n = max(4, int(round(abs(turns) * 4)))
    keys = []
    for i in range(n + 1):
        v = [0, 0, 0]
        v[axis] = start + 360.0 * turns * i / n
        keys.append((round(length * i / n, 4), v))
    return {'keys': keys, 'interp': LIN}


def wave(amp, length, cycles=1, phase=0.0, base=(0, 0, 0)):
    """A smooth oscillation: amp is [x, y, z] amplitudes; keys every eighth of a cycle; ends where it starts (seamless loops)."""
    keys = []
    steps = 8 * cycles
    for i in range(steps + 1):
        t = length * i / steps
        s = math.sin(2 * math.pi * cycles * i / steps + phase)
        keys.append((round(t, 4), [round(base[k] + amp[k] * s, 3) for k in range(3)]))
    return keys


def pose(*pts):
    """Explicit keys: pose((0, [..]), (0.2, [..]), ...)."""
    return [(round(t, 4), list(v)) for t, v in pts]


def hold(v, length):
    return [(0, list(v)), (length, list(v))]


def blockbench(bones):
    out = {}
    for bone, chans in bones.items():
        ks = []
        for ch, spec in chans.items():
            interp = 'catmullrom'
            if isinstance(spec, dict):
                interp, spec = spec.get('interp', interp), spec['keys']
            for t, v in spec:
                ks.append({'channel': ch, 'time': t, 'interpolation': interp, 'data_points': [{'x': v[0], 'y': v[1], 'z': v[2]}]})
        out[bone] = ks
    return out


def A(name, length, loop, bones):
    return (name, length, 'loop' if loop is True else ('hold' if loop == 'hold' else 'once'), bones)


# ================================================================ Aether Gyro ================================================================


# ================================================================ Brass Roller ================================================================

UNF = {'body': [0, 0, 0], 'leg': [0, -3, 0]}            # the standing pose: the ball on its wheels, four feet planted
LEGS = ('leg_fl', 'leg_fr', 'leg_bl', 'leg_br')
WALL = {'wall_l': [0, 90, 0], 'wall_r': [0, -90, 0], 'wall_top': [-90, 0, 0]}


def brass_roller():
    def legs(v, L):
        return {n: {'position': hold(v, L)} for n in LEGS}

    def standing(L, extra=None):
        b = {'body': {'position': hold(UNF['body'], L), 'rotation': hold([0, 0, 0], L)}}
        b.update(legs(UNF['leg'], L))
        b['shell_top'] = {'rotation': hold([-15, 0, 0], L)}
        b.update(extra or {})
        return b

    def walled(L, extra=None):
        b = standing(L)
        for k, v in WALL.items():
            b[k] = {'rotation': hold(v, L), 'scale': hold([1.5, 1.5, 1.5], L)}
        b.update(extra or {})
        return b

    def to_wall(L, rev=False):
        b = {}
        pts = lambda a, z: pose((0, a), (L, z)) if not rev else pose((0, z), (L, a))
        b['body'] = {'position': pts([0, 0, 0], [0, 0, 0])}
        for k, v in WALL.items():
            b[k] = {'rotation': pose((0, [0, 0, 0] if not rev else v), (L * 0.7, [x * 1.1 for x in v] if not rev else [x * 0.3 for x in v]),
                                     (L, v if not rev else [0, 0, 0])),
                    'scale': pts([1, 1, 1], [1.5, 1.5, 1.5])}
        b.update(legs(UNF['leg'], L))
        b['shell_top'] = {'rotation': hold([-15, 0, 0], L)}
        return b
    out = [
        A('idle', 3.0, True, {'body': {'rotation': wave([0, 0, 4], 3.0)}, 'core': {'scale': wave([0.15, 0.15, 0], 3.0, cycles=2, base=(1, 1, 1))}}),
        # the ball's turn comes from the ground it covers (ConstructRenderer); keyed here only as a sway so the bone is never blended back
        A('roll', 0.6, True, {'body': {'rotation': wave([0, 0, 3], 0.6)}, 'core': {'scale': wave([0.1, 0.1, 0], 0.6, base=(1, 1, 1))}}),
        A('bounce', 0.8, True, {'body': {'position': pose((0, [0, 0, 0]), (0.4, [0, 7, 0]), (0.8, [0, 0, 0])),
                                         'rotation': pose((0, [0, 0, 0]), (0.2, [0, 0, -6]), (0.6, [0, 0, 6]), (0.8, [0, 0, 0])),
                                         'scale': pose((0, [1.2, 0.8, 1.2]), (0.15, [0.9, 1.15, 0.9]), (0.4, [1, 1, 1]), (0.7, [0.95, 1.05, 0.95]),
                                                       (0.8, [1.2, 0.8, 1.2]))}}),
        A('unfold', 0.8, False, {'body': {'rotation': pose((0, [0, 0, 0]), (0.3, [0, 0, 8]), (0.6, [0, 0, -4]), (0.8, [0, 0, 0]))},
                                 'shell_top': {'rotation': pose((0, [0, 0, 0]), (0.6, [-25, 0, 0]), (0.8, [-15, 0, 0]))},
                                 **{n: {'position': pose((0, [0, 0, 0]), (0.5, [0, -4, 0]), (0.8, UNF['leg']))} for n in LEGS}}),
        A('fold', 0.6, False, {
                               'shell_top': {'rotation': pose((0, [-15, 0, 0]), (0.4, [0, 0, 0]))},
                               **{n: {'position': pose((0, UNF['leg']), (0.5, [0, 0, 0]))} for n in LEGS}}),
        A('stand', 2.0, True, standing(2.0, {'core': {'scale': wave([0.2, 0.2, 0], 2.0, base=(1, 1, 1))},
                                              'body': {'position': wave([0, 0.3, 0], 2.0, base=UNF['body'])}})),
        A('walk', 0.6, True, standing(0.6, {
            'leg_fl': {'position': hold(UNF['leg'], 0.6), 'rotation': wave([30, 0, 0], 0.6)}, 'leg_br': {'position': hold(UNF['leg'], 0.6), 'rotation': wave([30, 0, 0], 0.6)},
            'leg_fr': {'position': hold(UNF['leg'], 0.6), 'rotation': wave([30, 0, 0], 0.6, phase=math.pi)},
            'leg_bl': {'position': hold(UNF['leg'], 0.6), 'rotation': wave([30, 0, 0], 0.6, phase=math.pi)},
            'body': {'position': wave([0, 0.5, 0], 0.6, cycles=2, base=UNF['body'])}})),
        A('wall_form', 1.0, False, to_wall(1.0)),
        A('wall_hold', 2.0, True, walled(2.0, {'core': {'scale': wave([0.25, 0.25, 0], 2.0, base=(1, 1, 1))},
                                                'body': {'position': hold(UNF['body'], 2.0), 'rotation': wave([1, 0, 0.5], 2.0, cycles=2)}})),
        A('wall_shove', 0.8, False, walled(0.8, {'body': {'position': pose((0, [0, 0, 0]), (0.25, [0, 0, 3]), (0.45, [0, 0, -5]), (0.8, [0, 0, 0])),
                                                          'rotation': pose((0, [0, 0, 0]), (0.25, [-8, 0, 0]), (0.45, [10, 0, 0]), (0.8, [0, 0, 0]))}})),
        A('wall_break', 0.8, False, to_wall(0.8, rev=True)),
        A('ram', 0.8, False, {'body': {'rotation': pose((0, [0, 0, 0]), (0.2, [0, 0, 5]), (0.5, [0, 0, -5]), (0.8, [0, 0, 0])),
                                       'scale': pose((0, [1, 1, 1]), (0.2, [1.1, 0.9, 1.1]), (0.45, [0.95, 1.05, 0.95]), (0.8, [1, 1, 1])),
                                       'position': pose((0, [0, 0, 0]), (0.2, [0, 0, 2]), (0.5, [0, 1, -4]), (0.8, [0, 0, 0]))},
                              'wall_l': {'rotation': pose((0, [0, 0, 0]), (0.2, [0, 0, -12]), (0.8, [0, 0, 0]))},
                              'wall_r': {'rotation': pose((0, [0, 0, 0]), (0.2, [0, 0, 12]), (0.8, [0, 0, 0]))}}),
        A('spin', 1.2, False, standing(1.2, {'body': {'position': hold(UNF['body'], 1.2),
                                                       'rotation': {'keys': [(0, [0, 0, 0]), (0.2, [0, -30, 0]), (1.0, [0, 720, 0]), (1.2, [0, 720, 0])], 'interp': LIN}},
                                              'wall_l': {'rotation': pose((0, [0, 0, 0]), (0.25, [0, 0, -80]), (1.0, [0, 0, -80]), (1.2, [0, 0, 0]))},
                                              'wall_r': {'rotation': pose((0, [0, 0, 0]), (0.25, [0, 0, 80]), (1.0, [0, 0, 80]), (1.2, [0, 0, 0]))}})),
        A('split', 0.8, 'hold', {'body': {'scale': pose((0, [1, 1, 1]), (0.3, [1.3, 1.3, 1.3]), (0.5, [1.1, 1.1, 1.1]))},
                                 'shell_top': {'position': pose((0, [0, 0, 0]), (0.3, [0, 0, 0]), (0.8, [0, 5, 0])), 'rotation': pose((0.3, [0, 0, 0]), (0.8, [-40, 0, 20]))},
                                 'shell_bottom': {'rotation': pose((0.3, [0, 0, 0]), (0.8, [20, 0, -15]))},
                                 'core': {'scale': pose((0, [1, 1, 1]), (0.3, [2, 2, 2]), (0.8, [0, 0, 0]))}}),
    ]
    return out


# ================================================================ Clockwork Hound ================================================================


# ================================================================ Steam Sentry ================================================================

DOWN = [0, -12, 0]



# ================================================================ Bellows Tender ================================================================


# ================================================================ Arc Walker ================================================================


# ================================================================ minibosses (added to their base animations) ================================================================

def sphere_prime():
    # this model faces +Z (docs/MOB_ART.md, pitfall 1): arm forward -x, lean forward +x; its left arm is at -x (out: -z)
    arms_guard = {'left_arm': {'rotation': [-75, -25, 0]}, 'right_arm': {'rotation': [-75, 25, 0]},
                  'left_forearm': {'rotation': [-40, 0, 0]}, 'right_forearm': {'rotation': [-40, 0, 0]}}

    def guard(L, extra=None):
        b = {k: {'rotation': hold(v['rotation'], L)} for k, v in arms_guard.items()}
        b.update(extra or {})
        return b
    return [
        A('shield_raise', 0.4, False, {k: {'rotation': pose((0, [0, 0, 0]), (0.3, [x * 1.1 for x in v['rotation']]), (0.4, v['rotation']))}
                                        for k, v in arms_guard.items()}),
        A('guard', 2.0, True, guard(2.0, {'torso': {'rotation': wave([2, 3, 0], 2.0, base=(8, 0, 0))}, 'root': {'position': wave([0, 0.4, 0], 2.0)}})),
        A('shield_bash', 0.8, False, guard(0.8, {'torso': {'rotation': pose((0, [8, 0, 0]), (0.25, [-10, 0, 0]), (0.4, [20, 0, 0]), (0.8, [8, 0, 0]))},
                                                 'root': {'position': pose((0, [0, 0, 0]), (0.25, [0, 0, 2]), (0.4, [0, 0, -5]), (0.8, [0, 0, 0]))}})),
        A('blade_whirl', 1.2, False, {'torso': {'rotation': {'keys': [(0, [0, 0, 0]), (0.15, [0, -40, 0]), (1.0, [0, 680, 0]), (1.2, [0, 720, 0])], 'interp': LIN}},
                                      'left_arm': {'rotation': pose((0, [0, 0, 0]), (0.15, [0, 0, -80]), (1.0, [0, 0, -80]), (1.2, [0, 0, 0]))},
                                      'right_arm': {'rotation': pose((0, [0, 0, 0]), (0.15, [0, 0, 80]), (1.0, [0, 0, 80]), (1.2, [0, 0, 0]))}}),
        A('volley', 1.6, False, {'left_arm': {'rotation': pose((0, [0, 0, 0]), (0.3, [-85, 0, 0]), (1.3, [-85, 0, 0]), (1.6, [0, 0, 0]))},
                                 'left_forearm': {'rotation': pose((0, [0, 0, 0]), (0.3, [-10, 0, 0]), (0.45, [-4, 0, 0]), (0.6, [-10, 0, 0]), (0.85, [-4, 0, 0]),
                                                                   (1.0, [-10, 0, 0]), (1.2, [-4, 0, 0]), (1.6, [0, 0, 0]))},
                                 'torso': {'rotation': pose((0, [0, 0, 0]), (0.3, [0, -25, 0]), (1.3, [0, -25, 0]), (1.6, [0, 0, 0]))}}),
        A('vent', 1.5, False, {'prime_stacks': {'scale': pose((0, [1, 1, 1]), (0.3, [1.2, 1.3, 1.2]), (1.2, [1.2, 1.3, 1.2]), (1.5, [1, 1, 1]))},
                               'torso': {'rotation': pose((0, [0, 0, 0]), (0.3, [20, 0, 0]), (1.2, [20, 0, 0]), (1.5, [0, 0, 0]))},
                               'head': {'rotation': pose((0, [0, 0, 0]), (0.3, [25, 0, 0]), (1.2, [25, 0, 0]), (1.5, [0, 0, 0]))}}),
        A('overdrive', 1.0, False, {'prime_crest': {'scale': pose((0, [1, 1, 1]), (0.4, [1.4, 1.6, 1.4]), (1.0, [1, 1, 1]))},
                                    'prime_core': {'scale': pose((0, [1, 1, 1]), (0.4, [1.5, 1.5, 1.2]), (1.0, [1, 1, 1]))},
                                    'torso': {'rotation': pose((0, [0, 0, 0]), (0.3, [-20, 0, 0]), (1.0, [0, 0, 0]))},
                                    'left_arm': {'rotation': pose((0, [0, 0, 0]), (0.3, [0, 0, -40]), (1.0, [0, 0, 0]))},
                                    'right_arm': {'rotation': pose((0, [0, 0, 0]), (0.3, [0, 0, 40]), (1.0, [0, 0, 0]))}}),
        A('stagger', 1.0, False, {'torso': {'rotation': pose((0, [0, 0, 0]), (0.15, [-25, 10, 0]), (0.5, [15, -5, 0]), (1.0, [0, 0, 0]))},
                                  'head': {'rotation': pose((0, [0, 0, 0]), (0.15, [-20, 0, 0]), (1.0, [0, 0, 0]))},
                                  'root': {'position': pose((0, [0, 0, 0]), (0.15, [0, 0, 4]), (1.0, [0, 0, 0]))}}),
        A('death', 2.0, 'hold', {'torso': {'rotation': pose((0, [0, 0, 0]), (0.6, [-20, 0, 0]), (1.6, [70, 0, 15]))},
                                 'head': {'rotation': pose((0, [0, 0, 0]), (1.6, [30, 0, 0]))},
                                 'root': {'position': pose((0, [0, 0, 0]), (1.6, [0, -8, 0]))},
                                 'left_arm': {'rotation': pose((0, [0, 0, 0]), (1.6, [20, 0, -30]))}, 'right_arm': {'rotation': pose((0, [0, 0, 0]), (1.6, [20, 0, 30]))}}),
    ]


def spider_queen():
    return [
        A('hatch_open', 1.0, False, {'queen_hatch': {'rotation': pose((0, [0, 0, 0]), (0.7, [105, 0, 0]), (1.0, [95, 0, 0]))},
                                     'queen_bay': {'rotation': pose((0, [0, 0, 0]), (0.3, [-4, 0, 0]), (1.0, [0, 0, 0]))}}),
        A('hatch_close', 0.6, False, {'queen_hatch': {'rotation': pose((0, [95, 0, 0]), (0.5, [-5, 0, 0]), (0.6, [0, 0, 0]))}}),
        A('birth', 1.6, False, {'queen_hatch': {'rotation': pose((0, [0, 0, 0]), (0.4, [100, 0, 0]), (1.3, [100, 0, 0]), (1.6, [0, 0, 0]))},
                                'body': {'rotation': wave([2, 0, 3], 1.6, cycles=6), 'position': pose((0, [0, 0, 0]), (0.5, [0, -2, 0]), (1.3, [0, -2, 0]), (1.6, [0, 0, 0]))},
                                'queen_forge': {'scale': pose((0, [1, 1, 1]), (0.8, [1.2, 1.4, 1.2]), (1.6, [1, 1, 1]))}}),
        A('weld', 1.5, True, {'queen_welder_l': {'rotation': wave([20, 10, 0], 1.5, cycles=2, base=(-40, 0, 0))},
                              'queen_welder_r': {'rotation': wave([20, -10, 0], 1.5, cycles=2, phase=math.pi, base=(-40, 0, 0))},
                              'body': {'rotation': hold([10, 0, 0], 1.5)}}),
        A('crown_pulse', 1.0, False, {'queen_crown': {'scale': pose((0, [1, 1, 1]), (0.3, [1.3, 1.3, 1.3]), (0.6, [0.95, 0.95, 0.95]), (1.0, [1, 1, 1])),
                                                      'rotation': pose((0, [0, 0, 0]), (0.3, [-15, 0, 0]), (1.0, [0, 0, 0]))},
                                      'body': {'rotation': pose((0, [0, 0, 0]), (0.3, [-8, 0, 0]), (1.0, [0, 0, 0]))}}),
        A('forge_drop', 1.2, False, {'all': {'position': pose((0, [0, 0, 0]), (0.4, [0, -4, 0]), (0.9, [0, -4, 0]), (1.2, [0, 0, 0]))},
                                     'queen_forge': {'position': pose((0, [0, 0, 0]), (0.4, [0, -1.5, 0]), (0.9, [0, -1.5, 0]), (1.2, [0, 0, 0]))}}),
        A('rear_slam', 1.2, False, {'body': {'rotation': pose((0, [0, 0, 0]), (0.45, [35, 0, 0]), (0.6, [-12, 0, 0]), (1.2, [0, 0, 0]))},
                                    'all': {'position': pose((0, [0, 0, 0]), (0.45, [0, 3, 2]), (0.6, [0, -1, -2]), (1.2, [0, 0, 0]))},
                                    'right_arm': {'rotation': pose((0, [0, 0, 0]), (0.45, [60, 0, 0]), (0.6, [-25, 0, 0]), (1.2, [0, 0, 0]))},
                                    'left_arm': {'rotation': pose((0, [0, 0, 0]), (0.45, [60, 0, 0]), (0.6, [-25, 0, 0]), (1.2, [0, 0, 0]))}}),
        A('skitter_back', 0.5, True, {**{n: {'rotation': wave([0, 18, 10], 0.5, phase=(i % 2) * math.pi)} for i, n in enumerate(['leg1', 'leg2', 'leg3', 'leg4', 'leg5', 'leg6'])},
                                      'all': {'position': wave([0, 0.6, 0], 0.5, cycles=2)}, 'body': {'rotation': hold([-6, 0, 0], 0.5)}}),
        A('death', 2.0, 'hold', {'all': {'position': pose((0, [0, 0, 0]), (1.2, [0, -6, 0]))},
                                 'body': {'rotation': pose((0, [0, 0, 0]), (1.2, [10, 0, 15]))},
                                 'queen_hatch': {'rotation': pose((0, [0, 0, 0]), (1.0, [120, 0, 0]))},
                                 'queen_crown': {'rotation': pose((0, [0, 0, 0]), (1.4, [40, 0, 0]))}}),
    ]


def steam_ballista():
    anchors = ['ballista_anchor%d' % i for i in range(4)]

    def anchored(L, extra=None):
        b = {a: {'position': hold([0, -5, 0], L)} for a in anchors}
        b['all'] = {'position': hold([0, -1, 0], L)}
        b.update(extra or {})
        return b
    return [
        A('anchor_down', 0.8, False, {**{a: {'position': pose((0, [0, 0, 0]), (0.5, [0, -6, 0]), (0.8, [0, -5, 0]))} for a in anchors},
                                      'all': {'position': pose((0, [0, 0, 0]), (0.5, [0, -1.5, 0]), (0.8, [0, -1, 0]))}}),
        A('anchor_up', 0.6, False, {**{a: {'position': pose((0, [0, -5, 0]), (0.6, [0, 0, 0]))} for a in anchors},
                                    'all': {'position': pose((0, [0, -1, 0]), (0.6, [0, 0, 0]))}}),
        A('aim', 1.0, True, anchored(1.0, {'ballista_swivel': {'rotation': wave([0, 4, 0], 1.0)}, 'ballista': {'rotation': wave([2, 0, 0], 1.0, cycles=2, base=(4, 0, 0))}})),
        A('fire', 0.6, False, anchored(0.6, {'ballista': {'position': pose((0, [0, 0, 0]), (0.05, [0, 0, 3]), (0.4, [0, 0, 0])),
                                                          'rotation': pose((0, [4, 0, 0]), (0.05, [12, 0, 0]), (0.4, [4, 0, 0]))},
                                             'ballista_bolt': {'position': pose((0, [0, 0, 0]), (0.05, [0, 0, -40]), (0.06, [0, 0, 8])),
                                                               'scale': pose((0, [1, 1, 1]), (0.05, [1, 1, 1]), (0.06, [0, 0, 0]), (0.6, [0, 0, 0]))}})),
        A('reload', 1.2, False, anchored(1.2, {'ballista_bolt': {'position': pose((0, [0, 0, 8]), (0.9, [0, 0, 0]), (1.2, [0, 0, 0])),
                                                                 'scale': pose((0, [0, 0, 0]), (0.15, [1, 1, 1]))},
                                               'ballista_boiler': {'scale': wave([0.06, 0.08, 0.06], 1.2, cycles=3, base=(1, 1, 1))}})),
        A('vent', 1.5, False, {'ballista_boiler': {'scale': pose((0, [1, 1, 1]), (0.3, [1.2, 1.25, 1.2]), (1.2, [1.15, 1.2, 1.15]), (1.5, [1, 1, 1])),
                                                   'rotation': wave([3, 0, 3], 1.5, cycles=8)},
                               'body': {'rotation': wave([2, 0, 2], 1.5, cycles=8)}, 'all': {'position': pose((0, [0, 0, 0]), (0.3, [0, -1, 0]), (1.5, [0, 0, 0]))}}),
        A('sweep', 1.6, False, anchored(1.6, {'ballista_swivel': {'rotation': pose((0, [0, -60, 0]), (1.6, [0, 60, 0]))}})),
        A('scatter', 0.9, False, anchored(0.9, {'ballista': {'position': pose((0, [0, 0, 0]), (0.05, [0, 0, 2.5]), (0.25, [0, 0, 0]), (0.35, [0, 0, 2.5]),
                                                                               (0.55, [0, 0, 0]), (0.65, [0, 0, 2.5]), (0.9, [0, 0, 0]))},
                                                'ballista_swivel': {'rotation': pose((0, [0, -15, 0]), (0.3, [0, 0, 0]), (0.6, [0, 15, 0]), (0.9, [0, 0, 0]))}})),
        A('death', 1.6, 'hold', {'all': {'position': pose((0, [0, 0, 0]), (1.0, [0, -5, 0]))}, 'body': {'rotation': pose((0, [0, 0, 0]), (1.0, [0, 0, 18]))},
                                 'ballista': {'rotation': pose((0, [0, 0, 0]), (0.8, [-25, 0, 10]))}, 'ballista_boiler': {'scale': pose((0, [1, 1, 1]), (0.3, [1.3, 1.3, 1.3]), (0.6, [0.9, 0.9, 0.9]))}}),
    ]


def arbiter():
    """Blockbench editor signs (what GeckoLib plays): an arm or leg swings forward at +x, a forearm bends at +x, the body leans forward at -x,
    the left arm lifts outward at +z (the right at -z), the left shoulder comes forward at +y. Every move uses the whole body: a wind-up
    against the strike, forearms that lag and snap, a stride, the head on its target, and a settle after."""
    Z = [0, 0, 0]
    OUT = {'left': 1, 'right': -1}
    OTHER = {'left': 'right', 'right': 'left'}

    def thrust(side, L=0.9):
        o, z, tw = OTHER[side], OUT[side], (1 if side == 'left' else -1)
        return {
            side + '_arm': {'rotation': pose((0, Z), (0.22, [-30, 0, 6 * z]), (0.36, [-38, 0, 8 * z]), (0.46, [80, -12 * tw, 0]), (0.6, [76, -12 * tw, 0]),
                                             (0.75, [34, -4 * tw, 2 * z]), (L, Z))},
            side + '_forearm': {'rotation': pose((0, Z), (0.22, [70, 0, 0]), (0.36, [85, 0, 0]), (0.46, [0, 0, 0]), (0.6, [6, 0, 0]), (0.75, [35, 0, 0]), (L, Z))},
            o + '_arm': {'rotation': pose((0, Z), (0.3, [25, 0, 10 * OUT[o]]), (0.46, [-20, 0, 14 * OUT[o]]), (0.75, [-6, 0, 6 * OUT[o]]), (L, Z))},
            o + '_forearm': {'rotation': pose((0, Z), (0.3, [40, 0, 0]), (0.46, [55, 0, 0]), (L, Z))},
            'body': {'rotation': pose((0, Z), (0.3, [6, -12 * tw, 0]), (0.46, [-10, 10 * tw, 0]), (0.65, [-8, 8 * tw, 0]), (L, Z))},
            'chest': {'rotation': pose((0, Z), (0.3, [3, -5 * tw, 0]), (0.46, [-4, 5 * tw, 0]), (L, Z))},
            'head': {'rotation': pose((0, Z), (0.3, [0, 16 * tw, 0]), (0.46, [8, -14 * tw, 0]), (L, Z))},
            side + '_leg': {'rotation': pose((0, Z), (0.36, [-8, 0, 0]), (0.46, [28, 0, 0]), (0.7, [24, 0, 0]), (L, Z))},
            o + '_leg': {'rotation': pose((0, Z), (0.46, [-22, 0, 0]), (0.7, [-18, 0, 0]), (L, Z))},
            'automaton': {'position': pose((0, Z), (0.3, [0, 0.5, 1.5]), (0.46, [0, -2, -4]), (0.7, [0, -1.5, -3.5]), (L, Z))},
        }

    def stride(t0, t1, n, amp=30):
        """Running legs between t0 and t1: n steps, starting and ending still."""
        pl, pr = [(0, Z), (t0, Z)], [(0, Z), (t0, Z)]
        for k in range(1, n + 1):
            t = t0 + (t1 - t0) * k / (n + 1)
            sgn = 1 if k % 2 else -1
            pl.append((t, [amp * sgn, 0, 0]))
            pr.append((t, [-amp * sgn, 0, 0]))
        pl.append((t1, Z)); pr.append((t1, Z))
        return {'left_leg': {'rotation': pose(*pl)}, 'right_leg': {'rotation': pose(*pr)}}

    charge = {'left_arm': {'rotation': pose((0, Z), (0.3, [-25, 0, 10]), (0.45, [60, -6, 0]), (1.1, [62, -6, 0]), (1.25, [40, 0, 6]), (1.4, Z))},
              'right_arm': {'rotation': pose((0, Z), (0.3, [-25, 0, -10]), (0.45, [60, 6, 0]), (1.1, [62, 6, 0]), (1.25, [40, 0, -6]), (1.4, Z))},
              'left_forearm': {'rotation': pose((0, Z), (0.3, [60, 0, 0]), (0.45, [8, 0, 0]), (1.1, [8, 0, 0]), (1.4, Z))},
              'right_forearm': {'rotation': pose((0, Z), (0.3, [60, 0, 0]), (0.45, [8, 0, 0]), (1.1, [8, 0, 0]), (1.4, Z))},
              'body': {'rotation': pose((0, Z), (0.3, [8, 0, 0]), (0.45, [-22, 0, 0]), (1.1, [-24, 0, 0]), (1.25, [-6, 0, 0]), (1.4, Z))},
              'head': {'rotation': pose((0, Z), (0.45, [16, 0, 0]), (1.1, [16, 0, 0]), (1.4, Z))},
              'automaton': {'position': pose((0, Z), (0.3, [0, -1.5, 2]), (0.45, [0, -1, -3]), (0.8, [0, -0.5, -8]), (1.1, [0, -1, -10]), (1.4, Z))}}
    charge.update(stride(0.45, 1.1, 5, 34))

    return [
        A('lance_thrust_l', 0.9, False, thrust('left')),
        A('lance_thrust_r', 0.9, False, thrust('right')),
        A('lance_charge', 1.4, False, charge),
        A('steam_breath', 1.8, False, {
            'head': {'rotation': pose((0, Z), (0.4, [24, 0, 0]), (0.6, [-10, 0, 0]), (1.0, [-8, -14, 0]), (1.4, [-8, 14, 0]), (1.6, [-6, 0, 0]), (1.8, Z))},
            'chest': {'rotation': pose((0, Z), (0.4, [12, 0, 0]), (0.6, [-14, 0, 0]), (1.5, [-12, 0, 0]), (1.8, Z))},
            'body': {'rotation': pose((0, Z), (0.4, [4, 0, 0]), (0.6, [-6, 0, 0]), (1.0, [-6, -8, 0]), (1.4, [-6, 8, 0]), (1.8, Z))},
            'left_arm': {'rotation': pose((0, Z), (0.4, [-22, 0, 22]), (0.6, [-14, 0, 16]), (1.5, [-14, 0, 16]), (1.8, Z))},
            'right_arm': {'rotation': pose((0, Z), (0.4, [-22, 0, -22]), (0.6, [-14, 0, -16]), (1.5, [-14, 0, -16]), (1.8, Z))},
            'left_forearm': {'rotation': pose((0, Z), (0.4, [40, 0, 0]), (1.5, [30, 0, 0]), (1.8, Z))},
            'right_forearm': {'rotation': pose((0, Z), (0.4, [40, 0, 0]), (1.5, [30, 0, 0]), (1.8, Z))},
            'automaton': {'position': pose((0, Z), (0.4, [0, 0.8, 1]), (0.6, [0, -1, -1]), (1.5, [0, -1, -1]), (1.8, Z))},
            'arbiter_tank': {'scale': pose((0, [1, 1, 1]), (0.4, [1.15, 1.15, 1.15]), (0.7, [0.92, 0.92, 0.92]), (1.8, [1, 1, 1]))}}),
        A('vent_fog', 1.4, False, {
            'arbiter_tank': {'rotation': wave([3, 0, 3], 1.4, cycles=7), 'scale': pose((0, [1, 1, 1]), (0.3, [1.2, 1.2, 1.2]), (1.4, [1, 1, 1]))},
            'left_arm': {'rotation': pose((0, Z), (0.25, [10, 0, 20]), (0.4, [-10, 0, 58]), (1.1, [-6, 0, 54]), (1.4, Z))},
            'right_arm': {'rotation': pose((0, Z), (0.25, [10, 0, -20]), (0.4, [-10, 0, -58]), (1.1, [-6, 0, -54]), (1.4, Z))},
            'left_forearm': {'rotation': pose((0, Z), (0.25, [50, 0, 0]), (0.4, [20, 0, 0]), (1.1, [25, 0, 0]), (1.4, Z))},
            'right_forearm': {'rotation': pose((0, Z), (0.25, [50, 0, 0]), (0.4, [20, 0, 0]), (1.1, [25, 0, 0]), (1.4, Z))},
            'chest': {'rotation': pose((0, Z), (0.25, [-8, 0, 0]), (0.4, [10, 0, 0]), (1.1, [8, 0, 0]), (1.4, Z))},
            'head': {'rotation': pose((0, Z), (0.25, [-10, 0, 0]), (0.4, [18, 0, 0]), (1.1, [14, 0, 0]), (1.4, Z))},
            'automaton': {'position': pose((0, Z), (0.25, [0, -2, 0]), (0.4, [0, 0.8, 0]), (1.1, [0, 0.5, 0]), (1.4, Z))}}),
        A('overpressure', 2.0, True, {
            'arbiter_tank': {'scale': wave([0.1, 0.1, 0.1], 2.0, cycles=6, base=(1.15, 1.15, 1.15))},
            'chest': {'rotation': wave([2, 0, 2.5], 2.0, cycles=10, base=(6, 0, 0))}, 'head': {'rotation': wave([4, 6, 0], 2.0, cycles=5, base=(-6, 0, 0))},
            'body': {'rotation': wave([0, 3, 0], 2.0, cycles=4, base=(-6, 0, 0))},
            'left_arm': {'rotation': wave([4, 0, 3], 2.0, cycles=8, base=(-14, 0, 26))},
            'right_arm': {'rotation': wave([4, 0, 3], 2.0, cycles=8, phase=1.5, base=(-14, 0, -26))},
            'left_forearm': {'rotation': wave([6, 0, 0], 2.0, cycles=8, base=(55, 0, 0))},
            'right_forearm': {'rotation': wave([6, 0, 0], 2.0, cycles=8, phase=1.5, base=(55, 0, 0))},
            'left_leg': {'rotation': hold([10, 0, 6], 2.0)}, 'right_leg': {'rotation': hold([-6, 0, -6], 2.0)},
            'automaton': {'position': wave([0, 0.3, 0], 2.0, cycles=10, base=(0, -1.5, 0))}}),
        A('stunned', 2.5, True, {
            'chest': {'rotation': wave([3, 0, 2], 2.5, base=(-22, 0, 0))}, 'body': {'rotation': wave([0, 4, 3], 2.5, base=(-10, 0, 0))},
            'head': {'rotation': wave([4, 12, 6], 2.5, base=(-28, 0, 0))},
            'left_arm': {'rotation': wave([6, 0, 3], 2.5, base=(18, 0, 6))}, 'right_arm': {'rotation': wave([6, 0, 3], 2.5, phase=2.0, base=(18, 0, -6))},
            'left_forearm': {'rotation': wave([8, 0, 0], 2.5, base=(10, 0, 0))}, 'right_forearm': {'rotation': wave([8, 0, 0], 2.5, phase=2.0, base=(10, 0, 0))},
            'left_leg': {'rotation': hold([24, 0, 4], 2.5)}, 'right_leg': {'rotation': hold([-10, 0, -4], 2.5)},
            'automaton': {'position': wave([0, 0.4, 0], 2.5, base=(0, -3, 0))}}),
        A('whirl', 1.4, False, {
            'body': {'rotation': {'keys': [(0, Z), (0.25, [0, 50, 0]), (1.15, [0, -720, 0]), (1.4, [0, -720, 0])], 'interp': LIN}},
            'left_arm': {'rotation': pose((0, Z), (0.25, [-10, 0, 40]), (0.4, [0, 0, 82]), (1.1, [0, 0, 82]), (1.25, [10, 0, 40]), (1.4, Z))},
            'right_arm': {'rotation': pose((0, Z), (0.25, [-10, 0, -40]), (0.4, [0, 0, -82]), (1.1, [0, 0, -82]), (1.25, [10, 0, -40]), (1.4, Z))},
            'left_forearm': {'rotation': pose((0, Z), (0.25, [40, 0, 0]), (0.4, [5, 0, 0]), (1.1, [5, 0, 0]), (1.4, Z))},
            'right_forearm': {'rotation': pose((0, Z), (0.25, [40, 0, 0]), (0.4, [5, 0, 0]), (1.1, [5, 0, 0]), (1.4, Z))},
            'chest': {'rotation': pose((0, Z), (0.25, [0, 18, 0]), (0.4, [-6, -10, 0]), (1.1, [-6, -10, 0]), (1.4, Z))},
            'head': {'rotation': pose((0, Z), (0.25, [0, -30, 0]), (1.15, [0, 20, 0]), (1.4, Z))},
            'automaton': {'position': pose((0, Z), (0.25, [0, -2, 0]), (0.4, [0, -1, 0]), (1.1, [0, -1, 0]), (1.4, Z))}}),
        A('death', 2.2, 'hold', {
            'automaton': {'position': pose((0, Z), (0.3, [0, 0.5, 0]), (1.0, [0, -9, 0]), (1.8, [0, -14, -4]), (2.2, [0, -14, -4]))},
            'left_leg': {'rotation': pose((0, Z), (1.0, [70, 0, 6]), (2.2, [80, 0, 8]))}, 'right_leg': {'rotation': pose((0, Z), (1.0, [70, 0, -6]), (2.2, [80, 0, -8]))},
            'body': {'rotation': pose((0, Z), (0.3, [8, 0, 0]), (1.0, [-10, 0, 4]), (1.8, [-55, 0, 6]), (2.2, [-58, 0, 6]))},
            'chest': {'rotation': pose((0, Z), (1.0, [-8, 0, 0]), (1.8, [-15, 0, 0]))},
            'head': {'rotation': pose((0, Z), (0.3, [20, 0, 0]), (1.8, [-30, 15, 10]))},
            'left_arm': {'rotation': pose((0, Z), (0.3, [-15, 0, 20]), (1.0, [20, 0, 10]), (1.8, [50, 0, 4]))},
            'right_arm': {'rotation': pose((0, Z), (0.3, [-15, 0, -20]), (1.0, [20, 0, -10]), (1.8, [50, 0, -4]))},
            'left_forearm': {'rotation': pose((0, Z), (1.0, [20, 0, 0]), (1.8, [5, 0, 0]))},
            'right_forearm': {'rotation': pose((0, Z), (1.0, [20, 0, 0]), (1.8, [5, 0, 0]))},
            'arbiter_tank': {'scale': pose((0, [1, 1, 1]), (0.3, [1.3, 1.3, 1.3]), (0.6, [0.95, 0.95, 0.95]))}}),
    ]


ANIMS = {'brass_roller': brass_roller, 'sphere_prime': sphere_prime, 'spider_queen': spider_queen, 'steam_ballista': steam_ballista, 'arbiter': arbiter}

if __name__ == '__main__':
    for k, f in ANIMS.items():
        print(k, len(f()), [a[0] for a in f()])
