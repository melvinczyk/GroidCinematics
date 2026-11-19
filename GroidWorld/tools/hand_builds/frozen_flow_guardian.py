"""Frozen Wardens' Hall (frozen/delve/flow_guardian), built by hand (docs/delve/ROOM_AUDIT.md).
Story: the head warden's great hall, where the guardian holds court. A tall nave on two arcades with low aisles; the warden's seat on
a one-step dais under two caged braziers, half taken by the ice; the west aisle the warders' armoury, the east aisle their long table,
whose north end the glacier crushed in. One chandelier still hangs over the nave; the other came down on the runner.
One fighting floor (the dais is a single step). Run from GroidWorld/: python tools/hand_builds/frozen_flow_guardian.py <template> <out>"""
import sys, os; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
jig = {p: (R.b[p], R.nbt.get(p)) for p, (n, _) in R.b.items() if n.endswith("jigsaw")}
R.b.clear(); R.nbt.clear()

SB = "stone_bricks"; FB = "cataclysm:frosted_stone_bricks"; TI = "cataclysm:stone_tiles"
PIL = "cataclysm:stone_pillar"; CP = "cataclysm:chiseled_stone_brick_pillar"; BSF = "cataclysm:black_steel_fence"
TIP = "cataclysm:pointed_icicle[thickness=tip,vertical_direction=down,waterlogged=false]"
TS = "cataclysm:stone_tile_slab[type=bottom,waterlogged=false]"
LO, HI = 3, 41; AW, AE = 12, 32; ROOF = 15; AROOF = 9
PIERS = (10, 18, 26, 34)

def inner(x, z): return LO <= x <= HI and LO <= z <= HI
for x in range(1, 44):
    for z in range(1, 44):
        if inner(x, z):
            s(x, 1, z, TI)
            nave = AW < x < AE
            top = ROOF if nave else AROOF
            for y in range(2, top): s(x, y, z, "air")
            s(x, top, z, SB)
            if not nave:
                pass
        else:
            for y in range(1, AROOF + 1): s(x, y, z, SB)
# clerestory walls over the arcades, closing the nave above the aisle roofs
for z in range(1, 44):
    for x in (AW, AE):
        for y in range(AROOF, ROOF + 1): s(x, y, z, FB if y < ROOF else SB)
for x in range(AW, AE + 1):
    for z in (1, 2, 42, 43):
        for y in range(AROOF, ROOF + 1): s(x, y, z, SB)
# the arcades: piers on x=12 and x=32, open between, an arch head under the aisle roof line
for x in (AW, AE):
    for z in range(LO, HI + 1):
        for y in range(2, AROOF): s(x, y, z, "air")
        s(x, AROOF - 1, z, "stone_brick_slab[type=top]")
    for z in PIERS:
        for y in range(1, AROOF - 1): s(x, y, z, PIL + "[axis=y]")
        s(x, AROOF - 1, z, CP + "[axis=y]")
        for (dz, f) in ((-1, "south"), (1, "north")):
            s(x, AROOF - 2, z + dz, "stone_brick_stairs[facing=%s,half=top]" % f)
    for z in (LO, HI):
        for y in range(2, AROOF): s(x, y, z, PIL + "[axis=y]")
    for z in PIERS:                               # clerestory pilasters over each pier
        for y in range(AROOF, ROOF - 1): s(x, y, z, PIL + "[axis=y]")
# nave ribs at the piers
for z in PIERS:
    for x in range(AW + 1, AE): s(x, ROOF - 1, z, PIL + "[axis=x]")
    for (x, f) in ((AW + 1, "west"), (AE - 1, "east")): s(x, ROOF - 2, z, "stone_brick_stairs[facing=%s,half=top]" % f)
