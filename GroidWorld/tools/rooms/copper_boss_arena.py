"""Copper / boss_arena: THE HEART ENGINE (81 x 38 x 81, gate S on x = 40). The Copper Works' boss room (boss_room piece).
A round foundry of radius 37 under a tall stepped dome. In the middle the crucible: a pool of lava inside a chimney ring of oxidised copper (four arches let its light out) that rises through the
dome. Round it an island of tile with a weathered-copper inlay, then a moat of lava under iron grate (the grate is the floor: it glows) cut by four 5-wide tile bridges on the compass
lines. Beyond the moat the foundry floor of polished andesite in broad smooth-stone patches. Round the wall a gallery of grate 12 up on sixteen posts, a bank of lit blast furnaces under copper hoods
along its back, reached by two ladders at the back of the hall. Eight ribs run from the posts under the dome to a crown ring round the chimney; lamps hang from them. Bays above the gallery:
verdigris plates and lit grilles.
Template: git show de510456f:GroidWorld/.../copper/delve/boss_arena.nbt. Run from GroidWorld/: python tools/rooms/copper_boss_arena.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from copper_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 81; CX = CZ = 40; R = 37
top = lambda r: 18 + int(16 * math.sqrt(max(0.0, 1 - (r / (R + 0.5)) ** 2)))
f(0, 0, 0, 80, 37, 80, DB); f(0, 1, 0, 80, 1, 80, PA)
round_hall(E, CX, CZ, R, top)
air(E, 37, 2, 75, 43, 8, 78); f(37, 9, 75, 43, 9, 78, DT)
gate(E, "s", 40, N)
# --- floor by radius: island tile with a copper inlay, moat (lava at y=0, grate at y=1), bridges, foundry floor
for x in range(3, 78):
    for z in range(3, 78):
        r = math.hypot(x - CX, z - CZ)
        if r > R: continue
        bridge = abs(x - CX) <= 2 or abs(z - CZ) <= 2
        if r <= 9.4: s(x, 1, z, DT)
        if 7.2 <= r <= 8.2: s(x, 1, z, cu("cut_copper", 1))
        if 9.4 < r <= 17.4:
            if bridge: s(x, 1, z, DT if (x + z) % 7 else CDT)
            else: s(x, 0, z, "lava"); s(x, 1, z, GRATE)
        if 17.4 < r <= 18.4 and not bridge: s(x, 1, z, PD)                 # the moat's outer kerb
        if 26.0 <= r <= 26.8 and g(x, 1, z) == "polished_andesite": s(x, 1, z, DT)
for (cx, cz, rx, rz) in ((16, 22, 5, 4), (64, 24, 5, 4), (18, 60, 5, 4), (62, 60, 4, 5), (40, 8, 5, 3)):
    for x in range(cx - rx, cx + rx + 1):
        for z in range(cz - rz, cz + rz + 1):
            if ((x - cx) / rx) ** 2 + ((z - cz) / rz) ** 2 <= 1 and g(x, 1, z) == "polished_andesite": s(x, 1, z, SM)
f(39, 1, 58, 41, 1, 76, DT)
for (x, z) in ((40, 66), (39, 62), (22, 40), (58, 38), (40, 22), (30, 56), (52, 28)): s(x, 1, z, CDT)
# --- the crucible: lava pool r<3.4 (y=0..1), chimney ring r 3.4..4.6 of oxidised copper to the dome with arches at the compass points
for x in range(CX - 6, CX + 7):
    for z in range(CZ - 6, CZ + 7):
        r = math.hypot(x - CX, z - CZ); t = top(r)
        if r < 3.4: s(x, 0, z, "lava"); s(x, 1, z, "lava")
        elif r <= 4.6:
            arch = (abs(x - CX) <= 1 or abs(z - CZ) <= 1)
            for y in range(2, top(4.0)):
                if arch and y <= 5: continue
                s(x, y, z, cu("copper_block" if y % 6 else "cut_copper", 3 if y > 4 else 2))
for x in range(CX - 1, CX + 2):
    for z in (CZ - 5, CZ + 5): s(x, 6, z, cu("cut_copper_stairs", 2, "[facing=%s,half=top]" % ("south" if z < CZ else "north")))
for z in range(CZ - 1, CZ + 2):
    for x in (CX - 5, CX + 5): s(x, 6, z, cu("cut_copper_stairs", 2, "[facing=%s,half=top]" % ("east" if x < CX else "west")))
for k in range(4):
    x, z = polar(CX, CZ, 4.0, 45 + 90 * k); s(x, top(4.0), z, DT); s(x, top(4.0) + 1, z, ROD + "[facing=up,powered=false,waterlogged=false]") if False else None
# --- gallery: 16 posts at r=31, deck at y=12 for 31..36.4, rail on the inner edge, a bank of furnaces at its back
for k in range(16):
    ang = 11.25 + 22.5 * k
    px, pz = polar(CX, CZ, 31.0, ang)
    f(px, 2, pz, px, 11, pz, PD); s(px, 2, pz, cu("cut_copper", 1)); s(px, 11, pz, cu("cut_copper", 1))
for x in range(CX - 39, CX + 40):
    for z in range(CZ - 39, CZ + 40):
        r = math.hypot(x - CX, z - CZ)
        if 31.0 <= r <= 36.4 and g(x, 12, z) == "air" and not (abs(x - CX) <= 3 and z > CZ + 30):
            s(x, 12, z, GRATE)
        if 30.4 <= r < 31.0 and g(x, 12, z) == "air": s(x, 12, z, GRATE)
        if 30.2 <= r <= 31.0 and g(x, 13, z) == "air" and g(x, 12, z) == GRATE.split(":")[1] and not (abs(x - CX) <= 3 and z > CZ + 30): s(x, 13, z, "iron_bars")
# ladders to the gallery at the back (angles 215 and 325): a column of ladder against the wall
for deg in (215, 325):
    x, z = polar(CX, CZ, 36.0, deg)
    for y in range(2, 14): s(x, y, z, "ladder[facing=%s]" % facing_in(CX, CZ, x, z))
    for dx in (-1, 0, 1):
        for dz in (-1, 0, 1):
            if (dx or dz) and g(x + dx, 12, z + dz) == "air" and math.hypot(x + dx - CX, z + dz - CZ) <= 36.4: pass
# the furnace bank behind the gallery, at y=13 on the wall face between 20 and 160 degrees is the gate side: keep 60..120 plain, bank elsewhere
def furnace(x, y, z, fc):
    return ("blast_furnace[facing=%s,lit=true]" % fc) if y == 13 else (cu("cut_copper_stairs", 1, "[facing=%s,half=bottom]" % fc) if y == 14 else cu("cut_copper", 3 if y > 16 else 2))
for k in range(16):
    deg = 22.5 * k + 0.0
    if 55 <= deg <= 125: continue
    if k % 2 == 0: panel(E, CX, CZ, R, deg, 8, 13, 19, None, furnace)
for k in range(16):
    deg = 22.5 * k + 11.25
    kind = k % 3
    if 55 <= deg <= 125: continue
    if kind == 0: panel(E, CX, CZ, R, deg, 8, 14, 22, cu("cut_copper", 3))
    elif kind == 1: panel(E, CX, CZ, R, deg, 7, 15, 20, "iron_bars"); panel(E, CX, CZ, R + 0.6, deg, 7, 15, 20, "redstone_lamp[lit=true]")
# --- ribs under the dome from the posts line to a crown ring at r=7, lamps from the ribs
for k in range(8):
    ang = 22.5 + 45 * k
    for r10 in range(70, 372):
        x, z = polar(CX, CZ, r10 / 10.0, ang); t = top(r10 / 10.0) - 1
        if g(x, t, z) == "air": s(x, t, z, PD)
for x in range(CX - 9, CX + 10):
    for z in range(CZ - 9, CZ + 10):
        r = math.hypot(x - CX, z - CZ)
        if 6.4 <= r <= 7.4: s(x, top(r) - 1, z, cu("cut_copper", 1))
for k in range(8):
    ang = 22.5 + 45 * k
    for rr in (18.0, 27.0):
        x, z = polar(CX, CZ, rr, ang); t = top(rr) - 1
        if g(x, t, z) == "polished_deepslate": hang(E, x, z, t, 5)
# --- fallen: a rib bay with a pipe hanging, and an iron-bar gate half raised on the north (door of the crucible's store)
for y in range(6, 12): s(CX, y, 1, "air") if False else None
# --- spawn markers on the foundry floor and the bridges
markers(E, [(22, 2, 28, "white"), (58, 2, 28, "white"), (22, 2, 52, "light_gray"), (58, 2, 52, "light_gray"), (40, 2, 22, "black"), (40, 2, 14, "gray"), (24, 2, 40, "cyan"), (56, 2, 40, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
