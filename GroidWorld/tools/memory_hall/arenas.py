"""The memory bosses' own arenas, for the bosses whose mods have none (docs/delve/MEMORY_HALL.md; the owner, 2026-11-13: "an area specifically for each
boss"). Each is a round ring in its boss's materials: a patterned floor, a wall with merlons, pillars with lights, the theme's own dressing; lit well
enough to fight in. From GroidWorld/:
    python tools/memory_hall/arenas.py [name ...]      -> src/main/resources/data/groidcinematics/structures/memory/arenas/<name>.nbt
Bosses with an arena of their own mod (Kiln, Carthus, Lothric Castle, Melkor's Keep, the Tree of Light, Asterion's catacombs) do not come here."""
import sys, os, gzip, math, random
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from schem2nbt import w_str, w_val

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources/data/groidcinematics/structures/memory/arenas")
WALL = "[east=low,north=low,south=low,up=true,waterlogged=false,west=low]"


def st(s):
    return s if ":" in s.split("[")[0] else "minecraft:" + s


class A:
    def __init__(self, r, h, seed):
        self.R, self.H, self.S = r, h, 2 * r + 5
        self.c = self.S // 2
        self.b = {}
        self.rnd = random.Random(seed)

    def put(self, x, y, z, s):
        if 0 <= x < self.S and 0 <= z < self.S and 0 <= y < self.H: self.b[(x, y, z)] = st(s)

    def pick(self, mix):
        if isinstance(mix, str): return mix
        pool = [s for s, n in mix for _ in range(n)]
        return self.rnd.choice(pool)

    def save(self, path):
        pidx, palette, bl = {}, [], []
        for (x, y, z), s in sorted(self.b.items()):
            if s == "minecraft:air": continue
            if s not in pidx:
                pidx[s] = len(palette)
                name, _, props = s.partition("[")
                c = {"Name": (8, name)}
                if props: c["Properties"] = (10, {k: (8, v) for k, v in (p.split("=") for p in props.rstrip("]").split(","))})
                palette.append((10, c))
            bl.append((10, {"state": (3, pidx[s]), "pos": (9, [(3, x), (3, y), (3, z)])}))
        root = {"size": (9, [(3, self.S), (3, self.H), (3, self.S)]), "palette": (9, palette), "blocks": (9, bl), "entities": (9, []), "DataVersion": (3, 3465)}
        with gzip.open(path, "wb") as f: f.write(b"\x0a" + w_str("") + w_val(10, root))
        print("saved", os.path.relpath(path), len(bl), "blocks", f"{self.S}x{self.H}x{self.S}")


def first(mix):
    return mix if isinstance(mix, str) else mix[0][0]


