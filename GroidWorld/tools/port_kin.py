"""Delve wave 3c (docs/delve/MOBS.md, "Ports"): pack and test-instance mobs ported whole into the Delve: the source mod's own model, painting and
animations, copied from its jar into assets/groidcinematics/{geo,animations,textures/entity}/delve/<id>, with clips of ours added where the source has
none for a move (keyed in Blockbench editor values, tools/kin_anims.py conventions). The code is ours (memory/delve/kin). Idempotent.

    python3 tools/port_kin.py [id ...]
"""
import glob
import io
import json
import os
import sys
import zipfile

from PIL import Image

from dwemer_anims import hold, pose, wave  # noqa: F401
from kin_anims import Z, _file

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'groidcinematics')
INST = os.path.expanduser('~/Documents/curseforge/minecraft/Instances/')
PACK, TEST = INST + 'Groid Pack OG/mods/', INST + 'test/mods/'

# id: (jar glob, geo file, animation file, [textures: main first, then extra frames], glowmask texture or None)
FF = 'fightsfrights*.jar'
EI = 'ember_and_icicle*.jar'
MC = 'More Critters*.jar'
PORTS = {
    'copper_reanimate': (FF, 'reanimated.geo.json', 'reanimated.animation.json', ['reanimated.png'], 'reanimated_eyes.png'),
    'banshaa': (FF, 'banshaa.geo.json', 'banshaa.animation.json', ['banshaa.png'], None),
    'shackled': (FF, 'shackled.geo.json', 'shackled.animation.json', ['shackled.png'], None),
    'frost_seer': (FF, 'seer.geo.json', 'seer.animation.json', ['seer_snow.png'], 'seer_eyes.png'),
    'ghastly_general': (FF, 'ghastly_general.geo.json', 'ghastly_general.animation.json', ['ghastly_general.png'], 'ghastlygeneraleyes.png'),
    'magma_watcher': (EI, 'magmawatcher.geo.json', 'magmawatcher.animation.json', ['magmawatchertexture.png'], 'magmawatchertextureemissive.png'),
    'snowflake_spider': (MC, 'snowflake_spider.geo.json', 'snowflake_spider.animation.json', ['snowflake_spider.png'], 'snowflake_spider_glow.png'),
    'shock_cube': (MC, 'shock_cube.geo.json', 'shock_cube.animation.json', ['shock_cube1.png', 'shock_cube2.png', 'shock_cube3.png', 'shock_cube4.png'], None),
}


def _sink(bone, length=1.4, tilt=(80, 0, 0), drop=-8):
    return {bone: {'position': pose((0, Z), (length * 0.4, [0, drop * 0.2, 0]), (length * 0.85, [0, drop, 0]), (length, [0, drop, 0])),
                   'rotation': pose((0, Z), (length * 0.85, list(tilt)), (length, list(tilt)))}}


