"""Ports a reference mod's room into a delve set (docs/delve/EXPANSION.md): load its template, crop it, remap its blocks to the set's palette,
take out what the delve cannot use (the mod's jigsaws, structure blocks and voids, spawners, redstone contraptions, the six concretes Floor reads
as spawn spots), seal the box so nothing opens on the void, turn the mod's own connectors into delve doorways, give lofts its builders reached
by a jump a ladder (delve_kit.reach_lofts), set spawn spots, and walk-check it like any hand-built room.

    from delve_port import Port
    R = Port(path, seed, palette, remap=..., box=(x0, y0, z0, x1, y1, z1), room_cls=Room).room

The reference jars are read from a scratch extract (REFS, or $DELVE_REFS): never from the repo. Each set's expansion maker names the files it ports
and what it does to each (the cut, the doorways, the fixes by hand).
"""
import os, sys, zlib

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import room_check as rc
from delve_kit import Room, FACES, INWARD, OPP, reach_lofts, auto_markers, hop_ups

REFS = os.environ.get("DELVE_REFS", os.path.join(os.path.dirname(os.path.abspath(__file__)), "refs", "extract"))
MARKER_CONCRETE = {"white_concrete", "light_gray_concrete", "gray_concrete", "black_concrete", "yellow_concrete", "cyan_concrete"}
DROP = ("jigsaw", "structure_block", "structure_void", "spawner", "command_block", "tnt", "observer", "redstone_wire", "repeater", "comparator",
        "piston", "sticky_piston", "piston_head", "moving_piston", "tripwire", "tripwire_hook", "daylight_detector", "sculk_sensor",
        "calibrated_sculk_sensor", "target", "redstone_torch", "redstone_wall_torch", "hopper", "dropper", "trial_spawner", "vault",
        "barrier", "light", "end_portal_frame", "lever")
EMPTY = {"Items", "LootTable", "LootTableSeed", "item", "components", "SpawnData", "SpawnPotentials"}


def h(x, y, z, salt=0):
    """A fixed number in [0, 1) for a cell: the same port always comes out the same."""
    return zlib.crc32(f"{x},{y},{z},{salt}".encode()) % 100000 / 100000.0


def pick(table, x, y, z, salt=0):
    if isinstance(table, str): return table
    k = h(x, y, z, salt) * sum(w for _, w in table)
    for n, w in table:
        k -= w
        if k < 0: return n
    return table[-1][0]


def full(n):
    return n if ":" in n else "minecraft:" + n


