"""The Soul Riders: Helvar's top knights, drawn from the concept of a gaunt armoured rider under a vast black shaggy cloak that
pours over his mount to the ground, a ragged plume bristling from his helm, a chain at his throat.

mounted()  the rider on a skeleton horse (the Cavalier's body, grown: the renderer draws it 1.7x), a glaive in his fist, the
           cloak and the horse's trappings drowned in a long ragged drape that streams.
knight()   the same knight on foot (the Soul Knight Wither Skeleton, drawn 1.6x), a great chained flail in his hand.

Bone names the animations rely on: cloak / cloak2 / cloak3 (the knight's), drape_l / drape_r / drape_f / drape_b (+2) (the horse's),
plume, flail / chain1-4 / ball, rider_glaive. Front is -Z.
"""
import cavalier
from derive import Derived


def _plume(d, head, top, back=0.0):
    """A bristling crest swept back from the helm: thin black blades that stream."""
    d.bone('plume', head, [0, top, back])
    for i, (x, ln, tilt) in enumerate(((0, 10, -35), (-1.6, 8, -48), (1.6, 8, -48), (-3.0, 6, -62), (3.0, 6, -62), (0.6, 12, -26), (-0.9, 9, -30))):
        d.cube('plume', [x - 0.3, top - 0.5, back + 1.5], [0.6, ln, 1.1], 'shag', 0, [tilt, x * 6, 0], [x, top, back + 1.5])
    d.bone('plume2', 'plume', [0, top + 5, back + 6])
    for i, (x, ln) in enumerate(((0, 9), (-1.2, 7), (1.2, 7))):
        d.cube('plume2', [x - 0.25, top + 3, back + 7.5 + i * 0.6], [0.5, ln, 0.9], 'shag', 0, [-70, x * 8, 0], [x, top + 5, back + 6])


def _fringe(d, bone, x0, y0, z, w, n, rnd_len, mat='shag', depth=0.5):
    """A shaggy hem: n ragged strips of different lengths along a width."""
    step = w / n
    for i in range(n):
        ln = rnd_len[i % len(rnd_len)]
        d.cube(bone, [x0 + i * step, y0 - ln, z], [step * 0.8, ln, depth], mat)



def _helm(d, bone, ox, oy, oz):
    """Helvar's own helm, made harsher and kept dark: his tall black great helm with the burning eye (a narrow slit, not a band), a
    brow ridge, a plated chin and a low crown of short iron spikes and the ragged plume the concept shows
    streaming from the back. (Soul Knight head: y 29.9..38.9.)"""
    def c(o, s, mat, rot=None, piv=None):
        d.cube(bone, [o[0] + ox, o[1] + oy, o[2] + oz], s, mat, 0, rot, None if piv is None else [piv[0] + ox, piv[1] + oy, piv[2] + oz])
    c([-4.7, 29.4, -4.7], [9.4, 10.4, 9.4], 'helm')                                     # the great helm
    c([-4.9, 29.0, -4.9], [9.8, 2.6, 9.8], 'plate_trim')                                # the gorget lip
    c([-4.9, 37.6, -4.9], [9.8, 1.8, 9.8], 'plate_trim')                                # the crown band
    c([-3.4, 34.2, -4.95], [6.8, 1.1, 0.5], 'eye')                                      # the eye-slit, burning
    c([-0.6, 31.0, -5.1], [1.2, 3.0, 0.5], 'plate_rivet')                               # a breath-slit below it
    c([-4.0, 35.6, -5.15], [8.0, 1.0, 0.7], 'plate_trim', [-12, 0, 0], [0, 35.8, -4.9]) # the brow ridge
    # the crown: five short iron spikes, the middle tallest, leaning back a little
    for i, (x, hgt) in enumerate(((-3.6, 3.0), (-1.8, 4.2), (0.0, 5.2), (1.8, 4.2), (3.6, 3.0))):
        c([x - 0.55, 39.4, -4.2], [1.1, hgt, 1.1], 'iron_trim', [14, 0, 0], [x, 39.4, -4.2])
        c([x - 0.55, 39.4, 3.2], [1.1, hgt * 0.8, 1.1], 'iron_trim', [14, 0, 0], [x, 39.4, 3.2])
    _plume(d, bone, 39.0 + oy, -0.5 + oz)



