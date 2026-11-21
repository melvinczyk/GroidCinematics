#!/usr/bin/env python3
"""The ported beasts (M3H, Unnamed Monster) in Blockbench, through tools/bb_kotm.py's viewer (MCP plugin live on :3000):

  python tools/bb_beast.py hits <out.png> <fam>/<model>              every g_* clip (tools/gen_beast_anims.py) at its wind-up and its hit
  python tools/bb_beast.py strip <out.png> <fam>/<model> <clip> [n]  one clip, n frames from the side
  python tools/bb_beast.py sheet <out.png> <fam>/<model> <clip>:<t> ...

<fam>/<model> as under geo/ (um/zinogre, m3h/arzurosremaster); a g_ clip may be named short (g_claw_r).
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import bb_kotm  # noqa: E402

RES = bb_kotm.RES
TEX = {'um/zinogre': 'zinogre', 'm3h/arzurosremaster': 'arzurosremastertexture', 'm3h/bariothremaster': 'bariothremastertexture',
       'm3h/basariosremaster': 'basariosremastertexture', 'm3h/nargacugaremaster': 'nargacugatextureremaster', 'm3h/khezuremaster': 'khezuremastertexture', 'm3h/blangongaremaster': 'blangongaremastertexture', 'm3h/plesiothremaster': 'plesiothremastertexture',
       'm3h/rhenokaikaremaster': 'rhenokaikaremastertexture', 'm3h/tetsucabraremaster': 'tetsucabraremastertexture', 'm3h/uragaanremaster': 'uragaanremastertexture',
       'm3h/zamtriosremaster': 'zamtriosremastertexture'}
# template: (wind-up, hit) in authored seconds
TIMES = {'g_claw_l': (0.55, 0.78), 'g_claw_r': (0.55, 0.78), 'g_bite_low': (0.42, 0.68), 'g_headbutt': (0.5, 0.75), 'g_kick_l': (0.5, 0.72),
         'g_kick_r': (0.5, 0.72), 'g_tail_l': (0.45, 0.9), 'g_tail_r': (0.45, 0.9), 'g_hip_l': (0.45, 0.72), 'g_hip_r': (0.45, 0.72),
         'g_stomp': (0.66, 0.86), 'g_rear_slam': (0.8, 1.02), 'g_spin': (0.35, 0.8), 'g_pounce': (0.6, 1.0), 'g_hop_l': (0.28, 0.5), 'g_hop_r': (0.28, 0.5)}


def paths(model):
    fam, name = model.rsplit('/', 1)
    geo = os.path.join(RES, 'geo', fam, name + '.geo.json')
    anim = os.path.join(RES, 'animations', fam, name + '.animation.json')
    tex = os.path.join(RES, 'textures', fam, 'entities', TEX.get(model, name) + '.png')
    return geo, anim, tex


bb_kotm.paths = paths


def full(model, clip):
    fam, name = model.rsplit('/', 1)
    return 'animation.%s.%s' % (name, clip) if fam == 'um' and clip.startswith('g_') else clip


def main():
    cmd, out, model = sys.argv[1], sys.argv[2], sys.argv[3]
    if cmd == 'hits':
        specs = []
        for clip, (w, h) in TIMES.items():
            specs += ['%s:%s' % (full(model, clip), w), '%s:%s' % (full(model, clip), h)]
        os.environ.setdefault('VIEW', '0.9,0.3,0.9')
        os.environ.setdefault('COLS', '8')
        bb_kotm.sheet(out, model, specs)
    elif cmd == 'strip':
        bb_kotm.strip(out, model, full(model, sys.argv[4]), int(sys.argv[5]) if len(sys.argv) > 5 else 8)
    else:
        bb_kotm.sheet(out, model, [full(model, s.rsplit(':', 1)[0]) + ':' + s.rsplit(':', 1)[1] for s in sys.argv[4:]])


if __name__ == '__main__':
    main()
