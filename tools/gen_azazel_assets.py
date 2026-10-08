#!/usr/bin/env python3
"""The Divine Chariot's scenes draw Apotheosis's and Fallen Gems and Affixes's own gem, rarity-material, sigil and augment icons
(Azazel's condensed power, loose in the world). Copies them out of the pack's jars into
  assets/groidcinematics/textures/fx/azazel/<name>.png
(animated strips cut to their first frame). The names are the contract with azazel/client/AzazelStage.GEMS.

  python tools/gen_azazel_assets.py [path/to/pack/mods]
Needs Pillow.
"""
import io
import os
import sys
import zipfile

from PIL import Image

MODS = sys.argv[1] if len(sys.argv) > 1 else os.path.expanduser(r"~/curseforge/minecraft/Instances/Groid Pack OG/mods")
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "groidcinematics", "textures", "fx", "azazel")

APO = "assets/apotheosis/textures/items/"
FGA = "assets/fallen_gems_affixes/textures/items/"
FGA_GEM = "assets/apotheosis/textures/items/gems/"
# (jar prefix, path inside, out name)
WANT = [("Apotheosis-1.20.1-7.4.8", APO + "gems/" + n + ".png", n) for n in
        "warlord samurai royalty solar lunar inferno lightning forest earth endersurge guardian splendor tyrannical queen mageslayer slipstream blood_lord brawlers combatant breach".split()]
WANT += [("fallen_gems_affixes", FGA_GEM + "boss_gems/" + n + ".png", n) for n in
         "blood_tyrant fallen_warrior guardian_of_hell howling_storm infernal_overlord ruler_of_abyss void_guardian withered_sentinel".split()]
WANT += [("fallen_gems_affixes", FGA_GEM + n + ".png", n) for n in "hallowed_relic hemophage_core paradox ragnarok void_hunter".split()]
WANT += [("Apotheosis-1.20.1-7.4.8", APO + n + ".png", n) for n in
         "common_material uncommon_material rare_material epic_material mythic_material gem_dust gem_fused_slate".split()]
WANT += [("fallen_gems_affixes", FGA + "fabled_material.png", "fabled_material")]
WANT += [("fallen_gems_affixes", FGA + "sigil_of_" + n + ".png", "sigil_" + n) for n in
         "ascension confluence elevation erasure prismatic_conversion severance transmutation".split()]
WANT += [("fallen_gems_affixes", FGA + "augments/" + n + ".png", "augment_" + n) for n in
         "cascade convergence duality gem_power genesis malice supremacy".split()]


def jar(prefix):
    for f in sorted(os.listdir(MODS)):
        if f.startswith(prefix) and f.endswith(".jar"):
            return zipfile.ZipFile(os.path.join(MODS, f))
    raise SystemExit("no jar starting with " + prefix)


def main():
    os.makedirs(OUT, exist_ok=True)
    jars = {}
    for prefix, path, name in WANT:
        z = jars.setdefault(prefix, jar(prefix))
        im = Image.open(io.BytesIO(z.read(path))).convert("RGBA")
        if im.height > im.width:  # an animation strip: the first frame
            im = im.crop((0, 0, im.width, im.width))
        im.save(os.path.join(OUT, name + ".png"))
    print("wrote", len(WANT), "icons to", os.path.normpath(OUT))


if __name__ == "__main__":
    main()
