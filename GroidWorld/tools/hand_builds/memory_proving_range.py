"""The Mech Monstrosity's memory arena (memory/arena/proving_ground), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Proving Range. Not a place the machine was born but one it was tested: an open weapons range in daylight. A wide apron of light
concrete with white panels and painted lanes; at the north end the hangar it walked out of, its mouth open on the empty assembly cradle
(iron gantry, hanging chains, a crane rail across the mouth, blue windows lit from behind). Blast walls of iron block with black and
yellow hazard bands bound the range between lit concrete piers. Three squat pillboxes with firing slits and a line of shot-through target
frames are the cover against its guns; a radar mast and a floodlight tower are the silhouette. The way in is a gate in the south wall,
let down. Open sky (its rockets arc); invisible barrier outside the floor and a lid (arena_kit.contain).
Run from GroidWorld/: python tools/hand_builds/memory_proving_range.py <blank 80x30x64 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H, arena_kit as K
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
NX, NZ = 80, 64; C = 40; LID = 29
X0, X1, Z0, Z1 = 6, 74, 5, 58
GRAY = "light_gray_concrete"; WHITE = "white_concrete"; YEL = "yellow_concrete"; BLK = "black_concrete"; IRON = "iron_block"
P = dict(wall=GRAY, pier="smooth_stone", base="polished_andesite", cap="smooth_stone", light="sea_lantern", trim="stone_stairs", slab="smooth_stone_slab")
def inner(x, z): return X0 <= x <= X1 and Z0 <= z <= Z1
def noise(x, z, a=0.2, b=0.13): return (math.sin(x * a + z * b + 0.6) + math.sin(x * b * 1.8 - z * a * 1.1 + 1.9)) / 2
def stair(name, f, half="bottom"): return "%s[facing=%s,half=%s,shape=straight,waterlogged=false]" % (name, f, half)
def slab(name, t="bottom"): return "%s[type=%s,waterlogged=false]" % (name, t)
def bars(): return "iron_bars[north=false,south=false,east=false,west=false,waterlogged=false]"

# --- ground and apron: light concrete, big white panels, painted lanes ------------------------------------------------------------------------
for x in range(NX):
    for z in range(NZ):
        s(x, 0, z, "stone"); s(x, 1, z, "smooth_stone" if not inner(x, z) else GRAY)
for x in range(X0, X1 + 1):
    for z in range(Z0, Z1 + 1):
        if (x - X0) // 17 % 2 == 0 and (z - Z0) // 13 % 2 == 0 or (x - X0) // 17 % 2 == 1 and (z - Z0) // 13 % 2 == 1: s(x, 1, z, WHITE)   # a checker of big panels
        if x in (X0 + 2, X1 - 2) or z in (Z0 + 2, Z1 - 2): s(x, 1, z, YEL)                              # the boundary line
        if z == 46 or z == 47: s(x, 1, z, YEL if 14 <= x <= 66 else g(x, 1, z))                        # the firing line
        if x in (C - 12, C, C + 12) and 17 <= z <= 45: s(x, 1, z, GRAY if x != C else BLK)            # lane lines
        if abs(x - C) <= 1 and abs(z - 30) <= 1 or (abs(math.hypot(x - C, z - 30) - 6.5) < 0.6): s(x, 1, z, BLK)   # a ring marked at mid-range
# --- the blast walls, piers between them -------------------------------------------------------------------------------------------------------
for x in range(NX):
    for z in range(NZ):
        if inner(x, z) or not (X0 - 3 <= x <= X1 + 3 and Z0 - 3 <= z <= Z1 + 4): continue
        if z < Z0 and 22 <= x <= 58: continue                                                        # the hangar stands there
        for y in range(2, 9):
            st = IRON
            if y in (5, 6): st = YEL if ((x + z) // 2) % 2 == 0 else BLK                              # hazard bands
            s(x, y, z, st)
        s(x, 9, z, slab("smooth_stone_slab"))
for z in (12, 22, 32, 42, 52): K.pier(s, P, X0, 2, z, "east", 6); K.pier(s, P, X1, 2, z, "west", 6)
for x in (14, 30, 50, 66): K.pier(s, P, x, 2, Z1, "north", 6)

# --- the hangar (north): a shell, an open mouth, the cradle inside, the crane rail --------------------------------------------------------------
HX0, HX1, HZ0, HZ1, HH = 22, 58, 5, 13, 13
for x in range(HX0 - 1, HX1 + 2):
    for z in range(HZ0 - 3, HZ1 + 1):
        for y in range(1, HH + 1):
            edge = x in (HX0 - 1, HX1 + 1) or z == HZ0 - 3 or z == HZ1 or y == HH
            if not edge: continue
            s(x, y, z, YEL if (y in (HH - 2, HH - 1) and (x // 2) % 2 == 0) else (BLK if y in (HH - 2, HH - 1) else GRAY))
for x in range(HX0 - 1, HX1 + 2):                                                                   # the roof: iron plate over trusses
    for z in range(HZ0 - 3, HZ1 + 1): s(x, HH, z, IRON)
for x in range(C - 11, C + 12):                                                                      # the mouth: 23 wide, 10 high
    for y in range(2, 12): s(x, y, HZ1, "air")
    s(x, 12, HZ1, BLK if x % 2 else YEL); s(x, 11, HZ1, IRON)
for sg in (-1, 1):                                                                                   # the mouth's jambs: iron piers
    for y in range(2, 13):
        for dx in (12, 13): s(C + sg * dx, y, HZ1, IRON)
for x in range(HX0 + 2, HX1 - 1):                                                                    # blue windows lit from behind, high on the facade
    if (x - HX0) % 4 in (0, 1) and not (C - 12 <= x <= C + 12):
        s(x, 7, HZ1 - 1, GRAY)                                                    # a sill under the lamps
        for y in (8, 9): s(x, y, HZ1, "light_blue_stained_glass"); s(x, y, HZ1 - 1, "sea_lantern")
for x in range(HX0, HX1 + 1):                                                                        # the dark floor inside
    for z in range(HZ0 - 2, HZ1): s(x, 1, z, "polished_deepslate")
for z in range(HZ0 - 2, HZ1):                                                                        # the crane rail along the whole mouth's width, inside
    for x in range(HX0, HX1 + 1): s(x, 10, z, IRON) if z == HZ1 - 2 else None
for dx in (-18, 18):
    for y in range(2, 10): s(C + dx, y, HZ1 - 2, IRON); s(C + dx, y, HZ1 - 3, IRON)
# the empty cradle: a bed, twin gantry towers with chains and open claws
for x in range(C - 7, C + 8):
    for z in range(HZ0, HZ1 - 3): s(x, 2, z, "smooth_stone"); s(x, 3, z, "smooth_stone") if abs(x - C) <= 5 and z in (HZ0, HZ0 + 1) else None
for sg in (-1, 1):
    for y in range(2, 10):
        s(C + sg * 9, y, HZ0 + 2, IRON); s(C + sg * 9, y, HZ0 + 3, IRON)
    for x in range(C + sg * 3, C + sg * 9 + (1 if sg > 0 else -1), sg): s(x, 9, HZ0 + 2, IRON)
    for y in (8, 7, 6): s(C + sg * 5, y, HZ0 + 2, "chain[axis=y,waterlogged=false]")
    s(C + sg * 5, 5, HZ0 + 2, bars())
    s(C + sg * 5, 2, HZ0 + 5, "blue_stained_glass") if False else None
for x in (C - 4, C, C + 4): s(x, 5, HZ0 - 3, "sea_lantern")                                          # lamps over the cradle, set in the rear wall

# --- three pillboxes: hollow, a firing slit north, a door south ----------------------------------------------------------------------------------
def pillbox(x0, z0):
    for x in range(x0, x0 + 8):
        for z in range(z0, z0 + 5):
            for y in range(2, 6):
                wall = x in (x0, x0 + 7) or z in (z0, z0 + 4)
                s(x, y, z, GRAY if wall else "air")
            s(x, 6, z, "smooth_stone_slab[type=bottom,waterlogged=false]" if False else "smooth_stone")
    for x in range(x0 + 2, x0 + 6): s(x, 4, z0, bars())                                             # the slit
    for x in (x0 + 3, x0 + 4):
        for y in (2, 3): s(x, y, z0 + 4, "air")                                                      # the door
    for x in range(x0, x0 + 8): s(x, 5, z0, YEL if x % 2 else BLK)
    s(x0 + 1, 2, z0 + 1, "lantern[hanging=false,waterlogged=false]")
for (x0, z0) in ((18, 30), (54, 30), (36, 40)): pillbox(x0, z0)

# --- the target line: frames with bullseyes, shot through --------------------------------------------------------------------------------------
for x in (12, 20, 60, 68):
    z = 24
    for y in range(2, 7): s(x - 2, y, z, IRON); s(x + 2, y, z, IRON)
    for dx in range(-1, 2):
        for y in (3, 4, 5):
            if (dx + y + x) % 5 == 0: continue                                                       # a hole shot clean through
            s(x + dx, y, z, WHITE if (dx, y) != (0, 4) else "target")
    for dx in (-2, -1, 0, 1, 2): s(x + dx, 6, z, IRON)

# --- radar mast (north-east inside the wall) and floodlight tower (south-west) -----------------------------------------------------------------
MX, MZ = 68, 12
for dx in range(-2, 3):
    for dz in range(-2, 3): s(MX + dx, 2, MZ + dz, "stone_bricks"); s(MX + dx, 1, MZ + dz, GRAY)
for y in range(3, 21):
    for (dx, dz) in ((-1, -1), (1, -1), (-1, 1), (1, 1)): s(MX + dx, y, MZ + dz, IRON)
    if y % 4 == 0:
        for dx in range(-1, 2):
            for dz in range(-1, 2): s(MX + dx, y, MZ + dz, IRON)
for dx in range(-4, 5):
    for dz in range(-4, 5):
        d = math.hypot(dx, dz)
        if d <= 4.2: s(MX + dx, 21, MZ + dz, "quartz_slab[type=top,waterlogged=false]" if d > 2.5 else "quartz_block")
        if 3.0 <= d <= 4.2: s(MX + dx, 22, MZ + dz, "quartz_slab[type=bottom,waterlogged=false]")
s(MX, 22, MZ, IRON); s(MX, 23, MZ, IRON); s(MX, 24, MZ, "lightning_rod[facing=up,powered=false,waterlogged=false]")
FX, FZ = 10, 50
for y in range(2, 15): s(FX, y, FZ, IRON)
for dx in range(-2, 3): s(FX + dx, 15, FZ, IRON); s(FX + dx, 16, FZ, "sea_lantern") if abs(dx) != 1 else s(FX + dx, 16, FZ, "sea_lantern")
for y in range(2, 5): s(FX + 1, y, FZ, "stone_bricks"); s(FX - 1, y, FZ, "stone_bricks")

# --- the gate (south) ---------------------------------------------------------------------------------------------------------------------------
K.gate(s, P, C, 2, Z1 + 1, "north", w=7, h=9)
for z in range(Z1 + 1, Z1 + 6):
    for x in range(C - 3, C + 4):
        s(x, 1, z, GRAY)
        if z >= Z1 + 4:
            for y in range(2, 11): s(x, y, z, "air")
K.portcullis(s, C, 2, Z1 + 1, "north", w=7, h=9)

K.joins(E)
K.contain(E, inner, LID)
E.save(sys.argv[2])
print("saved", sys.argv[2])
