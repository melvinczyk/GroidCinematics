"""The Delve miniboss variants' models (docs/MOB_ART.md): each is its host's own model and painting, re-shaded
bone by bone, with parts added (painted from the host's own faces, or the host's own cubes placed again). Kit: tools/variant_kit.py;
Blockbench: python3 tools/bb_variants.py sheets <dir> [id ...]. Front is -z, y up, host units."""
import os

from variant_kit import RES, Variant, asymmetric  # noqa: F401  (bb_variants imports asymmetric from here)


# ================================================================ Magnetic Caves ================================================================

def tesla_executioner():
    """Tesla Executioner (Immortal Executioner): the floating executioner wired into a Tesla rig. A copper coil spire on its back with ceramic
    insulator rings and a top-load ring holding a lit orb, a capacitor coil on each pauldron, conductor gauntlets on the forearms, cables from
    the spire to the shoulders, copper bands down the spine and a grounding rod at its tail. One lit point: the orb."""
    v = Variant('executioner', rows=96)
    v.skin([('Armor', 'copper', (2, 5)), ('Arm', 'host'), ('spine', 'host'), ('head', 'host'), ('body', 'slate')])

    coil = v.bone('tesla_spire', 'body', [0, 38, 8])
    v.cube(coil, [-3, 33, 6.5], [6, 6, 2], 'copper/soft@Armor')                  # the saddle on the back
    v.cube(coil, [-2, 38, 7.5], [4, 12, 4], 'copper/soft@Armor')                 # the column: three crossing stacks
    v.cube(coil, [-2.5, 38, 8.5], [5, 12, 2], 'copper/soft@head')
    v.cube(coil, [-1, 38, 7], [2, 12, 5], 'copper/soft@head')
    for y in (40, 44, 48):                                                   # ceramic insulator rings
        v.cube(coil, [-3, y, 6.5], [6, 1, 6], 'bone@head')
    v.cube(coil, [-4, 50, 6.5], [8, 2, 6], 'copper/soft@Armor')                  # the top-load ring
    v.cube(coil, [-3, 50, 5.5], [6, 2, 8], 'copper/soft@Armor')
    v.cube(coil, [-2, 52, 7.5], [4, 1, 4], 'iron@Armor')
    v.cube(coil, [-2, 53, 7.5], [4, 4, 4], 'tesla/lens')                    # the orb, caged
    v.pair(coil, coil, [-2.75, 53, 6.75], [0.75, 4.5, 0.75], 'iron@Armor')
    v.pair(coil, coil, [-2.75, 53, 11.5], [0.75, 4.5, 0.75], 'iron@Armor')
    v.cube(coil, [-2.75, 57.5, 6.75], [5.5, 0.75, 5.5], 'iron@Armor')
    v.cube(coil, [-0.5, 58.25, 9], [1, 1.5, 1], 'copper/soft@Armor')
    v.pair(coil, coil, [-7.5, 36.5, 3.5], [7, 1, 1], 'copper/soft@Armor', rotation=[0, -30, -8], pivot=[0, 37, 7])   # cables to the shoulders

    cl, cr = v.bone('tesla_coil_l', 'leftArmor', [-9, 38.5, -2]), v.bone('tesla_coil_r', 'rightArmor', [9, 38.5, -2])
    v.pair(cl, cr, [-10, 38.5, -3], [2, 5, 2], 'copper/soft@Armor')
    v.pair(cl, cr, [-10.5, 39.5, -3.5], [3, 1, 3], 'bone@head')
    v.pair(cl, cr, [-10.5, 41.5, -3.5], [3, 1, 3], 'bone@head')
    v.pair(cl, cr, [-11, 43.5, -4], [4, 1, 4], 'copper/soft@Armor')
    v.pair(cl, cr, [-10.5, 44.5, -3.5], [3, 1, 3], 'iron@Armor')

    # forearm parts ride the forearm cube's own bone (cube_r11 / cube_r13: the host turns it at rest)
    v.pair('cube_r11', 'cube_r13', [-15.5, 16, 0.5], [6, 2, 7], 'copper/soft@Armor')
    v.pair('cube_r11', 'cube_r13', [-15.5, 21, 0.5], [6, 1, 7], 'copper/soft@Armor')
    v.pair('cube_r11', 'cube_r13', [-16, 17.5, 2.5], [1, 6, 3], 'copper/soft@Armor')   # the capacitor on the outside of the wrist
    v.pair('cube_r11', 'cube_r13', [-16.5, 18.5, 3], [1, 1, 2], 'bone@head')
    v.pair('cube_r11', 'cube_r13', [-16.5, 21.5, 3], [1, 1, 2], 'bone@head')

    # the spine's bands and grounding rod ride its turned cubes' bones
    v.cube('cube_r15', [-4, 15, 0.3], [8, 1.5, 8], 'copper/soft@Armor')
    v.cube('cube_r16', [-4, 8, 4.8], [8, 1.5, 8], 'copper/soft@Armor')
    v.cube('cube_r16', [-1, 1.8, 7.8], [2, 3, 2], 'iron@Armor')             # tapering to a point
    v.cube('cube_r16', [-0.5, -0.2, 8.3], [1, 2, 1], 'iron@Armor')
    return v



