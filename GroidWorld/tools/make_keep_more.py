"""More Ancient Keep rooms (docs/delve/archaion.md): the reliquary hall (a big fight), the well shaft (tall), the pendulum hall (a trap) and the
sculk garden, in Archaion's language (make_keep_rooms.py): reinforced pillars in a close rhythm, soul lamps, tile and dark oak, sculk creeping in.

    python3 tools/make_keep_more.py [room ...] [--draft DIR]      (from GroidWorld/)
"""
import argparse, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import make_keep_rooms as K
import delve_decor as dec
from delve_parts import spiral
from make_keep_rooms import room, pillar, wall_rhythm, runner, parapet, sculk, goods, post, fire_trap, dart_trap, spikes, BRICK, TILE, TRIM, PILLAR, KEEP, FOLDER
from delve_kit import check, auto_markers, G

WALL = G + "reinforced_polished_deepslate_wall"


def reliquary_hall(v=0):
    """The Reliquary Hall (a big fight): the keep's hall of relics. A tiled floor between four rows of pillars, a stepped pit at its heart with a
    sarcophagus of chiseled deepslate and a soul lantern at each corner, galleries along the west and east walls (a stair up at each south
    end) joined by a walkway over the north door. Doors: west, east and south (the floor), north (the walkway). Variant b: sculk has crept
    across the pit and half the floor, and two pillars have fallen."""
    R = room(35, 16, 31, 911, v, 3, 14)
    R.pit(14, 11, 20, 19, 3, 2, steps=[(17, 10, "south"), (17, 20, "north"), (13, 15, "east"), (21, 15, "west")])
    gy = 8
    R.balcony(1, 3, 4, 22, gy, deck="polished_deepslate", rail=True, posts=6)
    R.balcony(30, 3, 33, 22, gy, deck="polished_deepslate", rail=True, posts=6)
    R.balcony(5, 1, 29, 3, gy, deck="polished_deepslate", rail=True, posts=6)
    R.flight(1, 27, "north", 3, gy, width=2); R.flight(32, 27, "north", 3, gy, width=2)
    for z in (6, 12, 18, 24):
        for x in (7, 11, 23, 27):
            if v == 1 and z in (12, 18) and x in (11, 23):
                for y in range(4, 6 + (x + z) % 2): R.set(x, y, z, PILLAR, axis="y")
                R.set(x + 1, 4, z + 1, PILLAR, axis="x"); R.set(x + 2, 4, z + 1, PILLAR, axis="x")
            else: pillar(R, x, z, 4, 14, lamp=(x + z) % 4 == 0)
    for x in range(16, 19):                                            # the sarcophagus: a plinth of chiseled deepslate, a tile lid
        for z in (15, 16): R.set(x, 2, z, "chiseled_deepslate")
        for z in (15, 16): R.set(x, 3, z, "deepslate_tile_slab", type="bottom")
    R.set(16, 3, 15, "deepslate_tile_stairs", facing="west", half="bottom")
    for (x, z) in ((15, 14), (19, 14), (15, 17), (19, 17)): R.set(x, 2, z, WALL); R.set(x, 3, z, "soul_lantern")
    R.door("west", 15, 3); R.door("east", 15, 3); R.door("south", 17, 3); R.door("north", 17, gy)
    wall_rhythm(R, 3, 14, step=4, lamps=2, skip=[(1, 15), (33, 15), (17, 29), (17, 1)])
    for (x, z) in ((9, 15), (25, 15), (17, 5), (17, 25)): R.hang(x, 14, z, 4)
    sc = [(x, z) for x in range(14, 21) for z in range(11, 20)] if v == 0 else [(x, z) for x in range(9, 26) for z in range(8, 23) if (x + z) % 5 < 3]
    sculk(R, [(x, z) for (x, z) in sc if R.get(x, 1, z) != "minecraft:air"], 1) if v == 0 else sculk(R, sc, 3)
    for (x, z) in ((10, 8), (24, 22)): R.set(x, 4, z, "sculk_catalyst", bloom="false") if v == 1 else None
    for (x, y, z) in ((3, 4, 25), (31, 4, 25), (3, 4, 28), (2, 9, 4)): goods(R, x, y, z, ("ore", "crate", "barrel")[(x + z) % 3])
    dec.crates(R, 31, 4, 3, 2); dec.sack(R, 30, 4, 28); dec.candles(R, 3, 9, 20, 3); dec.holder(R, 32, 9, 5); dec.urn(R, 5, 9, 3); dec.web(R, 1, 13, 1)
    for (x, y, z, w) in ((5, 4, 8, "slated"), (30, 4, 8, "slated"), (17, 4, 6, "wight"), (17, 4, 25, "wight"), (9, 4, 15, "brave"), (25, 4, 15, "brave"),
                         (3, 9, 14, "grimoray"), (32, 9, 14, "grimoray"), (17, 9, 2, "haunter"), (17, 2, 18, "sentinel")):
        R.marker(x, y, z, w)
    return R