def extra():
    """Clips of ours per port: (name, length, loop, bones) as kin_anims' clip()."""
    return {
        'copper_reanimate': [
            ('discharge', 1.2, False, {'Upperbody': {'rotation': pose((0, Z), (0.6, [-25, 0, 0]), (0.75, [30, 0, 0]), (1.2, Z))},
                                       'RArm': {'rotation': pose((0, Z), (0.6, [150, 0, -15]), (0.75, [20, 0, 0]), (1.2, Z))},
                                       'LArm': {'rotation': pose((0, Z), (0.6, [150, 0, 15]), (0.75, [20, 0, 0]), (1.2, Z))},
                                       'LWing': {'rotation': pose((0, Z), (0.6, [0, -40, 0]), (0.75, [0, 20, 0]), (1.2, Z))},
                                       'RWing': {'rotation': pose((0, Z), (0.6, [0, 40, 0]), (0.75, [0, -20, 0]), (1.2, Z))},
                                       'Whole': {'position': pose((0, Z), (0.6, [0, 1, 0]), (0.75, [0, -1.5, 0]), (1.2, Z))}}),
            ('drained', 3.0, True, {'Upperbody': {'rotation': wave([2, 0, 3], 3.0, 2, base=(28, 0, 0))}, 'Head': {'rotation': hold([20, 0, 0], 3.0)},
                                    'RArm': {'rotation': hold([-10, 0, 10], 3.0)}, 'LArm': {'rotation': hold([-10, 0, -10], 3.0)},
                                    'LWing': {'rotation': hold([0, 30, -20], 3.0)}, 'RWing': {'rotation': hold([0, -30, 20], 3.0)}}),
            ('death', 1.6, 'hold_on_last_frame', _sink('Whole', 1.6, (-85, 0, 0), -12)),
        ],
        'banshaa': [('death', 1.4, 'hold_on_last_frame', {'Whole': {'position': pose((0, Z), (0.5, [0, 3, 0]), (1.4, [0, -10, 0])),
                                                                    'rotation': pose((0, Z), (1.4, [40, 0, 25]))},
                                                          'Jaw': {'rotation': hold([-14, 0, 0], 1.4)}})],
        'shackled': [('yank', 1.0, False, {'RightArm': {'rotation': pose((0, Z), (0.45, [150, 0, -10]), (0.6, [40, 0, 0]), (1.0, Z))},
                                           'LeftArm': {'rotation': pose((0, Z), (0.45, [150, 0, 10]), (0.6, [40, 0, 0]), (1.0, Z))},
                                           'Body': {'rotation': pose((0, Z), (0.45, [-12, 0, 0]), (0.6, [18, 0, 0]), (1.0, Z))}}),
                     ('death', 1.6, 'hold_on_last_frame', {'Whole': {'position': pose((0, Z), (1.6, [0, -14, 0])), 'rotation': pose((0, Z), (1.6, [0, 90, 0]))}})],
        'frost_seer': [('foresee', 1.2, False, {'Rarm': {'rotation': pose((0, Z), (0.5, [160, 0, -20]), (1.0, [160, 0, -20]), (1.2, Z))},
                                                'Larm': {'rotation': pose((0, Z), (0.5, [160, 0, 20]), (1.0, [160, 0, 20]), (1.2, Z))},
                                                'Head': {'rotation': pose((0, Z), (0.5, [-18, 0, 0]), (1.2, Z))}})],
        'ghastly_general': [('death', 2.0, 'hold_on_last_frame', {'Thewhole': {'position': pose((0, Z), (0.6, [0, 4, 0]), (2.0, [0, -18, 0])),
                                                                                'rotation': pose((0, Z), (2.0, [-70, 0, 20]))}})],
        'magma_watcher': [
            ('heat', 1.5, 'hold_on_last_frame', {'core': {'rotation': wave([0, 6, 0], 1.5, 6), 'position': pose((0, Z), (1.5, [0, 1.5, 0]))},
                                                 'up': {'position': pose((0, Z), (1.5, [0, 2.5, 0]))}, 'down': {'position': pose((0, Z), (1.5, [0, -0.5, 0]))}}),
            ('vent', 0.8, False, {'up': {'position': pose((0, [0, 2.5, 0]), (0.1, [0, 4, 0]), (0.8, Z))}, 'core': {'position': pose((0, [0, 1.5, 0]), (0.8, Z))},
                                  'down': {'position': pose((0, [0, -0.5, 0]), (0.8, Z))}}),
            ('cooling', 3.0, True, {'up': {'position': hold([0, -1, 0], 3.0)}, 'core': {'position': hold([0, -1, 0], 3.0)}}),
            ('death', 1.4, 'hold_on_last_frame', {'up': {'position': pose((0, Z), (0.6, [0, 3, 0]), (1.4, [0, -6, 4])), 'rotation': pose((0, Z), (1.4, [40, 0, 20]))},
                                                  'core': {'position': pose((0, Z), (1.4, [0, -6, 0]))}}),
        ],
        'snowflake_spider': [('bite', 0.45, False, {'head': {'rotation': pose((0, Z), (0.12, [16, 0, 0]), (0.25, [-14, 0, 0]), (0.45, Z))},
                                                    'body': {'position': pose((0, Z), (0.25, [0, 0, -1.5]), (0.45, Z))}}),
                             ('leap', 0.9, False, {'root': {'position': pose((0, Z), (0.25, [0, -1.5, 0]), (0.5, [0, 6, 0]), (0.9, Z))},
                                                   'body': {'rotation': pose((0, Z), (0.25, [10, 0, 0]), (0.5, [-15, 0, 0]), (0.9, Z))}}),
                             ('death', 1.0, 'hold_on_last_frame', {'root': {'position': pose((0, Z), (1.0, [0, -2, 0])), 'rotation': pose((0, Z), (0.8, [0, 0, 175]), (1.0, [0, 0, 180]))}})],
        'shock_cube': [('charged', 2.0, True, {'root1': {'rotation': wave([4, 0, 4], 2.0, 4), 'position': wave([0, 0.8, 0], 2.0, 2, base=(0, 1, 0))}}),
                       ('discharge', 0.6, False, {'root1': {'position': pose((0, [0, 1, 0]), (0.1, [0, -0.5, 0]), (0.6, Z))}}),
                       ('death', 1.2, 'hold_on_last_frame', {'root1': {'position': pose((0, Z), (1.2, [0, -6, 0])), 'rotation': pose((0, Z), (1.2, [30, 0, 45]))}})],
    }


