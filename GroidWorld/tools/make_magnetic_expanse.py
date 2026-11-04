"""The Magnetic Caves' expansion (docs/delve/magnetic.md, "Expansion"): caves only a field could make, and the works built to use it. The Field
Hollow (a cavern of rock islands the field holds up, climbed by scaffolds and rising rail bridges), the Lodestone Geode (a hollow sphere lined
with neodymium crystal, a ledge round its equator, a magnet core hung in its heart), the Iron Arches (field lines of galena arching between a
scarlet pole and an azure one, walked over and under), the Coil Works (a hall of giant coils, a crane catwalk over them, offices on scaffold
mezzanines), the Ore Lift (a shaft of four decks round a scaffold lift), the Polar Rift (the second boss arena: an azure floor and a scarlet
plateau split by a rift crossed by flying stairs), and small rooms: the Compass Chamber and the Ore Pocket. Alex's Caves' own magnetic ruins
(magnetic_ruins_5, _7, _9) stand in the big caverns, set in whole. Ported from When Dungeons Arise's mechanical nest and foundry (WDA 2.1.58,
used with the user's permission; mud brick and copper become galena and scrap): the Gear Crossings, the Nest Heart, the Engine Bridge and the
Foundry Crossing.

    python tools/make_magnetic_expanse.py [room ...] [--draft DIR]      (from GroidWorld/; ports and ruins need DELVE_REFS, the reference extract)
"""
import argparse, math, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_big as BG
import delve_port as DP
import make_magnetic_rooms as MR
from make_magnetic_rooms import (MAG, X, GAL, BRICK, SCRAP, PLATE, POLE, spire, drip, column, beam, pylon, scaffold, rebar, deck, rail_bridge, island,
                                 tesla, spike, shock, light, swarf, barrel, door_pole, joinery)
from delve_kit import Room, check, auto_markers, FACES

FOLDER = "magnetic/delve"
ST = X + "galena_brick_stairs"
SLAB = X + "galena_brick_slab"
GST = X + "galena_stairs"
GSLAB = X + "galena_slab"
WALLB = X + "galena_brick_wall"
AC = "ac/data/alexscaves/structures/"
WDA = "wda/data/dungeons_arise/structures/"


def floor_y(R, x, z):
    for y in range(R.sy - 2, 0, -1):
        if R.is_air(x, y + 1, z) and not R.is_air(x, y, z): return y
    return None


def top_air(R, x, z):
    y = R.sy - 2
    while y > 0 and not R.is_air(x, y, z): y -= 1
    return y


def shell(W, H, D, seed, v):
    R = Room(W, H, D, seed, v, MAG); R.shell()
    return R


def pole_of(x, W):
    return "scarlet" if x < W // 2 else "azure"


def veins(R, x0, x1, step=7):
    """Energized galena worked into the cave's wall faces, scarlet in the west half and azure in the east: the field's light."""
    W = R.sx
    for x in range(R.sx):
        for y in range(2, R.sy - 2):
            for z in range(R.sz):
                if (x * 7 + y * 13 + z * 5) % 61 != 0 or R.is_air(x, y, z) or R.get(x, y, z) != GAL: continue
                if any(R.is_air(x + a, y, z + b) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))): R.set(x, y, z, POLE[pole_of(x, W)][1])


def disc_cells(cx, cz, r):
    return [(x, z) for x in range(int(cx - r) - 1, int(cx + r) + 2) for z in range(int(cz - r) - 1, int(cz + r) + 2) if math.hypot(x - cx, z - cz) <= r]


def float_rock(R, cx, cz, r, y, depth, pole):
    """An island the field holds: a top at y over a disc r round (cx, cz), its underside a ragged cone {depth} deep; a pylon of {pole} on the
    floor under it, pointing up."""
    top = disc_cells(cx, cz, r)
    under = [(x, z, max(1, int(round(depth * (1 - math.hypot(x - cx, z - cz) / (r + 0.6)))) + (x * 3 + z) % 2)) for (x, z) in top]
    island(R, top, y, under)
    for (x, z) in top:
        if math.hypot(x - cx, z - cz) > r - 0.8 and (x + z) % 3 == 0: R.set(x, y, z, POLE[pole][1])
    fy = floor_y(R, cx, cz)
    if fy is not None and fy < y - depth - 4: pylon(R, cx, cz, fy, 3, pole)


def span(R, x0, z0, x1, z1, y, width=3, rail=True):
    """A flat plate bridge from (x0, z0) to (x1, z1) at y, {width} wide to the right of its run, iron bars along it."""
    return BG.deck_line(R, x0, z0, x1, z1, y, width, PLATE, rail="iron_bars" if rail else None)


