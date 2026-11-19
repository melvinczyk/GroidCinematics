"""Toxic Caves / flow_boss: THE REACTOR HALL (71 x 28 x 71, gate in the south).
A cooling hall round a reactor vessel: the vessel (cinder shell, a core of uranium blocks and rods) stands in a moat of acid with four plate bridges, the fighting floor a
broad ring round the moat; four cooling tanks stand in the corners as cover; a perimeter gallery at y=9 on rusted columns with a wider control deck on the north (console,
lamps), reached by stairs from the south-west and south-east; a scrap truss roof; the north-west has been a crater since the accident (rock rim, a glowing pool of waste).
Light only from the core, acid and uranium."""
import math, sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from toxic_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("toxic", "flow_boss")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
SX, SY, SZ = E.R.sx, E.R.sy, E.R.sz
f(0, 0, 0, SX - 1, SY - 1, SZ - 1, W)
f(0, 1, 0, SX - 1, 1, SZ - 1, R)
CX, CZ = 35, 33
air(4, 2, 4, 66, 24, 62)
gz = SZ - 1
air(34, 2, gz, 36, 5, gz); air(33, 2, 63, 37, 6, gz - 1)
f(33, 1, 63, 37, 1, gz, R); f(34, 1, gz, 36, 1, gz, R)
for z in range(62, gz): air(33, 2, z, 37, 6, z)
s(33, 6, gz - 1, BST + "[facing=east,half=top]"); s(37, 6, gz - 1, BST + "[facing=west,half=top]"); f(33, 7, gz - 1, 37, 7, gz - 1, CH)
put_jigsaws(E, jig)
# ---- the reactor vessel, its moat and four plate bridges
for x in range(CX - 11, CX + 12):
    for z in range(CZ - 11, CZ + 12):
        r = math.hypot(x - CX, z - CZ)
        if 7.0 <= r <= 10.4:
            f(x, 0, z, x, 0, z, ACIDR); s(x, 1, z, ACID)
        if r <= 6.4:
            f(x, 2, z, x, 15, z, CIN) if r >= 4.6 else f(x, 2, z, x, 15, z, URB if (x + z) % 3 else ACIDR)
            if r <= 4.6: f(x, 16, z, x, 16, z, CH)
        if r <= 6.4 and r >= 5.0: f(x, 16, z, x, 17, z, CH if (x + z) % 4 else CIN)
for (dx, dz) in ((1, 0), (-1, 0), (0, 1), (0, -1)):
    for i in range(7, 11):
        for w in (-1, 0, 1):
            x, z = CX + dx * i + (w if dz else 0), CZ + dz * i + (w if dx else 0)
            s(x, 1, z, SC)
for (dx, dz) in ((1, 0), (-1, 0), (0, 1), (0, -1)):            # the vessel's four doors and its rods
    xx, zz = CX + dx * 6, CZ + dz * 6
    air(xx, 2, zz, xx, 4, zz) if False else None
for k in range(8):
    x = CX + int(round(5.6 * math.cos(math.radians(k * 45)))); z = CZ + int(round(5.6 * math.sin(math.radians(k * 45))))
    f(x, 4, z, x, 12, z, ROD + "[axis=y]")
s(CX, 18, CZ, RS); s(CX, 19, CZ, RS); f(CX, 20, CZ, CX, 24, CZ, "iron_bars")
# ---- cooling tanks in the corners: cover
for (cx, cz) in ((14, 14), (56, 14), (14, 52), (56, 52)):
    for x in range(cx - 4, cx + 5):
        for z in range(cz - 4, cz + 5):
            r = math.hypot(x - cx, z - cz)
            if r <= 4.2:
                f(x, 2, z, x, 9, z, CIN) if r >= 3.0 else f(x, 2, z, x, 6, z, ACID)
                if r < 3.0: s(x, 2, z, ACIDR)
            if r <= 4.2 and r >= 3.0: s(x, 10, z, RSP)
    for k in range(4):
        x = cx + int(round(4.4 * math.cos(math.radians(k * 90 + 45)))); z = cz + int(round(4.4 * math.sin(math.radians(k * 90 + 45))))
        f(x, 2, z, x, 10, z, CH)
