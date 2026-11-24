"""The Sand Maw's memory arena (memory/arena/sand_hypostyle), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Buried Hypostyle. A king's columned hall the dunes have been taking back. Inside the walls, a terrace of smooth sandstone
eight up, and in the middle of it a round funnel of sand six deep that the Maw swims in (it burrows through sand and sandstone; the
funnel steps down ring by ring so the player can walk into it). Two rows of five great columns with papyrus capitals, some snapped and one
fallen, the surviving ones joined by an architrave with lanterns hung from it. Piers with lights stand in the long walls between them.
Sand has poured in through a breach in each long wall. In the north, up three steps, the king's sanctuary: a gold-lidded sarcophagus
between two colossal seated pharaohs. The way in is the pylon gate in the south, let down. Open sky; dunes outside; invisible barrier
outside the floor and a lid (arena_kit.contain).
Run from GroidWorld/: python tools/hand_builds/memory_buried_hypostyle.py <blank 61x34x61 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H, arena_kit as K
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
N = 61; C = 30; LID = 29
X0, X1, Z0, Z1 = 10, 50, 6, 54                 # the hall's inner faces
T = 8                                          # the terrace's top block
PX, PZ, PR = 30, 28, 11.2                      # the funnel
SS = "smooth_sandstone"; CS = "cut_sandstone"; SA = "sandstone"; CH = "chiseled_sandstone"; RS = "red_sandstone"
P = dict(wall=SS, pier=CS, base=RS, cap=CH, light="glowstone", trim="sandstone_stairs", slab="smooth_sandstone_slab")
def inner(x, z): return X0 <= x <= X1 and Z0 <= z <= Z1
def noise(x, z, a=0.23, b=0.15): return (math.sin(x * a + z * b + 0.9) + math.sin(x * b * 1.7 - z * a * 1.2 + 2.1) + math.sin((x - z) * 0.11 + 0.3)) / 3
def stair(name, f, half="bottom"): return "%s[facing=%s,half=%s,shape=straight,waterlogged=false]" % (name, f, half)
def slab(name, t="bottom"): return "%s[type=%s,waterlogged=false]" % (name, t)
def log(name, axis): return "%s[axis=%s]" % (name, axis)
CHAIN = "chain[axis=y,waterlogged=false]"; LANT = "lantern[hanging=true,waterlogged=false]"
BREACH_E = (22, 26); BREACH_W = (38, 42)       # z ranges where sand poured through the east and west walls

def wall_h(x, z):
    """The wall's height at a wall cell: tall on the long sides, ragged between the piers; the ends set apart."""
    if z < Z0: return 22
    if z > Z1: return 15
    return max(14, 20 + round(4 * noise(x * 1.4, z * 1.4, 0.4, 0.3)) - 2 * ((z // 4) % 2))

# --- ground: dunes round the walls, the terrace inside -------------------------------------------------------------------------------
for x in range(N):
    for z in range(N):
        if inner(x, z): continue
        dx = max(X0 - 4 - x, x - (X1 + 4), 0); dz = max(Z0 - 4 - z, z - (Z1 + 4), 0)
        dist = math.hypot(dx, dz)
        sy = 2 + max(0, round(9 * max(0.0, 1 - dist / 7.0) + 2.5 * noise(x, z, 0.18, 0.12)))
        s(x, 0, z, SA)
        for y in range(1, sy + 1): s(x, y, z, "sand")
for x in range(X0, X1 + 1):
    for z in range(Z0, Z1 + 1):
        for y in range(1, T): s(x, y, z, SA)
        s(x, T, z, SS)
# floor: a path of cut sandstone from the gate to the funnel and from the funnel to the steps; a red ring round the funnel's lip
for z in range(Z0, Z1 + 1):
    for x in range(C - 2, C + 3):
        if math.hypot(x - PX, z - PZ) > PR + 1.6: s(x, T, z, CS)
for x in range(X0, X1 + 1):
    for z in range(Z0, Z1 + 1):
        d = math.hypot(x - PX, z - PZ)
        if PR + 0.2 <= d <= PR + 1.5: s(x, T, z, RS)
        if x in (X0, X1) or (z == Z1): s(x, T, z, CS)
# the funnel: sand ring by ring, six steps down, sand below to the floor
for x in range(X0, X1 + 1):
    for z in range(Z0, Z1 + 1):
        d = math.hypot(x - PX, z - PZ)
        if d > PR: continue
        lvl = 2 + round(max(0.0, d - 4.6) / (PR - 4.6) * 5)     # a flat floor 9 across for the Maw to turn in, then ring by ring up
        for y in range(1, lvl + 1): s(x, y, z, "sand")
        for y in range(lvl + 1, T + 1): s(x, y, z, "air")

# --- the walls: footing, frieze and band; the breaches ------------------------------------------------------------------------------
for x in range(N):
    for z in range(N):
        if inner(x, z) or not (X0 - 4 <= x <= X1 + 4 and Z0 - 4 <= z <= Z1 + 4): continue
        hh = wall_h(x, z)
        for y in range(T + 1, hh + 1):
            st = SA if y <= T + 2 else (CS if y in (T + 3, T + 4) and (x + z) % 2 == 0 else SS)
            if y == 13: st = RS if (x + z) % 3 else CH                       # a red band with chiselled glyphs
            s(x, y, z, st)
        s(x, hh + 1, z, slab(SS))
for (zr, xs) in ((BREACH_E, range(X1 + 1, X1 + 5)), (BREACH_W, range(X0 - 4, X0))):
    for x in xs:
        for z in range(zr[0], zr[1] + 1):
            for y in range(T + 1, 24): s(x, y, z, "air")
# sand poured through each breach: a ramp from the dune down onto the terrace
for z in range(BREACH_E[0] - 1, BREACH_E[1] + 2):
    w = abs(z - 24)
    for x in range(X1 - 7 + w, X1 + 5):
        top = min(13, T + 1 + (x - (X1 - 7 + w)))
        for y in range(T + 1, top + 1): s(x, y, z, "sand")
for z in range(BREACH_W[0] - 1, BREACH_W[1] + 2):
    w = abs(z - 40)
    for x in range(X0 - 4, X0 + 8 - w):
        top = min(13, T + 1 + ((X0 + 7 - w) - x))
        for y in range(T + 1, top + 1): s(x, y, z, "sand")

# --- piers in the long walls between the columns --------------------------------------------------------------------------------------
for z in (12, 20, 28, 36, 44):
    K.pier(s, P, X0, T + 1, z, "east", 9); K.pier(s, P, X1, T + 1, z, "west", 9)

# --- the colonnade: two rows of five columns, some snapped, one fallen, an architrave over the whole ones -----------------------------
COLS = [(x, z) for x in (16, 44) for z in (12, 20, 28, 36, 44)]
HP = {c: 19 for c in COLS}
HP[(16, 28)] = 12; HP[(44, 20)] = 9; HP[(44, 44)] = 15; HP[(16, 44)] = 13
def column(cx, cz, top):
    for dx in (-1, 0, 1):
        for dz in (-1, 0, 1):
            x, z = cx + dx, cz + dz
            s(x, T + 1, z, CS)                                               # plinth
            if (dx, dz) in ((-1, -1), (1, -1), (-1, 1), (1, 1)): continue
    for y in range(T + 2, min(top, 17) + 1):
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1):
                if abs(dx) + abs(dz) == 2:
                    s(cx + dx, y, cz + dz, "sandstone_stairs[facing=%s,half=bottom,shape=straight,waterlogged=false]" % ("west" if dx > 0 else "east") if False else CS)
                else: s(cx + dx, y, cz + dz, CS if y not in (T + 4, 15) else CH)
    if top >= 18:                                                            # the papyrus capital: a 3x3 chiselled bud under a 5x5 abacus
        for dx in range(-1, 2):
            for dz in range(-1, 2): s(cx + dx, 18, cz + dz, CH)
        for dx in range(-2, 3):
            for dz in range(-2, 3): s(cx + dx, 19, cz + dz, CS if max(abs(dx), abs(dz)) < 2 or (dx + dz) % 2 else slab(SS))
    else:
        s(cx, top + 1, cz, slab(CS))                                        # a snapped shaft: ragged top
        if top > 10: s(cx + 1, top, cz, slab(CS, "top")) if False else None
for (cx, cz) in COLS: column(cx, cz, HP[(cx, cz)])
for cx in (16, 44):                                                          # architrave between neighbours that both stand full
    for z1 in (12, 20, 28, 36):
        if HP[(cx, z1)] >= 19 and HP[(cx, z1 + 8)] >= 19:
            for z in range(z1 + 3, z1 + 6):
                for x in (cx - 1, cx, cx + 1): s(x, 19, z, CS if x == cx else SS)
            for y in (18, 17, 16): s(cx, y, z1 + 4, CHAIN)
            s(cx, 15, z1 + 4, LANT) if False else s(cx, 15, z1 + 4, LANT)
# the fallen shaft: the broken (44, 20) column lay down across the east aisle
for z in range(15, 20):
    for x in (46, 47):
        s(x, T + 1, z, CS); s(x, T + 2, z, CS if x == 46 else slab(CS))
for z in range(12, 15): s(46, T + 1, z, slab(CS))

# --- the sanctuary: three steps, the sarcophagus, two seated pharaohs, braziers ------------------------------------------------------
for k in range(3):
    xa, xb, zb = 20 + k, 40 - k, 15 - k
    for x in range(xa, xb + 1):
        for z in range(Z0, zb + 1):
            y = T + 1 + k
            for yy in range(T + 1, y): s(x, yy, z, SA)
            if z == zb: st = stair("sandstone_stairs", "north")
            elif x == xa: st = stair("sandstone_stairs", "east")
            elif x == xb: st = stair("sandstone_stairs", "west")
            else: st = SS
            if z == zb and x in (xa, xb): st = SS
            s(x, y, z, st)
DT = T + 3                                                                    # the top floor, y = 11
for x in range(22, 39):
    for z in range(Z0, 14): s(x, DT, z, SS if (x, z) != (C, 10) else CH)
for x in range(C - 1, C + 2):                                                # the sarcophagus
    for z in range(8, 13):
        s(x, DT + 1, z, CS); s(x, DT + 2, z, CH if x != C else "gold_block")
for x in (C - 2, C + 2):
    for z in (7, 13): s(x, DT + 1, z, CS); s(x, DT + 2, z, "campfire[facing=south,lit=true,signal_fire=false,waterlogged=false]")
def pharaoh(cx):
    cz = 9
    for dx in range(-2, 3):
        for dz in range(-2, 3):
            s(cx + dx, DT + 1, cz + dz, SA); s(cx + dx, DT + 2, cz + dz, CS)
    for dx in (-2, 2): s(cx + dx, DT + 3, cz + 1, CS); s(cx + dx, DT + 3, cz, CS)          # hands on knees
    for y in range(DT + 3, DT + 7):
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1): s(cx + dx, y, cz + dz, SS if dz != 1 or y != DT + 4 else CH)
    for y in range(DT + 7, DT + 10):
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1): s(cx + dx, y, cz + dz, SS)
    s(cx, DT + 8, cz + 1, CH)                                                  # the face
    for dx in (-1, 0, 1): s(cx + dx, DT + 10, cz, "blue_terracotta"); s(cx + dx, DT + 10, cz - 1, "blue_terracotta"); s(cx + dx, DT + 10, cz + 1, "blue_terracotta")
    for dx in (-2, 2):
        for y in range(DT + 5, DT + 9): s(cx + dx, y, cz - 1, "blue_terracotta" if y % 2 else SS)    # the headdress falls either side
    s(cx, DT + 11, cz, "gold_block")
