"""The memory delve's room set the Cursed Tomb: a sand-buried royal necropolis in the manner of L_Ender's Cataclysm's cursed pyramid (its glyph-tiled
floors, stepped smooth-sandstone piers ringed with string courses, cut-sandstone colonnades under slab entablatures, chiseled shafts pierced with
cross-shaped holes, trap tiles set among the floor) and Legendary Monsters' ruined pyramid (red-sandstone processional ways rising to an inlaid
dais), with the dark-oak, mud-brick and glazed-terracotta colour of a working necropolis. The set of traps: Cataclysm's own sandstone traps
(falling tiles that drop when stepped on, ignite tiles that throw up a column of fire when stepped on, poison dart traps fired by a pulse),
Legendary Monsters' spike traps on pulses, Dungeon Now Loading's spikes in pits, dispensers, and crumbling, flooding and darkening rooms.

    python tools/make_tomb_rooms.py [room ...] [--draft DIR]      (from GroidWorld/)

Every room is placed by hand (docs/proposals/DELVE_ROOMS_V2.md): its hollow, its levels and stairs, then every column, coffin, trap, prop and light
at chosen coordinates. Loops only draw walls, rows and bands given here. The traps are readable: a trap tile looks unlike the floor round it, a
dart trap sits in a carved eye in a pilaster, and every trap room keeps a line through it that a careful player can walk.
Writes src/main/resources/data/groidcinematics/structures/tomb/delve/<room>.nbt (<room>_b... for a room's variants).
"""
import argparse, math, os, sys

from delve_kit import Room, Palette, check, auto_markers, FACES, OPP

FOLDER = "tomb/delve"
C = "cataclysm:"
GY = "graveyard:"
LM = "legendary_monsters:"
DNL = "dungeonnowloading:"

MASS = [("smooth_sandstone", 7), ("sandstone", 2), ("cut_sandstone", 1)]
FLOOR = [(C + "polished_sandstone", 5), ("smooth_sandstone", 3), ("cut_sandstone", 1), ("sandstone", 1)]
WORN = [(C + "polished_sandstone", 4), ("smooth_sandstone", 3), ("sand", 1), ("cut_sandstone", 1), ("sandstone", 1)]
MUD = [("mud_bricks", 6), ("packed_mud", 2), ("smooth_sandstone", 1)]
TOMB = Palette(
    wall=MASS, floor=FLOOR, trim="cut_sandstone", pillar=("cut_sandstone", {}), stairs="smooth_sandstone_stairs", slab="smooth_sandstone_slab",
    rail="sandstone_wall", bars="iron_bars", grate="cut_sandstone", deck="cut_sandstone", lamp="ochre_froglight", hanging="soul_lantern",
    chain="chain", liquid="water",
    door=dict(pillar=("chiseled_sandstone", {}), lintel="cut_red_sandstone", final="smooth_sandstone", pool=FOLDER),
    markers={"melee": "white_concrete", "ranged": "light_gray_concrete", "skirmisher": "gray_concrete", "brute": "black_concrete",
             "flyer": "yellow_concrete", "support": "cyan_concrete"})
INTO = {"north": "south", "south": "north", "west": "east", "east": "west"}


# ---- the tomb's joinery ------------------------------------------------------------------------
def new(sx, sy, sz, seed, v):
    R = Room(sx, sy, sz, seed, v, TOMB); R.shell()
    return R


def hollow(R, x0, z0, x1, z1, fy, top, floor=FLOOR):
    """Air from fy+1 to top over (x0, z0)-(x1, z1), its floor at fy laid in {floor}."""
    R.carve(x0, fy + 1, z0, x1, top, z1)
    R.floor(x0, z0, x1, z1, fy, floor)


def walls_round(x0, z0, x1, z1):
    """The wall cells round a hollow: (wall x, z, inside x, z, the way from inside to the wall)."""
    for x in range(x0, x1 + 1):
        yield (x, z0 - 1, x, z0, "north"); yield (x, z1 + 1, x, z1, "south")
    for z in range(z0, z1 + 1):
        yield (x0 - 1, z, x0, z, "west"); yield (x1 + 1, z, x1, z, "east")


def frieze(R, x0, z0, x1, z1, fy, top, step=4, band=None, pilasters=True, cornice=True, plinth="cut_red_sandstone", glyph=C + "polished_sandstone"):
    """The tomb's wall round a hollow: a plinth course of red sandstone at the floor, a band of glyph stone at {band}, an upside-down stair cornice
    under the ceiling, and cut-sandstone pilasters with chiseled capitals every {step} standing out from the wall; doorways are left alone."""
    band = fy + 3 if band is None else band
    for (wx, wz, ix, iz, f) in walls_round(x0, z0, x1, z1):
        if R._near_door(wx, wz) or R._near_door(ix, iz): continue
        lf = next((y for y in range(top, fy - 1, -1) if not R.is_air(ix, y, iz)), fy)          # this cell's own floor (a platform, a loft)
        along = ix if f in ("north", "south") else iz
        if not R.is_air(wx, lf + 1, wz) and plinth: R.set(wx, lf + 1, wz, plinth)
        if band > lf + 1 and not R.is_air(wx, band, wz) and glyph: R.set(wx, band, wz, glyph)
        corner = (ix in (x0, x1)) and (iz in (z0, z1))
        if pilasters and not corner and (along - (x0 if f in ("north", "south") else z0)) % step == step // 2 and R.is_air(ix, lf + 1, iz):
            for y in range(lf + 1, top + 1):
                if R.is_air(ix, y, iz): R.set(ix, y, iz, "cut_sandstone")
            R.set(ix, lf + 1, iz, "chiseled_sandstone"); R.set(ix, top, iz, "chiseled_sandstone")
            if lf + 1 < band < top: R.set(ix, band, iz, "chiseled_red_sandstone")
        elif cornice and R.is_air(ix, top, iz) and not R.is_air(wx, top, wz) and top - lf >= 4:
            R.set(ix, top, iz, "smooth_sandstone_stairs", facing=f, half="top")


def column(R, x, z, fy, top, band="blue_terracotta", flare=True, base="chiseled_sandstone"):
    """A lotus column: a chiseled base, a cut-sandstone shaft with a painted band near its head, a chiseled capital flared by upside-down stairs."""
    for y in range(fy + 1, top + 1): R.set(x, y, z, "cut_sandstone")
    R.set(x, fy + 1, z, base)
    if band and top - fy >= 4: R.set(x, top - 1, z, band)
    R.set(x, top, z, "chiseled_sandstone")
    if flare:
        for f, (dx, dz) in FACES.items():
            if R.is_air(x + dx, top, z + dz): R.set(x + dx, top, z + dz, "smooth_sandstone_stairs", facing=OPP[f], half="top")


def stub(R, x, z, fy, h, fallen=()):
    """A broken column: {h} drums standing, the rest lying where they fell [(x, z), ...]."""
    R.set(x, fy + 1, z, "chiseled_sandstone")
    for y in range(fy + 2, fy + 1 + h): R.set(x, y, z, "cut_sandstone")
    for (a, b) in fallen: R.set(a, fy + 1, b, "cut_sandstone") if R.is_air(a, fy + 1, b) else None


def pier(R, x, z, fy, top, courses=(3,)):
    """A massive pier after the cursed pyramid's: 2x2 of smooth sandstone, chiseled at the foot and head, ringed by string courses of upside-down
    stairs {courses} blocks up."""
    for dx in (0, 1):
        for dz in (0, 1):
            for y in range(fy + 1, top + 1): R.set(x + dx, y, z + dz, "smooth_sandstone")
            R.set(x + dx, fy + 1, z + dz, "chiseled_sandstone"); R.set(x + dx, top, z + dz, "cut_sandstone")
    for c in courses:
        y = fy + c
        for (a, b, f) in ((x - 1, z, "east"), (x - 1, z + 1, "east"), (x + 2, z, "west"), (x + 2, z + 1, "west"),
                          (x, z - 1, "south"), (x + 1, z - 1, "south"), (x, z + 2, "north"), (x + 1, z + 2, "north")):
            if R.is_air(a, y, b): R.set(a, y, b, "smooth_sandstone_stairs", facing=f, half="top")


def coffin(R, x, fy, z, along, gold=False, open_=False):
    """A stone sarcophagus three long from (x, z) {along} (a FACES key: the way its feet point), on a plinth of cut sandstone: a lid of slabs,
    a painted head (yellow glazed terracotta, gold for a king's). Opened, its lid lies beside it and a skeleton looks out."""
    dx, dz = FACES[along]
    cells = [(x + dx * k, z + dz * k) for k in range(3)]
    for (a, b) in cells: R.set(a, fy + 1, b, "cut_sandstone")
    hx, hz = cells[0]
    R.set(hx, fy + 2, hz, "gold_block" if gold else "yellow_glazed_terracotta", facing=along)
    if open_:
        R.set(cells[1][0], fy + 2, cells[1][1], GY + "skull_with_rib_cage", facing=along)
        sx, sz = -dz, dx
        for (a, b) in cells[1:]:
            if R.is_air(a + sx, fy + 1, b + sz) and not R.is_air(a + sx, fy, b + sz): R.set(a + sx, fy + 1, b + sz, "smooth_sandstone_slab", type="bottom")
    else:
        for (a, b) in cells[1:]: R.set(a, fy + 2, b, "smooth_sandstone_slab", type="bottom")


def brazier(R, x, fy, z, soul=True, post="chiseled_sandstone"):
    """A fire bowl on a post: a campfire of soul fire on a chiseled block, the cursed pyramid's way of lighting a hall."""
    R.set(x, fy + 1, z, post)
    R.set(x, fy + 2, z, "soul_campfire" if soul else "campfire", lit="true", facing="north")


def lamp(R, x, ytop, z, n):
    """A soul lantern hung {n} chain links down from the ceiling over (x, z); ytop is the highest air cell."""
    R.hang(x, ytop, z, n)


def mural(R, cells, rows, facing):
    """A painted panel set in a wall: {cells} are the wall cells left to right [(x, z)], {rows} top to bottom, one char a cell
    (o orange, b blue, y yellow, l lapis, g gold, r red sandstone, c chiseled, . leave), glazed tiles turned to {facing} (the way the wall looks)."""
    names = {"o": "orange_glazed_terracotta", "b": "blue_glazed_terracotta", "y": "yellow_glazed_terracotta", "l": "lapis_block", "g": "gold_block",
             "r": "cut_red_sandstone", "c": "chiseled_sandstone", "t": "terracotta", "B": "blue_terracotta", "O": "orange_terracotta"}
    for (yy, row) in rows:
        for (x, z), ch in zip(cells, row):
            if ch == ".": continue
            n = names[ch]
            R.set(x, yy, z, n, **({"facing": facing} if "glazed" in n else {}))


def niche(R, x, y, z, facing, what="bones"):
    """A burial niche cut in a wall cell (x, y, z) and the one over it, opening {facing}: bones, an urn, or a candle on a ledge."""
    R.air(x, y, z); R.air(x, y + 1, z)
    if what == "bones": R.set(x, y, z, GY + "lying_skeleton", facing=facing)
    elif what == "skull": R.set(x, y, z, GY + "skull_pile", facing=facing)
    elif what == "urn": R.set(x, y, z, GY + "yellow_urn")
    elif what == "pot": R.set(x, y, z, "decorated_pot", facing=facing)
    elif what == "candles": R.set(x, y, z, "smooth_sandstone_slab", type="bottom"); R.set(x, y + 1, z, "candle", candles=3, lit="true")
    R.set(x, y + 2, z, "smooth_sandstone_stairs", facing=OPP[facing], half="top") if not R.is_air(x, y + 2, z) else None


def heap(R, cells, block="sand"):
    """Sand drifted in: [(x, z, floor y, height)], each standing on what is under it."""
    for (x, z, fy, h) in cells:
        for k in range(h): R.set(x, fy + 1 + k, z, block)


