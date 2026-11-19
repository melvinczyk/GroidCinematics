"""Hand-building delve rooms (the 2026-11-19 audit, docs/delve/ROOM_AUDIT.md): a block-by-block editor for a room file, the checks
the owner's complaints became, and cutaway copies for the structure MCP to render.

    from hand_room import Ed, shell, trim_base, leaks, seal, fill_interior, lint
    E = Ed("work/room.nbt")                          # any structure .nbt
    E.s(x, y, z, "stone_brick_stairs[facing=north,half=top]")
    E.fill(x1, y1, z1, x2, y2, z2, "air")
    E.save()                                         # absent cells stay absent (never placed)

CLI (from GroidWorld/):
    python tools/hand_room.py cut  <room.nbt> <out.nbt> [--near ne|sw] [--top Y] [--pad N]   # cutaway for the MCP render
    python tools/hand_room.py lint <room.nbt> ...                                            # the owner's defects, with coordinates
    python tools/hand_room.py leaks <room.nbt> ...                                           # holes from the room to outside
    python tools/hand_room.py set <set> [room ...]                                           # lint every room of a set

Nothing here fixes a room by itself: every change is a coordinate chosen by hand. `lint` and `leaks` only report.
Absent cells: a room file lists only what it places. Cells outside the walls are left out (structure void), so a room is never
"wrapped" in a solid box; the delve places rooms into the Memory dimension's void with no block updates (Floor.java, flag 2), so states
written here (fence and wall connections, vines, stair shapes) are exactly what the player sees.
"""
import argparse, collections, glob, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K, room_edit

K.declutter = lambda R: None          # delve_kit's blanket declutter pass must never touch a hand-built room
STRUCT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "src/main/resources/data/groidcinematics/structures")
VOID = "minecraft:structure_void"


def parse(st):
    """'stone_brick_stairs[facing=north,half=top]' -> ('minecraft:stone_brick_stairs', {...}); a namespace is kept if given."""
    if "[" in st:
        n, p = st[:-1].split("[", 1)
        props = dict(kv.split("=") for kv in p.split(",") if kv)
    else:
        n, props = st, {}
    if ":" not in n: n = "minecraft:" + n
    return n, props


class Ed:
    """A room file in memory: R.b = {(x, y, z): (name, props)}, R.nbt = block entity data (jigsaws, chests). Absent = not placed."""
    def __init__(s, path):
        s.path = path
        s.R = room_edit.load(None, file=path)

    def g(s, x, y, z):
        """Short block name at a cell; 'air' for absent cells too (use `(x,y,z) in E.R.b` to tell them apart)."""
        return s.R.b.get((x, y, z), ("minecraft:air", {}))[0].split(":")[-1]

    def s(s, x, y, z, st):
        n, p = parse(st)
        s.R.b[(x, y, z)] = (n, p)
        s.R.nbt.pop((x, y, z), None)

    def fill(s, x1, y1, z1, x2, y2, z2, st, only=None):
        for x in range(min(x1, x2), max(x1, x2) + 1):
            for y in range(min(y1, y2), max(y1, y2) + 1):
                for z in range(min(z1, z2), max(z1, z2) + 1):
                    if only is None or s.g(x, y, z) in only: s.s(x, y, z, st)

    def jigsaws(s):
        return {p: (v, s.R.nbt.get(p)) for p, v in s.R.b.items() if v[0].endswith("jigsaw")}

    def save(s, path=None):
        """Write the file; absent cells stay absent (never written as air)."""
        p = path or s.path
        R = s.R
        for x in range(R.sx):
            for y in range(R.sy):
                for z in range(R.sz):
                    if (x, y, z) not in R.b: R.b[(x, y, z)] = (VOID, {})
        R.write("", "", path=p)
        for k in [q for q, v in R.b.items() if v[0] == VOID]: del R.b[k]
        drop_void(p)