def _bulk(geo_bones, k, names=None):
    """Fattens a body's own cubes by k on every side (the box UVs do not move): broader, heavier, without redrawing it."""
    for b in geo_bones:
        if names and b['name'] not in names:
            continue
        for c in b.get('cubes', []):
            c['inflate'] = round(c.get('inflate', 0) + k, 3)


def _armour(d, torso, ox, oy, oz):
    """Heavy, cruel plate on a Soul Knight's torso (given its offset on the mount): a high shag-and-chain collar that rises behind the
    helm, huge spiked pauldrons, chains crossed over the breastplate and hung from the belt."""
    def c(o, sz, mat, rot=None, piv=None, bone=torso):
        d.cube(bone, [o[0] + ox, o[1] + oy, o[2] + oz], sz, mat, 0, rot, None if piv is None else [piv[0] + ox, piv[1] + oy, piv[2] + oz])
    c([-7.2, 28.2, -4.6], [14.4, 4.6, 9.2], 'shag')                                    # the collar's ring
    c([-6.6, 30.6, 2.0], [13.2, 9.5, 2.4], 'shag')                                     # and its back, rising to the ears
    for sx in (1, -1):
        c([sx * 6.6 - 1.6, 30.0, -3.4], [3.2, 6.0, 6.8], 'shag')                       # the collar's sides
    c([-5.6, 27.2, -3.5], [11.2, 1.8, 7.0], 'chain')                                   # the chain at the throat
    for sgn in (1, -1):                                                                # chains crossed over the breastplate
        c([-0.7, 17.2, -2.9], [1.4, 15.5, 0.9], 'chain', [0, 0, sgn * 36], [0, 24.5, -2.9])
    c([-4.8, 17.0, -2.9], [9.6, 1.6, 0.9], 'chain')                                    # the belt chain
    for sx in (1, -1):                                                                 # pauldrons: four lames and a spike each
        for i in range(4):
            wdt = 6.6 - i * 0.2
            c([(4.0 if sx > 0 else -4.0 - wdt) + sx * (0.5 + 0.9 * i), 29.0 - i * 1.7, -3.9 + i * 0.25], [wdt, 1.9, 7.8 - i * 0.5], 'plate_trim')
        c([sx * 8.2 - 0.8, 31.0, -0.8], [1.6, 5.0, 1.6], 'iron_trim', [0, 0, -sx * 24], [sx * 8.2, 31.0, 0])
        c([sx * 8.6 - 0.6, 29.5, 3.0], [1.2, 3.4, 1.2], 'iron_trim', [20, 0, -sx * 20], [sx * 8.6, 29.5, 3.0])


