"""Magnetic Caves blocks and helpers for the hand-built rooms (tools/rooms/magnetic_*.py), on the Copper kit's generic helpers.
Palette (SETS.md "The Magnetic Caves"): galena bricks walls, galena pillar posts, packed galena + galena floors, scrap plate machinery, rusty scaffolding, red (scarlet) and
blue (azure) concrete bands, scarlet/azure neodymium + energized galena as the two poles. Scarlet on the west/north, azure on the east/south.
Templates: `git show 07d331048:GroidWorld/src/main/resources/data/groidcinematics/structures/magnetic/delve/<room>.nbt` (before the earlier hand pass). Only jigsaws are kept."""
import os, sys, math
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import hand_room as H
from hand_room import *
from copper_kit import air, markers, hang, stair_pass, round_hall, polar, facing_in, panel, start, put_jigsaws, connect as _c
A = "alexscaves:"
W = A + "galena_bricks"; R = A + "galena"; PG = A + "packed_galena"; ORE = A + "galena_iron_ore"; SC = A + "scrap_metal_plate"; SM = A + "scrap_metal"
RSC = A + "rusty_scrap_metal_plate"; RSM = A + "rusty_scrap_metal"
SCR = A + "energized_galena_scarlet"; AZ = A + "energized_galena_azure"; NEU = A + "energized_galena_neutral"
NS = A + "block_of_scarlet_neodymium"; NA = A + "block_of_azure_neodymium"
BST = A + "galena_brick_stairs"; BSL = A + "galena_brick_slab"; GST = A + "galena_stairs"; GSL = A + "galena_slab"; GWALL = A + "galena_brick_wall"
TESLA = A + "tesla_bulb"; BARREL = A + "metal_barrel"; RBARREL = A + "rusty_barrel"; SWARF = A + "metal_swarf"; SCAF = A + "metal_scaffolding"; RSCAF = A + "rusty_scaffolding"
REBAR = A + "metal_rebar"; RAIL = A + "magnetic_levitation_rail"; ACT = A + "magnetic_activator"
SMAG = A + "scarlet_magnet"; AMAG = A + "azure_magnet"; MLIGHT = A + "magnetic_light"
RED = "red_concrete"; BLUE = "blue_concrete"
LAMP = "lantern"; CHAIN = "chain[axis=y]"
IRONB = "iron_bars"


def pil(shape=3, axis="y"): return A + "galena_pillar[axis=%s,shape=%d]" % (axis, shape)
def spire(shape, down=False): return A + "galena_spire[shape=%d,down=%s]" % (shape, "true" if down else "false")


def column(E, x, z, y1, y2, north=True, cap=True):
    """a galena pillar post (foot shape 1, shaft 3, head 2) with a neodymium foot and an energized ring"""
    E.fill(x, y1, z, x, y2, z, pil(3))
    E.s(x, y1, z, pil(1)); E.s(x, y2, z, pil(2))
    if cap: E.s(x, y1 + 1, z, SCR if north else AZ)


def gate(E, side, c, n, top=6):
    """3x4 corridor to the box edge, 5x5 flare, upside-down brick stairs as the arch, pillar jambs, a lintel whose ends are the poles."""
    s, f = E.s, E.fill
    if side in "ns":
        z0, z1 = (0, 1) if side == "n" else (n - 1, n - 2)
        f(c - 1, 2, z0, c + 1, 5, z0, "air"); f(c - 2, 2, z1, c + 2, 6, z1, "air")
        f(c - 2, 2, z0, c - 2, 6, z0, W); f(c + 2, 2, z0, c + 2, 6, z0, W); f(c - 2, 6, z0, c + 2, 6, z0, W)
        s(c - 2, 6, z1, BST + "[facing=east,half=top]"); s(c + 2, 6, z1, BST + "[facing=west,half=top]")
        f(c - 3, 2, z1, c - 3, 7, z1, pil(3)); f(c + 3, 2, z1, c + 3, 7, z1, pil(3))
        f(c - 2, 7, z1, c + 2, 7, z1, PG); s(c - 2, 7, z1, SCR); s(c + 2, 7, z1, AZ)
    else:
        x0, x1 = (0, 1) if side == "w" else (n - 1, n - 2)
        f(x0, 2, c - 1, x0, 5, c + 1, "air"); f(x1, 2, c - 2, x1, 6, c + 2, "air")
        f(x0, 2, c - 2, x0, 6, c - 2, W); f(x0, 2, c + 2, x0, 6, c + 2, W); f(x0, 6, c - 2, x0, 6, c + 2, W)
        s(x1, 6, c - 2, BST + "[facing=south,half=top]"); s(x1, 6, c + 2, BST + "[facing=north,half=top]")
        f(x1, 2, c - 3, x1, 7, c - 3, pil(3)); f(x1, 2, c + 3, x1, 7, c + 3, pil(3))
        f(x1, 7, c - 2, x1, 7, c + 2, PG); s(x1, 7, c - 2, SCR); s(x1, 7, c + 2, AZ)


