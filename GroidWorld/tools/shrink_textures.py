"""Makes the mod's textures smaller on disk and in the jar (0.242.0). Two passes:

1. Lossless: every .png is saved again at the strongest zlib setting, and as a palette PNG when it has 256 colours or fewer (the game reads those the
   same: every pixel still decodes to the same RGBA); kept only when the pixels are identical and the file is under 97% of what it was.
2. Oversized ported textures at half size or less (HALVE, and every boss trophy's texture to at most 512 on its long side). Models address a texture by
   share of its size (block models 0-16, GeckoLib and Java models by their own declared size), and an animated strip keeps its frames when both sides
   scale alike, so nothing else changes. Our own hand-painted art is not in the list on purpose.

    python tools/shrink_textures.py [--dry]        (from GroidWorld/; needs Pillow)

Run it after porting a mod's textures; a second run changes nothing.
"""
import io, os, sys

from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets")
DRY = "--dry" in sys.argv
# path under assets/ (forward slashes) -> the longest side it may have
HALVE = {
    "groidcinematics/textures/cinder/entity/soul_of_cinder/soul_of_cinder.png": 1808,
    "groidcinematics/textures/cinder/aj_rig/lightning_square.png": 4080,
    "groidcinematics/textures/cinder/aj_rig/slb_nl_lightning/lightning_square.png": 4080,
    "groidcinematics/textures/particle/monsterexpansion/shockwave_ring_particle.png": 512,
}
TROPHY = "groidcinematics/textures/block/trophy/"
TROPHY_MAX = 512


def premult_resize(im, size):
    """Box-filtered, with colour weighted by alpha so see-through pixels do not bleed a dark fringe into their neighbours."""
    if im.mode not in ("RGBA", "LA"): return im.resize(size, Image.BOX)
    rgba = im.convert("RGBA")
    pre = rgba.convert("RGBa").resize(size, Image.BOX).convert("RGBA")
    return pre if im.mode == "RGBA" else pre.convert("LA")


def save(im):
    b = io.BytesIO()
    im.save(b, "PNG", optimize=True, compress_level=9)
    return b.getvalue()


def palette(im):
    """The image as a palette PNG if it has at most 256 RGBA colours and decodes back to the same pixels, else None."""
    if im.mode not in ("RGBA", "RGB") or im.getcolors(256) is None: return None
    rgba = im.convert("RGBA")
    cols = sorted({c for _, c in rgba.getcolors(256)})
    idx = {c: i for i, c in enumerate(cols)}
    q = Image.new("P", im.size)
    q.putdata([idx[c] for c in rgba.get_flattened_data()] if hasattr(rgba, "get_flattened_data") else [idx[c] for c in rgba.getdata()])
    q.putpalette([v for c in cols for v in c[:3]])
    b = io.BytesIO()
    q.save(b, "PNG", optimize=True, compress_level=9, transparency=bytes(c[3] for c in cols))
    return b.getvalue() if Image.open(io.BytesIO(b.getvalue())).convert("RGBA").tobytes() == rgba.tobytes() else None


def one(path, rel):
    old = os.path.getsize(path)
    im = Image.open(path)
    im.load()
    limit = HALVE.get(rel) or (TROPHY_MAX if rel.startswith(TROPHY) else None)
    lossy = False
    if limit and max(im.size) > limit:
        k = 2
        while max(im.size) // k > limit or im.size[0] % k or im.size[1] % k:
            k += 1
            if k > 16: return old, old, "kept"
        im2 = premult_resize(im, (im.size[0] // k, im.size[1] // k))
        lossy = True
    else:
        im2 = im
    data = save(im2)
    if not lossy:
        back = Image.open(io.BytesIO(data))
        if back.mode != im.mode or back.size != im.size or back.tobytes() != im.tobytes() or back.info.get("transparency") != im.info.get("transparency"):
            data = None
    pal = palette(im2)
    if pal is not None and (data is None or len(pal) < len(data)): data = pal
    if data is None or (not lossy and len(data) >= old * 0.97): return old, old, "kept"
    if not DRY:
        with open(path, "wb") as f: f.write(data)
    return old, len(data), "resized" if lossy else "repacked"


if __name__ == "__main__":
    tot = {}
    old = new = 0
    for dp, _, fn in os.walk(ROOT):
        for f in fn:
            if not f.endswith(".png"): continue
            p = os.path.join(dp, f)
            rel = os.path.relpath(p, ROOT).replace(os.sep, "/")
            try:
                a, b, kind = one(p, rel)
            except Exception as e:
                a = b = os.path.getsize(p); kind = "unreadable"
                print("  unreadable", rel, e)
            old += a; new += b
            t = tot.setdefault(kind, [0, 0]); t[0] += 1; t[1] += a - b
    print(f"textures: {old / 1048576:.1f} MB -> {new / 1048576:.1f} MB", {k: (v[0], round(v[1] / 1048576, 1)) for k, v in tot.items()}, "(dry run)" if DRY else "")