# ---- the Field Hollow ----------------------------------------------------------------------------------------------------------------
def field_hollow(v=0):
    """The Field Hollow (a landmark; vertical, elite): a cavern 51 by 45 and 38 high where the field has lifted the rock off the floor. Four
    islands hang at 10, 16, 22 and 28 up; a scaffold climbs from the floor to the first and a second to the third; from each island the next is
    reached by a plate bridge that turns into a flight of floating steps, so the route spirals up the cavern. Pylons on the floor point up at
    the islands that hang over them; one of Alex's Caves' scaffold towers (magnetic_ruins_5) stands in the middle and its horseshoe house
    (magnetic_ruins_7) by the west wall. Doors: south (floor), west to the first island, east to the second, west to the last."""
    W, H, D = 51, 40, 45
    R = shell(W, H, D, 9401, v)
    BG.dome(R, 25, 22, 27, 24, 2, 36)
    cells = BG.paint(W, D, [("ell", 25, 22, 24, 21, 1), ("ell", 10, 8, 6, 5, 2), ("ell", 42, 38, 6, 5, 2), ("ell", 41, 7, 4, 3, 2)])
    for (x, z), h in cells.items():
        if h is None: continue
        for y in range(1, h): R.set(x, y, z, GAL)
        R.mix(x, h, z, [(GAL, 6), (X + "packed_galena", 1), (X + "metal_swarf", 0)])
        for y in range(h + 1, h + 3): R.air(x, y, z)
    BG.soften(R, cells, GST, GSLAB)
    float_rock(R, 12, 12, 4.5, 10, 4, "scarlet")
    float_rock(R, 38, 12, 5.2, 16, 5, "azure")
    float_rock(R, 38, 34, 5.2, 22, 5, "azure")
    float_rock(R, 12, 34, 5.2, 28, 5, "scarlet")
    # the climb: floor -> I1 by scaffold; I1 -> I2 east; I2 -> I3 south; I3 -> I4 west; floor -> I3 by a second scaffold
    for x in range(11, 14): scaffold(R, x, 17, 1, 10)
    span(R, 17, 11, 26, 11, 10)
    R.flight(27, 11, "east", 10, 16, width=3, solid=False, name=ST)
    span(R, 37, 18, 37, 23, 16) if False else None
    R.flight(39, 18, "south", 16, 22, width=3, solid=False, name=ST)
    span(R, 37, 24, 37, 28, 22)
    R.flight(32, 35, "west", 22, 28, width=3, solid=False, name=ST)
    span(R, 18, 33, 26, 33, 28)
    for x in range(37, 40): scaffold(R, x, 40, floor_y(R, x, 40) or 1, 22)
    for (x, z) in ((27, 10), (27, 14)): pass
    # the approach decks to the upper doors
    span(R, 1, 11, 7, 11, 10)
    span(R, 44, 11, 49, 11, 16)
    span(R, 1, 33, 6, 33, 28)
    for (x, z) in ((8, 12), (43, 12), (7, 34)): pass
    # ruins stood on the floor: the scaffold tower in the middle, the horseshoe house by the west wall
    DP.stamp(R, AC + "magnetic_ruins_5.nbt", 20, 1, 17)
    DP.stamp(R, AC + "magnetic_ruins_7.nbt", 3, 1, 20, rot=1)
    for (x, z, n) in ((30, 28, 3), (16, 26, 2), (33, 20, 4), (44, 26, 3), (8, 40, 2), (28, 40, 3)):
        y = floor_y(R, x, z)
        if y: spire(R, x, y + 1, z, n)
    for (x, z) in ((25, 8), (20, 36), (45, 22), (5, 14), (30, 22), (14, 22)): drip(R, x, z, 3)
    for (x, z, h) in ((44, 30, 2), (45, 31, 1), (6, 38, 2), (7, 39, 1), (30, 6, 1)):
        y = floor_y(R, x, z)
        if y: swarf(R, x, z, h)
    for (cx, cz, y) in ((12, 12, 10), (38, 12, 16), (38, 34, 22), (12, 34, 28)):
        light(R, cx, y + 1, cz)
    veins(R, 0, W)
    R.door("south", 25, 1); R.door("west", 12, 10); R.door("east", 12, 16); R.door("west", 34, 28)
    door_pole(R, "west", 12, 10, "scarlet"); door_pole(R, "east", 12, 16, "azure")
    for (x, z, w) in ((20, 30, "melee"), (32, 14, "melee"), (12, 12, "ranged"), (38, 12, "ranged"), (38, 34, "skirmisher"), (12, 34, "ranged"), (25, 34, "brute")):
        y = floor_y(R, x, z)
        if y: R.marker(x, y + 1, z, w)
    return R


