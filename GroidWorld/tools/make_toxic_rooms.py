"""The memory delve's third room set, the Toxic Caves: dark radrock caverns of Alex's Caves' toxic caves (no lanterns: the only light is the acid's, the uranium's and the
waste's glow), fouled with toxic waste, with ruined pre-war buildings in them in
the manner of its own toxic ruins (stone and smooth-stone bricks, oxidised copper windows, rusted scrap-metal roofs, rusty scaffolding and
rebar, waste drums), joined by cave tunnels.

    python tools/make_toxic_rooms.py [room ...] [--draft DIR]      (from GroidWorld/)

Every room is drawn by hand: its floor as a map of heights, its head room over that floor, then each ruin, walkway, prop and light placed where
it goes (docs/proposals/DELVE_ROOMS_V2.md). The maps are checked before anything is built: no neighbouring floors more than a block apart.
Writes src/main/resources/data/groidcinematics/structures/toxic/delve/<room>.nbt (or to --draft for a look).
"""
import argparse, math, os, sys

from delve_kit import Room, Palette, check, auto_markers

FOLDER = "toxic/delve"
X = "alexscaves:"
ROCK = X + "radrock"
TOX = Palette(
    wall=[(ROCK, 1)], floor=[(ROCK, 1)], trim=X + "radrock_chiseled", pillar=(X + "rusty_scaffolding", {"bottom": "false"}), stairs=X + "radrock_stairs",
    slab=X + "radrock_slab", rail=X + "rusty_rebar", bars="iron_bars", grate=X + "rusty_scrap_metal_plate", deck=X + "rusty_scrap_metal_plate",
    lamp=X + "radrock_uranium_ore", hanging="chain", chain="chain", liquid=X + "acid",
    door=dict(pillar=(X + "radrock_bricks", {}), lintel=X + "radrock_chiseled", final=ROCK, pool="toxic/delve"),
    markers={"melee": "white_concrete", "ranged": "light_gray_concrete", "skirmisher": "gray_concrete", "brute": "black_concrete",
             "flyer": "yellow_concrete", "support": "cyan_concrete"})
ACID = X + "acid"
WALLS = [("stone_bricks", 5), ("cracked_stone_bricks", 4), ("smooth_stone", 1)]


# ---- drawing a cave ------------------------------------------------------------------------------
def drawn(rows, width):
    """A drawn map: one string per z row, one char per x. Digits are floor heights (the top block's y); '#' is rock; other letters are what the
    room's own legend says."""
    for z, r in enumerate(rows):
        if len(r) != width: raise SystemExit(f"map row {z} is {len(r)} wide, not {width}: {r!r}")
    return {(x, z): c for z, r in enumerate(rows) for x, c in enumerate(r)}


def step_check(cells, floor_of):
    """Every two neighbouring floors at most a block apart: a player steps one."""
    bad = []
    for (x, z), c in cells.items():
        h = floor_of(c)
        if h is None: continue
        for dx, dz in ((1, 0), (0, 1)):
            n = cells.get((x + dx, z + dz))
            hn = floor_of(n) if n else None
            if hn is not None and abs(h - hn) > 1: bad.append(((x, z), (x + dx, z + dz), h, hn))
    if bad: raise SystemExit("floors more than a block apart: " + ", ".join(f"{a}->{b} ({ha}->{hb})" for a, b, ha, hb in bad[:12]))


def carve(R, cells, floor_of, head):
    """Rock everywhere already; for each drawn floor cell, air over its floor for its head room."""
    for (x, z), c in cells.items():
        h = floor_of(c)
        if h is None: continue
        for y in range(h + 1, min(R.sy - 1, h + 1 + head(x, z, c))): R.air(x, y, z)


def soften(R, cells, floor_of, chance=1.0):
    """Half steps where a floor rises a block, so a slope reads as a slope and is walked, never jumped: a bottom slab on the lower cell against
    the higher one; where the higher cell rises again (a run of rises), a radrock stair facing up the run instead, since a slab under a slab
    is still a block's climb."""
    D = ((1, 0, "east"), (-1, 0, "west"), (0, 1, "south"), (0, -1, "north"))
    def higher(x, z, h):
        return [(x + dx, z + dz, f) for dx, dz, f in D if (n := cells.get((x + dx, z + dz))) and floor_of(n) == h + 1]
    rising = {(x, z) for (x, z), c in cells.items() if floor_of(c) is not None and higher(x, z, floor_of(c))}
    for (x, z) in sorted(rising):
        h = floor_of(cells[(x, z)])
        if not R.is_air(x, h + 1, z): continue
        up = higher(x, z, h)
        run = [f for (nx, nz, f) in up if (nx, nz) in rising]
        if run: R.set(x, h + 1, z, X + "radrock_stairs", facing=run[0], half="bottom")
        else: R.set(x, h + 1, z, X + "radrock_slab", type="bottom")


def ceiling(R, x, z):
    """The lowest rock over the air at (x, z)."""
    ys = [y for y in range(R.sy - 1) if R.is_air(x, y, z)]
    return max(ys) + 1 if ys else None


def drip(R, x, z, n, end=None):
    """Rock hanging n from the ceiling at (x, z), its tip a wall (thin) or {end}."""
    c = ceiling(R, x, z)
    if c is None: return
    for k in range(n): R.set(x, c - 1 - k, z, X + ("radrock_wall" if k == n - 1 else "radrock") if end is None or k < n - 1 else end)


def rubble(R, x, y, z, blocks):
    """A heap of rubble from (x, y, z): [(dx, dz, h), ...], cobble, gravel and broken brick."""
    for dx, dz, h in blocks:
        for k in range(h): R.set(x + dx, y + k, z + dz, R.r.choice(["cobblestone", "gravel", "cracked_stone_bricks", "cobblestone", ROCK]))
        if h and R.is_air(x + dx, y + h, z + dz) and R.r.random() < 0.5: R.set(x + dx, y + h, z + dz, "stone_brick_slab", type="bottom")


def dress_walls(R, cells, floor_of, chance=0.35):
    """Rock outcrops where the floor meets the wall (a stair or slab of radrock against it) and ledges where the ceiling meets it (upside-down
    stairs), stained and veined: a cave wall is not a cliff of one block."""
    for (x, z), c in cells.items():
        h = floor_of(c)
        if h is None: continue
        for f, (dx, dz) in (("north", (0, -1)), ("south", (0, 1)), ("west", (-1, 0)), ("east", (1, 0))):
            if cells.get((x + dx, z + dz), "#") != "#": continue
            k = (x * 31 + z * 17 + len(f)) % 100 / 100
            if k < chance and R.is_air(x, h + 1, z) and R.is_air(x, h + 2, z):
                if k < chance / 2: R.set(x, h + 1, z, X + "radrock_stairs", facing=f, half="bottom")
                else: R.set(x, h + 1, z, X + "radrock_slab", type="bottom")
            top = ceiling(R, x, z)
            if top and 0.4 < k < 0.4 + chance and R.is_air(x, top - 1, z) and top - 1 > h + 3:
                R.set(x, top - 1, z, X + "radrock_stairs", facing=f, half="top")
            wy = h + 2 + int(k * 3)
            if R.inside(x + dx, wy, z + dz) and not R.is_air(x + dx, wy, z + dz) and k > 0.82:
                R.set(x + dx, wy, z + dz, X + ("radrock_uranium_ore" if k > 0.93 else "acidic_radrock"))


def stain(R, cells, floor_of, spots, rad):
    """Acidic radrock and gravel worked into the floor round spots: [(x, z), ...]."""
    for (x, z), c in cells.items():
        h = floor_of(c)
        if h is None or not R.get(x, h, z).endswith("radrock"): continue
        d = min(((x - sx) ** 2 + (z - sz) ** 2) ** 0.5 for sx, sz in spots)
        k = (x * 13 + z * 7) % 10
        if d < rad and k < 6 - d: R.set(x, h, z, X + "acidic_radrock")
        elif k == 9 and d < rad + 3: R.set(x, h, z, "gravel")


# ---- the rooms ---------------------------------------------------------------------------------
def ruin(R, x0, z0, x1, z1, fy, height=4, low=(), gone=(), ways=(), windows=(), roof=None, holes=(), rebar=(), floor=("smooth_stone", "polished_andesite")):
    """A small ruined building in Alex's Caves' manner, every choice given: stone-brick walls {height} high with smooth-stone piers at the corners,
    {low} wall cells broken down by a block or two [(x, z, drop)], {gone} cells fallen to the ground, {ways} through it [(x, z)] two high,
    {windows} [(x, y, z, block)], a roof of rusted plate over {roof} (x0, z0, x1, z1) with {holes}, rebar standing out of wall tops
    [(x, z, h)]. Returns the walls' tops."""
    tops = {}
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            edge = x in (x0, x1) or z in (z0, z1)
            corner = x in (x0, x1) and z in (z0, z1)
            R.set(x, fy, z, ("stone_bricks" if edge else floor[(x + z) % 3 == 0]))
            if not edge or (x, z) in gone: continue
            drop = dict(((a, b), d) for a, b, d in low).get((x, z), 0)
            top = fy + height + (1 if corner else 0) - drop
            tops[(x, z)] = top
            for y in range(fy + 1, top + 1): R.set(x, y, z, "smooth_stone") if corner else R.mix(x, y, z, WALLS)
    for (x, z) in ways:
        for y in (fy + 1, fy + 2): R.air(x, y, z)
    for (x, y, z, b) in windows: R.set(x, y, z, b)
    if roof:
        rx0, rz0, rx1, rz1 = roof
        for x in range(rx0, rx1 + 1):
            for z in range(rz0, rz1 + 1):
                if (x, z) not in holes: R.set(x, fy + height + 1, z, X + ("rusty_scrap_metal" if (x in (rx0, rx1) and z in (rz0, rz1)) else "rusty_scrap_metal_plate"))
    for (x, z, h) in rebar:
        for k in range(h): R.set(x, tops.get((x, z), fy + height) + 1 + k, z, X + "rusty_rebar")
    return tops


def rack(R, x0, x1, z, fy, shelf=2, posts=4, full=0.8):
    """A rack of drums along x at z: scaffold posts every {posts}, a plate shelf {shelf} up, drums under and on it."""
    for x in range(x0, x1 + 1):
        if (x - x0) % posts == 0 or x == x1:
            for y in range(fy + 1, fy + shelf + 1): R.set(x, y, z, X + "rusty_scaffolding", bottom="false")
        else:                                                                                 # stocked in order: drums below, barrels on the shelf
            k = x - x0
            if full >= 1 or k % 4 != 2: R.set(x, fy + 1, z, X + "waste_drum", facing="up")
            if full >= 0.8 and k % 2: R.set(x, fy + shelf + 1, z, X + "metal_barrel", facing="up")
        R.set(x, fy + shelf, z, X + "rusty_scrap_metal_plate") if R.is_air(x, fy + shelf, z) else None


def catwalk(R, cells_xz, y, legs=(), rail=()):
    """A walkway of rusted plate at y over [(x, z), ...], scaffold legs under {legs} down to the floor, rebar rail posts at {rail}."""
    for (x, z) in cells_xz:
        R.set(x, y, z, X + "rusty_scrap_metal_plate"); R.air(x, y + 1, z); R.air(x, y + 2, z)
    for (x, z) in legs:
        y0 = y - 1
        while y0 > 0 and R.is_air(x, y0, z): R.set(x, y0, z, X + "rusty_scaffolding", bottom="false"); y0 -= 1
    for (x, z) in rail:
        if R.is_air(x, y + 1, z): R.set(x, y + 1, z, X + "rusty_rebar")


def spill(R, x, z, rad, rng):
    """A spill of toxic waste on the floor round (x, z): unrefined waste and acid-eaten rock, a puddle of acid a block deep in the middle where
    the floor holds it, and a drum tipped over leaking into it. Kept clear of doorways."""
    def floor_y(px, pz):
        for y in range(R.sy - 2, 0, -1):
            if R.is_air(px, y + 1, pz) and R.is_air(px, y + 2, pz) and not R.is_air(px, y, pz) and R.get(px, y, pz) != ACID: return y
        return None
    doors = [p for p, (n, _) in R.b.items() if n.endswith("jigsaw")]
    near = lambda px, pz: any(abs(px - d[0]) + abs(pz - d[2]) <= 3 for d in doors)
    y0 = floor_y(x, z)
    if y0 is None or near(x, z): return
    for px in range(x - rad, x + rad + 1):
        for pz in range(z - rad, z + rad + 1):
            if (px - x) ** 2 + (pz - z) ** 2 > rad * rad + 0.5 or near(px, pz) or not (1 <= px < R.sx - 1 and 1 <= pz < R.sz - 1): continue
            y = floor_y(px, pz)
            if y is None or abs(y - y0) > 1 or not (R.get(px, y, pz).endswith(("radrock", "gravel", "smooth_stone", "andesite", "stone_bricks"))): continue
            k = rng.random()
            if k < 0.55: R.set(px, y, pz, X + "unrefined_waste")
            elif k < 0.8: R.set(px, y, pz, X + "acidic_radrock")
    held = all(not R.is_air(x + dx, y0, z + dz) and R.get(x + dx, y0, z + dz) != ACID for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)))
    if held: R.set(x, y0, z, ACID); R.set(x, y0 - 1, z, X + "unrefined_waste")
    for dx, dz, f in ((1, 0, "west"), (0, 1, "north"), (-1, 0, "east")):
        if R.is_air(x + dx, y0 + 1, z + dz) and floor_y(x + dx, z + dz) == y0 and not near(x + dx, z + dz):
            R.set(x + dx, y0 + 1, z + dz, X + "waste_drum", facing=f); break