def knight(ident='soul_rider_knight'):
    d = Derived(ident, 'soul_knight', 'wither').soft()
    d.cage()
    d.drop('sword')
    d.drop('head')
    _helm(d, 'head', 0, 0, 0)
    _bulk(d.geo['bones'], 0.55, ('torso', 'left_arm', 'right_arm', 'left_leg', 'right_leg', 'left_leg_r1', 'right_leg_r1', 'left_arm_r1'))
    _armour(d, 'torso', 0, 0, 0)
    # the long ragged tabard from the belt, and a hanging sash
    d.bone('tabard', 'torso', [0, 17.5, -2.6])
    d.cube('tabard', [-4.0, 4.5, -2.8], [8.0, 13.0, 0.5], {'north': 'cloth_seal', '*': 'shag'})
    _fringe(d, 'tabard', -4.0, 4.7, -2.8, 8.0, 6, (2, 3.4, 1.4, 4, 2.2, 3))
    d.bone('tabard_b', 'torso', [0, 17.5, 2.4])
    d.cube('tabard_b', [-4.0, 3.5, 2.3], [8.0, 14.0, 0.5], 'shag')
    _fringe(d, 'tabard_b', -4.0, 3.7, 2.3, 8.0, 6, (3, 1.6, 4.2, 2.4, 3.6, 2))
    # the great cloak: a shoulder mantle and three streaming tiers that fall to the heels (it pours out behind and to the sides)
    d.bone('cloak', 'torso', [0, 29.6, 3.0])
    d.cube('cloak', [-8.5, 15.0, 2.6], [17.0, 15.0, 1.2], 'shag')
    for sx in (1, -1):
        d.cube('cloak', [(5.5 if sx > 0 else -9.2), 16.0, -3.0], [3.7, 14.0, 6.2], 'shag')
    d.bone('cloak2', 'cloak', [0, 15.0, 3.2])
    d.cube('cloak2', [-9.5, 3.0, 2.8], [19.0, 12.0, 1.0], 'shag')
    for sx in (1, -1):
        d.cube('cloak2', [(6.0 if sx > 0 else -9.8), 4.0, -2.4], [3.8, 11.0, 5.6], 'shag')
    _fringe(d, 'cloak2', -9.5, 3.4, 2.8, 19.0, 12, (3, 5, 2.4, 6, 4, 3.4, 7, 2.8))
    d.bone('cloak3', 'cloak2', [0, 3.0, 3.2])
    d.cube('cloak3', [-9.0, -4.0, 2.8], [18.0, 7.4, 0.8], 'shag')
    _fringe(d, 'cloak3', -9.0, -3.6, 2.8, 18.0, 14, (4, 7, 3, 8, 5, 3.6, 6.4, 4.4))
    # the flail: a haft in the right fist, four chain links on a pendulum, a spiked ball
    h = d.hand('flail', 'right_arm')
    h.cube([-0.9, -6, -0.9], [1.8, 24, 1.8], 'wood')
    h.cube([-1.3, 5, -1.3], [2.6, 1.4, 2.6], 'iron')
    h.cube([-1.3, 13, -1.3], [2.6, 1.4, 2.6], 'iron')
    h.cube([-1.5, 17.2, -1.5], [3.0, 2.0, 3.0], 'iron_trim')
    h.cube([-1.6, -7.4, -1.6], [3.2, 1.8, 3.2], 'iron_trim')
    P = h.pivot
    prev, y = 'flail', P[1] - 7.4
    for i in range(1, 5):
        name = 'chain%d' % i
        d.bone(name, prev, [P[0], y, P[2]])
        d.cube(name, [P[0] - 0.5, y - 3.4, P[2] - 1.0 if i % 2 else P[2] - 0.5], [1.0, 3.6, 2.0 if i % 2 else 1.0], 'chain')
        d.cube(name, [P[0] - 1.0 if not i % 2 else P[0] - 0.5, y - 3.4, P[2] - 0.5], [2.0 if not i % 2 else 1.0, 3.6, 1.0], 'chain')
        prev, y = name, y - 3.2
    d.bone('ball', prev, [P[0], y, P[2]])
    d.cube('ball', [P[0] - 3.0, y - 6.0, P[2] - 3.0], [6, 6, 6], 'iron')
    for dx, dy, dz in ((4.2, 3, 0), (-4.2, 3, 0), (0, 3, 4.2), (0, 3, -4.2), (0, 6.6, 0), (0, -0.6, 0)):
        d.cube('ball', [P[0] + dx - 0.9, y - 3 + dy - 0.9 - 3 + 3, P[2] + dz - 0.9], [1.8, 1.8, 1.8], 'iron_trim')
    return d



# ---------------------------------------------------------------- the mount

def _horn(d, bone, sx, x, y, z, segs):
    """A horn in joined, tapering cuts curling out and up (one axis per cut, so each end meets the next start): segs = (len, width, angle)."""
    import math
    for ln, w, ang in segs:
        r = math.radians(ang)
        d.cube(bone, [sx * x - w / 2, y, z - w / 2], [w, ln, w], 'boneold', 0, [0, 0, -sx * ang], [sx * x, y, z])
        x += ln * math.sin(r)
        y += ln * math.cos(r)


