#!/usr/bin/env python3
"""The Hadean Enforcer in Blockbench (MCP plugin live on :3000; tools/bb_mcp.py client), rebuilt from Hadean Breathe's jar
(libs/hadean_breathe-0.25.5-1.20.1-forge.jar), the way bb_obliterator.py does the Obliterator: its model is Java (a LayerDefinition), its animations are Java (AnimationDefinitions), so the
classes are decompiled with ForgeFlower (from the Gradle cache), the model is opened with Blockbench's own Modded Entity parser,
and the animations are converted to Blockbench animations. Rendered as contact sheets so poses can be judged without the game.

  python3 tools/bb_obliterator.py list                                  the animations that are loaded (name, length)
  python3 tools/bb_obliterator.py sheet <out.png> <anim>:<t> [...]      e.g. spawn:0 spawn:1.5 p2:0.8
View: VIEW env "x,y,z;..." (cameras, model units); MID = target height (default 50).
Animation names: the entity's own state names (spawn, death, p2, p3, ultimate, ...).
"""
import glob
import json
import os
import re
import subprocess
import sys
import zipfile

from PIL import Image, ImageDraw

import bb_mcp

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CACHE = os.path.join(ROOT, 'tools', '.cache', 'hadean')
JAR = os.path.join(ROOT, 'libs', 'hadean_breathe-0.25.5-1.20.1-forge.jar')
PKG = 'vzling/hadean/breathe/client/model/'
TEX = 'assets/hadean_breathe/textures/entity/hadean_enforcer.png'
NAMES = {'m_171599_': 'addOrReplaceChild', 'm_171558_': 'create', 'm_171514_': 'texOffs', 'm_171488_': 'addBox', 'm_171419_': 'offset',
         'm_171423_': 'offsetAndRotation', 'm_171555_': 'mirror', 'm_171480_': 'mirror', 'm_171576_': 'getRoot', 'm_171565_': 'create'}
SETUP = re.compile(r'm_233385_\(entity\.getAnimationState\("(\w+)"\), (\w+)\.(\w+), ageInTicks')


ANIMS = ('HadeanEnforcerEntityAnimation', 'HadeanEnforcerEntityAnimation2')


def decompile():
    """The model and the two animation classes decompiled into CACHE/dec."""
    dec = os.path.join(CACHE, 'dec')
    if os.path.exists(os.path.join(dec, 'HadeanEnforcerEntityModel.java')):
        return dec
    os.makedirs(dec, exist_ok=True)
    src = os.path.join(CACHE, 'classes')
    with zipfile.ZipFile(JAR) as z:
        for n in ('entity/HadeanEnforcerEntityModel',) + tuple('animation/' + a for a in ANIMS):
            z.extract(PKG + n + '.class', src)
    ff = glob.glob(os.path.expanduser('~/.gradle/caches/forge_gradle/maven_downloader/net/minecraftforge/forgeflower/*/forgeflower-*.jar'))
    if not ff:
        raise SystemExit('ForgeFlower not found in the Gradle cache (run a ./gradlew build once)')
    java = os.environ.get('JAVA_HOME', '') + '/bin/java' if os.environ.get('JAVA_HOME') else 'java'
    for d in (PKG + 'entity', PKG + 'animation'):
        subprocess.run([java, '-jar', [f for f in ff if f.endswith('.jar')][0], '-dgs=1', os.path.join(src, d), dec], check=True, capture_output=True)
    return dec


def model_source():
    s = open(os.path.join(decompile(), 'HadeanEnforcerEntityModel.java')).read()
    for k, v in NAMES.items():
        s = s.replace(k, v)
    return s


def anim_definitions():
    """{NAME: (class, field)}: every AnimationDefinition field of the two classes."""
    out = {}
    for cls in ANIMS:
        for m in re.finditer(r'AnimationDefinition (\w+) =', open(os.path.join(decompile(), cls + '.java')).read()):
            out[m.group(1).lower()] = (cls, m.group(1))
    return out


KF = re.compile(r'new Keyframe\(([-\d.E]+)F, KeyframeAnimations\.(m_\d+_)\(([-\d.E]+)[FD], ([-\d.E]+)[FD], ([-\d.E]+)[FD]\), Interpolations\.(f_\d+_)\)')
CH = re.compile(r'm_232279_\("(\w+)", new AnimationChannel\(Targets\.(f_\d+_), new Keyframe\[\]\{(.*?)\}\)\)', re.S)


