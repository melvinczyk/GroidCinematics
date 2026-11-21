#!/usr/bin/env python3
"""Retexture a Bestiary beast model at true texel density, keeping its design, bones and colours.

The shipped models inflate most boxes with `grow` (a 22-unit box grown by 6.6 each side is 35 units wide but paints 22 texels), so every face is stretched 1.2-1.7x against the
others and the paint is speckle noise. This tool bakes the grow into real box sizes (so one texel = one unit everywhere), repacks the atlas, and repaints each face from the old
paint used only as a colour GUIDE: bilinear colour field -> global palette (so the speckle is gone but eyes, scutes, stripes and veins stay) -> form light (lit top, darker
bottom, soft edge) -> optional structure lines. The hurt and glow variants are rebuilt the same way from their own old images, so they line up with the new atlas.

    python3 tools/bestiary/retex.py <beast> [--out DIR] [--install] [--colors 30] [--w 512] [--lines N]

Without --install the result goes to DIR (default tools/bestiary/out/<beast>/) as model.json + <beast>[_hurt1|_hurt2][_glow].png; with --install it overwrites the shipped
model and textures (git has the old ones)."""
import json, math, os, sys, colorsys
import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ASSETS = os.path.join(HERE, '../../src/main/resources/assets/bestiary')


def load_images(beast):
    d = os.path.join(ASSETS, 'textures/entity/beast')
    out = {}
    for suf in ('', '_hurt1', '_hurt2'):
        for g in ('', '_glow'):
            f = os.path.join(d, beast + suf + g + '.png')
            if os.path.exists(f): out[suf + g] = np.array(Image.open(f).convert('RGBA')).astype(float)
    return out


def effective(part):
    """(new size ints, origin shift) with grow baked in; None when the grow is negative/degenerate (the part is kept as it was)"""
    s, g = part['size'], part.get('grow', [0, 0, 0])
    if any(x < 0 for x in g) or all(abs(x) < 1e-6 for x in g) and False: return None
    E = [s[i] + 2 * g[i] for i in range(3)]
    N = [max(1, int(round(e))) for e in E]
    org = [part['origin'][i] - g[i] - (N[i] - E[i]) / 2 for i in range(3)]
    return N, org


def rects(u, v, w, h, d):
    return {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'left': (u, v + d, d, h), 'front': (u + d, v + d, w, h), 'right': (u + d + w, v + d, d, h),
            'back': (u + 2 * d + w, v + d, w, h)}


def pack(sizes, W):
    """shelf pack footprints; returns uv list and the used height"""
    order = sorted(range(len(sizes)), key=lambda i: -(sizes[i][2] + sizes[i][1]))
    uv = [None] * len(sizes); x = y = shelf = 0
    for i in order:
        w, h, d = sizes[i]; fw, fh = 2 * d + 2 * w, d + h
        if x + fw > W: x, y, shelf = 0, y + shelf, 0
        uv[i] = (x, y); x += fw; shelf = max(shelf, fh)
    return uv, y + shelf


def bilinear(img, rect, nw, nh):
    """resample the rect of img (h, w, 4) to nw x nh by area-aware bilinear on pixel centres; alpha resampled nearest so cut-outs keep their shape"""
    x0, y0, w, h = rect
    sub = img[y0:y0 + h, x0:x0 + w]
    if sub.size == 0: return np.zeros((nh, nw, 4))
    out = np.zeros((nh, nw, 4))
    xs = (np.arange(nw) + 0.5) * w / nw - 0.5; ys = (np.arange(nh) + 0.5) * h / nh - 0.5
    xi = np.clip(np.floor(xs).astype(int), 0, w - 1); yi = np.clip(np.floor(ys).astype(int), 0, h - 1)
    x1 = np.clip(xi + 1, 0, w - 1); y1 = np.clip(yi + 1, 0, h - 1)
    fx = np.clip(xs - xi, 0, 1)[None, :, None]; fy = np.clip(ys - yi, 0, 1)[:, None, None]
    rgb = sub[..., :3] * (sub[..., 3:4] / 255.0 + 1e-6)
    a = sub[..., 3:4] / 255.0
    def g(yy, xx): return rgb[yy][:, xx]
    def ga(yy, xx): return a[yy][:, xx]
    c = (g(yi, xi) * (1 - fx) * (1 - fy) + g(yi, x1) * fx * (1 - fy) + g(y1, xi) * (1 - fx) * fy + g(y1, x1) * fx * fy)
    aa = (ga(yi, xi) * (1 - fx) * (1 - fy) + ga(yi, x1) * fx * (1 - fy) + ga(y1, xi) * (1 - fx) * fy + ga(y1, x1) * fx * fy)
    out[..., :3] = c / (aa + 1e-6)
    near = sub[np.clip(np.round(ys).astype(int), 0, h - 1)][:, np.clip(np.round(xs).astype(int), 0, w - 1)]
    out[..., 3] = near[..., 3]
    return out


