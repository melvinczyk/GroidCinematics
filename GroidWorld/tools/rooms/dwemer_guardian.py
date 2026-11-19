"""Dwemer / flow_guardian: THE AUTOMATON HALL (45 x 17 x 45, one gate in the south).
The hall where the works' guardian was built and still waits: the automaton (a seated hulk of dwemer brass, legs, trunk, shoulders, a head with two lit eyes) in an assembly cradle at the
north end with gantries either side at y=7 and a stair from the south at each, spare limbs (arms of pipe, a head of gear blocks) on racks along the aisles, brass columns, pipes in the
roof, hanging lanterns and a chain hoist with a crate; the east gantry has sagged."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from dwemer_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("dwemer", "flow_guardian")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 44, 16, 44, W); f(0, 1, 0, 44, 1, 44, SM)
C = 22
for x in range(2, 43):
    dx = abs(x - C)
    top = 15 if dx <= 4 else 14 if dx <= 8 else 12
    air(x, 2, 2, x, top, 42)
gate(E, "s", 22, 45); put_jigsaws(E, jig)
# the cradle: a stepped base, the seated automaton
f(14, 2, 2, 30, 2, 10, PA); f(16, 3, 3, 28, 3, 9, MB)
f(18, 4, 4, 26, 4, 8, MB)                                          # seat and thighs
f(19, 5, 4, 25, 9, 6, MB); f(20, 10, 4, 24, 11, 6, GEAR if False else MB)      # trunk and chest
f(17, 9, 4, 18, 10, 6, MB); f(26, 9, 4, 27, 10, 6, MB)                           # shoulders
f(16, 5, 6, 17, 8, 7, PIPE + "[axis=y]"); f(27, 5, 6, 28, 8, 7, PIPE + "[axis=y]")     # arms down to the knees
f(21, 12, 4, 23, 13, 6, MB); s(21, 13, 6, "lantern[hanging=false]") if False else None
s(21, 12, 7, "sea_lantern") if False else None
f(21, 11, 7, 23, 11, 7, MB)
s(21, 12, 7, "lantern[hanging=false]"); s(23, 12, 7, "lantern[hanging=false]")                # the eyes, lit
f(18, 4, 9, 19, 5, 9, PIPE + "[axis=y]"); f(25, 4, 9, 26, 5, 9, PIPE + "[axis=y]")         # shins to the footrest
f(17, 3, 10, 27, 3, 10, MB) if False else None
for x in range(16, 29): s(x, 2, 11, PST + "[facing=south,half=bottom]") if False else None
for x in range(17, 28): s(x, 2, 11, "polished_andesite_stairs[facing=south,half=bottom]")
# gantries at y=7 (foot 8) along both side walls, stairs from the south, rails
for (xa, xb, xs, sx_) in ((2, 8, 4, 1), (36, 42, 39, -1)):
    f(xa, 7, 14, xb, 7, 36, PA); xi = xb if sx_ > 0 else xa
    f(xi, 8, 14, xi, 8, 36, "iron_bars")
    for z in range(16, 36, 6): column(E, xi, z, 2, 6)
    for i in range(6):
        z = 41 - i
        for x in (xs, xs + sx_):
            s(x, 2 + i, z, BST + "[facing=north,half=bottom]")
            if i: f(x, 2, z, x, 1 + i, z, W)
    for x in (xs, xs + sx_):
        for z in range(37, 42): s(x, 7, z, "air"); s(x, 8, z, "air")
        s(x, 7, 36, BST + "[facing=north,half=bottom]")
        for z in range(14, 36): pass
# racks of spare limbs along the aisles under the gantries
for (x, d) in ((3, 1), (41, -1)):
    for z in (18, 24, 30):
        f(x, 2, z, x, 2, z + 2, MB); f(x, 3, z, x, 3, z + 2, PIPE + "[axis=z]")
        s(x + d, 2, z + 1, "iron_bars")
f(2, 2, 14, 8, 6, 14, "air") if False else None
# columns and roof pipes, lanterns, the chain hoist and crate
for (x, z) in ((14, 16), (30, 16), (14, 28), (30, 28), (14, 38), (30, 38)): column(E, x, z, 2, 12)
for z in (16, 28, 38): f(14, 12, z, 30, 12, z, PIPE + "[axis=x]")
for (x, z) in ((18, 20), (26, 20), (18, 32), (26, 32)): hang(E, x, z, 11, 3)
f(22, 10, 24, 22, 15, 24, "chain[axis=y]"); s(22, 9, 24, "chain[axis=y]"); s(22, 8, 24, "barrel[facing=up]"); s(22, 7, 24, "barrel[facing=up]")
f(22, 14, 24, 22, 14, 24, "chain[axis=y]")
# the east gantry has sagged: cells missing and rubble
for z in range(20, 27):
    for x in range(36, 42): s(x, 7, z, "air") if (x + z) % 3 else None
heap(E, 38, 23, 3, 3)
for (cx, cz, rx, rz, b) in ((22, 20, 5, 3, PA), (22, 34, 6, 3, CR), (10, 40, 3, 2, CR), (34, 12, 4, 3, PA)): floor_patch(E, cx, cz, rx, rz, b)
markers(E, [(14, 2, 14, "white"), (30, 2, 14, "white"), (16, 2, 24, "light_gray"), (28, 2, 24, "light_gray"), (22, 2, 16, "black"), (22, 2, 28, "gray"), (18, 2, 38, "cyan"), (26, 2, 38, "yellow")])
finish(E, OUT); print("saved", OUT)
