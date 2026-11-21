"""A contact sheet of trophy statues, rendered offline from their OBJ and texture (no game, no Blockbench): front and three-quarter views, flat-lit,
painter-sorted. For checking that a trophy is the part it should be (docs/TROPHIES.md). From GroidWorld/:
    python tools/trophy_sheet.py out.png <trophy id> [<trophy id> ...]"""
import sys, os, math
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
ASSETS = os.path.join(HERE, "../src/main/resources/assets/groidcinematics")


def load(tid):
    vs, vts, faces, mtl_tex = [], [], [], {}
    obj = os.path.join(ASSETS, "models/block/trophy", tid + ".obj")
    mtl = obj[:-4] + ".mtl"
    cur = None
    if os.path.exists(mtl):
        for line in open(mtl):
            p = line.split()
            if p and p[0] == "newmtl": cur = p[1]
            if p and p[0] == "map_Kd": mtl_tex[cur] = p[1]
    use = None
    for line in open(obj):
        p = line.split()
        if not p: continue
        if p[0] == "v": vs.append(tuple(map(float, p[1:4])))
        elif p[0] == "vt": vts.append(tuple(map(float, p[1:3])))
        elif p[0] == "usemtl": use = p[1]
        elif p[0] == "f":
            idx = [tuple(int(k) - 1 if k else -1 for k in (q.split("/") + [""])[:2]) for q in p[1:]]
            faces.append((use, idx))
    tex = {}
    for m, path in mtl_tex.items():
        ns, _, rest = path.partition(":")
        f = os.path.join(HERE, "../src/main/resources/assets", ns if rest else "groidcinematics", "textures", (rest or ns) + ".png")
        if os.path.exists(f): tex[m] = Image.open(f).convert("RGBA")
    if not tex:
        f = os.path.join(ASSETS, "textures/block/trophy", tid + ".png")
        if os.path.exists(f): tex[None] = Image.open(f).convert("RGBA")
    return vs, vts, faces, tex


def render(tid, yaw, size=260):
    vs, vts, faces, tex = load(tid)
    if not vs: return Image.new("RGBA", (size, size), (40, 40, 48, 255))
    cy, sy = math.cos(math.radians(yaw)), math.sin(math.radians(yaw))
    pitch = math.radians(-12)
    cp, sp = math.cos(pitch), math.sin(pitch)
    def tf(v):
        x, y, z = v
        x, z = x * cy - z * sy, x * sy + z * cy
        y, z = y * cp - z * sp, y * sp + z * cp
        return x, y, z
    P = [tf(v) for v in vs]
    xs, ys = [p[0] for p in P], [p[1] for p in P]
    span = max(max(xs) - min(xs), max(ys) - min(ys)) or 1
    k = size * 0.82 / span
    ox, oy = size / 2 - (max(xs) + min(xs)) / 2 * k, size / 2 + (max(ys) + min(ys)) / 2 * k
    img = Image.new("RGBA", (size, size), (40, 40, 48, 255))
    d = ImageDraw.Draw(img)
    order = []
    for m, idx in faces:
        pts = [P[i] for i, _ in idx]
        zc = sum(p[2] for p in pts) / len(pts)
        order.append((zc, m, idx, pts))
    order.sort(key=lambda o: -o[0])                 # far first (the camera looks along -z after the turn: nearer is smaller z)
    for zc, m, idx, pts in order:
        t = tex.get(m) or next(iter(tex.values()), None)
        a, b, c = pts[0], pts[1], pts[2]
        n = ((b[1] - a[1]) * (c[2] - a[2]) - (b[2] - a[2]) * (c[1] - a[1]), (b[2] - a[2]) * (c[0] - a[0]) - (b[0] - a[0]) * (c[2] - a[2]), (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0]))
        nl = math.sqrt(sum(q * q for q in n)) or 1
        shade = 0.6 + 0.4 * abs(n[2] / nl * 0.7 + n[1] / nl * 0.3)
        uv = [vts[j] if 0 <= j < len(vts) else (0, 0) for _, j in idx]
        if t is None or len(pts) != 4:
            d.polygon([(ox + p[0] * k, oy - p[1] * k) for p in pts], fill=(150, 150, 150, 255)); continue
        nu = max(1, min(24, round(max(abs(uv[1][0] - uv[0][0]), abs(uv[2][0] - uv[1][0])) * t.width)))
        nv = max(1, min(24, round(max(abs(uv[3][1] - uv[0][1]), abs(uv[2][1] - uv[1][1])) * t.height)))
        def lerp4(q, s_, t_):
            top = [q[0][i] + (q[1][i] - q[0][i]) * s_ for i in range(len(q[0]))]
            bot = [q[3][i] + (q[2][i] - q[3][i]) * s_ for i in range(len(q[0]))]
            return [top[i] + (bot[i] - top[i]) * t_ for i in range(len(q[0]))]
        for i in range(nu):
            for j in range(nv):
                cu, cv = lerp4(uv, (i + 0.5) / nu, (j + 0.5) / nv)
                col = t.getpixel((min(t.width - 1, max(0, int(cu * t.width))), min(t.height - 1, max(0, int((1 - cv) * t.height)))))
                if col[3] < 30: continue
                corners = [lerp4(pts, i / nu, j / nv), lerp4(pts, (i + 1) / nu, j / nv), lerp4(pts, (i + 1) / nu, (j + 1) / nv), lerp4(pts, i / nu, (j + 1) / nv)]
                d.polygon([(ox + p[0] * k, oy - p[1] * k) for p in corners], fill=tuple(int(ch * shade) for ch in col[:3]) + (255,))
    return img


if __name__ == "__main__":
    out, ids = sys.argv[1], sys.argv[2:]
    cell = 260
    sheet = Image.new("RGB", (cell * 2 * 4, (cell + 22) * ((len(ids) + 3) // 4)), (24, 24, 30))
    dr = ImageDraw.Draw(sheet)
    for i, tid in enumerate(ids):
        x, y = (i % 4) * cell * 2, (i // 4) * (cell + 22)
        sheet.paste(render(tid, 0), (x, y + 22))
        sheet.paste(render(tid, 35), (x + cell, y + 22))
        dr.text((x + 6, y + 4), tid.replace("_trophy", ""), fill=(230, 220, 200))
    sheet.save(out)
    print(out, len(ids))
