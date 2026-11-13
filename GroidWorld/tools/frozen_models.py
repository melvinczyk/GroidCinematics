"""The Frozen Prison's own mobs (docs/delve/FROZEN_WAVE.md): the Frostbound Prisoner and the Cellmaster, on Cataclysm's Draugr and Royal
Draugr (the Frosted Prison's own kept), by docs/MOB_ART.md. Registered with bb_variants:

    python3 tools/bb_variants.py sheet <id> out.png

Painted sources (tools/refs/cataclysm, credited in docs/THIRD_PARTY.md): the frost cap of Cataclysm's frosted stone bricks (its artist's frost,
the drips see-through), its black steel block, its strange key and chain of soul binding; the crack stages are Minecraft's own block-breaking
overlay, which every player reads as "this is breaking".
"""
import os

from PIL import Image

import variant_kit as K
from variant_kit import Variant

HERE = os.path.dirname(os.path.abspath(__file__))
CAT = os.path.join(HERE, 'refs', 'cataclysm')
ICE = 'glacier/still@leg'   # the helm's calmest faces re-shaded light onto pale glacier ice: ice, not the host's ribs in blue
K.SWATCHES.update({
    'cat_frost': (os.path.join(CAT, 'frost_hem.png'), 0, 0, 16, 6, 4),          # white frost, icicle drips below it (the hem, gaps kept)
    'cat_frost_soft': (os.path.join(CAT, 'frost_hem_soft.png'), 0, 0, 16, 6, 4),  # the same frost, toned to the glacier ice it sits on
    'cat_steel': (os.path.join(CAT, 'black_steel_block.png'), 1, 1, 14, 14, 0),   # black steel plate, its rivet border trimmed
})

# The Royal and plain Draugr are posed at rest (the body turned, the head bowed and cocked): our clips key every pose (MOB_ART pitfall 9).
POSED = ('body', 'head', 'left_arm', 'right_arm', 'maw')


def host_c_draugr():
    """The Prisoner's host as it ships (reference sheet)."""
    return Variant('c_draugr', rows=64)


def host_royal_draugr():
    """The Cellmaster's host as it ships (reference sheet)."""
    return Variant('royal_draugr', rows=64)


def _eyes(v, layer):
    """The host's eye layer (Cataclysm draws a draugr's eyes as an emissive layer) copied into our glowmask: its one lit point (rule 7)."""
    import glob, zipfile
    jar = sorted(glob.glob(os.path.join(K.MODS, 'L_Enders_Cataclysm*.jar')))[-1]
    with zipfile.ZipFile(jar) as z, z.open('assets/cataclysm/textures/entity/draugar/' + layer) as f:
        im = Image.open(f).convert('RGBA')
    sx, sy = v.p.base_size[0] / im.width, v.p.base_size[1] / im.height
    for y in range(im.height):
        for x in range(im.width):
            q = im.getpixel((x, y))
            if q[3] > 0:
                for dy in range(int(sy)):
                    for dx in range(int(sx)):
                        v.p.gx[int(x * sx) + dx, int(y * sy) + dy] = q


def _no_skirt(v):
    """The host's wrapping skirt is one rigid box on the body down to the knees: every stride cuts the legs through it. Gone; the legs keep
    their own wrappings (and the Cellmaster's coat tails ride the legs)."""
    body = v.bones()['body']
    body['cubes'] = [c for c in body['cubes'] if c in v.added or c['size'] != [8.0, 11.0, 4.0]]


def _antlers(v):
    """The host's antler planes are unequal (10 wide on one side, 6 on the other): the larger one, mirrored, on both sides (rule 10)."""
    head = v.bones()['head']
    big = head['cubes'][3]
    v.dup_pair('head', 'head', 'head', 3, list(big['origin']))
    head['cubes'] = [c for i, c in enumerate(head['cubes']) if i not in (3, 4) or c in v.added]


# ================================================================ the Frostbound Prisoner ================================================================

