"""Draugr / flow_court_b: THE LONGHOUSE (35 x 13 x 35, gates W and E at z = 17).
A dead hall of timber set in the barrow: a long fire trench down the middle (north-south, with a stone crossing on the doors' axis), benches of spruce along both sides of it with
tables of slabs, rafters of spruce logs across the roof on posts, a raised sleeping platform of planks in each of the two back corners with hay and barrels, shield racks of bars
on the walls, the south end heaved with earth where the mound pressed in, hanging roots, patchy earth floor."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from draugr_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("draugr", "flow_court_b")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 34, 12, 34, W); f(0, 1, 0, 34, 1, 34, COB)
air(2, 2, 2, 32, 11, 32)
gate(E, "w", 17, 35); gate(E, "e", 17, 35); put_jigsaws(E, jig)
# the fire trench: stone-lined, soul fires every third cell, a crossing at z = 16..18
for z in list(range(6, 16)) + list(range(19, 29)):
    for x in (16, 18): s(x, 1, z, W)
    s(17, 1, z, W); s(17, 2, z, FIRE) if z % 3 == 0 else None
# benches and tables either side of the trench
for z in list(range(7, 15)) + list(range(20, 28)):
    s(14, 2, z, SPST + "[facing=east,half=bottom]"); s(20, 2, z, SPST + "[facing=west,half=bottom]")
for z in (8, 12, 22, 26):
    for x in (12, 22): f(x, 2, z, x, 2, z + 1, SPSL + "[type=bottom]") if False else None
    s(12, 2, z, "spruce_fence"); s(12, 3, z, SPSL + "[type=top]"); s(22, 2, z, "spruce_fence"); s(22, 3, z, SPSL + "[type=top]")
    s(12, 4, z, "candle[candles=3,lit=false]") if z in (8, 26) else None
# rafters: posts down both sides, logs across
for x in (6, 28):
    for z in (6, 12, 22, 28): post(E, x, z, 2, 10)
    f(x, 10, 6, x, 10, 28, LOG + "[axis=z]")
for z in (6, 12, 22, 28): f(6, 10, z, 28, 10, z, LOG + "[axis=x]")
f(6, 11, 17, 28, 11, 17, LOG + "[axis=x]")
for (x, z) in ((10, 9), (24, 9), (10, 25), (24, 25)): hang(E, x, z, 9, 2)
# sleeping platforms in the north-west and north-east corners
for (x1, x2) in ((3, 8), (26, 31)):
    f(x1, 2, 3, x2, 2, 6, SP); f(x1, 3, 3, x2, 3, 3, "hay_block[axis=x]") if False else None
    for x in range(x1, x2 + 1, 2): s(x, 3, 3, "hay_block[axis=x]"); s(x, 3, 4, "hay_block[axis=x]")
    s(x1, 3, 6, "barrel[facing=up]"); s(x2, 3, 6, "barrel[facing=up]")
# shield racks: bars with a ring on the long walls
for z in (10, 24):
    for (x, d) in ((2, 1), (32, -1)):
        f(x, 3, z, x, 5, z + 1, "iron_bars")
# the mound's weight, south: earth and stone heaped, roots
heap(E, 8, 29, 4, 4); heap(E, 26, 30, 4, 3); heap(E, 17, 32, 3, 3)
for (x, z) in ((10, 28), (24, 28), (18, 30), (6, 24), (28, 8), (6, 10)): roots(E, x, z, 3)
for (cx, cz, rx, rz, b) in ((9, 10, 4, 4, DIRT), (25, 20, 4, 5, POD), (10, 24, 4, 3, GRAV), (26, 10, 3, 3, DIRT), (5, 17, 3, 3, POD), (29, 17, 3, 3, GRAV)): earth(E, cx, cz, rx, rz, b)
markers(E, [(10, 2, 10, "white"), (24, 2, 10, "white"), (10, 2, 24, "light_gray"), (24, 2, 24, "light_gray"), (5, 2, 17, "black"), (29, 2, 17, "gray"), (17, 2, 4, "cyan"), (17, 2, 30, "yellow")])
finish(E, OUT); print("saved", OUT)
