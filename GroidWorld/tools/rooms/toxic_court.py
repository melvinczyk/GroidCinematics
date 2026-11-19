"""Toxic Caves / flow_court: THE DECONTAMINATION PLANT (39 x 14 x 39, gates N and S on x = 19).
A pre-war wash hall: two long acid troughs where the wash water went, scrap-plate bridges over them, shower pipes and hanging uranium rods overhead, changing
booths (cinder partitions, benches, lockers) along both side walls, the control gantry up a stair at the north-east with its console of dead lamps; the south-west
has given way (a radrock cave-in with sulfur and a seep). Light only from uranium, acid and waste: no lanterns."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools')
sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from toxic_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("toxic", "flow_court")
s, f, g = E.s, E.fill, E.g
A = "alexscaves:"
W = A + "radrock_bricks"; R = A + "radrock"; CH = A + "radrock_chiseled"; CIN = A + "cinder_block"; SC = A + "scrap_metal_plate"; RS = A + "rusty_scrap_metal"; RSP = A + "rusty_scrap_metal_plate"
ACID = A + "acid"; ACIDR = A + "acidic_radrock"; ROD = A + "uranium_rod"; ORE = A + "radrock_uranium_ore"; ST = A + "radrock_stairs"; SL = A + "radrock_slab"; BST = A + "radrock_brick_stairs"
DRIP = "pointed_dripstone[thickness=tip,vertical_direction=down,waterlogged=false]"
air = lambda *a: f(*a, "air")
f(0, 0, 0, 38, 13, 38, W)
f(0, 1, 0, 38, 1, 38, R)
air(2, 2, 2, 36, 12, 36)
# ---- gates: 3 wide in the wall, 5 wide inside, arched; pilasters either side
for (z0, z1) in ((0, 1), (38, 37)):
    air(18, 2, z0, 20, 5, z0); air(17, 2, z1, 21, 6, z1)
    s(17, 6, z1, BST + "[facing=east,half=top]"); s(21, 6, z1, BST + "[facing=west,half=top]"); f(17, 7, z1, 21, 7, z1, CH)
put_jigsaws(E, jig)
# ---- the two troughs (acid at y=1 over acidic radrock at y=0), a kerb of slabs, scrap-plate bridges
for (xa, xb) in ((10, 13), (25, 28)):
    f(xa, 0, 8, xb, 0, 30, ACIDR); f(xa, 1, 8, xb, 1, 30, ACID)
    for z in range(8, 31):
        s(xa - 1, 2, z, SL + "[type=bottom]"); s(xb + 1, 2, z, SL + "[type=bottom]")
    f(xa - 1, 2, 7, xb + 1, 2, 7, SL + "[type=bottom]"); f(xa - 1, 2, 31, xb + 1, 2, 31, SL + "[type=bottom]")
    for z0 in (15, 22):
        f(xa - 1, 2, z0, xa - 1, 2, z0 + 2, "air"); f(xb + 1, 2, z0, xb + 1, 2, z0 + 2, "air")
        f(xa, 1, z0, xb, 1, z0 + 2, SC)
# ---- shower pipes (bars from the ceiling) and hanging uranium rods on chains over each trough
for (xa, xb) in ((10, 13), (25, 28)):
    for z in (10, 14, 18, 22, 26, 29):
        xm = xa + 1 if z % 8 else xb - 1
        f(xm, 8, z, xm, 12, z, "iron_bars")
    for z in (12, 20, 27):
        xm = (xa + xb) // 2
        f(xm, 10, z, xm, 12, z, "chain[axis=y]"); f(xm, 8, z, xm, 9, z, ROD + "[axis=y]")
# ---- the ceiling: transverse scrap beams, two of them broken
for z in (8, 16, 24, 32):
    for x in range(2, 37):
        if z == 24 and 8 <= x <= 14: continue
        if z == 32 and 26 <= x <= 30: continue
        s(x, 12, z, RS if x % 6 else CH)
# ---- changing booths down both side walls
for (xw, face, xp1, xp2) in ((2, "east", 2, 5), (36, "west", 33, 36)):
    for z0 in (8, 14, 20, 26):
        f(xp1, 2, z0 + 5, xp2, 4, z0 + 5, CIN)                                            # partition
        s(xw, 2, z0 + 1, "stone_brick_stairs[facing=%s,half=bottom]" % face); s(xw, 2, z0 + 2, "stone_brick_stairs[facing=%s,half=bottom]" % face)
        s(xw, 2, z0 + 4, A + "metal_barrel[facing=up]"); s(xw, 3, z0 + 4, A + "metal_barrel[facing=up]") if z0 % 12 == 8 else None
        s(xw + (1 if xw == 2 else -1), 2, z0 + 4, A + "rusty_barrel[facing=up]")
    f(xp1, 2, 7, xp2, 4, 7, CIN)
# a pillar of the wall, one per partition line on the nave side
for z in (7, 13, 19, 25, 31):
    for x in (7, 31): f(x, 2, z, x, 11, z, CH)
# ---- the control gantry, north-east: floor y=5 (foot 6), a rail, a stair up from the south, the console
f(22, 5, 2, 33, 5, 6, SC)
for x in (22, 33): f(x, 2, 6, x, 4, 6, CH)
f(22, 6, 6, 33, 6, 6, "iron_bars"); f(22, 6, 2, 22, 6, 6, "iron_bars")
for i, z in enumerate(range(10, 6, -1)):
    s(33, 2 + i, z, ST + "[facing=south,half=bottom]")
    if i: f(33, 2, z, 33, 1 + i, z, R)
air(33, 6, 6, 33, 6, 6)
for x in range(25, 31):
    s(x, 6, 2, "lectern[facing=south,has_book=false]") if x in (25, 29) else s(x, 6, 2, "redstone_lamp[lit=%s]" % ("true" if x == 27 else "false"))
s(27, 7, 2, "iron_bars"); s(26, 6, 4, "chain[axis=y]") if False else None
f(30, 2, 3, 30, 4, 3, "air") if False else None
# ---- the south-west cave-in (hand drawn heights), uranium ore, sulfur, a seep
H = {26: (3, 2, 1, 0, 0, 0), 27: (4, 3, 2, 1, 0, 0), 28: (6, 5, 3, 2, 1, 0), 29: (7, 6, 4, 3, 2, 1), 30: (8, 7, 5, 4, 3, 1), 31: (9, 8, 6, 4, 3, 2), 32: (9, 8, 7, 5, 3, 2), 33: (9, 9, 7, 5, 4, 2), 34: (9, 9, 8, 6, 4, 2), 35: (9, 9, 8, 6, 5, 3), 36: (9, 9, 8, 7, 5, 3)}
for z, hs in H.items():
    for i, h in enumerate(hs):
        x = 2 + i
        for y in range(2, 2 + h): s(x, y, z, ORE if (x * 5 + y * 3 + z) % 17 == 0 else R)
for (x, z) in ((7, 29), (6, 30), (8, 28), (7, 35)): s(x, 2, z, A + "sulfur_cluster[facing=up]")
for (x, z) in ((5, 28), (4, 29)): s(x, 3 + (1 if x == 5 else 2), z, A + "sulfur_bud_large[facing=up]") if False else None
f(3, 8, 29, 6, 11, 36, R)
for (x, z) in ((4, 29), (5, 31), (6, 33)): s(x, 7, z, DRIP)
f(7, 1, 33, 8, 1, 34, ACID); f(7, 0, 33, 8, 0, 34, ACIDR)
# ---- cracked wall: a patch of ore and a spill of waste at the north-west foot
for (x, y, z) in ((2, 6, 18), (2, 4, 20), (36, 7, 12)): s(x, y, z, ORE)
for (x, z) in ((3, 3), (4, 3), (3, 4)): s(x, 2, z, A + "unrefined_waste")
s(3, 3, 3, A + "waste_drum[facing=up]")
# ---- spawn markers on the open floor
for (x, z, c) in ((14, 5, "white"), (24, 34, "white"), (6, 20, "light_gray"), (32, 20, "light_gray"), (19, 12, "black"), (19, 28, "gray"), (16, 20, "cyan"), (22, 20, "yellow")):
    s(x, 2, z, c + "_concrete")
finish(E, OUT)
print("saved", OUT)
