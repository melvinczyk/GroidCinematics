"""Large rooms for the delve sets, ported from the reference dungeon mods (tools/port_reference.py) and finished by hand.

    python tools/make_ported_rooms.py [room ...] [--dry]       (from GroidWorld/)

Each room here is one source piece (tools/refs/README.md has where each came from) in the set's blocks, with what the delve needs added by
hand: a second storey where the source was one tall floor (galleries, bridges, flights whose last step is flush with what they reach),
doorways on more than one level, spawn spots, and a centrepiece where the source had a spawner. Every room passes the walk check.
"""
import argparse, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K
import port_reference as P
from make_copper_rooms import GRATE, cu

DECK_C = GRATE                         # the Works' catwalks: EEEAB's iron grate (a pack mod the Copper Works requires)
POST_C = "polished_deepslate"
STEP_C = "polished_deepslate_stairs"


# ---- the Copper Works: When Dungeons Arise's underworld foundry, its 31-block halls --------------------------------------------------
def foundry(rel, gallery_y=8, bridge=True, flights=((13, 6, "west"), (17, 24, "east")), x_in=(4, 26), z_in=(3, 27), skip_deck=()):
    """A foundry hall with a second storey: a grated gallery 4 deep along each long wall at floor block {gallery_y} (the hall floor is 2), a
    bridge across the middle, posts under the galleries' edges, iron-bar rails, and {flights} [(x, z, toward the wall)] from the floor up to
    them. The source's hall stays as it was under and between the galleries."""
    R = P.port("wda", rel, "copper")
    P.doors(R)
    xa, xb = x_in
    za, zb = z_in
    gw = [(xa, xa + 3), (xb - 3, xb)]
    for g0, g1 in gw:
        for x in range(g0, g1 + 1):
            for z in range(za, zb + 1):
                if (x, z) in skip_deck: continue
                if R.is_air(x, gallery_y, z): R.set(x, gallery_y, z, DECK_C)
                for up in range(1, 4):                                                   # head room on the gallery: only the windows stay
                    n = R.get(x, gallery_y + up, z)
                    if not n.endswith(("lava", "glass_pane", "jigsaw")): R.air(x, gallery_y + up, z)
        edge = g1 + 1 if g0 == xa else g0 - 1
        for z in range(za, zb + 1, 6):                                                   # posts under the deck's open edge
            px = g1 if g0 == xa else g0
            for y in range(3, gallery_y): R.set(px, y, z, POST_C)
        for z in range(za, zb + 1):
            px = g1 if g0 == xa else g0
            if R.is_air(px + (1 if g0 == xa else -1), gallery_y, z): R.set(px, gallery_y + 1, z, "iron_bars")
    if bridge:
        zc = (za + zb) // 2
        for x in range(xa + 4, xb - 3):
            for z in range(zc - 1, zc + 2): R.set(x, gallery_y, z, DECK_C)
            for z in (zc - 2, zc + 2): R.set(x, gallery_y + 1, z, "iron_bars")
        for g0, g1 in gw:
            px = g1 if g0 == xa else g0
            for z in range(zc - 1, zc + 2): R.air(px, gallery_y + 1, z)
    for (x, z, toward) in flights:                                                      # flights from the hall floor up to a gallery
        k = gallery_y - 2
        dx = -1 if toward == "west" else 1
        x0 = x
        P.flight(R, x0, z, toward, 2, gallery_y, width=3, name=STEP_C)
        px = x0 + dx * (k - 1)
        for w in range(3):
            R.air(px, gallery_y + 1, z + w); R.air(px + dx, gallery_y + 1, z + w)
    return R


def gallery_doors(R, y=8, west_z=24, east_z=6, depth=5):
    """Doorways at gallery height, through the hall's thick walls: one in the west wall and one in the east, at the far ends of the galleries."""
    for face, along in (("west", west_z), ("east", east_z)):
        P.open_way(R, face, along, y, R.P.door["final"], depth=depth)
        x = 0 if face == "west" else R.sx - 1
        R.doorway(x, y, along, face, R.P.door["final"], R.P.door["pool"])
        R.doors.append((face, along, y))


