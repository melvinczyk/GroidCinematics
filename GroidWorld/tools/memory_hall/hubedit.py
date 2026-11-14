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
    S[p] = st if ":" in st.split("[")[0] else "minecraft:" + st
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
    root = {"size": (9, [(3, size[0]), (3, size[1]), (3, size[2])]), "palette": (9, palette), "blocks": (9, bl), "entities": (9, [(10, e) for e in ENTS]), "DataVersion": (3, 3465)}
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
    ("groidcinematics:wr_abyssal_warden", "Abyssal Warden", 450), ("groidcinematics:ck_creaking_bossfight", "The Cruncher", 320),
    ("groidcinematics:bs_skarrn", "Skarrn", 380), ("groidcinematics:bs_ice_colossus", "Ice Colossus", 520), ("groidcinematics:bs_deep_mother", "The Deep Mother", 560),
    ("groidcinematics:bs_sand_maw", "The Sand Maw", 480), ("groidcinematics:bs_ember_heart", "The Ember Heart", 500), ("groidcinematics:bs_trap_crown", "The Trap Crown", 440),
    ("groidcinematics:exo_stellar_mech", "The Exo Mechs", 1300),
]
FLAME = (64, 9, 71)       # the bowl's bottom, where Firelink's bonfire is
ALTAR = "lodestone"       # one block: the stone you use; the boss's head turns over it

THRONED = ("groidcinematics:lothric", "groidcinematics:abyss_watcher", "groidcinematics:soul_of_cinder", "groidcinematics:melkor", "groidcinematics:nightlord")   # the five thrones, Soul of Cinder in the middle

def walls(B):
    """Where an altar may stand (2026-11-14, the owner: no altar in a doorway, on stairs or in the bowl): indoors (a roof within 15), on flat floor (no
    stair, slab or wall under it), flush with a wall behind it, open floor three cells in front and free on both sides; never in the bowl round the Flame
    nor in the entrance corridor. -> {cell: (dx, dz) it faces}."""
    def head(x, y, z): return not free((x, y + 1, z))
    def roofed(x, y, z): return any(not free((x, y + k, z)) for k in range(3, 16))
    def flat(p):
        n = nm((p[0], p[1] - 1, p[2])) or ""
        return not any(k in n for k in ("stair", "slab", "wall", "fence", "candle", "lodestone"))
    out = {}
    for p in B:
        x, y, z = p
        if y < 9 or 57 <= x <= 71 and 79 <= z <= 100 and y < 15: continue
        if (x - FLAME[0]) ** 2 + (z - FLAME[2]) ** 2 < 144 and y < 14: continue
        if not roofed(*p) or not flat(p): continue
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            if head(x - dx, y, z - dz) and all((x + dx * k, y, z + dz * k) in B for k in (1, 2, 3)) and (x + dz, y, z + dx) in B \
                    and (x - dz, y, z - dx) in B and not head(x + dz, y, z + dx) and not head(x - dz, y, z - dx):
                out[p] = (dx, dz)
                break
    return out

def zone(p):
    for k, (x0, z0, x1, z1) in ZONES.items():
        if x0 <= p[0] <= x1 and z0 <= p[2] <= z1: return k
    return "other"

