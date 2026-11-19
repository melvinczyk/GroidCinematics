"""Frozen Chapel (frozen/delve/flow_boss), built by hand (docs/delve/ROOM_AUDIT.md).
Story: the prison chapel, where the condemned were blessed before the end. A tall vaulted nave on two arcades with low aisles, a
round apse at the north up one step; the great window over the altar broke and the glacier came through it as a frozen cascade onto
the altar. Pews only at the back half (the front half is the fighting floor), some thrown over; a bay of the vault fell in and lies as
a heap of rubble and ice in the nave, its hole plugged by the glacier. The west aisle holds side altars, the east aisle confessionals.
Run from GroidWorld/: python tools/hand_builds/frozen_flow_boss.py <template> <out>"""
import sys, os, math; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
jig = {p: (R.b[p], R.nbt.get(p)) for p, (n, _) in R.b.items() if n.endswith("jigsaw")}
R.b.clear(); R.nbt.clear()

SB = "stone_bricks"; FB = "cataclysm:frosted_stone_bricks"; TI = "cataclysm:stone_tiles"
PIL = "cataclysm:stone_pillar"; CP = "cataclysm:chiseled_stone_brick_pillar"; BSF = "cataclysm:black_steel_fence"
TIP = "cataclysm:pointed_icicle[thickness=tip,vertical_direction=down,waterlogged=false]"
TS = "cataclysm:stone_tile_slab[type=bottom,waterlogged=false]"
CX = 37; NW, NE = 22, 52            # arcade lines
ZA = 18                              # nave/aisles start (south of it, the apse)
ZS = 71                              # inner south wall line
AROOF = 13
PIERS = (24, 32, 40, 48, 56, 64)

def vault(x):                        # nave ceiling height at x (the cell above it is the vault surface)
    return 24 - int(((x - CX) ** 2) / 45)
def apse(x, z):
    return z < ZA and (x - CX) ** 2 + (z - ZA) ** 2 <= 15 ** 2

