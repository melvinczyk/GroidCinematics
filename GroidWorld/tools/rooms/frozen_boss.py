"""Frozen Prison / flow_boss: THE FROZEN CHAPEL (75 x 28 x 75, gate in the south).
A cruciform chapel the glacier has half swallowed. South: a nave with side aisles (tombs along the aisle walls, a frozen font), an organ loft over the gate reached by a
stair in the nave's south-west corner, the organ's pipes standing up the back of the loft. The crossing under a stepped dome with four piers and a compass inlaid in the
fighting floor; the two transepts (the east one burst by the glacier, the west one with its roof fallen in); north, three broad steps up to the chancel: stalls,
braziers, the altar and the high chair."""
import math, sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools')
from hand_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("frozen", "flow_boss")
s, f, g = E.s, E.fill, E.g
W = "cataclysm:frosted_stone_bricks"; P = "cataclysm:stone_pillar[axis=y]"; T = "cataclysm:stone_tiles"
CP = "cataclysm:chiseled_stone_brick_pillar"; FS = "cataclysm:frosted_stone_brick_stairs"; BS = "cataclysm:black_steel_block"
RAIL = "cataclysm:black_steel_fence"; ICE = "minecraft:packed_ice"; BLUE = "minecraft:blue_ice"
TIP = "cataclysm:pointed_icicle[thickness=tip,vertical_direction=down,waterlogged=false]"
STAIR = "cataclysm:stone_tile_stairs"; SLAB = "cataclysm:stone_tile_slab"
air = lambda *a: f(*a, "air")
f(0, 0, 0, 74, 27, 74, W)
f(0, 1, 0, 74, 1, 74, T)
CX, CZ = 37, 34
# ---- the volumes
for x in range(26, 49):                                  # nave
    dx = abs(x - CX); air(x, 2, 46, x, (17, 17, 17, 16, 16, 15, 15, 14, 14, 13, 13, 13)[dx], 72)
air(18, 2, 46, 25, 8, 72); air(49, 2, 46, 56, 8, 72)     # aisles
for x in range(26, 49):                                  # crossing, with the dome
    for z in range(23, 46):
        r = math.hypot(x - CX, z - CZ); h = 13 + int(13 * (1 - r / 16.3)) if r <= 16.3 else 13
        air(x, 2, z, x, h, z)
for (x1, x2) in ((2, 25), (49, 72)):                     # transepts
    for z in range(26, 43):
        dz = abs(z - CZ); top = 15 if dz <= 2 else 14 if dz <= 4 else 13 if dz <= 6 else 12
        air(x1, 2, z, x2, top, z)
for x in range(30, 45):                                  # chancel
    dx = abs(x - CX); air(x, 2, 2, x, 19 if dx <= 1 else 18 if dx <= 3 else 17 if dx <= 5 else 16, 22)
air(30, 2, 23, 44, 13, 25)                               # chancel mouth open to the crossing
# ---- gate and narthex
gz = 74
air(36, 2, gz, 38, 5, gz); air(35, 2, gz - 1, 39, 6, gz - 1); f(36, 1, gz, 38, 1, gz, T); f(35, 1, gz - 1, 39, 1, gz - 1, T)
s(35, 6, gz - 1, FS + "[facing=east,half=top]"); s(39, 6, gz - 1, FS + "[facing=west,half=top]"); f(35, 7, gz - 1, 39, 7, gz - 1, CP + "[axis=x]")
put_jigsaws(E, jig)
# ---- the organ loft over the gate: floor foot 9, a rail, pipes; the stair up from the nave's south-west corner
f(26, 8, 66, 48, 8, 72, T); f(26, 9, 66, 48, 9, 66, RAIL)
for (x, z) in ((26, 66), (48, 66), (31, 66), (43, 66)): f(x, 2, z, x, 7, z, P)
f(26, 7, 66, 48, 7, 66, "cataclysm:stone_pillar[axis=x]")
for i, z in enumerate(range(59, 66)):
    s(27, 2 + i, z, STAIR + "[facing=north,half=bottom]")
    if i: f(27, 2, z, 27, 1 + i, z, W)
f(26, 2, 59, 26, 7, 65, "air") if False else None
air(27, 9, 66, 27, 9, 66)
s(26, 9, 66, "air")
for k, x in enumerate(range(30, 45)):                    # the pipes
    h = (4, 6, 8, 9, 10, 9, 8, 6, 4, 6, 8, 9, 10, 9, 8)[k]
    f(x, 9, 72, x, 8 + h, 72, "iron_bars" if k % 2 else P)
    s(x, 8 + h, 72, CP + "[axis=y]") if k % 2 == 0 else None
f(29, 9, 72, 29, 16, 72, P); f(45, 9, 72, 45, 16, 72, P)
for z in (68,):
    f(37, 15, z, 37, 17, z, "chain[axis=y]"); s(37, 14, z, "soul_lantern[hanging=true]")
