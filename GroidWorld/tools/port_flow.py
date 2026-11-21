"""Connectors, side rooms and miniboss arenas ported from Wesley's Roguelike Dungeons and Epic Dungeons into the delve sets (docs/delve/FLOW.md), with the owner's
permission. Run from GroidWorld/:

    python tools/port_flow.py [--fetch <refs dir>] [set ...]        build the rooms (--fetch first copies the source pieces into tools/refs/)

WRD builds a dungeon from 31-block tiles walked by placer blocks: `straight` (a 5-wide corridor, often with a chamber in its middle), `cornerleft/right`, `split`, `cross`,
`deadend`, `sideroom` pockets, `secret`, `locked` and `treasureroom`, and open-floored `miniboss` and `boss` boxes. Epic Dungeons joins long tunnels (`ovds_path`, 11x11x48),
shafts and `ovdp_hallway` (30x14x9) by jigsaw. A tile of WRD has no jigsaws: its doorways are found here, where its walls open onto a floor at the box's face. WRD's own
blocks (not in the pack) are first read as the plain block they look like, then go through the set's table in `port_reference`, one for one, like every other port. Spawners,
traps, placers and statues go; the hull block of its boss boxes becomes the set's mass. Every room must pass the walk check or it is left out, and says so.
"""
import json, os, re, shutil, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K
import port_reference as P
import room_edit
from delve_kit import Room

HERE = os.path.dirname(os.path.abspath(__file__))
REFS = P.REFS
MANIFEST = os.path.join(HERE, "port_flow_rooms.json")

X = "alexscaves:"
N = "netherexp:"


def _magnetic():
    """The Magnetic Caves: galena for the mass and the built faces, scrap metal where the source was timber or metal."""
    t = {}
    for s in ("stone", "cobblestone", "andesite", "tuff", "diorite", "granite", "calcite", "sand", "gravel", "dirt", "deepslate", "cobbled_deepslate", "mossy_cobblestone", "sandstone", "smooth_sandstone", "blackstone"): t[s] = X + "galena"
    for s in ("stone_bricks", "cracked_stone_bricks", "mossy_stone_bricks", "cut_sandstone", "deepslate_bricks", "polished_blackstone_bricks", "cracked_polished_blackstone_bricks", "nether_bricks", "deepslate_tiles", "cracked_deepslate_bricks", "polished_andesite", "polished_blackstone", "smooth_stone", "red_nether_bricks"): t[s] = X + "galena_bricks"
    t["chiseled_stone_bricks"] = X + "packed_galena"; t["chiseled_sandstone"] = X + "packed_galena"; t["bone_block"] = X + "packed_galena"; t["chiseled_polished_blackstone"] = X + "packed_galena"
    for s in ("stone_brick", "cobblestone", "mossy_cobblestone", "sandstone", "smooth_sandstone", "andesite", "deepslate_brick", "polished_blackstone_brick", "nether_brick", "stone", "smooth_stone", "cobbled_deepslate", "red_nether_brick", "polished_andesite", "polished_blackstone", "deepslate_tile", "mossy_stone_brick", "diorite"):
        t[s + "_stairs"] = X + "galena_stairs"; t[s + "_slab"] = X + "galena_slab"; t[s + "_wall"] = "iron_bars"
    for w in ("oak", "spruce", "dark_oak", "birch", "jungle"):
        t[w + "_planks"] = X + "scrap_metal_plate"; t[w + "_log"] = X + "scrap_metal"; t[w + "_stairs"] = X + "galena_stairs"; t[w + "_slab"] = X + "galena_slab"; t[w + "_fence"] = "iron_bars"; t[w + "_trapdoor"] = "air"
    t["glowstone"] = X + "energized_galena_neutral"; t["soul_lantern"] = "lantern"; t["packed_ice"] = X + "galena"; t["__mass"] = X + "galena"
    return _plants(t)


