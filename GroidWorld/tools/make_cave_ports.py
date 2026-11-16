"""Huge rooms for every delve set: whole structures of the reference mods in the Test modpack, each kept block for block on the floor of a great cave
(tools/cave_wrap.py), so every set has two or three rooms of Raldbthar's size (docs/delve/FLOW.md, "Grand rooms"). Run from GroidWorld/:

    python tools/make_cave_ports.py [room ...] [--dry]

The sources (tools/refs/<mod>/, copied from the jars; credits in docs/THIRD_PARTY.md) are not in the Groid Pack, so their own blocks become the nearest
vanilla or pack block (FOREIGN; the rest of a source is vanilla, Cataclysm and Alex's Caves, which the pack has). A set with a port table
(port_reference.SETS) then has the source's vanilla blocks in its own stone, as every reference port of that set; the others keep them as built.
Spawners, structure blocks, loot and the sources' own traps go (the delve spawns and pays).
"""
import argparse, copy, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K
import port_reference as P
import room_edit
import cave_wrap
from delve_kit import Room

REFS = P.REFS
KEEP_NS = ("minecraft", "cataclysm", "alexscaves", "supplementaries", "farmersdelight", "netherexp", "graveyard", "groidcinematics")

# The sources' own blocks (mods not in the pack): their nearest vanilla block. None: air (their game, or a prop with no like).
CF, EI, AN, MBO, TO = "callfromthedepth_:", "ember_and_icicle:", "antarchy:", "morebosses:", "traveloptics:"
FOREIGN = {
    CF + "marble_bricks": "quartz_bricks", CF + "marble_block": "calcite", CF + "immemorialmarbleblock": "smooth_quartz", CF + "carved_marble_block": "chiseled_quartz_block",
    CF + "marble_stairs": "quartz_stairs", CF + "souldepthstonebricks": "deepslate_bricks", CF + "chiseleddepthstonebricks": "chiseled_deepslate",
    CF + "depthsstonestairs": "deepslate_brick_stairs", CF + "depthsstonetiles": "deepslate_tiles", CF + "chiseleddepthstonetiles": "chiseled_deepslate",
    CF + "silentleaves": "azalea_leaves", CF + "silent_tree": "mangrove_log", CF + "soultree": "mangrove_log", CF + "deepgrass": "moss_block",
    CF + "depthsforestgrass": "moss_block", CF + "lushsilentvines": "cave_vines_plant", CF + "lostsoulssand": "soul_sand", CF + "bluecrystall": "cyan_stained_glass",
    CF + "deep_energylight_stone": "sea_lantern", CF + "depthcone": "pointed_dripstone", CF + "bonespiralcolumn": "bone_block", CF + "deepflower": "spore_blossom",
    CF + "silenttreetrapdoor": "mangrove_trapdoor", CF + "silenttreefence": "mangrove_fence", CF + "bonedsculkstone": "sculk", CF + "darkstone": "blackstone",
    CF + "corruptedstone": "cobbled_deepslate", CF + "stone_of_sacrificial": "chiseled_polished_blackstone", CF + "deepgrib": None,
    EI + "mournite_block": "packed_ice", EI + "mournite_tile": "blue_ice", EI + "cryo_water": "water", EI + "iron_grid_block": "iron_bars",
    EI + "cryo_ice_block": "blue_ice", EI + "cryo_pipeline": "chain", EI + "crate_ic": "barrel", EI + "mournite_cryo_lamp": "sea_lantern",
    EI + "ancient_ice_core_block": "blue_ice", EI + "cryo_crystal_cluster_block": "amethyst_cluster", EI + "ancient_ice_rune_1": "chiseled_deepslate",
    EI + "ancient_ice_rune_2": "chiseled_deepslate", EI + "ancient_ice_rune_3": "chiseled_deepslate", EI + "ancient_ice_rune_4": "chiseled_deepslate",
    EI + "ancient_ice_rune_5": "chiseled_deepslate", EI + "cryoicicletip": "packed_ice", EI + "cryoiciclefrust": "packed_ice", EI + "cryoiciclemid": "packed_ice",
    EI + "cryoiciclebase": "packed_ice", EI + "cryoiciclemergetip": "packed_ice",
    AN + "polished_shellstone": "smooth_sandstone", AN + "shellstone": "sandstone", AN + "shellstone_bricks": "cut_sandstone", AN + "cracked_shellstone_bricks": "cut_sandstone",
    AN + "mossy_shellstone_bricks": "cut_sandstone", AN + "chiseled_shellstone": "chiseled_sandstone", AN + "shellstone_slab": "sandstone_slab",
    AN + "shellstone_brick_slab": "cut_sandstone_slab", AN + "shellstone_brick_wall": "sandstone_wall", AN + "polished_shellstone_stairs": "smooth_sandstone_stairs",
    AN + "ouranwood_leaves": "flowering_azalea_leaves", AN + "mossy_ouranwood_wood": "spruce_wood", AN + "cut_titanium": "iron_block", AN + "roseate_froglight": "glowstone",
    AN + "remembrance_torch": "soul_torch", AN + "remembrance_wall_torch": "soul_wall_torch", AN + "deepslate_titanium_ore": "deepslate_iron_ore",
    AN + "deepslate_uranium_ore": "deepslate_emerald_ore", AN + "raw_titanium_block": "raw_iron_block", AN + "raw_uranium_block": "raw_gold_block",
    AN + "orange_milkweed": "orange_tulip", AN + "pink_milkweed": "pink_tulip",
    MBO + "indestructible_block": "__mass", MBO + "copper_grates": "iron_bars", MBO + "copper_lava": "lava", MBO + "raw_magma_block": "magma_block",
    MBO + "copper_fall": "waxed_cut_copper", MBO + "copper_pressure_plate": "heavy_weighted_pressure_plate",
    TO + "runed_purpur_block": "purpur_pillar", TO + "obsidian_bookshelf": "bookshelf", TO + "duskwood_bookshelf": "bookshelf", TO + "flicker_redstone_lamp": "redstone_lamp",
    "irons_spellbooks:brazier": "campfire", "irons_spellbooks:deepslate_mithril_ore": "deepslate_diamond_ore", "irons_spellbooks:book_stack": None,
    "sizeable_foliage:big_bush": "azalea", "sizeable_foliage:big_bush_part": "azalea_leaves", "sizeable_foliage:torchflower_bush": "torchflower",
    "amendments:ceiling_banner_black": None,
}


