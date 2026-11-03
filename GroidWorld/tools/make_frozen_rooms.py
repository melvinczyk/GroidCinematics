"""The memory delve's Frozen Prison: an ice-locked prison-fortress under a glacier, built by hand in the manner of L_Ender's Cataclysm's Frosted
Prison (docs/delve/frozen.md has the research and the roster).

    python3 tools/make_frozen_rooms.py [room ...] [--draft DIR]      (from GroidWorld/)

What the Frosted Prison does, read from inside it, and what these rooms keep to: stone-brick masonry with frosted bricks patched through it,
floors of stone tiles bordered and checkered with polished andesite, stone pillars in clusters and posts with chiseled pillars laid across
them as beams; cells about three wide and four high, stacked two storeys, fronted by black-steel bars between pillar posts; soul campfires
caged in black steel and soul lanterns hung on chains for light (low and cold); snow drifted in stepped heaps against the walls and laid
thin on ledges, icicles under every eave. Where the glacier broke in, packed and blue ice and snow push through the masonry. Spruce and
dark oak for everything a jailer built: cots, tables, racks, decks.

Every room is its own function with its coordinates chosen; variants (fn(1), ...) keep the shell and doorways and re-dress it. Traps are
the pack's own blocks fired by pulses (docs/DELVE_ROOMS.md). Writes src/main/resources/data/groidcinematics/structures/frozen/delve/.
"""
import argparse, os, sys

from delve_kit import Room, Palette, check, auto_markers

FOLDER = "frozen/delve"
CA = "cataclysm:"
LM = "legendary_monsters:"
FROST = CA + "frosted_stone_bricks"
BRICK = [("stone_bricks", 6), (FROST, 3), ("cracked_stone_bricks", 2)]
OLD = [("deepslate_bricks", 6), ("cracked_deepslate_bricks", 2), (FROST, 1)]           # the oldest, lowest masonry
TILE = [(CA + "stone_tiles", 7), ("polished_andesite", 2), ("cracked_stone_bricks", 1)]
PILLAR = CA + "stone_pillar"
BEAM = CA + "chiseled_stone_brick_pillar"
STEEL = CA + "black_steel_fence"
ICE = [("packed_ice", 6), ("blue_ice", 2), ("ice", 1)]
FRZ = Palette(
    wall=BRICK, floor=TILE, trim="polished_andesite", pillar=(PILLAR, {"axis": "y"}), stairs=CA + "frosted_stone_brick_stairs",
    slab=CA + "frosted_stone_brick_slab", rail=CA + "frosted_stone_brick_wall", bars="iron_bars", grate="spruce_slab", deck="spruce_planks",
    lamp="soul_lantern", hanging="soul_lantern", chain="chain",
    door=dict(pillar=(PILLAR, {"axis": "y"}), lintel=CA + "dungeon_block", final=CA + "stone_tiles", pool="frozen/delve"),
    markers={"melee": "white_concrete", "ranged": "light_gray_concrete", "skirmisher": "gray_concrete", "brute": "black_concrete",
             "flyer": "yellow_concrete", "support": "cyan_concrete"})
FACE = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}
OPP = {"north": "south", "south": "north", "west": "east", "east": "west"}


class FRoom(Room):
    """A Room whose walk check sees packed snow as the solid it is (room_check passes anything named *snow*: right for layers, wrong for
    snow blocks)."""
    def walk(self):
        saved = self.b
        self.b = {p: (("minecraft:stone", {}) if n == "minecraft:snow_block" else (n, pr)) for p, (n, pr) in saved.items()}
        try: return super().walk()
        finally: self.b = saved


def room(sx, sy, sz, seed, v, shell=BRICK):
    R = FRoom(sx, sy, sz, seed, v, FRZ)
    for x in range(sx):
        for y in range(sy):
            for z in range(sz): R.mix(x, y, z, shell)
    return R


# ---- the prison's parts ---------------------------------------------------------------------------------
def tiles(R, x0, z0, x1, z1, y, border=True):
    """A tiled floor: stone tiles, a polished andesite border round it, worn (cracked bricks, a little gravel)."""
    for x in range(min(x0, x1), max(x0, x1) + 1):
        for z in range(min(z0, z1), max(z0, z1) + 1):
            edge = border and (x in (x0, x1) or z in (z0, z1))
            k = (x * 7 + z * 13) % 17
            R.set(x, y, z, "polished_andesite" if edge else (CA + "stone_tiles" if k > 2 else ("cracked_stone_bricks" if k else "andesite")))


def post(R, x, z, y0, y1, cap=True):
    """A stone pillar post from y0 to y1, its top a chiseled pillar cap."""
    for y in range(y0, y1 + 1): R.set(x, y, z, PILLAR, axis="y")
    if cap: R.set(x, y1, z, BEAM, axis="y")


def beam(R, x0, z0, x1, z1, y):
    """A chiseled pillar laid on its side from (x0, z0) to (x1, z1) at y: the Frosted Prison's lintels and cross-beams."""
    ax = "x" if z0 == z1 else "z"
    for x in range(min(x0, x1), max(x0, x1) + 1):
        for z in range(min(z0, z1), max(z0, z1) + 1): R.set(x, y, z, BEAM, axis=ax)


def bars(R, cells, y0, y1, name=STEEL):
    """Black steel bars over [(x, z), ...] from y0 to y1 (a cell front, a cage)."""
    for (x, z) in cells:
        for y in range(y0, y1 + 1): R.set(x, y, z, name)


def lantern(R, x, y_top, z, n):
    """A soul lantern on {n} links of chain hung from the block over y_top."""
    for k in range(n): R.set(x, y_top - k, z, "chain", axis="y")
    R.set(x, y_top - n, z, "soul_lantern", hanging="true")


def brazier(R, x, y, z):
    """A soul campfire caged in black steel (the Frosted Prison's braziers): the fire at y, fences round it and posts at its corners."""
    R.set(x, y, z, "soul_campfire", lit="true", facing="north")
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)): R.set(x + dx, y, z + dz, STEEL)
    for dx, dz in ((1, 1), (-1, 1), (1, -1), (-1, -1)): R.set(x + dx, y, z + dz, STEEL); R.set(x + dx, y + 1, z + dz, STEEL)


def icicle(R, x, y_top, z, n, up=False):
    """A Cataclysm icicle {n} long hanging down from y_top (or standing up from it): base, middle, frustum, tip."""
    parts = {1: ["tip"], 2: ["frustum", "tip"], 3: ["base", "frustum", "tip"], 4: ["base", "middle", "frustum", "tip"]}[n]
    for k, t in enumerate(parts):
        y = y_top + k if up else y_top - k
        if R.is_air(x, y, z): R.set(x, y, z, CA + "pointed_icicle", thickness=t, vertical_direction="up" if up else "down")


def drift(R, x, y, z, h):
    """Snow drifted to {h} blocks at (x, z) over floor y, a thin layer on its top (h may be 0: the layer alone)."""
    for k in range(h): R.set(x, y + 1 + k, z, "snow_block")
    if R.is_air(x, y + 1 + h, z): R.set(x, y + 1 + h, z, "snow", layers=1 + (x + z) % 2)


def ice(R, x, y0, y1, z):
    """Glacier ice from y0 to y1 at (x, z): packed, blue and clear, by weight."""
    for y in range(y0, y1 + 1): R.mix(x, y, z, ICE)


def cot(R, x, y, z, along, v=0):
    """A prisoner's cot on floor y: two spruce slabs along {along} ('x' or 'z')."""
    dx, dz = (1, 0) if along == "x" else (0, 1)
    R.set(x, y + 1, z, "spruce_slab", type="bottom"); R.set(x + dx, y + 1, z + dz, "spruce_slab", type="bottom")


def shackles(R, x, y, z, facing):
    """Shackles on a wall: a chain hung from an iron trapdoor bracket set against the wall at head height (facing away from it)."""
    R.set(x, y + 2, z, "iron_trapdoor", facing=facing, half="top", open="true")
    R.set(x, y + 1, z, "chain", axis="y")


def frame(R, x0, z0, x1, z1, fy, top, step=4, skip=()):
    """Walls framed from inside: stone pillar posts on the inner face of the walls round (x0, z0)-(x1, z1) every {step} from floor fy to the
    ceiling at top, chiseled caps, and a band of upside-down frosted stairs (corbels) under the ceiling between them. {skip}: (x, z) cells
    kept clear (doorways, stairs)."""
    ring = [(x, z0) for x in range(x0, x1 + 1)] + [(x1, z) for z in range(z0 + 1, z1 + 1)] + \
           [(x, z1) for x in range(x1 - 1, x0 - 1, -1)] + [(x0, z) for z in range(z1 - 1, z0, -1)]
    for i, (x, z) in enumerate(ring):
        if any(abs(x - a) <= 1 and abs(z - b) <= 1 for a, b in skip) or not R.is_air(x, fy + 1, z): continue
        corner = x in (x0, x1) and z in (z0, z1)
        if corner or i % step == 0:
            post(R, x, z, fy + 1, top)
        else:
            out = (0, -1) if z == z0 else (0, 1) if z == z1 else (-1, 0) if x == x0 else (1, 0)
            f = {(0, -1): "south", (0, 1): "north", (-1, 0): "east", (1, 0): "west"}[out]
            if R.is_air(x, top, z): R.set(x, top, z, CA + "frosted_stone_brick_stairs", facing=OPP[f], half="top")


def terrain(R, rows, legend):
    """A drawn floor: one string per z row, one char per x; legend[c] = (floor y, top block or None for the shell's own, head room) or None for
    solid. The floor's top block is set and the head room above it carved."""
    for z, r in enumerate(rows):
        if len(r) != R.sx: raise SystemExit(f"row {z} is {len(r)} wide, not {R.sx}: {r!r}")
        for x, c in enumerate(r):
            d = legend.get(c)
            if d is None: continue
            fy, top, head = d
            if top: R.mix(x, fy, z, top)
            for y in range(fy + 1, min(R.sy - 1, fy + 1 + head)): R.air(x, y, z)


def connect(R):
    """Sets the connection states of fences, bars and walls from their neighbours, as the game would."""
    NONFULL = ("slab", "stairs", "trapdoor", "lantern", "chain", "campfire", "carpet", "candle", "skull", "head", "ladder", "button", "torch",
               "pot", "icicle", "spike", "door", "sign", "rod", "air", "snow", "lectern", "anvil", "grindstone", "cauldron", "chest", "bed",
               "jigsaw", "structure_block", "concrete", "web", "pressure_plate", "rail", "brewing", "hopper", "bell", "scaffolding", "_pane",
               "glass_pane", "lever", "flower", "sapling", "dripstone", "cluster", "bud", "lily", "vine", "axe", "fire")
    def kind(n):
        b = n.split(":")[-1]
        if b.endswith("_wall") and not any(w in b for w in ("torch", "sign", "banner", "head", "skull", "fan")): return "wall"
        if b.endswith("_bars") or b.endswith("_pane"): return "bars"
        if b.endswith("_fence"): return "fence"
        return None
    def full(n):
        b = n.split(":")[-1]
        return b == "snow_block" or b == "powder_snow" or not any(k in b for k in NONFULL) and kind(n) is None
    for (x, y, z), (n, pr) in list(R.b.items()):
        k = kind(n)
        if not k: continue
        sides = {}
        for f, (dx, dz) in FACE.items():
            m = R.get(x + dx, y, z + dz); km = kind(m)
            sides[f] = full(m) or (km is not None and (km == k or {k, km} == {"bars", "wall"}))
        if k == "wall":
            straight = (sides["north"] and sides["south"] and not sides["east"] and not sides["west"]) or \
                       (sides["east"] and sides["west"] and not sides["north"] and not sides["south"])
            above = R.get(x, y + 1, z)
            props = {f: ("low" if c else "none") for f, c in sides.items()}
            props["up"] = "false" if straight and kind(above) is None and not full(above) else "true"
        else:
            props = {f: ("true" if c else "false") for f, c in sides.items()}
        props["waterlogged"] = "false"
        R.b[(x, y, z)] = (n, props)


