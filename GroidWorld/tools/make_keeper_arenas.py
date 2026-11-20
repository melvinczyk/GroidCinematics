"""The Dungeon Guardians' arenas: Zaevorath's lab (the Toxic Caves' keeper room, structures/toxic/delve/zaevorath_lab.nbt) re-blocked in each
other set's own stone, with one change of its own (docs/delve/KEEPERS.md, "Arenas").

    python tools/make_keeper_arenas.py [set ...] [--wire] [--dry]          (from GroidWorld/)

Same cut as the lab: a round dais in a ring moat, under the dome, four doorways. Per set: the rock, bricks, stairs and slabs, trim, glass and lights are
swapped for the set's own (the rock in broad calm patches, never per-block noise), the moat holds the set's fluid, and one feature is set on the dais
(spires, obelisks, masts, standing stones, magnet pylons, ...). `--wire` enters each arena in themes.json as the set's `keeper_room`; then re-run
`python tools/room_meta.py` (RoomMetaTest fails on a stale file).
"""
import hashlib, json, math, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import room_edit

SRC = "toxic/delve/zaevorath_lab"
CX, CZ = 52, 52                       # the dais' middle
THEMES = "src/main/resources/data/groidcinematics/memory/delve/themes.json"
M = "minecraft:"


def h(*a):
    return int(hashlib.md5(repr(a).encode()).hexdigest()[:8], 16) / 0xFFFFFFFF


class Set:
    """One set's blocks. Stairs and slabs name their own block; None makes a full block of the family (the mod has no stairs of it)."""

    def __init__(self, folder, rock, brick, cinder, tiles, scrap, glass, pillar, trim, metal, light, fluid, campfire=M + "campfire",
                 brick_stairs=None, brick_slab=None, rock_stairs=None, rock_slab=None, cinder_stairs=None, trim_stairs=None, trim_slab=None,
                 chiseled=None, hot=None, feature=None, name=""):
        self.__dict__.update(locals())
        del self.__dict__["self"]


def fam(base, stairs=True, slab=True):
    return (base + "_stairs" if stairs else None), (base + "_slab" if slab else None)


