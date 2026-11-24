"""The Tide Sourcer's memory arena (memory/arena/reliquary), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Tidewrack Shrine. A tidal flat at low water, closed by a ring of sea stacks. At its north stands a reef of dead coral, and on
it a shrine of dark prismarine whose altar is split; the tide that served it is out. A ship came ashore here long ago: its ribs stand out
of the sand in the east, its mast down across the flat. Tide pools lie where the sand dips (kelp, pickles), wet kelp drifts in lines the
water left. The way in is the south shingle between two stacks. One fighting floor (the sand); open sky (the Hall seals the box).
Run from GroidWorld/: python tools/hand_builds/memory_tidewrack.py <blank 71x36x71 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
N = 71; C = 35
SA = "sand"; SS = "sandstone"; GR = "gravel"; ST = "stone"; DP = "dark_prismarine"; PB = "prismarine_bricks"
W = "water[level=0]"

# --- the flat: sand, with broad bands of wet gravel the tide left (by hand: x ranges per z band) ----------------------------
def r(x, z): return math.hypot(x - C, z - C)
flat = {(x, z) for x in range(N) for z in range(N) if r(x, z) <= 27}
for (x, z) in flat: s(x, 0, z, ST); s(x, 1, z, SA)
BANDS = [(20, 22, 12, 30), (21, 24, 31, 36), (40, 44, 20, 30), (44, 47, 33, 52), (46, 49, 14, 28)]   # (z1, z2, x1, x2): tide lines
for (z1, z2, x1, x2) in BANDS:
    for z in range(z1, z2 + 1):
        for x in range(x1, x2 + 1):
            if (x, z) in flat: s(x, 1, z, GR)
# the south shingle, the way in
for (x, z) in flat:
    if z >= 54: s(x, 1, z, GR if (x // 4 + z // 3) % 2 else "cobblestone")

# --- tide pools: each drawn cell by cell (depth 1 or 2) -----------------------------------------------------------------------
POOLS = {
    (14, 34): ["..11..", ".1221.", "112221", ".1221.", "..11.."],
    (48, 22): [".111.", "11211", ".122.", "..1.."],
    (24, 46): ["111", "121", "11."],
}
for (x0, z0), rows in POOLS.items():
    for dz, row in enumerate(rows):
        for dx, c in enumerate(row):
            if c == ".": continue
            x, z = x0 + dx, z0 + dz
            s(x, 1, z, W if c == "1" else "seagrass")                 # deeper cells grow seagrass
for (x, z) in ((16, 36), (49, 24)): s(x, 1, z, "sea_pickle[pickles=2,waterlogged=true]")

# --- the sea stacks: a ring of rock pillars, heights and widths by hand --------------------------------------------------
STACKS = [(0, 22, 3), (20, 26, 4), (38, 18, 3), (55, 24, 4), (75, 15, 3), (95, 12, 2), (115, 20, 3), (140, 24, 4),
          (162, 19, 3), (182, 26, 4), (205, 21, 3), (228, 28, 5), (250, 25, 4), (270, 30, 5), (292, 27, 4), (315, 23, 4), (338, 18, 3)]
for (deg, h, w) in STACKS:
    a = math.radians(deg)
    cx, cz = C + 30 * math.cos(a), C + 30 * math.sin(a)
    for x in range(N):
        for z in range(N):
            d = math.hypot(x - cx, z - cz)
            if d <= w:
                hh = round(h * (1 - (d / (w + 1)) ** 2))
                s(x, 0, z, ST); s(x, 1, z, ST)
                for y in range(2, 2 + hh): s(x, y, z, "stone" if y < 2 + hh - 3 or y < 6 else "andesite")
                if hh >= 6: s(x, 2 + hh - 1, z, "stone")
# the gaps between the stacks: low rock walls so the ring is closed (sealed above by the Hall's barrier)
for x in range(N):
    for z in range(N):
        if 27 < r(x, z) <= 33 and (x, 2, z) not in R.b:
            s(x, 0, z, ST); s(x, 1, z, ST); s(x, 2, z, ST); s(x, 3, z, "cobblestone" if (x + z) % 5 == 0 else ST)
# the south way in between two stacks: shingle, no wall
for x in range(30, 41):
    for z in range(61, 66):
        for y in (2, 3): R.b.pop((x, y, z), None)
        s(x, 1, z, GR)

# --- the coral reef and the split shrine (north) -----------------------------------------------------------------------------
REEF = ["....dddd....", "..ddDDDDdd..", ".dDDDDDDDDd.", "dDDDDDDDDDDd", ".dDDDDDDDDd.", "..dd....dd.."]
for dz, row in enumerate(REEF):
    for dx, c in enumerate(row):
        if c == ".": continue
        x, z = 29 + dx, 9 + dz
        s(x, 2, z, "dead_brain_coral_block" if (dx + dz) % 3 else "dead_tube_coral_block")
        if c == "D": s(x, 3, z, "dead_brain_coral_block" if dx % 2 else "dead_fire_coral_block")
for (x, z) in ((30, 15), (38, 15), (29, 13), (40, 12)): s(x, 2, z, "dead_horn_coral_fan[waterlogged=false]")
# the shrine on the reef
for x in range(32, 39):
    for z in range(9, 14): s(x, 4, z, DP)
for (x, z) in ((32, 9), (38, 9), (32, 13), (38, 13)):
    for y in range(5, 11): s(x, y, z, PB)
    s(x, 11, z, "sea_lantern")
for x in range(32, 39): s(x, 11, 9, DP)
s(34, 5, 11, DP); s(36, 5, 11, DP)                       # the altar split in two halves
s(34, 6, 11, "prismarine_brick_stairs[facing=east,half=bottom,shape=straight,waterlogged=false]")
s(36, 6, 11, "prismarine_brick_stairs[facing=west,half=bottom,shape=straight,waterlogged=false]")
s(35, 5, 11, "conduit[waterlogged=false]")               # what it held, still lying in the split
for x in range(33, 38): s(x, 4, 14, "dark_prismarine_stairs[facing=north,half=bottom,shape=straight,waterlogged=false]")
for x in range(33, 38): s(x, 3, 15, "dark_prismarine_stairs[facing=north,half=bottom,shape=straight,waterlogged=false]")

# --- the wreck: ribs out of the sand in the east, the keel line, the mast across the flat -------------------------------------
for z in range(28, 47): s(50, 1, z, "stripped_dark_oak_log[axis=z]")                 # keel, half buried
for i, z in enumerate(range(29, 47, 3)):
    h = (6, 7, 5, 7, 4, 2)[i]
    for y in range(2, 2 + h):
        s(47 - (1 if y > 4 else 0), y, z, "dark_oak_log[axis=y]"); s(53 + (1 if y > 4 else 0), y, z, "dark_oak_log[axis=y]")
for z in (29, 32, 35): s(50, 2, z, "dark_oak_planks"); s(49, 2, z, "dark_oak_slab[type=bottom,waterlogged=false]")
for x in range(26, 46): s(x, 2, 40, "stripped_spruce_log[axis=x]")                    # the mast
s(36, 3, 40, "spruce_fence[north=false,south=false,east=false,west=false,waterlogged=false]")
s(27, 2, 41, "white_carpet"); s(28, 2, 41, "white_carpet"); s(28, 2, 39, "white_carpet")   # sail cloth in the sand
s(52, 2, 44, "barrel[facing=up,open=false]"); s(46, 2, 34, "barrel[facing=east,open=true]")

# --- wet kelp drift along the tide lines ------------------------------------------------------------------------------------
for (x, z) in ((14, 21), (15, 21), (18, 22), (23, 21), (41, 45), (42, 45), (45, 46), (21, 34)):
    s(x, 2, z, "dried_kelp_block") if (x, z) == (41, 45) else s(x, 2, z, "sea_pickle[pickles=1,waterlogged=false]")

# --- light ------------------------------------------------------------------------------------------------------------------
for (x, z) in ((22, 22), (48, 48), (22, 50), (52, 14)):
    s(x, 2, z, "cobblestone_wall[up=true,north=none,south=none,east=none,west=none,waterlogged=false]"); s(x, 3, z, "lantern[hanging=false,waterlogged=false]")

E.save(sys.argv[2])
print("saved", sys.argv[2])