# ---- the rooms ----------------------------------------------------------------------------------------------
def cell_block(v=0):
    """The Cell Block: two storeys of cells down both long sides of a tall aisle, black steel between pillar posts, a jailer's gallery of spruce
    in front of each upper tier (a stair up at the west end of the north one and the east end of the south one) and a bridge across the
    aisle between them. The middle north cell is where the glacier broke in: its back wall is gone and the north way out runs through the
    ice. Braziers and a prisoners' cage in the aisle are the cover below; the galleries and the bridge are the high ground."""
    W, H, D = 23, 12, 17
    R = room(W, H, D, 701, v)
    # the aisle and the walkways under the galleries (z 5-11), open to y 10 over the aisle (z 7-9), 3 high under the galleries
    R.carve(1, 2, 5, 21, 4, 11); R.carve(1, 5, 7, 21, 10, 9); R.carve(1, 6, 5, 21, 8, 11)
    tiles(R, 1, 5, 21, 11, 1, border=False)
    for x in range(1, 22): R.set(x, 1, 8, "polished_andesite" if x % 4 else CA + "stone_tiles")            # the drain line down the aisle
    for x in (2, 6, 10, 14, 18): R.set(x, 1, 8, "packed_ice")
    # the galleries: a spruce deck at y 5 over z 5-6 (north, from x 5) and z 10-11 (south, west of the stair and its east landing)
    for x in range(1, 22):
        for z in (5, 6, 10, 11):
            if (z <= 6 and x >= 5) or (z >= 10 and (x <= 14 or x >= 19)): R.set(x, 5, z, "spruce_planks" if (x + z) % 5 else "stripped_spruce_log", axis="x")
    for x in (5, 9, 13, 17, 21):                                                                        # posts under the gallery edges
        post(R, x, 6, 2, 4, cap=False); R.set(x, 4, 7, "spruce_stairs", facing="north", half="top") if R.is_air(x, 4, 7) else None
    for x in (1, 5, 9, 13, 19, 21):
        if x <= 14 or x >= 19:
            post(R, x, 10, 2, 4, cap=False); R.set(x, 4, 9, "spruce_stairs", facing="south", half="top") if R.is_air(x, 4, 9) else None
    for x in range(5, 22):                                                                              # gallery rails: spruce fence on the aisle side
        if x not in (10, 11, 12): R.set(x, 6, 6, "spruce_fence") if R.is_air(x, 6, 6) else None
    for x in list(range(1, 15)) + [19, 20, 21]:
        if x not in (10, 11, 12): R.set(x, 6, 10, "spruce_fence")
    R.flight(1, 5, "east", 1, 5, width=2, name="spruce_stairs")                                        # north stair: x 1-4 rising east to the deck at x 5
    R.flight(15, 11, "east", 1, 5, width=2, name="spruce_stairs")                                      # south stair: x 15-18 rising east to the landing at x 19
    for x in (10, 11, 12): R.set(x, 5, 7, "spruce_slab", type="top"); R.set(x, 5, 8, "spruce_planks"); R.set(x, 5, 9, "spruce_slab", type="top")
    for z in (7, 8, 9): R.set(10, 6, z, "chain", axis="y") if z != 8 else None; R.set(12, 6, z, "chain", axis="y") if z != 8 else None
    beam(R, 10, 7, 10, 9, 9); beam(R, 12, 7, 12, 9, 9)
    for (x, z) in ((10, 7), (10, 9), (12, 7), (12, 9)): R.set(x, 7, z, "chain", axis="y"); R.set(x, 8, z, "chain", axis="y")
    # the cells: posts at x 3, 7, 11, 15, 19; north cells z 1-3 behind fronts at z 4, south cells z 13-15 behind fronts at z 12; two tiers
    for tier, fy in ((0, 1), (1, 5)):
        for xs in ((4, 6), (8, 10), (12, 14), (16, 18)):
            for (z0, z1, fz, back) in ((1, 3, 4, 0), (13, 15, 12, 16)):
                R.carve(xs[0], fy + 1, z0, xs[1], fy + 3, z1)
                for x in range(xs[0], xs[1] + 1):
                    for z in range(z0, z1 + 1): R.set(x, fy, z, CA + "stone_tiles" if (x + z) % 3 else "polished_andesite")
                door = xs[0] + 1 if (xs[0] + tier + fz) % 2 else xs[1]                                    # the open cell door
                bars(R, [(x, fz) for x in range(xs[0], xs[1] + 1) if x != door], fy + 1, fy + 3)
                R.air(door, fy + 1, fz); R.air(door, fy + 2, fz); R.set(door, fy + 3, fz, STEEL)
            for x in (3, 7, 11, 15, 19):
                for fz in (4, 12): post(R, x, fz, fy + 1, fy + 3)
        beam(R, 3, 4, 19, 4, fy + 4) if tier == 0 else None
        beam(R, 3, 12, 19, 12, fy + 4) if tier == 0 else None
    for x in range(1, 22):                                                                              # the top band over the upper cells
        R.set(x, 9, 4, BEAM, axis="x"); R.set(x, 9, 12, BEAM, axis="x")
    for x in (3, 7, 11, 15, 19):                                                                        # cross beams over the aisle
        beam(R, x, 5, x, 11, 10)
    # the broken cell: the middle north cell's back wall gone, glacier ice pushing in round the north way out
    R.door("north", 9, 1)
    for (x, y, z) in ((7, 2, 1), (7, 3, 1), (7, 4, 1), (11, 2, 1), (11, 3, 1), (11, 4, 2), (7, 4, 2), (8, 4, 3), (10, 4, 1), (7, 5, 0), (11, 5, 0)):
        ice(R, x, y, y, z)
    for (x, z, h) in ((8, 3, 0), (10, 3, 1), (10, 2, 0), (8, 2, 0)): drift(R, x, 1, z, h)
    icicle(R, 9, 4, 3, 1); icicle(R, 8, 4, 1, 1)
    # the aisle: braziers, the prisoners' cage, a table, barrels
    brazier(R, 5, 2, 8); brazier(R, 17, 2, 8)
    bars(R, [(9, 7), (9, 9), (13, 7), (13, 9)], 2, 3)                                               # the cage: black steel corners, iron bars between,
    bars(R, [(10, 7), (11, 7), (12, 7), (10, 9), (12, 9), (9, 8), (13, 8)], 2, 3, "iron_bars")         # its door (11, 9) open
    if v == 0:
        R.set(11, 2, 8, "skeleton_skull", rotation=4); R.set(10, 2, 8, "snow", layers=2); R.set(12, 2, 9, "chain", axis="x")
        R.set(15, 2, 6, "barrel", facing="up"); R.set(16, 2, 6, "barrel", facing="up"); R.set(15, 3, 6, "soul_lantern")
        R.set(7, 2, 10, "spruce_planks"); R.set(7, 2, 11, "spruce_stairs", facing="north")                  # the jailer's table and stool
        R.set(20, 2, 6, "grindstone", face="floor", facing="north"); R.set(2, 2, 10, "cauldron")
    else:
        R.set(11, 2, 8, "skeleton_skull", rotation=9)
        R.set(10, 2, 8, "packed_ice"); R.set(12, 2, 8, "snow", layers=3)
        R.set(15, 2, 10, "barrel", facing="up"); R.set(16, 2, 10, "barrel", facing="up"); R.set(16, 3, 10, "barrel", facing="up")
        R.set(7, 2, 6, "anvil", facing="east"); R.set(2, 2, 7, "barrel", facing="up"); R.set(20, 2, 10, "cauldron")
    # the cells' furnishings (by variant): a cot on its back wall, shackles, a bucket, a candle; some drifted with snow, one iced
    cells = [(xs, z0, fy) for fy in (1, 5) for xs in ((4, 6), (8, 10), (12, 14), (16, 18)) for z0 in (1, 13) if not (xs == (8, 10) and z0 == 1 and fy == 1)]
    for i, ((x0, x1), z0, fy) in enumerate(cells):
        back, facing = (z0, "south") if z0 == 1 else (z0 + 2, "north")
        k = (i * 5 + v * 3) % 7
        if k in (0, 3, 5): cot(R, x0, fy, back, "x")
        if k in (1, 4): shackles(R, x0 + 1, fy + 1, back, facing)
        if k == 2: drift(R, x1, fy, back, 1); drift(R, x1 - 1, fy, back, 0); drift(R, x1, fy, back + (1 if z0 == 1 else -1), 0)
        if k == 6: ice(R, x0, fy + 1, fy + 2, back); ice(R, x0 + 1, fy + 1, fy + 1, back); icicle(R, x1, fy + 3, back, 1)
        if k in (3, 5): R.set(x1, fy + 1, back, "cauldron")
        if k in (0, 4): R.set(x1, fy + 1, back, "candle", candles=1 + k % 3, lit="true")
        if k == 5: R.set(x0 + 1, fy + 1, back + (1 if z0 == 1 else -1), "skeleton_skull", rotation=k)
    # light: lanterns hung from the cross beams, candles on the galleries' posts
    for (x, z) in ((7, 8), (15, 8)): lantern(R, x, 9, z, 2)
    lantern(R, 3, 9, 8, 3); lantern(R, 19, 9, 8, 3)
    for (x, z) in ((9, 6), (17, 6), (5, 10), (13, 10)): R.set(x, 5, z, "spruce_planks") if R.is_air(x, 5, z) else None
    for (x, z, y) in ((2, 0, 10), (20, 16, 10), (1, 7, 9), (21, 9, 9)): icicle(R, x, y, z, 1)
    for (x, z) in ((4, 7), (8, 9), (14, 7), (18, 9), (6, 9), (16, 7)): icicle(R, x, 10, z, 1 + (x + z) % 2)
    R.door("west", 8, 1); R.door("east", 11, 5)
    for (x, y, z, w) in ((7, 6, 5, "ranged"), (16, 6, 11, "ranged"), (11, 6, 8, "ranged"), (14, 2, 8, "melee"), (7, 2, 8, "melee"),
                         (20, 2, 8, "brute"), (5, 6, 11, "skirmisher")): R.marker(x, y, z, w)
    return R


GLACIER = [("packed_ice", 5), ("blue_ice", 2), ("stone", 3), ("snow_block", 1)]


def glaciate(R, x0, y0, z0, x1, y1, z1):
    """The glacier's own mass in a box (before carving): packed and blue ice through stone, a little snow."""
    for x in range(x0, x1 + 1):
        for y in range(y0, y1 + 1):
            for z in range(z0, z1 + 1): R.mix(x, y, z, GLACIER)


def post_lamp(R, x, y, z, h=2):
    """A spruce post {h} high on floor y with a soul lantern on top (the road's lamps)."""
    for k in range(1, h + 1): R.set(x, y + k, z, "spruce_fence")
    R.set(x, y + h + 1, z, "soul_lantern")


