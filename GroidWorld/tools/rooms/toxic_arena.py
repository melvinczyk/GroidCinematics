"""Toxic Caves / boss_arena (and boss_arena_b, after the bomb): THE SILO (77 x 34 x 77, gate in the south).
A missile silo: a round shaft with a raised pad at its middle holding the bomb on a cinder plinth, the fighting floor round it, an acid moat with four plate bridges,
the outer ring road with rock columns and drums; a gantry ring at y=12 round the shaft reached by two stairs, a crane bridge across the shaft at the same height; the
silo doors overhead (a ring of plates with four lit seams). Variant 1: the bomb is gone and its pad is a crater of waste; the crane bridge has fallen across the floor,
the gantry ring is broken in places, the lights are out except the uranium."""
import math, sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from toxic_kit import *
OUT = sys.argv[1]; VAR = int(sys.argv[2]) if len(sys.argv) > 2 else 0
E, jig, SRC = start("toxic", "boss_arena_b" if VAR else "boss_arena")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
SX, SY, SZ = E.R.sx, E.R.sy, E.R.sz
R0 = 35; CX = SX // 2; CZ = SZ - 1 - R0 - 3
TOP = SY - 3
f(0, 0, 0, SX - 1, SY - 1, SZ - 1, W)
f(0, 1, 0, SX - 1, 1, SZ - 1, R)
for x in range(SX):
    for z in range(SZ):
        if math.hypot(x - CX, z - CZ) <= R0: air(x, 2, z, x, TOP, z)
gz = SZ - 1
air(CX - 1, 2, gz, CX + 1, 5, gz)
for z in range(CZ + R0 - 3, gz): air(CX - 2, 2, z, CX + 2, 6, z)
s(CX - 2, 6, gz - 1, BST + "[facing=east,half=top]"); s(CX + 2, 6, gz - 1, BST + "[facing=west,half=top]"); f(CX - 2, 7, gz - 1, CX + 2, 7, gz - 1, CH)
put_jigsaws(E, jig)
def pol(r, d): return (CX + int(round(r * math.cos(math.radians(d)))), CZ + int(round(r * math.sin(math.radians(d)))))
# ---- moat of acid (r 22..25), four plate bridges, the pad inside it
for x in range(CX - 27, CX + 28):
    for z in range(CZ - 27, CZ + 28):
        r = math.hypot(x - CX, z - CZ)
        if 22.0 <= r <= 25.0:
            f(x, 0, z, x, 0, z, ACIDR); s(x, 1, z, ACID)
            if abs(x - CX) <= 1 or abs(z - CZ) <= 1: s(x, 1, z, SC)
        if r <= 14: s(x, 2, z, R if (x * 7 + z * 3) % 11 else CIN)
        elif r <= 15: s(x, 2, z, SL + "[type=bottom]")
        if 9.6 <= r <= 10.5: s(x, 1, z, "stone_bricks") if False else s(x, 1, z, SC)
# ---- the bomb on its plinth, with a ring of uranium lamps
f(CX - 3, 2, CZ - 3, CX + 3, 3, CZ + 3, CIN)
if not VAR:
    s(CX, 4, CZ, A + "nuclear_bomb[facing=north]") if False else None
    f(CX - 1, 4, CZ - 1, CX + 1, 8, CZ + 1, URB) if False else None
    f(CX - 2, 4, CZ - 2, CX + 2, 5, CZ + 2, CIN)
    f(CX - 1, 6, CZ - 1, CX + 1, 10, CZ + 1, RS); f(CX, 11, CZ, CX, 12, CZ, RS); s(CX, 13, CZ, "lightning_rod[facing=up]")
    for (dx, dz) in ((2, 2), (-2, 2), (2, -2), (-2, -2)): f(CX + dx, 6, CZ + dz, CX + dx, 6, CZ + dz, ROD + "[axis=y]")
    for (dx, dz) in ((0, 2), (0, -2), (2, 0), (-2, 0)): s(CX + dx, 6, CZ + dz, "iron_bars")
else:
    for x in range(CX - 6, CX + 7):
        for z in range(CZ - 6, CZ + 7):
            r = math.hypot(x - CX, z - CZ)
            if r <= 4.5: s(x, 2, z, WASTE if r <= 3 else ACIDR); s(x, 3, z, ACID) if r <= 2.5 else None
            elif r <= 6.2: s(x, 3, z, R if (x + z) % 3 else ORE)
    s(CX, 2, CZ, URB)
