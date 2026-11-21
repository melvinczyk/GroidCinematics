"""What a delve room is made of, and whether a player can walk it.

    python tools/room_check.py room.nbt [room2.nbt ...] [--brief] [--holes]

For each structure template: its size, the walking levels (heights a player can stand at, with how much floor each has), how open it is (the share of
floor whose 7x7 neighbourhood is all floor at the same height: a big flat hall scores high), its palette, block entities (spawners, chests, traps) and
spawn concrete, its doorways, and a walk from the first doorway: every place a player can reach by walking, stepping up one block (or onto a slab or
stair), dropping down, climbing (ladders, vines, scaffolding, chains), crossing water, or jumping a one-block gap. Floor it cannot reach is listed: a
room with unreachable floor needs a two-block jump or more (the rule: none, unless the floor is a ledge for show). Teleporter pads count as joined.
"""
import argparse, collections, functools, gzip, io, os, struct, sys

AIR = {"air", "cave_air", "void_air", "structure_void"}
# blocks a player walks through (no collision, or so low it does not matter)
PASS = ("acid", "torch", "lantern", "carpet", "button", "lever", "pressure_plate", "rail", "sign", "banner", "flower", "grass", "fern", "vine", "cobweb",
        "redstone_wire", "tripwire", "candle", "sapling", "mushroom", "roots", "sculk_vein", "glow_lichen", "moss_carpet", "light", "snow", "string",
        "skull", "head", "coral_fan", "dead_bush", "sea_pickle", "seagrass", "kelp", "spore_blossom", "hanging_roots", "small_dripleaf", "ladder",
        "scaffolding", "water", "bubble_column", "fire", "web", "bars_spike", "lichen", "pointed_dripstone", "amethyst_bud", "cluster", "bamboo_spikes",
        "structure_block", "item_frame", "chain", "tall_grass", "large_fern", "rose", "bush", "petals", "pickle", "crop", "wheat", "vines", "lily_pad", "frogspawn",
        "ectoplasm")
CLIMB = ("ladder", "labyrinth_vine", "vine", "scaffolding", "vines", "twisting", "weeping", "rope")
LOW = ("slab", "stairs", "carpet", "trapdoor", "snow", "daylight", "path", "farmland", "soul_sand", "mud", "chest", "bed", "cake")
FLUID = ("water", "lava", "acid", "ectoplasm")                                      # acid (Alex's Caves) and ectoplasm (Nether Expansion) are swum in like water
HURT = ("acid", "lava", "fire", "magma", "spike", "campfire", "trap", "cactus", "sweet_berry", "wither_rose", "powder_snow")


def _rd(f, t):
    if t == 1: return struct.unpack(">b", f.read(1))[0]
    if t == 2: return struct.unpack(">h", f.read(2))[0]
    if t == 3: return struct.unpack(">i", f.read(4))[0]
    if t == 4: return struct.unpack(">q", f.read(8))[0]
    if t == 5: return struct.unpack(">f", f.read(4))[0]
    if t == 6: return struct.unpack(">d", f.read(8))[0]
    if t == 7: n = struct.unpack(">i", f.read(4))[0]; return f.read(n)
    if t == 8: n = struct.unpack(">H", f.read(2))[0]; return f.read(n).decode("utf8", "replace")
    if t == 9:
        et = f.read(1)[0]; n = struct.unpack(">i", f.read(4))[0]; return [_rd(f, et) for _ in range(n)]
    if t == 10:
        d = {}
        while True:
            ct = f.read(1)[0]
            if ct == 0: return d
            k = _rd(f, 8); d[k] = _rd(f, ct)
    if t == 11: n = struct.unpack(">i", f.read(4))[0]; return list(struct.unpack(">%di" % n, f.read(4 * n)))
    if t == 12: n = struct.unpack(">i", f.read(4))[0]; return list(struct.unpack(">%dq" % n, f.read(8 * n)))


def load(path):
    import fastnbt
    size, pal, blocks, ents = fastnbt.structure(path)
    g, props, nbt = {}, {}, {}
    for x, y, z, st, bn in blocks:
        name, pr = pal[st]
        if name.split(":", 1)[-1] in AIR: continue
        p = (x, y, z); g[p] = name; props[p] = pr
        if bn is not None: nbt[p] = bn
    return size, g, props, nbt, ents


def has(name, words): return any(w in name for w in words)


