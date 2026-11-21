"""Copper Works blocks and helpers for the hand-built rooms (tools/rooms/copper_*.py).
Palette (SETS.md "The Copper Works"): deepslate bricks walls, polished deepslate posts, deepslate tiles for roofs, polished andesite + smooth stone floors,
waxed copper in every stage (fresh by forges, weathered/oxidised where damp), iron grate catwalks, lightning-rod pipes, lanterns, redstone lamps.
Templates: the original generated rooms, `git show de510456f:GroidWorld/src/main/resources/data/groidcinematics/structures/copper/delve/<room>.nbt`.
Only the template's jigsaws are kept."""
import os, sys, math
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H
from hand_room import *

DB = "deepslate_bricks"; CDB = "cracked_deepslate_bricks"; DT = "deepslate_tiles"; CDT = "cracked_deepslate_tiles"; PD = "polished_deepslate"
PA = "polished_andesite"; SM = "smooth_stone"; AND = "andesite"; EDB = "eeeabsmobs:dungeon_brick"; GRATE = "eeeabsmobs:iron_grate"
PSTAIR = "polished_deepslate_stairs"; PSLAB = "polished_deepslate_slab"; BSTAIR = "deepslate_brick_stairs"; BSLAB = "deepslate_brick_slab"; TSTAIR = "deepslate_tile_stairs"
TSLAB = "deepslate_tile_slab"; PDW = "polished_deepslate_wall"; LAMP = "lantern"; ROD = "lightning_rod"
AGES = ("", "exposed_", "weathered_", "oxidized_")


def cu(kind="cut_copper", age=0, props=""):
    """a waxed copper block: kind in copper_block|cut_copper|cut_copper_stairs|cut_copper_slab, age 0 fresh .. 3 oxidised"""
    k = "copper_block" if kind == "copper_block" else kind
    name = "waxed_" + AGES[age] + k
    if kind == "copper_block" and age == 0: name = "waxed_copper_block"
    return name + props


def start(tpl):
    """open a template; returns (E, jig). The room is cleared except nothing: put_jigsaws after the gates are cut."""
    E = H.Ed(tpl)
    jb = {p: E.R.b[p] for p in E.jigsaws()}; jn = {p: E.R.nbt[p] for p in jb}
    E.R.b.clear(); E.R.nbt.clear()
    return E, (jb, jn)


def put_jigsaws(E, jig):
    for p in jig[0]: E.R.b[p] = jig[0][p]; E.R.nbt[p] = jig[1][p]


def air(E, x1, y1, z1, x2, y2, z2): E.fill(x1, y1, z1, x2, y2, z2, "air")


def gate(E, side, c, n, top=6, band=True):
    """a gate cut through a 2-thick wall of a room with box size n: 3x4 corridor to the edge, 5x5 flare inside, an arch of upside-down stairs, a copper lintel.
    side n/s: wall at z=0 / z=n-1, centre x=c; side w/e: wall at x=0 / x=n-1, centre z=c."""
    s, f = E.s, E.fill
    if side in "ns":
        z0, z1 = (0, 1) if side == "n" else (n - 1, n - 2)
        f(c - 1, 2, z0, c + 1, 5, z0, "air"); f(c - 2, 2, z1, c + 2, 6, z1, "air")
        for z in (z0,):
            f(c - 2, 2, z, c - 2, 6, z, PD); f(c + 2, 2, z, c + 2, 6, z, PD); f(c - 2, 6, z, c + 2, 6, z, DB)
        s(c - 2, 6, z1, PSTAIR + "[facing=east,half=top]"); s(c + 2, 6, z1, PSTAIR + "[facing=west,half=top]")
        f(c - 3, 2, z1, c - 3, 7, z1, PD); f(c + 3, 2, z1, c + 3, 7, z1, PD)
        if band: f(c - 2, 7, z1, c + 2, 7, z1, cu("cut_copper", 1))
    else:
        x0, x1 = (0, 1) if side == "w" else (n - 1, n - 2)
        f(x0, 2, c - 1, x0, 5, c + 1, "air"); f(x1, 2, c - 2, x1, 6, c + 2, "air")
        f(x0, 2, c - 2, x0, 6, c - 2, PD); f(x0, 2, c + 2, x0, 6, c + 2, PD); f(x0, 6, c - 2, x0, 6, c + 2, DB)
        s(x1, 6, c - 2, PSTAIR + "[facing=south,half=top]"); s(x1, 6, c + 2, PSTAIR + "[facing=north,half=top]")
        f(x1, 2, c - 3, x1, 7, c - 3, PD); f(x1, 2, c + 3, x1, 7, c + 3, PD)
        if band: f(x1, 7, c - 2, x1, 7, c + 2, cu("cut_copper", 1))


def markers(E, spots):
    for (x, y, z, c) in spots: E.s(x, y, z, c + "_concrete")


def hang(E, x, z, ytop, n=2, lamp=LAMP + "[hanging=true]"):
    """chain of n links hanging from the solid cell at ytop+1 (must be a block), lamp under it"""
    E.fill(x, ytop - n + 1, z, x, ytop, z, "chain[axis=y]"); E.s(x, ytop - n, z, lamp)


def post(E, x, z, y1, y2, cap=True):
    """a machine post: polished deepslate shaft, a copper cap and foot"""
    E.fill(x, y1, z, x, y2, z, PD)
    if cap: E.s(x, y2, z, cu("cut_copper", 1)); E.s(x, y1, z, cu("cut_copper", 1))


def pipe(E, x, y, z, axis, n, age=1):
    """a run of n cut-copper blocks (a pipe casing) from (x,y,z) along axis"""
    for i in range(n):
        p = (x + (i if axis == "x" else 0), y + (i if axis == "y" else 0), z + (i if axis == "z" else 0))
        E.s(*p, cu("cut_copper", age))