def glacier_gate(v=0):
    """The Glacier Gate (the floor's start): where the road under the glacier reaches the prison. The south half is the ice cave the road
    comes down, lamp posts along it, a sled left where it stuck; across the middle stands the prison's gate wall, its black-steel portcullis
    raised; behind it the gate terrace, a step up, with the guards' room (bunks, a table, the weapon rack, a brazier) behind a partition.
    Doors: the cave (south), the terrace (north, the way on, and east)."""
    W, Ht, D = 19, 11, 17
    R = room(W, Ht, D, 702, v)
    glaciate(R, 0, 0, 8, 18, 10, 16)
    rows = ["#" * 19, "####" + "s" * 11 + "####"] + ["##" + "s" * 15 + "##"] * 5 + ["#######sssss#######",
            "###" + "j" * 13 + "###", "##jjjjjiiiiijjjjj##", "##jjjiiiiiiiiijjj##", "###" + "i" * 13 + "###", "###" + "i" * 13 + "###",
            "####" + "i" * 11 + "####", "#####" + "i" * 9 + "#####", "#######iiiii#######", "#" * 19]
    terrain(R, rows, {"s": (3, TILE, 5), "j": (2, "snow_block", 5), "i": (1, "snow_block", 6)})
    # the gate wall: posts either side of the way, a beam over it, the portcullis raised into it
    post(R, 6, 7, 4, 7); post(R, 12, 7, 4, 7); beam(R, 6, 7, 12, 7, 8)
    for x in range(7, 12): R.set(x, 7, 7, STEEL); R.set(x, 8, 7, STEEL) if R.is_air(x, 8, 7) else None
    for x in range(7, 12): R.set(x, 3, 8, CA + "frosted_stone_brick_stairs", facing="north")
    for x in range(2, 17): R.set(x, 3, 7, "polished_andesite") if not R.is_air(x, 4, 7) else None
    # the cave: the road (gravel and packed snow) down the middle, lamp posts, the stuck sled, drifts and icicles
    for z in range(8, 16):
        for x in (8, 9, 10):
            y = H_of(R, x, z)
            if R.get(x, y, z) == "minecraft:snow_block": R.set(x, y, z, "gravel" if (x + z) % 3 else "packed_ice")
    for (x, y, z) in ((5, 1, 12), (13, 1, 12), (4, 2, 9), (14, 2, 9)): post_lamp(R, x, y, z)
    if v == 0:
        for (x, z) in ((11, 12), (11, 13)): R.set(x, 2, z, "spruce_slab", type="bottom")
        R.set(12, 2, 12, "spruce_fence"); R.set(12, 2, 13, "barrel", facing="up"); R.set(11, 3, 13, "chest", facing="west")
    else:
        R.set(7, 2, 13, "spruce_slab", type="bottom"); R.set(6, 2, 13, "spruce_slab", type="bottom"); R.set(6, 2, 12, "barrel", facing="up")
        R.set(12, 2, 11, "skeleton_skull", rotation=3); R.set(12, 2, 12, "snow", layers=2)
    for (x, z, h) in ((4, 11, 1), (14, 11, 1), (3, 10, 0), (15, 10, 0), (6, 14, 1), (12, 14, 0), (5, 13, 0)): drift(R, x, 1 if z > 10 else 2, z, h)
    for (x, z, n) in ((7, 10, 2), (11, 11, 3), (9, 13, 1), (5, 9, 2), (13, 9, 1), (8, 15, 1)): icicle(R, x, top_air(R, x, z), z, n)
    for (x, z) in ((3, 12), (15, 13)): ice(R, x, 2, 5, z)
    # the terrace: the guards' room west behind a partition, a table, bunks, the rack; braziers by the gate; crates east
    for z in range(1, 6): R.set(6, 4, z, BRICK[0][0]) if z not in (3,) else None
    for z in (1, 2, 4, 5): R.set(6, 5, z, BRICK[0][0])
    beam(R, 6, 1, 6, 5, 6)
    for z in (1, 2): cot(R, 2, 3, z, "x"); cot(R, 4, 3, z, "x") if z == 2 else None
    R.set(3, 4, 4, "spruce_planks"); R.set(4, 4, 4, "spruce_planks"); R.set(3, 5, 4, "soul_lantern"); R.set(5, 4, 5, "spruce_stairs", facing="west")
    R.set(2, 4, 5, "barrel", facing="up"); R.set(2, 5, 5, "barrel", facing="up")
    for z in (1, 2): R.set(5, 5, z, "iron_trapdoor", facing="west", half="top", open="true")
    for (x, z) in ((8, 5), (10, 5)): R.set(x, 4, z, "soul_campfire", lit="true", facing="north"); R.set(x, 5, z, STEEL); R.set(x, 6, z, STEEL)
    for (x, z) in ((14, 2), (15, 2), (14, 3)): R.set(x, 4, z, "barrel", facing="up")
    R.set(14, 5, 2, "barrel", facing="up"); R.set(16, 4, 5, "grindstone", face="floor", facing="west"); R.set(12, 4, 1, "anvil", facing="east")
    lantern(R, 9, 8, 3, 2); lantern(R, 4, 8, 3, 1)
    for x in range(7, 12): R.set(x, 3, 3, "polished_andesite")
    R.door("north", 9, 3, main=True); R.door("east", 4, 3); R.door("south", 9, 1)
    for (x, y, z, w) in ((9, 2, 12, "melee"), (6, 2, 10, "melee"), (13, 4, 4, "ranged"), (3, 4, 3, "brute")): R.marker(x, y, z, w)
    return R


def top_air(R, x, z):
    """The highest air block at (x, z) under the ceiling (where an icicle hangs from)."""
    y = R.sy - 2
    while y > 0 and not R.is_air(x, y, z): y -= 1
    return y


def warden_hall(v=0):
    """The Warden's Hall (the floor's guardian): the hall of judgement. A tall hall with a ledge-gallery all round three storeys up, climbed
    by stairs in the south corners; the warden's dais at the north with the black-steel seat between braziers; two rows of pillars down the
    hall carry beams; in the middle the floor has sunk over the cistern into a sheet of ice that breaks while the fight goes on. Shackles,
    stocks and cages along the gallery. One way in, from the south."""
    W, Ht, D = 25, 14, 25
    R = room(W, Ht, D, 703, v)
    G = "#" + "G" * 23 + "#"
    side = "#GG" + "f" * 19 + "GG#"
    dais = "#GG" + "f" * 5 + "d" * 9 + "f" * 5 + "GG#"
    gate = "#" + "G" * 10 + "fff" + "G" * 10 + "#"
    rows = ["#" * 25, G, G, dais, dais, dais, dais] + [side] * 15 + [gate, gate, "#" * 25]
    terrain(R, rows, {"f": (1, TILE, 11), "G": (6, TILE, 5), "d": (3, TILE, 9)})
    for x in (11, 13):                                                                                    # the entry under the south gallery: a vault
        for z in (22, 23):
            for y in range(5, 7): R.set(x, y, z, BEAM, axis="z") if y == 6 else None
    for z in (22, 23):
        for y in range(5, 13): R.set(12, y, z, BRICK[0][0]) if y >= 5 else None
        for x in (11, 13):
            for y in range(5, 13): R.mix(x, y, z, BRICK)
    tiles(R, 3, 3, 21, 21, 1)
    tiles(R, 8, 3, 16, 6, 3)
    frame(R, 3, 3, 21, 21, 1, 5, step=4, skip=[(12, 22)] + [(x, z) for x in (3, 21) for z in range(16, 21)] + [(x, 7) for x in range(10, 15)])
    R.flight(3, 20, "north", 1, 6, name=CA + "frosted_stone_brick_stairs"); R.flight(21, 20, "north", 1, 6, name=CA + "frosted_stone_brick_stairs")
    R.flight(10, 8, "north", 1, 3, width=5, name=CA + "frosted_stone_brick_stairs")
    # the gallery's rail: frosted walls on its lip, gaps where the stairs land
    for a in range(1, 24):
        for (x, z) in ((a, 2), (a, 22), (2, a), (22, a)):
            inner = 3 <= x <= 21 and 3 <= z <= 21
            if inner: continue
            for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                if 3 <= x + dx <= 21 and 3 <= z + dz <= 21 and R.is_air(x + dx, 6, z + dz) and R.is_air(x, 7, z):
                    if not (15 <= z <= 17 and x in (2, 22)): R.set(x, 7, z, CA + "frosted_stone_brick_wall")
                    break
    # the pillars: two rows, beams across the hall over them
    for x in (6, 18):
        for z in (9, 13, 17):
            post(R, x, z, 2, 11)
        beam(R, x, 8, x, 18, 12)
    for z in (9, 13, 17): beam(R, 3, z, 21, z, 12)
    # the dais: the warden's seat of black steel between braziers, a lectern of judgement, banners of chain
    R.set(12, 4, 4, CA + "black_steel_block"); R.set(12, 5, 3, CA + "black_steel_block"); R.set(12, 4, 3, CA + "black_steel_block")
    R.set(11, 4, 4, CA + "black_steel_wall"); R.set(13, 4, 4, CA + "black_steel_wall")
    for x in (9, 15): R.set(x, 4, 5, "soul_campfire", lit="true", facing="south"); R.set(x, 5, 5, STEEL)
    R.set(12, 4, 6, "lectern", facing="south")
    for x in (8, 16):
        for y in range(4, 9): R.set(x, y, 3, "chain", axis="y") if R.is_air(x, y, 3) else None
    # the sunk floor: a sheet of ice over the cistern in the middle, breaking in two waves
    for x in range(9, 16):
        for z in range(11, 18):
            R.set(x, 1, z, "ice" if (x + z) % 3 else "packed_ice"); R.set(x, 0, z, "water")
    for (x, z, at) in ((10, 12, 2), (14, 16, 3), (14, 12, 3), (10, 16, 2)) if v == 0 else ((12, 12, 2), (12, 16, 3), (10, 14, 3), (14, 14, 2)):
        R.event(x, 1, z, f"crumble r=1 depth=1 at={at}", base="minecraft:ice")
    for x in range(8, 17):
        for z in (10, 18): R.set(x, 1, z, "polished_andesite")
    # the gallery: stocks and cages, shackles on the walls, drifts in its corners; icicles along its lip
    for (x, z) in ((1, 5), (1, 11), (23, 7), (23, 13), (5, 1), (19, 1), (9, 23), (15, 23)):
        f = "east" if x == 1 else "west" if x == 23 else "south" if z == 1 else "north"
        shackles(R, x, 6, z, f)
    for (x, z) in ((2, 8), (22, 18)): bars(R, [(x, z)], 7, 8)
    for (x, z) in ((1, 1), (23, 1), (1, 23), (23, 23)): drift(R, x, 6, z, 1)
    for (x, z) in ((2, 1), (1, 2), (22, 23), (23, 22)): drift(R, x, 6, z, 0)
    for (x, z) in ((3, 6), (21, 10), (3, 14), (21, 18), (8, 2), (16, 22)): icicle(R, x, 11, z, 2)
    for (x, z) in ((10, 1), (14, 1)): R.set(x, 7, z, "barrel", facing="up")
    # the floor: braziers, a cage by the dais, crates; lanterns from the beams
    for (x, z) in ((7, 19), (17, 19)): R.set(x, 2, z, "soul_campfire", lit="true", facing="north"); R.set(x, 3, z, STEEL); R.set(x, 4, z, STEEL)
    bars(R, [(4, 7), (4, 8), (5, 7)], 2, 3); R.set(5, 2, 8, "skeleton_skull", rotation=6)
    for (x, z) in ((19, 7), (20, 7), (20, 8)): R.set(x, 2, z, "barrel", facing="up")
    for (x, z) in ((6, 11), (18, 11), (6, 15), (18, 15), (12, 9)): lantern(R, x, 11, z, 3)
    R.door("south", 12, 1, main=True)
    for (x, y, z, w) in ((12, 4, 5, "brute"), (5, 2, 12, "melee"), (19, 2, 14, "melee"), (2, 7, 12, "ranged"), (22, 7, 6, "ranged"),
                         (12, 7, 1, "ranged"), (12, 2, 20, "skirmisher")): R.marker(x, y, z, w)
    return R


