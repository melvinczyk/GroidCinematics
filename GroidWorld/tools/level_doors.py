"""Two last passes over the delve rooms (docs/delve/FLOW.md):

    python tools/level_doors.py [--dry] [set ...]        (from GroidWorld/)

**Doorways at the floor.** Two rooms join door to door at the height of their jigsaws, so a jigsaw must lie in the floor that is walked on just inside it. One above that floor is a jump at
every door; below it, a wall. Each doorway is moved to the height of the floor inside it, its threshold cut or filled to match; one that opens on a wall too high to reach is walled up. A
room's variants move with it. Run tools/join_doors.py after.

**A set's own blocks.** A ported room (`wrd_*`, `epic_*`) may hold only its set's palette and a few things any set has. Anything else its source left (warped planks, nether wart,
another dungeon's sandstone) becomes the set's block of the same shape: a brick where it was dressed stone, the mass where it was rough; small oddments go.
"""
import collections, json, os, re, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K
import room_edit
import fix_fluids as FX

THEMES = "src/main/resources/data/groidcinematics/memory/delve/themes.json"
INWARD = {"north": (0, 1), "south": (0, -1), "west": (1, 0), "east": (-1, 0)}
X = "alexscaves:"
N = "netherexp:"
A = "groidcinematics:asterion_"
COMMON = re.compile(r"^minecraft:(air|cave_air|light|jigsaw|structure_block|.*_concrete|barrel|chain|iron_bars|lantern|soul_lantern|.*torch|lectern|cauldron|.*_bed|bookshelf|skeleton_skull|skeleton_wall_skull|iron_block|water|lava)$")
# set: (what belongs, mass, brick, stairs, slab, wall)
SETS = {
    "frozen": (r"^(minecraft:(stone|stone_bricks|cracked_stone_bricks|chiseled_stone_bricks|packed_ice|blue_ice|snow|snow_block|stone_brick_.*|smooth_stone_slab|stone_slab|stone_stairs|cobblestone_wall|spruce_.*)|cataclysm:.*)$",
               "minecraft:stone", "minecraft:stone_bricks", "minecraft:stone_brick_stairs", "minecraft:stone_brick_slab", "minecraft:stone_brick_wall"),
    "tomb": (r"^minecraft:(.*sandstone.*|bone_block|gold_block|ochre_froglight|sand)$", "minecraft:smooth_sandstone", "minecraft:cut_sandstone", "minecraft:smooth_sandstone_stairs", "minecraft:smooth_sandstone_slab", "minecraft:sandstone_wall"),
    "stone_labyrinth": (r"^minecraft:(stone|stone_bricks|cracked_stone_bricks|mossy_stone_bricks|chiseled_stone_bricks|cobblestone.*|mossy_cobblestone.*|stone_brick_.*|stone_stairs|stone_slab|smooth_stone.*|spruce_.*)$",
                        "minecraft:cobblestone", "minecraft:stone_bricks", "minecraft:stone_brick_stairs", "minecraft:stone_brick_slab", "minecraft:stone_brick_wall"),
    "magnetic": (r"^(alexscaves:.*|minecraft:gold_block)$", X + "galena", X + "galena_bricks", X + "galena_stairs", X + "galena_slab", "minecraft:iron_bars"),
    "toxic": (r"^(alexscaves:.*|minecraft:(stone_bricks|cracked_stone_bricks|stone_brick_.*|ladder))$", X + "radrock", "minecraft:stone_bricks", "minecraft:stone_brick_stairs", "minecraft:stone_brick_slab", "minecraft:stone_brick_wall"),
    "sanctum": (r"^netherexp:.*$", N + "soul_slate", N + "soul_slate_bricks", N + "soul_slate_brick_stairs", N + "soul_slate_brick_slab", N + "soul_slate_brick_wall"),
    "copper": (r"^minecraft:(tuff|deepslate.*|polished_deepslate.*|cracked_deepslate.*|chiseled_deepslate|cobbled_deepslate.*|waxed_.*copper.*|redstone_lamp)$", "minecraft:tuff", "minecraft:deepslate_tiles", "minecraft:deepslate_tile_stairs", "minecraft:deepslate_tile_slab", "minecraft:deepslate_tile_wall"),
    "archaion": (r"^minecraft:(deepslate.*|polished_deepslate.*|cracked_deepslate.*|chiseled_deepslate|cobbled_deepslate.*|sculk.*)$", "minecraft:deepslate", "minecraft:deepslate_bricks", "minecraft:deepslate_brick_stairs", "minecraft:deepslate_brick_slab", "minecraft:deepslate_brick_wall"),
    "dwemer": (r"^(groidcinematics:mb_.*|minecraft:(stone|stone_bricks|cracked_stone_bricks|mossy_stone_bricks|chiseled_stone_bricks|smooth_stone.*|stone_brick_.*|stone_slab|stone_stairs|polished_andesite.*|andesite.*|cobblestone.*))$",
               "minecraft:stone", "minecraft:stone_bricks", "minecraft:stone_brick_stairs", "minecraft:stone_brick_slab", "minecraft:stone_brick_wall"),
    "draugr": (r"^(groidcinematics:mb_.*|minecraft:(stone|stone_bricks|cracked_stone_bricks|mossy_stone_bricks|chiseled_stone_bricks|cobblestone.*|mossy_cobblestone.*|stone_brick_.*|stone_stairs|stone_slab|smooth_stone.*|packed_ice|snow.*|spruce_.*))$",
               "minecraft:stone", "minecraft:stone_bricks", "minecraft:stone_brick_stairs", "minecraft:stone_brick_slab", "minecraft:stone_brick_wall"),
    "asterion": (r"^groidcinematics:asterion_.*$", A + "ancient_stone", A + "ancient_bricks", A + "ancient_stone_stairs", A + "ancient_stone_slab", A + "ancient_brick_wall"),
}
ODD = ("bush", "fire", "pressure_plate", "sign", "flower", "fern", "grass", "web", "button", "lever", "carpet", "candle", "pot", "banner", "vine", "leaves", "sapling", "mushroom", "torch", "hopper")
DRESSED = ("brick", "tile", "polished", "cut_", "chiseled", "smooth", "quartz", "planks", "pillar")


