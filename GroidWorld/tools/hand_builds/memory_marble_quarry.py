"""The Marble Guardian's memory arena (memory/arena/marble_forge), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Sculptors' Court. An octagonal court cut down into a marble quarry, where the guardians were carved and set to stand. The walls
are the quarry's own faces, dressed with sixteen marble piers; between them the bays are still raw stone, some with a guardian left
half-cut in its niche, one with the derrick that lifted them. At the north the court's reason: a seated colossus cut from the living
rock, head and shoulders free, its right side never finished; the guardian stands on the dais at its feet between two obelisks. The
fighting floor is a sunken ring of polished stone inlaid with the setting-out figure (two rings, eight spokes, pale lights at the spoke
ends) and a walk one step up round it. Blocks on rollers lie where work stopped, as cover. The way in is the great gate in the south.
Open sky (the Hall seals the box).
Run from GroidWorld/: python tools/hand_builds/memory_marble_quarry.py <blank 61x40x61 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H, arena_kit as K
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
N = 61; C = 30
P = dict(wall="calcite", pier="quartz_pillar[axis=y]", base="polished_deepslate", cap="chiseled_quartz_block", light="pearlescent_froglight",
         trim="quartz_stairs", slab="quartz_slab")
DI = "polished_diorite"; SQ = "smooth_quartz"; CA = "calcite"
WALL_IN = 25; WALL_H = 16
def octo(x, z, d): return max(abs(x - C), abs(z - C)) <= d and abs(x - C) + abs(z - C) <= d + 15

# --- ground, the walk and the sunken ring -----------------------------------------------------------------------------------
RING = 19
for x in range(N):
    for z in range(N):
        if not octo(x, z, WALL_IN + 3): continue
        s(x, 0, z, "stone")
        r = math.hypot(x - C, z - C)
        if r <= RING: s(x, 1, z, DI)
        else: s(x, 1, z, "stone"); s(x, 2, z, "polished_andesite" if octo(x, z, WALL_IN) else CA)
K.ring(s, C, C, RING - 0.5, RING + 0.6, 2, "polished_deepslate_slab[type=bottom,waterlogged=false]", only=("polished_andesite",), g=g)       # the ring's kerb, a half step
# the setting-out figure
K.ring(s, C, C, 5.5, 6.4, 1, "quartz_bricks"); K.ring(s, C, C, 13.5, 14.4, 1, "quartz_bricks")
for k in range(8):
    a = k * math.pi / 4
    for t in range(7, 19):
        x, z = round(C + t * math.cos(a)), round(C + t * math.sin(a))
        s(x, 1, z, SQ)
    s(round(C + 14 * math.cos(a)), 1, round(C + 14 * math.sin(a)), P["light"])
for x in range(C - 2, C + 3):
    for z in range(C - 2, C + 3):
        if abs(x - C) + abs(z - C) <= 3: s(x, 1, z, SQ)
s(C, 1, C, P["cap"])

# --- the walls: raw quarry face, three thick, sixteen piers -----------------------------------------------------------------
for x in range(N):
    for z in range(N):
        if octo(x, z, WALL_IN + 3) and not octo(x, z, WALL_IN):
            for y in range(1, WALL_H + 1): s(x, y, z, CA)
# no band round the wall: the quarry's strata carry it (the life section, below)
PIERS = [("north", x, 4) for x in (14, 22, 38, 46)] + [("south", x, 56) for x in (14, 22, 38, 46)] + \
        [("west", 4, z) for z in (14, 22, 30, 38, 46)] + [("east", 56, z) for z in (14, 22, 30, 38, 46)]
FACE = {"north": "south", "south": "north", "west": "east", "east": "west"}
for (side, x, z) in PIERS:
    f = FACE[side]; fx, fz = K.OUT[f]
    K.pier(s, P, x + fx * 1, 3, z + fz * 1, f, WALL_H - 1)
# the chamfered corners: a tower each, a brazier on top
for (cx, cz) in ((10, 10), (50, 10), (10, 50), (50, 50)):
    for x in range(cx - 2, cx + 3):
        for z in range(cz - 2, cz + 3):
            for y in range(2, WALL_H + 4): s(x, y, z, P["base"] if y < 4 or y > WALL_H + 1 else CA)
    for x in range(cx - 2, cx + 3):
        for z in range(cz - 2, cz + 3):
            if x in (cx - 2, cx + 2) or z in (cz - 2, cz + 2): s(x, WALL_H + 4, z, K.slab(P))
    s(cx, WALL_H + 4, cz, P["cap"]); s(cx, WALL_H + 5, cz, "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")

# --- the bays: each its own -------------------------------------------------------------------------------------------------
def niche(x, z, side):
    """A tall niche cut in the wall's face, with a guardian left half-cut in it."""
    f = FACE[side]; fx, fz = K.OUT[f]; lx, lz = abs(fz), abs(fx)
    for i in (-1, 0, 1):
        for y in range(3, 11):
            s(x + lx * i - fx, y, z + lz * i - fz, "air")
        s(x + lx * i - fx, 10, z + lz * i - fz, K.stair(P, side, "top"))
        s(x + lx * i - fx, 2, z + lz * i - fz, P["base"])
    # the figure: legs, body, a head only blocked out
    s(x - fx, 3, z - fz, SQ); s(x - fx, 4, z - fz, SQ); s(x - fx, 5, z - fz, "smooth_quartz"); s(x - fx, 6, z - fz, "smooth_quartz")
    s(x - fx, 7, z - fz, CA); s(x - fx, 8, z - fz, CA)
    for i in (-1, 1): s(x + lx * i - fx, 6, z + lz * i - fz, K.slab(P, "top"))
