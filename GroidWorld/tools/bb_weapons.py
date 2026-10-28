#!/usr/bin/env python3
"""A boss weapon's model in Blockbench (MCP plugin live on :3000; tools/bb_mcp.py client), rendered from a few sides as a contact
sheet, beside a player-sized figure for scale, so the model can be judged without the game.

  python tools/bb_weapons.py helvar [soul] <out.png>

The geo is ours (gen_weapons.py); the texture is read from the boss's jar in libs/.
"""
import io
import json
import os
import sys
import zipfile

from PIL import Image, ImageDraw

import bb_mcp
from bb_helvar import ev, view

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'groidcinematics')
CACHE = os.path.join(ROOT, 'tools', '.cache', 'weapons').replace('\\', '/')
WEAPONS = {
    'helvar': ('geo/weapon/helvar_sword.geo.json', 'block_factorys_bosses', 'assets/block_factorys_bosses/textures/entity/knight_boss.png'),
    'helvar_soul': ('geo/weapon/helvar_sword.geo.json', 'block_factorys_bosses', 'assets/block_factorys_bosses/textures/entity/knight_boss_phase2.png'),
}
# a player, 1.8 blocks (28.8 units), standing beside the grip, for scale (the game scales the sword: SCALE env, default 0.38)
STEVE = [{'name': 'steve', 'from': [10, -18, -2], 'to': [18, 10.8, 2]}]


def texture(jar_prefix, path):
    libs = os.path.join(ROOT, '..', 'libs')
    jar = sorted(f for f in os.listdir(libs) if f.startswith(jar_prefix) and f.endswith('.jar'))[-1]
    out = os.path.join(CACHE, os.path.basename(path))
    os.makedirs(CACHE, exist_ok=True)
    open(out, 'wb').write(zipfile.ZipFile(os.path.join(libs, jar)).read(path))
    return out.replace('\\', '/')


def open_weapon(name):
    geo, jar_prefix, tex = WEAPONS[name]
    ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    bb_mcp.tool('create_project', {'name': name, 'format': 'geckolib_model'})
    bb_mcp.tool('from_geo_json', {'geojson': os.path.join(RES, geo).replace('\\', '/')})
    png = texture(jar_prefix, tex)
    w, h = Image.open(png).size
    bb_mcp.tool('create_texture', {'name': os.path.basename(png), 'data': png, 'width': w, 'height': h})
    ev('Texture.all.forEach(t => t.use_as_default = true); Canvas.updateAll(); true')
    scale = float(os.environ.get('SCALE', '0.38'))
    # the game draws it scaled; here the figure is scaled the other way
    s = 1 / scale
    ev('new Cube({name: "steve", from: [%f, %f, -2], to: [%f, %f, 2], color: 2}).addTo().init(); Canvas.updateAll(); true'
       % (12 * s, -14 * s, 20 * s, 14.8 * s))


def shot(vid, pos, target):
    out = bb_mcp.tool('set_camera_angle', {'view': vid, 'position': pos, 'target': target, 'projection': 'perspective'})
    for line in out.splitlines():
        if line.startswith('IMAGE '):
            return Image.open(line[6:]).convert('RGBA')
    raise RuntimeError('no image: ' + out[:300])


if __name__ == '__main__':
    os.environ.setdefault('BB_SID', os.path.join(os.environ.get('TEMP', '/tmp'), 'bb_mcp.sid'))
    os.environ.setdefault('BB_SHOTS', os.path.join(os.environ.get('TEMP', '/tmp'), 'bb_shots'))
    bb_mcp.SID_FILE = os.environ['BB_SID']
    bb_mcp.SHOTS = os.environ['BB_SHOTS']
    name, out = sys.argv[1], sys.argv[-1]
    if len(sys.argv) > 3 and sys.argv[2] == 'soul':
        name += '_soul'
    open_weapon(name)
    vid = view('weapon_view', 360, 520)
    mid = float(os.environ.get('MID', '40'))
    d = float(os.environ.get('DIST', '200'))
    cams = [(f'{n}', c) for n, c in (('front', [0, mid, -d]), ('side', [d, mid, 0]), ('3/4', [d * 0.7, mid + 30, -d * 0.7]), ('up', [0.1, mid + d, 0]))]
    tiles = [(n, shot(vid, c, [0, mid, 0])) for n, c in cams]
    tw, th = tiles[0][1].size
    im = Image.new('RGBA', (tw * len(tiles), th), (24, 24, 28, 255))
    dr = ImageDraw.Draw(im)
    for i, (label, t) in enumerate(tiles):
        im.alpha_composite(t, (i * tw, 0))
        dr.text((i * tw + 6, 4), label, fill=(255, 210, 90, 255))
    im.save(out)
    print(out)
