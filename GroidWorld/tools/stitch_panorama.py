"""Six cube faces (Minecraft panorama order: 0 front, 1 right, 2 back, 3 left, 4 up, 5 down; 90 degrees across)
into one equirectangular picture, for a viewer (or a title screen).

    python tools/stitch_panorama.py run/screenshots out.png [width]
"""
import sys
import numpy as np
from PIL import Image

src, out = sys.argv[1], sys.argv[2]
W = int(sys.argv[3]) if len(sys.argv) > 3 else 4096
H = W // 2
def square(i):
    # the window is not square: the vertical field of view is the 90 degrees, so keep the middle h x h
    im = Image.open(f"{src}/panorama_{i}.png").convert("RGB")
    w, h = im.size
    k = min(w, h)
    return np.asarray(im.crop(((w - k) // 2, (h - k) // 2, (w - k) // 2 + k, (h - k) // 2 + k)))


faces = [square(i) for i in range(6)]
n = faces[0].shape[0]

lon = (np.arange(W) + 0.5) / W * 2 * np.pi - np.pi          # -pi (behind-left) .. pi; 0 = front
lat = np.pi / 2 - (np.arange(H) + 0.5) / H * np.pi
lon, lat = np.meshgrid(lon, lat)
# direction: x right, y up, z forward (front face looks down +z)
x, y, z = np.cos(lat) * np.sin(lon), np.sin(lat), np.cos(lat) * np.cos(lon)
ax, ay, az = np.abs(x), np.abs(y), np.abs(z)
img = np.zeros((H, W, 3), np.uint8)


def put(mask, face, u, v):
    # u, v in -1..1 across the face (v down); nearest texel
    px = np.clip(((u + 1) / 2 * n).astype(int), 0, n - 1)
    py = np.clip(((v + 1) / 2 * n).astype(int), 0, n - 1)
    img[mask] = faces[face][py[mask], px[mask]]


with np.errstate(divide="ignore", invalid="ignore"):
    m = (az >= ax) & (az >= ay) & (z > 0); put(m, 0, x / az, -y / az)            # front
    m = (ax >= az) & (ax >= ay) & (x > 0); put(m, 3, -z / ax, -y / ax)           # right of front is the file's "left" (yaw +90 turns left)
    m = (az >= ax) & (az >= ay) & (z < 0); put(m, 2, -x / az, -y / az)           # back
    m = (ax >= az) & (ax >= ay) & (x < 0); put(m, 1, z / ax, -y / ax)
    m = (ay >= ax) & (ay >= az) & (y > 0); put(m, 4, x / ay, z / ay)             # up
    m = (ay >= ax) & (ay >= az) & (y < 0); put(m, 5, x / ay, -z / ay)            # down
Image.fromarray(img).save(out)
print("wrote", out, img.shape)