for (side, x, z) in (("west", 4, 18), ("west", 4, 42), ("east", 56, 18), ("east", 56, 34), ("north", 18, 4), ("north", 42, 4)):
    niche(x, z, side)
# the east bay at z 42: the face was being worked; a block half out on its sawn bed, chains from a beam
for y in range(3, 7):
    for z in range(40, 45): s(53, y, z, CA); s(52, y, z, CA)
for z in range(39, 46): s(54, 12, z, "stripped_spruce_log[axis=z]")
for y in range(8, 12): s(54, y, 40, "chain[axis=y,waterlogged=false]"); s(54, y, 44, "chain[axis=y,waterlogged=false]")
s(54, 7, 40, CA); s(54, 7, 44, CA)
# the west bay at z 26-34: the derrick that lifted the guardians, its boom out over the walk, a block hanging
for z in (27, 33):
    for y in range(3, 17): s(7, y, z, "spruce_log[axis=y]")
for z in range(26, 35): s(7, 17, z, "spruce_log[axis=z]")
for x in range(7, 16): s(x, 17, 30, "stripped_spruce_log[axis=x]")
for x in (8, 9): s(x, 16, 30, "spruce_fence[north=false,south=false,east=%s,west=%s,waterlogged=false]" % ("true" if x == 8 else "false", "true" if x == 9 else "false"))
for y in range(11, 17): s(14, y, 30, "chain[axis=y,waterlogged=false]")
for x in range(13, 16):
    for y in range(8, 11):
        for z in range(29, 32): s(x, y, z, CA)
for y in range(3, 6): s(7, y, 28, "spruce_planks"); s(7, y, 32, "spruce_planks")
for z in range(28, 33): s(7, 4, z, "stripped_spruce_log[axis=z]")

