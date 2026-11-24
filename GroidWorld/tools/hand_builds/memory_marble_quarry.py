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
# a string course of quartz between the piers, two-thirds up, and a cornice slab on top of the wall
for x in range(N):
    for z in range(N):
        if octo(x, z, WALL_IN + 1) and not octo(x, z, WALL_IN):
            s(x, 11, z, "quartz_bricks"); s(x, WALL_H + 1, z, K.slab(P))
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
    s(x, 11, 10, K.stair(P, "south", "bottom") if x <= 30 else CA)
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

E.save(sys.argv[2])
print("saved", sys.argv[2])
