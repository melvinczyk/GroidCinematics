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
    block(m, 'base', 0, 4, 0, 15, 4, 15, 'drifter_head')
    m.bone('shaft', 'lance', [0, 8, 0])
    block(m, 'shaft', 0, 8, 0, 8, 24, 8, 'drifter_cannon')
    block(m, 'shaft', 0, 32, 0, 11, 3, 11, 'drifter_head')
    block(m, 'shaft', 0, 35, 0, 6, 14, 6, 'drifter_cannon')
    block(m, 'shaft', 0, 49, 0, 10, 2, 10, 'drifter_head')
    m.bone('ring1', 'shaft', [0, 28, 0])
    block(m, 'ring1', 0, 27, 0, 16, 2, 16, 'drifter_ring')
    m.bone('ring2', 'shaft', [0, 42, 0])
    block(m, 'ring2', 0, 41, 0, 13, 2, 13, 'drifter_ring')
    m.bone('head', 'shaft', [0, 57, 0])
    block(m, 'head', 0, 51, 0, 16, 12, 16, 'drifter_head')                   # the head block: the Drifter's plated head, larger
    block(m, 'head', 0, 52, -8.6, 10, 10, 3, 'eye_eye')                      # the Wandering Eye's iris, proud of the face, plain to see
    block(m, 'head', 0, 63, 0, 18, 2, 18, 'drifter_head')                    # a brow of cream plate over it
    block(m, 'head', 0, 65, 0, 10, 2, 10, 'drifter_head')
    m.bone('core', 'head', [0, 68, 0])
    block(m, 'core', 0, 67, 0, 4, 4, 4, 'lantern')
    for name, (cx, cz), (w, d), pv in (('prong_n', (0, -9.6), (3, 2), (0, 63, -8.6)), ('prong_s', (0, 9.6), (3, 2), (0, 63, 8.6)),
                                       ('prong_e', (9.6, 0), (2, 3), (8.6, 63, 0)), ('prong_w', (-9.6, 0), (2, 3), (-8.6, 63, 0))):
        m.bone(name, 'shaft', list(pv))
        block(m, name, cx, 63, cz, w, 12, d, 'drifter_cannon')
        block(m, name, cx, 75, cz, w - 0.6, 1.6, d - 0.6, 'lantern')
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
    """The Wandering Eye as the mod draws it (its eye cube, its shell and its wire ring, at full size; the entity scales it down), made a Seeker by a cream
    brow plate over the lid, a lantern on a short antenna and a cream chin plate. Nothing else: the Eye is already right."""
    m = atlas.Model('seeker_drone', 128)
    m.painter = 'paint_hunt'
    m.bone('drone', None, [0, 0, 0])
    m.bone('body', 'drone', [0, 10, 0])
    block(m, 'body', 0, 5, 0, 10, 10, 5, 'eye_eye')
    m.bone('ring1', 'body', [0, 10, 0])
    block(m, 'ring1', 0, 8.5, 0, 20, 3, 20, 'eye_ring')
    m.bone('ring2', 'body', [0, 10, 0])
    block(m, 'ring2', 0, 1.5, 0, 10, 3, 10, 'eye_shell')
    m.bone('brow', 'body', [0, 15, 2])
    block(m, 'brow', 0, 15, 0, 12, 2, 8, 'drifter_head')
    m.bone('chin', 'body', [0, 5, 2])
    block(m, 'chin', 0, 3.4, 0, 8, 1.6, 6, 'drifter_head')
    m.bone('ant', 'body', [0, 17, 1])
    block(m, 'ant', 0, 17, 1.4, 1.2, 4, 1.2, 'drifter_cannon')
    block(m, 'ant', 0, 21, 1.4, 2.4, 2.4, 2.4, 'lantern')
    return m


def drone_anims():
    T = math.tau
    idle = {'loop': True, 'animation_length': 2.0, 'bones': {
        'drone': {'position': _cyc(2.0, 8, lambda p: [0, _r(0.8 * math.sin(p * T)), 0])},
        'ring1': {'rotation': _cyc(2.0, 8, lambda p: [0, _r(p * 360), 0])},
        'ring2': {'rotation': _cyc(2.0, 8, lambda p: [0, _r(-p * 360), 0])},
        'ant': {'rotation': _cyc(2.0, 8, lambda p: [_r(7 * math.sin(p * T)), 0, _r(5 * math.sin(p * T + 1))])}}}
    move = {'loop': True, 'animation_length': 0.8, 'bones': {
        'body': {'rotation': _cyc(0.8, 8, lambda p: [14, 0, _r(4 * math.sin(p * T))])},
        'ring1': {'rotation': _cyc(0.8, 8, lambda p: [0, _r(p * 720), 0])},
        'ring2': {'rotation': _cyc(0.8, 8, lambda p: [0, _r(-p * 720), 0])},
        'ant': {'rotation': _cyc(0.8, 8, lambda p: [_r(-14 + 5 * math.sin(p * T)), 0, 0])}}}
    scan = {'animation_length': 3.0, 'bones': {
        'ring1': {'rotation': _kf([(0, [0, 0, 0]), (3.0, [0, 1440, 0])]),
                  'scale': _kf([(0, [1, 1, 1]), (0.5, [1.2, 1, 1.2]), (2.6, [1.2, 1, 1.2]), (3.0, [1, 1, 1])])},
        'ring2': {'rotation': _kf([(0, [0, 0, 0]), (3.0, [0, -1440, 0])]),
                  'scale': _kf([(0, [1, 1, 1]), (0.5, [1.5, 1, 1.5]), (2.6, [1.5, 1, 1.5]), (3.0, [1, 1, 1])])},
        'brow': {'rotation': _kf([(0, [0, 0, 0]), (0.5, [-35, 0, 0]), (2.6, [-35, 0, 0]), (3.0, [0, 0, 0])])},
        'chin': {'rotation': _kf([(0, [0, 0, 0]), (0.5, [25, 0, 0]), (2.6, [25, 0, 0]), (3.0, [0, 0, 0])])},
        'body': {'scale': _kf([(0, [1, 1, 1]), (2.6, [1.12, 1.12, 1.12]), (3.0, [1, 1, 1])])}}}
    death = {'animation_length': 1.0, 'bones': {
        'drone': {'position': _kf([(0, [0, 0, 0]), (1.0, [0, -9, 0])]), 'rotation': _kf([(0, [0, 0, 0]), (1.0, [60, 0, 90])])},
        'ring1': {'scale': _kf([(0, [1, 1, 1]), (0.8, [0.01, 0.01, 0.01])])},
        'ring2': {'scale': _kf([(0, [1, 1, 1]), (0.8, [0.01, 0.01, 0.01])])},
        'brow': {'rotation': _kf([(0, [0, 0, 0]), (0.4, [-55, 0, 0])])}}}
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
