"""
Builds the boon and curse icons (docs/delve/UPGRADES.md, "Icons"): run from GroidWorld/:  python tools/gen_boon_icons.py

Every family has its own SHAPE, PALETTE and ANIMATION, and every boon its own MOTIF (picked from what it does), so no two schools look alike and
no two boons of a school look the same:
  Edge  red kite          a bright glint sweeps across it
  Guard blue bastion      a slow shimmer pulses through the stone, rivets in the corners
  Step  green hexagon     the motif bobs, speed streaks run past
  Spark amber star burst  sparks flicker around the rim
  Mind  violet orb        a ring of light turns round the rim
  Tide  teal drop         a wave rises through it
  Curse black thorn-ring  crimson wisps climb, the whole stone breathes
Writes textures/item/rune_<family>.png (the school's own emblem), rune_<family>_<motif>.png (+ .mcmeta, models/item json) and
data/.../rune_icons.json (boon id -> icon, curse id -> icon), which DelveItems and the Remembrance codex read.
"""
import json
import math
import os

from PIL import Image

HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(HERE, "src/main/resources")
TEX = os.path.join(RES, "assets/groidcinematics/textures/item")
MOD = os.path.join(RES, "assets/groidcinematics/models/item")
DATA = os.path.join(RES, "data/groidcinematics/memory/delve")
N = 8      # frames

GLYPHS = {
    "sword": ["......##", ".....###", "....###.", "#..###..", "##.##...", ".###....", ".##.....", "#..#...."],
    "star": ["...##...", "...##...", "..####..", "########", "########", "..####..", "...##...", "...##..."],
    "target": ["..####..", ".#....#.", "#..##..#", "#.####.#", "#.####.#", "#..##..#", ".#....#.", "..####.."],
    "wing": [".....###", "...#####", ".#######", "#######.", "..#####.", "....###.", ".....##.", "........"],
    "shield": ["########", "########", "########", "########", ".######.", ".######.", "..####..", "...##..."],
    "heart": [".##..##.", "########", "########", "########", ".######.", "..####..", "...##...", "........"],
    "spikes": ["#..#..#.", ".#.#.#..", "..###...", "########", "..###...", ".#.#.#..", "#..#..#.", "........"],
    "drop": ["...##...", "...##...", "..####..", ".######.", ".######.", ".######.", "..####..", "........"],
    "flame": ["...#....", "..##.#..", "..###.#.", ".#####.#", ".######.", ".######.", "..####..", "...##..."],
    "eye": ["........", "..####..", ".##..##.", "###..###", "###..###", ".##..##.", "..####..", "........"],
    "coin": ["..####..", ".######.", "##.##.##", "##.#..##", "##.##.##", ".######.", "..####..", "........"],
    "bolt": ["....###.", "...###..", "..###...", ".######.", "...###..", "..##....", ".##.....", ".#......"],
    "spiral": ["########", "#......#", "#.####.#", "#.#..#.#", "#.#.##.#", "#.#....#", "#.######", "........"],
    "halo": ["..####..", ".#....#.", "#..##..#", "#.#..#.#", "#..##..#", ".#....#.", "..####..", "........"],
    "skull": [".######.", "########", "#.####.#", "#..##..#", "########", ".#.##.#.", ".#.##.#.", "........"],
    "cross": ["...##...", "...##...", "...##...", "########", "########", "...##...", "...##...", "...##..."],
    "chain": ["##..##..", "#.##.#..", "#.##.#..", ".#..###.", "....#.##", "....#.##", ".....##.", "........"],
}
# the emblem of each school (its own icon, shown for the family)
EMBLEM = {"edge": "sword", "guard": "shield", "step": "wing", "spark": "bolt", "mind": "eye", "tide": "drop", "curse": "skull"}

# palettes: outline, dark, mid, light, glyph, glyph shadow
PAL = {
    "edge": ((60, 8, 12), (128, 20, 30), (196, 40, 48), (246, 110, 100), (255, 244, 236), (110, 12, 20)),
    "guard": ((12, 28, 64), (36, 70, 130), (74, 124, 190), (150, 196, 240), (236, 246, 255), (20, 40, 90)),
    "step": ((10, 52, 28), (24, 110, 56), (60, 176, 84), (160, 236, 130), (244, 255, 226), (14, 74, 38)),
    "spark": ((92, 36, 0), (190, 90, 6), (250, 164, 24), (255, 224, 90), (255, 255, 214), (140, 60, 0)),
    "mind": ((38, 12, 70), (86, 38, 140), (140, 84, 206), (206, 160, 250), (250, 236, 255), (60, 22, 104)),
    "tide": ((6, 52, 62), (14, 112, 128), (34, 176, 190), (130, 232, 230), (236, 255, 252), (8, 76, 90)),
    "curse": ((8, 4, 12), (40, 14, 34), (92, 20, 52), (176, 40, 70), (255, 96, 120), (24, 8, 22)),
}