# ---- the Lodestone Geode --------------------------------------------------------------------------------------------------------------
def lodestone_geode(v=0):
    """The Lodestone Geode (a landmark, elite): a hollow sphere in the galena 39 across, its walls grown with neodymium crystal (scarlet in the
    west half, azure in the east), a floor of swarf at its foot, a ledge round its equator twelve over the floor. A magnet core of neodymium
    hangs in its heart on chains of the field. A scaffold tower climbs from the floor to a bridge to the ledge; a second bridge crosses the
    sphere at the ledge's height under the core. Doors: south at the floor (a tunnel in), north and east on the ledge."""
    W, H, D = 41, 36, 41
    C_, CY = 20, 18
    R = shell(W, H, D, 9402, v)
    for x in range(W):
        for y in range(H):
            for z in range(D):
                if ((x - C_) / 19.0) ** 2 + ((y - CY) / 16.0) ** 2 + ((z - C_) / 19.0) ** 2 < 1: R.air(x, y, z)
    FY = 6
    for x in range(W):
        for z in range(D):
            for y in range(1, FY):
                if R.is_air(x, y, z): R.set(x, y, z, GAL)
            if R.is_air(x, FY + 1, z) and R.is_air(x, FY, z): R.mix(x, FY, z, [(GAL, 3), (X + "metal_swarf", 0), (X + "packed_galena", 1)])
    LY = FY + 12
    for x in range(W):
        for z in range(D):
            d = math.hypot(x - C_, z - C_)
            if 14.5 <= d <= 19.5 and R.is_air(x, LY, z):
                R.mix(x, LY, z, [(GAL, 4), (X + "packed_galena", 1)])
                if R.is_air(x, LY - 1, z): R.set(x, LY - 1, z, GST, facing="north", half="top") if False else R.set(x, LY - 1, z, GAL)
            elif 13.8 <= d < 14.5 and R.is_air(x, LY, z) and R.is_air(x, LY + 1, z): R.set(x, LY + 1, z, "iron_bars") if False else None
    for x in range(W):
        for z in range(D):
            d = math.hypot(x - C_, z - C_)
            if 14.5 <= d < 15.5 and R.get(x, LY, z) in (GAL, X + "packed_galena") and R.is_air(x, LY + 1, z) and not (abs(x - C_) <= 1 or abs(z - C_) <= 1):
                R.set(x, LY + 1, z, "iron_bars")
    # crystals: neodymium pillars and nodes on the shell's inner face
    for k in range(0, 360, 17):
        for (yy, rr) in ((FY + 4, 17.5), (LY + 5, 17.0), (LY - 4, 18.6), (CY + 10, 13.5)):
            a = math.radians(k + yy * 7)
            x, z = round(C_ + rr * math.cos(a)), round(C_ + rr * math.sin(a))
            if not R.inside(x, yy, z): continue
            pole = pole_of(x, W)
            nx, nz = round(C_ + (rr - 1) * math.cos(a)), round(C_ + (rr - 1) * math.sin(a))
            if R.is_air(nx, yy, nz) and not R.is_air(x, yy, z):
                R.set(nx, yy, nz, POLE[pole][3], facing="up" if yy < CY else "down")
            elif not R.is_air(x, yy, z): R.set(x, yy, z, POLE[pole][1])
    # the core and its chains
    for x in range(C_ - 3, C_ + 4):
        for y in range(LY + 6, LY + 13):
            for z in range(C_ - 3, C_ + 4):
                if math.hypot(x - C_, z - C_, ) ** 2 + (y - (LY + 9)) ** 2 <= 9.5: R.set(x, y, z, POLE[pole_of(x, W)][5])
    for y in range(LY + 13, H - 2):
        if R.is_air(C_, y, C_): R.set(C_, y, C_, "chain", axis="y")
    # the scaffold tower and its bridge to the ledge; the bridge across under the core
    for x in range(C_ - 1, C_ + 1):
        for z in range(C_ + 5, C_ + 7): scaffold(R, x, z, FY, LY)
    span(R, C_ - 1, C_ + 7, C_ - 1, C_ + 15, LY, width=2)
    span(R, C_ - 1, 4, C_ - 1, C_ + 4, LY, width=3)
    for z in range(C_ - 2, C_ + 3): R.set(C_ - 2, LY + 1, z, "iron_bars"); R.set(C_ + 2, LY + 1, z, "iron_bars")
    # the tunnel in at the floor from the south
    for z in range(C_ + 10, D):
        for x in range(C_ - 1, C_ + 2):
            for y in range(FY + 1, FY + 4): R.air(x, y, z)
            R.set(x, FY, z, GAL)
    for (x, z, n) in ((12, 14, 3), (28, 26, 2), (26, 12, 3), (14, 26, 2)):
        y = floor_y(R, x, z)
        if y is not None and y <= FY + 1: spire(R, x, y + 1, z, n)
    for (x, z) in ((14, 20), (26, 20), (20, 14)): light(R, x, FY + 1, z)
    for (x, z) in ((6, 20), (34, 20), (20, 6)): light(R, x, LY + 1, z) if R.is_air(x, LY + 1, z) else None
    R.door("south", C_, FY); R.door("north", C_, LY); R.door("east", C_, LY)
    door_pole(R, "east", C_, LY, "azure")
    for (x, z, w) in ((16, 22, "melee"), (24, 18, "melee"), (20, 12, "brute"), (5, 20, "ranged"), (35, 20, "ranged"), (20, 35, "skirmisher")):
        y = floor_y(R, x, z)
        if y: R.marker(x, y + 1, z, w)
    return R


# ---- the Iron Arches ------------------------------------------------------------------------------------------------------------------
def arch_height(x, foot=1, crest=10, mid=24, half=17):
    """A field line's top at x: a parabola from its feet (half its span either side of mid) to its crest, never more than a block a step."""
    t = (x - mid) / float(half)
    return foot + int(round((crest - foot) * (1 - t * t)))


