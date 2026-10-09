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
        d.cube('plume', [x - 0.3, top - 0.5, back + 1.5], [0.6, ln, 1.1], 'cloth_dark', 0, [tilt, x * 6, 0], [x, top, back + 1.5])
    d.bone('plume2', 'plume', [0, top + 5, back + 6])
    for i, (x, ln) in enumerate(((0, 9), (-1.2, 7), (1.2, 7))):
        d.cube('plume2', [x - 0.25, top + 3, back + 7.5 + i * 0.6], [0.5, ln, 0.9], 'cloth_dark', 0, [-70, x * 8, 0], [x, top + 5, back + 6])


def _fringe(d, bone, x0, y0, z, w, n, rnd_len, mat='cloth_dark', depth=0.5):
    """A shaggy hem: n ragged strips of different lengths along a width."""
    step = w / n
    for i in range(n):
        ln = rnd_len[i % len(rnd_len)]
        d.cube(bone, [x0 + i * step, y0 - ln, z], [step * 0.8, ln, depth], mat)



def _helm(d, bone, ox, oy, oz):
    """Helvar's own helm made crueller: his tall black great helm with the wide burning eye-band across it, but the crown of pale spikes
    swept back into a cage of long horns, a hooked visor-ridge, a plated jaw and a ragged plume. (Soul Knight head: y 29.9..38.9.)"""
    def c(o, s, mat, rot=None, piv=None):
        d.cube(bone, [o[0] + ox, o[1] + oy, o[2] + oz], s, mat, 0, rot, None if piv is None else [piv[0] + ox, piv[1] + oy, piv[2] + oz])
    c([-4.9, 29.6, -4.9], [9.8, 11.2, 9.8], 'helm')                                    # the great helm, taller than the skull
    c([-5.1, 29.2, -5.1], [10.2, 3.0, 10.2], 'plate_trim')                              # the gorget lip
    c([-5.0, 34.6, -5.3], [10.0, 2.4, 0.8], 'eye')                                      # the eye-band, burning
    c([-0.7, 29.8, -5.5], [1.4, 8.0, 0.9], 'plate_rivet')                               # the nasal ridge down the face
    c([-4.6, 31.2, -5.4], [3.6, 2.8, 0.6], 'plate_trim')                                # cheek plates
    c([1.0, 31.2, -5.4], [3.6, 2.8, 0.6], 'plate_trim')
    c([-4.0, 38.6, -5.6], [8.0, 1.4, 1.0], 'plate_trim', [-18, 0, 0], [0, 38.8, -5.0])  # the hooked brow
    c([-5.4, 40.4, -5.4], [10.8, 1.2, 10.8], 'plate_trim')                              # the crown's band
    # the crown: swept-back spikes in pale bone, the tallest at the centre, leaning back like a stag at a run
    for i, (x, hgt, lean) in enumerate(((-4.2, 5, 22), (-2.7, 7.4, 26), (-1.0, 10, 30), (1.0, 10, 30), (2.7, 7.4, 26), (4.2, 5, 22))):
        c([x - 0.6, 41.2, -4.6 + i * 0.1], [1.2, hgt, 1.4], 'wbone' if i not in (2, 3) else 'bone', [lean, 0, 0], [x, 41.2, -4.6])
    for sx in (1, -1):                                                                  # two long horns sweeping out and back
        for j, (dy, w, rz, rx) in enumerate(((0, 2.0, 18, -6), (3.2, 1.7, 40, -14), (5.6, 1.3, 62, -24))):
            c([sx * (4.9 + j * 1.6) - w / 2, 36.6 + dy + j * 1.2, -1.0 + j * 1.6], [w, 4.4, w], 'wbone' if j < 2 else 'bone', [rx, 0, -rz * sx], [sx * (4.9 + j * 1.6), 36.6 + dy + j * 1.2, -1.0 + j * 1.6])
    _plume(d, bone, 41.0 + oy, -0.5 + oz)