def _leg(d, side, front, x, hip_z):
    """One of the mount's legs, built straight (the rest pose bends it). Front: forearm, cannon, hoof. Hind: haunch, shin, cannon,
    hoof (a hock that kicks back, like a hound's). Dark hide, pale kneecaps, black hooves, soul fire at the fetlock."""
    s = 'left' if side > 0 else 'right'
    z = hip_z
    if front:
        up, lo = '%s_front_leg' % s, '%s_front_lower' % s
        d.bone(up, 'body', [x, 40, z], [-6, 0, 0])
        d.cube(up, [x - 3.9, 21, z - 3.9], [7.8, 19.5, 7.8], 'hide')
        d.cube(up, [x - 4.3, 31.0, z - 4.3], [8.6, 7.0, 8.6], 'plate_trim')                     # the shoulder-plate
        d.bone(lo, up, [x, 21, z], [10, 0, 0])
        d.cube(lo, [x - 2.5, 6, z - 2.5], [5.0, 15.5, 5.0], 'hide')
        d.cube(lo, [x - 3.4, 17.5, z - 4.2], [6.8, 4.2, 3.2], 'boneold')                        # the kneecap
        d.cube(lo, [x - 3.0, 4.4, z - 3.0], [6.0, 2.4, 6.0], 'plate_trim')                      # a fetlock ring
        d.cube(lo, [x - 3.5, 0, z - 4.0], [7.0, 4.6, 8.0], 'void')                              # the hoof
        d.cube(lo, [x - 0.1, 3.0, z - 3.2], [0, 8, 6.4], 'flame')
    else:
        up, lo, mid, ft = '%s_hind_leg' % s, '%s_hind_lower' % s, '%s_hind_cannon' % s, '%s_hind_hoof' % s
        d.bone(up, 'body', [x, 42, z], [-30, 0, 0])
        d.cube(up, [x - 5.0, 27, z - 5.0], [10, 16, 10], 'hide')                               # the haunch
        d.cube(up, [x + side * 5.0 - 0.6, 36, z - 3.5], [1.2, 6, 7.0], 'plate_trim')
        d.bone(lo, up, [x, 28, z], [58, 0, 0])
        d.cube(lo, [x - 3.2, 13, z - 3.2], [6.4, 15.5, 6.4], 'hide')
        d.cube(lo, [x - 0.7, 24, z + 3.0], [1.4, 5.5, 3.6], 'iron_trim', 0, [-35, 0, 0], [x, 25, z + 3.0])   # the hock spur
        d.bone(mid, lo, [x, 14, z], [-36, 0, 0])
        d.cube(mid, [x - 2.5, 5, z - 2.5], [5, 9.5, 5], 'hide')
        d.cube(mid, [x - 3.0, 10, z - 3.0], [6, 2.4, 6], 'plate_trim')
        d.bone(ft, mid, [x, 5.5, z], [20, 0, 0])
        d.cube(ft, [x - 3.5, 0, z - 4.2], [7, 5.6, 8.4], 'void')
        d.cube(ft, [x - 0.1, 3.0, z - 3.2], [0, 8, 6.4], 'flame')


