"""The memory delve's room set the Copper Works: a buried pre-Groid workshop-vault, built in the manner of the 1.21 Trial Chambers (compact
chambers, thick walls with ledges built into them, copper bands) and of EEEAB's coreforge (forge halls under copper pipe runs, iron-grate
catwalks over sunken forge floors, dungeon brick), with the tall machine posts and pipe-topped walls of Cataclysm's ancient factory and the
stepped, railed plinths of Ancient Forgemastery's gauntlet.

    python3 tools/make_copper_rooms.py [room ...]      (from GroidWorld/)

The look: tuff and dungeon-brick walls framed by polished-deepslate and boundary-stone posts every three or four blocks, copper bands in
them; floors of polished andesite and smooth stone with deepslate-tile borders and copper inlays; ceilings of deepslate tile. Copper in
every stage of its weathering, chosen place by place: fresh (and waxed) by the forges and furnaces, verdigris where the water stands. Pipe
runs are lightning rods with cut-copper elbows; catwalks are EEEAB's iron grate on deepslate posts with iron-bar rails; magma and lava
glow under grates. Light is low and warm: redstone lamps set in the posts, lanterns on chains, the furnaces' own fire.

Every room is drawn by hand: its floor as a map of heights (one char per block: '#' is the wall's mass, digits and a..k are floor heights
0-20, other letters are what the room's legend says), its head room over that floor, then every catwalk, machine, prop, trap and light
placed at chosen coordinates. Writes src/main/resources/data/groidcinematics/structures/copper/delve/<room>.nbt (delve_kit.build checks
every room's walk, and that a room's variants match it).
"""
import argparse, os, sys

from delve_kit import Room, Palette, build, C, S, FACES, OPP

FOLDER = "copper/delve"
E = "eeeabsmobs:"
DNL = "dungeonnowloading:"

MASS = [("tuff", 1)]
FACE = [("tuff", 6), (E + "dungeon_brick", 4), ("deepslate_bricks", 2), ("cracked_deepslate_bricks", 1)]
DARK = [(E + "dungeon_brick", 6), ("deepslate_bricks", 3), ("cracked_deepslate_bricks", 1), ("deepslate_tiles", 2)]
CEIL = [("deepslate_tiles", 5), ("polished_deepslate", 2), ("cracked_deepslate_tiles", 1)]
FLOOR = [("polished_andesite", 5), ("smooth_stone", 4), ("andesite", 1)]
TILE = [("deepslate_tiles", 5), ("cracked_deepslate_tiles", 1), ("polished_deepslate", 2)]
POST = ("polished_deepslate", {})
PILLAR = (E + "polished_boundary_stone_pillar", {"axis": "y"})
GRATE = E + "iron_grate"

CU = Palette(
    wall=MASS, floor=FLOOR, trim="polished_deepslate", pillar=POST, stairs="polished_deepslate_stairs", slab="polished_deepslate_slab",
    rail="iron_bars", bars="iron_bars", grate=GRATE, deck=GRATE, lamp="redstone_lamp", hanging="lantern", chain="chain", liquid="lava",
    door=dict(pillar=("polished_deepslate", {}), lintel="waxed_cut_copper", final="polished_deepslate", pool=FOLDER),
    markers={"melee": "white_concrete", "ranged": "light_gray_concrete", "skirmisher": "gray_concrete", "brute": "black_concrete",
             "flyer": "yellow_concrete", "support": "cyan_concrete"})

STAGES = ("", "exposed_", "weathered_", "oxidized_")
N4 = ((1, 0), (-1, 0), (0, 1), (0, -1))
FACING = {(1, 0): "east", (-1, 0): "west", (0, 1): "south", (0, -1): "north"}


def cu(kind, age=0):
    """Copper at {age} (0 fresh, 1 exposed, 2 weathered, 3 oxidised), always waxed: kind is block, cut, stairs or slab."""
    s = STAGES[max(0, min(3, age))]
    if kind == "block": return "waxed_copper_block" if not s else f"waxed_{s}copper"
    if kind == "cut": return f"waxed_{s}cut_copper"
    return f"waxed_{s}cut_copper_{kind}"


# ---- drawing a room ------------------------------------------------------------------------------
def H(c):
    """A drawn cell's floor height: digits 0-9, a..k 10-20; None for the wall's mass."""
    if c == "#": return None
    if c.isdigit(): return int(c)
    if "a" <= c <= "k": return 10 + ord(c) - ord("a")
    return None


def drawn(rows, width):
    for z, r in enumerate(rows):
        if len(r) != width: raise SystemExit(f"map row {z} is {len(r)} wide, not {width}: {r!r}")
    return {(x, z): c for z, r in enumerate(rows) for x, c in enumerate(r)}


def top_of(R, x, y, z):
    """The first block that is not air over (x, y, z)."""
    while y < R.sy and R.is_air(x, y, z): y += 1
    return y


def works(W, Ht, D, seed, v, rows, head, fl=H, floor=FLOOR):
    """A room of the Works: solid tuff, its drawn floor carved out with {head}(x, z, h) blocks of air over each floor cell."""
    cells = drawn(rows, W)
    R = Room(W, Ht, D, seed, v, CU); R.shell()
    for (x, z), c in cells.items():
        h = fl(c)
        if h is None: continue
        R.mix(x, h, z, floor)
        for y in range(h + 1, min(R.sy - 1, h + 1 + head(x, z, h))): R.air(x, y, z)
    return R, cells


def skin(R, cells, fl=H, mix=CEIL):
    """The ceiling over every floor cell faced with deepslate tile (where it is still the raw mass)."""
    for (x, z), c in cells.items():
        h = fl(c)
        if h is None: continue
        t = top_of(R, x, h + 1, z)
        if t < R.sy and R.get(x, t, z) == "minecraft:tuff": R.mix(x, t, z, mix)


