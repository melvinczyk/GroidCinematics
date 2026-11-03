"""The Copper Works' Trials rooms: chambers of the Trials Chambers mod (Jusey1, MIT: tools/refs/trials/README.md) ported into the delve, and
rooms drawn in their manner.

    python tools/make_copper_trials.py [room ...]      (from GroidWorld/)

A Trials chamber is a compact room with thick walls, copper bands, floors of oxidised and fresh copper, grate catwalks across it at ledge
height and ledges cut into its walls, built for players who jump up one block at a time. The delve's walk check allows no hop up a full block,
so each port gets, by hand, the stair flights its ledges need, and its walls the doorways the floor builder joins rooms on.

What a port changes: `trials:` blocks become the Works' own (tuff and dungeon brick, deepslate posts, polished andesite and smooth stone,
EEEAB's iron grate, redstone lamps for the bulbs); the mod's jigsaws become doorways (hallway ones), a floor block (spawner ones) or an
alcove (reward ones); spawn spots are set by hand (`auto_markers` for the rest). Everything else (the shape of the room, its copper
bands, ledges and pillars) is the mod's.
"""
import argparse, os, sys, zlib

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K
import room_edit
from delve_kit import Room, check, auto_markers, FACES
from make_copper_rooms import CU, cu, FOLDER, GRATE, E, STAGES, works, skin, frame, risers, hang, furnace, rail, stairs, H

HERE = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(HERE, "refs", "trials")
FACING4 = ("north", "east", "south", "west")


def pick(x, y, z, table):
    """A weighted block by position: the same room always comes out the same."""
    h = zlib.crc32(f"{x},{y},{z}".encode()) % 1000 / 1000 * sum(w for _, w in table)
    for n, w in table:
        h -= w
        if h < 0: return n
    return table[-1][0]


BRICK = [("minecraft:tuff", 6), (E + "dungeon_brick", 4), ("minecraft:deepslate_bricks", 2), ("minecraft:cracked_deepslate_bricks", 1)]
FLOORS = [("minecraft:polished_andesite", 5), ("minecraft:smooth_stone", 4), ("minecraft:andesite", 1)]


def remap(name, props, x, y, z):
    """One Trials block as the Works' own: (name, props)."""
    n = name.split(":")[-1] if name.startswith("trials:") else None
    if n is None: return name, props
    if n == "tuff_bricks": return pick(x, y, z, BRICK), {}
    if n == "chiseled_tuff_bricks": return "minecraft:polished_deepslate", {}
    if n == "polished_tuff": return pick(x, y, z, FLOORS), {}
    if n == "chiseled_tuff": return "minecraft:chiseled_deepslate", {}
    if n == "chiseled_tuff_bulb": return "minecraft:redstone_lamp", {"lit": "true"}
    if n.startswith("waxed_copper_grate"): return GRATE, {}
    if n == "waxed_copper_trapdoor": return "minecraft:iron_trapdoor", props
    if n == "waxed_chiseled_copper": return "minecraft:waxed_cut_copper", {}
    if n == "waxed_chiseled_copper_oxidized": return "minecraft:waxed_oxidized_cut_copper", {}
    if n == "waxed_copper_door": return "minecraft:iron_door", props
    if n in ("trial_spawner", "trial_vault", "trial_vault_ominous"): return "minecraft:air", {}
    raise SystemExit("no mapping for " + name)


def port(rel, seed=1):
    """A Trials template as a Room of the Works, with its hallway jigsaws returned as [(x, y, z, face)] (y is the jigsaw's, two over the floor)."""
    T = room_edit.load(None, file=os.path.join(SRC, rel + ".nbt"))
    R = Room(T.sx, T.sy, T.sz, seed, 0, CU)
    doors = []
    for (x, y, z), (n, p) in T.b.items():
        if n.endswith("jigsaw"):
            d = T.nbt[(x, y, z)][1]
            nm, final = d["name"][1], d["final_state"][1]
            face = p["orientation"].split("_")[0]
            R.b[(x, y, z)] = ("minecraft:air", {})
            if "hallway_location" in nm or "hallway_placer" in nm: doors.append((x, y, z, face))
            elif "spawner" in nm: R.b[(x, y, z)] = ("minecraft:" + cu("cut", 0), {}) if "copper" in final else ("minecraft:tuff", {})
            continue
        R.b[(x, y, z)] = remap(n, p, x, y, z)
        if (x, y, z) in T.nbt and not n.startswith("trials:"): R.nbt[(x, y, z)] = T.nbt[(x, y, z)]
    return R, doors


def door(R, face, along, floor_y):
    """A delve doorway on {face}: Room.door's frame, a 3 wide way, the jigsaw in the floor."""
    R.door(face, along, floor_y)


def flight(R, x, z, facing, y0, y1, width=3):
    """A stair flight from floor block y0 up to floor block y1 (Room.flight: its last step flush with the landing), in the Works' deepslate."""
    R.flight(x, z, facing, y0, y1, width=width, name="polished_deepslate_stairs")


