"""The Hunt's mobs, in the Annihilation palette (see paint_hunt.py): the Sky Lance and the Seeker Drone.

  Sky Lance    a tall enderstone pylon on a stepped base, a green lantern core in a glass shell held by four prongs, two rings that turn about
               the shaft, shards that circle the foot. Charges (prongs open, rings spin up, core swells), fires, falls apart when slain.
  Seeker Drone a Wandering-Eye-sized tag: a dark eye with the Eye's green iris in a two-piece plated shell, a halo ring, two fins, an antenna
               with a lit tip and a thruster at the back. Hovers, banks, scans (the shell parts), falls when slain.

Front is -Z, one block = 16 px, one texel per model pixel. Writes (into src/main/resources/assets/groidcinematics):
  geo/entity/hunt/<mob>.geo.json   animations/entity/hunt/<mob>.animation.json   textures/entity/hunt/<mob>.png and <mob>_glowmask.png

    python tools/host_mobs/hunt_mobs.py
"""
import json
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import atlas  # noqa: E402

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'src', 'main', 'resources', 'assets', 'groidcinematics')


def ring(m, bone, y, half, thick, h, mat='plate', edge='trim'):
    """A square ring about the shaft: four slabs."""
    m.cube(bone, [-half, y, -half], [2 * half, h, thick], mat)
    m.cube(bone, [-half, y, half - thick], [2 * half, h, thick], mat)
    m.cube(bone, [-half, y, -half + thick], [thick, h, 2 * half - 2 * thick], mat)
    m.cube(bone, [half - thick, y, -half + thick], [thick, h, 2 * half - 2 * thick], mat)
    m.cube(bone, [-half - 0.1, y + h - 0.6, -half - 0.1], [2 * half + 0.2, 0.6, 0.6], edge)


# ---------------------------------------------------------------------------------------------------------------- Sky Lance

def sky_lance():
    m = atlas.Model('sky_lance', 128)
    m.painter = 'paint_hunt'
    m.bone('lance', None, [0, 0, 0])
    m.bone('base', 'lance', [0, 0, 0])
    m.cube('base', [-10, 0, -10], [20, 4, 20], 'stone')
    m.cube('base', [-7, 4, -7], [14, 4, 14], 'stone')
    m.cube('base', [-5, 8, -5], [10, 6, 10], 'plate')
    m.cube('base', [-5.2, 13, -5.2], [10.4, 1, 10.4], 'trim')
    m.cube('base', [-10.2, 3.2, -10.2], [20.4, 0.8, 20.4], 'trim')
    m.bone('shaft', 'lance', [0, 14, 0])
    m.cube('shaft', [-3, 14, -3], [6, 32, 6], 'stone')
    for sx, sz in ((1, 0), (-1, 0), (0, 1), (0, -1)):                    # a green seam up each face
        m.cube('shaft', [sx * 3.0 - 0.5 if sx else -0.4, 17, sz * 3.0 - 0.5 if sz else -0.4], [0.9 if sx else 0.8, 26, 0.9 if sz else 0.8], 'trim')
    m.cube('shaft', [-4, 44, -4], [8, 3, 8], 'plate')
    m.bone('ring1', 'shaft', [0, 30, 0])
    ring(m, 'ring1', 29, 7, 2, 2.4)
    m.bone('ring2', 'shaft', [0, 37, 0])
    ring(m, 'ring2', 36, 5.5, 1.6, 2)
    m.bone('head', 'shaft', [0, 52, 0])
    m.cube('head', [-3.5, 48.5, -3.5], [7, 7, 3.5], {'north': 'iris', '*': 'glow'})            # the Wandering Eye's own face, as the lens
    m.cube('head', [-4.5, 47.5, -4.5], [9, 9, 9], 'glass', 0.1)
    m.bone('core', 'head', [0, 52, 0])
    m.cube('core', [-1.2, 51.3, 0.4], [2.4, 2.4, 2.4], 'glow')
    for name, ox, oz, yaw in (('prong_n', 0, -1, 0), ('prong_s', 0, 1, 180), ('prong_e', 1, 0, 90), ('prong_w', -1, 0, -90)):
        m.bone(name, 'shaft', [ox * 4.5, 47, oz * 4.5])
        # a plated blade standing at the head's side, tipped in green; it leans out about its foot in the animations
        if ox:
            m.cube(name, [ox * 4.5 - 0.9 + (0.9 if ox < 0 else 0), 47, -1.4], [1.8, 13, 2.8], 'plate')
            m.cube(name, [ox * 4.5 - 0.9 + (0.9 if ox < 0 else 0), 59.4, -1.0], [1.8, 2.6, 2.0], 'trim')
        else:
            m.cube(name, [-1.4, 47, oz * 4.5 - 0.9 + (0.9 if oz < 0 else 0)], [2.8, 13, 1.8], 'plate')
            m.cube(name, [-1.0, 59.4, oz * 4.5 - 0.9 + (0.9 if oz < 0 else 0)], [2.0, 2.6, 1.8], 'trim')
    m.bone('tip', 'shaft', [0, 56, 0])
    m.cube('tip', [-1, 56, -1], [2, 7, 2], 'plate')
    m.cube('tip', [-0.7, 63, -0.7], [1.4, 1.4, 1.4], 'glow')
    for i in range(4):                                                    # shards circling the foot
        n = 'shard%d' % (i + 1)
        m.bone(n, 'lance', [0, 8, 0])
        a = math.tau * i / 4
        x, z = math.cos(a) * 14, math.sin(a) * 14
        m.cube(n, [x - 1.5, 3 + (i % 2) * 6, z - 1.5], [3, 5 + (i % 2) * 2, 3], 'stone' if i % 2 else 'plate')
        m.cube(n, [x - 1.0, 3.5 + (i % 2) * 6, z - 1.6], [2, 0.8, 0.5], 'trim')
    return m


