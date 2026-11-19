"""Draugr Overlord: the Dragon's Barrow. Ice Colossus: the Glacier Cathedral. (docs/delve/ARENA_DESIGNS.md)"""
from kit import *


def draugr_barrow():
    X, Y, Z, F, CX = 45, 32, 77, 3, 22
    c = Canvas(X, Y, Z)
    P = [12 + 8 * k for k in range(8)]                              # pillar rows: 12 .. 68
    BAYS = [p + 4 for p in P[:-1]]                                  # opening centres

    def hw(y):
        return 2.5 if y <= F + 5 else max(0.0, 2.5 * (1 - ((y - F - 5) / 7) ** 1.5))

    def inside(x, y, z):
        if y < F or not (4 <= z <= 72): return False
        if 11 <= x <= 33 and (y <= F + 9 or (x - CX) ** 2 + (y - F - 9) ** 2 <= 11.5 ** 2): return True
        if (4 <= x <= 8 or 36 <= x <= 40) and y <= F + 9: return True
        if x in (9, 10, 34, 35) and y <= F + 11:                       # the arcade: pointed openings between the pillars
            return any(abs(z - zc) <= hw(y) for zc in BAYS)
        return False

    def mat(x, y, z):
        return 'deepslate_bricks' if y <= F + 1 else 'stone_bricks'
    cells = build(c, mat, inside)
    smooth(c, cells, 'stone_brick', F + 9)
    for x in range(3, 42):                                         # floors: the nave's runner, tiled aisles
        for z in range(4, 73):
            st = 'polished_deepslate'
            if 20 <= x <= 24: st = 'polished_blackstone'
            if x in (19, 25): st = 'deepslate_tiles'
            if x < 10 or x > 34: st = 'deepslate_tiles'
            c.put(x, F - 1, z, st)
    for p in P:                                                    # dragon ribs: a bone arch over the nave at every pillar row
        for x in range(11, 34):
            for y in range(F + 9, F + 22):
                r = hyp(x - CX, y - F - 9)
                if 10.1 <= r <= 11.6: c.put(x, y, p, 'bone_block')
        for sx in (11, 33):                                         # the rib's foot, an engaged column with a soul lantern on top
            for y in range(F, F + 4): c.put(sx, y, p, 'stone_brick_wall')
            c.put(sx, F + 4, p, 'soul_lantern[hanging=false]')
    for z in range(6, 71):                                         # the spine along the crown
        if z % 4 < 2:
            for x in (21, 22, 23): c.put(x, F + 20, z, 'bone_block')
        if z % 8 == 4: c.put(22, F + 19, z, 'bone_block')
    for zc in BAYS:                                                 # soul chandeliers from the crown
        for y in range(F + 16, F + 20): c.put(22, y, zc, 'chain[axis=y]')
        c.put(22, F + 15, zc, 'soul_lantern[hanging=true]')
        # the aisle chapel behind each opening: a sarcophagus and candles
        for sx in (5, 37):
            c.box(sx, F, zc - 2, sx + 2, F, zc + 2, 'chiseled_stone_bricks')
            c.box(sx, F + 1, zc - 2, sx + 2, F + 1, zc + 2, slab('stone_brick'))
            c.put(sx + 1, F + 2, zc, 'candle[candles=3,lit=true]')
            c.put(sx + (3 if sx == 5 else -1), F, zc, 'soul_lantern[hanging=false]') if False else None
    # the dragon's skull in the north apse, jaws open, eyes of soul light
    for y in range(F + 3, F + 11): c.box(13, y, 4, 31, y, 13, 'bone_block')
    c.box(15, F + 11, 4, 29, F + 12, 12, 'bone_block'); c.box(17, F + 13, 4, 27, F + 13, 10, 'bone_block')
    c.box(14, F + 9, 14, 30, F + 10, 14, 'bone_block')                 # the brow
    for ex in (16, 26):
        c.box(ex, F + 6, 13, ex + 2, F + 8, 14, None); c.box(ex, F + 6, 12, ex + 2, F + 8, 12, 'sea_lantern')
        c.box(ex, F + 6, 14, ex + 2, F + 8, 14, 'light_blue_stained_glass')
    c.box(18, F + 4, 14, 26, F + 9, 22, 'bone_block')                    # the snout, nostrils at its tip
    for nx in (20, 24): c.put(nx, F + 8, 22, None)
    for tx in (18, 20, 22, 24, 26):                                 # upper teeth
        for tz in (15, 17, 19, 21):
            c.put(tx, F + 3, tz, 'bone_block'); c.put(tx, F + 2, tz, 'bone_block') if tz in (15, 21) or tx in (18, 26) else None
    c.box(17, F, 12, 27, F, 21, 'bone_block')                          # the lower jaw
    for tx in (18, 26):
        for tz in (14, 17, 20): c.put(tx, F + 1, tz, 'bone_block')
    for s, hx in ((-1, 14), (1, 30)):                                  # swept horns
        for t in range(0, 9): c.put(hx + s * t * 0.55, F + 12 + t, 6 - t * 0.12, 'bone_block')
    # the Overlord's dais before the skull: three steps and a throne back
    for k in range(3):
        c.box(13 + k, F, 28 - 2 * k - 1, 31 - k, F + k, 28 - 2 * k, 'deepslate_tiles' if k % 2 == 0 else 'polished_deepslate')
        c.box(13 + k, F + k, 28 - 2 * k - 1, 31 - k, F + k, 28 - 2 * k - 1, stair('polished_deepslate', 'north')) if False else None
    c.box(20, F + 3, 22, 24, F + 7, 22, 'polished_deepslate'); c.box(19, F + 3, 22, 19, F + 9, 22, 'polished_deepslate'); c.box(25, F + 3, 22, 25, F + 9, 22, 'polished_deepslate')
    # the gate in the south wall: an iron portcullis in a stone frame
    c.box(18, F, 72, 26, F + 6, 72, 'iron_bars')
    for gx in (17, 27):
        c.box(gx, F, 72, gx, F + 8, 73, 'chiseled_stone_bricks'); c.put(gx, F + 9, 71, 'soul_lantern[hanging=false]') if False else None
    finish('draugr_crypt', c, (22, 64), (22, 36), F)