# ================================================================ Soul Sanctum ================================================================

def soul_executioner():
    """Soul Executioner (Immortal Executioner): the sanctum's warden. Its armour gone to soul-black iron, a horned iron crown on the skull, a
    soul lantern swinging on a chain from each wrist (the two lit points), a tattered shroud on an iron yoke down its back, and bone spines
    rising along its tail."""
    v = Variant('executioner', rows=112)
    v.skin([('Armor', 'magnetite', (1, 5)), ('Arm', 'bone'), ('spine', 'bone'), ('head', 'bone'), ('body', 'host')])

    # the crown rides the skull's own (turned) bone
    v.cube('cube_r1', [-5, 47, -8.5], [10, 1.5, 10], 'iron/soft@Armor')
    v.cube('cube_r1', [-1, 48.5, -9.25], [2, 4, 2], 'iron/soft@Armor')                 # the front horn, tapering
    v.cube('cube_r1', [-0.75, 52.5, -9], [1.5, 2.5, 1.5], 'iron/soft@Armor')
    v.cube('cube_r1', [-0.5, 55, -8.75], [1, 1.5, 1], 'iron/soft@Armor')
    v.pair('cube_r1', 'cube_r1', [-4.25, 48.5, -9], [1.5, 3, 1.5], 'iron/soft@Armor')
    v.pair('cube_r1', 'cube_r1', [-4, 51.5, -8.75], [1, 2, 1], 'iron/soft@Armor')
    v.pair('cube_r1', 'cube_r1', [-5.75, 48.5, -5], [1.5, 4.5, 1.5], 'iron/soft@Armor', rotation=[0, 0, 12])   # the side horns, swept out
    v.pair('cube_r1', 'cube_r1', [-5.5, 53, -4.75], [1, 2.5, 1], 'iron/soft@Armor', rotation=[0, 0, 12], pivot=[-5, 49, -4.25])
    v.pair('cube_r1', 'cube_r1', [-4.25, 48.5, 0], [1.5, 2.5, 1.5], 'iron/soft@Armor')

    # the lanterns: a hook at the outside of the wrist, a chain of crossed links, an iron cage round a soul flame
    for L, R in (('cube_r11', 'cube_r13'),):
        v.pair(L, R, [-17.5, 19, 3.5], [2.5, 1, 1], 'iron/soft@Armor')
        v.pair(L, R, [-18, 16, 3.5], [1, 3, 1], 'iron/soft@Armor')
        v.pair(L, R, [-18.5, 13.5, 3.75], [2, 3, 0.5], 'iron/soft@Armor')
        v.pair(L, R, [-18, 12, 3.5], [1, 2, 1], 'iron/soft@Armor')
        v.pair(L, R, [-20, 11, 1.5], [5, 1, 5], 'iron/soft@Armor')
        v.pair(L, R, [-19, 11.75, 2.5], [3, 0.75, 3], 'iron/soft@Armor')
        v.pair(L, R, [-19.5, 7, 2], [4, 4, 4], 'soulfire/lens')
        v.pair(L, R, [-20.25, 7, 1.25], [0.75, 4, 0.75], 'iron/soft@Armor')
        v.pair(L, R, [-16, 7, 1.25], [0.75, 4, 0.75], 'iron/soft@Armor')
        v.pair(L, R, [-20.25, 7, 6], [0.75, 4, 0.75], 'iron/soft@Armor')
        v.pair(L, R, [-16, 7, 6], [0.75, 4, 0.75], 'iron/soft@Armor')
        v.pair(L, R, [-20, 6, 1.5], [5, 1, 5], 'iron/soft@Armor')
        v.pair(L, R, [-18.5, 5, 3], [2, 1, 2], 'iron/soft@Armor')

    # the shroud on its yoke: strips of different lengths make the torn hem
    sh = v.bone('shroud', 'body', [0, 38, 6])
    v.cube(sh, [-8, 36.5, 5], [16, 2, 3], 'iron/soft@Armor')
    v.cube(sh, [-3, 18, 7], [6, 19, 0.5], 'soul/soft@head')
    v.pair(sh, sh, [-7, 21, 6.5], [4, 16, 0.5], 'soul/soft@head', rotation=[6, 0, -4], pivot=[-5, 37, 6.75])
    v.pair(sh, sh, [-10, 25, 6], [3, 12, 0.5], 'soul/soft@head', rotation=[4, 0, -10], pivot=[-8.5, 37, 6.25])
    v.pair(sh, sh, [-4.5, 15, 7.25], [2, 4, 0.5], 'soul/soft@head')

    # bone spines along the tail, on the spine's turned cubes
    for bn, (y, z) in (('cube_r14', (28, 2.5)), ('cube_r15', (20, 6.0)), ('cube_r16', (13, 10.5))):
        v.cube(bn, [-0.75, y, z], [1.5, 3, 1.5], 'bone@head')
        v.cube(bn, [-0.5, y + 3, z + 0.25], [1, 2, 1], 'bone@head')
    return v