def walk(R, name, **chk):
    try:
        K.check(R, name, **chk)
        return True
    except SystemExit as e:
        print(str(e).splitlines()[-2:] if False else e)
        return False


# ---- the rooms -----------------------------------------------------------------------------------------------------------------
def doors4(R, y=1, along=7, faces=FACING4):
    """A doorway in the middle of each of {faces} (floor block y), the way through sealed over its lintel with brick like the wall."""
    for f in faces:
        R.door(f, along, y)
        x, z = {"north": (along, 0), "south": (along, R.sz - 1), "west": (0, along), "east": (R.sx - 1, along)}[f]
        for s in (-1, 0, 1):
            for yy in range(y + 5, y + 8):
                xx, zz = (x + s, z) if f in ("north", "south") else (x, z + s)
                if R.is_air(xx, yy, zz) and 0 <= yy < R.sy: R.set(xx, yy, zz, pick(xx, yy, zz, BRICK))


def pillar_chamber():
    """Chamber Pillar: a 3x3 copper pillar in the middle with a grate cross across its top, 6 up. The mod's cross stops short of the pillar
    (its top is a spawner pedestal a step lower than the arms) and is reached by jumping up the wall ledges; here the pedestal is capped with
    grate (one cross, one level) and a flight climbs to the west arm from the north wall and another to the east arm from the south."""
    R, doors = port("chamber_pillar", 11)
    for x in range(6, 9):
        for z in range(6, 9): R.set(x, 7, z, GRATE)
    for x in range(2, 4):                                                       # NW: up the north wall to the west arm
        for z in range(1, 7):
            for y in range(2, 6): R.air(x, y, z)
    flight(R, 3, 1, "south", 1, 7, width=2)
    for x in range(11, 13):                                                     # SE: up the south wall to the east arm
        for z in range(8, 14):
            for y in range(2, 6): R.air(x, y, z)
    flight(R, 11, 13, "north", 1, 7, width=2)
    for y in range(2, 5): R.air(4, y, 1); R.air(10, y, 13)                       # the way onto each flight's lowest tread, from the floor beside it
    doors4(R)
    return R


def declutter(R, drop=("crafting_table", "smithing_table", "anvil", "grindstone", "items_displayed:")):
    """Takes out the stray workstations and the mod's displayed-item blocks (not in the pack): a room keeps only the props that tell its story."""
    for p, (n, _) in list(R.b.items()):
        if any(k in n for k in drop): R.air(*p)


def chamber(rel, seed, extra=(), keep_doors=True):
    """A chamber with its own doorways (where the mod's hallways were: floor block two under the jigsaw) and {extra} more: [(face, along, floor_y)]."""
    R, doors = port(rel, seed)
    for (x, y, z, face) in doors:
        if keep_doors: R.door(face, x if face in ("north", "south") else z, y - 2)
    for face, along, y in extra: R.door(face, along, y)
    declutter(R)
    return R


def clear(R, cells, y0=None, y1=None):
    """Takes out the blocks at {cells} [(x, y, z)]: the posts that split a ledge a player would have to hop."""
    for c in cells: R.air(*c)


def dais(R, cx, cz, y, r=1, block=None):
    """A square dais of copper in the middle of a floor (block y = {y} is the floor): a {r}-radius top one higher, a ring of stairs round it
    each facing in, so every way up is a single stair flush with the top; slabs at the ring's corners."""
    block = block or cu("block", 1)
    for x in range(cx - r, cx + r + 1):
        for z in range(cz - r, cz + r + 1): R.set(x, y + 1, z, block)
    for x in range(cx - r - 1, cx + r + 2):
        for z in range(cz - r - 1, cz + r + 2):
            if abs(x - cx) <= r and abs(z - cz) <= r: continue
            if abs(x - cx) > r and abs(z - cz) > r: R.set(x, y + 1, z, cu("slab", 1), type="bottom"); continue
            f = ("west" if x > cx else "east") if abs(x - cx) > r else ("north" if z > cz else "south")
            R.set(x, y + 1, z, cu("stairs", 1), facing=f, half="bottom")


def lava_chamber():
    """Chamber Lava Pit: a lava pool five deep under a deck of copper beams and grate, doors on the rim. The mod leaves six 3x3 pits open in
    the deck (one wrong step is lava); here each is capped with grate, lava glowing under it, and the posts that split the rim are taken out."""
    R = chamber("chamber_lavapit", 12, (("west", 7, 7), ("east", 7, 7)))
    for cx in (3, 11):
        for cz in (3, 7, 11):
            for x in range(cx - 1, cx + 2):
                for z in range(cz - 1, cz + 2): R.set(x, 7, z, GRATE)
    clear(R, [(5, 8, 1), (9, 8, 1), (5, 8, 13), (9, 8, 13)])
    dais(R, 7, 7, 7)
    return R


def smith_chamber_():
    """Chamber Smith: blast furnaces along the walls on a single sunken floor of oxidised copper; the mod's room as it is, with doors on all four sides."""
    return chamber("chamber_smith", 14, (("south", 7, 1), ("west", 7, 1), ("east", 7, 1)))


