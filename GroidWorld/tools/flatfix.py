"""Audit and repair flat (single-colour) faces on a Variant: every face of every cube, host and added. A face with a few colours over a real area is
overpainted with a real block's painted face (variant_kit.block_face) tinted to the face's own colour, so no face is ever a blank fill."""
import numpy as np
from PIL import Image
import variant_kit as VK


def rects(c):
    """(name, x, y, w, h) of every face rectangle of a cube in the atlas."""
    uv, s = c['uv'], c['size']
    out = []
    if isinstance(uv, dict):
        for k, e in uv.items():
            w, h = e.get('uv_size', [0, 0])
            out.append((k, int(e['uv'][0]), int(e['uv'][1]), int(abs(w)), int(abs(h))))
    else:
        w, h, d = [max(1, int(round(v))) for v in s]
        u, v = int(uv[0]), int(uv[1])
        out += [('up', u + d, v, w, d), ('down', u + d + w, v, w, d), ('east', u, v + d, d, h), ('north', u + d, v + d, w, h), ('west', u + d + w, v + d, d, h), ('south', u + 2 * d + w, v + d, w, h)]
    return out


def flat(img, glow, x, y, w, h):
    if w * h < 9 or w < 2 or h < 2:
        return False
    a = np.asarray(img.crop((x, y, x + w, y + h))).astype(float)
    g = np.asarray(glow.crop((x, y, x + w, y + h)))
    op = a[..., 3] > 0
    if op.sum() < 9 or (g[..., 3] > 0).mean() > 0.3:
        return False
    lum = (0.3 * a[..., 0] + 0.59 * a[..., 1] + 0.11 * a[..., 2])[op]
    cols = len({tuple(p) for p in a[op][:, :3].astype(int)})
    return cols <= 4 or lum.std() < 7


def audit(v):
    img, glow = v.p.img, v.p.glow
    seen, bad = set(), []
    for b in v.g['bones']:
        for c in b.get('cubes', []):
            for name, x, y, w, h in rects(c):
                if (x, y, w, h) in seen:
                    continue
                seen.add((x, y, w, h))
                if flat(img, glow, x, y, w, h):
                    bad.append((b['name'], name, w, h))
    return bad, len(seen)


def _tiled(name, w, h, salt):
    """A real block's 16x16 face tiled (never stretched) over w x h, so its pixels stay crisp."""
    t = VK.block_face(name, 16, 16, salt).convert('RGBA')
    out = Image.new('RGBA', (w, h))
    for yy in range(0, h, 16):
        for xx in range(0, w, 16):
            out.paste(t, (xx, yy))
    return out


def fix(v, blocks=('radrock', 'acidic_radrock'), contrast=1.0, tag=None):
    img, glow = v.p.img, v.p.glow
    done = set()
    n = 0
    for b in v.g['bones']:
        for c in b.get('cubes', []):
            for name, x, y, w, h in rects(c):
                if (x, y, w, h) in done:
                    continue
                done.add((x, y, w, h))
                if not flat(img, glow, x, y, w, h):
                    continue
                a = np.asarray(img.crop((x, y, x + w, y + h))).astype(float)
                op = a[..., 3] > 0
                base = a[op][:, :3].mean(0)
                base = np.maximum(base, np.array([48.0, 52.0, 50.0]))
                blk = np.asarray(_tiled(blocks[(x + y) % len(blocks)], w, h, x * 31 + y).convert('RGBA')).astype(float)
                lum = 0.3 * blk[..., 0] + 0.59 * blk[..., 1] + 0.11 * blk[..., 2]
                lo, hi = np.percentile(lum, 5), np.percentile(lum, 95)
                ln = np.clip((lum - lo) / max(1.0, hi - lo), 0, 1)
                half = ln[:, :(w + 1) // 2]
                ln = np.concatenate([half, half[:, ::-1][:, (w % 2):]], 1)[:, :w] if w > 1 else ln
                out = np.clip(base[None, None, :] * (0.5 - 0.15 * (contrast - 1) + (0.95 + 0.5 * (contrast - 1)) * ln[..., None]), 0, 255)
                if w >= 5 and h >= 5:                                   # a framed plate: dark border, lit top-left bevel, a rivet in each corner
                    out[0, :] *= 0.55
                    out[-1, :] *= 0.55
                    out[:, 0] *= 0.6
                    out[:, -1] *= 0.6
                    out[1, 1:-1] *= 1.3
                    out[1:-1, 1] *= 1.22
                    for ry, rx in ((2, 2), (2, w - 3), (h - 3, 2), (h - 3, w - 3)):
                        out[ry, rx] *= 1.6
                    out = np.clip(out, 0, 255)
                new = a.copy()
                new[..., :3] = np.where(op[..., None], out, a[..., :3])
                img.paste(Image.fromarray(new.astype(np.uint8), 'RGBA'), (x, y))
                n += 1
    v.p.px = img.load()
    return n


def fix_all(v, tries=4, tag=None):
    """Repair until the audit is clean (each pass raises the relief); returns what could not be fixed (faces too small to hold relief)."""
    for k in range(tries):
        fix(v, contrast=1.0 + 0.8 * k, tag=tag)
        bad, _ = audit(v)
        if not bad:
            break
    return bad


def retone(v, cubes, mat):
    """Re-map the painted faces of some cubes onto a ramp (their own light kept): a block's colours brought into a mob's family."""
    for c in cubes:
        for name, x, y, w, h in rects(c):
            f = v.p.img.crop((x, y, x + w, y + h))
            v.p.img.paste(VK.reshade(f, mat), (x, y))
    v.p.px = v.p.img.load()