def ladle(R, x, z, top=25, length=12):
    """The hall's centrepiece: a ladle of copper on chains from the roof, over a ring of grate on the floor (where the source had its spawner)."""
    for i in range(length): R.set(x, top - i, z, "chain", axis="y")
    yb = top - length
    for dx in (-1, 0, 1):
        for dz in (-1, 0, 1):
            R.set(x + dx, yb, z + dz, cu("block", 2) if (dx or dz) else "lava_cauldron")
    for dx, dz in ((-1, -1), (1, -1), (-1, 1), (1, 1)):
        for i in range(1, 4): R.set(x + dx, yb + i, z + dz, "chain", axis="y")


def furnace_nave():
    """The Furnace Nave (WDA foundry_corridor_0): a 23 by 31 hall under a roof 24 up, lava falling behind tall windows down both long walls.
    Galleries along both windows, a bridge across, a copper ladle hung over the middle; doors at the hall's two ends on the floor and at the
    galleries' far ends."""
    R = foundry("foundry_corridor_0")
    gallery_doors(R)
    ladle(R, 15, 15, top=25, length=11)
    return R


def ladle_crossing():
    """The Ladle Crossing (WDA foundry_corridor_crossing_4): the hall turns a corner (doors north and east), chains hang in a ring from the
    roof; galleries on both long walls, the east one cut where the east way comes in."""
    R = foundry("foundry_corridor_crossing_4", flights=((13, 6, "west"), (17, 6, "east")))
    for face, along in (("west", 24),):
        P.open_way(R, face, along, 8, R.P.door["final"], depth=5)
        R.doorway(0, 8, along, face, R.P.door["final"], R.P.door["pool"]); R.doors.append((face, along, 8))
    return R


def casting_cross():
    """The Casting Cross (WDA foundry_corridor_crossing_1): the hall's four ways meet in a square; galleries on the north and south walls
    instead (the cross runs through east and west), a casting basin of lava under grate in the middle."""
    R = P.port("wda", "foundry_corridor_crossing_1", "copper")
    P.doors(R)
    gy = 8
    for z0, z1 in ((3, 6), (24, 27)):                                                  # galleries north and south
        for x in range(7, 24):
            for z in range(z0, z1 + 1):
                if R.is_air(x, gy, z): R.set(x, gy, z, DECK_C)
        edge = z1 if z0 == 3 else z0
        for x in range(7, 24, 4):
            for y in range(3, gy): R.set(x, y, edge, POST_C)
        for x in range(7, 24): R.set(x, gy + 1, edge + (1 if z0 == 3 else -1) * 0, "iron_bars") if False else None
        for x in range(7, 24):
            nz = edge + (1 if z0 == 3 else -1)
            if R.is_air(x, gy, nz): R.set(x, gy + 1, edge, "iron_bars")
    P.flight(R, 9, 12, "north", 2, gy, width=3, name=STEP_C)                            # up to the north gallery from the cross
    P.flight(R, 21, 18, "south", 2, gy, width=3, name=STEP_C)
    for (x, z) in [(9, 6), (10, 6), (11, 6), (21, 24), (20, 24), (19, 24)]: R.air(x, gy + 1, z)
    for x in range(12, 19):                                                            # the casting basin
        for z in range(12, 19):
            edge = x in (12, 18) or z in (12, 18)
            R.set(x, 2, z, cu("cut", 0) if edge else GRATE)
            if not edge: R.set(x, 1, z, "lava")
    for face, along in (("north", 21), ("south", 9)):
        P.open_way(R, face, along, gy, R.P.door["final"], depth=4)
        R.doorway(along, gy, 0 if face == "north" else R.sz - 1, face, R.P.door["final"], R.P.door["pool"]); R.doors.append((face, along, gy))
    ladle(R, 15, 15, top=25, length=10)
    return R


def mine_hub():
    """The Mine Hub (WDA scorched_mines hub, its four quarters joined as the source joins them): a domed crater 49 across, a ring terrace
    round a floor broken by spoil, copper-ribbed arches over its four ways, the well shaft's column in the middle. The crown of the dome
    (nothing reaches it) is filled in."""
    R = P.assemble("wda", [("scorched_mines_hub_part_0", (0, 0)), ("scorched_mines_hub_part_1", (24, 0)),
                           ("scorched_mines_hub_part_3", (0, 24)), ("scorched_mines_hub_part_2", (24, 24))], "copper")
    P.doors(R)
    K.reach_lofts(R, label="mine_hub")
    P.seal_unreached(R, heights=set(range(19, 26)))
    return R


