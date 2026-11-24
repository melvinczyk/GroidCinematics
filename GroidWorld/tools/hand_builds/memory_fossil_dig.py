"""The Dead Horn's memory arena (memory/arena/fossil_quarry), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Fossil Dig. An abandoned excavation in a badlands basin, dug round something too big to carry away. A long oval floor of packed mud
with two low benches round it, inside walls of banded terracotta strata (a seam of bone in them, a few ribs still embedded). At the north
end the dig's find: the horned skull, jaw open, its eye sockets glowing; the tar pit it sank into lies in front of it, two steps down.
A cage of colossal ribs arches over the floor south of the boss's spot (the charge runs under it), three half-buried ones further south,
the diggers' scaffolds (ladders, lanterns) against the long walls, crates and lantern posts on the benches. The way in is a gate in the
south, let down. Open sky; invisible barrier outside the floor and a lid (arena_kit.contain).
Run from GroidWorld/: python tools/hand_builds/memory_fossil_dig.py <blank 64x34x100 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H, arena_kit as K
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
NX, NZ = 64, 100; CX, CZ = 32, 50; LID = 30
A, B = 22.0, 38.0                                  # the floor's semi-axes
FL = 3                                             # the floor's top block
BONE = "bone_block"; PM = "packed_mud"; CD = "coarse_dirt"
P = dict(wall="orange_terracotta", pier="terracotta", base="brown_terracotta", cap="bone_block", light="shroomlight", trim="red_sandstone_stairs", slab="red_sandstone_slab")
def e(x, z): return math.hypot((x - CX) / A, (z - CZ) / B)
def noise(x, z, a=0.2, b=0.13): return (math.sin(x * a + z * b + 0.6) + math.sin(x * b * 1.8 - z * a * 1.1 + 1.9) + math.sin((x + z) * 0.08 + 2.3)) / 3
def inner(x, z): return e(x, z) <= 1.13
def aisle(x, z): return abs(x - CX) <= 4 and z > CZ
def stair(name, f, half="bottom"): return "%s[facing=%s,half=%s,shape=straight,waterlogged=false]" % (name, f, half)
def slab(name, t="bottom"): return "%s[type=%s,waterlogged=false]" % (name, t)
def log(name, axis): return "%s[axis=%s]" % (name, axis)
STRATA = (("red_terracotta", 3), ("orange_terracotta", 2), ("terracotta", 2), ("white_terracotta", 2), ("bone_block", 1), ("brown_terracotta", 3),
          ("yellow_terracotta", 1), ("terracotta", 2), ("red_terracotta", 2))
SEQ = [n for (n, k) in STRATA for _ in range(k)]
def stratum(x, y, z): return SEQ[(y + int(x * 0.11 + z * 0.05) + 40) % len(SEQ)]
PIT = (32, 30, 10.0, 8.0)                          # the tar pit: centre x, z, semi-axes
def pit_e(x, z): return math.hypot((x - PIT[0]) / PIT[2], (z - PIT[1]) / PIT[3])

# --- terrain: floor, benches, wall, outside ground ----------------------------------------------------------------------------------------
for x in range(NX):
    for z in range(NZ):
        ee = e(x, z)
        s(x, 0, z, "terracotta")
        if ee <= 1.0:
            for y in range(1, FL): s(x, y, z, "terracotta")
            n = noise(x, z, 0.12, 0.09)
            s(x, FL, z, CD if n > 0.3 else PM)                           # packed mud, broad patches of coarse dirt
            pe = pit_e(x, z)
            if pe <= 1.0:
                lvl = 1 if pe <= 0.6 else 2
                for y in range(lvl, FL + 1): s(x, y, z, "air")
                s(x, lvl, z, "black_concrete")                           # the tar
        elif ee <= 1.13:
            top = FL + 1 if (ee <= 1.06 or aisle(x, z)) else FL + 2
            if aisle(x, z): top = FL
            for y in range(1, top): s(x, y, z, "terracotta")
            s(x, top, z, PM if top == FL + 1 else CD)
        elif ee <= 1.27:
            hh = 17 + round(3 * noise(x * 1.3, z * 1.3, 0.35, 0.3))
            for y in range(1, hh + 1): s(x, y, z, stratum(x, y, z))
            s(x, hh + 1, z, slab("red_sandstone_slab"))
        else:
            gh = 3 + round(2.5 * noise(x, z, 0.17, 0.11)) + max(0, round((1.45 - ee) * 6))
            for y in range(1, gh + 1): s(x, y, z, stratum(x, y, z) if y > gh - 1 else "terracotta")

# --- the skull at the north end: cranium in the wall, jaw open on the floor, glowing sockets, horns -------------------------------------------
SX, SZ = 32, 10
for x in range(SX - 8, SX + 9):
    for y in range(FL + 1, FL + 13):
        for z in range(SZ - 6, SZ + 8):
            d = math.sqrt(((x - SX) / 7.6) ** 2 + ((y - (FL + 6)) / 6.2) ** 2 + ((z - SZ) / 7.4) ** 2)
            if d <= 1.0: s(x, y, z, BONE)
for sg in (-1, 1):                                                              # eye sockets, each with a fire deep inside
    for dx in (3, 4, 5):
        for y in (FL + 6, FL + 7, FL + 8):
            for z in (SZ + 4, SZ + 5, SZ + 6): s(SX + sg * dx, y, z, "air")
    s(SX + sg * 4, FL + 7, SZ + 3, "shroomlight")
for x in range(SX - 2, SX + 3):                                                 # the nose cavity
    for y in (FL + 4, FL + 5):
        for z in (SZ + 5, SZ + 6, SZ + 7): s(x, y, z, "air")
for x in range(SX - 6, SX + 7):                                                 # upper teeth and the open lower jaw
    if x % 2 == 0:
        for y in (FL + 2, FL + 3): s(x, y, SZ + 7, BONE) if g(x, FL + 4, SZ + 6) == "bone_block" else None
for x in range(SX - 6, SX + 7):
    for z in range(SZ + 3, SZ + 13):
        w = 6 - (z - SZ - 3) * 0.28
        if abs(x - SX) <= w and abs(x - SX) >= w - 1.4:
            s(x, FL + 1, z, BONE)
            if x % 2 == 0 and z > SZ + 7: s(x, FL + 2, z, BONE)
for x in range(SX - 5, SX + 6): s(x, FL + 1, SZ + 12, BONE)
HORN = [(7, 11), (8, 12), (9, 13), (10, 14), (10, 15), (11, 16), (11, 17), (11, 18), (12, 19), (12, 20), (12, 21), (11, 22)]
for sg in (-1, 1):
    for (dx, dy) in HORN:
        for z in (SZ - 1, SZ, SZ + 1): s(SX + sg * dx, FL + dy - 3, z, BONE)
        s(SX + sg * (dx - 1), FL + dy - 3, SZ, BONE)

# --- the cage of ribs south of the boss's spot, three half-buried ribs further south, ribs standing out of the east wall ----------------------
def rib(z0, h, depth=2, spine=False, a=20.5):
    last = None
    for t in range(0, 181):
        x = CX + a * math.cos(math.radians(t)); y = FL + h * math.sin(math.radians(t)) ** 0.85
        p = (round(x), round(y))
        if p == last: continue
        last = p
        for k in range(depth):
            s(p[0], p[1], z0 + k, BONE)
            s(p[0] + (1 if x > CX else -1), p[1], z0 + k, BONE) if p[1] > FL + 2 and abs(x - CX) > 2 else s(p[0], p[1] + 1, z0 + k, BONE)
for z0 in (56, 60, 64): rib(z0, 14)
for z in range(56, 66): s(CX, FL + 15, z, BONE); s(CX, FL + 14, z, BONE) if z % 2 == 0 else None
for z0 in (80, 83, 86): rib(z0, 6, a=17.0)
for (z0, hh) in ((38, 9), (42, 10)):                                          # ribs embedded in the west wall: half arches curling out of the strata
    last = None
    for t in range(0, 91):
        p = (round(CX - A - 2 + 5 * math.sin(math.radians(t))), round(FL + hh * math.sin(math.radians(t)) ** 0.9))
        if p == last: continue
        if last is not None and last[0] != p[0] and last[1] != p[1]: s(p[0], last[1], z0, BONE); s(p[0], last[1], z0 + 1, BONE)   # face-joined steps
        last = p
        s(p[0], p[1], z0, BONE); s(p[0], p[1], z0 + 1, BONE)

# --- scaffolds, benches' lanterns and crates --------------------------------------------------------------------------------------------------
def scaffold(x0, z0, face):
    cx, cz = x0 + 1, z0 + 1
    top = FL + 11
    for (px, pz) in ((x0, z0), (x0 + 2, z0), (x0, z0 + 2), (x0 + 2, z0 + 2)):
        for y in range(FL + 1, top + 1): s(px, y, pz, log("oak_log", "y"))
        s(px, top + 1, pz, "lantern[hanging=false,waterlogged=false]") if (px, pz) in ((x0, z0), (x0 + 2, z0 + 2)) else None
    for y in range(FL + 1, top + 1): s(cx, y, cz, "oak_planks")
    fx, fz = {"north": (0, -1), "south": (0, 1), "east": (1, 0), "west": (-1, 0)}[face]
    for y in (FL + 4, FL + 8):
        for dx in range(3):
            for dz in range(3):
                if (x0 + dx, z0 + dz) != (cx + fx, cz + fz): s(x0 + dx, y, z0 + dz, "oak_planks")
    for y in range(FL + 1, top + 1): s(cx + fx, y, cz + fz, "ladder[facing=%s,waterlogged=false]" % face)
scaffold(50, 36, "west"); scaffold(50, 70, "west"); scaffold(11, 52, "east"); scaffold(11, 24, "east")
for (x, z) in ((20, 16), (44, 16), (14, 40), (50, 56), (13, 76), (49, 84)):
    if e(x, z) > 1.0 and e(x, z) <= 1.12 and g(x, FL + 2, z) != "air" or e(x, z) <= 1.0:
        top = FL + 2 if 1.06 < e(x, z) <= 1.13 else (FL + 1 if e(x, z) > 1.0 else FL)
        for y in (1, 2, 3): s(x, top + y, z, "oak_fence[north=false,south=false,east=false,west=false,waterlogged=false]") if y < 3 else s(x, top + y, z, "lantern[hanging=false,waterlogged=false]")
for (x, z, kind) in ((24, 70, "barrel[facing=up,open=false]"), (40, 78, "barrel[facing=up,open=false]"), (16, 60, "barrel[facing=up,open=false]")):
    s(x, FL + 1, z, kind)

# --- the gate (south) --------------------------------------------------------------------------------------------------------------------------
gz = None
for z in range(NZ - 1, CZ, -1):
    if g(CX, 8, z) in ("air",) or (CX, 8, z) not in R.b: continue
    gz = z; break
GZ = int(CZ + B * 1.13) + 1
K.gate(s, P, CX, FL + 1, GZ, "north", w=7, h=9)
for z in range(GZ - 1, GZ + 6):
    for x in range(CX - 3, CX + 4):
        s(x, FL, z, PM)
        if z >= GZ + 4:
            for y in range(FL + 1, FL + 10): s(x, y, z, "air")
K.portcullis(s, CX, FL + 1, GZ, "north", w=7, h=9)

K.joins(E)
K.contain(E, inner, LID)
E.save(sys.argv[2])
print("saved", sys.argv[2], "gate z", GZ)
