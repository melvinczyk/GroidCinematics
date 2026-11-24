"""Skarrn's memory arena (memory/arena/skarrn_lodge), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Burned Lodge. The hunters' round hall, burnt in one night: sixteen charred posts hold what is left of a timber wall on a blackstone
footing, the roof is gone but for two tie beams, one broken, and the antler chandeliers hanging from them. A bench ring in two tiers runs
round the floor; in the north the hunter's seat, a throne of stripped logs with a great pair of antlers, on a two-step dais with mounted
antlers on the wall behind. At the middle the hearth, still burning in a ring of blackstone. Burn-through windows look out on a charred
clearing of dead trunks. The way in is the gate in the south, let down. Open sky; invisible barrier outside the floor and a lid.
Run from GroidWorld/: python tools/hand_builds/memory_burned_lodge.py <blank 61x34x61 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H, arena_kit as K
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
N = 61; C = 30; LID = 30
RI = 22.5; RO = 26.5
DO = "dark_oak_planks"; DL = "dark_oak_log"; SL = "stripped_dark_oak_log"; BB = "polished_blackstone_bricks"; BS = "blackstone"; BONE = "bone_block"
P = dict(wall=DO, pier=SL, base=BB, cap="chiseled_polished_blackstone", light="shroomlight", trim="dark_oak_stairs", slab="dark_oak_slab")
def r(x, z): return math.hypot(x - C, z - C)
def ang(x, z): return math.degrees(math.atan2(z - C, x - C)) % 360
def noise(x, z, a=0.21, b=0.13): return (math.sin(x * a + z * b + 1.7) + math.sin(x * b * 1.9 - z * a * 1.3 + 0.4) + math.sin((x + z) * 0.09 + 2.2)) / 3
def inner(x, z): return r(x, z) <= RI + 0.5
def card(dx, dz): return ("east" if dx > 0 else "west") if abs(dx) >= abs(dz) else ("south" if dz > 0 else "north")
VEC = {"east": (1, 0), "west": (-1, 0), "south": (0, 1), "north": (0, -1)}
OPP = {"east": "west", "west": "east", "south": "north", "north": "south"}
def stair(name, f, half="bottom"): return "%s[facing=%s,half=%s,shape=straight,waterlogged=false]" % (name, f, half)
def log(name, axis): return "%s[axis=%s]" % (name, axis)
def gatehouse(x, z): return 20 <= x <= 40 and z >= 52
SQ = {(x, z) for x in range(21, 40) for z in range(52, 58)}

# --- ground: charred earth in broad patches, then the floor ----------------------------------------------------------------
for x in range(N):
    for z in range(N):
        s(x, 0, z, "dirt")
        s(x, 1, z, BS if noise(x * 0.8, z * 0.8, 0.17, 0.11) > 0.42 else "coarse_dirt")
for x in range(N):
    for z in range(N):
        d = r(x, z)
        if d > RI: continue
        burn = noise(x, z, 0.12, 0.17) > 0.5
        s(x, 1, z, "polished_blackstone" if burn else DO)
        if 9.4 <= d <= 10.4 or 16.0 <= d <= 16.8: s(x, 1, z, BB)             # two rings inlaid in the floor
        if d <= 4.2: s(x, 1, z, BS)
        if d <= 3.2: s(x, 1, z, "coal_block")
# the hearth: a ring of low slabs, the fire in the middle and four small fires on the coal
for x in range(N):
    for z in range(N):
        if 3.2 < r(x, z) <= 4.2: s(x, 2, z, "blackstone_slab[type=bottom,waterlogged=false]")
CAMP = "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]"
s(C, 2, C, CAMP)
for (dx, dz) in ((2, 0), (-2, 0), (0, 2), (0, -2)): s(C + dx, 2, C + dz, CAMP)

# --- the terraces: the bench ring in two tiers, the dais in the north ----------------------------------------------------------
def aisle(x, z): return abs(x - C) <= 6 and z > C
def hgt(x, z):
    d = r(x, z)
    if d > RI: return 1
    dd = math.hypot(x - C, z - 6)
    if dd <= 6.0 and z <= 11: return 3
    if dd <= 8.5 and z <= 13: return 2
    if aisle(x, z): return 1
    if d >= 21.0: return 3
    if d >= 19.5: return 2
    return 1
def climb(x, z):
    """The direction a step at (x, z) ascends: away from the hearth for the bench ring, away from the room for the dais edge."""
    dd = math.hypot(x - C, z - 6)
    if dd <= 8.5 and z <= 13 and z < C - 6: return card(C - x, 6 - z) if dd > 0 else "north"
    return card(x - C, z - C)
H = {}
for x in range(N):
    for z in range(N):
        H[(x, z)] = hgt(x, z)
for (x, z), h in H.items():
    if h == 1: continue
    for yy in range(1, h + 1): s(x, yy, z, DO)
    f = climb(x, z); dx, dz = VEC[f]
    if H.get((x - dx, z - dz), 1) < h:
        s(x, h, z, stair("dark_oak_stairs", f))
    elif h == 3 and not (math.hypot(x - C, z - 6) <= 6.0 and z <= 11):
        s(x, h, z, "dark_oak_slab[type=top,waterlogged=false]" if False else DO)
for x in range(N):
    for z in range(N):
        if math.hypot(x - C, z - 6) <= 6.0 and z <= 11 and r(x, z) <= RI:
            s(x, 3, z, "polished_blackstone" if (abs(x - C) + abs(z - 10)) % 7 != 0 else "stripped_dark_oak_wood")

# --- the wall ring: blackstone footing, charred planks, ragged at the top, burn-through windows ------------------------------
def post_k(a):
    k = round((a - 11.25) / 22.5); return k % 16, ((a - 11.25 - k * 22.5 + 180) % 360) - 180
WIN = (0, 45, 135, 180, 225, 315)                                           # bay centres burnt through
for x in range(N):
    for z in range(N):
        d = r(x, z)
        if d <= RI or d > RO or gatehouse(x, z): continue
        hh = 10 + round(3 * noise(x * 1.3, z * 1.3, 0.31, 0.27))
        a = ang(x, z)
        for y in range(1, hh + 1):
            if y <= 4: st = BB
            elif y == 9: st = log(SL, "z" if abs(x - C) > abs(z - C) else "x")
            else: st = DO
            wa = min(abs(((a - w) + 180) % 360 - 180) for w in WIN)
            if 6 <= y <= 10 and wa <= 4.3 and d <= RO - 0.4: continue         # a window: nothing placed, the barrier fills it
            s(x, y, z, st)
        s(x, hh + 1, z, "dark_oak_slab[type=bottom,waterlogged=false]") if hh < 12 and not any(abs(((a - w) + 180) % 360 - 180) <= 5 for w in WIN) else None
# sixteen posts
POSTS = {}
for k in range(16):
    A = 11.25 + 22.5 * k
    cx, cz = C + 24 * math.cos(math.radians(A)), C + 24 * math.sin(math.radians(A))
    if gatehouse(round(cx), round(cz)) or (z_ := round(cz)) > 50 and abs(round(cx) - C) < 12: continue
    hp = 8 + (k * 7) % 3 if k in (1, 6, 11, 13) else 15 + (k * 5) % 3                  # four snapped short
    cells = []
    for x in range(N):
        for z in range(N):
            d = r(x, z)
            if d < RI - 1.5 or d > RO: continue
            da = ((ang(x, z) - A + 180) % 360) - 180
            if abs(d * math.radians(da)) <= 1.3: cells.append((x, z))
    POSTS[k] = (cells, hp, A)
    for (x, z) in cells:
        for y in range(1, hp + 1):
            s(x, y, z, BB if y <= 3 else log(SL, "y"))
        s(x, hp + 1, z, "dark_oak_stairs[facing=%s,half=bottom,shape=straight,waterlogged=false]" % card(C - x, C - z) if hp < 12 else "dark_oak_slab[type=bottom,waterlogged=false]")
LANT = "lantern[hanging=true,waterlogged=false]"
for k, (cells, hp, A) in POSTS.items():
    if hp < 12: continue
    cs = set(cells); best = None
    for (x, z) in cells:
        for f, (dx, dz) in VEC.items():
            q = (x + dx, z + dz)
            if q in cs or r(*q) >= r(x, z) or (q in H and H[q] > 3): continue
            da = abs(((ang(*q) - A + 180) % 360) - 180) * r(*q)
            if best is None or da < best[0]: best = (da, q)
    if best:
        qx, qz = best[1]
        s(qx, 9, qz, "dark_oak_fence[north=false,south=false,east=false,west=false,waterlogged=false]")
        s(qx, 8, qz, LANT)

# --- the gatehouse (south): a flat-faced block with corner pylons ---------------------------------------------------------------
for (x, z) in SQ | {(x, z) for x in range(20, 41) for z in range(52, 58)}:
    gh = 14 if x <= 33 or x in (39, 40) else 10 + (x * 3 + z) % 3         # the east half of its top burnt down, the corner pylon left standing
    for y in range(1, gh + 1):
        pylon = x in (20, 21, 39, 40)
        s(x, y, z, BB if y <= 4 else (log(SL, "y") if pylon else DO))
    s(x, gh + 1, z, "dark_oak_slab[type=bottom,waterlogged=false]")
K.gate(s, P, C, 2, 52, "north", w=7, h=9)
for z in range(52, 60):
    for x in range(C - 3, C + 4):
        s(x, 1, z, BB)
        if z >= 56:
            for y in range(2, 11): s(x, y, z, "air")
K.portcullis(s, C, 2, 52, "north", w=7, h=9)
for x in (C - 8, C + 8):                                                       # the gate's braziers, on the floor either side
    s(x, 2, 49, BB); s(x, 3, 49, CAMP)

# --- the seat in the north: stripped-log throne, its antlers, the mounted antlers on the wall --------------------------------------
for x in range(C - 2, C + 3):
    for y in range(4, 14 - abs(x - C)): s(x, y, 8, SL if (x, y) != (C, 12) else BONE)
for dx in (-2, 2):
    s(C + dx, 4, 9, DO); s(C + dx, 5, 9, "dark_oak_slab[type=bottom,waterlogged=false]")
s(C, 4, 9, stair("dark_oak_stairs", "north"))
for x in (C - 1, C + 1): s(x, 4, 9, DO); s(x, 5, 9, "red_carpet")
MAIN = [(1, 0), (2, 0), (2, 1), (3, 1), (3, 2), (4, 2), (4, 3), (5, 3), (5, 4), (6, 4), (6, 5), (7, 5), (7, 6)]
TINES = [(3, 3), (3, 4), (3, 5), (4, 4), (4, 5), (5, 5), (5, 6), (5, 7), (5, 8), (6, 6), (6, 7), (7, 7), (7, 8), (7, 9), (7, 10), (7, 6)]
for sg in (-1, 1):
    bx = C + sg * 2
    for (dx, dy) in MAIN + TINES:
        s(bx + sg * dx, 12 + dy - 1, 8, log(BONE, "y"))
        if (dx, dy) in MAIN[:6]: s(bx + sg * dx, 12 + dy - 1, 9, log(BONE, "y"))
# mounted antlers on the north wall (small pairs), skulls on the dais
for ax in (C - 15, C - 10, C + 10, C + 15):
    for sg in (-1, 1):
        for (dx, dy) in ((0, 0), (1, 0), (1, 1), (2, 1), (2, 2), (2, 3), (3, 2)): s(ax + sg * dx, 8 + dy, 7, log(BONE, "y"))
    s(ax, 8, 7, "skeleton_skull[rotation=8,powered=false]" if False else BONE)
# braziers flanking the dais
for x in (C - 9, C + 9):
    s(x, 2, 15, BB); s(x, 3, 15, "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")

# --- tie beams with antler chandeliers; one beam broken -----------------------------------------------------------------------------
def beam(zb, x0, x1):
    for x in range(x0, x1 + 1):
        for z in (zb, zb + 1):
            for y in (14, 15): s(x, y, z, log(DL, "x"))
def seat(zb, side):
    """The wall under a beam's end rises to it so the beam rests on something."""
    for z in (zb - 1, zb, zb + 1, zb + 2):
        for x in range(N):
            d = r(x, z)
            if RI < d <= RO and (x < C if side < 0 else x > C):
                for y in range(1, 14): s(x, y, z, BB if y <= 4 else DO)
