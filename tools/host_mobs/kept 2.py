"""Helvar's kept, as variants of his castle's own soldiers (Block Factory's Bosses' Soul Knight Wither Skeleton and Soul
Skeleton, read and modified by derive.py). Each keeps its base's body, painting and walk; what makes it this soldier is added.

Soul Knight base (vertical arms, fists at y ~14, helm to y 39.5): the Legionary, the Standard-Bearer, the Dirge Drummer.
Soul Skeleton base (pale bone, arms turned 90 degrees, head to y 34.7): the Archer, the Scroll Binder, the Soul Clerk.
Front is -Z. Hand cubes are world-aligned offsets from the fist (x to the mob's left, y up, z back).
"""
from derive import Derived


def _crest(d):
    d.bone('crest', 'head', [0, 39.4, 0])
    d.cube('crest', [-0.6, 39.3, -3.6], [1.2, 2.6, 7.6], 'teal_cloth')
    d.cube('crest', [-0.6, 34.4, 3.5], [1.2, 5, 1.4], 'teal_cloth')


def _crown(d, y=39.4):
    for i, x in enumerate((-3.4, -1.6, 0.4, 2.2)):
        d.cube('head', [x, y, -4.3], [1.1, (2.2, 3.6, 3.6, 2.2)[i], 1.1], 'iron_trim')
    d.cube('head', [-4.4, y - 0.4, -4.4], [8.8, 0.8, 8.8], 'trim')


def legionary():
    """Rank and file of his castle: the Soul Knight Wither Skeleton, its body and painting kept. Added: the soul caged in its ribs
    (a window in the breastplate), a crest of soul fire, a court cape, and a tower shield bearing the seal."""
    d = Derived('kept_legionary', 'soul_knight').soft()
    d.eyes()
    d.cage()
    # the crest: soul fire standing on the helm (bone 'crest' flickers)
    d.bone('crest', 'head', [0, 39.4, 0])
    d.cube('crest', [0, 39.0, -3.4], [0, 6.0, 7.4], 'soulflame')
    d.cube('crest', [-2.4, 39.0, 0.2], [4.8, 4.6, 0], 'soulflame')
    d.cube('head', [-0.6, 39.2, -4.4], [1.2, 0.8, 8.8], 'plate')
    # the court cape, in two pieces that stream
    d.bone('cape', 'torso', [0, 29.6, 2.4])
    d.cube('cape', [-4.6, 19.0, 2.4], [9.2, 10.8, 0.5], {'south': 'cloth_seal', 'north': 'cloth', '*': 'cloth'})
    d.cube('cape', [-5.0, 28.6, 1.4], [10.0, 1.4, 1.6], 'chain')
    d.bone('cape2', 'cape', [0, 19.0, 2.5])
    d.cube('cape2', [-4.8, 8.4, 2.5], [9.6, 10.6, 0.5], {'south': 'cloth_tatter', 'north': 'cloth_tatter', '*': 'cloth'})
    # the tower shield, the seal on its face, held at the left fist
    s = d.hand('shield', 'left_arm')
    s.cube([-3.8, -10, -4.0], [10, 21, 1.4], {'north': 'plate_seal', 'south': 'wood', '*': 'plate'})
    s.cube([-4.2, 10.6, -4.4], [10.8, 1.2, 2.2], 'plate')
    s.cube([-4.2, -10.6, -4.4], [10.8, 1.2, 2.2], 'plate')
    s.cube([-4.4, -10.6, -4.4], [1.0, 22.4, 2.2], 'plate_lames')
    s.cube([5.8, -10.6, -4.4], [1.0, 22.4, 2.2], 'plate_lames')
    for i in range(4):
        s.cube([-2.6 + i * 2.8, 11.8, -3.8], [0.8, 1.4, 0.8], 'steel')
    s.cube([-0.8, -1.0, -2.6], [1.6, 2.0, 2.6], 'leather')
    return d


