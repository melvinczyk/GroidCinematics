"""Strips the Exo Mechs' Blockbench models (assets/exo_mech/models/native/*.bbmodel) down to what the game reads (0.243.0). The mod ships its raw
.bbmodel project files and parses them when the game starts (added/exomech/NativeGeometry, NativeRig); most of each file is editor state.

    python tools/slim_bbmodel.py [--dry]        (from GroidWorld/)

Kept, exactly: bones, groups and animations (untouched); of each element its name, type, uuid, origin, rotation and geometry; of each face its texture,
vertices and uv; of each texture its name and sizes. Dropped: elements not exported and faces with no texture (the loader skips both), vertices no kept
face uses, the textures' embedded images (the game reads the .png files), colours, locks, mirror flags and the rest of the editor's fields. Vertex and
face ids become short ones, in the same order. Geometry numbers are rounded to 3 places (a thousandth of a pixel). Run it again and nothing changes.
"""
import json, os, sys

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "exo_mech", "models", "native")
DRY = "--dry" in sys.argv
ELEMENT = ("name", "type", "uuid", "origin", "rotation", "from", "to", "inflate")
TEXTURE = ("name", "width", "height", "uv_width", "uv_height", "uuid", "id")
DIGITS = "0123456789abcdefghijklmnopqrstuvwxyz"


def short(n):
    s = ""
    while True:
        s = DIGITS[n % 36] + s
        n //= 36
        if n == 0: return s


def rnd(v):
    if isinstance(v, float):
        r = round(v, 3)
        return int(r) if r == int(r) else r
    if isinstance(v, list): return [rnd(x) for x in v]
    if isinstance(v, dict): return {k: rnd(x) for k, x in v.items()}
    return v


def element(e):
    out = {k: rnd(e[k]) for k in ELEMENT if k in e}
    if e.get("type") == "mesh":
        faces = [f for f in e["faces"].values() if f.get("texture") is not None and len(f.get("vertices", [])) >= 3]
        used = [v for v in e["vertices"] if any(v in f["vertices"] for f in faces)] if len(e["vertices"]) < 64 else None
        if used is None:
            seen = set()
            for f in faces: seen.update(f["vertices"])
            used = [v for v in e["vertices"] if v in seen]
        ids = {v: short(i) for i, v in enumerate(used)}
        out["vertices"] = {ids[v]: rnd(e["vertices"][v]) for v in used}
        out["faces"] = {short(i): {"uv": {ids[v]: rnd(f["uv"][v]) for v in f["vertices"]}, "vertices": [ids[v] for v in f["vertices"]], "texture": f["texture"]}
                        for i, f in enumerate(faces)}
    else:
        out["faces"] = {side: {k: rnd(f[k]) for k in ("uv", "texture", "rotation") if k in f} for side, f in e["faces"].items() if f.get("texture") is not None}
    return out


if __name__ == "__main__":
    old = new = 0
    for name in sorted(os.listdir(ROOT)):
        if not name.endswith(".bbmodel"): continue
        p = os.path.join(ROOT, name)
        j = json.load(open(p, encoding="utf8"))
        n = len(j["elements"])
        j["elements"] = [element(e) for e in j["elements"] if e.get("export", True)]
        j["textures"] = [{k: t[k] for k in TEXTURE if k in t} for t in j.get("textures", [])]
        data = json.dumps(j, separators=(",", ":"), ensure_ascii=False)
        a = os.path.getsize(p)
        old += a; new += len(data.encode("utf8"))
        print(f"{name}: {a / 1048576:.1f} MB -> {len(data.encode('utf8')) / 1048576:.1f} MB ({n} elements, {len(j['elements'])} kept)")
        if not DRY: open(p, "w", encoding="utf8").write(data)
    print(f"total {old / 1048576:.1f} MB -> {new / 1048576:.1f} MB{' (dry run)' if DRY else ''}")
