"""Magnetic Caves / flow_court_b: THE SORTING FLOOR (35 x 13 x 35, gates W and E at z = 17).
Scrap is sorted by pole: a long overhead crane beam runs gate to gate carrying a magnet plate on chains, two bin walls (scarlet bins north, azure bins south), a middle
aisle of heaps drawn by hand, sorting benches of scrap plate, a chute from a hole in the north wall, the cave breaking in at the south-east."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from magnetic_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("magnetic", "flow_court_b")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 34, 12, 34, W); f(0, 1, 0, 34, 1, 34, R)
air(2, 2, 2, 32, 11, 32)
gate(E, "w", 17, 35); gate(E, "e", 17, 35); put_jigsaws(E, jig)
# crane: two end columns per side, a beam of scrap along x at y=10, a magnet plate on four chains over the middle
for z in (12, 22):
    for x in (6, 28): f(x, 2, z, x, 9, z, CH); s(x, 9, z, PG)
    f(6, 10, z, 28, 10, z, SM)
f(6, 10, 12, 6, 10, 22, SM); f(28, 10, 12, 28, 10, 22, SM)
f(14, 10, 17, 22, 10, 17, SM)
for (x, z) in ((16, 17), (20, 17), (14, 17), (22, 17)): f(x, 8, z, x, 9, z, "chain[axis=y]")
for x in range(15, 22): s(x, 7, 15, NS) if x < 18 else s(x, 7, 15, NA)
f(15, 7, 15, 21, 7, 19, SM); f(15, 7, 15, 17, 7, 19, NS); f(19, 7, 15, 21, 7, 19, NA); f(18, 7, 15, 18, 7, 19, NEU)
# bin walls: scarlet bins on the north, azure bins on the south; each bin a cell of scrap with an energized floor
for k, x in enumerate(range(5, 31, 5)):
    for (z, pole_, lit) in ((3, SCR, True), (31, AZ, False)):
        f(x, 2, z - (0 if z < 17 else 0), x + 3, 4, z + (1 if z < 17 else -1), SC)
        air(x + 1, 2, z + (1 if z < 17 else -2), x + 2, 3, z + (1 if z < 17 else -1)) if False else None
        s(x + 1, 4, z, pole_); s(x + 2, 4, z, pole_)
for x in range(5, 31, 5):
    for z in (3, 31):
        zz = z + (1 if z < 17 else -1)
        air(x + 1, 2, zz, x + 2, 3, zz); f(x + 1, 1, zz, x + 2, 1, zz, SCR if z < 17 else AZ)
        s(x + 1, 2, zz, SWARF) if False else None
# heaps in the aisle (hand drawn)
for (cx, cz, rr, h) in ((10, 11, 3, 3), (24, 11, 3, 2), (11, 24, 3, 2), (25, 24, 3, 3), (30, 29, 2, 2)):
    for x in range(cx - rr, cx + rr + 1):
        for z in range(cz - rr, cz + rr + 1):
            d = math.hypot(x - cx, z - cz) / rr
            if d <= 1 and g(x, 2, z) == "air":
                for y in range(2, 2 + int(h * (1 - d)) + 1): s(x, y, z, SC if (x + z) % 3 else SM)
# sorting benches
for (x1, x2, z) in ((9, 13, 15), (21, 25, 19)):
    f(x1, 2, z, x2, 2, z, SC); f(x1, 3, z, x2, 3, z, SL + "[type=bottom]")
# the chute: a hole in the north wall with scrap spilled below
air(16, 6, 2, 18, 8, 2); f(16, 9, 2, 18, 9, 2, SM)
for (x, z) in ((16, 3), (17, 3), (18, 3), (17, 4), (16, 4)): s(x, 2, z, SM); s(17, 3, 3, SC) 
# cave at the south-east
H = {26: (2, 1, 0), 27: (3, 2, 1), 28: (5, 4, 2), 29: (6, 5, 3), 30: (7, 6, 4), 31: (8, 7, 5), 32: (8, 7, 5)}
for z, hs in H.items():
    for i, h in enumerate(hs):
        for y in range(2, 2 + h): s(32 - i, y, z, ORE if (i + y + z) % 14 == 0 else R)
for (x, z) in ((30, 28), (31, 30)): s(x, 4, z, DRIP)
markers(E, [(10, 2, 8, "white"), (24, 2, 8, "white"), (10, 2, 27, "light_gray"), (24, 2, 28, "light_gray"), (8, 2, 17, "black"), (26, 2, 17, "gray"), (17, 2, 11, "cyan"), (17, 2, 24, "yellow")])
finish(E, OUT); print("saved", OUT)