def kmeans(px, k, seed=1, iters=12):
    rng = np.random.RandomState(seed)
    if len(px) <= k: return px.copy()
    c = px[rng.choice(len(px), k, replace=False)].astype(float)
    for _ in range(iters):
        d = ((px[:, None, :] - c[None]) ** 2).sum(-1); lab = d.argmin(1)
        for j in range(k):
            m = lab == j
            if m.any(): c[j] = px[m].mean(0)
    return c


def lum(c): return 0.299 * c[..., 0] + 0.587 * c[..., 1] + 0.114 * c[..., 2]


def shade_face(rgb, name, mask):
    """form light on one face: top faces lit, bottom dark, sides fall off downward, a darker 1-texel rim at the face edge, a soft vertical bulge"""
    h, w = rgb.shape[:2]
    base = {'top': 1.12, 'front': 1.0, 'left': 0.93, 'right': 0.97, 'back': 0.86, 'bottom': 0.72}[name]
    yy = (np.arange(h)[:, None] + 0.5) / h; xx = (np.arange(w)[None, :] + 0.5) / w
    f = np.full((h, w), base)
    if name not in ('top', 'bottom'):
        f *= 1.06 - 0.16 * yy                                              # lighter at the top of a side, darker toward the bottom
    f *= 1.0 + 0.07 * (1 - np.abs(xx - 0.5) * 2) ** 0.7                    # a soft bulge across the width
    if h >= 4 and w >= 4:
        rim = np.zeros((h, w)); rim[0, :] += 0.06; rim[:, 0] += 0.03; rim[-1, :] -= 0.07; rim[:, -1] -= 0.05
        f += rim
    return rgb * f[..., None]


def blur(rgb, a, sigma):
    """alpha-weighted separable gaussian on one face (texel units)"""
    if sigma <= 0 or rgb.shape[0] * rgb.shape[1] < 4: return rgb
    r = max(1, int(math.ceil(sigma * 2))); k = np.exp(-(np.arange(-r, r + 1) ** 2) / (2 * sigma * sigma)); k /= k.sum()
    wgt = (a > 40).astype(float)
    def conv(x, axis):
        pad = [(0, 0)] * x.ndim; pad[axis] = (r, r)
        xp = np.pad(x, pad, mode='edge')
        out = np.zeros_like(x)
        for i, kv in enumerate(k):
            sl = [slice(None)] * x.ndim; sl[axis] = slice(i, i + x.shape[axis]); out += kv * xp[tuple(sl)]
        return out
    num = conv(conv(rgb * wgt[..., None], 0), 1); den = conv(conv(wgt, 0), 1)[..., None]
    return np.where(den > 1e-3, num / np.maximum(den, 1e-3), rgb)


