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


# the texture being made, and every patch of it a bone wears (lifted to bone afterwards)
TEX = None
WORN = []
# which two of a cube's axes run across and down each of its faces
AXES = {'north': (0, 1), 'south': (0, 1), 'east': (2, 1), 'west': (2, 1), 'up': (0, 2), 'down': (0, 2)}


def source_faces(c):
    """name -> (x, y, w, h): where each face of an armour cube sits on his texture."""
    uv = c.get('uv')
    w, h, d = (abs(v) for v in c['size'])
    if isinstance(uv, list):
        u, v = uv
        return {'up': (u + d, v, w, d), 'down': (u + d + w, v, w, d), 'east': (u, v + d, d, h), 'north': (u + d, v + d, w, h),
                'west': (u + d + w, v + d, d, h), 'south': (u + 2 * d + w, v + d, w, h)}
    out = {}
    for name, f in (uv or {}).items():
        (fu, fv), (fw, fh) = f['uv'], f.get('uv_size', [0, 0])
        if fw and fh and fu >= 0 and fv >= 0:
            out[name] = (min(fu, fu + fw), min(fv, fv + fh), abs(fw), abs(fh))
    return out


def solid(x, y, w, h):
    """How much of that patch of his texture is there (not see-through)."""
    if TEX is None:
        return 1.0
    box = (int(x), int(y), max(int(x) + 1, int(round(x + w))), max(int(y) + 1, int(round(y + h))))
    a = TEX.getchannel('A').crop(box)
    hist = a.histogram()
    return sum(hist[41:]) / max(1, sum(hist))


def cube(base, center, size, patch):
    """A cube of {@code size} centred on {@code center}, in the frame (rotation, pivot) of {@code base}, wearing the patch of the
    armour it was cut from: each face takes the part of the armour's face that lies over where the bone is, so his engraving and his
    veins run on along it. Where that part of his texture is see-through, the plain bone patch."""
    o, S = base['origin'], [abs(v) for v in base['size']]
    src = source_faces(base)
    uvs = faces(patch)
    for f, (au, av) in AXES.items():
        if f not in src:
            continue
        x, y, fw, fh = src[f]
        ru = min(1.0, size[au] / S[au]) if S[au] > 0 else 1.0
        rv = min(1.0, size[av] / S[av]) if S[av] > 0 else 1.0
        sw, sh = max(1.0, fw * ru), max(1.0, fh * rv)
        cu = (center[au] - o[au]) / S[au] if S[au] > 0 else 0.5
        cv = (center[av] - o[av]) / S[av] if S[av] > 0 else 0.5
        if av == 1:
            cv = 1 - cv                                        # the texture runs down where the cube runs up
        u0 = min(max(x, x + cu * fw - sw / 2), x + fw - sw)
        v0 = min(max(y, y + cv * fh - sh / 2), y + fh - sh)
        if solid(u0, v0, sw, sh) < 0.6:
            continue
        uvs[f] = {'uv': [round(u0, 3), round(v0, 3)], 'uv_size': [round(sw, 3), round(sh, 3)]}
        WORN.append((u0, v0, sw, sh))
    c = {'origin': [round(center[i] - size[i] / 2, 3) for i in range(3)], 'size': [round(s, 3) for s in size], 'uv': uvs}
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
    t = max(2.4, min(4.6, min(others) * 0.42))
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
    out = [cube(c, ctr, [4.0, h * 0.95, 4.0], bone_p)]
    t = 2.4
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
    global TEX
    TEX = base
    px, py = free_spot(base, 16, 8)
    bone_p, knob_p = (px, py), (px + 8, py)
    # the patches a bone wears where the armour it was cut from is see-through there: two pieces of his own engraved breastplate (the
    # most patterned, most solid 8 x 8 squares on it), lit like the rest, with their own glow
    chest = next(c for b in geo['bones'] if b['name'] == 'chest' for c in b['cubes'] if c.get('inflate', 0) < 0.25 and max(c['size']) >= 25)
    fx, fy, fw, fh = source_faces(chest)['north']
    best = []
    for yy in range(int(fy), int(fy + fh) - 8):
        for xx in range(int(fx), int(fx + fw) - 8):
            sq = base.crop((xx, yy, xx + 8, yy + 8))
            if sq.getchannel('A').getextrema()[0] < 200:
                continue
            var = sum(sq.convert('L').getextrema()) and (sq.convert('L').getextrema()[1] - sq.convert('L').getextrema()[0])
            best.append((var, xx, yy))
    best.sort(reverse=True)
    picks = [best[0]] + [b for b in best if abs(b[1] - best[0][1]) > 8 or abs(b[2] - best[0][2]) > 8][:1]
    for n, (_, xx, yy) in enumerate(picks):
        base.paste(base.crop((xx, yy, xx + 8, yy + 8)), (px + 8 * n, py))
        glow.paste(glow.crop((xx, yy, xx + 8, yy + 8)), (px + 8 * n, py))
    WORN.append((px, py, 16, 8))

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
    # what the bones wear: his own steel and engraving, lit a little; his own glow left on it
    keep_px = set()
    for b in geo['bones']:
        if b['name'] in KEEP:
            for c in b.get('cubes', []):
                for (x, y, w, h) in source_faces(c).values():
                    for xx in range(int(x), int(x + w)):
                        for yy in range(int(y), int(y + h)):
                            keep_px.add((xx, yy))
    W, H = base.size
    pix = base.load()
    done = set()
    for (x, y, w, h) in WORN:
        for xx in range(int(x), min(W, int(round(x + w)) + 1)):
            for yy in range(int(y), min(H, int(round(y + h)) + 1)):
                if (xx, yy) in done or (xx, yy) in keep_px:
                    continue
                done.add((xx, yy))
                r, g, bl, a = pix[xx, yy]
                if a == 0:
                    continue
                cyan = g > r + 40 and bl > r + 40                # his soul-light: kept as it is
                if cyan:
                    continue
                # his own steel and its engraving, kept, only lit enough to read through the soul's blue
                pix[xx, yy] = (min(255, int(r * 1.7 + 18)), min(255, int(g * 1.7 + 22)), min(255, int(bl * 1.7 + 30)), a)
    geo['description']['identifier'] = 'geometry.helvar_echo'
    os.makedirs(os.path.join(ASSETS, 'geo/entity'), exist_ok=True)
    os.makedirs(os.path.join(ASSETS, 'textures/entity'), exist_ok=True)
    json.dump(geo_all, open(os.path.join(ASSETS, 'geo/entity/helvar_echo.geo.json'), 'w'))
    base.save(os.path.join(ASSETS, 'textures/entity/helvar_echo.png'))
    glow.save(os.path.join(ASSETS, 'textures/entity/helvar_echo_emissive.png'))
    print('wrote geo/entity/helvar_echo.geo.json, textures/entity/helvar_echo(_emissive).png; bone patches at', px, py)


if __name__ == '__main__':
    main()
