"""Open the clear blockages room_access.py finds, with the smallest edit that opens them, and keep an edit only when the walk proves it.

    python tools/room_unblock.py <room.nbt | folder> ... [--dry] [--only text] [--log out.txt]

  step N high (2..6)  a stair ramp of N cells laid on the reached floor, rising toward the high floor (stair on top of full blocks)
  fenced              the fence / wall / bars cell between the patch and the reached floor is taken out (and the next one along the line)
Each candidate is applied to a copy, the room is walked again, and it is kept only if that patch is reached and nothing new is lost.
Rooms are saved through hand_room.Ed (set GROID_REGEN_HAND=1 is done here: a hand-built room's file may be repaired). Run from GroidWorld/.
"""
import argparse, os, sys

os.environ["GROID_REGEN_HAND"] = "1"
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import room_check as rc
import room_access as ra

D4 = ((1, 0), (-1, 0), (0, 1), (0, -1))
FACING = {(1, 0): "east", (-1, 0): "west", (0, 1): "south", (0, -1): "north"}
# full block -> its stair
STAIRS = {"stone_bricks": "stone_brick_stairs", "cracked_stone_bricks": "stone_brick_stairs", "mossy_stone_bricks": "mossy_stone_brick_stairs",
          "stone": "stone_stairs", "cobblestone": "cobblestone_stairs", "mossy_cobblestone": "mossy_cobblestone_stairs",
          "deepslate_bricks": "deepslate_brick_stairs", "cracked_deepslate_bricks": "deepslate_brick_stairs", "deepslate_tiles": "deepslate_tile_stairs",
          "polished_deepslate": "polished_deepslate_stairs", "cobbled_deepslate": "cobbled_deepslate_stairs", "blackstone": "blackstone_stairs",
          "polished_blackstone_bricks": "polished_blackstone_brick_stairs", "polished_blackstone": "polished_blackstone_stairs",
          "sandstone": "sandstone_stairs", "smooth_sandstone": "smooth_sandstone_stairs", "cut_sandstone": "sandstone_stairs",
          "red_sandstone": "red_sandstone_stairs", "andesite": "andesite_stairs", "polished_andesite": "polished_andesite_stairs",
          "granite": "granite_stairs", "diorite": "diorite_stairs", "tuff_bricks": "tuff_brick_stairs", "polished_tuff": "polished_tuff_stairs",
          "tuff": "tuff_stairs", "bricks": "brick_stairs", "nether_bricks": "nether_brick_stairs", "red_nether_bricks": "red_nether_brick_stairs",
          "quartz_block": "quartz_stairs", "smooth_stone": "stone_stairs", "prismarine_bricks": "prismarine_brick_stairs",
          "mud_bricks": "mud_brick_stairs", "oak_planks": "oak_stairs", "spruce_planks": "spruce_stairs", "dark_oak_planks": "dark_oak_stairs",
          "birch_planks": "birch_stairs", "jungle_planks": "jungle_stairs", "acacia_planks": "acacia_stairs", "cut_copper": "cut_copper_stairs",
          "exposed_cut_copper": "exposed_cut_copper_stairs", "weathered_cut_copper": "weathered_cut_copper_stairs", "oxidized_cut_copper": "oxidized_cut_copper_stairs",
          "packed_ice": "stone_brick_stairs", "snow_block": "stone_brick_stairs", "blue_ice": "stone_brick_stairs", "dirt": "cobblestone_stairs",
          "coarse_dirt": "cobblestone_stairs", "grass_block": "cobblestone_stairs"}
FALLBACK = ("minecraft:stone_bricks", "minecraft:stone_brick_stairs")


def material(g, q):
    """(block, stair) for a ramp: the block the player stands on at q, else stone bricks."""
    n = g.get((q[0], q[1] - 1, q[2]), "")
    short = n.split(":", 1)[-1]
    if n.startswith("minecraft:") and short in STAIRS:
        base = "minecraft:" + ("stone_bricks" if short in ("packed_ice", "snow_block", "blue_ice") else "cobblestone" if short in ("dirt", "coarse_dirt", "grass_block") else short)
        return base, "minecraft:" + STAIRS[short]
    return FALLBACK


