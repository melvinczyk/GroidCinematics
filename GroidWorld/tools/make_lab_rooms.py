"""Travel Optics 7.2's Ancient Laboratory (traveloptics, ARR; used on the owner's instruction for the private pack, 2026-11-16) cut into delve rooms.

    python tools/make_lab_rooms.py [room ...] [--dry] [--wire]          (from GroidWorld/; the pieces in tools/refs/travel72/, copied from the jar)

The lab's six pieces (the dome and its two ring galleries, the cross floor over them, the hallway, the lift, the radiation room, the magic room
and the lava pit under the dome) are cut into rooms (a box of a piece) and each piece IS its room (tools/cave_wrap.enclose): its own shell in the set's rock, the space
round it filled, the doorways tunnels straight in (the owner, 2026-11-16: never a box with the structure standing in it). Which set gets which cut:

- **Toxic Caves**: the radiation room, the hallway, the lift, the dome's galleries: reskinned toward the set (deepslate -> radrock, basalt ->
  cinder and scrap, the shell's outer skin gone), waste spilled where water stood. The lava pit is Zaevorath's arena (make_zaevorath_arena.py).
- **Ancient Keep**: the magic room (a sculk-eaten deepslate archive) and the dome's core and cross floor (deepslate and basalt halls): kept in
  their own deepslate, which is the Keep's stone; only the foreign blocks change.

The source's shell (cataclysm:dungeon_block, the dome's unbreakable outer skin) is kept as the room's wall, in the set's rock. Spawners, traps,
loot and the mod's computer go (the delve spawns and pays). docs/delve/SETS.md, "The Ancient Laboratory".
"""
import argparse, copy, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K
import make_cave_ports as MC
import room_edit
import cave_wrap
from delve_kit import Room

SRC = "travel72/"
A = "alexscaves:"

# The source's own blocks the pack lacks (Iron's Spellbooks, Travel Optics): their like. None: air.
FOREIGN = dict(MC.FOREIGN)
FOREIGN.update({
    "irons_spellbooks:brazier": "campfire", "irons_spellbooks:brazier_soul": "soul_campfire", "irons_spellbooks:wisewood_bookshelf": "bookshelf",
    "irons_spellbooks:book_stack": None, "irons_spellbooks:armor_pile": None, "irons_spellbooks:firefly_jar": "lantern",
    "irons_spellbooks:inscription_table": "cartography_table", "irons_spellbooks:alchemist_cauldron": "cauldron",
    "traveloptics:flicker_redstone_lamp": "redstone_lamp",
})

# Toxic reskin: the lab's grey stone as the Toxic Caves' (radrock, cinder block, scrap); copper, moss and glass stay (the set has them).
TOXIC = {
    "deepslate": A + "radrock", "cobbled_deepslate": A + "radrock", "tuff": A + "radrock", "stone": A + "radrock", "andesite": A + "radrock",
    "polished_deepslate": A + "radrock_bricks", "deepslate_bricks": A + "radrock_bricks", "deepslate_tiles": A + "radrock_bricks",
    "cracked_deepslate_tiles": A + "radrock_bricks", "chiseled_deepslate": A + "radrock_chiseled", "polished_andesite": A + "cinder_block",
    "deepslate_brick_stairs": A + "radrock_brick_stairs", "deepslate_tile_stairs": A + "radrock_brick_stairs", "polished_deepslate_stairs": A + "radrock_brick_stairs",
    "cobbled_deepslate_stairs": A + "radrock_stairs", "polished_andesite_stairs": A + "cinder_block_stairs",
    "deepslate_brick_slab": A + "radrock_brick_slab", "deepslate_tile_slab": A + "radrock_brick_slab", "polished_deepslate_slab": A + "radrock_brick_slab",
    "cobbled_deepslate_slab": A + "radrock_slab",
    "deepslate_brick_wall": A + "radrock_brick_wall", "deepslate_tile_wall": A + "radrock_brick_wall", "polished_deepslate_wall": A + "radrock_wall",
    "andesite_wall": A + "cinder_block_wall",
    "basalt": A + "cinder_block", "smooth_basalt": A + "radrock", "polished_basalt": A + "cinder_block",
    "polished_blackstone": A + "rusty_scrap_metal", "polished_blackstone_bricks": A + "cinder_block", "blackstone": A + "radrock",
    "polished_blackstone_slab": A + "rusty_scrap_metal_plate", "polished_blackstone_brick_slab": A + "cinder_block_slab",
    "polished_blackstone_stairs": A + "cinder_block_stairs", "polished_blackstone_brick_stairs": A + "cinder_block_stairs", "blackstone_stairs": A + "radrock_stairs",
    "polished_blackstone_wall": A + "rusty_rebar", "polished_blackstone_brick_wall": A + "cinder_block_wall",
    "lava": A + "acid", "gray_concrete": A + "radrock", "smooth_stone": A + "cinder_block", "water": A + "acid", "magma_block": A + "acidic_radrock",
    "sculk": "moss_block", "sculk_vein": "glow_lichen", "sculk_catalyst": A + "radrock_uranium_ore", "sculk_shrieker": None, "sculk_sensor": None,
    "deepslate_gold_ore": A + "radrock_uranium_ore", "black_stained_glass": "lime_stained_glass", "black_stained_glass_pane": "lime_stained_glass_pane",
}
STAIRS_LIKE = ("_stairs", "_slab", "_wall")