def _toxic():
    """The Toxic Caves' works: radrock for the mass, stone brick and cinder block for what was built, rusty scrap for timber, a rusty scaffold for posts."""
    t = {}
    for s in ("stone", "cobblestone", "andesite", "tuff", "diorite", "granite", "calcite", "sand", "gravel", "dirt", "deepslate", "cobbled_deepslate", "mossy_cobblestone", "sandstone", "smooth_sandstone", "blackstone"): t[s] = X + "radrock"
    for s in ("cut_sandstone", "deepslate_bricks", "polished_blackstone_bricks", "nether_bricks", "deepslate_tiles", "red_nether_bricks", "mossy_stone_bricks"): t[s] = "stone_bricks"
    for s in ("cracked_deepslate_bricks", "cracked_polished_blackstone_bricks"): t[s] = "cracked_stone_bricks"
    t["polished_andesite"] = X + "cinder_block"; t["polished_blackstone"] = X + "cinder_block"; t["chiseled_stone_bricks"] = X + "radrock_chiseled"; t["chiseled_sandstone"] = X + "radrock_chiseled"; t["bone_block"] = X + "radrock_chiseled"
    for s in ("cobblestone", "mossy_cobblestone", "sandstone", "smooth_sandstone", "andesite", "stone", "cobbled_deepslate", "diorite"):
        t[s + "_stairs"] = X + "radrock_stairs"; t[s + "_slab"] = X + "radrock_slab"; t[s + "_wall"] = X + "rusty_rebar"
    for s in ("deepslate_brick", "polished_blackstone_brick", "nether_brick", "red_nether_brick", "deepslate_tile", "mossy_stone_brick", "polished_andesite", "polished_blackstone"):
        t[s + "_stairs"] = "stone_brick_stairs"; t[s + "_slab"] = "stone_brick_slab"; t[s + "_wall"] = "stone_brick_wall"
    for w in ("oak", "spruce", "dark_oak", "birch", "jungle"):
        t[w + "_planks"] = X + "rusty_scrap_metal_plate"; t[w + "_log"] = X + "rusty_scrap_metal"; t[w + "_stairs"] = X + "radrock_stairs"; t[w + "_slab"] = X + "radrock_slab"; t[w + "_fence"] = "iron_bars"; t[w + "_trapdoor"] = "air"
    t["glowstone"] = X + "radrock_uranium_ore"; t["soul_lantern"] = "lantern"; t["packed_ice"] = X + "radrock"; t["__mass"] = X + "radrock"
    return _plants(t)


def _sanctum():
    """The Soul Sanctum: soul slate bricks for the faces, its tiles for what was smooth, the bare slate for the mass, bone fence for rails, soul light."""
    t = {}
    for s in ("stone", "cobblestone", "andesite", "tuff", "diorite", "granite", "calcite", "sand", "gravel", "dirt", "deepslate", "cobbled_deepslate", "mossy_cobblestone", "sandstone", "blackstone"): t[s] = N + "soul_slate"
    for s in ("stone_bricks", "cracked_stone_bricks", "mossy_stone_bricks", "cut_sandstone", "deepslate_bricks", "polished_blackstone_bricks", "cracked_polished_blackstone_bricks", "nether_bricks", "cracked_deepslate_bricks", "red_nether_bricks"): t[s] = N + "soul_slate_bricks"
    for s in ("polished_andesite", "polished_blackstone", "smooth_stone", "smooth_sandstone", "deepslate_tiles"): t[s] = N + "soul_slate_tiles"
    for s in ("chiseled_stone_bricks", "chiseled_sandstone", "bone_block", "chiseled_polished_blackstone"): t[s] = N + "chiseled_soul_slate_tiles"
    for s in ("stone_brick", "deepslate_brick", "polished_blackstone_brick", "nether_brick", "red_nether_brick", "mossy_stone_brick", "cobblestone", "mossy_cobblestone", "andesite", "stone", "cobbled_deepslate", "diorite", "sandstone"):
        t[s + "_stairs"] = N + "soul_slate_brick_stairs"; t[s + "_slab"] = N + "soul_slate_brick_slab"; t[s + "_wall"] = N + "soul_slate_brick_wall"
    for s in ("smooth_sandstone", "smooth_stone", "polished_andesite", "polished_blackstone", "deepslate_tile"):
        t[s + "_stairs"] = N + "soul_slate_tile_stairs"; t[s + "_slab"] = N + "soul_slate_tile_slab"; t[s + "_wall"] = N + "soul_slate_tile_wall"
    for w in ("oak", "spruce", "dark_oak", "birch", "jungle"):
        t[w + "_planks"] = N + "soul_slate_tiles"; t[w + "_log"] = N + "soul_slate_bricks"; t[w + "_stairs"] = N + "soul_slate_tile_stairs"; t[w + "_slab"] = N + "soul_slate_tile_slab"; t[w + "_fence"] = N + "bone_fence"; t[w + "_trapdoor"] = "air"
    t["glowstone"] = N + "soul_glass"; t["lantern"] = "soul_lantern"; t["iron_bars"] = N + "bone_fence"; t["packed_ice"] = N + "soul_slate"; t["__mass"] = N + "soul_slate"
    return _plants(t)


