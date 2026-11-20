"""Cursed Tomb blocks for the hand-built rooms (tools/rooms/tomb_*.py). Palette (SETS.md "The Cursed Tomb"): cut sandstone walls, smooth sandstone floors and vaults,
chiseled sandstone columns, cut red sandstone trim and runners, plain sandstone inlay, red sandstone rubble, gold idols, amber glass, bone blocks, lanterns.
The room scripts are written with the same names as sanctum_kit (BR, TL, PIL...); every block id they place is translated to the Tomb's here, so a Tomb script
differs from its Sanctum twin only in story. Vanilla blocks only."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H
from sanctum_kit import *
import sanctum_kit as SK

MAP = {
    "soul_slate_bricks": "cut_sandstone", "cracked_soul_slate_bricks": "red_sandstone", "soul_slate_tiles": "smooth_sandstone",
    "chiseled_soul_slate_tiles": "cut_red_sandstone", "pale_soul_slate": "sandstone", "soul_slate": "cut_sandstone",
    "etched_soul_slate_bricks": "chiseled_red_sandstone", "etched_soul_slate_tiles": "chiseled_red_sandstone",
    "soul_slate_brick_pillar": "chiseled_sandstone", "soul_slate_brick_stairs": "sandstone_stairs", "soul_slate_brick_slab": "cut_sandstone_slab",
    "soul_slate_tile_stairs": "smooth_sandstone_stairs", "soul_slate_tile_slab": "smooth_sandstone_slab", "soul_slate_brick_wall": "sandstone_wall",
    "soul_slate_tile_wall": "sandstone_wall", "soul_glass": "yellow_stained_glass", "soul_magma_block": "magma_block", "netherite_grate": "magma_block",
    "rusty_netherite_grate": "gravel", "stacked_bones": "bone_block", "bone_fence": "jungle_fence", "soul_skeleton_skull_candle": "skeleton_skull",
    "ectoplasm": "water", "soul_lantern": "lantern", "stacked_bone_slab": "cut_sandstone_slab", "wither_bone_block": "bone_block", "soul_path": "sand",
}
KEEP = {"stairs": ("facing", "half", "shape", "waterlogged"), "slab": ("type", "waterlogged"), "wall": ("north", "south", "east", "west", "up", "waterlogged"),
        "fence": ("north", "south", "east", "west", "waterlogged"), "lantern": ("hanging", "waterlogged")}


def translate(st):
    n, p = H.parse(st)
    short = n.split(":")[-1]
    if not n.startswith("netherexp:"): return st
    if short.endswith("gargoyle_statue"):
        up = p.get("half") == "upper"; lo = p.get("half") == "lower"
        return "gold_block" if (up or not lo) else "chiseled_sandstone"
    t = MAP.get(short, "cut_sandstone")
    keys = ()
    for k, v in KEEP.items():
        if t.endswith(k): keys = v
    pr = {k: v for k, v in p.items() if k in keys}
    if not pr: return t
    return t + "[" + ",".join("%s=%s" % kv for kv in pr.items()) + "]"


_orig_s = H.Ed.s
def _s(self, x, y, z, st): _orig_s(self, x, y, z, translate(st))
H.Ed.s = _s

# the constants in sanctum_kit keep their names; refresh the ones scripts use directly as block ids
BRT = "cut_sandstone"


def solid(E, x, y, z):
    n = E.g(x, y, z)
    return (x, y, z) in E.R.b and "sandstone" in n and not n.endswith(("stairs", "slab", "wall"))


def connect(E):
    for (x, y, z), (n, p) in list(E.R.b.items()):
        nm = n.split(":")[-1]
        if nm in ("jungle_fence", "sandstone_wall"):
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
    if leaks(E): seal(E, lambda c: "minecraft:cut_sandstone")
    E.save(out); return out