def remap(n, p, table):
    """One source block in the set's blocks (None: air)."""
    ns, _, base = n.partition(":")
    if base == "dungeon_block": return cave_wrap.SHELL, {}             # the dome's unbreakable skin: the room's own wall, in the set's rock (cave_wrap.enclose)
    if ns not in ("minecraft", "alexscaves", "cataclysm"):
        if n not in FOREIGN or FOREIGN[n] is None: return None
        t = FOREIGN[n]
        keep = t.endswith(STAIRS_LIKE + ("campfire", "lantern"))
        return "minecraft:" + t, (dict(p) if keep else {})
    if ns == "minecraft" and base in table:
        t = table[base]
        if t is None: return None
        p = dict(p)
        if not t.endswith(STAIRS_LIKE): p = {}
        elif t.endswith("_wall") != base.endswith("_wall"): p = {}
        elif t.endswith("_wall"): p = {k: v for k, v in p.items() if k in ("up", "waterlogged")}
        if t.endswith("acid"): p = {}
        return (t if ":" in t else "minecraft:" + t), p
    if base in ("spawner", "tnt", "observer", "hopper", "dispenser", "lever", "redstone_wire", "tripwire", "jigsaw", "structure_block",
                "structure_void", "redstone_torch", "redstone_wall_torch", "redstone_block", "player_wall_head", "hologram_projector", "nuclear_siren"):
        return None
    if base in ("chest", "trapped_chest"): return "minecraft:barrel", {"facing": "up", "open": "false"}
    return n, dict(p)


def load(rel, box, table):
    """A box of a lab piece as a Room in the set's blocks."""
    T = room_edit.load(None, file=os.path.join(MC.REFS, SRC + rel + ".nbt"))
    x0, y0, z0, x1, y1, z1 = box if box else (0, 0, 0, T.sx - 1, T.sy - 1, T.sz - 1)
    x1, y1, z1 = min(x1, T.sx - 1), min(y1, T.sy - 1), min(z1, T.sz - 1)
    R = Room(x1 - x0 + 1, y1 - y0 + 1, z1 - z0 + 1, 1)
    for (x, y, z), (n, p) in T.b.items():
        if not (x0 <= x <= x1 and y0 <= y <= y1 and z0 <= z <= z1): continue
        r = remap(n, p, table)
        if r is None or r[0].split(":")[-1] in ("air", "cave_air"): continue
        if r[0].split(":")[-1] in MC.NOT_MARKER: r = ("minecraft:" + MC.NOT_MARKER[r[0].split(":")[-1]], {})
        q = (x - x0, y - y0, z - z0)
        R.b[q] = r
        if (x, y, z) in T.nbt and r[0].endswith(("sign", "lectern", "decorated_pot")): R.nbt[q] = T.nbt[(x, y, z)]
    MC.P.tidy(R)
    return R