def frostbound_prisoner():
    """Frostbound Prisoner (Cataclysm Draugr): one of the kept, still half inside the block of ice it was frozen in. The block holds it from
    hips to shoulders (a core crossed by two slabs, not a box), frost capping its top with drips running down, icicle teeth along its bottom,
    two shards jutting from its shoulders; the head pokes out, bowed. Freed, ice still clings to its forearms and shins. One lit point: its
    eyes (the host's own)."""
    v = Variant('c_draugr', rows=96)
    v.neutral(*POSED)
    _antlers(v)
    v.skin([('head', 'host'), ('maw', 'host'), ('arm', 'host'), ('leg', 'host'), ('body', 'host')])
    _eyes(v, 'draugr_layer.png')
    _no_skirt(v)
    v.bones()['right_arm_r1']['cubes'] = []                                          # a one-sided rag plane left floating by the neutral pose
    # the ice block: one mass on its own bone under the body (hidden when it shatters). Every piece sits on or in the core; nothing floats, and
    # the head rises out of its top. One calm ice ramp everywhere (rule 6): the frost is the same ice, lighter, with the artist's drips.
    ice = v.bone('ice_block', 'body', [0, 12, 0])
    v.cube(ice, [-7, 10.5, -5], [14, 13.5, 10], ICE)                                # the core, hips to shoulders
    v.cube(ice, [-8, 17, -5.5], [16, 7, 11], ICE)                                   # wider at the shoulders, where it froze round the arms
    v.cube(ice, [-6, 9.5, -4.5], [12, 2, 9], ICE)                                   # the hips, narrower
    v.cube(ice, [-6.5, 24, -4.5], [13, 1.5, 9], ICE)                                # a bevel round the neck: the head rises out of it
    v.cube(ice, [-3.5, 20.5, -6.6], [7, 4.5, 1.2], ICE)                              # ice frozen over its jutting jaw
    v.cube(ice, [-8.05, 22.5, -5.55], [16.1, 2, 11.1], 'sw/cat_frost_soft')         # frost on the shoulder slab's upper edge, drips on its sides
    for x, h in ((5.5, 2.5), (2.5, 1.5), (0.0, 2.0)):                               # icicles hanging from the shoulder slab's front and back
        if x == 0.0:
            v.cube(ice, [-0.5, 17 - h, -5.5], [1, h, 1], ICE)
            v.cube(ice, [-0.5, 17 - h, 4.5], [1, h, 1], ICE)
        else:
            v.pair(ice, ice, [x, 17 - h, -5.5], [1, h, 1], ICE)
            v.pair(ice, ice, [x, 17 - h, 4.5], [1, h, 1], ICE)
    v.pair(ice, ice, [6.5, 24, -3], [2, 3, 6], ICE)                                 # the slab's shoulders, rising toward the head
    v.pair(ice, ice, [7.6, 11.5, -2.5], [1.5, 5.5, 5], ICE)                         # a ridge down each side
    return v


def prisoner_cracks(png_in, geo, out_prefix):
    """The block's crack stages: Minecraft's breaking overlay (stages 2 and 5) laid over every face of the ice block's cubes, as two more
    textures the renderer swaps in (`<id>_cracked.png`, `<id>_splitting.png`)."""
    import json
    g = json.load(open(geo))['minecraft:geometry'][0]
    base = Image.open(png_in).convert('RGBA')
    sx, sy = base.width / g['description']['texture_width'], base.height / g['description']['texture_height']
    ice = next(b for b in g['bones'] if b['name'] == 'ice_block')
    for stage, name in ((2, 'cracked'), (5, 'splitting')):
        crack = Image.open(os.path.join(HERE, 'refs', 'vanilla', 'destroy_stage_%d.png' % stage)).convert('RGBA')
        img = base.copy()
        px = img.load()
        for c in ice['cubes']:
            if c['size'][1] < 6:                                                     # cap, teeth and shards stay whole
                continue
            for x0, y0, w, h, _ in K.cube_faces(c):
                for y in range(int(y0 * sy), int((y0 + h) * sy)):
                    for x in range(int(x0 * sx), int((x0 + w) * sx)):
                        a = crack.getpixel(((x - int(x0 * sx)) % 16, (y - int(y0 * sy)) % 16))
                        if a[3] > 0 and px[x, y][3] > 0:
                            q = px[x, y]
                            k = 1 - 0.38 * a[3] / 255                                # the crack is deeper, bluer ice, not dirt
                            px[x, y] = (int(q[0] * k * 0.92), int(q[1] * k), int(min(255, q[2] * k * 1.08)), q[3])
        img.save('%s_%s.png' % (out_prefix, name))


