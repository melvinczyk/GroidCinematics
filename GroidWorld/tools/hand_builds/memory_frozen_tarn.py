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
# drift against the walls (snow layers, one even depth per side)
for x in range(X0, X1 + 1):
    for z in range(Z0, Z1 + 1):
        if x in (X0 + 1,) or x == X1 - 1: s(x, 2, z, "snow[layers=2]")

# --- the walls: ice between deepslate piers --------------------------------------------------------------------------------
for x in range(X0 - 3, X1 + 4):
    for z in range(Z0 - 3, Z1 + 4):
        if X0 <= x <= X1 and Z0 <= z <= Z1: continue
        for y in range(1, WALL_H + 1): s(x, y, z, DT if y <= 3 else PI if (y - 4) % 6 else DT)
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

E.save(sys.argv[2])
print("saved", sys.argv[2])
