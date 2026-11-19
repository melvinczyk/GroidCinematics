"""Magnetic Caves / boss_arena (and boss_arena_b, after the rock fell): THE POLE (77 x 32 x 77, gate in the south).
A round cavern with a magnet plate in the roof (scarlet) and another in the floor (azure) between which a great rock hangs in the field over the middle; the fighting floor round
it (cave floor, ore, ridges), a ring of rock islands held off the ground, pylons round the wall, a gallery over the north half, the energized seams of the walls running
scarlet to the west and azure to the east. Variant 1: the rock has dropped and lies cracked across the floor, the roof plate is half torn down, the field is dead
(no energized galena lit in the seams) and fewer islands remain."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from magnetic_kit import *
OUT = sys.argv[1]; VAR = int(sys.argv[2]) if len(sys.argv) > 2 else 0
E, jig, SRC = start("magnetic", "boss_arena_b" if VAR else "boss_arena")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
SX, SY, SZ = E.R.sx, E.R.sy, E.R.sz
R0 = 35; CX = SX // 2; CZ = SZ - 1 - R0 - 3; TOP = SY - 3
f(0, 0, 0, SX - 1, SY - 1, SZ - 1, W); f(0, 1, 0, SX - 1, 1, SZ - 1, R)
def dome(r): return min(TOP, 20 + int((R0 - r) / R0 * 11))
for x in range(SX):
    for z in range(SZ):
        r = math.hypot(x - CX, z - CZ)
        if r <= R0: air(x, 2, z, x, dome(r), z)
gz = SZ - 1
air(CX - 1, 2, gz, CX + 1, 5, gz)
for z in range(CZ + R0 - 3, gz): air(CX - 2, 2, z, CX + 2, 6, z)
f(CX - 2, 1, CZ + R0 - 3, CX + 2, 1, gz, R)
s(CX - 2, 6, gz - 1, BST + "[facing=east,half=top]"); s(CX + 2, 6, gz - 1, BST + "[facing=west,half=top]"); f(CX - 2, 7, gz - 1, CX + 2, 7, gz - 1, PG)
put_jigsaws(E, jig)
def pol(r, d): return (CX + int(round(r * math.cos(math.radians(d)))), CZ + int(round(r * math.sin(math.radians(d)))))
top = dome(0)
# the floor plate: a disc of azure neodymium with an energized ring, flush with the floor
for x in range(CX - 10, CX + 11):
    for z in range(CZ - 10, CZ + 11):
        r = math.hypot(x - CX, z - CZ)
        if r <= 8.5: s(x, 1, z, NA if r <= 5.5 else PG)
        if 6.0 <= r <= 7.0: s(x, 1, z, SCR if x < CX else AZ) if not VAR else s(x, 1, z, PG)
# the rock: held mid-air (var 0) or fallen and cracked (var 1)
if not VAR:
    boulder(E, CX, 15, CZ, 7, 3)
    for x in range(CX - 7, CX + 8):
        for z in range(CZ - 7, CZ + 8):
            r = math.hypot(x - CX, z - CZ)
            if r <= 5.5: f(x, top - 1, z, x, top, z, NS if x < CX else NA)
    f(CX - 1, 22, CZ - 1, CX + 1, top - 2, CZ + 1, CH) if top - 2 > 22 else None
    f(CX, 9, CZ, CX, 12, CZ, NEU) if False else None
else:
    boulder(E, CX + 6, 4, CZ + 3, 5, 9)
    boulder(E, CX - 9, 3, CZ - 6, 3, 11); boulder(E, CX + 14, 3, CZ - 8, 2, 13)
    for x in range(CX - 7, CX + 8):
        for z in range(CZ - 7, CZ + 8):
            r = math.hypot(x - CX, z - CZ)
            if 3 <= r <= 5.5 and (x * 3 + z) % 4: f(x, top - 1, z, x, top, z, NS if x < CX else NA)
    for x in range(CX - 3, CX + 4):
        for z in range(CZ - 3, CZ + 4): s(x, 1, z, R)
# islands held off the ground
for k in range(6 if not VAR else 3):
    x, z = pol(24, k * 60 + 30)
    if abs(x - CX) <= 4 and z > CZ: continue
    boulder(E, x, 6 + (k % 3), z, 2 + (k % 2), k * 5)
    f(x - 1, top - 2, z - 1, x + 1, top - 1, z + 1, NS if x < CX else NA) if False else None
# pylons round the wall, a gallery over the north half
for k in range(12):
    x, z = pol(32, k * 30 + 15)
    if abs(x - CX) <= 3 and z > CZ: continue
    pole(E, x, z, 2, 11, x < CX); s(x, 12, z, TESLA) if not VAR or k % 2 else None
for x in range(CX - 36, CX + 37):
    for z in range(CZ - 36, CZ + 37):
        r = math.hypot(x - CX, z - CZ); a = math.degrees(math.atan2(z - CZ, x - CX)) % 360
        if 30.5 <= r <= 34.5 and 180 <= a <= 360 and (not VAR or not (a < 235 and (x + z) % 3 == 0)): s(x, 11, z, SC)
        if 30.5 <= r <= 31.5 and 180 <= a <= 360 and (not VAR or not (a < 235 and x % 2)): s(x, 12, z, "iron_bars")
for sx_ in (-1, 1):
    xs = CX + sx_ * 32
    for i in range(10):
        z = CZ + 13 - i
        for x in (xs, xs + (1 if sx_ > 0 else -1)):
            s(x, 2 + i, z, ST + "[facing=north,half=bottom]")
            if i: f(x, 2, z, x, 1 + i, z, R)
    for x in (xs, xs + (1 if sx_ > 0 else -1)):
        for z in range(CZ + 4, CZ + 14): s(x, 11, z, "air"); s(x, 12, z, "air")
        s(x, 11, CZ + 3, SC)
# the seams in the walls: scarlet west, azure east; dead in variant 1
for k in range(24):
    x, z = pol(R0, k * 15 + 7)
    if abs(x - CX) <= 3 and z > CZ: continue
    for y in (4 + (k % 4) * 3, 5 + (k % 4) * 3):
        s(x, y, z, (SCR if x < CX else AZ) if not VAR else ORE)
for (k, c) in enumerate(("white", "white", "light_gray", "light_gray", "black", "gray", "cyan", "yellow")):
    x, z = pol(17, k * 45 + 20); s(x, 2, z, c + "_concrete")
finish(E, OUT); print("saved", OUT)
