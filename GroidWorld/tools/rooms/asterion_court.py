"""Asterion / flow_court: THE BULL RING (39 x 14 x 39, gates N and S on x = 19).
A round ring floor of ancient stone with eight spokes of mazesteel and two rings inlaid, a mazesteel boss at the centre; eight pillars stand round it under a beam ring with greek fire
lanterns; fragments of the labyrinth's own walls stand in the ring as cover; moss spreads in broad patches from the north-east where a pillar fell and the roof gave way."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from asterion_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("asterion", "flow_court")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
f(0, 0, 0, 38, 13, 38, W); f(0, 1, 0, 38, 1, 38, ST_)
air(2, 2, 2, 36, 12, 36)
gate(E, "n", 19, 39); gate(E, "s", 19, 39); put_jigsaws(E, jig)
CX = CZ = 19
for x in range(CX - 16, CX + 17):
    for z in range(CZ - 16, CZ + 17):
        r = math.hypot(x - CX, z - CZ); a = math.degrees(math.atan2(z - CZ, x - CX)) % 360
        if 4 <= r <= 15 and min(a % 45, 45 - a % 45) < 4.5 and r >= 5: s(x, 1, z, PM)
        if 13.4 <= r <= 14.4 or 8.4 <= r <= 9.2: s(x, 1, z, MB)
        if r <= 3.2: s(x, 1, z, MBLK if r <= 1.6 else PM)
f(19, 1, 2, 19, 1, 36, PM) if False else None
for k in range(8):
    x = CX + int(round(15.5 * math.cos(math.radians(k * 45 + 22)))); z = CZ + int(round(15.5 * math.sin(math.radians(k * 45 + 22))))
    if 2 <= x <= 36 and 2 <= z <= 36: column(E, x, z, 2, 10)
for k in range(8):
    a1 = math.radians(k * 45 + 22); a2 = math.radians(k * 45 + 67)
    for t in range(0, 12):
        x = CX + int(round(15.5 * math.cos(a1 + (a2 - a1) * t / 11))); z = CZ + int(round(15.5 * math.sin(a1 + (a2 - a1) * t / 11)))
        if 2 <= x <= 36 and 2 <= z <= 36 and g(x, 10, z) == "air": s(x, 10, z, PM)
for k in range(8):
    x = CX + int(round(15.5 * math.cos(math.radians(k * 45 + 45)))); z = CZ + int(round(15.5 * math.sin(math.radians(k * 45 + 45))))
    hang(E, x, z, 9, 2) if g(x, 10, z) == "polished" or g(x, 10, z).startswith("asterion_polished") else None
# the labyrinth's wall fragments as cover (3 high, a cap), set in an open spiral
for (x1, z1, x2, z2) in ((11, 13, 15, 13), (15, 13, 15, 16), (23, 12, 23, 15), (23, 15, 26, 15), (12, 24, 16, 24), (16, 22, 16, 24), (24, 24, 24, 27), (21, 27, 24, 27)):
    for x in range(min(x1, x2), max(x1, x2) + 1):
        for z in range(min(z1, z2), max(z1, z2) + 1):
            f(x, 2, z, x, 4, z, W if (x + z) % 5 else MW); s(x, 5, z, BSL + "[type=bottom]")
# braziers at the gate flanks
for (x, z) in ((16, 3), (22, 3), (16, 35), (22, 35)): s(x, 2, z, MBLK); s(x, 3, z, BRAZ)
# the fallen pillar and heap, north-east
for y in range(4, 11): s(CX + 11, y, CZ - 11, "air")
s(CX + 11, 3, CZ - 11, BST + "[facing=west,half=top]")
for i in range(5): s(CX + 12 + i if CX + 12 + i < 36 else 35, 2, CZ - 10, PIL + "[axis=x]") if False else None
f(30, 2, 12, 34, 2, 12, PIL + "[axis=x]") if False else None
heap(E, 31, 8, 3, 3); heap(E, 33, 13, 2, 2)
for (x, y) in ((30, 8), (32, 9), (31, 10)): pass
moss_patch(E, 30, 9, 6, 5); moss_patch(E, 8, 30, 4, 3); moss_patch(E, 30, 29, 3, 3); mossy_stone(E, 19, 30, 5, 3); mossy_stone(E, 8, 10, 3, 3)
for (cx, cz, rx, rz) in ((6, 19, 3, 6), (32, 19, 3, 6)):
    for x in range(cx - rx, cx + rx + 1):
        for z in range(cz - rz, cz + rz + 1):
            if g(x, 1, z) == "asterion_ancient_stone" and g(x, 2, z) == "air" and (x + z) % 4 == 0: s(x, 2, z, MOSSC)
markers(E, [(12, 2, 19, "white"), (26, 2, 19, "white"), (19, 2, 12, "light_gray"), (19, 2, 26, "light_gray"), (14, 2, 14, "black"), (24, 2, 24, "gray"), (24, 2, 14, "cyan"), (14, 2, 24, "yellow")])
finish(E, OUT); print("saved", OUT)