def ramp_edits(g, seen, w, link, size):
    """Edits {cell: (name, props)|None} for a stair ramp from reached cell q up to patch cell p. None if the ground or room is not there."""
    p, q, kind = link
    rise = int(kind[4:])
    if not 2 <= rise <= 6: return None
    d = (p[0] - q[0], p[2] - q[2])
    if abs(d[0]) + abs(d[1]) != 1: return None
    blk, stair = material(g, q)
    edits = {}
    for k in range(rise):
        c = (q[0] - k * d[0], q[1], q[2] - k * d[1])
        if c not in seen or not w.stand(c): return None                      # the ramp lies on reached floor of one level
        n = rise - k
        for i in range(n):
            cell = (c[0], c[1] + i, c[2])
            if w.solid(cell) or cell in g and not rc.has(g[cell], rc.PASS): return None
            if i == n - 1: edits[cell] = (stair, {"facing": FACING[d], "half": "bottom", "shape": "straight", "waterlogged": "false"})
            else: edits[cell] = (blk, {})
    return edits


def fence_edits(g, link):
    p, c, kind = link
    edits = {c: None}
    d = (c[0] - p[0], c[2] - p[2])
    d = (d[0] // max(1, abs(d[0])) if d[0] else 0, d[1] // max(1, abs(d[1])) if d[1] else 0)
    for perp in ((d[1], d[0]), (-d[1], -d[0])):                              # widen to two along the line
        c2 = (c[0] + perp[0], c[1], c[2] + perp[1])
        if c2 in g and rc.has(g[c2], ("fence", "_wall", "_bars")): edits[c2] = None; break
    return edits


def apply(g, props, edits):
    g2, p2 = dict(g), dict(props)
    for c, v in edits.items():
        if v is None: g2.pop(c, None); p2.pop(c, None)
        else: g2[c] = v[0]; p2[c] = v[1]
    return g2, p2


def lost_count(patches): return sum(len(p["reg"]) for p in patches)


def near_jigsaw(edits, g):
    jig = [c for c, n in g.items() if n.endswith("jigsaw")]
    return any(abs(c[0] - j[0]) + abs(c[2] - j[2]) <= 3 and abs(c[1] - j[1]) <= 4 for c in edits for j in jig)


def repair(path, dry=False, log=print):
    size, g, props, nbt, ents = rc.load(path)
    w, seen, doors, patches = ra.scan(size, g, props)
    base = lost_count(patches)
    alledits, fixed, tried = {}, 0, 0
    for _round in range(30):
        todo = [pt for pt in patches if pt["links"] and any(l[2].startswith("step") or l[2] == "fence" for l in pt["links"])]
        progress = False
        for pt in todo:
            cands = []
            for l in pt["links"]:
                if l[2].startswith("step"):
                    e = ramp_edits(g, seen, w, l, size)
                    if e: cands.append((len(e), e, l))
                elif l[2] == "fence":
                    cands.append((0, fence_edits(g, l), l))
            cands.sort(key=lambda t: t[0])
            for _, e, l in cands[:8]:
                if near_jigsaw(e, g): continue
                tried += 1
                g2, p2 = apply(g, props, e)
                w2, seen2, d2, pat2 = ra.scan(size, g2, p2)
                if len(seen2) > len(seen) and lost_count(pat2) < lost_count(patches):
                    g, props, w, seen, patches = g2, p2, w2, seen2, pat2
                    alledits.update(e); fixed += 1; progress = True
                    log(f"   fixed {l[2]} patch at {l[0]} ({len(e)} cells)")
                    break
            if progress: break
        if not progress: break
    log(f"{os.path.basename(path)}: lost cells {base} -> {lost_count(patches)}, {fixed} repairs ({tried} tried)")
    if alledits and not dry:
        import hand_room as H
        E = H.Ed(path)
        for c, v in alledits.items():
            if v is None: E.R.b.pop(c, None); E.R.nbt.pop(c, None)
            else: E.R.b[c] = (v[0], dict(v[1])); E.R.nbt.pop(c, None)
        E.save()
    return fixed


def main():
    a = argparse.ArgumentParser()
    a.add_argument("paths", nargs="+"); a.add_argument("--dry", action="store_true"); a.add_argument("--only", default=""); a.add_argument("--log")
    o = a.parse_args()
    files = []
    for p in o.paths:
        if os.path.isdir(p):
            for d, _, fs in os.walk(p): files += [os.path.join(d, f) for f in sorted(fs) if f.endswith(".nbt")]
        else: files.append(p)
    lf = open(o.log, "w") if o.log else None
    def log(s):
        print(s, flush=True)
        if lf: lf.write(s + "\n"); lf.flush()
    total = 0
    for f in files:
        if o.only and o.only not in f.replace("\\", "/"): continue
        try:
            n = repair(f, o.dry, log)
            total += n
        except Exception as e: log(f"== {f} failed: {e!r}")
    log(f"-- {total} repairs")


if __name__ == "__main__": main()
