"""The Dwemer Ruin and the Draugr Barrow: two delve sets built from Mebahel's dungeons (Dwarven Automatons 1.4.0, Draugr Invasion 2.2.1; CC0),
kept as Mebahel built them (docs/delve/MEBAHEL.md). Run from GroidWorld/:

    python tools/make_mebahel_rooms.py [room ...] [--dry] [--list]

What a port changes, and nothing else:
- **Blocks stay the source's.** Vanilla blocks as they are; Mebahel's building blocks are Groid World's copies (groidcinematics:mb_*: Dwemer metal, pipes,
  gears, nirnroot, deathbell, hanging moss, glowing mushrooms). What Groid World does not port becomes a plain stand-in: chests a barrel (the delve pays),
  the Draugr altar and the spellcaster traps chiseled stone brick, the dormant spider block Dwemer metal. Spawners, structure blocks and the mod's baked-in
  mobs go: the delve spawns its own (rooms keep the source's mobs as their foes, docs/delve/MEBAHEL.md).
- **Doorways where Mebahel joined its pieces.** Every horizontal jigsaw on a face becomes a delve doorway (port_reference.doors).
- **Mega-structures are assembled first** from their own jigsaws (tools/jigsaw_layout.py): Raldbthar (4 tiles), Blackreach (30), the Draugr Fort (6) and
  Bastion (45). Their outer jigsaws are their doorways.
- **Variants.** Mebahel's "_secret" pieces (the same room with a hidden way) are delve variants of their room when size and doorways match, else rooms.
Each room must pass the walk check (doorways joined on foot); the rules relaxed for a source built for jumping are named per room.
"""
import argparse, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K
import port_reference as P
import room_edit
from delve_kit import Room, Palette
from jigsaw_layout import layout
import cave_wrap

REFS = P.REFS
G = "groidcinematics:mb_"
DW, DR, CORE = "mebahelcreaturesdwarven:", "mebahelcreaturesdraugr:", "mebahelelderscrollscore:"

# Mebahel's blocks as Groid World ships them (MebahelBoot), or their stand-ins
MB = {DW + "dwemer_metal_block": G + "dwemer_metal_block", DW + "dwemer_metal_pipe": G + "dwemer_metal_pipe",
      DW + "dwemer_metal_pipe_gear": G + "dwemer_metal_pipe_gear", DW + "dwarven_spider_block": G + "dwemer_metal_block",
      DW + "dwemer_chest": "minecraft:barrel", DR + "draugr_chest": "minecraft:barrel", DR + "draugr_altar": "minecraft:chiseled_stone_bricks",
      DR + "dungeon_spellcaster_trap_firebolt": "minecraft:chiseled_stone_bricks", DR + "dungeon_spellcaster_trap_frost_spike": "minecraft:chiseled_stone_bricks",
      DR + "dungeon_spellcaster_trap_frostbite": "minecraft:chiseled_stone_bricks", "antiquebeasts:dwemer_metal_block": G + "dwemer_metal_block",
      "antiquebeasts:amphora": "minecraft:decorated_pot"}
for p in ("nirnroot", "crimson_nirnroot", "deathbell", "hanging_moss", "hanging_moss_plant", "glowing_wall_mushroom"): MB[CORE + p] = G + p
for p in ("lover", "ranger", "strider", "thief", "traveler", "warrior"): MB[CORE + p + "_standing_stone"] = G + p + "_standing_stone"   # the stones, without their blessing
# Mebahel's mechanisms (piston doors on pressure plates, button-opened iron doors, redstone under the floors): kept, unlike other ports'
# decorative pass (port_reference.MECHANISM). Only TNT goes: a delve room is not to be blown open.
KEPT_MECH = set(P.MECHANISM) - {"tnt"} | {"iron_door", "iron_trapdoor", "redstone_lamp"}
KEEP_PROPS = ("dwemer_metal_pipe", "dwemer_metal_pipe_gear", "glowing_wall_mushroom", "hanging_moss", "standing_stone")   # their own states carry over

MARK = {"melee": "white_concrete", "ranged": "light_gray_concrete", "skirmisher": "gray_concrete", "brute": "black_concrete",
        "flyer": "yellow_concrete", "support": "cyan_concrete"}
