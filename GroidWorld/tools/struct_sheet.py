"""Contact sheet: one cutaway (se, near wall stripped, cut at a height; auto = three under the top) per structure, four to a row.

    $PY -I tools/struct_sheet.py OUT.png CUT|auto a.nbt b.nbt ...      (env: docs/delve/REFERENCES.md, "The render kit")
"""
import sys, os
from PIL import Image, ImageDraw
from mcstructure_mcp.structure import Structure
from mcstructure_mcp.assets import Assets
from mcstructure_mcp.render import Renderer
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); from struct_look import doll
out, cut, *paths = sys.argv[1:]
R = Renderer(Assets()); ims = []
for p in paths:
    st = Structure.load(p); c = int(cut) if cut != "auto" else max(3, st.size[1] - 3)
    s = 11 if max(st.size) < 26 else 7
    ims.append((os.path.basename(p)[:-4] + f" {st.size}", R.iso(doll(st, "se", 1), scale=s, cut_y=c)))
cols = 4; W = 0; rows = [ims[i:i + cols] for i in range(0, len(ims), cols)]
W = max(sum(i.width + 8 for _, i in r) for r in rows); H = sum(max(i.height for _, i in r) + 18 for r in rows)
img = Image.new("RGBA", (W, H), (28, 30, 38, 255)); d = ImageDraw.Draw(img); y = 0
for r in rows:
    x = 0
    for l, i in r: img.paste(i, (x, y + 18)); d.text((x + 3, y + 3), l, fill=(230, 230, 230, 255)); x += i.width + 8
    y += max(i.height for _, i in r) + 18
img.thumbnail((2400, 2400)); img.save(out); print(out, img.size)