def _kf(frames):
    return {('%g' % t): v for t, v in frames}


def _cyc(length, n, fn):
    return _kf([(round(length * i / n, 4), fn(i / n)) for i in range(n + 1)])


def _r(x):
    return round(x, 3)


def lance_anims():
    T = math.tau
    sh = lambda L, rate: {f'shard{i + 1}': {'rotation': _cyc(L, 12, lambda p, i=i: [0, _r((p * rate + i * 0.0) * 360), 0])} for i in range(4)}
    idle = {'loop': True, 'animation_length': 4.0, 'bones': {
        'ring1': {'rotation': _cyc(4.0, 8, lambda p: [0, _r(p * 360), 0])},
        'ring2': {'rotation': _cyc(4.0, 8, lambda p: [0, _r(-p * 360), 0])},
        'head': {'position': _cyc(4.0, 8, lambda p: [0, _r(0.5 * math.sin(p * T)), 0])},
        'core': {'scale': _cyc(4.0, 8, lambda p: [_r(1 + 0.12 * math.sin(p * T * 2))] * 3)},
        **sh(4.0, 1)}}
    open_ = lambda k: {f'prong_{d}': {'rotation': k(d)} for d in 'nsew'}
    out = lambda d, a: {'n': [-a, 0, 0], 's': [a, 0, 0], 'e': [0, 0, -a], 'w': [0, 0, a]}[d]
    charge = {'animation_length': 1.8, 'bones': {
        **open_(lambda d: _kf([(0, [0, 0, 0]), (1.4, [_r(v) for v in out(d, 28)]), (1.8, [_r(v) for v in out(d, 28)])])),
        'ring1': {'rotation': _kf([(0, [0, 0, 0]), (1.8, [0, 1080, 0])])},
        'ring2': {'rotation': _kf([(0, [0, 0, 0]), (1.8, [0, -1440, 0])])},
        'core': {'scale': _kf([(0, [1, 1, 1]), (1.4, [1.7, 1.7, 1.7]), (1.8, [1.9, 1.9, 1.9])])},
        'head': {'position': _kf([(0, [0, 0, 0]), (1.8, [0, 1.2, 0])])},
        'tip': {'scale': _kf([(0, [1, 1, 1]), (1.8, [1.3, 1.6, 1.3])])}}}
    fire = {'animation_length': 0.6, 'bones': {
        **open_(lambda d: _kf([(0, [_r(v) for v in out(d, 28)]), (0.1, [_r(v) for v in out(d, 36)]), (0.6, [0, 0, 0])])),
        'core': {'scale': _kf([(0, [1.9, 1.9, 1.9]), (0.1, [2.2, 2.2, 2.2]), (0.6, [1, 1, 1])])},
        'lance': {'position': _kf([(0, [0, 0, 0]), (0.08, [0, -1.2, 0]), (0.6, [0, 0, 0])])},
        'head': {'position': _kf([(0, [0, 1.2, 0]), (0.08, [0, -0.6, 0]), (0.6, [0, 0, 0])])}}}
    spawn = {'animation_length': 1.4, 'bones': {
        'lance': {'position': _kf([(0, [0, -64, 0]), (1.2, [0, 1.5, 0]), (1.4, [0, 0, 0])])},
        'ring1': {'rotation': _kf([(0, [0, 720, 0]), (1.4, [0, 0, 0])])},
        'ring2': {'rotation': _kf([(0, [0, -720, 0]), (1.4, [0, 0, 0])])}}}
    death = {'animation_length': 1.6, 'bones': {
        'head': {'position': _kf([(0, [0, 0, 0]), (1.0, [0, -4, 0]), (1.6, [0, -10, 0])]), 'rotation': _kf([(0, [0, 0, 0]), (1.6, [25, 0, 18])])},
        'shaft': {'rotation': _kf([(0, [0, 0, 0]), (1.0, [4, 0, 3]), (1.6, [10, 0, 8])])},
        'ring1': {'position': _kf([(0, [0, 0, 0]), (1.6, [0, -14, 0])]), 'rotation': _kf([(0, [0, 0, 0]), (1.6, [20, 90, 10])])},
        'ring2': {'position': _kf([(0, [0, 0, 0]), (1.6, [0, -20, 0])]), 'rotation': _kf([(0, [0, 0, 0]), (1.6, [-18, -90, 12])])},
        'core': {'scale': _kf([(0, [1, 1, 1]), (0.4, [1.6, 1.6, 1.6]), (1.6, [0.01, 0.01, 0.01])])},
        'tip': {'rotation': _kf([(0, [0, 0, 0]), (1.6, [40, 0, 30])]), 'position': _kf([(0, [0, 0, 0]), (1.6, [0, -12, 0])])}}}
    return {'animation.sky_lance.idle': idle, 'animation.sky_lance.charge': charge, 'animation.sky_lance.fire': fire,
            'animation.sky_lance.spawn': spawn, 'animation.sky_lance.death': death}


