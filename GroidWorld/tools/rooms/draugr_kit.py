"""Draugr (the barrow) blocks and shared helpers: stone and cobble under a mound, spruce timber, coarse dirt and roots, bone, soul light."""
import math, sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools')
from hand_kit import *
W = "stone_bricks"; MW = "mossy_stone_bricks"; CR = "cracked_stone_bricks"; COB = "cobblestone"; MC = "mossy_cobblestone"; CHS = "chiseled_stone_bricks"
SP = "spruce_planks"; LOG = "spruce_log"; DIRT = "coarse_dirt"; POD = "podzol"; GRAV = "gravel"; ROOT = "rooted_dirt"
BST = "stone_brick_stairs"; BSL = "stone_brick_slab"; CST = "cobblestone_stairs"; CSL = "cobblestone_slab"; SPST = "spruce_stairs"; SPSL = "spruce_slab"
LAMP = "soul_lantern"; FIRE = "soul_campfire[facing=south,lit=true,signal_fire=false,waterlogged=false]"
BONE = "bone_block"; DRIP = "pointed_dripstone[thickness=tip,vertical_direction=down,waterlogged=false]"
def gate(E, side, c, n):
    s, f = E.s, E.fill
    if side in "ns":
        z0, z1 = (0, 1) if side == "n" else (n - 1, n - 2)
        f(c - 1, 2, z0, c + 1, 5, z0, "air"); f(c - 2, 2, z1, c + 2, 6, z1, "air")
        s(c - 2, 6, z1, BST + "[facing=east,half=top]"); s(c + 2, 6, z1, BST + "[facing=west,half=top]"); f(c - 2, 7, z1, c + 2, 7, z1, LOG + "[axis=x]")
    else:
        x0, x1 = (0, 1) if side == "w" else (n - 1, n - 2)
        f(x0, 2, c - 1, x0, 5, c + 1, "air"); f(x1, 2, c - 2, x1, 6, c + 2, "air")
        s(x1, 6, c - 2, BST + "[facing=south,half=top]"); s(x1, 6, c + 2, BST + "[facing=north,half=top]"); f(x1, 7, c - 2, x1, 7, c + 2, LOG + "[axis=z]")
def markers(E, spots):
    for (x, y, z, c) in spots: E.s(x, y, z, c + "_concrete")
def post(E, x, z, y1, y2):
    E.fill(x, y1, z, x, y2, z, LOG + "[axis=y]")
def hang(E, x, z, ytop, n=2):
    while E.g(x, ytop + 1, z) == "air" and (x, ytop + 1, z) in E.R.b and ytop < 30: ytop += 1
    E.fill(x, ytop - n + 1, z, x, ytop, z, "chain[axis=y]"); E.s(x, ytop - n, z, LAMP + "[hanging=true]")
def patch(E, cx, cz, rx, rz, blk, only, y=1):
    for x in range(int(cx - rx) - 1, int(cx + rx) + 2):
        for z in range(int(cz - rz) - 1, int(cz + rz) + 2):
            if ((x - cx) / rx) ** 2 + ((z - cz) / rz) ** 2 <= 1 and (x, y, z) in E.R.b and E.g(x, y, z) in only and E.g(x, y + 1, z) == "air": E.s(x, y, z, blk)
GROUND = ("cobblestone", "stone_bricks", "mossy_cobblestone", "coarse_dirt", "podzol", "gravel")
def earth(E, cx, cz, rx, rz, blk=DIRT): patch(E, cx, cz, rx, rz, blk, GROUND)
def heap(E, cx, cz, rr, h, blks=(DIRT, COB)):
    for x in range(cx - rr, cx + rr + 1):
        for z in range(cz - rr, cz + rr + 1):
            d = math.hypot(x - cx, z - cz) / rr
            if d <= 1 and E.g(x, 2, z) == "air" and (x, 2, z) in E.R.b:
                for y in range(2, 2 + int(h * (1 - d)) + 1): E.s(x, y, z, blks[0] if (x + y + z) % 3 else blks[1])
def stone(E, x, z, h, rot="y"):
    """a standing stone: a leaning column of cobble capped with a slab"""
    E.fill(x, 2, z, x, 1 + h, z, COB); E.s(x, 2 + h, z, CSL + "[type=bottom]")
def roots(E, x, z, n=3):
    """hanging roots from the roof (rooted dirt cell + hanging_roots)"""
    c = None
    for y in range(2, 30):
        if (x, y, z) in E.R.b and E.g(x, y, z) != "air": c = y; break
    if c is None: return
    for k in range(1, n + 1):
        if E.g(x, c - k, z) == "air": E.s(x, c - k, z, "hanging_roots[waterlogged=false]" if k == n else ROOT)
