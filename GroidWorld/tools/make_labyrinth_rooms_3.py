"""Labyrinth of Asterion rooms, round 5 (docs/delve/asterion.md): built in Asterion's own language, read from inside its catacomb rooms: red
ancient-brick partitions framed in dark mazesteel, tall bar gates, lofts and walks at several heights joined by stairs, dead-wood bridges,
skeletons stacked in niches, Greek fire low on the walls, vines and moss.

    python3 tools/make_labyrinth_rooms_3.py [room ...] [--draft DIR]      (from GroidWorld/)

Every block below is placed at a chosen cell. Every climb is a flight whose top step is flush with the floor it reaches.
"""
import argparse, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_decor as dec
from make_asterion_rooms import (room, frame_walls, torches, loft, niche, clutter, trap, vine, moss, lantern, wall_torch, rune, A, WET, WOOD, BRICK,
                                 MAZE, FOLDER)
from delve_kit import check, auto_markers

STAIR = A + "ancient_brick_stairs"
WSTAIR = A + "dead_wood_stairs"
BARS = A + "mazesteel_bars"
STEEL = A + "polished_mazesteel"
SKEL = A + "skeleton"
LM = "legendary_monsters:"


def wall(R, x0, z0, x1, z1, y0, y1, gaps=(), name=None):
    """A partition of ancient brick along one axis from y0 to y1, a mazesteel post at each end; {gaps}: cells along it left open."""
    horiz = z0 == z1
    a0, a1 = (min(x0, x1), max(x0, x1)) if horiz else (min(z0, z1), max(z0, z1))
    for a in range(a0, a1 + 1):
        if a in gaps: continue
        x, z = (a, z0) if horiz else (x0, a)
        post = a in (a0, a1) or (a - 1 in gaps) or (a + 1 in gaps)
        for y in range(y0, y1 + 1): R.set(x, y, z, MAZE) if post else R.mix(x, y, z, name or BRICK)


def bars(R, cells, y0, y1):
    for (x, z) in cells:
        for y in range(y0, y1 + 1):
            if R.is_air(x, y, z): R.set(x, y, z, BARS)


def stack(R, x, y, z, n, facing="north"):
    """Skeletons stacked {n} high in a niche or against a wall (the catacombs' dead, as Asterion stacks them)."""
    for k in range(n):
        if R.is_air(x, y + k, z): R.set(x, y + k, z, SKEL, facing=facing)


def raised(R, x0, z0, x1, z1, y, top=None, steps=()):
    """A raised floor (solid to the room's floor), its top at y; {steps}: (x, z, facing) cells on its edge that become a stair flush with it."""
    R.platform(x0, z0, x1, z1, y, top=top or [(A + "ancient_stone", 3), (A + "ancient_bricks", 1)], rail=False)
    for (x, z, f) in steps: R.stairs(x, y, z, f, name=STAIR)


