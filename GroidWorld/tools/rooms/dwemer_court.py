"""Dwemer / flow_court: THE GEAR COURT (39 x 14 x 39, gates N and S on x = 19).
A hall floored with one great gear: a toothed ring of dwemer brass inlaid in the stone, six spokes to a hub of gear-block at the middle; two wall gears (a big one on each side wall) on
their pillars; pipes running along both walls at two heights with elbows down to the floor; columns with brass feet; lanterns on chains; polished and plain floor in broad patches; the south-
west wall's gear has dropped and its pipes sag, a heap of masonry below."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from dwemer_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("dwemer", "flow_court")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 38, 13, 38, W); f(0, 1, 0, 38, 1, 38, SM)
air(2, 2, 2, 36, 12, 36)
gate(E, "n", 19, 39); gate(E, "s", 19, 39); put_jigsaws(E, jig)
CX = CZ = 19
for x in range(CX - 15, CX + 16):
    for z in range(CZ - 15, CZ + 16):
        r = math.hypot(x - CX, z - CZ); a = math.degrees(math.atan2(z - CZ, x - CX)) % 360
        teeth = 13.5 + (1.0 if int(a / 7.5) % 2 == 0 else 0)
        if 12.4 <= r <= teeth: s(x, 1, z, MB)
        if 10.6 <= r <= 11.2: s(x, 1, z, PA)
        if r <= 10.5 and min(a % 60, 60 - a % 60) < 5 and r > 2.5: s(x, 1, z, PA)
        if r <= 2.5: s(x, 1, z, GEAR if r <= 1.2 else MB)
# columns with brass feet and heads, two rows
for x in (7, 31):
    for z in range(8, 33, 6): column(E, x, z, 2, 10)
    f(x, 10, 8, x, 10, 32, MB)
for z in (8, 32): f(7, 10, z, 31, 10, z, MB) if False else None
for x in (7, 31):
    for z in (11, 17, 23, 29): hang(E, x, z, 9, 2)
# pipes along both walls: a high run at y=8, a low run at y=3, elbows down
for (x, d) in ((2, 1), (36, -1)):
    pipe_h(E, 8, 30, 8, x, "z") if False else None
    f(x, 8, 8, x, 8, 30, PIPE + "[axis=z]"); f(x, 4, 8, x, 4, 30, PIPE + "[axis=z]")
    for z in (12, 26): pipe_v(E, x, z, 4, 8)
    for z in (9, 17, 23): f(x, 5, z, x, 7, z, MB) if False else None
# the wall gears: a big one on each side wall, on a pier
gear_disc(E, 2, 7, 15, 4, "x") if False else None
for (xg, ok) in ((2, True), (36, False)):
    if ok or True:
        for a in range(-4, 5):
            for b in range(-4, 5):
                d = math.hypot(a, b)
                if 3.1 <= d <= 4.4 or d <= 1.2 or ((a == 0 or b == 0) and d > 1):
                    z = 16 + a if xg == 2 else 22 + a
                    if (xg == 2 and 12 <= z <= 20 and b < 0 and a > 0 and a < 4) and False: continue
                    s(xg, 7 + b, z, GEAR if d <= 1.2 else MB) if (g(xg, 7 + b, z) == "air") else None
# the south-west gear has dropped: clear its lower half and heap masonry
for a in range(-3, 4):
    for b in range(-4, 0):
        s(2, 7 + b, 16 + a, "air")
heap(E, 5, 14, 3, 3); heap(E, 6, 17, 2, 2)
# patches of polished floor and rough
for (cx, cz, rx, rz) in ((8, 8, 4, 4), (30, 30, 4, 4), (30, 8, 3, 3), (8, 30, 3, 3)): floor_patch(E, cx, cz, rx, rz, PA)
for (cx, cz, rx, rz) in ((19, 5, 4, 2), (19, 33, 4, 2), (5, 24, 2, 4), (33, 15, 2, 4)): floor_patch(E, cx, cz, rx, rz, CR)
for (x, y, z) in ((7, 3, 2), (30, 5, 2), (14, 4, 36), (24, 3, 36)): s(x, y, z, CH) if g(x, y, z) == "air" else None
markers(E, [(12, 2, 14, "white"), (26, 2, 14, "white"), (12, 2, 24, "light_gray"), (26, 2, 24, "light_gray"), (19, 2, 10, "black"), (19, 2, 28, "gray"), (13, 2, 19, "cyan"), (25, 2, 19, "yellow")])
finish(E, OUT); print("saved", OUT)