# ================================================================ Draugr Barrow ================================================================
# Hosts: Mebahel's Draugr models (vanilla biped proportions, front -z; arms 3 wide at x 4..7, legs 4 wide, head 8 with a 0.5 helmet layer).
# Mebahel poses arms and head at rest: neutral() clears it, our animations key every pose.

def _biped(v):
    v.neutral('RightArm', 'LeftArm', 'Head')
    b = v.bones()
    b['RightArm']['pivot'] = [-5.5, 22, 0]                                   # shoulders level and mirrored (the host has -4 and 5)
    b['LeftArm']['pivot'] = [5.5, 22, 0]


def draugr_jarl():
    """Draugr Jarl (Draugr Wight): a barrow-king. Fur mantle with oval brooches, a round shield slung on his back, a war horn at his belt, a
    banded helm with a nasal over the Wight's horns, iron pauldrons trimmed with fur, bracers, greaves, a frost axe in each hand."""
    v = Variant('wight_axe', rows=96)
    _biped(v)
    v.hide('sword')
    v.drop('rightItem')
    v.clone_mirror('axe', 'axe_l', 'LeftArm')                                # Mebahel's own war axe in the right hand, its mirror in the left

    m = v.bone('jarl_mantle', 'Body', [0, 24, 0])
    v.cube(m, [-6, 21.5, -4], [12, 4, 8], 'sw/ov_leather+fur')                    # the fur collar, a deep mantle over both shoulders
    v.pair(m, m, [1.25, 14.5, -4.3], [3.5, 7.5, 1], 'sw/ov_leather+fur')         # fur drapes down the chest either side of the brooches
    v.pair(m, m, [1.75, 13.5, -4.5], [2.5, 1.2, 0.8], 'sw/ov_leather+fur')
    v.pair(m, m, [1.5, 20.4, -4.5], [2, 2, 0.8], 'gold/soft@Body')    # oval brooches
    v.cube(m, [-1.5, 20.9, -4.4], [3, 0.8, 0.6], 'gold/soft@Body')        # the chain between them
    v.cube(m, [-4.5, 8, 2.1], [9, 14.5, 1], 'sw/ov_leather')                 # the mantle down the back, a ragged hem
    v.pair(m, m, [2.5, 6.5, 2.1], [2, 1.5, 1], 'sw/ov_leather')
    v.pair(m, m, [0.5, 6, 2.1], [1.5, 2, 1], 'sw/ov_leather')
    v.cube(m, [-0.5, 7, 2.1], [1, 1, 1], 'sw/ov_leather')

    sh = v.bone('jarl_shield', 'Body', [0, 18, 3.6])                        # the round shield: three crossing boards, iron bands, a boss
    v.cube(sh, [-4, 12.5, 3.1], [8, 11, 1], 'sw/sc_leather+wood')
    v.cube(sh, [-5, 13.5, 3.1], [10, 9, 1], 'sw/sc_leather+wood')
    v.cube(sh, [-3, 11.5, 3.1], [6, 13, 1], 'sw/sc_leather+wood')
    v.cube(sh, [-0.5, 11.5, 4.1], [1, 13, 0.4], 'sw/ov_iron')
    v.cube(sh, [-5, 17.5, 4.1], [10, 1, 0.4], 'sw/ov_iron')
    v.cube(sh, [-1.25, 16.75, 4.3], [2.5, 2.5, 1], 'sw/ov_mail')
    v.cube(sh, [-0.75, 17.25, 5.3], [1.5, 1.5, 0.5], 'sw/ov_mail')

    v.cube('Body', [-4.5, 11.25, -2.5], [9, 1.5, 5], 'sw/sc_leather')        # belt and buckle
    v.cube('Body', [-1, 11, -2.9], [2, 2, 0.5], 'gold/soft@Body')
    hn = v.bone('jarl_horn', 'Body', [0, 11.5, -3])                         # the war horn, hung at the belt, curling down to its tip
    v.cube(hn, [-1.25, 10, -3.9], [2.5, 0.75, 1.5], 'sw/ov_iron')
    v.cube(hn, [-1, 7.5, -3.85], [2, 2.5, 1.4], 'bone/soft@Head')
    v.cube(hn, [-0.75, 5.75, -3.75], [1.5, 1.75, 1.2], 'bone/soft@Head')
    v.cube(hn, [-0.5, 4.5, -3.5], [1, 1.25, 1], 'bone/soft@Head')
    v.cube(hn, [-0.25, 3.75, -3.25], [0.5, 0.75, 0.5], 'sw/ov_iron')

    v.cube('Head', [-4.6, 28.5, -4.6], [9.2, 1.25, 9.2], 'sw/ov_iron')     # the helm's brow band and nasal
    v.cube('Head', [-0.5, 25.5, -4.95], [1, 3, 0.45], 'sw/ov_iron')
    v.cube('Head', [-0.6, 29.75, -4.6], [1.2, 2.5, 9.2], 'sw/ov_iron')     # the ridge over the crown

    v.pair('Head', 'Head', [4.4, 29.6, -1.2], [2, 1.8, 2.4], 'bone/soft@Head')       # horns sweeping up and out in four stepped pieces
    v.pair('Head', 'Head', [5.8, 30.8, -1.0], [1.8, 2.4, 2], 'bone/soft@Head')
    v.pair('Head', 'Head', [6.8, 32.8, -0.8], [1.3, 2.6, 1.6], 'bone/soft@Head')
    v.pair('Head', 'Head', [7.1, 35.1, -0.6], [0.8, 2, 1], 'bone/soft@Head')
    v.cube('Body', [-3.5, 3.5, -2.9], [7, 8, 0.8], 'sw/ov_leather')                  # a tabard hanging from the belt, torn at the hem
    v.cube('Body', [-3.5, 10.2, -3.0], [7, 0.8, 0.9], 'gold/soft@Body')
    v.pair('LeftArm', 'RightArm', [3.4, 21, -3.4], [5.2, 4, 6.8], 'sw/ov_iron')     # big pauldrons, a lame under, bone spikes, a fur trim
    v.pair('LeftArm', 'RightArm', [3.7, 18.6, -3.1], [4.6, 2.4, 6.2], 'sw/ov_iron')
    v.pair('LeftArm', 'RightArm', [3.2, 24.9, -3.6], [5.6, 1.3, 7.2], 'sw/ov_leather+fur')
    v.pair('LeftArm', 'RightArm', [5.6, 26.2, -0.9], [1.6, 2, 1.8], 'bone/soft@Head')
    v.pair('LeftArm', 'RightArm', [6, 28.2, -0.5], [0.9, 1.8, 1], 'bone/soft@Head')
    v.pair('LeftArm', 'RightArm', [3.8, 12, -2.3], [3.4, 3.5, 4.6], 'sw/ov_iron')   # bracers
    v.pair('LeftArm', 'RightArm', [3.7, 15.5, -2.4], [3.6, 0.6, 4.8], 'sw/sc_leather')
    v.pair('LeftLeg', 'RightLeg', [-0.25, 0.5, -2.3], [4.3, 5, 4.6], 'sw/ov_iron')  # greaves, fur at the top
    v.pair('LeftLeg', 'RightLeg', [-0.35, 5.5, -2.45], [4.5, 1, 4.9], 'sw/ov_leather+fur')
    return v


