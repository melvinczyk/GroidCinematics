"""The Memory Hub rebuild (docs/delve/MEMORY_HALL.md, "The hub, 0.311"). From GroidWorld/:
    python tools/memory_hall/hub2.py            # reads the PRISTINE hall.nbt and hall.json from origin/master (a rerun never stacks), writes both in place
Every altar is ONE block on the floor and floats something over it (the hall itself is untouched otherwise):
  - the Lords' five thrones stay as built;
  - every other boss: a lodestone, its head floating high over it, placed on the flat floor nearest the Flame, close together, in three courts;
  - every dungeon: a pedestal block round the Flame, its own block floating over it (a chain until its floor 3 boss is beaten); the Portal: one more block.
No altar may narrow a path or a stair: each placement is checked against the walking map (sites.py), and a block that costs any standing cell, or makes any
cell more than 2 steps farther from the Flame, is refused. The portal itself is only an entity."""
import sys, os, json, math, subprocess, tempfile
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from nbtio import Grid
import sites as S

ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
RES = os.path.join(ROOT, "src/main/resources/data/groidcinematics")
HALL_NBT = os.path.join(RES, "structures/memory/hall.nbt")
HALL_JSON = os.path.join(RES, "memory/hall.json")
FLAME = (64, 9, 71)


def pristine(rel):
    return subprocess.run(["git", "show", "origin/master:GroidWorld/src/main/resources/data/groidcinematics/" + rel], cwd=ROOT, capture_output=True, check=True).stdout


# set id: (name, accent block that floats, glow colour)
THEMES = {
    "frozen": ("The Frozen Prison", "blue_ice", 0x7FD0E8), "tomb": ("The Cursed Tomb", "gold_block", 0xF2C46D), "stone_labyrinth": ("The Stone Labyrinth", "mossy_stone_bricks", 0x9AB07A),
    "copper": ("The Copper Works", "copper_block", 0x3FB6A0), "toxic": ("The Toxic Caves", "slime_block", 0x7ED13A), "magnetic": ("The Magnetic Caves", "exposed_copper", 0x5A7BE0),
    "sanctum": ("The Soul Sanctum", "soul_soil", 0x4FD6E8), "dwemer": ("The Dwemer Ruin", "waxed_cut_copper", 0xD9A441), "draugr": ("The Draugr Barrow", "dark_oak_planks", 0x9A8A78),
    "asterion": ("The Labyrinth of Asterion", "red_terracotta", 0xD0553A), "archaion": ("The Ancient Keep", "polished_deepslate", 0x9A5AD0),
}
# the tree read round the Flame, clockwise from the north: each branch together
ORDER = ["sanctum", "tomb", "draugr", "stone_labyrinth", "dwemer", "asterion", "archaion", "magnetic", "copper", "frozen", "toxic"]
RING_R = 8.8
CLEAR_HEAD = 5            # free blocks over a boss's lodestone: its head floats there
MAXDELTA = 2              # no cell may end up more than this many steps farther from the Flame
SPACING = 4               # boss altars at least this far apart (Chebyshev)


def b(name, **p):
    n = name if ":" in name else "minecraft:" + name
    return n + ("[" + ",".join(f"{k}={v}" for k, v in sorted(p.items())) + "]" if p else "")


class World:
    def __init__(self, g):
        self.g = g
        self.solid = set(p for p, v in g.S.items() if not any(k in v.split("[")[0].split(":")[1] for k in S.SOFT))
        self.base = S.walk(self.solid, g.size)              # the walking map before any altar
        self.dist = dict(self.base)
        self.placed = []                                    # (x, z)
        self.cells = set()                                  # the standing cells the altars took

    def flat(self, x, y, z):
        return sum((x + i, y, z + j) in self.base for i in (-1, 0, 1) for j in (-1, 0, 1)) >= 4      # open floor round it (the delta check below guards paths and stairs)

    def air_above(self, x, y, z, n):
        return all((x, y + k, z) not in self.solid and self.g.name((x, y + k, z)) in (None, "air", "cave_air") for k in range(0, n))

    def try_place(self, x, y, z, block):
        """put one block at the standing cell (x,y,z) if no path or stair suffers; True when placed."""
        if (x, y, z) not in self.base or not self.flat(x, y, z): return False
        self.solid.add((x, y, z))
        d = S.walk(self.solid, self.g.size)
        ok = all(c in d and d[c] - v <= MAXDELTA for c, v in self.base.items() if c not in self.cells and c != (x, y, z) and c != (x, y + 1, z) and (c[0], c[1] - 1, c[2]) not in self.cells)
        if not ok:
            self.solid.discard((x, y, z)); return False
        self.g.put(x, y, z, block)
        self.dist = d
        self.placed.append((x, z))
        self.cells.add((x, y, z))
        return True

    def far(self, x, z, n):
        return all(max(abs(x - px), abs(z - pz)) >= n for px, pz in self.placed)