# ---- the Labyrinth of Asterion ----------------------------------------------------------------------------------------------------------
AB = P.A + "ancient_bricks"


def sunken_terraces():
    """The Sunken Terraces (Epic Structures, rooms/room17): a ruin of terraces round a sunken court 35 across, stairs climbing its walls to
    galleries 11 up, a water channel through the low court; ways in on three heights. A roof put on at 23 and the tops of its walls built up
    to it (nothing walks there)."""
    R = P.port("epic", "room17", "asterion")
    P.doors(R)
    P.seal_unreached(R, roof=23, block=AB, heights={19})
    return R


def moss_atrium():
    """The Moss Atrium (Epic Structures, rooms/room11): a square atrium 27 across, stairs round three sides up to a ring gallery, bars over
    the windows of its upper storey; ways in on the floor (west, east) and the gallery (north, south)."""
    R = P.port("epic", "room11", "asterion")
    P.doors(R)
    return R


def fallen_bridge():
    """The Fallen Bridge (WDA plague_asylum room_4_pit): two timber decks face each other across a pit 34 long; the bridge between them has
    fallen and lies as a ramp down to the pit floor, the only way between the decks."""
    R = P.port("wda", "plague_asylum_room_4_pit", "asterion")
    P.doors(R)
    return R


def pit_crossing():
    """The Pit Crossing (WDA plague_asylum corridor_4_crossing_pit): a round shaft, a landing ring 9 up with ways out on four sides, the pit
    under it."""
    R = P.port("wda", "plague_asylum_corridor_4_crossing_pit", "asterion")
    P.doors(R)
    return R


def maze_heart():
    """The Maze Heart (Dungeons Enhanced, monster_maze boss): the chamber at the centre of a hedge maze, 25 across: broken walls of the maze
    run into it, vines over everything, a raised dais in the middle."""
    R = P.port("de", "monster_maze__boss", "asterion")
    P.doors(R)
    return R


def vine_hall():
    """The Vine Hall (Dungeons Enhanced, monster_maze big_room): a long hall, a gallery down one side, vines hanging through it."""
    R = P.port("de", "monster_maze__big_room", "asterion")
    P.doors(R)
    return R


def cell_gallery():
    """The Cell Gallery (Dungeons Enhanced, monster_maze prison): a run of barred cells on two storeys down a narrow hall."""
    R = P.port("de", "monster_maze__prison", "asterion")
    P.doors(R)
    return R


def sealed_tomb():
    """The Sealed Tomb (Dungeons Enhanced, deep_crypt large_tomb): a mazesteel tomb on a raised floor in a square crypt, ways in on all sides."""
    R = P.port("de", "deep_crypt__large_tomb", "asterion")
    P.doors(R)
    return R


# ---- rooms that need only the porter's own fixes (doorways, flush steps for the source's hops, ladders to its lofts) -------------------
SIMPLE = {
    # name: (set, mod, source, what it is)
    "glacier_ruin": ("frozen", "epic", "medium_ice_room8", "Glacier Ruin (Epic Structures, ice medium_ice_room8): a stone barracks buried in a "
                     "glacier 31 across, its floors broken open, the ice grown through its rooms; ladders and stairs between its four storeys."),
    "ice_stair_hall": ("frozen", "epic", "ice_room5", "Ice Stair Hall (Epic Structures, ice large_ice_room5): a tall hall cut into the ice, a "
                       "stair climbing its long wall to a gallery 10 up and a lookout over the door."),
    "dig_cavern": ("tomb", "epic", "sand_room4", "Dig Cavern (Epic Structures, sand large_sand_room4): a cavern 48 across where the diggers broke "
                   "into the tomb rock: timber platforms on posts at many heights round a sunken floor, ladders between them."),
    "pillared_court": ("tomb", "epic", "medium_sand_room6", "Pillared Court (Epic Structures, sand medium_sand_room6): a low court 31 square "
                       "under a roof on pillars, raised walks down its sides, six ways in."),
    "sand_gallery": ("tomb", "epic", "sand_room21", "Sand Gallery (Epic Structures, sand large_sand_room21): a chamber with a gallery 10 up on "
                     "three sides, reached by stairs and ladders."),
    "moss_court": ("stone_labyrinth", "epic", "plains_room14", "Moss Court (Epic Structures, plains medium_plains_room14): a sunken court 25 "
                   "square, a raised walk round it."),
    "broken_stair_hall": ("stone_labyrinth", "epic", "room12", "Broken Stair Hall (Epic Structures, rooms/room12): stairs climbing round a "
                          "hall 21 by 25 to landings on three heights."),
    "maze_chapel": ("stone_labyrinth", "de", "monster_maze__church", "Maze Chapel (Dungeons Enhanced, monster_maze church): a long chapel, pews "
                    "on steps toward an altar."),
}


