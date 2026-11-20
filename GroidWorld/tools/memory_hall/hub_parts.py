"""Parts for the Memory Hub (docs/delve/PROGRESSION.md section 10): the dungeon gate (3 states + rail layers), the boss pedestal, the banner.
Local frame of a part: u across (right when you face the part), y up, d depth INTO the wall (negative = in front). Facing = where the part's front looks.
`place(part, ox, oy, oz, facing)` -> {(x,y,z): state}. Everything here is vanilla (stand-ins for each set's seal block), so it renders and needs no mod."""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

DIRS = ["north", "east", "south", "west"]
def rot_state(st, k):
    """rotate a block state string k quarter turns clockwise (north->east)"""
    if k % 4 == 0 or "[" not in st: return st
    name, _, props = st.partition("[")
    out = []
    for p in props.rstrip("]").split(","):
        a, b = p.split("=")
        if a == "facing" and b in DIRS: b = DIRS[(DIRS.index(b) + k) % 4]
        if a == "axis" and k % 2: b = {"x": "z", "z": "x"}.get(b, b)
        out.append(a + "=" + b)
    return name + "[" + ",".join(out) + "]"
# front looks south in the local frame; world mapping per facing: (x, z) from (u, d)
def world(ox, oz, u, d, facing):
    return {"south": (ox + u, oz - d), "north": (ox - u, oz + d), "east": (ox - d, oz - u), "west": (ox + d, oz + u)}[facing]
TURN = {"south": 0, "west": 1, "north": 2, "east": 3}     # clockwise quarter turns from the south-facing local frame

def place(part, ox, oy, oz, facing):
    out = {}
    for (u, y, d), st in part.items():
        x, z = world(ox, oz, u, d, facing)
        out[(x, oy + y, z)] = rot_state(st, TURN[facing]) if isinstance(st, str) else st
    return out

# ---- the eleven dungeons: wall block, stairs, slab, trim (chiseled), accent, veil colours, banner colours ----
def T(wall, stairs, slab, trim, accent, c1, c2): return dict(wall=wall, stairs=stairs, slab=slab, trim=trim, accent=accent, c1=c1, c2=c2)
THEMES = {
    "frozen":  ("The Frozen Prison", T("smooth_quartz", "smooth_quartz_stairs", "smooth_quartz_slab", "quartz_pillar", "blue_ice", "light_blue", "white")),
    "tomb":    ("The Cursed Tomb", T("cut_sandstone", "sandstone_stairs", "cut_sandstone_slab", "chiseled_sandstone", "gold_block", "yellow", "orange")),
    "stone_labyrinth": ("The Stone Labyrinth", T("stone_bricks", "stone_brick_stairs", "stone_brick_slab", "chiseled_stone_bricks", "mossy_stone_bricks", "gray", "lime")),
    "copper":  ("The Copper Works", T("waxed_oxidized_cut_copper", "waxed_oxidized_cut_copper_stairs", "waxed_oxidized_cut_copper_slab", "waxed_copper_block", "copper_block", "cyan", "orange")),
    "toxic":   ("The Toxic Caves", T("mossy_cobblestone", "mossy_cobblestone_stairs", "mossy_cobblestone_slab", "moss_block", "slime_block", "lime", "green")),
    "magnetic": ("The Magnetic Caves", T("polished_blackstone_bricks", "polished_blackstone_brick_stairs", "polished_blackstone_brick_slab", "chiseled_polished_blackstone", "exposed_copper", "blue", "light_gray")),
    "sanctum": ("The Soul Sanctum", T("deepslate_tiles", "deepslate_tile_stairs", "deepslate_tile_slab", "chiseled_deepslate", "soul_soil", "cyan", "light_blue")),
    "dwemer":  ("The Dwemer Ruin", T("waxed_cut_copper", "waxed_cut_copper_stairs", "waxed_cut_copper_slab", "waxed_chiseled_copper", "gold_block", "brown", "yellow")),
    "draugr":  ("The Draugr Barrow", T("cobblestone", "cobblestone_stairs", "cobblestone_slab", "dark_oak_log", "dark_oak_planks", "gray", "brown")),
    "asterion": ("The Labyrinth of Asterion", T("cut_red_sandstone", "red_sandstone_stairs", "cut_red_sandstone_slab", "chiseled_red_sandstone", "red_terracotta", "red", "orange")),
    "archaion": ("The Ancient Keep", T("deepslate_bricks", "deepslate_brick_stairs", "deepslate_brick_slab", "chiseled_deepslate", "polished_deepslate", "purple", "black")),
}

