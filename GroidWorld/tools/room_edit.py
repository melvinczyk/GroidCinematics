"""Hand edits to a shipped delve template: load it as a Room, change blocks, write it back.

    from room_edit import load, save
    R = load("copper/delve/gatehouse")      # path under structures/, no extension
    R.set(3, 2, 6, "polished_andesite"); R.fill(...); R.air(...)
    save(R, "copper/delve/gatehouse")
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import nbtlib
import delve_kit as K


def _path(name): return os.path.join(K.STRUCTURES, name + ".nbt")


def load(name, file=None):
    """A template under structures/ by name, or any .nbt by {file}."""
    f = nbtlib.load(file or _path(name))
    sx, sy, sz = (int(v) for v in f["size"])
    R = K.Room(sx, sy, sz, 1)
    pal = f["palette"]
    for b in f["blocks"]:
        x, y, z = (int(v) for v in b["pos"])
        st = pal[int(b["state"])]
        props = {str(k): str(v) for k, v in st.get("Properties", {}).items()}
        R.b[(x, y, z)] = (str(st["Name"]), props)
        if "nbt" in b: R.nbt[(x, y, z)] = _plain(b["nbt"])
    return R


def _plain(t):
    """nbtlib tags -> the (type, value) tuples delve_kit writes."""
    if isinstance(t, nbtlib.Compound): return K.C({k: _plain(v) for k, v in t.items()})
    if isinstance(t, nbtlib.String): return K.S(str(t))
    if isinstance(t, nbtlib.Byte): return K.B(int(t))
    if isinstance(t, nbtlib.Int): return K.I(int(t))
    if isinstance(t, nbtlib.List):
        items = [_plain(v) for v in t]
        et = items[0][0] if items else 10
        return K.L(et, [v for _, v in items])
    if isinstance(t, nbtlib.Short): return (2, int(t))
    if isinstance(t, nbtlib.Long): return (4, int(t))
    if isinstance(t, nbtlib.Float): return (5, float(t))
    if isinstance(t, nbtlib.Double): return (6, float(t))
    if isinstance(t, nbtlib.IntArray): return (11, [int(v) for v in t])
    if isinstance(t, nbtlib.LongArray): return (12, [int(v) for v in t])
    if isinstance(t, nbtlib.ByteArray): return (7, bytes(int(v) & 0xFF for v in t))
    raise TypeError(type(t))


def save(R, name):
    R.write("", "", path=_path(name))
