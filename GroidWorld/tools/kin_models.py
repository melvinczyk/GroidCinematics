"""The Delve's set mobs, wave 3 (docs/delve/KIN.md): five new mobs for every dungeon, each a pack mob's own GeckoLib model and painting (read
from its mod's jar: tools/jar_hosts.py), re-shaded bone by bone onto its set's materials, with parts kit-bashed on from the host's own faces
(tools/variant_kit.py; docs/MOB_ART.md). The host's own animations ride along (bones keep their names); clips of ours are in tools/kin_anims.py.

    python3 tools/bb_variants.py sheet <id> out.png        (MODELS are registered with bb_variants)
    python3 tools/bb_variants.py anims <id> out.png         (our clips only; the host's play as shipped)
    python3 tools/bb_variants.py export <id>
"""
import jar_hosts as J
from variant_kit import Variant
from wave2_models import at, at2, wbox  # noqa: F401

# host name: (jar glob, model name in the jar or None, texture hint or None)
HOSTS = {
    'shriekbat': ('More Critters*.jar', None, None),
    'ancient_custodian': ('More Critters*.jar', None, None),
    'nameless_hanged': ('The_Graveyard*.jar', None, None),
    'ossuary': ('The_Graveyard*.jar', None, None),
    'sacraphague': ('metus_oblita*.jar', None, None),
}


def hosts():
    for n, (j, m, h) in HOSTS.items():
        if n not in J.JAR_HOSTS:
            J.add(n, j, m, h)


# ================================================================ The Ancient Keep (sculk) ================================================================
# Set palette: deepslate dominant, iron and dark oak secondary, sculk (the soul ramp) as the accent where it grows (seams, joints, hems), one or two
# soulfire-lit points. Family anchor (the Keep's own mobs): deepslate with sculk-teal light.

def shriekwing():
    """Shriekwing (Shriekbat; flyer): a keep bat grown through with sculk. Deepslate scales on the body, iron-grey wing membranes with bone
    fingers along their leading edges, a deepslate crest and brow, a barbed tail, and its throat a sculk shrieker: a bone collar round the
    lit mouth (its one lit point: the shriek lives there)."""
    hosts()
    v = Variant('shriekbat', rows=64)
    v.skin([('eyes', 'soulfire'), ('echo_hole', 'soul'), ('ear', 'deepslate', (2, 6)), ('wing2', 'shroud', (2, 6)), ('wing1', 'shroud', (2, 6)),
            ('tail', 'deepslate', (1, 5)), ('body', 'deepslate', (1, 6))])
    # the throat: a shrieker's bone collar framing the lit mouth (the signature: rule 22)
    v.cube('echo_hole', [-3.5, 9.5, -3.6], [7, 1, 1], 'bone/soft@ear')
    v.cube('echo_hole', [-3.5, 15, -3.6], [7, 1, 1], 'bone/soft@ear')
    v.pair('echo_hole', 'echo_hole', [2.75, 10.5, -3.6], [0.75, 4.5, 1], 'bone/soft@ear')
    v.cube('echo_hole', [-2, 11, -3.4], [4, 3.5, 0.5], 'soulfire/lens')
    # crest and brow: deepslate spines down the back, a heavy brow over the eyes
    v.cube('body', [-4, 15.5, -3.2], [8, 1.5, 6.4], 'deepslate/soft@body')
    v.cube('body', [-5, 10, -3.4], [10, 1, 1], 'deepslate/soft@body')
    for y, h in ((16.5, 3), (13, 2.5), (9, 2)):
        v.cube('body', [-0.75, y, 2.5], [1.5, h, 1.5], 'deepslate/soft@ear')
        v.cube('body', [-0.5, y + h, 2.75], [1, 1, 1], 'bone/soft@ear')
    v.pair('body', 'body', [4.5, 5, -2.5], [1.5, 6, 5], 'deepslate/soft@body')        # flank scales
    # the wings' bones: a finger along the leading edge of each segment, a claw at the wrist, tapering
    v.pair('l_wing1', 'r_wing1', [5.5, 14.5, 2.5], [14, 1, 1], 'bone/soft@ear')
    v.pair('l_wing2', 'r_wing2', [19.5, 14.5, 2.5], [9, 0.75, 0.75], 'bone/soft@ear')
    v.pair('l_wing2', 'r_wing2', [28.5, 14.6, 2.6], [4, 0.5, 0.5], 'bone/soft@ear')
    v.pair('l_wing1', 'r_wing1', [18.75, 15.5, 2.5], [1, 2, 1], 'bone/soft@ear')
    v.pair('l_wing1', 'r_wing1', [18.95, 17.5, 2.7], [0.6, 1, 0.6], 'bone/soft@ear')
    v.pair('l_wing1', 'r_wing1', [5.5, 13, 2.6], [3, 2.5, 0.8], 'deepslate/soft@body')   # shoulder scale where the wing meets the body
    # the tail's barb: a tapering bone head
    v.cube('tail', [-1.5, -21, 2.5], [3, 2, 1], 'bone/soft@ear')
    v.cube('tail', [-1, -23, 2.6], [2, 2, 0.8], 'bone/soft@ear')
    v.cube('tail', [-0.5, -24.5, 2.7], [1, 1.5, 0.6], 'bone/soft@ear')
    return v


