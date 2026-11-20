"""Open-air memory arenas (2026-11-20): no lid, no solid mass round a hollow. A floor two thick, low rim walls and set pieces; the sky is open and the Hall seals the box's six faces
with invisible barrier (Hall.seal), so nothing leaves. Far plots (Plots.takeFar) mean no other dungeon is ever in view.
    python tools/memory_hall/open_air.py [proving_ground glacier_cathedral reliquary]
Same sizes, player and boss spots as the arenas they replace (hall.json): proving_ground 80x30x64, glacier_cathedral 47x36x79, reliquary 71x71 (34 high).
Floor top block is y=1; air from y=2."""
import sys, os, math
sys.path.insert(0, os.path.dirname(__file__))
from canvas import Canvas, hsh
from kit import finish, stair, slab, hyp, pi

F = 2


def noise(x, z, s=0, f=0.12):
    """smooth-ish broad value noise 0..1 (patches, not speckle)"""
    xi, zi = math.floor(x * f), math.floor(z * f); fx, fz = x * f - xi, z * f - zi
    fx, fz = fx * fx * (3 - 2 * fx), fz * fz * (3 - 2 * fz)
    a, b, c_, d = hsh(xi, zi, s), hsh(xi + 1, zi, s), hsh(xi, zi + 1, s), hsh(xi + 1, zi + 1, s)
    return (a * (1 - fx) + b * fx) * (1 - fz) + (c_ * (1 - fx) + d * fx) * fz


def rubble(c, cells, mats, y0=F):
    """cells {(x, z): height}: a heap, each column its own height, a few top blocks of the second material"""
    for (x, z), h in cells.items():
        for y in range(y0, y0 + h): c.put(x, y, z, mats[0] if (y < y0 + h - 1 or hsh(x, z) < 0.6) else mats[1])


