"""The grand rooms that replace the cave ports which did not belong to their set (docs/delve/GRAND_ROOMS.md has the audit and what each room is for).
Engine: tools/grand_caverns.py. Run from GroidWorld/:

    python tools/make_grand_caverns.py [room ...] [--dry]
"""
import argparse, math, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import grand_caverns as GC
from grand_caverns import Cave

AC = "alexscaves:"
NX = "netherexp:"


def ground_remap(ground, swap=None):
    """A source's own dirt and grass become the cave's ground; mods the pack lacks and redstone wiring go; {swap}: block -> block in the set's stone
    (a piece's stone kept in shape: a stair stays a stair)."""
    def f(n, p, x, y, z):
        s = n.split(":")[-1]
        if swap:
            for a, b in swap.items():
                if s == a or s.startswith(a + "_"): return (GC._n(b + s[len(a):]), p)
        ns = n.split(":")[0] if ":" in n else "minecraft"
        if ns in ("structure_gel",) or s in ("redstone_wire", "redstone_wall_torch", "redstone_torch", "tripwire", "tripwire_hook", "spawner", "chest", "trapped_chest", "tnt"): return None
        if s in ("grass_block", "dirt", "coarse_dirt", "podzol", "mycelium", "rooted_dirt", "moss_block"): return (GC._n(ground), {})
        if s in ("grass", "tall_grass", "fern", "large_fern"): return None
        if s == "lava": return None
        return (n, p)
    return f


# ---------------------------------------------------------------------------------------------------------------------------------------
# Toxic Caves: a contaminated cave, not a facility. The ruins are Alex's Caves' own; the works show only as pipe and scaffold run through rock.
def _toxic_dress(c, pipes=True):
    R = c.R

    def growth(cave, x, y, z, f):
        r = cave.rng.random()
        if r < 0.45: cave.R.set(x, y, z, AC + "sulfur_cluster", facing=f)
        elif r < 0.75: cave.R.set(x, y, z, AC + "sulfur_bud_large", facing=f)
        else: cave.R.set(x, y, z, AC + "sulfur_bud_medium", facing=f)
    c.on_walls(140, growth, 1, 14)

    def uranium(cave, x, y, z, f):                          # the only light: ore glowing in the rock
        dx, dz = {"west": (1, 0), "east": (-1, 0), "north": (0, 1), "south": (0, -1)}[f]
        cave.R.set(x + dx, y, z + dz, AC + "radrock_uranium_ore")
    c.on_walls(70, uranium, 2, 18)

    def spill(cave, x, y, z):
        for a in range(-3, 4):
            for b in range(-3, 4):
                if math.hypot(a, b) > 2.6 + cave.rng.random(): continue
                g = cave.h.get((x + a, z + b))
                if g is None or (x + a, z + b) in cave.keep or (x + a, z + b) in cave.fluid: continue
                if cave.R.get(x + a, g, z + b).split(":")[-1] in ("radrock", "gravel", "tuff", "cobbled_deepslate", "moss_block"):
                    cave.R.set(x + a, g, z + b, AC + "acidic_radrock")
        cave.R.set(x, y, z, AC + ("waste_drum" if cave.rng.random() < 0.6 else "unrefined_waste"))
    c.scatter(16, spill, 2)

    def drums(cave, x, y, z):
        cave.R.set(x, y, z, AC + "waste_drum")
        if cave.rng.random() < 0.5 and cave.R.is_air(x + 1, y, z): cave.R.set(x + 1, y, z, AC + "metal_barrel")
    c.scatter(10, drums, 1)

    if pipes:
        def pipe_run(cave):                                 # pipes laid along the rock at head height, in and out of the wall: the works' veins
            R = cave.R
            for z0 in range(8, cave.D - 8, 23):
                y = None
                for x in range(4, cave.W - 4):
                    g = cave.h.get((x, z0))
                    if g is None: y = None; continue
                    y = y or g + 5
                    if y <= g + 2: y = g + 4
                    if R.is_air(x, y, z0) and R.is_air(x, y - 1, z0) and (x, z0) not in cave.keep and not R._near_door(x, z0):
                        touching = any(not R.is_air(x, y, z0 + b) for b in (-1, 1)) or not R.is_air(x, y + 1, z0)
                        if touching: R.set(x, y, z0, "lightning_rod", facing="east")
        c.after.append(pipe_run)

    def drips(cave, x, y, z):
        n = cave.rng.randint(1, 3)
        for i in range(n):
            if not cave.R.is_air(x, y - i, z): return
        for i in range(n): cave.R.set(x, y - i, z, AC + "radrock_wall" if i < n - 1 else AC + "sulfur_bud_small", **({} if i < n - 1 else {"facing": "down"}))
    c.hung(90, drips)


def fumes(c, x, z, r=4):
    """A vent in the ground breathing poison: the hazard marker and its vent block."""
    def go(cave):
        g = cave.h[(x, z)]
        cave.R.set(x, g, z, AC + "geothermal_vent")
    c.after.append(go)
    c.hazard(x, z, "fumes", r)


def acid_sump(dry=False):
    """A sunken acid lake under a dome of radrock, a ruined pre-war block on a terrace over it (Alex's Caves' toxic_ruins_11), a quonset hut on a
    mound across the water (toxic_ruins_7), a pump house on the overlook along the north wall (toxic_ruins_9), the old scaffold catwalk
    across the acid joining them, fume vents on the shore, a drum cache hidden inside the mound."""
    c = Cave("toxic", 103, 97, 50, seed=4101, G=6)
    G = c.G
    c.basin(56, 58, 26, 20, 4, AC + "acid")
    c.plateau(22, 30, 15, 14, G + 7)                         # the west terrace
    c.rect(56, 5, 96, 24, G + 13)                            # the overlook along the north wall
    c.plateau(84, 76, 11, 12, G + 6)                         # the south-east mound
    c.hill(20, 76, 13, 4)
    c.hill(58, 88, 9, 3)
    c.relief()
    rm = ground_remap(AC + "radrock")
    c.ramp([(34, 50, G), (30, 43, G + 7)], 4)                       # up onto the west terrace
    c.ramp([(30, 45, G + 1), (44, 40, G + 4), (54, 31, G + 9), (58, 25, G + 13)], 4)   # the long climb to the overlook
    c.ramp([(70, 82, G), (77, 79, G + 6)], 4)                       # onto the mound
    c.door("west", 60)
    c.door("east", 48)
    c.door("north", 76)                                             # opens on the overlook: the room is first seen from above
    c.door("south", 34)

    def catwalk(cave):                                              # scaffold over the acid, west terrace to the mound
        y = G + 6
        GC.B.deck_line(cave.R, 36, 41, 79, 41, y, 3, AC + "rusty_scrap_metal_plate", rail=AC + "rusty_rebar", legs=6, leg=(AC + "rusty_scaffolding", {"bottom": "false"}))
        GC.B.deck_line(cave.R, 77, 41, 77, 68, y, 3, AC + "rusty_scrap_metal_plate", rail=AC + "rusty_rebar", legs=6, leg=(AC + "rusty_scaffolding", {"bottom": "false"}))
        for x in range(44, 50):                                     # rusted through in the middle: a gap to jump or go round
            for w in range(3):
                if x in (46, 47): cave.R.air(x, y, 41 + w)
        cave.R.set(46, y, 40, AC + "rusty_scrap_metal_plate"); cave.R.set(47, y, 40, AC + "rusty_scrap_metal_plate")
    c.after.append(catwalk)
    c.find(78, 55, "common", y=G + 7)                               # on the catwalk's corner landing
    c.find(64, 12, "uncommon")                                      # the overlook, past the pump house
    c.grotto(85, 75, 7, 7, "west", tier="rare", dress=lambda cv, cx, cz, w, d, fy: [cv.R.set(cx - 2, fy + 1, cz - 2, AC + "waste_drum"), cv.R.set(cx + 2, fy + 1, cz + 2, AC + "metal_barrel")])
    fumes(c, 40, 66); fumes(c, 70, 44); fumes(c, 30, 82, 3)
    c.columns(4, 2, 3, avoid=[(56, 58)])
    _toxic_dress(c)
    c.lair(14, 22, "special", 9)                                    # behind the ruined block on the west terrace: something nests in the drums
    c.camp(20, 88, "lightning_rod", [AC + "waste_drum", AC + "rusty_scrap_metal", "iron_bars"])  # the last survey party, by the south shore
    TX = [(AC + "radrock", 3), (AC + "rusty_scrap_metal_plate", 2), (AC + "radrock_wall", 1)]
    ruin_hall(c, 12, 24, 14, 12, 7, TX, AC + "rusty_scrap_metal_plate", "uncommon", "e")
    ruin_hall(c, 78, 70, 14, 12, 7, TX, AC + "rusty_scrap_metal_plate", "common", "s")
    ruin_hall(c, 58, 7, 12, 10, 7, TX, AC + "rusty_scrap_metal_plate", None, "s")
    colonnade(c, 30, 88, 74, 88, 6, 7, AC + "galena_pillar" if False else AC + "rusty_rebar", AC + "rusty_scrap_metal")
    tower(c, 84, 52, 4, 13, TX, AC + "rusty_scrap_metal_plate", "uncommon")
    return GC.finish(c, "acid_sump", dry=dry)


