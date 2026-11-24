"""The Ice Colossus's memory arena (memory/arena/glacier_cathedral), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Frozen Tarn. A lake frozen solid in a glacier's cirque, long north to south. The ice cliffs close three sides, packed ice with
one blue seam where the old ice shows; at the north the meltwater fall froze where it dropped, a curtain down to a fan of ice on the lake.
Seracs (broken ice towers) stand on the lake as cover. A crevasse cuts in from the east cliff and stops short of the middle. On the west
shore a stone cairn ring, half under drift, with a cold fire pit. The south is the way in: a moraine of boulders and gravel, low.
One fighting floor (the lake); open sky (the Hall seals the box).
Run from GroidWorld/: python tools/hand_builds/memory_frozen_tarn.py <blank 51x40x85 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
NX, NZ = 51, 85; CX, CZ = 25, 42
PI = "packed_ice"; BI = "blue_ice"; IC = "ice"; SN = "snow_block"
def snow(n): return "snow[layers=%d]" % n

# --- the lake: an ellipse 19 x 36 ------------------------------------------------------------------------------------------
def inside(x, z): return ((x - CX) / 19.5) ** 2 + ((z - CZ) / 37.5) ** 2
lake = {(x, z) for x in range(NX) for z in range(NZ) if inside(x, z) <= 1}
for (x, z) in lake:
    s(x, 0, z, "stone"); s(x, 1, z, PI)
# the lake's face: smooth ice in one long broad sweep down the middle, snow drifted along the edges (drawn by hand per row band)
DRIFT = {range(0, 20): 3, range(20, 40): 2, range(40, 60): 4, range(60, 85): 2}
for (x, z) in lake:
    e = inside(x, z)
    if abs(x - CX - (z - CZ) * 0.12) <= 6: s(x, 1, z, IC)
    d = next(v for k, v in DRIFT.items() if z in k)
    if e > 0.78: s(x, 1, z, SN)
    if e > 0.86: s(x, 2, z, snow(d))                                  # one drift along the foot of the cliff, deeper in its bands

# --- the cirque walls: height by bearing, drawn by hand (0 = east, 6 = south, 12 = west, 18 = north; 15-degree steps) -------
RIM = [14, 13, 11, 8, 5, 3, 3, 4, 6, 9, 12, 15, 17, 19, 21, 23, 25, 26, 26, 25, 22, 19, 17, 15]
def bearing(x, z): return int(((math.degrees(math.atan2((z - CZ) / 37.5, (x - CX) / 19.5)) + 360) % 360) // 15)
for x in range(NX):
    for z in range(NZ):
        e = inside(x, z)
        if 1 < e <= 1.55:
            full = RIM[bearing(x, z)]
            h = max(2, round(full * min(1.0, 0.35 + (e - 1) * 1.6)))   # the cliff leans back from the lake
            s(x, 0, z, "stone")
            for y in range(1, 1 + h):
                s(x, y, z, BI if y in (7, 8) and full >= 12 else PI)       # one blue seam, where the old ice shows
            if full <= 6:                                                    # the south moraine: stone and gravel, not ice
                for y in range(1, 1 + h): s(x, y, z, "stone" if (x * 3 + y) % 5 else "andesite")
                s(x, h, z, "gravel" if (x + z) % 3 else "cobblestone")
            elif full >= 9: s(x, h, z, SN)                                  # the cliff tops under one even cap of snow

# --- the frozen fall (north) -----------------------------------------------------------------------------------------------
for x in range(20, 31):
    for z in range(3, 8):
        if inside(x, z) > 1:
            for y in range(1, 27): s(x, y, z, PI)
TOP = {20: 18, 21: 22, 22: 24, 23: 25, 24: 26, 25: 26, 26: 25, 27: 24, 28: 21, 29: 17, 30: 14}
for x, t in TOP.items():                                     # the curtain hangs off the cliff lip, thicker at the foot
    for y in range(2, t):
        z = 8 if y > 6 else 9
        if inside(x, z) <= 1 or y > 2: s(x, y, z, IC if (x + y) % 4 else BI)
    for y in range(2, 6): s(x, y, 9, IC)
FAN = {(21, 10): 1, (22, 10): 2, (23, 10): 2, (24, 10): 3, (25, 10): 3, (26, 10): 2, (27, 10): 2, (28, 10): 1, (23, 11): 1, (24, 11): 2,
       (25, 11): 2, (26, 11): 1, (24, 12): 1, (25, 12): 1, (19, 10): 1, (29, 11): 1}
for (x, z), h in FAN.items():
    for y in range(2, 2 + h): s(x, y, z, IC)

# --- seracs on the lake (cover): each footprint and height by hand --------------------------------------------------------
SERACS = [((14, 26), [(0, 0, 7), (1, 0, 5), (0, 1, 6), (1, 1, 3), (-1, 0, 2)]),
          ((35, 30), [(0, 0, 9), (1, 0, 8), (0, 1, 6), (-1, 1, 3), (1, 1, 4), (2, 0, 2)]),
          ((19, 47), [(0, 0, 4), (1, 0, 5), (1, 1, 3), (0, -1, 2)]),
          ((33, 52), [(0, 0, 6), (0, 1, 7), (1, 1, 4), (-1, 0, 2), (1, 2, 2)]),
          ((12, 58), [(0, 0, 3), (1, 0, 2), (0, 1, 2)])]
for (bx, bz), cols in SERACS:
    for (dx, dz, h) in cols:
        for y in range(2, 2 + h): s(bx + dx, y, bz + dz, PI if y < 2 + h - 1 or h < 4 else IC)
    s(bx, 2 + cols[0][2], bz, snow(3))

# --- the crevasse in from the east -----------------------------------------------------------------------------------------
CREV = [(44, 36, 3), (43, 36, 3), (42, 37, 3), (41, 37, 2), (40, 38, 2), (39, 38, 2), (38, 39, 2), (37, 39, 1), (36, 40, 1), (35, 40, 1)]
for (x, z, w) in CREV:
    for k in range(w):
        if (x, z + k) in lake or inside(x, z + k) <= 1.3:
            for y in range(1, 2 + 20): R.b.pop((x, y, z + k), None)
            s(x, -0 + 0, z + k, BI)                                      # its floor: blue ice far down (the box floor)
            for y in range(1, 1): pass
for (x, z, w) in CREV:                                              # walls: the crevasse is lined so it never opens to the void
    for zz in (z - 1, z + w):
        for y in range(0, 2):
            if (x, y, zz) not in R.b: s(x, y, zz, PI)

# --- the cairn ring on the west shore --------------------------------------------------------------------------------------
RING = [(9, 40, 3), (8, 42, 2), (8, 44, 3), (9, 46, 1), (11, 47, 2), (13, 46, 3), (14, 44, 1), (13, 41, 2), (11, 39, 2)]
for (x, z, h) in RING:
    for y in range(2, 2 + h): s(x, y, z, "cobblestone" if y < 1 + h else "mossy_cobblestone")
    s(x, 2 + h, z, snow(2))
s(11, 2, 43, "campfire[facing=north,lit=false,signal_fire=false,waterlogged=false]")
s(10, 2, 43, "cobblestone_slab[type=bottom,waterlogged=false]"); s(12, 2, 44, "cobblestone_slab[type=bottom,waterlogged=false]")
s(12, 2, 42, "skeleton_skull[rotation=5]")

# --- light (soul fire only, as in the Frozen set) --------------------------------------------------------------------------
for (x, z) in ((18, 66), (32, 66), (25, 18)):
    s(x, 2, z, "cobblestone"); s(x, 3, z, "soul_campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")

E.save(sys.argv[2])
print("saved", sys.argv[2])
