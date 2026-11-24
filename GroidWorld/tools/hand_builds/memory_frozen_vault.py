"""The Ice Sentinel's memory arena (ember/ice_sentinel_arena), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Sentinel's Vault. A round vault of polished deepslate the cold has been filling for an age: eight columns with sea lanterns set
in them hold a drum wall that leans in to a round opening on the sky. At the middle the Sentinel's dais (flat, eight across, a star of blue
ice inlaid, four soul fires on it) and round it a ring of blue ice (slippery) and then packed ice in broad patches. Five frozen falls run
down the wall into low mounds of blue ice, spires of ice stand on the ring's edge, snow lies on the rim. The way in is a gate in the south,
let down. Night sky (it is a night arena: the lanterns and fires are the light); invisible barrier outside the floor and a lid.
Run from GroidWorld/: python tools/hand_builds/memory_frozen_vault.py <blank 63x39x63 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H, arena_kit as K
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
N = 63; C = 31; LID = 36
RI = 24.5; SH = 4.0; DR = 8.4
PD = "polished_deepslate"; DT = "deepslate_tiles"; DB = "deepslate_bricks"; BI = "blue_ice"; PI = "packed_ice"
P = dict(wall=DB, pier=PD, base="polished_deepslate", cap="chiseled_deepslate", light="sea_lantern", trim="deepslate_brick_stairs", slab="deepslate_brick_slab")
def r(x, z): return math.hypot(x - C, z - C)
def ang(x, z): return math.degrees(math.atan2(z - C, x - C)) % 360
def da(x, z, A): return ((ang(x, z) - A + 180) % 360) - 180
def noise(x, z, a=0.2, b=0.13): return (math.sin(x * a + z * b + 1.3) + math.sin(x * b * 1.8 - z * a * 1.1 + 0.7) + math.sin((x + z) * 0.09 + 2.4)) / 3
def inner(x, z): return r(x, z) <= RI + 0.5
def card(dx, dz): return ("east" if dx > 0 else "west") if abs(dx) >= abs(dz) else ("south" if dz > 0 else "north")
def stair(name, f, half="bottom"): return "%s[facing=%s,half=%s,shape=straight,waterlogged=false]" % (name, f, half)
def Rin(y): return RI - max(0, y - 18) * 0.45
TOP = 27

# --- floor: tiles with broad packed-ice patches, a slippery ring of blue ice, the dais --------------------------------------------------------
for x in range(N):
    for z in range(N):
        d = r(x, z)
        s(x, 0, z, "deepslate"); s(x, 1, z, DT if d > RI else DT)
        if d > RI: continue
        st = DT
        if noise(x, z, 0.15, 0.2) > 0.42: st = PI
        if 11.0 <= d <= 13.4: st = BI                                  # the slippery ring round the dais
        if 20.4 <= d <= 21.2: st = PD                                   # an inlaid band at the columns' feet
        s(x, 1, z, st)
        if d <= DR:
            s(x, 2, z, PD)
            s(x, 1, z, DT)
        if d <= DR and 3.0 <= d <= 4.0: s(x, 2, z, BI)
        if d <= DR and (abs(x - C) <= 0 or abs(z - C) <= 0 or abs((x - C) - (z - C)) <= 0 or abs((x - C) + (z - C)) <= 0) and d <= 7.4: s(x, 2, z, BI)   # the star's spokes
        if d <= 1.2: s(x, 2, z, "sea_lantern")
for x in range(N):                                                          # the dais edge: stairs rising toward the middle
    for z in range(N):
        d = r(x, z)
        if DR - 1.0 < d <= DR:
            s(x, 2, z, stair("polished_deepslate_stairs", card(C - x, C - z)))
for (dx, dz) in ((4, 4), (-4, 4), (4, -4), (-4, -4)):                         # four soul fires on the dais
    s(C + dx, 3, C + dz, "soul_campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]"); s(C + dx, 2, C + dz, DB)

# --- the drum wall, leaning in at the top, snow on the rim ---------------------------------------------------------------------------------------
for x in range(N):
    for z in range(N):
        d = r(x, z)
        for y in range(2, TOP + 1):
            ri = Rin(y)
            if ri < d <= ri + SH:
                s(x, y, z, DB if y > 4 else PD)
        ri = Rin(TOP)
        if ri < d <= ri + SH and noise(x, z, 0.5, 0.4) > -0.2: s(x, TOP + 1, z, "snow[layers=%d]" % (2 + (x + z) % 3))
for A in (20, 100, 165, 225, 300):                                           # five frozen falls and the mounds at their feet
    for y in range(2, 26):
        ri = Rin(y)
        for x in range(N):
            for z in range(N):
                d = r(x, z)
                if ri < d <= ri + 1.0 and abs(d * math.radians(da(x, z, A))) <= 1.6 - (0.5 if y > 20 else 0): s(x, y, z, BI if y % 5 else PI)
    for x in range(N):
        for z in range(N):
            d = r(x, z)
            if RI - 3.5 < d <= RI and abs(d * math.radians(da(x, z, A))) <= 3.2 - (RI - d) * 0.5:
                for y in range(2, 2 + max(1, 3 - int((RI - d) // 1.5))): s(x, y, z, BI)

# --- eight columns on the wall's foot with lanterns set in them ----------------------------------------------------------------------------------
for k in range(8):
    A = 22.5 + 45 * k
    cx, cz = round(C + 21.8 * math.cos(math.radians(A))), round(C + 21.8 * math.sin(math.radians(A)))
    for dx in (-1, 0, 1):
        for dz in (-1, 0, 1):
            s(cx + dx, 2, cz + dz, PD)
            for y in range(3, 21): s(cx + dx, y, cz + dz, DB if abs(dx) + abs(dz) < 2 else PD)
            s(cx + dx, 21, cz + dz, "chiseled_deepslate")
    for y in (8, 13): s(round(C + 20.9 * math.cos(math.radians(A))), y, round(C + 20.9 * math.sin(math.radians(A))), "sea_lantern")
    for y in (6, 7): s(cx, y, cz, BI) if False else None

# --- spires of blue ice on the ring's edge ---------------------------------------------------------------------------------------------------------
for (A, d, h) in ((60, 14.4, 5), (135, 14.6, 4), (200, 14.2, 6), (255, 14.5, 4), (335, 14.4, 5), (30, 18.5, 3), (280, 18.8, 3)):
    cx, cz = round(C + d * math.cos(math.radians(A))), round(C + d * math.sin(math.radians(A)))
    for y in range(2, 2 + h):
        w = 1 if y < 2 + h - 2 else 0
        for dx in range(-w, w + 1):
            for dz in range(-w, w + 1):
                if abs(dx) + abs(dz) <= w: s(cx + dx, y, cz + dz, BI)

# --- the gate (south) ---------------------------------------------------------------------------------------------------------------------------------
K.gate(s, P, C, 2, 56, "north", w=7, h=9)
for z in range(56, 61):
    for x in range(C - 3, C + 4):
        s(x, 1, z, PD)
        if z >= 59:
            for y in range(2, 11): s(x, y, z, "air")
K.portcullis(s, C, 2, 56, "north", w=7, h=9)

K.joins(E)
K.contain(E, inner, LID)
E.save(sys.argv[2])
print("saved", sys.argv[2])
