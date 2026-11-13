"""The Delve miniboss variants' models (docs/MOB_ART.md, docs/proposals/DELVE_VARIANTS.md): each is its host's own model and painting, re-shaded
bone by bone, with parts added (painted from the host's own faces, or the host's own cubes placed again). Kit: tools/variant_kit.py;
Blockbench: python3 tools/bb_variants.py sheets <dir> [id ...]. Front is -z, y up, host units."""
from variant_kit import Variant, asymmetric  # noqa: F401  (bb_variants imports asymmetric from here)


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


MODELS = {
    'tesla_executioner': tesla_executioner,
    'soul_executioner': soul_executioner,
}