def fallout_crater(dry=False):
    """A crater blown into the cave floor, acid pooled at its bottom; the ruins stand round its rim at three heights (Alex's Caves' toxic_ruins_10, _8,
    _6, the radrock chimney _2), a rusted scaffold climbs from the crater floor to the east ruin, a store hidden under the north-west terrace."""
    c = Cave("toxic", 97, 93, 48, seed=4202, G=8)
    G = c.G
    c.basin(48, 50, 22, 19, 7, AC + "acid", surface=G - 4)
    c.plateau(20, 20, 13, 12, G + 9)
    c.plateau(80, 46, 10, 13, G + 5)
    c.rect(4, 56, 18, 88, G + 11)                                    # the west overlook
    c.hill(52, 82, 12, 3)
    c.relief()
    rm = ground_remap(AC + "radrock")
    c.site("ac/toxic_ruins_10.nbt", 21, 20, G + 9, remap=rm)
    c.site("ac/toxic_ruins_8.nbt", 81, 46, G + 5, rot=3, remap=rm)
    c.site("ac/toxic_ruins_6.nbt", 10, 72, G + 11, remap=rm)
    c.site("ac/toxic_ruins_2.nbt", 54, 83, G + 3, pad=1, remap=rm)
    c.ramp([(36, 34, G), (30, 29, G + 5), (24, 32, G + 9)], 4)
    c.ramp([(64, 64, G), (73, 58, G + 5)], 4)
    c.ramp([(26, 60, G), (22, 52, G + 3), (16, 52, G + 7), (12, 56, G + 11)], 4)
    c.ramp([(42, 50, G - 4), (32, 50, G)], 3)                        # down into the crater
    c.door("north", 60); c.door("south", 30); c.door("east", 20); c.door("west", 40)

    def scaffold_climb(cave):
        for y in range(G - 3, G + 6):
            cave.R.set(70, y, 46, AC + "rusty_scaffolding", bottom="false")
        GC.B.deck_line(cave.R, 70, 45, 72, 45, G + 5, 3, AC + "rusty_scrap_metal_plate", rail=AC + "rusty_rebar")
    c.after.append(scaffold_climb)
    c.find(48, 50, "uncommon", y=None)                               # the crater's floor, by the acid
    c.find(8, 62, "common")
    c.grotto(18, 18, 7, 6, "south", tier="rare", dress=lambda cv, cx, cz, w, d, fy: cv.R.set(cx, fy + 1, cz + 2, AC + "waste_drum"))
    fumes(c, 46, 66); fumes(c, 60, 36); fumes(c, 34, 72, 3)
    c.columns(3, 2, 3, avoid=[(48, 50)])
    _toxic_dress(c)
    c.lair(88, 40, "rare", 8)                                       # the east ruin's back yard
    c.camp(56, 30, "lightning_rod", [AC + "waste_drum", AC + "rusty_scrap_metal"], tier="common")   # on the crater's lip, looking in
    return GC.finish(c, "fallout_crater", dry=dry)


# ---------------------------------------------------------------------------------------------------------------------------------------
# The Soul Sanctum: Jaden's Nether Expansion's own soul valley, its fossils, chapel, braziers and street lamps, and the blocks the set never used.
def _sanctum_dress(c):
    def plant(cave, x, y, z):
        r = cave.rng.random()
        n = NX + ("soul_swirls" if r < 0.4 else "sorroweed" if r < 0.6 else "soul_torchflower" if r < 0.7 else "nightspores" if r < 0.85 else "bone_rod")
        if cave.R.get(x, y - 1, z).split(":")[-1] in ("soul_soil", "soul_sand"): cave.R.set(x, y, z, n)
    c.scatter(160, plant, 0)

    def bones(cave, x, y, z):
        for a in range(-1, 2):
            for b in range(-1, 2):
                if cave.rng.random() < 0.55 and cave.R.is_air(x + a, y, z + b) and not cave.R.is_air(x + a, y - 1, z + b):
                    cave.R.set(x + a, y, z + b, NX + ("stacked_bone_slab" if cave.rng.random() < 0.6 else "stacked_bones"), **({"type": "bottom"} if True else {}))
        cave.R.set(x, y, z, NX + "wither_bone_block", axis="y")
    c.scatter(9, bones, 2)

    def fire(cave, x, y, z):
        cave.R.set(x, y - 1, z, "soul_soil"); cave.R.set(x, y, z, "soul_fire")
    c.scatter(14, fire, 1)

    def vines(cave, x, y, z):
        n = cave.rng.randint(3, 8)
        for i in range(n):
            if not cave.R.is_air(x, y - i, z): return
        for i in range(n): cave.R.set(x, y - i, z, NX + ("twilight_vines_plant" if i < n - 1 else "twilight_vines"))
    c.hung(120, vines)

    def lantern(cave, x, y, z):
        n = cave.rng.randint(2, 6)
        for i in range(n - 1): cave.R.set(x, y - i, z, "chain", axis="y")
        cave.R.set(x, y - n + 1, z, NX + ("ancient_lantern" if cave.rng.random() < 0.5 else "soul_pyrite_lantern"), hanging="true")
    c.hung(26, lantern)

    def gargoyle(cave, x, y, z, f):
        dx, dz = {"west": (1, 0), "east": (-1, 0), "north": (0, 1), "south": (0, -1)}[f]
        if cave.R.is_air(x, y - 1, z):
            cave.R.set(x, y - 1, z, NX + "soul_slate_brick_slab", type="top")
        st = cave.rng.choice(["ghoul", "ossified", "occult", "sealed", "wretched", "cirripedia", "phase", "trample"])
        cave.R.set(x, y, z, NX + st + "_gargoyle_statue", facing={"west": "east", "east": "west", "north": "south", "south": "north"}[f])
    c.on_walls(12, gargoyle, 3, 7)

    def glow(cave, x, y, z, f):
        dx, dz = {"west": (1, 0), "east": (-1, 0), "north": (0, 1), "south": (0, -1)}[f]
        cave.R.set(x + dx, y, z + dz, NX + ("shroomnight" if cave.rng.random() < 0.5 else "soul_magma_block"))
    c.on_walls(60, glow, 2, 20)


SAN_ROCK = [("blackstone", 4), (NX + "soul_slate", 3), ("basalt", 2)]
SAN_GROUND = [("soul_soil", 5), ("soul_sand", 2), (NX + "soul_path", 1)]


def lamp_posts(c, pts):
    def go(cave):
        for x, z in pts:
            g = cave.h[(x, z)]
            GC.DP.stamp(cave.R, os.path.join(GC.REFS, "netherexp/street/lamp_post.nbt"), x, g + 1, z)
    c.after.append(go)


def ossuary_hollow(dry=False):
    """A soul-sand valley under a vault of soul slate: a great beast's ribcage on a rise in the middle with the diggers' camp under it (Nether
    Expansion's mega fossil camp), bones half sunk in the sand round it, a pool of ectoplasm, the sanctum's chapel on a terrace up a lamp-lit ramp,
    a fortified brazier on the north overlook, a reliquary hidden in the chapel's terrace."""
    c = Cave("sanctum", 105, 97, 52, seed=5301, G=6, rock=SAN_ROCK, ground=SAN_GROUND, stairs=NX + "soul_slate_stairs", slab=NX + "soul_slate_slab")
    G = c.G
    c.plateau(52, 50, 15, 14, G + 4)
    c.plateau(18, 64, 14, 15, G + 12)
    c.rect(58, 5, 98, 20, G + 9)
    c.basin(82, 72, 14, 12, 3, NX + "ectoplasm")
    c.hill(28, 22, 12, 4); c.hill(60, 86, 11, 3)
    c.relief()
    rm = ground_remap("soul_soil")
    c.ramp([(52, 68, G), (52, 61, G + 4)], 4); c.ramp([(36, 50, G), (40, 50, G + 4)], 4)
    c.ramp([(46, 74, G), (36, 76, G + 6), (30, 76, G + 9), (28, 70, G + 12)], 4)
    c.ramp([(66, 34, G), (70, 26, G + 5), (72, 21, G + 9)], 4)
    c.door("west", 30); c.door("east", 40); c.door("south", 74); c.door("north", 30)
    c.find(52, 46, "uncommon", y=None)                                # under the ribs
    c.find(94, 14, "common")
    c.grotto(14, 64, 7, 7, "south", tier="special",
             dress=lambda cv, cx, cz, w, d, fy: [cv.R.set(cx + a, fy + 1, cz - 2, NX + "ancient_candle", candles="3", lit="true") for a in (-2, 2)])
    c.hazard(82, 72, "soulfire", 6)
    c.columns(4, 2, 3, avoid=[(52, 50)])
    _sanctum_dress(c)
    c.lair(60, 88, "rare", 8)                                       # among the half-sunk bones by the south hill
    c.camp(86, 30, NX + "ancient_candle", [NX + "stacked_bones", NX + "wither_bone_block"])   # a pilgrim who did not reach the chapel
    SX = [(NX + "soul_slate_bricks", 4), ("polished_blackstone_bricks", 2), ("blackstone", 1)]
    ruin_hall(c, 12, 58, 16, 14, 8, SX, "polished_blackstone", "uncommon", "e")
    ruin_hall(c, 76, 14, 14, 12, 8, SX, "polished_blackstone", "common", "s")
    ruin_hall(c, 40, 84, 14, 10, 7, SX, "polished_blackstone", "rare", "s")
    colonnade(c, 24, 50, 84, 50, 6, 9, "polished_blackstone_wall", "soul_lantern")
    tower(c, 52, 50, 5, 14, SX, "polished_blackstone", "uncommon")
    return GC.finish(c, "ossuary_hollow", dry=dry)


