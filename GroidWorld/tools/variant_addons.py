"""Added parts on a Java-model host (docs/MOB_ART.md, "Variants on Java hosts"): the host's own renderer draws its own model, so the cubes a
variant adds (tools/kin_models.py) never show. This writes them out for VariantAddonLayer: each added cube in its bone's Java frame (y down,
x mirrored, relative to the bone's pivot) with its box UV, the bone's chain from the root, and the variant's full texture (with the added rows).

    python3 tools/variant_addons.py containment_prowler blighted_executioner
"""
import json, os, sys, tempfile
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import kin_models as K
from variant_kit import cube_faces

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'groidcinematics')


def export(vid):
    v = K.MODELS[vid]()
    tmp = tempfile.mkdtemp()
    gp, tp = v.finish(vid, tmp)
    g = json.load(open(gp))['minecraft:geometry'][0]
    bones = {b['name']: b for b in g['bones']}
    added = {id(c) for c in v.added}
    out = []
    for b in v.g['bones']:
        cubes = [c for c in b.get('cubes', []) if id(c) in added]
        if not cubes:
            continue
        chain, n = [], b['name']
        while n:
            chain.insert(0, n)
            n = bones[n].get('parent')
        bp = b.get('pivot', [0, 0, 0])
        for c in cubes:
            (ox, oy, oz), (w, h, d) = c['origin'], c['size']
            e = {'chain': chain, 'box': [bp[0] - ox - w, bp[1] - oy - h, oz - bp[2], w, h, d], 'inflate': c.get('inflate', 0),
                 'mirror': bool(c.get('mirror'))}
            if isinstance(c['uv'], dict):
                e['faces'] = {f: [x, y, fw, fh] for x, y, fw, fh, f in cube_faces(c)}
            else:
                e['uv'] = c['uv']
            if c.get('rotation'):
                p, r = c['pivot'], c['rotation']
                e['pivot'] = [bp[0] - p[0], bp[1] - p[1], p[2] - bp[2]]
                e['rot'] = [-r[0], -r[1], r[2]]
            out.append(e)
    from PIL import Image
    im = Image.open(tp)
    tex = os.path.join(RES, 'textures', 'entity', 'delve')
    im.save(os.path.join(tex, vid + '_parts.png'))
    im.crop((0, 0) + tuple(v.p.base_size)).save(os.path.join(tex, vid + '.png'))   # the host's own renderer: its atlas size
    gl = Image.open(os.path.join(tmp, vid + '_glowmask.png'))
    glow = bool(gl.getbbox())
    if glow:
        gl.save(os.path.join(tex, vid + '_parts_glow.png'))
    os.makedirs(os.path.join(RES, 'delve_addons'), exist_ok=True)
    json.dump({'texture': [im.width, im.height], 'glow': glow, 'cubes': out}, open(os.path.join(RES, 'delve_addons', vid + '.json'), 'w'), indent=1)
    print(vid, len(out), 'cubes', im.size, 'glow' if glow else '', sorted({c['chain'][-1] for c in out}))


if __name__ == '__main__':
    for a in sys.argv[1:]:
        export(a)