def glacier_cathedral():
    X, Y, Z, F, CX = 47, 38, 79, 3, 23

    def half(y):
        if y <= F + 8: return 18
        h = (y - F - 8) / 24
        return 18 * (1 - h ** 1.7) if h < 1 else -1

    def inside(x, y, z):
        return y >= F and 4 <= z <= 74 and abs(x - CX) <= half(y)

    def mat(x, y, z):
        return 'blue_ice' if y > 0 and y % 8 == 0 else 'packed_ice'
    c = Canvas(X, Y, Z)
    cells = build(c, mat, inside)
    smooth(c, cells, 'packed_ice', F + 8)
    for x in range(5, 42):                                         # floor: snow in a grid of packed ice, the frozen river down the middle
        for z in range(4, 75):
            st = 'snow_block'
            if (x - 5) % 9 == 0 or (z - 4) % 9 == 0: st = 'packed_ice'
            if 21 <= x <= 25: st = 'blue_ice'
            if x in (20, 26): st = 'packed_ice'
            c.put(x, F - 1, z, st)
    for k in range(4, 0, -1):                                      # a compass rose in the crossing of the grid
        c.cyl(CX, F - 1, 39, 2 * k + 1, F - 1, 'blue_ice' if k % 2 else 'packed_ice')
    cols = list(range(10, 71, 10))
    for z in cols:
        for sx in (8, 38):
            pillar(c, sx, z, 1.6, F, F + 8, 'packed_ice'); c.cyl(sx, F + 7, z, 2.6, F + 8, 'blue_ice'); c.cyl(sx, F, z, 2.5, F, 'blue_ice')
        for y in range(F + 9, F + 32):                              # ribs up the vault
            h = half(y)
            if h > 0:
                for s in (-1, 1): c.put(CX + s * (h - .3), y, z, 'blue_ice')
        for sx in (5, 41):                                          # a lit clerestory slit beside each column
            for y in range(F + 4, F + 8): c.put(sx, y, z + 5, 'light_blue_stained_glass') if sx == 5 else c.put(sx, y, z + 5, 'light_blue_stained_glass')
            for y in range(F + 4, F + 8): c.put(sx - 1 if sx == 5 else sx + 1, y, z + 5, 'sea_lantern')
        for k in range(3):                                          # icicle fringe at the springing
            for s in (-1, 1): c.put(CX + s * 16.5, F + 9 - k, z + 5, 'ice')
    for z in (22, 40, 58):                                          # chandeliers of ice and light hang over the aisle
        top = F + 28
        for y in range(F + 17, top): c.put(CX, y, z, 'chain[axis=y]')
        c.put(CX, F + 16, z, 'sea_lantern'); c.cyl(CX, F + 15, z, 2, F + 15, 'packed_ice')
        for dx, dz in ((2, 0), (-2, 0), (0, 2), (0, -2)):
            c.put(CX + dx, F + 14, z + dz, 'ice'); c.put(CX + dx, F + 13, z + dz, 'ice')
    # frozen warriors between the columns, spears in hand
    for z in (15, 25, 55, 65):
        for sx, face in ((7, 1), (39, -1)):
            c.box(sx, F, z, sx + 1, F + 2, z + 1, 'packed_ice')           # legs
            c.box(sx, F + 3, z, sx + 1, F + 5, z + 1, 'blue_ice')          # body
            c.box(sx, F + 6, z, sx + 1, F + 6, z + 1, 'snow_block')        # head
            c.box(sx + face * 2, F, z, sx + face * 2, F + 9, z, 'ice')     # the spear
            c.put(sx + face * 2, F + 10, z, 'blue_ice')
    # the throne apse: three steps, the seat, and a fan of spires with light between them
    for k in range(3):
        c.box(12 + k * 2, F, 6, 34 - k * 2, F + k, 10 - k * 2, 'packed_ice' if k % 2 == 0 else 'snow_block')
    c.box(21, F + 3, 6, 25, F + 4, 6, 'blue_ice'); c.box(21, F + 3, 5, 25, F + 8, 5, 'blue_ice')
    for i in range(-5, 6):
        h = 22 - abs(i) * 2
        c.box(CX + i * 2, F, 4, CX + i * 2, F + h, 4, 'blue_ice')
        if i % 2 == 0: c.box(CX + i * 2, F + 3, 5, CX + i * 2, F + h - 6, 5, 'packed_ice')
        else: c.box(CX + i * 2, F, 4, CX + i * 2, F + 2, 4, 'sea_lantern')
    for sx in (14, 32): c.box(sx, F, 70, sx + 2, F + 16, 72, 'packed_ice'); c.box(sx, F + 16, 70, sx + 2, F + 16, 72, 'blue_ice')
    finish('glacier_cathedral', c, (CX, 64), (CX, 26), F)
