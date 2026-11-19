"""Archaion / flow_court_b: THE STELAE HALL (35 x 13 x 35, gates W and E at z = 17).
A hall of the keep's records cut in stone: two rows of tall stelae (chiselled deepslate faces on reinforced shafts) standing across the hall, a reader's dais of polished slab in the
middle with a low table, wall niches with a lantern each, beams with soul lanterns, the south-west fallen in (one stele down), sculk creeping through the cracked tiles."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from archaion_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("archaion", "flow_court_b")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 34, 12, 34, W); f(0, 1, 0, 34, 1, 34, T)
air(2, 2, 2, 32, 11, 32)
gate(E, "w", 17, 35); gate(E, "e", 17, 35); put_jigsaws(E, jig)
# stelae: two rows at z=10 and z=24, x = 7, 13, 21, 27: a plinth, a shaft, a carved head
for z in (10, 24):
    for x in (7, 13, 21, 27):
        f(x, 2, z, x + 1, 2, z, PD); f(x, 3, z, x, 8, z, RP); s(x, 3, z, CH); s(x + 1, 3, z, CH)
        f(x - 1, 9, z, x + 1, 9, z, CH); s(x, 10, z, "deepslate_brick_slab[type=bottom]")
        s(x - 1, 6, z + (1 if z < 17 else -1), LAMP + "[hanging=false]") if False else None
# ribs across the hall at z=17 between the end columns, lanterns hung
for x in (4, 30): column(E, x, 17, 2, 9)
f(4, 10, 17, 30, 10, 17, PD)
for x in (9, 17, 25): hang(E, x, 17, 9, 2)
# the reader's dais and table
f(14, 2, 15, 20, 2, 19, PD); f(15, 3, 16, 19, 3, 18, RB); s(17, 4, 17, CAT)
f(15, 4, 15, 19, 4, 15, TSL + "[type=bottom]") if False else None
for x in (15, 19): s(x, 4, 16, "soul_candle") if False else s(x, 4, 16, FIRE) if False else None
# niches in the north and south walls: recesses 3 wide, a lantern within
for z in (1, 33):
    for x in (10, 17, 24):
        air(x - 1, 3, z, x + 1, 6, z); s(x, 3, z, LAMP + "[hanging=false]")
        s(x - 1, 7, z, BST + "[facing=east,half=top]"); s(x + 1, 7, z, BST + "[facing=west,half=top]")
# the fallen stele and heap, south-west
for y in range(4, 10): s(13, y, 24, "air")
f(13, 3, 24, 13, 3, 24, "air"); s(13, 3, 24, BST + "[facing=east,half=top]")
f(9, 2, 26, 12, 2, 26, RP + "[axis=x]") if False else None
f(9, 2, 27, 11, 2, 27, "chiseled_deepslate") if False else None
heap(E, 8, 28, 3, 3); s(10, 2, 26, CH)
for (cx, cz, rx, rz) in ((17, 17, 5, 3), (8, 6, 4, 3), (26, 28, 4, 3)): crack(E, cx, cz, rx, rz)
for (cx, cz, rx, rz) in ((17, 6, 5, 2), (26, 28, 3, 3), (6, 24, 3, 4), (28, 10, 3, 3)): sculk_patch(E, cx, cz, rx, rz)
markers(E, [(10, 2, 6, "white"), (24, 2, 6, "white"), (10, 2, 14, "light_gray"), (24, 2, 20, "light_gray"), (7, 2, 17, "black"), (27, 2, 17, "gray"), (17, 2, 12, "cyan"), (17, 2, 22, "yellow")])
finish(E, OUT); print("saved", OUT)
