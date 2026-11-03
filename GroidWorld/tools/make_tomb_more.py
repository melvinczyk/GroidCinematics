"""More Cursed Tomb rooms (docs/delve/tomb.md): the great hypogeum (a big fight), the embalmers' stair (tall), the scribes' archive, the spear
gauntlet (a trap) and the offering hall, in the tomb's own joinery (make_tomb_rooms.py).

    python3 tools/make_tomb_more.py [room ...] [--draft DIR]      (from GroidWorld/)
"""
import argparse, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import make_tomb_rooms as T
import delve_decor as dec
from delve_parts import spiral
from make_tomb_rooms import (new, hollow, frieze, column, stub, pier, coffin, brazier, lamp, niche, heap, dart, spike, pots, statue, ignite,
                             falling, FLOOR, WORN, MASS, GY)
from delve_kit import check, auto_markers

CS = "cut_sandstone"
SS = "smooth_sandstone"


def great_hypogeum(v=0):
    """The Great Hypogeum (a big fight): the under-hall of a king's funeral rites. A worn floor between four rows of piers, a stepped pit at its
    heart with a gilded sarcophagus and a brazier on each corner, galleries along the west and east walls (a stair up each south end) joined
    by a walkway over the north entrance. Doors: west, east and south (the floor), north (the walkway).
    Variant b: the pit's sarcophagus is gone, its floor is sand, and two piers lie fallen across the hall."""
    R = new(35, 16, 31, 901, v)
    fy, top = 3, 14
    hollow(R, 1, 1, 33, 29, fy, top, WORN)
    R.pit(14, 11, 20, 19, fy, 2, steps=[(17, 10, "south"), (17, 20, "north"), (13, 15, "east"), (21, 15, "west")])
    gy = fy + 5
    R.balcony(1, 3, 4, 22, gy, deck=CS, rail=True, posts=6)
    R.balcony(30, 3, 33, 22, gy, deck=CS, rail=True, posts=6)
    R.balcony(5, 1, 29, 3, gy, deck=CS, rail=True, posts=6)
    R.flight(1, 27, "north", fy, gy, width=2)
    R.flight(32, 27, "north", fy, gy, width=2)
    for z in (6, 12, 18, 24):
        for x in (7, 11, 23, 27):
            if v == 1 and z in (12, 18) and x in (11, 23): stub(R, x, z, fy, 2, fallen=[(x + 1, z + 1), (x + 2, z), (x, z + 2)])
            else: pier(R, x, z, fy, top - 1, courses=(3, 8))
    if v == 0:
        coffin(R, 15, 1, 15, "east", gold=True)
    else:
        for x in range(15, 20):
            for z in range(13, 18): R.set(x, 1, z, "sand")
        heap(R, [(16, 14, 1, 1), (18, 16, 1, 2), (17, 17, 1, 1), (15, 15, 1, 1)])
    for (x, z) in ((13, 10), (21, 10), (13, 20), (21, 20)): brazier(R, x, fy, z)
    R.door("west", 15, fy); R.door("east", 15, fy); R.door("south", 17, fy); R.door("north", 17, gy)
    frieze(R, 1, 1, 33, 29, fy, top, step=6, band=gy + 2)
    for (x, z) in ((9, 15), (25, 15), (17, 5), (17, 25), (5, 9), (29, 21)): lamp(R, x, top, z, 3)
    for z in (9, 15, 21):
        niche(R, 0, fy + 1, z, "east", "bones" if (z + v) % 3 else "urn"); niche(R, 34, fy + 1, z, "west", "skull" if z % 2 else "candles")
    dec.sack(R, 3, fy + 1, 28); dec.urn(R, 32, gy + 1, 4); dec.crates(R, 2, fy + 1, 2, 2); dec.candles(R, 6, gy + 1, 2, 3)
    dec.web(R, 1, top - 1, 1); dec.web(R, 33, top - 1, 29); dec.jar(R, 33, gy + 1, 7); dec.skulls(R, 2, gy + 1, 20)
    for (x, y, z, w) in ((5, fy + 1, 8, "melee"), (30, fy + 1, 8, "melee"), (17, fy + 1, 6, "skirmisher"), (17, fy + 1, 25, "melee"),
                         (9, fy + 1, 15, "melee"), (25, fy + 1, 15, "skirmisher"), (3, gy + 1, 14, "ranged"), (32, gy + 1, 14, "ranged"),
                         (17, gy + 1, 2, "ranged"), (17, 2, 15, "brute")):
        R.marker(x, y, z, w)
    return R


