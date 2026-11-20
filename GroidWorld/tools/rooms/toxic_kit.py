"""Toxic Caves blocks and helpers for the hand-built rooms (tools/rooms/toxic_*.py), v2 (heavy ruin architecture on the Copper kit's generic helpers).
The set (SETS.md "The Toxic Caves"): dark radrock caves with the ruins of a pre-war plant standing in them: cinder-block piers and walls, radrock brick footings, rusted scrap
plate, rusty scaffolding and rebar, acid, uranium and waste. Rules (owner, 2026-11-19): floors read as CAVE GROUND (broad patches of a close tone, rock humps, outcrops), no office
props (no lecterns, redstone lamps, brick stairs, cauldrons), no lanterns or radon lamps: the light is acid, uranium (rods hung on chains, ore set in walls) and waste.
Templates: `git show 07d331048:GroidWorld/.../toxic/delve/<room>.nbt` (before earlier passes). Only the jigsaws are kept."""
import os, sys, math
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import hand_room as H
from hand_room import *
from copper_kit import air, markers, stair_pass, round_hall, polar, facing_in, panel, start, put_jigsaws, connect as _c
import copper_kit as _ck
A = "alexscaves:"
W = A + "radrock_bricks"; R = A + "radrock"; CH = A + "radrock_chiseled"; CIN = A + "cinder_block"; SC = A + "scrap_metal_plate"; RS = A + "rusty_scrap_metal"; RSP = A + "rusty_scrap_metal_plate"
SM = A + "scrap_metal"
ACID = A + "acid"; ACIDR = A + "acidic_radrock"; ROD = A + "uranium_rod"; ORE = A + "radrock_uranium_ore"; URB = A + "block_of_uranium"
ST = A + "radrock_stairs"; SL = A + "radrock_slab"; BST = A + "radrock_brick_stairs"; BSL = A + "radrock_brick_slab"; RWALL = A + "radrock_wall"; CWALL = A + "cinder_block_wall"
CINS = A + "cinder_block_stairs"; CINL = A + "cinder_block_slab"
WASTE = A + "unrefined_waste"; DRUM = A + "waste_drum"; BARREL = A + "metal_barrel"; RBARREL = A + "rusty_barrel"; SCAF = A + "rusty_scaffolding"; REBAR = A + "rusty_rebar"
SULF = A + "sulfur"; VENT = A + "geothermal_vent_thin"; SIREN = A + "nuclear_siren"
CHAIN = "chain[axis=y]"; IRONB = "iron_bars"; TUFF = "tuff"; GRAVEL = "gravel"
_ck.SOLID = _ck.SOLID + ("radrock", "cinder", "scrap", "uranium", "waste")


def drip(E, x, z, ytop, n=2):
    """a rock stalactite from the solid cell at ytop+1: n cells, a dripstone point last"""
    for i in range(n): E.s(x, ytop - i, z, R if i < n - 1 else "pointed_dripstone[thickness=tip,vertical_direction=down,waterlogged=false]")


def gate(E, side, c, n):
    """3x4 corridor to the box edge, 5x5 flare, upside-down brick stairs as the arch, cinder jambs, a chiseled lintel"""
    s, f = E.s, E.fill
    if side in "ns":
        z0, z1 = (0, 1) if side == "n" else (n - 1, n - 2)
        f(c - 1, 2, z0, c + 1, 5, z0, "air"); f(c - 2, 2, z1, c + 2, 6, z1, "air")
        f(c - 2, 2, z0, c - 2, 6, z0, W); f(c + 2, 2, z0, c + 2, 6, z0, W); f(c - 2, 6, z0, c + 2, 6, z0, W)
        s(c - 2, 6, z1, BST + "[facing=east,half=top]"); s(c + 2, 6, z1, BST + "[facing=west,half=top]")
        f(c - 3, 2, z1, c - 3, 7, z1, CIN); f(c + 3, 2, z1, c + 3, 7, z1, CIN); f(c - 2, 7, z1, c + 2, 7, z1, CH)
    else:
        x0, x1 = (0, 1) if side == "w" else (n - 1, n - 2)
        f(x0, 2, c - 1, x0, 5, c + 1, "air"); f(x1, 2, c - 2, x1, 6, c + 2, "air")
        f(x0, 2, c - 2, x0, 6, c - 2, W); f(x0, 2, c + 2, x0, 6, c + 2, W); f(x0, 6, c - 2, x0, 6, c + 2, W)
        s(x1, 6, c - 2, BST + "[facing=south,half=top]"); s(x1, 6, c + 2, BST + "[facing=north,half=top]")
        f(x1, 2, c - 3, x1, 7, c - 3, CIN); f(x1, 2, c + 3, x1, 7, c + 3, CIN); f(x1, 7, c - 2, x1, 7, c + 2, CH)