def wraith_lord():
    """Wraith Lord (Skeleton Warrior): a barrow lord gone to mist. A deep hood under an iron soul crown (its gem the one lit point beside the
    eyes), a shoulder mantle, long tattered sleeves, a robe on each leg with a torn hem, a cape, and long bone claws instead of a blade."""
    v = Variant('skeleton_warrior', rows=128)
    _biped(v)
    v.hide('sword', 'axe')
    v.drop('all', 'Head2', 'RightLeg2', 'LeftLeg2')

    h = v.bone('wraith_hood', 'Head', [0, 24, 0])
    v.cube(h, [-5, 23.5, 1.5], [10, 9.5, 3.5], 'sw/ar_leather+shroud')
    v.pair(h, h, [4.6, 23.5, -4.4], [0.9, 9.5, 5.9], 'sw/ar_leather+shroud')
    v.cube(h, [-5, 33, -4.6], [10, 0.75, 9.6], 'sw/ar_leather+shroud')
    v.pair(h, h, [3.6, 31.5, -4.9], [1.5, 1.5, 1], 'sw/ar_leather+shroud')       # the hood's front lip
    c = v.bone('wraith_crown', 'Head', [0, 34, 0])
    v.cube(c, [-4.25, 33.75, -4.25], [8.5, 1, 8.5], 'sw/ov_mail')
    v.cube(c, [-0.5, 34.75, -4.45], [1, 3, 0.6], 'sw/ov_mail')
    v.cube(c, [-0.75, 35.25, -4.95], [1.5, 1.5, 0.5], 'rune/lens')          # the soul gem
    v.pair(c, c, [2, 34.75, -4.45], [1, 2, 0.6], 'sw/ov_mail')
    v.pair(c, c, [3.65, 34.75, -1], [0.6, 2.25, 2], 'sw/ov_mail')
    v.pair(c, c, [2.25, 34.75, 3.85], [1, 1.5, 0.6], 'sw/ov_mail')

    v.pair('LeftArm', 'RightArm', [3.6, 21.5, -2.6], [4, 3, 5.2], 'sw/ov_mail')    # iron at the shoulder
    v.pair('LeftArm', 'RightArm', [3.8, 13, -2.2], [3.4, 8.5, 4.4], 'sw/ar_leather+shroud')  # sleeves, torn at the cuff
    v.pair('LeftArm', 'RightArm', [3.8, 11, -2.2], [1.5, 2, 4.4], 'sw/ar_leather+shroud')
    v.pair('LeftArm', 'RightArm', [5.7, 10, -2.2], [1.5, 3, 4.4], 'sw/ar_leather+shroud')
    for x, z, ln in ((4.2, -0.9, 3), (5.2, -0.9, 3.5), (6.2, -0.9, 3)):        # claws, each tapering in two
        v.pair('LeftArm', 'RightArm', [x, 11.825 - ln, z], [0.6, ln, 0.6], 'bone@Leg')
        v.pair('LeftArm', 'RightArm', [x + 0.1, 11.825 - ln - 1.25, z - 0.4], [0.4, 1.25, 0.4], 'bone@Leg')

    v.cube('Body', [-4.6, 13, 2.2], [9.2, 10.5, 0.8], 'sw/ov_leather')    # cape in two lengths (no host face is as tall), ragged hem
    v.cube('Body', [-4.6, 4, 2.2], [9.2, 9, 0.8], 'sw/ov_leather')
    v.pair('Body', 'Body', [2.6, 2.5, 2.2], [2, 1.5, 0.8], 'sw/sc_leather')
    v.pair('Body', 'Body', [0.25, 1.5, 2.2], [1.5, 2.5, 0.8], 'sw/sc_leather')
    v.pair('LeftLeg', 'RightLeg', [-0.4, 1, -2.5], [4.4, 11, 5], 'sw/sc_leather+shroud')   # the robe on each leg
    v.pair('LeftLeg', 'RightLeg', [-0.4, 0, -2.5], [1.5, 1, 5], 'sw/ar_leather+shroud')
    v.pair('LeftLeg', 'RightLeg', [2.5, -0.5, -2.5], [1.5, 1.5, 5], 'sw/ar_leather+shroud')

    v.cube('Body', [-6, 23, 2.2], [12, 7, 1], 'sw/ar_leather+shroud')                          # a high ragged collar behind the crown
    v.pair('Body', 'Body', [5.2, 23, -3], [1, 6, 6], 'sw/ar_leather+shroud')
    v.pair('LeftArm', 'RightArm', [4.6, 24.2, -1], [1.6, 3, 1.6], 'sw/ov_mail')                # iron spikes on the shoulders
    v.pair('LeftArm', 'RightArm', [5.2, 26.6, -0.8], [1, 2.6, 1], 'sw/ov_mail')
    v.pair(c, c, [3, 36.4, -1], [1, 3, 1], 'sw/ov_mail')                                       # a taller crown: two more prongs and a high centre
    v.cube(c, [-0.5, 36.4, -4.3], [1, 4, 0.6], 'sw/ov_mail')
    v.pair('LeftLeg', 'RightLeg', [-0.9, 0, -3.0], [5, 2.2, 6], 'sw/ar_leather+shroud')       # the robe widening to a torn skirt
    v.cube('Body', [-5.4, 0, 2.3], [10.8, 3, 0.9], 'sw/sc_leather')
    return v


