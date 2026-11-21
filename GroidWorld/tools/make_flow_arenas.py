"""The sets' arenas (docs/delve/FLOW.md), on the model of Archaion's final room: one great open floor in the middle, nothing on it to catch a boss or trap a player.
Since 2026-11-12 (docs/delve/GRAND_ROOMS.md, "Arenas") the floor no longer runs flat to the wall: a terrace rings it, two to four blocks up, reached by stair
ramps (top step flush), with broken pillars and the set's rubble on it, so a fight has high ground, cover and a way round. The cave sets (Toxic, Magnetic) have
rough rock for walls instead of masonry. What a room has to say it says on its walls, its floor's inlay and high overhead. Sizes for each set:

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
    def __init__(self, shape, mass, floor, inlay, rib, lamp, hang, wall_at=None, bay=6, band=None, ceiling=None, inlay2=None, over=None,
                 stair=None, rubble=(), pillar=None, patch=None, rough=False):
        self.shape, self.mass, self.floor, self.inlay, self.rib, self.lamp, self.hang = shape, mass, floor, inlay, rib, lamp, hang
        self.wall_at, self.bay, self.band, self.ceiling, self.inlay2, self.over = wall_at, bay, band or mass, ceiling or mass, inlay2 or inlay, over
        self.stair, self.rubble, self.pillar, self.patch, self.rough = stair, rubble, pillar or rib, patch, rough


def inside(shape, x, z, m, r):
    if callable(shape): return shape(x, z)
    dx, dz = abs(x - m), abs(z - m)
    if shape == "round": return math.hypot(dx, dz) <= r
    if shape == "octagon": return dx <= r and dz <= r and dx + dz <= r * 1.45
    if shape == "chamfer": return dx <= r and dz <= r and dx + dz <= r * 1.8
    return dx <= r and dz <= r


def _cave_shape(m, r, seed, half=0):
    """Rock, not masonry: the wall's line wanders in and out up to three blocks, never past the round {r}."""
    rng = __import__("random").Random(seed)
    waves = [(rng.uniform(0, 6.3), k, rng.uniform(0.6, 1.4)) for k in (3, 5, 8)]
    def f(x, z):
        a = math.atan2(z - m, x - m)
        bump = sum(w * (0.5 + 0.5 * math.sin(k * a + ph)) for ph, k, w in waves) / 3.4 * amp
        return math.hypot(x - m, z - m) <= r - bump
    amp = max(0.0, min(3.0, r - half * math.sqrt(2) - 0.5))                                      # rough only as far as the boss's square leaves room
    return f


