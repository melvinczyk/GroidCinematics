"""Helvar's Echo: his soul, built from his own rig. Every bone, pivot and rotation of Block Factory's knight_boss model is kept (so all of
his animations drive it), but his armour is taken off: each plate is replaced by what is under it. A long bone knobbed at both ends
down every limb, joints where his pauldrons were, a hollow ribcage of rib bars round a spine in his chest, a pelvis ring, a segmented
spine in his body, finger bones. His helmet, face and sword stay as they are; his cape is gone. The skin is his phase-two texture with
two small bone patches added (and its _emissive twin for Block Factory's glow layer: the bones faintly lit, his eyes and blade as they
were). In game it is drawn see-through and blue (HelvarRenderer).

    python tools/gen_helvar_echo.py      (reads the Block Factory jar in libs/)
"""
import io
import json
import os
import random
import zipfile

from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
JAR = os.path.join(ROOT, 'libs', 'block_factorys_bosses-2.1.2.jar')
ASSETS = os.path.join(ROOT, 'src/main/resources/assets/groidcinematics')

KEEP = {'head', 'helmet', 'head_under', 'jaw', 'eyes', 'phase0_eyes', 'sword', 'sword6', 'sword2', 'sword3', 'sword9', 'sword7', 'sword8',
        'dagger', 'dagger2', 'dagger3', 'dagger4', 'root_skeleton', 'torso2', 'torso', 'head2', 'left_arm', 'right_arm', 'right_leg',
        'left_leg', 'right_leg2', 'left_leg2', 'skirt', 'sword4', 'root_skeleton2', 'torso3', 'torso4', 'head4', 'right_leg3', 'right_leg4',
        'left_leg3', 'left_leg4', 'skirt2', 'left_arm2', 'right_arm2', 'sword5', 'head_pieces'}
DROP = {'cape', 'cape_001', 'cape_002'}
RIBS, BODY = {'chest'}, {'body'}


def jar(path):
    with zipfile.ZipFile(JAR) as z:
        return z.read(path)


def free_spot(img, w, h):
    """A clear w x h corner of the texture to paint the bone patches into."""
    W, H = img.size
    a = img.getchannel('A')
    for y in range(H - h, -1, -2):
        for x in range(W - w, -1, -2):
            if a.crop((x, y, x + w, y + h)).getextrema()[1] == 0:
                return x, y
    raise SystemExit('no room on the texture for the bone patches')


def faces(patch):
    u, v = patch
    return {f: {'uv': [u, v], 'uv_size': [8, 8]} for f in ('north', 'east', 'south', 'west', 'up', 'down')}


def cube(base, center, size, patch):
    """A cube of {@code size} centred on {@code center}, in the frame (rotation, pivot) of {@code base}."""
    c = {'origin': [round(center[i] - size[i] / 2, 3) for i in range(3)], 'size': [round(s, 3) for s in size], 'uv': faces(patch)}
    for k in ('rotation', 'pivot'):
        if k in base:
            c[k] = base[k]
    return c


def limb(c, bone_p, knob_p):
    """A long bone through the middle of an armour piece, along its longest side, knobbed at both ends."""
    o, s = c['origin'], c['size']
    ctr = [o[i] + s[i] / 2 for i in range(3)]
    L = max(range(3), key=lambda i: s[i])
    others = [s[i] for i in range(3) if i != L]
    t = max(1.4, min(3.0, min(others) * 0.28))
    size = [t] * 3
    size[L] = s[L] * 0.88
    out = [cube(c, ctr, size, bone_p)]
    k = t * 1.7
    for sgn in (-1, 1):
        kc = list(ctr)
        kc[L] += sgn * (s[L] * 0.44 - k * 0.4)
        ks = [k] * 3
        ks[L] = k * 0.8
        out.append(cube(c, kc, ks, knob_p))
    return out


def joint(c, knob_p):
    """A pauldron, a gauntlet's cuff: what is under it is a joint."""
    o, s = c['origin'], c['size']
    ctr = [o[i] + s[i] / 2 for i in range(3)]
    k = max(2.5, min(5.0, min(s) * 0.35))
    return [cube(c, ctr, [k, k, k], knob_p)]


def ribcage(c, bone_p, knob_p):
    """Rib rings stacked up the chest (x across, y up, z through: his chest plate is drawn upright), widest in the middle, parted at the
    front round a short sternum, a spine up the middle."""
    o, s = c['origin'], c['size']
    ctr = [o[i] + s[i] / 2 for i in range(3)]
    w, h, d = s
    out = [cube(c, ctr, [3.0, h * 0.95, 3.0], bone_p)]
    t = 1.5
    profile = [0.5, 0.68, 0.8, 0.84, 0.8, 0.66]
    for k, f in enumerate(profile):
        y = o[1] + h * (0.18 + 0.135 * k)
        rw, rd = w * f, d * (0.45 + 0.4 * f)
        gap = 4.0
        for zf in (-1, 1):
            if zf < 0:
                out.append(cube(c, [ctr[0], y, ctr[2] + zf * rd / 2], [rw, t, t], bone_p))
            else:
                half = (rw - gap) / 2
                for xf in (-1, 1):
                    out.append(cube(c, [ctr[0] + xf * (gap / 2 + half / 2), y, ctr[2] + rd / 2], [half, t, t], bone_p))
        for xf in (-1, 1):
            out.append(cube(c, [ctr[0] + xf * rw / 2, y, ctr[2]], [t, t, rd], bone_p))
    out.append(cube(c, [ctr[0], o[1] + h * 0.62, ctr[2] + d * 0.42], [2.4, h * 0.45, 1.6], knob_p))
    return out


