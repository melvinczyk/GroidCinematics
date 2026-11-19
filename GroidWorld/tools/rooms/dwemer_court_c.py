"""Dwemer / flow_court_c: THE STEAM CISTERN (45 x 12 x 45, gates W, N and S).
A round cistern of the works: a basin of still water (contained in the floor) with a brass-ringed rim, a stone causeway cross from the three gates to a central pump-stack of dwemer
pipe and gear-blocks, a brass catwalk ring round the stack at y=4 reached by steps from the causeway, overflow pipes of brass in the walls with drips, columns on the rim, a collapsed
quarter in the south-east where the basin wall has cracked."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from dwemer_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("dwemer", "flow_court_c")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 44, 11, 44, W); f(0, 1, 0, 44, 1, 44, SM)
air(2, 2, 2, 42, 10, 42)
gate(E, "w", 22, 45); gate(E, "n", 22, 45); gate(E, "s", 22, 45); put_jigsaws(E, jig)
C = 22
# the basin: water at y=1 in a round pool r<=15, a ring of brass at r 15..16, causeways of stone across it
for x in range(C - 17, C + 18):
    for z in range(C - 17, C + 18):
        r = math.hypot(x - C, z - C)
        if r <= 15.2:
            f(x, 0, z, x, 0, z, SM); s(x, 1, z, "water")
        elif r <= 16.3: s(x, 1, z, MB)
f(21, 1, 6, 23, 1, 38, PA); f(6, 1, 21, 21, 1, 23, PA)
f(21, 0, 6, 23, 0, 38, SM) if False else None
# rails on the causeways
for z in range(8, 37):
    if z not in (20, 21, 22, 23, 24): s(20, 2, z, "iron_bars"); s(24, 2, z, "iron_bars")
for x in range(8, 20): s(x, 2, 20, "iron_bars"); s(x, 2, 24, "iron_bars")
# the pump stack: gear-block hub, pipes, a catwalk ring at y=4 and steps up from each causeway
for x in range(C - 5, C + 6):
    for z in range(C - 5, C + 6):
        r = math.hypot(x - C, z - C)
        if r <= 2.4: f(x, 2, z, x, 9, z, MB if r > 1.2 else GEAR)
        if 3.6 <= r <= 5.0: s(x, 4, z, MB if (x + z) % 3 else PA)
        if 4.6 <= r <= 5.2: s(x, 5, z, "iron_bars")
for (dx, dz) in ((1, 0), (-1, 0), (0, 1), (0, -1)):
    for i, r_ in enumerate((9, 8, 7)):
        pass
for z in (21, 22, 23): s(C - 8 if False else 14, 2, z, BST + "[facing=east,half=bottom]"); s(15, 3, z, BST + "[facing=east,half=bottom]"); s(16, 4, z, BST + "[facing=east,half=bottom]") if False else None
for x in (21, 22, 23): s(x, 2, 14, BST + "[facing=south,half=bottom]"); s(x, 3, 15, BST + "[facing=south,half=bottom]") if False else None
for z in (21, 22, 23):
    f(15, 2, z, 15, 2, z, PA); s(16, 3, z, BST + "[facing=east,half=bottom]") if False else None
f(17, 4, 21, 17, 4, 23, MB)
for (x, z) in ((21, 17), (22, 17), (23, 17)): s(x, 4, z, MB)
for x in (21, 22, 23): s(x, 3, 18, BST + "[facing=south,half=bottom]") if False else None
for z in (21, 22, 23):
    s(14, 2, z, BST + "[facing=east,half=bottom]"); f(15, 2, z, 15, 3, z, PA); s(16, 4, z, BST + "[facing=east,half=bottom]") if False else None
    f(15, 4, z, 16, 4, z, MB) if False else None
# overhead: the pump stack's pipes go to the roof; overflow pipes down the walls
pipe_v(E, C, C, 10, 10)
for (x, z) in ((C - 1, C - 1), (C + 1, C + 1)): pipe_v(E, x, z, 10, 10)
for (x, z) in ((2, 10), (2, 34), (42, 10), (42, 34), (10, 2), (34, 2)):
    pipe_v(E, x, z, 4, 9); s(x, 3, z, "water") if False else None
for (x, z) in ((3, 10), (3, 34)): s(x, 3, z, DRIP) if False else None
# rim columns with lanterns
for k in range(12):
    x = C + int(round(18.5 * math.cos(math.radians(k * 30 + 15)))); z = C + int(round(18.5 * math.sin(math.radians(k * 30 + 15))))
    if 3 <= x <= 41 and 3 <= z <= 41 and not (abs(x - C) <= 2 or abs(z - C) <= 2): column(E, x, z, 2, 9); hang(E, x + (1 if x < C else -1), z, 8, 2) if False else None
for (x, z) in ((12, 12), (32, 12), (12, 32), (32, 32), (22, 12), (22, 32)): hang(E, x, z, 9, 2)
# the south-east quarter cracked: basin wall broken, water gone from there (floor heaved), heap
for x in range(30, 40):
    for z in range(30, 40):
        r = math.hypot(x - C, z - C)
        if r <= 15.5 and g(x, 1, z) == "water": s(x, 1, z, CR); s(x, 0, z, SM)
heap(E, 34, 34, 4, 3); heap(E, 37, 31, 2, 2)
for (cx, cz, rx, rz, b) in ((8, 8, 4, 4, CR), (36, 8, 3, 3, PA), (8, 36, 3, 3, PA), (36, 36, 3, 3, CR)): floor_patch(E, cx, cz, rx, rz, b)
markers(E, [(22, 2, 8, "white"), (22, 2, 36, "white"), (8, 2, 22, "light_gray"), (3, 2, 3, "light_gray"), (3, 2, 41, "black"), (41, 2, 3, "gray"), (22, 5, 17, "cyan") if False else (41, 2, 41, "cyan"), (22, 2, 12, "yellow")])
finish(E, OUT); print("saved", OUT)
