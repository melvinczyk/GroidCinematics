"""Wires the theme expansion's rooms (tools/make_<set>_expanse.py) into memory/delve/themes.json, and each set's second boss arena
(boss_arena_b) in as a variant of its boss room (the same box and doorway, so Floor.variants takes it). Idempotent.

    python tools/wire_expansion.py      (from GroidWorld/, after the makers have written their rooms)
"""
import json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import wire_rooms as W

ROOMS = {
    ("frozen", "frozen/delve"): [
        "glacier_heart:5:1:elite,combat", "ice_rampart:6:1:elite,combat", "crevasse_bridges:6:1:elite,combat", "frozen_temple:6:1:combat,treasure",
        "frozen_falls:6:1:combat,ambush", "buried_hamlet:5:1:combat,elite", "frost_colonnade:6:1:combat,ambush", "glacial_gorge:5:1:combat",
        "ice_vaults:6:1:combat,ambush", "long_ice_hall:6:1:combat", 
        "hunters_lodge:5:1:rest,treasure", "oubliette:4:1:treasure,curse,boon"],
    ("stone_labyrinth", "stone_labyrinth/delve"): [
        "great_maze:6:1:elite,combat", "colossus_hall:5:1:elite,combat", "cistern:6:1:combat,ambush", "barbican:6:1:combat,elite",
        "grand_stair:6:1:combat", "four_ways:6:1:combat,ambush", "overgrown_court:5:1:combat", 
        "deep_well:5:1:combat", "long_gallery:6:1:combat,ambush",
        "drowned_cloister:5:1:combat", "sealed_archive:4:1:treasure,boon", "warders_post:5:1:rest,curse"],
    ("tomb", "tomb/delve"): [
        "street_of_tombs:5:1:elite,combat", "kings_crypt:5:1:elite,combat", "mortuary_temple:5:1:combat,elite", "treasure_vault:5:1:treasure,combat",
        "deep_shaft:6:1:combat,ambush", "catacombs:6:1:combat,ambush", "sunken_courts:5:1:combat", "buried_halls:5:1:combat,elite",
        "sand_ziggurat:5:1:combat", "desert_well:5:1:combat", "pillared_gallery:6:1:combat",
        "narrow_stair:6:1:combat", "priests_quarters:5:1:rest,boon", "serdab:4:1:treasure,curse"],
    ("magnetic", "magnetic/delve"): [
        "field_hollow:5:1:elite,combat", "lodestone_geode:5:1:elite,combat", "iron_arches:6:1:combat,elite", "coil_works:6:1:combat,elite",
        "ore_lift:6:1:combat,ambush", "gear_crossing:6:1:combat", "winding_crossing:6:1:combat,ambush", "nest_heart:5:1:combat,elite",
        "spindle_tower:5:1:combat", "engine_bridge:6:1:combat", "foundry_crossing:5:1:combat", "compass_chamber:5:1:rest,boon",
        "ore_pocket:4:1:treasure,curse"],
    ("toxic", "toxic/delve"): [
        "research_atrium:6:1:elite,combat", "containment_vault:6:1:elite,combat", "toxic_reservoir:6:1:elite,combat", "processing_plant:6:1:combat,elite",
        "contaminated_dig:6:1:combat,ambush", "quarantine_ward:6:1:combat,ambush", "deep_bunker:6:1:combat,treasure", "observation_post:5:1:combat,treasure",
        "sample_store:4:1:treasure,curse", "split_ward:6:1:combat,ambush", "infirmary:6:1:combat", "cell_wing:6:1:combat,ambush",
        "shaft_junction:5:1:combat", "shaft_bend:5:1:combat"],
}


def main():
    for (theme, folder), specs in ROOMS.items():
        W.main(theme, folder, specs)
    with open(W.THEMES) as f: d = json.load(f)
    for t in d["themes"]:
        folder = {"frozen": "frozen", "stone_labyrinth": "stone_labyrinth", "tomb": "tomb", "magnetic": "magnetic", "toxic": "toxic"}.get(t["id"])
        if not folder: continue
        arena_b = f"groidcinematics:{folder}/delve/boss_arena_b"
        if not os.path.exists(os.path.join(W.RES, "structures", folder, "delve", "boss_arena_b.nbt")): continue
        boss = next(r for r in t["rooms"] if r["id"] == t["boss_room"])
        vs = boss.setdefault("variants", [])
        if arena_b not in vs: vs.append(arena_b)
    with open(W.THEMES, "w") as f: f.write(json.dumps(d, indent=2) + "\n")
    print("wired")


if __name__ == "__main__":
    main()