def brazier_terraces(dry=False):
    """Three terraces stepping up the cavern like a ruined quarter of the city, each held by a fortified brazier tower (the mod's roof braziers and
    its staircase brazier house), the devil's bluff on the lowest, ectoplasm in the cut between them, a bridge of soul slate over it, a cache
    sealed behind the top terrace's wall."""
    c = Cave("sanctum", 99, 101, 56, seed=5402, G=6, rock=SAN_ROCK, ground=SAN_GROUND, stairs=NX + "soul_slate_stairs", slab=NX + "soul_slate_slab")
    G = c.G
    c.rect(6, 6, 92, 34, G + 14)                                     # the top terrace (north)
    c.rect(6, 42, 60, 64, G + 7)                                     # the middle terrace
    c.basin(76, 58, 15, 14, 4, NX + "ectoplasm")
    c.hill(30, 86, 13, 3)
    c.relief()
    rm = ground_remap("soul_soil")
    c.ramp([(14, 80, G), (12, 71, G + 7)], 4)
    c.ramp([(52, 68, G + 7), (52, 58, G + 7)], 3)
    c.ramp([(44, 40, G + 7), (44, 36, G + 11), (48, 35, G + 14)], 3)
    c.ramp([(88, 80, G), (90, 60, G + 7), (90, 44, G + 14)], 4)
    c.door("south", 50); c.door("west", 52); c.door("east", 20); c.door("north", 46)

    def bridge(cave):
        GC.B.deck_line(cave.R, 58, 52, 88, 52, G + 7, 3, NX + "soul_slate_tiles", rail=NX + "soul_slate_tile_wall", legs=5, leg=(NX + "soul_slate_brick_pillar", {"axis": "y"}))
    c.after.append(bridge)
    c.find(72, 53, "uncommon", y=G + 8)                              # the middle of the bridge, over the ectoplasm
    c.find(8, 10, "common")
    c.grotto(60, 26, 7, 7, "south", tier="rare")
    c.hazard(76, 58, "soulfire", 6)
    c.columns(3, 2, 3)
    _sanctum_dress(c)
    c.lair(86, 12, "special", 9)                                    # the top terrace's far end, past the brazier fort
    c.camp(20, 50, NX + "ancient_candle", [NX + "stacked_bones", "soul_lantern"], tier="common")
    SX = [(NX + "soul_slate_bricks", 4), ("polished_blackstone_bricks", 2), ("blackstone", 1)]
    ruin_hall(c, 14, 14, 16, 12, 8, SX, "polished_blackstone", "uncommon", "e")
    ruin_hall(c, 66, 14, 16, 12, 8, SX, "polished_blackstone", "common", "s")
    ruin_hall(c, 40, 74, 16, 12, 8, SX, "polished_blackstone", "rare", "s")
    colonnade(c, 10, 62, 90, 62, 6, 9, "polished_blackstone_wall", "soul_lantern")
    return GC.finish(c, "brazier_terraces", dry=dry)


# ---------------------------------------------------------------------------------------------------------------------------------------
# Magnetic Caves: Alex's Caves' magnetic ruins on islands of galena; the field shows in hanging rock and neodymium.
def _magnetic_dress(c):
    def crystal(cave, x, y, z, f):
        col = "scarlet" if x < cave.W // 2 else "azure"
        dx, dz = {"west": (1, 0), "east": (-1, 0), "north": (0, 1), "south": (0, -1)}[f]
        cave.R.set(x + dx, y, z + dz, AC + col + "_neodymium_node", facing=f)
    c.on_walls(50, crystal, 2, 18)

    def lamp(cave, x, y, z, f):
        dx, dz = {"west": (1, 0), "east": (-1, 0), "north": (0, 1), "south": (0, -1)}[f]
        cave.R.set(x + dx, y, z + dz, AC + "energized_galena_neutral")
    c.on_walls(50, lamp, 2, 18)

    def floating(cave, x, y, z):                       # rock held in the air by the field
        top = y + cave.rng.randint(5, 10)
        r = cave.rng.uniform(1.2, 2.6)
        for a in range(-3, 4):
            for b in range(-3, 4):
                for u in range(-2, 3):
                    if math.hypot(a, b, u * 1.4) <= r and cave.R.is_air(x + a, top + u, z + b) and top + u < cave.ceil.get((x + a, z + b), 0) - 2:
                        cave.R.set(x + a, top + u, z + b, AC + ("galena" if cave.rng.random() < 0.8 else "galena_iron_ore"))
    c.scatter(14, floating, 3)

    def spire(cave, x, y, z):
        for i in range(cave.rng.randint(2, 4)): cave.R.set(x, y + i, z, AC + "galena_spire") if False else cave.R.set(x, y + i, z, AC + "galena_pillar", axis="y")
    c.scatter(18, spire, 1)


def lodestone_chasm(dry=False):
    """A chasm splits the cavern; the ruins of the field's old works stand on terraces either side (Alex's Caves' magnetic_ruins_5, _6, _7, _8),
    joined by two scrap bridges, rock floats over the drop, a sunken floor at the chasm's south end, a cache inside the east terrace."""
    c = Cave("magnetic", 101, 99, 54, seed=6101, G=12)
    G = c.G
    for z in range(4, 95):                                           # the chasm, north to south, its floor 9 down
        for x in range(44, 58):
            if c.interior(x, z):
                d = abs(x - 51) / 7.0
                c.h[(x, z)] = G - int(round(9 * (1 - d * d)))
                c.soft.discard((x, z))
    c.plateau(20, 26, 14, 14, G + 6)
    c.plateau(80, 30, 13, 15, G + 8)
    c.plateau(78, 76, 12, 11, G + 3)
    c.hill(20, 76, 12, 3)
    c.relief()
    rm = ground_remap(AC + "galena")
    c.ramp([(30, 44, G), (24, 39, G + 6)], 4)
    c.ramp([(66, 54, G), (72, 48, G + 4), (76, 45, G + 8)], 4)
    c.ramp([(66, 72, G), (70, 74, G + 3)], 4)
    c.ramp([(38, 88, G), (44, 92, G - 5), (51, 92, G - 9)], 3)          # down into the chasm at its south end
    c.door("west", 50); c.door("east", 56); c.door("north", 20); c.door("south", 80)

    def bridges(cave):
        GC.B.deck_line(cave.R, 40, 34, 64, 34, G + 6, 3, AC + "scrap_metal_plate", rail="iron_bars")
        GC.B.deck_line(cave.R, 38, 62, 66, 62, G, 3, AC + "scrap_metal_plate", rail="iron_bars")
        for x in range(64, 70):
            for w in range(3):
                for y in range(G + 1, G + 7):
                    if cave.h.get((x, 34 + w)) is not None and cave.h[(x, 34 + w)] < y - 1: pass
    c.after.append(bridges)
    c.ramp([(32, 35, G), (41, 35, G + 6)], 2)
    c.ramp([(64, 35, G + 6), (68, 35, G + 8)], 2)
    c.find(51, 90, "uncommon", y=None)                                # the chasm's floor
    c.find(52, 35, "common", y=G + 7)
    c.grotto(82, 28, 7, 7, "west", tier="rare")
    c.columns(3, 2, 3)
    _magnetic_dress(c)
    c.lair(51, 12, "rare", 8)                                       # the chasm's floor at its north end, under the bridge
    c.camp(14, 58, "lantern", [AC + "scrap_metal", "iron_bars", AC + "galena_iron_ore"])
    MX = [(AC + "galena", 3), (AC + "scrap_metal_plate", 2), (AC + "scrap_metal", 1)]
    ruin_hall(c, 10, 18, 14, 12, 7, MX, AC + "scrap_metal_plate", "uncommon", "e")
    ruin_hall(c, 14, 72, 14, 12, 7, MX, AC + "scrap_metal_plate", "rare", "s")
    colonnade(c, 30, 12, 72, 12, 6, 8, AC + "galena_pillar", AC + "galena_spire")
    return GC.finish(c, "lodestone_chasm", dry=dry)