def embalmers_stair(v=0):
    """The Embalmers' Stair (vertical): a tall square shaft round a canopic pier, its stair a spiral of three flights up the walls to a ring
    gallery near the roof; burial niches along every flight, braziers on the landings, a great chain and its scale-pan hung in the well.
    Doors: the foot (south), the first landing (north), the gallery (north). Variant b: the first landing's flight has crumbled into a ramp
    of sand and rubble (the stair is walkable still, but the pier's foot is buried)."""
    R = new(15, 36, 15, 902, v)
    fy = 1
    R.carve(1, 2, 1, 13, 33, 13)
    R.floor(1, 1, 13, 13, fy, WORN)
    yc = spiral(R, 1, 1, 13, 13, fy, 10, 9, 10, "smooth_sandstone_stairs", CS, SS, rail="sandstone_wall")
    pier(R, 6, 6, fy, 20, courses=(3, 9, 15))
    for y in range(27, 33): R.set(7, y, 7, "chain", axis="y")
    R.set(7, 26, 7, "lantern", hanging="true")
    R.door("south", 7, fy); R.door("north", 12, fy + 10); R.door("north", 7, yc)
    frieze(R, 1, 1, 13, 13, fy, 33, step=4, band=6, pilasters=False)
    for (x, y, z, f) in ((0, 4, 4, "east"), (0, 8, 9, "east"), (14, 14, 5, "west"), (14, 18, 10, "west"), (4, 22, 14, "north"), (9, 25, 14, "north")):
        niche(R, x, y, z, f, ("bones", "skull", "urn", "candles")[(x + y + z + v) % 4])
    for (x, y, z) in ((13, fy + 11, 1), (13, fy + 20, 13), (1, yc + 1, 13)): brazier(R, x, y, z)
    for (x, z, n) in ((3, 4, 4), (11, 10, 5), (4, 11, 3)): lamp(R, x, 33, z, n)
    if v == 1:
        heap(R, [(5, 8, fy, 2), (6, 9, fy, 2), (7, 9, fy, 1), (9, 5, fy, 1), (4, 7, fy, 1)])
    dec.candles(R, 2, yc + 1, 2, 3); dec.sack(R, 12, fy + 11, 2); dec.urn(R, 12, fy + 20, 12)
    dec.web(R, 13, 32, 13); dec.jar(R, 3, yc + 1, 12)
    for (x, y, z, w) in ((3, fy + 1, 3, "melee"), (11, fy + 1, 11, "melee"), (3, fy + 1, 11, "skirmisher"), (11, fy + 1, 3, "ranged"),
                         (6, fy + 1, 12, "melee"), (11, fy + 11, 12, "ranged"), (3, yc + 1, 7, "ranged"), (7, yc + 1, 2, "ranged"), (12, yc + 1, 8, "ranged")):
        R.marker(x, y, z, w)
    return R

