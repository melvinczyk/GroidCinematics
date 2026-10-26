"""Mood faces for the Wisp: for every colour texture (and the glow layer), a _happy, a _sad and a _battle copy with the front face redrawn.

Front face of the body is x 8..15, y 8..16 of the 32x32 texture (8x9x8 box at texOffs 0,0).
Happy (it likes them): eyes become upturned arcs (^ ^). Sad (it is cold with them): eyes narrow to flat lines with a dark lid above, and the
body's own mouth pixels shrink to one row (the glowing mouth part is shrunk in WispRenderer to match).
Battle (it is guarding them): eyes slant down toward the middle, dark brows over them, a hard, ready look.
Run: python3 tools/gen_wisp_faces.py
"""
from pathlib import Path
from PIL import Image

TEX = Path(__file__).resolve().parent.parent / "GroidWorld/src/main/resources/assets/groidcinematics/textures/entity"
FX, FY = 8, 8                                   # front face origin
EYES = [(2, 4), (1, 5), (2, 5), (5, 4), (5, 5), (6, 5)]          # face-local eye pixels as drawn now (white, glowing)
HAPPY_EYES = [(0, 5), (1, 4), (2, 5), (5, 5), (6, 4), (7, 5)]    # ^ ^
SAD_EYES = [(1, 5), (2, 5), (5, 5), (6, 5)]                      # half-closed: flat lines
SAD_LIDS = [(1, 4), (2, 4), (5, 4), (6, 4)]                      # the lid above them, dark
BATTLE_EYES = [(1, 4), (2, 5), (5, 5), (6, 4)]                   # slanted down toward the middle: angry
BATTLE_BROWS = [(0, 4), (1, 3), (6, 3), (7, 4)]                  # dark brows, dropping away from the middle
MOUTH_LOWER = [(3, 7), (4, 7), (3, 8), (4, 8)]                   # the mouth's lower two rows (row 6 stays)


def px(x, y):
    return FX + x, FY + y


def recolour(im, pts, colour):
    for x, y in pts:
        im.putpixel(px(x, y), colour)


def face(src, dst, mood, glow):
    im = Image.open(src).convert("RGBA")
    eye = (255, 255, 255, 255)
    body = im.getpixel(px(0, 4)) if not glow else (0, 0, 0, 0)      # the body colour beside the eyes (row 12 edge)
    under = im.getpixel(px(0, 6)) if not glow else (0, 0, 0, 0)     # the darker band the mouth sits in
    dark = im.getpixel(px(1, 6)) if not glow else (0, 0, 0, 0)      # the darkest shade (the brow-like marks)
    recolour(im, EYES, body)
    if mood == "happy":
        recolour(im, HAPPY_EYES, eye)
    elif mood == "battle":
        recolour(im, BATTLE_EYES, eye)
        if not glow:
            recolour(im, BATTLE_BROWS, dark)
    else:
        recolour(im, SAD_EYES, eye)
        if not glow:
            recolour(im, SAD_LIDS, dark)
            recolour(im, MOUTH_LOWER, under)
    im.save(dst)


def main():
    for src in sorted(TEX.glob("wisp*.png")):
        if src.stem.endswith(("_happy", "_sad", "_battle")):
            continue
        glow = src.stem == "wisp_glow"
        for mood in ("happy", "sad", "battle"):
            face(src, src.with_name(f"{src.stem}_{mood}.png"), mood, glow)
            print("wrote", src.stem + "_" + mood)


if __name__ == "__main__":
    main()

