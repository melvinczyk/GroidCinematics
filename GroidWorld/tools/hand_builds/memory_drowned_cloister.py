"""The Deep Mother's memory arena (memory/arena/drowned_sanctum), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Drowned Cloister. A sea-temple's cloister where the tide was let in to keep her. The garth is a round cistern dug fourteen
deep, its lip two prismarine steps; sea lanterns burn on its floor so she is seen rising. Arcades of dark prismarine stand on the north,
east and west walks; the south walk, the way in, slumped into the water and its arcade lies in the shallows as stepping stones. Six
great columns stood round the cistern; three are gnawed through and down. The bell fell from the north bell-cote and lies cracked on
the shore. Kelp, sea pickles and wet sponges in the corners where the water reached. One fighting floor (the shore) round deep water;
open sky (the Hall seals the box).
Run from GroidWorld/: python tools/hand_builds/memory_drowned_cloister.py <blank 63x34x63 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
N = 63; C = 31; F = 16                   # F: the shore's surface block; the player stands at F + 1
PB = "prismarine_bricks"; DP = "dark_prismarine"; PR = "prismarine"; SL = "sea_lantern"
W = "water[level=0]"
POOL = 10.6                              # cistern radius (21 across)

# --- the cistern ------------------------------------------------------------------------------------------------------------
for x in range(N):
    for z in range(N):
        r = math.hypot(x - C, z - C)
        if r <= POOL + 2.2:
            if r <= POOL:
                s(x, 0, z, PB); s(x, 1, z, PB)
                for y in range(2, F): s(x, y, z, W)
            else:
                for y in range(1, F): s(x, y, z, PB if y % 5 else DP)       # the cistern wall, dark courses every five
# its floor: a ring of sea lanterns and a dark rose at the centre
for x in range(N):
    for z in range(N):
        r = math.hypot(x - C, z - C)
        if 4.6 <= r <= 5.4 and (x + z) % 2 == 0: s(x, 1, z, SL)
        if r <= 1.5: s(x, 1, z, DP)
s(C, 1, C, SL)
# kelp in the deep, by hand: (x, z, height)
for (x, z, h) in ((26, 29, 9), (27, 34, 6), (35, 27, 11), (36, 33, 7), (33, 37, 5), (25, 32, 4), (29, 25, 8)):
    for y in range(2, 2 + h - 1): s(x, y, z, "kelp_plant")
    s(x, 1 + h, z, "kelp[age=20]")
for (x, z) in ((30, 36), (37, 30), (24, 30)): s(x, 2, z, "sea_pickle[pickles=3,waterlogged=true]")

# --- the shore (the fighting floor) ----------------------------------------------------------------------------------------
OUT = 29                                  # the cloister's outer wall, inner face
for x in range(N):
    for z in range(N):
        r = math.hypot(x - C, z - C)
        if r <= POOL + 2.2: continue
        if max(abs(x - C), abs(z - C)) <= OUT:
            s(x, F - 1, z, PB); s(x, F, z, PR if r < 14 else PB)
# the lip: two steps down into the water on its north half, a straight drop elsewhere
for x in range(N):
    for z in range(N):
        r = math.hypot(x - C, z - C)
        if POOL < r <= POOL + 1.2: s(x, F, z, "dark_prismarine_slab[type=bottom,waterlogged=false]")
# the walk paving: one broad band of dark prismarine round the cloister (calm, no speckle)
for x in range(N):
    for z in range(N):
        d = max(abs(x - C), abs(z - C))
        if 23 <= d <= OUT and (x, F, z) in R.b: s(x, F, z, DP)
        if 15.3 <= math.hypot(x - C, z - C) <= 16.6 and g(x, F, z) in ("prismarine", "prismarine_bricks"): s(x, F, z, DP)   # the columns' ring

# --- the outer wall and the arcades ----------------------------------------------------------------------------------------
WALLH = {"n": 9, "e": 7, "w": 6, "s": 3}
for x in range(N):
    for z in range(N):
        d = max(abs(x - C), abs(z - C))
        if OUT < d <= OUT + 2:
            side = "n" if z - C <= -OUT and abs(x - C) <= OUT + 2 else "s" if z - C > OUT else "w" if x < C else "e"
            h = WALLH[side]
            if side == "s": h = (3, 1, 4, 2, 3, 0)[x % 6]                         # the south wall slumped with its walk
            for y in range(F - 1, F + 1 + h): s(x, y, z, PB if y % 4 else DP)
def arcade(points, h, axis):
    for i, (x, z) in enumerate(points):
        for y in range(F + 1, F + 1 + h): s(x, y, z, DP if y < F + h else "chiseled_stone_bricks" if False else DP)
        s(x, F + h, z, SL if i % 2 == 0 else DP)
    for (a, b) in zip(points, points[1:]):                                         # lintels between neighbouring piers
        (x1, z1), (x2, z2) = a, b
        for t in range(1, max(abs(x2 - x1), abs(z2 - z1))):
            x = x1 + (x2 > x1) * t if x1 != x2 else x1
            z = z1 + (z2 > z1) * t if z1 != z2 else z1
            s(x, F + h, z, "prismarine_brick_slab[type=bottom,waterlogged=false]")
            s(x, F + h - 1, z, "prismarine_brick_stairs[facing=%s,half=top,shape=straight,waterlogged=false]" % ("south" if axis == "x" else "east"))
arcade([(x, 9) for x in range(9, 54, 4)], 6, "x")                                  # north walk
arcade([(9, z) for z in range(13, 50, 4)], 5, "z")                                 # west walk
arcade([(53, z) for z in range(13, 50, 4)], 5, "z")                                # east walk
# the walks' roofs: half slabs from the arcade lintel to the outer wall, gone in two bays each
for x in range(3, 60):
    for z in range(3, 9):
        if not (21 <= x <= 28): s(x, F + 7, z, "dark_prismarine_slab[type=bottom,waterlogged=false]")
for z in range(10, 53):
    for x in range(3, 9):
        if not (30 <= z <= 37): s(x, F + 6, z, "dark_prismarine_slab[type=bottom,waterlogged=false]")
    for x in range(54, 60):
        if not (18 <= z <= 24): s(x, F + 6, z, "dark_prismarine_slab[type=bottom,waterlogged=false]")

# --- the slumped south walk: its arcade lies in the shore as stepping stones ------------------------------------------------
for x in range(4, 59):
    for z in range(48, 61):
        if (x, F, z) in R.b and z >= 52: s(x, F, z, W)                         # the walk went under: one shallow strip of tide
for (x, h) in ((6, 2), (10, 1), (14, 3), (18, 1), (22, 2), (40, 2), (44, 1), (48, 3), (52, 1), (56, 2)):   # its piers, broken off in a line
    for y in range(F, F + h + 1): s(x, y, 54, DP)
for x in range(26, 36):                                                              # the causeway in, kept dry
    for z in range(48, 61): s(x, F, z, PB)

# --- the six great columns round the cistern: three stand, three gnawed down ----------------------------------------------
for k in range(6):
    a = k * math.pi / 3 + math.pi / 6
    px, pz = round(C + 16 * math.cos(a)), round(C + 16 * math.sin(a))
    h = (12, 3, 12, 2, 12, 4)[k]
    for dx in (0, 1):
        for dz in (0, 1):
            for y in range(F + 1, F + 1 + h): s(px + dx, y, pz + dz, PR if y % 3 else DP)
    if h == 12:
        for dx in (-1, 0, 1, 2):
            for dz in (-1, 0, 1, 2): s(px + dx, F + 13, pz + dz, DP)
        s(px, F + 14, pz, SL)
    else:
        for (dx, dz, y) in ((2, 0, F + 1), (2, 1, F + 1), (3, 1, F + 1), (-1, 0, F + 1)):   # its drums fallen beside it
            s(px + dx, y, pz + dz, PR)

# --- the fallen bell and its cote (north) ----------------------------------------------------------------------------------
for y in range(F + 10, F + 15):
    s(29, y, 2, DP); s(33, y, 2, DP)
for x in range(29, 34): s(x, F + 15, 2, "dark_prismarine_slab[type=bottom,waterlogged=false]")
s(27, F + 1, 13, "bell[attachment=floor,facing=east,powered=false]")
for (x, z) in ((26, 12), (28, 12), (26, 14)): s(x, F + 1, z, "dark_prismarine_slab[type=bottom,waterlogged=false]")

# --- where the water reached: wet corners --------------------------------------------------------------------------------
for (x, z) in ((5, 5), (6, 5), (5, 6), (57, 5), (56, 6)): s(x, F + 1, z, "wet_sponge")
for (x, z) in ((4, 8), (58, 9)): s(x, F + 1, z, "sea_pickle[pickles=4,waterlogged=false]")

E.save(sys.argv[2])
print("saved", sys.argv[2])
