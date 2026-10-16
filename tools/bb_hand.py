#!/usr/bin/env python3
"""Any GeckoLib body (GEO, TEX, ANIM env: file paths) in Blockbench (MCP plugin live on :3000), rendered as a contact sheet, for the Open Hand's bodies and the
Cult of Azazel's own (unpacked from libs/cultofazazelforge-*.jar) so a body can be judged without the game.

  GEO=... TEX=... [ANIM=...] python3 tools/bb_hand.py sheet <out.png> rest:0 [walk:0.4 ...]
View: VIEW env "x,y,z;x,y,z" (cameras, model units; default side and front-quarter), MID = target height, COLS.
"""
import json
import os
import sys
import time

from PIL import Image, ImageDraw

import bb_helvar as h
import bb_mcp

GEO, TEX, ANIM = os.environ['GEO'], os.environ['TEX'], os.environ.get('ANIM')
NAME = os.path.basename(GEO).split('.')[0]


def open_body():
    h.ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    bb_mcp.tool('create_project', {'name': NAME, 'format': 'geckolib_model'})
    bb_mcp.tool('from_geo_json', {'geojson': GEO})
    w, hh = Image.open(TEX).size
    bb_mcp.tool('create_texture', {'name': NAME + '.png', 'data': TEX, 'width': w, 'height': hh})
    h.ev('Texture.all.forEach(t => t.use_as_default = true); Canvas.updateAll(); true')
    if ANIM:
        print('animations', h.load_file(ANIM))


def sheet(out, specs):
    open_body()
    vid = h.view('hand_view', int(os.environ.get('W', 420)), int(os.environ.get('H', 420)))
    cams = [[float(x) for x in v.split(',')] for v in os.environ.get('VIEW', '0,24,90;70,30,-70').split(';')]
    bb_mcp.tool('set_mode', {'mode_id': 'animate'})
    tgt = [0, float(os.environ.get('MID', '16')), 0]
    tiles = []
    for spec in specs:
        name, t = spec.rsplit(':', 1)
        if name == 'rest':
            h.ev('Animator.showDefaultPose(); true')
        else:
            h.ev('var a = Animation.all.find(a => a.name == %s || a.name.endsWith("." + %s)); if (!a) throw "no animation"; if (Animation.selected !== a) a.select(); '
                 'Timeline.setTime(%f); Animator.preview(); true' % (json.dumps(name), json.dumps(name), float(t)))
            time.sleep(0.3)
        for cam in cams:
            tiles.append(('%s %s %ss' % (NAME, name, t), h.shot(vid, cam, tgt)))
    tw, th = tiles[0][1].size
    cols = int(os.environ.get('COLS', min(len(tiles), 4)))
    im = Image.new('RGBA', (tw * cols, th * ((len(tiles) + cols - 1) // cols)), (24, 24, 28, 255))
    d = ImageDraw.Draw(im)
    for i, (label, t) in enumerate(tiles):
        x, y = (i % cols) * tw, (i // cols) * th
        im.alpha_composite(t, (x, y))
        d.text((x + 6, y + 4), label, fill=(255, 210, 90, 255))
    im.save(out)
    print(out)


if __name__ == '__main__':
    os.environ.setdefault('BB_SID', '/tmp/bb_mcp.sid')
    os.environ.setdefault('BB_SHOTS', '/tmp/bb_shots')
    bb_mcp.SID_FILE = os.environ['BB_SID']
    bb_mcp.SHOTS = os.environ['BB_SHOTS']
    if sys.argv[1] == 'sheet':
        sheet(sys.argv[2], sys.argv[3:])