def frozen_chapel(v=0):
    """The Frozen Chapel (the boss room): the prison's chapel where the glacier came through the east wall. A nave of tiles between rows of
    clustered pillars; the apse at the north raised three, the altar of black steel and the cold braziers; the west aisle half fallen in,
    its cell fronts bent; on the east the glacier itself, a slope of snow and ice terraces climbing north to a shelf over the nave, blue ice
    spires and great icicles. The fight has the nave, the aisle's cover, the apse and the glacier's high ground. One way in, from the south."""
    W, Ht, D = 31, 18, 31
    R = room(W, Ht, D, 704, v)
    glaciate(R, 22, 0, 0, 30, 17, 30)
    def kind(x, z):
        if x < 2 or x > 28 or z < 2 or z > 28: return "#"
        if (x < 4 or x > 26) and (z < 4 or z > 26): return "#"
        if z <= 8:
            if 10 <= x <= 20: return "#" if z == 2 and (x < 12 or x > 18) else "a"
            if 2 <= x <= 9: return "c"
            return "#"
        if x <= 7: return "w"
        if x <= 22: return "n"
        if z >= 21: return "3" if x == 23 else "4"
        if z >= 18: return "4" if x <= 24 else "5"
        if z >= 15: return "5" if x <= 25 else "6"
        if z >= 12: return "6" if x <= 26 else "7"
        return "7" if x <= 27 else "8"
    rows = ["".join(kind(x, z) for x in range(W)) for z in range(D)]
    leg = {"n": (2, TILE, 13), "w": (2, TILE, 7), "a": (5, TILE, 10), "c": (3, TILE, 6)}
    for k in range(3, 9): leg[str(k)] = (k, "snow_block" if k < 7 else "packed_ice", 15 - k)
    terrain(R, rows, leg)
    tiles(R, 8, 9, 22, 28, 2)
    tiles(R, 10, 3, 20, 8, 5)
    # stairs: nave -> apse (three, the width of the nave's middle), aisle and fallen vault
    R.flight(12, 10, "north", 2, 5, width=7, name=CA + "frosted_stone_brick_stairs")
    R.flight(5, 9, "north", 2, 3, width=3, name=CA + "frosted_stone_brick_stairs")
    for x in (10, 11, 19, 20): R.set(x, 5, 8, "polished_andesite")
    # the nave's clustered pillars and the beams over them
    for z in (11, 15, 19, 23, 27):
        for x in (8, 22):
            post(R, x, z, 3, 13); R.set(x + (1 if x == 8 else -1), 3, z, PILLAR, axis="y"); R.set(x + (1 if x == 8 else -1), 4, z, PILLAR, axis="y")
        beam(R, 8, z, 22, z, 14)
    beam(R, 8, 11, 8, 27, 14); beam(R, 22, 11, 22, 27, 14)
    # the apse: the altar of black steel, cold braziers either side, chains hung down the apse wall
    for x in range(13, 18): R.set(x, 6, 4, CA + "black_steel_block" if x in (13, 17) else "polished_andesite")
    R.set(15, 7, 4, "candle", candles=3, lit="true"); R.set(14, 6, 3, CA + "black_steel_wall"); R.set(16, 6, 3, CA + "black_steel_wall")
    for x in (11, 19): R.set(x, 6, 6, "soul_campfire", lit="true", facing="south"); R.set(x, 7, 6, STEEL); R.set(x, 8, 6, STEEL)
    for x in (12, 15, 18):
        for y in range(9, 14): R.set(x, y, 3, "chain", axis="y") if R.is_air(x, y, 3) else None
    # the west aisle: bent cell fronts, rubble of the fallen vault, a cell still standing
    for z in range(10, 28, 4):
        bars(R, [(2, z), (2, z + 1)], 3, 4)
        if (z // 4 + v) % 2: R.set(3, 3, z, "cobblestone"); R.set(3, 3, z + 1, CA + "frosted_stone_brick_slab", type="bottom")
    for (x, z) in ((4, 4), (5, 5), (7, 3), (3, 7), (8, 6)): R.set(x, 4, z, "cobblestone" if (x + z) % 2 else CA + "frosted_stone_bricks")
    for (x, z) in ((6, 4), (4, 6)): R.set(x, 4, z, CA + "frosted_stone_brick_stairs", facing="south")
    bars(R, [(2, 3), (2, 4), (2, 5)], 4, 5)
    # the glacier: blue ice spires, ice pushed through the nave's east pillars, drifts on its terraces, great icicles over the nave
    for (x, z, h) in ((26, 22, 4), (27, 17, 5), (24, 13, 3), (27, 10, 3)):
        top = H_of(R, x, z)
        for k in range(1, h + 1): R.set(x, top + k, z, "blue_ice" if k < h else "packed_ice")
    for (x, z) in ((23, 12), (23, 14), (24, 19), (25, 25)): drift(R, x, H_of(R, x, z), z, 1)
    for (x, z) in ((21, 13), (21, 18), (20, 25)): ice(R, x, 3, 4, z)
    for (x, z) in ((12, 14), (18, 20), (15, 24), (11, 22), (19, 13), (14, 18)): icicle(R, x, 14, z, 4 if (x + z) % 2 else 3)
    for (x, z) in ((9, 9), (21, 9)): lantern(R, x, 13, z, 4)
    for (x, z) in ((12, 17), (18, 17), (15, 22)): lantern(R, x, 13, z, 3)
    # the nave floor: a runner of andesite, candles at the pillars' feet, a toppled pew of spruce
    for z in range(10, 29): R.set(15, 2, z, "polished_andesite") if z % 3 else None
    for z in (12, 20): R.set(11, 3, z, "spruce_stairs", facing="north"); R.set(12, 3, z, "spruce_stairs", facing="north"); R.set(18, 3, z + 2, "spruce_slab", type="bottom"); R.set(19, 3, z + 2, "spruce_slab", type="bottom")
    for z in (15, 23): R.set(10, 3, z, "candle", candles=2, lit="true"); R.set(20, 3, z, "candle", candles=1, lit="true")
    R.door("south", 15, 2, main=True)
    for (x, y, z, w) in ((15, 6, 5, "brute"), (12, 3, 18, "melee"), (18, 3, 22, "melee"), (25, 7, 13, "ranged"), (5, 3, 15, "skirmisher"),
                         (25, 6, 18, "ranged"), (15, 3, 26, "melee")): R.marker(x, y, z, w)
    return R


STAIR = CA + "frosted_stone_brick_stairs"


def interrogation(v=0):
    """The Question Room (a miniboss): a sunken pit in the middle with the chair of black steel in it, chained, a drain and the tools round it;
    the floor round the pit two up, two cells off its south-west corner; an observers' gallery five up behind black steel along the north
    and east walls, reached by a stair at its south end. Doors: south and east on the floor, west on the gallery. Variant b: the chair is
    overturned, the cells' doors torn off and a drift has come in under the gallery."""
    W, Ht, D = 17, 10, 17
    R = room(W, Ht, D, 705, v)
    north = "#" + "5" * 15 + "#"
    floor = "#" + "2" * 13 + "55" + "#"
    pit = "#222" + "0" * 7 + "222" + "55#"
    rows = ["#" * 17, north, north, floor, floor, floor, pit, pit, pit, pit, pit, floor, floor, floor, floor, floor, "#" * 17]
    terrain(R, rows, {"5": (5, TILE, 3), "2": (2, TILE, 6), "0": (0, TILE, 8)})
    tiles(R, 1, 3, 13, 15, 2)
    R.carve(4, 1, 6, 10, 2, 10)
    tiles(R, 4, 6, 10, 10, 0, border=False)
    R.flight(11, 14, "east", 2, 5, name=STAIR)
    R.flight(7, 10, "south", 0, 2, width=1, name=STAIR); R.flight(4, 8, "west", 0, 2, name=STAIR) if v else R.flight(10, 8, "east", 0, 2, name=STAIR)
    for x in range(4, 11):                                                                               # the pit's lip: andesite, steel rail on the north
        for z in (5, 11):
            if R.get(x, 2, z).endswith(("tiles", "andesite", "bricks")): R.set(x, 2, z, "polished_andesite")
    for z in range(6, 11):
        for x in (3, 11):
            if R.get(x, 2, z).endswith(("tiles", "andesite", "bricks")): R.set(x, 2, z, "polished_andesite")
    for x in range(4, 11):
        if x != 7: R.set(x, 3, 5, STEEL)
    # the gallery's front: black steel between posts, the posts carrying a beam
    for x in range(1, 14):
        if x % 4 == 1: post(R, x, 3, 6, 8)
        else: R.set(x, 6, 3, STEEL)
    for z in range(4, 16):
        if z in (13, 14): continue
        if z % 4 == 0: post(R, 13, z, 6, 8)
        else: R.set(13, 6, z, STEEL)
    # the chair: black steel block on stairs, chains from the ceiling, a drain grate under it
    if v == 0:
        R.set(7, 1, 8, CA + "black_steel_block"); R.set(7, 2, 9, CA + "black_steel_wall"); R.set(7, 1, 9, "iron_trapdoor", facing="north", half="top")
        for (x, z) in ((6, 8), (8, 8)): R.set(x, 1, z, "iron_trapdoor", facing="south", half="bottom")
    else:
        R.set(6, 1, 9, CA + "black_steel_block"); R.set(7, 1, 9, CA + "black_steel_wall"); R.set(8, 1, 7, "iron_trapdoor", facing="west", half="bottom")
    for (x, z) in ((6, 7), (8, 9)):
        for y in range(4, 9): R.set(x, y, z, "chain", axis="y")
    R.set(5, 1, 10, "cauldron"); R.set(9, 1, 6, "grindstone", face="floor", facing="west"); R.set(9, 1, 10, "anvil", facing="north")
    R.set(5, 1, 6, "skeleton_skull", rotation=3)
    # the cells off the south-west: two, black steel fronts, cots, shackles
    for (x0, x1) in ((1, 3), (5, 7)):
        for x in range(x0, x1 + 1): R.set(x, 3, 12, STEEL) if v == 0 or x != x0 + 1 else None
        R.air(x0 + 1, 3, 12) if v == 0 else None
        R.set(x0, 4, 12, STEEL); R.set(x1, 4, 12, STEEL)
        R.set(x0 + 1, 3, 12, "air"); R.set(x0 + 1, 4, 12, STEEL)
        cot(R, x0, 2, 15, "x"); shackles(R, x1, 2, 15, "north")
    for x in (4, 8): post(R, x, 12, 3, 5)
    for x in range(1, 9): R.set(x, 6, 12, BEAM, axis="x") if R.is_air(x, 6, 12) else None
    # the gallery: the observers' bench, a lectern, braziers; lanterns
    for x in (4, 5, 8, 9): R.set(x, 6, 1, "spruce_stairs", facing="south")
    R.set(11, 6, 1, "lectern", facing="south"); R.set(14, 6, 8, "barrel", facing="up"); R.set(15, 6, 9, "barrel", facing="up")
    R.set(15, 6, 4, "soul_campfire", lit="true", facing="west"); R.set(15, 7, 4, STEEL)
    if v == 1:
        for (x, z, h) in ((12, 4, 1), (11, 4, 0), (12, 5, 0), (10, 4, 0)): drift(R, x, 2, z, h)
    lantern(R, 7, 8, 8, 1); lantern(R, 3, 8, 13, 1); lantern(R, 11, 8, 14, 1)
    R.set(12, 3, 14, "barrel", facing="up"); R.set(12, 3, 15, "barrel", facing="up"); R.set(1, 3, 4, "barrel", facing="up")
    R.door("south", 10, 2); R.door("west", 1, 5); R.door("east", 6, 5)
    for (x, y, z, w) in ((7, 1, 7, "brute"), (2, 3, 7, "melee"), (12, 3, 9, "melee"), (5, 6, 2, "ranged"), (14, 6, 12, "ranged")): R.marker(x, y, z, w)
    return R


def ice_cistern(v=0):
    """The Frozen Cistern (a miniboss): the prison's cistern frozen over. Its floor is a sheet of ice on black water with five stone piers
    standing out of it, spruce walkways joining the pier tops to the ledge round the walls; while it is fought, the ice gives way in places
    and the water rises over what is left. The ledge, piers and walkways stay dry. Doors on the ledge: west, east and south. Variant b: the
    walkways run another way and one has fallen."""
    W, Ht, D = 21, 12, 19
    R = room(W, Ht, D, 706, v)
    ring = "#" + "4" * 19 + "#"
    rows = ["#" * 21, ring] + ["#4" + "i" * 17 + "4#"] * 15 + [ring, "#" * 21]
    terrain(R, rows, {"4": (4, TILE, 6), "i": (1, "ice", 9)})
    for x in range(2, 19):
        for z in range(2, 17):
            R.set(x, 0, z, "water"); R.set(x, 1, z, "ice" if (x * 3 + z) % 5 else "packed_ice")
    piers = [(5, 5), (14, 5), (5, 12), (14, 12), (9, 8)]
    for (px, pz) in piers:
        for x in (px, px + 1):
            for z in (pz, pz + 1):
                for y in range(1, 4): R.mix(x, y, z, OLD if y < 3 else BRICK)
                R.set(x, 4, z, "polished_andesite")
        R.set(px, 5, pz, "soul_campfire", lit="true", facing="north") if (px + pz) % 2 == 0 else R.set(px + 1, 5, pz + 1, "barrel", facing="up")
    walks = [((2, 5), (4, 5)), ((7, 6), (13, 6)), ((16, 6), (18, 6)), ((5, 7), (5, 11)), ((14, 7), (14, 11)), ((7, 8), (8, 8)), ((11, 9), (13, 9)), ((9, 10), (9, 16))]
    if v == 1: walks = [((2, 12), (4, 12)), ((7, 12), (13, 12)), ((16, 13), (18, 13)), ((6, 7), (6, 11)), ((15, 7), (15, 11)), ((9, 2), (9, 7)), ((11, 8), (13, 8))]
    for (a, b) in walks:
        for x in range(min(a[0], b[0]), max(a[0], b[0]) + 1):
            for z in range(min(a[1], b[1]), max(a[1], b[1]) + 1):
                R.set(x, 4, z, "spruce_planks" if (x + z) % 3 else "stripped_spruce_log", axis="x" if a[1] == b[1] else "z")
    for (a, b) in walks[::2]:                                                                            # rails of spruce fence on every other walk
        hz = a[1] == b[1]
        for x in range(min(a[0], b[0]), max(a[0], b[0]) + 1):
            for z in range(min(a[1], b[1]), max(a[1], b[1]) + 1):
                for s in (-1, 1):
                    q = (x, z + s) if hz else (x + s, z)
                    if R.is_air(q[0], 4, q[1]) and R.is_air(q[0], 5, q[1]) and 2 <= q[0] <= 18 and 2 <= q[1] <= 16: R.set(q[0], 5, q[1], "spruce_fence") if (x + z) % 2 else None
    # stairs from the ice to the ledge, south-west and north-east
    R.flight(4, 15, "west", 1, 4, name=STAIR); R.flight(16, 3, "east", 1, 4, name=STAIR)
    # what breaks, and the water that rises
    falls = [(7, 10), (12, 4), (16, 15), (3, 9)] if v == 0 else [(11, 5), (8, 14), (16, 9), (3, 6)]
    for i, (x, z) in enumerate(falls): R.event(x, 1, z, f"crumble r=1 depth=1 at={2 + i % 2}", base="minecraft:ice")
    R.event(10, 0, 3, "rise fluid=water h=2 r=9 every=160 from=3", base="minecraft:water")
    # the ledge: frozen pumps, a winch, drifts in the corners; icicles from the vault; posts and lanterns
    frame(R, 1, 1, 19, 17, 4, 9, step=4, skip=[(1, 6), (19, 6), (10, 17), (2, 15), (3, 15), (17, 3), (18, 3), (2, 5), (18, 6), (9, 16), (18, 13)])
    for (x, z) in ((1, 1), (19, 1), (1, 17), (19, 17)): drift(R, x, 4, z, 1)
    for (x, z) in ((10, 1), (11, 1)): R.set(x, 5, z, "cauldron")
    R.set(1, 5, 10, "grindstone", face="floor", facing="east"); R.set(19, 5, 11, "barrel", facing="up")
    for (x, z) in ((4, 9), (12, 14), (16, 9), (8, 3), (13, 11), (3, 13)): icicle(R, x, 9, z, 2 + (x + z) % 2)
    for (x, z) in ((6, 6), (15, 13), (10, 9)): lantern(R, x, 10, z, 3)
    R.door("west", 6, 4); R.door("east", 6, 4); R.door("south", 10, 4)
    for (x, y, z, w) in ((9, 5, 9, "brute"), (5, 5, 12, "ranged"), (14, 5, 5, "ranged"), (12, 2, 13, "melee"), (7, 2, 4, "melee")): R.marker(x, y, z, w)
    return R


def crevasse(v=0):
    """The Crevasse (a miniboss): the glacier has split the prison's floor. A crevasse seven wide runs north to south between two banks eight
    up; a spruce bridge hung on chains crosses it in the middle, the stump of the stone bridge it replaced juts from both banks at the north;
    long stairs cut into its walls go down to its floor on the north (from the west bank) and south (from the east bank). Doors: both
    banks and the crevasse's floor (south). Variant b: the hung bridge has lost its middle planks: the stairs are the only way across."""
    W, Ht, D = 21, 16, 17
    R = room(W, Ht, D, 707, v)
    glaciate(R, 7, 0, 0, 13, 15, 16)
    rows = ["#" * 21] + ["#" + "9" * 6 + "c" * 7 + "9" * 6 + "#"] * 15 + ["#" * 21]
    terrain(R, rows, {"9": (9, TILE, 5), "c": (1, "packed_ice", 13)})
    for z in range(1, 16):
        for x in range(7, 14): R.set(x, 1, z, "snow_block" if (x + z) % 4 else "packed_ice")
    R.flight(12, 2, "west", 1, 9, width=2, name=STAIR)
    R.flight(8, 14, "east", 1, 9, width=2, name=STAIR)
    # the hung bridge: planks on chains from the vault, chain rails
    span = [x for x in range(7, 14) if v == 0 or x not in (9, 10, 11)]
    for x in span:
        for z in (8, 9): R.set(x, 9, z, "spruce_planks" if x % 2 else "stripped_spruce_log", axis="x")
        for z in (7, 10): R.set(x, 10, z, "chain", axis="x")
    for x in (7, 10, 13):
        for z in (7, 10):
            for y in range(11, 15): R.set(x, y, z, "chain", axis="y") if (x != 10 or v == 0) else None
    for z in (7, 10):
        for x in (6, 14): post(R, x, z, 10, 12)
    # the old stone bridge's stumps at the north: an arch's springing from both banks
    for x in (7, 8, 12, 13):
        R.set(x, 8, 5, "stone_bricks"); R.set(x, 7, 5, STAIR, facing="east" if x < 10 else "west", half="top")
    R.set(9, 8, 5, STAIR, facing="west", half="bottom"); R.set(11, 8, 5, STAIR, facing="east", half="bottom")
    # the banks: west, the bridge-keepers' post (the winch, a brazier, crates); east, a row of iced cells
    R.set(2, 10, 8, "grindstone", face="floor", facing="east"); R.set(2, 10, 9, "barrel", facing="up"); R.set(3, 10, 6, "soul_campfire", lit="true", facing="east"); R.set(3, 11, 6, STEEL)
    for z in (2, 3): R.set(1, 10, z, "barrel", facing="up")
    R.set(1, 11, 2, "barrel", facing="up"); R.set(4, 10, 13, "spruce_planks"); R.set(4, 10, 14, "spruce_stairs", facing="north")
    for z in range(2, 15):
        if z % 4 == 2: post(R, 17, z, 10, 13)
        elif z not in (8, 9): R.set(17, 10, z, STEEL); R.set(17, 11, z, STEEL)
    for z in (4, 12): cot(R, 18, 9, z, "z"); ice(R, 19, 10, 11, z + 1)
    for z in (8, 9): R.air(17, 10, z); R.air(17, 11, z)
    # the crevasse: ice ribs, a frozen body, drifts, the great icicles from the vault
    for (x, z) in ((7, 6), (13, 11), (7, 12), (13, 4)): ice(R, x, 2, 4, z)
    R.set(10, 2, 11, "skeleton_skull", rotation=2); R.set(9, 2, 11, "snow", layers=2); R.set(11, 2, 7, "soul_campfire", lit="true", facing="north")
    for (x, z, n) in ((9, 3, 4), (11, 6, 3), (8, 12, 4), (12, 13, 3), (10, 15, 2), (10, 1, 3)): icicle(R, x, 14, z, n)
    for (x, z) in ((3, 4), (16, 13)): lantern(R, x, 14, z, 2)
    R.door("west", 9, 9); R.door("east", 7, 9); R.door("south", 10, 1)
    for (x, y, z, w) in ((10, 10, 8, "brute"), (3, 10, 11, "ranged"), (16, 10, 4, "ranged"), (10, 2, 4, "melee"), (9, 2, 13, "melee")): R.marker(x, y, z, w)
    return R


def spike(R, x, y, z, big=False):
    R.set(x, y, z, LM + ("big" if big else "small") + "_spike_trap_block", powered="false")


def powder_walk(v=0):
    """The Powder Walk (a trap room): the exercise yard under the glacier, its floor drifted into pits of powder snow (rimmed in andesite,
    so they read). A path of stepping stones winds through them, its stones set with spike traps that rise in turn; dispensers in the
    side walls shoot along the path's straight runs. The yard's south end is a step up, the guards' walk with its rail. Doors: north (the
    yard) and south (the walk). Variant b: the path winds the other way."""
    W, Ht, D = 13, 9, 21
    R = room(W, Ht, D, 708, v)
    rows = ["#" * 13] + ["#" + "1" * 11 + "#"] * 15 + ["#" + "2" * 11 + "#"] * 4 + ["#" * 13]
    terrain(R, rows, {"1": (1, TILE, 5), "2": (2, TILE, 4)})
    path = [(6, z) for z in range(1, 4)] + [(x, 4) for x in range(3, 7)] + [(3, z) for z in range(5, 9)] + [(x, 9) for x in range(3, 10)] + \
           [(9, z) for z in range(10, 14)] + [(x, 14) for x in range(5, 10)] + [(5, 15)]
    if v == 1: path = [(12 - x, z) for (x, z) in path]
    pits = [(x, z) for x in range(1, 12) for z in range(2, 16) if (x, z) not in path and not any(abs(x - a) + abs(z - b) == 1 and (a, b) in path and (x + z) % 3 == 0 for a, b in path)]
    for (x, z) in pits:
        if x in (1, 11) or z in (2, 15): R.set(x, 1, z, "polished_andesite"); continue
        R.set(x, 1, z, "powder_snow"); R.set(x, 0, z, "snow_block")
    for i, (x, z) in enumerate(path):
        R.set(x, 1, z, "polished_andesite" if i % 3 else CA + "stone_tiles")
        if i % 4 == 2: spike(R, x, 1, z); R.pulse(x, 0, z, 60, (i * 9) % 60, 20, 1)
    for (x, z, f) in ((0, 4, "east"), (0, 9, "east"), (12, 14, "west"), (12, 11, "west")):
        R.dispenser(x, 2, z, f, "minecraft:arrow"); R.pulse(x, 3, z, 80, (z * 7) % 80, 4, 1)
    # the guards' walk: a rail of frosted wall, a brazier, crates and a bench; posts and a beam over the yard's edge
    for x in range(1, 12):
        if x not in (5, 6, 7): R.set(x, 3, 16, CA + "frosted_stone_brick_wall")
    for x in (5, 6, 7): R.set(x, 2, 16, STAIR, facing="north")
    R.set(2, 3, 18, "soul_campfire", lit="true", facing="north"); R.set(2, 4, 18, STEEL)
    for (x, z) in ((10, 18), (10, 19), (9, 19)): R.set(x, 3, z, "barrel", facing="up")
    R.set(4, 3, 19, "spruce_stairs", facing="north"); R.set(5, 3, 19, "spruce_stairs", facing="north")
    # the yard's walls: posts, drifts in the corners, icicles, lanterns over the path
    frame(R, 1, 1, 11, 15, 1, 5, step=4, skip=[(6, 1), (0, 4), (0, 9), (12, 14), (12, 11)])
    for (x, z, n) in ((4, 6, 2), (8, 11, 2), (6, 7, 1), (7, 3, 1)): icicle(R, x, 6, z, n)
    for (x, z) in ((4, 9), (8, 13)): lantern(R, x, 6, z, 1)
    R.door("north", 6, 1); R.door("south", 6, 2)
    for (x, y, z, w) in ((6, 2, 3, "melee"), (9, 2, 10, "melee"), (8, 3, 18, "ranged"), (3, 3, 17, "ranged")): R.marker(x, y, z, w)
    return R


def axe_hall(v=0):
    """The Axe Hall (a trap room): the punishment walk. A hall whose middle is a raised walk between two sunken runs; over the walk, swinging
    axes hang from the beams in a row; under the walk's lip, spike traps in the runs rise on a pulse. Alcoves off the sides (old cells) are
    the safe places, and a gallery over the north end looks down. Doors: south (the walk), north (the gallery), west (a run). Variant b: the
    axes hang over the runs instead and the spikes are in the walk."""
    W, Ht, D = 15, 11, 19
    R = room(W, Ht, D, 709, v)
    body = "#" + "a" + "1" * 3 + "3" * 5 + "1" * 3 + "a" + "#"
    rows = ["#" * 15] + ["#" + "5" * 13 + "#"] * 3 + [body] * 14 + ["#" * 15]
    terrain(R, rows, {"5": (5, TILE, 4), "1": (1, TILE, 7), "3": (3, TILE, 5), "a": (1, TILE, 3)})
    for z in range(4, 18):                                                                              # the walk's lip: andesite edge, a steel kerb in places
        for x in (5, 9): R.set(x, 3, z, "polished_andesite")
    for x in (5, 6, 7, 8, 9): R.set(x, 3, 17, "polished_andesite")
    for z in (6, 10, 14):                                                                                # alcoves: the old cells, out of the axes' way
        for x in (1,):
            R.carve(1, 2, z, 1, 3, z + 1)
    R.flight(11, 7, "north", 1, 5, width=2, name=STAIR)
    R.flight(3, 6, "east", 1, 3, name=STAIR); R.flight(7, 5, "north", 3, 5, name=STAIR)
    # the beams over the walk, and the axes hung from them
    for z in (5, 8, 11, 14):
        beam(R, 1, z, 13, z, 8)
    axes = [(7, 6), (7, 9), (7, 12), (7, 15)] if v == 0 else [(3, 7), (11, 10), (3, 13), (11, 16)]
    for (x, z) in axes:
        R.set(x, 7, z, LM + "swinging_axe")
    spikes = [(2, z) for z in range(5, 17, 3)] + [(12, z) for z in range(6, 17, 3)] if v == 0 else [(7, z) for z in range(5, 17, 2)]
    for i, (x, z) in enumerate(spikes):
        y = 1 if v == 0 else 3
        spike(R, x, y, z, big=(i % 2 == 0)); R.pulse(x, y - 1, z, 70, (i * 17) % 70, 25, 1)
    # the gallery: rail of black steel, a bench of the watchers, a brazier; drifts and icicles; lanterns
    for x in range(1, 14):
        if x not in (7, 11, 12): R.set(x, 6, 3, STEEL)
    R.set(2, 6, 1, "soul_campfire", lit="true", facing="south"); R.set(2, 7, 1, STEEL)
    for x in (5, 6, 7): R.set(x, 6, 1, "spruce_stairs", facing="south")
    for (x, z) in ((1, 17), (13, 17)): drift(R, x, 1, z, 1)
    for (x, z) in ((4, 9), (10, 12), (4, 16)): icicle(R, x, 7, z, 1)
    for (x, z) in ((3, 10), (11, 7)): lantern(R, x, 9, z, 2)
    R.door("south", 7, 3); R.door("north", 7, 5); R.door("west", 12, 1)
    for (x, y, z, w) in ((7, 4, 10, "melee"), (3, 2, 12, "skirmisher"), (11, 2, 15, "melee"), (8, 6, 2, "ranged")): R.marker(x, y, z, w)
    return R


def icicle_gallery(v=0):
    """The Icicle Gallery (a trap room): a long low gallery whose vault the glacier has hung with great icicles. Its floor is a sheet of ice
    over the old drain that breaks in patches while it is fought; the lights die on the second wave and come back in stutters; dispensers in
    the end walls shoot down its length. A raised walk of stone runs along the north wall behind pillars: the safe line. Doors: west and east
    on the ice, north on the walk. Variant b: the ice breaks elsewhere and a dispenser shoots from the east end."""
    W, Ht, D = 19, 10, 15
    R = room(W, Ht, D, 710, v)
    walk_z = (1, 2, 3)
    rows = []
    for z in range(D):
        if z in (0, 14): rows.append("#" * 19)
        elif z in walk_z: rows.append("#" + "3" * 17 + "#")
        else: rows.append("#" + "i" * 17 + "#")
    terrain(R, rows, {"3": (3, TILE, 5), "i": (1, "ice", 6)})
    for x in range(1, 18):
        for z in range(1, 14):
            if R.get(x, 1, z) == "minecraft:ice": R.set(x, 0, z, "water"); R.set(x, 1, z, "ice" if (x + z) % 4 else "packed_ice")
    edge = 3
    for x in range(1, 18):                                                                              # the walk's pillars and rail
        if x % 4 == 1: post(R, x, edge, 4, 7)
        elif x not in (8, 9, 10): R.set(x, 4, edge, CA + "frosted_stone_brick_wall")
    step = 4
    for x in (8, 9, 10): R.set(x, 2, step, STAIR, facing="north"); R.air(x, 4, edge)
    falls = [(4, 8), (9, 10), (14, 7), (6, 12), (12, 11)] if v == 0 else [(3, 11), (8, 7), (13, 12), (16, 9), (6, 5)]
    for i, (x, z) in enumerate(falls): R.event(x, 1, z, f"crumble r=1 depth=1 at={2 + i % 2}", base="minecraft:ice")
    R.event(9, 0, 7 if v == 0 else 7, "lights at=2 flicker=true", base="minecraft:water")
    for (x, z, f) in ((0, 6, "east"), (18, 9, "west"), (0, 11, "east") if v == 0 else (18, 12, "west")):
        R.dispenser(x, 2, z, f); R.pulse(x, 3, z, 90, z * 11 % 90, 4, 2)
    # the great icicles, ice ribs in the walls, lanterns on chains (they go out), drifts along the walk
    for (x, z, n) in ((3, 7, 4), (6, 9, 3), (9, 6, 4), (12, 10, 3), (15, 7, 4), (5, 12 if v == 0 else 9, 2), (13, 5 if v == 0 else 12, 3)):
        icicle(R, x, 6, z, n)
    for (x, z) in ((1, 8), (17, 6), (1, 12 if v == 0 else 5)): ice(R, x, 2, 4, z)
    for (x, z) in ((5, 8), (13, 8)): lantern(R, x, 6, z, 1)
    for x in (2, 6, 12, 16): drift(R, x, 3, walk_z[0], 0)
    R.set(3, 4, walk_z[1], "barrel", facing="up"); R.set(15, 4, walk_z[1], "soul_campfire", lit="true", facing="north"); R.set(15, 5, walk_z[1], STEEL)
    R.door("west", 8, 1); R.door("east", 8, 1)
    R.door("north", 12, 3)
    for (x, y, z, w) in ((5, 4, walk_z[1], "ranged"), (13, 4, walk_z[1], "ranged"), (9, 2, 8, "melee"), (4, 2, 9 if v == 0 else 7, "melee")): R.marker(x, y, z, w)
    return R


def cell_tower(v=0):
    """The Cell Tower (vertical): four tiers of cells round a square well, each tier's walk a ring of stone round the well with black steel
    on its lip; stairs climb from tier to tier against alternating walls, so the climb winds; a cage hangs in the well on chains. Doors:
    the bottom (south), the second tier (west), the top (north). Variant b: the cage has fallen to the bottom and the third tier's east
    side has collapsed into a ramp of rubble."""
    W, Ht, D = 13, 22, 13
    R = room(W, Ht, D, 711, v)
    R.carve(1, 2, 1, 11, 20, 11)
    tiers = (1, 6, 11, 16)
    for t, fy in enumerate(tiers):
        for x in range(1, 12):
            for z in range(1, 12):
                well = 4 <= x <= 8 and 4 <= z <= 8
                if t and well: continue
                R.set(x, fy, z, CA + "stone_tiles" if (x + z) % 3 else "polished_andesite")
        if t:
            for a in range(3, 10):
                for (x, z) in ((a, 3), (a, 9), (3, a), (9, a)):
                    R.set(x, fy + 1, z, STEEL) if (x + z + t) % 5 else None
        for (x, z) in ((1, 1), (11, 1), (1, 11), (11, 11)): post(R, x, z, fy + 1, fy + 4)
    if v == 1:
        for x in range(9, 12):
            for z in range(3, 10): R.air(x, 11, z)
        for (x, y, z) in ((10, 7, 5), (10, 8, 6), (11, 9, 7), (10, 10, 8), (11, 7, 4), (9, 7, 6)): R.set(x, y, z, "cobblestone")
    # stairs: tier 0 -> 1 north along the west wall, 1 -> 2 along the east, 2 -> 3 along the west again
    for (x, z, f, y0) in ((1, 9, "north", 1), (11, 3, "south", 6), (2, 9, "north", 11)):
        R.flight(x, z, f, y0, y0 + 5, width=1, name=STAIR)
    for (x, z, fy) in ((1, 4, 6), (11, 8, 11), (2, 4, 16)):
        for y in (fy + 1, fy + 2):
            if R.get(x, y, z).endswith("fence"): R.air(x, y, z)
    # the cells: alcoves cut into the outer ring's corners with fronts of steel, a cot, shackles
    for t, fy in enumerate(tiers):
        for (x, z, f) in ((5, 1, "south"), (11, 6, "west"), (6, 11, "north"), (1, 7, "east")):
            if (x + t) % 2 == 0: shackles(R, x, fy, z, f) if R.is_air(x, fy + 1, z) else None
            elif R.is_air(x, fy + 1, z): R.set(x, fy + 1, z, "spruce_slab", type="bottom")
        if t < 3: beam(R, 3, 6, 9, 6, fy + 4) if t % 2 == 0 else beam(R, 6, 3, 6, 9, fy + 4)
    # the cage in the well
    cy = 9 if v == 0 else 2
    for x in range(5, 8):
        for z in range(5, 8):
            R.set(x, cy - 1 if v == 0 else 1, z, "spruce_planks") if v == 0 else None
            if (x in (5, 7) or z in (5, 7)) and (x, z) != (6, 7): bars(R, [(x, z)], cy, cy + 2, "iron_bars")
    for y in range(cy + 3, 20): R.set(6, y, 6, "chain", axis="y")
    R.set(6, cy, 6, "skeleton_skull", rotation=4)
    for (x, z) in ((2, 2), (10, 10)): R.set(x, 2, z, "barrel", facing="up")
    R.set(10, 2, 2, "soul_campfire", lit="true", facing="west"); R.set(10, 3, 2, STEEL)
    for (x, z, y) in ((3, 10, 7), (9, 2, 12), (2, 2, 17), (10, 9, 17)): R.set(x, y, z, "barrel", facing="up") if R.is_air(x, y, z) else None
    for (x, z) in ((4, 4), (8, 8)): lantern(R, x, 20, z, 3)
    for (x, z, y) in ((3, 5, 10), (9, 7, 15), (7, 3, 20)): icicle(R, x, y, z, 1)
    R.door("south", 6, 1); R.door("west", 6, 6); R.door("north", 6, 16)
    for (x, y, z, w) in ((3, 2, 6, "melee"), (9, 7, 6, "ranged"), (3, 12, 9, "ranged"), (9, 17, 4, "ranged"), (6, 2, 10, "brute")): R.marker(x, y, z, w)
    return R


def ice_chimney(v=0):
    """The Ice Chimney (vertical): where the glacier came down through the prison, a chimney of ice three storeys high. Spruce scaffold decks
    on log posts climb round its walls (Aquamirae's shelter: timber against ice), joined by stairs and a ladder; at the bottom, the
    prison's floor heaped with snow and broken masonry; at the top, the gallery the old floor left. Doors: bottom (south), middle (east),
    top (north). Variant b: the middle deck's west half has fallen."""
    W, Ht, D = 15, 20, 15
    R = room(W, Ht, D, 712, v)
    glaciate(R, 0, 0, 0, 14, 19, 14)
    R.carve(2, 2, 2, 12, 18, 12)
    for (x, z) in ((2, 2), (12, 2), (2, 12), (12, 12), (2, 7), (12, 7)):
        for y in range(2, 19): R.mix(x, y, z, ICE)
    for x in range(2, 13):
        for z in range(2, 13): R.set(x, 1, z, "snow_block" if (x * 3 + z) % 4 else CA + "stone_tiles")
    # decks: (x0, z0, x1, z1, y)
    decks = [(3, 9, 12, 11, 7), (3, 3, 5, 11, 7), (9, 3, 11, 6, 12), (3, 2, 11, 4, 16)]
    if v == 1: decks = [(6, 9, 12, 11, 7), (3, 3, 5, 6, 7), (9, 3, 11, 6, 12), (3, 2, 11, 4, 16)]
    for (x0, z0, x1, z1, y) in decks:
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1): R.set(x, y, z, "spruce_planks" if (x + z) % 4 else "stripped_spruce_log", axis="x")
        for (x, z) in ((x0, z0), (x1, z0), (x0, z1), (x1, z1)):
            yy = y - 1
            while yy > 1 and R.is_air(x, yy, z): R.set(x, yy, z, "spruce_log", axis="y"); yy -= 1
    # the climb: a stair from the floor up to the south deck, a stair from it up to the east deck, a ladder to the top gallery
    R.flight(7, 4, "south", 1, 7, width=2, name="spruce_stairs")
    R.flight(10, 10, "north", 7, 12, width=2, name="spruce_stairs")
    for y in range(13, 17): R.set(8, y, 2, "ladder", facing="south")
    R.set(8, 12, 3, "spruce_planks")
    # rails of spruce fence along the decks' open edges
    for (x0, z0, x1, z1, y) in decks:
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, nz = x + dx, z + dz
                    if 3 <= nx <= 11 and 3 <= nz <= 11 and R.is_air(nx, y, nz) and R.is_air(nx, y - 1, nz) and R.is_air(x, y + 1, z) and (x + z) % 2 == 0:
                        R.set(x, y + 1, z, "spruce_fence"); break
    # the bottom: snow heaps, fallen masonry, a dead fire; icicles all the way up; lanterns
    for (x, z, h) in ((3, 5, 1), (4, 4, 0), (11, 4, 1), (10, 5, 0), (5, 11, 1)): drift(R, x, 1, z, h)
    for (x, z) in ((9, 7), (10, 8), (8, 8)): R.set(x, 2, z, "cobblestone" if (x + z) % 2 else CA + "frosted_stone_bricks")
    R.set(6, 2, 8, "campfire", lit="false", facing="north")
    for (x, z, y, n) in ((5, 6, 18, 4), (9, 9, 18, 3), (7, 7, 18, 4), (4, 9, 15, 2), (10, 4, 11, 2), (6, 10, 6, 2)): icicle(R, x, y, z, n)
    for (x, z, y) in ((11, 10, 9), (4, 4, 14)): lantern(R, x, y, z, 1)
    R.set(4, 8, 10, "barrel", facing="up"); R.set(10, 13, 4, "barrel", facing="up"); R.set(5, 17, 3, "soul_campfire", lit="true", facing="south"); R.set(5, 18, 3, STEEL)
    R.door("south", 7, 1); R.door("east", 10, 7); R.door("north", 7, 16)
    for (x, y, z, w) in ((7, 2, 10, "melee"), (4, 2, 8, "melee"), (9, 8, 10, "ranged"), (10, 13, 5, "ranged"), (9, 17, 4, "flyer")): R.marker(x, y, z, w)
    return R


