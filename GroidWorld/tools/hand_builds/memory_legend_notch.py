"""Notch's memory arena (structures/memory/arena/legend_notch.nbt), built by hand: the Gilded Throne (owner's pick, 2026-11-24).
Story: a round throne hall of quartz and gold open to the sky at its middle. The floor is smooth quartz with a sunburst of quartz-brick
rays and two gold rings; round it an ambulatory under a quartz roof, its inner edge a colonnade of twelve quartz pillars (chiseled bases,
gold capitals, glowstone set in them), its outer wall pierced by tall windows of white and yellow glass in quartz frames. In the north (his
angle, -90 degrees) the throne bay: his statue on the two-step plinth, the throne's tall back behind it in gold and quartz with a gold sun,
yellow banners either side. The way in is an arched gate in the south.
The ring inside radius 20 stays flat and open (legend_ring.py): his Domain grows grass and gold over it.
Run from GroidWorld/: python tools/hand_builds/memory_legend_notch.py <any .nbt> <out.nbt>"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from legend_ring import *
import arena_kit as K

A = ANGLE["notch"]
E = blank(sys.argv[1]); s = E.s; g = E.g
RW, RO = 26.0, 28.5                         # the outer wall: inner face, outer face
ROOF = FL + 13                              # the ambulatory roof
TOPW = FL + 17                              # the wall's top


def stair(name, f, half="bottom"): return "%s[facing=%s,half=%s,shape=straight,waterlogged=false]" % (name, f, half)


# --- floor: smooth quartz, a sunburst of brick rays, two gold rings, chiseled heart -------------------------------------------------------------
for x in range(N):
    for z in range(N):
        d = r(x, z)
        if d > RO + 0.5: continue
        s(x, FL - 1, z, "quartz_block")
        st = "smooth_quartz"
        if d < 20.5:
            a = ang(x, z)
            if abs(((a + 11.25) % 22.5) - 11.25) * math.radians(1) * d < 0.75 and d > 3.5: st = "quartz_bricks"
            if 9.4 <= d < 10.3 or 16.4 <= d < 17.3: st = "gold_block"
            if d < 2.6: st = "chiseled_quartz_block"
            elif d < 3.5: st = "gold_block"
        elif d < RW: st = "quartz_bricks" if (int(ang(x, z) // 15) % 2) else "smooth_quartz"
        s(x, FL, z, st)

# --- the outer wall: quartz with a gold-trimmed cornice, tall windows between the pillars ---------------------------------------------------------
PIL = [i * 30 + 15 for i in range(12)]                                           # the colonnade's angles (between the spokes at 0/90/...)
for x in range(N):
    for z in range(N):
        d = r(x, z)
        if not (RW <= d <= RO): continue
        a = ang(x, z)
        near = min(abs(((a - p + 180) % 360) - 180) for p in PIL)
        window = 7 < near < 13                                                    # a window centred between two pillars
        for y in range(FL + 1, TOPW + 1):
            st = "smooth_quartz"
            if y == FL + 1: st = "chiseled_quartz_block" if near < 2 else "quartz_bricks"
            elif y == TOPW: st = "gold_block" if d < RW + 1 else "smooth_quartz"
            elif y == TOPW - 1: st = "quartz_bricks"
            elif near < 2: st = "quartz_pillar[axis=y]"
            elif window and FL + 3 <= y <= FL + 12 and d < RW + 1.6:
                st = "yellow_stained_glass" if y in (FL + 3, FL + 12) or abs(near - 10) > 2.2 else "white_stained_glass"
            s(x, y, z, st)

# --- the ambulatory: a roof of quartz slabs from the colonnade to the wall, lanterns hung under it -------------------------------------------------
for x in range(N):
    for z in range(N):
        d = r(x, z)
        if 21.0 <= d < RW:
            s(x, ROOF, z, "smooth_quartz" if d > 21.8 else "gold_block")
            s(x, ROOF + 1, z, "smooth_quartz_slab[type=bottom,waterlogged=false]" if d < 23.5 else "smooth_quartz")
for p in PIL:                                                                    # lanterns between the pillars
    x, z = at(p + 15, 23.6)
    if not in_alcove(x, z, A, 4.5) and abs(da(x, z, 90)) > 9:
        s(x, ROOF - 1, z, "chain[axis=y,waterlogged=false]"); s(x, ROOF - 2, z, "lantern[hanging=true,waterlogged=false]")

# --- the colonnade: twelve pillars at radius 22 ------------------------------------------------------------------------------------------------------
for p in PIL:
    cx, cz = at(p, 22.4)
    for dx in (-1, 0, 1):
        for dz in (-1, 0, 1):
            x, z = cx + dx, cz + dz
            if r(x, z) < 20.6: continue
            core = dx == 0 and dz == 0
            s(x, FL + 1, z, "chiseled_quartz_block")
            for y in range(FL + 2, ROOF - 1):
                if core or abs(dx) + abs(dz) == 1: s(x, y, z, "quartz_pillar[axis=y]")
            if core or abs(dx) + abs(dz) == 1: s(x, ROOF - 1, z, "gold_block")
            s(x, ROOF - 1, z, "gold_block") if not core and abs(dx) + abs(dz) == 2 else None
    s(cx, FL + 7, cz, "glowstone")

# --- the throne bay (north): the plinth, the throne's back with its sun, banners ---------------------------------------------------------------------
px, pz = pedestal(A)
for x in range(N):
    for z in range(N):
        u, v = uv(x, z, A)
        if 20.0 <= u <= 31 and abs(v) <= 4.5 and r(x, z) >= 20.5:
            for y in range(FL + 1, TOPW + 1): s(x, y, z, "air")
            s(x, FL, z, "gold_block" if abs(v) < 0.6 and u < 24 else "smooth_quartz" if abs(v) <= 2.5 else "quartz_bricks")
        if 20.0 <= u <= 31 and 4.5 < abs(v) <= 6.0 and r(x, z) >= 20.5:          # the bay's side walls, panelled
            for y in range(FL + 1, TOPW + 1): s(x, y, z, "quartz_pillar[axis=y]" if y % 4 == 1 else "smooth_quartz")
            s(x, TOPW, z, "gold_block")
for y in range(FL + 1, TOPW + 3):                                                   # the throne's back, rising behind the plinth
    for v in range(-4, 5):
        x, z = C + v, pz - 3
        edge = abs(v) == 4 or y == TOPW + 2
        s(x, y, z, "gold_block" if edge else "quartz_pillar[axis=y]" if abs(v) == 3 else "smooth_quartz")
    s(C, y, pz - 4, "quartz_bricks")
for (dx, dy) in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1), (2, 2), (-2, 2), (2, -2), (-2, -2), (3, 0), (-3, 0), (0, 3), (0, -3)):   # the gold sun on it
    s(C + dx, FL + 10 + dy, pz - 2, "gold_block" if abs(dx) + abs(dy) < 3 else "glowstone")
for v in (-2, 2):                                                                    # the throne's arms, low steps either side of the plinth
    s(C + v, FL + 1, pz - 1, stair("quartz_stairs", "south")); s(C + v, FL + 1, pz - 2, "quartz_block"); s(C + v, FL + 2, pz - 2, "gold_block")
s(px, FL + 1, pz, "chiseled_quartz_block"); s(px, FL + 2, pz, "gold_block")
for v in (-1, 1):                                                                    # the plinth's steps
    s(C + v, FL + 1, pz, stair("quartz_stairs", "east" if v < 0 else "west"))
s(C, FL + 1, pz + 1, stair("quartz_stairs", "north"))
for v in (-5, 5):                                                                    # banners on the bay's walls
    for y in (FL + 9,):
        s(C + v + (1 if v < 0 else -1), y, pz + 1, "yellow_wall_banner[facing=%s]" % ("east" if v < 0 else "west"))

# --- the gate (south) ----------------------------------------------------------------------------------------------------------------------------------
P = dict(wall="smooth_quartz", pier="quartz_pillar[axis=y]", base="quartz_bricks", cap="chiseled_quartz_block", light="glowstone", trim="quartz_stairs", slab="smooth_quartz_slab")
K.gate(s, P, C, FL + 1, C + int(RW), "north", w=7, h=9)
for z in range(C + int(RW) - 3, C + 32):
    for x in range(C - 3, C + 4):
        if r(x, z) >= 20.6: s(x, FL, z, "gold_block" if x == C else "quartz_bricks")

K.joins(E)
check(E, A)
E.save(sys.argv[2])
print("saved", sys.argv[2])
