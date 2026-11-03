"""Ancient Keep rooms, round 5 (docs/delve/archaion.md): rooms built round timber and stone the way Archaion's library is, storeys of dark-oak
decks on posts with stair brackets, shelving and goods between pillars, and stairs as the feature, not a corner afterthought.

    python3 tools/make_keep_rooms_3.py [room ...] [--draft DIR]      (from GroidWorld/)

Each room is placed by hand: every deck, stair, post and prop at the coordinates below. Variants keep the structure (doors, decks, stairs) and
change the dressing: sculk, rubble, which lights burn, what is stored where.
"""
import argparse, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_decor as dec
from make_keep_rooms import room, pillar, wall_rhythm, runner, parapet, sculk, goods, post, rail, fire_trap, dart_trap, spikes, effigy, \
    BRICK, TILE, TRIM, PILLAR, FOLDER, RUBBLE, LM
from delve_kit import check, auto_markers, G

WALL = G + "reinforced_polished_deepslate_wall"
SUP = "supplementaries:"
FD = "farmersdelight:"
GY = "graveyard:"
OAK = "dark_oak_planks"


# ---- timber parts (the library's joinery) ----------------------------------------------------------------
def deck(R, x0, z0, x1, z1, y, posts=4, fence=True, gaps=(), top=OAK):
    """A dark-oak deck at y (walked on at y+1) over open floor: planks, posts down to the floor at its open corners and every {posts} along
    its open edges, a stair bracket under the edge beside each post, a fence rail where it drops away (not at {gaps})."""
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            R.set(x, y, z, top)
    edge = []
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if not (x in (x0, x1) or z in (z0, z1)): continue
            out = [(dx, dz) for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)) if not (x0 <= x + dx <= x1 and z0 <= z + dz <= z1)
                   and R.is_air(x + dx, y, z + dz) and R.is_air(x + dx, y - 1, z + dz)]
            if not out: continue
            edge.append((x, z))
            along = (x - x0) if z in (z0, z1) and x not in (x0, x1) else (z - z0)
            corner = x in (x0, x1) and z in (z0, z1)
            if posts and (corner or along % posts == 0) and R.is_air(x, y - 1, z):
                yb = y - 1
                while yb > 0 and R.is_air(x, yb - 1, z): yb -= 1
                for yy in range(yb, y): R.set(x, yy, z, "dark_oak_log", axis="y")
                for dx, dz in out:
                    if R.is_air(x + dx, y - 1, z + dz):
                        R.set(x + dx, y - 1, z + dz, "dark_oak_stairs", facing={(1, 0): "west", (-1, 0): "east", (0, 1): "north", (0, -1): "south"}[(dx, dz)], half="top")
    if fence: rail(R, [c for c in edge if c not in set(gaps)], y + 1)


def shelves(R, cells, y0, y1, chiseled_every=3):
    """Shelving: bookshelves from y0 to y1 at [(x, z), ...], a chiseled shelf now and then."""
    for i, (x, z) in enumerate(cells):
        for y in range(y0, y1 + 1):
            if R.is_air(x, y, z): R.set(x, y, z, "bookshelf" if (i + y) % chiseled_every else "chiseled_bookshelf")


def bench(R, x, y, z, facing):
    R.set(x, y, z, "dark_oak_stairs", facing=facing, half="bottom")


def lamp_post(R, x, y, z, h=2):
    """A soul lantern on a short reinforced post (a free-standing light on a floor or deck)."""
    for k in range(h): R.set(x, y + k, z, WALL)
    R.set(x, y + h, z, "soul_lantern")


def chandelier(R, x, top, z, length):
    """A ring of soul lanterns hung from the vault on chains: one central chain, four short arms."""
    for i in range(length): R.set(x, top - i, z, G + "reinforced_chain", axis="y")
    y = top - length
    R.set(x, y, z, "chiseled_deepslate")
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        R.set(x + dx, y, z + dz, "deepslate_tile_slab", type="top")
        R.set(x + dx, y - 1, z + dz, "soul_lantern", hanging="true")


