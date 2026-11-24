"""Unquiet orb art: the dark pearl (tools/orb_art/unquiet_base_<tier>.png, gen_orbs.py's Unquiet tint) made grand and alive, 48 frames a loop:
a two-armed vortex of the tier's light turning inside the dark, a core that breathes, a bright crest running round the rim, and stars that wink at the corners.
Run from GroidWorld/:  python tools/gen_unquiet_orbs.py [--preview run/orb_preview]   (writes unquiet_orb_<tier>.png + .mcmeta)

Loop: 48 frames at frametime 2 (2.4 s). The vortex turns once in 24 frames, the crest once in 16, the core breathes once in 24, the base pearl's own frames
(1, 12 or 16) divide 48: every motion is back at its start after the last frame.
"""
import json, math, sys
from pathlib import Path
from PIL import Image

HERE = Path(__file__).resolve().parent
RES = HERE.parent / "src/main/resources/assets/groidcinematics/textures/item"
N, FT = 48, 2
TIERS = {"artifact": (0xEC, 0x99, 0x6B), "heirloom": (0xE0, 0x30, 0x30), "esoteric": (0xA0, 0x50, 0xF0)}
STARS = [((1, 1), 0), ((14, 2), 12), ((14, 14), 24), ((1, 13), 36)]     # corner cell, frame it peaks at


def mix(a, b, k):
    return tuple(int(a[i] + (b[i] - a[i]) * k) for i in range(3))


def frames_of(im):
    n = im.height // 16
    return [im.crop((0, i * 16, 16, i * 16 + 16)) for i in range(n)]


def grand(base, col):
    src = frames_of(base)
    mid, bright, hot, white = col, mix(col, (255, 255, 255), 0.45), mix(col, (255, 255, 255), 0.75), (255, 255, 255)
    out = []
    for t in range(N):
        im = src[t % len(src)].copy()
        px = im.load()
        solid = {(x, y) for y in range(16) for x in range(16) if px[x, y][3] > 0}
        rim = {(x, y) for (x, y) in solid if any((x + dx, y + dy) not in solid for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))}
        # the round body's middle: the widest row band (the Esoteric pearl's drip hangs below it)
        rows = [y for y in range(16) if sum((x, y) in solid for x in range(16)) >= 6]
        cy = (min(rows) + max(rows)) / 2
        xs = [x for (x, y) in solid if min(rows) <= y <= max(rows)]
        cx = (min(xs) + max(xs)) / 2
        R = (max(rows) - min(rows)) / 2
        spin = 2 * math.pi * t / 24
        breath = 0.5 + 0.5 * math.sin(2 * math.pi * t / 24)
        crest = 2 * math.pi * t / 16
        for (x, y) in solid:
            dx, dy = x - cx, y - cy
            r = math.hypot(dx, dy)
            a = math.atan2(dy, dx)
            if (x, y) in rim:
                if y > max(rows): continue                             # the drip keeps its own colour
                d = abs((a - crest + math.pi) % (2 * math.pi) - math.pi)
                if d < 0.45: px[x, y] = (*white, 255)
                elif d < 0.95: px[x, y] = (*hot, 255)
                else: px[x, y] = (*mix(px[x, y][:3], mid, 0.5), 255)    # the rest of the rim a step down, so the crest reads
                continue
            if r < 1.2 + 0.6 * breath:                                  # the core
                px[x, y] = (*(white if breath > 0.55 and r < 0.8 else hot if breath > 0.3 else bright), 255)
                continue
            if r > R - 0.8: continue
            arm = math.cos(2 * (a - spin) - 1.1 * r)                     # two arms, wound into a spiral
            fade = 1 - r / R
            if arm > 0.93 - 0.25 * fade: px[x, y] = (*bright, 255)
            elif arm > 0.62: px[x, y] = (*mix(px[x, y][:3], mid, 0.55), 255)
        for (sx, sy), peak in STARS:                                    # a star winks out of the dark at each corner in turn
            k = (t - peak) % N
            if k > 4 or (sx, sy) in solid: continue
            c = white if k == 2 else hot if k in (1, 3) else bright
            px[sx, sy] = (*c, 255)
            if k == 2:
                for ddx, ddy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    q = (sx + ddx, sy + ddy)
                    if 0 <= q[0] < 16 and 0 <= q[1] < 16 and q not in solid and px[q][3] == 0: px[q] = (*bright, 200)
        out.append(im)
    return out


def strip(frames):
    s = Image.new("RGBA", (16, 16 * len(frames)))
    for i, f in enumerate(frames): s.paste(f, (0, i * 16))
    return s


def main():
    prev = sys.argv[sys.argv.index("--preview") + 1] if "--preview" in sys.argv else None
    rows = {}
    for tier, col in TIERS.items():
        fr = grand(Image.open(HERE / f"orb_art/unquiet_base_{tier}.png").convert("RGBA"), col)
        rows[tier] = fr
        if prev: continue
        strip(fr).save(RES / f"unquiet_orb_{tier}.png")
        (RES / f"unquiet_orb_{tier}.png.mcmeta").write_text(json.dumps({"animation": {"frametime": FT}}, indent=2))
    if prev:
        p = Path(prev); p.mkdir(parents=True, exist_ok=True)
        S, G = 6, 2
        sheet = Image.new("RGBA", (16 * 16 * S // 2 + 200, 3 * (16 * S + 20) * 2), (34, 34, 42, 255))
        for r, tier in enumerate(TIERS):
            plain = frames_of(Image.open(RES / f"memory_orb_{tier}.png").convert("RGBA"))[0]
            y0 = r * 2 * (16 * S + 20)
            sheet.paste(plain.resize((16 * S, 16 * S), Image.NEAREST), (0, y0), plain.resize((16 * S, 16 * S), Image.NEAREST))
            for i in range(0, N, 3):
                f = rows[tier][i].resize((16 * S // 2 * 2, 16 * S), Image.NEAREST)
                col_i = i // 3
                xx, yy = 16 * S + 10 + (col_i % 8) * (16 * S + G), y0 + (col_i // 8) * (16 * S + G)
                sheet.paste(f, (xx, yy), f)
            for i in range(4):                                          # 1x, as in the hotbar
                f = rows[tier][i * 12]
                sheet.paste(f, (20 + i * 20, y0 + 16 * S + 30), f)
        sheet.save(p / "unquiet_sheet.png")
        for tier in TIERS:
            gf = []
            for f in rows[tier]:
                bg = Image.new("RGBA", (16, 16), (34, 34, 42, 255)); bg.alpha_composite(f)
                gf.append(bg.resize((128, 128), Image.NEAREST).convert("P", palette=Image.ADAPTIVE))
            gf[0].save(p / f"unquiet_{tier}.gif", save_all=True, append_images=gf[1:], duration=100, loop=0)
        print("preview in", p)
    else:
        print("unquiet orb textures written")


if __name__ == "__main__":
    main()
