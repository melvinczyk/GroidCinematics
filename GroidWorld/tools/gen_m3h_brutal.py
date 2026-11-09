#!/usr/bin/env python3
"""The M3H monsters' brutal moves' animations (docs/proposals/M3H_BRUTAL_ATTACKS.md): each one composed on its own rig from pieces of that monster's own
animations (its strikes, leaps, roars, re-timed and chained) plus new poses laid over them (a burrow sinks the root, Zamtrios swells, a grab hunches the body).
Written into the monster's animation file as brutal_<move>; then m3h/root_motion.json is rebuilt, so lunges and dives walk the entity (M3hRootMotion).

  python tools/gen_m3h_brutal.py          (from GroidWorld/; after tools/port_m3h.py --assets, which copies the originals back)

Resampled at 20 Hz with the originals' easings, so a piece keeps its timing feel. Check them in Blockbench (MCP on :3000) or with -Pautoshot=m3hall.
"""
import json
import math
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ANIM = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics', 'animations', 'm3h')
RATE = 20

# ---- easing -----------------------------------------------------------------------------------------------------------------------------------


def _ease(name, t):
    if not name or name == 'linear':
        return t
    kind = name.replace('easeInOut', 'io:').replace('easeIn', 'i:').replace('easeOut', 'o:')
    mode, fn = kind.split(':', 1)
    c1 = 1.70158

    def base(x):     # the "in" shape
        return {'Sine': 1 - math.cos(x * math.pi / 2), 'Quad': x * x, 'Cubic': x ** 3, 'Quart': x ** 4, 'Quint': x ** 5,
                'Expo': 0 if x == 0 else 2 ** (10 * x - 10), 'Circ': 1 - math.sqrt(max(0, 1 - x * x)),
                'Back': (c1 + 1) * x ** 3 - c1 * x * x}.get(fn, x)
    if mode == 'i':
        return base(t)
    if mode == 'o':
        return 1 - base(1 - t)
    return base(2 * t) / 2 if t < 0.5 else 1 - base(2 - 2 * t) / 2


def _keys(track):
    """A channel as sorted (time, [x, y, z], easing into this key)."""
    if isinstance(track, dict) and 'vector' in track:     # a fixed value written as {"vector": [...]}
        track = track['vector']
    if isinstance(track, list):
        return [(0.0, [float(v) if not isinstance(v, str) else 0.0 for v in track], None)]
    out = []
    for t, v in track.items():
        e = None
        if isinstance(v, dict):
            e = v.get('easing')
            v = v.get('post', v.get('vector', v.get('pre')))
            if isinstance(v, dict):
                v = v.get('vector')
        if isinstance(v, list):
            out.append((float(t), [float(c) if not isinstance(c, str) else 0.0 for c in v], e))
    return sorted(out, key=lambda k: k[0])


def _at(keys, t, default):
    if not keys:
        return default
    if t <= keys[0][0]:
        return keys[0][1]
    if t >= keys[-1][0]:
        return keys[-1][1]
    for a, b in zip(keys, keys[1:]):
        if a[0] <= t <= b[0]:
            f = (t - a[0]) / (b[0] - a[0]) if b[0] > a[0] else 1
            f = _ease(b[2], f)
            return [x + (y - x) * f for x, y in zip(a[1], b[1])]
    return keys[-1][1]


# ---- composing ------------------------------------------------------------------------------------------------------------------------------------

DEFAULT = {'rotation': [0, 0, 0], 'position': [0, 0, 0], 'scale': [1, 1, 1]}