def _keep():
    """The Ancient Keep: deepslate bricks and tiles, sculk-lit, in the Keep's own reinforced stone at the mass."""
    t = {}
    for s in ("stone", "cobblestone", "andesite", "tuff", "diorite", "granite", "calcite", "sand", "gravel", "dirt", "mossy_cobblestone", "sandstone", "smooth_sandstone", "blackstone"): t[s] = "deepslate"
    for s in ("stone_bricks", "mossy_stone_bricks", "cut_sandstone", "polished_blackstone_bricks", "nether_bricks", "red_nether_bricks"): t[s] = "deepslate_bricks"
    for s in ("cracked_stone_bricks", "cracked_polished_blackstone_bricks"): t[s] = "cracked_deepslate_bricks"
    for s in ("polished_andesite", "polished_blackstone", "smooth_stone"): t[s] = "polished_deepslate"
    for s in ("chiseled_stone_bricks", "chiseled_sandstone", "bone_block", "chiseled_polished_blackstone"): t[s] = "chiseled_deepslate"
    for s in ("stone_brick", "polished_blackstone_brick", "nether_brick", "red_nether_brick", "mossy_stone_brick", "cobblestone", "mossy_cobblestone", "andesite", "stone", "diorite", "sandstone", "smooth_sandstone"):
        t[s + "_stairs"] = "deepslate_brick_stairs"; t[s + "_slab"] = "deepslate_brick_slab"; t[s + "_wall"] = "deepslate_brick_wall"
    for s in ("smooth_stone", "polished_andesite", "polished_blackstone"):
        t[s + "_stairs"] = "polished_deepslate_stairs"; t[s + "_slab"] = "polished_deepslate_slab"; t[s + "_wall"] = "polished_deepslate_wall"
    t["lantern"] = "soul_lantern"; t["glowstone"] = "sculk_catalyst"; t["packed_ice"] = "deepslate"; t["__mass"] = "deepslate"
    return _plants(t)


def _plants(t):
    for k in ("oak_leaves", "azalea_leaves", "flowering_azalea_leaves", "mangrove_leaves", "jungle_leaves", "dark_oak_leaves", "spruce_leaves", "vine", "grass", "short_grass", "fern", "tall_grass", "large_fern", "lilac", "rose_bush", "peony", "moss_carpet", "moss_block", "glow_lichen", "hanging_roots", "cave_vines", "cave_vines_plant"):
        t.setdefault(k, "air")
    t["moss_block"] = t.get("__mass", "stone"); t["grass_block"] = t.get("__mass", "stone")
    for k in ("prismarine", "dark_prismarine", "prismarine_bricks"): t[k] = t.get("__mass", "stone")   # Epic's green tunnels: off every set's palette
    for k, sh in (("prismarine", ""), ("dark_prismarine", ""), ("prismarine_brick", "")):
        for f in ("_stairs", "_slab"): t[k + f] = t.get("stone_brick" + f, "stone_brick" + f)
    return t


