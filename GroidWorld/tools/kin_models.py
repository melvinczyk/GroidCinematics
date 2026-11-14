"""The Delve's set mobs, wave 3 (docs/delve/KIN.md): five new mobs for every dungeon, each a pack mob's own GeckoLib model and painting (read
from its mod's jar: tools/jar_hosts.py), re-shaded bone by bone onto its set's materials, with parts kit-bashed on from the host's own faces
(tools/variant_kit.py; docs/MOB_ART.md). The host's own animations ride along (bones keep their names); clips of ours are in tools/kin_anims.py.

    python3 tools/bb_variants.py sheet <id> out.png        (MODELS are registered with bb_variants)
    python3 tools/bb_variants.py anims <id> out.png         (our clips only; the host's play as shipped)
    python3 tools/bb_variants.py export <id>
"""
import jar_hosts as J
from variant_kit import Variant
from wave2_models import at, at2, local, wbox  # noqa: F401

# host name: (jar glob, model name in the jar or None, texture hint or None)
HOSTS = {
    'shriekbat': ('More Critters*.jar', None, None),
    'ancient_custodian': ('More Critters*.jar', None, None),
    'nameless_hanged': ('The_Graveyard*.jar', None, None),
    'ossuary': ('The_Graveyard*.jar', None, None),
    'sacraphague': ('metus_oblita*.jar', None, None),
    'gladius': ('EnemyExpansion*.jar', None, None),
    'vampflyer': ('EnemyExpansion*.jar', None, None),
    'drone': ('EnemyExpansion*.jar', None, None),
    'scorpion': ('EnemyExpansion*.jar', None, None),
    'tarantula': ('EnemyExpansion*.jar', None, None),
    'ghoul': ('The_Graveyard*.jar', None, None),
    'ee_slugger': ('EnemyExpansion*.jar', 'slugger', None),
    'ee_fly': ('EnemyExpansion*.jar', 'fly', None),
    'mc_dripper': ('More Critters*.jar', 'dripper', None),
}


# repo hosts (models shipped in our assets): name: (geo, texture, animations) under assets/
DW = 'mebahelcreaturesdwarven/'
REPO = {
    'dw_centurion': (DW + 'geo/dwarven_centurion.geo.json', DW + 'textures/entity/dwarven_centurion/dwarven_centurion.png', DW + 'animations/dwarven_centurion.animation.json'),
    'dw_sphere': (DW + 'geo/dwarven_sphere.geo.json', DW + 'textures/entity/dwarven_sphere/dwarven_sphere_texture.png', DW + 'animations/dwarven_sphere.animation.json'),
    'dw_spider': (DW + 'geo/dwarven_spider.geo.json', DW + 'textures/entity/dwarven_spider/dwarven_spider_texture.png', DW + 'animations/dwarven_spider.animation.json'),
    'dw_guardian': (DW + 'geo/dwarven_spider_guardian.geo.json', DW + 'textures/entity/dwarven_spider/dwarven_spider_guardian_texture.png',
                    DW + 'animations/dwarven_spider_guardian.animation.json'),
    'dw_pipe': (DW + 'geo/dwemer_metal_pipe_gear.geo.json', DW + 'textures/block/dwemer_metal_pipe.png', DW + 'animations/dwemer_metal_pipe_gear.animation.json'),
    'dw_chest': (DW + 'geo/dwemer_chest.geo.json', DW + 'textures/block/dwemer_chest_texture.png', DW + 'animations/dwemer_chest.animation.json'),
}


def hosts():
    import variant_kit as VK
    for n, (j, m, h) in HOSTS.items():
        if n not in J.JAR_HOSTS:
            J.add(n, j, m, h)
    for n, (g, t, _) in REPO.items():
        VK.HOSTS.setdefault(n, ('repo', g, t))


def anim_file(vid):
    """The host's own animation file for a mob of ours."""
    import os
    import variant_kit as VK
    hosts()
    h = HOST[vid]
    if h in REPO:
        return os.path.join(VK.RES, REPO[h][2])
    return J.files(h)[2]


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


# ================================================================ The Labyrinth of Asterion (bronze) ================================================================
# Set palette: bronze dominant, mazesteel and brick-red cloth secondary, ember (Greek fire) as the lit point. Family anchor (the Immortals and
# the maze's beasts): worked bronze.