def standard_bearer():
    """A crowned knight of the line carrying the great standard (drawn 1.2x by the renderer); a war-horn at his hip."""
    d = Derived('standard_bearer', 'soul_knight').soft()
    d.eyes()
    d.cage()
    d.drop('sword')
    _crown(d)
    h = d.hand('standard', 'right_arm')
    h.cube([-0.6, -14, -0.6], [1.2, 80, 1.2], 'wood')
    h.cube([-0.8, -14.6, -0.8], [1.6, 1.2, 1.6], 'iron')
    for y in (18, 34, 50):
        h.cube([-0.75, y, -0.75], [1.5, 1, 1.5], 'iron')
    h.cube([-9.6, 57, -0.8], [19.2, 1.4, 1], 'iron')
    for x in (-10.2, 9.4):
        h.cube([x, 56.6, -1.1], [1, 2.2, 1.6], 'brass')
    h.cube([-2, 66, -1.9], [4, 4, 3.6], 'skull')
    h.cube([-2.4, 69.6, -2.2], [4.8, 0.8, 4.2], 'trim')
    for i, x in enumerate((-2.1, -0.4, 1.3)):
        h.cube([x, 70.4, -1.5], [0.8, (2, 3, 2)[i], 0.8], 'iron_trim')
    P = h.pivot
    # the cloth in two pieces that stream, two pennant tails (world-aligned: the knight's arm is upright)
    d.bone('cloth', 'standard', [P[0], P[1] + 57, P[2]])
    d.cube('cloth', [P[0] - 9, P[1] + 43, P[2] - 0.2], [18, 14, 0.4], {'north': 'cloth_seal', 'south': 'cloth_seal', '*': 'cloth'})
    d.bone('cloth2', 'cloth', [P[0], P[1] + 43, P[2]])
    d.cube('cloth2', [P[0] - 9, P[1] + 30, P[2] - 0.2], [18, 13, 0.4], {'north': 'cloth_tatter', 'south': 'cloth_tatter', '*': 'cloth'})
    for i, x in enumerate((-9, 6)):
        d.bone('tail%d' % i, 'cloth2', [P[0] + x + 1.5, P[1] + 30, P[2]])
        d.cube('tail%d' % i, [P[0] + x, P[1] + 22, P[2] - 0.15], [3, 8, 0.3], 'teal_cloth')
    d.bone('horn', 'torso', [5, 19, -1])
    d.cube('horn', [4.6, 14.5, -2.6], [1.8, 5, 1.8], 'horn', 0, [0, 0, 25], [5, 19, -1])
    d.cube('horn', [4.2, 11.6, -3.0], [2.6, 2.6, 2.6], 'horn', 0, [0, 0, 25], [5, 19, -1])
    d.cube('torso', [-5.2, 28.6, -2.6], [10.4, 2.2, 5.2], 'cloth')                 # mantle of his court
    return d


def dirge_drummer():
    """The host's drummer: a knight of the castle grown huge (1.35x), a war-drum of soul-slate wood and stretched hide on his
    belly, a femur in each fist, soul candles burning on his shoulders, crowned."""
    d = Derived('dirge_drummer', 'soul_knight', 'wither').soft()
    d.eyes()
    d.cage()
    d.drop('sword')
    # a round war-drum (stepped so it reads round), its head to the front with the seal burned in, iron hoops, cyan cords
    # worn low on the belly and tipped up toward his hands, so the head (and the seal on it) faces up and out
    d.bone('drum', 'torso', [0, 19, -3.0], [-32, 0, 0])
    d.cube('drum', [-5.5, 15.0, -9.4], [11, 7, 6.4], 'drum')                       # an octagon of three boxes: it reads round
    d.cube('drum', [-4.5, 14.0, -9.55], [9, 9, 6.7], {'north': 'drumskin', '*': 'drum'})
    d.cube('drum', [-3.5, 13.0, -9.4], [7, 11, 6.4], 'drum')
    d.cube('drum', [-5.8, 12.8, -9.9], [11.6, 11.4, 0.7], {'north': None, 'south': None, '*': 'iron'})
    d.cube('drum', [-5.8, 12.8, -3.5], [11.6, 11.4, 0.7], {'north': None, 'south': None, '*': 'iron'})
    for x in (-4.5, 3.5):                                                             # straps over the shoulders
        d.cube('torso', [x, 22, -2.6], [1, 8, 0.6], 'strap')
    for side, arm in (('l', 'left_arm'), ('r', 'right_arm')):
        st = d.hand('stick_' + side, arm)
        st.cube([-0.6, -0.6, -9], [1.2, 1.2, 9], 'bone')
        st.cube([-1.1, -1.1, -10.6], [2.2, 2.2, 2.2], 'bone')
    for x in (4.2, -5.4):                                                             # soul candles on the pauldrons
        d.cube('torso', [x, 30, -0.6], [1.2, 3, 1.2], 'candle')
        d.cube('torso', [x + 0.6, 33, -1.2], [0, 2.6, 1.2], 'flame')
    _crown(d)
    return d


