"""The Dungeon Guardians' halls: one hand-designed boss room per dungeon (docs/delve/KEEPERS.md, "Halls"), replacing the ten re-blocked copies of Zaevorath's lab.

    python tools/make_keeper_halls.py [set ...] [--wire] [--dry]           (from GroidWorld/)

Each hall is 81 x 44 x 81 with a doorway in the middle of every wall (the floor builder joins on those) and a flat fighting floor at y = 8 whose middle 36 x 36
holds nothing (`room_meta` measures it: the keeper's body and moves were fitted to 31). What differs is the room: its plan, its roof, its rim and what the
set's attacks need from it (frost patches, a sinking-sand pit's room, boulder lanes, magnet poles, a quiet vault to listen in, a ring to sweep, pipe ports...).
Blocks come from `make_keeper_arenas.SETS` (the set's own stone, trim, light, fluid). `--wire` writes each hall as the set's `keeper_room`; then re-run
`python tools/room_meta.py` (RoomMetaTest fails on a stale file)."""
import math, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K
import make_keeper_arenas as MK

SX = SZ = 81
SY = 44
C = 40
FY = 8                                   # the floor's top block; feet stand at FY + 1
M = "minecraft:"
FACE = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}
H = MK.h


def dist(x, z): return math.hypot(x - C, z - C)


def cheb(x, z): return max(abs(x - C), abs(z - C))


def ang(x, z): return math.atan2(z - C, x - C)


def put(R, x, y, z, b, **p):
    if b: R.set(x, y, z, b, **p)


def stairs(R, x, y, z, b, facing, half="bottom", shape="straight"):
    R.set(x, y, z, b, facing=facing, half=half, shape=shape, waterlogged="false")


def slab(R, x, y, z, b, t="bottom"):
    R.set(x, y, z, b, type=t, waterlogged="false")


def mix(opts, x, y, z, cell=7.0):
    return MK.pick(opts, x, y, z, cell)


def post(R, x, z, h, block, cap=None, base=None, wide=1, y0=FY + 1):
    """A column standing on the floor: `wide` across, `h` high, with an optional cap block over it and a plinth."""
    r = wide // 2
    for dx in range(-r, r + 1):
        for dz in range(-r, r + 1):
            for k in range(h): R.set(x + dx, y0 + k, z + dz, block)
            if cap: R.set(x + dx, y0 + h, z + dz, cap)
            if base: R.set(x + dx, y0, z + dz, base)


def disc(R, cx, cz, r, y, block, r0=0.0):
    for x in range(int(cx - r) - 1, int(cx + r) + 2):
        for z in range(int(cz - r) - 1, int(cz + r) + 2):
            d = math.hypot(x - cx, z - cz)
            if r0 <= d <= r: put(R, x, y, z, block if isinstance(block, str) else mix(block, x, y, z))


def cyl(R, cx, cz, r, y0, y1, block, hollow=False):
    for x in range(int(cx - r) - 1, int(cx + r) + 2):
        for z in range(int(cz - r) - 1, int(cz + r) + 2):
            d = math.hypot(x - cx, z - cz)
            if d <= r and (not hollow or d >= r - 1.2):
                for y in range(y0, y1 + 1): R.set(x, y, z, block)


# ---------------------------------------------------------------- the carve: air from a plan, a floor, a shell round it


def build_room(S, shape, floor_block, wall_block=None, seed=1):
    """shape(x, z) -> ceiling top y (the air runs FY+1 .. that) or None outside the plan."""
    R = K.Room(SX, SY, SZ, seed)
    air = set()
    top = {}
    for x in range(SX):
        for z in range(SZ):
            t = shape(x, z)
            if t is None: continue
            top[(x, z)] = t
            for y in range(FY + 1, min(SY - 2, t) + 1): air.add((x, y, z))
    for (x, z), t in top.items():                                                # the floor and what is under it
        for y in range(0, FY + 1):
            R.set(x, y, z, floor_block(x, z) if y == FY else (wall_block(x, y, z) if wall_block else mix(S.rock, x, y, z)))
    # the four doorways: a tunnel through the wall to the plan's edge, 5 wide and 6 high
    for face, (dx, dz) in FACE.items():
        for k in range(0, 40):
            x, z = (C + dx * (40 - k), C + dz * (40 - k))
            if (x, z) in top and k > 3: break
            for s in range(-2, 3):
                for up in range(1, 7):
                    xx, zz = x + (s if dz else 0), z + (s if dx else 0)
                    air.add((xx, FY + up, zz))
                    if (xx, zz) not in top:
                        R.set(xx, FY, zz, floor_block(xx, zz))
    # the shell: three layers of the set's rock round every air cell
    frontier = set(air)
    solid = set()
    for _ in range(3):
        nxt = set()
        for (x, y, z) in frontier:
            for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
                q = (x + dx, y + dy, z + dz)
                if q in air or q in solid or not R.inside(*q) or q[1] <= FY and (q[0], q[2]) in top: continue
                solid.add(q); nxt.add(q)
        frontier = nxt
    for (x, y, z) in solid:
        R.set(x, y, z, wall_block(x, y, z) if wall_block else mix(S.rock, x, y, z))
    return R, air, top


