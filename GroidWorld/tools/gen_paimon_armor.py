#!/usr/bin/env python3
"""Paimon's armor, in his two shapes: his own body on the player, every face his own texture.

  python tools/gen_paimon_armor.py              (both: paimon, paimon_gem)
  ARMOR_STEVE=loud python tools/gen_paimon_armor.py   (a player inside, its second skin layer magenta, as <name>_dbg)

His model (geo/paimon.geo.json, ported from Wrath of Paimon by gen_paimon_assets.py) is already a player's size: an 8 head in a 10 hood, an
8x12x4 robe, 4x12x4 arms in 6x14x6 sleeves, 4x12x4 legs, a cape, two 38-wide wings and a halo. So nothing is reshaped: each part is set on
the player's matching bone, grown only as much as it must be to clear the skin's second layer.
  * helm: his hood alone, the wearer's own face in its opening; his halo hung behind the head (it rides the head, not the back as on him), a little smaller.
  * chest: his robe, his cape, his wings (bones armorWingL/R: the renderer beats them), at 0.8.
  * arms: his sleeves over his arms. Legs: his legs, the robe's hem; boots: the lower legs.
The normal shape wears textures/entity/paimon.png (no glow); the gem dust shape paimon_gem.png, lit by paimon_gem_glowmask.png
(the cracks, the runes, the halo). The undersides of his hands and soles, which he never shows, are sealed with his own pixels. Writes geo/armor/<name>.geo.json, textures/models/armor/<name>[_glow].png and the animation.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gen_armor import Boss, Model, RES, seal  # noqa: E402

GEO = os.path.join(RES, 'geo', 'paimon.geo.json')
TEX = os.path.join(RES, 'textures', 'entity')


def body(look):
    tex = os.path.join(TEX, look + '.png')
    glow = os.path.join(TEX, look + '_glowmask.png')
    return Boss('pm', 'cultofazazel', GEO, tex, glow if os.path.exists(glow) else None)


def paimon(look):
    pm = body(look)
    m = Model()
    # ---- helm: his hood alone (10 wide: it clears the hat layer's 9), the wearer's own face in its opening (the owner, 2026-10-28); his halo behind
    m.transplant(pm, ['Head'], 'Head', (0, 24, 0), (0, 24, 0), 1.0, cubes={'Head': [1]}, tag='h')
    m.transplant(pm, ['halo'], 'Head', (-0.5, 34, 8), (-0.4, 33.2, 6.4), 0.8, tag='halo')
    # ---- chest: his robe over the jacket layer, the cape and the wings
    m.graft(pm, ['Body'], 'Body', (-4.6, 11.6, -2.6, 4.6, 24.4, 2.6), cubes={'Body': [0]})
    m.transplant(pm, ['CAPE'], 'Body', (0, 24, 0), (0, 24, 0.6), (1.15, 1.0, 1.0), tag='cape')
    for wing, side in (('wing1', 'L'), ('wing2', 'R')):
        bone = 'armorWing' + side
        m.sub(bone, 'Body', (0, 19.5, 3.0))
        m.transplant(pm, [wing], 'Wing' + side, (0, 19.5, 3), (0, 19.5, 3.0), 0.8, tag='w' + side)  # (transplant hangs it from 'armor' + target)
    # ---- arms: his sleeves, the arm under each (his RightArm is at -x, as the player's)
    # (his arm itself is 4 wide, the skin's sleeve layer 4.5: it is fitted over that, the sleeve set on as he wears it)
    m.transplant(pm, ['RightArm'], 'RightArm', (-6, 21, 0), (-5, 22, 0), 1.08, cubes={'RightArm': [0]}, tag='ra', retex={('RightArm', 0): seal(('down',))})
    m.transplant(pm, ['LeftArm'], 'LeftArm', (6, 21, 0), (5, 22, 0), 1.08, cubes={'LeftArm': [0]}, tag='la', retex={('LeftArm', 0): seal(('down',))})
    m.graft(pm, ['RightArm'], 'RightArm', (-8.35, 11.65, -2.35, -3.65, 24.35, 2.35), cubes={'RightArm': [1]}, retex={('RightArm', 1): seal(('down',))})
    m.graft(pm, ['LeftArm'], 'LeftArm', (3.65, 11.65, -2.35, 8.35, 24.35, 2.35), cubes={'LeftArm': [1]}, retex={('LeftArm', 1): seal(('down',))})
    # ---- legs: the upper legs and the robe's hem; boots the lower legs (his legs stand where the player's do)
    for leg, boot, sx in (('RightLeg', 'RightBoot', -1), ('LeftLeg', 'LeftBoot', 1)):
        x0, x1 = (-4.3, 0.1) if sx < 0 else (-0.1, 4.3)
        m.graft(pm, [leg], leg, (x0, 4.6, -2.3, x1, 12.3, 2.3), cut=(0.38, 1.0))
        bx0, bx1 = (-4.5, 0.3) if sx < 0 else (-0.3, 4.5)
        m.graft(pm, [leg], boot, (bx0, -0.45, -2.5, bx1, 5.0, 2.5), cut=(0.0, 0.42), retex={(leg, 0): seal(('down',))})  # his sole is see-through
    return m.write(look)


if __name__ == '__main__':
    for look in sys.argv[1:] or ['paimon', 'paimon_gem']:
        print(look, 'glow layer' if paimon(look) else 'no glow')