def simple(name):
    st, mod, rel, _ = SIMPLE[name]
    R = P.port(mod, rel, st)
    P.doors(R)
    P.auto_steps(R, P.STAIR[st])
    K.reach_lofts(R, most=12, label=name)
    P.auto_steps(R, P.STAIR[st])                          # a ladder can bring floor into reach that has its own hop
    return R


# ---- the Copper Works' Trials Chambers rooms: Jusey1's Trials (MIT), block for block ------------------------------------------------------
# The rooms are the mod's, whole: its own blocks (Groid World's copies, memory/delve/TrialsBlocks), its shapes, ledges, copper and props. Only
# its spawners, vaults and redstone go, a doorway is opened where the mod had only one (a delve room is walked through), a step is set where it
# made the player jump up a block, and a ladder where a ledge had no way up. The floor is built round them: the entrance is the start room, the
# central chamber the guardian every floor ends in, the hall chambers the big fights, the hallways the passages.
TB = "groidcinematics:trials_tuff_bricks"
OPP = {"north": "south", "south": "north", "west": "east", "east": "west"}
TRIALS = {
    # name: (source in tools/refs/trials, faces to add a doorway on (at the source door's height), check flags)
    "trials_entrance": ("hallway_entrance", (), ("flat",)),
    "trials_heart": ("central_chamber", (), ()),
    "geode_chamber": ("central_geode", (), ()),
    "trial_hall_chamber": ("hallway_chamber", (), ()),
    "snow_hall": ("hallway_snowchamber", (), ()),
    "pillar_chamber": ("chamber_pillar", ("south",), ()),
    "lava_chamber": ("chamber_lavapit", (), ()),
    "smith_chamber": ("chamber_smith", ("south",), ()),
    "corner_chamber": ("chamber_corner", (), ()),
    "treasure_chamber": ("chamber_treasure", ("south",), ("flat",)),
    "threeway_chamber": ("chamber_threeway", (), ()),
    "bed_chamber": ("chamber_bed", ("south",), ("flat",)),
    "frost_chamber": ("chamber_chillager", ("south",), ()),
    "evoker_chamber": ("chamber_evoker", ("south",), ()),
    "fountain_chamber": ("chamber_fountain", ("south",), ()),
    "illusion_chamber": ("chamber_illusioner", ("south",), ()),
    "shaft_chamber": ("chamber_kevinator", (), ()),
    "knight_chamber": ("chamber_knight", ("south",), ("flat",)),
    "pen_chamber": ("chamber_pig", ("south",), ()),
    "snow_chamber": ("chamber_snow", ("south",), ()),
    "tower_chamber": ("chamber_tower", (), ()),
    "tree_chamber": ("chamber_tree", ("south",), ()),
    "water_chamber": ("chamber_water", ("south",), ()),
    "trial_hall": ("hallway_small", (), ("flat", "quiet")),
    "trial_hall_long": ("hallway_long", (), ("flat", "quiet")),
}


