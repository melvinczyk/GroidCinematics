"""Reference rooms ported into the delve sets: whole rooms and sections of the reference dungeon mods (When Dungeons Arise, Dungeons Enhanced,
Epic Structures, dungeons2, Lost Architects; used with permission, private mod), re-built in a set's own blocks.

    python tools/port_reference.py [room ...] [--dry]        (from GroidWorld/)

The source pieces are copied into tools/refs/<mod>/ (tools/refs/README.md says where each came from). What a port does:

- **One block for one block.** Each source block becomes exactly one block of the set (`remap`): the source's own pattern of variation is
  kept, nothing random is added. A family keeps its shape (stairs stay stairs, with their facing and half; slabs, walls, the same).
- **Doorways where the source joined its pieces.** A jigsaw on a face of the room becomes a delve doorway on that face, its floor the block
  under the source's (a jigsaw at foot height), the jigsaw's own cell (a jigsaw in the floor), or the floor below (a jigsaw hung in the
  middle of the opening, as the Trials do); a 3 wide, 3 high way is cut through behind it. Jigsaws that hung decoration or spawners are taken out.
- **Nothing of the source's game.** Spawners, structure blocks, Structure Gel's placement blocks and structure voids become air; chests and
  barrels keep their block and lose their loot (the delve gives its own).
- Then the room is cut to what the set needs (`ops`: crop to a section, open or seal a face, stairs, ladders) and must pass the walk check
  (delve_kit.check) like every hand-built room.
"""
import argparse, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K
import room_edit
from delve_kit import Room

HERE = os.path.dirname(os.path.abspath(__file__))
REFS = os.path.join(HERE, "refs")
INWARD = {"north": (0, 1), "south": (0, -1), "west": (1, 0), "east": (-1, 0)}
DROP = ("spawner", "structure_block", "structure_void", "_gel", "gel_", "barrier", "light", "command_block", "trial_", "vault")
SHAPES = ("_stairs", "_slab", "_wall")


def family(table, src, dst, src_base=None, dst_base=None):
    """src -> dst, and src's stairs, slab and wall -> dst's ({src_base}/{dst_base} name the shaped forms: stone_bricks -> stone_brick_)."""
    table[src] = dst
    sb = src_base or (src[:-1] if src.endswith("bricks") or src.endswith("tiles") else src)
    db = dst_base or (dst[:-1] if dst.endswith("bricks") or dst.endswith("tiles") else dst)
    for s in SHAPES: table[sb + s] = db + s


# ---- the sets' blocks ------------------------------------------------------------------------------------------------------------
E = "eeeabsmobs:"
A = "groidcinematics:asterion_"