pharaoh(25); pharaoh(35)
for x in range(C - 9, C + 10):                                               # the north wall's glyph niches, each lit
    for y in (T + 7, T + 11):
        if (x - C) % 3 == 0 and abs(x - C) > 4:
            s(x, y, Z0 - 1, "air"); s(x, y - 1, Z0 - 1, CS); s(x, y, Z0 - 1, "lantern[hanging=false,waterlogged=false]")

# --- the gate (south): two pylons, a portcullis ---------------------------------------------------------------------------------------
for x in range(N):
    for z in range(Z1 + 1, Z1 + 5):
        for y in range(1, 23):
            k = max(0, (y - 12) // 3)
            if 17 + k <= x <= 24 - k or 36 + k <= x <= 43 - k: s(x, y, z, SA if y <= 10 else SS)
K.gate(s, P, C, T + 1, Z1 + 1, "north", w=7, h=9)
for z in range(Z1 + 1, Z1 + 6):
    for x in range(C - 3, C + 4):
        s(x, T, z, CS)
        if z >= Z1 + 4:
            for y in range(T + 1, T + 10): s(x, y, z, "air")
K.portcullis(s, C, T + 1, Z1 + 1, "north", w=7, h=9)
for x in (C - 8, C + 8):
    s(x, T + 1, 51, CS); s(x, T + 2, 51, "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")

# --- what the dig turned up: archaeology on the funnel's lip, bones at the edge ------------------------------------------------------
for (x, z) in ((C + 12, PZ + 3), (C - 12, PZ - 4), (C + 4, PZ + 12)):
    if g(x, T, z) != "sand": s(x, T, z, "suspicious_sand")
for (x, z, rot) in ((24, 42, 3), (37, 41, 11), (14, 40, 6)):
    s(x, T + 1, z, "skeleton_skull[rotation=%d,powered=false]" % rot)

K.joins(E)
K.contain(E, inner, LID)
E.save(sys.argv[2])
print("saved", sys.argv[2])