def gate(theme, state="attuned"):
    """A gate, 9 wide (u -4..4), 10 high, 5 deep. states: locked, open (veiled), attuned. Returns {(u,y,d): state}."""
    th = THEMES[theme][1]; W = th["wall"]; B = {}
    def put(u, y, d, s): B[(u, y, d)] = s if ":" in s.split("[")[0] else "minecraft:" + s
    for u in range(-4, 5):
        for y in range(0, 10):
            for d in range(0, 5): put(u, y, d, W)
    for u in range(-4, 5): put(u, 9, 0, th["slab"] + "[type=top]")                       # a cap course
    for u in (-2, 2):                                                                     # jamb piers of trim stone
        for y in range(0, 5): put(u, y, 0, th["trim"] + ("[axis=y]" if "log" in th["trim"] or "pillar" in th["trim"] else ""))
    for u in range(-3, 4): put(u, 4, 0, th["accent"] if u == 0 else th["slab"] + "[type=top]")
    for u in (-1, 0, 1):                                                                  # the opening: 3 wide, 3 tall, 3 deep, with an arched head
        for y in range(0, 3):
            for d in range(0, 3): put(u, y, d, "air")
    put(-1, 3, 0, th["stairs"] + "[facing=east,half=top]"); put(1, 3, 0, th["stairs"] + "[facing=west,half=top]"); put(0, 3, 0, th["trim"] + ("[axis=y]" if "log" in th["trim"] or "pillar" in th["trim"] else ""))
    for u in (-1, 0, 1):
        for y in range(0, 3): put(u, y, 3, "black_concrete")                                 # the dark back of the recess
    put(0, 0, 1, "stone_pressure_plate")                                                   # the threshold plate: stand on it with an orb
    # plaque: a dark iron frame over the arch (the item frame with the dungeon's name goes in it)
    for u in (-1, 0, 1): put(u, 5, 0, "polished_blackstone_bricks")
    put(0, 5, 0, "polished_blackstone_bricks")
    # the rail (ledge, three braziers, the violet socket)
    for u in range(-3, 4): put(u, 5, -1, th["slab"] + "[type=top]") if abs(u) >= 2 else None
    for u in (-3, 0, 3):
        put(u, 5, -1, W); put(u, 6, -1, "campfire[facing=south,lit=false,signal_fire=false,waterlogged=false]")
    put(0, 8, 0, "obsidian")                                                                # violet flame socket (crying obsidian when mastered)
    put(-1, 8, 0, th["slab"] + "[type=top]"); put(1, 8, 0, th["slab"] + "[type=top]")
    # pilasters at the outer edges, a stepped pediment, tapestry streamers in the set's colours
    for u in (-4, 4):
        for y in range(0, 8): put(u, y, -1, th["trim"] + ("[axis=y]" if "log" in th["trim"] or "pillar" in th["trim"] else ""))
        put(u, 8, -1, th["slab"] + "[type=bottom]")
    for u in (-3, 3):
        for y in range(1, 6): put(u, y, 0, th["c1"] + "_wool")
        put(u, 1, 0, th["c2"] + "_wool"); put(u, 6, 0, "dark_oak_slab[type=bottom]"); put(u, 2, 0, th["c2"] + "_wool") if False else None
    put(-3, 9, 0, th["stairs"] + "[facing=east,half=bottom]"); put(3, 9, 0, th["stairs"] + "[facing=west,half=bottom]")
    # the state: what fills the opening
    if state == "locked":
        for y in range(0, 3):
            for u in (-1, 0, 1): put(u, y, 0, "chain[axis=y]")
        put(0, 1, 1, "iron_bars"); put(-1, 1, 1, "iron_bars"); put(1, 1, 1, "iron_bars")
    elif state == "open":
        for u in (-1, 0, 1):
            for y in range(0, 3): put(u, y, 0, (th["c2"] if u == 0 else th["c1"]) + "_wool")
        put(-1, 2, 1, "lantern[hanging=true]"); put(1, 2, 1, "lantern[hanging=true]"); put(0, 3, 0, th["trim"] + ("[axis=y]" if "log" in th["trim"] or "pillar" in th["trim"] else ""))
    elif state == "attuned":
        put(-1, 2, 1, "soul_lantern[hanging=true]"); put(1, 2, 1, "soul_lantern[hanging=true]")
        for y in range(0, 3): put(0, y, 3, "crying_obsidian")
    return B

def gate_layers(theme):
    """the progress rail as block edits relative to the gate (u, y, d): descent 1-3 braziers lit, mastered, endless ring. applied by the hall code (and the agent test)."""
    L = {"descent": [{(u, 6, -1): "campfire[facing=south,lit=true,signal_fire=false,waterlogged=false]"} for u in (-3, 0, 3)],
         "mastered": {(0, 8, 0): "crying_obsidian", (0, 9, 0): "purple_candle[candles=4,lit=true]"},
         "endless": {}}
    ring = [(-3, 1), (-3, 3), (3, 1), (3, 3), (-1, 4), (1, 4), (-2, 5), (2, 5)]
    for u, y in ring: L["endless"][(u, y, -1)] = "soul_torch" if False else "soul_lantern[hanging=false]"
    return L

