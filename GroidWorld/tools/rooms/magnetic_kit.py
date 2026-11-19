"""Magnetic Caves blocks and shared helpers (no layouts). Scarlet on the west/north, azure on the east/south in every room (colour-coded poles)."""
import math, sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools')
from hand_kit import *
A = "alexscaves:"
W = A + "galena_bricks"; R = A + "galena"; CH = A + "galena_pillar"; PG = A + "packed_galena"; SC = A + "scrap_metal_plate"; SM = A + "scrap_metal"
AZ = A + "energized_galena_azure"; SCR = A + "energized_galena_scarlet"; NEU = A + "energized_galena_neutral"; NA = A + "block_of_azure_neodymium"; NS = A + "block_of_scarlet_neodymium"
ST = A + "galena_stairs"; SL = A + "galena_slab"; BST = A + "galena_brick_stairs"; BSL = A + "galena_brick_slab"; TESLA = A + "tesla_bulb"; ORE = A + "galena_iron_ore"; SPIRE = A + "galena_spire"
BARREL = A + "metal_barrel"; SWARF = A + "metal_swarf"
DRIP = "pointed_dripstone[thickness=tip,vertical_direction=down,waterlogged=false]"
def gate(E, side, c, n):
    s, f = E.s, E.fill
    if side in "ns":
        z0, z1 = (0, 1) if side == "n" else (n - 1, n - 2)
        f(c - 1, 2, z0, c + 1, 5, z0, "air"); f(c - 2, 2, z1, c + 2, 6, z1, "air")
        s(c - 2, 6, z1, BST + "[facing=east,half=top]"); s(c + 2, 6, z1, BST + "[facing=west,half=top]"); f(c - 2, 7, z1, c + 2, 7, z1, PG)
        s(c - 2, 7, z1, SCR); s(c + 2, 7, z1, AZ)           # the lintel ends are the two poles
    else:
        x0, x1 = (0, 1) if side == "w" else (n - 1, n - 2)
        f(x0, 2, c - 1, x0, 5, c + 1, "air"); f(x1, 2, c - 2, x1, 6, c + 2, "air")
        s(x1, 6, c - 2, BST + "[facing=south,half=top]"); s(x1, 6, c + 2, BST + "[facing=north,half=top]"); f(x1, 7, c - 2, x1, 7, c + 2, PG)
        s(x1, 7, c - 2, SCR); s(x1, 7, c + 2, AZ)
def markers(E, spots):
    for (x, y, z, c) in spots: E.s(x, y, z, c + "_concrete")
def pole(E, x, z, y1, y2, north=True):
    """a pylon: neodymium block foot and head, galena pillar shaft, energized core ring"""
    E.fill(x, y1, z, x, y2, z, CH); E.s(x, y1, z, NS if north else NA); E.s(x, y2, z, NS if north else NA); E.s(x, (y1 + y2) // 2, z, SCR if north else AZ)

_hand_finish = finish
_SWAP = {"minecraft:lectern": (SL, {"type": "bottom"}), "minecraft:redstone_lamp": (NEU, {}), "minecraft:stone_brick_stairs": (BST, None), "minecraft:chest": (BARREL, {"facing": "up"}), "minecraft:cauldron": (BARREL, {"facing": "up"})}
def finish(E, out):
    for k, (n, p) in list(E.R.b.items()):
        if n in _SWAP:
            nn, pp = _SWAP[n]; E.R.b[k] = (nn, dict(p) if pp is None else dict(pp)); E.R.nbt.pop(k, None)
    return _hand_finish(E, out)
def boulder(E, cx, cy, cz, r, seed=0, mat=None):
    """a rock the field holds off the floor: an uneven lump, hand-sized by r"""
    mat = mat or R
    for x in range(cx - r - 1, cx + r + 2):
        for y in range(cy - r - 1, cy + r + 2):
            for z in range(cz - r - 1, cz + r + 2):
                d = math.sqrt((x - cx) ** 2 + 1.3 * (y - cy) ** 2 + (z - cz) ** 2) + ((x * 7 + y * 3 + z * 5 + seed) % 3) * 0.35
                if d <= r: E.s(x, y, z, mat if (x + y + z + seed) % 9 else ORE)