def _hood(d, top, deep=False, mat='cloth'):
    """A hood over the skull: a cap, two side flaps and a back, a brim over the brow; the face stays open (the skull shows)."""
    d.bone('hood', 'head', [0, top, 0])
    d.cube('hood', [-4.7, top - 2.6, -4.7], [9.4, 3.0, 9.4], {'*': mat, 'down': None})
    for x in (-4.7, 3.7):
        d.cube('hood', [x, top - 9.2, -4.3], [1.0, 6.8, 8.8], mat)
    d.cube('hood', [-4.7, top - 9.6, 3.7], [9.4, 7.2, 1.0], mat)
    d.cube('hood', [-4.7, top - 3.4, -5.0], [9.4, 1.2, 1.0], mat)                       # the brim
    d.cube('hood', [-2.0, top - 1.0, 4.2], [4.0, 3.0, 2.0], mat, 0, [-25, 0, 0], [0, top - 1, 4.2])  # the point
    if deep:
        d.cube('hood', [-4.7, top - 5.6, -5.6], [9.4, 2.4, 1.2], mat, 0, [20, 0, 0], [0, top - 3.4, -5.0])


def _mantle(d, y, mat='cloth'):
    d.bone('mantle', 'torso', [0, y, 0])
    d.cube('mantle', [-5.0, y - 2.6, -2.7], [10.0, 2.8, 5.4], mat)
    d.cube('mantle', [-4.6, y - 6.0, -2.9], [9.2, 3.6, 0.4], 'cloth_tatter')
    d.cube('mantle', [-4.6, y - 7.6, 2.5], [9.2, 5.2, 0.4], 'cloth_tatter')


def archer():
    """Pale, hooded, a mantle on its shoulders; a recurved greatbow of bone strung with soul-light (the string glows), and a
    quiver of soul-fletched arrows on its back."""
    d = Derived('kept_archer', 'soul_skeleton').soft()
    d.eyes()
    d.cage(outer=None, rows=(0.04, 0.42), cols=(0.18, 0.82))
    d.drop('sword')
    b = d.hand('bow', 'left_arm')
    b.cube([-1.2, -2.6, -2.2], [2.4, 5.2, 2.4], 'leather')                               # the grip
    for y0, y1, z, mat in ((2.4, 7.0, -1.1, 'bone'), (7.0, 11.0, -0.2, 'bone'), (11.0, 14.0, 1.0, 'bone'), (14.0, 16.0, 2.4, 'brass'),
                           (-7.0, -2.4, -1.1, 'bone'), (-11.0, -7.0, -0.2, 'bone'), (-14.0, -11.0, 1.0, 'bone'), (-16.0, -14.0, 2.4, 'brass')):
        b.cube([-1.0, y0, z - 1.0], [2.0, y1 - y0, 2.0], mat)
    for y in (16.0, -16.6):                                                                # soul embers at the tips
        b.cube([-0.4, y, 2.2], [0.8, 0.6, 0.8], 'eye')
    b.cube([-0.12, -16.0, 3.3], [0.24, 32.0, 0.24], 'soul')                               # the string
    d.bone('quiver', 'torso', [0, 22, 2.4])
    d.cube('quiver', [-1.6, 13.5, 2.2], [3.2, 12, 3.2], {'*': 'leather', 'up': 'void'}, 0, [0, 0, -25], [0, 22, 2.4])
    d.cube('quiver', [-1.8, 15.5, 2.0], [3.6, 1.2, 3.6], 'brass', 0, [0, 0, -25], [0, 22, 2.4])
    for i, x in enumerate((-0.9, 0.3, -0.3)):
        d.cube('quiver', [x, 25.5, 2.6 + i * 0.6], [0.6, 3.5, 0.6], 'bone', 0, [0, 0, -25], [0, 22, 2.4])
        d.cube('quiver', [x - 0.3, 28.6, 2.4 + i * 0.6], [1.2, 2.2, 1.0], 'flame', 0, [0, 0, -25], [0, 22, 2.4])
    d.cube('torso', [-4.3, 18.0, -2.5], [1.2, 9.0, 5.0], 'strap', 0, [0, 0, 32], [0, 22, 0])  # the quiver's strap
    _hood(d, 35.2)
    _mantle(d, 26.8)
    return d