def stair_pass(E, only=lambda y: True):
    """give every stair the shape the game would, for stairs picked by y"""
    for (x, y, z), (n, p) in list(E.R.b.items()):
        if n.endswith("_stairs") and only(y):
            pr = dict(p); pr["shape"] = H.stair_shape(E, x, y, z); E.R.b[(x, y, z)] = (n, pr)


SOLID = ("bricks", "pillar", "tiles", "_block", "stone", "andesite", "copper", "deepslate", "tuff", "grate", "planks", "concrete", "brick")


def connect(E, names=("iron_bars", "polished_deepslate_wall")):
    def solid(x, y, z):
        n = E.g(x, y, z)
        return (x, y, z) in E.R.b and any(k in n for k in SOLID) and "stairs" not in n and "slab" not in n and "wall" not in n
    for (x, y, z), (n, p) in list(E.R.b.items()):
        nm = n.split(":")[-1]
        if nm in names:
            pr = dict(p)
            for d, (dx, dz) in (("east", (1, 0)), ("west", (-1, 0)), ("south", (0, 1)), ("north", (0, -1))):
                nb = E.g(x + dx, y, z + dz)
                if nm.endswith("wall"): pr[d] = "low" if (nb == nm or solid(x + dx, y, z + dz)) else "none"
                else: pr[d] = "true" if (nb == nm or solid(x + dx, y, z + dz)) else "false"
            if nm.endswith("wall"): pr["up"] = "true" if pr["north"] != pr["south"] or pr["east"] != pr["west"] or sum(v == "low" for v in (pr["north"], pr["south"], pr["east"], pr["west"])) != 2 or True else "false"
            pr.setdefault("waterlogged", "false")
            E.R.b[(x, y, z)] = (n, pr)
        if nm == "polished_deepslate_wall":
            pr = dict(E.R.b[(x, y, z)][1])
            up = E.g(x, y + 1, z) not in ("air",)
            pr["up"] = "true"
            E.R.b[(x, y, z)] = (n, pr)


def finish(E, out):
    connect(E); shell(E, keep=2); trim_base(E)
    lk = leaks(E)
    if lk: seal(E, lambda c: DB)
    E.save(out); return out


def round_hall(E, cx, cz, R, top, floor=PA, roof=DT, wall_top=None):
    """carve a round hall of radius R about (cx, cz): floor at y=1, air to top(r)-1, a roof block at top(r). The caller has filled the box with wall first."""
    for x in range(cx - R, cx + R + 1):
        for z in range(cz - R, cz + R + 1):
            r = math.hypot(x - cx, z - cz)
            if r <= R:
                t = top(r)
                E.s(x, 1, z, floor)
                for y in range(2, t): E.s(x, y, z, "air")
                E.s(x, t, z, roof)


def polar(cx, cz, r, deg):
    a = math.radians(deg); return int(round(cx + r * math.cos(a))), int(round(cz + r * math.sin(a)))


def facing_in(cx, cz, x, z):
    """cardinal facing of a block on the wall at (x, z) looking toward the room centre"""
    dx, dz = cx - x, cz - z
    return ("east" if dx > 0 else "west") if abs(dx) >= abs(dz) else ("south" if dz > 0 else "north")


def panel(E, cx, cz, R, deg, half, y0, y1, blk, fn=None):
    """replace the wall face (cells just outside radius R) within +-half degrees of deg, y0..y1, with blk (or fn(x,y,z,facing))"""
    for x in range(cx - int(R) - 4, cx + int(R) + 5):
        for z in range(cz - int(R) - 4, cz + int(R) + 5):
            r = math.hypot(x - cx, z - cz)
            if R < r <= R + 1.2:
                a = math.degrees(math.atan2(z - cz, x - cx)) % 360
                if abs((a - deg + 180) % 360 - 180) <= half:
                    for y in range(y0, y1 + 1):
                        E.s(x, y, z, fn(x, y, z, facing_in(cx, cz, x, z)) if fn else blk)


LEAKY = ("bars", "pane", "stairs", "slab", "trapdoor", "ladder", "chain", "lantern", "torch", "carpet", "button", "lever", "rod", "fence", "_wall", "door", "cauldron", "campfire", "head", "skull")


def contain_check(E):
    """Every lava/water source cell must have a solid full block under it and solid full blocks (or more of the same fluid) on its four sides: bars, slabs, stairs, trapdoors,
    chains, ladders let a fluid through or away. Returns a list of (cell, problem). Absent cells count as holes."""
    R = E.R
    def solid(p):
        if p not in R.b: return False
        n = R.b[p][0].split(":")[-1]
        return n not in ("air", "cave_air", "light") and not any(k in n for k in LEAKY) and n not in ("lava", "water")
    bad = []
    for p, (n, pr) in R.b.items():
        nm = n.split(":")[-1]
        if nm not in ("lava", "water"): continue
        x, y, z = p
        if not solid((x, y - 1, z)) and R.b.get((x, y - 1, z), ("",))[0].split(":")[-1] != nm: bad.append((p, "nothing solid below"))
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            q = (x + dx, y, z + dz)
            if not solid(q) and R.b.get(q, ("",))[0].split(":")[-1] != nm: bad.append((p, "open side %s" % (R.b.get(q, ("absent",))[0].split(":")[-1],)))
    return bad


if __name__ == "__main__":
    for path in sys.argv[1:]:
        E = H.Ed(path); b = contain_check(E)
        print(path.split("/")[-1], "contained" if not b else "LEAKS %d: %s" % (len(b), b[:6]))
