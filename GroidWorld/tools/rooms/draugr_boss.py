"""Draugr / flow_boss: THE GREAT BARROW (69 x 28 x 69, gate in the south).
The heart of the mound: a round chamber whose roof is a dome of earth held by rings of spruce ribs, the floor beaten earth and cobble in broad patches; in the middle a raised round
platform with three steps and a great stone coffin under a ring of eight standing stones and a ring of soul fires; round the walls the grave goods of a hundred burials (barrel stacks,
bone heaps, grave niches); a longship's prow thrust out of the north wall; roots hanging from the dome; the north-west caved in."""
import math, sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/rooms')
from draugr_kit import *
OUT = sys.argv[1]
E, jig, SRC = start("draugr", "flow_boss")
s, f, g = E.s, E.fill, E.g
air = lambda *a: f(*a, "air")
SX, SY, SZ = E.R.sx, E.R.sy, E.R.sz
R0 = SX // 2 - 3; CX = SX // 2; CZ = SZ - 1 - R0 - 3
f(0, 0, 0, SX - 1, SY - 1, SZ - 1, W); f(0, 1, 0, SX - 1, 1, SZ - 1, COB)
def dome(r): return min(SY - 3, 12 + int((R0 - r) / R0 * (SY - 15)))
for x in range(SX):
    for z in range(SZ):
        r = math.hypot(x - CX, z - CZ)
        if r <= R0: air(x, 2, z, x, dome(r), z)
gz = SZ - 1
air(CX - 1, 2, gz, CX + 1, 5, gz)
for z in range(CZ + R0 - 3, gz): air(CX - 2, 2, z, CX + 2, 6, z)
f(CX - 2, 1, CZ + R0 - 3, CX + 2, 1, gz, COB)
s(CX - 2, 6, gz - 1, BST + "[facing=east,half=top]"); s(CX + 2, 6, gz - 1, BST + "[facing=west,half=top]"); f(CX - 2, 7, gz - 1, CX + 2, 7, gz - 1, LOG + "[axis=x]")
put_jigsaws(E, jig)
def pol(r, d): return (CX + int(round(r * math.cos(math.radians(d)))), CZ + int(round(r * math.sin(math.radians(d)))))
# the platform: three steps (r 14, 12, 10), the coffin
for x in range(CX - 15, CX + 16):
    for z in range(CZ - 15, CZ + 16):
        r = math.hypot(x - CX, z - CZ)
        if r <= 14: s(x, 2, z, COB if (x + z) % 7 else MC)
        if r <= 12: s(x, 3, z, COB if (x + z) % 5 else W)
        if r <= 10: s(x, 4, z, W)
        if 14 < r <= 15 and abs(x - CX) > 2 or 14 < r <= 15 and z < CZ: s(x, 2, z, CSL + "[type=bottom]")
# stairs up on the south side (the entry side), three steps wide
for i, r_ in enumerate((14, 12, 10)):
    pass
for x in range(CX - 3, CX + 4):
    s(x, 2, CZ + 15, CST + "[facing=south,half=bottom]"); s(x, 3, CZ + 13, CST + "[facing=south,half=bottom]"); s(x, 4, CZ + 11, CST + "[facing=south,half=bottom]")
    for z in range(CZ + 11, CZ + 15): s(x, 2, z, COB) if z != CZ + 15 else None
f(CX - 3, 2, CZ + 13, CX + 3, 2, CZ + 14, COB); f(CX - 3, 3, CZ + 11, CX + 3, 3, CZ + 12, COB)
f(CX - 3, 2, CZ + 11, CX + 3, 2, CZ + 12, COB)
f(CX - 2, 5, CZ - 3, CX + 2, 5, CZ + 3, W); f(CX - 1, 6, CZ - 2, CX + 1, 6, CZ + 2, COB); s(CX, 7, CZ, BONE + "[axis=z]"); s(CX, 8, CZ - 1, "skeleton_skull[rotation=8]") if False else None
for k in range(8):
    x, z = pol(11, k * 45 + 22); f(x, 5, z, x, 9 + (k % 2), z, COB); s(x, 10 + (k % 2), z, CSL + "[type=bottom]")
for k in range(8):
    x, z = pol(8, k * 45); s(x, 5, z, CHS); s(x, 6, z, FIRE)
# the outer ring of ribs: posts at r=26 up to the dome, logs between at the springing
for k in range(12):
    x, z = pol(26, k * 30 + 15)
    if abs(x - CX) <= 4 and z > CZ: continue
    top = dome(math.hypot(x - CX, z - CZ)) - 1
    f(x, 2, z, x, top, z, LOG + "[axis=y]")
for k in range(12):
    a1, a2 = math.radians(k * 30 + 15), math.radians(k * 30 + 45)
    for t in range(0, 11):
        x = CX + int(round(26 * math.cos(a1 + (a2 - a1) * t / 10))); z = CZ + int(round(26 * math.sin(a1 + (a2 - a1) * t / 10)))
        top = dome(26) - 1
        if g(x, top, z) == "air": s(x, top, z, LOG + "[axis=x]" if abs(x - CX) > abs(z - CZ) else LOG + "[axis=z]")
for k in range(12):
    x, z = pol(20, k * 30 + 30)
    t = dome(20); hang(E, x, z, t - 1, 3)
for k in range(10):
    x, z = pol(18 + (k % 3) * 3, k * 36 + 7); roots(E, x, z, 4)
# grave goods around the wall: barrel stacks, bone heaps, niches
for k in range(16):
    x, z = pol(R0 - 2, k * 22.5 + 11)
    if abs(x - CX) <= 4 and z > CZ: continue
    if k % 3 == 0: s(x, 2, z, "barrel[facing=up]"); s(x, 3, z, "barrel[facing=up]") if k % 2 else None
    elif k % 3 == 1: s(x, 2, z, BONE + "[axis=y]"); s(x, 3, z, "skeleton_skull[rotation=%d]" % (k % 16))
# the ship's prow thrust out of the north wall
px, pz = CX, CZ - R0 + 2
for i in range(9):
    f(px, 3 + i // 2, pz + i, px, 4 + i // 2, pz + i, SP)
    s(px - 1, 3 + i // 2, pz + i, LOG + "[axis=z]"); s(px + 1, 3 + i // 2, pz + i, LOG + "[axis=z]")
s(px, 8, pz - 1, SPST + "[facing=south,half=bottom]") if False else None
# the north-west cave-in
heap(E, CX - 22, CZ - 16, 6, 5); heap(E, CX - 18, CZ - 22, 4, 3)
for (cx, cz, rx, rz, b) in ((CX + 18, CZ + 10, 7, 6, DIRT), (CX - 20, CZ + 8, 6, 7, POD), (CX + 6, CZ + 22, 8, 4, GRAV), (CX - 14, CZ + 20, 5, 4, DIRT), (CX + 20, CZ - 12, 5, 6, GRAV), (CX, CZ - 22, 7, 3, POD)):
    patch(E, cx, cz, rx, rz, b, GROUND)
for (k, c) in enumerate(("white", "white", "light_gray", "light_gray", "black", "gray", "cyan", "yellow")):
    x, z = pol(19, k * 45 + 20); s(x, 2, z, c + "_concrete")
finish(E, OUT); print("saved", OUT)
