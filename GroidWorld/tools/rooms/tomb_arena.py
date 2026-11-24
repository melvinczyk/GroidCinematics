"""Tomb round halls, sized from the template (R = size//2 - 5, everything scaled by R/47 from the Sanctum Ring's numbers). Modes:
  a  boss_arena   THE BURIAL CHAMBER (75 x 30 x 75): round hall under a stepped dome, 16 piers carrying a ring beam and ribs to a crown ring, tile floor inlaid with
                  rings of sandstone and cut red sandstone and a seal at the centre, a ring trench of magma under flush grate-blocks crossed by four tile bridges, gold
                  idols on pedestals between amber lancets, lanterns on long chains.
  b  boss_arena_b THE CHAMBER AFTER THE FIGHT: two bridges broken to the magma, three piers down with their drums over the floor, the ring beam gapped, cracked rays in the floor.
  c  flow_boss    THE SUN CHAMBER (69 x 28 x 69): the same hall with no trench; a one-step round dais at the centre holding the king's sarcophagus (chiseled sandstone with a gold
                  lid), four braziers on it, and a ring of eight inlaid sun rays across the floor.
Run from GroidWorld/: python tools/rooms/tomb_arena.py <template.nbt> <out.nbt> [a|b|c]"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0])
from tomb_kit import *
from copper_kit import panel
E, jig = start(sys.argv[1]); OUT = sys.argv[2]
MODE = sys.argv[3] if len(sys.argv) > 3 else "a"; B = MODE == "b"; HALL = MODE == "c"
s, f, g = E.s, E.fill, E.g
NS = E.R.sx; H_ = E.R.sy; CX = CZ = NS // 2; R = NS // 2 - 5; K = R / 47.0
HT = H_ - 3
def top(r): return int(round(HT - 0.3415 * HT * (r / R) ** 2 - 0.01))
PR = int(round(36 * K)); BEAM = int(H_ * 24 / 44); RT = 18 * K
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
                for y in range(2, H_ - 1): s(x, y, z, BR)
# gate S: passage from the wall to the box edge, arch inside
ze = NS - 1; zw = CZ + R - 2
f(CX - 1, 2, zw, CX + 1, 5, ze, "air"); f(CX - 2, 2, zw, CX - 2, 6, ze, BR); f(CX + 2, 2, zw, CX + 2, 6, ze, BR); f(CX - 2, 6, zw, CX + 2, 6, ze, CT)
f(CX - 1, 1, zw, CX + 1, 1, ze - 1, CT); f(CX - 2, 1, zw, CX + 2, 1, ze, CT)
f(CX - 2, 2, zw - 2, CX + 2, 6, zw - 1, "air")
f(CX - 3, 2, zw - 2, CX - 3, 7, zw - 1, PIL); f(CX + 3, 2, zw - 2, CX + 3, 7, zw - 1, PIL); f(CX - 3, 7, zw - 2, CX + 3, 7, zw - 1, CT)
s(CX - 2, 6, zw - 1, BST + "[facing=east,half=top]"); s(CX + 2, 6, zw - 1, BST + "[facing=west,half=top]")
# floor inlay
def on_bridge(x, z):
    r = math.hypot(x - CX, z - CZ)
    return any(abs(((math.degrees(math.atan2(z - CZ, x - CX)) - a + 180) % 360) - 180) * r * math.pi / 180 <= 2.3 for a in (0, 90, 180, 270))
for x in range(CX - R, CX + R + 1):
    for z in range(CZ - R, CZ + R + 1):
        r = math.hypot(x - CX, z - CZ)
        if r > R: continue
        k = r / K
        if k <= 3.5: s(x, 1, z, ETT)
        elif k <= 5.5: s(x, 1, z, PL)
        elif 8.5 <= k <= 9.5: s(x, 1, z, CT)
        elif 12 <= k <= 13 or 25 <= k <= 26: s(x, 1, z, PL)
        elif 30 <= k <= 31: s(x, 1, z, CT)
        if not HALL:
            if 16.5 <= k <= 19.5:
                if on_bridge(x, z): s(x, 1, z, CT)
                else: s(x, 0, z, MAGMA); s(x, 1, z, GRATE)
            if 16 <= k < 16.5 or 19.5 < k <= 20: s(x, 1, z, CT)
        else:
            ang = math.degrees(math.atan2(z - CZ, x - CX)) % 360
            if 9 * K <= r <= 30 * K and min(ang % 45, 45 - ang % 45) * r * math.pi / 180 <= 1.1: s(x, 1, z, CT)
# piers on the ring, ring beam, ribs, crown ring
for i in range(16):
    px, pz = polar(CX, CZ, PR, i * 22.5)
    pier(E, px, pz, 2, top(PR) - 1)
for a in range(0, 3600):
    x, z = polar(CX, CZ, PR, a / 10.0)
    s(x, BEAM, z, PIL)
for i in range(16):
    for r10 in range(int(60 * K), int(PR * 10)):
        x, z = polar(CX, CZ, r10 / 10.0, i * 22.5)
        y = top(r10 / 10.0) - 1
        if g(x, y, z) == "air": s(x, y, z, PIL)
for a in range(0, 3600, 5):
    x, z = polar(CX, CZ, 6 * K, a / 10.0); y = top(6 * K) - 1
    s(x, y, z, CT)
# wall: pilasters on the pier angles, lancets between, gold idols on pedestals
for i in range(16):
    deg = i * 22.5
    if deg != 90: panel(E, CX, CZ, R, deg, 3.5, 2, int(20 * K) + 2, PIL)   # 90: the south gate (a pilaster there plugged the doorway)
    panel(E, CX, CZ, R, deg + 11.25, 6, int(8 * K) + 2, int(18 * K) + 2, GLASS)
for i in range(16):
    x, z = polar(CX, CZ, R - 2, i * 22.5 + 11.25)
    f(x, 2, z, x, 3, z, BR); s(x, 2, z, CT)
    s(x, 4, z, NX + "treacherous_gargoyle_statue[half=lower]"); s(x, 5, z, NX + "treacherous_gargoyle_statue[half=upper]")
# lanterns on long chains
for i in range(16):
    x, z = polar(CX, CZ, PR, i * 22.5 + 11.25)
    if g(x, BEAM, z) == "chiseled_sandstone" and g(x, BEAM - 1, z) == "air": hang(E, x, z, BEAM - 1, 5)
    x, z = polar(CX, CZ, 22 * K, i * 22.5)
    y = top(22 * K) - 1
    if g(x, y, z) == "chiseled_sandstone" and g(x, y - 1, z) == "air": hang(E, x, z, y - 1, 6)
if HALL:
    # the king's dais: one step up, a sarcophagus with a gold lid, braziers at the corners
    for x in range(CX - 7, CX + 8):
        for z in range(CZ - 7, CZ + 8):
            r = math.hypot(x - CX, z - CZ)
            if r <= 6.3: s(x, 2, z, TL)
            if 6.3 < r <= 7.3: s(x, 2, z, BST + "[facing=%s,half=bottom]" % ("east" if x < CX - 4 else "west" if x > CX + 4 else "south" if z < CZ else "north"))
    f(CX - 1, 3, CZ - 3, CX + 1, 4, CZ + 3, CT); f(CX - 1, 5, CZ - 3, CX + 1, 5, CZ + 3, "gold_block")
    f(CX - 2, 3, CZ - 2, CX - 2, 3, CZ + 2, BSL + "[type=bottom]") if False else None
    for (dx, dz) in ((-4, -4), (4, -4), (-4, 4), (4, 4)):
        f(CX + dx, 3, CZ + dz, CX + dx, 4, CZ + dz, BR); s(CX + dx, 5, CZ + dz, "lantern[hanging=false]")
if B:
    for a0 in (0, 270):
        for r10 in range(int(RT * 10 - 20), int(RT * 10 + 25)):
            for off in range(-2, 3):
                x, z = polar(CX, CZ, r10 / 10.0, a0 + off * 3.5)
                if abs(math.hypot(x - CX, z - CZ) - RT) <= 1.8 * K + 0.8: s(x, 0, z, MAGMA); s(x, 1, z, MAGMA)
    for i in (3, 4, 12):
        px, pz = polar(CX, CZ, PR, i * 22.5)
        for dx in range(-1, 2):
            for dz in range(-1, 2):
                f(px + dx, 7, pz + dz, px + dx, top(PR), pz + dz, "air"); s(px + dx, 6, pz + dz, CBR)
        for k in range(4):
            x, z = polar(CX, CZ, PR - 4 - k * 3, i * 22.5 + 4)
            s(x, 2, z, PIL); s(x + 1, 2, z, PIL) if k % 2 else None
        for a in range(-12, 13):
            x, z = polar(CX, CZ, PR, i * 22.5 + a / 2.0)
            if g(x, BEAM, z) != "air": s(x, BEAM, z, "air")
        for (r, d, h) in ((PR - 8, -3, 1), (PR - 9, 0, 2), (PR - 7, 2, 1), (PR - 10, 5, 1), (PR - 6, -6, 1)):
            x, z = polar(CX, CZ, r, i * 22.5 + d)
            f(x, 2, z, x, 1 + h, z, CBR)
    for i in range(0, 16, 2):
        for r10 in range(int(70 * K), int(360 * K), 3):
            x, z = polar(CX, CZ, r10 / 10.0, i * 22.5 + 11.25)
            if g(x, 1, z) in ("smooth_sandstone", "cut_red_sandstone", "sandstone"): s(x, 1, z, CBR)
markers(E, [(polar(CX, CZ, 24 * K, d)[0], 2, polar(CX, CZ, 24 * K, d)[1], c) for d, c in ((22, "white"), (112, "white"), (202, "light_gray"), (292, "light_gray"), (67, "black"), (157, "gray"), (247, "cyan"), (337, "yellow"))])
put_jigsaws(E, jig)
stair_pass(E)
finish(E, OUT); print("saved", OUT)