def frost_volva():
    """Frost Völva (Draugr): the barrow's seeress. A deep frost-rimed hood with a fur collar and a veil of bone charms, a long cloak, a dress
    panel on each leg, a charm necklace, and a Dragon Priest frost staff in each hand (Mebahel's own item sprite)."""
    v = Variant('draugr', rows=128)
    _biped(v)
    v.hide('sword', 'axe')
    v.drop('rightItem')

    h = v.bone('volva_hood', 'Head', [0, 24, 0])
    v.cube(h, [-5, 23.5, 1.5], [10, 10, 3.5], 'sw/ov_leather')
    v.cube(h, [-5.25, 23.25, -4.8], [10.5, 1, 9.75], 'sw/ov_leather+fur')       # fur round the hood's mouth
    v.pair(h, h, [4.6, 23.5, -4.4], [0.9, 10, 5.9], 'sw/ov_leather')
    v.cube(h, [-5, 33, -4.6], [10, 1, 9.6], 'sw/ov_leather')
    v.cube(h, [-1, 34, -2], [2, 1.5, 4], 'sw/ov_leather')                  # the hood's peak
    v.cube(h, [-4.6, 29.5, -4.9], [9.2, 0.6, 0.6], 'sw/sc_leather')       # the veil's cord and its charms
    for x, ln in ((3.2, 2.5), (1.6, 3)):
        v.pair(h, h, [x, 29.5 - ln, -4.85], [0.6, ln, 0.5], 'bone/soft@Head')
    v.cube(h, [-0.3, 26.25, -4.85], [0.6, 3.25, 0.5], 'bone/soft@Head')

    v.cube('Body', [-5, 22.5, -3], [10, 2.5, 6], 'sw/ov_leather+fur')               # fur collar, necklace
    v.cube('Body', [-2.5, 19.5, -2.45], [5, 0.5, 0.5], 'sw/sc_leather')
    v.pair('Body', 'Body', [1.5, 18.5, -2.7], [1, 1.25, 0.6], 'bone/soft@Head')
    v.cube('Body', [-0.5, 18, -2.75], [1, 1.5, 0.7], 'bone/soft@Head')
    v.cube('Body', [-4.6, 12.5, 2.2], [9.2, 10.5, 0.8], 'sw/ov_leather')     # cloak in two lengths, rimed hem
    v.cube('Body', [-4.6, 2, 2.2], [9.2, 10.5, 0.8], 'sw/ov_leather')
    v.pair('Body', 'Body', [2.6, 0.75, 2.2], [2, 1.25, 0.8], 'sw/ov_leather+rime')
    v.cube('Body', [-4.5, 11.25, -2.5], [9, 1.25, 5], 'sw/sc_leather')
    v.pair('LeftLeg', 'RightLeg', [-0.4, 0.5, -2.5], [4.4, 11, 5], 'sw/ar_leather+rime')    # dress panels
    v.pair('LeftLeg', 'RightLeg', [-0.4, 0, -2.6], [4.4, 0.75, 5.2], 'sw/ov_leather+rime')

    frost_staff(v)
    v.pair('LeftArm', 'RightArm', [3.8, 12, -2.3], [3.4, 2, 4.6], 'sw/ov_leather+fur')   # fur cuffs

    v.pair('Head', 'Head', [2.4, 34, -1.1], [1.3, 3.2, 1.3], 'bone/soft@Head')               # antlers of bone rising from the hood, forking twice
    v.pair('Head', 'Head', [3.1, 37, -1.0], [1.1, 3, 1.1], 'bone/soft@Head')
    v.pair('Head', 'Head', [4.2, 39.4, -0.9], [0.9, 2.6, 0.9], 'bone/soft@Head')
    v.pair('Head', 'Head', [4.6, 36.2, -0.9], [1.6, 1, 0.9], 'bone/soft@Head')
    v.pair('Head', 'Head', [1.2, 37.4, -1.0], [1.4, 1, 0.9], 'bone/soft@Head')
    v.cube('Body', [-6.5, 21.5, -3.9], [13, 3.5, 7.8], 'sw/ov_leather+fur')                   # a deep fur shawl
    v.pair('LeftArm', 'RightArm', [4.0, 24.8, -1.4], [1.8, 3.8, 1.8], 'frost/soft@Body')     # frost crystals grown from the shoulders
    v.pair('LeftArm', 'RightArm', [5.6, 25.4, -0.9], [1.1, 2.6, 1.1], 'frost/soft@Body')
    v.pair('LeftLeg', 'RightLeg', [-0.9, 0, -3.1], [5, 2, 6.2], 'sw/ov_leather+rime')         # the dress flaring out at the hem
    v.cube('Body', [-5.6, 0.2, 2.3], [11.2, 2.2, 0.9], 'sw/ov_leather+rime')                  # the cloak's trailing hem
    v.cube('Body', [-1.5, 10.8, -2.9], [3, 1.6, 0.8], 'gold/soft@Body')                       # a rune clasp on the belt
    return v


