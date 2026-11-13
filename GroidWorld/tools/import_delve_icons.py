"""Imports the Delve's item art from the three Hungry (Hungry22) packs (rune1, key1, reforge1: BY-NC-SA 4.0, credit in docs/notices/NOTICE-hungry.txt).

    python tools/import_delve_icons.py <folder holding the unzipped rune1/ key1/ reforge1/>

Writes textures (animated runes keep their frame strip and get a clean .mcmeta), flat item models and the lang lines, into
src/main/resources/assets/groidcinematics. Idempotent. Run from GroidWorld/. The unzipped packs are untrusted data: this only reads their images.
"""
import json, os, shutil, sys

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "groidcinematics")
TEX = os.path.join(ROOT, "textures", "item")
MOD = os.path.join(ROOT, "models", "item")
LANG = os.path.join(ROOT, "lang", "en_us.json")

# item id -> (pack, source file, English name)
ITEMS = {
    "fragment": ("reforge1", "reforge_orange_small1", "Fragment"),
    "fragment_cluster": ("reforge1", "reforge_orange_big1", "Fragment Cluster"),
    "fragment_hoard": ("reforge1", "reforge_orange_big3", "Fragment Hoard"),
    "point": ("reforge1", "reforge_purple_big1", "Point"),
    "rune_edge": ("rune1", "red", "Rune of the Edge"),
    "rune_guard": ("rune1", "blue", "Rune of the Guard"),
    "rune_step": ("rune1", "lime", "Rune of the Step"),
    "rune_spark": ("rune1", "yellow", "Rune of the Spark"),
    "rune_mind": ("rune1", "purple", "Rune of the Mind"),
    "rune_tide": ("rune1", "navy", "Rune of the Tide"),
    "rune_curse": ("rune1", "pink", "Rune of the Curse"),
    "rune_blank": ("rune1", "normal1", "Blank Rune"),
}
for k, name in (("copper", "Copper"), ("fire", "Ember"), ("golden", "Golden"), ("ice", "Frost"), ("iron", "Iron"), ("mythic", "Mythic"), ("stone", "Stone"), ("wood", "Wooden")):
    ITEMS["delve_key_" + k] = ("key1", k + "_key1", name + " Delve Key")


def find(base, pack, stem):
    for root, _, files in os.walk(os.path.join(base, pack, "en", "nexo-type")):
        if stem + ".png" in files and "/textures/items" in root.replace("\\", "/"):
            return os.path.join(root, stem + ".png")
    raise SystemExit("missing " + pack + "/" + stem)


def main(base):
    os.makedirs(TEX, exist_ok=True)
    os.makedirs(MOD, exist_ok=True)
    lang = json.load(open(LANG, encoding="utf-8"))
    for item, (pack, stem, name) in ITEMS.items():
        src = find(base, pack, stem)
        shutil.copyfile(src, os.path.join(TEX, item + ".png"))
        meta = src + ".mcmeta"
        out = os.path.join(TEX, item + ".png.mcmeta")
        if os.path.exists(meta):
            anim = json.load(open(meta, encoding="utf-8")).get("animation")
            if anim:
                json.dump({"animation": anim}, open(out, "w", encoding="utf-8"))
        elif os.path.exists(out):
            os.remove(out)
        with open(os.path.join(MOD, item + ".json"), "w", encoding="utf-8") as f:
            json.dump({"parent": "item/generated", "textures": {"layer0": "groidcinematics:item/" + item}}, f, indent=2)
            f.write("\n")
        lang["item.groidcinematics." + item] = name
    with open(LANG, "w", encoding="utf-8") as f:
        json.dump(lang, f, indent=2, ensure_ascii=False)
        f.write("\n")
    print(len(ITEMS), "items imported")


if __name__ == "__main__":
    if len(sys.argv) != 2:
        raise SystemExit(__doc__)
    main(sys.argv[1])
