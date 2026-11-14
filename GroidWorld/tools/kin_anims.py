"""Clips of ours for the Delve's wave-3 set mobs (tools/kin_models.py), added to each host's own animation file at export. Keyed in Blockbench
editor values (docs/MOB_ART.md pitfall 1); file_clips() writes them in file values (x and y rotation and x position negated) beside the host's.
Hosts face -z. A part hanging down from its pivot swings forward at +x (pitfall 10); one reaching forward (a jaw, a neck) lifts at +x."""
from dwemer_anims import LIN, blockbench, hold, pose, wave  # noqa: F401

Z = [0, 0, 0]


def clip(name, length, loop, bones):
    return (name, length, loop, bones)


def _file(spec, ch):
    out = {}
    if isinstance(spec, dict):
        spec = spec['keys']
    for t, v in spec:
        if ch == 'rotation':
            v = [-v[0], -v[1], v[2]]
        elif ch == 'position':
            v = [-v[0], v[1], v[2]]
        out['%g' % t] = {'vector': [round(x, 3) for x in v]}
    return out


def file_clips(vid):
    """Our clips for a mob in GeckoLib file form."""
    out = {}
    for name, length, loop, bones in ANIMS.get(vid, lambda: [])():
        a = {'animation_length': length, 'bones': {b: {ch: _file(sp, ch) for ch, sp in chans.items()} for b, chans in bones.items()}}
        if loop is True:
            a['loop'] = True
        elif loop == 'hold_on_last_frame':
            a['loop'] = 'hold_on_last_frame'
        out[name] = a
    return out


# ---------------------------------------------------------------- The Ancient Keep ----------------------------------------------------------------

def shriekwing():
    """Host clips: idle_hang (hanging from a ceiling), fly, fly_angry, shriek, hand_stop (a flinch). Ours: the dive, the death."""
    dive = {'body': {'rotation': pose((0, Z), (0.3, [22, 0, 0]), (0.45, [-38, 0, 0]), (0.6, [-20, 0, 0]), (0.8, Z))},
            'root': {'position': pose((0, Z), (0.3, [0, 3, 2]), (0.45, [0, -4, -6]), (0.8, Z))},
            'l_wing1': {'rotation': pose((0, Z), (0.3, [0, -55, 20]), (0.45, [0, 10, -25]), (0.8, Z))},
            'r_wing1': {'rotation': pose((0, Z), (0.3, [0, 55, -20]), (0.45, [0, -10, 25]), (0.8, Z))},
            'l_wing2': {'rotation': pose((0, Z), (0.3, [0, -40, 0]), (0.45, [0, 15, 0]), (0.8, Z))},
            'r_wing2': {'rotation': pose((0, Z), (0.3, [0, 40, 0]), (0.45, [0, -15, 0]), (0.8, Z))},
            'tail': {'rotation': pose((0, Z), (0.3, [-20, 0, 0]), (0.45, [25, 0, 0]), (0.8, Z))}}
    death = {'root': {'position': pose((0, Z), (0.4, [0, -4, 0]), (1.0, [0, -12, 0]), (1.4, [0, -12, 0]))},
             'body': {'rotation': pose((0, Z), (0.4, [20, 0, 30]), (1.0, [70, 0, 80]), (1.4, [70, 0, 80]))},
             'l_wing1': {'rotation': pose((0, Z), (0.4, [0, 0, 40]), (1.0, [0, -30, 10]), (1.4, [0, -30, 10]))},
             'r_wing1': {'rotation': pose((0, Z), (0.4, [0, 0, -40]), (1.0, [0, 30, -10]), (1.4, [0, 30, -10]))},
             'l_wing2': {'rotation': pose((0, Z), (1.0, [0, -60, 0]), (1.4, [0, -60, 0]))},
             'r_wing2': {'rotation': pose((0, Z), (1.0, [0, 60, 0]), (1.4, [0, 60, 0]))}}
    return [clip('dive', 0.8, False, dive), clip('death', 1.4, 'hold_on_last_frame', death)]


def resonant_custodian():
    """Host clips: idle_close, idle_open, walk, hurt1, hurt2, openup, close, open_cancel. Ours: slam (hits at 0.5 s), release (the
    shockwave at 0.3 s), death."""
    slam = {'head': {'rotation': pose((0, Z), (0.35, [14, 0, 0]), (0.5, [-30, 0, 0]), (0.7, [-26, 0, 0]), (1.0, Z))},
            'root': {'position': pose((0, Z), (0.35, [0, 1, 1]), (0.5, [0, -1, -2]), (1.0, Z))},
            'f_l_leg': {'rotation': pose((0, Z), (0.5, [-14, 0, 0]), (1.0, Z))}, 'f_r_leg': {'rotation': pose((0, Z), (0.5, [-14, 0, 0]), (1.0, Z))},
            'b_l_leg': {'rotation': pose((0, Z), (0.5, [10, 0, 0]), (1.0, Z))}, 'b_r_leg': {'rotation': pose((0, Z), (0.5, [10, 0, 0]), (1.0, Z))}}
    release = {'top_segment': {'position': pose((0, Z), (0.15, [0, -1.5, 0]), (0.3, [0, 4, 0]), (0.55, [0, 1, 0]), (1.0, Z))},
               'middle_segment': {'position': pose((0, Z), (0.15, [0, -1, 0]), (0.3, [0, 2, 0]), (1.0, Z))},
               'tip_rotate': {'rotation': pose((0, Z), (0.3, [0, 180, 0]), (1.0, [0, 360, 0]))},
               'root': {'position': pose((0, Z), (0.15, [0, -1.5, 0]), (0.35, [0, 0.5, 0]), (1.0, Z))}}
    death = {'head': {'rotation': pose((0, Z), (0.4, [8, 0, 6]), (1.2, [-82, 0, 10]), (1.6, [-80, 0, 10]))},
             'root': {'position': pose((0, Z), (0.4, [0, -1, 0]), (1.2, [0, -2.5, -1]), (1.6, [0, -2.5, -1]))},
             'f_l_leg': {'rotation': pose((0, Z), (1.2, [-60, 0, -20]), (1.6, [-60, 0, -20]))},
             'f_r_leg': {'rotation': pose((0, Z), (1.2, [-60, 0, 20]), (1.6, [-60, 0, 20]))}}
    return [clip('slam', 1.0, False, slam), clip('release', 1.0, False, release), clip('death', 1.6, 'hold_on_last_frame', death)]


LIE = [-82, 0, 0]




RIBS = [('left_rib', -1), ('left_rib2', -1), ('left_rib3', -1), ('left_rib4', -1), ('left_rib5', -1),
        ('right_rib', 1), ('right_rib2', 1), ('right_rib3', 1), ('right_rib4', 1), ('right_rib5', 1)]


def echo_reliquary():
    """Host clips: open, close, idle. Ours: raise (the ribs flare and the heart lifts as an echo rises, at 0.5 s), death (the ribs fall)."""
    raise_ = {b: {'rotation': pose((0, Z), (0.35, [0, 0, -8 * s]), (0.5, [0, 0, 28 * s]), (0.8, [0, 0, 20 * s]), (1.2, Z))} for b, s in RIBS}
    raise_['rib_cage'] = {'position': pose((0, Z), (0.35, [0, -0.5, 0]), (0.5, [0, 2, 0]), (1.2, Z))}
    death = {b: {'rotation': pose((0, Z), (0.3 + 0.05 * i, [0, 0, 20 * s]), (1.0 + 0.05 * i, [0, 0, 85 * s]), (1.6, [0, 0, 85 * s]))}
             for i, (b, s) in enumerate(RIBS)}
    death['rib_cage'] = {'position': pose((0, Z), (0.5, [0, 1, 0]), (1.2, [0, -4, 0]), (1.6, [0, -4, 0]))}
    return [clip('raise', 1.2, False, raise_), clip('death', 1.6, 'hold_on_last_frame', death)]


