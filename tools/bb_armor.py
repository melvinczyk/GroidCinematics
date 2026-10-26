#!/usr/bin/env python3
"""Armor sets / bosses in Blockbench (MCP plugin on :3000), rendered as contact sheets for review.

  python tools/bb_armor.py armor <set> <out.png>        our armor geo + texture (+glow layered if present) from assets/
  python tools/bb_armor.py boss <geo> <tex> <out.png>   any geo/texture pair (paths, or jar:<jar>!<entry>)
Views: VIEW="x,y,z;x,y,z" cameras (default front, 3/4, back); MID target height.
"""
import json
import os
import sys
import zipfile

from PIL import Image, ImageDraw

import bb_mcp

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'GroidWorld/src/main/resources/assets/groidcinematics')
TMP = os.path.join(os.environ.get('TEMP', '/tmp'), 'bb_armor').replace(chr(92), '/')
os.makedirs(TMP, exist_ok=True)
bb_mcp.SID_FILE = os.path.join(TMP, 'sid')
bb_mcp.SHOTS = TMP


def ev(js):
    out = bb_mcp.tool('risky_eval', {'code': js})
    if out.startswith('[isError]') or out.startswith('ERROR'):
        raise RuntimeError(out[:800])
    return out


def resolve(p):
    if p.startswith('jar:'):
        jar, entry = p[4:].split('!')
        out = os.path.join(TMP, os.path.basename(entry)).replace(chr(92), '/')
        with zipfile.ZipFile(os.path.join(ROOT, 'libs', jar)) as z:
            open(out, 'wb').write(z.read(entry))
        return out
    return os.path.abspath(p).replace(chr(92), '/')


def open_model(geo, tex, name='m'):
    # only this script's own scratch project is closed: anything else open in Blockbench is the user's work
    ev('ModelProject.all.filter(p => p.name == "bb_armor_tmp").forEach(p => { try { p.close(true); } catch (e) {} }); true')
    bb_mcp.tool('create_project', {'name': 'bb_armor_tmp', 'format': 'geckolib_model'})
    bb_mcp.tool('from_geo_json', {'geojson': geo})
    w, h = Image.open(tex).size
    bb_mcp.tool('create_texture', {'name': os.path.basename(tex), 'data': tex, 'width': w, 'height': h})
    ev('Texture.all.forEach(t => t.use_as_default = true); Canvas.updateAll(); true')


def view(vid, w, h):
    try:
        bb_mcp.tool('delete_offscreen_view', {'id': vid})
    except Exception:
        pass
    bb_mcp.tool('create_offscreen_view', {'id': vid, 'width': w, 'height': h, 'antialias': False, 'copy_view': 'none'})


def shot(vid, pos, tgt):
    out = bb_mcp.tool('set_camera_angle', {'view': vid, 'position': pos, 'target': tgt, 'projection': 'perspective'})
    for line in out.splitlines():
        if line.startswith('IMAGE '):
            return Image.open(line[6:]).convert('RGBA')
    raise RuntimeError('no image: ' + out[:300])


def sheet(geo, tex, out):
    open_model(geo, tex)
    view('av', 460, 600)
    cams = [[float(x) for x in v.split(',')] for v in os.environ.get('VIEW', '0,30,-90;70,35,-70;0,30,90;-90,25,0').split(';')]
    tgt = [0, float(os.environ.get('MID', '16')), 0]
    if os.environ.get('ANIM'):  # ANIM="<animation file>:<clip>:<t>"
        path, clip, t = os.environ['ANIM'].rsplit(':', 2)
        ev('Animator.loadFile({path: %s, content: require("fs").readFileSync(%s, "utf8")}); var a = Animation.all.find(a => a.name == %s); '
           'a.select(); Timeline.setTime(%s); Animator.preview(); true' % (json.dumps(path), json.dumps(path), json.dumps(clip), t))
    tiles = [shot('av', c, tgt) for c in cams]
    tw, th = tiles[0].size
    im = Image.new('RGBA', (tw * len(tiles), th), tuple(int(v) for v in os.environ.get('BG', '30,30,36').split(',')) + (255,))
    for i, t in enumerate(tiles):
        im.alpha_composite(t, (i * tw, 0))
    im.save(out)
    print(out)


if __name__ == '__main__':
    if sys.argv[1] == 'armor':
        s = sys.argv[2]
        sheet(f'{RES}/geo/armor/{s}.geo.json'.replace(chr(92), '/'), f'{RES}/textures/models/armor/{s}.png'.replace(chr(92), '/'), sys.argv[3])
    else:
        sheet(resolve(sys.argv[2]), resolve(sys.argv[3]), sys.argv[4])
