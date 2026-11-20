"""Sanctum / flow_court_c (miniboss): THE ECTOPLASM CISTERN (45 x 12 x 45, gates W on z=22, N and S on x=22).
Where the sanctum stored what its dead gave off. A broad walk rings a square lake of ectoplasm kerbed with low brick walls; causeways run from the three gates to a
pale-slate island with a sealed gargoyle on a plinth. The east causeway has collapsed, leaving a stub. Four fat piers with ribs and soul lanterns; three gargoyles
spill the lake's feed from the east wall; a rusted grate drain in the south-west; bone cairns and a fallen drum as cover.
Run from GroidWorld/: python tools/rooms/sanctum_court_c.py <template.nbt> <out.nbt>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from sanctum_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 45; C = 22
f(0, 0, 0, 44, 11, 44, BR); f(0, 1, 0, 44, 1, 44, TL)
air(E, 2, 2, 2, 42, 9, 42); f(2, 10, 2, 42, 10, 42, TL)
for sd in "nsw": gate(E, sd, C, N)
# floor: chiseled strip on the gate axes, pale frame round the lake
f(2, 1, 21, 14, 1, 23, CT); f(21, 1, 2, 23, 1, 14, CT); f(21, 1, 30, 23, 1, 42, CT)
for x in range(11, 34):
    for z in range(11, 34):
        if max(abs(x - C), abs(z - C)) in (11, 12): s(x, 1, z, PL)
for (x, z) in ((5, 8), (38, 6), (6, 36), (39, 37), (9, 28), (35, 15), (14, 5), (30, 39), (4, 20), (40, 24)): s(x, 1, z, CBR)
# the lake x,z 14..30, ectoplasm over a tile bed, kerb of low walls, causeways W, N, S (flush pale slate), the east causeway a stub
for x in range(14, 31):
    for z in range(14, 31): s(x, 0, z, TL); s(x, 1, z, ECTO)
for i in range(13, 32):
    for (x, z) in ((13, i), (31, i), (i, 13), (i, 31)): s(x, 2, z, BWL)
for z in (21, 22, 23):
    f(13, 1, z, 18, 1, z, PL); f(13, 2, z, 13, 2, z, "air")
for x in (21, 22, 23):
    f(x, 1, 13, x, 1, 18, PL); s(x, 2, 13, "air"); f(x, 1, 26, x, 1, 31, PL); s(x, 2, 31, "air")
f(31, 1, 21, 31, 1, 23, PL); f(29, 1, 21, 30, 1, 21, PL); s(29, 1, 22, PL)
for z in (21, 22, 23): s(31, 2, z, "air")
for (x, z) in ((30, 20), (30, 24), (29, 23), (31, 20), (31, 24)): s(x, 2, z, BWL) if (x, z) in ((31, 20), (31, 24)) else None
# the island x,z 19..25
f(19, 1, 19, 25, 1, 25, PL); f(20, 1, 20, 24, 1, 24, TL); f(21, 1, 21, 23, 1, 23, CT)
s(22, 2, 22, BR); s(22, 3, 22, NX + "sealed_gargoyle_statue[facing=west,half=lower,salted=false]"); s(22, 4, 22, NX + "sealed_gargoyle_statue[facing=west,half=upper,salted=false]")
f(22, 2, 22, 22, 2, 22, CT)
for (x, z) in ((20, 20), (24, 20), (20, 24), (24, 24)): s(x, 2, z, SKULL)
# piers 3x3 at the four corners of the walk; ribs between them and across the middle
for px in (8, 36):
    for pz in (8, 36): pier(E, px, pz, 2, 8)
for pz in (8, 22, 36): rib(E, 2, 9, pz, 42, pz)
for px in (8, 22, 36): rib(E, px, 9, 2, px, 42)
for px in (8, 36):
    for pz in (8, 36):
        for (dx, dz, fc) in ((-2, 0, "east"), (2, 0, "west"), (0, -2, "south"), (0, 2, "north")):
            s(px + dx, 8, pz + dz, BST + "[facing=%s,half=top]" % fc)
# wall pilasters and lancets
for t in (8, 15, 29, 36):
    for (x, z) in ((2, t), (42, t), (t, 2), (t, 42)):
        if (x, z) in ((22, 2), (22, 42)): continue
        f(x, 2, z, x, 8, z, PIL + "[axis=y]"); s(x, 2, z, CT); s(x, 8, z, CT)
for z in (11, 33):
    f(1, 4, z - 1, 1, 6, z + 1, GLASS); f(43, 4, z - 1, 43, 6, z + 1, GLASS)
for x in (11, 33): f(x - 1, 4, 1, x + 1, 6, 1, GLASS); f(x - 1, 4, 43, x + 1, 6, 43, GLASS)
# east wall: gargoyles on pedestals with a stained trough at their feet
for z in (11, 22, 33):
    f(41, 2, z, 41, 3, z, BR); s(41, 2, z, CT); s(41, 4, z, NX + "cirripedia_gargoyle_statue[facing=west]")
    for dz in (-1, 0, 1): s(40, 1, z + dz, ECTO) if abs(dz) <= 0 else None
s(40, 1, 22, ECTO); s(40, 1, 11, ECTO); s(40, 1, 33, ECTO)
# south-west: the rusted drain
for x in range(5, 8):
    for z in range(37, 40): s(x, 0, z, ECTO); s(x, 1, z, RGRATE)
# cover: bone cairns and a fallen drum
stack(E, {(6, 15): 2, (7, 15): 1, (6, 16): 1, (7, 16): 1, (8, 16): 1}); s(6, 4, 15, SKULL)
stack(E, {(37, 28): 1, (38, 28): 2, (38, 29): 1, (37, 29): 1, (39, 28): 1}); s(38, 4, 28, SKULL)
stack(E, {(28, 38): 2, (29, 38): 1, (28, 37): 1})
for x in range(32, 36): s(x, 2, 4, PIL + "[axis=x]")
s(31, 2, 4, CT); s(33, 3, 4, PIL + "[axis=x]")
# light
for (x, z) in ((8, 15), (8, 29), (36, 15), (36, 29), (15, 8), (29, 8), (15, 36), (29, 36), (22, 15), (22, 29), (15, 22), (29, 22), (22, 8), (22, 36)):
    if g(x, 9, z) == "soul_slate_brick_pillar" and g(x, 8, z) == "air": hang(E, x, z, 8, 2)
markers(E, [(5, 2, 5, "white"), (39, 2, 5, "white"), (5, 2, 39, "light_gray"), (11, 2, 22, "light_gray"), (22, 2, 6, "black"), (22, 2, 40, "gray"), (22, 2, 17, "cyan"), (36, 2, 22, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