def _copper():
    """The Copper Works: a tuff mass, deepslate brick and tile for the built faces, polished deepslate for trim and steps, copper for the
    floors and bands (fresh to oxidised by what the source had there), iron grate for the catwalks, lava where the source had it."""
    t = {}
    for s in ("obsidian", "crying_obsidian", "blackstone", "gilded_blackstone", "basalt", "smooth_basalt", "polished_basalt", "stone", "cobblestone",
              "andesite", "netherrack", "magma_block", "end_stone", "sandstone", "cobbled_deepslate", "deepslate"): t[s] = "tuff"
    family(t, "stone_bricks", "deepslate_bricks", "stone_brick", "deepslate_brick")
    family(t, "mossy_stone_bricks", "deepslate_bricks", "mossy_stone_brick", "deepslate_brick")
    t["cracked_stone_bricks"] = "cracked_deepslate_bricks"; t["chiseled_stone_bricks"] = "chiseled_deepslate"
    family(t, "polished_andesite", "polished_deepslate"); family(t, "andesite_x", "polished_deepslate", "andesite", "polished_deepslate")
    t["andesite"] = "tuff"; family(t, "smooth_stone", "polished_deepslate", "smooth_stone", "polished_deepslate")
    family(t, "cobblestone_x", "cobbled_deepslate", "cobblestone", "cobbled_deepslate"); t["cobblestone"] = "tuff"
    family(t, "stone_x", "polished_deepslate", "stone", "polished_deepslate"); t["stone"] = "tuff"
    family(t, "nether_bricks", "deepslate_tiles", "nether_brick", "deepslate_tile"); t["nether_brick_fence"] = "iron_bars"
    family(t, "red_nether_bricks", "deepslate_tiles", "red_nether_brick", "deepslate_tile"); t["chiseled_nether_bricks"] = "chiseled_deepslate"
    t["cracked_nether_bricks"] = "cracked_deepslate_tiles"
    family(t, "polished_blackstone_bricks", "deepslate_tiles", "polished_blackstone_brick", "deepslate_tile")
    family(t, "polished_blackstone", "polished_deepslate"); t["chiseled_polished_blackstone"] = "chiseled_deepslate"
    t["cracked_polished_blackstone_bricks"] = "cracked_deepslate_tiles"
    family(t, "blackstone_x", "cobbled_deepslate", "blackstone", "cobbled_deepslate"); t["blackstone"] = "tuff"
    for s, age in (("red_terracotta", 1), ("terracotta", 1), ("orange_terracotta", 0), ("brown_terracotta", 2), ("granite", 2), ("polished_granite", 0),
                   ("bricks", 1), ("cut_red_sandstone", 1), ("red_sandstone", 2), ("smooth_red_sandstone", 1)):
        st = ("", "exposed_", "weathered_", "oxidized_")[age]
        t[s] = f"waxed_{st}cut_copper"
        base = {"bricks": "brick", "polished_granite": "polished_granite", "granite": "granite", "cut_red_sandstone": "cut_red_sandstone",
                "red_sandstone": "red_sandstone", "smooth_red_sandstone": "smooth_red_sandstone"}.get(s)
        if base:
            for sh in ("_stairs", "_slab"): t[base + sh] = f"waxed_{st}cut_copper{sh}"
            t[base + "_wall"] = "polished_deepslate_wall"
    t["black_terracotta"] = "polished_deepslate"; t["gray_terracotta"] = "deepslate_tiles"; t["light_gray_terracotta"] = "polished_deepslate"
    t["shroomlight"] = "redstone_lamp"; t["glowstone"] = "redstone_lamp"; t["sea_lantern"] = "redstone_lamp"; t["ochre_froglight"] = "redstone_lamp"
    t["fire"] = "air"; t["soul_fire"] = "air"; t["cobweb"] = "air"; t["__mass"] = "tuff"; t["jack_o_lantern"] = "redstone_lamp"
    t["soul_lantern"] = "lantern"; t["soul_torch"] = "lantern"; t["soul_wall_torch"] = "air"; t["wall_torch"] = "air"; t["torch"] = "air"
    t["nether_wart_block"] = "deepslate_tiles"; t["warped_wart_block"] = "deepslate_tiles"       # the source's speckle, folded into the wall it is in
    family(t, "quartz_bricks", "waxed_cut_copper", "quartz_brick", "waxed_cut_copper")            # pale ribs and arches: fresh copper bands
    family(t, "smooth_quartz", "waxed_cut_copper", "smooth_quartz", "waxed_cut_copper"); t["quartz_block"] = "waxed_cut_copper"
    t["quartz_pillar"] = "waxed_copper_block"; t["chiseled_quartz_block"] = "waxed_copper_block"; t["quartz_stairs"] = "waxed_cut_copper_stairs"
    t["quartz_slab"] = "waxed_cut_copper_slab"; t["waxed_cut_copper_wall"] = "polished_deepslate_wall"
    return t


