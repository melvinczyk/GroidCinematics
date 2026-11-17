"""Load a Bedrock/GeckoLib .geo.json + its texture into 3dixel parts, so a source model can be looked at (and kit-bashed) with its real paint."""
import json, os, sys
import numpy as np
from PIL import Image
sys.path.insert(0, os.path.expanduser("~/.claude/skills/3dixel/core"))
from kit import part, face_size
sys.path.insert(0, os.path.expanduser("~/.claude/skills/3dixel/core"))

FACEMAP = {"front": "north", "back": "south", "right": "west", "left": "east", "top": "up", "bottom": "down"}


def crop(img, uv, size, want_h, want_w):
    u, v = uv
    w, h = size
    x0, x1 = (u, u + w) if w >= 0 else (u + w, u)
    y0, y1 = (v, v + h) if h >= 0 else (v + h, v)
    c = img[int(round(y0)):int(round(y1)), int(round(x0)):int(round(x1))]
    if w < 0: c = c[:, ::-1]
    if h < 0: c = c[::-1]
    if c.size == 0:
        return None
    if c.shape[0] != want_h or c.shape[1] != want_w:
        ys = (np.arange(want_h) * c.shape[0] / want_h).astype(int)
        xs = (np.arange(want_w) * c.shape[1] / want_w).astype(int)
        c = c[ys][:, xs]
    return c


def boxuv(uv, s):
    u, v = uv; w, h, d = s
    return {"up": ([u + d, v], [w, d]), "down": ([u + d + w, v], [w, -d]), "west": ([u + d + w, v + d], [d, h]),
            "north": ([u + d, v + d], [w, h]), "east": ([u, v + d], [d, h]), "south": ([u + d + w + d, v + d], [w, h])}


def load(geo, tex, only=None, skip=(), sx=(1, 1, 1), rot_sign=(1, 1, 1), override=None):
    g = json.load(open(geo))["minecraft:geometry"][0]
    img = np.array(Image.open(tex).convert("RGBA")).astype(float) / 255
    bones = {b["name"]: dict(b) for b in g["bones"]}
    for k, v in (override or {}).items():
        bones[k]["rotation"] = v
    M = lambda p: (-p[0], p[1], -p[2])

    def chain(name):
        out = []
        while name:
            b = bones[name]
            out.append(b)
            name = b.get("parent")
        return out

    parts = []
    for b in bones.values():
        if only is not None and b["name"] not in only:
            continue
        if b["name"] in skip:
            continue
        for c in b.get("cubes", []):
            o, s = c["origin"], c["size"]
            f = (-(o[0] + s[0]), o[1], -(o[2] + s[2]))
            t = (-o[0], o[1] + s[1], -o[2])
            uv = c["uv"]
            if not isinstance(uv, dict):
                uv = {k: dict(zip(("uv", "uv_size"), v)) for k, v in boxuv(uv, s).items()}
            tx = {}
            for face, bf in FACEMAP.items():
                e = uv.get(bf)
                if not e:
                    continue
                h, w = face_size(f, t, face)
                cr = crop(img, e["uv"], e.get("uv_size", [w, h]), h, w)
                if cr is not None:
                    tx[face] = cr
            for face, other in (("front", "back"), ("back", "front"), ("left", "right"), ("right", "left"), ("top", "bottom"), ("bottom", "top")):
                if face not in tx and other in tx:
                    tx[face] = tx[other]
            tr = []

            def rots(pv, rot):
                rx, ry, rz = (rot_sign[i] * rot[i] for i in range(3))
                pv = M(pv)
                return [(pv, (rx, 0, 0)), (pv, (0, ry, 0)), (pv, (0, 0, rz))]
            if c.get("rotation"):
                tr += rots(c.get("pivot", o), c["rotation"])
            for bb in chain(b["name"]):
                if bb.get("rotation"):
                    tr += rots(bb["pivot"], bb["rotation"])
            p = part(f, t, tx, tr)
            if 0 in s:
                p["double"] = True
            p["bone"] = b["name"]
            parts.append(p)
    return parts


def drop_to_ground(parts):
    import render
    lo = render.points(parts)[:, 1].min()
    for p in parts:
        p["from"] = (p["from"][0], p["from"][1] - lo, p["from"][2])
        p["to"] = (p["to"][0], p["to"][1] - lo, p["to"][2])
        p["tr"] = [((pv[0], pv[1] - lo, pv[2]), r) for pv, r in p["tr"]]
    return parts


def move(parts, dx=0, dy=0, dz=0):
    for p in parts:
        p["from"] = (p["from"][0] + dx, p["from"][1] + dy, p["from"][2] + dz)
        p["to"] = (p["to"][0] + dx, p["to"][1] + dy, p["to"][2] + dz)
        p["tr"] = [((pv[0] + dx, pv[1] + dy, pv[2] + dz), r) for pv, r in p["tr"]]
    return parts


def turn(parts, pivot, rot):
    for p in parts:
        p["tr"] = p["tr"] + [(tuple(pivot), tuple(rot))]
    return parts
