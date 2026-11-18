"""The Delve's set mobs, wave 3 (docs/delve/MOBS.md): five new mobs for every dungeon, each a pack mob's own GeckoLib model and painting (read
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
    'ee_goblin': ('EnemyExpansion*.jar', 'goblin', None),
    'ee_petriman': ('EnemyExpansion*.jar', 'petriman', None),
    'crystal_slime': ('mobcompack*.jar', 'crystallineslimenew', 'crystallineslime'),
    'mo_devolved': ('metus_oblita*.jar', 'devolved', None),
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
    if h not in REPO and h not in J.JAR_HOSTS:          # a host of ours with no clips of its own (the hazmat trooper): every clip is in kin_anims
        return None
    if h in REPO:
        return os.path.join(VK.RES, REPO[h][2])
    a = J.files(h)[2]
    if a is None:                                   # an animation file under another name, extracted by hand into the cache (crystal_slime: cslime.json)
        c = os.path.join(J.CACHE, h + '.animation.json')
        a = c if os.path.exists(c) else None
    return a


def repaint(v, rules, keep=0.2, span=(1, 6)):
    """A real repaint (docs/MOB_ART.md, "Repainting a host"): rules as v.skin's [(bone text, material[, steps or test(rgb)])], first match
    wins. Glow materials and 'host' keep their pixels (glows lit as v.skin does); every other material lays that bone's own shading on the
    material's hue-shifted twin ('<material>_hs': cool shadows, warm lights), a share of the source's colour kept. Pair it with v.p.hs = True
    so the parts added to the mob are painted on the same ramps."""
    import variant_kit as VK
    glow = [r for r in rules if r[1] in VK.GLOWS]
    if glow:
        v.skin(glow)
    out = []
    for r in rules:
        test = r[2] if len(r) > 2 and callable(r[2]) else (lambda c: True)
        if r[1] in VK.GLOWS or r[1] == 'host':
            out.append((r[0], test, None))
        else:
            out.append((r[0], test, r[1] + '_hs' if r[1] + '_hs' in VK.RAMPS else r[1]))
    v.recolor(out, keep, span=span)


GREY = lambda c: max(c) - min(c) < 28                      # Mebahel's iron and steel, as opposed to its brass


# ================================================================ The Ancient Keep (sculk) ================================================================
# Set palette: deepslate dominant, iron and dark oak secondary, sculk (the soul ramp) as the accent where it grows (seams, joints, hems), one or two
# soulfire-lit points. Family anchor (the Keep's own mobs): deepslate with sculk-teal light.

def shriekwing():
    """Shriekwing (Shriekbat; flyer): a keep bat grown through with sculk. Deepslate scales on the body, iron-grey wing membranes with bone
    fingers along their leading edges, a deepslate crest and brow, a barbed tail, and its throat a sculk shrieker: a bone collar round the
    lit mouth (its one lit point: the shriek lives there)."""
    hosts()
    v = Variant('shriekbat', rows=64)
    v.p.hs = True
    repaint(v, [('eyes', 'soulfire'), ('echo_hole', 'soul'), ('ear', 'deepslate', (2, 6)), ('wing2', 'shroud', (2, 6)), ('wing1', 'shroud', (2, 6)),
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
    v.p.hs = True
    repaint(v, [('eyes', 'soul'), ('screw', 'iron', (2, 6)), ('leg', 'deepslate', (1, 6))])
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




def echo_reliquary():
    """Echo Reliquary (Ossuary; summoner): a reliquary of the keep's dead on a deepslate plinth, ribs of bone round a sculk heart (its lit
    point). It raises the echo of each foe that falls near it. Corner pillars capped in chiseled deepslate, sculk running down its seams."""
    hosts()
    v = Variant('ossuary', rows=64)
    v.p.hs = True
    repaint(v, [('rib', 'ivory', (2, 6)), ('bb_main', 'deepslate', (1, 6))])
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
    v.p.hs = True
    repaint(v, [('jaw', 'bone', (2, 6)), ('neck', 'deepslate', (1, 5)), ('leg', 'deepslate', (1, 6)), ('tail', 'deepslate', (1, 5)),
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
    v.p.hs = True
    repaint(v, [('tentacle', 'bronze', (1, 5)), ('head', 'bronze', (1, 6)), ('arm', 'mazesteel', (1, 6)), ('leg', 'bronze', (1, 6)),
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
    v.p.hs = True
    repaint(v, [('wing', 'bronze', (1, 6)), ('ear', 'bronze', (2, 6)), ('head', 'ivory', (1, 6)), ('leg', 'bronze', (1, 5)), ('arm', 'hide', (1, 6)),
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
    v.p.hs = True
    repaint(v, [('wing', 'verdigris', (2, 6)), ('antenna', 'bronze', (2, 6)), ('head', 'bronze', (1, 6)), ('arms', 'mazesteel', (1, 5)),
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
    v.p.hs = True
    repaint(v, [('stingerhead', 'bronze', (1, 6)), ('stinger', 'mazesteel', (1, 6)), ('arm', 'mazesteel', (1, 6)), ('head', 'mazesteel', (1, 6)),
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
    v.p.hs = True
    repaint(v, [('head', 'mazesteel', (1, 6)), ('buttox', 'dark', (1, 5)), ('leg', 'mazesteel', (1, 6)), ('torso', 'mazesteel', (1, 6))])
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
    v.p.hs = True
    m = v.bone('mast', 'body', [0, 17, 2.5])
    v.cube(m, [-2, 17, 0.5], [4, 1.5, 4], 'host@body')                          # the foot of the mast, bolted to the back
    v.cube(m, [-0.75, 18.5, 1.75], [1.5, 7, 1.5], 'iron/soft@body')            # the iron core
    for y in (19, 20.75, 22.5):                                                # copper windings, tapering up
        k = (y - 19) / 3.5
        w = 3.5 - k
        v.cube(m, [-w / 2, y, 2.5 - w / 2], [w, 1.25, w], 'copper@body')
    v.cube(m, [-1.5, 25.5, 1], [3, 0.75, 3], 'host@body')                       # the brass collar under the ball
    v.cube(m, [-1.5, 26.25, 1], [3, 3, 3], 'tesla/lens')                           # the arc ball, round from crossing stacks
    v.cube(m, [-2, 26.75, 1.5], [4, 2, 2], 'tesla/lens')
    v.cube(m, [-1, 26.75, 0.5], [2, 2, 4], 'tesla/lens')
    v.cube(m, [-0.75, 28.75, 1.75], [1.5, 0.75, 1.5], 'host@body')               # the cap
    v.pair(m, m, [2, 17.5, 1.5], [1, 3, 2], 'iron/soft@body')                  # insulator fins either side of the foot
    repaint(v, [(None, 'iron', GREY), (None, 'brass')], keep=0.3, span=(2, 5))   # Mebahel's brass and iron on their hue-shifted twins (busy paint: narrow span)
    return v


def coffer_mimic():
    """Coffer Mimic (Dwarven Spider under a Dwemer coffer; ambusher): one of the Ruin's strongboxes that was never a box. It stands on the
    floor as a coffer, its legs folded under it; walk up and the spider's legs unfold, the hatch on its top flips open on a furnace-lit gut
    ringed with brass teeth (its lit point and its weak point), and it bites. Brass dominant (the coffer's own paint), iron teeth, the gut lit."""
    hosts()
    import os
    import variant_kit as VK
    v = Variant('dw_spider', rows=128, width=64)
    v.p.hs = True
    v.hide('body', 'right_arm', 'right_forearm', 'left_arm', 'left_forearm', 'gyroscope', 'between')
    chest = REPO['dw_chest']
    v.graft(os.path.join(VK.RES, chest[0]), os.path.join(VK.RES, 'mebahelcreaturesdwarven/textures/block/dwemer_chest.png'), 'body',
            [0.05, 7.5, 0.03], 'coffer_', rotation=None)
    v.recolor([('coffer_', GREY, 'iron_hs'), ('coffer_', lambda c: True, 'brass_hs')], keep=0.3, include_added=True, span=(1, 5))   # the coffer with its legs
    # the gut under the hatch, lit; a dark throat ring round it (rule 22: where to hit)
    v.cube('body', [-3, 19.6, -3], [6, 0.75, 6], 'iron/dark@Leg')
    v.cube('body', [-2.25, 20.1, -2.25], [4.5, 0.6, 4.5], 'molten/lens')
    # teeth round the hatch rim, iron, pointing in
    for z in (-2.6, -0.6, 1.4):
        v.pair('body', 'body', [2.9, 21.2, z], [0.75, 1.25, 0.75], 'steel/soft@Leg')
    for x in (-1.6, 0.85):
        v.cube('body', [x, 21.2, -3.4], [0.75, 1.25, 0.75], 'steel/soft@Leg')
        v.cube('body', [x, 21.2, 2.65], [0.75, 1.25, 0.75], 'steel/soft@Leg')
    repaint(v, [(None, 'iron', GREY), (None, 'brass')], keep=0.3, span=(2, 5))   # Mebahel's brass and iron on their hue-shifted twins (busy paint: narrow span)
    return v


def dwarven_bellows():
    """Dwarven Bellows (Dwarven Sphere; support): a Sphere taken off the line and given a forge bellows to carry. A brass-boarded leather
    bellows rides its back, pleated, with a pressure lens on the top board (its lit point and weak point) and a tall exhaust over its
    shoulder; twin vents either side. Every few seconds it pumps: a cloud of hot steam that mends and hastens every construct round it.
    Its sword and crossbow are gone: it has nothing to fight with but its fists."""
    hosts()
    v = Variant('dw_sphere', rows=64)
    v.p.hs = True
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
    at(v, b, [3.25, 39, 2.75], [2, 0.75, 2], 'host@torso', pair=True)
    at(v, 'torso', [3.2, 29, 2], [0.75, 7, 1], 'leather/cloth@torso', pair=True)  # leather straps to its shoulders
    repaint(v, [(None, 'iron', GREY), (None, 'brass')], keep=0.3, span=(2, 5))   # Mebahel's brass and iron on their hue-shifted twins (busy paint: narrow span)
    return v


def crucible_guardian():
    """Crucible Guardian (Spider Guardian; elite): a guardian that tends the Ruin's forge. An iron crucible of molten brass rides its back in a
    brass cradle (its lit point: the melt shows over the rim), a pour spout at the front, heat shields on its forelegs. It rears and
    sloshes the melt in a cone ahead of it that leaves the floor burning. Strike the crucible while it is tipped and it spills on itself."""
    hosts()
    v = Variant('dw_guardian', rows=64, width=128)
    v.p.hs = True
    c = v.bone('crucible', 'body', [0, 25, 4])
    v.cube(c, [-4, 25, 0], [8, 5, 8], 'iron/soft@body')                         # the pot, round from crossing stacks
    v.cube(c, [-5, 25.5, 1], [10, 4, 6], 'iron/soft@body')
    v.cube(c, [-3, 25.5, -1], [6, 4, 10], 'iron/soft@body')
    v.cube(c, [-4.5, 30, -0.5], [9, 1, 9], 'iron/dark@body')                    # the rim, the melt inside it
    v.cube(c, [-3.5, 30.6, 0.5], [7, 0.75, 7], 'molten/lens')                    # the melt brimming over the rim's lip
    v.cube(c, [-1, 29.5, -2.5], [2, 1.5, 2.5], 'iron/soft@body')                # the pour spout, forward, shaped to a lip
    v.cube(c, [-0.75, 29.25, -3.5], [1.5, 1, 1], 'iron/soft@body')
    v.pair(c, c, [5, 24.5, 2.5], [1.5, 4, 3], 'host@body')                       # the brass cradle arms and their pins
    v.pair(c, c, [6.5, 27, 3.25], [1, 1.5, 1.5], 'steel/soft@body')
    v.cube(c, [-3, 24.25, 1], [6, 0.75, 6], 'host@body')                         # the cradle's floor
    v.cube(c, [-0.5, 30.3, -3.4], [1, 0.4, 1.4], 'molten/lens')                 # melt brimming at the spout's lip
    v.cube(c, [-4.25, 26, -0.25], [8.5, 0.75, 0.5], 'host@body')                 # a brass band round the pot's waist
    v.cube(c, [-1.5, 27.25, -1.2], [3, 0.6, 0.3], 'molten/lens')                  # a lit crack in the pot's front: the heat inside
    repaint(v, [(None, 'iron', GREY), (None, 'brass')], keep=0.3, span=(2, 5))   # Mebahel's brass and iron on their hue-shifted twins (busy paint: narrow span)
    return v


def pressure_junction():
    """Pressure Junction (Mebahel pipe works; hazard): a steam boiler of the Ruin that has woken. A round riveted brass drum (Mebahel's own
    brass, from the Centurion's faces) on an iron plinth, a domed crown and a soot-black chimney, flanged mains out of either side with
    valve wheels on them, a firebox glowing behind its grate low on its face (its lit point), and above it the pressure gauge: a pale dial and red needle with a needle in
    an iron bezel (its weak point). It turns where it stands and blows steam from both mains: the jets sweep the room."""
    hosts()
    import os
    import variant_kit as VK
    c = REPO['dw_centurion']
    v = Variant('dw_pipe', rows=96, width=128, extra_sources=[(os.path.join(VK.RES, c[0]), os.path.join(VK.RES, c[1]))])
    v.p.hs = True
    v.hide('group2', 'bone', 'bone2', 'bone3', 'bone4', 'bone5', 'bone6')
    b = v.bone('boiler', 'group', [0, 0, 0])
    B = 'brass/soft@chest'
    v.cube(b, [-7, 0, -7], [14, 1.5, 14], 'iron/soft@chest')                       # the plinth, bolted at its corners
    for x, z in ((6, -7.25), (6, 6.25)):
        v.pair(b, b, [x, 1.5, z], [1, 0.75, 1], 'steel/soft@chest')
    v.cube(b, [-5, 1.5, -5], [10, 12, 10], B)                                       # the drum, round from crossing stacks
    v.cube(b, [-6, 2, -4], [12, 11, 8], B)
    v.cube(b, [-4, 2, -6], [8, 11, 12], B)
    for y in (3, 11):                                                               # riveted iron bands round it
        v.cube(b, [-6.15, y, -4.15], [12.3, 1, 8.3], 'iron/soft@chest')
        v.cube(b, [-4.15, y, -6.15], [8.3, 1, 12.3], 'iron/soft@chest')
        v.cube(b, [-5.15, y, -5.15], [10.3, 1, 10.3], 'iron/soft@chest')
    v.cube(b, [-4, 13.5, -4], [8, 2, 8], B)                                         # the domed crown, the chimney, its sooted cap
    v.cube(b, [-3, 15.5, -3], [6, 1.5, 6], B)
    v.cube(b, [-1.5, 17, -1.5], [3, 6, 3], 'iron/soft@chest')
    v.cube(b, [-2, 23, -2], [4, 1, 4], 'iron/dark@chest')
    v.pair(b, b, [6, 7, -1.5], [5, 3, 3], B)                                       # the mains out of each side
    v.pair(b, b, [10, 6, -2.5], [1, 5, 5], 'iron/soft@chest')                       # their flanges, the dark bore
    v.pair(b, b, [11, 7, -1], [0.5, 2, 2], 'iron/dark@chest')
    v.pair(b, b, [8, 10, -0.5], [1, 1.5, 1], 'iron/soft@chest')                     # valve stems and wheels
    v.pair(b, b, [7, 11.5, -0.25], [3, 0.5, 0.5], 'steel/soft@chest')
    v.pair(b, b, [8.25, 11.5, -1.5], [0.5, 0.5, 3], 'steel/soft@chest')
    v.cube(b, [-3, 2, -6.4], [6, 3.5, 0.5], 'iron/dark@chest')                      # the firebox: its door frame, the fire behind the grate
    v.cube(b, [-2.5, 2.5, -6.7], [5, 2.5, 0.3], 'molten/lens')
    for x in (-1.75, -0.25, 1.25):
        v.cube(b, [x, 2.5, -6.9], [0.5, 2.5, 0.3], 'iron/dark@chest')
    v.cube(b, [-2.5, 6.5, -6.6], [5, 5, 0.6], 'iron/soft@chest')                    # the gauge: an iron bezel, a lit dial, the needle
    v.cube(b, [-1.5, 7.5, -6.9], [3, 3, 0.4], 'steel/still@chest')
    v.cube(b, [-0.3, 9, -7.1], [0.6, 1.6, 0.2], 'brick/soft@chest')                 # a red needle on a pale dial
    v.cube(b, [-0.4, 8.75, -7.15], [0.8, 0.5, 0.2], 'iron/dark@chest')
    repaint(v, [(None, 'iron', GREY), (None, 'brass')], keep=0.3, span=(2, 5))   # Mebahel's brass and iron on their hue-shifted twins (busy paint: narrow span)
    return v


# ================================================================ The Toxic Caves (lead and waste) ================================================================
# Set palette: lead dominant, radrock and hazard ochre secondary, waste green only where the waste is (rods, casks, sacs, vents): rule 20 keeps it
# to an accent. Family anchor: lead (shielding, aprons, casks) with ochre straps.





def fallout_fly():
    """Fallout Fly (Fly; flyer): a cave fly (its own brown paint) grown fat on the waste: behind it hangs a swollen sac of radrock skin with the
    acid showing through it (Alex's Caves' radrock and acid, as painted; the acid lit), tipped with a spout. What it drops on you comes from
    there."""
    hosts()
    v = Variant('ee_fly', rows=64, width=64)
    # repainted: its brown body to a dark radrock-green chitin with sickly yellow lights, its eyes kept, its wings a stained, yellowed membrane
    pale = lambda c: min(c) > 150
    v.recolor([('wing', lambda c: True, 'sick_wing'), ('body', pale, None), (None, lambda c: True, 'rad_chitin')], keep=0.2)
    s = v.bone('sac', 'body', [0, 7, 5])
    v.cube(s, [-3, 3.5, 5], [6, 6, 6], 'blk/acidic_radrock')                         # the sac, round from crossing stacks
    v.cube(s, [-3.5, 4, 5.5], [7, 5, 5], 'blk/acidic_radrock')
    v.cube(s, [-2.5, 3, 5.5], [5, 7, 5], 'blk/acidic_radrock')
    v.pair(s, s, [3.4, 5, 6.5], [0.3, 3, 3], 'blkg/acid')                          # the acid showing through its sides and underneath
    v.cube(s, [-1, 2.9, 6.5], [2, 0.3, 3], 'blkg/acid')
    v.cube(s, [-1, 4, 11], [2, 2, 1.5], 'blk/radrock')                             # the spout
    v.cube(s, [-0.5, 4.5, 12.5], [1, 1, 1], 'blk/radrock')
    return v


def sulfur_shellback():
    """Sulfur Shellback (Dripper; support): a slow crawler (the Dripper's own sandy crust) grown round a living radrock vent, Alex's Caves' sulfur crystals on its rim. It crouches and fumes: foes in
    its haze shrug off blows. Sulfur crystals rise off the crust; the vent at its crown is lit (its weak point: a heavy blow cracks it)."""
    hosts()
    v = Variant('mc_dripper', rows=64)
    # repainted: the crust a sulfur yellow over violet shadows, the legs and arms a charred dark, its red eyes kept
    red = lambda c: c[0] > 120 and c[1] < 70
    v.recolor([(None, red, None), ('arm', lambda c: True, 'charred'), ('leg', lambda c: True, 'charred'), (None, lambda c: True, 'sulfur_crust')], keep=0.35)
    v.grime('leg', 3, 'waste_grime', 0.5)
    b = 'body'
    v.B(b)['cubes'] = [c for c in v.B(b)['cubes'] if c['size'] != [7, 9, 0]]    # the crown spike gives way to the vent
    v.cube(b, [-2.5, 21, -1.5], [5, 2.5, 5], 'blk/radrock')                # the vent: a stepped radrock chimney, lit throat
    v.cube(b, [-2, 23.5, -1], [4, 2, 4], 'blk/radrock')
    v.cube(b, [-1.5, 25.1, -0.5], [3, 0.5, 3], 'blkg/acid')
    v.cube(b, [-3, 21, -2], [6, 1, 6], 'blk/sulfur')                        # a sulfur collar round its foot
    for x, z, h in ((4.5, -4.5, 4), (5, 0.5, 3)):                               # sulfur crystal clusters on the crust's rim, tapering (mirrored)
        v.pair(b, b, [x, 21, z], [2, h, 2], 'blk/sulfur')
        v.pair(b, b, [x + 0.5, 21 + h, z + 0.5], [1, 1.5, 1], 'blk/sulfur')
    v.pair(b, b, [6.5, 15, -1], [0.75, 3, 3], 'blk/radrock')              # side vents
    return v


def nuclear_slime_host():
    """The vanilla slime (SlimeModel: the 8-cube of gel, the 6-cube inside it, two eyes and a mouth; its 64x32 texture) as a host, repainted from
    Alex's Caves' own nuclear art rather than re-hued: the gel takes the acid's greens (acid_still, its colours ranked by light and laid on the
    slime's own light, the slime's translucency kept), the inner cube is cut from the acid texture itself (lit: the core you see through
    the gel), the eyes and mouth keep the slime's dark."""
    import os
    import json as _j
    from PIL import Image
    import variant_kit as VK
    C = J.CACHE
    geo, png = os.path.join(C, 'nuclear_slime_host.geo.json'), os.path.join(C, 'nuclear_slime_host.png')
    bones = [{'name': 'slime', 'pivot': [0, 0, 0]},
             {'name': 'outer', 'parent': 'slime', 'pivot': [0, 0, 0], 'cubes': [{'origin': [-4, 0, -4], 'size': [8, 8, 8], 'uv': [0, 0]}]},
             {'name': 'inner', 'parent': 'slime', 'pivot': [0, 4, 0], 'cubes': [{'origin': [-3, 1, -3], 'size': [6, 6, 6], 'uv': [0, 16]}]},
             {'name': 'eyes', 'parent': 'inner', 'pivot': [0, 5, -3], 'cubes': [{'origin': [1.25, 4, -3.5], 'size': [2, 2, 2], 'uv': [32, 0]},
                                                                           {'origin': [-3.25, 4, -3.5], 'size': [2, 2, 2], 'uv': [32, 4]}]},
             {'name': 'mouth', 'parent': 'inner', 'pivot': [0, 2.5, -3], 'cubes': [{'origin': [-1, 2, -3.5], 'size': [1, 1, 1], 'uv': [32, 8]}]}]
    _j.dump({'format_version': '1.12.0', 'minecraft:geometry': [{'description': {'identifier': 'geometry.nuclear_slime', 'texture_width': 64,
             'texture_height': 32}, 'bones': bones}]}, open(geo, 'w'), indent=1)
    import zipfile, glob, io
    cj = glob.glob(os.path.expanduser('~/.gradle/caches/forge_gradle/minecraft_repo/versions/1.20.1/client-extra.jar'))[0]
    with zipfile.ZipFile(cj) as z:
        slime = Image.open(io.BytesIO(z.read('assets/minecraft/textures/entity/slime/slime.png'))).convert('RGBA')
    acid = VK.jar_png('alexscaves*.jar', 'assets/alexscaves/textures/block/acid_still.png').crop((0, 0, 16, 16))
    lum = lambda p: 0.3 * p[0] + 0.59 * p[1] + 0.11 * p[2]
    pal = sorted({p[:3] for p in acid.getdata()}, key=lum)
    top = [c for c in pal if lum(c) > 120][:]                                      # the acid's light half: the glow of the gel
    ramp = [top[int(i * (len(top) - 1) / 3)] for i in range(4)]                    # four close steps (rule 6), dark to light
    out = slime.copy()
    px = out.load()
    gel = [(x, y) for y in range(0, 16) for x in range(0, 32) if slime.getpixel((x, y))[3]]
    ls = sorted(lum(slime.getpixel(q)) for q in gel)
    lo, hi = ls[len(ls) // 20], ls[-1 - len(ls) // 20]
    for q in gel:
        p = slime.getpixel(q)
        k = min(3, max(0, int((lum(p) - lo) / max(1, hi - lo) * 3.999)))
        px[q] = ramp[k] + (120 if p[3] < 255 else 150,)                            # the slime's own see-through, a little clearer
    core = VK.jar_png('alexscaves*.jar', 'assets/alexscaves/textures/block/block_of_uranium.png')
    for fx, fy in ((6, 16), (12, 16), (0, 22), (6, 22), (12, 22), (18, 22)):        # the inner cube: the heart of a uranium block
        out.paste(core.crop((5, 5, 11, 11)), (fx, fy))
    out.save(png)
    glow = Image.new('RGBA', out.size)
    for fx, fy in ((6, 16), (12, 16), (0, 22), (6, 22), (12, 22), (18, 22)):
        glow.paste(out.crop((fx, fy, fx + 6, fy + 6)), (fx, fy))
    glow.save(png[:-4] + '_glowmask.png')
    VK.HOSTS['nuclear_slime_host'] = ('repo', geo, png)


def nuclear_slime():
    """Nuclear Slime (the vanilla slime; melee): a slime grown in the reactor's runoff. The vanilla slime's own shape, the gel in Alex's Caves'
    acid greens, the inner cube a glowing core of acid you see through it, dark eyes. It hops, leaves a puddle where it lands, and splits
    into two small ones when it dies."""
    nuclear_slime_host()
    return Variant('nuclear_slime_host', rows=8, width=64)


def hazmat_suit_host():
    """Alex's Caves' own hazmat suit (HazmatArmorModel, read by tools/java_model_geo.py) as a host: both armour layers on one atlas (the
    jacket, hood, mask, gloves and boots on layer 1 at the top; the trousers and waist on layer 2 under it), so the trooper wears exactly
    the suit the player can wear, in its own paint."""
    import os
    import json as _j
    from PIL import Image
    import variant_kit as VK
    C = J.CACHE
    geo, png = os.path.join(C, 'hazmat_trooper_host.geo.json'), os.path.join(C, 'hazmat_trooper_host.png')
    g = _j.load(open(os.path.join(C, 'hazmat_armor.geo.json')))
    bones = g['minecraft:geometry'][0]['bones']
    for b in bones:
        for c in b.get('cubes', []):
            if b['name'] in ('right_pants', 'left_pants'):
                c['uv'] = [c['uv'][0], c['uv'][1] + 128]
    by = {b['name']: b for b in bones}
    by['body']['cubes'].append({'origin': [-4, 12, -2], 'size': [8, 12, 4], 'uv': [16, 16 + 128], 'inflate': 0.5})   # the trousers' waist
    for leg in ('right_leg', 'left_leg'):                                                                              # the trousers' legs
        c0 = by[leg]['cubes'][0]
        by[leg]['cubes'].append({'origin': list(c0['origin']), 'size': [4, 12, 4], 'uv': [0, 16 + 128], 'inflate': 0.5})
    g['minecraft:geometry'][0]['description'].update({'texture_width': 128, 'texture_height': 256})
    _j.dump(g, open(geo, 'w'), indent=1)
    at = Image.new('RGBA', (128, 256))
    for k, f in enumerate(('hazmat_suit_0.png', 'hazmat_suit_1.png')):
        at.paste(VK.jar_png('alexscaves*.jar', 'assets/alexscaves/textures/armor/' + f), (0, 128 * k))
    at.save(png)
    VK.HOSTS['hazmat_trooper_host'] = ('repo', geo, png)


def hazmat_trooper():
    """Hazmat Trooper (Alex's Caves hazmat suit; ranged): a containment trooper in the Toxic Caves' own hazmat suit (yellow hood and jacket,
    black straps, the gas mask with its two filters, shoulder guards, gloves and boots: Alex's Caves' paint, untouched) carrying Alex's
    Caves' raygun (its model and paint: the green-lit chamber, the coil rings, the emitter ball). The raygun is the signature: the beam comes
    out of its ball."""
    hosts()
    import os
    hazmat_suit_host()
    v = Variant('hazmat_trooper_host', rows=64)
    # a Groid containment unit's suit, not Alex's Caves' as shipped: its yellow repainted containment orange, its straps and mask a cool charcoal,
    # waste caked up the boots and trouser hems and round the gloves (where a trooper wades and handles it)
    yellow = lambda c: c[0] > 120 and c[1] > 100 and c[2] < 110 and c[0] - c[2] > 60
    dark = lambda c: max(c) < 110
    v.recolor([(None, dark, 'strap'), (None, yellow, 'containment'), (None, lambda c: True, 'containment')], keep=0.15)
    v.grime('pants', 5, 'waste_grime', 0.6)
    v.grime('leg', 4, 'waste_grime', 0.7)
    v.grime('sleeve', 2, 'waste_grime', 0.4)
    v.graft(os.path.join(J.CACHE, 'raygun.geo.json'), os.path.join(J.CACHE, 'raygun.png'), 'right_arm', [6, 6, -7.5], 'gun_')
    v.bones()['gun_root']['pivot'] = [6, 11, 0]                                    # turns in the fist, so it stays in the hand when aimed
    for y in range(v.p.top, v.p.img.height):                                       # the raygun's own lit green glows (its pixels, unchanged)
        for x in range(v.p.img.width):
            r, g, b, a = v.p.px[x, y]
            if a and g > 170 and r < 170 and b < 170:
                v.p.gx[x, y] = (r, g, b, 255)
    return v


BOILS = (('boil_back', [-2, 16, 0], [4, 2.5, 4]), ('boil_l', [4, 10.5, -1], [2, 3, 3]), ('boil_r', [-6, 10.5, -1], [2, 3, 3]))


def blistered_brute():
    """Blistered Brute (Devolved; elite brute): a beast that wallowed in the waste until it broke out in boils. Three glowing waste boils
    (one on its back, one on each flank: its weak points, lit, ringed in raw flesh) swell out of its hide; bone spurs along its spine and
    tusks it gores with. Pop the boils and it weakens."""
    hosts()
    v = Variant('mo_devolved', rows=64)
    # repainted: its pink hide to irradiated flesh (wine shadows, a jaundiced pallor in the light), tusks and eyes kept
    keep_c = lambda c: min(c) > 190 or max(c) < 60
    v.recolor([(None, keep_c, None), (None, lambda c: True, 'irradiated_flesh')], keep=0.25)
    for name, o, sz in BOILS:
        b = v.bone(name, 'body1', [o[0] + sz[0] / 2, o[1], o[2] + sz[2] / 2])
        rim = [o[0] - 0.5, o[1] - 0.25, o[2] - 0.5]
        if name == 'boil_back':
            v.cube(b, rim, [sz[0] + 1, 0.75, sz[2] + 1], 'brick/soft@body1')                           # raw flesh ring
            v.cube(b, o, sz, 'blkg/acid')
            v.cube(b, [o[0] + 0.5, o[1] + sz[1], o[2] + 0.5], [sz[0] - 1, 0.75, sz[2] - 1], 'blkg/acid')
        else:
            sx = 1 if o[0] > 0 else -1
            fx = o[0] - 0.25 if sx > 0 else o[0] + sz[0] - 0.5
            v.cube(b, [fx, o[1] - 0.5, o[2] - 0.5], [0.75, sz[1] + 1, sz[2] + 1], 'brick/soft@body1')
            v.cube(b, o, sz, 'blkg/acid')
            v.cube(b, [o[0] + sz[0] if sx > 0 else o[0] - 1, o[1] + 0.5, o[2] + 0.5], [1, 2, 2], 'blkg/acid')      # domed outward
    for z, h in ((-3, 3), (1.5, 2.5), (5.5, 2)):                                               # bone spurs down the spine
        v.cube('body1', [-0.75, 16, z], [1.5, h, 1.5], 'bone/soft@body1')
        v.cube('body1', [-0.5, 16 + h, z + 0.25], [1, 1, 1], 'bone/soft@body1')
    return v


# ================================================================ The Copper Works ================================================================
# The Works' own copper: every copper surface on the four ramps of the vanilla copper blocks (copper, exposed, weathered, oxidized: the block
# artist's own colours, cu0..cu3), iron and tuff for frames, forge light as the lit point.

def golem_host():
    """The vanilla iron golem (IronGolemModel, as Blockbench converts it; its 128x128 texture) as a host: head with its nose, the broad chest
    and waist, the long arms, the legs."""
    import os
    import json as _j
    import zipfile, glob, io
    from PIL import Image
    import variant_kit as VK
    C = J.CACHE
    geo, png = os.path.join(C, 'golem_host.geo.json'), os.path.join(C, 'golem_host.png')
    bones = [
        {'name': 'golem', 'pivot': [0, 0, 0]},
        {'name': 'body', 'parent': 'golem', 'pivot': [0, 31, 0], 'cubes': [{'origin': [-9, 21, -6], 'size': [18, 12, 11], 'uv': [0, 40]},
                                                                          {'origin': [-4.5, 16, -3], 'size': [9, 5, 6], 'uv': [0, 70], 'inflate': 0.5}]},
        {'name': 'head', 'parent': 'body', 'pivot': [0, 31, -2], 'cubes': [{'origin': [-4, 33, -7.5], 'size': [8, 10, 8], 'uv': [0, 0]},
                                                                          {'origin': [-1, 32, -9.5], 'size': [2, 4, 2], 'uv': [24, 0]}]},
        {'name': 'right_arm', 'parent': 'body', 'pivot': [11, 31, 0], 'cubes': [{'origin': [9, 3.5, -3], 'size': [4, 30, 6], 'uv': [60, 21]}]},
        {'name': 'left_arm', 'parent': 'body', 'pivot': [-11, 31, 0], 'cubes': [{'origin': [-13, 3.5, -3], 'size': [4, 30, 6], 'uv': [60, 58]}]},
        {'name': 'right_leg', 'parent': 'golem', 'pivot': [4, 16, 0], 'cubes': [{'origin': [1.5, 0, -3], 'size': [6, 16, 5], 'uv': [37, 0]}]},
        {'name': 'left_leg', 'parent': 'golem', 'pivot': [-5, 16, 0], 'cubes': [{'origin': [-7.5, 0, -3], 'size': [6, 16, 5], 'uv': [60, 0], 'mirror': True}]}]
    _j.dump({'format_version': '1.12.0', 'minecraft:geometry': [{'description': {'identifier': 'geometry.golem', 'texture_width': 128,
             'texture_height': 128}, 'bones': bones}]}, open(geo, 'w'), indent=1)
    cj = glob.glob(os.path.expanduser('~/.gradle/caches/forge_gradle/minecraft_repo/versions/1.20.1/client-extra.jar'))[0]
    with zipfile.ZipFile(cj) as z:
        Image.open(io.BytesIO(z.read('assets/minecraft/textures/entity/iron_golem/iron_golem.png'))).convert('RGBA').save(png)
    VK.HOSTS['golem_host'] = ('repo', geo, png)


def patina_warden(stage=0):
    """Patina Warden (the vanilla iron golem; miniboss): the Works' guardian, a golem cast in copper that weathers as it fights. Its body is the
    iron golem's own painting laid on the copper block's own colours, stage by stage (copper, exposed, weathered, oxidized: four textures,
    patina_warden.png and _1.._3), its vines kept (they grew while it stood idle). On its back a lightning rod of the vanilla rod's copper (the
    rod that resets it), in its chest a blast-furnace grate glowing (its lit point), a riveted copper collar and greaves."""
    import variant_kit as VK
    VK.copper_ramps()
    golem_host()
    v = Variant('golem_host', rows=96)
    v.p.stage = stage
    vine = lambda c: c[1] > c[0] + 12 and c[1] > c[2] + 12 or (c[0] > 180 and c[1] > 160 and c[2] < 80)   # vines and their flowers
    v.recolor([('head', lambda c: c[0] > 120 and c[1] < 60, None),                     # its eyes, as painted
               (None, vine, None), (None, lambda c: True, 'cu%d' % stage)], keep=0.1, span=(0, 7))
    b = 'body'
    v.cube(b, [-3.5, 25, -6.6], [7, 6, 0.6], 'iron/dark@body')                      # the furnace grate in its chest, the fire behind it
    v.cube(b, [-3, 25.5, -6.8], [6, 5, 0.3], 'molten/lens')
    v.cube(b, [-0.25, 25.5, -7.1], [0.5, 5, 0.3], 'iron/dark@body')                # its bars, centred
    v.pair(b, b, [1.25, 25.5, -7.1], [0.5, 5, 0.3], 'iron/dark@body')
    v.cube(b, [-9.5, 32, -6.5], [19, 1.5, 12], 'cu/soft@body')                      # a riveted copper collar over its shoulders
    v.pair(b, b, [8, 32.5, -6.9], [1, 1, 0.5], 'steel/soft@body')
    r = v.bone('rod', 'body', [0, 33, 5])                                            # the lightning rod on its back, the vanilla rod's shape
    v.cube(r, [-1, 27, 5], [2, 16, 2], 'cu/soft@body')
    v.cube(r, [-2, 43, 4], [4, 4, 4], 'cu/soft@body')
    v.cube(r, [-2.5, 26, 4.5], [5, 2, 3], 'iron/soft@body')                        # its clamp
    v.pair('right_leg', 'left_leg', [1.25, 0, -3.25], [6.5, 4, 5.5], 'cu/soft@body')   # copper greaves
    return v


def vanilla_host(name, bones, tex_path, size):
    """A vanilla model as a host: its boxes written out as Blockbench converts them (x mirrored, y flipped about 24), its texture from the
    client jar. name: the host's name in variant_kit.HOSTS."""
    import os
    import json as _j
    import zipfile, glob, io
    from PIL import Image
    import variant_kit as VK
    C = J.CACHE
    geo, png = os.path.join(C, name + '.geo.json'), os.path.join(C, name + '.png')
    _j.dump({'format_version': '1.12.0', 'minecraft:geometry': [{'description': {'identifier': 'geometry.' + name, 'texture_width': size[0],
             'texture_height': size[1]}, 'bones': bones}]}, open(geo, 'w'), indent=1)
    cj = glob.glob(os.path.expanduser('~/.gradle/caches/forge_gradle/minecraft_repo/versions/1.20.1/client-extra.jar'))[0]
    with zipfile.ZipFile(cj) as z:
        Image.open(io.BytesIO(z.read('assets/minecraft/textures/' + tex_path))).convert('RGBA').save(png)
    VK.HOSTS[name] = ('repo', geo, png)


def illager_host():
    vanilla_host('illager_host', [
        {'name': 'illager', 'pivot': [0, 0, 0]},
        {'name': 'body', 'parent': 'illager', 'pivot': [0, 24, 0], 'cubes': [{'origin': [-4, 12, -3], 'size': [8, 12, 6], 'uv': [16, 20]},
                                                                            {'origin': [-4, 4, -3], 'size': [8, 20, 6], 'uv': [0, 38], 'inflate': 0.5}]},
        {'name': 'head', 'parent': 'body', 'pivot': [0, 24, 0], 'cubes': [{'origin': [-4, 24, -4], 'size': [8, 10, 8], 'uv': [0, 0]}]},
        {'name': 'nose', 'parent': 'head', 'pivot': [0, 26, 0], 'cubes': [{'origin': [-1, 23, -6], 'size': [2, 4, 2], 'uv': [24, 0]}]},
        {'name': 'right_arm', 'parent': 'body', 'pivot': [5, 22, 0], 'cubes': [{'origin': [4, 12, -2], 'size': [4, 12, 4], 'uv': [40, 46]}]},
        {'name': 'left_arm', 'parent': 'body', 'pivot': [-5, 22, 0], 'cubes': [{'origin': [-8, 12, -2], 'size': [4, 12, 4], 'uv': [40, 46], 'mirror': True}]},
        {'name': 'right_leg', 'parent': 'illager', 'pivot': [2, 12, 0], 'cubes': [{'origin': [0, 0, -2], 'size': [4, 12, 4], 'uv': [0, 22]}]},
        {'name': 'left_leg', 'parent': 'illager', 'pivot': [-2, 12, 0], 'cubes': [{'origin': [-4, 0, -2], 'size': [4, 12, 4], 'uv': [0, 22], 'mirror': True}]}],
        'entity/illager/vindicator.png', (64, 64))


def allay_host():
    vanilla_host('allay_host', [
        {'name': 'root', 'pivot': [0, 0.5, 0]},
        {'name': 'body', 'parent': 'root', 'pivot': [0, 4.5, 0], 'cubes': [{'origin': [-1.5, 0.5, -1], 'size': [3, 4, 2], 'uv': [0, 10]},
                                                                          {'origin': [-1.5, -0.5, -1], 'size': [3, 5, 2], 'uv': [0, 16], 'inflate': -0.2}]},
        {'name': 'head', 'parent': 'root', 'pivot': [0, 4.49, 0], 'cubes': [{'origin': [-2.5, 4.49, -2.5], 'size': [5, 5, 5], 'uv': [0, 0]}]},
        {'name': 'right_arm', 'parent': 'body', 'pivot': [1.75, 4, 0], 'cubes': [{'origin': [1.5, 0.5, -1], 'size': [1, 4, 2], 'uv': [23, 0], 'inflate': -0.01}]},
        {'name': 'left_arm', 'parent': 'body', 'pivot': [-1.75, 4, 0], 'cubes': [{'origin': [-2.5, 0.5, -1], 'size': [1, 4, 2], 'uv': [23, 6], 'inflate': -0.01}]},
        {'name': 'right_wing', 'parent': 'body', 'pivot': [0.5, 4.5, 0.6], 'cubes': [{'origin': [0.5, -1.5, 0.6], 'size': [0, 5, 8], 'uv': [16, 14]}]},
        {'name': 'left_wing', 'parent': 'body', 'pivot': [-0.5, 4.5, 0.6], 'cubes': [{'origin': [-0.5, -1.5, 0.6], 'size': [0, 5, 8], 'uv': [16, 14]}]}],
        'entity/allay/allay.png', (32, 32))


def silverfish_host():
    sizes = [(3, 2, 2), (4, 3, 2), (6, 4, 3), (3, 3, 3), (2, 2, 3), (2, 1, 2), (1, 1, 2)]
    tex = [(0, 0), (0, 4), (0, 9), (0, 16), (0, 22), (11, 0), (13, 4)]
    zs, f = [], -3.5
    for i in range(7):
        zs.append(f)
        if i < 6:
            f += (sizes[i][2] + sizes[i + 1][2]) * 0.5
    bones = [{'name': 'mite', 'pivot': [0, 0, 0]}]
    for i, (w, h, d) in enumerate(sizes):
        bones.append({'name': 'segment%d' % i, 'parent': 'mite', 'pivot': [0, h, zs[i]],
                      'cubes': [{'origin': [-w / 2, 0, zs[i] - d / 2], 'size': [w, h, d], 'uv': list(tex[i])}]})
    bones.append({'name': 'layer0', 'parent': 'segment2', 'pivot': [0, 8, zs[2]], 'cubes': [{'origin': [-5, 0, zs[2] - 1.5], 'size': [10, 8, 3], 'uv': [20, 0]}]})
    bones.append({'name': 'layer1', 'parent': 'segment4', 'pivot': [0, 4, zs[4]], 'cubes': [{'origin': [-3, 0, zs[4] - 1.5], 'size': [6, 4, 3], 'uv': [20, 11]}]})
    bones.append({'name': 'layer2', 'parent': 'segment1', 'pivot': [0, 5, zs[1]], 'cubes': [{'origin': [-3, 0, zs[1] - 1], 'size': [6, 5, 2], 'uv': [20, 18]}]})
    vanilla_host('silverfish_host', bones, 'entity/silverfish.png', (64, 32))


def coppersmith():
    """Coppersmith (the vanilla vindicator; support): the Works' smith. The illager's own face and paint kept where it is skin; its coat
    repainted a leather work-coat (brown, cool shadows), a cut-copper apron over it, smith's goggles (iron rims, amber lenses: the lit point
    is the wax it carries), a copper-headed hammer in its hand. It waxes the Works' constructs."""
    import variant_kit as VK
    VK.copper_ramps()
    illager_host()
    v = Variant('illager_host', rows=64)
    v.p.hs = True
    v.recolor([('head', lambda c: True, None),                                      # the illager's own grey face, as painted
               ('leg', lambda c: True, 'leather_hs'), (None, lambda c: True, 'leather_hs')], keep=0.3)
    v.cube('body', [-4.5, 6, -3.8], [9, 16, 0.6], 'cu/soft@body')                    # the copper apron, its straps
    v.pair('body', 'body', [2.5, 21, -3.7], [1, 3, 0.5], 'leather/soft@body')
    v.cube('head', [-4.2, 29, -4.4], [8.4, 1, 0.5], 'iron/dark@head')                # the goggles' strap and rims, amber lenses
    v.pair('head', 'head', [0.75, 28.5, -4.7], [2.5, 2, 0.4], 'iron/soft@head')
    v.pair('head', 'head', [1.25, 29, -4.9], [1.5, 1, 0.3], 'amber/lens')
    h = v.bone('hammer', 'right_arm', [6, 12.5, 0])                                  # the hammer: haft, a cut-copper head, its striking face
    v.cube(h, [5.5, 4, -0.5], [1, 11, 1], 'wood/soft@body')
    v.cube(h, [4.5, 2, -2], [3, 3, 4], 'blk/cut_copper')
    v.cube(h, [4.75, 2.25, -2.5], [2.5, 2.5, 0.5], 'blk/copper_block')
    return v


def coil_wisp():
    """Coil Wisp (the vanilla allay; flyer): a spark of the Works' dynamos given a body. The allay's shape cast in copper (its painting laid on
    the copper block's colours), its wings a crackle of lit electric blue, a copper coil wound round its middle."""
    import variant_kit as VK
    VK.copper_ramps()
    allay_host()
    v = Variant('allay_host', rows=32, width=32)
    v.skin([('wing', 'tesla')])
    v.recolor([('head', lambda c: max(c) < 60, None), ('wing', lambda c: True, None), (None, lambda c: True, 'cu0')], keep=0.1, span=(1, 7))
    v.cube('body', [-2, 2, -1.5], [4, 0.75, 3], 'cu/soft@body')
    v.cube('body', [-2, 3.25, -1.5], [4, 0.75, 3], 'cu/soft@body')
    return v


def verdigris_mite():
    """Verdigris Mite (the vanilla silverfish; swarm): copper-eating mites from the Works' damp galleries, their plates gone to verdigris
    (the oxidized copper's own colours on the silverfish's painting). They come in threes; their bites eat at your armour."""
    import variant_kit as VK
    VK.copper_ramps()
    silverfish_host()
    v = Variant('silverfish_host', rows=8, width=64)
    v.recolor([(None, lambda c: max(c) < 50, None), (None, lambda c: True, 'cu3')], keep=0.1, span=(0, 7))
    return v


def rod_sentry():
    """Rod Sentry (a vanilla lightning rod on a pedestal; hazard): the Works' storm-catcher, woken. A pedestal of cut copper on a tuff-dark
    iron foot, a copper collar, and the vanilla lightning rod's own shape and paint standing out of it, its tip lit when it is charged."""
    import variant_kit as VK
    vanilla_host('sentry_host', [{'name': 'sentry', 'pivot': [0, 0, 0]}, {'name': 'rod', 'parent': 'sentry', 'pivot': [0, 12, 0]}],
                 'block/lightning_rod.png', (16, 16))
    golem_host()                                                                     # the iron golem's painted iron, for the foot and the lens rims
    v = Variant('sentry_host', rows=64, width=64, extra_sources=[VK.host_files('golem_host')])
    s, r = 'sentry', 'rod'
    v.cube(s, [-6, 0, -6], [12, 2, 12], 'iron/dark')                                 # the iron foot
    v.cube(s, [-5, 2, -5], [10, 9, 10], 'blk/cut_copper')                           # the cut-copper pedestal, its collar
    v.cube(s, [-5.5, 10, -5.5], [11, 2, 11], 'blk/copper_block')
    v.cube(r, [-1, 12, -1], [2, 14, 2], 'blk/cut_copper')                           # the rod, as vanilla shapes it: a shaft and a cap
    v.cube(r, [-2, 26, -2], [4, 4, 4], 'blk/copper_block')
    v.cube(r, [-1.5, 26.5, -2.1], [3, 3, 0.2], 'tesla/lens')                        # the cap's charge, lit
    v.cube(r, [-1.5, 26.5, 1.9], [3, 3, 0.2], 'tesla/lens')
    return v


# ================================================================ The Magnetic Caves ================================================================
# Galena (violet-grey) dominant, iron secondary, the field's two poles as the accents: scarlet and azure (Alex's Caves' own magnet colours,
# here on hue-shifted ramps), lit only where the field is.

def ac_host(name):
    """An Alex's Caves model as a host: its Citadel model converted (tools/citadel_model_geo.py), its own texture."""
    import os
    import variant_kit as VK
    C = J.CACHE
    VK.HOSTS['ac_' + name] = ('repo', os.path.join(C, 'ac_%s.geo.json' % name), os.path.join(C, 'ac_%s.png' % name))


RED = lambda c: c[0] > 120 and c[0] > c[2] + 50                 # Alex's Caves' scarlet pole paint
BLUE = lambda c: c[2] > 120 and c[2] > c[0] + 50                # its azure


def degausser():
    """Degausser (Alex's Caves' Notor; support): a magnet-works camera drone rewound as a field projector. The Notor's own shape, its body on
    galena, a copper-wound field coil round its middle, its one eye an azure lens (the field it throws comes from there); its propeller's
    poles kept scarlet and azure."""
    ac_host('notor')
    v = Variant('ac_notor', rows=32, width=64)
    v.p.hs = True
    v.recolor([(None, RED, 'scarlet_hs'), (None, BLUE, 'azure_hs'), (None, lambda c: max(c) > 200, None), (None, lambda c: True, 'galena_hs')], keep=0.2)
    v.cube('body', [-2.25, 2.75, -2.25], [4.5, 0.6, 4.5], 'iron/soft@body')          # the field coil: two iron windings hugging its body
    v.cube('body', [-2.25, 4.65, -2.25], [4.5, 0.6, 4.5], 'iron/soft@body')
    v.cube('body', [-2.3, 3.35, -2.3], [4.6, 1.3, 4.6], 'copper/dark@body')         # the copper wound between them
    v.cube('body', [-1, 3.5, -2.4], [2, 1, 0.4], 'tesla/lens')                     # the field lens, set in the winding on its face
    v.pair('body', 'body', [2.25, 3.25, -0.5], [0.5, 1.5, 1], 'iron/soft@body')     # the coil's terminals
    return v


def repulsor():
    """Repulsor (Alex's Caves' Teletor; disruptor): a teletor of the magnet works turned to push. The Teletor's own build, its body on galena,
    its two great magnets kept to their poles (scarlet and azure, on their own ramps), and on its chest a polarity emitter: an iron dish, its
    two halves lit scarlet and azure (where the repelling blast leaves)."""
    ac_host('teletor')
    v = Variant('ac_teletor', rows=48)
    v.p.hs = True
    v.recolor([(None, RED, 'scarlet_hs'), (None, BLUE, 'azure_hs'), (None, lambda c: max(c) > 200, None), (None, lambda c: True, 'galena_hs')], keep=0.2)
    v.cube('body', [-1.5, 15.5, -1.5], [3, 2, 3], 'iron/soft@head')                 # the neck column joining body to frame
    v.cube('body', [-2, 15.75, -2], [4, 0.75, 4], 'iron/dark@head')
    v.pair('body', 'body', [2.75, 14, -2.25], [1.5, 2.5, 4.5], 'iron/soft@head')     # shoulder plates where its arms meet the body
    v.cube('head', [-3.5, 22, -6.8], [7, 7, 0.8], 'iron/soft@head')                # the emitter dish, its two lit halves
    v.cube('head', [-2.5, 23, -7.2], [2.5, 5, 0.4], 'tesla/lens')
    v.cube('head', [0, 23, -7.2], [2.5, 5, 0.4], 'molten/lens')
    return v


def shulker_host():
    vanilla_host('shulker_host', [
        {'name': 'shulker', 'pivot': [0, 0, 0]},
        {'name': 'base', 'parent': 'shulker', 'pivot': [0, 0, 0], 'cubes': [{'origin': [-8, 0, -8], 'size': [16, 8, 16], 'uv': [0, 28]}]},
        {'name': 'lid', 'parent': 'shulker', 'pivot': [0, 8, 0], 'cubes': [{'origin': [-8, 4, -8], 'size': [16, 12, 16], 'uv': [0, 0]}]},
        {'name': 'head', 'parent': 'shulker', 'pivot': [0, 6, 0], 'cubes': [{'origin': [-3, 6, -3], 'size': [6, 6, 6], 'uv': [0, 52]}]}],
        'entity/shulker/shulker.png', (64, 64))


def lodestone_shulker():
    """Lodestone Shulker (the vanilla shulker; ranged): a shulker that grew its shell from the cave's galena. The shulker's own painting on the
    galena ramp, and inside it a polarity core in place of the head (its lit point: scarlet over azure), seen when the lid lifts to fire."""
    shulker_host()
    v = Variant('shulker_host', rows=32)
    v.p.hs = True
    v.recolor([('head', lambda c: True, 'azure_hs'), (None, lambda c: True, 'galena_hs')], keep=0.3, span=(2, 5))
    v.cube('head', [-2, 9, -3.2], [4, 2, 0.4], 'ember/lens')                       # the core's two poles, lit, on its face
    v.cube('head', [-2, 7, -3.2], [4, 2, 0.4], 'tesla/lens')
    v.cube('base', [-8.4, 6, -8.4], [16.8, 1.25, 16.8], 'blk/galena_bricks')      # a galena-brick band where shell meets base
    return v


def wolf_host():
    vanilla_host('wolf_host', [
        {'name': 'wolf', 'pivot': [0, 0, 0]},
        {'name': 'body', 'parent': 'wolf', 'pivot': [0, 10, 2], 'rotation': [-90, 0, 0], 'cubes': [{'origin': [-3, 3, -1], 'size': [6, 9, 6], 'uv': [18, 14]}]},
        {'name': 'mane', 'parent': 'wolf', 'pivot': [1, 10, -3], 'rotation': [-90, 0, 0], 'cubes': [{'origin': [-4, 7, -6], 'size': [8, 6, 7], 'uv': [21, 0]}]},
        {'name': 'head', 'parent': 'wolf', 'pivot': [1, 10.5, -7], 'cubes': [{'origin': [-3, 7.5, -9], 'size': [6, 6, 4], 'uv': [0, 0]},
                                                                            {'origin': [1, 13.5, -7], 'size': [2, 2, 1], 'uv': [16, 14]},
                                                                            {'origin': [-3, 13.5, -7], 'size': [2, 2, 1], 'uv': [16, 14]},
                                                                            {'origin': [-1.5, 7.5, -12], 'size': [3, 3, 4], 'uv': [0, 10]}]},
        {'name': 'leg_rh', 'parent': 'wolf', 'pivot': [2.5, 8, 7], 'cubes': [{'origin': [0.5, 0, 6], 'size': [2, 8, 2], 'uv': [0, 18]}]},
        {'name': 'leg_lh', 'parent': 'wolf', 'pivot': [-0.5, 8, 7], 'cubes': [{'origin': [-2.5, 0, 6], 'size': [2, 8, 2], 'uv': [0, 18]}]},
        {'name': 'leg_rf', 'parent': 'wolf', 'pivot': [2.5, 8, -4], 'cubes': [{'origin': [0.5, 0, -5], 'size': [2, 8, 2], 'uv': [0, 18]}]},
        {'name': 'leg_lf', 'parent': 'wolf', 'pivot': [-0.5, 8, -4], 'cubes': [{'origin': [-2.5, 0, -5], 'size': [2, 8, 2], 'uv': [0, 18]}]},
        {'name': 'tail', 'parent': 'wolf', 'pivot': [1, 12, 8], 'rotation': [-36, 0, 0], 'cubes': [{'origin': [-1, 4, 7], 'size': [2, 8, 2], 'uv': [9, 18]}]}],
        'entity/wolf/wolf.png', (64, 32))


def ferrous_hound():
    """Ferrous Hound (the vanilla wolf; skirmisher): a cave wolf whose fur has taken up the galena dust and iron filings it sleeps in: its own
    painting on the galena ramp, darker at the back, a horseshoe magnet for a collar (scarlet arm and azure arm, iron between), iron filings
    bristling along its spine. Iron armour draws it."""
    wolf_host()
    v = Variant('wolf_host', rows=32)
    v.p.hs = True
    v.recolor([('head', lambda c: max(c) < 50, None), (None, lambda c: True, 'galena_hs')], keep=0.25)
    v.cube('wolf', [-4.25, 5.75, -6.5], [8.5, 1, 1.75], 'iron/soft@body')           # the horseshoe collar round the neck: an iron bow under
    v.cube('wolf', [3.25, 6.75, -6.5], [1, 4.5, 1.75], 'scarlet_hs/soft@body')       # the throat, a scarlet arm and an azure arm up its sides,
    v.cube('wolf', [-4.25, 6.75, -6.5], [1, 4.5, 1.75], 'azure_hs/soft@body')        # iron caps on the poles
    v.pair('wolf', 'wolf', [3.15, 11.25, -6.6], [1.2, 0.75, 1.95], 'iron/soft@body')
    for z in (-2, 1, 4):                                                            # filings bristling along the spine
        v.cube('body', [-0.5, 12, z], [1, 1.5, 1], 'iron/soft@body')
    return v


def observer_array():
    """Observer Array (three Alex's Caves Notors on a galena ring; miniboss): the magnet works' watch, three camera eyes on one ring that
    turns in the air. A continuous ring of galena bricks (sixteen segments, iron-banded at the eyes), an iron hub with three spokes out to
    the eyes, each eye a Notor's own body seated in an iron mount on the ring (repainted on galena, its face azure-lit), the two lower
    spokes energized (scarlet left, azure right). Lightning runs out from the side eyes."""
    import os
    import math
    ac_host('notor')
    v = Variant('ac_notor', rows=192, width=128)
    v.p.hs = True
    junk = ('propeller', 'cube_r1', 'blades', 'larm', 'rarm', 'lleg', 'rleg')
    v.drop(*junk)
    v.shift(18)                                                                    # the top eye seated on the ring's crown (centre y 22)
    for pre, x in (('eyeL_', 8.66), ('eyeR_', -8.66)):                             # the side eyes on the ring at 120 degrees round
        v.graft(os.path.join(J.CACHE, 'ac_notor.geo.json'), os.path.join(J.CACHE, 'ac_notor.png'), None, [x, 3, 0], pre)
        v.drop(*[pre + n for n in junk])
    for b in v.g['bones']:
        b['name'] = {'body': 'eye_top', 'eyeL_body': 'eye_l', 'eyeR_body': 'eye_r'}.get(b['name'], b['name'])
    v.recolor([(None, lambda c: max(c) > 200, None), (None, lambda c: True, 'galena_hs')], keep=0.2, include_added=True)
    ring = v.bone('ring', None, [0, 12, 0])
    n = 16
    for k in range(n // 2 + 1):                                                    # sixteen overlapping segments: a closed ring, radius 10
        a = math.pi * 2 * k / n
        cx, cy = 10 * math.sin(a), 12 + 10 * math.cos(a)
        rot = [0, 0, math.degrees(a)]
        if k in (0, n // 2):
            v.cube(ring, [-2.4, cy - 1, -1.5], [4.8, 2, 3], 'blk/galena_bricks', rotation=rot, pivot=[0, cy, 0])
        else:
            v.pair(ring, ring, [cx - 2.4, cy - 1, -1.5], [4.8, 2, 3], 'blk/galena_bricks', rotation=rot, pivot=[cx, cy, 0])
    hub = v.bone('hub', 'ring', [0, 12, 0])
    v.cube(hub, [-2, 10, -2], [4, 4, 4], 'iron/soft@eye_top')                       # the hub, round from crossing stacks
    v.cube(hub, [-2.5, 10.5, -1.5], [5, 3, 3], 'iron/soft@eye_top')
    v.cube(hub, [-1.5, 10.5, -2.5], [3, 3, 5], 'iron/soft@eye_top')
    v.cube(hub, [-0.75, 14, -0.75], [1.5, 6, 1.5], 'iron/soft@eye_top')              # the spoke up to the top eye
    for sx, mat in ((1, 'blk/energized_scarlet'), (-1, 'blk/energized_azure')):     # the lower spokes out to the side eyes, energized
        ang = -math.degrees(math.atan2(-5, 8.66 * sx))                                # Blockbench's z turn runs clockwise in the front view
        v.cube(hub, [sx * 4.33 - 4.5, 8.5, -1], [9, 2, 2], mat, rotation=[0, 0, ang], pivot=[sx * 4.33, 9.5, 0])
    for e, (x, y) in (('eye_top', (0, 22)), ('eye_l', (8.66, 7)), ('eye_r', (-8.66, 7))):   # an iron mount round each eye, its azure lens
        v.cube(e, [x - 2.5, y - 2.5, 1.9], [5, 5, 0.75], 'iron/dark@eye_top')
        v.cube(e, [x - 1, y - 0.75, -2.4], [2, 1.5, 0.4], 'tesla/lens')
    return v


# ================================================================ The Cursed Tomb (sandstone and linen) ================================================================
# Set palette: linen and sandstone dominant, lapis faience secondary, gold on trims; soulfire (the curse) as the one lit point. Family anchor:
# linen wrappings with gold trims.




def sarcophagus_bearer():
    """Sarcophagus Bearer (Petriman; defender): a tomb guard turned to stone (the Petriman's own painted stone, untouched) carrying a
    standing sarcophagus lid before it as a tower shield. The lid is built from the tomb's own materials, as they are painted: Cataclysm's
    polished glyph sandstone for the slab, gold for the bands and the face mask, lapis for the striped nemes. It cracks as it takes blows;
    broken, the bearer fights bare."""
    hosts()
    v = Variant('ee_petriman', rows=96)
    # repainted: its grey stone to a warm tomb stone (violet shadows, sandstone lights), its brown loincloth to grave linen
    brown = lambda c: c[0] > c[2] + 14 and max(c) < 150
    v.recolor([(None, brown, 'grave_linen'), (None, lambda c: True, 'tomb_stone')], keep=0.2)
    lid = v.bone('lid', 'botharms', [0, 16, -10])
    at(v, lid, [-6, 2, -12], [12, 22, 1.5], 'blk/polished_sandstone')              # the slab, the foot it stands on
    at(v, lid, [-5, 0.5, -12], [10, 1.5, 1.5], 'blk/cut_sandstone')
    for yy in (6, 11.5):                                                           # gold bands across it
        at(v, lid, [-6.25, yy, -12.3], [12.5, 1, 0.5], 'blk/gold')
    at(v, lid, [-4.5, 15, -12.4], [9, 8.5, 0.4], 'blk/lapis')                      # the nemes, gold-striped, its lappets
    for yy in (17, 19.5, 22):
        at(v, lid, [-4.6, yy, -12.6], [9.2, 0.5, 0.3], 'blk/gold')
    at(v, lid, [-2.5, 16, -12.9], [5, 6, 0.5], 'blk/gold')                         # the gold face mask over it
    at(v, lid, [-1, 22.5, -13], [2, 1.5, 0.4], 'blk/gold')                         # the cobra at its brow
    return v




MODELS = {
    'shriekwing': shriekwing,
    'resonant_custodian': resonant_custodian,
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
    'fallout_fly': fallout_fly,
    'sulfur_shellback': sulfur_shellback,
    'nuclear_slime': nuclear_slime,
    'patina_warden': patina_warden,
    'coppersmith': coppersmith,
    'coil_wisp': coil_wisp,
    'verdigris_mite': verdigris_mite,
    'rod_sentry': rod_sentry,
    'degausser': degausser,
    'repulsor': repulsor,
    'lodestone_shulker': lodestone_shulker,
    'ferrous_hound': ferrous_hound,
    'observer_array': observer_array,
    'hazmat_trooper': hazmat_trooper,
    'blistered_brute': blistered_brute,
    'sarcophagus_bearer': sarcophagus_bearer,
}

HOST = {'shriekwing': 'shriekbat', 'resonant_custodian': 'ancient_custodian', 'echo_reliquary': 'ossuary',
        'hollowmaw': 'sacraphague', 'aspis_twin_shield': 'gladius', 'stymphalian_harpy': 'vampflyer', 'bronze_cicada': 'drone',
        'maze_scorpion': 'scorpion', 'arachne': 'tarantula',
        'arc_spider': 'dw_spider', 'coffer_mimic': 'dw_spider', 'dwarven_bellows': 'dw_sphere', 'crucible_guardian': 'dw_guardian',
        'pressure_junction': 'dw_pipe', 'fallout_fly': 'ee_fly', 'sulfur_shellback': 'mc_dripper',
        'nuclear_slime': 'nuclear_slime_host', 'patina_warden': 'golem_host', 'coppersmith': 'illager_host', 'coil_wisp': 'allay_host', 'verdigris_mite': 'silverfish_host', 'rod_sentry': 'sentry_host', 'degausser': 'ac_notor', 'repulsor': 'ac_teletor', 'lodestone_shulker': 'shulker_host',
        'ferrous_hound': 'wolf_host', 'observer_array': 'ac_notor', 'hazmat_trooper': 'hazmat_trooper_host', 'blistered_brute': 'mo_devolved',
        'sarcophagus_bearer': 'ee_petriman'}

# ================================================================ The Toxic Caves, redesigned minibosses ================================================================


def containment_prowler():
    """Containment Prowler (Cataclysm's The Prowler; miniboss), step 1: the original model and its own hand-painted texture converted to the Toxic
    Caves: its lava seams run acid green (the project's vein glow), its black iron kept, its light steel on the steel ramp. Nothing added yet; flat
    faces (the host has some) are given a real block's relief in their own tone (tools/flatfix.py)."""
    hosts()
    ac_host('prowler')
    v = Variant('ac_prowler', rows=96, width=256)
    orange = lambda c: c[0] > 150 and c[0] > c[2] + 60
    H = 'host@chestplate'
    # added from the Prowler's own painted faces (they take the repaint below): a vent stack on each shoulder
    v.pair('upperbody', 'upperbody', [8.5, 37, 2], [3, 9, 3], H)
    v.pair('upperbody', 'upperbody', [8, 45.5, 1.5], [4, 3, 4], H)
    v.recolor([(None, orange, 'vein_glow'), (None, lambda c: min(c) > 110, 'steel_hs'), (None, lambda c: True, None)], keep=0.25, include_added=True)
    # added after the repaint, from Alex's Caves' real blocks: a backpack of three waste drums
    import flatfix
    drums = [v.cube('upperbody', [x, 21, 10], [6, 17 - (i % 2) * 3, 6], 'blk/metal_barrel') for i, x in enumerate((-9, -3, 3))]
    flatfix.retone(v, drums, 'iron')                                           # the barrel's purple-grey brought onto the Prowler's steel
    flatfix.fix_all(v)
    return v


MODELS['containment_prowler'] = containment_prowler
HOST['containment_prowler'] = 'ac_prowler'


def blighted_executioner():
    """Blighted Executioner (Immortal Executioner; miniboss): the host's own model and paint on the Toxic Caves' materials: its bone gone
    sick-yellow, its armour to waste-dark chitin, its blue glints to acid."""
    hosts()
    v = Variant('executioner', rows=96)
    bone = lambda c: min(c) > 120
    glint = lambda c: c[2] > c[0] + 25 and c[2] > 110
    v.pair('leftArmor', 'rightArmor', [-12.5, 37, -2], [2.5, 6, 2.5], 'host@Armor')           # corroded spikes on the pauldrons (its own armour faces)
    v.pair('leftArmor', 'rightArmor', [-9, 37, 2.5], [2.5, 5, 2.5], 'host@Armor')
    v.recolor([(None, glint, 'vein_glow'), (None, bone, 'sick_wing'), (None, lambda c: True, 'rad_chitin')], keep=0.25, include_added=True)
    import flatfix
    v.cube('body', [-3, 30, -8.2], [6, 6, 1.6], 'acid/lens')                                  # a lit acid core in the ribcage
    drums = [v.cube('body', [x, 24, 5], [6, 14, 6], 'blk/metal_barrel') for x in (-6.5, 0.5)]      # two waste canisters on its back
    flatfix.retone(v, drums, 'radrock')
    flatfix.fix_all(v)
    return v


def fallout_incarnation():
    """Fallout Incarnation (Metus Oblita's Incarnation; miniboss): the host's own model and paint on the Toxic Caves' materials: its pink flesh
    to waste-olive, its red veins and eyes to acid."""
    hosts()
    v = Variant('incarnation', rows=96)
    red = lambda c: c[0] > 170 and c[1] < 110 and c[2] < 130
    flesh = lambda c: c[0] > c[1] + 18 and max(c) > 70
    v.recolor([(None, red, 'vein_glow'), (None, lambda c: min(c) > 190, 'sick_wing'), (None, flesh, 'waste_grime'), (None, lambda c: max(c) < 120, 'rad_chitin'), (None, lambda c: True, None)], keep=0.25)
    import flatfix
    v.cube('body1', [-5, 21, 7], [10, 10, 7], 'blkg/acid')                                    # a swollen acid sac on its back
    v.cube('body1', [-6, 20, 6.5], [12, 1.5, 8], 'blk/acidic_radrock')
    v.pair('body1', 'body1', [8, 31, 0], [5, 5, 5], 'blkg/acid')                              # a lit growth on each shoulder
    flatfix.fix_all(v)
    return v


MODELS['blighted_executioner'] = blighted_executioner
HOST['blighted_executioner'] = 'executioner'
MODELS['fallout_incarnation'] = fallout_incarnation
HOST['fallout_incarnation'] = 'incarnation'


# ================================================================ Every set's variant minibosses, redesigned (0.283) ================================================================
# The ten hue-shift placeholders on the Prowler, Executioner, Aptrgangr and Kobolediator, rebuilt the way the Toxic pair was: the host's own
# paint on the set's designed ramps, and parts added from real blocks or the host's own faces (drawn in game by VariantAddonLayer).

def _set_materials():
    import variant_kit as VK
    mc = lambda n: ('mc', 'assets/minecraft/textures/block/%s.png' % n)
    for n in ('packed_ice', 'blue_ice', 'moss_block', 'mossy_stone_bricks', 'chiseled_stone_bricks', 'cracked_stone_bricks', 'sculk',
              'deepslate_tiles', 'polished_blackstone_bricks', 'soul_soil', 'bone_block_side', 'copper_block', 'exposed_copper', 'iron_block',
              'raw_gold_block', 'chiseled_deepslate', 'calcite', 'tuff', 'stone_bricks'):
        VK.BLOCKS.setdefault(n, mc(n))
    for k in ('glacier', 'granite', 'deepslate', 'tesla', 'soulfire', 'rune', 'molten', 'amber', 'mazesteel', 'hide', 'brick'):
        VK.PALETTES.setdefault(k, VK.RAMPS[k])
    VK.PALETTES.setdefault('moss', [(14, 22, 12), (24, 38, 18), (38, 58, 24), (56, 80, 30), (78, 104, 38), (104, 128, 50), (134, 152, 66), (166, 176, 90)])
    VK.PALETTES.setdefault('sculk', [(4, 14, 22), (8, 26, 36), (12, 42, 52), (18, 62, 72), (30, 92, 98), (52, 128, 126), (88, 168, 156), (140, 210, 196)])
    VK.PALETTES.setdefault('gilt', [(52, 26, 14), (92, 50, 18), (138, 84, 22), (182, 122, 30), (218, 162, 44), (238, 198, 72), (250, 226, 120), (254, 244, 180)])


SAT = lambda c: max(c) - min(c)
LIGHT = lambda c: min(c) > 115 and SAT(c) < 50
ORANGE = lambda c: c[0] > 150 and c[0] > c[2] + 60
GLINT = lambda c: c[2] > c[0] + 25 and c[2] > 110
GOLD = lambda c: c[0] > 120 and c[0] > c[2] + 45 and c[1] > c[2] + 15
ANY = lambda c: True


def _exe(paints, parts):
    hosts(); _set_materials()
    import flatfix
    v = Variant('executioner', rows=96)
    parts(v)
    v.recolor(paints, keep=0.25, include_added=True)
    flatfix.fix_all(v)
    return v


def rime_executioner():
    """Rime Executioner (Frozen): bone frosted to glacier white, armour rime-dark iron, its blue glints a cold rune light; packed-ice spurs on
    the pauldrons, a crown of blue-ice icicles down its back and a frozen rune heart."""
    def parts(v):
        v.pair('leftArmor', 'rightArmor', [-13, 37, -2], [3, 7, 3], 'blk/packed_ice')
        v.pair('leftArmor', 'rightArmor', [-10, 38, 2], [2, 5, 2], 'blk/packed_ice')
        for i, x in enumerate((-5, -1.5, 2)):
            v.cube('body', [x, 26 + (i % 2) * 2, 4.5], [3, 9 - (i % 2) * 2, 3], 'blk/blue_ice')
        v.cube('body', [-2.5, 30, -8.2], [5, 5, 1.6], 'rune/lens')
    return _exe([(None, GLINT, 'rune'), (None, LIGHT, 'glacier'), (None, ANY, 'iron_hs')], parts)


def tesla_executioner():
    """Tesla Executioner (Magnetic): armour to galena, bone to steel, glints to arc light; two lightning-rod masts on its back, copper coils
    on the pauldrons and a lit tesla core."""
    def parts(v):
        v.cube('body', [-5.5, 26, 4.5], [2, 18, 2], 'blk/lightning_rod')
        v.cube('body', [3.5, 26, 4.5], [2, 18, 2], 'blk/lightning_rod')
        v.cube('body', [-6, 25, 4], [12, 3, 3], 'blk/copper_block')
        v.pair('leftArmor', 'rightArmor', [-12.5, 36.5, -2.5], [3, 4, 4], 'blk/exposed_copper')
        v.cube('body', [-3, 30, -8.2], [6, 6, 1.6], 'tesla/lens')
    return _exe([(None, GLINT, 'tesla'), (None, LIGHT, 'steel_hs'), (None, ANY, 'galena_hs')], parts)


def soul_executioner():
    """Soul Executioner (Sanctum): bone ashen, armour a soot shroud, glints soul fire; a soul-soil reliquary on its back with a soul flame in
    it, bone spurs on the pauldrons, a soul heart."""
    def parts(v):
        v.cube('body', [-4, 26, 4.5], [8, 10, 5], 'blk/soul_soil')
        v.cube('body', [-2.5, 28, 9.4], [5, 6, 0.4], 'soulfire/lens')
        v.pair('leftArmor', 'rightArmor', [-13, 37, -1.5], [2, 7, 2], 'blk/bone_block_side')
        v.cube('body', [-3, 30, -8.2], [6, 6, 1.6], 'soulfire/lens')
    return _exe([(None, GLINT, 'soulfire'), (None, LIGHT, 'bone_hs'), (None, ANY, 'shroud_hs')], parts)


def _apt(paints, parts):
    hosts(); _set_materials()
    import flatfix
    v = Variant('aptrgangr', rows=96)
    parts(v)
    v.recolor(paints, keep=0.25, include_added=True)
    flatfix.fix_all(v)
    return v


ARMOR = ('armor', 'helmet', 'chestplate', 'axe', 'emblem', 'belt')


def _by_bone(armor, cloth, flesh, eyes=None):
    r = [(None, lambda c: SAT(c) > 60 and max(c) > 150, eyes)]       # its lit eyes and gems
    r += [(b, ANY, armor) for b in ARMOR] + [('cloth', ANY, cloth)] + [(None, ANY, flesh)]
    return r


def mummified_aptrgangr():
    """Mummified Aptrgangr (Tomb): armour gilded, cloth to grave linen, the body bound in sand-dry wraps; a lapis-and-gold nemes over the
    helmet, a gold scarab on the chestplate, linen wraps on the arms."""
    def parts(v):
        v.cube('helmet', [-6, 44, -1], [12, 9, 3], 'blk/lapis')
        v.cube('helmet', [-6.5, 52, -1.5], [13, 2, 4], 'blk/gold')
        v.cube('chestplate', [-3, 28, -8.8], [6, 5, 1], 'blk/gold')
        v.pair('l_arm', 'r_arm', [-17.5, 27, -4.5], [9, 3, 9], 'blk/linen')
    return _apt(_by_bone('gilt', 'grave_linen', 'sand_shell', 'amber'), parts)


def mossbound_aptrgangr():
    """Mossbound Aptrgangr (Stone Labyrinth): armour weathered granite, cloth gone to moss, its body mossed over; moss heaped on the
    pauldrons and helmet, a mossy-brick shoulder slab."""
    def parts(v):
        v.pair('l_arm_armor', 'r_arm_armor', [-25, 39.5, -6], [10, 3, 10], 'blk/moss_block')
        v.cube('helmet', [-5, 54, -7], [10, 2, 7], 'blk/moss_block')
        v.cube('chestplate', [-8, 33, 4], [16, 5, 3], 'blk/mossy_stone_bricks')
    return _apt(_by_bone('granite', 'moss', 'moss', 'vein_glow'), parts)


def barrow_aptrgangr():
    """Barrow Aptrgangr (Draugr): armour black barrow iron, cloth old hide, its body grave-grey, its eyes rune-lit; a carved barrow-stone slab
    across its back, bone horns on the helmet."""
    def parts(v):
        v.cube('chest', [-7, 24, 6], [14, 12, 3], 'blk/chiseled_deepslate')
        v.cube('chest', [-2, 27, 8.8], [4, 6, 0.4], 'rune/lens')
        v.pair('helmet', 'helmet', [-11.5, 49, -5], [3, 7, 3], 'blk/bone_block_side')
    return _apt(_by_bone('iron_hs', 'leather_hs', 'deepslate_hs', 'rune'), parts)


def _kob(paints, parts):
    hosts(); _set_materials()
    import flatfix
    v = Variant('kobolediator', rows=96)
    parts(v)
    v.recolor(paints, keep=0.25, include_added=True)
    flatfix.fix_all(v)
    return v


def petrified_gladiator():
    """Petrified Gladiator (Stone Labyrinth): bone turned to granite, its gold to weathered bronze-stone; chiseled-brick pauldrons and
    cracked slabs grown on its back, moss in the seams."""
    def parts(v):
        v.pair('left_shoulder', 'right_shoulder', [-27, 58, -6], [12, 4, 12], 'blk/chiseled_stone_bricks')
        v.cube('body', [-8, 44, 9], [16, 10, 4], 'blk/cracked_stone_bricks')
        v.cube('body', [-8.5, 53, 8.5], [17, 2, 5], 'blk/moss_block')
    return _kob([(None, GOLD, 'mazesteel'), (None, LIGHT, 'granite'), (None, ANY, 'deepslate')], parts)


def lodestone_gladiator():
    """Lodestone Gladiator (Magnetic): bone to galena, its gold to iron; a scarlet pole on one shoulder and an azure one on the other, a
    galena-brick yoke across its back."""
    def parts(v):
        v.cube('left_shoulder', [-27, 58, -6], [12, 4, 12], 'scarlet_hs')
        v.cube('right_shoulder', [15, 58, -6], [12, 4, 12], 'azure_hs')
        v.cube('body', [-10, 46, 9], [20, 6, 4], 'blk/galena_bricks')
    return _kob([(None, GOLD, 'iron_hs'), (None, LIGHT, 'galena_hs'), (None, ANY, 'deepslate_hs')], parts)


def sculkbound_gladiator():
    """Sculkbound Gladiator (Archaion): bone to deepslate, its gold to dulled steel, its dark parts overgrown teal; sculk heaped on the
    shoulders and back with lit sensor tendrils."""
    def parts(v):
        v.pair('left_shoulder', 'right_shoulder', [-26, 58, -5], [10, 3, 10], 'blk/sculk')
        v.cube('body', [-7, 42, 9], [14, 12, 3], 'blk/sculk')
        v.pair('body', 'body', [-5, 54, 9], [2, 7, 2], 'soulfire/lens')
    return _kob([(None, GOLD, 'steel_hs'), (None, LIGHT, 'deepslate_hs'), (None, ANY, 'sculk')], parts)


def _prow(paints, parts):
    hosts(); _set_materials(); ac_host('prowler')
    import flatfix
    v = Variant('ac_prowler', rows=96, width=256)
    parts(v)
    v.recolor(paints, keep=0.25, include_added=True)
    flatfix.fix_all(v)
    return v


def brazen_prowler():
    """Brazen Prowler (Asterion): the labyrinth's bronze war engine: steel to bronze, iron to brick-dark; bull horns on its chest, a bronze
    shield plate on its back, its forge glow kept."""
    def parts(v):
        v.pair('upperbody', 'upperbody', [6, 36, -11], [6, 3, 3], 'bronze_hs@chestplate')
        v.pair('upperbody', 'upperbody', [11, 38, -11], [2, 6, 2], 'blk/bone_block_side')
        v.cube('upperbody', [-8, 24, 11], [16, 14, 2], 'blk/raw_gold_block')
    return _prow([(None, ORANGE, None), (None, lambda c: min(c) > 110, 'bronze_hs'), (None, ANY, 'brick_hs')], parts)


def brass_prowler():
    """Brass Prowler (Dwemer): Dwemer brass and dark steel; two steam stacks and a copper gear housing on its back, its furnace glow kept."""
    def parts(v):
        v.pair('upperbody', 'upperbody', [3, 30, 11], [4, 16, 4], 'blk/copper_block')
        v.pair('upperbody', 'upperbody', [2.5, 45, 10.5], [5, 2, 5], 'blk/iron_block')
        v.cube('upperbody', [-3, 23, 11], [6, 8, 4], 'blk/exposed_copper')
    return _prow([(None, ORANGE, None), (None, lambda c: min(c) > 110, 'brass_hs'), (None, ANY, 'steel_hs')], parts)


for _f in (rime_executioner, tesla_executioner, soul_executioner, mummified_aptrgangr, mossbound_aptrgangr, barrow_aptrgangr,
           petrified_gladiator, lodestone_gladiator, sculkbound_gladiator, brazen_prowler, brass_prowler):
    MODELS[_f.__name__] = _f
HOST.update({n: 'executioner' for n in ('rime_executioner', 'tesla_executioner', 'soul_executioner')})
HOST.update({n: 'aptrgangr' for n in ('mummified_aptrgangr', 'mossbound_aptrgangr', 'barrow_aptrgangr')})
HOST.update({n: 'kobolediator' for n in ('petrified_gladiator', 'lodestone_gladiator', 'sculkbound_gladiator')})
HOST.update({n: 'ac_prowler' for n in ('brazen_prowler', 'brass_prowler')})