# --- the colossus (north) ---------------------------------------------------------------------------------------------------
for x in range(19, 42):                                    # the rock it is cut from rises behind it
    for z in range(1, 6):
        for y in range(1, 34 - abs(x - 30) // 3): s(x, y, z, CA)
for x in range(20, 41):                                    # body and knees
    for y in range(3, 15):
        for z in (5, 6, 7):
            s(x, y, z, SQ if x <= 30 else CA)
for x in list(range(21, 26)) + list(range(35, 40)):        # the knees forward, the shins down to the dais
    for y in range(3, 12):
        for z in (8, 9):
            s(x, y, z, SQ if x <= 30 else CA)
    s(x, 11, 10, K.stair(P, "north", "bottom") if x <= 30 else CA)
for x in range(24, 37):                                    # chest and shoulders
    for y in range(15, 23):
        for z in (4, 5, 6): s(x, y, z, SQ if x <= 30 else CA)
for x in range(25, 36):
    for z in (6, 7): s(x, 21, z, SQ if x <= 30 else CA)
for x in range(26, 35):                                    # head
    for y in range(23, 31):
        for z in (4, 5, 6, 7): s(x, y, z, SQ if x <= 30 else CA)
for x in (28, 29): s(x, 27, 7, "air"); s(x, 27, 6, P["light"])             # the finished eye, lit
s(32, 27, 7, "stone")                                                     # the other only marked out
s(30, 26, 8, "quartz_pillar[axis=y]"); s(30, 25, 8, K.stair(P, "north"))   # nose
for x in range(28, 31): s(x, 24, 7, K.slab(P, "top"))                     # mouth
for x in range(26, 31): s(x, 29, 8, K.stair(P, "north", "top"))           # brow over the finished half
for x in (26, 34): s(x, 31, 5, P["cap"])                                  # the crown's two horns
# hands resting on the knees
for x in list(range(21, 25)) + list(range(36, 40)):
    for z in (8, 9, 10): s(x, 12, z, SQ if x <= 30 else CA)
# scaffolding up its rough side
for (x, z) in ((41, 8), (42, 8), (41, 9)):
    for y in range(2, 26): s(x, y, z, "scaffolding[bottom=false,distance=0,waterlogged=false]")
for x in range(35, 43): s(x, 26, 8, "scaffolding[bottom=false,distance=0,waterlogged=false]")
# the dais at its feet and the two obelisks
K.dais(s, P, 23, 10, 37, 16, 2, steps=2, top=SQ)
s(30, 4, 13, P["cap"])
for ox in (20, 40):
    for x in (ox - 1, ox, ox + 1):
        for z in (13, 14, 15): s(x, 2, z, P["base"]); s(x, 3, z, K.slab(P))
    for y in range(3, 19): s(ox, y, 14, "quartz_pillar[axis=y]")
    s(ox, 19, 14, P["cap"]); s(ox, 20, 14, P["light"]); s(ox, 21, 14, K.slab(P))
    s(ox, 9, 14, P["light"])

# --- the great gate (south) -------------------------------------------------------------------------------------------------
K.gate(s, P, C, 3, 55, "north", w=7, h=10)
for z in range(56, 61):                                    # the ramp down to the walk, and the road out
    for x in range(C - 3, C + 4): s(x, 2, z, SQ); s(x, 1, z, "stone")
for z in range(46, 56):                                    # the haul road across the walk, polished, to the ring
    for x in range(C - 1, C + 2): s(x, 2, z, DI)

# --- cover: blocks on rollers where work stopped ------------------------------------------------------------------------------
def block(x0, z0, w, d, h, axis):
    for i in range(w):
        for k in range(d):
            for y in range(3, 3 + h): s(x0 + i, y, z0 + k, CA)
            s(x0 + i, 2, z0 + k, "stripped_birch_log[axis=%s]" % axis if (axis == "z" and i in (0, w - 1)) or (axis == "x" and k in (0, d - 1)) else "air")
block(18, 22, 3, 4, 3, "z"); block(39, 33, 4, 3, 2, "x"); block(36, 19, 2, 3, 3, "z")
# a fallen column across the south-west of the ring, its capital rolled clear
for x in (14, 15, 16, 18, 19): s(x, 2, 36, "quartz_pillar[axis=x]")
s(21, 2, 37, P["cap"])

# === life: what the court looks like after the work stopped and the guardian woke ==============================================
def wall_cell(x, z): return octo(x, z, WALL_IN + 3) and not octo(x, z, WALL_IN)
def is_air(x, y, z): return (x, y, z) not in R.b or g(x, y, z) == "air"
def floor_top(x, z):
    y = 1
    while not is_air(x, y + 1, z): y += 1
    return y + 1                                                        # the first free cell over the floor at (x, z)
def put(x, z, st): s(x, floor_top(x, z), z, st)
VINE_W = "vine[east=false,north=false,south=false,up=false,west=true]"

# --- the quarry face: tilted strata (a diorite bed and a tuff bed dipping to the south-east), and the face rising behind the
#     court in rough benches toward the colossus (height by bearing, by hand; 0 = east, 6 = south, 12 = west, 18 = north)
RISE = [3, 2, 1, 0, 0, 0, 0, 0, 0, 1, 2, 4, 5, 7, 9, 11, 13, 14, 14, 13, 11, 9, 7, 5]
for x in range(N):
    for z in range(N):
        if not wall_cell(x, z): continue
        dip = (x + (60 - z)) // 9
        for y in range(2, WALL_H + 1):
            if g(x, y, z) != "calcite": continue
            if y in (6 + dip % 6, 7 + dip % 6): s(x, y, z, "diorite")
            elif y == 12 + dip % 4: s(x, y, z, "tuff")
        b = int(((math.degrees(math.atan2(z - C, x - C)) + 360) % 360) // 15)
        outer = max(abs(x - C), abs(z - C)) - WALL_IN            # 1..3: the back cells rise more
        for y in range(WALL_H + 1, WALL_H + 1 + RISE[b] * outer // 3): s(x, y, z, "calcite" if y % 7 else "diorite")

# --- the seep (west wall, z 24): water out of a crack high in the face, down into a basin in the walk; moss and ferns round it -----
for y in range(3, 14): s(5, y, 24, "water[level=8]")
s(4, 14, 24, "water[level=0]")
for (x, z) in ((6, 23), (6, 24), (6, 25), (7, 24)): s(x, 2, z, "water[level=0]")
for (x, z) in ((5, 23), (5, 25), (7, 23), (7, 25), (8, 24)): s(x, 2, z, "mossy_stone_bricks")
MOSS = {(6, 20): 1, (7, 20): 1, (6, 21): 2, (7, 21): 2, (8, 21): 1, (6, 22): 2, (7, 22): 2, (8, 22): 2, (9, 22): 1, (8, 23): 2,
        (9, 23): 2, (9, 24): 2, (8, 25): 2, (9, 25): 2, (10, 25): 1, (6, 26): 2, (7, 26): 2, (8, 26): 2, (9, 26): 1, (6, 27): 1,
        (7, 27): 1, (10, 23): 1, (10, 24): 1, (11, 24): 1}
for (x, z), m in MOSS.items():
    if g(x, 2, z) == "polished_andesite":
        s(x, 2, z, "moss_block" if m == 2 else "mossy_cobblestone")
        if m == 2 and (x + z) % 3 == 0: s(x, 3, z, "fern")
        elif m == 2 and (x + z) % 3 == 1: s(x, 3, z, "moss_carpet")
for (z, top) in ((21, 10), (22, 12), (26, 11), (27, 8)):          # ivy down the wet face either side of the fall
    for y in range(4, top):
        if is_air(5, y, z) and g(4, y, z) in ("calcite", "diorite", "tuff"): s(5, y, z, VINE_W)

# --- a birch rooted in rubble on the north-east tower -----------------------------------------------------------------------
TB = WALL_H + 5
for (dx, dz) in ((-1, 0), (0, 1), (1, 1), (0, 0)): s(50 + dx, TB - 1, 10 + dz, "rooted_dirt")
for y in range(TB, TB + 5): s(50, y, 10, "birch_log[axis=y]")
s(51, TB + 3, 10, "birch_log[axis=x]"); s(52, TB + 4, 10, "birch_log[axis=x]")
for (dx, dy, dz) in ((0, 5, 0), (1, 5, 0), (-1, 5, 0), (0, 5, 1), (0, 5, -1), (0, 6, 0), (1, 4, 1), (2, 5, 0),
                     (2, 4, 1), (3, 5, 0), (2, 5, 1), (3, 4, 0), (2, 6, 0), (-1, 5, 1), (1, 6, 0), (3, 5, 1)):
    p_ = (50 + dx, TB + dy, 10 + dz)
    if is_air(*p_): s(*p_, "birch_leaves[distance=1,persistent=true,waterlogged=false]")

# --- the collapsed pier (east wall, z 30) and its heap -----------------------------------------------------------------------
for x in range(54, 59):
    for z in range(28, 33):
        for y in range(9, WALL_H + 15): R.b.pop((x, y, z), None)
for x in range(55, 59):
    for z in range(28, 33):
        for y in range(9, 10 + (x + z) % 3): s(x, y, z, "calcite")
HEAP = {(53, 29): 3, (53, 30): 4, (53, 31): 3, (52, 29): 2, (52, 30): 3, (52, 31): 2, (51, 30): 2, (51, 31): 1, (50, 30): 1,
        (52, 32): 1, (53, 28): 2, (51, 29): 1}
for (x, z), h in HEAP.items():
    for y in range(3, 3 + h): s(x, y, z, "calcite")
    if h >= 2: s(x, 3 + h, z, "quartz_slab[type=bottom,waterlogged=false]")
for x in (45, 46, 48): put(x, 30, "quartz_pillar[axis=x]")          # its drums rolled out across the walk
put(47, 31, "chiseled_quartz_block")

# --- where the guardian struck: a crater in the ring floor, cracks running out of it ---------------------------------------
CRATER = (37, 37)
for x in range(33, 42):
    for z in range(33, 42):
        d = math.hypot(x - CRATER[0], z - CRATER[1])
        if d <= 1.6: s(x, 1, z, "gravel")
        elif d <= 3.2: s(x, 1, z, "cobbled_deepslate")
CRACKS = [[(40, 38), (41, 38), (42, 39), (43, 39), (44, 40)], [(37, 33), (36, 32), (36, 31), (35, 30), (35, 29)],
          [(33, 39), (32, 39), (31, 40), (30, 41)], [(40, 34), (41, 33), (42, 33)], [(38, 41), (38, 42), (39, 43)]]
for line_ in CRACKS:
    for (x, z) in line_:
        if g(x, 1, z) in ("polished_diorite", "smooth_quartz", "quartz_bricks"): s(x, 1, z, "cobbled_deepslate")
for (x, z, st) in ((35, 35, "calcite"), (40, 36, "quartz_slab[type=bottom,waterlogged=false]"), (36, 40, "calcite"),
                   (41, 40, "quartz_stairs[facing=west,half=bottom,shape=straight,waterlogged=false]")):
    s(x, 2, z, st)                                                    # floor slabs thrown up round it

# --- the workers' camp (south-east walk) ----------------------------------------------------------------------------------
for z in (44, 48):
    for y in range(3, 7): s(44, y, z, "spruce_fence[north=false,south=false,east=false,west=false,waterlogged=false]")
for z in range(44, 49): s(44, 7, z, "stripped_spruce_log[axis=z]")
for z in range(44, 49):                                               # canvas pitched down both sides of the ridge
    for (x, y) in ((43, 6), (45, 6), (42, 6), (46, 6), (42, 5), (46, 5), (41, 5), (47, 5), (41, 4), (47, 4), (41, 3)):
        s(x, y, z, "white_wool")
for z in (44, 48): s(47, 3, z, "white_wool")
for z in range(44, 49): s(43, 7, z, "white_wool"); s(45, 7, z, "white_wool")        # the canvas meets the ridge                          # the flap open toward the court
s(43, 3, 46, "white_bed[facing=north,occupied=false,part=foot]"); s(43, 3, 45, "white_bed[facing=north,occupied=false,part=head]")
s(45, 3, 47, "chest[facing=west,type=single,waterlogged=false]")
for (x, z, n) in ((48, 42, 2), (49, 42, 1), (48, 43, 1), (50, 47, 1)):
    for y in range(3, 3 + n): s(x, y, z, "barrel[facing=up,open=false]")
for x in (38, 39, 40): s(x, 3, 48, "spruce_slab[type=top,waterlogged=false]")
s(39, 4, 48, "lantern[hanging=false,waterlogged=false]"); s(38, 4, 48, "flower_pot")
for x in (38, 40): s(x, 3, 49, "spruce_stairs[facing=south,half=bottom,shape=straight,waterlogged=false]")
put(36, 46, "grindstone[face=floor,facing=north]"); put(35, 47, "anvil[facing=east]"); put(34, 48, "smithing_table")
# a cart track along the west walk to the derrick, a buffer at its end, a block slid off beside it
for z in range(34, 44): s(9, 3, z, "rail[shape=north_south,waterlogged=false]")
s(9, 3, 44, "barrel[facing=north,open=false]")
for z in (36, 37): s(10, 3, z, "calcite")

# --- lantern lines strung between the piers over the walk, either side of the gate ----------------------------------------
def string(a, b, y):
    (x1, z1), (x2, z2) = a, b
    n = max(abs(x2 - x1), abs(z2 - z1))
    for i in range(n + 1):
        x = round(x1 + (x2 - x1) * i / n); z = round(z1 + (z2 - z1) * i / n)
        if is_air(x, y, z): s(x, y, z, "stripped_spruce_log[axis=%s]" % ("x" if x1 != x2 else "z"))    # a beam pier to pier
    for i in (n // 3, 2 * n // 3):
        x = round(x1 + (x2 - x1) * i / n); z = round(z1 + (z2 - z1) * i / n)
        s(x, y - 1, z, "chain[axis=y,waterlogged=false]"); s(x, y - 2, z, "lantern[hanging=true,waterlogged=false]")
string((15, 54), (21, 54), 17); string((39, 54), (45, 54), 17)
for (x, z) in ((14, 54), (22, 54), (38, 54), (46, 54)): s(x, 10, z, "light_gray_wall_banner[facing=north]")
for ox in (20, 40): s(ox, 12, 15, "white_wall_banner[facing=south]")

# --- offerings at the colossus's feet, and a beam between the obelisks with lanterns over the dais -------------------------
for (x, z, n) in ((25, 12, 3), (26, 15, 2), (34, 12, 4), (35, 15, 1), (29, 15, 2), (31, 15, 3), (30, 14, 4)):
    if g(x, floor_top(x, z) - 1, z).endswith(("_stairs", "_slab")): continue      # never on a step's nose
    put(x, z, "white_candle[candles=%d,lit=true,waterlogged=false]" % n)
for (x, z) in ((22, 17), (38, 17)): put(x, z, "potted_white_tulip")
for x in range(21, 40): s(x, 19, 14, "stripped_spruce_log[axis=x]")
for x in (25, 30, 35):
    for y in (17, 18): s(x, y, 14, "chain[axis=y,waterlogged=false]")
    s(x, 16, 14, "lantern[hanging=true,waterlogged=false]")

# --- a working rig on the north-west face (between the piers at x 14 and 22): plank stages on log posts, a ladder, tools left up there
for x in (15, 21):
    for y in range(3, 14): s(x, y, 6, "spruce_log[axis=y]")
for y in (7, 12):
    for x in range(15, 22): s(x, y, 6, "spruce_slab[type=top,waterlogged=false]")
for y in range(3, 8): s(17, y, 5, "ladder[facing=south,waterlogged=false]")       # up the rock face behind the stage
for y in range(8, 13): s(20, y, 5, "ladder[facing=south,waterlogged=false]")
s(18, 8, 6, "barrel[facing=up,open=false]"); s(17, 13, 6, "lantern[hanging=false,waterlogged=false]")
for x in (16, 18, 19): s(x, 8, 4, "air")                                      # the face cut back where they were working
s(19, 8, 6, "grindstone[face=floor,facing=south]")
# trampled earth round the camp, one broad patch
for x in range(36, 50):
    for z in range(41, 52):
        if g(x, 2, z) == "polished_andesite" and math.hypot(x - 43, z - 46) < 6.5: s(x, 2, z, "coarse_dirt" if math.hypot(x - 43, z - 46) < 4.5 else "dirt_path")

# --- isolation: the gate let down, invisible barrier everywhere outside the fighting floor and a lid over it -----------------
K.portcullis(s, C, 3, 55, "north", w=7, h=10)
K.contain(E, lambda x, z: octo(x, z, WALL_IN), 38)

E.save(sys.argv[2])
print("saved", sys.argv[2])