def aspis_twin_shield():
    """Aspis Twin-Shield (Gladius; defender, elite): a maze champion with a round bronze aspis strapped to each forearm and a brick-red
    horsehair crest over its helm. It turns both shields to you and walks in behind them; it bashes with them. The Gladius's own face
    tendrils kept, as a beard of red horsehair."""
    hosts()
    v = Variant('gladius', rows=96)
    v.skin([('tentacle', 'brick', (1, 5)), ('head', 'bronze', (1, 6)), ('arm', 'mazesteel', (1, 6)), ('leg', 'bronze', (1, 6)),
            ('torso', 'bronze', (1, 6))])
    # the crest: a plume of horsehair from brow to nape on a bronze ridge (centred)
    v.cube('head', [-1, 55, -7], [2, 1.5, 10], 'bronze/soft@head')
    v.cube('head', [-1, 56.5, -6], [2, 4, 9], 'brick/cloth@tentacle')
    v.cube('head', [-0.75, 60.5, -4], [1.5, 1.5, 6], 'brick/cloth@tentacle')
    v.cube('head', [-1, 47, 3.5], [2, 9, 3], 'brick/cloth@tentacle')        # the tail of the plume down the nape
    v.pair('head', 'head', [5.9, 44, -8], [1, 7, 4], 'bronze/soft@head')   # cheek guards
    # the twin aspides: round shields from three crossing stacks, a bronze rim, a raised boss, on the outside of each forearm
    for L, R, x in (('leftarm', 'rightarm', 16),):
        v.pair(L, R, [x, 14, -7], [1.5, 14, 14], 'bronze/soft@torso')
        v.pair(L, R, [x, 16, -9], [1.5, 10, 18], 'bronze/soft@torso')
        v.pair(L, R, [x, 12, -5], [1.5, 18, 10], 'bronze/soft@torso')
        v.pair(L, R, [x + 1.5, 18, -3], [1, 6, 6], 'mazesteel/soft@arm')
        v.pair(L, R, [x + 2.5, 19.5, -1.5], [1, 3, 3], 'bronze/soft@head')
    v.pair('leftleg', 'rightleg', [4.5, 2, -3.6], [7, 10, 1], 'bronze/soft@torso')   # greaves
    v.cube('torso', [-11, 22, -3.5], [22, 3, 7], 'brick/cloth@tentacle')               # the war belt and its kilt
    for x in (-9.5, -5.5, -1.5, 2.5, 6.5):
        v.cube('torso', [x, 15, -3.6], [3, 7, 0.6], 'brick/cloth@tentacle')
    return v


def stymphalian_harpy():
    """Stymphalian Harpy (Vampflyer; flyer, ranged): one of the maze's bronze-feathered birds. Wings of bronze feathers it sheds as darts, a
    bronze crest, taloned feet, a hide body and a pale bone face; its eyes lit Greek-fire."""
    hosts()
    v = Variant('vampflyer', rows=64)
    v.skin([('wing', 'bronze', (1, 6)), ('ear', 'bronze', (2, 6)), ('head', 'bone', (1, 6)), ('leg', 'bronze', (1, 5)), ('arm', 'hide', (1, 6)),
            ('torso', 'hide', (1, 6))])
    v.cube('head', [-0.75, 35.5, -4], [1.5, 2, 7], 'bronze/soft@wing')               # crest
    v.cube('head', [-0.5, 37.5, -2], [1, 1.5, 4], 'bronze/soft@wing')
    v.pair('leftleg', 'rightleg', [1, 0, 2.5], [3, 1, 2], 'bone/soft@head')          # talons forward
    v.pair('leftleg', 'rightleg', [1.25, 0, 1.5], [0.75, 0.75, 1], 'bone/soft@head')
    v.pair('leftleg', 'rightleg', [3, 0, 1.5], [0.75, 0.75, 1], 'bone/soft@head')
    return v


def bronze_cicada():
    """Bronze Cicada (Drone; support): one of Hephaestus's song-engines. A bronze-plated body, verdigris wings, a resonator drum on its back
    (its lit point and its weak point: the song lives there) that mends every foe near it while it sings."""
    hosts()
    v = Variant('drone', rows=64)
    v.skin([('wing', 'verdigris', (2, 6)), ('antenna', 'bronze', (2, 6)), ('head', 'bronze', (1, 6)), ('arms', 'mazesteel', (1, 5)),
            ('stinger', 'bronze', (2, 6)), ('tail', 'bronze', (1, 6)), ('torso', 'bronze', (1, 6))])
    t = 'torso'
    at(v, t, [-2.5, 17.8, -5], [5, 1.5, 5], 'bronze/soft@head')                  # the drum: a rim, the lit membrane, a cap
    at(v, t, [-2, 19.3, -4.5], [4, 1, 4], 'ember/lens')
    at(v, t, [-1.5, 20.3, -4], [3, 0.75, 3], 'bronze/soft@head')
    at(v, t, [2.5, 17.5, -4.5], [0.75, 2, 4], 'mazesteel/soft@arms', pair=True)
    v.pair('antenna', 'antenna', [3.6, 18.5, -13.2], [1, 1, 1], 'bronze/soft@head')
    return v