def mask(shape):
    m = [[False] * 16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            if shape == "kite":
                ok = (abs(dx) / 6.6 + abs(dy) / 7.4) <= 1.0
            elif shape == "bastion":
                ok = abs(dx) <= 6.4 and abs(dy) <= 6.4 and not (abs(dx) > 5.2 and abs(dy) > 5.2)
            elif shape == "hex":
                ok = abs(dy) <= 7 and abs(dx) <= 7 - abs(dy) * 0.0 and (abs(dx) * 0.5 + abs(dy) * 0.866 <= 6.4 + 0.5 and abs(dx) <= 6.9)
            elif shape == "burst":
                ok = (abs(dx) + abs(dy) <= 9.2 and (abs(dx) <= 4.6 or abs(dy) <= 4.6)) or (abs(dx) <= 5.4 and abs(dy) <= 5.4)
                ok = ok and abs(dx) <= 7 and abs(dy) <= 7
            elif shape == "orb":
                ok = dx * dx + dy * dy <= 7.1 * 7.1
            elif shape == "drop":
                if dy < -1:
                    ok = abs(dx) <= 0.62 * (dy + 7.6) and dy >= -7.4
                else:
                    ok = dx * dx + (dy - 1.3) ** 2 <= 6.2 * 6.2
                ok = ok or (dx * dx + (dy - 1.3) ** 2 <= 6.2 * 6.2)
            else:  # thorn ring: a ring of spikes
                a = math.atan2(dy, dx)
                r = 5.3 + 2.6 * max(0, math.cos(a * 6)) ** 2
                ok = math.hypot(dx, dy) <= r
            m[y][x] = ok
    return m


SHAPE = {"edge": "kite", "guard": "bastion", "step": "hex", "spark": "burst", "mind": "orb", "tide": "drop", "curse": "thorn"}


def base(fam):
    """The still stone: outline, bevel, gradient fill. Returns a dict (x, y) -> (rgb, depth) with depth 0 outline .. 3 centre."""
    m = mask(SHAPE[fam])
    out = {}
    for y in range(16):
        for x in range(16):
            if not m[y][x]:
                continue
            edge = any(not (0 <= x + a < 16 and 0 <= y + b < 16 and m[y + b][x + a]) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            out[(x, y)] = 0 if edge else 1
    for (x, y), d in list(out.items()):
        if d == 1 and any(out.get((x + a, y + b), 9) == 0 for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))):
            out[(x, y)] = 2      # bevel ring
    for (x, y), d in list(out.items()):
        if d == 1 and y < 7 and x < 8 and any(out.get((x + a, y + b), 9) == 2 for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))):
            pass
    return out


def glyph_pixels(name):
    g = GLYPHS[name]
    return {(4 + x, 4 + y) for y, row in enumerate(g) for x, c in enumerate(row) if c == "#"}


