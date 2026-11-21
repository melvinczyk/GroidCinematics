"""The Memory Hub's altars, placed by hand and mirrored (docs/delve/MEMORY_HALL.md, "0.314.0: the hub, symmetric"). From GroidWorld/:
    python tools/memory_hall/hub3.py [--plan out.png]
Reads hall.nbt and hall.json as of BASE (0.313.0), lifts every altar block hub2.py put down (all but the five thrones), and places them again:
  - the hall is mirror-symmetric about x = 64 (the Flame's line): every placement below is a west-side cell and its mirror (128 - x), or on the axis;
  - the Portal: its pedestal on the axis at the back of the north alcove (the bonfire's court), the portal opening on the alcove floor between it and the Flame;
  - the dungeons: pedestals round the Portal in the alcove (twelve slots in mirrored pairs along the alcove's back and side walls, clear of the bowl's north stair), all opening the one portal;
  - the bosses, one court per group: the Bestiary on the twin terraces (outer walls), the Works and the Deep down the south avenue's walls and on the
    ledge over it, the Court of Legends on the north gallery, the balconies and the two small landings.
A boss's lodestone must stand against an edge (never mid-floor), never on or beside a stair or slab step, with air for its head; every block is
checked against the walking map (sites.py): it may cost no other standing cell and put no cell more than one step farther from the Flame."""
import sys, os, json, math, subprocess, tempfile
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from nbtio import Grid
import sites as S

ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
RES = os.path.join(ROOT, "src/main/resources/data/groidcinematics")
HALL_NBT = os.path.join(RES, "structures/memory/hall.nbt")
HALL_JSON = os.path.join(RES, "memory/hall.json")
BASE = "de510456f"                     # 0.313.0: hub2.py's placements, lifted below
FLAME = (64, 9, 71)
AXIS = 128                             # mirror: x -> AXIS - x
HEAD = 2.2                             # a head floats this far over its lodestone's foot (was 3.2)
THRONES = {"lothric", "abyss_watcher", "soul_of_cinder", "time_eraser", "nightlord"}

# every boss altar: (x, y, z) on the west side or the axis; a west cell gets its mirror too. Listed nearest the Flame first in each court.
COURTS = {
    "The Bestiary": [(44, 16, 70), (45, 16, 72), (45, 16, 76), (46, 16, 78), (47, 16, 81)],                       # the twin terraces: an arc along each outer wall
    "The Works and the Deep": [(55, 15, 85), (52, 15, 85), (61, 21, 90), (61, 21, 93), (51, 17, 92)],             # the landings south of the terraces, the gallery over the avenue
    "The Court of Legends": [(64, 19, 56), (62, 19, 56), (60, 19, 57), (55, 19, 60), (53, 19, 59), (49, 21, 55)],  # the north gallery over the alcove (axis first), the balconies
}
GROUPS = {
    "The Court of Legends": ["lb_herobrine", "lb_null", "lb_entity_303", "lb_notch", "lb_naeus", "lb_blackbone", "cf_injured_ancient_guard", "ei_ice_sentinel", "ei_fire_gargoyle", "last_of_deepslate", "wr_abyssal_warden"],
    "The Works and the Deep": ["mb_copper_monstrosity", "mech_monstrosity", "slopstrocity", "exo_stellar_mech", "cf_agonysoul", "cf_deepdarkestspawn", "abyssal_corrupter", "devourer_head", "zaevorath", ""],
    "The Bestiary": ["bs_skarrn", "bs_ice_colossus", "bs_deep_mother", "bs_sand_maw", "bs_ember_heart", "bs_trap_crown", "ck_creaking_bossfight", "dodo_dead_horn", "asterion_minotaur", "mb_draugr_overlord"],
}
# the dungeons, in slot order (each branch together, as in hub2.py)
ORDER = ["asterion", "archaion", "magnetic", "copper", "frozen", "toxic", "sanctum", "tomb", "draugr", "stone_labyrinth", "dwemer"]
THEMES = {
    "frozen": ("The Frozen Prison", "blue_ice", 0x7FD0E8), "tomb": ("The Cursed Tomb", "gold_block", 0xF2C46D), "stone_labyrinth": ("The Stone Labyrinth", "mossy_stone_bricks", 0x9AB07A),
    "copper": ("The Copper Works", "copper_block", 0x3FB6A0), "toxic": ("The Toxic Caves", "slime_block", 0x7ED13A), "magnetic": ("The Magnetic Caves", "exposed_copper", 0x5A7BE0),
    "sanctum": ("The Soul Sanctum", "soul_soil", 0x4FD6E8), "dwemer": ("The Dwemer Ruin", "waxed_cut_copper", 0xD9A441), "draugr": ("The Draugr Barrow", "dark_oak_planks", 0x9A8A78),
    "asterion": ("The Labyrinth of Asterion", "red_terracotta", 0xD0553A), "archaion": ("The Ancient Keep", "polished_deepslate", 0x9A5AD0),
}
DUNGEON_SLOTS = [(62, 12, 57), (61, 12, 58), (58, 12, 60), (58, 12, 61), (58, 12, 62), (59, 12, 62)]   # west of the axis; each gets its mirror
PORTAL = (64, 12, 56)                  # the pedestal: the middle of the alcove's back step (the stair there goes into the wall), on the axis
PORTAL_DOOR = (64.5, 12, 59.5)         # the portal's feet: the alcove floor, facing the Flame