def maze_scorpion():
    """Maze Scorpion (Scorpion; skirmisher): a labyrinth scorpion in mazesteel plate with bronze-banded claws, its sting a bronze barb lit
    with venom-fire (the tell: it glows before the strike)."""
    hosts()
    v = Variant('scorpion', rows=64)
    v.skin([('stingerhead', 'bronze', (1, 6)), ('stinger', 'mazesteel', (1, 6)), ('arm', 'mazesteel', (1, 6)), ('head', 'mazesteel', (1, 6)),
            ('torso', 'mazesteel', (1, 6)), ('l', 'bronze', (1, 5)), ('r', 'bronze', (1, 5))])
    at(v, 'stingerhead_r1', [-1, 24.2, -2.6], [2, 1.5, 2], 'ember/lens')
    at(v, 'torso', [-4.5, 12, -4], [9, 1, 8], 'bronze/soft@stingerhead')        # bronze bands over the back
    at(v, 'head', [-5.5, 11.5, -11], [11, 1, 3], 'bronze/soft@stingerhead')
    at(v, 'head', [3.5, 12, -11.5], [1, 1.5, 1], 'bronze/soft@stingerhead', pair=True)
    return v


def arachne():
    """Arachne, the Thread-Weaver (Tarantula; miniboss): the maze's weaver. A great black spider, a bronze tragic mask over its face (its eyes
    lit Greek-fire), bronze bands on its legs and abdomen, and a bronze spindle wound with pale thread across its back: the silk it strings
    the room with comes off it."""
    hosts()
    v = Variant('tarantula', rows=96)
    v.skin([('head', 'mazesteel', (1, 6)), ('buttox', 'dark', (1, 5)), ('leg', 'mazesteel', (1, 6)), ('torso', 'mazesteel', (1, 6))])
    # the mask: a bronze face proud of the head's front, a heavy brow, two lit eyes, the mouth's grief line
    v.cube('head', [-4.5, 4.5, -14], [9, 9, 1], 'bronze/soft@head')
    v.cube('head', [-5, 12.5, -14.4], [10, 1.5, 1.2], 'bronze/soft@head')
    v.pair('head', 'head', [1, 9, -14.3], [2, 1.5, 0.5], 'ember/lens')
    v.cube('head', [-2, 5.5, -14.3], [4, 1, 0.5], 'mazesteel/soft@head')
    v.pair('head', 'head', [4.5, 6, -13.5], [1, 6, 2], 'bronze/soft@head')
    # bronze bands over the abdomen (black-figure ware: dark ground, bronze bands)
    for z in (4, 9, 14):
        v.cube('buttox', [-8.4, 4.5, z], [16.8, 12.4, 1], 'bronze/soft@head')
    # the spindle: a bronze shaft across the back, a thick wind of thread, finials at both ends
    v.cube('buttox', [-9, 17.5, 8], [18, 2, 2], 'bronze/soft@head')
    v.cube('buttox', [-5, 16.5, 7], [10, 4, 4], 'linen/calm@buttox')
    v.cube('buttox', [-4, 16.25, 6.5], [8, 4.5, 5], 'linen/calm@buttox')
    v.cube('buttox', [-6, 16.75, 7.5], [12, 3, 3], 'linen/calm@buttox')
    v.pair('buttox', 'buttox', [9, 17, 7.5], [1.5, 3, 3], 'bronze/soft@head')
    v.cube('buttox', [-0.5, 7, 17], [1, 3, 1], 'linen/calm@buttox')          # the thread trailing from the spinneret
    for L, R, (x, y, z) in (('leftleg1', 'rightleg1', (6, 8, -8)), ('leftleg2', 'rightleg2', (9, 8.5, -1)), ('leftleg3', 'rightleg3', (10, 8.5, 5)),
                            ('leftleg4', 'rightleg4', (8, 8.5, 10))):
        at2(v, L, R, [x, y, z], [2.5, 2.5, 2.5], 'bronze/soft@head')
    return v


