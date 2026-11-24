"""Support checks for the memory arenas (tools/hand_builds/memory_*.py): what would float, fall or pop off in game.
The owner found props hovering one block over a sunken floor and every lantern on the ground after the first block update. So:
- `settle(E, cells)`: drop each prop in `cells` (or every prop) straight down onto the first block under it. Used once, at the end of a
  build, for props placed by floor height guesses; a prop with nothing under it at all is reported, not moved.
- `check(E)`: report-only. Islands (blocks joined to nothing that reaches the ground), props over air, hanging lanterns with no chain
  or block over them, chains that end on air, banners/ladders/vines/torches with nothing behind them, candles on slabs or air.
CLI: python tools/hand_builds/support.py <room.nbt> ...   (prints every problem with its cells; exit 1 if any)"""
import sys, os, collections
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H

NON = {"air", "cave_air", "structure_void", "barrier", "light", "water", "lava"}
PROPS = ("anvil", "smithing_table", "grindstone", "stonecutter", "barrel", "chest", "crafting_table", "cauldron", "flower_pot", "potted_",
         "candle", "skull", "head", "bed", "carpet", "lantern", "campfire", "bell", "conduit", "sea_pickle", "fern", "grass", "moss_carpet",
         "rail", "snow", "_trapdoor", "_stairs", "_slab", "_fence", "fletching", "cartography", "loom", "composter", "lectern", "kelp",
         "seagrass", "coral", "dried_kelp_block", "wet_sponge")
STRUCT_OK_OVER_AIR = ("_stairs", "_slab", "_fence", "_trapdoor")      # these may also be cornices, arches, shelves: only reported if islands


def name(E, p): return E.g(*p)
def solid(E, p): return p in E.R.b and name(E, p) not in NON
def props_of(E, p): return E.R.b[p][1] if p in E.R.b else {}
def full_top(E, p):
    """Can something stand on top of p (a sturdy top face)?"""
    if not solid(E, p): return False
    n = name(E, p); pr = props_of(E, p)
    if n.endswith("_slab"): return pr.get("type") in ("top", "double")
    if n.endswith("_stairs"): return pr.get("half") == "top"
    if n in ("chain", "lantern", "soul_lantern", "iron_bars", "scaffolding") or "candle" in n or "skull" in n or "carpet" in n \
            or n.endswith(("_fence", "_wall", "_trapdoor", "_pane", "_button", "_banner", "vine", "ladder")) or n in ("snow",):
        return False
    return True


def is_prop(n): return any(k in n for k in PROPS) and not n.endswith("_block") or n in ("dried_kelp_block", "wet_sponge")


def check(E):
    R = E.R; out = collections.OrderedDict()
    def bad(kind, p): out.setdefault(kind, []).append(p)
    cells = [p for p in R.b if solid(E, p)]
    # islands: flood from every solid block on the bottom two layers through face neighbours (water counts as joining: kelp stands in it)
    ground = collections.deque(p for p in cells if p[1] <= 1)
    seen = set(ground)
    while ground:
        x, y, z = ground.popleft()
        for d in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
            q = (x + d[0], y + d[1], z + d[2])
            if q in R.b and q not in seen and (name(E, q) not in NON or name(E, q) == "water"):
                seen.add(q); ground.append(q)
    for p in cells:
        if p not in seen: bad("island (touches nothing that reaches the ground)", p)
    for p in cells:
        x, y, z = p; n = name(E, p); pr = props_of(E, p)
        below = (x, y - 1, z); above = (x, y + 1, z)
        if n in ("lantern", "soul_lantern"):
            if pr.get("hanging") == "true":
                a = name(E, above)
                ok = (a == "chain" and props_of(E, above).get("axis") == "y") or (solid(E, above) and a not in ("chain",) and
                     not a.endswith(("_slab",)) or props_of(E, above).get("type") in ("bottom", "double")) and a != "chain"
                if a == "chain" and props_of(E, above).get("axis") != "y": ok = False
                if not solid(E, above): ok = False
                if not ok: bad("hanging lantern with nothing to hang from", p)
            elif not full_top(E, below) and name(E, below) not in ("cobblestone_wall",) and not name(E, below).endswith(("_wall", "_fence")):
                bad("lantern standing on air", p)
        elif n == "chain" and pr.get("axis") == "y":
            if not solid(E, above): bad("chain open above", p)
        elif n.endswith("wall_banner") or n == "ladder" or n.endswith("wall_torch"):
            f = pr.get("facing"); dx, dz = {"north": (0, 1), "south": (0, -1), "east": (-1, 0), "west": (1, 0)}[f]
            if not solid(E, (x + dx, y, z + dz)): bad(n + " with nothing behind it", p)
        elif n == "vine":
            if not any(pr.get(d) == "true" and solid(E, (x + v[0], y, z + v[1])) for d, v in
                       (("north", (0, -1)), ("south", (0, 1)), ("east", (1, 0)), ("west", (-1, 0)))): bad("vine on nothing", p)
        elif "candle" in n or n in ("flower_pot",) or n.startswith("potted_") or "carpet" in n or n in ("fern", "grass", "short_grass"):
            if not full_top(E, below): bad(n + " not standing on a full top", p)
        elif is_prop(n) and not n.endswith(STRUCT_OK_OVER_AIR):
            if not solid(E, below) and n not in ("kelp", "kelp_plant", "seagrass", "sea_pickle", "conduit"): bad(n + " over air", p)
    return out


