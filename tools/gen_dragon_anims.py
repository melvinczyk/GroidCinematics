#!/usr/bin/env python3
"""Our clips for the Ender Dragon's bbv body, written to assets/groidcinematics/animations/dragon_extra.json (a Blockbench / Bedrock
animation file; preview with tools/bb_dragon.py, read in game by dragon/client/model/DragonExtraClips.java).

  python tools/gen_dragon_anims.py

Every clip here is laid over the stance (bbv's Groundidle / Walk / Fly carry the body; these never turn Body2, only lift or drop it, and
add to the neck, head, jaw, body, wings and tail), so they work standing, walking or flying. Blockbench degrees on the bbv rig: the spine runs along -X, so a
neck or head bone's Z lifts it (+) or drops it (-), its Y swings it sideways; Body's Z rears the chest up (+); the right wing (Wing) lifts
with +X, the left (Wing4) with -X.
"""
import json
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'GroidWorld/src/main/resources/assets/groidcinematics/animations/dragon_extra.json')


def ch(*keys):
    """(time, x, y, z) keys -> a Blockbench channel (smooth)."""
    return {'%.3f' % t: {'post': [x, y, z], 'lerp_mode': 'catmullrom'} for t, x, y, z in keys}


def clip(length, loop=False, **bones):
    out = {}
    for name, chans in bones.items():
        out[name] = {}
        for kind, keys in chans.items():
            out[name][kind] = ch(*keys)
    return {'loop': loop, 'animation_length': length, 'bones': out}


def z(*keys):
    return [(t, 0, 0, v) for t, v in keys]


def y(*keys):
    return [(t, 0, v, 0) for t, v in keys]


def x(*keys):
    return [(t, v, 0, 0) for t, v in keys]


