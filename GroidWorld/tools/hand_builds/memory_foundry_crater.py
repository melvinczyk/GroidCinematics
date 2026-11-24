"""The Ember Heart's memory arena (memory/arena/foundry_caldera), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Foundry Crater. A volcano's crater that was used as a forge: a round island of polished blackstone in the middle, where the
Heart sits, circled by a moat of lava, with four bridges of blackstone brick crossing it. Outside the moat a ring of smooth basalt, then
two tiers of seating cut into the crater wall for whoever watched the casting; four chimney stacks with magma bands and fires on top
stand on the ring as the only cover, and cooled lava falls run down the wall. The way in is a gate in the crater wall in the south, let
down. Open sky; invisible barrier outside the floor and a lid (arena_kit.contain).
Run from GroidWorld/: python tools/hand_builds/memory_foundry_crater.py <blank 63x42x63 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H, arena_kit as K
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
N = 63; C = 31; LID = 36
RIM = 24.5; WALL_OUT = 29.5; RING = 15.0; ISL = 9.4
SB = "smooth_basalt"; BS = "blackstone"; PB = "polished_blackstone"; BB = "polished_blackstone_bricks"; MG = "magma_block"; OB = "obsidian"
P = dict(wall=BS, pier=PB, base=BB, cap="chiseled_polished_blackstone", light="shroomlight", trim="blackstone_stairs", slab="blackstone_slab")
def r(x, z): return math.hypot(x - C, z - C)
def ang(x, z): return math.degrees(math.atan2(z - C, x - C)) % 360
def noise(x, z, a=0.2, b=0.13): return (math.sin(x * a + z * b + 1.3) + math.sin(x * b * 1.8 - z * a * 1.1 + 0.7) + math.sin((x + z) * 0.09 + 2.4)) / 3
def inner(x, z): return r(x, z) <= RIM + 0.5
def card(dx, dz): return ("east" if dx > 0 else "west") if abs(dx) >= abs(dz) else ("south" if dz > 0 else "north")
VEC = {"east": (1, 0), "west": (-1, 0), "south": (0, 1), "north": (0, -1)}
def stair(name, f, half="bottom"): return "%s[facing=%s,half=%s,shape=straight,waterlogged=false]" % (name, f, half)
def bridge(x, z): return (abs(x - C) <= 2 or abs(z - C) <= 2) and r(x, z) <= RING + 0.5
def aisle(x, z): return abs(x - C) <= 3 and z > C

# --- ground, then the heights: island 3, moat, ring 2, seating tiers 3 and 4 --------------------------------------------------------------
def top(x, z):
    d = r(x, z)
    if d <= ISL: return 3
    if d <= RING: return 2 if bridge(x, z) else 1                        # 1 = the lava's floor; the bridge deck is y 2
    if d <= RIM:
        if aisle(x, z): return 2
        if d >= 22.4: return 4
        if d >= 20.2: return 3
        return 2
    return 2
for x in range(N):
    for z in range(N):
        d = r(x, z)
        s(x, 0, z, OB if ISL < d <= RING else BS)
        t = top(x, z)
        for y in range(1, t): s(x, y, z, BS)
        if d <= RIM or True:
            if ISL < d <= RING and not bridge(x, z):
                s(x, 1, z, "lava")                                         # the moat
            else:
                s(x, t, z, SB)
# inlays: the island's disc and ring, the moat's lip, the bridges' decks
for x in range(N):
    for z in range(N):
        d = r(x, z)
        if d <= 5.2: s(x, 3, z, PB)
        if 6.3 <= d <= 7.2: s(x, 3, z, OB)
        if 8.4 <= d <= ISL: s(x, 3, z, BB)
        if RING - 0.8 < d <= RING and not bridge(x, z): s(x, 2, z, BB)
        if bridge(x, z) and ISL < d <= RING: s(x, 2, z, BB if (abs(x - C) == 2 or abs(z - C) == 2) else PB)
        if RING < d <= 20.0 and noise(x, z, 0.14, 0.17) > 0.5: s(x, 2, z, BS)           # broad patches of blackstone on the ring
# the island's edge steps down to the bridges
for x in range(N):
    for z in range(N):
        d = r(x, z)
        if ISL - 1.0 < d <= ISL and bridge(x, z):
            f = card(C - x, C - z)
            s(x, 3, z, stair("polished_blackstone_stairs", f))
# the seating: stairs on every tier front
for x in range(N):
    for z in range(N):
        d = r(x, z)
        if d <= RING or d > RIM: continue
        t = top(x, z)
        if t <= 2: continue
        f = card(x - C, z - C); dx, dz = VEC[f]
        if top(x - dx, z - dz) < t and not aisle(x, z): s(x, t, z, stair("blackstone_stairs", f))

# --- the crater wall: ragged, with cooled lava falls ---------------------------------------------------------------------------------------
FALLS = (20, 160, 200, 270, 340)
for x in range(N):
    for z in range(N):
        d = r(x, z)
        if d <= RIM or d > WALL_OUT: continue
        hh = 9 + round(5 * noise(x * 1.2, z * 1.2, 0.3, 0.25)) + round((WALL_OUT - d) * 0.35)
        a = ang(x, z)
        fall = any(abs(((a - A) + 180) % 360 - 180) * math.radians(1) * d <= 1.6 for A in FALLS)
        for y in range(3, hh + 1):
            st = BS
            if y in (7, 8) and noise(x, z, 0.5, 0.4) > 0.1: st = PB
            if fall and d < RIM + 3.2 and y >= 5: st = MG
            s(x, y, z, st)
        s(x, hh + 1, z, "blackstone_slab[type=bottom,waterlogged=false]")

# --- the four stacks: a footing, a tapering shaft with a magma band, a fire on top ----------------------------------------------------------
for A in (45, 135, 225, 315):
    cx = round(C + 17.8 * math.cos(math.radians(A))); cz = round(C + 17.8 * math.sin(math.radians(A)))
    for dx in range(-2, 3):
        for dz in range(-2, 3):
            if max(abs(dx), abs(dz)) == 2 and abs(dx) + abs(dz) == 4: continue
            s(cx + dx, 3, cz + dz, BB); s(cx + dx, 4, cz + dz, BB if max(abs(dx), abs(dz)) == 2 else BS)
    for y in range(5, 15):
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1):
                s(cx + dx, y, cz + dz, MG if y == 9 and (dx, dz) != (0, 0) else PB if y < 13 else BB)
    for dx in (-1, 0, 1):
        for dz in (-1, 0, 1): s(cx + dx, 15, cz + dz, "blackstone_slab[type=bottom,waterlogged=false]" if (dx, dz) != (0, 0) else BS)
    s(cx, 16, cz, "campfire[facing=north,lit=true,signal_fire=true,waterlogged=false]")

# --- anvils on the island's rim: the forge's last tools; braziers at the bridge heads ----------------------------------------------------------
for (dx, dz, f) in ((6, 6, "north"), (-6, -6, "south")):
    s(C + dx, 4, C + dz, "anvil[facing=%s]" % f)
for (dx, dz) in ((4, 4), (-4, 4), (4, -4), (-4, -4)):
    s(C + dx, 4, C + dz, "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")

# --- the gate (south) ---------------------------------------------------------------------------------------------------------------------
K.gate(s, P, C, 3, 56, "north", w=7, h=9)
for z in range(56, 62):
    for x in range(C - 3, C + 4):
        s(x, 2, z, BB)
        if z >= 60:
            for y in range(3, 12): s(x, y, z, "air")
K.portcullis(s, C, 3, 56, "north", w=7, h=9)
for x in (C - 6, C + 6):
    s(x, 3, 52, BB); s(x, 4, 52, "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")

K.joins(E)
K.contain(E, inner, LID)
E.save(sys.argv[2])
print("saved", sys.argv[2])