def mound(E, cells, mat=SC, alt=SM, base=2):
    """a hand-drawn heap: cells = {(x, z): top y}; the surface material alternates by cell so it reads as heaped scrap, not stripes"""
    for (x, z), t in cells.items():
        for y in range(base, t + 1): E.s(x, y, z, mat if (x * 5 + z * 3 + y) % 4 else alt)


def drip(E, x, z, ytop, n=2):
    """a galena spire hanging from the solid cell at ytop+1: n cells, tip last"""
    if n == 1: E.s(x, ytop, z, spire(0, True)); return
    for i in range(n):
        E.s(x, ytop - i, z, spire(3 if i == 0 else (1 if i < n - 1 else 0), True))


import copper_kit as _ck
_ck.SOLID = _ck.SOLID + ("galena", "scrap", "neodymium", "energized")


def connect(E):
    _c(E, names=("iron_bars", "galena_brick_wall"))


def finish(E, out):
    connect(E); shell(E, keep=2); trim_base(E)
    if leaks(E): seal(E, lambda c: W)
    E.save(out); return out


# ---------- composite parts (v2: heavy architecture like Alex's Caves' own ruins: fat pillars, plate caps, magnets on activators) ----------
def fat(E, x, z, y1, y2, n=2, north=True, stripe=(3,)):
    """an n x n cluster of galena pillar from y1 to y2 (x,z the low corner): foot and head shapes, a plate collar at foot and head, energized stripes (offsets from y1)"""
    for dx in range(n):
        for dz in range(n):
            E.fill(x + dx, y1, z + dz, x + dx, y2, z + dz, pil(3)); E.s(x + dx, y1, z + dz, pil(1)); E.s(x + dx, y2, z + dz, pil(2))
    for d in stripe:
        for dx in range(n):
            for dz in range(n):
                if 0 < dx < n - 1 and 0 < dz < n - 1: continue
                if y1 + d < y2: E.s(x + dx, y1 + d, z + dz, SCR if north else AZ)
    for yy in (y1, y2):
        for dx in range(-1, n + 1):
            for dz in range(-1, n + 1):
                if dx in (-1, n) or dz in (-1, n):
                    if E.g(x + dx, yy, z + dz) == "air": E.s(x + dx, yy, z + dz, GSL + "[type=%s]" % ("bottom" if yy == y1 else "top"))


def mag(E, x, y, z, north=True, face="up"):
    """a magnet the way Alex's Caves builds one: on an activator on a plinth"""
    E.s(x, y, z, SC); E.s(x, y + 1, z, ACT + "[facing=%s]" % face); E.s(x, y + 2, z, (SMAG if north else AMAG) + "[facing=%s,powered=false]" % face)


def hoist(E, x, z, ybeam, ymag, north=True):
    """a trolley on the beam at ybeam, a chain to a magnet hanging at ymag (chain links connect beam and magnet)"""
    E.s(x, ybeam, z, SC)
    if ybeam - 1 > ymag: E.fill(x, ymag + 1, z, x, ybeam - 1, z, CHAIN)
    E.s(x, ymag, z, (SMAG if north else AMAG) + "[facing=down,powered=false]")


def rib(E, axis, fixed, lo, hi, y, mat=None):
    """a galena pillar beam along axis ('x' or 'z') at height y, plate corbels at the ends"""
    for v in range(lo, hi + 1):
        x, z = (v, fixed) if axis == "x" else (fixed, v)
        E.s(x, y, z, mat or pil(3, axis))
    for v in (lo, hi):
        x, z = (v, fixed) if axis == "x" else (fixed, v)
        E.s(x, y - 1, z, SC)


def rubble(E, cells, mat=R, alt=ORE):
    """hand-placed humps standing on the floor against walls: cells = [(x, z, h)], top cell a slab so it reads as broken rock, not a column"""
    for (x, z, h) in cells:
        for y in range(2, 2 + h): E.s(x, y, z, mat if (x * 7 + z * 3 + y) % 6 else alt)
        E.s(x, 2 + h, z, GSL + "[type=bottom]")


def coil(E, x, z, y1, h, north=True, node=True):
    """a neodymium coil: block foot, pillar shaft, node faces, tesla bulb on top"""
    blk = NS if north else NA
    E.s(x, y1, z, blk)
    E.fill(x, y1 + 1, z, x, y1 + h - 1, z, A + ("scarlet" if north else "azure") + "_neodymium_pillar[facing=up,top=false]")
    E.s(x, y1 + h, z, TESLA + "[down=false]")


def lamp_wall(E, x, y, z, face):
    E.s(x, y, z, MLIGHT + "[facing=%s]" % face)


def barrels(E, cells, rusty=False):
    for (x, y, z) in cells: E.s(x, y, z, (RBARREL if rusty else BARREL) + "[facing=up,open=false]")


def stack(E, x, z, w, d, h, mat=SC):
    """a block stack of plate (ingots/crates): w x d, h high, top row stepped back"""
    E.fill(x, 2, z, x + w - 1, 1 + h, z + d - 1, mat)
    E.fill(x + 1, 2 + h, z, x + w - 2, 2 + h, z + d - 1, mat) if h and w > 2 else None