def dart(R, x, y, z, facing, every, phase, length=24, start=1):
    """A Cataclysm poison dart trap set in a wall at (x, y, z) shooting {facing}; the pulse cell is the block behind it (a redstone block for
    {length} ticks: the trap fires while powered, a dart a second)."""
    R.set(x, y, z, C + "sandstone_poison_dart_trap", facing=facing, lit="false")
    bx, bz = x - FACES[facing][0], z - FACES[facing][1]
    if R.is_air(bx, y, bz): R.set(bx, y, bz, "smooth_sandstone")
    R.pulse(bx, y, bz, every, phase, length, start)


def spike(R, x, fy, z, every, phase, length=30, start=1):
    """A Legendary Monsters spike trap set in the floor at (x, fy, z), its pulse cell under it: spikes up while powered."""
    R.set(x, fy, z, LM + "small_spike_trap_block", powered="false")
    if R.is_air(x, fy - 1, z): R.set(x, fy - 1, z, "smooth_sandstone")
    R.pulse(x, fy - 1, z, every, phase, length, start)


def ignite(R, x, fy, z):
    """A Cataclysm ignite trap tile in the floor: its ring glyph lights and a column of fire six high stands over it once something steps on it."""
    R.set(x, fy, z, C + "sandstone_ignite_trap", lit="false")


def falling(R, x, fy, z):
    """A Cataclysm falling trap tile: it drops when stepped on (keep air under it)."""
    R.set(x, fy, z, C + "sandstone_falling_trap")


def pots(R, cells):
    """Grave goods at [(x, y, z, kind)]: pot, urn (graveyard's yellow and orange urns, small and large), candles, skull, bones."""
    for (x, y, z, k) in cells:
        if k == "pot": R.set(x, y, z, "decorated_pot", facing="south")
        elif k == "urn": R.set(x, y, z, GY + "yellow_urn")
        elif k == "ourn": R.set(x, y, z, GY + "orange_urn")
        elif k == "surn": R.set(x, y, z, GY + "small_yellow_urn")
        elif k == "sourn": R.set(x, y, z, GY + "small_orange_urn")
        elif k == "candles": R.set(x, y, z, "candle", candles=R.r.choice([2, 3, 4]), lit="true")
        elif k == "skull": R.set(x, y, z, GY + "skull_pile", facing=R.r.choice(["north", "east", "south", "west"]))
        elif k == "bones": R.set(x, y, z, GY + "bone_remains", facing=R.r.choice(["north", "east", "south", "west"]))
        elif k == "torso": R.set(x, y, z, GY + "torso_pile", facing=R.r.choice(["north", "east", "south", "west"]))
        elif k == "gold": R.set(x, y, z, "gold_block")
        elif k == "chest": R.set(x, y, z, "chest", facing="south")
        elif k == "barrel": R.set(x, y, z, "barrel", facing="up")
        elif k == "web": R.set(x, y, z, "cobweb")
        else: R.set(x, y, z, k)


def plank_row(R, cells, y, block="dark_oak_planks"):
    for (x, z) in cells: R.set(x, y, z, block)


# ---- the rooms ---------------------------------------------------------------------------------
def statue(R, x, fy, z, facing):
    """A jackal-headed guardian on a pedestal at (x, z) looking {facing}: a chiseled foot, a lapis kilt, a black head with a snout and ears."""
    dx, dz = FACES[facing]
    R.set(x, fy + 1, z, "chiseled_sandstone"); R.set(x, fy + 2, z, "lapis_block"); R.set(x, fy + 3, z, "polished_blackstone")
    if R.is_air(x + dx, fy + 3, z + dz): R.set(x + dx, fy + 3, z + dz, "polished_blackstone_slab", type="top")
    R.set(x, fy + 4, z, "polished_blackstone_wall")


def dig_site(v=0):
    """The Dig Site: the excavators' camp before the sealed facade, a stepped pit dug into the sand before its gate, tents and crates under
    wool canopies, a dark-oak scaffold walk on the east wall looking down into the dig, and the rail line that carried the spoil out. The
    facade is a wall of cut sandstone with a colossal sealed door, two columns and a painted lintel. Its variant has lost the west tent to a
    sand slide and the scaffold's north end has come down."""
    R = new(19, 13, 17, 805, v)
    fy, top = 1, 10
    hollow(R, 1, 1, 17, 15, fy, top)
    R.pit(5, 4, 13, 9, fy, 1, floor=[("sand", 2), ("sandstone", 1)], steps=[(9, 9, "north")])
    R.door("south", 9, fy, main=True); R.door("east", 8, fy); R.door("west", 8, fy)
    frieze(R, 1, 1, 17, 15, fy, top, step=4, band=6)
    # the sealed facade and its gate
    for x in range(3, 17):
        for y in range(fy + 1, top - 1): R.set(x, y, 1, "cut_sandstone")
    for x in range(8, 11):
        for y in range(fy + 1, 7): R.set(x, y, 1, "chiseled_sandstone")
    mural(R, [(x, 1) for x in range(8, 11)], [(6, "gog"), (5, "oyo")], "south")
    for x in (6, 13):
        for y in range(fy + 1, 8): R.set(x, y, 2, "cut_sandstone")
        R.set(x, fy + 1, 2, "chiseled_sandstone"); R.set(x, 8, 2, "chiseled_sandstone")
        R.set(x, 9, 2, "smooth_sandstone_slab", type="top")
    for x in (5, 14): statue(R, x, fy, 2, "south")
    # the camp: two wool canopies on fence posts, bedrolls and crates under them
    for (x0, z0, w, d) in ((2, 11, 4, 3), (13, 11, 3, 3)):
        if v == 1 and x0 == 2: continue
        for x in range(x0, x0 + w):
            for z in range(z0, z0 + d): R.set(x, 4, z, "white_wool")
        for (x, z) in ((x0, z0), (x0 + w - 1, z0), (x0, z0 + d - 1), (x0 + w - 1, z0 + d - 1)):
            for y in (2, 3): R.set(x, y, z, "dark_oak_fence")
        R.set(x0 + 1, 2, z0 + 1, "white_carpet"); R.set(x0 + 2, 2, z0 + 1, "white_carpet")
    pots(R, [(3, 2, 14, "barrel"), (4, 2, 14, "chest"), (15, 2, 14, "barrel"), (16, 2, 14, "pot"), (2, 2, 9, "urn"), (17, 2, 10, "surn")])
    # the scaffold walk on the east wall, and the spoil rail in the pit
    R.balcony(14, 2, 17, 7, 5, deck="dark_oak_planks", posts=4)
    R.flight(14, 11, "north", fy, 5, width=2)
    for x in range(6, 13): R.set(x, 1, 6, "rail") if R.is_air(x, 1, 6) else None
    for (x, z) in ((5, 4), (13, 4)): R.set(x, 1, z, "rail") if R.is_air(x, 1, z) else None
    # sand drifts, spoil heaps and dig tools
    if v == 0:
        heap(R, [(2, 9, fy, 2), (3, 9, fy, 1), (2, 10, fy, 1), (17, 3, fy, 1), (17, 4, fy, 1)])
        pots(R, [(7, 2, 3, "skull"), (11, 2, 3, "bones"), (9, 2, 3, "torso"), (4, 2, 12, "candles"), (13, 2, 12, "candles")])
    else:
        heap(R, [(2, 9, fy, 3), (3, 9, fy, 2), (2, 10, fy, 2), (2, 11, fy, 2), (3, 10, fy, 1), (17, 3, fy, 2), (16, 3, fy, 1)])
        pots(R, [(7, 2, 3, "web"), (11, 2, 3, "bones"), (9, 2, 3, "skull"), (4, 2, 12, "torso")])
        for (x, z) in ((15, 2), (16, 2), (17, 2)): R.set(x, 5, z, "dark_oak_slab", type="bottom") if R.is_air(x, 5, z) else None
    for (x, z) in ((4, 11), (15, 11), (6, 4), (12, 4)): lamp(R, x, top, z, 2)
    brazier(R, 9, fy, 15); brazier(R, 9, fy, 3)
    for x in (2, 16): brazier(R, x, fy, 2)
    return R


def hypostyle(v=0):
    """The Hypostyle: a forest of lotus columns in four rows either side of a raised processional nave, under a ceiling strip painted blue
    with stars; at its east end a dais two steps over the nave with jackal guardians either side of its door, reached by the nave's broad
    stair or a narrow one from the south aisle. Painted panels between the pilasters. Its variant has lost three columns and a corner to the sand."""
    R = new(21, 11, 19, 801, v)
    fy, top = 1, 8
    hollow(R, 1, 1, 19, 17, fy, top)
    for x in range(1, 15):                                                                           # the nave, a step up, edged in red sandstone
        for z in range(7, 12):
            R.set(x, 2, z, "cut_red_sandstone" if z in (7, 11) else ("chiseled_sandstone" if z == 9 and x % 3 == 0 else "cut_sandstone"))
    R.platform(15, 2, 19, 16, 4, top=FLOOR, rail=False)                                              # the dais
    for z in range(2, 17):
        if z not in (7, 8, 9, 10, 11, 14, 15): R.set(15, 5, z, "sandstone_wall")
    for (x, z) in ((17, 9), (18, 9), (17, 8), (17, 10)): R.set(x, 4, z, "chiseled_sandstone")
    for (x, z) in ((18, 8), (18, 10), (16, 9)): R.set(x, 4, z, "blue_terracotta")
    R.flight(13, 7, "east", 2, 4, width=5)                                                           # the nave's stair
    R.flight(12, 14, "east", 1, 4, width=2)                                                          # the aisle's
    R.door("west", 9, 2); R.door("north", 8, fy); R.door("east", 9, 4)
    frieze(R, 1, 1, 19, 17, fy, top, step=4, band=6)
    for x in range(1, 15):                                                                           # the painted ceiling over the nave, stars that light
        for z in range(7, 12): R.set(x, top + 1, z, "blue_terracotta")
    for (x, z) in ((3, 9), (7, 8), (11, 10), (5, 11), (9, 7), (13, 9)): R.set(x, top + 1, z, "ochre_froglight")
    cols = [(x, z) for z in (3, 6, 12, 15) for x in (3, 6, 9, 12) if (x, z) != (12, 15)]
    broken = {(9, 3): [(10, 4), (10, 5)], (12, 3): [(13, 4)], (6, 15): [(7, 14), (8, 14)]} if v == 1 else {}
    for (x, z) in cols:
        if (x, z) in broken: stub(R, x, z, fy, 2 if x != 12 else 3, broken[(x, z)])
        else: column(R, x, z, fy, top, band="blue_terracotta" if (x + z) % 2 else "orange_terracotta")
    # painted panels between the pilasters, north and south walls
    for x0, rows in ((4, ((4, "oyo"), (3, "bcb"))), (8, ((4, "yly"), (3, "ror"))), (12, ((4, "oyo"), (3, "bgb")))):
        mural(R, [(x, 0) for x in range(x0, x0 + 3)], rows, "south")
        mural(R, [(x, 18) for x in range(x0, x0 + 3)], [(y, r[::-1]) for y, r in rows], "north")
    # the dais: guardians at the door, braziers, an offering table with jars
    statue(R, 19, 4, 6, "west"); statue(R, 19, 4, 12, "west")
    brazier(R, 16, 4, 3); brazier(R, 16, 4, 15)
    for z in (4, 5): R.set(18, 5, z, "dark_oak_slab", type="top")
    pots(R, [(18, 6, 4, "candles"), (18, 6, 5, "surn"), (19, 5, 3, "pot"), (19, 5, 15, "urn"), (17, 5, 16, "pot")])
    for x in (4, 8, 12): lamp(R, x, top, 9, 2)
    if v == 0:
        for (x, z) in ((2, 2), (13, 2), (2, 16)): brazier(R, x, fy, z)
        for (a, b) in (((4, 4), (5, 4)), ((10, 13), (11, 13)), ((7, 4), (8, 4))):                    # offering tables in the aisles
            for (x, z) in (a, b): R.set(x, 2, z, "dark_oak_slab", type="top")
        pots(R, [(4, 3, 4, "candles"), (5, 3, 4, "pot"), (10, 3, 13, "surn"), (11, 3, 13, "candles"), (7, 3, 4, "sourn"),
                 (1, 2, 1, "urn"), (1, 2, 17, "ourn"), (13, 2, 17, "pot"), (14, 2, 1, "pot"), (2, 2, 5, "pot")])
        coffin(R, 2, fy, 13, "east"); coffin(R, 8, fy, 16, "east")
    else:
        heap(R, [(x, z, fy, h) for (x, z, h) in ((10, 1, 3), (11, 1, 3), (12, 1, 2), (13, 1, 2), (9, 1, 2), (11, 2, 2), (12, 2, 2), (10, 2, 2),
                                                   (13, 2, 1), (8, 1, 1), (11, 3, 1), (13, 3, 1), (14, 1, 1), (10, 3, 1)) if R.is_air(x, fy + 1, z)])
        coffin(R, 4, fy, 13, "east", open_=True); coffin(R, 2, fy, 4, "south"); coffin(R, 8, fy, 16, "east", open_=True)
        for (x, z) in ((2, 2), (2, 16)): brazier(R, x, fy, z)
        pots(R, [(5, 2, 2, "torso"), (7, 2, 2, "bones"), (1, 2, 17, "skull"), (14, 2, 16, "web"), (3, 7, 1, "web"), (16, 7, 17, "web"),
                 (13, 2, 17, "pot"), (1, 2, 8, "urn")])
    for (x, y, z, w) in ((17, 5, 4, "ranged"), (17, 5, 14, "ranged"), (4, 2, 2, "melee"), (10, 2, 16, "melee"), (8, 3, 9, "skirmisher"), (14, 2, 5, "brute")):
        R.marker(x, y, z, w)
    return R