def arena(look, palette, S, H, doors, seed, set_, rise=3, need=0, sym=False):
    """A hall {S} across and {H} high: floor block at y=1. {doors}: the faces with a way in; the first is the main one when there is only one.
    {rise}: the terrace round the open middle, in blocks (0: none)."""
    if look.rough:
        look = copy.copy(look)
        look.shape = _cave_shape(S // 2, S // 2 - 2, seed, (need + 2) / 2 if need else 0)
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
    if look.patch and not sym:                                                                    # the set's own ground breaking through the floor in patches
        import random as _r
        rng = _r.Random(seed * 7)
        for _ in range(S // 3):
            cx, cz, rr = rng.randrange(S), rng.randrange(S), rng.uniform(1.2, 2.8)
            for x in range(int(cx - rr), int(cx + rr) + 1):
                for z in range(int(cz - rr), int(cz + rr) + 1):
                    if math.hypot(x - cx, z - cz) <= rr and R.inside(x, 1, z) and inside(look.shape, x, z, m, r) and max(abs(x - m), abs(z - m)) > (need + 2) / 2:
                        R.set(x, 1, z, look.patch)                                                 # bad ground only off the open middle
    if rise: terrace(R, look, S, H, m, r, doors, rise, seed, need)
    if sym: mirrored(R, look, S, H, m, r)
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
    for a in range(8 if look.hang else 0):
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
                for y in range(2, 7): R.air(x + sx * w, y, z + sz * w)
        R.door(f, m, 1, main=main)
    return R



def mirrored(R, look, S, H, m, r):
    """The entrance's kit, the same in all four quarters (the owner: every start room was lopsided): a paired pillar and a low dais with steps on the
    diagonals, a lamp post by each doorway's side, nothing random."""
    d = round(r * 0.55)
    for sx in (-1, 1):
        for sz in (-1, 1):
            cx, cz = m + sx * d, m + sz * d
            for u in (-1, 0, 1):                                                                  # a 3x3 dais one block high, stairs climbing in from the middle
                for v in (-1, 0, 1):
                    R.set(cx + u, 2, cz + v, look.floor)
            if look.stair:
                for u in (-1, 0, 1):
                    R.set(cx + u, 2, cz - sz * 2, look.stair, facing="south" if sz > 0 else "north", half="bottom", shape="straight")
                for v in (-1, 0, 1):
                    R.set(cx - sx * 2, 2, cz + v, look.stair, facing="east" if sx > 0 else "west", half="bottom", shape="straight")
            for y in range(3, H - 3):
                R.set(cx, y, cz, look.pillar, **({"axis": "y"} if "pillar" in look.pillar else {}))
            R.set(cx, 3, cz, look.rib)
    for f, (dx, dz) in FACE.items():                                                              # a lamp each side of every doorway, inside the hall
        sx, sz = (1, 0) if dz else (0, 1)
        for w in (-3, 3):
            x, z = m + dx * (r - 2) + sx * w, m + dz * (r - 2) + sz * w
            for y in range(2, 5): R.set(x, y, z, look.rib)
            R.set(x, 5, z, look.lamp)


STAIR_FACE = {"north": "north", "south": "south", "west": "west", "east": "east"}


def terrace(R, look, S, H, m, r, doors, rise, seed, need=0):
    """The ring of high ground: every floor cell further out than about two thirds of the way to the wall is raised {rise}; a channel at each doorway keeps
    the way in level with the middle; two stair ramps a side climb to it (the top step flush with the terrace); broken pillars and the set's rubble on it."""
    import random as _r
    rng = _r.Random(seed * 13 + 5)
    ri = r * 0.64
    half = (need + 2) / 2 if need else 0                                                        # the square the room's boss needs stays level (Arena, RoomMetaTest)
    def ring(x, z):
        return inside(look.shape, x, z, m, r) and math.hypot(x - m, z - m) > (ri if not need else 0) and max(abs(x - m), abs(z - m)) > half
    chan = set()
    for f in doors:                                                                              # the way in stays at the middle's level
        dx, dz = FACE[f]
        sx, sz = (1, 0) if dz else (0, 1)
        for k in range(S):
            for w in range(-3, 4): chan.add((m + dx * k + sx * w, m + dz * k + sz * w))
    top = 1 + rise
    for x in range(S):
        for z in range(S):
            if ring(x, z) and (x, z) not in chan:
                for y in range(2, top): R.set(x, y, z, look.mass)
                R.set(x, top, z, look.floor)
    stair = look.stair
    # stairs on every side (beside the doorway's channel where there is one), climbing outward: they stand in the ring, never in the open middle
    for f in FACE:
        dx, dz = FACE[f]
        sx, sz = (1, 0) if dz else (0, 1)
        for w in (-3, 3):
            k_in = None
            for k in range(S):
                x, z = m + dx * k + sx * w, m + dz * k + sz * w
                if not R.inside(x, 1, z): break
                if ring(x, z):
                    k_in = k
                    break
            if k_in is None: continue
            for k in range(k_in, S):
                x, z = m + dx * k + sx * w, m + dz * k + sz * w
                if not R.inside(x, 1, z) or not inside(look.shape, x, z, m, r): break
                h = k - k_in + 1
                if h <= rise:
                    for y in range(2, 1 + h): R.set(x, y, z, look.mass)
                    if stair: R.set(x, 1 + h, z, stair, facing=f, half="bottom", shape="straight")
                    else: R.set(x, 1 + h, z, look.floor)
                    for y in range(2 + h, top + 4): R.air(x, y, z)                                  # cut into the terrace where there was no channel
                else:
                    for y in range(2, top): R.set(x, y, z, look.mass)
                    R.set(x, top, z, look.floor)
    # ramps: on each side, two, beside the axis; each climbs outward to the terrace (only where the open middle has room to spare)
    for f, (dx, dz) in (FACE.items() if not need else ()):
        sx, sz = (1, 0) if dz else (0, 1)
        for side in (-1, 1):
            off = side * max(5, round(ri * 0.55))
            # the first terrace cell going out along this line
            k0 = None
            for k in range(1, S):
                x, z = m + dx * k + sx * off, m + dz * k + sz * off
                if not R.inside(x, 1, z): break
                if ring(x, z) and (x, z) not in chan:
                    k0 = k
                    break
            if k0 is None or k0 - rise < 3: continue
            for w in (-1, 0, 1):
                for h in range(1, rise + 1):
                    k = k0 - (rise - h) - 1
                    x, z = m + dx * k + sx * (off + w), m + dz * k + sz * (off + w)
                    for y in range(2, 1 + h): R.set(x, y, z, look.mass)
                    if stair: R.set(x, 1 + h, z, stair, facing=f, half="bottom", shape="straight")
                    else: R.set(x, 1 + h, z, look.floor)
    # broken pillars and rubble on the terrace, clear of the ramps' heads and the channels
    mid = (ri + r) / 2
    n = max(6, int(2 * math.pi * mid / 9))
    for i in range(n):
        a = 2 * math.pi * (i + 0.5) / n
        x, z = round(m + mid * math.cos(a)), round(m + mid * math.sin(a))
        if not all(ring(x + u, z + v) and (x + u, z + v) not in chan for u in (0, 1) for v in (0, 1)): continue
        tall = H - 3 - top if rng.random() < 0.4 else rng.randint(2, 5)
        for u in (0, 1):
            for v in (0, 1):
                for y in range(top + 1, top + 1 + max(1, tall - (rng.random() < 0.3))): R.set(x + u, y, z + v, look.pillar, **({"axis": "y"} if "pillar" in look.pillar else {}))
        if tall < H - 3 - top and look.rubble:                                                  # what fell of it lies round its foot
            for _ in range(4):
                a2, d2 = rng.uniform(0, 6.3), rng.uniform(1.5, 3)
                xx, zz = round(x + 0.5 + d2 * math.cos(a2)), round(z + 0.5 + d2 * math.sin(a2))
                if ring(xx, zz) and (xx, zz) not in chan and R.is_air(xx, top + 1, zz): R.set(xx, top + 1, zz, rng.choice(look.rubble))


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
        for y in range(H - 3, H - 5 if H >= 14 else H - 4, -1): R.set(x, y, z, "blue_ice")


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
    """A cave, not a plant (docs/delve/GRAND_ROOMS.md, "Toxic"): the rock itself, uranium glowing in it, sulfur growing out of it, and now and then a pipe
    (a lightning rod) run up through the rock where the works once drained the cave."""
    ox, oz = out
    inward = {(1, 0): "west", (-1, 0): "east", (0, 1): "north", (0, -1): "south"}[(ox, oz)]
    for y in range(2, min(tall, 12)): R.set(x, y, z, X + "radrock")
    if n % 3 == 0:
        for y in range(2, min(tall, 11)): R.set(x, y, z, "lightning_rod", facing="up")
    else:
        fy = 2                                                                                     # the first air at the wall's foot (the terrace may stand there)
        while fy < tall and not R.is_air(x - ox, fy, z - oz): fy += 1
        if n % 3 == 1:
            R.set(x, fy + 2 + n % 3, z, X + "radrock_uranium_ore")
            R.set(x - ox, fy + 1, z - oz, X + "sulfur_cluster", facing=inward)
        else:
            R.set(x - ox, fy, z - oz, X + "sulfur_bud_large", facing="up")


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
    "magnetic": (Look("round", X + "galena", X + "galena", X + "scrap_metal_plate", X + "packed_galena", X + "energized_galena_neutral", "lantern", _magnet_wall, 8, X + "scrap_metal", X + "scrap_metal_plate", X + "energized_galena_azure", _magnet_over,
                      stair=X + "galena_stairs", rubble=[X + "scrap_metal", X + "galena_iron_ore", X + "galena_slab"], pillar=X + "packed_galena", patch=X + "galena_bricks", rough=True), "make_magnetic_rooms", "MAG", "magnetic/delve"),
    "toxic": (Look("round", X + "radrock", X + "radrock", X + "radrock_bricks", X + "radrock", X + "radrock_uranium_ore", None, _toxic_wall, 6, X + "radrock", X + "radrock", X + "radrock_bricks",
                   stair=X + "radrock_stairs", rubble=[X + "waste_drum", X + "rusty_scrap_metal", X + "sulfur_cluster", X + "radrock_slab"], pillar=X + "radrock_bricks", patch=X + "acidic_radrock", rough=True),
              "make_toxic_rooms", "TOX", "toxic/delve"),
    "copper": (Look("round", "deepslate_bricks", "polished_deepslate", "waxed_cut_copper", "deepslate_tiles", "redstone_lamp", "lantern", _copper_wall, 7, "waxed_exposed_cut_copper", "polished_deepslate", "waxed_weathered_cut_copper"), "make_copper_rooms", "CU", "copper/delve"),
    "sanctum": (Look("octagon", N + "soul_slate_bricks", N + "soul_slate_tiles", N + "chiseled_soul_slate_tiles", N + "soul_slate_brick_pillar", N + "soul_glass", "soul_lantern", _sanctum_wall, 7, N + "soul_slate", N + "soul_slate", N + "soul_slate_bricks"), "make_sanctum_rooms", "SAN", "sanctum/delve"),
    "archaion": (Look("chamfer", "deepslate_bricks", "polished_deepslate", "deepslate_tiles", "chiseled_deepslate", "sculk_catalyst", "soul_lantern", _keep_wall, 7, "cracked_deepslate_bricks", "deepslate_tiles", "chiseled_deepslate"), "make_keep_rooms", "KEEP", "archaion/delve"),
    "dwemer": (Look("square", "stone_bricks", "smooth_stone", MB + "dwemer_metal_block", "chiseled_stone_bricks", "lantern", "lantern", _dwemer_wall, 7, "polished_andesite", "stone_bricks", "polished_andesite"), "make_mebahel_rooms", "DWEMER", "dwemer/delve"),
    "draugr": (Look("octagon", "stone_bricks", "cobblestone", "mossy_cobblestone", "chiseled_stone_bricks", "soul_lantern", "soul_lantern", _draugr_wall, 6, "mossy_stone_bricks", "cracked_stone_bricks", "mossy_stone_bricks"), "make_mebahel_rooms", "DRAUGR", "draugr/delve"),
    "asterion": (Look("octagon", A + "ancient_bricks", A + "ancient_stone", A + "polished_mazesteel", A + "mazesteel_bricks", A + "greek_fire_lantern", A + "greek_fire_lantern", _asterion_wall, 7, A + "ancient_mossy_bricks", A + "ancient_bricks", A + "mazesteel_bricks"), "make_asterion_rooms", "AST", "asterion/delve"),
}
# the terrace's stairs and what lies on it, per masonry set (the cave sets give theirs above)
for _set, _stair, _rubble in [
    ("frozen", "stone_brick_stairs", ["packed_ice", "snow_block", "stone_brick_slab", "blue_ice"]),
    ("tomb", "smooth_sandstone_stairs", ["decorated_pot", "sandstone_slab", "chiseled_sandstone", "skeleton_skull"]),
    ("stone_labyrinth", "cobblestone_stairs", ["cobblestone_slab", "mossy_cobblestone", "cobweb", "mossy_stone_brick_slab"]),
    ("copper", "polished_deepslate_stairs", ["waxed_exposed_cut_copper_slab", "barrel", "chain", "waxed_cut_copper"]),
    ("sanctum", N + "soul_slate_tile_stairs", [N + "stacked_bones", N + "soul_slate_brick_slab", N + "wither_bone_block", "skeleton_skull"]),
    ("archaion", "polished_deepslate_stairs", ["cobbled_deepslate_slab", "sculk", "skeleton_skull", "cracked_deepslate_bricks"]),
    ("dwemer", "stone_brick_stairs", ["polished_andesite_slab", "chain", MB + "dwemer_metal_block", "stone_brick_slab"]),
    ("draugr", "cobblestone_stairs", ["mossy_cobblestone_slab", "cobweb", "skeleton_skull", "mossy_cobblestone"]),
    ("asterion", A + "ancient_stone_stairs", [A + "ancient_mossy_bricks", "cobweb", A + "ancient_bricks"]),
]:
    LOOKS[_set][0].stair, LOOKS[_set][0].rubble = _stair, _rubble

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
    NEED = {"flow_entrance": 0, "flow_guardian": 24, "flow_court": 24, "flow_court_b": 17, "flow_court_c": 24, "flow_boss": 36}   # Arena's clear squares
    for name, S, H, doors, seed, *shape in plans:
        lk = look
        if shape:                                                                                  # the same set's stone, another floor plan
            lk = copy.copy(look)
            lk.shape = shape[0]
        R = arena(lk, palette, S, H, doors, seed, set_, rise=0 if name == "flow_entrance" else 2 if H <= 12 else 4 if H >= 24 else 3, need=NEED[name], sym=name == "flow_entrance")
        K.auto_markers(R, n=8)
        K.check(R, f"{set_}/{name}", min_reach=0.85, max_open=1.0, show=("flat", "quiet"))
        port_flow.glow(R, level=14, step=8)
        R.write(folder, name)
        out.append(name)
    return out


if __name__ == "__main__":
    for s in sys.argv[1:] or list(LOOKS): build(s)
