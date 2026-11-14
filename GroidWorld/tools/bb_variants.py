#!/usr/bin/env python3
"""Delve miniboss variants in Blockbench (docs/MOB_ART.md; models: tools/variant_models.py). Same pipeline as tools/bb_dwemer.py: build the
geometry and hand-painted texture on disk, import into Blockbench one project at a time, render, close.

  python3 tools/bb_variants.py host <geo.json> <texture.png> <out.png>     four views of a host as it ships (study it first)
  python3 tools/bb_variants.py sheet <id> <out.png>                        four views of a variant
  python3 tools/bb_variants.py sheets <out_dir> [id ...]                   every variant (or those named), one sheet each, Blockbench closed between
  python3 tools/bb_variants.py anims <id> <out.png> [clip ...]             three frames of each clip (or those named), from the front three-quarter
  python3 tools/bb_variants.py export <id>|all                              geo, animations (GeckoLib plugin), texture and glowmask into the assets

Animations come from the family's file (ANIM_MODULES: draugr_anims for the Draugr wave), keyed in editor values (docs/MOB_ART.md).
"""
import json
import os
import sys
import time

from PIL import Image

import bb_mcp
import bb_dwemer as D

TMP = os.environ.get('VARIANT_TMP', '/tmp/bb_variants')
os.makedirs(TMP, exist_ok=True)


def bounds(gp):
    g = json.load(open(gp))['minecraft:geometry'][0]
    lo, hi = [1e9] * 3, [-1e9] * 3
    for b in g['bones']:
        for c in b.get('cubes', []):
            for k in range(3):
                lo[k] = min(lo[k], c['origin'][k])
                hi[k] = max(hi[k], c['origin'][k] + c['size'][k])
    return lo, hi


def load_files(name, gp, tp):
    D.ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    bb_mcp.tool('create_project', {'name': name, 'format': 'geckolib_model'})
    bb_mcp.tool('from_geo_json', {'geojson': gp})
    time.sleep(0.5)
    w, h = Image.open(tp).size
    bb_mcp.tool('create_texture', {'name': name + '.png', 'data': tp, 'width': w, 'height': h})
    D.ev('Project.texture_width = %d; Project.texture_height = %d; Texture.all.forEach(t => { t.use_as_default = true; }); '
         'Cube.all.forEach(c => c.applyTexture(Texture.all[0], true)); Canvas.updateAll(); true' % (w, h))


def four(name, gp, tp, out, face=-1):
    load_files(name, gp, tp)
    lo, hi = bounds(gp)
    mid = (lo[1] + hi[1]) / 2
    d = max(hi[1] - lo[1], hi[0] - lo[0], hi[2] - lo[2]) * float(os.environ.get('ZOOM', 1.35)) + 6
    cs = [(0, mid + 0.1 * d, face * d * 1.05), (0.75 * d, mid + 0.3 * d, face * 0.75 * d), (-d * 1.05, mid + 0.15 * d, 0),
          (-0.6 * d, mid + 0.45 * d, -face * 0.8 * d)]
    D.view('dw', int(os.environ.get('TILE', 380)), int(os.environ.get('TILE', 380)))
    tiles = []
    for c in cs:
        tiles.append(('', D.shot(list(c), [0, mid, 0])))
        time.sleep(0.3)
    D.grid(tiles, int(os.environ.get('COLS', 2)), out, name)
    D.close()


ANIM_MODULES = ('draugr_anims', 'frozen_anims')
OUT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), 'src', 'main', 'resources', 'assets', 'groidcinematics')


def models():
    """Every variant: the handoff and Draugr waves (variant_models), the second miniboss wave (wave2_models), the Frozen Prison's (frozen_models)."""
    import variant_models as V
    import wave2_models as W
    import frozen_models as F
    import kin_models as K
    return {**V.MODELS, **W.MODELS, **F.MODELS, **K.MODELS}


def host_anims(vid):
    """A second-wave variant keeps its host's own animations (its bones keep their names): the host's file, or None."""
    import wave2_models as W
    import kin_models as K
    import jar_hosts
    if vid in K.MODELS:
        K.hosts()
        return jar_hosts.files(K.HOST[vid])[2]
    if vid not in W.MODELS:
        return None
    jar_hosts.load_candidates()
    return jar_hosts.files(W.HOST[vid])[2]


def clips(vid):
    import importlib
    import kin_models as K
    if vid in K.MODELS:                                                          # our clips only (the host's ride along at export)
        import kin_anims as KA
        return KA, KA.ANIMS[vid]() if vid in KA.ANIMS else []
    if host_anims(vid) is not None:
        return None, []
    for m in ANIM_MODULES:
        mod = importlib.import_module(m)
        if vid in mod.ANIMS:
            return mod, mod.ANIMS[vid]()
    raise KeyError('no animations for ' + vid)