# ---- the perimeter gallery at y=9 (foot 10): floor four wide, columns, rail, a wider control deck on the north
def gal(x1, z1, x2, z2): f(x1, 9, z1, x2, 9, z2, SC)
gal(4, 4, 66, 7); gal(4, 59, 66, 62) if False else None
gal(4, 4, 7, 62); gal(63, 4, 66, 62); gal(4, 59, 31, 62); gal(39, 59, 66, 62)
gal(4, 4, 66, 11)
for x in range(8, 66, 8):
    for z in (12, 58): f(x, 2, z, x, 8, z, CH if x % 16 else RS) if z == 58 and (x < 30 or x > 40) or z == 12 else None
for z in range(16, 58, 8):
    for x in (8, 62): f(x, 2, z, x, 8, z, CH if z % 16 else RS)
f(8, 10, 12, 62, 10, 12, "iron_bars")
f(8, 10, 12, 8, 10, 58, "iron_bars"); f(62, 10, 12, 62, 10, 58, "iron_bars"); f(8, 10, 58, 30, 10, 58, "iron_bars"); f(40, 10, 58, 62, 10, 58, "iron_bars")
for x in range(14, 58, 6): s(x, 10, 12, "air") if x in (32, 38) else None
for x in (20, 26, 44, 50): s(x, 10, 5, "lectern[facing=south,has_book=false]"); s(x, 10, 7, "redstone_lamp[lit=%s]" % ("true" if x in (26, 44) else "false"))
for x in (22, 46): f(x, 10, 5, x, 10, 5, "redstone_lamp[lit=true]") if False else None
# stairs, south-west and south-east, climbing north along the west and east walls, landing at the gallery's long sides
for (xs, face) in ((6, "north"), (63, "north")):
    air(xs, 9, 49, xs + 1, 13, 59) if False else None
    for i in range(8):
        z = 58 - i
        for x in (xs, xs + 1):
            s(x, 2 + i, z, ST + "[facing=north,half=bottom]")
            if i: f(x, 2, z, x, 1 + i, z, R)
    for x in (xs, xs + 1):
        for z in range(51, 60): s(x, 9, z, "air"); s(x, 10, z, "air")
# ---- roof trusses and hanging rods
for z in range(8, 62, 8):
    f(5, 24, z, 65, 24, z, RS if z % 16 else CH)
for x in range(12, 60, 12):
    f(x, 24, 5, x, 24, 61, RS)
for (x, z) in ((20, 20), (50, 20), (20, 46), (50, 46), (35, 12), (35, 54)):
    f(x, 21, z, x, 24, z, "chain[axis=y]"); f(x, 19, z, x, 20, z, ROD + "[axis=y]")
# ---- the crater, north-west: rock rim, a glowing pool of waste
for x in range(8, 32):
    for z in range(13, 32):
        r = math.hypot(x - 19, z - 22)
        if 7.0 <= r <= 9.6:
            h = 2 + int((9.6 - r) / 0.9) + ((x * 3 + z) % 2)
            for y in range(2, 2 + h): s(x, y, z, ORE if (x * 7 + y + z) % 17 == 0 else R)
        elif r < 7.0:
            s(x, 1, z, WASTE) if r < 5.5 else None
for (x, z) in ((19, 22), (18, 23), (20, 21)): s(x, 1, z, URB)
for (x, z) in ((14, 18), (25, 26), (13, 27)): s(x, 3, z, DRUM + "[facing=up]")
# ---- markers on the fighting ring
for (k, c) in enumerate(("white", "white", "light_gray", "light_gray", "black", "gray", "cyan", "yellow")):
    x = CX + int(round(17 * math.cos(math.radians(k * 45 + 20)))); z = CZ + int(round(17 * math.sin(math.radians(k * 45 + 20))))
    s(x, 2, z, c + "_concrete")
finish(E, OUT)
print("saved", OUT)
