"""Copper hallways with lava in them: THE SLAG DUCT (13 x 9 x 17, doors N and S on x=6) and THE SLAG WELL (13 x 9 x 13, doors W, E on z=6 and S on x=6).
Passages of the Works: the foundry's molten feed ran through its middle. In the Slag Duct a single lava channel runs down the middle row of the hall between two walkways, in two
pools split by a stone crossing; a copper pipe comes down at its head and the stone kerb either side marks it. In the Slag Well a lava pool fills the north alcove behind the
junction, fed by a pipe from the wall, and the roads pass it on three sides. Lava is open (the floor row y=1 is solid round every pool, caps at the ends): copper_kit.contain_check
must say "contained". The jigsaws are the Duct's (copper/room_in) moved to the doors of each new size.
Run from GroidWorld/: python tools/rooms/copper_hallways.py <duct template> <junction template> <out run> <out well>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from copper_kit import *


def blank(tpl, sx, sy, sz):
    E, jig = start(tpl)
    E.R.sx, E.R.sy, E.R.sz = sx, sy, sz
    return E, jig


def jig_at(jig, cells):
    """the template's first jigsaw block as many doors: cells = [((x, y, z), orientation)]"""
    (b, p), = [(jig[0][k], jig[1][k]) for k in list(jig[0])[:1]]
    return [(c, (b[0], {"orientation": o}), p) for c, o in cells]


def walls_and_roof(E, sx, sz, sy=9):
    f = E.fill
    f(0, 0, 0, sx - 1, sy - 1, sz - 1, DB); f(0, 1, 0, sx - 1, 1, sz - 1, PA)
    air(E, 2, 2, 2, sx - 3, sy - 3, sz - 3); f(2, sy - 2, 2, sx - 3, sy - 2, sz - 3, DT)


def pilasters(E, xs, zs_w, zs_e, x_w=2, x_e=None, y2=6):
    for z in zs_w: E.fill(x_w, 2, z, x_w, y2, z, PD); E.s(x_w, y2, z, cu("cut_copper", 1)); E.s(x_w, 2, z, cu("cut_copper", 1))
    for z in zs_e: E.fill(x_e, 2, z, x_e, y2, z, PD); E.s(x_e, y2, z, cu("cut_copper", 1)); E.s(x_e, 2, z, cu("cut_copper", 1))


# ================= the Slag Duct =================
E, jig = blank(sys.argv[1], 13, 9, 17); s, f, g = E.s, E.fill, E.g
walls_and_roof(E, 13, 17)
gate(E, "n", 6, 17); gate(E, "s", 6, 17)
f(5, 1, 2, 7, 1, 14, DT)                                                        # a tile runner under the middle first, the channel replaces it
for x in (2, 3, 4, 8, 9, 10):
    for z in (3, 7, 10, 14): s(x, 1, z, CDT) if (x + z) % 3 == 0 else None
f(2, 1, 4, 3, 1, 5, SM); f(9, 1, 11, 10, 1, 12, SM)
# the channel: x=6, z 5..11, a crossing of tile at z=8; kerbs x=5 and x=7 (z 4..12), caps at z=4 and z=12 (the kerb row), floor row solid all round
for z in range(4, 13):
    s(5, 1, z, PD); s(7, 1, z, PD)
    s(6, 1, z, PD if z in (4, 12) else ("lava" if z != 8 else DT))
for z in (4, 12): s(5, 1, z, PD); s(7, 1, z, PD)
for z in (5, 6, 7, 9, 10, 11):
    for x in (5, 7): s(x, 2, z, PSLAB + "[type=bottom]") if z in (5, 11) else None       # a low kerb at the pool ends
# the feed: a copper pipe down from the roof at the head of the channel, ending in a rod pointing at the lava
f(6, 2, 3, 6, 5, 3, cu("cut_copper", 1)); s(6, 6, 3, cu("cut_copper", 1))
s(6, 2, 4, "air") if False else None
s(6, 5, 4, ROD + "[facing=down,powered=false,waterlogged=false]") if False else None
# walls: pilasters every 4 on both sides, a lit lamp in each bay, pipe runs with rods along the east wall
pilasters(E, None, (4, 8, 12), (4, 8, 12), 2, 10)
for z in (6, 10): s(2, 4, z, "redstone_lamp[lit=true]"); s(10, 4, z, "redstone_lamp[lit=true]")
for z in range(3, 15): s(1, 3, z, cu("cut_copper", 2)) if z % 4 else None
for z in (6, 10): f(1, 2, z, 1, 6, z, cu("cut_copper", 3))
for z in (5, 9, 13): s(10, 6, z, ROD + "[facing=down,powered=false,waterlogged=false]") if False else None
hang(E, 3, 8, 5, 2) if False else None
for z in (6, 11):
    for x in (4, 8): hang(E, x, z, 6, 2)
for (x, z) in ((3, 6), (9, 11)): pass
markers(E, [(3, 2, 8, "white"), (9, 2, 8, "white"), (3, 2, 12, "light_gray"), (9, 2, 5, "light_gray")]) if False else None
for (x, y, z), st, nb in jig_at(jig, [((6, 1, 0), "north_up"), ((6, 1, 16), "south_up")]):
    E.R.b[(x, y, z)] = st; E.R.nbt[(x, y, z)] = nb
stair_pass(E)
finish(E, sys.argv[3]); print("duct", "contained" if not contain_check(E) else contain_check(E)[:4])

# ================= the Slag Well =================
E, jig = blank(sys.argv[2], 13, 9, 13); s, f, g = E.s, E.fill, E.g
walls_and_roof(E, 13, 13)
gate(E, "w", 6, 13); gate(E, "e", 6, 13); gate(E, "s", 6, 13)
f(2, 1, 5, 10, 1, 7, DT); f(5, 1, 7, 7, 1, 10, DT)
f(2, 1, 9, 4, 1, 10, SM); f(8, 1, 9, 10, 1, 10, SM)
# the pool: x 4..8, z 2..4 in the north alcove, a kerb round it (row z=5 is the crossing's edge, x=3 and x=9 the sides, the wall is the north cap)
for x in range(3, 10):
    for z in range(2, 6): s(x, 1, z, PD)
for x in range(4, 9):
    for z in range(2, 5): s(x, 1, z, "lava")
for x in range(3, 10): s(x, 2, 5, PSLAB + "[type=bottom]") if x in (3, 9) else None
f(6, 2, 2, 6, 5, 2, cu("cut_copper", 1)); s(6, 6, 2, cu("cut_copper", 1))
for x in (4, 8): f(x, 2, 2, x, 4, 2, "air")
pilasters(E, None, (3, 9), (3, 9), 2, 10)
s(2, 4, 6, "redstone_lamp[lit=true]") if False else None
for z in (3, 9): s(2, 4, z, "redstone_lamp[lit=true]"); s(10, 4, z, "redstone_lamp[lit=true]")
for x in (4, 8): hang(E, x, 6, 6, 2)
for (x, y, z), st, nb in jig_at(jig, [((0, 1, 6), "west_up"), ((12, 1, 6), "east_up"), ((6, 1, 12), "south_up")]):
    E.R.b[(x, y, z)] = st; E.R.nbt[(x, y, z)] = nb
stair_pass(E)
finish(E, sys.argv[4]); print("well", "contained" if not contain_check(E) else contain_check(E)[:4])
