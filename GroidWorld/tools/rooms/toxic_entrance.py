"""Toxic / flow_entrance: THE CHECKPOINT (29 x 12 x 29, doors W, N, E, S at the middle of each side). Start room. v2.
Where the plant checked who came in. At the middle the guard booth: a cinder cabin with barred windows, door gaps north and south and a rusted plate roof with a siren on a cinder pole.
Four cinder barriers (a block with a slab cap, a radrock wall on top) stand round it like a windmill, so every approach zigzags. Over the north-south road a gantry (cinder piers, a plate
beam) hangs the scrap sign and a uranium rod; a queue rail of bars runs down the east side; the intake drums are stacked against the west wall; the south-west corner has cracked open
(heaped radrock, ore, sulfur, a seep). Light: uranium rods and ore, acid in the seep.
Template: git show 07d331048:GroidWorld/.../toxic/delve/flow_entrance.nbt. Run from GroidWorld/: python tools/rooms/toxic_entrance.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from toxic_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 29; C = 14
f(0, 0, 0, 28, 11, 28, R); f(0, 1, 0, 28, 1, 28, R)
air(E, 2, 2, 2, 26, 9, 26); f(2, 10, 2, 26, 10, 26, R); f(1, 10, 1, 27, 11, 27, R)
for side in "wnes": gate(E, side, C, N)
rect_walls(E, 2, 26, 2, 26, 8, pz=(7, 21), px=(7, 21), gaps=[("x", 14), ("z", 14)])
ground(E, [(5, 22, 4, 3, ACIDR), (23, 5, 3, 3, TUFF), (23, 23, 3, 3, GRAVEL), (14, 14, 5, 5, GRAVEL), (5, 5, 3, 3, TUFF)])
# the road: a plate runner on both axes outside the booth
for x in range(2, 27):
    if abs(x - 14) > 5: s(x, 1, 14, SC)
for z in range(2, 27):
    if abs(z - 14) > 5: s(14, 1, z, SC)
# ---- the guard booth: cinder 11..17, door gaps N and S, barred windows, a patched plate roof, the siren on a pole
f(11, 2, 11, 17, 5, 11, CIN); f(11, 2, 17, 17, 5, 17, CIN); f(11, 2, 11, 11, 5, 17, CIN); f(17, 2, 11, 17, 5, 17, CIN)
f(13, 2, 11, 15, 4, 11, "air"); f(13, 2, 17, 15, 4, 17, "air")
for z in (13, 15): f(11, 3, z, 11, 4, z, IRONB); f(17, 3, z, 17, 4, z, IRONB)
for x in (12, 16): f(x, 3, 11, x, 4, 11, IRONB); f(x, 3, 17, x, 4, 17, IRONB)
f(11, 6, 11, 17, 6, 17, RSP); f(11, 5, 11, 17, 5, 11, W); f(11, 5, 17, 17, 5, 17, W)
for (x, z) in ((12, 12), (12, 13), (16, 16), (15, 16)): s(x, 6, z, "air")
f(14, 7, 14, 14, 9, 14, CIN) if False else None
f(14, 7, 14, 14, 8, 14, CIN); s(14, 9, 14, SIREN)
# inside the booth: a desk of cinder, a barrel, drums, an ore panel
f(12, 2, 15, 14, 2, 15, CINL + "[type=bottom]"); s(16, 2, 12, RBARREL + "[facing=up,open=false]"); drums(E, [(12, 2, 12)]); s(16, 4, 14, ORE) if False else None
for (x, y, z) in ((11, 5, 12), (17, 5, 14), (11, 5, 16)): s(x, y, z, ORE) if False else None
# ---- four barriers like a windmill: each a cinder block with a slab cap and a radrock wall on top, leaving 4-wide gaps at the ends
def barrier(x0, z0, x1, z1):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            s(x, 2, z, CIN); s(x, 3, z, CINL + "[type=bottom]")
barrier(9, 7, 17, 7); barrier(7, 11, 7, 19) if False else None
barrier(7, 9, 7, 17); barrier(11, 21, 19, 21); barrier(21, 11, 21, 19)
for x in (9, 17): s(x, 3, 7, CWALL); s(x, 3, 21 if False else 7, CWALL)
for (x, z) in ((7, 9), (7, 17), (21, 11), (21, 19), (11, 21), (19, 21)): s(x, 3, z, CWALL)
# ---- the gantry over the north road: two piers, a plate beam, the scrap sign on chains, a rod
pier(E, 9, 4, 2, 7, 1); pier(E, 19, 4, 2, 7, 1)
rib(E, "x", 4, 9, 19, 8)
for x in (11, 17): f(x, 6, 4, x, 7, 4, CHAIN)
f(11, 5, 4, 17, 5, 4, RSP); f(12, 4, 4, 16, 4, 4, SC)
rod(E, 14, 4, 8, 1) if False else None
# the same on the south road, bare (the sign fell)
pier(E, 9, 24, 2, 7, 1, True); pier(E, 19, 24, 2, 7, 1)
rib(E, "x", 24, 15, 19, 8)
f(12, 2, 24, 14, 2, 24, RSP); f(13, 3, 24, 13, 3, 24, SC)
rod(E, 17, 24, 8, 2); rod(E, 11, 4, 8, 2) if False else None
# ---- queue rail down the east side (bars on posts) with a gap at the east door's axis
for z in range(5, 24):
    if abs(z - 14) > 3: s(24, 2, z, IRONB); s(24, 3, z, IRONB)
for z in (5, 10, 18, 23): f(24, 2, z, 24, 4, z, CIN)
# ---- intake drums stacked against the west wall
for z in (10, 11, 12): drums(E, [(3, 2, z), (4, 2, z)])
drums(E, [(3, 3, 10), (3, 3, 11), (4, 3, 12)]); barrels(E, [(3, 2, 17), (3, 2, 18), (4, 2, 18)])
# ---- the south-west corner cracked open
for k, (x, z) in enumerate(((4, 23), (6, 25), (3, 25))): outcrop(E, x, z, k)
rubble(E, [(3, 21, 2), (3, 22, 3), (4, 22, 2), (8, 25, 1), (9, 25, 2), (5, 21, 1)])
sulfur(E, [(5, 24), (7, 24)]); s(6, 1, 22, ACIDR); s(6, 2, 22, ACID); s(7, 1, 22, ACIDR); s(7, 2, 22, ACID)
for (x, y, z) in ((1, 5, 21), (1, 6, 24), (4, 4, 27), (7, 5, 27), (27, 5, 6), (27, 6, 22), (14, 6, 1)): s(x, y, z, ORE)
rubble(E, [(25, 3, 1), (25, 4, 2), (25, 25, 1), (3, 3, 1), (4, 3, 2)])
for (x, z, n) in ((5, 9, 2), (23, 9, 3), (9, 14, 1), (19, 14, 2), (14, 9, 1), (14, 20, 1), (4, 24, 3), (8, 22, 2), (23, 19, 2), (23, 25, 1)): drip(E, x, z, 9, n)
markers(E, [(9, 2, 9, "white"), (19, 2, 19, "white"), (19, 2, 9, "light_gray"), (9, 2, 19, "light_gray"), (14, 2, 6, "black"), (14, 2, 22, "gray"), (5, 2, 14, "cyan"), (22, 2, 14, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