def lerp(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def frame(fam, motif, f):
    pal = PAL[fam]
    st = base(fam)
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    t = f / N
    ph = math.sin(t * 2 * math.pi)
    for (x, y), d in st.items():
        col = pal[0] if d == 0 else pal[3] if d == 2 else lerp(pal[2], pal[1], (y / 15.0))
        # animation of the stone, one idea per school
        if fam == "edge":
            glint = (x + y) - (f * 4 - 4)
            if d != 0 and abs(glint) <= 1:
                col = lerp(col, (255, 255, 255), 0.7 if glint == 0 else 0.35)
        elif fam == "guard":
            pulse = 0.5 + 0.5 * math.sin(t * 2 * math.pi - (x + y) * 0.35)
            if d != 0:
                col = lerp(col, pal[3], 0.35 * pulse)
            if (x, y) in ((3, 3), (12, 3), (3, 12), (12, 12)):
                col = (230, 240, 255) if (f // 2) % 2 else pal[3]
        elif fam == "step":
            if d == 1 and (x - f * 2) % 8 == 0 and y in (3, 6, 9, 12):
                col = pal[3]
        elif fam == "spark":
            if d == 0 and (x * 7 + y * 3 + f * 5) % 9 == 0:
                col = (255, 255, 200)
        elif fam == "mind":
            ang = (math.atan2(y - 7.5, x - 7.5) / (2 * math.pi)) % 1.0
            if d == 2 and abs(((ang - t + 0.5) % 1.0) - 0.5) < 0.09:
                col = (255, 255, 255)
            elif d != 0:
                col = lerp(col, pal[3], 0.15 + 0.15 * math.sin(t * 2 * math.pi))
        elif fam == "tide":
            wave = 15 - (f * 2 + int(1.2 * math.sin(x * 0.9 + t * 6.28))) % 16
            if d != 0 and y == wave:
                col = (210, 255, 250)
            elif d != 0 and y > wave:
                col = lerp(col, pal[3], 0.25)
        elif fam == "curse":
            br = 0.5 + 0.5 * ph
            if d != 0:
                col = lerp(col, pal[3], 0.25 * br)
            if d != 0 and (x * 5 + (y + f * 2) * 3) % 11 == 0 and y < 11:
                col = pal[4]
        im.putpixel((x, y), col + (255,))
    # the motif
    ox, oy = 0, 0
    if fam == "step":
        oy = -1 if f % 4 in (1, 2) else 0
    if fam == "mind":
        oy = 0
    gp = glyph_pixels(motif)
    for (x, y) in gp:
        if (x + 1, y + 1) not in gp:
            sx, sy = x + 1 + ox, y + 1 + oy
            if 0 <= sx < 16 and 0 <= sy < 16 and (x + 1, y + 1) in st:
                im.putpixel((sx, sy), pal[5] + (255,))
    shine = 1.0
    if fam == "spark":
        shine = 0.75 + 0.25 * (1 if f % 3 else 0)
    if fam == "curse":
        shine = 0.8 + 0.2 * (1 if f in (0, 1, 2, 5, 6) else 0)
    gc = tuple(int(c * shine) for c in pal[4])
    for (x, y) in gp:
        sx, sy = x + ox, y + oy
        if 0 <= sx < 16 and 0 <= sy < 16:
            im.putpixel((sx, sy), gc + (255,))
    if fam == "spark":                         # sparks that jump around the rim
        for k in range(3):
            sx, sy = (f * 5 + k * 6) % 16, (f * 3 + k * 7) % 16
            if (sx, sy) in st and st[(sx, sy)] == 0:
                im.putpixel((sx, sy), (255, 250, 190, 255))
    return im


def save(fam, motif, name):
    sheet = Image.new("RGBA", (16, 16 * N), (0, 0, 0, 0))
    for f in range(N):
        sheet.paste(frame(fam, motif, f), (0, 16 * f))
    sheet.save(os.path.join(TEX, name + ".png"))
    speed = {"edge": 2, "guard": 3, "step": 2, "spark": 2, "mind": 2, "tide": 2, "curse": 3}[fam]
    with open(os.path.join(TEX, name + ".png.mcmeta"), "w") as fh:
        json.dump({"animation": {"frametime": speed}}, fh)
    with open(os.path.join(MOD, name + ".json"), "w") as fh:
        json.dump({"parent": "item/generated", "textures": {"layer0": "groidcinematics:item/" + name}}, fh, indent=2)


def motif_of(fxs, fam):
    """The motif a boon or curse wears, from what its first effects do."""
    for f in fxs:
        t = f["t"]
        a = f.get("attr", "").split(".")[-1]
        if t == "attr":
            m = {"attack_damage": "sword", "attack_speed": "chain", "movement_speed": "wing", "armor": "shield", "max_health": "heart"}.get(a)
            if m:
                return m
        m = {"crit": "star", "crit_effect": "star", "crit_burst": "star", "first_strike": "target", "nth_hit": "target", "lifesteal": "drop", "kill_heal": "drop",
             "elite_kill_heal": "drop", "heal_mult": "heart", "thorns": "spikes", "hurt_effect": "spikes", "hurt_nova": "spikes", "hit_fire": "flame", "kill_burst": "flame",
             "hit_effect": "bolt", "mark": "eye", "frag_mult": "coin", "spoils_mult": "coin", "kill_absorb": "halo", "kill_effect": "halo", "low_health": "cross",
             "taken_mult": "shield", "no_heal": "cross", "reaction_mult": "bolt", "curse_power": "skull", "dmg": "sword", "proc": "spiral"}.get(t)
        if m:
            return m
    return EMBLEM[fam]


def main():
    d = json.load(open(os.path.join(DATA, "boons.json"), encoding="utf-8"))
    boons, curses = {}, {}
    names = set()
    for fam in EMBLEM:
        save(fam, EMBLEM[fam], "rune_" + fam)
    for b in d["boons"]:
        fam = b["family"].lower()
        mo = motif_of(b["fx"], fam)
        # a duo boon (needs two schools) wears its first school's stone with the second school's emblem, so it reads as both
        if b.get("needs"):
            mo = EMBLEM[b["needs"][-1].lower()] if b["needs"][-1].lower() in EMBLEM else mo
        n = "rune_%s_%s" % (fam, mo)
        names.add((fam, mo, n))
        boons[b["id"]] = n
    for c in d["curses"]:
        mo = motif_of(c["fx"], "curse")
        n = "rune_curse_" + mo
        names.add(("curse", mo, n))
        curses[c["id"]] = n
    for fam, mo, n in sorted(names):
        save(fam, mo, n)
    allnames = sorted({n for *_, n in names} | {"rune_" + f for f in EMBLEM})
    with open(os.path.join(DATA, "rune_icons.json"), "w", encoding="utf-8") as fh:
        json.dump({"_comment": "built by tools/gen_boon_icons.py", "icons": allnames, "boons": boons, "curses": curses}, fh, indent=1)
    print(len(names), "icons,", len(boons), "boons,", len(curses), "curses")


if __name__ == "__main__":
    main()