def block(n, p, table):
    """One source block in the set's: the sources' own via FOREIGN, then port_reference.remap. None: air."""
    ns = n.split(":")[0] if ":" in n else "minecraft"
    if ns not in KEEP_NS:
        if n not in FOREIGN: return None                                     # a mod's prop or its game (spawners, traps, notes): not ported
        t = FOREIGN[n]
        if t is None: return None
        if t == "__mass": t = table.get("__mass", "stone")
        keep = t.endswith(("_stairs", "_slab", "_wall", "_trapdoor", "_fence", "_log", "_wood", "torch", "pointed_dripstone", "lightning_rod", "amethyst_cluster"))
        n, p = "minecraft:" + t, (dict(p) if keep else {})
        if t.endswith("_log") or t.endswith("_wood"): p = {k: v for k, v in p.items() if k == "axis"}
    return P.remap(n, p, table)


# a source's concrete in the colours that mark spawn spots (delve_kit markers) would be read as spawns and taken out: a block that looks like it
NOT_MARKER = {"white_concrete": "calcite", "light_gray_concrete": "smooth_stone", "gray_concrete": "polished_andesite", "black_concrete": "polished_blackstone",
              "yellow_concrete": "yellow_terracotta", "cyan_concrete": "cyan_terracotta"}


def load(rel, set_):
    """tools/refs/{rel}.nbt as a Room in {set_}'s blocks (its jigsaws taken out: the cave gives the doorways)."""
    table = P.SETS[set_]["table"] if set_ in P.SETS else {}
    T = room_edit.load(None, file=os.path.join(REFS, rel + ".nbt"))
    R = Room(T.sx, T.sy, T.sz, 1)
    for q, (n, p) in T.b.items():
        if n.endswith(("jigsaw", "structure_block", "structure_void")): continue
        r = block(n, p, table)
        if r is None: continue
        if r[0].split(":")[-1] in NOT_MARKER: r = ("minecraft:" + NOT_MARKER[r[0].split(":")[-1]], {})
        R.b[q] = r
        if q in T.nbt and not any(k in n for k in ("chest", "barrel", "shulker", "hopper", "dispenser", "dropper", "spawner")): R.nbt[q] = T.nbt[q]
    P.tidy(R)
    return R