def knight(ident='soul_rider_knight'):
    d = Derived(ident, 'soul_knight', 'wither').soft()
    d.cage()
    d.drop('sword')
    d.drop('head')
    _helm(d, 'head', 0, 0, 0)
    # chain at the throat and a heavy fur-and-iron gorget
    d.cube('torso', [-5.4, 27.6, -3.0], [10.8, 2.0, 6.0], 'chain')
    d.cube('torso', [-5.0, 26.0, -3.2], [10.0, 1.4, 6.4], 'chain')
    d.cube('torso', [-6.0, 29.0, -3.6], [12.0, 2.6, 7.2], 'cloth_dark')
    # pauldrons: three stacked lames each, spiked
    for sx in (1, -1):
        x = 4.4 if sx > 0 else -9.4
        for i in range(3):
            d.cube('torso', [x - 0.6 * i * sx - (0.2 if sx < 0 else 0), 28.4 - i * 1.5, -3.4 + i * 0.2], [5.4 + 0.6 * i, 1.7, 6.8 - i * 0.3], 'plate_trim')
        d.cube('torso', [(6.6 if sx > 0 else -8.2), 31.0, -0.6], [1.6, 3.0, 1.2], 'iron_trim')
    # the long ragged tabard from the belt, and a hanging sash
    d.bone('tabard', 'torso', [0, 17.5, -2.6])
    d.cube('tabard', [-4.0, 4.5, -2.8], [8.0, 13.0, 0.5], {'north': 'cloth_seal', '*': 'cloth_dark'})
    _fringe(d, 'tabard', -4.0, 4.7, -2.8, 8.0, 6, (2, 3.4, 1.4, 4, 2.2, 3))
    d.bone('tabard_b', 'torso', [0, 17.5, 2.4])
    d.cube('tabard_b', [-4.0, 3.5, 2.3], [8.0, 14.0, 0.5], 'cloth_dark')
    _fringe(d, 'tabard_b', -4.0, 3.7, 2.3, 8.0, 6, (3, 1.6, 4.2, 2.4, 3.6, 2))
    # the great cloak: a shoulder mantle and three streaming tiers that fall to the heels (it pours out behind and to the sides)
    d.bone('cloak', 'torso', [0, 29.6, 3.0])
    d.cube('cloak', [-8.5, 15.0, 2.6], [17.0, 15.0, 1.2], 'cloth_dark')
    for sx in (1, -1):
        d.cube('cloak', [(5.5 if sx > 0 else -9.2), 16.0, -3.0], [3.7, 14.0, 6.2], 'cloth_dark')
    d.bone('cloak2', 'cloak', [0, 15.0, 3.2])
    d.cube('cloak2', [-9.5, 3.0, 2.8], [19.0, 12.0, 1.0], 'cloth_dark')
    for sx in (1, -1):
        d.cube('cloak2', [(6.0 if sx > 0 else -9.8), 4.0, -2.4], [3.8, 11.0, 5.6], 'cloth_dark')
    _fringe(d, 'cloak2', -9.5, 3.4, 2.8, 19.0, 12, (3, 5, 2.4, 6, 4, 3.4, 7, 2.8))
    d.bone('cloak3', 'cloak2', [0, 3.0, 3.2])
    d.cube('cloak3', [-9.0, -4.0, 2.8], [18.0, 7.4, 0.8], 'cloth_dark')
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