# ================================================================ The Dwemer Ruin (brass) ================================================================
# Set palette: Mebahel's own brass dominant (its painted faces kept: rule 27), iron, steel and leather secondary, the aether's warm glow as the
# lit point (tesla only where lightning is the mechanic, molten where the forge is). Family anchor: brass. Hosts are Mebahel's own models in our
# assets (REPO), so every added part is painted from that artist's faces.

def arc_spider():
    """Arc Spider (Dwarven Spider; disruptor): a worker spider re-fitted as a fence post. A coil mast rises off its back, copper wound round
    an iron core with an aether-blue arc ball on top (its lit point: the arc leaves from there), copper contacts on its knees. Two of them
    string a crackling arc between their masts; whoever crosses it is shocked."""
    hosts()
    v = Variant('dw_spider', rows=48, width=64)
    m = v.bone('mast', 'body', [0, 17, 2.5])
    v.cube(m, [-2, 17, 0.5], [4, 1.5, 4], 'host@body')                          # the foot of the mast, bolted to the back
    v.cube(m, [-0.75, 18.5, 1.75], [1.5, 7, 1.5], 'iron/soft@body')            # the iron core
    for y in (19, 20.75, 22.5):                                                # copper windings, tapering up
        k = (y - 19) / 3.5
        w = 3.5 - k
        v.cube(m, [-w / 2, y, 2.5 - w / 2], [w, 1.25, w], 'copper/soft@body')
    v.cube(m, [-1.5, 25.5, 1], [3, 0.75, 3], 'host@body')                       # the brass collar under the ball
    v.cube(m, [-1.25, 26.25, 1.25], [2.5, 2.5, 2.5], 'tesla/lens')               # the arc ball
    v.cube(m, [-1.75, 26.75, 1.75], [3.5, 1.5, 1.5], 'tesla/lens')
    v.cube(m, [-0.75, 28.75, 1.75], [1.5, 0.75, 1.5], 'host@body')               # the cap
    v.pair(m, m, [1.5, 26, 2.25], [0.5, 3, 0.5], 'host@body')                    # brass cage bars round the ball
    v.pair(m, m, [2, 17.5, 1.5], [1, 3, 2], 'iron/soft@body')                  # insulator fins either side of the foot
    # copper contacts on the knees of the straight legs and the turned ones
    v.pair('Foot', 'Foot4', [10.35, 10.7, -1.03], [3, 0.75, 2], 'copper/soft@body')
    at2(v, 'Foot2', 'Foot5', [8.1, 10.4, -4.4], [3, 0.75, 2], 'copper/soft@body')
    at2(v, 'Foot3', 'Foot6', [8.1, 10.4, 2.4], [3, 0.75, 2], 'copper/soft@body')
    return v


def coffer_mimic():
    """Coffer Mimic (Dwarven Spider under a Dwemer coffer; ambusher): one of the Ruin's strongboxes that was never a box. It stands on the
    floor as a coffer, its legs folded under it; walk up and the spider's legs unfold, the hatch on its top flips open on a furnace-lit gut
    ringed with brass teeth (its lit point and its weak point), and it bites. Brass dominant (the coffer's own paint), iron teeth, the gut lit."""
    hosts()
    import os
    import variant_kit as VK
    v = Variant('dw_spider', rows=128, width=64)
    v.hide('body', 'right_arm', 'right_forearm', 'left_arm', 'left_forearm', 'gyroscope', 'between')
    chest = REPO['dw_chest']
    v.graft(os.path.join(VK.RES, chest[0]), os.path.join(VK.RES, 'mebahelcreaturesdwarven/textures/block/dwemer_chest.png'), 'body',
            [0.05, 7.5, 0.03], 'coffer_', rotation=None)
    # the gut under the hatch, lit; a dark throat ring round it (rule 22: where to hit)
    v.cube('body', [-3, 19.6, -3], [6, 0.75, 6], 'iron/dark@Leg')
    v.cube('body', [-2.25, 20.1, -2.25], [4.5, 0.6, 4.5], 'molten/lens')
    # teeth round the hatch rim, iron, pointing in
    for z in (-2.6, -0.6, 1.4):
        v.pair('body', 'body', [2.9, 21.2, z], [0.75, 1.25, 0.75], 'steel/soft@Leg')
    for x in (-1.6, 0.85):
        v.cube('body', [x, 21.2, -3.4], [0.75, 1.25, 0.75], 'steel/soft@Leg')
        v.cube('body', [x, 21.2, 2.65], [0.75, 1.25, 0.75], 'steel/soft@Leg')
    # iron hinge straps down its front and back, rivet-capped
    for z in (-6.5, 6.0):
        v.pair('body', 'body', [3.5, 9, z], [1, 11, 0.5], 'iron/soft@Leg')
    return v