# ============================================================ PROVING GROUND: Mech Monstrosity
def proving_ground():
    X, Y, Z = 80, 30, 64
    c = Canvas(X, Y, Z, seed=11)
    LG, G, YE, K = 'light_gray_concrete', 'gray_concrete', 'yellow_concrete', 'black_concrete'
    c.box(0, 0, 0, X - 1, 1, Z - 1, G)
    for x in range(X):
        for z in range(Z):
            if (x // 8 + z // 8) % 2 == 0: c.put(x, 1, z, LG)
    for x in range(6, 74):                                   # painted lane lines and the firing line
        if (x // 4) % 2 == 0:
            c.put(x, 1, 30, YE); c.put(x, 1, 31, YE)
        c.put(x, 1, 44, YE)
    for z in range(16, 62):
        if (z // 4) % 2 == 0: c.put(40, 1, z, YE); c.put(39, 1, z, YE)
    for (cx, cz, r) in ((20, 40, 3), (58, 22, 2.6), (12, 24, 2.2), (62, 44, 3), (30, 52, 2)):   # shell craters: scorch, then a black heart
        for x in range(int(cx - r - 1), int(cx + r + 2)):
            for z in range(int(cz - r - 1), int(cz + r + 2)):
                d = hyp(x - cx, z - cz)
                if d <= r: c.put(x, 1, z, K if d < r * 0.55 else 'blackstone')
                elif d <= r + 1.2 and hsh(x, z, 3) < 0.55: c.put(x, 1, z, 'gray_concrete_powder')
    # rim wall: two thick, nine high, hazard band, a paler cap, an iron pilaster every 10
    def rim(x1, z1, x2, z2):
        for x in range(x1, x2 + 1):
            for z in range(z1, z2 + 1):
                for y in range(2, 10): c.put(x, y, z, G)
                c.put(x, 10, z, 'smooth_stone_slab[type=bottom]')
                if 5 <= (x if z1 == z2 or x2 - x1 > z2 - z1 else z) % 1 + 5 <= 5:
                    pass
    for (x1, z1, x2, z2) in ((0, 0, X - 1, 1), (0, Z - 2, X - 1, Z - 1), (0, 0, 1, Z - 1), (X - 2, 0, X - 1, Z - 1)): rim(x1, z1, x2, z2)
    for x in range(X):
        for z in range(Z):
            edge = x < 2 or x >= X - 2 or z < 2 or z >= Z - 2
            if not edge: continue
            t = x if (z < 2 or z >= Z - 2) else z
            c.put(x, 6, z, YE if (t // 3) % 2 == 0 else K); c.put(x, 7, z, YE if (t // 3) % 2 == 0 else K)
            if t % 10 in (0, 1): [c.put(x, y, z, 'iron_block') for y in range(2, 11)]
    # floodlight towers at the four corners (iron pole, a lamp head of sea lanterns)
    for (tx, tz) in ((4, 4), (X - 5, 4), (4, Z - 5), (X - 5, Z - 5)):
        c.box(tx - 1, 2, tz - 1, tx + 1, 4, tz + 1, 'iron_block'); c.box(tx, 5, tz, tx, 20, tz, 'iron_bars')
        c.box(tx - 1, 21, tz - 1, tx + 1, 21, tz + 1, 'iron_block'); c.box(tx - 1, 22, tz - 1, tx + 1, 22, tz + 1, 'sea_lantern')
    # the hangar, north: back wall with blue windows, two side walls, a roof over the rear half, the assembly cradle (gantry rails, a crossbeam, chains)
    c.box(20, 2, 2, 60, 15, 3, LG)
    for x in range(24, 58, 6): c.box(x, 8, 2, x + 2, 12, 2, 'light_blue_stained_glass'); c.box(x, 8, 3, x + 2, 12, 3, 'light_blue_stained_glass')
    for x in (20, 21, 59, 60): c.box(x, 2, 2, x, 15, 15, G)
    c.box(20, 16, 2, 60, 16, 10, 'smooth_stone_slab[type=bottom]'); c.box(20, 15, 2, 60, 15, 10, G)
    c.box(20, 15, 11, 60, 15, 11, 'iron_block')
    for gx in (32, 48):
        c.box(gx, 2, 6, gx, 13, 6, 'iron_block'); c.box(gx, 2, 12, gx, 13, 12, 'iron_block'); c.box(gx, 13, 6, gx, 13, 12, 'iron_block')
    c.box(32, 13, 9, 48, 13, 9, 'iron_block')
    for gx in (36, 40, 44): c.box(gx, 8, 9, gx, 12, 9, 'chain[axis=y]'); c.put(gx, 7, 9, 'iron_bars')
    c.box(34, 2, 5, 46, 2, 13, 'polished_andesite')            # the cradle floor
    for x in (24, 56): c.box(x, 2, 12, x + 1, 3, 13, 'barrel[facing=up]')
    # four pillboxes, slit to the front, a doorway to the back
    def pillbox(px, pz, facing_north=True):
        c.box(px, 2, pz, px + 6, 5, pz + 4, LG); c.box(px + 1, 2, pz + 1, px + 5, 4, pz + 3, None)
        c.box(px - 1, 6, pz - 1, px + 7, 6, pz + 5, 'smooth_stone_slab[type=bottom]'); c.box(px, 5, pz, px + 6, 5, pz + 4, G)
        fz = pz if facing_north else pz + 4; bz = pz + 4 if facing_north else pz
        c.box(px + 1, 3, fz, px + 5, 3, fz, None); c.box(px + 3, 2, bz, px + 4, 3, bz, None)
    for (px, pz, n) in ((10, 38, True), (64, 38, True), (24, 25, True), (50, 25, True)): pillbox(px, pz, n)
    # tank traps: three crossed iron beams
    for (tx, tz) in ((16, 50), (30, 36), (50, 36), (64, 52), (36, 24)):
        c.box(tx - 1, 2, tz, tx + 1, 2, tz, 'iron_block'); c.box(tx, 2, tz - 1, tx, 2, tz + 1, 'iron_block'); c.box(tx, 3, tz, tx, 3, tz, 'iron_block')
    # target frames along the south: a post and a white-and-red plate
    for tx in (12, 26, 54, 68):
        c.box(tx, 2, 59, tx, 4, 59, 'iron_bars'); c.box(tx - 1, 5, 59, tx + 1, 7, 59, 'white_concrete'); c.box(tx, 6, 59, tx, 6, 59, 'red_concrete')
    # control tower (south-east) and radar mast (north-east)
    c.box(66, 2, 50, 71, 14, 55, G); [c.box(66, y, 50, 71, y, 55, LG) for y in (6, 10)]
    for y in (8, 12): [c.put(x, y, 50, 'light_blue_stained_glass') for x in (67, 69)]
    c.box(65, 15, 49, 72, 15, 56, 'iron_block'); c.box(66, 16, 50, 71, 19, 55, 'light_blue_stained_glass'); c.box(66, 20, 50, 71, 20, 55, 'iron_block')
    c.box(67, 16, 51, 70, 19, 54, None); c.box(68, 21, 52, 69, 26, 53, 'iron_block'); c.put(68, 27, 52, 'lightning_rod[facing=up]')
    c.box(66, 2, 48, 71, 2, 49, 'polished_andesite'); c.box(68, 2, 50, 69, 5, 50, None)
    c.box(66, 0, 50, 71, 0, 55, G)
    for (mx, mz) in ((12, 10),):
        c.box(mx, 2, mz, mx, 18, mz, 'iron_block'); c.box(mx - 3, 19, mz - 3, mx + 3, 19, mz + 3, None)
        c.disc(mx, mz, 3, 19, 'white_concrete'); c.put(mx, 20, mz, 'iron_block'); c.box(mx, 21, mz, mx, 23, mz, 'lightning_rod[facing=up]')
    # painted bays by the hangar and crates
    for (x, z) in ((6, 12), (7, 12), (6, 13), (73, 12), (72, 12)): c.put(x, 2, z, 'barrel[facing=up]')
    finish('proving_ground', c, (40, 54), (40, 18), F)


# ============================================================ GLACIER CATHEDRAL: Ice Colossus
def glacier_cathedral():
    X, Y, Z = 47, 36, 79
    c = Canvas(X, Y, Z, seed=21)
    P, B, S = 'packed_ice', 'blue_ice', 'snow_block'
    c.box(0, 0, 0, X - 1, 1, Z - 1, P)
    for x in range(X):
        for z in range(Z):
            if 21 <= x <= 25: c.put(x, 1, z, B)
            elif noise(x, z, 5, 0.09) > 0.68: c.put(x, 1, z, S)
            elif noise(x, z, 9, 0.11) > 0.8: c.put(x, 1, z, B)
    # side walls, ruined: a height per six-block bay, lancets cut in the tall bays, paler stubs where they broke
    H = [15, 19, 9, 21, 6, 17, 13, 20, 8, 16, 11, 18, 5]
    for side in (0, 1):
        for z in range(Z):
            bay = min(len(H) - 1, z // 6)
            h = H[bay] if side == 0 else H[len(H) - 1 - bay]
            for dx in (0, 1):
                x = dx if side == 0 else X - 1 - dx
                for y in range(2, h + 1): c.put(x, y, z, P)
                if h <= 10: c.put(x, h, z, 'snow[layers=3]' if hsh(x, z) < 0.5 else B)
            if h >= 14 and 2 <= z % 6 <= 4:                                   # a pointed lancet
                w = 1 if z % 6 == 3 else 0
                for y in range(7, h - 3 - (0 if z % 6 == 3 else 2)):
                    for dx in (0, 1): c.put(dx if side == 0 else X - 1 - dx, y, z, 'light_blue_stained_glass')
    for side in (0, 1):                                                     # buttresses at bay joints
        for bay in range(1, len(H)):
            z = bay * 6
            h = (H[bay] if side == 0 else H[len(H) - 1 - bay]) + 3
            for y in range(2, h): c.box(2 if side == 0 else X - 4, y, z, 3 if side == 0 else X - 3, y, z + 1, P)
    # two rows of columns, some snapped, some carrying a lintel
    ZS = [12, 24, 36, 48, 60, 72]; CH = {12: (22, 20), 24: (9, 20), 36: (21, 6), 48: (7, 19), 60: (20, 14), 72: (12, 21)}
    for z in ZS:
        for (x, hi) in ((11, 0), (34, 1)):
            h = CH[z][hi]
            for y in range(2, h + 1):
                band = (y % 5 == 0)
                c.box(x, y, z, x + 1, y, z + 1, B if band else P)
            if h <= 10:                                                      # snapped: ragged top and a drum on the floor
                for (dx, dz) in ((0, 0), (1, 1)): c.put(x + dx, h + 1, z + dz, P)
                rubble(c, {(x + 2 + i, z + (i % 2)): 1 + (i % 2) for i in range(3)}, (P, B))
            else: c.box(x, h + 1, z, x + 1, h + 1, z + 1, 'chiseled_stone_bricks' if False else B)
    for (z0, z1) in ((12, 24), (48, 60), (60, 72)):
        for x in (11, 34):
            h = min(CH[z0][0 if x == 11 else 1], CH[z1][0 if x == 11 else 1])
            if h >= 18:
                c.box(x, h, z0 + 2, x + 1, h, z1 - 1, P); c.put(x, h - 1, (z0 + z1) // 2, B); c.put(x + 1, h - 1, (z0 + z1) // 2, B)
                for i in range(z0 + 3, z1 - 1, 3): c.put(x, h - 1, i, B); c.put(x + 1, h - 2, i, B) if hsh(i, x) < 0.5 else None
    # the apse: one step up, the ice throne with its fan of spires
    c.box(10, 2, 2, 36, 2, 13, B); c.box(12, 3, 3, 34, 3, 4, None)
    for x in range(10, 37): c.put(x, 2, 14, stair(P, 'north'))
    for x in range(14, 33, 2):
        d = abs(x - 23); h = 20 - d * 1.1 + 1.5 * hsh(x, 3)
        for y in range(3, int(h)): c.put(x, y, 3, P if y < h - 2 else B)
        c.put(x, int(h), 3, B)
    c.box(21, 3, 5, 25, 3, 7, P); c.box(21, 4, 6, 25, 5, 7, P); c.box(21, 6, 7, 25, 9, 7, P)
    for x in (20, 26): c.box(x, 3, 5, x, 4, 7, B)
    c.put(23, 4, 5, stair(P, 'south'))
    # frozen warriors between the first columns: an ice shape holding a broken blade
    for (x, z) in ((7, 18), (39, 30), (7, 42), (39, 54)):
        c.box(x, 2, z, x, 4, z, B); c.put(x, 5, z, P); c.put(x, 4, z + 1, 'iron_bars'); c.put(x, 3, z + 1, 'iron_bars')
    # drifts and fallen stone in the aisles, icicles hung from the lintels
    rubble(c, {(5 + i % 4, 30 + i // 4): 1 + ((i * 7) % 3) for i in range(14)}, (S, P)); rubble(c, {(38 + i % 4, 62 + i // 4): 1 + ((i * 5) % 3) for i in range(12)}, (P, B))
    rubble(c, {(16 + i % 5, 66 + i // 5): 1 + ((i * 3) % 2) for i in range(15)}, (S, P))
    for x in range(X):
        for z in range(Z):
            if c.get(x, 2, z) is None and c.get(x, 1, z) == S and hsh(x, z, 7) < 0.5: c.put(x, 2, z, 'snow[layers=%d]' % (1 + int(hsh(x, z, 2) * 3)))
    # light from fixtures: sea lanterns in the buttress caps, and set into the throne wall
    for z in (6, 18, 30, 42, 54, 66):
        for x in (3, X - 4):
            for y in range(3, 14):
                if c.get(x, y, z) is not None and c.get(x, y + 1, z) is None: c.put(x, y, z, 'sea_lantern'); break
    for x in (15, 31): c.put(x, 6, 2, 'sea_lantern')
    finish('glacier_cathedral', c, (23, 62), (23, 24), F)


# ============================================================ RELIQUARY: Tide Sourcer
def reliquary():
    X, Y, Z = 71, 34, 71
    c = Canvas(X, Y, Z, seed=31)
    CXZ = 35
    def inside(x, z): return 3 <= x <= 67 and 3 <= z <= 67 and (abs(x - CXZ) <= 10 or abs(z - CXZ) <= 10)
    DB, DP, PB, DT = 'deepslate_bricks', 'dark_prismarine', 'prismarine_bricks', 'deepslate_tiles'
    dist = {}
    cells = [(x, z) for x in range(X) for z in range(Z) if inside(x, z)]
    cs = set(cells)
    for (x, z) in cells:
        c.put(x, 0, z, DB); c.put(x, 1, z, DT if noise(x, z, 4, 0.1) > 0.35 else 'cracked_deepslate_tiles')
    for x in range(X):
        for z in range(Z):
            if (x, z) in cs: continue
            near = any((x + dx, z + dz) in cs for dx in range(-2, 3) for dz in range(-2, 3) if abs(dx) + abs(dz) <= 3)
            if not near: continue
            h = 7 + int(6 * noise(x, z, 8, 0.09)) + (3 if hsh(x // 4, z // 4, 1) > 0.8 else 0)
            for y in range(0, h): c.put(x, y, z, DB if hsh(x, z, y) < 0.9 else 'cracked_deepslate_bricks')
            c.put(x, h, z, 'deepslate_brick_slab[type=bottom]')
            if y := 0: pass
            if noise(x, z, 3, 0.2) > 0.78: c.put(x, h - 2, z, DP)
    # inlay: a prismarine line along each arm's axis, a ring round the crossing
    for t in range(3, 68):
        for off in (-1, 0, 1):
            if inside(t, CXZ + off) and abs(t - CXZ) > 11: c.put(t, 1, CXZ + off, PB)
            if inside(CXZ + off, t) and abs(t - CXZ) > 11: c.put(CXZ + off, 1, t, PB)
    # the crossing: a crying-obsidian dais in rings, eight sea-lantern pillars on a ring, four titan fangs of bone at the diagonals
    for x in range(CXZ - 9, CXZ + 10):
        for z in range(CXZ - 9, CXZ + 10):
            d = hyp(x - CXZ, z - CXZ)
            if d <= 3.5: c.put(x, 1, z, 'crying_obsidian')
            elif d <= 5.5: c.put(x, 1, z, 'polished_blackstone_bricks')
            elif 7.6 <= d <= 8.6: c.put(x, 1, z, 'dark_prismarine')
    for i in range(8):
        a = i * pi / 4 + pi / 8; px, pz = round(CXZ + 8 * math.cos(a)), round(CXZ + 8 * math.sin(a))
        for y in range(2, 13): c.box(px, y, pz, px + 1, y, pz + 1, PB if y % 4 else DP)
        c.box(px, 13, pz, px + 1, 13, pz + 1, DP); c.box(px, 14, pz, px + 1, 14, pz + 1, 'sea_lantern')
        c.put(px, 2, pz, 'chiseled_deepslate'); c.put(px + 1, 2, pz, 'chiseled_deepslate')
    for (sx, sz) in ((1, 1), (-1, 1), (1, -1), (-1, -1)):
        bx, bz = CXZ + sx * 9, CXZ + sz * 9
        for k in range(0, 15):
            w = max(0, 2 - k // 5)
            for dx in range(-w, w + 1):
                for dz in range(-w, w + 1):
                    if abs(dx) + abs(dz) <= w + 1 and inside(bx + dx, bz + dz): c.put(bx + dx, 2 + k, bz + dz, 'bone_block')
    # the arms: charge lanes with low flooded channels in the east and west arms, a tidal pool at each notch, the broken statue along the north arm
    for z in range(CXZ - 3, CXZ + 4):
        for x in list(range(5, 22)) + list(range(49, 66)):
            if abs(z - CXZ) <= 2: c.put(x, 1, z, 'water') if x % 2 == 0 or True else None
    for x in list(range(5, 22)) + list(range(49, 66)):
        for z in (CXZ - 3, CXZ + 3): c.put(x, 2, z, 'prismarine_brick_slab[type=bottom]')
    for (x, z) in ((CXZ - 7, 7), (CXZ + 7, 7), (CXZ - 7, 63), (CXZ + 7, 63)):
        for dx in range(-1, 2): c.put(x + dx, 2, z, PB); c.put(x + dx, 3, z, 'sea_lantern') if dx == 0 else None
    # the toppled statue: a seated giant in pieces along the north arm's west side
    for i, (dx, dz, h) in enumerate(((0, 0, 3), (1, 0, 2), (2, 0, 3), (0, 1, 2), (1, 1, 4), (2, 1, 2), (3, 1, 1))):
        for y in range(2, 2 + h): c.put(CXZ - 9 + dx, y, 9 + dz, DP if y % 2 else PB)
    # rubble, kelp-wrapped pillars along the south approach, coral trees as cover
    for z in (50, 58, 64):
        for x in (CXZ - 7, CXZ + 7):
            for y in range(2, 9): c.box(x, y, z, x, y, z, PB if y % 3 else DP)
            c.put(x, 9, z, 'sea_lantern')
    rubble(c, {(CXZ - 5 + i % 4, 20 + i // 4): 1 + ((i * 3) % 2) for i in range(10)}, (DB, DP)); rubble(c, {(CXZ + 3 + i % 4, 46 + i // 4): 1 + ((i * 5) % 3) for i in range(12)}, (DB, PB))
    for (x, z) in ((CXZ + 16, CXZ - 5), (CXZ - 17, CXZ + 6), (CXZ + 3, 10), (CXZ - 5, 60)):
        for y in range(2, 6): c.put(x, y, z, 'dead_brain_coral_block' if y % 2 else 'dead_tube_coral_block')
        for (dx, dz) in ((1, 0), (-1, 0), (0, 1), (0, -1)): c.put(x + dx, 4, z + dz, 'dead_horn_coral_block')
    # wall details: pilasters with sea lanterns on the arm ends, chiseled bands
    for x in range(CXZ - 10, CXZ + 11, 4):
        for z in (3, 67):
            for y in range(2, 11): c.put(x, y, z, 'chiseled_deepslate' if y % 4 == 0 else PB)
            c.put(x, 8, z + (1 if z == 3 else -1), 'sea_lantern')
    for z in range(CXZ - 10, CXZ + 11, 4):
        for x in (3, 67):
            for y in range(2, 11): c.put(x, y, z, 'chiseled_deepslate' if y % 4 == 0 else PB)
            c.put(x + (1 if x == 3 else -1), 8, z, 'sea_lantern')
    finish('reliquary', c, (35, 58), (35, 28), F)


ALL = {'proving_ground': proving_ground, 'glacier_cathedral': glacier_cathedral, 'reliquary': reliquary}
if __name__ == '__main__':
    for n, f in ALL.items():
        if len(sys.argv) < 2 or n in sys.argv[1:]: f()
