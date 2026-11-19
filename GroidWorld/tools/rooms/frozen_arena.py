"""Frozen Prison / boss_arena (and boss_arena_b: the same hall after it gave way): THE REFORGED RESERVOIR (81 x 34 x 81, gate in the south).
The prison's reservoir, drained into a round hall and frozen: a plain of ice for the fight, a stone ring round it, a raised island with a throne of ice at the centre,
a mass of the glacier hanging from the dome in a frozen waterfall, a horseshoe gallery over the north half on an arcade, reached by two stairs, a great sealed door
in the north wall frozen shut, braziers on the ring road.  Variant 1 ("fallen"): the west half of the gallery has collapsed, the waterfall's lower part has crashed
across the floor, the throne's back is broken, the lights are out."""
import math, sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools')
from hand_kit import *
OUT = sys.argv[1]; VAR = int(sys.argv[2]) if len(sys.argv) > 2 else 0
E, jig, SRC = start("frozen", "boss_arena_b" if VAR else "boss_arena")
s, f, g = E.s, E.fill, E.g
W = "cataclysm:frosted_stone_bricks"; P = "cataclysm:stone_pillar[axis=y]"; T = "cataclysm:stone_tiles"
CP = "cataclysm:chiseled_stone_brick_pillar"; FS = "cataclysm:frosted_stone_brick_stairs"; BS = "cataclysm:black_steel_block"
RAIL = "cataclysm:black_steel_fence"; ICE = "minecraft:packed_ice"; BLUE = "minecraft:blue_ice"; STAIR = "cataclysm:stone_tile_stairs"; SLAB = "cataclysm:stone_tile_slab"
TIP = "cataclysm:pointed_icicle[thickness=tip,vertical_direction=down,waterlogged=false]"
air = lambda *a: f(*a, "air")
SX, SY, SZ = E.R.sx, E.R.sy, E.R.sz
CX, CZ = SX // 2, SZ // 2 - 2
R0 = 36
def dome(r): return min(SY - 3, 17 + int((R0 - r) / R0 * (SY - 20)))
f(0, 0, 0, SX - 1, SY - 1, SZ - 1, W)
f(0, 1, 0, SX - 1, 1, SZ - 1, T)
for x in range(SX):
    for z in range(SZ):
        r = math.hypot(x - CX, z - CZ)
        if r <= R0: air(x, 2, z, x, dome(r), z)
# ---- the gate in the south, a short flared passage
gz = SZ - 1
air(CX - 1, 2, gz, CX + 1, 5, gz)
for z in range(CZ + R0 - 3, gz): air(CX - 2, 2, z, CX + 2, 6, z)
f(CX - 1, 1, gz, CX + 1, 1, gz, T)
for z in range(CZ + R0 - 3, gz): f(CX - 2, 1, z, CX + 2, 1, z, T)
s(CX - 2, 6, gz - 1, FS + "[facing=east,half=top]"); s(CX + 2, 6, gz - 1, FS + "[facing=west,half=top]"); f(CX - 2, 7, gz - 1, CX + 2, 7, gz - 1, CP + "[axis=x]")
put_jigsaws(E, jig)
# ---- the floor: the stone ring road (r 28..36), the ice plain inside it with two broad patches of blue ice, one inlaid circle round the island
for x in range(CX - 30, CX + 31):
    for z in range(CZ - 30, CZ + 31):
        r = math.hypot(x - CX, z - CZ)
        if r <= 28:
            blue = math.hypot(x - (CX + 12), z - (CZ + 10)) <= 8 or math.hypot(x - (CX - 14), z - (CZ - 9)) <= 6.5
            s(x, 1, z, BLUE if blue else ICE)
        if 8.4 <= r <= 9.4: s(x, 1, z, "stone_bricks")
for z in range(CZ + 28, gz): pass
f(CX, 1, CZ + 28, CX, 1, gz - 1, "stone_bricks")
# ---- the island and the throne of ice
for x in range(CX - 8, CX + 9):
    for z in range(CZ - 8, CZ + 9):
        r = math.hypot(x - CX, z - CZ)
        if r <= 6.6: s(x, 2, z, T)
        elif r <= 7.6: s(x, 2, z, SLAB + "[type=bottom]")