def table(R, x0, z0, x1, z1, y, v=0):
    """A long spruce table on floor y with benches (spruce stairs) down both long sides, a few things on it."""
    along_x = (x1 - x0) >= (z1 - z0)
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            R.set(x, y + 1, z, "spruce_slab", type="top")
            if (x + z + v) % 4 == 0: R.set(x, y + 2, z, "candle", candles=1 + (x % 3), lit="true")
            elif (x + z + v) % 5 == 1: R.set(x, y + 2, z, "skeleton_skull", rotation=(x * 3) % 16) if (x + v) % 7 == 0 else None
    if along_x:
        for x in range(x0, x1 + 1, 2):
            R.set(x, y + 1, z0 - 1, "spruce_stairs", facing="south"); R.set(x, y + 1, z1 + 1, "spruce_stairs", facing="north")
    else:
        for z in range(z0, z1 + 1, 2):
            R.set(x0 - 1, y + 1, z, "spruce_stairs", facing="east"); R.set(x1 + 1, y + 1, z, "spruce_stairs", facing="west")


def mess_hall(v=0):
    """The Mess Hall (combat): long tables down the hall with benches, frozen where they were left; the kitchen a step up at the east end
    behind a serving counter (cauldrons, furnaces, the stove's chimney), the pantry over it on a loft reached by a ladder. Doors: west and
    north on the hall, east on the kitchen. Variant b: the tables are overturned into barricades."""
    W, Ht, D = 19, 9, 15
    R = room(W, Ht, D, 713, v)
    rows = ["#" * 19] + ["#" + "1" * 12 + "2" * 5 + "#"] * 13 + ["#" * 19]
    terrain(R, rows, {"1": (1, TILE, 5), "2": (2, TILE, 5)})
    tiles(R, 1, 1, 12, 13, 1)
    if v == 0:
        table(R, 3, 4, 10, 4, 1); table(R, 3, 10, 10, 10, 1)
    else:
        for (x, z) in ((3, 4), (4, 4), (5, 4), (8, 10), (9, 10), (10, 10)): R.set(x, 2, z, "spruce_trapdoor", facing="south", half="bottom", open="true")
        for (x, z) in ((7, 5), (4, 9)): R.set(x, 2, z, "spruce_stairs", facing="west", half="top")
        R.set(6, 2, 7, "barrel", facing="up"); R.set(6, 3, 7, "barrel", facing="up")
    # the counter: spruce slabs on stone at the step, gaps to walk round
    for z in range(1, 14):
        if z not in (6, 7, 8): R.set(13, 3, z, "spruce_slab", type="bottom") if z % 4 else R.set(13, 3, z, "barrel", facing="up")
    # the kitchen: cauldrons, smokers, the stove under its chimney, frozen stores
    for z in (2, 3): R.set(17, 3, z, "smoker", facing="west", lit="true")
    R.set(17, 3, 5, "cauldron"); R.set(17, 3, 6, "water_cauldron", level="2"); R.set(17, 3, 9, "furnace", facing="west", lit="false")
    for y in range(4, 8): R.set(17, y, 9, "stone_bricks") if y > 4 else R.set(17, y, 9, "campfire", lit="false", facing="west")
    R.set(16, 3, 12, "barrel", facing="up"); R.set(17, 3, 12, "barrel", facing="up"); R.set(17, 4, 12, "barrel", facing="up"); R.set(17, 3, 11, "packed_ice")
    # the pantry loft over the kitchen's north end, a ladder up
    for x in range(14, 18):
        for z in range(1, 5): R.set(x, 5, z, "spruce_planks")
    for z in range(1, 5): R.set(14, 6, z, "spruce_fence") if z != 4 else None
    R.ladder(15, 5, 2, 5, "north")
    R.set(16, 6, 1, "barrel", facing="up"); R.set(17, 6, 2, "barrel", facing="up"); R.set(17, 6, 1, "chest", facing="west")
    for x in (14, 17): R.set(x, 4, 4, "spruce_log", axis="y"); R.set(x, 3, 4, "spruce_log", axis="y") if x == 14 else None
    frame(R, 1, 1, 12, 13, 1, 5, step=4, skip=[(0, 7), (6, 0)])
    for (x, z) in ((6, 7), (12, 3)): lantern(R, x, 6, z, 1)
    for (x, z) in ((1, 1), (1, 13)): drift(R, x, 1, z, 1)
    for (x, z) in ((4, 7), (9, 7)): icicle(R, x, 6, z, 1)
    R.door("west", 7, 1); R.door("north", 6, 1); R.door("east", 7, 2)
    return R


