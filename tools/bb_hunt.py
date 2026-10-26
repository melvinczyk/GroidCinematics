#!/usr/bin/env python3
"""The Hunt mobs (MOB=sky_lance|seeker_drone) in Blockbench (MCP plugin live on :3000), rendered as contact sheets so its rig and animations can be judged
without the game (the same geo, texture and animation files the mod ships).

  python3 tools/bb_hound.py sheet <out.png> <anim>:<t> [<anim>:<t> ...]    e.g. rest:0 animation.soul_hound.walk:0.15
  python3 tools/bb_hound.py list
View: VIEW env "x,y,z;x,y,z" (cameras, model units; default side and front-quarter), MID = target height, COLS.
"""
import json
import os
import sys
import time

from PIL import Image, ImageDraw

import bb_helvar as h
import bb_mcp

ROOT = h.ROOT
RES = os.path.join(ROOT, 'GroidWorld/src/main/resources/assets/groidcinematics').replace('\\', '/')
MOB = os.environ.get('MOB', 'sky_lance')
GEO = RES + '/geo/entity/hunt/%s.geo.json' % MOB
TEX = RES + '/textures/entity/hunt/%s.png' % MOB
ANIM = os.environ.get('ANIM') or (RES + '/animations/entity/hunt/%s.animation.json' % MOB)


def open_hound():
    h.ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    bb_mcp.tool('create_project', {'name': MOB, 'format': 'geckolib_model'})
    bb_mcp.tool('from_geo_json', {'geojson': GEO})
    w, hh = Image.open(TEX).size
    bb_mcp.tool('create_texture', {'name': MOB + '.png', 'data': TEX, 'width': w, 'height': hh})
    h.ev('Texture.all.forEach(t => t.use_as_default = true); Canvas.updateAll(); true')
    print('animations', h.load_file(ANIM))


def rest():
    h.ev('Animation.all.forEach(a => { a.playing = false; }); Animator.preview(); true')


def sheet(out, specs):
    open_hound()
    if os.environ.get('HIDE'):       # e.g. HIDE='^(fr|hr)_' shows only the near (left) legs from the +x side
        h.ev('Group.all.forEach(g => { if (new RegExp(%s).test(g.name)) { g.visibility = false; g.children.forEach(c => { c.visibility = false; }); } }); Canvas.updateVisibility(); true'
             % json.dumps(os.environ['HIDE']))
    vid = h.view('hound_view', int(os.environ.get('W', 520)), int(os.environ.get('H', 420)))
    cams = [[float(x) for x in v.split(',')] for v in os.environ.get('VIEW', '130,22,0;-70,26,-95').split(';')]
    bb_mcp.tool('set_mode', {'mode_id': 'animate'})       # after the view exists: creating it drops Blockbench back to Edit
    tgt = [0, float(os.environ.get('MID', '18')), 0]
    tiles = []
    for spec in specs:
        name, t = spec.rsplit(':', 1)
        if name == 'rest':
            h.ev('Animator.showDefaultPose(); true')
        else:
            # selecting the animation that is already selected resets it, so only select a different one
            h.ev('var a = Animation.all.find(a => a.name == %s); if (!a) throw "no animation"; if (Animation.selected !== a) a.select(); '
                 'Timeline.setTime(%f); Animator.preview(); true' % (json.dumps(name), float(t)))
            time.sleep(0.3)
        for cam in cams:
            tiles.append(('%s %ss' % (name.replace('animation.' + MOB + '.', ''), t), h.shot(vid, cam, tgt)))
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
    elif sys.argv[1] == 'list':
        open_hound()
        print(h.ev('Animation.all.map(a => a.name + " " + a.length).join("\\n")'))
