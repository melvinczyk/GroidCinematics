"""Toxic / flow_court: THE DECONTAMINATION PLANT (39 x 14 x 39, gates N and S on x = 19). Miniboss court. v2.
A pre-war wash hall now half a cave. Two long acid troughs (kerbed, three plate bridges flush with the floor) run north-south where the wash water went; over each, a rusted pipe run
on four cinder piers with hanging uranium rods (the only light besides the acid). Down the west wall the changing booths: cinder-walled cubicles with a plate bench and a rusty barrel
as a locker, each open to the aisle, one with its wall let go. In the north-east a gantry deck on scaffold legs (a ladder up) overlooks the east trough. The south-west has given way: a
cave-in of radrock with ore, sulfur and a seep, its stalactites down to the rubble. Cave ground: broad patches of acidic radrock, tuff and gravel, rock humps. No lanterns, no office props.
Template: git show 07d331048:GroidWorld/.../toxic/delve/flow_court.nbt. Run from GroidWorld/: python tools/rooms/toxic_court.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from toxic_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 39
f(0, 0, 0, 38, 13, 38, R); f(0, 1, 0, 38, 1, 38, R)
air(E, 2, 2, 2, 36, 11, 36); f(2, 12, 2, 36, 12, 36, R); f(1, 12, 1, 37, 13, 37, R)
gate(E, "n", 19, N); gate(E, "s", 19, N)
rect_walls(E, 2, 36, 2, 36, 10, pz=(9, 15, 23, 29), px=(9, 29), gaps=[("z", 19)])
# ---- cave ground
ground(E, [(8, 8, 5, 4, ACIDR), (30, 31, 5, 4, TUFF), (19, 5, 6, 2, GRAVEL), (19, 33, 5, 2, GRAVEL), (6, 20, 3, 6, TUFF), (33, 18, 3, 5, ACIDR), (16, 20, 2, 4, GRAVEL)])
f(18, 1, 2, 20, 1, 12, SC) if False else None
# ---- troughs: x10..13 and x25..28, z8..30; acid at y=1 over acidic radrock; kerb of slabs; three flush plate bridges at z = 12..14, 18..20, 24..26
for (xa, xb) in ((10, 13), (25, 28)):
    f(xa, 0, 8, xb, 0, 30, ACIDR); f(xa, 1, 8, xb, 1, 30, ACID)
    for z in range(8, 31): s(xa - 1, 2, z, SL + "[type=bottom]"); s(xb + 1, 2, z, SL + "[type=bottom]")
    f(xa - 1, 2, 7, xb + 1, 2, 7, SL + "[type=bottom]"); f(xa - 1, 2, 31, xb + 1, 2, 31, SL + "[type=bottom]")
    for (z0, z1) in ((12, 14), (18, 20), (24, 26)):
        f(xa - 1, 2, z0, xb + 1, 2, z1, "air"); f(xa, 1, z0, xb, 1, z1, RSP)
        for z in (z0 - 1, z1 + 1): f(xa, 2, z, xb, 2, z, "air") if False else None
        for z in range(z0, z1 + 1): s(xa - 1, 1, z, RSP); s(xb + 1, 1, z, RSP)
    for z in (13, 25): s(xa, 2, z, IRONB) if False else None
# ---- pipe runs over each trough: four cinder piers a side, a rusted beam on top, uranium rods hung from it, rebar branches
for (xa, xb, px_) in ((10, 13, 8), (25, 28, 30)):
    for z in (9, 17, 23, 29): pier(E, px_, z, 2, 9, 1) if z in (9, 29) else None
    rib(E, "z", px_ + 1 if px_ == 8 else px_ - 1, 9, 29, 10)
    for z in (13, 19, 25): rod(E, px_ + 1 if px_ == 8 else px_ - 1, z, 10, 2)
f(9, 10, 12, 12, 10, 12, REBAR); f(26, 10, 12, 29, 10, 12, REBAR)
# ---- changing booths (west wall): cinder cubicles open to the aisle, a plate bench, a rusty barrel as locker
for (zc, ruin) in ((4, False), (10, False), (16, False), (22, True), (28, False)):
    z0 = zc - 2
    for dz in (0, 4):
        f(3, 2, z0 + dz, 6, 2 + (2 if not (ruin and dz == 4) else 0), z0 + dz, CIN)
    if ruin: s(5, 4, z0, "air"); s(6, 4, z0, "air"); rubble(E, [(6, z0 + 5, 1)])
    s(3, 2, zc, SL + "[type=bottom]"); s(4, 2, zc, SL + "[type=bottom]")
    s(3, 3, zc - 1, RBARREL + "[facing=up,open=false]") if False else s(3, 2, zc - 1, RBARREL + "[facing=up,open=false]")
f(3, 5, 2, 6, 5, 32, RS) if False else None
for zc in (4, 10, 16, 28): f(3, 5, zc - 2, 6, 5, zc + 2, RSP)
# ---- the gantry deck NE over the east trough: scaffold legs, a plate deck at y=6, bars round it, a ladder up
for (x, z) in ((31, 3), (35, 3), (31, 7), (35, 7)):
    for y in range(2, 6): s(x, y, z, SCAF + "[bottom=%s]" % ("true" if y == 2 else "false"))
f(31, 6, 3, 35, 6, 7, RSP)
for x in range(31, 36): s(x, 7, 3, IRONB); s(x, 7, 7, IRONB)
for z in range(4, 7): s(31, 7, z, IRONB); s(35, 7, z, IRONB) if z != 5 else None
for y in range(2, 7): s(30, y, 5, SCAF + "[bottom=%s]" % ("true" if y == 2 else "false"))
barrels(E, [(33, 7, 5), (34, 7, 5)]); drums(E, [(32, 7, 4)])
rubble(E, [(32, 2, 2), (33, 2, 1)]) if False else None
# ---- the south-west cave-in: heaped radrock by hand, ore, sulfur, a seep, hanging stalactites
for k, (x, z) in enumerate(((5, 31), (8, 34), (4, 34), (10, 31))): outcrop(E, x, z, k)
rubble(E, [(3, 29, 2), (3, 30, 3), (4, 30, 2), (3, 33, 2), (7, 36, 2), (8, 36, 1), (11, 35, 1)])
sulfur(E, [(6, 33), (7, 31), (5, 36), (9, 33)])
for (x, z) in ((6, 29), (7, 29), (7, 30), (6, 30)): s(x, 1, z, ACIDR); s(x, 2, z, ACID)
for (x, y, z) in ((2, 6, 30), (2, 8, 33), (3, 5, 35), (2, 4, 36)): s(x, y, z, ORE)
for (x, z) in ((5, 33), (8, 32), (4, 31), (9, 35), (3, 34)): drip(E, x, z, 11, 3)
# ---- waste drums and barrels near the east wall, a spill at the foot of the gantry
drums(E, [(33, 2, 14), (34, 2, 14), (33, 2, 15), (34, 3, 14)]); barrels(E, [(34, 2, 28), (35, 2, 28), (35, 2, 29)])
spill(E, [(33, 17), (34, 17), (33, 18), (34, 18), (35, 18)])
rubble(E, [(35, 12, 2), (35, 13, 1), (35, 24, 1), (35, 33, 2), (34, 34, 1)])
for (x, y, z) in ((36, 5, 10), (36, 7, 20), (36, 4, 27), (2, 8, 8), (2, 7, 17)): s(x, y, z, ORE)
# ---- roof: stalactites and ore
for (x, z, n) in ((7, 8, 2), (17, 10, 3), (21, 6, 2), (33, 12, 2), (16, 22, 2), (22, 22, 3), (30, 20, 2), (14, 31, 2), (25, 33, 3), (19, 25, 1), (6, 14, 1)):
    drip(E, x, z, 11, n)
markers(E, [(15, 2, 8, "white"), (23, 2, 8, "white"), (15, 2, 31, "light_gray"), (23, 2, 31, "light_gray"), (19, 2, 16, "black"), (19, 2, 22, "gray"), (8, 2, 20, "cyan"), (31, 2, 20, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