def stocks_yard(v=0):
    """The Stocks Yard (combat): the punishment court. A sunk court of snow in the middle with the stocks and two gibbet cages hung from a
    beam; a raised arcade round three sides of it on stone posts, its floor two up; the glacier has come through the court's north end in
    a bank of ice. Doors: south and east on the arcade, west on the court. Variant b: one gibbet has fallen into the court."""
    W, Ht, D = 21, 11, 19
    R = room(W, Ht, D, 714, v)
    arc = "#" + "3" * 3 + "c" * 13 + "3" * 3 + "#"
    rows = ["#" * 21] + ["#" + "g" * 19 + "#"] * 3 + [arc] * 11 + ["#" + "3" * 19 + "#"] * 3 + ["#" * 21]
    terrain(R, rows, {"3": (3, TILE, 5), "c": (1, "snow_block", 8), "g": (3, "packed_ice", 4)})
    glaciate(R, 1, 4, 1, 19, 6, 3)
    for x in range(1, 20):
        for z in range(1, 4): R.air(x, 4, z); R.air(x, 5, z)
    tiles(R, 1, 4, 3, 17, 3, border=False); tiles(R, 17, 4, 19, 17, 3, border=False); tiles(R, 4, 15, 16, 17, 3, border=False)
    for x in range(4, 17):                                                                               # the ice bank's foot slopes into the court
        R.set(x, 2, 4, "packed_ice"); R.set(x, 3, 4, "snow", layers=4) if (x % 3) else R.set(x, 2, 5, "snow_block")
    # the arcade: posts on its lip, beams, a rail of frosted wall between
    for z in range(4, 15):
        for x in (3, 17):
            if z % 3 == 1: post(R, x, z, 4, 7)
            elif z not in (9, 10): R.set(x, 4, z, CA + "frosted_stone_brick_wall")
    for x in range(4, 17):
        if x % 3 == 1: post(R, x, 15, 4, 7)
        elif x not in (10,): R.set(x, 4, 15, CA + "frosted_stone_brick_wall")
    for (x, z, f) in ((3, 9, "west"), (17, 10, "east"), (10, 15, "south")):
        R.set(x, 3, z, "polished_andesite"); R.set(x + (1 if f == "west" else -1 if f == "east" else 0), 2, z + (-1 if f == "south" else 0), STAIR, facing=f)
    # the stocks: spruce posts with trapdoors; the gibbets hung from a beam on chains
    for x in (7, 8, 12, 13):
        R.set(x, 2, 11, "spruce_fence"); R.set(x, 3, 11, "spruce_trapdoor", facing="south", half="top", open="false")
    beam(R, 4, 8, 16, 8, 8)
    for (x, fallen) in ((7, False), (13, v == 1)):
        if fallen:
            bars(R, [(x, 7), (x + 1, 7), (x, 8)], 2, 3, "iron_bars"); R.set(x + 1, 2, 8, "skeleton_skull", rotation=3)
        else:
            for y in (7,): R.set(x, y, 8, "chain", axis="y")
            bars(R, [(x - 1, 8), (x + 1, 8), (x, 7), (x, 9)], 4, 6, "iron_bars"); R.set(x, 4, 8, "iron_trapdoor", facing="north", half="top")
            R.set(x, 5, 8, "skeleton_skull", rotation=8)
    for (x, z, h) in ((5, 13, 1), (15, 6, 1), (6, 6, 0), (14, 13, 0), (10, 13, 0)): drift(R, x, 1, z, h)
    # the arcade: braziers, barrels, a whipping post; lanterns; icicles off the ice bank
    R.set(2, 4, 5, "soul_campfire", lit="true", facing="east"); R.set(2, 5, 5, STEEL)
    R.set(18, 4, 13, "soul_campfire", lit="true", facing="west"); R.set(18, 5, 13, STEEL)
    for (x, z) in ((1, 13), (2, 13), (1, 12), (19, 5)): R.set(x, 4, z, "barrel", facing="up")
    for (x, z) in ((5, 16), (15, 16)): R.set(x, 4, z, "spruce_stairs", facing="north")
    for (x, z, n) in ((6, 4, 2), (10, 4, 3), (14, 4, 2)): icicle(R, x, 6, z, n)
    for (x, z) in ((2, 10), (18, 7), (10, 16)): lantern(R, x, 8, z, 1)
    R.door("south", 10, 3); R.door("east", 11, 3); R.door("west", 12, 3)
    return R