for x in range(CX - 6, CX + 7):
    for z in range(CZ - 6, CZ + 7):
        if 3.6 <= math.hypot(x - CX, z - CZ) <= 4.3: s(x, 2, z, "stone_bricks")
tz = CZ - 3
f(CX, 3, tz, CX, 8, tz, BLUE); f(CX - 1, 3, tz, CX - 1, 6, tz, BLUE); f(CX + 1, 3, tz, CX + 1, 6, tz, BLUE)
f(CX - 2, 3, tz, CX - 2, 4, tz, ICE); f(CX + 2, 3, tz, CX + 2, 4, tz, ICE); s(CX, 9, tz, CP + "[axis=y]")
s(CX, 3, tz + 1, STAIR + "[facing=south,half=bottom]"); s(CX - 1, 3, tz + 1, SLAB + "[type=bottom]"); s(CX + 1, 3, tz + 1, SLAB + "[type=bottom]")
if VAR:
    f(CX - 1, 7, tz, CX + 1, 9, tz, "air"); s(CX + 4, 3, tz + 3, BLUE); s(CX + 5, 3, tz + 3, ICE); s(CX + 4, 3, tz + 4, FS + "[facing=east,half=bottom]")
# ---- the frozen waterfall hanging from the dome over the island
top = dome(0)
for x in range(CX - 8, CX + 9):
    for z in range(CZ - 8, CZ + 9):
        r = math.hypot(x - CX, z - CZ)
        d = int(9 - r * 0.8 + ((x * 7 + z * 3) % 3)) if r <= 8 else 0
        if d > 0:
            t = dome(r)
            for y in range(t - d, t + 1): s(x, y, z, BLUE if (y + x) % 4 else ICE)
            if r <= 5 and (x + z) % 2 == 0: s(x, t - d - 1, z, TIP)
if VAR:
    for x in range(CX - 8, CX + 9):
        for z in range(CZ - 8, CZ + 9):
            if math.hypot(x - CX, z - CZ) <= 5 and top - 6 > 0:
                for y in range(top - 9, top - 4): s(x, y, z, "air")
    for i in range(0, 15):                                      # the lower part lies across the plain, drums of ice
        x, z = CX + 8 + i, CZ - 6 - int(i * 0.6)
        for dy in range(2, 5):
            for dz in (-1, 0, 1): s(x, dy, z + dz, BLUE if (i + dy) % 3 else ICE)
# ---- the ring road: braziers every 30 degrees on chiselled feet, buttress pilasters every 15
for k in range(12):
    x = CX + int(round(33 * math.cos(math.radians(k * 30 + 15)))); z = CZ + int(round(33 * math.sin(math.radians(k * 30 + 15))))
    if abs(x - CX) <= 3 and z > CZ: continue
    s(x, 2, z, CP + "[axis=y]"); s(x, 3, z, "soul_campfire[facing=south,lit=%s,signal_fire=false,waterlogged=false]" % ("false" if VAR else "true"))
for k in range(24):
    x = CX + int(round((R0 - 1) * math.cos(math.radians(k * 15)))); z = CZ + int(round((R0 - 1) * math.sin(math.radians(k * 15))))
    if abs(x - CX) <= 3 and z > CZ: continue
    t = dome(math.hypot(x - CX, z - CZ)) - 1
    f(x, 2, z, x, t, z, P); s(x, t, z, CP + "[axis=y]")
# ---- the horseshoe gallery over the north half: arcade at r=30, floor at y=8 (foot 9) from r=31 to 35, inner rail, stairs at east and west
def arc_cells(r1, r2, a1, a2):
    out = []
    for x in range(CX - 37, CX + 38):
        for z in range(CZ - 37, CZ + 38):
            r = math.hypot(x - CX, z - CZ); a = math.degrees(math.atan2(z - CZ, x - CX)) % 360
            if r1 <= r <= r2 and a1 <= a <= a2: out.append((x, z, r))
    return out