def scroll_binder():
    """His Binder: a charred skeleton in the court's long robe and a deep hood, its eyes bound with a strip of an old page (one
    eye left bare, burning). A bandolier of scroll cases crosses its chest, a great case rides its back, and it reads a Summoner
    Scroll open in its hand (the sheet unrolls); what it reads stands up."""
    d = Derived('scroll_binder', 'soul_skeleton', 'wither').soft()
    d.eyes()
    d.cage(outer=None, rows=(0.04, 0.42), cols=(0.18, 0.82))
    d.drop('sword')
    d.bone('robe', 'torso', [0, 15, 0])
    d.cube('robe', [-4.6, 1.5, -2.6], [9.2, 13.5, 5.2], {'north': 'cloth_seal', '*': 'cloth_tatter', 'up': None})
    d.bone('robe_back', 'torso', [0, 15, 2.6])
    d.cube('robe_back', [-4.2, 0.5, 2.6], [8.4, 14.5, 0.6], 'cloth_tatter')
    d.cube('head', [-4.25, 30.6, -4.25], [8.5, 1.6, 8.5], 'parch_plain', 0.05)               # the blindfold
    d.cube('head', [-0.5, 29.2, 4.3], [1.0, 3.0, 0.3], 'parch_plain', 0, [12, 0, 0], [0, 31, 4.3])  # its loose end
    _hood(d, 35.2, deep=True)
    for i in range(4):                                                                      # the bandolier
        d.cube('torso', [-3.4 + i * 2.0, 26.0 - i * 2.2, -3.2], [1.4, 2.6, 1.4], 'leather', 0, [0, 0, -38], [0, 22, -2.6])
        d.cube('torso', [-3.5 + i * 2.0, 28.4 - i * 2.2, -3.3], [1.6, 0.5, 1.6], 'brass', 0, [0, 0, -38], [0, 22, -2.6])
    d.cube('torso', [-1.8, 13.5, 2.4], [3.6, 14, 3.6], 'leather', 0, [0, 0, -18], [0, 21, 2.4])  # the great case
    d.cube('torso', [-2.1, 27.0, 2.1], [4.2, 1.8, 4.2], 'brass', 0, [0, 0, -18], [0, 21, 2.4])
    d.cube('torso', [-2.1, 13.0, 2.1], [4.2, 1.2, 4.2], 'brass', 0, [0, 0, -18], [0, 21, 2.4])
    sc = d.hand('scroll', 'right_arm')
    sc.cube([-0.8, -0.8, -3], [1.6, 1.6, 6], 'wood')
    sc.cube([-1.1, -0.9, -2.6], [2.2, 1.8, 5.2], 'parch_plain')
    sheet = d.hand('sheet', 'right_arm', 'scroll')
    sheet.cube([-0.2, -12, -2.4], [0.3, 11.5, 4.8], 'parch')
    return d


def soul_clerk():
    """Helvar's scribe of the kept: a crowned skeleton that drifts above the ground in a robe that trails to nothing, his ledger
    open on its left arm, a bone quill in its right, keys at its belt, soul candles on its shoulders."""
    d = Derived('soul_clerk', 'soul_skeleton').soft()
    d.eyes()
    d.cage(outer=None, rows=(0.04, 0.42), cols=(0.18, 0.82))
    d.drop('sword')
    d.drop('right_leg')
    d.drop('left_leg')
    d.bone('robe', 'torso', [0, 15, 0])
    d.cube('robe', [-4.8, 6, -2.8], [9.6, 9.5, 5.6], {'north': 'cloth_seal', '*': 'cloth'})
    d.bone('robe2', 'robe', [0, 6, 0])
    d.cube('robe2', [-4.2, 0, -2.4], [8.4, 6, 4.8], 'cloth_tatter')
    d.bone('robe3', 'robe2', [0, 0, 0])
    d.cube('robe3', [-3.4, -5, -1.8], [6.8, 5, 3.6], 'cloth_dark')
    _crown(d, 35.1)
    for x in (4.0, -5.2):
        d.cube('torso', [x, 27.6, -0.6], [1.2, 2.6, 1.2], 'candle')
        d.cube('torso', [x + 0.6, 30.2, -1.2], [0, 2.4, 1.2], 'flame')
    d.bone('keys', 'torso', [3.2, 15.5, -2.4])
    d.cube('keys', [3.0, 11, -2.6], [0.6, 4.5, 0.6], 'chain')
    for i, (x, y) in enumerate(((2.2, 8.5), (3.6, 9.4), (2.8, 10.6))):
        d.cube('keys', [x, y, -2.8 - i * 0.1], [1.2, 3, 0.4], 'brass')
    led = d.hand('ledger', 'left_arm')
    led.cube([-6, 0.5, -9], [6, 0.8, 8], 'book')
    led.cube([0, 0.5, -9], [6, 0.8, 8], 'book')
    led.cube([-5.6, 1.3, -8.6], [5.6, 0.6, 7.2], 'parch')
    led.cube([0, 1.3, -8.6], [5.6, 0.6, 7.2], 'parch')
    q = d.hand('quill', 'right_arm')
    q.cube([-0.25, -0.5, -9], [0.5, 0.5, 10], 'bone')
    q.cube([-0.25, -0.5, -10], [0.5, 0.5, 1], 'eye')
    q.cube([0, -0.5, 1], [0, 2.5, 5], 'flame')
    return d


