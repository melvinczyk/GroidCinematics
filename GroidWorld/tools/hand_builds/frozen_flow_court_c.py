"""Frozen Cistern (frozen/delve/flow_court_c), built by hand from an empty box (docs/delve/ROOM_AUDIT.md).
Story: the prison's cistern, a pillared hall whose lake froze solid. The glacier has pushed in through the east wall; the north inlet
froze mid-fall; a well bucket froze to the ice under its chain; one pillar gave way and lies in drums on the ice.
Run from GroidWorld/: python tools/hand_builds/frozen_flow_court_c.py <template with the jigsaws> <out.nbt>"""
import sys, os; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
jig = {p: (R.b[p], R.nbt.get(p)) for p, (n, _) in R.b.items() if n.endswith("jigsaw")}
R.b.clear(); R.nbt.clear()
for p, (b, nb) in jig.items():
    R.b[p] = b
    if nb is not None: R.nbt[p] = nb

SB = "stone_bricks"; FB = "cataclysm:frosted_stone_bricks"; TI = "cataclysm:stone_tiles"
PIL = "cataclysm:stone_pillar"; CP = "cataclysm:chiseled_stone_brick_pillar"
TIP = "cataclysm:pointed_icicle[thickness=tip,vertical_direction=down,waterlogged=false]"
LO, HI = 3, 41                       # interior x/z
GRID = (13, 19, 25, 31)              # pillar lines

# shell: two-course walls, floor, roof; nothing beyond
for x in range(1, 44):
    for z in range(1, 44):
        inner = LO <= x <= HI and LO <= z <= HI
        s(x, 11, z, SB)
        if inner:
            s(x, 1, z, TI)
            for y in range(2, 11): s(x, y, z, "air")
        else:
            for y in range(1, 11): s(x, y, z, SB)
