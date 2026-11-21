"""Delve boss variants' skins (docs/delve/ENCOUNTERS.md, "Adding a variant"): each is its base mob's own texture recoloured, on the same UV layout.

    python tools/make_delve_skins.py [id ...] [--sheet out.png]        (from GroidWorld/; reads the pack's jars)

The recolour keeps the base's light and shade (its value channel, softened toward the middle) and moves its colours into the variant's palette: a hue
and saturation for the light parts and another for the dark, blended by brightness, so a variant reads as the same creature made of something else
(soft and low contrast, sampled from the base: feedback-reuse-mob-bodies-soft-textures). Transparent pixels stay as they are. --sheet writes base and
variant side by side for a look before shipping.
"""
import colorsys, glob, io, os, sys, zipfile

from PIL import Image

MODS = next((d for d in (os.environ.get("GROID_MODS", ""), r"C:/Users/Nick/curseforge/minecraft/Instances/Groid Pack OG/mods/",
                         os.path.expanduser("~/Documents/curseforge/minecraft/Instances/Groid Pack OG/mods/")) if d and os.path.isdir(d)), "")
OUT = "src/main/resources/assets/groidcinematics/textures/entity/delve/"

# Never a Mythic (tier 5) base: no delve holds one.
# id: (jar glob, texture in the jar, light (hue deg, sat), dark (hue deg, sat), value gain, keep: share of the base's own colour)
SKINS = {
    "frost_sentinel": ("legendarymonsters*.jar", "assets/legendary_monsters/textures/entity/dune_sentinel/dune_sentinel.png", (195, 0.30), (215, 0.45), 1.10, 0.10),
    "petrified_gladiator": ("L_Enders_Cataclysm*.jar", "assets/cataclysm/textures/entity/koboleton/kobolediator.png", (40, 0.08), (30, 0.12), 0.95, 0.10),
    "mummified_aptrgangr": ("L_Enders_Cataclysm*.jar", "assets/cataclysm/textures/entity/draugar/aptrgangr.png", (44, 0.38), (28, 0.45), 1.05, 0.15),
    "containment_prowler": ("L_Enders_Cataclysm*.jar", "assets/cataclysm/textures/entity/factory/the_prowler.png", (78, 0.55), (110, 0.35), 1.0, 0.15),
    "polarized_prowler": ("L_Enders_Cataclysm*.jar", "assets/cataclysm/textures/entity/factory/the_prowler.png", (205, 0.65), (355, 0.60), 1.10, 0.05),
    "soul_gladiator": ("L_Enders_Cataclysm*.jar", "assets/cataclysm/textures/entity/koboleton/kobolediator.png", (180, 0.45), (200, 0.35), 1.05, 0.08),
    "irradiated_creeper": ("mutantmonsters*.jar", "assets/mutantmonsters/textures/entity/mutant_creeper.png", (56, 0.70), (95, 0.20), 0.95, 0.05),
    "tesla_executioner": ("eeeabsmobs*.jar", "assets/eeeabsmobs/textures/entity/immortal_executioner.png", (205, 0.75), (225, 0.60), 1.30, 0.05),
    "soul_executioner": ("eeeabsmobs*.jar", "assets/eeeabsmobs/textures/entity/immortal_executioner.png", (170, 0.40), (185, 0.30), 1.20, 0.05),
    # 2026-11-13: one more type of our own for every set (ENCOUNTERS.md, "Variant types")
    "gilded_gladiator": ("L_Enders_Cataclysm*.jar", "assets/cataclysm/textures/entity/koboleton/kobolediator.png", (45, 0.55), (30, 0.50), 1.10, 0.08),
    "verdigris_prowler": ("L_Enders_Cataclysm*.jar", "assets/cataclysm/textures/entity/factory/the_prowler.png", (160, 0.35), (25, 0.50), 1.0, 0.12),
    "mossbound_aptrgangr": ("L_Enders_Cataclysm*.jar", "assets/cataclysm/textures/entity/draugar/aptrgangr.png", (95, 0.35), (70, 0.25), 1.10, 0.15),
    "lodestone_gladiator": ("L_Enders_Cataclysm*.jar", "assets/cataclysm/textures/entity/koboleton/kobolediator.png", (215, 0.25), (230, 0.35), 1.0, 0.08),
    "sculkbound_gladiator": ("L_Enders_Cataclysm*.jar", "assets/cataclysm/textures/entity/koboleton/kobolediator.png", (180, 0.55), (205, 0.60), 0.85, 0.05),
    "brazen_prowler": ("L_Enders_Cataclysm*.jar", "assets/cataclysm/textures/entity/factory/the_prowler.png", (22, 0.60), (10, 0.55), 1.05, 0.10),
    "barrow_aptrgangr": ("L_Enders_Cataclysm*.jar", "assets/cataclysm/textures/entity/draugar/aptrgangr.png", (200, 0.15), (220, 0.25), 1.15, 0.20),
    "brass_prowler": ("L_Enders_Cataclysm*.jar", "assets/cataclysm/textures/entity/factory/the_prowler.png", (45, 0.60), (35, 0.55), 1.10, 0.10),
    "rime_executioner": ("eeeabsmobs*.jar", "assets/eeeabsmobs/textures/entity/immortal_executioner.png", (195, 0.35), (210, 0.45), 1.20, 0.05),
    "blighted_executioner": ("eeeabsmobs*.jar", "assets/eeeabsmobs/textures/entity/immortal_executioner.png", (85, 0.60), (110, 0.40), 1.10, 0.05),
}


