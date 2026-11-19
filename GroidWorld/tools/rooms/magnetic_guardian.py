"""Magnetic Caves / flow_guardian: THE FOUNDRY (45 x 17 x 45, one gate in the south).
A casting hall: a lava trough runs across the hall (two plate bridges, rails on its banks), the furnace mouth in the north wall (a pool of lava behind a grate in an arched recess),
a ladle on a crane rail over the trough, ingot stacks of iron, a gantry down the west wall reached by a stair at its south end, scarlet pylons on the west and azure on the east,
the cave pressing in at the east wall. Lava is hazard: it is kept in the trough and the furnace pool by solid floor on every side."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from magnetic_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("magnetic", "flow_guardian")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 44, 16, 44, W); f(0, 1, 0, 44, 1, 44, R)
air(2, 2, 2, 42, 15, 42)
gate(E, "s", 22, 45); put_jigsaws(E, jig)
# the trough: lava at y=1 over scrap at y=0, x 6..38, z 24..27; two bridges; rails
f(6, 0, 24, 38, 0, 27, SM); f(6, 1, 24, 38, 1, 27, "lava")
for (x1, x2) in ((13, 15), (29, 31)): f(x1, 1, 24, x2, 1, 27, SC)
for x in range(5, 40):
    if not (13 <= x <= 15 or 29 <= x <= 31): s(x, 2, 23, "iron_bars"); s(x, 2, 28, "iron_bars")
f(5, 2, 24, 5, 2, 27, "iron_bars"); f(39, 2, 24, 39, 2, 27, "iron_bars")
# the furnace mouth, north: an arched recess, lava pool behind a grate
air(15, 2, 2, 29, 9, 5); air(16, 10, 2, 28, 10, 5)
f(17, 0, 2, 27, 0, 5, SM); f(17, 1, 2, 27, 1, 5, "lava")
f(17, 2, 6, 27, 2, 6, "iron_bars"); f(15, 1, 6, 29, 1, 6, R)
for x in (15, 29): f(x, 2, 6, x, 9, 6, CH)
f(15, 10, 6, 29, 10, 6, PG); s(15, 10, 6, SCR); s(29, 10, 6, AZ)
for x in (16, 28): f(x, 2, 6, x, 2, 6, W) if False else None
# ladle on a crane rail over the trough
f(4, 13, 22, 40, 13, 22, SM)
for x in (4, 40): f(x, 2, 22, x, 12, 22, CH)
f(20, 9, 22, 20, 12, 22, "chain[axis=y]"); f(19, 8, 22, 21, 8, 22, BARREL + "[facing=up]") if False else None
s(20, 8, 22, BARREL + "[facing=up]"); s(20, 7, 22, BARREL + "[facing=up]")
for dx in (-1, 1): s(20 + dx, 8, 22, "iron_bars")
f(24, 10, 22, 24, 12, 22, "chain[axis=y]")
# ingot stacks
for (x, z, h) in ((8, 33, 3), (9, 33, 2), (8, 34, 2), (36, 33, 3), (35, 33, 2), (36, 34, 2), (8, 14, 2), (36, 14, 2), (7, 15, 1)):
    f(x, 2, z, x, 1 + h, z, "iron_block")
# the west gantry at y=7 with a rail and a stair at the south end; a store under it
f(2, 7, 8, 6, 7, 38, SC); f(6, 8, 8, 6, 8, 38, "iron_bars")
for z in range(10, 38, 7): f(6, 2, z, 6, 6, z, CH)
for i in range(6):
    z = 40 - i
    for x in (3, 4):
        s(x, 2 + i, z, ST + "[facing=north,half=bottom]")
        if i: f(x, 2, z, x, 1 + i, z, R)
f(3, 7, 34, 4, 7, 39, "air") if False else None
for x in (3, 4):
    for z in range(34, 41): s(x, 7, z, "air") if z > 35 else None
    s(x, 8, 34, "air")
for x in (3, 4): f(x, 7, 34, x, 7, 34, SC)
f(2, 7, 35, 4, 7, 39, "air") if False else None
# pylons
for (x, z, n_) in ((4, 4, True), (4, 40, True) if False else (10, 40, True), (40, 4, False), (34, 40, False), (4, 14, True), (40, 14, False)):
    pole(E, x, z, 2, 12, n_); s(x, 13, z, TESLA)
# the cave at the east wall
H = {30: (0, 1, 2, 2), 31: (1, 2, 3, 3), 32: (2, 3, 5, 5), 33: (2, 4, 6, 7), 34: (3, 5, 7, 8), 35: (2, 4, 6, 7), 36: (1, 3, 4, 4), 37: (0, 1, 2, 2)}
for z, hs in H.items():
    for i, h in enumerate(hs):
        for y in range(2, 2 + h): s(39 + i, y, z, ORE if (i + y + z) % 15 == 0 else R)
for (x, z) in ((40, 33), (41, 34)): s(x, 14, z, DRIP) if False else None
markers(E, [(10, 2, 10, "white"), (34, 2, 10, "white"), (14, 2, 34, "light_gray"), (30, 2, 34, "light_gray"), (22, 2, 16, "black"), (22, 2, 32, "gray"), (12, 2, 20, "cyan"), (32, 2, 20, "yellow")])
finish(E, OUT); print("saved", OUT)