SETS = {
    "frozen": Set("frozen/delve", rock=[(M + "packed_ice", 5), (M + "stone_bricks", 2), (M + "blue_ice", 1)], brick=M + "stone_bricks",
                  cinder=M + "packed_ice", tiles="cataclysm:stone_tiles", scrap=M + "stone_bricks", glass=M + "cyan_stained_glass",
                  pillar="cataclysm:stone_pillar", trim=M + "stone_bricks", metal=M + "packed_ice", light=M + "pearlescent_froglight", fluid=M + "water",
                  campfire=M + "soul_campfire", brick_stairs=M + "stone_brick_stairs", brick_slab=M + "stone_brick_slab", rock_stairs=M + "stone_brick_stairs",
                  rock_slab=M + "stone_brick_slab", cinder_stairs=M + "stone_brick_stairs", trim_stairs=M + "stone_brick_stairs", trim_slab=M + "stone_brick_slab",
                  chiseled=M + "chiseled_stone_bricks", hot=M + "blue_ice", feature="spires"),
    "tomb": Set("tomb/delve", rock=[(M + "sandstone", 5), (M + "smooth_sandstone", 2), (M + "cut_sandstone", 1)], brick=M + "cut_sandstone",
                cinder=M + "smooth_sandstone", tiles="cataclysm:polished_sandstone", scrap=M + "terracotta", glass=M + "yellow_stained_glass",
                pillar=M + "chiseled_sandstone", trim=M + "cut_sandstone", metal=M + "chiseled_sandstone", light=M + "ochre_froglight", fluid=M + "lava",
                brick_stairs=M + "sandstone_stairs", brick_slab=M + "cut_sandstone_slab", rock_stairs=M + "sandstone_stairs", rock_slab=M + "sandstone_slab",
                cinder_stairs=M + "smooth_sandstone_stairs", trim_stairs=M + "sandstone_stairs", trim_slab=M + "cut_sandstone_slab",
                chiseled=M + "chiseled_sandstone", hot=M + "magma_block", feature="obelisks"),
    "copper": Set("copper/delve", rock=[(M + "tuff", 5), (M + "deepslate_bricks", 3), (M + "polished_deepslate", 1)], brick=M + "deepslate_bricks",
                  cinder=M + "polished_andesite", tiles=M + "deepslate_tiles", scrap=M + "polished_deepslate", glass=M + "orange_stained_glass",
                  pillar=M + "polished_deepslate", trim=None, metal=None, light=M + "ochre_froglight", fluid=M + "lava",
                  brick_stairs=M + "deepslate_brick_stairs", brick_slab=M + "deepslate_brick_slab", rock_stairs=M + "deepslate_brick_stairs",
                  rock_slab=M + "deepslate_brick_slab", cinder_stairs=M + "polished_andesite_stairs", chiseled=M + "chiseled_deepslate",
                  hot=M + "magma_block", feature="masts"),
    "stone_labyrinth": Set("stone_labyrinth/delve", rock=[(M + "stone", 5), (M + "andesite", 2), (M + "mossy_cobblestone", 1)], brick=M + "stone_bricks",
                           cinder=M + "cobblestone", tiles="dungeonnowloading:stone_tiles", scrap=M + "mossy_stone_bricks", glass=M + "green_stained_glass",
                           pillar="dungeonnowloading:coiling_stone_pillar", trim=M + "stone_bricks", metal=M + "andesite", light=M + "verdant_froglight",
                           fluid=M + "water", brick_stairs=M + "stone_brick_stairs", brick_slab=M + "stone_brick_slab", rock_stairs=M + "andesite_stairs",
                           rock_slab=M + "andesite_slab", cinder_stairs=M + "cobblestone_stairs", trim_stairs=M + "stone_brick_stairs",
                           trim_slab=M + "stone_brick_slab", chiseled=M + "chiseled_stone_bricks", hot=M + "moss_block", feature="stones"),
    "magnetic": Set("magnetic/delve", rock=[("alexscaves:galena", 5), ("alexscaves:galena_bricks", 2), ("alexscaves:packed_galena", 1)],
                    brick="alexscaves:galena_bricks", cinder="alexscaves:scrap_metal_plate", tiles="alexscaves:galena_bricks",
                    scrap="alexscaves:scrap_metal_plate", glass=M + "cyan_stained_glass", pillar="alexscaves:galena_pillar",
                    trim="alexscaves:galena_bricks", metal="alexscaves:scrap_metal_plate", light=M + "pearlescent_froglight", fluid=None,
                    brick_slab="alexscaves:galena_brick_slab", rock_slab="alexscaves:galena_brick_slab", trim_slab="alexscaves:galena_brick_slab",
                    chiseled="alexscaves:galena_bricks", hot="alexscaves:energized_galena_scarlet", feature="pylons"),
    "archaion": Set("archaion/ancient_keep", rock=[(M + "deepslate", 5), (M + "cobbled_deepslate", 2), (M + "tuff", 1), (M + "sculk", 1)],
                    brick=M + "deepslate_bricks", cinder=M + "polished_deepslate", tiles=M + "deepslate_tiles", scrap=M + "cracked_deepslate_bricks",
                    glass=M + "cyan_stained_glass", pillar="groidcinematics:deepslate_pillar", trim=M + "deepslate_bricks", metal=M + "polished_deepslate",
                    light=M + "pearlescent_froglight", fluid=M + "water", campfire=M + "soul_campfire", brick_stairs=M + "deepslate_brick_stairs",
                    brick_slab=M + "deepslate_tile_slab", rock_stairs=M + "cobbled_deepslate_stairs", rock_slab=M + "cobbled_deepslate_slab",
                    cinder_stairs=M + "polished_deepslate_stairs", trim_stairs=M + "deepslate_brick_stairs", trim_slab=M + "deepslate_tile_slab",
                    chiseled=M + "chiseled_deepslate", hot=M + "sculk", feature="columns"),
    "asterion": Set("asterion/delve", rock=[("groidcinematics:asterion_ancient_stone", 5), ("groidcinematics:asterion_ancient_bricks", 2),
                                            ("groidcinematics:asterion_mossy_ancient_stone", 1)],
                    brick="groidcinematics:asterion_ancient_bricks", cinder="groidcinematics:asterion_mazesteel_block",
                    tiles="groidcinematics:asterion_polished_mazesteel", scrap="groidcinematics:asterion_mazesteel_bricks",
                    glass=M + "orange_stained_glass", pillar="groidcinematics:asterion_mazesteel_block", trim="groidcinematics:asterion_mazesteel_bricks",
                    metal="groidcinematics:asterion_mazesteel_block", light=M + "ochre_froglight", fluid=M + "lava",
                    brick_slab="groidcinematics:asterion_ancient_brick_slab", rock_slab="groidcinematics:asterion_ancient_brick_slab",
                    trim_slab="groidcinematics:asterion_mazesteel_slab", chiseled="groidcinematics:asterion_ancient_bricks", hot=M + "magma_block",
                    feature="braziers"),
    "draugr": Set("draugr/delve", rock=[(M + "stone_bricks", 3), (M + "cobbled_deepslate", 3), (M + "packed_ice", 1), (M + "stone", 2)],
                  brick=M + "stone_bricks", cinder=M + "polished_andesite", tiles=M + "stone_bricks", scrap=M + "cracked_stone_bricks",
                  glass=M + "cyan_stained_glass", pillar="cataclysm:stone_pillar", trim=M + "stone_bricks", metal=M + "packed_ice",
                  light=M + "pearlescent_froglight", fluid=M + "blue_ice", campfire=M + "soul_campfire", brick_stairs=M + "stone_brick_stairs",
                  brick_slab=M + "stone_brick_slab", rock_stairs=M + "stone_brick_stairs", rock_slab=M + "stone_brick_slab",
                  cinder_stairs=M + "polished_andesite_stairs", trim_stairs=M + "stone_brick_stairs", trim_slab=M + "stone_brick_slab",
                  chiseled=M + "chiseled_stone_bricks", hot=M + "snow_block", feature="barrows"),
    "dwemer": Set("dwemer/delve", rock=[(M + "tuff", 3), (M + "deepslate_bricks", 3), (M + "polished_deepslate", 1)], brick=M + "deepslate_bricks",
                  cinder=M + "polished_andesite", tiles=M + "deepslate_tiles", scrap=M + "polished_deepslate", glass=M + "orange_stained_glass",
                  pillar=M + "polished_deepslate", trim=None, metal=None, light=M + "ochre_froglight", fluid=M + "lava",
                  brick_stairs=M + "deepslate_brick_stairs", brick_slab=M + "deepslate_brick_slab", rock_stairs=M + "deepslate_brick_stairs",
                  rock_slab=M + "deepslate_brick_slab", cinder_stairs=M + "polished_andesite_stairs", chiseled=M + "chiseled_deepslate",
                  hot=M + "magma_block", feature="stacks"),
    "sanctum": Set("sanctum/delve", rock=[("netherexp:soul_slate_bricks", 5), ("netherexp:cracked_soul_slate_bricks", 3), ("netherexp:pale_soul_slate", 1)],
                   brick="netherexp:soul_slate_bricks", cinder="netherexp:soul_slate_tiles", tiles="netherexp:soul_slate_tiles",
                   scrap="netherexp:cracked_soul_slate_bricks", glass=M + "cyan_stained_glass", pillar="netherexp:soul_slate_brick_pillar",
                   trim="netherexp:etched_soul_slate_bricks", metal="netherexp:gilded_basalt_bricks", light=M + "pearlescent_froglight", fluid=M + "lava",
                   campfire=M + "soul_campfire", brick_slab="netherexp:soul_slate_tile_slab", rock_slab="netherexp:soul_slate_tile_slab",
                   trim_slab="netherexp:soul_slate_tile_slab", chiseled="netherexp:chiseled_soul_slate_tiles", hot="netherexp:soul_magma_block",
                   feature="candles"),
}
for s, v in SETS.items(): v.name = s