DWEMER = Palette(wall="stone_bricks", floor="smooth_stone", trim="polished_andesite", pillar=(G + "dwemer_metal_block", {}), stairs="stone_brick_stairs",
                 slab="stone_brick_slab", rail="stone_brick_wall", bars="iron_bars", lamp="lantern", hanging="lantern", chain="chain",
                 door=dict(pillar=(G + "dwemer_metal_block", {}), lintel=G + "dwemer_metal_block", final="stone_bricks", pool="dwemer/delve"), markers=MARK)
DRAUGR = Palette(wall="stone_bricks", floor="cobblestone", trim="mossy_stone_bricks", pillar=("chiseled_stone_bricks", {}), stairs="stone_brick_stairs",
                 slab="stone_brick_slab", rail="cobblestone_wall", bars="iron_bars", lamp="soul_lantern", hanging="soul_lantern", chain="chain",
                 door=dict(pillar=("chiseled_stone_bricks", {}), lintel="chiseled_stone_bricks", final="stone_bricks", pool="draugr/delve"), markers=MARK)
P.SETS["dwemer"] = dict(table={"__mass": "stone"}, door=DWEMER.door, folder="dwemer/delve", palette=lambda: DWEMER)
P.SETS["draugr"] = dict(table={"__mass": "stone"}, door=DRAUGR.door, folder="draugr/delve", palette=lambda: DRAUGR)


def block(n, p, table):
    """One source block: Mebahel's as Groid World's, the rest through port_reference.remap. None is air."""
    if n in MB:
        t = MB[n]
        if t.endswith("barrel"): return t, {"facing": "up", "open": "false"}
        return t, (dict(p) if any(t.endswith(k) for k in KEEP_PROPS) else {})
    if n.startswith(("mebahel", "antiquebeasts:")): return None             # anything else of theirs: not ported
    base = n.split(":")[-1]
    if n.startswith("minecraft:") and (base in KEPT_MECH or base.endswith(("_button", "_pressure_plate")) or base == "cobweb"):
        return n, dict(p)                                                  # Mebahel's puzzles and traps work as built
    return P.remap(n, p, table)


def port(mod, folder, parts, set_):
    """{parts} [(piece, (dx, dy, dz))] of tools/refs/{mod}/{folder} as one Room in {set_}, with their jigsaws kept for doors()."""
    S = P.SETS[set_]
    loaded = [(room_edit.load(None, file=os.path.join(REFS, mod, folder, n + ".nbt")), o) for n, o in parts]
    lo = [min(o[i] for _, o in loaded) for i in range(3)]
    hi = [max(o[i] + (T.sx, T.sy, T.sz)[i] for T, o in loaded) for i in range(3)]
    R = Room(hi[0] - lo[0], hi[1] - lo[1], hi[2] - lo[2], 1)
    R.P = S["palette"]()
    R.source_doors = []
    for T, (ox, oy, oz) in loaded:
        for (x, y, z), (n, p) in T.b.items():
            q = (x + ox - lo[0], y + oy - lo[1], z + oz - lo[2])
            if n.endswith("jigsaw"):
                face = p.get("orientation", "up_north").split("_")[0]
                if face in P.INWARD: R.source_doors.append((q, face))
                continue
            r = block(n, p, S["table"])
            if r is None: continue
            if q in R.b and R.b[q][0] != "minecraft:air" and r[0] == "minecraft:air": continue   # a tile's air never cuts its neighbour's wall
            R.b[q] = r
            if (x, y, z) in T.nbt and not any(k in n for k in ("chest", "barrel", "shulker", "hopper", "dispenser", "dropper", "spawner")):
                R.nbt[q] = T.nbt[(x, y, z)]
    doors_ = {q: v for q, v in R.b.items() if v[0].endswith("iron_door")}
    P.tidy(R)
    R.b.update(doors_)                                                     # tidy opens iron doors; Mebahel's open on their buttons
    return R


