#!/usr/bin/env python3
"""The Queen's new attack props (docs/GEMFED_OVERHAUL.md, the Queen), kit-bashed from Antarchy's own art (tools/fx_kit.py, docs/MOB_ART.md):
its dream sand and dream sandstone (her desert) and its blood crystal (her glass). Mirror-symmetric about x = 0. 16 px to the block, up +y.

    python3 tools/queen_props.py [check|queen_hourglass|queen_clock_shard]
"""
import sys

from fx_kit import Kit


def _anim():
    import gen_antarchy_fx
    return gen_antarchy_fx.clip, gen_antarchy_fx.smooth, gen_antarchy_fx.linear


def queen_hourglass():
    """`queen_hourglass`: an hourglass two blocks tall at size 1: dream sandstone caps on four posts, a cage of blood crystal ribs drawn in to a
    waist, the two heaps of dream sand inside. `appear` grows it out of nothing; `run` (3 s, held) drains the upper sand into the lower;
    `turn` (loop) turns it slowly; `break` bursts it."""
    clip, smooth, linear = _anim()
    k = Kit('queen_hourglass', [], 256, 256)
    k.bone('root')
    k.bone('glass', 'root', (0, 16, 0))
    k.bone('sand_top', 'glass', (0, 17, 0))
    k.bone('sand_bot', 'glass', (0, 3, 0))
    # caps and posts
    k.cube('glass', [-10, 0, -10], [20, 3, 20], 'sandstone')
    k.cube('glass', [-10, 29, -10], [20, 3, 20], 'sandstone')
    k.cube('glass', [-6, 32, -6], [12, 2, 12], 'sandstone')
    for z in (-10, 8):
        k.pair(k.cube, 'glass', 'glass', [-10, 3, z], [2, 26, 2], 'sandstone')
    # the crystal cage: ribs at the four diagonals, wide at the bulbs, in at the waist
    for z in (-1, 1):
        for (y, h, r) in ((3, 6, 7), (9, 4, 4), (13, 3, 1.5), (16, 4, 4), (20, 9, 7)):
            x0 = r - 1
            zz = z * r - (1 if z > 0 else 1)
            k.pair(k.cube, 'glass', 'glass', [x0 - 1, y, zz], [2, h, 2], 'crystal')
    # the sand: a heap in each bulb (scaled by the clips)
    k.cube('sand_top', [-5, 20, -5], [10, 7, 10], 'sand')
    k.cube('sand_top', [-3, 18, -3], [6, 2, 6], 'sand')
    k.cube('sand_bot', [-5, 3, -5], [10, 5, 10], 'sand')
    k.cube('sand_bot', [-3, 8, -3], [6, 2, 6], 'sand')
    k.cube('glass', [-0.5, 10, -0.5], [1, 10, 1], 'sand')
    anims = {
        'appear': clip(0.8, {'root': {'scale': smooth([(0, [0, 0, 0]), (0.5, [1.15, 1.15, 1.15]), (0.8, [1, 1, 1])]),
                                     'rotation': smooth([(0, [0, -90, 0]), (0.8, [0, 0, 0])])}}),
        'run': clip(3.0, {'sand_top': {'scale': smooth([(0, [1, 1, 1]), (3.0, [0.2, 0.05, 0.2])])},
                          'sand_bot': {'scale': smooth([(0, [0.3, 0.2, 0.3]), (3.0, [1, 1.2, 1])])}}, hold=True),
        'turn': clip(4.0, {'glass': {'rotation': linear([(0, [0, 0, 0]), (4.0, [0, 360, 0])])}}, loop=True),
        'break': clip(0.5, {'root': {'scale': smooth([(0, [1, 1, 1]), (0.15, [1.3, 0.8, 1.3]), (0.5, [0, 0, 0])])}}, hold=True),
    }
    k.write(anims)
    return k


def queen_clock_shard():
    """`queen_clock_shard`: one hour of Twelve Hours: a blade of blood crystal a block and a half long, pointing +z (at the target), its haft in
    dream sandstone. `form` grows it; `spin` (loop) turns it slowly on its long axis while it waits."""
    clip, smooth, linear = _anim()
    k = Kit('queen_clock_shard', [], 128, 128)
    k.bone('root')
    k.bone('blade', 'root', (0, 0, 0))
    k.cube('blade', [-2, -2, -4], [4, 4, 18], 'crystal')
    k.cube('blade', [-1, -1, 14], [2, 2, 6], 'crystal')
    k.pair(k.cube, 'blade', 'blade', [-4, -1, -2], [2, 2, 10], 'crystal', rot=[0, -12, 0], pivot=[-3, 0, -2])
    k.cube('blade', [-3, -3, -8], [6, 6, 4], 'sandstone')
    anims = {
        'form': clip(0.5, {'root': {'scale': smooth([(0, [0, 0, 0]), (0.35, [1.2, 1.2, 1.2]), (0.5, [1, 1, 1])])}}),
        'spin': clip(1.0, {'blade': {'rotation': linear([(0, [0, 0, 0]), (1.0, [0, 0, 360])])}}, loop=True),
    }
    k.write(anims)
    return k


ALL = [queen_hourglass, queen_clock_shard]

if __name__ == '__main__':
    bad = False
    for fn in ALL:
        if len(sys.argv) > 1 and sys.argv[1] not in ('check', fn.__name__):
            continue
        k = fn()
        a = k.asymmetric()
        if a:
            bad = True
            print(fn.__name__, 'asymmetric:', a)
        print('wrote', fn.__name__)
    sys.exit(1 if bad else 0)
