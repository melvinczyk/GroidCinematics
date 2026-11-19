"""Dwemer / flow_entrance: THE GEAR GATE (29 x 12 x 29, doors W, N, E, S).
The hub where the works' four roads meet: a round brass plate in the floor with a ring of pipe, a wall gear over each door that once drove its portcullis (a toothed ring on a hub, with
its chain), counterweights (iron blocks on chains) hanging in the corners, four columns with brass feet, pipes along the walls with a valve wheel of bars, lanterns, the south-east
corner fallen."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from dwemer_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("dwemer", "flow_entrance")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 28, 11, 28, W); f(0, 1, 0, 28, 1, 28, SM)
air(2, 2, 2, 26, 10, 26)
for sd in "nsew": gate(E, sd, 14, 29)
put_jigsaws(E, jig)
C = 14
for x in range(C - 6, C + 7):
    for z in range(C - 6, C + 7):
        r = math.hypot(x - C, z - C)
        if r <= 3.4: s(x, 1, z, MB if r > 1.4 else GEAR)
        if 4.6 <= r <= 5.5: s(x, 1, z, PA)
        if 5.8 <= r <= 6.4: s(x, 1, z, MB)
# wall gears over each door (ring + hub + spokes), in the wall plane
for z in (2, 26):
    for a in range(-3, 4):
        for b in range(-3, 4):
            d = math.hypot(a, b)
            if 2.2 <= d <= 3.4 or d <= 1.2 or (a == 0 or b == 0) and d > 1: s(C + a, 8 + b, z, GEAR if d <= 1.2 else MB) if 3 <= 8 + b <= 10 else None
for x in (2, 26):
    for a in range(-3, 4):
        for b in range(-3, 4):
            d = math.hypot(a, b)
            if 2.2 <= d <= 3.4 or d <= 1.2 or (a == 0 or b == 0) and d > 1: s(x, 8 + b, C + a, GEAR if d <= 1.2 else MB) if 3 <= 8 + b <= 10 else None
# columns with brass feet, pipes
for (x, z) in ((7, 7), (21, 7), (7, 21), (21, 21)): column(E, x, z, 2, 9)
f(7, 10, 7, 21, 10, 7, PIPE + "[axis=x]"); f(7, 10, 21, 21, 10, 21, PIPE + "[axis=x]"); f(7, 10, 7, 7, 10, 21, PIPE + "[axis=z]"); f(21, 10, 7, 21, 10, 21, PIPE + "[axis=z]")
for (x, z) in ((11, 11), (17, 11), (11, 17), (17, 17)): hang(E, x, z, 9, 2)
# counterweights hanging in the corners: iron block on a chain from the roof
for (x, z) in ((4, 4), (24, 4), (4, 24)):
    f(x, 6, z, x, 10, z, "chain[axis=y]"); s(x, 5, z, "iron_block"); s(x, 4, z, "iron_block")
# a valve wheel on the north wall: a ring of bars with a hub
for a in range(-2, 3):
    for b in range(-2, 3):
        d = math.hypot(a, b)
        if 1.6 <= d <= 2.4: s(C + a + 7, 5 + b, 2, "iron_bars") if False else None
# the south-east corner fallen
heap(E, 24, 24, 3, 3); heap(E, 22, 26, 2, 2)
for y in range(3, 9): s(21, y, 21, "air") if False else None
for (cx, cz, rx, rz, b) in ((6, 6, 3, 3, PA), (22, 6, 3, 3, CR), (6, 22, 3, 3, CR), (14, 14, 4, 4, PA)): floor_patch(E, cx, cz, rx, rz, b)
markers(E, [(10, 2, 5, "white"), (18, 2, 23, "white"), (5, 2, 10, "light_gray"), (23, 2, 18, "light_gray"), (10, 2, 14, "black"), (18, 2, 14, "gray"), (14, 2, 9, "cyan"), (14, 2, 19, "yellow")])
finish(E, OUT); print("saved", OUT)
