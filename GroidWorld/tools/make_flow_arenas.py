"""The sets' arenas (docs/delve/FLOW.md), on the model of Archaion's final room: one great open floor, nothing on it to catch a boss or trap a player, no galleries and no second
level; what a room has to say it says on its walls, its floor's inlay and high overhead. Three sizes for each set, each drawn for that set:

    <set>/delve/flow_entrance.nbt  where a floor begins: 29 across, four ways out, a flat floor with nothing on it and no climb
    <set>/delve/flow_boss.nbt      the last floor's end room: 67 across or more, one way in
    <set>/delve/flow_guardian.nbt  a floor's end room: 45 across, one way in
    <set>/delve/flow_court.nbt     39 across, two ways through: a miniboss on the way on, or an optional boss when a branch ends in it
    <set>/delve/flow_court_b.nbt   35 across and round, two ways through: a second miniboss arena, so floors do not repeat one room
    <set>/delve/flow_court_c.nbt   45 across and square, three ways through, lower and wider: a third

    python tools/make_flow_arenas.py [set ...]              (from GroidWorld/)

The walk check passes each, and tools/room_meta.py measures what it holds; RoomMetaTest holds every set to it.
"""
import copy, math, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K
from delve_kit import Room
import make_boss_arenas as B
import port_flow

FACE = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}


class Look:
    """A set's arena in words: its shape, its stone, and what stands in its walls. {wall_at}: called for each cell of the wall band's face, every {bay}th cell."""
    def __init__(self, shape, mass, floor, inlay, rib, lamp, hang, wall_at=None, bay=6, band=None, ceiling=None, inlay2=None, over=None):
        self.shape, self.mass, self.floor, self.inlay, self.rib, self.lamp, self.hang = shape, mass, floor, inlay, rib, lamp, hang
        self.wall_at, self.bay, self.band, self.ceiling, self.inlay2, self.over = wall_at, bay, band or mass, ceiling or mass, inlay2 or inlay, over


def inside(shape, x, z, m, r):
    dx, dz = abs(x - m), abs(z - m)
    if shape == "round": return math.hypot(dx, dz) <= r
    if shape == "octagon": return dx <= r and dz <= r and dx + dz <= r * 1.45
    if shape == "chamfer": return dx <= r and dz <= r and dx + dz <= r * 1.8
    return dx <= r and dz <= r