def mounted(ident='soul_rider'):
    """A destrier out of a nightmare: black hide and a vast ragged shag-cloak that hangs from its back to its knees, a bone-pale horned
    skull on an arched neck, burning eyes, plate on the chest and a spine of spikes, black hooves with soul fire at the fetlock, a tail
    of black hair. Dark body, pale skull and horns, cyan only where it burns. The knight on it is the foot knight's twin, a glaive in his fist."""
    d = Derived(ident, 'soul_knight', 'wither').soft()
    d.remove(*[b['name'] for b in d.geo['bones']])

    # the body: a deep barrel, a broad chest and croup, a spine of spikes, the saddle
    d.bone('body', None, [0, 44, 0])
    d.cube('body', [-8.6, 27.5, -21], [17.2, 25, 42], 'hide')
    d.cube('body', [-9.4, 25.5, -26], [18.8, 22, 11], 'hide')                                 # the chest
    d.cube('body', [-9.2, 31, 12], [18.4, 20, 14], 'hide')                                    # the croup
    d.cube('body', [-7.6, 26.0, -18], [15.2, 2.0, 34], 'void')                                # the belly's shadow
    d.cube('body', [-8.8, 22.5, -28.4], [17.6, 16.0, 2.6], 'plate_seal')                      # the breastplate and the seal
    d.cube('body', [-9.8, 36.5, -27.5], [19.6, 3.0, 6.0], 'plate_trim')
    d.cube('body', [-9.6, 47.5, 9], [19.2, 5.0, 17], 'plate_trim')                            # the crupper plate
    for sx in (1, -1):
        for j in range(3):
            d.cube('body', [sx * 9.6 - 0.8, 26 + j * 5.2, -29.5 + j * 0.5], [1.6, 1.6, 5.5 + j * 1.2], 'iron_trim')   # breastplate spikes
    for i in range(9):
        d.cube('body', [-1.0, 52.4, -22 + i * 5.2], [2.0, 5.2 - (i % 3) * 1.1, 1.8], 'boneold', 0, [-16, 0, 0], [0, 52.4, -22 + i * 5.2])
    d.cube('body', [-5.5, 52.0, -9.5], [11, 3.2, 17], 'leather')                              # the saddle
    d.cube('body', [-5.9, 52.0, 6.0], [11.8, 7.5, 2.0], 'plate_trim')                         # the cantle
    d.cube('body', [-5.4, 52.0, -11.8], [10.8, 5.5, 2.0], 'plate_trim')                       # the pommel

    # the neck: arched, thick at the root, ridged with plate; a thin mane of soul fire along its crest
    d.bone('neck', 'body', [0, 50, -21], [-54, 0, 0])
    d.cube('neck', [-6.0, 47.5, -35], [12, 13, 16], 'hide')
    d.cube('neck', [-5.0, 50.0, -33], [10, 10, 6], 'hide')
    for k in range(3):
        d.cube('neck', [-6.4, 52 + k * 0.0, -34 + k * 5.2], [12.8, 1.6, 3.6], 'plate_trim')   # barding bands round the neck
    d.bone('mane', 'neck', [0, 58, -26], [10, 0, 0])
    d.cube('mane', [0, 58.5, -35], [0, 9, 17], 'flame')
    d.bone('mane2', 'mane', [0, 62, -30])
    d.cube('mane2', [0, 60, -29], [0, 7, 11], 'flame')

    # the head: bone-pale, long and gaunt, a dark plate over the brow and nose, ears, great horns, a hung jaw
    d.bone('head_parts', 'neck', [0, 60, -33], [52, 0, 0])
    d.cube('head_parts', [-4.9, 56, -48], [9.8, 10.5, 13], 'skullold')
    d.cube('head_parts', [-3.7, 56, -63], [7.4, 8, 16], 'skullold')                           # the muzzle
    d.cube('head_parts', [-3.0, 65.8, -62], [6.0, 1.3, 20], 'plate_seal')                     # the chanfron down the nose
    d.cube('head_parts', [-4.2, 65.6, -50], [8.4, 1.6, 6], 'plate_trim')                     # over the brow
    d.cube('head_parts', [-3.4, 66.8, -52], [6.8, 3.2, 3.0], 'plate_trim', 0, [-24, 0, 0], [0, 67, -50])   # the brow-spike
    for sx in (1, -1):
        d.cube('head_parts', [sx * 4.9 - 0.7, 60.0, -47.4], [1.4, 3.6, 3.8], 'void')                      # sockets
        d.cube('head_parts', [sx * 5.0 - 0.5, 60.4, -46.6], [1.0, 2.6, 2.6], 'eye')                       # and what burns in them
        d.cube('head_parts', [sx * 3.0 - 1.0, 58.6, -63.4], [2.0, 3.0, 1.0], 'void')                      # nostrils
        d.cube('head_parts', [sx * 3.2 - 1.2, 66.0, -44], [2.4, 6.8, 2.6], 'hide', 0, [-8, 0, -sx * 14], [sx * 3.2, 66, -44])   # ears
        _horn(d, 'head_parts', sx, 4.4, 64.6, -45.5, ((12.0, 4.2, 20), (13.0, 3.5, 48), (12.0, 2.7, 78), (9.0, 1.9, 106)))
    d.bone('jaw', 'head_parts', [0, 58, -46])
    d.cube('jaw', [-3.5, 52.4, -62], [7, 4.2, 15], 'skullold')
    d.cube('jaw', [-2.9, 56.0, -61], [5.8, 1.0, 13], 'soul')                                  # the throat's glow
    for sx in (1, -1):
        for k, z in enumerate((-61.4, -56.4, -51.4)):
            d.cube('head_parts', [sx * 3.0 - 0.45, 53.6, z], [0.9, 3.4 + (k == 0) * 1.6, 0.9], 'boneold')   # upper fangs
            d.cube('jaw', [sx * 2.7 - 0.45, 56.4, z - 0.6], [0.9, 2.8 + (k == 0) * 2.2, 0.9], 'boneold')    # lower fangs

    # the legs
    _leg(d, 1, True, 8.0, -17)
    _leg(d, -1, True, -8.0, -17)
    _leg(d, 1, False, 8.6, 16)
    _leg(d, -1, False, -8.6, 16)

    # the tail: a rope of black hair and chain ending in a brand of soul fire
    d.bone('tail', 'body', [0, 48, 22], [30, 0, 0])
    d.cube('tail', [-2.2, 33, 20.6], [4.4, 16, 3.0], 'shag')
    d.cube('tail', [-1.0, 34, 23.2], [2.0, 15, 1.0], 'chain')
    d.bone('tail2', 'tail', [0, 34, 22], [14, 0, 0])
    d.cube('tail2', [-2.6, 19, 20.4], [5.2, 15, 3.2], 'shag')
    d.bone('tail3', 'tail2', [0, 20, 22], [10, 0, 0])
    d.cube('tail3', [-3.0, 5, 20.2], [6.0, 15, 3.4], 'shag')
    d.cube('tail3', [0, 1, 22], [0, 12, 8], 'flame')

    # the vast cloak over the mount: a ragged shag drape over each flank behind the chest, a long rump drape; two tiers that sway, strand-cut hems
    for tag, sx in (('l', 1), ('r', -1)):
        x = 9.4 * sx
        o = 0 if sx > 0 else -1.4
        d.bone('drape_' + tag, 'body', [x, 53, 0], [0, 0, 3 * sx])
        d.cube('drape_' + tag, [x + o, 32, -14], [1.4, 21, 34], 'shag')
        d.cube('drape_' + tag, [x + o + sx * 0.7, 36, -8], [0.8, 17, 22], 'shag')                     # a second layer, shorter, standing off it
        d.bone('drape_%s2' % tag, 'drape_' + tag, [x, 32, 0], [0, 0, 3 * sx])
        d.cube('drape_%s2' % tag, [x + o + sx * 0.3, 17, -13.5], [1.4, 15.4, 33], 'shag')
        _fringe_x(d, 'drape_%s2' % tag, x + o + sx * 0.3, 17.4, -13.5, 33, 14, (4, 8, 3, 9.5, 5, 3.6, 8.5, 4.4, 7, 3), 1.4)
    d.bone('drape_b', 'body', [0, 52, 24])
    d.cube('drape_b', [-9.0, 20, 24.4], [18, 32, 1.4], 'shag')
    _fringe(d, 'drape_b', -9.0, 20.4, 24.4, 18, 12, (4, 9, 3, 10, 5, 7, 3.6, 8))
    d.bone('drape_f', 'body', [0, 50, -29])
    d.cube('drape_f', [-7.0, 14, -30.2], [14, 8, 1.0], 'shag')                                         # a tatter hung from the breastplate
    _fringe(d, 'drape_f', -7.0, 14.4, -30.2, 14, 8, (3, 7, 2.6, 8, 4, 5))

    # the mount is drawn big, then brought down to scale so the knight on it stays tall
    _scale(d, K)
    RY = 55.5 * K - 17.9 + 1.2
    rider = Derived(ident, 'soul_knight', 'wither').soft()
    rider.cage()
    rider.drop('head')
    rider.drop('sword')
    _bulk(rider.geo['bones'], 0.7, ('torso', 'left_arm', 'right_arm', 'left_leg', 'right_leg', 'left_leg_r1', 'right_leg_r1', 'left_arm_r1'))
    d.merge(rider, 'rider_', (0, RY, -3.0), 'body')
    d.remove('rider_sword', 'rider_sword_r1')

    # the knight: helm, collar, pauldrons and chains, a vast glaive, the cloak down his back over the mount
    _helm(d, 'rider_head', 0, RY, -3.0)
    _armour(d, 'rider_torso', 0, RY, -3.0)
    g = d.hand('rider_glaive', 'rider_right_arm')
    g.cube([-0.9, -22, -0.9], [1.8, 72, 1.8], 'wood')
    for y in (4, 16, 28, 40):
        g.cube([-1.3, y, -1.3], [2.6, 1.4, 2.6], 'iron_trim')
    g.cube([-1.8, 47, -1.8], [3.6, 2.8, 3.6], 'iron_trim')
    # the blade: a long, curved, hooked cut curling forward off the haft, tapering to a point, with a spike on its back
    import math
    P = g.pivot
    z, y = 0.0, 48.0
    for i, (ln, w, ang) in enumerate(((7.0, 4.4, 8), (7.0, 4.0, 24), (7.0, 3.4, 44), (6.5, 2.8, 66), (6.0, 2.2, 88), (5.0, 1.5, 110))):
        d.cube('rider_glaive', [P[0] - 0.4, P[1] + y, P[2] + z - w / 2], [0.8, ln, w], 'steel', 0, [ang, 0, 0], [P[0], P[1] + y, P[2] + z])
        r = math.radians(ang)
        z -= ln * math.sin(r)
        y += ln * math.cos(r)
    g.cube([-0.4, 49, 1.0], [0.8, 9.0, 2.2], 'steel')
    g.cube([-0.4, 56, 1.4], [0.8, 6.0, 1.6], 'steel')                                                  # the spike on its back
    for i, y in enumerate((44.5, 41.5, 38.5, 35.5)):
        g.cube([-0.4 + (i - 1.5) * 0.5, y - 9, 0.9 + i * 0.5], [0.8, 10 + i, 0.6], 'shag')             # the black tassel
    d.bone('cloak', 'rider_torso', [0, 29.6 + RY, -0.6])
    d.cube('cloak', [-8.4, 10.0 + RY, -0.8], [16.8, 20, 1.4], 'shag')
    d.bone('cloak2', 'cloak', [0, 10.0 + RY, -0.2])
    d.cube('cloak2', [-11.0, -7.0 + RY, -0.4], [22.0, 17.4, 1.2], 'shag')
    d.bone('cloak3', 'cloak2', [0, -7.0 + RY, 0.0])
    d.cube('cloak3', [-12.0, -24.0 + RY, -0.6], [24.0, 17.4, 1.0], 'shag')
    _fringe(d, 'cloak3', -12.0, -23.6 + RY, -0.6, 24.0, 16, (3, 5.4, 2.4, 7.4, 4, 3.4, 8))
    return d


def _fringe_x(d, bone, x, y0, z0, w, n, rnd_len, thick, mat='shag'):
    """A shaggy hem along Z (a flank drape): n ragged strips."""
    step = w / n
    for i in range(n):
        ln = rnd_len[i % len(rnd_len)]
        d.cube(bone, [x, y0 - ln, z0 + i * step], [thick, ln, step * 0.8], mat)


K = 0.82


def _scale(d, k):
    """Scales what has been built so far (the mount) about the origin."""
    for b in d.extra.bones:
        b.pivot = [v * k for v in b.pivot]
        for c in b.cubes:
            c.origin = [v * k for v in c.origin]
            c.size = [v * k for v in c.size]
            if c.pivot is not None:
                c.pivot = [v * k for v in c.pivot]
