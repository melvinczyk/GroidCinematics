import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.expanduser("~/.claude/skills/3dixel/core"))
import geoview as G, render
from PIL import Image
R = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "..", "..", "src/main/resources/assets/traveloptics/"))
TEX = R + "/textures/entity/zaevorath/zaevorath_nature.png"
def shot(geo, ov, name, only=None, skip=()):
    ps = G.drop_to_ground(G.load(R + f"/geo/{geo}.geo.json", TEX, override=ov, only=only, skip=skip))
    view = dict(render.fit(ps, (480, 420), 28), shadow=0.5)
    return render.strip([render.shot(ps, y, (480, 420), view) for y in (-35, -100)])
if __name__ == "__main__":
    out = []
    for rx in (-70, -45, 45, 70):
        out.append(shot("zaevorath_head", {"Midbody": [rx, 0, 0], "Bodymidlast": [0, 0, 0]}, f"m{rx}"))
    W = Image.new("RGB", (out[0].width, sum(i.height for i in out)))
    y = 0
    for i in out: W.paste(i, (0, y)); y += i.height
    W.resize((W.width // 2, W.height // 2)).save("sheets/maw_pose_try.png")
