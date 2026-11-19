"""Dwemer / flow_boss: THE GREAT ENGINE (71 x 28 x 71, gate in the south).
The engine hall of the works: one flywheel of dwemer brass, a toothed ring ten blocks in radius with spokes and a gear-block hub, turning on a long axle that runs between two stone
piers (its bottom edge clears the floor so the fight passes under it); a smaller meshing gear on the north wall; four pipe-and-collar piston columns in the corners; catwalks along the
west and east walls at y=9 with a stair each at the south end and a rail; roof girders of pipe with hanging lanterns and chain hoists; the floor plate-patched and cracked; the north-east fallen in."""
import math, sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from dwemer_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("dwemer", "flow_boss")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
SX, SY, SZ = E.R.sx, E.R.sy, E.R.sz
CX, CZ = SX // 2, 33
f(0, 0, 0, SX - 1, SY - 1, SZ - 1, W); f(0, 1, 0, SX - 1, 1, SZ - 1, SM)
air(4, 2, 4, SX - 5, 24, 62)
gz = SZ - 1
air(CX - 1, 2, gz, CX + 1, 5, gz)
for z in range(62, gz): air(CX - 2, 2, z, CX + 2, 6, z)
s(CX - 2, 6, gz - 1, BST + "[facing=east,half=top]"); s(CX + 2, 6, gz - 1, BST + "[facing=west,half=top]"); f(CX - 2, 7, gz - 1, CX + 2, 7, gz - 1, MB)
f(CX - 2, 1, 62, CX + 2, 1, gz, SM)
put_jigsaws(E, jig)
# the flywheel: axle along z at y=15, piers, a ring gear radius 10 in the x-y plane at z = CZ
f(CX, 15, CZ - 8, CX, 15, CZ + 8, PIPE + "[axis=z]")
for dz in (-8, 8): f(CX - 2, 2, CZ + dz, CX + 2, 13, CZ + dz, W); f(CX - 1, 14, CZ + dz, CX + 1, 14, CZ + dz, MB); s(CX, 15, CZ + dz, MB)
gear_disc(E, CX, 15, CZ - 2, 10, "z"); gear_disc(E, CX, 15, CZ + 2, 10, "z")
for k in range(24):
    a = math.radians(k * 15); x = CX + int(round(11 * math.cos(a))); y = 15 + int(round(11 * math.sin(a)))
    if y >= 4 and k % 2 == 0: s(x, y, CZ - 2, MB); s(x, y, CZ + 2, MB)
# a smaller meshing gear on the north wall
for a in range(-6, 7):
    for b in range(-6, 7):
        d = math.hypot(a, b)
        if 4.6 <= d <= 6.2 or d <= 1.4 or (a == 0 or b == 0 or abs(a) == abs(b)) and d > 1: s(CX - 14 + a, 14 + b, 5, GEAR if d <= 1.4 else MB) if g(CX - 14 + a, 14 + b, 5) == "air" and 4 <= 14 + b <= 23 else None
# piston columns in the corners: pipe shaft, brass collars every four
for (x, z) in ((12, 12), (SX - 13, 12), (12, 54), (SX - 13, 54)):
    pipe_v(E, x, z, 2, 23)
    for y in (4, 8, 12, 16, 20): f(x - 1, y, z - 1, x + 1, y, z + 1, MB)
    f(x - 2, 2, z - 2, x + 2, 2, z + 2, MB)
# catwalks along the west and east walls at y=9, rails, stairs at the south end
for (x1, x2, xs, sx_) in ((4, 8, 5, 1), (SX - 9, SX - 5, SX - 7, -1)):
    f(x1, 9, 12, x2, 9, 56, PA); xi = x2 if sx_ > 0 else x1
    f(xi, 10, 12, xi, 10, 56, "iron_bars")
    for z in range(16, 56, 8): column(E, xi, z, 2, 8)
    for i in range(8):
        z = 58 - i
        for x in (xs, xs + sx_):
            s(x, 2 + i, z, BST + "[facing=north,half=bottom]")
            if i: f(x, 2, z, x, 1 + i, z, W)
    for x in (xs, xs + sx_):
        for z in range(51, 59): s(x, 9, z, "air"); s(x, 10, z, "air")
        s(x, 9, 50, PA)
    f(xs, 9, 12, xs + sx_, 9, 50, PA)
# roof girders and hoists
for z in range(10, 60, 10): f(5, 24, z, SX - 6, 24, z, PIPE + "[axis=x]")
for x in range(14, SX - 10, 14): f(x, 24, 5, x, 24, 61, PIPE + "[axis=z]")
for (x, z) in ((20, 20), (SX - 21, 20), (20, 46), (SX - 21, 46), (CX, 54)): hang(E, x, z, 23, 4)
f(CX - 18, 19, 40, CX - 18, 23, 40, "chain[axis=y]"); s(CX - 18, 18, 40, "iron_block"); s(CX - 18, 17, 40, "iron_block")
# floor: plate patches and cracks, broad; the north-east fallen in
for (cx, cz, rx, rz, b) in ((20, 50, 6, 5, PA), (SX - 21, 50, 6, 5, PA), (CX, 12, 8, 4, CR), (16, 30, 4, 8, CR), (SX - 17, 30, 4, 8, PA), (CX, 50, 6, 3, CR)):
    floor_patch(E, cx, cz, rx, rz, b)
heap(E, SX - 12, 14, 6, 5); heap(E, SX - 18, 10, 4, 3)
for y in range(12, 25): s(SX - 14, y, 18, "air")
for (k, c) in enumerate(("white", "white", "light_gray", "light_gray", "black", "gray", "cyan", "yellow")):
    x = CX + int(round(17 * math.cos(math.radians(k * 45 + 20)))); z = CZ + int(round(17 * math.sin(math.radians(k * 45 + 20))))
    s(x, 2, z, c + "_concrete")
finish(E, OUT); print("saved", OUT)