def entrance_ways(R):
    """The Trials Entrance as a start room. The mod came in from the surface: an open stair south of the box's walls, and across the room a wall of
    copper a piston door moved (its redstone is gone, so it stood shut for good). The door is taken out, and the stair walled and roofed into a stairwell
    with the room's second doorway at its foot."""
    for z in (7, 8, 9):
        for x in (4, 5, 6):
            for y in (6, 7, 8): R.air(x, y, z)
    for x in (4, 5, 6): R.set(x, 5, 8, "minecraft:waxed_oxidized_cut_copper")
    for z in range(11, R.sz):
        step = R.sz - 1 - z                                                # the flight: its foot at y 0 on the south face, its head at the room's floor (y 5)
        for x in range(R.sx):
            for y in range(R.sy):
                if 4 <= x <= 6 and step < y <= step + 4: R.air(x, y, z)
                elif R.is_air(x, y, z): R.set(x, y, z, TB)
    R.doorway(5, 0, R.sz - 1, "south", R.P.door["final"], R.P.door["pool"])
    R.doors.append(("south", 5, 0))


def trials(name):
    rel, extra, _ = TRIALS[name]
    R = P.port("trials", rel, "trials")
    if name == "trials_heart":                                            # the guardian: one way in (south), the rest walled up
        made = P.doors(R, only=("south",))
        for (x, y, z), face in R.source_doors:
            if face != "south" and P.on_face(R, (x, y, z), face): P.plug(R, face, x if face in ("north", "south") else z, P.door_floor(R, x, y, z, face), TB)
        P.main_door(R, "south")
    else:
        made = P.doors(R)
        for face in extra:
            src = next(m for m in made if m[0] == OPP[face])
            P.door(R, face, R.sx // 2 if face in ("north", "south") else R.sz // 2, src[2])
        if name == "trials_entrance":
            P.main_door(R, "north")
            entrance_ways(R)
    P.auto_steps(R, P.STAIR["trials"])
    K.reach_lofts(R, most=12, label=name)
    P.auto_steps(R, P.STAIR["trials"])
    return R


ROOMS = {
    "furnace_nave": (furnace_nave, dict(max_open=0.45)),
    "ladle_crossing": (ladle_crossing, dict(max_open=0.45)),
    "casting_cross": (casting_cross, dict(max_open=0.45)),
    "mine_hub": (mine_hub, dict(max_open=0.45)),
    "sunken_terraces": (sunken_terraces, dict(max_open=0.45)),
    "moss_atrium": (moss_atrium, dict(max_open=0.45)),
    "fallen_bridge": (fallen_bridge, dict(max_open=0.45)),
    "pit_crossing": (pit_crossing, dict(max_open=0.45)),
    "maze_heart": (maze_heart, dict(max_open=0.45)),
    "vine_hall": (vine_hall, dict(max_open=0.45)),
    "cell_gallery": (cell_gallery, dict(max_open=0.45)),
    "sealed_tomb": (sealed_tomb, dict(max_open=0.45)),
}
FOLDER = {n: "copper/delve" for n in ("furnace_nave", "ladle_crossing", "casting_cross", "mine_hub")}
for _n, (_st, *_r) in SIMPLE.items():
    ROOMS[_n] = ((lambda n=_n: simple(n)), dict(max_open=0.45))
    FOLDER[_n] = _st + "/delve"
for _n, (_rel, _x, _show) in TRIALS.items():
    ROOMS[_n] = ((lambda n=_n: trials(n)), dict(max_open=0.45, show=_show))
    FOLDER[_n] = "copper/delve"
FOLDER.update({n: "asterion/delve" for n in ("sunken_terraces", "moss_atrium", "fallen_bridge", "pit_crossing", "maze_heart", "vine_hall", "cell_gallery", "sealed_tomb")})


if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="*"); a.add_argument("--dry", action="store_true")
    o = a.parse_args()
    bad = []
    for name in (o.rooms or ROOMS):
        fn, chk = ROOMS[name]
        R = fn()
        if "quiet" not in chk.get("show", ()): K.auto_markers(R, n=10)
        try:
            K.check(R, name, **chk)
        except SystemExit as e:
            print(e); bad.append(name); continue
        print("  ", P.palette(R))
        if o.dry: R.write("", "", path=os.path.join(os.environ.get("SURVEY_OUT", "."), name + ".nbt"))
        else: R.write(FOLDER[name], name)
    if bad: sys.exit("failed: " + ", ".join(bad))
