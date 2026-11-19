"""Magnetic Caves / flow_court: THE LODESTONE YARD (39 x 14 x 39, gates N and S on x = 19).
A magnet works' yard with the cave breaking in: two poles, scarlet pad on the west and azure pad on the east (neodymium centres, energized rings), four pylons with tesla
bulbs at the corners, five boulders held off the floor by magnet plates in the roof (cover you can walk under), scrap heaps, ore seams, drips of galena from the roof."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from magnetic_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("magnetic", "flow_court")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 38, 13, 38, W); f(0, 1, 0, 38, 1, 38, R)
air(2, 2, 2, 36, 12, 36)
gate(E, "n", 19, 39); gate(E, "s", 19, 39); put_jigsaws(E, jig)
# the two pads: a round pad of packed galena, a neodymium heart, an energized ring
for (cx, cz, heart, ring) in ((9, 19, NS, SCR), (29, 19, NA, AZ)):
    for x in range(cx - 5, cx + 6):
        for z in range(cz - 5, cz + 6):
            r = math.hypot(x - cx, z - cz)
            if r <= 4.6: s(x, 1, z, PG)
            if 3.2 <= r <= 4.0: s(x, 1, z, ring)
            if r <= 1.5: s(x, 1, z, heart)
    s(cx, 2, cz, heart); s(cx, 3, cz, TESLA)
# pylons at the corners and between the pads and the gates
for (x, z, north) in ((4, 4, True), (34, 4, False), (4, 34, True), (34, 34, False), (9, 9, True), (29, 29, False)):
    pole(E, x, z, 2, 10, north); s(x, 11, z, TESLA)
# boulders held off the floor by plates in the roof: plate, field gap, rock
for (bx, by, bz, r, sd, north) in ((14, 6, 12, 2, 1, True), (24, 7, 14, 2, 2, False), (19, 8, 24, 3, 3, True), (13, 6, 28, 2, 4, True), (26, 6, 29, 2, 5, False)):
    boulder(E, bx, by, bz, r, sd)
    f(bx - 1, 11, bz - 1, bx + 1, 12, bz + 1, NS if north else NA)
    f(bx, 10, bz, bx, 11, bz, SCR if north else AZ)
# scrap heaps in the corners (hand-drawn humps)
for (cx, cz, rr, h) in ((6, 31, 3, 3), (32, 7, 3, 3), (7, 7, 2, 2), (31, 31, 2, 2)):
    for x in range(cx - rr, cx + rr + 1):
        for z in range(cz - rr, cz + rr + 1):
            d = math.hypot(x - cx, z - cz) / rr
            if d <= 1 and g(x, 2, z) == "air":
                for y in range(2, 2 + int(h * (1 - d)) + 1): s(x, y, z, SC if (x + y + z) % 3 else SM)
# ore seams and a patch of swarf by the north gate
for (x, y, z) in ((2, 5, 12), (2, 7, 26), (36, 4, 10), (36, 6, 28), (12, 3, 36), (26, 4, 2)): s(x, y, z, ORE)
markers(E, [(14, 2, 16, "white"), (24, 2, 22, "white"), (15, 2, 30, "light_gray"), (25, 2, 10, "light_gray"), (19, 2, 14, "black"), (19, 2, 30, "gray"), (9, 2, 26, "cyan"), (29, 2, 12, "yellow")])
finish(E, OUT); print("saved", OUT)
