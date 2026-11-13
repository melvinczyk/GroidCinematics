"""Sponge .schem (v2) -> structure .nbt for 1.20.1, mapping 1.21-only blocks. Usage: schem2nbt.py in.schem out.nbt"""
import sys, gzip, struct
sys.path.insert(0, __import__("os").path.join(__import__("os").path.dirname(__file__), ".."))
import fastnbt

MAP = {
    "tuff_bricks": "stone_bricks", "tuff_brick_slab": "stone_brick_slab", "tuff_brick_wall": "stone_brick_wall", "tuff_brick_stairs": "stone_brick_stairs",
    "chiseled_tuff_bricks": "chiseled_stone_bricks", "chiseled_tuff": "chiseled_stone_bricks",
    "polished_tuff": "polished_andesite", "polished_tuff_slab": "polished_andesite_slab", "polished_tuff_stairs": "polished_andesite_stairs",
    "polished_tuff_wall": "andesite_wall", "tuff_slab": "andesite_slab", "tuff_stairs": "andesite_stairs", "tuff_wall": "andesite_wall",
}


def fix(state):
    name, _, props = state.partition("[")
    base = name.split(":", 1)[1]
    if base in MAP:
        name = "minecraft:" + MAP[base]
    return name + ("[" + props if props else "")


def varints(data):
    out, i, n = [], 0, len(data)
    while i < n:
        v = shift = 0
        while True:
            b = data[i]; i += 1
            v |= (b & 0x7F) << shift
            if not b & 0x80: break
            shift += 7
        out.append(v)
    return out


# ---- a minimal NBT writer: values are (tag, value) ----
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


def main(src, dst):
    raw = open(src, "rb").read()
    t = fastnbt.read(raw)
    tt = fastnbt.read(raw, typed=True)[1]
    W, H, L = t["Width"], t["Height"], t["Length"]
    inv = {v: k for k, v in t["Palette"].items()}
    data = varints(t["BlockData"])
    pal, idx = [], {}
    def pid(state):
        s = fix(state)
        if s not in idx:
            idx[s] = len(pal)
            name, _, props = s.partition("[")
            c = {"Name": (8, name)}
            if props:
                c["Properties"] = (10, {k: (8, v) for k, v in (p.split("=") for p in props.rstrip("]").split(","))})
            pal.append((10, c))
        return idx[s]
    bents = {}
    for be in tt["BlockEntities"][1][1]:
        d = {k: v for k, v in be.items() if k not in ("x", "y", "z")}
        x, y, z = d.pop("Pos")[1]
        d["id"] = d.pop("Id")
        d.pop("Data", None)
        bents[(x, y, z)] = d
    blocks = []
    for i, p in enumerate(data):
        st = inv[p]
        if st == "minecraft:air": continue
        x = i % W; z = (i // W) % L; y = i // (W * L)
        b = {"state": (3, pid(st)), "pos": (9, [(3, x), (3, y), (3, z)])}
        if (x, y, z) in bents: b["nbt"] = (10, bents[(x, y, z)])
        blocks.append((10, b))
    root = {"size": (9, [(3, W), (3, H), (3, L)]), "palette": (9, pal), "blocks": (9, blocks), "entities": (9, []), "DataVersion": (3, 3465)}
    with gzip.open(dst, "wb") as f:
        f.write(b"\x0a" + w_str("") + w_val(10, root))
    print(f"{W}x{H}x{L}, {len(blocks)} blocks, {len(pal)} states, {len(bents)} block entities -> {dst}")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
