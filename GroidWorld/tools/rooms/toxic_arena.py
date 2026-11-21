"""Toxic / boss_arena (+ _b with the flag `b`): THE SILO (77 x 34 x 77, gate S on x = 38). The boss room of the set. v2.
A missile silo: a round shaft (radius 37) under a dome of radrock. At the middle the raised pad (a ring of cinder and chiseled radrock) holds THE BOMB on its plinth; round it a moat of acid
(r 10..14) crossed by four plate bridges flush with the floor; beyond it the broad ring road (the fighting floor) with rock outcrops, drum heaps and watch posts. Twelve fat cinder piers on r=31
and a ring beam of rusted plate at y=12 on eight inner piers (r=20), a crane bridge over the shaft on it, the hook hanging over the bomb; the silo doors overhead are a ring of plates with four
radial seams of uranium ore. Uranium rods hang from the ring beam: the light.
_b, AFTER THE BOMB: the pad is a crater (a pool of waste in a rim of broken plinth), the crane bridge has fallen across the floor with its hook, the ring beam is broken in three places and
has dropped its rods; nothing glows but uranium and waste.
Template: git show 07d331048:GroidWorld/.../toxic/delve/boss_arena.nbt. Run from GroidWorld/: python tools/rooms/toxic_arena.py <template> <out> [b]"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from toxic_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]; B = len(sys.argv) > 3 and sys.argv[3] == "b"
s, f, g = E.s, E.fill, E.g
N = 77; CX = CZ = 38; RR = 37
top = lambda r: 18 + int(14 * math.sqrt(max(0.0, 1 - (r / (RR + 0.5)) ** 2)))
f(0, 0, 0, 76, 33, 76, R); f(0, 1, 0, 76, 1, 76, R)
round_hall(E, CX, CZ, RR, top, floor=R, roof=R)
gate(E, "s", 38, N)
# ---- cave ground: broad patches of acidic radrock, tuff and gravel
ground(E, [(16, 22, 6, 4, ACIDR), (60, 20, 5, 5, TUFF), (14, 56, 5, 5, GRAVEL), (62, 56, 5, 4, ACIDR), (38, 8, 7, 3, GRAVEL), (38, 68, 5, 3, TUFF), (10, 38, 3, 6, TUFF), (66, 38, 3, 5, GRAVEL)])
f(37, 1, 54, 39, 1, 75, SC)
# ---- moat r 10..14 over acidic radrock, bridges on the axes, the pad r<=9
for x in range(22, 55):
    for z in range(22, 55):
        r = math.hypot(x - CX, z - CZ)
        if 10.0 <= r <= 14.4:
            s(x, 0, z, ACIDR); s(x, 1, z, ACID)
            if abs(x - CX) <= 1 or abs(z - CZ) <= 1: s(x, 1, z, RSP)
        elif r < 10.0: s(x, 1, z, R)
        if 14.4 < r <= 15.4 and abs(x - CX) > 1 and abs(z - CZ) > 1 and g(x, 1, z) in (R, SC): s(x, 1, z, SC if (x + z) % 3 else RSP)
# ---- the pad: a ring of cinder and chiseled radrock (r 5..8, two high), the plinth (r<=4.3) with the bomb
for x in range(CX - 9, CX + 10):
    for z in range(CZ - 9, CZ + 10):
        r = math.hypot(x - CX, z - CZ)
        if 5.2 <= r <= 8.2 and not (abs(x - CX) <= 1 or abs(z - CZ) <= 1): s(x, 2, z, CH if (x + z) % 2 else CIN)
        if 5.2 <= r <= 6.4 and not (abs(x - CX) <= 1 or abs(z - CZ) <= 1): s(x, 3, z, CINL + "[type=bottom]")
        if r <= 4.3:
            if B:
                if r >= 3.0: s(x, 2, z, CIN if (x + z) % 2 else CH); s(x, 3, z, "air") if False else None
                else: s(x, 1, z, WASTE)
            else:
                s(x, 2, z, CIN); s(x, 3, z, CH if r > 3.2 else CIN)
if not B:
    s(CX, 4, CZ, A + "nuclear_bomb")
    for (dx, dz) in ((-3, 0), (3, 0), (0, -3), (0, 3)): s(CX + dx, 4, CZ + dz, ROD + "[axis=y]")
else:
    for (dx, dz) in ((-4, 1), (3, 3), (-2, -4)): s(CX + dx, 3, CZ + dz, SL + "[type=bottom]")
    rubble(E, [(CX - 5, CZ + 2, 1), (CX + 4, CZ - 3, 2), (CX + 5, CZ + 3, 1), (CX - 3, CZ + 5, 1)])
# ---- ring beam at y=12 on eight piers (r=20), rods hung, the crane bridge across the shaft
for k in range(8):
    px, pz = polar(CX, CZ, 20, 22.5 + 45 * k)
    pier(E, px, pz, 2, 11, 2, B and k in (1, 4, 6))
for x in range(CX - 22, CX + 23):
    for z in range(CZ - 22, CZ + 23):
        r = math.hypot(x - CX, z - CZ)
        if 19.6 <= r <= 21.0:
            ang = math.degrees(math.atan2(z - CZ, x - CX)) % 360
            if B and any(abs((ang - a + 180) % 360 - 180) < 9 for a in (60, 175, 285)): continue
            s(x, 12, z, RSP)
if not B:
    rib(E, "x", 38, 18, 58, 13)
    f(38, 9, 38, 38, 12, 38, CHAIN); s(38, 8, 38, CIN) if False else None
    s(38, 13, 38, RSP)
    f(38, 9, 38, 38, 12, 38, CHAIN); s(38, 8, 38, IRONB)
    for k in range(8):
        px, pz = polar(CX, CZ, 20.3, 45 * k + 11)
        if g(px, 12, pz) == RSP: rod(E, px, pz, 12, 3)
else:
    f(24, 2, 46, 42, 2, 46, RSP); f(26, 2, 47, 40, 2, 47, W) if False else None
    s(38, 2, 47, CHAIN.replace("axis=y", "axis=z")); s(38, 2, 48, IRONB); rubble(E, [(30, 47, 1), (41, 45, 1)])
    for k in (0, 2, 5):
        px, pz = polar(CX, CZ, 20.3, 45 * k + 11)
        if g(px, 12, pz) == RSP: rod(E, px, pz, 12, 2)
    s(60, 2, 40, ROD + "[axis=x]"); s(18, 2, 36, ROD + "[axis=z]")
# ---- the silo doors overhead: a ring of plates at the dome's crown with four radial seams of ore
for x in range(CX - 15, CX + 16):
    for z in range(CZ - 15, CZ + 16):
        r = math.hypot(x - CX, z - CZ)
        if 5.0 <= r <= 14.0:
            t = top(r) - 1
            if g(x, t, z) == "air": s(x, t, z, RSP if (abs(x - CX) > 1 and abs(z - CZ) > 1) else ORE)
# ---- footing ring and cornice (the gate bay left open), eight bays on the wall
panel(E, CX, CZ, RR, 270, 160, 2, 3, W)
panel(E, CX, CZ, RR, 270, 160, 4, 4, None, lambda x, y, z, fc: (W if math.hypot(x - CX, z - CZ) > 37.6 else BST + "[facing=%s,half=bottom]" % fc))
for k in range(8):
    deg = 45 * k
    if deg == 90: continue
    kind = k % 4
    if kind == 0: panel(E, CX, CZ, RR, deg, 8, 5, 14, None, lambda x, y, z, fc: (R if math.hypot(x - CX, z - CZ) > 37.6 else (RS if y % 4 else RSP)))       # a pipe run of plate up the wall
    elif kind == 1: panel(E, CX, CZ, RR, deg, 9, 5, 10, ORE) if False else panel(E, CX, CZ, RR, deg, 7, 6, 9, CIN)
    elif kind == 2:
        panel(E, CX, CZ, RR, deg, 8, 4, 8, None, lambda x, y, z, fc: (R if math.hypot(x - CX, z - CZ) > 37.6 else IRONB))
    else:
        for (y, d) in ((5, -4), (9, 2), (7, 5)):
            px, pz = polar(CX, CZ, RR + 0.6, deg + d); s(px, y, pz, ORE)
# ---- twelve fat piers on r=31 (a few broken), rods on the ring road's shoulders
for k in range(12):
    ang = 15 + 30 * k
    if abs((ang - 90 + 180) % 360 - 180) < 20: continue
    px, pz = polar(CX, CZ, 31, ang)
    pier(E, px, pz, 2, top(31) - 1, 2, k in (2, 7) or (B and k in (4, 9)))
# ---- rock outcrops, watch posts, drum heaps, spills, sulfur (the ring road is the fighting floor, kept open in the middle)
for k, (ang, r) in enumerate(((20, 32), (60, 33), (115, 32), (150, 33), (205, 32), (245, 33), (295, 32), (335, 33), (30, 24), (330, 24), (150, 24), (210, 24), (90, 26), (270, 26))):
    px, pz = polar(CX, CZ, r, ang)
    if g(px, 2, pz) == "air": outcrop(E, px, pz, k)
for (ang, r) in ((128, 33), (52, 33), (270, 34)):
    px, pz = polar(CX, CZ, r, ang); watchpost(E, px, pz, 9)
for (ang, r) in ((40, 27), (140, 27), (220, 27), (320, 27)):
    px, pz = polar(CX, CZ, r, ang)
    drums(E, [(px, 2, pz), (px + 1, 2, pz), (px, 2, pz + 1), (px, 3, pz)]); barrels(E, [(px - 1, 2, pz)])
for ang in range(0, 360, 16):
    if abs((ang - 90 + 180) % 360 - 180) < 12: continue
    px, pz = polar(CX, CZ, RR - 1, ang); rubble(E, [(px, pz, 1 + (ang * 7) % 3)])
spill(E, [polar(CX, CZ, 22, 100), polar(CX, CZ, 22, 105), polar(CX, CZ, 23, 103), polar(CX, CZ, 24, 290), polar(CX, CZ, 25, 292)])
sulfur(E, [polar(CX, CZ, 33, 70), polar(CX, CZ, 33, 73), polar(CX, CZ, 32, 250), polar(CX, CZ, 34, 252), polar(CX, CZ, 33, 310)])
for (ang, r, n) in ((20, 12, 2), (100, 20, 3), (170, 14, 2), (240, 24, 3), (300, 16, 2), (30, 30, 2), (200, 32, 3), (130, 34, 2), (330, 28, 2), (60, 22, 1), (270, 30, 1)):
    x, z = polar(CX, CZ, r, ang); t = top(r) - 1
    if g(x, t + 1, z) != "air" and g(x, t, z) == "air": drip(E, x, z, t, n)
markers(E, [(24, 2, 24, "white"), (52, 2, 24, "white"), (24, 2, 54, "light_gray"), (52, 2, 54, "light_gray"), (38, 2, 18, "black"), (38, 2, 58, "gray"), (13, 2, 38, "cyan"), (63, 2, 38, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
