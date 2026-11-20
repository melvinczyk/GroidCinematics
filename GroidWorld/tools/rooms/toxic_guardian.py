"""Toxic / flow_guardian: THE FURNACE HALL (45 x 17 x 45, one gate S on x = 22). Guardian's lair. v2.
The hall of the plant's furnace. At the middle a furnace stack on a cinder plinth: a body of uranium blocks banded with cinder, rods running up its face, its crown through the roof (a funnel
of rusted plate; light falls through). Round it a ring road of plate; eight fat cinder piers on a ring of radius 14 carry a square ring beam of rusted plate with uranium rods on chains. At
the four corners of the hall the cooling tanks: cinder cisterns of acid with a rusted rim and a ladder, pipes of bars running from each toward the stack. The north wall has the sealed hatch
(iron bars over cinder, a siren above); a rock fall has buried the north-east (heaped radrock, ore). The south has a breached wall with sulfur; drums and barrels as cover. One floor.
Template: git show 07d331048:GroidWorld/.../toxic/delve/flow_guardian.nbt. Run from GroidWorld/: python tools/rooms/toxic_guardian.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from toxic_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 45; CX = CZ = 22
f(0, 0, 0, 44, 16, 44, R); f(0, 1, 0, 44, 1, 44, R)
air(E, 2, 2, 2, 42, 14, 42); f(2, 15, 2, 42, 15, 42, R); f(1, 15, 1, 43, 16, 43, R)
gate(E, "s", 22, N)
rect_walls(E, 2, 42, 2, 42, 14, pz=(9, 16, 28, 35), px=(9, 16, 28, 35), gaps=[("z", 22)])
ground(E, [(8, 8, 5, 4, ACIDR), (36, 38, 6, 3, TUFF), (22, 37, 4, 3, GRAVEL), (6, 34, 4, 4, TUFF), (38, 22, 3, 6, ACIDR), (22, 7, 7, 2, GRAVEL)])
# ---- ring road of plate round the stack (radius 6..9), a runner to the gate
for x in range(12, 33):
    for z in range(12, 33):
        r = math.hypot(x - CX, z - CZ)
        if 6.0 <= r <= 9.2: s(x, 1, z, SC if (x + z) % 5 else RSP)
f(21, 1, 31, 23, 1, 42, SC)
# ---- the furnace stack: plinth, body (uranium blocks banded with cinder), rods up the face, the crown through the roof into a funnel of plate
for x in range(CX - 5, CX + 6):
    for z in range(CZ - 5, CZ + 6):
        if max(abs(x - CX), abs(z - CZ)) <= 5 and math.hypot(x - CX, z - CZ) <= 6.2: s(x, 2, z, CIN) if (x + z) % 2 else s(x, 2, z, CH)
for x in range(CX - 3, CX + 4):
    for z in range(CZ - 3, CZ + 4):
        if max(abs(x - CX), abs(z - CZ)) == 3 and abs(x - CX) + abs(z - CZ) == 6: continue
        for y in range(3, 15):
            band = y % 4 == 0
            s(x, y, z, CIN if band else (URB if (x + z + y) % 3 else CH))
for (dx, dz) in ((-3, 0), (3, 0), (0, -3), (0, 3)):
    f(CX + dx, 4, CZ + dz, CX + dx, 12, CZ + dz, ROD + "[axis=y]")
# the funnel in the roof round the crown (rusted plate), a hole to let light fall
for x in range(CX - 6, CX + 7):
    for z in range(CZ - 6, CZ + 7):
        r = max(abs(x - CX), abs(z - CZ))
        if r == 5: s(x, 13, z, RSP)
        if r == 6: s(x, 14, z, RSP)
for x in range(CX - 4, CX + 5):
    for z in range(CZ - 4, CZ + 5):
        if max(abs(x - CX), abs(z - CZ)) <= 4: s(x, 14, z, "air") if (x + z) % 2 else None
# ---- eight piers on a ring (r = 14) and a square ring beam of plate on them, rods hung
for k in range(8):
    px, pz = polar(CX, CZ, 14.5, 22.5 + 45 * k)
    pier(E, px, pz, 2, 12, 2, k in (2, 5))
rib(E, "x", 11, 12, 33, 13); rib(E, "x", 33, 12, 33, 13); rib(E, "z", 11, 12, 33, 13); rib(E, "z", 33, 12, 33, 13)
for (x, z) in ((16, 11), (22, 11), (28, 11), (16, 33), (28, 33), (11, 16), (11, 28), (33, 16), (33, 28), (22, 33)): rod(E, x, z, 13, 2) if g(x, 13, z) == RSP else None
# ---- cooling tanks at the four corners, ladders, pipes of bars toward the stack
for (tx, tz) in ((4, 4), (35, 4), (4, 35), (35, 35)): tank(E, tx, tz, 6, 6, 3)
for (tx, tz, dx, dz) in ((4, 4, 1, 1), (35, 4, -1, 1), (4, 35, 1, -1), (35, 35, -1, -1)):
    cx0, cz0 = tx + (5 if dx > 0 else 0), tz + (5 if dz > 0 else 0)
    pass
for (x, z) in ((10, 10), (34, 10), (10, 34), (34, 34)): pass
for i in range(8):
    f(10 + i, 5, 7, 10 + i, 5, 7, IRONB); f(34 - i, 5, 7, 34 - i, 5, 7, IRONB)
for z in range(10, 17): s(7, 5, z, IRONB); s(37, 5, z, IRONB)
for z in range(28, 34): s(7, 5, z, IRONB); s(37, 5, z, IRONB)
# ---- the sealed hatch (north wall): cinder frame, bars across, a siren above, uranium panels either side
f(19, 2, 1, 25, 8, 1, CIN); f(20, 2, 1, 24, 6, 1, IRONB); f(19, 9, 1, 25, 9, 1, CH); s(22, 10, 2, SIREN)
f(22, 7, 2, 22, 9, 2, CIN) if False else None
for x in (18, 26): f(x, 2, 2, x, 10, 2, CIN)
for (x, y) in ((17, 6), (27, 6), (17, 4), (27, 4)): s(x, y, 1, ORE)
# ---- the rock fall NE: heaped radrock by hand, ore through it, spires above
for k, (x, z) in enumerate(((38, 5), (35, 9), (40, 9), (36, 13), (40, 13))): outcrop(E, x, z, k)
rubble(E, [(41, 4, 2), (41, 5, 3), (40, 5, 2), (41, 7, 2), (39, 7, 1), (37, 10, 1), (41, 11, 2), (38, 12, 1), (39, 15, 1)])
for (x, y, z) in ((42, 6, 8), (42, 9, 12), (41, 5, 3), (37, 4, 2)): s(x, y, z, ORE)
for (x, z) in ((38, 6), (36, 10), (40, 12), (42, 7)): drip(E, x, z, 14, 3)
# ---- the south breach with sulfur, drums and barrels as cover
rubble(E, [(2, 38, 2), (3, 39, 3), (3, 40, 2), (4, 41, 1), (41, 40, 1), (40, 41, 2)])
sulfur(E, [(5, 39), (6, 40), (4, 37), (38, 40), (39, 38)])
drums(E, [(10, 2, 24), (11, 2, 24), (10, 2, 25), (34, 2, 20), (35, 2, 20), (34, 3, 20)]); barrels(E, [(8, 2, 26), (36, 2, 28), (36, 2, 29), (12, 2, 36), (13, 2, 36)])
spill(E, [(8, 20), (9, 20), (8, 21), (36, 24), (37, 24), (37, 25)])
rubble(E, [(3, 20, 1), (3, 21, 2), (41, 22, 2), (41, 23, 1), (3, 28, 1), (41, 30, 1)])
for (x, y, z) in ((1, 6, 12), (1, 8, 30), (43, 6, 26), (43, 7, 34), (12, 6, 43), (32, 5, 43)): s(x, y, z, ORE)
for (x, z, n) in ((9, 14, 3), (30, 20, 2), (14, 28, 2), (22, 5, 2), (30, 35, 3), (6, 22, 2), (38, 28, 2), (12, 40, 2), (26, 40, 3)): drip(E, x, z, 14, n)
markers(E, [(14, 2, 8, "white"), (30, 2, 8, "white"), (14, 2, 36, "light_gray"), (30, 2, 36, "light_gray"), (22, 2, 14, "black"), (22, 2, 31, "gray"), (7, 2, 22, "cyan"), (37, 2, 22, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
