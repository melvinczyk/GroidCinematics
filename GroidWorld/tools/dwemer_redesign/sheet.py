"""Contact sheet of a clip: posed 3dixel renders at chosen times."""
import sys, os
sys.path.insert(0, os.path.expanduser("~/.claude/skills/3dixel/core"))
import render, export
from PIL import Image, ImageDraw


def clip_sheet(parts, bones, clip, times, out, view=None, yaw=-35, size=(300, 300), cols=6, label=""):
    base = view or render.fit(parts, size, 24)
    base = dict(base, shadow=0.5)
    frames = []
    for t in times:
        ps = export.pose_parts(parts, bones, clip, t)
        im = render.shot(ps, yaw, size, base)
        ImageDraw.Draw(im).text((6, 4), f"{label} t={t:.2f}", fill=(235, 235, 235))
        frames.append(im)
    rows = (len(frames) + cols - 1) // cols
    sheet = Image.new("RGB", (size[0] * cols, size[1] * rows), render.BG)
    for i, f in enumerate(frames): sheet.paste(f, ((i % cols) * size[0], (i // cols) * size[1]))
    sheet.save(out)