def _pal(mod, name):
    return lambda: getattr(__import__(mod), name)


# Per set: its palette (door frames, lamps), folder, and its cave (rock, ground, ceiling light: None keeps the palette's lamp).
SETS = {
    "archaion": dict(pal=_pal("make_keep_rooms", "KEEP"), folder="archaion/ancient_keep",
                     cave=dict(rock=[("deepslate", 5), ("cobbled_deepslate", 2), ("tuff", 2), ("deepslate_tiles", 1)], ground=[("cobbled_deepslate", 3), ("gravel", 2), ("coarse_dirt", 1), ("tuff", 1)], lamp=None, drip=True)),
    "asterion": dict(pal=_pal("make_asterion_rooms", "AST"), folder="asterion/delve",
                     cave=dict(rock=[("stone", 4), ("andesite", 2)], ground=[("coarse_dirt", 3), ("gravel", 2), ("packed_mud", 1), ("rooted_dirt", 1)], lamp=None, drip=True)),
    "toxic": dict(pal=_pal("make_toxic_rooms", "TOX"), folder="toxic/delve",
                  cave=dict(rock=[("alexscaves:radrock", 6), ("cobbled_deepslate", 1), ("tuff", 1)], ground=[("alexscaves:radrock", 4), ("gravel", 2), ("moss_block", 1)], lamp=None, drip=False)),
    "copper": dict(pal=_pal("make_copper_rooms", "CU"), folder="copper/delve",
                   cave=dict(rock=[("tuff", 5), ("deepslate", 3)], ground=[("tuff", 3), ("gravel", 2), ("coarse_dirt", 1)], lamp=None, drip=True)),
    "frozen": dict(pal=_pal("make_frozen_rooms", "FRZ"), folder="frozen/delve",
                   cave=dict(rock=[("packed_ice", 4), ("blue_ice", 1)], ground=[("snow_block", 4), ("packed_ice", 2)], lamp=None, drip=False)),
    "tomb": dict(pal=_pal("make_tomb_rooms", "TOMB"), folder="tomb/delve",
                 cave=dict(rock=[("sandstone", 5), ("smooth_sandstone", 2)], ground=[("sand", 4), ("sandstone", 2), ("gravel", 1)], lamp=None, drip=False)),
    "stone_labyrinth": dict(pal=_pal("make_stone_labyrinth_rooms", "SL"), folder="stone_labyrinth/delve",
                            cave=dict(rock=[("stone", 5), ("andesite", 2)], ground=[("gravel", 2), ("cobblestone", 2), ("moss_block", 1), ("coarse_dirt", 2)], lamp=None, drip=True)),
    "magnetic": dict(pal=_pal("make_magnetic_rooms", "MAG"), folder="magnetic/delve",
                     cave=dict(rock=[("alexscaves:galena", 5), ("deepslate", 2), ("tuff", 1)], ground=[("alexscaves:galena", 3), ("gravel", 2), ("cobbled_deepslate", 1)], lamp=None, drip=False)),
    "sanctum": dict(pal=_pal("make_sanctum_rooms", "SAN"), folder="sanctum/delve",
                    cave=dict(rock=[("blackstone", 4), ("basalt", 2), ("netherexp:soul_slate", 2)], ground=[("soul_soil", 4), ("soul_sand", 1), ("blackstone", 2)], lamp=None, drip=False)),
}