def git(rel):
    return subprocess.run(["git", "show", f"{BASE}:GroidWorld/src/main/resources/data/groidcinematics/" + rel], cwd=ROOT, capture_output=True, check=True).stdout


def mirror(p):
    return (AXIS - p[0], p[1], p[2])


class World:
    def __init__(self, g):
        self.g = g
        self.solid = set(p for p, v in g.S.items() if not any(k in v.split("[")[0].split(":")[1] for k in S.SOFT))
        self.base = S.walk(self.solid, g.size)
        self.taken = set()

    def name(self, p):
        return self.g.name(p) or "air"

    def step(self, p):
        n = self.name((p[0], p[1] - 1, p[2]))
        return "stairs" in n or "slab" in n

    def why_not(self, p, edge=True, clear=3):
        x, y, z = p
        if p not in self.base: return "not a standing cell"
        if self.step(p): return "stands on a step"
        if any(self.name((x, y + k, z)) not in ("air", "cave_air") for k in range(clear)): return "no headroom"
        if edge and all((x + dx, y, z + dz) in self.base for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))): return "mid-floor"
        for dx, dz in (((1, 0), (-1, 0), (0, 1), (0, -1)) if edge else ()):           # never right beside a step: a stair or slab is someone's way up
            for dy in (-1, 0, 1):
                q = (x + dx, y + dy, z + dz)
                if q in self.base and self.step(q): return "beside a stairway"
        return None

    def place(self, cells, block, edge=True, clear=3):
        for p in cells:
            r = self.why_not(p, edge, clear)
            if r: raise SystemExit(f"{p}: {r}")
        trial = self.solid | set(cells)
        d = S.walk(trial, self.g.size)
        skip = set(self.taken) | set(cells) | {(x, y + 1, z) for x, y, z in self.taken | set(cells)}
        for c, v in self.base.items():
            if c in skip: continue
            if c not in d: raise SystemExit(f"{cells}: cuts off {c}")
            if d[c] - v > 1: raise SystemExit(f"{cells}: puts {c} {d[c] - v} steps farther")
        self.solid = trial
        self.taken |= set(cells)
        for x, y, z in cells: self.g.put(x, y, z, block)


def _snap(self, p, reach=3, gap=2):
    """the pick if it passes, else the nearest cell within `reach` (same height +-1) that does, with its mirror; printed so the list can be fixed."""
    near = sorted(((abs(dx) + abs(dz) + abs(dy), (p[0] + dx, p[1] + dy, p[2] + dz)) for dx in range(-reach, reach + 1) for dz in range(-reach, reach + 1) for dy in (0, -1, 1)))
    for _, q in near:
        if p[0] == AXIS // 2 and q[0] != p[0]: continue
        if p[0] < AXIS // 2 and q[0] >= AXIS // 2: continue
        cs = pair(q)
        if any(self.why_not(c) for c in cs): continue
        if any(max(abs(c[0] - t[0]), abs(c[2] - t[2])) < gap and abs(c[1] - t[1]) < 3 for c in cs for t in self.taken): continue
        try:
            self.place(cs, "minecraft:lodestone")
        except SystemExit:
            continue
        if q != p: print("  snapped", p, "->", q)
        return cs
    raise SystemExit(f"no cell near {p}")


World.snap = _snap


def pair(p):
    return [p] if p[0] == AXIS // 2 else [p, mirror(p)]


