"""Null's memory arena (structures/memory/arena/legend_null.nbt), built by hand: the Server Room (owner's pick, 2026-11-24).
Story: a cold black server hall, shut and humming. A raised floor of grey panels on a grid, a square room 49 across under a low ceiling of
light strips, walls of black panelling hung with dead screens (black glass in iron frames, a few still lit cyan) and panels where the world
has lost its texture (magenta and black checks). Rows of racks fill the four corners, their indicator lamps lit or dead, cables hanging in
loops of chain, trays of bars along the walls. In the south-west (his angle, 126 degrees) the core bay: his statue on an obsidian plinth before
a whole wall of missing texture, a rack either side. The way in is a blast door in the south, hazard-striped.
The ring inside radius 20 stays flat and open (legend_ring.py): his Domain blacks out and deletes the floor.
Run from GroidWorld/: python tools/hand_builds/memory_legend_null.py <any .nbt> <out.nbt>"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from legend_ring import *
import arena_kit as K

A = ANGLE["null"]
E = blank(sys.argv[1]); s = E.s; g = E.g
LO, HI = C - 24, C + 24                      # the room's inner floor: 7..55
WT = 3                                       # wall thickness
CEIL = FL + 19                               # the ceiling slab (well over the ring's 16)


def inner(x, z): return LO <= x <= HI and LO <= z <= HI
def free(x, z, pad=1.0):
    """Floor that may take a set piece: outside the ring, out of the alcove and the door's way."""
    return r(x, z) >= 21.0 + pad and not in_alcove(x, z, A, 4.5) and not (abs(x - C) <= 4 and z > C + 14)


# --- the floor: grey panels on a grid, the ring's edge drawn in black ----------------------------------------------------------------------
for x in range(LO - WT, HI + WT + 1):
    for z in range(LO - WT, HI + WT + 1):
        s(x, FL - 1, z, "gray_concrete")
        if not inner(x, z): continue
        seam = (x - C) % 4 == 0 or (z - C) % 4 == 0
        st = "light_gray_concrete" if seam else "gray_concrete"
        d = r(x, z)
        if 20.0 <= d < 21.0: st = "black_concrete"
        if d < 2.5: st = "polished_deepslate"
        s(x, FL, z, st)
# vent tiles: a few panels of the raised floor are grilles
for (x, z) in ((C - 22, C - 22), (C + 22, C - 21), (C - 21, C + 22), (C + 21, C + 21), (C - 23, C + 6), (C + 23, C - 6), (C + 6, C - 23)):
    if inner(x, z): s(x, FL, z, "iron_trapdoor[facing=north,half=top,open=false,powered=false,waterlogged=false]")

# --- walls: black panelling in bays between grey pilasters, a skirting and a cornice ---------------------------------------------------------
def wall_cell(x, y, z):
    along = x if z < LO or z > HI else z
    rel = y - FL
    if rel == 1: return "polished_blackstone"                                   # skirting
    if rel == CEIL - FL - 1: return "gray_concrete"                             # cornice
    if (along - C) % 8 == 4: return "gray_concrete" if rel % 6 else "light_gray_concrete"   # pilasters
    return "black_concrete"
for x in range(LO - WT, HI + WT + 1):
    for z in range(LO - WT, HI + WT + 1):
        if inner(x, z): continue
        for y in range(FL, CEIL + 1): s(x, y, z, wall_cell(x, y, z))

# --- the ceiling: dark slab with light strips over the ring and the aisles -------------------------------------------------------------------
for x in range(LO - WT, HI + WT + 1):
    for z in range(LO - WT, HI + WT + 1):
        st = "gray_concrete"
        if inner(x, z) and ((x - C) % 8 == 0 and (z - C) % 4 != 2): st = "sea_lantern"
        s(x, CEIL, z, st)
        s(x, CEIL + 1, z, "black_concrete")