for (zb, a, b, sa, sb) in ((22, C - 24, C + 3, -1, 0), (22, C + 12, C + 24, 0, 1), (40, C - 6, C + 24, 0, 1)):
    seat(zb, sa) if sa else None; seat(zb, sb) if sb else None
    beam(zb, a, b)
CH = "chain[axis=y,waterlogged=false]"
for (cx, zb) in ((C - 8, 22), (C + 17, 22), (C + 6, 40), (C + 16, 40)):
    for y in (11, 12, 13): s(cx, y, zb, CH)
    s(cx, 10, zb, log(DL, "y")); s(cx, 9, zb, LANT)
    for (dx, dz) in ((1, 0), (2, 0), (-1, 0), (-2, 0), (0, 1), (0, 2), (0, -1), (0, -2)):
        s(cx + dx, 10, zb + dz, log(BONE, "x" if dx else "z"))
    for (dx, dz) in ((2, 0), (-2, 0), (0, 2), (0, -2)):
        s(cx + dx, 11, zb + dz, BONE); s(cx + dx, 12, zb + dz, "candle[candles=3,lit=true,waterlogged=false]")

# --- fallen roof beams for cover and the hunters' leavings ---------------------------------------------------------------------------
for (x0, x1, z0) in ((12, 20, 26), (40, 47, 36), (18, 25, 43)):
    for x in range(x0, x1 + 1):
        s(x, 2, z0, log(DL, "x"))
        if x0 + 2 <= x <= x1 - 2: s(x, 3, z0, log(DL, "x"))
