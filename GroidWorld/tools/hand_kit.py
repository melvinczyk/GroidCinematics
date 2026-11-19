"""Small helpers shared by the hand-room scripts in tools/rooms/ (one script per room: its design is written in the script's header).
They only place what a script tells them to; nothing here decides a room's layout."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hand_room import *

BASE = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "src/main/resources/data/groidcinematics/structures")
SOLID = ("bricks", "pillar", "tiles", "_block", "ice", "planks", "bookshelf", "barrel", "_wall", "stone", "slate", "rock", "galena", "scrap", "sand", "copper", "metal", "deepslate", "andesite", "sculk", "cobble", "gold")


def start(set_name, room, backup=None):
    """Open the room's ORIGINAL file (kept in backup dir the first time) so its jigsaws can be copied; returns (E, jig)."""
    src = os.path.join(BASE, set_name, "delve", room + ".nbt")
    E = Ed(src)
    jb = {p: E.R.b[p] for p in E.jigsaws()}; jn = {p: E.R.nbt[p] for p in jb}
    E.R.b.clear(); E.R.nbt.clear()
    return E, (jb, jn), src


def put_jigsaws(E, jig):
    for p in jig[0]: E.R.b[p] = jig[0][p]; E.R.nbt[p] = jig[1][p]


def connect(E, names=("iron_bars", "black_steel_fence", "spruce_fence")):
    """Give bars and fences their connections from their neighbours (the structure is placed with no block updates)."""
    def solid(x, y, z):
        n = E.g(x, y, z)
        return (x, y, z) in E.R.b and any(k in n for k in SOLID) and "stairs" not in n and "slab" not in n
    for (x, y, z), (n, p) in list(E.R.b.items()):
        nm = n.split(":")[-1]
        if nm in names:
            pr = dict(p)
            for d, (dx, dz) in (("east", (1, 0)), ("west", (-1, 0)), ("south", (0, 1)), ("north", (0, -1))):
                nb = E.g(x + dx, y, z + dz)
                pr[d] = "true" if (nb == nm or solid(x + dx, y, z + dz)) else "false"
            pr.setdefault("waterlogged", "false")
            E.R.b[(x, y, z)] = (n, pr)


def finish(E, out):
    connect(E)
    shell(E, keep=2); trim_base(E)
    E.save(out)
    return out
