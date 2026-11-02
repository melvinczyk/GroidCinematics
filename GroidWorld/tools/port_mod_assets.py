"""Copy a ported boss mod's resources into Groid World under groidcinematics, kept apart in a sub folder.

    python tools/port_mod_assets.py <unzipped mod jar> <their namespace> <sub> [--names a,b,...] [--rename old=new,...] [--skip glob,...]

Every resource goes one folder deeper after its root: assets/<ns>/textures/entity/x.png -> assets/groidcinematics/textures/<sub>/entity/x.png,
geo/x.geo.json -> geo/<sub>/x.geo.json (GeckoLib only reads geo/ and animations/), data/<ns>/structures/a/1.nbt -> data/groidcinematics/structures/<sub>/a/1.nbt.
Item models stay in models/item/ (one per registered item). Every "<ns>:<path>" string in the JSON and structure NBT is rewritten: a registry name
(--names: the entities, items, blocks the port registers) becomes "groidcinematics:<name>", anything else "groidcinematics:<sub>/<path>".
Lang keys ".<ns>." become ".groidcinematics."; lang and sounds.json are merged into ours (existing keys win and are reported).
Paths named by a registry entry stay where the game looks (textures/mob_effect/<effect>.png, loot_tables/entities/<entity>.json).
--sound-prefix p: their sound event "x" is ours "p" + "x" (the port registers it so). worldgen/structure_set is skipped: a ported structure is placed by the mod (a memory, a command), never by world generation.
--from121: the mod is a 1.21 one: data/<ns>/structure/ becomes structures/, minecraft:short_grass is minecraft:grass again, and its structure NBT is set back to
1.20.1's form (DataVersion 3465, item "count" -> "Count" byte, 1.21-only entity keys dropped).
"""
import argparse
import fnmatch
import gzip
import io
import json
import os
import re
import shutil
import struct
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "..", "src", "main", "resources")
OURS = "groidcinematics"


def rewrite_ref(s, ns, sub, names, rename):
    def one(m):
        tag, path = m.group(1), m.group(2)
        if path in rename:
            path = rename[path]
        if path in names or path in rename.values():
            return f"{tag}{OURS}:{path}"
        head, _, rest = path.partition("/")
        if head in ("item", "block") and rest:                  # the block atlas only reads textures/item and textures/block
            return f"{tag}{OURS}:{head}/{sub}/{rest}"
        return f"{tag}{OURS}:{sub}/{path}"
    return re.sub(r"(#?)" + re.escape(ns) + r":([a-z0-9_./-]+)", one, s)


# --- minimal NBT (big-endian, gzip) -------------------------------------------------------------
def _rd(f, t):
    if t == 1: return struct.unpack(">b", f.read(1))[0]
    if t == 2: return struct.unpack(">h", f.read(2))[0]
    if t == 3: return struct.unpack(">i", f.read(4))[0]
    if t == 4: return struct.unpack(">q", f.read(8))[0]
    if t == 5: return struct.unpack(">f", f.read(4))[0]
    if t == 6: return struct.unpack(">d", f.read(8))[0]
    if t == 7: n = _rd(f, 3); return f.read(n)
    if t == 8: n = struct.unpack(">H", f.read(2))[0]; return f.read(n).decode("utf-8")
    if t == 9:
        et = f.read(1)[0]; n = _rd(f, 3)
        return (et, [_rd(f, et) for _ in range(n)])
    if t == 10:
        out = []
        while True:
            ct = f.read(1)[0]
            if ct == 0: return out
            name = _rd(f, 8)
            out.append((ct, name, _rd(f, ct)))
    if t == 11: n = _rd(f, 3); return list(struct.unpack(f">{n}i", f.read(4 * n)))
    if t == 12: n = _rd(f, 3); return list(struct.unpack(f">{n}q", f.read(8 * n)))
    raise ValueError(f"bad tag {t}")


def _wr(f, t, v):
    if t == 1: f.write(struct.pack(">b", v))
    elif t == 2: f.write(struct.pack(">h", v))
    elif t == 3: f.write(struct.pack(">i", v))
    elif t == 4: f.write(struct.pack(">q", v))
    elif t == 5: f.write(struct.pack(">f", v))
    elif t == 6: f.write(struct.pack(">d", v))
    elif t == 7: _wr(f, 3, len(v)); f.write(v)
    elif t == 8: b = v.encode("utf-8"); f.write(struct.pack(">H", len(b))); f.write(b)
    elif t == 9:
        et, items = v; f.write(bytes([et])); _wr(f, 3, len(items))
        for x in items: _wr(f, et, x)
    elif t == 10:
        for ct, name, x in v:
            f.write(bytes([ct])); _wr(f, 8, name); _wr(f, ct, x)
        f.write(b"\0")
    elif t == 11: _wr(f, 3, len(v)); f.write(struct.pack(f">{len(v)}i", *v))
    elif t == 12: _wr(f, 3, len(v)); f.write(struct.pack(f">{len(v)}q", *v))


def _map(t, v, fn):
    if t == 8: return fn(v)
    if t == 9: et, items = v; return (et, [_map(et, x, fn) for x in items])
    if t == 10: return [(ct, name, _map(ct, x, fn)) for ct, name, x in v]
    return v


DROP_121 = {"attributes", "neoforge:spawn_type", "neoforge:attachments"}