def _extra(name, fn, folder, palette, final):
    P.SETS[name] = dict(table=fn(), door=dict(final=final, pool=folder), folder=folder, palette=palette)


_extra("magnetic", _magnetic, "magnetic/delve", lambda: __import__("make_magnetic_rooms").MAG, X + "galena")
_extra("toxic", _toxic, "toxic/delve", lambda: __import__("make_toxic_rooms").TOX, X + "radrock")
_extra("sanctum", _sanctum, "sanctum/delve", lambda: __import__("make_sanctum_rooms").SAN, N + "soul_slate_tiles")
_extra("archaion", _keep, "archaion/delve", lambda: __import__("make_keep_rooms").KEEP, "polished_deepslate")
for _t in ("frozen", "tomb", "stone_labyrinth", "asterion", "copper"): _plants(P.SETS[_t]["table"])

STAIRS = dict(P.STAIR, magnetic=X + "galena_stairs", toxic=X + "radrock_stairs", sanctum=N + "soul_slate_tile_stairs", archaion="polished_deepslate_stairs")

# ---- WRD's own blocks, read as the plain block they look like: a pattern (first match wins) and what it is. None: gone. ------------------------------------
_RULES = [
    (r"spawner|placer|identifier|middle_ind|_active|deactiv|statue|controller|beacon|obelisk|symbol_|guardiansymbol|keyhole|hidden_diamond|hidden_lever|button|receiver|ejector|director|projector|coffin|bomb|mine$|petrified|pharo|pharao|skull_trigger|shifter|comunicator|cursed_demon|lectern|spear|load_bearing|poison|soul_laser|soulpile|ice_receiver|snapper|king|the_overseer|win_pillar|doompillar|wither_trap|moveable", None),
    (r"root|flower|vines?$|algae|scattered_bones|deepsandlayer|candle|wax|icicle|spikes|netheritespikes|bone_scaffold", None),
    (r"wind_machine|flamethrower|_trap|trap_|trapped|gravetrap|spiketrap|spiked|falling_rocks", "__mass"),
    (r"^big_torch|chandelier|^dim_lantern|lamp", "lantern"),
    (r"dim_soul_lantern", "soul_lantern"),
    (r"glowing_symbols", "glowstone"),
    (r"door$", None),
    (r"bars", "iron_bars"),
    (r"bookshelf", "bookshelf"),
    (r"super_ice", "packed_ice"), (r"icewater", "water"), (r"quicksand", "sand"), (r"(deep|anthill_)sand", "sand"),
    (r"golden_bricks|gold_cross|normal_cross|golden_piramid", "__mass"),
    (r"(gold|golden|stone|snowy_stone|icy_stone|ancient|jungle|maulstone|nether_brick|skull)_pillar|icy_smooth|carved_ancient|chiseled|bricks_face|fountain", "chiseled_stone_bricks"),
    (r"bone|block_of_skulls", "bone_block"),
    (r"(tomb_)?cut_?sandstone.*stairs|tomb_sandstone_stairs", "sandstone_stairs"),
    (r"(tomb_)?cut_?sandstone.*slab|tomb_sandstone_slab", "sandstone_slab"),
    (r"tomb_sandstone_bricks|tomb_cut_sandstone|hidden_cut_tomb", "cut_sandstone"),
    (r"cut_?sandstone|hidden_smooth_sandstone", "smooth_sandstone"),
    (r"sandystone|tomb_sandstone", "sandstone"),
    (r"(snowy_stone_bricks|andesite_brick|stone_brick|ancient_bricks|dark_bricks|mossy_dark_bricks|jungle_bricks|maulstone_bricks|blackstone_bricks)_(stairs|slab|wall)", lambda m: "stone_brick_" + m.group(2)),
    (r"smooth_stone_(stairs|slab)", lambda m: "stone_brick_stairs" if m.group(1) == "stairs" else "smooth_stone_slab"),
    (r"jungle_cobblestone_(stairs|slab|wall)", lambda m: "mossy_cobblestone_" + m.group(1)),
    (r"cracked|broken", "cracked_stone_bricks"),
    (r"smooth_snowy|smooth_dark|maulstone_til|temple", "polished_andesite"),
    (r"blackstone_path|polished_blackstone|activatable_polished", "polished_blackstone"),
    (r"(snowy|andesite|smooth_stone|ancient|dungeon_wall|hidden_dungeon|hidden_snow|maulstone_bricks|maulstone$|hidden_maulstone|hot_black|warped_black|gilded_black|blackstone_bricks|hidden_blackstone|dark_bricks|hidden_dark|cursed_brick|jungle_bricks|jungle_faces|nether_brick|hidden_netherbrick|mossy_dark)", "stone_bricks"),
    (r"andesite_\d", "andesite"),
    (r"cobble|hidden_stone|hidden_jungle|snowy", "cobblestone"),
]


