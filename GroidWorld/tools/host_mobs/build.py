#!/usr/bin/env python3
"""Helvar's host mobs: build their models, textures and animations, and look at them in Blockbench.

  python3 tools/host_mobs/build.py                    # write geo/texture/glowmask/animations for every mob into the mod's assets
  python3 tools/host_mobs/build.py view <mob> [<anim>:<t> ...] [--out sheet.png]
                                                       # open it in Blockbench (MCP on :3000) and render a contact sheet
Only the Beast is left here (the GeckoLib soldiers are build2.py's): withered_beast is Legendary Monsters' Withered Abomination,
retextured here (beast.py) and viewed with tools/host_mobs/abomination.py. Needs the pack jars in libs/ (Jaden's Nether Expansion, Block Factory's Bosses)
to paint from. Never closes a Blockbench project it did not open (theirs start "host_").
"""
import glob
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, HERE)
sys.path.insert(0, os.path.join(ROOT, 'tools'))

import paint  # noqa: E402

ASSETS = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'groidcinematics')
GEO, TEX, ANIM = (os.path.join(ASSETS, d, 'entity', 'host') for d in ('geo', 'textures', 'animations'))


def mobs():
    # the Wither Steed and the old Soul Clerk were replaced by build2.py's mobs (Helvar's castle soldiers); only the Beast is left here
    return {}


def sources():
    jar = lambda pat: glob.glob(os.path.join(ROOT, '..', 'libs', pat))[0]
    return paint.Sources(jar('Jadens-Nether-Expansion-*.jar'), jar('block_factorys_bosses-*.jar'))


def write(names=None):
    S = sources()
    if not names or 'withered_beast' in names:
        import beast
        beast.build(glob.glob(os.path.join(ROOT, '..', 'libs', 'legendarymonsters-*.jar'))[0], S, TEX)
        print('withered_beast: Withered Abomination retextured')
    for name, (model, anim) in mobs().items():
        if names and name not in names:
            continue
        m = model()
        m.write(S, GEO, TEX)
        os.makedirs(ANIM, exist_ok=True)
        with open(os.path.join(ANIM, name + '.animation.json'), 'w') as f:
            json.dump(anim(), f, indent=1)
        n = sum(len(b.cubes) for b in m.bones)
        print('%s: %d bones, %d cubes, texture %dx%d' % (name, len(m.bones), n, m.width, m.height))


# ---------------------------------------------------------------- Blockbench

def ev(js):
    import bb_mcp
    out = bb_mcp.tool('risky_eval', {'code': js})
    if out.startswith('[isError]') or out.startswith('ERROR'):
        raise RuntimeError(out[:800])
    return out


def open_in_bb(name):
    import bb_mcp
    ev('ModelProject.all.slice().forEach(p => { if (p.name && p.name.startsWith("host_")) { try { p.close(true); } catch (e) {} } }); true')
    bb_mcp.tool('create_project', {'name': 'host_' + name, 'format': 'geckolib_model'})
    print(bb_mcp.tool('from_geo_json', {'geojson': os.path.join(GEO, name + '.geo.json')})[:200])
    ev('var t = new Texture({name: %s}).fromPath(%s).add(false); t.use_as_default = true; Canvas.updateAll(); true'
       % (json.dumps(name + '.png'), json.dumps(os.path.join(TEX, name + '.png'))))
    p = os.path.join(ANIM, name + '.animation.json')
    ev('Animator.loadFile({path: %s, content: require("fs").readFileSync(%s, "utf8")}); Animation.all.length' % (json.dumps(p), json.dumps(p)))


def pose(anim, t):
    if anim == 'rest':
        ev('Animation.all.forEach(a => a.playing = false); Animator.showDefaultPose(); true')
        return
    ev('Animation.all.forEach(a => { a.playing = false; }); var a = Animation.all.find(a => a.name.endsWith(%s)); '
       'if (!a) throw "no animation " + %s; a.select(); Timeline.setTime(%f); Animator.preview(); true'
       % (json.dumps('.' + anim), json.dumps(anim), t))


def sheet(name, specs, out, cams=None, mid=20, w=int(os.environ.get("W", 380)), h=int(os.environ.get("W", 380))):
    import bb_mcp
    from PIL import Image, ImageDraw
    open_in_bb(name)
    vid = 'host_view'
    try:
        bb_mcp.tool('delete_offscreen_view', {'id': vid})
    except Exception:
        pass
    bb_mcp.tool('create_offscreen_view', {'id': vid, 'width': w, 'height': h, 'antialias': False, 'copy_view': 'none'})
    cams = cams or [[-70, 45, -70], [80, 30, 0], [0, 35, 85]]
    tiles = []
    for spec in specs or ['rest:0']:
        anim, t = spec.rsplit(':', 1)
        pose(anim, float(t))
        for cam in cams:
            os.environ['SHOT'] = 'host_tmp'
            r = bb_mcp.tool('set_camera_angle', {'view': vid, 'position': cam, 'target': [0, mid, 0], 'projection': 'perspective', 'fov': 40})
            img = [l[6:] for l in r.splitlines() if l.startswith('IMAGE ')]
            if not img:
                raise RuntimeError(r[:300])
            tiles.append(('%s %s' % (anim, t), Image.open(img[0]).convert('RGBA')))
    cols = int(os.environ.get("COLS", len(cams)))
    im = Image.new('RGBA', (w * cols, h * ((len(tiles) + cols - 1) // cols)), (30, 30, 34, 255))
    d = ImageDraw.Draw(im)
    for i, (label, t) in enumerate(tiles):
        x, y = (i % cols) * w, (i // cols) * h
        im.alpha_composite(t.resize((w, h)), (x, y))
        d.text((x + 6, y + 4), label, fill=(255, 210, 90, 255))
    im.save(out)
    print(out)


if __name__ == '__main__':
    args = sys.argv[1:]
    if args and args[0] == 'view':
        name, rest = args[1], args[2:]
        out = '/tmp/host_%s.png' % name
        if '--out' in rest:
            i = rest.index('--out')
            out = rest[i + 1]
            rest = rest[:i] + rest[i + 2:]
        cams = json.loads(os.environ['CAMS']) if os.environ.get('CAMS') else None
        write([name])
        sheet(name, rest, out, cams, float(os.environ.get('MID', 20)))
    else:
        write(args or None)