class Port:
    def __init__(self, path, seed, P, remap=None, box=None, room_cls=Room, keep_nbt=("chest", "barrel", "lectern", "sign")):
        size, g, props, nbt, _ = rc.load(path if os.path.isabs(path) else os.path.join(REFS, path))
        x0, y0, z0, x1, y1, z1 = box or (0, 0, 0, size[0] - 1, size[1] - 1, size[2] - 1)
        self.src_jigsaws = []
        R = room_cls(x1 - x0 + 1, y1 - y0 + 1, z1 - z0 + 1, seed, 0, P)
        for (x, y, z), n in g.items():
            if not (x0 <= x <= x1 and y0 <= y <= y1 and z0 <= z <= z1): continue
            X, Y, Z = x - x0, y - y0, z - z0
            short = n.split(":")[-1]
            pr = dict(props.get((x, y, z), {}))
            if short == "jigsaw":
                self.src_jigsaws.append((X, Y, Z, pr.get("orientation", "north_up").split("_")[0]))
                continue
            if short in DROP: continue
            if short in MARKER_CONCRETE: n, pr = "minecraft:" + short.replace("concrete", "terracotta"), {}       # Floor reads these six as spawn spots
            if remap:
                out = remap(n, pr, X, Y, Z)
                if out is None: continue
                n, pr = out
            if n.split(":")[-1] in rc.AIR: continue
            R.b[(X, Y, Z)] = (full(n), {k: str(v).lower() for k, v in pr.items()})
            if (x, y, z) in nbt and any(k in short for k in keep_nbt):
                d = nbt[(x, y, z)]
                if "id" in d: R.nbt[(X, Y, Z)] = (10, {"id": (8, d["id"])})                  # the container, empty: the delve fills its own loot
        self.room = R

    def seal(self, block=None, faces=("north", "south", "west", "east", "down", "up")):
        """Every cell of the box's outer skin that is air (or a fluid that would spill out) becomes {block}: the room never opens on the void."""
        R = self.room
        block = block or R.P.wall
        for x in range(R.sx):
            for y in range(R.sy):
                for z in range(R.sz):
                    edge = (("west" in faces and x == 0) or ("east" in faces and x == R.sx - 1) or ("down" in faces and y == 0) or
                            ("up" in faces and y == R.sy - 1) or ("north" in faces and z == 0) or ("south" in faces and z == R.sz - 1))
                    if not edge: continue
                    n = R.get(x, y, z).split(":")[-1]
                    if n in rc.AIR or any(f in n for f in ("water", "lava", "acid")) or not _solid(n):
                        R.set(x, y, z, pick(block, x, y, z, 7) if isinstance(block, list) else block)

    def doorways_from_jigsaws(self, min_gap=6):
        """A delve doorway where the mod had a connector on the box's face: its floor is the walkable block under the opening. Returns [(face, along, y)]."""
        R = self.room
        out = []
        for (x, y, z, face) in self.src_jigsaws:
            on = {"north": z == 0, "south": z == R.sz - 1, "west": x == 0, "east": x == R.sx - 1}.get(face)
            if not on: continue
            along = x if face in ("north", "south") else z
            along = max(3, min((R.sx if face in ("north", "south") else R.sz) - 4, along))
            fy = self.floor_at(face, along, y)
            if fy is None: continue
            if any(f == face and abs(a - along) < min_gap for f, a, _ in out): continue
            out.append((face, along, fy))
        return out

    def floor_at(self, face, along, y_hint):
        """The floor block height just inside the face at {along}: the first solid with two of air over it, searching from y_hint down then up."""
        R = self.room
        dx, dz = INWARD[face]
        x, z = {"north": (along, 0), "south": (along, R.sz - 1), "west": (0, along), "east": (R.sx - 1, along)}[face]
        x, z = x + dx * 2, z + dz * 2
        for y in list(range(min(R.sy - 4, y_hint), 0, -1)) + list(range(y_hint + 1, R.sy - 4)):
            if _solid(R.get(x, y, z).split(":")[-1]) and R.is_air(x, y + 1, z) and R.is_air(x, y + 2, z): return y
        return None


def _solid(n):
    return n not in rc.AIR and not any(k in n for k in rc.PASS)


def _tag(v):
    """A parsed NBT value back into delve_kit's (type, value) form."""
    if isinstance(v, dict): return (10, {k: _tag(x) for k, x in v.items()})
    if isinstance(v, bool): return (1, int(v))
    if isinstance(v, int): return (3, v) if -2 ** 31 <= v < 2 ** 31 else (4, v)
    if isinstance(v, float): return (6, v)
    if isinstance(v, str): return (8, v)
    if isinstance(v, bytes): return (7, v)
    if isinstance(v, list):
        if not v: return (9, (10, []))
        t = _tag(v[0])[0]
        return (9, (t, [_tag(x)[1] for x in v]))
    raise TypeError(type(v))


def door_through(R, face, along, y, depth=6):
    """A delve doorway at floor y, and the way in from it cut {depth} deep (the mod's corridor stub may be solid rock in our box): a 3 wide,
    3 high passage, floored where the floor is missing."""
    dx, dz = INWARD[face]
    x, z = {"north": (along, 0), "south": (along, R.sz - 1), "west": (0, along), "east": (R.sx - 1, along)}[face]
    sx, sz = (1, 0) if face in ("north", "south") else (0, 1)
    for d in range(depth):
        for s in (-1, 0, 1):
            xx, zz = x + dx * d + sx * s, z + dz * d + sz * s
            if not R.inside(xx, y, zz): continue
            if R.is_air(xx, y, zz) or not _solid(R.get(xx, y, zz).split(":")[-1]): R.set(xx, y, zz, R.P.door["final"])
            for up in (1, 2, 3):
                n = R.get(xx, y + up, zz).split(":")[-1]
                if not n.endswith("ladder"): R.air(xx, y + up, zz)
    R.door(face, along, y)