def field_hollow_deep(dry=False):
    """A round hollow whose floor rises in a ring of terraces towards a galena mound in the middle, the old magnet works' ruins (magnetic_ruins_0..3)
    on its shelves, boulders held in the air over the ring, a long ramp spiralling up the mound to a find at its top."""
    c = Cave("magnetic", 95, 95, 52, seed=6202, G=8)
    G = c.G
    for (x, z), d in list(c.ell(47, 47, 40, 40, 0.15)):
        if c.h[(x, z)] is None: continue
        r = math.sqrt(d) * 40
        if r < 9: c.h[(x, z)] = G + 12; c.soft.discard((x, z))
        elif r < 18: c.h[(x, z)] = G + 6; c.soft.discard((x, z))
        elif r < 26: c.h[(x, z)] = G + 2
    c.relief()
    rm = ground_remap(AC + "galena")
    c.ramp([(70, 47, G + 2), (64, 47, G + 6)], 3)
    c.ramp([(47, 63, G + 6), (54, 58, G + 9), (56, 52, G + 12)], 3)
    c.ramp([(14, 47, G), (22, 47, G + 2)], 4); c.ramp([(80, 47, G), (72, 47, G + 2)], 4)
    c.ramp([(47, 80, G), (47, 72, G + 2)], 4); c.ramp([(47, 14, G), (47, 22, G + 2)], 4)
    c.door("west", 47); c.door("east", 47); c.door("north", 47); c.door("south", 47)
    c.find(47, 47, "rare")
    c.find(80, 20, "common")
    c.grotto(60, 40, 5, 5, "east", tier="special")
    _magnetic_dress(c)
    c.lair(20, 75, "rare", 8)                                       # the outer ring's south-west, in the shadow of the shelf
    c.camp(76, 30, "lantern", [AC + "scrap_metal", "iron_bars"], tier="common")
    MX = [(AC + "galena", 3), (AC + "scrap_metal_plate", 2), (AC + "scrap_metal", 1)]
    ruin_hall(c, 12, 12, 14, 12, 7, MX, AC + "scrap_metal_plate", "uncommon", "e")
    ruin_hall(c, 70, 70, 14, 12, 7, MX, AC + "scrap_metal_plate", "common", "s")
    ruin_hall(c, 12, 70, 14, 12, 7, MX, AC + "scrap_metal_plate", "rare", "s")
    colonnade(c, 24, 47, 72, 47, 6, 8, AC + "galena_pillar", AC + "galena_spire")
    tower(c, 47, 14, 4, 14, MX, AC + "scrap_metal_plate", "uncommon")
    colonnade(c, 22, 47, 22, 80, 6, 9, AC + "galena_pillar", AC + "galena_spire")
    colonnade(c, 72, 20, 72, 52, 6, 9, AC + "galena_pillar", AC + "galena_spire")
    return GC.finish(c, "field_hollow_deep", dry=dry)


# ---------------------------------------------------------------------------------------------------------------------------------------
# The Cursed Tomb: a pyramid in the dark (Dungeons Enhanced's desert temple), and the necropolis cut into the rock round it.
def obelisk(c, x, z, h=7):
    def go(cave):
        g = cave.h[(x, z)]
        cave.R.set(x, g + 1, z, "chiseled_sandstone")
        for y in range(g + 2, g + 1 + h): cave.R.set(x, y, z, "cut_sandstone" if y % 3 else "chiseled_red_sandstone")
        cave.R.set(x, g + 1 + h, z, "smooth_sandstone_slab", type="bottom")
    c.keep.add((x, z))
    c.after.append(go)


def _tomb_dress(c):
    def urn(cave, x, y, z):
        cave.R.set(x, y, z, "decorated_pot", facing=cave.rng.choice(["north", "south", "east", "west"]))
    c.scatter(26, urn, 1)

    def bones(cave, x, y, z):
        cave.R.set(x, y, z, "bone_block", axis=cave.rng.choice(["x", "z"]))
        if cave.R.is_air(x + 1, y, z): cave.R.set(x + 1, y, z, "skeleton_skull", rotation=str(cave.rng.randrange(16)))
    c.scatter(10, bones, 1)

    def torch(cave, x, y, z, f):
        cave.R.set(x, y, z, "soul_wall_torch", facing=f)
    c.on_walls(40, torch, 2, 5)

    def lamp(cave, x, y, z, f):
        dx, dz = {"west": (1, 0), "east": (-1, 0), "north": (0, 1), "south": (0, -1)}[f]
        cave.R.set(x + dx, y, z + dz, "ochre_froglight")
    c.on_walls(30, lamp, 6, 20)

    def roots(cave, x, y, z):
        n = cave.rng.randint(2, 6)
        for i in range(n):
            if not cave.R.is_air(x, y - i, z): return
        for i in range(n): cave.R.set(x, y - i, z, "hanging_roots" if i == n - 1 else "cave_vines_plant" if False else "hanging_roots")
    c.hung(40, roots)


# Dungeons Enhanced's crypts are deepslate: in the Tomb they are cut in its sandstone
TOMB_SWAP = {"polished_deepslate": "smooth_sandstone", "deepslate_bricks": "cut_sandstone", "cracked_deepslate_bricks": "cut_sandstone",
             "deepslate_tiles": "smooth_sandstone", "cracked_deepslate_tiles": "smooth_sandstone", "chiseled_deepslate": "chiseled_sandstone",
             "cobbled_deepslate": "sandstone", "deepslate_brick": "sandstone", "deepslate_tile": "smooth_sandstone", "deepslate": "sandstone",
             "polished_blackstone_bricks": "cut_sandstone", "blackstone": "sandstone"}
TOMB_ROCK = [("sandstone", 5), ("smooth_sandstone", 2), ("terracotta", 1)]
TOMB_GROUND = [("sand", 5), ("sandstone", 2), ("suspicious_sand", 1)]


def buried_pyramid(dry=False):
    """A pyramid swallowed by the desert, standing whole in a cave of sand (Dungeons Enhanced's desert temple), an avenue of obelisks to its door,
    a sunken court before it, a row of mastabas on a terrace along the west wall, the cliff behind them hiding a robbers' cache."""
    c = Cave("tomb", 105, 103, 52, seed=7101, G=6, rock=TOMB_ROCK, ground=TOMB_GROUND)
    G = c.G
    c.rect(4, 8, 22, 92, G + 7)                                       # the west terrace
    c.basin(70, 84, 13, 9, 2, "sand", surface=G - 9)                   # a dry sunken court (no fluid)
    c.hill(86, 22, 11, 3)
    c.relief()
    rm = ground_remap("sand", TOMB_SWAP)
    for k in range(5):
        obelisk(c, 52, 70 + k * 5); obelisk(c, 72, 70 + k * 5)
    c.ramp([(28, 50, G), (22, 46, G + 7)], 4)
    c.ramp([(30, 86, G), (24, 82, G + 4), (20, 76, G + 7)], 3)
    c.door("south", 62); c.door("east", 46); c.door("north", 40); c.door("west", 60)
    c.find(62, 64, "uncommon")                                        # before the pyramid's door
    c.find(10, 84, "common")
    c.grotto(12, 58, 7, 7, "east", tier="rare")
    c.columns(4, 2, 3, avoid=[(62, 46)])
    _tomb_dress(c)
    c.lair(86, 22, "special", 9)                                    # on the north-east dune: the robbers' killer sleeps on their spoils
    c.camp(40, 90, "lantern", ["decorated_pot", "suspicious_sand", "candle"])   # the robbers' camp, before the avenue
    TW = [("cut_sandstone", 3), ("sandstone", 2), ("smooth_sandstone", 1)]
    stepped_pyramid(c, 62, 46, 16, 9, TW, "special")
    ruin_hall(c, 8, 20, 14, 12, 7, TW, "smooth_sandstone", "uncommon", "e")
    ruin_hall(c, 8, 70, 14, 12, 7, TW, "smooth_sandstone", "common", "e")
    ruin_hall(c, 80, 76, 14, 12, 7, TW, "smooth_sandstone", "rare", "s")
    colonnade(c, 50, 64, 50, 98, 5, 9, "cut_sandstone_slab" if False else "sandstone_wall", "chiseled_sandstone")
    colonnade(c, 74, 64, 74, 98, 5, 9, "sandstone_wall", "chiseled_sandstone")
    tower(c, 92, 56, 4, 14, TW, "smooth_sandstone", "uncommon")
    c.find(40, 96, "common"); c.find(96, 96, "common")
    return GC.finish(c, "buried_pyramid", dry=dry)