def rect_walls(E, x0, x1, z0, z1, ytop, pz=(), px=(), gaps=(), lamps=True):
    """wall dressing for a rectangular room whose inner cells run x0..x1, z0..z1 (walls are the cells just outside): a brick footing two high
    with a stair cornice, pillar pilasters (energized stripe, plate cap) at the z positions `pz` on both side walls and the x positions `px` on both end walls,
    magnetic lights on the pilasters. `gaps` = list of (axis, centre): a doorway whose 7 cells are left plain."""
    def gap(axis, v): return any(a == axis and abs(v - c) <= 3 for a, c in gaps)
    for v in range(z0 + 1, z1):
        if gap("w", v) or gap("z", v): pass
    for z in range(z0 + 1, z1):
        if not gap("x", z):
            for fx, face in ((x0 - 1, "east"), (x1 + 1, "west")):
                E.fill(fx, 2, z, fx, 3, z, W); E.s(fx, 4, z, BST + "[facing=%s,half=bottom]" % face)
    for x in range(x0 + 1, x1):
        if not gap("z", x):
            for fz, face in ((z0 - 1, "south"), (z1 + 1, "north")):
                E.fill(x, 2, fz, x, 3, fz, W); E.s(x, 4, fz, BST + "[facing=%s,half=bottom]" % face)
    for z in pz:
        for x, nth, face in ((x0, True, "east"), (x1, False, "west")):
            E.fill(x, 2, z, x, ytop, z, pil(3)); E.s(x, 2, z, pil(1)); E.s(x, ytop, z, pil(2)); E.s(x, 6, z, SCR if nth else AZ); E.s(x, ytop + 1, z, SC)
            if lamps: E.s(x + (1 if nth else -1), 7, z, MLIGHT + "[facing=%s]" % face)
    for x in px:
        for z, nth, face in ((z0, True, "south"), (z1, False, "north")):
            E.fill(x, 2, z, x, ytop, z, pil(3)); E.s(x, 2, z, pil(1)); E.s(x, ytop, z, pil(2)); E.s(x, 6, z, SCR if x < (x0 + x1) // 2 else AZ); E.s(x, ytop + 1, z, SC)
            if lamps: E.s(x, 7, z + (1 if nth else -1), MLIGHT + "[facing=%s]" % face)


# hand-drawn rock outcrops: offset -> height (three shapes), placed at chosen coordinates; the top is a galena slab so it reads as broken rock
OUTCROPS = (
    {(0, 0): 4, (1, 0): 3, (-1, 0): 2, (0, 1): 3, (0, -1): 2, (1, 1): 2, (-1, 1): 1, (2, 0): 1, (0, 2): 1, (-1, -1): 1},
    {(0, 0): 3, (1, 0): 3, (2, 0): 2, (0, 1): 2, (1, 1): 2, (-1, 0): 1, (3, 0): 1, (1, -1): 1, (2, 1): 1},
    {(0, 0): 5, (0, 1): 3, (1, 0): 2, (-1, 0): 2, (0, -1): 1, (1, 1): 1, (-1, 1): 1},
)


def outcrop(E, x, z, k, mat=R):
    shape = OUTCROPS[k % len(OUTCROPS)]
    for (dx, dz), h in shape.items():
        if E.g(x + dx, 2, z + dz) != "air": continue
        for y in range(2, 2 + h): E.s(x + dx, y, z + dz, mat if (dx * 5 + dz * 3 + y) % 5 else ORE)
        E.s(x + dx, 2 + h, z + dz, GSL + "[type=bottom]")
    E.s(x, 2 + shape[(0, 0)] + 1, z, spire(1)) if k % 3 != 1 else None


def watchpost(E, x, z, h=8):
    """a scaffold tower (rusty legs, a plate platform with a bar rail and a ladder side) standing on the floor"""
    for dx in (0, 2):
        for dz in (0, 2):
            for y in range(2, 2 + h): E.s(x + dx, y, z + dz, RSCAF + "[bottom=%s]" % ("true" if y == 2 else "false"))
    E.fill(x, 2 + h, z, x + 2, 2 + h, z + 2, SC)
    for dx in range(3):
        for dz in range(3):
            if (dx in (0, 2) or dz in (0, 2)) and (dx, dz) != (1, 0): E.s(x + dx, 3 + h, z + dz, IRONB)
    for y in range(2, 2 + h): E.s(x + 1, y, z - 1, SCAF + "[bottom=%s]" % ("true" if y == 2 else "false"))
    E.s(x + 1, 2 + h, z - 1, SCAF + "[bottom=false]")
    E.s(x + 1, 3 + h, z + 1, TESLA + "[down=false]")


def ring_step(E, cx, cz, r0, r1, mat=None):
    """a one-step plinth ring round a pole: slab ring r0..r1 at y=2 (flush walk-on: a slab is a half step) with a plate edge"""
    for x in range(cx - int(r1) - 1, cx + int(r1) + 2):
        for z in range(cz - int(r1) - 1, cz + int(r1) + 2):
            r = math.hypot(x - cx, z - cz)
            if r0 <= r <= r1:
                E.s(x, 2, z, SC if r >= r1 - 0.9 else (GSL + "[type=bottom]"))