@functools.lru_cache(maxsize=None)
def _solid_name(n):
    """Whether a block of this name stops a player (it depends on the name alone, so it is remembered)."""
    n = n.split(":")[-1]
    if has(n, ("_bars", "fence", "wall")) and not has(n, ("wall_torch", "wall_sign", "wall_banner", "wall_head", "wall_skull", "wall_fan")): return True
    return not has(n, PASS)


@functools.lru_cache(maxsize=None)
def _kind(n):
    """Everything the walk asks of a block name, worked out once per name: (tall, climb, fluid, low, slab, stairs, lava, teleporter)."""
    tall = has(n, ("_bars", "fence", "_wall")) and not has(n, ("wall_torch", "wall_sign", "wall_banner", "wall_head", "wall_skull", "wall_fan"))
    return (tall, has(n, CLIMB), has(n, FLUID) and "lava" not in n, has(n, LOW), "slab" in n, "stairs" in n, "lava" in n, "teleporter" in n)


_NONE = _kind("")


class Walk:
    def __init__(self, size, g, props, jumps=True, cache=False):
        """{jumps}: a player may hop up onto a full block (a jump). The delve's rooms are checked without (delve_kit): every way up is a
        stair or a slab, the top step flush with the floor it reaches, so climbing a level never needs a jump."""
        self.size, self.g, self.props, self.jumps = size, g, props, jumps
        # {cache}: remember stand() and moves() per cell. Only for a walker whose blocks no longer change (door_audit): the walks repeat the same cells.
        self._stand = {}                 # stand() per cell is always remembered: a walk never changes its blocks (GROID 2026-11-11, speed)
        self._moves = {} if cache else None

    def solid(self, p):
        n = self.g.get(p)
        return False if n is None else _solid_name(n)

    def k(self, p):
        n = self.g.get(p)
        return _NONE if n is None else _kind(n)

    def tall(self, p):                     # fences, walls and bars are 1.5 high: nothing steps onto them
        return self.k(p)[0]

    def top_half(self, p):
        k = self.k(p)
        if not (k[4] or k[5]): return False
        pr = self.props.get(p, {})
        return pr.get("half") == "top" or pr.get("type") == "top"

    def low(self, p):
        if not self.k(p)[3]: return False
        pr = self.props.get(p, {})
        return pr.get("type") != "double" and pr.get("half") != "top"

    def surf(self, p, leaving=False):
        """How high a player standing with feet in cell p really stands: half a block lower on a bottom slab; on a stair, half a block lower
        stepping onto it and full height leaving it (its back half is a whole block: a flight is a run of half steps)."""
        x, y, z = p
        u = (x, y - 1, z)
        k = self.k(u)
        if not (k[4] or k[5]): return y
        if self.top_half(u) or self.props.get(u, {}).get("type") == "double": return y
        if k[4]: return y - 0.5
        return y if leaving else y - 0.5

    def smooth(self, a, b):
        """Whether b is reached from a without a jump: a rise of a step (0.6) at most."""
        return self.jumps or self.surf(b) - self.surf(a, leaving=True) <= 0.6

    def climb(self, p): return self.k(p)[1]

    def fluid(self, p): return self.k(p)[2]

    def clear(self, p, h=2):
        x, y, z = p
        return all(not self.solid((x, y + k, z)) for k in range(h))

    def stand(self, p):
        """A player's feet can be at p: room for two, and something under (a block, a climbable, water)."""
        if self._stand is None: return self._stand_at(p)
        r = self._stand.get(p)
        if r is None: r = self._stand[p] = self._stand_at(p)
        return r

    def _stand_at(self, p):
        x, y, z = p
        if not (0 <= x < self.size[0] and 0 <= z < self.size[2] and 0 <= y < self.size[1]): return False
        under = (x, y - 1, z)
        if self.solid(p): return False
        if self.k(p)[6] or self.k(under)[6]: return False        # nobody stands in or on lava: a pit of it is a hazard, not floor
        if self.solid((x, y + 1, z)) and not (self.low(under) and self.top_half((x, y + 1, z))): return False   # on a slab or step, a top-half block overhead leaves room
        if self.solid(under) and not self.tall(under): return True
        return self.climb(p) or self.climb(under) or self.fluid(p) or self.fluid(under)

    def floors(self):
        return {(x, y + 1, z) for (x, y, z) in self.g if self.solid((x, y, z)) and not self.tall((x, y, z)) and self.stand((x, y + 1, z))}

    def moves(self, p):
        """Every cell a player standing at p can come to in one move (a step, a drop, a climb, a hop over a one-block gap); not yet checked for standing."""
        if self._moves is None: return self._moves_at(p)
        r = self._moves.get(p)
        if r is None: r = self._moves[p] = self._moves_at(p)
        return r

    def _moves_at(self, p):
        x, y, z = p
        nxt = []
        if self.climb((x, y, z)) or self.climb((x, y - 1, z)) or self.fluid((x, y, z)): nxt.append((x, y + 1, z))
        nxt.append((x, y - 1, z))
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            nx, nz = x + dx, z + dz
            level = (nx, y, nz)
            if self.stand(level):
                if self.smooth((x, y, z), level) or self.climb((x, y, z)) or self.fluid((x, y, z)): nxt.append(level)
            elif self.solid(level):                                                  # step up: stairs and slabs need no jump
                up = (nx, y + 1, nz)
                swim = self.fluid((x, y, z)) or self.fluid((x, y - 1, z))                    # out of water or acid: a swimmer climbs out
                if not self.tall(level) and self.stand(up) and (self.smooth((x, y, z), up) or swim or (self.jumps and self.clear((x, y, z), 3))): nxt.append(up)
            else:
                for dy in range(-1, -13, -1):                                       # drop
                    t = (nx, y + dy, nz)
                    if self.solid((nx, y + dy + 1, nz)) and dy < -1: break
                    if self.stand(t): nxt.append(t); break
            # a one-block gap: over air to a floor two away, level or lower
            if not self.stand((nx, y, nz)) and self.clear((nx, y, nz), 3) and self.clear((x, y, z), 3):
                for dy in (0, -1, -2, -3):
                    t = (x + 2 * dx, y + dy, z + 2 * dz)
                    if self.stand(t): nxt.append(t); break
        return nxt

    def reach(self, starts, tps=()):
        seen, q = set(), collections.deque()
        for s in starts:
            if self.stand(s): seen.add(s); q.append(s)
        tp = collections.defaultdict(list)
        for p, colour in tps: tp[colour].append(p)
        while q:
            p = q.popleft()
            for t in self.moves(p):
                if t in seen or not self.stand(t): continue
                seen.add(t); q.append(t)
                under = self.g.get((t[0], t[1] - 1, t[2]), "")
                if "teleporter" in under:
                    for o in tp.get(under, []):
                        if o not in seen: seen.add(o); q.append(o)
        return seen

    def trapped(self, seen, starts):
        """The cells of {seen} from which no walk leads back to a doorway: a pit, or a ledge dropped from and never climbed again. Reverse reach over the forward moves."""
        back = collections.defaultdict(list)
        for p in seen:
            for t in self.moves(p):
                if t in seen: back[t].append(p)
        ok, q = set(), collections.deque()
        for s in starts:
            if s in seen: ok.add(s); q.append(s)
        while q:
            for t in back.get(q.popleft(), ()):
                if t not in ok: ok.add(t); q.append(t)
        return seen - ok