def scribes_archive(v=0):
    """The Scribes' Archive: a long library of the tomb's priests. A reading hall at the south (lecterns, a long table), the stacks beyond it as
    three walls of shelves with gaps to slip through, a loft over the stacks' west half reached by a stair, and a scriptorium dais at the
    north with the master's desk and a brazier either side. Doors: south, east (the stacks) and north (the dais).
    Variant b: the east stack has fallen in a heap of scrolls and sand."""
    R = new(19, 11, 25, 903, v)
    fy, top = 1, 9
    hollow(R, 1, 1, 17, 23, fy, top)
    R.platform(5, 1, 13, 4, 3, top=CS, rail=False)
    R.flight(8, 5, "north", fy, 3, width=3)
    R.balcony(1, 8, 5, 18, 6, deck="cut_sandstone", rail=True, posts=5)
    for z in (8, 13, 18):                                               # the stacks: walls of shelves, a gap near one end
        for x in range(2, 17):
            gap = (x == 14 and z == 8) or (x == 3 and z == 13) or (x == 14 and z == 18)
            if gap or x in (8, 9) and z == 13: continue
            for y in (fy + 1, fy + 2):
                R.set(x, y, z, "bookshelf" if (x + y + z) % 5 else "chiseled_bookshelf", **({} if (x + y + z) % 5 else {"facing": "south"}))
            R.set(x, fy + 3, z, "cut_sandstone_slab", type="bottom") if (x + z) % 3 else None
    for z in (8, 13, 18):
        for x in (2, 16): R.set(x, fy + 3, z, "chiseled_sandstone")
    if v == 1:
        for x in range(12, 17):
            for z in (12, 13, 14): R.air(x, fy + 1, z); R.air(x, fy + 2, z); R.air(x, fy + 3, z)
        heap(R, [(13, 13, fy, 2), (14, 13, fy, 1), (15, 14, fy, 1), (13, 12, fy, 1), (12, 14, fy, 1)])
    for x in (4, 7, 11, 14):                                             # reading hall lecterns and a table
        R.set(x, fy + 1, 21, "lectern", facing="north")
    for x in range(6, 13): R.set(x, fy + 1, 19, "smooth_sandstone_slab" if x % 2 else CS, **({"type": "top"} if x % 2 else {}))
    brazier(R, 6, 3, 2); brazier(R, 12, 3, 2)
    R.set(9, 4, 2, "lectern", facing="south"); dec.sack(R, 7, 4, 1); dec.jar(R, 11, 4, 1)
    R.door("south", 9, fy); R.door("east", 11, fy); R.door("north", 9, 3)
    frieze(R, 1, 1, 17, 23, fy, top, step=4, band=6)
    for (x, z) in ((4, 5), (14, 5), (9, 11), (4, 16), (14, 21)): lamp(R, x, top, z, 2)
    dec.candles(R, 3, 7, 12, 3); dec.candles(R, 4, 4, 22, 2); dec.web(R, 17, top - 1, 8); dec.web(R, 1, top - 1, 23); dec.urn(R, 16, fy + 1, 22)
    for (x, y, z, w) in ((5, fy + 1, 20, "melee"), (13, fy + 1, 20, "melee"), (9, fy + 1, 15, "skirmisher"), (15, fy + 1, 10, "melee"),
                         (3, 7, 12, "ranged"), (9, 4, 3, "ranged"), (14, fy + 1, 16, "skirmisher")):
        R.marker(x, y, z, w)
    return R