def hollowmaw():
    """Host clips: sacraphague_idle, sacraphague_walk, sacraphague_attack (a bite), sacraphague_spit. Ours: roar (the intro), devour (lunges,
    jaws shut at 0.5 s on what it caught, holds it to 1.0 s), swallow (gulps it down), stagger (held by code), death."""
    roar = {'neck1': {'rotation': pose((0, Z), (0.5, [-10, 0, 0]), (0.9, [32, 0, 0]), (1.6, [30, 0, 0]), (2.0, Z))},
            'jawdown1': {'rotation': pose((0, Z), (0.9, [-40, 0, 0]), (1.6, [-36, 0, 0]), (2.0, Z))},
            'jawup1': {'rotation': pose((0, Z), (0.9, [16, 0, 0]), (1.6, [14, 0, 0]), (2.0, Z))},
            'body1': {'rotation': pose((0, Z), (0.9, [10, 0, 0]), (1.6, [8, 0, 0]), (2.0, Z)),
                      'position': pose((0, Z), (0.5, [0, -1, 1]), (0.9, [0, 1.5, 1]), (2.0, Z))}}
    devour = {'neck1': {'rotation': pose((0, Z), (0.25, [18, 0, 0]), (0.45, [-28, 0, 0]), (1.0, [-24, 0, 0]), (1.4, Z))},
              'jawdown1': {'rotation': pose((0, Z), (0.3, [-45, 0, 0]), (0.5, [0, 0, 0]), (1.0, [-4, 0, 0]), (1.4, Z))},
              'jawup1': {'rotation': pose((0, Z), (0.3, [22, 0, 0]), (0.5, Z), (1.4, Z))},
              'body1': {'position': pose((0, Z), (0.25, [0, 0, 2]), (0.45, [0, -1, -5]), (1.0, [0, -1, -4]), (1.4, Z))}}
    swallow = {'neck1': {'rotation': pose((0, Z), (0.3, [14, 0, 0]), (0.55, [-8, 0, 0]), (0.8, [6, 0, 0]), (1.0, Z))},
               'jawdown1': {'rotation': pose((0, Z), (0.3, [-12, 0, 0]), (0.55, Z), (1.0, Z))},
               'body1': {'position': pose((0, Z), (0.55, [0, 1, 0]), (0.8, [0, -0.5, 0]), (1.0, Z))}}
    stagger = {'neck1': {'rotation': wave([4, 6, 3], 2.0, base=(-26, 0, 0))}, 'jawdown1': {'rotation': wave([6, 0, 0], 2.0, base=(-14, 0, 0))},
               'body1': {'position': wave([0, 0.5, 0], 2.0, base=(0, -2, 0))}}
    death = {'body1': {'position': pose((0, Z), (0.5, [0, 1, 0]), (1.4, [0, -9, 0]), (2.0, [0, -9, 0])),
                       'rotation': pose((0, Z), (1.4, [-8, 0, 14]), (2.0, [-8, 0, 14]))},
             'neck1': {'rotation': pose((0, Z), (0.5, [20, 0, 0]), (1.4, [-38, 0, 10]), (2.0, [-40, 0, 10]))},
             'jawdown1': {'rotation': pose((0, Z), (0.5, [-40, 0, 0]), (2.0, [-30, 0, 0]))}}
    return [clip('roar', 2.0, False, roar), clip('devour', 1.4, False, devour), clip('swallow', 1.0, False, swallow),
            clip('stagger', 2.0, True, stagger), clip('death', 2.0, 'hold_on_last_frame', death)]


# ---------------------------------------------------------------- The Labyrinth of Asterion ----------------------------------------------------------------

GUARD_L, GUARD_R = [70, 60, 10], [70, -60, -10]


def aspis_twin_shield():
    """Host clips: idle, walk, spew. Ours: guard (both shields turned to the front, held), guard_walk, bash (from the guard, both shields
    driven forward at 0.4 s), death."""
    guard = {'leftarm': {'rotation': pose((0, Z), (0.3, GUARD_L), (0.5, GUARD_L))}, 'rightarm': {'rotation': pose((0, Z), (0.3, GUARD_R), (0.5, GUARD_R))},
             'torso': {'rotation': pose((0, Z), (0.3, [-8, 0, 0]), (0.5, [-8, 0, 0]))}, 'head': {'rotation': pose((0, Z), (0.3, [6, 0, 0]), (0.5, [6, 0, 0]))}}
    gw = {'leftarm': {'rotation': hold(GUARD_L, 1.0)}, 'rightarm': {'rotation': hold(GUARD_R, 1.0)}, 'torso': {'rotation': wave([2, 3, 0], 1.0, base=(-8, 0, 0))},
          'head': {'rotation': hold([6, 0, 0], 1.0)}, 'leftleg': {'rotation': wave([22, 0, 0], 1.0)}, 'rightleg': {'rotation': wave([-22, 0, 0], 1.0)},
          'all': {'position': wave([0, -0.6, 0], 1.0, 2, phase=1.57)}}
    bash = {'leftarm': {'rotation': pose((0, GUARD_L), (0.25, [55, 70, 20]), (0.4, [92, 40, 0]), (0.6, [85, 45, 4]), (0.8, GUARD_L))},
            'rightarm': {'rotation': pose((0, GUARD_R), (0.25, [55, -70, -20]), (0.4, [92, -40, 0]), (0.6, [85, -45, -4]), (0.8, GUARD_R))},
            'torso': {'rotation': pose((0, [-8, 0, 0]), (0.25, [4, 0, 0]), (0.4, [-20, 0, 0]), (0.8, [-8, 0, 0]))},
            'all': {'position': pose((0, Z), (0.25, [0, 0, 1.5]), (0.4, [0, -0.5, -4]), (0.8, Z))},
            'leftleg': {'rotation': pose((0, Z), (0.4, [-24, 0, 0]), (0.8, Z))}, 'rightleg': {'rotation': pose((0, Z), (0.4, [18, 0, 0]), (0.8, Z))}}
    death = {'all': {'position': pose((0, Z), (0.4, [0, -2, 0]), (1.0, [0, -14, 6]), (1.6, [0, -16, 8]))},
             'torso': {'rotation': pose((0, Z), (0.4, [-14, 0, 0]), (1.0, [60, 0, 8]), (1.6, [80, 0, 10]))},
             'leftarm': {'rotation': pose((0, Z), (1.0, [-40, 0, 30]), (1.6, [-50, 0, 40]))}, 'rightarm': {'rotation': pose((0, Z), (1.0, [-40, 0, -30]), (1.6, [-50, 0, -40]))},
             'leftleg': {'rotation': pose((0, Z), (1.0, [80, 0, 0]), (1.6, [85, 0, 0]))}, 'rightleg': {'rotation': pose((0, Z), (1.0, [76, 0, 0]), (1.6, [82, 0, 0]))}}
    return [clip('guard', 0.5, 'hold_on_last_frame', guard), clip('guard_walk', 1.0, True, gw), clip('bash', 0.8, False, bash),
            clip('death', 1.6, 'hold_on_last_frame', death)]


def stymphalian_harpy():
    """Host clips: idle, walk. Ours: fly (wings beating, legs trailing), volley (wings swept forward, shedding feathers at 0.5 s), death."""
    fly = {'leftwing': {'rotation': wave([0, 32, 0], 0.6)}, 'rightwing': {'rotation': wave([0, -32, 0], 0.6)},
           'leftleg': {'rotation': hold([-30, 0, 0], 0.6)}, 'rightleg': {'rotation': hold([-30, 0, 0], 0.6)},
           'torso': {'rotation': wave([3, 0, 0], 0.6, phase=1.0, base=(12, 0, 0))}, 'all': {'position': wave([0, 1.2, 0], 0.6, phase=1.57)}}
    volley = {'leftwing': {'rotation': pose((0, Z), (0.3, [0, 50, 0]), (0.5, [0, -40, 0]), (0.7, [0, -30, 0]), (1.0, Z))},
              'rightwing': {'rotation': pose((0, Z), (0.3, [0, -50, 0]), (0.5, [0, 40, 0]), (0.7, [0, 30, 0]), (1.0, Z))},
              'torso': {'rotation': pose((0, Z), (0.3, [-12, 0, 0]), (0.5, [20, 0, 0]), (1.0, Z))},
              'head': {'rotation': pose((0, Z), (0.3, [14, 0, 0]), (0.5, [-10, 0, 0]), (1.0, Z))},
              'leftleg': {'rotation': hold([-30, 0, 0], 1.0)}, 'rightleg': {'rotation': hold([-30, 0, 0], 1.0)}}
    death = {'all': {'position': pose((0, Z), (0.5, [0, -6, 0]), (1.2, [0, -14, 0]), (1.5, [0, -14, 0]))},
             'torso': {'rotation': pose((0, Z), (0.5, [30, 0, 20]), (1.2, [80, 0, 40]), (1.5, [80, 0, 40]))},
             'leftwing': {'rotation': pose((0, Z), (1.2, [0, -60, 30]), (1.5, [0, -60, 30]))}, 'rightwing': {'rotation': pose((0, Z), (1.2, [0, 60, -30]), (1.5, [0, 60, -30]))}}
    return [clip('fly', 0.6, True, fly), clip('volley', 1.0, False, volley), clip('death', 1.5, 'hold_on_last_frame', death)]