def dwarven_bellows():
    """Dwarven Bellows (Dwarven Sphere; support): a Sphere taken off the line and given a forge bellows to carry. A brass-boarded leather
    bellows rides its back, pleated, with a pressure lens on the top board (its lit point and weak point) and a tall exhaust over its
    shoulder; twin vents either side. Every few seconds it pumps: a cloud of hot steam that mends and hastens every construct round it.
    Its sword and crossbow are gone: it has nothing to fight with but its fists."""
    hosts()
    v = Variant('dw_sphere', rows=64)
    v.hide('dwemer_sword', 'crossbow_arrow')
    lp = lambda w: [round(x, 3) for x in local(v, 'torso', w)]
    b = v.bone('bellows', 'torso', lp([0, 30, 2.5]))
    bt = v.bone('bellows_mid', 'bellows', lp([0, 32.5, 2.5]))
    tp = v.bone('bellows_top', 'bellows', lp([0, 35.5, 2.5]))
    at(v, b, [-5, 28, 2.5], [10, 1, 9], 'host@torso')                           # bottom board
    at(v, b, [-4.5, 29, 3], [9, 1.5, 8], 'leather/cloth@torso')                # pleats (leather), each narrower between
    at(v, bt, [-4, 30.5, 3.5], [8, 1.25, 7], 'leather/dark@torso')
    at(v, bt, [-4.5, 31.75, 3], [9, 1.5, 8], 'leather/cloth@torso')
    at(v, tp, [-4, 33.25, 3.5], [8, 1.25, 7], 'leather/dark@torso')
    at(v, tp, [-5, 34.5, 2.5], [10, 1, 9], 'host@torso')                         # top board
    at(v, tp, [-2, 35.5, 5], [4, 0.75, 4], 'iron/soft@torso')                   # the lens's iron rim, the lens
    at(v, tp, [-1.5, 35.9, 5.5], [3, 0.6, 3], 'glow/lens')
    at(v, b, [-1, 28, 11.5], [2, 2, 1.5], 'host@torso')                          # the nozzle at its tail, then the exhaust up over its head
    at(v, b, [-1, 30, 11.5], [2, 18, 1.5], 'host@torso')
    at(v, b, [-1.5, 48, 11.25], [3, 1, 2], 'iron/soft@torso')
    at(v, b, [-1.25, 49, 11.4], [2.5, 0.75, 1.75], 'iron/dark@torso')
    at(v, b, [3.5, 31, 3], [1.5, 8, 1.5], 'host@torso', pair=True)                # twin vents
    at(v, b, [3.25, 39, 2.75], [2, 0.75, 2], 'iron/soft@torso', pair=True)
    at(v, 'torso', [3.2, 29, 2], [0.75, 7, 1], 'leather/cloth@torso', pair=True)  # leather straps to its shoulders
    return v


