#!/usr/bin/env python3
"""Colour and value check for a mob of ours (docs/MOB_ART.md, rules 6, 7 and 19-23).

    python tools/palette_check.py <id> [<id> ...] [--sheet <turnaround.png>] [--dir delve] [--files <folder>]

Reads the exported geo and texture (`assets/groidcinematics/{geo,textures/entity}/<dir>/<id>`) and weighs every texture pixel by the faces
that show it (box or per-face UVs), so a pixel counts as often as it is seen. Colour is measured as chroma (max - min of r, g, b), not HSV
saturation, which calls every dark brown saturated. Hue families: neutral (chroma under 0.08) and 30-degree bins; the browns (hue 30) hold
bone, leather, wood, sand and brass at once, so the one-hue rule skips them. Flags ("!!"):
  rule 19  one hue other than the browns over 70% of the mob at chroma 0.10+ (a blue blob, a green blob)
  rule 20  a hue other than the browns over 25% of the mob at chroma over 0.25 (a loud re-tone over big areas)
  rule 21  two hues of 10%+ each, both at chroma 0.25+ (they compete)
  rule 23  value spread (luma, 5th to 95th percentile) under 0.40, or 0.45 when the mob is 90% neutral (flat)
Reported only: lit bones (rule 7), neighbour step jumps (rule 6).
Calibrated 2026-11-13 on the owner-passed Dwemer and Draugr mobs (none flagged but the Arbiter, spread 0.37, whose brass fretwork carries it)
against the twenty wave-2 sheets (every one judged flat or loud by eye is flagged; the Bowlder's flat fills, the Maneater's shape and the Warden's checker
mail are not colour faults and need the eye).
With --sheet, writes <sheet>_grey.png beside it, for the greyscale read (rule 23). Advice, not a gate: look at the sheet too.
"""
import colorsys, json, math, os, sys
from collections import defaultdict
from PIL import Image

NEUTRAL = 0.08                       # chroma (max - min of r, g, b) under which a pixel has no hue
EARTH = (30,)                        # the browns (bone, leather, wood, sand, brass, gold) share one hue: several materials, not one
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'groidcinematics')


def faces(cube, tw, th):
    """(x0, y0, x1, y1) texture rects of a cube's six faces, in pixels."""
    uv = cube.get('uv')
    if isinstance(uv, dict):
        out = []
        for f in uv.values():
            (u, v), (w, h) = f['uv'], f.get('uv_size', [0, 0])
            x0, x1 = sorted((u, u + w)); y0, y1 = sorted((v, v + h))
            out.append((x0, y0, x1, y1))
        return out
    if uv is None:
        return []
    u, v = uv
    w, h, d = (abs(s) for s in cube['size'])
    w, h, d = math.floor(w), math.floor(h), math.floor(d)
    return [(u + d, v, u + d + w, v + d), (u + d + w, v, u + d + 2 * w, v + d),          # up, down
            (u, v + d, u + d, v + d + h), (u + d, v + d, u + d + w, v + d + h),            # east, north
            (u + d + w, v + d, u + 2 * d + w, v + d + h), (u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h)]   # west, south


