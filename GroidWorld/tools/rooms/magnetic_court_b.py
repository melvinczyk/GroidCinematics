"""Magnetic / flow_court_b: THE SPINDLE HALL (35 x 13 x 35, gates W and E on z = 17). Miniboss court.
Where the works wound its coils. A levitation-rail channel runs gate to gate, sunk one step (a stair up at each end): the carts that carried finished coils out floated down it. Two rows
of four spindles (galena posts ringed with energized galena, a tesla bulb at the head) stand either side and carry a roof gantry of scrap plate. North of the channel the winding
frames: three coil stands (a neodymium block on a scrap plinth) each in its own cage of iron bars, scarlet on the west, azure on the east; south the spool store: rebar racks, barrels, and
the gantry crane that fell (its beam and scaffold heaped across the floor, cover). The north and south walls are bays: a breach of raw galena, the motor housing, the breaker board, a rack.
Template: git show 07d331048:GroidWorld/.../magnetic/delve/flow_court_b.nbt. Run from GroidWorld/: python tools/rooms/magnetic_court_b.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from magnetic_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 35
f(0, 0, 0, 34, 12, 34, W); f(0, 1, 0, 34, 1, 34, R)
air(E, 2, 2, 2, 32, 11, 32); f(2, 12, 2, 32, 12, 32, R); f(1, 12, 1, 33, 12, 33, R)
gate(E, "w", 17, N); gate(E, "e", 17, N)
# floor: packed galena in two broad patches, a plate runner by the cages
for (x0, z0, x1, z1) in ((3, 3, 11, 8), (22, 26, 31, 31), (4, 27, 9, 31)): f(x0, 1, z0, x1, 1, z1, PG)
f(2, 1, 16, 4, 1, 18, SC); f(30, 1, 16, 32, 1, 18, SC)
for (x, z) in ((14, 11), (20, 24), (11, 22), (24, 11)): s(x, 1, z, SM)
# the channel: x 5..29, z 15..19, floor y=0 scrap plate, rails, a stair up at each end
f(5, 1, 15, 29, 1, 19, "air"); f(5, 0, 15, 29, 0, 19, SC)
for x in range(5, 30): s(x, 1, 17, RAIL + "[shape=east_west]")
for z in range(15, 20): s(4, 1, z, GST + "[facing=west,half=bottom]"); s(30, 1, z, GST + "[facing=east,half=bottom]")
for x in (9, 15, 21, 26): s(x, 0, 15, RSC); s(x + 1, 0, 19, RSC)
# spindles: x = 7, 13, 21, 27 on z = 10 and z = 24
SX = (7, 13, 21, 27)
for z in (10, 24):
    for i, x in enumerate(SX):
        north = x < 17
        column(E, x, z, 2, 10, north, cap=False)
        for y in (4, 6): s(x, y, z, SCR if north else AZ)
        s(x, 11, z, TESLA + "[down=true]")
    f(7, 10, z, 27, 10, z, SC) if False else None
# roof gantry: beams along x on the spindle rows, crossbeams along z
for z in (10, 24):
    for x in range(8, 27):
        if x not in SX: s(x, 10, z, SC)
for x in (13, 21):
    for z in list(range(3, 10)) + list(range(11, 24)) + list(range(25, 32)):
        s(x, 10, z, SC)
# wall bays N (z=1) and S (z=33): scarlet west, azure east band at y=8
for z, fz in ((2, 1), (32, 33)):
    f(fz, 8, 3, fz, 8, 15, RED); f(fz, 8, 19, fz, 8, 31, BLUE)
    for x in (2, 32): pass
# N wall: breach x4..8, motor housing x10..15, breaker board x19..24, rack x26..30
f(4, 3, 0, 8, 9, 1, R)
for (x, y) in ((5, 5), (7, 6), (6, 4)): s(x, y, 1, ORE)
for x in (4, 6, 8): drip(E, x, 2, 9, 2)
for (x, z, h) in ((5, 2, 1), (6, 3, 1), (7, 2, 0), (5, 3, 0)):
    for y in range(2, 3 + h): s(x, y, z, R)
f(10, 2, 1, 15, 6, 1, SC); f(10, 7, 1, 15, 7, 1, RSC)
for x in (11, 14): s(x, 4, 1, TESLA + "[down=false]")
s(12, 2, 1, BARREL + "[facing=up,open=false]"); s(13, 2, 1, RBARREL + "[facing=up,open=false]")
f(19, 2, 1, 24, 6, 1, W); f(19, 3, 1, 24, 5, 1, IRONB)
for x in (20, 22): s(x, 4, 1, MLIGHT + "[facing=south]")
f(26, 2, 1, 30, 2, 1, GSL + "[type=bottom]")
for x in (27, 29): f(x, 3, 1, x, 6, 1, REBAR)
# S wall: spool store x4..9 (barrels, rebar), cooling breach x12..17, azure breaker x20..25, ore seam x27..30
for x in (4, 5, 6): s(x, 2, 33, BARREL + "[facing=up,open=false]")
s(5, 3, 33, RBARREL + "[facing=up,open=false]")
for x in (8, 9): f(x, 3, 33, x, 7, 33, REBAR)
f(12, 3, 32, 17, 9, 33, R)
for x in (13, 15, 17): drip(E, x, 32, 9, 2)
for (x, y) in ((14, 5), (16, 7)): s(x, y, 33, ORE)
f(20, 2, 33, 25, 6, 33, W); f(20, 3, 33, 25, 5, 33, IRONB)
for x in (21, 24): s(x, 4, 33, MLIGHT + "[facing=north]")
f(27, 3, 33, 30, 7, 33, PG); s(28, 5, 33, ORE); s(30, 4, 33, ORE); s(29, 6, 33, ORE)
# winding frames (north): plinth, neodymium block, cage of bars with a roof of bars
for (cx, north) in ((9, True), (17, None), (25, False)):
    for x in (cx - 1, cx, cx + 1): s(x, 2, 5, SC); s(x, 2, 4, SC); s(x, 2, 6, SC)
    if north is None:
        s(cx, 3, 5, NEU); s(cx, 4, 5, TESLA + "[down=false]")
    else:
        s(cx, 3, 5, NS if north else NA); s(cx, 4, 5, SCR if north else AZ)
    for dx in (-2, 2):
        f(cx + dx, 2, 4, cx + dx, 5, 6, IRONB)
    for dz in (3, 7):
        f(cx - 2, 2, dz, cx + 2, 5, dz, IRONB) if dz == 7 else f(cx - 2, 2, dz, cx + 2, 5, dz, IRONB)
    f(cx - 2, 6, 3, cx + 2, 6, 7, IRONB)
    s(cx, 2, 7, "air"); s(cx, 3, 7, "air"); s(cx, 4, 7, "air")        # the way into the cage
    for y in (5,): s(cx, y, 7, IRONB)
# the fallen gantry (south): a beam lying across, scaffold heaped, a magnet rolled off
f(8, 2, 26, 22, 2, 26, SC); f(9, 3, 26, 11, 3, 26, SC); f(19, 3, 26, 21, 3, 26, SC)
for (x, z) in ((11, 27), (12, 27), (13, 28), (14, 27), (17, 28), (18, 27)): s(x, 2, z, RSCAF if (x + z) % 2 else SCAF + "[bottom=true]")
s(16, 2, 27, SMAG + "[facing=north,powered=false]"); s(15, 2, 27, RSC)
# spool store racks south: rebar between brick posts
for x in (24, 26, 28): f(x, 2, 29, x, 3, 29, GWALL)
for x in (25, 27): f(x, 2, 29, x, 3, 29, REBAR)
for (x, z) in ((24, 30), (25, 30), (26, 30)): s(x, 2, z, BARREL + "[facing=up,open=false]")
# roof: spires
for (x, z, n) in ((4, 12, 2), (10, 6, 2), (16, 14, 3), (28, 5, 2), (31, 14, 1), (4, 22, 1), (18, 22, 2), (31, 21, 3), (12, 30, 2), (21, 31, 2), (29, 31, 1)):
    drip(E, x, z, 11, n)
for (x, z) in ((9, 14), (22, 21)): s(x, 12, z, ORE)
# lanterns on the beams
for (x, z) in ((10, 10), (17, 10), (24, 10), (10, 24), (17, 24), (24, 24)): hang(E, x, z, 9, 2)
markers(E, [(9, 2, 13, "white"), (25, 2, 21, "white"), (9, 2, 21, "light_gray"), (25, 2, 13, "light_gray"), (17, 2, 12, "black"), (17, 2, 22, "gray"), (13, 2, 17 - 0, "cyan") if False else (12, 1, 17, "cyan"), (22, 1, 17, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