def grooves(rgb, name, every):
    """horizontal ridge lines on tall side faces: a dark groove with a lit lip under it, evenly spaced"""
    h, w = rgb.shape[:2]
    if name in ('top', 'bottom') or h < every * 2 or w < 6: return rgb
    n = max(1, h // every)
    out = rgb.copy()
    for i in range(1, n + 1):
        y = int(round(i * h / (n + 1)))
        if 0 < y < h - 1:
            out[y] *= 0.70; out[y + 1] *= 1.10
    return out


def process(beast, outdir, install=False, colors=30, W=512, lines=0, smooth=0.9, every=0):
    mpath = os.path.join(ASSETS, 'models/beast', beast + '.json')
    model = json.load(open(mpath))
    imgs = load_images(beast)
    oW, oH = model['tex']
    parts = model['parts']
    news = []
    for p in parts:
        e = effective(p)
        news.append(e)
    sizes = [tuple(e[0]) if e else tuple(p['size']) for e, p in zip(news, parts)]
    uvs, used = pack(sizes, W)
    H = 64
    while H < used: H *= 2
    if os.environ.get('RETEX_H'): H = int(os.environ['RETEX_H'])
    print('%s: %d parts, atlas %dx%d -> %dx%d (used %d rows)' % (beast, len(parts), oW, oH, W, H, used))
    # global palette from every guide pixel of the base texture (opaque, non-glow)
    base = imgs['']
    op = base[base[..., 3] > 40][:, :3]
    pal = kmeans(op[::max(1, len(op) // 20000)], colors)
    # keep small saturated features (eyes, glints, glow edges) that the big clusters would swallow: add clusters of the pixels the palette serves badly
    samp = op[::max(1, len(op) // 30000)].astype(float)
    dist = np.sqrt(((samp[:, None, :] - pal[None]) ** 2).sum(-1)).min(1)
    far = samp[dist > 38]
    if len(far) > 8: pal = np.vstack([pal, kmeans(far, min(8, max(2, len(far) // 12)), seed=3)])
    pal = pal[np.argsort(lum(pal))]
    # per variant output
    outs = {k: np.zeros((H, W, 4), np.uint8) for k in imgs}
    newparts = []
    for pi, p in enumerate(parts):
        e = news[pi]; u0, v0 = p['uv']; w0, h0, d0 = p['size']
        old = rects(u0, v0, w0, h0, d0)
        if e:
            N, org = e; w, h, d = N; origin = [round(x, 4) for x in org]; grow = [0, 0, 0]
        else:
            w, h, d = p['size']; origin = p['origin']; grow = p.get('grow', [0, 0, 0])
        u, v = uvs[pi]
        new = rects(u, v, w, h, d)
        for name, (nx, ny, nw, nh) in new.items():
            for key, img in imgs.items():
                ox, oy, ow, oh = old[name]
                is_glow = key.endswith('_glow')
                if oh <= 0 or ow <= 0: continue
                if e is None:
                    face = img[oy:oy + oh, ox:ox + ow].copy()
                    if face.shape[:2] != (nh, nw): face = bilinear(img, old[name], nw, nh)
                else:
                    face = bilinear(img, old[name], nw, nh)
                if not is_glow:
                    rgbf = blur(face[..., :3], face[..., 3], smooth)
                    rgbf = grooves(rgbf, name, every) if every else rgbf
                    # snap to the global palette, then add form light and snap again so the light steps stay on the palette
                    d2 = ((rgbf[:, :, None, :] - pal[None, None]) ** 2).sum(-1); idx = d2.argmin(-1)
                    snapped = pal[idx]
                    lit = shade_face(snapped, name, face[..., 3] > 40)
                    d3 = ((lit[:, :, None, :] - pal[None, None]) ** 2).sum(-1)
                    face[..., :3] = pal[d3.argmin(-1)]
                outs[key][ny:ny + nh, nx:nx + nw] = np.clip(face, 0, 255).astype(np.uint8)
        np_ = dict(p); np_['size'] = [w, h, d]; np_['origin'] = origin; np_['grow'] = grow; np_['uv'] = [u, v]
        newparts.append(np_)
    model2 = dict(model); model2['tex'] = [W, H]; model2['parts'] = newparts
    os.makedirs(outdir, exist_ok=True)
    json.dump(model2, open(os.path.join(outdir, 'model.json'), 'w'))
    for key, arr in outs.items(): Image.fromarray(arr).save(os.path.join(outdir, beast + key + '.png'))
    if install:
        json.dump(model2, open(mpath, 'w'))
        for key, arr in outs.items(): Image.fromarray(arr).save(os.path.join(ASSETS, 'textures/entity/beast', beast + key + '.png'))
        print('installed over the shipped model and textures')
    return outdir


if __name__ == '__main__':
    a = sys.argv[1:]
    if not a: sys.exit(__doc__)
    beast = a[0]; out = os.path.join(HERE, 'out', beast); install = False; colors = 30; W = 512; smooth = 0.9; every = 0
    i = 1
    while i < len(a):
        if a[i] == '--out': out = a[i + 1]; i += 2
        elif a[i] == '--install': install = True; i += 1
        elif a[i] == '--colors': colors = int(a[i + 1]); i += 2
        elif a[i] == '--w': W = int(a[i + 1]); i += 2
        elif a[i] == '--smooth': smooth = float(a[i + 1]); i += 2
        elif a[i] == '--every': every = int(a[i + 1]); i += 2
        else: i += 1
    process(beast, out, install, colors, W, 0, smooth, every)