# ---- the nave arcade, hanging lanterns, tombs along the aisle walls, the frozen font
for z in (50, 56, 62, 68):
    for x in (25, 49): f(x, 2, z, x, 8, z, P); s(x, 2, z, CP + "[axis=y]"); s(x, 8, z, CP + "[axis=y]")
for x in (25, 49): f(x, 8, 47, x, 8, 71, "cataclysm:stone_pillar[axis=z]")
for z in (50, 56, 62):
    f(37, 15, z, 37, 17, z, "chain[axis=y]"); s(37, 14, z, "soul_lantern[hanging=true]")
for z in (48, 54, 60):                                   # tombs, west aisle wall and east aisle wall
    for (x, face) in ((18, 4), (56, 12)):
        f(x, 2, z, x, 2, z + 3, BS); f(x, 3, z, x, 3, z + 3, SLAB + "[type=bottom]")
        s(x, 4, z + 1, "skeleton_skull[rotation=%d]" % face)
s(18, 4, 61, "air")
for z in (48, 54, 60): pass
for (x, z) in ((22, 52), (22, 53), (23, 52), (23, 53)): s(x, 2, z, "stone_bricks")             # the font
s(22, 3, 52, ICE); s(23, 3, 52, ICE); s(22, 3, 53, ICE); s(23, 3, 53, BLUE)
for (x, z) in ((21, 52), (21, 53), (24, 52), (24, 53), (22, 51), (23, 51), (22, 54), (23, 54)): s(x, 2, z, CP + "[axis=y]") if (x, z) in ((21, 52), (24, 53)) else s(x, 2, z, SLAB + "[type=bottom]")
# ---- crossing: four piers, beams, the compass, lanterns from the dome
for (x, z) in ((26, 23), (47, 23), (26, 44), (47, 44)):
    f(x, 2, z, x + 1, 15, z + 1, P); f(x, 2, z, x + 1, 2, z + 1, CP + "[axis=y]"); f(x, 15, z, x + 1, 15, z + 1, CP + "[axis=y]")
f(26, 16, 23, 48, 16, 23, "cataclysm:stone_pillar[axis=x]"); f(26, 16, 45, 48, 16, 45, "cataclysm:stone_pillar[axis=x]")
f(26, 16, 23, 26, 16, 45, "cataclysm:stone_pillar[axis=z]"); f(48, 16, 23, 48, 16, 45, "cataclysm:stone_pillar[axis=z]")
for z in range(24, 45):
    for x in range(27, 48):
        r = math.hypot(x - CX, z - CZ)
        if 8.0 <= r <= 9.2 or (x == CX and r <= 9.2) or (z == CZ and r <= 9.2) or r <= 2.4: s(x, 1, z, "stone_bricks")
s(CX, 1, CZ, CP + "[axis=y]")
for dx, dz in ((0, 0), (1, 1), (-1, -1), (1, -1), (-1, 1)):
    pass
for (x, z) in ((CX - 9, CZ - 9), (CX + 9, CZ - 9), (CX - 9, CZ + 9), (CX + 9, CZ + 9)):
    top = 13 + int(13 * (1 - math.hypot(x - CX, z - CZ) / 16.3)) - 0
    f(x, top - 2, z, x, top, z, "chain[axis=y]"); s(x, top - 3, z, "soul_lantern[hanging=true]")
# ---- chancel: broad steps, stalls, braziers, altar, the high chair
f(30, 2, 2, 44, 4, 19, T)
for x in range(30, 45):
    s(x, 2, 22, STAIR + "[facing=south,half=bottom]")
    f(x, 2, 21, x, 2, 21, T); s(x, 3, 21, STAIR + "[facing=south,half=bottom]")
    f(x, 2, 20, x, 3, 20, T); s(x, 4, 20, STAIR + "[facing=south,half=bottom]")
f(31, 4, 20, 31, 4, 20, T) if False else None
for z in range(8, 17):
    s(31, 5, z, FS + "[facing=east,half=bottom]"); s(43, 5, z, FS + "[facing=west,half=bottom]")
for z in range(8, 17, 4): pass
f(30, 5, 7, 30, 9, 17, "air") if False else None
for x in (30, 44): f(x, 5, 8, x, 5, 16, "cataclysm:stone_tile_slab[type=top]") if False else None
for (x, z) in ((31, 19), (43, 19)): s(x, 5, z, CP + "[axis=y]"); s(x, 6, z, "soul_campfire[facing=south,lit=true,signal_fire=false,waterlogged=false]")
f(36, 5, 10, 38, 5, 10, BS); f(36, 6, 10, 38, 6, 10, SLAB + "[type=bottom]"); s(36, 7, 10, "candle[candles=4,lit=false]"); s(38, 7, 10, "candle[candles=2,lit=false]")
f(37, 5, 3, 37, 9, 3, BS); f(36, 5, 3, 36, 7, 3, BS); f(38, 5, 3, 38, 7, 3, BS); s(37, 10, 3, CP + "[axis=y]")
s(37, 5, 4, STAIR + "[facing=south,half=bottom]"); s(36, 5, 4, SLAB + "[type=bottom]"); s(38, 5, 4, SLAB + "[type=bottom]")
for x in (33, 41):                                       # lit lancets in the chancel's side walls and back
    pass