# frost line: frosted brick at the foot of the inner course, its height changing bay to bay
bays = [3, 2, 4, 3, 2, 3, 4, 2]
for i in range(LO, HI + 1):
    h = bays[(i // 6) % len(bays)]
    for y in range(2, 2 + h):
        for (x, z) in ((i, 2), (i, 42), (2, i), (42, i)): s(x, y, z, FB)
# doors: west, north, south; 3 wide, 4 high, floor at y1, stepped frame
for (axis, fixed) in (("x", 22), ("z", 22)):
    pass
def door(cells):
    for (x, z) in cells:
        s(x, 1, z, TI)
        for y in range(2, 6): s(x, y, z, "air")
door([(x, z) for x in (0, 1, 2) for z in (21, 22, 23)])
door([(x, z) for z in (0, 1, 2) for x in (21, 22, 23)])
door([(x, z) for z in (42, 43, 44) for x in (21, 22, 23)])
for p, (b, nb) in jig.items(): R.b[p] = b
for y in range(1, 7):                     # door jambs and lintels out to the room's edge
    for c in (20, 24):
        s(0, y, c, SB); s(c, y, 0, SB); s(c, y, 44, SB)
    if y == 6:
        for c in (21, 22, 23): s(0, 6, c, SB); s(c, 6, 0, SB); s(c, 6, 44, SB)
for z in (20, 24):
    for y in range(2, 6): s(3, y, z, CP + "[axis=y]")
    s(3, 6, z, "stone_brick_stairs[facing=west,half=top]")
for x in (20, 24):
    for (z, f) in ((3, "north"), (41, "south")):
        for y in range(2, 6): s(x, y, z, CP + "[axis=y]")
        s(x, 6, z, "stone_brick_stairs[facing=%s,half=top]" % f)
for z in (21, 22, 23): s(2, 6, z, "stone_brick_slab[type=top]")
for x in (21, 22, 23): s(x, 6, 2, "stone_brick_slab[type=top]"); s(x, 6, 42, "stone_brick_slab[type=top]")

# the frozen lake: basin 1 lower than the walk, packed ice with broad blue patches (not per-block noise)
for x in range(9, 36):
    for z in range(9, 36):
        blue = (x - 16) ** 2 + (z - 27) ** 2 < 14 or (x - 29) ** 2 + (z - 13) ** 2 < 10
        s(x, 0, z, "blue_ice" if blue else "packed_ice")
        s(x, 1, z, "air")
# half steps down on the three door axes
for c in (21, 22, 23):
    s(9, 1, c, "cataclysm:stone_tile_slab[type=bottom,waterlogged=false]")
    s(c, 1, 9, "cataclysm:stone_tile_slab[type=bottom,waterlogged=false]")
    s(c, 1, 35, "cataclysm:stone_tile_slab[type=bottom,waterlogged=false]")

# pillars standing in the ice, capitals, a beam grid at y10 with haunches; pilasters where the beams meet the walls
for x in GRID:
    for z in GRID:
        if (x, z) == (25, 25): continue                       # the fallen one
        for y in range(1, 9): s(x, y, z, PIL + "[axis=y]")
        s(x, 9, z, CP + "[axis=y]")
for c in GRID:
    for i in range(LO, HI + 1):
        s(i, 10, c, PIL + "[axis=x]"); s(c, 10, i, PIL + "[axis=z]")
    for (x, z) in ((c, LO), (c, HI), (LO, c), (HI, c)):
        for y in range(2, 9): s(x, y, z, PIL + "[axis=y]")
        s(x, 9, z, CP + "[axis=y]")
for x in GRID:
    for z in GRID:
        if (x, z) == (25, 25): continue
        for d, (dx, dz) in H.VEC.items():
            s(x + dx, 9, z + dz, "stone_brick_stairs[facing=%s,half=top]" % H.OPP[d])
# ice collars at the pillar feet, a few only, drawn
for (x, z) in [(14, 13), (13, 20), (19, 32), (32, 19), (30, 31), (18, 13)]:
    s(x, 1, z, "snow[layers=2]")

# the fallen pillar: a stump, drums rolled across the ice, its capital face-down, the broken haunch still on the beam
s(25, 1, 25, PIL + "[axis=y]"); s(25, 2, 25, PIL + "[axis=y]"); s(25, 3, 25, "stone_brick_slab[type=bottom]")
for x in (26, 27, 28): s(x, 1, 26, PIL + "[axis=x]")
s(29, 1, 27, PIL + "[axis=x]"); s(30, 1, 27, CP + "[axis=x]")
s(27, 2, 26, "snow[layers=1]"); s(24, 1, 27, "stone_brick_stairs[facing=east,half=bottom]")
s(25, 9, 24, "stone_brick_stairs[facing=south,half=top]")
for (x, z) in [(26, 25), (24, 26), (28, 27)]: s(x, 0, z, "ice")       # cracked clear where the drums hit

# the well: a chain from the beam to a bucket-cauldron frozen in, rope coil (chain) on the ice
for y in range(3, 10): s(19, y, 22, "chain[axis=y]")
s(19, 2, 22, "chain[axis=y]"); s(19, 1, 22, "cauldron")
s(20, 1, 22, "chain[axis=x]"); s(20, 1, 23, "chain[axis=z]")

# frozen into the lake: a drowned warder's bones, barrels from the stores, a sledge
s(15, 0, 27, "bone_block[axis=x]"); s(16, 0, 27, "bone_block[axis=x]"); s(16, 1, 28, "skeleton_skull[rotation=6]")
s(15, 1, 26, "snow[layers=1]")
s(28, 1, 15, "barrel[facing=up,open=false]"); s(29, 1, 14, "barrel[facing=east,open=false]")
s(28, 2, 15, "snow[layers=2]"); s(30, 1, 13, "snow[layers=1]")
for x in (11, 12): s(x, 1, 31, "spruce_slab[type=bottom,waterlogged=false]")
s(10, 1, 31, "spruce_stairs[facing=west,half=bottom]")

# the inlet: a grated culvert in the north wall at x16-18, its water frozen mid-fall onto the walk and into the lake
for x in (16, 17, 18):
    for y in (3, 4, 5): s(x, y, 2, "air"); s(x, y, 1, "packed_ice")
    s(x, 6, 2, "stone_brick_stairs[facing=north,half=top]"); s(x, 2, 2, TI)
for y in (3, 4, 5): s(16, y, 2, "iron_bars"); s(18, y, 2, "iron_bars")
s(17, 5, 2, "iron_bars")
fall = {(16, 3): 4, (17, 3): 5, (18, 3): 3, (17, 4): 3, (16, 4): 2, (18, 4): 2, (17, 5): 2, (16, 6): 1, (17, 6): 2, (17, 7): 1, (18, 7): 1}
for (x, z), top in fall.items():
    for y in range(2, 2 + top): s(x, y, z, "blue_ice" if (x == 17 and y > 3) else "packed_ice")
for (x, z) in [(16, 8), (17, 8), (18, 8), (17, 9)]: s(x, 0, z, "blue_ice") if z == 9 else s(x, 1, z, "blue_ice")
s(15, 6, 3, TIP); s(19, 6, 3, TIP); s(16, 6, 3, TIP)

# the glacier: the east wall pushed in between z15 and z29, ice to the roof, a tongue across the walk onto the lake
for z in range(15, 30):
    for y in range(1, 11):
        for x in (42, 43): s(x, y, z, "blue_ice" if 20 <= z <= 22 and y > 2 else "packed_ice")
tongue = {41: [(15, 3), (16, 6), (17, 9), (18, 10), (19, 10), (20, 9), (21, 10), (22, 10), (23, 8), (24, 9), (25, 10), (26, 7), (27, 5), (28, 3), (29, 2)],
          40: [(16, 3), (17, 6), (18, 8), (19, 9), (20, 7), (21, 8), (22, 9), (23, 6), (24, 7), (25, 8), (26, 5), (27, 3)],
          39: [(17, 3), (18, 5), (19, 7), (20, 5), (21, 6), (22, 7), (23, 4), (24, 5), (25, 6), (26, 3)],
          38: [(18, 2), (19, 4), (20, 3), (21, 4), (22, 5), (23, 3), (24, 3), (25, 4), (26, 2)],
          37: [(19, 2), (21, 2), (22, 3), (23, 2), (25, 2)],
          36: [(21, 1), (22, 2), (23, 1)],
          35: [(22, 1)]}
for x, cells in tongue.items():
    for (z, top) in cells:
        base = 0 if x <= 35 else 2
        for y in range(base, 1 + top + (0 if base else 0)): s(x, max(y, base), z, "blue_ice" if z in (21, 22) and x >= 39 and y > 3 else "packed_ice")
for (x, z, t) in [(39, 19, 7), (40, 22, 9), (38, 24, 3), (40, 26, 5)]:
    if g(x, t + 1, z) == "air": s(x, t + 1, z, "snow[layers=3]")
for (x, z) in [(40, 15), (40, 29), (39, 28), (41, 14), (39, 16)]:
    if g(x, 2, z) == "air": s(x, 2, z, "snow[layers=%d]" % (2 + (x + z) % 3))
for (x, z) in [(38, 20), (37, 23), (39, 25), (36, 22)]:
    for y in range(9, 1, -1):
        if g(x, y, z) == "air" and g(x, y + 1, z) != "air": s(x, y, z, TIP); break
for (x, y, z) in [(41, 7, 13), (41, 5, 31)]: s(x, y, z, "cracked_stone_bricks")

# drifts in the walk's corners, used as ramps down to the lake
for (x, z, l) in [(4, 4, 5), (5, 4, 3), (4, 5, 3), (4, 40, 4), (5, 40, 2), (4, 39, 2), (40, 4, 3), (39, 4, 1), (40, 40, 4), (40, 39, 2),
                  (8, 14, 4), (8, 15, 2), (36, 33, 3), (14, 36, 2)]:
    s(x, 2, z, "snow[layers=%d]" % l)

# lanterns on chains from the beams over the walk
for (x, z) in [(13, 6), (31, 6), (13, 38), (31, 38), (6, 13), (6, 31), (38, 13), (38, 31)]:
    s(x, 9, z, "chain[axis=y]"); s(x, 8, z, "soul_lantern[hanging=true,waterlogged=false]")
for (x, z) in [(16, 16), (28, 22), (22, 29)]:
    s(x, 9, z, "chain[axis=y]") if g(x, 10, z) != "air" else None
for (x, z) in [(19, 16), (25, 19), (22, 31)]:
    pass
# spawn markers (one floor: the lake and the walk)
for (x, z, c) in [(22, 15, "white"), (22, 28, "white"), (15, 18, "light_gray"), (29, 30, "light_gray"),
                  (16, 22, "black"), (27, 20, "gray"), (11, 36, "cyan"), (33, 10, "yellow")]:
    y = 2 if not (9 <= x <= 35 and 9 <= z <= 35) else 1
    s(x, y, z, c + "_concrete")

for (x, y, z), (n, pr) in list(R.b.items()):
    if n.endswith("iron_bars"):
        p = {d: ("true" if g(x + dx, y, z + dz) not in H.AIRS and "stairs" not in g(x + dx, y, z + dz) else "false") for d, (dx, dz) in H.VEC.items()}
        p["waterlogged"] = "false"; R.b[(x, y, z)] = (n, p)
E.save(sys.argv[2])