def altars(B, roster):
    """The altars, laid out as Firelink lays out its people: round the walls, mirrored about the Flame's axis, never in the way. The five lords on the
    throne terrace (its highest level: Soul of Cinder in the middle, a pair either side); the rest in mirrored pairs along the hall's walls, the easiest
    lowest and nearest the Flame, rising with difficulty. -> one cell per roster row, in its order."""
    W = walls(B)
    CX = FLAME[0]
    def mirror(p): return (2 * CX - p[0], p[1], p[2])
    def far(p, got): return all(abs(p[1] - q[1]) >= 4 or abs(p[0] - q[0]) + abs(p[2] - q[2]) >= 4 for q in got)
    got = []
    thr = [p for p in W if zone(p) == "thrones"]
    lvl = min(y for _, y, _ in thr)                                  # the throne nave's floor (the level above is its roof walk)
    back = min(z for x, y, z in thr if y == lvl)                     # its far wall, facing the way in
    lords = [(CX + k, lvl, back) for k in (0, -2, 2, -4, 4)]         # five in a row along it, Soul of Cinder in the middle
    missing = [q for q in lords if q not in W]
    if missing: raise SystemExit("a throne spot is not a wall spot: %s" % missing)
    pairs = sorted((p for p in W if zone(p) == "hall" and p[0] < CX and mirror(p) in W),
                   key=lambda p: (p[1] // 3, (p[0] - FLAME[0]) ** 2 + (p[2] - FLAME[2]) ** 2))
    rest = []
    need = sum(1 for b, *_ in roster if b not in THRONED)
    for p in pairs:
        if len(rest) >= need: break
        if far(p, rest + lords) and far(mirror(p), rest + lords):
            rest += [p, mirror(p)]
    if len(rest) < need: raise SystemExit("only %d wall spots for %d altars" % (len(rest), need))
    ranked = sorted((r for r in roster if r[0] not in THRONED), key=lambda r: (r[2] <= 0, r[2]))
    where = dict(zip((r[1] for r in ranked), rest))
    out = []
    lord = {b: lords[i] for i, b in enumerate(("groidcinematics:soul_of_cinder", "groidcinematics:lothric", "groidcinematics:abyss_watcher", "groidcinematics:melkor", "groidcinematics:nightlord"))}
    for b, label, _ in roster:
        out.append(lord[b] if b in lord else where[label])
    return out

def flame():
    """The bonfire as Firelink's: an orange fire in a low mound of ash and stone at the bowl's bottom, a sword driven into it (an item display, ENTS)."""
    x, y, z = FLAME
    put((x, y - 1, z), "tuff")
    put((x, y, z), "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        if empty((x + dx, y, z + dz)): put((x + dx, y, z + dz), "groidcinematics:trials_tuff_brick_slab[type=bottom,waterlogged=false]")
    import math
    a = math.radians(-135) / 2                                           # the sword's blade turned to point down into the fire
    f = lambda v: (5, v)
    ENTS.append({"pos": (9, [(6, x + 0.5), (6, y + 0.95), (6, z + 0.5)]), "blockPos": (9, [(3, x), (3, y), (3, z)]),
                 "nbt": (10, {"id": (8, "minecraft:item_display"), "item": (10, {"id": (8, "minecraft:iron_sword"), "Count": (1, 1)}),
                              "item_display": (8, "fixed"), "Tags": (9, [(8, "groid.hall"), (8, "groid_coiled_sword")]),
                              "transformation": (10, {"left_rotation": (9, [f(0.0), f(0.0), f(math.sin(a)), f(math.cos(a))]),
                                                      "right_rotation": (9, [f(0.0), f(0.0), f(0.0), f(1.0)]),
                                                      "translation": (9, [f(0.0), f(0.0), f(0.0)]), "scale": (9, [f(1.3), f(1.3), f(1.3)])})})})

def ash():
    """The voxeliser's coral (its grey flagstone, its fans) as stone of the pack's own: our tuff bricks, tuff and andesite. Every candle lit."""
    pick = mix(("groidcinematics:trials_tuff_bricks", 6), ("minecraft:tuff", 3), ("minecraft:andesite", 2), ("groidcinematics:trials_chiseled_tuff_bricks", 1))
    n = 0
    for p, st in list(S.items()):
        if "coral_block" in st: put(p, pick()); n += 1
        elif "coral_fan" in st or "coral_wall_fan" in st or ("_coral" in st and "block" not in st): put(p, "air"); n += 1
        elif st.startswith("minecraft:candle["): S[p] = st.replace("lit=false", "lit=true")
    print(n, "coral blocks replaced")

def candles(B):
    """Firelink's candles: clusters of lit candles on ledges, wall tops and steps' ends round the hall, never on a walkway."""
    floor = {(x, y - 1, z) for x, y, z in B}
    near = {(x + dx, z + dz) for x, y, z in B for dx in (-2, -1, 0, 1, 2) for dz in (-2, -1, 0, 1, 2) if 9 <= y <= 32}
    n = 0
    for (x, y, z), st in list(S.items()):
        if not (40 <= x <= 88 and 36 <= z <= 96 and 8 <= y <= 33) or (x, z) not in near: continue
        if (x, y, z) in floor or not solid((x, y, z)) or not empty((x, y + 1, z)) or (x, y + 1, z) in B: continue
        if any(k in st for k in ("slab", "stairs", "lodestone", "campfire")) and "top" not in st: continue
        if rnd.random() < 0.22:
            put((x, y + 1, z), "candle[candles=%d,lit=true,waterlogged=false]" % rnd.choice((1, 2, 3, 3, 4, 4)))
            n += 1
    print(n, "candle clusters")

ENTS = []

if __name__ == "__main__":
    import json, os
    B = twoway(FLAME)
    flame()
    ash()
    spots = altars(B, ROSTER)
    print(len(spots), "altars for", len(ROSTER), "bosses; levels", sorted({p[1] for p in spots}))
    placed = []
    for (boss, label, souls), p in zip(ROSTER, spots):
        put(p, ALTAR)
        placed.append({"boss": boss, "name": label, "souls": souls, "pos": list(p)})
    candles(B - set(spots))
    json.dump({"flame": list(FLAME), "shrines": placed}, open(WS + "memory_hall.json", "w"), indent=1)
    save(WS + "memory_hall.nbt")