def noise(x, y, z, cell=9.0):
    """Smooth 3D value noise 0..1 (trilinear over a hashed lattice): broad organic patches, no grid squares."""
    fx, fy, fz = x / cell, y / cell, z / cell
    ix, iy, iz = math.floor(fx), math.floor(fy), math.floor(fz)
    tx, ty, tz = fx - ix, fy - iy, fz - iz
    tx, ty, tz = tx * tx * (3 - 2 * tx), ty * ty * (3 - 2 * ty), tz * tz * (3 - 2 * tz)
    def c(a, b, d): return h(ix + a, iy + b, iz + d, 77)
    def l(a, b, t): return a + (b - a) * t
    return l(l(l(c(0, 0, 0), c(1, 0, 0), tx), l(c(0, 1, 0), c(1, 1, 0), tx), ty), l(l(c(0, 0, 1), c(1, 0, 1), tx), l(c(0, 1, 1), c(1, 1, 1), tx), ty), tz)


def pick(opts, x, y, z, cell=9.0):
    """A block of a weighted list in broad calm patches (smooth noise thresholds), not per block and not in grid squares."""
    t = sum(w for _, w in opts)
    r = min(0.999, max(0.0, (noise(x, y, z, cell) - 0.2) / 0.6)) * t
    for b, w in opts:
        r -= w
        if r <= 0: return b
    return opts[-1][0]


