#!/usr/bin/env python3
"""The King's effect files for the gem-fed overhaul (docs/GEMFED_OVERHAUL.md, docs/VFX.md for the format): vfx/antarchy/king/<name>.json.
His look: gilded gold (tint) and the element of the head that acts (tint2: fire orange, crown lightning pale gold, frost blue), chosen by the code.

    python3 tools/gen_king_vfx.py
"""
import json
import os

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics', 'vfx', 'antarchy', 'king')

FADE = [[0, 1], [1, 0]]
POP = [[0, 0.5], [0.3, 1, 'out'], [1, 0.8]]


def flash(size, tex='flare', up=0.6):
    return {'tex': tex, 'emit': {'burst': 1}, 'offset': [0, up, 0], 'life': 5, 'size': size, 'rot': 0, 'color': [[0, 'white'], [1, 'tint2']],
            'alpha': FADE, 'sizeLife': POP}


def ring(radius, dur=10, tex='shock', width=1.4, color='tint2:0.6'):
    return {'type': 'ring', 'tex': tex, 'dur': dur, 'offset': [0, 0.12, 0], 'radius': [[0, 0.4], [1, radius, 'out3']], 'width': [[0, width], [1, 0.2]],
            'color': [[0, color], [1, 'tint2*0.4']], 'alpha': FADE}


def sparks(n, speed=(0.4, 1.0), up=0.6, spread=70, tex='streak'):
    return {'tex': tex, 'emit': {'burst': n}, 'life': [6, 14], 'size': [0.12, 0.26], 'stretch': 3.0, 'offset': [0, up, 0],
            'vel': {'mode': 'rand', 'speed': list(speed), 'spread': spread}, 'gravity': 0.05, 'drag': 0.9,
            'color': [[0, 'white'], [0.3, 'tint:0.7'], [1, 'tint*0.5']], 'alpha': [[0, 1], [0.7, 1], [1, 0]]}


def smoke(n, r=1.0, life=(30, 50), size=(2.0, 3.4), delay=2, dark=True):
    return {'tex': 'smoke', 'blend': 'alpha', 'emit': {'burst': n}, 'offset': [0, 0.8, 0], 'shape': {'type': 'sphere', 'r': r},
            'vel': {'mode': 'up', 'speed': [0.05, 0.16], 'spread': 40}, 'life': list(life), 'size': list(size), 'sizeLife': [[0, 0.5], [1, 2.0, 'out']],
            'drag': 0.93, 'spin': [-3, 3], 'color': [[0, '#2c2622' if dark else '#d8dde4'], [1, '#6a645e' if dark else '#f2f4f8']],
            'alpha': [[0, 0], [0.12, 0.75], [1, 0]], 'delay': delay}


def embers(n, r=1.0, rate=None, life=(20, 40)):
    e = {'tex': 'ember', 'emit': {'rate': rate} if rate else {'burst': n}, 'shape': {'type': 'sphere', 'r': r}, 'offset': [0, 0.4, 0],
         'vel': {'mode': 'up', 'speed': [0.04, 0.14], 'spread': 30}, 'noise': 0.04, 'life': list(life), 'size': [0.15, 0.32],
         'color': [[0, '#fff0b0'], [0.4, 'tint2'], [1, 'tint2*0.4']], 'alpha': [[0, 1], [0.8, 1], [1, 0]]}
    if rate:
        e['dur'] = n
    return e


def rocks(n, r=1.4, speed=(0.35, 0.75)):
    return {'tex': 'rock', 'blend': 'alpha', 'anim': 'random', 'emit': {'burst': n}, 'offset': [0, 0.4, 0], 'shape': {'type': 'disc', 'r': r},
            'vel': {'mode': 'up', 'speed': list(speed), 'spread': 55}, 'gravity': 0.06, 'collide': True, 'bounce': 0.25, 'life': [24, 40],
            'size': [0.3, 0.6], 'spin': [-25, 25], 'color': '#7d7770', 'alpha': [[0, 1], [0.85, 1], [1, 0]]}


