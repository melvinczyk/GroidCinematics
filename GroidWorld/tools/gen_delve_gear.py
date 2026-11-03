"""The delve's gear pool, read from the pack's own weapon and armour dumps (kubejs/exported/weapons.json, armor.json).

    python tools/gen_delve_gear.py <pack>/kubejs/exported

Writes src/main/resources/data/groidcinematics/memory/delve/gear.json: {"weapons": [{id, tier, kind}], "armor": [{id, tier, slot}]}. Tier 1 to 4 comes from the
item's own numbers (melee attack damage; armour: the set's total defence), so a modded weapon lands where its stats say. The game skips an id whose mod is
not loaded. Food tools, fishing gear, joke weapons (damage over 20) and mining tools are left out. Run from GroidWorld/; the generated file is not hand-edited.
"""
import collections, json, os, sys

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "data", "groidcinematics", "memory", "delve", "gear.json")
SKIP_MODS = {"delightful", "farmersdelight", "nethersdelight", "twilightdelight", "cuisinedelight", "aquaculture", "more_critters", "supplementaries", "torchbowmod"}
SKIP_IDS = {"skarrier_mobs:ban_sword", "enemyexpansion:deathstick"}
MELEE = {"sword", "axe"}
RANGED = {"bow", "crossbow", "trident", "ranged"}


def tier_weapon(w):
    d = w["attack_damage"] or 0
    return 1 if d <= 6 else 2 if d <= 8 else 3 if d <= 11 else 4


def main(base):
    weapons, armor = [], []
    for w in json.load(open(os.path.join(base, "weapons.json"), encoding="utf-8")):
        if w["mod"] in SKIP_MODS or w["id"] in SKIP_IDS or w.get("is_tool"):
            continue
        c, d = w["category"], w["attack_damage"] or 0
        if c in MELEE or (c == "other" and d >= 5):
            if 3 <= d <= 20:
                weapons.append({"id": w["id"], "tier": tier_weapon(w), "kind": "melee"})
        elif c in RANGED:
            weapons.append({"id": w["id"], "tier": 2 if "simplybows" in w["id"] or "twilightforest" in w["id"] else 3 if w["id"] not in ("minecraft:bow", "minecraft:crossbow", "minecraft:trident") else 1, "kind": "ranged"})
    sets = collections.defaultdict(list)
    for a in json.load(open(os.path.join(base, "armor.json"), encoding="utf-8")):
        if a["mod"] in SKIP_MODS or a.get("slot") not in ("head", "chest", "legs", "feet"):
            continue
        sets[(a["mod"], a.get("material"))].append(a)
    for (_, _), pieces in sets.items():
        if len(pieces) < 3:
            continue
        total = sum(p["defense"] for p in pieces) * 4 / len(pieces)
        t = 1 if total <= 12 else 2 if total <= 16 else 3 if total <= 20 else 4
        for p in pieces:
            armor.append({"id": p["id"], "tier": t, "slot": p["slot"]})
    json.dump({"weapons": weapons, "armor": armor}, open(OUT, "w", encoding="utf-8"), separators=(",", ":"))
    by = collections.Counter(w["tier"] for w in weapons)
    print(len(weapons), "weapons", dict(sorted(by.items())), len(armor), "armour pieces", dict(sorted(collections.Counter(a["tier"] for a in armor).items())))


if __name__ == "__main__":
    if len(sys.argv) != 2:
        raise SystemExit(__doc__)
    main(sys.argv[1])
