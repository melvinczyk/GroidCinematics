"""Draugr / flow_court_c: THE SHIP GRAVE (45 x 12 x 45, gates W, N and S).
A longship buried whole in the barrow: its spruce hull (planked sides two high, stems curling up at both ends in stairs, a deck of planks, thwarts, a snapped mast with its rope) lies
north to south in the middle of the chamber; skeletons at the oars, a chest of grave goods at the stern; a setting of standing stones round it, earth and gravel floor in patches, paths
of cobble flags from the gates, roots through the roof, and the west side slumped in."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from draugr_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("draugr", "flow_court_c")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 44, 11, 44, W); f(0, 1, 0, 44, 1, 44, COB)
air(2, 2, 2, 42, 10, 42)
gate(E, "w", 22, 45); gate(E, "n", 22, 45); gate(E, "s", 22, 45); put_jigsaws(E, jig)
C = 22
# cobble flag paths from the gates to the hull
f(21, 1, 2, 23, 1, 9, COB); f(21, 1, 35, 23, 1, 42, COB); f(2, 1, 21, 15, 1, 23, COB)
# the hull: a long oval x 17..27, z 10..34; sides of planks 2 high, a plank deck at y=2 inside (foot 3), gaps amidships
def inhull(x, z):
    return ((x - C) / 5.2) ** 2 + ((z - 22) / 12.6) ** 2 <= 1
for x in range(14, 31):
    for z in range(8, 37):
        if inhull(x, z):
            edge = not (inhull(x + 1, z) and inhull(x - 1, z) and inhull(x, z + 1) and inhull(x, z - 1))
            if edge:
                if abs(z - 22) <= 1 and (x < C or x > C):
                    s(x, 2, z, SP)                                                   # a gap amidships: only the gunwale line
                else:
                    f(x, 2, z, x, 3, z, SP if (x + z) % 3 else LOG + "[axis=y]")
            else:
                s(x, 2, z, SP)
# the stems curl up: stairs rising at the bow and stern
for k, (z, dz) in enumerate(((9, 1), (35, -1))):
    s(C, 4, z + dz, SPST + "[facing=%s,half=bottom]" % ("south" if dz > 0 else "north"))
    s(C, 3, z, SP); s(C, 4, z, SP); s(C, 5, z, SPST + "[facing=%s,half=bottom]" % ("north" if dz > 0 else "south")) if False else None
    s(C, 5, z - dz, SPSL + "[type=bottom]") if False else None
    f(C, 2, z, C, 5, z, LOG + "[axis=y]") if False else None
for (z, face) in ((10, "south"), (34, "north")):
    f(C, 2, z, C, 4, z, SP); s(C, 5, z, SPST + "[facing=%s,half=bottom]" % ("north" if face == "south" else "south"))
# thwarts and the oars' crew
for z in range(13, 32, 3):
    f(C - 3, 3, z, C + 3, 3, z, SPSL + "[type=bottom]") if abs(z - 22) > 2 else None
for (x, z, k) in ((C - 3, 14, 0), (C + 3, 17, 1), (C - 3, 26, 2), (C + 3, 29, 3)):
    s(x, 3, z, BONE + "[axis=y]"); s(x, 4, z, "skeleton_skull[rotation=%d]" % (k * 4))
# the mast: a snapped stump with its stays
f(C, 3, 18, C, 8, 18, LOG + "[axis=y]"); s(C, 9, 18, SPSL + "[type=bottom]")
for (x, z) in ((C - 3, 14), (C + 3, 14), (C - 3, 22), (C + 3, 22)): s(x, 4, z, "chain[axis=y]") if False else None
for (x, z) in ((C - 2, 18), (C + 2, 18)): s(x, 3, z, "chain[axis=y]") if False else None
# the stern: a chest of grave goods and a barrel
s(C - 1, 3, 31, "chest[facing=south,type=single]"); s(C + 1, 3, 31, "barrel[facing=up]"); s(C, 3, 32, SPST + "[facing=north,half=bottom]")
# the setting of standing stones round the ship
for k in range(14):
    x = C + int(round(17 * math.cos(math.radians(k * 25.7)))); z = 22 + int(round(15 * math.sin(math.radians(k * 25.7))))
    if abs(x - C) <= 2 and abs(z - 22) > 9: continue
    if abs(z - 22) <= 2 and x < C: continue
    if 3 <= x <= 41 and 3 <= z <= 41: stone(E, x, z, 2 + (k % 3), "y")
# lanterns hung from posts at the four corners, roots
for (x, z) in ((5, 5), (39, 5), (5, 39), (39, 39)): post(E, x, z, 2, 9); s(x + (1 if x < C else -1), 9, z, LAMP + "[hanging=false]") if False else None
for (x, z) in ((8, 8), (36, 8), (8, 36), (36, 36), (12, 22), (32, 22), (22, 6), (22, 38)): hang(E, x, z, 9, 2) if (x, z) in ((8, 8), (36, 8), (8, 36), (36, 36)) else roots(E, x, z, 3)
# the west slump
heap(E, 6, 12, 4, 4); heap(E, 5, 31, 3, 3); heap(E, 9, 36, 2, 2)
for (cx, cz, rx, rz, b) in ((10, 22, 5, 7, DIRT), (34, 22, 5, 7, POD), (22, 6, 4, 3, GRAV), (22, 38, 4, 3, DIRT), (8, 8, 4, 4, POD), (36, 36, 4, 4, GRAV), (36, 8, 4, 4, DIRT), (8, 36, 4, 4, GRAV)): earth(E, cx, cz, rx, rz, b)
markers(E, [(9, 2, 17, "white"), (35, 2, 17, "white"), (9, 2, 27, "light_gray"), (35, 2, 27, "light_gray"), (22, 2, 6, "black"), (22, 2, 38, "gray"), (14, 2, 22, "cyan"), (30, 2, 22, "yellow")])
finish(E, OUT); print("saved", OUT)
