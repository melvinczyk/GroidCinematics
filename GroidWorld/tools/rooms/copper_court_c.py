"""Copper / flow_court_c: THE VERDIGRIS CISTERN (45 x 12 x 45, gates W on z=22, N and S on x=22). Miniboss court.
The works' quench water, and the damp stage of its copper: a long tank across the north of the hall, knee-deep and still, crossed by one causeway of oxidised copper plate from the north gate
to an island with the valve post (a copper column, lightning rods, a hand wheel of iron bars). Four oxidised columns stand in the water. The south of the hall, from the tank to the south gate,
is the cistern's dry floor: open, level, 17+ across, so the fight has room (RoomMetaTest, Arena.Space). The walls are verdigris above a dark footing, with a pipe run from the east wall; inlet
pipes in the north wall; ribs of polished deepslate under the roof. The south-east corner has dropped: a heap of bricks and green plate in the walk. The tank is sealed: the floor row's own
solid blocks and a polished-deepslate kerb on every side of the water (copper_kit.contain_check).
Template: git show de510456f:GroidWorld/.../copper/delve/flow_court_c.nbt. Run from GroidWorld/: python tools/rooms/copper_court_c.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from copper_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 45
f(0, 0, 0, 44, 11, 44, DB); f(0, 1, 0, 44, 1, 44, PA)
air(E, 2, 2, 2, 42, 9, 42); f(2, 10, 2, 42, 10, 42, DT)
gate(E, "w", 22, N); gate(E, "n", 22, N); gate(E, "s", 22, N)
# floor: tile paths from the gates, smooth-stone patches, a few cracked tiles
for (x0, z0, x1, z1) in ((3, 24, 8, 30), (37, 30, 41, 36), (4, 36, 9, 41)): f(x0, 1, z0, x1, 1, z1, SM)
f(2, 1, 21, 9, 1, 23, DT); f(21, 1, 2, 23, 1, 5, DT); f(21, 1, 22, 23, 1, 42, DT)
for (x, z) in ((5, 22), (22, 4), (22, 30), (22, 38), (8, 21), (30, 28)): s(x, 1, z, CDT)
# the tank: x 9..35, z 6..20, floor sunk to y=0, water at y=1, a kerb of polished deepslate all round (x=8, x=36, z=5, z=21)
f(9, 0, 6, 35, 0, 20, DT)
f(9, 1, 6, 35, 1, 20, "water")
for x in range(8, 37): s(x, 1, 5, PD); s(x, 1, 21, PD)
for z in range(5, 22): s(8, 1, z, PD); s(36, 1, z, PD)
# the causeway: x 21..23 from the north walk (z=5) across to the south edge (z=21), plate flush with the floor, weathered at the island
for x in (21, 22, 23):
    for z in range(5, 22): s(x, 1, z, cu("cut_copper", 3 if (x + z) % 5 else 2))
# the island: 5x5 of weathered plate at (22, 13), the valve post
f(20, 1, 11, 24, 1, 15, cu("cut_copper", 2)); f(22, 2, 13, 22, 7, 13, cu("copper_block", 3))
f(21, 2, 13, 23, 2, 13, cu("cut_copper", 2)); f(22, 2, 12, 22, 2, 14, cu("cut_copper", 2))
s(22, 8, 13, ROD + "[facing=up,powered=false,waterlogged=false]")
for (x, y, z) in ((21, 5, 13), (23, 5, 13), (22, 5, 12), (22, 5, 14)): s(x, y, z, "iron_bars")
f(20, 6, 13, 24, 6, 13, "iron_bars"); f(22, 6, 11, 22, 6, 15, "iron_bars"); s(22, 6, 13, cu("copper_block", 2))
# four columns in the water
for (x, z) in ((13, 9), (31, 9), (13, 17), (31, 17)):
    f(x - 1, 1, z - 1, x + 1, 1, z + 1, cu("cut_copper", 2)); f(x, 1, z, x, 8, z, cu("copper_block", 3)); s(x, 2, z, cu("cut_copper", 3)); s(x, 9, z, PD)
# pilasters and ribs
for x in range(6, 40, 6):
    for z in (2, 42): f(x, 2, z, x, 8, z, PD); s(x, 9, z, cu("cut_copper", 2)); s(x, 2, z, cu("cut_copper", 2))
for z in range(6, 40, 6):
    for x in (2, 42): f(x, 2, z, x, 8, z, PD); s(x, 9, z, cu("cut_copper", 2)); s(x, 2, z, cu("cut_copper", 2))
for z in (12, 33): f(3, 9, z, 41, 9, z, PD)
for x in (12, 33): f(x, 9, 3, x, 9, 41, PD)
# lamps over the tank only: nothing hangs over the dry floor
for (x, z) in ((12, 12), (33, 12), (22, 12)): hang(E, x, z, 9, 3)
for (x, z) in ((3, 3), (41, 3)): pass
# verdigris on the walls: plates in some bays, a dark footing course elsewhere (north and south walls z=1/43)
for (x0, x1, h, age) in ((3, 8, 6, 3), (15, 19, 5, 3), (26, 30, 7, 2), (36, 41, 6, 3)):
    for z in (1, 43): f(x0, 3, z, x1, h, z, cu("cut_copper", age)); f(x0, 2, z, x1, 2, z, PD)
for (z0, z1, h, age) in ((3, 8, 5, 3), (13, 18, 6, 2), (26, 31, 6, 3), (36, 41, 7, 3)):
    f(1, 3, z0, 1, h, z1, cu("cut_copper", age)); f(1, 2, z0, 1, 2, z1, PD)
# east wall: a pipe run at y=4 from the wall, a copper tank on it
f(36, 4, 24, 42, 4, 24, cu("cut_copper", 2)); s(40, 5, 24, cu("copper_block", 1)); s(40, 4, 24, cu("copper_block", 1))
# north inlet pipes
for x in (14, 31):
    f(x, 5, 1, x, 7, 1, cu("cut_copper", 2)); f(x, 5, 2, x, 5, 2, cu("cut_copper_slab", 2, "[type=top]"))
# the south-east corner has dropped: a heap of bricks and green plate in the walk, the roof broken above
for (x, z, h) in ((38, 38, 3), (39, 38, 2), (38, 39, 2), (37, 38, 1), (39, 39, 1), (40, 37, 1), (37, 40, 1), (38, 37, 0), (40, 40, 0)):
    for y in range(2, 3 + h): s(x, y, z, cu("cut_copper", 3) if (x + y) % 3 == 0 else (CDB if (x + y + z) % 2 else DB))
f(37, 9, 37, 41, 9, 41, "air"); f(37, 10, 37, 41, 10, 41, "tuff")
markers(E, [(8, 2, 27, "white"), (36, 2, 27, "white"), (12, 2, 36, "light_gray"), (30, 2, 36, "light_gray"), (22, 2, 26, "black"), (22, 2, 40, "gray"), (14, 2, 30, "cyan"), (30, 2, 30, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT)
bad = contain_check(E)
print("saved", OUT, "water contained" if not bad else "LEAKS %s" % bad[:6])