def bronze_cicada():
    """Host clips: spawn, idle, attack. Ours: sing (the drum pulsing, wings a blur, held while it mends), death."""
    sing = {'leftwing': {'rotation': wave([0, 0, 25], 0.2, 1)}, 'rightwing': {'rotation': wave([0, 0, -25], 0.2, 1)},
            'torso': {'position': wave([0, 0.3, 0], 0.4, 2)}, 'all': {'position': wave([0, 1.0, 0], 1.6, 1)}}
    sing['leftwing']['rotation'] = wave([0, 0, 25], 1.6, 8)
    sing['rightwing']['rotation'] = wave([0, 0, -25], 1.6, 8)
    death = {'all': {'position': pose((0, Z), (0.4, [0, 1, 0]), (1.0, [0, -10, 0]), (1.3, [0, -10, 0])),
                     'rotation': pose((0, Z), (1.0, [0, 0, 160]), (1.3, [0, 0, 180]))}}
    return [clip('sing', 1.6, True, sing), clip('death', 1.3, 'hold_on_last_frame', death)]


def maze_scorpion():
    """Host clips: walk, idle, attack. Ours: sting (the tail cocks back, then strikes over the head at 0.5 s), pinch (the claws snap shut at
    0.3 s), death."""
    sting = {'stinger': {'rotation': pose((0, Z), (0.35, [18, 0, 0]), (0.5, [-55, 0, 0]), (0.65, [-50, 0, 0]), (0.9, Z))},
             'stringertorso': {'rotation': pose((0, Z), (0.35, [10, 0, 0]), (0.5, [-30, 0, 0]), (0.9, Z))},
             'head': {'rotation': pose((0, Z), (0.35, [6, 0, 0]), (0.5, [-6, 0, 0]), (0.9, Z))}}
    pinch = {'arml': {'rotation': pose((0, Z), (0.15, [0, 25, 0]), (0.3, [0, -20, 0]), (0.6, Z))},
             'armr': {'rotation': pose((0, Z), (0.15, [0, -25, 0]), (0.3, [0, 20, 0]), (0.6, Z))},
             'head': {'rotation': pose((0, Z), (0.15, [8, 0, 0]), (0.3, [-4, 0, 0]), (0.6, Z))}}
    sink = pose((0, Z), (0.5, [0, 1, 0]), (1.2, [0, -3, 0]))
    death = {'torso': {'position': sink}, 'head': {'position': sink, 'rotation': pose((0, Z), (1.2, [-12, 0, 0]))},
             'stinger': {'position': sink, 'rotation': pose((0, Z), (0.5, [20, 0, 0]), (1.2, [-35, 0, 0]))},
             'leftlegs': {'position': sink, 'rotation': pose((0, Z), (1.2, [0, 0, 25]))}, 'rightlegs': {'position': sink, 'rotation': pose((0, Z), (1.2, [0, 0, -25]))},
             'arml': {'position': sink, 'rotation': pose((0, Z), (1.2, [-15, 0, 15]))}, 'armr': {'position': sink, 'rotation': pose((0, Z), (1.2, [-15, 0, -15]))}}
    return [clip('sting', 0.9, False, sting), clip('pinch', 0.6, False, pinch), clip('death', 1.2, 'hold_on_last_frame', death)]


def arachne():
    """Host clips: idle, walk, sprint. Ours: roar (rears up, the intro), spin (abdomen up, a strand loosed at 0.6 s), bite (lunge, 0.4 s),
    stomp (rears and brings both fore legs down at 0.6 s), ignite (rears and shudders: the web burns), stagger (held by code), death."""
    rear = lambda a: {'body': {'rotation': a}}
    roar = {'body': {'rotation': pose((0, Z), (0.6, [28, 0, 0]), (1.4, [26, 0, 0]), (2.0, Z)), 'position': pose((0, Z), (0.6, [0, 2, 2]), (1.4, [0, 2, 2]), (2.0, Z))},
            'leftleg1': {'rotation': pose((0, Z), (0.6, [40, 0, -20]), (1.0, [20, 0, -10]), (1.4, [40, 0, -20]), (2.0, Z))},
            'rightleg1': {'rotation': pose((0, Z), (0.6, [40, 0, 20]), (1.0, [20, 0, 10]), (1.4, [40, 0, 20]), (2.0, Z))}}
    spin = {'buttox': {'rotation': pose((0, Z), (0.4, [-30, 0, 0]), (0.6, [-38, 0, 0]), (0.9, [-20, 0, 0]), (1.2, Z))},
            'body': {'rotation': pose((0, Z), (0.4, [-8, 0, 0]), (0.6, [-6, 0, 0]), (1.2, Z))}}
    bite = {'head': {'rotation': pose((0, Z), (0.2, [18, 0, 0]), (0.4, [-14, 0, 0]), (0.7, Z))},
            'body': {'position': pose((0, Z), (0.2, [0, 0, 2]), (0.4, [0, -0.5, -5]), (0.7, Z)), 'rotation': pose((0, Z), (0.2, [8, 0, 0]), (0.4, [-6, 0, 0]), (0.7, Z))}}
    stomp = {'body': {'rotation': pose((0, Z), (0.45, [30, 0, 0]), (0.6, [-6, 0, 0]), (1.0, Z)), 'position': pose((0, Z), (0.45, [0, 3, 2]), (0.6, [0, -1, -2]), (1.0, Z))},
             'leftleg1': {'rotation': pose((0, Z), (0.45, [60, 0, -30]), (0.6, [-10, 0, 10]), (1.0, Z))},
             'rightleg1': {'rotation': pose((0, Z), (0.45, [60, 0, 30]), (0.6, [-10, 0, -10]), (1.0, Z))},
             'leftleg2': {'rotation': pose((0, Z), (0.45, [30, 0, -15]), (0.6, Z))}, 'rightleg2': {'rotation': pose((0, Z), (0.45, [30, 0, 15]), (0.6, Z))}}
    ignite = {'body': {'rotation': pose((0, Z), (0.4, [24, 0, 0]), (1.1, [24, 0, 0]), (1.5, Z)), 'position': wave([0.6, 0, 0.6], 1.5, 6)},
              'buttox': {'rotation': wave([4, 0, 6], 1.5, 5)}}
    stagger = {'body': {'rotation': wave([3, 4, 5], 2.0, base=(-10, 0, 0)), 'position': wave([0, 0.5, 0], 2.0, base=(0, -2.5, 0))},
               'head': {'rotation': wave([6, 6, 0], 2.0, phase=1.0, base=(-14, 0, 0))}}
    death = {'body': {'position': pose((0, Z), (0.5, [0, 1, 0]), (1.4, [0, -6, 0]), (2.0, [0, -6, 0])), 'rotation': pose((0, Z), (1.4, [-10, 0, 10]), (2.0, [-10, 0, 10]))},
             'leftlegs': {'rotation': pose((0, Z), (1.4, [0, 0, 30]), (2.0, [0, 0, 34]))}, 'rightlegs': {'rotation': pose((0, Z), (1.4, [0, 0, -30]), (2.0, [0, 0, -34]))}}
    return [clip('roar', 2.0, False, roar), clip('spin', 1.2, False, spin), clip('bite', 0.7, False, bite), clip('stomp', 1.0, False, stomp),
            clip('ignite', 1.5, False, ignite), clip('stagger', 2.0, True, stagger), clip('death', 2.0, 'hold_on_last_frame', death)]


# ---------------------------------------------------------------- The Dwemer Ruin ----------------------------------------------------------------
# Mebahel's spiders and the guardian face -z; the Sphere's root is turned 180° (forward/back signs flip on it: docs/MOB_ART.md pitfall 1).

SPIDER_LEGS = (('Leg', 1), ('Leg2', 1), ('Leg3', 1), ('Leg4', -1), ('Leg5', -1), ('Leg6', -1))


def arc_spider():
    """Host clips: idle, walk, attack (a forearm jab), summon. Ours: charge (it braces, the mast shivering while the arc builds: held by code
    while the arc is strung), death (legs splay, the mast topples)."""
    charge = {'all': {'position': hold([0, -0.8, 0], 1.0)}, 'mast': {'rotation': wave([3, 0, 4], 1.0, 4)},
              'body': {'rotation': wave([1.5, 0, 0], 1.0, 2)}}
    for n, sx in SPIDER_LEGS:
        charge[n] = {'rotation': hold([0, 0, -8 * sx], 1.0)}
    death = {'all': {'position': pose((0, Z), (0.4, [0, 1, 0]), (1.0, [0, -5, 0]), (1.4, [0, -5, 0]))},
             'mast': {'rotation': pose((0, Z), (0.5, [-10, 0, 0]), (1.0, [55, 0, 8]), (1.4, [55, 0, 8]))},
             'body': {'rotation': pose((0, Z), (1.0, [6, 0, -5]), (1.4, [6, 0, -5]))}}
    for n, sx in SPIDER_LEGS:
        death[n] = {'rotation': pose((0, Z), (0.4, [0, 0, 10 * sx]), (1.0, [0, 0, -25 * sx]), (1.4, [0, 0, -25 * sx]))}
    return [clip('charge', 1.0, True, charge), clip('death', 1.4, 'hold_on_last_frame', death)]


