"""Magnetic / flow_entrance: THE WORKS GATE (29 x 12 x 29, gates W, N, S, E on 14). Start room.
Arrival at the magnet works: a cross of four arms (nine wide) meeting in a square pass. In the pass the polarity dial is inlaid in the floor: scarlet half west, azure half east, a neutral
core, and two pylons (scarlet NW, azure SE) at its corners that once held the field gate shut. West arm the gatekeepers' post (a table, a lectern board, barrels, a bunk of scrap plate);
north arm the tally wall (bars over a rack of rebar tallies, lamps, a barrel rack); east arm the carriers' bay (a cart of plate on a rail stub, ore sacks of barrels); south arm where the
cave came in: raw galena through the wall, spires, a drift of swarf over the sill.
Template: git show 07d331048:GroidWorld/.../magnetic/delve/flow_entrance.nbt. Run from GroidWorld/: python tools/rooms/magnetic_entrance.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from magnetic_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 29; C = 14
f(0, 0, 0, 28, 11, 28, W); f(0, 1, 0, 28, 1, 28, R)
def is_open(x, z): return (8 <= x <= 20 and 8 <= z <= 20) or (10 <= x <= 18 and 2 <= z <= 26) or (10 <= z <= 18 and 2 <= x <= 26)
for x in range(2, 27):
    for z in range(2, 27):
        if is_open(x, z):
            air(E, x, 2, z, x, 9, z); s(x, 10, z, R)
gate(E, "w", C, N); gate(E, "e", C, N); gate(E, "n", C, N); gate(E, "s", C, N)
f(1, 10, 1, 27, 11, 27, R)
# fat pylons replace the thin ones; ring of rails over the pass; cornice along the arms
# floor: scrap plate runners on the four axes, the polarity dial in the pass
for x in range(2, 27): s(x, 1, 14, SC) if abs(x - 14) > 5 else None
for z in range(2, 27): s(14, 1, z, SC) if abs(z - 14) > 5 else None
for (x0, z0, x1, z1) in ((11, 3, 17, 5), (11, 23, 17, 25), (3, 11, 5, 17), (23, 11, 25, 17)): f(x0, 1, z0, x1, 1, z1, PG)
for x in range(9, 20):
    for z in range(9, 20):
        r = math.hypot(x - 14, z - 14)
        if r <= 5.3: s(x, 1, z, PG)
        if 3.6 <= r <= 4.6: s(x, 1, z, SCR if x < 14 else (AZ if x > 14 else NEU))
        if r <= 1.6: s(x, 1, z, NEU)
s(14, 2, 14, NEU); s(14, 3, 14, TESLA + "[down=false]")
# the pylons at the pass's corners: fat piers (scarlet NW, azure SE, bare NE/SW) joined by a ring of rails with a trolley and a magnet over the dial
fat(E, 8, 8, 2, 8, 2, True, stripe=(3, 5)); fat(E, 19, 19, 2, 8, 2, False, stripe=(3, 5))
fat(E, 19, 8, 2, 8, 2, False, stripe=()); fat(E, 8, 19, 2, 8, 2, True, stripe=())
rib(E, 'x', 9, 9, 20, 9); rib(E, 'x', 20, 9, 20, 9); rib(E, 'z', 9, 10, 19, 9); rib(E, 'z', 20, 10, 19, 9)
rib(E, 'z', 14, 10, 19, 9); rib(E, 'x', 14, 10, 19, 9)
hoist(E, 14, 14, 9, 6, True)
# W arm: gatekeepers' post (x2..8, z10..18 walls): table, board, bunk, barrels
f(3, 2, 10, 5, 2, 10, GSL + "[type=bottom]"); s(3, 3, 10, "lectern[facing=east]") if False else None
f(2, 2, 11, 2, 2, 12, SC); s(2, 3, 11, SM)
f(2, 2, 16, 2, 2, 17, SC); s(2, 3, 16, SM)
for z in (11, 12): s(2, 2, z, SC)
s(3, 2, 16, GSL + "[type=bottom]"); s(3, 2, 17, GSL + "[type=bottom]"); s(2, 3, 17, SMAG + "[facing=east,powered=false]") if False else None
for z in (10, 18): s(4, 2, z, BARREL + "[facing=up,open=false]")
f(1, 6, 11, 1, 6, 17, RED)
# N arm: tally walls either side of the gate (rebar over bars), lamps, barrels
for xs in ((10, 11), (17, 18)):
    for x in xs:
        s(x, 2, 1, GSL + "[type=bottom]"); f(x, 3, 1, x, 6, 1, REBAR if x in (10, 18) else IRONB)
    f(xs[0], 7, 1, xs[1], 7, 1, RED if xs[0] == 10 else BLUE)
s(10, 2, 3, BARREL + "[facing=up,open=false]"); s(18, 2, 3, RBARREL + "[facing=up,open=false]")
# E arm: carriers' bay: a rail stub, a cart of plate, barrels
for x in range(21, 26): s(x, 2, 12, RAIL + "[shape=east_west]")
f(22, 2, 16, 23, 2, 16, SC); s(22, 3, 16, SC); s(23, 3, 16, RSC)
for (x, z) in ((25, 10), (25, 11), (25, 17), (25, 18)): s(x, 2, z, BARREL + "[facing=up,open=false]")
s(25, 3, 17, RBARREL + "[facing=up,open=false]")
f(27, 6, 11, 27, 6, 17, BLUE)
# S arm: the cave came in
f(10, 3, 27, 11, 6, 28, R); f(17, 3, 27, 18, 6, 28, R); f(10, 7, 27, 18, 9, 28, R)
for (x, y) in ((11, 5), (14, 7), (17, 4), (13, 8)): s(x, y, 27, ORE)
for x in (11, 13, 15, 17): drip(E, x, 26, 9, 2)
mound(E, {(11, 25): 2, (12, 25): 3, (13, 25): 2, (12, 24): 1, (16, 25): 2, (17, 25): 1, (16, 24): 1}, R, ORE)
for (x, z) in ((11, 24), (12, 24), (16, 25), (17, 24)): s(x, 2, z, SWARF)
# arm walls: footing and cornice, pilasters flush in the wall, rubble in the corners, lamps
for z in list(range(3, 8)) + list(range(21, 26)):
    for fx, face in ((9, "east"), (19, "west")):
        f(fx, 2, z, fx, 3, z, W); s(fx, 4, z, BST + "[facing=%s,half=bottom]" % face)
for x in list(range(3, 8)) + list(range(21, 26)):
    for fz, face in ((9, "south"), (19, "north")):
        f(x, 2, fz, x, 3, fz, W); s(x, 4, fz, BST + "[facing=%s,half=bottom]" % face)
for (x, z, nth) in ((9, 5, True), (19, 5, False), (9, 23, True), (19, 23, False), (5, 9, True), (5, 19, True), (23, 9, False), (23, 19, False)):
    f(x, 2, z, x, 8, z, pil(3)); s(x, 2, z, pil(1)); s(x, 8, z, pil(2)); s(x, 5, z, SCR if nth else AZ); s(x, 9, z, SC)
    lamp_wall(E, x + (1 if x == 9 else (-1 if x == 19 else 0)), 7, z + (1 if z == 9 else (-1 if z == 19 else 0)), "east" if x == 9 else ("west" if x == 19 else ("south" if z == 9 else "north")))
rubble(E, [(10, 3, 1), (10, 4, 2), (18, 3, 2), (18, 4, 1), (10, 25, 2), (18, 25, 1), (3, 10, 1), (3, 11, 2), (25, 17, 2), (25, 18, 1), (3, 18, 1), (4, 10, 1)])
barrels(E, [(11, 2, 3), (17, 2, 25), (3, 2, 12), (25, 2, 16)], True)
stack(E, 12, 3, 2, 2, 1, SC); stack(E, 15, 24, 2, 2, 1, RSC)
# roof spires and lamps
for (x, z, n) in ((12, 5, 2), (16, 7, 1), (4, 13, 2), (24, 15, 2), (12, 22, 1), (16, 21, 2), (7, 12, 1), (21, 12, 1)):
    drip(E, x, z, 9, n)
for (x, z) in ((6, 12), (22, 16), (12, 6), (16, 22), (10, 10), (18, 18)): hang(E, x, z, 9, 2)
markers(E, [(11, 2, 11, "white"), (17, 2, 17, "white"), (17, 2, 11, "light_gray"), (11, 2, 17, "light_gray"), (14, 2, 7, "black"), (14, 2, 21, "gray"), (7, 2, 14, "cyan"), (21, 2, 14, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
