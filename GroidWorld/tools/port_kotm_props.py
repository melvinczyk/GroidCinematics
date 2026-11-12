#!/usr/bin/env python3
"""The KOTM beasts' own attack art (KotmPropEntity): models, animations and textures taken from the pack's mods (and our own soulslike effects),
tinted to each beast, every model's bones wrapped under one root bone "prop" so a shared envelope (rise, grow, expand, fall, spin) can sit on top of
the source's own animation. One animation per prop, "play", the length the Java move gives the prop's life.
    python3 tools/port_kotm_props.py "<pack mods dir>"
Files: geo/kotm_fx/<kind>.geo.json, animations/kotm_fx/<kind>.animation.json, textures/kotm/fx/<kind>.png (or <kind>_<n>.png frames).
Check them in Blockbench: python3 tools/bb_kotm.py strip out.png fx:<kind> play 8 (tools/bb_kotm.py reads geo/kotm_fx for an fx: name).
"""
import colorsys
import io
import json
import math
import os
import sys
import zipfile

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics')
BFB = 'block_factorys_bosses-2.1.2-forge-1.20.1.jar'
CRIT = 'More Critters 1.4.3.jar'
AZA = 'cultofazazelforge-1.1.4.12.jar'
ROAR = 'roaring-beta-0.3.jar'
FD = 'fdbosses-3.2-1.20.1.jar'
OURS = None   # our own resources

