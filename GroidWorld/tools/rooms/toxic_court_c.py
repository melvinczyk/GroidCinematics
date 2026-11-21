"""Toxic / flow_court_c: THE PUMP STATION (45 x 12 x 45, gates W, N and S, middle of each wall). Miniboss court. v2.
An acid reservoir filling the hall, with the pump house on an island at its middle (cinder building, door gap in the south wall, barred windows, a roof of rusted plate with a hole, pumps
and pipe inside). Three plate catwalks, flush with the shore, run from the gates to the island: the west one has dropped under the acid in the middle (wade it or go round by the north and south
walks). A flight of cinder stairs climbs the east side of the house to its roof deck; a crane beam runs from the roof to the east wall, a waste drum on its chain. Rock columns stand in
the lake (two reach the roof), sulfur crusts the south-east shore, the outfall pipe in the north-east wall has stained the rock. Light: acid, uranium rods on rails, ore in the walls.
Template: git show 07d331048:GroidWorld/.../toxic/delve/flow_court_c.nbt. Run from GroidWorld/: python tools/rooms/toxic_court_c.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from toxic_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 45; C = 22
f(0, 0, 0, 44, 11, 44, R); f(0, 1, 0, 44, 1, 44, R)
air(E, 2, 2, 2, 42, 9, 42); f(2, 10, 2, 42, 10, 42, R); f(1, 10, 1, 43, 11, 43, R)
gate(E, "w", C, N); gate(E, "n", C, N); gate(E, "s", C, N)
rect_walls(E, 2, 42, 2, 42, 8, pz=(8, 15, 29, 36), px=(8, 15, 29, 36), gaps=[("x", 22), ("z", 22)])
ground(E, [(5, 5, 4, 4, TUFF), (39, 5, 4, 3, ACIDR), (5, 39, 4, 3, GRAVEL), (39, 39, 5, 4, TUFF), (22, 4, 3, 1, GRAVEL)])
# ---- the lake: x8..36, z8..36 acid over acidic radrock, except the island and the catwalks
def island(x, z): return abs(x - 22) + abs(z - 22) <= 11 and max(abs(x - 22), abs(z - 22)) <= 8
for x in range(8, 37):
    for z in range(8, 37):
        if island(x, z): continue
        s(x, 0, z, ACIDR); s(x, 1, z, ACID)
for x in range(7, 37):
    for z in (21, 22, 23): pass
# catwalks 3 wide, flush: west (x7..14), north (z7..14), south (z30..36)
for x in range(7, 15):
    for z in (21, 22, 23): s(x, 1, z, RSP if x < 9 or x > 11 else ACID); s(x, 0, z, RSP) if 9 <= x <= 11 else None
for z in range(7, 15):
    for x in (21, 22, 23): s(x, 1, z, RSP)
for z in range(30, 37):
    for x in (21, 22, 23): s(x, 1, z, RSP)
for x in (9, 10, 11):
    for z in (21, 22, 23): s(x, 0, z, RSP)
# ---- rock columns in the lake (base on the lake floor), two to the roof
def column(x, z, h, w=1):
    for dx in range(w):
        for dz in range(w): f(x + dx, 0, z + dz, x + dx, h, z + dz, R)
column(13, 13, 9, 2); column(30, 30, 9, 2); column(31, 13, 5, 2); column(13, 30, 4, 1); column(30, 19, 3, 1); column(14, 26, 5, 1)
for (x, z) in ((14, 13), (13, 14)): pass
# ---- the island: radrock, a ring of acid-stained rock at its foot
for x in range(12, 33):
    for z in range(12, 33):
        if island(x, z): s(x, 1, z, R)
ground(E, [(22, 22, 9, 9, ACIDR)]) if False else None
# ---- the pump house: cinder walls 18..26, door gap south, barred windows, a patched plate roof
f(18, 2, 18, 26, 6, 18, CIN); f(18, 2, 26, 26, 6, 26, CIN); f(18, 2, 18, 18, 6, 26, CIN); f(26, 2, 18, 26, 6, 26, CIN)
f(21, 2, 26, 23, 5, 26, "air"); f(20, 6, 26, 24, 6, 26, W)
for z in (20, 22, 24): f(18, 4, z, 18, 5, z, IRONB)
for x in (20, 24): f(x, 4, 18, x, 5, 18, IRONB)
f(26, 4, 20, 26, 5, 20, IRONB)
for x in (18, 22, 26): f(x, 2, 18, x, 6, 18, CH) if False else None
f(18, 7, 18, 26, 7, 26, RSP)
for (x, z) in ((20, 20), (21, 20), (21, 21), (25, 24), (24, 24)): s(x, 7, z, "air")
f(18, 6, 18, 26, 6, 18, W); f(18, 6, 26, 19, 6, 26, W); f(25, 6, 26, 26, 6, 26, W)
# pumps inside: two cinder housings with a rod, pipe runs of plate to the lake
for x in (20, 24):
    f(x, 2, 21, x + 1, 3, 22, CIN); s(x, 4, 21, ROD + "[axis=y]") if False else None; f(x, 4, 21, x, 5, 21, ROD + "[axis=y]")
f(20, 2, 24, 24, 2, 24, RSP); drums(E, [(19, 2, 25), (25, 2, 25)]); s(23, 2, 19, ORE)
f(18, 3, 22, 18, 3, 22, RS) if False else None
# the stair up the east side: six steps, z26..21, last at the roof's level
for i, (y, z) in enumerate(zip(range(2, 8), range(26, 20, -1))):
    f(27, 2, z, 27, y - 1, z, CIN) if y > 2 else None
    s(27, y, z, CINS + "[facing=north,half=bottom]")
f(27, 7, 20, 27, 7, 20, RSP) if False else None
# the roof deck: bars on the south and west edges, a post for the crane beam
for z in range(19, 27): s(18, 8, z, IRONB) if z % 2 else None
for x in range(19, 27): s(x, 8, 26, IRONB) if x % 2 else None
f(26, 8, 22, 26, 9, 22, CIN)
rib(E, "x", 22, 27, 37, 9); f(31, 6, 22, 31, 8, 22, CHAIN); s(31, 5, 22, DRUM + "[facing=up]")
# ---- rods on rails over the shore (light), stalactites, outfall in the north-east wall
rib(E, "x", 5, 5, 39, 9); rib(E, "x", 39, 5, 39, 9)
for x in (10, 16, 28, 34): rod(E, x, 5, 9, 2); rod(E, x, 39, 9, 2)
for (x, z) in ((5, 12), (5, 32), (39, 12), (39, 32)): pier(E, x - 0, z, 2, 8, 2, (x + z) % 2 == 0)
f(40, 4, 38, 42, 6, 38, RS); f(41, 5, 37, 41, 5, 37, "air") if False else None
f(40, 2, 41, 42, 4, 42, ACIDR)
for (x, y, z) in ((43, 6, 12), (43, 5, 14), (43, 7, 30), (1, 6, 12), (1, 5, 32), (22, 5, 43), (9, 6, 1)): s(x, y, z, ORE)
# sulfur crust SE shore and rubble, outcrops at corners
sulfur(E, [(38, 38), (39, 37), (40, 39), (37, 40), (41, 36), (36, 41)])
for k, (x, z) in enumerate(((4, 4), (39, 4), (4, 38), (38, 38))): outcrop(E, x, z, k)
rubble(E, [(3, 14, 1), (3, 15, 2), (3, 30, 2), (4, 31, 1), (41, 20, 1), (41, 21, 2), (41, 26, 1), (14, 3, 1), (30, 41, 2), (31, 41, 1)])
drums(E, [(6, 2, 18), (6, 2, 19), (6, 3, 18), (38, 2, 24), (38, 2, 25)]); barrels(E, [(8, 2, 3), (9, 2, 3), (36, 2, 41)])
spill(E, [(4, 20), (5, 20), (4, 21)]) if False else None
for (x, z, n) in ((8, 8, 2), (36, 8, 3), (8, 36, 2), (36, 36, 2), (22, 5, 1), (5, 22, 2), (39, 22, 2), (22, 40, 3), (16, 16, 2), (28, 28, 2)): drip(E, x, z, 9, n)
markers(E, [(12, 2, 5, "white"), (32, 2, 5, "white"), (12, 2, 40, "light_gray"), (32, 2, 40, "light_gray"), (22, 2, 14, "black"), (5, 2, 14, "gray"), (39, 2, 22, "cyan"), (22, 2, 31, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
