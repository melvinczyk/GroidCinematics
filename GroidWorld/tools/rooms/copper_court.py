"""Copper / flow_court: THE CASTING FLOOR (39 x 14 x 39, gates N and S on x = 19). Miniboss court (and a room an optional boss may hold).
Where the works poured its ingots. Two casting beds sunk one step in the north half, either side of the tile runner from the north gate (tile floor, flush stairs out on the south
edge): the west holds a cooled copper bar, the east one still glowing (magma) where the pour stopped. A gantry bridge on rails over the beds carries its ladle on chains, hung over the runner.
The long walls are bays, each different: lit blast furnaces under copper hoods, a tool niche, an oxidised plate, the ingot store, a bay the wall let go (rough tuff behind, its bricks
heaped below). A molten trough runs down the east edge of the hall, kerbed and capped, fed from the furnaces. Ingot stacks and crucible stands are cover along the west wall.
THE SOUTH TWO THIRDS OF THE FLOOR ARE LEFT CLEAR (24 x 24 of level floor, 8+ overhead) so a fight, or an optional boss, has room (RoomMetaTest, Arena.Space).
Template: git show de510456f:GroidWorld/.../copper/delve/flow_court.nbt. Run from GroidWorld/: python tools/rooms/copper_court.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from copper_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 39
f(0, 0, 0, 38, 13, 38, DB); f(0, 1, 0, 38, 1, 38, PA)
air(E, 2, 2, 2, 36, 11, 36); f(2, 12, 2, 36, 12, 36, DT)
f(1, 12, 1, 37, 13, 37, DB)
gate(E, "n", 19, N); gate(E, "s", 19, N)
# --- floor: polished andesite, smooth-stone patches, a tile runner on the gate axis (all flush)
for (x0, z0, x1, z1) in ((3, 12, 8, 18), (28, 26, 32, 34), (4, 28, 9, 34)): f(x0, 1, z0, x1, 1, z1, SM)
f(18, 1, 2, 20, 1, 36, DT)
for (x, z) in ((19, 5), (18, 12), (20, 30), (19, 34), (14, 22), (24, 18)): s(x, 1, z, CDT)
# --- the two casting beds: x 9..16 and x 22..29, z 3..9, one step down; flush stairs out at the south edge (z=10)
for (x0, x1) in ((9, 16), (22, 29)):
    f(x0, 1, 3, x1, 1, 9, "air"); f(x0, 0, 3, x1, 0, 9, DT)
    for z in range(3, 10): s(x0 - 1, 1, z, PD); s(x1 + 1, 1, z, PD)
    for x in range(x0 - 1, x1 + 2): s(x, 1, 10, PD)
    for x in (x0 + 3, x0 + 4): s(x, 1, 10, PSTAIR + "[facing=south,half=bottom]")
f(11, 1, 5, 14, 1, 6, cu("copper_block", 0)); f(11, 2, 5, 14, 2, 6, cu("cut_copper_slab", 0, "[type=bottom]"))      # the cooled bar
f(24, 1, 5, 27, 1, 6, "magma_block"); f(25, 2, 5, 27, 2, 6, cu("cut_copper_slab", 0, "[type=bottom]"))           # the bar still hot
# --- pilasters and wall bays on the long walls (x=2 west, x=36 east) at z = 8,14,20,26,32
PZ = (8, 14, 20, 26, 32)
for x in (2, 36):
    for z in PZ: f(x, 2, z, x, 10, z, PD); s(x, 11, z, cu("cut_copper", 1)); s(x, 2, z, cu("cut_copper", 1))
    for i, h in enumerate((1, 2, 1, 2, 1, 2)):
        z0 = ((2,) + tuple(p + 1 for p in PZ))[i]; z1 = (PZ + (36,))[i] - 1
        fx = 1 if x == 2 else 37
        f(fx, 2, z0, fx, 1 + h, z1, PD)
# west wall (face x=1): furnaces, tool niche, an oxidised plate, the let-go bay
for z in (10, 12): s(1, 2, z, "blast_furnace[facing=east,lit=true]")
f(1, 3, 10, 1, 3, 12, cu("cut_copper_stairs", 0, "[facing=east,half=bottom]")); f(1, 4, 10, 1, 10, 12, DB)
for y in range(4, 11): s(1, y, 11, cu("cut_copper", 1))
s(1, 2, 11, "lava_cauldron")
s(1, 2, 16, "grindstone[face=wall,facing=east]"); s(1, 2, 17, "smithing_table"); s(1, 2, 18, "anvil[facing=north]")
f(1, 5, 15, 1, 5, 19, cu("cut_copper", 2))
f(1, 3, 22, 1, 9, 24, cu("cut_copper", 3)); f(1, 3, 22, 1, 3, 24, cu("cut_copper", 2)); s(1, 7, 23, cu("cut_copper", 2)); s(1, 9, 23, cu("cut_copper", 2))
f(0, 3, 27, 1, 9, 31, "tuff")
for (z, y) in ((28, 9), (30, 8), (29, 9), (27, 8)): s(1, y, z, AND)
for (x, z, h) in ((3, 28, 2), (4, 30, 1), (3, 30, 1), (3, 31, 0), (4, 27, 0)):
    for y in range(2, 3 + h): s(x, y, z, CDB if (x + y + z) % 3 else DB)
# east wall (face x=37): copper plate with lamps, the ingot store, furnaces, a grille bay
f(37, 3, 9, 37, 8, 13, cu("cut_copper", 0)); f(37, 3, 9, 37, 3, 13, cu("cut_copper", 1))
for z in (10, 12): s(37, 4, z, "redstone_lamp[lit=true]")
for z in (15, 16, 17, 18): s(37, 2, z, "barrel[facing=west]")
s(37, 3, 16, "barrel[facing=west]"); s(37, 3, 17, "barrel[facing=west]")
for z in (22, 24): s(37, 2, z, "blast_furnace[facing=west,lit=true]")
s(37, 2, 23, "lava_cauldron"); f(37, 3, 22, 37, 3, 24, cu("cut_copper_stairs", 0, "[facing=west,half=bottom]"))
for y in range(4, 11): s(37, y, 23, cu("cut_copper", 1))
f(37, 3, 28, 37, 9, 31, EDB)
for z in (29, 30):
    for y in (5, 6): s(37, y, z, "iron_bars")
# --- gantry: rails along the pilaster tops, a bridge at z=6 over the beds, the ladle on chains over the runner between them
for x in (3, 35): f(x, 10, 3, x, 10, 35, cu("cut_copper", 1))
f(3, 10, 5, 35, 10, 5, cu("cut_copper", 2)); f(3, 10, 7, 35, 10, 7, cu("cut_copper", 2)); f(4, 10, 6, 34, 10, 6, GRATE)
for x in (18, 20): f(x, 7, 6, x, 9, 6, "chain[axis=y]")
f(18, 6, 6, 20, 6, 6, cu("cut_copper", 1)); s(19, 5, 6, "lava_cauldron")
# --- roof ribs, lamps along the west and east strips only (nothing hangs over the clear floor)
for z in (7, 13, 19, 25, 31):
    f(3, 11, z, 35, 11, z, PD)
    for x in (3, 35): s(x, 11, z, cu("cut_copper", 1))
for z in (16, 22, 28, 34):
    for x in (5, 33): hang(E, x, z, 11, 3)
# --- pipes: a riser in each corner, a pipe run along the north and south walls
for (x, z) in ((3, 3), (35, 3), (3, 35), (35, 35)):
    f(x, 2, z, x, 10, z, cu("cut_copper", 1)); s(x, 2, z, PD); s(x, 11, z, PD)
for z in (2, 36):
    for x in range(4, 35):
        if abs(x - 19) > 3: s(x, 9, z, cu("cut_copper", 1))
    for x in (8, 30): f(x, 3, z, x, 9, z, cu("cut_copper", 1))
# --- the molten trough down the east edge: lava in the floor row at x=34, z 14..30; kerbs x=33 and x=35; caps z=13 and z=31 (floor row solid all round)
for z in range(13, 32):
    s(33, 1, z, PD); s(35, 1, z, PD)
    s(34, 1, z, PD if z in (13, 31) else "lava")
for z in (13, 14, 30, 31): s(33, 2, z, PSLAB + "[type=bottom]")
# --- cover along the west strip only: ingot stacks and crucible stands
for (x, z, k) in ((4, 14, 0), (4, 20, 1), (4, 25, 0)):
    f(x, 2, z, x + 1, 2, z, cu("copper_block", k)); s(x, 3, z, cu("copper_block", k)); s(x + 1, 3, z, cu("cut_copper_slab", k, "[type=bottom]"))
for (x, z) in ((6, 30), (6, 18)):
    s(x, 2, z, cu("cut_copper", 1)); s(x, 3, z, "cauldron")
for (x, z) in ((32, 32), (31, 33), (32, 34), (33, 33)): s(x, 1, z, "blackstone" if (x + z) % 2 else "basalt[axis=y]")
markers(E, [(5, 2, 12, "white"), (31, 2, 12, "white"), (12, 2, 24, "light_gray"), (26, 2, 26, "light_gray"), (19, 2, 16, "black"), (14, 2, 32, "gray"), (24, 2, 32, "cyan"), (20, 2, 22, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT)
bad = contain_check(E)
print("saved", OUT, "lava contained" if not bad else "LAVA LEAKS %s" % bad[:6])