def _folded(t=0.0):
    out = {'all': {'position': [(t, [0, -6, 0])]}}
    for n, sx in SPIDER_LEGS:
        out[n] = {'rotation': [(t, [0, 0, -62 * sx])]}
        out['Foot' + n[3:]] = {'rotation': [(t, [0, 0, 120 * sx])]}
    return out


def coffer_mimic():
    """Host clips: walk, idle (legs), attack. Ours: dormant (a coffer on the floor, its legs folded up against its sides: held by code), wake
    (the legs unfold and it rises, the hatch flips open on its lit gut at 0.6 s), bite (it rears, then lunges with the hatch open and snaps it
    shut on you at 0.35 s), gape (after a bite: the hatch hangs open, the gut exposed: held by code), death."""
    dormant = {b: {ch: k + [(0.5, k[0][1])] for ch, k in c.items()} for b, c in _folded().items()}
    wake = {'all': {'position': pose((0, [0, -6, 0]), (0.5, [0, 1, 0]), (0.8, [0, 0, 0]), (1.0, Z))},
            'coffer_bone2': {'rotation': pose((0, Z), (0.45, Z), (0.6, [80, 0, 0]), (0.8, [70, 0, 0]), (1.0, [75, 0, 0]))},
            'coffer_bone3': {'rotation': pose((0, Z), (0.45, Z), (0.6, [-80, 0, 0]), (0.8, [-70, 0, 0]), (1.0, [-75, 0, 0]))},
            'body': {'rotation': pose((0, Z), (0.5, [-8, 0, 0]), (0.75, [6, 0, 0]), (1.0, Z))}}
    for n, sx in SPIDER_LEGS:
        f = 'Foot' + n[3:]
        wake[n] = {'rotation': pose((0, [0, 0, -62 * sx]), (0.5, [0, 0, 12 * sx]), (0.8, [0, 0, 4 * sx]), (1.0, Z))}
        wake[f] = {'rotation': pose((0, [0, 0, 120 * sx]), (0.5, [0, 0, -10 * sx]), (1.0, Z))}
    bite = {'all': {'position': pose((0, Z), (0.2, [0, 1.5, 3]), (0.35, [0, -0.5, -6]), (0.7, Z))},
            'body': {'rotation': pose((0, Z), (0.2, [14, 0, 0]), (0.35, [-12, 0, 0]), (0.7, Z))},
            'coffer_bone2': {'rotation': pose((0, [75, 0, 0]), (0.2, [95, 0, 0]), (0.35, [0, 0, 0]), (0.5, [0, 0, 0]), (0.7, [75, 0, 0]))},
            'coffer_bone3': {'rotation': pose((0, [-75, 0, 0]), (0.2, [-95, 0, 0]), (0.35, [0, 0, 0]), (0.5, [0, 0, 0]), (0.7, [-75, 0, 0]))}}
    for n, sx in SPIDER_LEGS:
        bite[n] = {'rotation': pose((0, Z), (0.2, [0, 0, -10 * sx]), (0.35, [0, 0, 8 * sx]), (0.7, Z))}
    gape = {'coffer_bone2': {'rotation': wave([6, 0, 0], 1.5, 3, base=(85, 0, 0))}, 'coffer_bone3': {'rotation': wave([-6, 0, 0], 1.5, 3, base=(-85, 0, 0))},
            'body': {'rotation': wave([2, 0, 3], 1.5, 3, base=(-6, 0, 0))}, 'all': {'position': hold([0, -1, 0], 1.5)}}
    death = {'all': {'position': pose((0, Z), (0.3, [0, 1, 0]), (0.9, [0, -6, 0]), (1.4, [0, -6, 0]))},
             'body': {'rotation': pose((0, Z), (0.9, [10, 0, 12]), (1.4, [10, 0, 12]))},
             'coffer_bone2': {'rotation': pose((0, [75, 0, 0]), (0.9, [120, 0, 0]), (1.4, [110, 0, 0]))},
             'coffer_bone3': {'rotation': pose((0, [-75, 0, 0]), (0.9, [-40, 0, 0]), (1.4, [-50, 0, 0]))}}
    for n, sx in SPIDER_LEGS:
        death[n] = {'rotation': pose((0, Z), (0.9, [0, 0, -30 * sx]), (1.4, [0, 0, -30 * sx]))}
    return [clip('dormant', 0.5, 'hold_on_last_frame', dormant), clip('wake', 1.0, False, wake), clip('bite', 0.7, False, bite),
            clip('gape', 1.5, True, gape), clip('death', 1.4, 'hold_on_last_frame', death)]


def dwarven_bellows():
    """Host clips: idle_combat, move_forward, attack1, attack2 (its fists now). Ours: pump (it plants, and the bellows' top board drives down
    twice, the steam leaving at 0.35 s and 0.95 s), death."""
    dn, half = [0, -1.8, 0], [0, -0.9, 0]
    pump = {'bellows_top': {'position': pose((0, Z), (0.35, dn), (0.65, Z), (0.95, dn), (1.4, Z))},
            'bellows_mid': {'position': pose((0, Z), (0.35, half), (0.65, Z), (0.95, half), (1.4, Z))},
            'waist': {'rotation': pose((0, Z), (0.35, [-6, 0, 0]), (0.65, [2, 0, 0]), (0.95, [-6, 0, 0]), (1.4, Z))},
            'right_arm': {'rotation': pose((0, Z), (0.35, [0, 0, 12]), (0.65, [0, 0, 4]), (0.95, [0, 0, 12]), (1.4, Z))},
            'left_arm': {'rotation': pose((0, Z), (0.35, [0, 0, -12]), (0.65, [0, 0, -4]), (0.95, [0, 0, -12]), (1.4, Z))},
            'head': {'rotation': pose((0, Z), (0.35, [8, 0, 0]), (0.95, [8, 0, 0]), (1.4, Z))}}
    death = {'root': {'position': pose((0, Z), (0.4, [0, 1, 0]), (1.2, [0, -6, 0]), (1.6, [0, -6, 0]))},
             'waist': {'rotation': pose((0, Z), (0.4, [-10, 0, 0]), (1.2, [40, 0, 15]), (1.6, [40, 0, 15]))},
             'head': {'rotation': pose((0, Z), (1.2, [20, 0, -10]), (1.6, [20, 0, -10]))},
             'bellows_top': {'position': pose((0, Z), (0.4, dn), (1.2, [0, -2.2, 0]), (1.6, [0, -2.2, 0]))},
             'right_arm': {'rotation': pose((0, Z), (1.2, [0, 0, 30]), (1.6, [0, 0, 30]))},
             'left_arm': {'rotation': pose((0, Z), (1.2, [0, 0, -30]), (1.6, [0, 0, -30]))}}
    return [clip('pump', 1.4, False, pump), clip('death', 1.6, 'hold_on_last_frame', death)]


def crucible_guardian():
    """Host clips: idle, walk, attack, attack_double, jump_attack. Ours: pour (it rears and tips the crucible forward: the melt goes out at
    0.85 s and burns the floor ahead), stagger (the melt spilled on itself: shuddering, held by code), death."""
    pour = {'body': {'rotation': pose((0, Z), (0.5, [14, 0, 0]), (0.85, [-10, 0, 0]), (1.2, [-6, 0, 0]), (1.5, Z))},
            'crucible': {'rotation': pose((0, Z), (0.5, [12, 0, 0]), (0.85, [-50, 0, 0]), (1.2, [-42, 0, 0]), (1.5, Z))},
            'all': {'position': pose((0, Z), (0.5, [0, 1.5, 1]), (0.85, [0, -0.5, -1.5]), (1.5, Z))},
            'right_arm': {'rotation': pose((0, Z), (0.5, [20, 0, 0]), (0.85, [-10, 0, 0]), (1.5, Z))},
            'left_arm': {'rotation': pose((0, Z), (0.5, [20, 0, 0]), (0.85, [-10, 0, 0]), (1.5, Z))}}
    stagger = {'body': {'rotation': wave([4, 5, 6], 2.0, 2, base=(-8, 0, 0))}, 'all': {'position': wave([0.6, 0.4, 0], 2.0, 6, base=(0, -1.5, 0))},
               'crucible': {'rotation': wave([6, 0, 8], 2.0, 3, base=(-20, 0, 0))}}
    death = {'all': {'position': pose((0, Z), (0.4, [0, 1, 0]), (1.2, [0, -9, 0]), (1.6, [0, -9, 0]))},
             'body': {'rotation': pose((0, Z), (1.2, [-12, 0, 18]), (1.6, [-12, 0, 18]))},
             'crucible': {'rotation': pose((0, Z), (0.6, [-30, 0, 0]), (1.2, [-70, 0, 25]), (1.6, [-70, 0, 25]))}}
    for n, sx in (('leg1', -1), ('leg2', -1), ('leg3', -1), ('leg4', 1), ('leg5', 1), ('leg6', 1)):
        death[n] = {'rotation': pose((0, Z), (1.2, [0, 0, -25 * sx]), (1.6, [0, 0, -25 * sx]))}
    return [clip('pour', 1.5, False, pour), clip('stagger', 2.0, True, stagger), clip('death', 1.6, 'hold_on_last_frame', death)]


