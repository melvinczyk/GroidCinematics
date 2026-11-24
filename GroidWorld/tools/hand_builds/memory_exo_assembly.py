"""The Exo Mechs' assembly pieces (memory/arena/exo_assembly), built by hand, set on the steel plain by WorldArena.begin (style "steel").
The plain itself stays flat (owner, 2026-11-20: the player takes it for a superflat world); these stand on it outside the yellow ring (radius
38-41) and clear of the mechs' spot (0, 0) and the player's start (0, 36): four assembly cradles at the diagonals, one for each mech, and the
relay pylon that calls them, behind the boss to the north. Each cradle is an empty pad ringed in hazard bands, four gantry towers joined by
a crane beam with chains and lamps hanging, a cradle bed of black and red metal. The pylon is a tapering iron tower in rings with a red
crystal at its head. Red and black metal, red lamps for light.
The structure's y = 0 layer is the plain's own surface (it replaces the panels it stands on); its middle is the arena's middle.
Run from GroidWorld/: python tools/hand_builds/memory_exo_assembly.py <blank 95x28x95 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H
E = H.Ed(sys.argv[1]); s = E.s; R = E.R
R.b.clear(); R.nbt.clear()
N = 95; C = 47
IRON = "iron_block"; BLK = "black_concrete"; RED = "red_concrete"; GRY = "gray_concrete"; LGR = "light_gray_concrete"; YEL = "yellow_concrete"
LAMP = "redstone_lamp[lit=true]"; CHAIN = "chain[axis=y,waterlogged=false]"
def stair(name, f, half="bottom"): return "%s[facing=%s,half=%s,shape=straight,waterlogged=false]" % (name, f, half)

def cradle(cx, cz):
    for dx in range(-8, 9):                                                              # the pad: black plate, red inlay, a hazard border
        for dz in range(-8, 9):
            m = max(abs(dx), abs(dz))
            if m == 8: st = YEL if (dx + dz) % 4 < 2 else BLK
            elif m == 7: st = GRY
            elif m <= 4 and (abs(dx) == 4 or abs(dz) == 4): st = RED
            else: st = BLK
            s(cx + dx, 0, cz + dz, st)
    for dx in range(-3, 4):                                                              # the cradle bed: two rails and cross-bars, empty
        for dz in range(-5, 6):
            if abs(dx) == 3 or dz in (-5, 0, 5): s(cx + dx, 1, cz + dz, IRON)
    for sx in (-6, 6):                                                                   # four gantry towers, 2x2, joined by a crane beam at the top
        for sz in (-6, 6):
            for dx in (0, 1):
                for dz in (0, 1):
                    x, z = cx + sx - (1 if sx > 0 else 0) + dx, cz + sz - (1 if sz > 0 else 0) + dz
                    for y in range(1, 13): s(x, y, z, IRON if y % 4 else BLK)
                    s(x, 13, z, RED)
    for sz in (-6, 6):
        for x in range(cx - 6, cx + 6): s(x, 13, cz + sz, IRON); s(x, 14, cz + sz, BLK)
    for sx in (-6, 6):
        for z in range(cz - 6, cz + 6): s(cx + sx, 13, z, IRON); s(cx + sx, 14, z, BLK)
    for (dx, dz) in ((-2, -6), (2, -6), (-2, 6), (2, 6)):                                # lamps on chains from the beams over the bed
        for y in (12, 11, 10): s(cx + dx, y, cz + dz, CHAIN)
        s(cx + dx, 9, cz + dz, LAMP)
    for sx in (-6, 6):
        for sz in (-6, 6): s(cx + sx - (1 if sx > 0 else 0), 14, cz + sz - (1 if sz > 0 else 0), LAMP)

for (sx, sz) in ((-1, -1), (1, -1), (-1, 1), (1, 1)): cradle(C + 33 * sx, C + 33 * sz)

# --- the relay pylon, north of the middle behind the boss's spot ---------------------------------------------------------------------------------------
PX, PZ = C, C - 46 + 3
for dx in range(-5, 6):                                                                  # a stepped base
    for dz in range(-5, 6):
        m = max(abs(dx), abs(dz))
        s(PX + dx, 0, PZ + dz, YEL if m == 5 and (dx + dz) % 4 < 2 else BLK if m >= 4 else GRY)
for k in range(3):
    for dx in range(-4 + k, 5 - k):
        for dz in range(-4 + k, 5 - k):
            s(PX + dx, 1 + k, PZ + dz, BLK if (dx + dz) % 2 else GRY)
for y in range(4, 25):                                                                   # the tower tapers by rings
    w = 2 if y < 12 else 1
    for dx in range(-w, w + 1):
        for dz in range(-w, w + 1):
            if w == 2 and abs(dx) == 2 and abs(dz) == 2: continue
            s(PX + dx, y, PZ + dz, IRON if y % 6 else RED)
for y in (9, 15, 21):                                                                    # rings round it, lamps set in each
    for dx in range(-3, 4):
        for dz in range(-3, 4):
            if max(abs(dx), abs(dz)) == 3 and not (abs(dx) == 3 and abs(dz) == 3):
                s(PX + dx, y, PZ + dz, BLK)
    for (dx, dz) in ((3, 0), (-3, 0), (0, 3), (0, -3)): s(PX + dx, y, PZ + dz, LAMP)
for dy in range(25, 28): s(PX, dy, PZ, "redstone_block" if dy < 27 else LAMP)           # the red crystal at its head
for (dx, dz) in ((1, 0), (-1, 0), (0, 1), (0, -1)): s(PX + dx, 25, PZ + dz, RED)

E.save(sys.argv[2])
print("saved", sys.argv[2])