def parse_animation(cls, field):
    s = open(os.path.join(decompile(), cls + '.java')).read()
    i = s.index('AnimationDefinition ' + field + ' =')
    j = s.index(';\n', i)
    body = s[i:j]
    length = float(re.search(r'm_232275_\(([-\d.E]+)F\)', body).group(1))
    loop = 'm_232274_()' in body
    bones = {}
    for bone, target, kfs in CH.findall(body):
        chan = {'f_232250_': 'position', 'f_232251_': 'rotation', 'f_232252_': 'scale'}[target]
        pts = [(float(t), [float(x), float(y), float(z)], 'catmullrom' if it == 'f_232230_' else 'linear') for t, _, x, y, z, it in KF.findall(kfs)]
        bones.setdefault(bone, {})[chan] = pts
    return length, loop, bones


PART = re.compile(r'PartDefinition (\w+) = (\w+)\.addOrReplaceChild\("(\w+)", (CubeListBuilder\.create\(\).*?), PartPose\.(offset|offsetAndRotation)\(([^)]*)\)\);')
OP = re.compile(r'\.(texOffs|addBox|mirror)\(([^()]*(?:\([^()]*\))?[^()]*)\)')


def parse_model():
    """[(name, parent, pivot[x,y,z], rot[x,y,z] radians, cubes[{uv, box, inflate, mirror}])] from the model's createBodyLayer."""
    src = model_source()
    parts = []
    for m in PART.finditer(src):
        var, parent, name, chain, kind, pose = m.groups()
        nums = [float(v.replace('F', '')) for v in pose.split(',')]
        pivot, rot = nums[:3], (nums[3:6] if kind == 'offsetAndRotation' else [0, 0, 0])
        cubes, uv, mirror = [], (0, 0), False
        for op, args in OP.findall(chain):
            if op == 'texOffs':
                uv = tuple(int(v) for v in args.split(','))
            elif op == 'mirror':
                mirror = args.strip() != 'false'
            else:
                a = re.sub(r'new CubeDeformation\(([^)]*)\)', r'\1', args)
                v = [float(x.replace('F', '')) for x in a.split(',')]
                cubes.append({'uv': uv, 'box': v[:6], 'inflate': v[6] if len(v) > 6 else 0, 'mirror': mirror})
        parts.append((name, parent, pivot, rot, cubes))
    tw = re.search(r'LayerDefinition\.create\(\w+, (\d+), (\d+)\)', src)
    return parts, (int(tw.group(1)), int(tw.group(2)))


def load_model():
    """The model as Blockbench groups and cubes, in Blockbench's Modded Entity convention: x and y flipped, the root 24 up."""
    parts, (tw, th) = parse_model()
    abs_ = {'root_': [0, 24, 0]}
    out = []
    for name, parent, pivot, rot, cubes in parts:
        pp = abs_.get(parent, abs_['root_']) if parent != 'partdefinition' else abs_['root_']
        o = [pp[0] - pivot[0], pp[1] - pivot[1], pp[2] + pivot[2]]
        abs_[name] = o
        out.append({'name': name, 'parent': None if parent == 'partdefinition' else parent, 'origin': o,
                    'rotation': [-rot[0] * 57.29578, -rot[1] * 57.29578, rot[2] * 57.29578],
                    'cubes': [{'from': [o[0] - c['box'][0] - c['box'][3], o[1] - c['box'][1] - c['box'][4], o[2] + c['box'][2]],
                               'size': c['box'][3:6], 'uv': c['uv'], 'inflate': c['inflate'], 'mirror': c['mirror']} for c in cubes]})
    js = ('Project.texture_width = %d; Project.texture_height = %d; var G = {}; var D = %s; '
          'D.forEach(p => { var g = new Group({name: p.name, origin: p.origin, rotation: p.rotation}); g.init(); G[p.name] = g; '
          'if (p.parent && G[p.parent]) g.addTo(G[p.parent]); '
          'p.cubes.forEach(c => { var cu = new Cube({name: p.name, from: c.from, to: [c.from[0] + c.size[0], c.from[1] + c.size[1], c.from[2] + c.size[2]], '
          'uv_offset: c.uv, inflate: c.inflate, mirror_uv: c.mirror, box_uv: true}); cu.addTo(g).init(); }); }); Canvas.updateAll(); Cube.all.length'
          % (tw, th, json.dumps(out)))
    return ev(js)