# ---- the rooms ---------------------------------------------------------------------------------------------
def maze_court(v=0):
    """The Maze Court (a miniboss arena, a big fight): the labyrinth in small, where its keeper was fought. Two rings of brick walls three high
    with staggered gaps, spurs and dead ends between them, round a raised dais with a Greek brazier; lofts behind bars along the north and
    south walls look down into the maze, a flight up to each from the outer corridor. Doors: west, east, south (into the outer corridor), north
    (the north loft). Variant b: the inner ring has fallen in two places and vines have taken the dais."""
    R = room(35, 14, 35, 951, v, 2, 12)
    y0, y1 = 3, 5
    # the dais: two terraces, a stair up each side of each, the brazier on top
    raised(R, 14, 14, 20, 20, 3, steps=[(17, 14, "south"), (17, 20, "north"), (14, 17, "east"), (20, 17, "west")])
    raised(R, 15, 15, 19, 19, 4, top=STEEL, steps=[(17, 15, "south"), (17, 19, "north"), (15, 17, "east"), (19, 17, "west")])
    R.set(17, 5, 17, A + "greek_brazier")
    # the inner ring
    fallen = {(10, 15), (10, 16), (24, 19), (24, 20)} if v == 1 else set()
    wall(R, 10, 10, 24, 10, y0, y1, gaps={12, 13}); wall(R, 10, 24, 24, 24, y0, y1, gaps={21, 22})
    wall(R, 10, 10, 10, 24, y0, y1, gaps={20, 21} | ({15, 16} if v == 1 else set())); wall(R, 24, 10, 24, 24, y0, y1, gaps={13, 14} | ({19, 20} if v == 1 else set()))
    # the outer ring
    wall(R, 5, 5, 29, 5, y0, y1, gaps={8, 9, 27, 28}); wall(R, 5, 29, 29, 29, y0, y1, gaps={6, 7, 16, 17, 18})
    wall(R, 5, 5, 5, 29, y0, y1, gaps={8, 9, 16, 17, 18}); wall(R, 29, 5, 29, 29, y0, y1, gaps={16, 17, 18, 25, 26})
    # spurs between the rings: dead ends and blinds
    wall(R, 6, 13, 9, 13, y0, y1); wall(R, 25, 21, 28, 21, y0, y1); wall(R, 13, 25, 13, 28, y0, y1); wall(R, 21, 6, 21, 9, y0, y1)
    wall(R, 17, 6, 17, 8, y0, y1)
    if v == 0: wall(R, 17, 26, 17, 28, y0, y1)
    for (x, z) in fallen:
        R.set(x, 3, z, A + "ancient_brick_slab", type="bottom"); R.set(x + (1 if x == 10 else -1), 3, z, A + "ancient_stone_slab", type="bottom")   # the fallen courses
    # lofts north and south over the outer corridor, and the flights up to them
    for (z0, z1, edge) in ((1, 3, 3), (31, 33, 31)):
        loft(R, 1, z0, 33, z1, 8, bars_edge=[(x, edge) for x in range(1, 34)], posts=[(x, edge) for x in range(4, 33, 7)])
    R.flight(24, 4, "east", 2, 8, width=1, solid=False, name=WSTAIR)
    for x in range(30, 34): R.set(x, 8, 4, A + "mazesteel_slab", type="top")
    R.flight(10, 30, "west", 2, 8, width=1, solid=False, name=WSTAIR)
    for x in range(1, 5): R.set(x, 8, 30, A + "mazesteel_slab", type="top")
    for x in (30, 31, 32, 33):
        if R.get(x, 9, 3) == "groidcinematics:" + "asterion_mazesteel_bars": R.air(x, 9, 3)
    for x in (1, 2, 3, 4):
        if R.get(x, 9, 31) == "groidcinematics:" + "asterion_mazesteel_bars": R.air(x, 9, 31)
    # the dead: skeletons stacked in the dead ends, bones where the keeper fed
    for (x, z, n) in ((6, 12, 2), (28, 22, 2), (12, 28, 1), (22, 6, 2), (16, 7, 1)): stack(R, x, 3, z, n)
    dec.skulls(R, 13, 3, 18); dec.skulls(R, 21, 3, 16); dec.bones(R, 19, 3, 12)
    for (x, z) in ((7, 7), (27, 27), (7, 27), (27, 7)): lantern(R, x, 6, z)                           # a fire lantern on each outer corner post
    frame_walls(R, 2, 12, step=6, skip={(0, 17), (34, 17), (17, 34), (17, 0)})
    torches(R, 4, 6)
    for (x, z) in ((17, 12), (17, 22), (12, 17), (22, 17)): R.hang(x, 12, z, 3)
    if v == 1:
        for (x, z, n) in ((16, 16, 5), (18, 18, 6), (16, 18, 4)): vine(R, x, 12, z, n)
        moss(R, 17, 4, 17, 3, 0.5)
    moss(R, 3, 2, 31, 3, 0.4); moss(R, 31, 2, 3, 3, 0.4)
    for (x, y, z) in ((2, 9, 2), (32, 9, 32)): clutter(R, x, y, z, "chest")
    for (x, y, z) in ((8, 9, 2), (26, 9, 32)): clutter(R, x, y, z, "barrel")
    for (x, y, z, w) in ((17, 6, 16, "brute"), (7, 3, 10, "melee"), (27, 3, 24, "melee"), (12, 3, 26, "skirmisher"), (22, 3, 8, "skirmisher"),
                         (12, 9, 2, "ranged"), (22, 9, 32, "ranged"), (30, 9, 2, "ranged"), (4, 9, 32, "ranged"), (12, 3, 12, "support")):
        R.marker(x, y, z, w)
    R.door("west", 17, 2); R.door("east", 17, 2); R.door("south", 17, 2); R.door("north", 17, 8)
    return R