def ground_doors(R, faces=("north", "south", "west", "east")):
    """For a surface building with no jigsaws on its outside (the Draugr Fort and Bastion stand on their own ground): a doorway in the middle of
    each face where the ground meets it, the top of the ground there its floor. The approach on the ground is the source's own."""
    for face in faces:
        along_n = R.sx if face in ("north", "south") else R.sz
        best = None
        for along in sorted(range(3, along_n - 3), key=lambda a: abs(a - along_n // 2)):
            x, z = {"north": (along, 0), "south": (along, R.sz - 1), "west": (0, along), "east": (R.sx - 1, along)}[face]
            top = max((y for y in range(R.sy) if P.solid(R, x, y, z)), default=None)
            if top is None or top + 4 >= R.sy: continue
            dx, dz = P.INWARD[face]
            if all(R.is_air(x + dx, top + h, z + dz) for h in (1, 2)): best = (x, top, z, along); break
        if best:
            x, fy, z, along = best
            P.open_way(R, face, along, fy, R.P.door["final"])
            R.doorway(x, fy, z, face, R.P.door["final"], R.P.door["pool"])
            R.doors.append((face, along, fy))


def mega(mod, folder, start, pieces=None):
    off, box, _ = layout(os.path.join(REFS, mod, folder), start, pieces)
    return [(n, o) for n, o in off.items()]


# ---- the rooms: (name, mod, folder, parts, set, kinds note, check relaxations) ------------------------------------------------------
def one(p): return [(p, (0, 0, 0))]


DWR = ("mebahel_dw", "dwemer_ruin")
CR = ("mebahel_dr", "draugr_crypt_skeletal_dragon")
ROOMS = {
    # Dwemer Ruin (Raldbthar's halls and the corridors that join them)
    "dwemer_start": (DWR, one("dwemer_ruin_room_start"), "dwemer", ()),
    "dwemer_hall": (DWR, one("dwemer_ruin_room_1"), "dwemer", ()),
    "dwemer_works": (DWR, one("dwemer_ruin_room_2"), "dwemer", ("flat",)),
    "dwemer_cross": (DWR, one("dwemer_ruin_room_3"), "dwemer", ("flat",)),
    "dwemer_gallery": (DWR, one("dwemer_ruin_room_4"), "dwemer", ()),
    "dwemer_forge": (DWR, one("dwemer_ruin_room_5"), "dwemer", ("lofts", "secrets",)),
    "dwemer_cistern": (DWR, one("dwemer_ruin_room_6"), "dwemer", ()),
    "dwemer_passage_1": (DWR, one("dwemer_ruin_corridor_1"), "dwemer", ("quiet",)),
    "dwemer_passage_2": (DWR, one("dwemer_ruin_corridor_2"), "dwemer", ("quiet",)),
    "dwemer_passage_3": (DWR, one("dwemer_ruin_corridor_3"), "dwemer", ("quiet",)),
    "dwemer_passage_4": (DWR, one("dwemer_ruin_corridor_4"), "dwemer", ("lofts", "secrets", "quiet", "flat")),
    "dwemer_passage_5": (DWR, one("dwemer_ruin_corridor_5"), "dwemer", ("lofts", "secrets", "quiet",)),
    "dwemer_stair_down": (DWR, one("dwemer_ruin_corridor_down"), "dwemer", ("quiet",)),
    "dwemer_stair_up": (DWR, one("dwemer_ruin_corridor_up"), "dwemer", ("quiet",)),
    "dwemer_lift_shaft": (DWR, one("dwemer_ruin_tower_up"), "dwemer", ("lofts", "quiet",)),
    "raldbthar": (DWR, "mega:dwemer_ruin_raldbthar_1:dwemer_ruin_raldbthar_1,dwemer_ruin_raldbthar_2,dwemer_ruin_raldbthar_3,dwemer_ruin_raldbthar_4", "dwemer", ()),
    "blackreach": (DWR, "mega:dwemer_ruin_blackreach_middle_8:blackreach_tiles", "dwemer", ("cave",)),
    # Draugr Barrow (the Skeletal Dragon crypt)
    "barrow_hall": (CR, one("draugr_crypt_big_room_1_a"), "draugr", ()),
    "barrow_hall_wide": (CR, one("draugr_crypt_big_room_1_b"), "draugr", ()),
    "barrow_shaft": (CR, one("draugr_crypt_big_room_2"), "draugr", ()),
    "barrow_court": (CR, one("draugr_crypt_big_room_3"), "draugr", ("lofts",)),
    "barrow_court_hidden": (CR, one("draugr_crypt_big_room_3_secret_1"), "draugr", ("lofts",)),
    "barrow_court_deep": (CR, one("draugr_crypt_big_room_3_secret_2"), "draugr", ("lofts",)),
    "barrow_tombs": (CR, one("draugr_crypt_big_room_4"), "draugr", ()),
    "barrow_nave": (CR, one("draugr_crypt_big_room_5"), "draugr", ()),
    "barrow_deep": (CR, one("draugr_crypt_big_room_6"), "draugr", ()),
    "barrow_dragon": (CR, one("draugr_crypt_skeletal_dragon"), "draugr", ()),
    "barrow_lodge": (CR, one("draugr_crypt_ice_lodge_1"), "draugr", ()),
    "barrow_lodge_low": (CR, one("draugr_crypt_ice_lodge_2"), "draugr", ("flat",)),
    "barrow_cell": (CR, one("draugr_crypt_small_room_1"), "draugr", ("flat",)),
    "barrow_cell_small": (CR, one("draugr_crypt_small_room_2"), "draugr", ("flat",)),
    "barrow_passage_1": (CR, one("draugr_crypt_corridor_1"), "draugr", ("quiet", "flat")),
    "barrow_passage_up": (CR, one("draugr_crypt_corridor_up"), "draugr", ("quiet", "flat")),
    "barrow_crossing": (CR, one("draugr_crypt_corridor_2"), "draugr", ("quiet",)),
    "barrow_landing": (CR, one("draugr_crypt_corridor_3"), "draugr", ("quiet",)),
    "barrow_landing_long": (CR, one("draugr_crypt_corridor_3_secret_3"), "draugr", ("lofts", "secrets", "quiet",)),
    "barrow_corner": (CR, one("draugr_crypt_corridor_4"), "draugr", ("quiet", "flat")),
    "barrow_stairwell": (CR, one("draugr_crypt_corridor_down_1"), "draugr", ()),
    "barrow_spire": (CR, one("draugr_crypt_up_1"), "draugr", ("quiet", "flat")),
}

# ---- Mebahel's surface and open-air pieces, each on the floor of a great cave (tools/cave_wrap.py): towers, the observatory, the church and its
# graveyard, the watchtower, the Fort and the Bastion, kept block for block; the cave gives them ground, walls with doorways and a rock sky.
# (name: (set, [(source, spec, (x, z))], wrap keywords)); a spec is one(piece) or "mega:<start>:" as for ROOMS.
DWT = ("mebahel_dw", "dwemer_tower")
OBS = ("mebahel_dw", "end_dwarven_observatory")
DTW = ("mebahel_dr", "draugr_tower")
STONES = ("mebahel_es", "standing_stones")
CHURCH, RUIN, GRAVE = ("mebahel_dr", "ruined_church"), ("mebahel_dr", "ruin"), ("mebahel_dr", "simple_grave")
CAVE_ROOMS = {
    "dwemer_observatory": ("dwemer", [(OBS, "mega:end_dwarven_observatory_1:", (0, 0))], dict(pad=12, head=8)),
    "dwemer_spires": ("dwemer", [(DWT, one("dwemer_tower"), (0, 0)), (DWR, one("dwemer_ruin_blackreach_tower"), (35, 3)),
                                 (DWR, one("dwemer_ruin_blackreach_elevator"), (5, 37)), (DWR, one("dwemer_tower"), (36, 36))], dict(pad=10, head=10)),
    "barrow_churchyard": ("draugr", [(CHURCH, one("ruined_church_1"), (0, 0)), (RUIN, one("ruin_1"), (36, 0)),
                                     (GRAVE, one("simple_grave_1"), (3, 24)), (GRAVE, one("simple_grave_2"), (10, 24)), (GRAVE, one("simple_grave_3"), (17, 24)),
                                     (GRAVE, one("simple_grave_2"), (6, 30)), (GRAVE, one("simple_grave_1"), (13, 30)), (GRAVE, one("simple_grave_3"), (36, 24))],
                          dict(pad=14, head=10)),
    # the six standing stones of Elder Scrolls Core, each on its own patch of ground, in a ring round the cave
    "barrow_stone_circle": ("draugr", [(STONES, one(n + "_standing_stone"), xz) for n, xz in (("warrior", (22, 0)), ("thief", (40, 10)), ("lover", (40, 32)),
                                       ("ranger", (22, 42)), ("strider", (4, 32)), ("traveller", (4, 10)))], dict(pad=14, head=12, min_height=34, outcrops=7)),
    "barrow_watchtower": ("draugr", [(DTW, "mega:draugr_tower_bottom:", (0, 0)), (CR, one("draugr_crypt_surface_1"), (34, 10))], dict(pad=12, head=8)),
    "draugr_fort": ("draugr", [(("mebahel_dr", "draugr_fort"), "mega:draugr_fort_2:", (0, 0))], dict(pad=6, head=8)),
    "draugr_bastion": ("draugr", [(("mebahel_dr", "draugr_bastion"), "mega:draugr_bastion_7:", (0, 0))], dict(pad=5, head=6)),
}
# Mebahel's "_secret" pieces: the same room with a hidden way, drawn as variants (size and doorways match)
VARIANTS = {"barrow_shaft": ["draugr_crypt_big_room_2_secret_1"], "barrow_cell": ["draugr_crypt_small_room_1_secret_1"],
            "barrow_crossing": ["draugr_crypt_corridor_2_secret_1", "draugr_crypt_corridor_2_secret_2"],
            "barrow_landing": ["draugr_crypt_corridor_3_secret_1", "draugr_crypt_corridor_3_secret_2"],
            "barrow_landing_long": ["draugr_crypt_corridor_3_secret_4"], "barrow_corner": ["draugr_crypt_corridor_4_secret_1"]}


def parts_of(src, spec):
    mod, folder = src
    if isinstance(spec, list): return spec
    _, start, pieces = spec.split(":", 2)
    if pieces == "blackreach_tiles":
        pieces = [f[:-4] for f in os.listdir(os.path.join(REFS, mod, folder)) if f.startswith("dwemer_ruin_blackreach_") and f[23:].split("_")[0] in ("left", "middle", "right")]
    else:
        pieces = [p for p in pieces.split(",") if p] or None
    return mega(mod, folder, start, pieces)


def make_cave(name, dry=False):
    set_, items, kw = CAVE_ROOMS[name]
    import copy
    srcs = [(port(src[0], src[1], parts_of(src, spec), set_), xz) for src, spec, xz in items]
    R = cave_wrap.wrap(srcs, cave_wrap.CAVES[set_], copy.copy(P.SETS[set_]["palette"]()), seed=sum(map(ord, name)), **kw)
    K.reach_lofts(R, label=name)
    K.auto_markers(R)
    Walk = K.room_check.Walk

    class CaveWalk(Walk):                    # the buildings were made for a player who jumps: walked as the game's Floor.walk does
        def __init__(s, *a, **k):
            k["jumps"] = True
            super().__init__(*a, **k)
    K.room_check.Walk = CaveWalk
    try:
        K.check(R, name, min_reach=0.5, max_open=0.5, show=("hops",))   # a tower's upper storeys are decoration; the cave's floor is open ground
    finally:
        K.room_check.Walk = Walk
    if not dry: R.write(P.SETS[set_]["folder"], name)
    return [name]


def make(name, dry=False):
    if name in CAVE_ROOMS: return make_cave(name, dry)
    src, spec, set_, relax = ROOMS[name]
    specs = [parts_of(src, spec)] + [one(v) for v in VARIANTS.get(name, [])]
    out = []
    for i, parts in enumerate(specs):
        R = port(src[0], src[1], parts, set_)
        P.doors(R)
        if "ground" in relax: ground_doors(R)
        if "lofts" in relax: K.reach_lofts(R, label=name)                   # floor its builders reached by a jump: a ladder up to it
        nm = name if i == 0 else f"{name}_{'bcdefgh'[i - 1]}"
        R.vault_lights()
        if "quiet" not in relax: K.auto_markers(R)
        Walk = K.room_check.Walk
        if "cave" in relax:                    # a natural cavern: walked as the game's Floor.walk does, a jump of one up allowed
            class CaveWalk(Walk):
                def __init__(s, *a, **k):
                    k["jumps"] = True
                    super().__init__(*a, **k)
            K.room_check.Walk = CaveWalk
        try:
            K.check(R, nm, show=relax + ("hops",), **({"min_reach": 0.45} if "secrets" in relax else {}))   # floor behind a closed puzzle door counts as unreached
        finally:
            K.room_check.Walk = Walk
        if not dry: R.write(P.SETS[set_]["folder"], nm)
        out.append(nm)
    return out


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("rooms", nargs="*")
    ap.add_argument("--dry", action="store_true")
    a = ap.parse_args()
    bad = []
    for n in a.rooms or list(ROOMS) + list(CAVE_ROOMS):
        try:
            make(n, a.dry)
        except SystemExit as e:
            print(str(e).splitlines()[0] if str(e) else e); print("  " + "\n  ".join(l for l in str(e).splitlines() if "FAILED" in l or "unreached" in l)); bad.append(n)
    print("FAILED:", bad)