def build(t):
    a = A(t.get("r", 24), 26, t["seed"])
    R, c = a.R, a.c
    F = 3                                                              # the floor's top layer
    for x in range(a.S):
        for z in range(a.S):
            d = math.hypot(x - c, z - c)
            if d > R + 2.5: continue
            for y in range(0, F): a.put(x, y, z, a.pick(t["base"]))
            ang = math.degrees(math.atan2(z - c, x - c)) % 45
            spoke = min(ang, 45 - ang) * math.pi / 180 * d < 0.75 and 6 < d < R - 1
            if d <= 4.5: s = a.pick(t["heart"])
            elif abs(d - 9) < 0.6 or abs(d - 17) < 0.6 or spoke: s = a.pick(t["ring"])
            elif d <= R + 0.5: s = a.pick(t["floor"]) if a.rnd.random() < 0.35 else first(t["floor"])
            else: s = a.pick(t["base"])
            a.put(x, F, z, s)
            if R + 0.5 < d <= R + 2.5:                                 # the wall, merlons on top
                top = F + t.get("wall_h", 6)
                for y in range(F + 1, top + 1): a.put(x, y, z, first(t["wall"]) if y <= F + 2 or y == top else a.pick(t["wall"]))   # a plain base course and cornice
                ang = math.degrees(math.atan2(z - c, x - c)) % 360
                if int(ang // 7.5) % 2 == 0: a.put(x, top + 1, z, first(t["wall"]))
                if d <= R + 1.0: a.put(x, F + 1, z, a.pick(t.get("trim", t["wall"])))
    for k in range(8):                                                 # pillars, a light on each
        ang = math.radians(k * 45 + 22.5)
        bx, bz = round(c + math.cos(ang) * (R - 0.5)), round(c + math.sin(ang) * (R - 0.5))      # a buttress against the wall, as tall as it
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1):
                for y in range(F + 1, F + t.get("wall_h", 6) + 2): a.put(bx + dx, y, bz + dz, first(t["pillar"]) if isinstance(t["pillar"], list) else t["pillar"])
        px, pz = round(c + math.cos(ang) * (R - 6)), round(c + math.sin(ang) * (R - 6))
        ph = t.get("pillar_h", 7)
        for dx in (0, 1):
            for dz in (0, 1):
                for y in range(F + 1, F + ph + 1): a.put(px + dx, y, pz + dz, a.pick(t["pillar"]))
                a.put(px + dx, F + ph + 1, pz + dz, a.pick(t["cap"]))
        a.put(px, F + ph + 2, pz, t["top"])
    for k in range(8):                                                 # lights set in the floor
        ang = math.radians(k * 45)
        a.put(round(c + math.cos(ang) * 13), F, round(c + math.sin(ang) * 13), t["floor_light"])
    a.put(c, F, c, t["center"])
    if "dress" in t: t["dress"](a, F)
    return a


def scatter(a, F, n, states, rmin=6, rmax=None, on_floor=True):
    rmax = rmax or a.R - 2
    for _ in range(n):
        ang, r = a.rnd.uniform(0, 2 * math.pi), a.rnd.uniform(rmin, rmax)
        x, z = round(a.c + math.cos(ang) * r), round(a.c + math.sin(ang) * r)
        if (x, F + 1, z) in a.b: continue
        a.put(x, F + 1 if on_floor else F, z, a.pick(states))


def braziers(a, F, block, fire, n=6, r=None):
    r = r or a.R - 8
    for k in range(n):
        ang = math.radians(k * 360 / n)
        x, z = round(a.c + math.cos(ang) * r), round(a.c + math.sin(ang) * r)
        a.put(x, F + 1, z, block)
        a.put(x, F + 2, z, fire)


