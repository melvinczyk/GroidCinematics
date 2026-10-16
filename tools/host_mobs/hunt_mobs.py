"""The Hunt's mobs, built from Legendary Monsters' own parts (see paint_hunt.py for how every face is cut from the mod's textures).

  Sky Lance    Built like the Flame Drifter's cannon: a fluted teal-green column on stepped cream bases, collared in cream plate, with two turning
               wire rings, and a cream head block carrying the Wandering Eye's own iris inside four fluted prongs and a lantern core. Charges
               (prongs open, rings spin up, core swells), fires, falls apart when slain; four cored shards circle the foot.
  Seeker Drone The Wandering Eye itself (its eye and wire rings) under a cream brow plate from the Drifter's head, with fluted fins, an antenna
               ending in a lantern, and a dark-cored thruster. Hovers, banks, scans (the rings spread and spin), falls when slain.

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


def block(m, b, x, y, z, w, h, d, mat, inflate=0.0):
    """A cube given by its centre column (x, z) rather than its corner."""
    return m.cube(b, [x - w / 2, y, z - d / 2], [w, h, d], mat, inflate)


# ---------------------------------------------------------------------------------------------------------------- Sky Lance

def sky_lance():
    m = atlas.Model('sky_lance', 128)
    m.painter = 'paint_hunt'
    m.bone('lance', None, [0, 0, 0])
    m.bone('base', 'lance', [0, 0, 0])
    block(m, 'base', 0, 0, 0, 22, 4, 22, 'drifter_head')
    block(m, 'base', 0, 4, 0, 16, 4, 16, 'drifter_head')
    m.bone('shaft', 'lance', [0, 8, 0])
    block(m, 'shaft', 0, 8, 0, 10, 22, 10, 'drifter_cannon')
    block(m, 'shaft', 0, 30, 0, 13, 3, 13, 'drifter_head')
    block(m, 'shaft', 0, 33, 0, 8, 14, 8, 'drifter_cannon')
    block(m, 'shaft', 0, 47, 0, 11, 2, 11, 'drifter_head')
    m.bone('ring1', 'shaft', [0, 27, 0])
    block(m, 'ring1', 0, 26, 0, 16, 2, 16, 'drifter_ring')
    m.bone('ring2', 'shaft', [0, 40, 0])
    block(m, 'ring2', 0, 39, 0, 14, 2, 14, 'drifter_ring')
    m.bone('head', 'shaft', [0, 54, 0])
    block(m, 'head', 0, 49, 0, 14, 10, 14, 'drifter_head')
    block(m, 'head', 0, 51, -7.4, 8, 8, 2.6, 'eye_eye')                     # the Wandering Eye's own iris, set in the face
    block(m, 'head', 0, 59, 0, 8, 2, 8, 'drifter_head')
    m.bone('core', 'head', [0, 61, 0])
    block(m, 'core', 0, 61, 0, 3, 3, 3, 'lantern')
    for name, (cx, cz), (w, d), pv in (('prong_n', (0, -8.2), (3, 2), (0, 59, -7.5)), ('prong_s', (0, 8.2), (3, 2), (0, 59, 7.5)),
                                       ('prong_e', (8.2, 0), (2, 3), (7.5, 59, 0)), ('prong_w', (-8.2, 0), (2, 3), (-7.5, 59, 0))):
        m.bone(name, 'shaft', list(pv))
        block(m, name, cx, 59, cz, w, 10, d, 'drifter_cannon')
        block(m, name, cx, 69, cz, w - 0.6, 1.6, d - 0.6, 'lantern')
    for i in range(4):                                                    # shards circling the foot
        n = 'shard%d' % (i + 1)
        m.bone(n, 'lance', [0, 8, 0])
        a = math.tau * i / 4 + math.pi / 4
        block(m, n, math.cos(a) * 16, 3 + (i % 2) * 5, math.sin(a) * 16, 4, 6 + (i % 2) * 2, 4, 'drifter_core')
    return m


def _kf(frames):
    return {('%g' % t): v for t, v in frames}


def _cyc(length, n, fn):
    return _kf([(round(length * i / n, 4), fn(i / n)) for i in range(n + 1)])


def _r(x):
    return round(x, 3)


def lance_anims():
    T = math.tau
    sh = lambda L, rate: {f'shard{i + 1}': {'rotation': _cyc(L, 12, lambda p: [0, _r(p * rate * 360), 0])} for i in range(4)}
    idle = {'loop': True, 'animation_length': 4.0, 'bones': {
        'ring1': {'rotation': _cyc(4.0, 8, lambda p: [0, _r(p * 360), 0])},
        'ring2': {'rotation': _cyc(4.0, 8, lambda p: [0, _r(-p * 360), 0])},
        'head': {'position': _cyc(4.0, 8, lambda p: [0, _r(0.5 * math.sin(p * T)), 0])},
        'core': {'scale': _cyc(4.0, 8, lambda p: [_r(1 + 0.15 * math.sin(p * T * 2))] * 3)},
        **sh(4.0, 1)}}
    open_ = lambda k: {f'prong_{d}': {'rotation': k(d)} for d in 'nsew'}
    out = lambda d, a: {'n': [-a, 0, 0], 's': [a, 0, 0], 'e': [0, 0, -a], 'w': [0, 0, a]}[d]
    charge = {'animation_length': 1.8, 'bones': {
        **open_(lambda d: _kf([(0, [0, 0, 0]), (1.4, [_r(v) for v in out(d, 28)]), (1.8, [_r(v) for v in out(d, 28)])])),
        'ring1': {'rotation': _kf([(0, [0, 0, 0]), (1.8, [0, 1080, 0])])},
        'ring2': {'rotation': _kf([(0, [0, 0, 0]), (1.8, [0, -1440, 0])])},
        'core': {'scale': _kf([(0, [1, 1, 1]), (1.4, [1.9, 1.9, 1.9]), (1.8, [2.2, 2.2, 2.2])])},
        'head': {'position': _kf([(0, [0, 0, 0]), (1.8, [0, 1.2, 0])])}}}
    fire = {'animation_length': 0.6, 'bones': {
        **open_(lambda d: _kf([(0, [_r(v) for v in out(d, 28)]), (0.1, [_r(v) for v in out(d, 36)]), (0.6, [0, 0, 0])])),
        'core': {'scale': _kf([(0, [2.2, 2.2, 2.2]), (0.1, [2.6, 2.6, 2.6]), (0.6, [1, 1, 1])])},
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
        'core': {'scale': _kf([(0, [1, 1, 1]), (0.4, [1.6, 1.6, 1.6]), (1.6, [0.01, 0.01, 0.01])])}}}
    return {'animation.sky_lance.idle': idle, 'animation.sky_lance.charge': charge, 'animation.sky_lance.fire': fire,
            'animation.sky_lance.spawn': spawn, 'animation.sky_lance.death': death}


# ---------------------------------------------------------------------------------------------------------------- Seeker Drone

def seeker_drone():
    m = atlas.Model('seeker_drone', 128)
    m.painter = 'paint_hunt'
    m.bone('drone', None, [0, 0, 0])
    m.bone('body', 'drone', [0, 9, 0])
    block(m, 'body', 0, 5, 0, 8, 8, 4, 'eye_eye')                          # the Wandering Eye's own cube, at 80%
    m.bone('ring1', 'body', [0, 9, 0])
    block(m, 'ring1', 0, 8, 0, 16, 3, 16, 'eye_ring')                      # its wire rings
    m.bone('ring2', 'body', [0, 9, 0])
    block(m, 'ring2', 0, 1.5, 0, 8, 3, 8, 'eye_shell')
    m.bone('brow', 'body', [0, 13, 2])
    block(m, 'brow', 0, 13, 0.5, 10, 2, 7, 'drifter_head')                 # a cream brow plate from the Drifter's head
    for side, sx in (('l', 1), ('r', -1)):
        n = 'fin_' + side
        m.bone(n, 'body', [sx * 4, 9, 0.5])
        block(m, n, sx * 6.2, 7.5, 0.5, 4, 2, 5, 'drifter_cannon')
    m.bone('ant', 'body', [0, 13, 2])
    block(m, 'ant', 0, 14, 2.4, 1, 5, 1, 'drifter_cannon')
    block(m, 'ant', 0, 19, 2.4, 2, 2, 2, 'lantern')
    m.bone('jet', 'body', [0, 9, 2])
    block(m, 'jet', 0, 7.5, 3.4, 3, 3, 2.6, 'drifter_core')
    return m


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
                  'scale': _kf([(0, [1, 1, 1]), (0.5, [1.5, 1, 1.5]), (2.6, [1.5, 1, 1.5]), (3.0, [1, 1, 1])])},
        'brow': {'rotation': _kf([(0, [0, 0, 0]), (0.5, [-40, 0, 0]), (2.6, [-40, 0, 0]), (3.0, [0, 0, 0])])},
        'body': {'scale': _kf([(0, [1, 1, 1]), (2.6, [1.15, 1.15, 1.15]), (3.0, [1, 1, 1])])},
        'ant': {'rotation': _kf([(0, [0, 0, 0]), (0.5, [-25, 0, 0]), (2.6, [-25, 0, 0]), (3.0, [0, 0, 0])])}}}
    death = {'animation_length': 1.0, 'bones': {
        'drone': {'position': _kf([(0, [0, 0, 0]), (1.0, [0, -8, 0])]), 'rotation': _kf([(0, [0, 0, 0]), (1.0, [60, 0, 90])])},
        'ring1': {'scale': _kf([(0, [1, 1, 1]), (0.8, [0.01, 0.01, 0.01])])},
        'ring2': {'scale': _kf([(0, [1, 1, 1]), (0.8, [0.01, 0.01, 0.01])])},
        'brow': {'rotation': _kf([(0, [0, 0, 0]), (0.4, [-60, 0, 0])])},
        'fin_l': {'rotation': _kf([(0, [0, 0, 0]), (0.5, [0, 0, -50])])},
        'fin_r': {'rotation': _kf([(0, [0, 0, 0]), (0.5, [0, 0, 50])])}}}
    return {'animation.seeker_drone.idle': idle, 'animation.seeker_drone.move': move, 'animation.seeker_drone.scan': scan,
            'animation.seeker_drone.death': death}


def main():
    geo_dir, tex_dir = os.path.join(ROOT, 'geo/entity/hunt'), os.path.join(ROOT, 'textures/entity/hunt')
    adir = os.path.join(ROOT, 'animations/entity/hunt')
    os.makedirs(adir, exist_ok=True)
    for model, anims in ((sky_lance(), lance_anims()), (seeker_drone(), drone_anims())):
        tex, _ = model.write(None, geo_dir, tex_dir)
        with open(os.path.join(adir, model.ident + '.animation.json'), 'w') as f:
            json.dump({'format_version': '1.8.0', 'animations': anims}, f, indent=1)
        print(model.ident, 'bones', len(model.bones), 'cubes', sum(len(b.cubes) for b in model.bones), 'atlas', tex.size)


if __name__ == '__main__':
    main()
