"""Ember Heart: the Foundry Caldera. Trap Crown: the Hollow Stump. Skarrn: the Burned Lodge. Tide Sourcer: the Drowned Reliquary."""
from kit import *


def foundry_caldera():
    S, F, C = 63, 4, 31
    c = Canvas(S, 44, S)

    def tier(r):
        if r <= 22: return 0
        return 2 + 2 * int((r - 22) // 2) if r <= 30 else 99

    def R(y):
        return 30 if y <= F + 12 else 30 - (y - F - 12) * 1.4

    def inside(x, y, z):
        r = hyp(x - C, z - C)
        return y >= F + tier(r) and r <= R(y)

    def mat(x, y, z):
        if y < F: return 'blackstone'
        if y >= F + 12: return 'obsidian' if (y - F) % 6 == 0 else 'basalt'
        return 'blackstone_bricks' if (y - F) % 2 == 0 else 'polished_blackstone_bricks'
    cells = build(c, mat, inside)
    smooth(c, cells, 'blackstone', F + 12)
    bridge = lambda x, z: abs(x - C) <= 2 or abs(z - C) <= 2
    for x in range(S):
        for z in range(S):
            r = hyp(x - C, z - C)
            if r > 30: continue
            h = tier(r)
            st = 'smooth_basalt'
            if r <= 6: st = 'obsidian'
            elif r <= 7.2: st = 'magma_block'
            elif 9 <= r < 10: st = 'crying_obsidian'
            if h:
                st = 'polished_blackstone_bricks'
                f = out_facing(x - C, z - C)
                if int(r - 22) % 2 == 0: st = stair('blackstone', f)           # seating: the first row of each tread is a stair
            c.put(x, F + h - 1, z, st)
            if 16 <= r < 18.5 and not bridge(x, z):                    # the lava moat
                c.put(x, F - 1, z, 'lava'); c.put(x, F - 2, z, 'lava'); c.put(x, F - 3, z, 'blackstone')
            if (15.4 <= r < 16 or 18.5 <= r < 19.1) and not bridge(x, z): c.put(x, F - 1, z, 'polished_blackstone')
            if bridge(x, z) and 15.5 <= r < 19:                         # bridges: basalt deck, rails of blackstone wall
                c.put(x, F - 1, z, 'basalt')
                if abs(abs(x - C) - 3) == 0 or abs(abs(z - C) - 3) == 0:
                    if (abs(x - C) <= 3 and abs(z - C) <= 3) is False: c.put(x, F, z, 'blackstone_wall')
    for k in range(4):                                                  # the heart's crown: four obsidian spikes on the dais
        a = pi / 4 + k * pi / 2
        for h in range(5): c.put(C + 6 * cos(a), F + h, C + 6 * sin(a), 'obsidian' if h < 4 else 'crying_obsidian')
    for k in range(4):                                                  # chimney stacks in the wall at the diagonals, a magma ring at each head
        a = pi / 4 + k * pi / 2
        px, pz = C + 27 * cos(a), C + 27 * sin(a)
        c.box(int(px) - 2, F, int(pz) - 2, int(px) + 2, F + 26, int(pz) + 2, 'blackstone_bricks')
        for y in range(F + 6, F + 26, 6): c.box(int(px) - 2, y, int(pz) - 2, int(px) + 2, y, int(pz) + 2, 'magma_block')
    for k in range(16):                                                 # shroomlight in the risers of tiers two and three
        a = 2 * pi * k / 16
        for rr, h in ((24.5, 3), (26.5, 5)): c.put(C + rr * cos(a), F + h - 1, C + rr * sin(a), 'shroomlight')
    for k in range(8):                                                  # obsidian ribs up the cone
        a = 2 * pi * k / 8 + .2
        for y in range(F + 12, F + 36):
            r = R(y) - .6
            if r > 1: c.put(C + r * cos(a), y, C + r * sin(a), 'obsidian')
    for t in range(60):
        a = 2 * pi * t / 60; r = R(F + 30) - 1
        c.put(C + r * cos(a), F + 30, C + r * sin(a), 'magma_block')
    finish('foundry_caldera', c, (C, 52), (C, C), F)


def hollow_stump():
    S, F, C = 61, 3, 30
    c = Canvas(S, 42, S)
    R = lambda y: 27 if y <= F + 15 else 27 * sqrt(max(0.0, 1 - ((y - F - 15) / 14) ** 2))

    def inside(x, y, z):
        return y >= F and hyp(x - C, z - C) <= R(y)

    def mat(x, y, z):
        r = hyp(x - C, z - C)
        if y < F: return 'mud'
        return 'mangrove_log[axis=y]' if y <= F + 15 and r < 30.5 else 'mangrove_planks'
    cells = build(c, mat, inside)
    smooth(c, cells, 'mangrove_planks', F + 15)
    for x in range(S):                                              # the floor is the tree's cross-section: growth rings, two blocks each, with two cracks
        for z in range(S):
            r = hyp(x - C, z - C)
            if r > 27: continue
            k = int(r // 2)
            st = 'stripped_mangrove_log[axis=y]' if k % 2 == 0 else 'mangrove_planks'
            a = math.atan2(z - C, x - C)
            if r > 4 and (abs(sin(a - .5)) < .05 or abs(sin(a + 1.9)) < .05): st = 'mud'
            if r <= 2: st = 'mangrove_log[axis=y]'
            c.put(x, F - 1, z, st)
    for k, (px, pz) in enumerate(ring_pts(C, C, 13, 3, pi / 2 + .6)):   # three rotted holes holding black water
        for x in range(S):
            for z in range(S):
                r = hyp(x - px, z - pz)
                if r <= 4.2:
                    c.put(x, F - 1, z, 'water'); c.put(x, F - 2, z, 'water'); c.put(x, F - 3, z, 'mud')
                elif r <= 5.2: c.put(x, F - 1, z, 'mud_bricks')
        for t in range(3): c.put(px + 2 * cos(t * 2.1), F, pz + 2 * sin(t * 2.1), 'lily_pad')
    for k in range(12):                                             # radial beams on the vault
        a = 2 * pi * k / 12
        for y in range(F + 15, F + 30):
            r = R(y) - .5
            if r > 4: c.put(C + r * cos(a), y, C + r * sin(a), 'mangrove_log[axis=y]')
    for x in range(S):                                              # the canopy eye
        for z in range(S):
            r = hyp(x - C, z - C)
            if r <= 3.6 and c.get(x, F + 29, z) is not None:
                c.put(x, F + 29, z, 'moss_block'); c.put(x, F + 30, z, 'azalea_leaves[persistent=true]')
    for k in range(10):                                             # ten great roots buttressing the wall
        a = 2 * pi * k / 10 + .15
        for t in range(0, 21):
            u = t / 20
            r = 26.5 - 5.5 * u ** 1.6; y = F + 11 - 12 * u
            c.sphere(C + r * cos(a), y, C + r * sin(a), 1.7 - .5 * u, 'mangrove_roots')
    for px, pz in ring_pts(C, C, 22, 5, .55):                       # bone nests between the roots
        c.box(int(px) - 1, F, int(pz) - 1, int(px) + 1, F, int(pz) + 1, 'bone_block'); c.put(px, F + 1, pz, 'bone_block'); c.put(px + 1, F + 1, pz, 'skeleton_skull[rotation=4]')
    for px, pz in ring_pts(C, C, 15, 6, .3):                        # lanterns on chains
        top = int(F + 15 + 14 * sqrt(1 - (15 / 27) ** 2)) - 1
        for y in range(top - 4, top): c.put(px, y, pz, 'chain[axis=y]')
        c.put(px, top - 5, pz, 'lantern[hanging=true]')
    finish('hollow_stump', c, (C, 50), (C, 20), F)


def skarrn_lodge():
    S, F, C = 61, 3, 30
    c = Canvas(S, 36, S)
    R = lambda y: 27 if y <= F + 9 else 27 - (y - F - 9) * 1.25

    def inside(x, y, z):
        return y >= F and hyp(x - C, z - C) <= R(y)

    def mat(x, y, z):
        if y < F: return 'blackstone_bricks'
        r = hyp(x - C, z - C)
        return 'dark_oak_log[axis=y]' if y <= F + 9 and r < 30.5 else 'dark_oak_planks'
    cells = build(c, mat, inside)
    smooth(c, cells, 'dark_oak', F + 9)
    for x in range(S):
        for z in range(S):
            r = hyp(x - C, z - C)
            if r > 27: continue
            st = 'polished_blackstone_bricks'
            if 7 <= r < 8 or 19 <= r < 20: st = 'coal_block'
            a = math.atan2(z - C, x - C)
            if 8 <= r < 19 and abs(sin(4 * a)) < .08: st = 'blackstone'
            c.put(x, F - 1, z, st)
            if 24 <= r < 26.5 and not (abs(x - C) <= 2 or abs(z - C) <= 2):           # a bench ring against the wall, gaps at the four doors
                dx, dz = x - C, z - C
                c.put(x, F, z, stair('dark_oak', out_facing(dx, dz)))
    for x in range(S):
        for z in range(S):
            if 26 <= hyp(x - C, z - C) <= 27.5:
                for y in (F, F + 1): c.put(x, y, z, 'blackstone_bricks')
    for px, pz in ring_pts(C, C, 26, 16, .1):
        for y in range(F, F + 10): c.put(px, y, pz, 'stripped_dark_oak_log[axis=y]')
    for k in range(16):                                             # roof ribs and two ring beams
        a = 2 * pi * k / 16 + .1
        for y in range(F + 10, F + 31):
            r = R(y) - 1
            if r > 1.5: c.put(C + r * cos(a), y, C + r * sin(a), 'stripped_dark_oak_log[axis=y]')
    for y in (F + 14, F + 21):
        for t in range(240):
            a = 2 * pi * t / 240; r = R(y) - 1
            c.put(C + r * cos(a), y, C + r * sin(a), 'dark_oak_log[axis=y]')
    # the hunter's seat: a stepped dais at the north, a throne of dark oak backed by an antler fan of ice
    for k in range(3):
        for x in range(S):
            for z in range(S):
                if hyp(x - C, z - (C - 27)) <= 12 - 2.5 * k and hyp(x - C, z - C) <= 26.5: c.put(x, F + k, z, 'dark_oak_planks' if k != 1 else 'stripped_dark_oak_log[axis=y]')
    c.box(C - 1, F + 3, 6, C + 1, F + 3, 7, 'dark_oak_planks'); c.box(C - 1, F + 4, 6, C + 1, F + 7, 6, 'dark_oak_planks')
    for s in (-1, 1):
        for t in range(0, 7):
            c.put(C + s * (2 + t * 0.9), F + 8 + t, 5, 'blue_ice'); c.put(C + s * (2 + t * 0.9) + s, F + 8 + t, 5, 'blue_ice') if t % 2 == 0 else None
    for k in range(8):                                              # antler trophies on the wall
        a = 2 * pi * (k + .5) / 8 + .1
        x, z = C + 25.5 * cos(a), C + 25.5 * sin(a)
        if hyp(x - C, z - (C - 27)) < 12: continue
        c.put(x, F + 5, z, 'bone_block'); c.put(x, F + 6, z, 'bone_block')
        for s in (-1, 1):
            for t in range(1, 5): c.put(x + s * t * 0.9 * -sin(a) - t * .35 * cos(a), F + 6 + t, z + s * t * 0.9 * cos(a) - t * .35 * sin(a), 'blue_ice')
    for px, pz in ring_pts(C, C, 15, 4, pi / 4):                    # four firepits with chain lanterns, three antler wheels
        c.cyl(px, F, pz, 2.2, F, 'blackstone_bricks'); c.cyl(px, F, pz, 1.2, F, None); c.put(px, F, pz, 'soul_campfire[lit=true]')
        top = int(F + 9 + (27 - 15) / 1.25) - 1
        for y in range(F + 6, top): c.put(px, y, pz, 'chain[axis=y]')
        c.put(px, F + 5, pz, 'soul_lantern[hanging=true]')
    for px, pz in ring_pts(C, C, 11, 3, pi / 2):
        top = int(F + 9 + (27 - 11) / 1.25) - 1
        for y in range(F + 13, top): c.put(px, y, pz, 'chain[axis=y]')
        for t in range(24): c.put(px + 3 * cos(t / 24 * 2 * pi), F + 12, pz + 3 * sin(t / 24 * 2 * pi), 'dark_oak_fence')
        for t in range(6): c.put(px + 3 * cos(t / 6 * 2 * pi), F + 11, pz + 3 * sin(t / 6 * 2 * pi), 'soul_lantern[hanging=true]')
    finish('skarrn_lodge', c, (C, 48), (C, 22), F)


def reliquary():
    S, F, C = 71, 3, 35
    c = Canvas(S, 36, S)

    def arm(x, y, z):
        if not (4 <= x <= 66 and 4 <= z <= 66): return False
        for on, d in ((abs(x - C) <= 10, abs(x - C)), (abs(z - C) <= 10, abs(z - C))):
            if on and (y <= F + 5 or d * d + (y - F - 5) ** 2 <= 10.5 ** 2): return True
        return False

    def inside(x, y, z):
        return y >= F and (arm(x, y, z) or (x - C) ** 2 + (z - C) ** 2 + (y - F - 5) ** 2 <= 15 ** 2)

    def mat(x, y, z):
        return 'dark_prismarine' if y >= F and (y - F) % 6 == 0 else 'deepslate_bricks'
    cells = build(c, mat, inside)
    smooth(c, cells, 'deepslate_brick', F + 5)
    for x in range(S):
        for z in range(S):
            if not inside(x, F, z): continue
            st = 'polished_blackstone_bricks'
            dx, dz = x - C, z - C
            if dx == 0 or dz == 0: st = 'sculk'
            if abs(dx) == abs(dz) and hyp(dx, dz) < 15: st = 'crying_obsidian'
            c.put(x, F - 1, z, st)
    c.cyl(C, F, C, 6.5, F, 'deepslate_tiles'); c.cyl(C, F, C, 4.5, F, 'crying_obsidian')
    for px, pz in ring_pts(C, C, 13.5, 8, pi / 8):                  # eight pillars round the crossing, capitals and plinths
        px, pz = int(px), int(pz)
        c.box(px - 1, F, pz - 1, px, F + 12, pz, 'deepslate_bricks'); c.box(px - 1, F + 6, pz - 1, px, F + 6, pz, 'dark_prismarine')
        c.box(px - 2, F, pz - 2, px + 1, F, pz + 1, 'polished_deepslate'); c.put(px, F + 13, pz, 'soul_lantern[hanging=false]')
    for (fx, fz) in ((C, 7), (C, 63), (7, C), (63, C)):             # the titan's fangs
        for i in range(12):
            c.cyl(fx, F + i, fz, max(2.8 * (1 - i / 12), .4), F + i, 'bone_block')
    for ax in ('z', 'x'):                                            # glowing windows at the arms' ends, tall and pointed, cyan glass over sea lanterns
        for sgn in (-1, 1):
            for dx in range(-3, 4):
                for y in range(F + 3, F + 12):
                    if abs(dx) <= 3 * (1 - ((y - F - 3) / 9) ** 2.2):
                        if ax == 'z': c.put(C + dx, y, C + sgn * 31 if False else (4 if sgn < 0 else 66), 'cyan_stained_glass'); c.put(C + dx, y, 3 if sgn < 0 else 67, 'sea_lantern')
                        else: c.put(4 if sgn < 0 else 66, y, C + dx, 'cyan_stained_glass'); c.put(3 if sgn < 0 else 67, y, C + dx, 'sea_lantern')
    for ax in (-1, 1):                                               # an eye of lanterns at the dome's crown
        pass
    for t in range(16): c.put(C + 4 * cos(t / 16 * 2 * pi), F + 19, C + 4 * sin(t / 16 * 2 * pi), 'sea_lantern') if c.get(C + 4 * cos(t / 16 * 2 * pi), F + 19, C + 4 * sin(t / 16 * 2 * pi)) is not None else None
    for px, pz in ring_pts(C, C, 7, 4, pi / 4):
        for y in range(F + 14, F + 18): c.put(px, y, pz, 'chain[axis=y]')
        c.put(px, F + 13, pz, 'soul_lantern[hanging=true]')
    finish('reliquary', c, (C, 58), (C, 28), F)
