"""Toxic Caves blocks and the few helpers the toxic room scripts share (no layouts here)."""
import sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools')
from hand_kit import *
A = "alexscaves:"
W = A + "radrock_bricks"; R = A + "radrock"; CH = A + "radrock_chiseled"; CIN = A + "cinder_block"; SC = A + "scrap_metal_plate"; RS = A + "rusty_scrap_metal"; RSP = A + "rusty_scrap_metal_plate"
ACID = A + "acid"; ACIDR = A + "acidic_radrock"; ROD = A + "uranium_rod"; ORE = A + "radrock_uranium_ore"; ST = A + "radrock_stairs"; SL = A + "radrock_slab"; BST = A + "radrock_brick_stairs"
WASTE = A + "unrefined_waste"; DRUM = A + "waste_drum"; BARREL = A + "metal_barrel"; RBARREL = A + "rusty_barrel"; URB = A + "block_of_uranium"
DRIP = "pointed_dripstone[thickness=tip,vertical_direction=down,waterlogged=false]"
CINS = A + "cinder_block_stairs"; CINL = A + "cinder_block_slab"
def gate(E, side, c, n, T=None):
    """3 wide (4 high) in the wall plane, 5 wide (5 high + arch) one cell in; side in n/s/w/e, c the middle coordinate along the wall, n the box size."""
    s, f = E.s, E.fill
    if side in "ns":
        z0, z1 = (0, 1) if side == "n" else (n - 1, n - 2)
        f(c - 1, 2, z0, c + 1, 5, z0, "air"); f(c - 2, 2, z1, c + 2, 6, z1, "air")
        s(c - 2, 6, z1, BST + "[facing=east,half=top]"); s(c + 2, 6, z1, BST + "[facing=west,half=top]"); f(c - 2, 7, z1, c + 2, 7, z1, CH)
    else:
        x0, x1 = (0, 1) if side == "w" else (n - 1, n - 2)
        f(x0, 2, c - 1, x0, 5, c + 1, "air"); f(x1, 2, c - 2, x1, 6, c + 2, "air")
        s(x1, 6, c - 2, BST + "[facing=south,half=top]"); s(x1, 6, c + 2, BST + "[facing=north,half=top]"); f(x1, 7, c - 2, x1, 7, c + 2, CH)
def markers(E, spots):
    for (x, y, z, c) in spots: E.s(x, y, z, c + "_concrete")

# Toxic Caves rule (owner, 2026-11-19): nothing out of an office or a library in a cave: no lecterns, no redstone lamps, no brick stairs, no cauldrons.
_SWAP = {"minecraft:lectern": (CINL, {"type": "bottom"}), "minecraft:redstone_lamp": (ORE, {}), "minecraft:cauldron": (RBARREL, {"facing": "up"}),
         "minecraft:stone_brick_stairs": (CINS, None), "minecraft:chest": (BARREL, {"facing": "up"})}
_hand_finish = finish
def finish(E, out):
    for k, (n, p) in list(E.R.b.items()):
        if n in _SWAP:
            nn, pp = _SWAP[n]
            E.R.b[k] = (nn, dict(p) if pp is None else dict(pp))
            E.R.nbt.pop(k, None)
    return _hand_finish(E, out)