def frost_armory(v=0):
    """The Frost Armoury (combat): the guards' arms store. Racks of spears (fences) and shields (trapdoors) along the walls, an armourer's
    bench and grindstone, chests; a mezzanine along the west wall four up on spruce posts (its stair at the south), where the good arms
    were kept behind black steel. Doors: south and east on the floor, north on the mezzanine. Variant b: the racks are looted, their
    arms heaped on the floor."""
    W, Ht, D = 15, 9, 13
    R = room(W, Ht, D, 715, v)
    rows = ["#" * 15] + ["#" + "1" * 13 + "#"] * 11 + ["#" * 15]
    terrain(R, rows, {"1": (1, TILE, 6)})
    tiles(R, 1, 1, 13, 11, 1)
    for x in range(1, 5):
        for z in range(1, 12): R.set(x, 4, z, "spruce_planks" if (x + z) % 4 else "stripped_spruce_log", axis="z")
    for z in (1, 4, 8, 11): R.set(4, 2, z, "spruce_log", axis="y"); R.set(4, 3, z, "spruce_log", axis="y")
    for z in range(1, 12):
        if z not in (6, 7, 8, 9): R.set(4, 5, z, "spruce_fence")
    R.flight(5, 10, "north", 1, 4, name="spruce_stairs")
    for z in range(1, 6): R.set(1, 5, z, STEEL) if z != 3 else None
    R.set(2, 5, 2, "chest", facing="east"); R.set(2, 5, 4, "chest", facing="east"); R.set(3, 5, 1, "anvil", facing="east")
    # the racks: spears (spruce fence with chain heads) and shields (iron trapdoors) on the north and east walls
    for x in range(6, 14):
        if v == 0:
            if x % 2: R.set(x, 2, 1, "spruce_fence"); R.set(x, 3, 1, "lightning_rod", facing="up")
            else: R.set(x, 3, 1, "iron_trapdoor", facing="south", half="top", open="true")
    for z in range(3, 11):
        if v == 0 and z % 2: R.set(13, 3, z, "iron_trapdoor", facing="west", half="top", open="true")
        elif v == 0: R.set(13, 2, z, "spruce_fence"); R.set(13, 3, z, "lightning_rod", facing="up")
    if v == 1:
        for (x, z) in ((7, 3), (8, 4), (10, 6), (11, 3), (9, 8)): R.set(x, 2, z, "iron_trapdoor", facing="north", half="bottom") if (x + z) % 2 else R.set(x, 2, z, "lightning_rod", facing="east")
    # the bench: anvil, grindstone, smithing table; barrels of arrows; a brazier
    R.set(10, 2, 9, "smithing_table"); R.set(11, 2, 9, "anvil", facing="east"); R.set(9, 2, 9, "grindstone", face="floor", facing="north")
    for (x, z) in ((12, 11), (13, 11), (13, 10)): R.set(x, 2, z, "barrel", facing="up")
    R.set(8, 2, 6, "soul_campfire", lit="true", facing="north"); R.set(8, 3, 6, STEEL); R.set(8, 4, 6, STEEL)
    for (x, z) in ((10, 5), (6, 4)): lantern(R, x, 7, z, 2)
    drift(R, 13, 1, 1, 0)
    R.door("south", 9, 1); R.door("east", 6, 1); R.door("north", 2, 4)
    return R


