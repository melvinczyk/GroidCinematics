"""The Ice Colossus's memory arena (memory/arena/glacier_cathedral), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Frozen Tarn. A long hall of deepslate built on a mountain tarn, which the glacier took: the lake froze solid as its floor and the
ice climbed the walls between the piers. The piers still stand, deepslate below and ice above, a cold light set in each. The lake keeps
its shape in the floor, an oval of old blue ice ringed in deepslate. At the north the colossus's seat: a throne of packed ice on a dais of
three steps, its back up the wall, flanked by two meltwater falls that froze where they dropped. Seracs (broken ice towers) stand on the
floor as cover; a cairn and a cold fire where someone waited on the west side. The way in is the great gate in the south.
Open sky (the Hall seals the box).
Run from GroidWorld/: python tools/hand_builds/memory_frozen_tarn.py <blank 55x44x91 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H, arena_kit as K
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
NX, NZ = 55, 91; CX, CZ = 27, 45
P = dict(wall="packed_ice", pier="packed_ice", base="deepslate_tiles", cap="chiseled_deepslate", light="sea_lantern",
         trim="deepslate_tile_stairs", slab="deepslate_tile_slab")
PI = "packed_ice"; BI = "blue_ice"; IC = "ice"; SN = "snow_block"; DT = "deepslate_tiles"; PD = "polished_deepslate"
X0, X1, Z0, Z1 = 6, 48, 6, 84           # the hall's inner faces
WALL_H = 17

# --- floor: the frozen lake -------------------------------------------------------------------------------------------------
def oval(x, z): return ((x - CX) / 15.5) ** 2 + ((z - CZ) / 27.5) ** 2
for x in range(X0 - 3, X1 + 4):
    for z in range(Z0 - 3, Z1 + 4):
        s(x, 0, z, "stone"); s(x, 1, z, PI)
for x in range(X0, X1 + 1):
    for z in range(Z0, Z1 + 1):
        e = oval(x, z)
        if e <= 0.62: s(x, 1, z, BI)
        elif e <= 0.78: s(x, 1, z, IC)
        elif e <= 1.0: s(x, 1, z, PD if e > 0.9 else DT)          # the lake's old shore, ringed in deepslate
        elif x in (X0, X1) or z in (Z0, Z1): s(x, 1, z, DT)        # a deepslate band along the walls' foot

# --- the walls: ice between deepslate piers --------------------------------------------------------------------------------
for x in range(X0 - 3, X1 + 4):
    for z in range(Z0 - 3, Z1 + 4):
        if X0 <= x <= X1 and Z0 <= z <= Z1: continue
        foot = 3 + ((x * 3 + z) // 11) % 3 if (z < Z0 or z > Z1) else 3 + (z // 9) % 3   # the deepslate shows higher in some bays
        vein = (x + z) % 23 in (0, 1) and (z < Z0 or x < X0)                                 # a few blue veins in the old ice
        for y in range(1, WALL_H + 1): s(x, y, z, DT if y <= foot else BI if vein and y > 6 else PI)
        s(x, WALL_H + 1, z, SN)
PZ = list(range(13, 80, 9))
for z in PZ:
    K.pier(s, P, X0, 2, z, "east", WALL_H - 1); K.pier(s, P, X1, 2, z, "west", WALL_H - 1)
for x in (13, 41):
    K.pier(s, P, x, 2, Z1, "north", WALL_H - 1)
# ice the glacier pushed in: a broad lobe between two west piers and one at the east, its face drawn by hand (z: depth into the hall)
LOBE_W = {41: 1, 42: 2, 43: 3, 44: 3, 45: 4, 46: 3, 47: 2, 48: 1}
for z, d in LOBE_W.items():
    for x in range(X0, X0 + d):
        for y in range(2, 2 + (d * 3)): s(x, y, z, PI if y < d * 3 else SN)
LOBE_E = {58: 1, 59: 2, 60: 2, 61: 3, 62: 2, 63: 1}
for z, d in LOBE_E.items():
    for x in range(X1 - d + 1, X1 + 1):
        for y in range(2, 2 + d * 3): s(x, y, z, PI if y < d * 3 else SN)
# corner towers, a cold brazier on each
for (cx, cz) in ((X0 - 1, Z0 - 1), (X1 + 1, Z0 - 1), (X0 - 1, Z1 + 1), (X1 + 1, Z1 + 1)):
    for x in range(cx - 2, cx + 3):
        for z in range(cz - 2, cz + 3):
            for y in range(1, WALL_H + 5): s(x, y, z, DT if y < 4 or y > WALL_H + 2 else PI)
    s(cx, WALL_H + 5, cz, "soul_campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")

# --- the colossus's seat (north) -----------------------------------------------------------------------------------------
K.dais(s, P, CX - 9, Z0, CX + 9, Z0 + 9, 2, steps=3, top=PD)
for x in range(CX - 5, CX + 6):                                 # the seat
    for z in range(Z0, Z0 + 5):
        s(x, 5, z, PI); s(x, 6, z, PI)
for x in range(CX - 5, CX + 6):                                 # its back, up the wall, stepped at the top
    for y in range(7, 26 - abs(x - CX)):
        for z in (Z0, Z0 + 1): s(x, y, z, PI if (x - CX) % 5 else BI)
for side in (-1, 1):                                             # the arms
    for z in range(Z0, Z0 + 6):
        for y in (7, 8, 9): s(CX + side * 6, y, z, PI)
    s(CX + side * 6, 10, Z0 + 5, P["cap"]); s(CX + side * 6, 11, Z0 + 5, P["light"])
s(CX, 7, Z0 + 2, P["light"]) if False else None
# the two frozen falls either side of it, down from the wall top to fans on the floor
for fx in (CX - 15, CX + 15):
    for x in (fx - 1, fx, fx + 1):
        for y in range(2, WALL_H + 2):
            s(x, y, Z0, IC if (x + y) % 3 else BI)
            if y < 8: s(x, y, Z0 + 1, IC)
    FAN = {(0, 2): 3, (-1, 2): 2, (1, 2): 2, (0, 3): 2, (-2, 2): 1, (2, 2): 1, (-1, 3): 1, (1, 3): 1, (0, 4): 1}
    for (dx, dz), h in FAN.items():
        for y in range(2, 2 + h): s(fx + dx, y, Z0 + dz, IC)

# --- seracs (cover): each by hand -------------------------------------------------------------------------------------------
SERACS = [((16, 30), [(0, 0, 8), (1, 0, 6), (0, 1, 7), (1, 1, 4), (-1, 0, 3), (0, -1, 2)]),
          ((38, 34), [(0, 0, 10), (1, 0, 9), (0, 1, 7), (-1, 1, 4), (1, 1, 5), (2, 0, 3), (0, -1, 2)]),
          ((20, 55), [(0, 0, 6), (1, 0, 7), (1, 1, 4), (0, 1, 3), (0, -1, 2), (2, 1, 2)]),
          ((36, 60), [(0, 0, 7), (0, 1, 8), (1, 1, 5), (-1, 0, 3), (1, 2, 2), (-1, 1, 2)])]
for (bx, bz), cols in SERACS:
    for (dx, dz, h) in cols:
        for y in range(2, 2 + h): s(bx + dx, y, bz + dz, PI if y < 1 + h else BI if h > 5 else PI)
        s(bx + dx, 2 + h, bz + dz, "snow[layers=2]")

# --- the cairn and cold fire (west, by the lobe) ----------------------------------------------------------------------------
RING = [(11, 50, 3), (10, 52, 2), (11, 54, 2), (13, 55, 1), (15, 54, 3), (15, 51, 2), (13, 49, 2)]
for (x, z, h) in RING:
    for y in range(2, 2 + h): s(x, y, z, "cobblestone" if y < 1 + h else "mossy_cobblestone")
    s(x, 2 + h, z, "snow[layers=2]")
s(13, 2, 52, "campfire[facing=north,lit=false,signal_fire=false,waterlogged=false]"); s(12, 2, 51, "skeleton_skull[rotation=6]")

# --- the great gate (south) -----------------------------------------------------------------------------------------------
K.gate(s, P, CX, 2, Z1 + 1, "north", w=7, h=10)
for z in range(Z1 + 1, NZ):
    for x in range(CX - 3, CX + 4): s(x, 1, z, DT); s(x, 0, z, "stone")

# === life: the hall as the cold left it ==============================================================================
def is_air(x, y, z): return (x, y, z) not in R.b or g(x, y, z) == "air"
SOLID = ("packed_ice", "blue_ice", "ice", "deepslate_tiles", "chiseled_deepslate", "polished_deepslate", "snow_block", "deepslate_tile_slab")
TIP = "cataclysm:pointed_icicle[thickness=tip,vertical_direction=down,waterlogged=false]"
FRUST = "cataclysm:pointed_icicle[thickness=frustum,vertical_direction=down,waterlogged=false]"

# --- the mountain behind the north wall: jagged ice peaks, heights by hand per x ------------------------------------------
PEAK = [2, 3, 4, 5, 7, 8, 9, 10, 11, 12, 13, 13, 14, 15, 16, 16, 17, 18, 18, 19, 20, 21, 21, 22, 22, 21, 20, 20, 19, 19, 18,
        17, 17, 16, 16, 15, 15, 14, 13, 13, 12, 11, 10, 10, 9, 8, 7, 6, 5, 4, 3, 2, 2, 1, 1]       # one broad shoulder, left of centre
NOTCH = {9: -2, 10: -3, 18: 2, 19: 3, 20: 2, 31: -2, 32: -2, 41: 2}                            # a few breaks so it is not a curve
for x in range(NX):
    top = PEAK[x] + NOTCH.get(x, 0)
    for z in range(0, Z0):
        h = max(0, top - (Z0 - 1 - z) * -1 - (Z0 - z) // 2 * 0) - max(0, (z - 2)) * 2      # the front rows step down toward the wall
        h = max(0, top - max(0, z - 1) * 2)
        for y in range(WALL_H + 2, WALL_H + 2 + h): s(x, y, z, PI if y < WALL_H + 2 + h - 3 or h < 4 else SN)
# --- icicles: under every pier cornice and the wall top, two lengths, never on every cell ----------------------------------
for x in range(X0 - 3, X1 + 4):
    for z in range(Z0 - 3, Z1 + 4):
        for y in range(WALL_H + 3, 3, -1):
            if g(x, y, z) in SOLID and is_air(x, y - 1, z) and (x, y - 1, z) not in R.b and (x * 7 + z * 3 + y) % 5 in (0, 2):
                if (x * 5 + z) % 3 == 0 and is_air(x, y - 2, z): s(x, y - 1, z, FRUST); s(x, y - 2, z, TIP)
                else: s(x, y - 1, z, TIP)
                break

# --- snow heaped on the windward (east) side of every west pier and the lee of the seracs: each heap by hand -------------------
HEAPS = [(10, 12, [3, 5, 4, 2]), (10, 21, [2, 4, 3]), (10, 30, [4, 6, 5, 3, 1]), (10, 57, [3, 4, 2]), (10, 66, [5, 7, 4, 2]),
         (10, 75, [2, 3, 1]), (44, 16, [2, 3]), (44, 39, [3, 4, 2]), (44, 70, [4, 5, 3, 1])]
for (x0, z0, layers) in HEAPS:
    for i, n in enumerate(layers):
        for dz in (-1, 0, 1):
            m = n - abs(dz) * 2
            if m > 0 and is_air(x0 + (i if x0 < CX else -i), 2, z0 + dz):
                s(x0 + (i if x0 < CX else -i), 2, z0 + dz, SN if m >= 8 else "snow[layers=%d]" % m)

# --- the warriors who stood guard, frozen where they stood: a skull and a shield of ice round each --------------------------
GUARDS = [(9, 41), (9, 46), (46, 61)]
for (x, z) in GUARDS:
    for y in range(2, 5):
        for (dx, dz) in ((0, 0), (1, 0), (0, 1), (1, 1), (-1, 0), (0, -1)):
            if (x + dx, y, z + dz) in R.b and g(x + dx, y, z + dz) != "air": continue
            s(x + dx, y, z + dz, IC)
    s(x, 4, z, "skeleton_skull[rotation=%d]" % (4 if x < CX else 12)); s(x, 3, z, "chain[axis=y,waterlogged=false]") if False else None
    s(x, 3, z, "iron_bars[north=false,south=false,east=false,west=false,waterlogged=false]")
    s(x, 2, z, "iron_bars[north=false,south=false,east=false,west=false,waterlogged=false]")
    s(x, 5, z, IC); s(x + 1, 5, z, IC)

# --- the banquet table, half under the lake ice, its benches tipped -----------------------------------------------------------
for z in range(64, 76): s(CX - 1, 2, z, "spruce_slab[type=top,waterlogged=false]"); s(CX, 2, z, "spruce_slab[type=top,waterlogged=false]")
for z in range(70, 76):                                        # the south end sunk: the ice closed over it
    for x in (CX - 1, CX): s(x, 2, z, IC)
for z in range(64, 70, 2): s(CX - 1, 3, z, "flower_pot" if z == 66 else "candle[candles=2,lit=false,waterlogged=false]")
for z in range(64, 69): s(CX - 3, 2, z, "spruce_stairs[facing=east,half=top,shape=straight,waterlogged=false]")   # one bench on its side
for z in (65, 67): s(CX + 2, 2, z, "spruce_stairs[facing=east,half=bottom,shape=straight,waterlogged=false]")
s(CX + 2, 2, 69, "spruce_trapdoor[facing=east,half=bottom,open=true,powered=false,waterlogged=false]")
s(CX - 1, 3, 65, "skeleton_skull[rotation=8]")

# --- the throne: a giant axe leaning on its right arm, skulls and broken shields at its feet -------------------------------
AX = CX + 8
prev = None
for i in range(12):                                                    # the haft, leaning back; every step shares a face with the last
    c = (AX + i // 6, 3 + i, Z0 + 6 - i // 4)
    if prev and (c[0] != prev[0] or c[2] != prev[2]): s(c[0], prev[1], c[2], "stripped_dark_oak_log[axis=y]")
    s(*c, "stripped_dark_oak_log[axis=y]"); prev = c
for (dx, dy) in ((0, 0), (1, 0), (2, 0), (0, 1), (1, 1), (0, -1), (1, -1), (2, 1), (2, -1), (3, 0)):
    s(AX + 2 + dx, 15 + dy, Z0 + 4, "iron_block" if dx < 2 else "polished_deepslate")          # the head, against the throne back
for (x, z, r_) in ((CX - 4, Z0 + 8, 2), (CX + 3, Z0 + 9, 6), (CX - 7, Z0 + 10, 14), (CX + 1, Z0 + 11, 10)):
    y = 2
    while not is_air(x, y, z): y += 1
    s(x, y, z, "skeleton_skull[rotation=%d]" % r_)
for (x, z) in ((CX - 2, Z0 + 10), (CX + 5, Z0 + 11)):
    y = 2
    while not is_air(x, y, z): y += 1
    s(x, y, z, "spruce_trapdoor[facing=north,half=bottom,open=false,powered=false,waterlogged=false]")   # a shield face down

# --- cracks in the lake ice, out from the dais (one line each, by hand) -----------------------------------------------------
CR = [[(20, 17), (19, 19), (18, 20), (17, 22), (17, 23), (16, 25)], [(34, 17), (35, 19), (36, 20), (37, 22), (39, 23), (40, 25)],
      [(27, 17), (27, 19), (26, 21), (26, 22), (27, 24), (27, 26), (28, 28)]]
for line_ in CR:
    for (x, z) in line_:
        if g(x, 1, z) in ("packed_ice", "blue_ice", "ice", "deepslate_tiles", "polished_deepslate"): s(x, 1, z, "light_blue_stained_glass")

# --- torn blue banners on the piers by the throne and the gate --------------------------------------------------------------
for z in (13, 22):
    s(X0 + 1, 11, z, "blue_wall_banner[facing=east]"); s(X1 - 1, 11, z, "blue_wall_banner[facing=west]")
for x in (13, 41): s(x, 11, Z1 - 1, "blue_wall_banner[facing=north]")

# --- isolation: the gate let down, invisible barrier everywhere outside the fighting floor and a lid over it -----------------
K.portcullis(s, CX, 2, Z1 + 1, "north", w=7, h=10)
K.contain(E, lambda x, z: X0 <= x <= X1 and Z0 <= z <= Z1, 42)

E.save(sys.argv[2])
print("saved", sys.argv[2])