def necropolis_steps(dry=False):
    """The necropolis cut in steps up the cavern's side: four terraces of tombs, each a burial vault of Dungeons Enhanced's deep crypt or a row
    of sarcophagi under an obelisk, stairs climbing between them, a well shaft in the floor below, the king's cache sealed in the top step."""
    c = Cave("tomb", 99, 97, 58, seed=7202, G=6, rock=TOMB_ROCK, ground=TOMB_GROUND)
    G = c.G
    c.rect(4, 4, 94, 22, G + 18)
    c.rect(4, 23, 94, 38, G + 12)
    c.rect(4, 39, 94, 52, G + 6)
    c.hill(70, 80, 12, 3)
    c.relief()
    rm = ground_remap("sand", TOMB_SWAP)
    for x in (14, 50, 62, 88): obelisk(c, x, 48, 6)
    for x in (52, 84): obelisk(c, x, 18, 8)
    c.ramp([(60, 62, G), (60, 53, G + 6)], 4)
    c.ramp([(86, 54, G + 6), (86, 44, G + 6), (88, 39, G + 9), (88, 33, G + 12)], 3)
    c.ramp([(12, 40, G + 12), (12, 30, G + 12), (12, 25, G + 15), (12, 21, G + 18)], 3)
    c.ramp([(50, 40, G + 6), (50, 37, G + 9), (50, 34, G + 12)], 3)
    c.door("south", 50); c.door("east", 70); c.door("west", 80); c.door("north", 60)
    c.find(80, 12, "uncommon")
    c.find(40, 30, "common")
    c.grotto(70, 12, 7, 5, "south", tier="special")
    c.columns(3, 2, 3)
    _tomb_dress(c)
    c.lair(20, 30, "rare", 8)                                       # the second step's west end, among the tombs
    c.camp(70, 60, "lantern", ["decorated_pot", "candle"], tier="common")
    TW = [("cut_sandstone", 3), ("sandstone", 2), ("smooth_sandstone", 1)]
    ruin_hall(c, 20, 8, 16, 10, 7, TW, "smooth_sandstone", "rare", "s")
    ruin_hall(c, 60, 26, 16, 10, 7, TW, "smooth_sandstone", "uncommon", "s")
    ruin_hall(c, 10, 42, 14, 8, 6, TW, "smooth_sandstone", "common", "s")
    stepped_pyramid(c, 40, 78, 11, 6, TW, "special")
    tower(c, 84, 12, 4, 14, TW, "smooth_sandstone", "uncommon")
    colonnade(c, 30, 37, 90, 37, 5, 8, "sandstone_wall", "chiseled_sandstone")
    colonnade(c, 30, 50, 90, 50, 5, 8, "sandstone_wall", "chiseled_sandstone")
    c.find(90, 90, "common")
    return GC.finish(c, "necropolis_steps", dry=dry)


# ---------------------------------------------------------------------------------------------------------------------------------------
# Copper Works: a copper vein the works followed down, its smelter tower still standing.
def tower(c, cx, cz, r, height, wall, deck, tier):
    """A ruined round tower on open ground: a ladder up its inside to a deck with a find, a doorway at its foot, its crown broken."""
    def go(cave):
        g = cave.h[(cx, cz)]
        R = cave.R
        for x in range(cx - r - 1, cx + r + 2):
            for z in range(cz - r - 1, cz + r + 2):
                d = math.hypot(x - cx, z - cz)
                if d > r + 0.5: continue
                top = g + height - (cave.rng.randint(0, 3) if d > r - 1 else 0)
                for y in range(g + 1, top + 1):
                    if d > r - 1: R.mix(x, y, z, wall) if isinstance(wall, list) else R.set(x, y, z, wall)
                    else: R.air(x, y, z)
                if d <= r - 1: R.set(x, g + height - 1, z, deck)
        for y in range(g + 1, g + 4): R.air(cx, y, cz + r); R.air(cx, y, cz + r - 1)
        for y in range(g + 1, g + height):
            R.set(cx, y, cz - r + 1, "ladder", facing="south")
        R.air(cx, g + height - 1, cz - r + 1)
        R.set(cx, g + height - 1, cz - r + 1, "ladder", facing="south")
        cave.events.append((cx, g + height, cz, f"find tier={tier}"))
    for x in range(cx - r - 1, cx + r + 2):
        for z in range(cz - r - 1, cz + r + 2): c.keep.add((x, z))
    c.after.append(go)


def _copper_dress(c):
    def ore(cave, x, y, z, f):
        dx, dz = {"west": (1, 0), "east": (-1, 0), "north": (0, 1), "south": (0, -1)}[f]
        cave.R.set(x + dx, y, z + dz, cave.rng.choice(["copper_ore", "deepslate_copper_ore", "raw_copper_block", "oxidized_copper"]))
    c.on_walls(160, ore, 1, 22)

    def lamp(cave, x, y, z, f):
        cave.R.set(x, y, z, "lantern")
        if not cave.R.is_air(x, y - 1, z): return
        cave.R.set(x, y - 1, z, "waxed_cut_copper_slab", type="top") if False else None
    c.on_walls(30, lamp, 1, 1)

    def hang(cave, x, y, z):
        n = cave.rng.randint(2, 6)
        for i in range(n - 1): cave.R.set(x, y - i, z, "chain", axis="y")
        cave.R.set(x, y - n + 1, z, "lantern", hanging="true")
    c.hung(30, hang)

    def cart(cave, x, y, z):
        cave.R.set(x, y, z, cave.rng.choice(["waxed_oxidized_cut_copper_slab", "barrel", "blast_furnace", "cauldron"]), **({"type": "bottom"} if False else {}))
    c.scatter(14, cart, 1)

    def pipe_run(cave):
        R = cave.R
        for z0 in range(10, cave.D - 8, 19):
            for x in range(4, cave.W - 4):
                g = cave.h.get((x, z0))
                if g is None or (x, z0) in cave.keep or R._near_door(x, z0): continue
                y = g + 4
                if R.is_air(x, y, z0) and (not R.is_air(x, y, z0 - 1) or not R.is_air(x, y, z0 + 1) or not R.is_air(x, y + 1, z0)):
                    R.set(x, y, z0, "lightning_rod", facing="east")
    c.after.append(pipe_run)


def copper_vein(dry=False):
    """A copper vein the works followed down: green-crusted walls, a quench pool, the smelter tower on a rise (a ladder to its top), a sunken
    ore floor, the foremen's terrace along the east wall reached by a timber stair, a hidden ingot store."""
    c = Cave("copper", 97, 95, 50, seed=8101, G=6)
    G = c.G
    c.basin(30, 66, 13, 10, 3, "water")
    c.plateau(60, 36, 12, 11, G + 4)
    c.rect(78, 8, 92, 86, G + 9)
    c.hill(26, 22, 11, 4)
    c.relief()
    tower(c, 60, 36, 5, 16, [("bricks", 3), ("waxed_cut_copper", 2), ("waxed_oxidized_cut_copper", 2)], "waxed_cut_copper", "uncommon")
    c.ramp([(60, 54, G), (60, 48, G + 4)], 4)
    c.ramp([(70, 70, G), (74, 64, G + 4), (78, 56, G + 9)], 3)
    c.door("west", 30); c.door("east", 40); c.door("north", 40); c.door("south", 60)
    c.find(86, 20, "common")
    c.grotto(26, 22, 6, 6, "south", tier="rare")
    c.columns(4, 2, 3, avoid=[(60, 36)])
    _copper_dress(c)
    c.lair(86, 70, "rare", 8)                                       # the foremen's terrace, south end
    c.camp(30, 70, "lantern", ["barrel", "exposed_copper", "chain"])  # a crew's break, never finished
    return GC.finish(c, "copper_vein", dry=dry)


# ---------------------------------------------------------------------------------------------------------------------------------------
# The Stone Labyrinth: a maze broken open by a cave; its walls stand in pieces across the terraces.
def maze_walls(c, x0, z0, x1, z1, y, step=6, seed=1):
    def go(cave):
        import random as _r
        rng = _r.Random(seed)
        R = cave.R
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                if (x - x0) % step and (z - z0) % step: continue
                if (x - x0) % step == 0 and (z - z0) % step == 0: pass
                elif rng.random() < 0.35: continue
                g = cave.h.get((x, z))
                if g is None or (x, z) in cave.fluid or R._near_door(x, z): continue
                hh = rng.choice([1, 2, 3, 3, 4, 4, 5])
                for u in range(1, hh + 1):
                    if not R.is_air(x, g + u, z): break
                    R.set(x, g + u, z, rng.choice(["stone_bricks", "stone_bricks", "cracked_stone_bricks", "mossy_stone_bricks"]))
                if rng.random() < 0.3 and R.is_air(x, g + hh + 1, z): R.set(x, g + hh + 1, z, "moss_carpet")
    c.after.append(go)


def broken_maze(dry=False):
    """The labyrinth's oldest quarter, broken open by a cave: its walls stand in pieces across three levels, ivy over them, a fallen colonnade on the
    upper terrace, the warders' stair cut in the rock between the levels, a sunken pool where the floor gave way, a cell left whole and sealed."""
    c = Cave("stone_labyrinth", 99, 97, 46, seed=9101, G=6)
    G = c.G
    c.rect(4, 4, 46, 34, G + 8)
    c.rect(56, 60, 94, 92, G + 5)
    c.basin(70, 30, 12, 10, 3, "water")
    c.relief()
    c.ramp([(30, 46, G), (30, 38, G + 8)], 4)
    c.ramp([(50, 72, G), (56, 74, G + 5)], 4)
    maze_walls(c, 8, 8, 44, 32, G + 8, 5, 1)
    maze_walls(c, 10, 44, 54, 90, G, 6, 2)
    maze_walls(c, 60, 64, 92, 90, G + 5, 6, 3)

    def colonnade(cave):
        for k, x in enumerate(range(10, 44, 5)):
            g = cave.h[(x, 26)]
            hh = 7 if k % 3 else 3
            for y in range(g + 1, g + 1 + hh): cave.R.set(x, y, 26, "stone_bricks" if y % 4 else "chiseled_stone_bricks")
    c.after.append(colonnade)
    c.door("west", 50); c.door("east", 50); c.door("north", 70); c.door("south", 30)
    c.find(24, 14, "uncommon")
    c.find(86, 86, "common")
    c.grotto(72, 76, 6, 6, "north", tier="rare")
    c.columns(4, 1.5, 3)

    def ivy(cave, x, y, z, f):
        for i in range(cave.rng.randint(2, 6)):
            if not cave.R.is_air(x, y - i, z): break
            cave.R.set(x, y - i, z, "vine", **{ {"west": "east", "east": "west", "north": "south", "south": "north"}[f]: "true" })
    c.on_walls(120, ivy, 3, 14)

    def lantern(cave, x, y, z):
        n = cave.rng.randint(2, 5)
        for i in range(n - 1): cave.R.set(x, y - i, z, "chain", axis="y")
        cave.R.set(x, y - n + 1, z, "lantern", hanging="true")
    c.hung(30, lantern)
    c.lair(40, 28, "special", 9)                                    # deep in the high maze's broken walls
    c.camp(30, 70, "lantern", ["cobblestone_slab", "cobweb", "chain"], tier="common")
    return GC.finish(c, "broken_maze", dry=dry)