# ---- the rooms ---------------------------------------------------------------------------------------------
def library_wing(v=0):
    """The Library Wing (vertical): a three-storey stack of the keep's books round an open well. A ground floor of shelf islands and reading
    tables; a timber gallery four deep round all four walls at +7, reached by a flight up the west side of the well; a second, narrower
    gallery at +14 reached by a flight from the north gallery down the east side; a chandelier in the well. Doors: the ground (south), the
    first gallery (west), the top gallery (north). Variant b: the sculk has risen up the well and the north shelves have fallen into a heap."""
    R = room(23, 24, 23, 931, v, 1, 22)
    g1, g2 = 8, 15
    # the galleries: four deep at +7, three deep at +14, each a timber deck on posts
    for (a, b, c, d) in ((1, 1, 21, 4), (1, 18, 21, 21), (1, 5, 4, 17), (18, 5, 21, 17)):
        deck(R, a, b, c, d, g1, posts=4, fence=False)
    for (a, b, c, d) in ((1, 1, 21, 3), (1, 19, 21, 21), (1, 4, 3, 18), (19, 4, 21, 18)):
        deck(R, a, b, c, d, g2, posts=5, fence=False)
    deck(R, 5, 8, 6, 9, g1, fence=False)                                   # the first flight's landing
    deck(R, 16, 12, 18, 13, g2, fence=False)                               # the second's
    R.flight(5, 16, "north", 1, g1, width=2, solid=False, name="dark_oak_stairs")
    R.flight(17, 5, "south", g1, g2, width=2, solid=False, name="dark_oak_stairs")
    # rails round the well at both galleries, open where the flights arrive
    well1 = [(x, 5) for x in range(5, 18)] + [(x, 17) for x in range(5, 18)] + [(5, z) for z in range(10, 17)] + [(17, z) for z in range(6, 17)] + [(7, 8), (7, 9), (5, 7), (6, 7)]
    rail(R, [c for c in well1 if R.is_air(c[0], g1 + 1, c[1]) and not R.is_air(c[0], g1, c[1]) and c not in ((16, 5), (17, 5))], g1 + 1)
    rail(R, [(x, z) for x in range(4, 19) for z in (4, 18)] + [(4, z) for z in range(5, 18)] + [(18, z) for z in range(5, 12)] + [(16, 14), (17, 14), (18, 14)], g2 + 1)
    # wall shelving between pillars on every storey
    wall_rhythm(R, 1, 22, step=4, lamps=2, skip=[(11, 21), (1, 11), (11, 1)])
    for y0, y1 in ((2, 6), (9, 13), (16, 20)):
        cells = [(x, z) for x in range(2, 21) for z in (1, 21)] + [(x, z) for z in range(2, 21) for x in (1, 21)]
        shelves(R, [c for c in cells if not any(abs(c[0] - a) + abs(c[1] - b) <= 2 for a, b in ((11, 21), (1, 11), (11, 1)))], y0, y1 - (1 if y0 > 2 else 0))
    # ground: shelf islands (cover) and reading tables
    for (x0, z0, x1, z1) in ((8, 8, 8, 11), (14, 12, 14, 15)):
        shelves(R, [(x, z) for x in range(x0, x1 + 1) for z in range(z0, z1 + 1)], 2, 4 if v == 0 else 3)
        R.set(x0, 5 if v == 0 else 4, z0, "candle", candles=3, lit="true")
    for (x, z) in ((11, 8), (11, 14)):
        R.set(x, 2, z, "dark_oak_fence"); R.set(x + 1, 2, z, "dark_oak_fence"); R.set(x, 3, z, "dark_oak_slab", type="bottom"); R.set(x + 1, 3, z, "dark_oak_slab", type="bottom")
        bench(R, x, 2, z - 1, "south"); bench(R, x + 1, 2, z + 1, "north")
    R.set(10, 2, 12, "lectern", facing="east"); R.set(12, 2, 10, "lectern", facing="south")
    runner(R, 7, 6, 15, 16, 1)
    # the upper storeys: tables and lecterns on the galleries
    for (x, y, z, f) in ((2, g1 + 1, 8, "east"), (20, g1 + 1, 15, "west"), (8, g2 + 1, 2, "south"), (14, g2 + 1, 20, "north")):
        R.set(x, y, z, "lectern", facing=f)
    for (x, z) in ((3, 19), (19, 3)):
        R.set(x, g1 + 1, z, "dark_oak_fence"); R.set(x, g1 + 2, z, "dark_oak_pressure_plate")
    chandelier(R, 11, 22, 11, 6)
    for (x, y, z, k) in ((2, g1 + 1, 20, "crate"), (20, g1 + 1, 20, "crate"), (2, g2 + 1, 2, "barrel"), (20, 2, 2, "barrel")):   # book crates, ink barrels
        goods(R, x, y, z, k)
    dec.prop(R, 3, g1 + 1, 2, SUP + "book_pile", facing="north"); dec.prop(R, 19, g2 + 1, 20, SUP + "book_pile", facing="west")
    dec.prop(R, 2, 2, 19, SUP + "globe", facing="east"); dec.hourglass(R, 20, g2 + 1, 4); dec.candles(R, 19, g1 + 1, 2, 4)
    dec.holder(R, 2, g2 + 1, 10); dec.web(R, 21, 22, 21); dec.web(R, 1, 22, 1); dec.web(R, 1, 7, 21)
    if v == 1:
        sculk(R, [(x, z) for x in range(6, 17) for z in range(6, 17) if (x * 7 + z * 3) % 5 < 3], 1)
        for (x, z) in ((7, 18), (9, 18), (10, 19), (12, 18)): R.set(x, g1 + 1, z, "bookshelf")      # shelves come down onto the south gallery
        R.set(11, 2, 11, "sculk_catalyst", bloom="false")
    for (x, y, z, w) in ((11, 2, 5, "slated"), (6, 2, 12, "wight"), (16, 2, 9, "wight"), (3, g1 + 1, 14, "brave"), (19, g1 + 1, 9, "brave"),
                         (11, g1 + 1, 19, "grimoray"), (11, g2 + 1, 20, "haunter"), (2, g2 + 1, 14, "grimoray")):
        R.marker(x, y, z, w)
    R.door("south", 11, 1); R.door("west", 11, g1); R.door("north", 11, g2)
    return R


def bell_tower(v=0):
    """The Bell Tower (vertical): a tall square shaft of the keep with a timber stair climbing it in switchbacks, landing to landing round the
    walls, to a bell loft under the vault where the keep's bell hangs on a beam. Each landing is a small deck with a store of goods; arrow
    slits light it. Doors: the foot (south), the third landing (east), the bell loft (north). Variant b: the bell has fallen to the foot and the
    upper slits are boarded."""
    R = room(15, 32, 15, 932, v, 1, 30)
    # landings: (deck box, height)
    L = [((1, 1, 4, 4), 7), ((10, 1, 13, 4), 13), ((10, 10, 13, 13), 19), ((1, 10, 4, 13), 25)]
    for (a, b, c, d), y in L: deck(R, a, b, c, d, y, posts=3, fence=False)
    R.flight(2, 11, "north", 1, 7, width=2, solid=False, name="dark_oak_stairs")          # foot -> landing 1 (NW), up the west wall
    R.flight(5, 2, "east", 7, 13, width=2, solid=False, name="dark_oak_stairs")           # -> landing 2 (NE), along the north wall
    R.flight(12, 5, "south", 13, 19, width=2, solid=False, name="dark_oak_stairs")        # -> landing 3 (SE)
    R.flight(9, 12, "west", 19, 25, width=2, solid=False, name="dark_oak_stairs")         # -> landing 4 (SW)
    # the bell loft: a deck across the north half at +27, a ladder from landing 4 up the west wall
    deck(R, 1, 1, 13, 6, 27, posts=0, fence=False)
    for y in range(26, 28): R.air(2, y, 7); R.air(2, y, 8)
    R.ladder(1, 9, 25, 27, "east")
    R.air(1, 27, 9); R.air(1, 28, 9)
    # the bell on a beam across the loft (or fallen at the foot)
    for x in range(4, 11): R.set(x, 30, 4, "dark_oak_log", axis="x")
    if v == 0:
        R.set(7, 29, 4, "bell", attachment="ceiling", facing="north")
    else:
        R.set(7, 2, 7, "bell", attachment="floor", facing="north"); R.set(6, 2, 8, "cracked_deepslate_bricks"); R.set(8, 2, 6, "cobbled_deepslate")
    for y in range(29, 13, -1): R.set(7, y, 9, "chain", axis="y") if v == 0 and y > 14 else None
    # rails along every landing's drop and the loft's edge
    for (a, b, c, d), y in L:
        rail(R, [(x, z) for x in range(a, c + 1) for z in range(b, d + 1) if (x in (a, c) or z in (b, d)) and 5 <= x <= 9 or 5 <= z <= 9], y + 1)
    rail(R, [(x, 6) for x in range(3, 14)], 28)
    wall_rhythm(R, 1, 30, step=4, lamps=3, skip=[(7, 13), (13, 9), (7, 1)])
    for (x, y, z) in ((0, 10, 7), (14, 16, 7), (7, 22, 14), (0, 22, 7), (7, 29, 0)):
        if 0 < y < 31: R.set(x, y, z, "air" if v == 0 or y < 20 else "dark_oak_planks"); R.set(x, y + 1, z, "air" if v == 0 or y < 20 else "dark_oak_planks")
    for (x, y, z, k) in ((1, 8, 1, "barrel"), (13, 14, 1, "crate"), (13, 20, 13, "barrel")):          # oil for the bell's hinge, spare rope
        goods(R, x, y, z, k)
    dec.prop(R, 12, 28, 5, SUP + "cracked_bell") if v == 1 else dec.candles(R, 12, 28, 5, 2)
    dec.web(R, 13, 30, 13); dec.web(R, 1, 18, 13); dec.sack(R, 2, 8, 2); dec.urn(R, 12, 14, 3); dec.holder(R, 12, 20, 12)
    for (x, y, z, w) in ((4, 2, 7, "slated"), (10, 2, 10, "wight"), (2, 8, 3, "brave"), (12, 14, 3, "grimoray"), (12, 20, 12, "brave"), (3, 26, 12, "haunter"),
                         (10, 28, 3, "grimoray")):
        R.marker(x, y, z, w)
    R.door("south", 7, 1); R.door("east", 12, 19); R.door("north", 7, 27)
    return R


