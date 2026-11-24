"""Herobrine's memory arena (structures/memory/arena/legend_herobrine.nbt), built by hand: the Hollowed World (owner's pick, 2026-11-24).
Story: a dead overworld clearing at night, ringed by a broken bowl of stone cliffs. Someone has been here before the player: long two-high
tunnels bored dead straight into the stone, torches burning at their far ends where nobody would set them, trees stripped of every leaf.
The grass of the clearing is worn into coarse dirt and podzol in broad patches, a trodden path runs in from the south gap. In the east
(his angle, -18 degrees) the cliff opens on a cave mouth: his statue on a mossy cobblestone plinth, redstone torches on the cave walls.
The ring inside radius 20 stays flat and open (legend_ring.py): his Domain raises its own shrine and pillars on it.
Run from GroidWorld/: python tools/hand_builds/memory_legend_herobrine.py <any .nbt> <out.nbt>"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from legend_ring import *

A = ANGLE["herobrine"]
E = blank(sys.argv[1]); s = E.s; g = E.g


def cliff(x, z):
    """The cliff's top over the floor at (x, z), 0 where there is none: a bowl rising from radius 21.5, ragged in height round the ring, low at the south gap."""
    d = r(x, z)
    if d < 21.0 or d > 31.5: return 0
    a = ang(x, z)
    top = 11 + 4 * noise(math.cos(math.radians(a)) * 9, math.sin(math.radians(a)) * 9, .7, .5, 2.1) + 2.5 * math.sin(math.radians(a) * 3 + 1)
    top = top * min(1, (d - 20.5) / 1.5) + max(0, d - 22) * 0.45                   # rises off the floor, keeps climbing outward
    gap = abs(da(x, z, 90))
    if gap < 14: top *= max(0.15, gap / 14) ** 1.3                         # the south gap: the way in
    return max(0, int(round(top)))


# --- the clearing: grass worn into broad patches, a trodden path from the south ---------------------------------------------------------
for x in range(N):
    for z in range(N):
        d = r(x, z)
        if d > 31.5: continue
        for y in range(FL - 4, FL): s(x, y, z, "dirt" if y > FL - 3 else "stone")
        top = "grass_block[snowy=false]"
        n = noise(x, z, .11, .17, .4)
        if n > .45: top = "coarse_dirt"
        elif n < -.5: top = "podzol[snowy=false]"
        if abs(x - C) <= 1 + (z % 5 == 0) and z > C + 4 and d <= 30 and noise(x, z, .3, .3, 3) > -.6: top = "dirt_path"
        s(x, FL, z, top)

# --- the cliffs: stone with broad andesite and tuff bands, cobble at the foot, moss and grass on the lips ---------------------------------
for x in range(N):
    for z in range(N):
        t = cliff(x, z)
        if not t: continue
        for y in range(FL + 1, FL + t + 1):
            band = noise(x * .3, y * 1.7 + z * .3, .5, .4, 1.1)
            st = "andesite" if band > .5 else "tuff" if band < -.55 else "stone"
            if y <= FL + 1 and noise(x, z, .4, .5, 5) > .1: st = "cobblestone" if noise(x, z, .9, .8, 6) > 0 else "mossy_cobblestone"
            s(x, y, z, st)
        lip = FL + t
        if noise(x, z, .25, .3, 7) > -.3: s(x, lip, z, "grass_block[snowy=false]")
        if noise(x, z, .6, .5, 8) > .55 and lip + 1 < HT: s(x, lip + 1, z, "short_grass" if noise(x, z, 1.3, .9, 9) > 0 else "fern")
        elif noise(x, z, .6, .5, 8) < -.7 and lip + 1 < HT: s(x, lip + 1, z, "dead_bush")
# loose boulders at the cliffs' feet, clump by clump
for (B, d, w) in ((30, 21.2, 2), (150, 21.4, 1), (205, 21.0, 2), (245, 21.3, 1), (60, 21.6, 1), (330, 21.2, 1)):
    bx, bz = at(B, d)
    for dx in range(-w, w + 1):
        for dz in range(-w, w + 1):
            for dy in range(0, w + 1 - max(abs(dx), abs(dz)) + 0):
                if r(bx + dx, bz + dz) >= 20.6 and abs(dx) + abs(dz) + dy <= w + 1:
                    s(bx + dx, FL + 1 + dy, bz + dz, "mossy_cobblestone" if (dx + dz + dy) % 3 == 0 else "cobblestone")

# --- the tunnels: two high, one wide, dead straight into the stone, a torch at the far end -----------------------------------------------
for (B, y0, depth) in ((20, 1, 8), (48, 4, 7), (115, 1, 9), (140, 5, 6), (170, 2, 8), (198, 6, 6), (228, 1, 8), (262, 3, 7), (300, 1, 9), (322, 5, 6), (352, 2, 7)):
    a = math.radians(B)
    last = None
    for k in range(0, 40):
        d = 20.6 + k * 0.5
        x, z = round(C + math.cos(a) * d), round(C + math.sin(a) * d)
        if r(x, z) > 20.6 + depth: break
        if cliff(x, z) < y0 + 2: continue
        for yy in (FL + y0, FL + y0 + 1): s(x, yy, z, "air")
        s(x, FL + y0 - 1, z, "stone" if y0 > 1 else g(x, FL, z))
        last = (x, z)
    if last:
        x, z = last
        s(x, FL + y0, z, "torch")
        tx, tz = at(B, 20.6 + depth + 0.8)
        if (tx, FL + y0, tz) not in E.R.b: s(tx, FL + y0, tz, "stone"); s(tx, FL + y0 + 1, tz, "stone")
