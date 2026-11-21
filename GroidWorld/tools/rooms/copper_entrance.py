"""Copper / flow_entrance: THE TALLY HALL (29 x 12 x 29, gates W, N, S, E on the centre lines). Start room: where the works counted what came in and went out.
A cross of four arms round a tiled ring at the centre; over it a copper balance beam runs the hall on the E-W line with a pan hung from each end of it: the west pan has been weighed down to
the floor under a heap of ingot piles, the east pan stays high. Four quarters between the arms, each behind a low wall with a two-wide opening at the inner corner: the tally counter (NW:
counter, lectern, a board of copper tokens), the tool lockers (NE: barrels two high, grindstone, smithing table), the lamp store (SW: shelves of lanterns and lit lamps), the cooling pit (SE:
open lava in a curbed pit, ingot piles round it). Outer corners hold a post with a copper cap each.
Template: git show de510456f:GroidWorld/.../copper/delve/flow_entrance.nbt. Run from GroidWorld/: python tools/rooms/copper_entrance.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from copper_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 29
f(0, 0, 0, 28, 11, 28, DB); f(0, 1, 0, 28, 1, 28, PA)
air(E, 2, 2, 2, 26, 9, 26); f(2, 10, 2, 26, 10, 26, DT)
for sd in "nsew": gate(E, sd, 14, N)
# floor: tile paths along the arms, a tile ring with a copper inlay at the centre, smooth stone in the quarters
f(2, 1, 13, 26, 1, 15, DT); f(13, 1, 2, 15, 1, 26, DT)
for x in range(9, 20):
    for z in range(9, 20):
        r = math.hypot(x - 14, z - 14)
        if r <= 5.2: s(x, 1, z, DT)
        if 3.0 <= r <= 3.9: s(x, 1, z, cu("cut_copper", 1))
        if r <= 1.5: s(x, 1, z, PA)
for (x0, z0, x1, z1) in ((3, 3, 8, 8), (20, 3, 25, 8), (3, 20, 8, 25), (20, 20, 25, 25)): f(x0, 1, z0, x1, 1, z1, SM)
for (x, z) in ((6, 14), (14, 6), (22, 14), (14, 22), (11, 11)): s(x, 1, z, CDT)
# quarter walls: height 2 of deepslate brick with a polished cap, two-wide opening at the inner corner
for (qx, qz) in ((1, 1), (1, -1), (-1, 1), (-1, -1)):
    ax = 9 if qx < 0 else 19; az = 9 if qz < 0 else 19            # the wall lines x=ax, z=az
    xs = range(2, 8) if qx < 0 else range(21, 27); zs = range(2, 8) if qz < 0 else range(21, 27)
    # wall at x=ax along the quarter's z range except the opening near the arm corner
    ax2 = 9 if qx < 0 else 19; az2 = 9 if qz < 0 else 19
for (x0, x1) in ((2, 7), (21, 26)):
    for z in (9, 19): f(x0, 2, z, x1, 3, z, DB); f(x0, 4, z, x1, 4, z, PSLAB + "[type=bottom]") if False else None
for (z0, z1) in ((2, 7), (21, 26)):
    for x in (9, 19): f(x, 2, z0, x, 3, z1, DB)
for (x, z) in ((9, 9), (19, 9), (9, 19), (19, 19)): pass
for (x, z) in ((9, 9), (19, 9), (9, 19), (19, 19)): f(x, 2, z, x, 7, z, PD); s(x, 8, z, cu("cut_copper", 1)); s(x, 2, z, cu("cut_copper", 1))
for (x, z) in ((7, 9), (21, 9), (7, 19), (21, 19), (9, 7), (19, 7), (9, 21), (19, 21)): pass
# outer corner posts
for (x, z) in ((2, 2), (26, 2), (2, 26), (26, 26)): f(x, 2, z, x, 8, z, PD); s(x, 9, z, cu("cut_copper", 1)); s(x, 2, z, cu("cut_copper", 1))
# --- the balance: beam along z=14 at y=8, a pan from each end
f(3, 8, 14, 25, 8, 14, cu("cut_copper", 1)); s(14, 8, 14, cu("copper_block", 0)); s(14, 9, 14, PD)
for (px, y0) in ((9, 2), (19, 6)):
    f(px, 5 if px == 19 else 4, 14, px, 7, 14, "chain[axis=y]")
    s(px, 8, 14, cu("copper_block", 1))
    f(px - 1, y0 if px == 9 else y0 - 1, 13, px + 1, y0 if px == 9 else y0 - 1, 15, cu("cut_copper_slab", 1, "[type=bottom]"))
f(8, 2, 13, 10, 2, 15, cu("cut_copper_slab", 1, "[type=bottom]"))
f(9, 4, 14, 9, 7, 14, "air"); f(9, 3, 14, 9, 3, 14, "chain[axis=y]") if False else None
for (x, z) in ((8, 13), (10, 15), (9, 14), (8, 15), (10, 13)): s(x, 3, z, "dungeonnowloading:iron_ingot_pile") if False else None
for (x, z, k) in ((8, 13, 0), (10, 15, 1), (9, 14, 0)): s(x, 3, z, cu("copper_block", k))
s(9, 4, 14, cu("cut_copper_slab", 0, "[type=bottom]"))
# --- NW the tally counter: counter of brick slabs, lectern, token board on the wall
f(3, 2, 5, 7, 2, 5, DB); f(3, 3, 5, 7, 3, 5, DT + "_slab[type=bottom]") if False else None
f(3, 3, 5, 7, 3, 5, TSLAB + "[type=bottom]")
s(5, 4, 5, "lectern[facing=south]") if False else None
s(4, 4, 5, "lectern[facing=south]")
for x in range(3, 8): f(x, 4, 1, x, 6, 1, EDB)
for x in (3, 5, 7): s(x, 5, 1, cu("cut_copper_slab", 1, "[type=bottom]")); s(x + 1 if x < 7 else x - 1, 4, 1, cu("cut_copper", 0))
# --- NE the tool lockers
for z in (3, 4, 5, 6): f(25, 2, z, 25, 3, z, "barrel[facing=west]")
s(24, 2, 3, "grindstone[face=floor,facing=east]"); s(24, 2, 5, "smithing_table"); s(23, 2, 6, "anvil[facing=east]")
# --- SW the lamp store
for x in (3, 4, 5, 6, 7):
    s(x, 2, 25, DB); s(x, 3, 25, TSLAB + "[type=top]") if False else None
    s(x, 3, 25, TSLAB + "[type=bottom]"); s(x, 4, 25, LAMP + "[hanging=false]" if x % 2 else "redstone_lamp[lit=true]")
f(3, 2, 26, 7, 2, 26, DB)
# --- SE the cooling pit: grate over lava, ingot piles
# lava open in the floor (y=1, base y=0 solid under it), every side the floor row's own solid blocks: contained (copper_kit.contain_check). A rim of slabs one up marks it.
f(22, 1, 22, 24, 1, 24, "lava")
for x in range(21, 26):
    for z in (21, 25): s(x, 1, z, PD)
for z in (22, 23, 24):
    for x in (21, 25): s(x, 1, z, PD)
for x in range(21, 26):
    for z in (21, 25): s(x, 2, z, PSLAB + "[type=bottom]")
for z in (22, 23, 24):
    for x in (21, 25): s(x, 2, z, PSLAB + "[type=bottom]")
s(21, 2, 26, "barrel[facing=up]"); s(22, 2, 26, "barrel[facing=up]"); s(22, 3, 26, "barrel[facing=up]")
for (x, z) in ((25, 26), (26, 25)): s(x, 2, z, cu("copper_block", 0)) if False else None
for (x, z) in ((20, 24), (20, 23), (26, 24)): s(x, 2, z, cu("copper_block", 0))
# --- lamps from the beam line and on pillars
for (x, z) in ((6, 10), (22, 10), (6, 18), (22, 18), (14, 4), (14, 24)): f(x, 9, z, x, 9, z, PD); hang(E, x, z, 9, 2)
# markers
markers(E, [(11, 2, 11, "white"), (17, 2, 11, "white"), (11, 2, 17, "light_gray"), (17, 2, 17, "light_gray"), (14, 2, 8, "black"), (14, 2, 20, "gray"), (6, 2, 14, "cyan"), (22, 2, 14, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
