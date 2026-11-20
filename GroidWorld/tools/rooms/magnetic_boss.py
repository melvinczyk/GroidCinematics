"""Magnetic / flow_boss: THE COIL WORKS (73 x 28 x 73, gate S on x = 36). Boss room of the flow floors.
A round hall (radius 33) under a galena dome, built round the great coil: a tower of galena pillar (3x3) from floor to dome, ringed with energized galena (scarlet below, azure
above), a tesla crown at the top and a collar where eight roof ribs end. Eight pylons (2x2 galena posts, scarlet on the west half, azure on the east) stand on a ring of radius 26
and carry a ring beam of scrap plate; the ribs run from them in to the collar. On the floor the field lines: two inlaid rings (r 8 and 17), scarlet on the west and azure on the east, round a
plate disc at the tower's foot. Four coil stands (scrap plinths, a neodymium block, a tesla bulb) round the tower are the cover. The wall between the pylons is eight bays: a
scarlet breaker bank behind bars, an azure one, scrap plate with magnetic lights, raw galena where the cave broke in. A dome fragment lies fallen on the north-east side.
Template: git show 07d331048:GroidWorld/.../magnetic/delve/flow_boss.nbt. Run from GroidWorld/: python tools/rooms/magnetic_boss.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from magnetic_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 73; CX = CZ = 36; RR = 33
top = lambda r: 15 + int(9 * math.sqrt(max(0.0, 1 - (r / (RR + 0.5)) ** 2)))
f(0, 0, 0, 72, 27, 72, W); f(0, 1, 0, 72, 1, 72, R)
round_hall(E, CX, CZ, RR, top, floor=R, roof=R)
air(E, 33, 2, 66, 39, 8, 70); f(33, 9, 66, 39, 9, 70, R)
gate(E, "s", 36, N)
# --- floor: plate runner from the gate, the plate disc and the two field rings, patches of packed galena
f(35, 1, 36, 37, 1, 71, SC)
for x in range(2, 71):
    for z in range(2, 71):
        r = math.hypot(x - CX, z - CZ)
        if g(x, 1, z) != R: continue
        if r <= 6.0: s(x, 1, z, SC)
        elif 8.0 <= r <= 9.0 or 17.0 <= r <= 17.9: s(x, 1, z, SCR if x < CX else (AZ if x > CX else NEU))
for (cx, cz, rx, rz) in ((16, 22, 5, 4), (56, 20, 4, 5), (16, 54, 5, 4), (57, 54, 4, 4), (36, 11, 5, 3)):
    for x in range(cx - rx, cx + rx + 1):
        for z in range(cz - rz, cz + rz + 1):
            if ((x - cx) / rx) ** 2 + ((z - cz) / rz) ** 2 <= 1 and g(x, 1, z) == R: s(x, 1, z, PG)
for (x, z) in ((36, 60), (35, 50), (37, 45), (24, 36), (49, 40), (30, 22), (44, 24)): s(x, 1, z, SM)
# --- the coil: a 3x3 pillar tower to the dome, rings of energized galena, a tesla crown, a collar at y=18
T = top(0) - 1
for dx in (-1, 0, 1):
    for dz in (-1, 0, 1):
        f(CX + dx, 2, CZ + dz, CX + dx, T, CZ + dz, pil(3))
for dx in (-2, 2):
    for dz in range(-2, 3): s(CX + dx, 2, CZ + dz, SC); s(CX + dz, 2, CZ + dx, SC)
for y in range(4, T, 4):
    for dx in range(-2, 3):
        for dz in range(-2, 3):
            if max(abs(dx), abs(dz)) == 2 and not (abs(dx) == 2 and abs(dz) == 2):
                s(CX + dx, y, CZ + dz, SCR if y < 12 else AZ)
for dx in range(-3, 4):
    for dz in range(-3, 4):
        if max(abs(dx), abs(dz)) == 3 and not (abs(dx) == 3 and abs(dz) == 3): s(CX + dx, 18, CZ + dz, SC)
for (dx, dz) in ((0, -2), (0, 2), (-2, 0), (2, 0)): s(CX + dx, 12, CZ + dz, TESLA + "[down=false]")
s(CX, T + 1, CZ, "air") if False else None
# --- pylons on r=26, ring beam, ribs in to the collar
for k in range(8):
    ang = 22.5 + 45 * k
    px, pz = polar(CX, CZ, 26, ang)
    t = top(26)
    for dx in (0, 1):
        for dz in (0, 1): f(px + dx, 2, pz + dz, px + dx, t - 1, pz + dz, pil(3))
    north = px < CX
    for dx in (0, 1):
        for dz in (0, 1): s(px + dx, 5, pz + dz, SCR if north else AZ); s(px + dx, 9, pz + dz, SCR if north else AZ)
    s(px, t - 2, pz, TESLA + "[down=true]") if False else None
for x in range(CX - 29, CX + 30):
    for z in range(CZ - 29, CZ + 30):
        r = math.hypot(x - CX, z - CZ)
        if 26.7 <= r <= 27.7 and g(x, 12, z) == "air": s(x, 12, z, SC)
for k in range(8):
    ang = 22.5 + 45 * k
    for r10 in range(40, 270, 1):
        r = r10 / 10.0
        x, z = polar(CX, CZ, r, ang)
        y = int(round(12 + (27 - r) * (6.0 / 23.0) * -1 + 6 - 0)) if False else None
        t = top(r) - 1
        if g(x, t, z) == "air": s(x, t, z, SC)
for k in range(8):
    ang = 22.5 + 45 * k
    for r in (15.0, 23.0):
        x, z = polar(CX, CZ, r, ang); t = top(r) - 1
        if g(x, t, z) == SC: hang(E, x, z, t, 4)
# --- eight wall bays, centred on 0, 45, ... (90 is the gate)
def breaker(color):
    return lambda x, y, z, fc: (IRONB if 4 <= y <= 7 else (SC if y <= 3 else W))
for k in range(8):
    deg = 45 * k
    if deg == 90: continue
    kind = (0, 1, 2, 3)[k % 4]
    west = math.cos(math.radians(deg)) < -0.1
    if kind == 0: panel(E, CX, CZ, RR, deg, 9, 2, 9, None, lambda x, y, z, fc: (RSC if y <= 3 else SC))
    elif kind == 1:
        panel(E, CX, CZ, RR, deg, 8, 4, 7, IRONB); panel(E, CX, CZ, RR + 0.6, deg, 8, 4, 7, SCR if west else AZ)
    elif kind == 2: panel(E, CX, CZ, RR, deg, 8, 3, 8, SC)
    elif kind == 3:
        panel(E, CX, CZ, RR, deg, 9, 3, 10, R)
        for (y, d) in ((5, -4), (8, 2), (6, 5)):
            px, pz = polar(CX, CZ, RR + 0.6, deg + d); s(px, y, pz, ORE)
        for d in (-6, 0, 6):
            px, pz = polar(CX, CZ, RR - 1.0, deg + d); drip(E, px, pz, 10, 2)
for k in (0, 4):
    deg = 45 * k
    panel(E, CX, CZ, RR, deg, 14, 8, 8, RED if math.cos(math.radians(deg)) < 0 else BLUE)
# --- coil stands (cover) at r=14: plinth, neodymium, bulb
for ang in (45, 135, 225, 315):
    px, pz = polar(CX, CZ, 14, ang)
    for dx in (-1, 0, 1):
        for dz in (-1, 0, 1): s(px + dx, 2, pz + dz, SC)
    nth = px < CX
    s(px, 3, pz, NS if nth else NA); s(px, 4, pz, TESLA + "[down=false]")
# the fallen dome fragment (NE): heaped plate and galena
fx, fz = polar(CX, CZ, 22, 315)
for dx in range(-3, 4):
    for dz in range(-3, 4):
        d = math.hypot(dx, dz)
        if d <= 3.2 and g(fx + dx, 2, fz + dz) == "air":
            h = int(2.6 * (1 - d / 3.4)) + 1
            for y in range(2, 2 + h): s(fx + dx, y, fz + dz, R if (dx * 3 + dz + y) % 3 else SC)
s(fx, 5, fz, ORE)
for (dx, dz) in ((-4, 1), (4, -1), (1, 4)): s(fx + dx, 2, fz + dz, SC)
markers(E, [(22, 2, 24, "white"), (50, 2, 24, "white"), (22, 2, 50, "light_gray"), (50, 2, 50, "light_gray"), (36, 2, 18, "black"), (36, 2, 54, "gray"), (20, 2, 36, "cyan"), (52, 2, 36, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
