"""Magnetic / flow_court: THE LODESTONE YARD (39 x 14 x 39, gates N and S on x = 19). Miniboss court.
The works' sorting yard. A gantry crane stands over the middle on four galena legs: its scarlet magnet hangs on chains over the lodestone, the heap of raw ore it was lifting when the
power failed (energized galena in a mound of iron ore). West of the crane the scrap the magnet sorted out (heaped scrap plate, rusty at the foot), east the ore bins (low brick
walls, ore piled). Red band on the west wall, blue on the east. The wall bays differ: loading dock (barrels, a ladder of scaffold), the scrap chute, a workshop niche, a bay the cave
broke into (raw galena, spires), the magnet cabinet behind bars. Galena spires hang from the roof.
Template: git show 07d331048:GroidWorld/.../magnetic/delve/flow_court.nbt. Run from GroidWorld/: python tools/rooms/magnetic_court.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from magnetic_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 39
f(0, 0, 0, 38, 13, 38, W); f(0, 1, 0, 38, 1, 38, R)
air(E, 2, 2, 2, 36, 11, 36); f(2, 12, 2, 36, 12, 36, R)
f(1, 12, 1, 37, 13, 37, R)
gate(E, "n", 19, N); gate(E, "s", 19, N)
# --- floor: galena, broad packed-galena patches, a scrap-plate runner on the gate axis
for (x0, z0, x1, z1) in ((3, 3, 10, 9), (28, 4, 35, 10), (3, 29, 9, 35), (29, 28, 35, 34), (14, 3, 24, 7)):
    f(x0, 1, z0, x1, 1, z1, PG)
f(18, 1, 2, 20, 1, 11, SC); f(18, 1, 27, 20, 1, 36, SC)
for (x, z) in ((19, 6), (18, 9), (20, 31), (19, 34), (12, 20), (27, 18)): s(x, 1, z, SM)
# --- pilasters (galena pillar posts) on the long walls and wall bays
PZ = (8, 14, 20, 26, 32)
for x in (2, 36):
    for z in PZ:
        column(E, x, z, 2, 10, x == 2); s(x, 11, z, PG)
# footing in the wall face, its height changing bay by bay
for x, fx in ((2, 1), (36, 37)):
    for i, h in enumerate((1, 2, 1, 2, 1, 2)):
        z0 = ((2,) + tuple(p + 1 for p in PZ))[i]; z1 = (PZ + (36,))[i] - 1
        f(fx, 2, z0, fx, 1 + h, z1, PG)
# bands: red west, blue east, only between pilasters at y=8
for z0, z1 in ((9, 13), (15, 19), (21, 25), (27, 31)):
    f(1, 8, z0, 1, 8, z1, RED); f(37, 8, z0, 37, 8, z1, BLUE)
# west bays (face x=1)
# dock z3..7: barrel stack and a scaffold ladder
for z in (3, 4, 5): s(1, 2, z, BARREL + "[facing=up,open=false]")
s(1, 3, 4, BARREL + "[facing=up,open=false]"); s(1, 3, 5, RBARREL + "[facing=up,open=false]")
for y in range(2, 9): s(2, y, 6, SCAF + "[bottom=%s]" % ("true" if y == 2 else "false"))
# scrap chute z9..13: rusty plates down the wall, a hopper mouth
f(1, 3, 10, 1, 7, 12, RSC); f(1, 6, 10, 1, 7, 12, RSM); s(1, 5, 11, SM); s(2, 4, 11, SM)
# workshop niche z15..19
s(1, 2, 16, "grindstone[face=wall,facing=east]"); s(1, 2, 17, "smithing_table"); s(1, 2, 18, "anvil[facing=north]")
f(1, 5, 15, 1, 5, 19, SC)
# cave breach z21..25: raw galena in, ore, hanging spires, rubble below
f(0, 3, 21, 1, 9, 25, R)
for (z, y) in ((22, 5), (24, 6), (23, 4)): s(1, y, z, ORE)
for z in (21, 23, 25): drip(E, 2, z, 9, 2)
for (x, z, h) in ((2, 22, 1), (3, 24, 1), (2, 24, 0), (3, 22, 0)):
    for y in range(2, 3 + h): s(x, y, z, R)
# magnet cabinet z27..31: azure/scarlet magnets behind bars
f(1, 3, 27, 1, 7, 31, W); f(1, 4, 28, 1, 6, 30, IRONB); s(0, 5, 29, SMAG + "[facing=east,powered=false]") if False else None
f(2, 3, 28, 2, 3, 30, "air")
s(1, 5, 29, SMAG + "[facing=east,powered=false]")
# east bays (face x=37)
# ore bins z3..7: a bin of low brick wall, ore piled in it
for x in (33, 34, 35, 36): s(x, 2, 4, GWALL); s(x, 2, 7, GWALL)
for z in (5, 6): s(33, 2, z, GWALL)
for (x, z, h) in ((34, 5, 2), (35, 5, 2), (36, 5, 1), (34, 6, 1), (35, 6, 2), (36, 6, 2)):
    for y in range(2, 2 + h): s(x, y, z, ORE if (x + z + y) % 3 else R)
# tesla rack z9..13
for z in (10, 12): s(37, 3, z, TESLA + "[down=false]")
f(37, 4, 10, 37, 4, 12, SC); s(37, 2, 11, BARREL + "[facing=up,open=false]")
# ore sorting table z15..19
f(37, 2, 15, 37, 2, 19, SC); for_ = [s(37, 3, z, SM) for z in (16, 18)]
for z in (15, 19): s(36, 2, z, GWALL)
# loading ramp z21..25: a galena stair up to a cargo door (bars) in the wall
for i, x in enumerate((34, 35, 36)):
    f(x, 2, 22, x, 2, 24, GSL + "[type=bottom]") if i == 0 else None
f(35, 2, 22, 36, 2, 24, R); s(36, 3, 23, GST + "[facing=west,half=bottom]")
f(37, 3, 22, 37, 6, 24, IRONB)
# collapsed bay z27..31
f(37, 3, 27, 37, 9, 31, PG); s(37, 6, 29, ORE); s(37, 7, 30, ORE)
for (x, z, h) in ((35, 28, 1), (34, 30, 1), (35, 30, 0), (36, 29, 0)):
    for y in range(2, 3 + h): s(x, y, z, W)
# --- the crane: four legs at (13|25, 13|25), beams at y=10, a crossbeam, the magnet on chains over the lodestone
for (x, z) in ((13, 13), (25, 13), (13, 25), (25, 25)):
    column(E, x, z, 2, 10, x < 19)
for x in (13, 25): f(x, 10, 14, x, 10, 24, SC)
f(13, 10, 19, 25, 10, 19, SC)
f(14, 10, 13, 24, 10, 13, SC); f(14, 10, 25, 24, 10, 25, SC)
for x in (17, 21): f(x, 10, 18, x, 10, 20, SC)
f(19, 7, 19, 19, 9, 19, CHAIN); s(19, 6, 19, SMAG + "[facing=down,powered=false]")
f(19, 11, 19, 19, 11, 19, PG)
# the lodestone: a heap of ore with energized galena through it
LODE = {(18, 19): 3, (19, 19): 4, (20, 19): 3, (19, 18): 3, (19, 20): 3, (18, 18): 2, (20, 18): 2, (18, 20): 2, (20, 20): 2, (17, 19): 2, (21, 19): 2, (19, 17): 2, (19, 21): 2, (21, 20): 1, (17, 18): 1}
mound(E, LODE, ORE, R)
s(19, 4, 19, NEU); s(19, 3, 19, SCR); s(18, 3, 19, AZ)
# scrap heap (west), ore heap beside the bins (east), drawn by hand
mound(E, {(7, 18): 3, (8, 18): 4, (9, 18): 3, (8, 17): 3, (8, 19): 3, (7, 19): 2, (9, 19): 2, (7, 17): 2, (9, 17): 2, (6, 18): 1, (10, 18): 2, (8, 20): 1, (8, 16): 1}, SC, RSC)
mound(E, {(30, 26): 2, (31, 26): 3, (32, 26): 2, (31, 25): 2, (31, 27): 2, (30, 27): 1, (32, 25): 1}, ORE, R)
mound(E, {(8, 8): 2, (9, 8): 1, (8, 9): 1, (30, 31): 2, (31, 31): 1, (30, 32): 1}, RSC, RSM)
# swarf drifts at the gates
for (x, z) in ((17, 3), (21, 3), (17, 35), (21, 35), (20, 4)): s(x, 2, z, SWARF)
# --- cave roof: spires, a few gaps of ore
for (x, z, n) in ((8, 6, 2), (14, 10, 3), (24, 8, 2), (30, 14, 2), (6, 22, 2), (33, 20, 3), (11, 31, 2), (27, 33, 2), (19, 30, 3), (5, 13, 1), (21, 14, 1), (16, 22, 1), (30, 22, 1)):
    drip(E, x, z, 11, n)
for (x, z) in ((10, 12), (28, 30), (16, 33), (23, 4)): s(x, 12, z, ORE)
# lanterns on the crane beams, chains reach the beam
for (x, z) in ((15, 13), (23, 13), (15, 25), (23, 25)): hang(E, x, z, 9, 2)
for (x, z) in ((5, 9), (33, 9), (5, 30), (33, 30)): hang(E, x, z, 11, 3)
# spawn markers
markers(E, [(12, 2, 8, "white"), (26, 2, 8, "white"), (8, 2, 28, "light_gray"), (30, 2, 29, "light_gray"), (19, 1, 14, "black"), (14, 2, 19, "gray"), (24, 2, 19, "cyan"), (19, 1, 31, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
