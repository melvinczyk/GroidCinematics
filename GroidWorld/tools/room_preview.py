"""Isometric previews of structure templates, roof cut away: a quick look at a delve room without starting the game.

    python tools/room_preview.py out.png room.nbt [room2.nbt ...] [--cut N] [--from nw|se] [--scale 6]

Each template is drawn from above at an angle with everything higher than --cut blocks above its lowest walkable floor removed (default: the room's
interior height minus two, so the vault is gone). Block colours are the average of their texture (ours, then vanilla's from the Forge Gradle cache);
unknown blocks get a grey. Jigsaws are drawn red, Archaion's spawn concrete as it is, data markers (structure blocks) magenta.
"""
import argparse, glob, gzip, io, os, struct, zipfile
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
OURS = os.path.join(HERE, "..", "src", "main", "resources", "assets", "groidcinematics", "textures", "block")
VANILLA = glob.glob(os.path.expanduser("~/.gradle/caches/forge_gradle/minecraft_repo/versions/1.20.1/client-extra.jar"))
AIR = {"minecraft:air", "minecraft:cave_air", "minecraft:void_air", "minecraft:structure_void"}
SPECIAL = {"minecraft:jigsaw": (220, 40, 40), "minecraft:structure_block": (230, 40, 230), "minecraft:water": (50, 90, 200), "minecraft:lava": (240, 120, 20),
           "minecraft:redstone_block": (200, 20, 20)}


def _rd(f, t):
    if t == 1: return struct.unpack(">b", f.read(1))[0]
    if t == 2: return struct.unpack(">h", f.read(2))[0]
    if t == 3: return struct.unpack(">i", f.read(4))[0]
    if t == 4: return struct.unpack(">q", f.read(8))[0]
    if t == 5: return struct.unpack(">f", f.read(4))[0]
    if t == 6: return struct.unpack(">d", f.read(8))[0]
    if t == 7: n = struct.unpack(">i", f.read(4))[0]; return f.read(n)
    if t == 8: n = struct.unpack(">H", f.read(2))[0]; return f.read(n).decode("utf8", "replace")
    if t == 9:
        et = f.read(1)[0]; n = struct.unpack(">i", f.read(4))[0]; return [_rd(f, et) for _ in range(n)]
    if t == 10:
        d = {}
        while True:
            ct = f.read(1)[0]
            if ct == 0: return d
            k = _rd(f, 8); d[k] = _rd(f, ct)
    if t == 11: n = struct.unpack(">i", f.read(4))[0]; return list(struct.unpack(">%di" % n, f.read(4 * n)))
    if t == 12: n = struct.unpack(">i", f.read(4))[0]; return list(struct.unpack(">%dq" % n, f.read(8 * n)))


def load(path):
    f = io.BytesIO(gzip.open(path).read()); f.read(1); _rd(f, 8); r = _rd(f, 10)
    pal = r.get("palette") or r["palettes"][0]
    g = {}
    for b in r["blocks"]:
        n = pal[b["state"]]["Name"]
        if n not in AIR: g[tuple(b["pos"])] = n
    return tuple(r["size"]), g


_tex, _vz = {}, None


def colour(name):
    if name in _tex: return _tex[name]
    global _vz
    if name in SPECIAL: _tex[name] = SPECIAL[name]; return SPECIAL[name]
    ns, _, n = name.partition(":")
    base = n
    for suf in ("_stairs", "_slab", "_wall", "_fence", "_pane", "_trapdoor", "_button", "_pressure_plate", "_carpet"):
        if base.endswith(suf): base = base[: -len(suf)]
    cands = [n, base, base + "s", base.replace("brick", "bricks"), base.replace("tile", "tiles"), n + "_top", base + "_top", base + "_side", base + "_planks"]
    files = []
    if ns == "groidcinematics":
        for c in cands:
            if c.startswith("asterion_"): files += [os.path.join(OURS, "asterion", c[9:] + ".png")]
            files += [os.path.join(OURS, "archaion", c + ".png"), os.path.join(OURS, c + ".png")]
    rgb = None
    for p in files:
        if os.path.exists(p): rgb = _avg(Image.open(p)); break
    if rgb is None and ns == "minecraft" and VANILLA:
        if _vz is None: _vz = zipfile.ZipFile(VANILLA[0])
        for c in cands:
            try: rgb = _avg(Image.open(io.BytesIO(_vz.read(f"assets/minecraft/textures/block/{c}.png")))); break
            except KeyError: pass
    if rgb is None:
        h = hash(name) & 0xffffff
        rgb = (90 + (h & 63), 90 + ((h >> 6) & 63), 90 + ((h >> 12) & 63))
    _tex[name] = rgb
    return rgb


