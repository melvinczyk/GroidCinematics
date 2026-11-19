"""
Builds data/groidcinematics/memory/delve/curios.json, the pool of a delve's relics: every curio the pack's mods tag, less what makes no sense in a dungeon.
Relics are real items from the pack's mods (docs/delve/OVERHAUL.md section 5). Run from GroidWorld/ after the pack's mods change:

    python tools/gen_delve_curios.py "<pack instance>/mods"

tier: 0 common .. 4 mythic, what floor and source it can come from. tags: what boons' synergies count.
"""
import glob
import json
import os
import re
import sys
import zipfile

OUT = "src/main/resources/data/groidcinematics/memory/delve/curios.json"

# whole mods that are not dungeon relics: backpacks, a pipe, keys
SKIP_MODS = {"travelersbackpack", "corn_delight", "supplementaries", "suppsquared", "apotheosis"}
# flight and escape (rooms are barred), water, mining, fishing, mounts, decoration, and what needs a mod the pack lacks (Blood Magic, mana)
SKIP = re.compile(r"(trophy|candle|cicada|firefly|moonworm|charm_of_keeping|^flight$|elytra|enders_hand|chorus|emergency_parachute|flippers|snorkel|charm_of_sinking|aqua_|amphibian|drowned_belt|jellyfish|anglers|"
                  r"digging_claws|pickaxe_heater|lucky_scarf|cowboy|villager_hat|villager_mask|kitty|golden_hook|snowshoes|ice_skates|ice_breaker|magma_walker|roller_skates|night_vision|scarf_of_invis|invisibility_cloak|"
                  r"novelty|plastic_drinking|onion_ring|fisherman|scholar|oxygen_rock|neptune|blood_shield|bloodgrimoire|mana_flux|crimson_shield|ichor|dead_light|last_day|whoopee|poop|old_sock|baby|"
                  r"slumbering|whispering|made_in_heaven|king_crimson|tyrant_mask|moodworm|depleted_spool|weavers_spool|slider_eye|key$)")

TIERS = [  # the first that matches; else the mod's default
    (r"(leather|copper|simple|old_ring|tattered|running_shoes|bunny|steadfast|iron_ring|iron_gloves|iron_pendant|chainmail|quiver$|belt_of_beginner|sticky_gloves|sturdy_boots|wool_mitten|leather_belt)", 0),
    (r"(golden|zanite|skyjade|panic|thorn_pendant|flame_pendant|shock_pendant|cloud|rusted|scar_tissue|bone_quiver|gilded_quiver|healing_quiver|hunter_belt|holy_locket)", 1),
    (r"(diamond|gravitite|arkenium|stratus|power_glove|feral|fire_gauntlet|cross_necklace|helium|crown_of_nails|loaded_dice|kinetic|fiery_quiver|toxic_quiver|silent_quiver|armored_quiver|diamond_quiver|assassin|arsonist|healer|rage_glove|bastion_ring|reflection)", 2),
    (r"(netherite|obsidian|valkyr|phoenix|ancient_|health_|hermes|crystal_heart|vampiric|malicious|heartfelt|unbreakable|berserker_soul|vitality|ring_of_grudged|chitin|charm_of_life_1|armlet|heart_of_monster|war_helmet|demonic|prism|rime_giant)", 3),
    (r"(cruel_fate|invincibility|flaming_gemstone|belt_of_monstrosity|charm_of_life_2|charm_of_life_3|wonder_of_u|crown_of_the_legend|thermoseismic|twin_fangs|whims_of_fate|apostle|immune_bar|not_yet_dead|last_pack|damons)", 4),
]
DEFAULT = {"artifacts": 1, "oddaccessories": 1, "aether": 1, "deep_aether": 2, "ancient_aether": 2, "lost_aether_content": 3, "morerelics": 2, "relics": 1, "marrelics": 3, "cataclysm": 3, "twilightforest": 3, "skilltree": 1, "arkane_domains": 2}
TAGS = [
    (r"(fire|flame|fiery|blaz|ember|magma|phoenix|arson|inferno|thermo|flaming)", "fire"),
    (r"(ice|frost|rime|snow|cold|wool_mitten)", "ice"),
    (r"(shock|storm|lightning|thunder|static|bionic|converging)", "storm"),
    (r"(blood|bleed|nail|fang|flay|sentient_rust|rot|toxic|venom|spore|decay|tick|guts)", "bleed"),
    (r"(vampir|heal|heart|vitality|regeneration|life|cream|balm|ankh|pelmen|rotgut|sustain|lotus)", "sustain"),
    (r"(shield|armor|armour|knight|bastion|cross|chain|plate|cape|cloak|skull|sturdy|locket|repulsion|sentry|protection|immune|bubble)", "guard"),
    (r"(running|hermes|swift|agility|feather|boots|skates|bunny|cloud|feral|strider|eject|panic|traveler)", "fast"),
    (r"(power|mass|kinetic|gauntlet|gravit|strength|monstrosity|berserk|rage|war_helmet|grudged|piston|anchor|heavy)", "heavy"),
    (r"(quiver|bow|eye|arrow|hunter|assassin|silent)", "ranged"),
    (r"(dice|whims|fate|luck|malic|cruel|assassin|twin|stone|crown)", "crit"),
    (r"(gold|dollar|emerald|attractor|sifting|chance)", "loot"),
]


def tier(mod, name):
    for rx, t in TIERS:
        if re.search(rx, name):
            return t
    return DEFAULT.get(mod, 1)


def tags(name):
    out = [t for rx, t in TAGS if re.search(rx, name)]
    return out[:2] if out else ["guard"]


def scan(mods):
    items = set()
    defs = {}
    refs = set()
    for j in glob.glob(os.path.join(mods, "*.jar")):
        try:
            z = zipfile.ZipFile(j)
        except zipfile.BadZipFile:
            continue
        for n in z.namelist():
            cur = re.match(r"data/curios/tags/items/[a-z_0-9/]+\.json$", n)
            other = re.match(r"data/([a-z_0-9]+)/tags/items/(.+)\.json$", n)
            if not cur and not other:
                continue
            try:
                d = json.loads(z.read(n))
            except ValueError:
                continue
            vals = [v.get("id", "") if isinstance(v, dict) else v for v in d.get("values", [])]
            if cur:
                for v in vals:
                    (refs.add(v[1:]) if v.startswith("#") else items.add(v))
            else:
                defs.setdefault(other.group(1) + ":" + other.group(2), set()).update(vals)
    for r in refs:
        items.update(v for v in defs.get(r, ()) if not v.startswith("#"))
    return items


def main():
    pool = []
    for i in sorted(scan(sys.argv[1])):
        mod, _, name = i.partition(":")
        if mod in SKIP_MODS or mod == "minecraft" or SKIP.search(name) or (mod == "cataclysm" and re.search(r"_(head|skull)$", name)):    # Cataclysm's heads are cosmetic: they give a delve nothing
            continue
        pool.append(dict(id=i, tier=tier(mod, name), tags=tags(name)))
    json.dump(dict(_comment="A delve's relics: real items from the pack's mods, worn in their Curios slots, doing what those mods make them do. Generated by tools/gen_delve_curios.py: do not edit by hand. tier 0 common .. 4 mythic; tags count for boons' synergies. Items not installed are skipped.", curios=pool), open(OUT, "w", encoding="utf8"), indent=1)
    by = {}
    for p in pool:
        by[p["tier"]] = by.get(p["tier"], 0) + 1
    print(len(pool), "relics, by tier", sorted(by.items()))


main()
