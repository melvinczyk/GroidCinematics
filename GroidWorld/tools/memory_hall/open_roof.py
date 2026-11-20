"""Open the roof of one of OUR memory arenas (structures/memory/arena/*.nbt), 2026-11-20: the owner wants the boss rooms open to the sky, so no other dungeon is
ever seen and nothing reads as a closed box; the Hall seals the box's top face with invisible barrier (Hall.seal), so nothing leaves it.

    python tools/memory_hall/open_roof.py <in.nbt> <out.nbt> [--keep N]

Finds the largest connected body of open air (air, water, lava, light) and, in every column that holds some of it, removes everything above its highest cell
(the ceiling, domes, vault ribs); then removes what hung from it (chains, hanging lanterns, vines, icicles, roots) bottom-up until nothing floats. Columns with no
air are the walls and stay to full height. --keep N leaves the ceiling alone in columns whose highest air is under N (low side chambers)."""
import argparse, collections, os, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H

OPEN = {"air", "cave_air", "water", "lava", "light", "void_air"}
HANGS = ("chain", "lantern", "vine", "icicle", "roots", "hanging", "cobweb", "pointed_dripstone", "weeping", "twisting", "glow_lichen", "sculk_vein", "amethyst_cluster", "candle")


def short(n): return n.split(":")[-1]


def main():
    ap = argparse.ArgumentParser(); ap.add_argument("src"); ap.add_argument("out"); ap.add_argument("--keep", type=int, default=0)
    o = ap.parse_args()
    E = H.Ed(o.src); b = E.R.b
    SX, SY, SZ = E.R.sx, E.R.sy, E.R.sz
    colTop = {}
    for (x, y, z), (n, _) in b.items():
        if short(n) not in OPEN: colTop[(x, z)] = max(colTop.get((x, z), -1), y)
    def passable(p):
        x, y, z = p
        if not (0 <= x < SX and 0 <= y < SY and 0 <= z < SZ): return False
        if y >= colTop.get((x, z), -1): return False            # open to the sky: outside, not the room (the room has a ceiling)
        return p not in b or short(b[p][0]) in OPEN
    # the room's air is mostly absent from the file: flood from the middle column's floor (the first open cell over a solid one) through every open cell
    start = None
    for r in range(0, 30):
        for (dx, dz) in ((0, 0), (r, 0), (-r, 0), (0, r), (0, -r)):
            cx, cz = SX // 2 + dx, SZ // 2 + dz
            for y in range(1, SY - 1):
                if (cx, y, cz) in b and short(b[(cx, y, cz)][0]) not in OPEN and passable((cx, y + 1, cz)) and passable((cx, y + 2, cz)):
                    start = (cx, y + 1, cz); break
            if start: break
        if start: break
    best, seen = [], set()
    q = collections.deque([start]); seen.add(start)
    while q:
        p = q.popleft(); best.append(p)
        for d in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
            r = (p[0] + d[0], p[1] + d[1], p[2] + d[2])
            if r not in seen and passable(r): seen.add(r); q.append(r)
    if len(best) > 0.8 * SX * SY * SZ * 0.5: print("  warning: the air body is huge (leaks to the box edge?)", len(best))
    top = {}
    for (x, y, z) in best: top[(x, z)] = max(top.get((x, z), 0), y)
    gone = 0
    for (x, z), t in top.items():
        if t < o.keep: continue
        for y in range(t + 1, E.R.sy):
            if (x, y, z) in b: del b[(x, y, z)]; E.R.nbt.pop((x, y, z), None); gone += 1
    # what hung from the ceiling goes too (bottom-up, repeated)
    changed = True
    while changed:
        changed = False
        for p, (n, pr) in list(b.items()):
            nm = short(n)
            if any(k in nm for k in HANGS) and pr.get("hanging") != "false" and nm not in ("candle",) :
                above = (p[0], p[1] + 1, p[2])
                if above not in b or short(b[above][0]) in OPEN:
                    if nm in ("lantern", "soul_lantern") and pr.get("hanging") != "true": continue
                    del b[p]; E.R.nbt.pop(p, None); gone += 1; changed = True
    E.save(o.out)
    print(f"{os.path.basename(o.src)}: air body {len(best)} cells, {len(top)} columns, {gone} blocks removed, ceiling top {max(top.values()) if top else '-'}")


main()