def evidence_vault(v=0):
    """The Evidence Vault (treasure): what was taken from the prisoners, kept behind black steel: chests on shelves, a clerk's desk and its
    lectern, a frozen strongbox. Doors: west and south."""
    W, Ht, D = 11, 8, 11
    R = room(W, Ht, D, 716, v)
    rows = ["#" * 11] + ["#" + "2" * 9 + "#"] * 3 + ["#" + "1" * 9 + "#"] * 6 + ["#" * 11]
    terrain(R, rows, {"1": (1, TILE, 4), "2": (2, TILE, 3)})
    tiles(R, 1, 4, 9, 9, 1); tiles(R, 1, 1, 9, 3, 2, border=False)
    for x in range(1, 10):
        if x not in (5,): R.set(x, 3, 4, STEEL)
    R.set(5, 2, 4, STAIR, facing="north")
    for x in (1, 3, 7, 9): R.set(x, 3, 1, "chest", facing="south")
    for x in (2, 8): R.set(x, 3, 1, "barrel", facing="south")
    R.set(5, 3, 1, "packed_ice"); R.set(5, 4, 1, "gold_block") if v else R.set(5, 4, 1, "candle", candles=3, lit="true")
    R.set(2, 2, 8, "spruce_planks"); R.set(3, 2, 8, "spruce_planks"); R.set(2, 2, 9, "spruce_stairs", facing="north"); R.set(4, 2, 8, "lectern", facing="south")
    R.set(8, 2, 9, "barrel", facing="up"); R.set(8, 3, 9, "barrel", facing="up"); R.set(7, 2, 9, "barrel", facing="up")
    lantern(R, 5, 5, 6, 1)
    R.door("west", 7, 1); R.door("south", 5, 1)
    return R


def frozen_corridor(v=0):
    """The Frozen Corridor (passage): posts and beams down a cold corridor, a cell niche in one wall, a drift."""
    W, Ht, D = 7, 8, 13
    R = room(W, Ht, D, 717, v)
    terrain(R, ["#" * 7] + ["#" + "1" * 5 + "#"] * 11 + ["#" * 7], {"1": (1, TILE, 4)})
    tiles(R, 1, 1, 5, 11, 1)
    for z in (3, 7, 11):
        for x in (1, 5): post(R, x, z, 2, 4)
        beam(R, 1, z, 5, z, 5)
    R.carve(6, 2, 5, 6, 3, 5)
    shackles(R, 1, 1, 6, "east"); drift(R, 5, 1, 9, 1); icicle(R, 3, 4, 5, 1); lantern(R, 3, 5, 9, 1)
    R.door("north", 3, 1); R.door("south", 3, 1)
    return R


def ice_stair(v=0):
    """The Ice Stair (passage): a stair climbing four through masonry the ice has split, a drift on the landing."""
    W, Ht, D = 7, 11, 13
    R = room(W, Ht, D, 718, v)
    terrain(R, ["#" * 7] + ["#" + "1" * 5 + "#"] * 7 + ["#" + "5" * 5 + "#"] * 4 + ["#" * 7], {"1": (1, TILE, 8), "5": (5, TILE, 4)})
    R.flight(2, 4, "south", 1, 5, width=3, name=STAIR)
    for (x, y, z) in ((1, 4, 5), (1, 5, 6), (5, 6, 7), (5, 3, 3), (1, 7, 8)): ice(R, x, y, y + 1, z)
    drift(R, 5, 5, 10, 0); drift(R, 1, 1, 1, 1); icicle(R, 3, 8, 6, 2); lantern(R, 3, 9, 10, 1)
    R.door("north", 3, 1); R.door("south", 3, 5)
    return R


def cell_bend(v=0):
    """The Cell Bend (passage): a corridor turning a corner round a single cell, its front of black steel."""
    W, Ht, D = 11, 8, 11
    R = room(W, Ht, D, 719, v)
    rows = ["#" * 11] + ["####" + "1" * 5 + "##"] * 5 + ["#" + "1" * 8 + "##"] * 3 + ["#" * 11] * 2
    terrain(R, rows, {"1": (1, TILE, 4)})
    tiles(R, 4, 1, 8, 8, 1, border=False); tiles(R, 1, 6, 3, 8, 1, border=False)
    R.carve(1, 2, 2, 2, 4, 4); tiles(R, 1, 2, 2, 4, 1, border=False)
    bars(R, [(3, 2), (3, 4)], 2, 4); R.set(3, 4, 3, STEEL); post(R, 3, 5, 2, 4)
    cot(R, 1, 1, 2, "z"); shackles(R, 1, 1, 4, "east")
    lantern(R, 6, 5, 6, 1); drift(R, 8, 1, 1, 0)
    R.door("north", 6, 1); R.door("west", 7, 1)
    return R


def H_of(R, x, z):
    """The floor height at (x, z): the top solid block under the lowest air."""
    y = 1
    while y < R.sy - 1 and not R.is_air(x, y + 1, z): y += 1
    return y


# ---- building ------------------------------------------------------------------------------------------------
ROOMS = {"cell_block": (cell_block, 2), "mess_hall": (mess_hall, 2), "stocks_yard": (stocks_yard, 2), "frost_armory": (frost_armory, 2), "evidence_vault": (evidence_vault, 1), "frozen_corridor": (frozen_corridor, 1), "ice_stair": (ice_stair, 1), "cell_bend": (cell_bend, 1), "powder_walk": (powder_walk, 2), "axe_hall": (axe_hall, 2), "icicle_gallery": (icicle_gallery, 2), "cell_tower": (cell_tower, 2), "ice_chimney": (ice_chimney, 2), "interrogation": (interrogation, 2), "ice_cistern": (ice_cistern, 2), "crevasse": (crevasse, 2), "glacier_gate": (glacier_gate, 2), "warden_hall": (warden_hall, 2), "frozen_chapel": (frozen_chapel, 2)}
PASSAGES = {"frozen_corridor", "ice_stair", "cell_bend"}
CHECK = {**{p: dict(show=("quiet", "flat"), max_open=1.0) for p in PASSAGES}, "evidence_vault": dict(show=("quiet",)), "glacier_gate": dict(show=("quiet",), max_open=0.2)}


def make(name, fn, variants, draft=None, **chk):
    """The kit's build() without its ceiling lamps (these rooms are lit by hand): each variant built, connected, checked and written."""
    out, first = [], None
    for v in range(variants):
        R = fn(v)
        connect(R)
        if "quiet" not in chk.get("show", ()): auto_markers(R)
        nm = name if v == 0 else f"{name}_{'bcdefgh'[v - 1]}"
        sig = ((R.sx, R.sy, R.sz), sorted(p for p, (n, _) in R.b.items() if n.endswith("jigsaw")))
        if v == 0: first = sig
        elif sig != first: raise SystemExit(f"{nm}: its size or doorways differ from {name}'s")
        check(R, nm, **chk)
        R.write(FOLDER, nm, path=os.path.join(draft, nm + ".nbt") if draft else None)
        out.append(nm)
    return out


if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="*"); a.add_argument("--draft")
    o = a.parse_args()
    if o.draft: os.makedirs(o.draft, exist_ok=True)
    for name in (o.rooms or ROOMS):
        fn, n = ROOMS[name]
        make(name, fn, n, o.draft, **{"max_open": 0.12, **CHECK.get(name, {})})