def wrd_plain(base):
    """A WRD block as the plain block it looks like; (name or None)."""
    for pat, to in _RULES:
        m = re.search(pat, base)
        if m: return to(m) if callable(to) else to
    return "__mass"


UNKNOWN = set()


def remap(name, props, set_):
    table = P.SETS[set_]["table"]
    if name.startswith("wrd:"):
        base = name[4:]
        plain = wrd_plain(base)
        if plain is None: return None
        if plain == "__mass": plain = table.get("__mass", "stone")
        if plain == "lantern": props = {"hanging": props.get("hanging", "true") if "hanging" in props else "false", "waterlogged": "false"}
        return P.remap("minecraft:" + plain if ":" not in plain else plain, {k: v for k, v in props.items() if k in ("facing", "half", "shape", "type", "waterlogged", "axis", "hanging") and (plain.endswith(("_stairs", "_slab", "lantern")))}, table)
    return P.remap(name, props, table)


def load_room(mod, rel, set_):
    S = P.SETS[set_]
    T = room_edit.load(None, file=os.path.join(REFS, mod, rel + ".nbt"))
    R = Room(T.sx, T.sy, T.sz, 1)
    R.P = S["palette"]()
    jig = []
    for (x, y, z), (n, p) in T.b.items():
        if n.endswith("jigsaw"):
            face = p.get("orientation", "up_north").split("_")[0]
            if face in P.INWARD: jig.append(((x, y, z), face))
            continue
        r = remap(n, p, set_)
        if r is None:
            R.b[(x, y, z)] = ("minecraft:air", {})                                                 # known air (or a block taken out): inside the room, as opposed to the void round it
            continue
        R.b[(x, y, z)] = r
    wall = S["table"].get("__mass", "stone")                                                        # the shell: known air may not touch the void, or a block taken out shows the outside
    wall = wall if ":" in wall else "minecraft:" + wall
    for (x, y, z), (n, _) in list(R.b.items()):
        if not n.endswith(":air"): continue
        for a, b, c in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
            q = (x + a, y + b, z + c)
            if R.inside(*q) and q not in R.b: R.b[q] = (wall, {})
    R.source_doors = jig
    P.corbels(R)
    P.tidy(R)
    return R


FACES = ("north", "south", "west", "east")


def _cell(R, face, along, inset=0):
    return {"north": (along, inset), "south": (along, R.sz - 1 - inset), "west": (inset, along), "east": (R.sx - 1 - inset, along)}[face]