def drop_void(path):
    """Leave structure_void positions out of the file, so they are never placed."""
    import nbtlib
    f = nbtlib.load(path, gzipped=True)
    vi = [i for i, e in enumerate(f["palette"]) if str(e["Name"]) == VOID]
    if not vi: return 0
    keep = nbtlib.List[nbtlib.Compound]([b for b in f["blocks"] if int(b["state"]) not in vi])
    n = len(f["blocks"]) - len(keep)
    f["blocks"] = keep
    f.save(path, gzipped=True)
    return n


def shell(E, keep=2, ylo=1):
    """After carving a room out of a filled box: drop every solid cell farther than {keep} from the room's air. Walls end up {keep} thick
    and nothing wraps the room. Use it once, right after carving, before dressing."""
    R = E.R
    air = {p for p, (n, _) in R.b.items() if n.split(":")[-1] in ("air", "cave_air")}
    near = set()
    for (x, y, z) in air:
        for dx in range(-keep, keep + 1):
            for dy in range(-keep, keep + 1):
                for dz in range(-keep, keep + 1): near.add((x + dx, y + dy, z + dz))
    n = 0
    for p, (nm, _) in list(R.b.items()):
        if nm.split(":")[-1] not in ("air", "cave_air") and p not in near and p[1] >= ylo and not nm.endswith("jigsaw"):
            del R.b[p]; R.nbt.pop(p, None); n += 1
    return n


def trim_base(E):
    """Drop base cells (y <= 1) with nothing of the room over them (the slab a carved box leaves outside its walls)."""
    R = E.R
    cols = {(x, z) for (x, y, z), (n, _) in R.b.items() if y >= 2}
    k = [p for p, (n, _) in R.b.items() if p[1] <= 1 and (p[0], p[2]) not in cols and not n.endswith("jigsaw")]
    for p in k: del R.b[p]
    return len(k)


SEE_THROUGH = ("leaves", "glass", "bars", "fence", "chain", "vine", "lantern", "roots", "_pane", "icicle", "cobweb", "carpet", "_slab",
               "_stairs", "trapdoor", "fern", "azalea", "lichen", "candle", "torch", "_wall", "bamboo", "dripleaf", "bush", "campfire")


def see_through(b):
    if b in ("air", "cave_air", "light", "water", "ice", "grass", "tall_grass", "snow", "lily_pad"): return True
    if b.endswith(("_block", "bricks", "_planks", "_log", "_wood")) or b in ("packed_ice", "blue_ice"): return False
    return any(k in b for k in SEE_THROUGH)


def leaks(E):
    """Absent cells next to the room's air or anything see-through: the holes a player would see the outside through.
    Doorway mouths on the box face are not leaks."""
    R = E.R
    out = set()
    doors = [p for p, (n, _) in R.b.items() if n.endswith("jigsaw")]
    for (x, y, z), (n, _) in R.b.items():
        if not see_through(n.split(":")[-1]): continue
        for d in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
            q = (x + d[0], y + d[1], z + d[2])
            if q in R.b: continue
            if q[1] < 0: continue
            if (q[0] in (-1, R.sx) or q[2] in (-1, R.sz)) and any(abs(q[0] - j[0]) <= 3 and abs(q[2] - j[2]) <= 3 and q[1] <= j[1] + 6 for j in doors):
                continue
            out.add(q)
    return out


def seal(E, pick):
    """Fill every leak inside the box with pick((x, y, z)) -> block state (choose it to match the wall it closes)."""
    n = 0
    for q in sorted(leaks(E)):
        x, y, z = q
        if 0 <= x < E.R.sx and 0 <= y < E.R.sy and 0 <= z < E.R.sz:
            E.s(x, y, z, pick(q)); n += 1
    return n


