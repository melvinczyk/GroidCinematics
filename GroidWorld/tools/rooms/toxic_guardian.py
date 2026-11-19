"""Toxic Caves / flow_guardian: THE FURNACE HALL (45 x 17 x 45, one gate in the south).
The hall of the plant's furnace: a tall furnace stack of uranium blocks and rods on a cinder plinth in the middle, a ring road round it, a mezzanine ring at y=8 on rusted
columns reached by two stairs from the south, four cooling tanks of acid in cinder cisterns at the corners of the ring road, pipes of bars from the stack to the
walls, a sealed hatch in the north wall with a siren above it; the roof is open over the stack (a shaft of rusted plate), and a fall of rock has buried the
north-east. Light only from the furnace, acid and uranium."""
import math, sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from toxic_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("toxic", "flow_guardian")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 44, 16, 44, W)
f(0, 1, 0, 44, 1, 44, R)
air(2, 2, 2, 42, 15, 42)
gate(E, "s", 22, 45)
put_jigsaws(E, jig)
C = 22
# ---- the furnace stack: plinth, uranium body, rods, a hot core, a flue to the roof
f(19, 2, 19, 25, 3, 25, CIN); f(20, 4, 20, 24, 4, 24, CINL + "[type=bottom]") if False else None
f(20, 4, 20, 24, 9, 24, URB)
f(21, 10, 21, 23, 13, 23, CIN); f(22, 14, 22, 22, 15, 22, RS)
for (x, z) in ((20, 20), (24, 20), (20, 24), (24, 24)): f(x, 4, z, x, 9, z, CH)
for (x, z) in ((22, 19), (22, 25), (19, 22), (25, 22)): f(x, 5, z, x, 8, z, ROD + "[axis=y]")
for (x, z) in ((19, 19), (25, 19), (19, 25), (25, 25)): s(x, 4, z, CINS + "[facing=%s,half=bottom]" % ("east" if x < 22 else "west"))
air(22, 4, 25, 22, 5, 25) if False else None
# ---- ring road with a rim, four cisterns at its corners holding acid
for (cx, cz) in ((12, 12), (32, 12), (12, 32), (32, 32)):
    f(cx - 3, 2, cz - 3, cx + 3, 3, cz + 3, CIN); air(cx - 2, 3, cz - 2, cx + 2, 3, cz + 2)
    f(cx - 2, 3, cz - 2, cx + 2, 3, cz + 2, ACID); f(cx - 2, 2, cz - 2, cx + 2, 2, cz + 2, ACIDR)
    s(cx - 3, 4, cz - 3, CH); s(cx + 3, 4, cz + 3, CH); s(cx + 3, 4, cz - 3, CH); s(cx - 3, 4, cz + 3, CH)
for (cx, cz, k) in ((12, 12, "a"), (32, 12, "b"), (12, 32, "c")):
    f(cx, 4, cz, cx, 7, cz, "iron_bars") if k == "a" else None
# pipes from the stack to the walls
f(26, 7, 22, 41, 7, 22, "iron_bars"); f(3, 7, 22, 18, 7, 22, "iron_bars"); f(22, 7, 3, 22, 7, 18, "iron_bars")
for x in (30, 36): s(x, 7, 22, CH)
for x in (6, 12): s(x, 7, 22, CH)
for z in (7, 13): s(22, 7, z, CH)
f(42, 6, 22, 42, 8, 22, RS)
# ---- the mezzanine ring at y=8 (foot 9): rusted columns, plates, a rail, two stairs from the south
for x in range(7, 38):
    for z in range(7, 38):
        r = max(abs(x - C), abs(z - C))
        if r in (15, 16, 17, 18): s(x, 8, z, SC if (x + z) % 9 else RSP)
for (x, z) in ((7, 7), (37, 7), (7, 37), (37, 37), (7, 22), (37, 22), (22, 7), (22, 37), (14, 7), (30, 7), (14, 37), (30, 37), (7, 14), (7, 30), (37, 14), (37, 30)):
    f(x, 2, z, x, 7, z, CH if (x + z) % 2 == 0 else RS)
for x in range(7, 38):
    for z in range(7, 38):
        if max(abs(x - C), abs(z - C)) == 15: s(x, 9, z, "iron_bars")
# stairs: along x=5..6 and x=38..39 climbing north from the south wall; the ring floor over them is left out, the top step lands on the ring
for (xs, face) in ((5, "north"), (38, "north")):
    air(xs, 8, 31, xs + 1, 12, 37)
    for i in range(7):
        z = 36 - i
        for x in (xs, xs + 1):
            s(x, 2 + i, z, ST + "[facing=%s,half=bottom]" % face)
            if i: f(x, 2, z, x, 1 + i, z, R)
    for x in (xs, xs + 1):
        for z in range(30, 38): s(x, 9, z, "air") if z >= 31 else None
for x in (5, 6, 38, 39):
    s(x, 9, 30, "air")
    for z in (31, 32, 33, 34, 35, 36): s(x, 9, z, "air")
for (x, z) in ((4, 31), (7, 31), (37, 31), (40, 31)): pass
for z in range(31, 38):
    for x in (4, 7, 37, 40): s(x, 9, z, "iron_bars") if False else None
# ---- the north hatch and its siren; stained wall
f(18, 2, 2, 26, 11, 2, CIN)
for (x1, x2) in ((19, 25),): f(x1, 2, 2, x2, 8, 2, RSP)
f(21, 2, 2, 23, 5, 2, "iron_bars")
for x in (18, 26): f(x, 2, 2, x, 11, 2, CH)
f(19, 12, 2, 25, 12, 2, RS)
s(22, 11, 3, "lightning_rod[facing=up]") if False else None
for x in (20, 24): f(x, 11, 3, x, 11, 3, ROD + "[axis=y]") if False else None
for (x, y) in ((19, 6), (24, 7), (25, 4)): s(x, y, 2, ORE)
# ---- the fall of rock in the north-east, spilling into the ring road
H = {5: (0, 1, 2, 2, 1), 6: (1, 2, 3, 3, 2), 7: (2, 3, 5, 5, 3), 8: (2, 4, 6, 7, 4), 9: (3, 5, 7, 8, 5), 10: (3, 5, 7, 7, 4), 11: (2, 4, 5, 5, 3), 12: (1, 2, 3, 3, 2)}
for z, hs in H.items():
    for i, h in enumerate(hs):
        x = 36 + i
        for y in range(2, 2 + h): s(x, y, z, ORE if (x * 5 + y * 7 + z) % 19 == 0 else R)
f(37, 10, 7, 41, 15, 11, R)
for (x, z) in ((38, 8), (40, 9), (39, 10)): s(x, 9, z, DRIP)
for (x, z) in ((34, 6), (35, 9)): s(x, 2, z, SL + "[type=bottom]")
# ---- uranium lamps on chains from the roof, drums by the gate
for (x, z) in ((10, 22), (34, 22), (22, 10), (22, 34)):
    f(x, 13, z, x, 15, z, "chain[axis=y]"); f(x, 11, z, x, 12, z, ROD + "[axis=y]")
for (x, z) in ((18, 40), (19, 41), (26, 40), (27, 41)): s(x, 2, z, DRUM + "[facing=up]")
s(18, 3, 40, DRUM + "[facing=up]")
markers(E, [(12, 2, 22, "white"), (32, 2, 22, "white"), (22, 2, 12, "light_gray"), (22, 2, 32, "light_gray"), (16, 2, 16, "black"), (28, 2, 28, "gray"), (16, 2, 28, "cyan"), (28, 2, 16, "yellow")])
finish(E, OUT)
print("saved", OUT)