def pressure_junction():
    """Ours: build (the pressure climbing: it shivers harder), blow (the jets running: a steady shudder,
    held by code), stall (its valves blown: it lurches and rocks, open to blows), death (it cracks and sags)."""
    build = {'boiler': {'position': wave([0.3, 0.2, 0.3], 1.0, 8)}}
    blow = {'boiler': {'position': wave([0.2, 0.4, 0.2], 0.5, 4)}}
    stall = {'boiler': {'rotation': wave([5, 0, 7], 2.0, 2), 'position': pose((0, Z), (0.2, [0, 1.5, 0]), (0.5, Z), (2.0, Z))}}
    death = {'boiler': {'position': pose((0, Z), (0.3, [0, 1, 0]), (1.0, [0, -3, 0]), (1.4, [0, -3, 0])),
                        'rotation': pose((0, Z), (1.0, [8, 0, -12]), (1.4, [8, 0, -12]))}}
    return [clip('build', 1.0, True, build), clip('blow', 0.5, True, blow), clip('stall', 2.0, True, stall),
            clip('death', 1.4, 'hold_on_last_frame', death)]


# ---------------------------------------------------------------- The Toxic Caves ----------------------------------------------------------------





def fallout_fly():
    """Host clips: idle, walk (wings buzzing). Ours: drop (it hangs over its mark, the sac clenching, and lets the glob go at 0.6 s), death
    (it spins down)."""
    buzz = lambda n: wave([0, 0, 35], n * 0.1, n)
    drop = {'body': {'rotation': pose((0, Z), (0.4, [14, 0, 0]), (0.6, [-10, 0, 0]), (0.9, Z)), 'position': pose((0, Z), (0.4, [0, 1.5, 0]), (0.6, [0, -1, 0]), (0.9, Z))},
            'leftwing': {'rotation': buzz(9)}, 'rightwing': {'rotation': [(t, [v[0], v[1], -v[2]]) for t, v in buzz(9)]}}
    death = {'all': {'position': pose((0, Z), (0.4, [0, 2, 0]), (1.2, [0, -10, 0]), (1.5, [0, -10, 0])),
                     'rotation': pose((0, Z), (0.6, [0, 0, 90]), (1.2, [0, 0, 180]), (1.5, [0, 0, 180]))},
             'leftwing': {'rotation': pose((0, Z), (1.2, [0, 0, 40]), (1.5, [0, 0, 40]))}, 'rightwing': {'rotation': pose((0, Z), (1.2, [0, 0, -40]), (1.5, [0, 0, -40]))}}
    return [clip('drop', 0.9, False, drop), clip('death', 1.5, 'hold_on_last_frame', death)]


def sulfur_shellback():
    """Host clips: idle, walk, attack (a quick snap), roll. Ours: fume (it crouches and the crust heaves as the vent breathes: held by code),
    crack (the vent struck through: it rears and shudders, held by code), death."""
    fume = {'root': {'position': wave([0, 0.4, 0], 2.0, 2, base=(0, -2.5, 0))}, 'body': {'rotation': wave([2, 0, 1.5], 2.0, 2)},
            'l_arm': {'rotation': hold([-20, 0, -10], 2.0)}, 'r_arm': {'rotation': hold([-20, 0, 10], 2.0)},
            'l_leg': {'rotation': hold([20, 0, -8], 2.0)}, 'r_leg': {'rotation': hold([20, 0, 8], 2.0)}, 'tail': {'rotation': wave([4, 6, 0], 2.0, 1)}}
    crack = {'body': {'rotation': wave([4, 5, 6], 2.0, 3, base=(14, 0, 0))}, 'root': {'position': hold([0, 1, 0], 2.0)},
             'tail': {'rotation': wave([10, 10, 0], 2.0, 4)}}
    death = {'root': {'position': pose((0, Z), (0.4, [0, 1, 0]), (1.1, [0, -6, 0]), (1.5, [0, -6, 0]))},
             'body': {'rotation': pose((0, Z), (1.1, [-10, 0, 25]), (1.5, [-10, 0, 25]))},
             'l_leg': {'rotation': pose((0, Z), (1.1, [0, 0, -50]), (1.5, [0, 0, -50]))}, 'r_leg': {'rotation': pose((0, Z), (1.1, [0, 0, 50]), (1.5, [0, 0, 50]))},
             'l_arm': {'rotation': pose((0, Z), (1.1, [0, 0, -50]), (1.5, [0, 0, -50]))}, 'r_arm': {'rotation': pose((0, Z), (1.1, [0, 0, 50]), (1.5, [0, 0, 50]))}}
    return [clip('fume', 2.0, True, fume), clip('crack', 2.0, True, crack), clip('death', 1.5, 'hold_on_last_frame', death)]


def nuclear_slime():
    """No host clips (the vanilla slime squashes in code): ours. idle (the gel breathing, the core drifting in it), jump (it squats, then
    stretches up as it leaves the ground), land (it splats flat and springs back), death (it slumps flat and spreads)."""
    one = [1, 1, 1]
    idle = {'slime': {'scale': pose((0, one), (1.0, [1.04, 0.96, 1.04]), (2.0, one))}, 'inner': {'position': wave([0, 0.4, 0], 2.0, 1)}}
    jump = {'slime': {'scale': pose((0, one), (0.15, [1.25, 0.75, 1.25]), (0.3, [0.85, 1.25, 0.85]), (0.5, [0.95, 1.1, 0.95]))}}
    land = {'slime': {'scale': pose((0, [0.95, 1.1, 0.95]), (0.1, [1.35, 0.65, 1.35]), (0.3, [0.92, 1.1, 0.92]), (0.5, one))},
            'inner': {'position': pose((0, Z), (0.1, [0, -1, 0]), (0.5, Z))}}
    death = {'slime': {'scale': pose((0, one), (0.3, [1.2, 0.8, 1.2]), (0.9, [1.6, 0.2, 1.6]), (1.2, [1.7, 0.1, 1.7]))}}
    return [clip('idle', 2.0, True, idle), clip('jump', 0.5, 'hold_on_last_frame', jump), clip('land', 0.5, False, land),
            clip('death', 1.2, 'hold_on_last_frame', death)]


def hazmat_trooper():
    """No host clips (Alex's Caves' suit is armour): ours are every clip. idle (breathing through the mask), walk, aim (the raygun up
    two-handed, level: held by code while the sight tracks you), fire (recoil at 0.1 s), death. The raygun hangs from the right hand and
    counter-turns the arm so it stays level (pitfall 11)."""
    idle = {'body': {'rotation': wave([1.5, 0, 0], 3.0, 1)}, 'head': {'rotation': wave([2, 3, 0], 3.0, 1, phase=0.6)},
            'right_arm': {'rotation': wave([2, 0, 1.5], 3.0, 1)}, 'left_arm': {'rotation': wave([2, 0, -1.5], 3.0, 1)}}
    walk = {'right_leg': {'rotation': wave([28, 0, 0], 1.0, 1)}, 'left_leg': {'rotation': wave([-28, 0, 0], 1.0, 1)},
            'right_arm': {'rotation': wave([-18, 0, 0], 1.0, 1)}, 'left_arm': {'rotation': wave([18, 0, 0], 1.0, 1)},
            'body': {'rotation': wave([0, 4, 0], 1.0, 1)}, 'head': {'rotation': wave([0, -3, 0], 1.0, 1)}}
    up = [80, -12, 0]
    aim = {'right_arm': {'rotation': hold(up, 1.0)}, 'gun_root': {'rotation': hold([-80, 0, 0], 1.0)},
           'left_arm': {'rotation': hold([78, 38, 0], 1.0)}, 'head': {'rotation': hold([0, -10, 0], 1.0)}, 'body': {'rotation': hold([0, 12, 0], 1.0)},
           'right_leg': {'rotation': hold([-8, 0, 0], 1.0)}, 'left_leg': {'rotation': hold([10, 0, 0], 1.0)}}
    fire = {'right_arm': {'rotation': pose((0, up), (0.1, [94, -12, 0]), (0.5, up))}, 'gun_root': {'rotation': hold([-80, 0, 0], 0.5)},
            'left_arm': {'rotation': pose((0, [78, 38, 0]), (0.1, [90, 38, 0]), (0.5, [78, 38, 0]))},
            'body': {'rotation': pose((0, [0, 12, 0]), (0.1, [5, 12, 0]), (0.5, [0, 12, 0]))}, 'head': {'rotation': hold([0, -10, 0], 0.5)},
            'right_leg': {'rotation': hold([-8, 0, 0], 0.5)}, 'left_leg': {'rotation': hold([10, 0, 0], 0.5)}}
    fall = pose((0, Z), (0.5, [10, 0, 0]), (1.1, [85, 0, 0]), (1.5, [85, 0, 0]))
    sink = pose((0, Z), (0.5, [0, -2, 0]), (1.1, [0, -11, 8]), (1.5, [0, -11, 8]))
    death = {b: {'rotation': fall, 'position': sink} for b in ('head', 'body', 'right_arm', 'left_arm', 'right_leg', 'left_leg')}
    death['right_arm']['rotation'] = pose((0, Z), (1.1, [40, 0, 20]), (1.5, [40, 0, 20]))
    death['left_arm']['rotation'] = pose((0, Z), (1.1, [40, 0, -20]), (1.5, [40, 0, -20]))
    return [clip('idle', 3.0, True, idle), clip('walk', 1.0, True, walk), clip('aim', 1.0, 'hold_on_last_frame', aim), clip('fire', 0.5, False, fire),
            clip('death', 1.5, 'hold_on_last_frame', death)]


