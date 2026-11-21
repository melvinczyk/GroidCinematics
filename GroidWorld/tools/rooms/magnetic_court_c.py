"""Magnetic / flow_court_c: THE SORTING FLOOR (45 x 12 x 45, gates W on z = 22, N and S on x = 22). Miniboss court.
Where the works sorted what the mine sent up. A round sorting table (scrap plate, energized ring, a neutral core) sits at the middle; three levitation-rail lines run from it to the three
gates (the loads came in on them). A sorting beam on four posts swings out from the table over the east side, magnets hanging over two rows of bins: scarlet bins (red rims) to the
north, azure bins (blue rims) to the south, each part full of its own ore. In the north-east the overseer's booth (a platform one step up behind bars, desk and lamps), in the
south-west the reject heap: scrap piled against a breach where the cave came in, spires over it; the north-west is the weighing bay (a scrap-plate weighbridge, barrels, rebar).
Template: git show 07d331048:GroidWorld/.../magnetic/delve/flow_court_c.nbt. Run from GroidWorld/: python tools/rooms/magnetic_court_c.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from magnetic_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 45; C = 22
f(0, 0, 0, 44, 11, 44, W); f(0, 1, 0, 44, 1, 44, R)
air(E, 2, 2, 2, 42, 9, 42); f(2, 10, 2, 42, 10, 42, R)
gate(E, "w", C, N); gate(E, "n", C, N); gate(E, "s", C, N)
# floor: patches of packed galena, plate runners for the three rail lines
for (x0, z0, x1, z1) in ((3, 3, 10, 9), (34, 3, 42, 9), (3, 33, 12, 41), (30, 34, 41, 41), (26, 15, 33, 20)): f(x0, 1, z0, x1, 1, z1, PG)
f(2, 1, 21, 17, 1, 23, SC); f(21, 1, 2, 23, 1, 17, SC); f(21, 1, 27, 23, 1, 42, SC)
for x in range(5, 18): s(x, 2, 22, RAIL + "[shape=east_west]")
for z in range(5, 18): s(22, 2, z, RAIL + "[shape=north_south]")
for z in range(27, 40): s(22, 2, z, RAIL + "[shape=north_south]")
for (x, z) in ((9, 22), (22, 9), (22, 36)): s(x, 1, z, RSC)
# the sorting table: radius 5 about (22,22), floor y=1, ring of energized galena, core
for x in range(16, 29):
    for z in range(16, 29):
        r = math.hypot(x - 22, z - 22)
        if r <= 5.2: s(x, 1, z, SC)
        if 3.4 <= r <= 4.4: s(x, 1, z, SCR if x < 22 or (x == 22 and z < 22) else AZ)
        if r <= 1.6: s(x, 1, z, NEU)
s(22, 2, 22, NEU); s(22, 3, 22, TESLA + "[down=false]")
# walls: footing, cornice and pilasters (gaps at the three gates)
rect_walls(E, 2, 42, 2, 42, 8, pz=(8, 15, 29, 36), px=(8, 15, 29, 36), gaps=[("x", 22), ("z", 22)])
for fx in (1, 43): f(fx, 7, 3, fx, 7, 41, RED if fx == 1 else BLUE)
for fz in (1, 43): f(3, 7, fz, 41, 7, fz, W) if False else None
# NW weighing bay: weighbridge (scrap plate, one step), barrels, rebar rack on the north wall
f(5, 2, 5, 11, 2, 9, SC)
for x in range(5, 12): s(x, 2, 10, GSL + "[type=bottom]")
for x in (5, 6, 7): s(x, 3, 3, BARREL + "[facing=up,open=false]") if False else None
for x in (4, 5, 6): s(x, 2, 3, BARREL + "[facing=up,open=false]")
s(5, 3, 3, RBARREL + "[facing=up,open=false]")
for x in (9, 10): f(x, 3, 1, x, 6, 1, REBAR)
f(11, 3, 5, 11, 3, 7, IRONB); s(8, 3, 7, SM) if False else None
# NE overseer's booth: platform one step up, bars on its west and south, a desk, lamps
f(36, 2, 4, 41, 2, 10, W)
f(36, 3, 4, 41, 3, 10, "air") if False else None
for z in range(4, 11): s(36, 3, z, IRONB) if z != 7 else None
for x in range(36, 42): s(x, 3, 10, IRONB) if x != 38 else None
for z in (7,): s(35, 2, z, BST + "[facing=west,half=bottom]")
s(38, 3, 10 if False else 5, "lectern[facing=south]") if False else None
s(40, 3, 4, SC); s(41, 3, 4, SC); s(40, 3, 5, GSL + "[type=bottom]")
s(37, 3, 6, MLIGHT + "[facing=up]") if False else None
f(37, 7, 4, 41, 7, 4, SC) if False else None
# SW reject heap against a breach
f(0, 3, 33, 1, 8, 39, R)
for (y, z) in ((5, 35), (7, 37), (4, 38)): s(1, y, z, ORE)
for z in (33, 36, 39): drip(E, 2, z, 8, 2)
mound(E, {(3, 36): 3, (4, 36): 4, (5, 36): 3, (3, 35): 2, (4, 35): 3, (5, 35): 2, (3, 37): 2, (4, 37): 3, (5, 37): 2, (6, 36): 2, (4, 38): 2, (4, 34): 2, (7, 36): 1, (6, 35): 1}, RSC, RSM)
mound(E, {(8, 38): 2, (9, 38): 1, (8, 39): 1}, SC, SM)
# bins east: two rows of three, rims red (north) and blue (south), ore inside
for row, (zc, rim, ore, fl) in enumerate(((13, RED, ORE, 1), (31, BLUE, R, 1))):
    for k, xc in enumerate((29, 34, 39)):
        for dx in range(-1, 2):
            for dz in range(-1, 2):
                x, z = xc + dx, zc + dz
                if abs(dx) == 1 or abs(dz) == 1: s(x, 2, z, GWALL if (dx, dz) != (0, 1 if row == 0 else -1) else "air")
                else: s(x, 2, z, ore)
        s(xc, 3, zc, ore) if k != 1 else None
        for dx in (-1, 1):
            s(xc + dx, 2, zc - 1 if row == 0 else zc + 1, rim) if False else None
    for x in range(28, 41): s(x, 1, zc + (2 if row == 0 else -2), rim)
# the sorting beam: posts at (26,19), (26,25), (40,19), (40,25)? - one beam over the bins, on posts at its ends
fat(E, 26, 21, 2, 7, 2, True, stripe=(3,)); fat(E, 40, 21, 2, 7, 2, False, stripe=(3,))
rib(E, 'x', 22, 26, 41, 8)
for x in (29, 34, 39):
    f(x, 8, 13, x, 8, 31, SC) if False else None
f(29, 8, 14, 29, 8, 30, SC); f(39, 8, 14, 39, 8, 30, SC); f(34, 8, 14, 34, 8, 30, SC)
for (x, z, mg) in ((29, 14, SMAG), (34, 14, SMAG), (39, 14, SMAG), (29, 30, AMAG), (34, 30, AMAG), (39, 30, AMAG)):
    hoist(E, x, z, 8, 5, mg == SMAG)
for x in (29, 34, 39): s(x, 8, 22, SC)
# link beams from the post down to the hub side
for x in range(23, 26): s(x, 8, 22, SC)
# four fat piers round the hub carry a ring of rails (x and z beams at y=9) with trolleys over the table
for (x, z, nth) in ((13, 13, True), (13, 30, True), (30, 13, False), (30, 30, False)):
    fat(E, x, z, 2, 8, 2, nth, stripe=(3, 5))
rib(E, 'x', 14, 13, 31, 9); rib(E, 'x', 31, 13, 31, 9); rib(E, 'z', 14, 14, 31, 9); rib(E, 'z', 31, 14, 31, 9)
# rubble in the corners, crates and barrels as cover
rubble(E, [(3, 40, 1), (4, 41, 2), (3, 41, 1), (41, 3, 2), (40, 4, 1), (41, 4, 1), (3, 3, 2), (4, 3, 1), (41, 41, 2), (40, 41, 1)])
stack(E, 24, 8, 3, 2, 2, SC); stack(E, 14, 33, 3, 2, 2, RSC); stack(E, 31, 36, 2, 3, 1, SC)
barrels(E, [(26, 2, 8), (27, 2, 8), (24, 2, 7), (17, 2, 33), (18, 2, 33)], True)
# cover: crates and ore on the open floor
for (x, z) in ((12, 14), (13, 14), (12, 30), (13, 31), (31, 24), (14, 22) if False else (30, 22)): s(x, 2, z, BARREL + "[facing=up,open=false]")
mound(E, {(14, 8): 2, (15, 8): 1, (14, 9): 1, (30, 38): 1, (31, 38): 2, (31, 39): 1}, SC, RSC)
# roof: spires and ore
for (x, z, n) in ((8, 14, 2), (14, 30, 2), (30, 8, 2), (36, 22, 3), (10, 24, 1), (20, 12, 2), (24, 33, 2), (40, 30, 1), (6, 40, 1), (34, 40, 2), (26, 6, 1), (40, 14, 2)):
    drip(E, x, z, 9, n)
for (x, z) in ((12, 6), (33, 36), (18, 38)): s(x, 10, z, ORE)
for (x, z) in ((15, 15), (29, 15), (15, 29), (29, 29)): hang(E, x, z, 9, 2)
markers(E, [(12, 2, 12, "white"), (32, 2, 24, "white"), (12, 2, 26, "light_gray"), (26, 2, 10, "light_gray"), (22, 1, 12, "black"), (16, 2, 30, "gray"), (36, 2, 18, "cyan"), (22, 1, 32, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