# ================================================================ the Cellmaster ================================================================

def cellmaster():
    """The Cellmaster, Keeper of the Kept (Cataclysm Royal Draugr, render scale 1.5): the gaoler chained to the prisoners he guards. A black
    steel coat closed at the front but for a gold-edged strip of the Royal Draugr's own wrappings, a high collar behind the head with a frosted hem, a collar yoke
    with three chains down his back (a centre one and a mirrored pair: in the fight they run to the prisoners), the Royal's gold pauldron on
    both shoulders, keys at the belt's front corners (Cataclysm's strange key), a soul lantern on a chain at his chest; the coat's tails ride his legs, a black steel crest on the
    antlered helm. Lit: the lantern and his eyes."""
    v = Variant('royal_draugr', rows=160)
    v.neutral(*POSED)
    _antlers(v)
    B = v.bones()
    # the Royal's gold pauldron sits on one shoulder only: gone, black steel pauldrons with a thin gold rim on both (rules 10, 20)
    B['right_arm_r1']['cubes'] = []
    v.skin([('head', 'host'), ('maw', 'host'), ('arm', 'host'), ('leg', 'host'), ('body', 'host')])
    _eyes(v, 'draugr_layer.png')                                                      # the Royal shares the Draugr's layout and eyes

    _no_skirt(v)
    # the coat: black steel over his back and chest (his arms cover his sides), closed at the front but for a gold-edged strip of the
    # family's wrappings; below the belt its tails ride the legs, front, back and outside, so a stride swings them and never cuts through
    v.cube('body', [-4.7, 12, 2.0], [9.4, 12.4, 0.8], 'sw/cat_steel')                # back
    v.pair('body', 'body', [1.1, 12, -2.8], [2.9, 11.6, 0.8], 'sw/cat_steel')         # the fronts
    v.pair('body', 'body', [1.0, 12, -2.95], [0.5, 11.6, 0.9], 'gold/soft@body')      # gold edging down the opening
    v.cube('body', [-4.6, 24.4, 1.4], [9.2, 5.0, 1.2], 'sw/cat_steel')                # the high collar behind his head
    for leg_r, leg_l in (('right_leg', 'left_leg'),):
        v.pair(leg_r, leg_l, [0.6, 2.0, -2.1], [2.8, 10.4, 0.8], 'sw/cat_steel')     # front tail
        v.pair(leg_r, leg_l, [0.6, 2.0, 1.3], [2.8, 10.4, 0.8], 'sw/cat_steel')      # back tail
        v.pair(leg_r, leg_l, [3.2, 2.0, -2.1], [0.8, 10.4, 4.2], 'sw/cat_steel')     # outside
        v.pair(leg_r, leg_l, [0.5, 0.3, -2.2], [3.6, 2.4, 4.4], 'sw/cat_frost_soft')  # the frosted hem round each tail
    v.cube('body', [-4.8, 11.2, -2.4], [9.6, 1.4, 4.8], 'gold/soft@body')              # the belt, the Royal's gold
    # the mantle and collar yoke over his shoulders, pauldrons on both arms
    v.cube('body', [-7, 23, -3], [14, 2.2, 6.2], 'sw/cat_steel')
    v.cube('body', [-5.5, 25.2, -2.4], [11, 1.4, 4.8], 'sw/cat_steel')
    v.pair('right_arm', 'left_arm', [3.4, 19.4, -2.7], [3.4, 3.6, 5.4], 'sw/cat_steel')
    v.pair('right_arm', 'left_arm', [3.3, 19.0, -2.8], [3.6, 0.7, 5.6], 'gold/soft@body')
    # three chains from the yoke down his back (links front-on and side-on in turn: a real chain, not a bar); in the fight they run on to
    # the prisoners (drawn by code from the last link)
    chains = [v.bone('chain_c', 'body', [0, 23, 3.4]), v.bone('chain_r', 'body', [3.6, 23, 3.4]), v.bone('chain_l', 'body', [-3.6, 23, 3.4])]
    for k, y in enumerate((19.6, 16.6, 13.6, 10.6, 7.6)):
        for ch, x0, dy in ((chains[0], 0, 0), (chains[1], 3.6, 1.5)):
            for part in link(k % 2 == 0, x0, y + dy, 3.9):
                if ch is chains[0]:
                    v.cube(ch, part[0], part[1], 'iron/calm@head')                  # bright iron: the chains are his focal part (rule 22)
                else:
                    v.pair(chains[1], chains[2], part[0], part[1], 'iron/calm@head')
    # keys on the belt's front corners, hanging clear of the arms and the stride: the strange key sprite as sprite-row cubes on an iron ring
    v.pair('body', 'body', [3.0, 9.6, -3.2], [0.8, 2.0, 0.8], 'iron/soft@head')
    kr, kl = v.sprite_weapon(os.path.join(CAT, 'strange_key_iron.png'), ('body', 'body'), grip=(13, 3), px=0.2, depth=0.4,
                             hand=(3.4, 10.8, -2.9), tilt=135)
    kr['name'], kl['name'] = 'keys_r', 'keys_l'
    # the soul lantern on a hook at the coat's front, below his jutting jaw and above any stride
    lan = v.bone('lantern', 'body', [0, 18, -3.2])
    for part in link(True, 0, 15.8, -3.25):
        v.cube(lan, part[0], part[1], 'iron/calm@head')
    v.cube(lan, [-1.5, 15.2, -4.7], [3, 0.8, 3], 'sw/cat_steel')
    v.cube(lan, [-1.1, 12.8, -4.3], [2.2, 2.4, 2.2], 'soulfire/lens')
    v.cube(lan, [-1.5, 12.0, -4.7], [3, 0.8, 3], 'sw/cat_steel')
    v.cube(lan, [-1.5, 12.8, -3.3], [3, 2.4, 0.4], 'sw/cat_steel')                    # its back plate, against the coat
    # a black steel crest along the helm
    v.cube('head', [-0.6, 32, -5.6], [1.2, 1.6, 9.2], 'sw/cat_steel')
    v.cube('head', [-0.4, 33.6, -4.6], [0.8, 1.0, 7.0], 'sw/cat_steel')
    return v


