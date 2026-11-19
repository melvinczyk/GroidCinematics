"""Asterion / flow_entrance: THE LABYRINTH GATE (29 x 12 x 29, doors W, N, E, S).
The first junction of the maze: the four doors open on a square with short maze walls (three high, capped) set so that no door looks straight at another, a tall bull-horn arch of
stairs over the south door, a mazesteel boss on the floor where the paths meet, braziers on the wall piers, greek fire lanterns, moss in the corners and a spill of fallen bricks at the
north-west."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from asterion_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("asterion", "flow_entrance")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 28, 11, 28, W); f(0, 1, 0, 28, 1, 28, ST_)
air(2, 2, 2, 26, 10, 26)
for sd in "nsew": gate(E, sd, 14, 29)
put_jigsaws(E, jig)
C = 14
# the boss and a ring on the floor
for x in range(C - 5, C + 6):
    for z in range(C - 5, C + 6):
        r = math.hypot(x - C, z - C)
        if r <= 2.4: s(x, 1, z, MBLK if r <= 1.2 else PM)
        if 4.0 <= r <= 4.9: s(x, 1, z, MB)
# the maze walls: L-shaped screens in the four quarters (so no door sees straight through)
for (x1, z1, x2, z2) in ((8, 8, 11, 8), (8, 8, 8, 11), (17, 8, 20, 8), (20, 8, 20, 11), (8, 20, 8, 17), (8, 20, 11, 20), (20, 17, 20, 20), (17, 20, 20, 20)):
    for x in range(min(x1, x2), max(x1, x2) + 1):
        for z in range(min(z1, z2), max(z1, z2) + 1):
            f(x, 2, z, x, 4, z, W if (x + z) % 4 else MW); s(x, 5, z, BSL + "[type=bottom]")
# a bull-horn arch over the south door: two curved horns of upside-down stairs, tips inward
for dx in (-1, 1):
    x = C + dx * 4
    s(x, 7, 26, BST + "[facing=%s,half=top]" % ("east" if dx < 0 else "west")) if False else None
for i, (x, y) in enumerate(((C - 5, 7), (C - 5, 8), (C - 4, 9), (C - 3, 9), (C - 2, 10))):
    s(x, y, 26, BST + "[facing=%s,half=bottom]" % ("east" if i in (2, 3, 4) else "north")) if False else s(x, y, 26, PM)
    s(2 * C - x, y, 26, PM)
# wall piers with braziers, lanterns on chains
for (x, z) in ((3, 3), (25, 3), (3, 25), (25, 25)): column(E, x, z, 2, 8); s(x, 9, z, BRAZ) if False else None
for (x, z) in ((6, 6), (22, 6), (6, 22), (22, 22)): s(x, 2, z, MBLK); s(x, 3, z, BRAZ)
for (x, z) in ((11, 14), (17, 14), (14, 11), (14, 17)): hang(E, x, z, 9, 2)
# the north-west fall
heap(E, 4, 4, 3, 3); heap(E, 7, 3, 2, 2)
moss_patch(E, 5, 5, 4, 4); moss_patch(E, 24, 24, 4, 4); mossy_stone(E, 22, 5, 3, 3); mossy_stone(E, 5, 22, 3, 3)
markers(E, [(10, 2, 5, "white"), (18, 2, 23, "white"), (5, 2, 12, "light_gray"), (23, 2, 16, "light_gray"), (11, 2, 14, "black"), (17, 2, 14, "gray"), (14, 2, 8, "cyan"), (14, 2, 20, "yellow")])
finish(E, OUT); print("saved", OUT)
