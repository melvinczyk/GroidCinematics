"""Frozen Prison / flow_guardian: THE WARDENS' HALL (45 x 17 x 45, one gate in the south).
The wardens' dining hall and court: a long table laid for a feast that froze mid-meal, benches either side with what is left of the diners; two galleries over the
side aisles, reached by stairs from the south, their under-aisles cut into cells (bars, cots, chains); at the north end the warden's high chair on a dais with
braziers and tall lit slits; the roof has come down in the north-east and brought the glacier with it (ice hung from the vault, a drift on the floor), a column
of the arcade has fallen across the east aisle."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools')
from hand_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("frozen", "flow_guardian")
s, f, g = E.s, E.fill, E.g
W = "cataclysm:frosted_stone_bricks"; P = "cataclysm:stone_pillar[axis=y]"; T = "cataclysm:stone_tiles"
CP = "cataclysm:chiseled_stone_brick_pillar"; FS = "cataclysm:frosted_stone_brick_stairs"; BS = "cataclysm:black_steel_block"
RAIL = "cataclysm:black_steel_fence"; ICE = "minecraft:packed_ice"; BLUE = "minecraft:blue_ice"
TIP = "cataclysm:pointed_icicle[thickness=tip,vertical_direction=down,waterlogged=false]"
air = lambda *a: f(*a, "air")
f(0, 0, 0, 44, 16, 44, W)
f(0, 1, 0, 44, 1, 44, T)
C = 22
# ---- carve: the nave stepped up to a crown, the aisles with their galleries
for x in range(2, 43):
    dx = abs(x - C)
    if dx <= 13:
        top = 15 if dx <= 2 else 14 if dx <= 4 else 13 if dx <= 6 else 12
        air(x, 2, 6, x, top, 42)
    else:
        air(x, 2, 6, x, 5, 42); air(x, 7, 6, x, 11, 31); air(x, 2, 32, x, 11, 42)
air(2, 2, 2, 42, 11, 5)                                               # north end: dais zone, one height
air(14, 12, 2, 30, 13, 5)
for x in (9, 35): air(x, 2, 6, x, 11, 42)
# ---- gate, arched, with flanking pilasters and a skull on each
air(21, 2, 44, 23, 5, 44); air(20, 2, 43, 24, 6, 43); f(21, 1, 44, 23, 1, 44, T); f(20, 1, 43, 24, 1, 43, T)
s(20, 6, 43, FS + "[facing=east,half=top]"); s(24, 6, 43, FS + "[facing=west,half=top]"); f(20, 7, 43, 24, 7, 43, CP + "[axis=x]")
for x in (19, 25): f(x, 2, 42, x, 7, 42, P); s(x, 2, 42, CP + "[axis=y]"); s(x, 8, 42, "skeleton_skull[rotation=8]")
put_jigsaws(E, jig)
# ---- the arcade: columns, the gallery edge beam and rail
for z in (10, 16, 22, 28, 34):
    for x in (9, 35):
        f(x, 2, z, x, 11, z, P); s(x, 2, z, CP + "[axis=y]"); s(x, 11, z, CP + "[axis=y]")
for x in (9, 35):
    f(x, 6, 7, x, 6, 31, "cataclysm:stone_pillar[axis=z]"); f(x, 7, 7, x, 7, 31, RAIL)
for x in (9, 35):
    for z in (10, 16, 22, 28, 34): s(x, 7, z, P)
# galleries: floors y=6 (foot 7), stairs from the south end
for (x1, x2) in ((2, 8), (36, 42)):
    f(x1, 6, 6, x2, 6, 31, T)
for (xs, face_step) in ((3, 1), (41, 1)):
    for i, z in enumerate(range(36, 31, -1)):
        s(xs, 2 + i, z, FS + "[facing=south,half=bottom]")
        if i: f(xs, 2, z, xs, 1 + i, z, W)
# ---- the warden's dais and chair
f(14, 2, 2, 30, 3, 5, T)
for x in range(17, 28): s(x, 2, 6, "cataclysm:stone_tile_stairs[facing=south,half=bottom]")
f(14, 2, 6, 16, 2, 6, T); f(28, 2, 6, 30, 2, 6, T)
s(22, 4, 4, "cataclysm:stone_tile_stairs[facing=south,half=bottom]")
f(22, 4, 3, 22, 7, 3, BS); f(21, 4, 3, 21, 5, 3, BS); f(23, 4, 3, 23, 5, 3, BS); s(22, 8, 3, CP + "[axis=y]")
s(21, 4, 4, "cataclysm:stone_tile_slab[type=bottom]"); s(23, 4, 4, "cataclysm:stone_tile_slab[type=bottom]")
for (x, z) in ((17, 3), (27, 3), (17, 5), (27, 5)):
    s(x, 4, z, CP + "[axis=y]"); s(x, 5, z, "soul_campfire[facing=south,lit=true,signal_fire=false,waterlogged=false]")
for x in (16, 19, 25, 28):                                              # tall lit slits in the north wall
    air(x, 5, 1, x, 9, 1); s(x, 4, 1, W); s(x, 5, 1, "soul_lantern[hanging=false]"); s(x, 10, 1, FS + "[facing=south,half=top]") if False else None
for x in (3, 41): pass
f(14, 4, 2, 14, 11, 2, P); f(30, 4, 2, 30, 11, 2, P)
# ---- the feast: table, benches, what the diners left; the ice has taken the south end
for z in range(16, 31):
    for x in (21, 23): pass
    s(22, 3, z, "spruce_slab[type=top]"); s(21, 3, z, "spruce_slab[type=top]"); s(23, 3, z, "spruce_slab[type=top]")
for z in (16, 20, 24, 28, 30):
    for x in (21, 23): s(x, 2, z, "spruce_fence")
for z in (16, 20, 24, 28, 30): s(22, 2, z, "spruce_fence")
for z in range(16, 31):
    s(19, 2, z, "spruce_slab[type=bottom]"); s(25, 2, z, "spruce_slab[type=bottom]")
for z in (18, 24, 29): s(22, 4, z, "candle[candles=3,lit=false]")
for (x, z) in ((21, 21), (23, 26), (22, 17)): s(x, 4, z, "decorated_pot[facing=north]")
for (x, z) in ((19, 20), (25, 23), (19, 26)): s(x, 3, z, "skeleton_skull[rotation=%d]" % (4 if x == 19 else 12))
for (x, z) in ((19, 19), (25, 24), (19, 25)): s(x, 3, z, "bone_block[axis=y]") if (x, z) == (25, 24) else None
s(25, 2, 20, "air"); s(25, 2, 20, "bone_block[axis=z]")
# ice over the south end of the table
for (x, z, h) in ((19, 27, 2), (19, 28, 3), (19, 29, 3), (20, 28, 4), (20, 29, 4), (21, 29, 5), (22, 29, 5), (22, 30, 5), (23, 29, 5), (24, 28, 4), (25, 28, 3), (25, 29, 3), (21, 30, 4), (23, 30, 4), (21, 28, 4), (23, 28, 4), (22, 28, 4)):
    f(x, 4 if (x, z) != (22, 29) else 4, z, x, h + 1, z, ICE) if False else None
for (x, z, h) in ((20, 28, 4), (20, 29, 4), (21, 29, 5), (22, 29, 5), (23, 29, 5), (24, 28, 4), (22, 30, 5), (21, 30, 4), (23, 30, 4), (22, 28, 5)):
    f(x, 4, z, x, h, z, ICE)
for (x, z) in ((19, 28), (19, 29), (25, 28)): f(x, 3, z, x, 4, z, ICE)
for (x, z) in ((21, 31), (22, 31), (23, 31), (20, 30)): s(x, 2, z, "snow[layers=2]")
# the floor round the table: one calm border
for x in range(16, 29): s(x, 1, 14, "stone_bricks"); s(x, 1, 32, "stone_bricks")
for z in range(14, 33): s(16, 1, z, "stone_bricks"); s(28, 1, z, "stone_bricks")
put_jigsaws(E, jig)
# ---- cells under the galleries
for (xf, xb, xd, face) in ((5, 2, 3, "east"), (39, 42, 41, "west")):
    for z0 in (8, 14, 20, 26):
        for z in range(z0, z0 + 4):
            if z in (z0 + 1,) and False: continue
            if z != z0 + 1: f(xf, 2, z, xf, 5, z, "iron_bars")
            else: f(xf, 4, z, xf, 5, z, "iron_bars")
        f(min(xb, xf), 2, z0 + 4, max(xb, xf), 5, z0 + 4, W)
        # cot and a chain
        cx = 3 if xb == 2 else 41
        s(cx, 2, z0 + 3, "spruce_slab[type=bottom]"); s(cx + (1 if xb == 2 else -1), 2, z0 + 3, "spruce_slab[type=bottom]")
        s(cx, 5, z0 + 1, "chain[axis=y]"); s(cx, 4, z0 + 1, "chain[axis=y]")
for (x, z, k) in ((3, 9, "skull"), (41, 15, "skull"), (3, 21, "lamp"), (41, 27, "lamp"), (3, 27, "bones")):
    if k == "skull": s(x, 2, z, "skeleton_skull[rotation=%d]" % (4 if x == 3 else 12))
    if k == "lamp": s(x, 2, z, "soul_lantern[hanging=false]")
    if k == "bones": s(x, 2, z, "bone_block[axis=x]")
# east cells filled by the glacier where the roof came down
for z in range(8, 20):
    for x in (36, 37, 38): pass
# ---- the roof fall, north-east: hung mass, icicles, and a drift on the floor
for x in range(27, 35):
    for z in range(7, 15):
        d = ((x - 31) ** 2 + (z - 10) ** 2) ** 0.5
        if d <= 4.6:
            top = 15 if abs(x - C) <= 2 else 14 if abs(x - C) <= 4 else 13 if abs(x - C) <= 6 else 12
            for y in range(top - 2, top + 1): s(x, y, z, BLUE if y == top else ICE)
            if d <= 2.5: s(x, top - 3, z, TIP)
H = {10: (0, 1, 2, 2, 1), 11: (1, 2, 3, 3, 2), 12: (1, 3, 4, 4, 2), 13: (1, 2, 3, 3, 1), 14: (0, 1, 1, 1, 0)}
for z, hs in H.items():
    for i, h in enumerate(hs):
        x = 28 + i
        if h:
            for y in range(2, 2 + h): s(x, y, z, ICE)
            s(x, 2 + h, z, "snow[layers=3]")
for (x, z) in ((26, 11), (32, 15), (27, 14)): s(x, 2, z, "cataclysm:frosted_stone_brick_slab[type=bottom]")
s(33, 2, 12, FS + "[facing=west,half=bottom]")
# the east gallery broken open under the fall
for x in range(36, 40):
    for z in range(8, 12): s(x, 6, z, "air")
for (x, z) in ((37, 9), (38, 10), (36, 11)): s(x, 7, z, ICE); s(x, 6, z, ICE)
# ---- a fallen arcade column in the east aisle
for y in range(4, 12): s(35, y, 28, "air")
s(35, 3, 28, FS + "[facing=east,half=top]"); s(35, 2, 28, CP + "[axis=y]")
s(35, 7, 28, "air")
f(36, 2, 29, 40, 2, 29, "cataclysm:stone_pillar[axis=x]"); f(41, 2, 30, 42, 2, 30, "cataclysm:chiseled_stone_brick_pillar[axis=x]")
s(35, 6, 27, "air"); s(35, 6, 28, "air"); s(35, 6, 29, "air")
# ---- lanterns on chains from the crown
for z in (12, 20, 28, 36):
    f(22, 13, z, 22, 15, z, "chain[axis=y]"); s(22, 12, z, "soul_lantern[hanging=true]")
# ---- wall pilasters in the aisles and the south
for z in (10, 16, 22, 28, 34):
    for x in (2, 42): f(x, 2, z, x, 5, z, P)
# ---- markers
for (x, z, c) in ((14, 14, "white"), (30, 22, "white"), (14, 34, "light_gray"), (30, 36, "light_gray"), (14, 24, "black"), (30, 14, "gray"), (18, 10, "cyan"), (26, 38, "yellow")):
    s(x, 2, z, c + "_concrete")
finish(E, OUT)
print("saved", OUT)