def sarcophagus_hall(v=0):
    """The Sarcophagus Hall: an aisle a step down between two burial platforms, each split by low walls into three bays with a coffin in each and
    a niche in the thick side wall; a loft of niches over the south end, reached by a broad stair from the aisle, a door out of it. Stone lintels
    cross under the ceiling. Its variant has had its coffins opened and robbed, a partition broken, sand blown in."""
    R = new(17, 10, 21, 802, v)
    fy, top = 1, 8
    hollow(R, 2, 1, 14, 18, fy, top)
    R.platform(2, 2, 5, 14, 2, top=FLOOR, rail=False); R.platform(11, 2, 14, 14, 2, top=FLOOR, rail=False)
    R.platform(2, 15, 14, 18, 5, top=FLOOR, rail=False)                                              # the loft, solid under
    R.flight(9, 11, "south", 1, 5, width=3)
    for x in list(range(2, 7)) + list(range(10, 15)): R.set(x, 6, 15, "sandstone_wall")
    R.door("north", 8, fy); R.door("south", 8, 5); R.door("east", 8, 2)
    frieze(R, 2, 1, 14, 18, fy, top, step=4, band=6)
    broken = v == 1
    for (x0, x1) in ((2, 4), (12, 14)):                                                              # the bays' low walls, cover
        for z in (6, 10):
            for x in range(x0, x1 + 1):
                if broken and z == 10 and x0 == 12 and x in (13, 14): R.set(x, 3, z, "cut_sandstone_slab", type="bottom"); continue
                R.set(x, 3, z, "cut_sandstone"); R.set(x, 4, z, "chiseled_sandstone" if x in (x0, x1) else "smooth_sandstone_slab", type="bottom")
    for z in (3, 8, 13):
        coffin(R, 2, 2, z, "east", open_=broken and z != 8); coffin(R, 14, 2, z, "west", open_=broken and z == 8)
    for (x, z, f) in ((1, 4, "east"), (1, 12, "east"), (15, 4, "west"), (15, 12, "west")): niche(R, x, 3, z, f, "bones" if not broken else "skull")
    for (x, z, f) in ((1, 8, "east"), (15, 8, "west")):
        if not R._near_door(x, z): niche(R, x, 3, z, f, "urn")
    for (x, w) in ((3, "bones"), (5, "urn"), (11, "candles"), (13, "bones")): niche(R, x, 6, 19, "north", w)
    for (x, w) in ((6, "skull"), (10, "pot")): niche(R, x, 2, 15, "north", w)                       # niches in the loft's face, under it
    for z in (4, 9):                                                                                 # stone lintels across the aisle
        for x in range(6, 11): R.set(x, top, z, "smooth_sandstone_slab", type="top")
    for z in (2, 7, 12): lamp(R, 8, top, z, 2) if z != 7 else lamp(R, 8, top, z, 3)
    brazier(R, 2, 5, 16); brazier(R, 14, 5, 16)
    pots(R, [(5, 3, 2, "candles"), (11, 3, 14, "candles"), (5, 3, 9, "pot"), (11, 3, 5, "surn"), (3, 6, 18, "urn"), (13, 6, 18, "ourn"),
             (6, 6, 17, "pot"), (10, 6, 18, "chest")])
    if broken:
        heap(R, [(6, 1, 1, 2), (7, 1, 1, 1), (6, 2, 1, 1), (10, 1, 1, 1), (12, 11, 2, 1), (13, 11, 2, 1)])
        pots(R, [(7, 2, 6, "torso"), (9, 2, 3, "bones"), (6, 2, 13, "web"), (3, 7, 1, "web"), (13, 7, 1, "web"), (8, 6, 16, "skull"),
                 (12, 3, 9, "bones"), (4, 3, 7, "web")])
    else:
        pots(R, [(6, 2, 1, "urn"), (10, 2, 1, "ourn"), (4, 3, 9, "candles"), (12, 3, 7, "candles"), (6, 2, 6, "pot"), (10, 2, 10, "pot")])
    for (x, y, z, w) in ((4, 6, 17, "ranged"), (12, 6, 16, "ranged"), (8, 2, 6, "melee"), (4, 3, 11, "skirmisher"), (12, 3, 4, "melee"), (3, 3, 7, "brute")):
        R.marker(x, y, z, w)
    return R


def canopic_store(v=0):
    """The Canopic Store: a low jar store with a dark-oak mezzanine over its north half on log posts and a beam, a stair and a ladder up to it,
    shelves of jars and urns on log frames against the walls, a stack of crated jars in the middle for cover, the scribe's lectern and the
    tally of grave goods on the mezzanine. Its variant: the south shelf has come down, pots smashed, the crates moved to the west."""
    R = new(13, 9, 13, 803, v)
    fy, top = 1, 7
    hollow(R, 1, 1, 11, 11, fy, top, floor=WORN)
    for x in range(1, 12):                                                                           # the mezzanine on its beam and posts
        for z in range(1, 6): R.set(x, 4, z, "dark_oak_planks")
        R.set(x, 4, 5, "dark_oak_log", axis="x")
    for x in (1, 4, 8, 11):
        for y in (2, 3): R.set(x, y, 5, "dark_oak_log")
    R.door("west", 8, fy); R.door("east", 3, 4)
    frieze(R, 1, 1, 11, 11, fy, top, step=3, band=None, pilasters=False)
    for x in range(1, 12):
        if x not in (9, 10): R.set(x, 5, 5, "dark_oak_fence")
    for (z, y) in ((8, 2), (7, 3), (6, 4)): R.stairs(10, y, z, "north", name="dark_oak_stairs"); R.stairs(9, y, z, "north", name="dark_oak_stairs")
    for y in (2, 3, 4): R.set(1, y, 3, "ladder", facing="east")
    R.air(1, 5, 3); R.air(1, 6, 3)
    shelf_down = v == 1
    # the south shelf: log frames, jars under and on a dark oak shelf
    for x in (1, 5, 9):
        for y in (2, 3, 4): R.set(x, y, 11, "dark_oak_log")
    if not shelf_down:
        for x in range(2, 11):
            if x in (5, 9): continue
            R.set(x, 3, 11, "dark_oak_slab", type="bottom")
        pots(R, [(2, 2, 11, "pot"), (3, 2, 11, "urn"), (4, 2, 11, "barrel"), (6, 2, 11, "ourn"), (7, 2, 11, "pot"), (8, 2, 11, "urn"), (10, 2, 11, "pot"),
                 (2, 4, 11, "surn"), (3, 4, 11, "sourn"), (6, 4, 11, "surn"), (7, 4, 11, "candles"), (8, 4, 11, "surn"), (10, 4, 11, "sourn")])
    else:
        pots(R, [(2, 2, 11, "torso"), (3, 2, 10, "sourn"), (4, 2, 11, "skull"), (6, 2, 11, "pot"), (7, 2, 10, "surn"), (8, 2, 11, "web"), (10, 2, 11, "barrel")])
        for x in (3, 7, 8): R.set(x, 2, 9, "dark_oak_slab", type="bottom")
        heap(R, [(10, 10, fy, 1), (10, 9, fy, 1), (9, 10, fy, 1)])
    # the east shelf
    for z in (7, 10):
        for y in (2, 3, 4): R.set(11, y, z, "dark_oak_log")
    for z in (8, 9): R.set(11, 3, z, "dark_oak_slab", type="bottom"); R.set(11, 2, z, "decorated_pot", facing="west"); R.set(11, 4, z, GY + "small_yellow_urn")
    # the crated jars: cover in the middle
    stack = [(5, 7), (6, 7), (5, 8)] if not shelf_down else [(3, 7), (3, 8), (4, 8)]
    for (x, z) in stack: R.set(x, 2, z, "barrel", facing="up"); R.set(x, 3, z, "dark_oak_slab", type="bottom")
    pots(R, [(stack[0][0], 4, stack[0][1], "pot"), (stack[1][0], 4, stack[1][1], "candles")])
    R.set(7, 2, 9, "dark_oak_slab", type="top") if not shelf_down else R.set(6, 2, 8, "dark_oak_slab", type="top")
    # the mezzanine: scribe's lectern, chests, the tally of jars, a lantern
    R.set(3, 5, 2, "lectern", facing="south"); R.set(4, 5, 1, "chest", facing="south"); R.set(6, 5, 1, "chest", facing="south")
    pots(R, [(2, 5, 1, "pot"), (5, 5, 1, "barrel"), (7, 5, 1, "urn"), (8, 5, 1, "ourn"), (10, 5, 1, "pot"), (11, 5, 1, "surn"), (9, 5, 2, "candles")])
    lamp(R, 6, top, 3, 1)
    for (x, z) in ((3, 9), (8, 7)): R.set(x, 3, z, "soul_lantern", hanging="true") if R.is_air(x, 3, z) and not R.is_air(x, 4, z) else None
    R.set(3, 4, 9, "chain", axis="y") if R.is_air(3, 4, 9) else None
    R.set(8, 4, 7, "chain", axis="y") if R.is_air(8, 4, 7) else None
    for (x, y, z, w) in ((5, 5, 3, "ranged"), (9, 5, 3, "ranged"), (3, 2, 7, "melee"), (8, 2, 9, "melee"), (7, 2, 3, "skirmisher")):
        R.marker(x, y, z, w)
    return R


def jackal_shrine(v=0):
    """The Jackal Shrine: a small chapel, its apse a step up behind a carved rail, a jackal guardian in it between two soul braziers; an altar with
    candles and jars before it, a red mat to kneel on, painted panels on the side walls."""
    R = new(11, 8, 11, 804, v)
    fy, top = 1, 6
    hollow(R, 1, 1, 9, 9, fy, top)
    R.platform(1, 1, 9, 3, 2, top=[("chiseled_sandstone", 1), (C + "polished_sandstone", 3)], rail=False)
    for x in (1, 2, 3, 7, 8, 9): R.set(x, 3, 3, "sandstone_wall")
    for x in (4, 5, 6): R.stairs(x, 2, 4, "north")
    R.door("south", 5, fy); R.door("west", 7, fy)
    frieze(R, 1, 1, 9, 9, fy, top, step=4, band=5)
    statue(R, 5, 2, 1, "south")
    for x in (4, 6): R.set(x, 3, 1, "gold_block"); R.set(x, 4, 1, "chiseled_red_sandstone")
    brazier(R, 2, 2, 1); brazier(R, 8, 2, 1)
    R.set(5, 2, 6, GY + "altar", bloody="false")
    pots(R, [(4, 2, 6, "candles"), (6, 2, 6, "candles"), (3, 2, 6, "pot"), (7, 2, 6, "urn"), (1, 2, 9, "ourn"), (9, 2, 9, "pot"), (9, 2, 5, "surn")])
    for z in (7, 8):
        for x in (4, 5, 6): R.set(x, 2, z, "red_carpet")
    mural(R, [(10, z) for z in range(4, 9)], [(4, "yoboy"), (3, "rcrcr")], "west")
    mural(R, [(0, z) for z in range(4, 9)], [(4, "yobo."), (3, "rcrc.")], "east")
    lamp(R, 5, top, 5, 1)
    return R


