"""Toxic Caves / flow_court_c: THE PUMP STATION (45 x 12 x 45, gates W, N and S).
An acid reservoir with a cinder pump house on an island at its middle: three scrap-plate catwalks run from the gates to the house, one section dropped into the acid; a stair
up the east side of the house to its roof, a crane beam from the roof to the east wall with a drum on its cable; rock columns stand in the lake, sulfur crusts the
south-east shore, the outfall pipe in the north-east wall has stained the rock. Light only from acid, uranium and waste."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from toxic_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("toxic", "flow_court_c")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 44, 11, 44, W)
f(0, 1, 0, 44, 1, 44, R)
air(2, 2, 2, 42, 10, 42)
gate(E, "w", 22, 45); gate(E, "n", 22, 45); gate(E, "s", 22, 45)
put_jigsaws(E, jig)
# ---- the lake: acid at y=1 over acidic radrock; a shore ring of rock three wide, catwalks of scrap plate (flush with the shore)
f(5, 0, 5, 39, 0, 39, ACIDR); f(5, 1, 5, 39, 1, 39, ACID)
f(2, 1, 22, 21, 1, 22, SC) ; f(22, 1, 2, 22, 1, 21, SC); f(22, 1, 23, 22, 1, 42, SC)
for z in (21, 23):                                                   # rails along both edges of the west catwalk and the others, with gaps
    for x in range(4, 18):
        if x not in (10, 11, 12): s(x, 2, z, "iron_bars")
for x in (21, 23):
    for z in range(4, 18):
        if z not in (8, 9): s(x, 2, z, "iron_bars")
    for z in range(27, 41):
        if z not in (32, 33, 34): s(x, 2, z, "iron_bars")
# the dropped section of the south catwalk: plates sunk into the acid, rails hanging
for z in (32, 33, 34): s(22, 1, z, ACID)
s(22, 1, 32, RSP); s(22, 1, 34, RSP)
s(21, 2, 34, "iron_bars") if False else None
# ---- the pump house: 9 x 9, cinder walls 4 high with three door openings, a roof of scrap at y=6 with a hole
f(18, 1, 18, 26, 1, 26, R)
for x in range(18, 27):
    for z in range(18, 27):
        edge = x in (18, 26) or z in (18, 26)
        if edge: f(x, 2, z, x, 5, z, CIN)
air(21, 2, 18, 23, 4, 18); air(18, 2, 21, 18, 4, 23); air(21, 2, 26, 23, 4, 26)
f(18, 6, 18, 26, 6, 26, RSP); air(23, 6, 20, 25, 6, 22)
for (x, z) in ((18, 18), (26, 18), (18, 26), (26, 26)): f(x, 2, z, x, 5, z, CH)
# machinery inside: tanks, pipes, a pump on the floor, a drum, uranium
s(20, 2, 20, "cauldron"); s(21, 2, 20, "cauldron"); s(24, 2, 20, BARREL + "[facing=up]"); s(24, 3, 20, BARREL + "[facing=up]")
f(20, 2, 24, 20, 4, 24, RS); f(21, 2, 24, 24, 2, 24, RS); f(24, 2, 24, 24, 4, 24, RS)
s(22, 4, 22, "chain[axis=y]") if False else None
f(22, 3, 22, 22, 4, 22, ROD + "[axis=y]") if False else None
s(22, 2, 22, URB); s(22, 3, 22, ROD + "[axis=y]"); s(22, 4, 22, ROD + "[axis=y]")
s(25, 2, 25, WASTE); s(24, 2, 25, WASTE)
# the roof stair on the east side: climbs north, foot 2 -> 7
for i, z in enumerate(range(26, 20, -1)):
    s(27, 2 + i, z, ST + "[facing=south,half=bottom]") if False else None
for i in range(5):
    z = 26 - i
    s(27, 2 + i, z, ST + "[facing=south,half=bottom]")
    if i: f(27, 2, z, 27, 1 + i, z, R)
f(27, 6, 21, 27, 6, 21, RSP)
f(27, 6, 22, 27, 6, 25, "air") if False else None
for z in range(21, 26): s(27, 7, z, "iron_bars") if z != 22 else None
for x in range(18, 27): s(x, 7, 18, "iron_bars"); s(x, 7, 26, "iron_bars") if x != 27 else None
# ---- the crane: a beam from the roof to the east wall, cable and drum
f(27, 9, 22, 42, 9, 22, RS)
f(36, 8, 22, 36, 6, 22, "chain[axis=y]"); s(36, 5, 22, DRUM + "[facing=up]")
f(26, 7, 20, 26, 9, 20, CH) if False else None
f(18, 7, 22, 26, 7, 22, "air") if False else None
f(26, 7, 22, 26, 9, 22, CH)
# ---- rock columns in the lake, one with a rusted collar; lights hung from the roof
for (x, z) in ((10, 10), (10, 34), (34, 10), (34, 34), (14, 28), (30, 16)):
    f(x, 1, z, x, 10, z, CH); s(x, 1, z, R)
    f(x, 4, z, x, 4, z, RS)
for (x, z) in ((16, 16), (28, 28), (16, 28), (28, 16), (8, 22), (36, 22)):
    f(x, 8, z, x, 10, z, "chain[axis=y]"); f(x, 6, z, x, 7, z, ROD + "[axis=y]")
# ---- sulfur shore, south-east, and the stained outfall in the north-east wall
for (x, z) in ((36, 36), (37, 35), (38, 37), (35, 38), (39, 34)):
    s(x, 2, z, A + "sulfur_cluster[facing=up]")
for (x, z) in ((37, 36), (36, 37), (38, 36)): s(x, 2, z, A + "sulfur")
f(40, 2, 38, 42, 3, 40, R)
f(41, 6, 3, 42, 6, 3, RS); f(42, 6, 3, 42, 6, 8, RS); s(42, 5, 8, "iron_bars"); s(42, 4, 8, "iron_bars")
for y in range(2, 5): s(42, y, 9, WASTE if y < 4 else ACID)
f(41, 2, 5, 42, 2, 11, ACIDR); f(41, 1, 5, 42, 1, 11, ACID) if False else None
for (x, y, z) in ((43, 5, 6), (43, 7, 9), (2, 6, 36), (2, 4, 6)): s(x, y, z, ORE)
# fallen rock and drums on the shore
for (x, z) in ((3, 40), (4, 41), (40, 4), (3, 4)): s(x, 2, z, DRUM + "[facing=up]")
s(4, 2, 40, R); s(40, 2, 3, SL + "[type=bottom]")
markers(E, [(6, 2, 22, "white"), (22, 2, 6, "white"), (3, 2, 12, "light_gray"), (41, 2, 14, "light_gray"), (3, 2, 34, "black"), (41, 2, 30, "gray"), (22, 2, 38, "cyan"), (13, 2, 22, "yellow")])
finish(E, OUT)
print("saved", OUT)
