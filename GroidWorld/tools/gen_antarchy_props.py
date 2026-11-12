#!/usr/bin/env python3
"""The modelled pieces of the Antarchy bosses' brain moves (docs/ANTARCHY_BEASTS.md), made from Antarchy's own art.

  python tools/gen_antarchy_props.py <antarchy jar or its unzipped folder>      (from GroidWorld/)

Writes geo/antarchy/prop/<name>.geo.json, animations/antarchy/prop/<name>.animation.json and textures/antarchy/prop/<name>.png for
brain/AntPropEntity: whole Antarchy models the port did not use (the tentacle, the Kraken's Grasp, the Royal Guardian Sword, the battle axe, the
Skulking Fright ...), pieces cut out of the bosses' own models (the Kraken's arm, the Emperor's tail and claws), each moved so its handle is at the
origin, and three built here from boxes (the ink cloud, the temporal bubble, the egg). Their animations are written here as keyframes
(ANIMS below); the ones Antarchy ships are copied. Also adds the Emperor Scorpion's burrow animations to its own file.
"""
import copy
import json
import os
import random
import shutil
import sys
import tempfile
import zipfile

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics')
SRC = None


def src(*p):
    return os.path.join(SRC, 'assets', 'antarchy', *p)


def out(kind, name, ext):
    d = os.path.join(RES, kind, 'antarchy', 'prop')
    os.makedirs(d, exist_ok=True)
    return os.path.join(d, name + ext)


def geo(name):
    with open(src('geo', name + '.geo.json'), encoding='utf8') as f:
        return json.load(f)['minecraft:geometry'][0]


def write_geo(name, g, bones):
    d = dict(g['description'])
    d['identifier'] = 'geometry.antarchy_prop_' + name
    d['visible_bounds_width'] = 64
    d['visible_bounds_height'] = 64
    d['visible_bounds_offset'] = [0, 0, 0]
    with open(out('geo', name, '.geo.json'), 'w', encoding='utf8') as f:
        json.dump({'format_version': '1.12.0', 'minecraft:geometry': [{'description': d, 'bones': bones}]}, f, separators=(',', ':'))


def shifted(bones, dx, dy, dz):
    """The bones moved by (dx, dy, dz): pivots, cubes and their own pivots."""
    res = copy.deepcopy(bones)
    for b in res:
        p = b.get('pivot', [0, 0, 0])
        b['pivot'] = [p[0] + dx, p[1] + dy, p[2] + dz]
        for c in b.get('cubes', []):
            o = c['origin']
            c['origin'] = [o[0] + dx, o[1] + dy, o[2] + dz]
            if 'pivot' in c:
                q = c['pivot']
                c['pivot'] = [q[0] + dx, q[1] + dy, q[2] + dz]
        for k, l in list(b.get('locators', {}).items()):
            if isinstance(l, list):
                b['locators'][k] = [l[0] + dx, l[1] + dy, l[2] + dz]
    return res


def model(name, source, roots=None, drop=(), origin=None, tex=None, texname=None, anims=(), anim_src=None):
    """A prop from an Antarchy model: the bones under ``roots`` (all of it if None) without those under ``drop``, moved so ``origin`` (the first
    root's pivot if None) is at 0,0,0. ``anims``: animations of the source's own file to copy."""
    g = geo(source)
    bones = g['bones']
    kids = {}
    for b in bones:
        kids.setdefault(b.get('parent'), []).append(b['name'])

    def under(n, acc):
        acc.add(n)
        for k in kids.get(n, []):
            under(k, acc)
        return acc

    keep = set(b['name'] for b in bones)
    if roots:
        keep = set()
        for r in roots:
            under(r, keep)
    for d in drop:
        keep -= under(d, set())
    sel = [copy.deepcopy(b) for b in bones if b['name'] in keep]
    for b in sel:
        if b.get('parent') not in keep:
            b.pop('parent', None)
    if origin is None:
        origin = sel[0].get('pivot', [0, 0, 0])
    sel = shifted(sel, -origin[0], -origin[1], -origin[2])
    write_geo(name, g, sel)
    if tex:
        texture(tex, texname or name)
    if anims:
        with open(src('animations', (anim_src or source) + '.animation.json'), encoding='utf8') as f:
            a = json.load(f)['animations']
        COPIED.setdefault(name, {}).update({k: a[k] for k in anims})