# frost line on the outer walls, its height changing bay by bay
fl = [3, 2, 4, 2, 3, 3, 2]
for i in range(LO, HI + 1):
    h = fl[(i // 6) % len(fl)]
    for y in range(2, 2 + h):
        for (x, z) in ((i, 2), (2, i), (42, i)): s(x, y, z, FB)
        if not 20 <= i <= 24: s(i, y, 42, FB)
# aisle pilasters on the outer walls facing the piers
for z in PIERS:
    for x in (LO, HI):
        for y in range(2, AROOF): s(x, y, z, PIL + "[axis=y]")

# the south gate: 3 wide, 5 high, a raised portcullis in the wall above it, a stepped frame
for z in (42, 43, 44):
    for x in (21, 22, 23):
        s(x, 1, z, "polished_andesite")
        for y in range(2, 7): s(x, y, z, "air")
    for x in (20, 24):
        for y in range(1, 9): s(x, y, z, SB)
    for x in (21, 22, 23): s(x, 7, z, SB); s(x, 8, z, SB)
for x in (21, 22, 23): s(x, 6, 43, "iron_bars"); s(x, 7, 43, "iron_bars")
for x in (19, 25):
    for y in range(2, 8): s(x, y, 41, CP + "[axis=y]")
for x in range(20, 25): s(x, 7, 41, "stone_brick_stairs[facing=south,half=top]")
for p, (b, nb) in jig.items():
    R.b[p] = b
    if nb is not None: R.nbt[p] = nb

# the runner up the nave, cyan wool gone grey with frost, broken where the chandelier fell and where ice crept in
for z in range(5, 41):
    for x in (21, 22, 23):
        if (x, z) not in [(22, 20), (21, 21), (23, 19), (21, 7), (22, 6), (21, 6)]:
            s(x, 2, z, "cyan_carpet" if z % 9 else "light_gray_carpet")

# the dais: one step of tiles across the nave's north end, the warden's seat, two caged braziers, ice taking its east side
for x in range(13, 32):
    for z in range(3, 8): s(x, 1, z, "polished_andesite"); s(x, 2, z, TS)
    s(x, 2, 8, "cataclysm:stone_tile_stairs[facing=north,half=bottom,shape=straight,waterlogged=false]")
for z in range(3, 8):
    for y in (2, 3, 4, 5): pass
s(22, 3, 4, "cataclysm:frosted_stone_brick_stairs[facing=north,half=bottom,shape=straight,waterlogged=false]")
s(21, 3, 4, "cataclysm:frosted_stone_bricks")
s(23, 3, 4, "cataclysm:frosted_stone_bricks")
for y in range(3, 7): s(22, y, 3, CP + "[axis=y]")
s(21, 4, 4, "stone_brick_slab[type=bottom]")
s(23, 4, 4, "stone_brick_slab[type=bottom]")
s(22, 7, 3, "skeleton_skull[rotation=8]")
for x in (17, 27):
    s(x, 3, 6, "soul_campfire[facing=south,lit=true,signal_fire=false,waterlogged=false]")
    for (dx, dz) in ((-1, -1), (1, -1), (-1, 1), (1, 1)): s(x + dx, 3, 6 + dz, BSF); s(x + dx, 4, 6 + dz, BSF)
    for y in range(5, ROOF - 1): s(x, y, 6, "chain[axis=y]")
    s(x, ROOF - 1, 6, PIL + "[axis=x]")
for x in range(13, 32):
    s(x, ROOF - 1, 6, PIL + "[axis=x]")
for (x, z, top) in [(31, 3, 14), (30, 3, 12), (31, 4, 9), (29, 3, 8), (30, 4, 5), (31, 5, 6), (28, 3, 4), (31, 6, 3), (29, 4, 3),
                   (27, 3, 3), (31, 7, 2), (30, 5, 2)]:
    for y in range(3, top + 1): s(x, y, z, "blue_ice" if (x == 30 and z == 3 and y > 6) else "packed_ice")
s(30, 7, 3, "snow[layers=2]") if g(30, 6, 3) != "air" else None
for (x, z) in [(29, 5), (28, 4), (31, 7)]: s(x, 3, z, "snow[layers=2]")

# the chandelier that still hangs: a black steel ring on chains with lanterns, over the nave at z=22
cx, cz, cy = 22, 22, 10
for y in range(cy + 1, ROOF - 1): s(cx, y, cz, "chain[axis=y]")
s(cx, ROOF - 1, cz, PIL + "[axis=x]")
for x in range(13, 32): s(x, ROOF - 1, cz, PIL + "[axis=x]")
for (dx, dz) in ((-1, -1), (0, -1), (1, -1), (-1, 0), (1, 0), (-1, 1), (0, 1), (1, 1)): s(cx + dx, cy, cz + dz, BSF)
s(cx, cy, cz, "chain[axis=y]")
for (dx, dz) in ((-1, -1), (1, -1), (-1, 1), (1, 1)): s(cx + dx, cy - 1, cz + dz, "soul_lantern[hanging=true,waterlogged=false]")
# the one that fell, on the runner at z=20, its chain hanging snapped from the rib at z=18
for y in range(10, ROOF - 1): s(22, y, 18, "chain[axis=y]")
for (x, z) in [(21, 20), (22, 20), (23, 21), (21, 21), (20, 20), (23, 19)]: s(x, 2, z, BSF)
s(22, 2, 21, "soul_lantern[hanging=false,waterlogged=false]"); s(20, 2, 21, "chain[axis=x]")
for (x, z) in [(21, 20), (22, 20), (22, 19)]: s(x, 1, z, "cracked_stone_bricks")

# west aisle: the armoury - racks of spears (fences under trapdoor shelves), barrels, a grindstone, a fallen helmet
for z in (6, 7, 8, 14, 15, 16, 30, 31):
    s(4, 2, z, "spruce_fence"); s(4, 3, z, "spruce_fence")
    s(4, 4, z, "spruce_trapdoor[facing=east,half=top,open=false,powered=false,waterlogged=false]")
for (x, z) in [(4, 22), (5, 22), (4, 23)]: s(x, 2, z, "barrel[facing=up,open=false]")
s(4, 3, 22, "barrel[facing=east,open=false]")
s(7, 2, 12, "grindstone[face=floor,facing=north]"); s(9, 2, 28, "iron_trapdoor[facing=north,half=bottom,open=false,powered=false,waterlogged=false]")
s(5, 2, 37, "cauldron"); s(4, 2, 38, "chain[axis=z]")
for z in (6, 7, 8): s(4, 2, z, "spruce_fence")

# east aisle: the warders' long table and benches, the north end crushed by the glacier
for z in range(13, 30):
    s(37, 2, z, "spruce_slab[type=top,waterlogged=false]") if z % 5 else s(37, 2, z, "spruce_fence")
    if z % 3: s(35, 2, z, "spruce_stairs[facing=west,half=bottom,shape=straight,waterlogged=false]")
    if z % 4: s(39, 2, z, "spruce_stairs[facing=east,half=bottom,shape=straight,waterlogged=false]")
for (z, item) in [(14, "candle[candles=3,lit=false,waterlogged=false]"), (17, "dungeonnowloading:book_pile[pile=1]"), (21, "skeleton_skull[rotation=4]"),
                  (24, "candle[candles=1,lit=true,waterlogged=false]"), (27, "dungeonnowloading:book_pile[pile=2]")]:
    if g(37, 2, z).endswith("slab"): s(37, 3, z, item)
for (x, z, top) in [(41, 31, 8), (41, 32, 8), (41, 33, 8), (40, 33, 8), (40, 32, 7), (41, 34, 8), (40, 34, 8), (39, 34, 8), (41, 35, 8),
                    (40, 35, 8), (39, 35, 7), (38, 35, 5), (41, 36, 8), (40, 36, 8), (39, 36, 8), (38, 36, 6), (37, 36, 3), (41, 37, 8),
                    (40, 37, 8), (39, 37, 7), (38, 37, 5), (37, 37, 4), (36, 37, 2), (41, 38, 8), (40, 38, 8), (39, 38, 6), (38, 38, 4),
                    (41, 39, 8), (40, 39, 7), (39, 39, 5), (41, 40, 8), (40, 40, 6), (41, 41, 8), (37, 33, 2), (39, 32, 3), (38, 33, 4)]:
    for y in range(2, top + 1): s(x, y, z, "blue_ice" if (z in (36, 37) and y > 4) else "packed_ice")
for z in range(33, 42):
    for x in (42, 43):
        for y in range(1, AROOF + 1): s(x, y, z, "packed_ice")
for x in range(36, 42):
    for z in range(34, 42): s(x, AROOF, z, "packed_ice")
s(37, 2, 30, "spruce_stairs[facing=north,half=bottom,shape=straight,waterlogged=false]")
for (x, z) in [(36, 32), (35, 34), (36, 35), (37, 31), (34, 33)]: s(x, 2, z, "snow[layers=2]")
for (x, z) in [(36, 31), (35, 33), (38, 31)]:
    if g(x, AROOF - 1, z) == "air": s(x, AROOF - 1, z, TIP)

# lanterns under the aisle roofs, snow at a few wall feet
for (x, z) in [(7, 6), (7, 20), (7, 34), (37, 6), (37, 11)]:
    s(x, AROOF - 1, z, "chain[axis=y]"); s(x, AROOF - 2, z, "soul_lantern[hanging=true,waterlogged=false]")
for (x, z, l) in [(3, 41, 3), (4, 41, 1), (13, 41, 2), (31, 41, 1), (3, 3, 2)]:
    s(x, 2, z, "snow[layers=%d]" % l)
# spawn markers
for (x, z, c) in [(17, 13, "white"), (27, 30, "white"), (8, 18, "light_gray"), (36, 9, "light_gray"),
                  (22, 12, "black"), (17, 33, "gray"), (27, 15, "cyan"), (9, 34, "yellow")]:
    s(x, 2, z, c + "_concrete")

for (x, y, z), (n, pr) in list(R.b.items()):
    if n.endswith("_fence") or n.endswith("iron_bars"):
        p = {}
        for d, (dx, dz) in H.VEC.items():
            o = g(x + dx, y, z + dz)
            p[d] = "true" if o.endswith(("_fence", "iron_bars", "bricks", "tiles", "pillar", "concrete", "ice")) else "false"
        p["waterlogged"] = "false"; R.b[(x, y, z)] = (n, p)
E.save(sys.argv[2])