# name: (set, [(piece, box or None, (x, z))], cave keywords). Boxes are (x0, y0, z0, x1, y1, z1) in the piece.
D = "ancient_lab_main"
ROOMS = {
    # --- Toxic Caves ---
    "lab_radiation_hall": ("toxic", [("lab_radiation_room", None, (0, 0))], dict()),
    "lab_tank_wing": ("toxic", [("lab_radiation_room", (0, 0, 0, 28, 22, 52), (0, 0))], dict()),
    "lab_vat_wing": ("toxic", [("lab_radiation_room", (24, 0, 0, 52, 22, 52), (0, 0))], dict()),
    "lab_hallway": ("toxic", [("lab_hallway", None, (0, 0))], dict()),
    "lab_lift_upper": ("toxic", [("upside_lift", (0, 0, 0, 27, 13, 29), (0, 0))], dict()),
    "lab_lift_lower": ("toxic", [("upside_lift", (0, 0, 28, 27, 13, 57), (0, 0))], dict()),
    "lab_gallery_north": ("toxic", [(D, (14, 0, 0, 88, 26, 30), (0, 0))], dict()),
    "lab_gallery_south": ("toxic", [(D, (14, 0, 72, 88, 26, 102), (0, 0))], dict()),
    "lab_gallery_east": ("toxic", [(D, (72, 0, 14, 102, 26, 88), (0, 0))], dict()),
    "lab_entry_wing": ("toxic", [(D, (0, 0, 14, 30, 26, 88), (0, 0))], dict()),
    "lab_twin_lifts": ("toxic", [("upside_lift", None, (0, 0)), ("lab_hallway", (0, 0, 0, 35, 12, 26), (32, 14))], dict()),
    # Zaevorath's arena (the Toxic Caves' boss room and its Memory Hall memory): the lava pit under the dome, its island and gantries
    # Zaevorath's arena as the lab has it: the lava pit (the platform over its moat) and, on it, the dome's core (the air over the platform), cut
    # where the dome's upper floor begins; the dome's core sits straight on the pit (its jigsaw: main (0, 0, 51) down to the pit's top)
    "zaevorath_lab": ("toxic", [("lab_lava_pit", None, (0, 0, 0)), (D, (16, 0, 16, 86, 25, 86), (16, 21, 16))], dict(door_y=21)),
    # --- Ancient Keep (the lab's deepslate and sculk halls) ---
    "sculk_archive": ("archaion", [("lab_magic_room", None, (0, 0))], dict()),
    "sculk_archive_east": ("archaion", [("lab_magic_room", (24, 0, 0, 52, 23, 52), (0, 0))], dict()),
    "sculk_archive_west": ("archaion", [("lab_magic_room", (0, 0, 0, 28, 23, 52), (0, 0))], dict()),
    "deepslate_rotunda": ("archaion", [(D, (18, 0, 18, 84, 30, 84), (0, 0))], dict()),
    "deepslate_crossvault": ("archaion", [(D, (10, 26, 10, 92, 51, 92), (0, 0))], dict()),
}
# toxic rooms that are big enough to be a set's hall (the flow's grand rooms) and those a miniboss holds
KINDS = {
    "lab_radiation_hall": ["combat", "elite", "hall"], "lab_tank_wing": ["combat", "ambush", "explore"], "lab_vat_wing": ["combat", "treasure", "explore"],
    "lab_hallway": ["passage", "explore", "ambush"], "lab_lift_upper": ["combat", "explore", "rest"], "lab_lift_lower": ["combat", "ambush", "explore"],
    "lab_gallery_north": ["combat", "elite", "explore"], "lab_gallery_south": ["combat", "elite", "explore"], "lab_gallery_east": ["combat", "ambush", "elite"],
    "lab_entry_wing": ["combat", "explore", "treasure"], "lab_twin_lifts": ["elite", "hall", "explore"],
    "sculk_archive": ["combat", "elite", "hall"], "sculk_archive_east": ["combat", "treasure", "explore"], "sculk_archive_west": ["combat", "ambush", "explore"],
    "deepslate_rotunda": ["combat", "elite", "hall"], "deepslate_crossvault": ["elite", "hall", "explore"],
}