for (x, z, rot) in ((C - 14, C - 14, 4), (C + 13, C + 12, 12), (C - 17, C + 4, 8), (C + 18, C - 7, 0)):
    t = H.get((x, z), 1)
    if t >= 2: s(x, t + 1, z, "skeleton_skull[rotation=%d,powered=false]" % rot)

# --- the clearing outside: dead trunks, stumps ----------------------------------------------------------------------------------------
TRUNK = ((4, 6, 9), (10, 3, 6), (54, 6, 8), (57, 20, 5), (3, 24, 7), (4, 38, 10), (57, 36, 6), (7, 54, 7), (53, 55, 9), (46, 3, 5), (16, 56, 4), (44, 57, 5))
for (x, z, h) in TRUNK:
    if r(x, z) <= RO + 1.5: continue
    for y in range(2, 2 + h): s(x, y, z, log(DL, "y"))
    if h >= 6:
        s(x + 1, 2 + h - 3, z, log(DL, "x")); s(x + 2, 2 + h - 3, z, log(DL, "x")); s(x + 2, 2 + h - 2, z, log(DL, "y"))
        s(x, 2 + h - 5, z + 1, log(DL, "z"))
    s(x, 1, z, "podzol") if False else None

K.joins(E)
K.contain(E, inner, LID)
E.save(sys.argv[2])
print("saved", sys.argv[2])
