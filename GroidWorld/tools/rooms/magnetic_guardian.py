"""Magnetic / flow_guardian: THE FOUNDRY (45 x 17 x 45, one gate S on x = 22). Guardian's lair.
The casting hall where the field was fed. A lava trough crosses the hall (z 20..24, banked by low brick walls), crossed by two three-wide plate bridges flush with the floor; at
the north wall the furnace mouth: an arched recess, lava behind a grille, a chimney of scrap plate up the wall. Two crane rails on the roof carry a ladle over the trough on chains.
Scarlet pylons stand on the west, azure on the east, ringed with energized galena; ingot stacks of iron on the south floor are cover. Down the west wall the tool bays (anvil,
grindstone, barrels), down the east wall the cave pressing in: raw galena, ore, spires, a drift of swarf. Lava is held in the trough by plate on every side.
Template: git show 07d331048:GroidWorld/.../magnetic/delve/flow_guardian.nbt. Run from GroidWorld/: python tools/rooms/magnetic_guardian.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from magnetic_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 45
f(0, 0, 0, 44, 16, 44, W); f(0, 1, 0, 44, 1, 44, R)
air(E, 2, 2, 2, 42, 14, 42); f(2, 15, 2, 42, 15, 42, R); f(1, 15, 1, 43, 16, 43, R)
gate(E, "s", 22, N)
# floor: packed-galena patches, a plate runner from the gate to the south bridge
for (x0, z0, x1, z1) in ((3, 3, 9, 9), (35, 3, 41, 8), (4, 30, 12, 40), (32, 32, 41, 40), (16, 5, 28, 9)): f(x0, 1, z0, x1, 1, z1, PG)
f(21, 1, 28, 23, 1, 42, SC)
for (x, z) in ((18, 33), (27, 30), (12, 14), (33, 15)): s(x, 1, z, SM)
# the trough: x 6..38, z 20..24, lava in y=1 over plate at y=0; bridges at x 14..16 and x 28..30 flush with the floor
f(6, 0, 20, 38, 0, 24, SC); f(6, 1, 20, 38, 1, 24, "lava")
for xs in ((14, 16), (28, 30)): f(xs[0], 1, 20, xs[1], 1, 24, SC)
# banks: low brick walls along both sides with a gap at each bridge
for x in range(6, 39):
    if not (14 <= x <= 16 or 28 <= x <= 30): s(x, 2, 19, GWALL); s(x, 2, 25, GWALL)
for z in range(20, 25): s(5, 2, z, GWALL); s(39, 2, z, GWALL)
for z in (19, 25): s(5, 2, z, GWALL); s(39, 2, z, GWALL)
for xs in (14, 16, 28, 30): s(xs, 2, 19, pil(1)); s(xs, 2, 25, pil(1))
# furnace mouth in the north wall: recess x 18..26 z 1, lava behind bars at z 2? no: lava z=1, bars on z=2 y 2..6, chimney above
f(18, 2, 1, 26, 12, 1, "air"); f(18, 0, 1, 26, 0, 1, SC); f(18, 1, 1, 26, 1, 1, "lava")
f(18, 2, 2, 26, 6, 2, IRONB)
f(17, 2, 2, 17, 7, 2, pil(3)); f(27, 2, 2, 27, 7, 2, pil(3)); f(17, 7, 2, 27, 7, 2, W) if False else None
for x in range(18, 27): s(x, 7, 2, SC)
for x in (17, 27): s(x, 8, 2, SC)
f(18, 8, 2, 26, 12, 2, SC) if False else None
for x in (19, 23, 25): s(x, 12, 1, "air")
f(17, 13, 1, 27, 13, 1, W)
for y in range(8, 15): s(22, y, 2, RSC)
# crane: four fat pylons (scarlet west, azure east) carry two rails; the bridge runs between them with a trolley; the ladle hangs on a chain over the trough
for (x, z, nth) in ((8, 12, True), (8, 33, True), (36, 12, False), (36, 33, False)):
    fat(E, x, z, 2, 12, 2, nth, stripe=(3, 6, 9))
rib(E, "x", 12, 8, 37, 13); rib(E, "x", 33, 8, 37, 13)
rib(E, "z", 22, 12, 33, 14)
s(22, 13, 22, SC); f(22, 11, 22, 22, 12, 22, CHAIN); s(22, 10, 22, "lava_cauldron")
# walls: footing, cornice, pilasters (the gate wall keeps its doorway plain)
rect_walls(E, 2, 42, 2, 42, 14, pz=(8, 14, 30, 36), px=(8, 14, 30, 36), gaps=[("z", 22)])
# a bank of lit furnaces by the furnace mouth, a stone of iron blocks before it
for x in (14, 15, 29, 30): s(x, 2, 3, "blast_furnace[facing=south,lit=true]"); s(x, 3, 3, SC)
f(18, 2, 6, 26, 2, 6, GSL + "[type=bottom]")
for x in (19, 21, 23, 25): s(x, 2, 8, "iron_block"); s(x + 1, 2, 8, "iron_block")
rubble(E, [(3, 3, 2), (4, 3, 1), (3, 4, 1), (41, 3, 1), (41, 4, 2), (3, 41, 2), (4, 41, 1), (41, 41, 1), (40, 41, 2)])
barrels(E, [(10, 2, 38), (11, 2, 38), (34, 2, 38), (33, 2, 38)], True)
# west tool bays: anvil/grindstone, barrels, rebar rack
s(1, 2, 10, "grindstone[face=wall,facing=east]"); s(1, 2, 11, "anvil[facing=north]"); s(1, 2, 12, "smithing_table")
f(1, 5, 9, 1, 5, 13, SC)
for z in (16, 17, 18): s(1, 2, z, BARREL + "[facing=up,open=false]")
s(1, 3, 17, RBARREL + "[facing=up,open=false]")
for z in (31, 32, 33): f(1, 3, z, 1, 8, z, REBAR)
f(1, 2, 31, 1, 2, 33, GSL + "[type=bottom]")
# east: the cave pressing in (x 40..43, z 26..38)
f(41, 3, 26, 43, 12, 38, R)
for (y, z) in ((5, 28), (8, 31), (6, 35), (10, 33), (4, 37)): s(41, y, z, ORE)
for z in (27, 30, 33, 36): drip(E, 40, z, 12, 3 if z % 2 else 2)
mound(E, {(39, 29): 2, (39, 30): 3, (38, 30): 2, (39, 31): 2, (38, 31): 1, (39, 33): 2, (38, 33): 1, (39, 35): 2, (39, 36): 1, (40, 32): 1}, R, ORE)
for (x, z) in ((37, 29), (37, 31), (37, 36), (38, 34)): s(x, 2, z, SWARF)
# ingot stacks (iron blocks) and crucible stands as cover on the south floor
for (x, z, w) in ((12, 28, 3), (32, 28, 3), (16, 36, 2), (28, 37, 2)):
    f(x, 2, z, x + w - 1, 2, z + 1, "iron_block"); f(x, 3, z, x + w - 2, 3, z, "iron_block"); s(x, 4, z, GSL + "[type=bottom]")
for (x, z) in ((18, 12), (27, 12), (10, 24), (35, 24) if False else (40, 20)): s(x, 2, z, RBARREL + "[facing=up,open=false]")
mound(E, {(18, 14): 2, (19, 14): 1, (18, 15): 1, (31, 14): 2, (32, 14): 1}, SC, RSC)
# roof: spires
for (x, z, n) in ((8, 6, 3), (14, 12, 2), (30, 10, 3), (36, 6, 2), (6, 22, 2), (38, 22, 2), (10, 40, 2), (34, 39, 3), (22, 36, 2), (16, 28, 1), (28, 28, 1), (4, 30, 2), (40, 14, 2)):
    drip(E, x, z, 14, n)
for (x, z) in ((11, 10), (33, 40), (22, 5)): s(x, 15, z, ORE)
for (x, z) in ((10, 17), (34, 17), (10, 27), (34, 27), (22, 31), (22, 8)): hang(E, x, z, 14, 4) if g(x, 15, z) != "air" else None
# quench tanks (plate rims, water inside) south of the trough, each with a gantry ladder; a coil bank in the south-west; mould rows and rebar bundles
for (tx, tz) in ((10, 28), (34, 28)):
    for dx in range(-2, 3):
        for dz in range(-2, 3):
            if max(abs(dx), abs(dz)) == 2: f(tx + dx, 2, tz + dz, tx + dx, 3, tz + dz, SC if (dx + dz) % 2 else RSC)
            else: s(tx + dx, 1, tz + dz, SC); s(tx + dx, 2, tz + dz, "water")
    s(tx, 4, tz - 2, IRONB); s(tx - 1, 4, tz - 2, IRONB); s(tx + 1, 4, tz - 2, IRONB)
for i, x in enumerate((13, 16, 19)):
    s(x, 2, 34, SC); coil(E, x, 34, 3, 4, True)
for i, x in enumerate((25, 28, 31)):
    s(x, 2, 34, SC); coil(E, x, 34, 3, 4, False)
for x in (13, 16, 19, 25, 28, 31): f(x - 1, 2, 33, x + 1, 2, 35, GSL + "[type=bottom]") if False else None
for (x, z) in ((6, 16), (6, 17), (38, 16), (38, 17)): f(x, 2, z, x, 4, z, REBAR)
f(4, 2, 27, 4, 4, 27, REBAR) if False else None
markers(E, [(12, 2, 10, "white"), (32, 2, 10, "white"), (12, 2, 32, "light_gray"), (32, 2, 32, "light_gray"), (22, 2, 14, "black"), (22, 2, 32, "gray"), (8, 2, 22, "cyan"), (36, 2, 22, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
