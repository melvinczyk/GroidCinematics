"""Magnetic / flow_court: THE LODESTONE YARD (39 x 14 x 39, gates N and S on x = 19). Miniboss court. v2: heavy architecture like Alex's Caves' own ruins.
The works' sorting yard. A gantry crane runs on two rails carried by four fat galena piers; its bridge holds a trolley whose chain lowers a scarlet magnet over the LODESTONE, the heap of
raw ore it was lifting when the power failed (ore and energized galena on a plate base ringed by the field's inlay, scarlet west, azure east). Scrap the magnet sorted out lies in a
heap on the west; the ore bins (low brick walls, ore piled) are east. Both long walls are rock above a brick footing with a stair cornice, split by pilasters into bays: loading dock with a
scaffold gantry (W), scrap chute down to the heap, workshop bench, a breach the cave came through, the magnet cabinet (three magnets on activators behind bars); east the bins, a
tesla rack, the sorting table, a loading ramp to a cargo door, a collapsed bay. A pair of tesla coils flank each gate. Spires hang from the roof.
Template: git show 07d331048:GroidWorld/.../magnetic/delve/flow_court.nbt. Run from GroidWorld/: python tools/rooms/magnetic_court.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from magnetic_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 39
f(0, 0, 0, 38, 13, 38, R); f(0, 1, 0, 38, 1, 38, R)
air(E, 2, 2, 2, 36, 11, 36); f(2, 12, 2, 36, 12, 36, R); f(1, 12, 1, 37, 13, 37, R)
gate(E, "n", 19, N); gate(E, "s", 19, N)
# ---- floor: galena with broad packed-galena patches, a plate runner on the gate axis, a few cracked-looking patches of brick
for (x0, z0, x1, z1) in ((3, 3, 10, 9), (28, 4, 35, 10), (3, 29, 9, 35), (29, 28, 35, 34), (13, 3, 25, 6), (14, 32, 24, 35)): f(x0, 1, z0, x1, 1, z1, PG)
f(18, 1, 2, 20, 1, 12, SC); f(18, 1, 26, 20, 1, 36, SC)
for (x0, z0, x1, z1) in ((11, 28, 14, 30), (25, 8, 27, 10), (6, 12, 8, 14), (30, 24, 32, 26)): f(x0, 1, z0, x1, 1, z1, W)
for (x, z) in ((19, 6), (18, 9), (20, 31), (19, 34), (12, 20), (27, 18), (15, 15), (23, 23)): s(x, 1, z, SM)
# ---- the lodestone's base and the field's ring
for x in range(12, 27):
    for z in range(12, 27):
        r = math.hypot(x - 19, z - 19)
        if r <= 3.4: s(x, 1, z, SC)
        elif 5.3 <= r <= 6.2: s(x, 1, z, SCR if x < 19 else (AZ if x > 19 else NEU))
        elif 8.4 <= r <= 9.0 and (x * 3 + z * 5) % 4 == 0: s(x, 1, z, NEU)
# ---- walls: footing of brick two high with a stair cornice, rock above, pilasters, bays
PZ = (8, 14, 20, 26, 32)
for fx, face in ((1, "east"), (37, "west")):
    f(fx, 2, 3, fx, 3, 35, W)
    for z in range(3, 36): s(fx, 4, z, BST + "[facing=%s,half=bottom]" % face)
for x in (2, 36):
    for z in PZ:
        f(x, 2, z, x, 10, z, pil(3)); s(x, 2, z, pil(1)); s(x, 10, z, pil(2))
        s(x, 6, z, SCR if x == 2 else AZ); s(x, 11, z, SC)
        f(x + (1 if x == 2 else -1), 2, z, x + (1 if x == 2 else -1), 3, z, SC) if False else None
for z in PZ:
    lamp_wall(E, 3, 7, z, "east"); lamp_wall(E, 35, 7, z, "west")
# W bays (face x=1)
# dock z3..7: barrel stack and a scaffold gantry at y=6 with a ladder
barrels(E, [(2, 2, 3), (2, 2, 4), (3, 2, 3), (2, 3, 3), (2, 2, 5)]); barrels(E, [(3, 2, 4), (2, 3, 4)], True)
for y in range(2, 6): s(2, y, 7, SCAF + "[bottom=%s]" % ("true" if y == 2 else "false"))
f(2, 6, 4, 3, 6, 7, SC); f(2, 6, 3, 3, 6, 3, SC)
for z in range(3, 8): s(4, 7, z, IRONB)
s(2, 7, 3, IRONB); s(3, 7, 3, IRONB)
# scrap chute z9..13: a ramp of plate from a hopper high in the wall down to the heap
f(1, 7, 10, 1, 8, 12, W); f(1, 6, 10, 1, 6, 12, RSC)
for i, x in enumerate((2, 3, 4)):
    for z in (10, 11, 12): s(x, 6 - i, z, RSC if i != 1 else SC) if False else None
for z in (10, 11, 12):
    s(2, 6, z, BST + "[facing=east,half=top]") if False else None
    s(2, 5, z, SC); s(3, 4, z, SC); s(4, 3, z, RSC); s(2, 4, z, RSC); s(3, 3, z, RSC)
    s(2, 6, z, GSL + "[type=top]")
mound(E, {(5, 10): 2, (5, 11): 2, (5, 12): 2, (6, 11): 1, (4, 10): 1}, RSC, RSM, base=2)
f(1, 2, 9, 1, 5, 9, RSC) if False else None
# workshop z15..19: bench with tools, a rack of rebar on the wall
s(2, 2, 15, "grindstone[face=floor,facing=east]"); s(2, 2, 16, "smithing_table"); s(2, 2, 17, "anvil[facing=north]"); s(2, 2, 18, "blast_furnace[facing=east,lit=true]")
for y in range(4, 8): s(1, y, 16, REBAR); s(1, y, 18, REBAR)
f(1, 4, 17, 1, 7, 17, IRONB)
barrels(E, [(3, 2, 19)]); s(3, 2, 15, GSL + "[type=bottom]")
# breach z21..25: raw rock heaped in, ore in the seams, spires up and down
f(1, 5, 21, 1, 9, 25, R)
for (x, z, h) in ((2, 21, 2), (2, 22, 3), (3, 22, 1), (2, 23, 4), (3, 23, 2), (2, 24, 2), (3, 24, 1), (2, 25, 1)): rubble(E, [(x, z, h)])
for (y, z) in ((6, 22), (8, 24), (7, 23), (5, 25)): s(1, y, z, ORE)
for z in (21, 23, 25): drip(E, 2, z, 9, 3)
# magnet cabinet z27..31: three magnets on activators on plinths, behind bars
for z in (28, 30): s(2, 2, z, SC); s(2, 3, z, ACT + "[facing=east]"); s(2, 4, z, SMAG + "[facing=east,powered=false]")
s(2, 2, 29, SC); s(2, 3, 29, ACT + "[facing=east]"); s(2, 4, 29, NS)
f(4, 2, 27, 4, 5, 31, IRONB); f(2, 5, 27, 4, 5, 27, IRONB) if False else None
f(2, 5, 27, 4, 5, 31, IRONB)
# E bays (face x=37)
# ore bins z3..7
for x in (33, 34, 35, 36): s(x, 2, 4, GWALL); s(x, 2, 7, GWALL)
for z in (5, 6): s(33, 2, z, GWALL)
for (x, z, h) in ((34, 5, 2), (35, 5, 2), (36, 5, 1), (34, 6, 1), (35, 6, 2), (36, 6, 2)):
    for y in range(2, 2 + h): s(x, y, z, ORE if (x + z + y) % 3 else R)
f(37, 6, 4, 37, 8, 7, BLUE)
# tesla rack z9..13: a bank of bulbs on a plate rack with its breaker
for z in (10, 12): s(36, 2, z, SC); s(36, 3, z, TESLA + "[down=false]")
f(37, 3, 10, 37, 5, 12, SC); s(36, 4, 11, ACT + "[facing=west]"); s(36, 2, 11, GSL + "[type=bottom]")
for z in (10, 12): s(36, 4, z, MLIGHT + "[facing=west]")
# sorting table z15..19
f(36, 2, 15, 36, 2, 19, SC); f(36, 3, 15, 36, 3, 19, GSL + "[type=bottom]")
barrels(E, [(35, 2, 15), (35, 2, 19)]); s(36, 4, 17, BARREL + "[facing=up,open=false]")
for y in range(4, 8): s(37, y, 16, REBAR); s(37, y, 18, REBAR)
# loading ramp z21..25 to a cargo door of bars
for i, x in enumerate((34, 35, 36)):
    f(x, 2, 21, x, 2, 25, GSL + "[type=bottom]") if i == 0 else None
f(35, 2, 21, 36, 2, 25, PG); f(36, 3, 21, 36, 3, 25, PG)
for z in range(21, 26): s(36, 4, z, GSL + "[type=bottom]"); s(34, 2, z, GST + "[facing=east,half=bottom]")
f(37, 4, 22, 37, 7, 24, IRONB)
# collapsed bay z27..31
f(37, 5, 27, 37, 9, 31, R); f(37, 3, 27, 37, 4, 31, W)
for (y, z) in ((6, 29), (8, 30), (7, 28)): s(37, y, z, ORE)
rubble(E, [(36, 28, 2), (36, 29, 3), (35, 29, 1), (36, 30, 2), (35, 30, 1), (36, 31, 1), (35, 28, 1)])
for z in (28, 30): drip(E, 36, z, 10, 2)
# ---- the gates: a pair of tesla coils either side, on plinths against the wall
for (x, z, nth) in ((15, 3, True), (23, 3, False), (15, 35, True), (23, 35, False)):
    f(x - 1, 2, z - 1 if z < 19 else z, x + 1, 2, z if z < 19 else z + 1, GSL + "[type=bottom]") if False else None
    s(x, 2, z, SC); coil(E, x, z, 3, 4, nth)
    lamp_wall(E, x, 5, 1 if z < 19 else 37, "south" if z < 19 else "north")
# ---- the crane: four fat piers, two rails, a bridge, a trolley, the magnet over the lodestone
for (x, z, nth) in ((8, 12, True), (29, 12, False), (8, 25, True), (29, 25, False)):
    fat(E, x, z, 2, 9, 2, nth, stripe=(3, 6))
rib(E, "x", 13, 8, 30, 10); rib(E, "x", 25, 8, 30, 10)
rib(E, "z", 19, 13, 25, 11)
f(19, 11, 18, 19, 11, 20, pil(3, "z"))
hoist(E, 19, 19, 10, 6, True)
# the lodestone: ore heap with energized galena through it
LODE = {(18, 19): 3, (19, 19): 4, (20, 19): 3, (19, 18): 3, (19, 20): 3, (18, 18): 2, (20, 18): 2, (18, 20): 2, (20, 20): 2, (17, 19): 2, (21, 19): 2, (19, 17): 2, (19, 21): 2, (21, 20): 1, (17, 18): 1, (21, 18): 1, (17, 20): 1}
mound(E, LODE, ORE, R)
s(19, 5, 19, NEU); s(19, 4, 19, SCR); s(18, 4, 19, AZ); s(20, 3, 19, SCR); s(19, 3, 18, AZ)
# scrap heap (west) and ore heap (east), hand drawn
mound(E, {(7, 18): 3, (8, 18): 4, (9, 18): 3, (8, 17): 3, (8, 19): 3, (7, 19): 2, (9, 19): 2, (7, 17): 2, (9, 17): 2, (6, 18): 1, (10, 18): 2, (8, 20): 1, (8, 16): 1, (7, 20): 1}, SC, RSC)
mound(E, {(30, 22): 2, (31, 22): 3, (32, 22): 2, (31, 21): 2, (31, 23): 2, (30, 23): 1, (32, 21): 1}, ORE, R)
mound(E, {(11, 8): 2, (12, 8): 1, (11, 9): 1, (30, 31): 2, (31, 31): 1, (30, 32): 1, (13, 30): 1, (14, 30): 2, (14, 31): 1}, RSC, RSM)
for (x, z) in ((17, 3), (21, 3), (17, 35), (21, 35), (20, 4), (18, 34)): s(x, 2, z, SWARF)
# crates and barrels as cover
stack(E, 24, 12, 3, 2, 2, SC); stack(E, 14, 26, 3, 2, 2, RSC)
barrels(E, [(26, 2, 12), (27, 2, 12), (13, 2, 29), (13, 2, 30)])
# ---- roof: spires, ore patches, lanterns on chains from the rails
for (x, z, n) in ((8, 6, 2), (14, 10, 3), (24, 8, 2), (30, 14, 2), (6, 22, 2), (33, 20, 3), (11, 31, 2), (27, 33, 2), (19, 30, 3), (5, 13, 1), (21, 14, 1), (16, 22, 1), (30, 22, 1), (4, 30, 2), (34, 5, 1)):
    drip(E, x, z, 11, n)
for (x, z) in ((10, 12), (28, 30), (16, 33), (23, 4)): s(x, 12, z, ORE)
for (x, z) in ((11, 13), (16, 13), (22, 13), (27, 13), (11, 25), (16, 25), (22, 25), (27, 25)): hang(E, x, z, 9, 3)
markers(E, [(12, 2, 8, "white"), (26, 2, 8, "white"), (8, 2, 28, "light_gray"), (30, 2, 29, "light_gray"), (19, 1, 14, "black"), (14, 2, 19, "gray"), (24, 2, 19, "cyan"), (19, 1, 31, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