def pier(E, x, z, y1, y2, n=2, broken=False):
    """an n x n cinder-block pier with a radrock foot and a chiseled cap; broken: the top ragged, rusty rebar sticking out"""
    E.fill(x, y1, z, x + n - 1, y2, z + n - 1, CIN)
    for dx in range(n):
        for dz in range(n):
            E.s(x + dx, y1, z + dz, W)
            if not broken: E.s(x + dx, y2, z + dz, CH)
    for dx in range(-1, n + 1):
        for dz in range(-1, n + 1):
            if (dx in (-1, n) or dz in (-1, n)) and E.g(x + dx, y1, z + dz) == "air": E.s(x + dx, y1, z + dz, SL + "[type=bottom]")
    if broken:
        for dx in range(n):
            for dz in range(n):
                if (dx + dz) % 2: E.s(x + dx, y2, z + dz, "air")
                else: E.s(x + dx, y2 + 1, z + dz, REBAR) if E.g(x + dx, y2 + 1, z + dz) == "air" else None


def rib(E, axis, fixed, lo, hi, y, mat=None):
    """a rusted plate beam along axis at height y with a corbel under each end"""
    for v in range(lo, hi + 1):
        x, z = (v, fixed) if axis == "x" else (fixed, v)
        E.s(x, y, z, mat or RSP)
    for v in (lo, hi):
        x, z = (v, fixed) if axis == "x" else (fixed, v)
        E.s(x, y - 1, z, RS)


def rod(E, x, z, ybeam, n=2):
    """a uranium rod on a chain from the beam block at ybeam: chain link then n rod cells, glowing: the room's light"""
    E.s(x, ybeam - 1, z, CHAIN)
    E.fill(x, ybeam - 1 - n, z, x, ybeam - 2, z, ROD + "[axis=y]")


def rubble(E, cells, mat=R, alt=ORE):
    for (x, z, h) in cells:
        for y in range(2, 2 + h): E.s(x, y, z, mat if (x * 7 + z * 3 + y) % 6 else alt)
        E.s(x, 2 + h, z, SL + "[type=bottom]")


OUTCROPS = (
    {(0, 0): 4, (1, 0): 3, (-1, 0): 2, (0, 1): 3, (0, -1): 2, (1, 1): 2, (-1, 1): 1, (2, 0): 1, (0, 2): 1, (-1, -1): 1},
    {(0, 0): 3, (1, 0): 3, (2, 0): 2, (0, 1): 2, (1, 1): 2, (-1, 0): 1, (3, 0): 1, (1, -1): 1, (2, 1): 1},
    {(0, 0): 5, (0, 1): 3, (1, 0): 2, (-1, 0): 2, (0, -1): 1, (1, 1): 1, (-1, 1): 1},
)


def outcrop(E, x, z, k, mat=R, y0=2):
    sh = OUTCROPS[k % len(OUTCROPS)]
    for (dx, dz), h in sh.items():
        if E.g(x + dx, y0, z + dz) != "air": continue
        for y in range(y0, y0 + h): E.s(x + dx, y, z + dz, mat if (dx * 5 + dz * 3 + y) % 5 else ORE)
        E.s(x + dx, y0 + h, z + dz, SL + "[type=bottom]")
    if k % 3 == 1: E.s(x, y0 + sh[(0, 0)] + 1, z, A + "sulfur_cluster[facing=up]") if False else None


def sulfur(E, cells):
    """sulfur crust: a cluster on rock at each cell (cell = floor top, so cluster sits at y=2)"""
    for (x, z) in cells:
        if E.g(x, 2, z) == "air": E.s(x, 2, z, A + "sulfur_cluster[facing=up]")


def drums(E, cells, rusty=False):
    for (x, y, z) in cells: E.s(x, y, z, DRUM + "[facing=up]")


def barrels(E, cells, rusty=True):
    for (x, y, z) in cells: E.s(x, y, z, (RBARREL if rusty else BARREL) + "[facing=up,open=false]")


def spill(E, cells):
    """unrefined waste on the floor: cells (x, z); replaces the floor block at y=1 (a flat puddle of glowing waste)"""
    for (x, z) in cells:
        if E.g(x, 1, z) not in ("air",) and E.g(x, 2, z) == "air": E.s(x, 1, z, WASTE)


