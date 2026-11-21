"""Copper / flow_boss: THE BEAM ENGINE HALL (73 x 28 x 73, gate S on x = 36). Boss room of the flow floors.
A round hall (radius 33) under a stepped dome of deepslate tile. At the middle lies the boiler: a copper drum 13 long and 7 across, banded, with lightning rods and a gauge lamp, the
cover of the fight. Against the north wall the great flywheel stands on its axle, a ring and eight spokes of copper (half the hall's height). Eight machine posts on a ring of radius 27 carry
a ring beam of weathered copper and eight ribs that run in under the dome to a copper crown ring; lamps hang from where ribs cross the ring. The wall between the posts is eight bays:
blast furnaces under a copper plate, a verdigris plate, a grille with a lit lamp behind it, bare brick; around again. A tile runner leads from the south gate to the boiler.
Template: git show de510456f:GroidWorld/.../copper/delve/flow_boss.nbt. Run from GroidWorld/: python tools/rooms/copper_boss.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from copper_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 73; CX = CZ = 36; R = 33
top = lambda r: 15 + int(10 * math.sqrt(max(0.0, 1 - (r / (R + 0.5)) ** 2)))
f(0, 0, 0, 72, 27, 72, DB); f(0, 1, 0, 72, 1, 72, PA)
round_hall(E, CX, CZ, R, top)
# the south vestibule: a short passage from the circle's edge to the gate
air(E, 33, 2, 66, 39, 8, 70); f(33, 9, 66, 39, 9, 70, DT)
gate(E, "s", 36, N);
# --- floor: tile runner from the gate, a weathered-copper ring inlay, smooth-stone patches, a few cracked tiles
f(35, 1, 36, 37, 1, 71, DT)
for x in range(2, 71):
    for z in range(2, 71):
        r = math.hypot(x - CX, z - CZ)
        if 14.0 <= r <= 15.0 and g(x, 1, z) == "polished_andesite": s(x, 1, z, cu("cut_copper", 1))
        if 21.0 <= r <= 21.8 and g(x, 1, z) == "polished_andesite": s(x, 1, z, DT)
for (cx, cz, rx, rz) in ((16, 20, 5, 4), (56, 22, 4, 5), (18, 52, 5, 4), (56, 54, 4, 4), (36, 12, 5, 3)):
    for x in range(cx - rx, cx + rx + 1):
        for z in range(cz - rz, cz + rz + 1):
            if ((x - cx) / rx) ** 2 + ((z - cz) / rz) ** 2 <= 1 and g(x, 1, z) == "polished_andesite": s(x, 1, z, SM)
for (x, z) in ((36, 60), (35, 50), (37, 44), (24, 36), (49, 40), (30, 22), (44, 24)): s(x, 1, z, CDT)
# --- the boiler: a drum along x, centre (z=36, y=5), radius 3.3, x 29..43
for x in range(29, 44):
    for z in range(32, 41):
        for y in range(1, 10):
            d = math.hypot(z - 36, y - 5)
            if d <= 3.3 and y >= 2:
                cap = x in (29, 43)
                band = x % 5 == 0
                age = 3 if cap else (0 if band else (2 if y >= 6 else 1))
                s(x, y, z, cu("cut_copper" if (cap or band) else "copper_block", age))
for x in (33, 39): s(x, 9, 36, ROD + "[facing=up,powered=false,waterlogged=false]")
s(36, 8, 36, "redstone_lamp[lit=true]"); s(36, 9, 36, cu("cut_copper_slab", 0, "[type=bottom]"))
for x in (27, 28): f(x, 2, 35, x, 3, 37, cu("cut_copper", 3)) if False else None
for x in (30, 42):
    for z in (31, 41): s(x, 2, z, cu("cut_copper_stairs", 2, "[facing=%s,half=bottom]" % ("south" if z == 31 else "north")))
# --- the flywheel on the north wall: plane z=4, hub (36,13), ring r 6.5..7.4, eight spokes, an axle to the wall
for a in range(-8, 9):
    for b in range(-8, 9):
        d = math.hypot(a, b)
        ang = math.degrees(math.atan2(b, a)) % 360
        if 6.2 <= d <= 7.4: s(36 + a, 13 + b, 4, cu("cut_copper", 1))
        elif 1.4 < d < 6.2 and min(ang % 45, 45 - ang % 45) < 4.5: s(36 + a, 13 + b, 4, cu("cut_copper", 2))
        elif d <= 1.4: s(36 + a, 13 + b, 4, cu("copper_block", 0))
f(35, 12, 3, 37, 14, 3, PD); s(36, 13, 3, cu("copper_block", 0))
for x in (30, 42): f(x, 2, 4, x, 7, 4, PD); s(x, 8, 4, cu("cut_copper", 1))      # bearing piers
f(30, 8, 4, 42, 8, 4, PD) if False else None
# --- machine posts on r=27 and the ring beam; ribs run in to a crown ring at r=7
for k in range(8):
    ang = 22.5 + 45 * k
    px, pz = polar(CX, CZ, 27, ang)
    t = top(27)
    for dx in (0, 1):
        for dz in (0, 1): f(px + dx, 2, pz + dz, px + dx, t - 1, pz + dz, PD)
    f(px, 2, pz, px + 1, 2, pz + 1, cu("cut_copper", 1)); f(px, t - 1, pz, px + 1, t - 1, pz + 1, cu("cut_copper", 1))
for x in range(CX - 29, CX + 30):
    for z in range(CZ - 29, CZ + 30):
        r = math.hypot(x - CX, z - CZ)
        if 26.7 <= r <= 27.7 and g(x, 11, z) == "air": s(x, 11, z, cu("cut_copper", 2))
for k in range(8):
    ang = 22.5 + 45 * k
    for r10 in range(70, 272, 1):
        x, z = polar(CX, CZ, r10 / 10.0, ang)
        t = top(r10 / 10.0) - 1
        if g(x, t, z) == "air": s(x, t, z, PD)
for x in range(CX - 8, CX + 9):
    for z in range(CZ - 8, CZ + 9):
        r = math.hypot(x - CX, z - CZ)
        if 6.4 <= r <= 7.4: s(x, top(r) - 1, z, cu("cut_copper", 1))
# lamps where the ribs meet the ring at r~15: hang from the rib block
for k in range(8):
    ang = 22.5 + 45 * k
    x, z = polar(CX, CZ, 15.0, ang); t = top(15.0) - 1
    if g(x, t, z) == "polished_deepslate": hang(E, x, z, t, 4)
    x, z = polar(CX, CZ, 24.0, ang); t = top(24.0) - 1
    if g(x, t, z) == "polished_deepslate": hang(E, x, z, t, 3)
# --- the eight wall bays between the posts, centred on 0, 45, ... 315 degrees (south = 90 is the gate bay)
def furnace(x, y, z, fc): return ("blast_furnace[facing=%s,lit=true]" % fc) if y == 2 else (cu("cut_copper_stairs", 1, "[facing=%s,half=bottom]" % fc) if y == 3 else cu("cut_copper", 3 if y > 5 else 2))
for k in range(8):
    deg = 45 * k
    if deg == 90: continue
    kind = (0, 1, 2, 3)[k % 4]
    if kind == 0: panel(E, CX, CZ, R, deg, 10, 2, 9, None, furnace)
    elif kind == 1: panel(E, CX, CZ, R, deg, 10, 3, 9, cu("cut_copper", 3))
    elif kind == 2:
        panel(E, CX, CZ, R, deg, 8, 4, 7, "iron_bars"); panel(E, CX, CZ, R + 0.6, deg, 8, 4, 7, "redstone_lamp[lit=true]")
    # kind 3: bare brick on purpose
# --- spawn markers
markers(E, [(22, 2, 24, "white"), (50, 2, 24, "white"), (22, 2, 50, "light_gray"), (50, 2, 50, "light_gray"), (36, 2, 20, "black"), (36, 2, 54, "gray"), (20, 2, 36, "cyan"), (52, 2, 36, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