# ---- rooms --------------------------------------------------------------------------------------
def hall_of_judgement(v=0):
    """The Hall of Judgement: the guardian's court, a broad dais of judgement at its centre under a stone scale, ringed by eight jackal
    guardians and a ring of ignite tiles set into the floor. Four stairs climb the dais; the walls carry the tomb's frieze and painted panels.
    Its variant has thrown down two guardians and one pan of the scale, and the sand has come in over the west stair."""
    R = new(25, 14, 25, 806, v)
    fy, top = 1, 10
    hollow(R, 1, 1, 23, 23, fy, top)
    R.platform(8, 8, 16, 16, 3, top=FLOOR, rail=True, gaps=((12, 17), (12, 7), (7, 12), (17, 12)))
    R.flight(11, 18, "north", fy, 3, width=3); R.flight(11, 6, "south", fy, 3, width=3)
    R.flight(6, 11, "east", fy, 3, width=3); R.flight(18, 11, "west", fy, 3, width=3)
    R.door("south", 12, fy, main=True); R.door("east", 12, fy); R.door("west", 12, fy)
    frieze(R, 1, 1, 23, 23, fy, top, step=5, band=7)
    # the scale: a chiseled post, a cut-sandstone beam and two gold pans on chains
    for y in range(4, 10): R.set(12, y, 12, "chiseled_sandstone")
    for x in range(10, 15): R.set(x, 9, 12, "cut_sandstone")
    for x in (10, 14):
        R.set(x, 8, 12, "chain", axis="y"); R.set(x, 7, 12, "gold_block")
    if v == 1: R.set(14, 7, 12, "gold_block"); R.set(14, 8, 12, "air")
    for x in (9, 15):
        for z in (9, 15): R.set(x, 4, z, "chiseled_sandstone")
    for (x, z) in ((6, 6), (18, 6), (6, 18), (18, 18)):
        statue(R, x, fy, z, "south" if z < 12 else "north")
    if v == 1:
        stub(R, 6, 6, fy, 2, [(7, 6)]); stub(R, 18, 18, fy, 2, [(17, 18)])
    for (x, z) in ((6, 12), (18, 12), (12, 6), (12, 18)): brazier(R, x, fy, z)
    for (x, z) in ((5, 12), (19, 12), (12, 5), (12, 19), (7, 7), (17, 7), (7, 17), (17, 17)):
        if not R._near_door(x, z): ignite(R, x, fy, z)
    R.event(11, 4, 12, "lights at=2 flicker=true", base="minecraft:air")
    for x0 in (4, 10, 16):
        mural(R, [(x, 0) for x in range(x0, x0 + 3)], [(5, "oyo"), (4, "rcr")], "south")
        mural(R, [(x, 24) for x in range(x0, x0 + 3)], [(5, "yly"), (4, "rcr")], "north")
    for (x, z) in ((4, 4), (20, 4), (4, 20), (20, 20)): lamp(R, x, top, z, 3)
    if v == 0:
        pots(R, [(3, 2, 12, "urn"), (21, 2, 12, "ourn"), (12, 2, 3, "surn"), (12, 2, 21, "sourn"), (7, 4, 12, "candles"), (17, 4, 12, "candles")])
    else:
        heap(R, [(2, 2, fy, 3), (3, 2, fy, 2), (2, 3, fy, 2), (21, 21, fy, 3), (20, 21, fy, 2), (21, 20, fy, 1), (8, 17, fy, 1), (9, 17, fy, 1)])
        pots(R, [(3, 2, 12, "torso"), (21, 2, 12, "skull"), (12, 2, 3, "bones"), (12, 2, 21, "web"), (7, 4, 12, "skull")])
    for (x, y, z, w) in ((12, 4, 14, "melee"), (12, 4, 10, "brute"), (8, 4, 12, "ranged"), (16, 4, 12, "ranged"),
                         (4, 2, 4, "skirmisher"), (20, 2, 20, "skirmisher"), (4, 2, 20, "flyer"), (20, 2, 4, "support")):
        R.marker(x, y, z, w)
    return R


def royal_burial(v=0):
    """The Royal Burial: the king's arena. A stepped dais of three terraces at the centre, four processional causeways climbing to it from the
    cardinal ways, sand quarters heaped in the corners with broken red-sandstone stubs, and galleries on cut-sandstone posts along the north and
    south walls, each reached by a ladder on the west wall. Painted panels, jackal guardians at the causeway feet and a ring of braziers. Its
    variant has lost the east causeway to the sand, the south gallery to a fall, and the dais has been robbed."""
    R = new(33, 18, 33, 807, v)
    fy, top = 1, 14
    hollow(R, 1, 1, 31, 31, fy, top)
    # the dais, three steps, and four processional causeways at its level
    R.platform(11, 11, 21, 21, 3, top=FLOOR, rail=False)
    R.platform(12, 12, 20, 20, 4, top=FLOOR, rail=False)
    R.platform(13, 13, 19, 19, 5, top=FLOOR, rail=True)
    R.platform(15, 17, 17, 25, 5, top=FLOOR, rail=True)
    R.platform(15, 7, 17, 15, 5, top=FLOOR, rail=True)
    R.platform(17, 15, 25, 17, 5, top=FLOOR, rail=True)
    R.platform(7, 15, 15, 17, 5, top=FLOOR, rail=True)
    for (x, z, f) in ((15, 26, "north"), (15, 6, "south"), (6, 15, "east"), (26, 15, "west")):
        if v == 1 and f == "west": continue
        R.flight(x, z, f, fy, 5, width=3)
    R.door("south", 16, fy, main=True); R.door("east", 16, fy); R.door("west", 16, fy)
    frieze(R, 1, 1, 31, 31, fy, top, step=5, band=8)
    # sand quarters in the corners, broken stubs and fallen drums
    for (x0, z0, sx, sz) in ((2, 2, 1, 1), (30, 2, -1, 1), (2, 30, 1, -1), (30, 30, -1, -1)):
        for k in range(4):
            heap(R, [(x0 + sx * dx, z0 + sz * dz, fy, max(0, 3 - (dx + dz))) for dx in range(3) for dz in range(3) if dx + dz <= k])
        stub(R, x0 + sx * 4, z0 + sz * 4, fy, 3, [(x0 + sx * 5, z0 + sz * 4)])
    if v == 1:
        heap(R, [(24, 15, fy, 2), (25, 14, fy, 2), (26, 15, fy, 1), (25, 16, fy, 1)])
    for (x, z) in ((8, 8), (24, 8), (8, 24), (24, 24)):
        statue(R, x, fy, z, "north" if z < 16 else "south")
    for (x, z) in ((16, 8), (16, 24), (8, 16), (24, 16)): brazier(R, x, fy, z)
    for x0 in (5, 14, 23):
        mural(R, [(x, 0) for x in range(x0, x0 + 3)], [(7, "oyo"), (6, "gcg")], "south")
        mural(R, [(x, 32) for x in range(x0, x0 + 3)], [(7, "yly"), (6, "gcg")], "north")
    # the north and south galleries, each reached by a ladder against the west wall
    if v == 0:
        R.balcony(2, 2, 30, 5, 9, deck="cut_sandstone", posts=8, gaps=((2, 5),))
        R.ladder(2, 6, 1, 9, "east")
    if v == 0:
        R.balcony(2, 27, 30, 30, 9, deck="cut_sandstone", posts=8, gaps=((2, 27),))
    if v == 1:
        R.balcony(2, 27, 30, 30, 9, deck="cut_sandstone", posts=6, gaps=((2, 27),))
        heap(R, [(28, 2, fy, 2), (29, 2, fy, 1), (30, 2, fy, 1)])
    R.ladder(2, 26, 1, 9, "east")
    for (x, z) in ((4, 4), (28, 4), (4, 28), (28, 28)): lamp(R, x, top, z, 3)
    for (x, z) in ((16, 30), (30, 16), (2, 16)): brazier(R, x, fy, z)
    if v == 0:
        pots(R, [(14, 6, 16, "candles"), (18, 6, 16, "candles"), (16, 6, 14, "pot"), (16, 6, 18, "urn"), (13, 2, 13, "gold"), (19, 2, 19, "gold")])
    else:
        pots(R, [(14, 6, 16, "torso"), (18, 6, 16, "web"), (16, 6, 14, "bones"), (13, 2, 13, "skull")])
    for (x, y, z, w) in ((16, 6, 18, "melee"), (16, 6, 14, "brute"), (13, 6, 16, "ranged"), (19, 6, 16, "ranged"),
                         (6, 2, 6, "skirmisher"), (26, 2, 26, "skirmisher"), (6, 2, 26, "flyer"), (26, 2, 6, "support")):
        R.marker(x, y, z, w)
    return R


# ---- passages ------------------------------------------------------------------------------------
def tomb_corridor(v=0):
    """A relief corridor: a low passage between two painted walls, a niche and an urn at either end, sand drifted against the plinth. Its
    variant has lost a stretch of the ceiling and the relief under it to the sand."""
    R = new(7, 8, 11, 811, v)
    fy, top = 1, 5
    hollow(R, 1, 1, 5, 9, fy, top)
    R.door("south", 3, fy); R.door("north", 3, fy)
    frieze(R, 1, 1, 5, 9, fy, top, step=3, band=4, pilasters=False)
    for z0 in (2, 6):
        mural(R, [(0, z) for z in range(z0, z0 + 3)], [(4, "oyo"), (3, "rcr")], "east")
        mural(R, [(6, z) for z in range(z0, z0 + 3)], [(4, "yly"), (3, "rcr")], "west")
    niche(R, 0, 2, 4, "east", "urn" if v == 0 else "skull")
    niche(R, 6, 2, 8, "west", "pot")
    brazier(R, 1, fy, 1) if v == 0 else None
    for z in (4, 8): lamp(R, 3, top, z, 1)
    if v == 0:
        pots(R, [(1, 2, 9, "surn"), (5, 2, 9, "sourn"), (5, 2, 1, "candles")])
    else:
        heap(R, [(4, 1, fy, 2), (5, 1, fy, 1), (1, 9, fy, 1), (4, 9, fy, 1)])
        pots(R, [(1, 2, 9, "torso"), (5, 2, 1, "web"), (1, 2, 1, "bones")])
        R.air(3, top, 5); R.air(3, top, 6); R.air(2, top, 5)                                       # the broken ceiling
    return R


def tomb_stair(v=0):
    """A stair down four: a broad flight from the upper landing to the lower corridor, its walls ringed with string courses and lit by two
    lanterns; a niche in the landing wall. Its variant has lost the landing's north-west corner to a sand fall."""
    R = new(7, 11, 11, 812, v)
    fy, top = 1, 9
    hollow(R, 1, 1, 5, 9, fy, top)
    R.platform(1, 1, 5, 2, 5, top=FLOOR, rail=False)
    R.flight(2, 6, "north", 1, 5, width=3)
    R.door("south", 3, fy); R.door("north", 3, 5)
    frieze(R, 1, 1, 5, 9, fy, top, step=3, band=7, pilasters=False)
    niche(R, 0, 6, 1, "east", "urn")
    niche(R, 6, 2, 6, "west", "bones")
    for z in (4, 8): lamp(R, 3, top, z, 2)
    if v == 0:
        pots(R, [(1, 6, 2, "candles"), (5, 2, 4, "surn"), (1, 2, 8, "urn")])
    else:
        heap(R, [(1, 1, 5, 2), (2, 1, 5, 2), (1, 2, 5, 1), (1, 9, fy, 1), (5, 9, fy, 1)])
        pots(R, [(5, 6, 2, "bones"), (5, 2, 4, "torso"), (1, 2, 8, "web")])
    return R