def seep(v=0):
    """The Seep: a low radrock cavern where a pre-war pump house has half fallen in beside an acid seep. Its floor dips to the seep in the south
    west (a rusted walkway on scaffold posts runs over the seep's north edge, stepping stones cross it for the bold, a dry way goes round),
    rises to the pump house's foundations in the north and to a ledge along the east where the third way out is; drums dumped in the south
    east round a breathing vent."""
    W, H, D = 23, 13, 21
    rows = [
        # 0         1         2
        # 01234567890123456789012
        "#######################",  # 0
        "##############333######",  # 1
        "###########33333344####",  # 2
        "#########3333333344555#",  # 3
        "#######22333333333455##",  # 4
        "######2223333333334555#",  # 5
        "####2222233333333345555",  # 6
        "###22222223333333344555",  # 7
        "##22222222233333333445#",  # 8
        "##222222222233333333344",  # 9
        "222222222222333333333##",  # 10
        "##222111122222333333333",  # 11
        "##2211AAA11222223333333",  # 12
        "###21AAAAA112222223333#",  # 13
        "###21AsAsA112222222233#",  # 14
        "###211AsAA112222222223#",  # 15
        "####21AAAA112222222222#",  # 16
        "#####211111122222222###",  # 17
        "#######22222222222#####",  # 18
        "##########22222########",  # 19
        "#######################",  # 20
    ]
    cells = drawn(rows, W)
    fl = lambda c: None if c == "#" else 1 if c in "As" else int(c)
    step_check(cells, fl)
    R = Room(W, H, D, 401, v, TOX); R.shell()

    def head(x, z, c):                                                                              # low at the walls, higher over the middle and the ruin
        rock = sum(1 for dx in (-1, 0, 1) for dz in (-1, 0, 1) if cells.get((x + dx, z + dz), "#") == "#")
        base = 7 if 11 <= x <= 18 and 1 <= z <= 8 else 5
        return max(3, base - (1 if rock >= 3 else 0) - (1 if rock >= 5 else 0) + (1 if (x * 7 + z * 3) % 11 == 0 else 0))
    carve(R, cells, fl, head)
    for (x, z), c in cells.items():                                                                 # the seep: acid over acidic rock; stones across it
        if c == "A": R.set(x, 1, z, ACID); R.set(x, 0, z, X + "acidic_radrock")
        if c == "s": R.set(x, 1, z, X + "radrock_chiseled")
        h = fl(c)
        if h is not None and c not in "As" and 2 <= x <= 12 and 10 <= z <= 18 and (x * 3 + z) % 4: R.set(x, h, z, X + "acidic_radrock")   # its stain round it
    soften(R, cells, fl)

    # the pump house: stone-brick walls broken to different heights, copper windows, half its roof of rusted plate, its north east corner fallen
    x0, x1, z0, z1, fy = 11, 17, 2, 7, 3
    tops = {}
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            wall = x in (x0, x1) or z in (z0, z1)
            R.set(x, fy, z, "stone_bricks" if wall else ("smooth_stone" if (x + z) % 3 else "polished_andesite"))
            if not wall: continue
            fallen = x >= x1 - 1 and z <= z0 + 1
            top = fy + (1 if fallen else 4) - (1 if (x + z) % 5 == 0 and not fallen else 0)
            tops[(x, z)] = top
            for y in range(fy + 1, top + 1): R.mix(x, y, z, WALLS)
    for x in (14, 15):                                                                              # the way in on the south side
        for y in (fy + 1, fy + 2): R.air(x, y, z1)
    R.set(13, fy + 3, z1, "stone_brick_stairs", facing="south", half="top"); R.set(16, fy + 3, z1, "stone_brick_stairs", facing="south", half="top")
    for (x, y, z, n) in ((x0, fy + 2, 4, "oxidized_copper"), (x0, fy + 2, 5, "oxidized_cut_copper"), (x0, fy + 3, 4, "oxidized_cut_copper"),
                         (13, fy + 2, z0, "oxidized_copper"), (x0, fy + 3, 5, "air")):
        R.set(x, y, z, n)
    for x in range(x0, 15):                                                                         # what is left of the roof, holed
        for z in range(z0, z1 + 1):
            if (x, z) not in ((13, 4), (12, 6), (14, 3)): R.set(x, fy + 5, z, X + "rusty_scrap_metal_plate")
    for (x, z) in ((x0, z0), (x0, z1), (14, z0), (14, z1)): R.set(x, fy + 5, z, X + "rusty_scrap_metal")
    for (x, z, h) in ((15, z0, 2), (x1, 5, 1), (12, z1, 2), (x1, 3, 2)):                            # rebar out of the broken wall tops
        for k in range(h): R.set(x, tops.get((x, z), fy + 4) + 1 + k, z, X + "rusty_rebar")
    rubble(R, 17, 4, 1, [(0, 0, 1), (1, 1, 1), (1, 2, 1), (0, 2, 0)])                              # the fallen corner's bricks outside it
    rubble(R, 16, 4, 3, [(0, 0, 1), (-1, 0, 1)])
    for y in range(fy + 1, fy + 6): R.set(x1 + 1, y, 6, X + "rusty_scaffolding", bottom="false")       # a scaffold against the east wall, up to the roof line
    R.set(15, fy + 5, 7, "stone_brick_stairs", facing="west")                                      # a fallen coping block: the step from the wall onto the roof
    # inside: the pump on a plinth, a bench, drums, a chain hanging from the roof
    R.set(12, fy + 1, 3, X + "metal_barrel", facing="up"); R.set(12, fy + 2, 3, X + "rusty_scrap_metal_plate")
    R.set(12, fy + 1, 6, X + "waste_drum", facing="up"); R.set(13, fy + 1, 6, X + "waste_drum", facing="east")
    R.set(13, fy + 1, 3, "smithing_table"); R.set(16, fy + 1, 6, "chest", facing="west")
    R.set(15, fy + 1, 4, "stone_brick_slab", type="bottom"); R.set(15, fy + 2, 4, X + "scrap_metal"); R.set(15, fy + 3, 4, "lightning_rod")
    R.set(16, fy + 1, 4, "cauldron")
    R.set(13, fy + 4, 5, "chain", axis="y"); R.air(13, fy + 3, 5)
    R.set(12, fy + 1, 4, "cobweb"); R.set(16, fy + 3, 6, "cobweb")

    # the walkway over the seep's north edge: rusted plate on scaffold posts, a rebar rail on its seep side
    wy = 3
    for x in range(4, 11):
        R.set(x, wy, 12, X + "rusty_scrap_metal_plate")
        if x in (4, 7, 10):
            for y in range(1, wy): R.set(x, y, 12, X + "rusty_scaffolding", bottom="false")
        if x % 2 == 0: R.set(x, wy + 1, 13, X + "rusty_rebar") if R.is_air(x, wy + 1, 13) else None
    for x in range(4, 11): R.air(x, wy + 1, 12); R.air(x, wy + 2, 12)
    R.set(3, wy, 12, X + "radrock_slab", type="top") if R.is_air(3, wy, 12) else None
    R.set(11, wy, 12, X + "radrock_slab", type="top") if R.is_air(11, wy, 12) else None

    # the east ledge: boulders on its lip, uranium in its wall, a rebar stub by the way out
    for (x, z) in ((18, 8), (19, 10)): R.set(x, fl(cells[(x, z)]) + 1, z, X + "radrock_wall")
    for (x, y, z) in ((22, 7, 4), (21, 8, 2), (21, 7, 12), (22, 8, 8)): R.set(x, y, z, X + "radrock_uranium_ore")
    R.set(20, 6, 9, X + "rusty_rebar"); R.air(20, 7, 9)

    # the drum dump in the south east, round a vent: drums standing and tipped, a rusted plate leaning, sulfur where the vent breathes
    for (x, z, f) in ((16, 16, "up"), (17, 17, "east"), (18, 16, "up"), (15, 17, "north"), (19, 15, "up"), (18, 17, "up"), (20, 14, "west")):
        y = fl(cells[(x, z)]) + 1
        R.set(x, y, z, X + "waste_drum", facing=f)
    R.set(18, 4, 16, X + "waste_drum", facing="up")
    if R.is_air(19, 3, 16): R.set(19, 3, 16, X + "rusty_scrap_metal_plate")
    R.set(17, 2, 15, X + "geothermal_vent")
    for (x, z) in ((16, 14), (18, 14), (17, 13)): R.set(x, 3, z, X + "sulfur_bud_small", facing="up")
    for (x, z) in ((15, 15), (19, 17), (17, 14), (6, 13), (8, 15), (7, 16)):                         # sulfur hanging over the vent and the seep
        c = ceiling(R, x, z)
        if c: R.set(x, c - 1, z, X + R.r.choice(["sulfur_cluster", "sulfur_bud_large"]), facing="down")
    for (x, z) in ((4, 15), (10, 17), (5, 11)):
        h = fl(cells[(x, z)])
        if R.is_air(x, h + 1, z): R.set(x, h + 1, z, X + "sulfur_bud_medium", facing="up")

    # drips from the ceiling, stalagmites by the west way in (cover), rubble at the cave's foot
    for (x, z, n) in ((8, 6, 2), (6, 9, 1), (12, 10, 2), (19, 13, 1), (3, 8, 1), (9, 16, 1)): drip(R, x, z, n)
    for (x, z, h) in ((5, 8, 2), (9, 13, 1), (3, 11, 2), (7, 4, 1)):
        for k in range(h): R.set(x, fl(cells[(x, z)]) + 1 + k, z, X + ("radrock_wall" if k == h - 1 else "radrock"))
    rubble(R, 9, 3, 18, [(0, 0, 1), (1, 0, 1)])
    rubble(R, 2, 3, 8, [(0, 0, 1)])
    for (x, y, z) in ((1, 4, 9), (2, 5, 6), (4, 4, 16), (8, 5, 19), (12, 6, 19), (6, 5, 3)): R.set(x, y, z, X + "radrock_uranium_ore")

    # a pipe from the pump house to the seep on scaffold legs, broken at its end over the acid
    for x in range(7, 11): R.set(x, 4, 5, "lightning_rod", facing="east")
    R.set(6, 4, 5, "waxed_weathered_cut_copper")                                                     # the elbow
    for z in range(6, 11): R.set(6, 4, z, "lightning_rod", facing="south")
    R.air(6, 4, 9)                                                                                   # a gap where it rusted through
    for (x, z) in ((9, 5), (6, 7), (6, 10)):
        for y in range(3, 4): R.set(x, y, z, X + "rusty_scaffolding", bottom="false")
    # a slab of the pump house's roof thrown out onto rubble in the middle of the floor: cover, and a rebar stub out of it
    rubble(R, 9, 3, 7, [(0, 0, 1), (1, 0, 1), (0, 1, 1)])
    for (x, z, n) in ((8, 7, "smooth_stone_slab"), (9, 8, "smooth_stone"), (10, 8, "stone_brick_slab"), (8, 8, "smooth_stone_slab"), (10, 7, "smooth_stone")):
        y = 4 if n.endswith("slab") and (x, z) != (9, 8) else 4
        R.set(x, y, z, n, type="top" if n.endswith("slab") else None) if n.endswith("slab") else R.set(x, y, z, n)
    R.set(9, 5, 8, X + "rusty_rebar")
    # the corner of a second building in the south east, a window left in it: cover beside the drums
    for (x, z, top) in ((13, 13, 5), (13, 14, 5), (13, 15, 4), (14, 13, 5), (15, 13, 4)):
        for y in range(3, top + 1): R.mix(x, y, z, WALLS)
    R.set(13, 4, 14, "oxidized_cut_copper"); R.set(14, 6, 13, X + "rusty_rebar") if R.is_air(14, 6, 13) else None
    R.set(13, 6, 13, X + "rusty_scrap_metal_plate")
    dress_walls(R, cells, fl)
    stain(R, cells, fl, [(8, 14), (17, 15), (20, 6)], 4)

    R.door("west", 10, 2); R.door("north", 15, 3); R.door("east", 7, 5)
    for (x, y, z, w) in ((14, 4, 5, "melee"), (20, 6, 5, "ranged"), (16, 3, 12, "melee"), (8, 3, 9, "skirmisher"), (13, 3, 15, "melee"), (7, 4, 12, "ranged")):
        R.marker(x, y, z, w)
    return R


def drum_cache(v=0):
    """The Drum Cache: a store cave where drums were racked in aisles before the roof came in. A storage shed against the north wall, its east end
    fallen; racks of drums in rows to fight between; a rock shelf in the west with a rusted catwalk off it that ends on a stack of crates you
    step down; a puddle of acid in the south east hollow. Ways out west (off the shelf), south and east (in the hollow)."""
    W, H, D = 21, 12, 19
    rows = [
        # 012345678901234567890
        "#####################",  # 0
        "#######2222222#######",  # 1
        "#####222222222222####",  # 2
        "####22222222222222###",  # 3
        "###3222222222222222##",  # 4
        "##33222222222222222##",  # 5
        "##43222222222222222##",  # 6
        "#443222222222222222##",  # 7
        "#4432222222222222221#",  # 8
        "44432222222222222211#",  # 9
        "#4432222222222222211#",  # 10
        "##432222222222222111#",  # 11
        "##332222222222211112#",  # 12
        "###3222222222221AAA##",  # 13
        "####222222222211AA###",  # 14
        "#####2222222222111###",  # 15
        "######22222222222####",  # 16
        "#########22222#######",  # 17
        "#####################",  # 18
    ]
    cells = drawn(rows, W)
    fl = lambda c: None if c == "#" else 1 if c == "A" else int(c)
    step_check(cells, fl)
    R = Room(W, H, D, 402, v, TOX); R.shell()

    def head(x, z, c):
        rock = sum(1 for dx in (-1, 0, 1) for dz in (-1, 0, 1) if cells.get((x + dx, z + dz), "#") == "#")
        base = 6 if z <= 6 else 5
        return max(3, base - (1 if rock >= 3 else 0) - (1 if rock >= 5 else 0) + (1 if (x * 5 + z * 3) % 13 == 0 else 0))
    carve(R, cells, fl, head)
    for (x, z), c in cells.items():
        if c == "A": R.set(x, 1, z, ACID); R.set(x, 0, z, X + "acidic_radrock")
    soften(R, cells, fl)
    ruin(R, 6, 1, 14, 5, 2, height=3, low=((12, 1, 1), (13, 1, 2)), gone=((14, 2), (14, 3), (14, 1), (13, 5)), ways=((9, 5), (10, 5)),
         windows=((6, 4, 3, "oxidized_cut_copper"), (8, 4, 1, "oxidized_copper")), roof=(6, 1, 11, 5), holes=((8, 3), (10, 2)), rebar=((12, 5, 2), (13, 2, 1)))
    rubble(R, 14, 3, 2, [(0, 0, 1), (1, 0, 1), (0, 1, 1), (1, 1, 0), (-1, 3, 1)])
    for (x, z) in ((7, 2), (7, 3), (8, 2)): R.set(x, 3, z, X + "waste_drum", facing="up")
    R.set(7, 4, 2, X + "metal_barrel", facing="up"); R.set(11, 3, 2, "barrel", facing="up"); R.set(11, 3, 4, "chest", facing="west")
    R.set(9, 5, 3, "chain", axis="y"); R.air(9, 4, 3); R.set(10, 3, 4, "cobweb")
    rack(R, 6, 14, 8, 2); rack(R, 6, 14, 11, 2, full=0.65); rack(R, 7, 13, 14, 2, posts=3, full=0.7)
    catwalk(R, [(x, 6) for x in range(4, 9)], 4, legs=((5, 6), (8, 6)), rail=((5, 7), (7, 7)))
    R.set(9, 3, 6, "barrel", facing="up"); R.set(9, 3, 7, "barrel", facing="up")                     # the crates at the catwalk's end: a step down
    for (x, z) in ((16, 9), (18, 12), (5, 15), (12, 16)): R.set(x, fl(cells[(x, z)]) + 1, z, X + "waste_drum", facing=R.r.choice(["up", "north", "east"]))
    for (x, z) in ((15, 6), (16, 4)): R.set(x, 3, z, X + "rusty_scaffolding", bottom="false")
    R.set(16, 3, 4, X + "rusty_scaffolding", bottom="false"); R.set(16, 4, 4, X + "rusty_scrap_metal_plate")
    R.set(15, 3, 8, X + "rusty_rebar"); R.set(15, 4, 8, X + "rusty_rebar"); R.air(15, 5, 8)
    R.set(5, 3, 11, X + "rusty_rebar"); R.air(5, 4, 11)
    for (x, z) in ((16, 13), (17, 14), (18, 13)): R.set(x, 2, z, X + "sulfur_bud_small", facing="up") if R.is_air(x, 2, z) else None
    for (x, z, n) in ((10, 9, 1), (4, 4, 1), (17, 6, 2), (12, 15, 1)): drip(R, x, z, n)
    dress_walls(R, cells, fl)
    stain(R, cells, fl, [(16, 13), (11, 4)], 3)
    for (x, y, z) in ((0, 6, 7), (20, 3, 11), (3, 5, 15), (15, 5, 1)): R.set(x, y, z, X + "radrock_uranium_ore")
    R.door("west", 9, 4); R.door("south", 11, 2); R.door("east", 9, 1)
    for (x, y, z, w) in ((10, 3, 3, "melee"), (6, 5, 6, "ranged"), (10, 3, 9, "melee"), (12, 3, 12, "skirmisher"), (16, 2, 11, "brute"), (8, 3, 16, "melee")):
        R.marker(x, y, z, w)
    return R


