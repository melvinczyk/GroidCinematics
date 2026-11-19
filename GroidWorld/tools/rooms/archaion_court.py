"""Archaion / flow_court: THE PARADE GROUND (39 x 14 x 39, gates N and S on x = 19).
The keep's muster square: two ranks of reinforced columns down both sides joined by beams with soul lanterns on chains; in the middle a plinth of reinforced deepslate with a sculk
catalyst on it (the sculk's heart) and four braziers, the tiled floor cracked to cobble round it with sculk creeping out in broad patches; a raised dais with a standard base at
the north end; the south-east has collapsed (a heap of rubble, a column down)."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from archaion_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("archaion", "flow_court")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 38, 13, 38, W); f(0, 1, 0, 38, 1, 38, T)
air(2, 2, 2, 36, 12, 36)
gate(E, "n", 19, 39); gate(E, "s", 19, 39); put_jigsaws(E, jig)
for x in (8, 30):
    for z in range(8, 33, 6): column(E, x, z, 2, 10)
    f(x, 10, 8, x, 10, 32, PD)
    for z in (11, 17, 23, 29): hang(E, x, z, 9, 2)
f(8, 10, 8, 30, 10, 8, PD); f(8, 10, 32, 30, 10, 32, PD)
f(16, 2, 16, 22, 2, 22, RB); f(17, 3, 17, 21, 3, 21, RB); s(19, 4, 19, CAT)
for (dx, dz) in ((-2, -2), (2, -2), (-2, 2), (2, 2)): s(19 + dx, 4, 19 + dz, CH); s(19 + dx, 5, 19 + dz, FIRE)
f(18, 2, 15, 20, 2, 15, PST + "[facing=north,half=bottom]"); f(18, 2, 23, 20, 2, 23, PST + "[facing=south,half=bottom]")
for (x1, x2) in ((9, 16), (22, 29)):
    f(x1, 2, 2, x2, 2, 5, PD); f(x1 + 1, 3, 2, x2 - 1, 3, 3, PD)
    for x in range(x1, x2 + 1): s(x, 2, 6, PST + "[facing=south,half=bottom]")
for x in (12, 26): f(x, 4, 2, x, 7, 2, RB); s(x, 8, 2, CH); s(x, 9, 2, FIRE)
for x in (12, 26): column(E, x, 2, 3, 9) if False else None
heap(E, 31, 30, 3, 3); heap(E, 28, 33, 2, 2)
for y in range(4, 11): s(30, y, 26, "air")
s(30, 3, 26, BST + "[facing=east,half=top]")
for (cx, cz, rx, rz) in ((19, 19, 6, 6), (10, 30, 4, 3), (30, 8, 4, 3)): crack(E, cx, cz, rx, rz)
for (cx, cz, rx, rz) in ((19, 19, 4, 4), (8, 14, 3, 5), (31, 22, 3, 4), (14, 33, 4, 2)): sculk_patch(E, cx, cz, rx, rz)
markers(E, [(12, 2, 14, "white"), (26, 2, 14, "white"), (12, 2, 26, "light_gray"), (26, 2, 30, "light_gray"), (19, 2, 10, "black"), (19, 2, 28, "gray"), (14, 2, 20, "cyan"), (24, 2, 20, "yellow")])
finish(E, OUT); print("saved", OUT)
