#!/usr/bin/env python3
"""Delve miniboss variants in Blockbench (docs/MOB_ART.md; models: tools/variant_models.py). Same pipeline as tools/bb_dwemer.py: build the
geometry and hand-painted texture on disk, import into Blockbench one project at a time, render, close.

  python3 tools/bb_variants.py host <geo.json> <texture.png> <out.png>     four views of a host as it ships (study it first)
  python3 tools/bb_variants.py sheet <id> <out.png>                        four views of a variant
  python3 tools/bb_variants.py sheets <out_dir> [id ...]                   every variant (or those named), one sheet each, Blockbench closed between
"""
import json
import os
import sys
import time

from PIL import Image

import bb_mcp
import bb_dwemer as D

TMP = os.environ.get('VARIANT_TMP', '/tmp/bb_variants')
os.makedirs(TMP, exist_ok=True)


def bounds(gp):
    g = json.load(open(gp))['minecraft:geometry'][0]
    lo, hi = [1e9] * 3, [-1e9] * 3
    for b in g['bones']:
        for c in b.get('cubes', []):
            for k in range(3):
                lo[k] = min(lo[k], c['origin'][k])
                hi[k] = max(hi[k], c['origin'][k] + c['size'][k])
    return lo, hi


def load_files(name, gp, tp):
    D.ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    bb_mcp.tool('create_project', {'name': name, 'format': 'geckolib_model'})
    bb_mcp.tool('from_geo_json', {'geojson': gp})
    time.sleep(0.5)
    w, h = Image.open(tp).size
    bb_mcp.tool('create_texture', {'name': name + '.png', 'data': tp, 'width': w, 'height': h})
    D.ev('Project.texture_width = %d; Project.texture_height = %d; Texture.all.forEach(t => { t.use_as_default = true; }); '
         'Cube.all.forEach(c => c.applyTexture(Texture.all[0], true)); Canvas.updateAll(); true' % (w, h))


def four(name, gp, tp, out, face=-1):
    load_files(name, gp, tp)
    lo, hi = bounds(gp)
    mid = (lo[1] + hi[1]) / 2
    d = max(hi[1] - lo[1], hi[0] - lo[0], hi[2] - lo[2]) * float(os.environ.get('ZOOM', 1.35)) + 6
    cs = [(0, mid + 0.1 * d, face * d * 1.05), (0.75 * d, mid + 0.3 * d, face * 0.75 * d), (-d * 1.05, mid + 0.15 * d, 0),
          (-0.6 * d, mid + 0.45 * d, -face * 0.8 * d)]
    D.view('dw', int(os.environ.get('TILE', 380)), int(os.environ.get('TILE', 380)))
    tiles = []
    for c in cs:
        tiles.append(('', D.shot(list(c), [0, mid, 0])))
        time.sleep(0.3)
    D.grid(tiles, int(os.environ.get('COLS', 2)), out, name)
    D.close()


def main():
    cmd = sys.argv[1]
    if cmd == 'host':
        gp, tp, out = sys.argv[2:5]
        four(os.path.basename(gp).split('.')[0], gp, tp, out)
    elif cmd in ('sheet', 'sheets'):
        import variant_models as V
        if cmd == 'sheet':
            ids, outs = [sys.argv[2]], [sys.argv[3]]
        else:
            ids = sys.argv[3:] or list(V.MODELS)
            outs = [os.path.join(sys.argv[2], i + '.png') for i in ids]
        for vid, out in zip(ids, outs):
            b = V.MODELS[vid]()
            gp, tp = b.finish(vid, TMP)
            bad = V.asymmetric(b)
            print(vid, 'symmetric' if not bad else 'ASYMMETRIC %s' % bad[:4])
            four(vid, gp, tp, out, b.face)
            time.sleep(1.0)


if __name__ == '__main__':
    main()