def compose(src, segments, overlays=()):
    """segments: (animation, start, end, speed); overlays: (bone, channel, [(time, [x, y, z]), ...]) added on (scale multiplied), linear between keys."""
    frames = []      # per output frame: (animation, source time)
    for anim, t0, t1, speed in segments:
        n = max(1, int(round((t1 - t0) / speed * RATE)))
        for i in range(n):
            frames.append((anim, t0 + (t1 - t0) * i / n))
    last = segments[-1]
    frames.append((last[0], last[2]))
    bones = {}
    for anim, _, _, _ in segments:
        for b, chans in src[anim].get('bones', {}).items():
            for ch in chans:
                if ch in DEFAULT:
                    bones.setdefault(b, set()).add(ch)
    for b, ch, _ in overlays:
        bones.setdefault(b, set()).add(ch)
    keyed = {(a, b, ch): _keys(src[a]['bones'][b][ch]) for a in {s[0] for s in segments} for b, chs in src[a].get('bones', {}).items() for ch in chs if ch in DEFAULT}
    out = {}
    length = (len(frames) - 1) / RATE
    for b, chans in bones.items():
        out[b] = {}
        for ch in chans:
            series = []
            for i, (a, t) in enumerate(frames):
                v = _at(keyed.get((a, b, ch)), t, DEFAULT[ch])
                for ob, och, okeys in overlays:
                    if ob == b and och == ch:
                        ov = _at([(k[0], k[1], None) for k in okeys], i / RATE, [1, 1, 1] if ch == 'scale' else [0, 0, 0])
                        v = [x * y for x, y in zip(v, ov)] if ch == 'scale' else [x + y for x, y in zip(v, ov)]
                series.append([round(c, 3) for c in v])
            keys = {}
            for i, v in enumerate(series):
                if 0 < i < len(series) - 1 and series[i - 1] == v == series[i + 1]:
                    continue
                keys['%g' % round(i / RATE, 4)] = {'vector': v}
            out[b][ch] = keys
    return {'animation_length': round(length, 4), 'bones': out}


def seg(anim, t0, t1, speed=1.0):
    return (anim, t0, t1, speed)


# ---- the moves -------------------------------------------------------------------------------------------------------------------------------------
# Per rig: name -> (segments, overlays). Times are the originals' (seconds); a blow's moment is where its procedure struck (ticks / 20).

DOWN = lambda bone, t0, t1, depth, out_t=None: (bone, 'position', [(t0, [0, 0, 0]), (t1, [0, -depth, 0])] + ([(out_t, [0, -depth, 0])] if out_t else []))