def find_doors(R):
    """Where a tile's walls open onto a floor at the box's face: (face, along, floor y) at the middle of each opening 3 to 9 wide."""
    out = []
    for face in FACES:
        span = R.sx if face in ("north", "south") else R.sz
        best = {}
        for fy in range(0, R.sy - 2):
            run = []
            for a in list(range(span)) + [-1]:
                ok = False
                if a >= 0:
                    x, z = _cell(R, face, a)
                    xi, zi = _cell(R, face, a, 2)
                    fx, fz = (1, 0) if face in ("north", "south") else (0, 1)
                    floored = P.solid(R, x, fy, z) or P.solid(R, x + fx, fy, z + fz) and P.solid(R, x - fx, fy, z - fz)   # WRD's placer block sat in the floor at a doorway's middle
                    ok = floored and all(R.is_air(x, fy + k, z) and R.is_air(xi, fy + k, zi) for k in (1, 2))
                if ok: run.append(a)
                elif run:
                    if 3 <= len(run) <= 9 and P.solid(R, *_side(R, face, run[0] - 1, fy + 1)) and P.solid(R, *_side(R, face, run[-1] + 1, fy + 1)):
                        mid = run[len(run) // 2]
                        best.setdefault(mid, fy)
                    run = []
        for mid, fy in best.items(): out.append((face, mid, fy))
    return out


def _side(R, face, a, y):
    x, z = _cell(R, face, a)
    return (x, y, z)


def tile_doors(R, make_two=False):
    doors = find_doors(R)
    S = R.P.door
    for face, along, fy in doors:
        x, z = _cell(R, face, along)
        R.doorway(x, fy, z, face, S["final"], S["pool"])
        R.doors.append((face, along, fy))
    if make_two and len(doors) == 1:                                                                # a boss box has one way in: the far wall gets a way on
        face, along, fy = doors[0]
        opp = {"north": "south", "south": "north", "west": "east", "east": "west"}[face]
        P.door(R, opp, along, fy)
    return len(R.doors)


def glow(R, level=15, step=5):
    """A ported room's own light came from blocks of its mod's that are gone: invisible light in its air instead, three over the floor on a grid, so nothing is added to look at
    or trip over and the room's own lanterns still read as its lights."""
    for (x, y, z) in R.walk()[1]:
        if x % step == 0 and z % step == 0 and R.is_air(x, y + 3, z) and R.inside(x, y + 3, z): R.set(x, y + 3, z, "light", level=level)


def door_cells(R):
    return [q for q, (n, _) in R.b.items() if n.endswith("jigsaw")]


def walk_from(R, d):
    """Every cell a player walks to from doorway {d} of {R}, with no hop up a full block."""
    import room_check
    g = {p: n for p, (n, _) in R.b.items() if n.split(":")[-1] not in room_check.AIR}
    w = room_check.Walk((R.sx, R.sy, R.sz), g, {p: pr for p, (_, pr) in R.b.items()}, jumps=False)
    face = R.b[d][1]["orientation"].split("_")[0]
    dx, dz = P.INWARD.get(face, (0, 0))
    return w.reach([(d[0] + dx * k, d[1] + 1, d[2] + dz * k) for k in (0, 1, 2)])


def meets(seen, d):
    return any((d[0] + a, d[1] + 1, d[2] + b) in seen for a in (-1, 0, 1) for b in (-1, 0, 1))


def two_way(R):
    """Doorways a player can walk between both ways, the largest such set; every other doorway is walled up (the source joined it by a drop or a jump). Returns how many stay."""
    doors = door_cells(R)
    if not doors: return 0
    reach = {d: walk_from(R, d) for d in doors}
    best = []
    for d in doors:
        group = [e for e in doors if meets(reach[d], e) and meets(reach[e], d)]
        if len(group) > len(best): best = group
    wall = R.P.door["final"]
    for d in doors:
        if d in best: continue
        face = R.b[d][1]["orientation"].split("_")[0]
        side = (1, 0) if face in ("north", "south") else (0, 1)
        R.nbt.pop(d, None)
        R.b[d] = (wall if ":" in wall else "minecraft:" + wall, {})
        for s_ in range(-2, 3):
            for up in range(1, 5):
                q = (d[0] + side[0] * s_, d[1] + up, d[2] + side[1] * s_)
                if R.inside(*q) and R.is_air(*q): R.set(*q, wall)
    R.doors = [x for x in R.doors if any(_door_is(x, e, R) for e in best)]
    return len(best)


def _door_is(door, cell, R):
    face, along, fy = door
    x, z = _cell(R, face, along)
    return (x, fy, z) == cell


def ok_room(R, name, chk):
    """The walk check, without its printing on failure: (passed, why)."""
    import contextlib, io
    buf = io.StringIO()
    try:
        with contextlib.redirect_stdout(buf):
            K.check(R, name, **chk)
    except SystemExit as e:
        return False, str(e).split("FAILED:")[-1].strip()[:150]
    return True, ""


# ---- what is ported where: WRD families by set, nearest in look or in layout ------------------------------------------------------------------------------
WRD_FAMILIES = {
    "frozen": ["frosthold", "tombofice", "glacier"],
    "tomb": ["tomb", "crypt", "cursedsepulchres"],
    "stone_labyrinth": ["labyrinth", "maze", "ruins"],
    "magnetic": ["mines", "theforge"],
    "toxic": ["prison", "illagerarchives", "mines"],
    "sanctum": ["necropolis", "catacombs", "cursedsepulchres"],
    "copper": ["theforge", "magmachambers"],
    "archaion": ["crypt", "prison"],
    "asterion": ["catacombs", "maze"],
}
WRD_PIECES = [("straight", (1, 2, 3, 4)), ("cornerleft", (1, 2)), ("cornerright", (1, 2)), ("split", (1, 2)), ("cross", (1, 2)),
              ("sideroom", (1, 2, 3)), ("secret", (1,)), ("locked", (1,)), ("treasureroom", (1,)), ("puzzle", (1,)), ("endroom", (1, 2, 3)),
              ("miniboss", (1,)), ("minigames", (1,)), ("boss_active", (0,))]
# Epic's shafts (ovds_path_10, 11) are climbed by jumping: not ported.
EPIC_PIECES = [("ovds/ovds_path_1", "tunnel_a"), ("ovds/ovds_path_2", "tunnel_b"), ("ovds/ovds_path_3", "tunnel_c"), ("ovds/ovds_path_12", "ramp_a"), ("ovdp/ovdp_hallway_l_1", "gallery_a"), ("ovdp/ovdp_hallway_l_2", "gallery_b"), ("ovdp/ovdp_hall_1", "great_hall_a"), ("ovdp/ovdp_hall_2", "great_hall_b"),
               ("ovds/ovds_room_1", "chamber_a"), ("ovds/ovds_room_3", "chamber_b"), ("ovds/ovds_room_4", "long_room_a")]


def fetch(refs):
    """Copies the source pieces named above from extracted jars ({refs}/wrd, {refs}/epicd) into tools/refs."""
    os.makedirs(os.path.join(REFS, "wrd"), exist_ok=True)
    fams = {f for l in WRD_FAMILIES.values() for f in l}
    for fam in fams:
        for piece, nums in WRD_PIECES:
            for n in nums:
                nm = f"{fam}_south_{piece}" + (f"_{n}" if n else "") + ".nbt"
                src = os.path.join(refs, "wrd/data/wrd/structures", nm)
                if os.path.exists(src): shutil.copy(src, os.path.join(REFS, "wrd", nm))
    for rel, _ in EPIC_PIECES:
        os.makedirs(os.path.join(REFS, "epicd", os.path.dirname(rel)), exist_ok=True)
        src = os.path.join(refs, "epicd/data/overhauledstructures/structures", rel + ".nbt")
        if os.path.exists(src): shutil.copy(src, os.path.join(REFS, "epicd", rel + ".nbt"))


EPIC_ONLY = "--epic" in sys.argv                                                                    # only Epic's pieces, the rest of the list kept


def build_set(set_):
    folder = P.SETS[set_]["folder"]
    made, skipped = [], []
    stair = STAIRS[set_]
    for fam in ([] if EPIC_ONLY else WRD_FAMILIES[set_]):
        for piece, nums in WRD_PIECES:
            for n in nums:
                rel = f"{fam}_south_{piece}" + (f"_{n}" if n else "")
                if not os.path.exists(os.path.join(REFS, "wrd", rel + ".nbt")): continue
                name = f"wrd_{fam}_{piece}" + (f"_{n}" if n else "")
                big = piece in ("miniboss", "minigames", "boss_active", "endroom", "locked", "secret", "treasureroom")
                R = load_room("wrd", rel, set_)
                doors = tile_doors(R)
                if doors == 0:
                    skipped.append((name, "no doorway found")); continue
                import level_doors as LD
                LD.apply(R, LD.move_plan(R))
                P.auto_steps(R, stair)
                left = two_way(R)
                need = 1 if piece in ("sideroom", "secret", "locked", "treasureroom", "puzzle", "endroom", "miniboss", "minigames", "boss_active") else 2
                if left < need:
                    skipped.append((name, f"only {left} doorways join on foot")); continue
                K.auto_markers(R)
                ok, why = ok_room(R, name, dict(min_reach=0.25 if big else 0.6, max_open=1.0, show=("flat", "quiet")))
                if not ok:
                    skipped.append((name, why)); continue
                LD.palette(R, set_)
                glow(R)
                R.write(folder, name)
                made.append(dict(id=name, template=f"groidcinematics:{folder}/{name}", piece=piece, source=f"wrd/{rel}"))
    for rel, nm in EPIC_PIECES:
        if not os.path.exists(os.path.join(REFS, "epicd", rel + ".nbt")): continue
        name = "epic_" + nm
        R = load_room("epicd", rel, set_)
        P.doors(R)
        if not R.doors: tile_doors(R)                                                              # jigsaws hung off the faces: where its walls open instead
        if not R.doors:
            skipped.append((name, "no doorway on a face")); continue
        import level_doors as LD
        LD.apply(R, LD.move_plan(R))
        P.auto_steps(R, stair)
        left = two_way(R)
        if left < 2:
            skipped.append((name, f"only {left} doorways join on foot")); continue
        K.auto_markers(R)
        ok, why = ok_room(R, name, dict(min_reach=0.5, max_open=1.0, show=("flat", "quiet")))
        if not ok:
            skipped.append((name, why)); continue
        LD.palette(R, set_)
        glow(R)
        R.write(folder, name)
        made.append(dict(id=name, template=f"groidcinematics:{folder}/{name}", piece=nm, source=f"epicd/{rel}"))
    print(f"{set_}: {len(made)} rooms, {len(skipped)} left out")
    for n, w in skipped: print(f"   out: {n}: {w}")
    return made


def main():
    args = [a for a in sys.argv[1:] if a != "--epic"]
    if "--fetch" in args:
        i = args.index("--fetch")
        fetch(args[i + 1])
        del args[i:i + 2]
    sets = args or list(WRD_FAMILIES)
    man = json.load(open(MANIFEST)) if os.path.exists(MANIFEST) else {}
    for s in sets:
        old = {r["id"]: r for r in man.get(s, [])}
        man[s] = build_set(s) + ([r for r in man.get(s, []) if not r["id"].startswith("epic_")] if EPIC_ONLY else [])
        keep = {r["id"] for r in man[s]}
        for i, r in old.items():                                                                     # a room that no longer passes is gone from the jar too
            if i not in keep:
                f = os.path.join(K.STRUCTURES, r["template"].split(":")[1] + ".nbt")
                if os.path.exists(f): os.remove(f)
    with open(MANIFEST, "w", encoding="utf-8", newline="\n") as f: json.dump(man, f, indent=1); f.write("\n")


if __name__ == "__main__":
    main()
