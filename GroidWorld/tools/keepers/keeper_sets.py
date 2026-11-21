"""The ten keepers' added parts on Zaevorath's geo (docs/delve/KEEPERS.md, the table "The eleven"; the Toxic keeper is the base body, no parts).

    python tools/keepers/keeper_sets.py <set|all> [out_dir]        (from GroidWorld/; default out: assets/.../geo/dungeon_guardian + the atlas)

Every set: 3 to 5 big parts that change the silhouette, on his own bones (every clip carries them), from painted tiles. Chest and Midbody are tilted
bones: parts on them carry the same turn (`on_chest`, `on_mid`) so they sit on the body and do not float off it. Units are 1/16 block; he faces -z, his back is +z.
"""
import math
import sys

import keeper_kit as K
from keeper_kit import ramp, pick, vnoise, hh

# ---- ramps: hue shifted, dark toward blue-violet, light toward warm ----
ICE = ramp('#26364e', '#5a7898', '#c4dcec')
CRYSTAL = ramp('#2a4468', '#6a9cc8', '#e4f4fc')
IRON = ramp('#1a1e26', '#363e4c', '#66758a', n=5)
GOLD = ramp('#3b2a14', '#b0832e', '#f4dd8a')
LINEN = ramp('#4a3f33', '#a89878', '#ece0c0')
LAPIS = ramp('#141c4a', '#2a4aa0', '#6f8fe0')
CLAY = ramp('#2a1610', '#8a4a30', '#c88a60')
VERD = ramp('#1a3430', '#3d7a6a', '#92c4ae')
COPPER = ramp('#2c1a12', '#a8623a', '#f0b080')
DARKMETAL = ramp('#14161c', '#2a2f3a', '#58606e')
MOSS = ramp('#1c2a16', '#44683a', '#8fb070')
GRANITE = ramp('#1c1c1a', '#6c6a62', '#b8b2a0')
RED = ramp('#2a0c14', '#8a2c3c', '#d87c84')
AZURE = ramp('#0c1a34', '#2c5a9c', '#80b0e0')
GALENA = ramp('#12161e', '#4a566e', '#a0aac8')
SCULK = ramp('#04141a', '#0f6a78', '#52f0e0')
DEEPSLATE = ramp('#0c0e10', '#34383c', '#6e767c')
BRONZE = ramp('#2a1608', '#9a6428', '#f0c070')
BONE = ramp('#2a2a28', '#a8a090', '#f0ecd8')
RUNE = ramp('#0a2a30', '#38c8d8', '#c8ffff')
BRASS = ramp('#2a1a08', '#b88a30', '#ffe090')
SLATE = ramp('#0a0e16', '#34425a', '#7088a8')
WAX = ramp('#22242e', '#6c7488', '#b8c2d4')
DBRONZE = ramp('#1a1008', '#5a3c1c', '#a8783c')
DEEPICE = ramp('#0e1830', '#264a7c', '#6a9ac8')
PATINA = ramp('#14302c', '#3a8a74', '#9ad8bc')
SOULFIRE = ramp('#0a4a58', '#38d8f0', '#e0ffff')
FIRE = ramp('#5a1004', '#ff7a1a', '#fff0a0')

CHEST = dict(pivot=[13, 111.5, 31], rot=[15, 0, 0])          # the Chest cube's own turn
MID = dict(pivot=[13, 82.5, 25], rot=[-15, 0, 0])           # the Midbody's


def on_chest(kit, o, s, tile):
    return kit.box(o, s, tile, CHEST['pivot'], CHEST['rot'])


def on_mid(kit, o, s, tile):
    return kit.box(o, s, tile, MID['pivot'], MID['rot'])


# ---- local painters ----