def _asterion():
    """The Labyrinth of Asterion: ancient bricks for the built faces, ancient stone for the mass and the floors, mossy where the source was
    mossy, mazesteel for posts, trim, bars and gates, dead wood for decks and beams, Greek fire for the light."""
    t = {}
    for s in ("stone", "cobblestone", "andesite", "tuff", "deepslate", "cobbled_deepslate", "diorite", "granite", "calcite", "sandstone",
              "smooth_sandstone", "dirt", "coarse_dirt", "rooted_dirt", "packed_mud", "obsidian", "blackstone", "end_stone"):
        t[s] = A + "ancient_stone"
    family(t, "stone_bricks", A + "ancient_bricks", "stone_brick", A + "ancient_brick")
    family(t, "deepslate_bricks", A + "ancient_bricks", "deepslate_brick", A + "ancient_brick")
    family(t, "cut_sandstone", A + "ancient_bricks", "cut_sandstone", A + "ancient_brick")
    family(t, "sandstone_x", A + "ancient_stone", "sandstone", A + "ancient_stone"); t["sandstone"] = A + "ancient_stone"
    t["mossy_stone_bricks"] = A + "ancient_mossy_bricks"; t["mossy_stone_brick_stairs"] = A + "ancient_brick_stairs"
    t["mossy_stone_brick_slab"] = A + "ancient_brick_slab"; t["mossy_stone_brick_wall"] = A + "ancient_brick_wall"
    t["mossy_cobblestone"] = A + "mossy_ancient_stone"; t["moss_block"] = A + "ancient_moss"; t["moss_carpet"] = A + "ancient_moss_carpet"
    for s in ("mossy_cobblestone", "cobblestone", "stone", "andesite", "tuff", "cobbled_deepslate", "smooth_sandstone", "smooth_stone"):
        for sh in ("_stairs", "_slab"): t[s + sh] = A + "ancient_stone" + sh
        t[s + "_wall"] = A + "ancient_brick_wall"
    t["cracked_stone_bricks"] = A + "ancient_bricks"; t["chiseled_stone_bricks"] = A + "mazesteel_bricks"; t["chiseled_sandstone"] = A + "mazesteel_bricks"
    t["cracked_deepslate_bricks"] = A + "ancient_bricks"; t["chiseled_deepslate"] = A + "mazesteel_bricks"
    family(t, "polished_andesite", A + "polished_mazesteel"); t["smooth_stone"] = A + "ancient_stone"
    family(t, "deepslate_tiles", A + "mazesteel_bricks", "deepslate_tile", A + "mazesteel_brick")
    family(t, "polished_deepslate", A + "polished_mazesteel"); family(t, "polished_blackstone", A + "polished_mazesteel")
    family(t, "polished_blackstone_bricks", A + "mazesteel_bricks", "polished_blackstone_brick", A + "mazesteel_brick")
    t["polished_tuff"] = A + "polished_mazesteel"; t["tuff_bricks"] = A + "ancient_bricks"; t["chiseled_tuff"] = A + "mazesteel_bricks"
    t["chiseled_tuff_bricks"] = A + "mazesteel_bricks"
    for w in ("oak", "spruce", "dark_oak", "birch", "jungle", "acacia", "mangrove"):
        t[w + "_planks"] = A + "dead_wood_planks"; t[w + "_stairs"] = A + "dead_wood_stairs"; t[w + "_slab"] = A + "dead_wood_slab"
        t[w + "_log"] = A + "dead_wood"; t[w + "_wood"] = A + "dead_wood"; t["stripped_" + w + "_log"] = A + "dead_wood"; t["stripped_" + w + "_wood"] = A + "dead_wood"
        t[w + "_fence"] = A + "polished_mazesteel_wall"
    t["iron_bars"] = A + "mazesteel_bars"; t["chain"] = A + "mazesteel_chain"; t["iron_block"] = A + "mazesteel_block"
    t["lantern"] = A + "greek_fire_lantern"; t["soul_lantern"] = A + "red_fire_lantern"
    t["torch"] = A + "greek_fire_floor_torch"; t["wall_torch"] = A + "greek_fire_wall_torch"
    t["soul_torch"] = A + "red_fire_floor_torch"; t["soul_wall_torch"] = A + "red_fire_wall_torch"
    t["glowstone"] = A + "greek_fire_lantern"; t["shroomlight"] = A + "greek_fire_lantern"; t["sea_lantern"] = A + "greek_fire_lantern"
    t["gold_block"] = A + "tarnished_gold_block"; t["raw_gold_block"] = A + "tarnished_gold_block"
    t["vine"] = A + "labyrinth_vine"; t["cave_vines"] = A + "labyrinth_vine"; t["cave_vines_plant"] = A + "labyrinth_vine"
    for leaf in ("oak_leaves", "azalea_leaves", "flowering_azalea_leaves", "mangrove_leaves", "dark_oak_leaves", "jungle_leaves"): t[leaf] = A + "ancient_leaves"
    t["short_grass"] = A + "short_grass"; t["grass"] = A + "short_grass"; t["fern"] = A + "short_grass"
    for st in ("", "exposed_", "weathered_", "oxidized_"):                     # copper is not the Labyrinth's metal: mazesteel
        for w in ("", "waxed_"):
            t[w + st + ("copper_block" if not st else "copper")] = A + "polished_mazesteel"; t[w + st + "cut_copper"] = A + "polished_mazesteel"
            t[w + st + "cut_copper_stairs"] = A + "polished_mazesteel_stairs"; t[w + st + "cut_copper_slab"] = A + "polished_mazesteel_slab"
    t["redstone_lamp"] = A + "greek_fire_lantern"; t["jack_o_lantern"] = A + "greek_fire_lantern"; t["__mass"] = A + "ancient_stone"
    t["grass_block"] = A + "ancient_moss"; t["podzol"] = A + "ancient_moss"; t["mud"] = "mud"
    return t