def clearance(E, x, z, r=4, h=8):
    """The owner: bosses kept getting trapped. From the floor the Hall would stand a boss on at (x, z) (the lowest solid block with
    two open cells over it), every cell within `r` across and `h` up must be open (air or water). Returns the blocked cells."""
    open_ = lambda p: p not in E.R.b or (name(E, p) in ("air", "cave_air", "water", "seagrass", "kelp", "kelp_plant", "snow", "sculk_vein") or any(k in name(E, p) for k in ("candle", "skull", "carpet", "coral_fan")))
    y0 = None
    for y in range(E.R.sy - 2):
        if solid(E, (x, y, z)) and open_((x, y + 1, z)) and open_((x, y + 2, z)): y0 = y + 1; break
    if y0 is None: return [(x, -1, z)]
    return [(x + dx, y, z + dz) for dx in range(-r, r + 1) for dz in range(-r, r + 1) if dx * dx + dz * dz <= r * r
            for y in range(y0, y0 + h) if not open_((x + dx, y, z + dz))]


def settle(E, only=None):
    """Drop props straight down onto the first solid cell below (only those in `only` if given). Returns the moves made."""
    moves = []
    for p in sorted([p for p in E.R.b if is_prop(E.g(*p)) and not E.g(*p).endswith(STRUCT_OK_OVER_AIR) and "lantern" not in E.g(*p)
                     and E.g(*p) not in ("kelp", "kelp_plant", "seagrass", "sea_pickle", "rail")], key=lambda q: q[1]):
        if only is not None and p not in only: continue
        x, y, z = p
        if solid(E, (x, y - 1, z)): continue
        yy = y - 1
        while yy > 0 and not solid(E, (x, yy - 1, z)) and (x, yy - 1, z) in E.R.b or (yy > 0 and (x, yy - 1, z) not in E.R.b and yy > 0 and False):
            yy -= 1
        while yy > 0 and not solid(E, (x, yy - 1, z)): yy -= 1
        if yy <= 0: continue
        E.R.b[(x, yy, z)] = E.R.b.pop(p); moves.append((p, (x, yy, z)))
    return moves


if __name__ == "__main__":
    bad_any = False
    args = sys.argv[1:]
    boss = None
    if "--boss" in args:
        i = args.index("--boss"); boss = tuple(int(v) for v in args[i + 1].split(",")); del args[i:i + 2]
    for f in args:
        E = H.Ed(f); r = check(E)
        if boss:
            blk = clearance(E, *boss)
            if blk: r["boss spawn not clear (radius 4, 8 up)"] = blk
        print("==", os.path.basename(f), "ok" if not r else "")
        for k, v in r.items():
            bad_any = True
            print("   %s x%d: %s" % (k, len(v), v[:10]))
    sys.exit(1 if bad_any else 0)