def crucible_guardian():
    """Crucible Guardian (Spider Guardian; elite): a guardian that tends the Ruin's forge. An iron crucible of molten brass rides its back in a
    brass cradle (its lit point: the melt shows over the rim), a pour spout at the front, heat shields on its forelegs. It rears and
    sloshes the melt in a cone ahead of it that leaves the floor burning. Strike the crucible while it is tipped and it spills on itself."""
    hosts()
    v = Variant('dw_guardian', rows=64, width=128)
    c = v.bone('crucible', 'body', [0, 25, 4])
    v.cube(c, [-4, 25, 0], [8, 5, 8], 'iron/soft@body')                         # the pot, round from crossing stacks
    v.cube(c, [-5, 25.5, 1], [10, 4, 6], 'iron/soft@body')
    v.cube(c, [-3, 25.5, -1], [6, 4, 10], 'iron/soft@body')
    v.cube(c, [-4.5, 30, -0.5], [9, 1, 9], 'iron/dark@body')                    # the rim, the melt inside it
    v.cube(c, [-3.5, 30.1, 0.5], [7, 0.75, 7], 'molten/lens')
    v.cube(c, [-1, 29.5, -2.5], [2, 1.5, 2.5], 'iron/soft@body')                # the pour spout, forward, shaped to a lip
    v.cube(c, [-0.75, 29.25, -3.5], [1.5, 1, 1], 'iron/soft@body')
    v.pair(c, c, [5, 24.5, 2.5], [1.5, 4, 3], 'host@body')                       # the brass cradle arms and their pins
    v.pair(c, c, [6.5, 27, 3.25], [1, 1.5, 1.5], 'steel/soft@body')
    v.cube(c, [-3, 24.25, 1], [6, 0.75, 6], 'host@body')                         # the cradle's floor
    v.cube(c, [-0.5, 30.3, -3.4], [1, 0.4, 1.4], 'molten/lens')                 # melt brimming at the spout's lip
    v.cube(c, [-4.25, 26, -0.25], [8.5, 0.75, 0.5], 'host@body')                 # a brass band round the pot's waist
    v.cube(c, [-1.5, 27.25, -1.2], [3, 0.6, 0.3], 'molten/lens')                  # a lit crack in the pot's front: the heat inside
    return v


def pressure_junction():
    """Pressure Junction (Dwemer pipe-gear; hazard): a junction of the Ruin's steam mains that has woken. A brass pipe block with its mains
    running out either side (flanged, a valve wheel on each), a chimney on top, and on its face a pressure gauge (its lit point and weak
    point). It turns slowly where it stands and blows steam out of both mains as it turns: the jets sweep the room. Strike the gauge and the
    junction blows its own valves."""
    hosts()
    v = Variant('dw_pipe', rows=64, width=64)
    g = 'group2'
    for sx in (1,):
        v.pair(g, g, [6, 6, -2], [5, 4, 4], 'host@group2')                       # the mains, out either side
        v.pair(g, g, [10, 5, -3], [1, 6, 6], 'iron/soft@group2')                 # flanges at their mouths
        v.pair(g, g, [11, 6.5, -1.5], [0.75, 3, 3], 'iron/dark@group2')          # the dark bore
        v.pair(g, g, [7.75, 10, -0.5], [1, 1.5, 1], 'iron/soft@group2')          # valve stems and wheels
        v.pair(g, g, [6.75, 11.5, -1.5], [3, 0.5, 3], 'steel/soft@group2')
        v.pair(g, g, [7.75, 11.5, -2.5], [1, 0.5, 5], 'steel/soft@group2')
    v.cube(g, [-2.5, 14, -2.5], [5, 4, 5], 'host@group2')                         # the chimney, stepped, a soot cap
    v.cube(g, [-2, 18, -2], [4, 3, 4], 'host@group2')
    v.cube(g, [-3, 21, -3], [6, 1, 6], 'iron/soft@group2')
    v.cube(g, [-2, 21.5, -2], [4, 0.6, 4], 'iron/dark@group2')
    v.cube(g, [-3, 4.5, -9], [6, 6, 1], 'iron/soft@group2')                       # the gauge: an iron bezel, a lit dial, a needle
    v.cube(g, [-2, 5.5, -9.5], [4, 4, 0.5], 'glow/lens')
    v.cube(g, [-0.25, 7.25, -9.75], [0.5, 2, 0.25], 'iron/dark@group2')
    v.cube(g, [-0.5, 7, -9.8], [1, 0.5, 0.3], 'steel/soft@group2')
    v.cube(g, [-7, 1, -9], [14, 1, 18], 'iron/soft@group2')                       # an iron footing it is bolted to
    v.pair(g, g, [6, 2, -9], [1, 1, 1], 'steel/soft@group2')
    v.pair(g, g, [6, 2, 8], [1, 1, 1], 'steel/soft@group2')
    return v


# ================================================================ The Toxic Caves (lead and waste) ================================================================
# Set palette: lead dominant, radrock and hazard ochre secondary, waste green only where the waste is (rods, casks, sacs, vents): rule 20 keeps it
# to an accent. Family anchor: lead (shielding, aprons, casks) with ochre straps.

