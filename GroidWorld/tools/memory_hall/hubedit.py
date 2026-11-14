"""The Memory Hall (docs/delve/MEMORY_HALL.md) from the owner's shrine schematic. From GroidWorld/:
    python tools/memory_hall/schem2nbt.py <shrine.schem> ~/minecraft-structures/memory_hub_raw.nbt
    python tools/memory_hall/hubedit.py        # -> ~/minecraft-structures/memory_hall.nbt + memory_hall.json
then copy memory_hall.nbt to data/groidcinematics/structures/memory/hall.nbt and the positions into data/groidcinematics/memory/hall.json (keep its summons).
Edits: the voxeliser's hollow under the hall and the thrones' aisle filled to one floor; the Memory Flame; one shrine per memory boss on a pad a player can
walk to and back from (checked), spread over its tier's zone."""
import sys, gzip, random, collections
sys.argv = [sys.argv[0]]
sys.path.insert(0, __import__("os").path.dirname(__import__("os").path.abspath(__file__)))
import hubprobe as h
from schem2nbt import w_str, w_val
WS = __import__("os").path.expanduser("~/minecraft-structures/")
G = {k: None for k in ()}
# full states: (x,y,z) -> state string
size, pal, blocks, _ = h.size, h.pal, h.blocks, None
S = {}
NBT = {}
import fastnbt
_, _, tblocks, _ = fastnbt.structure(h.P, typed_nbt=True)
for x, y, z, s, n in tblocks:
    name, props = pal[s]
    S[(x, y, z)] = name + ("[" + ",".join(f"{k}={v}" for k, v in sorted(props.items())) + "]" if props else "")
    if n is not None: NBT[(x, y, z)] = n
rnd = random.Random(7)
def empty(p):
    v = S.get(p); return v is None or v in ("minecraft:air",) or "water" in v
def put(p, st):
    NBT.pop(p, None)
    if st == "air": S.pop(p, None); return
    S[p] = st if st.startswith("minecraft:") else "minecraft:" + st
def mix(*w):
    pool = [s for s, n in w for _ in range(n)]; return lambda: rnd.choice(pool)

# 1. the hall floor stays the schematic's own: the sunken, stepped bowl of Firelink (an earlier fill of 17.6k stone flattened it; the owner, 2026-11-13: gone)
HALL_REG = set()

def save(path):
    pidx, palette, bl = {}, [], []
    for (x, y, z), st in S.items():
        if st == "minecraft:air": continue
        if st not in pidx:
            pidx[st] = len(palette)
            name, _, props = st.partition("[")
            c = {"Name": (8, name)}
            if props: c["Properties"] = (10, {k: (8, v) for k, v in (p.split("=") for p in props.rstrip("]").split(","))})
            palette.append((10, c))
        b = {"state": (3, pidx[st]), "pos": (9, [(3, x), (3, y), (3, z)])}
        if (x, y, z) in NBT: b["nbt"] = NBT[(x, y, z)]
        bl.append((10, b))
    root = {"size": (9, [(3, size[0]), (3, size[1]), (3, size[2])]), "palette": (9, palette), "blocks": (9, bl), "entities": (9, []), "DataVersion": (3, 3465)}
    with gzip.open(path, "wb") as f: f.write(b"\x0a" + w_str("") + w_val(10, root))
    print("saved", path, len(bl), "blocks")

# ---- walk check on the edited grid ----
SOFTW = ("carpet", "torch", "candle", "button", "pressure_plate", "dead_bush", "coral_fan", "dead_horn_coral", "dead_fire_coral", "banner")
def nm(p):
    v = S.get(p); return None if v is None else v.split("[")[0].split(":")[1]
def solid(p):
    n = nm(p); return n is not None and n not in ("air", "water") and not any(k in n for k in SOFTW) and "lantern" not in n and "campfire" not in n and n != "ladder"
def free(p):
    n = nm(p); return n is None or n == "air" or any(k in n for k in SOFTW)
def stand(x, y, z): return solid((x, y - 1, z)) and free((x, y, z)) and free((x, y + 1, z))
def reach(start):
    R = {start}; q = collections.deque([start])
    while q:
        x, y, z = q.popleft()
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            for dy in (0, 1, -1, -2, -3):
                n = (x + dx, y + dy, z + dz)
                if dy == 1 and not free((x, y + 2, z)): continue
                if dy < 0 and not all(free((n[0], n[1] + k, n[2])) for k in range(2, 2 - dy)): continue
                if 0 <= n[0] < 117 and 0 < n[1] < 95 and 0 <= n[2] < 155 and stand(*n):
                    if n not in R: R.add(n); q.append(n)
                    break
    return R
def report(R, zones):
    for k, (x0, z0, x1, z1) in zones.items():
        c = collections.Counter(y for x, y, z in R if x0 <= x <= x1 and z0 <= z <= z1)
        print(" ", k, sum(c.values()), "levels", sorted(c.items())[:10])
ZONES = {"hall": (44, 52, 86, 90), "thrones": (55, 36, 73, 52), "gate": (40, 88, 90, 118), "oldtower": (5, 4, 46, 46), "fartower": (80, 9, 113, 52), "path": (0, 100, 116, 154)}

