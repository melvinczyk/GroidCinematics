"""Open-air memory arenas, round 2 (2026-11-20): the other twelve of our arenas rebuilt as wide open yards, no lid, calm two- or three-block floors (large patches and
clean inlay, never speckle), handplaced set pieces. Same sizes, player and boss spots as hall.json. The Hall seals the box's faces with invisible barrier (Hall.seal).
    python tools/memory_hall/open_air2.py [name ...]
copper_hall marble_forge agony_court deepest_basin draugr_crypt echo_well drowned_sanctum sand_hypostyle foundry_caldera hollow_stump skarrn_lodge"""
import sys, os, math
sys.path.insert(0, os.path.dirname(__file__))
from canvas import Canvas, hsh
from kit import finish, stair, slab, hyp, pi, ring_pts
from open_air import noise, rubble


def paint(c, F, fn):
    """the walking layer (y = F-1): fn(x, z) -> block or None"""
    for x in range(c.X):
        for z in range(c.Z):
            s = fn(x, z)
            if s: c.put(x, F - 1, z, s)


def rim(c, F, mat, cap, lo, hi, seed=1, w=2, band=None):
    """a ragged wall w thick round the box edge; height 'lo..hi' follows broad noise; a cap slab; an optional band (y, block)"""
    for x in range(c.X):
        for z in range(c.Z):
            d = min(x, z, c.X - 1 - x, c.Z - 1 - z)
            if d >= w: continue
            t = x if min(z, c.Z - 1 - z) < min(x, c.X - 1 - x) else z
            h = lo + int((hi - lo + 1) * noise(t, 3 + (x > c.X // 2) + 2 * (z > c.Z // 2), seed, 0.09))
            for y in range(F, F + h): c.put(x, y, z, mat)
            if band: [c.put(x, F + b, z, bl) for b, bl in band if b < h]
            if cap: c.put(x, F + h, z, cap)


def col(c, x, z, F, h, shaft, foot, cap=None, top=None):
    """a 2x2 shaft on a 4x4 foot, an optional cap plate and a light on top"""
    c.box(x - 1, F, z - 1, x + 2, F, z + 2, foot)
    c.box(x, F + 1, z, x + 1, F + h - 1, z + 1, shaft)
    if cap: c.box(x - 1, F + h, z - 1, x + 2, F + h, z + 2, cap)
    if top: c.put(x, F + h + 1, z, top)


def steps(c, cx, cz, r, y0, n, mat, st):
    """stacked discs: n steps, each one narrower, a stair skirt on the rim of each"""
    for k in range(n):
        rr = r - k * 1.6
        for x in range(int(cx - rr) - 1, int(cx + rr) + 2):
            for z in range(int(cz - rr) - 1, int(cz + rr) + 2):
                if hyp(x - cx, z - cz) <= rr: c.put(x, y0 + k, z, mat)


def lamp(c, x, z, F, h, post, light):
    c.box(x, F, z, x, F + h - 1, z, post); c.put(x, F + h, z, light)


def hang(c, x, y, z, n, light):
    for i in range(n): c.put(x, y - i, z, 'chain[axis=y]')
    c.put(x, y - n, z, light)


def inside_ok(c, x, z, m=3): return m <= x < c.X - m and m <= z < c.Z - m


# ============================================================ COPPER MONSTROSITY: the copper hall as a foundry yard
def copper_hall():
    X, Y, Z = 100, 22, 78; F = 2
    c = Canvas(X, Y, Z, seed=31); c.box(0, 0, 0, X - 1, F - 1, Z - 1, 'stone_bricks')
    def top(x, z):
        n = noise(x, z, 4, 0.05); r = hyp(x - 50, z - 34)
        if 14 <= r < 16: return 'waxed_copper_block'
        if r < 14: return 'cut_copper' if ((x // 4) + (z // 4)) % 2 == 0 else 'exposed_cut_copper'
        if x in (49, 50, 51) and z > 52: return 'polished_andesite'
        return 'oxidized_cut_copper' if n > 0.74 else 'weathered_cut_copper' if n > 0.5 else 'exposed_cut_copper'
    paint(c, F, top)
    rim(c, F, 'stone_bricks', 'stone_brick_slab[type=bottom]', 6, 10, 2, 2, [(4, 'waxed_weathered_cut_copper'), (5, 'waxed_weathered_cut_copper')])
    for (sx, sz) in ((12, 12), (88, 12), (12, 62), (88, 62)):            # smelter towers: stone foot, copper stack, a lantern and a rod
        c.box(sx - 4, F, sz - 4, sx + 4, F + 2, sz + 4, 'stone_bricks'); c.box(sx - 3, F + 3, sz - 3, sx + 3, F + 3, sz + 3, 'stone_brick_slab[type=bottom]')
        c.cyl(sx, F + 3, sz, 2.6, F + 17, 'copper_block')
        for y in (F + 7, F + 12): c.cyl(sx, y, sz, 3.2, y, 'waxed_weathered_copper')
        c.put(sx, F + 18, sz, 'lightning_rod[facing=up]')
        for (dx, dz) in ((4, 0), (-4, 0)): lamp(c, sx + dx, sz + dz + 5, F, 3, 'iron_bars', 'lantern[hanging=false]')
    for gx in (22, 78):                                                    # the gantry crane across the north
        c.box(gx - 1, F, 5, gx + 1, F + 14, 7, 'iron_block'); c.box(gx - 1, F + 15, 4, gx + 1, F + 15, 8, 'stone_bricks')
    c.box(21, F + 14, 5, 79, F + 14, 7, 'iron_block')
    for x in range(22, 79, 14): hang(c, x, F + 13, 6, 6, 'lantern[hanging=true]')
    for (hx, hz) in ((50, 8), (50, 9)): c.box(hx - 8, F, hz, hx + 8, F, hz + 1, 'polished_andesite')
    for k in range(10):                                                    # ingot stacks along the east and west walls
        for (x0, z0) in ((6 + k % 2, 20 + k * 5), (92 - k % 2, 20 + k * 5)): c.box(x0, F, z0, x0 + 1, F + (k % 3), z0 + 1, 'copper_block')
    for x in range(8, 93, 12):
        for z in (5, 72): lamp(c, x, z, F, 4, 'iron_bars', 'lantern[hanging=false]')
    for (x, z, rr) in ((30, 44, 2.5), (72, 28, 3), (28, 22, 2)):           # scorched crater patches
        for i in range(int(x - rr - 1), int(x + rr + 2)):
            for j in range(int(z - rr - 1), int(z + rr + 2)):
                if hyp(i - x, j - z) <= rr: c.put(i, F - 1, j, 'blackstone' if hyp(i - x, j - z) < rr * 0.6 else 'polished_blackstone')
    finish('copper_hall', c, (50, 68), (50, 34), F)


# ============================================================ MARBLE GUARDIAN: a ruined marble forge, open to the sky
def marble_forge():
    X, Y, Z = 61, 75, 61; F = 2; C = 30
    c = Canvas(X, Y, Z, seed=41); c.box(0, 0, 0, X - 1, F - 1, Z - 1, 'stone_bricks')
    def top(x, z):
        r = hyp(x - C, z - C)
        if r > 27: return 'stone_bricks' if r < 29 else 'smooth_stone'
        a = math.atan2(z - C, x - C)
        if 12 <= r < 13 or 24 <= r < 25: return 'quartz_block'
        if 5 <= r < 24 and abs(math.sin(4 * a)) * r < 0.9: return 'quartz_bricks'
        return 'polished_diorite' if ((x // 5) + (z // 5)) % 2 == 0 else 'smooth_quartz'
    paint(c, F, top)
    for x in range(X):                                                      # ruined round wall
        for z in range(Z):
            r = hyp(x - C, z - C)
            if 28 <= r < 30.5:
                h = 5 + int(7 * noise(x, z, 8, 0.12))
                for y in range(F, F + h): c.put(x, y, z, 'quartz_bricks')
                c.put(x, F + h, z, 'quartz_slab[type=bottom]')
            elif r >= 30.5 and min(x, z, X - 1 - x, Z - 1 - z) < 2:
                for y in range(F, F + 3): c.put(x, y, z, 'stone_bricks')
    for i, (px, pz) in enumerate(ring_pts(C, C, 22, 12, .26)):             # colonnade; every third snapped, four lintels
        h = 6 if i % 3 == 1 else 15
        col(c, int(px) - 1, int(pz) - 1, F, h, 'quartz_pillar[axis=y]', 'smooth_quartz', 'chiseled_quartz_block' if h > 6 else None)
        if h > 6 and i in (0, 3, 6, 9):
            nx, nz = ring_pts(C, C, 22, 12, .26)[(i + 1) % 12]
            c.line((px, F + 16, pz), (nx, F + 16, nz), 'quartz_slab[type=bottom]')
    c.box(21, F, 4, 39, F + 1, 13, 'blackstone')                             # the forge: a raised hearth, a lava trough, anvils, a chimney
    c.box(23, F + 2, 5, 37, F + 2, 7, 'stone_bricks'); c.box(24, F + 2, 6, 36, F + 2, 6, 'lava')
    c.box(27, F + 2, 10, 27, F + 2, 10, 'anvil[facing=east]'); c.put(33, F + 2, 10, 'anvil[facing=east]')
    c.put(23, F + 2, 11, 'smithing_table'); c.put(37, F + 2, 11, 'grindstone[face=floor,facing=north]')
    c.box(27, F + 2, 3, 33, F + 17, 4, 'stone_bricks')
    for (x, z) in ((18, 38), (42, 38), (14, 22), (46, 22)): lamp(c, x, z, F, 3, 'quartz_pillar[axis=y]', 'campfire[facing=north,lit=true]')
    for i, (dx, dz, h) in enumerate(((0, 0, 3), (1, 0, 4), (2, 0, 2), (3, 1, 3), (4, 1, 1), (0, 1, 2), (1, 1, 1))):      # a toppled marble fist
        for y in range(F, F + h): c.put(36 + dx, y, 40 + dz, 'chiseled_quartz_block' if y == F + h - 1 else 'smooth_quartz')
    finish('marble_forge', c, (30, 52), (30, 30), F)


# ============================================================ AGONY SOUL: a court of gibbets
def agony_court():
    X, Y, Z = 62, 50, 72; F = 2; CX = 31
    c = Canvas(X, Y, Z, seed=51); c.box(0, 0, 0, X - 1, F - 1, Z - 1, 'deepslate_bricks')
    def top(x, z):
        r = hyp(x - CX, z - 30)
        if r < 8: return 'soul_soil'
        if 8 <= r < 10: return 'crying_obsidian' if r < 9 else 'polished_blackstone'
        return 'deepslate_tiles' if ((x // 6) + (z // 6)) % 2 == 0 else 'polished_deepslate'
    paint(c, F, top)
    rim(c, F, 'deepslate_bricks', 'deepslate_brick_slab[type=bottom]', 6, 11, 5)
    for (px, pz) in ring_pts(CX, 30, 7, 8, .39): c.put(px, F, pz, 'soul_fire')
    for i, (px, pz) in enumerate(ring_pts(CX, 30, 21, 8, .1)):
        col(c, int(px) - 1, int(pz) - 1, F, 12 if i % 3 else 5, 'polished_deepslate', 'deepslate_tiles', 'chiseled_deepslate' if i % 3 else None, 'soul_lantern[hanging=false]' if i % 3 else None)
    for (gx, gz, dx) in ((6, 16, 1), (6, 40, 1), (55, 16, -1), (55, 40, -1), (20, 66, 1), (42, 66, -1)):  # gallows with hanging cages
        c.box(gx, F, gz, gx, F + 11, gz, 'polished_blackstone_bricks'); c.box(gx, F + 11, gz, gx + dx * 5, F + 11, gz, 'polished_blackstone_bricks')
        ax = gx + dx * 5
        for i in range(4): c.put(ax, F + 10 - i, gz, 'chain[axis=y]')
        c.box(ax - 1, F + 3, gz - 1, ax + 1, F + 6, gz + 1, 'iron_bars'); c.box(ax, F + 4, gz, ax, F + 5, gz, None)
    steps(c, CX, 8, 12, F, 3, 'polished_blackstone_bricks', None)          # the throne dais at the north
    c.box(CX - 2, F + 3, 5, CX + 2, F + 4, 6, 'blackstone'); c.box(CX - 1, F + 3, 6, CX + 1, F + 3, 6, stair('blackstone', 'south'))
    for dx in (-5, 5): lamp(c, CX + dx, 8, F + 3, 3, 'polished_blackstone_bricks', 'soul_lantern[hanging=false]')
    rubble(c, {(10 + i % 5, 52 + i // 5): 1 + i % 3 for i in range(15)}, ('deepslate_bricks', 'cracked_deepslate_bricks'))
    rubble(c, {(46 + i % 5, 26 + i // 5): 1 + (i * 2) % 3 for i in range(15)}, ('deepslate_bricks', 'cracked_deepslate_bricks'))
    finish('agony_court', c, (31, 64), (31, 30), F)


# ============================================================ DEEPEST SPAWN: a deep-dark basin
def deepest_basin():
    X, Y, Z = 70, 44, 72; F = 5; CX, CZ = 35, 34
    c = Canvas(X, Y, Z, seed=61); c.box(0, 0, 0, X - 1, F - 1, Z - 1, 'deepslate')
    for x in range(X):
        for z in range(Z):
            r = hyp(x - CX, z - CZ)
            t = 2 if r < 10 else 3 if r < 13.5 else 4
            for y in range(t + 1, F): c.put(x, y, z, None)
            n = noise(x, z, 6, 0.07)
            s = 'sculk' if (r < 10 or n > 0.72) else 'deepslate_tiles' if ((x // 5) + (z // 5)) % 2 == 0 else 'polished_deepslate'
            if 10 <= r < 11: s = 'reinforced_deepslate'
            c.put(x, t, z, s)
    rim(c, F + 1, 'deepslate_bricks', 'deepslate_brick_slab[type=bottom]', 4, 9, 7)
    for (px, pz), h in zip(ring_pts(CX, CZ, 27, 9, .2), (16, 10, 14, 9, 16, 11, 13, 10, 15)):    # spires: tapering deepslate cones
        for k in range(h):
            rr = max(0.6, 2.6 * (1 - k / h))
            c.cyl(px, F + k, pz, rr, F + k, 'polished_deepslate' if k % 5 else 'deepslate_bricks')
    for (px, pz) in ring_pts(CX, CZ, 12, 6, 0.5): c.put(px, 3, pz, 'sculk_catalyst')
    for (px, pz) in ring_pts(CX, CZ, 19, 8, 0.4): lamp(c, int(px), int(pz), F, 4, 'polished_deepslate', 'soul_lantern[hanging=false]')
    finish('deepest_basin', c, (35, 64), (35, 34), 4)


# ============================================================ DRAUGR OVERLORD: the dragon's barrow nave, no roof
def draugr_crypt():
    X, Y, Z = 45, 28, 71; F = 2; CX = 22
    c = Canvas(X, Y, Z, seed=71); c.box(0, 0, 0, X - 1, F - 1, Z - 1, 'stone_bricks')
    def top(x, z):
        if 19 <= x <= 25 and 8 < z < 66: return 'deepslate_tiles'
        return 'mossy_stone_bricks' if noise(x, z, 3, 0.06) > 0.7 else 'stone_bricks'
    paint(c, F, top)
    rim(c, F, 'stone_bricks', 'stone_brick_slab[type=bottom]', 7, 12, 9, 2, [(3, 'mossy_stone_bricks')])
    for z in range(14, 64, 8):                                              # the arcades: pillar pairs, every fourth snapped
        for x in (10, 33):
            col(c, x - 1, z - 1, F, 5 if (z // 8) % 4 == 2 else 11, 'stone_bricks', 'polished_andesite', 'chiseled_stone_bricks' if (z // 8) % 4 != 2 else None)
    for z in (22, 38, 54):                                                  # the dragon's ribs: bone arches over the nave, one side broken away
        for a10 in range(0, 1800, 12):
            a = a10 / 10 * pi / 180; x = CX + 12 * math.cos(a); y = F + 1 + 11 * math.sin(a)
            if z == 38 and a10 > 700: continue
            c.box(round(x), round(y), z, round(x), round(y), z + 1, 'bone_block')
    c.box(CX - 5, F, 4, CX + 5, F + 2, 11, 'bone_block')                    # the skull in the north apse: jaw, teeth, brow, eyes
    c.box(CX - 4, F + 3, 4, CX + 4, F + 7, 10, 'bone_block'); c.box(CX - 3, F + 3, 11, CX + 3, F + 3, 11, 'bone_block')
    for x in range(CX - 4, CX + 5, 2): c.box(x, F + 1, 11, x, F + 2, 11, 'bone_block')
    c.box(CX - 3, F + 4, 11, CX + 3, F + 6, 11, 'bone_block'); c.box(CX - 3, F + 3, 10, CX + 3, F + 3, 10, None)
    for dx in (-3, 2): c.box(CX + dx, F + 5, 11, CX + dx + 1, F + 6, 11, 'shroomlight')
    steps(c, CX, 20, 8, F, 2, 'polished_deepslate', None)
    for x in (13, 31):
        for z in (8, 66): lamp(c, x, z, F, 3, 'stone_brick_wall', 'campfire[facing=north,lit=true]')
    finish('draugr_crypt', c, (22, 62), (22, 30), F)


# ============================================================ ABYSSAL WARDEN: the echo well, a tiered bowl
def echo_well():
    X, Y, Z = 64, 50, 64; F = 6; CX, CZ = 32, 30
    c = Canvas(X, Y, Z, seed=81); c.box(0, 0, 0, X - 1, F - 1, Z - 1, 'deepslate')
    for x in range(X):
        for z in range(Z):
            r = hyp(x - CX, z - CZ)
            t = 2 if r < 15 else 3 if r < 17.5 else 4 if r < 20 else 5
            for y in range(t + 1, F): c.put(x, y, z, None)
            if r < 15: s = 'sculk' if 6 <= r < 9 or noise(x, z, 2, 0.1) > 0.78 else 'polished_deepslate'
            elif r < 20: s = 'deepslate_tiles'
            else: s = 'sculk' if noise(x, z, 5, 0.07) > 0.75 else 'deepslate_tiles' if ((x // 5) + (z // 5)) % 2 == 0 else 'polished_deepslate'
            if 14 <= r < 15: s = 'chiseled_deepslate'
            c.put(x, t, z, s)
    rim(c, F, 'deepslate_bricks', 'deepslate_brick_slab[type=bottom]', 4, 9, 11)
    for i, (px, pz) in enumerate(ring_pts(CX, CZ, 25, 8, .39)):
        col(c, int(px) - 1, int(pz) - 1, F - 1, 12 if i % 2 == 0 else 6, 'polished_deepslate', 'deepslate_tiles', 'chiseled_deepslate' if i % 2 == 0 else None, 'soul_lantern[hanging=false]' if i % 2 == 0 else None)
    for (px, pz) in ring_pts(CX, CZ, 12.5, 12, .1): c.put(px, 3, pz, 'sculk_sensor')
    c.disc(CX, CZ, 3, 2, 'reinforced_deepslate'); c.put(CX, 3, CZ, 'sculk_catalyst')
    finish('echo_well', c, (32, 48), (32, 24), 3)


# ============================================================ DEEP MOTHER: the drowned sanctum, a pool ringed by a shore
def drowned_sanctum():
    X, Y, Z = 63, 46, 63; F = 8; C = 31
    c = Canvas(X, Y, Z, seed=91); c.box(0, 0, 0, X - 1, F - 1, Z - 1, 'prismarine_bricks')
    for x in range(X):
        for z in range(Z):
            r = hyp(x - C, z - C)
            if r < 14:
                for y in range(3, F): c.put(x, y, z, None)
                c.put(x, 2, z, 'dark_prismarine' if r < 11 else 'prismarine_bricks')
                for y in range(3, F): c.put(x, y, z, 'water')
            else:
                s = 'dark_prismarine' if 17 <= r < 18 else 'prismarine' if (x // 6 + z // 6) % 2 == 0 else 'prismarine_bricks'
                c.put(x, F - 1, z, 'prismarine_bricks' if 14 <= r < 15 else s)
    rim(c, F, 'prismarine_bricks', 'prismarine_brick_slab[type=bottom]', 4, 9, 13, 2, [(2, 'dark_prismarine')])
    for x in range(10, 60, 8):
        for z in (2, 60): c.put(x, F + 3, z, 'sea_lantern')
    for i, (px, pz) in enumerate(ring_pts(C, C, 22, 8, .39)):
        col(c, int(px) - 1, int(pz) - 1, F - 1, 14 if i % 2 == 0 else 7, 'prismarine_bricks', 'dark_prismarine', 'sea_lantern' if i % 2 == 0 else None)
    for (px, pz) in ring_pts(C, C, 13.5, 4, .78):                          # tentacle stumps rising from the pool's edge, curling in
        for k in range(10):
            c.sphere(px + (C - px) * (k / 10) * 0.35, F + k * 0.8, pz + (C - pz) * (k / 10) * 0.35, 1.3 - k * 0.08, 'dark_prismarine')
    for (x, z) in ((10, 20), (50, 22), (14, 50), (48, 52)):
        for y in range(F, F + 4): c.put(x, y, z, 'dead_brain_coral_block' if y % 2 else 'dead_tube_coral_block')
    finish('drowned_sanctum', c, (31, 50), (31, 31), F)


# ============================================================ SAND MAW: a buried hypostyle with a sand funnel
def sand_hypostyle():
    X, Y, Z = 61, 34, 61; F = 9; CX, CZ = 30, 28
    c = Canvas(X, Y, Z, seed=101)
    for x in range(X):
        for z in range(Z):
            d = max(abs(x - CX), abs(z - CZ)); t = F - 1 if d >= 13 else 2 + max(0, d - 6)
            for y in range(0, t): c.put(x, y, z, 'sandstone' if d >= 13 or y < t - 3 else 'sand')
            if d >= 13: s = 'chiseled_sandstone' if d == 13 else 'smooth_sandstone' if (x // 6 + z // 6) % 2 == 0 else 'cut_sandstone'
            else: s = 'sand'
            c.put(x, t, z, s)
    rim(c, F, 'cut_sandstone', 'cut_sandstone_slab[type=bottom]', 3, 8, 15, 2, [(2, 'smooth_red_sandstone')])
    k = 0
    for gx in range(8, 55, 10):
        for gz in range(8, 55, 10):
            if max(abs(gx - CX), abs(gz - CZ)) < 17: continue
            k += 1
            col(c, gx - 1, gz - 1, F - 1, 4 + int(hsh(gx, gz) * 10), 'sandstone', 'cut_sandstone', 'chiseled_sandstone')
    steps(c, CX, 6, 9, F - 1, 3, 'smooth_sandstone', None)                  # the king's shrine at the north
    c.box(CX - 2, F + 2, 4, CX + 2, F + 3, 8, 'chiseled_sandstone'); c.box(CX - 2, F + 4, 4, CX + 2, F + 4, 8, 'gold_block')
    for dx in (-7, 7): c.box(CX + dx, F - 1, 6, CX + dx + 1, F + 11, 7, 'cut_sandstone'); c.box(CX + dx, F + 12, 6, CX + dx + 1, F + 12, 7, 'gold_block')
    finish('sand_hypostyle', c, (30, 48), (30, 28), F)


# ============================================================ EMBER HEART: the foundry caldera, a lava moat and four bridges
def foundry_caldera():
    X, Y, Z = 63, 42, 63; F = 6; C = 31
    c = Canvas(X, Y, Z, seed=111); c.box(0, 0, 0, X - 1, F - 1, Z - 1, 'basalt[axis=y]')
    for x in range(X):
        for z in range(Z):
            r = hyp(x - C, z - C); bridge = abs(x - C) <= 2 or abs(z - C) <= 2
            if 14 <= r < 20 and not bridge:
                for y in range(3, F): c.put(x, y, z, None)
                c.put(x, 2, z, 'basalt[axis=y]')
                for y in (3, 4): c.put(x, y, z, 'lava')
                continue
            if r < 4: s = 'obsidian'
            elif r < 13.5: s = 'polished_blackstone_bricks' if (x // 4 + z // 4) % 2 == 0 else 'blackstone'
            elif r < 20: s = 'polished_blackstone'
            else: s = 'smooth_basalt' if noise(x, z, 4, 0.06) > 0.6 else 'basalt[axis=y]'
            if 13.5 <= r < 14 or 20 <= r < 20.8: s = 'chiseled_polished_blackstone'
            c.put(x, F - 1, z, s)
    steps(c, C, C, 5, F - 1, 3, 'obsidian', None)
    rim(c, F, 'blackstone_bricks', 'blackstone_slab[type=bottom]', 5, 10, 17, 2, [(3, 'magma_block')])
    for (sx, sz) in ((7, 7), (55, 7), (7, 55), (55, 55)):                  # chimney stacks with a glowing band and a lantern
        c.cyl(sx, F, sz, 4, F + 2, 'blackstone_bricks'); c.cyl(sx, F + 3, sz, 2.6, F + 15, 'polished_blackstone_bricks')
        c.cyl(sx, F + 9, sz, 3, F + 9, 'magma_block'); c.cyl(sx, F + 16, sz, 3.2, F + 16, 'chiseled_polished_blackstone'); c.put(sx, F + 17, sz, 'lantern[hanging=false]')
    for k in range(4):
        a = k * pi / 2 + pi / 4
        for t in range(-1, 2): lamp(c, int(C + 17 * math.cos(a)) + t * 0, int(C + 17 * math.sin(a)), F, 3, 'polished_blackstone_brick_wall', 'lantern[hanging=false]')
    finish('foundry_caldera', c, (31, 52), (31, 31), F - 1)


# ============================================================ TRAP CROWN: the hollow stump, open
def hollow_stump():
    X, Y, Z = 61, 40, 61; F = 2; C = 30
    c = Canvas(X, Y, Z, seed=121); c.box(0, 0, 0, X - 1, F - 1, Z - 1, 'dirt')
    def top(x, z):
        r = hyp(x - C, z - C)
        if r > 28: return 'grass_block' if noise(x, z, 3, 0.1) > 0.3 else 'moss_block'
        if r < 1.5: return 'stripped_oak_log[axis=y]'
        return 'oak_planks' if int(r / 2.5) % 2 == 0 else 'spruce_planks'
    paint(c, F, top)
    for x in range(X):                                                      # the trunk wall, torn off in a jagged crown
        for z in range(Z):
            r = hyp(x - C, z - C)
            if 27 <= r < 31:
                h = 8 + int(14 * noise(x, z, 9, 0.16)); h = min(h, 22)
                for y in range(F, F + h): c.put(x, y, z, 'dark_oak_log[axis=y]' if r < 30 else 'dark_oak_wood[axis=y]')
    for k in range(6):                                                      # root buttresses
        a = k * pi / 3 + 0.3; ax, az = C + 26 * math.cos(a), C + 26 * math.sin(a); bx, bz = C + 16 * math.cos(a), C + 16 * math.sin(a)
        for i in range(21):
            t = i / 20; c.sphere(ax + (bx - ax) * t, F + 7 * (1 - t) ** 1.5 + 0.5, az + (bz - az) * t, 1.7 - 0.6 * t, 'dark_oak_wood[axis=y]')
    for (x, z) in ((18, 40), (44, 38), (28, 14), (40, 18), (14, 22)):     # moss, azalea and a fungus cluster
        c.disc(x, z, 3, F - 1, 'moss_block'); c.put(x, F, z, 'flowering_azalea')
        for (dx, dz) in ((1, 0), (-1, 1)): c.put(x + dx, F, z + dz, 'moss_carpet')
    for (x, z) in ((10, 30), (50, 30), (30, 52)):
        for y in range(F, F + 3): c.put(x, y, z, 'mushroom_stem')
        c.box(x - 1, F + 3, z - 1, x + 1, F + 3, z + 1, 'red_mushroom_block')
    for (x, z) in ((20, 12), (42, 12), (12, 44), (48, 44)): lamp(c, x, z, F, 3, 'dark_oak_fence', 'shroomlight')
    finish('hollow_stump', c, (30, 50), (30, 20), F)


# ============================================================ SKARRN: the burned lodge, roofless
def skarrn_lodge():
    S = 61; F = 3; C = 30
    c = Canvas(S, 34, S, seed=131); c.box(0, 0, 0, S - 1, F - 1, S - 1, 'blackstone_bricks')
    def top(x, z):
        r = hyp(x - C, z - C); a = math.atan2(z - C, x - C)
        if r > 28: return 'coarse_dirt' if noise(x, z, 2, 0.1) > 0.5 else 'podzol'
        if 7 <= r < 8 or 19 <= r < 20: return 'coal_block'
        if 8 <= r < 19 and abs(math.sin(4 * a)) * r < 0.9: return 'blackstone'
        return 'polished_blackstone_bricks'
    paint(c, F, top)
    for i, (px, pz) in enumerate(ring_pts(C, C, 26, 16, .1)):             # the charred posts, ragged; low wall stubs between
        h = 4 + int(7 * hsh(i, 3))
        for y in range(F, F + h): c.put(px, y, pz, 'stripped_dark_oak_log[axis=y]' if y < F + h - 1 else 'dark_oak_log[axis=y]')
    for x in range(S):
        for z in range(S):
            r = hyp(x - C, z - C)
            if 26 <= r < 28 and not (abs(x - C) <= 2 or abs(z - C) <= 2):
                for y in range(F, F + 1 + int(3 * noise(x, z, 5, 0.2))): c.put(x, y, z, 'dark_oak_planks' if hsh(x, z) < 0.7 else 'blackstone')
            if 23 <= r < 25.5 and not (abs(x - C) <= 2 or abs(z - C) <= 2):
                dx, dz = x - C, z - C
                if hsh(x, z, 1) < 0.85: c.put(x, F, z, stair('dark_oak', 'east' if abs(dx) >= abs(dz) and dx < 0 else 'west' if abs(dx) >= abs(dz) else 'north' if dz > 0 else 'south'))
    steps(c, C, 7, 10, F - 1, 3, 'polished_blackstone_bricks', None)       # the hunter's seat and its antlers
    c.box(C - 1, F + 2, 5, C + 1, F + 2, 6, 'dark_oak_planks'); c.box(C - 1, F + 3, 5, C + 1, F + 5, 5, 'dark_oak_planks')
    for sgn in (-1, 1):
        for k in range(6): c.put(C + sgn * (2 + k // 2), F + 6 + k, 5, 'bone_block')
        c.put(C + sgn * 3, F + 9, 5, 'bone_block'); c.put(C + sgn * 4, F + 10, 5, 'bone_block')
    c.put(C, F, C, 'campfire[facing=north,lit=true]'); c.disc(C, C, 2, F - 1, 'coal_block'); c.put(C, F - 1, C, 'netherrack'); c.put(C, F, C, 'fire')
    for (x, z, ax) in ((18, 20, 'x'), (40, 38, 'z'), (24, 40, 'x')):        # fallen rafters
        for i in range(7): c.put(x + (i if ax == 'x' else 0), F, z + (i if ax == 'z' else 0), 'dark_oak_log[axis=%s]' % ax)
    finish('skarrn_lodge', c, (30, 46), (30, 18), F)


ALL = dict(copper_hall=copper_hall, marble_forge=marble_forge, agony_court=agony_court, deepest_basin=deepest_basin, draugr_crypt=draugr_crypt, echo_well=echo_well,
           drowned_sanctum=drowned_sanctum, sand_hypostyle=sand_hypostyle, foundry_caldera=foundry_caldera, hollow_stump=hollow_stump, skarrn_lodge=skarrn_lodge)
if __name__ == '__main__':
    for n, f in ALL.items():
        if len(sys.argv) < 2 or n in sys.argv[1:]: f()