def smith_chamber():
    """Chamber Smith with its anvil kept: the two blast furnaces and the anvil between them are the room's one workshop."""
    R = smith_chamber_()
    return R


def threeway_chamber(): return chamber("chamber_threeway", 13, (("south", 7, 1),))
def knight_chamber(): return chamber("chamber_knight", 16, (("south", 7, 1),))
def evoker_chamber(): return chamber("chamber_evoker", 17, (("south", 7, 1),))
def corner_chamber(): return chamber("chamber_corner", 20, (("south", 7, 1), ("west", 7, 1)))
def treasure_chamber(): return chamber("chamber_treasure", 15, (("south", 7, 1),))


OXIDISED = [("waxed_oxidized_copper", 6), ("waxed_weathered_copper", 2), ("waxed_copper_block", 1)]


def casting_chamber():
    """Casting Chamber, drawn in the Trials' manner (15 square, copper bands, oxidised floors, two storeys): a casting basin of lava under a
    flush grate in the middle of the hall floor, a blast furnace on a pier at each corner of it, and a gallery 2 up along the north and
    south walls, each reached by one short flight from the basin's edge (the top step flush with the gallery) and with a doorway on its
    own level. Doors on the hall floor at west and east, on the galleries at north and south: three ways in on two levels."""
    rows = ["#" * 15] + ["#" + "4" * 13 + "#"] * 3 + ["#" + "2" * 13 + "#"] * 7 + ["#" + "4" * 13 + "#"] * 3 + ["#" * 15]
    R, cells = works(15, 11, 15, 41, 0, rows, lambda x, z, h: 6, floor=OXIDISED)
    skin(R, cells)
    frame(R, cells, step=4, off=3, bands=(2, 5), age=lambda x, z: 2 if (x + z) % 3 else 3, lamp=4)
    risers(R, cells, step=4, off=3, band=2, rail_y=False)
    for x in range(5, 10):                                                     # the basin: lava a block under a flush grate
        for z in range(5, 10):
            R.set(x, 1, z, "lava"); R.set(x, 2, z, GRATE)
    for x in range(4, 11):                                                     # a rim of fresh copper round it
        for z in (4, 10): R.set(x, 2, z, cu("block", 0))
    for z in range(5, 10):
        for x in (4, 10): R.set(x, 2, z, cu("block", 0))
    for (px, pz, f) in ((2, 4, "east"), (12, 4, "west"), (2, 9, "east"), (12, 9, "west")):    # four furnace piers
        for dz in (0, 1):
            for y in (3, 4, 5, 6):
                R.set(px, y, pz + dz, "polished_deepslate")
            furnace(R, px + (1 if f == "east" else -1), 3, pz + dz, f)
            R.set(px + (1 if f == "east" else -1), 4, pz + dz, "iron_bars")
    for (z0, face) in ((4, "north"), (10, "south")):                           # the flights: from the basin's edge up to each gallery (3 deep, a rail on its front)
        dz = -1 if face == "north" else 1
        for x in (6, 7, 8):
            for k in (0, 1):
                y = 3 + k
                R.set(x, y, z0 + dz * (0 if k == 0 else 1), "polished_deepslate_stairs", facing=face, half="bottom")
                for yy in range(y + 1, y + 4): R.air(x, yy, z0 + dz * (0 if k == 0 else 1))
            R.set(x, 3, z0 + dz, cells and "polished_deepslate")
    for x in range(1, 14):                                                     # galleries' rails along their front edges, open at the flights
        if x in (6, 7, 8): continue
        for z in (3, 11): R.set(x, 5, z, "iron_bars")
    hang(R, 7, 8, 7, 3)
    for f, along, y in (("west", 7, 2), ("east", 7, 2), ("north", 7, 4), ("south", 7, 4)): R.door(f, along, y)
    return R


ROOMS = {
    "casting_chamber": (casting_chamber, dict(max_open=0.3)),
    "pillar_chamber": (pillar_chamber, {}),
    "lava_chamber": (lava_chamber, {}),
    "smith_chamber": (smith_chamber, {}),
    "threeway_chamber": (threeway_chamber, {}),
    "corner_chamber": (corner_chamber, {}),
    "treasure_chamber": (treasure_chamber, dict(show=("flat",))),
    "trial_hall": (lambda: chamber("hallway_small", 31), dict(show=("quiet", "flat"), max_open=1.0)),
    "trial_hall_long": (lambda: chamber("hallway_long", 32), dict(show=("quiet", "flat"), max_open=1.0)),
}


if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="*"); a.add_argument("--dry", action="store_true")
    o = a.parse_args()
    for name in (o.rooms or ROOMS):
        fn, chk = ROOMS[name]
        R = fn()
        if "quiet" not in chk.get("show", ()): auto_markers(R)
        ok = walk(R, name, **({"max_open": 0.3} | chk))
        if o.dry: R.write("", "", path=os.environ.get("SURVEY_OUT", ".") + "/" + name + ".nbt")
        elif ok: R.write(FOLDER, name)