def link(front, x, y, z):
    """One open chain link centred at (x, z), its top at y + 3.2: two side bars and two end bars round a hole, facing front (in the x-y
    plane) or side (in the z-y plane) so neighbours interlock. Returns [(origin, size)]."""
    t, w, h = 0.5, 2.2, 3.2
    if front:
        return [([x - w / 2, y, z - t / 2], [t, h, t]), ([x + w / 2 - t, y, z - t / 2], [t, h, t]),
                ([x - w / 2 + t, y + h - t, z - t / 2], [w - 2 * t, t, t]), ([x - w / 2 + t, y, z - t / 2], [w - 2 * t, t, t])]
    return [([x - t / 2, y, z - w / 2], [t, h, t]), ([x - t / 2, y, z + w / 2 - t], [t, h, t]),
            ([x - t / 2, y + h - t, z - w / 2 + t], [t, t, w - 2 * t]), ([x - t / 2, y, z - w / 2 + t], [t, t, w - 2 * t])]


def frostbound_prisoner_freed():
    """The Prisoner out of its ice (the same model, the block's bone empty): for the sheet."""
    v = frostbound_prisoner()
    v.hide('ice_block')
    return v


MODELS = {'frostbound_prisoner_freed': frostbound_prisoner_freed, 'host_c_draugr': host_c_draugr, 'host_royal_draugr': host_royal_draugr,
          'frostbound_prisoner': frostbound_prisoner, 'cellmaster': cellmaster}
