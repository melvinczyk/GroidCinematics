"""Copper / flow_court_c: THE VERDIGRIS CISTERN (45 x 12 x 45, gates W on z=22, N and S on x=22). Miniboss court.
The works' quench water, and the damp stage of its copper: a square tank in the middle of the hall, knee-deep and still, crossed by two causeways of oxidised copper plate that meet at an island
with the valve post (a copper column, lightning rods, a hand wheel of iron bars). Four oxidised columns stand in the water at the tank's corners. Round the tank a walk of polished andesite; the
walls are verdigris above a dark footing, with a pipe run from the east wall to the tank; inlet pipes in the north wall dribble onto drain grates. Ribs of polished deepslate under the roof,
a lamp from each crossing. The south-east corner has dropped: a heap of bricks and green plate in the walk.
Template: git show de510456f:GroidWorld/.../copper/delve/flow_court_c.nbt. Run from GroidWorld/: python tools/rooms/copper_court_c.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from copper_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 45
f(0, 0, 0, 44, 11, 44, DB); f(0, 1, 0, 44, 1, 44, PA)
air(E, 2, 2, 2, 42, 9, 42); f(2, 10, 2, 42, 10, 42, DT)
gate(E, "w", 22, N); gate(E, "n", 22, N); gate(E, "s", 22, N)
# floor walk: polished andesite with smooth-stone patches and tile paths from the gates to the causeways
for (x0, z0, x1, z1) in ((3, 3, 8, 8), (36, 3, 41, 8), (3, 36, 8, 41)): f(x0, 1, z0, x1, 1, z1, SM)
f(2, 1, 21, 9, 1, 23, DT); f(21, 1, 2, 23, 1, 9, DT); f(21, 1, 35, 23, 1, 42, DT)
for (x, z) in ((5, 22), (22, 5), (22, 39), (8, 21)): s(x, 1, z, CDT)
# the tank: x 10..34, z 10..34, floor sunk to y=0, water at y=1; rim of polished deepslate on the walk
f(10, 0, 10, 34, 0, 34, DT)
for x in range(10, 35):
    for z in range(10, 35):
        if min(x, z) in (10,) or max(x, z) == 34: pass
f(10, 1, 10, 34, 1, 34, "water")
for i in range(9, 36):
    for (a, b) in ((9, i), (35, i), (i, 9), (i, 35)): s(a, 1, b, PD)
# causeways: oxidised plate, 3 wide, flush with the walk (y=1), a stair at each tank edge, weathered at the island
for a in (21, 22, 23):
    for t in range(10, 35):
        s(a, 1, t, cu("cut_copper", 3 if (t + a) % 5 else 2)); s(t, 1, a, cu("cut_copper", 3 if (t + a) % 7 else 2))
for t in range(10, 35): pass
# stairs at the four causeway mouths: the rim (y=1) is the walk; the causeway is also y=1, so only a plain join
for a in (21, 22, 23):
    for e in (9, 35): s(a, 1, e, cu("cut_copper", 2)); s(e, 1, a, cu("cut_copper", 2))
# the island: 5x5 of weathered plate, the valve post
f(20, 1, 20, 24, 1, 24, cu("cut_copper", 2)); f(22, 2, 22, 22, 7, 22, cu("copper_block", 3)); f(21, 2, 22, 23, 2, 22, cu("cut_copper", 2)); f(22, 2, 21, 22, 2, 23, cu("cut_copper", 2))
s(22, 8, 22, ROD + "[facing=up,powered=false,waterlogged=false]")
for (x, y, z) in ((21, 5, 22), (23, 5, 22), (22, 5, 21), (22, 5, 23)): s(x, y, z, "iron_bars")
f(20, 6, 22, 24, 6, 22, "iron_bars"); f(22, 6, 20, 22, 6, 24, "iron_bars"); s(22, 6, 22, cu("copper_block", 2))
# four columns in the water at the tank corners
for (x, z) in ((13, 13), (31, 13), (13, 31), (31, 31)):
    f(x, 1, z, x, 8, z, cu("copper_block", 3)); f(x - 1, 1, z - 1, x + 1, 1, z + 1, cu("cut_copper", 2)); s(x, 1, z, cu("copper_block", 3))
    s(x, 9, z, PD); f(x, 2, z, x, 2, z, cu("cut_copper", 3))
    s(x + 1, 8, z, "air")
# pilasters and ribs
for x in range(6, 40, 6):
    for z in (2, 42): f(x, 2, z, x, 8, z, PD); s(x, 9, z, cu("cut_copper", 2)); s(x, 2, z, cu("cut_copper", 2))
for z in range(6, 40, 6):
    for x in (2, 42): f(x, 2, z, x, 8, z, PD); s(x, 9, z, cu("cut_copper", 2)); s(x, 2, z, cu("cut_copper", 2))
for x in (12, 18, 26, 32): f(x, 9, 3, x, 9, 41, PD) if False else None
for z in (12, 33):
    f(3, 9, z, 41, 9, z, PD)
for x in (12, 33):
    f(x, 9, 3, x, 9, 41, PD)
    for z in (12, 33): hang(E, x, z, 9, 2) if False else None
for (x, z) in ((12, 12), (33, 12), (12, 33), (33, 33), (22, 12), (22, 33), (12, 22), (33, 22)): hang(E, x, z, 9, 3)
# verdigris on the walls: plates in some bays, a dark footing course elsewhere (north and south walls z=1/43)
for (x0, x1, h, age) in ((3, 8, 6, 3), (15, 19, 5, 3), (26, 30, 7, 2), (36, 41, 6, 3)):
    for z in (1, 43): f(x0, 3, z, x1, h, z, cu("cut_copper", age)); f(x0, 2, z, x1, 2, z, PD)
for (z0, z1, h, age) in ((3, 8, 5, 3), (13, 18, 6, 2), (26, 31, 6, 3), (36, 41, 7, 3)):
    f(1, 3, z0, 1, h, z1, cu("cut_copper", age)); f(1, 2, z0, 1, 2, z1, PD)
# east wall: pipe run from the wall to the tank at y=3, with a valve block, and a copper tank on stilts
f(3, 3, 22, 9, 3, 22, "air") if False else None
f(43, 2, 18, 43, 6, 20, cu("copper_block", 3)) if False else None
for z in (18, 19, 20, 24, 25, 26): f(37, 2, z, 41, 2, z, "air") if False else None
f(36, 4, 22, 42, 4, 22, cu("cut_copper", 2)); f(36, 4, 21, 42, 4, 21, "air"); s(40, 5, 22, cu("copper_block", 1)); s(40, 4, 22, cu("copper_block", 1))
f(36, 2, 22, 36, 3, 22, PDW) if False else None
# north inlet pipes dribbling onto drain grates
for x in (14, 31):
    f(x, 5, 1, x, 7, 1, cu("cut_copper", 2)); f(x, 5, 2, x, 5, 2, cu("cut_copper_slab", 2, "[type=top]")); s(x, 1, 3, "iron_bars") if False else None
    s(x, 1, 3, "iron_bars") if False else None
# the south-east corner has dropped: a heap of bricks and green plate in the walk, the roof broken above
for (x, z, h) in ((38, 38, 3), (39, 38, 2), (38, 39, 2), (37, 38, 1), (39, 39, 1), (40, 37, 1), (37, 40, 1), (38, 37, 0), (40, 40, 0)):
    for y in range(2, 3 + h): s(x, y, z, cu("cut_copper", 3) if (x + y) % 3 == 0 else (CDB if (x + y + z) % 2 else DB))
f(37, 9, 37, 41, 9, 41, "air"); f(37, 10, 37, 41, 10, 41, "tuff")
# spawn markers
markers(E, [(8, 2, 14, "white"), (36, 2, 14, "white"), (8, 2, 31, "light_gray"), (14, 2, 38, "light_gray"), (22, 2, 12, "black"), (20, 2, 22, "gray"), (12, 2, 24, "cyan"), (32, 2, 22, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