def iron_arches(v=0):
    """The Iron Arches (large; combat, elite): a cavern 49 long between two poles of the field: a monolith of scarlet neodymium at the west
    end, one of azure at the east. Three field lines of galena brick arch between them, banded with energized galena, nine up at their
    crests: each is a bridge walked from its feet to its crest and down, and walked under. A rail bridge runs north-south across their crests.
    Iron swarf lies on the floor in the lines of the field. Doors: west and east on the floor, south on the floor, north at the crests."""
    W, H, D = 49, 24, 33
    R = shell(W, H, D, 9403, v)
    R.carve(1, 2, 1, W - 2, H - 3, D - 2)
    R.floor(1, 1, W - 2, D - 2, 1, [(GAL, 5), (X + "packed_galena", 1)])
    for (x0, pole) in ((2, "scarlet"), (W - 5, "azure")):
        for x in range(x0, x0 + 3):
            for z in range(15, 18):
                for y in range(2, 15): R.set(x, y, z, POLE[pole][5] if y % 4 else POLE[pole][1])
        R.set(x0 + 1, 15, 16, POLE[pole][3], facing="up")
    arches = [(5, "scarlet"), (15, None), (25, "azure")]
    crests = []
    for (z0, band) in arches:
        cells = {}
        for x in range(7, 42):
            h = arch_height(x)
            for z in range(z0, z0 + 3):
                cells[(x, z)] = h
                for y in (h - 1, h):
                    if y >= 1: R.mix(x, y, z, BRICK)
                for y in range(h + 1, h + 4): R.air(x, y, z)
            for z in (z0 - 1, z0 + 3):
                if R.is_air(x, h + 1, z): R.set(x, h + 1, z, "iron_bars")
                R.set(x, h, z, POLE[band or pole_of(x, W)][1]) if x % 5 == 0 else R.mix(x, h, z, BRICK)
        BG.soften(R, cells, ST, SLAB)
        crests.append(max(cells.values()))
    cy = crests[0]
    rail_bridge(R, [(x, z) for x in range(23, 26) for z in range(1, 29) if (x, z) and not any(a <= z < a + 3 for a, _ in arches)], cy, "north_south")
    for z in range(1, 29):
        for x in range(23, 26):
            if any(a <= z < a + 3 for a, _ in arches): R.set(x, cy + 1, z, X + "magnetic_levitation_rail", shape="north_south") if R.is_air(x, cy + 1, z) else None
    for z in range(1, 29):
        for x in (22, 26):
            if not any(a - 1 <= z <= a + 3 for a, _ in arches) and R.is_air(x, cy + 1, z): R.set(x, cy + 1, z, "iron_bars")
    for z in range(8, 15): pass
    # swarf on the floor in the field's lines, spires, lights
    for k in range(6):
        for x in range(6, 43):
            z = round(16 + (k - 2.5) * 5 * math.sin(math.pi * (x - 6) / 36.0))
            if 1 <= z < D - 1 and (x + k) % 3 == 0 and R.is_air(x, 2, z) and floor_y(R, x, z) == 1: R.set(x, 2, z, X + "metal_swarf")
    for (x, z) in ((10, 12), (38, 21), (17, 29), (31, 3)): spire(R, x, 2, z, 3)
    for (x, z) in ((12, 22), (36, 10), (24, 20), (24, 12)): drip(R, x, z, 3)
    for x in range(8, 42, 6):
        for z in (2, 30):
            if R.is_air(x, 2, z): light(R, x, 2, z)
    for (x, z) in ((24, 7), (24, 17), (24, 27)): light(R, x, cy + 1, z) if False else None
    veins(R, 0, W)
    R.door("west", 10, 1); R.door("east", 22, 1); R.door("south", 34, 1); R.door("north", 24, cy)
    door_pole(R, "west", 10, 1, "scarlet"); door_pole(R, "east", 22, 1, "azure")
    for (x, y, z, w) in ((12, 2, 12, "melee"), (36, 2, 20, "melee"), (24, cy + 1, 6, "ranged"), (24, cy + 1, 26, "ranged"), (30, 2, 30, "skirmisher"),
                         (18, 2, 22, "brute"), (24, 2, 12, "melee")): R.marker(x, y, z, w)
    return R


# ---- the Coil Works -------------------------------------------------------------------------------------------------------------------
def coil(R, cx, cz, y0, h, pole):
    """A field coil: a drum of magnet blocks three across banded with galena brick, standing on a plinth of slab, a node on its head."""
    for x in range(cx - 2, cx + 3):
        for z in range(cz - 2, cz + 3):
            if abs(x - cx) + abs(z - cz) <= 3: R.set(x, y0 + 1, z, SLAB, type="bottom")
    for x in range(cx - 1, cx + 2):
        for z in range(cz - 1, cz + 2):
            for y in range(y0 + 1, y0 + 1 + h): R.set(x, y, z, POLE[pole][4] if (y - y0) % 3 else X + "galena_bricks")
    R.set(cx, y0 + 1 + h, cz, POLE[pole][3], facing="up")