def base(jar_glob, path):
    for j in glob.glob(MODS + jar_glob):
        with zipfile.ZipFile(j) as z:
            if path in z.namelist(): return Image.open(io.BytesIO(z.read(path))).convert("RGBA")
    raise SystemExit(f"not found: {path} in {jar_glob}")


def recolour(img, light, dark, gain, keep):
    out = img.copy()
    px, po = img.load(), out.load()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            if a == 0: continue
            h0, s0, v0 = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            v = min(1.0, (0.5 + (v0 - 0.5) * 0.85) * gain)                          # softened toward the middle: low contrast
            k = v0 ** 0.8                                                              # light parts take the light colour, dark the dark
            hue = ((light[0] * k + dark[0] * (1 - k)) % 360) / 360 if abs(light[0] - dark[0]) < 180 else (light[0] if k > 0.5 else dark[0]) / 360
            sat = light[1] * k + dark[1] * (1 - k)
            nr, ng, nb = colorsys.hsv_to_rgb(hue, sat, v)
            po[x, y] = (int((nr * (1 - keep) + r / 255 * keep) * 255), int((ng * (1 - keep) + g / 255 * keep) * 255), int((nb * (1 - keep) + b / 255 * keep) * 255), a)
    return out


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    sheet = sys.argv[sys.argv.index("--sheet") + 1] if "--sheet" in sys.argv else None
    if sheet in args: args.remove(sheet)
    os.makedirs(OUT, exist_ok=True)
    pairs = []
    for id, (jar, path, light, dark, gain, keep) in SKINS.items():
        if args and id not in args: continue
        b = base(jar, path)
        v = recolour(b, light, dark, gain, keep)
        v.save(OUT + id + ".png")
        pairs.append((id, b, v))
        print(f"{id}: {b.width}x{b.height} from {path}")
    if sheet:
        scale = 4
        w = max(p[1].width for p in pairs) * scale
        h = sum(p[1].height for p in pairs) * scale
        s = Image.new("RGBA", (w * 2 + 8, h + 8 * len(pairs)), (40, 40, 40, 255))
        y = 0
        for _, b, v in pairs:
            s.paste(b.resize((b.width * scale, b.height * scale), Image.NEAREST), (0, y))
            s.paste(v.resize((v.width * scale, v.height * scale), Image.NEAREST), (w + 8, y))
            y += b.height * scale + 8
        s.save(sheet)


if __name__ == "__main__":
    main()