def build(vid):
    b = models()[vid]()
    gp, tp = b.finish(vid, TMP)
    load_files(vid, gp, tp)
    mod, cs = clips(vid)
    for name, length, loop, bones in cs:
        D.ev('var a = new Animation({name: %s, length: %s, loop: %s, snapping: 20}).add(); var K = %s; '
             'for (var b in K) { var g = Group.all.find(g => g.name == b); if (!g) continue; var an = a.getBoneAnimator(g); '
             'K[b].forEach(k => an.addKeyframe(k)); } true' % (json.dumps(name), length, json.dumps(loop), json.dumps(mod.blockbench(bones))))
    return b, gp, tp, cs


def anims(vid, out, names):
    b, gp, tp, cs = build(vid)
    lo, hi = bounds(gp)
    mid = (lo[1] + hi[1]) / 2
    d = max(hi[1] - lo[1], hi[0] - lo[0], hi[2] - lo[2]) * float(os.environ.get('ZOOM', 1.7)) + 6
    cam = [0.7 * d, mid + 0.25 * d, b.face * 0.75 * d]
    D.view('dw', 220, 220)
    tiles = []
    for name, length, loop, _ in cs:
        if names and name not in names:
            continue
        for f in (0.3, 0.55, 0.85):
            t = round(length * f, 3)
            D.pose(name, t)
            tiles.append(('%s %.2f' % (name, t), D.shot(cam, [0, mid, 0])))
            time.sleep(0.25)
    D.grid(tiles, 9, out, vid)
    D.close()


def export(vid):
    b, gp, tp, cs = build(vid)
    paths = {'geo': os.path.join(OUT, 'geo', 'delve'), 'animations': os.path.join(OUT, 'animations', 'delve'),   # the Dwemer constructs' layout
             'textures': os.path.join(OUT, 'textures', 'entity', 'delve')}
    for p in paths.values():
        os.makedirs(p, exist_ok=True)
    print(vid, bb_mcp.tool('geckolib_export_model', {'mode': 'compile', 'path': os.path.join(paths['geo'], vid + '.geo.json'), 'overwrite': True,
                                                      'max_content_length': 0})[:100])
    ha = host_anims(vid)
    if ha:                                                                       # the host's own clips, with any of ours added (wave2_anims, kin_anims)
        import wave2_models as W
        import kin_models as K
        a = json.load(open(ha))
        if vid in K.MODELS:
            import kin_anims as KA
            a['animations'].update(KA.file_clips(vid))
        else:
            a['animations'].update(W.extra_anims(vid))
        json.dump(a, open(os.path.join(paths['animations'], vid + '.animation.json'), 'w'), indent=1)
    else:
        print(vid, bb_mcp.tool('geckolib_export_animations', {'mode': 'compile', 'path': os.path.join(paths['animations'], vid + '.animation.json'),
                                                               'overwrite': True, 'max_content_length': 0})[:100])
    Image.open(tp).save(os.path.join(paths['textures'], vid + '.png'))
    g = Image.open(os.path.join(TMP, vid + '_glowmask.png'))
    if g.getbbox():
        g.save(os.path.join(paths['textures'], vid + '_glowmask.png'))
    D.close()


def main():
    cmd = sys.argv[1]
    if cmd == 'host':
        gp, tp, out = sys.argv[2:5]
        four(os.path.basename(gp).split('.')[0], gp, tp, out)
    elif cmd in ('sheet', 'sheets'):
        import variant_models as V
        M = models()
        if cmd == 'sheet':
            ids, outs = [sys.argv[2]], [sys.argv[3]]
        else:
            ids = sys.argv[3:] or list(M)
            outs = [os.path.join(sys.argv[2], i + '.png') for i in ids]
        for vid, out in zip(ids, outs):
            b = M[vid]()
            gp, tp = b.finish(vid, TMP)
            import wave2_models as W
            import kin_models as K
            bad = W.asymmetric_world(b) if vid in W.MODELS or vid in K.MODELS else V.asymmetric(b)
            print(vid, 'symmetric' if not bad else 'ASYMMETRIC %s' % bad[:4])
            four(vid, gp, tp, out, b.face)
            time.sleep(1.0)
    elif cmd == 'anims':
        anims(sys.argv[2], sys.argv[3], sys.argv[4:])
    elif cmd == 'export':
        for vid in (list(models()) if sys.argv[2] == 'all' else sys.argv[2:]):
            export(vid)
            time.sleep(1.0)


if __name__ == '__main__':
    main()