def palette(R, set_):
    ok, mass, brick, stairs, slab, wall = SETS[set_]
    ok = re.compile(ok)
    n = collections.Counter()
    for q, (b, pr) in list(R.b.items()):
        if COMMON.match(b) or ok.match(b): continue
        name = b.split(":")[-1]
        if any(k in name for k in ODD): R.b[q] = ("minecraft:air", {})
        elif name.endswith("_stairs"): R.b[q] = (stairs, {k: v for k, v in pr.items() if k in ("facing", "half", "shape")})
        elif name.endswith("_slab"): R.b[q] = (slab, {k: v for k, v in pr.items() if k == "type"})
        elif name.endswith(("_wall", "_fence", "_fence_gate", "_bars")): R.b[q] = (wall, {})
        elif name.endswith(("_door", "_trapdoor")): R.b[q] = ("minecraft:air", {})
        else: R.b[q] = (brick if any(k in name for k in DRESSED) else mass, {})
        n[name] += 1
    return n


def floor_in(R, door):
    """The floor block's height just inside a doorway, its middle cell, one and two in: the higher where they differ by a slab's worth of step."""
    x, y, z = door
    dx, dz = INWARD[R.b[door][1].get("orientation", "north_up").split("_")[0]]
    def get(q): return R.b.get(q, ("minecraft:air", {}))[0]
    def solid(q): return FX.holds(get(q)) and not FX.is_fluid(get(q))
    out = []
    for k in (1, 2, 3, 4):                                                                          # the floor walked on, a few cells in: a short dip or lip at the threshold does not count
        cx, cz = x + dx * k, z + dz * k
        if not R.inside(cx, y, cz): continue
        c = y + 1                                                                                   # from head height: never so high that a low hallway's ceiling reads as its floor
        while c >= 0 and not solid((cx, c, cz)): c -= 1
        if c >= 0: out.append(c)
    if not out: return -1, (dx, dz)
    return collections.Counter(out[1:] or out).most_common(1)[0][0], (dx, dz)


def dip(R, d, f):
    """Whether a cell just inside doorway {d} is lower than the floor {f} it opens onto."""
    dx, dz = INWARD[R.b[d][1].get("orientation", "north_up").split("_")[0]]
    for k in (1, 2, 3):
        q = (d[0] + dx * k, f, d[2] + dz * k)
        if R.inside(*q) and not FX.holds(R.b.get(q, ("minecraft:air", {}))[0]): return True
    return False