# name: (set, [(ref, (x, z))], wrap keywords). The ones commented out did not belong to their set: make_grand_caverns.py replaced them
# (the audit, docs/delve/GRAND_ROOMS.md).
ROOMS = {
    "prison_cavern": ("archaion", [("cftd/ancient_prison", (0, 0))], dict(enclose=True)),
    # "fallen_castle": ("archaion", [("antarchy/fallen_kingdom_castle1", (0, 0))], dict(pad=10, head=6)),   # replaced 2026-11-11 (docs/delve/GRAND_ROOMS.md)
    "toreterror_arena": ("asterion", [("antarchy/toreterror_arena", (0, 0))], dict(enclose=True)),
    "basilisk_lair": ("asterion", [("antarchy/basilisk_lair", (0, 0))], dict(enclose=True)),
    # "ancient_lab": ("toxic", [("travel/ancient_lab_main", (0, 0))], dict(pad=8, head=6)),   # replaced 2026-11-11 (docs/delve/GRAND_ROOMS.md)
    # "radiation_lab": ("toxic", [("travel/lab_radiation_room", (0, 0))], dict(pad=10, head=8)),   # replaced 2026-11-11 (docs/delve/GRAND_ROOMS.md)
    "copper_workshop": ("copper", [("morebosses/workshop6", (0, 0))], dict(enclose=True)),
    # "thunder_court": ("copper", [("thunder/thunder_court", (0, 0))], dict(pad=10, head=8)),   # replaced 2026-11-11 (docs/delve/GRAND_ROOMS.md)
    # not built: 28% of its floor is reachable on foot (its tower storeys and cellars are cut off from the cave); frost_pits and glacier_halls instead
    # "ice_sentinel_hold": ("frozen", [("eai/icesentineldungeon", (0, 0))], dict(pad=8, head=5)),
    "frost_pits": ("frozen", [("de/ice_pit__var3", (0, 0)), ("epic/ice_room20", (52, 0)), ("epic/medium_ice_room7", (10, 54)), ("epic/medium_ice_room8", (48, 56))], dict(pad=10, head=8, outcrops=6)),
    "glacier_halls": ("frozen", [("epic/ice_room10", (0, 0)), ("epic/ice_room6", (60, 4)), ("epic/ice_room17", (28, 62))], dict(pad=10, head=6)),
    # "catacomb_maze": ("tomb", [("cftd/catacombs1", (0, 0))], dict(pad=8, head=10)),   # replaced 2026-11-11 (docs/delve/GRAND_ROOMS.md)
    # "sunken_library": ("tomb", [("cftd/ancient_library", (0, 0))], dict(pad=10, head=10)),   # replaced 2026-11-11 (docs/delve/GRAND_ROOMS.md)
    "ruined_prison": ("stone_labyrinth", [("antarchy/ruined_prison", (0, 0))], dict(enclose=True)),
    # "tower_ruins": ("stone_labyrinth", [("cftd/ancient_tower_ruins", (0, 0))], dict(pad=10, head=8, outcrops=16)),   # replaced 2026-11-11 (docs/delve/GRAND_ROOMS.md)
    # "artificer_works": ("magnetic", [("la/artificers_workshop_main_0", (0, 0))], dict(pad=8, head=6)),   # replaced 2026-11-11 (docs/delve/GRAND_ROOMS.md)
    # "marble_forge": ("magnetic", [("cftd/marble_forge", (0, 0))], dict(pad=10, head=6)),   # replaced 2026-11-11 (docs/delve/GRAND_ROOMS.md)
    # "void_cathedral": ("sanctum", [("travel/void_cathedral", (0, 0))], dict(pad=10, head=6)),   # replaced 2026-11-11 (docs/delve/GRAND_ROOMS.md)
    # not built: 39% of its floor is reachable on foot
    # "sacrificial_bastion": ("sanctum", [("cftd/ancient_sacrificial_bastion", (0, 0))], dict(pad=8, head=6)),
    # "darkest_altar": ("sanctum", [("cftd/deep_darkest_altar", (0, 0))], dict(pad=8, head=6, outcrops=26)),   # replaced 2026-11-11 (docs/delve/GRAND_ROOMS.md)
}


