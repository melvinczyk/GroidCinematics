"""Blockbench side of the Dwemer redesigns: load a built model, build animations as Blockbench keyframes, render frames, export with GeckoLib.
Blockbench (MCP plugin on :3000) must be open. Run from GroidWorld/: python tools/dwemer_redesign/bbtool.py <cmd> <mob> ..."""
import json, os, sys, time
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE); sys.path.insert(0, os.path.dirname(HERE))
from PIL import Image, ImageDraw
import bb_mcp
import build as B

TMP = os.environ.get("DW_TMP", "/tmp/bb_dwr"); os.makedirs(TMP, exist_ok=True)


def ev(js):
    time.sleep(0.15)
    out = bb_mcp.tool("risky_eval", {"code": js})
    if out.startswith("[isError]") or out.startswith("ERROR"):
        raise RuntimeError(out[:900])
    return out


def load(key):
    ident = B.MOBS[key][0]
    geo = os.path.join(B.A, "geo", "delve", ident + ".geo.json"); tex = os.path.join(B.A, "textures", "entity", "delve", ident + ".png")
    ev("ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true")
    bb_mcp.tool("create_project", {"name": ident, "format": "geckolib_model"})
    bb_mcp.tool("from_geo_json", {"geojson": geo}); time.sleep(0.6)
    w, h = Image.open(tex).size
    bb_mcp.tool("create_texture", {"name": ident + ".png", "data": tex, "width": w, "height": h})
    ev("Project.texture_width = %d; Project.texture_height = %d; Texture.all.forEach(t => { t.use_as_default = true; }); "
       "Cube.all.forEach(c => c.applyTexture(Texture.all[0], true)); Canvas.updateAll(); true" % (w, h))
    return ident


def view(w=380, h=380, vid="dwr"):
    try: bb_mcp.tool("delete_offscreen_view", {"id": vid})
    except Exception: pass
    bb_mcp.tool("create_offscreen_view", {"id": vid, "width": w, "height": h, "antialias": True, "copy_view": "none"})
    return vid


def shot(pos, target, vid="dwr", fov=40):
    os.environ["SHOT"] = "dwr_tmp"
    out = bb_mcp.tool("set_camera_angle", {"view": vid, "position": pos, "target": target, "projection": "perspective", "fov": fov})
    for line in out.splitlines():
        if line.startswith("IMAGE "): return Image.open(line[6:]).convert("RGBA")
    raise RuntimeError("no image: " + out[:300])


def grid(tiles, cols, out, title=""):
    tw, th = tiles[0][1].size; rows = (len(tiles) + cols - 1) // cols
    im = Image.new("RGBA", (tw * cols, th * rows + 24), (34, 30, 28, 255)); d = ImageDraw.Draw(im); d.text((8, 6), title, fill=(255, 214, 110, 255))
    for i, (label, t) in enumerate(tiles):
        x, y = (i % cols) * tw, (i // cols) * th + 24; im.alpha_composite(t, (x, y)); d.text((x + 6, y + 4), label, fill=(255, 214, 110, 255))
    im.save(out)


def sheet(key, out, dist=60, mid=12):
    load(key); view(380, 380)
    tiles = []
    for c in [(0, mid + 8, -dist), (0.75 * dist, mid + 15, -0.75 * dist), (-dist, mid + 8, 0), (-0.6 * dist, mid + 22, 0.8 * dist)]:
        tiles.append(("", shot(list(c), [0, mid, 0]))); time.sleep(0.3)
    grid(tiles, 4, out, key)


def export(key):
    """Build -> Blockbench: model, texture, every clip as keyframes; then the GeckoLib plugin writes the geo and animation files."""
    import bbanim
    load(key); bbanim.push(key)
    ident = B.MOBS[key][0]
    print(ident, bb_mcp.tool("geckolib_export_model", {"mode": "compile", "path": os.path.join(B.A, "geo", "delve", ident + ".geo.json"), "overwrite": True, "max_content_length": 0})[:100])
    print(ident, bb_mcp.tool("geckolib_export_animations", {"mode": "compile", "path": os.path.join(B.A, "animations", "delve", ident + ".animation.json"), "overwrite": True, "max_content_length": 0})[:100])
    ev("ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true")


if __name__ == "__main__":
    cmd, key = sys.argv[1], sys.argv[2]
    if cmd == "sheet": sheet(key, sys.argv[3], *(float(x) for x in sys.argv[4:]))
    elif cmd == "export": export(key)


def pose(name, t):
    ev("var a = Animation.all.find(a => a.name == %s); if (a) { a.select(); Timeline.setTime(%s); Animator.preview(); } true" % (json.dumps(name), t))


def anim_sheet(key, plan, out, dist=70, mid=12, size=300, cam=None):
    """plan: [(clip, [times])]; one 3/4 view per frame (Blockbench renders, not the 3dixel preview)."""
    view(size, size)
    c = cam or [0.75 * dist, mid + 20, -0.75 * dist]
    tiles = []
    for name, ts in plan:
        for t in ts:
            pose(name, t); tiles.append(("%s %.2f" % (name, t), shot(c, [0, mid, 0]))); time.sleep(0.2)
    grid(tiles, 6, out, key)
