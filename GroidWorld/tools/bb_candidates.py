#!/usr/bin/env python3
"""Renders candidate mobs from third-party jars in Blockbench (MCP plugin live on :3000) for the memory-boss shortlist.

  python tools/bb_candidates.py gf <rigdir> <texdir> <out_dir> <name>[:<texture>] ...   Godforged: baked quad rigs (<name>.geo.json) as meshes
  python tools/bb_candidates.py geo <geo.json> <texture.png> <out.png>                  a Bedrock geometry file

Output per mob: <out>/<name>.png (front 3/4, side, back 3/4 on one row). Pure thinking tool: nothing here ends up in the mod.
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import bb_mcp  # noqa: E402
import bb_kotm  # noqa: E402
from PIL import Image  # noqa: E402

ev = bb_kotm.ev


def reset(name):
    ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    bb_mcp.tool('create_project', {'name': name, 'format': 'free'})


def add_texture(tex):
    w, h = Image.open(tex).size
    bb_mcp.tool('create_texture', {'name': os.path.basename(tex), 'data': tex, 'width': w, 'height': h})
    ev('Texture.all.forEach(t => t.use_as_default = true); true')


def load_quads(geo, tex):
    g = json.load(open(geo))
    tw, th = g['tex']
    verts, faces = {}, []
    for qi, q in enumerate(g['quads']):
        ids = []
        uv = {}
        for k in range(4):
            x, y, z, u, v = q[3 + 5 * k:8 + 5 * k]
            vid = 'v%d_%d' % (qi, k)
            verts[vid] = [x, y, z]
            ids.append(vid)
            uv[vid] = [u * tw, v * th]
        faces.append((ids, uv))
    reset(os.path.basename(geo))
    ev('Project.texture_width = %d; Project.texture_height = %d; true' % (tw, th))
    add_texture(tex)
    js = 'var m = new Mesh({name: "m", vertices: %s}); m.addTo(); m.init(); var T = Texture.all[0];' % json.dumps(verts)
    js += 'var F = %s; var ids = Object.keys(m.vertices);' % json.dumps(faces)
    js += 'F.forEach(f => { var vm = {}; for (var i = 0; i < 4; i++) vm[f[0][i]] = [f[1][f[0][i]][0], f[1][f[0][i]][1]];'
    js += ' var face = new MeshFace(m, {vertices: f[0], uv: vm, texture: T.uuid}); m.addFaces(face); });'
    js += 'Canvas.updateAll(); Object.keys(m.faces).length'
    ev(js)


def box():
    return json.loads(json.loads(ev("""var b = new THREE.Box3(); Mesh.all.concat(Cube.all).forEach(c => { if (c.mesh) b.expandByObject(c.mesh); });
JSON.stringify([[b.min.x, b.min.y, b.min.z], [b.max.x, b.max.y, b.max.z]])""")))


def render(out):
    vid = bb_kotm.view(w=int(os.environ.get('W', 420)), h=int(os.environ.get('H', 420)))
    ext = json.loads(json.dumps(box()))
    os.environ.setdefault('VIEW', '0.8,0.35,-1;1,0.2,0;-0.8,0.35,1')
    cs, mid = bb_kotm.cams(ext)
    tiles = [(l, bb_kotm.shot(vid, c, mid)) for l, c in zip(('back', 'side', 'front'), cs)]
    bb_kotm.save_tiles(out, tiles, 3)


if __name__ == '__main__':
    mode = sys.argv[1]
    if mode == 'gf':
        rig, texd, outd = sys.argv[2:5]
        os.makedirs(outd, exist_ok=True)
        for spec in sys.argv[5:]:
            name, _, tex = spec.partition(':')
            tex = tex or name
            load_quads(os.path.join(rig, name + '.geo.json'), os.path.join(texd, name, tex + '.png'))
            render(os.path.join(outd, spec.replace(':', '__') + '.png'))
    elif mode == 'geo':
        geo, tex, out = sys.argv[2:5]
        bb_kotm.paths = lambda m: (geo, '', tex)
        bb_kotm.open_model('x/x', anims=False)
        render(out)