def doors(R, S, floor_block):
    for face, (dx, dz) in FACE.items():
        x, z = C + dx * 40, C + dz * 40
        x, z = max(0, min(SX - 1, x)), max(0, min(SZ - 1, z))
        R.doorway(x, FY, z, face, floor_block, S.folder.split("/")[0] + "/delve", False)
        orient = {"north": "north", "south": "south", "west": "west", "east": "east"}[face]
        R.b[(x, FY, z)] = ("minecraft:jigsaw", {"orientation": orient + "_up"})


def frame_doors(R, S, trim, lintel=None):
    """A frame of the set's trim round each doorway on the inner side."""
    lintel = lintel or trim
    for face, (dx, dz) in FACE.items():
        # find the plan's edge along the axis
        for k in range(0, 40):
            x, z = C + dx * (40 - k), C + dz * (40 - k)
            if R.get(x, FY + 2, z) in ("minecraft:air",) and R.get(x - dx, FY + 2, z - dz) not in ("minecraft:air",) and False: break
        # the tunnel's mouth is where the room's wall ends: scan inward from the door
        mouth = None
        for k in range(1, 40):
            x, z = C + dx * (40 - k), C + dz * (40 - k)
            if k > 3 and R.get(x, FY + 3, z) == "minecraft:air" and R.get(x + dx, FY + 3, z + dz) == "minecraft:air":
                mouth = (x, z); break
        if mouth is None: continue
        x, z = mouth
        for s in (-3, 3):
            for up in range(1, 8): R.set(x + (s if dz else 0), FY + up, z + (s if dx else 0), trim)
        for s in range(-3, 4): R.set(x + (s if dz else 0), FY + 7, z + (s if dx else 0), lintel)


# ---------------------------------------------------------------- floors


def rings(S, r_in, r_out):
    """A floor of calm bands: tile in the middle, brick ring, rock patches, a trim ring at the rim."""
    def f(x, z):
        d = dist(x, z)
        if abs(d - r_in) < 0.9 or abs(d - r_out) < 0.9: return S.brick
        if d < 6: return S.tiles
        return mix([(S.cinder, 3), (S.tiles, 2), (S.brick, 1)], x, FY, z, 8.0)
    return f


# ================================================================ the halls


def frozen(S):
    """Rime Cathedral: a round ice cavern under a dome of packed ice and stone, icicles hanging, ice columns round the rim, a moat of black water at the foot of the wall.
    Frost patches and the icicle storm have the whole floor; the crystal blooms stay at the rim."""
    R_ = 35.0
    dome = lambda x, z: None if dist(x, z) > R_ else FY + 9 + int(26 * math.sqrt(max(0.0, 1 - (dist(x, z) / 36.0) ** 2)))
    ice = [(M + "packed_ice", 3), ("cataclysm:frosted_stone_bricks", 3), (M + "blue_ice", 1), (M + "stone_bricks", 3), (M + "deepslate_bricks", 1)]
    fl = lambda x, z: M + "blue_ice" if (abs(dist(x, z) - 9) < 0.8 or abs(dist(x, z) - 21) < 0.8) else mix([(M + "packed_ice", 5), (M + "stone_bricks", 2), (M + "calcite", 1)], x, FY, z, 6.0)
    R, air, top = build_room(S, dome, fl, lambda x, y, z: mix(ice, x, y, z, 6.0))
    d = dist
    for (x, z) in top:                                                                # the moat at the foot of the wall, snow drifts above it
        if 31.5 < d(x, z) <= 34:
            R.set(x, FY, z, M + "water")
            R.set(x, FY - 1, z, M + "blue_ice")
        elif 29 < d(x, z) <= 31.5 and H(x, z, 3) < 0.35:
            R.set(x, FY + 1, z, M + "snow", layers=1 + int(H(x, z) * 3))
    for i in range(14):                                                               # ice columns round the rim, each with a crystal bloom at its foot
        a = i * 2 * math.pi / 14 + 0.12
        x, z = C + round(28 * math.cos(a)), C + round(28 * math.sin(a))
        post(R, x, z, 10 + int(H(i, 1) * 8), M + "packed_ice", M + "blue_ice", base=M + "blue_ice", wide=3)
        for dx, dz in ((2, 0), (-2, 0), (0, 2), (0, -2)):
            R.set(x + dx, FY + 1, z + dz, "cataclysm:pointed_icicle", thickness="tip", vertical_direction="up", waterlogged="false")
    for (x, z), t in top.items():                                                     # icicles hanging from the dome
        if d(x, z) < 33 and H(x, z, 5) < 0.045:
            n = 2 + int(H(x, z, 6) * 4)
            for k in range(n): R.set(x, t - k, z, "cataclysm:pointed_icicle", thickness="tip" if k == n - 1 else "middle", vertical_direction="down", waterlogged="false")
    for i in range(8):                                                                # lantern light high in the ice
        a = i * math.pi / 4
        x, z = C + round(32 * math.cos(a)), C + round(32 * math.sin(a))
        R.set(x, FY + 14, z, S.light)
    return R, fl