def cistern_undercroft(v=0):
    """The Cistern Undercroft (a miniboss arena): the keep's great cistern, a low vaulted hall flooded a block deep between massive square
    piers, crossed by raised causeways two blocks above the water that meet at a round dais in the middle; galleries along the west and east
    walls three up, stairs down to the causeways at their ends. The fight is on the dais and causeways; the water slows whoever falls in.
    Doors: west and east (the galleries), south (a causeway). Variant b: the water has drained to mud and sculk."""
    R = room(33, 14, 29, 933, v, 1, 12)
    for x in range(1, 32):
        for z in range(1, 28):
            R.set(x, 1, z, "mud" if v == 1 else "deepslate_tiles"); R.set(x, 2, z, "water" if v == 0 else "air")
    if v == 1: sculk(R, [(x, z) for x in range(2, 31) for z in range(2, 27) if (x * 5 + z * 3) % 7 < 2], 1)
    cy = 4                                                                                   # causeway top
    for (x0, z0, x1, z1) in ((6, 13, 26, 15), (15, 3, 17, 25)):
        R.platform(x0, z0, x1, z1, cy, top=TILE, base=BRICK, rail=False)
    for x in range(13, 20):
        for z in range(11, 18):
            if (x - 16) ** 2 + (z - 14) ** 2 <= 10: R.platform(x, z, x, z, cy + 1, top="polished_deepslate", base=BRICK, rail=False)
    runner(R, 14, 12, 18, 16, cy + 1, edge="polished_deepslate", cross="chiseled_deepslate")
    for k in (-1, 0, 1):                                                                    # a step up onto the dais from each causeway arm
        R.stairs(12, cy + 1, 14 + k, "east"); R.stairs(20, cy + 1, 14 + k, "west")
        R.stairs(16 + k, cy + 1, 10, "south"); R.stairs(16 + k, cy + 1, 18, "north")
    # piers: 2x2 every six, from the water to the vault
    for x in (4, 10, 22, 28):
        for z in (5, 11, 18, 24):
            if 13 <= z <= 15 or (15 <= x <= 17): continue
            for dx in (0, 1):
                for dz in (0, 1):
                    for y in range(2, 13): R.set(x + dx, y, z + dz, BRICK[0][0] if (y + dx) % 4 else "polished_deepslate")
            R.set(x, 5, z, G + "soul_lamp")
    # side galleries at +5 along west and east walls, down to the causeway ends by stairs
    gy = 6
    R.platform(1, 2, 3, 26, gy, top="polished_deepslate", base=BRICK, rail=False)
    R.platform(29, 2, 31, 26, gy, top="polished_deepslate", base=BRICK, rail=False)
    parapet(R, [(4, z) for z in range(2, 27) if z not in (13, 14, 15)], gy + 1)
    parapet(R, [(28, z) for z in range(2, 27) if z not in (13, 14, 15)], gy + 1)
    for z in (13, 14, 15):
        R.stairs(4, gy, z, "west"); R.stairs(5, cy + 1, z, "west"); R.set(4, gy - 1, z, BRICK[0][0])
        R.stairs(28, gy, z, "east"); R.stairs(27, cy + 1, z, "east"); R.set(28, gy - 1, z, BRICK[0][0])
    # the south causeway meets the door raised a step
    for x in (15, 16, 17):
        for z in (26, 27): R.platform(x, z, x, z, cy, top=TILE, base=BRICK, rail=False)
    # chains and lanterns over the dais; drowned goods; candles on the gallery
    for (x, z) in ((12, 9), (20, 9), (12, 19), (20, 19)): R.hang(x, 12, z, 3)
    R.set(16, cy + 2, 14, "chiseled_deepslate"); R.set(16, cy + 3, 14, "soul_lantern")
    if v == 1:                                                                               # barrels left rotting in the drained cistern
        for (x, z) in ((7, 3), (25, 25), (8, 24)): goods(R, x, 2, z, "barrel")
    for z in (4, 9, 20, 24):
        dec.candles(R, 2, gy + 1, z, 3); dec.candles(R, 30, gy + 1, z + 1, 2)
    dec.urn(R, 3, gy + 1, 2); dec.sack(R, 29, gy + 1, 26); dec.crates(R, 1, gy + 1, 26, 2); dec.crates(R, 31, gy + 1, 2, 2)
    dec.web(R, 1, 12, 1); dec.web(R, 31, 12, 27)
    for (x, y, z, w) in ((16, cy + 2, 12, "sentinel"), (9, cy + 1, 14, "slated"), (23, cy + 1, 14, "slated"), (16, cy + 1, 6, "wight"), (16, cy + 1, 22, "wight"),
                         (2, gy + 1, 7, "grimoray"), (30, gy + 1, 21, "grimoray"), (2, gy + 1, 21, "brave"), (30, gy + 1, 7, "haunter")):
        R.marker(x, y, z, w)
    R.door("west", 14, gy); R.door("east", 14, gy); R.door("south", 16, cy)
    return R


