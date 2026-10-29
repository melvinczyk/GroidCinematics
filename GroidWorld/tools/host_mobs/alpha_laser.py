"""The Annihilation Alpha's eye lasers: two red beams, one from each eye, with a spinning emitter lens round each eye and a flare where they hit.

The code places the origin at the midpoint between the Alpha's eyes, turns the model's forward axis (-Z) along the aim, stretches the beams by
scaling beam_left/beam_right on Z (each beam is exactly one block long, z 0 to -16, so a Z scale of N is N blocks) and moves `impact` to the hit.

  root            pivot 0,0,0
    emitter_left  pivot +5.75,0,0   a square lens frame, a smaller frame turned 45 degrees inside it and a hot lens, facing forward
    emitter_right pivot -5.75,0,0
    beam_left     pivot +5.75,0,0   hot core (0.8 px) in a translucent sheath (2.4 px) in a faint glow (3.8 px), z 0 to -16
    beam_right    pivot -5.75,0,0
    impact        pivot 0,0,-16     a hot core, a starburst facing the beam (two planes, one turned 45), two side planes and a shock ring

Animations (loops; they never key the beams' Z scale or the impact's position, the code owns those):
  animation.alpha_laser.charge  1.5 s  rings spin up and pulse, beams thin (about 0.3) and flicker, the impact a small flickering spark
  animation.alpha_laser.fire    0.5 s  rings spin fast, beams full width throbbing 0.9 to 1.15, the impact spins and pulses

Front is -Z, one block = 16 px. Writes (into src/main/resources/assets/groidcinematics):
  geo/entity/hunt/alpha_laser.geo.json   animations/entity/hunt/alpha_laser.animation.json
  textures/entity/hunt/alpha_laser.png and alpha_laser_glowmask.png (every painted texel glows)

    python tools/host_mobs/alpha_laser.py
"""
import json
import math
import os

from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'src', 'main', 'resources', 'assets', 'groidcinematics')
NAME = 'alpha_laser'
TW = 64
EYE = 5.75          # each eye's distance from the midpoint, px
LEN = 16            # one block

# the Alpha's eyes (hunt_alpha.png): 250,45,45 / 209,5,5 / 168,4,4
DEEP = (138, 0, 0)
RED = (200, 6, 6)
BRIGHT = (255, 42, 26)
HOT = (255, 110, 84)
CORE = (255, 208, 200)


# ---------------------------------------------------------------------------------------------------------------- texture

def mix(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))


def paint():
    im = Image.new('RGBA', (TW, TW), (0, 0, 0, 0))
    px = im.load()

    def rect(x0, y0, w, h, fn):
        for y in range(h):
            for x in range(w):
                px[x0 + x, y0 + y] = fn(x, y, w, h)

    def across(x, w):                       # 0 at the edges, 1 in the middle of a strip
        return 1 - abs((x + 0.5) / w * 2 - 1)

    # beam strips: shaded across the width, flat along the length (the code stretches them on Z)
    rect(0, 0, 4, 16, lambda x, y, w, h: mix(HOT, CORE, across(x, w)) + (255,))                       # core
    rect(4, 0, 8, 16, lambda x, y, w, h: mix(DEEP, BRIGHT, across(x, w) ** 0.7) + (int(105 + 95 * across(x, w)),))   # sheath
    rect(12, 0, 8, 16, lambda x, y, w, h: mix(DEEP, RED, across(x, w)) + (int(28 + 52 * across(x, w)),))              # outer glow
    rect(20, 0, 4, 4, lambda x, y, w, h: BRIGHT + (200,))                                              # sheath caps
    rect(24, 0, 4, 4, lambda x, y, w, h: RED + (80,))                                                  # glow caps
    rect(28, 0, 2, 2, lambda x, y, w, h: CORE + (255,))                                                # core caps

    # emitter: frame faces (front bright with a hot inner edge, sides red, back deep), inner frame, lens
    rect(0, 16, 8, 2, lambda x, y, w, h: (HOT if y == 1 else BRIGHT) + (255,))
    rect(0, 18, 8, 2, lambda x, y, w, h: RED + (255,))
    rect(0, 20, 8, 2, lambda x, y, w, h: DEEP + (255,))
    rect(8, 16, 8, 2, lambda x, y, w, h: (BRIGHT if y == 1 else RED) + (255,))
    rect(8, 18, 8, 2, lambda x, y, w, h: mix(DEEP, RED, 0.5) + (255,))

    def lens(x, y, w, h):
        r = math.hypot(x + 0.5 - w / 2, y + 0.5 - h / 2) / (w / 2)
        return mix(CORE, BRIGHT, min(1, r * 1.1)) + (255,)
    rect(16, 16, 4, 4, lens)

    # impact: a starburst (bright middle, four long rays, soft falloff) and a shock ring
    def burst(x, y, w, h):
        dx, dy = x + 0.5 - w / 2, y + 0.5 - h / 2
        r = math.hypot(dx, dy) / (w / 2)
        ray = max(0.0, 1 - min(abs(dx), abs(dy)) / 1.6) * max(0.0, 1 - r)
        a = max(0.0, 1 - r) ** 1.6 + ray * 0.9
        if a <= 0.02:
            return (0, 0, 0, 0)
        c = mix(BRIGHT, CORE, max(0.0, 1 - r * 2.6)) if r < 0.38 else mix(DEEP, BRIGHT, min(1.0, a * 1.4))
        return c + (int(min(255, 40 + 230 * a)),)
    rect(32, 0, 16, 16, burst)

    def shock(x, y, w, h):
        r = math.hypot(x + 0.5 - w / 2, y + 0.5 - h / 2) / (w / 2)
        a = max(0.0, 1 - abs(r - 0.78) / 0.2)
        return (mix(RED, HOT, a) + (int(170 * a),)) if a > 0.05 else (0, 0, 0, 0)
    rect(48, 0, 16, 16, shock)
    rect(32, 16, 4, 4, lens)                                                                           # impact core

    glow = Image.new('RGBA', (TW, TW), (0, 0, 0, 0))
    gp = glow.load()
    for y in range(TW):
        for x in range(TW):
            r, g, b, a = px[x, y]
            if a:
                k = a / 255                    # opaque, but a translucent texel glows only as much as it shows
                gp[x, y] = (int(r * k), int(g * k), int(b * k), 255)
    return im, glow


