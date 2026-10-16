#!/usr/bin/env python3
"""Design poses for a boss in Blockbench without the game (MCP plugin live on :3000).

  python tools/bb_pose.py <poses.json> <out.png> [obliterator|hadean]     (default obliterator)

poses.json: {"pose name": {"bone": {"rot": [x, y, z], "pos": [x, y, z]}, ...}, ...}  (Java conventions: the same numbers the
perform/ Pose takes: rotation in degrees, position in model units, offsets from the model's rest). Each pose is rendered from the
cameras in VIEW ("x,y,z;..." model units; default front and side), MID = target height.
"""
import json
import os
import sys

from PIL import Image, ImageDraw

import bb_mcp

BOSSES = {'obliterator': 'bb_obliterator', 'hadean': 'bb_hadean'}


def main(path, out, boss='obliterator'):
    o = __import__(BOSSES[boss])
    poses = json.load(open(path))
    o.open_model([])
    for name, bones in poses.items():
        kf = {}
        for bone, v in bones.items():
            ch = {}
            if 'rot' in v:
                ch['rotation'] = [(0.0, v['rot'], 'linear')]
            if 'pos' in v:
                ch['position'] = [(0.0, v['pos'], 'linear')]
            kf[bone] = ch
        o.add_animation(name, 1.0, False, kf)
    vid = o.view(w=int(os.environ.get('W', 380)), h=int(os.environ.get('H', 380)))
    cams = [[float(x) for x in v.split(',')] for v in os.environ.get('VIEW', '0,70,-330;330,70,-60').split(';')]
    tgt = [0, float(os.environ.get('MID', '60')), 0]
    tiles = []
    for name in poses:
        o.pose(name, 0.0)
        for cam in cams:
            tiles.append((name, o.shot(vid, cam, tgt)))
    tw, th = tiles[0][1].size
    cols = int(os.environ.get('COLS', len(cams) * 2))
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
    main(*sys.argv[1:4])
