"""Draugr / flow_court: THE MOOT RING (39 x 14 x 39, gates N and S on x = 19).
Where the barrow's dead sat in council: nine standing stones in a ring round a stone-lined fire pit (soul fire), a bench of cobble stairs in an arc behind each of three stones, the floor
of beaten earth in broad patches (coarse dirt, podzol, gravel, cobble flags on the paths to the gates), spruce posts and beams propping the walls, roots hanging through the roof,
bone heaps, and the south-east sagged in under the mound (a heap of earth and stone)."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from draugr_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("draugr", "flow_court")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 38, 13, 38, W); f(0, 1, 0, 38, 1, 38, COB)
air(2, 2, 2, 36, 12, 36)
gate(E, "n", 19, 39); gate(E, "s", 19, 39); put_jigsaws(E, jig)
CX = CZ = 19
# paths of cobble flags to the gates, the rest earth in patches
f(18, 1, 2, 20, 1, 36, MC if False else COB)
for (cx, cz, rx, rz, b) in ((10, 10, 6, 5, DIRT), (28, 12, 5, 6, POD), (10, 28, 5, 6, GRAV), (29, 29, 6, 5, DIRT), (19, 8, 4, 2, POD), (19, 31, 4, 2, GRAV), (6, 19, 3, 6, POD), (33, 19, 3, 5, DIRT)):
    earth(E, cx, cz, rx, rz, b)
# the fire pit: a stone ring, three fires
for x in range(CX - 3, CX + 4):
    for z in range(CZ - 3, CZ + 4):
        r = math.hypot(x - CX, z - CZ)
        if 2.2 <= r <= 3.4: s(x, 1, z, W); s(x, 2, z, CSL + "[type=bottom]") if r >= 2.8 else None
        if r < 2.2: s(x, 1, z, COB)
for (dx, dz) in ((0, 0), (1, 0), (-1, 1)): s(CX + dx, 2, CZ + dz, FIRE)
# nine standing stones on a ring r=11.5, heights 3..5, with a bench behind three
for k in range(9):
    x = CX + int(round(11.5 * math.cos(math.radians(k * 40 + 10)))); z = CZ + int(round(11.5 * math.sin(math.radians(k * 40 + 10))))
    if abs(x - CX) <= 2 and abs(z - CZ) > 8: continue
    stone(E, x, z, 3 + (k % 3), "y")
    if k in (1, 4, 7):
        bx = CX + int(round(9.5 * math.cos(math.radians(k * 40 + 10)))); bz = CZ + int(round(9.5 * math.sin(math.radians(k * 40 + 10))))
        s(bx, 2, bz, CST + "[facing=%s,half=bottom]" % ("east" if bx < CX else "west"))
# timber props along the long walls: post, post, beam under the roof
for x in (3, 35):
    for z in range(8, 33, 6): post(E, x, z, 2, 11)
    f(x, 11, 8, x, 11, 32, LOG + "[axis=z]")
for z in (3, 35):
    for x in (10, 28): post(E, x, z, 2, 11)
# lanterns from the beams, roots through the roof
for z in (11, 17, 23, 29):
    hang(E, 3, z, 10, 2); hang(E, 35, z, 10, 2)
for (x, z) in ((8, 8), (30, 8), (10, 20), (28, 22), (14, 33), (24, 5), (6, 30)): roots(E, x, z, 3)
# bone heaps and a barrel stack in the corners
for (x, z, h) in ((5, 5, 1), (6, 5, 1), (5, 6, 0), (33, 6, 1), (32, 6, 0)): s(x, 2, z, BONE + "[axis=y]"); s(x, 3, z, "skeleton_skull[rotation=%d]" % ((x * 3) % 16)) if h else None
for (x, z) in ((5, 33), (6, 33), (5, 32)): s(x, 2, z, "barrel[facing=up]")
s(5, 3, 33, "barrel[facing=up]")
# the south-east sag
heap(E, 31, 31, 4, 4); heap(E, 27, 34, 2, 2)
for y in range(4, 11): s(30, y, 28, "air")
s(30, 3, 28, BST + "[facing=east,half=top]") if False else s(30, 3, 28, CSL + "[type=top]")
for (cx, cz) in ((25, 27), (33, 25)): roots(E, cx, cz, 2)
markers(E, [(12, 2, 14, "white"), (26, 2, 14, "white"), (12, 2, 26, "light_gray"), (24, 2, 28, "light_gray"), (19, 2, 10, "black"), (19, 2, 28, "gray"), (13, 2, 20, "cyan"), (25, 2, 19, "yellow")])
finish(E, OUT); print("saved", OUT)