def blistered_brute():
    """Host clips: devolved.idle, devolved.walk, devolved.aggressive (a snapping lunge). Ours: gore (it lowers its head and paws, then charges
    from 0.75 s: held while it runs), pop (a boil bursts: it rears and shudders), death."""
    gore = {'head1': {'rotation': pose((0, Z), (0.4, [-18, 0, 0]), (0.75, [-22, 0, 0]), (1.5, [-22, 0, 0]))},
            'body1': {'rotation': pose((0, Z), (0.4, [-8, 0, 0]), (1.5, [-8, 0, 0])), 'position': pose((0, Z), (0.4, [0, -1.5, 0]), (1.5, [0, -1.5, 0]))},
            'armleft1': {'rotation': pose((0, Z), (0.2, [30, 0, 0]), (0.4, Z), (0.6, [30, 0, 0]), (0.75, Z), (0.9, [40, 0, 0]), (1.05, [-30, 0, 0]), (1.2, [40, 0, 0]), (1.35, [-30, 0, 0]), (1.5, Z))},
            'armright1': {'rotation': pose((0, Z), (0.75, Z), (0.9, [-30, 0, 0]), (1.05, [40, 0, 0]), (1.2, [-30, 0, 0]), (1.35, [40, 0, 0]), (1.5, Z))},
            'legleft1': {'rotation': pose((0, Z), (0.75, Z), (0.9, [-30, 0, 0]), (1.05, [35, 0, 0]), (1.2, [-30, 0, 0]), (1.35, [35, 0, 0]), (1.5, Z))},
            'legright1': {'rotation': pose((0, Z), (0.75, Z), (0.9, [35, 0, 0]), (1.05, [-30, 0, 0]), (1.2, [35, 0, 0]), (1.35, [-30, 0, 0]), (1.5, Z))}}
    pop = {'body1': {'rotation': pose((0, Z), (0.2, [14, 0, 6]), (0.5, [10, 0, -6]), (0.8, [4, 0, 3]), (1.2, Z))},
           'head1': {'rotation': pose((0, Z), (0.2, [24, 0, 0]), (0.6, [10, 0, 0]), (1.2, Z))},
           'armleft1': {'rotation': pose((0, Z), (0.2, [-25, 0, 0]), (0.6, Z))}, 'armright1': {'rotation': pose((0, Z), (0.2, [-25, 0, 0]), (0.6, Z))}}
    death = {'body1': {'position': pose((0, Z), (0.4, [0, 1, 0]), (1.1, [0, -5, 0]), (1.5, [0, -5, 0])), 'rotation': pose((0, Z), (1.1, [0, 0, 70]), (1.5, [0, 0, 75]))},
             'head1': {'rotation': pose((0, Z), (1.1, [15, 0, 0]), (1.5, [15, 0, 0]))},
             'legleft1': {'rotation': pose((0, Z), (1.1, [0, 0, -40]), (1.5, [0, 0, -40]))}, 'armleft1': {'rotation': pose((0, Z), (1.1, [0, 0, -40]), (1.5, [0, 0, -40]))}}
    return [clip('gore', 1.5, 'hold_on_last_frame', gore), clip('pop', 1.2, False, pop), clip('death', 1.5, 'hold_on_last_frame', death)]


# ---------------------------------------------------------------- The Cursed Tomb ----------------------------------------------------------------


def sarcophagus_bearer():
    """Host clips: idle, idle2, walk (the arms held out before it: the lid rides them), attack, attack2. Ours: press (it hefts the lid back
    and drives it into you at 0.45 s), stagger (the lid broken: it reels, held by code), death."""
    press = {'botharms': {'rotation': pose((0, Z), (0.3, [-12, 0, 0]), (0.45, [16, 0, 0]), (0.8, Z)), 'position': pose((0, Z), (0.3, [0, 0, 2]), (0.45, [0, 0, -4]), (0.8, Z))},
             'body': {'rotation': pose((0, Z), (0.3, [6, 0, 0]), (0.45, [-10, 0, 0]), (0.8, Z))},
             'leftleg': {'rotation': pose((0, Z), (0.45, [-18, 0, 0]), (0.8, Z))}, 'rightleg': {'rotation': pose((0, Z), (0.45, [14, 0, 0]), (0.8, Z))}}
    stagger = {'body': {'rotation': wave([5, 6, 6], 2.0, 2, base=(8, 0, 0))}, 'head': {'rotation': wave([8, 10, 0], 2.0, 3)},
               'botharms': {'rotation': wave([10, 0, 8], 2.0, 2, base=(-30, 0, 0))}}
    death = {'all': {'position': pose((0, Z), (0.5, [0, -2, 0]), (1.1, [0, -12, -6]), (1.5, [0, -12, -6])),
                     'rotation': pose((0, Z), (0.5, [-10, 0, 0]), (1.1, [-85, 0, 0]), (1.5, [-85, 0, 0]))}}
    return [clip('press', 0.8, False, press), clip('stagger', 2.0, True, stagger), clip('death', 1.5, 'hold_on_last_frame', death)]


# ---------------------------------------------------------------- The Copper Works ----------------------------------------------------------------

def patina_warden():
    """No host clips (the vanilla golem animates in code): ours. idle, walk (arms swinging long, as the iron golem's do), slam (both fists
    raised, down at 0.6 s), swing (one arm sweeps across at 0.4 s), weather (it stiffens and shudders as its plates turn: 1.0 s), raise (the
    rod lifted, held 2 s while the storm gathers, then the strike: held by code), stagger (scraped back to bright copper: it reels), death."""
    idle = {'body': {'rotation': wave([1.2, 0, 0], 4.0, 1)}, 'head': {'rotation': wave([2, 4, 0], 4.0, 1, phase=1.0)},
            'right_arm': {'rotation': wave([3, 0, 1], 4.0, 1)}, 'left_arm': {'rotation': wave([3, 0, -1], 4.0, 1)}}
    walk = {'right_leg': {'rotation': wave([24, 0, 0], 1.6, 1)}, 'left_leg': {'rotation': wave([-24, 0, 0], 1.6, 1)},
            'right_arm': {'rotation': wave([-26, 0, 0], 1.6, 1)}, 'left_arm': {'rotation': wave([26, 0, 0], 1.6, 1)},
            'body': {'rotation': wave([0, 3, 2], 1.6, 1)}}
    up = [150, 0, 0]
    slam = {'right_arm': {'rotation': pose((0, Z), (0.4, up), (0.6, [40, 0, 0]), (0.75, [35, 0, 0]), (1.1, Z))},
            'left_arm': {'rotation': pose((0, Z), (0.4, up), (0.6, [40, 0, 0]), (0.75, [35, 0, 0]), (1.1, Z))},
            'body': {'rotation': pose((0, Z), (0.4, [10, 0, 0]), (0.6, [-14, 0, 0]), (1.1, Z))},
            'head': {'rotation': pose((0, Z), (0.4, [12, 0, 0]), (0.6, [-8, 0, 0]), (1.1, Z))},
            'golem': {'position': pose((0, Z), (0.4, [0, 1, 0]), (0.6, [0, -1.5, 0]), (1.1, Z))}}
    swing = {'right_arm': {'rotation': pose((0, Z), (0.25, [60, 30, -20]), (0.4, [60, -50, 10]), (0.8, Z))},
             'body': {'rotation': pose((0, Z), (0.25, [0, 18, 0]), (0.4, [0, -22, 0]), (0.8, Z))},
             'left_arm': {'rotation': pose((0, Z), (0.4, [-20, 0, 0]), (0.8, Z))}}
    weather = {'body': {'rotation': wave([2, 3, 3], 1.0, 4)}, 'head': {'rotation': pose((0, Z), (0.3, [14, 0, 0]), (1.0, Z))},
               'right_arm': {'rotation': pose((0, Z), (0.3, [0, 0, 18]), (1.0, Z))}, 'left_arm': {'rotation': pose((0, Z), (0.3, [0, 0, -18]), (1.0, Z))}}
    raise_ = {'right_arm': {'rotation': hold([175, 0, -10], 2.5)}, 'left_arm': {'rotation': hold([175, 0, 10], 2.5)},
              'head': {'rotation': hold([30, 0, 0], 2.5)}, 'body': {'rotation': wave([1, 0, 1.5], 2.5, 10, base=(8, 0, 0))}}
    stagger = {'body': {'rotation': wave([4, 5, 6], 2.0, 2, base=(-10, 0, 0))}, 'head': {'rotation': wave([8, 10, 0], 2.0, 3)},
               'right_arm': {'rotation': wave([10, 0, 8], 2.0, 2)}, 'left_arm': {'rotation': wave([10, 0, -8], 2.0, 2, phase=1)}}
    death = {'golem': {'position': pose((0, Z), (0.5, [0, -1, 0]), (1.3, [0, -14, 10]), (1.8, [0, -14, 10])),
                       'rotation': pose((0, Z), (0.5, [6, 0, 0]), (1.3, [88, 0, 0]), (1.8, [88, 0, 0]))},
             'right_arm': {'rotation': pose((0, Z), (1.3, [-40, 0, 25]), (1.8, [-40, 0, 25]))}, 'left_arm': {'rotation': pose((0, Z), (1.3, [-40, 0, -25]), (1.8, [-40, 0, -25]))}}
    return [clip('idle', 4.0, True, idle), clip('walk', 1.6, True, walk), clip('slam', 1.1, False, slam), clip('swing', 0.8, False, swing),
            clip('weather', 1.0, False, weather), clip('raise', 2.5, 'hold_on_last_frame', raise_), clip('stagger', 2.0, True, stagger),
            clip('death', 1.8, 'hold_on_last_frame', death)]


