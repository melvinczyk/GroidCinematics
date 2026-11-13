#!/usr/bin/env python3
"""The Queen's effect files for the gem-fed overhaul (docs/GEMFED_OVERHAUL.md, docs/VFX.md for the format): vfx/antarchy/queen/<name>.json.
Her look: tint = deep violet (gravity), tint2 = blood-crystal red or dream-sand, chosen by the code. Built on gen_king_vfx's layer helpers.

    python3 tools/gen_queen_vfx.py
"""
import json
import os

from gen_king_vfx import flash, ring, sparks, smoke, rocks, FADE

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics', 'vfx', 'antarchy', 'queen')


def shards(n, speed=(0.3, 0.8), up=1.0):
    return {'tex': 'shard', 'emit': {'burst': n}, 'offset': [0, up, 0], 'vel': {'mode': 'rand', 'speed': list(speed), 'spread': 80}, 'gravity': 0.04,
            'drag': 0.92, 'life': [10, 20], 'size': [0.3, 0.6], 'spin': [-20, 20], 'color': [[0, 'white'], [0.3, 'tint2'], [1, 'tint*0.6']],
            'alpha': [[0, 1], [0.7, 1], [1, 0]]}


def dust_line(n, length, color='#a99a86', speed=(0.2, 0.5)):
    return {'tex': 'dust', 'blend': 'alpha', 'emit': {'burst': n}, 'shape': {'type': 'line', 'len': length}, 'offset': [0, 0.4, 0],
            'vel': {'mode': 'dir', 'speed': list(speed), 'spread': 60}, 'life': [16, 28], 'size': [1.2, 2.4], 'drag': 0.9, 'color': color,
            'alpha': [[0, 0.7], [1, 0]]}


EFFECTS = {
    # Event Horizon: the ring the ground caves into (telegraph, 16 ticks), and her landing in it
    'horizon_mark': [ring(5.5, 20, 'rune', 1.0, 'tint:0.8'), {'tex': 'dust', 'blend': 'alpha', 'emit': {'rate': 3}, 'dur': 18, 'shape': {'type': 'ring', 'r': 5.5},
                     'offset': [0, 0.2, 0], 'vel': {'mode': 'up', 'speed': [0.05, 0.12], 'spread': 20}, 'life': [12, 18], 'size': [1.0, 1.8], 'drag': 0.9,
                     'color': '#8d7f9a', 'alpha': [[0, 0.6], [1, 0]]}],
    'horizon_impact': [flash(9, 'cf_burst', 0.4), ring(9, 12, 'shock', 2.0), ring(6, 16, 'crack', 2.4, 'tint:0.35'), rocks(30, 4.0, (0.5, 1.0)),
                       smoke(12, 4.0, (30, 50), (2.4, 4.0), 2)],
    # Void Maw's snap where the jaw closes (the black hole itself is an entity)
    'maw_snap': [flash(4, 'cfx_impact', 0.6), shards(10)],
    # Tidal Lock: dust off the swept tail (dir = the sweep)
    'tail_drag': [dust_line(14, 6)],
    # a clock shard striking, and one forming
    'shard_hit': [flash(2.5, 'cfx_spark', 0.8), shards(8, (0.2, 0.5))],
    'shard_form': [{'tex': 'glow', 'emit': {'burst': 1}, 'offset': [0, 0, 0], 'life': 10, 'size': 2.2, 'color': 'tint2', 'alpha': [[0, 0.8], [1, 0]]}],
    # Wing Shear's cut scored into the ground (dir = her pass)
    'shear_cut': [{'tex': 'crack', 'emit': {'burst': 1}, 'orient': 'flat', 'offset': [0, 0.06, 0], 'life': 60, 'size': 5, 'stretch': 3.0,
                   'color': 'tint:0.5', 'alpha': [[0, 0.9], [0.8, 0.9], [1, 0]]}, rocks(10, 2.0), dust_line(10, 8)],
    # Rewind snapping a target back to its mark
    'rewind_snap': [flash(4, 'cfx_clash', 1.0), ring(3, 10, 'rune', 0.8, 'tint2:0.8'), shards(12, (0.2, 0.6))],
    # the downbeat under her chest
    'downbeat': [ring(8, 10, 'shock', 1.8), {'tex': 'dust', 'blend': 'alpha', 'emit': {'burst': 26}, 'shape': {'type': 'disc', 'r': 5}, 'offset': [0, 0.3, 0],
                 'vel': {'mode': 'out', 'speed': [0.4, 0.9]}, 'life': [16, 26], 'size': [1.4, 2.6], 'drag': 0.9, 'color': '#a99a86', 'alpha': [[0, 0.7], [1, 0]]}],
    # The Hour Falls: a fall of dream sand onto one spot (its tell is 'sand_mark')
    'sand_mark': [ring(2.2, 12, 'rune', 0.6, 'tint2:0.8')],
    'sand_fall': [{'tex': 'dust', 'blend': 'alpha', 'emit': {'burst': 16}, 'shape': {'type': 'disc', 'r': 1.2}, 'offset': [0, 9, 0],
                   'vel': {'mode': 'dir', 'speed': [0.8, 1.2], 'spread': 6}, 'life': [8, 12], 'size': [0.8, 1.4], 'stretch': 2.0, 'color': 'tint2',
                   'alpha': [[0, 0.9], [1, 0.4]]}, rocks(8, 1.4), ring(2.4, 8, 'shock', 1.0, 'tint2:0.6')],
    # her blink: the moment breaking where she was
    'blink_burst': [flash(7, 'cfx_clash', 6), shards(24, (0.4, 1.0), 6)],
}


def main():
    os.makedirs(OUT, exist_ok=True)
    for name, layers in EFFECTS.items():
        json.dump({'layers': layers}, open(os.path.join(OUT, name + '.json'), 'w'), indent=1)
    print(len(EFFECTS), 'effects ->', OUT)


if __name__ == '__main__':
    main()
