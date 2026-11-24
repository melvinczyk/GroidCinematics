"""The Draugr Overlord's memory arena (memory/arena/draugr_crypt), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Barrow Hall. A chieftain's hall raised, roofed and then buried under a mound, his ship carried in after him. Dry-stone walls,
wattle between timber posts above, rafters up to the ridge with tie beams across that carry the lanterns. The funeral longship lies in the
middle of the hall on its keel, shields along its gunwale, a dragon at its prow, the chieftain's grave goods heaped about its stern.
Burial niches line the long walls, each with its stone bed and the bones and candles of a sworn man. At the north the seat the Overlord
rose from, up two steps between two runestones, under horns of bone. The way in is the gate in the south, let down. Closed above (the
roof); invisible barrier outside the floor and a lid.
Run from GroidWorld/: python tools/hand_builds/memory_barrow.py <blank 51x32x75 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H, arena_kit as K
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
NX, NZ = 51, 75; CX = 25; LID = 30
X0, X1, Z0, Z1 = 9, 41, 6, 66
P = dict(wall="cobblestone", pier="stripped_dark_oak_log[axis=y]", base="stone_bricks", cap="chiseled_stone_bricks", light="lantern",
         trim="stone_brick_stairs", slab="stone_brick_slab")
def inner(x, z): return X0 <= x <= X1 and Z0 <= z <= Z1
def is_air(x, y, z): return (x, y, z) not in R.b or g(x, y, z) == "air"
def roof_y(x): return 11 + (16 - abs(x - CX))                               # the underside of the roof: 11 at the walls, 27 at the ridge
CHAIN = "chain[axis=y,waterlogged=false]"
POSTS = list(range(Z0 + 2, Z1, 6))                                           # timber posts and rafters every six along the hall

# --- floor ----------------------------------------------------------------------------------------------------------------
for x in range(X0 - 3, X1 + 4):
    for z in range(Z0 - 3, Z1 + 4):
        s(x, 0, z, "stone"); s(x, 1, z, "packed_mud")
for z in range(Z0, Z1 + 1):
    for x in range(CX - 1, CX + 2): s(x, 1, z, "stone_bricks")              # the bier road, gate to seat
for x in range(X0, X1 + 1):
    for z in (Z0, Z1): s(x, 1, z, "stone_bricks")

# --- walls: dry stone below (one stone per bay), wattle between posts above --------------------------------------------------
for x in range(X0 - 3, X1 + 4):
    for z in range(Z0 - 3, Z1 + 4):
        if inner(x, z): continue
        bay = (z - Z0) // 6 if x < X0 or x > X1 else (x - X0) // 6
        stone = ("cobblestone", "mossy_cobblestone", "cobblestone", "stone", "mossy_cobblestone")[bay % 5]
        for y in range(1, 6): s(x, y, z, stone)
        for y in range(6, 11): s(x, y, z, "dark_oak_planks")
for z in POSTS:
    for x in (X0, X1):
        for y in range(2, 11): s(x, y, z, "spruce_log[axis=y]")             # the post stands proud of the wall face
for x in range(X0 - 3, X1 + 4):
    for z in range(Z0 - 3, Z1 + 4):
        if not inner(x, z): s(x, 11, z, "spruce_log[axis=z]" if x in (X0 - 1, X1 + 1) else "dark_oak_planks")   # the wall plate

# --- the roof: planks over rafters, the mound of earth over that ----------------------------------------------------------
for x in range(X0 - 3, X1 + 4):
    ry = roof_y(min(max(x, X0), X1))
    for z in range(Z0 - 3, Z1 + 4):
        if X0 <= x <= X1:
            for y in range(2, ry): s(x, y, z, "air") if inner(x, z) and y > 1 else None
        s(x, ry, z, "spruce_planks"); s(x, ry + 1, z, "coarse_dirt"); s(x, ry + 2, z, "grass_block[snowy=false]")
for z in POSTS:                                                               # rafters under the planks, a tie beam on every other one
    for x in range(X0, X1 + 1): s(x, roof_y(x) - 1, z, "stripped_dark_oak_log[axis=x]")
for i, z in enumerate(POSTS):
    if i % 2: continue
    for x in range(X0, X1 + 1): s(x, 12, z, "dark_oak_log[axis=x]")
    for x in (CX - 8, CX + 8):
        for y in (10, 11): s(x, y, z, CHAIN)
        s(x, 9, z, "lantern[hanging=true,waterlogged=false]")
# the gables: stone up to the roof at both ends
for x in range(X0 - 3, X1 + 4):
    ry = roof_y(min(max(x, X0), X1))
    for z in list(range(Z0 - 3, Z0)) + list(range(Z1 + 1, Z1 + 4)):
        for y in range(12, ry): s(x, y, z, "cobblestone")

# --- burial niches in the long walls, between the posts -------------------------------------------------------------------
for i, z0 in enumerate(POSTS[:-1]):
    if i in (0, len(POSTS) - 2): continue                                    # not by the seat, not by the gate
    for (xw, d) in ((X0, -1), (X1, 1)):
        for z in range(z0 + 2, z0 + 5):
            for y in range(2, 5):
                for k in (0, 1): s(xw + d * k, y, z, "air")                   # the recess, two deep
            s(xw, 5, z, "stone_brick_stairs[facing=%s,half=top,shape=straight,waterlogged=false]" % ("west" if d < 0 else "east"))
            s(xw + d, 2, z, "polished_andesite")                             # the stone bed
            s(xw + d, 3, z, "stone_slab[type=bottom,waterlogged=false]")
        s(xw + d, 4, z0 + 2, "skeleton_skull[rotation=%d]" % (4 if d < 0 else 12))
        s(xw, 2, z0 + 3, "candle[candles=%d,lit=true,waterlogged=false]" % (1 + i % 3)) if (i + d) % 2 else s(xw, 2, z0 + 3, "flower_pot")
        s(xw, 2, z0 + 2, "stone_bricks"); s(xw, 2, z0 + 4, "stone_bricks")

# --- the funeral longship ------------------------------------------------------------------------------------------------
SHIP_Z0, SHIP_Z1 = 28, 50
HALFW = {28: 0, 29: 1, 30: 1, 31: 2, 32: 2, 33: 3, 34: 3, 35: 3, 36: 4, 37: 4, 38: 4, 39: 4, 40: 4, 41: 4, 42: 4, 43: 3, 44: 3, 45: 3,
         46: 2, 47: 2, 48: 1, 49: 1, 50: 0}                               # half the beam at each frame, drawn by hand
for z in range(SHIP_Z0, SHIP_Z1 + 1):
    w = HALFW[z]
    s(CX, 2, z, "stripped_dark_oak_log[axis=z]")                               # the keel
    for dx in range(-w, w + 1):
        if abs(dx) == w and w > 0:
            for y in (2, 3, 4): s(CX + dx, y, z, "dark_oak_planks")           # the strakes
            s(CX + dx, 5, z, "dark_oak_slab[type=bottom,waterlogged=false]")   # the gunwale
        elif w > 0:
            s(CX + dx, 2, z, "dark_oak_planks")                               # the bottom boards
    if w >= 3 and z % 2 == 0:                                                 # shields hung along the gunwale, outside
        for dx in (-w - 1, w + 1):
            s(CX + dx, 4, z, "spruce_trapdoor[facing=%s,half=top,open=true,powered=false,waterlogged=false]" % ("west" if dx < 0 else "east"))
for (z, top, f) in ((SHIP_Z0, 9, "north"), (SHIP_Z1, 7, "south")):           # prow and stern posts rising
    for y in range(2, top): s(CX, y, z, "dark_oak_log[axis=y]")
    s(CX, top, z, "dark_oak_stairs[facing=%s,half=bottom,shape=straight,waterlogged=false]" % ("south" if f == "north" else "north"))
s(CX, 9, SHIP_Z0 - 0, "dark_oak_log[axis=y]"); s(CX, 9, SHIP_Z0 - 1, "dark_oak_log[axis=z]"); s(CX, 10, SHIP_Z0 - 1, "dark_oak_stairs[facing=south,half=bottom,shape=straight,waterlogged=false]")
s(CX, 9, SHIP_Z0 - 2, "dark_oak_stairs[facing=south,half=top,shape=straight,waterlogged=false]")                 # the dragon's jaw
for y in range(3, 9): s(CX, y, 39, "spruce_log[axis=y]")                    # the mast, snapped
for (x, z) in ((CX - 2, 38), (CX + 2, 41), (CX - 1, 44)): s(x, 3, z, "skeleton_skull[rotation=%d]" % ((x + z) % 16))
s(CX + 1, 3, 36, "chest[facing=west,type=single,waterlogged=false]")
# grave goods heaped about the stern
for (x, z, st) in ((CX - 3, 52, "gold_block"), (CX - 2, 52, "raw_gold_block"), (CX - 3, 53, "barrel[facing=up,open=false]"),
                   (CX + 3, 52, "chest[facing=north,type=single,waterlogged=false]"), (CX + 4, 52, "barrel[facing=up,open=true]"),
                   (CX + 3, 53, "gold_block"), (CX - 4, 51, "candle[candles=3,lit=true,waterlogged=false]")):
    s(x, 2, z, st)
s(CX - 3, 3, 52, "candle[candles=2,lit=true,waterlogged=false]")

# --- the seat (north) between two runestones under horns of bone -------------------------------------------------------------
K.dais(s, P, CX - 8, Z0, CX + 8, Z0 + 6, 2, steps=2, top="polished_andesite")
for x in range(CX - 2, CX + 3):
    s(x, 4, Z0 + 1, "stone_bricks")
    for y in range(5, 10 - abs(x - CX)): s(x, y, Z0, "stone_bricks")
s(CX, 4, Z0 + 2, "stone_brick_stairs[facing=north,half=bottom,shape=straight,waterlogged=false]")
for x in (CX - 1, CX + 1): s(x, 4, Z0 + 2, "stone_brick_slab[type=bottom,waterlogged=false]")
for side in (-1, 1):                                                            # horns of bone arching over the seat
    hx = CX + side * 3
    for y in range(4, 11): s(hx, y, Z0, "bone_block[axis=y]")
    s(hx - side, 11, Z0, "bone_block[axis=x]"); s(hx - side, 12, Z0, "bone_block[axis=y]")      # the tip curls in over the seat
for rx in (CX - 11, CX + 11):                                                   # the runestones
    for y in range(2, 9): s(rx, y, Z0 + 3, "stone" if y % 3 else "chiseled_stone_bricks")
    s(rx, 9, Z0 + 3, "stone_slab[type=bottom,waterlogged=false]")
    s(rx, 2, Z0 + 4, "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")
for (x, b) in ((CX - 6, "black_wall_banner"), (CX + 6, "gray_wall_banner")):     # his colours on the end wall either side
    s(x, 9, Z0, "%s[facing=south]" % b)

# --- braziers down the road ---------------------------------------------------------------------------------------------
for z in (20, 58):
    for x in (CX - 4, CX + 4):
        s(x, 2, z, "stone_bricks"); s(x, 3, z, "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")

# --- the gate (south) and isolation --------------------------------------------------------------------------------------
K.gate(s, P, CX, 2, Z1 + 1, "north", w=5, h=7)
for z in range(Z1 + 1, NZ):
    for x in range(CX - 2, CX + 3): s(x, 1, z, "stone_bricks")
K.portcullis(s, CX, 2, Z1 + 1, "north", w=5, h=7)
K.joins(E)
K.contain(E, inner, LID)

E.save(sys.argv[2])
print("saved", sys.argv[2])
