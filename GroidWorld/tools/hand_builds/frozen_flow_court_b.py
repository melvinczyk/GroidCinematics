"""Frozen Question Hall (flow_court_b), the rest of it, coordinate by coordinate. Run from GroidWorld/: qh_build.py in.nbt out.nbt"""
import sys; sys.path.insert(0, "tools")
import hand_room as H
E = H.Ed(sys.argv[1]); s = E.s; g = E.g
FB = "cataclysm:frosted_stone_bricks"; FS = "cataclysm:frosted_stone_brick_stairs"; FL = "cataclysm:frosted_stone_brick_slab"
PIL = "cataclysm:stone_pillar"; CP = "cataclysm:chiseled_stone_brick_pillar"
TIP = "cataclysm:pointed_icicle[thickness=tip,vertical_direction=down,waterlogged=false]"

# 1. corbels over the booth shackle chains (they ended open at y5)
for x in (6, 8, 16, 18, 26, 28): s(x, 6, 3, "stone_brick_stairs[facing=north,half=top]")

# 2. pilasters on the south wall under the ribs, across from the pillar rows on W/E, stepped door frames
for x in (7, 13, 21, 27):
    s(x, 2, 31, "cataclysm:stone_tiles")
    for y in range(3, 10): s(x, y, 31, PIL + "[axis=y]")
    s(x, 10, 31, CP + "[axis=y]")
for z in (10, 24):
    for x in (3, 31):
        s(x, 2, z, "cataclysm:stone_tiles")
        for y in range(3, 10): s(x, y, z, PIL + "[axis=y]")
        s(x, 10, z, CP + "[axis=y]")
for z in (14, 20):
    for x in (3, 31):
        for y in range(2, 7): s(x, y, z, FB)
        s(x, 7, z, FS + "[facing=%s,half=top]" % ("west" if x == 3 else "east"))
for x in (3, 31):
    for z in range(15, 20): s(x, 6, z, FL + "[type=top]")

# 3. ribs under the vault: x beams on the pillar rows, z beams on the pillar lines; haunches at the pillars
for z in (10, 24):
    for x in range(3, 32):
        if g(x, 11, z) == "air": s(x, 11, z, PIL + "[axis=x]")
for x in (7, 13, 21, 27):
    for z in range(3, 32):
        if g(x, 11, z) == "air": s(x, 11, z, PIL + "[axis=z]")
for x in (7, 13, 21, 27):
    for z in (10, 24):
        for d, (dx, dz) in H.VEC.items():
            if g(x + dx, 10, z + dz) == "air": s(x + dx, 10, z + dz, "stone_brick_stairs[facing=%s,half=top]" % H.OPP[d])

# 4. three niches in the south wall bays (inner course set back), each its own story
for xa, xb in ((9, 11), (15, 19), (23, 25)):
    for x in range(xa, xb + 1):
        for y in range(3, 7): s(x, y, 32, "air")
        s(x, 2, 32, "cataclysm:stone_tiles")
        s(x, 7, 32, FS + "[facing=north,half=top]" if x in (xa, xb) else FL + "[type=top]")
# a prisoner left chained in the wall
s(10, 3, 32, "skeleton_skull[rotation=0]"); s(9, 3, 32, "bone_block[axis=x]")
for y in (4, 5, 6): s(11, y, 32, "chain[axis=y]")
# the warders' alcove: a barrel, a lantern on the sill, pegs, a ledger
s(15, 3, 32, "barrel[facing=up]"); s(17, 3, 32, "soul_lantern[hanging=false,waterlogged=false]")
s(19, 3, 32, "dungeonnowloading:book_pile[pile=1]")
s(16, 5, 32, "tripwire_hook[facing=north,attached=false,powered=false]"); s(18, 5, 32, "tripwire_hook[facing=north,attached=false,powered=false]")
# snow blown in through a crack, an icicle from the lintel
s(23, 3, 32, "snow[layers=3]"); s(24, 3, 32, "snow[layers=1]"); s(25, 6, 32, TIP)