def coppersmith():
    """No host clips (a vanilla illager): ours. idle, walk, hammer (raised high, down at 0.45 s), wax (both hands out over an ally, 1.0 s),
    death."""
    idle = {'body': {'rotation': wave([1, 0, 0], 3.0, 1)}, 'head': {'rotation': wave([2, 5, 0], 3.0, 1, phase=1.0)},
            'right_arm': {'rotation': wave([3, 0, 0], 3.0, 1)}, 'left_arm': {'rotation': wave([-3, 0, 0], 3.0, 1)}}
    walk = {'right_leg': {'rotation': wave([30, 0, 0], 1.0, 1)}, 'left_leg': {'rotation': wave([-30, 0, 0], 1.0, 1)},
            'right_arm': {'rotation': wave([-24, 0, 0], 1.0, 1)}, 'left_arm': {'rotation': wave([24, 0, 0], 1.0, 1)}}
    hammer = {'right_arm': {'rotation': pose((0, Z), (0.3, [165, 0, -10]), (0.45, [40, 0, 0]), (0.8, Z))},
              'body': {'rotation': pose((0, Z), (0.3, [8, 10, 0]), (0.45, [-12, -6, 0]), (0.8, Z))},
              'left_arm': {'rotation': pose((0, Z), (0.3, [30, 0, 10]), (0.45, [-10, 0, 0]), (0.8, Z))},
              'right_leg': {'rotation': pose((0, Z), (0.45, [12, 0, 0]), (0.8, Z))}, 'left_leg': {'rotation': pose((0, Z), (0.45, [-14, 0, 0]), (0.8, Z))}}
    wax = {'right_arm': {'rotation': pose((0, Z), (0.3, [70, -20, 0]), (0.7, [80, -15, 0]), (1.0, Z))},
           'left_arm': {'rotation': pose((0, Z), (0.3, [70, 20, 0]), (0.7, [80, 15, 0]), (1.0, Z))},
           'body': {'rotation': pose((0, Z), (0.5, [-8, 0, 0]), (1.0, Z))}, 'head': {'rotation': pose((0, Z), (0.5, [-12, 0, 0]), (1.0, Z))}}
    death = {'illager': {'position': pose((0, Z), (0.5, [0, -2, 0]), (1.1, [0, -12, 6]), (1.5, [0, -12, 6])),
                         'rotation': pose((0, Z), (0.5, [10, 0, 0]), (1.1, [85, 0, 0]), (1.5, [85, 0, 0]))}}
    return [clip('idle', 3.0, True, idle), clip('walk', 1.0, True, walk), clip('hammer', 0.8, False, hammer), clip('wax', 1.0, False, wax),
            clip('death', 1.5, 'hold_on_last_frame', death)]


def coil_wisp():
    """No host clips (a vanilla allay): ours. idle (hovering, the wings beating spread), zap (it draws its arms up and crackles, the bolt at
    1.0 s), death (it fizzles and drops)."""
    beat = lambda sg: {'rotation': wave([0, 18 * sg, 0], 0.3, 1, base=(0, 35 * sg, 0))}
    idle = {'right_wing': beat(1), 'left_wing': beat(-1), 'root': {'position': wave([0, 0.6, 0], 1.5, 1)},
            'right_arm': {'rotation': wave([6, 0, 4], 1.5, 1)}, 'left_arm': {'rotation': wave([6, 0, -4], 1.5, 1)}}
    zap = {'right_wing': beat(1), 'left_wing': beat(-1), 'right_arm': {'rotation': pose((0, Z), (0.6, [160, 0, -20]), (1.0, [60, 0, 0]), (1.4, Z))},
           'left_arm': {'rotation': pose((0, Z), (0.6, [160, 0, 20]), (1.0, [60, 0, 0]), (1.4, Z))},
           'body': {'rotation': wave([3, 0, 3], 1.4, 7)}, 'head': {'rotation': pose((0, Z), (0.6, [10, 0, 0]), (1.0, [-12, 0, 0]), (1.4, Z))}}
    death = {'root': {'position': pose((0, Z), (0.4, [0, 2, 0]), (1.2, [0, -6, 0]), (1.5, [0, -6, 0])),
                      'rotation': pose((0, Z), (1.2, [0, 0, 120]), (1.5, [0, 0, 130]))},
             'right_wing': {'rotation': hold([0, 70, 0], 1.5)}, 'left_wing': {'rotation': hold([0, -70, 0], 1.5)}}
    return [clip('idle', 1.5, True, idle), clip('zap', 1.4, False, zap), clip('death', 1.5, 'hold_on_last_frame', death)]


def verdigris_mite():
    """No host clips (a vanilla silverfish): ours. walk (the body ripples nose to tail as the silverfish's does), idle, bite (a lunge, at
    0.2 s), death (it curls)."""
    rip = lambda amp, ln: {'segment%d' % i: {'rotation': wave([0, amp * (1 + i * 0.15), 0], ln, 1, phase=i * 0.7)} for i in range(7)}
    walk = rip(16, 0.5)
    idle = rip(5, 2.0)
    bite = {'segment0': {'rotation': pose((0, Z), (0.1, [-14, 0, 0]), (0.2, [10, 0, 0]), (0.4, Z))},
            'mite': {'position': pose((0, Z), (0.1, [0, 0, 1]), (0.2, [0, 0.5, -3]), (0.4, Z))}}
    death = {'segment%d' % i: {'rotation': pose((0, Z), (0.8, [0, 25 + i * 6, 0]), (1.0, [0, 25 + i * 6, 0]))} for i in range(7)}
    death['mite'] = {'rotation': pose((0, Z), (0.8, [0, 0, 170]), (1.0, [0, 0, 180]))}
    return [clip('walk', 0.5, True, walk), clip('idle', 2.0, True, idle), clip('bite', 0.4, False, bite), clip('death', 1.0, 'hold_on_last_frame', death)]


def rod_sentry():
    """Ours: idle (still), charge (the rod shivering as the storm gathers: held by code), death (the rod snaps and falls)."""
    idle = {'rod': {'rotation': hold(Z, 2.0)}}
    charge = {'rod': {'rotation': wave([1.5, 0, 2], 1.0, 8)}}
    death = {'rod': {'rotation': pose((0, Z), (0.3, [-8, 0, 0]), (1.0, [80, 0, 10]), (1.2, [78, 0, 10]))},
             'sentry': {'position': pose((0, Z), (1.0, [0, -2, 0]), (1.2, [0, -2, 0]))}}
    return [clip('idle', 2.0, True, idle), clip('charge', 1.0, True, charge), clip('death', 1.2, 'hold_on_last_frame', death)]


