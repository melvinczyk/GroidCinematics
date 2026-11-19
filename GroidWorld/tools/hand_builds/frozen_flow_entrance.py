"""Frozen Intake Hall (frozen/delve/flow_entrance), built by hand (docs/delve/ROOM_AUDIT.md).
Story: where the prison took new prisoners in. Four gates under a cross vault on four piers; at the crossing the warders' counter
round a caged soul fire. Each corner is one step of intake: the holding pen (NW), the shackling bench with the smith's anvil (NE),
the wash with its frozen trough (SW), the confiscated belongings (SE), where the vault has cracked and snow comes in.
Run from GroidWorld/: python tools/hand_builds/frozen_flow_entrance.py <template with the jigsaws> <out.nbt>"""
import sys, os; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
jig = {p: (R.b[p], R.nbt.get(p)) for p, (n, _) in R.b.items() if n.endswith("jigsaw")}
R.b.clear(); R.nbt.clear()

SB = "stone_bricks"; FB = "cataclysm:frosted_stone_bricks"; TI = "cataclysm:stone_tiles"
PIL = "cataclysm:stone_pillar"; CP = "cataclysm:chiseled_stone_brick_pillar"
TIP = "cataclysm:pointed_icicle[thickness=tip,vertical_direction=down,waterlogged=false]"
BSF = "cataclysm:black_steel_fence"
LO, HI, C = 3, 25, 14

for x in range(1, 28):
    for z in range(1, 28):
        s(x, 11, z, SB)
        if LO <= x <= HI and LO <= z <= HI:
            s(x, 1, z, TI)
            for y in range(2, 11): s(x, y, z, "air")
        else:
            for y in range(1, 11): s(x, y, z, SB)
