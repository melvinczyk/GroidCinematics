"""Copper / flow_court: THE CASTING FLOOR (39 x 14 x 39, gates N and S on x = 19). Miniboss court.
Where the works poured its ingots. A casting bed sunk one step in the middle (deepslate-tile floor, a stair down at each end on the gate axis) holds the day's moulds: two cooled bars of
waxed copper, a third still glowing (magma) where the pour stopped. A gantry bridge rides rails on the two wall lines under the roof; its ladle hangs over the bed on chains.
The long walls are bays, each different: a pair of lit blast furnaces under copper hoods with a lightning-rod flue, a tool niche (grindstone, smithing table, anvil), a plate of oxidised
copper, the ingot store (barrels and piles), a bay the wall let go (rough tuff behind, its bricks heaped below as cover). Pilasters of polished deepslate answer the roof ribs.
Template: git show de510456f:GroidWorld/.../copper/delve/flow_court.nbt. Run from GroidWorld/: python tools/rooms/copper_court.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from copper_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 39
# --- shell: solid box, carve the room, roof of tiles
f(0, 0, 0, 38, 13, 38, DB); f(0, 1, 0, 38, 1, 38, PA)
air(E, 2, 2, 2, 36, 11, 36); f(2, 12, 2, 36, 12, 36, DT)
f(1, 12, 1, 37, 13, 37, DB)
gate(E, "n", 19, N); gate(E, "s", 19, N)
# --- floor: polished andesite, broad smooth-stone patches, a tile runner on the gate axis
for (x0, z0, x1, z1) in ((3, 3, 9, 10), (29, 28, 36, 35), (3, 28, 8, 34), (30, 4, 35, 9)):
    f(x0, 1, z0, x1, 1, z1, SM)
f(18, 1, 2, 20, 1, 12, DT); f(18, 1, 26, 20, 1, 36, DT)
for (x, z) in ((19, 5), (18, 9), (20, 30), (19, 34)): s(x, 1, z, CDT)
# --- the casting bed: x 11..27, z 14..24, one step down
f(11, 1, 14, 27, 1, 24, "air"); f(11, 0, 14, 27, 0, 24, DT)
for x in range(11, 28):
    for z in (13, 25): s(x, 1, z, PD if x not in (18, 19, 20) else PSTAIR + "[facing=%s,half=bottom]" % ("north" if z == 13 else "south"))
for z in range(14, 25):
    for x in (10, 28): s(x, 1, z, PD)
for z in (13, 25): s(10, 1, z, PD); s(28, 1, z, PD)
for (x, z) in ((14, 20), (24, 17), (13, 15), (26, 23)): s(x, 0, z, CDT)
# the moulds: two cooled bars, one still hot
f(12, 1, 15, 16, 1, 17, cu("copper_block", 0)); f(12, 2, 15, 16, 2, 17, cu("cut_copper_slab", 0, "[type=bottom]"))
f(22, 1, 21, 26, 1, 23, cu("copper_block", 1)); f(22, 2, 21, 26, 2, 23, cu("cut_copper_slab", 1, "[type=bottom]"))
f(12, 1, 21, 16, 1, 23, "magma_block"); s(12, 2, 21, cu("cut_copper_slab", 0, "[type=bottom]"))
for x in range(12, 17): s(x, 2, 22, "air")
# --- pilasters and wall bays on the long walls (x=2 west, x=36 east): pilasters at z = 8,14,20,26,32
PZ = (8, 14, 20, 26, 32)
for x in (2, 36):
    for z in PZ: f(x, 2, z, x, 10, z, PD); s(x, 11, z, cu("cut_copper", 1)); s(x, 2, z, cu("cut_copper", 1))
    # footing in the wall face, its height changing bay by bay
    for i, h in enumerate((1, 2, 1, 2, 1, 2)):
        z0 = ((2,) + tuple(p + 1 for p in PZ))[i]; z1 = (PZ + (36,))[i] - 1
        fx = 1 if x == 2 else 37
        f(fx, 2, z0, fx, 1 + h, z1, PD)
# west wall bays (face cells x=1)
for z in (10, 12): s(1, 2, z, "blast_furnace[facing=east,lit=true]")
f(1, 3, 10, 1, 3, 12, cu("cut_copper_stairs", 0, "[facing=east,half=bottom]")); f(1, 4, 9, 1, 8, 13, PD, only=("air",)) if False else None
f(1, 4, 10, 1, 10, 12, DB); s(1, 4, 11, ROD + "[facing=up,powered=false,waterlogged=false]") if False else None
f(2, 4, 11, 2, 4, 11, "air")
for y in range(4, 11): s(1, y, 11, cu("cut_copper", 1))
s(2, 11, 11, ROD + "[facing=down,powered=false,waterlogged=false]") if False else None
s(1, 2, 11, cu("cut_copper_slab", 0, "[type=top]")); s(1, 2, 11, "lava_cauldron")
s(1, 2, 16, "grindstone[face=wall,facing=east]"); s(1, 2, 17, "smithing_table"); s(1, 2, 18, "anvil[facing=north]")
f(1, 5, 15, 1, 5, 19, cu("cut_copper", 2))
f(1, 3, 22, 1, 9, 24, cu("cut_copper", 3)); f(1, 3, 22, 1, 3, 24, cu("cut_copper", 2)); s(1, 7, 23, cu("cut_copper", 2)); s(1, 9, 23, cu("cut_copper", 2))
# the bay the wall let go (west, z 27..31): rough tuff behind, andesite, bricks heaped below
f(0, 3, 27, 1, 9, 31, "tuff"); f(1, 2, 27, 1, 2, 31, "air") if False else None
for (z, y) in ((28, 9), (30, 8), (29, 9), (27, 8)): s(1, y, z, AND)
for (x, z, h) in ((3, 28, 2), (4, 30, 1), (3, 30, 1), (5, 29, 1), (3, 31, 0), (4, 27, 0)):
    for y in range(2, 3 + h): s(x, y, z, CDB if (x + y + z) % 3 else DB)
# east wall bays (face cells x=37)
f(37, 3, 9, 37, 8, 13, cu("cut_copper", 0)); f(37, 3, 9, 37, 3, 13, cu("cut_copper", 1))
for z in (10, 12): s(37, 4, z, "redstone_lamp[lit=true]")
for z in (15, 16, 17, 18): s(37, 2, z, "barrel[facing=west]")
s(37, 3, 16, "barrel[facing=west]"); s(37, 3, 17, "barrel[facing=west]")
s(36, 2, 15, "dungeonnowloading:iron_ingot_pile[facing=west]") if False else None
for z in (22, 24): s(37, 2, z, "blast_furnace[facing=west,lit=true]")
s(37, 2, 23, "lava_cauldron"); f(37, 3, 22, 37, 3, 24, cu("cut_copper_stairs", 0, "[facing=west,half=bottom]"))
for y in range(4, 11): s(37, y, 23, cu("cut_copper", 1))
f(37, 3, 28, 37, 9, 31, EDB); s(37, 5, 29, "iron_bars"); s(37, 5, 30, "iron_bars"); s(37, 6, 29, "iron_bars"); s(37, 6, 30, "iron_bars")
# --- gantry: rails on the pilaster tops, a bridge at z=23, the ladle on chains over the bed
for x in (3, 35): f(x, 10, 3, x, 10, 35, cu("cut_copper", 1))
f(3, 10, 22, 35, 10, 22, cu("cut_copper", 2)); f(3, 10, 24, 35, 10, 24, cu("cut_copper", 2))
f(4, 10, 23, 34, 10, 23, GRATE)
for x in (17, 21): f(x, 7, 23, x, 9, 23, "chain[axis=y]")
f(17, 6, 23, 21, 6, 23, cu("cut_copper", 1)); s(19, 5, 23, "lava_cauldron")
f(18, 5, 23, 20, 5, 23, "air"); s(19, 5, 23, "lava_cauldron")
# --- roof ribs
for z in (7, 13, 19, 25, 31):
    f(3, 11, z, 35, 11, z, PD)
    for x in (3, 35): s(x, 11, z, cu("cut_copper", 1))
for z in (10, 16, 28, 34):
    for x in (9, 29): hang(E, x, z, 11, 3)
# --- lanterns by the furnaces
# --- pipes: a riser in each corner with a copper cap, a pipe run along the north and south walls
for (x, z) in ((3, 3), (35, 3), (3, 35), (35, 35)):
    f(x, 2, z, x, 10, z, cu("cut_copper", 1)); s(x, 2, z, PD); s(x, 11, z, PD)
for z in (2, 36):
    f(4, 9, z, 34, 9, z, cu("cut_copper", 2, "")) if False else None
    for x in range(4, 35):
        if abs(x - 19) > 3: s(x, 9, z, cu("cut_copper", 1))
    for x in (8, 30): f(x, 3, z, x, 9, z, cu("cut_copper", 1))
# slag spilled and cooled, SE of the bed
for (x, z) in ((24, 29), (25, 29), (26, 30), (25, 31), (24, 31), (27, 28), (23, 30)): s(x, 1, z, "blackstone" if (x + z) % 2 else "basalt[axis=y]")
s(25, 2, 30, "lava_cauldron"); s(26, 2, 30, "air")
# cover on the flat floor: ingot stacks (copper blocks two high, a slab cap) and crucible stands (a cauldron on a copper plinth)
for (x, z, k) in ((8, 14, 0), (8, 24, 1), (30, 13, 1), (31, 24, 0), (14, 8, 0), (24, 33, 1)):
    f(x, 2, z, x + 1, 2, z, cu("copper_block", k)); f(x, 3, z, x, 3, z, cu("copper_block", k)); s(x + 1, 3, z, cu("cut_copper_slab", k, "[type=bottom]"))
for (x, z) in ((12, 30), (27, 7), (6, 20)):
    f(x, 2, z, x, 2, z, cu("cut_copper", 1)); s(x, 3, z, "cauldron"); s(x - 1 if x > 6 else x + 1, 2, z, cu("cut_copper_stairs", 1, "[facing=%s,half=bottom]" % ("east" if x > 6 else "west")))
# spawn markers
markers(E, [(10, 2, 11, "white"), (28, 2, 11, "white"), (8, 2, 27, "light_gray"), (30, 2, 27, "light_gray"), (19, 1, 19, "black"), (14, 1, 19, "gray"), (14, 2, 7, "cyan"), (26, 2, 33, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