def _down121(t, v):
    """A 1.21 compound to 1.20.1: item "count" (int) is "Count" (byte), DataVersion is 1.20.1's, and 1.21-only entity keys go."""
    if t == 9: et, items = v; return (et, [_down121(et, x) for x in items])
    if t != 10: return v
    out = []
    has_id = any(n == "id" for _, n, _ in v)
    for ct, name, x in v:
        if name in DROP_121: continue
        if name == "DataVersion" and ct == 3: x = 3465
        if name == "count" and ct == 3 and has_id: ct, name = 1, "Count"
        out.append((ct, name, _down121(ct, x)))
    return out


def rewrite_nbt(src, dst, fn, down121=False):
    raw = gzip.open(src).read()
    f = io.BytesIO(raw)
    t = f.read(1)[0]; name = _rd(f, 8); root = _rd(f, t)
    root = _map(t, root, fn)
    if down121: root = _down121(t, root)
    out = io.BytesIO(); out.write(bytes([t])); _wr(out, 8, name); _wr(out, t, root)
    with gzip.open(dst, "wb") as g: g.write(out.getvalue())


# --- the copy ----------------------------------------------------------------------------------
def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("jar"); ap.add_argument("ns"); ap.add_argument("sub")
    ap.add_argument("--from121", action="store_true")
    ap.add_argument("--sound-prefix", default="")
    ap.add_argument("--names", default=""); ap.add_argument("--rename", default=""); ap.add_argument("--skip", default="")
    a = ap.parse_args()
    names = {n for n in a.names.split(",") if n}
    rename = dict(p.split("=") for p in a.rename.split(",") if p)
    skip = [g for g in a.skip.split(",") if g]
    fix0 = lambda s: rewrite_ref(s, a.ns, a.sub, names, rename)
    fix = (lambda s: fix0(s).replace("minecraft:short_grass", "minecraft:grass")) if a.from121 else fix0
    copied = 0
    for side in ("assets", "data"):
        root = os.path.join(a.jar, side, a.ns)
        if not os.path.isdir(root): continue
        for dp, _, fs in os.walk(root):
            for fn in fs:
                src = os.path.join(dp, fn)
                rel = os.path.relpath(src, root).replace(os.sep, "/")
                if any(fnmatch.fnmatch(rel, g) for g in skip): continue
                if rel.startswith("worldgen/structure_set/"): continue
                if rel in ("sounds.json",) or rel.startswith("lang/"):
                    merge(src, rel, side, fix, a.ns, a.sub, a.sound_prefix, skip); continue
                parts = rel.split("/")
                if a.from121 and side == "data" and parts[0] == "structure": parts[0] = "structures"
                if "/".join(parts[:2]) in ("textures/mob_effect", "loot_tables/entities", "loot_tables/blocks") or parts[0] == "blockstates":
                    out = rel
                elif side == "assets" and parts[0] == "models" and parts[1] == "item":
                    stem = fn[:-5]
                    out = f"models/item/{rename.get(stem, stem)}.json"
                elif side == "assets" and parts[0] in ("textures", "models") and parts[1] in ("item", "block"):
                    out = "/".join(parts[:2] + [a.sub] + parts[2:])
                elif parts[0] in ("worldgen", "tags"):                   # two-level roots: worldgen/structure, tags/blocks
                    out = "/".join(parts[:2] + [a.sub] + parts[2:])
                else:
                    out = "/".join(parts[:1] + [a.sub] + parts[1:])
                dst = os.path.join(RES, side, OURS, out)
                os.makedirs(os.path.dirname(dst), exist_ok=True)
                if fn.endswith(".json") or fn.endswith(".mcmeta"):
                    open(dst, "w", encoding="utf-8").write(fix(open(src, encoding="utf-8").read()))
                elif fn.endswith(".nbt"):
                    rewrite_nbt(src, dst, fix, down121=a.from121)
                else:
                    shutil.copyfile(src, dst)
                copied += 1
    print(f"copied {copied} files into {OURS} under {a.sub}/")


def merge(src, rel, side, fix, ns, sub, sound_prefix="", skip=()):
    dst = os.path.join(RES, side, OURS, rel)
    theirs = json.loads(fix(open(src, encoding="utf-8").read()))
    if rel == "sounds.json":                                     # events whose files were skipped go too
        gone = lambda e: any(fnmatch.fnmatch("sounds/" + (x if isinstance(x, str) else x["name"]).split(":", 1)[1][len(sub) + 1:] + ".ogg", g) for g in skip for x in e["sounds"])
        theirs = {sound_prefix + k: v for k, v in theirs.items() if not gone(v)}
    if rel.startswith("lang/"):
        theirs = {k.replace(f".{ns}.", f".{OURS}.").replace(f"itemGroup.{ns}", f"itemGroup.{OURS}.{sub}"): v for k, v in theirs.items()}
    mine = json.load(open(dst, encoding="utf-8")) if os.path.exists(dst) else {}
    clash = [k for k in theirs if k in mine and mine[k] != theirs[k]]
    for k in clash: print(f"  kept ours for {rel}: {k}", file=sys.stderr)
    if rel == "sounds.json" and os.path.exists(dst):              # ours is one event per line: append in that form
        text = open(dst, encoding="utf-8").read().rstrip()
        assert text.endswith("}")
        new = [f"  {json.dumps(k)}: {json.dumps(v, ensure_ascii=False)}" for k, v in theirs.items() if k not in mine]
        if new:
            text = text[:-1].rstrip() + ",\n" + ",\n".join(new) + "\n}\n"
            open(dst, "w", encoding="utf-8").write(text)
        return
    for k, v in theirs.items(): mine.setdefault(k, v)
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    with open(dst, "w", encoding="utf-8") as f:
        json.dump(mine, f, indent=2, ensure_ascii=False); f.write("\n")


if __name__ == "__main__":
    main()
