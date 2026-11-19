"""Magnetic Caves / flow_entrance: THE WORKS GATE (29 x 12 x 29, doors W, N, E, S).
Where the magnet works let people in: a ring road round a field-stone (a neodymium boulder held up by two coils at the centre, scarlet and azure halves), a guard hut in the
north-east with a barred window and a log bench, a turnstile of bars at each of the east and west doors, pylon lintels (scarlet west and north, azure east and south), scrap heaps,
and the cave pushing in at the south-west."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from magnetic_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("magnetic", "flow_entrance")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 28, 11, 28, W); f(0, 1, 0, 28, 1, 28, R)
air(2, 2, 2, 26, 10, 26)
for sd in "nsew": gate(E, sd, 14, 29)
put_jigsaws(E, jig)
C = 14
# the field-stone: a lump held between a coil plate in the roof and one in the floor
boulder(E, C, 6, C, 2, 7, NS if False else R)
f(C - 1, 9, C - 1, C + 1, 10, C + 1, NS); f(C - 1, 1, C - 1, C + 1, 1, C + 1, NA); f(C, 2, C, C, 3, C, "air")
f(C, 9, C, C, 10, C, NEU)
for dx in range(-3, 4):
    for dz in range(-3, 4):
        r = math.hypot(dx, dz)
        if 3.2 <= r <= 4.2: s(C + dx, 1, C + dz, SCR if dx + dz < 0 else AZ)
# the guard hut (north-east): 5 x 5, a roof, a door gap west, barred window, a bench
for x in range(19, 25):
    for z in range(4, 9):
        if x in (19, 24) or z in (4, 8): f(x, 2, z, x, 4, z, SC)
f(18, 5, 3, 25, 5, 9, SM); air(20, 2, 8, 20, 3, 8) if False else None
air(19, 2, 6, 19, 3, 6)
for z in (5, 7): s(24, 3, z, "iron_bars"); s(24, 4, z, "iron_bars")
f(21, 2, 5, 23, 2, 5, SL + "[type=bottom]") if False else s(22, 2, 5, SL + "[type=bottom]")
s(23, 2, 7, BARREL + "[facing=up]"); s(21, 2, 7, ST + "[facing=north,half=bottom]")
# turnstiles at the west and east doors: a post and a cross of bars
for (x, n_) in ((6, True), (22, False)):
    f(x, 2, 14, x, 4, 14, CH); s(x, 2, 14, NS if n_ else NA)
    for dz in (-1, 1): s(x, 3, 14 + dz, "iron_bars")
    for dx in (-1, 1): s(x + dx, 3, 14, "iron_bars")
# pylons at the corners
for (x, z, n_) in ((3, 3, True), (25, 25, False), (3, 25, True), (25, 3, False)):
    pole(E, x, z, 2, 8, n_); s(x, 9, z, TESLA)
# scrap heaps and the cave at the south-west
for (cx, cz, rr, h) in ((7, 8, 2, 2), (22, 20, 2, 2), (8, 21, 2, 2)):
    for x in range(cx - rr, cx + rr + 1):
        for z in range(cz - rr, cz + rr + 1):
            d = math.hypot(x - cx, z - cz) / rr
            if d <= 1 and g(x, 2, z) == "air":
                for y in range(2, 2 + int(h * (1 - d)) + 1): s(x, y, z, SC if (x + z) % 3 else SM)
H = {21: (3, 2, 1, 0), 22: (4, 3, 2, 1), 23: (6, 5, 3, 2), 24: (7, 6, 4, 2), 25: (8, 7, 5, 3), 26: (8, 7, 6, 3)}
for z, hs in H.items():
    for i, h in enumerate(hs):
        for y in range(2, 2 + h): s(2 + i, y, z, ORE if (i + y + z) % 13 == 0 else R)
for (x, z) in ((3, 24), (4, 25)): s(x, 7, z, DRIP)
markers(E, [(10, 2, 5, "white"), (18, 2, 23, "white"), (5, 2, 14, "light_gray"), (23, 2, 14, "light_gray"), (10, 2, 18, "black"), (18, 2, 10, "gray"), (14, 2, 7, "cyan"), (14, 2, 21, "yellow")])
finish(E, OUT); print("saved", OUT)
