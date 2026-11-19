"""Archaion / flow_court_c: THE CATACOMB CROSSING (45 x 12 x 45, gates W, N and S).
A crypt crossroads: three vaulted arms meeting in a square chamber with an open sarcophagus on a step (its lid shoved onto the floor), kokhim niches in the arm walls (skull, bones,
a lantern, an empty one), pairs of low columns, bone heaps by the walls, the east wing a sculk-grown bay behind a half-collapsed arch."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from archaion_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("archaion", "flow_court_c")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 44, 11, 44, W); f(0, 1, 0, 44, 1, 44, T)
C = 22
for x in range(2, 43):
    for z in range(2, 43):
        dx, dz = abs(x - C), abs(z - C)
        h = 0
        if dx <= 4: h = max(h, {0: 9, 1: 9, 2: 8, 3: 7, 4: 6}[dx])
        if dz <= 4: h = max(h, {0: 9, 1: 9, 2: 8, 3: 7, 4: 6}[dz]) if (x <= C or dz <= 4) else h
        if max(dx, dz) <= 8: h = max(h, 8 if max(dx, dz) <= 6 else 7)
        if h and not (x > C + 8 and dz <= 4 and False): air(x, 2, z, x, h, z)
f(2, 1, 2, 42, 1, 42, T)
# the east arm is not an arm: a bay behind a broken arch
f(31, 2, 18, 42, 8, 26, W); air(33, 2, 19, 41, 6, 25)
air(29, 2, 19, 32, 6, 25)
gate(E, "w", 22, 45); gate(E, "n", 22, 45); gate(E, "s", 22, 45); put_jigsaws(E, jig)
# chamber: sarcophagus on a step, lid on the floor, pairs of columns
f(19, 2, 19, 25, 2, 25, PD); f(20, 3, 20, 24, 3, 24, PD)
f(21, 4, 21, 23, 4, 23, RB); air(22, 4, 22, 22, 4, 22) if False else None
s(22, 4, 22, "bone_block[axis=z]"); s(22, 5, 22, "skeleton_skull[rotation=8]")
f(21, 5, 21, 21, 5, 23, "air") if False else None
f(26, 2, 21, 28, 2, 22, RB); s(26, 3, 21, "cobbled_deepslate_slab[type=bottom]")
for (x, z) in ((17, 17), (27, 17), (17, 27), (27, 27)): column(E, x, z, 2, 7)
for (x, z) in ((19, 20), (25, 20)): pass
# niches in the arm walls: 3 high, a different thing in each
for k, z in enumerate((6, 10, 34, 38)):
    for (xw, face) in ((18, "e"), (26, "w")):
        if z in (34, 38) and False: continue
        xx = xw - 1 if xw == 18 else xw + 1
        air(xx, 3, z, xx, 5, z + 1)
        kind = (k + (xw == 18)) % 4
        if kind == 0: s(xx, 3, z, "bone_block[axis=z]"); s(xx, 4, z, "skeleton_skull[rotation=%d]" % (12 if xx > C else 4))
        if kind == 1: s(xx, 3, z, LAMP + "[hanging=false]")
        if kind == 2: s(xx, 3, z, "bone_block[axis=y]"); s(xx, 3, z + 1, "bone_block[axis=z]")
for k, x in enumerate((6, 10, 14)):
    for z in (18, 26):
        zz = z - 1 if z == 18 else z + 1
        if x == 14: continue
        air(x, 3, zz, x + 1, 5, zz); 
        if k % 2 == 0: s(x, 3, zz, LAMP + "[hanging=false]")
        else: s(x, 3, zz, "bone_block[axis=x]"); s(x + 1, 3, zz, "bone_block[axis=x]"); s(x + 1, 4, zz, "skeleton_skull[rotation=%d]" % (8 if zz < C else 0))
for (x, z) in ((6, 22), (38, 22) if False else (5, 22)): pass
for z in (8, 36): hang(E, 22, z, 8, 2)
for x in (8, ): hang(E, 8, 22, 8, 2)
hang(E, 22, 22, 9, 2) if False else None
f(34, 2, 19, 40, 2, 25, SK) if False else None
sculk_patch(E, 37, 22, 4, 3); sculk_patch(E, 22, 10, 3, 3); sculk_patch(E, 10, 22, 3, 3); sculk_patch(E, 22, 36, 3, 3)
for (cx, cz, rx, rz) in ((22, 22, 8, 8), (22, 8, 3, 4), (8, 22, 4, 3)): crack(E, cx, cz, rx, rz)
heap(E, 36, 24, 2, 2); heap(E, 5, 8, 2, 2) if False else None
for (x, z) in ((20, 42), (24, 42)): pass
markers(E, [(10, 2, 22, "white"), (22, 2, 8, "white"), (22, 2, 36, "light_gray"), (17, 2, 22, "light_gray"), (27, 2, 22, "black"), (14, 2, 22, "gray"), (22, 2, 14, "cyan"), (22, 2, 30, "yellow")])
finish(E, OUT); print("saved", OUT)