def tank(E, x, z, w, d, h, fill=ACID):
    """a cooling tank: a cinder cistern w x d (outer), rim h high, a rusty plate cap on the corners, acid inside (floor y=1 radrock under, acid at y=2.. only one deep)"""
    for dx in range(w):
        for dz in range(d):
            edge = dx in (0, w - 1) or dz in (0, d - 1)
            if edge: E.fill(x + dx, 2, z + dz, x + dx, 1 + h, z + dz, CIN if (dx + dz) % 3 else W)
            else: E.s(x + dx, 1, z + dz, ACIDR); E.s(x + dx, 2, z + dz, fill)
    for (dx, dz) in ((0, 0), (w - 1, 0), (0, d - 1), (w - 1, d - 1)): E.s(x + dx, 1 + h, z + dz, CH)


def watchpost(E, x, z, h=8):
    for dx in (0, 2):
        for dz in (0, 2):
            for y in range(2, 2 + h): E.s(x + dx, y, z + dz, SCAF + "[bottom=%s]" % ("true" if y == 2 else "false"))
    E.fill(x, 2 + h, z, x + 2, 2 + h, z + 2, RSP)
    for dx in range(3):
        for dz in range(3):
            if (dx in (0, 2) or dz in (0, 2)) and (dx, dz) != (1, 0): E.s(x + dx, 3 + h, z + dz, IRONB)
    for y in range(2, 2 + h): E.s(x + 1, y, z - 1, SCAF + "[bottom=%s]" % ("true" if y == 2 else "false"))
    E.s(x + 1, 2 + h, z - 1, SCAF + "[bottom=false]")


def ground(E, patches, mat_list=(ACIDR, TUFF, GRAVEL, "cobbled_deepslate")):
    """cave ground: broad patches of a close tone on the radrock floor. patches = [(cx, cz, rx, rz, block)]"""
    for (cx, cz, rx, rz, blk) in patches:
        for x in range(int(cx - rx) - 1, int(cx + rx) + 2):
            for z in range(int(cz - rz) - 1, int(cz + rz) + 2):
                if ((x - cx) / rx) ** 2 + ((z - cz) / rz) ** 2 <= 1 and E.g(x, 1, z) == R and E.g(x, 2, z) == "air": E.s(x, 1, z, blk)


def rect_walls(E, x0, x1, z0, z1, ytop, pz=(), px=(), gaps=()):
    """footing of radrock brick two high with a stair cornice on every wall, cinder piers flush in the wall at the z positions `pz` on both side walls and the x positions `px` on both end walls;
    `gaps`: ('x', z) leaves the side walls plain around z, ('z', x) the end walls around x (doorways)"""
    def gap(axis, v): return any(a == axis and abs(v - c) <= 3 for a, c in gaps)
    for z in range(z0 + 1, z1):
        if not gap("x", z):
            for fx, face in ((x0 - 1, "east"), (x1 + 1, "west")):
                E.fill(fx, 2, z, fx, 3, z, W); E.s(fx, 4, z, BST + "[facing=%s,half=bottom]" % face)
    for x in range(x0 + 1, x1):
        if not gap("z", x):
            for fz, face in ((z0 - 1, "south"), (z1 + 1, "north")):
                E.fill(x, 2, fz, x, 3, fz, W); E.s(x, 4, fz, BST + "[facing=%s,half=bottom]" % face)
    for z in pz:
        for x in (x0, x1):
            E.fill(x, 2, z, x, ytop, z, CIN); E.s(x, 2, z, W); E.s(x, ytop, z, CH)
    for x in px:
        for z in (z0, z1):
            E.fill(x, 2, z, x, ytop, z, CIN); E.s(x, 2, z, W); E.s(x, ytop, z, CH)


def connect(E):
    _c(E, names=("iron_bars", "radrock_wall", "cinder_block_wall"))


_SWAP = {"minecraft:lectern": (CINL, {"type": "bottom"}), "minecraft:redstone_lamp": (ORE, {}), "minecraft:cauldron": (RBARREL, {"facing": "up"}),
         "minecraft:stone_brick_stairs": (CINS, None), "minecraft:chest": (BARREL, {"facing": "up"})}


def finish(E, out):
    for k, (n, p) in list(E.R.b.items()):
        if n in _SWAP:
            nn, pp = _SWAP[n]; E.R.b[k] = (nn, dict(p) if pp is None else dict(pp)); E.R.nbt.pop(k, None)
    connect(E); shell(E, keep=2); trim_base(E)
    if leaks(E): seal(E, lambda c: W)
    E.save(out); return out
