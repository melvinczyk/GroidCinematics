"""The Abyssal Corrupter's memory arena (memory/arena/reliquary; the Tide Sourcer altar), built by hand (docs/delve/ROOM_AUDIT.md method).
The boss is of the deep dark (owner, 2026-11-24), so: the Sculk Hollow. A domed cavern under an ancient city, its floor laid in deepslate
tiles. At its middle the sculk broke through: a wound of sculk round a catalyst, three shriekers about it (they cannot call anything), and
five tongues of sculk running out across the tiles toward the walls. Ten columns of the city still hold the dome; stalactites hang between
them and soul lanterns on long chains. At the north, up three steps, the city's great frame of reinforced deepslate, the thing the
corrupter came through, soul fire either side. In the east the wall gave way onto one of the city's rooms: its floor is tipped into the
hollow with the room's carpet, a broken bed, a chest and candles, under a heap of rubble. The way in is the gate in the south.
Closed above (the dome); invisible barrier outside the floor and a lid (arena_kit.contain).
Run from GroidWorld/: python tools/hand_builds/memory_sculk_hollow.py <blank 71x40x71 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H, arena_kit as K
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
N = 71; C = 35; RAD = 27; LID = 38
DT = "deepslate_tiles"; DB = "deepslate_bricks"; PD = "polished_deepslate"; CD = "cobbled_deepslate"; RD = "reinforced_deepslate"
P = dict(wall=DB, pier=PD, base=PD, cap="chiseled_deepslate", light="sculk_catalyst", trim="deepslate_brick_stairs", slab="deepslate_brick_slab")
SHR = "sculk_shrieker[can_summon=false,shrieking=false,waterlogged=false]"
SENS = "sculk_sensor[power=0,sculk_sensor_phase=inactive,waterlogged=false]"
def r(x, z): return math.hypot(x - C, z - C)
def ceil(x, z): return 26 - int(r(x, z) ** 2 / 60)            # the dome: 26 over the middle, 14 at the wall
def inner(x, z): return r(x, z) <= RAD
def is_air(x, y, z): return (x, y, z) not in R.b or g(x, y, z) == "air"

# --- the hollow: floor, dome, walls ------------------------------------------------------------------------------------------
for x in range(N):
    for z in range(N):
        d = r(x, z)
        if d <= RAD:
            s(x, 0, z, "deepslate"); s(x, 1, z, DT)
            for y in range(2, ceil(x, z) + 1): s(x, y, z, "air")
            s(x, ceil(x, z) + 1, z, "deepslate"); s(x, ceil(x, z) + 2, z, "deepslate")
        elif d <= RAD + 3:
            for y in range(0, ceil(x, z) + 3): s(x, y, z, "deepslate" if y > 4 else DB)
# the wall's foot: deepslate bricks to a height that changes bay by bay, tuff where the rock shows (drawn per bearing, 30-degree bays)
FOOT = [5, 3, 6, 4, 2, 5, 3, 6, 4, 5, 2, 4]
for x in range(N):
    for z in range(N):
        d = r(x, z)
        if RAD < d <= RAD + 1.5:
            b = int(((math.degrees(math.atan2(z - C, x - C)) + 360) % 360) // 30)
            for y in range(1, ceil(x, z) + 2): s(x, y, z, DB if y <= FOOT[b] else "tuff" if b in (2, 7) else "deepslate")

# --- the floor: tiles, a polished ring round the wound, five tongues of sculk drawn by hand ----------------------------------------
K.ring(s, C, C, 6.5, 7.6, 1, PD)
for (x, z) in [(x, z) for x in range(N) for z in range(N) if r(x, z) <= 4.2]: s(x, 1, z, "sculk")
s(C, 1, C, "sculk_catalyst")
TONGUES = [[(35, 31), (36, 28), (36, 25), (37, 22), (37, 19)],                         # north, toward the frame
           [(39, 34), (42, 34), (45, 33), (48, 33), (51, 34), (54, 36)],               # east, toward the broken room
           [(38, 38), (40, 41), (42, 44), (43, 47), (45, 50)],
           [(32, 38), (30, 41), (27, 43), (24, 44), (21, 47)],
           [(31, 34), (28, 33), (25, 31), (22, 31), (19, 29), (16, 28), (13, 28)]]
for line in TONGUES:
    for i, (x, z) in enumerate(line):
        w = 2 if i < len(line) // 2 else 1
        for dx in range(-w, w + 1):
            for dz in range(-w, w + 1):
                if abs(dx) + abs(dz) <= w and inner(x + dx, z + dz): s(x + dx, 1, z + dz, "sculk")
        for dx in range(-w - 1, w + 2):                                           # veins over the tiles at the tongue's edge
            for dz in range(-w - 1, w + 2):
                p = (x + dx, 1, z + dz)
                if abs(dx) + abs(dz) == w + 1 and inner(p[0], p[2]) and g(*p) in ("deepslate_tiles", "polished_deepslate") and is_air(p[0], 2, p[2]):
                    s(p[0], 2, p[2], "sculk_vein[down=true,east=false,north=false,south=false,up=false,waterlogged=false,west=false]")
for (x, z) in ((35, 30), (40, 37), (30, 38)): s(x, 2, z, SHR)
for (x, z) in ((44, 33), (23, 44), (40, 19), (20, 30)): s(x, 2, z, SENS)

# --- ten columns of the city holding the dome; soul lanterns between them on long chains -------------------------------------
COLS = []
for k in range(10):
    a = math.radians(k * 36 + 18)
    if 80 <= (k * 36 + 18) <= 100: continue
    px, pz = round(C + 22 * math.cos(a)), round(C + 22 * math.sin(a))
    COLS.append((px, pz))
    top = ceil(px, pz)
    for dx in (0, 1):
        for dz in (0, 1):
            s(px + dx, 2, pz + dz, PD)
            for y in range(3, top + 1): s(px + dx, y, pz + dz, DB if (y - 3) % 7 else "chiseled_deepslate")
    for (dx, dz, f) in ((-1, 0, "east"), (2, 0, "west"), (0, -1, "south"), (0, 2, "north"), (-1, 1, "east"), (2, 1, "west"), (1, -1, "south"), (1, 2, "north")):
        s(px + dx, 2, pz + dz, "deepslate_brick_stairs[facing=%s,half=bottom,shape=straight,waterlogged=false]" % f)
        y = ceil(px + dx, pz + dz)
        if is_air(px + dx, y, pz + dz): s(px + dx, y, pz + dz, "deepslate_brick_stairs[facing=%s,half=top,shape=straight,waterlogged=false]" % f)
for (x, z, drop) in ((35, 35, 0), (28, 26, 7), (43, 27, 6), (26, 43, 8), (44, 44, 5), (35, 17, 4), (16, 36, 5), (54, 36, 6)):
    top = ceil(x, z)
    if drop == 0: continue
    for y in range(top - drop + 1, top + 1): s(x, y, z, "chain[axis=y,waterlogged=false]")
    s(x, top - drop, z, "soul_lantern[hanging=true,waterlogged=false]")

# --- stalactites: clusters under the dome, each tip by hand (x, z, length) ---------------------------------------------------
DRIP = [(31, 29, 4), (32, 29, 2), (31, 30, 1), (40, 31, 3), (41, 31, 5), (41, 32, 2), (29, 40, 3), (30, 40, 1), (39, 41, 4), (38, 42, 2),
        (24, 34, 3), (47, 38, 4), (47, 39, 2), (33, 46, 3), (36, 24, 2), (20, 26, 3), (50, 27, 2), (22, 48, 2), (48, 47, 3)]
for (x, z, n) in DRIP:
    top = ceil(x, z)
    s(x, top, z, "dripstone_block")
    for i in range(n):
        th = "tip" if i == n - 1 else "frustum" if i == n - 2 else "middle" if i > 0 else "base"
        if n == 1: th = "tip"
        s(x, top - 1 - i, z, "pointed_dripstone[thickness=%s,vertical_direction=down,waterlogged=false]" % th)

# --- the frame (north): up three steps, the city's great frame of reinforced deepslate, soul fire either side ---------------------
K.dais(s, P, 24, 9, 46, 17, 1, steps=3, top=PD)
for (x0, x1) in ((26, 28), (42, 44)):                                        # the two legs
    for x in range(x0, x1 + 1):
        for z in (10, 11):
            for y in range(5, 19): s(x, y, z, RD)
for x in range(26, 45):                                                       # the lintel, stepped at its ends
    for z in (10, 11):
        for y in (19, 20): s(x, y, z, RD)
    if x in (29, 41):
        for z in (10, 11): s(x, 18, z, RD)
for x in range(29, 42):                                                       # what fills it: sculk, as if it grew out through it
    for y in range(5, 18):
        if (x * 3 + y * 5) % 11 < 4 or y < 7: s(x, y, 10, "sculk")
for x in range(29, 42):
    for y in range(5, 18):
        if g(x, y, 10) != "sculk": s(x, y, 10, "sculk_vein[down=false,east=false,north=false,south=true,up=false,waterlogged=false,west=false]") if g(x, y, 11) == "air" else None
for x in range(29, 42):
    for y in range(5, 18): s(x, y, 9, "deepslate") if is_air(x, y, 9) else None           # the frame stands against the rock
for (x, z) in ((23, 14), (47, 14)):
    s(x, 2, z, "chiseled_deepslate"); s(x, 3, z, "soul_campfire[facing=south,lit=true,signal_fire=false,waterlogged=false]")
for (x, z, n) in ((30, 13, 3), (32, 14, 2), (38, 14, 4), (40, 12, 1), (34, 14, 2)):
    s(x, 5, z, "candle[candles=%d,lit=false,waterlogged=false]" % n)
s(36, 5, 13, "skeleton_skull[rotation=8]")

# --- the broken room (east): the wall gone, the room's floor tipped into the hollow under rubble ---------------------------------
for x in range(58, 66):
    for z in range(30, 42):
        for y in range(2, 11): R.b.pop((x, y, z), None)
for x in range(58, 66):                                                       # the room behind: its own walls, floor and roof
    for z in range(29, 43):
        s(x, 1, z, DT)
        if z in (29, 42) or x == 65:
            for y in range(2, 11): s(x, y, z, DB)
        s(x, 11, z, "deepslate")
for x in range(58, 65):
    for z in range(30, 42):
        for y in range(2, 11): s(x, y, z, "air")
for z in range(31, 41): s(63, 2, z, "gray_carpet" if z % 4 else "blue_carpet")
s(62, 2, 32, "light_gray_bed[facing=south,occupied=false,part=head]"); s(62, 2, 33, "light_gray_bed[facing=south,occupied=false,part=foot]")
s(64, 2, 38, "chest[facing=west,type=single,waterlogged=false]"); s(64, 2, 39, "barrel[facing=up,open=false]")
for (x, z, n) in ((64, 34, 2), (61, 39, 3), (60, 35, 1)): s(x, 2, z, "candle[candles=%d,lit=true,waterlogged=false]" % n)
HEAP = {(56, 34): 3, (56, 35): 4, (56, 36): 3, (57, 35): 2, (55, 35): 2, (55, 36): 1, (57, 34): 1, (57, 37): 2, (56, 37): 2, (54, 35): 1,
        (58, 35): 1, (58, 36): 2}
for (x, z), h in HEAP.items():
    for y in range(2, 2 + h): s(x, y, z, CD if (x + y) % 3 else DB)
    s(x, 2 + h, z, "cobbled_deepslate_slab[type=bottom,waterlogged=false]")
for (x, z) in ((53, 31), (52, 39), (50, 33)): s(x, 2, z, "cracked_deepslate_bricks")
s(54, 2, 38, "skeleton_skull[rotation=3]")

# --- the gate (south) ------------------------------------------------------------------------------------------------------
K.gate(s, P, C, 2, 62, "north", w=7, h=8)
for z in range(62, 66):
    for x in range(C - 3, C + 4): s(x, 1, z, PD)

# --- isolation -----------------------------------------------------------------------------------------------------------
K.portcullis(s, C, 2, 62, "north", w=7, h=8)
K.contain(E, inner, LID)

E.save(sys.argv[2])
print("saved", sys.argv[2])