def fill_interior(E):
    """Absent cells enclosed by the room (not reachable from the box's outside through absent cells) become air, so the room clears
    whatever it is placed over. Run after the room is sealed."""
    R = E.R
    from collections import deque
    seen, q = set(), deque()
    for x in range(-1, R.sx + 1):
        for y in range(-1, R.sy + 1):
            for z in range(-1, R.sz + 1):
                if x in (-1, R.sx) or y in (-1, R.sy) or z in (-1, R.sz):
                    seen.add((x, y, z)); q.append((x, y, z))
    while q:
        x, y, z = q.popleft()
        for d in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
            p = (x + d[0], y + d[1], z + d[2])
            if p in seen or not (0 <= p[0] < R.sx and 0 <= p[1] < R.sy and 0 <= p[2] < R.sz) or p in R.b: continue
            seen.add(p); q.append(p)
    n = 0
    for x in range(R.sx):
        for y in range(R.sy):
            for z in range(R.sz):
                if (x, y, z) not in R.b and (x, y, z) not in seen: R.b[(x, y, z)] = ("minecraft:air", {}); n += 1
    return n


# ---- the owner's defects, reported with coordinates (never fixed here)
AIRS = {"air", "cave_air", "structure_void", "light"}
NEEDS_FLOOR = ("candle", "pressure_plate", "carpet", "button", "sea_pickle", "rail", "lily_pad", "flower_pot", "potted_", "book_pile", "pebbles",
               "ingot_pile", "skull", "decorated_pot", "redstone_wire", "snow", "fern", "sapling", "mushroom", "dead_bush", "azalea")
NOT_FLOOR = ("wall_torch", "wall_head", "wall_skull", "wall_banner", "ladder", "vine", "lichen", "hanging", "_wall_rack", "wall_platform", "leaves")
CONNECT = ("fence", "_wall", "_pane", "iron_bars")
VEC = {"north": (0, -1), "south": (0, 1), "east": (1, 0), "west": (-1, 0)}
CCW = {"north": "west", "west": "south", "south": "east", "east": "north"}
OPP = {"north": "south", "south": "north", "east": "west", "west": "east"}


def stair_shape(E, x, y, z):
    """The shape the game itself gives a stair at (x, y, z) from its neighbours (StairBlock.getStairsShape, 1.20.1). Rooms are placed
    with no shape updates, so a stair whose written shape differs from this shows as a wrong corner or a straight piece in a bend."""
    def st(p):
        n, pr = E.R.b.get(p, ("minecraft:air", {}))
        return pr if n.endswith("_stairs") else None
    me = st((x, y, z)); f = me["facing"]; h = me.get("half", "bottom")
    def free(d):                      # canTakeShape: the cell that side is not a stair facing and halved like this one
        o = st((x + VEC[d][0], y, z + VEC[d][1]))
        return o is None or o["facing"] != f or o.get("half", "bottom") != h
    a = st((x + VEC[f][0], y, z + VEC[f][1]))
    if a and a.get("half", "bottom") == h and a["facing"] not in (f, OPP[f]) and free(OPP[a["facing"]]):
        return "outer_left" if a["facing"] == CCW[f] else "outer_right"
    b = st((x - VEC[f][0], y, z - VEC[f][1]))
    if b and b.get("half", "bottom") == h and b["facing"] not in (f, OPP[f]) and free(b["facing"]):
        return "inner_left" if b["facing"] == CCW[f] else "inner_right"
    return "straight"