def frost_staff(v):
    """A Dragon Priest frost staff in each hand, modelled in cubes from the host's own materials: an iron-shod dark haft with two leather
    grips, a collar and a claw of four iron prongs round a frost crystal, bone charms hanging below the claw. Held upright at the fist."""
    for k, (arm, sx) in enumerate((('LeftArm', 1), ('RightArm', -1))):
        b = v.bone(('weapon_l', 'weapon_r')[k], arm, [5.5 * sx, 12.5, -0.5])
        x0 = 5.5 * sx
        c = lambda o, s_, spec: v.cube(b, [x0 + o[0] * sx - s_[0] / 2 if False else x0 - s_[0] / 2 + o[0], o[1], o[2] - 2.5], s_, spec)
        c([0, 2, -0.75], [1.5, 28, 1.5], 'sw/sc_leather+wood')   # the haft, from a shod foot to the head
        c([0, 1, -1], [2, 1.5, 2], 'sw/ov_iron')             # iron shoe
        c([0, 11.5, -1], [2, 3, 2], 'sw/ov_leather')         # the grip
        c([0, 20, -1], [2, 2, 2], 'sw/ov_leather')           # the upper grip
        c([0, 23, -1.25], [2.5, 1, 2.5], 'sw/ov_iron')       # collar
        for dx, dz in ((1.25, 0), (-1.25, 0), (0, 1.25), (0, -1.25)):   # the claw: four prongs
            c([dx, 24, dz - 0.5], [1, 3, 1], 'bone/soft@Head')
            c([dx * 1.2, 26.5, dz * 1.2 - 0.5], [0.6, 2, 0.6], 'bone/soft@Head')
        c([0, 24.5, -1], [2, 3.5, 2], 'rune/lens')           # the frost crystal
        c([0, 21.5, 0.5], [0.8, 1.5, 0.8], 'bone/soft@Head')  # charms
        c([0, 18.5, -1.2], [0.8, 1.5, 0.8], 'bone/soft@Head')


