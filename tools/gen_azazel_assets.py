#!/usr/bin/env python3
"""The Divine Chariot's scenes draw the pack's own gem and rarity-material icons (Azazel's condensed power): Apotheosis (the pack's
7.3.5-groid4), Apotheotic Additions (which re-textures some of Apotheosis's, the Ancient material among them, and adds the three rarities
past Ancient, Artifact, Heirloom and Esoteric, and the gems cut from the world's great beings) and Fallen Gems and Affixes. A texture that
Apotheotic Additions overrides is taken from it, as the game shows it. Copies them out of the pack's jars into
  assets/groidcinematics/textures/fx/azazel/<name>.png
(an animated strip cut to its brightest frame). The names are the contract with azazel/client/AzazelStage.

  python tools/gen_azazel_assets.py [path/to/pack/mods]
Needs Pillow.
"""
import glob
import io
import os
import sys
import zipfile

from PIL import Image

MODS = sys.argv[1] if len(sys.argv) > 1 else os.path.expanduser(r"~/curseforge/minecraft/Instances/Groid Pack OG/mods")
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "groidcinematics", "textures", "fx", "azazel")

APO_JAR, AA_JAR, FGA_JAR = "Apotheosis-1.20.1-7.3.5-groid4", "ApotheoticAdditions", "fallen_gems_affixes"
APO = "assets/apotheosis/textures/items/"
AA = "assets/apotheotic_additions/textures/item/"
FGA = "assets/fallen_gems_affixes/textures/items/"

# Apotheosis's own gems: the world's elements, as the player first finds them
BASE_GEMS = "solar lunar inferno lightning forest earth endersurge splendor warlord samurai royalty guardian tyrannical queen mageslayer slipstream blood_lord brawlers combatant breach ballast".split()
# Apotheotic Additions' gems cut from the great beings (crafted from their trophies)
BOSS_GEMS = "ignis leviathan remnant maledictus monstrosity ender_dragon wither warden harbringer frostmaw lich hydra naga snow_queen cornelia sunbird ur-ghast wroughtnaut slider".split()
# Fallen Gems and Affixes' boss gems and its own
FALLEN_GEMS = "blood_tyrant fallen_warrior guardian_of_hell howling_storm infernal_overlord ruler_of_abyss void_guardian withered_sentinel".split()
FALLEN_OWN = "hallowed_relic hemophage_core paradox ragnarok void_hunter".split()

# (name, [(jar, path)] in priority order: the first jar that has it wins, as the resource packs do in game)
WANT = []
for n in BASE_GEMS:
    WANT.append((n, [(AA_JAR, APO + "gems/" + n + ".png"), (APO_JAR, APO + "gems/" + n + ".png")]))
for n in BOSS_GEMS:
    WANT.append((n.replace("-", "_"), [(AA_JAR, APO + "gems/" + n + ".png")]))
for n in FALLEN_GEMS:
    WANT.append((n, [(FGA_JAR, APO + "gems/boss_gems/" + n + ".png")]))
for n in FALLEN_OWN:
    WANT.append((n, [(FGA_JAR, APO + "gems/" + n + ".png")]))
for n in "common uncommon rare epic mythic".split():
    WANT.append((n + "_material", [(AA_JAR, APO + n + "_material.png"), (APO_JAR, APO + n + "_material.png")]))
WANT.append(("ancient_material", [(AA_JAR, APO + "ancient_material.png")]))
for n in "artifact heirloom esoteric".split():
    WANT.append((n + "_material", [(AA_JAR, AA + n + "_material.png")]))
WANT.append(("fabled_material", [(FGA_JAR, FGA + "fabled_material.png")]))
WANT.append(("gem_dust", [(AA_JAR, APO + "gem_dust.png"), (APO_JAR, APO + "gem_dust.png")]))


def jar(prefix):
    for f in sorted(os.listdir(MODS)):
        if f.startswith(prefix) and f.endswith(".jar"):
            return zipfile.ZipFile(os.path.join(MODS, f))
    raise SystemExit("no jar starting with " + prefix)


def main():
    os.makedirs(OUT, exist_ok=True)
    for old in glob.glob(os.path.join(OUT, "*.png")):
        os.remove(old)
    jars = {}
    for name, sources in WANT:
        for prefix, path in sources:
            z = jars.setdefault(prefix, jar(prefix))
            if path in z.namelist():
                im = Image.open(io.BytesIO(z.read(path))).convert("RGBA")
                if im.height > im.width:  # an animation strip: its brightest frame
                    frames = [im.crop((0, y, im.width, y + im.width)) for y in range(0, im.height - im.width + 1, im.width)]
                    im = max(frames, key=lambda f: sum(sum(px[:3]) * px[3] for px in f.getdata()))
                im.save(os.path.join(OUT, name + ".png"))
                break
        else:
            raise SystemExit("not found: " + name)
    print("wrote", len(WANT), "icons to", os.path.normpath(OUT))


if __name__ == "__main__":
    main()
