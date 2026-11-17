"""3dixel parts -> Bedrock/GeckoLib geometry + one painted atlas (+ glowmask), so a 3dixel model can be opened and judged in Blockbench.
Frame: file = (-x, y, -z) (the model faces -z in Blockbench); rotations converted to Blockbench's (-x, -y, z) Euler ZYX (wave2_models._rot)."""
import json, math, os, sys
import numpy as np
from PIL import Image
sys.path.insert(0, os.path.expanduser("~/.claude/skills/3dixel/core"))
from render import rot_matrix

FACE = {"front": "north", "back": "south", "right": "west", "left": "east", "top": "up", "bottom": "down"}
ZF = np.diag([1.0, 1.0, -1.0])


def combined(tr):
    """One (pivot, R) for a part's transform list (same pivot only)."""
    if not tr:
        return None, np.eye(3)
    pv = np.asarray(tr[0][0], float)
    R = np.eye(3)
    for p, rot in tr:
        assert np.allclose(p, pv, atol=1e-6), "several pivots on one part"
        R = rot_matrix(*rot) @ R
    return pv, R


def angles(R):
    Rp = ZF @ R @ ZF
    y = -math.asin(max(-1, min(1, Rp[2, 0])))
    if abs(Rp[2, 0]) > 0.99999:
        x, z = math.atan2(-Rp[1, 2], Rp[1, 1]), 0.0
    else:
        x, z = math.atan2(Rp[2, 1], Rp[2, 2]), math.atan2(Rp[1, 0], Rp[0, 0])
    return [round(-math.degrees(x), 3), round(-math.degrees(y), 3), round(math.degrees(z), 3)]


class Atlas:
    def __init__(self, width=1024):
        self.w, self.x, self.y, self.row = width, 0, 0, 0
        self.items, self.cache = [], {}

    def add(self, img):
        a = np.asarray(img)
        key = (a.shape, a.tobytes())
        if key in self.cache:
            return self.cache[key]
        h, w = a.shape[:2]
        if self.x + w > self.w:
            self.x, self.y, self.row = 0, self.y + self.row, 0
        pos = (self.x, self.y)
        self.items.append((pos, a))
        self.x += w
        self.row = max(self.row, h)
        self.cache[key] = pos
        return pos

    def image(self):
        H = self.y + self.row
        H = int(2 ** math.ceil(math.log2(max(H, 16))))
        col = np.zeros((H, self.w, 4), np.uint8)
        glow = np.zeros((H, self.w, 4), np.uint8)
        for (x, y), a in self.items:
            h, w = a.shape[:2]
            rgb = np.clip(a[..., :3], 0, 1)
            al = a[..., 3] if a.shape[2] == 4 else np.ones((h, w))
            c = np.zeros((h, w, 4), np.uint8)
            c[..., :3] = (rgb * 255).round()
            c[..., 3] = np.where(al > 0.01, 255, 0)
            col[y:y + h, x:x + w] = c
            g = c.copy()
            g[..., 3] = np.where(al > 1.5, 255, 0)
            glow[y:y + h, x:x + w] = g
        return Image.fromarray(col), Image.fromarray(glow), H


def export(parts, bones, out_dir, name):
    """bones: {name: (parent or None, pivot in our coordinates)}. Every part carries part['bone']."""
    at = Atlas()
    cubes = {b: [] for b in bones}
    for p in parts:
        f, t = np.asarray(p["from"], float), np.asarray(p["to"], float)
        size = t - f
        origin = [round(-t[0], 4), round(f[1], 4), round(-t[2], 4)]
        c = {"origin": origin, "size": [round(v, 4) for v in size]}
        pv, R = combined(p["tr"])
        if pv is not None and not np.allclose(R, np.eye(3), atol=1e-7):
            c["pivot"] = [round(-pv[0], 4), round(pv[1], 4), round(-pv[2], 4)]
            c["rotation"] = angles(R)
        uv = {}
        for face, fk in FACE.items():
            img = p["tex"].get(face)
            if img is None:
                continue
            h, w = img.shape[:2]
            fw = {"north": (size[0], size[1]), "south": (size[0], size[1]), "east": (size[2], size[1]), "west": (size[2], size[1]), "up": (size[0], size[2]), "down": (size[0], size[2])}[fk]
            if min(fw) <= 0:
                continue
            u, v = at.add(img)
            uv[fk] = {"uv": [u, v], "uv_size": [w, h]}
        c["uv"] = uv
        cubes[p["bone"]].append(c)
    gb = []
    for n, (parent, pivot) in bones.items():
        b = {"name": n, "pivot": [round(-pivot[0], 4), round(pivot[1], 4), round(-pivot[2], 4)]}
        if parent:
            b["parent"] = parent
        if cubes[n]:
            b["cubes"] = cubes[n]
        gb.append(b)
    img, glow, H = at.image()
    geo = {"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + name, "texture_width": at.w, "texture_height": H,
                                                                                   "visible_bounds_width": 12, "visible_bounds_height": 8, "visible_bounds_offset": [0, 2, 0]}, "bones": gb}]}
    os.makedirs(out_dir, exist_ok=True)
    gp, tp = os.path.join(out_dir, name + ".geo.json"), os.path.join(out_dir, name + ".png")
    json.dump(geo, open(gp, "w"), indent=1)
    img.save(tp)
    glow.save(os.path.join(out_dir, name + "_glowmask.png"))
    return gp, tp