def frame(R, cells, fl=H, step=4, off=0, bands=(), age=lambda x, z: 1, lamp=None, post=POST, face=FACE, cornice=True, only=None):
    """Dresses the walls round the drawn floor: a post every {step} along each wall (counted from {off}), {face} between, copper bands at
    {bands} blocks over the floor, a redstone lamp in every other post {lamp} blocks up, a deepslate cornice under the ceiling. {age}(x, z):
    how weathered the copper is there. {only}(x, z): dress just these wall cells."""
    for (x, z), c in cells.items():
        h = fl(c)
        if h is None: continue
        top = top_of(R, x, h + 1, z)
        for dx, dz in N4:
            wx, wz = x + dx, z + dz
            if not R.inside(wx, 0, wz) or cells.get((wx, wz), "#") != "#": continue
            if only and not only(wx, wz): continue
            along = wx if dz else wz
            is_post = (along - off) % step == 0
            for y in range(h + 1, top):
                if R.is_air(wx, y, wz) or R.get(wx, y, wz).endswith("jigsaw"): continue
                k = y - h
                if is_post:
                    if lamp and k == lamp and ((along - off) // step) % 2 == 0: R.set(wx, y, wz, "redstone_lamp", lit="true")
                    else: R.set(wx, y, wz, post[0], **post[1])
                elif k in bands: R.set(wx, y, wz, cu("cut", age(wx, wz)))
                elif cornice and y == top - 1 and k > 2: R.set(wx, y, wz, "polished_deepslate")
                else: R.mix(wx, y, wz, face)


def risers(R, cells, fl=H, step=4, off=0, lip="polished_deepslate", face=DARK, band=None, rail_y=None):
    """Faces the drop where a higher drawn floor meets a lower one: a {lip} on the edge, {face} below it, a post every {step} along the drop,
    a copper {band} (age) one under the lip; {rail_y}=True puts iron bars along the lip (a gallery's rail), skipping stair heads."""
    for (x, z), c in cells.items():
        h = fl(c)
        if h is None: continue
        for dx, dz in N4:
            n = cells.get((x + dx, z + dz), "#")
            lo = fl(n)
            if lo is None or lo >= h - 1: continue
            along = x if dz else z
            for y in range(lo + 1, h):
                if (along - off) % step == 0: R.set(x, y, z, "polished_deepslate")
                elif band is not None and y == h - 1: R.set(x, y, z, cu("cut", band))
                else: R.mix(x, y, z, face)
            if R.get(x, h, z).endswith(("andesite", "smooth_stone", "tuff")): R.set(x, h, z, lip)
            if rail_y and R.is_air(x, h + 1, z) and not R.get(x + dx, h, z + dz).endswith("stairs") \
                    and not R.get(x + dx, h - 1, z + dz).endswith("stairs") and R.get(x + dx, h, z + dz) != E + "iron_grate":
                R.set(x, h + 1, z, "iron_bars")


# ---- parts ---------------------------------------------------------------------------------------
def deck(R, x0, z0, x1, z1, y, block=GRATE, legs=(), leg=("polished_deepslate_wall", {})):
    """A walkway or floor of {block} at y over (x0, z0)-(x1, z1), headroom cleared over it, on {legs} (posts down to whatever is under)."""
    for x in range(min(x0, x1), max(x0, x1) + 1):
        for z in range(min(z0, z1), max(z0, z1) + 1):
            R.set(x, y, z, block) if isinstance(block, str) else R.mix(x, y, z, block)
            for k in (1, 2):
                if not R.get(x, y + k, z).endswith(("jigsaw", "structure_block")): R.air(x, y + k, z)
    for (x, z) in legs:
        yy = y - 1
        while yy > 0 and R.is_air(x, yy, z): R.set(x, yy, z, leg[0], **leg[1]); yy -= 1


def rail(R, cells_xz, y, block="iron_bars"):
    """A rail at y on each of [(x, z), ...] (iron bars unless told)."""
    for (x, z) in cells_xz:
        if R.is_air(x, y, z): R.set(x, y, z, block)


def pipe(R, pts, y=None, elbow=None, age=1):
    """A pipe run of lightning rods along a polyline of points [(x, y, z), ...] (straight segments), a cut-copper elbow at every corner and
    end ({elbow}: another block for them)."""
    elbow = elbow or cu("cut", age)
    for (a, b) in zip(pts, pts[1:]):
        d = tuple((q > p) - (q < p) for p, q in zip(a, b))
        f = {(1, 0, 0): "east", (-1, 0, 0): "west", (0, 1, 0): "up", (0, -1, 0): "down", (0, 0, 1): "south", (0, 0, -1): "north"}[d]
        p = list(a)
        while tuple(p) != tuple(b):
            p = [p[i] + d[i] for i in range(3)]
            if tuple(p) != tuple(b): R.set(*p, "lightning_rod", facing=f)
    for p in pts: R.set(*p, elbow)


def hang(R, x, y_top, z, n, end="lantern"):
    """A chain {n} long down from y_top, a lantern (or {end}) on its end."""
    for i in range(n): R.set(x, y_top - i, z, "chain", axis="y")
    if end: R.set(x, y_top - n, z, end, hanging="true") if end.endswith("lantern") else R.set(x, y_top - n, z, end)


def stairs(R, x, y, z, facing, name="polished_deepslate_stairs", half="bottom"):
    R.set(x, y, z, name, facing=facing, half=half)


def furnace(R, x, y, z, facing, lit=True):
    R.set(x, y, z, "blast_furnace", facing=facing, lit=str(lit).lower())


def lamp(R, x, y, z):
    R.set(x, y, z, "redstone_lamp", lit="true")


def sliding_door(R, x, y, z, facing="north", locked=True):
    """EEEAB's sliding door, three wide and three high, shut (a vault door that will not open: set into a wall as it is in the coreforge).
    Its parts run left to right along x (facing north/south) or z (facing east/west) from (x, y, z)."""
    along = (1, 0) if facing in ("north", "south") else (0, 1)
    for i, part in enumerate(("left", "center", "right")):
        for k in range(3):
            p = (x + along[0] * i, y + k, z + along[1] * i)
            R.set(*p, E + "sliding_door", level="1", lit="false", part=part, facing=facing, locked=str(locked).lower(), y_offset=str(k))
            R.nbt[p] = C({"id": S(E + "sliding_door_be")})


def dart(R, x, y, z, facing):
    R.set(x, y, z, E + "redstone_poison_dart_trap", facing=facing, lit="false")


def spikes(R, cells_xz, y):
    """Dungeon Now Loading's spikes set in a trench: the floor at y-1 under them, so they stand flush with the floor at y-1... the spikes at y."""
    for (x, z) in cells_xz: R.set(x, y, z, DNL + "spikes")


def pile(R, x, y, z, n=3, what="iron_ingot_pile"):
    R.set(x, y, z, DNL + what, pile=str(n))


WALLISH = ("_bars", "_pane", "_wall")
NOT_FULL = ("air", "slab", "stairs", "rod", "chain", "lantern", "bars", "pane", "_wall", "trapdoor", "door", "carpet", "ladder", "torch", "button",
            "lever", "jigsaw", "structure_block", "spikes", "pile", "candle", "skull", "head", "cobweb", "concrete")


def connect(R):
    """Bars and walls joined to what is beside them (as the game would join them when they are placed by hand)."""
    for (x, y, z), (n, p) in list(R.b.items()):
        s = n.split(":")[-1]
        if not s.endswith(WALLISH) or "wall_" in s: continue
        pr = dict(p)
        for f, (dx, dz) in FACES.items():
            m = R.get(x + dx, y, z + dz).split(":")[-1]
            joins = m.endswith(WALLISH) or not any(k in m for k in NOT_FULL)
            if s.endswith("_wall"): pr[f] = "low" if joins else "none"
            else: pr[f] = "true" if joins else "false"
        if s.endswith("_wall"): pr["up"] = "true"
        R.b[(x, y, z)] = (n, pr)
    return R


def finish(R, markers=()):
    for (x, y, z, who) in markers: R.marker(x, y, z, who)
    return connect(R)


# ---- the rooms -----------------------------------------------------------------------------------
def gatehouse(v=0):
    """The Gatehouse (the floor's start): where the hoist cage came down into the Works. Its north end is a landing two steps up before the
    great vault door the makers sealed behind them (EEEAB's sliding door, shut); the hoist cage stands on the main floor under its shaft,
    its winch against the west wall; a gallery three up runs along the east side behind iron bars to the way on (east, the main way),
    reached by a stair in its south end or off the landing. A guard's post with a desk and racks by the west way out."""
    W, Ht, D = 17, 11, 15
    rows = [
        # 0123456789abcdefg
        "#################",  # 0
        "#####3333333#####",  # 1
        "####33333333#####",  # 2
        "####333333334444#",  # 3
        "###2222222224444#",  # 4
        "##11111111114444#",  # 5
        "##11111111114444#",  # 6
        "##11111111114444#",  # 7  east way out at z7, y4
        "##11111111114444#",  # 8
        "1111111111114444#",  # 9  west way out at z9, y1
        "##11111111114444#",  # 10
        "##11111111234444#",  # 11 the stair up to the gallery
        "##11111111114444#",  # 12
        "###111111111#####",  # 13
        "#################",  # 14
    ]
    R, cells = works(W, Ht, D, 501, v, rows, lambda x, z, h: {1: 5, 2: 5, 3: 4, 4: 4}[h])
    skin(R, cells)
    age = lambda x, z: 0 if x >= 12 else (1 if z < 5 else 2)
    frame(R, cells, step=4, off=2, bands=(1,), age=age, lamp=3)
    # the landing: a step of copper stairs down from it, the vault door in its north wall in a copper frame
    for x in range(3, 12): stairs(R, x, 2, 4, "south", cu("stairs", 1))
    sliding_door(R, 7, 4, 0)
    for y in range(4, 8):
        for x in (6, 10): R.set(x, y, 0, cu("block", 1))
    for x in range(6, 11): R.set(x, 7, 0, cu("cut", 1))
    for x in (5, 11): R.set(x, 4, 1, "polished_deepslate_wall")
    lamp(R, 6, 6, 1); lamp(R, 10, 6, 1)
    R.set(5, 4, 1, "anvil", facing="east")
    hang(R, 8, 7, 3, 2)
    # the east gallery: a deck three up behind bars, a pipe run along its back wall into the ceiling
    for z in (4, 7, 10, 12): R.set(12, 5, z, "polished_deepslate_wall")                                  # posts in the rail
    rail(R, [(12, z) for z in range(4, 11)] + [(12, 12)], 5)
    stairs(R, 10, 2, 11, "east", cu("stairs", 1)); stairs(R, 11, 3, 11, "east", cu("stairs", 1))
    pipe(R, [(15, 7, 5), (15, 7, 11)], age=0)
    for z in (6, 9): R.set(15, 5, z, "decorated_pot", facing="east")
    R.set(15, 5, 10, cu("block", 0)); R.set(15, 6, 10, "lightning_rod", facing="up")
    # the hoist cage under its shaft: bars round a grate floor, a grate roof hung from chains, the shaft open over it
    for x in range(4, 8):
        for z in range(6, 10):
            edge = x in (4, 7) or z in (6, 9)
            R.set(x, 1, z, GRATE if not edge else cu("cut", 2))
            if edge and z != 9 and not (x == 7 and z in (7, 8)):
                for y in (2, 3, 4): R.set(x, y, z, "iron_bars")
            R.set(x, 5, z, "iron_bars")
    for x in range(4, 8):
        for z in range(6, 10):
            for y in range(6, Ht - 1): R.air(x, y, z)
    for (x, z) in ((4, 6), (7, 6), (4, 9), (7, 9)):
        for y in range(6, Ht - 1): R.set(x, y, z, "chain", axis="y")
    for (x, z) in ((5, 6), (6, 6), (5, 9), (6, 9)): R.set(x, Ht - 2, z, cu("cut", 2))                   # the shaft's lip
    pile(R, 5, 2, 7, 2); R.set(5, 2, 8, "lever", face="floor", facing="east")
    # the winch on the west wall: a copper drum on an axle of rods, its crank a grindstone
    for z in (6, 7, 8, 9):
        R.set(2, 2, z, cu("block", 2)); R.set(2, 3, z, cu("cut", 2))
    pipe(R, [(2, 4, 7), (2, 4, 8)], age=2)
    R.set(3, 2, 7, "grindstone", face="floor", facing="east")
    for y in range(4, 6): R.set(3, y, 8, "chain", axis="y")
    # the guard post by the west way: a desk of copper slabs on posts, racks of ingots, a crate stack
    for x in (2, 3, 4):
        R.set(x, 2, 12, cu("slab", 1), type="top")
    pile(R, 2, 3, 12, 2); R.set(4, 3, 12, "lantern")
    pile(R, 3, 2, 13, 2); pile(R, 4, 2, 13, 1); R.set(3, 3, 13, "decorated_pot", facing="south")
    R.set(9, 2, 13, "smithing_table"); R.set(10, 2, 13, "blast_furnace", facing="north", lit="true"); R.set(11, 2, 13, cu("block", 0))
    R.set(10, 3, 13, cu("stairs", 0), facing="north", half="top")
    # crates and a cart of ore on the main floor: the cover between the cage and the gallery stair
    for (x, z) in ((9, 7), (10, 7), (9, 8)): pile(R, x, 2, z, 2)
    R.set(10, 2, 8, cu("slab", 1), type="bottom"); pile(R, 9, 3, 7, 2)
    for (x, z) in ((9, 10), (10, 10)): R.set(x, 2, z, "rail", shape="east_west")
    R.set(9, 2, 10, "copper_ore"); R.set(10, 2, 10, "raw_copper_block")
    # the floor: a deepslate-tile walk from the cage to the landing, a copper inlay before the stair
    for z in range(5, 13): R.mix(8, 1, z, TILE)
    for x in range(10, 12):
        for z in range(11, 13): R.set(x, 1, z, cu("cut", 1))
    for x in range(3, 9):                                                                                # fresh copper round the cage's foot (Trials' spawner squares)
        for z in (5, 10): R.set(x, 1, z, cu("cut", 0))
    for z in range(5, 11):
        for x in (3, 8): R.set(x, 1, z, cu("cut", 0))
    for (x, z) in cells:                                                                                 # a deepslate-tile border where the main floor meets the walls
        if cells[(x, z)] == "1" and any(cells.get((x + dx, z + dz), "#") == "#" for dx, dz in N4) and R.get(x, 1, z).endswith(("andesite", "smooth_stone")):
            R.mix(x, 1, z, TILE)
    pipe(R, [(2, 5, 5), (11, 5, 5)], age=1)
    for x in (5, 8): R.set(x, 6, 5, "chain", axis="y")
    hang(R, 9, 6, 11, 1)
    # tool racks on the south wall: ingots and a lantern on copper-slab shelves, a grindstone and chains for hooks
    for x in (6, 7, 8): R.set(x, 3, 13, cu("slab", 1), type="top")
    pile(R, 6, 4, 13, 3); pile(R, 7, 4, 13, 1, "gold_ingot_pile"); R.set(8, 4, 13, "lantern")
    R.set(6, 2, 13, "barrel", facing="north"); R.set(7, 2, 13, "grindstone", face="floor", facing="north")
    R.set(2, 2, 5, "cauldron"); pile(R, 3, 2, 5, 2)
    R.door("east", 7, 4, main=True); R.door("west", 9, 1)
    return finish(R)


def crucible(v=0):
    """The Crucible (the floor's guardian): the casting hall. A sunken casting floor with the great crucible on a stepped dais in its middle
    (a lava core under a copper cross); ledges built into the walls three up all round (Trials' ledges) with the furnaces, anvils and pattern
    racks in their bays; grate bridges cross the hall at ledge height from the four sides to a ring round the dais (the coreforge's catwalk
    and Trials' X of catwalks), so the fight is on two heights: the moulds and slag heaps of the floor, and the bridges over it. While it is
    fought, lava creeps over the casting floor; the ledges, bridges and dais stay dry. One way in, from the south ledge."""
    W, Ht, D = 25, 14, 25
    ring = "#" + "4" * 3 + "1" * 17 + "4" * 3 + "#"
    dais_a = "#" + "4" * 3 + "1" * 5 + "2" * 7 + "1" * 5 + "4" * 3 + "#"
    dais_b = "#" + "4" * 3 + "1" * 5 + "2" + "3" * 5 + "2" + "1" * 5 + "4" * 3 + "#"
    dais_c = "#" + "4" * 3 + "1" * 5 + "23" + "LLL" + "32" + "1" * 5 + "4" * 3 + "#"
    rows = [
        "#" * 25,
        "#" * 5 + "4" * 15 + "#" * 5,
        "#" * 3 + "4" * 19 + "#" * 3,
        "#" * 2 + "4" * 4 + "1" * 13 + "4" * 4 + "#" * 2,
        "#" * 2 + "4" * 3 + "1" * 15 + "4" * 3 + "#" * 2,
        ring, ring, ring, ring,
        dais_a, dais_b, dais_c, dais_c, dais_c, dais_b, dais_a,
        ring, ring, ring, ring,
        "#" * 2 + "4" * 3 + "1" * 15 + "4" * 3 + "#" * 2,
        "#" * 2 + "4" * 4 + "1" * 13 + "4" * 4 + "#" * 2,
        "#" * 3 + "4" * 19 + "#" * 3,
        "#" * 25,
        "#" * 25,
    ]
    fl = lambda c: 0 if c == "L" else H(c)
    R, cells = works(W, Ht, D, 502, v, rows, lambda x, z, h: {0: 11, 1: 10, 2: 9, 3: 8, 4: 7}[h], fl=fl)
    skin(R, cells, fl=fl)
    age = lambda x, z: 0 if 7 <= x <= 17 and 7 <= z <= 17 else 2
    frame(R, cells, fl=fl, step=4, off=2, bands=(1, 5), age=age, lamp=3)
    # the crucible: lava in a 3x3 well on the dais, a cut-copper lip round it, the copper cross over it and the ladle hung on chains
    for x in range(11, 14):
        for z in range(11, 14): R.set(x, 0, z, "lava"); R.set(x, 1, z, "lava")
    for x in range(10, 15):
        for z in (10, 14): R.set(x, 3, z, cu("cut", 0))
    for z in range(11, 14):
        for x in (10, 14): R.set(x, 3, z, cu("cut", 0))
    for x in range(10, 15): R.set(x, 9, 12, cu("cut", 1))
    for z in range(10, 15): R.set(12, 9, z, cu("cut", 1))
    for y in range(10, 12): R.set(12, y, 12, "chain", axis="y")
    R.set(12, 8, 12, cu("block", 0)); R.set(12, 7, 12, "chain", axis="y"); R.set(12, 6, 12, "hopper", facing="down")
    for (x, z) in ((10, 10), (14, 10), (10, 14), (14, 14)):                                              # lightning-rod spikes on the lip's corners
        R.set(x, 4, z, "lightning_rod", facing="up")
    # bridges at ledge height, four ways in to a ring round the dais; legs of deepslate wall where they meet the floor
    legs = [(8, 8), (16, 8), (8, 16), (16, 16), (12, 5), (12, 19), (5, 12), (19, 12)]
    deck(R, 12, 3, 12, 7, 4, legs=[(12, 5)]); deck(R, 12, 17, 12, 21, 4, legs=[(12, 19)])
    deck(R, 3, 12, 7, 12, 4, legs=[(5, 12)]); deck(R, 17, 12, 21, 12, 4, legs=[(19, 12)])
    for a in range(8, 17):
        for (x, z) in ((a, 8), (a, 16), (8, a), (16, a)):
            R.set(x, 4, z, GRATE)
            for k in (1, 2): R.air(x, 4 + k, z)
    for (x, z) in legs[:4]:
        for y in range(2, 4): R.set(x, y, z, "polished_deepslate_wall")
    rail(R, [(11, z) for z in range(3, 8)] + [(13, z) for z in range(3, 8)] + [(11, z) for z in range(17, 22)] + [(13, z) for z in range(17, 22)], 5)
    rail(R, [(x, 11) for x in range(3, 8)] + [(x, 13) for x in range(3, 8)] + [(x, 11) for x in range(17, 22)] + [(x, 13) for x in range(17, 22)], 5)
    rail(R, [(a, 7) for a in range(7, 18) if a not in (11, 12, 13)] + [(a, 17) for a in range(7, 18) if a not in (11, 12, 13)], 5)
    rail(R, [(7, a) for a in range(8, 17) if a not in (11, 12, 13)] + [(17, a) for a in range(8, 17) if a not in (11, 12, 13)], 5)
    # flights from the casting floor up to the ledges: south-west and north-east, and one up to the north bridge's foot
    R.flight(6, 19, "west", 1, 4); R.flight(18, 5, "east", 1, 4)
    # the casting floor: rows of ingot moulds (copper slabs) along the west, slag heaps and a cooling trough east, crates by the dais
    for z in (5, 7, 17, 19):
        for x in (5, 6, 7): R.set(x, 2, z, cu("slab", 1), type="bottom")
    pile(R, 6, 3, 5, 3); pile(R, 5, 3, 19, 2, "gold_ingot_pile")
    for (x, z, b) in ((18, 18, "magma_block"), (19, 18, "blackstone"), (18, 19, "blackstone"), (17, 19, "magma_block"), (19, 17, "basalt")):
        R.set(x, 2, z, b)
    R.set(18, 3, 18, "blackstone_slab", type="bottom")
    for x in (18, 19): R.set(x, 2, 6, "cauldron") if x == 18 else R.set(x, 2, 6, cu("block", 2))
    for (x, z) in ((9, 6), (10, 6), (15, 18), (14, 18)): pile(R, x, 2, z, 2)
    pile(R, 9, 3, 6, 2)
    # the ledges' bays: blast furnaces under pipe stacks north, anvils and grindstones west, a pattern rack of copper east, crates south
    for x in (8, 12):                                                                                               # two blast furnaces under pipe stacks, the third bay is cold
        furnace(R, x, 5, 1, "south"); R.set(x + 1, 5, 1, "coal_block")
        pipe(R, [(x, 6, 1), (x, 11, 1)], age=0)
    for x in (9, 15): R.set(x, 5, 1, "anvil", facing="east")
    for z in (8,): R.set(1, 5, z, "grindstone", face="floor", facing="east")
    R.set(1, 5, 16, cu("block", 1))
    R.set(1, 5, 12, "smithing_table")
    for z in range(9, 16):
        if z != 12: R.set(23, 6, z, cu("slab", 2), type="top"); pile(R, 23, 7, z, 1 + z % 3)
    for (x, z) in ((5, 22), (6, 22), (18, 22), (19, 22)): pile(R, x, 5, z, 2)
    pile(R, 6, 6, 22, 2)    # hanging lanterns over the floor, chains from the ceiling at the ring's corners
    for (x, z) in ((8, 8), (16, 8), (8, 16), (16, 16)): hang(R, x, 12, z, 3)
    for (x, z) in ((4, 4), (20, 4), (4, 20), (20, 20)): hang(R, x, 11, z, 2)
    # lava creeps over the casting floor once the fight is on (the dais, ledges and bridges stay dry)
    R.event(12, 1, 6, "rise fluid=lava h=1 r=11 every=120 from=2", base=cu("cut", 1))
    risers(R, cells, fl=fl, off=2, band=1, rail_y=True)
    # the casting floor worn and inlaid: deepslate-tile runners under the bridges, fresh copper round the dais, mould channels of cut copper
    for a in range(4, 21):
        if R.get(12, 1, a).endswith(("andesite", "smooth_stone")): R.mix(12, 1, a, TILE)
        if R.get(a, 1, 12).endswith(("andesite", "smooth_stone")): R.mix(a, 1, 12, TILE)
    for a in range(8, 17):
        for (x, z) in ((a, 8), (a, 16), (8, a), (16, a)):
            if R.get(x, 1, z).endswith(("andesite", "smooth_stone", "tiles", "deepslate")): R.set(x, 1, z, cu("cut", 0))
    for (x0, z0) in ((5, 14), (17, 9)):                                                                   # mould beds: a 3x2 of slabs in a copper frame
        for x in range(x0, x0 + 3):
            for z in range(z0, z0 + 2): R.set(x, 1, z, cu("block", 1)); R.set(x, 2, z, cu("slab", 0), type="bottom")
    pile(R, 6, 3, 14, 2); pile(R, 18, 3, 10, 3)
    # a cart spur on the west floor: rails from the north ledge's foot to a cart of ore, a buffer at its end
    for z in range(4, 9): R.set(4, 2, z, "rail", shape="north_south")
    R.set(4, 2, 9, "polished_deepslate_wall"); R.set(4, 2, 3, "raw_copper_block"); R.set(4, 3, 3, "copper_ore")
    # tool racks and chains on the ledge walls, and the ledge bays' floors in deepslate tile with copper thresholds
    for (x, z, f) in ((2, 6, "east"), (2, 18, "east"), (22, 6, "west"), (22, 18, "west")):
        R.set(x, 6, z, "chain", axis="y"); R.set(x, 7, z, "chain", axis="y"); R.set(x, 5, z, "decorated_pot", facing=f)
    for (x, z) in ((7, 2),):
        R.set(x, 5, z, "grindstone", face="floor", facing="south")
    R.set(17, 5, 22, "decorated_pot", facing="east")
    for (x, z) in ((6, 2),): R.set(x, 5, z, "cauldron"); R.set(x, 6, z, "chain", axis="y")
    R.set(18, 5, 2, cu("block", 2)); R.set(18, 6, 2, "chain", axis="y")
    for y in range(5, 11): R.set(2, y, 2, "chain", axis="y") if R.is_air(2, y, 2) else None
    # a broken bridge rail and a fallen pipe on the floor (the hall is old): cover by the east flight
    R.set(15, 2, 20, "lightning_rod", facing="east"); R.set(16, 2, 20, "lightning_rod", facing="east"); R.set(17, 2, 20, cu("cut", 2))
    R.set(9, 2, 18, cu("stairs", 2), facing="east"); R.set(9, 2, 19, cu("block", 2)); R.set(9, 3, 19, cu("slab", 2), type="bottom")
    R.door("south", 12, 4, main=True)
    return finish(R, [(5, 2, 9, "brute"), (19, 2, 15, "melee"), (12, 5, 16, "ranged"), (3, 5, 3, "ranged"), (21, 5, 21, "skirmisher"), (10, 4, 11, "brute")])


def hammer_floor(v=0):
    """The Hammer Floor (a miniboss): the drop hammer's forge. A dais in the middle of the hall carries the anvil, and over it the hammer, a
    3x3 head of copper hung from chains between two guide posts; a U-shaped gallery four up runs round the hall on the north, west and east,
    climbed by broad stairs at its south ends, with the hearths and their pipe stacks on its back wall. The south floor is the quench: water
    tanks, racks of tongs, coal. Doors: the floor (south), the gallery (west and east). Variant b: the hammer has fallen (its head on the dais,
    the guide posts bent), the gallery's west run is broken."""
    W, Ht, D = 19, 12, 19
    side = "#55" + "1" * 13 + "55#"
    dais = "#55" + "1" * 4 + "3" * 5 + "1" * 4 + "55#"
    rows = ["#" * 19, "##" + "5" * 15 + "##", "#" + "5" * 17 + "#", side, side, side, side, dais, dais, dais, dais, dais, side, side, side,
            "#" + "1" * 17 + "#", "#" + "1" * 17 + "#", "#" + "1" * 17 + "#", "#" * 19]
    R, cells = works(W, Ht, D, 503, v, rows, lambda x, z, h: {1: 9, 3: 7, 5: 5}[h])
    skin(R, cells)
    frame(R, cells, step=4, off=1, bands=(1,), age=lambda x, z: 0 if z < 3 else 1, lamp=3)
    R.flight(1, 14, "north", 1, 5, width=2); R.flight(16, 14, "north", 1, 5, width=2)
    R.flight(9, 13, "north", 1, 3); R.flight(5, 8, "east", 1, 3)
    # the hammer: guide posts of polished deepslate either side of the dais, a copper head on chains (or fallen, in b)
    for x in (7, 11):
        for y in range(4, 11): R.set(x, y, 9, "polished_deepslate" if y % 3 else cu("cut", 1))
    if v == 0:
        for x in range(8, 11):
            for z in range(8, 11):
                R.set(x, 8, z, cu("block", 0)); R.set(x, 7, z, cu("slab", 0), type="top")
        for (x, z) in ((8, 8), (10, 10), (8, 10), (10, 8)): R.set(x, 9, z, "chain", axis="y"); R.set(x, 10, z, "chain", axis="y")
        R.set(9, 4, 9, "anvil", facing="east")
    else:
        for (x, z) in ((8, 9), (9, 9), (10, 9), (9, 8), (9, 10)): R.set(x, 4, z, cu("block", 1))
        R.set(8, 4, 8, cu("stairs", 1), facing="south"); R.set(10, 4, 10, cu("slab", 1), type="bottom")
        for y in (9, 10): R.set(9, y, 9, "chain", axis="y")
        R.set(11, 9, 9, "air"); R.set(11, 10, 9, "air"); R.set(12, 9, 9, cu("cut", 2))
    for (x, z) in ((7, 7), (11, 7), (7, 11), (11, 11)): R.set(x, 4, z, "polished_deepslate_wall")
    for x in range(7, 12):                                                                               # a fresh-copper ring round the dais' foot
        for z in (6, 12):
            if R.get(x, 1, z).endswith(("andesite", "smooth_stone")): R.set(x, 1, z, cu("cut", 0))
    for z in range(7, 12):
        for x in (6, 12):
            if R.get(x, 1, z).endswith(("andesite", "smooth_stone")): R.set(x, 1, z, cu("cut", 0))
    # the hearths on the north gallery's back wall: blast furnaces with pipe stacks, coal heaped by them
    for x in (4, 9, 14):
        furnace(R, x, 6, 1, "south"); pipe(R, [(x, 7, 1), (x, 10, 1)], age=0)
        R.set(x - 1, 6, 1, "coal_block"); R.set(x + 1, 6, 1, "campfire", lit="true", facing="south")
    for x in (6, 12): R.set(x, 6, 2, "barrel", facing="up"); R.set(x, 7, 2, "chain", axis="y")
    if v == 1:                                                                                           # the west gallery broken: its middle fallen to the floor
        for z in range(5, 9):
            R.air(1, 5, z); R.air(2, 5, z)
            R.set(3, 2, z, "cobbled_deepslate") if z % 2 else R.set(3, 2, z, cu("slab", 2), type="bottom")
        R.set(2, 2, 6, "polished_deepslate_wall"); R.set(2, 3, 6, cu("cut", 2))
    # the quench, south: water tanks of copper, tong racks, a coal bunker, crates; cover between the doors
    for x in (3, 4):
        R.set(x, 2, 16, cu("block", 2)); R.set(x, 3, 16, "water_cauldron", level="3")
    for x in (14, 15): R.set(x, 2, 16, "water_cauldron", level="2"); R.set(x, 2, 17, cu("block", 2))
    R.set(6, 2, 17, "coal_block"); R.set(7, 2, 17, "coal_block"); R.set(6, 3, 17, "coal_block"); R.set(7, 2, 16, "barrel", facing="up")
    R.set(11, 2, 17, "grindstone", face="floor", facing="north"); R.set(12, 2, 17, "smithing_table")
    for x in (5, 13): R.set(x, 2, 15, "barrel", facing="up"); R.set(x, 3, 15, "lantern")
    pile(R, 4, 2, 13, 3); pile(R, 14, 2, 13, 2, "gold_ingot_pile")
    for (x, z) in ((4, 5), (14, 5)): R.set(x, 2, z, "anvil", facing="south"); R.set(x, 2, z + 1, "barrel", facing="up")
    for z in range(3, 15): R.mix(9, 1, z, TILE) if R.get(9, 1, z).endswith(("andesite", "smooth_stone")) else None
    hang(R, 4, 10, 9, 3); hang(R, 14, 10, 9, 3); hang(R, 9, 10, 15, 2)
    risers(R, cells, off=1, band=1, rail_y=True)
    R.door("south", 9, 1); R.door("west", 10, 5); R.door("east", 6, 5)
    return finish(R, [(9, 4, 8, "brute"), (2, 6, 3, "ranged"), (16, 6, 3, "ranged"), (4, 2, 10, "melee"), (14, 2, 10, "melee"), (9, 6, 2, "skirmisher")])


def slag_run(v=0):
    """The Slag Run (a miniboss): the furnace line's tapping floor. A channel of molten slag runs the room's length under two grate bridges and
    a third that has fallen in; the north bank is the furnace line, raised two, its blast furnaces under a pipe run; the south bank is the
    working floor, slag carts and a loading dock. A spout in the west wall drools slag into the channel. Doors: the south bank (west), the
    north bank (east and north). Variant b: the east bridge is gone and a cart has been tipped across the channel instead."""
    W, Ht, D = 21, 11, 17
    north = "#" + "4" * 19 + "#"
    chan = "#" + "L" * 19 + "#"
    south = "#" + "2" * 19 + "#"
    rows = ["#" * 21, "##" + "4" * 17 + "##", north, north, north, north, north, chan, chan, chan,
            south, south, "#" + "2" * 13 + "3" * 6 + "#", "#" + "2" * 13 + "3" * 6 + "#", "#" + "2" * 13 + "3" * 6 + "#", "##" + "2" * 12 + "3" * 5 + "##", "#" * 21]
    fl = lambda c: 0 if c == "L" else H(c)
    R, cells = works(W, Ht, D, 504, v, rows, lambda x, z, h: {0: 8, 2: 6, 3: 5, 4: 5}[h], fl=fl)
    skin(R, cells, fl=fl)
    frame(R, cells, fl=fl, step=4, off=2, bands=(1,), age=lambda x, z: 0 if z < 8 else 2, lamp=3)
    for x in range(1, 20):
        for z in (7, 8, 9): R.set(x, 0, z, "magma_block"); R.set(x, 1, z, "lava")
    bridges = (4, 15) if v == 0 else (4,)
    for bx in bridges:
        for x in (bx, bx + 1):
            for z in (7, 8, 9): R.set(x, 3, z, GRATE)
        for z in (7, 8, 9):
            for x in (bx - 1, bx + 2): R.set(x, 4, z, "iron_bars")
        R.set(bx - 1, 2, 8, "polished_deepslate_wall"); R.set(bx + 2, 2, 8, "polished_deepslate_wall")
        for x in (bx, bx + 1):                                                                               # a step up at each end of the bridge, flush with the bank
            R.set(x, 3, 9, "polished_deepslate_stairs", facing="north")
            R.set(x, 3, 10, "polished_deepslate_stairs", facing="south")
            R.set(x, 4, 6, "polished_deepslate_stairs", facing="north")
    for (x, y, z, b) in ((10, 2, 7, cu("cut", 2)), (10, 2, 9, cu("cut", 2)), (11, 1, 8, cu("slab", 2))):                # the fallen bridge's stubs
        R.set(x, y, z, b) if not b.endswith("slab") else R.set(x, y, z, b, type="top")
    R.set(10, 3, 6, GRATE); R.set(10, 3, 10, GRATE)
    if v == 1:                                                                                               # a tipped slag cart wedged across
        for z in (7, 8, 9): R.set(15, 2, z, cu("block", 2)); R.set(16, 2, z, cu("slab", 2), type="top")
        R.set(15, 3, 8, cu("stairs", 2), facing="north")
    # the spout: a copper lip in the west wall and slag falling from it
    R.set(1, 5, 8, cu("cut", 0)); R.set(1, 4, 8, "magma_block"); R.set(1, 3, 8, "lava")
    # the furnace line on the north bank: furnaces at the back with a pipe over them, tap troughs, coal
    for i, x in enumerate((3, 7, 11, 15)):
        if i < 2:
            furnace(R, x, 5, 1, "south", lit=(i == 0)); R.set(x + 1, 5, 1, "coal_block")
        else:
            R.set(x, 5, 1, cu("block", 2))
    pipe(R, [(2, 8, 1), (18, 8, 1)], age=1)
    for x in (3, 7, 11, 15): R.set(x, 7, 1, "lightning_rod", facing="up") if R.is_air(x, 7, 1) else None
    for (x, z) in ((5, 3), (13, 3)): R.set(x, 5, z, "barrel", facing="up")
    R.set(9, 5, 3, "anvil", facing="east"); R.set(17, 5, 2, "grindstone", face="floor", facing="south"); R.set(9, 5, 4, cu("block", 1))
    pile(R, 9, 6, 4, 2)
    for x in (1, 19): R.set(x, 5, 2, "chain", axis="y"); R.set(x, 6, 2, "chain", axis="y")
    # the south bank: slag carts on rails, the dock raised one at the east with crates
    for x in range(2, 13): R.set(x, 3, 11, "rail", shape="east_west")
    R.set(13, 3, 11, "polished_deepslate_wall")
    for x in range(14, 20): stairs(R, x, 3, 11, "south")                                                   # a full-width step up onto the dock
    R.set(15, 4, 13, cu("block", 2)); R.set(16, 4, 13, "decorated_pot", facing="south")
    pile(R, 17, 4, 14, 3); R.set(15, 4, 14, "lantern")
    R.set(18, 4, 12, cu("block", 1)); pile(R, 18, 5, 12, 3)
    for (x, z) in ((4, 14), (8, 13), (11, 14)): R.set(x, 3, z, cu("block", 2)) if x != 8 else R.set(x, 3, z, "blackstone_slab", type="bottom")
    R.set(4, 4, 14, cu("slab", 2), type="bottom"); R.set(3, 3, 14, "cauldron")
    for z in range(10, 15): R.mix(10, 2, z, TILE) if R.get(10, 2, z).endswith(("andesite", "smooth_stone")) else None
    hang(R, 4, 9, 8, 2); hang(R, 15, 9, 8, 2); hang(R, 10, 9, 3, 3); hang(R, 6, 9, 13, 2)
    risers(R, cells, fl=fl, off=2, band=1)
    R.door("west", 12, 2); R.door("east", 4, 4); R.door("north", 16, 4)
    return finish(R, [(3, 3, 13, "melee"), (8, 3, 14, "brute"), (12, 5, 3, "ranged"), (6, 5, 4, "ranged"), (17, 4, 14, "skirmisher")])


def winding_pit(v=0):
    """The Winding Pit (a miniboss): the old shaft head. A square pit seven down in the middle of the room, the winding drum over it on a
    gantry; round it the head floor; down its inner walls, ledges step round the pit as Trials' tower does (a ledge a turn, one up from
    the last), so the fight runs from the pit's floor up the ledges to the rim. Doors: the rim (north and east), the pit's floor (south, by a
    drift tunnel). Variant b: the drum has broken loose; its cable hangs into the pit, and the second ledge has collapsed into rubble."""
    W, Ht, D = 19, 16, 19
    rim = "#" + "8" * 17 + "#"
    rows = ["#" * 19, "##" + "8" * 15 + "##", rim, rim,
            "#888" + "P" * 11 + "888#", "#888" + "P" * 11 + "888#"] + ["#888" + "P" * 11 + "888#"] * 9 + \
           ["#888" + "P" * 4 + "1" * 3 + "P" * 4 + "888#", "#" + "8" * 7 + "1" * 3 + "8" * 7 + "#", "##" + "8" * 6 + "1" * 3 + "8" * 6 + "##", "#" * 19]
    # P: the pit: its floor at 1, open to the head; the ledges inside it are built after
    fl = lambda c: 1 if c == "P" else H(c)
    R, cells = works(W, Ht, D, 505, v, rows, lambda x, z, h: 3 if z >= 16 else {1: 13, 8: 6}[h], fl=fl)
    for x in range(8, 11):                                                                               # the drift tunnel south runs under the rim
        for z in (16, 17): R.mix(x, 8, z, FLOOR); [R.air(x, y, z) for y in range(9, 15)]
    skin(R, cells, fl=fl)
    frame(R, cells, fl=fl, step=4, off=1, bands=(1, 4), age=lambda x, z: 2, lamp=3)
    # the ledges: L-shaped shelves one turn of the pit each, rising two at each corner by a stair
    led = [  # (x0, z0, x1, z1, y) floor blocks of each shelf
        (4, 4, 6, 14, 3),        # west, low
        (4, 4, 14, 5, 5),        # north
        (13, 4, 14, 14, 7),      # east, at the rim's foot
    ]
    for i, (x0, z0, x1, z1, y) in enumerate(led):
        if v == 1 and i == 1:
            for x in range(x0, x1 + 1):
                if x % 3: R.set(x, y, z0, cu("cut", 2))
            for x in range(6, 12, 2): R.set(x, 2, 7, "cobbled_deepslate"); R.set(x + 1, 2, 8, cu("slab", 2), type="bottom")
            continue
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                for yy in range(1, y + 1): R.mix(x, yy, z, DARK) if yy < y else R.mix(x, yy, z, TILE)
    # stairs between the shelves and from the pit floor
    for (x, y, z, f) in ((7, 2, 13, "west"), (7, 3, 6, "north"), (12, 6, 5, "east")):
        stairs(R, x, y, z, f)
    # the steps: pit floor (1) -> west shelf (3): two stairs at the shelf's south-east foot
    stairs(R, 8, 2, 12, "west")
    R.set(7, 2, 12, "polished_deepslate"); stairs(R, 7, 3, 12, "west")
    # west shelf (3) -> north shelf (5): stairs up along the west shelf's top end
    stairs(R, 5, 4, 7, "north"); R.set(5, 3, 7, "polished_deepslate"); stairs(R, 5, 5, 6, "north"); R.set(5, 4, 6, "polished_deepslate")
    # north shelf (5) -> east shelf (7)
    stairs(R, 12, 6, 5, "east"); R.set(12, 5, 5, "polished_deepslate")
    stairs(R, 12, 6, 4, "east"); R.set(12, 5, 4, "polished_deepslate")
    # east shelf (7) -> rim (8): one step
    # the winding gantry over the pit: deepslate-wall legs on the rim, a beam of polished deepslate, the drum (copper) and cable
    for (x, z) in ((3, 9), (15, 9)):
        for y in range(9, 13): R.set(x, y, z, "polished_deepslate_wall")
    for x in range(3, 16): R.set(x, 13, 9, "polished_deepslate")
    for x in range(8, 11): R.set(x, 12, 9, cu("block", 1)); R.set(x, 12, 8, cu("stairs", 1), facing="south", half="top"); R.set(x, 12, 10, cu("stairs", 1), facing="north", half="top")
    if v == 0:
        for y in range(4, 12): R.set(9, y, 9, "chain", axis="y")
        R.set(9, 3, 9, "lantern", hanging="true")
        for x in range(8, 11):
            for z in range(8, 11): R.set(x, 2, z, GRATE) if (x, z) != (9, 9) else None
        R.set(8, 2, 8, cu("cut", 2)); R.set(10, 2, 10, cu("cut", 2))
    else:
        for y in range(6, 12): R.set(9, y, 9, "chain", axis="y")
        for (x, z) in ((9, 9), (10, 9), (10, 10)): R.set(x, 2, z, "chain", axis="x")
        R.set(8, 2, 10, cu("block", 2)); R.set(8, 3, 10, cu("slab", 2), type="bottom")
    # the rim: a railing round the pit, the hoist house's gear (grindstones, barrels), the ore tubs; a cart track on the north rim
    for a in range(4, 15):
        for (x, z) in ((a, 3), (a, 15), (3, a), (15, a)):
            if R.is_air(x, 9, z) and not (x == 15 and 13 <= z <= 14): R.set(x, 9, z, "iron_bars")
    for x in range(2, 17): R.set(x, 9, 2, "rail", shape="east_west") if 4 <= x <= 14 else None
    R.set(3, 9, 2, "raw_copper_block"); R.set(15, 9, 2, "polished_deepslate_wall")
    for (x, z) in ((2, 6), (2, 12), (16, 12), (16, 6)): R.set(x, 9, z, "barrel", facing="up")
    R.set(2, 10, 6, "barrel", facing="up"); R.set(16, 9, 16, "grindstone", face="floor", facing="west"); R.set(2, 9, 16, "anvil", facing="north")
    R.set(16, 9, 9, cu("block", 1)); R.set(16, 10, 9, "lightning_rod", facing="up")
    # the pit's floor: muck and ore, a lamp-post and the drift tunnel south
    for (x, z) in ((5, 10), (12, 11), (6, 13)): R.set(x, 2, z, "raw_copper_block") if x != 6 else R.set(x, 2, z, "copper_ore")
    R.set(12, 2, 12, "cobbled_deepslate"); R.set(11, 2, 13, "barrel", facing="up")
    for z in range(15, 18): R.mix(9, 1, z, TILE)
    hang(R, 4, 14, 4, 3); hang(R, 14, 14, 14, 3)
    risers(R, cells, fl=fl, off=1, step=3, band=2, face=FACE)
    # the shaft's walls: a copper band at each shelf's lip, lamps between posts, the shelves' faces in deepslate tile with a copper lip
    for (x0, z0, x1, z1, y) in led:
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                if x0 == 4 and x1 == 14 and v == 1: continue
                inner = [(x + dx, z + dz) for dx, dz in N4 if 7 <= x + dx <= 12 and 6 <= z + dz <= 14 and R.is_air(x + dx, y, z + dz)]
                if inner:
                    R.set(x, y, z, cu("cut", 1))
                    for yy in range(2, y): R.mix(x, yy, z, TILE) if (x + z) % 4 else R.set(x, yy, z, "polished_deepslate")
    for (x, y, z) in ((3, 5, 7), (3, 5, 11), (15, 4, 8), (15, 4, 12), (8, 4, 3), (11, 6, 3), (8, 5, 15), (11, 5, 15)):
        if not R.is_air(x, y, z): lamp(R, x, y, z)
    for (x, z) in ((7, 7), (12, 12)): hang(R, x, 12, z, 4)
    for x in range(5, 14):                                                                               # the pit floor: spoil and ore in the muck
        for z in range(6, 15):
            if R.get(x, 1, z).endswith(("andesite", "smooth_stone")) and (x * 7 + z * 3) % 5 == 0: R.set(x, 1, z, "cobbled_deepslate")
            elif R.get(x, 1, z).endswith(("andesite", "smooth_stone")) and (x + z * 5) % 7 == 0: R.set(x, 1, z, "copper_ore")
    R.door("south", 9, 1); R.door("north", 12, 8); R.door("east", 5, 8)
    return finish(R, [(9, 2, 6, "brute"), (5, 4, 10, "melee"), (10, 6, 4, "ranged"), (13, 8, 10, "ranged"), (6, 9, 16, "skirmisher")])


def flame_trap(R, x, y, z):
    R.set(x, y, z, E + "stepping_flame_trap", open="false")


def spike_trap(R, x, y, z, big=False):
    R.set(x, y, z, "legendary_monsters:" + ("big" if big else "small") + "_spike_trap_block", powered="false")


def assay_line(v=0):
    """The Assay Line (a trap room): the long corridor where ore was tested, climbing south in three flights. Assay bays open off both sides
    (benches, crucibles, a cauldron: the cover); between them the walls hold poison-dart traps that fire across the line on a pulse, the low
    run's floor is set with flame traps in a checker, the middle run with spike traps that rise in turn. A safe line of deepslate tile
    zigzags through (west, then east, then west) for whoever reads it. Doors: north (low) and south (high). Variant b: the flame traps and the
    spikes swap runs, and the safe line runs the other way."""
    W, Ht, D = 11, 9, 23
    body = lambda h: "##" + h * 7 + "##"
    alc = lambda h: "#" + h * 9 + "#"
    rows = ["#" * 11, alc("1"), body("1"), body("1"), alc("1"), alc("1"), body("1"), body("1"), body("1"),
            alc("2"), alc("2"), body("2"), body("2"), body("2"), alc("3"), alc("3"), body("3"), body("3"), body("3"), alc("3"), alc("3"),
            body("3"), "#" * 11]
    R, cells = works(W, Ht, D, 506, v, rows, lambda x, z, h: 4 if cells_alc(x) else 5)
    skin(R, cells)
    frame(R, cells, step=3, off=0, bands=(1, 3), age=lambda x, z: 1, lamp=None)
    flip = v == 1
    safe = {}                                                                                            # z -> the safe line's x on that run
    for z in range(1, 9): safe[z] = 6 if flip else 2
    for z in range(9, 14): safe[z] = 2 if flip else 8
    for z in range(14, 22): safe[z] = 8 if flip else 2
    for z, x in safe.items(): R.mix(x, H(cells[(x, z)]), z, TILE)
    for z in (9, 14):                                                                                    # copper nosings where the runs step up
        for x in range(1, 10): R.set(x, H(cells[(x, z)]), z, cu("cut", 0)) if x != safe[z] else None
    # the low run (z2-8) and the middle run (z10-13): a checker of one kind of trap each, never on the safe line
    low, mid = ("flame", "spike") if not flip else ("spike", "flame")
    for z in range(2, 9):
        for x in range(2, 9):
            if x == safe[z] or (x + z) % 2: continue
            (flame_trap(R, x, 1, z) if low == "flame" else spike_trap(R, x, 1, z))
            if low == "spike": R.pulse(x, 0, z, 60, (z % 3) * 20, 20, 1)
    for z in range(10, 14):
        for x in range(2, 9):
            if x == safe[z] or (x + z) % 2: continue
            (flame_trap(R, x, 2, z) if mid == "flame" else spike_trap(R, x, 2, z))
            if mid == "spike": R.pulse(x, 1, z, 60, (z % 3) * 20, 20, 1)
    # the darts: in the corridor's walls at head height, each fired by a pulse cell in the mass behind it
    for i, (z, h) in enumerate(((3, 1), (7, 1), (12, 2), (17, 3), (21, 3))):
        for (x, f, back) in ((1, "east", 0), (9, "west", 10)):
            if (i + (x == 9)) % 2: continue
            dart(R, x, h + 2, z, f); R.pulse(back, h + 2, z, 50, i * 10, 4, 1)
    # the high run: the dispensers in the end walls of the last bays
    R.dispenser(1, 5, 19, "east"); R.pulse(0, 5, 19, 70, 0, 4, 2)
    R.dispenser(9, 5, 20, "west"); R.pulse(10, 5, 20, 70, 35, 4, 2)
    # the assay bays: benches of copper slabs, crucibles (cauldrons), furnaces, ore and ingots, a chest of samples
    for (x, z, h, what) in ((1, 4, 1, "furnace"), (9, 5, 1, "cauldron"), (1, 10, 2, "barrel"), (9, 9, 2, "furnace"), (1, 15, 3, "cauldron"),
                            (9, 14, 3, "barrel"), (1, 20, 3, "furnace"), (9, 19, 3, "chest")):
        if what == "furnace": R.set(x, h + 1, z, "blast_furnace", facing="east" if x == 1 else "west", lit="true")
        elif what == "chest": R.chest(x, h + 1, z, "west")
        elif what == "barrel": R.set(x, h + 1, z, "barrel", facing="up")
        else: R.set(x, h + 1, z, "cauldron")
    for (x, z, h) in ((1, 5, 1), (9, 4, 1), (1, 9, 2), (9, 10, 2), (1, 14, 3), (9, 15, 3), (1, 19, 3), (9, 20, 3)):
        if R.is_air(x, h + 1, z): R.set(x, h + 1, z, cu("slab", 1), type="top"); pile(R, x, h + 2, z, 1 + (x + z) % 3, "iron_ingot_pile" if z % 2 else "gold_ingot_pile")
    for (x, z, h) in ((1, 4, 1), (9, 9, 2), (1, 20, 3)): pipe(R, [(x, h + 2, z), (x, h + 4, z)], age=1)
    for z in (6, 12, 18): hang(R, 5, H(cells[(5, z)]) + 5, z, 1)
    R.door("north", 5, 1); R.door("south", 5, 3)
    return finish(R, [(5, 2, 6, "melee"), (5, 3, 12, "skirmisher"), (5, 4, 17, "ranged"), (6, 4, 20, "melee")])


def cells_alc(x):
    return x in (1, 9)


def press_floor(v=0):
    """The Press Floor (a trap room): the stamping hall. A sunken press bed runs down the middle, its floor set with big spike traps (the dies)
    that rise in turn; raised walkways run either side of it behind half-walls, and sticky pistons set in the walkways' back walls shove
    whoever stands before them toward the bed on a pulse. Crossings of grate bridge the bed at its ends and middle. Doors: both walkways
    (west and east) and the bed (south). Variant b: the middle crossing is out, and the pistons fire as a pair."""
    W, Ht, D = 15, 10, 17
    walk = "#" + "4" * 4 + "1" * 5 + "4" * 4 + "#"
    rows = ["#" * 15, "#" * 2 + "4" * 11 + "#" * 2] + [walk] * 13 + ["#" + "4" * 4 + "1" * 5 + "4" * 4 + "#", "#" * 15]
    R, cells = works(W, Ht, D, 507, v, rows, lambda x, z, h: {1: 7, 4: 4}[h])
    skin(R, cells)
    frame(R, cells, step=4, off=2, bands=(1,), age=lambda x, z: 1, lamp=3)
    risers(R, cells, off=1, band=0)
    # the dies: big spike traps down the bed in pairs, each pair on its own beat; a pulse cell under each
    for i, z in enumerate(range(3, 15, 2)):
        for x in (6, 8) if i % 2 else (7,):
            spike_trap(R, x, 1, z, big=True); R.pulse(x, 0, z, 80, (i * 13) % 80, 25, 1)
    for z in range(2, 16):                                                                                # the bed's gutters: copper channels by its sides
        for x in (5, 9):
            if R.get(x, 1, z).endswith(("andesite", "smooth_stone")): R.set(x, 1, z, cu("cut", 2))
    # the walkways: half-walls of deepslate on their lip with gaps; pistons in their back walls on pulses
    for z in range(2, 15):
        for x in (4, 10):
            if z % 4 != 0: R.set(x, 5, z, "polished_deepslate_wall")
    for k, z in enumerate((4, 8, 12)):
        for (x, f, back) in ((1, "east", 0), (13, "west", 14)):
            R.set(x, 5, z, "sticky_piston", facing=f, extended="false")
            ph = 0 if v == 1 else (k * 30 + (x == 13) * 15) % 90
            R.pulse(back, 5, z, 90, ph, 10, 1)
    # the crossings: grate over the bed at y4, rails of bars
    crossings = (2, 8, 14) if v == 0 else (2, 14)
    for z in crossings:
        for x in range(5, 10): R.set(x, 4, z, GRATE); R.air(x, 5, z); R.air(x, 6, z)
    for z in crossings:
        for x in (4, 10): R.air(x, 5, z)
    # stairs up out of the bed at its north end, either side
    R.flight(5, 4, "north", 1, 4); R.flight(9, 4, "north", 1, 4)
    # dressing: die racks and stamped plates on the walkways, the press frame (posts and a beam over the bed), lamps
    for z in (3, 7, 11):
        R.set(2, 5, z, "barrel", facing="up"); R.set(12, 5, z + 1, cu("block", 1)); pile(R, 12, 6, z + 1, 2)
    for z in (5, 10): R.set(2, 5, z, "anvil", facing="south"); R.set(12, 5, z, "smithing_table")
    for z in (2, 8, 14):
        for x in (4, 10):
            for y in range(6, 8): R.set(x, y, z, "polished_deepslate") if R.is_air(x, y, z) and z != 8 else None
        for x in range(4, 11): R.set(x, 8, z, cu("cut", 1)) if R.is_air(x, 8, z) else None
    for z in (5, 11): hang(R, 7, 8, z, 2)
    R.set(3, 5, 14, "grindstone", face="floor", facing="north"); R.set(11, 5, 2, "barrel", facing="up"); R.set(11, 6, 2, "lantern")
    R.door("west", 6, 4); R.door("east", 10, 4); R.door("south", 7, 1)
    return finish(R, [(7, 2, 6, "brute"), (2, 5, 9, "melee"), (12, 5, 6, "melee"), (7, 5, 14, "ranged")])


def quench_floor(v=0):
    """The Quench Floor (a trap room): the cooling deck over the old lava sumps. The floor is iron grate on steel beams over two sunken
    sumps of lava; while the room is fought, patches of the grate give way (crumble) and the lava creeps up; the beams of polished deepslate
    crossing the room, and the benches built along the walls, never fall. Spike traps guard the bench ends. Doors: west, east and north, at
    deck height. Variant b: the beams run the other way, the falling patches are elsewhere."""
    W, Ht, D = 17, 10, 17
    rows = ["#" * 17, "##" + "4" * 13 + "##"] + ["#" + "4" * 15 + "#"] * 13 + ["##" + "4" * 13 + "##", "#" * 17]
    R, cells = works(W, Ht, D, 508, v, rows, lambda x, z, h: 5)
    skin(R, cells)
    frame(R, cells, step=4, off=2, bands=(1, 3), age=lambda x, z: 2, lamp=3)
    # the sumps: two basins under the deck, lava in their floors
    for (x0, z0, x1, z1) in ((3, 3, 7, 13), (9, 3, 13, 13)):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                for y in (2, 3): R.air(x, y, z)
                R.set(x, 1, z, "lava")
                R.set(x, 4, z, GRATE)
    # the beams: polished deepslate on deepslate-wall legs, the safe lines across the deck
    beams = [((8, 1), (8, 15)), ((1, 8), (15, 8))] if v == 0 else [((5, 1), (5, 15)), ((11, 1), (11, 15)), ((1, 3), (15, 3))]
    for (a, b) in beams:
        for x in range(a[0], b[0] + 1):
            for z in range(a[1], b[1] + 1):
                R.set(x, 4, z, "polished_deepslate")
                if R.is_air(x, 3, z): R.set(x, 3, z, "polished_deepslate_wall"); R.set(x, 2, z, "polished_deepslate_wall")
    # the patches that give way, and the lava that rises
    falls = [(5, 6), (11, 11), (5, 11), (11, 5)] if v == 0 else [(8, 6), (8, 11), (3, 9), (13, 9)]
    for i, (x, z) in enumerate(falls): R.event(x, 4, z, f"crumble r=1 depth=1 at={2 + i % 2}", base=GRATE)
    R.event(8, 1, 2, "rise fluid=lava h=2 r=7 every=140 from=2", base="magma_block")
    # the benches along the walls (solid, safe): quench tanks, tong racks; spike traps at their ends on a pulse
    for (x0, z0, x1, z1) in ((1, 1, 2, 15), (14, 1, 15, 15)):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                if R.get(x, 4, z) == GRATE or R.get(x, 4, z).endswith(("andesite", "smooth_stone")): R.mix(x, 4, z, DARK)
                if 3 <= z <= 13 and not R.get(x, 5, z).endswith("jigsaw") and abs(z - 8) > 1: R.mix(x, 5, z, TILE)
    for z in (3, 7, 11):
        R.set(1, 6, z, "water_cauldron", level="3"); R.set(15, 6, z + 1, "water_cauldron", level="2")
        R.set(1, 6, z + 1, cu("slab", 2), type="bottom"); R.set(15, 6, z, "barrel", facing="up")
    for (x, z) in ((2, 2), (14, 14), (2, 14), (14, 2)):
        spike_trap(R, x, 4, z); R.pulse(x, 3, z, 70, (x + z) % 70, 20, 1)
    # steam pipes up through the deck from the sumps, lamps in the posts, chains over the beams
    for (x, z) in ((3, 3), (13, 13), (3, 13), (13, 3)):
        pipe(R, [(x, 5, z), (x, 7, z)], age=2); R.set(x, 4, z, cu("cut", 2))
    for (x, z) in ((8, 4), (8, 12), (4, 8), (12, 8)): hang(R, x, 7, z, 1)
    for x in (6, 10): R.set(x, 5, 1, "barrel", facing="up")
    R.set(8, 5, 15, "grindstone", face="floor", facing="north")
    R.door("west", 8, 4); R.door("east", 8, 4); R.door("north", 8, 4)
    return finish(R, [(8, 5, 6, "melee"), (8, 5, 12, "melee"), (2, 5, 8, "ranged"), (14, 5, 10, "ranged")])


def boiler_stack(v=0):
    """The Boiler Stack (vertical): a tall square shaft round the works' great boiler, a copper column greening as it rises. Stairs climb the
    shaft's walls (the south run to a landing on a pier, the east run on brackets to the north-east corner) to a gallery round the top on
    the north and west walls; a grate ring round the boiler at the first landing's height, and a ladder back down the west wall. The firebox
    at the boiler's foot, coal and water tanks round it. Doors: the foot (west), the first landing (east), the gallery (north). Variant b: the
    boiler has burst on its south face (a gash of slag and fallen plates), the grate ring is half gone."""
    W, Ht, D = 13, 20, 13
    rows = ["#" * 13] + ["#" + "1" * 11 + "#"] * 11 + ["#" * 13]
    R, cells = works(W, Ht, D, 509, v, rows, lambda x, z, h: 17)
    skin(R, cells)
    frame(R, cells, step=3, off=1, bands=(5, 11), age=lambda x, z: 2, lamp=None)
    for (x, y, z) in ((0, 4, 3), (0, 10, 9), (12, 11, 5), (12, 16, 9), (3, 16, 12), (9, 5, 0), (6, 9, 12)):
        lamp(R, x, y, z)
    # the boiler: 3x3 of copper, fresh at the foot and green at the top, cut-copper bands, a firebox of blast furnaces at its foot
    for y in range(2, 19):
        age = 0 if y < 6 else 1 if y < 10 else 2 if y < 15 else 3
        for x in range(5, 8):
            for z in range(5, 8):
                R.set(x, y, z, cu("cut", age) if y % 4 == 0 else cu("block", age))
    for (x, z, f) in ((6, 4, "north"), (4, 6, "west"), (8, 6, "east")): furnace(R, x, 2, z, f)
    for (x, z) in ((5, 4), (7, 4)): R.set(x, 2, z, "coal_block")
    for (x, z, y0, y1) in ((6, 4, 3, 18), (4, 6, 3, 9)): pipe(R, [(x, y0, z), (x, y1, z)], age=1)
    pipe(R, [(8, 16, 6), (11, 16, 6)], age=3); pipe(R, [(6, 17, 8), (6, 17, 11)], age=3)
    # the south run: a solid stair 2 wide climbing east against the south wall to a landing on a pier
    R.flight(4, 10, "east", 1, 7, width=2)
    for x in (10, 11):
        for z in (10, 11):
            for y in range(2, 7): R.mix(x, y, z, DARK)
            R.mix(x, 7, z, TILE)
    # the east run: north on brackets (open under), legs of deepslate wall
    R.flight(10, 9, "north", 7, 13, width=2, solid=False)
    for z in (8, 5):
        for x in (10, 11): R.set(x, 13 - (z - 3) - 1, z, "polished_deepslate_stairs", facing="south", half="top") if R.is_air(x, 13 - (z - 3) - 1, z) else None
    # the gallery round the top: a deck on the north and west walls, bars on its open edges
    for x in range(1, 12):
        for z in (1, 2, 3): R.mix(x, 13, z, TILE) if x >= 10 or z < 3 else None
    for z in range(3, 10):
        for x in (1, 2): R.mix(x, 13, z, TILE)
    for x in range(3, 10): R.set(x, 12, 3, "polished_deepslate_stairs", facing="south", half="top") if x % 3 == 0 else None
    for x in range(3, 10): R.set(x, 14, 3, "iron_bars")
    for z in range(4, 10): R.set(3, 14, z, "iron_bars")
    R.set(2, 14, 10, "iron_bars"); R.set(1, 14, 10, "air")
    R.ladder(1, 10, 1, 13, "east")
    # the grate ring round the boiler at the landing's height, joined to the landing
    ring = [(x, z) for x in range(4, 9) for z in range(4, 9) if x in (4, 8) or z in (4, 8)]
    if v == 1: ring = [(x, z) for (x, z) in ring if not (z == 8 or (x == 8 and z > 5))]
    for (x, z) in ring + [(9, 9), (9, 8)]:
        R.set(x, 7, z, GRATE)
    for (x, z) in ring:
        for dx, dz in N4:
            nx, nz = x + dx, z + dz
            if (nx in (3, 9) and 3 <= nz <= 9 or nz in (3, 9) and 3 <= nx <= 9) and R.is_air(nx, 7, nz) and (nx, nz) not in ((9, 9), (9, 8), (10, 9)):
                R.set(nx, 8, nz, "iron_bars") if R.is_air(nx, 8, nz) else None
    for (x, z) in ((4, 4), (8, 4), (4, 8)):
        R.set(x, 6, z, "polished_deepslate_stairs", facing="north" if z == 4 else "south", half="top")
    if v == 1:                                                                                           # the burst: a gash in the boiler's south face
        for (x, y) in ((6, 9), (6, 10), (7, 10), (6, 11)): R.set(x, y, 7, "magma_block")
        for (x, z) in ((6, 9), (7, 10), (5, 9)): R.set(x, 2, z, cu("block", 3)) if (x, z) != (7, 10) else R.set(x, 2, z, cu("slab", 3), type="bottom")
    # the foot: coal heaps, water tanks, a valve wheel (grindstone), crates
    for (x, z) in ((2, 2), (3, 2), (2, 3)): R.set(x, 2, z, "coal_block")
    R.set(2, 3, 2, "coal_block")
    for x in (9, 10): R.set(x, 2, 2, "water_cauldron", level="3")
    R.set(11, 2, 2, cu("block", 2)); R.set(11, 3, 2, "lightning_rod", facing="up")
    R.set(2, 2, 8, "barrel", facing="up"); R.set(3, 2, 8, "barrel", facing="up"); R.set(2, 3, 8, "barrel", facing="up")
    R.set(4, 2, 2, "grindstone", face="floor", facing="south")
    hang(R, 3, 18, 9, 4); hang(R, 9, 18, 3, 3)
    R.door("west", 6, 1); R.door("east", 10, 7); R.door("north", 6, 13)
    return finish(R, [(3, 2, 5, "melee"), (9, 2, 5, "melee"), (6, 8, 4, "ranged"), (10, 8, 11, "skirmisher"), (2, 14, 6, "ranged"), (6, 14, 2, "flyer")])


def lift_shaft(v=0):
    """The Lift Shaft (vertical): three floors stacked round an open lift shaft, the cage stuck at the middle one. The ground floor is the
    loading bay (carts and crates), the middle the control floor (levers, a desk, the brake), the top the winding floor (the drum and
    its gear over the shaft). Stairs between them in opposite corners, so a climb crosses each floor. Doors: one a floor (south, west, east).
    Variant b: the cage has dropped to the bottom; the middle floor's south side has fallen through."""
    W, Ht, D = 15, 18, 15
    rows = ["#" * 15] + ["#" + "1" * 13 + "#"] * 13 + ["#" * 15]
    R, cells = works(W, Ht, D, 510, v, rows, lambda x, z, h: 14)
    skin(R, cells)
    frame(R, cells, step=4, off=1, bands=(4, 9), age=lambda x, z: 1, lamp=2)
    shaft = lambda x, z: 5 <= x <= 9 and 5 <= z <= 9
    for y in (6, 11):
        for x in range(1, 14):
            for z in range(1, 14):
                if shaft(x, z): continue
                if v == 1 and y == 6 and z >= 11 and 4 <= x <= 10: continue
                R.mix(x, y, z, FLOOR if y == 6 else TILE)
        for a in range(4, 11):                                                                            # the shaft's rim: cut copper, a rail of bars
            for (x, z) in ((a, 4), (a, 10), (4, a), (10, a)):
                if R.get(x, y, z) != "minecraft:air": R.set(x, y, z, cu("cut", 1)); R.set(x, y + 1, z, "iron_bars")
        for (x, z) in ((4, 4), (10, 4), (4, 10), (10, 10)):
            for yy in range(y - 4, y): R.set(x, yy, z, "polished_deepslate")
    R.flight(12, 12, "north", 1, 6, width=2)
    R.flight(2, 2, "south", 6, 11, width=2)
    for (x, z) in ((12, 6), (13, 6), (12, 7), (13, 7)): R.air(x, 7, z) if R.get(x, 7, z) == "minecraft:iron_bars" else None
    # the cage: bars round a grate floor, stuck at the middle floor (or dropped, in b), its cable of chains from the drum
    cy = 6 if v == 0 else 1
    for x in range(6, 9):
        for z in range(6, 9):
            R.set(x, cy, z, GRATE); R.set(x, cy + 4, z, GRATE)
            if x in (6, 8) or z in (6, 8):
                for y in range(cy + 1, cy + 4):
                    if not (z == 6 and x == 7): R.set(x, y, z, "iron_bars")
    for y in range(cy + 1, cy + 4): R.air(7, y, 6)
    for y in range(4, 7) if v == 0 else (): R.air(7, 7, 5)
    if v == 0:
        for k in (1, 2): R.air(7, 6 + k, 4)
    for y in range(cy + 5, 16): R.set(7, y, 7, "chain", axis="y")
    # the winding floor: the drum over the shaft on a beam, its gear (grindstones), a brake lever
    for x in range(4, 11): R.set(x, 16, 7, "polished_deepslate")
    for x in range(6, 9): R.set(x, 15, 7, cu("block", 2)); R.set(x, 15, 6, cu("stairs", 2), facing="south", half="top"); R.set(x, 15, 8, cu("stairs", 2), facing="north", half="top")
    R.set(7, 15, 7, cu("block", 2))
    for (x, z) in ((3, 7), (11, 7)): R.set(x, 12, z, "grindstone", face="floor", facing="east"); R.set(x, 13, z, cu("cut", 2))
    R.set(12, 12, 2, "barrel", facing="up"); R.set(12, 13, 2, "barrel", facing="up"); R.set(2, 12, 12, "anvil", facing="north")
    R.set(11, 12, 12, "lever", face="floor", facing="north"); R.set(12, 12, 12, cu("block", 1))
    # the control floor: a desk of copper slabs with levers and lamps, the brake (a grindstone) by the shaft
    for x in range(10, 14): R.set(x, 7, 1, cu("slab", 1), type="top")
    for x in (10, 12): R.set(x, 8, 1, "lever", face="floor", facing="south")
    R.set(11, 8, 1, "lantern"); R.set(13, 8, 1, "lantern")
    R.set(3, 7, 8, "grindstone", face="floor", facing="east"); R.set(2, 7, 8, cu("block", 1))
    R.set(12, 7, 9, "barrel", facing="up"); pile(R, 1, 7, 12, 3)
    # the loading bay: carts on a spur to the shaft, crates, an ore heap
    for x in range(2, 7): R.set(x, 2, 11, "rail", shape="east_west")
    R.set(2, 2, 11, "raw_copper_block"); R.set(7, 2, 11, "polished_deepslate_wall")
    for (x, z) in ((2, 2), (3, 2), (2, 3), (11, 3)): R.set(x, 2, z, "barrel", facing="up")
    R.set(2, 3, 2, "barrel", facing="up"); R.set(12, 2, 4, "copper_ore"); R.set(11, 2, 4, "raw_copper_block")
    hang(R, 3, 10, 3, 2); hang(R, 11, 10, 11, 2); hang(R, 3, 15, 11, 2); hang(R, 11, 15, 3, 2)
    R.door("south", 7, 1); R.door("west", 10, 6); R.door("east", 10, 11)
    return finish(R, [(3, 2, 6, "melee"), (11, 2, 8, "melee"), (12, 7, 5, "ranged"), (2, 7, 4, "skirmisher"), (8, 12, 12, "ranged"), (2, 12, 6, "brute")])


def heart_engine(v=0):
    """The Heart Engine (the boss room): the Works' engine house, an octagonal hall round the engine itself. The engine stands on one broad
    dais two up from the outer ring, its copper tower rising to the roof; a moat of slag rings the dais, crossed by four 3-wide grate causeways
    that end in a stair flush with the dais. A 3-wide gallery rings the hall at the height of the engine's shoulder, reached by two broad
    stairs from the outer floor, with two bridges to the shoulder: the fight moves from the ring, over the causeways and the dais, up to the
    gallery. One way in, from the south."""
    W, Ht, D = 31, 18, 31
    c = 15
    def kind(x, z):
        dx, dz = abs(x - c), abs(z - c)
        d = max(dx, dz, int((dx + dz) * 0.72))
        if d >= 15: return "#"
        if d >= 10: return "3"                                                                           # the outer ring floor (feet 4)
        if d >= 8: return "L"                                                                            # the moat, two wide
        return "4"                                                                                       # the dais (feet 5)
    rows = ["".join(kind(x, z) for x in range(W)) for z in range(D)]
    for z in (14, 15, 16):                                                                               # four 3-wide causeways over the moat
        rows[z] = "".join("C" if ch == "L" else ch for ch in rows[z])
    for x in (14, 15, 16):
        for z in range(D):
            if rows[z][x] == "L": rows[z] = rows[z][:x] + "C" + rows[z][x + 1:]
    fl = lambda ch: 0 if ch == "L" else 3 if ch == "C" else H(ch)
    R, cells = works(W, Ht, D, 511, v, rows, lambda x, z, h: 15 - h, fl=fl)
    skin(R, cells, fl=fl)
    frame(R, cells, fl=fl, step=3, off=0, bands=(1, 6), age=lambda x, z: 1 if z > 15 else 2, lamp=3)
    for (x, z), ch in cells.items():
        if ch == "L": R.set(x, 0, z, "lava"); R.set(x, 1, z, "lava") if (x + z) % 3 else R.set(x, 1, z, "magma_block")
        if ch == "C": R.set(x, 3, z, GRATE); R.set(x, 2, z, "polished_deepslate") if (x + z) % 2 else R.set(x, 2, z, "magma_block")
    risers(R, cells, fl=fl, off=0, band=0)
    # every causeway ends on a row of stairs set into the dais edge: the step onto the dais is a stair, never a hop
    for (x, z), ch in cells.items():
        if ch != "4": continue
        for d, f in (((1, 0), "west"), ((-1, 0), "east"), ((0, 1), "north"), ((0, -1), "south")):
            if cells.get((x + d[0], z + d[1])) == "C" and R.get(x, 4, z).endswith(("andesite", "smooth_stone", "tiles")):
                R.set(x, 4, z, "polished_deepslate_stairs", facing=f, half="bottom")
                break
    # the engine: a 5x5 copper tower above its shoulder, banded, pipe columns at its corners
    for y in range(10, 17):
        age = 0 if y < 11 else 1 if y < 14 else 2
        for x in range(13, 18):
            for z in range(13, 18):
                edge = x in (13, 17) or z in (13, 17)
                if edge: R.set(x, y, z, cu("cut", age) if y in (12, 15) else cu("block", age))
                else: R.set(x, y, z, cu("block", age))
    for (x, z) in ((12, 12), (18, 12), (12, 18), (18, 18)):
        pipe(R, [(x, 7, z), (x, 16, z)], age=1)
    # the engine's shoulder: a 7x7 deck at gallery height with a rail on its outer edge
    for x in range(12, 19):
        for z in range(12, 19):
            R.set(x, 9, z, cu("cut", 1) if x in (12, 18) or z in (12, 18) else GRATE)
            for k in (1, 2): R.air(x, 9 + k, z)
    for x in range(12, 19):
        for z in (12, 18): R.set(x, 10, z, "iron_bars") if not (13 <= x <= 17) else None
    for z in range(12, 19):
        for x in (12, 18): R.set(x, 10, z, "iron_bars") if not (13 <= z <= 17) else None
    # the gallery: a 3-wide ring over the outer floor's inner edge, with a rail on its inner edge only
    gal = [(x, z) for (x, z), ch in cells.items() if ch == "3" and kind(x, z) == "3"
           and (max(abs(x - c), abs(z - c), int((abs(x - c) + abs(z - c)) * 0.72)) <= 12)]
    for (x, z) in gal:
        R.set(x, 9, z, GRATE)
        for k in (1, 2): R.air(x, 9 + k, z)
    for (x, z) in gal:                                                                                    # a cut-copper fascia on the ring's inner edge; no rail: the drop is part of the fight
        if any(cells.get((x + dx, z + dz)) in ("L", "C", "4") for dx, dz in N4):
            R.set(x, 9, z, cu("cut", 1))
    # two broad stairs from the outer floor to the gallery, west and east: they climb the outer band of the floor, under the open roof, and
    # arrive on a small landing that opens onto the gallery's outer edge, so the ring itself is never cut by a stairwell
    for x in (1, 28):
        R.flight(x, 21, "north", 3, 9, width=2)
        for z in (14, 15):                                                                               # the landing, flush with the gallery
            for xx in (x, x + 1):
                R.set(xx, 9, z, cu("cut", 1))
                for k in (1, 2): R.air(xx, 9 + k, z)
        for z in (14, 15):                                                                               # a pair of posts under the landing
            for xx in (x, x + 1):
                for y in range(4, 9): R.set(xx, y, z, cu("block", 2)) if R.is_air(xx, y, z) else None
    # two 3-wide bridges from the gallery to the engine's shoulder (west and east)
    for z in (14, 15, 16):
        for x in range(6, 12): R.set(x, 9, z, GRATE); [R.air(x, 9 + k, z) for k in (1, 2)]
        for x in range(19, 25): R.set(x, 9, z, GRATE); [R.air(x, 9 + k, z) for k in (1, 2)]
    for (x, z) in ((9, 14), (9, 16), (21, 14), (21, 16)):
        for y in range(10, 15): R.set(x, y, z, "chain", axis="y") if R.is_air(x, y, z) else None
    # the outer floor: a few clustered posts for cover, the hall's machines kept to a working set
    for (x, z) in ((8, 5), (22, 5), (8, 25), (22, 25)):
        for (dx, dz) in ((0, 0), (1, 0), (0, 1)):
            for y in range(4, 9): R.set(x + dx, y, z + dz, "polished_deepslate" if y != 6 else cu("cut", 1))
        R.set(x + 1, 4, z + 1, "polished_deepslate_wall")
    furnace(R, 4, 4, 9, "east"); furnace(R, 26, 4, 9, "west")
    R.set(20, 4, 5, "anvil", facing="east"); R.set(10, 4, 26, "smithing_table")
    for (x, z) in ((9, 5), (21, 5)): R.set(x, 4, z, "barrel", facing="up")
    pile(R, 9, 4, 25, 3); pile(R, 21, 4, 25, 2, "gold_ingot_pile")
    pile(R, 10, 5, 5, 2); pile(R, 20, 4, 25, 2)
    # the dais: deepslate tile with a copper ray to each causeway
    for (x, z), ch in cells.items():
        if ch == "4" and R.get(x, 4, z).endswith(("andesite", "smooth_stone")):
            R.mix(x, 4, z, TILE) if (abs(x - 15) > 2 and abs(z - 15) > 2) else R.set(x, 4, z, cu("cut", 0))
    for (x, z) in ((11, 11), (19, 11), (11, 19), (19, 19)):                                                   # machine housings on the dais' corners (cover)
        R.set(x, 5, z, cu("block", 1)); R.set(x, 6, z, "lightning_rod", facing="up"); R.set(x + (1 if x < 15 else -1), 5, z, cu("slab", 1), type="bottom")
    for (x, z) in ((12, 10), (18, 10)): R.set(x, 5, z, "lava_cauldron")                             # crucibles at the dais' shoulders
    pile(R, 12, 5, 20, 3); pile(R, 18, 5, 20, 2, "gold_ingot_pile")
    for (x, z) in ((10, 10), (20, 10), (10, 20), (20, 20)): hang(R, x, 16, z, 4)
    R.door("south", 15, 3, main=True)
    return finish(R, [(15, 5, 11, "brute"), (8, 4, 4, "melee"), (22, 4, 26, "melee"), (5, 10, 8, "ranged"), (25, 10, 22, "ranged"),
                      (15, 10, 15, "flyer"), (11, 5, 15, "skirmisher")])


def rack(R, x, z, y, v_mix=0):
    """One bay of a pattern rack: a copper-slab shelf on a dark-oak post, an ingot pile or a pot on it, another shelf over."""
    R.set(x, y, z, cu("slab", 1 + (x + z + v_mix) % 2), type="top")
    if (x + z + v_mix) % 3 == 0: R.set(x, y + 1, z, "decorated_pot", facing="south")
    else: pile(R, x, y + 1, z, 1 + (x * 3 + z + v_mix) % 3, "iron_ingot_pile" if (x + z) % 2 else "gold_ingot_pile")
    R.set(x, y + 2, z, cu("slab", 2), type="top")


def pattern_store(v=0):
    """The Pattern Store (combat): where the casting patterns were kept. Aisles of racks (copper shelves of ingots, pots and patterns on dark
    oak posts) fill the floor and make a maze of cover; a loft along the north wall, reached by a stair at its east end and a ladder at its
    west, looks down over the racks. Doors: west and south on the floor, east on the loft. Variant b: the racks run across the room."""
    W, Ht, D = 15, 9, 13
    rows = ["#" * 15] + ["#" + "4" * 13 + "#"] * 3 + ["#" + "1" * 13 + "#"] * 8 + ["#" * 15]
    R, cells = works(W, Ht, D, 512, v, rows, lambda x, z, h: {1: 6, 4: 3}[h])
    skin(R, cells)
    frame(R, cells, step=3, off=1, bands=(1,), age=lambda x, z: 1, lamp=2)
    R.flight(13, 6, "north", 1, 4); R.ladder(1, 4, 1, 4, "south")
    risers(R, cells, off=1, band=1, rail_y=True)
    if v == 0: lines = [((x, z), "y") for x in (4, 7, 10) for z in range(6, 11) if z != 8]
    else: lines = [((x, z), "x") for z in (6, 9) for x in range(3, 12) if x not in (6, 9)]
    for (x, z), ax in lines:
        rack(R, x, z, 2, v)
        R.set(x, 2, z, "dark_oak_fence") if (x + z) % 2 else R.set(x, 2, z, "barrel", facing="up")
    for (x, z), ax in lines[::3]: R.set(x, 5, z, "dark_oak_fence")
    # the loft: a clerk's desk, ledgers (lecterns), barrels, the pattern chests
    for x in (3, 4): R.set(x, 5, 1, cu("slab", 1), type="top")
    R.set(3, 6, 1, "lantern"); R.set(5, 5, 1, "lectern", facing="south"); R.chest(8, 5, 1, "south"); R.chest(9, 5, 1, "south")
    for x in (11, 12): R.set(x, 5, 1, "barrel", facing="up")
    R.set(11, 6, 1, "barrel", facing="up"); R.set(7, 5, 2, "dark_oak_stairs", facing="north")
    # the floor: a worn runner from the south door, crates by the west door, a pattern bench
    for z in range(4, 12): R.mix(7, 1, z, TILE) if R.get(7, 1, z).endswith(("andesite", "smooth_stone")) else None
    R.set(2, 2, 10, "barrel", facing="up"); R.set(2, 3, 10, "barrel", facing="up"); R.set(2, 2, 11, "barrel", facing="up")
    R.set(12, 2, 11, "smithing_table"); R.set(11, 2, 11, cu("block", 0)); R.set(12, 2, 10, "grindstone", face="floor", facing="west")
    hang(R, 4, 7, 8, 1); hang(R, 10, 7, 8, 1)
    R.door("west", 8, 1); R.door("south", 7, 1); R.door("east", 2, 4)
    return finish(R, [(3, 5, 2, "ranged"), (9, 5, 3, "ranged"), (5, 2, 8, "melee"), (9, 2, 10, "skirmisher")])


def pipe_gallery(v=0):
    """The Pipe Gallery (combat): a hall the works' pipes cross. A bundle of three pipe runs crosses the hall on posts with a grate catwalk on
    top of it, climbed by a ladder at the west and joined by a grate bridge to the raised walk along the north wall; a drain trench runs
    under it all. Valves, gauges and crates are the floor's cover. Doors: west (floor), north (raised walk), east (catwalk). Variant b:
    a burst pipe floods the trench and the floor round it; crates stacked another way."""
    W, Ht, D = 21, 10, 15
    rows = ["#" * 21] + ["#" + "3" * 19 + "#"] * 3 + ["#" + "1" * 19 + "#"] * 4 + ["#" + "1" + "0" * 17 + "1" + "#"] + ["#" + "1" * 19 + "#"] * 5 + ["#" * 21]
    R, cells = works(W, Ht, D, 513, v, rows, lambda x, z, h: {0: 8, 1: 7, 3: 5}[h])
    skin(R, cells)
    frame(R, cells, step=4, off=2, bands=(1, 4), age=lambda x, z: 2, lamp=3)
    for x in range(2, 19): R.set(x, 0, 8, "water"); R.set(x, 1, 8, GRATE)
    # the bundle: three runs at z10-12, y3, on posts; the catwalk on top at y5
    for z in (10, 11, 12): pipe(R, [(1, 3, z), (19, 3, z)], age=1 + (z == 11))
    for x in (4, 9, 14):
        for z in (10, 12): R.set(x, 2, z, "polished_deepslate_wall")
        R.set(x, 3, 11, cu("cut", 1))
    for x in range(2, 20):
        R.set(x, 5, 11, GRATE)
        for k in (1, 2): R.air(x, 5 + k, 11)
        R.set(x, 4, 11, "polished_deepslate_stairs", facing="north", half="top") if x % 5 == 0 else None
    for x in range(2, 20):
        if x != 10: R.set(x, 6, 12, "iron_bars"); R.set(x, 6, 10, "iron_bars")
    R.ladder(1, 11, 1, 5, "east")
    for z in range(4, 11): R.set(10, 4, z, GRATE); R.air(10, 5, z); R.air(10, 6, z)
    for z in range(4, 10): R.set(9, 5, z, "iron_bars"); R.set(11, 5, z, "iron_bars")
    R.flight(16, 5, "north", 1, 3)
    risers(R, cells, off=2, band=1, rail_y=True)
    # valves and gauges on the floor and walk; crates
    if v == 0:
        for (x, z) in ((5, 5), (14, 6), (3, 13), (17, 13)): R.set(x, 2, z, "barrel", facing="up")
        R.set(5, 3, 5, "barrel", facing="up"); R.set(6, 2, 5, "barrel", facing="up")
        for (x, z) in ((7, 13), (13, 13)): R.set(x, 2, z, cu("block", 2)); R.set(x, 3, z, "lightning_rod", facing="up")
    else:
        for x in range(2, 19): R.set(x, 1, 8, "water") if x % 3 else None
        for (x, z) in ((7, 7), (8, 9), (12, 9)): R.set(x, 1, z, "water")
        R.set(8, 3, 11, "air"); R.set(8, 2, 11, "water_cauldron", level="3"); R.set(8, 3, 12, cu("block", 3))
        for (x, z) in ((3, 5), (4, 5), (3, 6), (15, 13), (16, 13)): R.set(x, 2, z, "barrel", facing="up")
        R.set(3, 3, 5, "barrel", facing="up")
    for (x, z) in ((4, 2), (12, 2), (17, 2)): R.set(x, 4, z, "grindstone", face="floor", facing="south")
    for (x, z) in ((7, 1), (8, 1)): R.set(x, 4, z, "barrel", facing="up")
    pipe(R, [(3, 4, 1), (3, 8, 1)], age=2); pipe(R, [(15, 4, 1), (15, 8, 1), (19, 8, 1)], age=2)
    hang(R, 6, 8, 7, 1); hang(R, 14, 8, 7, 1)
    R.door("west", 6, 1); R.door("north", 6, 3); R.door("east", 11, 5)
    return finish(R, [(5, 2, 9, "melee"), (15, 2, 7, "melee"), (12, 6, 11, "ranged"), (13, 4, 2, "ranged"), (3, 2, 12, "skirmisher")])


def smelter_row(v=0):
    """The Smelter Row (combat): the blast furnaces in their bays on a raised platform along the north wall, the main floor below with the
    ore carts, and a sunken ore pit in the south-east corner under the overhead crane. Doors: west and south on the floor, east on the
    platform. Variant b: the crane has fallen into the pit, the furnaces are cold, and an ore heap blocks the west of the floor."""
    W, Ht, D = 23, 10, 19
    rows = ["#" * 23] + ["#" + "3" * 21 + "#"] * 4 + ["#" + "1" * 21 + "#"] * 7 + ["#" + "1" * 13 + "0" * 8 + "#"] * 5 + ["#" + "1" * 21 + "#", "#" * 23]
    R, cells = works(W, Ht, D, 514, v, rows, lambda x, z, h: {0: 8, 1: 7, 3: 5}[h])
    skin(R, cells)
    frame(R, cells, step=4, off=1, bands=(1,), age=lambda x, z: 0 if z < 6 else 1, lamp=3)
    for x in (6, 16): R.flight(x, 6, "north", 1, 3)
    risers(R, cells, off=1, band=0, rail_y=True)
    # the bays: a blast furnace in each against the back wall, a pipe up, half-walls between bays
    for x in (3, 7, 11, 15, 19):
        furnace(R, x, 4, 1, "south", lit=(v == 0)); pipe(R, [(x, 5, 1), (x, 8, 1)], age=0)
        R.set(x - 1, 4, 1, "coal_block") if x % 2 else R.set(x + 1, 4, 1, "coal_block")
        R.set(x, 4, 3, cu("stairs", 0), facing="south")
    for x in (5, 9, 13, 17):
        for z in (1, 2): R.set(x, 4, z, "polished_deepslate_wall"); R.set(x, 5, z, "polished_deepslate_wall")
    R.set(21, 4, 4, "barrel", facing="up"); R.set(1, 4, 4, "anvil", facing="south")
    # the crane: a beam across over the pit, a trolley and a hook
    for x in range(1, 22): R.set(x, 8, 14, "polished_deepslate")
    if v == 0:
        R.set(17, 7, 14, cu("block", 1))
        for y in (5, 6): R.set(17, y, 14, "chain", axis="y")
        R.set(17, 4, 14, cu("block", 2)); R.set(17, 3, 14, "hopper", facing="down")
    else:
        for (x, z) in ((16, 14), (17, 14), (17, 15)): R.set(x, 1, z, cu("block", 2))
        R.set(18, 1, 13, "chain", axis="x"); R.set(19, 1, 13, "chain", axis="x"); R.set(16, 2, 14, cu("slab", 2), type="bottom")
        for (x, z) in ((2, 9), (3, 9), (2, 10), (3, 8)): R.set(x, 2, z, "raw_copper_block" if (x + z) % 2 else "copper_ore")
        R.set(2, 3, 9, "raw_copper_block")
    # the floor: rails from the pit to the west door, ore carts (blocks of ore), crates, a weighbridge of copper
    for x in range(2, 14): R.set(x, 2, 12, "rail", shape="east_west")
    for (x, z) in ((5, 12), (9, 12)): R.set(x, 2, z, "raw_copper_block")
    for x in range(9, 12):
        for z in (8, 9): R.set(x, 1, z, cu("cut", 1))
    for (x, z) in ((3, 16), (4, 16), (3, 15), (11, 16)): R.set(x, 2, z, "barrel", facing="up")
    R.set(3, 3, 16, "barrel", facing="up"); R.set(20, 2, 7, cu("block", 1)); R.set(20, 3, 7, "lightning_rod", facing="up")
    for (x, z) in ((15, 13), (19, 16), (20, 13)): R.set(x, 1, z, "copper_ore")
    for x in (8, 14):                                                                                    # the crane's posts, ingot pallets round their feet
        for y in range(2, 8): R.set(x, y, 14, "polished_deepslate" if y % 3 else cu("cut", 1))
        R.set(x, 2, 13, cu("slab", 1), type="bottom"); pile(R, x + 1, 2, 13, 3); R.set(x - 1, 2, 14, "barrel", facing="up")
    for (x, z) in ((5, 8), (6, 8), (5, 7)): R.set(x, 2, z, cu("block", 2) if (x + z) % 2 else "barrel", **({} if (x + z) % 2 else {"facing": "up"}))
    R.set(5, 3, 8, cu("slab", 2), type="bottom")
    for x in (15, 16, 17): R.set(x, 2, 8, cu("slab", 0), type="top"); pile(R, x, 3, 8, 1 + x % 3, "gold_ingot_pile")
    R.set(15, 2, 9, "smithing_table"); R.set(17, 2, 9, "anvil", facing="east")
    hang(R, 6, 8, 8, 2); hang(R, 12, 8, 9, 2)
    R.door("west", 9, 1); R.door("south", 5, 1); R.door("east", 2, 3)
    return finish(R, [(4, 2, 9, "melee"), (12, 2, 7, "melee"), (18, 1, 15, "brute"), (9, 4, 3, "ranged"), (17, 4, 2, "ranged")])


def cistern(v=0):
    """The Cistern (combat): the works' cooling cistern gone to verdigris. A pool in the middle with the pump on an island, grate gangways to
    it from both sides; a walk round the pool, and a gallery three up along the north and west walls. Doors: south (the walk), north and
    west (the gallery). Variant b: the pool has drained to puddles, so its floor is fought on too; a run of the gallery has fallen."""
    W, Ht, D = 17, 11, 17
    pool = "#55" + "22" + "0" * 7 + "2" * 4 + "#"
    isl = "#55" + "22" + "00" + "222" + "00" + "2" * 4 + "#"
    rows = ["#" * 17, "#" + "5" * 15 + "#", "#" + "5" * 15 + "#", "#55" + "2" * 13 + "#", "#55" + "2" * 13 + "#",
            pool, pool, isl, isl, isl, pool, pool, "#55" + "2" * 13 + "#", "#55" + "2" * 13 + "#", "#55" + "2" * 13 + "#", "#55" + "2" * 13 + "#", "#" * 17]
    R, cells = works(W, Ht, D, 515, v, rows, lambda x, z, h: {0: 9, 2: 7, 5: 4}[h])
    skin(R, cells)
    frame(R, cells, step=3, off=1, bands=(1, 3), age=lambda x, z: 3, lamp=3)
    R.flight(14, 5, "north", 2, 5, width=2)
    risers(R, cells, off=1, band=3)
    for (x, z), ch in cells.items():
        if ch == "0":
            if v == 0 or (x + z) % 3 == 0: R.set(x, 1, z, "water")
            R.set(x, 0, z, cu("block", 3) if (x + z) % 2 else "prismarine_bricks")
        if ch == "2" and R.get(x, 2, z).endswith(("andesite", "smooth_stone")): R.set(x, 2, z, cu("cut", 3) if (x * 3 + z) % 4 == 0 else "polished_andesite")
    for (x, z) in ((5, 8), (6, 8), (10, 8), (11, 8)): R.set(x, 2, z, GRATE)
    if v == 1:
        for (x, z) in ((5, 11), (11, 5)): stairs(R, x, 1, z, "north" if z == 11 else "south")
    # the pump: a copper housing on the island, a piston rod, pipes up to the roof and away along the ceiling
    R.set(8, 3, 8, cu("block", 3)); R.set(8, 4, 8, "piston", facing="up", extended="false"); pipe(R, [(8, 5, 8), (8, 9, 8), (2, 9, 8)], age=3)
    R.set(7, 3, 8, "lever", face="floor", facing="west"); R.set(9, 3, 7, "water_cauldron", level="3"); R.set(9, 3, 9, cu("slab", 3), type="bottom")
    for (x, z) in ((7, 7), (9, 9)): R.set(x, 3, z, "polished_deepslate_wall")
    # the walk and gallery: pumps' spares, barrels, chains, a broken run of gallery (b)
    R.set(13, 3, 13, cu("block", 3)); R.set(13, 4, 13, "lantern")                                        # a stack of pump spares
    pile(R, 14, 3, 13, 2); R.set(13, 3, 14, "decorated_pot", facing="south")
    R.set(4, 3, 14, "grindstone", face="floor", facing="north"); R.set(3, 3, 13, cu("block", 3))
    for (x, z) in ((4, 1), (10, 1), (13, 2)): R.set(x, 6, z, "barrel", facing="up") if x != 10 else R.set(x, 6, z, "water_cauldron", level="2")
    R.set(1, 6, 9, "anvil", facing="north"); R.chest(2, 6, 12, "east")
    if v == 1:
        for x in range(6, 9):
            for z in (1, 2): R.air(x, 5, z)
            R.set(x, 2, 3, "cobbled_deepslate") if x != 7 else R.set(x, 2, 3, cu("slab", 3), type="bottom")
    for (x, z) in ((5, 5), (11, 11)): hang(R, x, 9, z, 3)
    R.door("south", 8, 2); R.door("north", 12, 5); R.door("west", 12, 5)
    return finish(R, [(4, 3, 7, "melee"), (13, 3, 9, "melee"), (8, 3, 9, "brute"), (6, 6, 2, "ranged"), (2, 6, 6, "ranged")])


def strongroom(v=0):
    """The Strongroom (treasure): the ingot vault. A low room behind a vault door, a dais at the back with the ingot racks and the chests,
    lamps in copper niches. Doors: west (the floor) and north (the dais)."""
    W, Ht, D = 11, 8, 11
    rows = ["#" * 11] + ["#" + "2" * 9 + "#"] * 3 + ["#" + "1" * 9 + "#"] * 6 + ["#" * 11]
    R, cells = works(W, Ht, D, 516, v, rows, lambda x, z, h: 4)
    skin(R, cells)
    frame(R, cells, step=2, off=1, bands=(1, 3), age=lambda x, z: 0, lamp=None)
    risers(R, cells, step=2, off=1, band=0)
    for x in (3, 7): stairs(R, x, 2, 4, "south", cu("stairs", 0))
    for x in (1, 9):
        for z in (1, 2, 3):
            R.set(x, 3, z, cu("slab", 0), type="top"); pile(R, x, 4, z, 1 + z, "gold_ingot_pile" if (x + z) % 2 else "iron_ingot_pile")
    R.chest(4, 3, 1, "south"); R.chest(6, 3, 1, "south"); R.set(5, 3, 1, cu("block", 0)); R.set(5, 4, 1, "lantern")
    R.set(5, 3, 2, "gold_block") if v else R.set(5, 3, 2, cu("slab", 0), type="bottom")
    sliding_door(R, 10, 2, 5, "west")
    for (x, z) in ((8, 8), (8, 9), (2, 9)): R.set(x, 2, z, "barrel", facing="up")
    R.set(8, 3, 9, "barrel", facing="up"); pile(R, 4, 2, 9, 3); pile(R, 6, 2, 9, 2, "gold_ingot_pile")
    for (x, z) in ((3, 6), (7, 6)): R.set(x, 2, z, "polished_deepslate_wall"); R.set(x, 3, z, "lantern")
    R.door("west", 7, 1); R.door("north", 5, 2)
    return finish(R)


def duct(v=0):
    """The Duct (passage): a straight service corridor, pipes along both walls, a grate floor over the drain."""
    W, Ht, D = 7, 8, 13
    R, cells = works(W, Ht, D, 517, v, ["#" * 7] + ["#" + "1" * 5 + "#"] * 11 + ["#" * 7], lambda x, z, h: 4)
    skin(R, cells)
    frame(R, cells, step=3, off=1, bands=(1,), age=lambda x, z: 2, lamp=3)
    for z in range(1, 12):
        R.set(3, 1, z, GRATE); R.set(3, 0, z, "water")
    pipe(R, [(1, 4, 1), (1, 4, 11)], age=2); pipe(R, [(5, 2, 1), (5, 2, 11)], age=1)
    for z in (4, 8): R.set(5, 3, z, cu("cut", 1)); R.set(1, 3, z, "polished_deepslate_wall")
    R.set(4, 2, 6, "barrel", facing="up"); hang(R, 3, 5, 6, 1)
    R.door("north", 3, 1); R.door("south", 3, 1)
    return finish(R)


def ramp(v=0):
    """The Ramp (passage): a stair corridor climbing four, a pipe running up beside it, a landing at each end."""
    W, Ht, D = 7, 11, 13
    rows = ["#" * 7] + ["#" + "1" * 5 + "#"] * 7 + ["#" + "5" * 5 + "#"] * 4 + ["#" * 7]
    R, cells = works(W, Ht, D, 518, v, rows, lambda x, z, h: {1: 8, 5: 4}[h])
    skin(R, cells)
    frame(R, cells, step=3, off=1, bands=(1,), age=lambda x, z: 1, lamp=3)
    R.flight(2, 4, "south", 1, 5, width=3)
    for (z, y) in ((4, 2), (5, 3), (6, 4), (7, 5)): R.set(1, y + 1, z, "lightning_rod", facing="south"); R.set(5, y + 1, z, "lightning_rod", facing="south")
    R.set(1, 6, 8, cu("cut", 1)); R.set(5, 6, 8, cu("cut", 1)); R.set(1, 2, 3, cu("cut", 1)); R.set(5, 2, 3, cu("cut", 1))
    hang(R, 3, 9, 6, 1); R.set(4, 6, 11, "barrel", facing="up")
    R.door("north", 3, 1); R.door("south", 3, 5)
    return finish(R)


def junction(v=0):
    """The Junction (passage): where three ducts meet round a copper pipe junction set in a pillar."""
    W, Ht, D = 9, 8, 9
    rows = ["#" * 9, "##" + "1" * 5 + "##"] + ["#" + "1" * 7 + "#"] * 5 + ["##" + "1" * 5 + "##", "#" * 9]
    R, cells = works(W, Ht, D, 519, v, rows, lambda x, z, h: 4)
    skin(R, cells)
    frame(R, cells, step=2, off=0, bands=(1,), age=lambda x, z: 2, lamp=3)
    for y in range(2, 6): R.set(4, y, 4, cu("block", 2) if y % 2 else cu("cut", 2))
    pipe(R, [(4, 5, 4), (4, 5, 1)], age=2); pipe(R, [(4, 4, 4), (1, 4, 4)], age=2); pipe(R, [(4, 3, 4), (7, 3, 4)], age=2)
    for (x, z) in ((2, 6), (6, 6)): R.set(x, 2, z, "barrel", facing="up")
    R.door("north", 4, 1); R.door("east", 4, 1); R.door("west", 4, 1)
    return finish(R)


ROOMS = {
    "gatehouse": (gatehouse, 1, dict(show=("quiet",), max_open=0.2)),
    "pattern_store": (pattern_store, 2, dict()),
    "pipe_gallery": (pipe_gallery, 2, dict()),
    "smelter_row": (smelter_row, 2, dict()),
    "cistern": (cistern, 2, dict()),
    "strongroom": (strongroom, 1, dict(show=("quiet",))),
    "duct": (duct, 1, dict(show=("quiet", "flat"), max_open=1.0)),
    "ramp": (ramp, 1, dict(show=("quiet", "flat"), max_open=1.0)),
    "junction": (junction, 1, dict(show=("quiet", "flat"), max_open=1.0)),
    "boiler_stack": (boiler_stack, 2, dict(max_open=0.2)),
    "lift_shaft": (lift_shaft, 2, dict(max_open=0.3)),
    "heart_engine": (heart_engine, 1, dict(max_open=0.25)),
    "assay_line": (assay_line, 2, dict()),
    "press_floor": (press_floor, 2, dict()),
    "quench_floor": (quench_floor, 2, dict(max_open=0.3)),
    "hammer_floor": (hammer_floor, 2, dict()),
    "slag_run": (slag_run, 2, dict()),
    "winding_pit": (winding_pit, 2, dict()),
    "crucible": (crucible, 1, dict(max_open=0.2)),
}


if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="*")
    o = a.parse_args()
    for name in (o.rooms or ROOMS):
        fn, n, chk = ROOMS[name]
        build(FOLDER, name, fn, variants=n, **chk)