def main():
    tmp = tempfile.mkdtemp()
    pn = os.path.join(tmp, "hall.nbt")
    open(pn, "wb").write(pristine("structures/memory/hall.nbt"))
    hall = json.loads(pristine("memory/hall.json").decode("utf8"))
    g = Grid.load(pn)
    shrines = hall["shrines"]
    thrones = {"groidcinematics:lothric", "groidcinematics:abyss_watcher", "groidcinematics:soul_of_cinder", "groidcinematics:time_eraser", "groidcinematics:nightlord"}
    for s in shrines:                                        # every old altar but the five thrones comes out
        if s["boss"] in thrones: continue
        x, y, z = s["pos"]
        if g.name((x, y, z)) == "lodestone": g.put(x, y, z, "air")
    w = World(g)
    for (x, y, z), v in g.S.items():
        if v.startswith("minecraft:lodestone"): w.placed.append((x, z))     # the thrones

    fx, fy, fz = FLAME
    gates = []
    n = len(ORDER)
    for i, sid in enumerate(ORDER):
        ang = 30 + i * (300 / (n - 1))                      # 30 .. 330 degrees: the north is the Portal's
        placed = False
        ring = []
        for (cx, cy, cz) in w.base:                                   # the bowl floor: 7 to 11.2 blocks from the Flame, never a ledge above it
            r = math.hypot(cx - fx, cz - fz)
            if 7 <= r <= 11.2 and 9 <= cy <= 12:
                da = abs((math.degrees(math.atan2(cx - fx, -(cz - fz))) % 360) - ang)
                ring.append((min(da, 360 - da) + abs(r - RING_R) * 2, cx, cy, cz))
        for sc, x, y, z in sorted(ring):
            if w.far(x, z, 3) and w.try_place(x, y, z, b("chiseled_polished_blackstone")):
                placed = True; break
        assert placed, sid
        th = THEMES[sid]
        f = (1 if fx - x > 0 else -1, 0) if abs(fx - x) > abs(fz - z) else (0, 1 if fz - z > 0 else -1)
        dx, dz = x + 3 * f[0], z + 3 * f[1]                          # the portal opens three blocks toward the Flame, on the floor there
        dys = [c[1] for c in w.base if c[0] == dx and c[2] == dz and abs(c[1] - y) <= 2]
        door = (dx + 0.5, min(dys, key=lambda q: abs(q - y)) if dys else y, dz + 0.5)
        yaw = {(0, 1): 0.0, (0, -1): 180.0, (1, 0): -90.0, (-1, 0): 90.0}[f]
        gates.append({"set": sid, "name": th[0], "pos": [x, y, z], "door": list(door), "yaw": yaw, "color": th[2], "block": th[1]})
        print("gate", sid, (x, y, z))
    done = False
    for dz in range(0, 4):
        for dx in (0, 1, -1, 2, -2):
            x, z = 64 + dx, 62 - dz
            cand = [c for c in w.base if c[0] == x and c[2] == z and 9 <= c[1] <= 12]
            if cand and w.far(x, z, 3) and w.try_place(x, cand[0][1], z, b("end_portal_frame", eye="false", facing="north")):
                y = cand[0][1]
                gates.append({"name": "", "pos": [x, y, z], "door": [x + 0.5, y, z + 3.5], "yaw": 0.0, "color": 0xFF6F00})
                print("portal", (x, y, z)); done = True; break
        if done: break
    assert done

    cells = sorted(((d, x, y, z) for (x, y, z), d in w.base.items()), key=lambda c: c[0])
    chosen = []
    need = 31
    for d, x, y, z in cells:
        if len(chosen) >= need: break
        if (x - fx) ** 2 + (z - fz) ** 2 < 15 ** 2: continue              # the bowl is the dungeons'
        if not w.far(x, z, SPACING) or not w.air_above(x, y, z, CLEAR_HEAD): continue
        if w.try_place(x, y, z, b("lodestone")):
            chosen.append((d, x, y, z))
    print("boss sites", len(chosen))
    assert len(chosen) >= need
    chosen.sort(key=lambda c: math.atan2(c[3] - fz, c[1] - fx) % (2 * math.pi))      # three courts: contiguous arcs round the Flame
    arcs = {"W": chosen[0:11], "S": chosen[11:21], "E": chosen[21:31]}
    GROUPS = {
        "W": ("The Court of Legends", ["lb_herobrine", "lb_null", "lb_entity_303", "lb_notch", "lb_naeus", "lb_blackbone", "cf_injured_ancient_guard", "ei_ice_sentinel", "ei_fire_gargoyle", "last_of_deepslate", "wr_abyssal_warden"]),
        "S": ("The Works and the Deep", ["mb_copper_monstrosity", "mech_monstrosity", "slopstrocity", "exo_stellar_mech", "cf_agonysoul", "cf_deepdarkestspawn", "abyssal_corrupter", "devourer_head", "zaevorath", ""]),
        "E": ("The Bestiary", ["bs_skarrn", "bs_ice_colossus", "bs_deep_mother", "bs_sand_maw", "bs_ember_heart", "bs_trap_crown", "ck_creaking_bossfight", "dodo_dead_horn", "asterion_minotaur", "mb_draugr_overlord"]),
    }
    by = {s["boss"].split(":")[-1]: s for s in shrines}
    for k, (title, bosses) in GROUPS.items():
        order = sorted(bosses, key=lambda i: ({"artifact":0,"heirloom":1,"esoteric":2}.get(by[i].get("orb"), 3), by[i]["name"]))     # the easiest nearest, the sealed Thunder King last
        for boss, (d, x, y, z) in zip(order, sorted(arcs[k], key=lambda c: c[0])):
            s = by[boss]
            s["pos"] = [x, y, z]
            s["head"] = [x + 0.5, y + 3.2, z + 0.5]
            s["court"] = title
            print(k, boss, (x, y, z))
    hall["shrines"] = shrines
    hall["gates"] = gates
    hall["_comment"] = hall.get("_comment", "") + " 0.311: hub2.py: one block per altar (lodestone and a floating head per boss, a pedestal and a floating block per dungeon)."
    g.save(HALL_NBT)
    json.dump(hall, open(HALL_JSON, "w", encoding="utf8"), indent=1, ensure_ascii=False)
    print("wrote", HALL_JSON)


if __name__ == "__main__":
    main()
