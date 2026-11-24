"""Sanctum / boss_arena and boss_arena_b (105 x 44 x 105, gate S at x=52): THE TREACHEROUS RING, and the same hall after the fight ('b').
A round hall of radius 47 under a stepped dome. Sixteen fat piers at radius 36 carry a ring beam at y=24 and sixteen ribs that climb to a crown ring. The floor is a plain
fighting floor of tile inlaid with rings of pale slate and chiseled tile and an etched seal at the centre; at radius 18 a ring trench of soul magma lies under netherite
grate, crossed by four flush tile bridges. Between the piers the wall carries soul glass lancets and sixteen treacherous gargoyles on pedestals. Soul lanterns hang on long chains.
'b' (after): two bridges broken and the trench open to the magma, three piers brought down with their drums rolled over the floor, the ring beam gapped, cracked tile in
rays from the centre, a heap of cracked brick under the broken beam.
Run from GroidWorld/: python tools/rooms/sanctum_arena.py <template.nbt> <out.nbt> [b]"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from sanctum_kit import *
from copper_kit import panel
E, jig = start(sys.argv[1]); OUT = sys.argv[2]; B = len(sys.argv) > 3 and sys.argv[3] == "b"
s, f, g = E.s, E.fill, E.g
CX = CZ = 52; R = 47
def top(r): return int(41 - 14 * (r / R) ** 2)
for x in range(CX - R - 3, CX + R + 4):
    for z in range(CZ - R - 3, CZ + R + 4):
        r = math.hypot(x - CX, z - CZ)
        if r <= R + 2.2:
            s(x, 0, z, BR); s(x, 1, z, TL)
            if r <= R + 0.5:
                t = top(r)
                for y in range(2, t): s(x, y, z, "air")
                s(x, t, z, TL); s(x, t + 1, z, BR)
            else:
                for y in range(2, 43): s(x, y, z, BR)
# gate S: passage from the wall to the box edge, a flare of arch stairs inside
f(51, 2, 98, 53, 5, 104, "air"); f(50, 2, 98, 50, 6, 104, BR); f(54, 2, 98, 54, 6, 104, BR); f(50, 6, 98, 54, 6, 104, CT)
f(51, 1, 98, 53, 1, 103, CT); f(50, 1, 98, 54, 1, 104, CT)
f(50, 2, 96, 54, 6, 97, "air"); s(50, 7, 96, "air")
f(49, 2, 96, 49, 7, 97, PIL + "[axis=y]"); f(55, 2, 96, 55, 7, 97, PIL + "[axis=y]"); f(49, 7, 96, 55, 7, 97, CT)
s(50, 6, 97, BST + "[facing=east,half=top]"); s(54, 6, 97, BST + "[facing=west,half=top]")
# floor inlay: rings, the seal, the trench and its bridges
BR_ANG = (0, 90, 180, 270)
def on_bridge(x, z):
    return any(abs(((math.degrees(math.atan2(z - CZ, x - CX)) - a + 180) % 360) - 180) * math.hypot(x - CX, z - CZ) * math.pi / 180 <= 2.6 for a in BR_ANG)
for x in range(CX - R, CX + R + 1):
    for z in range(CZ - R, CZ + R + 1):
        r = math.hypot(x - CX, z - CZ)
        if r > R: continue
        if r <= 3.5: s(x, 1, z, ETT)
        elif r <= 5.5: s(x, 1, z, PL)
        elif 8.5 <= r <= 9.5: s(x, 1, z, CT)
        elif 12 <= r <= 13 or 25 <= r <= 26: s(x, 1, z, PL)
        elif 30 <= r <= 31: s(x, 1, z, CT)
        if 16.5 <= r <= 19.5:
            if on_bridge(x, z): s(x, 1, z, CT)
            else: s(x, 0, z, MAGMA); s(x, 1, z, GRATE)
        if 16 <= r < 16.5 or 19.5 < r <= 20: s(x, 1, z, CT)
# piers: 16 at r=36, 3x3, to just under the roof; ring beam at y=24 joining them
for i in range(16):
    px, pz = polar(CX, CZ, 36, i * 22.5)
    h = top(36) - 1
    pier(E, px, pz, 2, h)
for i in range(16):
    for dr in (0, 1):
        pass
for a in range(0, 3600):
    x, z = polar(CX, CZ, 36, a / 10.0)
    s(x, 24, z, PIL + "[axis=y]"); s(x, 25, z, BR) if False else None
# ribs from each pier up the dome to a crown ring at r=6
for i in range(16):
    for r10 in range(60, 360):
        x, z = polar(CX, CZ, r10 / 10.0, i * 22.5)
        y = top(r10 / 10.0) - 1
        if g(x, y, z) == "air": s(x, y, z, PIL + "[axis=y]")
for a in range(0, 3600, 5):
    x, z = polar(CX, CZ, 6, a / 10.0); y = top(6) - 1
    s(x, y, z, CT)
# wall: pilasters on the pier angles, lancets and gargoyles between
for i in range(16):
    deg = i * 22.5
    if deg != 90: panel(E, CX, CZ, R, deg, 3, 2, 20, PIL + "[axis=y]")   # 90: the south gate (a pilaster there plugged the doorway)
    panel(E, CX, CZ, R, deg + 11.25, 5, 8, 18, GLASS)
for i in range(16):
    x, z = polar(CX, CZ, R - 2, i * 22.5 + 11.25)
    fc = facing_in(CX, CZ, x, z)
    f(x, 2, z, x, 3, z, BR); s(x, 2, z, CT)
    s(x, 4, z, NX + "treacherous_gargoyle_statue[facing=%s,half=lower,salted=false]" % fc); s(x, 5, z, NX + "treacherous_gargoyle_statue[facing=%s,half=upper,salted=false]" % fc)
# lanterns: on the ring beam and on ribs, long chains
for i in range(16):
    x, z = polar(CX, CZ, 36, i * 22.5 + 11.25)
    if g(x, 24, z) == "soul_slate_brick_pillar" and g(x, 23, z) == "air": hang(E, x, z, 23, 6)
    x, z = polar(CX, CZ, 22, i * 22.5)
    y = top(22) - 1
    if g(x, y, z) == "soul_slate_brick_pillar" and g(x, y - 1, z) == "air": hang(E, x, z, y - 1, 8)
    x, z = polar(CX, CZ, 12, i * 22.5)
    y = top(12) - 1
    if g(x, y, z) == "soul_slate_brick_pillar" and g(x, y - 1, z) == "air": hang(E, x, z, y - 1, 5)
if B:
    # bridges east and north broken
    for (a0) in (0, 270):
        for r10 in range(172, 192):
            for off in range(-3, 4):
                x, z = polar(CX, CZ, r10 / 10.0, a0 + off * 3)
                if 16.4 <= math.hypot(x - CX, z - CZ) <= 19.6 and abs(off) <= 2: s(x, 0, z, MAGMA); s(x, 1, z, MAGMA)
    # three piers down: remove above y=8, drums on the floor, a gap in the ring beam
    for i in (3, 4, 12):
        px, pz = polar(CX, CZ, 36, i * 22.5)
        for dx in range(-1, 2):
            for dz in range(-1, 2): f(px + dx, 9, pz + dz, px + dx, top(36), pz + dz, "air")
        for dx in range(-1, 2):
            for dz in range(-1, 2): s(px + dx, 8, pz + dz, CBR)
        ux, uz = polar(CX, CZ, 30, i * 22.5)
        for k in range(5):
            x, z = polar(CX, CZ, 29 - k * 3, i * 22.5 + 4)
            s(x, 2, z, PIL + "[axis=%s]" % ("x" if k % 2 else "z"))
        for a in range(-12, 13):
            x, z = polar(CX, CZ, 36, i * 22.5 + a / 2.0)
            if g(x, 24, z) != "air": s(x, 24, z, "air")
        for (r, d, h) in ((26, -3, 1), (25, 0, 2), (27, 2, 1), (24, 5, 1), (28, -6, 1)):
            x, z = polar(CX, CZ, r, i * 22.5 + d)
            f(x, 2, z, x, 1 + h, z, CBR)
    for i in range(0, 16, 2):
        for r10 in range(70, 360, 3):
            x, z = polar(CX, CZ, r10 / 10.0, i * 22.5 + 11.25)
            if g(x, 1, z) in ("soul_slate_tiles", "chiseled_soul_slate_tiles", "pale_soul_slate") : s(x, 1, z, CBR)
# spawn markers
markers(E, [(*polar(CX, CZ, 24, d)[:1], 2, polar(CX, CZ, 24, d)[1], c) for d, c in ((22, "white"), (112, "white"), (202, "light_gray"), (292, "light_gray"), (67, "black"), (157, "gray"), (247, "cyan"), (337, "yellow"))])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
