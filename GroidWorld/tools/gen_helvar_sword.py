#!/usr/bin/env python3
"""Helvar's own sword cut out of his model, for his fight's phantom blades and lance (client/PhantomSword draws it in soul-light).

Reads Block Factory's Bosses' knight_boss.geo.json from libs/ and keeps only the sword (bone sword6 and the bones it hangs from, their own
cubes dropped), so it keeps his geometry and UVs and is drawn with his own texture (block_factorys_bosses:textures/entity/knight_boss.png).
Writes src/main/resources/assets/groidcinematics/geo/fx/helvar_sword.geo.json.

  python tools/gen_helvar_sword.py            write the model
  python tools/gen_helvar_sword.py preview    also open it in Blockbench (MCP plugin on :3000) and save tools/.cache/helvar_sword.png
"""
import json
import os
import sys
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
JAR = os.path.join(ROOT, '..', 'libs', 'block_factorys_bosses-2.1.2.jar')
GEO = 'assets/block_factorys_bosses/geo/entity/knight_boss.geo.json'
TEX = 'assets/block_factorys_bosses/textures/entity/knight_boss.png'
OUT = os.path.join(ROOT, 'src/main/resources/assets/groidcinematics/geo/fx/helvar_sword.geo.json')
BLADE = 'sword6'


def cut():
    with zipfile.ZipFile(JAR) as z:
        src = json.loads(z.read(GEO))
    g = src['minecraft:geometry'][0]
    by = {b['name']: b for b in g['bones']}
    chain = []
    n = BLADE
    while n:
        chain.append(n)
        n = by[n].get('parent')
    bones = []
    for name in reversed(chain):
        b = dict(by[name])
        if name != BLADE:
            b.pop('cubes', None)
        bones.append(b)
    out = {'format_version': src.get('format_version', '1.12.0'), 'minecraft:geometry': [{
        'description': dict(g['description'], identifier='geometry.helvar_sword'), 'bones': bones}]}
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, 'w') as f:
        json.dump(out, f, indent=1)
    print(OUT, len(by[BLADE].get('cubes', [])), 'cubes, bones', [b['name'] for b in bones])


def preview():
    sys.path.insert(0, os.path.join(ROOT, 'tools'))
    import bb_mcp
    import bb_helvar
    bb_helvar.extract()
    print(bb_mcp.tool('create_project', {'name': 'helvar_sword', 'format': 'geckolib_model'}).splitlines()[0])
    bb_mcp.tool('from_geo_json', {'geojson': OUT.replace('\\', '/')})
    png = os.path.join(bb_helvar.CACHE, TEX).replace('\\', '/')
    bb_mcp.tool('create_texture', {'name': 'knight_boss.png', 'data': png, 'width': 320, 'height': 320})
    bb_helvar.ev('Texture.all.forEach(t => t.use_as_default = true); Canvas.updateAll(); true')
    vid = bb_helvar.view('sword_view', 640, 360)
    im = bb_helvar.shot(vid, [260, 46, -40], [26, 46, -42])
    path = os.path.join(ROOT, 'tools', '.cache', 'helvar_sword.png')
    im.save(path)
    print(path)


if __name__ == '__main__':
    cut()
    if len(sys.argv) > 1 and sys.argv[1] == 'preview':
        preview()