def shaped(src_props, target, shape_ok):
    """Props of a stairs/slab kept only when the target is the same shape."""
    return dict(src_props) if shape_ok else {}


def remap(S, n, p, x, y, z):
    """One Toxic arena block in set S's (None: air, False: keep)."""
    ns, sep, b = n.partition(":")
    if not sep: b = n                                                    # the lab stores some blocks without the namespace
    stairs, slab = b.endswith("_stairs"), b.endswith("_slab")
    keep = lambda t: (t, dict(p) if (stairs or slab) and t and (t.endswith("_stairs") or t.endswith("_slab")) else {})
    if b == "radrock" or b == "cobbled_deepslate" or b == "tuff": return pick(S.rock, x, y, z), {}
    if b == "acidic_radrock": return S.hot or pick(S.rock, x, y, z), {}
    if b == "acid": return (S.fluid, {}) if S.fluid else (M + "air", {})
    if b == "radrock_bricks": return S.brick, {}
    if b == "radrock_brick_stairs": return keep(S.brick_stairs) if S.brick_stairs else (S.brick, {})
    if b == "radrock_brick_slab": return keep(S.brick_slab) if S.brick_slab else (S.brick, {})
    if b == "radrock_stairs": return keep(S.rock_stairs) if S.rock_stairs else (S.rock[0][0], {})
    if b == "radrock_slab": return keep(S.rock_slab) if S.rock_slab else (S.rock[0][0], {})
    if b == "radrock_chiseled": return S.chiseled or S.brick, {}
    if b == "cinder_block": return S.cinder, {}
    if b == "cinder_block_stairs": return keep(S.cinder_stairs) if S.cinder_stairs else (S.cinder, {})
    if b == "stone_tiles": return S.tiles, {}
    if b in ("rusty_scrap_metal",): return S.scrap, {}
    if b == "rusty_scrap_metal_plate": return S.scrap, {}
    if b in ("lime_stained_glass", "orange_stained_glass", "glass"): return S.glass, {}
    if b == "blackstone_pillar": return S.pillar, {}
    if b in ("ochre_froglight", "carmine_froglight"): return S.light, {}               # the froglight family only: the lamps and lanterns keep their block (the checker walks through "light" blocks)
    if b == "campfire": return S.campfire, dict(p)
    if b == "glow_lichen" or b == "calcite": return None
    if b.startswith(("dead_tube_coral",)): return pick(S.rock, x, y, z), {}
    if "copper" in b and b.startswith(("waxed", "exposed", "weathered", "oxidized", "cut", "copper")) and b != "lightning_rod":
        if S.metal is None and S.trim is None: return False                    # the copper and brass sets keep it
        if stairs: return keep(S.trim_stairs) if S.trim_stairs else (S.trim, {})
        if slab: return keep(S.trim_slab) if S.trim_slab else (S.trim, {})
        return (S.trim if "cut" in b else S.metal), {}
    if b in ("light_gray_concrete", "white_concrete", "cyan_concrete", "gray_concrete", "lime_concrete", "mud"): return pick(S.rock, x, y, z), {}
    return False


