"""The memory delve's Magnetic Caves room set (Alex's Caves' Magnetic Caves): galena caverns warped by magnetism, galena spires hanging and
standing, rock lifted off the floor by the field, and the ruins of a pre-war magnet works built into them in the manner of Alex's Caves' own
magnetic ruins: galena-pillar posts and scrap-metal plate walls on metal-scaffolding legs, iron-bar balconies, scarlet and azure bands and
magnets (the two poles colour every room: scarlet on one side, azure on the other), neodymium pylons, tesla bulbs, levitation-rail bridges,
drifts of metal swarf, scrap and rusted barrels. Brighter than the Toxic Caves: the light is the energized galena's, the magnetic lights' and
the bulbs'.

    python tools/make_magnetic_rooms.py [room ...] [--draft DIR]      (from GroidWorld/)

Every room is drawn by hand, as tools/make_toxic_rooms.py draws its caves: its floor as a map of heights, its head room over that floor, then
each ruin, pylon, bridge, trap, prop and light placed where it goes. No neighbouring floors more than a block apart in a map. Variants (_b) keep
the shell and doorways and are re-dressed by hand in `if v == 1:` blocks. Writes
src/main/resources/data/groidcinematics/structures/magnetic/delve/<room>.nbt (or to --draft for a look).

What Alex's Caves' magnetic ruins taught (magnetic_ruins_0..9): small gantries of metal scaffolding round a galena/scrap plinth with an ore or
neodymium cluster caged in iron bars (0-2); a magnet on an activator in a bar cage over a sunken azure slab (3); towers of scrap plate on
scaffold legs with 2-high galena-pillar posts at the corners, a red band and bar balconies (5); a galena workshop with a blue band, packed
galena floor, bar railings round a roof terrace (6); the horseshoe-magnet house, one half scarlet and one azure with neodymium pillars laid
in the walls and white/pink/light-blue pole stripes at the seam (7); a long blue-banded shed on scaffold legs wired to two magnets (8); and a
foundry: a lava crucible inside four 2x2 galena-pillar columns 14 high, an X of scaffolding over it with a scarlet magnet hanging over the
lava, a red-and-galena ring beam on top (9).
"""
import argparse, math, os, sys

from delve_kit import Room, Palette, check, auto_markers

FOLDER = "magnetic/delve"
X = "alexscaves:"
GAL = X + "galena"
LM = "legendary_monsters:"
MAG = Palette(
    wall=[(GAL, 60), (X + "packed_galena", 3), (X + "galena_iron_ore", 1)], floor=[(GAL, 1)], trim=X + "galena_bricks",
    pillar=(X + "galena_pillar", {"axis": "y", "shape": "3"}), stairs=X + "galena_stairs", slab=X + "galena_slab", rail="iron_bars",
    bars="iron_bars", grate=X + "scrap_metal_plate", deck=X + "scrap_metal_plate", lamp=X + "energized_galena_neutral", hanging="lantern",
    chain="chain", door=dict(pillar=(X + "galena_pillar", {"axis": "y", "shape": "3"}), lintel=X + "galena_bricks", final=GAL, pool="magnetic/delve"),
    markers={"melee": "white_concrete", "ranged": "light_gray_concrete", "skirmisher": "gray_concrete", "brute": "black_concrete",
             "flyer": "yellow_concrete", "support": "cyan_concrete"})
BRICK = [(X + "galena_bricks", 6), (GAL, 2), (X + "packed_galena", 1)]          # the works' masonry, weathered
SCRAP = [(X + "scrap_metal", 3), (X + "scrap_metal_plate", 4), (X + "rusty_scrap_metal", 2), (X + "rusty_scrap_metal_plate", 1)]
PLATE = [(X + "scrap_metal_plate", 5), (X + "rusty_scrap_metal_plate", 2), (X + "scrap_metal", 1)]
POLE = {"scarlet": ("red_concrete", X + "energized_galena_scarlet", X + "scarlet_neodymium_pillar", X + "scarlet_neodymium_node", X + "scarlet_magnet",
                    X + "block_of_scarlet_neodymium"),
        "azure": ("blue_concrete", X + "energized_galena_azure", X + "azure_neodymium_pillar", X + "azure_neodymium_node", X + "azure_magnet",
                  X + "block_of_azure_neodymium")}
FACE = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}
OPPF = {"north": "south", "south": "north", "west": "east", "east": "west"}


# ---- drawing a cave (as make_toxic_rooms.py draws them) -----------------------------------------
def drawn(rows, width):
    """A drawn map: one string per z row, one char per x. Digits are floor heights (the top block's y); '#' is rock; letters what the room's
    own legend says."""
    for z, r in enumerate(rows):
        if len(r) != width: raise SystemExit(f"map row {z} is {len(r)} wide, not {width}: {r!r}")
    return {(x, z): c for z, r in enumerate(rows) for x, c in enumerate(r)}


def step_check(cells, floor_of):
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
    for (x, z), c in cells.items():
        h = floor_of(c)
        if h is None: continue
        for y in range(h + 1, min(R.sy - 1, h + 1 + head(x, z, c))): R.air(x, y, z)


def headroom(cells, floor_of, base, bonus=lambda x, z: 0):
    """Head room over a drawn floor: {base}, a block less against the rock, now and then a block more."""
    def head(x, z, c):
        rock = sum(1 for dx in (-1, 0, 1) for dz in (-1, 0, 1) if floor_of(cells.get((x + dx, z + dz), "#")) is None)
        return max(3, base - (1 if rock >= 3 else 0) - (1 if rock >= 5 else 0) + (1 if (x * 7 + z * 3) % 11 == 0 else 0) + bonus(x, z))
    return head


def ceiling(R, x, z, below=None):
    """The lowest rock over the air at (x, z) (under {below})."""
    ys = [y for y in range(R.sy - 1) if R.is_air(x, y, z) and (below is None or y < below)]
    return max(ys) + 1 if ys else None


def floor_y(R, x, z, top=None):
    """The highest floor at (x, z) with room for a player over it (under {top})."""
    for y in range((top or R.sy) - 3, -1, -1):
        if not R.is_air(x, y, z) and R.is_air(x, y + 1, z) and R.is_air(x, y + 2, z): return y
    return None


