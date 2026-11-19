"""Toxic Caves / flow_court_b: THE CONTROL ROOM (35 x 13 x 35, gates W and E at z = 17).
The plant's control hall: four rows of console desks (cinder bases, lamps, lecterns), the supervisors' booth raised on the north side behind a long barred window
(two panes smashed) with a stair at its east end, a status board of lamps and fuel gauges on the west wall, ductwork along the east wall, hanging uranium rods on
chains; in the north-east a ceiling pipe has burst: waste drips into a puddle of acid among fallen drums. Light only from uranium, acid, waste and the board."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from toxic_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("toxic", "flow_court_b")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 34, 12, 34, W)
f(0, 1, 0, 34, 1, 34, R)
air(2, 2, 2, 32, 11, 32)
gate(E, "w", 17, 35); gate(E, "e", 17, 35)
put_jigsaws(E, jig)
# ---- supervisors' booth: platform y=2..4 (foot 5), window of bars at z=8, a roof, stair at the east end, consoles and a chair
f(8, 2, 2, 26, 4, 7, CIN)
f(8, 5, 2, 26, 8, 2, "air") if False else None
air(9, 5, 3, 25, 8, 7)
f(8, 9, 2, 26, 9, 8, W)
f(8, 5, 8, 26, 8, 8, "iron_bars")
for x in (8, 12, 16, 20, 24, 26): f(x, 5, 8, x, 8, 8, CH)
for (x, y) in ((11, 6), (11, 7), (14, 7), (21, 5), (21, 6), (22, 6)): s(x, y, 8, "air")
for i, x in enumerate((29, 28, 27)):
    for z in (4, 5):
        s(x, 2 + i, z, ST + "[facing=east,half=bottom]")
        if i: f(x, 2, z, x, 1 + i, z, R)
for x in range(10, 25, 3):
    s(x, 5, 6, "lectern[facing=south,has_book=false]"); s(x, 5, 4, "redstone_lamp[lit=%s]" % ("true" if x in (13, 22) else "false"))
s(17, 5, 5, ST + "[facing=north,half=bottom]")
f(9, 5, 3, 9, 8, 3, "air")
s(24, 5, 3, WASTE); s(25, 5, 3, DRUM + "[facing=up]")
s(17, 8, 4, "chain[axis=y]") if False else None
# ---- the console desks: four rows, cinder base, slab top, lamps and lecterns
for (x1, x2, z) in ((6, 10, 12), (24, 28, 12), (6, 10, 22), (24, 28, 22)):
    f(x1, 2, z, x2, 2, z, CIN); f(x1, 3, z, x2, 3, z, CINL + "[type=bottom]")
    for x in range(x1, x2 + 1):
        s(x, 4, z, "redstone_lamp[lit=%s]" % ("true" if (x * 3 + z) % 7 < 2 else "false")) if x % 2 == 0 else s(x, 4, z, "lectern[facing=%s,has_book=false]" % ("north" if z < 17 else "south"))
    s(x1 + 2, 2, z + (1 if z < 17 else -1), "stone_brick_stairs[facing=%s,half=bottom]" % ("north" if z < 17 else "south"))
# a desk knocked over, a chair on its side
s(28, 2, 27, CIN); s(27, 2, 27, CINL + "[type=bottom]"); s(26, 2, 28, "stone_brick_stairs[facing=east,half=bottom]")
# ---- the status board on the west wall (bays either side of the gate), fuel gauges of uranium
for (z1, z2) in ((9, 14), (20, 25)):
    f(2, 3, z1, 2, 9, z2, SC)
    for z in range(z1, z2 + 1, 2):
        for y in (4, 6, 8): s(2, y, z, "redstone_lamp[lit=%s]" % ("true" if (z * 5 + y) % 11 < 3 else "false"))
for z in (11, 22): f(3, 3, z, 3, 7, z, ROD + "[axis=y]") if False else None
for z in (10, 12, 21, 23): f(2, 3, z + 0, 2, 3, z, ROD + "[axis=y]")
for z in (10, 21): f(2, 5, z, 2, 5, z, ROD + "[axis=y]")
# ---- ductwork on the east wall, bars and scrap, one run broken and hanging
f(32, 8, 3, 32, 9, 14, RS); f(32, 8, 20, 32, 9, 31, RS)
f(31, 8, 3, 31, 8, 8, "iron_bars"); f(32, 3, 26, 32, 7, 26, RS); s(32, 8, 26, RS)
for z in (14, 20): s(32, 9, z, "air")
s(32, 8, 14, "air"); s(32, 7, 14, RSP) if False else None
# ---- columns and beams, hanging rods
for (x, z) in ((12, 13), (22, 13), (12, 21), (22, 21)):
    f(x, 2, z, x, 10, z, CH); s(x, 2, z, W)
for z in (13, 21):
    f(12, 11, z, 22, 11, z, CH if False else RS)
for x in (12, 22): f(x, 11, 13, x, 11, 21, RS)
for (x, z) in ((17, 13), (17, 21), (7, 17), (27, 17)):
    f(x, 9, z, x, 11, z, "chain[axis=y]"); f(x, 7, z, x, 8, z, ROD + "[axis=y]")
# ---- the burst pipe, north-east: a pipe stub, waste dripping, an acid puddle, fallen drums
f(29, 9, 10, 29, 11, 10, "iron_bars"); s(29, 8, 10, WASTE)
f(28, 1, 11, 30, 1, 13, ACID); f(28, 0, 11, 30, 0, 13, ACIDR); f(29, 1, 10, 29, 1, 10, ACID); s(29, 0, 10, ACIDR)
for (x, z, k) in ((27, 11, "u"), (31, 12, "u"), (28, 14, "s"), (31, 14, "u"), (26, 13, "u")):
    s(x, 2, z, DRUM + ("[facing=up]" if k == "u" else "[facing=west]"))
s(31, 3, 12, DRUM + "[facing=up]"); s(27, 3, 11, DRUM + "[facing=up]")
for (x, z) in ((30, 15), (29, 14)): s(x, 2, z, WASTE)
s(31, 6, 11, ORE); s(32, 5, 12, ORE)
markers(E, [(10, 2, 9, "white"), (24, 2, 30, "white"), (10, 2, 28, "light_gray"), (28, 2, 28, "light_gray"), (17, 2, 7, "black") if False else (17, 2, 10, "black"), (16, 2, 25, "gray"), (6, 2, 17, "cyan"), (28, 2, 17, "yellow")])
finish(E, OUT)
print("saved", OUT)