def floor_at(R, x, z):
    """The dais' standing height at (x, z): the top solid block with air above it, between y 18 and 23, else None."""
    for y in range(23, 17, -1):
        a = R.b.get((x, y, z)); up = R.b.get((x, y + 1, z))
        if a and "air" not in a[0] and (up is None or "air" in up[0]): return y
    return None


def column(R, x, z, h, block, cap=None, wide=1):
    y0 = floor_at(R, x, z)
    if y0 is None: return False
    for dx in range(-(wide // 2), wide // 2 + 1):
        for dz in range(-(wide // 2), wide // 2 + 1):
            for k in range(1, h + 1):
                R.b[(x + dx, y0 + k, z + dz)] = (block, {})
    if cap: R.b[(x, y0 + h + 1, z)] = (cap, {})
    return y0


def ring(n, r, off=0.0):
    for i in range(n):
        a = off + 2 * math.pi * i / n
        yield CX + round(r * math.cos(a)), CZ + round(r * math.sin(a))


def slots(n=8, r=21.5, spread=26.0):
    """Places for features: two either side of each of the four axes, `spread` degrees off it. They keep clear of the doorway lanes and of the middle
    31 x 31 square (the arena's measured `clear`, which the keeper's body and moves were fitted to)."""
    out = []
    for k in range(4):
        for sgn in (1, -1):
            a = math.radians(90 * k + sgn * spread)
            out.append((CX + round(r * math.cos(a)), CZ + round(r * math.sin(a))))
    return out[:n] if n >= 8 else out[::8 // n][:n]


def feature(R, S):
    """The set's one change on the dais."""
    f = S.feature
    P = slots()
    if f == "spires":                                                          # ice spires round the dais: icicles on the rim
        for x, z in P:
            y = column(R, x, z, 7, M + "packed_ice", M + "blue_ice", wide=3)
            if y: R.b[(x, y + 9, z)] = ("cataclysm:pointed_icicle", {"thickness": "tip", "vertical_direction": "up", "waterlogged": "false"})
    elif f == "obelisks":                                                      # four sandstone obelisks, a froglight on each
        for x, z in slots(4): column(R, x, z, 9, M + "chiseled_sandstone", S.light, wide=3)
    elif f == "masts":                                                         # eight rod masts: the Rod Storm's anchors
        for x, z in P:
            y = column(R, x, z, 10, M + "waxed_cut_copper", M + "waxed_copper_block", wide=1)
            if y: R.b[(x, y + 12, z)] = (M + "lightning_rod", {"facing": "up", "powered": "false", "waterlogged": "false"})
    elif f == "stones":                                                        # mossy standing stones of uneven height
        for i, (x, z) in enumerate(P): column(R, x, z, 3 + int(h(i, 9) * 4), M + "mossy_cobblestone", M + "moss_block", wide=1 + 2 * (i % 2))
    elif f == "pylons":                                                        # a scarlet and an azure pole, facing each other across the dais
        column(R, P[0][0], P[0][1], 11, "alexscaves:block_of_azure_neodymium", "alexscaves:azure_magnet", wide=3)
        column(R, P[5][0], P[5][1], 11, "alexscaves:block_of_scarlet_neodymium", "alexscaves:scarlet_magnet", wide=3)
        column(R, P[3][0], P[3][1], 6, "alexscaves:galena_pillar", None, wide=3)
        column(R, P[6][0], P[6][1], 6, "alexscaves:galena_pillar", None, wide=3)
    elif f == "columns":                                                       # six deepslate columns, each with a soul lantern
        for x, z in slots(8)[:6]:
            y = column(R, x, z, 8, "groidcinematics:deepslate_pillar", M + "polished_deepslate", wide=3)
            if y: R.b[(x, y + 10, z)] = (M + "soul_lantern", {"hanging": "false"})
    elif f == "braziers":                                                      # four bronze braziers on tall plinths
        for x, z in slots(4):
            y = column(R, x, z, 4, "groidcinematics:asterion_mazesteel_block", "groidcinematics:asterion_mazesteel_bricks", wide=3)
            if y: R.b[(x, y + 6, z)] = ("groidcinematics:asterion_greek_fire_lantern", {})
    elif f == "barrows":                                                       # barrow stones: rimed standing slabs
        for i, (x, z) in enumerate(slots(8)[:6]): column(R, x, z, 6 + i % 3, M + "stone_bricks", M + "packed_ice", wide=3)
    elif f == "stacks":                                                        # two steam stacks, copper
        for x, z in (P[0], P[5]): column(R, x, z, 12, M + "waxed_cut_copper", M + "waxed_exposed_copper", wide=3)
    elif f == "candles":                                                       # candle posts round the dais
        for x, z in P:
            y = column(R, x, z, 5, "netherexp:soul_slate_brick_pillar", None, wide=1)
            if y: R.b[(x, y + 7, z)] = (M + "soul_lantern", {"hanging": "false"})


def make(sid, dry=False):
    S = SETS[sid]
    R = room_edit.load(SRC)
    changed = 0
    for q in list(R.b):
        n, p = R.b[q]
        if "air" in n or n.endswith("jigsaw"): continue
        r = remap(S, n, p, *q)
        if r is False: continue
        changed += 1
        if r is None: del R.b[q]; R.nbt.pop(q, None)
        else:
            R.b[q] = r
            if r[0] != n: R.nbt.pop(q, None)
    feature(R, S)
    name = f"{S.folder}/keeper_arena"
    if not dry:
        room_edit.save(R, name)
    print("ok", sid, name, "blocks changed:", changed, "total:", len(R.b))
    return name


def wire(ids):
    data = json.load(open(THEMES, encoding="utf-8"))
    by = {t["id"]: t for t in data["themes"]}
    by["toxic"]["keeper_room"] = "zaevorath_lab"
    for sid in ids:
        S = SETS[sid]
        t = by.get(sid)
        if t is None: print("no theme", sid); continue
        t["rooms"] = [r for r in t["rooms"] if r["id"] != "keeper_arena"]
        t["rooms"].append(dict(id="keeper_arena", template=f"groidcinematics:{S.folder}/keeper_arena", weight=0, max=0, kinds=[]))
        t["keeper_room"] = "keeper_arena"
    with open(THEMES, "w", encoding="utf-8", newline="\n") as f:
        json.dump(data, f, indent=1, ensure_ascii=False)
        f.write("\n")
    print("wired", ids)


if __name__ == "__main__":
    a = [x for x in sys.argv[1:] if not x.startswith("--")]
    ids = a or list(SETS)
    if "--wire" in sys.argv:
        wire(ids)
    else:
        for s in ids: make(s, "--dry" in sys.argv)
