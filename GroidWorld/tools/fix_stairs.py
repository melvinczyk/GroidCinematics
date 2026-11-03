"""Turns stairs that lead nowhere the right way round, in the rooms of a folder (or single files).

    python tools/fix_stairs.py <folder | file.nbt> ... [--apply]

A stair that belongs to a flight (stairs beside it, or above and below it in line) and fails the MCP's walk check (its top steps onto a drop, a wall, a fence; its
bottom cannot be entered) is tried facing the other three ways; the first way that passes is kept. Rails, fences, walls and bars across a flight's landing or foot are taken out. A stair alone (a cornice, a trim, an eave) is left as it is, and
so is one no direction mends: both are listed, to be looked at in game. Without --apply nothing is written. Run from GroidWorld/.
"""
import glob, os, sys

MCP = os.environ.get("MCSTRUCT_REPO", os.path.expanduser("~/Documents/minecraft-structure-mcp"))
sys.path.insert(0, MCP)
from mcstructure_mcp.structure import Structure, parse_state, format_state
from mcstructure_mcp import walkable


MARKS = ("white_concrete", "light_gray_concrete", "gray_concrete", "black_concrete", "yellow_concrete", "cyan_concrete", "structure_block")


def load(f):
    """A room as the game places it: spawn markers and event blocks are taken out when a room is placed, so they count as air here."""
    s = Structure.load(f)
    for p, st in list(s.blocks.items()):
        if st.split("[")[0].split(":")[-1] in MARKS: s.blocks[p] = "minecraft:air"
    return s

FACE = walkable.FACING
OPP = {"north": "south", "south": "north", "east": "west", "west": "east"}
ALT = {"north": ("south", "east", "west"), "south": ("north", "east", "west"), "east": ("west", "north", "south"), "west": ("east", "north", "south")}


def stairs_at(s, pos):
    st = s.blocks.get(pos)
    if st is None: return None
    name, props = parse_state(st)
    return props if name.endswith("_stairs") and props.get("half", "bottom") == "bottom" else None


def flightlike(s, pos, props):
    """Part of a flight: a stair of its own facing beside it, or one a step up or down in its line."""
    x, y, z = pos
    f = props.get("facing", "north")
    dx, dz = FACE[f]
    for (ox, oy, oz) in ((-dz, 0, dx), (dz, 0, -dx), (dx, 1, dz), (-dx, -1, -dz)):
        n = stairs_at(s, (x + ox, y + oy, z + oz))
        if n is not None and n.get("facing") == f: return True
    return False


THIN = ("_wall", "_fence", "iron_bars", "_pane", "chain", "lantern", "_trapdoor", "ladder", "vine", "rail", "_sign", "_banner", "candle", "torch")


def thin(state):
    n = (state or "minecraft:air").split("[")[0].split(":")[-1]
    return any(k in n for k in THIN) and not n.endswith("_stairs")


def inline(s, pos, props):
    """A step of a flight: another stair of its facing a step up or down in its line."""
    x, y, z = pos
    f = props["facing"]
    dx, dz = FACE[f]
    for q in ((x + dx, y + 1, z + dz), (x - dx, y - 1, z - dz)):
        n = stairs_at(s, q)
        if n is not None and n.get("facing") == f: return True
    return False


def open_ways(s):
    """A flight's last step must step out onto something open, and its first be entered: a railing, a fence, a wall or bars standing on the landing or at the foot
    (a rail the gallery's edge left across the way) is taken out. Returns how many blocks."""
    n = 0
    for pos, st in list(s.blocks.items()):
        props = stairs_at(s, pos)
        if props is None or not inline(s, pos, props): continue
        x, y, z = pos
        dx, dz = FACE[props["facing"]]
        top = stairs_at(s, (x + dx, y + 1, z + dz))
        cells = []
        if top is None: cells += [(x + dx, y + 1, z + dz), (x + dx, y + 2, z + dz)]                       # the landing: feet and head
        if stairs_at(s, (x - dx, y - 1, z - dz)) is None: cells += [(x - dx, y, z - dz), (x - dx, y + 1, z - dz)]   # the foot of the flight
        for c in cells:
            if s.inside(*c) and thin(s.blocks.get(c)):
                s.blocks[c] = "minecraft:air"
                s.block_nbt.pop(c, None)
                n += 1
    return n


def groups(s):
    """Flights: stairs of one facing joined side by side (a wide flight) or a step up in line (the flight's length)."""
    todo = {p for p, st in s.blocks.items() if stairs_at(s, p) is not None}
    out = []
    while todo:
        seed = todo.pop()
        f = stairs_at(s, seed)["facing"]
        dx, dz = FACE[f]
        grp, stack = [seed], [seed]
        while stack:
            x, y, z = stack.pop()
            for q in ((x - dz, y, z + dx), (x + dz, y, z - dx), (x + dx, y + 1, z + dz), (x - dx, y - 1, z - dz)):
                if q in todo and stairs_at(s, q)["facing"] == f:
                    todo.discard(q)
                    grp.append(q)
                    stack.append(q)
        out.append((f, grp))
    return out


def trouble(s, grp):
    c = walkable.Checker(s)
    n = 0
    for p in grp:
        n += len(c.stair(p, stairs_at(s, p) or {}))
    return n


def turn(s, grp, f):
    for p in grp:
        name, props = parse_state(s.blocks[p])
        s.blocks[p] = format_state(name, dict(props, facing=f))


def fix(s):
    """Turns whole flights; returns (flights turned, stairs left alone because they stand singly, stairs of flights no way mends)."""
    turned = alone = stuck = 0
    for f, grp in groups(s):
        before = trouble(s, grp)
        if not before: continue
        if len(grp) < 3:
            alone += len(grp)
            continue
        best = (before, f)
        for g in ALT[f]:
            turn(s, grp, g)
            n = trouble(s, grp)
            if n < best[0]: best = (n, g)
            turn(s, grp, f)
        if best[1] != f and best[0] * 4 <= before:
            turn(s, grp, best[1])
            turned += 1
            if best[0]: stuck += best[0]
        else:
            stuck += before
    return turned, alone, stuck


def rooms(args):
    for a in args:
        if os.path.isdir(a): yield from sorted(glob.glob(os.path.join(a, "*.nbt")))
        else: yield a


def main(argv):
    apply = "--apply" in argv
    tot = [0, 0, 0]
    for f in rooms([a for a in argv if not a.startswith("--")]):
        s = load(f)
        before = len(walkable.check(s)[0])
        o = open_ways(s)
        t, a, k = fix(s)
        t += o
        after = len(walkable.check(s)[0])
        if before:
            print(f"{os.path.basename(f):34} problems {before:4} -> {after:4}  turned {t:3}  alone {a:3}  left {k:3}")
        for i, v in enumerate((t, a, k)): tot[i] += v
        if apply and t: s.save(f)
    print(f"-- flights turned {tot[0]}, stairs left alone (fewer than three together) {tot[1]}, problems no direction mends {tot[2]}" + ("" if apply else "  (dry run: nothing written)"))


if __name__ == "__main__":
    main(sys.argv[1:])