# ---- the outer ring road: rock columns with collars, drums, uranium lamps on the wall
for k in range(12):
    x, z = pol(29, k * 30 + 15)
    if abs(x - CX) <= 3 and z > CZ: continue
    f(x, 2, z, x, 11, z, CH); s(x, 6, z, RS); s(x, 11, z, A + "radrock_chiseled")
for k in range(8):
    x, z = pol(32, k * 45 + 22)
    if abs(x - CX) <= 4 and z > CZ: continue
    s(x, 2, z, DRUM + "[facing=up]");
    if k % 2: s(x, 3, z, DRUM + "[facing=up]")
# ---- the gantry ring at y=11 (foot 12), a rail on its inner edge, two stairs, the crane bridge across the shaft
for x in range(CX - 36, CX + 37):
    for z in range(CZ - 36, CZ + 37):
        r = math.hypot(x - CX, z - CZ)
        if 30.5 <= r <= 34.5:
            if z > CZ + 6: continue
            if VAR and (x - CX) < -8 and (z - CZ) < -3 and ((x * 3 + z) % 4 == 0 or r < 31.5 and (x + z) % 3 == 0): continue
            s(x, 11, z, SC if (x + z) % 7 else RSP)
        if 30.5 <= r <= 31.5 and z <= CZ + 6:
            if VAR and (x - CX) < -8 and (z - CZ) < -3 and (x % 2): continue
            s(x, 12, z, "iron_bars")
for k in range(10):
    x, z = pol(31.5, 180 + k * 18 + 9)
    f(x, 2, z, x, 10, z, CH)
for (sx_, ) in ((-1,), (1,)):
    xs = CX + sx_ * 32
    for i in range(10):
        z = CZ + 13 - i
        for x in (xs, xs + (1 if sx_ > 0 else -1)):
            s(x, 2 + i, z, ST + "[facing=north,half=bottom]")
            if i: f(x, 2, z, x, 1 + i, z, R)
    for x in (xs, xs + (1 if sx_ > 0 else -1)):
        for z in range(CZ + 4, CZ + 14): s(x, 11, z, "air"); s(x, 12, z, "air")
        for z in range(CZ + 4, CZ + 7): s(x, 11, z, "air")
        s(x, 11, CZ + 3, SC)
# the crane bridge along z = CZ - 2, three wide
if not VAR:
    f(CX - 33, 11, CZ - 3, CX + 33, 11, CZ - 1, SC)
    for z in (CZ - 3, CZ - 1): f(CX - 33, 12, z, CX + 33, 12, z, "iron_bars")
    for x in (CX - 20, CX + 20): f(x, 2, CZ - 2, x, 10, CZ - 2, CH)
else:
    for x in range(CX - 33, CX - 10): f(x, 11, CZ - 3, x, 11, CZ - 1, SC) if x < CX - 22 else None
    for i in range(0, 22):
        x = CX + 6 + i; z = CZ + 16 + (i // 4)
        for dz in (-1, 0, 1): s(x, 2 + (1 if i % 5 == 0 else 0), z + dz, SC if (i + dz) % 4 else RSP)
        s(x, 3, z, "iron_bars") if i % 3 == 0 else None
# ---- the silo doors overhead: a ring of plates round an eye, four lit seams
for x in range(CX - 36, CX + 37):
    for z in range(CZ - 36, CZ + 37):
        r = math.hypot(x - CX, z - CZ)
        if r <= R0 and 9.0 <= r <= 13.0 and (abs(x - CX) <= 1 or abs(z - CZ) <= 1 or abs(abs(x - CX) - abs(z - CZ)) <= 1):
            s(x, TOP, z, ROD + "[axis=y]" if (not VAR and (x + z) % 3 == 0) else RS)
        elif r <= 9.0: s(x, TOP, z, RSP)
for k in range(8):
    x, z = pol(17, k * 45 + 22)
    f(x, TOP - 3, z, x, TOP, z, "chain[axis=y]"); f(x, TOP - 5, z, x, TOP - 4, z, ROD + "[axis=y]")
# ---- seams of ore in the wall; markers on the fighting floor
for (k, y) in ((3, 4), (7, 6), (11, 5), (14, 8), (19, 4), (23, 7)):
    x, z = pol(R0, k * 15 + 7)
    if abs(x - CX) > 3 or z < CZ: s(x, y, z, ORE)
for (k, c) in enumerate(("white", "white", "light_gray", "light_gray", "black", "gray", "cyan", "yellow")):
    x, z = pol(19, k * 45 + 20)
    s(x, 2, z, c + "_concrete")
finish(E, OUT)
print("saved", OUT)