# ---------------------------------------------------------------- The Magnetic Caves ----------------------------------------------------------------

def degausser():
    """No host clips (Alex's Caves animates in code): ours. idle (propeller turning, a bob), field (it holds still and spreads its arms while
    the field runs: held by code), death."""
    spin = {'interp': LIN, 'keys': [(0, Z), (0.25, [0, 90, 0]), (0.5, [0, 180, 0]), (0.75, [0, 270, 0]), (1.0, [0, 360, 0])]}
    idle = {'propeller': {'rotation': spin}, 'body': {'position': wave([0, 0.5, 0], 1.0, 1)},
            'larm': {'rotation': wave([10, 0, 0], 1.0, 1)}, 'rarm': {'rotation': wave([-10, 0, 0], 1.0, 1)}}
    field = {'propeller': {'rotation': spin}, 'body': {'rotation': hold([-10, 0, 0], 1.0)},
             'larm': {'rotation': hold([60, 0, -30], 1.0)}, 'rarm': {'rotation': hold([60, 0, 30], 1.0)}}
    death = {'body': {'position': pose((0, Z), (0.4, [0, 1, 0]), (1.0, [0, -4, 0]), (1.2, [0, -4, 0])),
                      'rotation': pose((0, Z), (1.0, [0, 0, 100]), (1.2, [0, 0, 110]))}}
    return [clip('idle', 1.0, True, idle), clip('field', 1.0, True, field), clip('death', 1.2, 'hold_on_last_frame', death)]


def repulsor():
    """Ours: idle (hovering), charge (the magnets drawn back, shivering, 1.0 s), repel (thrust forward at 0.1 s), death."""
    idle = {'body': {'position': wave([0, 0.8, 0], 2.0, 1)}, 'head': {'rotation': wave([2, 3, 0], 2.0, 1)}}
    charge = {'head': {'rotation': pose((0, Z), (0.5, [12, 0, 0]), (1.0, [14, 0, 0])), 'position': wave([0.4, 0, 0.4], 1.0, 8)},
              'body': {'position': pose((0, Z), (1.0, [0, 1, 2]))}}
    repel = {'head': {'rotation': pose((0, [14, 0, 0]), (0.1, [-16, 0, 0]), (0.6, Z))}, 'body': {'position': pose((0, [0, 1, 2]), (0.1, [0, 0, -3]), (0.6, Z))}}
    death = {'body': {'position': pose((0, Z), (0.4, [0, 1, 0]), (1.1, [0, -10, 0]), (1.4, [0, -10, 0])),
                      'rotation': pose((0, Z), (1.1, [70, 0, 20]), (1.4, [70, 0, 20]))}}
    return [clip('idle', 2.0, True, idle), clip('charge', 1.0, 'hold_on_last_frame', charge), clip('repel', 0.6, False, repel),
            clip('death', 1.4, 'hold_on_last_frame', death)]


def lodestone_shulker():
    """Ours: idle (shut), open (the lid lifts, the core looks out: held by code while it fires), fire (a jolt at 0.15 s), death."""
    idle = {'lid': {'position': hold(Z, 2.0)}, 'head': {'rotation': wave([0, 6, 0], 2.0, 1)}}
    opn = {'lid': {'position': pose((0, Z), (0.4, [0, 7, 0]))}, 'head': {'position': pose((0, Z), (0.4, [0, 1, 0]))}}
    fire = {'lid': {'position': pose((0, [0, 7, 0]), (0.15, [0, 8, 0]), (0.5, [0, 7, 0]))}, 'head': {'position': hold([0, 1, 0], 0.5),
            'rotation': pose((0, Z), (0.15, [-10, 0, 0]), (0.5, Z))}}
    death = {'lid': {'position': pose((0, Z), (0.6, [0, 9, 0]), (1.0, [0, 2, 0]))}, 'head': {'position': pose((0, Z), (1.0, [0, -3, 0]))}}
    return [clip('idle', 2.0, True, idle), clip('open', 0.4, 'hold_on_last_frame', opn), clip('fire', 0.5, False, fire),
            clip('death', 1.0, 'hold_on_last_frame', death)]


def ferrous_hound():
    """Ours: idle, walk (the vanilla wolf's leg swing), pounce (crouch, leap at 0.3 s), bite (0.25 s), death."""
    leg = lambda a, ph: {'rotation': wave([a, 0, 0], 0.6, 1, phase=ph)}
    idle = {'tail': {'rotation': wave([0, 10, 0], 1.5, 1)}, 'head': {'rotation': wave([3, 5, 0], 3.0, 1)}}
    walk = {'leg_rh': leg(32, 0), 'leg_lf': leg(32, 0), 'leg_lh': leg(32, 3.14), 'leg_rf': leg(32, 3.14), 'tail': {'rotation': wave([0, 14, 0], 0.6, 1)}}
    pounce = {'wolf': {'position': pose((0, Z), (0.25, [0, -1.5, 1]), (0.4, [0, 3, -4]), (0.7, Z)),
                       'rotation': pose((0, Z), (0.25, [6, 0, 0]), (0.4, [-14, 0, 0]), (0.7, Z))},
              'leg_rf': {'rotation': pose((0, Z), (0.4, [60, 0, 0]), (0.7, Z))}, 'leg_lf': {'rotation': pose((0, Z), (0.4, [60, 0, 0]), (0.7, Z))},
              'leg_rh': {'rotation': pose((0, Z), (0.4, [-50, 0, 0]), (0.7, Z))}, 'leg_lh': {'rotation': pose((0, Z), (0.4, [-50, 0, 0]), (0.7, Z))}}
    bite = {'head': {'rotation': pose((0, Z), (0.12, [14, 0, 0]), (0.25, [-12, 0, 0]), (0.45, Z)), 'position': pose((0, Z), (0.25, [0, 0, -1.5]), (0.45, Z))}}
    death = {'wolf': {'position': pose((0, Z), (0.8, [0, -3, 0]), (1.0, [0, -3, 0])), 'rotation': pose((0, Z), (0.8, [0, 0, 85]), (1.0, [0, 0, 90]))}}
    return [clip('idle', 3.0, True, idle), clip('walk', 0.6, True, walk), clip('pounce', 0.7, False, pounce), clip('bite', 0.45, False, bite),
            clip('death', 1.0, 'hold_on_last_frame', death)]


def observer_array():
    """Ours: idle (a slow bob; the ring's turning is the entity's own yaw, in code), charge (the top eye leans to aim, 1.0 s), death (the ring
    drops and topples)."""
    idle = {'ring': {'position': wave([0, 0.6, 0], 3.0, 1)}, 'eye_top': {'position': wave([0, 0.6, 0], 3.0, 1)},
            'eye_l': {'position': wave([0, 0.6, 0], 3.0, 1)}, 'eye_r': {'position': wave([0, 0.6, 0], 3.0, 1)}}
    charge = {'eye_top': {'rotation': pose((0, Z), (0.6, [-20, 0, 0]), (1.0, [-24, 0, 0])), 'position': wave([0.3, 0.3, 0], 1.0, 8)}}
    death = {b: {'position': pose((0, Z), (0.6, [0, -6, 0]), (1.4, [0, -10, 0])), 'rotation': pose((0, Z), (1.4, [70, 0, 0]))}
             for b in ('ring', 'eye_top', 'eye_l', 'eye_r')}
    return [clip('idle', 3.0, True, idle), clip('charge', 1.0, 'hold_on_last_frame', charge), clip('death', 1.4, 'hold_on_last_frame', death)]


ANIMS = {'shriekwing': shriekwing, 'resonant_custodian': resonant_custodian, 'echo_reliquary': echo_reliquary,
         'hollowmaw': hollowmaw, 'aspis_twin_shield': aspis_twin_shield, 'stymphalian_harpy': stymphalian_harpy, 'bronze_cicada': bronze_cicada,
         'maze_scorpion': maze_scorpion, 'arachne': arachne,
         'arc_spider': arc_spider, 'coffer_mimic': coffer_mimic, 'dwarven_bellows': dwarven_bellows, 'crucible_guardian': crucible_guardian,
         'pressure_junction': pressure_junction, 'fallout_fly': fallout_fly,
         'sulfur_shellback': sulfur_shellback, 'nuclear_slime': nuclear_slime, 'hazmat_trooper': hazmat_trooper, 'blistered_brute': blistered_brute, 'patina_warden': patina_warden, 'coppersmith': coppersmith, 'coil_wisp': coil_wisp,
         'verdigris_mite': verdigris_mite, 'rod_sentry': rod_sentry, 'degausser': degausser, 'repulsor': repulsor,
         'lodestone_shulker': lodestone_shulker, 'ferrous_hound': ferrous_hound, 'observer_array': observer_array, 'sarcophagus_bearer': sarcophagus_bearer}