# ---------------------------------------------------------------------------------------------------------------------------------------
# The Ancient Keep: the keep's foundations, fallen into the cave under it.
def fallen_keep(dry=False):
    """The keep's lower ward, fallen into the cave under it: its broken tower stands on a crag (a ladder inside to a find), the ward's wall runs
    across the terraces in pieces, soul lamps still burn in the rock, a chasm of the collapse at the east, a cellar sealed in the crag."""
    c = Cave("archaion", 101, 97, 52, seed=9201, G=10)
    G = c.G
    c.plateau(28, 30, 14, 13, G + 6)
    c.rect(60, 70, 96, 92, G + 9)
    for z in range(6, 60):
        for x in range(76, 92):
            if c.interior(x, z):
                d = abs(x - 84) / 8.0
                c.h[(x, z)] = G - int(round(8 * (1 - d * d))); c.soft.discard((x, z))
    c.relief()
    tower(c, 28, 30, 6, 18, [("deepslate_bricks", 3), ("cracked_deepslate_bricks", 2), ("deepslate_tiles", 1)], "polished_deepslate", "uncommon")
    c.ramp([(28, 50, G), (28, 43, G + 6)], 4)
    c.ramp([(44, 80, G), (52, 80, G + 4), (60, 80, G + 9)], 4)
    c.ramp([(70, 30, G), (78, 30, G - 4), (84, 34, G - 8)], 3)
    maze_walls(c, 40, 40, 70, 64, G, 9, 7)

    def keep_walls(cave):
        R = cave.R
        for (x, z), g in cave.h.items():
            if g is None: continue
            if (x, z) in cave.keep: continue
            for u in range(g + 1, g + 6):
                if R.get(x, u, z).endswith(("stone_bricks", "mossy_stone_bricks")): R.set(x, u, z, cave.rng.choice(["deepslate_bricks", "cracked_deepslate_bricks", "deepslate_tiles"]))
                elif R.get(x, u, z).endswith("moss_carpet"): R.air(x, u, z)
    c.after.append(keep_walls)
    c.door("west", 50); c.door("east", 76); c.door("north", 40); c.door("south", 30)
    c.find(84, 34, "rare")                                              # the bottom of the collapse
    c.find(90, 80, "common")
    c.grotto(28, 30, 5, 5, "east", tier="special")
    c.columns(4, 2, 3, avoid=[(28, 30)])

    def lamp(cave, x, y, z, f):
        dx, dz = {"west": (1, 0), "east": (-1, 0), "north": (0, 1), "south": (0, -1)}[f]
        cave.R.set(x + dx, y, z + dz, "groidcinematics:soul_lamp")
    c.on_walls(40, lamp, 2, 14)

    def chain_lantern(cave, x, y, z):
        n = cave.rng.randint(2, 5)
        for i in range(n - 1): cave.R.set(x, y - i, z, "chain", axis="y")
        cave.R.set(x, y - n + 1, z, "soul_lantern", hanging="true")
    c.hung(24, chain_lantern)
    c.lair(78, 82, "rare", 8)                                       # the south-east terrace behind the ward wall
    c.camp(20, 76, "soul_lantern", ["cobweb", "chain", "polished_deepslate_slab"], tier="common")
    return GC.finish(c, "fallen_keep", dry=dry)


# ---------------------------------------------------------------------------------------------------------------------------------------
# Asterion and the Frozen Prison: built caverns, no ported structure (2026-11-18: the ported landmark rooms read as a block in a cave and were cut).
def _rubble(c, blocks, n=40, cold=False):
    def drop(cave, x, y, z):
        cave.R.set(x, y, z, cave.rng.choice(blocks))
    c.scatter(n, drop, 1)


def bull_pit(dry=False):
    """The Minotaur's old fighting pit, caved in: a round sunken ring in the floor (the crowd's steps rise round it on three sides), a broken stone tower on a
    crag, a gallery of cells along the west terrace, three ways down into the pit and a hidden store under the crag."""
    c = Cave("asterion", 101, 97, 48, seed=9101, G=8)
    G = c.G
    c.basin(52, 50, 20, 18, 6, "water", surface=G - 5)
    c.plateau(18, 22, 13, 12, G + 8)                                  # the crag
    c.rect(4, 56, 20, 92, G + 6)                                      # the west gallery
    c.plateau(84, 28, 10, 11, G + 4)
    c.hill(80, 76, 11, 3)
    c.relief()
    tower(c, 18, 22, 5, 15, [("stone_bricks", 3), ("cracked_stone_bricks", 2), ("mossy_stone_bricks", 2)], "stone_bricks", "uncommon")
    c.ramp([(34, 40, G), (28, 34, G + 4), (24, 28, G + 8)], 4)
    c.ramp([(34, 62, G), (26, 66, G + 4), (20, 70, G + 6)], 3)
    c.ramp([(70, 40, G), (76, 36, G + 4)], 4)
    c.ramp([(52, 76, G), (52, 66, G - 3), (52, 62, G - 5)], 4)     # down into the pit
    c.door("north", 50); c.door("south", 48); c.door("east", 56); c.door("west", 30)
    c.find(52, 50, "uncommon")                                        # the pit's floor
    c.find(12, 86, "common")                                          # the gallery's far cell
    c.find(90, 22, "common")                                          # behind the east crag
    c.grotto(84, 80, 7, 6, "west", tier="rare")
    c.columns(4, 2, 3, avoid=[(52, 50), (18, 22)])
    _rubble(c, ["cracked_stone_bricks", "mossy_cobblestone", "cobblestone", "gravel"], 50)
    c.lair(86, 72, "rare", 8)
    c.camp(60, 14, "lantern", ["hay_block", "barrel", "chain"], tier="common")
    ruin_hall(c, 6, 60, 12, 10, 6, [("stone_bricks", 3), ("cracked_stone_bricks", 2), ("mossy_stone_bricks", 2)], "stone_bricks", "uncommon", "e")
    ruin_hall(c, 6, 76, 12, 10, 6, [("stone_bricks", 3), ("cracked_stone_bricks", 2), ("mossy_stone_bricks", 2)], "stone_bricks", "common", "e")
    ruin_hall(c, 70, 8, 14, 10, 7, [("stone_bricks", 3), ("cracked_stone_bricks", 2), ("mossy_stone_bricks", 2)], "stone_bricks", None, "s")
    colonnade(c, 30, 70, 74, 70, 6, 7, "stone_brick_wall", "stone_brick_slab")
    colonnade(c, 30, 30, 74, 30, 6, 8, "stone_brick_wall", "stone_brick_slab")
    c.find(52, 12, "common")
    return GC.finish(c, "bull_pit", dry=dry)


def glacier_gorge(dry=False):
    """A gorge in the prison's ice: a frozen lake in the bottom with a cold fume over it, a ledge round the north wall, a collapsed watch-tower in packed ice
    on the south rise, a crevasse of stairs of ice between the levels, a sealed cell in the far wall."""
    c = Cave("frozen", 99, 99, 50, seed=9202, G=7)
    G = c.G
    c.basin(50, 52, 24, 17, 5, "water", surface=G - 4)
    c.rect(40, 4, 94, 20, G + 9)                                     # the north ledge
    c.plateau(24, 78, 13, 12, G + 6)
    c.plateau(82, 70, 10, 11, G + 4)
    c.hill(14, 44, 9, 3)
    c.relief()
    tower(c, 24, 78, 5, 16, [("packed_ice", 3), ("stone_bricks", 2), ("cracked_stone_bricks", 2)], "stone_bricks", "uncommon")
    c.ramp([(62, 34, G), (62, 28, G + 5), (62, 22, G + 9)], 5)
    c.ramp([(40, 70, G), (34, 74, G + 6)], 4)
    c.ramp([(66, 64, G), (74, 66, G + 4)], 4)
    c.ramp([(30, 50, G), (36, 52, G - 4)], 3)                         # onto the lake's ice
    c.door("north", 18); c.door("south", 50); c.door("east", 40); c.door("west", 56)
    c.find(50, 52, "uncommon")                                        # the lake's middle
    c.find(86, 10, "common")                                          # the ledge's east end
    c.find(10, 92, "common")
    c.grotto(82, 70, 7, 6, "north", tier="rare")
    c.hazard(40, 60, "cold", 6); c.hazard(64, 46, "cold", 5)
    c.columns(4, 2, 3, avoid=[(50, 52), (24, 78)])
    _rubble(c, ["packed_ice", "snow_block", "blue_ice", "cracked_stone_bricks"], 50)
    c.lair(14, 14, "rare", 8)
    c.camp(60, 84, "lantern", ["barrel", "chain", "snow_block"], tier="common")
    ruin_hall(c, 14, 36, 12, 10, 6, [("stone_bricks", 3), ("packed_ice", 3), ("cracked_stone_bricks", 1)], "packed_ice", "uncommon", "e")
    ruin_hall(c, 72, 34, 14, 10, 7, [("stone_bricks", 3), ("packed_ice", 3), ("cracked_stone_bricks", 1)], "packed_ice", "common", "s")
    ruin_hall(c, 46, 4, 12, 10, 6, [("stone_bricks", 2), ("blue_ice", 2), ("packed_ice", 2)], "packed_ice", "rare", "s")
    colonnade(c, 10, 66, 40, 66, 6, 8, "packed_ice", "blue_ice")
    bridge(c, 22, 50, 78, 50, G, "stone_bricks", "stone_brick_wall")
    c.find(50, 90, "common")
    return GC.finish(c, "glacier_gorge", dry=dry)


