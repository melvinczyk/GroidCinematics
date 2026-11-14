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


ANIMS = {'shriekwing': shriekwing, 'resonant_custodian': resonant_custodian, 'gibbeted': gibbeted, 'echo_reliquary': echo_reliquary,
         'hollowmaw': hollowmaw}
