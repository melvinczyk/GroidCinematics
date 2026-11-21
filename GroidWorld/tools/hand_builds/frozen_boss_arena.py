"""Frozen boss arenas (frozen/delve/boss_arena and boss_arena_b), built by hand (docs/delve/ROOM_AUDIT.md).
Story: the Binding Hall, the prison's deepest cell, made for one prisoner. A round domed hall; at its centre the binding post on a
sunken seal, and from it twelve great chains ran out to twelve piers round the wall. The prisoner broke free: the post is split,
the chains lie snapped across the floor, two piers are torn half down. The glacier presses in at the north-west as a wall of ice
with the warders who stood guard frozen in it. Braziers in black-steel cages between the piers. One fighting floor.
Variant b (fallen, argv[3] == "b"): the hall later on, mirrored: a quarter of the dome come down in a slope of rubble and ice, and
the glacier further in.
Run from GroidWorld/: python tools/hand_builds/frozen_boss_arena.py <template> <out> [b]"""
import sys, os, math; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
B = len(sys.argv) > 3 and sys.argv[3] == "b"
jig = {p: (R.b[p], R.nbt.get(p)) for p, (n, _) in R.b.items() if n.endswith("jigsaw")}
R.b.clear(); R.nbt.clear()
SB = "stone_bricks"; FB = "cataclysm:frosted_stone_bricks"; TI = "cataclysm:stone_tiles"
PIL = "cataclysm:stone_pillar"; CP = "cataclysm:chiseled_stone_brick_pillar"; BSF = "cataclysm:black_steel_fence"
TIP = "cataclysm:pointed_icicle[thickness=tip,vertical_direction=down,waterlogged=false]"
C = 40; RAD = 35
def mx(x): return 80 - x if B else x       # variant b is mirrored east-west
def S(x, y, z, st): s(mx(x), y, z, st)
def G(x, y, z): return g(mx(x), y, z)
def top(r): return 29 - int(r * r / 95)    # dome: 29 at the centre, 16 at the wall

cells = {}
for x in range(81):
    for z in range(81):
        r = math.hypot(x - C, z - C)
        if r <= RAD: cells[(x, z)] = top(r)
for (x, z), t in cells.items():
    S(x, 1, z, TI)
    for y in range(2, t + 1): S(x, y, z, "air")
    S(x, t + 1, z, SB); S(x, t + 2, z, SB)
for (x, z), t in cells.items():
    for dx in (-2, -1, 0, 1, 2):
        for dz in (-2, -1, 0, 1, 2):
            p = (x + dx, z + dz)
            if p in cells or not (0 <= p[0] < 81 and 0 <= p[1] < 81): continue
            for y in range(1, t + 3):
                if (mx(p[0]), y, p[1]) not in R.b: S(p[0], y, p[1], SB)
# dome steps smoothed with upside-down stairs facing outward
for (x, z), t in cells.items():
    for d, (dx, dz) in H.VEC.items():
        n = cells.get((x + dx, z + dz))
        if n is not None and n < t and G(x + dx, n + 1, z + dz) == SB:
            f = d if not B or d in ("north", "south") else H.OPP[d]
            S(x + dx, n + 1, z + dz, "stone_brick_stairs[facing=%s,half=top]" % H.OPP[f])
# frost line round the wall
for (x, z) in cells:
    r = math.hypot(x - C, z - C)
    if r > RAD - 1:
        h = 2 + int(2 + 1.5 * math.sin(math.atan2(z - C, x - C) * 3))
        for y in range(2, h): S(x, y, z, FB) if G(x, y, z) == "air" and r > RAD - 0.6 else None

# twelve piers round the wall, a chiseled capital, a rib up the dome from each
piers = []
for i in range(12):
    a = i * math.pi / 6 + math.pi / 12
    px, pz = round(C + (RAD - 3) * math.cos(a)), round(C + (RAD - 3) * math.sin(a))
    piers.append((px, pz, a))