# ---------------------------------------------------------------------------------------------------------------------------------------
# Built landmarks (no ported structures): a broken hall, a stepped pyramid, a colonnade, a bridge. Each guards its footprint from the dressing.
def _keep(c, x0, z0, x1, z1, m=1):
    for x in range(x0 - m, x1 + m + 1):
        for z in range(z0 - m, z1 + m + 1): c.keep.add((x, z))


def ruin_hall(c, x0, z0, w, d, h, wall, floor, tier=None, door="s"):
    """A hall of broken walls on its own level floor: doorways in two opposite sides, the crown notched, a tall pillar at each corner, a find inside."""
    x1, z1 = x0 + w - 1, z0 + d - 1
    def go(cave):
        R = cave.R
        cols = [(x, z) for x in range(x0, x1 + 1) for z in range(z0, z1 + 1) if (x, z) in cave.h and cave.h[(x, z)] is not None]
        if not cols: return
        base = sorted(cave.h[q] for q in cols)[len(cols) // 2]
        mx, mz = (x0 + x1) // 2, (z0 + z1) // 2
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                if cave.h.get((x, z)) is None: continue
                edge = x in (x0, x1) or z in (z0, z1)
                for y in range(cave.h[(x, z)] + 1, base + 1): R.set(x, y, z, floor)
                if cave.h[(x, z)] > base:
                    for y in range(base + 1, cave.h[(x, z)] + 1): R.air(x, y, z)
                R.set(x, base, z, floor)
                if not edge:
                    for y in range(base + 1, base + h + 2): R.air(x, y, z)
                    continue
                corner = x in (x0, x1) and z in (z0, z1)
                gate = (abs(x - mx) <= 1 and z in (z0, z1)) if door == "s" else (abs(z - mz) <= 1 and x in (x0, x1))
                top = base + h + (3 if corner else -cave.rng.randint(0, 3))
                for y in range(base + 1, top + 1):
                    if gate and y <= base + 3: R.air(x, y, z)
                    else: R.mix(x, y, z, wall)
        if tier: cave.events.append((mx, base + 1, mz, f"find tier={tier}"))
    _keep(c, x0, z0, x1, z1, 2)
    c.after.append(go)


def stepped_pyramid(c, cx, cz, r, steps, wall, tier="rare", cap="chiseled_sandstone"):
    """A pyramid of {steps} terraces, each a block over the last and two narrower, stairs not needed (fix_hops softens each rise); a find on its top."""
    def go(cave):
        R = cave.R
        g0 = cave.h[(cx, cz)]
        for k in range(steps):
            half = r - 2 * k
            if half < 1: break
            for x in range(cx - half, cx + half + 1):
                for z in range(cz - half, cz + half + 1):
                    if cave.h.get((x, z)) is None: continue
                    for y in range(cave.h[(x, z)] + 1, g0 + 1 + k + 1):
                        R.mix(x, y, z, wall) if isinstance(wall, list) else R.set(x, y, z, wall)
        R.set(cx, g0 + steps, cz, cap)
        cave.events.append((cx + 1, g0 + steps + 1, cz, f"find tier={tier}"))
    _keep(c, cx - r, cz - r, cx + r, cz + r, 1)
    c.after.append(go)


def colonnade(c, x0, z0, x1, z1, gap, h, col, cap):
    """A row of broken pillars from one point to another, one every {gap} cells."""
    n = max(abs(x1 - x0), abs(z1 - z0)) // gap
    for i in range(n + 1):
        x, z = x0 + (x1 - x0) * i // max(n, 1), z0 + (z1 - z0) * i // max(n, 1)
        def go(cave, x=x, z=z):
            g = cave.h.get((x, z))
            if g is None: return
            top = g + h - cave.rng.randint(0, 4)
            for y in range(g + 1, top + 1): cave.R.set(x, y, z, col)
            if cave.rng.random() < 0.5: cave.R.set(x, top + 1, z, cap)
        c.keep.add((x, z))
        c.after.append(go)


def bridge(c, x0, z0, x1, z1, y, deck, rail, width=3):
    def go(cave):
        GC.B.deck_line(cave.R, x0, z0, x1, z1, y, width, deck, rail=rail, legs=6, leg=(deck, {}))
    c.after.append(go)


# ---------------------------------------------------------------------------------------------------------------------------------------
# Second variants (2026-11-18): one more big room for the sets that had one.
def sunken_nave(dry=False):
    """Archaion: a nave sunk between two aisles, colonnades down both sides, a hall at each end, a keep's broken wall across the aisles."""
    c = Cave("archaion", 103, 95, 52, seed=9301, G=10)
    G = c.G
    c.rect(4, 4, 36, 90, G + 4)
    c.rect(68, 4, 98, 90, G + 4)
    for z in range(6, 90):
        for x in range(40, 64):
            if c.interior(x, z):
                d = abs(x - 51) / 12.0
                c.h[(x, z)] = G - int(round(5 * (1 - d * d))); c.soft.discard((x, z))
    c.relief()
    DS = [("deepslate_bricks", 3), ("cracked_deepslate_bricks", 2), ("deepslate_tiles", 1)]
    ruin_hall(c, 10, 12, 16, 14, 8, DS, "polished_deepslate", "uncommon", "e")
    ruin_hall(c, 76, 66, 16, 14, 8, DS, "polished_deepslate", "rare", "e")
    ruin_hall(c, 10, 66, 14, 12, 7, DS, "polished_deepslate", "common", "e")
    colonnade(c, 41, 14, 41, 80, 6, 9, "deepslate_brick_wall", "soul_lantern")
    colonnade(c, 62, 14, 62, 80, 6, 9, "deepslate_brick_wall", "soul_lantern")
    tower(c, 86, 24, 5, 16, DS, "polished_deepslate", "uncommon")
    c.ramp([(36, 46, G + 4), (40, 46, G), (44, 46, G - 4)], 4)
    c.ramp([(68, 46, G + 4), (64, 46, G), (60, 46, G - 4)], 4)
    c.door("north", 51); c.door("south", 51); c.door("west", 46); c.door("east", 46)
    c.find(51, 50, "uncommon"); c.find(20, 46, "common"); c.find(92, 80, "common")
    c.grotto(8, 46, 6, 6, "east", tier="rare")
    c.columns(3, 2, 3, avoid=[(86, 24)])
    def lamp(cave, x, y, z, f):
        dx, dz = {"west": (1, 0), "east": (-1, 0), "north": (0, 1), "south": (0, -1)}[f]
        cave.R.set(x + dx, y, z + dz, "groidcinematics:soul_lamp")
    c.on_walls(40, lamp, 2, 14)
    c.lair(90, 50, "rare", 8)
    c.camp(14, 40, "soul_lantern", ["cobweb", "chain", "polished_deepslate_slab"], tier="common")
    return GC.finish(c, "sunken_nave", dry=dry)


def horn_court(dry=False):
    """Asterion: a court dug below two terraces, a ziggurat of the bull's stone at its middle, halls of the old stables on the terraces."""
    c = Cave("asterion", 99, 95, 46, seed=9302, G=8)
    G = c.G
    c.rect(4, 4, 26, 90, G + 5)
    c.rect(72, 4, 96, 90, G + 5)
    c.rect(28, 4, 70, 18, G + 2)
    c.rect(30, 30, 68, 64, G - 3, soft=False)
    c.relief()
    SB = [("stone_bricks", 3), ("cracked_stone_bricks", 2), ("mossy_stone_bricks", 2)]
    stepped_pyramid(c, 49, 47, 13, 7, SB, "special", "chiseled_stone_bricks")
    ruin_hall(c, 6, 12, 14, 12, 7, SB, "stone_bricks", "uncommon", "e")
    ruin_hall(c, 6, 66, 14, 12, 7, SB, "stone_bricks", "common", "e")
    ruin_hall(c, 78, 12, 14, 12, 7, SB, "stone_bricks", "rare", "e")
    colonnade(c, 32, 74, 66, 74, 6, 8, "stone_brick_wall", "stone_brick_slab")
    c.ramp([(22, 46, G + 5), (28, 46, G), (33, 46, G - 3)], 4)
    c.ramp([(78, 46, G + 5), (72, 46, G), (66, 46, G - 3)], 4)
    c.ramp([(49, 18, G + 2), (49, 24, G - 1), (49, 30, G - 3)], 4)
    c.door("north", 49); c.door("south", 49); c.door("west", 46); c.door("east", 46)
    c.find(36, 36, "uncommon"); c.find(90, 80, "common"); c.find(10, 90, "common")
    c.grotto(90, 46, 6, 6, "west", tier="rare")
    c.columns(3, 2, 3)
    _rubble(c, ["cracked_stone_bricks", "mossy_cobblestone", "cobblestone", "gravel"], 50)
    c.lair(86, 84, "rare", 8)
    c.camp(48, 80, "lantern", ["hay_block", "barrel", "chain"], tier="common")
    return GC.finish(c, "horn_court", dry=dry)


def smelter_gallery(dry=False):
    """Copper Works: the smelters' galleries cut in three steps down the cavern, quench pools on the floor, a smelter tower, copper halls."""
    c = Cave("copper", 101, 97, 50, seed=9303, G=6)
    G = c.G
    c.rect(4, 4, 96, 20, G + 8)
    c.rect(4, 21, 96, 34, G + 4)
    c.basin(30, 70, 14, 11, 3, "water")
    c.basin(76, 76, 10, 9, 3, "water")
    c.hill(60, 52, 9, 3)
    c.relief()
    CB = [("bricks", 3), ("waxed_cut_copper", 2), ("waxed_oxidized_cut_copper", 2)]
    tower(c, 84, 12, 5, 16, CB, "waxed_cut_copper", "uncommon")
    ruin_hall(c, 10, 8, 16, 10, 7, CB, "cut_copper", "rare", "s")
    ruin_hall(c, 40, 24, 16, 8, 6, CB, "cut_copper", "common", "s")
    ruin_hall(c, 76, 44, 14, 12, 7, CB, "cut_copper", "uncommon", "e")
    colonnade(c, 10, 56, 90, 56, 8, 7, "waxed_cut_copper_wall" if False else "stone_brick_wall", "lantern")
    bridge(c, 18, 70, 42, 70, G, "waxed_cut_copper", "iron_bars")
    c.ramp([(56, 44, G), (56, 38, G + 4)], 4)
    c.ramp([(30, 40, G + 4), (30, 36, G + 4)], 3)
    c.ramp([(70, 40, G), (70, 34, G + 4), (70, 28, G + 4)], 4)
    c.ramp([(14, 40, G), (14, 34, G + 4)], 4)
    c.ramp([(64, 32, G + 4), (64, 26, G + 6), (64, 20, G + 8)], 4)
    c.door("north", 50); c.door("south", 40); c.door("west", 60); c.door("east", 60)
    c.find(90, 90, "uncommon"); c.find(10, 92, "common"); c.find(50, 46, "common")
    c.grotto(8, 54, 6, 6, "east", tier="rare")
    c.columns(3, 2, 3)
    _copper_dress(c)
    c.lair(60, 86, "rare", 8)
    c.camp(46, 62, "lantern", ["barrel", "exposed_copper", "chain"], tier="common")
    return GC.finish(c, "smelter_gallery", dry=dry)


def rime_hall(dry=False):
    """Frozen Prison: a hall of ice pillars, a stepped dais of packed ice at its heart, two terraces of wardens' halls, cold in the low ground."""
    c = Cave("frozen", 101, 97, 50, seed=9314, G=7)
    G = c.G
    c.rect(4, 4, 30, 92, G + 6)
    c.rect(72, 4, 96, 92, G + 3)
    c.relief()
    IC = [("packed_ice", 3), ("stone_bricks", 2), ("blue_ice", 1)]
    stepped_pyramid(c, 50, 48, 12, 6, IC, "special", "blue_ice")
    ruin_hall(c, 8, 10, 14, 12, 7, IC, "packed_ice", "uncommon", "e")
    ruin_hall(c, 8, 70, 14, 12, 7, IC, "packed_ice", "rare", "e")
    ruin_hall(c, 78, 40, 14, 12, 7, IC, "packed_ice", "common", "e")
    colonnade(c, 36, 16, 66, 16, 6, 9, "packed_ice", "blue_ice")
    colonnade(c, 36, 80, 66, 80, 6, 9, "packed_ice", "blue_ice")
    c.ramp([(30, 30, G + 6), (34, 30, G + 2), (38, 30, G)], 4)
    c.ramp([(72, 60, G + 3), (68, 60, G)], 4)
    c.door("north", 50); c.door("south", 50); c.door("west", 46); c.door("east", 46)
    c.find(88, 88, "uncommon"); c.find(16, 46, "common"); c.find(50, 90, "common")
    c.grotto(90, 20, 6, 6, "west", tier="rare")
    c.hazard(40, 60, "cold", 6); c.hazard(64, 34, "cold", 5)
    c.columns(6, 2, 3, avoid=[(50, 48)])
    _rubble(c, ["packed_ice", "snow_block", "blue_ice", "cracked_stone_bricks"], 50)
    c.lair(86, 84, "rare", 8)
    c.camp(60, 70, "lantern", ["barrel", "chain", "snow_block"], tier="common")
    return GC.finish(c, "rime_hall", dry=dry)


def warders_court(dry=False):
    """Stone Labyrinth: the warders' sunken court, a tower at its middle, the maze's broken walls on four corner terraces."""
    c = Cave("stone_labyrinth", 101, 99, 46, seed=9305, G=6)
    G = c.G
    c.rect(4, 4, 34, 34, G + 6)
    c.rect(66, 4, 96, 34, G + 3)
    c.rect(4, 64, 34, 94, G + 3)
    c.rect(66, 64, 96, 94, G + 6)
    c.basin(50, 50, 10, 9, 3, "water")
    c.relief()
    maze_walls(c, 8, 8, 32, 32, G + 6, 5, 11)
    maze_walls(c, 68, 8, 94, 32, G + 3, 6, 12)
    maze_walls(c, 8, 66, 32, 92, G + 3, 6, 13)
    maze_walls(c, 68, 66, 94, 92, G + 6, 5, 14)
    SB = [("stone_bricks", 3), ("cracked_stone_bricks", 2), ("mossy_stone_bricks", 2)]
    tower(c, 50, 22, 5, 16, SB, "stone_bricks", "uncommon")
    ruin_hall(c, 40, 72, 20, 12, 7, SB, "stone_bricks", "rare", "s")
    colonnade(c, 38, 50, 38, 80, 6, 8, "stone_brick_wall", "lantern")
    c.ramp([(34, 20, G + 6), (38, 20, G + 3), (42, 20, G)], 4)
    c.ramp([(66, 20, G + 3), (60, 20, G)], 4)
    c.ramp([(34, 80, G + 3), (40, 80, G)], 4)
    c.ramp([(66, 80, G + 6), (60, 80, G + 3), (56, 80, G)], 4)
    c.door("north", 50); c.door("south", 50); c.door("west", 50); c.door("east", 50)
    c.find(20, 20, "uncommon"); c.find(82, 20, "common"); c.find(82, 84, "common")
    c.grotto(8, 84, 6, 6, "east", tier="rare")
    c.columns(4, 1.5, 3, avoid=[(50, 22)])
    def ivy(cave, x, y, z, f):
        for i in range(cave.rng.randint(2, 6)):
            if not cave.R.is_air(x, y - i, z): break
            cave.R.set(x, y - i, z, "vine", **{ {"west": "east", "east": "west", "north": "south", "south": "north"}[f]: "true" })
    c.on_walls(120, ivy, 3, 14)
    c.lair(86, 86, "special", 9)
    c.camp(70, 50, "lantern", ["cobblestone_slab", "cobweb", "chain"], tier="common")
    return GC.finish(c, "warders_court", dry=dry)


ROOMS = {"sunken_nave": sunken_nave, "horn_court": horn_court, "smelter_gallery": smelter_gallery, "rime_hall": rime_hall, "warders_court": warders_court, "bull_pit": bull_pit, "glacier_gorge": glacier_gorge, "acid_sump": acid_sump, "fallout_crater": fallout_crater, "ossuary_hollow": ossuary_hollow, "brazier_terraces": brazier_terraces,
         "lodestone_chasm": lodestone_chasm, "field_hollow_deep": field_hollow_deep, "buried_pyramid": buried_pyramid,
         "necropolis_steps": necropolis_steps, "copper_vein": copper_vein, "broken_maze": broken_maze, "fallen_keep": fallen_keep}

# which cave port each replaces (docs/delve/GRAND_ROOMS.md, the audit)
REPLACES = {"acid_sump": "ancient_lab", "fallout_crater": "radiation_lab", "ossuary_hollow": "void_cathedral", "brazier_terraces": "darkest_altar",
            "lodestone_chasm": "artificer_works", "field_hollow_deep": "marble_forge", "buried_pyramid": "sunken_library",
            "necropolis_steps": "catacomb_maze", "copper_vein": "thunder_court", "broken_maze": "tower_ruins", "fallen_keep": "fallen_castle"}

if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("rooms", nargs="*")
    ap.add_argument("--dry", action="store_true")
    a = ap.parse_args()
    for n in a.rooms or ROOMS: ROOMS[n](a.dry)