# kind: (source jar or OURS, geo path, texture path or frame dir, source animation (path, name) or None, tint, envelope, length s, frames step)
# tint: None, or (hue 0..1, saturation scale, value scale): every pixel's hue set to it, kept dark/light structure
# envelope: list of (kind, args) applied to the "prop" bone
PROPS = {
    # Grumpzilla, the Warden: sculk tentacles that whip up round the target, the shriek wave of its sonic boom
    'grump/sculk_tentacle': (BFB, 'assets/block_factorys_bosses/geo/entity/ghost_tentacle.geo.json', 'assets/block_factorys_bosses/textures/entity/ghost_tentacle.png',
                             None, (0.5, 1.4, 0.8), [('rise', 0.25), ('whip', ['tentacle1', 'tentacle7', 'tentacle8', 'tentacle9', 'tentacle10']), ('sink', 0.35)], 2.0),
    # our own: a band of sound, 16 panels round a ring facing out, fdbosses' sonic texture; it flies out of the mouth and widens
    'grump/sonic_ring': ('RING', 16, (FD, 'assets/fdbosses/textures/particle/sonic.png', 32), None, (0.5, 1.3, 1.3), [('expand', 0.5, 3.5), ('roll', 180)], 0.8),
    # Vissiyah: Melkor's fire pillars and fire wave, a fireball
    'viss/fire_pillar': (OURS, 'geo/soulslike/effect/melkor_fire_pillar.geo.json', 'textures/soulslike/entity/melkor_fire_pillar/',
                         ('animations/soulslike/effect/melkor_fire_pillar.animation.json', 'start'), None, [('sink', 0.3)], 2.0),
    'viss/fire_wave': (OURS, 'geo/soulslike/effect/melkor_fire_wave.geo.json', 'textures/soulslike/entity/melkor_fire_wave/',
                       ('animations/soulslike/effect/melkor_fire_wave.animation.json', 'animation'), None, [], 1.05),
    'viss/fireball': (BFB, 'assets/block_factorys_bosses/geo/entity/flaming_skeleton_guard_fireball.geo.json', 'assets/block_factorys_bosses/textures/entity/flaming_skeleton_guard_fireball.png',
                      None, None, [('spin', 720)], 2.0),
    # Grugantuar: its rail missiles, a laser
    'grug/missile': (OURS, 'geo/mechmonstrosity/missile.geo.json', 'textures/mechmonstrosity/entities/missile.png',
                     ('animations/mechmonstrosity/missile.animation.json', None), (0.33, 1.0, 1.0), [], 3.0),
    'jet/lightning_strike': (OURS, 'geo/soulslike/effect/lightning_strike.geo.json', 'textures/soulslike/entity/lightning/strike/',
                             ('animations/soulslike/effect/lightning_strike.animation.json', 'idle'), (0.08, 0.9, 1.1), [], 1.0),
    'jet/lightning_shockwave': (OURS, 'geo/soulslike/effect/lightning_shockwave.geo.json', 'textures/soulslike/entity/lightning/impact/',
                                ('animations/soulslike/effect/lightning_shockwave.animation.json', 'big_aoe'), (0.08, 0.9, 1.1), [], 1.0),
    # Kinghog: blackstone columns of his throne, the fire wave of his fists, gold cannonballs
    'king/column': (AZA, 'assets/netherman/geo/blackstone_column.geo.json', 'assets/netherman/textures/block/blackstone_column.png',
                    None, None, [('stretch', 3.0), ('rise', 0.2), ('sink', 0.4)], 4.0),
    'king/fire_wave': (OURS, 'geo/soulslike/effect/fire_wave.geo.json', 'textures/soulslike/entity/fire_wave/',
                       ('animations/soulslike/effect/fire_wave.animation.json', 'idle'), (0.07, 1.3, 1.2), [], 1.0),
    'angl/sand_column': (BFB, 'assets/block_factorys_bosses/geo/entity/sand_column.geo.json', 'assets/block_factorys_bosses/textures/entity/sand_column.png',
                         None, None, [('rise', 0.2), ('sink', 0.4)], 2.0),
    'angl/quills': (AZA, 'assets/netherman/geo/azazel_spikes.geo.json', 'assets/netherman/textures/entity/azazel_spikes.png',
                    ('assets/netherman/animations/azazel_spikes.animation.json', 'spawn'), (0.09, 0.6, 1.3), [('sink', 0.3)], 2.0),
    # Titanosalmon: the Kraken's tentacle, slamming
    'salmon/tentacle': (BFB, 'assets/block_factorys_bosses/geo/entity/kraken_tentacle.geo.json', 'assets/block_factorys_bosses/textures/entity/kraken.png',
                        ('assets/block_factorys_bosses/anim_bosses_rise/entity/kraken_tentacle.animation.json', 'strong_slam'), None, [('rise', 0.3), ('sink', 0.4)], 3.0),
    # Anguirus: amethyst clusters
    'angu/crystal': (BFB, 'assets/block_factorys_bosses/geo/entity/ice_spike_cluster.geo.json', 'assets/block_factorys_bosses/textures/entity/ice_spike_cluster.png',
                     None, (0.78, 1.3, 1.0), [('rise', 0.15), ('sink', 0.4)], 2.5),
    # Lucimus: the Alpha's laser turned to gold light
    'nost/vine': (BFB, 'assets/block_factorys_bosses/geo/entity/ghost_tentacle.geo.json', 'assets/block_factorys_bosses/textures/entity/ghost_tentacle.png',
                  None, (0.92, 0.9, 1.2), [('rise', 0.3), ('whip', ['tentacle1', 'tentacle7', 'tentacle8', 'tentacle9', 'tentacle10']), ('sink', 0.35)], 2.5),
    # Nectra: honey crystal spikes
    'nectra/honey_spike': (BFB, 'assets/block_factorys_bosses/geo/entity/ice_spike_cluster.geo.json', 'assets/block_factorys_bosses/textures/entity/ice_spike_cluster.png',
                           None, (0.11, 1.6, 1.1), [('rise', 0.15), ('sink', 0.4)], 2.5),
    # flat art: ground sigils, standing gates, a sun (PLANE: flat on the ground or standing; 2 blocks across at scale 1)
    'viss/sigil': (('PLANE', True), None, ('L_Enders_Cataclysm-3.31.jar', 'assets/cataclysm/textures/entity/flame_strike_sigil.png', None), None, None, [('grow', 0.3), ('spin', 90), ('fade', 0.3)], 2.0),
    'king/soul_sigil': (('PLANE', True), None, ('L_Enders_Cataclysm-3.31.jar', 'assets/cataclysm/textures/entity/soul_flame_strike_sigil.png', None), None, (0.06, 1.4, 1.1), [('grow', 0.3), ('spin', -60), ('fade', 0.4)], 3.0),
    'dragan/portal': (('PLANE', False), None, ('legendarymonsters-2.2.4 MC 1.20.1.jar', 'assets/legendary_monsters/textures/entity/annihilation_portal/type_a/annihilation_portal_0.png', None), None, (0.9, 1.2, 1.1), [('grow', 0.25), ('roll', 360), ('fade', 0.25)], 1.5),
    'luci/sun': (('PLANE', False), None, ('alexsmobs-1.22.9.jar', 'assets/alexsmobs/textures/entity/sunbird_shine.png', None), None, None, [('grow', 0.5), ('roll', 120)], 3.0),
    'nost/petal_sigil': (('PLANE', True), None, ('legendarymonsters-2.2.4 MC 1.20.1.jar', 'assets/legendary_monsters/textures/particle/soul_sigil.png', None), None, (0.92, 0.8, 1.3), [('grow', 0.3), ('spin', 120), ('fade', 0.3)], 2.0),
    # funnels (FUNNEL: stacked rings widening upward, panels facing out): a sandstorm, a whirlpool, a turbine's wind
    'angl/sandstorm': (('FUNNEL', 12, 6), None, ('L_Enders_Cataclysm-3.31.jar', 'assets/cataclysm/textures/entity/ancient_remnant/sandstorm.png', None), None, None, [('grow', 0.4), ('spin', 1440), ('fade', 0.4)], 4.0),
    'salmon/whirlpool': (('FUNNEL', 14, 3), None, ('L_Enders_Cataclysm-3.31.jar', 'assets/cataclysm/textures/entity/sea/wave.png', None), None, None, [('grow', 0.4), ('spin', -1080), ('fade', 0.4)], 3.0),
    'jet/turbine': (('FUNNEL', 12, 5), None, ('legendarymonsters-2.2.4 MC 1.20.1.jar', 'assets/legendary_monsters/textures/entity/cloud_golem/tornado.png', None), None, (0.07, 0.6, 1.0), [('grow', 0.3), ('spin', 1800), ('fade', 0.3)], 3.0),
}