# --- the screens and the lost-texture panels on the walls --------------------------------------------------------------------------------------
def panel(face, along, y0, w, hgt, kind):
    """A panel on the inside face of a wall: face is the wall (north/south/east/west); along = its first cell along the wall."""
    for i in range(w):
        for j in range(hgt):
            a = along + i; y = y0 + j
            if face == "north": x, z = a, LO - 1
            elif face == "south": x, z = a, HI + 1
            elif face == "west": x, z = LO - 1, a
            else: x, z = HI + 1, a
            edge = i in (0, w - 1) or j in (0, hgt - 1)
            if kind == "screen": st = "iron_block" if edge else "black_stained_glass"
            elif kind == "lit": st = "iron_block" if edge else ("cyan_stained_glass" if (i + j) % 5 else "light_blue_stained_glass")
            else: st = "magenta_concrete" if ((i // 2) + (j // 2)) % 2 == 0 else "black_concrete"
            s(x, y, z, st)
            if kind == "lit" and not edge:                                       # lit from behind
                if face == "north": s(x, y, z - 1, "sea_lantern")
                elif face == "south": s(x, y, z + 1, "sea_lantern")
                elif face == "west": s(x - 1, y, z, "sea_lantern")
                else: s(x + 1, y, z, "sea_lantern")
for (face, along, kind) in (("north", C - 19, "screen"), ("north", C - 11, "missing"), ("north", C - 3, "lit"), ("north", C + 5, "screen"), ("north", C + 13, "screen"),
                           ("east", C - 19, "screen"), ("east", C - 11, "lit"), ("east", C - 3, "screen"), ("east", C + 5, "missing"), ("east", C + 13, "screen"),
                           ("west", C - 19, "lit"), ("west", C - 11, "screen"), ("west", C - 3, "missing"), ("west", C + 5, "screen"),
                           ("south", C + 9, "screen"), ("south", C + 15, "lit")):
    panel(face, along, FL + 5, 7, 5, kind)
# cable trays: iron bars along the walls under the cornice
for a in range(LO, HI + 1):
    for (x, z) in ((a, LO), (a, HI), (LO, a), (HI, a)):
        if free(x, z, 0) or r(x, z) >= 21: s(x, CEIL - 3, z, "iron_bars")

# --- racks in the four corners: rows of cabinets, lamps lit or dead, cables hanging between them ------------------------------------------------
def rack(x, z, face, hgt=5, seed=0):
    fx, fz = {"north": (0, -1), "south": (0, 1), "east": (1, 0), "west": (-1, 0)}[face]
    for y in range(FL + 1, FL + 1 + hgt):
        rel = y - FL
        s(x - fx, y, z - fz, "black_concrete")                                # the cabinet's back
        k = h(x * 131 + z * 71 + y * 7 + seed)
        if rel == hgt: st = "smooth_stone_slab[type=bottom,waterlogged=false]"
        elif rel == 1: st = "polished_blackstone"
        elif k < .14: st = "redstone_lamp[lit=true]"
        elif k < .22: st = "redstone_lamp[lit=false]"
        else: st = "observer[facing=%s,powered=false]" % face
        s(x, y, z, st)
    s(x - fx, FL + 1 + hgt - 1, z - fz, "black_concrete")
rows = []
for sx_, sz_ in ((-1, -1), (1, -1), (-1, 1), (1, 1)):
    for k in range(3):                                                         # three rows a corner, running along x, facing the room's middle line
        z = C + sz_ * (17 + 3 * k)
        for i in range(12):
            x = C + sx_ * (11 + i)
            if not inner(x, z) or not inner(x, z - sz_): continue
            if free(x, z) and free(x, z - sz_):
                rack(x, z, "north" if sz_ > 0 else "south", 5 if i % 4 else 6, k)
                rows.append((x, z))
for (x, z) in rows[::3]:                                                       # cables: chain loops from the ceiling over the racks
    if h(x * 17 + z) < .5:
        for y in range(FL + 8, CEIL): s(x, y, z, "chain[axis=y,waterlogged=false]")

# --- the core bay (126 degrees): his plinth before a wall of lost texture, a rack each side -------------------------------------------------------
px, pz = pedestal(A)
for x in range(LO, HI + 1):
    for z in range(LO, HI + 1):
        u, v = uv(x, z, A)
        if in_alcove(x, z, A, 4.5):
            for y in range(FL + 1, CEIL): s(x, y, z, "air")
            s(x, FL, z, "polished_deepslate" if abs(v) <= 2.5 else "black_concrete")
        if 29.0 <= u <= 31.0 and abs(v) <= 5.5:                                # the back wall: a checker of missing texture
            for y in range(FL + 1, CEIL):
                st = "magenta_concrete" if ((int(round(v)) // 2) + ((y - FL) // 2)) % 2 == 0 else "black_concrete"
                if y == FL + 1: st = "polished_blackstone"
                if inner(x, z): s(x, y, z, st)
s(px, FL + 1, pz, "obsidian")
for dv in (-4, 4):
    a = math.radians(A); ca, sa = math.cos(a), math.sin(a)
    for du in (23, 24, 25, 26):
        x, z = round(C + du * ca - dv * sa), round(C + du * sa + dv * ca)
        sg = 1 if dv > 0 else -1
        rack(x, z, card(round(sg * sa * 10), round(-sg * ca * 10)), 7, du)          # facing across the bay, toward its middle

# --- the blast door (south) ---------------------------------------------------------------------------------------------------------------------
for z in range(HI + 1, HI + WT + 1):
    for x in range(C - 3, C + 4):
        for y in range(FL + 1, FL + 7): s(x, y, z, "air")
        s(x, FL, z, "gray_concrete")
for z in range(HI - 1, HI + WT + 1):
    for x in (C - 4, C + 4):
        for y in range(FL + 1, FL + 8): s(x, y, z, "yellow_concrete" if (y + z) % 2 else "black_concrete")
    for x in range(C - 4, C + 5): s(x, FL + 7, z, "yellow_concrete" if (x + z) % 2 else "black_concrete")
for x in range(C - 3, C + 4): s(x, FL + 6, HI + WT, "iron_block")              # the door, rolled up into its head
for z in range(HI + WT + 1, HI + WT + 4):
    for x in range(C - 3, C + 4): s(x, FL, z, "gray_concrete")

K.joins(E)
check(E, A)
E.save(sys.argv[2])
print("saved", sys.argv[2])