def stepwell(v=0):
    """The Stepwell (vertical): the labyrinth's well, a square pit sunk in four terraces three wide, each four below the last, a flight along
    the outer edge of each down from the one above (north, east, south, west by turns), a parapet round every drop; at the bottom a basin of
    black water round a mazesteel column. Doors: the top terrace (north), the third (east, through a tunnel), the basin (south, through a
    tunnel). Variant b: the water is gone, vines hang to the bottom and the lowest terrace's parapet has fallen."""
    R = room(29, 26, 29, 952, v, 1, 24)
    for y in range(2, 22):
        for x in range(1, 28):
            for z in range(1, 28): R.mix(x, y, z, BRICK)
    rings = [(1, 21), (4, 17), (7, 13), (10, 9)]                                         # (inset, top) of each terrace
    for (k, top) in rings:
        for x in range(k, 29 - k):
            for z in range(k, 29 - k):
                for y in range(top + 1, 25): R.air(x, y, z)
                R.mix(x, top, z, [(A + "ancient_stone", 4), (A + "ancient_bricks", 2), (A + "mossy_ancient_stone", 1)])
    for x in range(13, 16):                                                                  # the basin
        for z in range(13, 16):
            for y in range(7, 25): R.air(x, y, z)
            R.mix(x, 6, z, WET)
    # flights: on the outer row of the lower terrace, the top step beside the terrace above
    R.flight(8, 4, "east", 17, 21, width=1, name=STAIR)                                    # terrace 2 -> 1, north side
    R.flight(21, 9, "south", 13, 17, width=1, name=STAIR)                                  # terrace 3 -> 2, east side
    R.flight(17, 18, "west", 9, 13, width=1, name=STAIR)                                   # terrace 4 -> 3, south side
    R.flight(13, 13, "east", 6, 9, width=1, name=STAIR)                                    # the basin -> terrace 4
    for (x, z) in ((13, 15), (15, 15)):                                                       # two pools either side of the column (dried to mud in b)
        if v == 0: R.set(x, 7, z, "water")
        else: R.set(x, 6, z, "mud")
    for y in range(7, 13): R.set(14, y, 14, MAZE)
    lantern(R, 14, 13, 14)
    # parapets on every terrace's inner row, open beside each flight's top step
    keep_open = {(10, 3), (11, 3), (12, 3), (22, 11), (22, 12), (22, 13), (13, 19), (14, 19), (15, 19), (14, 12), (15, 12), (16, 12)}
    for (k, top) in rings:
        inner = [(x, k + 2) for x in range(k + 2, 27 - k)] + [(x, 26 - k) for x in range(k + 2, 27 - k)] + \
                [(k + 2, z) for z in range(k + 3, 26 - k)] + [(26 - k, z) for z in range(k + 3, 26 - k)]
        for (x, z) in inner:
            if (x, z) in keep_open or not R.is_air(x, top + 1, z) or R.is_air(x, top, z): continue
            if v == 1 and k == 10 and z > 13: continue
            R.set(x, top + 1, z, A + "ancient_brick_wall")
    # tunnels: east door into terrace 3, south door into the basin
    for x in range(22, 29):
        for z in (13, 14, 15):
            for y in (14, 15, 16): R.air(x, y, z)
            R.set(x, 13, z, A + "ancient_stone")
    for z in range(16, 29):
        for x in (13, 14, 15):
            for y in (7, 8, 9): R.air(x, y, z)
            R.set(x, 6, z, A + "ancient_stone")
    # the dead stacked against each terrace's back wall; Greek fire in the walls
    for (x, z) in ((3, 1), (25, 1), (1, 14), (27, 6), (6, 27)): stack(R, x, 22, z, 2)
    for (x, z) in ((5, 4), (23, 24), (19, 4)): stack(R, x, 18, z, 1)
    for (x, z) in ((7, 9), (21, 19)): stack(R, x, 14, z, 2)
    for (x, y, z, f) in ((1, 23, 8, "east"), (27, 23, 20, "west"), (4, 19, 14, "east"), (24, 19, 16, "west"), (7, 15, 12, "east"), (21, 15, 18, "west")):
        if R.is_air(x, y, z): wall_torch(R, x, y, z, f)
    if v == 1:
        for (x, z, n) in ((13, 13, 10), (15, 14, 11), (13, 15, 9), (15, 13, 11)): vine(R, x, 24, z, n)   # ending over the basin's flight
    for (x, z) in ((14, 5), (14, 23)): R.hang(x, 24, z, 2)
    moss(R, 11, 9, 17, 2, 0.5); moss(R, 17, 13, 9, 2, 0.4)
    clutter(R, 2, 22, 26, "chest"); clutter(R, 25, 18, 5, "gold"); clutter(R, 8, 14, 20, "barrel")
    for (x, y, z, w) in ((14, 22, 2, "ranged"), (2, 22, 14, "ranged"), (25, 18, 14, "ranged"), (5, 18, 22, "melee"), (8, 14, 8, "melee"), (20, 14, 20, "skirmisher"),
                         (11, 10, 16, "melee"), (17, 10, 11, "melee"), (14, 7, 14, "brute")):
        R.marker(x, y, z, w)
    R.door("north", 14, 21); R.door("east", 14, 13); R.door("south", 14, 6)
    return R


def wood_deck(R, x0, z0, x1, z1, y, edge_bars=True):
    """A dead-wood walk at y (walked on at y+1), mazesteel bars along every edge that drops away."""
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1): R.set(x, y, z, A + "dead_wood_planks")
    if not edge_bars or min(x1 - x0, z1 - z0) < 2: return                                  # a walk two wide or less stays open: bars would close it
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if not (x in (x0, x1) or z in (z0, z1)): continue
            for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, nz = x + dx, z + dz
                if x0 <= nx <= x1 and z0 <= nz <= z1: continue
                if R.is_air(nx, y, nz) and R.is_air(nx, y - 1, nz) and R.is_air(x, y + 1, z): R.set(x, y + 1, z, BARS); break