def make(name, dry=False):
    set_, items, kw = ROOMS[name]
    S = MC.SETS[set_]
    pal = copy.copy(S["pal"]())
    cave = dict(S["cave"])
    if cave["lamp"] is None: cave["lamp"] = pal.lamp if isinstance(pal.lamp, str) else pal.lamp[0][0]
    table = TOXIC if set_ == "toxic" else {"gray_concrete": "polished_deepslate", "smooth_stone": "polished_deepslate"}
    parts = [(load(rel, box, table), xz) for rel, box, xz in items]
    if any(len(xz) == 3 for _, xz in parts):                          # pieces stacked as their jigsaws join them: one piece of the lot
        W = max(o[0] + T.sx for T, o in parts); H = max(o[1] + T.sy for T, o in parts); Dp = max(o[-1] + T.sz for T, o in parts)
        M = Room(W, H, Dp, 1)
        for T, o in parts:
            ox, oy, oz = o if len(o) == 3 else (o[0], 0, o[1])
            for (x, y, z), v in T.b.items():
                if oy and v[0].endswith(("acid", "lava", "water")): continue          # a piece set on another: its falls came from floors cut away
                M.b[(x + ox, y + oy, z + oz)] = v
            for (x, y, z), d in T.nbt.items(): M.nbt[(x + ox, y + oy, z + oz)] = d
        boxes = [((o[0], o[1], o[-1]) if len(o) == 3 else (o[0], 0, o[1]), T) for T, o in parts]
        for x in range(W):                                             # what no piece's box covers is rock (its shell): no void between the pieces
            for y in range(H):
                for z in range(Dp):
                    if not any(b[0] <= x < b[0] + T.sx and b[1] <= y < b[1] + T.sy and b[2] <= z < b[2] + T.sz for b, T in boxes): M.b[(x, y, z)] = (cave_wrap.SHELL, {})
        parts = [(M, (0, 0))]
    R = cave_wrap.enclose(parts, cave, pal, seed=sum(map(ord, name)), **kw)   # the piece is the room: never a box round it
    K.reach_lofts(R, label=name)
    K.auto_markers(R)
    Walk = K.room_check.Walk

    class CaveWalk(Walk):
        def __init__(s, *a, **k):
            k["jumps"] = True
            super().__init__(*a, **k)
    K.room_check.Walk = CaveWalk
    try:
        K.check(R, name, min_reach=0.45, max_open=0.6, show=("hops",))
    finally:
        K.room_check.Walk = Walk
    if not dry: R.write(S["folder"], name)
    return name


THEMES = "src/main/resources/data/groidcinematics/memory/delve/themes.json"
DROP_FROM_TOXIC = ("wrd_prison_", "wrd_illagerarchives_")


def wire():
    """The rooms written entered in their sets; the borrowed WRD corridors taken out of the Toxic Caves (their .nbt files go too)."""
    import json
    data = json.load(open(THEMES, encoding="utf-8"))
    by = {t["id"]: t for t in data["themes"]}
    tox = by["toxic"]
    gone = [r["id"] for r in tox["rooms"] if r["id"].startswith(DROP_FROM_TOXIC)]
    tox["rooms"] = [r for r in tox["rooms"] if not r["id"].startswith(DROP_FROM_TOXIC)]
    print("dropped", len(gone), "WRD rooms from toxic")
    tox["boss_room"] = "zaevorath_lab"
    tox["rooms"] = [r for r in tox["rooms"] if r["id"] != "zaevorath_lab"]
    tox["rooms"].append(dict(id="zaevorath_lab", template="groidcinematics:toxic/delve/zaevorath_lab", weight=0, max=0, kinds=[]))
    RETIRED = ("research_atrium", "containment_vault", "processing_plant", "quarantine_ward", "cell_wing", "split_ward", "infirmary", "lab_office")   # the lab replaces them (2026-11-16)
    for r in tox["rooms"]:
        if r["id"] in RETIRED: r["weight"], r["max"] = 0, 0
    for n, (s_, _, _) in ROOMS.items():
        if n == "zaevorath_lab": continue
        folder = MC.SETS[s_]["folder"]
        if not os.path.exists(f"src/main/resources/data/groidcinematics/structures/{folder}/{n}.nbt"): continue
        t = by[s_]
        t["rooms"] = [r for r in t["rooms"] if r["id"] != n]
        t["rooms"].append(dict(id=n, template=f"groidcinematics:{folder}/{n}", weight=14 if s_ == "toxic" else 7, max=1, kinds=KINDS[n]))
        print("wired", s_, n)
    with open(THEMES, "w", encoding="utf-8", newline="\n") as f:
        json.dump(data, f, indent=1, ensure_ascii=False)
        f.write("\n")
    return gone


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("rooms", nargs="*")
    ap.add_argument("--dry", action="store_true")
    ap.add_argument("--wire", action="store_true")
    a = ap.parse_args()
    if a.wire:
        for g in wire():
            p = f"src/main/resources/data/groidcinematics/structures/toxic/delve/{g}.nbt"
            if os.path.exists(p): os.remove(p)
        sys.exit(0)
    bad = []
    for n in a.rooms or ROOMS:
        try:
            make(n, a.dry); print("ok", n)
        except SystemExit as e:
            print("FAIL", n, str(e).splitlines()[0][:200]); bad.append(n)
        except Exception:
            import traceback; traceback.print_exc(); bad.append(n)
    print("FAILED:", bad)