def grate(put, w, h, r, seed):
    """A furnace grate: dark bars with a hot glow in the slits, lit left edge on every bar."""
    for y in range(h):
        for x in range(w):
            k = x % 6
            if k in (0, 1):
                put(x, y, pick(r, 0.2 + (0.35 if k == 0 else 0.1) + 0.05 * (y % 8 == 0)))
            else:
                hot = 0.55 + 0.3 * (1 - y / h) + (vnoise(x, y, 6, seed) - 0.5) * 0.3
                put(x, y, pick(FIRE, hot))


def mask(put, w, h, r, seed):
    """A carved temple mask: brow ridge, two deep eye slits, a nose bridge, a toothed mouth; stone courses behind it."""
    K.stone(put, w, h, r, seed)
    dark, lit = r[0], r[-1]
    for y in range(h):
        for x in range(w):
            if 9 <= y <= 11 and (4 <= x <= 12 or 19 <= x <= 27): put(x, y, dark)
            if y == 8 and (3 <= x <= 13 or 18 <= x <= 28): put(x, y, lit)
            if 12 <= y <= 22 and 14 <= x <= 17: put(x, y, pick(r, 0.65 if x == 14 else 0.3))
            if 24 <= y <= 27 and 6 <= x <= 25: put(x, y, dark if (x % 3) else lit)
            if y == 23 and 5 <= x <= 26: put(x, y, lit)


def rune_stone(put, w, h, r, seed):
    """A barrow stone: hewn granite and, glowing, one rune of stepped strokes with a frost rim on the lit side."""
    K.stone(put, w, h, GRANITE, seed)
    pts = [(10, 4), (10, 28), (10, 12), (20, 4), (10, 16), (20, 24), (20, 4), (20, 14)]
    for i in range(0, len(pts), 2):
        (x0, y0), (x1, y1) = pts[i], pts[i + 1]
        n = max(abs(x1 - x0), abs(y1 - y0))
        for k in range(n + 1):
            x = x0 + (x1 - x0) * k // max(1, n)
            y = y0 + (y1 - y0) * k // max(1, n)
            put(x, y, r[3]); put(x + 1, y, r[2])
            put(x - 1, y, r[1])


def sensor(put, w, h, r, seed):
    """A sculk sensor: dark deepslate-teal with pale tendril lines running up, the tips lit."""
    for y in range(h):
        for x in range(w):
            t = 0.25 + 0.2 * vnoise(x, y, 6, seed)
            if x % 5 in (1, 2): t = 0.45 + 0.4 * (1 - y / h)
            put(x, y, pick(r, t))


def lantern(put, w, h, r, seed):
    """A soul lantern's face: dark frame bars and a bright cyan window, hottest in the middle."""
    for y in range(h):
        for x in range(w):
            frame = x % 16 < 2 or x % 16 > 13 or y % 16 < 2 or y % 16 > 13
            if frame: put(x, y, DARKMETAL[1 + (x % 2)])
            else:
                d = math.hypot(x % 16 - 7.5, y % 16 - 7.5) / 7
                put(x, y, pick(SOULFIRE, 1 - d * 0.8))


