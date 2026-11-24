"""The Agony Soul's memory arena (memory/arena/agony_court), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Court of Wails. A court of judgement cut in blackstone over a valley of soul sand, where souls were weighed and kept. A long
aisle runs from the gate to the judge's seat; at the middle the Scale, a round floor of polished blackstone with soul fire in four basins,
where the Agony Soul is held (it never walks: movement speed 0 in its own code). Down both long walls hang the gibbet cages of the kept,
each on its chain from a beam between two piers. Behind the judge's seat the Wall of the Waiting: a grid of small niches, a soul light or a
candle in each. Two hooded judges in blackstone flank the seat. In the south-east the valley broke in: basalt columns, soul soil heaped
with the ribs of something huge. The way in is the gate in the south, let down. Open to a night sky (the altar's "night"), barrier lid.
Run from GroidWorld/: python tools/hand_builds/memory_soul_court.py <blank 61x34x61 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H, arena_kit as K
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
N = 61; C = 30; LID = 30
X0, X1, Z0, Z1 = 8, 52, 6, 54                 # the court's inner faces
WALL_H = 14
BB = "polished_blackstone_bricks"; PB = "polished_blackstone"; BS = "blackstone"; SS = "soul_soil"; BA = "basalt[axis=y]"
P = dict(wall=BB, pier=PB, base="polished_basalt[axis=y]", cap="chiseled_polished_blackstone", light="crying_obsidian",
         trim="polished_blackstone_brick_stairs", slab="polished_blackstone_brick_slab")
def inner(x, z): return X0 <= x <= X1 and Z0 <= z <= Z1
def is_air(x, y, z): return (x, y, z) not in R.b or g(x, y, z) == "air"
def floor_top(x, z):
    y = 1
    while not is_air(x, y + 1, z): y += 1
    return y + 1
def put(x, z, st): s(x, floor_top(x, z), z, st)
SOUL_L = "soul_lantern[hanging=true,waterlogged=false]"
CHAIN = "chain[axis=y,waterlogged=false]"

# --- ground and floor: soul soil, the aisle, the Scale ---------------------------------------------------------------------
for x in range(X0 - 4, X1 + 5):
    for z in range(Z0 - 4, Z1 + 5):
        s(x, 0, z, BS); s(x, 1, z, SS)
for z in range(Z0, Z1 + 1):                                               # the aisle, gate to seat
    for x in range(C - 2, C + 3): s(x, 1, z, PB if abs(x - C) < 2 else BB)
for x in range(N):
    for z in range(N):
        d = math.hypot(x - C, z - C)
        if d <= 9.5: s(x, 1, z, PB)
        if 9.5 < d <= 10.5: s(x, 1, z, BB)
        if 5.5 < d <= 6.4: s(x, 1, z, "gilded_blackstone")               # the Scale's gilt ring
s(C, 1, C, P["cap"])
for (dx, dz) in ((8, 0), (-8, 0), (0, 8), (0, -8)):                      # four soul basins in the Scale
    s(C + dx, 1, C + dz, "soul_soil"); s(C + dx, 2, C + dz, "soul_fire")
    for (ex, ez) in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        s(C + dx + ex, 2, C + dz + ez, "polished_blackstone_slab[type=bottom,waterlogged=false]")
# soul sand in broad drifts along the wall feet (where the valley seeps in), never a speckle
for (x0, x1, z0, z1) in ((X0, X0 + 3, 20, 33), (X1 - 2, X1, 12, 22), (X0, X0 + 2, 44, 52)):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1): s(x, 1, z, "soul_sand")

# --- walls and piers ----------------------------------------------------------------------------------------------------
for x in range(X0 - 3, X1 + 4):
    for z in range(Z0 - 3, Z1 + 4):
        if inner(x, z): continue
        foot = 3 + (x // 8 + z // 8) % 2                                    # the footing steps up a course bay by bay
        for y in range(1, WALL_H + 1): s(x, y, z, PB if y <= foot else BB)
        s(x, WALL_H + 1, z, "polished_blackstone_brick_slab[type=bottom,waterlogged=false]")
PZ = list(range(12, 52, 8))                                                  # piers on the long walls
for z in PZ:
    K.pier(s, P, X0, 2, z, "east", WALL_H - 1); K.pier(s, P, X1, 2, z, "west", WALL_H - 1)
for x in (16, 44):
    K.pier(s, P, x, 2, Z1, "north", WALL_H - 1)
for (cx, cz) in ((X0 - 1, Z0 - 1), (X1 + 1, Z0 - 1), (X0 - 1, Z1 + 1), (X1 + 1, Z1 + 1)):
    for x in range(cx - 2, cx + 3):
        for z in range(cz - 2, cz + 3):
            for y in range(1, WALL_H + 5): s(x, y, z, PB if y < 4 or y > WALL_H + 2 else BB)
    s(cx, WALL_H + 5, cz, "soul_campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")

# --- the gibbets: a beam along each long wall from pier to pier, an arm out from it, a cage of bars hung on its chain ----------------
for i in range(len(PZ) - 1):
    za, zb = PZ[i], PZ[i + 1]
    zc = (za + zb) // 2
    top = 6 + (i % 3)                                                            # cages hang at different heights
    for (xw, dxa) in ((X0 + 1, 1), (X1 - 1, -1)):
        for z in range(za, zb + 1): s(xw, 12, z, "dark_oak_log[axis=z]")            # the beam, against the pier shafts at each end
        xa = xw + dxa                                                                # the arm out over the court, and the cage under it
        s(xa, 12, zc, "dark_oak_log[axis=x]"); s(xa + dxa, 12, zc, "dark_oak_log[axis=x]")
        cx = xa + dxa
        for y in range(top + 3, 12): s(cx, y, zc, CHAIN)
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1):
                s(cx + dx, top - 1, zc + dz, "polished_blackstone_slab[type=top,waterlogged=false]")      # its floor
                s(cx + dx, top + 2, zc + dz, "polished_blackstone_slab[type=bottom,waterlogged=false]")   # its lid, on the chain
                for y in (top, top + 1):
                    s(cx + dx, y, zc + dz, "air" if (dx, dz) == (0, 0) else "iron_bars[east=false,north=false,south=false,west=false,waterlogged=false]")
        s(cx, top, zc, "skeleton_skull[rotation=%d]" % (4 if dxa > 0 else 12) if i % 2 == 0 else "soul_lantern[hanging=false,waterlogged=false]")

# --- the judge's seat (north) and the two hooded judges ----------------------------------------------------------------
K.dais(s, P, C - 7, Z0, C + 7, Z0 + 6, 2, steps=2, top=PB)
for x in range(C - 2, C + 3):                                                # the seat: a block bench with a tall back
    s(x, 4, Z0 + 1, BB); s(x, 4, Z0 + 2, "polished_blackstone_brick_stairs[facing=north,half=bottom,shape=straight,waterlogged=false]")
for x in range(C - 2, C + 3):
    for y in range(5, 13 - abs(x - C)): s(x, y, Z0 + 1, BB if (x, y) != (C, 11) else "crying_obsidian")
for x in (C - 3, C + 3):
    s(x, 4, Z0 + 2, P["cap"]); s(x, 5, Z0 + 2, "soul_lantern[hanging=false,waterlogged=false]")
for jx in (C - 12, C + 12):                                                   # the judges: a robed figure, hood bowed toward the Scale
    for y in range(2, 9):
        for (dx, dz) in ((0, 0), (1, 0), (0, 1), (1, 1)):
            if y < 7 or (dx, dz) == (0, 1) or (dx, dz) == (1, 1): s(jx + dx, y, Z0 + 2 + dz, BS if y < 4 else PB)
    for (dx, dz) in ((-1, 0), (2, 0), (-1, 1), (2, 1)):
        s(jx + dx, 2, Z0 + 2 + dz, "polished_blackstone_stairs[facing=%s,half=bottom,shape=straight,waterlogged=false]" % ("east" if dx < 0 else "west"))
    for (dx, dz) in ((0, 1), (1, 1)): s(jx + dx, 9, Z0 + 2 + dz, "polished_blackstone_stairs[facing=north,half=bottom,shape=straight,waterlogged=false]")
    for (dx, dz) in ((0, 2), (1, 2)): s(jx + dx, 5, Z0 + 2 + dz, "polished_blackstone_stairs[facing=north,half=top,shape=straight,waterlogged=false]")   # folded hands

# --- the Wall of the Waiting (behind the seat): a grid of niches, each with a soul light or a candle --------------------------
for x in range(C - 10, C + 11):
    for y in range(3, 14):
        if (x - C) % 2 == 0 and y % 3 == 1 and abs(x - C) > 3 or ((x - C) % 2 == 0 and y % 3 == 1 and y > 12):
            s(x, y, Z0 - 1, "air"); s(x, y - 1, Z0 - 1, BB)
            s(x, y, Z0 - 1, "soul_lantern[hanging=false,waterlogged=false]" if (x + y) % 3 else "candle[candles=%d,lit=true,waterlogged=false]" % (1 + (x * y) % 4))

# --- the valley breaking in (south-east): basalt columns, soul soil heaped, the ribs of something huge ----------------------------
BASALT = {(46, 44): 9, (47, 44): 7, (48, 45): 11, (49, 44): 6, (50, 46): 8, (51, 45): 10, (52, 47): 5, (49, 47): 4, (51, 49): 7, (52, 50): 3,
          (50, 49): 3, (47, 47): 2}
for (x, z), h in BASALT.items():
    for y in range(2, 2 + h): s(x, y, z, BA)
    s(x, 2 + h, z, "polished_basalt[axis=y]") if h > 6 else None
MOUND = {(44, 46): 1, (45, 47): 2, (46, 48): 2, (47, 49): 3, (48, 50): 3, (49, 51): 2, (46, 50): 2, (45, 49): 1, (47, 51): 2, (48, 52): 2,
         (50, 52): 1, (44, 48): 1, (45, 51): 1, (46, 52): 1}
for (x, z), h in MOUND.items():
    for y in range(2, 2 + h): s(x, y, z, SS)
for i, z in enumerate(range(44, 53, 2)):                                       # ribs arching out of the soul soil
    h = (5, 6, 6, 5, 3)[i]
    for y in range(3, 3 + h): s(42, y, z, "bone_block[axis=y]")
    s(43, 2 + h, z, "bone_block[axis=x]"); s(44, 2 + h, z, "bone_block[axis=x]") if h > 4 else None   # the rib curls over
    s(42, 2, z, SS)

# --- soul fire braziers along the aisle and lanterns on chains from beams over it ----------------------------------------
for z in (18, 42):
    for x in (C - 5, C + 5):
        s(x, 2, z, P["cap"]); s(x, 3, z, "soul_campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")
for zb in (20, 36):                                                             # two beams across the court, pier shaft to pier shaft
    for x in range(X0 + 1, X1): s(x, 13, zb, "dark_oak_log[axis=x]")
    for x in (C - 8, C, C + 8):
        for y in (10, 11, 12): s(x, y, zb, CHAIN)
        s(x, 9, zb, SOUL_L)

# --- the gate (south) and isolation ------------------------------------------------------------------------------------
K.gate(s, P, C, 2, Z1 + 1, "north", w=7, h=9)
for z in range(Z1 + 1, N):
    for x in range(C - 3, C + 4): s(x, 1, z, PB)
K.portcullis(s, C, 2, Z1 + 1, "north", w=7, h=9)
K.joins(E)
K.contain(E, inner, LID)

E.save(sys.argv[2])
print("saved", sys.argv[2])