def _leg(d, side, front, x, hip_z):
    """One of the mount's legs, built straight (the rest pose bends it): front = shoulder, knee, cannon, hoof; hind = thigh, stifle,
    shin, cannon, hoof (a hock that kicks back, like a hound's)."""
    s = 'left' if side > 0 else 'right'
    z = hip_z
    if front:
        up, lo = '%s_front_leg' % s, '%s_front_lower' % s
        d.bone(up, 'body', [x, 40, z], [-6, 0, 0])
        d.cube(up, [x - 3.4, 22, z - 3.6], [6.8, 18.5, 7.2], 'wbone')
        d.cube(up, [x - 3.8, 34, z - 4.0], [7.6, 6, 8.0], 'plate_trim')                         # a spiked pauldron
        d.cube(up, [x + side * 3.2 - 0.6, 36, z - 1.0], [1.2, 5, 2.0], 'iron_trim', 0, [0, 0, -side * 40], [x + side * 3.2, 36, z])
        d.bone(lo, up, [x, 22, z], [10, 0, 0])
        d.cube(lo, [x - 2.6, 5, z - 2.6], [5.2, 17.5, 5.2], 'wbone')
        d.cube(lo, [x - 3.1, 14.5, z - 3.1], [6.2, 2.6, 6.2], 'iron_trim')                      # knee-guard
        d.cube(lo, [x - 3.4, 0, z - 4.0], [6.8, 5.5, 8.0], 'wbone')                           # the hoof, cloven and splayed
        d.cube(lo, [x - 0.4, 0, z - 4.2], [0.8, 5.5, 0.6], 'void')
        d.cube(lo, [x - 3.8, 0.4, z - 5.8], [1.5, 3.2, 2.0], 'bone', 0, [-20, 0, 0], [x - 3.1, 1.4, z - 4.0])   # dew claws
        d.cube(lo, [x + 2.3, 0.4, z - 5.8], [1.5, 3.2, 2.0], 'bone', 0, [-20, 0, 0], [x + 3.1, 1.4, z - 4.0])
        d.cube(lo, [x - 0.1, 0.5, z - 3.1], [0, 8, 6], 'flame')                                 # soul fire licking up from the fetlock
    else:
        up, lo, mid, ft = '%s_hind_leg' % s, '%s_hind_lower' % s, '%s_hind_cannon' % s, '%s_hind_hoof' % s
        d.bone(up, 'body', [x, 42, z], [-32, 0, 0])
        d.cube(up, [x - 4.6, 26, z - 4.6], [9.2, 17, 9.2], 'wbone')                            # the great haunch
        d.cube(up, [x + side * 4.6 - 0.6, 38, z - 3.0], [1.2, 5, 6.0], 'iron_trim')
        d.bone(lo, up, [x, 27, z], [62, 0, 0])
        d.cube(lo, [x - 3.0, 12, z - 3.0], [6, 15.5, 6], 'wbone')
        d.cube(lo, [x - 0.6, 24, z + 2.6], [1.2, 5, 3.6], 'iron_trim', 0, [-35, 0, 0], [x, 25, z + 2.6])      # the hock spur
        d.bone(mid, lo, [x, 13, z], [-38, 0, 0])
        d.cube(mid, [x - 2.4, 4.5, z - 2.4], [4.8, 9, 4.8], 'wbone')
        d.cube(mid, [x - 2.9, 9.5, z - 2.9], [5.8, 2.2, 5.8], 'iron_trim')
        d.bone(ft, mid, [x, 5, z], [20, 0, 0])
        d.cube(ft, [x - 3.4, 0, z - 4.2], [6.8, 5.5, 8.4], 'wbone')
        d.cube(ft, [x - 0.4, 0, z - 4.4], [0.8, 5.5, 0.6], 'void')
        d.cube(ft, [x - 0.1, 0.5, z - 3.1], [0, 8, 6], 'flame')


