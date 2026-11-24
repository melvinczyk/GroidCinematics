"""The Draugr Overlord's memory arena (memory/arena/draugr_crypt), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
In the Draugr mod's own language (owner, 2026-11-24: its blocks, and the Overlord is a frozen draugr): the mod's barrows are stone bricks
over cobble and andesite, cracked and mossy in patches, cyan terracotta knotwork, oak, ochre froglight for light, stone-button rubble, and
its own blocks: standing stones, deathbell, hanging moss.
Story: the Frozen Sanctum. The innermost vault of a barrow, where the Overlord was laid. A long hall of stone bricks between andesite
pilasters, knotwork only in the panels between them, under a stepped vault on ribs. The cold came in from the north: the glacier pushed
through the end wall and now half buries the dais, the Overlord's sarcophagus open on it, its lid shoved off onto the steps. Snow drifts
from the breach down the hall; deathbell grows where it lies; icicles hang from every rib; two of the dead who stood guard are frozen
into the ice. Down both walls the burial shelves, two storeys of them, bones and urns, hanging moss from their lintels. The warrior's
standing stone on its plinth before the dais. One pilaster fell and lies across the east aisle with its rubble. Ochre light in iron
braziers. The way in is the gate in the south, let down. Closed above (the vault); invisible barrier outside the floor and a lid.
Run from GroidWorld/: python tools/hand_builds/memory_frozen_sanctum.py <blank 51x32x75 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H, arena_kit as K
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
NX, NZ = 51, 75; CX = 25; LID = 30
X0, X1, Z0, Z1 = 9, 41, 6, 66
SB = "stone_bricks"; CR = "cracked_stone_bricks"; MS = "mossy_stone_bricks"; AN = "polished_andesite"; CO = "cobblestone"; CY = "cyan_terracotta"
PI = "packed_ice"; IC = "ice"; SN = "snow_block"
P = dict(wall=SB, pier=AN, base=CO, cap="chiseled_stone_bricks", light="ochre_froglight", trim="stone_brick_stairs", slab="stone_brick_slab")
TIP = "cataclysm:pointed_icicle[thickness=tip,vertical_direction=down,waterlogged=false]"
FRUST = "cataclysm:pointed_icicle[thickness=frustum,vertical_direction=down,waterlogged=false]"
def inner(x, z): return X0 <= x <= X1 and Z0 <= z <= Z1
def is_air(x, y, z): return (x, y, z) not in R.b or g(x, y, z) == "air"
def floor_top(x, z):
    y = 1
    while not is_air(x, y + 1, z): y += 1
    return y + 1
def put(x, z, st): s(x, floor_top(x, z), z, st)
def vault(x): return 14 + int(5 * math.cos((x - CX) / 17 * math.pi / 2))   # the vault's crown, 19 over the middle, 14 at the walls
PZ = list(range(Z0 + 4, Z1 - 1, 7))                                          # pilasters and ribs every seven

# --- floor: polished andesite in a stone-brick border, the Overlord's seal at the middle in cyan knotwork --------------------------
for x in range(X0 - 3, X1 + 4):
    for z in range(Z0 - 3, Z1 + 4):
        s(x, 0, z, "stone"); s(x, 1, z, AN)
        if x in (X0, X1) or z in (Z0, Z1): s(x, 1, z, SB)
SEAL = ["...cc...", ".cSSSSc.", ".S.cc.S.", "cSc..cSc", "cSc..cSc", ".S.cc.S.", ".cSSSSc.", "...cc..."]   # drawn by hand
for dz, row in enumerate(SEAL):
    for dx, c in enumerate(row):
        if c == "c": s(CX - 4 + dx, 1, 32 + dz, CY)
        elif c == "S": s(CX - 4 + dx, 1, 32 + dz, SB)
for z in range(Z0 + 10, Z1):                                                   # the processional, three wide, worn stone bricks
    for x in (CX - 1, CX, CX + 1):
        if g(x, 1, z) == "polished_andesite": s(x, 1, z, SB if (z // 5) % 3 else CR)

# --- walls: cobble footing, stone bricks, broad patches of cracked and mossy (one per bay, never speckled) ---------------------------
for x in range(X0 - 3, X1 + 4):
    for z in range(Z0 - 3, Z1 + 4):
        if inner(x, z): continue
        bay = ((z - Z0) // 7) if X0 <= x <= X1 or x < X0 or x > X1 else 0
        body = (SB, SB, CR, SB, MS, SB, CR, SB, MS, SB)[bay % 10] if x < X0 or x > X1 else SB
        top = vault(min(max(x, X0), X1)) + 2
        for y in range(1, top + 1): s(x, y, z, CO if y <= 2 else body)
# the vault: air under it, its underside stepped with stairs, a rib of chiseled bricks over every pilaster
for x in range(X0, X1 + 1):
    t = vault(x)
    for z in range(Z0, Z1 + 1):
        for y in range(2, t + 1): s(x, y, z, "air")
        s(x, t + 1, z, SB); s(x, t + 2, z, SB)
for x in range(X0, X1 + 1):                                                    # each step of the vault softened: an upside-down stair on its lip
    t = vault(x)
    for (nx, f) in ((x - 1, "west"), (x + 1, "east")):
        if X0 <= nx <= X1 and vault(nx) < t:
            for z in range(Z0, Z1 + 1):
                if is_air(x, t, z): s(x, t, z, "stone_brick_stairs[facing=%s,half=top,shape=straight,waterlogged=false]" % f)
for z in PZ:                                                                    # ribs across the vault
    for x in range(X0, X1 + 1): s(x, vault(x), z, "chiseled_stone_bricks") if is_air(x, vault(x), z) or "stairs" in g(x, vault(x), z) else None
    for x in (X0, X1):                                                          # the pilasters under them
        for y in range(2, vault(x)): s(x, y, z, AN)
        s(x, 2, z, "chiseled_stone_bricks")
# knotwork: a cyan panel in each bay, between two pilasters, at eye height (never a band round the hall)
for i in range(len(PZ) - 1):
    za, zb = PZ[i], PZ[i + 1]
    if i % 2: continue
    for xw in (X0 - 1, X1 + 1):
        for z in range(za + 2, zb - 1):
            for y in (6, 7): s(xw, y, z, CY)                                         # the panel, one colour; its border is the bricks round it
            s(xw, 5, z, SB); s(xw, 8, z, SB)

# --- the burial shelves: two storeys in alternate bays, bones and urns, hanging moss from the lintels -------------------------------
for i in range(len(PZ) - 1):
    if i % 2 == 0 or i == len(PZ) - 2: continue
    za, zb = PZ[i], PZ[i + 1]
    for (xw, d) in ((X0, -1), (X1, 1)):
        for z in range(za + 2, zb - 1):
            for (y0, y1) in ((2, 4), (6, 8)):
                for y in range(y0, y1): s(xw + d, y, z, "air")
                s(xw + d, y1, z, "stone_brick_slab[type=top,waterlogged=false]")
            s(xw + d, 2, z, "bone_block[axis=z]") if z % 3 == 0 else None
            s(xw + d, 6, z, "skeleton_skull[rotation=%d]" % (4 if d < 0 else 12)) if z % 2 else s(xw + d, 6, z, "decorated_pot[cracked=false,facing=north,waterlogged=false]")
        for z in (za + 2, zb - 2):                                               # moss hanging from the upper lintel
            s(xw + d, 7, z, "groidcinematics:mb_hanging_moss_plant"); s(xw + d, 6, z, "groidcinematics:mb_hanging_moss")

# --- the glacier through the north wall, the dais half buried, the open sarcophagus -------------------------------------------
K.dais(s, P, CX - 8, Z0 + 1, CX + 8, Z0 + 9, 2, steps=2, top=AN)
for x in range(CX - 1, CX + 2):                                                  # the sarcophagus, open
    for z in range(Z0 + 3, Z0 + 7):
        s(x, 4, z, SB)
        if x != CX or z in (Z0 + 3, Z0 + 6): s(x, 5, z, CR if (x + z) % 3 == 0 else SB)
    s(CX, 5, Z0 + 4, "air"); s(CX, 5, Z0 + 5, "air")
s(CX, 4, Z0 + 4, "air"); s(CX, 4, Z0 + 5, "air")                                 # its hollow, where he lay
for x in range(CX - 1, CX + 2): s(x, 4, Z0 + 8, "stone_brick_slab[type=bottom,waterlogged=false]")   # the lid, shoved onto the steps
s(CX + 2, 3, Z0 + 9, "stone_brick_slab[type=bottom,waterlogged=false]")
ICE = {}                                                                          # the glacier's face, top height per (x, z), drawn by hand
for x in range(X0, X1 + 1):
    for z in range(Z0, Z0 + 6):
        d = (z - Z0)
        base = (14, 12, 9, 6, 3, 1)[d]
        wob = (2, 0, 1, 3, 1, 0, 2, 1, 0, 1, 3, 2, 0, 1, 0, 2, 1, 1, 0, 3, 1, 0, 2, 0, 1, 2, 0, 1, 3, 0, 1, 2, 1)[x - X0]
        h = base + wob - (3 if CX - 3 <= x <= CX + 3 and d >= 2 else 0)            # it parts round the sarcophagus
        if h > 0: ICE[(x, z)] = h
for (x, z), h in ICE.items():
    for y in range(2, 2 + h):
        if is_air(x, y, z) or g(x, y, z) in ("polished_andesite", "stone_brick_stairs", "cobblestone"):
            s(x, y, z, "blue_ice" if CX - 13 <= x <= CX - 11 else PI)              # one vein of old blue ice, the rest packed
for x in range(X0 - 3, X1 + 4):                                                  # the breach in the end wall behind it: ice right through
    for z in range(Z0 - 3, Z0):
        for y in range(2, 13 - abs(x - CX) // 3): s(x, y, z, "blue_ice" if CX - 13 <= x <= CX - 11 else PI)
for (x, z) in ((CX - 9, Z0 + 4), (CX + 10, Z0 + 3)):                              # the guards who stood here, frozen into it
    for y in range(2, 6):
        for (dx, dz) in ((0, 0), (1, 0), (0, 1), (1, 1)): s(x + dx, y, z + dz, IC)
    s(x, 5, z, "skeleton_skull[rotation=8]"); s(x, 3, z, "iron_bars[east=false,north=false,south=false,west=false,waterlogged=false]")
    s(x, 4, z, "iron_bars[east=false,north=false,south=false,west=false,waterlogged=false]"); s(x, 2, z, "iron_bars[east=false,north=false,south=false,west=false,waterlogged=false]")

# --- snow drifting from the breach down the hall (each drift's layers by hand), deathbell where it lies ------------------------------
DRIFTS = [(X0 + 1, 16, [8, 6, 5, 3, 2]), (X0 + 1, 23, [4, 3, 1]), (X1 - 1, 15, [7, 5, 4, 2]), (X1 - 1, 24, [3, 2]), (CX - 6, 17, [3, 2, 1]),
          (CX + 7, 18, [4, 2, 1]), (X0 + 1, 37, [2, 1]), (X1 - 1, 44, [3, 1])]
for (x0, z0, layers) in DRIFTS:
    for i, n in enumerate(layers):
        for dx in (-1, 0, 1):
            m = n - abs(dx) * 2
            x = x0 + (dx if x0 not in (X0 + 1, X1 - 1) else (abs(dx) if x0 == X0 + 1 else -abs(dx)))
            if m > 0 and is_air(x, 2, z0 + i) and inner(x, z0 + i): s(x, 2, z0 + i, SN if m >= 8 else "snow[layers=%d]" % m)
for (x, z) in ((X0 + 2, 18), (X0 + 3, 19), (X1 - 2, 16), (CX - 6, 19), (X0 + 2, 25)):
    if is_air(x, 2, z): s(x, 2, z, "groidcinematics:mb_deathbell")

# --- icicles under every rib and the vault's lip, two lengths, not on every cell ----------------------------------------------------
for x in range(X0, X1 + 1):
    for z in range(Z0, Z1 + 1):
        t = vault(x)
        for y in range(t, 3, -1):
            if not is_air(x, y, z) and is_air(x, y - 1, z) and is_air(x, y - 2, z) and (x * 5 + z * 3) % 7 in (0, 3) and (z in PZ or (x * z) % 11 == 0):
                if (x + z) % 3 == 0 and is_air(x, y - 3, z): s(x, y - 1, z, FRUST); s(x, y - 2, z, TIP)
                else: s(x, y - 1, z, TIP)
                break
            if not is_air(x, y, z): break

# --- the warrior's standing stone before the dais -----------------------------------------------------------------------------
for x in range(CX - 1, CX + 2):
    for z in range(Z0 + 12, Z0 + 15): s(x, 2, z, "chiseled_stone_bricks" if (x, z) == (CX, Z0 + 13) else "stone_brick_slab[type=top,waterlogged=false]")
s(CX, 3, Z0 + 13, "groidcinematics:mb_warrior_standing_stone[half=lower]"); s(CX, 4, Z0 + 13, "groidcinematics:mb_warrior_standing_stone[half=upper]")

# --- the pilaster that fell (east wall, the bay at z 46) and its rubble ------------------------------------------------------------
zf = PZ[5]
for y in range(6, vault(X1)): s(X1, y, zf, "air")
s(X1, 6, zf, CR); s(X1, 5, zf, AN)
for x in range(X1 - 8, X1): s(x, 2, zf + (1 if x < X1 - 4 else 0), "stone_brick_wall[east=low,north=none,south=none,up=false,west=low,waterlogged=false]")
RUB = [(X1 - 1, zf - 1), (X1 - 2, zf - 2), (X1 - 1, zf + 2), (X1 - 3, zf + 3), (X1 - 5, zf - 1), (X1 - 9, zf + 2), (X1 - 6, zf + 3)]
for (x, z) in RUB:
    if is_air(x, 2, z): s(x, 2, z, "stone_button[face=floor,facing=%s,powered=false]" % ("north", "east", "south", "west")[(x + z) % 4])
for (x, z, n) in ((X1 - 1, zf + 1, 2), (X1 - 2, zf + 1, 1), (X1 - 1, zf - 2, 1)):
    for y in range(2, 2 + n): s(x, y, z, CO)

# --- braziers (iron cages, ochre light) down the processional, and the gate ------------------------------------------------------
for z in (24, 44, 58):
    for x in (CX - 5, CX + 5):
        s(x, 2, z, "chiseled_stone_bricks"); s(x, 3, z, "ochre_froglight")
        for (dx, dz) in ((1, 0), (-1, 0), (0, 1), (0, -1)): s(x + dx, 3, z + dz, "iron_bars[east=false,north=false,south=false,west=false,waterlogged=false]")
        s(x, 4, z, "stone_brick_slab[type=bottom,waterlogged=false]")
K.gate(s, P, CX, 2, Z1 + 1, "north", w=5, h=7)
for z in range(Z1 + 1, NZ):
    for x in range(CX - 2, CX + 3): s(x, 1, z, SB)
K.portcullis(s, CX, 2, Z1 + 1, "north", w=5, h=7)
K.joins(E)
K.contain(E, inner, LID)

E.save(sys.argv[2])
print("saved", sys.argv[2])