def catacomb_tower(v=0):
    """The Catacomb Tower (vertical): three storeys of the catacombs stacked round a light well, and a gallery under the vault. The ground floor
    is a row of barred cells; the second floor is burial bays between brick partitions, the dead stacked in them; the third is the keepers'
    store; flights climb the west, east and north walls from each floor to the next. Doors: the ground (south), the second floor (west), the
    third (east), the gallery (north). Variant b: the cells stand open and vines hang down the well to the ground."""
    R = room(17, 30, 17, 953, v, 1, 28)
    f2, f3, f4 = 9, 17, 24
    for y in (f2, f3): R.floor(1, 1, 15, 15, y, [(A + "ancient_stone", 3), (A + "ancient_bricks", 2)])
    for y in range(f2 + 1, f3): R.carve(1, y, 1, 15, y, 15)
    for y in range(f3 + 1, 29): R.carve(1, y, 1, 15, y, 15)
    for y in (f2, f3):                                                                      # the light well through both floors, barred round
        for x in range(7, 10):
            for z in range(7, 10): R.air(x, y, z)
        bars(R, [(x, z) for x in range(6, 11) for z in (6, 10)] + [(x, z) for z in range(7, 10) for x in (6, 10)], y + 1, y + 1)
    # stairwells: holes over each flight's upper steps, then the flights
    for z in range(6, 14):
        for x in (2, 3): R.air(x, f2, z)
    R.flight(2, 13, "north", 1, f2, width=2)
    for z in range(4, 12):
        for x in (13, 14): R.air(x, f3, z)
    R.flight(14, 4, "south", f2, f3, width=2)
    R.flight(4, 2, "east", f3, f4, width=2, solid=False, name=WSTAIR)
    wood_deck(R, 11, 1, 15, 5, f4)
    for x in (11, 12): R.air(x, f4 + 1, 2); R.air(x, f4 + 1, 3)
    # ground floor: barred cells along the east wall, a guard's bench
    for z0 in (2, 6, 10):
        if z0 > 2: wall(R, 11, z0 - 1, 15, z0 - 1, 2, 5)
        for z in range(z0, z0 + 3):
            if v == 0 or z != z0 + 1: R.set(11, 2, z, BARS); R.set(11, 3, z, BARS)
            R.set(11, 4, z, BARS)
        stack(R, 14, 2, z0 + 1, 1 + z0 % 2, "west")
    wall(R, 11, 13, 15, 13, 2, 5)
    R.set(5, 2, 14, WSTAIR, facing="south"); R.set(6, 2, 14, WSTAIR, facing="south")
    # second floor: burial bays between partitions on the west side and north side, the dead in them
    for z in (6, 10): wall(R, 1, z, 4, z, f2 + 1, f2 + 4)
    for (x, z) in ((1, 4), (1, 8), (1, 12)): stack(R, x, f2 + 1, z, 3, "east")
    for x in (6, 9, 12): stack(R, x, f2 + 1, 1, 2, "south")
    # third floor: the keepers' store
    for (x, z, k) in ((2, 13, "barrel"), (2, 14, "barrel"), (3, 14, "chest"), (13, 14, "gold"), (14, 14, "gold"), (14, 13, "crate")): clutter(R, x, f3 + 1, z, k)
    R.set(8, f3 + 1, 14, A + "greek_brazier")
    # light: a lantern down the well on a chain; Greek fire on each floor
    for y in range(28, f2 + 2, -1): R.set(8, y, 8, A + "mazesteel_chain", axis="y")
    lantern(R, 8, f2 + 1, 8)
    for (x, y, z, f) in ((1, 4, 8, "east"), (15, 12, 8, "west"), (8, 12, 15, "north"), (1, 20, 8, "east"), (15, 20, 10, "west")):
        if R.is_air(x, y, z): wall_torch(R, x, y, z, f)
    if v == 1:
        for (x, z, n) in ((7, 7, 20), (9, 9, 18), (7, 9, 14)): vine(R, x, 28, z, n)
    frame_walls(R, 1, 28, step=4, skip={(8, 16), (0, 11), (16, 8), (13, 0), (12, 0)})
    moss(R, 4, 1, 4, 2, 0.4); dec.skulls(R, 13, f3 + 1, 3); dec.candles(R, 3, f2 + 1, 15, 2, False); dec.web(R, 15, 28, 15)
    for (x, y, z, w) in ((5, 2, 8, "melee"), (8, 2, 12, "melee"), (13, 2, 12, "skirmisher"), (12, f2 + 1, 12, "ranged"), (5, f2 + 1, 5, "melee"),
                         (4, f3 + 1, 10, "ranged"), (12, f3 + 1, 6, "melee"), (13, f4 + 1, 3, "ranged")):
        R.marker(x, y, z, w)
    R.door("south", 8, 1); R.door("west", 11, f2); R.door("east", 8, f3); R.door("north", 13, f4)
    return R


def spike_bridges(v=0):
    """Spike Bridges (a trap room): a pit of spike plates and mud crossed at height by three narrow dead-wood bridges on brick piers between a
    north and a south landing; the bridges crack and fall a span at a time while the room is fought, and Greek fire breathes across them
    from the side walls. A flight climbs out of the pit up the east wall. Doors: north and south (the landings), west (the pit floor).
    Variant b: the middle bridge is already down, and the spikes are only where the bridges fall."""
    R = room(23, 16, 25, 954, v, 1, 14)
    by = 8
    raised(R, 1, 1, 21, 5, by); raised(R, 1, 18, 21, 23, by)
    for x in range(1, 22):
        for z in range(6, 18): R.mix(x, 1, z, WET)
    spans = [(4, 5), (11, 11), (17, 18)]
    for i, (xa, xb) in enumerate(spans):
        if v == 1 and i == 1: continue
        for x in range(xa, xb + 1):
            for z in range(6, 18): R.set(x, by, z, A + "dead_wood_planks")
        for z in (9, 14):
            for x in range(xa, xb + 1):
                for y in range(2, by): R.mix(x, y, z, BRICK)
        for k, z in enumerate((7, 11, 16)):
            R.event(xa, by, z, f"crumble r=1 depth=1 at={2 + (i + k) % 3}", base=A + "dead_wood_planks")
    for x in range(2, 21):                                                                  # spike plates in the pit
        for z in range(6, 18):
            near = any(xa - 1 <= x <= xb + 1 for xa, xb in spans)
            if (x + z) % 3 == 0 and (near or v == 0) and R.get(x, 2, z) == "minecraft:air": R.set(x, 1, z, LM + "small_spike_trap_block", power_on_step="true", powered="false")
    R.flight(21, 11, "south", 1, by, width=2)                                              # out of the pit up the east wall to the south landing
    for i, z in enumerate((8, 12, 15)):                                                     # Greek fire across the bridges from both walls
        trap(R, 1, by + 2, z, "east", 80, (i * 27) % 80)
        if v == 0: trap(R, 21, by + 2, z + 1, "west", 80, (i * 27 + 40) % 80)
    bars(R, [(x, 5) for x in range(1, 22) if not any(xa <= x <= xb for xa, xb in spans)], by + 1, by + 1)
    bars(R, [(x, 18) for x in range(1, 20) if not any(xa <= x <= xb for xa, xb in spans)], by + 1, by + 1)
    frame_walls(R, 1, 14, step=5, skip={(11, 0), (11, 24), (0, 12)})
    torches(R, by + 3, 6)
    for (x, z) in ((8, 3), (14, 20)): R.hang(x, 14, z, 2)
    for (x, z, n) in ((8, 12, 6), (14, 10, 5)): vine(R, x, 14, z, n)
    for (x, z) in ((3, 12), (15, 8), (9, 16)): stack(R, x, 2, z, 1)
    clutter(R, 2, by + 1, 2, "chest"); clutter(R, 20, by + 1, 22, "barrel"); dec.skulls(R, 19, by + 1, 2); dec.candles(R, 2, by + 1, 22, 3, False)
    for (x, y, z, w) in ((8, by + 1, 3, "ranged"), (14, by + 1, 3, "ranged"), (6, by + 1, 21, "melee"), (16, by + 1, 21, "melee"), (8, 2, 12, "skirmisher"),
                         (14, 2, 7, "melee")):
        R.marker(x, y, z, w)
    R.door("north", 11, by); R.door("south", 11, by); R.door("west", 12, 1)
    return R


