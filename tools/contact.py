#!/usr/bin/env python3
"""Contact sheet of autoshot frames: python tools/contact.py <out.png> <cols> <width> <glob> [first last]"""
import glob
import os
import sys

from PIL import Image, ImageDraw

out, cols, w, pat = sys.argv[1], int(sys.argv[2]), int(sys.argv[3]), sys.argv[4]
files = sorted(glob.glob(pat))
if len(sys.argv) > 6:
    files = files[int(sys.argv[5]):int(sys.argv[6])]
ims = [Image.open(f).convert('RGB') for f in files]
h = int(ims[0].height * w / ims[0].width)
rows = (len(ims) + cols - 1) // cols
sheet = Image.new('RGB', (cols * w, rows * h))
d = ImageDraw.Draw(sheet)
for i, (f, im) in enumerate(zip(files, ims)):
    x, y = (i % cols) * w, (i // cols) * h
    sheet.paste(im.resize((w, h)), (x, y))
    d.text((x + 6, y + 4), os.path.basename(f).replace('cine_', '').replace('.png', ''), fill=(255, 220, 90))
sheet.save(out)
print(out, len(files))