def candle(put, w, h, r, seed):
    """Wax: vertical drips, a lit left side, a dark rim every 8."""
    for y in range(h):
        for x in range(w):
            t = 0.65 - 0.25 * (x % 4) / 3 + (0.1 if (x + y // 6) % 5 == 0 else 0)
            put(x, y, pick(r, t - (0.2 if y % 16 == 15 else 0)))


def flame(put, w, h, r):
    """A flame card: a teardrop, white-hot in its heart, the tip leaning a pixel to the side."""
    for y in range(h):
        u = y / (h - 1.0)
        half = max(0.5, (w / 2 - 0.5) * math.sin(math.pi * (0.1 + 0.9 * u) ** 0.9)) if u < 0.97 else 0
        c = w / 2 - 0.5 + (1 - u) * 1.5
        for x in range(w):
            d = abs(x - c) / max(half, 0.6)
            if d > 1: continue
            put(x, y, pick(r, 0.95 - 0.6 * d - 0.25 * (1 - u) * 0 + 0.15 * u))


# ---- the sets ----

def frozen(k):
    """Like the copper keeper: the frost is in the skin, the added parts are the body's own ice and plate, a few spikes, chains of dark iron."""
    k.skin_tile('ice', ICE, 1); k.skin_tile('plate', DEEPICE, 2); k.skin_tile('iron', IRON, 2)
    k.sprite('icicle', K.spike, ICE); k.sprite('shard', K.spike, CRYSTAL)
    rnd = k.rnd
    # a short crown of five crystals and two on each horn
    for i, (x, z, hgt, lx, lz) in enumerate([(13, -38, 30, -10, 0), (7, -32, 22, -8, 16), (19, -32, 22, -8, -16), (3, -24, 17, 4, 24), (23, -24, 17, 4, -24)]):
        k.add('Head', k.card([x, 170.5, z], hgt, 9 if i == 0 else 8, (lx, lz), 'shard'))
    for bone, sign in (('hornRight', -1), ('hornLeft', 1)):
        for j in range(2):
            k.add(bone, k.card([-6.5 if sign < 0 else 32.5, 176.5, -2 + 16 * j], 20 - 5 * j, 8, (-14, sign * 22), 'shard'))
    # ice plate over the flanks of the chest and body, like the verdigris of the copper one
    for x in (-9, 31):
        k.add('Chest', [on_chest(k, [x, 108, 18], [4, 36, 28], 'plate'), on_chest(k, [x + (1 if x < 0 else -1), 134, 22], [3, 14, 22], 'ice')])
        k.add('Midbody', [on_mid(k, [x + 3, 74, 14], [4, 40, 24], 'plate')])
    # the hoar mane: one short row of icicles on the neck and two on the chest, no more
    for bone, zback, y, hgt in (('Neck', 21.5, 140, 24), ('Chest', 50, 114, 30), ('Chest', 50, 138, 26), ('Midbody', 40, 92, 26)):
        for x in (9, 17):
            k.add(bone, k.card([x + rnd.uniform(-1, 1), y, zback], hgt + rnd.randint(-3, 3), 10, (rnd.uniform(-58, -44), rnd.uniform(-6, 6)), 'icicle'))
    # chains of iron from the jaw, an ice block at the end
    for x in (1, 25):
        y = 135.0
        for j in range(7):
            flat = j % 2 == 0
            k.add('Jaw', k.box([x - (2 if flat else 1), y - 8, -22 - (1 if flat else 2)], [4 if flat else 2, 8, 2 if flat else 4], 'iron'))
            y -= 7
        k.add('Jaw', [k.box([x - 5, y - 12, -27], [10, 12, 10], 'ice', [x, y, -22], [0, 20, 8])] + k.card([x, y - 12, -22], -16, 8, (0, 0), 'shard'))


def tomb(k):
    k.skin_tile('gold', GOLD, 1); k.skin_tile('lapis', LAPIS, 3); k.skin_tile('clay', CLAY, 4)
    k.tile('linen', K.wrap, LINEN, 6); k.skin_tile('rope', CLAY, 6)
    k.sprite('cobra', K.blade, GOLD); k.sprite('plume', K.spike, LAPIS)
    # the nemes: a gilded cap over the skull, two striped lappets falling past the jaw, a cobra at the brow
    k.add('Head', [k.box([-3, 172, -31], [32, 4, 36], 'gold'), k.box([-3, 170, -32], [32, 3, 4], 'lapis'),
                   k.box([-5, 140, -26], [6, 34, 26], 'lapis', [13, 172, -20], [0, 0, 6]), k.box([-6, 140, -26], [2, 34, 26], 'gold', [13, 172, -20], [0, 0, 6]),
                   k.box([27, 140, -26], [6, 34, 26], 'lapis', [13, 172, -20], [0, 0, -6]), k.box([32, 140, -26], [2, 34, 26], 'gold', [13, 172, -20], [0, 0, -6])])
    k.add('Head', k.card([13, 172, -50], 20, 8, (-25, 0), 'cobra'))
    for x in (6, 20): k.add('Head', k.box([x, 160, -56], [3, 8, 2], 'gold'))            # the eye paint
    # canopic jars: four, two a side, hung from rope straps on the chest; each jar a bellied body, a shoulder, a neck and the head of a god for a lid (jackal, falcon)
    for side, x in ((1, -12), (-1, 36)):
        for j, y in enumerate((112, 128)):
            z = 28 + 6 * j
            k.add('Chest', [on_chest(k, [x + 1, y, z + 1], [7, 3, 7], 'clay'), on_chest(k, [x, y + 3, z], [9, 8, 9], 'clay'), on_chest(k, [x + 1, y + 11, z + 1], [7, 3, 7], 'clay'),
                            on_chest(k, [x + 2, y + 14, z + 2], [5, 2, 5], 'gold'), on_chest(k, [x + 1.5, y + 16, z + 1.5], [6, 5, 6], 'lapis'),
                            on_chest(k, [x + 2.5, y + 17, z - 3], [4, 3, 5], 'lapis'), on_chest(k, [x + 1.5, y + 3, z + 0.5], [1, 6, 8], 'gold')])
            k.add('Chest', k.card([x + 3, y + 21, z + 3], 7, 3, (0, 8), 'plume') + k.card([x + 6, y + 21, z + 3], 7, 3, (0, -8), 'plume'))
        k.add('Chest', on_chest(k, [x + 3, 102, 26], [3, 30, 3], 'rope'))
    k.add('Chest', [on_chest(k, [-10, 140, 20], [46, 3, 3], 'rope'), on_chest(k, [-10, 120, 18], [46, 3, 3], 'rope')])
    # linen wrapped round the arms
    for bone, x0, n in (('Arm', 31, 3), ('Armmid', 54, 3), ('Arm2', -28, 3), ('Armmid2', -49, 3)):
        yy = 123.5 if bone.startswith('Arm') and not bone.startswith('Armm') else 124.5
        for j in range(n): k.add(bone, k.box([x0 + 1 + j * 7, yy, 10], [5, 11, 12], 'linen'))


def copper(k):
    k.skin_tile('verd', VERD, 1); k.skin_tile('cop', COPPER, 2)
    k.tile('grate', grate, FIRE, 13); k.skin_tile('dark', DARKMETAL, 3)
    k.sprite('rod', K.spike, COPPER)
    # verdigris plates over the flanks of the chest and the body
    for x in (-9, 31):
        k.add('Chest', [on_chest(k, [x, 108, 18], [4, 36, 28], 'verd'), on_chest(k, [x + (1 if x < 0 else -1), 134, 22], [3, 14, 22], 'cop')])
        k.add('Midbody', [on_mid(k, [x + 3, 74, 14], [4, 40, 24], 'verd')])
    # the furnace grate in the chest, a frame of dark plate round it
    k.add('Chest', [on_chest(k, [3, 114, 11], [20, 26, 4], 'grate'), on_chest(k, [1, 112, 10], [24, 3, 5], 'dark'), on_chest(k, [1, 140, 10], [24, 3, 5], 'dark'),
                    on_chest(k, [1, 112, 10], [3, 31, 5], 'dark'), on_chest(k, [22, 112, 10], [3, 31, 5], 'dark')])
    # the lightning-rod mast on the back: a stout mast, two cross-arms, a rod on each end and one on top
    k.add('Chest', [on_chest(k, [11, 110, 54], [5, 54, 5], 'dark'), on_chest(k, [2, 150, 54], [23, 3, 4], 'dark'), on_chest(k, [5, 160, 54], [17, 3, 4], 'dark'),
                    on_chest(k, [8, 108, 51], [11, 7, 11], 'cop'), on_chest(k, [9, 134, 52], [9, 3, 9], 'cop')])
    for x, y, hgt in ((3, 153, 18), (24, 153, 18), (6, 163, 16), (21, 163, 16), (13.5, 164, 30)):
        k.add('Chest', k.card([x, y, 56], hgt, 6, (15, 0), 'rod'))


def stone_labyrinth(k):
    k.skin_tile('stone', GRANITE, 1); k.skin_tile('moss', MOSS, 2); k.tile('mask', mask, GRANITE, 23); k.skin_tile('brick', GRANITE, 3)
    k.sprite('root', K.tendril, ramp('#1c1408', '#5a4020', '#a07840')); k.sprite('vine', K.blade, MOSS)
    # a carved temple mask over the face, a mossy brow above it
    k.add('Head', [k.box([2, 153, -57], [22, 18, 4], 'mask'), k.box([0, 170, -56], [26, 5, 8], 'moss')])
    # stone armour: heavy mossy slabs on the shoulders and across the chest
    for x, bone in ((29, 'Arm'), (-27, 'Arm2')):
        k.add(bone, [k.box([x, 122, 6], [24, 14, 20], 'stone'), k.box([x + 2, 135, 8], [20, 5, 16], 'moss')])
    k.add('Chest', [on_chest(k, [-8, 112, 14], [44, 16, 4], 'brick'), on_chest(k, [-7, 130, 12], [42, 14, 4], 'stone'), on_chest(k, [-6, 146, 14], [40, 6, 8], 'moss')])
    # standing stones along the spine, a root hanging from each
    for bone, zb, ys in (('Neck', 24, (138, 152)), ('Chest', 52, (116, 136)), ('Midbody', 42, (84, 102))):
        for j, y in enumerate(ys):
            h2 = 24 + 6 * (j % 2)
            k.add(bone, [k.box([7, y, zb], [12, h2, 7], 'stone', [13, y, zb], [-30, 0, 0]), k.box([7, y + h2 - 3, zb - 1], [12, 5, 9], 'moss', [13, y, zb], [-30, 0, 0])])
            k.add(bone, k.card([13, y + 2, zb + 6], -16, 8, (10, 0), 'root'))
    for x in (4, 22): k.add('Jaw', k.card([x, 136, -40], -18, 7, (0, 0), 'vine'))


def magnetic(k):
    """Like the copper keeper: scarlet and azure plate over the flanks (one a side), a dark mast on the back and, on it, a galena horseshoe with a pole face each end."""
    k.skin_tile('red', RED, 1); k.skin_tile('azure', AZURE, 1, True); k.skin_tile('gal', GALENA, 2); k.skin_tile('dark', DARKMETAL, 3); k.skin_tile('coil', COPPER, 3)
    for x, tile in ((31, 'red'), (-9, 'azure')):
        k.add('Chest', [on_chest(k, [x, 106, 16], [5, 40, 32], tile), on_chest(k, [x + (2 if x < 0 else -2), 134, 21], [4, 16, 26], 'gal')])
        k.add('Midbody', [on_mid(k, [x + 3, 72, 12], [5, 44, 28], tile)])
    k.add('Chest', [on_chest(k, [10, 108, 54], [7, 50, 7], 'dark'), on_chest(k, [7, 106, 51], [13, 8, 13], 'gal'),
                    on_chest(k, [-3, 156, 53], [35, 9, 8], 'gal'), on_chest(k, [-3, 165, 53], [10, 20, 8], 'gal'), on_chest(k, [22, 165, 53], [10, 20, 8], 'gal'),
                    on_chest(k, [-4, 185, 52], [12, 10, 10], 'red'), on_chest(k, [22, 185, 52], [12, 10, 10], 'azure'), on_chest(k, [8, 150, 52], [11, 4, 11], 'dark')])
    k.add('Chest', [on_chest(k, [8, 122 + 7 * j, 52], [11, 4, 11], 'coil') for j in range(4)])


def archaion(k):
    k.skin_tile('slate', DEEPSLATE, 1); k.skin_tile('rib', DEEPSLATE, 2); k.tile('sense', sensor, SCULK, 43); k.skin_tile('sculk', SCULK, 3)
    k.sprite('tendril', K.tendril, SCULK); k.sprite('tooth', K.spike, SCULK)
    # sculk tendrils over the shoulders and hanging from the horns
    for bone, x in (('Arm', 40), ('Arm2', -14)):
        for j in range(4): k.add(bone, k.card([x + j * 6 - 6, 134, 12 + 2 * (j % 2)], 30 + 4 * j, 7, (-20, 12 - j * 8), 'tendril'))
    for bone, x in (('hornRight', -14), ('hornLeft', 40)):
        for j in range(3): k.add(bone, k.card([x, 176, -6 + 12 * j], -26, 7, (0, 0), 'tendril'))
    # the deepslate ribcage: six ribs a side arching round the chest, a spine of plates between
    for sgn, x0 in ((1, 32), (-1, -6)):
        for j in range(6):
            z = 18 + 6 * j
            pts = [(x0, 150, z), (x0 + sgn * 9, 146, z), (x0 + sgn * 13, 138, z), (x0 + sgn * 14, 128, z), (x0 + sgn * 10, 118, z)]
            k.add('Chest', k.curve(pts, 5, 2, 'slate', 'xy'))
    k.add('Chest', [on_chest(k, [8, 110, 52], [10, 40, 5], 'slate')])
    # the sensor crown: a sensor opening on the crown, tendril teeth round it
    k.add('Head', [k.box([5, 172, -34], [16, 5, 18], 'slate'), k.box([8, 177, -31], [10, 6, 12], 'sense')])
    for i in range(6):
        a = i * math.pi / 3
        k.add('Head', k.card([13 + 14 * math.sin(a), 174, -25 + 10 * math.cos(a)], 22, 7, (-14 * math.cos(a), 14 * math.sin(a)), 'tooth'))


def asterion(k):
    k.skin_tile('bronze', BRONZE, 1); k.skin_tile('gold', GOLD, 2); k.skin_tile('bplate', BRONZE, 3); k.skin_tile('iron', DARKMETAL, 4)
    k.sprite('flame', flame, FIRE); k.sprite('tip', K.spike, BRONZE)
    # bull horns grafted on: a thick root, curving out then up, a point of bronze
    for sgn, x0 in ((-1, 0), (1, 26)):
        pts = [(x0, 164, -36), (x0 + sgn * 10, 166, -36), (x0 + sgn * 22, 174, -37), (x0 + sgn * 28, 187, -40), (x0 + sgn * 27, 199, -44)]
        k.add('Head', k.curve([(p[0], p[1], p[2]) for p in pts], 8, 3, 'bronze', 'xy') + k.card([pts[-1][0], pts[-1][1], pts[-1][2]], 16, 5, (0, sgn * 4), 'tip'))
        k.add('Head', k.box([x0 - 2 + (4 if sgn > 0 else 0), 160, -38], [4, 10, 8], 'gold'))               # the gilded cap at the root
    # a gold shield plate on the chest, a bronze boss in the middle and a rim
    k.add('Chest', [on_chest(k, [0, 112, 10], [26, 30, 4], 'gold'), on_chest(k, [8, 122, 8], [10, 10, 3], 'bronze'), on_chest(k, [-2, 110, 10], [30, 3, 5], 'bplate'),
                    on_chest(k, [-2, 142, 10], [30, 3, 5], 'bplate')])
    # the Greek-fire cauldron: a bronze bowl on three feet on the back of the body, fire standing in it
    k.add('Midbody', [on_mid(k, [1, 84, 42], [24, 14, 24], 'bplate'), on_mid(k, [-1, 96, 40], [28, 4, 28], 'bronze'), on_mid(k, [3, 79, 44], [5, 6, 5], 'iron'),
                      on_mid(k, [17, 79, 44], [5, 6, 5], 'iron'), on_mid(k, [10, 79, 58], [5, 6, 5], 'iron')])
    for x, z, hgt, lz in ((13, 52, 40, 0), (7, 50, 28, 10), (19, 56, 30, -10)):
        k.add('Midbody', k.card([x, 100, z], hgt, 14, (0, lz), 'flame'))


def draugr(k):
    k.tile('rune', rune_stone, RUNE, 61); k.skin_tile('bone', BONE, 1); k.skin_tile('helm', DARKMETAL, 2); k.tile('rime', K.facet, ICE, 64)
    k.sprite('frost', K.spike, ICE); k.sprite('tusk', K.blade, BONE)
    # the barrow stone with its rune on the back: a hewn slab, a frost rim along the top
    k.add('Chest', [on_chest(k, [-3, 118, 54], [32, 44, 8], 'rune'), on_chest(k, [-4, 160, 53], [34, 4, 10], 'rime')])
    for x in (2, 12, 22): k.add('Chest', k.card([x, 162, 58], 18, 8, (-10, 0), 'frost'))
    # bone horns: two long curved horns from the skull, a tusk of bone from each jaw corner
    for sgn, x0 in ((-1, 0), (1, 26)):
        pts = [(x0, 168, -16), (x0 + sgn * 8, 172, -16), (x0 + sgn * 18, 182, -18), (x0 + sgn * 22, 196, -22), (x0 + sgn * 18, 208, -28)]
        k.add('Head', k.curve([(p[0], p[1], p[2]) for p in pts], 7, 2, 'bone', 'xy'))
    # a draugr helm: a dome over the skull, a nasal bar and cheek plates
    k.add('Head', [k.box([-3, 171, -33], [32, 6, 40], 'helm'), k.box([0, 168, -34], [26, 4, 5], 'helm'), k.box([11.5, 158, -56], [3, 16, 3], 'helm'),
                   k.box([-4, 150, -34], [4, 22, 20], 'helm'), k.box([27, 150, -34], [4, 22, 20], 'helm')])
    for x in (4, 22): k.add('Jaw', k.card([x, 142, -50], -16, 6, (0, 0), 'tusk'))


def dwemer(k):
    """Like the copper keeper: green patina plate over the flanks against the brass body (verdigris is what brass does), two dark-bronze stacks, a gear housing."""
    k.skin_tile('plate', PATINA, 1); k.skin_tile('bronze', DBRONZE, 1); k.skin_tile('cop', COPPER, 3); k.skin_tile('dark', DARKMETAL, 4); k.skin_tile('stack', DBRONZE, 2)
    for x in (-9, 31):
        k.add('Chest', [on_chest(k, [x, 106, 16], [5, 40, 32], 'plate'), on_chest(k, [x + (2 if x < 0 else -2), 134, 21], [4, 16, 26], 'bronze')])
        k.add('Midbody', [on_mid(k, [x + 3, 72, 12], [5, 44, 28], 'plate')])
    for x in (-1, 25):
        k.add('Chest', [on_chest(k, [x, 116, 52], [10, 46, 10], 'stack'), on_chest(k, [x - 2, 160, 50], [14, 6, 14], 'cop'), on_chest(k, [x - 2, 114, 50], [14, 5, 14], 'dark'),
                        on_chest(k, [x - 1, 136, 51], [12, 3, 12], 'cop')])
    cx, cy, cz = 13, 92, 40
    k.add('Midbody', [on_mid(k, [cx - 10, cy - 10, cz], [20, 20, 8], 'dark'), on_mid(k, [cx - 4, cy - 4, cz + 8], [8, 8, 4], 'cop')])
    for i in range(10):
        a = i * math.pi / 5
        x, y = cx + 16 * math.cos(a), cy + 16 * math.sin(a)
        k.add('Midbody', k.box([x - 3, y - 3, cz + 1], [6, 6, 6], 'plate', [x, y, cz + 4], [0, 0, math.degrees(a)]))


def sanctum(k):
    """Like the copper keeper: slate plate over the body in his own tones, a low halo of grey candles on an iron band, and one lantern hung on a chain."""
    k.skin_tile('slate', SLATE, 1); k.skin_tile('plate', SLATE, 2); k.skin_tile('wax', WAX, 3); k.skin_tile('chain', DARKMETAL, 4); k.skin_tile('iron', DARKMETAL, 2)
    k.tile('lantern', lantern, SOULFIRE, 84)
    k.sprite('flame', flame, SOULFIRE)
    cx, cy, cz, R = 13, 178, -20, 22
    for i in range(12):                                                       # the halo: an iron band round the crown
        a = i * math.pi / 6
        x, z = cx + R * math.sin(a), cz + R * math.cos(a)
        k.add('Head', k.box([x - 3.5, cy, z - 3.5], [7, 3, 7], 'iron', [x, cy, z], [0, math.degrees(a), 0]))
    for i in range(6):                                                        # six short candles, grey wax, a small soul flame
        a = i * math.pi / 3 + 0.3
        x, z = cx + R * math.sin(a), cz + R * math.cos(a)
        hgt = 6 + 2 * (i % 3)
        k.add('Head', [k.box([x - 1.5, cy + 3, z - 1.5], [3, hgt, 3], 'wax')] + k.card([x, cy + 3 + hgt, z], 5, 3, (0, 0), 'flame'))
    for x, z in ((cx - 16, cz + 16), (cx + 16, cz + 16), (cx, cz - 20)):     # the stays from the skull to the band
        k.add('Head', k.box([x - 1.5, 168, z - 1.5], [3, 11, 3], 'chain'))
    for x, bone in ((29, 'Arm'), (-27, 'Arm2')):
        k.add(bone, [k.box([x, 122, 6], [24, 14, 20], 'slate'), k.box([x + 2, 135, 8], [20, 5, 16], 'plate')])
    for x in (-9, 31):
        k.add('Chest', [on_chest(k, [x, 106, 16], [5, 40, 32], 'iron'), on_chest(k, [x + (2 if x < 0 else -2), 134, 21], [4, 16, 26], 'plate'),
                        on_chest(k, [x + (-1 if x < 0 else 4), 108, 24], [2, 34, 3], 'lantern')])
        k.add('Midbody', [on_mid(k, [x + 3, 72, 12], [5, 44, 28], 'iron'), on_mid(k, [x + (2 if x < 0 else 7), 76, 20], [2, 36, 3], 'lantern')])
    k.add('Chest', [on_chest(k, [-8, 112, 14], [44, 16, 4], 'plate'), on_chest(k, [-7, 130, 12], [42, 14, 4], 'slate'), on_chest(k, [-6, 146, 14], [40, 6, 8], 'plate')])
    y = 136.0
    for j in range(5):
        k.add('Jaw', k.box([12 + (j % 2), y - 6, -40 - (j % 2)], [2, 6, 4 if j % 2 else 2], 'chain'))
        y -= 5
    k.add('Jaw', [k.box([8, y - 18, -44], [10, 16, 10], 'lantern'), k.box([7, y - 3, -45], [12, 3, 12], 'chain'), k.box([7, y - 20, -45], [12, 3, 12], 'chain')])


BUILDERS = dict(frozen=frozen, tomb=tomb, copper=copper, stone_labyrinth=stone_labyrinth, magnetic=magnetic, archaion=archaion, asterion=asterion,
                draugr=draugr, dwemer=dwemer, sanctum=sanctum)

if __name__ == '__main__':
    which = sys.argv[1] if len(sys.argv) > 1 else 'all'
    out = sys.argv[2] if len(sys.argv) > 2 else None
    for sid in (BUILDERS if which == 'all' else [which]):
        kit = K.Kit(sid)
        BUILDERS[sid](kit)
        kit.save(out)