def spewer_halls(v=0):
    """The Spewer Halls (a trap room): a knot of narrow halls round a raised shrine. Spewers in the dead ends hang poison in them on a pulse,
    fire bursts guard two corners; the shrine in the middle, two steps up on every side, is the one clean air. Doors: south, west, east.
    Variant b: the spewers fire together and the north halls are blocked by fallen brick."""
    R = room(21, 10, 21, 955, v, 1, 8)
    raised(R, 8, 8, 12, 12, 2, top=STEEL)
    raised(R, 9, 9, 11, 11, 3, top=STEEL, steps=[(10, 9, "south"), (10, 11, "north"), (9, 10, "east"), (11, 10, "west")])
    for (x, z, f) in ((10, 8, "south"), (10, 12, "north"), (8, 10, "east"), (12, 10, "west")): R.stairs(x, 2, z, f, name=STAIR)
    R.set(10, 4, 10, A + "greek_brazier")
    # the halls: walls laid by hand round the shrine
    wall(R, 4, 4, 16, 4, 2, 8, gaps={10}); wall(R, 4, 16, 16, 16, 2, 8, gaps={7, 13})                 # the halls' walls, floor to vault
    wall(R, 4, 5, 4, 15, 2, 8, gaps={10}); wall(R, 16, 5, 16, 15, 2, 8, gaps={7})
    wall(R, 1, 8, 2, 8, 2, 8); wall(R, 18, 13, 19, 13, 2, 8); wall(R, 8, 1, 8, 2, 2, 8); wall(R, 13, 18, 13, 19, 2, 8)        # blinds off the outer hall
    bars(R, [(x, z) for x in range(7, 14) for z in (7, 13) if x != 10], 2, 4)                         # the shrine's screen of bars
    if v == 1:                                                                               # fallen brick blocks the north hall's way in
        for y in (2, 3): R.mix(10, y, 4, BRICK)
    spews = ((1, 2, 3, "east"), (19, 2, 17, "west"), (3, 2, 19, "north"), (17, 2, 1, "south"))
    for i, (x, y, z, f) in enumerate(spews):
        trap(R, x, y + 1, z, f, 100, 0 if v == 1 else i * 25, gas=True)
    trap(R, 5, 3, 15, "north", 70, 0); trap(R, 15, 3, 5, "south", 70, 35)
    frame_walls(R, 1, 8, step=5, skip={(10, 20), (0, 12), (20, 10)})
    torches(R, 4, 5)
    for (x, z) in ((2, 2), (18, 18), (2, 18), (18, 2)): stack(R, x, 2, z, 2 if (x + z) % 4 else 1)
    moss(R, 6, 1, 18, 2, 0.5); moss(R, 18, 1, 6, 2, 0.5); dec.skulls(R, 9, 4, 9); dec.candles(R, 11, 4, 11, 3, True)
    for (x, y, z, w) in ((10, 2, 2, "melee"), (2, 2, 12, "melee"), (18, 2, 10, "skirmisher"), (10, 2, 18, "melee"), (10, 4, 9, "support"), (6, 2, 6, "ranged")):
        R.marker(x, y, z, w)
    R.door("south", 10, 1); R.door("west", 12, 1); R.door("east", 10, 1)
    return R