def isotope_lugger():
    """Isotope Lugger (Ghoul; defender): a hunched waste worker hugging a lead-lined cask to its chest. Lead plate on its hump, ochre straps,
    the cask's lit inspection window (its signature: strike or shoot the cask and it overloads into a pool that burns its own side too).
    It walks in behind the cask."""
    hosts()
    v = Variant('ghoul', rows=96)
    v.skin([('head', 'hide', (1, 6)), ('jaw', 'bone', (1, 6)), ('arm', 'hide', (1, 6)), ('leg', 'radrock', (1, 6)), ('foot', 'radrock', (1, 6)),
            ('body', 'lead', (1, 6))])
    c = v.bone('cask', 'body', [0, 15, -15])
    at(v, c, [-4, 7, -19], [8, 14, 8], 'lead/soft@body_r')                     # the cask, round from crossing stacks
    at(v, c, [-5, 8, -18], [10, 12, 6], 'lead/soft@body_r')
    at(v, c, [-3, 8, -20], [6, 12, 10], 'lead/soft@body_r')
    for y in (9, 17.5):                                                        # ochre hoops
        at(v, c, [-5.25, y, -18.25], [10.5, 1.25, 6.5], 'ochre/soft@body_r')
    at(v, c, [-1.5, 11.5, -20.6], [3, 4.5, 0.6], 'acid/lens')                   # the inspection window, iron-rimmed
    at(v, c, [-2, 11, -20.4], [4, 0.5, 0.5], 'iron/dark@body_r')
    at(v, c, [-2, 16, -20.4], [4, 0.5, 0.5], 'iron/dark@body_r')
    at(v, c, [-1.5, 21, -16.5], [3, 1, 3], 'iron/soft@body_r')                  # the valve on its lid
    at(v, c, [-2.5, 22, -15.5], [5, 0.5, 1], 'iron/soft@body_r')
    at(v, 'upper_body', [-5.5, 28, -6], [11, 2, 8], 'lead/soft@body_r')          # lead plate over the hump, its straps
    at(v, 'upper_body', [-6, 26, -5], [1, 4, 6], 'ochre/cloth@body_r', pair=True)
    return v


def rod_slinger():
    """Rod Slinger (Slugger; ranged): a waste handler in a lead apron and respirator, throwing spent fuel rods from a quiver on its back. The
    rods (its only glow) stick in the floor and pulse until knocked over."""
    hosts()
    v = Variant('ee_slugger', rows=64)
    v.skin([('head', 'hide', (1, 6)), ('arm', 'ochre', (1, 6)), ('leg', 'lead', (1, 5)), ('body', 'lead', (1, 6))])
    v.cube('head', [-3, 32.5, -5], [6, 3.5, 1], 'lead/soft@body')               # respirator, filters, goggles
    v.pair('head', 'head', [2.5, 32.5, -6], [2, 2.5, 2], 'iron/soft@body')
    v.cube('head', [-4.25, 36, -4.6], [8.5, 1.75, 0.6], 'iron/dark@body')
    v.pair('head', 'head', [1, 36.25, -4.9], [2.25, 1.25, 0.4], 'iron/soft@body')
    v.cube('body', [-4.5, 14, -2.8], [9, 14, 0.8], 'lead/cloth@body')            # the apron, ochre bib straps
    v.pair('body', 'body', [2.75, 27, -2.9], [1.25, 5, 0.6], 'ochre/cloth@body')
    v.cube('body', [-2.5, 20, 3], [5, 11, 3], 'lead/soft@body')                  # the quiver, rods standing out of it
    v.cube('body', [-2.75, 30, 2.75], [5.5, 1, 3.5], 'ochre/soft@body')
    for x in (-1.75, 0.75):
        v.cube('body', [x, 31, 3.75], [1, 4, 1], 'acid/lens')
    v.cube('body', [-0.5, 31, 4.25], [1, 5, 1], 'acid/lens')
    v.pair('leftarm', 'rightarm', [5, 15, -2.5], [5, 3, 5.5], 'lead/soft@body')   # lead gauntlets
    v.pair('leftleg', 'rightleg', [-0.3, 0, -2.4], [5.4, 3, 5.6], 'lead/soft@body')   # boots
    return v


