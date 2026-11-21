"""Sanctum / flow_court_b (miniboss): THE WEEPING GALLERY (35 x 13 x 35, gates W and E on z=17).
A colonnaded judgement hall the souls were walked through. A channel of ectoplasm (the weeping) runs north to south across the middle, crossed only by a flush
pale-slate bridge on the gate axis, kerbed with low brick walls. Two rows of pillars with ribs overhead; six gargoyles on pedestals watch from the north and south
walls. North: the judge's bench on a one-step dais behind a bone rail. South: two pillars of the colonnade have fallen in drums across the floor.
Run from GroidWorld/: python tools/rooms/sanctum_court_b.py <template.nbt> <out.nbt>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from sanctum_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 35; C = 17
f(0, 0, 0, 34, 12, 34, BR); f(0, 1, 0, 34, 1, 34, TL)
air(E, 2, 2, 2, 32, 10, 32); f(2, 11, 2, 32, 11, 32, TL)
for sd in "we": gate(E, sd, C, N)
# floor: pale diamond round the bridge, chiseled strip along the gate axis, a few cracked tiles
f(2, 1, 16, 32, 1, 18, CT)
for x in range(2, 33):
    for z in range(2, 33):
        if abs(x - C) + abs(z - C) <= 9 and not (16 <= z <= 18): s(x, 1, z, PL)
for (x, z) in ((6, 6), (28, 8), (5, 27), (29, 29), (11, 23), (24, 12), (9, 13), (26, 22)): s(x, 1, z, CBR)
# the channel: ectoplasm over a tile bed, flush bridge, kerb of low walls
for x in range(15, 20):
    for z in range(4, 31):
        s(x, 0, z, TL); s(x, 1, z, ECTO)
for z in range(4, 31):
    if not 15 <= z <= 19:
        s(14, 2, z, BWL); s(20, 2, z, BWL)
f(14, 2, 3, 20, 2, 3, BR); f(14, 2, 31, 20, 2, 31, BR)
for x in range(15, 20):
    for z in range(15, 20): s(x, 1, z, PL)
f(15, 1, 17, 19, 1, 17, CT)
for z in (15, 19): s(14, 2, z, BWL); s(20, 2, z, BWL)
# pillars on x in {8, 26}, z in {6, 11, 23, 28}; ribs over them
for px in (8, 26):
    for pz in (6, 11, 23, 28):
        f(px, 2, pz, px, 9, pz, PIL + "[axis=y]"); s(px, 2, pz, CT); s(px, 9, pz, CT)
for px in (8, 26): rib(E, px, 10, 2, px, 32)
for pz in (6, 11, 23, 28, 17): rib(E, 2, 10, pz, 32, pz)
for px in (8, 26):
    for pz in (6, 11, 23, 28):
        for (dx, dz, fc) in ((-1, 0, "east"), (1, 0, "west"), (0, -1, "south"), (0, 1, "north")):
            s(px + dx, 9, pz + dz, BST + "[facing=%s,half=top]" % fc)
# the south colonnade fell: pillar (26, 28) down as drums across the floor, its cap in the channel kerb line
f(26, 3, 28, 26, 9, 28, "air"); s(26, 2, 28, CT)
for i, x in enumerate(range(21, 26)): s(x, 2, 29, PIL + "[axis=x]"); s(x, 2, 28, PIL + "[axis=x]") if i in (1, 2) else None
s(24, 3, 29, PIL + "[axis=x]"); s(27, 2, 29, CT); s(23, 2, 27, BSL + "[type=bottom]")
f(26, 10, 28, 26, 10, 28, PIL + "[axis=x]") if False else None
# wall pilasters on the pillar lines, gargoyles on pedestals north and south
for pz in (6, 11, 23, 28): f(2, 2, pz, 2, 9, pz, PIL + "[axis=y]"); f(32, 2, pz, 32, 9, pz, PIL + "[axis=y]")
for x in (8, 17, 26):
    for (z, fc) in ((2, "south"), (32, "north")):
        f(x, 2, z, x, 3, z, BR); s(x, 2, z, CT)
        s(x, 4, z, NX + ("occult" if x == 17 else "cirripedia") + "_gargoyle_statue[facing=%s]" % fc)
        f(x - 1, 2, z, x - 1, 9, z, PIL + "[axis=y]") if False else None
for x in (12, 22):
    for z in (1, 33): f(x - 1, 4, z, x + 1, 6, z, GLASS)
# the judge's bench: one-step dais behind a bone rail
f(10, 2, 3, 24, 2, 6, CT) if False else None
f(11, 2, 3, 23, 2, 5, TL); f(11, 2, 5, 23, 2, 5, BST + "[facing=north,half=bottom]")
f(12, 2, 3, 22, 2, 4, CT)
for x in range(13, 22): s(x, 3, 3, BSL + "[type=bottom]")
s(17, 3, 3, BST + "[facing=south,half=bottom]"); s(17, 4, 3, "air")
for x in (11, 23): f(x, 3, 3, x, 3, 4, BR)
for x in range(11, 24):
    if x in (11, 12, 22, 23): s(x, 2, 6, BFENCE) if x % 6 != 5 else None
s(15, 3, 3, SKULL); s(19, 3, 3, SKULL)
# soul lanterns on the ribs
for (x, z) in ((8, 8), (8, 14), (8, 20), (8, 26), (26, 8), (26, 14), (26, 20), (14, 17), (20, 17), (17, 11), (17, 23), (17, 6), (17, 28)):
    if g(x, 10, z) == "soul_slate_brick_pillar" and g(x, 9, z) == "air": hang(E, x, z, 9, 2)
markers(E, [(11, 2, 9, "white"), (23, 2, 9, "white"), (11, 2, 26, "light_gray"), (28, 2, 22, "light_gray"), (12, 2, 17, "black"), (22, 2, 17, "gray"), (17, 2, 9, "cyan"), (17, 2, 26, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
