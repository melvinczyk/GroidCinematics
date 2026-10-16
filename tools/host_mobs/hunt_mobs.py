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
    m.cube('head', [-2.5, 49.5, -2.5], [5, 5, 5], 'glow')
    m.cube('head', [-4, 48, -4], [8, 8, 8], 'glass', 0.1)
    m.bone('core', 'head', [0, 52, 0])
    m.cube('core', [-1.2, 51.3, -1.2], [2.4, 2.4, 2.4], 'glow')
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
        m.cube(n, [x - 1.5, 3 + (i % 2) * 6, z - 1.5], [3, 5 + (i % 2) * 2, 3], 'dark' if i % 2 else 'plate')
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

def seeker_drone():
    m = atlas.Model('seeker_drone', 64)
    m.painter = 'paint_hunt'
    m.bone('drone', None, [0, 0, 0])
    m.bone('body', 'drone', [0, 8, 0])
    m.cube('body', [-3, 5, -3], [6, 6, 6], {'north': 'iris', '*': 'dark'})
    m.cube('body', [-1.5, 6.5, 3], [3, 3, 2], 'glow')                                  # the thruster
    m.bone('shell_top', 'body', [0, 11, 2])
    m.cube('shell_top', [-4, 11, -4], [8, 2, 8], 'plate')
    m.cube('shell_top', [-4.1, 12.4, -4.1], [8.2, 0.6, 8.2], 'trim')
    m.bone('shell_bot', 'body', [0, 5, 2])
    m.cube('shell_bot', [-4, 3, -4], [8, 2, 8], 'plate')
    m.cube('shell_bot', [-4.1, 3, -4.1], [8.2, 0.6, 8.2], 'trim')
    m.bone('halo', 'body', [0, 8, 0])
    ring(m, 'halo', 7.6, 6.5, 0.8, 0.8, 'trim', 'glow')
    for side, sx in (('l', 1), ('r', -1)):
        n = 'fin_' + side
        m.bone(n, 'body', [sx * 4, 8, 0.5])
        m.cube(n, [4 if sx > 0 else -9, 7, -1.5], [5, 3.5, 3], 'plate')
        m.cube(n, [7.6 if sx > 0 else -9, 7.4, -1.2], [1.4, 0.7, 2.4], 'trim')
    m.bone('ant', 'body', [0, 11, 3])
    m.cube('ant', [-0.5, 11, 2.5], [1, 5, 1], 'trim')
    m.cube('ant', [-1, 16, 2], [2, 2, 2], 'glow')
    return m


def drone_anims():
    T = math.tau
    idle = {'loop': True, 'animation_length': 2.0, 'bones': {
        'drone': {'position': _cyc(2.0, 8, lambda p: [0, _r(0.8 * math.sin(p * T)), 0])},
        'halo': {'rotation': _cyc(2.0, 8, lambda p: [0, _r(p * 360), 0])},
        'fin_l': {'rotation': _cyc(2.0, 8, lambda p: [0, 0, _r(-10 * math.sin(p * T * 2))])},
        'fin_r': {'rotation': _cyc(2.0, 8, lambda p: [0, 0, _r(10 * math.sin(p * T * 2))])},
        'ant': {'rotation': _cyc(2.0, 8, lambda p: [_r(8 * math.sin(p * T)), 0, _r(5 * math.sin(p * T + 1))])}}}
    move = {'loop': True, 'animation_length': 0.8, 'bones': {
        'body': {'rotation': _cyc(0.8, 8, lambda p: [18, 0, _r(4 * math.sin(p * T))])},
        'halo': {'rotation': _cyc(0.8, 8, lambda p: [0, _r(p * 720), 0])},
        'fin_l': {'rotation': _cyc(0.8, 8, lambda p: [0, 0, _r(-18 * math.sin(p * T * 2))])},
        'fin_r': {'rotation': _cyc(0.8, 8, lambda p: [0, 0, _r(18 * math.sin(p * T * 2))])},
        'ant': {'rotation': _cyc(0.8, 8, lambda p: [_r(-14 + 6 * math.sin(p * T)), 0, 0])}}}
    scan = {'animation_length': 3.0, 'bones': {
        'shell_top': {'rotation': _kf([(0, [0, 0, 0]), (0.5, [-55, 0, 0]), (2.6, [-55, 0, 0]), (3.0, [0, 0, 0])])},
        'shell_bot': {'rotation': _kf([(0, [0, 0, 0]), (0.5, [40, 0, 0]), (2.6, [40, 0, 0]), (3.0, [0, 0, 0])])},
        'halo': {'rotation': _kf([(0, [0, 0, 0]), (3.0, [0, 1440, 0])])},
        'body': {'scale': _kf([(0, [1, 1, 1]), (2.6, [1.18, 1.18, 1.18]), (3.0, [1, 1, 1])])}}}
    death = {'animation_length': 1.0, 'bones': {
        'drone': {'position': _kf([(0, [0, 0, 0]), (1.0, [0, -8, 0])]), 'rotation': _kf([(0, [0, 0, 0]), (1.0, [60, 0, 90])])},
        'shell_top': {'rotation': _kf([(0, [0, 0, 0]), (0.4, [-70, 0, 0])])},
        'shell_bot': {'rotation': _kf([(0, [0, 0, 0]), (0.4, [55, 0, 0])])},
        'halo': {'scale': _kf([(0, [1, 1, 1]), (1.0, [0.01, 0.01, 0.01])])}}}
    return {'animation.seeker_drone.idle': idle, 'animation.seeker_drone.move': move, 'animation.seeker_drone.scan': scan,
            'animation.seeker_drone.death': death}


def main():
    for model, anims in ((sky_lance(), lance_anims()), (seeker_drone(), drone_anims())):
        tex, glow = model.write(None, os.path.join(ROOT, 'geo/entity/hunt'), os.path.join(ROOT, 'textures/entity/hunt'))
        d = os.path.join(ROOT, 'animations/entity/hunt')
        os.makedirs(d, exist_ok=True)
        with open(os.path.join(d, model.ident + '.animation.json'), 'w') as f:
            json.dump({'format_version': '1.8.0', 'animations': anims}, f, indent=1)
        print(model.ident, 'bones', len(model.bones), 'cubes', sum(len(b.cubes) for b in model.bones), 'atlas', tex.size)


if __name__ == '__main__':
    main()
