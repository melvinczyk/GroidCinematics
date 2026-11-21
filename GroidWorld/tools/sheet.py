#!/usr/bin/env python3
"""Contact sheet of autoshot frames: python tools/sheet.py <glob under run/screenshots> <out.png> [cols] [width] [rate] [from] [to]

Frames are labelled with their scene tick (and, with a rate, the performance tick = tick * rate). Newest-first order is not
used: frames are sorted by their index in the file name (cine_<scene>_<index>_t<tick>.png).
"""
import glob, os, re, sys
from PIL import Image, ImageDraw

pattern, out = sys.argv[1], sys.argv[2]
cols = int(sys.argv[3]) if len(sys.argv) > 3 else 4
width = int(sys.argv[4]) if len(sys.argv) > 4 else 480
rate = float(sys.argv[5]) if len(sys.argv) > 5 else 0
lo = int(sys.argv[6]) if len(sys.argv) > 6 else 0
hi = int(sys.argv[7]) if len(sys.argv) > 7 else None
root = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'run', 'screenshots')
files = sorted(glob.glob(os.path.join(root, pattern)))
files = files[lo:hi]
if not files:
    sys.exit('no frames match ' + pattern)
thumbs = []
for f in files:
    im = Image.open(f).convert('RGB')
    h = int(im.height * width / im.width)
    im = im.resize((width, h), Image.LANCZOS)
    m = re.search(r'_t(\d+)\.png$', f)
    tick = int(m.group(1)) if m else 0
    label = f't{tick}' + (f' (perf {int(tick * rate)})' if rate else '')
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 8 * len(label) + 8, 16], fill=(0, 0, 0))
    d.text((4, 2), label, fill=(255, 255, 160))
    thumbs.append(im)
rows = (len(thumbs) + cols - 1) // cols
cell_h = thumbs[0].height
sheet = Image.new('RGB', (cols * width, rows * cell_h), (20, 20, 20))
for i, im in enumerate(thumbs):
    sheet.paste(im, ((i % cols) * width, (i // cols) * cell_h))
sheet.save(out)
print(out, len(thumbs), 'frames', sheet.size)
