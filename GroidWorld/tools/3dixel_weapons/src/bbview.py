"""python3 bbview.py <model.json> <texture.png> <out.png> [scale] - paint a Blockbench model's front view (orthographic, +z toward the
camera) with per-pixel texture sampling, so a pack's item model can be looked at without the game."""
import json
import sys

from PIL import Image

model = json.load(open(sys.argv[1]))
tex = Image.open(sys.argv[2]).convert("RGBA")
out_path = sys.argv[3]
scale = int(sys.argv[4]) if len(sys.argv) > 4 else 16
W = tex.width

els = model["elements"]
xs = [e["from"][0] for e in els] + [e["to"][0] for e in els]
ys = [e["from"][1] for e in els] + [e["to"][1] for e in els]
zs = [e["from"][2] for e in els] + [e["to"][2] for e in els]
print("bounds x", min(xs), max(xs), "y", min(ys), max(ys), "z", min(zs), max(zs), "elements", len(els))

x0, x1 = min(xs) - 1, max(xs) + 1
y0, y1 = min(ys) - 1, max(ys) + 1
w, h = int((x1 - x0) * scale), int((y1 - y0) * scale)
img = Image.new("RGBA", (w, h), (24, 26, 32, 255))
px = img.load()


def texel(u, v):
    # Minecraft UVs are in 0..16 whatever the texture resolution
    return tex.getpixel((int(u / 16 * W) % W, int(v / 16 * tex.height) % tex.height))


# faces sorted far to near along z: only the south (+z) and the sides matter for the front view
order = {"north": 0, "east": 1, "west": 1, "up": 1, "down": 1, "south": 2}
for e in sorted(els, key=lambda e: (max(e["from"][2], e["to"][2]), order.get("north", 0))):
    f, t = e["from"], e["to"]
    z = max(f[2], t[2])
    for name, face in e["faces"].items():
        if name not in ("south", "east", "west", "up", "down"):
            continue
        uv = face["uv"]
        u0, v0, u1, v1 = uv
        # the face's own extent on screen, ignoring model rotations (they are tiny here)
        if name in ("south", "north"):
            ax0, ax1, ay0, ay1 = min(f[0], t[0]), max(f[0], t[0]), min(f[1], t[1]), max(f[1], t[1])
        elif name in ("east", "west"):
            ax0, ax1, ay0, ay1 = min(f[2], t[2]), max(f[2], t[2]), min(f[1], t[1]), max(f[1], t[1])
        else:
            ax0, ax1, ay0, ay1 = min(f[0], t[0]), max(f[0], t[0]), min(f[2], t[2]), max(f[2], t[2])
        for sy in range(int((ay1 - ay0) * scale)):
            for sx in range(int((ax1 - ax0) * scale)):
                u = u0 + (u1 - u0) * (sx / max(1, int((ax1 - ax0) * scale)))
                v = v1 + (v0 - v1) * (sy / max(1, int((ay1 - ay0) * scale)))
                if name in ("east", "west"):
                    v = v0 + (v1 - v0) * (sy / max(1, int((ay1 - ay0) * scale)))
                r, g, b, a = texel(u, v)
                if a < 8:
                    continue
                X = int((ax0 - x0) * scale) + sx
                Y = int((y1 - ay1) * scale) + sy
                if 0 <= X < w and 0 <= Y < h:
                    px[X, Y] = (r, g, b, 255)
img.save(out_path)
print("wrote", out_path, img.size)
