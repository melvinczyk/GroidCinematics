"""A tiny structure-NBT canvas (no dependencies beyond the stdlib): set/box/sphere/cylinder/line, written as a 1.20.1 structure file.
Used by handcrafted.py. Coordinates are x,y,z inside the structure; None = structure void."""
import gzip, math, struct, random


def hsh(a, b, s=0):
    return (math.sin(a * 127.1 + b * 311.7 + s * 74.7) * 43758.5453) % 1


def parse(state):
    if '[' in state:
        name, props = state[:-1].split('[')
        return name, dict(p.split('=') for p in props.split(','))
    return state, {}


class Canvas:
    def __init__(self, sx, sy, sz, seed=1):
        self.X, self.Y, self.Z = sx, sy, sz
        self.b = {}
        self.rng = random.Random(seed)

    def pick(self, st):
        if isinstance(st, (list, tuple)):                                # [(state, weight), ...]
            r = self.rng.random() * sum(w for _, w in st)
            for s, w in st:
                r -= w
                if r <= 0: return s
            return st[-1][0]
        return st

    def put(self, x, y, z, st, keep=False):
        x, y, z = int(round(x)), int(round(y)), int(round(z))
        if not (0 <= x < self.X and 0 <= y < self.Y and 0 <= z < self.Z): return
        if keep and (x, y, z) in self.b and self.b[(x, y, z)] != 'air': return
        s = self.pick(st)
        if s is None: self.b.pop((x, y, z), None)
        else: self.b[(x, y, z)] = s

    def get(self, x, y, z):
        return self.b.get((int(x), int(y), int(z)))

    def box(self, x1, y1, z1, x2, y2, z2, st, keep=False):
        for x in range(min(x1, x2), max(x1, x2) + 1):
            for y in range(min(y1, y2), max(y1, y2) + 1):
                for z in range(min(z1, z2), max(z1, z2) + 1): self.put(x, y, z, st, keep)

    def sphere(self, cx, cy, cz, r, st, hollow=False, thick=1.0, keep=False, ry=None):
        ry = ry or r
        for x in range(int(cx - r) - 1, int(cx + r) + 2):
            for y in range(int(cy - ry) - 1, int(cy + ry) + 2):
                for z in range(int(cz - r) - 1, int(cz + r) + 2):
                    d = math.sqrt(((x - cx) / r) ** 2 + ((y - cy) / ry) ** 2 + ((z - cz) / r) ** 2)
                    if d <= 1 and (not hollow or d > 1 - thick / r): self.put(x, y, z, st, keep)

    def cyl(self, cx, y1, cz, r, y2, st, hollow=False, keep=False):
        for x in range(int(cx - r) - 1, int(cx + r) + 2):
            for z in range(int(cz - r) - 1, int(cz + r) + 2):
                d = math.hypot(x - cx, z - cz)
                if d <= r and (not hollow or d > r - 1):
                    for y in range(y1, y2 + 1): self.put(x, y, z, st, keep)

    def disc(self, cx, cz, r, y, st, keep=False):
        self.cyl(cx, y, cz, r, y, st, keep=keep)

    def line(self, a, b, st, keep=False):
        n = int(max(abs(b[i] - a[i]) for i in range(3))) or 1
        for i in range(n + 1): self.put(*(a[k] + (b[k] - a[k]) * i / n for k in range(3)), st, keep)

    def save(self, path):
        pal, idx, blocks = [], {}, []
        for (x, y, z), s in sorted(self.b.items()):
            if s == 'air' and False: continue
            if s not in idx:
                idx[s] = len(pal); pal.append(s)
            blocks.append((x, y, z, idx[s]))
        out = bytearray()

        def tag(t, name=None):
            out.append(t)
            if name is not None:
                nb = name.encode(); out.extend(struct.pack('>H', len(nb)) + nb)

        def s(v):
            b = v.encode(); return struct.pack('>H', len(b)) + b
        tag(10, '')
        tag(9, 'size'); out.append(3); out += struct.pack('>i', 3) + struct.pack('>3i', self.X, self.Y, self.Z)
        tag(9, 'palette'); out.append(10); out += struct.pack('>i', len(pal))
        for st in pal:
            n, props = parse(st if ':' in st else 'minecraft:' + st) if '[' not in st else parse(st if ':' in st.split('[')[0] else 'minecraft:' + st)
            tag(8, 'Name'); out += s(n)
            if props:
                tag(10, 'Properties')
                for k, v in props.items(): tag(8, k); out += s(v)
                out.append(0)
            out.append(0)
        tag(9, 'blocks'); out.append(10); out += struct.pack('>i', len(blocks))
        for x, y, z, i in blocks:
            tag(9, 'pos'); out.append(3); out += struct.pack('>i', 3) + struct.pack('>3i', x, y, z)
            tag(3, 'state'); out += struct.pack('>i', i)
            out.append(0)
        tag(9, 'entities'); out.append(10); out += struct.pack('>i', 0)
        tag(3, 'DataVersion'); out += struct.pack('>i', 3465)
        out.append(0)
        with open(path, 'wb') as f: f.write(gzip.compress(bytes(out)))
        print('wrote', path, (self.X, self.Y, self.Z), len(blocks), 'blocks')