SCULK_VEIN = "sculk_vein[down=true,east=false,north=false,south=false,up=false,waterlogged=false,west=false]"
THEMES = {
    "copper_foundry": dict(seed=1, base="cut_copper", heart=[("waxed_copper_block", 3), ("waxed_cut_copper", 1)],
        ring="waxed_oxidized_cut_copper", floor=[("waxed_cut_copper", 4), ("waxed_exposed_cut_copper", 3), ("waxed_weathered_cut_copper", 2), ("waxed_oxidized_cut_copper", 1)],
        wall=[("waxed_weathered_copper", 3), ("waxed_oxidized_copper", 2), ("waxed_exposed_copper", 1)], trim="waxed_cut_copper_slab[type=bottom,waterlogged=false]",
        pillar=[("waxed_cut_copper", 2), ("waxed_exposed_cut_copper", 1)], cap="waxed_copper_block", top="lightning_rod[facing=up,powered=false,waterlogged=false]",
        floor_light="shroomlight", center="waxed_oxidized_copper",
        dress=lambda a, F: (braziers(a, F, "waxed_cut_copper", "lantern[hanging=false,waterlogged=false]", 8), scatter(a, F, 10, "lightning_rod[facing=up,powered=false,waterlogged=false]", 14))),
    "marble_temple": dict(seed=2, base="smooth_quartz", heart="chiseled_quartz_block", ring="quartz_bricks", floor=[("polished_diorite", 3), ("calcite", 3), ("smooth_quartz", 2)],
        wall=[("quartz_bricks", 3), ("calcite", 1)], trim="smooth_quartz_slab[type=bottom,waterlogged=false]", pillar="quartz_pillar[axis=y]", cap="chiseled_quartz_block",
        top="white_candle[candles=4,lit=true,waterlogged=false]", floor_light="sea_lantern", center="gold_block",
        dress=lambda a, F: braziers(a, F, "chiseled_quartz_block", "white_candle[candles=3,lit=true,waterlogged=false]", 6)),
    "soul_valley": dict(seed=3, base="soul_soil", heart="soul_soil", ring="polished_basalt[axis=y]", floor=[("soul_soil", 4), ("soul_sand", 2), ("basalt[axis=y]", 1)],
        wall=[("basalt[axis=y]", 3), ("polished_blackstone_bricks", 1)], pillar="bone_block[axis=y]", cap="polished_basalt[axis=y]", top="soul_lantern[hanging=false,waterlogged=false]",
        floor_light="soul_campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]", center="soul_soil",
        dress=lambda a, F: (braziers(a, F, "soul_soil", "soul_fire", 10, a.R - 7), scatter(a, F, 14, [("bone_block[axis=y]", 2), ("bone_block[axis=x]", 1)], 8))),
    "deep_dark": dict(seed=4, base="deepslate", heart="sculk_catalyst[bloom=false]", ring="reinforced_deepslate", floor=[("sculk", 5), ("deepslate_tiles", 3), ("cobbled_deepslate", 1)],
        wall=[("deepslate_tiles", 3), ("cracked_deepslate_tiles", 1), ("sculk", 1)], pillar=[("deepslate_tiles", 2), ("polished_deepslate", 1)], cap="reinforced_deepslate",
        top="soul_lantern[hanging=false,waterlogged=false]", floor_light="ochre_froglight[axis=y]", center="sculk_catalyst[bloom=false]",
        dress=lambda a, F: (scatter(a, F, 60, SCULK_VEIN, 5), scatter(a, F, 6, "sculk_sensor[power=0,sculk_sensor_phase=inactive,waterlogged=false]", 10),
                            scatter(a, F, 5, "sculk_shrieker[can_summon=false,shrieking=false,waterlogged=false]", 12), braziers(a, F, "polished_deepslate", "soul_lantern[hanging=false,waterlogged=false]", 6))),
    "iron_works": dict(seed=5, base="smooth_stone", heart="iron_block", ring="polished_andesite", floor=[("smooth_stone", 3), ("stone_bricks", 2), ("polished_andesite", 1)],
        wall=[("stone_bricks", 2), ("iron_block", 1)], pillar=[("iron_block", 1), ("smooth_stone", 1)], cap="iron_block", top="lantern[hanging=false,waterlogged=false]",
        floor_light="redstone_lamp[lit=true]", center="iron_block",
        dress=lambda a, F: (braziers(a, F, "iron_block", "chain[axis=y,waterlogged=false]", 8), scatter(a, F, 6, "anvil[facing=north]", 10))),
    "deepslate_ruin": dict(seed=6, base="cobbled_deepslate", heart="chiseled_deepslate", ring="polished_deepslate", floor=[("deepslate_bricks", 3), ("cracked_deepslate_bricks", 2), ("tuff", 1)],
        wall=[("deepslate_bricks", 3), ("cracked_deepslate_bricks", 2), ("air", 1)], pillar=[("deepslate_bricks", 2), ("cracked_deepslate_bricks", 1)], cap="chiseled_deepslate",
        top="yellow_candle[candles=3,lit=true,waterlogged=false]", floor_light="shroomlight", center="chiseled_deepslate",
        dress=lambda a, F: (braziers(a, F, "polished_deepslate", "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]", 6), scatter(a, F, 12, [("cobbled_deepslate", 2), ("tuff", 1)], 10))),
    "frozen_barrow": dict(seed=7, base="packed_ice", heart="blue_ice", ring="polished_diorite", floor=[("snow_block", 3), ("packed_ice", 2), ("mossy_stone_bricks", 1)],
        wall=[("mossy_stone_bricks", 2), ("stone_bricks", 2), ("packed_ice", 1)], pillar=[("spruce_log[axis=y]", 1)], cap="stripped_spruce_log[axis=y]",
        top="soul_lantern[hanging=false,waterlogged=false]", floor_light="sea_lantern", center="blue_ice",
        dress=lambda a, F: (scatter(a, F, 50, "snow[layers=1]", 4), scatter(a, F, 8, "packed_ice", 12), braziers(a, F, "stripped_spruce_log[axis=y]", "soul_campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]", 6))),
    "bone_hollow": dict(seed=8, base="deepslate", heart="sculk", ring="bone_block[axis=y]", floor=[("sculk", 4), ("deepslate_tiles", 2), ("bone_block[axis=y]", 1)],
        wall=[("deepslate_tiles", 2), ("sculk", 1), ("bone_block[axis=y]", 1)], pillar="bone_block[axis=y]", cap="sculk_catalyst[bloom=false]",
        top="soul_lantern[hanging=false,waterlogged=false]", floor_light="verdant_froglight[axis=y]", center="sculk_catalyst[bloom=false]",
        dress=lambda a, F: (scatter(a, F, 50, SCULK_VEIN, 5), scatter(a, F, 10, [("bone_block[axis=y]", 1), ("bone_block[axis=x]", 1), ("bone_block[axis=z]", 1)], 9),
                            braziers(a, F, "bone_block[axis=y]", "soul_lantern[hanging=false,waterlogged=false]", 6))),
    "drowned_court": dict(seed=9, base="dark_prismarine", heart="prismarine_bricks", ring="dark_prismarine", floor=[("prismarine_bricks", 3), ("prismarine", 2), ("dark_prismarine", 1)],
        wall=[("prismarine_bricks", 2), ("dark_prismarine", 1)], pillar="prismarine_bricks", cap="sea_lantern", top="sea_pickle[pickles=4,waterlogged=false]",
        floor_light="sea_lantern", center="conduit[waterlogged=false]",
        dress=lambda a, F: [a.put(x, F, z, "water[level=0]") for x in range(a.S) for z in range(a.S) if abs(math.hypot(x - a.c, z - a.c) - (a.R - 1.5)) < 0.7]),
    "shattered_hour": dict(seed=10, base="calcite", heart="gold_block", ring="amethyst_block", floor=[("calcite", 3), ("smooth_basalt", 2), ("polished_blackstone", 1)],
        wall=[("polished_blackstone_bricks", 2), ("calcite", 1)], pillar=[("polished_blackstone", 1)], cap="gilded_blackstone", top="amethyst_cluster[facing=up,waterlogged=false]",
        floor_light="pearlescent_froglight[axis=y]", center="gold_block",
        dress=lambda a, F: (scatter(a, F, 14, [("amethyst_cluster[facing=up,waterlogged=false]", 2), ("large_amethyst_bud[facing=up,waterlogged=false]", 1)], 8),
                            braziers(a, F, "polished_blackstone", "end_rod[facing=up]", 12, 9))),
    "void_rim": dict(seed=11, r=38, base="obsidian", heart="crying_obsidian", ring="purpur_block", floor=[("end_stone_bricks", 3), ("end_stone", 2), ("obsidian", 1)],
        wall=[("obsidian", 2), ("crying_obsidian", 1)], wall_h=2, pillar="purpur_pillar[axis=y]", cap="purpur_block", pillar_h=9, top="end_rod[facing=up]",
        floor_light="pearlescent_froglight[axis=y]", center="crying_obsidian",
        dress=lambda a, F: braziers(a, F, "obsidian", "end_rod[facing=up]", 16, a.R - 10)),
}

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    for name in (sys.argv[1:] or THEMES):
        build(THEMES[name]).save(os.path.join(OUT, name + ".nbt"))