def read(src, path, mods):
    if src is OURS:
        with open(os.path.join(RES, path), 'rb') as f:
            return f.read()
    with zipfile.ZipFile(os.path.join(mods, src)) as z:
        return z.read(path)


def tint(im, t):
    if t is None:
        return im
    h, ss, vs = t
    im = im.convert('RGBA')
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            _, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            s = min(1, max(s, 0.35) * ss)
            v = min(1, v * vs)
            r2, g2, b2 = colorsys.hsv_to_rgb(h, s, v)
            px[x, y] = (int(r2 * 255), int(g2 * 255), int(b2 * 255), a)
    return im


def wrap(geo):
    """Every top-level bone under a new root 'prop' at the origin."""
    g = geo['minecraft:geometry'][0]
    for b in g['bones']:
        if 'parent' not in b:
            b['parent'] = 'prop'
    g['bones'].insert(0, {'name': 'prop', 'pivot': [0, 0, 0]})
    d = g['description']
    d['visible_bounds_width'] = max(d.get('visible_bounds_width', 4), 64)
    d['visible_bounds_height'] = max(d.get('visible_bounds_height', 4), 64)
    return geo


def keys(fn, L, n=None):
    n = n or max(2, int(L * 20))
    return {f'{L * i / n:.3f}': [round(v, 4) for v in fn(L * i / n)] for i in range(n + 1)}