EFFECTS = {
    # a Gilded Scale bursting: a gold flash, sparks and burning flakes, a small ring
    'scale_blast': [flash(5), sparks(18, (0.35, 0.8)), embers(10, 0.6, life=(14, 26)), ring(3.2, 8), smoke(5, 0.6, (20, 34), (1.2, 2.0))],
    # the fuse glow of a stuck scale before it blows (attached)
    'scale_fuse': [{'tex': 'glow', 'emit': {'rate': 0.5}, 'dur': 30, 'local': True, 'life': [6, 10], 'size': [0.8, 1.4], 'offset': [0, 0.5, 0],
                    'color': 'tint2', 'alpha': [[0, 0], [0.4, 0.9], [1, 0]]},
                   {'tex': 'ember', 'emit': {'rate': 0.4}, 'dur': 30, 'life': [10, 18], 'size': [0.1, 0.2], 'offset': [0, 0.5, 0],
                    'vel': {'mode': 'up', 'speed': [0.04, 0.1], 'spread': 30}, 'color': 'tint2', 'alpha': FADE}],
    # one arm of the Regal Cross marked on the ground (dir = the arm), a line of runes that brightens
    'cross_mark': [{'tex': 'rune', 'emit': {'burst': 14}, 'shape': {'type': 'line', 'len': 14}, 'orient': 'flat', 'offset': [0, 0.08, 0],
                    'life': 18, 'size': 1.0, 'color': 'tint', 'alpha': [[0, 0], [0.3, 0.9], [1, 0.6]], 'bright': 1.3},
                   {'tex': 'glow', 'emit': {'burst': 8}, 'shape': {'type': 'line', 'len': 14}, 'orient': 'flat', 'offset': [0, 0.06, 0], 'life': 18,
                    'size': 2.0, 'color': 'tint2', 'alpha': [[0, 0], [1, 0.7]]}],
    # a lightning strike on the cross's lane (one point)
    'cross_strike': [flash(4, 'cf_starburst', 0.8), {'tex': 'cf_lightning', 'emit': {'burst': 2}, 'anim': 'life', 'offset': [0, 3, 0], 'life': 5,
                                                     'size': [6, 7], 'orient': 'camera', 'color': [[0, 'white'], [1, 'tint2']], 'alpha': FADE},
                     sparks(10, (0.3, 0.7)), ring(2.2, 6, 'shock', 1.0)],
    # the Wall of Succession's embers and smoke where it rolls
    'wall_embers': [embers(14, 1.2, life=(16, 30)), smoke(4, 1.0, (20, 34), (1.6, 2.6), 0)],
    # a breath stream's burn left on the ground (fire), rime (frost), a lightning chain jump (beam from origin to the target)
    'burn': [embers(8, 1.0, life=(20, 34)), {'tex': 'scorch', 'emit': {'burst': 1}, 'orient': 'flat', 'offset': [0, 0.05, 0], 'life': 100, 'size': 3,
                                            'color': '#1a120e', 'blend': 'alpha', 'alpha': [[0, 0.8], [0.8, 0.6], [1, 0]]}],
    'rime': [{'tex': 'shard', 'emit': {'burst': 8}, 'shape': {'type': 'disc', 'r': 1.2}, 'offset': [0, 0.2, 0],
              'vel': {'mode': 'up', 'speed': [0.1, 0.25], 'spread': 30}, 'gravity': 0.04, 'life': [14, 24], 'size': [0.3, 0.6], 'spin': [-12, 12],
              'color': [[0, 'white'], [1, 'tint2']], 'alpha': [[0, 1], [0.8, 1], [1, 0]]},
             smoke(4, 1.0, (24, 40), (1.4, 2.4), 0, dark=False)],
    'chain': [{'type': 'beam', 'tex': 'energy', 'dur': 6, 'width': [[0, 0.6], [0.8, 0.6], [1, 0]], 'color': [[0, 'white'], [1, 'tint2']],
               'repeat': 2, 'segments': 14, 'alpha': [[0, 1], [0.8, 1], [1, 0]], 'jitter': 1.0, 'rejitter': 2, 'branches': 2},
              {'tex': 'cf_star4', 'emit': {'burst': 1}, 'life': 5, 'size': 3, 'color': 'tint2', 'alpha': FADE, 'sizeLife': POP, 'at': 'target'}],
    # wing vortices behind him in the dive (attached)
    'dive_trail': [{'tex': 'windlines', 'emit': {'rate': 1.2}, 'dur': 40, 'shape': {'type': 'sphere', 'r': 3}, 'offset': [0, 2, 0],
                    'vel': {'mode': 'dir', 'speed': [-0.6, -0.3], 'spread': 20}, 'life': [6, 10], 'size': [3, 5], 'stretch': 2.0,
                    'color': 'white', 'alpha': [[0, 0.7], [1, 0]]},
                   embers(40, 2.5, rate=1.0, life=(10, 18))],
    # the dive's impact
    'dive_shock': [flash(14), ring(14, 14, 'shock', 2.4), ring(9, 10, 'band', 1.6, 'tint:0.6'), rocks(36, 4, (0.5, 1.1)), sparks(30, (0.6, 1.3), 1.2),
                   smoke(16, 4, (40, 70), (3.5, 6.0), 3), embers(24, 4, life=(30, 50))],
    # the crown charging over him (attached): light drawn in, sparks orbiting
    'crown_charge': [{'tex': 'glow', 'emit': {'rate': 2}, 'dur': 40, 'shape': {'type': 'ring', 'r': 8}, 'offset': [0, 8, 0], 'pull': 0.05,
                      'life': [10, 16], 'size': [0.6, 1.2], 'color': 'tint', 'alpha': [[0, 0], [0.4, 1], [1, 0]], 'local': True},
                     {'tex': 'star4', 'emit': {'rate': 1}, 'dur': 40, 'shape': {'type': 'ring', 'r': 6}, 'offset': [0, 8, 0], 'swirl': 0.15,
                      'life': [12, 20], 'size': [0.4, 0.8], 'color': 'white', 'alpha': FADE, 'local': True}],
    # a head's bite landing (tint2 = that head's element)
    'bite': [flash(4, 'cfx_impact', 0.2), {'tex': 'cf_crescent', 'emit': {'burst': 1}, 'life': 6, 'size': 5, 'orient': 'dir', 'color': 'tint2',
                                          'alpha': FADE, 'sizeLife': POP}, sparks(8, (0.3, 0.6), 0.2)],
    # the wing buffet's wedge of wind (dir = his facing)
    'buffet': [{'tex': 'windlines', 'emit': {'burst': 18}, 'shape': {'type': 'cone', 'angle': 50, 'r': 2}, 'offset': [0, 1.5, 0],
                'vel': {'mode': 'dir', 'speed': [0.8, 1.4], 'spread': 40}, 'life': [6, 10], 'size': [2.5, 4], 'stretch': 2.5, 'drag': 0.9,
                'color': 'white', 'alpha': [[0, 0.8], [1, 0]]},
               {'tex': 'dust', 'blend': 'alpha', 'emit': {'burst': 20}, 'shape': {'type': 'disc', 'r': 4}, 'offset': [0, 0.3, 0],
                'vel': {'mode': 'dir', 'speed': [0.4, 0.9], 'spread': 50}, 'life': [16, 28], 'size': [1.4, 2.6], 'drag': 0.9, 'color': '#b8a890',
                'alpha': [[0, 0.7], [1, 0]]}],
    # the tail hammer landing
    'tail_crack': [flash(6, 'cf_groundspark', 0.2), ring(6, 10, 'crack', 2.0, 'tint:0.3'), rocks(20, 2.5), smoke(10, 2.5, (30, 50), (2.4, 4.0), 1)],
    # the head sweep's dust arc (dir = the swing)
    'sweep_dust': [{'tex': 'dust', 'blend': 'alpha', 'emit': {'burst': 16}, 'shape': {'type': 'line', 'len': 8}, 'offset': [0, 0.4, 0],
                    'vel': {'mode': 'dir', 'speed': [0.2, 0.5], 'spread': 60}, 'life': [16, 26], 'size': [1.2, 2.2], 'drag': 0.9,
                    'color': '#b8a890', 'alpha': [[0, 0.7], [1, 0]]}],
}


def main():
    os.makedirs(OUT, exist_ok=True)
    for name, layers in EFFECTS.items():
        json.dump({'layers': layers}, open(os.path.join(OUT, name + '.json'), 'w'), indent=1)
    print(len(EFFECTS), 'effects ->', OUT)


if __name__ == '__main__':
    main()