for k, (px, pz, a) in enumerate(piers):
    torn = k in (2, 7)
    h = 9 if torn else 15
    for dx in (0, 1):
        for dz in (0, 1):
            for y in range(1, h + 1): S(px + dx, y, pz + dz, PIL + "[axis=y]")
            if not torn: S(px + dx, h + 1, pz + dz, CP + "[axis=y]")
    if torn:
        S(px, h + 1, pz, "stone_brick_slab[type=bottom]")
        ox, oz = round(math.cos(a) * -1), round(math.sin(a) * -1)
        for j in range(2, 6):
            S(px + ox * j, 2, pz + oz * j, PIL + "[axis=%s]" % ("x" if abs(ox) >= abs(oz) else "z"))
        S(px + ox * 6, 2, pz + oz * 6, CP + "[axis=y]")
        for j in (1, 3): S(px + ox * j + oz, 2, pz + oz * j + ox, "cracked_stone_bricks")
    else:
        for y in range(h + 2, 40):                     # rib climbing the dome above the pier
            if G(px, y, pz) != "air": break
            S(px, y, pz, PIL + "[axis=y]"); S(px + 1, y, pz + 1, PIL + "[axis=y]")
        for d, (dx, dz) in H.VEC.items():
            for (bx, bz) in ((px, pz), (px + 1, pz + 1)):
                if G(bx + dx, 14, bz + dz) == "air" and (bx + dx, bz + dz) not in [(px, pz), (px + 1, pz), (px, pz + 1), (px + 1, pz + 1)]:
                    S(bx + dx, 14, bz + dz, "stone_brick_stairs[facing=%s,half=top]" % (H.OPP[d] if not B or d in ("north", "south") else d))
    # the chain anchor ring on the pier's inner face, and the chain lying out towards the post
    ix, iz = round(C + (RAD - 5) * math.cos(a)), round(C + (RAD - 5) * math.sin(a))
    if not torn:
        S(ix, 6, iz, "iron_bars")
    length = 6 + (k * 5) % 9
    for j in range(length):
        cx, cz = round(ix + (C - ix) * j / 30), round(iz + (C - iz) * j / 30)
        if G(cx, 2, cz) == "air":
            S(cx, 2, cz, "chain[axis=%s]" % ("x" if abs(math.cos(a)) > 0.7 else "z"))
# braziers in black steel cages between every other pair of piers
for i in range(0, 12, 2):
    a = (i + 1) * math.pi / 6 + math.pi / 12 - math.pi / 12 + math.pi / 6 * 0
    a = i * math.pi / 6 + math.pi / 6 + math.pi / 12
    bx, bz = round(C + (RAD - 6) * math.cos(a)), round(C + (RAD - 6) * math.sin(a))
    if G(bx, 2, bz) != "air": continue
    S(bx, 2, bz, "soul_campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")
    for (dx, dz) in ((-1, -1), (1, -1), (-1, 1), (1, 1)): S(bx + dx, 2, bz + dz, BSF); S(bx + dx, 3, bz + dz, BSF)

# the seal and the split binding post at the centre
for (x, z) in cells:
    r = math.hypot(x - C, z - C)
    if r <= 7: S(x, 1, z, "polished_andesite" if 5.5 < r <= 7 else ("cataclysm:frosted_stone_bricks" if r > 3 else "polished_blackstone"))
    if 6.4 < r <= 7: S(x, 1, z, "chiseled_stone_bricks")
for (x, z) in [(39, 39), (40, 39), (39, 40), (40, 40)]:
    for y in range(2, 6): S(x, y, z, CP + "[axis=y]")
for (x, z) in [(41, 40), (41, 41), (40, 41)]:
    for y in range(2, 4): S(x, y, z, CP + "[axis=y]")
S(42, 2, 42, CP + "[axis=x]"); S(43, 2, 42, CP + "[axis=x]"); S(41, 4, 41, "stone_brick_slab[type=bottom]")
S(39, 6, 39, "stone_brick_slab[type=bottom]")
for (x, y, z) in [(38, 4, 39), (39, 4, 38), (41, 3, 39)]: S(x, y, z, "chain[axis=%s]" % ("x" if z == 39 else "z"))
for (x, z) in [(42, 38), (37, 41), (41, 43)]: S(x, 1, z, "cracked_stone_bricks")

# the glacier at the north-west: the wall gone to ice, a slope of ice into the hall, the old guard frozen in it
for (x, z), t in list(cells.items()):
    a = math.atan2(z - C, x - C); r = math.hypot(x - C, z - C)
    span = (-2.9, -1.75) if not B else (-2.9, -1.4)
    if span[0] <= a <= span[1]:
        reach = RAD - (9 if not B else 14) - int(3 * math.sin(a * 7))
        if r > reach:
            hgt = min(t, int((r - reach) * 1.6 + 1 + (1 if (x * 3 + z) % 5 == 0 else 0)))
            for y in range(2, hgt + 1): S(x, y, z, "blue_ice" if (y > 6 and abs(a + 2.3) < 0.12) else "packed_ice")
            if hgt < t and hgt >= 2 and (x * 7 + z * 3) % 11 == 0: S(x, hgt + 1, z, "snow[layers=%d]" % (1 + (x + z) % 3))