MOVES = {
    'arzurosremaster': {
        # lunge onto the player, pin and bite three times
        'brutal_grapple': ([seg('leap', 0, 1.2, 1.3), seg('arzurosattack2', 1.6, 3.2, 1.4), seg('arzurosattack2', 1.6, 3.2, 1.6), seg('arzurosattack1', 2.6, 4.0, 1.2)],
                           [('body', 'rotation', [(0, [0, 0, 0]), (0.9, [22, 0, 0]), (2.6, [22, 0, 0]), (3.4, [0, 0, 0])])]),
        # slam (honey bursts), then a flurry walking forward
        'brutal_honey': ([seg('arzurosattack3', 1.5, 3.4, 1.3), seg('arzurosattack2', 1.8, 3.4, 1.7), seg('arzurosattack2', 1.8, 3.4, 1.9), seg('arzurosattack1', 2.7, 3.8, 1.5)],
                         [('arzurosremaster', 'position', [(0, [0, 0, 0]), (1.4, [0, 0, 0]), (3.0, [0, 0, 64]), (3.6, [0, 0, 64]), (4.0, [0, 0, 0])])]),
        # rears, tears up the ground and hurls it
        'brutal_hurl': ([seg('arzurosroar', 0.2, 1.4, 1.2), seg('arzurosattack3', 1.0, 3.6, 1.1)],
                        [('rightarm', 'rotation', [(0, [0, 0, 0]), (0.8, [-40, 0, 0]), (1.6, [-150, 0, 0]), (2.2, [30, 0, 0]), (3.3, [0, 0, 0])])]),
    },
    'bariothremaster': {
        # three re-aimed pounces, the last into the spinning tail slide
        'brutal_pounce_chain': ([seg('bariothattack3', 1.6, 2.6, 1.5), seg('bariothattack3', 1.6, 2.6, 1.6), seg('bariothattack3', 1.6, 4.25, 1.4)], []),
        # rears, breathes the frost line
        'brutal_frost_wall': ([seg('bariothroar', 0.5, 1.6, 1.2), seg('bariothprojectile', 0.6, 2.5, 0.8), seg('bariothattack6', 1.0, 3.0, 1.4)],
                              [('head', 'rotation', [(0, [0, 0, 0]), (1.0, [-25, 0, 0]), (1.6, [20, -35, 0]), (2.6, [20, 35, 0]), (3.4, [0, 0, 0])])]),
        # pounce, clamp, drag, fling
        'brutal_fang_drag': ([seg('bariothattack3', 1.6, 2.4, 1.4), seg('bariothattack2', 0.4, 1.6, 0.8), seg('run', 0, 1, 0.9), seg('run', 0, 1, 0.9),
                              seg('bariothattack4', 1.6, 3.4, 1.3)],
                             [('head', 'rotation', [(0, [0, 0, 0]), (0.6, [30, 0, 0]), (3.4, [30, 0, 0]), (3.8, [-30, 0, 0]), (4.4, [0, 0, 0])])]),
    },
    'basariosremaster': {
        # three vents: the body shudders three times, then the burst
        'brutal_gas_vents': ([seg('basariosroar', 0.4, 1.8, 1.0), seg('basariosattack5', 1.4, 2.6, 1.0), seg('basariosattack5', 1.4, 2.6, 1.0), seg('basariosattack6', 1.6, 3.6, 1.2)], []),
        # sinks into the ground, waits, erupts
        'brutal_rock_ambush': ([seg('basariosattack2', 0.5, 2.0, 1.2), seg('idle', 0, 3.0, 1.0), seg('basariosattack2', 2.0, 4.0, 1.4)],
                               [DOWN('basarios', 0.4, 1.2, 70, 3.6), ('basarios', 'position', [(3.6, [0, 0, 0]), (3.9, [0, 70 + 20, 0]), (4.4, [0, 70, 0])])]),
        # the sweeping flamethrower: head swings left to right
        'brutal_flame_sweep': ([seg('basariosprojectile', 0.2, 1.6, 1.0), seg('basariosprojectile', 1.6, 2.4, 0.4), seg('basariosattack4', 3.0, 4.5, 1.2)],
                               [('neck', 'rotation', [(0, [0, 0, 0]), (1.3, [0, -55, 0]), (3.2, [0, 55, 0]), (3.7, [0, 0, 0])])]),
    },
    'nargacugaremaster': {
        # sinks low, gone; reappears behind with a slash
        'brutal_shadow_vanish': ([seg('nargaroar', 0.3, 1.0, 1.0), seg('leap', 0, 1.0, 1.4), seg('nargaattack1', 1.0, 3.0, 1.3)], []),
        # tail raised: three volleys
        'brutal_needle_barrage': ([seg('nargaattack4', 0.6, 1.9, 1.0), seg('nargaattack4', 1.5, 1.9, 0.8), seg('nargaattack4', 1.5, 1.9, 0.8), seg('nargaattack4', 1.5, 3.5, 1.2)], []),
        # four zig-zag blade dashes
        'brutal_blade_rush': ([seg('nargaattack2', 1.6, 2.6, 1.6), seg('nargaattack2', 1.6, 2.6, 1.7), seg('nargaattack2', 1.6, 2.6, 1.8), seg('nargaattack2', 1.6, 4.0, 1.5)],
                              [('nargacuga', 'rotation', [(0, [0, 0, 0]), (0.6, [0, 40, 0]), (1.2, [0, -40, 0]), (1.8, [0, 40, 0]), (2.6, [0, 0, 0])])]),
    },
    'plesiothremaster': {
        # the jet: head sweeps
        'brutal_jet_sweep': ([seg('plesiothattack6', 0.5, 2.6, 1.0), seg('plesiothattack6', 2.6, 3.0, 0.3), seg('plesiothattack6', 3.0, 5.0, 1.2)],
                             [('neck', 'rotation', [(0, [0, 0, 0]), (1.8, [0, -50, 0]), (3.4, [0, 50, 0]), (4.0, [0, 0, 0])])]),
        # left, right, left
        'brutal_hip_barrage': ([seg('plesiothattack2', 1.0, 3.2, 1.5), seg('plesiothattack2', 1.0, 3.2, 1.6), seg('plesiothattack2', 1.0, 4.75, 1.4)],
                               [('plesioth', 'rotation', [(0, [0, 0, 0]), (1.4, [0, 0, 0]), (1.5, [0, 180, 0]), (2.8, [0, 180, 0]), (2.9, [0, 0, 0])])]),
        # dives under, circles, bursts up
        'brutal_flood_dive': ([seg('plesiothattack3', 0.4, 1.4, 1.0), seg('swim', 0, 3, 1.0), seg('plesiothwildassault', 3.0, 6.0, 1.2)],
                              [DOWN('plesioth', 0.3, 1.0, 120, 3.8), ('plesioth', 'position', [(3.8, [0, 0, 0]), (4.2, [0, 120 + 60, 0]), (4.8, [0, 120, 0])])]),
    },
    'rhenokaikaremaster': {
        # the unstoppable charge, three runs
        'brutal_avalanche': ([seg('rhenokaikaattack4', 0.5, 2.0, 1.2), seg('run', 0, 1.4583, 0.8), seg('run', 0, 1.4583, 0.8), seg('run', 0, 1.4583, 0.8), seg('rhenokaikaattack4', 5.0, 6.0, 1.2)], []),
        # flicks both boulders, kicks the third
        'brutal_boulder_juggle': ([seg('rhenokaikaattack3', 1.0, 2.8, 1.3), seg('rhenokaikaattack3', 1.0, 2.8, 1.4), seg('rhenokaikaattack1', 2.0, 4.0, 1.2)], []),
        # rears and stomps: the fissures
        'brutal_quake_stomp': ([seg('rhenokaikaroar', 0.4, 1.6, 1.0), seg('rhenokaikaattack2', 1.0, 4.0, 1.0)],
                               [('rhenokaika', 'rotation', [(0, [0, 0, 0]), (1.0, [-35, 0, 0]), (1.9, [-35, 0, 0]), (2.2, [8, 0, 0]), (2.8, [0, 0, 0])])]),
    },
    'tetsucabraremaster': {
        # scoop, toss, leap after
        'brutal_forklift': ([seg('tetsucabraattack1', 1.6, 3.2, 1.4), seg('leap', 0, 2.0, 1.0), seg('tetsucabraattack2', 1.6, 3.25, 1.2)],
                            [('head', 'rotation', [(0, [0, 0, 0]), (0.8, [25, 0, 0]), (1.1, [-45, 0, 0]), (1.6, [0, 0, 0])])]),
        # digs up and throws three boulders
        'brutal_bombard': ([seg('tetsucabraattack4', 0.5, 2.6, 1.2), seg('tetsucabraattack4', 2.0, 3.0, 1.0), seg('tetsucabraattack4', 2.0, 3.0, 1.0), seg('tetsucabraattack4', 2.0, 5.0, 1.3)], []),
        # spits three globs in an arc
        'brutal_acid_mortar': ([seg('tetsucabraroar', 0.4, 1.4, 1.0), seg('tetsucabraattack2', 1.2, 2.2, 0.9), seg('tetsucabraattack2', 1.2, 2.2, 0.9), seg('tetsucabraattack2', 1.2, 3.25, 1.0)],
                               [('head', 'rotation', [(0, [0, 0, 0]), (1.0, [-30, 0, 0]), (3.6, [-30, 0, 0]), (4.2, [0, 0, 0])])]),
    },
    'uragaanremaster': {
        # rolls three times
        'brutal_juggernaut': ([seg('leap', 0, 7, 1.0)], []),
        # spits the ore
        'brutal_slag_mines': ([seg('uragaanroar', 0.4, 1.4, 1.0), seg('uragaanattack1', 1.4, 2.6, 1.0), seg('uragaanattack1', 1.4, 2.6, 1.0), seg('uragaanattack1', 1.4, 4.5, 1.2)],
                              [('head', 'rotation', [(0, [0, 0, 0]), (1.0, [-25, 0, 0]), (4.0, [-25, 0, 0]), (4.5, [0, 0, 0])])]),
        # the slam that gasses
        'brutal_sleep_slam': ([seg('uragaanattack2', 0.5, 4.25, 1.0), seg('uragaanattack1', 1.6, 4.5, 1.2)], []),
    },
    'zamtriosremaster': {
        # swells, bounces, bursts
        'brutal_puffer': ([seg('zamtriosattack5', 0.4, 1.6, 1.0), seg('zamtriosattack4', 0.2, 1.6, 0.6), seg('zamtriosattack5', 2.8, 4.5, 1.0)],
                          [('body', 'scale', [(0, [1, 1, 1]), (1.2, [1.9, 1.7, 1.9]), (3.4, [1.9, 1.7, 1.9]), (3.7, [0.9, 0.9, 0.9]), (4.2, [1, 1, 1])]),
                           ('zamtrios', 'position', [(1.2, [0, 0, 0]), (1.6, [0, 30, 0]), (2.0, [0, 0, 0]), (2.4, [0, 30, 0]), (2.8, [0, 0, 0]), (3.2, [0, 30, 0]), (3.4, [0, 0, 0])])]),
        # dives under, the fin hunts, bursts up
        'brutal_ice_shark': ([seg('zamtriosattack3', 0.4, 1.4, 1.0), seg('walk', 0, 1.6667, 0.6), seg('zamtrioswildassault', 3.0, 6.0, 1.2)],
                             [DOWN('zamtrios', 0.3, 1.0, 80, 3.8), ('zamtrios', 'position', [(3.8, [0, 0, 0]), (4.1, [0, 80 + 50, 0]), (4.7, [0, 80, 0])])]),
        # the armour bursts off and grows back
        'brutal_armour_shed': ([seg('zamtriosroar', 0.2, 1.6, 1.0), seg('zamtriosattack5', 2.4, 4.5, 1.0)],
                               [('icearmor', 'scale', [(0, [1, 1, 1]), (1.4, [1.4, 1.4, 1.4]), (1.5, [0, 0, 0]), (3.0, [0, 0, 0]), (3.6, [1, 1, 1])]),
                                ('bodyicearmor', 'scale', [(0, [1, 1, 1]), (1.4, [1.3, 1.3, 1.3]), (1.5, [0, 0, 0]), (3.0, [0, 0, 0]), (3.6, [1, 1, 1])])]),
    },
    'bulldrome': {
        'brutal_gore_chain': ([seg('walk', 0, 0.8333, 0.5), seg('attack', 0, 1, 1.0), seg('walk', 0, 0.8333, 0.5), seg('attack', 0, 1, 1.0), seg('walk', 0, 0.8333, 0.5), seg('attack', 0, 1, 1.0)], []),
    },
    'poporemaster': {
        'brutal_tusk_toss': ([seg('popoattack', 0, 1.0417, 0.6), seg('popoattack', 0, 1.0417, 1.0)],
                             [('head', 'rotation', [(0, [0, 0, 0]), (0.8, [25, 0, 0]), (1.2, [-50, 0, 0]), (2.6, [0, 0, 0])])]),
        'brutal_stampede': ([seg('walk', 0, 4, 2.0), seg('walk', 0, 4, 2.0), seg('popoattack', 0, 1.0417, 1.0)], []),
    },
}


def main():
    for rig, moves in MOVES.items():
        path = os.path.join(ANIM, rig + '.animation.json')
        data = json.load(open(path, encoding='utf8'))
        src = data['animations']
        for k in [k for k in src if k.startswith('brutal_')]:
            del src[k]
        for name, (segments, overlays) in moves.items():
            src[name] = compose(src, segments, overlays)
        with open(path, 'w', encoding='utf8') as f:
            json.dump(data, f, separators=(',', ':'))
        print(rig, ' '.join('%s:%.2fs' % (n, src[n]['animation_length']) for n in moves))
    sys.path.insert(0, HERE)
    import port_m3h
    port_m3h.root_motion(os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics'))


if __name__ == '__main__':
    main()
