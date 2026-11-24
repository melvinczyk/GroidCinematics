#!/usr/bin/env python3
"""Do the parts of a KOTM mob stay joined through a clip? (Blockbench MCP live on :3000; tools/bb_kotm.py loads the model.)

  python tools/bb_joints.py <sub>/<model> <clip> [fps] [pair pair ...]     pair = parentBone:childBone, default: every bone and its parent

For every frame of the clip it poses the model in Blockbench and measures, for each parent/child pair of bones, the gap between the two bones' cubes (the smallest
distance between their world boxes, in model units; 0 when they touch or overlap). A gap that grows past TOL (default 3) is a part detaching from its neighbour
(two siblings rotated about different pivots, a root-level bone that did not follow its body): prints each pair's worst gap, and the frames where it is over.
Added after Titanoserpant's first Undertow tore its body in half while the frame-by-frame review missed it (2026-11-24): run this on every new clip.
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bb_kotm
from bb_kotm import ev, open_model, paths


def main():
    os.environ.setdefault('BB_SID', '/tmp/bb_mcp.sid')
    os.environ.setdefault('BB_SHOTS', '/tmp/bb_shots')
    bb_kotm.bb_mcp.SID_FILE = os.environ['BB_SID']
    bb_kotm.bb_mcp.SHOTS = os.environ['BB_SHOTS']
    model, clip = sys.argv[1], sys.argv[2]
    fps = int(sys.argv[3]) if len(sys.argv) > 3 and sys.argv[3].isdigit() else 10
    pairs = [a for a in sys.argv[3:] if ':' in a]
    tol = float(os.environ.get('TOL', 3))
    geo, anim, tex = paths(model)
    g = json.load(open(geo))['minecraft:geometry'][0]['bones']
    if not pairs:
        have = {b['name'] for b in g if b.get('cubes')}
        parent = {b['name']: b.get('parent') for b in g}
        for b in g:
            p = b.get('parent')
            while p and p not in have:        # a bone with no cubes: its nearest ancestor that has some
                p = parent.get(p)
            if b['name'] in have and p:
                pairs.append('%s:%s' % (p, b['name']))
    open_model(model, anims=[clip])
    measure = """var pairs = %s, res = {};
function box(n) { var g = Group.all.find(g => g.name == n), b = new THREE.Box3(); if (!g) return b;
  (function w(g0) { g0.children.forEach(c => { if (c instanceof Cube && c.mesh) { c.mesh.updateWorldMatrix(true, false); b.expandByObject(c.mesh); } else if (c.children) w(c); }); })(g); return b; }
function gap(x, y) { if (x.isEmpty() || y.isEmpty()) return 0; var dx = Math.max(0, x.min.x - y.max.x, y.min.x - x.max.x), dy = Math.max(0, x.min.y - y.max.y, y.min.y - x.max.y), dz = Math.max(0, x.min.z - y.max.z, y.min.z - x.max.z); return Math.sqrt(dx*dx+dy*dy+dz*dz); }
pairs.forEach(p => { var ab = p.split(':'); res[p] = +gap(box(ab[0]), box(ab[1])).toFixed(1); });
JSON.stringify(res)""" % json.dumps(pairs)
    length = float(json.loads(ev('var a = Animation.all.find(a => a.name == %s); a ? a.length : -1' % json.dumps(clip))))
    res = {}
    n = max(2, int(round(length * fps)))
    import time
    for i in range(n + 1):
        t = round(min(length, i / fps), 3)
        bb_kotm.pose(clip, t)
        time.sleep(0.15)                      # the meshes update on Blockbench's next frame
        row = json.loads(json.loads(ev(measure)))
        for p, gp in row.items():
            res.setdefault(p, []).append([t, gp])
    bad = 0
    for p, rows in res.items():
        rest = rows[0][1]
        worst = max(rows, key=lambda r: r[1])
        over = [r[0] for r in rows if r[1] > rest + tol]
        flag = '  DETACHES at ' + ', '.join('%.1fs' % t for t in over[:8]) if over else ''
        bad += bool(over)
        print('%-28s rest %4.1f  worst %5.1f at %.1fs%s' % (p, rest, worst[1], worst[0], flag))
    print('%d of %d joints detach (gap more than %.0f over rest)' % (bad, len(res), tol))
    return bad


if __name__ == '__main__':
    sys.exit(1 if main() else 0)