def texture(path, name):
    shutil.copyfile(src('textures', *path.split('/')), out('textures', name, '.png'))
    meta = src('textures', *(path + '.mcmeta').split('/'))
    if os.path.exists(meta):
        shutil.copyfile(meta, out('textures', name, '.png.mcmeta'))


COPIED = {}


def box(x, y, z, w, h, d, u, v):
    """A box centred on x, z with its foot at y, box-UV mapped at u, v."""
    return {'origin': [x - w / 2, y, z - d / 2], 'size': [w, h, d], 'uv': [u, v]}


def built():
    """The three made here from boxes."""
    rnd = random.Random(7)
    # ink cloud: a clump of dark lobes, each its own bone so they billow apart; its texture is ink: near black with violet and the Kraken's teal
    im = Image.new('RGBA', (64, 64))
    for x in range(64):
        for y in range(64):
            n = rnd.random()
            c = (18, 12, 30) if n < 0.55 else (34, 20, 54) if n < 0.85 else (20, 60, 70) if n < 0.97 else (90, 200, 210)
            im.putpixel((x, y), c + (235,))
    im.save(out('textures', 'ink_cloud', '.png'))
    bones = [{'name': 'cloud', 'pivot': [0, 0, 0]}]
    lobes = [(0, 0, 0, 14), (9, 3, 2, 9), (-8, 2, -3, 10), (2, 8, -6, 8), (-3, -6, 7, 9), (6, -5, -7, 7), (-9, 6, 6, 7), (3, 10, 6, 6), (-5, -9, -5, 6)]
    for i, (x, y, z, s) in enumerate(lobes):
        bones.append({'name': 'lobe%d' % i, 'parent': 'cloud', 'pivot': [x, y, z], 'cubes': [box(x, y - s / 2, z, s, s, s, 0, 0)]})
    write_geo('ink_cloud', {'description': {'texture_width': 64, 'texture_height': 64}}, bones)
    # temporal bubble: Antarchy's three bubble textures (shell, frame, core) side by side, on three nested boxes that turn against each other
    atlas = Image.new('RGBA', (192, 32))
    for i, part in enumerate(('shell', 'frame', 'core')):
        t = Image.open(src('textures', 'entity', 'temporal_bubble', part + '.png')).convert('RGBA')
        for fx in range(4):
            for fy in range(2):
                atlas.paste(t, (i * 64 + fx * 16, fy * 16))
    atlas.save(out('textures', 'temporal_bubble', '.png'))
    bones = [{'name': 'bubble', 'pivot': [0, 0, 0]}]
    for i, (part, s) in enumerate((('shell', 16), ('frame', 16), ('core', 16))):
        k = (1.0, 0.72, 0.3)[i]
        bones.append({'name': part, 'parent': 'bubble', 'pivot': [0, 0, 0], 'cubes': [dict(box(0, -8, 0, 16, 16, 16, i * 64, 0), inflate=(k - 1) * 8)]})
    write_geo('temporal_bubble', {'description': {'texture_width': 192, 'texture_height': 32}}, bones)
    # the Emperor's egg: a leathery clutch, in the colours of his own shell (sampled from his texture)
    emp = Image.open(src('textures', 'entity', 'emperor_scorpion', 'emperor_scorpion.png')).convert('RGBA')
    cols = [emp.getpixel((x, y)) for x in range(0, emp.width, 3) for y in range(0, emp.height, 3)]
    cols = sorted((c for c in cols if c[3] > 200), key=lambda c: c[0] + c[1] + c[2])
    dark, mid, light = cols[len(cols) // 8], cols[len(cols) // 2], cols[len(cols) * 7 // 8]
    im = Image.new('RGBA', (64, 32))
    for x in range(64):
        for y in range(32):
            n = rnd.random()
            c = mid if n < 0.6 else dark if n < 0.85 else light
            if (x // 2 + y) % 7 == 0:
                c = dark
            im.putpixel((x, y), c[:3] + (255,))
    im.save(out('textures', 'egg', '.png'))
    bones = [{'name': 'egg', 'pivot': [0, 0, 0], 'cubes': [box(0, 0, 0, 8, 3, 8, 0, 0), box(0, 3, 0, 10, 7, 10, 0, 11), box(0, 10, 0, 7, 3, 7, 32, 0), box(0, 13, 0, 4, 2, 4, 32, 12)]}]
    write_geo('egg', {'description': {'texture_width': 64, 'texture_height': 32}}, bones)


def key(**times):
    """{'0': v, '0.5': v}: times as t0, t0_5 keyword names."""
    return {k[1:].replace('_', '.'): v for k, v in times.items()}


def ease(v, easing):
    return {'vector': v, 'easing': easing}


def anims():
    """Ours, by prop: bone -> position / rotation / scale keyframes (Blockbench's units and signs)."""
    A = {}

    def anim(prop, name, length, loop, bones):
        d = {'animation_length': length, 'bones': bones}
        if loop:
            d['loop'] = True
        A.setdefault(prop, {})[name] = d

    return A, anim


def main():
    global SRC
    arg = sys.argv[1]
    if os.path.isfile(arg):
        SRC = tempfile.mkdtemp()
        with zipfile.ZipFile(arg) as z:
            z.extractall(SRC, [n for n in z.namelist() if n.startswith(('assets/antarchy/geo/', 'assets/antarchy/animations/', 'assets/antarchy/textures/'))])
    else:
        SRC = arg
    # ---- the Kraken ----
    model('tentacle', 'tentacle', roots=['tentacle'], tex='entity/tentacle.png')
    model('kraken_arm', 'kraken', roots=['l_shoulder'], tex='entity/kraken.png')
    model('trident', 'krakens_grasp', origin=[0, 32, 0], tex='item/krakens_grasp/krakens_grasp.png')
    model('storm_eye', 'eye_of_the_storm', drop=['staff'], origin=[0, 26, 0], tex='item/eye_of_the_storm/eye_of_the_storm.png', anims=['spinning_idle'])
    model('water_bomb', 'water_bomb', origin=[0, 8, 0], tex='vfx/water_bomb.png', anims=['idle'])
    model('tempest', 'vortex', origin=[0, 26, 0], tex='entity/vortex.png', anims=['idle', 'walk', 'wind_gust', 'death'])
    # ---- the King ----
    model('crown', 'fallen_king_crown', origin=[0, 4.5, 0], tex='models/armor/fallen_king_crown.png')
    model('guardian_sword', 'royal_guardian_sword', origin=[0, 29.8, 0], tex='item/royal_guardian/royal_guardian_sword.png')
    model('battle_axe', 'battle_axe', origin=[0, -16, 0], tex='item/battle_axe/battle_axe.png')
    model('fire_ball', 'fire_ball', origin=[0, 0, 0], tex='entity/king/fire_ball.png', anims=['idle'])
    # ---- the Queen ----
    model('staff', 'royal_assailant_staff', origin=[0, -15, 0], tex='models/item/royal_assailant_staff.png', anims=['idle', 'use'])
    model('tear', 'dimensional_tear', origin=[0, 0, 0], tex='vfx/dimensional_tear.png', anims=['idle', 'idle2', 'opening', 'closing'])
    model('lucid_bolt', 'lucid_bolt', origin=[0, 0, 0], tex='vfx/lucid_bolt.png', anims=['idle'])
    model('lucid_impact', 'lucid_bolt_impact', origin=[0, 0, 0], tex='vfx/lucid_bolt_impact.png', anims=['animation'])
    model('black_hole', 'black_hole', origin=[0, 0, 0], tex='entity/queen/black_hole.png', anims=['animation'])
    # ---- the Nightmare ----
    model('fright', 'skulking_fright', origin=[0, 0, 0], tex='entity/skulking_fright.png', anims=['idle', 'walk', 'attackland', 'fly', 'attackair'])
    model('reverie', 'reverie', origin=[0, 0, 0], tex='entity/reverie/reverie_red.png', texname='reverie_red', anims=['idle', 'fly', 'damaged'])
    for c in ('blue', 'purple', 'yellow', 'white'):
        texture('entity/reverie/reverie_%s.png' % c, 'reverie_' + c)
    model('bed_bug', 'bed_bug', origin=[0, 0, 0], tex='entity/bed_bug.png', anims=['idle', 'walk', 'bite'])
    model('portal', 'nightmare_portal', origin=[0, 0, 0], tex='vfx/nightmare_portal.png', anims=['idle', 'open', 'close'])
    model('bite', 'nightmare_bite', origin=[0, 0, 0], tex='vfx/nightmare_bite.png', anims=['bite'])
    texture('entity/queen/dream_fire_ball.png', 'dream_fire')
    # ---- the Emperor Scorpion ----
    model('emperor_tail', 'emperor_scorpion', roots=['tail_base'], origin=[0, 14.5, 19], tex='entity/emperor_scorpion/emperor_scorpion.png')
    model('stinger', 'emperor_scorpion', roots=['tail2'], origin=[0, 30, 85], tex='entity/emperor_scorpion/emperor_scorpion.png')
    model('claw_r', 'emperor_scorpion', roots=['right_claw'], tex='entity/emperor_scorpion/emperor_scorpion.png')
    model('claw_l', 'emperor_scorpion', roots=['left_claw'], tex='entity/emperor_scorpion/emperor_scorpion.png')
    model('husk', 'emperor_scorpion', origin=[0, 0, 0], tex='entity/emperor_scorpion/emperor_scorpion_harden.png', anims=['harden_state', 'idle'])
    built()
    ours, _ = authored()
    names = set(COPIED) | set(ours)
    for n in names:
        a = dict(COPIED.get(n, {}))
        a.update(ours.get(n, {}))
        with open(out('animations', n, '.animation.json'), 'w', encoding='utf8') as f:
            json.dump({'format_version': '1.8.0', 'animations': a}, f, separators=(',', ':'))
    emperor()
    print('props:', len(os.listdir(os.path.join(RES, 'geo', 'antarchy', 'prop'))), 'models,', len(names), 'animation files')


def authored():
    A, anim = anims()
    back = 'easeOutBack'
    # the tentacle: upright, suckers to the front; a positive x turn bends it forward
    anim('tentacle', 'rise', 0.5, False, {
        'tentacle': {'position': key(t0=[0, -58, 0], t0_5=ease([0, 0, 0], back)), 'rotation': key(t0=[0, 0, 0], t0_5=[-8, 0, 0])},
        'tentacle2': {'rotation': key(t0=[45, 0, 0], t0_5=[-10, 0, 0])},
        'tentacle3': {'rotation': key(t0=[55, 0, 0], t0_5=[-12, 0, 0])},
        'tentacle4': {'rotation': key(t0=[70, 0, 0], t0_5=[-16, 0, 0])}})
    anim('tentacle', 'sway', 2.0, True, {
        'tentacle': {'rotation': key(t0=[-8, 0, -4], t1=[-2, 0, 5], t2=[-8, 0, -4])},
        'tentacle2': {'rotation': key(t0=[-10, 0, 5], t1=[-4, 0, -6], t2=[-10, 0, 5])},
        'tentacle3': {'rotation': key(t0=[-12, 0, -6], t1=[4, 0, 6], t2=[-12, 0, -6])},
        'tentacle4': {'rotation': key(t0=[-16, 0, 8], t1=[10, 0, -8], t2=[-16, 0, 8])}})
    anim('tentacle', 'slam', 0.9, False, {       # rears back, comes down flat at 0.55 s, bounces
        'tentacle': {'rotation': key(t0=[-8, 0, 0], t0_38=[-26, 0, 0], t0_55=ease([84, 0, 0], 'easeInCubic'), t0_65=[74, 0, 0], t0_75=[84, 0, 0])},
        'tentacle2': {'rotation': key(t0=[-10, 0, 0], t0_38=[-28, 0, 0], t0_55=[6, 0, 0], t0_65=[-4, 0, 0], t0_75=[4, 0, 0])},
        'tentacle3': {'rotation': key(t0=[-12, 0, 0], t0_38=[-24, 0, 0], t0_55=[2, 0, 0], t0_65=[-8, 0, 0], t0_75=[2, 0, 0])},
        'tentacle4': {'rotation': key(t0=[-16, 0, 0], t0_38=[-30, 0, 0], t0_55=[0, 0, 0], t0_65=[-14, 0, 0], t0_75=[0, 0, 0])}})
    anim('tentacle', 'sink', 0.5, False, {
        'tentacle': {'position': key(t0=[0, 0, 0], t0_5=ease([0, -62, 0], 'easeInBack'))},
        'tentacle2': {'rotation': key(t0=[0, 0, 0], t0_5=[40, 0, 0])},
        'tentacle4': {'rotation': key(t0=[0, 0, 0], t0_5=[60, 0, 0])}})
    # the Kraken's arm: hangs from its shoulder in the model, laid along the ground by the entity's pitch; a negative x turn curls it up off the ground
    segs = ['l_arm', 'l_arm2', 'l_arm3', 'l_arm4', 'l_hand', 'l_hand2', 'l_hand_tip']
    anim('kraken_arm', 'emerge', 0.6, False, dict(
        {'l_shoulder': {'scale': key(t0=[0.15, 0.15, 0.15], t0_6=ease([1, 1, 1], back))}},
        **{b: {'rotation': key(t0=[-38, 0, 0], t0_6=[-3 if i < 5 else -14, 0, 0])} for i, b in enumerate(segs)}))
    anim('kraken_arm', 'reach', 1.6, True, {b: {'rotation': key(t0=[-3 - i, 0, -2], t0_8=[-6 - 3 * i, 0, 2], t1_6=[-3 - i, 0, -2])} for i, b in enumerate(segs)})
    anim('kraken_arm', 'coil', 0.5, False, {b: {'rotation': key(t0=[-4, 0, 0], t0_5=ease([-22 - 5 * i, 0, 0], 'easeInOutCubic'))} for i, b in enumerate(segs)})
    anim('trident', 'quiver', 0.2, True, {'trident': {'rotation': key(t0=[0, 0, -2.5], t0_1=[0, 0, 2.5], t0_2=[0, 0, -2.5])}})
    anim('guardian_sword', 'quiver', 0.16, True, {'royal_guardian_sword': {'rotation': key(t0=[0, 0, -2], t0_08=[0, 0, 2], t0_16=[0, 0, -2])}})
    lobes = ['lobe%d' % i for i in range(9)]
    anim('ink_cloud', 'burst', 0.5, False, {'cloud': {'scale': key(t0=[0.05, 0.05, 0.05], t0_5=ease([1, 1, 1], back))}})
    anim('ink_cloud', 'billow', 3.0, True, dict(
        {'cloud': {'rotation': key(t0=[0, 0, 0], t3=[0, 360, 0])}},
        **{b: {'scale': key(t0=[1, 1, 1], **{'t%s' % str(round(0.8 + i * 0.2, 1)).replace('.', '_'): [1.3, 1.25, 1.3]}, t3=[1, 1, 1]),
               'rotation': key(t0=[0, 0, 0], t3=[90 if i % 2 else -90, 0, 90])} for i, b in enumerate(lobes)}))
    anim('temporal_bubble', 'grow', 0.6, False, {'bubble': {'scale': key(t0=[0.02, 0.02, 0.02], t0_6=ease([1, 1, 1], back))}})
    anim('temporal_bubble', 'spin', 6.0, True, {
        'shell': {'rotation': key(t0=[0, 0, 0], t6=[0, 360, 0])},
        'frame': {'rotation': key(t0=[0, 0, 0], t6=[360, -360, 0])},
        'core': {'rotation': key(t0=[0, 0, 0], t6=[-720, 720, 360]), 'scale': key(t0=[1, 1, 1], t1_5=[1.4, 1.4, 1.4], t3=[1, 1, 1], t4_5=[1.4, 1.4, 1.4], t6=[1, 1, 1])}})
    # the Emperor's tail out of the ground: the entity's pitch stands it on end, so its length is the model's z
    anim('emperor_tail', 'spear', 1.0, False, {
        'tail_base': {'position': key(t0=[0, 0, -112], t0_16=ease([0, 0, 0], back), t0_65=[0, 0, 0], t1=ease([0, 0, -112], 'easeInCubic'))},
        'tail': {'rotation': key(t0=[14, 0, 0], t0_16=[-6, 0, 0], t0_65=[2, 0, 0])},
        'tail2': {'rotation': key(t0=[30, 0, 0], t0_16=[-12, 0, 0], t0_3=[4, 0, 0], t0_65=[0, 0, 0], t1=[30, 0, 0])}})
    for side, bone, sgn in (('r', 'right_claw', 1), ('l', 'left_claw', -1)):
        anim('claw_' + side, 'open', 0.3, False, {bone + '_open': {'rotation': key(t0=[0, 0, 0], t0_3=[0, 34 * sgn, 0])}})
        anim('claw_' + side, 'clamp', 0.4, False, {bone + '_open': {'rotation': key(t0=[0, 34 * sgn, 0], t0_22=ease([0, -3 * sgn, 0], 'easeInCubic'), t0_3=[0, 3 * sgn, 0], t0_4=[0, 0, 0])}})
    anim('egg', 'pulse', 1.0, True, {'egg': {'scale': key(t0=[1, 1, 1], t0_5=[1.08, 0.94, 1.08], t1=[1, 1, 1])}})
    anim('egg', 'hatch', 0.5, False, {'egg': {'scale': key(t0=[1, 1, 1], t0_5=[1.35, 1.35, 1.35]), 'rotation': key(t0=[0, 0, -8], t0_12=[0, 0, 8], t0_25=[0, 0, -10], t0_38=[0, 0, 10], t0_5=[0, 0, 0])}})
    anim('husk', 'crack', 0.5, False, {'Emperor_scorpion': {'scale': key(t0=[1, 1, 1], t0_2=[1.06, 1.06, 1.06], t0_3=[0.97, 0.97, 0.97], t0_5=[1.12, 1.12, 1.12])}})
    return A, anim


def emperor():
    """The Emperor Scorpion's own file gets the burrow: down into the sand, cruising with only the stinger out, up again."""
    p = os.path.join(RES, 'animations', 'antarchy', 'emperor_scorpion.animation.json')
    with open(p, encoding='utf8') as f:
        j = json.load(f)
    a = j['animations']
    depth = -34
    a['burrow'] = {'animation_length': 0.6, 'bones': {
        'Emperor_scorpion': {'position': key(t0=[0, 0, 0], t0_2=[0, 6, 0], t0_6=ease([0, depth, 0], 'easeInCubic')), 'rotation': key(t0=[0, 0, 0], t0_2=[-10, 0, 0], t0_45=[14, 0, 0], t0_6=[0, 0, 0])}}}
    a['burrowed'] = {'animation_length': 0.6, 'loop': True, 'bones': {
        'Emperor_scorpion': {'position': key(t0=[0, depth, 0], t0_3=[0, depth + 2, 0], t0_6=[0, depth, 0])},
        'tail': {'rotation': key(t0=[0, -7, 0], t0_3=[0, 7, 0], t0_6=[0, -7, 0])},
        'tail2': {'rotation': key(t0=[-6, 6, 0], t0_3=[-6, -6, 0], t0_6=[-6, 6, 0])}}}
    a['emerge'] = {'animation_length': 0.5, 'bones': {
        'Emperor_scorpion': {'position': key(t0=[0, depth, 0], t0_2=ease([0, 12, 0], 'easeOutCubic'), t0_5=ease([0, 0, 0], 'easeInQuad')), 'rotation': key(t0=[0, 0, 0], t0_2=[-16, 0, 0], t0_5=[0, 0, 0])}}}
    with open(p, 'w', encoding='utf8') as f:
        json.dump(j, f, separators=(',', ':'))


if __name__ == '__main__':
    main()
