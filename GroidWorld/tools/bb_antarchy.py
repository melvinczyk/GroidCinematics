#!/usr/bin/env python3
"""The Antarchy bosses and their attack props in Blockbench (MCP plugin live on :3000): tools/bb_kotm.py's sheets and strips with Antarchy's paths.

  python3 tools/bb_antarchy.py sheet <out.png> <model> <clip>:<t> [...]      model: kraken, king, queen, or prop/<name> (tools/gen_antarchy_fx.py)
  python3 tools/bb_antarchy.py strip <out.png> <model> <clip> [frames]
  python3 tools/bb_antarchy.py bones <out.png> <model> <bone> [...]
  python3 tools/bb_antarchy.py gif <out dir> <model> <clip> [...]               one GIF per clip (FPS, CAM)

Same VIEW / ZOOM / W / H / COLS / CAM environment as bb_kotm.py.
"""
import os
import sys

import bb_kotm

RES = bb_kotm.RES
TEX = {'kraken': 'kraken', 'king': 'king/king', 'queen': 'queen/queen', 'nightmare': 'nightmare/nightmare', 'emperor_scorpion': 'emperor_scorpion/emperor_scorpion',
       'hercules_beetle': 'hercules_beetle/hercules_beetle', 'stratoshark': 'stratoshark/stratoshark'}


def paths(model):
    if model.startswith('prop/'):
        n = model[5:]
        return (os.path.join(RES, 'geo', 'antarchy', 'prop', n + '.geo.json'), os.path.join(RES, 'animations', 'antarchy', 'prop', n + '.animation.json'),
                os.path.join(RES, 'textures', 'antarchy', 'prop', n + '.png'))
    return (os.path.join(RES, 'geo', 'antarchy', model + '.geo.json'), os.path.join(RES, 'animations', 'antarchy', os.environ.get('ANIM', model) + '.animation.json'),
            os.path.join(RES, 'textures', 'antarchy', 'entity', TEX.get(model, model) + '.png'))


bb_kotm.paths = paths

if __name__ == '__main__':
    cmd, out, model = sys.argv[1], sys.argv[2], sys.argv[3]
    if cmd == 'sheet':
        bb_kotm.sheet(out, model, sys.argv[4:])
    elif cmd == 'strip':
        bb_kotm.strip(out, model, sys.argv[4], int(sys.argv[5]) if len(sys.argv) > 5 else 8)
    elif cmd == 'gif':
        bb_kotm.gif(out, model, sys.argv[4:], fps=int(os.environ.get('FPS', 12)))
    elif cmd == 'bones':
        bb_kotm.bones(out, model, sys.argv[4:])
