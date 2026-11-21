#!/usr/bin/env python3
"""Where each piece of a jigsaw structure sits, read from the pieces' own jigsaws (no guessing): from a start piece, every jigsaw whose target
names another piece of the set places that piece so the two jigsaws meet face to face, as the game's jigsaw assembler does with no rotation.
Mebahel's mega-structures (Blackreach, Raldbthar, the Draugr Bastion and Fort) are built this way: their pieces are tiles of one building.

    python tools/jigsaw_layout.py <structures dir> <start piece> [piece ...]     prints each piece's offset and the whole box

Used by tools/make_mebahel_rooms.py through layout().
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import room_check as rc

DIRS = {"north": (0, 0, -1), "south": (0, 0, 1), "west": (-1, 0, 0), "east": (1, 0, 0), "up": (0, 1, 0), "down": (0, -1, 0)}
OPP = {"north": "south", "south": "north", "west": "east", "east": "west", "up": "down", "down": "up"}


def jigsaws(path):
    size, g, props, nbt, _ = rc.load(path)
    out = []
    for p, n in g.items():
        if n == "minecraft:jigsaw":
            d = nbt[p]
            out.append((p, props[p].get("orientation", "north_up").split("_")[0], d.get("name", "").split(":")[-1], d.get("target", "").split(":")[-1]))
    return size, out


def layout(folder, start, pieces=None):
    """{piece: (dx, dy, dz)} for every piece reachable from {start} through jigsaws in {pieces} (default: all in {folder}), and the box
    (x0, y0, z0, x1, y1, z1). A piece a jigsaw targets is found by the name of its own jigsaw."""
    names = pieces or [f[:-4] for f in os.listdir(folder) if f.endswith(".nbt")]
    info = {n: jigsaws(os.path.join(folder, n + ".nbt")) for n in names}
    by_name = {}
    for n, (_, js) in info.items():
        for (p, face, name, target) in js:
            if name and name != "empty": by_name.setdefault(name, []).append((n, p, face))
    off = {start: (0, 0, 0)}
    q = [start]
    while q:
        n = q.pop(0)
        ox, oy, oz = off[n]
        for (p, face, name, target) in info[n][1]:
            for (m, mp, mface) in by_name.get(target, []):
                if m in off or m not in info or mface != OPP[face]:
                    continue
                d = DIRS[face]
                off[m] = (ox + p[0] + d[0] - mp[0], oy + p[1] + d[1] - mp[1], oz + p[2] + d[2] - mp[2])
                q.append(m)
    lo = [min(off[n][i] for n in off) for i in range(3)]
    hi = [max(off[n][i] + info[n][0][i] - 1 for n in off) for i in range(3)]
    return off, tuple(lo + hi), info


if __name__ == "__main__":
    off, box, info = layout(sys.argv[1], sys.argv[2], sys.argv[3:] or None)
    for n in sorted(off, key=lambda k: off[k]): print(n, off[n], info[n][0])
    print("box", box, "size", tuple(box[i + 3] - box[i] + 1 for i in range(3)), len(off), "pieces")
