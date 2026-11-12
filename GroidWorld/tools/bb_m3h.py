#!/usr/bin/env python3
"""The M3H monsters in Blockbench (MCP on :3000), through tools/bb_kotm.py's renderer: their GeckoLib model, texture and animations from GroidWorld's
resources (geo/m3h, animations/m3h, textures/m3h/entities), opened with Blockbench's own codecs so poses read as the game plays them.

  python3 tools/bb_m3h.py strip <out.png> <model> <anim> [frames]        one animation, frames evenly through it, from the side
  python3 tools/bb_m3h.py sheet <out.png> <model> <anim>:<t> [...]       a frame of each, from two sides
  python3 tools/bb_m3h.py list <model>                                     the animations in its file

<model> as under geo/m3h, e.g. arzurosremaster.
"""
import json
import os
import sys

import bb_kotm

RES = bb_kotm.RES
TEX = {'arzurosremaster': 'arzurosremastertexture', 'bariothremaster': 'bariothremastertexture', 'basariosremaster': 'basariosremastertexture',
       'bulldrome': 'bulldromeremastertexture', 'nargacugaremaster': 'nargacugatextureremaster', 'plesiothremaster': 'plesiothremastertexture',
       'poporemaster': 'popotexture', 'rhenokaikaremaster': 'rhenokaikaremastertexture', 'tetsucabraremaster': 'tetsucabraremastertexture',
       'uragaanremaster': 'uragaanremastertexture', 'zamtriosremaster': 'zamtriosremastertexture', 'bullfangoremaster': 'bullfangotexture'}


def paths(model):
    return (os.path.join(RES, 'geo', 'm3h', model + '.geo.json'), os.path.join(RES, 'animations', 'm3h', model + '.animation.json'),
            os.path.join(RES, 'textures', 'm3h', 'entities', TEX.get(model, model) + '.png'))


bb_kotm.paths = paths

if __name__ == '__main__':
    cmd = sys.argv[1]
    if cmd == 'list':
        print(' '.join(json.load(open(paths(sys.argv[2])[1]))['animations']))
    elif cmd == 'strip':
        bb_kotm.strip(sys.argv[2], sys.argv[3], sys.argv[4], int(sys.argv[5]) if len(sys.argv) > 5 else 8)
    elif cmd == 'sheet':
        bb_kotm.sheet(sys.argv[2], sys.argv[3], sys.argv[4:])


def rows(out, model, anims, frames=6):
    """One row per animation (frames evenly through it, from the side), stacked into one sheet."""
    from PIL import Image
    import tempfile
    tiles = []
    for a in anims:
        p = os.path.join(tempfile.gettempdir(), 'bbm3h_%s_%s.png' % (model, a))
        bb_kotm.strip(p, model, a, frames)
        tiles.append(Image.open(p))
    w = max(t.width for t in tiles)
    sheet = Image.new('RGB', (w, sum(t.height for t in tiles)), (24, 24, 30))
    y = 0
    for t in tiles:
        sheet.paste(t, (0, y))
        y += t.height
    sheet.save(out)
    print(out)


if __name__ == '__main__' and sys.argv[1] == 'rows':
    rows(sys.argv[2], sys.argv[3], sys.argv[4].split(','))
