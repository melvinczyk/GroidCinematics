#!/usr/bin/env python3
"""Look at pack mobs in Blockbench (MCP plugin on :3000, tools/bb_mcp.py): each GeckoLib/Bedrock model opened with its texture and shot from a
three-quarter view, all on one contact sheet with its animation names under it. For choosing Delve foes by how they look
(docs/delve/ENCOUNTERS.md), not for editing.

  python tools/bb_peek.py <out.png> <jar>::<geo path>::<texture path>[::<animation path>] [...]

Paths are inside the jar. The jar is read, never run; its geo and texture go to a scratch folder Blockbench reads by path.
"""
import json, os, re, sys, tempfile, zipfile
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bb_mcp
from PIL import Image, ImageDraw

TMP = os.path.join(tempfile.gettempdir(), 'bb_peek')


def bounds(geo):
    """The model's box in model units, from its cubes (rotations ignored: near enough to frame a shot)."""
    lo, hi = [1e9] * 3, [-1e9] * 3
    for g in geo.get('minecraft:geometry', []):
        for b in g.get('bones', []):
            for cu in b.get('cubes', []):
                o, sz = cu.get('origin', [0, 0, 0]), cu.get('size', [0, 0, 0])
                for i in range(3):
                    lo[i] = min(lo[i], o[i]); hi[i] = max(hi[i], o[i] + sz[i])
    return (lo, hi) if lo[0] < 1e9 else ([-8, 0, -8], [8, 32, 8])


def shot(jar, geo, tex, anim=None):
    os.makedirs(TMP, exist_ok=True)
    os.environ['SHOT'] = 'peek_scratch'                                    # create_texture returns a preview image too
    z = zipfile.ZipFile(jar)
    stem = os.path.basename(geo).split('.')[0]
    g = os.path.join(TMP, stem + '.geo.json'); open(g, 'wb').write(z.read(geo))
    t = os.path.join(TMP, stem + '.png'); open(t, 'wb').write(z.read(tex))
    names = []
    if anim:
        try: names = [n.split('.')[-1] for n in json.loads(z.read(anim)).get('animations', {})]
        except Exception: pass
    bb_mcp.tool('create_project', {'name': stem, 'format': 'bedrock'})
    bb_mcp.tool('from_geo_json', {'geojson': g})
    bb_mcp.tool('create_texture', {'name': stem, 'data': t})
    bb_mcp.tool('delete_offscreen_view', {'id': 'peek'})
    bb_mcp.tool('create_offscreen_view', {'id': 'peek', 'width': 400, 'height': 400, 'copy_view': 'none'})
    os.environ['SHOT'] = 'peek_' + stem
    lo, hi = bounds(json.loads(z.read(geo)))
    c = [(a + b) / 2 for a, b in zip(lo, hi)]
    r_ = max(b - a for a, b in zip(lo, hi)) * 1.25 + 8
    r = bb_mcp.tool('set_camera_angle', {'view': 'peek', 'position': [c[0] - r_ * 0.8, c[1] + r_ * 0.5, c[2] - r_ * 0.8], 'target': c, 'projection': 'perspective', 'fov': 45})
    m = re.search(r'IMAGE (\S+)', r)
    return (m.group(1) if m else None), stem, names


if __name__ == '__main__':
    out, specs = sys.argv[1], sys.argv[2:]
    cells = []
    for s in specs:
        p = s.split('::')
        try: cells.append(shot(*p))
        except Exception as e: print('failed', s, e)
    W, cols = 300, 4
    rows = max(1, (len(cells) + cols - 1) // cols)
    sheet = Image.new('RGB', (cols * W, rows * (W + 34)), (36, 36, 40)); d = ImageDraw.Draw(sheet)
    for i, (img, stem, names) in enumerate(cells):
        x, y = i % cols * W, i // cols * (W + 34)
        if img and os.path.exists(img):
            im = Image.open(img).convert('RGBA'); im.thumbnail((W, W)); sheet.paste(im, (x, y), im)
        d.text((x + 4, y + W), stem, fill=(255, 230, 120))
        d.text((x + 4, y + W + 14), ','.join(names)[:48], fill=(200, 200, 200))
    sheet.save(out); print(out, len(cells))