def well_shaft(v=0):
    """The Well Shaft (vertical): the keep's drowned well, a deep square shaft with a pool at its foot and a stair of three flights spiralling up
    its walls (a parapet along every drop) to a ring gallery under the vault; a string of soul lanterns hangs in the well, soul lamps in the
    walls, sculk in the damp corners. Doors: the foot (south), the first landing (north), the gallery (north). Variant b: the pool has
    gone to sculk and the lanterns are dark."""
    R = room(15, 36, 15, 912, v, 1, 33)
    yc = spiral(R, 1, 1, 13, 13, 1, 10, 9, 10, "deepslate_tile_stairs", "polished_deepslate", BRICK, rail=WALL)
    for x in range(5, 10):
        for z in range(5, 10):
            if v == 0: R.set(x, 1, z, "water")
            else: R.set(x, 1, z, "sculk")
    for x in range(4, 11):
        for z in (4, 10): R.set(x, 1, z, "polished_deepslate")
    for z in range(5, 10):
        for x in (4, 10): R.set(x, 1, z, "polished_deepslate")
    R.door("south", 7, 1); R.door("north", 12, 11); R.door("north", 7, yc)
    wall_rhythm(R, 1, 33, step=3, lamps=3, skip=[(7, 1), (7, 13), (12, 1)])
    for y in range(34, 22, -3): R.hang(7, y, 7, 2) if v == 0 else None
    R.hang(7, 33, 7, 10) if v == 0 else R.hang(7, 33, 7, 6)
    sculk(R, [(x, z) for x in range(1, 5) for z in range(10, 14)], 1)
    for (x, y, z) in ((12, 12, 2), (12, 21, 12), (2, yc + 1, 12)): goods(R, x, y, z, ("barrel", "crate", "ore")[(x + y) % 3])
    dec.candles(R, 2, yc + 1, 2, 3); dec.sack(R, 12, 11, 12); dec.urn(R, 3, yc + 1, 2); dec.web(R, 13, 33, 13)
    dec.crates(R, 12, 11, 2, 2)
    for (x, y, z, w) in ((3, 2, 3, "slated"), (11, 2, 11, "slated"), (3, 2, 11, "wight"), (11, 2, 3, "brave"), (12, 11, 12, "wight"), (7, yc + 1, 2, "haunter"),
                         (2, yc + 1, 8, "grimoray"), (12, yc + 1, 8, "grimoray")):
        R.marker(x, y, z, w)
    return R