def _frozen():
    """The Frozen Prison: one cave rock (stone) for every rough mass the source speckled together, its stone bricks as they are (cracked where
    cracked), Cataclysm's frosted bricks for the finest masonry, ice and snow kept, spruce for timber, soul lanterns for the light."""
    CA = "cataclysm:"
    t = {}
    for s in ("andesite", "cobblestone", "tuff", "diorite", "granite", "gravel", "cobbled_deepslate", "deepslate", "calcite", "dirt", "coarse_dirt"): t[s] = "stone"
    for s in ("andesite", "cobblestone", "tuff", "diorite", "granite", "cobbled_deepslate"):
        t[s + "_stairs"] = "stone_stairs"; t[s + "_slab"] = "stone_slab"; t[s + "_wall"] = "cobblestone_wall"
    t["mossy_stone_bricks"] = "stone_bricks"; t["mossy_stone_brick_stairs"] = "stone_brick_stairs"; t["mossy_stone_brick_slab"] = "stone_brick_slab"
    t["mossy_stone_brick_wall"] = "stone_brick_wall"; t["mossy_cobblestone"] = "stone"; t["moss_block"] = "snow_block"; t["moss_carpet"] = "snow"
    t["polished_andesite"] = CA + "frosted_stone_bricks"; t["polished_andesite_stairs"] = CA + "frosted_stone_brick_stairs"
    t["polished_andesite_slab"] = CA + "frosted_stone_brick_slab"; t["chiseled_stone_bricks"] = CA + "frosted_stone_bricks"
    for w in ("oak", "birch", "dark_oak", "jungle", "acacia", "mangrove"):
        for k in ("_planks", "_stairs", "_slab", "_fence", "_log", "_trapdoor"): t[w + k] = "spruce" + k
    t["lantern"] = "soul_lantern"; t["torch"] = "soul_torch"; t["wall_torch"] = "soul_wall_torch"; t["glowstone"] = "sea_lantern"
    for leaf in ("oak_leaves", "azalea_leaves", "flowering_azalea_leaves", "mangrove_leaves", "spruce_leaves"): t[leaf] = "snow_block"
    t["grass_block"] = "snow_block"; t["short_grass"] = "air"; t["grass"] = "air"; t["fern"] = "air"; t["__mass"] = "stone"
    return t


def _tomb():
    """The Cursed Tomb: the sources' sandstone as it is (one block for one block), earth and sand fill as sand, stone brick dressing as cut
    sandstone, wood as the tomb's dark timber, lights as the set's ochre froglights."""
    t = {}
    for s in ("dirt", "coarse_dirt", "rooted_dirt", "grass_block", "podzol", "mud", "packed_mud", "gravel"): t[s] = "sand"
    for s in ("stone", "cobblestone", "andesite", "tuff", "diorite", "granite", "calcite"): t[s] = "smooth_sandstone"
    family(t, "stone_bricks", "cut_sandstone", "stone_brick", "smooth_sandstone"); t["cut_sandstone"] = "cut_sandstone"
    t["cracked_stone_bricks"] = "cut_sandstone"; t["chiseled_stone_bricks"] = "chiseled_sandstone"; t["mossy_stone_bricks"] = "cut_sandstone"
    for leaf in ("oak_leaves", "azalea_leaves", "flowering_azalea_leaves", "mangrove_leaves", "jungle_leaves", "dark_oak_leaves"): t[leaf] = "air"
    for k in ("vine", "short_grass", "grass", "fern", "tall_grass", "mangrove_roots", "hanging_roots", "moss_carpet", "glow_lichen"): t[k] = "air"
    t["moss_block"] = "sand"; t["glowstone"] = "ochre_froglight"; t["shroomlight"] = "ochre_froglight"; t["sea_lantern"] = "ochre_froglight"
    t["torch"] = "soul_torch"; t["wall_torch"] = "soul_wall_torch"; t["lantern"] = "soul_lantern"; t["__mass"] = "smooth_sandstone"
    return t


def _stone():
    """The Stone Labyrinth: the sources' mossy stone as it is, tuff folded into stone and moss into mossy cobblestone (the set has no tuff),
    timber as spruce."""
    t = {}
    for s in ("tuff", "andesite", "diorite", "calcite", "deepslate", "cobbled_deepslate"): t[s] = "stone"
    for s in ("tuff", "andesite", "diorite", "cobbled_deepslate"):
        t[s + "_stairs"] = "stone_stairs"; t[s + "_slab"] = "stone_slab"; t[s + "_wall"] = "cobblestone_wall"
    t["polished_tuff"] = "stone_bricks"; t["tuff_bricks"] = "stone_bricks"; t["chiseled_tuff"] = "chiseled_stone_bricks"
    t["moss_block"] = "mossy_cobblestone"
    for w in ("oak", "birch", "dark_oak", "jungle", "acacia", "mangrove"):
        for k in ("_planks", "_stairs", "_slab", "_fence", "_log", "_trapdoor"): t[w + k] = "spruce" + k
    t["__mass"] = "stone"
    return t


STAIR = {"trials": "groidcinematics:trials_tuff_brick_stairs", "copper": "polished_deepslate_stairs", "asterion": A + "ancient_stone_stairs", "frozen": "stone_brick_stairs",
         "tomb": "smooth_sandstone_stairs", "stone_labyrinth": "stone_brick_stairs"}