# ---- the boss pedestal (an alcove in a gallery wall) ----
GALLERY = {  # wall, stairs, slab, trim, floor inlay (terracotta), banner colour
    "thrones":  ("polished_blackstone_bricks", "polished_blackstone_brick_stairs", "polished_blackstone_brick_slab", "gilded_blackstone", "yellow_terracotta", "yellow"),
    "legends":  ("deepslate_bricks", "deepslate_brick_stairs", "deepslate_brick_slab", "chiseled_deepslate", "magenta_terracotta", "magenta"),
    "bestiary": ("mossy_stone_bricks", "mossy_stone_brick_stairs", "mossy_stone_brick_slab", "chiseled_stone_bricks", "green_terracotta", "green"),
    "wardens":  ("stone_bricks", "stone_brick_stairs", "stone_brick_slab", "chiseled_stone_bricks", "orange_terracotta", "orange"),
    "works":    ("waxed_weathered_cut_copper", "waxed_weathered_cut_copper_stairs", "waxed_weathered_cut_copper_slab", "waxed_chiseled_copper", "light_blue_terracotta", "light_blue"),
    "wild":     ("cobbled_deepslate", "cobbled_deepslate_stairs", "cobbled_deepslate_slab", "polished_deepslate", "lime_terracotta", "lime"),
}
def pedestal(gallery, light="candle"):
    """The pedestal template: 7 wide (u -3..3), 9 high, 6 deep. Plinth 3x3 with the lodestone as the cap (0,1,2); the head floats over it.
    light: 'candle' (unbeaten, cold), 'soul' (beaten), 'violet' (ascended). Four lights at the plinth corners."""
    w, st, sl, tr, inlay, col = GALLERY[gallery]; B = {}
    def put(u, y, d, s): B[(u, y, d)] = s if ":" in s.split("[")[0] else "minecraft:" + s
    for u in range(-3, 4):
        for y in range(0, 9):
            for d in range(0, 6): put(u, y, d, w)
    for u in range(-2, 3):                                                               # the niche: 5 wide, 6 tall, 5 deep, arched
        for y in range(0, 6):
            for d in range(0, 5): put(u, y, d, "air")
    for d in range(0, 5):
        put(-2, 6, d, st + "[facing=east,half=top]"); put(2, 6, d, st + "[facing=west,half=top]")
        for u in (-1, 0, 1): put(u, 6, d, "air")
        put(-2, 5, d, w) if False else None
    for u in (-3, 3):
        for y in range(0, 7): put(u, y, 0, tr + ("[axis=y]" if "pillar" in tr or "log" in tr else ""))
    for u in range(-3, 4): put(u, 7, 0, tr if u in (-3, 0, 3) else sl + "[type=top]")
    put(-1, 6, 0, "air")
    for u in (-1, 0, 1):                                                                 # plinth: 3 x 3 of the polished trim, one high
        for d in range(1, 4): put(u, 0, d, tr + ("[axis=y]" if "pillar" in tr or "log" in tr else ""))
    for u in (-1, 1): put(u, 0, 0, st + "[facing=south,half=bottom]")                    # two foot stairs to the front
    put(0, 0, 0, sl + "[type=bottom]")
    put(0, 1, 2, "lodestone")                                                            # the interactive block stays a lodestone
    lamp = {"candle": "white_candle[candles=1,lit=false]", "soul": "soul_lantern[hanging=false]", "violet": "purple_candle[candles=1,lit=true]"}[light]
    for u, d in ((-1, 1), (1, 1), (-1, 3), (1, 3)): put(u, 1, d, lamp)
    for u in (-2, 2):                                                                    # the boss's colours either side of the head: a streamer
        for y in range(2, 6): put(u, y, 4, col + "_wool")
        put(u, 2, 4, "black_wool")
    put(0, 0, -1, "polished_blackstone_bricks")                                          # the gallery's floor inlay leads in (one block of it here)
    put(-2, 1, 4, "wall_torch[facing=south]") if False else None
    for u in (-1, 0, 1): put(u, 6, 4, sl + "[type=top]")
    return B

def save_structure(path, S, ents=()):
    import gzip
    from schem2nbt import w_str, w_val
    xs = [p[0] for p in S]; ys = [p[1] for p in S]; zs = [p[2] for p in S]
    x0, y0, z0 = min(xs), min(ys), min(zs)
    pidx, palette, bl = {}, [], []
    for (x, y, z), st in S.items():
        if st == "minecraft:air": continue
        if st not in pidx:
            pidx[st] = len(palette); name, _, props = st.partition("[")
            c = {"Name": (8, name)}
            if props: c["Properties"] = (10, {k: (8, v) for k, v in (p.split("=") for p in props.rstrip("]").split(","))})
            palette.append((10, c))
        bl.append((10, {"state": (3, pidx[st]), "pos": (9, [(3, x - x0), (3, y - y0), (3, z - z0)])}))
    root = {"size": (9, [(3, max(xs) - x0 + 1), (3, max(ys) - y0 + 1), (3, max(zs) - z0 + 1)]), "palette": (9, palette), "blocks": (9, bl), "entities": (9, []), "DataVersion": (3, 3465)}
    with gzip.open(path, "wb") as f: f.write(b"\x0a" + w_str("") + w_val(10, root))