def throne_hall(v=0):
    """The Throne Hall (a miniboss arena): the keep-lord's hall. A long nave of tile between two colonnades, aisles behind them raised two
    steps; at the north a dais of three terraces under a canopy of dark oak, the throne on top flanked by soul braziers; over the south door a
    minstrels' gallery on posts with a stair up each side; banners between the columns. Doors: south (the nave), west and east (the aisles).
    Variant b: the throne is overturned and sculk has taken the dais."""
    R = room(27, 16, 37, 934, v, 1, 14)
    ay = 2                                                                                    # aisle floor
    R.platform(1, 1, 6, 35, ay, top=TILE, rail=False); R.platform(20, 1, 25, 35, ay, top=TILE, rail=False)
    for z in range(4, 34, 4):
        for x in (7, 19):
            pillar(R, x, z, ay if R.get(x, ay, z) != "minecraft:air" else 2, 14, lamp=(z % 8 == 0))
        for x in (7, 19):
            for zz in (z + 1, z + 2, z + 3):
                if zz < 34 and zz not in (18,): R.stairs(x, 2, zz, "east" if x == 7 else "west")
    runner(R, 10, 3, 16, 33, 1)
    # the dais: three terraces at the north end
    for k, (x0, z0, x1, z1) in enumerate(((8, 1, 18, 7), (9, 1, 17, 5), (11, 1, 15, 3))):
        R.platform(x0, z0, x1, z1, 2 + k, top="polished_deepslate" if k < 2 else "chiseled_deepslate", base=BRICK, rail=False)
    for k, z in enumerate((8, 6, 4)):
        for x in range(12, 15): R.stairs(x, 2 + k, z, "south")
    if v == 0:
        R.set(13, 5, 2, "dark_oak_stairs", facing="south"); R.set(12, 5, 2, "dark_oak_fence"); R.set(14, 5, 2, "dark_oak_fence")
        R.set(13, 6, 1, "dark_oak_planks"); R.set(13, 7, 1, "chiseled_deepslate")
    else:
        R.set(12, 5, 3, "dark_oak_stairs", facing="east", half="top"); sculk(R, [(x, z) for x in range(11, 16) for z in range(1, 4)], 4)   # over the top terrace, not its steps
    for (x, z) in ((10, 2), (16, 2)): R.set(x, 5, z, "soul_campfire", lit="true" if v == 0 else "false", facing="south")
    for x in range(9, 18): R.set(x, 10, 1, "dark_oak_slab", type="top"); R.set(x, 10, 2, "dark_oak_slab", type="top") if x in (9, 17) else None
    for x in (9, 17): post(R, x, 3, 5, 9, brackets=("south",))
    for x in range(9, 18): R.set(x, 10, 3, "dark_oak_slab", type="top")
    # the minstrels' gallery over the south door
    gy = 7
    deck(R, 8, 31, 18, 35, gy, posts=5, fence=False)
    rail(R, [(x, 31) for x in range(8, 19)], gy + 1)
    R.flight(6, 28, "south", ay, gy, width=1, solid=True, name="deepslate_tile_stairs")
    R.flight(20, 28, "south", ay, gy, width=1, solid=True, name="deepslate_tile_stairs")
    # banners and goods
    for z in (6, 14, 22, 30):
        dec.banner(R, 1, 6, z, "east", "black"); dec.banner(R, 25, 6, z, "west", "black")
    for (x, z, k) in ((2, 3, "barrel"), (24, 3, "barrel"), (2, 34, "crate"), (24, 34, "crate")): goods(R, x, ay + 1, z, k)   # wine by the dais, stores by the door
    for z in (10, 20, 26): R.set(4, ay + 1, z, "dark_oak_stairs", facing="east"); R.set(22, ay + 1, z, "dark_oak_stairs", facing="west")
    for z in (11, 21): table_cells = [(3, z), (3, z + 1)]; [R.set(3, ay + 1, zz, "dark_oak_slab", type="top") for (_, zz) in table_cells]
    for (x, z) in ((13, 12), (13, 24)): R.hang(x, 14, z, 4)
    dec.candles(R, 3, ay + 2, 11, 3); dec.candles(R, 23, ay + 1, 21, 2); dec.goblet(R, 3, ay + 2, 12); dec.holder(R, 11, 4, 2); dec.holder(R, 15, 4, 2)
    dec.web(R, 1, 14, 1); dec.web(R, 25, 14, 1); dec.urn(R, 9, gy + 1, 34); dec.sack(R, 17, gy + 1, 34)
    wall_rhythm(R, ay, 14, step=6, lamps=2, skip=[(13, 35), (1, 18), (25, 18), (13, 1)])
    for (x, y, z, w) in ((13, 6, 3, "sentinel"), (11, 2, 12, "slated"), (15, 2, 22, "slated"), (3, 3, 8, "wight"), (23, 3, 16, "wight"), (3, 3, 26, "brave"),
                         (23, 3, 30, "brave"), (11, gy + 1, 33, "grimoray"), (15, gy + 1, 33, "grimoray"), (13, 2, 28, "haunter")):
        R.marker(x, y, z, w)
    R.door("south", 13, 1); R.door("west", 18, ay); R.door("east", 18, ay)
    return R


def siege_gallery(v=0):
    """The Siege Gallery (a miniboss arena, a big fight): where the keep's garrison held its inner court. A long floor of worn tile with
    barricades of crates and timber (the cover), firing steps along the north and south walls five up behind parapets, and two timber
    bridges crossing the court between them, so the fight is fought on two levels. A flight up to each step at opposite ends. Doors: west and
    east (the court), north (the north step). Variant b: one bridge has a cannon on it and the barricades have been pushed to the east end."""
    R = room(39, 13, 25, 941, v, 1, 11)
    sy = 5
    R.platform(1, 1, 37, 5, sy, top="polished_deepslate", base=BRICK, rail=False)
    R.platform(1, 19, 37, 23, sy, top="polished_deepslate", base=BRICK, rail=False)
    R.flight(2, 9, "north", 1, sy, width=2)                                                  # up to the north step at the west end
    R.flight(36, 15, "south", 1, sy, width=2)                                                # up to the south step at the east end
    for x in (12, 13, 14, 24, 25, 26): R.set(x, sy, 5, "polished_deepslate"); R.set(x, sy, 19, "polished_deepslate")
    deck(R, 12, 6, 14, 18, sy, posts=4)
    deck(R, 24, 6, 26, 18, sy, posts=4)
    gaps = set(range(12, 15)) | set(range(24, 27))
    parapet(R, [(x, 5) for x in range(1, 38) if x not in gaps and x not in (2, 3)], sy + 1)
    parapet(R, [(x, 19) for x in range(1, 38) if x not in gaps and x not in (35, 36)], sy + 1)
    runner(R, 5, 9, 33, 15, 1)
    # barricades: crates behind timber, one per bay, staggered so the court has lanes but no clear line
    bar = ((7, 11), (19, 8), (19, 16), (31, 12)) if v == 0 else ((28, 9), (31, 12), (28, 15), (33, 16))
    for (x, z) in bar:
        for dz in (0, 1, 2):
            R.set(x, 2, z + dz, "dark_oak_planks"); R.set(x, 3, z + dz, "dark_oak_trapdoor", half="bottom", facing="west", open="false")
        R.set(x + 1, 2, z, "barrel", facing="up"); R.set(x - 1, 2, z + 2, "dark_oak_fence")
    for (x, z) in ((10, 12), (29, 12)) if v == 0 else ((10, 12),):
        R.set(x, 2, z, "hay_block"); R.set(x, 3, z, "target")                                 # the archers' butts
    if v == 1:
        dec.prop(R, 25, sy + 1, 12, SUP + "cannon", facing="north")
        dec.prop(R, 25, sy + 1, 14, SUP + "cannonball")
    # arrows and bolts stored on the steps, a brazier at each end of each step
    for (x, z) in ((6, 2), (18, 2), (30, 2), (8, 22), (20, 22), (32, 22)): goods(R, x, sy + 1, z, "barrel")
    for (x, z) in ((1, 3), (37, 3), (1, 21), (37, 21)): R.set(x, sy + 1, z, "soul_campfire", lit="true", facing="south")
    wall_rhythm(R, sy, 11, step=6, lamps=2, skip=[(1, 12), (37, 12), (19, 1)])
    for (x, z) in ((7, 12), (19, 12), (31, 12)): R.hang(x, 11, z, 3)
    dec.banner(R, 19, 8, 1, "south", "black") if R.is_air(19, 8, 1) else None
    dec.sack(R, 7, 2, 10); dec.sack(R, 31, 2, 14); dec.web(R, 1, 11, 12); dec.web(R, 37, 11, 12)
    for (x, y, z, w) in ((19, 2, 12, "sentinel"), (9, 2, 9, "slated"), (29, 2, 15, "slated"), (13, sy + 1, 12, "wight"), (25, sy + 1, 12, "wight"),
                         (8, sy + 1, 3, "grimoray"), (30, sy + 1, 21, "grimoray"), (24, sy + 1, 3, "brave"), (14, sy + 1, 21, "brave"), (4, 2, 18, "haunter")):
        R.marker(x, y, z, w)
    R.door("west", 12, 1); R.door("east", 12, 1); R.door("north", 19, sy)
    return R


