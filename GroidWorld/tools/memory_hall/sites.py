"""Finds stele sites in the shipped hall.nbt: a flat 3x3 floor with `CLEAR` free blocks above it, reachable on foot from the Flame. Prints them by walking
distance and draws them over the plan (PNG path as argv[1]). Run from GroidWorld/tools/memory_hall."""
import sys, os, collections, hashlib
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from nbtio import Grid

HALL = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources/data/groidcinematics/structures/memory/hall.nbt")
SOFT = ("air", "carpet", "candle", "torch", "lantern", "button", "plate", "banner", "fire", "vine", "fern", "grass", "flower", "thistle", "bush", "skull", "head", "chain",
        "light", "snow", "layer", "water", "bs_", "sign", "rail", "ladder", "cobweb", "pot", "bars")
FLAME = (64, 9, 71)
CLEAR = 6


def load():
    g = Grid.load(HALL)
    solid = set()
    for p, s in g.S.items():
        n = s.split("[")[0].split(":")[1]
        if not any(k in n for k in SOFT):
            solid.add(p)
    return g, solid


def walk(solid, size):
    """BFS over standing cells (x,y,z): a solid block below, two free above; steps up/down by 1."""
    W, H, L = size
    def stand(x, y, z):
        return (x, y - 1, z) in solid and (x, y, z) not in solid and (x, y + 1, z) not in solid
    start = (FLAME[0] + 3, FLAME[1] + 2, FLAME[2])
    for dy in range(-3, 4):
        if stand(start[0], start[1] + dy, start[2]):
            start = (start[0], start[1] + dy, start[2]); break
    dist = {start: 0}
    q = collections.deque([start])
    while q:
        x, y, z = q.popleft()
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            for dy in (0, 1, -1):
                n = (x + dx, y + dy, z + dz)
                if n in dist or not (0 <= n[0] < W and 0 <= n[2] < L): continue
                if stand(*n) and (dy != 1 or (x, y + 2, z) not in solid):
                    dist[n] = dist[(x, y, z)] + 1
                    q.append(n)
    return dist


def sites(solid, dist, clear=CLEAR):
    out = []
    cells = {}
    for (x, y, z), d in dist.items():
        cells.setdefault((x, z), []).append((y, d))
    for (x, z), lst in cells.items():
        for y, d in lst:
            ok = True
            for i in (-1, 0, 1):
                for j in (-1, 0, 1):
                    if (x + i, y - 1, z + j) not in solid: ok = False; break
                    if any((x + i, y + k, z + j) in solid for k in range(0, clear)): ok = False; break
                if not ok: break
            if ok: out.append((d, x, y, z))
    return sorted(out)


if __name__ == "__main__":
    g, solid = load()
    dist = walk(solid, g.size)
    print("walkable cells", len(dist))
    s = sites(solid, dist)
    print("sites", len(s))
    if len(sys.argv) > 1:
        from PIL import Image, ImageDraw
        W, H, L = g.size
        S = 6
        im = Image.new("RGB", (W * S, L * S), (10, 10, 20)); d = ImageDraw.Draw(im)
        top = {}
        for (x, y, z), st in g.S.items():
            if (x, z) not in top or y > top[(x, z)][0]: top[(x, z)] = (y, st)
        for (x, z), (y, st) in top.items():
            h = int(hashlib.md5(st.split("[")[0].encode()).hexdigest()[:6], 16)
            k = 0.25 + y / 80
            d.rectangle([x * S, z * S, x * S + S - 1, z * S + S - 1], fill=tuple(min(255, int(c * k)) for c in (60 + (h >> 16 & 127), 60 + (h >> 8 & 127), 60 + (h & 127))))
        for (x, y, z) in dist:
            d.point((x * S + 3, z * S + 3), fill=(80, 200, 255))
        for dd, x, y, z in s:
            d.rectangle([x * S - 2, z * S - 2, x * S + 2, z * S + 2], fill=(255, 220, 0))
        for x in range(0, W, 10): d.text((x * S, 0), str(x), fill=(255, 255, 255))
        for z in range(0, L, 10): d.text((0, z * S), str(z), fill=(255, 255, 255))
        im.save(sys.argv[1])
