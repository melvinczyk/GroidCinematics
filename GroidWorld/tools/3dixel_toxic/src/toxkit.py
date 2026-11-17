"""Shared bits for the Toxic miniboss blockouts: Zaevorath's palette (near-black shell, acid-green glow)."""
import os, sys
import numpy as np
sys.path.insert(0, os.path.expanduser("~/.claude/skills/3dixel/core"))
from kit import FACES, hexc, face_size, to_rgb, part, mirror, encrusted_shell, domed_scales, keeled_scales, belly_scutes, light_map, light_tone, noise_field

SHELL = [hexc(c) for c in ("#0e1514", "#162120", "#1f2e2b", "#2b3d37", "#3a4f43", "#4d6350", "#627a5a", "#7a9168")]
FLESH = [hexc(c) for c in ("#1c2410", "#2b3815", "#3d4c1a", "#566420", "#72801f", "#8f9a2c", "#aab43e", "#c6cf5e")]
GLOW = [hexc(c) for c in ("#0f3a08", "#1a6a0c", "#2da012", "#4fd21c", "#7dff3a", "#b6ff7a", "#e0ffb8", "#f6ffe6")]
BONE = [hexc(c) for c in ("#2a2a1c", "#443f2a", "#5f5738", "#80754a", "#a39862", "#c4bb82", "#dcd6a4", "#efeac8")]
LIGHT = {"top": 1, "front": 0, "left": 0, "right": -1, "back": -1, "bottom": -2}


def lit(tex, pal, at=None):
    return to_rgb(tex, pal)


def glow_img(idx, at=5):
    idx = np.clip(idx, 0, 7)
    img = np.concatenate([to_rgb(idx, GLOW), np.ones(idx.shape + (1,))], -1)
    img[..., 3] = np.where(idx >= at, 2.0, 1.0)
    return img


def shell(f, t, seed, pal=SHELL, crust=0.3, seams=()):
    tex = {}
    for i, face in enumerate(FACES):
        h, w = face_size(f, t, face)
        idx, _ = encrusted_shell(h, w, seed + i * 7, n=8, band=5, crust=crust if face == "top" else 0)
        idx = np.clip(idx + LIGHT[face], 0, 7)
        tex[face] = to_rgb(idx, pal)
    return tex


def skin(f, t, seed, pal=FLESH, step=4.5):
    tex = {}
    for i, face in enumerate(FACES):
        h, w = face_size(f, t, face)
        idx, _ = domed_scales(h, w, seed + i * 5, n=8, step=step, jitter=1.3)
        tex[face] = to_rgb(np.clip(idx + LIGHT[face], 0, 7), pal)
    return tex


def scale_tex(f, t, seed, pal=SHELL, direction="down"):
    tex = {}
    for i, face in enumerate(FACES):
        h, w = face_size(f, t, face)
        idx, _ = keeled_scales(h, w, seed + i * 5, n=8, step=4.5, direction=direction)
        tex[face] = to_rgb(np.clip(idx + LIGHT[face], 0, 7), pal)
    return tex


def veined(tex, f, t, seed, density=0.5, faces=("front", "back", "right", "left", "top")):
    """Glowing acid veins cut into the joints of a shell: short stepped lines, dim, with a hot core pixel."""
    rng = np.random.default_rng(seed)
    out = {}
    for face, img in tex.items():
        img = np.array(img)
        if face in faces and img.shape[0] > 4 and img.shape[1] > 4:
            if img.shape[-1] == 3:
                img = np.concatenate([img, np.ones(img.shape[:2] + (1,))], -1)
            h, w = img.shape[:2]
            for _ in range(max(1, int(h * w * density / 60))):
                y, x = int(rng.integers(1, h - 1)), int(rng.integers(1, w - 1))
                n = int(rng.integers(3, 6))
                dx = int(rng.choice([-1, 1]))
                for k in range(n):
                    if 0 <= y < h and 0 <= x < w:
                        tone = 3 + (1 if k in (1, 2) else 0)
                        img[y, x] = np.append(GLOW[2 if k in (0, n - 1) else tone], 2.0 if tone >= 4 else 1.0)
                    y += 1 if rng.random() < 0.7 else 0
                    x += dx if rng.random() < 0.45 else 0
        out[face] = img
    return out


def glowbox(f, t, tr=(), base=4):
    tex = {}
    for face in FACES:
        h, w = face_size(f, t, face)
        yy, xx = np.mgrid[0:h, 0:w]
        d = np.hypot((yy - (h - 1) / 2) / max(h / 2, 1), (xx - (w - 1) / 2) / max(w / 2, 1))
        tex[face] = glow_img(np.clip(np.round(base + 3 - d * 4), 1, 7).astype(int), at=5)
    return part(f, t, tex, tr)


def rod(p0, p1, th, tex_fn, seed, extra=1):
    p0, p1 = np.asarray(p0, float), np.asarray(p1, float)
    d = p1 - p0
    Lr = np.linalg.norm(d)
    L = max(1, int(np.ceil(Lr - 1e-4)) + extra)
    u = d / Lr
    phi = np.degrees(np.arccos(np.clip(u[1], -1, 1)))
    beta = np.degrees(np.arctan2(-u[2], u[0])) if np.hypot(u[0], u[2]) > 1e-6 else 0
    h = th / 2
    f = (p0[0] - h, p0[1] - extra / 2, p0[2] - h)
    t = (p0[0] + h, p0[1] - extra / 2 + L, p0[2] + h)
    pv = tuple(p0)
    return part(f, t, tex_fn(f, t, seed), [(pv, (0, 0, -phi)), (pv, (0, beta, 0))])


def chain_rods(pts, ths, tex_fn, seed):
    return [rod(pts[i], pts[i + 1], ths[i], tex_fn, seed + 5 * i) for i in range(len(pts) - 1)]


def card(base, w, L, pal, seed, tr=(), tip=None, at=None, plane="xy"):
    """A stepped spike card standing in the XY plane at z=base[2], base centre (x,y): width w to 1 over length L, double sided."""
    cx, y0, z = base
    if plane == "xy":
        f, t = (cx - w / 2, y0, z), (cx + w / 2, y0 + L, z)
    else:
        f, t = (cx, y0, z - w / 2), (cx, y0 + L, z + w / 2)
    h, ww = int(L), int(w)
    yy = np.arange(h)[:, None]
    half = np.maximum(0.5, ww / 2 * (1 - yy / max(h - 0.5, 1)))
    xx = np.arange(ww)[None, :] - (ww - 1) / 2
    alpha = (np.abs(xx) <= half - 0.01 + 0.5).astype(float)
    alpha = np.flipud(alpha)
    tone = np.clip(np.round(2 + (yy / max(h - 1, 1)) * 4 + (xx < 0) * 0.6), 0, 7).astype(int)
    tone = np.flipud(np.broadcast_to(tone, (h, ww)).copy())
    img = np.concatenate([to_rgb(tone, pal), alpha[..., None]], -1)
    if tip is not None:
        img[:2, :, :3] = tip[0]
        img[:2, :, 3] = np.where(alpha[:2] > 0, 2.0, 0.0)
    tex = {k: img for k in (("front", "back") if plane == "xy" else ("left", "right"))}
    p = part(f, t, tex, tr)
    p["double"] = True
    return p
