"""Toxic / flow_boss: THE REACTOR HALL (71 x 28 x 71, gate S on x = 35). Boss room of the flow floors. v2.
A cooling hall round the reactor vessel. The vessel (a cinder shell banded with chiseled radrock, a core of uranium blocks glowing through bar windows, a slab dome) stands on an island in a
moat of acid, reached by four three-wide plate bridges flush with the floor. The fighting floor is the broad ring outside the moat. Three cooling tanks (cinder cisterns of acid, rusted rims,
ladders) stand at the corners; the north-west is the crater since the accident (a rock rim, a pool of waste). A control deck runs along the north wall on cinder piers, reached by two
stair flights at its ends, with a bench of consoles (cinder, slanted panel, uranium dials) and bars along its edge. A rusted truss roof (ribs on three piers over the floor, rods hung
from the crossings) is the light. Heaps of waste drums and rubble at the walls.
Template: git show 07d331048:GroidWorld/.../toxic/delve/flow_boss.nbt. Run from GroidWorld/: python tools/rooms/toxic_boss.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from toxic_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 71; C = 35
f(0, 0, 0, 70, 27, 70, R); f(0, 1, 0, 70, 1, 70, R)
air(E, 2, 2, 2, 68, 22, 68); f(2, 23, 2, 68, 23, 68, R); f(1, 23, 1, 69, 27, 69, R)
gate(E, "s", C, N)
rect_walls(E, 2, 68, 2, 68, 20, pz=(10, 20, 50, 60), px=(10, 20, 50, 60), gaps=[("z", 35)])
ground(E, [(12, 56, 6, 5, TUFF), (58, 12, 6, 5, ACIDR), (60, 58, 6, 5, GRAVEL), (35, 62, 8, 3, GRAVEL), (8, 35, 3, 7, ACIDR), (62, 35, 3, 6, TUFF), (35, 8, 8, 2, GRAVEL)])
# ---- the moat (r 8..13, acid over acidic radrock), four plate bridges flush with the floor (x or z in 34..36)
for x in range(20, 51):
    for z in range(20, 51):
        r = math.hypot(x - C, z - C)
        if 8.0 <= r <= 13.4:
            s(x, 0, z, ACIDR); s(x, 1, z, ACID)
            if abs(x - C) <= 1 or abs(z - C) <= 1: s(x, 1, z, RSP)
        elif r < 8.0: s(x, 1, z, R)
f(34, 1, 40, 36, 1, 69, SC)
for x in range(20, 51):
    for z in range(20, 51):
        r = math.hypot(x - C, z - C)
        if 13.4 < r <= 15.0 and g(x, 1, z) == R: s(x, 1, z, ACIDR if (x + z) % 2 else R) if False else None
# ---- the vessel: cinder shell r<=6 to y=12 banded with chiseled radrock, uranium core r<=3 seen through bar windows, a slab dome
for x in range(C - 7, C + 8):
    for z in range(C - 7, C + 8):
        r = math.hypot(x - C, z - C)
        if r <= 6.4:
            for y in range(2, 13):
                if r >= 5.3: s(x, y, z, CH if y % 4 == 2 else CIN)
                elif r <= 3.2: s(x, y, z, URB if (x + y + z) % 3 else CIN)
                else: s(x, y, z, "air") if False else s(x, y, z, CIN)
            if r <= 5.4: s(x, 13, z, CINL + "[type=bottom]") if r > 3.4 else s(x, 13, z, CIN)
for (dx, dz) in ((-6, 0), (6, 0), (0, -6), (0, 6)):
    f(C + dx, 4, C + dz, C + dx, 9, C + dz, IRONB)
    f(C + dx // 2 * 0 + (-1 if dx else 0) * 0, 4, C, C, 4, C, CIN) if False else None
for (dx, dz) in ((-5, -4), (-5, 4), (5, -4), (5, 4), (-4, -5), (4, -5), (-4, 5), (4, 5)):
    f(C + dx, 3, C + dz, C + dx, 11, C + dz, ROD + "[axis=y]")
f(C - 1, 14, C - 1, C + 1, 15, C + 1, CIN); s(C, 16, C, ROD + "[axis=y]")
# ---- cooling tanks at three corners (NE, SW, SE), 8x8, rim 4; the NW is the crater
for (tx, tz) in ((58, 6), (6, 58), (58, 58)): tank(E, tx, tz, 8, 8, 4)
for (tx, tz) in ((58, 6), (6, 58), (58, 58)):
    for y in range(2, 6): s(tx + 3, y, tz - 1 if tz < 20 else tz - 1, SCAF + "[bottom=%s]" % ("true" if y == 2 else "false")) if g(tx + 3, y, tz - 1) == "air" else None
# the crater NW: a rock rim, a pool of waste in a hollow
for x in range(4, 22):
    for z in range(4, 22):
        r = math.hypot(x - 12, z - 12)
        if r <= 4.2: s(x, 1, z, WASTE) if r <= 3.3 else s(x, 1, z, ACIDR)
        elif r <= 6.5 and g(x, 2, z) == "air":
            h = 3 if r <= 5.2 else 1
            for y in range(2, 2 + h): s(x, y, z, R if (x * 3 + z + y) % 7 else ORE)
            s(x, 2 + h, z, SL + "[type=bottom]")
for (x, z) in ((12, 18), (13, 18), (9, 18), (18, 12), (18, 13), (18, 9)): s(x, 2, z, "air")
# ---- the control deck along the north wall: plate at y=6, cinder piers, bars along the edge, two stair flights at the ends, a bench of consoles
f(25, 6, 3, 45, 6, 9, RSP)
for x in (25, 31, 38, 45):
    for z in (3, 9): f(x, 2, z, x, 5, z, CIN)
for x in range(25, 46):
    if x not in (25, 45): s(x, 7, 9, IRONB)
for z in range(4, 9): s(25, 7, z, IRONB) if z != 6 else None
for x in (27, 31, 35, 39, 43): f(x, 7, 3, x + 2, 7, 3, CINL + "[type=bottom]") if False else None
for x0 in (27, 31, 36, 40):
    f(x0, 7, 4, x0 + 2, 7, 4, CINL + "[type=bottom]"); f(x0, 8, 4, x0 + 2, 8, 4, CINS + "[facing=south,half=bottom]"); s(x0 + 1, 9, 3, ORE)
drums(E, [(43, 7, 7), (44, 7, 7)]); s(26, 7, 7, RBARREL + "[facing=up,open=false]")
for fx in (24, 46):
    for i, (y, z) in enumerate(zip(range(2, 7), range(9, 4, -1))):
        if y > 2: f(fx, 2, z, fx, y - 1, z, CIN)
        s(fx, y, z, CINS + "[facing=north,half=bottom]")
    f(fx, 2, 10, fx, 2, 10, W) if False else None
# ---- truss roof: ribs along z and x on piers, rods on chains from the crossings
for (x, z) in ((14, 56), (56, 14), (56, 56)): pier(E, x, z, 2, 20, 2)
pier(E, 14, 25, 2, 20, 2, True)
for v in (14, 35, 56): rib(E, "z", v, 4, 66, 21); rib(E, "x", v, 4, 66, 21)
for x in (14, 35, 56):
    for z in (14, 35, 56): rod(E, x, z, 21, 3)
for (x, z) in ((25, 14), (45, 14), (14, 45), (56, 45), (25, 56), (45, 56)): rod(E, x, z, 21, 2) if g(x, 21, z) == RSP else None
# ---- watch posts, outcrops, rubble, drum heaps round the walls
for (x, z) in ((6, 28), (62, 28)): watchpost(E, x, z, 7)
for k, (x, z) in enumerate(((4, 36), (66, 38), (28, 66), (44, 66), (4, 50), (66, 52), (66, 20), (20, 4))): outcrop(E, x, z, k)
rubble(E, [(3, 30, 2), (3, 31, 1), (67, 30, 2), (67, 31, 1), (3, 40, 1), (67, 42, 2), (24, 67, 1), (46, 67, 2), (52, 4, 1), (4, 24, 1)])
for (x, z) in ((6, 44), (63, 44), (50, 66)):
    drums(E, [(x, 2, z), (x + 1, 2, z), (x, 2, z + 1), (x, 3, z)])
barrels(E, [(8, 2, 66), (9, 2, 66), (61, 2, 66), (62, 2, 66)])
spill(E, [(30, 62), (31, 62), (30, 63), (40, 4), (41, 4), (40, 5)])
sulfur(E, [(64, 64), (65, 63), (63, 65), (4, 64), (5, 63)])
for (x, y, z) in ((1, 8, 20), (1, 10, 50), (69, 8, 24), (69, 10, 46), (20, 8, 69), (50, 8, 69), (35, 12, 1), (20, 12, 1), (50, 12, 1)): s(x, y, z, ORE)
for (x, z, n) in ((8, 8, 3), (62, 8, 3), (8, 62, 3), (62, 62, 3), (35, 20, 2), (20, 35, 2), (50, 35, 2), (35, 50, 2), (26, 26, 2), (44, 44, 2), (26, 44, 2), (44, 26, 2), (35, 6, 2), (35, 64, 2)):
    drip(E, x, z, 22, n)
markers(E, [(20, 2, 20, "white"), (50, 2, 50, "white"), (20, 2, 50, "light_gray"), (50, 2, 20, "light_gray"), (35, 2, 17, "black"), (35, 2, 53, "gray"), (17, 2, 35, "cyan"), (53, 2, 35, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
