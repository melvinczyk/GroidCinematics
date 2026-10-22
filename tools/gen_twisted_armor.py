#!/usr/bin/env python3
"""The Twisted Warden's armor (Yazz's Dungeons The Sequel, ydtwo): its own parts on the player, each at one even scale.

  python tools/gen_twisted_armor.py          (ARMOR_STEVE=loud: a player inside, its second skin layer magenta, as twisted_dbg)

The model is the mod's Java TwistedWardenModel, converted once by java_model_geo.py into tools/.cache/ydtwo; every face is the
Warden's own texture and glow (assets/ydtwo/textures/entity/twisted_warden). Writes what gen_armor.py writes for a set:
geo/armor/twisted.geo.json, textures/models/armor/twisted[_glow].png, animations/armor/twisted.animation.json.
"""
import os
import subprocess
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gen_armor import Boss, Face, LIBS, Model, ROOT, even  # noqa: E402

TEX = 'assets/ydtwo/textures/entity/twisted_warden/twisted_warden'


def warden():
    geo = os.path.join(ROOT, 'tools', '.cache', 'ydtwo', 'twisted_warden.geo.json')
    if not os.path.exists(geo):
        os.makedirs(os.path.dirname(geo), exist_ok=True)
        jar = sorted(f for f in os.listdir(LIBS) if f.startswith('ydtwo') and f.endswith('.jar'))[-1]
        subprocess.run([sys.executable, os.path.join(ROOT, 'tools', 'java_model_geo.py'), os.path.join(LIBS, jar),
                        'com.yd2.client.model.boss.TwistedWardenModel', geo], check=True)
    return Boss('tw', 'ydtwo', geo, TEX + '.png', TEX + '_glow.png')


def souls(tw, s, w, h, d, at=(0, 0)):
    """The faces of a w x h x d box cut from the Warden's soul vortex (the swirl it holds in its maw, glowing) at its own pixel size
    for scale `s`, starting `at` (u, v) pixels into the swirl."""
    k = tw.k
    u0, v0 = 445 + at[0], 0 + at[1]  # upper_inner_mouth3's face: the swirl's first frame (67 x 45)

    def crop(pw, ph):
        pw, ph = max(1, round(pw / s)), max(1, round(ph / s))
        b = (int(u0 * k), int(v0 * k), int((u0 + pw) * k), int((v0 + ph) * k))
        img = tw.tex.crop(b)
        img.putalpha(255)  # the swirl is a hair see-through (alpha 250) in its maw; worn, it is the solid lining between the jaws
        return img, tw.glow.crop(b)
    return {'north': crop(w, h), 'south': crop(w, h), 'east': crop(d, h), 'west': crop(d, h), 'up': crop(w, d), 'down': crop(w, d)}


def box(m, target, origin, size, faces):
    """A cube of our own whose faces are given pixels (the Warden's own, cut by `souls`)."""
    out = m.cubes[target]
    cube = {'origin': [round(v, 4) for v in origin], 'size': [round(v, 4) for v in size], 'uv': {}}
    for fname, (img, glow) in faces.items():
        face = Face(fname, img.size[0], img.size[1], m.rng)
        face.img, face.glow = img, glow
        entry = {'uv': [0, 0], 'uv_size': [img.size[0], img.size[1]]}
        cube['uv'][fname] = entry
        m.faces.append((entry, face))
    out.append(cube)


def side_front(f):
    """retex for its head: the blank hide of its side on the front too (the fangs and souls are the helm's face, not its own)."""
    return {**f, 'north': f['east']}