# ---------------------------------------------------------------------------------------------------------------- geometry

def face(u, v, w, h):
    return {'uv': [u, v], 'uv_size': [w, h]}


def cube(origin, size, faces, rotation=None, pivot=None):
    c = {'origin': [round(o, 4) for o in origin], 'size': [round(s, 4) for s in size], 'uv': faces}
    if rotation:
        c['rotation'] = rotation
        c['pivot'] = pivot
    return c


def beam(x, w, side, cap):
    """A beam layer w px square round the eye at x, z 0 to -16; `side` the strip on its four long faces, `cap` its two ends."""
    s = face(*side)
    return cube([x - w / 2, -w / 2, -LEN], [w, w, LEN], {'north': face(*cap), 'south': face(*cap), 'east': s, 'west': s, 'up': s, 'down': s})


def frame(x, z, outer, bar, depth, front, side, back, rot=None):
    """A square ring of four bars facing forward round (x, 0), front face at z - depth."""
    out = []
    h = outer / 2
    for (ox, oy, sw, sh) in ((-h, h - bar, outer, bar), (-h, -h, outer, bar), (-h, -h + bar, bar, outer - 2 * bar), (h - bar, -h + bar, bar, outer - 2 * bar)):
        sd = face(*side)
        out.append(cube([x + ox, oy, z - depth], [sw, sh, depth],
                         {'north': face(*front), 'south': face(*back), 'east': sd, 'west': sd, 'up': sd, 'down': sd},
                         [0, 0, rot] if rot else None, [x, 0, z] if rot else None))
    return out


def geo():
    bones = [{'name': 'root', 'pivot': [0, 0, 0]}]
    for name, x in (('left', EYE), ('right', -EYE)):
        cubes = frame(x, -0.2, 4.6, 0.8, 0.6, (0, 16, 8, 2), (0, 18, 8, 2), (0, 20, 8, 2))
        cubes += frame(x, -0.5, 3.0, 0.6, 0.5, (8, 16, 8, 2), (8, 18, 8, 2), (8, 18, 8, 2), rot=45)
        lens = face(16, 16, 4, 4)
        cubes.append(cube([x - 0.9, -0.9, -0.9], [1.8, 1.8, 0.6], {'north': lens, 'south': lens, 'east': lens, 'west': lens, 'up': lens, 'down': lens}))
        bones.append({'name': 'emitter_' + name, 'parent': 'root', 'pivot': [x, 0, 0], 'cubes': cubes})
    for name, x in (('left', EYE), ('right', -EYE)):
        bones.append({'name': 'beam_' + name, 'parent': 'root', 'pivot': [x, 0, 0], 'cubes': [
            beam(x, 0.8, (0, 0, 4, 16), (28, 0, 2, 2)),
            beam(x, 2.4, (4, 0, 8, 16), (20, 0, 4, 4)),
            beam(x, 3.8, (12, 0, 8, 16), (24, 0, 4, 4)),
        ]})
    z = -LEN
    star, ring, hot = face(32, 0, 16, 16), face(48, 0, 16, 16), face(32, 16, 4, 4)
    bones.append({'name': 'impact', 'parent': 'root', 'pivot': [0, 0, z], 'cubes': [
        cube([-1.25, -1.25, z - 1.25], [2.5, 2.5, 2.5], {d: hot for d in ('north', 'south', 'east', 'west', 'up', 'down')}),
        cube([-5.5, -5.5, z], [11, 11, 0], {'north': star, 'south': star}),
        cube([-4.5, -4.5, z + 0.3], [9, 9, 0], {'north': star, 'south': star}, [0, 0, 45], [0, 0, z]),
        cube([-5, 0, z - 5], [10, 0, 10], {'up': star, 'down': star}),
        cube([0, -5, z - 5], [0, 10, 10], {'east': star, 'west': star}),
        cube([-6.5, -6.5, z + 0.8], [13, 13, 0], {'north': ring, 'south': ring}),
    ]})
    return {'format_version': '1.12.0', 'minecraft:geometry': [{
        'description': {'identifier': 'geometry.' + NAME, 'texture_width': TW, 'texture_height': TW,
                        'visible_bounds_width': 4, 'visible_bounds_height': 2, 'visible_bounds_offset': [0, 0, 0]},
        'bones': bones}]}