def pendulum_hall(v=0):
    """The Pendulum Hall (a trap room): a long processional lane of spike plates, step or pulse, between two ledges raised two blocks with steps
    up from the lane every twelve; each ledge's lane-side face breathes fire across the lane in turn, and arrow slits in the end walls fire poison.
    The ledges are the way round. Doors: south and north (the lane), west (a ledge). Variant b: the plates are shifted a column and the fire
    comes from the east ledge only."""
    R = room(15, 11, 33, 913, v, 1, 9)
    R.platform(1, 2, 3, 30, 3, top="polished_deepslate", rail=False)
    R.platform(11, 2, 13, 30, 3, top="polished_deepslate", rail=False)
    for z in (5, 16, 27):                                                    # two steps up onto each ledge, the top one flush with it
        R.stairs(4, 2, z, "west"); R.stairs(3, 3, z, "west"); R.stairs(10, 2, z, "east"); R.stairs(11, 3, z, "east")
    for z in range(5, 29, 2):
        for x in (5, 7, 9):
            if (x // 2 + z // 2 + v) % 2 == 0: spikes(R, x, 1, z, step=True)
    for i, z in enumerate((8, 13, 19, 24)):
        fire_trap(R, 11, 4, z, "west", every=70, phase=(i * 17) % 70)
        if v == 0: fire_trap(R, 3, 4, z + 2, "east", every=70, phase=(i * 17 + 35) % 70)
    dart_trap(R, 7, 3, 1, "south", every=60, phase=0); dart_trap(R, 7, 3, 31, "north", every=60, phase=30)
    R.door("south", 7, 1); R.door("north", 7, 1); R.door("west", 16, 3)
    wall_rhythm(R, 1, 9, step=4, lamps=2, skip=[(7, 1), (7, 31), (1, 16)])
    for z in (6, 14, 22, 30): R.hang(7, 9, z, 2)
    for (x, y, z) in ((2, 4, 29), (12, 4, 3), (2, 4, 3)): goods(R, x, y, z, ("barrel", "crate", "ore")[(x + z) % 3])
    dec.candles(R, 12, 4, 29, 3); dec.sack(R, 2, 4, 20); dec.skulls(R, 12, 4, 14); dec.web(R, 1, 9, 31); dec.jar(R, 3, 4, 10)
    for (x, y, z, w) in ((7, 2, 3, "slated"), (7, 2, 30, "wight"), (2, 4, 10, "brave"), (12, 4, 22, "brave"), (12, 4, 8, "grimoray"), (2, 4, 25, "haunter")):
        R.marker(x, y, z, w)
    return R


def sculk_garden(v=0):
    """The Sculk Garden: a collapsed hall the sculk has taken. Three mounds of broken tile and rubble rise in terraces from a low floor, each
    carrying a catalyst and a shrieker at its crown; pillar stumps between them; a pool of dark water in the south. Doors: west, east and south.
    Variant b: the mounds are bare, the sculk has gone, and two of the shriekers are replaced by chests of ore."""
    R = room(29, 14, 27, 914, v, 2, 12)
    mounds = [((4, 4, 11, 10), 3), ((17, 3, 24, 9), 3), ((11, 14, 18, 20), 3), ((3, 16, 9, 22), 3), ((20, 15, 25, 21), 3)]
    tops = []
    for ((x0, z0, x1, z1), h) in mounds:
        R.platform(x0, z0, x1, z1, 3, top=TILE, rail=False)
        R.platform(x0 + 1, z0 + 1, x1 - 1, z1 - 1, 4, top=TILE, rail=False)
        R.platform(x0 + 2, z0 + 2, x1 - 2, z1 - 2, 5, top=TILE, rail=False)
        tops.append(((x0 + x1) // 2, (z0 + z1) // 2))
        mx, mz = (x0 + x1) // 2, (z0 + z1) // 2                              # a stair up each terrace on each side, flush with its top
        for k in range(3):
            y = 3 + k
            R.stairs(mx, y, z0 + k, "south"); R.stairs(mx + 1, y, z1 - k, "north"); R.stairs(x0 + k, y, mz, "east"); R.stairs(x1 - k, y, mz + 1, "west")
    for x in range(10, 20):
        for z in range(22, 26):
            if (x - 14.5) ** 2 + (z - 24) ** 2 < 14: R.set(x, 2, z, "water")
    for (x, z) in ((9, 12), (22, 12), (13, 2), (18, 25), (2, 13), (27, 10)):
        for y in range(3, 3 + 2 + (x + z) % 3): R.set(x, y, z, PILLAR, axis="y")
        R.set(x + 1, 3, z, PILLAR, axis="x") if R.is_air(x + 1, 3, z) else None
    if v == 0:
        for (x, z) in tops:
            y = 6 if R.get(x, 5, z) != "minecraft:air" else 5
            if R.is_air(x, y, z) and R.get(x, y - 1, z) != "minecraft:air": R.set(x, y, z, "sculk_catalyst", bloom="false")
            if R.is_air(x + 1, y, z): R.set(x + 1, y, z, "sculk_shrieker", can_summon="false", shrieking="false", waterlogged="false")
        for (x0, z0, x1, z1) in [m[0] for m in mounds]:
            sculk(R, [(x, z) for x in range(x0, x1 + 1) for z in range(z0, z1 + 1) if (x + z) % 3], 3)
        sculk(R, [(x, z) for x in range(1, 28) for z in range(1, 26) if (x * 3 + z * 5) % 7 < 2 and R.is_air(x, 3, z)], 2)
    else:
        for (x, z) in tops[:2]: R.set(x, 6 if R.get(x, 5, z) != "minecraft:air" else 5, z, "chest", facing="south")
    R.door("west", 13, 2); R.door("east", 13, 2); R.door("south", 14, 2)
    wall_rhythm(R, 2, 12, step=4, lamps=2, skip=[(1, 13), (27, 13), (14, 25)])
    for (x, z) in ((7, 7), (21, 6), (14, 17), (6, 19), (22, 18)): R.hang(x, 12, z, 3)
    dec.web(R, 1, 11, 1); dec.web(R, 27, 11, 1); dec.web(R, 1, 11, 25); dec.skulls(R, 13, 2, 12); dec.candles(R, 8, 4, 13, 2, False); dec.urn(R, 3, 2, 3)
    dec.sack(R, 26, 2, 24); dec.crates(R, 2, 2, 24, 2)
    for (x, y, z, w) in ((13, 3, 3, "slated"), (14, 3, 25, "slated"), (7, 4, 7, "wight"), (21, 4, 6, "wight"), (14, 4, 17, "haunter"), (6, 4, 19, "brave"),
                         (22, 4, 18, "brave"), (14, 3, 12, "grimoray")):
        R.marker(x, y, z, w)
    return R


ROOMS = {"reliquary_hall": (reliquary_hall, 2), "well_shaft": (well_shaft, 2), "pendulum_hall": (pendulum_hall, 2), "sculk_garden": (sculk_garden, 2)}
CHECK = {"reliquary_hall": dict(max_open=0.5), "well_shaft": dict(max_open=0.3), "sculk_garden": dict(max_open=0.5)}


def make(name, fn, variants, draft=None, **chk):
    for v in range(variants):
        R = fn(v)
        nm = name if v == 0 else f"{name}_{'bcdefgh'[v - 1]}"
        if "quiet" not in chk.get("show", ()): auto_markers(R)
        check(R, nm, **chk)
        R.write(FOLDER, nm, path=os.path.join(draft, nm + ".nbt") if draft else None)


if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="*"); a.add_argument("--draft")
    o = a.parse_args()
    for name in (o.rooms or ROOMS):
        fn, n = ROOMS[name]
        make(name, fn, n, o.draft, **{"max_open": 0.15, **CHECK.get(name, {})})