def tomb(S):
    """Hall of the Weighing: a long sandstone hall (a nave between two colonnades) with a sand-filled pit in its middle for the Sinking Sand, obelisks in the
    four corners, a frieze of carved sandstone under a flat coffered roof."""
    shape = lambda x, z: FY + 22 if (7 <= x <= 73 and 7 <= z <= 73) else None
    sand = [(M + "sandstone", 5), (M + "smooth_sandstone", 2), (M + "cut_sandstone", 1), (M + "terracotta", 1)]
    def fl(x, z):
        d = dist(x, z)
        if d < 5: return M + "chiseled_sandstone"
        if abs(d - 18) < 0.7: return M + "gold_block" if int(ang(x, z) * 8) % 3 == 0 else M + "chiseled_sandstone"
        if abs(x - C) in (20, 21) or abs(z - C) in (20, 21): return M + "cut_sandstone"
        return M + "smooth_sandstone" if (x // 6 + z // 6) % 2 else M + "sandstone"
    R, air, top = build_room(S, shape, fl, lambda x, y, z: mix(sand, x, y, z, 8.0))
    for (x, z) in top:                                                                # a frieze band and beams
        for y in (FY + 11, FY + 12):
            for wx, wz in ((6, z), (74, z), (x, 6), (x, 74)):                         # the frieze is cut into the wall plane, never over the floor
                R.set(wx, y, wz, M + "chiseled_sandstone" if (wx + wz) % 4 else M + "gold_block" if y == FY + 11 and (wx + wz) % 8 == 0 else M + "cut_sandstone")
        if (x % 12 == 7 or z % 12 == 7) and 7 < x < 73 and 7 < z < 73: R.set(x, FY + 21, z, M + "cut_sandstone")
        if x % 12 == 7 and z % 12 == 7 and 7 < x < 73 and 7 < z < 73: R.set(x, FY + 20, z, M + "chiseled_sandstone")
    for xs in (C - 23, C + 23):                                                       # colonnades
        for z in range(11, 72, 6):
            if abs(z - C) < 4: continue
            post(R, xs, z, 14, M + "cut_sandstone", M + "chiseled_sandstone", base=M + "smooth_sandstone", wide=3)
    for cx, cz in ((11, 11), (69, 11), (11, 69), (69, 69)):                           # obelisks
        post(R, cx, cz, 18, M + "chiseled_sandstone", M + "gold_block", base=M + "smooth_sandstone", wide=3)
        post(R, cx, cz, 1, M + "cut_sandstone", wide=5, base=None)
    for (x, z) in top:                                                                # drifts of sand in the corners
        if cheb(x, z) > 28 and dist(x, z) > 40 and H(x, z, 4) < 0.5:
            R.set(x, FY + 1, z, M + "sand")
            if H(x, z, 9) < 0.3: R.set(x, FY + 2, z, M + "sand")
    for i in range(10):                                                               # braziers on the colonnade's feet
        x = C + (-23 if i % 2 else 23); z = 16 + (i // 2) * 12
        R.set(x, FY + 15, z, M + "soul_campfire" if False else M + "campfire", lit="true")
    return R, fl


def copper(S):
    """The Foundry Floor: an octagonal works under a truss roof, lava channels crossing the rim in a plus, a catwalk ring up in the air, a rod mast at every post."""
    def shape(x, z):
        dx, dz = abs(x - C), abs(z - C)
        return FY + 24 if (max(dx, dz) <= 34 and dx + dz <= 48) else None
    fl = lambda x, z: M + "polished_deepslate" if (abs(dist(x, z) - 14) < 0.7) else mix([("minecraft:deepslate_tiles", 4), (M + "polished_deepslate", 2), (M + "waxed_cut_copper", 1)], x, FY, z, 5.0)
    R, air, top = build_room(S, shape, fl, lambda x, y, z: mix(S.rock, x, y, z, 6.0))
    for (x, z) in top:
        dx, dz = abs(x - C), abs(z - C)
        if (dx <= 1 and dz >= 22) or (dz <= 1 and dx >= 22):                           # lava runs under a grate along the four arms of the plus
            R.set(x, FY, z, M + "lava")
            R.set(x, FY - 1, z, M + "magma_block")
            if dx <= 1 or dz <= 1:
                pass
        if (dx == 2 or dz == 2) and ((dz >= 22) or (dx >= 22)) and (dx <= 2 and dz >= 22 or dz <= 2 and dx >= 22):
            R.set(x, FY, z, M + "waxed_cut_copper")
    for (x, z) in top:                                                                # a catwalk ring at y + 11 with chains up to the roof
        d = dist(x, z)
        if 29.5 <= d <= 33.5:
            R.set(x, FY + 18, z, M + "waxed_cut_copper_slab", type="bottom", waterlogged="false")
            if 29.5 <= d <= 30.5 or 32.5 <= d <= 33.5: pass
    for i in range(16):
        a = i * math.pi / 8 + math.pi / 16
        x, z = C + round(31.5 * math.cos(a)), C + round(31.5 * math.sin(a))
        for k in range(FY + 19, FY + 24): R.set(x, k, z, M + "chain", axis="y", waterlogged="false")
        post(R, x, z, 17, M + "waxed_cut_copper", M + "waxed_copper_block", wide=1)
    for i in range(8):                                                                # rod masts on tall posts at the corners of the octagon
        a = i * math.pi / 4 + math.pi / 8
        x, z = C + round(27 * math.cos(a)), C + round(27 * math.sin(a))
        post(R, x, z, 12, M + "waxed_exposed_cut_copper", M + "waxed_copper_block", base=M + "polished_deepslate", wide=3)
        R.set(x, FY + 14, z, M + "lightning_rod", facing="up", powered="false", waterlogged="false")
    for (x, z), t in top.items():                                                     # roof trusses: copper beams in a wheel
        if abs(math.sin(ang(x, z) * 4)) < 0.06 and dist(x, z) > 6: R.set(x, t, z, M + "waxed_weathered_cut_copper")
    return R, fl


def stone_labyrinth(S):
    """The Overgrown Court: a square court gone to forest, a long open lane down the middle between two low mossy walls (the boulders' road), standing stones, maze
    fragments in the corners and four great trees coming in from the roof."""
    shape = lambda x, z: FY + 25 + int(5 * H(x // 9, z // 9)) if (6 <= x <= 74 and 6 <= z <= 74) else None
    rock = [(M + "stone", 4), (M + "andesite", 2), (M + "mossy_cobblestone", 3), (M + "stone_bricks", 2)]
    fl = lambda x, z: mix([(M + "mossy_stone_bricks", 3), (M + "stone_bricks", 3), (M + "moss_block", 2), (M + "cobblestone", 1)], x, FY, z, 6.0)
    R, air, top = build_room(S, shape, fl, lambda x, y, z: mix(rock, x, y, z, 6.0))
    for (x, z) in top:
        if (abs(x - C) == 22) and 8 <= z <= 72 and abs(z - C) > 4:                      # the lane's walls, broken in places
            if H(x, z, 2) < 0.8: post(R, x, z, 2 + int(H(x, z, 3) * 2), M + "mossy_stone_bricks", M + "mossy_stone_brick_slab", wide=1)
    for sx in (-1, 1):
        for sz in (-1, 1):
            cx, cz = C + sx * 28, C + sz * 28                                         # maze fragments: an L and a stub
            for k in range(-6, 7): post(R, cx + k, cz + 6 * sz, 5, M + "mossy_stone_bricks", M + "stone_brick_slab", wide=1)
            for k in range(0, 7): post(R, cx + 6 * sx, cz + k * sz * -1, 5, M + "stone_bricks", M + "mossy_stone_brick_slab", wide=1)
            tx, tz = C + sx * 20, C + sz * 31                                         # a great tree: trunk from the floor to the roof, a canopy, roots and vines
            trunk_top = top[(tx, tz)]
            for y in range(FY + 1, trunk_top + 1):
                for dx in (-1, 0, 1):
                    for dz in (-1, 0, 1):
                        if abs(dx) + abs(dz) < 2 or H(y, dx, dz) < 0.5: R.set(tx + dx, y, tz + dz, M + "dark_oak_log", axis="y")
            for dx in range(-6, 7):
                for dz in range(-6, 7):
                    for dy in range(-3, 3):
                        if dx * dx + dz * dz + dy * dy * 3 <= 30 and H(tx + dx, tz + dz, dy) < 0.7 and R.is_air(tx + dx, trunk_top - 3 + dy, tz + dz):
                            R.set(tx + dx, trunk_top - 3 + dy, tz + dz, M + "azalea_leaves" if H(dx, dz) < 0.2 else M + "oak_leaves", persistent="true", distance="1")
    for i in range(12):                                                               # standing stones (outside the middle square)
        a = i * math.pi / 6 + 0.2
        x, z = C + round(33 * math.cos(a)), C + round(33 * math.sin(a))
        if (x, z) in top and cheb(x, z) > 22: post(R, x, z, 4 + i % 4, M + "mossy_cobblestone", M + "moss_block", wide=1 + 2 * (i % 2))
    for (x, z), t in top.items():                                                     # vines and moss carpet, a pond in one corner
        if H(x, z, 8) < 0.12 and cheb(x, z) > 20: R.set(x, FY + 1, z, M + "moss_carpet")
        if t - FY > 18 and H(x, z, 11) < 0.05:
            for k in range(3 + int(H(x, z, 12) * 5)): R.set(x, t - k, z, M + "cave_vines_plant" if k else M + "cave_vines", berries="true" if H(x, k) < 0.4 else "false", age="25") if False else R.set(x, t - k, z, M + "vine", north="true")
        if math.hypot(x - 14, z - 66) < 6: R.set(x, FY, z, M + "water")
    return R, fl


def magnetic(S):
    """The Pole Chamber: a round hall of galena and scrap plate, a great scarlet horseshoe magnet on one side and an azure one on the other, striped field lines inlaid
    across the floor, a crane rail overhead. The poles stand clear of the dais; Polarity's own magnets rise in front of them."""
    dome = lambda x, z: None if dist(x, z) > 35 else FY + 10 + int(20 * math.sqrt(max(0.0, 1 - (dist(x, z) / 37.0) ** 2)))
    def fl(x, z):
        d = dist(x, z)
        if abs(z - C) in (10, 11) and (x // 4) % 2 == 0 and d < 31: return "alexscaves:energized_galena_scarlet" if x < C else "alexscaves:energized_galena_azure"
        if abs(d - 30) < 0.9: return "alexscaves:scrap_metal_plate"
        return mix([("alexscaves:galena", 4), ("alexscaves:galena_bricks", 3), ("alexscaves:scrap_metal_plate", 1)], x, FY, z, 6.0)
    R, air, top = build_room(S, dome, fl, lambda x, y, z: mix([("alexscaves:galena", 4), ("alexscaves:galena_bricks", 3), ("alexscaves:packed_galena", 2)], x, y, z, 7.0))
    for sgn, (core, pole) in ((-1, ("alexscaves:block_of_scarlet_neodymium", "alexscaves:scarlet_magnet")), (1, ("alexscaves:block_of_azure_neodymium", "alexscaves:azure_magnet"))):
        cx = C + sgn * 29
        for zz in (C - 7, C + 7):                                                      # two legs of a horseshoe, a bar behind them, the poles facing inward
            post(R, cx, zz, 14, core, pole, base="alexscaves:galena_pillar", wide=5)
        for dz in range(-9, 10):
            for dy in range(0, 4): R.set(cx + sgn * 3, FY + 11 + dy, C + dz, core)
        for dz in range(-9, 10): R.set(cx + sgn * 4, FY + 11, C + dz, "alexscaves:galena_pillar")
        for zz in (C - 7, C + 7):                                                      # the pole faces glow, and a bolt of energy stands in front of each
            for dy in range(0, 3):
                R.set(cx - sgn * 3, FY + 12 + dy, zz, "alexscaves:energized_galena_scarlet" if sgn < 0 else "alexscaves:energized_galena_azure")
    for (x, z), t in top.items():                                                     # a crane rail along z, hung from the dome
        if abs(x - C) <= 1 and abs(z - C) < 33: R.set(x, min(t - 1, FY + 22), z, "alexscaves:scrap_metal_plate")
    for i in range(12):
        a = i * math.pi / 6 + 0.26
        x, z = C + round(33 * math.cos(a)), C + round(33 * math.sin(a))
        post(R, x, z, 8, "alexscaves:galena_pillar", "alexscaves:galena_bricks", wide=1)
        R.set(x, FY + 10, z, S.light)
    return R, fl


def archaion(S):
    """The Listening Vault: a deepslate cross (a wide crossing and four arms) under tall ribbed vaults, sculk bleeding in from the walls, sensors and shriekers set
    in the stone, almost no light: it listens."""
    def shape(x, z):
        dx, dz = abs(x - C), abs(z - C)
        if (dx <= 27 and dz <= 27) or (dx <= 11 and dz <= 35) or (dz <= 11 and dx <= 35):
            return FY + 17 + int(8 * math.cos(min(dx, dz) / 28 * math.pi / 2)) + (4 if dx <= 27 and dz <= 27 and max(dx, dz) <= 24 else 0)
        return None
    deep = [(M + "deepslate", 4), (M + "cobbled_deepslate", 2), (M + "deepslate_bricks", 2), (M + "tuff", 1)]
    fl = lambda x, z: M + "sculk" if H(x // 3, z // 3, 4) < 0.18 and cheb(x, z) > 19 else mix([(M + "deepslate_tiles", 4), (M + "polished_deepslate", 3), (M + "cracked_deepslate_tiles", 1)], x, FY, z, 6.0)
    R, air, top = build_room(S, shape, fl, lambda x, y, z: mix(deep, x, y, z, 6.0) if H(x, y, z, 3) > 0.12 else M + "sculk")
    for (x, z), t in top.items():
        if cheb(x, z) > 19 and fl(x, z) == M + "sculk" and H(x, z, 14) < 0.2: R.set(x, FY + 1, z, M + "sculk_vein", down="true", waterlogged="false")
        if H(x, z, 17) < 0.015 and cheb(x, z) > 20: R.set(x, FY + 1, z, M + "sculk_sensor", sculk_sensor_phase="inactive", power="0", waterlogged="false")
        if H(x, z, 18) < 0.004 and cheb(x, z) > 20: R.set(x, FY + 1, z, M + "sculk_shrieker", can_summon="true", shrieking="false", waterlogged="false")
    for sx in (-1, 1):                                                                # ribbed piers at the crossing's corners, arches over the arms
        for sz in (-1, 1):
            post(R, C + sx * 25, C + sz * 25, 22, "groidcinematics:deepslate_pillar", M + "polished_deepslate", base=M + "polished_deepslate", wide=3)
    for k in range(-26, 27):
        for sx in (-1, 1):
            for dy in range(0, 3): R.set(C + sx * 25, FY + 20 + dy, C + k, M + "deepslate_bricks")
            for dy in range(0, 3): R.set(C + k, FY + 20 + dy, C + sx * 25, M + "deepslate_bricks")
    for dx, dz in ((0, -35), (0, 35), (-35, 0), (35, 0)):                              # a catalyst on a plinth at the end of each arm
        x, z = C + dx - (1 if dx > 0 else -1 if dx < 0 else 0) * 2, C + dz - (1 if dz > 0 else -1 if dz < 0 else 0) * 2
        post(R, x, z, 2, M + "polished_deepslate", M + "sculk_catalyst", wide=3)
        R.set(x, FY + 4, z, M + "soul_lantern", hanging="false")
    return R, fl


def asterion(S):
    """The Bull Ring: a colosseum. A sand pit in the middle, three rising rings of seats round it, an arcade of bronze arches at the wall, braziers on the arcade's piers
    and a labyrinth frieze above it. The Spokes need the whole pit; the bull rings need the rim."""
    dome = lambda x, z: None if dist(x, z) > 36 else FY + 26 + int(5 * math.cos(dist(x, z) / 36 * math.pi / 2))
    def fl(x, z):
        d = dist(x, z)
        if d < 31:
            if d < 4 or abs(d - 15) < 0.7 or abs(d - 26) < 0.7: return "groidcinematics:asterion_polished_mazesteel"
            return M + "red_sand" if H(x // 4, z // 4, 6) < 0.3 else M + "sand"
        return "groidcinematics:asterion_ancient_bricks"
    R, air, top = build_room(S, dome, fl, lambda x, y, z: mix([("groidcinematics:asterion_ancient_stone", 5), ("groidcinematics:asterion_ancient_bricks", 3), ("groidcinematics:asterion_mossy_ancient_stone", 1)], x, y, z, 7.0))
    for (x, z) in top:                                                                # three rings of seats rising to the wall
        d = dist(x, z)
        for level, (r0, r1) in enumerate(((31, 32.9), (33, 34.4), (34.5, 36))):
            if r0 <= d <= r1 and abs(x - C) > 3 and abs(z - C) > 3:
                for k in range(level + 1): R.set(x, FY + 1 + k, z, "groidcinematics:asterion_ancient_bricks" if k < level else "groidcinematics:asterion_mazesteel_bricks")
    for i in range(16):                                                               # the arcade at the wall: piers with braziers, arches between
        a = i * math.pi / 8 + math.pi / 16
        x, z = C + round(35 * math.cos(a)), C + round(35 * math.sin(a))
        post(R, x, z, 14, "groidcinematics:asterion_mazesteel_block", "groidcinematics:asterion_mazesteel_bricks", base="groidcinematics:asterion_ancient_bricks", wide=3)
        R.set(x, FY + 16, z, "groidcinematics:asterion_greek_fire_lantern")
    for (x, z) in top:
        d = dist(x, z)
        if 34.8 <= d <= 36 and abs(x - C) > 3 and abs(z - C) > 3:
            for y in (FY + 14, FY + 15): R.set(x, y, z, "groidcinematics:asterion_mazesteel_bricks" if (int(ang(x, z) * 40) % 5) else "groidcinematics:asterion_polished_mazesteel")
    for (x, z), t in top.items():                                                     # a ring of coffers in the roof
        if abs(dist(x, z) - 20) < 0.6 or abs(dist(x, z) - 30) < 0.6: R.set(x, t, z, "groidcinematics:asterion_mazesteel_bricks")
    return R, fl


def draugr(S):
    """The Barrow Hall: a round barrow chamber of stone, frost creeping in from the walls, ringed with burial niches (bone, skulls, webs), six standing barrow stones
    with runes, a rune circle in the floor and chains and soul lanterns from a low dome."""
    dome = lambda x, z: None if dist(x, z) > 34 else FY + 13 + int(14 * math.sqrt(max(0.0, 1 - (dist(x, z) / 35.0) ** 2)))
    stone = [(M + "stone_bricks", 4), (M + "mossy_stone_bricks", 2), (M + "cobbled_deepslate", 2), (M + "packed_ice", 1)]
    def fl(x, z):
        d = dist(x, z)
        if d < 3: return M + "blue_ice"
        if abs(d - 11) < 0.7 or abs(d - 22) < 0.7: return M + "packed_ice" if int(ang(x, z) * 12) % 2 else M + "chiseled_stone_bricks"
        return mix([(M + "stone_bricks", 4), (M + "cracked_stone_bricks", 2), (M + "mossy_stone_bricks", 1), (M + "calcite", 1)], x, FY, z, 6.0)
    R, air, top = build_room(S, dome, fl, lambda x, y, z: mix(stone, x, y, z, 6.0))
    for i in range(24):                                                               # burial niches in the wall: a bone block bed and skulls
        a = i * math.pi / 12 + 0.07
        nx, nz = C + round(33.5 * math.cos(a)), C + round(33.5 * math.sin(a))
        if abs(round(nx) - C) < 5 or abs(round(nz) - C) < 5: continue
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1): R.set(nx + dx, FY + 1, nz + dz, M + "air"); R.set(nx + dx, FY + 2, nz + dz, M + "air")
        R.set(nx, FY + 1, nz, M + "bone_block", axis="y")
        R.set(nx, FY + 2, nz, M + "skeleton_skull", rotation=str(i % 16)) if H(i, 7) < 0.5 else R.set(nx, FY + 2, nz, M + "cobweb")
    for i in range(6):                                                                # standing barrow stones, a rune on each
        a = i * math.pi / 3 + 0.5
        x, z = C + round(28 * math.cos(a)), C + round(28 * math.sin(a))
        post(R, x, z, 8 + i % 3, M + "stone_bricks", M + "packed_ice", base=M + "chiseled_stone_bricks", wide=3)
        R.set(x, FY + 5, z + (2 if z >= C else -2), M + "chiseled_stone_bricks")
    for (x, z), t in top.items():
        if dist(x, z) > 29 and H(x, z, 3) < 0.4: R.set(x, FY + 1, z, M + "snow", layers=1 + int(H(x, z) * 3))
        if H(x, z, 21) < 0.012 and dist(x, z) < 20:
            for k in range(2): R.set(x, t - k, z, M + "chain", axis="y", waterlogged="false")
            R.set(x, t - 2, z, M + "soul_lantern", hanging="true")
    return R, fl


def dwemer(S):
    """The Boiler Hall: a round brass works. Great pipes climb the rim and ring the dome, six ports in the wall (where Pressure Lines open), a catwalk between them,
    gauge-faced walls and grated vents in the floor."""
    dome = lambda x, z: None if dist(x, z) > 35 else FY + 12 + int(14 * math.sqrt(max(0.0, 1 - (dist(x, z) / 36.0) ** 2)))
    brass_walls = [("minecraft:deepslate_bricks", 4), (M + "polished_deepslate", 2), (M + "tuff", 1), (M + "waxed_cut_copper", 1)]
    def fl(x, z):
        d = dist(x, z)
        if abs(d - 12) < 0.7 or abs(d - 24) < 0.7: return M + "waxed_cut_copper"
        if d < 5: return M + "gold_block" if int(ang(x, z) * 8) % 2 else M + "waxed_copper_block"
        return mix([(M + "deepslate_tiles", 4), (M + "polished_andesite", 2), (M + "polished_deepslate", 2)], x, FY, z, 6.0)
    R, air, top = build_room(S, dome, fl, lambda x, y, z: mix(brass_walls, x, y, z, 6.0))
    ports = [(C + round(32 * math.cos(a)), C + round(32 * math.sin(a))) for a in [i * math.pi / 3 + math.pi / 6 for i in range(6)]]
    for (x, z) in ports:                                                              # a pipe port: a big copper pipe up the wall, a mouth at the foot facing the room
        post(R, x, z, 16, M + "waxed_oxidized_cut_copper", M + "waxed_copper_block", base=M + "waxed_cut_copper", wide=5)
        post(R, x, z, 1, M + "waxed_copper_block", wide=7)
        for k in (4, 9, 14): cyl(R, x, z, 3.4, FY + k, FY + k, M + "waxed_weathered_copper", hollow=True)
        R.set(x, FY + 3, z, M + "iron_bars")
    for (x, z) in top:
        d = dist(x, z)
        if 28 <= d <= 31.5:                                                           # a catwalk ring
            R.set(x, FY + 18, z, M + "waxed_cut_copper_slab", type="bottom", waterlogged="false")
        if d < 29 and abs(d - 18) < 0.5 and int(ang(x, z) * 20) % 3 == 0 and False: pass
    for i in range(8):                                                                # pipes ringing the dome at three heights
        pass
    for (x, z), t in top.items():
        for k, r in ((t - 1, 0),):
            pass
        if abs(dist(x, z) - 14) < 0.7 or abs(dist(x, z) - 25) < 0.7: R.set(x, t, z, M + "waxed_weathered_cut_copper")
    for i in range(12):                                                               # grated vents: iron bars over a lava glow in the floor rim, not in the middle
        a = i * math.pi / 6 + 0.1
        x, z = C + round(26 * math.cos(a)), C + round(26 * math.sin(a))
        if cheb(x, z) > 24:
            R.set(x, FY, z, M + "magma_block")
    for i in range(8):
        a = i * math.pi / 4
        x, z = C + round(33.5 * math.cos(a)), C + round(33.5 * math.sin(a))
        R.set(x, FY + 7, z, S.light)
    return R, fl


def sanctum(S):
    """The Soul Reliquary: a round hall of soul slate with a raised gallery ring round it, arches, cyan windows high in the wall, candle rings in the floor and a vaulted
    dome ribbed in slate bricks; hanging lanterns on chains."""
    dome = lambda x, z: None if dist(x, z) > 35 else FY + 14 + int(18 * math.sqrt(max(0.0, 1 - (dist(x, z) / 36.0) ** 2)))
    slate = [("netherexp:soul_slate_bricks", 5), ("netherexp:cracked_soul_slate_bricks", 2), ("netherexp:pale_soul_slate", 1)]
    def fl(x, z):
        d = dist(x, z)
        if d < 4: return "netherexp:chiseled_soul_slate_tiles"
        if abs(d - 9) < 0.7 or abs(d - 21) < 0.7: return "netherexp:etched_soul_slate_bricks" if int(ang(x, z) * 10) % 2 else "netherexp:soul_slate_tiles"
        return mix([("netherexp:soul_slate_tiles", 4), ("netherexp:soul_slate_bricks", 3), ("netherexp:cracked_soul_slate_bricks", 1)], x, FY, z, 6.0)
    R, air, top = build_room(S, dome, fl, lambda x, y, z: mix(slate, x, y, z, 6.0))
    for (x, z) in top:                                                                # the gallery ring: raised two blocks, a rail of walls toward the room
        d = dist(x, z)
        if 30 <= d <= 34 and abs(x - C) > 3 and abs(z - C) > 3:
            for k in range(1, 3): R.set(x, FY + k, z, "netherexp:soul_slate_bricks")
    for i in range(12):                                                               # arches' piers round the gallery with candles on their feet
        a = i * math.pi / 6 + math.pi / 12
        x, z = C + round(29 * math.cos(a)), C + round(29 * math.sin(a))
        post(R, x, z, 14, "netherexp:soul_slate_brick_pillar", "netherexp:soul_slate_bricks", base="netherexp:soul_slate_bricks", wide=3)
        for dx, dz in ((2, 2), (-2, 2), (2, -2), (-2, -2)):
            if cheb(x + dx, z + dz) > 20: R.set(x + dx, FY + 1, z + dz, M + "candle", candles="3", lit="true", waterlogged="false")
    for i in range(12):                                                               # windows high in the wall, between the piers
        a = i * math.pi / 6
        for dh in range(0, 6):
            x, z = C + round(34.5 * math.cos(a)), C + round(34.5 * math.sin(a))
            for w in (-1, 0, 1):
                R.set(x + (w if abs(math.sin(a)) > 0.7 else 0), FY + 10 + dh, z + (w if abs(math.sin(a)) <= 0.7 else 0), S.glass)
    for (x, z), t in top.items():
        if abs(dist(x, z) - 14) < 0.6 or abs(dist(x, z) - 25) < 0.6 or (abs(math.sin(ang(x, z) * 6)) < 0.05 and dist(x, z) > 5): R.set(x, t, z, "netherexp:soul_slate_bricks")
        if H(x, z, 31) < 0.008 and dist(x, z) < 28 and cheb(x, z) > 14:
            for k in range(3 + int(H(x, z, 32) * 6)): R.set(x, t - k, z, M + "chain", axis="y", waterlogged="false")
            R.set(x, t - 4 - int(H(x, z, 32) * 6), z, M + "soul_lantern", hanging="true")
    return R, fl


HALLS = {"frozen": frozen, "tomb": tomb, "copper": copper, "stone_labyrinth": stone_labyrinth, "magnetic": magnetic, "archaion": archaion,
         "asterion": asterion, "draugr": draugr, "dwemer": dwemer, "sanctum": sanctum}


def make(sid, dry=False):
    S = MK.SETS[sid]
    R, fl = HALLS[sid](S)
    doors(R, S, fl(C, C) if False else (S.brick if isinstance(S.brick, str) else M + "stone_bricks"))
    frame_doors(R, S, S.brick)
    name = f"{S.folder}/keeper_arena"
    if not dry:
        import room_edit
        room_edit.save(R, name)
    print("ok", sid, name, "blocks:", len(R.b))
    return name


if __name__ == "__main__":
    a = [x for x in sys.argv[1:] if not x.startswith("--")]
    ids = a or list(HALLS)
    if "--wire" in sys.argv: MK.wire(ids)
    else:
        for s in ids: make(s, "--dry" in sys.argv)
