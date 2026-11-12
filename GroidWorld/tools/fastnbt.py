"""A fast reader of structure .nbt files (GROID 2026-11-11: nbtlib took 24 s for one grand room). One pass over the bytes with struct.unpack_from at
an offset, no file object, no tag classes; a structure's block list (millions of tiny compounds) is read by a tight loop of its own.

    size, palette, blocks, entities = structure(path)     # blocks: [(x, y, z, state, nbt or None)]
    read(raw, typed=True)                                   # any NBT: typed=True gives delve_kit's (tag, value) tuples
"""
import gzip, struct

_b = struct.Struct(">b").unpack_from
_h = struct.Struct(">h").unpack_from
_H = struct.Struct(">H").unpack_from
_i = struct.Struct(">i").unpack_from
_q = struct.Struct(">q").unpack_from
_f = struct.Struct(">f").unpack_from
_d = struct.Struct(">d").unpack_from
_3i = struct.Struct(">3i").unpack_from


def _str(buf, o):
    n = _H(buf, o)[0]
    return bytes(buf[o + 2:o + 2 + n]).decode("utf8", "replace"), o + 2 + n


def _val(buf, t, o, typed):
    if t == 10:
        d = {}
        while True:
            ct = buf[o]
            o += 1
            if ct == 0: return ((10, d) if typed else d), o
            k, o = _str(buf, o)
            d[k], o = _val(buf, ct, o, typed)
    if t == 9:
        et = buf[o]
        n = _i(buf, o + 1)[0]
        o += 5
        if et == 3: return (((9, (3, list(struct.unpack_from(">%di" % n, buf, o)))) if typed else list(struct.unpack_from(">%di" % n, buf, o))), o + 4 * n)
        out = []
        for _ in range(n):
            v, o = _val(buf, et, o, typed)
            out.append(v[1] if typed else v)
        return ((9, (et, out)) if typed else out), o
    if t == 8:
        s, o = _str(buf, o)
        return ((8, s) if typed else s), o
    if t == 3: v = _i(buf, o)[0]; o += 4
    elif t == 1: v = _b(buf, o)[0]; o += 1
    elif t == 2: v = _h(buf, o)[0]; o += 2
    elif t == 4: v = _q(buf, o)[0]; o += 8
    elif t == 5: v = _f(buf, o)[0]; o += 4
    elif t == 6: v = _d(buf, o)[0]; o += 8
    elif t == 7:
        n = _i(buf, o)[0]
        v = bytes(buf[o + 4:o + 4 + n]); o += 4 + n
    elif t == 11:
        n = _i(buf, o)[0]
        v = list(struct.unpack_from(">%di" % n, buf, o + 4)); o += 4 + 4 * n
    elif t == 12:
        n = _i(buf, o)[0]
        v = list(struct.unpack_from(">%dq" % n, buf, o + 4)); o += 4 + 8 * n
    else: raise ValueError(f"tag {t} at {o}")
    return ((t, v) if typed else v), o


def _buf(raw):
    if raw[:2] == b"\x1f\x8b": raw = gzip.decompress(raw)
    return memoryview(raw)


def read(raw, typed=False):
    """The root compound of an NBT payload (gzip or not)."""
    buf = _buf(raw)
    assert buf[0] == 10
    _, o = _str(buf, 1)
    return _val(buf, 10, o, typed)[0]


def _blocks(buf, o, n, typed_nbt):
    """A structure's block list: n compounds of pos (3 ints), state (an int) and maybe nbt."""
    out = []
    append = out.append
    for _ in range(n):
        x = y = z = st = 0
        nbt = None
        while True:
            ct = buf[o]
            if ct == 0:
                o += 1
                break
            kl = _H(buf, o + 1)[0]
            key = bytes(buf[o + 3:o + 3 + kl])
            o += 3 + kl
            if ct == 9 and key == b"pos" and buf[o] == 3 and _i(buf, o + 1)[0] == 3:
                x, y, z = _3i(buf, o + 5)
                o += 17
            elif ct == 3 and key == b"state":
                st = _i(buf, o)[0]
                o += 4
            elif key == b"nbt":
                v, o = _val(buf, ct, o, True)
                nbt = v if typed_nbt else _untype(v)
            else:
                _, o = _val(buf, ct, o, False)
        append((x, y, z, st, nbt))
    return out, o


def structure(path, typed_nbt=False):
    """(size, palette [(name, props)], blocks [(x, y, z, state, nbt)], entities) of a structure file; {typed_nbt}: block entity nbt as delve_kit tuples."""
    buf = _buf(open(path, "rb").read())
    _, o = _str(buf, 1)
    size, palette, blocks, ents = None, [], [], []
    while True:
        ct = buf[o]
        o += 1
        if ct == 0: break
        k, o = _str(buf, o)
        if k == "blocks" and ct == 9 and buf[o] == 10:
            n = _i(buf, o + 1)[0]
            blocks, o = _blocks(buf, o + 5, n, typed_nbt)
            continue
        v, o = _val(buf, ct, o, False)
        if k == "size": size = tuple(v)
        elif k == "palette": palette = v
        elif k == "palettes" and not palette: palette = v[0]
        elif k == "entities": ents = v
    palette = [(st["Name"], dict(st.get("Properties", {}))) for st in palette]
    return size, palette, blocks, ents


def _untype(v):
    t, x = v
    if t == 10: return {k: _untype(w) for k, w in x.items()}
    if t == 9: return [_untype((x[0], w)) for w in x[1]]
    return x
