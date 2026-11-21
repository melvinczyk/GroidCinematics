#!/usr/bin/env python3
"""Helvar's host, second generation: build the models, textures and animations, and look at them in Blockbench.

  python tools/host_mobs/build2.py                       # write geo / texture / glowmask / animations for every mob
  python tools/host_mobs/build2.py kept_legionary ...    # only these
  python tools/host_mobs/build2.py view <mob> [<anim>:<t> ...] [--out sheet.png]
        # open it in Blockbench (MCP on :3000) and render a contact sheet; env W (tile px), D (camera distance), MID (look-at y),
        # CAMS (json list of camera positions), COLS
  python tools/host_mobs/build2.py anim <mob>            # load it in Blockbench and leave it open (Animate tab) to scrub by hand

Geometry: kept.py (legionary, archer, standard-bearer, drummer, binder, clerk, war banner), cavalier.py, rider.py (the soul riders).
Materials are drawn by hand in paint2.py (no pack jars needed). Animations: anims2.py (GeckoLib keyframes with easings).
Never closes a Blockbench project it did not open (ours start "host2_").
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, HERE)
sys.path.insert(0, os.path.join(ROOT, 'tools'))

ASSETS = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'groidcinematics')
GEO, TEX, ANIM = (os.path.join(ASSETS, d, 'entity', 'host') for d in ('geo', 'textures', 'animations'))


MOBS = {                       # name: (geometry module.function, animation function in anims2)
    'kept_legionary': ('kept.legionary', 'legionary'),
    'kept_archer': ('kept.archer', 'archer'),
    'standard_bearer': ('kept.standard_bearer', 'standard'),
    'dirge_drummer': ('kept.dirge_drummer', 'drummer'),
    'scroll_binder': ('kept.scroll_binder', 'binder'),
    'soul_clerk': ('kept.soul_clerk', 'clerk'),
    'kept_cavalier': ('cavalier.build', 'cavalier'),
    'war_banner': ('kept.war_banner', 'banner'),
    'soul_rider': ('rider.mounted', 'soul_rider'),
    'soul_rider_knight': ('rider.knight', 'rider_knight'),
}


def resolve(name):
    import importlib
    mod, fn = MOBS[name][0].split('.')
    anims2 = importlib.import_module('anims2')
    return getattr(importlib.import_module(mod), fn), getattr(anims2, MOBS[name][1], anims2.base)


def write(names=None):
    for name in MOBS:
        if names and name not in names:
            continue
        model, anim = resolve(name)
        m = model()
        m.write(None, GEO, TEX)
        os.makedirs(ANIM, exist_ok=True)
        a = anim(m)
        with open(os.path.join(ANIM, name + '.animation.json'), 'w') as f:
            json.dump(a, f, indent=1)
        bones = getattr(m, 'bones_list', None) or m.bones
        print('%s: %d bones, texture %dx%d, %d animations' % (name, len(bones), m.width, m.height, len(a['animations'])))


# ---------------------------------------------------------------- Blockbench

def ev(js):
    import bb_mcp
    out = bb_mcp.tool('risky_eval', {'code': js})
    if out.startswith('[isError]') or out.startswith('ERROR'):
        raise RuntimeError(out[:800])
    return out


def open_in_bb(name):
    import bb_mcp
    ev('ModelProject.all.slice().forEach(p => { if (p.name && (p.name.startsWith("host2_") || p.name.startsWith("ref_") || p.name.startsWith("host_"))) '
       '{ try { p.close(true); } catch (e) {} } }); true')
    bb_mcp.tool('create_project', {'name': 'host2_' + name, 'format': 'geckolib_model'})
    r = bb_mcp.tool('from_geo_json', {'geojson': os.path.join(GEO, name + '.geo.json')})
    if r.startswith('[isError]'):
        raise RuntimeError(r[:400])
    # as a data URL read in Blockbench: it caches images by path, and a rebuilt texture keeps its name
    ev('var t = new Texture({name: %s}).fromDataURL("data:image/png;base64," + require("fs").readFileSync(%s).toString("base64")).add(false); '
       't.use_as_default = true; Canvas.updateAll(); true' % (json.dumps(name + '.png'), json.dumps(os.path.join(TEX, name + '.png'))))
    p = os.path.join(ANIM, name + '.animation.json')
    ev('Animator.loadFile({path: %s, content: require("fs").readFileSync(%s, "utf8")}); Animation.all.length' % (json.dumps(p), json.dumps(p)))


def pose(anim, t):
    if anim == 'rest':
        ev('Animation.all.forEach(a => a.playing = false); Animator.showDefaultPose(); true')
        return
    ev('Animation.all.forEach(a => { a.playing = false; }); var a = Animation.all.find(a => a.name.endsWith(%s)); '
       'if (!a) throw "no animation " + %s; a.select(); a.playing = true; Timeline.setTime(%f); Animator.preview(); a.playing = false; true'
       % (json.dumps('.' + anim), json.dumps(anim), t))


def sheet(name, specs, out, cams, mid, w):
    import bb_mcp
    from PIL import Image, ImageDraw
    open_in_bb(name)
    vid = 'host2_view'
    try:
        bb_mcp.tool('delete_offscreen_view', {'view': vid})
    except Exception:
        pass
    bb_mcp.tool('create_offscreen_view', {'id': vid, 'width': w, 'height': w, 'antialias': False, 'copy_view': 'none'})
    if any(s.split(':')[0] != 'rest' for s in specs):
        bb_mcp.tool('set_mode', {'mode_id': 'animate'})
    tiles = []
    for spec in specs or ['rest:0']:
        anim, t = spec.rsplit(':', 1)
        pose(anim, float(t))
        for cam in cams:
            r = bb_mcp.tool('set_camera_angle', {'view': vid, 'position': cam, 'target': [0, mid, 0], 'projection': 'perspective', 'fov': 40})
            img = [l[6:] for l in r.splitlines() if l.startswith('IMAGE ')]
            if not img:
                raise RuntimeError(r[:300])
            tiles.append(('%s %s' % (anim, t), Image.open(img[0]).convert('RGBA')))
    cols = int(os.environ.get('COLS', len(cams)))
    im = Image.new('RGBA', (w * cols, w * ((len(tiles) + cols - 1) // cols)), (34, 36, 40, 255))
    d = ImageDraw.Draw(im)
    for i, (label, t) in enumerate(tiles):
        x, y = (i % cols) * w, (i // cols) * w
        im.alpha_composite(t.resize((w, w)), (x, y))
        d.text((x + 6, y + 4), label, fill=(255, 210, 90, 255))
    im.save(out)
    print(out)


if __name__ == '__main__':
    args = sys.argv[1:]
    if args and args[0] in ('view', 'anim'):
        name, rest = args[1], args[2:]
        write([name])
        if args[0] == 'anim':
            open_in_bb(name)
            import bb_mcp
            bb_mcp.tool('set_mode', {'mode_id': 'animate'})
            sys.exit()
        out = os.path.join(os.environ.get('TEMP', '/tmp'), 'host2_%s.png' % name)
        if '--out' in rest:
            i = rest.index('--out')
            out = rest[i + 1]
            rest = rest[:i] + rest[i + 2:]
        D = float(os.environ.get('D', 70))
        cams = json.loads(os.environ['CAMS']) if os.environ.get('CAMS') else [[-D * 0.75, D * 0.45, -D * 0.75], [D * 1.05, D * 0.3, 0], [D * 0.5, D * 0.4, D * 0.95]]
        sheet(name, rest, out, cams, float(os.environ.get('MID', 20)), int(os.environ.get('W', 360)))
    else:
        write(args or None)
