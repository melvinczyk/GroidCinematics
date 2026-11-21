"""Real-texture cutaway renders of a structure .nbt (all pack mods' textures, via kit/env.sh).

  $PY -I tools/struct_look.py OUT.png ROOM.nbt [--views se,nw] [--cut 4,9] [--doll 2] [--box x0,y0,z0,x1,y1,z1] [--scale 20] [--plan 1,5]

--cut   one picture per height: everything above it hidden (look into each storey)
--doll  strip the N nearest wall layers on the viewer's side (a dollhouse view: see the room from inside)
--box   crop to a box first (zoom into a part: joinery, a stair, a trap)
--plan  top-down plans of these layers (with coordinates) instead of / as well as iso views
Panels are tiled into one PNG, each labelled.
"""
import sys, os
from PIL import Image, ImageDraw
from mcstructure_mcp.structure import Structure
from mcstructure_mcp.assets import Assets
from mcstructure_mcp.render import Renderer

YAW = {"se": 0, "sw": 90, "nw": 180, "ne": 270}


def doll(st, view, n):
    sx, sy, sz = st.size
    out = Structure(st.size, st.data_version)
    for (x, y, z), s in st.blocks.items():
        near_x = x >= sx - n if view in ("se", "ne") else x < n
        near_z = z >= sz - n if view in ("se", "sw") else z < n
        if near_x or near_z: continue
        out.blocks[(x, y, z)] = s
    return out


def main(a):
    out, path, *rest = a
    opt = {}
    i = 0
    while i < len(rest):
        opt[rest[i].lstrip("-")] = rest[i + 1]; i += 2
    st = Structure.load(path)
    if "box" in opt:
        b = list(map(int, opt["box"].split(",")))
        st = st.crop(((b[0], b[1], b[2]), (b[3], b[4], b[5])))
    R = Renderer(Assets())
    scale = int(opt.get("scale", 16))
    views = opt.get("views", "se").split(",")
    cuts = [int(c) for c in opt["cut"].split(",")] if "cut" in opt else [None]
    n = int(opt.get("doll", 0))
    panels = []
    if opt.get("views") != "none":
        for v in views:
            for c in cuts:
                s = doll(st, v, n) if n else st
                panels.append((f"{os.path.basename(path)} {v} cut={c} doll={n}", R.iso(s, scale=scale, cut_y=c, yaw=YAW[v])))
    for y in (opt["plan"].split(",") if "plan" in opt else []):
        panels.append((f"plan y={y}", R.layer(st, int(y), cell=int(opt.get("cell", 14)))))
    W = sum(p.width for _, p in panels) + 10 * len(panels)
    H = max(p.height for _, p in panels) + 24
    if W > 3600:   # wrap into rows
        cols = max(1, 3600 // (max(p.width for _, p in panels) + 10))
        rows = [panels[i:i + cols] for i in range(0, len(panels), cols)]
        W = max(sum(p.width + 10 for _, p in r) for r in rows); H = sum(max(p.height for _, p in r) + 24 for r in rows)
    else:
        rows = [panels]
    img = Image.new("RGBA", (W, H), (28, 30, 38, 255)); d = ImageDraw.Draw(img)
    y0 = 0
    for r in rows:
        x0 = 0
        for label, p in r:
            img.paste(p, (x0, y0 + 24)); d.text((x0 + 4, y0 + 4), label, fill=(230, 230, 230, 255)); x0 += p.width + 10
        y0 += max(p.height for _, p in r) + 24
    img.save(out)
    print(out, img.size)


if __name__ == "__main__":
    main(sys.argv[1:])