def doorways(g, props, size):
    out = []
    for p, n in g.items():
        if n.endswith("jigsaw"):
            out.append((p, props[p].get("orientation", "?")))
    return out


def analyse(path, brief=False, holes=False):
    size, g, props, nbt, ents = load(path)
    sx, sy, sz = size
    w = Walk(size, g, props)
    fl = w.floors()
    inner = {p for p in fl if 1 <= p[0] < sx - 1 and 1 <= p[2] < sz - 1}
    levels = collections.Counter(p[1] for p in inner)
    big = [y for y, c in levels.items() if c >= 6]
    open_ = sum(1 for (x, y, z) in inner if all((x + a, y, z + b) in inner for a in range(-3, 4) for b in range(-3, 4)))
    pal = collections.Counter(n.split(":")[-1] if n.startswith("minecraft:") else n for n in g.values())
    bes = collections.Counter(v.get("id", "?") for v in nbt.values())
    concrete = collections.Counter(n.split(":")[-1] for n in g.values() if n.endswith("_concrete") and "powder" not in n)
    events = [v.get("metadata", "") for v in nbt.values() if v.get("id", "").endswith("structure_block")]
    doors = doorways(g, props, size)
    starts = []
    for (x, y, z), o in doors:
        face = o.split("_")[0]
        dx, dz = {"north": (0, 1), "south": (0, -1), "west": (1, 0), "east": (-1, 0)}.get(face, (0, 0))
        starts += [(x + dx * k, y + 1, z + dz * k) for k in (0, 1, 2)]
    tps = [((x, y + 1, z), n) for (x, y, z), n in g.items() if "teleporter" in n]
    seen = w.reach(starts, tps) if starts else set()
    analyse.seen = seen
    lost = [p for p in inner if p not in seen and not w.fluid(p)]
    door_lost = [d for d, o in doors if not any((d[0] + a, d[1] + 1, d[2] + b) in seen for a in (-1, 0, 1) for b in (-1, 0, 1))]
    hurt = sum(1 for n in g.values() if has(n, HURT))
    print(f"== {os.path.basename(path)}  {sx}x{sy}x{sz}  floor {len(inner)}  levels {len(big)} {sorted(big)}  open {open_ / max(1, len(inner)):.0%}  "
          f"doors {len(doors)}  reach {1 - len(lost) / max(1, len(inner)):.0%}{'  DOOR UNREACHABLE x%d' % len(door_lost) if door_lost else ''}")
    if brief: return
    print("   levels:", ", ".join(f"y{y}:{c}" for y, c in sorted(levels.items()) if c >= 6))
    print("   palette:", ", ".join(f"{n} {c}" for n, c in pal.most_common(14)))
    if bes: print("   block entities:", ", ".join(f"{n.split(':')[-1]} {c}" for n, c in bes.most_common()))
    if concrete: print("   spawn concrete:", ", ".join(f"{n} {c}" for n, c in concrete.most_common()))
    if events: print("   events:", " | ".join(sorted(set(events))))
    if hurt: print("   hazard blocks:", hurt)
    if ents: print("   entities:", collections.Counter(e.get("nbt", {}).get("id", "?") for e in ents).most_common())
    print("   doors:", " ".join(f"{o.split('_')[0]}@{p}" for p, o in doors))
    if lost:
        ls = collections.Counter(p[1] for p in lost)
        print("   unreachable floor:", ", ".join(f"y{y}:{c}" for y, c in sorted(ls.items())))
        if holes: print("     e.g.", sorted(lost)[:12])