def sulfur_grotto(v=0):
    """The Sulfur Grotto: a cave that climbs in rock terraces from an acid pool at its foot to a high ledge, sulfur crystals growing up from the
    terraces and down from the roof, vents breathing on two of them; a rusted scaffold tower climbs beside the terraces for a quicker way up,
    and a prospector's lean-to stands on the middle terrace. Ways out at the foot (south), half way (east) and at the top (north)."""
    W, H, D = 19, 16, 23
    rows = [
        # 0123456789012345678
        "###################",  # 0
        "######77777########",  # 1
        "#####777777777#####",  # 2
        "####77777777766####",  # 3
        "###6667777776666###",  # 4
        "###666666666666655#",  # 5
        "##55556666666555555",  # 6
        "##555555555555554##",  # 7
        "##44445555554444444",  # 8
        "#444444444444444444",  # 9
        "##44444333344444444",  # 10
        "##444333333333344##",  # 11
        "###3333333333333###",  # 12
        "###3333222223333###",  # 13
        "####332222222333###",  # 14
        "####2222222222333##",  # 15
        "####22221111122222#",  # 16
        "#####2211AAA112222#",  # 17
        "#####2211AAA11222##",  # 18
        "######2211111222###",  # 19
        "#######22222222####",  # 20
        "#########222#######",  # 21
        "###################",  # 22
    ]
    cells = drawn(rows, W)
    fl = lambda c: None if c == "#" else 1 if c == "A" else int(c)
    step_check(cells, fl)
    R = Room(W, H, D, 403, v, TOX); R.shell()

    def head(x, z, c):
        rock = sum(1 for dx in (-1, 0, 1) for dz in (-1, 0, 1) if cells.get((x + dx, z + dz), "#") == "#")
        return max(3, 6 - (1 if rock >= 3 else 0) - (1 if rock >= 5 else 0) + (2 if 6 <= x <= 12 and 9 <= z <= 17 else 0))
    carve(R, cells, fl, head)
    for (x, z), c in cells.items():
        if c == "A": R.set(x, 1, z, ACID); R.set(x, 0, z, X + "acidic_radrock")
    soften(R, cells, fl)
    for (x, z, h, f) in ((5, 12, 3, "up"), (13, 13, 2, "up"), (4, 9, 2, "up"), (14, 6, 3, "up"), (8, 4, 2, "up"), (11, 15, 1, "up")):   # crystals growing up
        y = fl(cells[(x, z)]) + 1
        for k in range(h - 1): R.set(x, y + k, z, X + "sulfur")
        R.set(x, y + h - 1, z, X + "sulfur_cluster", facing=f)
    for (x, z) in ((9, 12), (7, 14), (12, 10), (10, 7), (6, 16), (13, 17), (9, 3)):                   # and down from the roof
        c = ceiling(R, x, z)
        if c:
            R.set(x, c - 1, z, X + "sulfur"); R.set(x, c - 2, z, X + R.r.choice(["sulfur_cluster", "sulfur_bud_large"]), facing="down")
    for (x, z) in ((7, 11), (12, 6)): R.set(x, fl(cells[(x, z)]), z, X + "geothermal_vent")
    for z in range(9, 18): pass
    for y in range(2, 9): R.set(15, y, 15, X + "rusty_scaffolding", bottom="false")                   # the scaffold tower beside the terraces
    for y in range(4, 9): R.set(15, y, 14, X + "rusty_scaffolding", bottom="false")
    catwalk(R, [(15, 13), (15, 12), (15, 11)], 7, rail=((16, 12),))
    R.set(15, 8, 15, X + "rusty_scaffolding", bottom="false")
    for (x, z) in ((5, 9), (5, 10), (6, 9)): R.set(x, 5, z, X + "rusty_rebar") if R.is_air(x, 5, z) else None   # the prospector's lean-to
    for (x, z) in ((4, 9), (4, 10), (5, 9), (5, 10), (6, 9), (6, 10)): R.set(x, 7, z, X + "rusty_scrap_metal_plate")
    for (x, z) in ((4, 11), (6, 11)):
        for y in (5, 6): R.set(x, y, z, X + "rusty_rebar")
    R.set(4, 5, 9, "chest", facing="south") if R.is_air(4, 5, 9) else None
    R.set(6, 5, 10, "campfire", lit="false") if R.is_air(6, 5, 10) else None
    R.set(5, 6, 10, "chain", axis="y"); R.air(5, 5, 10)
    for (x, z) in ((10, 19), (15, 16), (5, 15)): R.set(x, fl(cells[(x, z)]) + 1, z, X + "waste_drum", facing=R.r.choice(["up", "east"]))
    rubble(R, 13, 6, 3, [(0, 0, 1), (1, 0, 1)])
    for (x, z, n) in ((8, 9, 2), (11, 13, 1), (6, 6, 1), (13, 9, 2)): drip(R, x, z, n)
    dress_walls(R, cells, fl)
    stain(R, cells, fl, [(10, 17), (7, 11), (12, 6)], 3)
    for (x, y, z) in ((1, 7, 9), (18, 7, 6), (2, 9, 4), (16, 5, 16), (3, 3, 18), (12, 10, 1)): R.set(x, y, z, X + "radrock_uranium_ore")
    R.set(9, 3, 21, X + "rusty_rebar"); R.air(9, 4, 20) if R.is_air(9, 4, 20) else None
    R.door("south", 10, 2); R.door("east", 9, 4); R.door("north", 8, 7)
    for (x, y, z, w) in ((9, 8, 3, "ranged"), (14, 7, 6, "ranged"), (8, 5, 9, "melee"), (10, 4, 12, "melee"), (8, 3, 15, "skirmisher"), (15, 8, 12, "support")):
        R.marker(x, y, z, w)
    return R


def outlined(extents, floor):
    """A cave's cells from its outline, drawn row by row as (x from, x to) for each z, and its floor as a function of (x, z): a char
    (a digit, 'A' for acid, '#' for rock)."""
    cells = {}
    W = max(b for a, b in extents) + 1
    for z, (a, b) in enumerate(extents):
        for x in range(W + 1):
            cells[(x, z)] = floor(x, z) if a <= x <= b else "#"
    return cells


def headroom(cells, base, bonus=lambda x, z: 0):
    def head(x, z, c):
        rock = sum(1 for dx in (-1, 0, 1) for dz in (-1, 0, 1) if cells.get((x + dx, z + dz), "#") == "#")
        return max(3, base - (1 if rock >= 3 else 0) - (1 if rock >= 5 else 0) + (1 if (x * 7 + z * 3) % 11 == 0 else 0) + bonus(x, z))
    return head


def acid_cells(R, cells, y=1):
    for (x, z), c in cells.items():
        if c == "A": R.set(x, y, z, ACID); R.set(x, y - 1, z, X + "acidic_radrock")


FL = lambda c: None if c == "#" else 1 if c == "A" else int(c)


def collapsed_street(v=0):
    """The Collapsed Street: a cave pocket over a short street of the old town, two ruined buildings facing each other across cracked paving.
    The north one a row of rooms with its roof half gone, the south one a shop with copper windows, its back room behind a partition and its
    east wall fallen into the street; street lamps on rebar; a slab of roof down across the street as cover. Ways out west and east along the
    street, and north up a rock rise."""
    ext = [(9, 21), (6, 23), (4, 24), (3, 25), (2, 25), (2, 25), (1, 25), (1, 25), (1, 25), (0, 26), (1, 25), (1, 25), (2, 25), (2, 25), (3, 24),
           (3, 23), (4, 22), (6, 20), (9, 17)]
    ext = [(99, 0)] + ext + [(99, 0)]
    cells = outlined(ext, lambda x, z: "3" if (x >= 19 and z <= 2) else "2")
    step_check(cells, FL)
    R = Room(27, 13, 21, 404, v, TOX); R.shell()
    carve(R, cells, FL, headroom(cells, 6, lambda x, z: 1 if (3 <= x <= 24 and (2 <= z <= 7 or 12 <= z <= 18)) else 0))
    soften(R, cells, FL)
    for x in range(1, 26):                                                                        # the street: cracked paving, curbs of slab
        for z in range(8, 12):
            if FL(cells[(x, z)]) == 2: R.set(x, 2, z, R.r.choice(["smooth_stone", "smooth_stone", "polished_andesite", "cracked_stone_bricks", "gravel", "andesite"]))
        for z in (8, 11):
            if R.r.random() < 0.6 and R.is_air(x, 3, z) and 2 < x < 25: R.set(x, 3, z, "smooth_stone_slab", type="bottom")
    ruin(R, 3, 2, 12, 7, 2, height=4, low=((4, 7, 1), (11, 2, 2), (12, 4, 1)), gone=((12, 2), (12, 3)), ways=((5, 7), (10, 7), (8, 4)),
         windows=((7, 4, 7, "oxidized_cut_copper"), (8, 4, 7, "oxidized_cut_copper"), (3, 4, 4, "oxidized_copper")), roof=(3, 2, 7, 7), holes=((5, 4), (6, 6)),
         rebar=((9, 2, 2), (11, 7, 1)))
    for z in range(3, 7): R.set(8, 3, z, "stone_bricks"); R.set(8, 4, z, "cracked_stone_bricks")      # the partition between its rooms
    R.air(8, 3, 4); R.air(8, 4, 4)
    R.set(4, 3, 3, "gray_bed", facing="east", part="foot"); R.set(5, 3, 3, "gray_bed", facing="east", part="head")
    R.set(6, 3, 3, "barrel", facing="up"); R.set(7, 3, 6, "chest", facing="north"); R.set(10, 3, 3, "crafting_table"); R.set(11, 3, 5, X + "metal_barrel", facing="up")
    R.set(9, 3, 6, X + "waste_drum", facing="up"); R.set(5, 5, 5, "chain", axis="y"); R.air(5, 4, 5)
    ruin(R, 13, 12, 24, 18, 2, height=5, low=((24, 13, 3), (24, 14, 4), (24, 15, 4), (24, 16, 3), (13, 18, 2), (18, 18, 1)), gone=((24, 17),),
         ways=((16, 12), (21, 12), (18, 15)),
         windows=tuple((x, y, 12, "oxidized_cut_copper") for x in (14, 15, 19, 20, 22) for y in (4, 5)) + ((13, 4, 15, "oxidized_copper"),),
         rebar=((13, 12, 2), (18, 18, 2), (20, 18, 1), (24, 12, 1)))
    for x in range(14, 24): R.set(x, 3, 15, "stone_bricks") if x != 18 else None                     # the shop's partition, a counter in front
    for x in range(14, 24): R.set(x, 4, 15, "cracked_stone_bricks") if x not in (18, 17) else None
    for x in (14, 15, 16): R.set(x, 3, 14, "smooth_stone_slab", type="top")
    R.set(22, 3, 13, X + "metal_barrel", facing="up"); R.set(23, 3, 13, X + "metal_barrel", facing="up"); R.set(19, 3, 17, "chest", facing="north")
    R.set(15, 3, 17, X + "waste_drum", facing="up"); R.set(16, 3, 17, X + "waste_drum", facing="up"); R.set(22, 3, 17, "cauldron")
    rubble(R, 25, 3, 13, [(0, 0, 1), (0, 1, 2), (0, 2, 1), (0, 3, 1)])                               # the shop's fallen east wall
    for (x, z) in ((6, 10), (19, 9)):                                                               # street lamps
        for y in (3, 4, 5): R.set(x, y, z, X + "rusty_rebar")
        R.air(x, 6, z)
    rubble(R, 11, 3, 9, [(0, 0, 1), (1, 1, 1), (2, 0, 1)])                                         # a slab of roof down across the street
    for (x, z) in ((10, 9), (11, 10), (12, 9), (12, 10), (13, 10)): R.set(x, 4, z, X + "rusty_scrap_metal_plate") if R.is_air(x, 4, z) else None
    for (x, z) in ((3, 9), (23, 10), (16, 8), (1, 11)): R.set(x, 3, z, X + "waste_drum", facing=R.r.choice(["up", "east"])) if R.is_air(x, 3, z) else None
    for (x, z, n) in ((14, 6, 1), (8, 15, 1), (2, 13, 2), (24, 6, 1)): drip(R, x, z, n)
    dress_walls(R, cells, FL)
    stain(R, cells, FL, [(2, 14), (24, 9)], 3)
    for (x, y, z) in ((0, 5, 6), (26, 5, 13), (8, 6, 19), (14, 6, 1)): R.set(x, y, z, X + "radrock_uranium_ore")
    R.door("west", 10, 2); R.door("east", 10, 2); R.door("north", 21, 3)
    for (x, y, z, w) in ((10, 3, 5, "melee"), (5, 3, 6, "melee"), (20, 3, 10, "skirmisher"), (18, 3, 16, "brute"), (15, 3, 13, "ranged"), (21, 4, 3, "ranged")):
        R.marker(x, y, z, w)
    return R


def acid_crossing(v=0):
    """The Acid Crossing: an acid stream cuts the cave north to south, its west bank lower than its east; an old stone road bridge still spans it
    (its parapet broken, an arch under it), and further down a rusted catwalk on scaffold legs. A toll hut's ruin on the west bank, drums
    dumped on the east. Ways out west and east by the bridge, and north on the high bank."""
    ext = [(99, 0), (5, 19), (3, 21), (2, 22), (2, 22), (1, 23), (1, 23), (1, 23), (1, 23), (0, 24), (1, 23), (1, 23), (2, 22), (2, 22), (2, 22),
           (3, 21), (4, 20), (6, 18), (99, 0)]
    def f(x, z):
        if x <= 9: return "3"
        if x == 10: return "2"
        if 11 <= x <= 13: return "A"
        if x == 14: return "2"
        if x == 15: return "3"
        return "4"
    cells = outlined(ext, f)
    step_check(cells, FL)
    R = Room(25, 13, 19, 405, v, TOX); R.shell()
    carve(R, cells, FL, headroom(cells, 6, lambda x, z: 1 if 9 <= x <= 15 else 0))
    acid_cells(R, cells)
    soften(R, cells, FL)
    for x in range(9, 16):                                                                        # the bridge: a stone road on an arch, parapet broken
        for z in (7, 8, 9):
            R.set(x, 4, z, "stone_bricks" if z == 8 else R.r.choice(["stone_bricks", "cracked_stone_bricks", "polished_andesite"]))
            for y in range(5, 7): R.air(x, y, z)
        if x in range(10, 15): R.set(x, 3, 7, "stone_brick_stairs", facing="north", half="top"); R.set(x, 3, 9, "stone_brick_stairs", facing="south", half="top")
        for z in (6, 10):
            if R.r.random() < 0.6 and x not in (9, 15): R.set(x, 5, z, "stone_brick_wall") if R.is_air(x, 5, z) else None
            R.set(x, 4, z, "stone_brick_slab", type="top") if R.is_air(x, 4, z) else None
    for z in (7, 8, 9): R.set(9, 4, z, "stone_brick_stairs", facing="east", half="bottom")             # a step up onto it from the low bank
    for z in (7, 8, 9): R.set(11, 2, z, "stone_bricks"); R.set(13, 2, z, "stone_bricks"); R.set(11, 3, z, "stone_bricks"); R.set(13, 3, z, "stone_bricks")   # its piers
    catwalk(R, [(x, 14) for x in range(10, 15)], 3, legs=((10, 14), (14, 14)), rail=((11, 15), (13, 15), (12, 13)))
    ruin(R, 2, 3, 6, 6, 3, height=3, low=((6, 3, 1), (2, 6, 2)), gone=((6, 6),), ways=((6, 4), (4, 6)), windows=((2, 5, 4, "oxidized_cut_copper"),),
         roof=(2, 3, 5, 5), holes=((3, 4),), rebar=((6, 5, 2),))
    R.set(3, 4, 4, "barrel", facing="up"); R.set(5, 4, 5, "lectern", facing="east")
    for (x, z, f) in ((18, 3, "up"), (19, 3, "up"), (19, 4, "east"), (20, 5, "up"), (21, 12, "up"), (20, 13, "north")):
        R.set(x, 5, z, X + "waste_drum", facing=f)
    R.set(19, 6, 3, X + "metal_barrel", facing="up")
    for (x, z) in ((16, 8), (16, 10)):
        for y in (5, 6): R.set(x, y, z, X + "rusty_rebar")
        R.air(x, 7, z)
    R.set(8, 4, 13, X + "rusty_rebar"); R.air(8, 5, 13)
    for (x, z) in ((10, 3), (14, 12), (10, 16)): R.set(x, 3, z, X + "sulfur_bud_medium", facing="up") if R.is_air(x, 3, z) else None
    for (x, z) in ((12, 4), (12, 12), (11, 16)):
        c = ceiling(R, x, z)
        if c: R.set(x, c - 1, z, X + "sulfur_cluster", facing="down")
    for (x, z, h) in ((6, 10, 2), (18, 8, 1), (4, 14, 2), (20, 15, 2)):
        for k in range(h): R.set(x, FL(cells[(x, z)]) + 1 + k, z, X + ("radrock_wall" if k == h - 1 else "radrock"))
    for (x, z, n) in ((7, 8, 1), (17, 5, 2), (5, 12, 1), (19, 11, 1)): drip(R, x, z, n)
    dress_walls(R, cells, FL)
    stain(R, cells, FL, [(12, 3), (12, 15)], 3)
    for (x, y, z) in ((0, 5, 7), (24, 6, 11), (6, 6, 1), (17, 7, 17)): R.set(x, y, z, X + "radrock_uranium_ore")
    R.door("west", 9, 3); R.door("east", 9, 4); R.door("north", 17, 4)
    for (x, y, z, w) in ((12, 5, 8, "brute"), (19, 5, 9, "ranged"), (4, 4, 10, "melee"), (7, 4, 15, "melee"), (20, 5, 16, "skirmisher"), (18, 5, 5, "ranged")):
        R.marker(x, y, z, w)
    return R


