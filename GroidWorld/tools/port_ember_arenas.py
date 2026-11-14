#!/usr/bin/env python3
"""Cuts the two Ember and Icicle boss arenas out of their dungeons for the Memory Hall (docs/delve/MEMORY_HALL.md), block for block:

  ice_sentinel_arena    the Cryos Technomantic Vault's room C8 ("Arena Principal del Ice Sentinel", the original's CryosVaultSpatialData): the round
                        chamber with its four teleport columns and the cross of bridges, x 11..73, y 0..38, z 18..80 of icesentineldungeon.nbt,
                        cut to a circle of radius 32 (the vault's other rooms touch its rim). The Sentinel's statue stood at its middle (31, 4, 31).
  fire_gargoyle_arena   the Emberbound Cathedral's great hall (fgdungeon.nbt x 4..102, y 0..32, z 10..110): a closed hall with its lava ring and
                        the dais the Fire Gargoyle's guardian stood on (50, 4, 51); the cathedral's upper floors are not taken.

The mod's blocks become ours (groidcinematics:ei_<id>, added/ember/EiBlocks; its "place void" marker is air), chests keep no loot table, the mobs
and statues are left out. Structures land in data/groidcinematics/structures/ember/.

  python tools/port_ember_arenas.py <ember_and_icicle jar unzipped>     (from GroidWorld/)
"""
import os
import sys

import nbtlib
from nbtlib import Compound, Int, List, String

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import fastnbt

OUT = os.path.join(HERE, '..', 'src', 'main', 'resources', 'data', 'groidcinematics', 'structures', 'ember')
ARENAS = {
    'ice_sentinel_arena': ('icesentineldungeon.nbt', (11, 0, 18), (73, 38, 80), 32),
    'fire_gargoyle_arena': ('fgdungeon.nbt', (4, 0, 10), (102, 32, 110), 0),
}
MID = 'ember_and_icicle:'
AIR = {MID + 'place_void_block_structure'}


def cut(src, lo, hi, r):
    size, pal, blocks, _ = fastnbt.structure(src)
    cx, cz = (lo[0] + hi[0]) / 2, (lo[2] + hi[2]) / 2
    states, index, out = [], {}, []
    for (x, y, z, s, nbt) in blocks:
        if not all(lo[i] <= v <= hi[i] for i, v in enumerate((x, y, z))):
            continue
        if r and (x - cx) ** 2 + (z - cz) ** 2 > r * r:
            continue
        name, props = pal[s]
        if name == 'minecraft:structure_void':
            continue
        if name in AIR:
            name, props = 'minecraft:air', {}
        if name.startswith(MID):
            name = 'groidcinematics:ei_' + name[len(MID):]
        elif not name.startswith('minecraft:'):
            raise SystemExit('a block of another mod: ' + name)
        key = (name, tuple(sorted(props.items())))
        if key not in index:
            index[key] = len(states)
            st = Compound({'Name': String(name)})
            if props:
                st['Properties'] = Compound({k: String(v) for k, v in props.items()})
            states.append(st)
        b = Compound({'pos': List[Int]([Int(x - lo[0]), Int(y - lo[1]), Int(z - lo[2])]), 'state': Int(index[key])})
        if nbt is not None:
            n = dict(nbt)
            n.pop('LootTable', None)
            n.pop('LootTableSeed', None)
            b['nbt'] = _tag(n)
        out.append(b)
    dims = [hi[i] - lo[i] + 1 for i in range(3)]
    return Compound({'DataVersion': Int(3465), 'size': List[Int]([Int(v) for v in dims]), 'palette': List[Compound](states),
                     'blocks': List[Compound](out), 'entities': List[Compound]([])}), len(out)


def _tag(v):
    """fastnbt's plain values back to nbtlib tags (block entities: chests, bookshelves)."""
    if isinstance(v, dict):
        return Compound({k: _tag(x) for k, x in v.items()})
    if isinstance(v, bool):
        return nbtlib.Byte(int(v))
    if isinstance(v, int):
        return Int(v) if -2 ** 31 <= v < 2 ** 31 else nbtlib.Long(v)
    if isinstance(v, float):
        return nbtlib.Double(v)
    if isinstance(v, str):
        return String(v)
    if isinstance(v, list):
        if not v:
            return List[Compound]([])
        return List([_tag(x) for x in v])
    raise TypeError(type(v))


def main():
    jar = sys.argv[1]
    os.makedirs(OUT, exist_ok=True)
    for name, (f, lo, hi, r) in ARENAS.items():
        root, n = cut(os.path.join(jar, 'data', 'ember_and_icicle', 'structures', f), lo, hi, r)
        nbtlib.File(root).save(os.path.join(OUT, name + '.nbt'), gzipped=True)
        print(name, n, 'blocks')


if __name__ == '__main__':
    main()