def pelvis(c, bone_p, knob_p):
    o, s = c['origin'], c['size']
    ctr = [o[i] + s[i] / 2 for i in range(3)]
    w, h, d = s
    out = []
    y = o[1] + h * 0.55
    for zf in (-1, 1):
        out.append(cube(c, [ctr[0], y, ctr[2] + zf * d * 0.35], [w * 0.8, 2.6, 2.6], bone_p))
    for xf in (-1, 1):
        out.append(cube(c, [ctr[0] + xf * w * 0.4, y, ctr[2]], [2.6, 2.6, d * 0.7], bone_p))
        out.append(cube(c, [ctr[0] + xf * w * 0.32, o[1] + h * 0.25, ctr[2]], [4.2, 4.2, 4.2], knob_p))
    return out


def spine(c, bone_p, knob_p):
    o, s = c['origin'], c['size']
    L = max(range(3), key=lambda i: s[i])
    out = []
    n = int(s[L] // 4.5)
    for k in range(n):
        ctr = [o[i] + s[i] / 2 for i in range(3)]
        ctr[L] = o[L] + 2.2 + k * (s[L] - 4.4) / max(1, n - 1)
        size = [3.2, 3.2, 3.2]
        size[L] = 2.8
        out.append(cube(c, ctr, size, knob_p if k % 2 else bone_p))
    return out


def main():
    geo_all = json.loads(jar('assets/block_factorys_bosses/geo/entity/knight_boss.geo.json'))
    geo = geo_all['minecraft:geometry'][0]
    base = Image.open(io.BytesIO(jar('assets/block_factorys_bosses/textures/entity/knight_boss_phase2.png'))).convert('RGBA')
    glow = Image.open(io.BytesIO(jar('assets/block_factorys_bosses/textures/entity/knight_boss_phase2_emissive.png'))).convert('RGBA')
    px, py = free_spot(base, 16, 8)
    bone_p, knob_p = (px, py), (px + 8, py)
    # the patches: old bone, pale, a darker edge; the knob a little whiter
    rnd = random.Random(7)
    d = ImageDraw.Draw(base)
    for x in range(16):
        for y in range(8):
            edge = x in (0, 7, 8, 15) or y in (0, 7)
            n = rnd.randint(-8, 8)
            if x < 8:
                col = (196 + n, 206 + n, 214 + n) if not edge else (150 + n, 162 + n, 176 + n)
            else:
                col = (222 + n, 230 + n, 236 + n) if not edge else (170 + n, 182 + n, 194 + n)
            d.point((px + x, py + y), fill=col + (255,))
    gd = ImageDraw.Draw(glow)
    gd.rectangle([px, py, px + 15, py + 7], fill=(90, 190, 255, 110))

    for b in geo['bones']:
        name = b['name']
        cubes = b.get('cubes')
        if not cubes or name in KEEP:
            continue
        if name in DROP:
            b['cubes'] = []
            continue
        out = []
        for c in cubes:
            s = c['size']
            if c.get('inflate', 0) >= 0.25 or min(s) <= 0.01:
                continue                                       # outer plates and flat trim: armour, gone
            if name in RIBS:
                if max(s) >= 25:
                    out += ribcage(c, bone_p, knob_p)
            elif name in BODY:
                out += spine(c, bone_p, knob_p) if min(s) <= 4 else pelvis(c, bone_p, knob_p)
            elif min(s) >= 14:
                continue                                       # a pauldron, a cuff: nothing under it but the bone already there
            elif sorted(s)[0] <= 6 and sorted(s)[1] >= 20:
                continue                                       # a flat plate
            else:
                out += limb(c, bone_p, knob_p)
        b['cubes'] = out
    geo['description']['identifier'] = 'geometry.helvar_echo'
    os.makedirs(os.path.join(ASSETS, 'geo/entity'), exist_ok=True)
    os.makedirs(os.path.join(ASSETS, 'textures/entity'), exist_ok=True)
    json.dump(geo_all, open(os.path.join(ASSETS, 'geo/entity/helvar_echo.geo.json'), 'w'))
    base.save(os.path.join(ASSETS, 'textures/entity/helvar_echo.png'))
    glow.save(os.path.join(ASSETS, 'textures/entity/helvar_echo_emissive.png'))
    print('wrote geo/entity/helvar_echo.geo.json, textures/entity/helvar_echo(_emissive).png; bone patches at', px, py)


if __name__ == '__main__':
    main()