def reactor_pit(v=0):
    """The Reactor Pit: a round sunken pit where a small reactor stood, its containment ring broken open (smooth stone and copper), uranium rods
    still standing in it, acid in its bottom; a rock rim round it with two ramps down, the control shack's ruin on the rim. Ways out on the rim:
    south, west and east."""
    c = 12
    ext = [(99, 0)]
    for z in range(1, 24):
        dz = z - c
        half = int((11.6 ** 2 - dz * dz) ** 0.5) if abs(dz) < 11.6 else -1
        ext.append((c - half, c + half) if half >= 0 else (99, 0))
    ext.append((99, 0))
    def f(x, z):
        d = ((x - c) ** 2 + (z - c) ** 2) ** 0.5
        if d < 3.2: return "A"
        if d < 6: return "1"
        if d < 7.2: return "2"
        return "4" if d >= 8.2 else "3"
    cells = outlined(ext, f)
    step_check(cells, FL)
    R = Room(25, 14, 25, 406, v, TOX); R.shell()
    carve(R, cells, FL, headroom(cells, 6, lambda x, z: 2 if ((x - c) ** 2 + (z - c) ** 2) < 64 else 0))
    for (x, z), ch in cells.items():
        if ch == "A": R.set(x, 1, z, ACID); R.set(x, 0, z, X + "acidic_radrock")
    soften(R, cells, FL)
    for (x, z), ch in cells.items():                                                                # the broken containment ring on the pit's lip
        d = ((x - c) ** 2 + (z - c) ** 2) ** 0.5
        if 6 <= d < 7.2:
            import math
            a = math.degrees(math.atan2(z - c, x - c)) % 360
            if 40 < a < 75 or 200 < a < 235: continue                                                 # its breaches, where the ramps go down
            top = 4 + (1 if (x + z) % 3 else 0) - (2 if 120 < a < 160 else 0)
            for y in range(3, top + 1): R.set(x, y, z, "smooth_stone" if y != 4 else "waxed_oxidized_cut_copper")
    for (x, z) in ((c - 1, c), (c + 1, c - 1), (c, c + 1), (c + 2, c + 1), (c - 2, c - 1)):          # rods standing in the pit, some snapped
        for y in range(2, 2 + 2 + (x + z) % 3): R.set(x, y, z, X + "uranium_rod", axis="y")
    R.set(c, 1, c, X + "block_of_uranium"); R.set(c, 2, c, X + "uranium_rod", axis="y")
    ruin(R, 15, 18, 20, 22, 4, height=3, low=((15, 18, 2), (20, 20, 1)), gone=((17, 18),), ways=((17, 18), (16, 18)),
         windows=((20, 6, 19, "oxidized_cut_copper"), (18, 6, 22, "oxidized_copper")), roof=(16, 19, 20, 22), holes=((18, 20),), rebar=((15, 22, 2),))
    for x in (16, 17, 18): R.set(x, 5, 21, R.r.choice(["observer", "dropper", "lever"]), facing="north")
    R.set(19, 5, 20, "chest", facing="west")
    for (x, z) in ((4, 5), (20, 4), (3, 15)):                                                        # rebar stubs round the rim
        if FL(cells.get((x, z), "#")) == 4:
            for y in (5, 6): R.set(x, y, z, X + "rusty_rebar")
            R.air(x, 7, z)
    for (x, z, f) in ((5, 9, "up"), (6, 18, "up"), (19, 6, "east"), (7, 4, "up"), (21, 13, "up")):
        if FL(cells.get((x, z), "#")) is not None: R.set(x, FL(cells[(x, z)]) + 1, z, X + "waste_drum", facing=f)
    for (x, z) in ((c, c - 2), (c - 3, c + 2), (c + 3, c)):
        cc = ceiling(R, x, z)
        if cc: R.set(x, cc - 1, z, X + "sulfur_cluster", facing="down")
    for (x, z, n) in ((5, 12, 1), (19, 9, 1), (9, 19, 2), (14, 4, 1)): drip(R, x, z, n)
    rubble(R, 9, 4, 4, [(0, 0, 1), (1, 0, 1)])
    dress_walls(R, cells, FL)
    stain(R, cells, FL, [(c, c)], 6)
    for (x, y, z) in ((0, 6, 12), (24, 6, 10), (12, 6, 0), (6, 7, 22)): R.set(x, y, z, X + "radrock_uranium_ore")
    R.door("south", c, 4); R.door("west", c, 4); R.door("east", 7, 4)
    for (x, y, z, w) in ((c + 2, 2, c - 3, "brute"), (c - 4, 2, c + 1, "melee"), (5, 5, 8, "ranged"), (20, 5, 15, "ranged"), (c + 4, 2, c + 2, "melee"), (8, 5, 19, "skirmisher")):
        R.marker(x, y, z, w)
    return R


def bunker(v=0):
    """The Bunker (rest, shrine, treasure): a shelter dug into the rock before the fall, still mostly whole: bunks, a table and supplies behind
    stone-brick walls; the cave has broken in through one wall in a fall of rubble."""
    ext = [(99, 0), (3, 13), (2, 14), (1, 15), (1, 15), (1, 15), (1, 15), (0, 16), (1, 15), (1, 15), (1, 15), (2, 14), (3, 13), (99, 0)]
    cells = outlined(ext, lambda x, z: "2")
    R = Room(17, 9, 14, 407, v, TOX); R.shell()
    carve(R, cells, FL, lambda x, z, ch: 4)
    for x in range(2, 15):                                                                          # the bunker's own walls and floor inside the hollow
        for z in range(2, 12):
            edge = x in (2, 14) or z in (2, 11)
            R.set(x, 2, z, "stone_bricks" if edge else ("smooth_stone" if (x + z) % 2 else "polished_andesite"))
            if edge:
                for y in (3, 4, 5): R.mix(x, y, z, WALLS)
            R.set(x, 6, z, "smooth_stone")
    for y in (3, 4): R.air(2, y, 7); R.air(14, y, 7)                                                 # its doors
    for (x, z) in ((13, 3), (13, 4), (14, 4), (14, 3)):                                               # where the cave broke in
        for y in (3, 4, 5): R.air(x, y, z)
    rubble(R, 12, 3, 3, [(0, 0, 1), (1, 0, 1), (0, 1, 1), (1, 1, 2)])
    R.set(13, 6, 3, "air"); R.set(13, 6, 4, ROCK)
    for x in (4, 7, 10): R.set(x, 3, 3, "gray_bed", facing="south", part="head"); R.set(x, 3, 4, "gray_bed", facing="south", part="foot")
    for x in (4, 7, 10): R.set(x, 5, 3, "smooth_stone_slab", type="bottom")
    R.set(7, 3, 8, "spruce_fence"); R.set(7, 4, 8, "spruce_pressure_plate"); R.set(6, 3, 8, "spruce_stairs", facing="east"); R.set(8, 3, 8, "spruce_stairs", facing="west")
    for x in range(3, 13, 2): R.set(x, 3, 10, R.r.choice(["barrel", "chest", X + "metal_barrel"]), facing="north")
    for x in range(4, 13, 2): R.set(x, 4, 10, R.r.choice(["barrel", X + "metal_barrel"]), facing="up") if R.r.random() < 0.6 else None
    R.set(7, 5, 6, "chain", axis="y"); R.air(7, 4, 6)
    R.set(3, 3, 6, "furnace", facing="east"); R.set(3, 3, 7, "air"); R.set(3, 3, 9, "crafting_table")
    R.door("west", 7, 2); R.door("east", 7, 2)
    for (x, z) in ((5, 6), (10, 7), (12, 6), (5, 9)): R.marker(x, 3, z, "melee")
    return R


def cave_mouth(v=0):
    """The Cave Mouth (a floor's entrance): where the old road ran into the caves; a guard post's ruin, barricades of rubble and drums across the
    road, and the road's gate (the way to the guardian) under a stone-brick arch. Four ways out."""
    ext = [(99, 0), (8, 14), (6, 16), (4, 18), (3, 19), (2, 20), (2, 20), (1, 21), (1, 21), (1, 21), (0, 22), (1, 21), (1, 21), (1, 21), (2, 20),
           (2, 20), (3, 19), (4, 18), (6, 16), (8, 14), (99, 0)]
    cells = outlined(ext, lambda x, z: "2")
    R = Room(23, 12, 21, 408, v, TOX); R.shell()
    carve(R, cells, FL, headroom(cells, 6))
    for z in range(1, 20):                                                                          # the old road through it, north to south
        for x in range(9, 14): R.set(x, 2, z, R.r.choice(["smooth_stone", "polished_andesite", "cracked_stone_bricks", "gravel"]))
    for x in range(8, 15):                                                                          # the gate's arch over the north way
        for y in range(3, 8):
            if x in (8, 14) or y == 7: R.mix(x, y, 2, WALLS)
    for x in (9, 13): R.set(x, 6, 2, "stone_brick_stairs", facing="east" if x == 9 else "west", half="top")
    ruin(R, 2, 4, 7, 8, 2, height=3, low=((7, 4, 1), (2, 8, 2)), gone=((7, 8),), ways=((7, 6), (5, 8)), windows=((2, 4, 6, "oxidized_cut_copper"),),
         roof=(2, 4, 6, 7), holes=((4, 5),), rebar=((7, 7, 2),))
    R.set(3, 3, 5, "lectern", facing="east"); R.set(3, 3, 7, "barrel", facing="up")
    for (x0, z, n) in ((15, 8, 5), (2, 12, 6)):                                                     # barricades: rubble, drums and plate
        for k in range(n):
            R.set(x0 + k, 3, z, R.r.choice(["cobblestone_wall", X + "waste_drum", "cobblestone_wall", X + "rusty_scrap_metal_plate"]), facing="up")
    for (x, z, f) in ((12, 12, "up"), (10, 14, "east"), (16, 15, "up"), (6, 15, "north")): R.set(x, 3, z, X + "waste_drum", facing=f)
    for (x, z) in ((8, 6), (14, 6), (8, 16), (14, 16)):
        for y in (3, 4): R.set(x, y, z, X + "rusty_rebar")
        R.air(x, 5, z)
    for (x, z, n) in ((5, 11, 1), (17, 5, 1), (18, 13, 2), (11, 9, 1)): drip(R, x, z, n)
    dress_walls(R, cells, FL)
    stain(R, cells, FL, [(18, 16), (4, 3)], 3)
    for (x, y, z) in ((0, 5, 9), (22, 5, 12), (10, 6, 20), (16, 6, 1)): R.set(x, y, z, X + "radrock_uranium_ore")
    R.door("north", 11, 2, main=True); R.door("south", 11, 2); R.door("west", 10, 2); R.door("east", 10, 2)
    return R


def containment(v=0):
    """The Containment Cavern (a floor's guardian): a round cavern round the shell of a containment vessel broken open (smooth stone, copper
    bands, rods inside), an acid moat about it crossed by three slabs of fallen shell, and a rock ledge round the cavern's wall reached by two
    scaffold ladders. One way in."""
    import math
    c = 14
    ext = [(99, 0)]
    for z in range(1, 28):
        dz = z - c
        half = int((13.6 ** 2 - dz * dz) ** 0.5) if abs(dz) < 13.6 else -1
        ext.append((c - half, c + half) if half >= 0 else (99, 0))
    ext.append((99, 0))
    def f(x, z):
        d = ((x - c) ** 2 + (z - c) ** 2) ** 0.5
        if d < 5.5: return "3"
        if d < 8: return "A"
        if d < 11.5: return "3"
        return "5" if d >= 12.3 else "4"
    cells = outlined(ext, f)
    for a0 in (90, 210, 330):                                                                     # three crossings over the moat
        for r in range(5, 9):
            for w in (-1, 0, 1):
                x = round(c + r * math.cos(math.radians(a0)) - w * math.sin(math.radians(a0)))
                z = round(c + r * math.sin(math.radians(a0)) + w * math.cos(math.radians(a0)))
                if cells.get((x, z)) == "A": cells[(x, z)] = "3"
    for x in range(c - 1, c + 2):                                                                 # the way in from the door cuts through the rim
        for z in range(22, 28):
            if (x, z) in cells: cells[(x, z)] = "3"
    fl = lambda ch: None if ch == "#" else 2 if ch == "A" else int(ch)
    R = Room(29, 15, 29, 409, v, TOX); R.shell()
    carve(R, cells, fl, headroom(cells, 7, lambda x, z: 2 if ((x - c) ** 2 + (z - c) ** 2) < 49 else 0))
    for (x, z), ch in cells.items():
        if ch == "A": R.set(x, 2, z, ACID); R.set(x, 1, z, ACID); R.set(x, 0, z, X + "acidic_radrock")
    soften(R, cells, fl)
    for (x, z), ch in cells.items():                                                                # the vessel's shell, broken open
        d = ((x - c) ** 2 + (z - c) ** 2) ** 0.5
        if 4.4 <= d < 5.5:
            a = math.degrees(math.atan2(z - c, x - c)) % 360
            if any(abs(((a - g + 180) % 360) - 180) < 22 for g in (90, 210, 330)): continue
            top = 4 + int(4 * abs(math.sin(math.radians(a * 2)))) + (x % 2)
            for y in range(4, top + 1): R.set(x, y, z, "waxed_oxidized_cut_copper" if y in (5, 9) else "smooth_stone")
    for (x, z) in ((c, c), (c - 1, c + 1), (c + 1, c - 1), (c + 2, c + 1)):
        for y in range(4, 6 + (x + z) % 3): R.set(x, y, z, X + "uranium_rod", axis="y")
    if R.is_air(c - 2, 4, c - 1): R.set(c - 2, 4, c - 1, X + "nuclear_furnace")
    for (x, z) in ((3, 9), (25, 19)):                                                                # scaffold ladders to the ledge
        for y in range(4, 6): R.set(x, y, z, X + "rusty_scaffolding", bottom="false")
    for a in range(0, 360, 45):
        x, z = round(c + 12.6 * math.cos(math.radians(a))), round(c + 12.6 * math.sin(math.radians(a)))
        if cells.get((x, z), "#") != "#" and R.is_air(x, 6, z):
            R.set(x, 6, z, X + "rusty_rebar"); R.air(x, 7, z)
    for (x, z, f) in ((4, 14, "up"), (24, 12, "up"), (14, 24, "east"), (9, 5, "up"), (19, 23, "up")):
        if fl(cells.get((x, z), "#")) is not None: R.set(x, fl(cells[(x, z)]) + 1, z, X + "waste_drum", facing=f)
    for (x, z) in ((c - 6, c), (c + 6, c + 3), (c, c - 6), (c + 3, c + 7)):
        cc = ceiling(R, x, z)
        if cc: R.set(x, cc - 1, z, X + "sulfur_cluster", facing="down")
    for (x, z, n) in ((6, 8, 1), (22, 7, 2), (7, 21, 1), (20, 21, 1)): drip(R, x, z, n)
    dress_walls(R, cells, fl)
    stain(R, cells, fl, [(c, c)], 9)
    R.door("south", c, 3, main=True)
    for (x, y, z, w) in ((c + 1, 4, c + 3, "brute"), (4, 6, 14, "ranged"), (24, 6, 14, "ranged"), (c - 8, 4, c + 4, "melee"), (c + 8, 4, c - 4, "melee")):
        R.marker(x, y, z, w)
    return R