# 5. three cages: iron-bar ring, iron trapdoor floor and lid, a chain to the vault, hung at different heights
def cage(cx, cz, yb, skull=True):
    for dx in (-1, 0, 1):
        for dz in (-1, 0, 1):
            s(cx + dx, yb, cz + dz, "iron_trapdoor[facing=north,half=bottom,open=false,powered=false,waterlogged=false]")
            s(cx + dx, yb + 3, cz + dz, "iron_trapdoor[facing=north,half=top,open=false,powered=false,waterlogged=false]")
            if (dx, dz) != (0, 0):
                for y in (yb + 1, yb + 2): s(cx + dx, y, cz + dz, "iron_bars")
    for y in range(yb + 4, 12): s(cx, y, cz, "chain[axis=y]")
    if skull: s(cx, yb + 1, cz, "skeleton_skull[rotation=%d]" % (cx % 16))
cage(10, 14, 6); cage(17, 20, 5); cage(25, 15, 7, skull=False)

# 6. the fallen cage: its chain snapped at y7, the cage burst on the floor, the lid thrown aside, tiles cracked where it hit
for y in range(7, 12): s(23, y, 26, "chain[axis=y]")
for (x, y, z) in [(22, 2, 27), (23, 2, 27), (24, 2, 27), (22, 2, 28), (24, 2, 28), (22, 2, 29), (23, 3, 27), (24, 3, 28)]:
    s(x, y, z, "iron_bars")
s(23, 2, 28, "skeleton_skull[rotation=3]"); s(21, 2, 28, "bone_block[axis=z]")
s(26, 2, 27, "iron_trapdoor[facing=east,half=bottom,open=false,powered=false,waterlogged=false]")
s(26, 2, 28, "iron_trapdoor[facing=east,half=bottom,open=false,powered=false,waterlogged=false]")
for (x, z) in [(22, 26), (23, 26), (24, 26), (23, 25), (22, 27)]: s(x, 1, z, "cracked_stone_bricks")
s(23, 2, 30, "chain[axis=x]"); s(24, 2, 30, "chain[axis=x]")

# 7. the glacier tongue through the south-west corner: the wall broken out and ice in its place, a mound drawn cell by cell
for z in range(26, 32):
    for y in range(3, 11):
        if y - 3 < (z - 25) * 2:
            s(1, y, z, "packed_ice"); s(2, y, z, "blue_ice" if (y + z) % 5 == 0 else "packed_ice")
for x in range(3, 9):
    for y in range(3, 11):
        if y - 3 < (9 - x) * 2 - 1:
            s(x, y, 33, "packed_ice"); s(x, y, 32, "blue_ice" if (x + y) % 4 == 0 else "packed_ice")
mound = {(3, 31): 10, (4, 31): 8, (5, 31): 8, (6, 31): 5, (7, 31): 4, (8, 31): 2, (10, 31): 2,
         (3, 30): 8, (4, 30): 6, (5, 30): 7, (6, 30): 3, (7, 29): 2,
         (3, 29): 7, (4, 29): 4, (5, 29): 3, (6, 29): 3,
         (3, 28): 5, (4, 28): 5, (5, 28): 2,
         (3, 27): 3, (4, 27): 2, (6, 27): 2, (3, 26): 4, (4, 25): 2}
for (x, z), top in mound.items():
    for y in range(2, top + 1): s(x, y, z, "blue_ice" if (x * 3 + z + y) % 7 == 0 else "packed_ice")
for (x, z), top in mound.items():
    if (x + z) % 3 and g(x, top + 1, z) == "air": s(x, top + 1, z, "snow[layers=%d]" % (1 + (x + z) % 3))
