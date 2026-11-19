"""Magnetic Caves / flow_court_c: THE SPINDLE HALL (45 x 12 x 45, gates W, N and S).
A great spindle stands in the middle of a round pit of cave floor: a column of neodymium (scarlet below, azure above) with a ring platform held off the ground round it,
three bridges of scrap plate from the gates to the ring, rock islands hanging in the air over the pit, pylons on the rim, the cave floor heaved and scattered with ore."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from magnetic_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("magnetic", "flow_court_c")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 44, 11, 44, W); f(0, 1, 0, 44, 1, 44, R)
air(2, 2, 2, 42, 10, 42)
gate(E, "w", 22, 45); gate(E, "n", 22, 45); gate(E, "s", 22, 45); put_jigsaws(E, jig)
C = 22
# the spindle: shaft, scarlet lower half, azure upper half, a neutral band, a tesla head
f(C, 2, C, C, 10, C, CH); f(C - 1, 2, C - 1, C + 1, 4, C + 1, NS); f(C - 1, 8, C - 1, C + 1, 10, C + 1, NA); f(C - 1, 5, C - 1, C + 1, 7, C + 1, CH)
f(C, 5, C, C, 7, C, NEU)
for (dx, dz) in ((1, 0), (-1, 0), (0, 1), (0, -1)): s(C + dx, 6, C + dz, SCR if dx + dz < 0 else AZ)
s(C, 11, C, TESLA) if False else None
# the ring held off the ground: a platform at y=4 (foot 5) from r=5 to r=8, nothing under it but the field
for x in range(C - 9, C + 10):
    for z in range(C - 9, C + 10):
        r = math.hypot(x - C, z - C)
        if 4.6 <= r <= 8.3: s(x, 4, z, SC if (x + z) % 5 else NEU)
        if 7.4 <= r <= 8.3: s(x, 5, z, "iron_bars")
# three approaches: a strip of plate in the floor from each gate, then a flight of three steps up onto the ring
f(3, 1, 21, 10, 1, 23, SC); f(21, 1, 3, 23, 1, 10, SC); f(21, 1, 34, 23, 1, 41, SC)
for i in range(3):
    for zz in (21, 22, 23):
        s(11 + i, 2 + i, zz, ST + "[facing=east,half=bottom]"); f(11 + i, 2, zz, 11 + i, 1 + i, zz, R) if i else None
    for xx in (21, 22, 23):
        s(xx, 2 + i, 11 + i, ST + "[facing=south,half=bottom]"); f(xx, 2, 11 + i, xx, 1 + i, 11 + i, R) if i else None
        s(xx, 2 + i, 33 - i, ST + "[facing=north,half=bottom]"); f(xx, 2, 33 - i, xx, 1 + i, 33 - i, R) if i else None
# hanging islands over the pit
for (bx, by, bz, r, sd) in ((10, 7, 10, 2, 1), (34, 7, 10, 2, 2), (10, 7, 34, 2, 3), (34, 7, 34, 2, 4), (22, 9, 33, 2, 5)):
    boulder(E, bx, by, bz, r, sd)
# pylons on the rim, scarlet west azure east
for (x, z, n_) in ((4, 4, True), (4, 40, True), (40, 4, False), (40, 40, False), (4, 22, True) if False else (3, 14, True), (41, 30, False)):
    pole(E, x, z, 2, 9, n_)
for (x, y, z) in ((2, 5, 8), (2, 7, 36), (42, 4, 8), (42, 6, 38), (14, 3, 2), (30, 4, 42)): s(x, y, z, ORE)
markers(E, [(10, 2, 16, "white"), (34, 2, 16, "white"), (10, 2, 28, "light_gray"), (34, 2, 28, "light_gray"), (22, 2, 18, "black") if False else (16, 2, 22, "black"), (28, 2, 22, "gray"), (22, 2, 16, "cyan"), (22, 2, 28, "yellow")])
finish(E, OUT); print("saved", OUT)