def spear_gauntlet(v=0):
    """The Spear Gauntlet (a trap room): a long processional hall whose aisle is a field of spike plates on a pulse, each row firing in turn;
    a raised ledge down each side wall is the way round, with steps up from the aisle every ninth cell, but poison darts cross the hall from
    carved eyes over the ledges. Doors: south and north (the aisle), west (a ledge). Variant b: the aisle plates fire in a checker and the dart
    eyes are over the east ledge only."""
    R = new(13, 10, 33, 904, v)
    fy, top = 1, 8
    hollow(R, 1, 1, 11, 31, fy, top)
    R.platform(1, 2, 2, 30, 3, top=CS, rail=False)
    R.platform(10, 2, 11, 30, 3, top=CS, rail=False)
    for z in (5, 15, 25):
        R.stairs(3, 2, z, "west"); R.stairs(9, 2, z, "east")
    for z in range(4, 30, 2):
        for x in (4, 6, 8):
            on = (z // 2 + x // 2) % 2 == v
            if on: spike(R, x, fy, z, 48, (z * 3) % 48, length=20)
    for z in (7, 13, 19, 25):
        if v == 0: dart(R, 1, 5, z, "east", 40, (z // 6) % 2 * 20, length=8)
        dart(R, 11, 5, z + 2, "west", 40, (z // 6) % 2 * 20 + 10, length=8)
    R.door("south", 6, fy); R.door("north", 6, fy); R.door("west", 16, 3)
    frieze(R, 1, 1, 11, 31, fy, top, step=4, band=6, pilasters=False)
    for z in (4, 12, 20, 28):
        lamp(R, 6, top, z, 2)
    for (z, w) in ((3, "bones"), (11, "urn"), (21, "skull"), (29, "candles")):
        niche(R, 0, 4, z, "east", w)
    heap(R, [(2, 30, 3, 1), (11, 2, 3, 1)]); dec.sack(R, 1, 4, 28); dec.urn(R, 11, 4, 4); dec.web(R, 2, top - 1, 31); dec.skulls(R, 10, 4, 22)
    for (x, y, z, w) in ((2, 4, 8, "ranged"), (10, 4, 22, "ranged"), (6, 2, 6, "melee"), (6, 2, 17, "melee"), (6, 2, 27, "skirmisher"), (10, 4, 10, "melee")):
        R.marker(x, y, z, w)
    return R


def offering_hall(v=0):
    """The Offering Hall: a rest before the hall of judgement. A lotus pool in the middle (water, lily pads, sandstone steps down into it),
    four lotus columns, an altar dais at the north with an offering stand, two raised side chapels with a jackal statue and a brazier, bowls
    of grave goods. Doors: south, west and east. Variant b: the pool has run dry and a crack through the floor shows sand."""
    R = new(21, 11, 19, 905, v)
    fy, top = 1, 9
    hollow(R, 1, 1, 19, 17, fy, top, WORN)
    R.platform(7, 1, 13, 4, 3, top=CS, rail=False)
    R.flight(9, 5, "north", fy, 3, width=3)
    R.platform(1, 2, 4, 6, 3, top=CS, rail=True)
    R.platform(16, 2, 19, 6, 3, top=CS, rail=True)
    R.stairs(3, 2, 7, "north"); R.stairs(17, 2, 7, "north"); R.mix(3, 1, 7, CS); R.mix(17, 1, 7, CS)
    for x in range(7, 14):
        for z in range(8, 15):
            edge = x in (7, 13) or z in (8, 14)
            if edge: R.set(x, fy, z, "chiseled_sandstone" if (x + z) % 2 else CS)
            elif v == 0: R.set(x, fy, z, "water"); R.set(x, fy - 1, z, SS)
            else: R.set(x, fy, z, "sand")
    if v == 0:
        for (x, z) in ((9, 10), (11, 12), (10, 9), (11, 10)): R.set(x, fy + 1, z, "lily_pad")
    for (x, z) in ((6, 9), (14, 9), (6, 14), (14, 14)): column(R, x, z, fy, top - 1)
    statue(R, 3, 3, 4, "south"); statue(R, 17, 3, 4, "south")
    brazier(R, 2, 3, 2); brazier(R, 18, 3, 2); brazier(R, 8, 3, 2); brazier(R, 12, 3, 2)
    R.set(10, 4, 2, "lectern", facing="south"); R.set(9, 4, 2, "decorated_pot", facing="south"); R.set(11, 4, 2, "decorated_pot", facing="south")
    R.door("south", 10, fy); R.door("west", 10, fy); R.door("east", 10, fy)
    frieze(R, 1, 1, 19, 17, fy, top, step=4, band=6)
    for (x, z) in ((10, 6), (4, 12), (16, 12), (10, 16)): lamp(R, x, top, z, 2)
    dec.candles(R, 2, 4, 5, 3); dec.candles(R, 18, 4, 5, 3); dec.jar(R, 4, 4, 3); dec.sack(R, 19, fy + 1, 17); dec.urn(R, 1, fy + 1, 17)
    dec.goblet(R, 10, 5, 2)
    for (x, y, z, w) in ((10, fy + 1, 16, "melee"), (4, fy + 1, 12, "melee"), (16, fy + 1, 12, "melee"), (3, 4, 5, "ranged"), (17, 4, 5, "ranged"), (10, 4, 3, "support")):
        R.marker(x, y, z, w)
    return R


ROOMS = {"great_hypogeum": (great_hypogeum, 2), "embalmers_stair": (embalmers_stair, 2), "scribes_archive": (scribes_archive, 2), "spear_gauntlet": (spear_gauntlet, 2), "offering_hall": (offering_hall, 2)}
CHECK = {"great_hypogeum": dict(max_open=0.5), "embalmers_stair": dict(max_open=0.3)}


def make(name, fn, variants, draft=None, **chk):
    for v in range(variants):
        R = fn(v)
        nm = name if v == 0 else f"{name}_{'bcdefgh'[v - 1]}"
        if "quiet" not in chk.get("show", ()): auto_markers(R)
        check(R, nm, **chk)
        R.write(T.FOLDER, nm, path=os.path.join(draft, nm + ".nbt") if draft else None)


if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="*"); a.add_argument("--draft")
    o = a.parse_args()
    for name in (o.rooms or ROOMS):
        fn, n = ROOMS[name]
        make(name, fn, n, o.draft, **{"max_open": 0.15, **CHECK.get(name, {})})