def meltdown(v=0):
    """The Meltdown Cavern (the last floor's end): a great cave where the reactor house came down, its walls standing in broken pieces round a
    crater, the core's rods snapped in the middle, acid pooled in the crater's low side, rubble mounds to fight among and a rock ledge round the
    walls with scaffold towers up to it. Room for the run's boss. One way in."""
    import math
    c = 18
    ext = [(99, 0)]
    for z in range(1, 36):
        dz = z - c
        half = int((17.6 ** 2 - dz * dz) ** 0.5) if abs(dz) < 17.6 else -1
        ext.append((c - half, c + half) if half >= 0 else (99, 0))
    ext.append((99, 0))
    def f(x, z):
        d = ((x - c) ** 2 + (z - c) ** 2) ** 0.5
        if d < 4: return "1" if (x + z) % 4 else "A"
        if d < 7: return "2"
        if d < 15.5: return "3"
        return "5" if d >= 16.3 else "4"
    cells = outlined(ext, f)
    for (x, z), ch in list(cells.items()):
        if ch == "A" and any(cells.get((x + dx, z + dz)) == "2" for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))): cells[(x, z)] = "1"
    R = Room(37, 18, 37, 410, v, TOX); R.shell()
    carve(R, cells, FL, headroom(cells, 8, lambda x, z: 2 if ((x - c) ** 2 + (z - c) ** 2) < 144 else 0))
    acid_cells(R, cells)
    soften(R, cells, FL)
    for (x0, z0, x1, z1) in ((8, 8, 14, 9), (22, 7, 28, 8), (8, 25, 9, 30), (27, 24, 28, 29), (12, 28, 18, 29)):   # the reactor house's walls, in pieces
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                top = 4 + (3 - abs((x + z) % 7 - 3))
                for y in range(4, top + 1): R.mix(x, y, z, WALLS)
                if (x + z) % 5 == 0: R.set(x, top + 1, z, X + "rusty_rebar")
        R.set(x0 + 1, 5, z0, "oxidized_cut_copper"); R.set(x0 + 2, 5, z0, "oxidized_cut_copper")
    for (x, z, h) in ((c, c, 3), (c - 1, c + 1, 2), (c + 2, c, 4), (c, c - 2, 2), (c - 2, c - 1, 3)):
        for y in range(2, 2 + h): R.set(x, y, z, X + "uranium_rod", axis="y")
    R.set(c + 1, 2, c + 1, X + "block_of_uranium")
    for (x, z) in ((10, 14), (26, 18), (16, 24), (21, 11)):                                           # rubble mounds
        rubble(R, x, 4, z, [(0, 0, 2), (1, 0, 1), (0, 1, 1), (-1, 0, 1), (0, -1, 1), (1, 1, 1)])
    for (x, z) in ((3, 18), (33, 18), (18, 33)):                                                     # scaffold towers to the ledge
        for y in range(4, 6): R.set(x, y, z, X + "rusty_scaffolding", bottom="false")
    for a in range(0, 360, 36):
        x, z = round(c + 16.6 * math.cos(math.radians(a))), round(c + 16.6 * math.sin(math.radians(a)))
        if cells.get((x, z), "#") != "#" and R.is_air(x, 6, z): R.set(x, 6, z, X + "rusty_rebar"); R.air(x, 7, z)
    for (x, z) in ((c, c - 10), (c + 10, c + 2), (c - 9, c + 6), (c + 3, c + 9), (c - 5, c - 6)):
        cc = ceiling(R, x, z)
        if cc: R.set(x, cc - 1, z, X + "sulfur_cluster", facing="down")
    for (x, z) in ((c + 9, c - 9), (c - 11, c - 3), (c + 5, c + 12)): R.set(x, 3, z, X + "geothermal_vent")
    for (x, z, f) in ((6, 18, "up"), (30, 14, "up"), (13, 31, "east"), (24, 4, "up"), (12, 5, "north"), (31, 25, "up")):
        if FL(cells.get((x, z), "#")) is not None: R.set(x, FL(cells[(x, z)]) + 1, z, X + "waste_drum", facing=f)
    for (x, z, n) in ((10, 20, 2), (25, 12, 1), (20, 27, 2), (14, 10, 1), (28, 22, 1)): drip(R, x, z, n)
    dress_walls(R, cells, FL)
    stain(R, cells, FL, [(c, c)], 8)
    R.door("north", c, 4, main=True)
    for (x, y, z, w) in ((c, 2, c + 3, "brute"), (c + 9, 4, c, "melee"), (c - 9, 4, c, "melee"), (4, 6, 20, "ranged"), (32, 6, 16, "ranged")):
        R.marker(x, y, z, w)
    return R


def tunnel(v=0):
    """A tunnel (a passage): a crooked cave tunnel between two rooms, a drum dumped and rebar from an old shoring, sulfur on its roof."""
    rows = [
        # 0123456789
        "####2#####",  # 0  (the north door's cell)
        "###222####",  # 1
        "###2222###",  # 2
        "##2222####",  # 3
        "##22222###",  # 4
        "###22222##",  # 5
        "####2222##",  # 6
        "####22222#",  # 7
        "###22222##",  # 8
        "###2222###",  # 9
        "##22222###",  # 10
        "###222####",  # 11
        "####2#####",  # 12
    ]
    cells = drawn(rows, 10)
    R = Room(10, 8, 13, 420, v, TOX); R.shell()
    carve(R, cells, FL, headroom(cells, 5))
    for (x, y, z) in ((3, 3, 4), (6, 3, 7)): R.set(x, y, z, X + "rusty_rebar"); R.set(x, y + 1, z, X + "rusty_rebar")
    R.air(3, 5, 4)
    R.set(6, 3, 9, X + "waste_drum", facing="east")
    for (x, z) in ((4, 2), (5, 8)):
        c = ceiling(R, x, z)
        if c: R.set(x, c - 1, z, X + "sulfur_bud_large", facing="down")
    dress_walls(R, cells, FL, chance=0.4); stain(R, cells, FL, [(5, 6)], 2)
    R.door("north", 4, 2); R.door("south", 4, 2)
    return R


def tunnel_bend(v=0):
    """A bending tunnel (a passage): it turns a corner past a slab of fallen concrete and a rebar post."""
    rows = [
        # 0123456789012
        "####2########",  # 0
        "###222#######",  # 1
        "###2222######",  # 2
        "###22222#####",  # 3
        "####222222###",  # 4
        "####22222222#",  # 5
        "#####22222222",  # 6
        "######222222#",  # 7
        "########222##",  # 8
        "#############",  # 9
    ]
    cells = drawn(rows, 13)
    R = Room(13, 8, 10, 421, v, TOX); R.shell()
    carve(R, cells, FL, headroom(cells, 5))
    rubble(R, 7, 3, 5, [(0, 0, 1), (1, 0, 1)]); R.set(7, 4, 5, "smooth_stone_slab", type="bottom")
    R.set(5, 3, 3, X + "rusty_rebar"); R.set(5, 4, 3, X + "rusty_rebar"); R.air(5, 5, 3)
    dress_walls(R, cells, FL, chance=0.4); stain(R, cells, FL, [(9, 6)], 2)
    R.door("north", 4, 2); R.door("east", 6, 2)
    return R


def tunnel_rise(v=0):
    """A rising tunnel (a passage): it climbs three blocks in rock steps beside an old service stair of stone brick, rusted rail and all."""
    rows = [
        # 012345678
        "####2####",  # 0
        "###222###",  # 1
        "###2222##",  # 2
        "##33333##",  # 3
        "##33333##",  # 4
        "##4444###",  # 5
        "###4444##",  # 6
        "##55555##",  # 7
        "###5555##",  # 8
        "###555###",  # 9
        "####5####",  # 10
    ]
    cells = drawn(rows, 9)
    R = Room(9, 11, 11, 422, v, TOX); R.shell()
    carve(R, cells, FL, headroom(cells, 5))
    soften(R, cells, FL)
    for (z, y) in ((3, 3), (5, 4), (7, 5)): R.set(6, y, z, "stone_brick_stairs", facing="south") if R.get(6, y, z).endswith("radrock") else None
    for z in (4, 6): R.set(6, FL(cells[(6, z)]) + 1, z, X + "rusty_rebar") if cells.get((6, z), "#") != "#" and R.is_air(6, FL(cells[(6, z)]) + 1, z) else None
    R.set(3, 6, 6, X + "rusty_rebar"); R.air(3, 7, 6)
    dress_walls(R, cells, FL, chance=0.3)
    R.door("north", 4, 2); R.door("south", 4, 5)
    return R


CINDER = [("alexscaves:cinder_block", 7), ("tuff", 1), ("andesite", 1)]


