"""Dwemer / flow_court_b: THE FORGE ROW (35 x 13 x 35, gates W and E at z = 17).
A row of three forges in arched bays along the north wall (each: a blast furnace, an anvil, a grindstone, a rack of iron blocks), their flues of dwemer pipe rising through the roof; a
long quenching channel of water down the south side (contained in the floor) with a plate bridge; a crane rail across the hall with a crucible on a chain; benches of smooth stone; slag
and soot patches on the floor, the second forge cold and collapsed."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from dwemer_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("dwemer", "flow_court_b")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 34, 12, 34, W); f(0, 1, 0, 34, 1, 34, SM)
air(2, 2, 2, 32, 11, 32)
gate(E, "w", 17, 35); gate(E, "e", 17, 35); put_jigsaws(E, jig)
# three forge bays in the north wall (z=2..6), each 7 wide, with arches
for k, x0 in enumerate((5, 14, 23)):
    air(x0, 2, 1, x0 + 6, 7, 1)
    f(x0, 2, 1, x0, 8, 1, CH); f(x0 + 6, 2, 1, x0 + 6, 8, 1, CH)
    s(x0 + 1, 7, 1, BST + "[facing=east,half=top]"); s(x0 + 5, 7, 1, BST + "[facing=west,half=top]")
    cold = (k == 1)
    f(x0 + 2, 2, 2, x0 + 4, 3, 2, MB)
    if not cold:
        s(x0 + 3, 3, 2, "blast_furnace[facing=south,lit=false]"); s(x0 + 3, 2, 2, "blast_furnace[facing=south,lit=false]")
        pipe_v(E, x0 + 3, 2, 4, 12) if False else None
    else:
        s(x0 + 3, 2, 2, "furnace[facing=south,lit=false]"); heap(E, x0 + 3, 4, 2, 2)
    s(x0 + 1, 2, 3, "anvil[facing=east]"); s(x0 + 5, 2, 3, "grindstone[face=floor,facing=north]")
    f(x0 + 1, 2, 5, x0 + 5, 2, 5, SM); f(x0 + 1, 3, 5, x0 + 5, 3, 5, SSL + "[type=bottom]") if False else None
    for i in (1, 3, 5): s(x0 + i, 3, 5, "iron_block") if (i + k) % 2 == 0 else s(x0 + i, 3, 5, SSL + "[type=bottom]")
    for y in range(8, 12): s(x0 + 3, y, 1, PIPE + "[axis=y]") if g(x0 + 3, y, 1) == "air" else s(x0 + 3, y, 1, PIPE + "[axis=y]")
    s(x0 + 3, 8, 2, "chain[axis=y]") if False else None
# the quenching channel (water at y=1 in the floor, floor all round) with a plate bridge
f(6, 0, 27, 28, 0, 29, "smooth_stone"); f(6, 1, 27, 28, 1, 29, "water")
f(16, 1, 27, 18, 1, 29, MB)
for x in range(5, 30):
    if not 16 <= x <= 18: s(x, 2, 26, "iron_bars"); s(x, 2, 30, "iron_bars")
f(5, 1, 27, 5, 1, 29, W); f(29, 1, 27, 29, 1, 29, W)
f(5, 2, 27, 5, 2, 29, "iron_bars") if False else None
# the crane rail: columns, a rail along x at y=10, a crucible on a chain
for x in (4, 30): f(x, 2, 17, x, 9, 17, CH) if False else None
for z in (11, 23):
    for x in (4, 30): column(E, x, z, 2, 9)
    f(4, 10, z, 30, 10, z, MB) if False else f(4, 10, z, 30, 10, z, PIPE + "[axis=x]")
f(10, 10, 11, 10, 10, 23, PIPE + "[axis=z]"); f(24, 10, 11, 24, 10, 23, PIPE + "[axis=z]")
f(17, 7, 17, 17, 9, 17, "chain[axis=y]") if False else None
f(10, 7, 17, 10, 9, 17, "chain[axis=y]"); s(10, 6, 17, "cauldron"); s(10, 5, 17, "air")
for (x, z) in ((14, 14), (20, 14), (14, 20), (20, 20)): hang(E, x, z, 9, 2)
# soot and slag: broad patches
for (cx, cz, rx, rz, b) in ((10, 8, 4, 3, "blackstone"), (28, 8, 4, 3, "blackstone"), (18, 22, 5, 3, PA), (7, 22, 3, 3, CR), (29, 22, 3, 3, PA)): floor_patch(E, cx, cz, rx, rz, b)
heap(E, 31, 30, 3, 3)
markers(E, [(10, 2, 10, "white"), (24, 2, 10, "white"), (10, 2, 24, "light_gray"), (24, 2, 24, "light_gray"), (6, 2, 17, "black"), (28, 2, 17, "gray"), (17, 2, 14, "cyan"), (17, 2, 21, "yellow")])
finish(E, OUT); print("saved", OUT)