SETS = {
    "trials": dict(table={"__mass": "tuff"}, door=dict(final="groidcinematics:trials_polished_tuff", pool="copper/delve"), folder="copper/delve",
                   palette=lambda: __import__("make_copper_rooms").CU),
    "copper": dict(table=_copper(), door=dict(final="polished_deepslate", pool="copper/delve"), folder="copper/delve", palette=lambda: __import__("make_copper_rooms").CU),
    "frozen": dict(table=_frozen(), door=dict(final="cataclysm:stone_tiles", pool="frozen/delve"), folder="frozen/delve",
                   palette=lambda: __import__("make_frozen_rooms").FRZ),
    "tomb": dict(table=_tomb(), door=dict(final="smooth_sandstone", pool="tomb/delve"), folder="tomb/delve", palette=lambda: __import__("make_tomb_rooms").TOMB),
    "stone_labyrinth": dict(table=_stone(), door=dict(final="cobblestone", pool="stone_labyrinth/delve"), folder="stone_labyrinth/delve",
                            palette=lambda: __import__("make_stone_labyrinth_rooms").SL),
    "asterion": dict(table=_asterion(), door=dict(final=A + "ancient_stone", pool="asterion/delve"), folder="asterion/delve", palette=lambda: __import__("make_asterion_rooms").AST),
}

# blocks the 1.20.1 game does not have (1.21 sources), as their nearest 1.20.1 block, before the set's table
NEWER = {"tuff_bricks": "deepslate_bricks", "tuff_brick_stairs": "deepslate_brick_stairs", "tuff_brick_slab": "deepslate_brick_slab",
         "tuff_brick_wall": "deepslate_brick_wall", "polished_tuff": "polished_deepslate", "polished_tuff_stairs": "polished_deepslate_stairs",
         "polished_tuff_slab": "polished_deepslate_slab", "polished_tuff_wall": "polished_deepslate_wall", "chiseled_tuff": "chiseled_deepslate",
         "chiseled_tuff_bricks": "chiseled_deepslate", "tuff_stairs": "cobbled_deepslate_stairs", "tuff_slab": "cobbled_deepslate_slab",
         "tuff_wall": "cobbled_deepslate_wall", "copper_grate": "iron_bars", "copper_bulb": "redstone_lamp", "chiseled_copper": "cut_copper",
         "heavy_core": "air", "crafter": "air", "short_grass": "grass"}
for st in ("exposed_", "weathered_", "oxidized_"):
    NEWER[st + "copper_grate"] = "iron_bars"; NEWER[st + "copper_bulb"] = "redstone_lamp"; NEWER[st + "chiseled_copper"] = st + "cut_copper"
    NEWER["waxed_" + st + "copper_grate"] = "iron_bars"; NEWER["waxed_" + st + "copper_bulb"] = "redstone_lamp"
NEWER["waxed_copper_grate"] = "iron_bars"; NEWER["waxed_copper_bulb"] = "redstone_lamp"


# the sources' own gameplay, which does nothing in a delve room (and a random scatter of treasure blocks the user ruled out): gone
MECHANISM = ("tnt", "redstone_block", "redstone_wire", "redstone_torch", "redstone_wall_torch", "lever", "pressure_plate", "note_block",
             "dispenser", "dropper", "observer", "piston", "sticky_piston", "piston_head", "moving_piston", "repeater", "comparator", "tripwire", "tripwire_hook", "target",
             "daylight_detector", "cobweb", "anvil", "chipped_anvil", "damaged_anvil", "grindstone", "smithing_table", "crafting_table",
             "fletching_table", "cartography_table", "hopper")
TREASURE = ("amethyst_block", "lapis_block", "raw_copper_block", "raw_iron_block", "raw_gold_block", "diamond_block", "emerald_block",
            "budding_amethyst", "crying_obsidian", "soul_sand", "soul_soil")


TRIALS = {"tuff_bricks", "polished_tuff", "chiseled_tuff_bricks", "chiseled_tuff", "chiseled_tuff_bulb", "tuff_brick_stairs", "tuff_brick_slab",
          "tuff_brick_wall", "polished_tuff_stairs", "polished_tuff_slab", "polished_tuff_wall", "waxed_copper_grate", "waxed_copper_grate_oxidized",
          "waxed_chiseled_copper", "waxed_chiseled_copper_oxidized", "waxed_copper_door", "waxed_copper_trapdoor"}


