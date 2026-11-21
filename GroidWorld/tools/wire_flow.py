"""Wires the ported rooms and arenas into themes.json and gives every room its kinds from what it was measured to hold (docs/delve/FLOW.md).

    python tools/room_meta.py && python tools/wire_flow.py && python tools/room_meta.py        (from GroidWorld/; safe to re-run)

A room's kinds no longer come from its name or box. **Miniboss**: at least 17 of clear floor under at least 7 of air, and a way through. **Optional boss**: at least 24 under 8.
**Fights**: at least 5 of clear floor and 140 cells to stand on; a room smaller than that stays quiet, whatever its builder meant. **Hall**, a landmark of the walk: 700 cells
to stand on, or 40 across, or a tall room with some open floor. Everything else may be left empty. The numbers are `Arena`'s, RoomMetaTest checks they agree.
"""
import json, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
THEMES = "src/main/resources/data/groidcinematics/memory/delve/themes.json"
META = "src/main/resources/data/groidcinematics/memory/delve/room_meta.json"
MANIFEST = os.path.join(HERE, "port_flow_rooms.json")
FIGHTS = ("combat", "elite", "ambush")
QUIET = ("treasure", "rest", "boon", "curse")
CONNECTOR = ("straight", "cornerleft", "cornerright", "split", "cross", "tunnel", "shaft", "ramp", "gallery", "deadend")

FLOW = {
    "frozen": dict(link_min=1, link_max=2, branch_share=0.35, branch_link=1, loops=1, hall_every=2),
    "stone_labyrinth": dict(link_min=1, link_max=2, branch_share=0.5, branch_link=2, loops=3, hall_every=3),
    "tomb": dict(link_min=1, link_max=2, branch_share=0.45, branch_link=2, loops=1, hall_every=3),
    "magnetic": dict(link_min=1, link_max=2, branch_share=0.35, branch_link=1, loops=1, hall_every=2),
    "toxic": dict(link_min=1, link_max=2, branch_share=0.4, branch_link=1, loops=1, hall_every=3),
    "sanctum": dict(link_min=1, link_max=2, branch_share=0.4, branch_link=2, loops=2, hall_every=2),
    "copper": dict(link_min=1, link_max=2, branch_share=0.4, branch_link=1, loops=1, hall_every=3),
    "archaion": dict(link_min=1, link_max=2, branch_share=0.4, branch_link=1, loops=1, hall_every=2),
    "asterion": dict(link_min=1, link_max=2, branch_share=0.5, branch_link=2, loops=2, hall_every=3),
    "dwemer": dict(link_min=1, link_max=2, branch_share=0.4, branch_link=1, loops=1, hall_every=2),
    "draugr": dict(link_min=1, link_max=2, branch_share=0.45, branch_link=2, loops=1, hall_every=3),
}
X = "alexscaves:"
N = "netherexp:"
CORRIDOR = {
    "frozen": dict(wall="stone_bricks", floor="cataclysm:stone_tiles", post="cataclysm:frosted_stone_bricks", light="soul_lantern", stairs="stone_brick_stairs"),
    "stone_labyrinth": dict(wall="stone_bricks", floor="cobblestone", post="chiseled_stone_bricks", light="lantern", stairs="stone_brick_stairs"),
    "tomb": dict(wall="cut_sandstone", floor="smooth_sandstone", post="chiseled_sandstone", light="soul_lantern", stairs="smooth_sandstone_stairs"),
    "magnetic": dict(wall=X + "galena", floor=X + "galena_bricks", post=X + "scrap_metal_plate", light="lantern", stairs=X + "galena_stairs"),
    "toxic": dict(wall="stone_bricks", floor=X + "cinder_block", post=X + "rusty_scrap_metal", light="lantern", stairs="stone_brick_stairs"),
    "sanctum": dict(wall=N + "soul_slate_bricks", floor=N + "soul_slate_tiles", post=N + "soul_slate_brick_pillar", light="soul_lantern", stairs=N + "soul_slate_tile_stairs"),
    "copper": dict(wall="deepslate_bricks", floor="polished_deepslate", post="waxed_cut_copper", light="lantern", stairs="polished_deepslate_stairs"),
    "archaion": dict(wall="deepslate_bricks", floor="polished_deepslate", post="chiseled_deepslate", light="soul_lantern", stairs="polished_deepslate_stairs"),
    "dwemer": dict(wall="stone_bricks", floor="smooth_stone", post="groidcinematics:mb_dwemer_metal_block", light="lantern", stairs="stone_brick_stairs"),
    "draugr": dict(wall="stone_bricks", floor="cobblestone", post="chiseled_stone_bricks", light="soul_lantern", stairs="stone_brick_stairs"),
    "asterion": dict(wall="groidcinematics:asterion_ancient_bricks", floor="groidcinematics:asterion_ancient_stone", post="groidcinematics:asterion_polished_mazesteel", light="lantern", stairs="groidcinematics:asterion_ancient_stone_stairs"),
}