# ---------------------------------------------------------------------------------------------------------------- Seeker Drone

EYE_SCALE = 0.55


def _eye_geo():
    """The Wandering Eye's model as Bedrock geometry (tools/java_model_geo.py from the mod's jar)."""
    import glob
    import subprocess
    here = os.path.dirname(os.path.abspath(__file__))
    jar = sorted(glob.glob(os.path.join(here, '..', '..', 'libs', 'legendarymonsters-*.jar')))[-1]
    out = os.path.join(here, '..', '.cache', 'wandering_eye.geo.json')
    os.makedirs(os.path.dirname(out), exist_ok=True)
    subprocess.run([sys.executable, os.path.join(here, '..', 'java_model_geo.py'), jar,
                    'net.miauczel.legendary_monsters.entity.client.Model.WanderingEyeModel', out], check=True, capture_output=True)
    with open(out) as f:
        return json.load(f)['minecraft:geometry'][0]


def _faces(uv, size):
    """Per-face UV of a box-mapped cube (so shrinking the cube keeps the Eye's own pixels)."""
    u, v = uv
    w, h, d = size
    return {'east': {'uv': [u, v + d], 'uv_size': [d, h]}, 'north': {'uv': [u + d, v + d], 'uv_size': [w, h]},
            'west': {'uv': [u + d + w, v + d], 'uv_size': [d, h]}, 'south': {'uv': [u + 2 * d + w, v + d], 'uv_size': [w, h]},
            'up': {'uv': [u + d, v], 'uv_size': [w, d]}, 'down': {'uv': [u + d + w, v + d], 'uv_size': [w, -d]}}


