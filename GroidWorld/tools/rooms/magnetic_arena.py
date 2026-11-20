"""Magnetic / boss_arena (+ _b with the flag `b`): THE POLE (77 x 32 x 77, gate S on x = 38). The boss room of the set.
A round cavern (radius 37) under a galena dome with the works' two great poles standing in it: the scarlet pole on the west and the azure pole on the east, each a fluted galena
cylinder round a neodymium core, ringed with energized galena, as tall as the dome. Between them the field lines are inlaid in the floor (curved arcs from pole to pole). Above the
middle the field holds a great rock off the floor (a lump of galena and ore, a column of energized galena from the dome to it); eight wall bays alternate breaker banks, plate and raw cave.
_b, THE POLE AFTER THE ROCK FELL: the field failed. The rock lies in the middle as a heap of galena and ore with its crater in the dome above, the scarlet pole snapped half way
(a ragged stump, its upper drums rolled across the floor to the south-west), the floor cracked, spires fallen. Same box and gate.
Template: git show 07d331048:GroidWorld/.../magnetic/delve/boss_arena.nbt. Run from GroidWorld/: python tools/rooms/magnetic_arena.py <template> <out> [b]"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from magnetic_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]; B = len(sys.argv) > 3 and sys.argv[3] == "b"
s, f, g = E.s, E.fill, E.g
N = 77; CX = CZ = 38; RR = 37
top = lambda r: 16 + int(13 * math.sqrt(max(0.0, 1 - (r / (RR + 0.5)) ** 2)))
f(0, 0, 0, 76, 31, 76, W); f(0, 1, 0, 76, 1, 76, R)
round_hall(E, CX, CZ, RR, top, floor=R, roof=R)
gate(E, "s", 38, N)
# --- floor: plate runner from the gate to the middle, patches of packed galena, the field lines between the poles
f(37, 1, 40, 39, 1, 75, SC)
for (cx, cz, rx, rz) in ((16, 22, 6, 4), (60, 20, 5, 5), (14, 56, 5, 5), (62, 56, 5, 4), (38, 10, 6, 3), (38, 66, 4, 3)):
    for x in range(cx - rx, cx + rx + 1):
        for z in range(cz - rz, cz + rz + 1):
            if ((x - cx) / rx) ** 2 + ((z - cz) / rz) ** 2 <= 1 and g(x, 1, z) == R: s(x, 1, z, PG)
for m in (-13, -8, -4, 0, 4, 8, 13):
    for x in range(26, 51):
        t = (x - 38) / 12.0
        z = int(round(38 + m * (1 - t * t)))
        if abs(t) <= 1.0 and g(x, 1, z) in (R, PG): s(x, 1, z, NEU)
for (x, z) in ((38, 60), (37, 52), (39, 47), (30, 30), (47, 28), (31, 49), (48, 50)): s(x, 1, z, SM)
# --- the poles: fluted cylinders r<=3.2, neodymium core, energized rings
def pole(cx, cz, scarlet, ytop):
    for x in range(cx - 4, cx + 5):
        for z in range(cz - 4, cz + 5):
            r = math.hypot(x - cx, z - cz)
            if r <= 3.3:
                for y in range(2, ytop + 1):
                    if r <= 1.6: s(x, y, z, (NS if scarlet else NA) if y % 4 else (SCR if scarlet else AZ))
                    else: s(x, y, z, pil(3))
                if r > 1.6 and r >= 2.4:
                    for y in (7, 12, 17, 22):
                        if y <= ytop: s(x, y, z, SCR if scarlet else AZ)
            if 3.3 < r <= 4.4: s(x, 2, z, SC)
POLEY = top(16) - 1
pole(22, 38, True, 14 if B else POLEY)
pole(54, 38, False, POLEY)
# --- the rock held above the middle (a), or fallen as a heap (b)
if not B:
    for x in range(31, 46):
        for y in range(16, 30):
            for z in range(31, 46):
                d = math.sqrt((x - 38) ** 2 + 1.2 * (y - 22) ** 2 + (z - 38) ** 2) + (((x * 7 + y * 3 + z * 5) % 3) * 0.4)
                if d <= 5.5 and g(x, y, z) == "air": s(x, y, z, R if (x + y + z) % 8 else ORE)
    for y in range(top(0) - 1, 26, -1): s(38, y, 38, NEU if y % 2 else SCR)
    f(37, top(0), 37, 39, top(0), 39, NS) if False else None
    for dx in (-1, 0, 1):
        for dz in (-1, 0, 1): s(38 + dx, top(0) - 1, 38 + dz, NS if dx < 0 else NA) if (dx, dz) != (0, 0) else None
else:
    # the heap in the middle: hand-drawn height by rings, ore and plate through it
    H = {0: 7, 1: 7, 2: 6, 3: 6, 4: 5, 5: 4, 6: 3, 7: 2, 8: 2, 9: 1}
    for x in range(26, 51):
        for z in range(26, 51):
            r = math.hypot(x - 38, z - 38) + ((x * 5 + z * 3) % 3) * 0.5 - 0.5
            h = H.get(int(r), 0)
            for y in range(2, 2 + h):
                if g(x, y, z) == "air": s(x, y, z, R if (x * 3 + y + z) % 7 else ORE)
    for (x, y, z) in ((38, 8, 38), (36, 6, 39), (40, 5, 37), (35, 4, 34), (42, 4, 41)): s(x, y, z, ORE)
    # the crater above: a hollow in the dome over the middle
    for x in range(31, 46):
        for z in range(31, 46):
            r = math.hypot(x - 38, z - 38)
            if r <= 6.3:
                for y in range(top(r), top(r) + 3 - int(r > 4.5)):
                    if y <= 30: s(x, y, z, "air")
    # the snapped pole: a ragged top (stairs and slabs), its drums rolled to the south-west
    for dx, dz in ((-3, 0), (3, 1), (0, -3), (-2, 2), (2, -2)):
        s(22 + dx, 14, 38 + dz, "air"); s(22 + dx, 15, 38 + dz, "air")
    for dx, dz in ((-3, 1), (2, 3), (3, -1)):
        s(22 + dx, 13, 38 + dz, GSL + "[type=top]") if False else None
    for (dx, dz, ax) in ((-12, 14, "x"), (-8, 17, "z"), (-4, 15, "x")):
        for k in range(3):
            for ex in range(-1, 2):
                for ez in range(-1, 2):
                    x, z = 22 + dx + (k if ax == "x" else 0) + ex, 38 + dz + (k if ax == "z" else 0) + ez
                    if abs(ex) + abs(ez) <= 1 and g(x, 2, z) in ("air",) and g(x, 1, z) not in ("air",): s(x, 2, z, pil(3, ax))
    # cracked floor (hand cells) and fallen spires
    for (x, z) in ((30, 34), (31, 35), (32, 36), (45, 40), (46, 41), (44, 44), (34, 46), (35, 47), (40, 30), (41, 29)): s(x, 1, z, SM)
    for (x, z) in ((30, 28), (47, 30), (28, 47), (50, 48)): s(x, 2, z, spire(3, False)); s(x, 3, z, spire(0, False))
# --- footing ring and cornice
panel(E, CX, CZ, RR, 270, 160, 2, 3, W)
panel(E, CX, CZ, RR, 270, 160, 4, 4, None, lambda x, y, z, fc: BST + "[facing=%s,half=bottom]" % fc)
# --- eight wall bays and posts
for k in range(8):
    deg = 45 * k
    if deg == 90: continue
    kind = k % 4
    west = math.cos(math.radians(deg)) < -0.1
    if kind == 0: panel(E, CX, CZ, RR, deg, 9, 2, 10, None, lambda x, y, z, fc: (RSC if y <= 3 else SC))
    elif kind == 1:
        panel(E, CX, CZ, RR, deg, 8, 4, 8, IRONB); panel(E, CX, CZ, RR + 0.6, deg, 8, 4, 8, SCR if west else AZ)
    elif kind == 2: panel(E, CX, CZ, RR, deg, 8, 3, 9, SC)
    else:
        panel(E, CX, CZ, RR, deg, 9, 3, 11, R)
        for (y, d) in ((5, -4), (9, 2), (6, 5)):
            px, pz = polar(CX, CZ, RR + 0.6, deg + d); s(px, y, pz, ORE)
        for d in (-6, 0, 6):
            px, pz = polar(CX, CZ, RR - 1.0, deg + d); drip(E, px, pz, 11, 2)
for k in (0, 4):
    deg = 45 * k
    panel(E, CX, CZ, RR, deg, 14, 9, 9, RED if math.cos(math.radians(deg)) < 0 else BLUE)
# posts on r=31: galena pillars to the dome, an energized ring each
for k in range(12):
    ang = 15 + 30 * k
    if abs((ang - 90 + 180) % 360 - 180) < 20: continue
    px, pz = polar(CX, CZ, 31, ang); t = top(31)
    fat(E, px, pz, 2, t - 1, 2, px < CX, stripe=(3, 7, 12))
# cover: scrap heaps at r=24 by hand (b leaves fewer)
for (ang, h) in ((20, 3), (160, 3), (200, 2), (340, 2), (250, 2), (290, 3)):
    px, pz = polar(CX, CZ, 25, ang)
    for dx in range(-2, 3):
        for dz in range(-2, 3):
            d = math.hypot(dx, dz)
            if d <= 2.3 and g(px + dx, 2, pz + dz) == "air":
                for y in range(2, 2 + max(1, int(h * (1 - d / 2.6)))): s(px + dx, y, pz + dz, RSC if (dx + dz + y) % 3 else RSM)
# roof spires and lamps
for (ang, r, n) in ((30, 10, 2), (100, 18, 3), (170, 12, 2), (240, 22, 3), (300, 14, 2), (20, 28, 2), (200, 30, 3), (130, 33, 2), (330, 26, 2), (60, 20, 1), (270, 30, 1)):
    x, z = polar(CX, CZ, r, ang); t = top(r) - 1
    if g(x, t + 1, z) != "air": drip(E, x, z, t, n)
# rubble humps round the wall, crates and barrels, magnets on activators (the arena is bigger, so more of them)
for ang in range(0, 360, 14):
    if abs((ang - 90 + 180) % 360 - 180) < 12: continue
    px, pz = polar(CX, CZ, RR - 1, ang)
    rubble(E, [(px, pz, 1 + (ang * 7) % 3)])
for (ang, r) in ((50, 28), (130, 27), (230, 28), (310, 27), (180, 33), (0, 33), (20, 14), (160, 14), (200, 14), (340, 14)):
    px, pz = polar(CX, CZ, r, ang)
    if r > 20: stack(E, px, pz, 3, 2, 2, SC if ang % 120 else RSC); barrels(E, [(px - 1, 2, pz), (px - 1, 2, pz + 1)], True)
    else: mag(E, px, 2, pz, px < CX, "up")
# outcrops of cave rock breaking the floor, watch posts on scaffold, standing spires, the plinth rings round the poles
for k, (ang, r) in enumerate(((20, 31), (60, 32), (115, 31), (150, 32), (205, 31), (245, 32), (295, 31), (335, 32), (30, 17), (330, 17), (150, 17), (210, 17), (90, 24), (270, 25))):
    if B and k in (12, 13): continue
    px, pz = polar(CX, CZ, r, ang); outcrop(E, px, pz, k)
for (ang, r) in ((90 + 38, 33), (90 - 38, 33), (270, 34)):
    px, pz = polar(CX, CZ, r, ang); watchpost(E, px, pz, 9)
for (ang, r) in ((70, 10), (110, 12), (250, 11), (290, 12)):
    px, pz = polar(CX, CZ, r, ang)
    s(px, 2, pz, spire(3)); s(px, 3, pz, spire(0))
ring_step(E, 22, 38, 4.4, 6.4); ring_step(E, 54, 38, 4.4, 6.4)
markers(E, [(24, 2, 24, "white"), (52, 2, 24, "white"), (24, 2, 54, "light_gray"), (52, 2, 54, "light_gray"), (38, 2, 18, "black"), (38, 2, 58, "gray"), (13, 2, 38, "cyan"), (63, 2, 38, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