def coil_works(v=0):
    """The Coil Works (large; combat, elite): the magnet works' winding hall, 45 by 35. Two rows of four giant coils (scarlet on the north row,
    azure on the south) stand on plinths down the hall; over the aisle between them a crane catwalk eleven up runs the hall's length on scaffold
    legs, a magnet hung from it on a chain; along both long walls, offices on scaffold mezzanines seven up (desks, cabinets, the shift board),
    a flight up to each and a scaffold from each to the catwalk. Doors: west and east on the floor, north and south on the mezzanines."""
    W, H, D = 45, 22, 35
    R = shell(W, H, D, 9404, v)
    R.carve(1, 2, 1, W - 2, H - 3, D - 2)
    R.floor(1, 1, W - 2, D - 2, 1, [(X + "scrap_metal_plate", 4), (GAL, 3), (X + "rusty_scrap_metal_plate", 1)])
    for x in range(1, W - 1):
        for z in (14, 20): R.set(x, 1, z, "yellow_terracotta" if x % 2 else "black_terracotta")
    for (i, x) in enumerate((8, 18, 28, 38)):
        coil(R, x, 10, 1, 7, "scarlet"); coil(R, x, 24, 1, 7, "azure")
    MY, CY = 7, 11
    for (z0, z1) in ((1, 5), (29, 33)):
        for x in range(3, W - 3):
            for z in range(z0, z1 + 1): R.mix(x, MY, z, PLATE)
            edge = z1 + 1 if z0 == 1 else z0 - 1
            if R.is_air(x, MY + 1, edge - (1 if z0 == 1 else -1)): pass
        for x in range(3, W - 3, 6): scaffold(R, x, z1 if z0 == 1 else z0, 1, MY - 1)
        for x in range(3, W - 3):
            zr = z1 if z0 == 1 else z0
            R.set(x, MY + 1, zr, "iron_bars")
    R.flight(3, 12, "north", 1, MY, width=2) if False else None
    R.flight(1, 12, "north", 1, MY, width=2)                                           # floor -> north mezzanine (x 1-2, z 12 to 7, landing z 6?)
    for z in range(6, 7):
        for x in (1, 2): R.mix(x, MY, z, PLATE); R.air(x, MY + 1, z)
    for x in (1, 2):
        for z in range(1, 6): R.mix(x, MY, z, PLATE)
    R.flight(W - 3, 22, "south", 1, MY, width=2)                                        # floor -> south mezzanine
    for x in (W - 3, W - 2):
        for z in range(28, 34): R.mix(x, MY, z, PLATE)
        R.air(x, MY + 1, 28); R.air(x, MY + 1, 29)
    for x in (1, 2): R.air(x, MY + 1, 5); R.air(x, MY + 1, 6)
    # offices on the mezzanines: scrap walls, desks, cabinets
    for (x0, z0, z1) in ((8, 1, 5), (30, 29, 33)):
        for x in range(x0, x0 + 7):
            for z in range(z0, z1 + 1):
                edge = x in (x0, x0 + 6) or z in (z0, z1)
                if edge and not (x == x0 + 3 and z == (z1 if z0 == 1 else z0)):
                    for y in (MY + 1, MY + 2): R.mix(x, y, z, SCRAP) if not (y == MY + 2 and (x + z) % 3 == 0) else R.set(x, y, z, "glass_pane")
        R.set(x0 + 2, MY + 1, (z0 + z1) // 2, "spruce_slab", type="top"); R.set(x0 + 4, MY + 1, (z0 + z1) // 2, "lectern", facing="south")
        barrel(R, x0 + 1, MY + 1, z0 + 1); R.set(x0 + 5, MY + 1, z1 - 1, "smithing_table") if False else barrel(R, x0 + 5, MY + 1, z1 - 1, True)
    # the crane catwalk over the aisle
    for x in range(2, W - 2):
        for z in range(16, 19): R.mix(x, CY, z, PLATE)
        R.set(x, CY + 1, 15, "iron_bars"); R.set(x, CY + 1, 19, "iron_bars")
    for x in range(4, W - 4, 10):
        for z in (16, 18): scaffold(R, x, z, 1, CY - 1)
    for (x, z) in ((13, 6), (33, 28)):
        for k in range(MY + 1, CY + 1): R.set(x, k, z, X + "metal_scaffolding", bottom="false")
        R.air(x, CY + 1, z); R.air(x, CY + 2, z)
    span(R, 13, 7, 13, 15, CY, width=1, rail=False)
    span(R, 33, 19, 33, 27, CY, width=1, rail=False)
    for x in (13, 33):
        for z in (15, 19): R.air(x, CY + 1, z)
    for y in range(H - 4, CY + 3, -1): R.set(22, y, 17, "chain", axis="y")
    R.set(22, CY + 3, 17, POLE["scarlet"][4])
    for x in range(4, W - 4, 8):
        for z in (7, 27): light(R, x, 2, z) if R.is_air(x, 2, z) else None
    for x in range(5, W - 5, 10): R.set(x, H - 3, 17, X + "tesla_bulb", down="true")
    R.door("west", 17, 1); R.door("east", 17, 1); R.door("north", 22, MY); R.door("south", 22, MY)
    for (x, y, z, w) in ((13, 2, 17, "melee"), (32, 2, 17, "melee"), (22, CY + 1, 17, "ranged"), (20, MY + 1, 3, "ranged"), (24, MY + 1, 31, "ranged"),
                         (40, 2, 6, "brute"), (5, 2, 28, "skirmisher")): R.marker(x, y, z, w)
    return R


# ---- the Ore Lift ---------------------------------------------------------------------------------------------------------------------
def ore_lift(v=0):
    """The Ore Lift (vertical): the works' shaft, 23 square and 36 of climb. A cage of metal scaffolding three square rises up the middle (a
    climb on its own); four decks of scrap plate ring it at 9, 18, 27 and 36, each joined to the cage by a gangway and to the next by a flight up
    one wall, turning about the shaft. Ore bins and swarf heaps on the decks. Doors: south at the bottom, west at 9, east at 18, north at 36."""
    W, H, D = 23, 42, 23
    R = shell(W, H, D, 9405, v)
    R.carve(2, 2, 2, W - 3, H - 3, D - 3)
    R.floor(2, 2, W - 3, D - 3, 1, [(GAL, 3), (X + "metal_swarf", 0), (X + "packed_galena", 1)])
    levels = (9, 18, 27, 36)
    for y in levels:
        for x in range(2, W - 2):
            for z in range(2, D - 2):
                if 8 < x < 14 and 8 < z < 14: continue
                R.mix(x, y, z, PLATE)
        for x in range(9, 14):
            for z in range(9, 14):
                if (x in (9, 13) or z in (9, 13)) and R.is_air(x, y, z) and R.is_air(x, y + 1, z): R.set(x, y + 1, z, "iron_bars") if False else None
        for (x, z) in ((8, 11), (9, 11), (13, 11), (14, 11), (11, 8), (11, 9), (11, 13), (11, 14)): R.mix(x, y, z, PLATE)
        for (x, z) in ((2, 2), (W - 3, 2), (2, D - 3), (W - 3, D - 3)): scaffold(R, x, z, y - 9 if y > 9 else 1, y - 1)
    for x in range(10, 13):
        for z in range(10, 13): scaffold(R, x, z, 1, 36)
    for y in levels:
        for (x, z) in ((10, 11), (12, 11), (11, 10), (11, 12), (11, 11)): pass
    R.flight(3, 18, "north", 1, 9, width=2)                                             # floor -> 9, up the west wall
    R.flight(5, 3, "east", 9, 18, width=2)                                              # 9 -> 18, along the north wall
    R.flight(18, 5, "south", 18, 27, width=2)                                           # 18 -> 27, down the east wall
    R.flight(18, 18, "west", 27, 36, width=2) if False else None
    R.flight(17, 17, "west", 27, 36, width=2)                                           # 27 -> 36, along the south wall
    for y in levels:
        for x in range(2, W - 2):
            for z in range(2, D - 2):
                if (x in (8, 14) and 8 <= z <= 14) or (z in (8, 14) and 8 <= x <= 14):
                    if R.get(x, y, z).startswith(X) and R.is_air(x, y + 1, z) and not (x == 11 or z == 11): R.set(x, y + 1, z, "iron_bars")
    # ore bins, swarf, barrels on the decks
    for (y, x, z) in ((9, 18, 18), (18, 4, 18), (27, 4, 4), (36, 18, 4), (1, 18, 4)):
        for (dx, dz) in ((0, 0), (1, 0), (0, 1)): barrel(R, x + dx, y + 1, z + dz, (dx + dz) % 2 == 1)
    for (y, x, z) in ((9, 4, 4), (18, 18, 18), (27, 18, 4), (36, 4, 18)):
        R.set(x, y + 1, z, X + "galena_iron_ore"); R.set(x + 1, y + 1, z, "raw_iron_block"); swarf(R, x, z + 1, 1, y + 1)
    for y in levels: light(R, 3, y + 1, 11) if R.is_air(3, y + 1, 11) else None
    for y in (5, 14, 23, 32): R.set(2, y, 11, POLE["scarlet"][1]); R.set(W - 3, y, 11, POLE["azure"][1])
    R.door("south", 11, 1); R.door("west", 6, 9); R.door("east", 16, 18); R.door("north", 11, 36)
    for (x, y, z, w) in ((5, 2, 11, "melee"), (17, 10, 11, "melee"), (5, 19, 6, "ranged"), (17, 28, 16, "ranged"), (6, 37, 6, "brute"), (16, 37, 6, "skirmisher")): R.marker(x, y, z, w)
    return R


# ---- small rooms ----------------------------------------------------------------------------------------------------------------------------
def compass_chamber(v=0):
    """The Compass Chamber (small; rest, boon): the works' survey room: a round floor inlaid with a compass rose (scarlet north, azure south),
    a lodestone on a dais in its middle, benches round the wall. Doors: west, east, south."""
    W, H, D = 15, 10, 15
    R = shell(W, H, D, 9406, v)
    R.carve(1, 2, 1, W - 2, H - 3, D - 2)
    R.floor(1, 1, W - 2, D - 2, 1, X + "galena_bricks")
    M = 7
    for x in range(1, W - 1):
        for z in range(1, D - 1):
            d = math.hypot(x - M, z - M)
            if d <= 5.5:
                if x == M or z == M: R.set(x, 1, z, "red_concrete" if z < M else "blue_concrete" if z > M else X + "packed_galena")
                elif abs(x - M) == abs(z - M): R.set(x, 1, z, X + "energized_galena_neutral")
    R.platform(M - 1, M - 1, M + 1, M + 1, 2, top=X + "galena_bricks", rail=False)
    for f, (dx, dz) in FACES.items(): R.stairs(M - dx * 2, 2, M - dz * 2, f, name=ST)
    R.set(M, 3, M, "lodestone")
    for (x, z, f) in ((2, 4, "east"), (2, 10, "east"), (12, 4, "west"), (12, 10, "west")): R.set(x, 2, z, "spruce_stairs", facing=f)
    for (x, z) in ((3, 2), (11, 12)): barrel(R, x, 2, z)
    R.set(M, H - 3, M, X + "magnetic_light", facing="down")
    R.door("west", M, 1); R.door("east", M, 1); R.door("south", M, 1)
    for (x, y, z, w) in ((4, 2, 7, "melee"), (10, 2, 7, "melee"), (M, 2, 3, "ranged"), (M, 2, 11, "skirmisher")): R.marker(x, y, z, w)
    return R


def ore_pocket(v=0):
    """The Ore Pocket (small, hidden; treasure): a cavity the miners broke into and left: walls of galena iron ore and raw iron, a seam of
    neodymium, a ledge two up where their last cart stands. Doors: west on the floor, north on the ledge."""
    W, H, D = 13, 10, 13
    R = shell(W, H, D, 9407, v)
    cells = BG.paint(W, D, [("ell", 6, 6, 5, 5, 1), ("rect", 2, 1, 10, 4, 3)])
    for (x, z), h in cells.items():
        if h is None: continue
        for y in range(1, h): R.set(x, y, z, GAL)
        R.set(x, h, z, GAL)
        for y in range(h + 1, h + 5): R.air(x, y, z)
    BG.soften(R, cells, GST, GSLAB)
    R.flight(6, 7, "north", 1, 3, width=3, name=GST)
    for x in range(W):
        for y in range(1, H - 1):
            for z in range(D):
                if not R.is_air(x, y, z) and R.get(x, y, z) == GAL and any(R.is_air(x + a, y, z + b) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))) and (x + y * 3 + z) % 3 == 0:
                    R.set(x, y, z, X + "galena_iron_ore" if (x + z) % 4 else "raw_iron_block")
    R.set(4, 4, 2, "minecart") if False else R.set(4, 4, 2, "rail", shape="east_west")
    R.set(5, 4, 2, "rail", shape="east_west"); R.set(7, 4, 2, "chest", facing="south"); barrel(R, 9, 4, 2, True)
    for (x, z) in ((9, 9), (3, 9)): R.set(x, 2, z, POLE["scarlet" if x < 6 else "azure"][3], facing="up")
    light(R, 6, 2, 9)
    R.door("west", 7, 1); R.door("north", 6, 3)
    for (x, y, z, w) in ((5, 2, 9, "melee"), (8, 2, 7, "melee"), (8, 4, 3, "ranged"), (3, 2, 6, "skirmisher")): R.marker(x, y, z, w)
    return R