def _px(x, y):
    return {f: {'uv': [x, y], 'uv_size': [1, 1]} for f in ('north', 'east', 'south', 'west', 'up', 'down')}


def seeker_drone():
    """The Seeker Drone: the Wandering Eye itself (its eye and its two wire rings, its texture) at 55%, with two fins, an antenna and a thruster
    cut from single texels of the same texture. Returns (geo, texture, glowmask)."""
    import paint_hunt
    g = _eye_geo()
    by = {b['name']: b for b in g['bones']}
    k = EYE_SCALE

    def cube(c):
        o = [round(c['origin'][0] * k, 3), round((c['origin'][1] - 25) * k + 9, 3), round(c['origin'][2] * k, 3)]
        return {'origin': o, 'size': [round(v * k, 3) for v in c['size']], 'uv': _faces(c['uv'], c['size'])}
    bones = [{'name': 'drone', 'pivot': [0, 0, 0]},
             {'name': 'body', 'parent': 'drone', 'pivot': [0, 9, 0], 'cubes': [cube(by['Eye']['cubes'][0])]},
             {'name': 'ring1', 'parent': 'body', 'pivot': [0, 9, 0], 'cubes': [cube(by['Layer1']['cubes'][0])]},
             {'name': 'ring2', 'parent': 'body', 'pivot': [0, 9, 0], 'cubes': [cube(by['Layer2']['cubes'][0])]}]
    teal, lime = (3, 22), (2, 48)
    for side, sx in (('l', 1), ('r', -1)):
        bones.append({'name': 'fin_' + side, 'parent': 'body', 'pivot': [sx * 3.2, 9, 0],
                      'cubes': [{'origin': [3.2 if sx > 0 else -6.4, 8.2, -1.2], 'size': [3.2, 1.6, 2.4], 'uv': _px(*teal)}]})
    bones.append({'name': 'ant', 'parent': 'body', 'pivot': [0, 12, 1.2],
                  'cubes': [{'origin': [-0.4, 12, 0.8], 'size': [0.8, 3.2, 0.8], 'uv': _px(*teal)},
                            {'origin': [-0.7, 15, 0.5], 'size': [1.4, 1.4, 1.4], 'uv': _px(*lime)}]})
    bones.append({'name': 'jet', 'parent': 'body', 'pivot': [0, 9, 3], 'cubes': [{'origin': [-1, 8, 2.6], 'size': [2, 2, 1.6], 'uv': _px(*lime)}]})
    geo = {'format_version': '1.12.0', 'minecraft:geometry': [{'description': {
        'identifier': 'geometry.seeker_drone', 'texture_width': 128, 'texture_height': 128,
        'visible_bounds_width': 3, 'visible_bounds_height': 3, 'visible_bounds_offset': [0, 0.8, 0]}, 'bones': bones}]}
    tex = paint_hunt.src('entity/wandering_eye.png').copy()
    return geo, tex, paint_hunt._lit(tex)