open_cells = {}
for x in range(3, 72):
    for z in range(3, ZS + 1):
        if z >= ZA:
            top = vault(x) if NW < x < NE else (AROOF - 1 if 3 <= x <= 71 else None)
        elif apse(x, z):
            top = vault(x) - max(0, (ZA - z) // 3)
        else:
            top = None
        if top: open_cells[(x, z)] = top
for (x, z), top in open_cells.items():
    s(x, 1, z, TI)
    for y in range(2, top + 1): s(x, y, z, "air")
# walls and roof two cells thick round every open cell, nothing beyond
for (x, z), top in open_cells.items():
    for dx in (-2, -1, 0, 1, 2):
        for dz in (-2, -1, 0, 1, 2):
            p = (x + dx, z + dz)
            if p in open_cells: continue
            if not (0 <= p[0] < 75 and 0 <= p[1] < 75): continue
            for y in range(1, top + 3):
                if (p[0], y, p[1]) not in R.b: s(p[0], y, p[1], SB)
    for y in (top + 1, top + 2): s(x, y, z, SB)
# smooth the vault: upside-down stairs where the ceiling steps down outward
for (x, z), top in open_cells.items():
    if not NW < x < NE: continue
    for d, (dx, dz) in (("east", (1, 0)), ("west", (-1, 0))):
        n = open_cells.get((x + dx, z))
        if n and n < top and g(x + dx, n + 1, z) != "air": s(x + dx, n + 1, z, "stone_brick_stairs[facing=%s,half=top]" % ("west" if d == "east" else "east"))
# the arcades: x=22 and x=52 walls up to the vault, open arches between piers under the aisle roof
for x in (NW, NE):
    for z in range(ZA, ZS + 1):
        for y in range(1, vault(x) + 3): s(x, y, z, FB if y > AROOF else SB)
        s(x, 1, z, TI)
        for y in range(2, AROOF - 1): s(x, y, z, "air")
        s(x, AROOF - 1, z, "stone_brick_slab[type=top]")
    for z in PIERS:
        for y in range(1, AROOF - 1): s(x, y, z, PIL + "[axis=y]")
        s(x, AROOF - 1, z, CP + "[axis=y]")
        for y in range(AROOF, vault(x) + 1): s(x, y, z, PIL + "[axis=y]")
        for (dz, f) in ((-1, "south"), (1, "north")): s(x, AROOF - 2, z + dz, "stone_brick_stairs[facing=%s,half=top]" % f)
    for z in (ZA, ZS):
        for y in range(2, AROOF - 1): s(x, y, z, PIL + "[axis=y]")
# ribs across the vault at every pier
for z in PIERS:
    for x in range(NW + 1, NE):
        s(x, vault(x), z, PIL + "[axis=x]")
# frost line on the aisle walls, varied by bay
fl = [3, 2, 4, 3, 2, 5, 3]
for z in range(ZA, ZS + 1):
    for (x, y0) in ((2, 2), (72, 2)):
        for y in range(2, 2 + fl[(z // 7) % 7]): s(x, y, z, FB)
for z in PIERS:
    for x in (3, 71):
        for y in range(2, AROOF - 1): s(x, y, z, PIL + "[axis=y]")

# the south gate: 3 wide, 5 high, framed, portcullis raised in the wall
for z in range(ZS + 1, 75):
    for x in (36, 37, 38):
        s(x, 1, z, "polished_andesite")
        for y in range(2, 7): s(x, y, z, "air")
        s(x, 7, z, SB); s(x, 8, z, SB)
    for x in (35, 39):
        for y in range(1, 9): s(x, y, z, SB)
for x in (36, 37, 38): s(x, 6, 73, "iron_bars"); s(x, 7, 73, "iron_bars")
for x in (34, 40):
    for y in range(2, 8): s(x, y, ZS, CP + "[axis=y]")
for x in range(35, 40): s(x, 7, ZS, "stone_brick_stairs[facing=south,half=top]")
for p, (b, nb) in jig.items():
    R.b[p] = b
    if nb is not None: R.nbt[p] = nb

# the apse: one step up, the altar, two tall candle stands, the window broken by the glacier and the cascade frozen onto the altar
for (x, z) in open_cells:
    if z < ZA: s(x, 2, z, TS) if z > 3 else None
for x in range(NW + 1, NE):
    if (x, ZA - 1) in open_cells: s(x, 2, ZA - 1, "cataclysm:stone_tile_stairs[facing=north,half=bottom,shape=straight,waterlogged=false]")
for x in range(34, 41):
    for z in (8, 9):
        s(x, 3, z, "polished_andesite" if x in (34, 40) else CP + "[axis=x]")
        s(x, 4, z, "cataclysm:stone_tile_slab[type=bottom,waterlogged=false]")
s(37, 5, 8, "candle[candles=4,lit=true,waterlogged=false]"); s(35, 5, 9, "dungeonnowloading:book_pile[pile=2]")
for x in (30, 44):
    for y in range(3, 8): s(x, y, 10, BSF)
    s(x, 8, 10, "cataclysm:stone_tile_slab[type=bottom,waterlogged=false]"); s(x, 9, 10, "candle[candles=3,lit=true,waterlogged=false]")
# the cascade: a breach in the apse wall over the altar, ice to the vault, falling across the altar and onto the step
for x in range(33, 42):
    for y in range(6, 22):
        for z in range(1, 6):
            if (x, z) not in open_cells and g(x, y, z) != "air" and abs(x - 37) <= 4 - (1 if y < 9 else 0): s(x, y, z, "packed_ice" if abs(x - 37) > 1 else "blue_ice")
casc = {(37, 4): 18, (36, 4): 16, (38, 4): 15, (35, 4): 11, (39, 4): 12, (37, 5): 14, (36, 5): 10, (38, 5): 9, (37, 6): 9,
        (36, 6): 6, (38, 6): 7, (37, 7): 7, (35, 5): 6, (39, 6): 5, (36, 7): 5, (37, 8): 5, (38, 8): 6, (36, 8): 4, (37, 9): 5,
        (38, 9): 4, (39, 9): 4, (37, 10): 3, (36, 10): 3, (38, 11): 3, (35, 6): 4}
for (x, z), top in casc.items():
    for y in range(3, top + 1): s(x, y, z, "blue_ice" if x == 37 and y > 5 else "packed_ice")
for (x, z) in [(34, 7), (40, 7), (35, 11), (39, 11), (37, 12), (33, 9)]: s(x, 3, z, "snow[layers=2]")

# pews at the back of the nave (z 48..68), both sides of the runner, three thrown over or gone
for z in range(48, 69, 3):
    for x in list(range(25, 35)) + list(range(40, 50)):
        if (x // 3 + z) % 11 == 0: continue
        s(x, 2, z, "spruce_stairs[facing=south,half=bottom,shape=straight,waterlogged=false]")
for (x, z) in [(27, 57), (28, 57), (29, 57)]: s(x, 2, z, "spruce_slab[type=bottom,waterlogged=false]")
for (x, z) in [(44, 63), (45, 64), (46, 63)]: s(x, 2, z, "spruce_stairs[facing=east,half=top,shape=straight,waterlogged=false]")
for x in range(36, 39):
    for z in range(20, 71): s(x, 2, z, "cyan_carpet" if (x + z) % 13 else "light_gray_carpet")

# the fallen vault bay: a heap of rubble and ice in the nave at z 30..38, east of the runner; the hole above plugged by ice
heap = {(42, 33): 6, (43, 33): 7, (44, 34): 8, (43, 34): 6, (45, 34): 5, (44, 33): 6, (42, 34): 4, (41, 33): 3, (44, 35): 5,
        (43, 35): 4, (45, 35): 3, (46, 34): 3, (44, 32): 4, (43, 32): 3, (45, 33): 4, (42, 35): 2, (41, 34): 2, (46, 35): 2, (44, 36): 2, (40, 33): 2}
for (x, z), top in heap.items():
    for y in range(2, top + 1):
        s(x, y, z, "packed_ice" if y > top - 1 and (x + z) % 2 else ("cracked_stone_bricks" if (x * 7 + y) % 3 else SB))
s(46, 2, 32, "stone_brick_stairs[facing=west,half=bottom,shape=straight,waterlogged=false]"); s(40, 2, 35, "stone_brick_slab[type=bottom]")
s(47, 2, 36, PIL + "[axis=z]"); s(47, 2, 37, PIL + "[axis=z]")
for x in range(41, 47):
    for z in range(32, 36):
        v = vault(x)
        s(x, v + 1, z, "packed_ice"); s(x, v + 2, z, "packed_ice")
        if (x + z) % 3 == 0: s(x, v, z, TIP)

# west aisle: side altars between the piers with candles and a skull; east aisle: confessional booths with doors
for z in (28, 44, 60):
    for dz in (-1, 0, 1): s(4, 2, z + dz, "polished_andesite"); s(4, 3, z + dz, "stone_brick_slab[type=bottom]")
    s(4, 4, z, "candle[candles=2,lit=true,waterlogged=false]"); s(4, 4, z - 1, "skeleton_skull[rotation=12]" if z == 44 else "candle[candles=1,lit=false,waterlogged=false]")
    for y in range(4, 9): s(3, y, z, CP + "[axis=y]")
for z in (36, 52):
    for dz in (-2, 2):
        for y in range(2, 6): s(70, y, z + dz, "spruce_planks"); s(69, y, z + dz, "spruce_planks")
    for dz in (-1, 0, 1): s(70, 6, z + dz, "spruce_slab[type=bottom,waterlogged=false]"); s(69, 6, z + dz, "spruce_slab[type=bottom,waterlogged=false]")
    s(70, 2, z, "spruce_stairs[facing=east,half=bottom,shape=straight,waterlogged=false]")
    s(68, 2, z - 1, "spruce_door[facing=west,half=lower,hinge=left,open=true,powered=false]"); s(68, 3, z - 1, "spruce_door[facing=west,half=upper,hinge=left,open=true,powered=false]")
    s(69, 4, z, "iron_bars")
for (x, z, l) in [(71, 66, 3), (70, 67, 2), (3, 68, 2), (4, 69, 1), (71, 22, 2), (3, 20, 1), (23, 70, 2), (51, 70, 1)]:
    s(x, 2, z, "snow[layers=%d]" % l)

# chandeliers hung on long chains from the ribs, lanterns under the aisle roofs
for (cz, cy) in ((32, 13), (48, 15), (64, 12)):
    for y in range(cy + 1, vault(CX)): s(CX, y, cz, "chain[axis=y]")
    for (dx, dz) in ((-1, -1), (0, -1), (1, -1), (-1, 0), (1, 0), (-1, 1), (0, 1), (1, 1)): s(CX + dx, cy, cz + dz, BSF)
    s(CX, cy, cz, "chain[axis=y]")
    for (dx, dz) in ((-1, -1), (1, -1), (-1, 1), (1, 1)): s(CX + dx, cy - 1, cz + dz, "soul_lantern[hanging=true,waterlogged=false]")
for z in (28, 36, 44, 52, 60, 68):
    for x in (12, 62):
        s(x, AROOF - 1, z, "chain[axis=y]"); s(x, AROOF - 2, z, "soul_lantern[hanging=true,waterlogged=false]")
for (x, z) in [(30, 14), (44, 14)]:
    for y in range(12, open_cells[(x, z)] + 1): s(x, y, z, "chain[axis=y]")
    s(x, 11, z, "soul_lantern[hanging=true,waterlogged=false]")

# west aisle floor: the warders' graves, slabs set in the floor in two rows, one broken open
for (x, z) in [(9, 26), (9, 34), (9, 50), (15, 30), (15, 42), (15, 54), (9, 62), (15, 66)]:
    for dz in (0, 1, 2):
        s(x, 1, z + dz, "polished_andesite"); s(x + 1, 1, z + dz, "polished_andesite")
    s(x, 2, z, "candle[candles=1,lit=false,waterlogged=false]")
s(15, 2, 42, "air")
for (x, z) in [(15, 42), (16, 43)]: s(x, 1, z, "air"); s(x, 0, z, "polished_andesite")
s(15, 0, 43, "bone_block[axis=z]"); s(16, 0, 42, "polished_andesite"); s(16, 1, 42, "air"); s(15, 0, 44, "polished_andesite"); s(15, 1, 44, "air")
s(16, 0, 44, "polished_andesite"); s(16, 1, 44, "air"); s(17, 2, 43, "polished_andesite_slab[type=bottom,waterlogged=false]")
s(17, 2, 44, "skeleton_skull[rotation=2]")
# east aisle: spare pews stacked against the wall, a toppled saint (a pillar statue) across the floor
for z in range(24, 32):
    s(71, 2, z, "spruce_stairs[facing=west,half=bottom,shape=straight,waterlogged=false]")
    if z % 3: s(71, 3, z, "spruce_stairs[facing=west,half=top,shape=straight,waterlogged=false]")
for x in range(56, 62): s(x, 2, 60, CP + "[axis=x]")
s(55, 2, 60, "cataclysm:frosted_stone_bricks"); s(62, 2, 60, "skeleton_skull[rotation=4]")
s(57, 2, 61, "stone_brick_slab[type=bottom]"); s(60, 2, 59, "snow[layers=1]")
for y in range(2, 5): s(64, y, 64, CP + "[axis=y]")
s(64, 5, 64, "stone_brick_slab[type=bottom]")
# spawn markers on the open front half
for (x, z, c) in [(30, 24, "white"), (44, 42, "white"), (28, 38, "light_gray"), (46, 24, "light_gray"),
                  (37, 30, "black"), (33, 44, "gray"), (12, 30, "cyan"), (62, 44, "yellow")]:
    s(x, 2, z, c + "_concrete")

for (x, y, z), (n, pr) in list(R.b.items()):
    if n.endswith("_fence") or n.endswith("iron_bars"):
        p = {}
        for d, (dx, dz) in H.VEC.items():
            o = g(x + dx, y, z + dz)
            p[d] = "true" if o.endswith(("_fence", "iron_bars", "bricks", "tiles", "pillar", "concrete", "ice", "planks")) else "false"
        p["waterlogged"] = "false"; R.b[(x, y, z)] = (n, p)
E.save(sys.argv[2])
