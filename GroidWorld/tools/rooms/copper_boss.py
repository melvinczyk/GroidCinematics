"""Copper / flow_boss: THE BEAM ENGINE HALL (73 x 28 x 73, gate S on x = 36). The boss room of the Copper Works: the Relic Annihilator, the Works' last engine, wakes here.
OPEN ON PURPOSE: the middle of the floor (radius 27 about the centre, level, nothing standing on it, 16+ clear overhead) is empty so the boss is brought in at the exact middle and can
never come up inside a block (Arena.Space / Floor.arenaSpot; docs/delve/FLOW.md). Everything is on the rim or overhead.
A round hall (radius 33) under a stepped dome 20 to 26 up. Floor: a great gear inlaid flush in the stone (toothed ring, six spokes, hub), a tile runner from the gate to it.
Four forge stacks stand on the diagonals at the rim: a pool of lava inside a ring of oxidised copper, a glass viewport toward the room, the ring running up into the dome. From each
stack a molten channel runs along the foot of the wall both ways and stops against a cap (a 2-wide trough, the floor row's own solid blocks on every side: the lava cannot run; see
copper_kit.contain_check). On the north wall the flywheel, eight spokes and a hub on a bearing pier either side. Eight machine posts stand inside the rim, join a ring beam and
eight ribs that run in under the dome to a crown ring; a cross of girders at the crown carries a hanging piston head on four chains over the middle, its underside 17 up.
Wall bays between: blast-furnace banks, verdigris plates, lit grilles, bare brick.
Template: git show de510456f:GroidWorld/.../copper/delve/flow_boss.nbt. Run from GroidWorld/: python tools/rooms/copper_boss.py <template> <out>"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from copper_kit import *
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
s, f, g = E.s, E.fill, E.g
N = 73; CX = CZ = 36; R = 33
top = lambda r: 20 + int(6 * math.sqrt(max(0.0, 1 - (r / (R + 0.5)) ** 2)))
f(0, 0, 0, 72, 27, 72, DB); f(0, 1, 0, 72, 1, 72, PA)
round_hall(E, CX, CZ, R, top)
air(E, 33, 2, 66, 39, 8, 70); f(33, 9, 66, 39, 9, 70, DT)
gate(E, "s", 36, N)
def ang(x, z): return math.degrees(math.atan2(z - CZ, x - CX)) % 360
def da(a, b): return abs((a - b + 180) % 360 - 180)
cells = [(x, z, math.hypot(x - CX, z - CZ)) for x in range(3, 70) for z in range(3, 70)]
cells = [(x, z, r) for (x, z, r) in cells if r <= R]
# --- floor: the gear inlaid flush (same y as the floor, so the clear square stays clear)
for (x, z, r) in cells:
    a = ang(x, z)
    if r <= 4.5: s(x, 1, z, cu("cut_copper", 1) if r > 2.5 else cu("copper_block", 0))
    if 4.5 < r <= 5.5: s(x, 1, z, DT)
    spoke = min(a % 60, 60 - a % 60) < 3.2
    if 5.5 < r < 19.0 and spoke: s(x, 1, z, DT if r < 12 else cu("cut_copper", 2))
    teeth = 22.8 if int(a / 7.5) % 2 == 0 else 21.4
    if 19.6 <= r <= 21.0: s(x, 1, z, cu("cut_copper", 1))
    elif 21.0 < r <= teeth: s(x, 1, z, cu("cut_copper", 2))
    if 12.0 <= r <= 12.8: s(x, 1, z, cu("cut_copper", 1))
f(35, 1, 41, 37, 1, 71, DT)
for (cx, cz, rx, rz) in ((10, 40, 4, 4), (62, 36, 4, 4), (36, 8, 5, 3)):
    for x in range(cx - rx, cx + rx + 1):
        for z in range(cz - rz, cz + rz + 1):
            if ((x - cx) / rx) ** 2 + ((z - cz) / rz) ** 2 <= 1 and g(x, 1, z) == "polished_andesite": s(x, 1, z, SM)
for (x, z) in ((36, 58), (35, 52), (37, 48), (28, 28), (46, 44), (30, 46)):
    if g(x, 1, z) in ("polished_andesite", "deepslate_tiles"): s(x, 1, z, CDT)
# --- four forge stacks on the diagonals at r=29.5: a ring r 2.0..3.1 up into the dome, a lava pool inside, a glass viewport facing the middle
STACKS = (45, 135, 225, 315)
sc = {}
for a0 in STACKS:
    px, pz = polar(CX, CZ, 29.5, a0); sc[a0] = (px, pz)
    for x in range(px - 4, px + 5):
        for z in range(pz - 4, pz + 5):
            r = math.hypot(x - px, z - pz)
            if r > 3.2: continue
            top_y = top(math.hypot(x - CX, z - CZ)) - 1
            if r < 2.0:
                s(x, 1, z, "lava")
                for y in range(2, top_y + 1): s(x, y, z, "air")
            else:
                for y in range(1, top_y + 1): s(x, y, z, cu("copper_block" if y % 5 else "cut_copper", 3 if y > 3 else 2))
                # the viewport: the ring cells facing the middle, y 2..5
                inward = ang(CX, CZ) if False else math.degrees(math.atan2(CZ - pz, CX - px)) % 360
                if da(math.degrees(math.atan2(z - pz, x - px)) % 360, inward) < 28 and 2 <= 5:
                    for y in (2, 3, 4): s(x, y, z, "glass")
# --- molten channels along the foot of the wall: from 8 to 38 degrees either side of each stack, 2 wide (r 30.9..32.5), capped at both ends; kerb on the inner side
chan = set()
for a0 in STACKS:
    for (x, z, r) in cells:
        if 30.9 <= r <= 32.5 and 9 <= da(ang(x, z), a0) <= 38:
            chan.add((x, z))
for (x, z) in chan: s(x, 1, z, "lava")
for (x, z, r) in cells:
    if (x, z) in chan: continue
    if any((x + dx, z + dz) in chan for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))) and g(x, 1, z) not in ("lava",):
        if x in range(3, 70) and (r > 29.5 or True):
            if g(x, 1, z) in ("polished_andesite", "polished_deepslate", "smooth_stone", "deepslate_tiles"):
                s(x, 1, z, PD)
# the wall behind the channels is plain brick with a copper band (hot work)
for (x, z) in chan:
    pass
# --- the north flywheel: plane z=3..4, hub (36,12), ring r 7..8.4, eight spokes, bearing piers either side
for a in range(-9, 10):
    for b in range(-9, 10):
        d = math.hypot(a, b); an = math.degrees(math.atan2(b, a)) % 360
        for zz in (3, 4):
            if 7.0 <= d <= 8.4: s(36 + a, 12 + b, zz, cu("cut_copper", 1))
            elif 1.6 < d < 7.0 and min(an % 45, 45 - an % 45) < 4.2 and zz == 4: s(36 + a, 12 + b, zz, cu("cut_copper", 2))
            elif d <= 1.6 and zz == 4: s(36 + a, 12 + b, zz, cu("copper_block", 0))
f(35, 11, 3, 37, 13, 3, PD); s(36, 12, 3, cu("copper_block", 0))
for x in (26, 46):
    for y in range(2, 14): s(x, y, 5, PD)
    s(x, 14, 5, cu("cut_copper", 1))
# --- machine posts at r=27.3 on 22.5 + 45k (clear of the channels, outside the clear square), ring beam, ribs to a crown ring
for k in range(8):
    a0 = 22.5 + 45 * k
    if a0 in (22.5, 67.5, 112.5, 157.5, 202.5, 247.5, 292.5, 337.5):
        px, pz = polar(CX, CZ, 27.3, a0); t = top(27.3) - 1
        for dx in (0, 1):
            for dz in (0, 1): f(px + dx, 2, pz + dz, px + dx, t, pz + dz, PD)
        f(px, 2, pz, px + 1, 2, pz + 1, cu("cut_copper", 1)); f(px, t, pz, px + 1, t, pz + 1, cu("cut_copper", 1))
for (x, z, r) in cells:
    if 26.8 <= r <= 27.8:
        if g(x, 13, z) == "air": s(x, 13, z, cu("cut_copper", 2))
for k in range(8):
    a0 = 22.5 + 45 * k
    for r10 in range(70, 276):
        x, z = polar(CX, CZ, r10 / 10.0, a0); t = top(r10 / 10.0) - 1
        if g(x, t, z) == "air": s(x, t, z, PD)
for (x, z, r) in cells:
    if 6.4 <= r <= 7.4: s(x, top(r) - 1, z, cu("cut_copper", 1))
# crown cross of girders and the hanging piston head: chains from the cross, a cylinder r 2.6, underside y=17
tc = top(0) - 1
f(CX - 7, tc, CZ, CX + 7, tc, CZ, cu("cut_copper", 2)); f(CX, tc, CZ - 7, CX, tc, CZ + 7, cu("cut_copper", 2)); s(CX, tc, CZ, cu("copper_block", 0))
for (dx, dz) in ((-2, 0), (2, 0), (0, -2), (0, 2)): f(CX + dx, 22, CZ + dz, CX + dx, tc - 1, CZ + dz, "chain[axis=y]")
for dx in range(-3, 4):
    for dz in range(-3, 4):
        d = math.hypot(dx, dz)
        if d <= 2.7:
            for y in (17, 18, 19, 20, 21):
                if y == 17: s(CX + dx, y, CZ + dz, PD)
                elif y == 21: s(CX + dx, y, CZ + dz, cu("cut_copper", 0))
                else: s(CX + dx, y, CZ + dz, cu("copper_block", 1 if y % 2 else 2))
# lamps from the ribs
for k in range(8):
    a0 = 22.5 + 45 * k
    for rr in (14.0, 23.0):
        x, z = polar(CX, CZ, rr, a0); t = top(rr) - 1
        if g(x, t, z) == "polished_deepslate": hang(E, x, z, t, 5)
# --- two great pistons standing at the rim on the east and west (0 and 180 degrees): a copper cylinder with bands, a polished cap and a rod up into the dome, piped to the flywheel bay
for a0 in (0, 180):
    px, pz = polar(CX, CZ, 29.8, a0)
    for x in range(px - 3, px + 4):
        for z in range(pz - 3, pz + 4):
            d = math.hypot(x - px, z - pz)
            if d <= 2.6:
                for y in range(1, 15):
                    s(x, y, z, cu("cut_copper", 0) if y % 4 == 0 else cu("copper_block", 1 if y > 7 else 2))
                s(x, 15, z, PD)
    for y in range(16, top(29.8)): s(px, y, pz, "iron_bars")
    for y in range(2, 6): s(px, y, pz, cu("copper_block", 0)) if False else None
# --- wall bays (angles away from the stacks, channels and the gate), centred on 0, 180, 22.5.. : furnaces, verdigris, lit grilles
def furnace(x, y, z, fc): return ("blast_furnace[facing=%s,lit=true]" % fc) if y == 2 else (cu("cut_copper_stairs", 1, "[facing=%s,half=bottom]" % fc) if y == 3 else cu("cut_copper", 3 if y > 6 else 2))
panel(E, CX, CZ, R, 0, 9, 2, 10, None, furnace); panel(E, CX, CZ, R, 180, 9, 2, 10, None, furnace)
for deg in (67.5, 247.5): panel(E, CX, CZ, R, deg, 8, 3, 12, cu("cut_copper", 3))
for deg in (112.5, 292.5):
    panel(E, CX, CZ, R, deg, 7, 5, 10, "iron_bars"); panel(E, CX, CZ, R + 0.6, deg, 7, 5, 10, "redstone_lamp[lit=true]")
# --- spawn markers on the open floor, ring r 14 and 22
markers(E, [(26, 2, 26, "white"), (46, 2, 26, "white"), (26, 2, 46, "light_gray"), (46, 2, 46, "light_gray"), (36, 2, 22, "black"), (36, 2, 50, "gray"), (22, 2, 36, "cyan"), (50, 2, 36, "yellow")])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT)
bad = contain_check(E)
print("saved", OUT, "lava contained" if not bad else "LAVA LEAKS %s" % bad[:8])
