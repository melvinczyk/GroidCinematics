"""Asterion / flow_court_c: THE MINOS GARDEN (45 x 12 x 45, gates W, N and S).
A cloister the labyrinth swallowed: a square colonnade walk round a sunken-looking garden (a step down onto moss), a dry fountain basin with a mazesteel spout at the crossing of the
paths, paths of ancient stone to the three gates, beds of moss and mossy stone drawn by hand, a fallen column on the south walk, braziers at the path ends, the roof of the east walk
fallen in with a heap, greek fire lanterns on chains along the colonnade."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from asterion_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("asterion", "flow_court_c")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 44, 11, 44, W); f(0, 1, 0, 44, 1, 44, ST_)
air(2, 2, 2, 42, 10, 42)
gate(E, "w", 22, 45); gate(E, "n", 22, 45); gate(E, "s", 22, 45); put_jigsaws(E, jig)
# the walk (4 wide) ring is at floor level; the garden inside (x,z 8..36) is a step down: floor y=0 moss over the base, walk edge of slabs
f(8, 0, 8, 36, 0, 36, MOSS); f(8, 1, 8, 36, 1, 36, "air")
for x in range(7, 38):
    for z in range(7, 38):
        if (x in (7, 37) or z in (7, 37)) and 7 <= x <= 37 and 7 <= z <= 37: s(x, 1, z, SSL + "[type=top]")
# paths of stone to the gates across the garden (floor back up to y=1)
f(21, 1, 8, 23, 1, 36, ST_); f(2, 1, 21, 21, 1, 23, ST_)
f(21, 1, 8, 23, 1, 36, ST_)
f(22, 1, 8, 22, 1, 36, PM) if False else None
for z in range(8, 37):
    for x in (21, 22, 23): s(x, 0, z, ST_) if False else None
# colonnade: pillars at x=7,37 and z=7,37 every 5, beams, lanterns
for t in range(7, 38, 5):
    for (x, z) in ((7, t), (37, t), (t, 7), (t, 37)):
        if abs(x - 22) <= 2 or abs(z - 22) <= 2: continue
        column(E, x, z, 1, 9)
f(7, 10, 7, 37, 10, 7, PM); f(7, 10, 37, 37, 10, 37, PM); f(7, 10, 7, 7, 10, 37, PM); f(37, 10, 7, 37, 10, 37, PM)
for t in (12, 17, 27, 32):
    hang(E, t, 7, 9, 2); hang(E, t, 37, 9, 2); hang(E, 7, t, 9, 2); hang(E, 37, t, 9, 2)
# the dry fountain at the crossing: a basin ring, a spout
for x in range(18, 27):
    for z in range(18, 27):
        r = math.hypot(x - 22, z - 22)
        if 3.0 <= r <= 4.4: s(x, 1, z, MB); s(x, 2, z, SSL + "[type=bottom]") if r >= 3.8 else None
        if r <= 3.0: s(x, 0, z, ST_)
f(22, 1, 22, 22, 3, 22, PIL); s(22, 4, 22, PM)
# braziers at the ends of the paths
for (x, z) in ((20, 4), (24, 4), (20, 40), (24, 40), (4, 20), (4, 24)): s(x, 2, z, MBLK); s(x, 3, z, BRAZ)
# fallen column across the south walk, east walk roof down
for y in range(3, 10): s(14, y, 37, "air")
s(14, 2, 37, BST + "[facing=north,half=top]")
f(8, 1, 38, 12, 1, 38, PIL + "[axis=x]") if False else None
heap(E, 40, 14, 3, 3); heap(E, 39, 30, 2, 2)
for (cx, cz, rx, rz) in ((14, 14, 5, 5), (30, 30, 5, 4), (14, 30, 4, 4)): patch(E, cx, cz, rx, rz, MS, ("asterion_ancient_moss",), 0)
moss_patch(E, 38, 15, 3, 4); moss_patch(E, 5, 38, 3, 3); mossy_stone(E, 22, 30, 1, 5); mossy_stone(E, 10, 22, 5, 1)
markers(E, [(14, 1, 14, "white"), (30, 1, 14, "white"), (14, 1, 30, "light_gray"), (30, 1, 30, "light_gray"), (22, 1, 12, "black"), (22, 1, 32, "gray"), (12, 1, 22, "cyan"), (32, 1, 22, "yellow")])
finish(E, OUT); print("saved", OUT)
