"""Bedrock geo + box-UV texture -> 3dixel parts (core frame: x kept, z mirrored, the inverse of dwemer_redesign/export.py), for before/after sheets
and for reading a host rig's bones. Usage: python geoload.py <ident> <out.png>   (renders the current delve model)."""
import json, os, sys
import numpy as np
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(os.path.dirname(HERE), "dwemer_redesign"))
sys.path.insert(0, os.path.expanduser("~/.claude/skills/3dixel/core"))
from export import PM, rz, ry, rx
from dw import euler
from render import rot_matrix

A = os.path.join(os.path.dirname(os.path.dirname(HERE)), "src", "main", "resources", "assets", "groidcinematics")


def _R(rot):
    a, b, c = -rot[0], -rot[1], rot[2]
    return PM @ (rz(c) @ ry(b) @ rx(a)) @ PM


def load(ident, tex=None):
    g = json.load(open(os.path.join(A, "geo", "delve", ident + ".geo.json")))["minecraft:geometry"][0]
    img = np.asarray(Image.open(tex or os.path.join(A, "textures", "entity", "delve", ident + ".png")).convert("RGBA"), float) / 255
    W, H = g["description"]["texture_width"], g["description"]["texture_height"]
    sx, sy = img.shape[1] / W, img.shape[0] / H
    bones = {b["name"]: b for b in g["bones"]}
    parts = []

    def chain(name):
        out = []
        while name:
            b = bones[name]
            if b.get("rotation"): out.append(((b["pivot"][0], b["pivot"][1], -b["pivot"][2]), euler(_R(b["rotation"]))))
            name = b.get("parent")
        return out

    for b in g["bones"]:
        for c in b.get("cubes", []):
            o, s = c["origin"], c["size"]; inf = c.get("inflate", 0)
            f = (o[0] - inf, o[1] - inf, -(o[2] + s[2]) - inf); t = (o[0] + s[0] + inf, o[1] + s[1] + inf, -o[2] + inf)
            dx, dy, dz = [max(1, int(round(v))) for v in s]
            texd = {}
            if isinstance(c.get("uv"), list):
                u, v = c["uv"]
                faces = {"front": (u + dz, v + dz, dx, dy, 1), "back": (u + 2 * dz + dx, v + dz, dx, dy, 1), "right": (u, v + dz, dz, dy, 1),
                         "left": (u + dz + dx, v + dz, dz, dy, 1), "top": (u + dz, v, dx, dz, 0), "bottom": (u + dz + dx, v, dx, dz, 0)}
                for k, (fu, fv, fw, fh, fl) in faces.items():
                    x0, y0 = int(round(fu * sx)), int(round(fv * sy))
                    a = img[y0:y0 + int(round(fh * sy)), x0:x0 + int(round(fw * sx))]
                    if a.size == 0: continue
                    if fl: a = a[:, ::-1]
                    if c.get("mirror"): a = a[:, ::-1]
                    texd[k] = a.copy()
            tr = []
            if c.get("rotation"):
                pv = c.get("pivot", [0, 0, 0]); tr.append(((pv[0], pv[1], -pv[2]), euler(_R(c["rotation"]))))
            tr += chain(b["name"])
            parts.append({"from": f, "to": t, "tex": texd, "tr": tr, "g": b["name"], "double": True})
    return parts


if __name__ == "__main__":
    import render
    parts = load(sys.argv[1])
    v = render.fit(parts, (360, 360), 24)
    ims = [render.shot(parts, y, (360, 360), v) for y in (-35, 180 + 35, 90)]
    sheet = Image.new("RGB", (360 * 3, 360))
    for i, im in enumerate(ims): sheet.paste(im, (360 * i, 0))
    sheet.save(sys.argv[2])
