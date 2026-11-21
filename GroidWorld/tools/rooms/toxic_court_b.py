"""Toxic / flow_court_b: THE CONTROL ROOM (35 x 13 x 35, gates W and E on z = 17). Miniboss court. v2.
The plant's control hall, now sunk in the cave. On the north side the supervisors' house: a cinder building with a roof of rusted plate (patched, one hole), a long barred window with two
panes smashed, a door gap, consoles inside. In the hall two rows of console desks (cinder base, a stair as the slanted panel, uranium ore as the lit dials) either side of the open aisle between the
gates, under two roof rails carried by four cinder piers with hanging uranium rods. The west wall is the status board: a field of cinder with ore dials and rod gauges. Along the east wall the
ductwork: a plate pipe run at roof height with a downspout and rebar branches; in the north-east a pipe has burst: its end hangs, waste drums lie fallen in a puddle of waste ringed with rubble.
Cave ground and humps; no lecterns, no lamps, no lanterns.
Template: git show 07d331048:GroidWorld/.../toxic/delve/flow_court_b.nbt. Run from GroidWorld/: python tools/rooms/toxic_court_b.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from toxic_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 35
f(0, 0, 0, 34, 12, 34, R); f(0, 1, 0, 34, 1, 34, R)
air(E, 2, 2, 2, 32, 11, 32); f(2, 12, 2, 32, 12, 32, R); f(1, 12, 1, 33, 12, 33, R)
gate(E, "w", 17, N); gate(E, "e", 17, N)
rect_walls(E, 2, 32, 2, 32, 10, pz=(7, 11, 23, 27), px=(8, 14, 20, 26), gaps=[("x", 17)])
ground(E, [(5, 29, 4, 3, ACIDR), (28, 29, 5, 3, TUFF), (5, 6, 3, 3, GRAVEL), (17, 31, 7, 2, GRAVEL), (30, 14, 2, 4, ACIDR), (16, 16, 4, 1, GRAVEL)])
# ---- the supervisors' house (north): cinder walls, door gap, barred window with two panes smashed, patched plate roof
f(8, 2, 3, 26, 5, 3, CIN); f(8, 2, 9, 26, 5, 9, CIN); f(8, 2, 3, 8, 5, 9, CIN); f(26, 2, 3, 26, 5, 9, CIN)
f(16, 2, 9, 18, 4, 9, "air"); f(9, 4, 9, 14, 4, 9, IRONB); f(20, 4, 9, 25, 4, 9, IRONB)
for x in (11, 12): s(x, 4, 9, "air")
f(8, 6, 3, 26, 6, 9, RSP)
for (x, z) in ((12, 5), (13, 5), (21, 7), (22, 7), (22, 8)): s(x, 6, z, "air")
for x in (9, 12, 15, 18, 21, 24): f(x, 2, 9, x, 5, 9, CH) if x in (9, 15, 24) else None
f(8, 5, 3, 26, 5, 3, W); f(8, 5, 9, 26, 5, 9, W)
# consoles inside the house: a bench of desks against the back wall, ore dials
for x0 in (10, 14, 20, 23):
    f(x0, 2, 4, x0 + 2, 2, 4, CINL + "[type=bottom]"); f(x0, 3, 4, x0 + 2, 3, 4, CINS + "[facing=south,half=bottom]"); s(x0 + 1, 4, 3, ORE)
for x in (11, 21): drums(E, [(x, 2, 7)]) if False else None
s(24, 2, 7, RBARREL + "[facing=up,open=false]"); s(10, 2, 8, DRUM + "[facing=up]"); rubble(E, [(25, 8, 1), (9, 3, 1)])
# ---- console desk rows in the hall: z=12 and z=22, two groups per row; each desk a base, a slanted stair panel, an ore dial behind
def desk(x, z, face, n=4):
    f(x, 2, z, x + n - 1, 2, z, CINL + "[type=bottom]")
    f(x, 3, z, x + n - 1, 3, z, CINS + "[facing=%s,half=bottom]" % face)
    for k in range(0, n, 2): s(x + k, 4, z + (1 if face == "north" else -1), ORE) if False else None
for (x, z, face) in ((5, 12, "south"), (24, 12, "south"), (5, 22, "north"), (24, 22, "north")):
    desk(x, z, face, 5)
    f(x, 2, z + (1 if face == "south" else -1), x + 4, 2, z + (1 if face == "south" else -1), CIN); s(x + 2, 3, z + (1 if face == "south" else -1), ORE)
for (x, z) in ((6, 14), (28, 14)): pass
# ---- piers and roof rails: four cinder piers (one broken), two rails along z, rods hung
for (x, z, brk) in ((11, 12, False), (23, 12, False), (11, 22, True), (23, 22, False)):
    pier(E, x, z, 2, 10, 2, brk)
rib(E, "z", 11, 10, 25, 11); rib(E, "z", 23, 10, 25, 11)
for (x, z) in ((11, 10), (11, 15), (11, 19), (23, 10), (23, 15), (23, 19), (23, 25)): rod(E, x, z, 11, 2) if g(x, 11, z) == RSP else None
# ---- the status board (west wall x=1): cinder field with ore dials and rod gauges
for (za, zb) in ((8, 14), (20, 26)):
    f(1, 3, za, 1, 8, zb, CIN); f(1, 9, za, 1, 9, zb, W); f(2, 2, za, 2, 2, zb, CINL + "[type=bottom]")
for (y, z) in ((4, 9), (4, 11), (4, 13), (4, 21), (4, 23), (4, 25), (6, 10), (6, 13), (6, 22), (6, 24), (8, 9), (8, 12), (8, 21), (7, 25)): s(1, y, z, ORE)
for z in (9, 12, 22, 25): f(2, 5, z, 2, 7, z, ROD + "[axis=y]")
# ---- the ductwork (east wall): plate runs at y=9 and y=7 with a downspout, rebar branches; the burst end hangs in the north-east
f(33, 9, 3, 33, 9, 31, RSP); f(33, 7, 8, 33, 7, 28, RS)
for z in (8, 14, 20, 28): f(33, 7, z, 33, 9, z, RS)
for z in (10, 12, 22, 24): f(32, 9, z, 32, 9, z, REBAR)
f(33, 2, 20, 33, 6, 20, RS); s(33, 2, 20, CIN)
s(33, 9, 5, "air"); s(33, 9, 6, "air"); s(33, 8, 4, RSP); s(32, 8, 4, REBAR)
spill(E, [(29, 5), (30, 5), (29, 6), (30, 6), (31, 6), (30, 7), (28, 6)])
drums(E, [(28, 2, 8), (31, 2, 8), (27, 2, 4), (29, 2, 4)]); s(30, 2, 3, DRUM + "[facing=east]")
rubble(E, [(27, 5, 1), (27, 6, 2), (27, 7, 1), (28, 3, 1), (31, 4, 1), (32, 5, 1), (32, 7, 2), (31, 8, 1), (29, 8, 1)])
# ---- cave: breach NW, humps and outcrops, ore, stalactites
for k, (x, z) in enumerate(((4, 4), (4, 30), (29, 30), (14, 30))): outcrop(E, x, z, k)
rubble(E, [(3, 9, 1), (3, 10, 2), (4, 10, 1), (3, 24, 2), (3, 25, 1), (9, 31, 1), (20, 31, 2), (21, 31, 1), (31, 22, 1), (31, 23, 2)])
for (x, y, z) in ((1, 5, 6), (1, 7, 27), (17, 6, 33), (24, 8, 33), (33, 5, 14), (33, 5, 26)): s(x, y, z, ORE)
for (x, z, n) in ((5, 8, 3), (4, 27, 2), (14, 16, 2), (20, 17, 2), (13, 26, 3), (28, 22, 2), (31, 31, 2), (22, 13, 1), (7, 17, 1)): drip(E, x, z, 11, n)
barrels(E, [(4, 2, 16), (4, 2, 18), (30, 2, 18)])
markers(E, [(9, 2, 15, "white"), (25, 2, 19, "white"), (9, 2, 19, "light_gray"), (25, 2, 15, "light_gray"), (17, 2, 12, "black"), (17, 2, 23, "gray"), (13, 1, 17, "cyan"), (21, 1, 17, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