def skull_herald():
    """Skull Herald (Skeleton Warrior): a champion whose head fights on alone. A horned helm with a crest and cheek guards, bone pauldrons
    with spikes, a rune-cut greatshield on its back, a war skirt, and a sword in each hand (the host's blade and its mirror)."""
    v = Variant('skeleton_warrior', rows=96)
    _biped(v)
    v.hide('axe')
    v.drop('all', 'Head2', 'RightLeg2', 'LeftLeg2')
    v.clone_mirror('sword', 'sword_l', 'LeftArm')                              # Mebahel's own sword in the right hand, its mirror in the left

    v.cube('Head', [-0.5, 32.4, -4.4], [1, 2.5, 8.8], 'sw/dr_iron')        # crest
    v.cube('Head', [-4.6, 28.5, -4.6], [9.2, 1, 9.2], 'sw/dr_iron')        # brow band
    v.pair('Head', 'Head', [3.6, 24.5, -4.6], [1, 4, 3], 'sw/dr_iron')      # cheek guards
    v.pair('Head', 'Head', [4.5, 29, -1], [1.5, 1.5, 2], 'bone/soft@Leg')      # horns, sweeping up and out in four tapering pieces
    v.pair('Head', 'Head', [5.6, 29.75, -0.75], [1.5, 1.5, 1.5], 'bone/soft@Leg', rotation=[0, 0, 20])
    v.pair('Head', 'Head', [6.4, 31, -0.5], [1, 2, 1], 'bone/soft@Leg', rotation=[0, 0, 10])
    v.pair('Head', 'Head', [6.6, 32.75, -0.3], [0.6, 1.5, 0.6], 'bone/soft@Leg')

    v.pair('LeftArm', 'RightArm', [3.6, 21.8, -2.4], [4, 2.5, 4.8], 'sw/dr_iron')     # iron pauldrons with bone spikes
    v.pair('LeftArm', 'RightArm', [3.8, 20.5, -2.2], [3.6, 1.3, 4.4], 'sw/dr_iron')
    v.pair('LeftArm', 'RightArm', [5, 24.3, -0.5], [1, 1.5, 1], 'bone/soft@Leg')
    v.pair('LeftArm', 'RightArm', [5.2, 25.8, -0.3], [0.6, 1, 0.6], 'bone/soft@Leg')
    v.pair('LeftArm', 'RightArm', [3.8, 11.8, -1.4], [2.8, 3, 2.8], 'sw/dr_iron')     # vambraces

    gs = v.bone('herald_shield', 'Body', [0, 18, 3])                       # the greatshield: a tall heater of iron, a bone rim, a rune-cut boss
    v.cube(gs, [-4, 11, 2.3], [8, 12, 1], 'sw/dr_iron')
    v.cube(gs, [-3, 9, 2.3], [6, 2, 1], 'sw/dr_iron')
    v.cube(gs, [-1.5, 7.5, 2.3], [3, 1.5, 1], 'sw/dr_iron')
    v.cube(gs, [-4.5, 22.5, 2.2], [9, 1, 1.2], 'bone/soft@Leg')
    v.cube(gs, [-1.5, 15, 3.3], [3, 4, 0.6], 'bone/soft@Leg')
    v.cube(gs, [-0.5, 12, 3.3], [1, 10, 0.4], 'bone/soft@Leg')

    v.cube('Body', [-4.5, 11.3, -2.5], [9, 1.2, 5], 'sw/sc_leather')        # belt, war skirt front and back
    v.cube('Body', [-3.5, 7, -2.6], [7, 4.3, 0.6], 'sw/sc_leather')
    v.cube('Body', [-3.5, 7.5, 2], [7, 3.8, 0.6], 'sw/sc_leather')
    v.pair('LeftLeg', 'RightLeg', [0.6, 0.5, -1.4], [2.8, 4, 2.8], 'sw/dr_iron')     # greaves

    pole = v.bone('herald_banner', 'Body', [4, 20, 3])                                       # the herald's war banner on a bone pole
    v.cube(pole, [4.6, 6, 2.6], [1, 34, 1], 'bone/soft@Leg')
    v.cube(pole, [4.2, 40, 2.2], [1.8, 2.6, 1.8], 'bone/soft@Leg')
    v.cube(pole, [-3.4, 37, 2.8], [9, 1, 0.8], 'sw/dr_iron')                                  # the crossbar
    v.cube(pole, [-3.4, 27, 2.9], [8, 10, 0.7], 'sw/ar_leather')                               # the tattered flag with a pennant tail
    v.cube(pole, [-2.4, 24.4, 2.9], [6, 2.6, 0.7], 'sw/ar_leather')
    v.cube(pole, [-1.4, 22.4, 2.9], [4, 2, 0.7], 'sw/ar_leather')
    v.cube('Body', [-3.6, 14, -2.7], [7.2, 8.5, 0.7], 'bone/soft@Leg')                         # a breastplate of bone ribs
    for y in (15.2, 17.4, 19.6):
        v.cube('Body', [-3.8, y, -2.8], [7.6, 0.8, 0.9], 'sw/dr_iron')
    v.pair('LeftLeg', 'RightLeg', [0.4, 6.5, -2.8], [3.2, 5, 0.7], 'sw/dr_iron')               # tassets
    v.pair('LeftLeg', 'RightLeg', [0.4, 6.5, 2.1], [3.2, 5, 0.7], 'sw/dr_iron')
    v.pair('Head', 'Head', [-0.5, 33, 3.2], [1, 3, 1.2], 'bone/soft@Leg')
    return v