def catwalk_maze(v=0):
    """The Catwalk Maze (vertical): a tall hall crossed at four heights by dead-wood walks, each turning back over the one below: a flight up
    the north wall to a bridge down the middle, a flight along the south wall to a walk up the west side and across, a flight up the east
    wall to the north walk, and a last flight to a gallery over the south half under the vault. Vines hang through it all. Doors: the floor
    (south), the west walk (west), the north walk (north), the gallery (east). Variant b: the vines have grown thick through every level."""
    R = room(17, 28, 21, 956, v, 1, 26)
    R.flight(3, 1, "east", 1, 6, width=2, solid=False, name=WSTAIR)                      # floor -> first walk, up the north wall
    wood_deck(R, 8, 1, 9, 2, 6, edge_bars=False)
    wood_deck(R, 8, 3, 9, 19, 6)                                                         # the middle bridge, north to south
    R.flight(7, 19, "west", 6, 11, width=2, solid=False, name=WSTAIR)                     # up the south wall to the west walk
    wood_deck(R, 1, 10, 2, 19, 11)
    wood_deck(R, 3, 10, 13, 11, 11)                                                      # the cross bridge to the east walk
    wood_deck(R, 14, 5, 15, 11, 11)
    R.flight(14, 4, "north", 11, 16, width=2, solid=False, name=WSTAIR)                  # up the east wall to the north walk
    wood_deck(R, 4, 1, 15, 3, 16)
    wood_deck(R, 1, 1, 3, 6, 16)
    R.flight(2, 7, "south", 16, 21, width=2, solid=False, name=WSTAIR)                   # up the west side to the gallery
    wood_deck(R, 1, 12, 15, 19, 21)
    for (x, z) in ((1, 12), (2, 12)): R.air(x, 22, z)
    for (x0, z0, y) in ((8, 1, 6), (1, 19, 11), (14, 4, 11), (1, 6, 16)):
        for dx in (0, 1):
            for dz in (0, 1):
                if R.get(x0 + dx, y + 1, z0 + dz) == "groidcinematics:asterion_mazesteel_bars": R.air(x0 + dx, y + 1, z0 + dz)
    # posts: mazesteel from the floor up under the walks' corners
    for (x, z, top) in ((8, 10, 5), (9, 15, 5), (3, 11, 10), (13, 10, 10), (15, 5, 10), (4, 3, 15), (15, 1, 15), (1, 12, 20), (15, 19, 20), (8, 12, 20)):
        for y in range(2, top + 1):
            if R.is_air(x, y, z): R.set(x, y, z, MAZE)
    for (x, z, n) in ((5, 6, 12), (12, 15, 9), (11, 6, 16), (5, 14, 6)) if v == 0 else ((5, 6, 18), (12, 15, 15), (11, 6, 20), (5, 14, 10), (6, 8, 16), (12, 8, 19)):
        vine(R, x, 26, z, n)
    for (x, z) in ((4, 15), (12, 6)): R.hang(x, 26, z, 3)
    frame_walls(R, 1, 26, step=5, skip={(8, 20), (0, 15), (13, 0), (16, 16)})
    for (x, y, z, f) in ((1, 4, 10, "east"), (15, 9, 15, "west"), (8, 14, 1, "south"), (15, 24, 10, "west")):
        if R.is_air(x, y, z): wall_torch(R, x, y, z, f)
    moss(R, 12, 1, 14, 3, 0.4); stack(R, 15, 2, 15, 2, "west"); stack(R, 1, 2, 4, 1, "east")
    clutter(R, 14, 17, 1, "chest"); clutter(R, 2, 22, 18, "barrel"); clutter(R, 14, 22, 18, "gold"); dec.skulls(R, 1, 12, 18)
    for (x, y, z, w) in ((5, 2, 10, "melee"), (12, 2, 16, "melee"), (8, 7, 12, "skirmisher"), (2, 12, 15, "ranged"), (10, 12, 10, "melee"), (8, 17, 2, "ranged"),
                         (4, 22, 16, "ranged"), (12, 22, 14, "melee")):
        R.marker(x, y, z, w)
    R.door("south", 12, 1); R.door("west", 15, 11); R.door("north", 10, 16); R.door("east", 16, 21)
    return R


def arena_stands(v=0):
    """The Arena Stands (a miniboss arena): the bull-leaping court. A sand floor between stands: the north stands rise in four rows of stone
    seats (each row a stair, so the stands are a stair) to a walk at the top; a spina of brick and mazesteel posts runs down the middle,
    broken for crossing; pens of mazesteel bars at the west and east ends; the master's box at the south on a stair. Doors: west and east (the
    floor), north (the top of the stands). Variant b: the sand is churned to mud and the pens stand open."""
    R = room(31, 15, 23, 957, v, 1, 13)
    for x in range(1, 30):
        for z in range(7, 22): R.mix(x, 1, z, [("sand", 3), ("coarse_dirt", 1)] if v == 0 else WET)
    for k, z in enumerate((6, 5, 4, 3)):                                                     # the stands: each row a stair, the top walk flush with the last
        for x in range(1, 30):
            for y in range(2, 2 + k): R.mix(x, y, z, BRICK)
            R.stairs(x, 2 + k, z, "north", name=STAIR)
    for x in range(1, 30):
        for z in (1, 2):
            for y in range(2, 5): R.mix(x, y, z, BRICK)
            R.set(x, 5, z, A + "ancient_stone")
    for x in range(1, 30, 7):                                                                # aisles: plain steps up through the seats every seventh
        for k, z in enumerate((6, 5, 4, 3)): R.stairs(x, 2 + k, z, "north", name=A + "ancient_stone_stairs")
    # the spina: a low brick wall with posts, broken in three places
    for x in range(6, 25):
        if x in (10, 11, 15, 16, 20): continue
        R.mix(x, 2, 14, BRICK)
        if x % 5: R.set(x, 3, 14, A + "ancient_brick_slab", type="bottom")
        else: R.set(x, 3, 14, MAZE)
    for x in (6, 24):
        for y in (3, 4, 5): R.set(x, y, 14, MAZE)
        lantern(R, x, 6, 14)
    # pens at the ends: barred on three sides, a gate of bars toward the floor (open in b), hay and a trough in each
    for (x0, x1, gx) in ((1, 4, 4), (26, 29, 26)):
        for x in range(x0, x1 + 1):
            R.set(x, 1, 10, "coarse_dirt")
            for z in range(10, 19): R.set(x, 1, z, "coarse_dirt")
            for y in (2, 3, 4): R.set(x, y, 9, BARS); R.set(x, y, 19, BARS)
        for z in range(10, 19):
            if v == 1 and z in (13, 14, 15): continue
            for y in (2, 3, 4): R.set(gx, y, z, BARS)
        back = x0 if x0 == 1 else x1
        R.set(back, 2, 11, "hay_block", axis="y"); R.set(back, 2, 17, "cauldron")
    # the master's box: a raised platform at the south, a flight up beside it, a canopy on posts
    raised(R, 12, 18, 18, 21, 4)
    R.flight(11, 17, "south", 1, 4, width=1, name=STAIR)
    for x in (12, 18):
        for y in range(5, 9): R.set(x, y, 18, MAZE)
    for x in range(12, 19): R.set(x, 9, 18, A + "mazesteel_slab", type="bottom"); R.set(x, 9, 19, A + "mazesteel_slab", type="bottom")
    bars(R, [(x, 17) for x in range(13, 18)], 5, 5)
    R.set(15, 5, 20, A + "dead_wood_stairs", facing="south")                                  # the master's seat
    clutter(R, 13, 5, 21, "chest"); clutter(R, 17, 5, 21, "gold")
    frame_walls(R, 1, 13, step=6, skip={(0, 16), (30, 16), (15, 0)})
    torches(R, 8, 6)
    for (x, z) in ((9, 11), (21, 11), (15, 17)): R.hang(x, 13, z, 3)
    dec.skulls(R, 8, 2, 10); dec.skulls(R, 22, 2, 20)
    for (x, y, z, w) in ((15, 2, 11, "brute"), (9, 2, 17, "melee"), (21, 2, 17, "melee"), (3, 6, 2, "ranged"), (27, 6, 2, "ranged"), (15, 6, 1, "ranged"),
                         (8, 3, 5, "skirmisher"), (22, 3, 5, "skirmisher"), (15, 5, 19, "support")):
        R.marker(x, y, z, w)
    R.door("west", 16, 1); R.door("east", 16, 1); R.door("north", 15, 5)
    return R

