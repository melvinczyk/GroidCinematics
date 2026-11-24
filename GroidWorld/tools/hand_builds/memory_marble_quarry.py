"""The Marble Guardian's memory arena (memory/arena/marble_forge), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Sculptors' Quarry. An open marble pit where the guardians were cut. Its north face is worked in benches up to a cliff, and in the
cliff sits a colossal figure half freed: head and shoulders out, its right side still raw stone under scaffolding. West, a timber derrick
still holds a block over the floor on its chain. Blocks cut and waiting lie on rollers; a column was being raised in the east and fell
off its plinth in drums. The sculptors' bench (stonecutter, grindstone, anvil, barrels) is in the south-west corner, and on the player's
side a colonnade was never finished: some shafts full height, most stubs. One fighting floor; open sky (the Hall seals the box).
Run from GroidWorld/: python tools/hand_builds/memory_marble_quarry.py <blank 57x32x57 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
N = 57; C = 28
CA = "calcite"; DI = "polished_diorite"; SQ = "smooth_quartz"; QB = "quartz_bricks"; CQ = "chiseled_quartz_block"
QP = "quartz_pillar[axis=y]"

# --- the pit: ground, floor and the bench rim --------------------------------------------------------------------------------
# rim height by bearing, drawn by hand in 15-degree steps, starting east and turning south (0 = east, 6 = south, 12 = west, 18 = north)
RIM = [9, 8, 6, 4, 3, 2, 2, 2, 3, 3, 5, 7, 9, 10, 12, 14, 17, 19, 19, 18, 16, 15, 12, 10]
def bearing(x, z): return int(((math.degrees(math.atan2(z - C, x - C)) + 360) % 360) // 15)
def rim_h(x, z, r):
    full = RIM[bearing(x, z)]
    step = min(4, int((r - 21) / 2) + 1)          # quarry benches: each two blocks out, a step up
    return max(1, round(full * step / 4))
cells = {}
for x in range(N):
    for z in range(N):
        r = math.hypot(x - C, z - C)
        if r > 28.4: continue
        s(x, 0, z, "stone"); s(x, 1, z, DI)
        if r > 21: cells[(x, z)] = rim_h(x, z, r)
for (x, z), h in cells.items():
    for y in range(2, 2 + h): s(x, y, z, CA)
# broad patches on the bench tops: cut faces stay calcite, the worked benches of the north-east are diorite (where the blocks came out)
for (x, z), h in cells.items():
    if 15 <= bearing(x, z) <= 20 and x > C: s(x, 1 + h, z, DI)

# --- the floor --------------------------------------------------------------------------------------------------------------
for x in range(N):
    for z in range(N):
        r = math.hypot(x - C, z - C)
        if r <= 21 and 9.5 <= r <= 10.5: s(x, 1, z, QB)                          # the setting-out ring
for z in range(8, 50):
    for x in (27, 28, 29):
        if (x, z) not in cells: s(x, 1, z, SQ)                                    # the haul road to the figure
s(C, 1, C, CQ)
# cutting dust where the north-east benches were worked: one broad patch of calcite floor
for x in range(33, 45):
    for z in range(9, 20):
        if (x, z) not in cells and math.hypot(x - 40, z - 13) < 6.5 - (x % 3 == 0 and z % 4 == 0): s(x, 1, z, CA)

# --- the half-freed figure in the north cliff --------------------------------------------------------------------------------
for x in range(19, 38):                                   # cliff backing behind it, so its head never shows sky behind
    for z in range(0, 6):
        if (x, z) in cells:
            for y in range(2, 25): s(x, y, z, CA)
for x in range(20, 37):                                   # shoulders, out of the face
    for y in range(2, 13):
        for z in (5, 6, 7):
            if x <= 28 or z <= 5: s(x, y, z, SQ if x <= 28 else CA)
for x in range(23, 34):                                   # head
    for y in range(13, 23):
        for z in (5, 6, 7, 8):
            if (x in (23, 33)) and y in (13, 22): continue
            s(x, y, z, SQ if x <= 28 else CA)
for x in range(22, 35): s(x, 23, 6, CA); s(x, 23, 5, CA)
# face (the finished left half and the rough right half meet on the nose)
for x in (25, 26): s(x, 18, 8, "air"); s(x, 18, 7, "polished_blackstone")          # left eye cut
s(31, 18, 8, CA); s(30, 18, 8, "stone")                                             # right eye only marked out
s(28, 17, 9, QP); s(28, 16, 9, "quartz_stairs[facing=north,half=bottom]")           # nose
for x in range(26, 29): s(x, 14, 8, "quartz_slab[type=top]")                        # mouth, half carved
s(24, 21, 8, "quartz_stairs[facing=south,half=top]"); s(25, 21, 8, "quartz_stairs[facing=south,half=top]")   # brow
# the arm and hand resting on the floor, as cover
for x in range(18, 23):
    for z in range(8, 12): s(x, 2, z, SQ)
for x in range(19, 22): s(x, 3, 9, SQ); s(x, 3, 10, SQ)
for z in range(8, 12): s(18, 3, z, "quartz_stairs[facing=west,half=bottom]")
# scaffolding up the rough right side
for (x, z) in ((34, 9), (35, 9), (34, 10)):
    for y in range(2, 20): s(x, y, z, "scaffolding[bottom=false,distance=0,waterlogged=false]")
for x in range(30, 36): s(x, 20, 9, "scaffolding[bottom=false,distance=0,waterlogged=false]")

# --- the derrick (west) ------------------------------------------------------------------------------------------------------
for z in (25, 31):
    for y in range(2, 16): s(9, y, z, "spruce_log[axis=y]")
for z in range(24, 33): s(9, 16, z, "spruce_log[axis=z]")
for x in range(10, 19): s(x, 16, 28, "stripped_spruce_log[axis=x]")              # the boom
s(10, 15, 28, "spruce_fence[north=false,south=false,east=false,west=false,waterlogged=false]")
for y in range(10, 16): s(17, y, 28, "chain[axis=y,waterlogged=false]")
for x in range(16, 19):
    for y in range(7, 10):
        for z in range(27, 30): s(x, y, z, CA)
s(17, 9, 28, "chain[axis=y,waterlogged=false]")                                    # the chain runs into the lifting eye
s(17, 10, 28, "chain[axis=y,waterlogged=false]")
for y in range(2, 5): s(9, y, 26, "spruce_planks"); s(9, y, 30, "spruce_planks")  # the winch cheeks
s(9, 3, 27, "stripped_spruce_log[axis=z]"); s(9, 3, 29, "stripped_spruce_log[axis=z]"); s(9, 3, 28, "stripped_spruce_log[axis=z]")
for y in range(13, 16): s(13, y, 28, "chain[axis=y,waterlogged=false]")
s(13, 12, 28, "lantern[hanging=true,waterlogged=false]")

# --- blocks on rollers ----------------------------------------------------------------------------------------------------
def block_on_rollers(x0, z0, w, d, h, axis):
    for i in range(w):
        for k in range(d):
            for y in range(3, 3 + h): s(x0 + i, y, z0 + k, CA)
    for i in ((0, w - 1) if axis == "z" else range(w)):
        for k in (range(d) if axis == "z" else (0, d - 1)):
            s(x0 + i, 2, z0 + k, "stripped_birch_log[axis=%s]" % axis)
    for i in range(w):
        for k in range(d):
            if (x0 + i, 2, z0 + k) not in R.b: s(x0 + i, 2, z0 + k, "air")
block_on_rollers(35, 22, 3, 4, 3, "z")
block_on_rollers(18, 35, 4, 3, 2, "x")
s(36, 6, 23, "tripwire_hook[attached=false,facing=north,powered=false]") if False else None
# a third block half out of the bench, still on its sawn bed
for x in range(40, 44):
    for y in range(2, 5):
        for z in range(31, 34): s(x, y, z, CA)
for y in range(2, 5): s(39, y, 31, "air")

# --- the column that fell off its plinth (east) -----------------------------------------------------------------------------
for x in range(44, 47):
    for z in range(16, 19): s(x, 2, z, CQ)
s(45, 3, 17, QP); s(45, 4, 17, "quartz_slab[type=bottom]")
for x in (34, 35, 36, 38, 39, 41, 42):
    s(x, 2, 18, "quartz_pillar[axis=x]")
s(43, 2, 18, CQ)                                                                    # the capital, rolled clear

# --- the unfinished colonnade on the player's side --------------------------------------------------------------------------
COL = [(14, 45, 8), (19, 48, 3), (24, 50, 2), (33, 50, 7), (38, 48, 2), (43, 45, 5)]
for (x, z, h) in COL:
    s(x, 2, z, CQ)
    for y in range(3, 3 + h): s(x, y, z, QP)
    if h >= 7: s(x, 3 + h, z, CQ)
for x in range(9, 48):                                                              # its footing, laid all along before work stopped
    for z in range(40, 54):
        r = math.hypot(x - C, z - C)
        if 21.5 <= r <= 22.5 and (x, 2, z) not in R.b: s(x, 2, z, "quartz_slab[type=bottom]")
for z in (45, 46): s(16, 2, z, QP.replace("axis=y", "axis=z"))                       # a shaft lying where it was dropped

# --- the sculptors' bench (south-west) --------------------------------------------------------------------------------------
s(11, 2, 37, "stonecutter[facing=east]"); s(11, 2, 38, "grindstone[face=floor,facing=east]")
s(12, 2, 40, "anvil[facing=north]"); s(10, 2, 40, "barrel[facing=up,open=false]"); s(10, 3, 40, "barrel[facing=up,open=false]")
s(10, 2, 41, "barrel[facing=up,open=false]"); s(13, 2, 36, "crafting_table")
for z in range(36, 39): s(14, 2, z, "spruce_slab[type=top]")
s(14, 3, 36, CQ); s(14, 3, 37, "quartz_stairs[facing=east,half=bottom]")          # a small piece on the bench
s(12, 2, 42, "cauldron")

# --- braziers ---------------------------------------------------------------------------------------------------------------
for (x, z) in ((15, 15), (41, 41), (14, 41), (42, 14)):
    s(x, 2, z, CQ); s(x, 3, z, "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")

E.save(sys.argv[2])
print("saved", sys.argv[2])
