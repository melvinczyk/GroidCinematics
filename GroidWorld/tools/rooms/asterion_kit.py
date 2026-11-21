"""Asterion (the Minotaur's labyrinth) blocks and shared helpers: ancient bricks and stone, mazesteel, greek fire, moss and vine."""
import math, sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools')
from hand_kit import *
G = "groidcinematics:"
W = G + "asterion_ancient_bricks"; MW = G + "asterion_ancient_mossy_bricks"; ST_ = G + "asterion_ancient_stone"; MS = G + "asterion_mossy_ancient_stone"
PM = G + "asterion_polished_mazesteel"; MB = G + "asterion_mazesteel_bricks"; MBLK = G + "asterion_mazesteel_block"; PIL = G + "asterion_pillar"
BST = G + "asterion_ancient_brick_stairs"; BSL = G + "asterion_ancient_brick_slab"; SST = G + "asterion_ancient_stone_stairs"; SSL = G + "asterion_ancient_stone_slab"
BARS = G + "asterion_mazesteel_bars"; LAMP = G + "asterion_greek_fire_lantern"; BRAZ = G + "asterion_greek_brazier"; MOSS = G + "asterion_ancient_moss"; MOSSC = G + "asterion_ancient_moss_carpet"
SHALE = G + "asterion_shale"; SH = G + "asterion_shale_bricks"; WALLB = G + "asterion_ancient_brick_wall"
CH = PM
DRIP = "pointed_dripstone[thickness=tip,vertical_direction=down,waterlogged=false]"
def gate(E, side, c, n):
    s, f = E.s, E.fill
    if side in "ns":
        z0, z1 = (0, 1) if side == "n" else (n - 1, n - 2)
        f(c - 1, 2, z0, c + 1, 5, z0, "air"); f(c - 2, 2, z1, c + 2, 6, z1, "air")
        s(c - 2, 6, z1, BST + "[facing=east,half=top]"); s(c + 2, 6, z1, BST + "[facing=west,half=top]"); f(c - 2, 7, z1, c + 2, 7, z1, PM)
    else:
        x0, x1 = (0, 1) if side == "w" else (n - 1, n - 2)
        f(x0, 2, c - 1, x0, 5, c + 1, "air"); f(x1, 2, c - 2, x1, 6, c + 2, "air")
        s(x1, 6, c - 2, BST + "[facing=south,half=top]"); s(x1, 6, c + 2, BST + "[facing=north,half=top]"); f(x1, 7, c - 2, x1, 7, c + 2, PM)
def markers(E, spots):
    for (x, y, z, c) in spots: E.s(x, y, z, c + "_concrete")
def column(E, x, z, y1, y2):
    E.fill(x, y1, z, x, y2, z, PIL); E.s(x, y1, z, PM); E.s(x, y2, z, PM)
def hang(E, x, z, ytop, n=2):
    while E.g(x, ytop + 1, z) == "air" and (x, ytop + 1, z) in E.R.b and ytop < 30: ytop += 1
    E.fill(x, ytop - n + 1, z, x, ytop, z, "chain[axis=y]"); E.s(x, ytop - n, z, LAMP + "[hanging=true]")
def _patch(E, cx, cz, rx, rz, blk, only, y=1):
    for x in range(int(cx - rx) - 1, int(cx + rx) + 2):
        for z in range(int(cz - rz) - 1, int(cz + rz) + 2):
            if ((x - cx) / rx) ** 2 + ((z - cz) / rz) ** 2 <= 1 and (x, y, z) in E.R.b and E.g(x, y, z) in only and E.g(x, y + 1, z) == "air": E.s(x, y, z, blk)
def moss_patch(E, cx, cz, rx, rz, y=1): _patch(E, cx, cz, rx, rz, MOSS, ("asterion_ancient_stone", "asterion_ancient_bricks"), y)
def mossy_stone(E, cx, cz, rx, rz, y=1): _patch(E, cx, cz, rx, rz, MS, ("asterion_ancient_stone",), y)
def heap(E, cx, cz, rr, h):
    for x in range(cx - rr, cx + rr + 1):
        for z in range(cz - rr, cz + rr + 1):
            d = math.hypot(x - cx, z - cz) / rr
            if d <= 1 and E.g(x, 2, z) == "air" and (x, 2, z) in E.R.b:
                for y in range(2, 2 + int(h * (1 - d)) + 1): E.s(x, y, z, W if (x + y + z) % 3 else MW)
patch = _patch
