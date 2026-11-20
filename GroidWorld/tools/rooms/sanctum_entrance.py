"""Sanctum / flow_entrance (start): THE GATE OF NAMES (29 x 12 x 29, gates W, N, S, E on the centre lines).
Where the dead were registered on arrival. A cross of four arms round a pale ring with a chiseled plinth bearing skull candles at the centre; soul lanterns hang over it
from a cross of ribs. Four piers mark the inner corners of the quarters, each closed by a low brick wall with a two-wide opening toward the arm: NW the registry (stacked
bone shelves, skull candles), NE a shrine (a gargoyle on a pedestal between candles), SW the lantern store (lanterns on slab shelves), SE the toll pit (grate over soul
magma, chiseled kerb, bone rail). One quarter wall has cracked.
Run from GroidWorld/: python tools/rooms/sanctum_entrance.py <template.nbt> <out.nbt>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from sanctum_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 29; C = 14
f(0, 0, 0, 28, 11, 28, BR); f(0, 1, 0, 28, 1, 28, TL)
air(E, 2, 2, 2, 26, 9, 26); f(2, 10, 2, 26, 10, 26, TL)
for sd in "nsew": gate(E, sd, C, N)
# floor: chiseled arms, a pale ring, an inlaid centre
f(2, 1, 13, 26, 1, 15, CT); f(13, 1, 2, 15, 1, 26, CT)
for x in range(2, 27):
    for z in range(2, 27):
        r = math.hypot(x - C, z - C)
        if r <= 5.5: s(x, 1, z, PL)
        if 3.2 <= r <= 4.2: s(x, 1, z, CT)
        if r <= 1.5: s(x, 1, z, ETT)
for (x, z) in ((5, 11), (22, 5), (4, 22), (23, 23), (10, 4), (18, 23)): s(x, 1, z, CBR)
# centre plinth: two steps of slab, skull candles
f(13, 2, 13, 15, 2, 15, BR); s(14, 3, 14, CT)
for (x, z) in ((13, 13), (15, 13), (13, 15), (15, 15)): s(x, 3, z, SKULL)
# piers 3x3 at the quarter corners; ribs along their lines and across the centre
for (px, pz) in ((10, 10), (18, 10), (10, 18), (18, 18)): pier(E, px, pz, 2, 8)
for t in (10, 14, 18):
    rib(E, 2, 9, t, 26, t); rib(E, t, 9, 2, t, 26)
for (px, pz) in ((10, 10), (18, 10), (10, 18), (18, 18)):
    for (dx, dz, fc) in ((-2, 0, "east"), (2, 0, "west"), (0, -2, "south"), (0, 2, "north")):
        if g(px + dx, 8, pz + dz) == "air": s(px + dx, 8, pz + dz, BST + "[facing=%s,half=top]" % fc)
# quarter walls (height 2, a slab on top), two-wide opening by the arm; the NE one cracked
def qwall(x1, z1, x2, z2, skip=()):
    for x in range(x1, x2 + 1):
        for z in range(z1, z2 + 1):
            if (x, z) in skip: continue
            s(x, 2, z, BR); s(x, 3, z, BSL + "[type=bottom]")
qwall(2, 10, 8, 10); qwall(10, 2, 10, 8, skip=((10, 5), (10, 6)))
qwall(20, 10, 26, 10); qwall(18, 2, 18, 8)
qwall(2, 18, 8, 18); qwall(10, 20, 10, 26)
qwall(20, 18, 26, 18, skip=((22, 18), (23, 18))); qwall(18, 20, 18, 26)
for (x, z) in ((18, 4), (18, 5), (18, 6)): s(x, 3, z, "air")
s(18, 2, 5, CBR); s(18, 2, 6, "air"); s(17, 2, 6, BSL + "[type=bottom]")
for (x, z) in ((9, 10), (19, 10), (9, 18), (19, 18)): pass
# NW: the registry, shelves of stacked bones along the north wall
for x in range(3, 8):
    f(x, 2, 3, x, 4, 3, BONES)
    if x % 2: s(x, 5, 3, SKULL)
f(3, 2, 4, 3, 2, 6, BSL + "[type=bottom]"); s(3, 3, 5, SKULL)
# NE: the shrine
f(22, 2, 3, 22, 3, 3, BR); s(22, 2, 3, CT); s(22, 4, 3, NX + "occult_gargoyle_statue[facing=south]")
for (x, z) in ((21, 5), (23, 5), (21, 3), (23, 3)): s(x, 2, z, SKULL) if (x, z) in ((21, 5), (23, 5)) else None
f(20, 2, 3, 20, 2, 3, BSL + "[type=bottom]"); f(24, 2, 3, 24, 2, 3, BSL + "[type=bottom]")
# SW: the lantern store
for x in range(3, 8):
    s(x, 2, 25, BR); s(x, 3, 25, BSL + "[type=bottom]"); s(x, 4, 25, "soul_lantern[hanging=false]")
f(3, 2, 24, 7, 2, 24, "air"); s(3, 2, 23, BONES); s(4, 2, 23, BONES)
# SE: the toll pit
for x in range(21, 25):
    for z in range(21, 25): s(x, 0, z, MAGMA); s(x, 1, z, GRATE)
for i in range(20, 26):
    s(i, 1, 20, CT); s(i, 1, 25, CT); s(20, 1, i, CT); s(25, 1, i, CT)
for i in range(21, 25): s(i, 2, 26, BFENCE); s(26, 2, i, BFENCE)
s(26, 2, 25, BFENCE); s(25, 2, 26, BFENCE); s(26, 2, 26, BFENCE)
# light: lanterns on the central rib cross and the arm ribs
for (x, z) in ((14, 6), (14, 22), (6, 14), (22, 14), (14, 10), (14, 18), (10, 14), (18, 14), (6, 6), (22, 22)):
    if g(x, 9, z) == "soul_slate_brick_pillar" and g(x, 8, z) == "air": hang(E, x, z, 8, 2)
markers(E, [(11, 2, 14, "white"), (17, 2, 14, "white"), (14, 2, 11, "light_gray"), (14, 2, 17, "light_gray"), (6, 2, 14, "black"), (22, 2, 14, "gray"), (14, 2, 6, "cyan"), (14, 2, 22, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