def cooling_tower(v=0):
    """The Cooling Tower (a miniboss's arena): the foot of a pre-war cooling tower the cave closed round. Its concrete shell stands on a ring of
    leaning legs, open between them, so the fight runs in and out of it everywhere; inside, the flooded cooling pond: a ring trough of acid round
    an island where the intake pump still stands on its plinth, crossed by four slabs of fallen shell; packing frames of rusted scaffold in one
    quarter. The shell's south side has come down in a heap. A maintenance gallery of rusted plate runs round the inside of the shell's north
    half, reached by two scaffold ladders, and out through the shell onto the cave's high north ledge. Ways out south and west at the foot
    (the west a step up the cave's slope) and north on the high ledge."""
    import math
    W, H, D, c = 23, 15, 23, 11

    def ang(x, z): return math.degrees(math.atan2(z - c, x - c)) % 360
    def dist(x, z): return math.hypot(x - c, z - c)

    def outer_h(a):                                                                                 # the cave floor round the shell climbs to the north
        if 20 <= a <= 160: return 3
        if 160 < a < 250: return 3 + int((a - 160) / 30)
        if 250 <= a <= 290: return 6
        b = a if a > 290 else a + 360
        return max(3, 6 - int((b - 290) / 23))

    ext = [(99, 0)]
    for z in range(1, D - 1):
        dz = z - c
        half = int((10.6 ** 2 - dz * dz) ** 0.5) if abs(dz) < 10.6 else -1
        ext.append((c - half, c + half) if half >= 0 else (99, 0))
    ext.append((99, 0))
    cross = set()
    for a0 in (45, 135, 225, 315):                                                                  # fallen shell slabs across the trough
        for r in (3.5, 4, 4.5, 5):
            for w in (-0.5, 0.5):
                cross.add((round(c + r * math.cos(math.radians(a0)) - w * math.sin(math.radians(a0))),
                           round(c + r * math.sin(math.radians(a0)) + w * math.cos(math.radians(a0)))))

    def f(x, z):
        d, a = dist(x, z), ang(x, z)
        if d < 1.6: return "3"                                                                      # the pump's plinth
        if d < 3.5: return "2"
        if d < 5: return "2" if (x, z) in cross else "A"
        if d < 6.5: return "2"
        if d < 7.5: return "3" if outer_h(a) == 3 else "#"                                           # the shell's legs: open where the cave is low
        return str(outer_h(a))
    cells = outlined(ext, f)
    for (x, z) in ((c - 1, 1), (c, 1), (c + 1, 1), (c - 1, 2), (c, 2), (c + 1, 2)): cells[(x, z)] = "6"   # the high north ledge to its doorway
    fl = lambda ch: None if ch == "#" else 2 if ch == "A" else int(ch)
    step_check(cells, fl)
    R = Room(W, H, D, 411, v, TOX); R.shell()
    carve(R, cells, fl, headroom(cells, 5, lambda x, z: (7 if dist(x, z) < 5 else 6) if dist(x, z) < 6.5 else 0))
    for (x, z), ch in cells.items():
        if ch == "A": R.set(x, 2, z, ACID); R.set(x, 1, z, X + "acidic_radrock")
    soften(R, cells, fl)
    for (x, z), ch in cells.items():                                                                # the pond's floor: cast concrete, cracked
        h = fl(ch)
        if h == 2 and dist(x, z) < 6.5 and ch != "A": R.set(x, 2, z, ("smooth_stone", "polished_andesite", X + "cinder_block", "cracked_stone_bricks")[(x * 5 + z * 3) % 7 % 4])

    # the shell on its legs: legs every 30 degrees where it stands open, a ring beam of smooth stone, cinder block over it, its south side down
    shell_cells = [(x, z) for x in range(W) for z in range(D) if 6.5 <= dist(x, z) < 7.5]
    for (x, z) in shell_cells:
        a = ang(x, z)
        fallen = 95 <= a <= 140
        top = 9 + int(2 * abs(math.sin(math.radians(a * 3)))) - (1 if (x + z) % 4 == 0 else 0)
        if fallen: top = 6 + (1 if (x * 3 + z) % 3 == 0 else 0)
        if cells[(x, z)] == "#":
            for y in range(1, top + 1): R.mix(x, y, z, CINDER)
        else:
            leg = (a % 30) < 9
            if leg:
                for y in (4, 5): R.set(x, y, z, X + "cinder_block")
            for y in range(6, top + 1): R.mix(x, y, z, CINDER)
        if not (fallen and top == 6): R.set(x, 6, z, "smooth_stone")
        if fallen and (x + z) % 2 == 0: R.set(x, top + 1, z, X + "rusty_rebar"); R.air(x, top + 2, z)
    for (x, z) in shell_cells:                                                                      # bands of old copper flashing on the shell
        if R.get(x, 9, z).endswith(("cinder_block", "tuff", "andesite")) and (x * 7 + z) % 3: R.set(x, 9, z, "waxed_weathered_cut_copper")
    # the fallen side: a heap of shell inside and out, cover and a ramp of rubble
    rubble(R, 8, 3, 16, [(0, 0, 1), (1, 0, 1), (-1, 1, 1), (0, 1, 2), (1, 1, 1), (0, 2, 1)])
    rubble(R, 9, 3, 19, [(0, 0, 1), (1, 0, 1), (-1, 0, 1)])
    for (x, y, z, n) in ((7, 4, 15, "smooth_stone_slab"), (10, 3, 15, X + "cinder_block_slab"), (11, 4, 19, X + "cinder_block_slab")):
        if R.is_air(x, y, z): R.set(x, y, z, n, type="bottom")
    # the maintenance gallery: rusted plate round the inside of the north half, scaffold brackets under it, a rebar rail; out through the shell
    gal = [(x, z) for x in range(W) for z in range(D) if 5.5 <= dist(x, z) < 6.5 and 200 <= ang(x, z) <= 340]
    for (x, z) in gal:
        R.set(x, 6, z, X + "rusty_scrap_metal_plate"); R.air(x, 7, z); R.air(x, 8, z)
        if (x * 3 + z * 5) % 4 == 0: R.set(x, 5, z, X + "rusty_scaffolding", bottom="false")
    for (x, z) in gal:
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            nx, nz = x + dx, z + dz
            if dist(nx, nz) < 5.5 and R.is_air(nx, 6, nz) and (nx + nz) % 2 == 0 and R.is_air(nx, 7, nz): R.set(x, 7, z, X + "rusty_rebar") if R.is_air(x, 7, z) else None
    for (x, z) in ((c - 1, 4), (c, 4), (c + 1, 4)):                                                  # the hatch out through the shell to the north ledge
        R.set(x, 6, z, "smooth_stone"); R.air(x, 7, z); R.air(x, 8, z)
    for (x, z) in ((c - 1, 3), (c, 3), (c + 1, 3)): R.air(x, 7, z); R.air(x, 8, z)
    gx = sorted(gal, key=lambda p: ang(*p))
    for (x, z) in (gx[0], gx[-1]):                                                                   # scaffold ladders up to it at its two ends
        ix, iz = (x + (1 if x < c else -1), z) if abs(x - c) > abs(z - c) else (x, z + (1 if z < c else -1))
        for y in range(3, 7): R.set(ix, y, iz, X + "rusty_scaffolding", bottom="false")
        R.air(ix, 7, iz); R.air(ix, 8, iz)
    # the intake pump on its plinth: a drum of a housing in copper, its pipe stub, rods of the old dosing rig
    for (x, z) in ((c - 1, c - 1), (c, c - 1), (c + 1, c - 1), (c - 1, c), (c + 1, c), (c - 1, c + 1), (c, c + 1), (c + 1, c + 1)):
        R.set(x, 3, z, "waxed_oxidized_cut_copper" if (x + z) % 2 else "smooth_stone")
    R.set(c, 4, c, "waxed_weathered_copper"); R.set(c, 5, c, "waxed_weathered_cut_copper"); R.set(c, 6, c, X + "scrap_metal")
    R.set(c - 1, 4, c, "waxed_weathered_cut_copper_stairs", facing="east"); R.set(c + 1, 4, c, "waxed_weathered_cut_copper_stairs", facing="west")
    R.set(c, 4, c - 1, "waxed_weathered_cut_copper_slab", type="bottom"); R.set(c, 4, c + 1, X + "metal_barrel", facing="up")
    for z in range(c + 2, c + 7): R.set(c, 4, z, "lightning_rod", facing="south") if R.is_air(c, 4, z) and dist(c, z) < 6.5 else None   # the outfall pipe
    R.air(c, 4, c + 4)
    # packing frames: rows of rusted scaffold in the north east quarter, plate on top (cover a mob climbs)
    for (x, z) in ((14, 7), (15, 7), (14, 8), (13, 6)):
        if fl(cells[(x, z)]) == 2 and cells[(x, z)] != "A":
            for y in (3, 4): R.set(x, y, z, X + "rusty_scaffolding", bottom="false")
            R.set(x, 5, z, X + "rusty_scrap_metal_plate") if R.is_air(x, 5, z) else None
    # shell chunks fallen in the pond and drums the pond was used to bury
    for (x, z, h) in ((6, 8, 2), (7, 14, 1), (15, 13, 1)):
        for k in range(h - 1): R.set(x, 3 + k, z, X + "cinder_block")
        R.set(x, 2 + h, z, X + "cinder_block_slab", type="bottom") if h > 1 else R.set(x, 3, z, X + "cinder_block")
    for (x, z, ff) in ((9, 12, "up"), (13, 9, "east"), (8, 9, "up"), (15, 10, "north")):
        if cells[(x, z)] != "A" and R.is_air(x, 3, z): R.set(x, 3, z, X + "waste_drum", facing=ff)
    for (x, z) in ((5, 11), (16, 12), (11, 5)):                                                       # acid creeping up the pond's floor
        R.set(x, 2, z, X + "acidic_radrock")
    # outside the shell: drums against the legs, a pipe rack on the east, rebar stubs, the cave's teeth
    for (x, z, ff) in ((3, 14, "up"), (19, 9, "up"), (18, 16, "east"), (4, 6, "up")):
        h = fl(cells.get((x, z), "#"))
        if h is not None and R.is_air(x, h + 1, z): R.set(x, h + 1, z, X + "waste_drum", facing=ff)
    for z in range(10, 15): R.set(20, 5, z, "lightning_rod", facing="south") if R.is_air(20, 5, z) and cells.get((20, z), "#") != "#" else None
    for z in (10, 14): R.set(20, 4, z, X + "rusty_scaffolding", bottom="false") if R.is_air(20, 4, z) else None
    for (x, z, n) in ((4, 9, 1), (18, 6, 1), (11, 9, 2), (13, 14, 1), (7, 17, 1)): drip(R, x, z, n)
    for (x, z) in ((c, c - 3), (c - 3, c + 2), (c + 3, c + 1), (c - 2, c - 3)):
        cc = ceiling(R, x, z)
        if cc: R.set(x, cc - 1, z, X + "sulfur_cluster", facing="down")
    dress_walls(R, cells, fl)
    stain(R, cells, fl, [(c, c + 6), (3, 12), (18, 13)], 3)
    for (x, y, z) in ((0, 6, 11), (22, 6, 12), (11, 7, 22), (4, 9, 3), (18, 9, 3), (2, 6, 16)): R.set(x, y, z, X + "radrock_uranium_ore")
    R.door("south", c, 3); R.door("west", 8, 4); R.door("north", c, 6)
    g1, g2 = gx[len(gx) // 3], gx[2 * len(gx) // 3]
    for (x, y, z, w) in ((c - 1, 4, c - 1, "brute"), (g1[0], 7, g1[1], "ranged"), (g2[0], 7, g2[1], "ranged"), (6, 3, 10, "melee"), (16, 3, 11, "melee"),
                         (c, 4, 18, "skirmisher")):
        R.marker(x, y, z, w)
    return R


def subway_platform(v=0):
    """The Subway Platform (a miniboss's arena): an underground station of the old town, its track bed sunk two below a platform on either side.
    A wrecked car stands derailed on the track (a one-wide way through it, its roof high ground, a crate to climb onto it); a footbridge on
    stone stairs crosses over the track at the west end; columns hold a concrete ceiling on beams. The south platform's east end and the ceiling
    over it have fallen in: a slope of rubble climbs from the track into the cave behind. The track runs on east into its tunnel. Ways out
    west on the north platform, east down the track, and south up the rubble."""
    W, H, D = 23, 13, 17
    rows = [
        # 0         1         2
        # 01234567890123456789012
        "#######################",  # 0
        "#######################",  # 1  the north wall
        "#333333333333333333333#",  # 2
        "3333333333333333333333#",  # 3
        "3333333333333333333333#",  # 4
        "3333333333333333333333#",  # 5
        "#333333333333333333333#",  # 6  the north platform's edge
        "#2111111111111111111111",  # 7  the track bed
        "#2111111111111111111111",  # 8
        "#21AAAAA111111111111111",  # 9  its drain, fouled
        "#33333333333333222222##",  # 10 the south platform; its fallen east end
        "#33333333333333333333##",  # 11
        "#33333333333333333333##",  # 12
        "###############444444##",  # 13 the cave behind the fall
        "###############55555###",  # 14
        "################555####",  # 15
        "################555####",  # 16
    ]
    cells = drawn(rows, W)
    station = lambda x, z: x <= 14 or (z <= 9 and x <= 17)
    step_check({k: c for k, c in cells.items() if k[1] != 6 and not (k[1] == 10 and k[0] <= 14)}, FL)                # the platform edges drop two to the track by design
    R = Room(W, H, D, 412, v, TOX); R.shell()

    def head(x, z, c):
        h = FL(c)
        if station(x, z): return 10 - h                                                              # air up to the ceiling slab's underside at y=10
        rock = sum(1 for dx in (-1, 0, 1) for dz in (-1, 0, 1) if cells.get((x + dx, z + dz), "#") == "#")
        return max(3, 6 - (1 if rock >= 4 else 0) + (1 if (x * 7 + z * 3) % 5 == 0 else 0))
    carve(R, cells, FL, head)
    acid_cells(R, cells)
    for (x, z), c in cells.items():                                                                # platforms of worn tile, ballast on the track
        h = FL(c)
        if h is None or not station(x, z) or c == "A": continue
        if h == 3: R.set(x, 3, z, ("smooth_stone", "smooth_stone", "polished_diorite", "polished_andesite", "cracked_stone_bricks", "smooth_stone", "gravel")[(x * 3 + z * 5) % 7])
        if h == 1: R.set(x, 1, z, ("gravel", "gravel", "andesite", "cobblestone", X + "radrock")[(x * 7 + z) % 5])
        if z in (6, 10) and h == 3: R.set(x, 3, z, "smooth_stone")
    for x in range(2, 23):                                                                          # the rail
        if R.is_air(x, 2, 8) and not 10 <= x <= 18: R.set(x, 2, 8, "rail", shape="east_west")
    # the ceiling: a slab of cinder block at y=10 on beams, broken through to the rock in places; its east end gone into the fall
    for x in range(1, 18):
        for z in range(2, 13):
            if not station(x, z) or not R.is_air(x, 9, z) and not R.is_air(x, 10, z): continue
            if R.is_air(x, 10, z) or R.get(x, 10, z).endswith("radrock"):
                if (x, z) in ((9, 5), (9, 6), (10, 6), (13, 11), (8, 8)): continue                  # holes where it fell
                R.set(x, 10, z, X + "cinder_block" if (x + z) % 5 else "tuff")
    for x in (2, 7, 12, 16):                                                                        # its beams across the station
        for z in range(2, 13):
            if station(x, z) and R.is_air(x, 9, z) and not (4 <= x <= 5): R.set(x, 9, z, "smooth_stone_slab", type="top")
    for z in range(2, 13):
        if R.get(14, 10, z).endswith(("cinder_block", "tuff")) and z >= 10: R.set(15, 9, z, X + "rusty_rebar") if R.is_air(15, 9, z) else None
    # the walls: tile below, a band of old copper signs, cinder above
    for x in range(1, 22):
        for y in range(4, 10):
            if R.is_air(x, y, 2) and not R.is_air(x, y, 1):
                R.set(x, y, 1, "smooth_stone" if y < 6 else ("waxed_oxidized_cut_copper" if y == 6 and x % 6 not in (0, 1) else X + "cinder_block"))
    for x in range(1, 15):
        for y in range(4, 10):
            if not R.is_air(x, y, 13): R.set(x, y, 13, "smooth_stone" if y < 6 else ("waxed_oxidized_cut_copper" if y == 6 and x % 5 else X + "cinder_block"))
    for z in range(2, 13):                                                                          # the blocked west end of the track
        for y in range(2, 10):
            if not R.is_air(0, y, z) and station(1, z): R.set(0, y, z, X + "cinder_block" if y > 3 else "stone_bricks")
    # columns on the platforms, stair capitals under the beam
    for (x, z) in ((11, 5), (16, 5), (20, 5), (11, 11)):
        for y in range(4, 9): R.set(x, y, z, "smooth_stone" if y % 3 else X + "cinder_block")
        R.set(x, 9, z, "smooth_stone") if R.is_air(x, 9, z) else None
    R.set(16, 9, 5, "smooth_stone"); R.set(20, 9, 5, X + "cinder_block")
    # the footbridge over the track at the west end: stone stairs up from each platform, a deck of plate with a rebar rail
    for k in range(4):
        for z in (3, 4): R.set(9 - k, 4 + k, z, "stone_brick_stairs", facing="west"); [R.set(9 - k, y, z, "stone_bricks") for y in range(4, 4 + k)]
        for z in (11, 12): R.set(9 - k, 4 + k, z, "stone_brick_stairs", facing="west"); [R.set(9 - k, y, z, "stone_bricks") for y in range(4, 4 + k)]
    for z in range(3, 13):
        for x in (4, 5):
            R.set(x, 7, z, X + "rusty_scrap_metal_plate" if 5 <= z <= 10 else "stone_bricks"); R.air(x, 8, z); R.air(x, 9, z)
            if not 5 <= z <= 10:
                for y in range(4, 7): R.set(x, y, z, "stone_bricks" if (x + y + z) % 4 else "cracked_stone_bricks")
        if 5 <= z <= 10: R.set(3, 8, z, X + "rusty_rebar"); R.set(6, 8, z, X + "rusty_rebar")
    for z in (6, 10):                                                                               # its piers on the platform edges
        for x in (4, 5):
            for y in (4, 5, 6):
                if x == 4: R.set(x, y, z, X + "cinder_block")
                else: R.set(x, y, z, X + "rusty_scaffolding", bottom="false")
    for x in (3, 6):
        for z in (3, 4, 11, 12):
            if R.is_air(x, 8, z) and x == 3: R.set(x, 8, z, "stone_brick_wall")
    # the car: derailed on the track, rusted scrap sides, barred windows, its roof of plate; a door at each end and two each side
    for x in range(10, 19):
        for z in (7, 8, 9):
            R.set(x, 2, z, X + "rusty_scrap_metal_plate" if z == 8 else X + "rusty_scrap_metal")
            side = z in (7, 9) or x in (10, 18)
            for y in (3, 4):
                if side: R.set(x, y, z, X + "rusty_scrap_metal" if y == 3 or x in (10, 18) else ("iron_bars" if x % 3 else X + "scrap_metal"))
                else: R.air(x, y, z)
            R.set(x, 5, z, X + ("rusty_scrap_metal" if x in (10, 18) else "rusty_scrap_metal_plate"))
            for y in (6, 7): R.air(x, y, z)
    for x in (10, 18):
        for y in (3, 4): R.air(x, y, 8)
    for x in (13, 16):
        for z in (7, 9):
            for y in (3, 4): R.air(x, y, z)
        for z in (6, 10): R.set(x, 3, z, "smooth_stone_slab", type="bottom")
    R.air(10, 5, 7); R.air(11, 5, 7)                                                               # its crumpled west end
    R.set(10, 4, 7, X + "scrap_metal"); R.set(11, 4, 7, X + "rusty_rebar")
    R.set(14, 4, 8, "chain", axis="y")
    R.set(15, 4, 6, "stone_brick_stairs", facing="south")                                          # a step of fallen platform edge and the car's
    R.set(15, 5, 7, "waxed_oxidized_cut_copper_stairs", facing="south")                             # buckled roof edge: the way up onto its roof
    # the ticket booth's ruin at the north platform's east end, benches against the north wall
    for (x, z) in ((18, 2), (18, 3), (18, 4), (19, 4), (21, 4)):
        for y in (4, 5): R.mix(x, y, z, WALLS)
    R.set(18, 5, 3, "iron_bars"); R.set(20, 4, 4, "air"); R.set(19, 5, 4, "iron_bars")
    R.set(19, 4, 2, "lectern", facing="south"); R.set(20, 4, 2, "cauldron"); R.set(21, 4, 3, X + "metal_barrel", facing="up")
    for x in (12, 13, 15): R.set(x, 4, 2, "stone_brick_stairs", facing="south")
    for x in (2, 3, 12, 13): R.set(x, 4, 12, "stone_brick_stairs", facing="north")
    rubble(R, 9, 4, 5, [(0, 0, 1), (1, 1, 1), (0, 1, 0)])                                          # the slab that fell through its holes
    R.set(9, 4, 6, X + "cinder_block_slab", type="bottom"); R.set(8, 2, 7, X + "cinder_block_slab", type="bottom")
    R.set(14, 4, 12, "barrel", facing="up"); R.set(14, 5, 12, X + "metal_barrel", facing="up"); R.set(10, 4, 12, "cobweb")
    R.set(17, 4, 3, X + "rusty_barrel", facing="up"); R.set(14, 4, 3, "grindstone", face="floor", facing="north")
    # steps down off the platforms, the rubble where the station fell, rebar out of the broken slab
    R.set(2, 2, 7, "stone_brick_stairs", facing="north"); R.set(8, 2, 9, "stone_brick_stairs", facing="south") if R.is_air(8, 2, 9) else None
    R.set(20, 2, 9, X + "radrock_slab", type="bottom") if R.is_air(20, 2, 9) else None
    rubble(R, 16, 3, 11, [(0, 0, 1), (1, 0, 1), (2, 1, 1), (-1, 1, 1)])
    rubble(R, 18, 5, 14, [(0, 0, 1), (1, 0, 1)])
    for (x, y, z, n) in ((17, 4, 12, X + "cinder_block_slab"), (15, 4, 13, X + "cinder_block"), (19, 5, 13, X + "cinder_block_slab"), (14, 4, 10, X + "cinder_block_slab")):
        if R.is_air(x, y, z): R.set(x, y, z, n, type="bottom") if n.endswith("slab") else R.set(x, y, z, n)
    # waste: drums tipped onto the track, a dump of them in the fall
    for (x, y, z, ff) in ((3, 2, 7, "north"), (7, 2, 8, "up"), (20, 2, 7, "east"), (16, 5, 13, "up"), (20, 4, 11, "up"), (2, 4, 10, "up"), (21, 4, 2, "up")):
        if R.is_air(x, y, z) and not R.is_air(x, y - 1, z): R.set(x, y, z, X + "waste_drum", facing=ff)
    for (x, z, n) in ((19, 12, 1), (17, 14, 1), (21, 8, 1)): drip(R, x, z, n)
    for (x, z) in ((18, 11), (16, 13)):
        cc = ceiling(R, x, z)
        if cc: R.set(x, cc - 1, z, X + "sulfur_cluster", facing="down")
    dress_walls(R, {k: c for k, c in cells.items() if not station(*k)}, FL)
    stain(R, {k: c for k, c in cells.items() if c != "#" and FL(c) == 1}, FL, [(5, 8), (20, 8)], 3)
    for (x, y, z) in ((22, 5, 12), (21, 6, 14), (14, 7, 15), (19, 9, 10), (22, 4, 6)): R.set(x, y, z, X + "radrock_uranium_ore")
    R.door("west", 4, 3); R.door("east", 8, 1); R.door("south", 17, 5)
    for (x, y, z, w) in ((7, 2, 7, "brute"), (5, 8, 8, "ranged"), (14, 6, 8, "ranged"), (13, 4, 4, "melee"), (9, 4, 11, "melee"), (18, 6, 14, "skirmisher")):
        R.marker(x, y, z, w)
    return R


def sump(v=0):
    """The Sump (a trap room): the basin of a pump station, a cast sump four deep in the rock, where the caves' run-off was pumped away. When the
    fight starts the acid comes back: it rises in the basin a layer at a time, three deep (a `rise`), up to the green stain on its walls that
    shows how high it comes. The safe line is above the stain: the rim round the basin, two catwalks of plate out to the pump's island and a
    third one broken (a gap to jump). Stairs down at two corners and a ladder; the control hut's ruin on the west rim, a crane gantry over the
    north catwalk. Ways out west and south on the rim, north on the high rim."""
    W, H, D = 19, 12, 17
    ext = [(99, 0), (7, 13), (2, 16)] + [(1, 17)] * 6 + [(0, 17)] * 3 + [(1, 17)] * 2 + [(2, 16), (6, 13), (99, 0)]
    basin = lambda x, z: 6 <= x <= 14 and 4 <= z <= 12
    cells = outlined(ext, lambda x, z: "B" if basin(x, z) else "6" if (z <= 3 and x >= 6) else "5")
    fl = lambda ch: None if ch == "#" else 1 if ch == "B" else int(ch)
    step_check({k: c for k, c in cells.items() if c != "B"}, fl); step_check({k: c for k, c in cells.items() if c == "B"}, fl)
    R = Room(W, H, D, 413, v, TOX); R.shell()
    carve(R, cells, fl, lambda x, z, ch: 9 if ch == "B" else headroom(cells, 4)(x, z, ch))
    soften(R, {k: c for k, c in cells.items() if c != "B"}, fl, chance=0.5)
    # the basin: a floor of cinder and grates, its walls cast, stained green up to the high-water mark
    for (x, z), ch in cells.items():
        if ch == "B": R.set(x, 1, z, (X + "cinder_block", "gravel", X + "cinder_block", X + "unrefined_waste", "polished_andesite")[(x * 3 + z * 7) % 5])
    for x in range(5, 16):
        for z in range(3, 14):
            if basin(x, z) or not any(basin(x + dx, z + dz) for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))): continue
            top = 6 if z == 3 and x >= 6 else 5
            for y in range(0, top):
                R.set(x, y, z, X + ("acidic_radrock" if 2 <= y <= 4 and (x * 5 + z * 3 + y) % 3 == 0 else "cinder_block") if y < 5 else "smooth_stone")
            R.set(x, top, z, "smooth_stone")
    for x in range(9, 12):                                                                          # the pump's island, a plinth to the rim's height
        for z in range(7, 10):
            for y in range(1, 5): R.set(x, y, z, X + ("acidic_radrock" if 2 <= y <= 4 and (x + z + y) % 3 == 0 else "cinder_block"))
            R.set(x, 5, z, "smooth_stone")
    R.set(10, 6, 8, "waxed_weathered_copper"); R.set(10, 7, 8, "waxed_weathered_cut_copper_slab", type="bottom"); R.set(9, 6, 8, "lever", face="wall", facing="west")
    R.set(11, 6, 9, X + "metal_barrel", facing="up"); R.set(9, 6, 7, "waxed_weathered_cut_copper_stairs", facing="north")
    # catwalks of plate to the island: north and east whole, west broken in the middle (a gap to jump)
    for (x, z) in ((10, 4), (10, 5), (10, 6), (12, 8), (13, 8), (14, 8), (6, 8), (8, 8)):
        R.set(x, 5, z, X + "rusty_scrap_metal_plate")
    for (x, z) in ((10, 5), (13, 8)): R.set(x, 4, z, X + "rusty_scaffolding", bottom="false"); R.set(x, 3, z, X + "rusty_scaffolding", bottom="false"); R.set(x, 2, z, X + "rusty_scaffolding", bottom="false")
    for (x, z) in ((9, 5), (11, 4), (12, 9), (14, 7)): R.set(x, 6, z, X + "rusty_rebar")
    R.set(7, 4, 8, X + "rusty_rebar")                                                               # the broken span's rebar, hanging
    # ways down: stairs at two corners, a ladder on the south wall
    for k, x in enumerate((6, 7, 8)): R.set(x, 4 - k, 12, "stone_brick_stairs", facing="west"); [R.set(x, y, 12, X + "cinder_block") for y in range(1, 4 - k)]
    for k, x in enumerate((14, 13, 12)): R.set(x, 4 - k, 4, "stone_brick_stairs", facing="east"); [R.set(x, y, 4, X + "cinder_block") for y in range(1, 4 - k)]
    for y in range(2, 6): R.set(11, y, 12, "ladder", facing="north")
    R.air(11, 6, 12); R.air(11, 7, 12)
    # the rise: acid fills the basin three deep from the second wave
    R.event(10, 1, 8, "rise fluid=acid h=3 r=6 every=70 from=2", base=X + "cinder_block")
    # pipes down the basin walls to its drains, grates over the drains, vents breathing through the floor
    for (x, z) in ((6, 6), (14, 10), (8, 11)):
        for y in (2, 3, 4): R.set(x, y, z, "lightning_rod", facing="up")
        R.set(x, 1, z, "waxed_weathered_cut_copper")
    for (x, z) in ((12, 6), (7, 10)): R.set(x, 1, z, X + "geothermal_vent")
    R.set(13, 2, 11, "iron_trapdoor", half="bottom", facing="north"); R.set(7, 2, 5, "iron_trapdoor", half="bottom", facing="north")
    # what the pump left in the basin: drums, a heap of the rim's broken lip, sulfur growing where the vents breathe
    for (x, z, ff) in ((7, 9, "up"), (13, 5, "east"), (12, 11, "up"), (9, 4, "north")): R.set(x, 2, z, X + "waste_drum", facing=ff)
    rubble(R, 13, 2, 10, [(0, 0, 1), (1, 0, 1), (0, -1, 1)])
    for (x, z) in ((12, 7), (8, 10)): R.set(x, 2, z, X + "sulfur_bud_medium", facing="up") if R.is_air(x, 2, z) else None
    # the control hut on the west rim: low walls, a window, half a roof; a desk of a lectern, a cabinet
    ruin(R, 1, 2, 5, 6, 5, height=3, low=((5, 6, 1), (1, 6, 2)), gone=((5, 2),), ways=((5, 3), (3, 6)), windows=((1, 7, 4, "oxidized_cut_copper"), (5, 7, 5, "oxidized_copper")),
         roof=(1, 2, 3, 6), holes=((2, 4),), rebar=((5, 4, 2), (4, 6, 1)))
    R.set(2, 6, 3, "lectern", facing="east"); R.set(4, 6, 5, X + "metal_barrel", facing="up"); R.set(2, 6, 5, "chest", facing="east")
    R.set(4, 6, 3, "cobweb")
    # the crane gantry: a beam of scaffold over the north catwalk, its hook on a chain over the island
    for z in range(1, 9): R.set(10, 9, z, X + "rusty_scaffolding", bottom="false") if R.is_air(10, 9, z) else None
    for y in (8, 7): R.set(10, y, 7, "chain", axis="y")
    for y in range(6, 9): R.set(10, y, 1, X + "rusty_scaffolding", bottom="false") if R.is_air(10, y, 1) else None
    # the rim: drums stacked in its corners, a valve frame, rebar from the rock
    for (x, y, z, ff) in ((16, 6, 4, "up"), (16, 6, 5, "up"), (16, 7, 4, "up"), (2, 6, 11, "east"), (16, 6, 12, "up"), (7, 7, 2, "up")):
        if R.is_air(x, y, z) and not R.is_air(x, y - 1, z): R.set(x, y, z, X + "waste_drum", facing=ff)
    for y in (6, 7): R.set(15, y, 12, X + "rusty_scaffolding", bottom="false")
    R.set(15, 8, 12, X + "rusty_scrap_metal_plate") if R.is_air(15, 8, 12) else None
    for (x, z, n) in ((3, 10, 1), (16, 9, 1), (8, 14, 1), (13, 2, 1)): drip(R, x, z, n)
    for (x, z) in ((8, 6), (12, 10), (7, 11)):
        cc = ceiling(R, x, z)
        if cc: R.set(x, cc - 1, z, X + "sulfur_cluster", facing="down")
    dress_walls(R, {k: c for k, c in cells.items() if c != "B"}, fl)
    stain(R, {k: c for k, c in cells.items() if c != "B"}, fl, [(16, 8), (3, 12)], 2)
    for (x, y, z) in ((0, 7, 6), (18, 7, 10), (9, 8, 16), (14, 9, 0), (18, 6, 3)): R.set(x, y, z, X + "radrock_uranium_ore")
    R.door("west", 10, 5); R.door("south", 10, 5); R.door("north", 10, 6)
    for (x, y, z, w) in ((16, 6, 7, "ranged"), (3, 6, 12, "ranged"), (8, 2, 6, "melee"), (12, 2, 9, "melee"), (9, 2, 11, "brute"), (11, 6, 7, "skirmisher")):
        R.marker(x, y, z, w)
    return R


