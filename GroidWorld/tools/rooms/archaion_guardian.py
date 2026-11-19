"""Archaion / flow_guardian: THE SILENT VAULT (45 x 17 x 45, one gate in the south).
A vault with a raised round floor: a great seal inlaid in it (reinforced rings round a sculk catalyst), eight reinforced columns joined by a beam ring with lanterns, a shrine apse in the
north with a reinforced coffin under a catalyst crown and two braziers, side galleries at y=7 over low arches (a stair each from the south), the west wall broken in and grown with
sculk, a rubble heap in the south-west."""
import math, sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from archaion_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("archaion", "flow_guardian")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 44, 16, 44, W); f(0, 1, 0, 44, 1, 44, T)
C = 22
for x in range(2, 43):
    dx = abs(x - C)
    top = 15 if dx <= 3 else 14 if dx <= 6 else 13 if dx <= 9 else 11
    air(x, 2, 2, x, top, 42)
gate(E, "s", 22, 45); put_jigsaws(E, jig)
for x in range(C - 14, C + 15):
    for z in range(C - 14 + 0, C + 15):
        r = math.hypot(x - C, z - 22)
        if r <= 12.5: s(x, 2, z, T)
        elif r <= 13.6: s(x, 2, z, TSL + "[type=bottom]")
for x in range(C - 14, C + 15):
    for z in range(8, 37):
        r = math.hypot(x - C, z - 22)
        if r <= 12.5 and ((6.0 <= r <= 6.9) or (10.0 <= r <= 10.9) or r <= 1.5 or x == C or z == 22): s(x, 2, z, RB if r > 3 else PD)
s(C, 3, 22, CAT)
for k in range(8):
    x = C + int(round(11.7 * math.cos(math.radians(k * 45 + 22)))); z = 22 + int(round(11.7 * math.sin(math.radians(k * 45 + 22))))
    column(E, x, z, 3, 12)
for k in range(8):
    a1 = math.radians(k * 45 + 22); a2 = math.radians(k * 45 + 67)
    for t in range(0, 11):
        x = C + int(round(11.7 * math.cos(a1 + (a2 - a1) * t / 10))); z = 22 + int(round(11.7 * math.sin(a1 + (a2 - a1) * t / 10)))
        if g(x, 12, z) == "air": s(x, 12, z, PD)
for k in range(8):
    x = C + int(round(11.7 * math.cos(math.radians(k * 45 + 45)))); z = 22 + int(round(11.7 * math.sin(math.radians(k * 45 + 45))))
    if g(x, 12, z) == "polished_deepslate": hang(E, x, z, 11, 2)
f(17, 2, 2, 27, 3, 6, T); f(19, 4, 2, 25, 4, 3, PD)
f(20, 4, 3, 24, 4, 5, RB); s(22, 5, 4, "bone_block[axis=z]")
for x in (18, 26): column(E, x, 3, 4, 11)
for x in (19, 25): s(x, 4, 6, CH); s(x, 5, 6, FIRE)
f(21, 10, 2, 23, 10, 2, RB); s(22, 9, 2, CAT)
for (xa, xb, xs, sx_) in ((2, 8, 4, 1), (36, 42, 39, -1)):
    f(xa, 7, 12, xb, 7, 34, T)
    xi = xb if sx_ > 0 else xa
    f(xi, 8, 12, xi, 8, 34, "iron_bars")
    for z in range(14, 34, 6): column(E, xi, z, 2, 6)
    for i in range(6):
        z = 40 - i
        for x in (xs, xs + sx_):
            s(x, 2 + i, z, TST + "[facing=north,half=bottom]")
            if i: f(x, 2, z, x, 1 + i, z, COB)
    for x in (xs, xs + sx_):
        for z in range(36, 41): s(x, 7, z, "air")
        s(x, 7, 35, TST + "[facing=north,half=bottom]")
        for z in range(35, 41): s(x, 8, z, "air")
for (x, z) in ((6, 16), (6, 28), (38, 16), (38, 28)): hang(E, x, z, 6, 2)
heap(E, 6, 41, 3, 3)
for (cx, cz, rx, rz) in ((22, 22, 9, 9), (8, 38, 5, 3), (36, 38, 4, 3)): crack(E, cx, cz, rx, rz)
sculk_patch(E, 22, 22, 3, 3); sculk_patch(E, 10, 36, 4, 3); sculk_patch(E, 36, 6, 4, 3); sculk_patch(E, 22, 10, 3, 2)
for y in range(3, 7):
    for z in range(20, 26):
        if (y + z) % 2 == 0 and (2, y, z) in E.R.b and g(2, y, z) == "air": s(2, y, z, SK)
markers(E, [(15, 3, 15, "white"), (29, 3, 15, "white"), (15, 3, 29, "light_gray"), (29, 3, 29, "light_gray"), (22, 3, 14, "black"), (22, 3, 30, "gray"), (14, 3, 22, "cyan"), (30, 3, 22, "yellow")])
finish(E, OUT); print("saved", OUT)
