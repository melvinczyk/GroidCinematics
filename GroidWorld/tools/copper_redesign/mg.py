"""Magnetic Caves kit (on top of cu.py): galena (lead-grey cubic blocks, shadows to violet, lights to cool silver), the two poles (scarlet,
azure: painted magnet steel, a lit edge and a dark tip band), galena fur (locks combed back and down) and pale crackle glass. Registered as
cu.EXTRA painters, so B(..., "galena") etc. work like the copper ones."""
import numpy as np
import cu
from cu import *  # noqa: F401,F403

GALENA = R((18, 16, 30), (30, 28, 46), (44, 42, 62), (58, 58, 78), (72, 74, 94), (88, 92, 110), (106, 112, 128), (128, 134, 150),
           (156, 162, 176), (192, 198, 210))
SCARLET = R((50, 10, 24), (92, 18, 30), (136, 28, 36), (176, 44, 42), (210, 70, 54), (236, 110, 80), (252, 160, 120))
AZURE = R((14, 22, 64), (22, 44, 110), (32, 76, 158), (48, 112, 198), (78, 152, 228), (126, 194, 246), (190, 230, 255))
FUR = R((16, 14, 26), (26, 24, 40), (38, 38, 56), (52, 54, 72), (68, 72, 90), (86, 92, 108), (108, 114, 130), (134, 140, 154))
GLASS = R((40, 110, 140), (70, 160, 190), (120, 210, 230), (190, 240, 250))


def galena(h, w, face, seed, pitch=(4, 4), d=0, band=None, **_):
    """Galena blocks: cubic cleavage, a seam a tone down, a bright corner on some lit blocks (the metallic sheen), no verdigris."""
    img = copper(h, w, face, seed, pitch=pitch, d=d, rivets=False, verd=False, band=band, ramp=GALENA)
    if min(h, w) >= 4:
        px, py = pitch
        for y in range(1, h - 1, py):
            for x in range(1, w - 1, px):
                if (x / w + y / h) < 0.8 and hsh(x, y, seed) > 0.45:
                    img[y, x + (y // py % 2) * (px // 2) if x + (y // py % 2) * (px // 2) < w - 1 else x, :3] = GALENA[min(9, 7 + BASE[face] + d + 1)]
    return img


def _pole(ramp):
    def paint(h, w, face, seed, d=0, tip=None, **_):
        """Magnet steel: lit from the upper left, a lit edge, a dark groove band at the tip end ('tip': row from the top, or -1 for none)."""
        n = len(ramp); base = n - 3 + BASE[face] + d
        idx = base + light(h, w)
        if w >= 2: idx[:, 0] += 1
        if h >= 3 and face not in ("top", "bottom"):
            r = h - 2 if tip is None else tip
            if 0 <= r < h: idx[r, :] -= 2
        return rgba(idx, ramp)
    return paint


def fur(h, w, face, seed, d=0, **_):
    """Galena fur: locks two wide combed down (side) or back (top), each lock lit at its root and dark at its tip; the light map over it."""
    n = len(FUR); base = n - 3 + BASE[face] + d
    idx = base + light(h, w)
    for y in range(h):
        for x in range(w):
            k = (y + (x // 2) * 2 + seed) % 4
            if k == 3: idx[y, x] -= 1
            elif k == 0 and (x // 2 + seed) % 3 != 0: idx[y, x] += 1
    return rgba(idx, FUR)


def glass(h, w, face, seed, **_):
    """Pale crackle glass (translucent): a lit rim, clear middle, a few frozen arc lines."""
    img = np.zeros((h, w, 4))
    img[..., :3] = GLASS[1]; img[..., 3] = 0.35
    img[0, :, :3] = GLASS[2]; img[:, 0, :3] = GLASS[2]; img[0, :, 3] = 0.6; img[:, 0, 3] = 0.6
    return img


cu.EXTRA.update({"galena": galena, "scarlet": _pole(SCARLET), "azure": _pole(AZURE), "fur": fur, "glass": glass})


def lensimg(h, w, ramp):
    """A lens: a dark rim, the lit iris, a white glint in the upper left. Unlit."""
    img = np.ones((h, w, 4))
    for y in range(h):
        for x in range(w):
            edge = x in (0, w - 1) or y in (0, h - 1)
            img[y, x] = (*GALENA[1], 1.0) if edge else (*ramp[-2 if (x + y) < (w + h) / 2 else -4], 2.0)
    if h >= 4 and w >= 4: img[1, 1] = (*ramp[-1], 2.0); img[h // 2, w // 2] = (*GALENA[0], 2.0)
    return img


def old_bones(ident):
    """The old rig as BONES (pivots in core coords, rest rotations kept as file angles) for a host whose bones carry rotations."""
    import json
    g = json.load(open(os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))), "src", "main", "resources",
                                    "assets", "groidcinematics", "geo", "delve", ident + ".geo.json")))["minecraft:geometry"][0]
    return {b["name"]: (b.get("parent"), (b["pivot"][0], b["pivot"][1], -b["pivot"][2]), b.get("rotation")) for b in g["bones"]}


def rest(P, bones):
    """For previews: pose parts built in their bones' unrotated frames by the bones' rest rotations (own first, then the parents')."""
    from geoload import _R
    for p in P:
        name = p["g"]; tr = list(p["tr"])
        while name:
            par, pv, rot = bones[name][:3] if len(bones[name]) > 2 else (*bones[name], None)
            if rot: tr.append((pv, euler(_R(rot))))
            name = par
        p["tr"] = tr
    return P


FERRO = R((6, 6, 14), (12, 12, 24), (20, 20, 36), (30, 32, 52), (44, 50, 74), (70, 84, 116), (130, 156, 200), (200, 220, 250))


def ferro(h, w, face, seed, d=0, **_):
    """Ferrofluid: near black, glossy. One soft highlight streak in the light, ripples a tone up across the middle, a dark lower rim."""
    base = 2 + BASE[face] + d
    idx = np.full((h, w), base)
    for y in range(h):
        for x in range(w):
            if (x + 2 * y + seed) % 7 == 0 and y < h - 1: idx[y, x] += 1
    if face != "bottom" and h >= 3 and w >= 3:
        yy = max(0, h // 4)
        for x in range(1, max(2, w // 2)):
            idx[yy, x] = 5 if x < w // 3 else 4
        idx[yy + 1, 1] = 4
    if face not in ("top", "bottom"): idx[-1, :] = max(0, base - 2)
    return rgba(np.clip(idx, 0, 7), FERRO)


cu.EXTRA["ferro"] = ferro