def rotten_floor(v=0):
    """The Rotten Floor (a trap room): the upper floor of a machine shop hangs over an acid pit on a grid of steel beams; its floor between them
    is rusted plate gone rotten. One panel has already fallen through. As the waves come, panel after panel cracks and drops into the acid four
    below (`crumble`); the beams (dark scrap metal, the machines still standing on their crossings) never go: walk the beams. Under the floor the
    pit, the beams' posts and a partition wall with ladders up its south face; south of it the pit's dry end and its way out. Ways out west and
    east on the cave's rim, level with the floor, and south at the pit's foot."""
    W, H, D = 19, 13, 17
    BX, BZ = (3, 7, 11, 15), (3, 7, 11)
    grid = lambda x, z: 3 <= x <= 15 and 3 <= z <= 11
    beam = lambda x, z: grid(x, z) and (x in BX or z in BZ)
    ext = [(99, 0), (4, 14), (1, 17), (1, 17), (1, 17), (0, 17), (0, 17), (1, 17), (1, 17), (1, 18), (1, 18), (1, 18), (2, 16), (3, 15), (4, 14),
           (6, 12), (8, 10)]

    def f(x, z):
        if grid(x, z): return "p" if beam(x, z) else "A"
        if z >= 12 and 4 <= x <= 14: return "A" if (x, z) in ((6, 13), (7, 13), (12, 14)) else "p"
        if z >= 15: return "p"
        return "5"
    cells = outlined(ext, f)
    fl = lambda ch: None if ch == "#" else 1 if ch in "pA" else int(ch)
    step_check({k: c for k, c in cells.items() if c == "5"}, fl); step_check({k: c for k, c in cells.items() if c != "5"}, fl)
    R = Room(W, H, D, 414, v, TOX); R.shell()
    carve(R, cells, fl, lambda x, z, ch: 9 if ch in "pA" else headroom(cells, 5)(x, z, ch))
    for (x, z), ch in cells.items():
        if ch == "A": R.set(x, 1, z, ACID); R.set(x, 0, z, X + "acidic_radrock")
        if ch == "p": R.set(x, 1, z, ("gravel", X + "radrock", "cobblestone", X + "cinder_block", X + "acidic_radrock")[(x * 7 + z * 3) % 5])
    soften(R, {k: c for k, c in cells.items() if c == "5"}, fl, chance=0.6)
    # the floor: beams of dark scrap metal on posts at their crossings, rotten plate between
    for x in range(3, 16):
        for z in range(3, 12):
            R.set(x, 5, z, X + ("scrap_metal" if beam(x, z) else "rusty_scrap_metal_plate"))
            if x in BX and z in BZ:
                for y in range(2, 5): R.set(x, y, z, X + "cinder_block" if (x, z) in ((3, 3), (15, 3), (3, 11), (15, 11)) else X + "rusty_scaffolding", bottom="false")
            elif beam(x, z) and (x in BX) != (z in BZ): R.set(x, 4, z, X + "metal_rebar") if (x + z) % 2 else None
    for (x, z) in ((12, 8), (13, 8), (14, 8), (12, 9), (13, 9), (14, 9), (12, 10), (13, 10), (14, 10)): R.air(x, 5, z)   # the panel already gone
    for (x, z) in ((12, 8), (14, 10)): R.set(x, 5, z, X + "rusty_scrap_metal_plate")                    # two scraps of it left on the beam
    for (cx, cz, at) in ((9, 5, 2), (5, 9, 2), (13, 5, 3), (9, 9, 3), (5, 5, 4)):                        # the rest go wave by wave
        R.event(cx, 5, cz, f"crumble r=1 depth=1 at={at}", base=X + "rusty_scrap_metal_plate")
    # the partition under the floor's south beam, with two ways through, and ladders up its south face
    for x in range(4, 15):
        for y in range(2, 5):
            if x in (6, 12) and y < 4: R.air(x, y, 11)
            elif x not in BX: R.mix(x, y, 11, WALLS)
    for x in (5, 13):
        for y in range(2, 6): R.set(x, y, 12, "ladder", facing="south")
    R.set(5, 5, 11, X + "scrap_metal"); R.set(13, 5, 11, X + "scrap_metal")
    for x in (5, 13): R.air(x, 6, 12); R.air(x, 7, 12)
    # the shop: its north wall standing on the north beam, broken down to the east, copper windows; machines on the beams' crossings
    for x in range(3, 16):
        top = 8 if x < 9 else (7 if x < 13 else 6)
        for y in range(6, top + 1):
            if x in (5, 6) and y < 8: continue                                                          # a doorway through it to the north rim
            R.set(x, y, 3, "smooth_stone" if x in (3, 7, 11, 15) else R.r.choice(["stone_bricks", "cracked_stone_bricks", "stone_bricks"]))
    for (x, y) in ((9, 7), (10, 7), (4, 7)): R.set(x, y, 3, "oxidized_cut_copper")
    for (x, z) in ((3, 4), (3, 5), (3, 6), (3, 8), (3, 9)):                                             # the west wall, low
        R.mix(x, 6, z, WALLS)
    R.set(3, 7, 4, "stone_bricks"); R.set(3, 7, 9, "cracked_stone_bricks")
    R.set(8, 9, 3, X + "rusty_rebar"); R.set(13, 7, 3, X + "rusty_rebar"); R.set(14, 7, 3, X + "rusty_rebar") if R.is_air(14, 7, 3) else None
    R.set(7, 6, 7, "anvil", facing="east"); R.set(11, 6, 7, "blast_furnace", facing="south"); R.set(7, 6, 11, "grindstone", face="floor", facing="north")
    R.set(11, 6, 11, "smithing_table"); R.set(15, 6, 7, X + "metal_barrel", facing="up"); R.set(15, 7, 7, X + "waste_drum", facing="up")
    for y in (9, 10): R.set(9, y, 7, "chain", axis="y")                                                 # a hoist chain over the middle
    R.set(9, 8, 7, "lightning_rod", facing="down")
    # in the pit: what fell, drums the acid is eating, a heap of plate under the gone panel
    R.set(13, 1, 9, X + "rusty_scrap_metal")
    for (x, z) in ((12, 10), (14, 8)): R.set(x, 1, z, X + "rusty_scrap_metal_plate")
    for (x, z, ff) in ((8, 13, "up"), (10, 14, "east"), (11, 12, "up"), (4, 13, "north")):
        if R.is_air(x, 2, z) and cells.get((x, z)) == "p": R.set(x, 2, z, X + "waste_drum", facing=ff)
    rubble(R, 9, 2, 15, [(1, 0, 1)])
    # the rim: drums and scrap, a rebar stub, sulfur at the walls
    for (x, z, ff) in ((1, 9, "up"), (17, 4, "up"), (16, 5, "east"), (2, 2, "up")):
        h = fl(cells.get((x, z), "#"))
        if h is not None and R.is_air(x, h + 1, z): R.set(x, h + 1, z, X + "waste_drum", facing=ff)
    R.set(17, 6, 11, X + "rusty_rebar") if R.is_air(17, 6, 11) else None
    for (x, z, n) in ((2, 6, 1), (17, 7, 1), (9, 1, 1)): drip(R, x, z, n)
    for (x, z) in ((7, 13), (11, 14), (9, 12)):
        cc = ceiling(R, x, z)
        if cc: R.set(x, cc - 1, z, X + "sulfur_cluster", facing="down")
    dress_walls(R, {k: c for k, c in cells.items() if c == "5" or k[1] >= 12}, fl)
    for (x, y, z) in ((0, 7, 3), (18, 7, 7), (9, 6, 16), (3, 4, 15), (15, 5, 14), (10, 10, 0)): R.set(x, y, z, X + "radrock_uranium_ore")
    R.door("west", 5, 5); R.door("east", 9, 5); R.door("south", 9, 1)
    for (x, y, z, w) in ((7, 6, 5, "melee"), (11, 6, 9, "melee"), (15, 6, 9, "ranged"), (2, 6, 4, "ranged"), (9, 2, 13, "brute"), (9, 2, 7, "skirmisher")):
        R.marker(x, y, z, w)
    return R


