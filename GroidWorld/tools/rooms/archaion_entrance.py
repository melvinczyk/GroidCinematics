"""Archaion / flow_entrance: THE KEEP GATE (29 x 12 x 29, doors W, N, E, S).
A gatehouse crossing: each of the four doors has a portcullis slot above it with its bars wound up, a grate in the roof over the middle (the murder hole) with lanterns hung either
side, guard recesses in the four corners (a bench of stairs, a rack of bars, a low table of polished slab), braziers on the piers at their entries, tiled floor with a runner to each door,
and the sculk coming up through the cracked tiles at the south-west."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from archaion_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("archaion", "flow_entrance")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 28, 11, 28, W); f(0, 1, 0, 28, 1, 28, T)
air(10, 2, 2, 18, 9, 26); air(2, 2, 10, 26, 9, 18)
air(8, 2, 8, 20, 8, 20)
for (x1, x2, z1, z2) in ((2, 8, 2, 8), (20, 26, 2, 8), (2, 8, 20, 26), (20, 26, 20, 26)): air(x1, 2, z1, x2, 6, z2)
for sd in "nsew": gate(E, sd, 14, 29)
put_jigsaws(E, jig)
for z in (1, 27):
    air(13, 7, z, 15, 9, z); f(13, 8, z, 15, 9, z, "iron_bars"); f(12, 10, z, 16, 10, z, CH)
for x in (1, 27):
    air(x, 7, 13, x, 9, 15); f(x, 8, 13, x, 9, 15, "iron_bars"); f(x, 10, 12, x, 10, 16, CH)
f(13, 10, 13, 15, 10, 15, "iron_bars"); f(12, 10, 12, 16, 10, 12, W); f(12, 10, 16, 16, 10, 16, W); s(12, 10, 13, W); s(12, 10, 14, W); s(12, 10, 15, W); s(16, 10, 13, W); s(16, 10, 14, W); s(16, 10, 15, W)
hang(E, 11, 14, 9, 2); hang(E, 17, 14, 9, 2)
for (x1, x2, z1, z2, fx, fz) in ((2, 8, 2, 8, 1, 1), (20, 26, 2, 8, -1, 1), (2, 8, 20, 26, 1, -1), (20, 26, 20, 26, -1, -1)):
    xa = x1 if fx > 0 else x2; za = z1 if fz > 0 else z2
    for k in range(3): s(xa + fx * k, 2, za, BST + "[facing=%s,half=bottom]" % ("south" if fz > 0 else "north"))
    for k in range(2): s(xa, 2, za + fz * (k + 2), "iron_bars"); s(xa, 3, za + fz * (k + 2), "iron_bars")
    xm = x1 + 3; zm = z1 + 3; s(xm, 2, zm, PD); s(xm + 1, 2, zm, TSL + "[type=bottom]"); s(xm, 3, zm, LAMP + "[hanging=false]")
    px = 9 if x1 < 10 else 19; pz = 9 if z1 < 10 else 19
    s(px, 2, pz, CH); s(px, 3, pz, FIRE)
f(14, 1, 2, 14, 1, 26, PD); f(2, 1, 14, 26, 1, 14, PD)
put_jigsaws(E, jig)
for (cx, cz, rx, rz) in ((6, 22, 4, 4), (22, 6, 3, 3), (14, 14, 3, 3)): crack(E, cx, cz, rx, rz)
sculk_patch(E, 5, 23, 3, 3); sculk_patch(E, 12, 22, 2, 3); sculk_patch(E, 23, 5, 2, 2)
heap(E, 4, 24, 2, 2)
markers(E, [(12, 2, 5, "white"), (16, 2, 23, "white"), (5, 2, 12, "light_gray"), (23, 2, 16, "light_gray"), (12, 2, 12, "black"), (16, 2, 16, "gray"), (14, 2, 7, "cyan"), (14, 2, 21, "yellow")])
finish(E, OUT); print("saved", OUT)
