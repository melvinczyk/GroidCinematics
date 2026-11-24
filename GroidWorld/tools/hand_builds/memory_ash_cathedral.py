"""The Fire Gargoyle's memory arena (ember/fire_gargoyle_arena), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Ash Cathedral. A cross-shaped cathedral of blackstone and deepslate with its roof burnt away, tall enough for a flyer: a long
nave with a row of pillars each side (a small gargoyle perched on every capital), lava running in a channel along each aisle, a transept
across it where the boss waits at the crossing, a lava pool at the end of each arm, and in the north the chancel up three steps with
the great gargoyle crouched on its plinth, wings spread, eyes of shroomlight. Tall slit windows glow orange along the nave walls. The way
in is a gate in the south, let down. Open sky; invisible barrier outside the floor and a lid (arena_kit.contain).
Run from GroidWorld/: python tools/hand_builds/memory_ash_cathedral.py <blank 99x33x101 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H, arena_kit as K
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
NX, NZ = 99, 101; C = 50; LID = 31
NAVE = (36, 64, 10, 91); ARMS = (12, 88, 40, 62)                # inner rectangles: x0, x1, z0, z1
BB = "polished_blackstone_bricks"; PB = "polished_blackstone"; BS = "blackstone"; DB = "deepslate_bricks"; DT = "deepslate_tiles"; NB = "nether_bricks"
P = dict(wall=DB, pier=PB, base=BB, cap="chiseled_polished_blackstone", light="shroomlight", trim="blackstone_stairs", slab="blackstone_slab")
def inrect(x, z, r): return r[0] <= x <= r[1] and r[2] <= z <= r[3]
def inner(x, z): return inrect(x, z, NAVE) or inrect(x, z, ARMS)
def rdist(x, z, r): return max(r[0] - x, 0, x - r[1], r[2] - z, 0, z - r[3])
def wall_cell(x, z): return not inner(x, z) and min(rdist(x, z, NAVE), rdist(x, z, ARMS)) <= 3
def noise(x, z, a=0.2, b=0.13): return (math.sin(x * a + z * b + 0.9) + math.sin(x * b * 1.8 - z * a * 1.1 + 1.6) + math.sin((x + z) * 0.08 + 2.2)) / 3
def stair(name, f, half="bottom"): return "%s[facing=%s,half=%s,shape=straight,waterlogged=false]" % (name, f, half)
def slab(name, t="bottom"): return "%s[type=%s,waterlogged=false]" % (name, t)
CAMP = "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]"
def lava(x, z): return (x in (37, 38, 62, 63) and (z <= 38 and z >= 12 or z >= 66 and z <= 89)) or (13 <= x <= 19 and 45 <= z <= 57) or (81 <= x <= 87 and 45 <= z <= 57)

# --- ground, floor, lava channels with curbs ----------------------------------------------------------------------------------------------------
for x in range(NX):
    for z in range(NZ):
        s(x, 0, z, BS); s(x, 1, z, BS if not inner(x, z) else DT)
for x in range(NX):
    for z in range(NZ):
        if not inner(x, z): continue
        st = DT
        n = noise(x, z, 0.13, 0.17)
        if n > 0.45: st = BB                                                            # broad patches of polished blackstone brick
        if abs(x - C) <= 2 and not (40 <= z <= 62): st = PB                               # the processional way
        s(x, 1, z, st)
for x in range(NX):
    for z in range(NZ):
        if lava(x, z):
            s(x, 1, z, "lava"); s(x, 0, z, "obsidian")
for x in range(NX):
    for z in range(NZ):
        if inner(x, z) and not lava(x, z) and any(lava(x + dx, z + dz) for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))): s(x, 1, z, "obsidian")
# the crossing: a round inlay under the boss
for x in range(NX):
    for z in range(NZ):
        d = math.hypot(x - C, z - 51)
        if d <= 9.5 and inner(x, z):
            s(x, 1, z, PB if d > 3 else NB)
            if 7.6 <= d <= 8.6 or 4.4 <= d <= 5.0: s(x, 1, z, "gilded_blackstone")

# --- walls: footing, deepslate brick, ragged top, orange slit windows -----------------------------------------------------------------------------------
for x in range(NX):
    for z in range(NZ):
        if not wall_cell(x, z): continue
        hh = 22 + round(3 * noise(x * 1.3, z * 1.3, 0.3, 0.25)) + (4 if z < 12 else 0)
        for y in range(2, hh + 1): s(x, y, z, BB if y <= 4 else DB)
        s(x, hh + 1, z, slab("deepslate_brick_slab"))
for x in range(NX):                                                                     # tall slit windows in the nave's long walls
    for z in range(NZ):
        if not wall_cell(x, z): continue
        if x in (34, 35, 36 - 1, 65, 66, 67 - 1) and False: pass
for z in (14, 22, 30, 68, 76, 84):
    for (xi, xm) in ((35, 34), (65, 66)):
        for y in range(8, 18):
            for dz in (-1, 0, 1):
                s(xi, y, z + dz, "orange_stained_glass"); s(xm, y, z + dz, "shroomlight")
        for dz in (-1, 0, 1): s(xi, 18, z + dz, "air")
# pillars with a small gargoyle on every capital
for z in (14, 24, 34, 68, 76, 84):
    for x in (40, 60):
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1):
                s(x + dx, 2, z + dz, PB)
                for y in range(3, 20): s(x + dx, y, z + dz, DB if abs(dx) + abs(dz) < 2 else PB)
        for dx in range(-2, 3):
            for dz in range(-2, 3): s(x + dx, 20, z + dz, BB if max(abs(dx), abs(dz)) < 2 else slab("polished_blackstone_brick_slab"))
        face = "east" if x == 40 else "west"
        s(x, 21, z, PB); s(x, 22, z, PB)
        fx = 1 if x == 40 else -1
        s(x + fx, 21, z, stair("polished_blackstone_stairs", face)); s(x + fx, 22, z, "shroomlight")
        for sg in (-1, 1): s(x, 22, z + sg, stair("polished_blackstone_stairs", "north" if sg < 0 else "south", "bottom"))
for x in (40, 60):                                                                    # a beam across each pair of nave pillars north and south of the crossing
    for (z0, z1) in ((14, 24), (24, 34), (68, 76), (76, 84)):
        for z in range(z0 + 2, z1 - 1): s(x, 20, z, BB)

# --- the chancel: three steps, the great gargoyle on its plinth, braziers ------------------------------------------------------------------------------
for k in range(3):
    for x in range(40 + k, 60 - k + 1):
        for z in range(10, 22 - k):
            y = 2 + k
            for yy in range(2, y): s(x, yy, z, BB)
            if z == 21 - k: st = stair("polished_blackstone_brick_stairs", "north")
            elif x == 40 + k: st = stair("polished_blackstone_brick_stairs", "east")
            elif x == 59 - k + 1 - 0 and x == 60 - k: st = stair("polished_blackstone_brick_stairs", "west")
            else: st = PB
            if z == 21 - k and x in (40 + k, 60 - k): st = PB
            s(x, y, z, st)
GX, GZ = C, 14
for x in range(GX - 3, GX + 4):                                                        # plinth
    for z in range(GZ - 2, GZ + 3):
        s(x, 5, z, BB); s(x, 6, z, BB)
for x in range(GX - 2, GX + 3):                                                        # body: crouched, haunches, chest
    for z in range(GZ - 1, GZ + 2):
        for y in range(7, 10): s(x, y, z, PB)
for x in range(GX - 1, GX + 2):
    for z in range(GZ + 1, GZ + 3): s(x, 7, z, PB); s(x, 8, z, PB)                      # forelegs and claws toward the room
    for y in range(10, 14): s(x, y, GZ, PB)                                             # neck
    for y in range(13, 16):
        for z in range(GZ, GZ + 3): s(x, y, z, PB if (x, y, z) != (GX, 14, GZ + 2) else "chiseled_polished_blackstone")
s(GX - 1, 14, GZ + 3, "shroomlight"); s(GX + 1, 14, GZ + 3, "shroomlight")              # eyes
for sg in (-1, 1):
    for (dx, dy) in ((1, 0), (2, 0), (3, 0), (3, 1), (4, 1), (4, 2), (5, 2), (5, 3), (6, 3), (7, 3), (7, 4), (8, 4), (9, 4)):
        for z in (GZ - 1, GZ):
            s(GX + sg * (dx + 1), 9 + dy, z, DB if dy % 2 else PB)                      # wings, a stepped spread
        if dx in (3, 6, 9): s(GX + sg * (dx + 1), 8 + dy, GZ - 1, PB)
    for dy in (16, 17): s(GX + sg * 1, dy, GZ + 0, PB)                                   # horns
    s(GX + sg * 2, 17, GZ, PB); s(GX + sg * 2, 18, GZ, PB)
for x in (C - 7, C + 7):
    s(x, 5, 18, BB); s(x, 6, 18, CAMP)

# --- lava pools' lips, the gate (south) --------------------------------------------------------------------------------------------------------------
K.gate(s, P, C, 2, 92, "north", w=7, h=9)
for z in range(92, 97):
    for x in range(C - 3, C + 4):
        s(x, 1, z, PB)
        if z >= 95:
            for y in range(2, 11): s(x, y, z, "air")
K.portcullis(s, C, 2, 92, "north", w=7, h=9)
for x in (C - 6, C + 6): s(x, 2, 86, BB); s(x, 3, 86, CAMP)

K.joins(E)
K.contain(E, inner, LID)
E.save(sys.argv[2])
print("saved", sys.argv[2])
