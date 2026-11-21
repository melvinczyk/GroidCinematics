"""A small structure-NBT reader/writer (stdlib only; `fastnbt` is not needed): load the shipped hall.nbt into a block grid, edit it, write it back.
Values are (tag, value) pairs, the form schem2nbt.w_val writes. Usage: `from nbtio import Grid; g = Grid.load(path); g.put(x,y,z,"minecraft:air"); g.save(path)`."""
import gzip, struct, sys, os


def w_str(s):
    b = s.encode("utf8"); return struct.pack(">H", len(b)) + b


def w_val(t, v):
    if t == 1: return struct.pack(">b", v)
    if t == 2: return struct.pack(">h", v)
    if t == 3: return struct.pack(">i", v)
    if t == 4: return struct.pack(">q", v)
    if t == 5: return struct.pack(">f", v)
    if t == 6: return struct.pack(">d", v)
    if t == 7: return struct.pack(">i", len(v)) + bytes(x & 0xFF for x in v)
    if t == 8: return w_str(v)
    if t == 9:
        et = v[0][0] if v else 0
        return struct.pack(">bi", et, len(v)) + b"".join(w_val(*e) for e in v)
    if t == 10: return b"".join(struct.pack(">b", ct) + w_str(k) + w_val(ct, cv) for k, (ct, cv) in v.items()) + b"\0"
    if t == 11: return struct.pack(">i", len(v)) + b"".join(struct.pack(">i", x) for x in v)
    if t == 12: return struct.pack(">i", len(v)) + b"".join(struct.pack(">q", x) for x in v)
    raise ValueError(t)


class _R:
    def __init__(self, b): self.b, self.i = b, 0
    def take(self, n):
        s = self.b[self.i:self.i + n]; self.i += n; return s
    def str(self):
        n = struct.unpack(">H", self.take(2))[0]; return self.take(n).decode("utf8")
    def val(self, t):
        if t == 1: return struct.unpack(">b", self.take(1))[0]
        if t == 2: return struct.unpack(">h", self.take(2))[0]
        if t == 3: return struct.unpack(">i", self.take(4))[0]
        if t == 4: return struct.unpack(">q", self.take(8))[0]
        if t == 5: return struct.unpack(">f", self.take(4))[0]
        if t == 6: return struct.unpack(">d", self.take(8))[0]
        if t == 7:
            n = struct.unpack(">i", self.take(4))[0]; return list(struct.unpack(">%db" % n, self.take(n)))
        if t == 8: return self.str()
        if t == 9:
            et, n = struct.unpack(">bi", self.take(5)); return [(et, self.val(et)) for _ in range(n)]
        if t == 10:
            out = {}
            while True:
                ct = struct.unpack(">b", self.take(1))[0]
                if ct == 0: return out
                k = self.str(); out[k] = (ct, self.val(ct))
        if t == 11:
            n = struct.unpack(">i", self.take(4))[0]; return list(struct.unpack(">%di" % n, self.take(4 * n)))
        if t == 12:
            n = struct.unpack(">i", self.take(4))[0]; return list(struct.unpack(">%dq" % n, self.take(8 * n)))
        raise ValueError(t)


def _state(c):
    name = c["Name"][1]
    p = c.get("Properties")
    if p: name += "[" + ",".join(f"{k}={v[1]}" for k, v in sorted(p[1].items())) + "]"
    return name


class Grid:
    """size, S[(x,y,z)] -> "namespace:name[k=v,...]" (air absent), NBT[(x,y,z)] -> block-entity compound, ENTS the structure's entities."""
    def __init__(self):
        self.size, self.S, self.NBT, self.ENTS = (0, 0, 0), {}, {}, []

    @classmethod
    def load(cls, path):
        r = _R(gzip.open(path, "rb").read())
        assert r.take(1) == b"\x0a"; r.str()
        root = r.val(10)
        g = cls()
        g.size = tuple(v[1] for v in root["size"][1])
        pal = [_state(c[1]) for c in root["palette"][1]]
        for b in root["blocks"][1]:
            b = b[1]
            pos = tuple(v[1] for v in b["pos"][1])
            g.S[pos] = pal[b["state"][1]]
            if "nbt" in b: g.NBT[pos] = b["nbt"][1]
        g.ENTS = [e[1] for e in root["entities"][1]]
        return g

    def name(self, p):
        v = self.S.get(p)
        return None if v is None else v.split("[")[0].split(":")[1]

    def put(self, x, y, z, st):
        p = (x, y, z)
        self.NBT.pop(p, None)
        if st == "air" or st == "minecraft:air":
            self.S.pop(p, None); return
        self.S[p] = st if ":" in st.split("[")[0] else "minecraft:" + st

    def save(self, path):
        pidx, palette, bl = {}, [], []
        for (x, y, z), st in sorted(self.S.items()):
            if st not in pidx:
                pidx[st] = len(palette)
                name, _, props = st.partition("[")
                c = {"Name": (8, name)}
                if props: c["Properties"] = (10, {k: (8, v) for k, v in (p.split("=") for p in props.rstrip("]").split(","))})
                palette.append((10, c))
            b = {"state": (3, pidx[st]), "pos": (9, [(3, x), (3, y), (3, z)])}
            if (x, y, z) in self.NBT: b["nbt"] = (10, self.NBT[(x, y, z)])
            bl.append((10, b))
        root = {"size": (9, [(3, s) for s in self.size]), "palette": (9, palette), "blocks": (9, bl), "entities": (9, [(10, e) for e in self.ENTS]), "DataVersion": (3, 3465)}
        with gzip.open(path, "wb") as f: f.write(b"\x0a" + w_str("") + w_val(10, root))
        print("saved", path, len(bl), "blocks")
