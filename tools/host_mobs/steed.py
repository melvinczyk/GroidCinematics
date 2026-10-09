"""The Wither Steed: a Cavalier's mount. A warhorse's skeleton in wither bone, a soul fire burning in its ribcage, barded
in Helvar's black plate with his seal on the caparison; soul fire for a mane, a tail and at every fetlock.
Front is -Z, the ground is y 0; the saddle is at y 28 (the rider sits there).
"""
from atlas import Model
from shapes import side

PLATE_SIDE = {'*': 'plate', 'down': 'dark'}


def build():
    m = Model('wither_steed', 128)
    m.bone('root', None, [0, 0, 10])
    m.bone('body', 'root', [0, 20, 0])

    # spine, sternum, the soul fire inside, the ribs around it
    m.cube('body', [-1.5, 25, -13], [3, 2, 26], 'wbone')
    m.cube('body', [-1.5, 14, -10], [3, 2, 15], 'wbone')
    m.cube('body', [-3.5, 16.5, -9], [7, 8, 15], 'soulfire')
    for sx in (1, -1):
        for i in range(6):
            z = -9 + i * 2.6
            side(m, 'body', sx, 3.3, 16, z, 1.2, 10, 1.2, 'wbone', r=[0, 0, -10], p=[4, 26, z])
        # caparison: Helvar's cloth over the flanks, his seal on it
        side(m, 'body', sx, 5.2, 21, -4, 0.5, 7, 8, {'east': 'seal', 'west': 'cloth', '*': 'cloth'})
    # pelvis and crupper plate, chest plate (peytral) with a trim, the saddle
    m.cube('body', [-4, 17.5, 6], [8, 8, 7], 'wbones')
    m.cube('body', [-5, 24.5, 5], [10, 3, 9], 'plate_trim', 0.1)
    m.cube('body', [-5.5, 14, -14], [11, 11, 3.5], {'north': 'plate_orn', '*': 'plate_trim'})
    m.cube('body', [-4.5, 26.5, -5], [9, 1.5, 9], 'plate')
    m.cube('body', [-4, 28, 2], [8, 2.5, 2], 'plate_trim')          # cantle
    m.cube('body', [-3, 28, -5], [6, 2, 1.5], 'plate_trim')         # pommel

    # neck: wither-bone vertebrae under overlapping plates (crinet), a soul fire mane
    m.bone('neck', 'body', [0, 25, -11], [30, 0, 0])
    m.cube('neck', [-1.5, 24, -13], [3, 13, 3], 'wbone')
    for i, y in enumerate((25, 28.5, 32)):
        m.cube('neck', [-2.5, y, -14.2], [5, 4, 3.5], {'north': 'plate_trim', '*': 'plate'}, 0.05 * i)
    m.bone('mane', 'neck', [0, 25, -10.5])
    m.cube('mane', [0, 23, -10.8], [0, 19, 8], 'flame')
    m.cube('mane', [-0.6, 27, -10.2], [0, 14, 6], 'flame')
    m.cube('mane', [0.6, 25, -10.2], [0, 15, 6], 'flame')

    # head: a long horse skull under a chanfron with Helvar's crown spikes; eyes burning in deep sockets
    m.bone('head', 'neck', [0, 37, -12], [22, 0, 0])
    m.cube('head', [-3, 34, -21], [6, 6, 9], 'wbone')
    m.cube('head', [-2.2, 34.5, -26], [4.4, 4.5, 5.5], 'wbone')
    m.cube('head', [-3.5, 39, -22], [7, 1.5, 10], {'up': 'plate_orn', '*': 'plate'})        # chanfron
    m.cube('head', [-2, 37.2, -26.5], [4, 2.2, 5], 'plate')                                  # nose guard
    for sx in (1, -1):
        side(m, 'head', sx, 2.7, 36.5, -19.5, 0.6, 1.4, 2.4, 'void')
        side(m, 'head', sx, 2.95, 36.8, -19, 0.4, 0.8, 1.4, 'eye')
        # Helvar's crown, swept back as horns: a plated base, a long bone tip
        horn = m.bone('horn_' + ('l' if sx > 0 else 'r'), 'head', [2.2 * sx, 40, -14], [-110, 0, -14 * sx])
        side(m, horn, sx, 1.4, 39.5, -14.8, 1.8, 4, 1.8, 'plate_trim')
        side(m, horn, sx, 1.7, 43.5, -14.5, 1.2, 4, 1.2, 'wbone')
        side(m, horn, sx, 1.95, 47.5, -14.25, 0.7, 2.5, 0.7, 'plate')
    m.cube('head', [-0.5, 40.5, -20], [1, 3, 1.2], 'plate', 0, [-20, 0, 0], [0, 40.5, -19.5])
    m.cube('head', [0, 40, -19], [0, 6, 6], 'flame')                                          # plume
    m.bone('jaw', 'head', [0, 34.5, -14])
    m.cube('jaw', [-2, 32.5, -25.5], [4, 2, 11], 'wbone')
    m.cube('jaw', [-1.6, 34.3, -25.3], [3.2, 0.8, 3], 'bone')                               # teeth

    # tail: soul fire in two pieces that sway
    m.bone('tail', 'body', [0, 25, 13], [12, 0, 0])
    m.cube('tail', [-1, 22.5, 12.5], [2, 3, 4], 'wbone')
    m.bone('tail2', 'tail', [0, 23, 16])
    m.cube('tail2', [0, 9, 13], [0, 17, 6], 'flame')
    m.cube('tail2', [-3, 10, 15.5], [6, 15, 0], 'flame')

    # legs
    def leg(name, x, z, hind):
        top = 20 if hind else 19
        for sx, s in ((1, 'l'), (-1, 'r')):
            up = m.bone('%s_%s' % (name, s), 'body', [x * sx, top, z])
            lo = m.bone('%s_low_%s' % (name, s), up, [x * sx, 10, z])
            if hind:
                side(m, up, sx, x - 1.5, 10, z - 2, 3, 10, 4, 'wbone')
                side(m, up, sx, x + 1.3, 12, z - 2.5, 0.8, 8, 5, {'east': 'plate_orn', '*': 'plate'})
            else:
                side(m, up, sx, x - 1.5, 10, z - 1.5, 3, 9, 3, 'wbone')
                side(m, up, sx, x - 1.8, 13, z - 2.2, 3.6, 5, 1, 'plate')
                side(m, up, sx, x - 1.75, 9, z - 1.75, 3.5, 2.5, 3.5, 'plate_trim')
            side(m, lo, sx, x - 1, 3, z - 1, 2, 7.5, 2, 'wbone')
            side(m, lo, sx, x - 1.5, 0, z - 1.5, 3, 3, 3, {'*': 'plate', 'up': 'dark', 'down': 'dark'})
            side(m, lo, sx, x, 1.5, z - 2.5, 0, 6, 5, 'flame')                       # fetlock fire
            m.cube(lo, [x * sx - 2.5, 1.5, z], [5, 6, 0], 'flame')

    leg('leg_f', 3.5, -9, False)
    leg('leg_b', 3.5, 9.5, True)
    return m