for (x, z) in cells:
    a = math.atan2(z - C, x - C); r = math.hypot(x - C, z - C)
    if -2.9 <= a <= -1.75 and r >= RAD - 0.5:
        for y in range(1, top(r) + 3):
            for k in (1, 2):
                px, pz = round(C + (r + k) * math.cos(a)), round(C + (r + k) * math.sin(a))
                if (px, pz) not in cells and 0 <= px < 81 and 0 <= pz < 81: S(px, y, pz, "packed_ice")
for (x, y, z) in [(17, 3, 22), (20, 4, 16), (24, 3, 11)]:
    if G(x, y, z) in ("packed_ice", "blue_ice"):
        S(x, y, z, "skeleton_skull[rotation=6]") if G(x, y + 1, z) != "air" else None
        S(x, y - 1, z, "bone_block[axis=y]")
# icicles under the dome over the glacier
for (x, z) in [(22, 18), (26, 14), (19, 24), (30, 12), (16, 28)]:
    t = cells.get((x, z))
    if t and G(x, t, z) == "air": S(x, t, z, TIP)

if B:  # a quarter of the dome down in the south-east (before mirroring): rubble and ice sloping from the wall
    for (x, z), t in list(cells.items()):
        a = math.atan2(z - C, x - C); r = math.hypot(x - C, z - C)
        if 0.35 <= a <= 1.3 and r > 17:
            hgt = min(t - 1, int((r - 17) * 1.1) + 1 - (1 if (x // 2 * 5 + z // 2 * 3) % 7 == 0 else 0))
            for y in range(2, hgt + 1):
                S(x, y, z, "packed_ice" if r > RAD - 6 else ("cracked_stone_bricks" if (x // 3 + z // 3 + y // 2) % 3 else SB))
            if r > RAD - 4:
                for y in range(hgt + 1, t + 1): S(x, y, z, "packed_ice")
    for (x, z) in [(52, 47), (50, 53), (47, 56), (55, 44)]:
        S(x, 2, z, "stone_brick_stairs[facing=north,half=bottom,shape=straight,waterlogged=false]")

# the south gate, 3 wide 5 high, framed out to the room's edge
for z in range(C + RAD - 2, 81):
    for x in (39, 40, 41):
        S(x, 1, z, "polished_andesite")
        for y in range(2, 7): S(x, y, z, "air")
        S(x, 7, z, SB)
    for x in (38, 42):
        for y in range(1, 8): S(x, y, z, SB)
for x in (37, 43):
    for y in range(2, 8): S(x, y, C + RAD - 2, CP + "[axis=y]")
for p, (b, nb) in jig.items():
    R.b[p] = b
    if nb is not None: R.nbt[p] = nb

# lanterns on long chains from the dome
for (x, z) in [(30, 40), (50, 40), (40, 30), (40, 52), (33, 33), (47, 47), (33, 47), (47, 33)]:
    t = cells[(x, z)]
    if G(x, 12, z) != "air": continue
    for y in range(12, t + 1): S(x, y, z, "chain[axis=y]")
    S(x, 11, z, "soul_lantern[hanging=true,waterlogged=false]")
# spawn markers
for (x, z, c) in [(32, 52, "white"), (50, 30, "white"), (28, 40, "light_gray"), (52, 44, "light_gray"),
                  (40, 50, "black"), (46, 26, "gray"), (34, 30, "cyan"), (48, 50, "yellow")]:
    if G(x, 2, z) == "air": S(x, 2, z, c + "_concrete")

for (x, y, z), (n, pr) in list(R.b.items()):
    if n.endswith("_fence") or n.endswith("iron_bars"):
        p = {}
        for d, (dx, dz) in H.VEC.items():
            o = g(x + dx, y, z + dz)
            p[d] = "true" if o.endswith(("_fence", "iron_bars", "bricks", "tiles", "pillar", "concrete", "ice")) else "false"
        p["waterlogged"] = "false"; R.b[(x, y, z)] = (n, p)
# the dome's stepped ring of stairs bends round the circle: give each bend the corner piece the game would
for (x, y, z), (n, pr) in list(R.b.items()):
    if n.endswith("_stairs") and y >= 14:
        pr = dict(pr); pr["shape"] = H.stair_shape(E, x, y, z); R.b[(x, y, z)] = (n, pr)
E.save(sys.argv[2])