def lint(path):
    E = Ed(path); R = E.R; g = E.g
    out = collections.defaultdict(list)
    for (x, y, z), (n, pr) in R.b.items():
        b = n.split(":")[-1]
        if b in AIRS: continue
        if b == "chain" and pr.get("axis", "y") == "y" and g(x, y + 1, z) in AIRS: out["chain open above"].append((x, y, z))
        if b.endswith("lantern") and pr.get("hanging") == "true" and g(x, y + 1, z) in AIRS: out["lantern hangs from air"].append((x, y, z))
        if b.endswith("lantern") and pr.get("hanging") != "true" and g(x, y - 1, z) in AIRS: out["lantern floats"].append((x, y, z))
        if y > 0 and any(k in b for k in NEEDS_FLOOR) and not b.endswith("_block") and not any(k in b for k in NOT_FLOOR) and g(x, y - 1, z) in AIRS:
            out["floats: " + b].append((x, y, z))
        if b.endswith("pressure_plate"): out["pressure plate"].append((x, y, z))
        if b.endswith("_stairs") and "facing" in pr:
            want = stair_shape(E, x, y, z)
            if pr.get("shape", "straight") != want: out["stair shape (has -> game makes)"].append((x, y, z, pr.get("shape", "straight"), want))
        if any(k in b for k in CONNECT) and not b.endswith(("wall_torch", "wall_banner", "wall_rack", "wall_platform")):
            for d, (dx, dz) in (("north", (0, -1)), ("south", (0, 1)), ("east", (1, 0)), ("west", (-1, 0))):
                st = pr.get(d)
                if st is None: continue
                if st not in ("false", "none") and g(x + dx, y, z + dz) in AIRS: out["connects to air: " + b].append((x, y, z, d))
                if st in ("false", "none") and any(k in g(x + dx, y, z + dz) for k in CONNECT): out["not joined: " + b].append((x, y, z, d))
    for (x, y, z), (n, pr) in [(p, v) for p, v in R.b.items() if v[0].endswith("jigsaw")]:
        o = pr.get("orientation", "").split("_")[0]
        for h in range(1, 4):
            for w in (-1, 0, 1):
                for depth in (0, 1, 2):
                    dx = w if o in ("north", "south") else {"east": -depth, "west": depth}.get(o, 0)
                    dz = w if o in ("east", "west") else {"south": -depth, "north": depth}.get(o, 0)
                    b = g(x + dx, y + h, z + dz)
                    if b not in AIRS and "concrete" not in b and "door" not in b: out["doorway blocked"].append((x + dx, y + h, z + dz, b))
    L = leaks(E)
    if L: out["leak to outside"] = sorted(L)
    return out


def cut(src, out, near="ne", top=None, pad=None):
    """A cutaway copy for the MCP `render`: the camera-side walls and everything over {top} left out. The MCP's view names the far
    corner: view 'ne' looks from the south-west, so leave out low x and high z (near='ne'); view 'sw' looks from the north-east
    (near='sw': leave out high x and low z). pad = how many cells of wall to strip (default: up to the first air)."""
    E = Ed(src); R = E.R
    air = [p for p, (n, _) in R.b.items() if n.split(":")[-1] in ("air", "cave_air")]
    if pad is None:
        xa = min(p[0] for p in air); xb = max(p[0] for p in air); za = min(p[2] for p in air); zb = max(p[2] for p in air)
    else:
        xa, xb, za, zb = pad, R.sx - 1 - pad, pad, R.sz - 1 - pad
    for p in list(R.b):
        x, y, z = p
        gone = (x < xa or z > zb) if near == "ne" else (x > xb or z < za)
        if gone or (top is not None and y > top): del R.b[p]
    E.save(out)


if __name__ == "__main__":
    a = argparse.ArgumentParser()
    a.add_argument("cmd", choices=("cut", "lint", "leaks", "set"))
    a.add_argument("args", nargs="+")
    a.add_argument("--near", default="ne"); a.add_argument("--top", type=int); a.add_argument("--pad", type=int)
    o = a.parse_args()
    if o.cmd == "cut":
        cut(o.args[0], o.args[1], o.near, o.top, o.pad); print(o.args[1])
    elif o.cmd in ("lint", "leaks"):
        for p in o.args:
            r = lint(p) if o.cmd == "lint" else {"leak to outside": sorted(leaks(Ed(p)))}
            print(f"== {os.path.basename(p)}: " + ("ok" if not any(r.values()) else ""))
            for k, v in sorted(r.items()):
                if v: print(f"   {k} x{len(v)}: {v[:8]}")
    else:
        st, names = o.args[0], o.args[1:]
        files = [os.path.join(STRUCT, st, "delve", n + ".nbt") for n in names] or sorted(glob.glob(os.path.join(STRUCT, st, "delve", "*.nbt")))
        for p in files:
            r = lint(p)
            print(f"== {os.path.basename(p)[:-4]}: " + ("ok" if not r else ""))
            for k, v in sorted(r.items()): print(f"   {k} x{len(v)}: {v[:8]}")