def tomb_bend(v=0):
    """A corner with a statue niche: two short ways meeting round a massive pier, the jackal guardian in its niche looking down the west
    way, a fallen drum and drifted sand in the angle. Its variant is the same corner with the niche robbed and the pier cracked."""
    R = new(9, 8, 9, 813, v)
    fy, top = 1, 5
    R.carve(3, fy + 1, 3, 5, top, 7)                                                               # the south leg
    R.carve(1, fy + 1, 3, 7, top, 5)                                                               # the west leg
    R.floor(3, 3, 5, 7, fy, FLOOR); R.floor(1, 3, 7, 5, fy, FLOOR)
    R.door("south", 4, fy); R.door("west", 4, fy)
    for (x, z, f) in ((2, 2, "south"), (6, 2, "south"), (2, 6, "north"), (6, 6, "north")):
        if R.is_air(x, fy + 1, z): R.set(x, fy + 1, z, "cut_sandstone")
    statue(R, 6, fy, 4, "west") if v == 0 else stub(R, 6, 4, fy, 2, [(6, 5)])
    brazier(R, 2, fy, 4)
    niche(R, 2, 2, 2, "south", "urn" if v == 0 else "skull")
    niche(R, 7, 2, 3, "west", "pot")
    mural(R, [(x, 2) for x in range(3, 6)], [(4, "oyo"), (3, "bcb")], "south")
    lamp(R, 4, top, 5, 1)
    if v == 0:
        pots(R, [(3, 2, 7, "surn"), (5, 2, 7, "sourn"), (1, 2, 5, "candles")])
    else:
        heap(R, [(3, 8, fy, 1), (4, 8, fy, 2), (5, 8, fy, 1), (1, 3, fy, 1)])
        pots(R, [(3, 2, 7, "bones"), (5, 2, 7, "web"), (1, 2, 5, "torso")])
    return R