def sinkhole(v=0):
    """The Sinkhole (vertical): the floor of the old town fell through here into a round shaft of radrock. A ledge spirals up its wall from
    the bottom a block a step, once round, past the doorways at three heights; in the middle the stump of a ruined tower stands out of an acid
    pool, a rusted gantry from its top to the spiral's east side. No light but the uranium in the walls and the acid. Doors: the bottom
    (south), the spiral (north and east). Variant b: the gantry has fallen into the pool."""
    W, H, D = 19, 22, 19
    R = Room(W, H, D, 421, v, TOX); R.shell()
    c = 9
    dist = lambda x, z: math.hypot(x - c, z - c)
    shaft = [(x, z) for x in range(W) for z in range(D) if dist(x, z) <= 7.4]
    for (x, z) in shaft:
        R.set(x, 2, z, ROCK)
        for y in range(3, 20): R.air(x, y, z)
    def h_at(x, z):
        t = ((math.atan2(z - c, x - c) - math.pi / 2) % (2 * math.pi)) / (2 * math.pi)
        return 2 + int(t * 13)
    ring = [(x, z) for (x, z) in shaft if dist(x, z) >= 5.4]
    for (x, z) in ring:
        h = h_at(x, z)
        for y in range(3, h + 1): R.set(x, y, z, ROCK if y < h else (X + "cinder_block", "gravel", "smooth_stone", X + "radrock_bricks", "cracked_stone_bricks")[(x * 3 + z) % 5])
    for (x, z) in ring:                                                                                     # what the miners left on the spiral
        h = h_at(x, z); k = (x * 7 + z * 11) % 13
        if dist(x, z) >= 6.6 and R.is_air(x, h + 1, z):
            if k == 0: R.set(x, h + 1, z, X + "waste_drum", facing="up")
            elif k == 3: R.set(x, h + 1, z, X + "rusty_scaffolding", bottom="false"); R.set(x, h + 2, z, X + "rusty_scaffolding", bottom="false")
            elif k == 6: R.set(x, h + 1, z, X + "metal_barrel", facing="up")
            elif k == 9: R.set(x, h + 1, z, X + "sulfur_cluster", facing="up")
    for (x, z) in ring:                                                                                     # rebar on the spiral's inner lip
        if dist(x, z) < 6.0 and (x * 3 + z) % 4 == 0:
            h = h_at(x, z)
            if R.is_air(x, h + 1, z): R.set(x, h + 1, z, X + "rusty_rebar")
    # the pool and the tower: acid round a stump of stone brick nine high, the gantry from its top to the spiral
    for (x, z) in shaft:
        if 2.5 <= dist(x, z) <= 4.2: R.set(x, 2, z, ACID) if (x + z) % 5 else R.set(x, 2, z, X + "unrefined_waste")
    ruin(R, 8, 8, 10, 10, 2, height=8, low=[(9, 8, 2), (10, 9, 3)], ways=[(9, 10)], windows=[(8, 5, 9, X + "rusty_scrap_metal_plate")],
         rebar=[(8, 8, 2), (10, 10, 1)])
    for y in range(3, 11): R.set(9, y, 9, X + "rusty_scaffolding", bottom="false")
    R.set(9, 11, 9, X + "rusty_scrap_metal_plate")
    for (x, z) in ((8, 9), (10, 9), (9, 8)): R.set(x, 11, z, X + "rusty_scrap_metal_plate")
    if v == 0:
        catwalk(R, [(x, 9) for x in range(11, 15)], 11, legs=[(13, 9)], rail=[(12, 8), (12, 10)])
    else:
        for (x, y, z) in ((12, 3, 10), (13, 3, 9), (11, 3, 11)): R.set(x, y, z, X + "rusty_scrap_metal_plate")
        R.set(12, 4, 10, X + "rusty_scaffolding", bottom="false")
    # light: uranium in the walls, unrefined waste in heaps; a ladder of old scaffold up the tower's inside
    for (x, y, z) in ((2, 5, 9), (16, 9, 9), (9, 13, 2), (5, 15, 15), (13, 7, 15), (4, 10, 5)):
        if not R.is_air(x, y, z): R.set(x, y, z, X + "radrock_uranium_ore")
    for (x, z) in ((6, 12), (12, 6)): R.set(x, 3, z, X + "waste_drum", facing="up") if R.is_air(x, 3, z) else None
    for (x, z, n) in ((7, 7, 3), (11, 12, 2), (5, 10, 2)): drip(R, x, z, n)
    R.door("south", 9, 2); R.door("north", 9, h_at(9, 2)); R.door("east", 9, h_at(16, 9))
    for (x, y, z, w) in ((6, 3, 6, "melee"), (9, 12, 9, "ranged"), (3, h_at(3, 8) + 1, 8, "skirmisher"), (15, h_at(15, 11) + 1, 11, "ranged")): R.marker(x, y, z, w)
    return R


def mine_shaft(v=0):
    """The Mine Shaft (vertical): a cleft the miners worked down into, three decks of rusted plate on scaffold legs over its raw floor (When
    Dungeons Arise's mining decks): the west deck four up, the east deck eight up, the north deck twelve up, joined by stairs, a hoist of
    chain hanging down the open middle. Ore carts and drums on the floor; uranium seams light it. Doors: the floor (west), the east deck
    (east), the north deck (north). Variant b: the hoist's bucket has fallen and the east deck's middle is gone."""
    W, H, D = 15, 20, 17
    R = Room(W, H, D, 422, v, TOX); R.shell()
    R.carve(1, 3, 1, 13, 18, 15)
    for x in range(1, 14):
        for z in range(1, 16): R.set(x, 2, z, ROCK if (x * 7 + z * 3) % 5 else "gravel")
    decks = [(1, 1, 6, 15, 6), (8, 1, 13, 15, 10), (1, 1, 13, 4, 14)]
    for i, (x0, z0, x1, z1, y) in enumerate(decks):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                if i == 1 and v == 1 and 6 <= z <= 9: continue
                R.set(x, y, z, X + "rusty_scrap_metal_plate" if (x + z) % 4 else X + "rusty_scrap_metal")
        for (x, z) in ((x0, z1), (x1, z1), (x0 if x0 > 1 else x1, z0 + (z1 - z0) // 2)):
            yy = y - 1
            while yy > 2 and R.is_air(x, yy, z): R.set(x, yy, z, X + "rusty_scaffolding", bottom="false"); yy -= 1
    R.flight(10, 13, "west", 2, 6, name=X + "radrock_stairs")
    R.flight(4, 11, "east", 6, 10, name=X + "radrock_stairs")
    R.flight(10, 9, "north", 10, 14, name=X + "radrock_stairs")
    for z in range(5, 15):                                                                                 # rebar rails on the decks' open edges
        if z % 2 and R.is_air(6, 7, z): R.set(6, 7, z, X + "rusty_rebar")
        if z % 2 and R.is_air(8, 11, z): R.set(8, 11, z, X + "rusty_rebar")
    for x in range(2, 13):
        if x % 3 == 0 and R.is_air(x, 15, 4): R.set(x, 15, 4, X + "rusty_rebar")
    # the hoist: a beam across, chain down the open middle, its bucket (a drum) or fallen
    for z in range(1, 16): R.set(7, 17, z, X + "rusty_scrap_metal")
    for y in range(8 if v == 0 else 4, 17): R.set(7, y, 9, "chain", axis="y")
    if v == 0: R.set(7, 7, 9, X + "waste_drum", facing="up")
    else: R.set(7, 3, 10, X + "waste_drum", facing="up"); R.set(8, 3, 9, X + "rusty_scrap_metal_plate")
    # the floor: rails and carts of ore, drums, rubble; seams of uranium
    for z in range(3, 15): R.set(10, 3, z, "rail", shape="north_south")
    R.set(10, 3, 6, X + "radrock_uranium_ore"); R.set(10, 3, 12, "gravel")
    for (x, z) in ((2, 13), (3, 13), (2, 12), (12, 2)): R.set(x, 3, z, X + "waste_drum", facing="up")
    for (x, y, z) in ((0, 4, 5), (14, 8, 12), (5, 12, 0), (14, 14, 3), (0, 9, 10), (9, 5, 16)): R.set(x, y, z, X + "radrock_uranium_ore")
    rubble(R, 4, 3, 6, [(0, 0, 2), (1, 0, 1), (0, 1, 1)]); rubble(R, 11, 3, 3, [(0, 0, 1), (1, 1, 1)])
    for (x, z, n) in ((7, 4, 2), (4, 9, 2), (11, 12, 3)): drip(R, x, z, n)
    R.door("west", 8, 2); R.door("east", 7, 10); R.door("north", 6, 14)
    for (x, y, z, w) in ((5, 3, 8, "melee"), (3, 7, 3, "ranged"), (11, 11, 13, "ranged"), (6, 15, 2, "skirmisher"), (12, 3, 9, "melee")): R.marker(x, y, z, w)
    return R


def flame_gallery(v=0):
    """The Flame Gallery (a trap room): a machine hall gone to ruin in the rock. Its floor is set with EEEAB's stepping flame traps in phased
    rows; dispensers in the south ruin wall spit fire across on a pulse; spikes rise between the rows. A ledge a step up runs along the north
    behind a row of broken piers: the safe line, out of the fire's reach. Doors: west and east on the floor, north on the ledge. Variant b:
    the rows are shifted and the dispensers fire in pairs."""
    W, H, D = 23, 10, 13
    R = Room(W, H, D, 423, v, TOX); R.shell()
    R.carve(1, 3, 1, 21, 7, 11)
    for x in range(1, 22):
        for z in range(1, 12): R.set(x, 2, z, (X + "cinder_block", "smooth_stone", "polished_andesite", X + "cinder_block")[(x + z * 3) % 4])
        for z in (1, 2, 3): R.set(x, 3, z, "smooth_stone" if (x + z) % 3 else X + "cinder_block"); R.air(x, 4, z)
    for x in range(2, 21, 4):                                                                              # the broken piers on the ledge's lip
        for y in range(4, 4 + 1 + (x % 3)): R.set(x, y, 4, "smooth_stone")
    for x in range(1, 22):
        if x % 4 != 2 and (x + v) % 3: R.set(x, 3, 4, "stone_brick_slab", type="bottom")
    off = 0 if v == 0 else 1
    for i, z in enumerate((6, 8, 10)):
        for x in range(2, 21):
            if (x + i + off) % 3 == 0: R.set(x, 2, z, "eeeabsmobs:stepping_flame_trap", open="false")
    for i, (x, z) in enumerate(((5, 7), (11, 9), (17, 7), (8, 9), (14, 7))):
        R.set(x, 2, z, "legendary_monsters:small_spike_trap_block", powered="false"); R.pulse(x, 1, z, 60, (i * 17) % 60, 20, 1)
    for i, x in enumerate((4, 9, 14, 19)):
        R.dispenser(x, 3, 11, "north", "minecraft:fire_charge"); R.pulse(x, 3, 12, 80, 0 if v == 1 and i % 2 else (i * 20) % 80, 4, 2)
    # the south ruin wall the dispensers are set in, windows of oxidised copper, drums and pipes along it
    for x in range(1, 22):
        if x not in (4, 9, 14, 19) and (x * 7) % 5: R.set(x, 3, 11, "stone_bricks" if x % 3 else "cracked_stone_bricks")
    for x in (6, 16): R.set(x, 4, 11, "waxed_oxidized_copper")
    for x in (2, 12, 20): R.set(x, 3, 5, X + "waste_drum", facing="up") if R.is_air(x, 3, 5) else None
    for x in (3, 11, 18): R.set(x, 4, 2, X + "metal_barrel", facing="up")
    for (x, y, z) in ((0, 4, 3), (22, 5, 8), (10, 6, 0), (16, 3, 12)): R.set(x, y, z, X + "radrock_uranium_ore")
    for (x, z, n) in ((7, 6, 1), (15, 9, 2)): drip(R, x, z, n)
    R.door("west", 7, 2); R.door("east", 7, 2); R.door("north", 11, 3)
    for (x, y, z, w) in ((6, 4, 2, "ranged"), (16, 4, 2, "ranged"), (10, 3, 7, "melee"), (13, 3, 9, "melee")): R.marker(x, y, z, w)
    return R


ROOMS = {"seep": seep, "drum_cache": drum_cache, "sulfur_grotto": sulfur_grotto, "collapsed_street": collapsed_street, "acid_crossing": acid_crossing,
         "reactor_pit": reactor_pit, "bunker": bunker, "cave_mouth": cave_mouth, "containment": containment, "meltdown": meltdown,
         "tunnel": tunnel, "tunnel_bend": tunnel_bend, "tunnel_rise": tunnel_rise,
         "cooling_tower": cooling_tower, "subway_platform": subway_platform, "sump": sump, "rotten_floor": rotten_floor,
         "sinkhole": sinkhole, "mine_shaft": mine_shaft, "flame_gallery": flame_gallery}
PASSAGES = {"tunnel", "tunnel_bend", "tunnel_rise"}
CHECK = {**{p: dict(show=("quiet", "flat"), max_open=1.0) for p in PASSAGES}, "bunker": dict(show=("quiet", "flat")), "cave_mouth": dict(show=("quiet", "flat")), "meltdown": dict(max_open=0.3), "containment": dict(max_open=0.25),
         "cooling_tower": dict(max_open=0.25), "subway_platform": dict(max_open=0.25)}

# where each room's waste spills lie, chosen room by room: (x, z, radius)
WASTE = {
    "sinkhole": [(5, 12, 1), (13, 5, 1)],
    "mine_shaft": [(4, 4, 1), (11, 14, 2)],
    "flame_gallery": [(3, 9, 1), (19, 6, 1)],
    "seep": [(3, 8, 2), (19, 11, 2), (9, 9, 1), (12, 16, 1)],
    "drum_cache": [(17, 10, 2), (8, 16, 2), (11, 6, 1), (4, 12, 1)],
    "sulfur_grotto": [(13, 15, 2), (5, 13, 1), (10, 5, 2), (14, 9, 1)],
    "collapsed_street": [(15, 9, 2), (4, 13, 2), (22, 5, 2), (12, 16, 1), (7, 10, 1)],
    "acid_crossing": [(5, 10, 2), (20, 10, 2), (18, 15, 2), (7, 16, 1), (19, 3, 1)],
    "reactor_pit": [(5, 12, 2), (19, 8, 2), (9, 20, 1), (16, 5, 1)],
    "bunker": [(12, 5, 1)],
    "cave_mouth": [(17, 4, 2), (5, 17, 2), (17, 17, 1), (4, 9, 1)],
    "containment": [(4, 10, 2), (24, 18, 2), (10, 24, 2), (20, 5, 2), (14, 3, 1)],
    "meltdown": [(8, 18, 3), (28, 12, 3), (20, 30, 2), (12, 6, 2), (30, 26, 2), (24, 22, 2)],
    "tunnel": [(5, 6, 1)], "tunnel_bend": [(8, 5, 1)], "tunnel_rise": [],
    "cooling_tower": [(4, 12, 2), (17, 15, 2), (12, 8, 1), (7, 6, 1), (16, 6, 1)],
    "rotten_floor": [(17, 8, 1), (2, 8, 1), (7, 14, 2), (16, 2, 1)],
    "sump": [(16, 10, 1), (3, 13, 1), (12, 15, 1), (16, 3, 1)],
    "subway_platform": [(6, 8, 1), (20, 12, 2), (8, 4, 1), (14, 11, 1), (21, 8, 1)],
}

# a room's hand-dressed variants (same shell and doorways, other ruins, props and spills): how many each room has; written as <room>_b, <room>_c
# the way delve_kit.build() names them
VARIANTS = {"sinkhole": 2, "mine_shaft": 2, "flame_gallery": 2}
# where a variant's own waste spills lie, by variant index (variant 0 uses WASTE)
WASTE_V = {}


def variant_name(name, v):
    return name if v == 0 else f"{name}_{'bcdefgh'[v - 1]}"


if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="*"); a.add_argument("--draft")
    o = a.parse_args()
    for name in (o.rooms or ROOMS):
        first = None
        for v in range(VARIANTS.get(name, 1)):
            nm = variant_name(name, v)
            R = ROOMS[name](v)
            for (x, z, rad) in (WASTE.get(name, ()) if v == 0 else WASTE_V.get(name, {}).get(v, ())): spill(R, x, z, rad, R.v)
            if "quiet" not in CHECK.get(name, {}).get("show", ()): auto_markers(R)
            sig = ((R.sx, R.sy, R.sz), sorted(p for p, (n, _) in R.b.items() if n.endswith("jigsaw")))
            if v == 0: first = sig
            elif sig != first: raise SystemExit(f"{nm}: its size or doorways differ from {name}'s (a variant must match)")
            check(R, nm, **{"max_open": 0.2, **CHECK.get(name, {})})
            R.write(FOLDER, nm, path=os.path.join(o.draft, nm + ".nbt") if o.draft else None)