def fallout_fly():
    """Fallout Fly (Fly; flyer): a cave fly grown fat on the waste, its abdomen a swollen sac that glows through its plates (its lit point:
    what it drops on you). Radrock-dark body, lead plates on its back, a proboscis."""
    hosts()
    v = Variant('ee_fly', rows=48, width=64)
    v.skin([('wing', 'host'), ('legs', 'radrock', (1, 5)), ('body', 'radrock', (1, 6))])
    v.cube('body', [-3, 5, 5], [6, 5, 4], 'radrock/soft@body')                  # the abdomen sac behind, round, lit underneath
    v.cube('body', [-2, 4.5, 6], [4, 6, 3], 'radrock/soft@body')
    v.cube('body', [-2.5, 4.2, 5.5], [5, 0.6, 3.5], 'acid/lens')
    v.cube('body', [-1, 4.5, 9], [2, 2, 1.5], 'radrock/soft@body')               # its tip
    v.cube('body', [-3, 11, -4], [6, 0.75, 7], 'lead/soft@body')                 # lead plates over the back
    v.cube('body', [-2.5, 10.25, 3.25], [5, 0.75, 3], 'lead/soft@body')
    v.cube('body', [-0.75, 4, -6], [1.5, 1.5, 1.5], 'bone/soft@body')            # the proboscis, tapering down
    v.cube('body', [-0.5, 2.5, -6.25], [1, 1.5, 1], 'bone/soft@body')
    return v


def sulfur_shellback():
    """Sulfur Shellback (Dripper; support): a slow crawler whose shell is a sulfur crust round a living vent. It crouches and fumes: foes in
    its haze shrug off blows. Sulfur crystals rise off the crust; the vent at its crown is lit (its weak point: a heavy blow cracks it)."""
    hosts()
    v = Variant('mc_dripper', rows=64)
    v.skin([('tail', 'ochre', (1, 6)), ('arm', 'radrock', (1, 5)), ('leg', 'radrock', (1, 5)), ('body', 'ochre', (1, 6))])
    b = 'body'
    v.B(b)['cubes'] = [c for c in v.B(b)['cubes'] if c['size'] != [7, 9, 0]]    # the crown spike gives way to the vent
    v.cube(b, [-2.5, 21, -1.5], [5, 2.5, 5], 'radrock/soft@body')                # the vent: a stepped radrock chimney, lit throat
    v.cube(b, [-2, 23.5, -1], [4, 2, 4], 'radrock/soft@body')
    v.cube(b, [-1.5, 25.1, -0.5], [3, 0.5, 3], 'acid/lens')
    v.cube(b, [-3, 21, -2], [6, 1, 6], 'ochre/soft@tail')                        # a sulfur collar round its foot
    for x, z, h in ((4.5, -4.5, 4), (5, 0.5, 3)):                               # sulfur crystal clusters on the crust's rim, tapering (mirrored)
        v.pair(b, b, [x, 21, z], [2, h, 2], 'ochre/soft@tail')
        v.pair(b, b, [x + 0.5, 21 + h, z + 0.5], [1, 1.5, 1], 'ochre/soft@tail')
    v.pair(b, b, [6.5, 15, -1], [0.75, 3, 3], 'radrock/soft@body')              # side vents
    return v


MODELS = {
    'shriekwing': shriekwing,
    'resonant_custodian': resonant_custodian,
    'gibbeted': gibbeted,
    'echo_reliquary': echo_reliquary,
    'hollowmaw': hollowmaw,
    'aspis_twin_shield': aspis_twin_shield,
    'stymphalian_harpy': stymphalian_harpy,
    'bronze_cicada': bronze_cicada,
    'maze_scorpion': maze_scorpion,
    'arachne': arachne,
    'arc_spider': arc_spider,
    'coffer_mimic': coffer_mimic,
    'dwarven_bellows': dwarven_bellows,
    'crucible_guardian': crucible_guardian,
    'pressure_junction': pressure_junction,
    'isotope_lugger': isotope_lugger,
    'rod_slinger': rod_slinger,
    'fallout_fly': fallout_fly,
    'sulfur_shellback': sulfur_shellback,
}

HOST = {'shriekwing': 'shriekbat', 'resonant_custodian': 'ancient_custodian', 'gibbeted': 'nameless_hanged', 'echo_reliquary': 'ossuary',
        'hollowmaw': 'sacraphague', 'aspis_twin_shield': 'gladius', 'stymphalian_harpy': 'vampflyer', 'bronze_cicada': 'drone',
        'maze_scorpion': 'scorpion', 'arachne': 'tarantula',
        'arc_spider': 'dw_spider', 'coffer_mimic': 'dw_spider', 'dwarven_bellows': 'dw_sphere', 'crucible_guardian': 'dw_guardian',
        'pressure_junction': 'dw_pipe', 'isotope_lugger': 'ghoul', 'rod_slinger': 'ee_slugger', 'fallout_fly': 'ee_fly', 'sulfur_shellback': 'mc_dripper'}
