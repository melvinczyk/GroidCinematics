import json, os, sys, io
cfg = json.load(open(os.path.expanduser("~/.claude.json")))
env = [v for k, v in cfg.get("mcpServers", {}).items() if "struct" in k][0]["env"]
os.environ.update(env)
sys.path.insert(0, "C:/Users/Nick/Documents/minecraft-structure-mcp")
from mcstructure_mcp.structure import Structure
from mcstructure_mcp.render import Renderer
from mcstructure_mcp.assets import Assets
from PIL import Image, ImageDraw
R = Renderer(Assets())
BASE = "C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/src/main/resources/data/groidcinematics/structures/"
OUT = "C:/Users/Nick/minecraft-structures/renders/audit/"
rooms = [l.strip() for l in open("C:/Users/Nick/Documents/GroidCinematics/.claude/worktrees/delve-dungeons-audit-d39fd6/GroidWorld/tools/hand_rooms.txt") if l.strip() and not l.startswith("#")]
only = sys.argv[1:]
for r in rooms:
    st, _, name = r.split("/")
    if only and st not in only: continue
    out = OUT + st + "__" + name + ".png"
    s = Structure.load(BASE + r + ".nbt")
    sx, sy, sz = s.size
    cut = max(5, int(sy * 0.62))
    sc = max(5, min(24, int(1500 / (sx + sz))))
    imgs = [R.iso(s, scale=sc, cut_y=cut, yaw=y) for y in (270, 90)]
    w = sum(i.width for i in imgs); h = max(i.height for i in imgs)
    sheet = Image.new("RGB", (w, h + 22), (24, 26, 32))
    x = 0
    for i in imgs: sheet.paste(i.convert("RGBA"), (x, 22), i.convert("RGBA")); x += i.width
    ImageDraw.Draw(sheet).text((6, 5), f"{st}/{name}  {sx}x{sy}x{sz}  cut y={cut}  (left: from SW, right: from NE)", fill=(230, 230, 230))
    sheet.save(out); print("ok", r, flush=True)