def judge(r, m, connector=False):
    """The kinds a room's measures allow, keeping what its builder meant where the room can hold it."""
    kinds = [k for k in r.get("kinds", []) if k not in ("miniboss", "nemesis", "hall", "explore")]
    if kinds == ["passage"]: return kinds
    if connector and m["clear"] < 7: return ["passage"]
    if not kinds: kinds = ["combat", "elite", "ambush"] if m["clear"] >= 5 else []
    if m["clear"] < 5 or m["floor"] < 140: kinds = [k for k in kinds if k not in FIGHTS]
    if m["clear"] >= 17 and m["head"] >= 7 and m["doors"] >= 2: kinds.append("miniboss")
    if m["clear"] >= 24 and m["head"] >= 8: kinds.append("nemesis")
    if m["doors"] >= 2 and (m["floor"] >= 700 or max(m["w"], m["d"]) >= 40 or (m["h"] >= 18 and m["clear"] >= 8)): kinds.append("hall")
    kinds.append("explore")
    return kinds


def main():
    data = json.load(open(THEMES, encoding="utf-8"))
    meta = json.load(open(META, encoding="utf-8"))
    man = json.load(open(MANIFEST, encoding="utf-8")) if os.path.exists(MANIFEST) else {}
    audit = json.load(open(os.path.join(HERE, "room_audit.json"), encoding="utf-8"))               # the room audit of 2026-11-04: what it found broken or too tight to fight in
    for t in data["themes"]:
        s = t["id"]
        have = {x["id"] for x in man.get(s, [])}                                                     # rooms ported once that no longer pass come off the list
        t["rooms"] = [r for r in t["rooms"] if not r["id"].startswith(("wrd_", "epic_")) or r["id"] in have]
        folder = s if s != "archaion" else "archaion"
        rooms = {r["id"]: r for r in t["rooms"]}
        for p in man.get(s, []):
            r = rooms.get(p["id"])
            if r is None:
                r = dict(id=p["id"], template=p["template"], weight=8, max=1)
                t["rooms"].append(r)
                rooms[p["id"]] = r
            r["ported"] = p["piece"]
        for name, kinds, w, mx in (("flow_court", ["miniboss", "nemesis"], 14, 2), ("flow_court_b", ["miniboss"], 10, 1), ("flow_court_c", ["miniboss"], 10, 1), ("flow_guardian", [], 0, 0), ("flow_boss", [], 0, 0), ("flow_entrance", [], 0, 0)):
            tp = f"groidcinematics:{folder}/delve/{name}"
            if os.path.exists(f"src/main/resources/data/groidcinematics/structures/{folder}/delve/{name}.nbt") and name not in rooms:
                r = dict(id=name, template=tp, weight=w, max=mx, kinds=kinds)
                t["rooms"].append(r)
                rooms[name] = r
        if "flow_entrance" in rooms and t["start"] != "flow_entrance":                               # the old entrances stand on as ordinary rooms
            old = t["start"]
            rooms[old].update(weight=max(rooms[old].get("weight", 0), 6), max=1)
            t["start"] = "flow_entrance"
        if "flow_guardian" in rooms:
            old = t["guardian"]
            if old != "flow_guardian":
                rooms[old].setdefault("kinds", [])
                if rooms[old].get("weight", 0) == 0: rooms[old].update(weight=6, max=1)
            t["guardian"] = "flow_guardian"
        if "flow_boss" in rooms and t.get("boss_room") not in (None, "flow_boss"):
            old = t["boss_room"]
            rooms[old].update(weight=0, max=0)                                                     # the old boss rooms stand down: too cluttered to fight a boss in
            t["boss_room"] = "flow_boss"
        special = {t["start"], t["guardian"], t.get("boss_room")}
        for r in t["rooms"]:
            if r["id"] in special or r["template"] not in meta or r["id"].startswith("flow_court"): continue
            m = meta[r["template"]]
            connector = r.get("ported") in CONNECTOR or r.get("ported") and r["ported"].split("_")[0] in CONNECTOR
            r["kinds"] = judge(r, m, bool(connector))
            if r.get("ported"):
                if r["kinds"] == ["passage"]: r.update(weight=12, max=2)
                elif "treasure" not in r["kinds"] and r["ported"] in ("sideroom", "secret", "locked", "treasureroom", "puzzle", "endroom", "chamber_a", "chamber_b"):
                    r["kinds"] = [k for k in r["kinds"] if k != "explore"] + ["treasure", "rest", "boon", "explore"]
            r.pop("ported", None) if False else None
        said = audit.get(s, {})
        for r in t["rooms"]:
            if r["id"] in special: continue
            if r["id"] in said.get("remove", []): r.update(weight=0, max=0)
            if r["id"] in said.get("quiet", []): r["kinds"] = [k for k in r.get("kinds", []) if k not in FIGHTS and k not in ("miniboss", "nemesis")] or ["explore"]
            if r.get("kinds") == ["passage"] and r["id"].startswith(("wrd_", "epic_")) and r["template"] in meta and meta[r["template"]]["clear"] < 3: r["weight"] = 5   # the narrow ones less often
        t["size"] = max(t.get("size", 9), 11)
        t["flow"] = FLOW[s]
        t["corridor"] = CORRIDOR[s]
        for r in t["rooms"]: r.pop("ported", None)
        k = {}
        for r in t["rooms"]:
            if r.get("weight", 0) > 0:
                for x in r.get("kinds", []): k[x] = k.get(x, 0) + 1
        print(f"{s}: {len(t['rooms'])} rooms; {k}")
    with open(THEMES, "w", encoding="utf-8", newline="\n") as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write("\n")


if __name__ == "__main__":
    main()
