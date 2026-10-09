"""The Soul Clerk: Helvar's scribe of the kept. A hooded wraith in the dark teal of his court, crowned like its master, a
burning skull in the hood; it has no legs, only a robe that trails into tatters. Long bone hands from wide sleeves: the right
holds a bone quill whose nib burns with soul ink, the left reaches. Soul candles burn on its mantle; keys hang from its belt
(his seal is a key under a closed eye). It hovers: the model's lowest point is ~3 above y 0. Front is -Z.
"""
from atlas import Model
from shapes import side


def build():
    m = Model('soul_clerk', 128)
    m.bone('root', None, [0, 0, 0])
    m.bone('float', 'root', [0, 20, 0])

    # the robe, in three tiers that sway and trail
    m.bone('skirt', 'float', [0, 23, 0])
    m.cube('skirt', [-6, 13, -5], [12, 10, 10], 'cloth')
    m.cube('skirt', [-6.3, 21, -5.3], [12.6, 2, 10.6], 'plate_trim')                 # belt
    m.bone('skirt2', 'skirt', [0, 13, 0])
    m.cube('skirt2', [-5.5, 6, -4.5], [11, 7, 9], 'cloth_tatter')
    m.bone('skirt3', 'skirt2', [0, 6, 0])
    m.cube('skirt3', [-4.5, 2, -3.5], [9, 5, 7], 'cloth_dark')
    m.bone('keys', 'skirt', [3.5, 21, -5.4])
    m.cube('keys', [3.2, 16, -5.6], [0.6, 5, 0.6], 'chain')
    for i, (x, y) in enumerate(((2.4, 13.5), (3.9, 14.5), (2.9, 15.8))):
        m.cube('keys', [x, y, -5.8 - i * 0.1], [1.2, 3, 0.4], 'key')
        m.cube('keys', [x + 1.2, y + 0.3, -5.8 - i * 0.1], [0.8, 0.8, 0.4], 'key')

    # the body: hunched over its ledger
    m.bone('body', 'float', [0, 23, 0], [14, 0, 0])
    m.cube('body', [-5, 23, -3.5], [10, 11, 7], 'cloth')
    m.cube('body', [-7, 31, -4.5], [14, 3.5, 9], {'*': 'plate_trim', 'up': 'plate_orn'})        # mantle
    m.cube('body', [-5, 34, -4], [10, 2.5, 8], 'plate')                                         # high collar
    m.cube('body', [-1.5, 24, -3.8], [3, 7, 0.4], 'seal')                                      # a stole with his seal
    for x, h in ((4.6, 3), (5.9, 2)):                                                          # soul candles on the mantle
        m.cube('body', [x, 34.5, -1.5], [1.2, h, 1.2], 'candle')
        m.cube('body', [x + 0.6, 34.5 + h, -2.1], [0, 2.5, 1.2], 'flame')

    m.bone('cape', 'body', [0, 34, 3.6])
    m.cube('cape', [-6, 8, 3.6], [12, 26, 0.6], 'cloth_tatter')

    # the head: a hood, crowned; a burning skull in its dark
    m.bone('head', 'body', [0, 35, -0.5])
    m.cube('head', [-3.3, 34.8, -4.6], [6.6, 7, 6.6], 'void')
    m.cube('head', [-2.5, 35.4, -4.9], [5, 5.4, 5], 'skull')
    m.cube('head', [-4.5, 41.5, -6.5], [9, 2.2, 9.5], 'cloth')
    for sx in (1, -1):
        side(m, 'head', sx, 3.1, 34.3, -6.5, 1.4, 7.5, 9.5, 'cloth')
    m.cube('head', [-4.5, 34.3, 1.6], [9, 7.5, 1.4], 'cloth')
    m.cube('head', [-3, 30.5, 1.8], [6, 4, 1.4], 'cloth_tatter')                               # the hood's fall
    m.cube('head', [-4.8, 42.2, -6.8], [9.6, 1.5, 10.1], 'plate_trim')                         # crown band
    for i, x in enumerate((-4, -2, 0, 2, 4)):
        h = (2, 3, 4.5, 3, 2)[i]
        m.cube('head', [x - 0.45, 43.7, -6.6], [0.9, h, 0.9], 'plate')

    # arms: wide sleeves, long bone forearms and fingers
    for sx, s in ((1, 'l'), (-1, 'r')):
        arm = m.bone('arm_' + s, 'body', [6.2 * sx, 33, 0], [-10, 0, 8 * sx])
        side(m, arm, sx, 4.5, 24, -2.5, 4.5, 9, 5, 'cloth')
        side(m, arm, sx, 4, 20, -3.2, 5.5, 4.5, 6.4, 'cloth_tatter')
        side(m, arm, sx, 4.2, 31, -3, 5, 3, 6, 'plate_trim')                                    # pauldron
        low = m.bone('hand_' + s, arm, [6.7 * sx, 23, 0], [-30, 0, 0])
        side(m, low, sx, 6, 12, -0.7, 1.4, 11, 1.4, 'wbone')
        side(m, low, sx, 5.5, 10.5, -1.2, 2.4, 2, 2.4, 'wbone')
        for i in range(3):
            side(m, low, sx, 5.6 + i * 0.85, 5.5, -1.6 + i * 0.4, 0.55, 5, 0.55, 'bone')
        side(m, low, sx, 5.2, 8, -0.6, 0.55, 3.5, 0.55, 'bone', 0, [0, 0, -20], [5.4, 10.5, -0.4])
    # the quill, in the right hand
    m.bone('quill', 'hand_r', [-6.8, 8, -0.8], [-60, 0, 0])
    m.cube('quill', [-7.05, 1, -1.05], [0.5, 11, 0.5], 'bone')
    m.cube('quill', [-7.05, 0, -1.05], [0.5, 1, 0.5], 'eye')
    m.cube('quill', [-6.8, 7, -1.05], [0, 6, 2.5], 'flame')
    return m
