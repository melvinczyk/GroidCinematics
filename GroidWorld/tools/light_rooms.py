"""Lights the delve rooms (docs/delve/FLOW.md): the owner found too many too dark to see in.

    python tools/light_rooms.py [--dry] [set ...]        (from GroidWorld/)

Walked floor far from any light gets invisible light three over it, and a visible lantern of the set's own hung from the ceiling on a wider grid, so the light has somewhere to come from. A
room's own lamps are left alone and count. One room in four, chosen by its name so the choice stays put, is lit lower for variety, never dark. Frozen stays at light 11, under what melts its snow. A corridor too low for
light three over the floor gets it at head height. Safe to re-run: what is already lit is only raised to the level its room should have.
"""
import json, os, sys, zlib

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K
import room_edit

THEMES = "src/main/resources/data/groidcinematics/memory/delve/themes.json"
LANTERN = {"frozen": "minecraft:soul_lantern", "tomb": "minecraft:soul_lantern", "sanctum": "minecraft:soul_lantern", "draugr": "minecraft:soul_lantern", "archaion": "minecraft:soul_lantern", "asterion": "groidcinematics:asterion_greek_fire_lantern"}
EMIT = ("lantern", "torch", "lamp", "glowstone", "froglight", "campfire", "sea_lantern", "shroomlight", "candle", "brazier", "lava", "magma", "light", "soul_glass", "uranium", "energized", "fire", "catalyst")


def light(R, set_, name):
    dim = zlib.crc32(name.encode()) % 4 == 0
    level = 11 if dim or set_ == "frozen" else 15
    step, reach = (6, 5) if dim else (4, 4)
    lamps = [q for q, (n, _) in R.b.items() if any(k in n.split(":")[-1] for k in EMIT)]
    raised = 0
    for q, (n, pr) in list(R.b.items()):
        if n == "minecraft:light" and int(pr.get("level", 15)) < level:
            R.b[q] = (n, dict(pr, level=str(level)))
            raised += 1
    def near(p, r): return any(abs(p[0] - q[0]) + abs(p[1] - q[1]) + abs(p[2] - q[2]) <= r for q in lamps)
    seen = R.walk()[1]
    added = 0
    for (x, y, z) in sorted(seen):
        if x % step or z % step: continue
        at = next((c for c in (y + 3, y + 2, y + 1) if R.inside(x, c, z) and R.is_air(x, c, z)), None)
        if at is None or near((x, at, z), reach): continue
        R.set(x, at, z, "light", level=level)
        lamps.append((x, at, z))
        added += 1
    hung = 0
    lantern = LANTERN.get(set_, "minecraft:lantern")
    for (x, y, z) in sorted(seen):
        if x % 10 or z % 10: continue
        c = y + 3
        while c < R.sy - 1 and c <= y + 8 and R.is_air(x, c, z): c += 1
        if c > y + 8 or c >= R.sy - 1 or c - 1 < y + 3 or R.is_air(x, c, z): continue                # needs a ceiling to hang from, clear of heads
        if "light" in R.get(x, c - 1, z): continue
        if not R.is_air(x, c - 1, z): continue
        R.set(x, c - 1, z, lantern, hanging="true")
        hung += 1
    return added + raised, hung


def main():
    args = sys.argv[1:]
    dry = "--dry" in args
    sets = [a for a in args if a != "--dry"]
    data = json.load(open(THEMES, encoding="utf-8"))
    for t in data["themes"]:
        s = t["id"]
        if sets and s not in sets: continue
        added = hung = rooms = 0
        for r in t["rooms"]:
            if os.environ.get("ROOM_ONLY") and not __import__("re").search(os.environ["ROOM_ONLY"], r["id"]): continue
            names = [r["template"].split(":")[1]] + [v.split(":")[1] for v in r.get("variants", [])]
            for name in names:
                if not os.path.exists(os.path.join(K.STRUCTURES, name + ".nbt")): continue
                R = room_edit.load(name)
                if not any(n.endswith("jigsaw") for n, _ in R.b.values()): continue
                a, h = light(R, s, name)
                if not (a or h): continue
                added += a; hung += h; rooms += 1
                if not dry: room_edit.save(R, name)
        print(f"{s}: {rooms} rooms lit, {added} lights, {hung} lanterns")


if __name__ == "__main__":
    main()