def main():
    tmp = tempfile.mkdtemp()
    pn = os.path.join(tmp, "hall.nbt")
    open(pn, "wb").write(git("structures/memory/hall.nbt"))
    hall = json.loads(git("memory/hall.json").decode("utf8"))
    g = Grid.load(pn)
    shrines = hall["shrines"]
    for s in shrines:                                                 # lift hub2.py's altars (the thrones stay)
        if s["boss"].split(":")[-1] in THRONES: continue
        if g.name(tuple(s["pos"])) == "lodestone": g.put(*s["pos"], "air")
    for gt in hall["gates"]: g.put(*gt["pos"], "air")
    w = World(g)

    gates = []
    g.put(*PORTAL, "minecraft:end_portal_frame[eye=false,facing=south]")      # set into the step, on the floor block under it
    w.taken.add(PORTAL)
    # the dungeons: one group round the Portal in the north alcove, every pedestal against an edge of the alcove floor, none by a stair. Slots fill
    # in mirrored pairs nearest the Portal first; the spare ones are for the dungeons still to come (an odd count leaves one pair half filled).
    slots = [c for p in DUNGEON_SLOTS for c in pair(p)]
    used = slots[:len(ORDER)]
    w.place(used, "minecraft:chiseled_polished_blackstone", edge=False, clear=2)
    for sid, (x, y, z) in zip(ORDER, used):
        th = THEMES[sid]
        gates.append({"set": sid, "name": th[0], "pos": [x, y, z], "door": list(PORTAL_DOOR), "yaw": 0.0, "color": th[2], "block": th[1]})   # every dungeon opens the one portal
    gates.append({"name": "", "pos": list(PORTAL), "door": list(PORTAL_DOOR), "yaw": 0.0, "color": 0xFF6F00})

    by = {s["boss"].split(":")[-1]: s for s in shrines}
    for court, picks in COURTS.items():
        cells = []
        for p in picks:
            cs = w.snap(p)
            cells += cs
        bosses = GROUPS[court]
        assert len(cells) == len(bosses), (court, len(cells), len(bosses))
        order = sorted(bosses, key=lambda i: ({"artifact":0,"heirloom":1,"esoteric":2}.get(by[i].get("orb"), 3), by[i]["name"]))     # the easiest nearest the Flame, the sealed Thunder King last
        cells.sort(key=lambda c: w.base[c])
        for boss, (x, y, z) in zip(order, cells):
            s = by[boss]
            s["pos"] = [x, y, z]
            s["head"] = [x + 0.5, y + HEAD, z + 0.5]
            s["court"] = court
            print(court[:12], boss or "thunder_king", (x, y, z))
    hall["shrines"] = shrines
    hall["gates"] = gates
    hall["_comment"] = hall.get("_comment", "") + " 0.315: hub3.py: altars mirrored about x=64, dungeons and the Portal together in the north alcove."
    if "--plan" in sys.argv:
        plan(w, gates, shrines, sys.argv[sys.argv.index("--plan") + 1]); return
    g.save(HALL_NBT)
    json.dump(hall, open(HALL_JSON, "w", encoding="utf8"), indent=1, ensure_ascii=False)
    print("wrote", HALL_JSON)


def plan(w, gates, shrines, out):
    from PIL import Image, ImageDraw
    import colorsys
    x0, x1, z0, z1, C = 40, 88, 38, 100, 18
    im = Image.new("RGB", ((x1 - x0 + 1) * C + 30, (z1 - z0 + 1) * C + 30), (15, 15, 25)); d = ImageDraw.Draw(im)
    lv = {}
    for (x, y, z) in w.base: lv.setdefault((x, z), []).append(y)
    for (x, z), ys in lv.items():
        if not (x0 <= x <= x1 and z0 <= z <= z1): continue
        y = min(ys) if min(ys) > 6 else max(ys)
        r, gg, b = colorsys.hsv_to_rgb(((y - 6) * 0.083) % 1, 0.45, 0.75)
        px, pz = (x - x0) * C + 30, (z - z0) * C + 30
        d.rectangle([px, pz, px + C - 1, pz + C - 1], fill=(int(r * 255), int(gg * 255), int(b * 255)), outline=(255, 255, 255) if w.step((x, y, z)) else (0, 0, 0))
        d.text((px + 3, pz + 3), str(y), fill=(0, 0, 0))
    def dot(x, z, col, lab=""):
        px, pz = (x - x0) * C + 30, (z - z0) * C + 30
        d.ellipse([px + 2, pz + 2, px + C - 2, pz + C - 2], fill=col); d.text((px - 2, pz + C - 4), lab, fill=(255, 255, 255))
    for gt in gates:
        dot(gt["pos"][0], gt["pos"][2], (255, 140, 0), (gt.get("set") or "PORTAL")[:4])
        dot(int(gt["door"][0]), int(gt["door"][2]), (90, 60, 255))
    for s in shrines:
        if s.get("court"): dot(s["pos"][0], s["pos"][2], (255, 0, 255), s["boss"].split(":")[-1][:5])
    for x in range(x0, x1 + 1, 2): d.text(((x - x0) * C + 32, 4), str(x), fill=(255, 255, 0))
    for z in range(z0, z1 + 1, 2): d.text((2, (z - z0) * C + 32), str(z), fill=(255, 255, 0))
    im.save(out); print("plan", out)


if __name__ == "__main__":
    main()
