"""
Scores every delve class form from real item stats and flags the outliers (docs/delve/UPGRADES.md, "Kit audit").

    1. in a dev client:   /groid memory delve kitstats          (writes run/kit_stats.json: every kit, evolution and path item with its attributes)
    2. from GroidWorld/:  python tools/audit_kits.py ["<pack instance>/kubejs/exported/armor.json"]

Armor comes from the pack's own live dump when given (it includes the KubeJS armor rebalance), else from the dev client. Weapon damage and speed are the
mod's own (the pack rebalances only a handful of weapons, listed in kubejs/startup_scripts/weapon_rebalance.js and read here when the instance path is given).
The dev client has only some of the pack's mods, so many weapons show "?". For every weapon, run `/dumpweapons` once in the pack and pass the weapons.json it writes
(the pack's KubeJS rebalance and every mod are then in the numbers). Output: a table per form (armor, toughness, signature dps, forms' dps, accessory tier, passive power) and the forms outside the band, which classes.json's
kits are tuned against. Power is a rough, comparable number, not a promise: it exists to catch a kit that is twice or half its peers.
"""
import json
import os
import re
import statistics
import sys

HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(HERE, "src/main/resources/data/groidcinematics/memory/delve")
STATS = os.path.join(HERE, "run/kit_stats.json")


def load(p):
    with open(p, encoding="utf-8") as f:
        return json.load(f)


def main():
    stats = {s["id"]: s for s in load(STATS)}
    armor_live = {}
    weapon_live = {}
    if len(sys.argv) > 1:
        inst = os.path.dirname(os.path.dirname(os.path.dirname(sys.argv[1])))        # <instance>/kubejs/exported/armor.json
        for a in load(sys.argv[1]):
            armor_live[a["id"]] = (a["defense"], a["toughness"])
        js = os.path.join(inst, "kubejs/startup_scripts/weapon_rebalance.js")
        if os.path.exists(js):
            for m in re.finditer(r"\['([a-z0-9_]+:[a-z0-9_/]+)',\s*([0-9.]+|null),\s*([0-9.]+|null)\]", open(js, encoding="utf-8").read()):
                weapon_live[m.group(1)] = (None if m.group(2) == "null" else float(m.group(2)), None if m.group(3) == "null" else float(m.group(3)))
    weapons_dump = {}
    if len(sys.argv) > 2:
        for w in load(sys.argv[2]):
            weapons_dump[w["id"]] = w
    tier = {g["id"]: g["tier"] for k in ("weapons", "armor") for g in load(os.path.join(RES, "gear.json"))[k]}
    curio_tier = {c["id"]: c["tier"] for c in load(os.path.join(RES, "curios.json"))["curios"]}
    classes = load(os.path.join(RES, "classes.json"))["classes"]

    def dps(i):
        if i in weapons_dump:
            w = weapons_dump[i]
            return None if w.get("dps") is None else round(w["dps"], 1)
        s = stats.get(i)
        if not s or s.get("missing"): return None
        d, sp = s["damageShown"], s["speedShown"]
        if i in weapon_live:
            d = weapon_live[i][0] or d
            sp = weapon_live[i][1] or sp
        if s.get("bow"): return None
        return round(d * sp, 1)

    rows = []
    for c in classes:
        k = c["kit"]
        arm = tough = 0.0
        for slot in ("head", "chest", "legs", "feet"):
            i = k.get(slot, "")
            if i in armor_live: a, t = armor_live[i]
            elif i in stats and not stats[i].get("missing"):
                at = stats[i]["attributes"]
                a, t = at.get("minecraft:generic.armor|ADDITION", 0), at.get("minecraft:generic.armor_toughness|ADDITION", 0)
            else: a = t = 0
            arm += a
            tough += t
        sig = k["items"][0]
        bow = bool(stats.get(sig, {}).get("bow"))
        evo = [dps(e) for e in c["evolve"]]
        cur = [curio_tier.get(x, 0) for x in k.get("curios", [])]
        rows.append(dict(id=c["id"], parent=c.get("parent", ""), armor=arm, tough=tough, sig=sig, sigdps=dps(sig), bow=bow, tier=tier.get(sig, 0),
                         evo=evo, curio=cur, shield=bool(k.get("offhand")), missing=[i for i in [sig] + list(k.values() if False else []) if stats.get(i, {}).get("missing")]))
    print(f"{'form':14}{'armor':>6}{'tough':>6}  {'signature':44}{'dps':>6}{'tier':>5}  evolutions / accessory tier")
    for r in rows:
        print(f"{r['id']:14}{r['armor']:6.0f}{r['tough']:6.1f}  {r['sig']:44}{(r['sigdps'] if r['sigdps'] is not None else ('bow' if r['bow'] else '?')):>6}{r['tier']:5}  {r['evo']} {r['curio']}{' shield' if r['shield'] else ''}")
    am = statistics.median(r["armor"] for r in rows)
    dm = statistics.median(r["sigdps"] for r in rows if r["sigdps"])
    print(f"\nmedian armor {am:.0f}, median signature dps {dm:.1f}")
    for r in rows:
        flags = []
        if r["armor"] < am * 0.6: flags.append("armor low")
        if r["armor"] > am * 1.4: flags.append("armor high")
        if r["sigdps"] and r["sigdps"] < dm * 0.55: flags.append("weapon weak")
        if r["sigdps"] and r["sigdps"] > dm * 1.6: flags.append("weapon strong")
        if r["sigdps"] is None and not r["bow"]: flags.append("weapon stats unknown (not in the dev client; pass weapons.json)")
        if flags: print("  FLAG", r["id"], ", ".join(flags))


if __name__ == "__main__":
    main()