def remap(name, props, table):
    """One source block as the set's: None means air."""
    ns, _, base = name.partition(":") if ":" in name else ("minecraft", "", name)
    if any(k in base for k in DROP): return None
    if ns == "minecraft":
        if base.startswith("infested_"): base = base[len("infested_"):]
        if base in MECHANISM: return None
        if base in TREASURE: base = table.get("__mass", "stone")
        if base in ("chest", "trapped_chest"): return "minecraft:barrel", {"facing": "up", "open": "false"}      # the delve gives the loot
        base = NEWER.get(base, base)
        if base in ("air", "cave_air", "void_air"): return None
        tgt = table.get(base, base)
        if tgt is None or tgt == "air": return None
        if ":" not in tgt: tgt = "minecraft:" + tgt
        if base.startswith(("cut_copper", "copper_block", "exposed_", "weathered_", "oxidized_")) and "copper" in base and not tgt.split(":")[1].startswith("waxed_"):
            tgt = "minecraft:waxed_" + (tgt.split(":")[1] if tgt.split(":")[1] != "copper_block" else "copper_block")
        if tgt.endswith(":waxed_copper_block") or tgt == "minecraft:waxed_copper": tgt = "minecraft:waxed_copper_block"
        p = dict(props)
        if not tgt.endswith(("_stairs", "_slab", "_wall")) and base.endswith(("_stairs", "_slab", "_wall")): p = {}
        if base.endswith("_wall") and tgt.endswith("_wall") is False: p = {}
        return tgt, p
    if ns == "trials":                  # Jusey1's Trials blocks: Groid World ships its own copies (memory/delve/TrialsBlocks)
        if base in TRIALS: return "groidcinematics:trials_" + base, dict(props)
        return None                     # its spawners, vaults and anything else of the mod's game
    if ns == "items_displayed": return None
    return name, dict(props)            # other mods' blocks: kept as they are (decoration from a mod the set does not need loads as air)


def port(mod, rel, set_, box=None):
    """{rel} of tools/refs/{mod} as a Room in {set_}'s blocks, with its horizontal jigsaws as delve doorways. {box} = (x0,y0,z0,x1,y1,z1) crops it."""
    S = SETS[set_]
    T = room_edit.load(None, file=os.path.join(REFS, mod, rel + ".nbt"))
    x0, y0, z0, x1, y1, z1 = box or (0, 0, 0, T.sx - 1, T.sy - 1, T.sz - 1)
    R = Room(x1 - x0 + 1, y1 - y0 + 1, z1 - z0 + 1, 1)
    R.P = S["palette"]()
    jig = []
    for (x, y, z), (n, p) in T.b.items():
        if not (x0 <= x <= x1 and y0 <= y <= y1 and z0 <= z <= z1): continue
        q = (x - x0, y - y0, z - z0)
        if n.endswith("jigsaw"):
            face = p.get("orientation", "up_north").split("_")[0]
            if face in INWARD: jig.append((q, face))
            continue
        r = remap(n, p, S["table"])
        if r is None: continue
        R.b[q] = r
        if (x, y, z) in T.nbt and not any(k in n for k in ("chest", "barrel", "shulker", "hopper", "dispenser", "dropper")):
            R.nbt[q] = T.nbt[(x, y, z)]
    R.source_doors = jig
    corbels(R)
    tidy(R)
    return R


FACE_D = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}


def tidy(R):
    """What the walk check and the stair check take for defects in a source built for jumping: vines hung into a flight (no head room), stairs
    whose top steps into a wall (a slab now: the same ledge, no false climb), iron doors that need redstone (taken out: the cell stands open)."""
    for (x, y, z), (n, p) in list(R.b.items()):
        if n.endswith("_stairs") and p.get("half") == "bottom":
            dx, dz = FACE_D.get(p.get("facing"), (0, 0))
            for ax, az, ys in ((0, 0, (1, 2, 3)), (-dx, -dz, (0, 1, 2)), (dx, dz, (1, 2, 3))):     # on the step, before it, past its top
                for up in ys:
                    if any(k in R.get(x + ax, y + up, z + az) for k in ("vine", "leaves", "cobweb")): R.air(x + ax, y + up, z + az)
            if solid(R, x + dx, y + 1, z + dz) and not R.get(x + dx, y + 1, z + dz).endswith(("_stairs", "_slab")):
                slab = n[:-len("_stairs")] + "_slab"
                if slab.startswith("minecraft:") or slab.split(":")[1] in KNOWN_SLABS: R.b[(x, y, z)] = (slab, {"type": "bottom"})
        elif n.endswith("iron_door"): R.air(x, y, z)                  # a cell door that needs redstone: the cell left open instead


KNOWN_SLABS = {s.split(":")[1] for s in ("groidcinematics:asterion_ancient_brick_slab", "groidcinematics:asterion_ancient_stone_slab",
               "groidcinematics:asterion_dead_wood_slab", "groidcinematics:asterion_mazesteel_brick_slab", "groidcinematics:asterion_polished_mazesteel_slab",
               "groidcinematics:asterion_mazesteel_slab", "groidcinematics:asterion_shale_brick_slab", "groidcinematics:asterion_ancient_plank_slab")}


