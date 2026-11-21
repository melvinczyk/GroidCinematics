"""Frozen Prison / flow_entrance: THE INTAKE HALL (29 x 12 x 29, doors W, N, E, S at the middle of each side).
Where the prison took its prisoners in: a clerk's registry counter in the middle under a frame of beams, a guards' gallery along the north wall reached by a stair
from the north-west corner (the north gate runs under it), benches with wall shackles for the ones waiting, the guards' post under the gallery, belongings racks
in the south-east, and the glacier wedged through the south-west corner. Soul light only."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools')
from hand_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("frozen", "flow_entrance")
s, f, g = E.s, E.fill, E.g
W = "cataclysm:frosted_stone_bricks"; P = "cataclysm:stone_pillar[axis=y]"; T = "cataclysm:stone_tiles"
CP = "cataclysm:chiseled_stone_brick_pillar"; FS = "cataclysm:frosted_stone_brick_stairs"; BS = "cataclysm:black_steel_block"
RAIL = "cataclysm:black_steel_fence"
ICE = "minecraft:packed_ice"
TIP = "cataclysm:pointed_icicle[thickness=tip,vertical_direction=down,waterlogged=false]"
air = lambda *a: f(*a, "air")

f(0, 0, 0, 28, 11, 28, W)
air(2, 2, 2, 26, 10, 26)
f(0, 1, 0, 28, 1, 28, T)
# ---- gates, 3 wide in the wall, 5 wide inside, arched; the frame of each is a pilaster either side and a chiselled lintel
for (z0, z1) in ((0, 1), (28, 27)):
    air(13, 2, z0, 15, 5, z0); air(12, 2, z1, 16, 6, z1); f(13, 1, z0, 15, 1, z0, T); f(12, 1, z1, 16, 1, z1, T)
    s(12, 6, z1, FS + "[facing=east,half=top]"); s(16, 6, z1, FS + "[facing=west,half=top]"); f(12, 7, z1, 16, 7, z1, CP + "[axis=x]")
for (x0, x1) in ((0, 1), (28, 27)):
    air(x0, 2, 13, x0, 5, 15); air(x1, 2, 12, x1, 6, 16); f(x0, 1, 13, x0, 1, 15, T); f(x1, 1, 12, x1, 6 - 5, 16, T)
    s(x1, 6, 12, FS + "[facing=south,half=top]"); s(x1, 6, 16, FS + "[facing=north,half=top]"); f(x1, 7, 12, x1, 7, 16, CP + "[axis=z]")
put_jigsaws(E, jig)
# ---- the frame of beams over the registry: four heavy columns, beams between them
for (x, z) in ((9, 9), (19, 9), (9, 19), (19, 19)):
    f(x, 2, z, x, 9, z, P); s(x, 2, z, CP + "[axis=y]"); s(x, 9, z, CP + "[axis=y]")
f(9, 10, 9, 19, 10, 9, "cataclysm:stone_pillar[axis=x]"); f(9, 10, 19, 19, 10, 19, "cataclysm:stone_pillar[axis=x]")
f(9, 10, 9, 9, 10, 19, "cataclysm:stone_pillar[axis=z]"); f(19, 10, 9, 19, 10, 19, "cataclysm:stone_pillar[axis=z]")
for (x, z) in ((14, 9), (14, 19), (9, 14), (19, 14)):
    s(x, 9, z, "chain[axis=y]"); s(x, 8, z, "chain[axis=y]"); s(x, 7, z, "soul_lantern[hanging=true]")
# ---- the registry: a 5 x 5 counter, the clerk's pen inside, open on the south side
for x in range(12, 17):
    for z in range(12, 17):
        if x in (12, 16) or z in (12, 16):
            if (x, z) == (14, 16): continue
            s(x, 2, z, "stone_bricks"); s(x, 3, z, "cataclysm:stone_tile_slab[type=bottom]")
s(13, 2, 13, "stone_brick_stairs[facing=east,half=bottom]")                    # the clerk's stool
s(15, 2, 13, "lectern[facing=south,has_book=true]"); s(13, 4, 12, "candle[candles=3,lit=false]")
s(15, 2, 15, "barrel[facing=up]"); s(14, 2, 15, "chiseled_bookshelf[facing=north]") if False else None
s(13, 2, 15, "barrel[facing=up]"); s(13, 3, 15, "cataclysm:stone_tile_slab[type=bottom]")
s(15, 4, 12, "skeleton_skull[rotation=8]")
s(14, 10, 14, "chain[axis=y]"); s(14, 8, 14, "chain[axis=y]"); s(14, 9, 14, "chain[axis=y]")
s(14, 7, 14, "soul_lantern[hanging=true]")
for z in (14,): pass
# ---- the guards' gallery on the north: columns and a beam, a floor at y=6, a rail, a stair from the north-west
for x in (4, 8, 12, 16, 20, 24):
    f(x, 2, 6, x, 4, 6, P); s(x, 2, 6, CP + "[axis=y]")
f(3, 5, 6, 25, 5, 6, "cataclysm:stone_pillar[axis=x]")
f(3, 6, 2, 25, 6, 6, T)
f(4, 7, 6, 25, 7, 6, RAIL)
for (x, z) in ((6, 2), (22, 2)):                                       # arrow loops in the wall behind the gallery
    air(x, 8, z, x, 9, z)
for i, z in enumerate(range(10, 5, -1)):
    s(3, 2 + i, z, FS + "[facing=south,half=bottom]")
    if i: f(3, 2, z, 3, 1 + i, z, W)
f(3, 2, 6, 3, 5, 6, W) if False else None
for z in range(6, 11): pass
for x in (5, 7, 21, 23): f(x, 8, 2, x, 9, 2, W) if False else None
for x in (8, 20):
    s(x, 10, 3, "chain[axis=y]"); s(x, 9, 3, "chain[axis=y]"); s(x, 8, 3, "soul_lantern[hanging=true]")
# under the gallery: the guards' post, east end
f(19, 2, 3, 23, 2, 3, "air")
s(19, 2, 3, "spruce_fence"); s(23, 2, 3, "spruce_fence"); f(19, 3, 3, 23, 3, 3, "spruce_slab[type=top]")
s(21, 4, 3, "candle[candles=2,lit=false]"); s(20, 4, 3, "air")
s(20, 2, 4, "spruce_slab[type=bottom]"); s(22, 2, 4, "spruce_slab[type=bottom]")
s(25, 2, 2, "barrel[facing=up]"); s(25, 2, 3, "barrel[facing=up]"); s(25, 3, 2, "barrel[facing=up]"); s(25, 2, 4, "chest[facing=west,type=single]")
f(19, 2, 2, 20, 2, 2, "hay_block[axis=x]")
# under the gallery west end: the stair's well, a locked store
f(5, 2, 2, 6, 3, 3, "barrel[facing=up]")
for x in (5, 6): s(x, 4, 2, "iron_bars"); s(x, 4, 3, "iron_bars")
# ---- benches with shackles: west wall south of the door, east wall south of the door
for (xw, face, xc) in ((2, "east", 2), (26, "west", 26)):
    for z in (18, 19, 20, 21): s(xw, 2, z, "stone_brick_stairs[facing=%s,half=bottom]" % face)
    f(xw, 2, 17, xw, 5, 17, P); f(xw, 2, 22, xw, 5, 22, P)
    f(xw, 5, 18, xw, 5, 21, "chain[axis=z]")
    for z in (19, 20): s(xw, 4, z, "chain[axis=y]"); s(xw, 3, z, "chain[axis=y]")
# ---- the belongings racks, south-east: bars cages and chests
for x in (19, 21, 23):
    f(x, 2, 25, x + 1, 4, 25, "iron_bars"); s(x, 2, 24, "chest[facing=north,type=single]")
f(18, 2, 25, 18, 5, 25, P); f(25, 2, 25, 25, 5, 25, P); f(18, 5, 25, 25, 5, 25, "cataclysm:stone_pillar[axis=x]")
s(25, 2, 24, "barrel[facing=up]"); s(25, 2, 23, "barrel[facing=up]")
# ---- floor: the intake line, one tone, from every gate to the counter
f(14, 1, 2, 14, 1, 11, "stone_bricks"); f(14, 1, 17, 14, 1, 26, "stone_bricks"); f(2, 1, 14, 11, 1, 14, "stone_bricks"); f(17, 1, 14, 26, 1, 14, "stone_bricks")
put_jigsaws(E, jig)
# ---- the glacier through the south-west corner (hand drawn heights, x = 2..8, z = 20..26)
H = {21: (3, 2, 1, 0, 0, 0, 0), 22: (4, 3, 2, 1, 0, 0, 0), 23: (6, 5, 3, 2, 1, 0, 0), 24: (7, 5, 4, 3, 2, 1, 0), 25: (8, 6, 5, 4, 3, 2, 1), 26: (8, 7, 5, 4, 3, 2, 1)}
for z, hs in H.items():
    for i, h in enumerate(hs):
        x = 2 + i
        for y in range(2, 2 + h): s(x, y, z, "minecraft:blue_ice" if h >= 6 else ICE)
        if 0 < h <= 3: s(x, 2 + h, z, "snow[layers=%d]" % (5 - h if h < 4 else 1))
for z in range(22, 27):
    for x in (0, 1): f(x, 2, z, x, 9, z, "minecraft:blue_ice" if z in (24, 25) else ICE)
for x in range(2, 7): f(x, 2, 27, x, 9, 27, ICE); f(x, 2, 28, x, 9, 28, ICE)
f(2, 8, 24, 5, 10, 26, ICE)
for (x, z) in ((3, 24), (4, 25), (5, 26), (2, 25)): s(x, 7, z, TIP)
for (x, z) in ((7, 22), (8, 24)): s(x, 2, z, "cataclysm:frosted_stone_brick_slab[type=bottom]")
s(6, 2, 21, FS + "[facing=east,half=bottom]")
# ---- a snow drift at the foot of the north gate, frost on the walls' feet
for (x, z, n) in ((2, 2, 2), (3, 2, 1), (2, 3, 1), (26, 26, 1), (26, 27 - 1, 2), (15, 3, 1)):
    if (x, 2, z) not in E.R.b or g(x, 2, z) == "air": s(x, 2, z, "snow[layers=%d]" % n)
# ---- spawn markers on open floor at foot height
for (x, z, c) in ((11, 11, "white"), (17, 11, "white"), (11, 17, "light_gray"), (17, 17, "light_gray"), (5, 14, "black"), (23, 14, "gray"), (14, 7, "cyan"), (14, 23, "yellow")):
    s(x, 2, z, c + "_concrete")
finish(E, OUT)
print("saved", OUT)