def plan(path, top=None, seen=None):
    size, g, props, nbt, ents = load(path)
    print(f"-- {os.path.basename(path)} plan (x across, z down; digit = feet height, unreached floor as a symbol)")
    print(plan_rows(size, g, props, top, seen))


def plan_rows(size, g, props, top=None, seen=None):
    """A top-down map: each column's highest standing place (below {top}) as a height digit (0-9, a-z), or what stands there instead:
    # wall to the top, ~ water, L lava, H climbable, D doorway, S spawn concrete, $ chest/vault/spawner, ^ trap or hazard, ! data marker."""
    sx, sy, sz = size
    w = Walk(size, g, props)
    top = sy - 1 if top is None else top
    digits = "0123456789abcdefghijklmnopqrstuvwxyz"
    rows = []
    for z in range(sz):
        row = []
        for x in range(sx):
            c = "#"
            for y in range(top, -1, -1):
                n = g.get((x, y, z), "")
                if n.endswith("jigsaw"): c = "D"; break
                if n.endswith("structure_block"): c = "!"; break
                if has(n, ("chest", "vault", "spawner", "barrel")): c = "$"; break
                if n.endswith("_concrete"): c = "S"; break
                if "lava" in n: c = "L"; break
                if "water" in n and w.stand((x, y, z)) is False and not w.solid((x, y - 1, z)): c = "~"; break
                if has(n, HURT) or "dispenser" in n: c = "^"; break
                if w.climb((x, y, z)): c = "H"; break
                if w.stand((x, y, z)): c = digits[min(35, y)] if seen is None or (x, y, z) in seen else digits[min(35, y)].upper() if y > 9 else '-*+=<>()[]'[y]; break
                if y == 0: c = " "
            row.append(c)
        rows.append("".join(row))
    return "\n".join(rows)


if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="+"); a.add_argument("--brief", action="store_true"); a.add_argument("--holes", action="store_true"); a.add_argument("--plan", action="store_true"); a.add_argument("--top", type=int)
    o = a.parse_args()
    for p in o.rooms:
        try:
            analyse(p, o.brief, o.holes)
            if o.plan: plan(p, o.top, analyse.seen)
        except Exception as e: print("==", p, "failed:", e, file=sys.stderr)