def jar(g):
    hits = sorted(glob.glob(PACK + g)) or sorted(glob.glob(TEST + g))
    if not hits:
        raise SystemExit('no jar for ' + g)
    return hits[-1]


def port(vid):
    jg, geo, anim, texs, glow = PORTS[vid]
    j = jar(jg)
    z = zipfile.ZipFile(j)
    names = z.namelist()
    find = lambda leaf: next(n for n in names if n.endswith('/' + leaf) and ('/textures/' in n) == leaf.endswith('.png'))
    dirs = {k: os.path.join(OUT, *p) for k, p in (('geo', ('geo', 'delve')), ('anim', ('animations', 'delve')), ('tex', ('textures', 'entity', 'delve')))}
    for d in dirs.values():
        os.makedirs(d, exist_ok=True)
    g = json.loads(z.read(find(geo)))
    g['minecraft:geometry'][0]['description']['identifier'] = 'geometry.' + vid
    json.dump(g, open(os.path.join(dirs['geo'], vid + '.geo.json'), 'w'), indent=1)
    a = json.loads(z.read(find(anim)))
    bones = {b['name'] for b in g['minecraft:geometry'][0]['bones']}
    for name, length, loop, bs in extra().get(vid, []):
        missing = set(bs) - bones
        if missing:
            raise SystemExit('%s %s: no bone %s' % (vid, name, missing))
        c = {'animation_length': length, 'bones': {b: {ch: _file(sp, ch) for ch, sp in chans.items()} for b, chans in bs.items()}}
        if loop is True or loop == 'hold_on_last_frame':
            c['loop'] = loop
        a['animations'][name] = c
    json.dump(a, open(os.path.join(dirs['anim'], vid + '.animation.json'), 'w'), indent=1)
    for i, t in enumerate(texs):
        Image.open(io.BytesIO(z.read(find(t)))).convert('RGBA').save(os.path.join(dirs['tex'], vid + ('.png' if i == 0 else '_%d.png' % i)))
    if glow:
        Image.open(io.BytesIO(z.read(find(glow)))).convert('RGBA').save(os.path.join(dirs['tex'], vid + '_glowmask.png'))
    print(vid, os.path.basename(j), len(bones), 'bones', sorted(a['animations']))


if __name__ == '__main__':
    for v in sys.argv[1:] or list(PORTS):
        port(v)