def fix_hops(R, rounds=6, stairs=None):
    """Where the mod's builders left a ledge a block up that is climbed only by a jump, a stair in front of it, its top flush with the ledge
    (set in the cell the climber stands in, facing the ledge). Returns how many it set."""
    stairs = stairs or R.P.stairs
    n = 0
    for _ in range(rounds):
        inner, seen, _, _, w = R.walk()
        hops = hop_ups(R, w, seen, inner)
        if not hops: break
        done = False
        for (tx, ty, tz) in hops:
            for f, (dx, dz) in FACES.items():
                fx, fz = tx - dx, tz - dz                                                # the cell the climber stands in, below the ledge
                if (fx, ty - 1, fz) not in seen or not R.is_air(fx, ty - 1, fz) or not R.is_air(fx, ty, fz) or not R.is_air(fx, ty + 1, fz): continue
                R.set(fx, ty - 1, fz, stairs, facing=f, half="bottom")
                n += 1; done = True
                break
        if not done: break
    return n


def finish(R, label, lofts=10, markers=6):
    """The common end of a port: stairs where a ledge is climbed by a jump, ladders to lofts reached only by one, spawn spots where it has too few."""
    fix_hops(R)
    n = reach_lofts(R, most=lofts, label=label)
    fix_hops(R)
    auto_markers(R, n=markers)
    return n


def stamp(R, path, ox, oy, oz, remap=None, air=False, rot=0):
    """Sets a reference structure's blocks into a room at (ox, oy, oz) (its corner): a mod's small building or set piece (an Alex's Caves ruin,
    a WDA crane) placed whole inside a hall drawn here. {air}: its air cells clear the room's blocks too (a shell carved round it). {rot}: quarter
    turns clockwise seen from above (stairs and facings are turned with it). Jigsaws, spawners and the six marker concretes are left out."""
    size, g, props, nbt, _ = rc.load(path if os.path.isabs(path) else os.path.join(REFS, path))
    sx, sy, sz = size
    if air:
        for x in range(sx):
            for y in range(sy):
                for z in range(sz):
                    tx, tz = _rot(x, z, sx, sz, rot)
                    if (x, y, z) not in g: R.air(ox + tx, oy + y, oz + tz)
    for (x, y, z), n in g.items():
        short = n.split(":")[-1]
        if short in DROP or short == "jigsaw": continue
        pr = dict(props.get((x, y, z), {}))
        if short in MARKER_CONCRETE: n, pr = "minecraft:" + short.replace("concrete", "terracotta"), {}       # Floor reads these six as spawn spots
        if remap:
            out = remap(n, pr, x, y, z)
            if out is None: continue
            n, pr = out
        if rot % 4: pr = _rot_props(pr, rot)
        tx, tz = _rot(x, z, sx, sz, rot)
        if R.inside(ox + tx, oy + y, oz + tz): R.b[(ox + tx, oy + y, oz + tz)] = (full(n), {k: str(v).lower() for k, v in pr.items()})
    return size


def _rot(x, z, sx, sz, rot):
    for _ in range(rot % 4):
        x, z = sz - 1 - z, x
        sx, sz = sz, sx
    return x, z


CW = {"north": "east", "east": "south", "south": "west", "west": "north"}


def _rot_props(pr, rot):
    out = dict(pr)
    for _ in range(rot % 4):
        if "facing" in out and out["facing"] in CW: out["facing"] = CW[out["facing"]]
        if "axis" in out and out["axis"] in ("x", "z"): out["axis"] = "z" if out["axis"] == "x" else "x"
        if all(k in out for k in ("north", "east", "south", "west")):
            out["north"], out["east"], out["south"], out["west"] = out["west"], out["north"], out["east"], out["south"]
        if "rotation" in out:
            try: out["rotation"] = str((int(out["rotation"]) + 4) % 16)
            except ValueError: pass
    return out


def second_door(port, doors):
    """A room the mod gave one connector gets a second doorway, on the opposite face where a floor meets it (the delve would make it a
    dead end otherwise). Returns the doorways, the new one added."""
    if len(doors) != 1: return doors
    R = port.room
    face = {"north": "south", "south": "north", "west": "east", "east": "west"}[doors[0][0]]
    n = R.sx if face in ("north", "south") else R.sz
    for off in sorted(range(3, n - 3), key=lambda a: abs(a - n // 2)):
        y = port.floor_at(face, off, R.sy // 2)
        if y is not None and y > 0: return doors + [(face, off, y)]
    return doors
