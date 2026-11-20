"""Soul Sanctum blocks and helpers for the hand-built rooms (tools/rooms/sanctum_*.py).
Palette (SETS.md "The Soul Sanctum"): soul slate bricks for the mass, cracked bricks where it failed, soul slate tiles for floors and vaults, chiseled tiles for trim,
brick pillars for piers and ribs, pale soul slate for inlay, soul glass, soul magma under netherite grate, ectoplasm, stacked bones, bone fences, skull candles,
soul lanterns on chains, the mod's gargoyle statues. Only Nether Expansion and vanilla blocks.
Templates: the generated rooms as on master before the hand pass (the file on master is the template until it is replaced); only the jigsaws are kept."""
import os, sys, math
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H
from hand_room import *
from copper_kit import start, put_jigsaws, air, markers, stair_pass, polar, facing_in

NX = "netherexp:"
BR = NX + "soul_slate_bricks"; CBR = NX + "cracked_soul_slate_bricks"; TL = NX + "soul_slate_tiles"; CT = NX + "chiseled_soul_slate_tiles"
PL = NX + "pale_soul_slate"; SL = NX + "soul_slate"; PIL = NX + "soul_slate_brick_pillar"; ETB = NX + "etched_soul_slate_bricks"; ETT = NX + "etched_soul_slate_tiles"
BST = NX + "soul_slate_brick_stairs"; BSL = NX + "soul_slate_brick_slab"; TST = NX + "soul_slate_tile_stairs"; TSL = NX + "soul_slate_tile_slab"
BWL = NX + "soul_slate_brick_wall"; GLASS = NX + "soul_glass"; MAGMA = NX + "soul_magma_block"; GRATE = NX + "netherite_grate[liquidlogged=air]"
RGRATE = NX + "rusty_netherite_grate"; BONES = NX + "stacked_bones"; BFENCE = NX + "bone_fence"; SKULL = NX + "soul_skeleton_skull_candle"
ECTO = NX + "ectoplasm"; LANT = "soul_lantern[hanging=true]"; SPATH = NX + "soul_path"; WITHER = NX + "wither_bone_block"


def hang(E, x, z, ytop, n=2, lamp=LANT):
    """chain of n links hanging from the solid cell at ytop+1, a soul lantern under it"""
    E.fill(x, ytop - n + 1, z, x, ytop, z, "chain[axis=y]"); E.s(x, ytop - n, z, lamp)


def gate(E, side, c, n, top=6):
    """a gate through a 2-thick wall of a box of size n: 3x4 corridor to the edge, 5x5 flare inside, brick pilasters, upside-down stair haunches, a chiseled lintel.
    side n/s: wall at z=0 / z=n-1, centre x=c; side w/e: wall at x=0 / x=n-1, centre z=c."""
    s, f = E.s, E.fill
    if side in "ns":
        z0, z1 = (0, 1) if side == "n" else (n - 1, n - 2)
        f(c - 1, 2, z0, c + 1, 5, z0, "air"); f(c - 2, 2, z1, c + 2, 6, z1, "air")
        f(c - 2, 2, z0, c - 2, 6, z0, BR); f(c + 2, 2, z0, c + 2, 6, z0, BR); f(c - 2, 6, z0, c + 2, 6, z0, CT)
        s(c - 2, 6, z1, BST + "[facing=east,half=top]"); s(c + 2, 6, z1, BST + "[facing=west,half=top]")
        f(c - 3, 2, z1, c - 3, 7, z1, PIL); f(c + 3, 2, z1, c + 3, 7, z1, PIL)
        f(c - 2, 7, z1, c + 2, 7, z1, CT)
    else:
        x0, x1 = (0, 1) if side == "w" else (n - 1, n - 2)
        f(x0, 2, c - 1, x0, 5, c + 1, "air"); f(x1, 2, c - 2, x1, 6, c + 2, "air")
        f(x0, 2, c - 2, x0, 6, c - 2, BR); f(x0, 2, c + 2, x0, 6, c + 2, BR); f(x0, 6, c - 2, x0, 6, c + 2, CT)
        s(x1, 6, c - 2, BST + "[facing=south,half=top]"); s(x1, 6, c + 2, BST + "[facing=north,half=top]")
        f(x1, 2, c - 3, x1, 7, c - 3, PIL); f(x1, 2, c + 3, x1, 7, c + 3, PIL)
        f(x1, 7, c - 2, x1, 7, c + 2, CT)


def pier(E, x, z, y1, y2, w=3):
    """a w x w pier from y1 to y2: bricks, pillar corners, a chiseled foot and cap"""
    h = w // 2
    for dx in range(-h, w - h):
        for dz in range(-h, w - h):
            corner = dx in (-h, w - h - 1) and dz in (-h, w - h - 1)
            E.fill(x + dx, y1, z + dz, x + dx, y2, z + dz, PIL + "[axis=y]" if corner else BR)
            E.s(x + dx, y1, z + dz, CT); E.s(x + dx, y2, z + dz, CT)


def rib(E, x1, y, z1, x2, z2):
    """a rib of brick pillar along x or z at height y"""
    ax = "x" if z1 == z2 else "z"
    E.fill(x1, y, z1, x2, y, z2, PIL + "[axis=%s]" % ax)


def stack(E, cells, base_y=2, block=BONES):
    """a heap: cells is {(x, z): height}, stacked bones, topped now and then by a skull candle (the caller places candles)"""
    for (x, z), h in cells.items():
        E.fill(x, base_y, z, x, base_y + h - 1, z, block)


def solid(E, x, y, z):
    n = E.g(x, y, z)
    return (x, y, z) in E.R.b and any(k in n for k in ("bricks", "pillar", "tiles", "slate", "bone_block", "glass", "grate")) and not n.endswith(("stairs", "slab", "wall", "fence"))


def connect(E):
    for (x, y, z), (n, p) in list(E.R.b.items()):
        nm = n.split(":")[-1]
        if nm in ("bone_fence", "soul_slate_brick_wall", "soul_slate_tile_wall"):
            pr = dict(p)
            for d, (dx, dz) in (("east", (1, 0)), ("west", (-1, 0)), ("south", (0, 1)), ("north", (0, -1))):
                nb = E.g(x + dx, y, z + dz)
                ok = nb == nm or solid(E, x + dx, y, z + dz)
                pr[d] = ("low" if ok else "none") if nm.endswith("wall") else ("true" if ok else "false")
            if nm.endswith("wall"): pr["up"] = "true"
            pr.setdefault("waterlogged", "false")
            E.R.b[(x, y, z)] = (n, pr)


def finish(E, out):
    connect(E); shell(E, keep=2); trim_base(E)
    if leaks(E): seal(E, lambda c: BR)
    E.save(out); return out
