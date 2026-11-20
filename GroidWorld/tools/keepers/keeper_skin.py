"""The keepers' skins fitted to their sets (docs/delve/KEEPERS.md, "Skins"): the base atlas keeps all his shading and plates; its two-colour ramp
(make_guardian_skins.py) becomes a hue-shifted three-colour ramp of the set's material, and the set's weathering is laid on only where the base's own
structure says: his seams take a dark tone, the raised, lit texels take broad calm patches of the set's accent (frost, sand, verdigris, moss, sculk, rime).

    python tools/keepers/keeper_skin.py            (after tools/make_guardian_skins.py; before keeper_sets.py: the parts' tiles are painted over the result)
"""
import os

import numpy as np
from PIL import Image, ImageFilter

import keeper_kit as K

SK = K.SKINS
# set: (shadow, mid, light, accent_light, accent_dark, patch share, patch scale)
CFG = {
    'frozen': ('#161e2c', '#4e6684', '#b4d2ea', '#eaf6ff', '#26386a', 0.55, 20),
    'tomb': ('#22170e', '#86683c', '#dcc088', '#f0dca0', '#46281a', 0.45, 24),
    'copper': ('#1c1010', '#84482c', '#d89060', '#5fb8a0', '#241410', 0.5, 18),
    'stone_labyrinth': ('#161614', '#66645c', '#b0aa98', '#6a9448', '#262620', 0.5, 22),
    'magnetic': ('#0e1220', '#44527c', '#98a8d0', '#c0c8f4', '#161430', 0.35, 26),
    'archaion': ('#080c10', '#2a383e', '#587078', '#2cc4b2', '#03101a', 0.3, 16),
    'asterion': ('#20120a', '#8a5a2c', '#e0a860', '#4a9a80', '#2c1808', 0.4, 20),
    'draugr': ('#12161c', '#66788a', '#c0d0dc', '#f0fbff', '#1c2c3c', 0.5, 22),
    'dwemer': ('#20140a', '#a07830', '#f0c870', '#c8784a', '#281808', 0.4, 20),
    'sanctum': ('#080c14', '#32405a', '#7090b0', '#3cd2e2', '#05070e', 0.25, 14),
}


def hexa(h):
    h = h.lstrip('#')
    return np.array([int(h[i:i + 2], 16) for i in (0, 2, 4)], float)


def smooth(h, w, cell, seed):
    """Value noise 0..1 over (h, w) at one scale."""
    gy, gx = h // cell + 2, w // cell + 2
    g = np.random.default_rng(seed).random((gy, gx))
    im = Image.fromarray((g * 255).astype(np.uint8)).resize((gx * cell, gy * cell), Image.BICUBIC)
    return np.asarray(im, float)[:h, :w] / 255.0


def fit(sid, cfg):
    sh, mid, li, al, ad, share, scale = cfg
    img = Image.open(os.path.join(SK, sid + '.png')).convert('RGBA')
    a = np.asarray(img, float)
    base = a[:, :, :3]
    alpha = a[:, :, 3] > 0
    lum = base @ np.array([0.299, 0.587, 0.114])
    body = alpha.copy()
    body[:, 512:] = False
    lo, hi = np.percentile(lum[body], 2), np.percentile(lum[body], 98)
    t = np.clip((lum - lo) / max(hi - lo, 1), 0, 1) ** 0.85
    tt = t[..., None]
    ramp = np.where(tt < 0.5, hexa(sh) + (hexa(mid) - hexa(sh)) * (tt * 2), hexa(mid) + (hexa(li) - hexa(mid)) * (tt * 2 - 1))
    # his own structure: the local mean says seam (darker than around it) or raised (lighter)
    mean = np.asarray(Image.fromarray(np.clip(lum, 0, 255).astype(np.uint8)).filter(ImageFilter.BoxBlur(3)), float)
    seam = np.clip((mean - lum) / 28.0, 0, 1)
    raised = np.clip((lum - mean) / 20.0, 0, 1) + 0.35 * (t > 0.55)
    n = 0.6 * smooth(*lum.shape, scale, 11) + 0.4 * smooth(*lum.shape, max(4, scale // 3), 12)
    patch = np.clip((n - (1 - share)) / 0.12, 0, 1) * np.clip(raised, 0, 1)
    patch = (patch > 0.5).astype(float) * 0.55                          # a flat patch, one calm step: never a blend that reads as noise
    out = ramp * (1 - seam[..., None] * 0.45) + hexa(ad) * seam[..., None] * 0.45
    out = out * (1 - patch[..., None]) + (hexa(al) * (0.55 + 0.45 * tt)) * patch[..., None]
    res = a.copy()
    res[body, :3] = np.clip(out[body], 0, 255)
    Image.fromarray(res.astype(np.uint8)).save(os.path.join(SK, sid + '.png'), optimize=True)
    print('fitted', sid, 'patch share', round(float((patch > 0)[body].mean()), 3))


if __name__ == '__main__':
    for sid, cfg in CFG.items():
        fit(sid, cfg)