def resonant_custodian():
    """Resonant Custodian (Ancient Custodian; defender, advanced): the Keep's custodian made a bell of stone. A tuning fork of iron rises
    from its crown (the silhouette change), a resonator band of riveted iron rings its middle, iron cranks replace its side screws, and its
    face holds a sculk core that brightens as it soaks up blows (the signature: what it takes, it gives back)."""
    hosts()
    v = Variant('ancient_custodian', rows=96, width=256)
    v.skin([('eyes', 'soul'), ('screw', 'iron', (2, 6)), ('leg', 'deepslate', (1, 6))])
    tip = 'top_segment'
    # the tuning fork: a stem, a yoke, two tines tapering up (rule 11: shaped ends)
    v.cube(tip, [-2, 51, -2], [4, 3, 4], 'iron/soft@screw')
    v.cube(tip, [-6, 54, -1.5], [12, 2, 3], 'iron/soft@screw')
    v.pair(tip, tip, [3.5, 56, -1.5], [2.5, 10, 3], 'iron/soft@screw')
    v.pair(tip, tip, [3.75, 66, -1.25], [2, 4, 2.5], 'iron/soft@screw')
    v.pair(tip, tip, [4, 70, -1], [1.5, 2, 2], 'iron/soft@screw')
    v.pair(tip, tip, [4.25, 72, -0.75], [1, 1.5, 1.5], 'iron/soft@screw')
    v.cube(tip, [-1, 55, -2.6], [2, 2, 0.6], 'soulfire/lens')                  # a sculk bead where the tines meet
    # the resonator band round its middle: two rings of plate, rivets at the corners (rule 9)
    mid = 'middle_segment'
    v.cube(mid, [-11.75, 36, -11.75], [23.5, 2, 23.5], 'iron/soft@screw')
    v.cube(mid, [-11.75, 41, -11.75], [23.5, 1.5, 23.5], 'iron/soft@screw')
    for x, z in ((-11.25, -12.25), (10.25, -12.25)):
        for y in (36.5, 41.25):
            v.cube(mid, [x, y, z], [1, 1, 0.5], 'steel/soft@screw')
    # the cranks: the side screws turned into geared iron hand-wheels (mirrored)
    v.pair('l_screw', 'r_screw', [17, 32, -4.5], [1.5, 9, 9], 'iron/soft@screw')
    v.pair('l_screw', 'r_screw', [17, 35.5, -6], [1.5, 2, 12], 'iron/soft@screw')
    v.pair('l_screw', 'r_screw', [18.5, 35.5, -1], [1, 2, 2], 'steel/soft@screw')
    # its feet shod in iron
    for L, R, z in (('f_l_leg', 'f_r_leg', -8.5), ('b_l_leg', 'b_r_leg', 1.5)):
        v.pair(L, R, [1.5, 0, z], [7, 2, 7], 'iron/soft@screw')
    return v


def gibbeted():
    """The Gibbeted (Nameless Hanged; disruptor): a keep prisoner left hanging in an iron gibbet. The cage's bars round its body and head,
    iron shackles on its wrists and ankles, sculk grown over its shoulders, its rope swapped for a hanging chain. Cut down (its chain struck
    through), it crawls out of the cage after you."""
    hosts()
    v = Variant('nameless_hanged', rows=64)
    v.skin([('head', 'host'), ('rope', 'iron', (1, 6)), ('arm', 'shroud', (1, 6)), ('leg', 'shroud', (1, 6)), ('body', 'shroud', (1, 6))])
    c = v.bone('gibbet', 'body', [0, 24, 0])                                    # the cage hangs from the chain with the body
    v.cube(c, [-5.5, 33.5, -5.5], [11, 1, 11], 'iron/soft@rope')                # crown ring
    v.cube(c, [-5.5, 22.5, -5.5], [11, 1, 11], 'iron/soft@rope')                # shoulder ring
    v.cube(c, [-5.5, 6, -5.5], [11, 1, 11], 'iron/soft@rope')                   # hip ring
    for x, z in ((-5.5, -5.5), (4.75, -5.5), (-5.5, 4.75), (4.75, 4.75)):
        v.cube(c, [x, 7, z], [0.75, 26.5, 0.75], 'iron/soft@rope')              # corner bars
    for x in (-2.25, 1.5):
        v.cube(c, [x, 7, -5.6], [0.75, 15.5, 0.6], 'iron/soft@rope')            # front bars (the face shows between them)
        v.cube(c, [x, 7, 5], [0.75, 26.5, 0.6], 'iron/soft@rope')
    v.cube(c, [-0.5, 34.5, -0.5], [1, 2, 1], 'iron/soft@rope')                  # the hook up to the chain
    v.cube(c, [-1.5, 36.5, -0.5], [3, 0.75, 1], 'iron/soft@rope')
    v.pair('left_arm', 'right_arm', [3.8, 12, -2.2], [4.4, 2, 4.4], 'iron/soft@rope')     # shackles
    v.pair('left_leg', 'right_leg', [-0.2, 0.5, -2.2], [4.4, 2, 4.4], 'iron/soft@rope')
    v.pair('left_arm', 'right_arm', [3.8, 22, -2.2], [4.4, 2.5, 4.4], 'soul/cloth@arm')   # sculk over the shoulders
    v.pair('body', 'body', [1.5, 20, -3.2], [2.5, 4, 0.5], 'soul/cloth@arm')
    return v


