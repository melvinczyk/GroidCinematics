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

# 1. the hall floor: the voxeliser left the hall's middle and the thrones' aisle hollow under the rim stairs; fill them to one step below the ring
seed = (64, 29, 71)
reg, q = {seed[0:1] + seed[2:3]}, collections.deque([(64, 71)])
reg = {(64, 71)}
while q:
    x, z = q.popleft()
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        n = (x + dx, z + dz)
        if n not in reg and 40 <= n[0] <= 90 and 36 <= n[1] <= 95 and empty((n[0], 29, n[1])):
            reg.add(n); q.append(n)
floor = mix(("polished_andesite", 5), ("stone_bricks", 4), ("cracked_stone_bricks", 2), ("andesite", 1))
for x, z in reg:
    for y in range(8, 28):
        if empty((x, y, z)): put((x, y, z), "stone")
    put((x, 28, z), floor())
    for y in range(29, 34):          # clear the hollow's clutter above the new floor
        v = S.get((x, y, z))
        if v and ("carpet" in v or "water" in v): put((x, y, z), "air")
print("hall floor columns", len(reg))
HALL_REG = reg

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

ROSTER = [  # tier, boss entity id, label
    ("I", "groidcinematics:mb_copper_monstrosity", "Copper Monstrosity"), ("I", "groidcinematics:cf_injured_ancient_guard", "Marble Guardian"),
    ("I", "groidcinematics:cf_agonysoul", "Agony Soul"),
    ("II", "groidcinematics:cf_deepdarkestspawn", "Deepest Spawn"), ("II", "groidcinematics:mech_monstrosity", "Mech Monstrosity"),
    ("II", "groidcinematics:slopstrocity", "Slopstrocity"),
    ("III", "groidcinematics:asterion_minotaur", "Minotaur of Asterion"), ("III", "groidcinematics:lothric", "Lothric"),
    ("III", "groidcinematics:melkor", "Melkor"), ("III", "groidcinematics:abyss_watcher", "Abyss Watcher"),
    ("IV", "groidcinematics:soul_of_cinder", "Soul of Cinder"), ("IV", "groidcinematics:nightlord", "Nightlord"),
    ("W", "groidcinematics:devourer_head", "Devourer of Gods"),
    ("S", "", "Thunder King"), ("S", "", "Herobrine"), ("S", "", "Notch"), ("S", "", "Null"), ("S", "", "Entity 303"), ("S", "", "Ice Sentinel"),
]
TIER_ZONE = {"I": "hall", "II": "gate", "III": "oldtower", "IV": "thrones", "W": "fartower", "S": "path"}
FLAME = (64, 29, 71)

def pads(B, zone):
    x0, z0, x1, z1 = ZONES[zone]; out = []
    for (x, y, z) in B:
        if not (x0 <= x <= x1 and z0 <= z <= z1): continue
        if abs(x - FLAME[0]) <= 5 and abs(z - FLAME[2]) <= 5 and abs(y - FLAME[1]) <= 2: continue
        cells = [(x + a, y, z + b) for a in (-1, 0, 1) for b in (-1, 0, 1)]
        if not all(c in B and free((c[0], y + 2, c[2])) and free((c[0], y + 3, c[2])) for c in cells): continue
        open5 = sum(1 for a in range(-2, 3) for b in range(-2, 3) if (x + a, y, z + b) in B)
        out.append((open5, (x, y, z)))
    return out

def pick(cands, n, mind, dy=0):
    cands = sorted(cands, reverse=True); got = []
    for _, p in cands:
        if all(abs(p[0] - q[0]) + abs(p[2] - q[2]) >= mind or abs(p[1] - q[1]) >= max(dy, 99 if dy == 0 else dy) for q in got):
            got.append(p)
        if len(got) == n: break
    return got

