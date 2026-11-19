"""Toxic Caves / flow_entrance: THE CHECKPOINT (29 x 12 x 29, doors W, N, E, S at the middle of each side).
Where the plant checked who came in: a guard booth (cinder, barred window, scrap roof) in the middle with a siren on a pole, cinder barriers forcing a chicane round it,
a gantry over the north-south road with a hanging scrap sign and a uranium lamp, a queue rail of bars along the east side, a stack of drums by the west wall, and the
south-west corner cracked open (radrock spill, ore, a seep)."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from toxic_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("toxic", "flow_entrance")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 28, 11, 28, W)
f(0, 1, 0, 28, 1, 28, R)
air(2, 2, 2, 26, 10, 26)
for sd in "nsew": gate(E, sd, 14, 29)
put_jigsaws(E, jig)
# ---- the guard booth (5 x 5, centre), barred window on all four sides low, a door gap south, scrap roof, siren on the roof
for x in range(12, 17):
    for z in range(12, 17):
        if x in (12, 16) or z in (12, 16): f(x, 2, z, x, 4, z, CIN)
air(14, 2, 16, 14, 3, 16)
for (x, z) in ((13, 12), (15, 12), (12, 13), (12, 15), (16, 13), (16, 15)): s(x, 3, z, "iron_bars")
for (x, z) in ((13, 12), (15, 12), (16, 13), (16, 15), (12, 13), (12, 15)): s(x, 4, z, "iron_bars")
f(11, 5, 11, 17, 5, 17, RSP); air(15, 5, 13, 16, 5, 14)
s(14, 6, 14, CH); s(14, 7, 14, CH); s(14, 8, 14, A + "nuclear_siren[facing=up]") if False else s(14, 8, 14, "lightning_rod[facing=up]")
s(13, 2, 13, "stone_brick_stairs[facing=south,half=bottom]"); s(15, 2, 13, "lectern[facing=south,has_book=false]"); s(15, 2, 15, BARREL + "[facing=up]")
s(14, 4, 15, "chain[axis=y]") if False else None
s(13, 4, 14, ROD + "[axis=y]") if False else None
f(14, 3, 14, 14, 3, 14, "air")
s(13, 2, 15, "redstone_lamp[lit=false]")
# ---- cinder barriers forming the chicane (jersey blocks: stairs and slabs, a wall run)
for (x1, x2, z) in ((7, 10, 9), (18, 21, 9), (7, 10, 19), (18, 21, 19)):
    f(x1, 2, z, x2, 2, z, CIN); f(x1, 3, z, x2, 3, z, CINL + "[type=bottom]")
for (x, z1, z2) in ((9, 7, 7), (19, 21, 21)):
    pass
for (x, z) in ((6, 9), (22, 9), (6, 19), (22, 19)):
    s(x, 2, z, CINS + "[facing=%s,half=bottom]" % ("east" if x < 14 else "west"))
s(11, 2, 9, CINS + "[facing=west,half=bottom]"); s(17, 2, 9, CINS + "[facing=east,half=bottom]"); s(11, 2, 19, CINS + "[facing=west,half=bottom]"); s(17, 2, 19, CINS + "[facing=east,half=bottom]")
# ---- the gantry over the north road: two columns and a beam, a scrap sign on chains, a lamp
for x in (11, 17): f(x, 2, 5, x, 8, 5, CH)
f(11, 9, 5, 17, 9, 5, RS)
for x in (13, 15): s(x, 8, 5, "chain[axis=y]"); s(x, 7, 5, "chain[axis=y]")
f(13, 5, 5, 15, 6, 5, RSP)
s(13, 7, 5, "chain[axis=y]") if False else None
for x in (13, 15): s(x, 7, 5, "chain[axis=y]")
s(14, 8, 5, "chain[axis=y]"); s(14, 7, 5, ROD + "[axis=y]")
# ---- queue rail along the east side, bars with posts; drums by the west wall
f(23, 2, 4, 23, 2, 12, "iron_bars"); f(23, 2, 16, 23, 2, 24, "iron_bars")
for z in (4, 8, 12, 16, 20, 24): s(23, 3, z, CH)
for z in (4, 8, 12, 16, 20, 24): s(23, 2, z, CH)
for (x, z) in ((3, 5), (3, 6), (4, 5), (3, 7)): s(x, 2, z, DRUM + "[facing=up]")
s(3, 3, 5, DRUM + "[facing=up]"); s(3, 3, 6, DRUM + "[facing=up]"); s(4, 2, 7, DRUM + "[facing=west]")
s(3, 2, 9, WASTE)
# ---- poles with uranium lamps at the corners
for (x, z) in ((3, 3), (25, 3), (25, 25)):
    f(x, 2, z, x, 7, z, CH); s(x, 8, z, ROD + "[axis=y]")
# ---- the south-west corner cracked open: hand-drawn heights
H = {21: (3, 2, 1, 0, 0), 22: (4, 3, 2, 1, 0), 23: (6, 5, 3, 2, 1), 24: (7, 6, 4, 3, 2), 25: (8, 7, 5, 4, 2), 26: (8, 7, 6, 4, 3)}
for z, hs in H.items():
    for i, h in enumerate(hs):
        for y in range(2, 2 + h): s(2 + i, y, z, ORE if (i * 3 + y + z) % 13 == 0 else R)
for (x, z) in ((6, 25), (5, 24)): s(x, 2, z, A + "sulfur_cluster[facing=up]")
f(2, 8, 24, 5, 10, 26, R)
for (x, z) in ((3, 24), (4, 25)): s(x, 7, z, DRIP)
s(5, 1, 23, ACID); s(4, 1, 23, ACID); s(5, 0, 23, ACIDR); s(4, 0, 23, ACIDR)
markers(E, [(10, 2, 5, "white"), (18, 2, 5, "white"), (5, 2, 14, "light_gray"), (23, 2, 14, "light_gray") if False else (21, 2, 14, "light_gray"), (10, 2, 23, "black"), (18, 2, 23, "gray"), (14, 2, 8, "cyan"), (14, 2, 20, "yellow")])
finish(E, OUT)
print("saved", OUT)
