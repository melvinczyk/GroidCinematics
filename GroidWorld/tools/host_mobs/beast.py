"""The Withered Beast wears Legendary Monsters' Withered Abomination (its model and animations are used as they are, see
legendary/host/BeastModel); this repaints the Abomination's own texture in the soul palette of Helvar's host: the wither
stone cooled to the grey of his court with a teal cast, and soul fire (Jaden's Nether Expansion's soul magma) burning in its
deepest cracks, the eyes cyan. Writes textures/entity/host/withered_beast.png and its _glow layer.
"""
import io
import os
import zipfile

from PIL import Image

LM_TEX = 'assets/legendary_monsters/textures/entity/withered_abomination/withered_abomination.png'
LM_EYES = 'assets/legendary_monsters/textures/entity/withered_abomination/glow/withered_abomination_eyes1.png'


def lum(p):
    return p[0] * 0.3 + p[1] * 0.59 + p[2] * 0.11


def build(lm_jar, sources, out_dir):
    z = zipfile.ZipFile(lm_jar)
    src = Image.open(io.BytesIO(z.read(LM_TEX))).convert('RGBA')
    eyes = Image.open(io.BytesIO(z.read(LM_EYES))).convert('RGBA')
    fire = sources.img('soulfire')
    w, h = src.size
    out, glow = Image.new('RGBA', (w, h)), Image.new('RGBA', (w, h), (0, 0, 0, 0))
    sp, op, gp, fp, ep = src.load(), out.load(), glow.load(), fire.load(), eyes.load()
    lums = sorted(lum(sp[x, y]) for y in range(h) for x in range(w) if sp[x, y][3] > 0)
    low = lums[int(len(lums) * 0.045)]
    for y in range(h):
        for x in range(w):
            p = sp[x, y]
            if p[3] == 0:
                continue
            l = lum(p) / 255
            # Helvar's cold grey, a teal cast in the shadows
            op[x, y] = (int(18 + l * 150), int(24 + l * 168), int(30 + l * 176), p[3])
            # the deepest cracks burn with soul fire (only where stone surrounds them: a vein, not a whole face)
            if lum(p) <= low:
                around = [sp[x + dx, y + dy] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)) if 0 <= x + dx < w and 0 <= y + dy < h]
                if sum(1 for q in around if q[3] > 0 and lum(q) > low * 1.25) >= 3:
                    f = fp[x % fire.width, y % fire.height]
                    c = (40, 190, 205) if f[2] < 150 else (120, 240, 245)       # soul magma's light, never its brown
                    op[x, y] = c + (255,)
                    gp[x, y] = c + (255,)
            if ep[x, y][3] > 0:
                op[x, y] = (170, 255, 250, 255)
                gp[x, y] = (170, 255, 250, 255)
    os.makedirs(out_dir, exist_ok=True)
    out.save(os.path.join(out_dir, 'withered_beast.png'))
    glow.save(os.path.join(out_dir, 'withered_beast_glow.png'))
    return out, glow