def shrine(p, sealed=False):
    x, y, z = p
    for a in (-1, 0, 1):
        for b in (-1, 0, 1):
            corner = a != 0 and b != 0
            put((x + a, y - 1, z + b), ("chiseled_polished_blackstone" if corner else "polished_blackstone_bricks") if not sealed else ("cracked_polished_blackstone_bricks" if corner else "polished_blackstone_bricks"))
            if corner: put((x + a, y, z + b), "iron_bars" if sealed else "soul_lantern[hanging=false,waterlogged=false]")
    put((x, y, z), "chiseled_deepslate" if sealed else "lodestone")

def flame():
    x, y, z = FLAME
    for a in range(-2, 3):
        for b in range(-2, 3):
            d = max(abs(a), abs(b))
            put((x + a, y - 1, z + b), "chiseled_stone_bricks" if d == 2 and (a + b) % 2 == 0 else "polished_blackstone_bricks" if d >= 1 else "magma_block")
    put((x, y, z), "soul_campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")

if __name__ == "__main__":
    import json
    B = twoway(FLAME)
    flame()
    placed, used = [], []
    def ok(p): return all(abs(p[0]-q[0]) + abs(p[2]-q[2]) >= 6 or abs(p[1]-q[1]) >= 6 for q in used)
    RULE = {
        "I": lambda p: 29 <= p[1] <= 30 and 7 <= ((p[0]-FLAME[0])**2 + (p[2]-FLAME[2])**2) ** 0.5 <= 15 and 56 <= p[2] <= 86,
        "II": lambda p: 14 <= p[1] <= 28 and p[2] >= 92,
        "III": lambda p: p[1] >= 30,
        "IV": lambda p: 58 <= p[0] <= 70 and 40 <= p[2] <= 48 and 29 <= p[1] <= 30,
        "W": lambda p: True,
        "S": lambda p: p[2] >= 100 and p[1] <= 28,
    }
    for tier, zone in TIER_ZONE.items():
        who = [r for r in ROSTER if r[0] == tier]
        c = [(o, p) for o, p in pads(B, zone) if RULE[tier](p)]
        c.sort(reverse=True)
        got = []
        if tier == "III":
            print("   tower pad levels", sorted({p[1] for o, p in c}))
            levels = sorted({p[1] for o, p in c})
            chosen = []
            for y in levels:                      # the lowest landing, then each next one at least 8 higher
                if not chosen or y - chosen[-1] >= 8: chosen.append(y)
            if len(chosen) > 4: chosen = [chosen[0], chosen[len(chosen) // 3], chosen[2 * len(chosen) // 3], chosen[-1]]
            for y in chosen:
                band = [p for o, p in c if p[1] == y and ok(p)]
                if band: got.append(band[0]); used.append(band[0])
        elif tier in ("I", "IV"):
            import math
            sectors = {"I": [(-180, -110), (110, 180), (-20, 60)], "IV": None}[tier]
            if tier == "IV":
                for side in (lambda p: p[0] <= 63, lambda p: p[0] >= 65):
                    band = [p for o, p in c if side(p) and ok(p)]
                    if band: got.append(band[0]); used.append(band[0])
            else:
                for lo, hi in sectors:            # west, east-south, south-east: around the flame, never in the thrones' way
                    band = [p for o, p in c if ok(p) and lo <= math.degrees(math.atan2(p[2] - FLAME[2], p[0] - FLAME[0])) <= hi]
                    if band: got.append(band[0]); used.append(band[0])
        elif tier == "W":
            if c: got = [max((p for o, p in c), key=lambda p: p[1])]; used += got
        else:
            space = {"I": 9, "II": 7, "IV": 5, "S": 7}[tier]
            for o, p in c:
                if ok(p) and all(abs(p[0]-q[0]) + abs(p[2]-q[2]) >= space for q in got):
                    got.append(p); used.append(p)
                if len(got) == len(who): break
        print(tier, zone, len(c), "pads ->", got)
        for (t, boss, label), p in zip(who, got):
            shrine(p, sealed=(t == "S"))
            placed.append({"tier": t, "boss": boss, "name": label, "pos": list(p)})
    json.dump({"flame": list(FLAME), "shrines": placed}, open(WS + "memory_hall.json", "w"), indent=1)
    save(WS + "memory_hall.nbt")