# ---- the traps and the treasure ------------------------------------------------------------------
def dart_gallery(v=0):
    """The Dart Gallery: a long processional way, a row of sarcophagi down its spine for cover, a gallery on the east wall over the north and
    south ends, and carved eyes in the west pilasters that fire poison darts across the aisle on a slow pulse. Its variant has lost the gallery's
    north end to a roof fall and sand blown over the coffins."""
    R = new(11, 9, 23, 817, v)
    fy, top = 1, 7
    hollow(R, 1, 1, 9, 21, fy, top)
    R.floor(7, 2, 9, 9, 3, [("cut_sandstone", 1)])
    R.floor(7, 13, 9, 20, 3, [("cut_sandstone", 1)])
    R.railing(7, 2, 9, 9, 4, gaps=((7, 9),)); R.railing(7, 13, 9, 20, 4, gaps=((7, 13),))
    R.flight(6, 9, "east", 1, 3, width=2); R.flight(6, 13, "east", 1, 3, width=2)
    R.door("west", 3, fy); R.door("east", 11, fy); R.door("north", 5, fy)
    frieze(R, 1, 1, 9, 21, fy, top, step=4, band=5, pilasters=False)
    for z in (4, 8, 12, 16, 20):
        R.set(1, 2, z, "chiseled_sandstone"); R.set(1, 3, z, "blue_terracotta")
        dart(R, 1, 3, z, "east", 32, (z // 4) % 2, length=10 + (z % 3) * 4)
        R.set(9, 2, z, "chiseled_sandstone") if R.is_air(9, 2, z) else None
    for z, w in ((5, "north"), (10, "north"), (15, "north")):
        coffin(R, 5, fy, z, w, gold=(z == 10), open_=(v == 1 and z == 10))
    for z in (2, 7, 12, 17):
        niche(R, 0, 3, z, "east", "bones" if (z + v) % 4 else "urn")
    for (x, z) in ((2, 2), (8, 2), (2, 20), (8, 20)): lamp(R, x, top, z, 2)
    brazier(R, 3, fy, 1); brazier(R, 7, fy, 21)
    if v == 0:
        pots(R, [(2, 2, 19, "urn"), (8, 2, 3, "ourn"), (2, 2, 4, "candles"), (8, 2, 18, "candles"),
                 (8, 4, 9, "pot"), (8, 4, 15, "surn"), (2, 2, 10, "bones"), (8, 2, 10, "skull")])
    else:
        heap(R, [(7, 2, 1, 1), (8, 2, 1, 1), (7, 3, 1, 1), (2, 19, fy, 1), (3, 20, fy, 1), (8, 21, fy, 1)])
        pots(R, [(2, 2, 19, "torso"), (8, 2, 3, "skull"), (2, 2, 4, "bones"), (8, 2, 18, "web"),
                 (8, 4, 9, "web"), (2, 2, 10, "bones")])
        R.air(3, top, 18); R.air(4, top, 18); R.air(3, top, 17)
    for (x, y, z, w) in ((3, 2, 5, "melee"), (7, 2, 8, "skirmisher"), (3, 2, 14, "melee"), (7, 2, 16, "ranged"),
                         (8, 4, 6, "ranged"), (8, 4, 18, "support")):
        R.marker(x, y, z, w)
    return R


def false_floor(v=0):
    """The False Floor: a field of glyph tiles over a robbed undercroft, most of the tiles drop or throw fire when stepped on, and the one safe
    line is painted on the south wall. A ladder in the field's north-west corner climbs back out of the undercroft; the treasure is down there.
    Its variant has weakened more of the field and brought sand down into the undercroft."""
    R = new(15, 10, 17, 818, v)
    fy, top = 1, 8
    hollow(R, 1, 1, 13, 15, fy, top)
    R.platform(1, 1, 13, 15, 4, top=FLOOR, rail=False)
    R.pit(4, 4, 9, 12, 4, 3)
    hole = {(6, 5), (7, 5), (6, 6), (7, 6)}
    for x in range(4, 10):
        for z in range(4, 13):
            if (x, z) in hole: continue
            if z == 8 or (x, z) in ((5, 4), (8, 5), (5, 12), (8, 12)): R.set(x, 4, z, C + "polished_sandstone")
            elif (x + z) % 2 == 0: falling(R, x, 4, z)
            else: ignite(R, x, 4, z)
    for (x, z) in ((5, 5), (8, 5), (5, 6), (8, 6), (6, 7), (7, 7), (6, 4), (7, 4)): R.set(x, 5, z, "sandstone_wall")
    R.ladder(4, 4, 1, 4, "east")
    R.air(4, 4, 4)
    R.door("west", 8, 4); R.door("east", 8, 4); R.door("north", 7, 4)
    frieze(R, 1, 1, 13, 15, 4, top, step=4, band=6, plinth="cut_red_sandstone")
    mural(R, [(x, 16) for x in range(4, 10)], [(6, "lllggg")], "north")
    mural(R, [(x, 16) for x in range(4, 10)], [(5, "bbbbbb")], "north")
    R.event(12, 4, 2, "lights at=3 flicker=true", base="minecraft:air")
    # the undercroft: the robbed burial the false floor guards
    coffin(R, 5, fy, 6, "east", gold=True)
    for (x, z) in ((8, 10), (9, 6)): R.set(x, 2, z, "chest", facing="north")
    pots(R, [(7, 2, 4, "gold"), (8, 2, 4, "skull"), (4, 2, 10, "urn"), (5, 2, 11, "ourn"), (9, 2, 4, "pot"), (7, 2, 10, "candles")])
    for (x, z) in ((4, 6), (9, 11)): brazier(R, x, fy, z)
    if v == 1:
        heap(R, [(4, 2, 4, 2), (5, 2, 4, 1), (4, 3, 4, 1), (9, 3, 11, 1), (10, 2, 11, 1)])
        for (x, z) in ((5, 5), (8, 10)): falling(R, x, 4, z)
    for (x, z) in ((2, 2), (12, 2), (2, 14), (12, 14)): lamp(R, x, top, z, 2)
    if v == 0:
        pots(R, [(2, 2, 4, "urn"), (12, 2, 4, "ourn"), (2, 2, 14, "surn"), (12, 2, 14, "sourn"),
                 (2, 5, 8, "candles"), (12, 5, 8, "candles"), (7, 2, 4, "pot")])
    else:
        pots(R, [(2, 2, 4, "torso"), (12, 2, 4, "skull"), (2, 2, 14, "bones"), (2, 5, 8, "web"), (12, 5, 8, "bones")])
        heap(R, [(11, 2, 3, 1), (12, 2, 3, 1), (10, 3, 2, 1)])
    for (x, y, z, w) in ((5, 5, 5, "melee"), (8, 5, 10, "skirmisher"), (3, 5, 8, "ranged"), (11, 5, 8, "ranged"),
                         (7, 2, 6, "brute"), (9, 2, 10, "support")):
        R.marker(x, y, z, w)
    return R


def sinking_gallery(v=0):
    """The Sinking Gallery: a nave between two raised side galleries, a stone bridge over it, and a flood that rises out of the floor as the fight
    goes on. The galleries stay dry; the bridge begins to fall away on the second wave. Its variant has already lost half the bridge and drifted
    sand onto the east gallery."""
    R = new(19, 11, 15, 820, v)
    fy, top = 1, 8
    hollow(R, 1, 1, 17, 13, fy, top)
    R.platform(2, 2, 4, 12, 3, top=FLOOR, rail=False)
    R.platform(14, 2, 17, 12, 3, top=FLOOR, rail=False)
    R.railing(2, 2, 4, 12, 4, gaps=((4, 3), (4, 7), (4, 8), (4, 11)))
    R.railing(14, 2, 17, 12, 4, gaps=((14, 3), (14, 7), (14, 8), (14, 11)))
    for (x, z, f) in ((5, 3, "west"), (5, 11, "west"), (13, 3, "east"), (13, 11, "east")):
        R.flight(x, z, f, 1, 3, width=2)
    R.floor(5, 7, 13, 8, 3, [("cut_sandstone", 1)])
    for x in range(6, 13):
        R.set(x, 4, 6, "sandstone_wall"); R.set(x, 4, 9, "sandstone_wall")
    R.door("north", 9, fy); R.door("south", 9, fy); R.door("east", 7, 3)
    frieze(R, 1, 1, 17, 13, fy, top, step=4, band=6)
    for (x, z) in ((6, 5), (12, 5), (6, 9), (12, 9)):
        column(R, x, z, fy, top, band="lapis_block")
    for (x, z) in ((5, 3), (13, 3), (5, 11), (13, 11)): brazier(R, x, fy, z)
    R.event(9, 1, 7, "rise fluid=water h=2 r=6 every=100 from=1", base="minecraft:air")
    R.event(7, 3, 7, "crumble r=3 depth=1 at=2", base="minecraft:cut_sandstone")
    R.event(11, 3, 8, "crumble r=3 depth=1 at=3", base="minecraft:cut_sandstone")
    if v == 1:
        for (x, z) in ((8, 7), (9, 7), (10, 7), (8, 8), (9, 8)): R.air(x, 3, z)
        heap(R, [(14, 2, 3, 1), (15, 2, 3, 1), (14, 3, 3, 1), (15, 11, 3, 1)])
    for (x, z) in ((3, 3), (15, 3), (3, 11), (15, 11)): lamp(R, x, top, z, 2)
    if v == 0:
        pots(R, [(3, 4, 4, "urn"), (15, 4, 4, "ourn"), (3, 4, 10, "surn"), (15, 4, 10, "sourn"),
                 (3, 4, 7, "candles"), (15, 4, 7, "candles"), (9, 2, 2, "pot"), (9, 2, 12, "pot")])
    else:
        pots(R, [(3, 4, 4, "torso"), (15, 4, 4, "skull"), (3, 4, 10, "bones"), (15, 4, 10, "web"),
                 (3, 4, 7, "web"), (9, 2, 2, "bones")])
    for (x, y, z, w) in ((9, 2, 7, "melee"), (6, 2, 4, "skirmisher"), (12, 2, 10, "skirmisher"), (3, 4, 7, "ranged"),
                         (15, 4, 7, "ranged"), (9, 4, 7, "brute"), (9, 4, 11, "support")):
        R.marker(x, y, z, w)
    return R


def treasury(v=0):
    """The Treasury: a spike gauntlet in the low west hall, then the gold vault raised beyond it, its dais and throne under a mezzanine of chests.
    The gauntlet's safe lanes are the gaps between the spike fields. Its variant has been robbed: the chests gaping, the throne overturned, gold
    spilled across the floor and the spikes half broken."""
    R = new(15, 10, 21, 821, v)
    fy, top = 1, 8
    hollow(R, 1, 1, 13, 19, fy, top)
    R.platform(1, 13, 13, 19, 3, top=FLOOR, rail=False)
    R.flight(6, 11, "south", 1, 3, width=3)
    R.balcony(10, 14, 13, 19, 6, deck="cut_sandstone", posts=0)
    R.ladder(13, 18, 3, 6, "west")
    R.door("west", 6, fy); R.door("east", 16, 3); R.door("south", 7, 3)
    frieze(R, 1, 1, 13, 19, fy, top, step=4, band=6)
    for z in (3, 5, 7, 9):
        for x in (2, 3, 5, 6, 8, 9, 11, 12):
            if not (v == 1 and (x + z) % 5 == 0): spike(R, x, fy, z, 30, (x + z) % 4)
    for (x, z) in ((3, 4), (11, 4), (3, 9), (11, 9)):
        column(R, x, z, fy, top, band="gold_block")
    for (x, z) in ((7, 2), (7, 12)): brazier(R, x, fy, z)
    # the vault: a dais and a throne, gold about it, the mezzanine of chests above the east side
    R.platform(6, 15, 8, 18, 4, top=[("gold_block", 1), ("cut_sandstone", 2)], rail=False)
    R.set(7, 5, 17, "chiseled_sandstone"); R.set(7, 6, 17, "gold_block"); R.set(7, 7, 17, "gilded_blackstone")
    for (x, z) in ((3, 15), (11, 15), (5, 14), (9, 18)):
        R.set(x, 4, z, "gold_block") if R.is_air(x, 4, z) else None
    for (x, z) in ((2, 17), (12, 17), (4, 16), (10, 14)):
        R.set(x, 4, z, "chest", facing="north") if R.is_air(x, 4, z) else None
    if v == 1:
        R.air(7, 7, 17); R.set(7, 7, 17, "gold_block")
        for (x, z) in ((2, 17), (12, 17)): R.air(x, 4, z)
        heap(R, [(4, 16, 3, 1), (5, 16, 3, 1), (10, 14, 3, 1), (9, 3, fy, 1)])
        for (x, z) in ((8, 5), (9, 7), (11, 9)): R.set(x, fy, z, "smooth_sandstone")
    for (x, z) in ((2, 14), (12, 14), (2, 19), (12, 19)): lamp(R, x, top, z, 2)
    if v == 0:
        pots(R, [(2, 2, 2, "urn"), (12, 2, 2, "ourn"), (2, 2, 12, "surn"), (12, 2, 12, "sourn"),
                 (11, 7, 16, "chest"), (11, 7, 18, "chest"), (10, 7, 17, "pot"), (7, 5, 18, "gold")])
    else:
        pots(R, [(2, 2, 2, "torso"), (12, 2, 2, "skull"), (2, 2, 12, "bones"), (12, 2, 12, "web"),
                 (10, 7, 17, "web"), (11, 7, 16, "bones")])
    for (x, y, z, w) in ((4, 2, 6, "melee"), (10, 2, 6, "skirmisher"), (4, 2, 10, "brute"), (9, 2, 10, "melee"),
                         (7, 4, 16, "brute"), (3, 4, 17, "ranged"), (11, 4, 16, "ranged"), (7, 7, 15, "support")):
        R.marker(x, y, z, w)
    return R


def embalming_house(v=0):
    """The Embalming House: the necropolis's work floor, mud-brick walls, a drain of ignite tiles down its middle, stone tables either side with
    canopic jars, natron and linen, and fire-charge dispensers set in the end walls. Its variant has burned the roof beams, scattered the tables
    and spilled a drift of sand over the south end."""
    R = new(17, 9, 15, 819, v)
    fy, top = 1, 7
    hollow(R, 1, 1, 15, 13, fy, top, floor=WORN)
    R.platform(2, 2, 14, 3, 2, top=[("cut_sandstone", 1)], rail=False)
    R.platform(2, 11, 14, 12, 2, top=[("cut_sandstone", 1)], rail=False)
    R.door("west", 7, fy); R.door("east", 7, fy); R.door("north", 8, fy)
    frieze(R, 1, 1, 15, 13, fy, top, step=4, band=5, plinth="mud_bricks", glyph=C + "polished_sandstone")
    for x in range(2, 15):
        if x % 3 != 0 and not R._near_door(x, 7):
            ignite(R, x, fy, 7)
    for (x0, z0) in ((4, 2), (10, 2), (4, 11), (10, 11)):
        R.set(x0, 3, z0, "smooth_sandstone_slab", type="bottom"); R.set(x0 + 1, 3, z0, "smooth_sandstone_slab", type="bottom")
        R.set(x0, 2, z0, "cut_sandstone"); R.set(x0 + 1, 2, z0, "cut_sandstone")
        pots(R, [(x0 + 2, 3, z0, "pot"), (x0 + 3, 3, z0, "candles")])
    for (x, z, f) in ((1, 4, "east"), (1, 10, "east"), (15, 4, "west"), (15, 10, "west")):
        R.dispenser(x, 2, z, f, item="minecraft:fire_charge", count=64)
        R.pulse(x - FACES[f][0], 2, z - FACES[f][1], 48, z % 3, 6, 2)
    for (x, z) in ((3, 5), (12, 5), (3, 9), (12, 9)): brazier(R, x, fy, z)
    for (x, z) in ((2, 7), (14, 7)): lamp(R, x, top, z, 1)
    # the work floor: benches, jars, natron, linen, a body on the slab
    for (x, z) in ((7, 9), (8, 9), (7, 10), (8, 10)):
        R.set(x, 2, z, "smooth_sandstone_slab", type="bottom") if x == 7 else R.set(x, 2, z, "cut_sandstone")
    R.set(7, 3, 9, GY + "lying_skeleton", facing="east")
    pots(R, [(6, 2, 9, "urn"), (6, 3, 9, "candles"), (9, 2, 10, "pot"), (9, 3, 10, "candles"),
             (3, 2, 6, "barrel"), (13, 3, 6, "chest"), (3, 2, 10, "surn"), (13, 2, 10, "ourn")])
    if v == 0:
        pots(R, [(5, 3, 3, "surn"), (11, 3, 3, "sourn"), (5, 3, 12, "pot"), (11, 3, 12, "urn"),
                 (2, 2, 8, "candles"), (14, 2, 8, "candles")])
    else:
        heap(R, [(2, 11, 2, 2), (3, 11, 2, 2), (2, 12, 2, 1), (4, 11, 2, 1), (14, 3, 2, 1), (13, 3, 2, 1)])
        pots(R, [(5, 3, 3, "torso"), (11, 3, 3, "skull"), (5, 3, 12, "bones"), (11, 3, 12, "web"),
                 (2, 2, 8, "web"), (14, 2, 8, "bones")])
        R.air(5, top, 8); R.air(6, top, 8); R.air(5, top, 7); R.air(11, top, 4)
    for (x, y, z, w) in ((4, 3, 6, "melee"), (11, 3, 8, "brute"), (8, 2, 4, "skirmisher"), (8, 2, 11, "melee"),
                         (2, 2, 5, "ranged"), (14, 2, 9, "ranged")):
        R.marker(x, y, z, w)
    return R


# ---- the scarab pit, the obelisk court and the sunken barque ---------------------------------------
SCARAB = [
    "...l.l...",
    "..ooooo..",
    ".obbbbbo.",
    "obbbbbbbo",
    "obbbgbbbo",
    "obbbbbbbo",
    ".obbbbbo.",
    "..ooooo..",
    "...o.o...",
]


def scarab_pit(v=0):
    """The Scarab Pit: a mosaic scarab of blue and orange tile set in the floor of a sunken pit, its legs and wing-case rim studded with spike
    traps, the safe line running up its golden spine. A broad terrace rings the pit, with a balcony on either side reached by stairs; jackals
    stand at the corners. Its variant has sand poured into the pit's south end and opened a crack across the mosaic."""
    R = new(19, 12, 19, 814, v)
    fy, top = 1, 9
    hollow(R, 1, 1, 17, 17, fy, top)
    R.platform(1, 1, 17, 17, 3, top=FLOOR, rail=False)
    R.pit(5, 5, 13, 13, 3, 2, steps=[(9, 14, "north"), (9, 4, "south")])
    R.door("north", 9, 3); R.door("south", 9, 3); R.door("east", 3, 3)
    frieze(R, 1, 1, 17, 17, 3, top, step=4, band=6)
    names = {"o": "orange_glazed_terracotta", "b": "blue_glazed_terracotta", "l": "lapis_block", "g": "gold_block", "y": "yellow_glazed_terracotta"}
    for r, row in enumerate(SCARAB):
        for c, ch in enumerate(row):
            if ch == ".": continue
            n = names[ch]
            R.set(5 + c, 1, 5 + r, n, **({"facing": "north"} if "glazed" in n else {}))
    for (x, z) in ((7, 5), (11, 5), (5, 7), (13, 7), (5, 8), (13, 8), (5, 10), (13, 10), (5, 11), (13, 11), (7, 13), (11, 13)):
        if v == 0 or z < 11: spike(R, x, 1, z, 24, (x + z) % 4)
    # the terraces and the two side balconies
    for (x0, z0, x1, z1, gap) in ((1, 4, 3, 11, ((2, 11), (3, 11))), (15, 4, 17, 11, ((15, 11), (16, 11), (17, 11)))):
        R.balcony(x0, z0, x1, z1, 6, deck="cut_sandstone", posts=5, gaps=gap)
    R.flight(2, 14, "north", 3, 6, width=2); R.flight(16, 14, "north", 3, 6, width=2)
    for (x, z) in ((4, 4), (14, 4), (4, 14), (14, 14)):
        statue(R, x, 3, z, "east" if x < 9 else "west")
    for (x, z) in ((4, 9), (14, 9), (9, 3), (9, 15)): brazier(R, x, 3, z)
    for (x, z) in ((2, 2), (16, 2), (2, 16), (16, 16)): lamp(R, x, top, z, 2)
    if v == 0:
        pots(R, [(2, 4, 4, "urn"), (16, 4, 4, "ourn"), (2, 7, 2, "candles"), (16, 7, 2, "candles"),
                 (9, 2, 5, "pot"), (9, 2, 13, "surn"), (4, 2, 9, "bones"), (14, 2, 9, "skull")])
    else:
        heap(R, [(9, 12, 1, 1), (10, 12, 1, 1), (9, 13, 1, 2), (10, 13, 1, 2), (11, 13, 1, 1), (8, 13, 1, 1), (17, 3, 3, 1)])
        pots(R, [(2, 4, 4, "torso"), (16, 4, 4, "skull"), (9, 2, 5, "web"), (4, 2, 9, "bones"), (14, 2, 9, "web")])
        R.set(9, 1, 9, "cracked_polished_blackstone_bricks") if R.is_air(9, 2, 9) else None
    for (x, y, z, w) in ((9, 2, 9, "melee"), (6, 2, 10, "skirmisher"), (12, 2, 8, "skirmisher"), (4, 4, 9, "ranged"),
                         (14, 4, 9, "ranged"), (2, 7, 6, "brute"), (16, 7, 6, "support"), (9, 4, 3, "flyer")):
        R.marker(x, y, z, w)
    return R


def obelisk_court(v=0):
    """The Obelisk Court: a stepped plinth of three low terraces rising to a pierced obelisk, its 3x3 shaft cut through with a cross of holes at
    two heights, all inside a cloister of lotus columns carrying a gallery. A broad stair climbs the plinth's south face, a ladder on the east wall
    up to the gallery. Its variant has cracked the obelisk and thrown down a column of the cloister."""
    R = new(21, 14, 21, 815, v)
    fy, top = 1, 11
    hollow(R, 1, 1, 19, 19, fy, top)
    R.platform(6, 6, 14, 14, 2, top=FLOOR, rail=False)
    R.platform(7, 7, 13, 13, 3, top=FLOOR, rail=False)
    R.platform(8, 8, 12, 12, 4, top=FLOOR, rail=False)
    R.flight(9, 15, "north", 1, 2, width=3)
    R.door("north", 10, fy); R.door("south", 10, fy); R.door("west", 10, fy)
    frieze(R, 1, 1, 19, 19, fy, top, step=4, band=7)
    # the obelisk: a 3x3 shaft on the top terrace, pierced twice
    for y in range(5, 11):
        for x in range(9, 12):
            for z in range(8, 11): R.set(x, y, z, "cut_sandstone")
    for y in (7, 9):
        for (x, z) in ((10, 8), (10, 9), (10, 10), (9, 9), (11, 9)): R.air(x, y, z)
    for x in range(9, 12):
        for z in range(8, 11):
            R.set(x, 5, z, "chiseled_sandstone"); R.set(x, 11, z, "chiseled_sandstone")
    R.set(10, 11, 9, "gold_block")
    if v == 1:
        R.air(10, 8, 9); R.air(10, 8, 8); R.air(11, 8, 9); R.air(9, 9, 9)
    # the cloister gallery on its columns: one continuous ring, railed on its inner edge
    for (x0, z0, x1, z1) in ((1, 1, 19, 3), (1, 17, 19, 19), (1, 4, 3, 16), (17, 4, 19, 16)):
        R.floor(x0, z0, x1, z1, 7, [("cut_sandstone", 1)])
    for x in range(4, 17): R.set(x, 8, 3, "sandstone_wall"); R.set(x, 8, 17, "sandstone_wall")
    for z in range(4, 17): R.set(3, 8, z, "sandstone_wall"); R.set(17, 8, z, "sandstone_wall")
    for z in (4, 8, 12, 16):
        if not (v == 1 and z == 12): column(R, 3, z, 1, 6)
        if not (z == 12): column(R, 17, z, 1, 6)
    for x in (4, 8, 12, 16):
        column(R, x, 3, 1, 6); column(R, x, 17, 1, 6)
    if v == 1: stub(R, 17, 12, 1, 3, [(16, 12)])
    R.ladder(19, 9, 1, 7, "west")
    for (x, z) in ((4, 4), (16, 4), (4, 16), (16, 16)):
        statue(R, x, fy, z, "south" if z < 10 else "north")
    for (x, z) in ((5, 9), (15, 9), (10, 5), (10, 15)): brazier(R, x, fy, z)
    for (x, z) in ((2, 2), (18, 2), (2, 18), (18, 18)): lamp(R, x, top, z, 2)
    if v == 0:
        pots(R, [(2, 2, 2, "urn"), (18, 2, 2, "ourn"), (2, 2, 18, "surn"), (18, 2, 18, "sourn"),
                 (10, 2, 3, "candles"), (10, 2, 17, "candles"), (8, 5, 11, "pot"), (12, 5, 11, "urn")])
    else:
        heap(R, [(2, 2, fy, 2), (3, 2, fy, 1), (2, 3, fy, 1), (18, 2, fy, 2), (17, 2, fy, 1), (10, 2, fy, 1)])
        pots(R, [(2, 2, 2, "torso"), (18, 2, 2, "skull"), (2, 2, 18, "bones"), (10, 2, 3, "web"), (8, 5, 11, "bones")])
    for (x, y, z, w) in ((10, 3, 10, "brute"), (8, 3, 9, "melee"), (12, 3, 9, "melee"), (10, 5, 10, "ranged"),
                         (4, 2, 9, "ranged"), (16, 2, 9, "skirmisher"), (9, 5, 11, "skirmisher"), (10, 2, 16, "support")):
        R.marker(x, y, z, w)
    return R


def sunken_barque(v=0):
    """The Sunken Barque: a royal boat of dark oak beached in a flooded basin, its deck at the waterline, a gold shrine raised on its stern; quays
    ring the water with bollards and chains, and a gangway climbs from the deck to the west quay. Its variant has started the boat's strakes,
    spilled its cargo into the water and buried the south quay in sand."""
    R = new(23, 12, 17, 816, v)
    fy, top = 1, 9
    hollow(R, 1, 1, 21, 15, fy, top)
    R.platform(1, 1, 21, 15, 4, top=FLOOR, rail=False)
    R.pit(6, 5, 16, 11, 4, 3)
    for x in range(6, 17):
        for z in range(5, 12):
            for y in (1, 2): R.set(x, y, z, "water")
    R.door("west", 8, 4); R.door("east", 8, 4); R.door("north", 11, 4)
    frieze(R, 1, 1, 21, 15, fy, top, step=4, band=7)
    # the hull: a deck at the waterline, a gunwale of dark oak, pointed bow and stern
    deck = [(x, z) for x in range(8, 15) for z in range(6, 11)] + [(7, z) for z in (7, 8, 9)] + [(15, z) for z in (7, 8, 9)]
    for (x, z) in deck: R.set(x, 2, z, "dark_oak_planks")
    for (x, z) in deck:
        edge = (x, z) not in [(a, b) for a in range(8, 15) for b in range(7, 10)]
        if edge and (x, z) not in ((7, 8), (15, 8)): R.set(x, 3, z, "dark_oak_fence")
    R.set(11, 3, 8, "dark_oak_log"); R.set(11, 4, 8, "dark_oak_log"); R.set(11, 5, 8, "dark_oak_log")
    for x in (10, 11, 12):
        for z in (7, 8, 9): R.set(x, 7, z, "white_wool") if x == 11 or z == 8 else None
    for (x, z) in ((8, 7), (8, 9), (14, 7), (14, 9)): R.set(x, 3, z, "dark_oak_slab", type="bottom")
    R.flight(7, 8, "west", 2, 4, width=2)                                                            # the gangway to the west quay
    # the stern shrine, up three steps
    R.platform(14, 7, 16, 9, 5, top=[("chiseled_sandstone", 1), ("gold_block", 1)], rail=True, gaps=((14, 8),))
    R.flight(11, 8, "east", 2, 5, width=2)
    R.set(15, 6, 8, "gold_block"); R.set(15, 7, 8, GY + "altar", bloody="false")
    for (x, z) in ((14, 7), (14, 9)): brazier(R, x, 5, z)
    if v == 1:
        for (x, z) in ((9, 7), (10, 6), (12, 10)): R.air(x, 2, z); R.set(x, 2, z, "water")
        R.air(14, 5, 8)
    # the quays: bollards and chains, crates, a mooring ring
    for (x, z) in ((5, 4), (17, 4), (5, 12), (17, 12)):
        R.set(x, 5, z, "chiseled_sandstone"); R.set(x, 6, z, "chain", axis="y")
    for (x, z) in ((2, 2), (20, 2), (2, 14), (20, 14)): brazier(R, x, 4, z)
    for (x, z) in ((3, 8), (19, 8), (11, 2), (11, 14)): lamp(R, x, top, z, 2)
    if v == 0:
        pots(R, [(2, 2, 2, "urn"), (20, 2, 2, "ourn"), (2, 2, 14, "surn"), (20, 2, 14, "sourn"),
                 (3, 5, 7, "barrel"), (19, 5, 9, "chest"), (11, 2, 2, "pot"), (11, 2, 14, "candles")])
    else:
        heap(R, [(2, 12, 4, 2), (3, 12, 4, 1), (2, 13, 4, 2), (3, 13, 4, 1), (4, 13, 4, 1), (19, 3, 4, 1)])
        pots(R, [(2, 2, 2, "torso"), (20, 2, 2, "skull"), (2, 2, 14, "web"), (19, 5, 9, "bones"), (11, 2, 14, "web")])
    for (x, y, z, w) in ((10, 3, 8, "melee"), (12, 3, 8, "brute"), (8, 3, 7, "skirmisher"), (8, 3, 9, "ranged"),
                         (15, 6, 8, "ranged"), (4, 5, 8, "support"), (18, 5, 8, "skirmisher"), (11, 5, 3, "flyer")):
        R.marker(x, y, z, w)
    return R


# ---- the vertical rooms and the buried court ------------------------------------------------------
def shaft_tomb(v=0):
    """The Shaft Tomb: a square well sunk through the rock, its burial at the foot round a carved spine, and a stair winding up the four walls to a
    reliquary at the top. Dart traps are set in the spine, a run of falling tiles lies across the burial floor, and the drop from the stair is ever
    at your shoulder. Its variant has cracked the spine, dropped part of the top stair and robbed the reliquary."""
    R = new(13, 22, 13, 822, v)
    fy, top = 1, 19
    hollow(R, 1, 1, 11, 11, fy, top)
    frieze(R, 1, 1, 11, 11, fy, top, step=3, band=7, pilasters=False)
    # the burial at the foot of the well
    coffin(R, 5, fy, 7, "east", gold=True, open_=(v == 1))
    for (x, z) in ((4, 4), (8, 4), (4, 8), (8, 8)): brazier(R, x, fy, z)
    for (x, z) in ((4, 5), (5, 5), (4, 6)): R.air(x, 0, z); falling(R, x, fy, z)
    # the spine: a chiseled pillar up the middle of the well, its faces pierced by dart traps
    for y in range(2, top + 1): R.set(6, y, 6, "cut_sandstone")
    for y in (6, 12, 18): R.set(6, y, 6, "chiseled_sandstone")
    for (y, f) in ((7, "east"), (11, "north"), (15, "west")): dart(R, 6, y, 6, f, 40, y % 3, length=20)
    if v == 1:
        R.air(6, 11, 6); R.air(6, 12, 6); R.air(6, 5, 6); R.air(6, 6, 6)
    # the stair: four flights winding up the walls, landings at the corners
    R.flight(4, 9, "east", fy, 5, width=3)
    R.platform(8, 9, 11, 11, 5, top=FLOOR, rail=False)
    R.flight(9, 8, "north", 5, 9, width=3)
    R.balcony(9, 1, 11, 4, 9, deck=FLOOR, rail=False, posts=0)            # the upper landings hang open over the burial (solid, the top one walled
    R.flight(8, 3, "west", 9, 13, width=3)                                 # off the way onto the first flight: the walk check found it in 2026-11)
    R.balcony(1, 1, 4, 3, 13, deck=FLOOR, rail=False, posts=0)
    R.flight(3, 4, "south", 13, 17, width=3)
    R.balcony(1, 8, 3, 11, 17, deck=FLOOR, rail=False, posts=0)
    # the reliquary on the top landing
    R.set(2, 18, 9, "chest", facing="east"); R.set(1, 18, 10, "gold_block")
    R.set(3, 18, 10, "chiseled_sandstone"); R.set(3, 19, 10, "gold_block")
    if v == 1: R.air(2, 18, 9); R.set(1, 18, 10, "smooth_sandstone")
    R.door("west", 6, fy); R.door("north", 6, fy); R.door("east", 6, fy)
    for (x, z) in ((2, 2), (10, 2), (2, 10), (10, 10)): lamp(R, x, top, z, 2)
    if v == 0:
        pots(R, [(2, 2, 2, "urn"), (10, 2, 10, "ourn"), (2, 2, 10, "surn"), (10, 2, 2, "sourn"),
                 (2, 2, 5, "candles"), (10, 2, 7, "candles"), (4, 2, 10, "pot"), (8, 2, 2, "pot")])
    else:
        heap(R, [(2, 2, 1, 2), (3, 2, 1, 1), (2, 3, 1, 1), (10, 10, 1, 2), (9, 10, 1, 1), (4, 9, 1, 1)])
        pots(R, [(2, 2, 2, "torso"), (10, 2, 10, "skull"), (2, 2, 10, "bones"), (4, 2, 10, "web"), (8, 2, 2, "web")])
    for (x, y, z, w) in ((4, 2, 7, "melee"), (8, 2, 6, "melee"), (5, 6, 10, "skirmisher"), (10, 10, 6, "brute"),
                         (7, 10, 2, "ranged"), (2, 14, 2, "ranged"), (2, 18, 8, "support"), (8, 6, 4, "flyer")):
        R.marker(x, y, z, w)
    return R


def well_of_souls(v=0):
    """The Well of Souls: a five-square light well sunk through two stacked galleries, each ring colonnaded in lotus columns, its foot a sunken
    floor of soul sand and soul fire. Stairs climb the south and west rings; soul lanterns hang down the well on long chains. Its variant has
    thrown down part of the first gallery and choked the well's foot with sand."""
    R = new(15, 18, 15, 823, v)
    fy, top = 1, 15
    hollow(R, 1, 1, 13, 13, fy, top)
    frieze(R, 1, 1, 13, 13, fy, top, step=4, band=6, pilasters=False)
    # the well's foot: a sunken floor of soul sand, soul fire at its centre
    R.pit(5, 5, 9, 9, fy, 1, floor=[("soul_sand", 1)])
    R.set(7, fy, 7, "soul_fire")
    # the first gallery (y6) and the second (y11), each a ring round the well
    for y in (6, 11):
        R.balcony(1, 1, 13, 4, y, deck=[("cut_sandstone", 1)], posts=5, rail=False)
        R.balcony(1, 10, 13, 13, y, deck=[("cut_sandstone", 1)], posts=5, rail=False)
        R.balcony(1, 5, 4, 9, y, deck=[("cut_sandstone", 1)], posts=5, rail=False)
        R.balcony(10, 5, 13, 9, y, deck=[("cut_sandstone", 1)], posts=5, rail=False)
        for x in range(5, 10):
            R.set(x, y, 4, "sandstone_wall"); R.set(x, y, 10, "sandstone_wall")
        for z in range(5, 10):
            R.set(4, y, z, "sandstone_wall"); R.set(10, y, z, "sandstone_wall")
    # the colonnade: three orders of lotus columns at the well's corners
    for (x, z) in ((4, 4), (10, 4), (4, 10), (10, 10)):
        column(R, x, z, fy, 5, band="blue_terracotta")
        column(R, x, z, 6, 10, band="lapis_block")
        column(R, x, z, 11, 14, band="blue_terracotta")
    if v == 1:
        R.air(4, 7, 10); R.air(4, 7, 10); R.air(4, 6, 10); R.air(5, 6, 10); R.air(6, 6, 10)
        heap(R, [(6, 7, 0, 2), (7, 7, 0, 2), (8, 7, 0, 1), (7, 8, 0, 1)])
        R.air(10, 12, 4); R.air(10, 11, 4)
    # the stairs: south ring up to the first gallery, west ring up to the second, each through a well cut in the gallery above it
    R.flight(3, 11, "east", fy, 6, width=2)
    R.flight(2, 3, "south", 6, 11, width=2)
    for x in (5, 6):
        for z in (11, 12): R.air(x, 6, z)
    for x in (2, 3):
        for z in (5, 6): R.air(x, 11, z)
    R.door("west", 7, fy); R.door("north", 7, fy); R.door("east", 11, 6)
    # the soul lanterns down the well
    for (x, z, n) in ((7, 7, 10), (5, 5, 7), (9, 9, 5), (5, 9, 8), (9, 5, 6)):
        for i in range(n): R.set(x, top - i, z, "chain", axis="y")
        R.set(x, top - n, z, "soul_lantern", hanging="true")
    for (x, z) in ((2, 2), (12, 2), (2, 12), (12, 12)): brazier(R, x, fy, z)
    for (x, z) in ((2, 7), (12, 7), (7, 2), (7, 12)): lamp(R, x, top, z, 2)
    if v == 0:
        pots(R, [(2, 2, 2, "urn"), (12, 2, 2, "ourn"), (2, 2, 12, "surn"), (12, 2, 12, "sourn"),
                 (6, 6, 3, "candles"), (8, 6, 3, "candles"), (3, 7, 7, "skull"), (11, 7, 7, "bones")])
    else:
        pots(R, [(2, 2, 2, "torso"), (12, 2, 2, "skull"), (2, 2, 12, "web"), (6, 6, 3, "bones"), (8, 6, 3, "web")])
    for (x, y, z, w) in ((7, 2, 7, "brute"), (4, 2, 6, "melee"), (10, 2, 8, "melee"), (3, 7, 7, "ranged"),
                         (11, 7, 7, "ranged"), (7, 7, 3, "skirmisher"), (7, 12, 11, "support"), (2, 7, 11, "flyer")):
        R.marker(x, y, z, w)
    return R


def sand_court(v=0):
    """The Sand Court: a royal court half swallowed by a dune, which pours in through a fallen roof in its south-east quarter. A colonnade on the
    north terrace and a gallery on the west wall still stand above the sand; the dune climbs in one-block steps to the breach. Its variant has
    brought down more of the roof, buried the terrace stair and split the colonnade."""
    R = new(23, 13, 19, 824, v)
    fy, top = 1, 10
    hollow(R, 1, 1, 21, 17, fy, top)
    frieze(R, 1, 1, 21, 17, fy, top, step=4, band=6, pilasters=False)
    # the dune: a low cone spilling from the south-east breach
    for x in range(2, 22):
        for z in range(5, 18):
            d = math.hypot(x - 16, z - 12)
            h = max(0, min(7, int(9 - d)))
            for y in range(2, h + 2):
                R.set(x, y, z, "sand" if (x * 3 + z) % 7 else "sandstone")
    # the fallen roof: a breach over the dune's head, its rim broken
    for x in range(13, 21):
        for z in range(9, 16):
            R.air(x, top, z); R.air(x, top + 1, z); R.air(x, top + 2, z)
    if v == 1:
        for x in range(10, 22):
            for z in range(7, 18): R.air(x, top + 1, z); R.air(x, top + 2, z)
    for (x, z) in ((13, 9), (14, 9), (13, 10), (20, 14), (20, 15), (19, 15)):
        R.set(x, top + 1, z, "smooth_sandstone_slab", type="bottom")
    R.set(14, top + 1, 14, "sandstone"); R.set(19, top + 1, 8, "sandstone")
    # the north terrace and its broken colonnade
    R.platform(1, 1, 21, 4, 3, top=FLOOR, rail=False)
    R.flight(10, 5, "north", fy, 3, width=3)
    for x in (3, 7, 11):
        column(R, x, 4, 3, 6, band="blue_terracotta") if not (v == 1 and x == 7) else stub(R, x, 4, 3, 2, [(x, 5)])
    for x in (15, 19):
        stub(R, x, 4, 3, 1 + (x % 2), [(x - 1, 5)])
    # the west gallery and the upper court gallery
    R.balcony(1, 5, 4, 16, 5, deck=FLOOR, posts=5, rail=False)
    R.flight(2, 4, "south", 3, 5, width=2)
    for z in range(5, 17): R.set(4, 5, z, "sandstone_wall")                                       # the gallery's flush parapet
    if v == 1:
        R.air(3, 6, 8); R.air(3, 6, 9); R.air(2, 6, 8); R.set(3, 5, 8, "smooth_sandstone_slab", type="top")
    # the court's furniture: statues, broken drums, a robbed altar
    for (x, z) in ((3, 7), (19, 3), (6, 14)):
        if R.is_air(x, fy + 1, z): statue(R, x, fy, z, "east" if x < 11 else "west")
    for (x, z) in ((2, 16), (9, 8), (12, 6)):
        stub(R, x, z, fy, 2, [(x + 1, z)])
    R.set(6, 2, 16, "chiseled_sandstone"); R.set(6, 3, 16, "gold_block")
    R.set(6, 4, 16, "chiseled_sandstone") if R.is_air(6, 4, 16) else None
    R.set(7, 2, 16, "cut_sandstone"); R.set(5, 2, 16, "cut_sandstone")
    for (x, z) in ((1, 7), (1, 10), (1, 15)): brazier(R, x, 5, z)
    for (x, z) in ((2, 2), (20, 2), (2, 17), (20, 17)): lamp(R, x, top, z, 2)
    R.door("west", 9, fy); R.door("north", 5, fy); R.door("south", 5, fy)
    if v == 0:
        pots(R, [(2, 2, 2, "urn"), (20, 2, 2, "ourn"), (2, 2, 17, "surn"), (20, 2, 17, "sourn"),
                 (8, 4, 3, "candles"), (6, 4, 3, "candles"), (12, 6, 8, "pot"), (16, 8, 13, "chest")])
    else:
        heap(R, [(20, 17, 1, 3), (19, 17, 1, 2), (20, 16, 1, 2), (12, 8, 1, 2), (13, 8, 1, 1)])
        pots(R, [(2, 2, 2, "torso"), (20, 2, 17, "skull"), (8, 4, 3, "bones"), (12, 6, 8, "web"), (16, 8, 13, "web")])
    for (x, y, z, w) in ((5, 2, 9, "melee"), (12, 2, 15, "brute"), (16, 6, 10, "skirmisher"), (10, 2, 7, "ranged"),
                         (3, 6, 12, "ranged"), (7, 8, 4, "support"), (18, 8, 14, "brute"), (4, 4, 2, "flyer")):
        R.marker(x, y, z, w)
    return R


# ---- building ------------------------------------------------------------------------------------
ROOMS = {"dig_site": (dig_site, 2), "hall_of_judgement": (hall_of_judgement, 2), "royal_burial": (royal_burial, 2),
         "scarab_pit": (scarab_pit, 2), "obelisk_court": (obelisk_court, 2), "sunken_barque": (sunken_barque, 2),
         "dart_gallery": (dart_gallery, 2), "false_floor": (false_floor, 2), "embalming_house": (embalming_house, 2),
         "sinking_gallery": (sinking_gallery, 2), "treasury": (treasury, 2),
         "shaft_tomb": (shaft_tomb, 2), "well_of_souls": (well_of_souls, 2), "sand_court": (sand_court, 2),
         "hypostyle": (hypostyle, 2), "sarcophagus_hall": (sarcophagus_hall, 2), "canopic_store": (canopic_store, 2), "jackal_shrine": (jackal_shrine, 1),
         "tomb_corridor": (tomb_corridor, 2), "tomb_stair": (tomb_stair, 2), "tomb_bend": (tomb_bend, 2)}
PASSAGES = {"tomb_corridor", "tomb_stair", "tomb_bend"}
CHECK = {"jackal_shrine": dict(show=("quiet",)), "dig_site": dict(show=("quiet",)),
         "hall_of_judgement": dict(max_open=0.2), "royal_burial": dict(max_open=0.35),
         **{p: dict(show=("quiet", "flat"), max_open=1.0) for p in PASSAGES}}


def make(name, draft=None):
    """Builds room {name} and its variants (name_b, ...), checks each, and writes them; a variant must match the room's size and doorways."""
    fn, n = ROOMS[name]
    first = None
    for v in range(n):
        R = fn(v)
        nm = name if v == 0 else f"{name}_{'bcdefgh'[v - 1]}"
        chk = {"max_open": 0.12, **CHECK.get(name, {})}
        if "quiet" not in chk.get("show", ()): auto_markers(R)
        sig = ((R.sx, R.sy, R.sz), sorted(p for p, (b, _) in R.b.items() if b.endswith("jigsaw")))
        if first is None: first = sig
        elif sig != first: raise SystemExit(f"{nm}: its size or doorways differ from {name}'s")
        check(R, nm, **chk)
        R.write(FOLDER, nm, path=os.path.join(draft, nm + ".nbt") if draft else None)


if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="*"); a.add_argument("--draft")
    o = a.parse_args()
    for name in (o.rooms or ROOMS): make(name, o.draft)