def ev(js):
    out = bb_mcp.tool('risky_eval', {'code': js})
    if out.startswith('[isError]') or out.startswith('ERROR'):
        raise RuntimeError(out[:800])
    return out


def open_model(names):
    """Project with the model, texture and these animations (state names)."""
    d = decompile()
    java = os.path.join(CACHE, 'model.java')
    open(java, 'w').write(model_source())
    tex = os.path.join(CACHE, 'tex.png')
    if not os.path.exists(tex):
        with zipfile.ZipFile(JAR) as z:
            open(tex, 'wb').write(z.read(TEX))
    ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    print(bb_mcp.tool('create_project', {'name': 'hadean', 'format': 'modded_entity'}).splitlines()[0])
    print('cubes', load_model())
    w, h = Image.open(tex).size
    bb_mcp.tool('create_texture', {'name': 'hadean_enforcer.png', 'data': tex, 'width': w, 'height': h})
    ev('Texture.all.forEach(t => t.use_as_default = true); Canvas.updateAll(); true')
    defs = anim_definitions()
    for n in names:
        cls, field = defs[n]
        length, loop, bones = parse_animation(cls, field)
        add_animation(n, length, loop, bones)


POS = [float(v) for v in os.environ.get('POS', '-1,1,1').split(',')]      # Java model units -> Blockbench keyframe values
ROT = [float(v) for v in os.environ.get('ROT', '-1,-1,1').split(',')]


def add_animation(name, length, loop, bones):
    kfs = {bone: [{'channel': ch, 'time': t, 'interpolation': it,
                   'data_points': [{'x': v[0] * (POS[0] if ch == 'position' else ROT[0] if ch == 'rotation' else 1),
                                    'y': v[1] * (POS[1] if ch == 'position' else ROT[1] if ch == 'rotation' else 1),
                                    'z': v[2] * (POS[2] if ch == 'position' else ROT[2] if ch == 'rotation' else 1)}]}
                  for ch, pts in chans.items() for t, v, it in pts] for bone, chans in bones.items()}
    ev('var a = new Animation({name: %s, length: %s, loop: %s}).add(); var K = %s; '
       'for (var b in K) { var g = Group.all.find(g => g.name == b); if (!g) continue; var an = a.getBoneAnimator(g); '
       'K[b].forEach(k => an.addKeyframe(k)); } true' % (json.dumps(name), length, json.dumps('loop' if loop else 'once'), json.dumps(kfs)))


def view(vid='had_view', w=420, h=420):
    try:
        bb_mcp.tool('delete_offscreen_view', {'id': vid})
    except Exception:
        pass
    bb_mcp.tool('create_offscreen_view', {'id': vid, 'width': w, 'height': h, 'antialias': False, 'copy_view': 'none'})
    return vid


def shot(vid, pos, target):
    os.environ['SHOT'] = 'had_tmp'
    out = bb_mcp.tool('set_camera_angle', {'view': vid, 'position': pos, 'target': target, 'projection': 'perspective'})
    for line in out.splitlines():
        if line.startswith('IMAGE '):
            return Image.open(line[6:]).convert('RGBA')
    raise RuntimeError('no image: ' + out[:300])


def pose(name, t):
    ev('Modes.options.animate.select(); Animation.all.forEach(a => { a.playing = false; }); var a = Animation.all.find(a => a.name == %s); '
       'if (!a) throw "no animation " + %s; a.select(); Timeline.setTime(%f); Animator.showDefaultPose(); for (var u in a.animators) a.animators[u].displayFrame(1); true'
       % (json.dumps(name), json.dumps(name), t))


def sheet(out, specs):
    names = sorted({s.rsplit(':', 1)[0] for s in specs})
    open_model(names)
    vid = view()
    cams = [[float(x) for x in v.split(',')] for v in os.environ.get('VIEW', '120,90,-300').split(';')]
    tgt = [0, float(os.environ.get('MID', '50')), 0]
    tiles = []
    for spec in specs:
        name, t = spec.rsplit(':', 1)
        pose(name, float(t))
        for cam in cams:
            tiles.append(('%s %ss' % (name, t), shot(vid, cam, tgt)))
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
    cmd = sys.argv[1]
    if cmd == 'sheet':
        sheet(sys.argv[2], sys.argv[3:])
    elif cmd == 'list':
        defs = anim_definitions()
        for n, (c, f) in sorted(defs.items()):
            print(n, c, f, parse_animation(c, f)[0])