# a few torches stuck on the open cliff face, where nobody stood to set them
for (B, y) in ((75, 7), (185, 9), (280, 8)):
    for k in range(40):
        x, z = at(B, 21 + k * .4)
        if (x, FL + y, z) in E.R.b and g(x, FL + y, z) not in ("air",):
            fx, fz = at(B, 21 + (k - 1) * .4)
            s(fx, FL + y, fz, "wall_torch[facing=%s]" % card(fx - x, fz - z))
            break

# --- dead trees: no leaf left, a few branches, on the clearing's rim and the cliff tops -----------------------------------------------------
def tree(x, z, base, hgt, wood="spruce_log", lean=0):
    for y in range(base + 1, base + hgt + 1): s(x + (lean if y > base + hgt - 2 else 0), y, z, wood + "[axis=y]")
    for (dx, dz, yy, ln) in ((1, 0, hgt - 3, 2), (-1, 0, hgt - 1, 1), (0, 1, hgt - 2, 2), (0, -1, hgt - 4, 1)):
        for k in range(1, ln + 1):
            if r(x + dx * k, z + dz * k) < 20.6: break
            s(x + dx * k, base + yy + (k > 1), z + dz * k, wood + "[axis=%s]" % ("x" if dx else "z"))
    s(x + lean, base + hgt + 1, z, "spruce_fence" if wood == "spruce_log" else "dark_oak_fence")
for (B, d, hg, w) in ((10, 22.5, 7, "spruce_log"), (100, 23.0, 6, "dark_oak_log"), (135, 22.0, 8, "spruce_log"), (215, 22.4, 6, "dark_oak_log"),
                      (250, 22.0, 9, "spruce_log"), (290, 22.6, 7, "dark_oak_log"), (55, 28.5, 6, "spruce_log"), (160, 28.0, 7, "dark_oak_log"),
                      (310, 28.6, 6, "spruce_log"), (235, 29.0, 8, "dark_oak_log")):
    x, z = at(B, d)
    if in_alcove(x, z, A, 5): continue
    base = FL + cliff(x, z)
    hg = min(hg, HT - 3 - base)                                            # inside the template
    if hg >= 4: tree(x, z, base, hg, w, 1 if hg > 7 else 0)

# --- the cave mouth in the east: his statue on its plinth ----------------------------------------------------------------------------------
px, pz = pedestal(A)
for x in range(N):
    for z in range(N):
        u, v = uv(x, z, A)
        if 20.0 <= u <= 29.5 and abs(v) <= 3.5:
            s(x, FL, z, "stone" if abs(v) > 2.5 else "mossy_cobblestone" if noise(x, z, .9, .7, 4) > .2 else "cobblestone")
            roof = FL + 7 - (1 if abs(v) > 2.5 else 0) - (1 if u > 27.5 else 0)
            for y in range(FL + 1, roof + 1): s(x, y, z, "air")
            if r(x, z) >= 20.5: s(x, roof + 1, z, "stone")
            if u > 28.5:
                for y in range(FL + 1, roof + 2): s(x, y, z, "stone" if (y + x) % 4 else "andesite")
        elif 20.0 <= u <= 29.5 and 3.5 < abs(v) <= 5.0 and r(x, z) >= 20.5:
            for y in range(FL + 1, FL + 9): s(x, y, z, "stone" if y % 3 else "andesite")
s(px, FL + 1, pz, "mossy_cobblestone")
for (dv, du) in ((-3, 22), (3, 22), (-3, 26), (3, 26)):                   # redstone torches on the cave walls
    a = math.radians(A); ca, sa = math.cos(a), math.sin(a)
    x, z = round(C + du * ca - dv * sa), round(C + du * sa + dv * ca)
    ox, oz = round(C + du * ca - (dv + (1 if dv > 0 else -1)) * sa), round(C + du * sa + (dv + (1 if dv > 0 else -1)) * ca)
    s(x, FL + 4, z, "redstone_wall_torch[facing=%s,lit=true]" % card(x - ox, z - oz))
for k in (-1, 1):                                                          # the cave's lip: cobble steps down to the clearing
    for v in range(-3, 4):
        a = math.radians(A); x, z = round(C + 20.6 * math.cos(a) - v * math.sin(a)), round(C + 20.6 * math.sin(a) + v * math.cos(a))
        if r(x, z) >= 20.5: s(x, FL, z, "cobblestone")

# --- the way in: a gap in the south cliffs, two fence posts with lanterns -------------------------------------------------------------------
for z in range(C + 21, N - 1):
    for x in range(C - 3, C + 4):
        for y in range(FL + 1, FL + 6):
            if (x, y, z) in E.R.b and abs(x - C) <= 2: s(x, y, z, "air")
        if abs(x - C) <= 1: s(x, FL, z, "dirt_path")
for x in (C - 3, C + 3):
    s(x, FL + 1, C + 22, "spruce_fence"); s(x, FL + 2, C + 22, "spruce_fence"); s(x, FL + 3, C + 22, "lantern[hanging=false,waterlogged=false]")

H.K.declutter = lambda R: None
import arena_kit as K
K.joins(E)
check(E, A)
E.save(sys.argv[2])
print("saved", sys.argv[2])