def drone_anims():
    T = math.tau
    idle = {'loop': True, 'animation_length': 2.0, 'bones': {
        'drone': {'position': _cyc(2.0, 8, lambda p: [0, _r(0.8 * math.sin(p * T)), 0])},
        'ring1': {'rotation': _cyc(2.0, 8, lambda p: [0, _r(p * 360), 0])},
        'ring2': {'rotation': _cyc(2.0, 8, lambda p: [0, _r(-p * 360), 0])},
        'fin_l': {'rotation': _cyc(2.0, 8, lambda p: [0, 0, _r(-10 * math.sin(p * T * 2))])},
        'fin_r': {'rotation': _cyc(2.0, 8, lambda p: [0, 0, _r(10 * math.sin(p * T * 2))])},
        'ant': {'rotation': _cyc(2.0, 8, lambda p: [_r(8 * math.sin(p * T)), 0, _r(5 * math.sin(p * T + 1))])},
        'jet': {'scale': _cyc(2.0, 8, lambda p: [1, 1, _r(1 + 0.3 * math.sin(p * T * 4))])}}}
    move = {'loop': True, 'animation_length': 0.8, 'bones': {
        'body': {'rotation': _cyc(0.8, 8, lambda p: [18, 0, _r(4 * math.sin(p * T))])},
        'ring1': {'rotation': _cyc(0.8, 8, lambda p: [0, _r(p * 720), 0])},
        'ring2': {'rotation': _cyc(0.8, 8, lambda p: [0, _r(-p * 720), 0])},
        'fin_l': {'rotation': _cyc(0.8, 8, lambda p: [0, 0, _r(-18 * math.sin(p * T * 2))])},
        'fin_r': {'rotation': _cyc(0.8, 8, lambda p: [0, 0, _r(18 * math.sin(p * T * 2))])},
        'jet': {'scale': _kf([(0, [1, 1, 1.8]), (0.8, [1, 1, 1.8])])}}}
    scan = {'animation_length': 3.0, 'bones': {
        'ring1': {'rotation': _kf([(0, [0, 0, 0]), (3.0, [0, 1440, 0])]),
                  'scale': _kf([(0, [1, 1, 1]), (0.5, [1.25, 1, 1.25]), (2.6, [1.25, 1, 1.25]), (3.0, [1, 1, 1])])},
        'ring2': {'rotation': _kf([(0, [0, 0, 0]), (3.0, [0, -1440, 0])]),
                  'scale': _kf([(0, [1, 1, 1]), (0.5, [1.4, 1, 1.4]), (2.6, [1.4, 1, 1.4]), (3.0, [1, 1, 1])])},
        'body': {'scale': _kf([(0, [1, 1, 1]), (2.6, [1.18, 1.18, 1.18]), (3.0, [1, 1, 1])])},
        'ant': {'rotation': _kf([(0, [0, 0, 0]), (0.5, [-25, 0, 0]), (2.6, [-25, 0, 0]), (3.0, [0, 0, 0])])}}}
    death = {'animation_length': 1.0, 'bones': {
        'drone': {'position': _kf([(0, [0, 0, 0]), (1.0, [0, -8, 0])]), 'rotation': _kf([(0, [0, 0, 0]), (1.0, [60, 0, 90])])},
        'ring1': {'scale': _kf([(0, [1, 1, 1]), (0.8, [0.01, 0.01, 0.01])])},
        'ring2': {'scale': _kf([(0, [1, 1, 1]), (0.8, [0.01, 0.01, 0.01])])},
        'fin_l': {'rotation': _kf([(0, [0, 0, 0]), (0.5, [0, 0, -50])])},
        'fin_r': {'rotation': _kf([(0, [0, 0, 0]), (0.5, [0, 0, 50])])}}}
    return {'animation.seeker_drone.idle': idle, 'animation.seeker_drone.move': move, 'animation.seeker_drone.scan': scan,
            'animation.seeker_drone.death': death}


def main():
    geo_dir, tex_dir = os.path.join(ROOT, 'geo/entity/hunt'), os.path.join(ROOT, 'textures/entity/hunt')
    lance = sky_lance()
    tex, _ = lance.write(None, geo_dir, tex_dir)
    print('sky_lance bones', len(lance.bones), 'cubes', sum(len(b.cubes) for b in lance.bones), 'atlas', tex.size)
    geo, dtex, dglow = seeker_drone()
    with open(os.path.join(geo_dir, 'seeker_drone.geo.json'), 'w') as f:
        json.dump(geo, f, separators=(',', ':'))
    dtex.save(os.path.join(tex_dir, 'seeker_drone.png'))
    dglow.save(os.path.join(tex_dir, 'seeker_drone_glowmask.png'))
    d = os.path.join(ROOT, 'animations/entity/hunt')
    os.makedirs(d, exist_ok=True)
    for ident, anims in (('sky_lance', lance_anims()), ('seeker_drone', drone_anims())):
        with open(os.path.join(d, ident + '.animation.json'), 'w') as f:
            json.dump({'format_version': '1.8.0', 'animations': anims}, f, indent=1)
    print('seeker_drone bones', len(geo['minecraft:geometry'][0]['bones']))


if __name__ == '__main__':
    main()
