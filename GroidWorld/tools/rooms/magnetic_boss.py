"""Magnetic Caves / flow_boss: THE COIL WORKS (71 x 28 x 71, gate in the south).
A hall built round one great coil: a tower of neodymium (scarlet to the west of its middle band, azure to the east) wound with rings of energized galena and capped with tesla bulbs,
standing on a round plinth in a ring of floor; four pylons on the floor and a gallery along each of the west (scarlet) and east (azure) walls at y=9, a stair at each south end;
boulders held in the air by plates in the roof; the cave floor heaved in the north-west and north-east."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from magnetic_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("magnetic", "flow_boss")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
SX, SY, SZ = E.R.sx, E.R.sy, E.R.sz
f(0, 0, 0, SX - 1, SY - 1, SZ - 1, W); f(0, 1, 0, SX - 1, 1, SZ - 1, R)
CX, CZ = SX // 2, 33
air(4, 2, 4, 66, 24, 62)
gz = SZ - 1
air(CX - 1, 2, gz, CX + 1, 5, gz)
for z in range(62, gz): air(CX - 2, 2, z, CX + 2, 6, z)
s(CX - 2, 6, gz - 1, BST + "[facing=east,half=top]"); s(CX + 2, 6, gz - 1, BST + "[facing=west,half=top]"); f(CX - 2, 7, gz - 1, CX + 2, 7, gz - 1, PG)
f(CX - 2, 1, 62, CX + 2, 1, gz, R)
put_jigsaws(E, jig)
# the coil: a round plinth, a tower in four bands, rings, a head
for x in range(CX - 8, CX + 9):
    for z in range(CZ - 8, CZ + 9):
        r = math.hypot(x - CX, z - CZ)
        if r <= 7.4: s(x, 2, z, PG)
        if r <= 6.4 and 5.0 <= r: s(x, 3, z, NEU if (x + z) % 2 else SC)
for x in range(CX - 4, CX + 5):
    for z in range(CZ - 4, CZ + 5):
        r = math.hypot(x - CX, z - CZ)
        if r <= 3.8:
            for y in range(3, 20):
                west = x < CX
                band = (y - 3) // 4
                mat = (NS if west else NA) if band % 2 == 0 else CH
                if abs(x - CX) <= 0 and band % 2 == 0: mat = NEU
                s(x, y, z, mat)
for y in (6, 10, 14, 18):
    for x in range(CX - 6, CX + 7):
        for z in range(CZ - 6, CZ + 7):
            r = math.hypot(x - CX, z - CZ)
            if 4.4 <= r <= 5.4: s(x, y, z, SCR if x < CX else AZ)
f(CX, 20, CZ, CX, 21, CZ, CH); s(CX, 22, CZ, TESLA)
# pylons and boulders in the roof field
for (x, z, n_) in ((12, 12, True), (12, 54, True), (58, 12, False), (58, 54, False)):
    pole(E, x, z, 2, 12, n_); s(x, 13, z, TESLA)
for (bx, by, bz, r, sd, n_) in ((20, 14, 30, 3, 1, True), (50, 15, 36, 3, 2, False), (30, 17, 52, 3, 3, True), (42, 16, 14, 3, 4, False)):
    boulder(E, bx, by, bz, r, sd)
    f(bx - 2, 23, bz - 2, bx + 2, 24, bz + 2, NS if n_ else NA); f(bx, 20, bz, bx, 22, bz, SCR if n_ else AZ)
# galleries on the west and east walls at y=9 (foot 10), rails, stairs from the south
for (x1, x2, xs, n_) in ((4, 8, 5, True), (62, 66, 63, False)):
    f(x1, 9, 12, x2, 9, 56, SC); f(x2 if n_ else x1, 10, 12, x2 if n_ else x1, 10, 56, "iron_bars")
    for z in range(16, 56, 8): f(x2 if n_ else x1, 2, z, x2 if n_ else x1, 8, z, CH)
    for i in range(8):
        z = 58 - i
        for x in (xs, xs + 1):
            s(x, 2 + i, z, ST + "[facing=north,half=bottom]")
            if i: f(x, 2, z, x, 1 + i, z, R)
    for x in (xs, xs + 1):
        for z in range(51, 59): s(x, 9, z, "air") if z > 50 and z < 57 else None
    f(xs, 9, 12, xs + 1, 9, 50, SC)
# the cave floor heaved in the north-west and north-east
for (cx, cz, rr, h) in ((14, 14, 6, 4), (56, 16, 6, 4), (12, 44, 4, 3)):
    for x in range(cx - rr, cx + rr + 1):
        for z in range(cz - rr, cz + rr + 1):
            d = math.hypot(x - cx, z - cz) / rr
            if d <= 1 and g(x, 2, z) == "air" and g(x, 3, z) == "air" and not (x < 9 and 12 <= z <= 56) and not (x > 61 and 12 <= z <= 56):
                for y in range(2, 2 + int(h * (1 - d)) + 1): s(x, y, z, ORE if (x * 5 + y * 3 + z) % 17 == 0 else R)
for (k, c) in enumerate(("white", "white", "light_gray", "light_gray", "black", "gray", "cyan", "yellow")):
    x = CX + int(round(15 * math.cos(math.radians(k * 45 + 20)))); z = CZ + int(round(15 * math.sin(math.radians(k * 45 + 20))))
    s(x, 2, z, c + "_concrete")
finish(E, OUT); print("saved", OUT)