def envelope(bones, env, L):
    p = bones.setdefault('prop', {})
    stretch = [1.0]
    grow, fade = [0.0], [0.0]
    parts = []
    for e in env:
        k = e[0]
        if k == 'rise':
            d = e[1]
            parts.append(lambda t, d=d: min(1.0, t / d) ** 0.6 if t < d else (1.0 + 0.08 * math.sin(math.pi * min(1, (t - d) / 0.15)) if t < d + 0.15 else 1.0))
        elif k == 'sink':
            d = e[1]
            parts.append(lambda t, d=d: 1.0 if t < L - d else max(0.0, (L - t) / d))
        elif k == 'expand':
            a, b = e[1], e[2]
            p['scale'] = keys(lambda t: [a + (b - a) * (t / L) ** 0.7] * 3, L)
        elif k == 'grow':
            d = e[1]
            grow[0] = d
        elif k == 'fade':
            fade[0] = e[1]
        elif k == 'roll':
            deg = e[1]
            p['rotation'] = keys(lambda t: [0, 0, deg * t / L], L)
        elif k == 'stretch':
            stretch[0] = e[1]
        elif k == 'spin':
            deg = e[1]
            p['rotation'] = keys(lambda t: [0, deg * t / L, 0], L)
        elif k == 'whip':
            for i, bn in enumerate(e[1]):
                bones.setdefault(bn, {})['rotation'] = keys(lambda t, i=i: [12 * math.sin(2 * math.pi * (t * 1.3 - i * 0.12)) * min(1, t / 0.4), 0,
                                                                              8 * math.sin(2 * math.pi * (t * 0.9 - i * 0.1))], L)
    if grow[0] or fade[0]:
        # uniform: swells in over grow (a touch past full), shrinks away over fade
        def u(t):
            g = 1.0 if not grow[0] else (min(1.0, t / grow[0]) ** 0.5 * (1 + 0.1 * math.sin(math.pi * min(1, t / grow[0]))))
            f = 1.0 if not fade[0] or t < L - fade[0] else max(0.0, (L - t) / fade[0])
            return g * f + 1e-3
        p['scale'] = keys(lambda t: [u(t)] * 3, L)
    if parts:
        # rise and sink scale the prop on its height (y), the others keep their scale
        p['scale'] = keys(lambda t: [1.0, stretch[0] * math.prod(f(t) for f in parts) + 1e-3, 1.0], L)


def _geo(tw, th, bones):
    return {'format_version': '1.12.0', 'minecraft:geometry': [{'description': {'identifier': 'geometry.kotm_prop', 'texture_width': tw, 'texture_height': th,
            'visible_bounds_width': 64, 'visible_bounds_height': 64, 'visible_bounds_offset': [0, 0, 0]}, 'bones': bones}]}


def plane(flat, tw, th):
    """One 32 px square (2 blocks), flat on the ground (flat) or standing (facing z), the whole texture on both sides."""
    uv = {'uv': [0, 0], 'uv_size': [tw, th]}
    if flat:
        cube = {'origin': [-16, 0.05, -16], 'size': [32, 0, 32], 'uv': {'up': uv, 'down': uv}}
    else:
        cube = {'origin': [-16, 0, 0], 'size': [32, 32, 0], 'uv': {'north': uv, 'south': uv}}
    return _geo(tw, th, [{'name': 'prop', 'pivot': [0, 0, 0]}, {'name': 'face', 'parent': 'prop', 'pivot': [0, 0, 0], 'cubes': [cube]}])


def funnel(n, layers, tw, th):
    """Stacked rings of n panels, each layer wider and higher: a tornado or whirlpool 2 blocks wide at its foot."""
    bones = [{'name': 'prop', 'pivot': [0, 0, 0]}]
    uv = {'uv': [0, 0], 'uv_size': [tw, th]}
    for l in range(layers):
        r = 8 + l * 5
        w = 2 * r * math.tan(math.pi / n) + 0.5
        for i in range(n):
            bones.append({'name': f'l{l}p{i}', 'parent': 'prop', 'pivot': [0, 0, 0], 'rotation': [0, 360 * i / n + l * 11, 0],
                          'cubes': [{'origin': [-w / 2, l * 12, r], 'size': [w, 14, 0], 'uv': {'north': uv, 'south': uv}}]})
    return _geo(tw, th, bones)


