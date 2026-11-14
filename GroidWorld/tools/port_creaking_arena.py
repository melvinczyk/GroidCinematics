#!/usr/bin/env python3
"""The Cruncher's boss room (The Creaking Forest's boss_room.nbt, 28 x 19 x 28: a hollow pale oak with nerves in its floor) for the Memory Hall.

The mod's blocks become ours (groidcinematics:ck_<id>, added/creaking/CkBlocks); its generated amber log is the plain amber log, the block that woke the
boss (bossblockgenerated) and the jigsaws (they hung its heart trees on the walls) are air. Lands in data/groidcinematics/structures/creaking/.

  python tools/port_creaking_arena.py <the_creaking_forest jar unzipped>     (from GroidWorld/)
"""
import os
import sys

import nbtlib
from nbtlib import Compound, Int, List, String

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import fastnbt
from port_ember_arenas import _tag

OUT = os.path.join(HERE, '..', 'src', 'main', 'resources', 'data', 'groidcinematics', 'structures', 'creaking')
MID = 'the_creaking_forest:'
RENAME = {MID + 'amberinwoodgenerated': 'groidcinematics:ck_amber_in_wood'}
AIR = {MID + 'bossblockgenerated', 'minecraft:jigsaw'}
OURS = {'creaking_nerves', 'pale_stone', 'hangingflovers', 'blockof_amber', 'paleglowmushroomwall', 'hangingpalefloversdown', 'pale_oak_strippedwood',
        'rotten_pale_log', 'paleglowmushroom', 'pale_leaves', 'palelog', 'pale_smooth_stone', 'pale_oak_wood', 'amber_in_wood', 'creaking_heart',
        'pale_vines', 'pale_vines_down'}


def main():
    size, pal, blocks, _ = fastnbt.structure(os.path.join(sys.argv[1], 'data', 'the_creaking_forest', 'structures', 'boss_room.nbt'))
    states, index, out = [], {}, []
    for (x, y, z, s, nbt) in blocks:
        name, props = pal[s]
        if name in AIR:
            name, props, nbt = 'minecraft:air', {}, None
            print('boss block / jigsaw at', (x, y, z))
        name = RENAME.get(name, name)
        if name.startswith(MID):
            if name[len(MID):] not in OURS:
                raise SystemExit('a block we do not port: ' + name)
            name = 'groidcinematics:ck_' + name[len(MID):]
        elif not name.startswith(('minecraft:', 'groidcinematics:')):
            raise SystemExit('a block of another mod: ' + name)
        key = (name, tuple(sorted(props.items())))
        if key not in index:
            index[key] = len(states)
            st = Compound({'Name': String(name)})
            if props:
                st['Properties'] = Compound({k: String(v) for k, v in props.items()})
            states.append(st)
        b = Compound({'pos': List[Int]([Int(x), Int(y), Int(z)]), 'state': Int(index[key])})
        if nbt is not None:
            b['nbt'] = _tag(dict(nbt))
        out.append(b)
    # The room was dug into the ground in its mod; on a memory plot its dome's gaps open on the sky and its side jigsaws on nothing. The Cruncher's near
    # blow throws you up and its blink lands it anywhere 8 blocks off: seal it. Every column of the cave open to the top gets a cap of pale oak, and
    # every air cell on the box's rim the cave reaches is closed.
    solid = {tuple(b['pos']) for b in out if str(states[int(b['state'])]['Name']) != 'minecraft:air'}
    wood = len(states)
    states.append(Compound({'Name': String('groidcinematics:ck_pale_oak_wood'), 'Properties': Compound({'axis': String('y')})}))
    sx, sy, sz = size
    start = (14, 6, 14)
    seen, todo = {start}, [start]
    while todo:
        x, y, z = todo.pop()
        for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
            n = (x + dx, y + dy, z + dz)
            if 0 <= n[0] < sx and 0 <= n[1] < sy and 0 <= n[2] < sz and n not in solid and n not in seen:
                seen.add(n)
                todo.append(n)
    fill = {p for p in seen if p[0] in (0, sx - 1) or p[1] in (0, sy - 1) or p[2] in (0, sz - 1)}
    for (x, z) in {(p[0], p[2]) for p in seen}:
        if all((x, y, z) not in solid for y in range(sy - 3, sy)):
            fill |= {(x, sy - 2, z), (x, sy - 1, z)}
    out = [b for b in out if tuple(int(v) for v in b['pos']) not in fill]
    out += [Compound({'pos': List[Int]([Int(x), Int(y), Int(z)]), 'state': Int(wood)}) for (x, y, z) in sorted(fill)]
    print('sealed', len(fill), 'cells')
    root = Compound({'DataVersion': Int(3465), 'size': List[Int]([Int(v) for v in size]), 'palette': List[Compound](states),
                     'blocks': List[Compound](out), 'entities': List[Compound]([])})
    os.makedirs(OUT, exist_ok=True)
    nbtlib.File(root).save(os.path.join(OUT, 'boss_room.nbt'), gzipped=True)
    print('boss_room', size, len(out), 'blocks')


if __name__ == '__main__':
    main()
