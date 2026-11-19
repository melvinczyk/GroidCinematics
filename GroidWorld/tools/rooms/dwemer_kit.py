"""Dwemer (the dwarven ruin) blocks and shared helpers: stone brick and smooth stone, polished andesite, dwemer brass (block, pipe, gear), lanterns, chains."""
import math, sys; sys.path.insert(0, 'C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools')
from hand_kit import *
G = "groidcinematics:"
W = "stone_bricks"; SM = "smooth_stone"; PA = "polished_andesite"; CH = "chiseled_stone_bricks"; CR = "cracked_stone_bricks"
MB = G + "mb_dwemer_metal_block"; PIPE = G + "mb_dwemer_metal_pipe"; GEAR = G + "mb_dwemer_metal_pipe_gear"
BST = "stone_brick_stairs"; BSL = "stone_brick_slab"; PST = "polished_andesite_stairs"; PSL = "polished_andesite_slab"; SSL = "smooth_stone_slab"
LAMP = "lantern"; DRIP = "pointed_dripstone[thickness=tip,vertical_direction=down,waterlogged=false]"
def gate(E, side, c, n):
    s, f = E.s, E.fill
    if side in "ns":
        z0, z1 = (0, 1) if side == "n" else (n - 1, n - 2)
        f(c - 1, 2, z0, c + 1, 5, z0, "air"); f(c - 2, 2, z1, c + 2, 6, z1, "air")
        s(c - 2, 6, z1, BST + "[facing=east,half=top]"); s(c + 2, 6, z1, BST + "[facing=west,half=top]"); f(c - 2, 7, z1, c + 2, 7, z1, MB)
    else:
        x0, x1 = (0, 1) if side == "w" else (n - 1, n - 2)
        f(x0, 2, c - 1, x0, 5, c + 1, "air"); f(x1, 2, c - 2, x1, 6, c + 2, "air")
        s(x1, 6, c - 2, BST + "[facing=south,half=top]"); s(x1, 6, c + 2, BST + "[facing=north,half=top]"); f(x1, 7, c - 2, x1, 7, c + 2, MB)
def markers(E, spots):
    for (x, y, z, c) in spots: E.s(x, y, z, c + "_concrete")
def pipe_v(E, x, z, y1, y2): E.fill(x, y1, z, x, y2, z, PIPE + "[axis=y]")
def pipe_h(E, x1, x2, y, z, axis="x"): E.fill(x1, y, z, x2, y, z, PIPE + "[axis=%s]" % axis)
def column(E, x, z, y1, y2):
    E.fill(x, y1, z, x, y2, z, CH); E.s(x, y1, z, MB); E.s(x, y2, z, MB)
def hang(E, x, z, ytop, n=2):
    while E.g(x, ytop + 1, z) == "air" and (x, ytop + 1, z) in E.R.b and ytop < 30: ytop += 1
    E.fill(x, ytop - n + 1, z, x, ytop, z, "chain[axis=y]"); E.s(x, ytop - n, z, LAMP + "[hanging=true]")
def patch(E, cx, cz, rx, rz, blk, only, y=1):
    for x in range(int(cx - rx) - 1, int(cx + rx) + 2):
        for z in range(int(cz - rz) - 1, int(cz + rz) + 2):
            if ((x - cx) / rx) ** 2 + ((z - cz) / rz) ** 2 <= 1 and (x, y, z) in E.R.b and E.g(x, y, z) in only and E.g(x, y + 1, z) == "air": E.s(x, y, z, blk)
FLOOR = ("smooth_stone", "stone_bricks", "polished_andesite")
def floor_patch(E, cx, cz, rx, rz, blk): patch(E, cx, cz, rx, rz, blk, FLOOR)
def heap(E, cx, cz, rr, h):
    for x in range(cx - rr, cx + rr + 1):
        for z in range(cz - rr, cz + rr + 1):
            d = math.hypot(x - cx, z - cz) / rr
            if d <= 1 and E.g(x, 2, z) == "air" and (x, 2, z) in E.R.b:
                for y in range(2, 2 + int(h * (1 - d)) + 1): E.s(x, y, z, CR if (x + y + z) % 3 else W)
def gear_disc(E, cx, cy, cz, r, axis="z"):
    """a vertical gear: a ring of dwemer metal with spokes, in the plane perpendicular to `axis`"""
    for a in range(-r, r + 1):
        for b in range(-r, r + 1):
            d = math.hypot(a, b)
            ring = r - 0.9 <= d <= r + 0.4
            spoke = (a == 0 or b == 0 or abs(abs(a) - abs(b)) == 0) and d <= r and d > 1
            hub = d <= 1.2
            if ring or spoke or hub:
                if axis == "z": E.s(cx + a, cy + b, cz, GEAR if hub else MB)
                else: E.s(cx, cy + b, cz + a, GEAR if hub else MB)