def _avg(im):
    im = im.convert("RGBA")
    w = im.width; im = im.crop((0, 0, w, w))
    px = [p for p in im.getdata() if p[3] > 40]
    if not px: return (128, 128, 128)
    return tuple(sum(p[i] for p in px) // len(px) for i in range(3))


def render(path, cut=None, view="se", s=6):
    (sx, sy, sz), g = load(path)
    if cut is None:
        ys = sorted(y for (x, y, z) in g if g.get((x, y + 1, z)) is None and g.get((x, y + 2, z)) is None and 1 < x < sx - 2 and 1 < z < sz - 2)
        floor = ys[len(ys) // 10] if ys else 0
        cut = floor + max(4, int((sy - floor) * 0.7))
    if view == "nw": g = {(sx - 1 - x, y, sz - 1 - z): n for (x, y, z), n in g.items()}
    W = (sx + sz) * s + 40; H = (sx + sz) * s // 2 + cut * s + 60
    im = Image.new("RGB", (W, H), (24, 24, 30)); d = ImageDraw.Draw(im)
    ox, oy = sz * s + 20, cut * s + 30
    order = sorted((p for p in g if p[1] <= cut), key=lambda p: (p[0] + p[2], p[1]))
    for (x, y, z) in order:
        top = (x, y + 1, z) not in g or y == cut
        left = (x, y, z + 1) not in g
        right = (x + 1, y, z) not in g
        if not (top or left or right): continue
        r, gg, b = colour(g[(x, y, z)])
        px = ox + (x - z) * s; py = oy + (x + z) * s // 2 - y * s
        if top: d.polygon([(px, py), (px + s, py + s // 2), (px, py + s), (px - s, py + s // 2)], fill=(r, gg, b))
        if left: d.polygon([(px - s, py + s // 2), (px, py + s), (px, py + 2 * s), (px - s, py + s + s // 2)], fill=(r * 7 // 10, gg * 7 // 10, b * 7 // 10))
        if right: d.polygon([(px + s, py + s // 2), (px, py + s), (px, py + 2 * s), (px + s, py + s + s // 2)], fill=(r * 5 // 10, gg * 5 // 10, b * 5 // 10))
    d.text((8, 6), f"{os.path.basename(path)}  {sx}x{sy}x{sz}  cut y{cut}  from {view}", fill=(230, 230, 230))
    return im


if __name__ == "__main__":
    a = argparse.ArgumentParser()
    a.add_argument("out"); a.add_argument("rooms", nargs="+")
    a.add_argument("--cut", type=int); a.add_argument("--from", dest="view", default="se"); a.add_argument("--scale", type=int, default=6)
    o = a.parse_args()
    ims = [render(p, o.cut, o.view, o.scale) for p in o.rooms]
    cols = min(3, len(ims)); rows = (len(ims) + cols - 1) // cols
    cw = max(i.width for i in ims); ch = max(i.height for i in ims)
    sheet = Image.new("RGB", (cw * cols, ch * rows), (24, 24, 30))
    for k, i in enumerate(ims): sheet.paste(i, ((k % cols) * cw, (k // cols) * ch))
    sheet.save(o.out)
    print(o.out, sheet.size)
