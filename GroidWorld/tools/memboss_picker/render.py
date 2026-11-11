#!/usr/bin/env python3
"""Renders every memory-boss candidate in Blockbench (MCP plugin on :3000): idle animation if it has one, 3/4 front, one PNG per texture
candidate -> tools/.cache/memboss_picker/renders/<id>__<texture>.png.   python tools/memboss_picker/render.py [id ...]"""
import json, os, sys, time, traceback
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
os.environ.setdefault('BB_SID', os.path.join(os.environ.get('TEMP', '/tmp'), 'bb_mcp.sid'))
os.environ.setdefault('BB_SHOTS', os.path.join(os.environ.get('TEMP', '/tmp'), 'bb_shots'))
import bb_mcp
import bb_kotm
bb_mcp.SID_FILE = os.environ['BB_SID']
bb_mcp.SHOTS = os.environ['BB_SHOTS']
OUT = os.path.join(HERE, '..', '.cache', 'memboss_picker')
R = os.path.join(OUT, 'renders')
os.makedirs(R, exist_ok=True)
ev = bb_kotm.ev
os.environ.setdefault('VIEW', '0.8,0.3,-1')
os.environ.setdefault('ZOOM', '1.5')


def open_one(mid, tex):
    d = os.path.join(OUT, mid)
    geo = open(os.path.join(d, 'model.geo.json')).read()
    ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    bb_mcp.tool('create_project', {'name': mid, 'format': 'bedrock'})
    ev('Codecs.bedrock.parse(%s, %s); Canvas.updateAll(); Cube.all.length' % (geo, json.dumps(mid + '.geo.json')))
    tp = os.path.join(d, tex + '.png')
    w, h = Image.open(tp).size
    bb_mcp.tool('create_texture', {'name': tex + '.png', 'data': tp, 'width': w, 'height': h})
    ev('Texture.all.forEach(t => t.use_as_default = true); Canvas.updateAll(); true')
    bb_mcp.tool('set_mode', {'mode_id': 'animate'})
    ap = os.path.join(d, 'model.animation.json')
    if os.path.exists(ap) and not os.environ.get('NOANIM') and not mid.startswith('thunder'):
        ev('Animator.loadFile({path: %s, content: %s}); Animation.all.length' % (json.dumps(ap), json.dumps(open(ap).read())))


def idle():
    return json.loads(ev("""JSON.stringify((Animation.all.find(a => /idle/i.test(a.name)) || Animation.all[0] || {}).name || '')"""))


def render(mid, tex, vid):
    open_one(mid, tex)
    name = idle()
    bb_kotm.pose('__rest__', 0)
    ext = bb_kotm.extent()
    if name:
        bb_kotm.pose(name, 0.4)
        ext = bb_kotm.extent()
    cs, mid_pt = bb_kotm.cams(ext)
    img = bb_kotm.shot(vid, cs[0], mid_pt)
    size = [round(b - a, 1) for a, b in zip(*ext)]
    img.save(os.path.join(R, '%s__%s.png' % (mid, tex)))
    return name, size


if __name__ == '__main__':
    man = json.load(open(os.path.join(OUT, 'manifest.json')))
    only = set(sys.argv[1:])
    vid = bb_kotm.view('mb_view', 300, 300)
    meta_p = os.path.join(OUT, 'render_meta.json')
    meta = json.load(open(meta_p)) if os.path.exists(meta_p) else {}
    for m in man:
        if only and m['id'] not in only:
            continue
        for t in (m['tex'] if os.environ.get('ALLTEX') else m['tex'][:1]):
            try:
                name, size = render(m['id'], t, vid)
                meta.setdefault(m['id'], {})[t] = {'anim': name, 'size': size}
                time.sleep(float(os.environ.get('PAUSE', 3)))
                print('ok', m['id'], t, name, size, flush=True)
            except Exception as e:
                print('FAIL', m['id'], t, str(e)[:200], flush=True)
        json.dump(meta, open(meta_p, 'w'), indent=1)