def herald_head():
    """The Skull Herald's head once it comes off (a mob of its own): the helmed skull with its horns and crest, a soul flame trailing from
    the neck (a soul-fire effect at the neck_flame bone, not cubes: MOB_ART's no solid-colour lights). Same painting as the body; the head floats with its centre a block up."""
    v = skull_herald()
    keep = {'Head'}
    v.g['bones'] = [b for b in v.g['bones'] if b['name'] in keep]
    v.added = [c for b in v.g['bones'] for c in b.get('cubes', []) if any(c is a for a in v.added)]
    hd = v.bones()['Head']
    hd.pop('parent', None)
    v.bone('neck_flame', 'Head', [0, 23, 0])      # an anchor only: the flame is a soul-fire effect drawn there in game (docs/VFX.md)
    v.shift(-12)
    return v


def cairnbearer():
    """Cairnbearer (Draugr): a hunched giant of the barrow carrying its own burial chest on its back (Mebahel's draugr chest, whole, with its
    own painting), held by straps over both shoulders; both forearms bound in cairn stones for fists."""
    v = Variant('draugr', rows=128)
    _biped(v)
    v.hide('sword', 'axe')
    v.drop('rightItem')
    chest = os.path.join(RES, 'mebahelcreaturesdraugr', 'geo', 'draugr_chest.geo.json')
    png = os.path.join(RES, 'mebahelcreaturesdraugr', 'textures', 'block', 'draugr_chest_texture.png')
    pack = v.bone('cairn_pack', 'Body', [0, 14, 2])
    v.graft(chest, png, 'cairn_pack', [0, 12, 10.5], 'chest_')

    v.pair('Body', 'Body', [1.5, 12.5, -2.45], [1.25, 11.5, 0.5], 'sw/sc_leather')    # straps over the shoulders, buckled
    v.pair('Body', 'Body', [1.5, 23.75, -2.45], [1.25, 0.6, 4.9], 'sw/sc_leather')
    v.pair('Body', 'Body', [1.25, 16, -2.7], [1.75, 1.5, 0.5], 'sw/ov_iron')
    v.cube('Body', [-4.5, 11.25, -2.5], [9, 1.25, 5], 'sw/sc_leather')

    for L in (('LeftArm', 'RightArm'),):                                   # the cairn fists: crossing stones, knuckles of rock
        v.pair(*L, [3.4, 8.5, -2.6], [4.2, 4.5, 5.2], 'sw/chest_stone')
        v.pair(*L, [3.9, 8, -3.1], [3.2, 5.5, 6.2], 'sw/chest_stone')
        v.pair(*L, [3.1, 9, -2.1], [4.8, 3.5, 4.2], 'sw/chest_stone')
        v.pair(*L, [3.7, 7.25, -2.85], [3.6, 0.75, 1.5], 'sw/chest_stone')
        v.pair(*L, [4.2, 13, -1.8], [2.6, 1.2, 3.6], 'sw/chest_stone')
        v.pair(*L, [3.6, 13.6, -2.2], [3.8, 0.6, 4.4], 'sw/sc_leather')

    v.pair('LeftArm', 'RightArm', [3.4, 24, -3.2], [5, 3.5, 6.4], 'sw/chest_stone')            # cairns stacked on the shoulders
    v.pair('LeftArm', 'RightArm', [4.0, 27.4, -2.4], [3.6, 3, 4.8], 'sw/chest_stone')
    v.pair('LeftArm', 'RightArm', [4.6, 30.2, -1.6], [2.2, 2.4, 3.2], 'sw/chest_stone')
    v.pair('LeftArm', 'RightArm', [3.0, 5.5, -3.6], [5.4, 4, 7.2], 'sw/chest_stone')           # heavier stone fists
    v.cube('Body', [-4.8, 17, -3.0], [9.6, 1, 6], 'sw/sc_leather')                              # a rope coil round the chest
    v.cube('Body', [-1.6, 9.2, -3.5], [3.2, 3, 1.6], 'bone/soft@Head')                          # skull trophies at the belt
    v.pair('Body', 'Body', [2.4, 9.8, -3.4], [2.4, 2.4, 1.4], 'bone/soft@Head')
    v.cube('Body', [-0.35, 9.6, -3.6], [0.7, 0.8, 0.3], 'sw/ov_iron')
    return v


MODELS = {
    'tesla_executioner': tesla_executioner,
    'soul_executioner': soul_executioner,
    'draugr_jarl': draugr_jarl,
    'wraith_lord': wraith_lord,
    'frost_volva': frost_volva,
    'skull_herald': skull_herald,
    'herald_head': herald_head,
    'cairnbearer': cairnbearer,
}
