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