# ---- the Polar Rift (boss_arena_b) ------------------------------------------------------------------------------------------------------
def polar_rift(v=0):
    """The Polar Rift (the boss room's second form, boss_arena_b): the Magnet Foundry's box (77 square, a south doorway) as a round cavern split
    east-west by a rift. The south half is an azure floor three up, the north half a scarlet plateau seven up; four flights fly over the rift
    from the floor to the plateau. Pylons stand on both halves; galena spires hang from the vault; the boss holds the plateau."""
    S, H, M = 77, 32, 38
    R = shell(S, H, S, 4503, v)
    BG.dome(R, M, M, 37, 37, 2, 28)
    SY, NY = 3, 7
    for x in range(S):
        for z in range(S):
            d = math.hypot(x - M, z - M)
            if d > 35.5: continue
            h = NY if z < M - 3 else SY if z > M + 3 else 1
            for y in range(1, h): R.set(x, y, z, GAL)
            R.set(x, h, z, POLE["scarlet"][1] if h == NY and (x + z) % 11 == 0 else POLE["azure"][1] if h == SY and (x + z) % 11 == 0 else GAL)
            for y in range(h + 1, h + 4): R.air(x, y, z)
    for x in range(S):                                                                # rails along the plateau's and the floor's rift edges
        for (z, y) in ((M - 4, NY), (M + 4, SY)):
            if R.get(x, y, z) in (GAL,) or R.get(x, y, z).startswith(X + "energized"):
                if R.is_air(x, y + 1, z): R.set(x, y + 1, z, "iron_bars")
    for x0 in (16, 28, 46, 58):                                                       # the flying stairs: from the floor's edge over the rift
        for x in range(x0, x0 + 3): R.air(x, SY + 1, M + 4)
        R.flight(x0, M + 4, "north", SY, NY, width=3, solid=False, name=ST)
        BG.deck_line(R, x0, M - 3, x0, M, NY, 3, PLATE, rail="iron_bars")
        for x in range(x0, x0 + 3): R.air(x, NY + 1, M - 4)
    for x in range(M - 2, M + 3):                                                     # the tunnel in from the south door climbs onto the floor
        for z in range(M + 35, S):
            for y in range(2, 6): R.air(x, y, z)
            R.set(x, 1, z, GAL)
    R.flight(M + 2, S - 3, "north", 1, SY, width=5, name=ST)
    for (x, z, pole, fy) in ((20, 50, "azure", SY), (56, 50, "azure", SY), (38, 58, "azure", SY), (20, 24, "scarlet", NY), (56, 24, "scarlet", NY), (38, 16, "scarlet", NY)):
        pylon(R, x, z, fy, 4, pole)
    for (x, z, h) in ((14, 46, 3), (26, 56, 2), (32, 46, 3), (44, 54, 2), (52, 44, 3), (62, 52, 2), (30, 64, 2), (48, 64, 3),    # cover: outcrops of galena
                      (14, 30, 3), (24, 20, 2), (34, 28, 3), (44, 18, 2), (52, 30, 3), (62, 22, 2), (30, 10, 2), (48, 10, 3)):
        fy = floor_y(R, x, z)
        if fy is None: continue
        for (dx, dz) in ((0, 0), (1, 0), (0, 1), (1, 1)):
            for k in range(h - (dx + dz) // 2): R.set(x + dx, fy + 1 + k, z + dz, GAL if k < h - 1 else X + "packed_galena")
        R.set(x - 1, fy + 1, z, GSLAB, type="bottom"); R.set(x + 2, fy + 1, z + 1, GSLAB, type="bottom")
        spire(R, x, fy + 1 + h, z, 2)
    for k in range(24):
        a = math.radians(15 * k)
        x, z = round(M + 22 * math.cos(a)), round(M + 22 * math.sin(a))
        drip(R, x, z, 4 if k % 2 else 3)
    for k in range(12):
        a = math.radians(30 * k + 15)
        x, z = round(M + 30 * math.cos(a)), round(M + 30 * math.sin(a))
        y = floor_y(R, x, z)
        if y: light(R, x, y + 1, z)
    veins(R, 0, S)
    R.door("south", M, 1, main=True)
    return R


# ---- ports from WDA's mechanical nest and foundry ---------------------------------------------------------------------------------------
def magnet_remap(n, p, x, y, z):
    """WDA's mechanical nest and foundry as the magnet works: mud brick becomes galena brick, prismarine packed galena, deepslate the cave's
    galena, copper the works' scrap and plate (rusty where it was oxidised), obsidian and nether brick galena; its wool and leaves are gone."""
    s = n.split(":")[-1]
    if s == "mud_bricks": return (X + "galena_bricks", {})
    if s.startswith("mud_brick_"): return (X + "galena_brick_" + s[len("mud_brick_"):], p)
    if s in ("dark_prismarine", "prismarine", "prismarine_bricks"): return (X + "packed_galena", {})
    if s.startswith("dark_prismarine_") or s.startswith("prismarine_"): return (X + "galena_" + s.split("_")[-1], p) if s.split("_")[-1] in ("stairs", "slab") else (X + "galena_wall", p)
    if s in ("cobbled_deepslate", "deepslate", "obsidian", "crying_obsidian", "nether_bricks", "polished_blackstone_bricks", "blackstone"): return (GAL, {})
    if s.startswith(("cobbled_deepslate_", "nether_brick_", "polished_blackstone_brick_")):
        tail = s.split("_")[-1]
        return (X + ("galena_" + tail if tail in ("stairs", "slab", "wall") else "galena"), p if tail in ("stairs", "slab", "wall") else {})
    if "copper" in s:
        rusty = "oxidized" in s or "weathered" in s
        if s.endswith("_slab"): return (X + "galena_brick_slab", p)
        if s.endswith("_stairs"): return (X + "galena_brick_stairs", p)
        if s.endswith(("door", "trapdoor", "bulb", "grate")): return (n, p)
        return (X + ("rusty_scrap_metal_plate" if rusty else "scrap_metal_plate"), {})
    if s.endswith("_wool"): return (X + "packed_galena", {})
    if s.endswith("_leaves") or s in ("moss_block", "moss_carpet", "vine", "azalea", "flowering_azalea"): return None
    if s == "lava": return (n, p)
    return (n, p)


PORTS = {
    "gear_crossing": WDA + "mechanical_nest/mechanical_nest_crossing_6.nbt",
    "winding_crossing": WDA + "mechanical_nest/mechanical_nest_crossing_9.nbt",
    "nest_heart": WDA + "mechanical_nest/mechanical_nest_start_0.nbt",
    "spindle_tower": WDA + "mechanical_nest/mechanical_nest_crossing_10.nbt",
    "engine_bridge": WDA + "mechanical_nest/mechanical_nest_bridge_11_special.nbt",
    "foundry_crossing": WDA + "foundry/foundry_corridor_crossing_2.nbt",
}


def trim_box(path):
    import room_check as rc
    size, g, _, _, _ = rc.load(os.path.join(DP.REFS, path))
    ys = [p[1] for p in g]
    return (0, 0, 0, size[0] - 1, min(size[1] - 1, max(ys) + 1), size[2] - 1)


def ported(name):
    path = PORTS[name]
    p = DP.Port(path, abs(hash(name)) % 10000, MAG, remap=magnet_remap, box=trim_box(path))
    R = p.room
    p.seal(MAG.wall)
    for d in DP.second_door(p, p.doorways_from_jigsaws()): DP.door_through(R, *d)
    DP.finish(R, name)
    return R


ROOMS = {"field_hollow": field_hollow, "lodestone_geode": lodestone_geode, "iron_arches": iron_arches, "coil_works": coil_works, "ore_lift": ore_lift,
         "compass_chamber": compass_chamber, "ore_pocket": ore_pocket, "boss_arena_b": polar_rift}
CHECK = {"boss_arena_b": dict(max_open=1.0, min_reach=0.8, show=("flat",))}


def make(name, draft=None):
    if name in PORTS: R = ported(name); chk = dict(max_open=0.35 if name == "foundry_crossing" else 0.3)      # the foundry's crossing is one great hall
    else: R = ROOMS[name](0); chk = {"max_open": 0.3, **CHECK.get(name, {})}
    joinery(R)
    auto_markers(R)
    check(R, name, **chk)
    R.write(FOLDER, name, path=os.path.join(draft, name + ".nbt") if draft else None)
    return R


if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="*"); a.add_argument("--draft"); a.add_argument("--keep-going", action="store_true")
    o = a.parse_args()
    if o.draft: os.makedirs(o.draft, exist_ok=True)
    bad = []
    for name in (o.rooms or list(ROOMS) + list(PORTS)):
        try: make(name, o.draft)
        except SystemExit as e:
            if not o.keep_going: raise
            print(f"!! {name}: {str(e)[-700:]}"); bad.append(name)
    if bad: raise SystemExit(f"failed: {bad}")
