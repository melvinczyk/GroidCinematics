"""The Abyssal Warden's memory arena (memory/arena/echo_well), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Listening Hall. The ancient city's amphitheatre, built so that a sound on its stage carried to every seat; the Warden is what
listened. A round stage of deepslate tiles ringed in polished stone, sculk sensors set in it where the listeners' feet were; six tiers of
seats rise round it, each a step up. At the north, over the top tiers, the city's organ: a frame of reinforced deepslate twenty-one wide
and its pipes of basalt, bars and chain, some tall, some broken, sculk grown up its foot from a catalyst. The sculk has taken two broad
patches of the seats. Candles burn on the tiers where the last audience left them. The way in is a passage cut through the tiers from
the gate in the south, let down. Open to a night sky (the altar's "night"); invisible barrier outside the floor and a lid.
Run from GroidWorld/: python tools/hand_builds/memory_listening_hall.py <blank 67x40x67 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H, arena_kit as K
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
N = 67; C = 33; LID = 36
STAGE = 14.5; RIM = 27; WALL_H = 9
DT = "deepslate_tiles"; DB = "deepslate_bricks"; PD = "polished_deepslate"; RD = "reinforced_deepslate"
P = dict(wall=DB, pier=PD, base=PD, cap="chiseled_deepslate", light="sculk_catalyst", trim="deepslate_brick_stairs", slab="deepslate_brick_slab")
def r(x, z): return math.hypot(x - C, z - C)
def inner(x, z): return r(x, z) <= RIM
def is_air(x, y, z): return (x, y, z) not in R.b or g(x, y, z) == "air"
def outward(x, z):
    a = math.degrees(math.atan2(z - C, x - C)) % 360
    return ("east", "south", "west", "north")[int(((a + 45) % 360) // 90)]
def aisle(x, z): return abs(x - C) <= 3 and z > C                          # the passage in from the south gate
def tier(x, z):
    d = r(x, z)
    if d <= STAGE or aisle(x, z): return 0
    return min(6, int((d - STAGE) // 2) + 1)

# --- the bowl: stage, tiers, rim wall -------------------------------------------------------------------------------------
for x in range(N):
    for z in range(N):
        d = r(x, z)
        if d > RIM + 3: continue
        s(x, 0, z, "deepslate")
        if d <= RIM:
            t = tier(x, z)
            for y in range(1, 1 + t): s(x, y, z, DB)
            s(x, 1 + t, z, DT if t else DT)
            if t == 0 and d > STAGE: s(x, 1, z, PD)                           # the passage floor
        else:
            for y in range(1, 8 + WALL_H): s(x, y, z, DB if y > 3 else PD)
# the seat fronts: where the cell toward the stage is lower, the top is a step whose tall back is away from the stage
for x in range(N):
    for z in range(N):
        t = tier(x, z)
        if t == 0 or r(x, z) > RIM: continue
        f = outward(x, z); dx, dz = {"east": (1, 0), "west": (-1, 0), "south": (0, 1), "north": (0, -1)}[f]
        if tier(x - dx, z - dz) < t and not aisle(x - dx, z - dz):
            s(x, 1 + t, z, "deepslate_tile_stairs[facing=%s,half=bottom,shape=straight,waterlogged=false]" % f)
# the passage: walled where it cuts the tiers
for z in range(C, N):
    for x in (C - 4, C + 4):
        if r(x, z) > STAGE and r(x, z) <= RIM:
            for y in range(1, 2 + tier(x, z)): s(x, y, z, DB)
            s(x, 2 + tier(x, z), z, "deepslate_brick_slab[type=bottom,waterlogged=false]")

# --- the stage ----------------------------------------------------------------------------------------------------------
for x in range(N):
    for z in range(N):
        d = r(x, z)
        if d <= STAGE:
            s(x, 1, z, DT)
            if 13.5 < d: s(x, 1, z, PD)
            if 6.5 < d <= 7.4: s(x, 1, z, PD)
            if d <= 2.2: s(x, 1, z, "chiseled_deepslate")
for k in range(8):                                                           # sensors where the listeners' feet were
    a = math.radians(k * 45 + 22.5)
    x, z = round(C + 10.5 * math.cos(a)), round(C + 10.5 * math.sin(a))
    s(x, 1, z, PD); s(x, 2, z, "sculk_sensor[power=0,sculk_sensor_phase=inactive,waterlogged=false]") if k % 2 else s(x, 1, z, "sculk")

# --- the organ (north) ------------------------------------------------------------------------------------------------------
OZ = C - RIM + 2                                                              # its front, on the top tiers
for x in range(C - 10, C + 11):
    for z in range(OZ - 3, OZ + 1):
        base = 1 + tier(x, z)
        for y in range(2, base + 1): s(x, y, z, DB)
for x in (C - 10, C - 9, C + 9, C + 10):                                      # the frame's legs
    for z in (OZ - 1, OZ):
        for y in range(8, 30): s(x, y, z, RD)
for x in range(C - 10, C + 11):                                               # the frame's head
    for z in (OZ - 1, OZ):
        for y in (30, 31): s(x, y, z, RD)
PIPES = [(-8, 20, "polished_basalt[axis=y]"), (-7, 24, "iron_bars"), (-6, 18, "polished_basalt[axis=y]"), (-5, 26, "polished_basalt[axis=y]"),
         (-4, 15, "chain"), (-3, 22, "polished_basalt[axis=y]"), (-2, 28, "polished_basalt[axis=y]"), (-1, 19, "iron_bars"),
         (0, 29, "polished_basalt[axis=y]"), (1, 17, "iron_bars"), (2, 27, "polished_basalt[axis=y]"), (3, 12, "polished_basalt[axis=y]"),
         (4, 23, "chain"), (5, 25, "polished_basalt[axis=y]"), (6, 14, "polished_basalt[axis=y]"), (7, 21, "iron_bars"), (8, 19, "polished_basalt[axis=y]")]
for (dx, top, st) in PIPES:                                                    # pipes stand on the organ's base and rise to their own heights
    x = C + dx; z = OZ - 1
    for y in range(8, top + 1):
        s(x, y, z, st if st != "chain" else "chain[axis=y,waterlogged=false]")
    s(x, top + 1, z, "deepslate_brick_slab[type=bottom,waterlogged=false]") if st == "polished_basalt[axis=y]" and top < 29 else None
    if st != "polished_basalt[axis=y]":                                         # bars and chain need a block above them: a cap
        s(x, top + 1, z, PD)
for x in range(C - 8, C + 9): s(x, 7, OZ - 1, PD)                              # the pipes' base (the wind chest)
# every pipe stands on the chest; one that stops short of the head ends in a slab, and bars or chain in a cap block (above)
s(C, 8, OZ, "sculk_catalyst")                                                 # the catalyst at its foot, sculk grown up the chest
for (x, z) in ((C - 1, OZ), (C + 1, OZ), (C - 2, OZ), (C + 2, OZ), (C, OZ + 1)):
    if (x, 7, z) in R.b and g(x, 7, z) != "air": s(x, 7, z, "sculk")

# --- sculk taking two broad patches of the seats -----------------------------------------------------------------------------
for (cx, cz, rad) in ((C + 17, C - 10, 5.5), (C - 19, C + 6, 4.5)):
    for x in range(N):
        for z in range(N):
            if math.hypot(x - cx, z - cz) <= rad and inner(x, z) and tier(x, z) > 0:
                t = tier(x, z)
                if g(x, 1 + t, z) == DT: s(x, 1 + t, z, "sculk")

# --- candles left on the seats (on full tops only) and soul fire at the passage mouth ------------------------------------------
for (x, z) in ((C - 14, C - 14), (C + 15, C + 12), (C - 20, C - 3), (C + 21, C + 2), (C - 9, C + 19), (C + 10, C + 19), (C - 2, C - 23)):
    t = tier(x, z)
    if t and g(x, 1 + t, z) in (DT, "sculk") and is_air(x, 2 + t, z): s(x, 2 + t, z, "candle[candles=%d,lit=true,waterlogged=false]" % (1 + (x + z) % 4))
for x in (C - 3, C + 3):
    s(x, 2, C + 16, "chiseled_deepslate"); s(x, 3, C + 16, "soul_campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")
# pilasters round the rim wall, a soul lantern standing on each
for k in range(18):
    a = math.radians(k * 20 + 10)
    if 70 <= (k * 20 + 10) <= 110: continue
    x, z = round(C + (RIM + 0.6) * math.cos(a)), round(C + (RIM + 0.6) * math.sin(a))
    for y in range(8, 8 + WALL_H + 1): s(x, y, z, PD)
    s(x, 8 + WALL_H + 1, z, "chiseled_deepslate"); s(x, 8 + WALL_H + 2, z, "soul_lantern[hanging=false,waterlogged=false]")

# --- the gate (south) and isolation --------------------------------------------------------------------------------------
GZ = C + RIM + 1
K.gate(s, P, C, 2, GZ, "north", w=7, h=8)
for z in range(GZ, N):
    for x in range(C - 3, C + 4): s(x, 1, z, PD)
K.portcullis(s, C, 2, GZ, "north", w=7, h=8)
K.joins(E)
K.contain(E, inner, LID)

E.save(sys.argv[2])
print("saved", sys.argv[2])