frost = [2, 3, 2, 4, 3]
for i in range(LO, HI + 1):
    for y in range(2, 2 + frost[(i // 5) % 5]):
        for (x, z) in ((i, 2), (i, 26), (2, i), (26, i)): s(x, y, z, FB)
# a runner of polished andesite on the four gate axes, worn
for i in range(0, 29):
    for c in (13, 14, 15):
        if LO <= i <= HI: s(i, 1, c, "polished_andesite"); s(c, 1, i, "polished_andesite")
# gates: 3 wide, 4 high, framed by piers and a lintel out to the room's edge
for (cells, jambs, lint) in (
        ([(x, z) for x in (0, 1, 2) for z in (13, 14, 15)], [(x, z) for x in (0, 1, 2) for z in (12, 16)], [(x, z) for x in (0, 1, 2) for z in (13, 14, 15)]),
        ([(x, z) for x in (26, 27, 28) for z in (13, 14, 15)], [(x, z) for x in (26, 27, 28) for z in (12, 16)], None),
        ([(x, z) for z in (0, 1, 2) for x in (13, 14, 15)], [(x, z) for z in (0, 1, 2) for x in (12, 16)], None),
        ([(x, z) for z in (26, 27, 28) for x in (13, 14, 15)], [(x, z) for z in (26, 27, 28) for x in (12, 16)], None)):
    for (x, z) in cells:
        s(x, 1, z, "polished_andesite"); s(x, 6, z, SB)
        for y in range(2, 6): s(x, y, z, "air")
    for (x, z) in jambs:
        for y in range(1, 7): s(x, y, z, SB)
for p, (b, nb) in jig.items():
    R.b[p] = b
    if nb is not None: R.nbt[p] = nb
for c in (12, 16):
    for (x, z) in ((3, c), (25, c), (c, 3), (c, 25)):
        for y in range(2, 6): s(x, y, z, CP + "[axis=y]")
        s(x, 6, z, CP + "[axis=y]")
for c in (13, 14, 15):
    for (x, z, f) in ((3, c, "west"), (25, c, "east"), (c, 3, "north"), (c, 25, "south")):
        s(x, 6, z, "stone_brick_stairs[facing=%s,half=top]" % f)

# four piers at the crossing, a beam over each gate axis and round the crossing, haunches
P = (9, 19)
for x in P:
    for z in P:
        s(x, 1, z, TI)
        for y in range(2, 8): s(x, y, z, PIL + "[axis=y]")
        s(x, 8, z, CP + "[axis=y]")
        for y in (9, 10): s(x, y, z, SB)
for c in P:
    for i in range(LO, HI + 1):
        s(i, 10, c, PIL + "[axis=x]"); s(c, 10, i, PIL + "[axis=z]")
    for (x, z) in ((c, LO), (c, HI), (LO, c), (HI, c)):
        for y in range(2, 10): s(x, y, z, PIL + "[axis=y]")
for x in P:
    for z in P:
        for d, (dx, dz) in H.VEC.items():
            s(x + dx, 9, z + dz, "stone_brick_stairs[facing=%s,half=top]" % H.OPP[d])

# the counter round the caged fire at the crossing: four L-shaped desks with the corners open
fire = (14, 14)
s(14, 1, 14, "polished_andesite"); s(14, 2, 14, "soul_campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")
for (dx, dz) in ((-1, -1), (1, -1), (-1, 1), (1, 1)):
    s(14 + dx, 2, 14 + dz, BSF); s(14 + dx, 3, 14 + dz, BSF)
for (dx, dz) in ((0, -1), (0, 1), (-1, 0), (1, 0)):
    s(14 + dx, 3, 14 + dz, BSF)
for (dx, dz) in ((-1, -1), (1, -1), (-1, 1), (1, 1), (0, -1), (0, 1), (-1, 0), (1, 0), (0, 0)):
    s(14 + dx, 4, 14 + dz, "cataclysm:stone_tile_slab[type=bottom,waterlogged=false]")
for y in range(5, 10): s(14, y, 14, "chain[axis=y]")
s(14, 10, 14, PIL + "[axis=x]")
for (x, z, f) in [(11, 12, "south"), (12, 11, "east"), (16, 11, "west"), (17, 12, "south"),
                  (11, 16, "north"), (12, 17, "east"), (16, 17, "west"), (17, 16, "north")]:
    s(x, 2, z, "spruce_stairs[facing=%s,half=top]" % f)
s(11, 3, 12, "dungeonnowloading:book_pile[pile=2]"); s(17, 3, 16, "candle[candles=2,lit=true,waterlogged=false]")
s(16, 3, 11, "soul_lantern[hanging=false,waterlogged=false]"); s(12, 3, 17, "dungeonnowloading:book_pile[pile=1]")
s(12, 2, 10, "spruce_stairs[facing=north,half=bottom]"); s(18, 2, 16, "spruce_stairs[facing=east,half=bottom]")

# NW: the holding pen, black steel bars on a stone curb, the gate hung open, straw and a slop bucket
for x in range(4, 9):
    for z in range(4, 9):
        if x in (4, 8) or z in (4, 8):
            if not (x == 4 or z == 4): s(x, 1, z, SB)
for x in range(5, 9): s(x, 2, 8, BSF); s(x, 3, 8, BSF)
for z in range(4, 8): s(8, 2, z, BSF); s(8, 3, z, BSF)
for (x, z) in [(6, 8), (8, 6)]: s(x, 2, z, "air"); s(x, 3, z, "air")
for x in range(5, 9): s(x, 4, 8, "cataclysm:stone_tile_slab[type=bottom,waterlogged=false]")
for z in range(4, 8): s(8, 4, z, "cataclysm:stone_tile_slab[type=bottom,waterlogged=false]")
s(4, 2, 4, "hay_block[axis=x]"); s(5, 2, 4, "hay_block[axis=z]"); s(4, 2, 5, "white_carpet")
s(6, 2, 4, "cauldron"); s(5, 2, 6, "skeleton_skull[rotation=9]"); s(4, 2, 7, "snow[layers=1]")
s(7, 2, 9, "spruce_trapdoor[facing=south,half=bottom,open=true,powered=false,waterlogged=false]")

# NE: the shackling bench, chains from rings on the wall, the anvil and spare irons
for x in (21, 23):
    s(x, 6, 3, "stone_brick_stairs[facing=north,half=top]")
    for y in (3, 4, 5): s(x, y, 3, "chain[axis=y]")
for x in range(20, 25): s(x, 2, 4, "stone_brick_slab[type=bottom]")
s(22, 2, 7, "anvil[facing=east]"); s(23, 2, 7, "chain[axis=x]"); s(24, 2, 8, "chain[axis=z]")
s(24, 2, 6, "barrel[facing=up,open=false]"); s(24, 3, 6, "chain[axis=x]")
s(21, 2, 8, "smithing_table")

# SW: the wash, a stone trough frozen solid, cauldrons, a drain grate
for x in range(4, 9):
    s(x, 2, 24, "stone_brick_slab[type=bottom]") if x in (4, 8) else s(x, 1, 24, "packed_ice")
    if x not in (4, 8): s(x, 2, 24, "air")
for x in range(4, 9): s(x, 2, 25, "stone_brick_stairs[facing=north,half=bottom]")
s(5, 1, 24, "blue_ice"); s(6, 2, 24, "cataclysm:pointed_icicle[thickness=tip,vertical_direction=up,waterlogged=false]")
s(4, 2, 21, "cauldron"); s(4, 2, 20, "cauldron")
for (x, z) in [(6, 20), (7, 20)]: s(x, 1, z, "iron_trapdoor[facing=north,half=top,open=false,powered=false,waterlogged=false]"); s(x, 0, z, "mud")
s(5, 2, 22, "snow[layers=1]")

# SE: confiscated belongings, the vault cracked over them and snow come in
for (x, z) in [(24, 24), (24, 23), (23, 24)]: s(x, 2, z, "barrel[facing=up,open=false]")
s(24, 3, 24, "barrel[facing=north,open=false]")
s(22, 2, 25, "decorated_pot[facing=north,cracked=false,waterlogged=false]"); s(21, 2, 25, "dungeonnowloading:book_pile[pile=2]")
s(25, 2, 21, "chest[facing=west,type=single,waterlogged=false]")
for (x, z) in [(21, 21), (22, 21), (21, 22)]: s(x, 11, z, "air")
s(22, 11, 22, "packed_ice"); s(20, 11, 21, "cracked_stone_bricks"); s(21, 11, 23, "cracked_stone_bricks")
for (x, z) in [(21, 21), (22, 21), (21, 22)]: s(x, 12 - 1, z, "packed_ice")
s(21, 10, 22, TIP); s(22, 10, 21, TIP)
for (x, z, l) in [(21, 21, 4), (22, 21, 3), (21, 22, 3), (20, 22, 2), (22, 22, 2), (21, 20, 1), (23, 21, 1), (20, 21, 2)]:
    s(x, 2, z, "snow[layers=%d]" % l)

# lanterns on chains from the beams, snow at a few wall feet
for (x, z) in [(9, 5), (19, 5), (9, 23), (19, 23), (5, 9), (23, 9), (5, 19), (23, 19)]:
    s(x, 9, z, "chain[axis=y]"); s(x, 8, z, "soul_lantern[hanging=true,waterlogged=false]")
for (x, z, l) in [(3, 11, 2), (25, 4, 1), (11, 25, 1), (25, 18, 2)]:
    s(x, 2, z, "snow[layers=%d]" % l)
# spawn markers
for (x, z, c) in [(11, 7, "white"), (17, 21, "white"), (7, 13, "light_gray"), (21, 15, "light_gray"),
                  (14, 9, "black"), (14, 19, "gray"), (9, 16, "cyan"), (19, 12, "yellow")]:
    s(x, 2, z, c + "_concrete")

for (x, y, z), (n, pr) in list(R.b.items()):
    if n.endswith("_fence") or n.endswith("iron_bars"):
        p = {}
        for d, (dx, dz) in H.VEC.items():
            o = g(x + dx, y, z + dz)
            p[d] = "true" if (o.endswith(("_fence", "iron_bars", "bricks", "tiles", "pillar", "concrete")) ) else "false"
        p["waterlogged"] = "false"; R.b[(x, y, z)] = (n, p)
E.save(sys.argv[2])