def arena(look, palette, S, H, doors, seed, set_):
    """A hall {S} across and {H} high: floor block at y=1. {doors}: the faces with a way in; the first is the main one when there is only one."""
    R = Room(S, H, S, seed, 0, palette)
    for x in range(S):
        for y in range(H):
            for z in range(S): R.set(x, y, z, look.mass)
    m = S // 2
    r = m - 2
    for x in range(S):
        for z in range(S):
            if not inside(look.shape, x, z, m, r): continue
            R.set(x, 1, z, look.floor)
            for y in range(2, H - 2): R.air(x, y, z)
    # the floor's inlay: two rings and a cross, flush with the floor
    for x in range(S):
        for z in range(S):
            if not inside(look.shape, x, z, m, r): continue
            d = math.hypot(x - m, z - m)
            if abs(d - r * 0.72) < 0.6: R.set(x, 1, z, look.inlay)
            elif abs(d - r * 0.36) < 0.6: R.set(x, 1, z, look.inlay2)
            elif (x == m or z == m) and d > r * 0.36 and d < r * 0.72: R.set(x, 1, z, look.inlay2)
    edge = []                                                                                     # the wall's face, walked round: cells of the floor with wall behind them
    for x in range(S):
        for z in range(S):
            if inside(look.shape, x, z, m, r) and not all(inside(look.shape, x + a, z + b, m, r) for a, b in FACE.values()): edge.append((x, z))
    edge.sort(key=lambda p: math.atan2(p[1] - m, p[0] - m))
    # the wall's band and its ribs, every bay; a lamp in each bay at twice head height
    tall = H - 3
    for i, (x, z) in enumerate(edge):
        out = next(((a, b) for a, b in FACE.values() if not inside(look.shape, x + a, z + b, m, r)), (0, 0))
        wx, wz = x + out[0], z + out[1]
        if i % look.bay == 0:
            for y in range(1, tall + 1): R.set(wx, y, wz, look.rib)
            if look.wall_at: look.wall_at(R, wx, wz, out, i // look.bay, tall)
        elif i % look.bay == look.bay // 2:
            R.set(wx, min(9, tall - 2), wz, look.lamp)
            for y in (5, ): R.set(wx, y, wz, look.band)
    # overhead: ribs across the ceiling and lights hung high, clear of anything's head
    for k in (-1, 1):
        for t in range(S):
            for (x, z) in ((m + k * r // 2, t), (t, m + k * r // 2)):
                if inside(look.shape, x, z, m, r): R.set(x, H - 3, z, look.ceiling)
    hang_len = 2 if H < 18 else 4
    for a in range(8):
        lx, lz = round(m + r * 0.5 * math.cos(math.radians(45 * a))), round(m + r * 0.5 * math.sin(math.radians(45 * a)))
        if not inside(look.shape, lx, lz, m, r): continue
        top = H - 3
        while top >= 2 and not R.is_air(lx, top, lz): top -= 1
        for y in range(top, top - hang_len, -1): R.set(lx, y, lz, "chain")
        R.set(lx, top - hang_len, lz, look.hang, hanging="true")
    if look.over: look.over(R, m, H)
    # the ways in: a passage through the wall, five wide, framed, the floor running out to the face
    main = len(doors) == 1
    for f in doors:
        dx, dz = FACE[f]
        for k in range(0, S):
            x, z = m + dx * k, m + dz * k
            if not R.inside(x, 1, z): break
            if inside(look.shape, x, z, m, r): continue
            sx, sz = (1, 0) if dz else (0, 1)
            for w in range(-2, 3):
                R.set(x + sx * w, 1, z + sz * w, look.floor)
                for y in range(2, 6): R.air(x + sx * w, y, z + sz * w)
        R.door(f, m, 1, main=main)
    return R


def bays_niche(block, top=None):
    """A niche beside each rib: a block set back in the wall at head height."""
    def at(R, x, z, out, n, tall):
        R.set(x, 3, z, block)
        if top: R.set(x, 4, z, top)
    return at


CA = "cataclysm:"
X = "alexscaves:"
N = "netherexp:"
D = "dungeonnowloading:"
A = "groidcinematics:asterion_"


def _frozen_wall(R, x, z, out, n, tall):
    """Glacier breaking through the masonry: a run of blue and packed ice up every other rib."""
    if n % 2 == 0:
        for y in range(2, min(tall, 11)): R.set(x, y, z, "blue_ice" if y % 3 == 0 else "packed_ice")
    else:
        R.set(x, 2, z, "snow_block"); R.set(x, 3, z, "packed_ice")


def _frozen_over(R, m, H):
    """A crown of ice over the middle, hung from the roof, well above anything's reach."""
    for a in range(16):
        x, z = round(m + 7 * math.cos(math.radians(22.5 * a))), round(m + 7 * math.sin(math.radians(22.5 * a)))
        for y in range(H - 3, H - 5, -1): R.set(x, y, z, "blue_ice")


def _tomb_wall(R, x, z, out, n, tall):
    """A burial niche in every third bay, a gilded band in the rest."""
    if n % 3 == 0:
        R.set(x, 2, z, "chiseled_sandstone"); R.set(x, 3, z, "gold_block"); R.set(x, 4, z, "chiseled_sandstone")
    else:
        R.set(x, 4, z, "cut_red_sandstone")


def _tomb_over(R, m, H):
    for a in range(4):
        for k in range(0, 10):
            x, z = (m + k, m + k) if a == 0 else (m - k, m + k) if a == 1 else (m + k, m - k) if a == 2 else (m - k, m - k)
            R.set(x, H - 3, z, "cut_red_sandstone")


def _stone_wall(R, x, z, out, n, tall):
    """Old masonry: a coiling pillar in each rib, moss creeping from the floor."""
    for y in range(2, min(tall, 12)): R.set(x, y, z, D + "coiling_stone_pillar", axis="y")
    R.set(x, 2, z, "mossy_stone_bricks")


def _magnet_wall(R, x, z, out, n, tall):
    """The field's ribs: scrap and a charged node, poles by turns."""
    for y in range(2, min(tall, 10)): R.set(x, y, z, X + "scrap_metal_plate")
    R.set(x, 6, z, X + ("block_of_azure_neodymium" if n % 2 else "block_of_scarlet_neodymium"))


def _magnet_over(R, m, H):
    """A coil over the middle."""
    for a in range(24):
        x, z = round(m + 6 * math.cos(math.radians(15 * a))), round(m + 6 * math.sin(math.radians(15 * a)))
        R.set(x, H - 3, z, X + ("block_of_azure_neodymium" if a % 6 == 0 else "block_of_scarlet_neodymium" if a % 6 == 3 else "scrap_metal"))


def _toxic_wall(R, x, z, out, n, tall):
    """The plant's bays: scaffold up the rib, a waste drum and warning plate every third."""
    for y in range(2, min(tall, 12)): R.set(x, y, z, X + "rusty_scrap_metal")
    if n % 3 == 0:
        R.set(x, 3, z, X + "hazmat_warning_block"); R.set(x, 4, z, X + "hazmat_block")


MB = "groidcinematics:mb_"


def _dwemer_wall(R, x, z, out, n, tall):
    """Dwemer works: a riser of metal pipe in each rib, a geared housing at its head, Dwemer metal at its foot."""
    R.set(x, 2, z, MB + "dwemer_metal_block")
    for y in range(3, min(tall, 11)): R.set(x, y, z, MB + "dwemer_metal_pipe")
    if n % 2 == 0: R.set(x, min(tall, 11), z, MB + "dwemer_metal_pipe_gear", facing="up")


def _draugr_wall(R, x, z, out, n, tall):
    """A barrow's ribs: burial niches in every other bay, a skull on the slab, deathbell at the foot."""
    R.set(x, 2, z, "mossy_stone_bricks")
    if n % 2 == 0:
        ox, oz = out
        R.air(x, 4, z); R.air(x, 5, z); R.set(x, 3, z, "stone_brick_slab", type="top"); R.set(x, 4, z, "skeleton_skull", rotation=0)
        R.set(x + ox, 4, z + oz, "cobblestone"); R.set(x + ox, 5, z + oz, "cobblestone")


def _copper_wall(R, x, z, out, n, tall):
    """The furnace ring: a band of copper and a mouth of lava behind bars in every other bay."""
    R.set(x, 3, z, "waxed_cut_copper")
    if n % 2 == 0:
        ox, oz = out
        R.set(x, 5, z, "iron_bars"); R.set(x + ox, 5, z + oz, "lava"); R.set(x + ox * 2, 5, z + oz * 2, "polished_deepslate")
        R.set(x + ox, 4, z + oz, "polished_deepslate"); R.set(x + ox, 6, z + oz, "polished_deepslate")


def _sanctum_wall(R, x, z, out, n, tall):
    R.set(x, 3, z, N + "chiseled_soul_slate_tiles"); R.set(x, 4, z, N + "soul_glass")


def _keep_wall(R, x, z, out, n, tall):
    R.set(x, 3, z, "chiseled_deepslate"); R.set(x, 4, z, "sculk_catalyst" if n % 3 == 0 else "chiseled_deepslate")


def _asterion_wall(R, x, z, out, n, tall):
    for y in range(2, min(tall, 10)): R.set(x, y, z, A + "polished_mazesteel")


LOOKS = {
    "frozen": (Look("round", "stone_bricks", CA + "stone_tiles", "packed_ice", CA + "chiseled_stone_brick_pillar", "soul_lantern", "soul_lantern", _frozen_wall, 7, "packed_ice", "packed_ice", "blue_ice", _frozen_over), "make_frozen_rooms", "FRZ", "frozen/delve"),
    "tomb": (Look("square", "cut_sandstone", "smooth_sandstone", "cut_red_sandstone", "chiseled_sandstone", "ochre_froglight", "soul_lantern", _tomb_wall, 6, "gold_block", "cut_sandstone", "gold_block", _tomb_over), "make_tomb_rooms", "TOMB", "tomb/delve"),
    "stone_labyrinth": (Look("octagon", "stone_bricks", "cobblestone", "chiseled_stone_bricks", "stone_bricks", "lantern", "lantern", _stone_wall, 6, "cracked_stone_bricks", "mossy_stone_bricks", "polished_andesite"), "make_stone_labyrinth_rooms", "SL", "stone_labyrinth/delve"),
    "magnetic": (Look("round", X + "galena", X + "galena_bricks", X + "scrap_metal_plate", X + "packed_galena", X + "energized_galena_neutral", "lantern", _magnet_wall, 8, X + "scrap_metal", X + "scrap_metal_plate", X + "energized_galena_azure", _magnet_over), "make_magnetic_rooms", "MAG", "magnetic/delve"),
    "toxic": (Look("chamfer", "stone_bricks", X + "cinder_block", X + "rusty_scrap_metal_plate", X + "rusty_scrap_metal", X + "radrock_uranium_ore", "lantern", _toxic_wall, 6, "cracked_stone_bricks", X + "radrock", X + "hazmat_warning_block"), "make_toxic_rooms", "TOX", "toxic/delve"),
    "copper": (Look("round", "deepslate_bricks", "polished_deepslate", "waxed_cut_copper", "deepslate_tiles", "redstone_lamp", "lantern", _copper_wall, 7, "waxed_exposed_cut_copper", "polished_deepslate", "waxed_weathered_cut_copper"), "make_copper_rooms", "CU", "copper/delve"),
    "sanctum": (Look("octagon", N + "soul_slate_bricks", N + "soul_slate_tiles", N + "chiseled_soul_slate_tiles", N + "soul_slate_brick_pillar", N + "soul_glass", "soul_lantern", _sanctum_wall, 7, N + "soul_slate", N + "soul_slate", N + "soul_slate_bricks"), "make_sanctum_rooms", "SAN", "sanctum/delve"),
    "archaion": (Look("chamfer", "deepslate_bricks", "polished_deepslate", "deepslate_tiles", "chiseled_deepslate", "sculk_catalyst", "soul_lantern", _keep_wall, 7, "cracked_deepslate_bricks", "deepslate_tiles", "chiseled_deepslate"), "make_keep_rooms", "KEEP", "archaion/delve"),
    "dwemer": (Look("square", "stone_bricks", "smooth_stone", MB + "dwemer_metal_block", "chiseled_stone_bricks", "lantern", "lantern", _dwemer_wall, 7, "polished_andesite", "stone_bricks", "polished_andesite"), "make_mebahel_rooms", "DWEMER", "dwemer/delve"),
    "draugr": (Look("octagon", "stone_bricks", "cobblestone", "mossy_cobblestone", "chiseled_stone_bricks", "soul_lantern", "soul_lantern", _draugr_wall, 6, "mossy_stone_bricks", "cracked_stone_bricks", "mossy_stone_bricks"), "make_mebahel_rooms", "DRAUGR", "draugr/delve"),
    "asterion": (Look("octagon", A + "ancient_bricks", A + "ancient_stone", A + "polished_mazesteel", A + "mazesteel_bricks", A + "greek_fire_lantern", A + "greek_fire_lantern", _asterion_wall, 7, A + "ancient_mossy_bricks", A + "ancient_bricks", A + "mazesteel_bricks"), "make_asterion_rooms", "AST", "asterion/delve"),
}
SIZES = {
    "frozen": 75, "tomb": 69, "stone_labyrinth": 67, "magnetic": 73, "toxic": 71, "copper": 73, "dwemer": 71, "draugr": 69,
}


def build(set_):
    look, mod, pal, folder = LOOKS[set_]
    palette = getattr(__import__(mod), pal)
    out = []
    plans = [("flow_entrance", 29, 12, ["south", "north", "west", "east"], 10), ("flow_guardian", 45, 17, ["south"], 11), ("flow_court", 39, 14, ["south", "north"], 12),
             ("flow_court_b", 35, 13, ["west", "east"], 14, "round"), ("flow_court_c", 45, 12, ["south", "north", "west"], 15, "square")]
    if set_ in SIZES: plans.insert(0, ("flow_boss", SIZES[set_], 28, ["south"], 13))
    for name, S, H, doors, seed, *shape in plans:
        lk = look
        if shape:                                                                                  # the same set's stone, another floor plan
            lk = copy.copy(look)
            lk.shape = shape[0]
        R = arena(lk, palette, S, H, doors, seed, set_)
        K.auto_markers(R, n=8)
        K.check(R, f"{set_}/{name}", min_reach=0.85, max_open=1.0, show=("flat", "quiet"))
        port_flow.glow(R, level=14, step=8)
        R.write(folder, name)
        out.append(name)
    return out


if __name__ == "__main__":
    for s in sys.argv[1:] or list(LOOKS): build(s)