def assemble(mod, parts, set_):
    """Pieces of one source structure joined into one room: {parts} [(rel, (dx, dz)), ...], each placed at its offset as the source's own jigsaws
    join them. Only the jigsaws left on the joined room's outer faces become doorways."""
    rooms = [(port(mod, rel, set_), dx, dz) for rel, (dx, dz) in parts]
    sx = max(r.sx + dx for r, dx, dz in rooms); sz = max(r.sz + dz for r, dx, dz in rooms); sy = max(r.sy for r, _, _ in rooms)
    R = Room(sx, sy, sz, 1); R.P = rooms[0][0].P
    R.source_doors = []
    for r, dx, dz in rooms:
        for (x, y, z), v in r.b.items(): R.b[(x + dx, y, z + dz)] = v
        for (x, y, z), v in r.nbt.items(): R.nbt[(x + dx, y, z + dz)] = v
        R.source_doors += [((x + dx, y, z + dz), f) for (x, y, z), f in r.source_doors]
    return R


def corbels(R):
    """Stairs the source set into its walls as trim (masonry right over them, no way onto them) turned upside-down: they still read as
    corbels, and nothing takes them for steps."""
    for (x, y, z), (n, p) in list(R.b.items()):
        if n.endswith("_stairs") and p.get("half") == "bottom" and solid(R, x, y + 1, z) and not R.get(x, y + 1, z).endswith(("_stairs", "_slab")):
            R.b[(x, y, z)] = (n, dict(p, half="top"))


def solid(R, x, y, z):
    n = R.get(x, y, z)
    return not R.is_air(x, y, z) and not any(k in n for k in ("water", "lava", "vine", "grass", "carpet", "torch", "lantern"))


def on_face(R, q, face):
    x, y, z = q
    return {"north": z == 0, "south": z == R.sz - 1, "west": x == 0, "east": x == R.sx - 1}[face]


def door_floor(R, x, y, z, face):
    """The block a doorway's jigsaw belongs in: the floor the player walks in on, not where the source hung its jigsaw. Under a jigsaw at foot
    height, in the jigsaw's own cell when it lies in a floor (masonry both sides of it), else straight down (a jigsaw in the middle of the
    opening, as the Trials'). And when the floor just inside the room is up to three lower, that floor: the source's sill was only its stub."""
    sx, sz = (1, 0) if face in ("north", "south") else (0, 1)
    dx, dz = INWARD[face]

    def down(cx, top, cz):
        c = top
        while c > 0 and not solid(R, cx, c, cz): c -= 1
        return c

    if solid(R, x, y - 1, z): fy = y - 1
    elif solid(R, x + sx, y, z + sz) and solid(R, x - sx, y, z - sz): fy = y
    else: fy = down(x, y - 1, z)
    inner = down(x + dx * 2, fy, z + dz * 2)
    return inner if 0 < fy - inner <= 3 else fy


def doors(R, only=None, skip=()):
    """The source's jigsaws on {R}'s faces as delve doorways (a 3 wide, 3 high way cut 2 deep behind each), {only}/{skip} picking by face."""
    S = R.P.door
    made = []
    lowest = {}
    for (x, y, z), face in R.source_doors:                                                 # stacked jigsaws (one per pool) are one opening
        k = (x, z, face)
        if k not in lowest or y < lowest[k]: lowest[k] = y
    for (x, y, z), face in sorted({((x, lowest[(x, z, f)], z), f) for (x, _, z), f in R.source_doors}):
        if not on_face(R, (x, y, z), face) or (only and face not in only) or face in skip: continue
        fy = door_floor(R, x, y, z, face)
        open_way(R, face, x if face in ("north", "south") else z, fy, S["final"])
        R.doorway(x, fy, z, face, S["final"], S["pool"])
        R.doors.append((face, x if face in ("north", "south") else z, fy))
        made.append((face, x, fy, z))
    return made


def seal_unreached(R, roof=None, block=None, keep=(), heights=None):
    """Floor nobody can reach (the tops of thick walls, ledges with no way up) filled solid up to the roof, so a room has no dead space that
    looks walkable: the same block as under it. Only at {heights} when given: never used to hide floor a room should reach. {roof}: a ceiling put on at that height first (everything above it taken off)."""
    if roof is not None:
        for p in [p for p in R.b if p[1] > roof]: R.b.pop(p)
        R.sy = roof + 1
        for x in range(R.sx):
            for z in range(R.sz):
                if any(not R.is_air(x, y, z) for y in range(roof)) and R.is_air(x, roof, z): R.set(x, roof, z, block or "stone")
    inner, seen, _, _, w = R.walk()
    for (x, y, z) in inner:
        if (x, y, z) in seen or (x, y, z) in keep or (heights and y not in heights): continue
        under = R.get(x, y - 1, z)
        for yy in range(y, R.sy):
            if not R.is_air(x, yy, z): break
            R.set(x, yy, z, block or under)


