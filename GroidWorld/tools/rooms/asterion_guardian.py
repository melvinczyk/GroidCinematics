"""Asterion / flow_guardian: THE HALL OF HORNS (45 x 17 x 45, one gate in the south).
A long hall under a row of great horn arches: each arch two stepped horns of ancient stone rising from pillars at either side of the nave and leaning in over it (tips nearly meeting at
the crown); the nave floor drawn with a long mazesteel path and rings; at the north end a stepped dais with a mazesteel throne between two fire pits, a heap of skulls at its feet; side
aisles low with greek fire lanterns; the east aisle fallen in and grown over with moss."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from asterion_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("asterion", "flow_guardian")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 44, 16, 44, W); f(0, 1, 0, 44, 1, 44, ST_)
C = 22
for x in range(2, 43):
    dx = abs(x - C)
    top = 15 if dx <= 2 else 14 if dx <= 4 else 13 if dx <= 6 else 12 if dx <= 8 else 9
    air(x, 2, 2, x, top, 42)
gate(E, "s", 22, 45); put_jigsaws(E, jig)
# the floor: a path of mazesteel down the middle with rings
f(21, 1, 8, 23, 1, 42, ST_)
for z in range(8, 43): s(22, 1, z, PM)
for z in (14, 22, 30, 38):
    for x in range(C - 4, C + 5):
        for zz in range(z - 2, z + 3):
            r = math.hypot(x - C, zz - z)
            if 3.0 <= r <= 3.9: s(x, 1, zz, MB)
# horn arches at z = 14, 22, 30, 38: pillars at x=14 and 30, horns of stairs leaning in
for z in (14, 22, 30, 38):
    for (x0, d) in ((14, 1), (30, -1)):
        f(x0, 2, z, x0, 8, z, PIL); s(x0, 2, z, PM)
        steps = ((x0, 9), (x0 + d, 9), (x0 + 2 * d, 10), (x0 + 3 * d, 11), (x0 + 4 * d, 12), (x0 + 5 * d, 13))
        for (x, y) in steps: s(x, y, z, W)
        s(x0 + 6 * d, 13, z, BSL + "[type=top]")
    hang(E, 22, z, 13, 2) if g(22, 15, z) != "air" else hang(E, 22, z, 14, 2)
f(14, 9, 14, 14, 9, 38, PM); f(30, 9, 14, 30, 9, 38, PM)
# aisle lanterns
for z in (10, 18, 26, 34):
    for x in (6, 38): hang(E, x, z, 8, 2)
# the dais: three steps, a throne, two fire pits, skulls
f(12, 2, 2, 32, 3, 7, ST_)
for x in range(17, 28):
    s(x, 2, 8, SST + "[facing=south,half=bottom]")
f(12, 2, 8, 16, 2, 8, ST_); f(28, 2, 8, 32, 2, 8, ST_)
f(22, 4, 3, 22, 8, 3, MBLK); f(21, 4, 3, 21, 6, 3, MBLK); f(23, 4, 3, 23, 6, 3, MBLK); s(22, 9, 3, PM)
s(22, 4, 4, SST + "[facing=south,half=bottom]"); s(21, 4, 4, SSL + "[type=bottom]"); s(23, 4, 4, SSL + "[type=bottom]")
for (x, z) in ((16, 4), (28, 4)): s(x, 4, z, MBLK); s(x, 5, z, BRAZ)
for (x, z, k) in ((20, 9, 0), (24, 9, 1), (22, 10, 2)): s(x, 2, z, "skeleton_skull[rotation=%d]" % (k * 5))
for x in (13, 31): column(E, x, 5, 4, 11)
# the east aisle fallen in
for y in range(3, 9): s(30, y, 26, "air")
s(30, 2, 26, BST + "[facing=west,half=top]")
heap(E, 37, 27, 4, 4); heap(E, 34, 32, 2, 2)
for y in range(9, 12):
    for x in range(36, 41):
        for z in range(24, 30):
            if g(x, y, z) == "air" and (x, y, z) in E.R.b and (x + z + y) % 2 == 0: s(x, y, z, MOSS)
moss_patch(E, 38, 27, 5, 5); moss_patch(E, 8, 12, 4, 4); moss_patch(E, 12, 36, 3, 3); mossy_stone(E, 22, 40, 3, 2)
for (x, z) in ((6, 28), (8, 30)): pass
markers(E, [(16, 2, 16, "white"), (28, 2, 16, "white"), (16, 2, 32, "light_gray"), (28, 2, 32, "light_gray"), (22, 2, 18, "black"), (22, 2, 34, "gray"), (8, 2, 20, "cyan"), (36, 2, 12, "yellow")])
finish(E, OUT); print("saved", OUT)