def check(mid, sub='delve', files=None):
    """files: a folder holding <id>.geo.json, <id>.png and <id>_glowmask.png (a model before export: bb_variants' VARIANT_TMP)."""
    if files:
        gpath, tpath, gp = (os.path.join(files, mid + e) for e in ('.geo.json', '.png', '_glowmask.png'))
    else:
        gpath = os.path.join(ROOT, 'geo', sub, mid + '.geo.json')
        tpath = os.path.join(ROOT, 'textures', 'entity', sub, mid + '.png')
        gp = os.path.join(ROOT, 'textures', 'entity', sub, mid + '_glowmask.png')
    geo = json.load(open(gpath))
    g = geo['minecraft:geometry'][0]
    tex = Image.open(tpath).convert('RGBA')
    glow = Image.open(gp).convert('RGBA') if os.path.exists(gp) else None
    W, H = tex.size
    sx, sy = W / g['description']['texture_width'], H / g['description']['texture_height']
    px = tex.load(); gx = glow.load() if glow else None

    weight = defaultdict(int)          # (x, y) -> times seen
    lit_bones, pairs, jumps = set(), 0, 0
    for bone in g['bones']:
        for cube in bone.get('cubes', []):
            for (x0, y0, x1, y1) in faces(cube, W, H):
                X0, Y0, X1, Y1 = int(x0 * sx), int(y0 * sy), int(math.ceil(x1 * sx)), int(math.ceil(y1 * sy))
                for y in range(max(Y0, 0), min(Y1, H)):
                    for x in range(max(X0, 0), min(X1, W)):
                        if px[x, y][3] < 128:
                            continue
                        weight[(x, y)] += 1
                        if gx and gx[x, y][3] >= 128 and max(gx[x, y][:3]) > 16:
                            lit_bones.add(bone['name'])
                        for nx, ny in ((x + 1, y), (x, y + 1)):
                            if nx < min(X1, W) and ny < min(Y1, H) and px[nx, ny][3] >= 128:
                                pairs += 1
                                if abs(max(px[x, y][:3]) - max(px[nx, ny][:3])) / 255 > 0.16:
                                    jumps += 1
    if not weight:
        return print(f'{mid}: no painted faces found'), None

    mats = defaultdict(lambda: [0, 0.0])                # hue family -> [weight, sum chroma]
    values = []
    for (x, y), n in weight.items():
        r, gg, b = (c / 255 for c in px[x, y][:3])
        chroma = max(r, gg, b) - min(r, gg, b)
        h = colorsys.rgb_to_hsv(r, gg, b)[0]
        name = 'neutral' if chroma < NEUTRAL else int(((h * 360 + 15) % 360) // 30) * 30
        mats[name][0] += n; mats[name][1] += chroma * n
        values += [0.299 * r + 0.587 * gg + 0.114 * b] * n
    total = sum(m[0] for m in mats.values())
    ranked = [(k, m[0] / total, m[1] / m[0]) for k, m in sorted(mats.items(), key=lambda kv: -kv[1][0])]
    flags = []
    print(f'== {mid}  ({total} px seen)')
    for i, (name, share, c) in enumerate(ranked[:6]):
        label = 'neutral' if name == 'neutral' else f'hue {name:3d}' + (' (earth)' if name in EARTH else '')
        print(f'   {label:16s} {share:6.1%}  chroma {c:.2f}  ' + (['dominant', 'secondary', 'accent'][i] if i < 3 else ''))
    hues = [(k, sh, c) for k, sh, c in ranked if k != 'neutral']
    loud = [(k, sh, c) for k, sh, c in hues if k not in EARTH]
    if loud and loud[0][1] >= 0.70 and loud[0][2] >= 0.10:
        flags.append(f'rule 19: one hue (hue {loud[0][0]}) covers {loud[0][1]:.0%} of the mob')
    for k, sh, c in loud:
        if sh >= 0.25 and c > 0.25:
            flags.append(f'rule 20: hue {k} over {sh:.0%} of the mob at chroma {c:.2f} (a re-tone over big areas stays at 0.25 or under)')
    strong = [(k, sh, c) for k, sh, c in hues if sh >= 0.10 and c >= 0.25]
    if len(strong) >= 2:
        flags.append('rule 21: two strong hues compete (' + ', '.join(f'hue {k} {sh:.0%} at {c:.2f}' for k, sh, c in strong) + ')')
    print(f'   lit bones: {len(lit_bones)} {sorted(lit_bones)}' if glow else '   no glowmask')
    jr = jumps / pairs if pairs else 0
    print(f'   step jumps: {jr:.1%} of neighbour pairs (approved art: 10-21%)')
    values.sort()
    q = lambda f: values[min(int(len(values) * f), len(values) - 1)]
    spread = q(0.95) - q(0.05)
    neutral = next((sh for k, sh, c in ranked if k == 'neutral'), 0)
    need = 0.45 if neutral >= 0.90 else 0.40
    print(f'   value (luma) p5 {q(0.05):.2f}  p95 {q(0.95):.2f}  spread {spread:.2f}')
    if spread < need:
        flags.append(f'rule 23: value spread {spread:.2f} under {need} (flat: no light and dark areas)')
    for f in flags:
        print('   !!', f)
    if not flags:
        print('   ok')
    return flags


def grey(sheet):
    out = os.path.splitext(sheet)[0] + '_grey.png'
    Image.open(sheet).convert('L').save(out)
    print('greyscale:', out)


if __name__ == '__main__':
    args, sheet, sub, files = sys.argv[1:], None, 'delve', None
    if '--files' in args:
        i = args.index('--files'); files = args[i + 1]; del args[i:i + 2]
    if '--sheet' in args:
        i = args.index('--sheet'); sheet = args[i + 1]; del args[i:i + 2]
    if '--dir' in args:
        i = args.index('--dir'); sub = args[i + 1]; del args[i:i + 2]
    if not args:
        sys.exit(__doc__)
    bad = 0
    for a in args:
        f = check(a, sub, files)
        bad += bool(f)
    if sheet:
        grey(sheet)
    sys.exit(1 if bad else 0)
