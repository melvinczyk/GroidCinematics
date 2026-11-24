"""The Copper Monstrosity's memory arena (memory/arena/copper_hall), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Copper Works. The engineers' assembly hall, open to the sky: a long shop floor of weathered copper, a turntable in the middle where
the Monstrosity was put together (iron ring and spokes inlaid, a copper disc), and the Great Cog in the north wall that drove it. On both
flanks a trap lane (More Bosses' own floor plates: mb_copper_booom blows, mb_copper_fall drops away, mb_copper_lava turns to lava; the
engineers and the Monstrosity pass over them) with a safe path of plain plates down the middle. Four smelter towers in the corners with
lit furnace mouths, a gantry across the north with hanging lanterns, ingot stacks and the engineers' benches along the long walls between
copper-lit piers. The way in is a gate in the south, let down. Open sky; invisible barrier outside the floor and a lid (arena_kit.contain).
Run from GroidWorld/: python tools/hand_builds/memory_copper_works.py <blank 100x22x78 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H, arena_kit as K
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
NX, NZ = 100, 78; C = 50; BZ = 34; LID = 21
X0, X1, Z0, Z1 = 5, 94, 4, 72
EX = "exposed_cut_copper"; WE = "weathered_cut_copper"; OX = "oxidized_cut_copper"; CC = "cut_copper"; CB = "copper_block"; IRON = "iron_block"; SB = "stone_bricks"
P = dict(wall=SB, pier=CC, base="polished_andesite", cap="cut_copper", light="glowstone", trim="cut_copper_stairs", slab="cut_copper_slab")
def inner(x, z): return X0 <= x <= X1 and Z0 <= z <= Z1
def noise(x, z, a=0.17, b=0.11): return (math.sin(x * a + z * b + 0.8) + math.sin(x * b * 1.9 - z * a * 1.2 + 1.7) + math.sin((x + z) * 0.07 + 2.2)) / 3
def slab(name, t="bottom"): return "%s[type=%s,waterlogged=false]" % (name, t)
def stair(name, f, half="bottom"): return "%s[facing=%s,half=%s,shape=straight,waterlogged=false]" % (name, f, half)
FURN = "blast_furnace[facing=%s,lit=true]"
LANT = "lantern[hanging=true,waterlogged=false]"; CHAIN = "chain[axis=y,waterlogged=false]"

# --- ground and floor: weathered copper in broad patches, the turntable, the lanes ----------------------------------------------------------
for x in range(NX):
    for z in range(NZ):
        s(x, 0, z, SB); s(x, 1, z, "stone_bricks" if not inner(x, z) else EX)
for x in range(X0, X1 + 1):
    for z in range(Z0, Z1 + 1):
        n = noise(x, z)
        d = math.hypot(x - C, z - BZ)
        st = WE if n > 0.35 else EX
        if min(x - X0, X1 - x, z - Z0, Z1 - z) < 3 and n > 0.05: st = WE                        # the edges weather first
        if d <= 14.2: st = CC
        if 14.2 < d <= 15.2: st = IRON                                                          # the turntable's iron ring
        if d <= 14.2 and (abs(x - C) <= 0 or abs(z - BZ) <= 0 or abs((x - C) - (z - BZ)) <= 0 or abs((x - C) + (z - BZ)) <= 0): st = IRON   # eight spokes
        if d <= 3.2: st = "waxed_cut_copper"                                                    # the hub
        if abs(x - C) <= 3 and z > BZ + 15: st = "polished_andesite"                            # the way in from the gate
        s(x, 1, z, st)
# the trap lanes: plates of More Bosses' floor, a safe path of plain copper down each
for (lx0, lx1, path) in ((13, 27, 20), (73, 87, 80)):
    for x in range(lx0, lx1 + 1):
        for z in range(26, 61):
            if abs(x - path) <= 1: s(x, 1, z, CC); continue
            k = (x * 7 + z * 13) % 11
            plate = "mb_copper_booom" if k < 5 else "mb_copper_fall" if k < 9 else "mb_copper_lava" if k < 10 else CC
            s(x, 1, z, "groidcinematics:" + plate if plate != CC else CC)
    for z in (25, 61):                                                                            # a plate at each end marks the lane
        for x in range(lx0, lx1 + 1): s(x, 1, z, IRON)
        s(path, 2, z, "groidcinematics:mb_copper_pressure_plate")

# --- the walls: brick footing, copper cladding in patches, piers; the north pylon holds the Great Cog; the south one the gate -------------------
def wall_h(x, z):
    if z < Z0: return 8 + max(0, round(12 - abs(x - C) * 1.2))
    if z > Z1: return 14 if abs(x - C) <= 8 else 8
    return 8 + round(1.5 * noise(x * 1.3, z * 1.3, 0.4, 0.3))
for x in range(NX):
    for z in range(NZ):
        if inner(x, z) or not (X0 - 3 <= x <= X1 + 3 and Z0 - 3 <= z <= Z1 + 3): continue
        hh = wall_h(x, z)
        for y in range(2, hh + 1):
            st = SB if y <= 4 else (OX if noise(x, z + y * 0.6, 0.22, 0.18) > 0.25 else WE)
            if y == 5: st = "waxed_weathered_cut_copper"
            s(x, y, z, st)
        s(x, hh + 1, z, slab("stone_brick_slab"))
for z in (14, 24, 34, 44, 54, 64): K.pier(s, P, X0, 2, z, "east", 6); K.pier(s, P, X1, 2, z, "west", 6)

# --- the Great Cog on the north wall: a ring with eight spokes and a toothed rim, flush on the wall's face -------------------------------------
CY = 12; CR = 6.5
for x in range(C - 9, C + 10):
    for y in range(CY - 9, CY + 10):
        d = math.hypot(x - C, y - CY)
        a = math.degrees(math.atan2(y - CY, x - C)) % 360
        tooth = (round(a / 15) % 2 == 0) and abs(((a + 7.5) % 15) - 7.5) <= 5.5
        spoke = (d <= CR - 1) and min(abs(((a - k * 45) + 180) % 360 - 180) for k in range(8)) <= 100.0 / max(d, 1) / 3
        if d <= 1.8: st = CB
        elif d <= CR and (d >= CR - 1.2 or spoke): st = "waxed_weathered_cut_copper" if d < CR - 0.5 else OX
        elif d <= CR + 1.6 and tooth: st = OX
        else: continue
        for z in (Z0, Z0 + 1): s(x, y, z, st)
s(C, CY, Z0 + 1, "glowstone") if False else None
for sg in (-1, 1):
    for y in (CY - 3, CY + 3): s(C + sg * 10, y, Z0, "lantern[hanging=false,waterlogged=false]") if False else None

# --- smelter towers in the four corners with lit furnace mouths -------------------------------------------------------------------------------
for (sx, sz, f) in ((13, 13, "south"), (87, 13, "south"), (13, 63, "north"), (87, 63, "north")):
    for dx in range(-4, 5):
        for dz in range(-4, 5):
            for y in range(2, 5): s(sx + dx, y, sz + dz, SB)
            s(sx + dx, 5, sz + dz, slab("stone_brick_slab"))
    for y in range(5, 19):
        for dx in range(-3, 4):
            for dz in range(-3, 4):
                if math.hypot(dx, dz) <= 2.6: s(sx + dx, y, sz + dz, "waxed_weathered_copper" if y in (9, 14) else CB if y < 13 else WE)
    s(sx, 19, sz, "lightning_rod[facing=up,powered=false,waterlogged=false]")
    fz = sz + (4 if f == "south" else -4)
    for dx in (-2, 0, 2): s(sx + dx, 3, fz, FURN % f); s(sx + dx, 4, fz, "polished_andesite")
    for dx in (-3, 3): s(sx + dx, 3, fz, "lantern[hanging=false,waterlogged=false]") if False else None

# --- the gantry across the north: iron legs, a beam, hanging lanterns --------------------------------------------------------------------------
for gx in (24, 76):
    for y in range(2, 15):
        for dx in (0, 1):
            for dz in (0, 1): s(gx + dx, y, 8 + dz, IRON)
for x in range(24, 78):
    for z in (8, 9): s(x, 15, z, IRON)
for x in range(30, 72, 10):
    for y in (14, 13, 12): s(x, y, 8, CHAIN)
    s(x, 11, 8, LANT)
for x in range(30, 72, 10):
    for dz in (0, 1): s(x, 16, 8 + dz, "copper_block")

# --- ingot stacks and benches along the long walls ----------------------------------------------------------------------------------------------
for z in (19, 29, 39, 49, 59):
    h = 1 + (z // 10) % 3
    for (x0) in (7, 91):
        for dx in (0, 1):
            for dz in (0, 1):
                for y in range(2, 2 + h): s(x0 + dx, y, z + dz, CB)
for (z, blk) in ((20, "anvil[facing=east]"), (30, "grindstone[face=floor,facing=east]"), (40, "smithing_table"), (50, "anvil[facing=east]"), (60, "blast_furnace[facing=east,lit=false]")):
    s(7, 2, z + 3, blk if "facing=east" in blk or "face=" in blk or blk == "smithing_table" else blk) if False else None
for z in (22, 32, 42, 52, 62):
    s(7, 2, z, "anvil[facing=east]" if z % 20 else "smithing_table")
    s(92, 2, z, "anvil[facing=west]" if z % 20 else "grindstone[face=floor,facing=west]")
for x in range(14, 90, 12):                                                                        # lamp posts: fence and a lantern
    for z in (6, 70):
        s(x, 2, z, "polished_andesite"); s(x, 3, z, "polished_andesite")
        s(x, 4, z, "lantern[hanging=false,waterlogged=false]")

# --- the gate (south) ----------------------------------------------------------------------------------------------------------------------------
K.gate(s, P, C, 2, Z1 + 1, "north", w=7, h=9)
for z in range(Z1 + 1, Z1 + 6):
    for x in range(C - 3, C + 4):
        s(x, 1, z, "polished_andesite")
        if z >= Z1 + 4:
            for y in range(2, 11): s(x, y, z, "air")
K.portcullis(s, C, 2, Z1 + 1, "north", w=7, h=9)

K.joins(E)
K.contain(E, inner, LID)
E.save(sys.argv[2])
print("saved", sys.argv[2])
