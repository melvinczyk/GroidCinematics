"""The Deep Mother's memory arena (memory/arena/drowned_sanctum), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Drowned Cloister. A sea-temple's court that the sea took whole: the fight is fought under water, from the floor to the lid.
The court is one flat floor paved in tide rings with lit spokes; a rose of sea lanterns at its middle in a kelp forest. Six great columns
stood round it and three are gnawed down to stumps; the three that stand carry the conduits that let a diver breathe. The walls are
prismarine piers with blind arches between; coral gardens and seagrass meadows grow on the paving. At the north the apse: a raised
half-round stage under a great carved scallop shell, two robed figures at its ends, the bell fallen on the steps. The way in is the gate
in the south, let down. (2026-11-24: the first version had a cistern fourteen deep at its middle; the Deep Mother was caught in its
bottom, so it is gone.)
Run from GroidWorld/: python tools/hand_builds/memory_drowned_cloister.py <blank 67x40x67 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H, arena_kit as K
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
N = 67; C = 33; F = 2                       # F: the court's surface block; the player stands at F + 1
P = dict(wall="prismarine_bricks", pier="dark_prismarine", base="dark_prismarine", cap="prismarine_bricks", light="sea_lantern",
         trim="dark_prismarine_stairs", slab="dark_prismarine_slab")
PB = "prismarine_bricks"; DP = "dark_prismarine"; PR = "prismarine"; SL = "sea_lantern"; W = "water[level=0]"
WALL_IN = 28; WALL_H = 14

def inner(x, z): return max(abs(x - C), abs(z - C)) <= WALL_IN
def wallc(x, z): return WALL_IN < max(abs(x - C), abs(z - C)) <= WALL_IN + 3

# --- the court: one flat floor, the whole of it open water above (owner, 2026-11-24: no cistern; she was caught in its bottom) --------
for x in range(N):
    for z in range(N):
        if not inner(x, z): continue
        r = math.hypot(x - C, z - C)
        s(x, 0, z, PB); s(x, 1, z, PB)
        s(x, F, z, DP if 15 <= r <= 16.4 or 21.6 <= r <= 23 or 9.5 <= r <= 10.5 else PR if r < 23 else PB)   # tide rings
K.ring(s, C, C, 4.6, 5.4, F, SL); K.ring(s, C, C, 0, 1.5, F, DP); s(C, F, C, SL)    # the rose where the cistern was
for k in range(8):                                                                # spokes, lit where they cross the rings
    a = k * math.pi / 4 + math.pi / 8
    for t in range(6, 27):
        s(round(C + t * math.cos(a)), F, round(C + t * math.sin(a)), PB)
    for t in (10, 16, 22):
        s(round(C + t * math.cos(a)), F, round(C + t * math.sin(a)), SL)
# a kelp forest round the rose, each stalk by hand (x, z, height): tall enough to sway over her, never in a solid clump
for (x, z, h) in ((28, 31, 14), (29, 36, 9), (37, 29, 17), (38, 35, 11), (35, 39, 8), (27, 34, 6), (31, 27, 12), (40, 32, 15), (33, 25, 9),
                  (26, 28, 7), (41, 38, 10), (24, 37, 12), (36, 42, 6)):
    for y in range(F + 1, F + h): s(x, y, z, "kelp_plant")
    s(x, F + h, z, "kelp[age=20]")
for (x, z) in ((32, 38), (39, 32), (26, 32), (30, 29)): s(x, F + 1, z, "sea_pickle[pickles=3,waterlogged=true]")

# --- the six great columns ----------------------------------------------------------------------------------------------
for k in range(6):
    a = k * math.pi / 3 + math.pi / 6
    px, pz = round(C + 15.5 * math.cos(a)), round(C + 15.5 * math.sin(a))
    h = (13, 3, 13, 2, 13, 4)[k]
    for dx in (-1, 0, 1):
        for dz in (-1, 0, 1):
            s(px + dx, F + 1, pz + dz, P["base"])
            if abs(dx) + abs(dz) < 2:
                for y in range(F + 2, F + 1 + h): s(px + dx, y, pz + dz, PR if (y - F) % 4 else DP)
    if h == 13:
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1): s(px + dx, F + 14, pz + dz, DP)
        for (dx, dz, f) in ((0, -2, "south"), (0, 2, "north"), (-2, 0, "east"), (2, 0, "west")):   # backs against the column
            s(px + dx, F + 14, pz + dz, K.stair(P, f, "top"))
        s(px, F + 15, pz, SL)
    else:                                                                         # gnawed through: its drums lie beside it
        for (dx, dz) in ((2, 0), (3, 0), (3, 1)): s(px + dx, F + 1, pz + dz, PR)
        s(px + 1, F + 1 + h, pz, "dark_prismarine_slab[type=bottom,waterlogged=false]")

# --- the walls, the piers, the corner towers -----------------------------------------------------------------------------
for x in range(N):
    for z in range(N):
        if wallc(x, z):
            for y in range(0, F + WALL_H + 1): s(x, y, z, DP if (y - F) % 5 == 0 else PB)
            s(x, F + WALL_H + 1, z, K.slab(P))
PIERS = [("north", x, 4) for x in (9, 17, 49, 57)] + [("south", x, 62) for x in (9, 17, 49, 57)] + \
        [("west", 4, z) for z in (9, 17, 25, 33, 41, 49, 57)] + [("east", 62, z) for z in (9, 17, 25, 33, 41, 49, 57)]
FACE = {"north": "south", "south": "north", "west": "east", "east": "west"}
for (side, x, z) in PIERS:
    f = FACE[side]; fx, fz = K.OUT[f]
    K.pier(s, P, x + fx, F + 1, z + fz, f, WALL_H - 1)
# blind arches between the piers on the west and east walls
for z0 in (9, 17, 25, 33, 41, 49):
    for (x, f) in ((5, "west"), (61, "east")):
        for z in range(z0 + 2, z0 + 7):
            for y in range(F + 1, F + 8): s(x, y, z, PR)
            s(x, F + 8, z, K.stair(P, "north" if z == z0 + 2 else "south" if z == z0 + 6 else f, "top") if z in (z0 + 2, z0 + 6) else DP)
for (cx, cz) in ((5, 5), (61, 5), (5, 61), (61, 61)):
    for x in range(cx - 2, cx + 3):
        for z in range(cz - 2, cz + 3):
            for y in range(F + 1, F + WALL_H + 4): s(x, y, z, DP if y < F + 3 or y > F + WALL_H + 1 else PB)
            if x in (cx - 2, cx + 2) or z in (cz - 2, cz + 2): s(x, F + WALL_H + 4, z, K.slab(P))
    s(cx, F + WALL_H + 4, cz, SL)

# --- where the sea came in: two bays (west 25-31, east 41-47) -------------------------------------------------------------
for (x, z) in ((6, 27), (6, 28), (7, 27), (6, 30), (60, 43), (60, 44), (59, 44), (60, 46)): s(x, F + 1, z, "wet_sponge")
for (x, z) in ((7, 29), (59, 45), (8, 27)): s(x, F + 1, z, "sea_pickle[pickles=4,waterlogged=false]")
for (x, z) in ((6, 29), (60, 45)):
    for y in range(F + 1, F + 4): s(x, y, z, "dried_kelp_block") if y == F + 1 else None

# --- the apse: a raised half-round stage under a great scallop shell (north) -------------------------------------------
for x in range(N):
    for z in range(3, 12):
        r = math.hypot(x - C, z - 4)
        if r <= 11 and z >= 5:
            s(x, F + 1, z, DP); s(x, F + 2, z, PR if r < 9 else DP)
            if 10 <= r <= 11: s(x, F + 2, z, K.stair(P, "north") if z >= 8 else DP)          # the step up onto the stage
for x in range(N):                                                               # the shell: ribs fanning up from the stage's back
    for z in range(1, 6):
        for y in range(F + 3, F + 22):
            dx = x - C; h = y - F - 3
            rad = math.hypot(dx, h * 1.0)
            if rad <= 15 and z == 4:
                ang = math.degrees(math.atan2(h, dx))
                rib = int(ang // 15) % 2 == 0
                s(x, y, z, (DP if rib else PR) if rad < 14 else P["base"])
            elif rad <= 15 and z in (1, 2, 3): s(x, y, z, PB)
for x in range(C - 15, C + 16):
    h = int(math.sqrt(max(0, 225 - (x - C) ** 2)))
    s(x, F + 3 + h, 5, K.stair(P, "north", "top") if h > 0 else DP)      # the shell's rim, against its last rib
for y in range(F + 3, F + 8): s(C, y, 5, SL if y == F + 7 else DP)               # the shell's hinge, lit
# two robed figures at the stage's ends
for fx in (C - 10, C + 10):
    for y in range(F + 3, F + 8): s(fx, y, 7, PR)
    for dx in (-1, 1): s(fx + dx, F + 3, 7, K.stair(P, "east" if dx < 0 else "west")); s(fx + dx, F + 6, 7, K.slab(P, "top"))
    s(fx, F + 8, 7, DP); s(fx, F + 9, 7, "prismarine_wall[up=true,north=none,south=none,east=none,west=none,waterlogged=false]")
# the bell fallen from the cote onto the steps
s(C + 5, F + 3, 11, "bell[attachment=floor,facing=east,powered=false]")

# --- the great gate (south) -----------------------------------------------------------------------------------------------
K.gate(s, P, C, F + 1, 61, "north", w=7, h=9)
for z in range(62, 67):
    for x in range(C - 3, C + 4): s(x, F, z, DP); s(x, F - 1, z, PB)

# === under water (owner, 2026-11-24: the Deep Mother's fight is fought wholly under water) =====================================
LID = F + 28
def is_air(x, y, z): return (x, y, z) not in R.b or g(x, y, z) == "air"

# --- coral gardens on the shore, each bed by hand: (x0, z0, rows); B/T/F/P/H = brain, tube, fire, bubble, horn block; b/t/f/p/h = fan --
CORAL = {"B": "brain", "T": "tube", "F": "fire", "P": "bubble", "H": "horn"}
BEDS = [(8, 14, ["..t.b.", ".TTbB.", "tTTBBb", ".tTB..", "..b..."]),
        (49, 12, [".f.p..", "fFFPp.", ".FFPPp", "..fP..", "...p.."]),
        (10, 44, ["h.H...", "hHHb..", ".HHBB.", "..bBb."]),
        (48, 44, ["..t...", ".pTTt.", "pPPTt.", ".pP...", "..p..."]),
        (20, 24, ["b.", "Bh", ".H"]), (44, 26, [".t", "fT", "F."])]
for (x0, z0, rows) in BEDS:
    for dz, row in enumerate(rows):
        for dx, c in enumerate(row):
            if c == ".": continue
            x, z = x0 + dx, z0 + dz
            if not inner(x, z) or not is_air(x, F + 1, z) or g(x, F, z) not in ("prismarine_bricks", "prismarine", "dark_prismarine"): continue
            if c.isupper():
                s(x, F + 1, z, "%s_coral_block" % CORAL[c])
                if is_air(x, F + 2, z): s(x, F + 2, z, "%s_coral[waterlogged=true]" % CORAL[c])
            else:
                s(x, F + 1, z, "%s_coral_fan[waterlogged=true]" % CORAL[c.upper()])
# seagrass in broad meadows on the shore (west and east walks), kelp up the arcades
for x in range(N):
    for z in range(N):
        if not inner(x, z) or not is_air(x, F + 1, z) or g(x, F, z) not in ("prismarine_bricks", "prismarine", "dark_prismarine"): continue
        if (math.hypot(x - 12, z - 33) < 6 or math.hypot(x - 54, z - 37) < 5.5) and (x * 7 + z * 3) % 4:
            s(x, F + 1, z, "seagrass")
for (x, z, h) in ((6, 12, 12), (7, 20, 15), (6, 41, 10), (60, 15, 14), (60, 50, 11), (59, 29, 16), (16, 60, 9), (50, 60, 13)):
    if not is_air(x, F + 1, z): continue
    for y in range(F + 1, F + h): s(x, y, z, "kelp_plant")
    s(x, F + h, z, "kelp[age=24]")

# --- the conduits: one on each of the three standing columns, clear of her (a conduit hung over the middle caged her in). Each
#     sits in its own frame of prismarine on a widened cap: about twenty frame blocks, water breathing for everyone within 32, too
#     few to strike at anything (that takes 42) ------------------------------------------------------------------------------------
for k in (0, 2, 4):
    a = k * math.pi / 3 + math.pi / 6
    px, pz = round(C + 15.5 * math.cos(a)), round(C + 15.5 * math.sin(a))
    CY = F + 16
    for dx in range(-2, 3):
        for dz in range(-2, 3):
            s(px + dx, F + 14, pz + dz, DP)                                    # the widened cap
            if abs(dx) == 2 or abs(dz) == 2:
                s(px + dx, F + 15, pz + dz, PB); s(px + dx, CY, pz + dz, PR)   # the frame's two courses
            else:
                s(px + dx, F + 15, pz + dz, "water[level=0]")
    s(px, CY, pz, "conduit[waterlogged=true]")
    for dx in (-1, 0, 1):
        for dz in (-1, 0, 1):
            if (dx, dz) != (0, 0): s(px + dx, CY, pz + dz, "water[level=0]")
            s(px + dx, CY + 1, pz + dz, "water[level=0]")

# --- flood: every open cell of the court up to the lid is sea; every prop that can hold water does -------------------------------
for x in range(N):
    for z in range(N):
        if not inner(x, z): continue
        for y in range(1, LID):
            if is_air(x, y, z): s(x, y, z, "water[level=0]")
for p, (n, pr) in list(R.b.items()):
    if pr.get("waterlogged") == "false" and inner(p[0], p[2]) and p[1] < LID: pr["waterlogged"] = "true"
for p, (n, pr) in list(R.b.items()):                                    # what water would wash away: gone
    if n.split(":")[-1] in ("wet_sponge", "dried_kelp_block") and inner(p[0], p[2]): s(*p, "water[level=0]")

# --- isolation: the gate let down, invisible barrier everywhere outside the fighting floor and a lid over it -----------------
K.portcullis(s, C, F + 1, 61, "north", w=7, h=9)
for p, (n, pr) in list(R.b.items()):
    if n.endswith("iron_bars"): pr["waterlogged"] = "true" if inner(p[0], p[2]) else pr.get("waterlogged", "false")
K.contain(E, inner, LID)

E.save(sys.argv[2])
print("saved", sys.argv[2])