def soften(R, cells, floor_of, chance=0.8):
    """A galena slab on the lower cell where a floor rises a block, so a slope reads as a slope."""
    for (x, z), c in cells.items():
        h = floor_of(c)
        if h is None: continue
        up = any((n := cells.get((x + dx, z + dz))) and floor_of(n) == h + 1 for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        if up and R.is_air(x, h + 1, z) and R.is_air(x, h + 2, z) and ((x * 13 + z * 29) % 100) / 100 < chance: R.set(x, h + 1, z, X + "galena_slab", type="bottom")


def dress_walls(R, cells, floor_of, scarlet=lambda x, z: x < 99, chance=0.35, ore=0.1):
    """Galena outcrops where the floor meets the wall (stairs and slabs against it), ledges under the ceiling (upside-down stairs), and veins of
    energized galena in the wall, scarlet or azure as {scarlet}(x, z) says (the room's two poles), iron ore here and there."""
    for (x, z), c in cells.items():
        h = floor_of(c)
        if h is None: continue
        for f, (dx, dz) in FACE.items():
            if floor_of(cells.get((x + dx, z + dz), "#")) is not None: continue
            k = (x * 31 + z * 17 + len(f) * 7) % 100 / 100
            if k < chance and R.is_air(x, h + 1, z) and R.is_air(x, h + 2, z) and R.is_air(x, h + 3, z):
                if k < chance / 2: R.set(x, h + 1, z, X + "galena_stairs", facing=f, half="bottom")
                else: R.set(x, h + 1, z, X + "galena_slab", type="bottom")
            top = ceiling(R, x, z)
            if top and 0.4 < k < 0.4 + chance and R.is_air(x, top - 1, z) and top - 1 > h + 3:
                R.set(x, top - 1, z, X + "galena_stairs", facing=f, half="top")
            wy = h + 2 + int(k * 3)
            if R.inside(x + dx, wy, z + dz) and R.get(x + dx, wy, z + dz) == GAL:
                if k > 0.8: R.set(x + dx, wy, z + dz, POLE["scarlet" if scarlet(x, z) else "azure"][1])
                elif k > 0.8 - ore: R.set(x + dx, wy, z + dz, X + "galena_iron_ore")


def wear(R, cells, floor_of, dust=(), poles=(), rad=3):
    """A worn cave floor: packed galena in patches, metal swarf blown into drifts round {dust} [(x, z)], energized galena breaking through
    round {poles} [(x, z, pole)]."""
    for (x, z), c in cells.items():
        h = floor_of(c)
        if h is None or R.get(x, h, z) != GAL: continue
        k = (x * 37 + z * 11 + (x * z) % 7) % 23
        d = min([math.hypot(x - a, z - b) for a, b in dust] or [99])
        e = min([(math.hypot(x - a, z - b), p) for a, b, p in poles] or [(99, None)])
        if d < rad and k < 9 - 2 * d: R.set(x, h, z, X + "metal_swarf")
        elif e[0] < 2.2 and k < 8: R.set(x, h, z, POLE[e[1]][1])
        elif k in (3, 17) or (k == 5 and x % 2): R.set(x, h, z, X + "packed_galena")


def spire(R, x, y, z, n):
    """A galena spire {n} high standing on the floor whose top block is y-1 (thick at its foot, a point at its tip)."""
    for k, s in enumerate([0, 1, 2, 3][4 - n:]): R.set(x, y + k, z, X + "galena_spire", shape=s, down="false")


def drip(R, x, z, n, below=None):
    """A galena spire {n} long hanging from the ceiling over (x, z)."""
    c = ceiling(R, x, z, below)
    if c is None: return
    for k, s in enumerate([0, 1, 2, 3][4 - n:]): R.set(x, c - 1 - k, z, X + "galena_spire", shape=s, down="true")


def column(R, x, z, y0, y1, w=1):
    """A galena-pillar post (Alex's Caves' corner posts), {w} square, its foot at y0 and its head at y1."""
    for dx in range(w):
        for dz in range(w):
            for y in range(y0, y1 + 1):
                R.set(x + dx, y, z + dz, X + "galena_pillar", axis="y", shape=0 if y0 == y1 else 1 if y == y0 else 2 if y == y1 else 3)


def beam(R, x0, y, z0, x1, z1):
    """A galena-pillar beam laid along x or z."""
    ax = "x" if z0 == z1 else "z"
    a0, a1 = (x0, x1) if ax == "x" else (z0, z1)
    for a in range(min(a0, a1), max(a0, a1) + 1):
        x, z = (a, z0) if ax == "x" else (x0, a)
        R.set(x, y, z, X + "galena_pillar", axis=ax, shape=1 if a == min(a0, a1) else 2 if a == max(a0, a1) else 3)


def pylon(R, x, z, y0, h, pole, node=True):
    """A neodymium pylon of {pole} from floor y0: a pillar {h} high on a block of neodymium, a node on its head."""
    p = POLE[pole]
    R.set(x, y0 + 1, z, p[5])
    for k in range(h): R.set(x, y0 + 2 + k, z, p[2], facing="up", top="true" if k == h - 1 else "false")
    if node: R.set(x, y0 + 2 + h, z, p[3], facing="up")


def scaffold(R, x, z, y0, y1):
    """Metal scaffolding from y0 to y1 (climbable)."""
    for y in range(y0, y1 + 1): R.set(x, y, z, X + "metal_scaffolding", bottom="false")


def rebar(R, x, z, y0, n):
    for k in range(n): R.set(x, y0 + k, z, X + "metal_rebar")


def deck(R, cells_xz, y, mix=PLATE, clear=2):
    """A floor of plate at y over [(x, z), ...], cleared {clear} above."""
    for (x, z) in cells_xz:
        R.mix(x, y, z, mix)
        for k in range(1, clear + 1): R.air(x, y + k, z)


def rail_bridge(R, cells_xz, y, shape, sides=(), posts=()):
    """A levitation-rail bridge: a deck of galena slab-and-plate at y over [(x, z), ...], the magnetic levitation rail laid along it ({shape}:
    east_west or north_south), iron-bar parapets on {sides} cells, scarlet/azure nodes under its posts."""
    for (x, z) in cells_xz:
        R.set(x, y, z, X + "scrap_metal_plate")
        R.set(x, y + 1, z, X + "magnetic_levitation_rail", shape=shape)
        R.air(x, y + 2, z); R.air(x, y + 3, z)
    for (x, z) in sides:
        R.set(x, y, z, X + "galena_slab", type="top") if R.is_air(x, y, z) else None
        R.set(x, y + 1, z, "iron_bars")
    for (x, z, pole) in posts: R.set(x, y - 1, z, POLE[pole][3], facing="down")


def island(R, top, y, under, pole=None, crust=(GAL, X + "packed_galena")):
    """Rock the field holds off the floor: a slab of galena whose walking top is at y over {top} [(x, z), ...], its underside hanging {under}
    [(x, z, depth), ...] below it in a ragged cone; a neodymium node of {pole} on the floor under it points up at it."""
    for (x, z) in top:
        R.set(x, y, z, crust[(x * 3 + z) % 5 == 0])
        R.air(x, y + 1, z); R.air(x, y + 2, z)
    for (x, z, d) in under:
        for k in range(1, d + 1): R.set(x, y - k, z, GAL if k < d else X + "packed_galena")


def tesla(R, x, y, z, every, phase=0, length=6, hanging=True):
    """A tesla bulb at (x, y, z) that arcs at what is near while its pulse cell (the rock it hangs from, or stands on) is powered."""
    R.set(x, y, z, X + "tesla_bulb", down="true" if hanging else "false")
    cy = y + 1 if hanging else y - 1
    if R.is_air(x, cy, z): R.set(x, cy, z, GAL)
    R.pulse(x, cy, z, every, phase, length)


def spike(R, x, y, z, every, phase=0, length=20, big=False):
    """A Legendary Monsters spike trap set in the floor at y: spikes up while its pulse cell (the block under it) is powered."""
    R.set(x, y, z, LM + ("big_spike_trap_block" if big else "small_spike_trap_block"), powered="false", **({"half": "lower"} if big else {}))
    if R.is_air(x, y - 1, z): R.set(x, y - 1, z, GAL)
    R.pulse(x, y - 1, z, every, phase, length)


def shock(R, x, y, z):
    """EEEAB's stepping shock trap, set in the floor: it shocks what steps on it."""
    R.set(x, y, z, "eeeabsmobs:stepping_shock_trap")


def light(R, x, y, z, facing="up"):
    R.set(x, y, z, X + "magnetic_light", facing=facing)


def swarf(R, x, z, h, y0=None):
    """A drift of metal swarf {h} high at (x, z) on the floor (or from y0)."""
    y0 = (floor_y(R, x, z) + 1) if y0 is None else y0
    for k in range(h): R.set(x, y0 + k, z, X + "metal_swarf")


def barrel(R, x, y, z, rusty=False, facing="up"):
    R.set(x, y, z, X + ("rusty_barrel" if rusty else "metal_barrel"), facing=facing)


def door_pole(R, face, along, y, pole):
    """Colours a doorway's lintel: its middle a block of energized galena of {pole}, its ends banded in the pole's concrete."""
    x, z = {"north": (along, 0), "south": (along, R.sz - 1), "west": (0, along), "east": (R.sx - 1, along)}[face]
    sx, sz = (1, 0) if face in ("north", "south") else (0, 1)
    R.set(x, y + 4, z, POLE[pole][1])
    for s in (-2, 2): R.set(x + sx * s, y + 4, z + sz * s, POLE[pole][0])


# ---- joinery: bars, walls and rebar joined to what they touch ------------------------------------
def joinery(R):
    """Iron bars, galena-brick walls, panes and rebar set as the game would join them (a template keeps the states it is given)."""
    def solid(p):
        n = R.get(*p).split(":")[-1]
        return n not in ("air", "cave_air", "structure_void") and not any(w in n for w in ("rail", "light", "torch", "chain", "lantern", "carpet",
                                                                                            "spire", "button", "lever", "ladder", "scaffolding", "node"))
    for p, (n, props) in list(R.b.items()):
        x, y, z = p
        nb = {f: (x + dx, y, z + dz) for f, (dx, dz) in FACE.items()}
        if n == "minecraft:iron_bars" or n.endswith("glass_pane"):
            R.set(x, y, z, n, **{f: str(solid(q)).lower() for f, q in nb.items()})
        elif n.endswith("_wall") and "wall_" not in n:
            sides = {f: ("low" if solid(q) else "none") for f, q in nb.items()}
            straight = (sides["north"] != "none" and sides["south"] != "none" and sides["east"] == sides["west"] == "none") or \
                       (sides["east"] != "none" and sides["west"] != "none" and sides["north"] == sides["south"] == "none")
            R.set(x, y, z, n, up=str(not straight or R.get(x, y + 1, z).endswith("_wall")).lower(), **sides)
        elif n == X + "metal_rebar":
            cy = R.get(x, y + 1, z) == n or R.get(x, y - 1, z) == n or not (R.get(x + 1, y, z) == n or R.get(x - 1, y, z) == n or R.get(x, y, z + 1) == n or R.get(x, y, z - 1) == n)
            R.set(x, y, z, n, connect_x=str(R.get(x + 1, y, z) == n or R.get(x - 1, y, z) == n).lower(), connect_y=str(cy).lower(),
                  connect_z=str(R.get(x, y, z + 1) == n or R.get(x, y, z - 1) == n).lower())


def outlined(extents, floor):
    """A cave's cells from its outline, row by row as (x from, x to) for each z, its floor a function of (x, z) giving a char."""
    W = max(b for a, b in extents if a <= b) + 2
    return {(x, z): (floor(x, z) if a <= x <= b else "#") for z, (a, b) in enumerate(extents) for x in range(W)}


def oval(W, D, rx, rz, cx=None, cz=None, wob=lambda z: 0):
    """Extents of an oval cave {rx} by {rz} round (cx, cz) in a W x D room, its sides nudged by wob(z)."""
    cx = (W - 1) / 2 if cx is None else cx; cz = (D - 1) / 2 if cz is None else cz
    out = []
    for z in range(D):
        dz = (z - cz) / rz
        if abs(dz) >= 1 or z in (0, D - 1): out.append((99, 0)); continue
        h = rx * math.sqrt(1 - dz * dz)
        out.append((max(1, round(cx - h) + wob(z)), min(W - 2, round(cx + h) - wob(-z))))
    return out


# ==== the rooms =================================================================================
FL = lambda c: None if c == "#" else int(c) if c.isdigit() else None


def swarf_drifts(v=0):
    """The Swarf Drifts: a low galena cave where the works dumped its swarf. Drifts of metal swarf lie heaped across the floor like dunes (cover,
    a block a step), fed by a broken chute that comes down through the roof onto the biggest; a sorting shed of scrap plate on scaffold legs
    stands in the north east with its floor a step up and a bar balcony; a rock shelf in the south west, shored with rebar and plate, looks over
    it. Scarlet veins in the west, azure in the east. Ways out west, east (from the shed's floor) and south."""
    W, H, D = 23, 11, 19
    rows = [
        # 01234567890123456789012
        "#######################",  # 0
        "#########2222##########",  # 1
        "######2222222222333####",  # 2
        "####222222222222333333#",  # 3
        "###22222222222223333333",  # 4
        "##222222222222223333333",  # 5
        "##222222222222222333333",  # 6
        "#2222222222222222233333",  # 7
        "22222222222222222222333",  # 8
        "22222222222222222222###",  # 9
        "#2222222222222222222###",  # 10
        "#3322222222222222222###",  # 11
        "#3332222222222222222###",  # 12
        "#3333222222222222222###",  # 13
        "#3333322222222222222###",  # 14
        "##3333222222222222#####",  # 15
        "####33322222222222#####",  # 16
        "#########2222222#######",  # 17
        "#######################",  # 18
    ]
    cells = drawn(rows, W)
    step_check(cells, FL)
    R = Room(W, H, D, 501, v, MAG); R.shell()
    carve(R, cells, FL, headroom(cells, FL, 5, lambda x, z: 1 if 6 <= x <= 14 and 4 <= z <= 13 else 0))
    soften(R, cells, FL)
    # the drifts: swarf heaped in long dunes, two high at their crests
    dunes = [  # (x, z, h): each placed by hand along its crest line
        (6, 5, 1), (7, 5, 2), (8, 6, 2), (9, 6, 1), (8, 5, 1), (7, 6, 1), (9, 7, 1),                       # the north drift
        (11, 9, 1), (12, 9, 2), (12, 10, 3), (13, 10, 2), (12, 11, 2), (11, 10, 2), (13, 11, 1), (11, 11, 1), (14, 10, 1), (10, 10, 1), (12, 8, 1),  # the big one under the chute
        (5, 10, 1), (5, 11, 1), (6, 11, 1),                                                               # a low one by the west way
        (15, 14, 1), (16, 14, 2), (16, 15, 1), (17, 14, 1), (14, 15, 1)]                                  # the south east one
    for (x, z, h) in dunes: swarf(R, x, z, h, 3)
    for (x, z) in ((7, 4), (10, 8), (14, 11), (12, 12), (17, 13), (4, 10)): R.set(x, 3, z, X + "metal_swarf") if R.is_air(x, 3, z) and R.is_air(x, 4, z) else None
    # the chute: a pipe of scrap down through the roof, broken off over the big drift; a cage of bars round its mouth
    for y in range(6, H - 1): R.set(12, y, 10, X + "scrap_metal") if y > 7 else R.air(12, y, 10)
    R.set(12, 8, 10, X + "metal_scaffolding", bottom="false"); R.set(11, 8, 10, "iron_bars"); R.set(13, 8, 10, "iron_bars")
    for y in range(7, H - 1): R.set(12, y, 9, "iron_bars") if y < 9 else None
    R.set(12, 7, 10, "chain", axis="y")
    # a broken conveyor gantry from the chute toward the shed: plate on scaffold legs (the legs are its ladders), bars on its north edge
    deck(R, [(x, 7) for x in range(10, 16)], 6)
    for x in (10, 13): scaffold(R, x, 8, 3, 6)
    for x in (11, 12, 14, 15): R.set(x, 7, 6, "iron_bars")
    R.set(15, 7, 7, X + "metal_rebar"); R.set(10, 6, 6, X + "scrap_metal")
    for x in range(10, 16): R.set(x, 5, 7, X + "galena_slab", type="top") if x in (11, 14) else None
    # the sorting shed: scrap-plate walls on scaffold legs in the north east, its floor at 4 (a step up from the ledge), a bar balcony west
    x0, x1, z0, z1, fy = 16, 21, 3, 7, 4
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            R.set(x, fy, z, X + "packed_galena" if (x + z) % 4 == 0 else X + "scrap_metal_plate")
            edge = x in (x0, x1) or z in (z0, z1)
            corner = x in (x0, x1) and z in (z0, z1)
            for y in range(fy + 1, fy + 4):
                if corner: R.set(x, y, z, X + "galena_pillar", axis="y", shape=1 if y == fy + 1 else 2 if y == fy + 3 else 3)
                elif edge: R.mix(x, y, z, SCRAP) if y != fy + 2 else R.set(x, y, z, POLE["azure"][0])
                else: R.air(x, y, z)
            R.set(x, fy + 4, z, X + "scrap_metal_plate" if (x, z) not in ((18, 5), (19, 4)) else "air")
    for z in (4, 5, 6):                                                                                 # its open west side: a counter and the way in
        for y in (fy + 1, fy + 2, fy + 3): R.air(x0, y, z)
    R.set(x0, fy + 1, 6, X + "scrap_metal_plate"); R.set(x0, fy + 2, 6, "iron_bars")
    for z in (4, 5): R.set(x0 - 1, fy, z, X + "galena_slab", type="top")                               # a step up into it from the floor
    R.set(x0 - 1, 3, 4, GAL); R.set(x0 - 1, 3, 5, GAL)
    for y in (5, 6): R.air(x1, y, 5); R.air(x1, y, 6)                                                 # the east way out of its back wall
    for (x, z) in ((x0, z0), (x1, z0), (x0, z1)): scaffold(R, x, z, 1, fy - 1) if R.is_air(x, fy - 1, z) else None
    barrel(R, 20, fy + 1, 4); barrel(R, 17, fy + 1, 4, True)
    R.set(18, fy + 1, 6, "smithing_table"); R.set(19, fy + 1, 6, X + "metal_scaffolding", bottom="false")
    R.set(17, fy + 1, 6, "chest", facing="north")
    light(R, 19, fy + 1, 4); R.set(18, fy + 3, 4, "chain", axis="y")
    # the shelf in the south west: rebar shoring and a plate lip, a bar parapet
    for (x, z) in ((5, 14), (6, 15), (4, 12), (5, 13)): R.set(x, 4, z, X + "galena_slab", type="bottom") if R.is_air(x, 4, z) and FL(cells[(x, z)]) == 3 else None
    for (x, z) in ((2, 12), (3, 14)): rebar(R, x, z, 4, 2)
    for (x, z) in ((4, 11), (4, 14)): R.set(x, 4, z, "iron_bars") if R.is_air(x, 4, z) else None
    for (x, z) in ((3, 12), (2, 13)): barrel(R, x, 4, z, rusty=True)
    # carts half buried in the swarf, a toppled magnet, scrap heaps: the rest of the cover
    barrel(R, 9, 3, 12, facing="east"); barrel(R, 8, 3, 12, rusty=True, facing="east"); R.set(8, 4, 12, X + "metal_swarf")
    R.set(15, 3, 9, POLE["azure"][4], facing="west"); R.set(15, 3, 8, X + "scrap_metal")
    R.set(4, 3, 6, X + "scrap_metal"); R.set(5, 3, 6, X + "rusty_scrap_metal"); R.set(4, 4, 6, X + "scrap_metal_plate")
    R.set(10, 3, 15, X + "rusty_scrap_metal"); R.set(11, 3, 16, X + "scrap_metal"); R.set(10, 3, 16, X + "metal_swarf")
    # spires: hanging over the drifts, standing in the corners
    for (x, z, n) in ((5, 8, 2), (9, 4, 3), (15, 11, 2), (7, 14, 2), (18, 9, 1), (3, 9, 1), (14, 4, 2), (10, 13, 1)): drip(R, x, z, n)
    for (x, z, n) in ((2, 7, 2), (13, 2, 2), (19, 12, 1), (8, 16, 2)):
        if R.is_air(x, FL(cells[(x, z)]) + 1, z): spire(R, x, FL(cells[(x, z)]) + 1, z, n)
    # light: magnetic lights in the rock, veins
    for (x, y, z, f) in ((1, 4, 9, "east"), (11, 3, 1, "south"), (20, 4, 8, "up"), (6, 3, 16, "up"), (15, 3, 17, "north")):
        if R.is_air(x, y, z): light(R, x, y, z, f)
    dress_walls(R, cells, FL, scarlet=lambda x, z: x < 11)
    wear(R, cells, FL, dust=((8, 7), (12, 12), (16, 15), (5, 12)), poles=((3, 8, "scarlet"), (19, 8, "azure"), (13, 16, "azure")))
    if v == 1:
        # the second dressing: the north drift dug out into a trench with a plate shield; a tesla bulb rig in the middle
        for (x, z) in ((7, 5), (8, 6), (8, 5)): R.air(x, 4, z)
        for x in range(6, 10): R.set(x, 3, 8, X + "scrap_metal_plate") if R.is_air(x, 3, 8) else None
        rebar(R, 6, 8, 4, 1); rebar(R, 9, 8, 4, 1)
        scaffold(R, 9, 13, 3, 4); R.set(9, 5, 13, X + "tesla_bulb", down="false")
    R.door("west", 8, 2); R.door("east", 5, 4); R.door("south", 12, 2)
    door_pole(R, "west", 8, 2, "scarlet"); door_pole(R, "east", 5, 4, "azure")
    for (x, y, z, w) in ((12, 6, 10, "ranged"), (18, 5, 5, "ranged"), (4, 4, 13, "ranged"), (8, 3, 9, "melee"), (14, 3, 7, "melee"), (10, 3, 14, "skirmisher")):
        R.marker(x, y, z, w)
    return R


def works_gate(v=0):
    """The Works Gate (a floor's entrance): where the works' levitation line ran into the caves. The line runs north to south over a bed of
    packed galena; at its north end the gate, a galena-pillar frame between a scarlet pylon and an azure one (the way to the guardian); a guard
    hut of galena brick in the west with a blue band and a roof terrace behind bars, reached by a scaffold; a loading dock raised in the east
    with a crane over its lip and crates on it. Four ways out."""
    W, H, D = 23, 12, 21
    ext = [(99, 0), (8, 14), (5, 17), (3, 19), (2, 20), (2, 21), (1, 21), (1, 21), (1, 21), (1, 21), (0, 21), (1, 21), (1, 22), (1, 21), (1, 21),
           (2, 21), (2, 20), (3, 19), (5, 17), (8, 14), (99, 0)]
    cells = outlined(ext, lambda x, z: "4" if x >= 18 and 7 <= z <= 15 else "3" if x >= 17 and 6 <= z <= 16 else "2")
    step_check(cells, FL)
    R = Room(W, H, D, 510, v, MAG); R.shell()
    carve(R, cells, FL, headroom(cells, FL, 6, lambda x, z: 2 if 1 <= x <= 8 and 2 <= z <= 9 else 0))
    soften(R, cells, FL)
    for z in range(3, 19):                                                                             # the line's bed and its rail
        for x in (10, 11, 12):
            if FL(cells[(x, z)]) == 2: R.set(x, 2, z, X + ("packed_galena" if x != 11 else "scrap_metal_plate") if (z + x) % 5 else GAL)
        if z not in (8, 9, 14): R.set(11, 3, z, X + "magnetic_levitation_rail", shape="north_south")
    for z in (4, 7, 10, 13, 16): R.set(10, 3, z, X + "galena_slab", type="bottom"); R.set(12, 3, z, X + "galena_slab", type="bottom")
    # the gate: posts and a beam over the line, a pylon either side
    column(R, 9, 3, 3, 6); column(R, 13, 3, 3, 6); beam(R, 9, 7, 3, 13, 3)
    R.set(11, 7, 3, POLE["scarlet"][1]); R.set(10, 7, 3, X + "galena_bricks"); R.set(12, 7, 3, X + "galena_bricks")
    pylon(R, 7, 4, 2, 3, "scarlet"); pylon(R, 15, 4, 2, 3, "azure")
    light(R, 7, 3, 5); light(R, 15, 3, 5)
    for (x, z) in ((6, 4), (8, 4)): R.set(x, 3, z, X + "galena_brick_wall")
    for (x, z) in ((14, 4), (16, 4)): R.set(x, 3, z, X + "galena_brick_wall")
    # the guard hut (after magnetic_ruins_6): galena brick on a packed galena floor, a blue band, a roof terrace behind bars
    x0, x1, z0, z1, fy = 2, 7, 4, 9, 2
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            edge = x in (x0, x1) or z in (z0, z1); corner = x in (x0, x1) and z in (z0, z1)
            R.set(x, fy, z, X + ("packed_galena" if (x + z) % 3 else "galena_bricks"))
            for y in range(fy + 1, fy + 4):
                if corner: R.set(x, y, z, X + "galena_pillar", axis="y", shape=1 if y == fy + 1 else 3)
                elif edge: R.set(x, y, z, POLE["azure"][0]) if y == fy + 2 else R.mix(x, y, z, BRICK)
                else: R.air(x, y, z)
            R.set(x, fy + 4, z, X + "galena_pillar", axis="y", shape=2) if corner else R.set(x, fy + 4, z, X + "scrap_metal_plate")
            if edge and not corner and R.is_air(x, fy + 5, z): R.set(x, fy + 5, z, "iron_bars")
    for z in (6, 7): R.air(x1, fy + 1, z); R.air(x1, fy + 2, z)                                           # its door, on the line
    R.set(x1, fy + 3, 6, X + "galena_brick_stairs", facing="west", half="top"); R.set(x1, fy + 3, 7, X + "galena_brick_stairs", facing="west", half="top")
    for (x, z) in ((4, z0), (5, z0), (x0, 6), (x0, 7)): R.set(x, fy + 2, z, "iron_bars")                  # windows
    R.set(3, fy + 1, 5, "smithing_table"); barrel(R, 3, fy + 1, 8); barrel(R, 4, fy + 1, 8, True); R.set(6, fy + 1, 5, "chest", facing="south")
    R.set(3, fy + 1, 6, X + "magnetic_activator", facing="up"); R.set(3, fy + 2, 6, POLE["azure"][4], facing="up")
    light(R, 5, fy + 1, 8); R.set(5, fy + 3, 6, "chain", axis="y")
    scaffold(R, 8, 8, 3, 6); R.air(x1, fy + 5, 8)                                                       # the terrace's ladder
    for (x, z) in ((4, 6), (5, 7)): R.set(x, fy + 5, z, X + "scrap_metal") if False else None
    barrel(R, 3, fy + 5, 5); R.set(4, fy + 5, 5, X + "scrap_metal_plate")
    # the loading dock: crates, a crane on its lip with a magnet on a chain, a rail spur along it
    for x in range(18, 22): R.set(x, 4, 7, X + "galena_bricks") if R.get(x, 4, 7) == GAL else None
    for z in range(7, 16): R.set(17, 3, z, X + "galena_brick_slab", type="top") if R.get(17, 3, z) == GAL else None
    for x in range(18, 22): R.set(x, 5, 11, X + "magnetic_levitation_rail", shape="east_west") if R.is_air(x, 5, 11) else None
    scaffold(R, 19, 9, 5, 8); beam(R, 16, 9, 9, 19, 9); R.set(16, 8, 9, "chain", axis="y"); R.set(16, 7, 9, POLE["azure"][4], facing="down")
    for (x, z, h) in ((20, 14, 2), (21, 14, 1), (20, 15, 1), (21, 9, 1), (18, 15, 1)):
        for k in range(h): barrel(R, x, 5 + k, z, rusty=(x + z + k) % 3 == 0)
    R.set(21, 5, 8, X + "scrap_metal"); R.set(20, 5, 8, X + "scrap_metal_plate"); light(R, 21, 5, 12) if False else None
    # barricade across the south of the line: rebar posts and plate, gaps to pass
    for (x, z) in ((6, 15), (7, 15), (8, 15), (14, 15), (15, 15)): R.set(x, 3, z, X + "scrap_metal_plate")
    for (x, z) in ((6, 15), (8, 15), (15, 15)): rebar(R, x, z, 4, 1)
    R.set(9, 3, 15, "iron_bars"); R.set(13, 3, 15, "iron_bars")
    # swarf drifted against the west wall, scrap, spires, lights
    for (x, z, h) in ((2, 12, 2), (2, 13, 1), (3, 12, 1), (3, 14, 1), (4, 16, 1)): swarf(R, x, z, h, 3)
    R.set(5, 3, 12, X + "rusty_scrap_metal"); R.set(16, 3, 17, X + "scrap_metal"); barrel(R, 15, 3, 17, True, "east")
    for (x, z, n) in ((6, 12, 2), (14, 8, 2), (9, 17, 2), (17, 4, 1), (4, 3, 1), (20, 17, 1), (12, 12, 1)): drip(R, x, z, n)
    for (x, z, n) in ((3, 10, 2), (19, 5, 2), (5, 18, 1), (18, 17, 2)):
        if R.is_air(x, FL(cells[(x, z)]) + 1, z): spire(R, x, FL(cells[(x, z)]) + 1, z, n)
    for (x, y, z, f) in ((9, 3, 6, "up"), (13, 3, 11, "up"), (9, 3, 17, "up"), (19, 5, 13, "up"), (1, 3, 15, "east")): light(R, x, y, z, f) if R.is_air(x, y, z) else None
    dress_walls(R, cells, FL, scarlet=lambda x, z: x < 11)
    wear(R, cells, FL, dust=((3, 13), (16, 16)), poles=((7, 6, "scarlet"), (15, 6, "azure"), (4, 17, "scarlet"), (20, 3, "azure")))
    R.door("north", 11, 2, main=True); R.door("south", 11, 2); R.door("west", 10, 2); R.door("east", 12, 4)
    door_pole(R, "north", 11, 2, "scarlet"); door_pole(R, "west", 10, 2, "scarlet"); door_pole(R, "east", 12, 4, "azure"); door_pole(R, "south", 11, 2, "azure")
    return R


def magnet_house(v=0):
    """The Magnet House (after magnetic_ruins_7): the works' showpiece, a house built as a horseshoe magnet round a courtyard in a cave, its
    west arm scarlet, its east arm azure, neodymium laid in the walls, the seam between them striped and the arms' ends silvered like a
    magnet's poles. A raised floor inside both arms (a lab in the west, a generator room in the east, a corridor across the north), a stair
    in the east arm up to the roof walk, which is broken over the west arm (drop into the courtyard). Ways out: south into the courtyard,
    west and east through the arms."""
    W, H, D = 23, 13, 21
    ext = oval(W, D, 10.8, 9.6)
    ext[10] = (0, 22); ext[9] = (1, 21); ext[11] = (1, 21)
    cells = outlined(ext, lambda x, z: "2")
    R = Room(W, H, D, 511, v, MAG); R.shell()
    carve(R, cells, FL, headroom(cells, FL, 6, lambda x, z: 3 if 3 <= x <= 19 and 3 <= z <= 16 else 0))
    fy, top = 3, 8
    def wall_block(x, y, z, pole, along):
        c, gal, pil, node, mag, blk = POLE[pole]
        k = (x * 5 + z * 3 + y * 7) % 9
        if y == top - 1: return R.set(x, y, z, pil, facing=along, top="true")
        if k < 4: return R.set(x, y, z, c)
        if k < 7: return R.set(x, y, z, pil, facing=along, top="false")
        R.set(x, y, z, blk)
    # the footprint: arms x3..8 and x14..19 from z4 to z15, the north bar z4..8 between them
    def in_house(x, z): return (3 <= x <= 19 and 4 <= z <= 8) or ((3 <= x <= 8 or 14 <= x <= 19) and 4 <= z <= 15)
    def edge(x, z): return in_house(x, z) and any(not in_house(x + dx, z + dz) for dx, dz in FACE.values())
    for x in range(3, 20):
        for z in range(4, 16):
            if not in_house(x, z): continue
            pole = "scarlet" if x < 11 else "azure"
            R.set(x, fy, z, X + ("packed_galena" if (x * z) % 4 else "galena_bricks") if not edge(x, z) else X + "galena_bricks")
            if edge(x, z):
                along = "south" if (not in_house(x - 1, z) or not in_house(x + 1, z)) else "east"
                for y in range(fy + 1, top): wall_block(x, y, z, pole, along)
                if 10 <= x <= 12: [R.set(x, y, z, ("pink_concrete", "smooth_quartz", "light_blue_concrete")[x - 10]) for y in range(fy + 1, top)]
                if z == 15: [R.set(x, y, z, "smooth_quartz" if y % 2 else "iron_block") for y in range(fy + 1, top)]
            else:
                for y in range(fy + 1, top): R.air(x, y, z)
            R.set(x, top, z, ("pink_concrete", "smooth_quartz", "light_blue_concrete")[x - 10] if 10 <= x <= 12 else POLE[pole][0] if edge(x, z) else X + "scrap_metal_plate")
    for (x, z) in ((10, 5), (11, 5), (12, 5), (10, 6), (11, 6), (12, 6), (10, 7), (11, 7), (12, 7)): R.set(x, top, z, "white_stained_glass") if (x, z) != (11, 6) else R.set(x, top, z, "glass")
    # inner partitions: the arms off the corridor, doorways through them
    for x in list(range(4, 8)) + list(range(15, 19)):
        for y in range(fy + 1, top): R.set(x, y, 9, X + "galena_bricks" if y != fy + 2 else ("red_concrete" if x < 11 else "blue_concrete"))
    for x in (5, 6, 16, 17):
        for y in (fy + 1, fy + 2): R.air(x, y, 9)
    # ways in: south ends of the arms open onto the courtyard, the courtyard side of each arm, the outer sides west and east
    for (x, z) in ((5, 15), (6, 15), (16, 15), (17, 15), (8, 12), (14, 12), (3, 10), (19, 10), (3, 11), (19, 11), (9, 8), (13, 8)):
        for y in (fy + 1, fy + 2): R.air(x, y, z)
    for (x, z) in ((5, 16), (6, 16), (16, 16), (17, 16), (2, 10), (2, 11), (20, 10), (20, 11)): R.set(x, fy, z, X + "galena_brick_slab", type="bottom") if False else R.set(x, 3, z, X + "galena_slab", type="bottom")
    for (x, z) in ((8, 13), (14, 13), (8, 11), (14, 11)): R.set(x, fy + 2, z, "white_stained_glass_pane")
    for (x, z) in ((3, 6), (3, 13), (19, 6), (19, 13), (6, 4), (16, 4)): R.set(x, fy + 2, z, "white_stained_glass_pane")
    # the stair in the east arm, north to the roof; the hole in the roof over it
    R.flight(15, 14, "north", fy, top)
    for z in range(9, 15): R.air(15, top, z) if z > 9 else None
    for y in range(fy + 1, top): R.air(15, y, 9)
    # the roof walk: bars round the open edges; broken over the west arm (a drop to the courtyard)
    for x in range(3, 20):
        for z in range(4, 16):
            if edge(x, z) and in_house(x, z) and R.is_air(x, top + 1, z) and not R.is_air(x, top, z) and (x + z) % 3: R.set(x, top + 1, z, "iron_bars")
    for (x, z) in ((7, 13), (8, 13), (8, 14), (7, 14), (6, 14), (8, 15), (7, 15), (4, 4), (5, 4)): R.air(x, top, z)
    for (x, z) in ((7, 12), (6, 13)): R.set(x, top, z, X + "rusty_scrap_metal_plate")
    for (x, z) in ((8, 12), (8, 11), (5, 15)): R.air(x, top + 1, z)
    R.set(8, fy + 3, 14, X + "metal_rebar"); R.set(7, fy + 4, 15, X + "metal_rebar") if False else None
    # the lab (west arm): benches, an activator under a magnet, a cauldron, barrels
    R.set(4, fy + 1, 11, "smithing_table"); R.set(4, fy + 1, 12, X + "magnetic_activator", facing="up"); R.set(4, fy + 2, 12, POLE["scarlet"][4], facing="up")
    R.set(4, fy + 1, 13, "cauldron"); R.set(7, fy + 1, 14, "chest", facing="west"); barrel(R, 4, fy + 1, 14); R.set(7, fy + 1, 10, X + "scrap_metal_plate")
    light(R, 5, fy + 1, 13); R.set(6, top - 1, 12, "chain", axis="y")
    # the generator room (east arm): a dead tesla bulb on copper, rods, levers
    R.set(18, fy + 1, 11, "copper_block"); R.set(18, fy + 2, 11, X + "tesla_bulb", down="false"); R.set(18, fy + 1, 12, "lightning_rod"); R.set(18, fy + 1, 10, "lightning_rod")
    R.set(17, fy + 1, 13, "lever", face="floor", facing="north"); barrel(R, 18, fy + 1, 14); barrel(R, 17, fy + 1, 14, True)
    light(R, 16, fy + 1, 11)
    # the corridor: a bench of plate under the skylight, a magnet on a plinth (the house's namesake)
    R.set(11, fy + 1, 6, X + "galena_bricks"); R.set(11, fy + 2, 6, POLE["scarlet"][4], facing="east"); R.set(10, fy + 1, 6, POLE["scarlet"][3], facing="up"); R.set(12, fy + 1, 6, POLE["azure"][3], facing="up")
    for x in (5, 6, 7, 16, 17): R.set(x, fy + 1, 5, X + "metal_barrel" if x % 2 else "barrel", facing="up")
    light(R, 8, fy + 1, 7); light(R, 14, fy + 1, 7)
    # the courtyard: the planters of ruins_7, a fallen magnet head half in swarf, scrap
    for (x, z, f) in ((9, 9, "potted_red_tulip"), (13, 9, "potted_cornflower"), (9, 14, "potted_poppy"), (13, 14, "potted_blue_orchid")): R.set(x, 3, z, f)
    R.set(10, 3, 12, POLE["scarlet"][4], facing="west"); R.set(11, 3, 12, POLE["azure"][4], facing="east"); R.set(10, 3, 13, X + "metal_swarf"); R.set(11, 4, 12, X + "metal_swarf") if False else None
    R.set(12, 3, 11, X + "scrap_metal_plate"); R.set(12, 3, 13, X + "metal_swarf")
    # the cave round it: swarf against the walls, spires, lights
    for (x, z, h) in ((2, 15, 1), (3, 17, 1), (19, 17, 2), (20, 16, 1), (1, 8, 1), (21, 13, 1)): swarf(R, x, z, h, 3)
    for (x, z, n) in ((11, 18, 2), (5, 18, 2), (18, 2, 2), (2, 4, 2), (21, 7, 1), (11, 2, 2)): drip(R, x, z, n)
    for (x, z, n) in ((8, 18, 2), (15, 18, 1), (1, 12, 2), (20, 5, 1)):
        if R.is_air(x, 3, z): spire(R, x, 3, z, n)
    for (x, y, z, f) in ((11, 3, 17, "up"), (2, 3, 13, "up"), (20, 3, 8, "up")): light(R, x, y, z, f) if R.is_air(x, y, z) else None
    dress_walls(R, cells, FL, scarlet=lambda x, z: x < 11)
    wear(R, cells, FL, dust=((3, 16), (19, 16)), poles=((2, 9, "scarlet"), (20, 12, "azure"), (11, 16, "azure")))
    if v == 1:
        # the second dressing: the courtyard barricaded with plate and barrels, the lab's bench turned over, a tesla bulb on the roof
        for (x, z) in ((10, 10), (11, 10), (12, 10)): R.set(x, 3, z, X + "scrap_metal_plate")
        barrel(R, 10, 3, 15); barrel(R, 12, 3, 15, True); R.set(11, 3, 15, X + "rusty_scrap_metal")
        R.set(4, fy + 1, 11, X + "scrap_metal"); R.set(5, fy + 1, 11, X + "rusty_scrap_metal_plate")
        R.set(17, top + 1, 6, X + "tesla_bulb", down="false"); R.set(16, top + 1, 6, X + "scrap_metal")
    R.door("south", 11, 2); R.door("west", 10, 2); R.door("east", 10, 2)
    door_pole(R, "west", 10, 2, "scarlet"); door_pole(R, "east", 10, 2, "azure")
    for (x, y, z, w) in ((5, 4, 12, "melee"), (17, 4, 7, "melee"), (11, 4, 7, "brute"), (13, 9, 6, "ranged"), (18, 9, 13, "ranged"), (11, 3, 10, "skirmisher")):
        R.marker(x, y, z, w)
    return R


def iron_seam(v=0):
    """The Iron Seam: a working where the works followed a seam of iron-rich galena along the cave's north wall, cut back in benches: the
    top bench (floor 4) against the seam itself, the middle bench (3) where the carts ran on a levitation line, the haul floor (2) in the
    south. Scaffold cribbing and plate shoring along the benches' lips, carts left full of ore, a crane mast with a magnet on a chain over
    the haul floor, spoil heaps. Ways out: west on the haul floor, east on the top bench, south."""
    W, H, D = 19, 11, 15
    rows = [
        # 0123456789012345678
        "###################",  # 0
        "####444444444444###",  # 1
        "###44444444444444444",  # 2
        "##444444444444444444",  # 3
        "##444444433344444444",  # 4
        "##3344443333333344##",  # 5
        "#333333333333333333#",  # 6
        "#333333333222223333#",  # 7
        "#222333332222222333#",  # 8
        "2222222222222222222#",  # 9
        "2222222222222222222#",  # 10
        "2222222222222222222#",  # 11
        "#222222222222222222#",  # 12
        "###222222222222222##",  # 13
        "###################",  # 14
    ]
    rows = [r[:W] for r in rows]
    cells = drawn(rows, W)
    step_check(cells, FL)
    R = Room(W, H, D, 512, v, MAG); R.shell()
    carve(R, cells, FL, headroom(cells, FL, 5, lambda x, z: 1 if z >= 6 else 0))
    soften(R, cells, FL, 0.5)
    # the seam: iron-rich galena in the north wall and the top bench's face
    for x in range(1, W - 1):
        for y in range(5, 10):
            for z in (0, 1, 2):
                if not R.is_air(x, y, z) and (x * 3 + y * 5 + z) % 4 != 0 and R.inside(x, y, z) and any(R.is_air(x, y, z + d) for d in (1, 2)):
                    R.set(x, y, z, X + "galena_iron_ore")
    for x in range(2, 17): R.set(x, 4, 1, X + "galena_iron_ore") if R.get(x, 4, 1) == GAL else None
    # cribbing along the top bench's lip: scaffold posts every three, a plate shore over them
    for x in (3, 6, 12, 15):
        if FL(cells[(x, 5)]) == 4: scaffold(R, x, 5, 5, 6)
        elif FL(cells[(x, 5)]) == 3: scaffold(R, x, 5, 4, 6)
    for x in range(3, 16): R.set(x, 7, 5, X + "scrap_metal_plate") if R.is_air(x, 7, 5) else None
    # the cart line on the middle bench: levitation rail, carts (barrels) on it full of ore
    for x in range(1, 18):
        if FL(cells[(x, 6)]) == 3 and R.is_air(x, 4, 6): R.set(x, 4, 6, X + "magnetic_levitation_rail", shape="east_west")
    for (x, h) in ((5, 1), (6, 1), (13, 1)):
        barrel(R, x, 4, 6, facing="up"); R.set(x, 5, 6, X + "galena_iron_ore") if x != 6 else R.set(x, 5, 6, "raw_iron_block")
    # the haul floor: spoil heaps of swarf and ore, a crane, a sorting bench, carts off the line
    scaffold(R, 9, 11, 3, 7); beam(R, 9, 8, 10, 9, 8) if False else None
    for z in range(8, 12): R.set(9, 8, z, X + "galena_pillar", axis="z", shape=1 if z == 8 else 2 if z == 11 else 3)
    R.set(9, 7, 8, "chain", axis="y"); R.set(9, 6, 8, POLE["azure"][4], facing="down"); R.set(9, 5, 8, X + "galena_iron_ore")
    for (x, z, h) in ((14, 11, 2), (15, 11, 1), (14, 12, 1), (13, 12, 1), (15, 10, 1), (4, 12, 1), (3, 11, 1)): swarf(R, x, z, h, 3)
    R.set(14, 5, 11, X + "galena_iron_ore")
    for x in (5, 6, 7): R.set(x, 3, 11, X + "scrap_metal_plate"); R.set(x, 4, 11, "iron_bars") if x != 6 else R.set(x, 4, 11, "smithing_table")
    barrel(R, 11, 3, 13, True); barrel(R, 12, 3, 13); R.set(12, 4, 13, X + "galena_iron_ore")
    R.set(17, 3, 9, X + "scrap_metal"); R.set(17, 4, 9, X + "scrap_metal_plate"); R.set(17, 3, 10, X + "rusty_scrap_metal")
    # posts of rebar shoring the roof over the haul floor; spires; lights; the poles' veins (scarlet west, azure east)
    for (x, z) in ((2, 10), (16, 8)): rebar(R, x, z, 3, 4)
    for (x, z, n) in ((4, 9, 2), (12, 9, 2), (7, 7, 1), (15, 7, 1), (10, 3, 1), (17, 12, 1)): drip(R, x, z, n)
    for (x, z, n) in ((1, 7, 2), (16, 13, 1), (2, 4, 2)):
        if R.is_air(x, FL(cells[(x, z)]) + 1, z): spire(R, x, FL(cells[(x, z)]) + 1, z, n)
    for (x, y, z, f) in ((8, 5, 2, "up"), (16, 5, 3, "up"), (1, 4, 6, "up"), (10, 3, 13, "up"), (3, 3, 9, "up")): light(R, x, y, z, f) if R.is_air(x, y, z) else None
    dress_walls(R, cells, FL, scarlet=lambda x, z: x < 9, ore=0.3)
    wear(R, cells, FL, dust=((13, 11), (4, 11), (9, 9)), poles=((1, 10, "scarlet"), (17, 3, "azure")))
    if v == 1:
        # the second dressing: the carts derailed across the middle bench as a barricade, a second crane magnet scarlet, more ore spoil
        for (x, z) in ((5, 6), (6, 6), (13, 6)): R.air(x, 5, z); R.air(x, 4, z)
        for (x, z) in ((8, 7), (8, 8)): barrel(R, x, 4 if FL(cells[(x, z)]) == 3 else 3, z, facing="east")
        barrel(R, 12, 3, 8, True, "north"); R.set(11, 3, 8, X + "galena_iron_ore")
        R.set(9, 6, 8, POLE["scarlet"][4], facing="down")
        for (x, z) in ((4, 10), (5, 10)): swarf(R, x, z, 1, 3)
    R.door("west", 10, 2); R.door("east", 3, 4); R.door("south", 9, 2)
    door_pole(R, "west", 10, 2, "scarlet"); door_pole(R, "east", 3, 4, "azure")
    for (x, y, z, w) in ((8, 5, 3, "ranged"), (15, 5, 2, "ranged"), (6, 4, 7, "melee"), (12, 4, 7, "skirmisher"), (13, 3, 10, "melee"), (4, 3, 10, "brute")):
        R.marker(x, y, z, w)
    return R


def pylon_yard(v=0):
    """The Pylon Yard: a wide low cave where the works stood its pylons, most of them down now: a scarlet pylon lies its length across the
    middle, an azure one fell against the east rise, stumps stand where others snapped, a magnet head lies in the swarf; rebar fences mark
    old bays. A relay hut stands on scaffold legs in the north west (its floor high ground, reached by its own ladder) and a rock rise climbs
    in the east to the east way out. Four ways out."""
    W, H, D = 25, 12, 21
    def f(x, z):
        if x >= 20 and 9 <= z <= 15: return "4"
        if x >= 19 and 7 <= z <= 16: return "3"
        if x <= 4 and z >= 14: return "3"
        return "2"
    ext = oval(W, D, 11.9, 9.7)
    ext[10] = (0, 23); ext[12] = (1, 24); ext[1] = (9, 14); ext[19] = (9, 15)
    cells = outlined(ext, f)
    step_check(cells, FL)
    R = Room(W, H, D, 513, v, MAG); R.shell()
    carve(R, cells, FL, headroom(cells, FL, 5, lambda x, z: 2 if (2 <= x <= 9 and 2 <= z <= 9) else 1 if 8 <= x <= 17 else 0))
    soften(R, cells, FL)
    # the fallen scarlet pylon: its foot block, its length lying east, snapped once, its node at the end
    R.set(6, 3, 11, POLE["scarlet"][5])
    for x in range(7, 15):
        if x != 11: R.set(x, 3, 11, POLE["scarlet"][2], facing="east", top="true" if x == 14 else "false")
    R.set(15, 3, 11, POLE["scarlet"][3], facing="east"); R.set(11, 3, 11, X + "metal_swarf"); R.set(11, 3, 12, X + "scrap_metal")
    # the azure one, fallen north to south against the rise
    R.set(17, 3, 4, POLE["azure"][5])
    for z in range(5, 10): R.set(17, 3, z, POLE["azure"][2], facing="south", top="true" if z == 9 else "false")
    R.set(17, 4, 6, POLE["azure"][3], facing="up")
    # stumps: snapped pylons still standing
    pylon(R, 10, 16, 2, 1, "scarlet", node=False); R.set(10, 5, 16, X + "metal_rebar")
    pylon(R, 21, 13, 4, 2, "azure")
    pylon(R, 13, 5, 2, 0, "azure", node=True)
    pylon(R, 6, 15, 3, 1, "scarlet")
    # the magnet head in the swarf
    R.set(13, 3, 15, POLE["scarlet"][4], facing="west"); R.set(14, 3, 15, POLE["azure"][4], facing="east")
    for (x, z, h) in ((12, 15, 1), (13, 16, 1), (14, 16, 2), (15, 15, 1), (15, 16, 1), (12, 14, 1)): swarf(R, x, z, h, 3)
    # rebar fences of the old bays, with gaps
    for (x, z) in ((8, 7), (9, 7), (11, 7), (12, 7), (15, 13), (16, 13), (16, 15), (7, 14), (7, 13)): rebar(R, x, z, 3, 1 + (x + z) % 2)
    # the relay hut on legs (after magnetic_ruins_5): plate walls with a red band, galena-pillar posts at the corners, a bar balcony
    x0, x1, z0, z1, fy = 3, 7, 3, 7, 6
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            R.set(x, fy, z, X + "scrap_metal_plate")
            edge = x in (x0, x1) or z in (z0, z1); corner = x in (x0, x1) and z in (z0, z1)
            if corner:
                for y in range(3, fy): R.set(x, y, z, X + "metal_scaffolding", bottom="false")
                column(R, x, z, fy + 1, fy + 2)
            elif edge:
                for y in (fy + 1, fy + 2): R.set(x, y, z, "red_concrete") if y == fy + 2 else R.mix(x, y, z, SCRAP)
            for y in (fy + 1, fy + 2):
                if not edge: R.air(x, y, z)
    for z in (4, 5, 6): R.air(x1, fy + 1, z); R.air(x1, fy + 2, z)                                      # open to its balcony
    for z in (4, 5, 6): R.set(x1 + 1, fy, z, X + "scrap_metal_plate"); R.set(x1 + 2, fy + 1, z, "iron_bars"); R.air(x1 + 1, fy + 1, z); R.air(x1 + 1, fy + 2, z)
    R.set(x1 + 1, fy + 1, 3, "iron_bars"); R.set(x1 + 1, fy + 1, 7, "iron_bars")
    scaffold(R, 8, 7, 3, fy); R.air(8, fy + 1, 7); R.air(8, fy + 2, 7); R.set(x1 + 1, fy, 7, X + "scrap_metal_plate")
    R.set(4, fy + 1, 4, X + "tesla_bulb", down="false"); R.set(4, fy + 1, 6, "chest", facing="east"); barrel(R, 5, fy + 1, 4)
    R.set(6, fy + 1, 4, "lever", face="floor", facing="east"); light(R, 5, fy + 1, 6)
    # the east rise: a retaining lip of galena brick, scrap on it
    for z in range(7, 17):
        if FL(cells.get((19, z), "#")) == 3 and FL(cells.get((18, z), "#")) == 2 and z % 3: R.set(19, 4, z, X + "galena_brick_slab", type="bottom")
    barrel(R, 22, 5, 10); barrel(R, 22, 5, 9, True); R.set(21, 5, 15, X + "scrap_metal"); R.set(20, 5, 15, X + "scrap_metal_plate")
    # spires, lights, veins
    for (x, z, n) in ((10, 4, 2), (15, 9, 2), (9, 13, 1), (19, 4, 2), (4, 11, 2), (20, 17, 1), (13, 18, 2), (2, 16, 1)): drip(R, x, z, n)
    for (x, z, n) in ((15, 2, 2), (2, 9, 2), (8, 18, 2), (22, 7, 1), (17, 18, 1)):
        y = FL(cells.get((x, z), "#"))
        if y is not None and R.is_air(x, y + 1, z): spire(R, x, y + 1, z, n)
    for (x, y, z, f) in ((12, 3, 9, "up"), (16, 3, 17, "up"), (3, 4, 17, "up"), (21, 5, 11, "up"), (10, 3, 3, "up")): light(R, x, y, z, f) if R.is_air(x, y, z) else None
    dress_walls(R, cells, FL, scarlet=lambda x, z: x < 12)
    wear(R, cells, FL, dust=((14, 15), (9, 10), (20, 6)), poles=((6, 12, "scarlet"), (18, 5, "azure"), (22, 13, "azure"), (3, 13, "scarlet")))
    if v == 1:
        # the second dressing: the scarlet pylon stood back up as a barrier of plate along its line, the bays fenced with bars, a tesla bulb on the stump
        for x in range(7, 15): R.air(x, 3, 11)
        for x in (7, 8, 12, 13, 14): R.set(x, 3, 11, X + "scrap_metal_plate"); R.set(x, 4, 11, "iron_bars") if x in (8, 13) else None
        pylon(R, 6, 11, 2, 3, "scarlet")
        R.set(10, 5, 16, X + "tesla_bulb", down="false")
        for (x, z) in ((10, 7), (16, 14)): R.set(x, 3, z, "iron_bars")
    R.door("west", 10, 2); R.door("east", 12, 4); R.door("north", 12, 2); R.door("south", 12, 2)
    door_pole(R, "west", 10, 2, "scarlet"); door_pole(R, "east", 12, 4, "azure")
    for (x, y, z, w) in ((5, 7, 5, "ranged"), (21, 5, 12, "ranged"), (10, 3, 9, "melee"), (14, 3, 13, "melee"), (8, 3, 16, "skirmisher"), (18, 3, 8, "brute")):
        R.marker(x, y, z, w)
    return R


def drift_isles(v=0):
    """The Drift: a cavern whose floor fell into a sink of swarf, the rock of it still held up by the field: islands of galena hang over the
    sink at three heights, the field's nodes pointing up at them from the sink floor, levitation-rail bridges laid between them. The west bank
    (floor 5) crosses island to island up to the east bank (floor 7); a high island in the north is a perch reached by a scaffold; the sink
    floor is a second route, climbing out by a scaffold to the west bank and by a slumped ramp to the east. Ways out: west, east, south (the
    sink)."""
    W, H, D = 21, 16, 19
    ext = oval(W, D, 9.9, 8.9)
    ext[8] = (0, 19); ext[9] = (0, 20); ext[10] = (1, 20)
    def f(x, z):
        if z >= 14 and 9 <= x <= 15: return str(min(7, max(1, x - 8)))
        if x <= 4: return "5"
        if x >= 16: return "7"
        return "1"
    cells = outlined(ext, f)
    R = Room(W, H, D, 520, v, MAG); R.shell()
    carve(R, cells, FL, lambda x, z, c: 12 if FL(c) <= 4 and 5 <= x <= 15 else 6 if FL(c) >= 5 else 9)
    # the sink: swarf drifts on its floor, energized galena where the field breaks through, the nodes pointing up at the islands
    for (x, z, h) in ((6, 13, 2), (7, 13, 1), (6, 14, 1), (12, 4, 1), (13, 5, 2), (14, 5, 1), (9, 15, 1), (11, 8, 1), (5, 4, 1)): swarf(R, x, z, h, 2)
    # island A (top 5, off the west bank), island B (top 6, mid sink), island C (top 8, the north perch)
    A = [(x, z) for x in range(5, 9) for z in range(6, 12) if (x, z) not in ((5, 6), (8, 11), (5, 11))]
    island(R, A, 5, [(x, z, 1 + (x + z) % 3) for (x, z) in A if 6 <= x <= 7 and 7 <= z <= 10] + [(x, z, 1) for (x, z) in A if not (6 <= x <= 7 and 7 <= z <= 10)])
    B = [(x, z) for x in range(11, 15) for z in range(7, 13) if (x, z) not in ((11, 7), (14, 12), (14, 7))]
    island(R, B, 6, [(x, z, 1 + (x * z) % 3) for (x, z) in B if 12 <= x <= 13 and 8 <= z <= 11] + [(x, z, 1) for (x, z) in B if not (12 <= x <= 13 and 8 <= z <= 11)])
    C = [(x, z) for x in range(7, 11) for z in range(2, 5)]
    island(R, C, 8, [(x, z, 1 + (x + 2 * z) % 2) for (x, z) in C])
    for (x, z, p) in ((6, 8, "scarlet"), (7, 10, "scarlet"), (12, 9, "azure"), (13, 11, "azure"), (8, 3, "scarlet")): R.set(x, 2, z, POLE[p][3], facing="up")
    for (x, z, p) in ((6, 9, "scarlet"), (13, 9, "azure")): R.set(x, 2, z, POLE[p][5])
    # bridges: west bank to A (y5), A to B (y5 then the step up), B to the east bank (y6 then the step up)
    rail_bridge(R, [(9, 9), (10, 9)], 5, "east_west", sides=((9, 8), (10, 10)))
    rail_bridge(R, [(15, 9), (15, 10)], 6, "north_south", sides=((15, 8),))
    for z in (8, 9): R.set(4, 5, z, X + "galena_bricks")
    # the perch: a scaffold up from island A, bars round it, a tesla bulb (dead) and a magnet on it
    scaffold(R, 8, 5, 6, 8); R.air(8, 9, 5)
    for (x, z) in ((7, 2), (10, 2), (10, 4)): R.set(x, 9, z, "iron_bars")
    R.set(9, 9, 2, X + "magnetic_activator", facing="up"); R.set(9, 10, 2, POLE["scarlet"][4], facing="up")
    # out of the sink: a scaffold to the west bank, the ramp to the east
    scaffold(R, 5, 14, 2, 5); scaffold(R, 5, 3, 2, 5)
    # chains from the roof to the islands' undersides, as if the works once tried to tie them down; spires
    for (x, z) in ((7, 7), (13, 12)):
        c = ceiling(R, x, z)
        if c: [R.set(x, y, z, "chain", axis="y") for y in range(8 if x == 7 else 9, c)]
    for (x, z, n) in ((12, 3, 3), (16, 4, 2), (3, 14, 2), (10, 14, 2), (14, 14, 1), (3, 4, 2), (17, 13, 2), (9, 7, 2)): drip(R, x, z, n)
    for (x, z, n) in ((10, 6, 3), (8, 15, 2), (14, 3, 3), (6, 16, 2)):
        if R.is_air(x, 2, z): spire(R, x, 2, z, n)
    for (x, z, n) in ((2, 4, 2), (18, 15, 2), (2, 14, 1), (18, 4, 1)):
        y = FL(cells.get((x, z), "#"))
        if y and R.is_air(x, y + 1, z): spire(R, x, y + 1, z, n)
    # the banks: west a ledge of brick with bars at its lip, east the ruin of a winch house (plate on posts), barrels
    for z in range(3, 16):
        if FL(cells.get((4, z), "#")) == 5 and z not in (8, 9, 14, 3) and R.is_air(4, 6, z): R.set(4, 6, z, "iron_bars") if z % 2 else R.set(4, 6, z, X + "galena_brick_wall")
    for (x, z) in ((17, 4), (19, 4), (17, 7), (19, 7)): column(R, x, z, 8, 10)
    for x in range(17, 20): R.set(x, 11, 4, X + "scrap_metal_plate"); R.set(x, 11, 7, X + "scrap_metal_plate")
    for z in range(4, 8): R.set(17, 11, z, X + "scrap_metal_plate"); R.set(19, 11, z, X + "scrap_metal_plate")
    R.set(18, 8, 5, X + "scrap_metal"); R.set(18, 9, 5, "chain", axis="y") if False else None; barrel(R, 19, 8, 5); barrel(R, 19, 8, 6, True)
    R.set(18, 8, 14, X + "scrap_metal_plate"); barrel(R, 19, 8, 14); R.set(2, 6, 12, X + "rusty_scrap_metal"); barrel(R, 2, 6, 6)
    for (x, y, z, f) in ((2, 6, 9, "up"), (18, 8, 12, "up"), (9, 2, 12, "up"), (11, 2, 5, "up"), (14, 7, 10, "up"), (6, 6, 9, "up")): light(R, x, y, z, f) if R.is_air(x, y, z) else None
    dress_walls(R, cells, FL, scarlet=lambda x, z: x < 10, chance=0.25)
    wear(R, cells, FL, dust=((6, 13), (13, 5), (11, 9), (8, 14)), poles=((2, 10, "scarlet"), (18, 10, "azure")))
    R.door("west", 9, 5); R.door("east", 9, 7); R.door("south", 7, 1)
    door_pole(R, "west", 9, 5, "scarlet"); door_pole(R, "east", 9, 7, "azure")
    for (x, y, z, w) in ((9, 9, 3, "ranged"), (12, 7, 10, "ranged"), (6, 6, 8, "melee"), (2, 6, 11, "melee"), (8, 2, 12, "skirmisher"), (17, 8, 12, "brute"), (12, 2, 4, "flyer")):
        R.marker(x, y, z, w)
    return R


def polarity_span(v=0):
    """The Polarity Span (an elite's arena): a cleft splits the cave north to south between a scarlet bank and an azure bank, the works'
    levitation-rail bridge across it between two pairs of pylons; tesla bulbs hung under the bridge arc into the cleft on a pulse. On the
    west bank a relay tower on scaffold legs (its floor high ground), on the east bank a blue-banded magnet shed; the cleft's floor of swarf
    is a second way, down natural steps at its north end, up a scaffold at its south. Ways out: west and east at the bridge, south in the
    cleft."""
    W, H, D = 21, 14, 19
    ext = oval(W, D, 9.9, 8.9)
    ext[9] = (0, 20); ext[8] = (1, 20); ext[10] = (0, 19)
    def f(x, z):
        if 8 <= x <= 12:
            if z <= 4: return str(max(1, 11 - x)) if x <= 10 else "1"
            return "1"
        return "5"
    cells = outlined(ext, f)
    R = Room(W, H, D, 521, v, MAG); R.shell()
    carve(R, cells, FL, lambda x, z, c: 11 if 8 <= x <= 12 else 7 if (2 <= x <= 6 and 12 <= z <= 16) else 6 - (1 if (x * 7 + z) % 5 == 0 else 0))
    for (x, z), c in cells.items():                                                                    # the cleft's walls: rough, stepped in
        if FL(c) == 1 and x in (8, 12) and z > 4 and (z * 3 + x) % 4 == 0 and R.is_air(x, 2, z): R.set(x, 2, z, GAL); R.set(x, 3, z, X + "galena_slab", type="bottom")
    # the bridge, its parapets, the pylons at its ends; bulbs hung under its deck on pulses
    rail_bridge(R, [(x, z) for x in range(8, 13) for z in (9, 10)], 5, "east_west", sides=[(x, z) for x in range(8, 13) for z in (8, 11)])
    for x in range(8, 13): R.set(x, 4, 9, X + "galena_brick_slab", type="top"); R.set(x, 4, 10, X + "galena_brick_slab", type="top")
    for (x, z, p) in ((7, 8, "scarlet"), (7, 11, "scarlet"), (13, 8, "azure"), (13, 11, "azure")): pylon(R, x, z, 5, 3, p)
    for (k, x) in enumerate((8, 10, 12)): tesla(R, x, 3, 9 if k != 1 else 10, 80, k * 12, 8)
    # the cleft floor: swarf, a fallen magnet, a cart; energized galena breaking through on either side
    for (x, z, h) in ((9, 14, 2), (10, 14, 1), (9, 15, 1), (11, 6, 1), (10, 6, 1), (9, 12, 1)): swarf(R, x, z, h, 2)
    R.set(11, 2, 13, POLE["azure"][4], facing="up"); R.set(10, 2, 12, POLE["scarlet"][4], facing="north"); barrel(R, 11, 2, 16, True, "east")
    scaffold(R, 12, 16, 2, 5)
    # the relay tower on the west bank (after magnetic_ruins_5): legs of scaffolding, a plate box with a red band, posts standing off it
    x0, x1, z0, z1, fy = 2, 5, 12, 15, 8
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            corner = x in (x0, x1) and z in (z0, z1); edge = x in (x0, x1) or z in (z0, z1)
            R.set(x, fy, z, X + "scrap_metal_plate")
            if corner:
                scaffold(R, x, z, 6, fy - 1) if (x, z) != (x1, z0) else None
                column(R, x, z, fy + 1, fy + 2)
            elif edge: R.set(x, fy + 1, z, "iron_bars") if z == z0 or x == x1 else R.set(x, fy + 1, z, "red_concrete")
            if not corner: R.air(x, fy + 2, z) if not edge else None
    scaffold(R, x1 + 1, z0, 6, fy); R.air(x1 + 1, fy + 1, z0); R.air(x1 + 1, fy + 2, z0); R.air(x1, fy + 1, 13)
    R.set(3, fy + 1, 14, X + "tesla_bulb", down="false"); barrel(R, 2, 6, 16) if R.is_air(2, 6, 16) else None
    # the magnet shed on the east bank (after magnetic_ruins_8): galena and plate with a blue band, two magnets wired to a lever
    x0, x1, z0, z1, fy = 14, 18, 2, 6, 5
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            edge = x in (x0, x1) or z in (z0, z1); corner = x in (x0, x1) and z in (z0, z1)
            if corner: column(R, x, z, fy + 1, fy + 3)
            elif edge:
                R.mix(x, fy + 1, z, BRICK); R.set(x, fy + 2, z, "blue_concrete"); R.mix(x, fy + 3, z, SCRAP)
            if R.inside(x, fy + 4, z) and R.is_air(x, fy + 4, z): R.set(x, fy + 4, z, X + "scrap_metal_plate") if (x + z) % 4 else None
    for z in (3, 4, 5): R.air(x0, fy + 1, z); R.air(x0, fy + 2, z)
    R.set(18, fy + 1, 3, X + "magnetic_activator", facing="west") if False else None
    R.set(17, fy + 1, 3, POLE["azure"][4], facing="west"); R.set(17, fy + 1, 5, POLE["scarlet"][4], facing="west")
    R.set(17, fy + 1, 4, "repeater", facing="west"); R.set(16, fy + 1, 4, "lever", face="floor", facing="west"); light(R, 15, fy + 1, 5)
    for (x, z) in ((16, 9), (17, 15)): barrel(R, x, 6, z)
    R.set(15, 6, 15, X + "scrap_metal"); R.set(15, 7, 15, X + "scrap_metal_plate"); R.set(18, 6, 12, X + "rusty_scrap_metal")
    # the west bank's cover: a low wall of brick with bars, scrap
    for z in (5, 6): R.set(5, 6, z, X + "galena_bricks"); R.set(5, 7, z, "iron_bars")
    R.set(3, 6, 4, X + "scrap_metal"); barrel(R, 2, 6, 6, True)
    for (x, z, n) in ((10, 3, 2), (10, 16, 3), (4, 8, 2), (16, 13, 2), (6, 3, 2), (15, 7, 1), (10, 7, 2)): drip(R, x, z, n)
    for (x, z, n) in ((8, 6, 2), (12, 12, 2), (17, 10, 2), (3, 9, 1)):
        y = FL(cells.get((x, z), "#"))
        if y is not None and R.is_air(x, y + 1, z): spire(R, x, y + 1, z, n)
    for (x, y, z, f) in ((2, 6, 10, "up"), (18, 6, 9, "up"), (9, 2, 9, "up"), (11, 2, 10, "up"), (10, 2, 3, "up")): light(R, x, y, z, f) if R.is_air(x, y, z) else None
    dress_walls(R, cells, FL, scarlet=lambda x, z: x < 10, chance=0.25)
    wear(R, cells, FL, dust=((10, 14), (10, 6)), poles=((3, 7, "scarlet"), (17, 11, "azure"), (8, 15, "scarlet"), (12, 3, "azure")))
    R.door("west", 9, 5); R.door("east", 10, 5); R.door("south", 10, 1)
    door_pole(R, "west", 9, 5, "scarlet"); door_pole(R, "east", 10, 5, "azure")
    for (x, y, z, w) in ((3, 9, 13, "ranged"), (16, 6, 12, "ranged"), (10, 6, 9, "brute"), (4, 6, 6, "melee"), (16, 6, 8, "melee"), (10, 2, 13, "skirmisher")):
        R.marker(x, y, z, w)
    return R


def lodestone_pit(v=0):
    """The Lodestone Pit (an elite's arena): a round pit where the works quarried its lodestone, ringed by a gallery five up and, round its
    north half, a ledge nine up; the last of the lodestone, scarlet over azure, still hangs over the pit in the field, chained to the roof,
    with nodes on the ledge pointing at it. Stairs down into the pit from the south and the east, scaffolds up to the ledge. Ways out: the
    ledge (north), the gallery (south and west)."""
    W, H, D = 19, 16, 19
    c = 9
    ext = oval(W, D, 8.9, 8.9)
    ext[12] = (0, 17); ext[1] = (7, 11); ext[17] = (6, 12)
    def f(x, z):
        r = math.hypot(x - c, z - c)
        if r < 4: return "1"
        if r < 6.5 or z > 8: return "5"
        return "9"
    cells = outlined(ext, f)
    R = Room(W, H, D, 522, v, MAG); R.shell()
    carve(R, cells, FL, lambda x, z, ch: 13 if FL(ch) == 1 else 9 if FL(ch) == 5 else 5)
    # the pit's rim: a lip of galena brick with a bar parapet, the stairs down cut through it
    for (x, z), ch in cells.items():
        r = math.hypot(x - c, z - c)
        if FL(ch) == 5 and r < 5 and R.is_air(x, 6, z) and not (x == 9 and z > c) and not (z == 10 and x > c):
            R.set(x, 5, z, X + "galena_bricks"); R.set(x, 6, z, "iron_bars" if (x + z) % 3 else X + "galena_brick_wall")
    R.flight(9, 12, "south", 1, 5); R.flight(12, 10, "east", 1, 5)
    for (x, z), ch in cells.items():                                                                   # the pit's wall: brick courses where it was dressed
        if FL(ch) == 1:
            for dx, dz in FACE.values():
                n = cells.get((x + dx, z + dz))
                if n and FL(n) == 5 and R.get(x + dx, 3, z + dz) == GAL: R.set(x + dx, 3, z + dz, X + "galena_bricks"); R.set(x + dx, 2, z + dz, X + "packed_galena")
    # the ledge: a plate lip on brackets over the gallery, bars, scaffolds up to it, nodes aimed at the lodestone
    for (x, z), ch in cells.items():
        if FL(ch) == 9 and any(FL(cells.get((x + dx, z + dz), "#")) == 5 for dx, dz in FACE.values()):
            R.set(x, 9, z, X + "scrap_metal_plate")
            if (x + z) % 2 and R.is_air(x, 10, z): R.set(x, 10, z, "iron_bars")
    scaffold(R, 4, 6, 6, 9); scaffold(R, 14, 6, 6, 9); R.air(4, 10, 6); R.air(14, 10, 6); R.air(3, 10, 6); R.air(15, 10, 6)
    for (x, z, p) in ((5, 3, "scarlet"), (13, 3, "azure")): pylon(R, x, z, 9, 1, p)
    # the lodestone: hanging over the pit, scarlet over azure, galena crust, chains to the roof
    for (dx, dz, y, b) in ((0, 0, 9, "azure"), (1, 0, 9, "azure"), (0, 1, 9, "azure"), (-1, 0, 9, "g"), (0, -1, 9, "g"),
                           (0, 0, 10, "scarlet"), (1, 0, 10, "scarlet"), (0, 1, 10, "g"), (-1, 0, 10, "scarlet"), (0, -1, 10, "scarlet"), (1, 1, 10, "g"),
                           (0, 0, 11, "g"), (1, 0, 11, "scarlet"), (0, -1, 11, "g"), (0, 0, 8, "g")):
        R.set(c + dx, y, c + dz, GAL if b == "g" else POLE[b][5])
    for (x, z) in ((c, c - 1), (c + 1, c)):
        top = ceiling(R, x, z)
        if top: [R.set(x, y, z, "chain", axis="y") for y in range(12, top)]
    for (x, z, p) in ((8, 8, "azure"), (10, 10, "azure"), (8, 10, "scarlet")): R.set(x, 2, z, POLE[p][3], facing="up")
    # the gallery: barrels and plate where the quarrymen worked, a winch on the south side, swarf in the pit
    barrel(R, 3, 6, 12); barrel(R, 4, 6, 14, True); R.set(14, 6, 14, X + "scrap_metal"); R.set(15, 6, 13, X + "scrap_metal_plate")
    scaffold(R, 13, 15, 6, 8); R.set(13, 9, 15, X + "scrap_metal"); R.set(12, 9, 15, "chain", axis="x") if False else None
    for (x, z, h) in ((7, 7, 1), (11, 7, 2), (10, 6, 1), (7, 11, 1)): swarf(R, x, z, h, 2)
    for (x, z, n) in ((3, 12, 2), (15, 11, 2), (9, 15, 1), (5, 15, 2), (13, 15, 1)): drip(R, x, z, n)
    for (x, z, n) in ((2, 9, 2), (16, 9, 2), (6, 16, 1)):
        y = FL(cells.get((x, z), "#"))
        if y is not None and R.is_air(x, y + 1, z): spire(R, x, y + 1, z, n)
    for (x, z) in ((7, 2), (11, 2), (3, 5), (15, 5)):
        if R.is_air(x, 10, z): spire(R, x, 10, z, 2)
    for (x, y, z, f) in ((9, 2, 6, "up"), (2, 6, 11, "up"), (16, 6, 11, "up"), (9, 10, 2, "up"), (12, 6, 16, "up")): light(R, x, y, z, f) if R.is_air(x, y, z) else None
    dress_walls(R, cells, FL, scarlet=lambda x, z: x < 9, chance=0.25)
    wear(R, cells, FL, dust=((8, 8), (11, 11)), poles=((2, 13, "scarlet"), (16, 13, "azure"), (9, 3, "scarlet")))
    R.door("north", 9, 9); R.door("west", 12, 5); R.door("south", 9, 5)
    door_pole(R, "north", 9, 9, "scarlet"); door_pole(R, "west", 12, 5, "scarlet"); door_pole(R, "south", 9, 5, "azure")
    for (x, y, z, w) in ((6, 10, 4, "ranged"), (12, 10, 4, "ranged"), (9, 2, 9, "brute"), (3, 6, 10, "melee"), (15, 6, 10, "melee"), (7, 2, 10, "skirmisher")):
        R.marker(x, y, z, w)
    return R


def coil_dais(v=0):
    """The Coil Dais (an elite's arena): the works' generator hall, a room built inside the cave: galena-brick walls framed by galena-pillar
    posts and a band (scarlet west, azure east), a dais in the middle with stairs up each side and the great coil on it (copper, rods, a
    tesla bulb on top), four bulbs on posts at its corners that arc on a pulse; iron-bar test cages with magnets on activators in the south
    corners; balconies on scaffold legs in the north corners. Ways out: west and east on the floor, north from the west balcony."""
    W, H, D = 17, 13, 17
    R = Room(W, H, D, 523, v, MAG); R.shell()
    R.carve(1, 3, 1, 15, 9, 15)
    R.floor(1, 1, 15, 15, 2, [(X + "packed_galena", 3), (X + "galena_bricks", 4), (X + "scrap_metal_plate", 2), (GAL, 1)])
    # the walls: posts every four, a band between them, a beam under the roof
    for a in (1, 4, 8, 12, 15):
        for (x, z) in ((a, 1), (a, 15), (1, a), (15, a)): column(R, x, z, 3, 9)
    for a in range(1, 16):
        for (x, z) in ((a, 1), (a, 15), (1, a), (15, a)):
            if R.get(x, 3, z).endswith("galena_pillar"): continue
            R.set(x, 5, z, "red_concrete" if x < 8 else "blue_concrete" if x > 8 else X + "energized_galena_neutral")
            R.set(x, 3, z, X + "galena_brick_stairs", facing={1: "south", 15: "north"}.get(z, "east" if x == 1 else "west"), half="bottom") if (x + z) % 3 == 0 else None
            R.set(x, 9, z, X + "galena_bricks")
    for a in range(2, 15): R.set(a, 9, 8, X + "galena_pillar", axis="x", shape=3); R.set(8, 9, a, X + "galena_pillar", axis="z", shape=3)
    # the dais: 7 by 7, two steps up all round, the coil on it
    for x in range(5, 12):
        for z in range(5, 12):
            ring = max(abs(x - 8), abs(z - 8))
            R.set(x, 3, z, X + "galena_bricks"); R.set(x, 4, z, X + ("galena_bricks" if ring < 3 else "galena_brick_slab"), **({"type": "bottom"} if ring == 3 else {}))
            if ring == 3: R.air(x, 4, z); R.set(x, 3, z, X + "galena_brick_stairs", facing={(-3): "east", 3: "west"}.get(x - 8, "south" if z == 5 else "north") if abs(x - 8) == 3 or abs(z - 8) == 3 else "north", half="bottom")
    for x in range(5, 12):
        for z in range(5, 12):
            ring = max(abs(x - 8), abs(z - 8))
            if ring == 2: R.set(x, 4, z, X + "galena_brick_stairs", facing="east" if x == 6 else "west" if x == 10 else "south" if z == 6 else "north", half="bottom")
            if ring == 3: R.set(x, 3, z, X + "galena_brick_slab", type="top")
    for x in range(6, 11):
        for z in range(6, 11):
            if max(abs(x - 8), abs(z - 8)) == 2: R.set(x, 4, z, X + "galena_brick_slab", type="top") if (x, z) in ((6, 6), (10, 6), (6, 10), (10, 10)) else None
    for x in range(7, 10):
        for z in range(7, 10): R.set(x, 4, z, "cut_copper" if (x + z) % 2 else "copper_block")
    for y in range(5, 8): R.set(8, y, 8, "copper_block" if y != 6 else "lightning_rod")
    R.set(8, 6, 8, "copper_block"); R.set(8, 8, 8, X + "tesla_bulb", down="false")
    for (x, z, f) in ((7, 8, "west"), (9, 8, "east"), (8, 7, "north"), (8, 9, "south")): R.set(x, 6, z, "lightning_rod", facing=f)
    for (x, z, f) in ((7, 8, "west"), (9, 8, "east")): R.set(x, 5, z, "iron_bars")
    for (k, (x, z)) in enumerate(((6, 6), (10, 6), (10, 10), (6, 10))):
        R.set(x, 5, z, "waxed_cut_copper"); tesla(R, x, 6, z, 60, k * 15, 6, hanging=False)
    # test cages in the south corners: bars round a magnet on an activator over a sunken slab of concrete (after magnetic_ruins_3)
    for (x0, z0, p) in ((2, 12, "scarlet"), (12, 12, "azure")):
        for x in range(x0, x0 + 3):
            for z in range(z0, z0 + 3):
                if x in (x0, x0 + 2) or z in (z0, z0 + 2):
                    for y in (3, 4): R.set(x, y, z, "iron_bars")
                    R.set(x, 5, z, X + "scrap_metal_plate")
                else: R.set(x, 2, z, POLE[p][0]); R.set(x, 3, z, X + "magnetic_activator", facing="up"); R.set(x, 4, z, POLE[p][4], facing="up"); R.set(x, 5, z, X + "scrap_metal")
        for y in (3, 4): R.air(x0 + 1, y, z0)
    # balconies in the north corners on scaffold legs, the west one the north way out
    for (x0, x1) in ((2, 5), (11, 14)):
        for x in range(x0, x1 + 1):
            for z in range(2, 5): R.set(x, 6, z, X + "scrap_metal_plate")
        for x in range(x0, x1 + 1): R.set(x, 7, 5, "iron_bars") if (x != x1 if x0 == 2 else x != x0) else None
        for (x, z) in ((x0, 4), (x1, 4)): scaffold(R, x, z, 3, 5) if R.is_air(x, 5, z) else None
    for x in (5, 11): R.set(x, 7, 4, "iron_bars"); R.set(x, 7, 3, "iron_bars")
    R.set(5, 7, 5, "air"); scaffold(R, 5, 5, 3, 6); R.air(5, 7, 5); R.set(11, 7, 5, "air"); scaffold(R, 11, 5, 3, 6)
    R.set(13, 7, 2, X + "metal_barrel", facing="up"); R.set(14, 7, 3, "chest", facing="west"); R.set(12, 7, 2, "lever", face="floor", facing="south")
    R.set(3, 7, 2, X + "scrap_metal") if False else None
    # the floor: cable runs (rails), barrels, a workbench, lights at the posts
    for z in range(2, 5): R.set(8, 3, z, X + "magnetic_levitation_rail", shape="north_south")
    for x in range(2, 5): R.set(x, 3, 8, X + "magnetic_levitation_rail", shape="east_west")
    for x in range(12, 15): R.set(x, 3, 8, X + "magnetic_levitation_rail", shape="east_west")
    barrel(R, 2, 3, 6); barrel(R, 2, 3, 10, True); barrel(R, 14, 3, 6); R.set(14, 3, 10, "smithing_table"); R.set(2, 3, 2, X + "scrap_metal") if False else None
    for (x, y, z, f) in ((4, 3, 6, "up"), (12, 3, 6, "up"), (4, 3, 10, "up"), (12, 3, 10, "up"), (8, 3, 14, "up")): light(R, x, y, z, f)
    for (x, z) in ((4, 8), (12, 8), (8, 12)): R.set(x, 8, z, "chain", axis="y"); R.set(x, 7, z, "lantern", hanging="true")
    if v == 1:
        pass
    R.door("west", 8, 2); R.door("east", 8, 2); R.door("north", 3, 6)
    door_pole(R, "west", 8, 2, "scarlet"); door_pole(R, "east", 8, 2, "azure"); door_pole(R, "north", 3, 6, "scarlet")
    for (x, y, z, w) in ((8, 5, 6, "brute"), (13, 7, 3, "ranged"), (3, 7, 3, "ranged"), (4, 3, 13, "melee") if False else (5, 3, 13, "melee"), (11, 3, 13, "melee"), (8, 3, 3, "skirmisher")):
        R.marker(x, y, z, w)
    return R


CAVE_FLOOR = [(GAL, 6), (X + "packed_galena", 2), (X + "galena_iron_ore", 1)]


def hollow(R, cells, fy, top, floor=CAVE_FLOOR):
    """Carves the cave over [(x, z), ...]: its floor block at fy, air up to top."""
    for (x, z) in cells:
        R.mix(x, fy, z, floor)
        for y in range(fy + 1, top + 1): R.air(x, y, z)


def hang_spires(R, pts):
    """Galena spires hanging from the cave's roof at [(x, z, n)], their tips pointing down."""
    for (x, z, n) in pts:
        top = ceiling(R, x, z)
        for k, s in enumerate([0, 1, 2, 3][4 - n:]):
            if R.is_air(x, top - k, z): R.set(x, top - k, z, X + "galena_spire", shape=s, down="true")


def field_ring(v=0):
    """The Field Ring (the floor's guardian): a round cavern where the field is strongest. A ring of floor round a sink of swarf two down in
    the middle (stairs into it on four sides); four pylons, scarlet and azure by turns, stand round the sink, and over it, hung on chains from
    the roof, the ring itself: a circle of neodymium the field holds level. A gallery of scrap plate on scaffold legs runs round the outer wall
    five up, climbed by scaffolds west and east. One way in, from the south."""
    W, H, D = 25, 15, 25
    R = Room(W, H, D, 524, v, MAG); R.shell()
    disk = [(x, z) for x in range(W) for z in range(D) if (x - 12) ** 2 + (z - 12) ** 2 <= 121]
    hollow(R, disk, 2, 12)
    sink = [(x, z) for (x, z) in disk if (x - 12) ** 2 + (z - 12) ** 2 <= 16]
    for (x, z) in sink:
        R.air(x, 2, z); R.air(x, 1, z); R.set(x, 0, z, X + "metal_swarf") if (x + z) % 3 else R.set(x, 0, z, X + "packed_galena")
    for (x, z, f) in ((12, 8, "north"), (12, 16, "south"), (8, 12, "west"), (16, 12, "east")): R.set(x, 1, z, X + "galena_stairs", facing=f)
    for (x, z) in disk:                                                                                   # the sink's lip in galena bricks
        d = (x - 12) ** 2 + (z - 12) ** 2
        if 17 <= d <= 25: R.set(x, 2, z, X + "galena_bricks")
    # the pylons round the sink, scarlet and azure by turns
    for k, (x, z) in enumerate(((7, 7), (17, 7), (17, 17), (7, 17))):
        pylon(R, x, z, 3, 5, "scarlet" if k % 2 == 0 else "azure")
    # the ring over the sink: a circle of neodymium nine up, held by chains to the roof
    ring = [(12 + dx, 12 + dz) for dx in range(-3, 4) for dz in range(-3, 4) if 7 <= dx * dx + dz * dz <= 11]
    for i, (x, z) in enumerate(ring):
        R.set(x, 9, z, POLE["scarlet" if x < 12 else "azure"][5] if (x + z) % 2 else POLE["scarlet" if x < 12 else "azure"][0])
    for (x, z) in ((9, 12), (15, 12), (12, 9), (12, 15)):
        for y in range(10, 13): R.set(x, y, z, "chain", axis="y") if R.is_air(x, y, z) else None
    if v == 1:                                                                                          # the ring has dropped on one side into the sink
        for (x, z) in ring:
            if z > 12: R.air(x, 9, z)
        for (x, z) in ((11, 14), (12, 15), (13, 14)): R.set(x, 1, z, POLE["azure"][5])
    # the gallery: plate on scaffold legs round the outer wall at 7, bars on its inner edge; scaffolds up west and east
    gal = [(x, z) for (x, z) in disk if 81 <= (x - 12) ** 2 + (z - 12) ** 2 <= 121 and not (11 <= x <= 13 and z > 18)]
    for (x, z) in gal:
        R.set(x, 7, z, X + "scrap_metal_plate" if (x + z) % 4 else X + "rusty_scrap_metal_plate")
        for k in (1, 2): R.air(x, 7 + k, z)
    for (x, z) in gal:
        if (x - 12) ** 2 + (z - 12) ** 2 <= 90: R.set(x, 8, z, "iron_bars")
        if (x * 3 + z) % 7 == 0 and R.is_air(x, 6, z): scaffold(R, x, z, 3, 6)
    for (x, z) in ((2, 12), (22, 12)):
        R.air(x, 8, z); scaffold(R, x, z, 3, 7); R.set(x, 7, z, X + "metal_scaffolding", bottom="false")
    # the floor: swarf drifts, spires up and down, lights, barrels, a fallen node
    wear(R, {c: "2" for c in disk}, lambda c: 2, dust=[(5, 9), (19, 15), (14, 21)], poles=[(4, 12, "scarlet"), (20, 12, "azure")])
    for (x, z, n) in ((6, 14, 2), (18, 9, 3), (10, 4, 2), (15, 20, 2)): spire(R, x, 3, z, n)
    hang_spires(R, [(5, 6, 3), (19, 6, 2), (6, 18, 3), (18, 18, 3), (12, 4, 2), (4, 10, 2)])
    for (x, z) in ((9, 9), (15, 15), (9, 15), (15, 9)): light(R, x, 3, z)
    for (x, z) in ((3, 8), (21, 16), (16, 3)): barrel(R, x, 3, z, rusty=(x % 2 == 1))
    R.door("south", 12, 2, main=True); door_pole(R, "south", 12, 2, "scarlet")
    for (x, y, z, w) in ((12, 1, 12, "brute"), (5, 3, 12, "melee"), (19, 3, 12, "melee"), (12, 8, 2, "ranged"), (5, 8, 6, "ranged"), (19, 8, 18, "flyer")):
        R.marker(x, y, z, w)
    return R


def magnet_foundry(v=0):
    """The Magnet Foundry (the boss room): the works' great foundry in its cavern, after Alex's Caves' foundry ruin. A crucible of lava in the
    middle inside four columns of galena pillar that rise to the roof with a ring beam on them; an X of scaffolding between the columns
    carries the scarlet magnet over the lava. A terrace three up runs down the west of the cavern with the casting benches; on the east a
    terrace three up, and above it a block of rock the field has lifted, an island at six reached by scaffold. Swarf, spires, cooling moulds.
    One way in, from the south."""
    W, H, D = 31, 18, 31
    R = Room(W, H, D, 525, v, MAG); R.shell()
    cave = [(x, z) for x in range(W) for z in range(D) if ((x - 15) / 14.0) ** 2 + ((z - 15) / 14.0) ** 2 <= 1.0]
    hollow(R, cave, 2, 15)
    for (x, z) in cave:                                                                                   # the terraces: west and east, three up
        if x <= 7 and 5 <= z <= 25 or x >= 23 and 15 <= z <= 26:
            for y in range(3, 6): R.mix(x, y, z, MAG.wall)
            R.set(x, 5, z, X + "galena_bricks" if (x + z) % 3 else X + "packed_galena")
    for (x, z) in cave:                                                                                   # the island: lifted rock at six, east
        if 22 <= x <= 26 and 6 <= z <= 11:
            R.set(x, 8, z, X + "packed_galena" if (x + z) % 3 else GAL); R.set(x, 7, z, GAL)
            if 23 <= x <= 25 and 7 <= z <= 10: R.set(x, 6, z, GAL)
    for (x0, z0, f) in ((10, 14, "west"), (10, 22, "west"), (20, 20, "east")):
        R.flight(x0, z0, f, 2, 5, width=2, name=X + "galena_brick_stairs")
    scaffold(R, 24, 12, 3, 8)
    # the crucible: lava in a 5x5, a rim of galena brick with its spouts, cooling moulds round it
    for x in range(13, 18):
        for z in range(13, 18): R.set(x, 2, z, "lava"); R.set(x, 1, z, X + "galena_bricks")
    for x in range(12, 19):
        for z in range(12, 19):
            if x in (12, 18) or z in (12, 18): R.set(x, 3, z, X + "galena_bricks" if (x + z) % 2 else "red_concrete" if x < 15 else "blue_concrete")
    for (x, z, f) in ((15, 12, "north"), (12, 15, "west"), (18, 15, "east")): R.set(x, 3, z, X + "galena_brick_stairs", facing=f, half="top")
    # the columns, ring beam and the X of scaffolding with the magnet over the lava
    for (cx, cz) in ((10, 10), (19, 10), (10, 19), (19, 19)):
        for dx in (0, 1):
            for dz in (0, 1):
                for y in range(3, 16): R.set(cx + dx, y, cz + dz, X + "galena_pillar", axis="y", shape=3) if y not in (7, 11) else R.set(cx + dx, y, cz + dz, "red_concrete" if cx < 15 else "blue_concrete")
    for a in range(10, 21):
        for (x, z) in ((a, 10), (a, 20), (10, a), (20, a)): R.set(x, 15, z, X + "galena_bricks")
    for k in range(0, 9):
        R.set(11 + k, 12, 11 + k, X + "metal_scaffolding", bottom="false"); R.set(19 - k, 12, 11 + k, X + "metal_scaffolding", bottom="false")
    for y in range(13, 15): R.set(15, y, 15, "chain", axis="y")
    R.set(15, 11, 15, POLE["scarlet"][4], facing="down") if v == 0 else R.set(15, 3, 19, POLE["scarlet"][4], facing="north")
    # the west terrace: casting benches, moulds, barrels; the east: cooling racks; the island: the foreman's perch
    for z in (7, 11, 19, 23):
        R.set(3, 6, z, X + "galena_brick_slab", type="top"); R.set(3, 7, z, "iron_block" if z % 2 else "raw_iron_block"); R.set(2, 6, z, "smithing_table")
    for z in (9, 21): barrel(R, 2, 6, z); barrel(R, 2, 6, z + 1, True)
    for z in (17, 20, 23): R.set(27, 6, z, "iron_bars"); R.set(27, 7, z, "iron_bars"); R.set(26, 6, z, X + "scrap_metal")
    R.set(24, 9, 7, "lever", face="floor", facing="south"); barrel(R, 25, 9, 8); R.set(23, 9, 9, "chest", facing="west")
    for (x, z) in ((22, 6), (26, 6), (22, 11), (26, 11)): R.set(x, 9, z, "iron_bars")
    # the floor: swarf and spires, moulds, lights; spires from the roof
    wear(R, {c: "2" for c in cave}, lambda c: 2, dust=[(8, 6), (22, 24), (15, 25), (12, 5)], poles=[(9, 15, "scarlet"), (21, 15, "azure")])
    for (x, z, n) in ((7, 4, 3), (24, 4, 2), (6, 27, 2), (14, 7, 2), (17, 24, 3)): spire(R, x, 3, z, n)
    hang_spires(R, [(6, 8, 3), (24, 22, 3), (9, 25, 2), (21, 5, 3), (15, 4, 2), (4, 15, 2), (26, 16, 2)])
    for (x, z) in ((11, 14), (19, 16), (14, 21), (16, 9)): light(R, x, 3, z)
    for (x, z) in ((9, 22), (21, 8), (8, 9)): R.set(x, 3, z, X + "scrap_metal"); R.set(x + 1, 3, z, X + "scrap_metal_plate")
    R.door("south", 15, 2, main=True); door_pole(R, "south", 15, 2, "azure")
    for (x, y, z, w) in ((15, 3, 9, "brute"), (5, 6, 15, "ranged"), (25, 6, 21, "ranged"), (24, 9, 9, "flyer"), (9, 3, 17, "melee"), (21, 3, 13, "melee")):
        R.marker(x, y, z, w)
    return R


def tesla_gallery(v=0):
    """The Tesla Gallery (a trap room): the works' test gallery, a tunnel lined in galena brick. Tesla bulbs hang down its middle and arc in
    turn on a pulse; stepping shock traps are set in the floor between them; alcoves off both walls (old test bays) are out of the bulbs'
    reach. Its south half is a step up. Doors at its ends (north and south), one bay through to the west. Variant b: the bulbs arc together and the shocks are moved."""
    W, H, D = 13, 9, 23
    R = Room(W, H, D, 526, v, MAG); R.shell()
    R.carve(3, 3, 1, 9, 6, 21)
    R.floor(3, 1, 9, 21, 2, [(X + "galena_bricks", 4), (X + "scrap_metal_plate", 3), (X + "packed_galena", 1)])
    for z in range(2, 21, 4):
        for x in (1, 2, 10, 11):
            for y in range(3, 6): R.air(x, y, z); R.air(x, y, z + 1)
            R.set(x, 2, z, X + "packed_galena"); R.set(x, 2, z + 1, X + "packed_galena")
    for x in range(1, 12):                                                                                # the south half a step up (the test bays' end)
        for z in range(12, 22):
            if not R.is_air(x, 2, z) and R.is_air(x, 3, z): R.set(x, 3, z, X + "galena_bricks" if (x + z) % 3 else X + "packed_galena")
    for x in range(3, 10): R.set(x, 3, 12, X + "galena_brick_slab", type="bottom")
    for z in range(1, 22, 2): R.set(6, 7, z, X + "galena_pillar", axis="z", shape=3)
    for z in range(1, 22, 4):
        for x in (3, 9): column(R, x, z, 3, 6)
    for i, z in enumerate((4, 8, 12, 16, 20)):
        tesla(R, 6, 6, z, 60, 0 if v == 1 else i * 12, 8)
    shocks = [(4, 6), (8, 10), (5, 14), (7, 18), (6, 2), (4, 11), (8, 15)] if v == 0 else [(6, 6), (4, 9), (8, 13), (6, 17), (5, 3), (7, 20)]
    for (x, z) in shocks: shock(R, x, 2 if z < 12 else 3, z)
    for z in (2, 10, 18): light(R, 1, 3 if z < 12 else 4, z, "east"); barrel(R, 11, 3 if z < 12 else 4, z, rusty=z % 2 == 0)
    for z in (6, 14): R.set(1, 3 if z < 12 else 4, z, "iron_bars"); R.set(11, 3 if z < 12 else 4, z + 1, X + "scrap_metal")
    for z in (3, 9, 15): R.set(3, 5, z, "red_concrete")
    for z in (3, 9, 15): R.set(9, 5, z, "blue_concrete")
    R.door("north", 6, 2); R.door("south", 6, 3); R.door("west", 11, 2)
    door_pole(R, "north", 6, 2, "scarlet"); door_pole(R, "south", 6, 3, "azure")
    for (x, y, z, w) in ((1, 3, 3, "ranged"), (11, 3, 11, "ranged"), (6, 3, 10, "melee"), (5, 4, 16, "melee")): R.marker(x, y, z, w)
    return R


def sorting_floor(v=0):
    """The Sorting Floor (a trap room): where the works sorted its ore. Three conveyor lanes of levitation rail cross the floor with spike
    traps between them rising in turn; the south end is a pit of swarf under scrap-plate grates that give way while it is fought; the
    sorters' deck runs along the north wall four up on scaffold legs, climbed by scaffolds at its ends. Doors: west and east on the floor,
    north on the deck. Variant b: the grates fall in another order and the spikes are in the lanes."""
    W, H, D = 19, 12, 17
    R = Room(W, H, D, 527, v, MAG); R.shell()
    R.carve(1, 3, 1, 17, 10, 15)
    R.floor(1, 1, 17, 15, 2, [(X + "packed_galena", 3), (X + "galena_bricks", 3), (GAL, 2)])
    for x in range(1, 18):
        for z in range(13, 16):
            R.air(x, 2, z); R.air(x, 1, z); R.set(x, 0, z, X + "metal_swarf")
    for x in range(1, 18):
        for z in range(13, 16): R.set(x, 2, z, X + "scrap_metal_plate" if (x + z) % 3 else X + "rusty_scrap_metal_plate")
    falls = [(4, 14), (9, 14), (14, 14)] if v == 0 else [(6, 14), (12, 14), (2, 14)]
    for i, (x, z) in enumerate(falls): R.event(x, 2, z, f"crumble r=1 depth=1 at={2 + i % 2}", base=X + "scrap_metal_plate")
    lanes = (5, 8, 11)
    for z in lanes:
        for x in range(1, 18): R.set(x, 3, z, X + "magnetic_levitation_rail", shape="east_west")
    spikes_at = [(x, z) for z in (6, 7, 9, 10) for x in range(3, 17, 3)] if v == 0 else [(x, z) for z in lanes for x in range(4, 16, 4)]
    for i, (x, z) in enumerate(spikes_at):
        if v == 1: R.air(x, 3, z)
        spike(R, x, 2, z, 70, (i * 13) % 70, 25)
    # the sorters' deck: plate at 6 along the north on scaffold legs, bars, scaffolds up at both ends
    for x in range(1, 18):
        for z in (1, 2, 3): R.set(x, 6, z, X + "scrap_metal_plate")
        R.set(x, 7, 3, "iron_bars") if x not in (1, 17) else None
    for x in (4, 9, 14): scaffold(R, x, 3, 3, 5)
    for x in (1, 17): scaffold(R, x, 4, 3, 7); R.air(x, 7, 3)
    R.set(5, 7, 1, "lever", face="floor", facing="south"); R.set(6, 7, 1, X + "scrap_metal"); barrel(R, 12, 7, 1); barrel(R, 13, 7, 2, True)
    # chutes from the deck to the lanes, ore heaps, lights, posts
    for x in (3, 9, 15):
        for y in (4, 5): R.set(x, y, 4, X + "scrap_metal_plate") if y == 5 else R.set(x, y, 4, "hopper", facing="down")
    for (x, z) in ((2, 7), (16, 9), (8, 12)): R.set(x, 3, z, "raw_iron_block" if x % 2 else "iron_ore")
    for (x, z) in ((1, 12), (17, 6)): light(R, x, 3, z)
    hang_spires(R, [(5, 9, 2), (13, 12, 3), (10, 7, 2)])
    R.door("west", 9, 2); R.door("east", 7, 2); R.door("north", 9, 6)
    door_pole(R, "west", 9, 2, "scarlet"); door_pole(R, "east", 7, 2, "azure")
    for (x, y, z, w) in ((7, 7, 2, "ranged"), (15, 7, 2, "ranged"), (4, 3, 9, "melee"), (13, 3, 6, "melee")): R.marker(x, y, z, w)
    return R


def shock_terraces(v=0):
    """The Shock Terraces (a trap room): a cave stepping up north in five terraces, each set with stepping shock traps in a pattern, tesla bulbs
    hung from the overhang of the next terrace arcing on a pulse; galena spires stand along a safe line that zigzags up. Doors: the foot
    (south), the head (north), the middle terrace (west). Variant b: the safe line runs the other way."""
    W, H, D = 19, 14, 21
    R = Room(W, H, D, 528, v, MAG); R.shell()
    for x in range(1, 18):
        for z in range(1, 20):
            t = (19 - z) // 4
            fy = 2 + t
            R.mix(x, fy, z, CAVE_FLOOR)
            for y in range(fy + 1, fy + 6): R.air(x, y, z)
    for t in range(1, 5):
        z = 19 - 4 * t
        for x in range(1, 18):
            if (x + t) % 3 == 0: R.set(x, 2 + t, z + 1, X + "galena_slab", type="bottom") if R.is_air(x, 2 + t, z + 1) else None
    safe = []
    for t in range(5):
        x = (3 + 4 * t) if v == 0 else (15 - 4 * t)
        for z in range(19 - 4 * t - 3, 19 - 4 * t + 1): safe.append((x, z))
        x2 = x + (4 if v == 0 else -4)
        if t < 4:
            for xx in range(min(x, x2), max(x, x2) + 1): safe.append((xx, 19 - 4 * t - 3))
    for x in range(1, 18):
        for z in range(1, 20):
            t = (19 - z) // 4
            if (x, z) in safe or (x + z) % 2: continue
            if (x * 5 + z) % 3 == 0: shock(R, x, 2 + t, z)
    for (x, z) in safe[::3]:
        t = (19 - z) // 4
        spire(R, x + 1 if x < 17 else x - 1, 3 + t, z, 2)
    for t in range(1, 5):
        z = 19 - 4 * t + 1
        for i, x in enumerate((4, 9, 14)):
            if R.is_air(x, 2 + t + 4, z): tesla(R, x, 2 + t + 4, z, 80, (t * 20 + i * 7) % 80, 8)
    dress_walls(R, {(x, z): str(2 + (19 - z) // 4) for x in range(1, 18) for z in range(1, 20)}, lambda c: None if c in (None, "#") else int(c), scarlet=lambda x, z: x < 9)
    hang_spires(R, [(6, 12, 2), (12, 6, 2), (3, 3, 3)])
    for (x, z) in ((2, 17), (16, 9), (8, 2)): light(R, x, 3 + (19 - z) // 4, z)
    R.door("south", 9, 2); R.door("north", 9, 6); R.door("west", 10, 4)
    door_pole(R, "south", 9, 2, "azure"); door_pole(R, "north", 9, 6, "scarlet")
    for (x, y, z, w) in ((9, 7, 3, "ranged"), (14, 6, 7, "ranged"), (6, 4, 14, "melee"), (12, 5, 10, "skirmisher")): R.marker(x, y, z, w)
    return R


def spire_shaft(v=0):
    """The Spire Shaft (vertical): a natural shaft of galena twenty high, great spires hanging into it. Ledges of rock jut from its walls at
    three heights, joined by scaffold columns and galena ramps, so the climb winds up the shaft; a levitation rail runs up one wall where the
    works rode it. Doors: the foot (south), the second ledge (east), the top (north). Variant b: the middle ramp is gone, a scaffold instead."""
    W, H, D = 15, 24, 15
    R = Room(W, H, D, 529, v, MAG); R.shell()
    shaft = [(x, z) for x in range(1, 14) for z in range(1, 14) if (x - 7) ** 2 + (z - 7) ** 2 <= 40]
    hollow(R, shaft, 2, 21)
    ledges = [([(x, z) for (x, z) in shaft if z >= 10], 7), ([(x, z) for (x, z) in shaft if x >= 10], 12), ([(x, z) for (x, z) in shaft if z <= 4], 17)]
    for cells, y in ledges:
        for (x, z) in cells:
            for yy in range(y - 2, y): R.mix(x, yy, z, MAG.wall)
            R.mix(x, y, z, CAVE_FLOOR)
    for k, (x, z) in enumerate(((7, 9), (6, 9), (5, 9), (4, 9))):
        R.set(x, 3 + k, z, X + "galena_brick_stairs", facing="west")
        for yy in range(3, 3 + k): R.mix(x, yy, z, MAG.wall)
    R.set(4, 7, 9, X + "packed_galena")
    if v == 1:
        for (x, z) in ((3, 5), (11, 3), (12, 7)): swarf(R, x, z, 1)
        hang_spires(R, [(8, 5, 3), (4, 6, 2)])
    for y in range(8, 13): scaffold(R, 9, 10, y, y)
    for y in range(13, 18): scaffold(R, 10, 5, y, y)
    for y in range(18, 20): R.air(10, y, 5)
    hang_spires(R, [(7, 7, 3), (5, 8, 3), (9, 6, 2), (6, 5, 2)])
    for (x, z, n) in ((3, 11, 2), (11, 10, 2), (6, 2, 2)): spire(R, x, H_floor(R, x, z) + 1, z, n)
    for (x, z) in ((7, 11), (11, 8), (7, 3)): light(R, x, H_floor(R, x, z) + 1, z)
    barrel(R, 11, 13, 6); barrel(R, 4, 18, 3, True); R.set(9, 18, 2, "chest", facing="south")
    R.door("south", 7, 2); R.door("east", 9, 12); R.door("north", 7, 17)
    for (x, y, z, w) in ((5, 3, 6, "melee"), (8, 8, 12, "ranged"), (11, 13, 9, "ranged"), (5, 18, 3, "flyer"), (8, 3, 4, "skirmisher")): R.marker(x, y, z, w)
    return R


def H_floor(R, x, z):
    y = R.sy - 2
    while y > 0 and (R.is_air(x, y, z) or not R.is_air(x, y + 1, z)): y -= 1
    return y


def lift_works(v=0):
    """The Lift Works (vertical): the works' lift tower inside the cave wall. Three floors of scrap plate stacked round an open shaft, the lift
    cage stuck in it at the top floor, magnets on its corners; galena stairs between the floors against alternate walls; scaffold props, iron
    bars on every edge. Doors: the foot (south), the middle (west), the top (east). Variant b: the cage has fallen to the foot."""
    W, H, D = 17, 20, 17
    R = Room(W, H, D, 530, v, MAG); R.shell()
    R.carve(1, 3, 1, 15, 17, 15)
    R.floor(1, 1, 15, 15, 2, CAVE_FLOOR)
    shaft = lambda x, z: 6 <= x <= 10 and 6 <= z <= 10
    for fy in (8, 14):
        for x in range(1, 16):
            for z in range(1, 16):
                if not shaft(x, z): R.mix(x, fy, z, PLATE)
        for a in range(5, 12):
            for (x, z) in ((a, 5), (a, 11), (5, a), (11, a)): R.set(x, fy + 1, z, "iron_bars")
        for (x, z) in ((5, 5), (11, 5), (5, 11), (11, 11)):
            for y in range(fy - 5, fy): scaffold(R, x, z, y, y)
    R.flight(2, 13, "north", 2, 8, width=2, name=X + "galena_brick_stairs")
    R.flight(13, 3, "south", 8, 14, width=2, name=X + "galena_brick_stairs")
    cy = 14 if v == 0 else 2
    for x in range(7, 10):
        for z in range(7, 10):
            R.set(x, cy, z, X + "scrap_metal_plate")
            if (x in (7, 9) or z in (7, 9)) and (x, z) != (8, 7): R.set(x, cy + 1, z, "iron_bars"); R.set(x, cy + 2, z, "iron_bars")
    for (x, z, p) in ((7, 9, "scarlet"), (9, 9, "azure")): R.set(x, cy + 3, z, POLE[p][4], facing="up")
    for y in range(cy + 3, 18): R.set(8, y, 8, "chain", axis="y")
    if v == 0:
        for (x, z) in ((8, 6), (8, 5)): R.air(x, 15, z); R.air(x, 16, z)
    for (x, y, z) in ((2, 3, 2), (14, 3, 14), (14, 9, 2), (2, 15, 14)): barrel(R, x, y, z, rusty=x > 8)
    R.set(13, 9, 14, "lever", face="floor", facing="north"); R.set(14, 9, 13, X + "scrap_metal"); R.set(3, 15, 3, "chest", facing="east")
    for (x, y, z) in ((3, 3, 8), (13, 9, 8), (8, 15, 2)): light(R, x, y, z)
    R.door("south", 8, 2); R.door("west", 4, 8); R.door("east", 12, 14)
    door_pole(R, "south", 8, 2, "scarlet"); door_pole(R, "east", 12, 14, "azure")
    for (x, y, z, w) in ((4, 3, 4, "melee"), (12, 3, 12, "melee"), (13, 9, 11, "ranged"), (3, 15, 6, "ranged"), (8, cy + 1, 8, "brute")): R.marker(x, y, z, w)
    return R


def keepers_hut(v=0):
    """The Keeper's Hut (treasure): a low cave with the works' keeper's hut in it, scrap-plate walls on galena-pillar posts, a bunk, his
    chest, a workbench and his magnet on its activator. Doors: west and east."""
    W, H, D = 13, 9, 13
    R = Room(W, H, D, 531, v, MAG); R.shell()
    cave = [(x, z) for x in range(1, 12) for z in range(1, 12) if (x - 6) ** 2 + (z - 6) ** 2 <= 28]
    hollow(R, cave, 2, 6)
    for x in range(4, 9):
        for z in range(3, 8):
            edge = x in (4, 8) or z in (3, 7)
            if edge and (x, z) not in ((6, 7),):
                for y in (3, 4): R.mix(x, y, z, SCRAP)
            R.set(x, 5, z, X + "rusty_scrap_metal_plate" if (x + z) % 3 else X + "scrap_metal_plate")
    for (x, z) in ((4, 3), (8, 3), (4, 7), (8, 7)): column(R, x, z, 3, 5)
    R.set(5, 3, 4, "red_bed", facing="south", part="head"); R.set(5, 3, 5, "red_bed", facing="south", part="foot")
    R.set(7, 3, 4, "chest", facing="south"); R.set(7, 3, 6, "crafting_table"); R.set(6, 3, 4, X + "magnetic_activator", facing="up")
    R.set(6, 4, 4, POLE["azure"][4], facing="up")
    for (x, z) in ((2, 6), (10, 6)): light(R, x, 3, z)
    barrel(R, 3, 3, 9); barrel(R, 9, 3, 9, True); swarf(R, 3, 3, 1)
    R.door("west", 6, 2); R.door("east", 6, 2)
    return R


def gallery_drift(v=0):
    """The Gallery Drift (passage): a straight drift through the galena, posts of galena pillar and plate overhead every three."""
    R = Room(7, 8, 11, 532, v, MAG); R.shell()
    R.carve(2, 3, 0, 4, 5, 10); R.floor(2, 0, 4, 10, 2, CAVE_FLOOR)
    for z in (2, 5, 8):
        for x in (1, 5): column(R, x, z, 3, 5)
        for x in range(1, 6): R.set(x, 6, z, X + "scrap_metal_plate")
    light(R, 2, 3, 4); swarf(R, 4, 7, 1)
    R.door("north", 3, 2); R.door("south", 3, 2)
    return R


def rail_stair(v=0):
    """The Rail Stair (passage): galena-brick steps climbing four beside the levitation rail the works rode up."""
    R = Room(7, 11, 13, 533, v, MAG); R.shell()
    R.carve(1, 3, 1, 5, 9, 11)
    R.floor(1, 1, 5, 3, 2, CAVE_FLOOR)
    for z in range(8, 12):
        for x in range(1, 6): R.mix(x, 6, z, CAVE_FLOOR); [R.mix(x, y, z, MAG.wall) for y in range(3, 6)]
    R.flight(4, 4, "south", 2, 6, width=3, name=X + "galena_brick_stairs")
    light(R, 5, 3, 2); light(R, 1, 7, 10)
    R.door("north", 3, 2); R.door("south", 3, 6)
    return R


def tunnel_junction(v=0):
    """The Tunnel Junction (passage): three drifts meeting round a galena spire, a pylon stump and swarf blown into the corner."""
    R = Room(11, 8, 11, 534, v, MAG); R.shell()
    cave = [(x, z) for x in range(1, 10) for z in range(1, 10) if (x - 5) ** 2 + (z - 5) ** 2 <= 14]
    hollow(R, cave, 2, 5)
    spire(R, 5, 3, 5, 2); hang_spires(R, [(4, 4, 1), (6, 6, 1)])
    pylon(R, 3, 7, 3, 2, "azure", node=False); light(R, 7, 3, 3); swarf(R, 7, 7, 1)
    R.door("north", 5, 2); R.door("east", 5, 2); R.door("west", 5, 2)
    return R


ROOMS = {"swarf_drifts": (swarf_drifts, 2), "works_gate": (works_gate, 1), "magnet_house": (magnet_house, 2), "iron_seam": (iron_seam, 2),
         "pylon_yard": (pylon_yard, 2), "drift_isles": (drift_isles, 1), "polarity_span": (polarity_span, 1), "lodestone_pit": (lodestone_pit, 1),
         "coil_dais": (coil_dais, 1), "field_ring": (field_ring, 2), "magnet_foundry": (magnet_foundry, 2), "tesla_gallery": (tesla_gallery, 2),
         "sorting_floor": (sorting_floor, 2), "shock_terraces": (shock_terraces, 2), "spire_shaft": (spire_shaft, 2), "lift_works": (lift_works, 2),
         "keepers_hut": (keepers_hut, 1), "gallery_drift": (gallery_drift, 1), "rail_stair": (rail_stair, 1), "tunnel_junction": (tunnel_junction, 1)}
PASSAGES = {"gallery_drift", "rail_stair", "tunnel_junction"}
CHECK = {**{p: dict(show=("quiet", "flat"), max_open=1.0) for p in PASSAGES}, "works_gate": dict(show=("quiet",)), "keepers_hut": dict(show=("quiet", "flat")), "magnet_foundry": dict(max_open=0.35), "field_ring": dict(max_open=0.3)}


MARKER_BLOCKS = {"white_concrete", "light_gray_concrete", "gray_concrete", "black_concrete", "yellow_concrete", "cyan_concrete"}   # Floor's markers


def make(name, out=None):
    fn, nv = ROOMS[name]
    first = None
    for v in range(nv):
        R = fn(v)
        joinery(R)
        spawns = sum(1 for n, _ in R.b.values() if n.split(":")[-1] in MARKER_BLOCKS)
        if spawns < 4 and "quiet" not in CHECK.get(name, {}).get("show", ()): raise SystemExit(f"{name}: {spawns} spawn markers (place them by hand)")
        nm = name if v == 0 else f"{name}_{'bcdefgh'[v - 1]}"
        sig = ((R.sx, R.sy, R.sz), sorted(p for p, (n, _) in R.b.items() if n.endswith("jigsaw")))
        if v == 0: first = sig
        elif sig != first: raise SystemExit(f"{nm}: its size or doorways differ from {name}'s")
        check(R, nm, **{"max_open": 0.2, **CHECK.get(name, {})})
        R.write(FOLDER, nm, path=os.path.join(out, nm + ".nbt") if out else None)


if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="*"); a.add_argument("--draft")
    o = a.parse_args()
    if o.draft: os.makedirs(o.draft, exist_ok=True)
    for name in (o.rooms or ROOMS): make(name, o.draft)
