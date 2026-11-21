"""Magnetic / flow_court_b: THE SPINDLE HALL (35 x 13 x 35, gates W and E on z = 17). Miniboss court. v2.
Where the works wound its coils. A levitation-rail channel runs gate to gate, sunk one step (a stair up at each end); a cart of finished coils still floats on it, scrap plate loaded with
barrels. Eight fat galena piers in two rows carry two roof rails and two crossbeams over the channel; a trolley on each crossbeam lowers a magnet over the channel (one hangs over the cart).
Between the piers each row has a spindle: a neodymium coil on a plate plinth (scarlet west, azure east). North of the channel three winding frames, each a caged coil on an activator
plinth; south the spool store (rebar racks, barrels) and the crane that fell: its rail section, trolley and magnet lie on the floor as cover. The north and south walls are bays: a breach of
raw galena, the motor housing (bank of tesla bulbs), the breaker board (bars, lights), a rack of rebar. Footing and cornice run the walls; spires hang.
Template: git show 07d331048:GroidWorld/.../magnetic/delve/flow_court_b.nbt. Run from GroidWorld/: python tools/rooms/magnetic_court_b.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from magnetic_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 35
f(0, 0, 0, 34, 12, 34, R); f(0, 1, 0, 34, 1, 34, R)
air(E, 2, 2, 2, 32, 11, 32); f(2, 12, 2, 32, 12, 32, R); f(1, 12, 1, 33, 12, 33, R)
gate(E, "w", 17, N); gate(E, "e", 17, N)
# floor: packed galena patches, brick tile in the winding bay, a plate runner at each gate
for (x0, z0, x1, z1) in ((3, 3, 11, 8), (22, 26, 31, 31), (4, 27, 9, 31), (22, 3, 30, 7)): f(x0, 1, z0, x1, 1, z1, PG)
f(3, 1, 3, 5, 1, 3, W) if False else None
f(2, 1, 16, 4, 1, 18, SC); f(30, 1, 16, 32, 1, 18, SC)
f(11, 1, 3, 23, 1, 8, W)
for (x, z) in ((14, 11), (20, 24), (11, 22), (24, 11), (8, 13), (27, 21)): s(x, 1, z, SM)
rect_walls(E, 2, 32, 2, 32, 10, pz=(7, 11, 23, 27), px=(8, 14, 20, 26), gaps=[("x", 17)])
# the channel: x 5..29, z 15..19, floor y=0 plate, rails, a stair up at each end
f(5, 1, 15, 29, 1, 19, "air"); f(5, 0, 15, 29, 0, 19, SC)
for x in range(5, 30): s(x, 1, 17, RAIL + "[shape=east_west]")
for z in range(15, 20): s(4, 1, z, GST + "[facing=west,half=bottom]"); s(30, 1, z, GST + "[facing=east,half=bottom]")
for x in (9, 15, 21, 26): s(x, 0, 15, RSC); s(x + 1, 0, 19, RSC)
# the cart on the rail: a plate bed with a stack of barrels
f(16, 1, 16, 18, 1, 18, SC) if False else None
f(15, 2, 16, 18, 2, 18, SC); barrels(E, [(16, 3, 16), (17, 3, 16), (16, 3, 18), (17, 3, 18)]); s(17, 3, 17, NA); s(16, 3, 17, NS)
# eight fat piers: x 6..7 / 26..27... on z = 9..10 and z = 24..25
for (x, z) in ((6, 9), (12, 9), (22, 9), (28, 9), (6, 24), (12, 24), (22, 24), (28, 24)):
    nth = x < 17
    fat(E, x, z, 2, 9, 2, nth, stripe=(3, 5))
for z in (10, 24): rib(E, "x", z, 6, 29, 10)
for x in (12, 22): rib(E, "z", x, 10, 24, 11)
# trolleys and magnets over the channel (one over the cart)
hoist(E, 12, 17, 10, 7, True); hoist(E, 22, 17, 10, 7, False)
# spindles: a coil on a plinth between the piers on each row
for (x, z) in ((9, 9), (9, 25), (25, 9), (25, 25), (17, 9), (17, 25)):
    nth = x < 17
    f(x - 1, 2, z - 1, x + 1, 2, z + 1, SC); coil(E, x, z, 3, 5, nth) if x != 17 else coil(E, x, z, 3, 5, True)
    for (dx, dz) in ((-1, -1), (1, -1), (-1, 1), (1, 1)): s(x + dx, 3, z + dz, IRONB)
# winding frames (north): plinth, activator, coil, bars round, a roof of bars
for (cx, nth) in ((9, True), (17, None), (25, False)):
    f(cx - 1, 2, 4, cx + 1, 2, 6, SC)
    s(cx, 3, 5, ACT + "[facing=up]")
    if nth is None: s(cx, 4, 5, NEU); s(cx, 5, 5, TESLA + "[down=false]")
    else: s(cx, 4, 5, NS if nth else NA); s(cx, 5, 5, SMAG + "[facing=up,powered=false]" if nth else AMAG + "[facing=up,powered=false]")
    for dx in (-2, 2): f(cx + dx, 2, 3, cx + dx, 6, 7, IRONB)
    f(cx - 2, 2, 3, cx + 2, 6, 3, IRONB); f(cx - 2, 2, 7, cx + 2, 6, 7, IRONB)
    f(cx - 2, 7, 3, cx + 2, 7, 7, IRONB)
    s(cx, 2, 7, "air"); s(cx, 3, 7, "air"); s(cx, 4, 7, "air")
# N wall: breach x4..8 is behind the first frame? the frames occupy x 7..27; bays by the pilasters: breach x3..5? use the corners
f(3, 5, 1, 5, 9, 1, R)
for (x, y) in ((4, 6), (5, 8)): s(x, y, 1, ORE)
rubble(E, [(3, 2, 1), (4, 2, 2), (3, 3, 2), (5, 2, 1)])
for x in (3, 5): drip(E, x, 2, 9, 3)
# motor housing x28..31: a bank of tesla bulbs on a plate rack
f(29, 2, 1, 31, 7, 1, SC); f(29, 2, 2, 31, 2, 3, SC)
for x in (29, 31): s(x, 3, 2, TESLA + "[down=false]")
s(30, 3, 2, ACT + "[facing=south]"); lamp_wall(E, 30, 6, 2, "south")
# S wall: spool store x3..6 barrels, rebar racks, breaker x27..31, cave seam x19..23
barrels(E, [(3, 2, 31), (4, 2, 31), (5, 2, 31), (3, 3, 31), (4, 3, 31)], False); barrels(E, [(5, 3, 31)], True)
for x in (3, 4, 5): f(x, 4, 33, x, 8, 33, REBAR) if False else None
for x in (3, 5): f(x, 5, 33, x, 9, 33, REBAR)
f(27, 2, 33, 31, 6, 33, W); f(28, 3, 33, 30, 5, 33, IRONB); lamp_wall(E, 29, 7, 32, "north")
for x in (28, 30): s(x, 2, 32, ACT + "[facing=north]")
f(19, 5, 33, 23, 9, 33, R)
for (x, y) in ((20, 6), (22, 8), (21, 7)): s(x, y, 33, ORE)
rubble(E, [(19, 32, 2), (20, 32, 3), (21, 32, 1), (22, 32, 2), (23, 32, 1)])
for x in (20, 22): drip(E, x, 32, 9, 2)
# the fallen crane (south): rail section, bridge, trolley and a magnet lying on the floor
f(8, 2, 28, 18, 2, 28, pil(3, "x")); f(9, 2, 29, 9, 2, 29, SC); f(13, 2, 27, 13, 2, 29, pil(3, "z"))
s(13, 3, 28, SC); s(14, 2, 27, CHAIN.replace("axis=y", "axis=x")); s(15, 2, 27, SMAG + "[facing=north,powered=false]")
for (x, z) in ((11, 30), (12, 30), (16, 29), (17, 30)): s(x, 2, z, RSCAF if (x + z) % 2 else SCAF + "[bottom=true]")
mound(E, {(10, 27): 1, (11, 27): 2, (12, 27): 1, (17, 28): 1, (18, 29): 1}, RSC, RSM)
# spool racks south east: rebar between brick posts, barrels
for x in (23, 25, 27): f(x, 2, 29, x, 4, 29, GWALL)
for x in (24, 26): f(x, 2, 29, x, 4, 29, REBAR)
barrels(E, [(23, 2, 30), (24, 2, 30), (25, 2, 30), (26, 2, 30)], True)
# roof: spires
for (x, z, n) in ((4, 12, 2), (10, 6, 2), (16, 14, 3), (28, 5, 2), (31, 14, 1), (4, 22, 1), (18, 22, 2), (31, 21, 3), (12, 30, 2), (21, 31, 2), (29, 31, 1), (24, 18, 1), (8, 19, 2)):
    drip(E, x, z, 11, n)
for (x, z) in ((9, 14), (22, 21)): s(x, 12, z, ORE)
for (x, z) in ((9, 10), (17, 10), (25, 10), (9, 24), (17, 24), (25, 24), (12, 13), (22, 21)): hang(E, x, z, 9, 2) if g(x, 10, z) != "air" else None
markers(E, [(9, 2, 13, "white"), (25, 2, 21, "white"), (9, 2, 21, "light_gray"), (25, 2, 13, "light_gray"), (17, 2, 12, "black"), (17, 2, 22, "gray"), (12, 1, 17, "cyan"), (23, 1, 17, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