def war_banner():
    """A War Banner of his camp: a pole of black wood with his flag on a crossbar, a crowned skull at its head with soul fire on it,
    chains from the bar's ends, and a soul brazier on a tripod at its foot. (A prop: it does not walk.)"""
    from derive import Prop
    d = Prop('war_banner')
    d.bone('all', None, [0, 0, 0])
    d.bone('pole', 'all', [0, 0, 0])
    d.cube('pole', [-0.8, 0, -0.8], [1.6, 68, 1.6], 'wood')
    for y in (14, 30, 46):
        d.cube('pole', [-1.0, y, -1.0], [2.0, 1.0, 2.0], 'iron')
    for i, (x, z) in enumerate(((-2.4, -0.6), (0.9, 1.6), (1.0, -2.6))):                 # a cairn of the dead at its foot
        d.cube('pole', [x, 0, z], [3.2, 3.2, 3.2], {'north': 'skull', '*': 'bone'}, 0, [0, i * 47, 0], [x + 1.6, 1.6, z + 1.6])
    d.cube('pole', [-11, 59.4, -0.7], [22, 1.4, 1.4], 'wood')                              # the crossbar
    for x in (-11.6, 10.6):
        d.cube('pole', [x, 59.1, -1.0], [1.0, 2.0, 2.0], 'brass')
        d.cube('pole', [x + 0.2, 48.0, -0.3], [0.6, 11.2, 0.6], 'chain')
    d.cube('pole', [-2.5, 68, -2.5], [5, 5, 5], {'north': 'skull', '*': 'bone'})          # the skull at its head, crowned
    for i, x in enumerate((-2.4, -0.6, 1.2)):
        d.cube('pole', [x, 73, -2.6], [1.2, (1.6, 2.6, 1.6)[i], 1.2], 'brass')
    d.bone('finial', 'pole', [0, 73, 0])
    d.cube('finial', [0, 73, -2.4], [0, 6, 4.8], 'soulflame')
    d.cube('finial', [-2.0, 73, 0], [4.0, 5, 0], 'soulflame')
    # the flag, in two pieces that stream, and two tails
    d.bone('cloth', 'pole', [0, 59.4, 0])
    d.cube('cloth', [-9, 39.4, -0.2], [18, 20, 0.4], {'north': 'cloth_seal', 'south': 'cloth_seal', '*': 'cloth'})
    d.bone('cloth2', 'cloth', [0, 39.4, 0])
    d.cube('cloth2', [-9, 28.4, -0.15], [18, 11, 0.3], {'north': 'cloth_tatter', 'south': 'cloth_tatter', '*': 'cloth'})
    for i, x in enumerate((-9, 6)):
        d.bone('tail%d' % i, 'cloth2', [x + 1.5, 28.4, 0])
        d.cube('tail%d' % i, [x, 20.4, -0.1], [3, 8, 0.2], 'cloth_tatter')
    # the brazier: an iron bowl on a tripod in front of the pole, burning
    d.bone('brazier', 'all', [0, 0, -6])
    for i in range(3):
        a = i * 2.094 + 0.5
        import math
        x, z = math.cos(a) * 2.6, -6 + math.sin(a) * 2.6
        d.cube('brazier', [x - 0.4, 0, z - 0.4], [0.8, 10.5, 0.8], 'iron', 0, [math.sin(a) * 14, 0, -math.cos(a) * 14], [x, 10, z])
    d.cube('brazier', [-3.4, 9.6, -9.4], [6.8, 2.6, 6.8], 'plate_trim')
    d.cube('brazier', [-2.9, 11.6, -8.9], [5.8, 0.8, 5.8], 'soul')
    d.bone('flames', 'brazier', [0, 12.2, -6])
    d.cube('flames', [0, 12.2, -9.0], [0, 8, 6], 'soulflame')
    d.cube('flames', [-3.0, 12.2, -6], [6, 7, 0], 'soulflame')
    return d