def move_plan(R):
    """Each doorway and the height it should lie at, or None to wall it up: {door: new y}."""
    plan = {}
    for d, (n, pr) in list(R.b.items()):
        if not n.endswith("jigsaw"): continue
        if pr.get("orientation", "north_up").split("_")[0] not in INWARD: continue
        f, _ = floor_in(R, d)
        if f == d[1] and dip(R, d, f): plan[d] = f
        if f < 0: continue
        if f == d[1]:                                                                               # at the right height, but with a dip just inside: fill it
            fx, fz = _[0], _[1]
            continue
        if f < d[1] and d[1] - f <= 4: plan[d] = f                                                  # the door stands above the floor: it comes down
        elif f == d[1] + 1: plan[d] = f                                                             # the floor rises a block behind it: it goes up. More than that is a wall: join_doors closes it
    return plan


def apply(R, plan):
    def get(q): return R.b.get(q, ("minecraft:air", {}))[0]
    moved = 0
    for d, y in plan.items():
        if d not in R.b or not R.b[d][0].endswith("jigsaw"): continue
        face = R.b[d][1].get("orientation", "north_up").split("_")[0]
        dx, dz = INWARD[face]
        sx, sz = abs(dz), abs(dx)
        tile = FX._wall(R)
        nd = (d[0], y, d[2])
        state, nbt = R.b[d], R.nbt.pop(d, None)
        R.b[d] = ("minecraft:air", {})
        lo, hi = min(d[1], y), max(d[1], y)
        for s in (-2, -1, 0, 1, 2):                                                                 # the threshold, one cell deep: floor at the new height, air over it
            cx, cz = d[0] + sx * s, d[2] + sz * s
            top = hi + 3 if y > d[1] else d[1] + 3
            is_way = not FX.holds(get((cx, d[1] + 1, cz))) or s == 0 or abs(s) == 1
            if not is_way: continue
            if R.inside(cx, y, cz) and not FX.holds(get((cx, y, cz))): R.b[(cx, y, cz)] = (tile, {})
            for c in range(y + 1, y + 4):
                if abs(s) <= 1 and R.inside(cx, c, cz) and not get((cx, c, cz)).endswith("jigsaw"): R.b[(cx, c, cz)] = ("minecraft:air", {})
        for k in (1, 2, 3):                                                                         # the threshold's dip filled to the floor walked on, so the way in is flush
            for s in (-2, -1, 0, 1, 2):
                cx, cz = d[0] + dx * k + sx * s, d[2] + dz * k + sz * s
                if R.inside(cx, y, cz) and not FX.holds(get((cx, y, cz))) and not FX.holds(get((cx, y + 1, cz))) and not FX.holds(get((cx, y + 2, cz))): R.b[(cx, y, cz)] = (tile, {})
        for k in (1,):                                                                              # and the cell behind it: no lip left to trip on
            for s in (-1, 0, 1):
                cx, cz = d[0] + dx * k + sx * s, d[2] + dz * k + sz * s
                for c in range(y + 1, y + 3):
                    if R.inside(cx, c, cz) and not FX.is_fluid(get((cx, c, cz))) and not get((cx, c, cz)).endswith(("_stairs", "_slab")): R.b[(cx, c, cz)] = ("minecraft:air", {})
        R.b[nd] = state
        if nbt is not None: R.nbt[nd] = nbt
        moved += 1
    return moved


ONLY = re.compile(os.environ["ROOM_ONLY"]) if os.environ.get("ROOM_ONLY") else None           # a regex of room ids: a fix to a few rooms need not walk every room


def main():
    args = sys.argv[1:]
    dry = "--dry" in args
    sets = [a for a in args if a != "--dry"]
    data = json.load(open(THEMES, encoding="utf-8"))
    for t in data["themes"]:
        s = t["id"]
        if sets and s not in sets: continue
        doors = 0
        odd = collections.Counter()
        for r in t["rooms"]:
            if ONLY and not ONLY.search(r["id"]): continue
            name = r["template"].split(":")[1]
            if not os.path.exists(os.path.join(K.STRUCTURES, name + ".nbt")): continue
            R = room_edit.load(name)
            plan = move_plan(R)
            changed = False
            if r["id"].startswith(("wrd_", "epic_")):
                c = palette(R, s)
                odd.update(c)
                changed = bool(c)
            if plan:
                doors += apply(R, plan)
                changed = True
            if dry or not changed: continue
            room_edit.save(R, name)
            for v in r.get("variants", []):
                vn = v.split(":")[1]
                V = room_edit.load(vn)
                if apply(V, plan): room_edit.save(V, vn)
        print(f"{s}: {doors} doorways levelled; blocks changed {sum(odd.values())}: {odd.most_common(10)}")


if __name__ == "__main__":
    main()