def auto_steps(R, stair, rounds=12):
    """Every one-block hop the walk check finds (floor reached only by jumping up onto it) given a stair on the cell it is jumped from, facing
    the climb, so its top is flush with the floor it reaches (the source was built for jumping; the delve allows no hop). Repeats as new floor
    comes into reach. Returns how many steps it set."""
    n = 0
    for _ in range(rounds):
        inner, seen, _, _, w = R.walk()
        hops = K.hop_ups(R, w, seen, inner)
        if not hops: break
        done = 0
        for (tx, ty, tz) in hops:
            for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                fx, fy, fz = tx - dx, ty - 1, tz - dz
                if (fx, fy, fz) not in seen or not R.is_air(fx, fy, fz): continue
                if not all(R.is_air(fx, fy + k, fz) or "vine" in R.get(fx, fy + k, fz) for k in (1, 2)): continue
                face = {(1, 0): "east", (-1, 0): "west", (0, 1): "south", (0, -1): "north"}[(dx, dz)]
                R.set(fx, fy, fz, stair, facing=face, half="bottom")
                for k in (1, 2): R.air(fx, fy + k, fz)
                done += 1; break
        n += done
        if not done: break
    return n


def open_way(R, face, along, fy, final, depth=2, height=3):
    x, z = {"north": (along, 0), "south": (along, R.sz - 1), "west": (0, along), "east": (R.sx - 1, along)}[face]
    side = (1, 0) if face in ("north", "south") else (0, 1)
    dx, dz = INWARD[face]
    for s in (-1, 0, 1):
        for d in range(depth):
            xx, zz = x + side[0] * s + dx * d, z + side[1] * s + dz * d
            for up in range(1, height + 1): R.air(xx, fy + up, zz)
            if not solid(R, xx, fy, zz): R.set(xx, fy, zz, final)


def main_door(R, face):
    """The doorway on {face} made the start room's way to the guardian (its pool ends in main_path), or the guardian's own one way in."""
    for p, (n, pr) in R.b.items():
        if n.endswith("jigsaw") and pr.get("orientation", "").startswith(face):
            d = R.nbt[p][1]
            d["pool"] = K.S(d["pool"][1].replace("/rooms", "/main_path"))


def plug(R, face, along, fy, block):
    """The source's opening on {face} that is not a doorway here, walled up: the whole hole in that wall, whatever its size, two deep."""
    x, z = {"north": (along, 0), "south": (along, R.sz - 1), "west": (0, along), "east": (R.sx - 1, along)}[face]
    side = (1, 0) if face in ("north", "south") else (0, 1)
    dx, dz = INWARD[face]
    todo, hole = [(x, fy + 1, z)], set()
    while todo:
        c = todo.pop()
        if c in hole or not R.inside(*c) or solid(R, *c): continue
        hole.add(c)
        for a, b, e in ((side[0], 0, side[1]), (-side[0], 0, -side[1]), (0, 1, 0), (0, -1, 0)): todo.append((c[0] + a, c[1] + b, c[2] + e))
    for (xx, yy, zz) in hole:
        for d in (0, 1):
            if R.is_air(xx + dx * d, yy, zz + dz * d): R.set(xx + dx * d, yy, zz + dz * d, block)


def door(R, face, along, fy):
    """A doorway of our own where the source had none."""
    S = R.P.door
    open_way(R, face, along, fy, S["final"])
    x, z = {"north": (along, 0), "south": (along, R.sz - 1), "west": (0, along), "east": (R.sx - 1, along)}[face]
    R.doorway(x, fy, z, face, S["final"], S["pool"])
    R.doors.append((face, along, fy))


def seal_top(R, y, block):
    """A roof: everything above y taken out, and a ceiling of {block} at y wherever the room is open there."""
    for (x, yy, z) in [p for p in R.b if p[1] > y]: R.b.pop((x, yy, z))
    R.sy = y + 1


def flight(R, x, z, facing, y0, y1, width=3, name="polished_deepslate_stairs", clear=4):
    """A flight from floor block y0 up to floor block y1 going {facing}; head room cleared over each step."""
    R.flight(x, z, facing, y0, y1, width=width, name=name)
    dx, dz = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}[facing]
    sx, sz = (1, 0) if facing in ("north", "south") else (0, 1)
    for k in range(y1 - y0):
        for w in range(width):
            for up in range(1, clear):
                X, Z = x + dx * k + sx * w, z + dz * k + sz * w
                if R.get(X, y0 + k + 1 + up, Z).endswith("stairs"): continue
                R.air(X, y0 + k + 1 + up, Z)


def palette(R, top=14):
    import collections
    c = collections.Counter(n.split(":")[-1] if n.startswith("minecraft:") else n for n, _ in R.b.values())
    return ", ".join(f"{k} {v}" for k, v in c.most_common(top))
