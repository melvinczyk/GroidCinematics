"""The Tide Sourcer's memory arena (memory/arena/reliquary), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Tidewrack Shrine. A tidal flat at low water, closed by a ring of sea stacks. At its north stands a reef of dead coral, and on
it a shrine of dark prismarine whose altar is split; the tide that served it is out. A ship came ashore here long ago: its ribs stand out
of the sand in the east, its mast down across the flat. Tide pools lie where the sand dips (kelp, pickles), wet kelp drifts in lines the
water left. The way in is the south shingle between two stacks. One fighting floor (the sand); open sky (the Hall seals the box).
Run from GroidWorld/: python tools/hand_builds/memory_tidewrack.py <blank 71x40x71 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H, arena_kit as K
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
N = 71; C = 35
SL = "sea_lantern"; SA = "sand"; SS = "sandstone"; GR = "gravel"; ST = "stone"; DP = "dark_prismarine"; PB = "prismarine_bricks"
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
STACKS = [(4, 17, 3, 30), (27, 25, 5, 31), (49, 13, 2, 29), (63, 21, 4, 31), (104, 11, 3, 30), (124, 19, 4, 31),
          (147, 27, 5, 32), (170, 15, 3, 29), (194, 23, 4, 31), (218, 31, 6, 32), (243, 22, 3, 30), (262, 33, 6, 32),
          (289, 26, 4, 31), (312, 19, 5, 32), (336, 24, 3, 30)]                  # (bearing, height, radius, distance): no two alike
for (deg, h, w, dist) in STACKS:
    a = math.radians(deg)
    cx, cz = C + dist * math.cos(a), C + dist * math.sin(a)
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
# --- the wreck: ribs out of the sand in the east, the keel line, the mast across the flat -------------------------------------
for z in range(28, 47): s(50, 1, z, "stripped_dark_oak_log[axis=z]")                 # keel, half buried
for i, z in enumerate(range(29, 47, 3)):
    h = (6, 7, 5, 7, 4, 2)[i]
    for y in range(2, 2 + h):
        s(47 - (1 if y > 4 else 0), y, z, "dark_oak_log[axis=y]"); s(53 + (1 if y > 4 else 0), y, z, "dark_oak_log[axis=y]")
for z in (29, 32, 35): s(50, 2, z, "dark_oak_planks"); s(49, 2, z, "dark_oak_slab[type=bottom,waterlogged=false]")
for x in range(18, 38): s(x, 2, 52, "stripped_spruce_log[axis=x]")                    # the mast
s(28, 3, 52, "spruce_fence[north=false,south=false,east=false,west=false,waterlogged=false]")
s(19, 2, 53, "white_carpet"); s(20, 2, 53, "white_carpet"); s(20, 2, 51, "white_carpet")   # sail cloth in the sand
s(52, 2, 44, "barrel[facing=up,open=false]"); s(46, 2, 34, "barrel[facing=east,open=true]")

# --- wet kelp drift along the tide lines ------------------------------------------------------------------------------------
for (x, z) in ((14, 21), (15, 21), (18, 22), (23, 21), (41, 45), (42, 45), (45, 46), (21, 34)):
    s(x, 2, z, "dried_kelp_block") if (x, z) == (41, 45) else s(x, 2, z, "sea_pickle[pickles=1,waterlogged=false]")

# --- light ------------------------------------------------------------------------------------------------------------------
for (x, z) in ((22, 22), (48, 48), (22, 50), (52, 14)):
    s(x, 2, z, "cobblestone_wall[up=true,north=none,south=none,east=none,west=none,waterlogged=false]"); s(x, 3, z, "lantern[hanging=false,waterlogged=false]")

# === the arena: the stage, the colonnade, the altar arch, the sea gate ==========================================================
P = dict(wall="prismarine_bricks", pier="dark_prismarine", base="dark_prismarine", cap="prismarine_bricks", light="sea_lantern",
         trim="dark_prismarine_stairs", slab="dark_prismarine_slab")
# the stage: a round floor of prismarine one step out of the sand, a compass in it, lights at the points
for x in range(N):
    for z in range(N):
        d = r(x, z)
        if d <= 13.5:
            for y in (2,): s(x, y, z, "prismarine_bricks" if d > 12.5 else "prismarine")
            s(x, 1, z, ST)
K.ring(s, C, C, 12.6, 13.6, 2, K.slab(P))
K.ring(s, C, C, 7.5, 8.4, 2, DP); K.ring(s, C, C, 0, 2.2, 2, DP); s(C, 2, C, SL)
for k in range(4):
    a = k * math.pi / 2
    for t_ in range(3, 13): s(round(C + t_ * math.cos(a)), 2, round(C + t_ * math.sin(a)), DP)
    s(round(C + 8 * math.cos(a + math.pi / 4)), 2, round(C + 8 * math.sin(a + math.pi / 4)), SL)
# the colonnade: twelve round columns on a ring in front of the stacks; lintels where two still stand together
COLS = []
for k in range(12):
    a = math.radians(k * 30 + 15)
    if 75 <= (k * 30 + 15) <= 105: continue                       # the south gap: the way in
    px, pz = round(C + 23 * math.cos(a)), round(C + 23 * math.sin(a))
    h = (12, 12, 4, 12, 0, 12, 12, 7, 12, 2, 12, 12)[k]
    COLS.append((px, pz, h))
    for dx in (-1, 0, 1):
        for dz in (-1, 0, 1):
            s(px + dx, 2, pz + dz, DP)
    for y in range(3, 3 + h):
        for (dx, dz) in ((0, 0), (1, 0), (0, 1), (1, 1)): s(px + dx, y, pz + dz, PB if (y % 4) else DP)
    if h == 12:
        for dx in (-1, 0, 1, 2):
            for dz in (-1, 0, 1, 2): s(px + dx, 15, pz + dz, DP)
        s(px, 16, pz, SL)
    elif h > 0:
        s(px + 2, 2, pz, PB); s(px + 2, 2, pz + 1, PB)           # a drum fallen beside the stump
for (a, b) in zip(COLS, COLS[1:]):
    (x1, z1, h1), (x2, z2, h2) = a, b
    if h1 == 12 and h2 == 12:
        n = max(abs(x2 - x1), abs(z2 - z1))
        for i in range(1, n):
            x = round(x1 + (x2 - x1) * i / n); z = round(z1 + (z2 - z1) * i / n)
            s(x, 15, z, DP); s(x, 14, z, K.slab(P, "top"))
# the reef altar raised: three broad steps up to it, an arch over it with the light in its keystone
K.dais(s, P, 27, 5, 43, 17, 2, steps=3, top=DP)
s(34, 5, 11, DP); s(36, 5, 11, DP); s(35, 5, 11, "conduit[waterlogged=false]")
s(34, 6, 11, "prismarine_brick_stairs[facing=east,half=bottom,shape=straight,waterlogged=false]")
s(36, 6, 11, "prismarine_brick_stairs[facing=west,half=bottom,shape=straight,waterlogged=false]")
for x in (29, 30, 40, 41):
    for y in range(5, 19): s(x, y, 7, DP if x in (29, 41) else PB); s(x, y, 8, PB)
for x in range(29, 42):
    hy = 19 - (1 if x in (31, 39) else 0)
    for y in (hy, 19, 20): s(x, y, 7, DP); s(x, y, 8, DP)
for x in (31, 39): s(x, 18, 7, K.stair(P, "east" if x == 31 else "west", "top")); s(x, 18, 8, K.stair(P, "east" if x == 31 else "west", "top"))
s(35, 21, 7, SL); s(35, 22, 7, K.slab(P))
for x in (32, 33, 37, 38): s(x, 5, 8, "dead_brain_coral_block")
# the sea gate (south): an arch through the rock, its jambs dressed
SG = dict(P); SG.update(wall="stone", pier="dark_prismarine", base="stone_bricks", cap="dark_prismarine", trim="stone_brick_stairs", slab="stone_brick_slab")
for z in range(56, 70):
    for x in range(28, 43):
        if (x, 2, z) in R.b and r(x, z) > 27: pass
K.gate(s, SG, C, 2, 61, "north", w=7, h=10)
for x in range(C - 5, C + 6):
    for z in range(58, 66):
        for y in range(2, 15):
            if (x, y, z) not in R.b and abs(x - C) >= 4: s(x, y, z, "stone")

E.save(sys.argv[2])
print("saved", sys.argv[2])