def ossuary_gallery(v=0):
    """The Ossuary Gallery (a miniboss arena): a nave between two aisles raised three, the labyrinth's dead stacked in niches along every wall;
    a column of skulls and bones under mazesteel caps in the middle of the nave, a dead-wood bridge over it joining the aisles; a flight up to
    the north aisle at the west end, to the south aisle at the east end. Doors: west and east (the nave), north (the north aisle). Variant b:
    half the niches have spilled their dead onto the nave floor and moss has crept along it."""
    R = room(25, 12, 19, 958, v, 1, 10)
    ay = 4
    raised(R, 1, 1, 23, 6, ay); raised(R, 1, 12, 23, 17, ay)
    R.flight(2, 9, "north", 1, ay, width=2)
    R.flight(21, 9, "south", 1, ay, width=2)
    wood_deck(R, 12, 7, 13, 11, ay)
    for x in (11, 12):                                                                       # the bone column under the bridge
        for z in (8, 9):
            R.set(x, 2, z, MAZE); R.set(x, 3, z, SKEL, facing="north" if z == 8 else "south")
    parapet = [(x, 6) for x in range(4, 24) if x not in (12, 13)] + [(x, 12) for x in range(1, 20) if x not in (12, 13)]
    for (x, z) in parapet:
        if R.is_air(x, ay + 1, z): R.set(x, ay + 1, z, A + "ancient_brick_wall")
    for x in range(3, 23, 3):                                                                # niches: the dead stacked against the outer walls
        stack(R, x, ay + 1, 1, 2, "south"); stack(R, x, ay + 1, 17, 2, "north")
        if 4 <= x <= 20 and x not in (12,):                                                  # and cut into the aisles' faces over the nave
            for (z, f) in ((6, "south"), (12, "north")):
                R.air(x, 2, z); R.air(x, 3, z); R.set(x, 2, z, SKEL, facing=f)
    if v == 1:
        for (x, z) in ((5, 8), (8, 10), (15, 7), (18, 10), (9, 7)): R.set(x, 2, z, SKEL, facing="east")
        moss(R, 9, 1, 9, 3, 0.5); moss(R, 17, 1, 9, 3, 0.5)
    for x in (6, 18): R.hang(x, 10, 9, 3)
    frame_walls(R, ay, 10, step=6, skip={(0, 9), (24, 9), (12, 0)})
    torches(R, ay + 3, 6)
    clutter(R, 22, ay + 1, 2, "chest"); clutter(R, 2, ay + 1, 16, "gold"); dec.candles(R, 10, ay + 1, 2, 3, False); dec.candles(R, 15, ay + 1, 16, 2, False)
    for (x, y, z, w) in ((12, 2, 10, "brute"), (6, 2, 9, "melee"), (18, 2, 9, "melee"), (5, ay + 1, 3, "ranged"), (19, ay + 1, 15, "ranged"),
                         (19, ay + 1, 3, "skirmisher"), (5, ay + 1, 15, "skirmisher"), (12, ay + 1, 9, "ranged")):
        R.marker(x, y, z, w)
    R.door("west", 9, 1); R.door("east", 9, 1); R.door("north", 8, ay)
    return R


def gold_vault(v=0):
    """The Gold Vault (small): the labyrinth's treasury. A strong-room raised two at the north behind mazesteel bars, a gate in the middle and
    a flight up to it; inside, tarnished gold stacked in rows against the back wall and chests in the corners; below, the counters' table with
    its candle and ledger. Doors: south and east. Variant b: the vault has been broken into: the gate is torn out and half the gold is gone."""
    R = room(15, 10, 13, 959, v, 1, 8)
    raised(R, 1, 1, 13, 4, 3)
    R.flight(7, 6, "north", 1, 3, width=1)
    bars(R, [(x, 4) for x in range(1, 14) if x != 7], 4, 6)                                    # the gate at x 7 stands open (torn out in b)
    if v == 0: R.set(7, 6, 4, BARS)
    for x in (6, 8):
        for y in (4, 5, 6): R.set(x, y, 4, MAZE)
    for x in range(2, 13):                                                                   # the gold: rows against the back wall
        if x == 7: continue
        if v == 0 or x % 3: R.set(x, 4, 1, A + "tarnished_gold_block")
        if v == 0 and x % 2: R.set(x, 5, 1, A + "tarnished_gold_block")
    for x in (2, 12): clutter(R, x, 4, 3, "chest")
    lantern(R, 7, 6, 2)
    # the counters' table
    for x in (4, 5, 6):
        R.set(x, 2, 8, A + "dead_wood_slab", type="top")
    R.set(4, 2, 9, WSTAIR, facing="north"); R.set(6, 2, 9, WSTAIR, facing="north")
    dec.candles(R, 4, 3, 8, 2)
    if v == 0: R.set(5, 3, 8, A + "tarnished_gold_block")                                   # the coin being counted
    R.set(10, 2, 10, "lectern", facing="west"); clutter(R, 12, 2, 10, "barrel"); clutter(R, 12, 2, 11, "barrel")
    frame_walls(R, 1, 8, step=4, skip={(7, 12), (14, 8)})
    for (x, y, z, f) in ((1, 4, 8, "east"), (13, 6, 2, "west")): wall_torch(R, x, y, z, f)
    for (x, y, z, w) in ((3, 2, 6, "melee"), (11, 2, 6, "melee"), (4, 4, 2, "ranged"), (10, 4, 2, "skirmisher")): R.marker(x, y, z, w)
    R.door("south", 7, 1); R.door("east", 8, 1)
    return R