def mounted(ident='soul_rider'):
    """A monster, not a horse: a nightmare of black bone twice a destrier's height, ribs burning with soul fire under torn plate and
    shag, a stag's crown of horns on a long fanged skull whose eyes are cold pits, hocks that kick back like a hound's, cloven
    hooves, a spine of spikes, a chain-and-flame tail. The knight on it is the foot knight (the same helm), a glaive in his fist."""
    d = Derived(ident, 'skeleton_horse', 'soul').soft()
    d.remove(*[b['name'] for b in d.geo['bones']])

    # the body: a deep, hollow ribcage with the fire inside, a spine of spikes, a heavy pelvis
    d.bone('body', None, [0, 44, 0])
    d.cube('body', [-8.6, 30, -23], [17.2, 22, 33], 'ribs')
    d.cube('body', [-5.5, 33, -21], [11, 15, 29], 'soul')                                     # the soul-fire burning behind the ribs
    d.cube('body', [-2.0, 51.5, -26], [4, 3, 50], 'wbone')                                    # the spine
    for i in range(9):
        d.cube('body', [-1.0, 54.2, -24 + i * 5.4], [2, 5.5 - (i % 3) * 1.2, 1.6], 'bone', 0, [-18, 0, 0], [0, 54, -24 + i * 5.4])
    d.cube('body', [-9.4, 34, 8], [18.8, 19, 15], 'wbone')                                    # pelvis
    d.cube('body', [-9.8, 46, 6], [19.6, 6, 14], 'plate_trim')                                # the crupper plate
    d.cube('body', [-8.2, 27, -25.5], [16.4, 18, 2.4], 'plate_seal')                          # the breastplate, the seal on it
    d.cube('body', [-9.4, 30.5, -27.5], [18.8, 2.2, 3.0], 'plate_trim')
    for sx in (1, -1):
        for j in range(4):
            d.cube('body', [sx * (9.0 + j * 0.2) - 0.8, 36 + j * 4.2, -26 + j * 0.4], [1.6, 1.6, 5.0 + j], 'iron_trim')         # ribs' spikes
    d.cube('body', [-5.5, 52, -9.5], [11, 3.2, 17], 'leather')                                # the saddle
    d.cube('body', [-5.9, 52, 6.0], [11.8, 6.5, 2.0], 'plate_trim')                           # its cantle
    d.cube('body', [-5.2, 52, -11.5], [10.4, 5.0, 2.0], 'plate_trim')                         # its pommel

    # the neck: a thick column of vertebrae, leaning up and forward, a mane of soul fire
    d.bone('neck', 'body', [0, 50, -21], [-42, 0, 0])
    d.cube('neck', [-5.5, 49, -35], [11, 11, 16], 'wbone')
    d.cube('neck', [-6.0, 51, -33], [12, 2, 14], 'plate_trim')
    d.cube('neck', [-6.4, 56, -29], [12.8, 2.0, 10], 'plate_trim')
    for i in range(5):
        d.cube('neck', [-0.9, 60.4, -34 + i * 3.4], [1.8, 4.6 - (i % 2), 1.4], 'bone')
    d.bone('mane', 'neck', [0, 58, -26], [10, 0, 0])
    d.cube('mane', [0, 56, -34], [0, 11, 20], 'flame')
    d.cube('mane', [-1.0, 58, -31], [2.0, 8, 14], 'flame')
    d.bone('mane2', 'mane', [0, 62, -30])
    d.cube('mane2', [0, 58, -26], [0, 9, 12], 'flame')

    # the head: a long fanged skull, crowned with a stag's horns, a plated brow, eyes that are pits of cold light
    d.bone('head_parts', 'neck', [0, 60, -33], [40, 0, 0])
    d.cube('head_parts', [-6, 56, -52], [12, 11, 20], 'wskull')
    d.cube('head_parts', [-4.4, 55, -66], [8.8, 8.4, 15], 'wskull')                           # the long muzzle
    d.cube('head_parts', [-5.0, 66.0, -60], [10, 1.6, 22], 'plate_seal')                      # the chanfron
    d.cube('head_parts', [-3.6, 67.2, -62], [7.2, 3.4, 5], 'plate_trim', 0, [-18, 0, 0], [0, 67, -60])   # a brow-spike
    for sx in (1, -1):
        d.cube('head_parts', [sx * 5.4 - 0.6, 59.5, -49.5], [1.2, 5.2, 5.2], 'eye')                       # eyes
        d.cube('head_parts', [sx * 3.9 - 1.1, 55.6, -66.8], [2.2, 3.4, 1.0], 'void')                      # nostrils
        d.cube('head_parts', [sx * 5.9 - 1.0, 56, -42], [2, 9, 6], 'bone')                                # the cheek-ridge
        # the horns: a stag's, one beam sweeping out and back in three joined cuts, a brow-tine and a spike
        d.cube('head_parts', [sx * 5.0 - 1.4, 65.5, -46], [2.8, 11, 2.8], 'wbone', 0, [-14, 0, -sx * 20], [sx * 5.0, 65.5, -46])
        d.cube('head_parts', [sx * 8.9 - 1.2, 75.0, -44.6], [2.4, 11, 2.4], 'wbone', 0, [-24, 0, -sx * 46], [sx * 8.9, 75.0, -44.6])
        d.cube('head_parts', [sx * 15.6 - 1.0, 80.6, -41.8], [2.0, 10, 2.0], 'bone', 0, [-34, 0, -sx * 70], [sx * 15.6, 80.6, -41.8])
        d.cube('head_parts', [sx * 7.2 - 1.0, 72.0, -50], [2.0, 8, 2.0], 'bone', 0, [-62, 0, -sx * 18], [sx * 7.2, 72.0, -50])
    d.bone('jaw', 'head_parts', [0, 58, -46])
    d.cube('jaw', [-4.0, 51, -64], [8, 4.2, 17], 'wskull')
    d.cube('jaw', [-3.4, 55.0, -64], [6.8, 1.2, 15], 'soul')                                  # the throat burning
    for sx in (1, -1):
        for k, z in enumerate((-63.2, -58.2, -53.2)):
            d.cube('head_parts', [sx * 3.5 - 0.5, 53.2 - k * 0.0, z], [1, 3.6 + (k == 0) * 2.0, 1], 'bone')   # upper fangs
            d.cube('jaw', [sx * 3.2 - 0.5, 55.2, z - 0.6], [1, 3.0 + (k == 0) * 2.5, 1], 'bone')         # lower fangs

    # the legs
    _leg(d, 1, True, 8.2, -17)
    _leg(d, -1, True, -8.2, -17)
    _leg(d, 1, False, 8.6, 16)
    _leg(d, -1, False, -8.6, 16)

    # the tail: three bones of chain and flame
    d.bone('tail', 'body', [0, 48, 22], [30, 0, 0])
    d.cube('tail', [-1.4, 34, 21], [2.8, 15, 2.8], 'chain')
    d.cube('tail', [0, 38, 22], [0, 9, 5], 'flame')
    d.bone('tail2', 'tail', [0, 34, 22], [14, 0, 0])
    d.cube('tail2', [-1.2, 21, 21], [2.4, 14, 2.4], 'chain')
    d.cube('tail2', [0, 25, 22], [0, 9, 6], 'flame')
    d.bone('tail3', 'tail2', [0, 21, 22], [10, 0, 0])
    d.cube('tail3', [-1.4, 7, 20.6], [2.8, 15, 2.8], 'chain')
    d.cube('tail3', [-3.4, 3, 20.6], [6.8, 6, 2.8], 'iron_trim')
    d.cube('tail3', [0, 4, 22], [0, 16, 9], 'flame')

    # the torn caparison: a ragged drape over each flank behind the ribs (the fire shows in front), over the rump; two tiers that sway
    for tag, sx in (('l', 1), ('r', -1)):
        x = 9.2 * sx
        d.bone('drape_' + tag, 'body', [x, 52, 0], [0, 0, 5 * sx])
        d.cube('drape_' + tag, [x - (0 if sx > 0 else 1.2), 32, -6], [1.2, 20, 26], 'cloth_dark')
        d.bone('drape_%s2' % tag, 'drape_' + tag, [x, 32, 0], [0, 0, 3 * sx])
        d.cube('drape_%s2' % tag, [x - (0 if sx > 0 else 1.2), 16, -5], [1.2, 16.4, 24], 'cloth_dark')
        _fringe_x(d, 'drape_%s2' % tag, x - (0 if sx > 0 else 0.1), 16.4, -5, 24, 9, (3, 6.4, 2.4, 7.4, 4.2, 3.4, 5.6, 2.6), 1.3)
    d.bone('drape_b', 'body', [0, 50, 22])
    d.cube('drape_b', [-8.0, 24, 22.4], [16, 26, 1.0], 'cloth_dark')
    _fringe(d, 'drape_b', -8.0, 24.4, 22.4, 16, 10, (4, 7, 2.6, 8, 3.6, 5))

    # the mount is drawn big, then brought down to scale so the knight on it stays tall
    _scale(d, K)
    RY = 55.5 * K - 17.9 + 1.6
    rider = Derived(ident, 'soul_knight', 'wither').soft()
    rider.cage()
    rider.drop('head')
    rider.drop('sword')
    d.merge(rider, 'rider_', (0, RY, -3.0), 'body')
    d.remove('rider_sword', 'rider_sword_r1')

    # the knight: his helm, plume and throat-chain, the glaive in his fist, the cloak down his back over the mount
    _helm(d, 'rider_head', 0, RY, -3.0)
    d.cube('rider_torso', [-5.4, 29.1 + RY, -5.9], [10.8, 2.0, 6.0], 'chain')
    d.cube('rider_torso', [-6.0, 30.5 + RY, -6.5], [12.0, 2.6, 7.2], 'cloth_dark')
    g = d.hand('rider_glaive', 'rider_right_arm')
    g.cube([-0.8, -20, -0.8], [1.6, 66, 1.6], 'wood')
    for y in (4, 16, 28, 38):
        g.cube([-1.1, y, -1.1], [2.2, 1.2, 2.2], 'iron_trim')
    g.cube([-1.5, 44, -1.5], [3.0, 2.4, 3.0], 'iron_trim')
    for i, (z, y, w) in enumerate(((0, 46, 1.2), (-1.4, 49, 1.2), (-3.0, 51.6, 1.1), (-4.8, 53.6, 1.0), (-6.8, 55.0, 0.9), (-8.8, 55.8, 0.8))):
        g.cube([-0.3, y, z - 0.6], [0.6, 3.4 - i * 0.3, 1.8], 'steel')
    g.cube([-0.3, 44.6, 0.6], [0.6, 6.0, 1.4], 'steel')
    g.cube([-0.3, 49.5, 0.2], [0.6, 4.0, 1.0], 'steel')
    for i, y in enumerate((42, 39.2, 36.4)):
        g.cube([-0.3 + (i - 1) * 0.5, y - 6, 0.9 + i * 0.6], [0.6, 7 + i, 0.5], 'cloth_dark')
    d.bone('cloak', 'rider_torso', [0, 29.6 + RY, -0.6])
    d.cube('cloak', [-7.6, 12.0 + RY, -0.8], [15.2, 18, 1.2], 'cloth_dark')
    d.bone('cloak2', 'cloak', [0, 12.0 + RY, -0.2])
    d.cube('cloak2', [-10.0, -4.0 + RY, -0.4], [20.0, 16.4, 1.0], 'cloth_dark')
    d.bone('cloak3', 'cloak2', [0, -4.0 + RY, 0.0])
    d.cube('cloak3', [-11.0, -20.0 + RY, -0.6], [22.0, 16.4, 0.9], 'cloth_dark')
    _fringe(d, 'cloak3', -11.0, -19.6 + RY, -0.6, 22.0, 14, (3, 5.2, 2.2, 6.4, 4, 3.2, 7))

    return d


def _fringe_x(d, bone, x, y0, z0, w, n, rnd_len, thick, mat='cloth_dark'):
    """A shaggy hem along Z (a flank drape): n ragged strips."""
    step = w / n
    for i in range(n):
        ln = rnd_len[i % len(rnd_len)]
        d.cube(bone, [x, y0 - ln, z0 + i * step], [thick, ln, step * 0.8], mat)


K = 0.86


def _scale(d, k):
    """Scales what has been built so far (the mount) about the origin."""
    for b in d.extra.bones:
        b.pivot = [v * k for v in b.pivot]
        for c in b.cubes:
            c.origin = [v * k for v in c.origin]
            c.size = [v * k for v in c.size]
            if c.pivot is not None:
                c.pivot = [v * k for v in c.pivot]
