"""Sand Maw: the Buried Hypostyle. Deep Mother: the Drowned Sanctum. (docs/delve/ARENA_DESIGNS.md)"""
from kit import *


def sand_hypostyle():
    S, C = 61, 30
    SAND, TER, FL = 11, 14, 15                                     # sand surface, terrace top block, first air over the terrace
    c = Canvas(S, 40, S)
    m = lambda x, z: max(abs(x - C), abs(z - C))

    def top(x, z):                                                 # first air level at (x,z)
        k = m(x, z)
        return SAND + 1 if k <= 17 else 12 + (k - 18) if k <= 19 else FL

    def inside(x, y, z):
        k = m(x, z)
        return k <= 25 and y >= top(x, z) and y <= 33

    def mat(x, y, z):
        if y <= 2: return 'sandstone'
        if y <= SAND and m(x, z) <= 17: return 'sand'
        if y == 19 + 6 and m(x, z) >= 25: return 'gold_block'
        if y in (19, 26): return 'chiseled_sandstone'
        return 'cut_sandstone' if y < 20 else 'sandstone'
    cells = build(c, mat, inside)
    for x in range(S):
        for z in range(S):
            k = m(x, z)
            if k > 25: continue
            if k <= 17: continue
            st = 'smooth_sandstone'
            if k in (18, 19): continue
            if k == 20: st = 'chiseled_sandstone'
            elif k >= 24: st = 'cut_sandstone'
            elif (x + z) % 4 == 0 and k in (22, 23): st = 'cut_sandstone'
            c.put(x, TER - 0, z, st) if False else c.put(x, FL - 1, z, st)
    for x in range(S):                                              # steps down from the terrace into the sand
        for z in range(S):
            k = m(x, z)
            if k in (18, 19):
                f = out_facing(x - C, z - C)
                c.put(x, top(x, z) - 1, z, stair('sandstone', f))
                for y in range(top(x, z) - 2, SAND, -1): c.put(x, y, z, 'cut_sandstone')
    # the coffered ceiling: a 5x5 recess every eight blocks, a lamp in each
    for i in range(6):
        for j in range(6):
            x0, z0 = 7 + 8 * i, 7 + 8 * j
            if m(x0 + 2, z0 + 2) > 23: continue
            c.box(x0, 34, z0, x0 + 4, 35, z0 + 4, None)
            c.box(x0, 35, z0, x0 + 4, 35, z0 + 4, 'cut_sandstone'); c.put(x0 + 2, 35, z0 + 2, 'glowstone')
    # the colonnade: tall square piers on the terrace's inner edge, each with a capital, a base and a brazier at its foot
    for k in range(-21, 22, 7):
        for (px, pz) in ((C + k, C - 21), (C + k, C + 21), (C - 21, C + k), (C + 21, C + k)):
            if m(px, pz) != 21: continue
            c.box(px - 1, FL, pz - 1, px + 1, FL + 18, pz + 1, 'sandstone')
            c.box(px - 2, FL, pz - 2, px + 2, FL, pz + 2, 'cut_sandstone'); c.box(px - 2, FL + 18, pz - 2, px + 2, FL + 19, pz + 2, 'chiseled_sandstone')
            for y in (FL + 5, FL + 11): c.box(px - 1, y, pz - 1, px + 1, y, pz + 1, 'chiseled_sandstone')
    for px, pz in ((C - 17, C - 17), (C + 17, C - 17), (C - 17, C + 17), (C + 17, C + 17)):   # obelisks at the pit's corners
        for h in range(14):
            r = 2 if h < 9 else 1
            c.box(px - r // 2 - (0 if r == 2 else 0), FL + h, pz - r // 2, px + (r // 2), FL + h, pz + (r // 2), 'sandstone') if False else c.box(px - 1 + (h >= 9), FL + h, pz - 1 + (h >= 9), px + 1 - (h >= 9), FL + h, pz + 1 - (h >= 9), 'cut_sandstone')
        c.put(px, FL + 14, pz, 'gold_block')
    # the king's shrine at the north: a raised dais, the sarcophagus, braziers either side
    for k in range(3): c.box(C - 7 + k, FL, 5 + k, C + 7 - k, FL + k, 8 + k, 'cut_sandstone' if k != 1 else 'chiseled_sandstone')
    c.box(C - 3, FL + 3, 6, C + 3, FL + 3, 7, 'sandstone'); c.box(C - 3, FL + 4, 6, C + 3, FL + 4, 7, slab('sandstone')); c.box(C - 3, FL + 3, 6, C + 3, FL + 3, 6, 'gold_block')
    for bx in (C - 9, C + 9):
        c.box(bx, FL, 7, bx, FL + 2, 7, 'chiseled_sandstone'); c.put(bx, FL + 3, 7, 'campfire[lit=true]')
    # what the Maw ate: rib arcs breaking the sand in the pit
    for ax in (C - 9, C + 9):
        for t in range(0, 15):
            z = C - 2 + t; y = SAND + 1 + int(5 * sin(t / 14 * pi))
            c.put(ax, y, z, 'bone_block')
    finish('sand_hypostyle', c, (C, 50), (C, 30), SAND + 1)


def drowned_sanctum():
    S, F, C = 63, 16, 31
    c = Canvas(S, 48, S)

    def oct(x, z, r):
        dx, dz = abs(x - C), abs(z - C)
        return max(dx, dz) <= r and dx + dz <= int(r * 1.5)

    def R(y):
        return 29 if y <= F + 9 else 29 - ((y - F - 9) // 2) * 3

    def inside(x, y, z):
        return y >= F and R(y) > 1 and oct(x, z, R(y))

    def mat(x, y, z):
        return 'dark_prismarine' if y >= F and (y - F) % 8 == 0 else 'prismarine_bricks'
    cells = build(c, mat, inside)
    smooth(c, cells, 'prismarine_brick', F + 9)
    for x in range(S):                                              # floor: concentric octagon rings, the pool 15 across and 14 deep in the middle
        for z in range(S):
            if not oct(x, z, 29): continue
            k = 0
            while not oct(x, z, 29 - 2 * k - 1): k += 1
            st = 'dark_prismarine' if k % 2 == 0 else 'prismarine_bricks'
            if oct(x, z, 7):
                for y in range(F - 14, F): c.put(x, y, z, 'water')
                c.put(x, F - 15, z, 'dark_prismarine')
            elif oct(x, z, 8):
                c.put(x, F - 1, z, 'chiseled_stone_bricks') if False else c.put(x, F - 1, z, 'prismarine_bricks')
                for y in range(F - 14, F - 1): c.put(x, y, z, 'prismarine_bricks')
            elif oct(x, z, 9): c.put(x, F - 1, z, 'dark_prismarine')
            else: c.put(x, F - 1, z, st)
    spots = [(C + 20, C + 20), (C - 20, C + 20), (C + 20, C - 20), (C - 20, C - 20), (C, C + 25), (C, C - 25), (C + 25, C), (C - 25, C)]
    for x, z in spots:                                              # eight banded columns on plinths, capitals carrying the vault
        c.box(x - 1, F, z - 1, x + 1, F + 11, z + 1, 'prismarine_bricks')
        for y in (F + 3, F + 8): c.box(x - 1, y, z - 1, x + 1, y, z + 1, 'dark_prismarine')
        c.box(x - 2, F, z - 2, x + 2, F, z + 2, 'dark_prismarine'); c.box(x - 2, F + 11, z - 2, x + 2, F + 11, z + 2, 'prismarine_bricks')
        c.put(x, F + 12, z, 'sea_lantern')
    for y in range(F + 10, F + 28, 2):                              # a ring of sea lanterns on every step of the vault
        r = R(y)
        if r < 6: break
        for x in range(S):
            for z in range(S):
                if oct(x, z, r) and not oct(x, z, r - 1) and (x + z) % 5 == 0 and c.get(x, y, z) is None:
                    c.put(x, y, z, 'sea_lantern')
    # the Mother's arms hang from the vault into the pool: six curved tentacles of dark prismarine, suckers in bright
    for k in range(6):
        a = 2 * pi * k / 6 + .3
        pts = []
        for t in range(0, 41):
            u = t / 40
            r = 17 - 11 * u + 5 * sin(u * pi)
            y = F + 24 - 38 * u - 3 * sin(u * 3 * pi) * (1 - u)
            aa = a + 0.5 * u * (1 if k % 2 else -1)
            pts.append((C + r * cos(aa), y, C + r * sin(aa), 1.7 - 1.0 * u))
        for (x, y, z, rad) in pts:
            if y > F + 2 or oct(int(x), int(z), 7): c.sphere(x, y, z, rad, 'dark_prismarine')
        for (x, y, z, rad) in pts[8::4]:
            if y > F + 2 or oct(int(x), int(z), 7): c.put(x, y - rad - .5, z, 'prismarine_bricks')
    for x, z in ring_pts(C, C, 4, 6, 0.2):
        for y in range(F - 13, F - 8): c.put(x, y, z, 'kelp_plant') if False else None
    finish('drowned_sanctum', c, (C, 50), (C, C), F)
