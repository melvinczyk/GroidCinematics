"""Asterion / flow_court_b: THE THREAD HALL (35 x 13 x 35, gates W and E at z = 17).
The labyrinth's own plan laid out on the floor of a hall: a 15 x 15 maze drawn by hand, its lines inlaid in mazesteel bricks, and over half of it risen as low walls (waist-high cover with a
slab cap) where the roof's weight let them stand; a long beam on each side with greek fire lanterns, a mossy fall at the south-east, braziers by the two doors."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from asterion_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("asterion", "flow_court_b")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 34, 12, 34, W); f(0, 1, 0, 34, 1, 34, ST_)
air(2, 2, 2, 32, 11, 32)
gate(E, "w", 17, 35); gate(E, "e", 17, 35); put_jigsaws(E, jig)
MAZE = [
 "###############",
 "#.....#.......#",
 "#.###.#.#####.#",
 "#.#...#.....#.#",
 "#.#.#######.#.#",
 "#.#.......#.#.#",
 "#.#######.#.#.#",
 "..........#...#",
 "#.#######.#####",
 "#.#.....#.....#",
 "#.#.###.#####.#",
 "#...#.#.......#",
 "#.###.#######.#",
 "#.....#.......#",
 "###############"]
for j, row in enumerate(MAZE):
    for i, ch in enumerate(row):
        x, z = 10 + i, 10 + j
        if ch == "#":
            s(x, 1, z, MB)
            if (i * 3 + j * 5) % 7 < 4 and not (j in (0, 14) or i in (0, 14)): f(x, 2, z, x, 3, z, W if (i + j) % 3 else MW); s(x, 4, z, BSL + "[type=bottom]")
            elif (i * 3 + j * 5) % 7 < 5 and not (j in (0, 14) or i in (0, 14)): s(x, 2, z, BSL + "[type=bottom]")
for (x, z) in ((10, 17), (24, 17)): f(x, 1, z, x, 1, z, ST_)
# the entrances of the maze are its west and east gaps on row z=17: clear the cover there
for x in range(10, 25):
    if g(x, 2, 17) != "air" and (x < 12 or x > 22): s(x, 2, 17, "air"); s(x, 3, 17, "air"); s(x, 4, 17, "air")
# beams and lanterns on each long side
for z in (6, 28):
    for x in (6, 28): column(E, x, z, 2, 9)
    f(6, 10, z, 28, 10, z, PM)
    for x in (12, 17, 23): hang(E, x, z, 9, 2)
for x in (6, 28):
    f(x, 10, 6, x, 10, 28, PM)
# braziers beside the doors
for (x, z) in ((3, 14), (3, 20), (31, 14), (31, 20)): s(x, 2, z, MBLK); s(x, 3, z, BRAZ)
# the south-east fall
heap(E, 29, 29, 3, 3); heap(E, 26, 31, 2, 2)
moss_patch(E, 28, 28, 5, 4); moss_patch(E, 6, 6, 4, 3); mossy_stone(E, 17, 30, 6, 2); mossy_stone(E, 6, 26, 3, 3)
for (x, z) in ((27, 30), (30, 27), (29, 31)): s(x, 4, z, MOSSC) if g(x, 4, z) == "air" and g(x, 3, z) != "air" else None
markers(E, [(5, 2, 8, "white"), (29, 2, 8, "white"), (5, 2, 27, "light_gray"), (20, 2, 6, "light_gray"), (6, 2, 17, "black"), (28, 2, 17, "gray"), (17, 2, 6, "cyan"), (17, 2, 28, "yellow")])
finish(E, OUT); print("saved", OUT)
