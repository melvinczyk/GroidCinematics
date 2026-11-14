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


def gibbeted():
    """Host clip: idle (swaying on its rope). Ours: snare (both arms reach down for you, 0.45 s), drop (cut down), crawl, lunge (bites at
    0.4 s), death. Cut down it lies on its front: the whole body (nameless, pivot at the feet) turned onto its face."""
    snare = {'right_arm': {'rotation': pose((0, Z), (0.3, [-30, 0, -20]), (0.45, [70, 0, -10]), (0.7, [60, 0, -10]), (1.0, Z))},
             'left_arm': {'rotation': pose((0, Z), (0.3, [-30, 0, 20]), (0.45, [70, 0, 10]), (0.7, [60, 0, 10]), (1.0, Z))},
             'head': {'rotation': pose((0, Z), (0.3, [10, 0, 0]), (0.45, [-25, 0, 0]), (1.0, Z))},
             'body': {'rotation': pose((0, Z), (0.45, [-12, 0, 0]), (1.0, Z))}}
    drop = {'nameless': {'rotation': pose((0, Z), (0.3, [-20, 0, 0]), (0.7, LIE), (0.8, LIE)), 'position': pose((0, Z), (0.7, [0, 1, 0]), (0.8, [0, 1, 0]))},
            'left_arm': {'rotation': pose((0, Z), (0.4, [160, 0, 20]), (0.8, [150, 0, 15]))},
            'right_arm': {'rotation': pose((0, Z), (0.4, [160, 0, -20]), (0.8, [150, 0, -15]))}}
    crawl = {'nameless': {'rotation': hold(LIE, 1.2), 'position': wave([0, 0.4, 0], 1.2, 2, base=(0, 1, 0))},
             'left_arm': {'rotation': wave([30, 0, 0], 1.2, base=(150, 0, 15))},
             'right_arm': {'rotation': wave([-30, 0, 0], 1.2, base=(150, 0, -15))},
             'left_leg': {'rotation': wave([-10, 0, 0], 1.2)}, 'right_leg': {'rotation': wave([10, 0, 0], 1.2)},
             'head': {'rotation': wave([4, 8, 0], 1.2, base=(60, 0, 0))}}
    lunge = {'nameless': {'rotation': hold(LIE, 0.8), 'position': pose((0, [0, 1, 0]), (0.25, [0, 1, 3]), (0.4, [0, 2, -7]), (0.8, [0, 1, 0]))},
             'left_arm': {'rotation': pose((0, [150, 0, 15]), (0.25, [110, 0, 30]), (0.4, [175, 0, 5]), (0.8, [150, 0, 15]))},
             'right_arm': {'rotation': pose((0, [150, 0, -15]), (0.25, [110, 0, -30]), (0.4, [175, 0, -5]), (0.8, [150, 0, -15]))},
             'head': {'rotation': pose((0, [60, 0, 0]), (0.25, [75, 0, 0]), (0.4, [40, 0, 0]), (0.8, [60, 0, 0]))}}
    death = {'nameless': {'rotation': hold(LIE, 1.0), 'position': pose((0, [0, 1, 0]), (0.5, [0, 0, 0]), (1.0, Z))},
             'head': {'rotation': pose((0, [60, 0, 0]), (0.5, [80, 20, 0]), (1.0, [85, 30, 0]))},
             'left_arm': {'rotation': pose((0, [150, 0, 15]), (0.6, [170, 0, 40]), (1.0, [170, 0, 40]))},
             'right_arm': {'rotation': pose((0, [150, 0, -15]), (0.6, [170, 0, -40]), (1.0, [170, 0, -40]))}}
    return [clip('snare', 1.0, False, snare), clip('drop', 0.8, 'hold_on_last_frame', drop), clip('crawl', 1.2, True, crawl),
            clip('lunge', 0.8, False, lunge), clip('death', 1.0, 'hold_on_last_frame', death)]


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


ANIMS = {'shriekwing': shriekwing, 'resonant_custodian': resonant_custodian, 'gibbeted': gibbeted, 'echo_reliquary': echo_reliquary,
         'hollowmaw': hollowmaw, 'aspis_twin_shield': aspis_twin_shield, 'stymphalian_harpy': stymphalian_harpy, 'bronze_cicada': bronze_cicada,
         'maze_scorpion': maze_scorpion, 'arachne': arachne}
