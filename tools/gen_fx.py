#!/usr/bin/env python3.11
"""The scene effects' textures, all generated (assets/groidcinematics/textures/fx/):
  fire_column.png  tileable (both ways) licks of flame, white-hot at their roots; tinted by vertex colour (orange, soul blue)
  flare.png        a lens flare: a hot core, a soft halo and four thin streaks
  glow.png         a soft round glow
  white.png        plain white (a model drawn in light: the white-hot armour)
  python3.11 tools/gen_fx.py
"""
import os

import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'GroidWorld/src/main/resources/assets/groidcinematics/textures/fx')


def tileable_noise(w, h, octaves, seed):
    """Fractal noise that wraps both ways: sums of random-phase sines on the torus."""
    rng = np.random.default_rng(seed)
    y, x = np.mgrid[0:h, 0:w]
    u = x / w * 2 * np.pi
    v = y / h * 2 * np.pi
    out = np.zeros((h, w))
    amp = 1.0
    for o in range(octaves):
        f = 2 ** o
        for _ in range(6):
            kx, ky = rng.integers(-f, f + 1), rng.integers(1, f + 2)
            out += amp * np.sin(kx * u + ky * v + rng.uniform(0, 2 * np.pi))
        amp *= 0.55
    out -= out.min()
    return out / out.max()


def save(name, rgba):
    os.makedirs(OUT, exist_ok=True)
    Image.fromarray(np.clip(rgba * 255, 0, 255).astype(np.uint8), 'RGBA').save(os.path.join(OUT, name))
    print(name, rgba.shape[1], 'x', rgba.shape[0])


def fire_column():
    w, h = 128, 256
    n = tileable_noise(w, h, 6, 11)
    m = tileable_noise(w, h, 4, 23)
    k = tileable_noise(w, h, 2, 31)
    # tongues of flame: bands that rise (v runs up the texture), bent and broken up by the noise
    y, x = np.mgrid[0:h, 0:w]
    licks = 0.5 + 0.5 * np.sin(x / w * 2 * np.pi * 5 + n * 9.0 + k * 4.0)
    heat = np.clip(licks * 0.55 + m * 0.75 + n * 0.35 - 0.55, 0, 1)
    heat = np.clip(heat * 1.9, 0, 1) ** 1.25
    rgba = np.zeros((h, w, 4))
    # grey-white so the vertex colour decides the hue; hottest near white
    rgba[..., 0] = heat
    rgba[..., 1] = heat ** 1.2
    rgba[..., 2] = heat ** 1.8
    rgba[..., 3] = np.clip(heat * 1.3, 0, 1)
    save('fire_column.png', rgba)


def flare():
    s = 128
    y, x = np.mgrid[0:s, 0:s]
    dx, dy = (x - s / 2 + 0.5) / (s / 2), (y - s / 2 + 0.5) / (s / 2)
    r = np.sqrt(dx * dx + dy * dy)
    core = np.exp(-(r / 0.08) ** 2)
    halo = np.exp(-(r / 0.35) ** 2) * 0.45
    streak = (np.exp(-(dy / 0.018) ** 2) * np.exp(-np.abs(dx) / 0.55) + np.exp(-(dx / 0.018) ** 2) * np.exp(-np.abs(dy) / 0.35) * 0.6)
    a = np.clip(core + halo + streak * 0.8, 0, 1) * np.clip(1 - r, 0, 1) ** 0.5
    rgba = np.stack([a, a, a, a], -1)
    save('flare.png', rgba)


def glow():
    s = 64
    y, x = np.mgrid[0:s, 0:s]
    r = np.sqrt((x - s / 2 + 0.5) ** 2 + (y - s / 2 + 0.5) ** 2) / (s / 2)
    a = np.clip(1 - r, 0, 1) ** 2.2
    save('glow.png', np.stack([a, a, a, a], -1))


def white():
    save('white.png', np.ones((16, 16, 4)))


if __name__ == '__main__':
    fire_column()
    flare()
    glow()
    white()