def echo_reliquary():
    """Echo Reliquary (Ossuary; summoner): a reliquary of the keep's dead on a deepslate plinth, ribs of bone round a sculk heart (its lit
    point). It raises the echo of each foe that falls near it. Corner pillars capped in chiseled deepslate, sculk running down its seams."""
    hosts()
    v = Variant('ossuary', rows=64)
    v.skin([('rib', 'bone', (2, 6)), ('bb_main', 'deepslate', (1, 6))])
    # the heart inside the rib cage (the signature: what raises the echoes)
    v.cube('rib_cage', [-2.5, 11, -1.5], [5, 4.5, 4], 'soulfire/lens')
    v.cube('rib_cage', [-1.5, 15.5, -0.5], [3, 1, 2], 'soul/soft@bb_main')
    # the plinth: a wider stepped base, corner pillars with caps
    v.cube('bb_main', [-9, 0, -9], [18, 1.5, 18], 'deepslate/dark@bb_main')
    for x, z in ((-9.5, -9.5), (7, -9.5), (-9.5, 7), (7, 7)):
        v.cube('bb_main', [x + 0.25, 1.5, z + 0.25], [2, 9, 2], 'deepslate/dark@bb_main')
        v.cube('bb_main', [x, 10.5, z], [2.5, 1.5, 2.5], 'iron/dark@bb_main')
        v.cube('bb_main', [x + 0.5, 12, z + 0.5], [1.5, 1, 1.5], 'iron/soft@bb_main')
    v.pair('bb_main', 'bb_main', [3, 4, -8.3], [1, 6, 0.5], 'soul/cloth@bb_main')       # sculk down the front seams
    return v


def hollowmaw():
    """The Hollowmaw (Sacraphague; miniboss): the keep's glutton, a maw on long legs that eats its own to grow. Deepslate plates over a
    sculk-dark hide, sculk tendrils on its back, bone teeth, and its throat lit (the signature: what it eats, you can see go down)."""
    hosts()
    v = Variant('sacraphague', rows=96)
    v.skin([('jaw', 'bone', (2, 6)), ('neck', 'soul', (1, 5)), ('leg', 'deepslate', (1, 6)), ('tail', 'deepslate', (1, 5)),
            ('bodyfed', 'soul', (1, 5)), ('body', 'deepslate', (1, 6))])
    # the throat glow, set back between the jaws (rule 22: the maw is where to look)
    at(v, 'headmain1', [-2.5, 21.5, -12], [5, 3, 1], 'soulfire/lens')
    # deepslate plates down the spine, layered, each overlapping the next
    for i, (y, z) in enumerate(((26.5, 0), (25, 4.5), (22.5, 8.5), (19.5, 12))):
        at(v, 'body1', [-4.5 + i * 0.5, y, z - 1], [9 - i, 1.5, 4.5], 'deepslate/soft@leg')
        at(v, 'body1', [-0.75, y + 1.5, z], [1.5, 2.5 - i * 0.3, 1.5], 'bone/soft@jaw')
    # sculk tendrils rising off the shoulders in pairs (sensors' horns)
    at(v, 'body1', [3, 26, -2], [1.5, 5, 1.5], 'soul/soft@neck', pair=True)
    at(v, 'body1', [3.25, 31, -1.75], [1, 2, 1], 'soulfire/lens', pair=True)
    # bone spurs on the long legs' knees
    at2(v, 'legleft3', 'legright3', [12, 15, -15], [1.5, 3, 1.5], 'bone/soft@jaw')
    at2(v, 'legleft3', 'legright3', [12.25, 18, -14.75], [1, 1.5, 1], 'bone/soft@jaw')
    return v


MODELS = {
    'shriekwing': shriekwing,
    'resonant_custodian': resonant_custodian,
    'gibbeted': gibbeted,
    'echo_reliquary': echo_reliquary,
    'hollowmaw': hollowmaw,
}

HOST = {'shriekwing': 'shriekbat', 'resonant_custodian': 'ancient_custodian', 'gibbeted': 'nameless_hanged', 'echo_reliquary': 'ossuary',
        'hollowmaw': 'sacraphague'}