def can(a, b):
    """Can a player step from a to b (both standable, b next to a)?"""
    (x, y, z), (nx, ny, nz) = a, b
    dy = ny - y
    if dy == 1: return free((x, y + 2, z))
    if dy == 0: return True
    if -3 <= dy < 0: return all(free((nx, ny + k, nz)) for k in range(2, 2 - dy))
    return False
def twoway(start):
    R = reach(start)
    back = {start}; q = collections.deque([start])
    while q:
        c = q.popleft()
        x, y, z = c
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            for dy in (0, 1, -1, 2, 3):
                n = (x + dx, y + dy, z + dz)
                if n in R and n not in back and can(n, c): back.add(n); q.append(n)
    return back

ROSTER = [  # boss entity id, label, souls (what a fight costs: by how hard it is; docs/delve/MEMORY_HALL.md)
    ("groidcinematics:mb_copper_monstrosity", "Copper Monstrosity", 100), ("groidcinematics:cf_injured_ancient_guard", "Marble Guardian", 100),
    ("groidcinematics:cf_agonysoul", "Agony Soul", 120), ("groidcinematics:cf_deepdarkestspawn", "Deepest Spawn", 200),
    ("groidcinematics:slopstrocity", "Slopstrocity", 200), ("groidcinematics:mech_monstrosity", "Mech Monstrosity", 220),
    ("groidcinematics:last_of_deepslate", "Last of Deepslate", 240), ("groidcinematics:mb_draugr_overlord", "Draugr Overlord", 240),
    ("groidcinematics:ei_ice_sentinel", "Ice Sentinel", 260), ("groidcinematics:ei_fire_gargoyle", "Fire Gargoyle", 260),
    ("groidcinematics:asterion_minotaur", "Minotaur of Asterion", 400), ("groidcinematics:dodo_dead_horn", "Dead Horn", 400),
    ("groidcinematics:lothric", "Lothric", 420), ("groidcinematics:abyss_watcher", "Abyss Watcher", 420), ("groidcinematics:melkor", "Melkor", 450),
    ("groidcinematics:abyssal_corrupter", "Tide Sourcer", 650),
    ("groidcinematics:soul_of_cinder", "Soul of Cinder", 700), ("groidcinematics:nightlord", "Nightlord", 700), ("groidcinematics:time_eraser", "Time Eraser", 750),
    ("groidcinematics:lb_herobrine", "Herobrine", 800), ("groidcinematics:lb_null", "Null", 800), ("groidcinematics:lb_entity_303", "Entity 303", 800),
    ("groidcinematics:lb_notch", "Notch", 850), ("groidcinematics:lb_naeus", "Naeus", 850), ("groidcinematics:lb_blackbone", "BlackBone", 850),
    ("groidcinematics:devourer_head", "Devourer of Gods", 1200), ("", "Thunder King", 0),
    # added after the hall was laid out: appended so every earlier altar keeps its place
    ("groidcinematics:wr_abyssal_warden", "Abyssal Warden", 450), ("groidcinematics:ck_creaking_bossfight", "The Cruncher", 280),
]
FLAME = (64, 9, 71)       # the bowl's bottom, where Firelink's bonfire is
ALTAR = "lodestone"       # one block: the stone you use; the boss's head turns over it

def altars(B, n):
    """Where the altars go: standing cells with headroom, off the Flame's ring, at least 5 apart (or a storey apart); the cheapest nearest the Flame."""
    def ok(p):
        x, y, z = p
        return free((x, y + 1, z)) and free((x, y + 2, z)) and free((x, y + 3, z)) and abs(x - FLAME[0]) + abs(z - FLAME[2]) >= 5 \
            and sum(1 for a in (-1, 0, 1) for b in (-1, 0, 1) if (x + a, y, z + b) in B) >= 7      # room to walk round it
    c = sorted((p for p in B if ok(p)), key=lambda p: (p[0] - FLAME[0]) ** 2 + (p[2] - FLAME[2]) ** 2 + 4 * (p[1] - FLAME[1]) ** 2)
    got = []
    for p in c:
        if all(abs(p[0] - q[0]) + abs(p[2] - q[2]) >= 5 or abs(p[1] - q[1]) >= 4 for q in got): got.append(p)
        if len(got) == n: break
    return got

def flame():
    x, y, z = FLAME
    put((x, y - 1, z), "magma_block")
    put((x, y, z), "soul_campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")

if __name__ == "__main__":
    import json, os
    B = twoway(FLAME)
    flame()
    spots = altars(B, len(ROSTER))
    print(len(spots), "altars for", len(ROSTER), "bosses; levels", sorted({p[1] for p in spots}))
    placed = []
    for (boss, label, souls), p in zip(ROSTER, spots):
        put(p, ALTAR)
        placed.append({"boss": boss, "name": label, "souls": souls, "pos": list(p)})
    json.dump({"flame": list(FLAME), "shrines": placed}, open(WS + "memory_hall.json", "w"), indent=1)
    save(WS + "memory_hall.nbt")
