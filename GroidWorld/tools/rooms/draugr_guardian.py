"""Draugr / flow_guardian: THE BARROW-LORD'S CHAMBER (45 x 17 x 45, one gate in the south).
A burial chamber built as a stone vault inside the mound: a stepped inner mound of cobble in the north half carrying the lord's stone coffin under a timber canopy, broad steps up to it,
two rows of burial niches (stacked, one lantern, one bone, one sealed with bars, one empty) down both long walls, timber posts and beams propping a vault of earth, hanging chains with
lanterns, cobwebs in the roof corners, roots, and the south-west fallen in."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from draugr_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("draugr", "flow_guardian")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 44, 16, 44, W); f(0, 1, 0, 44, 1, 44, COB)
C = 22
for x in range(2, 43):
    dx = abs(x - C)
    top = 14 if dx <= 3 else 13 if dx <= 7 else 12 if dx <= 11 else 10
    air(x, 2, 2, x, top, 42)
gate(E, "s", 22, 45); put_jigsaws(E, jig)
# the inner mound: three broad steps up to a coffin platform
f(12, 2, 2, 32, 3, 18, COB)
f(14, 4, 2, 30, 4, 14, COB)
for x in range(17, 28): s(x, 2, 19, CST + "[facing=south,half=bottom]")
f(12, 2, 19, 16, 2, 19, COB); f(28, 2, 19, 32, 2, 19, COB)
for x in range(17, 28): s(x, 3, 18, CST + "[facing=south,half=bottom]")
for x in range(17, 28): s(x, 4, 15, CST + "[facing=south,half=bottom]") if False else None
f(14, 4, 15, 30, 4, 15, COB) if False else None
f(14, 3, 15, 30, 3, 17, COB)
for x in range(17, 28): s(x, 4, 14, CST + "[facing=south,half=bottom]")
f(20, 5, 4, 24, 5, 9, W); f(21, 6, 5, 23, 6, 8, COB); s(22, 7, 6, BONE + "[axis=z]"); s(22, 7, 7, "skeleton_skull[rotation=8]")
# timber canopy over the coffin: four posts and a ridge
for (x, z) in ((19, 3), (25, 3), (19, 10), (25, 10)): post(E, x, z, 5, 10)
f(19, 11, 3, 19, 11, 10, LOG + "[axis=z]"); f(25, 11, 3, 25, 11, 10, LOG + "[axis=z]"); f(22, 12, 3, 22, 12, 10, LOG + "[axis=z]")
f(19, 11, 3, 25, 11, 3, LOG + "[axis=x]"); f(19, 11, 10, 25, 11, 10, LOG + "[axis=x]")
for (x, z) in ((18, 6), (26, 6)): s(x, 5, z, CHS); s(x, 6, z, FIRE)
# burial niches along both long walls: two stacked rows, a different thing in each
for (xw, face) in ((2, "e"), (42, "w")):
    xi = xw - 1 if xw == 2 else xw + 1
    for k, z in enumerate(range(21, 41, 4)):
        for (y0, y1) in ((3, 4), (6, 7)):
            air(xi, y0, z, xi, y1, z + 1)
            kind = (k + y0) % 4
            if kind == 0: s(xi, y0, z, BONE + "[axis=z]"); s(xi, y0 + 1, z, "skeleton_skull[rotation=%d]" % (4 if face == "e" else 12))
            elif kind == 1: s(xi, y0, z, LAMP + "[hanging=false]")
            elif kind == 2:
                for yy in range(y0, y1 + 1): s(xi, yy, z, "iron_bars"); s(xi, yy, z + 1, "iron_bars")
f(2, 2, 20, 2, 2, 41, COB) if False else None
# posts and beams propping the vault
for x in (10, 34):
    for z in range(22, 40, 6): post(E, x, z, 2, 11)
    f(x, 11, 22, x, 11, 38, LOG + "[axis=z]")
for z in range(22, 40, 6): f(10, 11, z, 34, 11, z, LOG + "[axis=x]")
for (x, z) in ((14, 24), (30, 24), (14, 34), (30, 34), (22, 28)): hang(E, x, z, 11, 3)
for (x, z) in ((3, 3), (41, 3), (3, 41) if False else (4, 4), (40, 4)): s(x, 12, z, "cobweb") if g(x, 12, z) == "air" else None
for (x, z) in ((8, 30), (36, 30), (22, 36), (14, 10), (30, 12)): roots(E, x, z, 4)
heap(E, 6, 38, 4, 4); heap(E, 10, 41, 2, 2)
for y in range(4, 11): s(10, y, 34, "air")
s(10, 3, 34, CSL + "[type=top]") if False else None
for (cx, cz, rx, rz, b) in ((22, 30, 6, 8, DIRT), (36, 36, 5, 4, POD), (8, 24, 4, 4, GRAV), (30, 24, 3, 3, DIRT), (22, 10, 6, 2, POD), (6, 8, 3, 4, GRAV)): earth(E, cx, cz, rx, rz, b)
f(22, 1, 20, 22, 1, 42, COB)
markers(E, [(14, 2, 24, "white"), (30, 2, 24, "white"), (14, 2, 36, "light_gray"), (30, 2, 36, "light_gray"), (22, 2, 26, "black"), (22, 2, 34, "gray"), (8, 2, 12, "cyan"), (36, 2, 12, "yellow")])
finish(E, OUT); print("saved", OUT)