for y in (2, 3): s(7, y, 24 - 1, "packed_ice")                  # ice creeping round pillar (7,24)
s(6, 2, 24, "packed_ice"); s(8, 2, 25, "packed_ice")
s(7, 2, 30, FB); s(7, 3, 30, FS + "[facing=east,half=bottom]")  # bricks fallen out of the wall, half in the ice
s(9, 2, 28, "stone_brick_stairs[facing=south,half=bottom]"); s(8, 2, 27, FL + "[type=bottom]")
for (x, z) in [(4, 30), (6, 31), (5, 28), (3, 27)]:
    for y in range(11, 2, -1):
        if g(x, y, z) == "air" and g(x, y + 1, z) != "air":
            s(x, y, z, TIP); break
for (x, z) in [(8, 23), (6, 25), (7, 26), (9, 26), (6, 27)]:
    if g(x, 2, z) == "air": s(x, 2, z, "snow[layers=%d]" % (1 + (x * z) % 2))

# 8. the frozen records: shelves along the east wall bay, an ice crust over part of them, the clerk's desk and lectern
for z in range(25, 30):
    for y in (2, 3, 4): s(31, y, z, "bookshelf")
    s(31, 5, z, FL + "[type=bottom]")
for (z, y) in [(26, 3), (27, 4), (27, 3), (28, 2), (29, 4)]: s(31, y, z, "packed_ice")
s(29, 2, 30, "dark_oak_stairs[facing=east,half=top]"); s(28, 2, 30, "dark_oak_stairs[facing=west,half=top]")
s(29, 3, 30, "dungeonnowloading:book_pile[pile=3]"); s(28, 3, 30, "candle[candles=1,lit=false,waterlogged=false]")
s(28, 2, 29, "dark_oak_stairs[facing=north,half=bottom]")
s(29, 2, 26, "lectern[facing=west,has_book=false,powered=false]")
s(30, 2, 25, "dungeonnowloading:book_pile[pile=2]"); s(29, 2, 24, "dungeonnowloading:book_pile[pile=1]")
s(30, 2, 30, "barrel[facing=up]"); s(30, 3, 30, "snow[layers=2]")
for (x, z) in [(30, 28), (30, 29), (29, 28)]: s(x, 2, z, "snow[layers=1]")

# 9. the drain on the old blood line: a grate flush with the floor over mud, stained tiles round it
for (x, z) in [(16, 21), (17, 21), (16, 22), (17, 22)]:
    s(x, 1, z, "iron_trapdoor[facing=north,half=top,open=false,powered=false,waterlogged=false]"); s(x, 0, z, "mud")
for (x, z) in [(15, 21), (18, 22), (16, 23)]: s(x, 1, z, "polished_andesite")

# 10. soul lanterns hung from the z ribs over the runner
for x in (7, 13, 21, 27):
    s(x, 10, 17, "chain[axis=y]"); s(x, 9, 17, "chain[axis=y]"); s(x, 8, 17, "soul_lantern[hanging=true,waterlogged=false]")

# 11. spawn markers on the floor
for (x, z, c) in [(10, 11, "white"), (24, 21, "white"), (14, 27, "light_gray"), (28, 12, "light_gray"),
                  (17, 13, "black"), (11, 23, "gray"), (20, 12, "cyan"), (19, 28, "yellow")]:
    s(x, 2, z, c + "_concrete")

# bars and fences join what is really next to them
SOLID = ("bricks", "tiles", "pillar", "ice", "bookshelf", "planks", "concrete", "andesite")
for (x, y, z), (n, pr) in list(E.R.b.items()):
    b = n.split(":")[-1]
    if b == "iron_bars" or b.endswith("_fence"):
        p = {}
        for d, (dx, dz) in H.VEC.items():
            o = g(x + dx, y, z + dz)
            p[d] = "true" if (o == "iron_bars" or o.endswith("_fence") or o.endswith(SOLID)) else "false"
        p["waterlogged"] = "false"; E.R.b[(x, y, z)] = (n, p)
E.save(sys.argv[2])
