"""Draugr / flow_entrance: THE BARROW MOUTH (29 x 12 x 29, doors W, N, E, S).
The first chamber under the mound: a cairn of cobble in the middle with a skull and a soul fire on top, a ring of earth round it, timber frames (log posts and lintels) at the four doors, a
runestone (chiselled brick shaft with a lantern) in each corner, grave offerings (a barrel, a bone heap, a clay pot) by the walls, roots hanging through the roof, the north-east
sagged in."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from draugr_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("draugr", "flow_entrance")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 28, 11, 28, W); f(0, 1, 0, 28, 1, 28, COB)
air(2, 2, 2, 26, 10, 26)
for sd in "nsew": gate(E, sd, 14, 29)
put_jigsaws(E, jig)
C = 14
# timber frames at each door: two posts and a lintel, inside the gate
for (z, d) in ((3, 1), (25, -1)):
    for x in (11, 17): post(E, x, z, 2, 6)
    f(11, 7, z, 17, 7, z, LOG + "[axis=x]")
for (x, d) in ((3, 1), (25, -1)):
    for z in (11, 17): post(E, x, z, 2, 6)
    f(x, 7, 11, x, 7, 17, LOG + "[axis=z]")
# the cairn: stepped mound of cobble, skull and a fire at the top
for x in range(C - 4, C + 5):
    for z in range(C - 4, C + 5):
        r = math.hypot(x - C, z - C)
        if r <= 3.6:
            for y in range(2, 2 + int(4 * (1 - r / 3.8)) + 1): s(x, y, z, COB if (x + y + z) % 3 else MC)
s(C, 6, C, BONE + "[axis=y]"); s(C, 7, C, "skeleton_skull[rotation=8]"); s(C + 1, 5, C, FIRE) if False else None
for (dx, dz) in ((2, 0), (-2, 0), (0, 2), (0, -2)): s(C + dx, 5, C + dz, FIRE) if g(C + dx, 4, C + dz) != "air" else None
# runestones in the corners, each with a lantern beside
for (x, z) in ((5, 5), (23, 5), (5, 23), (23, 23)):
    f(x, 2, z, x, 6, z, CHS); s(x, 7, z, CSL + "[type=bottom]"); s(x + (1 if x < C else -1), 2, z, LAMP + "[hanging=false]")
# offerings by the walls
for (x, z) in ((3, 8), (3, 9), (25, 20), (25, 19)): s(x, 2, z, "barrel[facing=up]")
for (x, z) in ((8, 3), (9, 3), (19, 25)): s(x, 2, z, BONE + "[axis=x]"); s(x, 3, z, "skeleton_skull[rotation=%d]" % ((x * 5) % 16)) if x != 9 else None
s(20, 2, 3, "decorated_pot[facing=south]"); s(8, 2, 25, "decorated_pot[facing=north]")
for (x, z) in ((9, 9), (19, 9), (9, 19), (19, 19)): hang(E, x, z, 9, 2)
for (x, z) in ((6, 14), (22, 14), (14, 6), (14, 22), (11, 11), (17, 17)): roots(E, x, z, 3)
heap(E, 23, 5, 3, 3); heap(E, 25, 8, 2, 2)
for (cx, cz, rx, rz, b) in ((7, 7, 3, 3, DIRT), (21, 21, 3, 3, POD), (7, 21, 3, 3, GRAV), (14, 14, 5, 5, DIRT), (21, 7, 2, 2, GRAV)): earth(E, cx, cz, rx, rz, b)
f(14, 1, 2, 14, 1, 10, COB); f(14, 1, 18, 14, 1, 26, COB); f(2, 1, 14, 10, 1, 14, COB); f(18, 1, 14, 26, 1, 14, COB)
markers(E, [(10, 2, 6, "white"), (18, 2, 22, "white"), (6, 2, 10, "light_gray"), (22, 2, 18, "light_gray"), (10, 2, 14, "black"), (18, 2, 14, "gray"), (14, 2, 9, "cyan"), (14, 2, 19, "yellow")])
finish(E, OUT); print("saved", OUT)