SKIP_W = VAR == 1
for (x, z, r) in arc_cells(30.5, 35.5, 180, 360):
    if SKIP_W and x < CX - 4 and z < CZ - 6 and (x + z) % 5: continue
    s(x, 8, z, T)
for (x, z, r) in arc_cells(30.5, 31.5, 180, 360):
    if SKIP_W and x < CX - 4 and z < CZ - 6 and (x + z) % 5: continue
    s(x, 9, z, RAIL)
for k in range(15):                                              # arcade columns and the beam above them
    ang = 180 + 12 * k + 6
    x = CX + int(round(30 * math.cos(math.radians(ang)))); z = CZ + int(round(30 * math.sin(math.radians(ang))))
    if SKIP_W and ang < 270 and x < CX - 4 and k % 2: continue
    f(x, 2, z, x, 7, z, P); s(x, 2, z, CP + "[axis=y]"); s(x, 7, z, CP + "[axis=y]")
# stairs: west at x ~ CX-34, east at x ~ CX+34, ascending towards the north, top lands on the gallery floor
for (sx_, face) in ((-1, "north"), (1, "north")):
    xs = [CX + sx_ * 33, CX + sx_ * 34]
    for i in range(7):
        z = CZ + 7 - i
        for x in xs:
            s(x, 2 + i, z, STAIR + "[facing=%s,half=bottom]" % face)
            if i: f(x, 2, z, x, 1 + i, z, W)
    for x in xs: f(x, 8, CZ - 1, x, 8, CZ, T)
    air(CX + sx_ * 33, 8, CZ + 1, CX + sx_ * 34, 12, CZ + 1)
# ---- the great door, north: a frame, sealed bars, frozen over
nx, nz = CX, CZ - R0 + 1
f(nx - 4, 2, nz, nx - 4, 13, nz, P); f(nx + 4, 2, nz, nx + 4, 13, nz, P)
for dx in range(-4, 5): s(nx + dx, 14, nz, CP + "[axis=x]")
for dx in range(-3, 4):
    f(nx + dx, 2, nz, nx + dx, 12, nz, "iron_bars")
f(nx - 3, 2, nz, nx + 3, 9, nz, "air") if False else None
for dx in range(-3, 4):
    for y in range(2, 13):
        if (dx * 5 + y * 3) % 7 < 3: s(nx + dx, y, nz + 1, ICE if y < 8 else BLUE)
for dx in (-2, 2): s(nx + dx, 12, nz + 1, TIP)
# ---- the intrusion, south-east: a hand-drawn mass bursting through the ring road
ix, iz = CX + 24, CZ + 24
for x in range(ix - 9, ix + 10):
    for z in range(iz - 9, iz + 10):
        d = math.hypot(x - ix, z - iz)
        if d <= 8.2 and 28 < math.hypot(x - CX, z - CZ) <= R0:
            h = int(round(10 * (1 - d / 8.2))) + (1 if (x * 3 + z) % 5 == 0 else 0)
            for y in range(2, 2 + h): s(x, y, z, BLUE if h >= 7 else ICE)
            if 0 < h <= 2: s(x, 2 + h, z, "snow[layers=2]")
# ---- lanterns from the dome
for k in range(8):
    x = CX + int(round(19 * math.cos(math.radians(k * 45)))); z = CZ + int(round(19 * math.sin(math.radians(k * 45))))
    t = dome(19)
    if VAR and k % 3 == 0: continue
    f(x, t - 3, z, x, t, z, "chain[axis=y]"); s(x, t - 4, z, "soul_lantern[hanging=true]" if not VAR else "chain[axis=y]") if False else s(x, t - 4, z, "soul_lantern[hanging=true]")
# ---- spawn markers on the ice plain
for (k, c) in enumerate(("white", "white", "light_gray", "light_gray", "black", "gray", "cyan", "yellow")):
    x = CX + int(round(16 * math.cos(math.radians(k * 45 + 20)))); z = CZ + int(round(16 * math.sin(math.radians(k * 45 + 20))))
    s(x, 2, z, c + "_concrete")
finish(E, OUT)
print("saved", OUT)