ANIMS = {
    # struck hard: the chest jerks back, the head snaps away and shakes, the jaw gapes, the tail lashes
    'flinch': clip(0.75,
                   Body={'rotation': z((0, 0), (0.1, 9), (0.35, -3), (0.75, 0))},
                   Neck3={'rotation': z((0, 0), (0.1, 14), (0.4, -4), (0.75, 0))},
                   Neck={'rotation': [(0, 0, 0, 0), (0.12, 0, 10, 12), (0.3, 0, -8, 4), (0.5, 0, 4, 0), (0.75, 0, 0, 0)]},
                   Head={'rotation': [(0, 0, 0, 0), (0.12, 0, -14, 10), (0.25, 0, 12, 4), (0.4, 0, -6, 0), (0.75, 0, 0, 0)]},
                   Jaw={'rotation': z((0, 0), (0.1, -24), (0.45, -10), (0.75, 0))},
                   Tail={'rotation': [(0, 0, 0, 0), (0.15, 0, 14, 8), (0.45, 0, -8, 0), (0.75, 0, 0, 0)]},
                   Tail2={'rotation': [(0, 0, 0, 0), (0.2, 0, 18, 0), (0.5, 0, -10, 0), (0.75, 0, 0, 0)]},
                   Wing={'rotation': x((0, 0), (0.12, 12), (0.4, -4), (0.75, 0))},
                   Wing4={'rotation': x((0, 0), (0.12, -12), (0.4, 4), (0.75, 0))}),
    # down from the air: the body drops into its legs and rises, the wings flare and settle, the neck dips with the weight
    'land': clip(1.2,
                 Body2={'position': [(0, 0, 0, 0), (0.22, 0, -8, 0), (0.6, 0, 2, 0), (1.2, 0, 0, 0)]},
                 Body={'rotation': z((0, 0), (0.22, -4), (0.6, 2), (1.2, 0))},
                 Neck3={'rotation': z((0, 0), (0.25, 6), (0.7, -2), (1.2, 0))},
                 Neck={'rotation': z((0, 0), (0.3, -4), (0.75, 3), (1.2, 0))},
                 Head={'rotation': z((0, 0), (0.3, 12), (0.8, -4), (1.2, 0))},
                 Wing={'rotation': x((0, 0), (0.15, 26), (0.55, 8), (1.2, 0))},
                 Wing4={'rotation': x((0, 0), (0.15, -26), (0.55, -8), (1.2, 0))},
                 Tail={'rotation': z((0, 0), (0.25, -12), (0.7, 6), (1.2, 0))},
                 Tail2={'rotation': z((0, 0), (0.3, -10), (0.8, 6), (1.2, 0))}),
    # before it leaps into the air: down into its haunches, wings high, then the spring
    'crouch_takeoff': clip(1.0,
                           Body2={'position': [(0, 0, 0, 0), (0.55, 0, -10, 0), (0.85, 0, 6, 0), (1.0, 0, 3, 0)]},
                           Body={
                                 'rotation': z((0, 0), (0.55, 8), (0.85, -6), (1.0, 0))},
                           Neck3={'rotation': z((0, 0), (0.55, 18), (0.9, -6), (1.0, 0))},
                           Neck={'rotation': z((0, 0), (0.55, -12), (0.9, 8), (1.0, 0))},
                           Wing={'rotation': x((0, 0), (0.55, 48), (0.85, -30), (1.0, -10))},
                           Wing4={'rotation': x((0, 0), (0.55, -48), (0.85, 30), (1.0, 10))},
                           Wing2={'rotation': y((0, 0), (0.55, -25), (0.85, 10), (1.0, 0))},
                           Wing5={'rotation': y((0, 0), (0.55, 25), (0.85, -10), (1.0, 0))},
                           Tail={'rotation': z((0, 0), (0.55, 14), (1.0, -4))}),
    # knocked down: it lies on its belly, neck and head on the ground, wings slumped, breathing hard (held while it lies there)
    'collapsed': clip(2.0, loop=True,
                      Body2={'position': [(0, 0, -16, 0), (1.0, 0, -14.5, 0), (2.0, 0, -16, 0)]},
                      Neck3={'rotation': z((0, 6), (1.0, 8), (2.0, 6))},
                      Neck={'rotation': z((0, 4), (1.0, 6), (2.0, 4))},
                      Neck2={'rotation': z((0, 6), (2.0, 6))},
                      Head={'rotation': [(0, 0, 8, -8), (1.0, 0, 6, -6), (2.0, 0, 8, -8)]},
                      Jaw={'rotation': z((0, -6), (0.5, -14), (1.0, -6), (1.5, -14), (2.0, -6))},
                      Wing={'rotation': x((0, -24), (2.0, -24))},
                      Wing4={'rotation': x((0, 24), (2.0, 24))},
                      Wing2={'rotation': y((0, 18), (2.0, 18))},
                      Wing5={'rotation': y((0, -18), (2.0, -18))},
                      Tail={'rotation': z((0, -14), (2.0, -14))},
                      Tail2={'rotation': y((0, 12), (1.0, 16), (2.0, 12))}),
    # getting up from it: the head shakes the daze off, the body rises, the wings snap open
    'shake_off': clip(1.4,
                      Body2={'position': [(0, 0, -16, 0), (0.6, 0, -6, 0), (1.0, 0, 1, 0), (1.4, 0, 0, 0)]},
                      Neck3={'rotation': z((0, 6), (0.5, 4), (1.0, 8), (1.4, 0))},
                      Neck={'rotation': [(0, 0, 0, 4), (0.45, 0, 0, 0), (0.7, 10, 0, 4), (0.85, -10, 0, 4), (1.0, 8, 0, 2), (1.15, -4, 0, 0), (1.4, 0, 0, 0)]},
                      Head={'rotation': [(0, 0, 8, -8), (0.5, 0, 0, 0), (0.65, 0, 22, 0), (0.8, 0, -22, 0), (0.95, 0, 16, 0), (1.1, 0, -10, 0), (1.4, 0, 0, 0)]},
                      Jaw={'rotation': z((0, -6), (0.7, -18), (1.4, 0))},
                      Wing={'rotation': x((0, -24), (0.9, 30), (1.4, 0))},
                      Wing4={'rotation': x((0, 24), (0.9, -30), (1.4, 0))}),
    # standing: it looks one way, then the other, the head tilting as it searches
    'look_around': clip(5.0,
                        Neck3={'rotation': [(0, 0, 0, 0), (1.2, 0, -14, 6), (2.2, 0, -14, 6), (3.4, 0, 16, 8), (4.2, 0, 16, 8), (5.0, 0, 0, 0)]},
                        Neck={'rotation': [(0, 0, 0, 0), (1.2, 0, -16, 4), (2.2, 0, -18, 4), (3.4, 0, 18, 6), (4.2, 0, 18, 6), (5.0, 0, 0, 0)]},
                        Neck2={'rotation': [(0, 0, 0, 0), (1.2, 0, -10, 0), (3.4, 0, 12, 0), (5.0, 0, 0, 0)]},
                        Head={'rotation': [(0, 0, 0, 0), (1.3, 10, -8, -4), (2.2, -6, -10, 0), (3.5, -10, 10, -4), (4.2, 6, 8, 0), (5.0, 0, 0, 0)]},
                        Tail2={'rotation': y((0, 0), (1.5, 10), (3.5, -10), (5.0, 0))}),
    # standing: the head drops to the ground and it scents the air, short twitches, then up again
    'sniff': clip(2.6,
                  Neck3={'rotation': z((0, 0), (0.7, -12), (1.9, -12), (2.6, 0))},
                  Neck={'rotation': z((0, 0), (0.7, -18), (1.9, -18), (2.6, 0))},
                  Neck2={'rotation': z((0, 0), (0.7, -10), (1.9, -10), (2.6, 0))},
                  Head={'rotation': [(0, 0, 0, 0), (0.75, 0, 0, -14), (0.95, 0, 6, -12), (1.15, 0, -6, -15), (1.35, 0, 5, -12), (1.6, 0, 0, -14), (2.6, 0, 0, 0)]},
                  Jaw={'rotation': z((0, 0), (0.9, -4), (1.1, 0), (1.3, -4), (1.5, 0))}),
    # standing: it opens its wings wide, holds them, and folds them again
    'wing_stretch': clip(2.8,
                         Wing={'rotation': [(0, 0, 0, 0), (0.9, 38, 0, 0), (1.8, 42, 0, 0), (2.8, 0, 0, 0)]},
                         Wing4={'rotation': [(0, 0, 0, 0), (0.9, -38, 0, 0), (1.8, -42, 0, 0), (2.8, 0, 0, 0)]},
                         Wing2={'rotation': y((0, 0), (0.9, -40), (1.8, -44), (2.8, 0))},
                         Wing5={'rotation': y((0, 0), (0.9, 40), (1.8, 44), (2.8, 0))},
                         Wing3={'rotation': y((0, 0), (1.0, -30), (1.8, -30), (2.8, 0))},
                         Wing6={'rotation': y((0, 0), (1.0, 30), (1.8, 30), (2.8, 0))},
                         Neck3={'rotation': z((0, 0), (1.0, 12), (1.8, 12), (2.8, 0))},
                         Body={'rotation': z((0, 0), (1.0, 4), (1.8, 4), (2.8, 0))}),
    # a warning: the head drops level with you, the jaw parts, a low rumble
    'growl': clip(1.6,
                  Neck3={'rotation': z((0, 0), (0.4, -8), (1.2, -8), (1.6, 0))},
                  Neck={'rotation': z((0, 0), (0.4, -12), (1.2, -12), (1.6, 0))},
                  Head={'rotation': z((0, 0), (0.4, 10), (1.2, 10), (1.6, 0))},
                  Jaw={'rotation': z((0, 0), (0.4, -14), (0.7, -10), (1.0, -16), (1.6, 0))},
                  Body={'rotation': z((0, 0), (0.4, -3), (1.2, -3), (1.6, 0))}),
}


def main():
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, 'w') as f:
        json.dump({'format_version': '1.8.0', 'animations': ANIMS}, f, indent=1)
    print(OUT, len(ANIMS), 'clips')


if __name__ == '__main__':
    main()
