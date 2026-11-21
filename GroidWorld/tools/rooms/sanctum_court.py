"""Sanctum / flow_court (miniboss): THE OSSUARY COURT (39 x 14 x 39, gates N and S on x=19).
Where the sanctum kept its dead. The south gate is where the biers came in; a runner of chiseled tile carries them north through a pale ring to the north gate and the
stacks beyond. Three rows of fat piers carry ribs and a flat vault hung with soul lanterns. The side walls are cut with shelf niches packed with stacked bones and skull
candles. Two cremation pits (soul magma under netherite grate) flank the ring. West wing: a row of biers, one tipped. East wing: the reliquary, a gargoyle on a plinth
between two bone-fence rails. Four gargoyles watch from pedestals at the gates. Bone cairns are the cover; the south-east vault has fallen in a heap of cracked brick,
and an ectoplasm seep pools under it.
Run from GroidWorld/: python tools/rooms/sanctum_court.py <template.nbt> <out.nbt>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from sanctum_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 39; C = 19
f(0, 0, 0, 38, 13, 38, BR); f(0, 1, 0, 38, 1, 38, TL)
air(E, 2, 2, 2, 36, 11, 36); f(2, 12, 2, 36, 12, 36, TL)
for sd in "ns": gate(E, sd, C, N)
# --- floor: runner, pale ring, scatter of cracked tiles
f(18, 1, 2, 20, 1, 36, CT)
for x in range(2, 37):
    for z in range(2, 37):
        r = math.hypot(x - C, z - C)
        if r <= 5.6: s(x, 1, z, PL)
        if 3.4 <= r <= 4.4: s(x, 1, z, CT)
        if r <= 1.6: s(x, 1, z, ETT)
for (x, z) in ((14, 9), (24, 31), (6, 24), (32, 14), (11, 27), (27, 6), (15, 33), (23, 4), (4, 15), (34, 28)): s(x, 1, z, NX + "cracked_soul_slate_bricks")
# --- piers: 3x3 on x in {9, 29}, z in {8, 19, 30}; ribs on those lines and a rib across the nave
for px in (9, 29):
    for pz in (8, 19, 30):
        pier(E, px, pz, 2, 10)
for pz in (8, 19, 30): rib(E, 2, 11, pz, 36, pz)
for px in (9, 29): rib(E, px, 11, 2, px, 36)
for px in (9, 29):
    for pz in (8, 19, 30):
        for (dx, dz, fc) in ((-2, 0, "east"), (2, 0, "west"), (0, -2, "south"), (0, 2, "north")):
            if 2 <= px + dx <= 36 and 2 <= pz + dz <= 36 and g(px + dx, 10, pz + dz) == "air": s(px + dx, 10, pz + dz, BST + "[facing=%s,half=top]" % fc)
# --- pilasters along the walls on the pier lines, shelf niches between them
for pz in (8, 19, 30):
    for (x, ax) in ((2, "y"), (36, "y")):
        f(x, 2, pz, x, 10, pz, PIL + "[axis=y]"); s(x, 2, pz, CT); s(x, 10, pz, CT)
for px in (9, 29, 14, 24):
    for z in (2, 36):
        f(px, 2, z, px, 10, z, PIL + "[axis=y]"); s(px, 2, z, CT); s(px, 10, z, CT)
for (x, fx) in ((1, "east"), (37, "west")):
    for (z0, z1) in ((11, 16), (22, 27), (3, 6), (32, 35)):
        f(x, 2, z0, x, 5, z1, "air"); f(x, 2, z0, x, 4, z1, BONES)
        f(x, 6, z0 - 1, x, 6, z1 + 1, CT) if False else None
        for z in range(z0, z1 + 1, 2): s(x, 5, z, SKULL)
        f(x, 2, z0 - 1, x, 5, z0 - 1, BR); f(x, 2, z1 + 1, x, 5, z1 + 1, BR)
for (z, fz) in ((1, "south"), (37, "north")):
    for (x0, x1) in ((3, 7), (31, 35)):
        f(x0, 2, z, x1, 5, z, "air"); f(x0, 2, z, x1, 4, z, BONES)
        for x in range(x0, x1 + 1, 2): s(x, 5, z, SKULL)
# --- gargoyles on pedestals by the gates
for (x, z, fc) in ((12, 3, "south"), (26, 3, "south"), (12, 35, "north"), (26, 35, "north")):
    f(x, 2, z, x, 3, z, BR); s(x, 2, z, CT); s(x, 4, z, NX + "occult_gargoyle_statue[facing=%s]" % fc)
# --- cremation pits (flush grate over soul magma, rim of chiseled tile)
for (x0, x1) in ((12, 13), (25, 26)):
    for x in range(x0, x1 + 1):
        for z in range(15, 24): s(x, 0, z, MAGMA); s(x, 1, z, GRATE)
    for z in range(14, 25):
        s(x0 - 1, 1, z, CT); s(x1 + 1, 1, z, CT)
    f(x0 - 1, 1, 14, x1 + 1, 1, 14, CT); f(x0 - 1, 1, 24, x1 + 1, 1, 24, CT)
# --- bone cairns (cover), cell by cell
stack(E, {(22, 13): 2, (23, 13): 1, (22, 14): 1, (23, 14): 2, (24, 14): 1, (24, 13): 1})
s(23, 4, 14, SKULL); s(22, 4, 13, SKULL) if False else None
stack(E, {(15, 25): 1, (16, 25): 2, (15, 24): 1, (16, 24): 1, (17, 25): 1})
s(16, 4, 25, SKULL)
stack(E, {(6, 5): 1, (7, 5): 2, (6, 6): 1, (7, 4): 1, (8, 5): 1}); s(7, 4, 5, SKULL)
stack(E, {(31, 33): 2, (30, 33): 1, (31, 32): 1, (32, 33): 1, (30, 34): 1})
# --- west wing: biers (slab pair on a block each), the middle one tipped
for z in (11, 14, 17, 22, 25):
    pass
for z in (12, 15, 25):
    f(4, 2, z, 6, 2, z, BSL + "[type=bottom]"); s(5, 3, z, SKULL)
    f(4, 2, z - 1, 6, 2, z - 1, BFENCE) if False else None
f(4, 2, 22, 5, 2, 22, BSL + "[type=bottom]"); s(6, 2, 22, BST + "[facing=west,half=bottom]"); s(7, 2, 23, BONES)   # the tipped bier
# --- east wing: the reliquary
f(31, 2, 13, 35, 2, 25, "air")
f(31, 2, 15, 35, 2, 23, TL)
f(32, 2, 17, 35, 2, 21, CT); f(34, 3, 18, 34, 3, 20, BR); s(35, 3, 19, BR)
f(34, 2, 18, 34, 2, 20, BR); f(35, 2, 18, 35, 2, 20, BR)
s(35, 4, 19, NX + "treacherous_gargoyle_statue[facing=west,half=lower,salted=false]"); s(35, 5, 19, NX + "treacherous_gargoyle_statue[facing=west,half=upper,salted=false]")
for z in range(16, 23):
    s(31, 2, z, BFENCE) if z not in (19,) else None
for x in (32, 33): s(x, 2, 16, BFENCE); s(x, 2, 22, BFENCE)
for z in (18, 20): s(33, 2, z, SKULL) if False else None
s(33, 2, 18, SKULL); s(33, 2, 20, SKULL)
# --- the south-east vault fell in: heap of cracked brick, a hole in the roof edge, an ectoplasm seep
for (x, z, h) in ((33, 31, 1), (34, 31, 2), (35, 31, 3), (33, 32, 2), (34, 32, 3), (35, 32, 4), (34, 33, 2), (35, 33, 3), (35, 34, 2), (33, 30, 1), (32, 32, 1), (34, 30, 1)):
    f(x, 2, z, x, 1 + h, z, CBR)
for (x, z) in ((31, 29), (32, 30), (30, 31), (31, 33)): s(x, 2, z, BSL + "[type=bottom]")
s(33, 3, 34, BONES)
for (x, z) in ((28, 33), (29, 33), (28, 34), (29, 34), (29, 35), (30, 35)): s(x, 1, z, ECTO)
# --- light: soul lanterns on the ribs
for (x, z) in ((19, 8), (19, 30), (14, 19), (24, 19), (9, 13), (29, 13), (9, 25), (29, 25), (19, 13), (19, 25), (5, 8), (33, 8), (5, 30)):
    if g(x, 11, z) in ("soul_slate_brick_pillar",) and g(x, 10, z) == "air": hang(E, x, z, 10, 2)
markers(E, [(14, 2, 10, "white"), (24, 2, 10, "white"), (15, 2, 28, "light_gray"), (24, 2, 28, "light_gray"), (19, 2, 12, "black"), (19, 2, 26, "gray"), (11, 2, 19, "cyan"), (27, 2, 19, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