for z in (5, 9, 13, 17):
    for x in (30, 44):
        air(x - (1 if x == 30 else -1), 7, z, x - (1 if x == 30 else -1), 12, z)
        s(x - (1 if x == 30 else -1), 6, z, W); s(x - (1 if x == 30 else -1), 7, z, "soul_lantern[hanging=false]")
for x in (33, 35, 39, 41): air(x, 7, 1, x, 12, 1); s(x, 6, 1, W); s(x, 7, 1, "soul_lantern[hanging=false]")
# ---- the east transept burst by the glacier (hand drawn), the west transept's fallen roof
H = {27: (0, 1, 2, 3, 3, 4), 28: (0, 2, 3, 4, 5, 5), 29: (1, 3, 5, 6, 7, 7), 30: (1, 4, 6, 8, 9, 9), 31: (2, 4, 7, 9, 10, 10), 32: (2, 5, 8, 10, 11, 11),
     33: (2, 5, 8, 10, 11, 12), 34: (2, 5, 8, 10, 11, 12), 35: (2, 4, 7, 9, 11, 11), 36: (1, 4, 6, 8, 9, 10), 37: (1, 3, 5, 6, 7, 8), 38: (0, 2, 4, 5, 6, 6), 39: (0, 1, 3, 3, 4, 4), 40: (0, 0, 1, 2, 2, 3)}
for z, hs in H.items():
    for i, h in enumerate(hs):
        x = 67 + i
        if x > 72: continue
        for y in range(2, 2 + h): s(x, y, z, BLUE if h >= 9 else ICE)
        if 0 < h <= 3: s(x, 2 + h, z, "snow[layers=2]")
for z in range(28, 41):
    for x in (73, 74): f(x, 2, z, x, 12, z, BLUE if 31 <= z <= 36 else ICE)
for (x, z) in ((70, 31), (71, 33), (69, 35), (72, 30), (68, 37)): s(x, 13, z, TIP)
f(66, 13, 30, 72, 15, 38, ICE)
for (x, z) in ((64, 30), (64, 38), (63, 34)): s(x, 2, z, SLAB + "[type=bottom]")
# west transept: the roof fell, ice and rubble, a drift
f(8, 13, 29, 14, 14, 37, ICE); f(9, 12, 30, 13, 12, 36, BLUE)
for (x, z) in ((9, 31), (11, 33), (13, 35), (10, 36), (12, 30)): s(x, 11, z, TIP)
for (x, z, h) in ((10, 32, 3), (11, 32, 4), (12, 32, 3), (10, 33, 4), (11, 33, 5), (12, 33, 4), (11, 34, 4), (10, 34, 3), (12, 34, 3), (11, 35, 2)):
    f(x, 2, z, x, h + 1, z, ICE)
    s(x, h + 2, z, "snow[layers=3]")
for (x, z, st) in ((14, 31, FS + "[facing=east,half=bottom]"), (15, 35, SLAB + "[type=bottom]"), (16, 33, "cataclysm:frosted_stone_brick_slab[type=bottom]"), (14, 36, FS + "[facing=north,half=bottom]")):
    s(x, 2, z, st)
f(17, 2, 33, 21, 2, 33, "cataclysm:stone_pillar[axis=x]"); f(22, 2, 34, 23, 2, 34, "cataclysm:chiseled_stone_brick_pillar[axis=x]")
# ---- rose windows at the transept ends: a ring of chiselled stone round blue ice, cold light
for (xw, d) in ((2, 1), (72, -1)):
    zc = CZ
    for z in range(zc - 5, zc + 6):
        for y in range(5, 14):
            r = math.hypot(z - zc, y - 9)
            if r <= 3.5: s(xw, y, z, BLUE) if xw == 2 else None
            elif r <= 4.6 and xw == 2: s(xw, y, z, CP + "[axis=x]")
for y in range(3, 12): s(1, y, CZ - 1, "soul_lantern[hanging=false]") if False else None
for z in (28, 40): f(3, 2, z, 3, 12, z, P) if False else None
# ---- columns standing in the transepts, markers
for (x, z) in ((10, 28), (10, 40), (20, 28), (20, 40), (64, 28), (64, 40), (54, 28), (54, 40)):
    top = 11
    f(x, 2, z, x, top, z, P); s(x, 2, z, CP + "[axis=y]"); s(x, top, z, CP + "[axis=y]")
for (k, c) in enumerate(("white", "white", "light_gray", "light_gray", "black", "gray", "cyan", "yellow")):
    x = CX + int(round(12 * math.cos(math.radians(k * 45 + 10)))); z = CZ + int(round(12 * math.sin(math.radians(k * 45 + 10))))
    s(x, 2, z, c + "_concrete")
finish(E, OUT)
print("saved", OUT)