# ---------------------------------------------------------------------------------------------------------------- animations

def _kf(frames):
    return {('%g' % round(t, 4)): [round(c, 3) for c in v] for t, v in frames}


def spin(times_degs, sign):
    return _kf([(t, [0, 0, sign * d]) for t, d in times_degs])


def uniform(times_vals):
    return _kf([(t, [v, v, v]) for t, v in times_vals])


def thin(times_vals):
    """X/Y scale on a beam; Z stays 1 (the code sets it after the animation)."""
    return _kf([(t, [v, v, 1]) for t, v in times_vals])


def anims():
    # charge: the rings wind up (slow then fast) and swell twice; the beams are thin, guttering threads; the impact a small spark
    L = 1.5
    wind = [(0, 0), (0.25, 20), (0.5, 60), (0.75, 120), (1.0, 195), (1.25, 275), (1.5, 360)]
    swell = [(0, 0.9), (0.375, 1.2), (0.75, 0.95), (1.125, 1.3), (1.5, 0.9)]
    flick = [0.3, 0.42, 0.22, 0.36, 0.18, 0.4, 0.26, 0.45, 0.2, 0.34, 0.24, 0.44, 0.3]
    flick_r = [0.3, 0.24, 0.4, 0.2, 0.38, 0.28, 0.44, 0.22, 0.36, 0.18, 0.42, 0.26, 0.3]
    step = L / (len(flick) - 1)
    charge = {'loop': True, 'animation_length': L, 'bones': {
        'emitter_left': {'rotation': spin(wind, 1), 'scale': uniform(swell)},
        'emitter_right': {'rotation': spin(wind, -1), 'scale': uniform(swell)},
        'beam_left': {'scale': thin([(i * step, v) for i, v in enumerate(flick)])},
        'beam_right': {'scale': thin([(i * step, v) for i, v in enumerate(flick_r)])},
        'impact': {'rotation': spin([(0, 0), (0.75, 90), (1.5, 180)], 1),
                   'scale': uniform([(0, 0.3), (0.25, 0.45), (0.5, 0.25), (0.75, 0.5), (1.0, 0.3), (1.25, 0.55), (1.5, 0.3)])},
    }}
    # fire: the rings spin a full turn every half second; the beams throb at full width; the impact turns and pulses
    L = 0.5
    turn = [(L * i / 8, 360 * i / 8) for i in range(9)]
    throb = [1.0, 1.15, 0.92, 1.1, 0.9, 1.14, 0.95, 1.12, 1.0]
    throb_r = [1.0, 0.92, 1.13, 0.9, 1.12, 0.94, 1.15, 0.91, 1.0]
    tstep = L / (len(throb) - 1)
    fire = {'loop': True, 'animation_length': L, 'bones': {
        'emitter_left': {'rotation': spin(turn, 1), 'scale': uniform([(0, 1.0), (0.125, 1.12), (0.25, 1.0), (0.375, 1.12), (0.5, 1.0)])},
        'emitter_right': {'rotation': spin(turn, -1), 'scale': uniform([(0, 1.12), (0.125, 1.0), (0.25, 1.12), (0.375, 1.0), (0.5, 1.12)])},
        'beam_left': {'scale': thin([(i * tstep, v) for i, v in enumerate(throb)])},
        'beam_right': {'scale': thin([(i * tstep, v) for i, v in enumerate(throb_r)])},
        'impact': {'rotation': spin([(L * i / 4, -90 * i) for i in range(5)], 1),
                   'scale': uniform([(0, 1.0), (0.0625, 1.25), (0.125, 0.88), (0.1875, 1.2), (0.25, 0.95),
                                     (0.3125, 1.28), (0.375, 0.9), (0.4375, 1.18), (0.5, 1.0)])},
    }}
    return {'animation.%s.charge' % NAME: charge, 'animation.%s.fire' % NAME: fire}


def main():
    def out(*p):
        path = os.path.join(ROOT, *p)
        os.makedirs(os.path.dirname(path), exist_ok=True)
        return path
    with open(out('geo', 'entity', 'hunt', NAME + '.geo.json'), 'w') as f:
        json.dump(geo(), f, separators=(',', ':'))
    with open(out('animations', 'entity', 'hunt', NAME + '.animation.json'), 'w') as f:
        json.dump({'format_version': '1.8.0', 'animations': anims()}, f, indent=1)
    im, glow = paint()
    im.save(out('textures', 'entity', 'hunt', NAME + '.png'))
    glow.save(out('textures', 'entity', 'hunt', NAME + '_glowmask.png'))
    n = sum(len(b.get('cubes', [])) for b in geo()['minecraft:geometry'][0]['bones'])
    print(NAME, n, 'cubes')


if __name__ == '__main__':
    main()