def ring(n):
    """A ring of n flat panels standing round the y axis at radius 8 px, each facing out (z faces), UV the whole 32 px texture."""
    bones = [{'name': 'prop', 'pivot': [0, 0, 0]}]
    w = 2 * 8 * math.tan(math.pi / n) + 0.4
    for i in range(n):
        bones.append({'name': f'p{i}', 'parent': 'prop', 'pivot': [0, 0, 0], 'rotation': [0, 360 * i / n, 0],
                      'cubes': [{'origin': [-w / 2, -4, 8], 'size': [w, 8, 0], 'uv': {'north': {'uv': [0, 0], 'uv_size': [32, 32]}, 'south': {'uv': [0, 0], 'uv_size': [32, 32]}}}]})
    return {'format_version': '1.12.0', 'minecraft:geometry': [{'description': {'identifier': 'geometry.kotm_ring', 'texture_width': 32, 'texture_height': 32,
            'visible_bounds_width': 64, 'visible_bounds_height': 64, 'visible_bounds_offset': [0, 0, 0]}, 'bones': bones}]}


def main():
    mods = sys.argv[1]
    for kind, (src, geo_p, tex, anim, tnt, env, L) in PROPS.items():
        tsize = None
        if isinstance(tex, tuple):
            tim = Image.open(io.BytesIO(read(tex[0], tex[1], mods))).convert('RGBA')
            if tex[2]:
                tim = tim.resize((tex[2], tex[2]), Image.NEAREST)
            tsize = tim.size
        if src == 'RING':
            geo = ring(geo_p)
        elif isinstance(src, tuple) and src[0] == 'PLANE':
            geo = plane(src[1], *tsize)
        elif isinstance(src, tuple) and src[0] == 'FUNNEL':
            geo = funnel(src[1], src[2], *tsize)
        else:
            geo = wrap(json.loads(read(src, geo_p, mods)))
        out_geo = os.path.join(RES, 'geo', 'kotm_fx', kind + '.geo.json')
        os.makedirs(os.path.dirname(out_geo), exist_ok=True)
        json.dump(geo, open(out_geo, 'w'), indent=1)
        # texture: one image, or a frame folder (frames <kind>_<n>.png and the count in the animation file's "groid_frames")
        tdir = os.path.join(RES, 'textures', 'kotm', 'fx')
        os.makedirs(os.path.dirname(os.path.join(tdir, kind)), exist_ok=True)
        frames = 1
        if isinstance(tex, tuple):
            tint(tim, tnt).save(os.path.join(tdir, kind + '.png'))
        elif tex.endswith('/'):
            names = sorted(n for n in os.listdir(os.path.join(RES, tex)) if n.endswith('.png'))
            names.sort(key=lambda n: int(os.path.splitext(n)[0]))
            frames = len(names)
            for i, n in enumerate(names):
                tint(Image.open(os.path.join(RES, tex, n)), tnt).save(os.path.join(tdir, f'{kind}_{i}.png'))
            tint(Image.open(os.path.join(RES, tex, names[0])), tnt).save(os.path.join(tdir, kind + '.png'))
        else:
            tint(Image.open(io.BytesIO(read(src, tex, mods))), tnt).save(os.path.join(tdir, kind + '.png'))
        # animation: the source's (first if unnamed), renamed "play", its length the prop's; the envelope on top
        bones = {}
        if anim:
            a = json.loads(read(src, anim[0], mods))['animations']
            name = anim[1] or next(iter(a))
            bones = a[name].get('bones', {})
        envelope(bones, env, L)
        out = {'format_version': '1.8.0', 'animations': {'play': {'animation_length': L, 'bones': bones}}, 'groid_frames': frames}
        out_a = os.path.join(RES, 'animations', 'kotm_fx', kind + '.animation.json')
        os.makedirs(os.path.dirname(out_a), exist_ok=True)
        json.dump(out, open(out_a, 'w'), indent=1)
        print(kind, 'frames', frames)


if __name__ == '__main__':
    main()