def priest_cell(v=0):
    """The Priest's Cell (small): where a lamenter of the labyrinth kept watch. An altar on a dais at the north under a rune carved in the wall,
    a Greek brazier before it; a bunk, a lectern and a chest; a sleeping loft over the door on mazesteel slabs, a flight up to it. Doors: south
    and west. Variant b: the brazier is cold and the rune is a different one."""
    R = room(11, 9, 13, 960, v, 1, 7)
    raised(R, 3, 1, 7, 3, 2, top=STEEL, steps=[(5, 3, "north")])
    rune(R, 4, 3, 1, 7 if v == 0 else 12, (1, 0), "south")
    R.set(5, 3, 2, A + "greek_brazier" if v == 0 else A + "pillar")
    for z in range(9, 12):
        for x in range(1, 10): R.set(x, 5, z, A + "mazesteel_slab", type="top")
    R.flight(9, 5, "south", 1, 5, width=1, solid=False, name=WSTAIR)
    bars(R, [(x, 9) for x in range(1, 9)], 6, 6)
    R.set(2, 6, 10, A + "dead_wood_slab", type="bottom"); R.set(2, 6, 11, A + "dead_wood_slab", type="bottom")    # the bed on the loft
    dec.candles(R, 3, 6, 11, 1, False)
    R.set(1, 2, 6, A + "dead_wood_slab", type="bottom"); R.set(1, 2, 7, A + "dead_wood_slab", type="bottom")      # the bunk below
    R.set(8, 2, 3, "lectern", facing="west"); clutter(R, 9, 2, 1, "chest")
    stack(R, 1, 2, 1, 1, "east")
    frame_walls(R, 1, 7, step=4, skip={(5, 12), (0, 6), (9, 7)})                            # no posts on the loft's flight
    wall_torch(R, 9, 4, 6, "west")
    for (x, y, z, w) in ((3, 2, 7, "melee"), (7, 2, 7, "support"), (4, 3, 2, "ranged"), (5, 6, 10, "ranged")): R.marker(x, y, z, w)
    R.door("south", 5, 1); R.door("west", 6, 1)
    return R


def maze_split(v=0):
    """A maze split (a passage): the way divides round a block of brick with the dead in niches on both faces, and joins again."""
    R = room(11, 8, 15, 961, v, 1, 6)
    wall(R, 4, 4, 4, 10, 2, 6); wall(R, 6, 4, 6, 10, 2, 6)
    for z in range(4, 11):
        for y in range(2, 7): R.mix(5, y, z, BRICK)
    for z in (5, 7, 9):
        for (x, f) in ((4, "west"), (6, "east")): R.air(x, 2, z); R.air(x, 3, z); R.set(x, 2, z, SKEL, facing=f)
    for (x, z) in ((2, 7), (8, 7)): R.hang(x, 6, z, 1)
    moss(R, 2, 1, 11, 1, 0.5)
    R.door("south", 5, 1); R.door("north", 5, 1)
    return R


def maze_ramp(v=0):
    """A maze ramp (a passage): a broad flight of brick stairs climbing five between mazesteel frames to a landing and the north door."""
    R = room(7, 12, 15, 962, v, 1, 10)
    R.flight(2, 12, "north", 1, 6, width=3)
    raised(R, 1, 1, 5, 7, 6)
    for z in (4, 9, 13):
        for x in (1, 5):
            for y in range(2, 11):
                if R.is_air(x, y, z): R.set(x, y, z, MAZE)
    wall_torch(R, 1, 4, 11, "east"); wall_torch(R, 5, 9, 3, "west")
    R.door("south", 3, 1); R.door("north", 3, 6)
    return R

ROOMS = {"maze_court": (maze_court, 2), "stepwell": (stepwell, 2), "catacomb_tower": (catacomb_tower, 2), "spike_bridges": (spike_bridges, 2),
         "spewer_halls": (spewer_halls, 2), "catwalk_maze": (catwalk_maze, 2), "arena_stands": (arena_stands, 2),
         "ossuary_gallery": (ossuary_gallery, 2), "gold_vault": (gold_vault, 2), "priest_cell": (priest_cell, 2), "maze_split": (maze_split, 1),
         "maze_ramp": (maze_ramp, 1)}
CHECK = {"maze_court": dict(max_open=0.3), "arena_stands": dict(max_open=0.3),
         **{p: dict(show=("quiet", "flat"), max_open=1.0) for p in ("maze_split", "maze_ramp")}}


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