def crusher_hall(v=0):
    """The Crusher Hall (a trap room): a lane between two raised walks. Pistons set in the lane's side walls shove whoever is in the lane on a
    pulse, toward spike plates set in the floor; swinging axes hang over the lane's middle; the walks are safe but darts fire along them from
    the end walls. A flight up from the lane onto each walk, at opposite ends. Doors: south and north (the lane), east (the east walk).
    Variant b: the pistons fire in pairs and the spikes are set the other way."""
    R = room(15, 12, 29, 942, v, 1, 10)
    wy = 4
    R.platform(1, 1, 4, 27, wy, top="polished_deepslate", base=BRICK, rail=False)
    R.platform(10, 1, 13, 27, wy, top="polished_deepslate", base=BRICK, rail=False)
    R.flight(4, 4, "west", 1, wy, width=2)                                                    # lane -> west walk, south end
    R.flight(10, 23, "east", 1, wy, width=2)                                                  # lane -> east walk, north end
    parapet(R, [(4, z) for z in range(1, 28) if z not in (3, 4, 5, 6)], wy + 1)
    parapet(R, [(10, z) for z in range(1, 28) if z not in (22, 23, 24, 25)], wy + 1)
    for i, z in enumerate((8, 12, 16, 20)):                                                   # pistons in the west lane wall, pulse cell behind
        R.set(4, 2, z, "piston", facing="east", extended="false"); R.pulse(3, 2, z, 50, (i * 25 if v == 0 else (i // 2) * 25) % 50, 6)
    for i, z in enumerate((10, 14, 18)):
        R.set(10, 2, z, "piston", facing="west", extended="false"); R.pulse(11, 2, z, 50, (i * 25 + 12) % 50, 6)
    for z in range(7, 22):                                                                    # spike plates against the far side of each shove
        for x in (5, 9):
            if (z + (x == 9) + v) % 2 == 0: spikes(R, x, 1, z, step=True)
    for z in (11, 15, 19): R.set(7, 10, z, LM + "swinging_axe")
    dart_trap(R, 2, wy + 2, 1, "south", every=60, phase=0); dart_trap(R, 12, wy + 2, 27, "north", every=60, phase=30)
    wall_rhythm(R, wy, 10, step=4, lamps=2, skip=[(7, 1), (7, 27), (13, 14)])
    for z in (6, 24): R.hang(7, 10, z, 2)
    goods(R, 1, wy + 1, 27, "barrel"); goods(R, 13, wy + 1, 1, "crate")                       # the walks' ends: the trap-keepers' stores
    dec.skulls(R, 6, 2, 25); dec.bones(R, 8, 2, 3); dec.candles(R, 1, wy + 1, 14, 2); dec.candles(R, 13, wy + 1, 8, 3); dec.web(R, 1, 10, 1)
    for (x, y, z, w) in ((7, 2, 3, "slated"), (7, 2, 25, "slated"), (2, wy + 1, 12, "grimoray"), (12, wy + 1, 16, "grimoray"), (2, wy + 1, 22, "brave"),
                         (12, wy + 1, 6, "wight")):
        R.marker(x, y, z, w)
    R.door("south", 7, 1); R.door("north", 7, 1); R.door("east", 14, wy)
    return R


def collapsed_floor(v=0):
    """The Collapsed Floor (a trap room): a guardroom over an undercroft whose floor has already given way in the middle. The upper floor is a
    ring of tile round the hole; while the room is fought it keeps cracking and falling, piece by piece, dropping whoever stands there into the
    undercroft's wine racks and puddles below. A stair in the south-west corner climbs back up. Doors: west and east (the upper floor), south
    (the undercroft). Variant b: the undercroft is flooded a block deep and the guardroom's cots are gone."""
    R = room(21, 15, 21, 943, v, 1, 13)
    fy = 7
    R.floor(1, 1, 19, 19, fy)
    for x in range(1, 20):
        for z in range(1, 20):
            for y in range(fy + 1, 14): R.air(x, y, z)
    for x in range(8, 13):                                                                     # the hole, its edge ragged
        for z in range(8, 13): R.air(x, fy, z)
    for (x, z) in ((7, 9), (13, 11), (10, 7), (11, 13), (7, 11)): R.air(x, fy, z)
    for (x, z) in ((4, 4), (4, 16), (16, 4), (16, 16)): pillar(R, x, z, 2, fy - 1, lamp=True, cap=None)
    R.flight(2, 13, "north", 1, fy, width=2)                                                   # up the west wall from the undercroft
    for z in range(2, 7):
        for x in (2, 3): R.air(x, fy, z) if z >= 6 else None
    # the undercroft: wine racks along the walls, a rubble heap under the hole, puddles
    for x in range(6, 15):
        for z in (1, 19): R.set(x, 2, z, "barrel", facing="south" if z == 1 else "north"); R.set(x, 3, z, "barrel", facing="south" if z == 1 else "north") if x % 3 else None
    for (x, z, h) in ((10, 10, 2), (9, 10, 1), (11, 9, 1), (10, 11, 1), (12, 10, 1)):
        for y in range(2, 2 + h): R.mix(x, y, z, RUBBLE)
    if v == 1:
        for x in range(5, 16):
            for z in range(3, 18):
                if R.is_air(x, 2, z) and R.get(x, 1, z) != "minecraft:air": R.set(x, 2, z, "water")
    # crumbling cells in the upper ring, each falling on its own wave
    for i, (x, z) in enumerate(((7, 7), (13, 7), (13, 13), (7, 13), (10, 6), (14, 10), (10, 14), (6, 10))):
        R.event(x, fy, z, f"crumble r=1 depth=1 at={2 + i % 3}", base="deepslate_tiles")
    # the guardroom: cots along the north, a table, a weapons rack
    if v == 0:
        for x in (14, 16, 18): R.set(x, fy + 1, 2, "dark_oak_slab", type="bottom"); R.set(x, fy + 1, 3, "dark_oak_slab", type="bottom")
    R.set(16, fy + 1, 17, "dark_oak_fence"); R.set(17, fy + 1, 17, "dark_oak_fence"); R.set(16, fy + 2, 17, "dark_oak_slab", type="bottom"); R.set(17, fy + 2, 17, "dark_oak_slab", type="bottom")
    dec.candles(R, 16, fy + 3, 17, 2); dec.goblet(R, 17, fy + 3, 17)
    wall_rhythm(R, 1, 13, step=5, lamps=2, skip=[(1, 10), (19, 10), (10, 19)])
    R.hang(10, 13, 10, 4)
    dec.web(R, 1, 6, 1); dec.web(R, 19, 6, 19); dec.sack(R, 2, fy + 1, 18); dec.urn(R, 18, 2, 3)
    for (x, y, z, w) in ((4, fy + 1, 10, "slated"), (16, fy + 1, 10, "slated"), (10, fy + 1, 3, "brave"), (10, fy + 1, 17, "brave"), (6, 2, 6, "wight"),
                         (14, 2, 14, "haunter")):
        R.marker(x, y, z, w)
    R.door("west", 10, fy); R.door("east", 10, fy); R.door("south", 10, 1)
    return R


def buttery(v=0):
    """The Buttery (small and dense): the keep's kitchen and store. A hearth in the north wall under a hood of brick steps with a pot on the
    fire, worktables and cabinets round the walls, a long table down the middle, and a pantry loft over the south third on posts, its sacks
    and crates reached by a stair. Doors: west (the kitchen), east (the loft). Variant b: the fire is out, the table overturned."""
    R = room(15, 9, 13, 944, v, 1, 7)
    ly = 4
    deck(R, 1, 8, 13, 11, ly, posts=4)
    R.flight(9, 4, "south", 1, ly, width=2, solid=False, name="dark_oak_stairs")
    # the hearth: a recess in the north wall, a campfire, a hood of brick stairs, the pot hung over
    R.set(7, 2, 1, "campfire", lit=str(v == 0).lower(), facing="south")
    for x in (6, 8): R.set(x, 2, 1, "bricks"); R.set(x, 3, 1, "brick_stairs", facing="south", half="top")
    R.set(7, 4, 1, "bricks"); R.set(6, 4, 1, "brick_stairs", facing="east"); R.set(8, 4, 1, "brick_stairs", facing="west")
    for y in (5, 6, 7): R.set(7, y, 1, "bricks")
    R.set(7, 3, 1, FD + "cooking_pot", facing="south", support="none")                        # over the fire (optional: Farmer's Delight)
    # worktables and cabinets: along the west and east walls under the loft line
    for z in (2, 3, 5):
        R.set(1, 2, z, FD + "dark_oak_cabinet", facing="east", open="false"); R.set(13, 2, z, FD + "dark_oak_cabinet", facing="west", open="false")
    R.set(1, 2, 4, "smoker", facing="east", lit="false"); R.set(13, 2, 4, "crafting_table")
    R.set(1, 3, 2, FD + "cutting_board", facing="east")
    # the long table (on its side in b)
    if v == 0:
        for x in range(4, 9): R.set(x, 2, 5, "dark_oak_slab", type="top")
        for x in (4, 6, 8): R.stairs(x, 2, 4, "south", name="dark_oak_stairs"); R.stairs(x + 1, 2, 6, "north", name="dark_oak_stairs") if x < 8 else None
        dec.candles(R, 6, 3, 5, 3); dec.goblet(R, 5, 3, 5)
    else:
        for x in range(4, 9): R.set(x, 2, 5, "dark_oak_trapdoor", facing="north", half="bottom", open="true")
        R.stairs(5, 2, 4, "east", name="dark_oak_stairs")
    # the pantry loft: sacks, crates, a hanging ham or two (chains with lanterns kept out of it)
    for (x, z) in ((2, 11), (3, 11), (2, 10)): dec.sack(R, x, ly + 1, z)
    for (x, z) in ((12, 11), (12, 10), (5, 11)): R.set(x, ly + 1, z, FD + "potato_crate" if x == 12 else FD + "onion_crate")
    R.set(6, ly + 1, 11, FD + "rice_bag"); R.set(11, ly + 1, 11, "barrel", facing="up")
    # under the loft: barrels of ale
    for x in (2, 3, 4): R.set(x, 2, 11, "barrel", facing="north")
    R.hang(4, 7, 4, 1); R.hang(11, 7, 4, 1)
    dec.web(R, 13, 7, 1); dec.web(R, 1, 3, 11)
    for (x, y, z, w) in ((4, 2, 3, "slated"), (10, 2, 7, "slated"), (3, ly + 1, 9, "brave"), (10, ly + 1, 9, "wight")):
        R.marker(x, y, z, w)
    R.door("west", 4, 1); R.door("east", 10, ly)
    return R

def chart_room(v=0):
    """The Chart Room (small): where the keep's maps of the deep were kept. A cartography table under a hanging lantern in the middle, a globe,
    shelves of rolled charts along the walls, and a reading loft along the north wall on dark-oak posts, a stair up its west end, a lectern and
    a desk on it. Doors: south (the floor), north (the loft). Variant b: the charts are scattered and sculk has crept in under the loft."""
    R = room(13, 10, 15, 945, v, 1, 8)
    ly = 4
    deck(R, 1, 1, 11, 4, ly, posts=5)
    R.flight(2, 8, "north", 1, ly, width=2, solid=False, name="dark_oak_stairs")
    R.set(6, 2, 8, "cartography_table"); R.set(5, 2, 8, "dark_oak_stairs", facing="east"); R.set(7, 2, 9, "dark_oak_stairs", facing="north")
    R.set(6, 2, 9, "dark_oak_slab", type="top"); dec.prop(R, 6, 3, 9, SUP + "book_pile_horizontal", facing="north")   # the chart being read
    R.hang(6, 8, 8, 3)
    dec.prop(R, 10, 2, 12, SUP + "globe", facing="west")
    shelves(R, [(x, 13) for x in range(1, 12) if x not in (5, 6, 7)], 2, 4)
    shelves(R, [(11, z) for z in range(6, 13)], 2, 3)
    R.set(9, ly + 1, 2, "lectern", facing="south"); R.set(4, ly + 1, 2, "dark_oak_stairs", facing="south"); R.set(4, ly + 1, 1, "dark_oak_slab", type="top")
    dec.candles(R, 4, ly + 2, 1, 2); dec.prop(R, 6, ly + 1, 1, SUP + "book_pile", facing="south"); dec.hourglass(R, 8, ly + 1, 1)
    if v == 1:
        sculk(R, [(x, z) for x in range(3, 11) for z in range(1, 5)], 1)
        for (x, z) in ((3, 9), (8, 11), (9, 7)): R.set(x, 2, z, "white_carpet")
    else:
        for x in (5, 6, 7): R.set(x, 2, 13, "barrel", facing="north")
    wall_rhythm(R, 1, 8, step=4, lamps=2, skip=[(6, 13), (6, 1)])
    for (x, y, z, w) in ((3, 2, 11, "slated"), (9, 2, 6, "wight"), (2, ly + 1, 2, "brave"), (10, ly + 1, 3, "grimoray")):
        R.marker(x, y, z, w)
    R.door("south", 6, 1); R.door("north", 6, ly)
    return R


def reliquary_crypt(v=0):
    """The Reliquary Crypt (a miniboss arena): the keep's burial vault. A gallery runs round the room four up behind a parapet; four flights
    go down from it, one on each side, into a sunken crypt floor where the keep's dead lie in stone tombs in a ring round a raised reliquary of
    chiseled deepslate under a hanging lamp. Burial niches are cut into the gallery's base. Doors: north and south (the gallery), west (a
    passage straight onto the crypt floor). Variant b: the tombs have been broken open and bones spill across the floor."""
    R = room(21, 13, 21, 946, v, 1, 11)
    gy = 5
    for (a, b, c, d) in ((1, 1, 19, 3), (1, 17, 19, 19), (1, 4, 3, 16), (17, 4, 19, 16)):
        R.platform(a, b, c, d, gy, top="polished_deepslate", base=BRICK, rail=False)
    # flights down: each starts on the crypt floor and climbs to the gallery edge
    R.flight(9, 8, "north", 1, gy, width=2)          # up to the north gallery
    R.flight(11, 12, "south", 1, gy, width=2)        # up to the south gallery
    R.flight(8, 11, "west", 1, gy, width=2)          # up to the west gallery
    R.flight(12, 9, "east", 1, gy, width=2)          # up to the east gallery
    for (x, z) in ((9, 4), (10, 4), (11, 16), (10, 16), (4, 11), (4, 10), (16, 9), (16, 10)):     # the landing at each flight's head
        R.platform(x, z, x, z, gy, top="polished_deepslate", base=BRICK, rail=False)
    parapet(R, [(x, 4) for x in range(4, 17) if x not in (9, 10)] + [(x, 16) for x in range(4, 17) if x not in (10, 11)]
            + [(4, z) for z in range(5, 16) if z not in (10, 11)] + [(16, z) for z in range(5, 16) if z not in (9, 10)], gy + 1)
    # the west passage onto the crypt floor, through the gallery's base
    for x in range(1, 4):
        for z in (9, 10, 11):
            for y in (2, 3, 4): R.air(x, y, z)
    for z in (9, 10, 11): R.set(1, 4, z, TRIM); R.set(2, 4, z, TRIM); R.set(3, 4, z, TRIM)
    # burial niches cut into the gallery's base (north and south), a skull or an urn in each
    for x in (5, 7, 13, 15):
        for z, back in ((3, "south"), (17, "north")):
            R.air(x, 2, z); R.air(x, 3, z)
            if (x + z) % 2: dec.bones(R, x, 2, z)
            else: dec.urn(R, x, 2, z)
    # the reliquary: a stepped plinth in the middle under a lamp; tombs in a ring
    R.platform(9, 9, 11, 11, 2, top="chiseled_deepslate", base=BRICK, rail=False)
    R.set(10, 3, 10, "chiseled_deepslate"); R.set(10, 4, 10, "soul_lantern")
    tombs = ((6, 6, "x"), (13, 6, "x"), (6, 14, "x"), (13, 14, "x"))
    for (x, z, ax) in tombs:
        for dx in (0, 1):
            R.set(x + dx, 2, z, "chiseled_deepslate" if v == 0 else "cracked_deepslate_bricks")
            if v == 0: R.set(x + dx, 3, z, "deepslate_tile_slab", type="bottom")
        if v == 1: dec.bones(R, x + 2, 2, z); dec.skulls(R, x - 1, 2, z)
    R.hang(10, 11, 10, 4)
    for (x, z) in ((2, 2), (18, 2), (2, 18), (18, 18)): dec.candles(R, x, gy + 1, z, 4)
    dec.holder(R, 9, 3, 9); dec.holder(R, 11, 3, 11); dec.web(R, 1, 11, 1); dec.web(R, 19, 11, 19)
    wall_rhythm(R, gy, 11, step=4, lamps=2, skip=[(10, 1), (10, 19), (1, 10)])
    for (x, y, z, w) in ((10, 2, 6, "sentinel"), (6, 2, 10, "slated"), (14, 2, 10, "slated"), (2, gy + 1, 6, "grimoray"), (18, gy + 1, 14, "grimoray"),
                         (6, gy + 1, 2, "wight"), (14, gy + 1, 18, "wight"), (18, gy + 1, 4, "haunter")):
        R.marker(x, y, z, w)
    R.door("north", 10, gy); R.door("south", 10, gy); R.door("west", 10, 1)
    return R


def gate_ramparts(v=0):
    """The Gate Ramparts (vertical): the inside of one of the keep's gatehouses. A gate passage runs through the ground floor under a
    portcullis and murder holes; a stair inside the west wall climbs to the winch room over the gate, where the portcullis chains wind on a
    great drum; a second stair up the east wall reaches the wall-walk under the roof, its crenels looking down into the gate passage. Doors:
    south and north (the gate passage), west (the winch room), east (the wall-walk). Variant b: the portcullis is down, the passage is barred
    in the middle (the way round is the stair) and the drum's chains are snapped."""
    R = room(21, 24, 17, 947, v, 1, 22)
    w1, w2 = 8, 15
    R.floor(1, 1, 19, 15, w1); R.floor(1, 1, 19, 15, w2)
    for y in range(w1 + 1, w2): R.carve(1, y, 1, 19, y, 15)
    for y in range(w2 + 1, 23): R.carve(1, y, 1, 19, y, 15)
    # the gate passage: walls either side of it on the ground floor, the guards' rooms behind them (a way through at z 4-6 and z 11)
    for x in (6, 14):
        for z in range(1, 16):
            if z in (4, 5, 6, 11): continue
            for y in range(2, w1): R.mix(x, y, z, BRICK)
    # stairwells: holes through the floor over each flight's upper steps, then the flights (the top step flush with the floor above)
    for z in range(8, 14):
        for x in (2, 3): R.air(x, w1, z)
    for z in range(3, 9):
        for x in (17, 18): R.air(x, w2, z)
    R.flight(2, 13, "north", 1, w1, width=2, solid=False)
    R.flight(17, 3, "south", w1, w2, width=2, solid=False)
    rail(R, [(4, z) for z in range(8, 14)], w1 + 1, name=WALL); rail(R, [(16, z) for z in range(3, 9)], w2 + 1, name=WALL)
    # portcullis slot and murder holes over the gate passage
    for x in range(7, 14):
        if v == 1 or x in (7, 13): R.set(x, 2, 8, G + "reinforced_bars"); R.set(x, 3, 8, G + "reinforced_bars")
        R.set(x, 4, 8, G + "reinforced_bars"); R.set(x, 5, 8, G + "reinforced_bars")
    for (x, z) in ((8, 4), (12, 4), (8, 12), (12, 12), (10, 6), (10, 10)): R.set(x, w1, z, G + "reinforced_grate")
    # the winch drum: a log beam across the winch room, chains down into the slot
    for x in range(8, 13): R.set(x, w1 + 2, 9, "stripped_dark_oak_log", axis="x")
    for x in (7, 13):
        R.set(x, w1 + 1, 9, "dark_oak_log", axis="y"); R.set(x, w1 + 2, 9, "dark_oak_log", axis="y")
    if v == 0:                                                                                # the portcullis chains run down through the floor
        for x in (9, 11):
            for y in range(w1 - 2, w1 + 2): R.set(x, y, 9, G + "reinforced_chain", axis="y")
    R.set(7, w1 + 2, 10, "lever", face="wall", facing="south", powered="false")               # the winch's brake
    # the wall-walk: crenels on a parapet along the inner edge of the walk round the top, looking down the open middle
    for x in range(5, 16):
        for z in range(4, 13): R.air(x, w2, z)
    parapet(R, [(x, 3) for x in range(5, 16)] + [(x, 13) for x in range(5, 16)] + [(4, z) for z in range(4, 13)] + [(16, z) for z in range(11, 13)], w2 + 1)
    for (x, z) in ((5, 2), (15, 2), (5, 14), (15, 14)): R.set(x, w2 + 1, z, "soul_campfire", lit="true", facing="south")
    for (x, z, k) in ((2, 2, "barrel"), (18, 14, "crate")): goods(R, x, w1 + 1, z, k)               # the winch-keepers' oil and spare chain
    for (x, z) in ((2, 14), (18, 2)): goods(R, x, w2 + 1, z, "barrel")                              # pitch for the murder holes
    for (x, z) in ((2, 2), (18, 14)): goods(R, x, 2, z, "crate")
    R.set(3, 2, 2, "dark_oak_slab", type="top"); R.set(17, 2, 14, "dark_oak_slab", type="top")
    wall_rhythm(R, 1, 22, step=5, lamps=2, skip=[(10, 1), (10, 15), (1, 9), (19, 9)])
    for (x, z) in ((10, 4), (10, 12)): R.hang(x, 22, z, 3)
    dec.web(R, 19, 22, 1); dec.web(R, 1, 22, 15); dec.candles(R, 3, 3, 2, 2)
    for (x, y, z, w) in ((10, 2, 3, "slated"), (10, 2, 13, "slated"), (9, w1 + 1, 12, "brave"), (12, w1 + 1, 4, "wight"), (3, w2 + 1, 8, "grimoray"),
                         (18, w2 + 1, 12, "grimoray"), (10, w2 + 1, 2, "haunter")):
        R.marker(x, y, z, w)
    R.door("south", 10, 1); R.door("north", 10, 1); R.door("west", 4, w1); R.door("east", 13, w2)
    return R


def keep_gallery(v=0):
    """A keep gallery (a passage): a narrow walk between thick walls, burial alcoves cut into both, a candle and an urn or bones in each."""
    R = room(9, 8, 17, 948, v, 1, 5)
    for z in range(1, 16):
        for x in (1, 2, 6, 7):
            for y in range(2, 6): R.mix(x, y, z, BRICK)
    for z in range(3, 15, 3):
        for x in (2, 6):
            R.air(x, 2, z); R.air(x, 3, z); R.set(x, 4, z, TRIM)
        dec.candles(R, 2, 2, z, 2)
        if z % 2: dec.urn(R, 6, 2, z)
        else: dec.bones(R, 6, 2, z)
    for z in (1, 15):
        for x in (2, 6): pillar(R, x, z, 2, 5, lamp=True)
    for z in (5, 11): R.hang(4, 5, z, 1)
    runner(R, 3, 1, 5, 15, 1)
    R.door("south", 4, 1); R.door("north", 4, 1)
    return R


def keep_spiral(v=0):
    """A keep spiral (a passage): a stair of four flights turning round a solid newel of reinforced pillars, climbing seven from the south door
    to the north door, a landing at each corner."""
    R = room(9, 12, 9, 949, v, 1, 10)
    for x in range(3, 6):
        for z in range(3, 6):
            for y in range(2, 11):
                if (x, z) == (4, 4): R.set(x, y, z, "deepslate_bricks")
                else: R.set(x, y, z, PILLAR, axis="y")
    def landing(x0, z0, x1, z1, y):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                for yy in range(2, y + 1): R.mix(x, yy, z, BRICK)
                R.set(x, y, z, "polished_deepslate")
    R.flight(3, 7, "west", 1, 3, width=2)                    # along the south side to the south-west corner
    landing(1, 6, 1, 7, 3)
    R.flight(1, 5, "north", 3, 5, width=2)                   # up the west side
    landing(1, 1, 2, 3, 5)
    R.flight(3, 1, "east", 5, 8, width=2)                    # along the north side
    landing(6, 1, 7, 2, 8)
    R.hang(4, 10, 7, 1)
    R.set(7, 2, 7, "deepslate_tile_slab", type="bottom"); dec.candles(R, 1, 4, 7, 2)
    R.door("south", 5, 1); R.door("north", 6, 8)
    return R

ROOMS = {"library_wing": (library_wing, 2), "bell_tower": (bell_tower, 2), "cistern_undercroft": (cistern_undercroft, 2), "throne_hall": (throne_hall, 2),
         "siege_gallery": (siege_gallery, 2), "crusher_hall": (crusher_hall, 2), "collapsed_floor": (collapsed_floor, 2), "buttery": (buttery, 2),
         "chart_room": (chart_room, 2), "reliquary_crypt": (reliquary_crypt, 2), "gate_ramparts": (gate_ramparts, 2), "keep_gallery": (keep_gallery, 1),
         "keep_spiral": (keep_spiral, 1)}
CHECK = {"cistern_undercroft": dict(max_open=0.3), "throne_hall": dict(max_open=0.3), "siege_gallery": dict(max_open=0.3),
         **{p: dict(show=("quiet", "flat"), max_open=1.0) for p in ("keep_gallery", "keep_spiral")}}


def make(name, fn, variants, draft=None, **chk):
    first = None
    for v in range(variants):
        R = fn(v)
        nm = name if v == 0 else f"{name}_{'bcdefgh'[v - 1]}"
        sig = ((R.sx, R.sy, R.sz), sorted(p for p, (n, _) in R.b.items() if n.endswith("jigsaw")))
        if v == 0: first = sig
        elif sig != first: raise SystemExit(f"{nm}: its size or doorways differ from {name}'s")
        if "quiet" not in chk.get("show", ()): auto_markers(R)
        check(R, nm, **chk)
        R.write(FOLDER, nm, path=os.path.join(draft, nm + ".nbt") if draft else None)


if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="*"); a.add_argument("--draft")
    o = a.parse_args()
    for name in (o.rooms or ROOMS):
        fn, n = ROOMS[name]
        make(name, fn, n, o.draft, **{"max_open": 0.15, **CHECK.get(name, {})})