def twisted():
    """The Twisted Warden on the player, built from its own parts standing off the body.

    Helm: its hide over the head, its jaws closed over the face, upper fangs over the brow and lower fangs over the chin, the soul
    vortex it holds in its maw glowing in the slit between them where the eyes are; a crown of its bone fingers rising from the crown
    tilted back, and its curled glowing tendrils sweeping up and back from either side, as they rise from its own head.
    Chest: its maw held open: the upper jaw over the chest, ribcage and spine on the back, upper fangs hanging; the lower jaw and fangs at
    the waist; between them the soul vortex all the way round (Soul Vomit pours from it).
    Arms: its long arms, sawn to the forearm and fist with the bone claws at the knuckles; its bone fingers rising from each shoulder,
    splayed outward. Legs and boots: its legs, hide over the thigh, bone toes on the boots."""
    tw = warden()
    m = Model()
    # ---- helm
    even(m, tw, ['head'], 'Head', 0.52, (0, 23.3, -5.46), retex={('head', 0): side_front})
    fs = 0.2
    even(m, tw, ['upper_mouth'], 'Head', fs, (0, 28.4, -5.96), cubes={'upper_mouth': [1]}, depth=1.0)
    even(m, tw, ['down_mouth'], 'Head', fs, (0, 23.3, -5.96), cubes={'down_mouth': [0]}, depth=1.0)
    box(m, 'Head', (-4.9, 26.2, -5.76), (9.8, 2.3, 0.6), souls(tw, fs, 9.8, 2.3, 0.6, (6, 20)))
    # the crown: four of its bone fingers each side of the crest, leaning back and out
    for sx, arm in ((1, 'right_arm_pivot'), (-1, 'left_arm_pivot')):
        crown = 'armorCrown' + ('L' if sx > 0 else 'R')
        m.sub(crown, 'Head', (2.6 * sx, 32.4, 0), rot=(-28, 0, -14 * sx))
        even(m, tw, [arm], crown, 0.2, (2.6 * sx, 31.6, -2.5), cubes={arm: [1, 2, 3, 4]})
    # the tendrils: the curled one (its last, fully grown frame) from each side of the head, swept back
    for sx in (1, -1):
        t = 'armorTendril' + ('L' if sx > 0 else 'R')
        m.sub(t, 'Head', (5.6 * sx, 27.0, 0), rot=(0, 30 * sx, 0))
        even(m, tw, ['attack_tendril_right8'], t, 0.3, (sx * 9.4, 24.6, 0.0), mirror=sx < 0)
    # ---- chest: the maw held open, the soul vortex between the jaws
    s = 0.14
    even(m, tw, ['down_mouth'], 'Body', s, (0, 12.0, -3.29 - 16 * s))
    even(m, tw, ['upper_mouth'], 'Body', s, (0, 17.1, -3.29 - 16 * s), cut=(0.0, 0.87))
    box(m, 'Body', (-4.6, 14.9, -3.05), (9.2, 2.3, 6.1), souls(tw, s, 9.2, 2.3, 6.1))
    # ---- arms (its x>0 arm is the player's left): forearm and fist, the bone fingers splayed from the shoulder
    for arm_bone, sx, arm in (('LeftArm', 1, 'right_arm_pivot'), ('RightArm', -1, 'left_arm_pivot')):
        sa = 0.26
        even(m, tw, [arm], arm_bone, sa, (6.0 * sx, 11.3, -3.25), cubes={arm: [0]}, cut=(0.0, 0.54))
        fingers = 'armorClaws' + arm_bone
        m.sub(fingers, arm_bone, (7.6 * sx, 23.6, 0), rot=(0, 0, -18 * sx))
        even(m, tw, [arm], fingers, sa, (7.6 * sx, 23.2, -3.25), cubes={arm: [1, 2, 3, 4]})
    # ---- legs: its legs, the hide over the thigh, the bone toes on the boots
    for leg_bone, boot, sx, leg in (('LeftLeg', 'LeftBoot', 1, 'right_leg'), ('RightLeg', 'RightBoot', -1, 'left_leg')):
        sl = 0.27
        even(m, tw, [leg], leg_bone, sl, (2.2 * sx, 5.8, -3.375), cut=(0.22, 1.0))
        even(m, tw, [leg], boot, sl, (2.2 * sx, -0.3, -3.5), cut=(0.0, 0.8))
    return m.write('twisted')

if __name__ == '__main__':
    print('twisted', 'glow layer' if twisted() else 'no glow')