def make(name, dry=False):
    set_, items, kw = ROOMS[name]
    S = SETS[set_]
    pal = copy.copy(S["pal"]())
    cave = dict(S["cave"])
    if cave["lamp"] is None: cave["lamp"] = pal.lamp if isinstance(pal.lamp, str) else pal.lamp[0][0]
    kw = dict(kw)
    how = cave_wrap.enclose if kw.pop("enclose", False) else cave_wrap.wrap      # enclose: an interior port IS its room, entered straight in (2026-11-16)
    R = how([(load(rel, set_), xz) for rel, xz in items], cave, pal, seed=sum(map(ord, name)), **kw)
    K.reach_lofts(R, label=name)
    K.auto_markers(R)
    Walk = K.room_check.Walk

    class CaveWalk(Walk):                     # the sources were built for a player who jumps: walked as the game's Floor.walk does
        def __init__(s, *a, **k):
            k["jumps"] = True
            super().__init__(*a, **k)
    K.room_check.Walk = CaveWalk
    try:
        K.check(R, name, min_reach=0.5, max_open=0.5, show=("hops",))           # the cave's floor round the building is open ground, a workshop's hall too
    finally:
        K.room_check.Walk = Walk
    if not dry: R.write(S["folder"], name)
    return name


THEMES = "src/main/resources/data/groidcinematics/memory/delve/themes.json"


def wire():
    """Every cave room written (these and make_mebahel_rooms.CAVE_ROOMS) entered in its set, once a floor. Then run room_meta.py, wire_flow.py,
    room_meta.py: wire_flow gives each its kinds from what it holds, and a room of Raldbthar's footprint is a grand room (Flow.GRAND_AREA)."""
    import json
    import make_mebahel_rooms as MM
    want = [(n, s_, SETS[s_]["folder"]) for n, (s_, _, _) in ROOMS.items()]
    want += [(n, s_, MM.P.SETS[s_]["folder"]) for n, (s_, _, _) in MM.CAVE_ROOMS.items()]
    data = json.load(open(THEMES, encoding="utf-8"))
    by = {t["id"]: t for t in data["themes"]}
    for n, s_, folder in want:
        if not os.path.exists(f"src/main/resources/data/groidcinematics/structures/{folder}/{n}.nbt"): continue
        t = by[s_]
        if any(r["id"] == n for r in t["rooms"]): continue
        t["rooms"].append(dict(id=n, template=f"groidcinematics:{folder}/{n}", weight=6, max=1, kinds=["combat", "elite", "ambush", "hall", "explore"]))
        print("wired", s_, n)
    with open(THEMES, "w", encoding="utf-8", newline="\n") as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write("\n")


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("rooms", nargs="*")
    ap.add_argument("--dry", action="store_true")
    ap.add_argument("--wire", action="store_true")
    a = ap.parse_args()
    if a.wire:
        wire()
        sys.exit(0)
    bad = []
    for n in a.rooms or ROOMS:
        try:
            make(n, a.dry)
        except SystemExit as e:
            print(str(e).splitlines()[0]); print("  " + "\n  ".join(l for l in str(e).splitlines() if "FAILED" in l or "unreached" in l)); bad.append(n)
        except Exception as e:
            import traceback; traceback.print_exc(); bad.append(n)
    print("FAILED:", bad)
