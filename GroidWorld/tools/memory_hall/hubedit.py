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
    n = nm(p); return n is not None and n not in ("air", "water", "light") and not any(k in n for k in SOFTW) and "lantern" not in n and "campfire" not in n and n != "ladder"
def free(p):
    n = nm(p); return n is None or n in ("air", "light") or any(k in n for k in SOFTW)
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
    ("groidcinematics:lothric", "Lothric", 420), ("groidcinematics:abyss_watcher", "Abyss Watcher", 420),
    ("groidcinematics:abyssal_corrupter", "Tide Sourcer", 650),
    ("groidcinematics:soul_of_cinder", "Soul of Cinder", 700), ("groidcinematics:nightlord", "Nightlord", 700), ("groidcinematics:time_eraser", "Time Eraser", 750),
    ("groidcinematics:lb_herobrine", "Herobrine", 800), ("groidcinematics:lb_null", "Null", 800), ("groidcinematics:lb_entity_303", "Entity 303", 800),
    ("groidcinematics:lb_notch", "Notch", 850), ("groidcinematics:lb_naeus", "Naeus", 850), ("groidcinematics:lb_blackbone", "BlackBone", 850),
    ("groidcinematics:devourer_head", "Devourer of Gods", 1200), ("", "Thunder King", 0),
    ("groidcinematics:wr_abyssal_warden", "Abyssal Warden", 450), ("groidcinematics:ck_creaking_bossfight", "The Cruncher", 320),
    ("groidcinematics:bs_skarrn", "Skarrn", 380), ("groidcinematics:bs_ice_colossus", "Ice Colossus", 520), ("groidcinematics:bs_deep_mother", "The Deep Mother", 560),
    ("groidcinematics:bs_sand_maw", "The Sand Maw", 480), ("groidcinematics:bs_ember_heart", "The Ember Heart", 500), ("groidcinematics:bs_trap_crown", "The Trap Crown", 440),
    ("groidcinematics:exo_stellar_mech", "The Exo Mechs", 1300),
    ("groidcinematics:zaevorath", "Zaevorath", 900),
]
FLAME = (64, 9, 71)       # the bowl's bottom, where Firelink's bonfire is
ALTAR = "lodestone"       # one block: the stone you use; the boss's head turns over it

THRONED = ("groidcinematics:lothric", "groidcinematics:abyss_watcher", "groidcinematics:soul_of_cinder", "groidcinematics:time_eraser", "groidcinematics:nightlord")   # the five thrones, Soul of Cinder in the middle;
# Melkor is the Time Eraser (Souls Like Bosses 1.1.2: the author's own rewrite of 1.0.4's Melkor, two phases): one fight, never both (owner, 2026-11-14)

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
    lord = {b: lords[i] for i, b in enumerate(("groidcinematics:soul_of_cinder", "groidcinematics:lothric", "groidcinematics:abyss_watcher", "groidcinematics:time_eraser", "groidcinematics:nightlord"))}
    for b, label, _ in roster:
        out.append(lord[b] if b in lord else where[label])
    return out

def flame():
    """The bonfire as Firelink's, the hall's one fire: an orange fire on a bed of embers and ash at the bowl's bottom, a sword driven into it (an item display,
    ENTS), a low ring of stone round it. The embers glow (the Bestiary's, ported): the warmest light in the hall."""
    import math
    x, y, z = FLAME
    put((x, y - 1, z), "groidcinematics:bs_embers")
    put((x, y, z), "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")
    for dx in range(-3, 4):
        for dz in range(-3, 4):
            d = math.hypot(dx, dz)
            if d == 0 or d > 3.2: continue
            q = (x + dx, y, z + dz)
            if d < 1.6:                                                    # the bed: embers and ash under a drift of ash
                put((q[0], y - 1, q[2]), "groidcinematics:bs_embers" if (dx + dz) % 2 else "groidcinematics:bs_ash")   # always: a layer over air let the player fall (0.245.0)
                if empty(q): put(q, "groidcinematics:bs_ash_layer[layers=%d]" % (2 if d < 1.2 else 1))
            elif 2.2 <= d <= 3.2 and empty(q) and solid((q[0], y - 1, q[2])):   # the ring
                put(q, "groidcinematics:trials_tuff_brick_slab[type=bottom,waterlogged=false]")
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

HALLBOX = (30, 95, 30, 130, 0, 35)    # x0, x1, z0, z1, y0, y1: the shrine and its rooms

def inbox(p):
    x, y, z = p
    return HALLBOX[0] <= x <= HALLBOX[1] and HALLBOX[2] <= z <= HALLBOX[3] and HALLBOX[4] <= y <= HALLBOX[5]

def roofed(p):
    x, y, z = p
    return any(not free((x, y + k, z)) for k in range(3, 16))

def cleanup():
    """What the voxeliser left that Firelink has not: its scattered candles (Firelink is dark; light is placed below, on purpose), hidden glow blocks in the
    walls, rugs, dead bushes and kelp indoors; and a second fire with an anvil in the middle of the entrance room (the forge goes to Andre's corridor)."""
    n = 0
    for p, st in list(S.items()):
        if not inbox(p): continue
        nmv = st.split("[")[0].split(":")[1]
        if nmv.startswith("candle"): put(p, "air"); n += 1
        elif nmv == "shroomlight": put(p, "minecraft:stone_bricks"); n += 1
        elif nmv in ("red_carpet", "gray_carpet", "black_carpet", "kelp", "kelp_plant") or (nmv == "dead_bush" and roofed(p)): put(p, "air"); n += 1
    for p in ((65, 10, 112), (64, 9, 113)): put(p, "air"); n += 1                     # the entrance room's anvil and fire
    for p in ((65, 9, 112), (63, 9, 113), (65, 9, 113)): put(p, "minecraft:stone_bricks"); n += 1   # its coal
    put((64, 8, 113), "minecraft:stone_bricks")
    print(n, "blocks of clutter gone")

def weather(B):
    """The floors walked indoors: worn flagstone in patches (clumped, not noise): stone bricks, cracked, tuff bricks, tuff, a little moss and andesite."""
    import hashlib
    pal = [("minecraft:stone_bricks", 40), ("minecraft:cracked_stone_bricks", 20), ("groidcinematics:trials_tuff_bricks", 14), ("minecraft:tuff", 9),
           ("minecraft:andesite", 9), ("minecraft:mossy_stone_bricks", 4), ("minecraft:polished_andesite", 4)]
    tot = sum(w for _, w in pal)
    def pick(x, z, y):
        h = int(hashlib.md5(b"%d,%d,%d" % (x // 3, z // 3, y)).hexdigest()[:6], 16) % 1000          # a patch three wide
        h2 = int(hashlib.md5(b"%d,%d" % (x, z)).hexdigest()[:4], 16) % 100                          # and a stone of its own now and then
        k = (h * tot // 1000 + (1 if h2 < 18 else 0)) % tot
        for st, w in pal:
            if k < w: return st
            k -= w
    n = 0
    for x, y, z in B:
        q = (x, y - 1, z)
        st = S.get(q, "")
        if not inbox(q) or not roofed((x, y, z)): continue
        if st.split("[")[0] in ("minecraft:stone_bricks", "minecraft:polished_andesite", "minecraft:andesite", "minecraft:stone", "minecraft:tuff", "minecraft:cobblestone",
                                "groidcinematics:trials_tuff_bricks", "minecraft:chiseled_stone_bricks", "minecraft:smooth_basalt", "minecraft:deepslate"):
            put(q, pick(x, z, y)); n += 1
    print(n, "floor stones weathered")

DOORS = [(59, 69, 49, 54, 23, 27)]   # doorway mouths (x0, x1, z0, z1, y0, y1): the throne room's

def wallspots(B):
    """Where an altar or a set piece may stand: indoors, on flat floor, a wall at its back, three cells open in front, free both sides; not in the bowl.
    -> {cell: (dx, dz) it faces}."""
    def head(x, y, z): return not free((x, y + 1, z))
    def flat(p):
        n = nm((p[0], p[1] - 1, p[2])) or ""
        return not any(k in n for k in ("stair", "slab", "wall", "fence", "candle", "lodestone", "campfire", "anvil", "ash_layer"))
    out = {}
    for p in B:
        x, y, z = p
        if (x - FLAME[0]) ** 2 + (z - FLAME[2]) ** 2 < 144 and y < 14: continue
        if any(a <= x <= b and c <= z <= d and e <= y <= f for a, b, c, d, e, f in DOORS): continue
        if not roofed(p) or not flat(p): continue
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            if head(x - dx, y, z - dz) and all((x + dx * k, y, z + dz * k) in B for k in (1, 2, 3)) and (x + dz, y, z + dx) in B \
                    and (x - dz, y, z - dx) in B and not head(x + dz, y, z + dx) and not head(x - dz, y, z - dx):
                out[p] = (dx, dz)
                break
    return out

def steps(B, start):
    """How far each walkable cell is from the door, in steps."""
    D = {start: 0}; q = collections.deque([start])
    while q:
        c = q.popleft(); x, y, z = c
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            for dy in (0, 1, -1, 2, -2, 3, -3):
                n = (x + dx, y + dy, z + dz)
                if n in B and n not in D and can(c, n):
                    D[n] = D[c] + 1; q.append(n); break
    return D

def tier(p):
    """The altars' path from the door to the thrones (2026-11-14, the owner): the easiest in the two low halls by the door, the middle ones on the galleries
    round the bonfire, the hardest on the upper level by the thrones."""
    x, y, z = p
    if 4 <= y <= 8 and 34 <= x <= 94 and 72 <= z <= 116: return 1
    if 13 <= y <= 19 and 40 <= x <= 90 and 50 <= z <= 100: return 2
    if 20 <= y <= 27 and 40 <= x <= 90 and 36 <= z <= 100: return 3
    return 0

WORLD = ("groidcinematics:devourer_head", "groidcinematics:exo_stellar_mech", "")    # open sky: on the bridge between the towers (Thunder King, sealed, between them)

def layout(B):
    """-> (altar cell per roster row in order, set pieces {name: (cell, facing)}). Altars at least six apart, never in a doorway, on stairs or in the bowl."""
    import math
    W = wallspots(B)
    door = max((p for p in B if 56 <= p[0] <= 72 and p[2] >= 118), key=lambda p: p[2])
    D = steps(B, door)
    CX = FLAME[0]
    thr = [p for p in W if 55 <= p[0] <= 73 and 36 <= p[2] <= 52]
    lvl = min(y for _, y, _ in thr)
    back = min(z for x, y, z in thr if y == lvl)
    lords = [(CX + k, lvl, back) for k in (0, -2, 2, -4, 4)]
    missing = [q for q in lords if q not in W]
    if missing: raise SystemExit("a throne spot is not a wall spot: %s" % missing)
    used = list(lords)
    def ok(p, gap=6): return all(math.dist(p, q) >= gap for q in used)
    pieces = {}
    west = sorted((p for p in W if tier(p) == 1 and p[0] < CX - 6 and p in D), key=lambda p: D[p])
    east = sorted((p for p in W if tier(p) == 1 and p[0] > CX + 6 and p in D), key=lambda p: -D[p])
    pieces["handmaid"] = (west[0], W[west[0]]); used.append(west[0])                 # the first alcove off the hallway, on the left
    pieces["andre"] = (east[0], W[east[0]]); used.append(east[0])                    # down the corridor on the right, its far end
    keeper = min((p for p in B if p[1] == lvl and back + 2 <= p[2] <= back + 5 and p[0] >= CX + 5), key=lambda p: (-p[0], abs(p[2] - (back + 3))))
    pieces["keeper"] = (keeper, (0, 1)); used.append(keeper)
    rest = [r for r in ROSTER if r[0] not in THRONED and r[0] not in WORLD]
    rest.sort(key=lambda r: r[2])
    cut = {1: [r for r in rest if r[2] <= 260], 2: [r for r in rest if 260 < r[2] <= 560], 3: [r for r in rest if r[2] > 560]}
    where = {}
    for t in (1, 2, 3):
        cand = [p for p in W if tier(p) == t and p in D]
        cand.sort(key=lambda p: D[p] if t < 3 else -math.dist(p, (CX, lvl, back)))   # along the way in; by the thrones the hardest nearest them
        if t == 3: cand.reverse()
        got = []
        for p in cand:
            if len(got) >= len(cut[t]): break
            if ok(p): got.append(p); used.append(p)
        if len(got) < len(cut[t]): raise SystemExit("tier %d: %d spots for %d altars" % (t, len(got), len(cut[t])))
        if t == 3: got.sort(key=lambda p: -math.dist(p, (CX, lvl, back)))
        else: got.sort(key=lambda p: D[p])
        for r, p in zip(cut[t], got): where[r[1]] = p
    bridge = sorted((p for p in B if 36 <= p[1] <= 45 and 30 <= p[0] <= 95 and 18 <= p[2] <= 36 and not roofed(p)), key=lambda p: p[0])
    top = collections.Counter(p[1] for p in bridge).most_common(1)[0][0]
    deck = [p for p in bridge if p[1] == top and not free((p[0], p[1], p[2] - 1)) or p[1] == top and not free((p[0], p[1], p[2] + 1))]   # by its parapet
    deck.sort(key=lambda p: p[0])
    for label, frac in (("Devourer of Gods", 0.12), ("Thunder King", 0.5), ("The Exo Mechs", 0.88)):
        want = deck[0][0] + frac * (deck[-1][0] - deck[0][0])
        p = min((q for q in deck if ok(q, 8)), key=lambda q: abs(q[0] - want))
        where[label] = p; used.append(p)
    lord = {b: lords[i] for i, b in enumerate(("groidcinematics:soul_of_cinder", "groidcinematics:lothric", "groidcinematics:abyss_watcher", "groidcinematics:time_eraser", "groidcinematics:nightlord"))}
    return [lord[b] if b in lord else where[label] for b, label, _ in ROSTER], pieces, (lvl, back), W

def sets(pieces, thrones):
    """Firelink's people, without them: their places, lit. Andre's forge (anvil, grindstone, a glowing hearth), the Handmaid's chair and lantern, the Fire
    Keeper's candlelit place beside the thrones, and candelabras between the five thrones."""
    def side(f): return (f[1], f[0])
    (p, f) = pieces["andre"]; sx, sz = side(f)
    put(p, "anvil[facing=%s]" % ("east" if f[0] == 0 else "south"))
    put((p[0] + sx, p[1], p[2] + sz), "grindstone[face=floor,facing=%s]" % ("north" if f[0] == 0 else "west"))
    put((p[0] - sx, p[1], p[2] - sz), "blast_furnace[facing=%s,lit=true]" % {(1, 0): "east", (-1, 0): "west", (0, 1): "south", (0, -1): "north"}[f])
    put((p[0] - 2 * sx, p[1], p[2] - 2 * sz), "lava_cauldron")
    (p, f) = pieces["handmaid"]; sx, sz = side(f)
    put(p, "spruce_stairs[facing=%s,half=bottom,shape=straight,waterlogged=false]" % {(1, 0): "west", (-1, 0): "east", (0, 1): "north", (0, -1): "south"}[f])
    put((p[0] + sx, p[1], p[2] + sz), "lantern[hanging=false,waterlogged=false]")
    (p, f) = pieces["keeper"]
    for dx, dz, c in ((1, 0, 4), (-1, 0, 3), (0, -1, 4), (1, -1, 2)):
        q = (p[0] + dx, p[1], p[2] + dz)
        if empty(q) and solid((q[0], q[1] - 1, q[2])): put(q, "candle[candles=%d,lit=true,waterlogged=false]" % c)
    lvl, back = thrones
    for k in (-5, -3, -1, 1, 3, 5):                                       # a candelabra between each pair of thrones and at the ends
        q = (FLAME[0] + k, lvl, back)
        if empty(q) or nm(q) in ("candle",):
            put(q, "stone_brick_wall[east=none,north=none,south=none,up=true,waterlogged=false,west=none]")
            put((q[0], q[1] + 1, q[2]), "candle[candles=4,lit=true,waterlogged=false]")

def altar_lights(spots, W):
    """A small light by each altar (two candles at its side): the hall stays dark, every memory can be found."""
    for p in spots:
        f = W.get(p)
        sides = ((f[1], f[0]), (-f[1], -f[0])) if f else ((1, 0), (-1, 0), (0, 1), (0, -1))
        for sx, sz in sides:
            q = (p[0] + sx, p[1], p[2] + sz)
            if empty(q) and solid((q[0], q[1] - 1, q[2])):
                put(q, "candle[candles=2,lit=true,waterlogged=false]"); break

def graves(B):
    """The Cemetery of Ash on the way up to the doors: grave stones on the ground beside the path, never on it, and ash drifted round them."""
    import math
    path = [p for p in B if p[2] >= 118 and not roofed(p)]
    PS = set(path)
    got = []
    for x, y, z in sorted(path, key=lambda p: (p[2], p[0])):
        for dx, dz in ((2, 0), (-2, 0), (2, 1), (-2, -1)):
            g = (x + dx, y, z + dz)
            if g in PS or any((g[0] + a, y, g[2] + b) in PS for a in (-1, 0, 1) for b in (-1, 0, 1)): continue
            if not (empty(g) and empty((g[0], y + 1, g[2])) and solid((g[0], y - 1, g[2]))): continue
            if any(math.dist(g, q) < 3.5 for q in got): continue
            got.append(g)
            put(g, rnd.choice(("cobbled_deepslate_wall", "stone_brick_wall", "mossy_stone_brick_wall")) + "[east=none,north=none,south=none,up=true,waterlogged=false,west=none]")
            for a, b in ((1, 0), (0, 1), (-1, 0), (0, -1)):
                q = (g[0] + a, y, g[2] + b)
                if q not in PS and empty(q) and solid((q[0], y - 1, q[2])) and rnd.random() < 0.6:
                    put(q, "groidcinematics:bs_ash_layer[layers=%d]" % rnd.choice((1, 1, 2)))
            break
    print(len(got), "graves")

def stone():
    """Firelink is one cold grey stone. What the voxeliser coloured otherwise goes to the hall's own stone, after the altars are chosen (so none moves):
    its patterned lodestones in walls and floors (a lodestone is an altar here, nothing else may look like one) to chiseled stone bricks; its red brick
    roof to dark weathered slate (deepslate tiles, cracked in patches); the mud and dirt floors of the low halls to flagstone; the grounds outside to
    the Cemetery of Ash's grey ash and scorched earth, with ash thistle in it."""
    import hashlib
    def h(p, salt): return int(hashlib.md5(("%s%d,%d,%d" % (salt, p[0] // 2, p[1], p[2] // 2)).encode()).hexdigest()[:4], 16) % 100
    n = collections.Counter()
    for p, st in list(S.items()):
        name, _, props = st.partition("[")
        props = "[" + props if props else ""
        if name == "minecraft:lodestone": put(p, "chiseled_stone_bricks"); n["lodestone"] += 1
        elif name in ("minecraft:bricks", "minecraft:brick_slab", "minecraft:brick_stairs", "minecraft:brick_wall"):
            base = "cracked_deepslate_tiles" if name == "minecraft:bricks" and h(p, "r") < 22 else "deepslate_tiles"
            put(p, {"minecraft:bricks": base, "minecraft:brick_slab": "deepslate_tile_slab", "minecraft:brick_stairs": "deepslate_tile_stairs",
                    "minecraft:brick_wall": "deepslate_tile_wall"}[name] + props); n["roof"] += 1
        elif "granite" in name:                                                          # the roof's other half
            base = "cracked_deepslate_tiles" if h(p, "r") < 22 else "deepslate_tiles"
            put(p, (base if name in ("minecraft:granite", "minecraft:polished_granite") else "deepslate_tile_" + name.rsplit("_", 1)[1]) + props); n["roof"] += 1
        elif name in ("minecraft:spruce_trapdoor", "minecraft:spruce_slab") and not roofed(p):   # the voxeliser's brown debris on the grounds: drifted ash
            put(p, "groidcinematics:bs_ash_layer[layers=%d]" % (1 if "trapdoor" in name else 4)); n["ground"] += 1
        elif name in ("minecraft:mud", "minecraft:dirt", "minecraft:coarse_dirt", "minecraft:grass_block", "minecraft:podzol"):
            if inbox(p) and roofed((p[0], p[1] + 1, p[2])):
                put(p, rnd.choice(("stone_bricks", "stone_bricks", "cracked_stone_bricks", "tuff", "andesite"))); n["floor"] += 1
            elif empty((p[0], p[1] + 1, p[2])):                                           # a surface outdoors
                k = h(p, "g")
                put(p, "groidcinematics:bs_ash" if k < 55 else "groidcinematics:bs_scorched_earth" if k < 75 else "coarse_dirt" if k < 90 else "tuff")
                if k < 55 and h(p, "t") < 9: put((p[0], p[1] + 1, p[2]), "groidcinematics:bs_ash_thistle")
                n["ground"] += 1
            elif name == "minecraft:mud": put(p, "dirt"); n["ground"] += 1
    print("stone:", dict(n))

def build_thrones(lords, lvl, back):
    """The five thrones of the Lords of Cinder: each altar is a seat with a tall dark back of polished deepslate set into the wall behind it, a carved
    crown at its top, and a deepslate arm between neighbours carrying candles. Higher in the middle, for the Soul of Cinder."""
    for i, (x, y, z) in enumerate(lords):
        tall = 5 if i == 0 else 4
        for k in range(1, tall + 1):
            put((x, y + k, z - 1), "polished_deepslate" if k < tall else "chiseled_deepslate")
        put((x, y + tall + 1, z - 1), "chiseled_deepslate" if i == 0 else "polished_deepslate")
        put((x, y + tall, z), "polished_deepslate_stairs[facing=north,half=top,shape=straight,waterlogged=false]")   # the hood over the seat
    for k in (-5, -3, -1, 1, 3, 5):
        q = (FLAME[0] + k, lvl, back)
        if empty(q) or nm(q) in ("candle", "stone_brick_wall"):
            put(q, "polished_deepslate_wall[east=none,north=low,south=none,up=true,waterlogged=false,west=none]")
            put((q[0], q[1] + 1, q[2]), "candle[candles=%d,lit=true,waterlogged=false]" % (4 if abs(k) == 1 else 3))
            put((q[0], q[1] + 1, q[2] - 1), "polished_deepslate")

def bonfire_glow(B):
    """The bonfire lights the bowl: its own fire reaches 15 blocks; hidden light in two rings above the bowl's floor carries its warmth up the
    stepped sides (11 close, 8 at the rim), fading outward, so it is the brightest thing in the shrine and the warm pool you walk down into."""
    import math
    x0, y0, z0 = FLAME
    cols = {}
    for x, y, z in B:
        if abs(x - x0) <= 13 and abs(z - z0) <= 13 and y <= y0 + 7: cols[(x, z)] = min(y, cols.get((x, z), 99))
    n = 0
    for r, lv, cnt in ((5, 11, 6), (10, 8, 10)):
        for i in range(cnt):
            a = 2 * math.pi * (i + 0.5) / cnt
            cx, cz = round(x0 + r * math.cos(a)), round(z0 + r * math.sin(a))
            if (cx, cz) not in cols: continue
            q = (cx, cols[(cx, cz)] + 3, cz)
            if empty(q): put(q, "light[level=%d,waterlogged=false]" % lv); n += 1
    print(n, "bonfire glow lights")

def candelabras(W, used):
    """Standing candelabras (a stone post, four candles) against the walls of the halls and galleries, where an altar is not: pools of candlelight
    a dozen blocks apart along the ways, so every room has its warm point against the cold stone."""
    import math
    got = []
    for p in sorted(W, key=lambda q: (q[1], q[2], q[0])):
        if not (inbox(p) and roofed(p)) or not empty(p) or not empty((p[0], p[1] + 1, p[2])): continue
        if any(math.dist(p, q) < 5 for q in used) or any(math.dist(p, q) < 10 for q in got): continue
        put(p, "stone_brick_wall[east=none,north=none,south=none,up=true,waterlogged=false,west=none]")
        put((p[0], p[1] + 1, p[2]), "candle[candles=4,lit=true,waterlogged=false]")
        got.append(p)
    print(len(got), "candelabras")
    return got

def emits(st):
    """Block light a state gives off (vanilla values; the ported glowing blocks at their own)."""
    n = st.split("[")[0].split(":")[1]
    if n == "candle" and "lit=true" in st: return 3 * int(st.split("candles=")[1][0])
    if n == "light": return int(st.split("level=")[1].split(",")[0].rstrip("]"))
    if n in ("campfire", "lantern", "lava_cauldron", "lava", "glowstone", "sea_lantern", "jack_o_lantern"): return 15
    if n == "blast_furnace" and "lit=true" in st: return 13
    if n in ("bs_embers",): return 10
    return 0

def lightmap():
    """Block light over the whole hall, spread as the game spreads it (one less per step, stopped by solid blocks)."""
    L = {}
    q = collections.deque()
    for p, st in S.items():
        e = emits(st)
        if e: L[p] = e; q.append(p)
    spread(L, q)
    return L

def spread(L, q):
    while q:
        x, y, z = q.popleft(); v = L[(x, y, z)] - 1
        if v <= 0: continue
        for d in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
            n = (x + d[0], y + d[1], z + d[2])
            if not (0 <= n[0] < 117 and 0 <= n[1] < 96 and 0 <= n[2] < 155) or solid(n) or L.get(n, 0) >= v: continue
            L[n] = v; q.append(n)

def dark_candles(B, keep, low=6):
    """No corner of the shrine left black (owner, 2026-11-14: "too dark in some areas"): wherever a walkable indoor cell is darker than `low`, a
    cluster of lit candles goes on the nearest ledge or against the nearest wall (never in the middle of a way, never by an altar), darkest first,
    until none is left."""
    import math
    L = lightmap()
    walk = [p for p in B if inbox(p) and roofed(p) and (tier(p) or 56 <= p[0] <= 72 and 100 <= p[2] <= 122)]   # the halls, galleries, thrones, entrance
    def lit(p): return max(L.get(p, 0), L.get((p[0], p[1] + 1, p[2]), 0))
    def wallside(c): return any(solid((c[0] + a, c[1], c[2] + b)) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))
    n = 0
    print(len(walk), "walkable cells in the shrine,", sum(1 for p in walk if lit(p) < low), "under", low)
    for _ in range(400):
        dark = [p for p in walk if lit(p) < low]
        if not dark: break
        dens = collections.Counter((c[0] // 4, c[1] // 3, c[2] // 4) for c in dark)            # the biggest dark patch first, not a lone nook
        cell = max(dens, key=lambda k: (dens[k], k))
        p = min((c for c in dark if (c[0] // 4, c[1] // 3, c[2] // 4) == cell), key=lambda c: (lit(c), c))
        cands = []
        for dx in range(-4, 5):
            for dz in range(-4, 5):
                for dy in (0, 1, 2, -1):
                    c = (p[0] + dx, p[1] + dy, p[2] + dz)
                    if not (empty(c) and solid((c[0], c[1] - 1, c[2]))) or any(math.dist(c, k) < 2.5 for k in keep): continue
                    below = nm((c[0], c[1] - 1, c[2])) or ""
                    if any(k in below for k in ("stair", "candle", "lodestone", "campfire", "wall", "fence")): continue
                    if c in B and not wallside(c): continue                                  # on a way: only tight to a wall
                    cands.append(((c in B, math.dist(c, p)), c))
        best = None
        for _, c in sorted(cands):
            T = {c: 12}; spread(T, collections.deque([c]))                                 # does a cluster here reach the dark cell?
            if max(T.get(p, 0), T.get((p[0], p[1] + 1, p[2]), 0)) >= low: best = (0, c); break
        if not best:
            walk.remove(p); continue
        c = best[1]
        k = 4
        put(c, "candle[candles=%d,lit=true,waterlogged=false]" % k); n += 1
        L[c] = 3 * k
        spread(L, collections.deque([c]))
    left = [p for p in walk if lit(p) < low]
    print(n, "candle clusters in the dark;", len(left), "cells still under", low)


ENTS = []

if __name__ == "__main__":
    import json, os, shutil
    cleanup()
    flame()
    ash()
    B = twoway(FLAME)
    weather(B)
    spots, pieces, thrones, W = layout(B)
    print(len(spots), "altars for", len(ROSTER), "bosses; by tier", collections.Counter(tier(p) for p in spots), "set pieces", {k: v[0] for k, v in pieces.items()})
    stone()
    placed = []
    for (boss, label, souls), p in zip(ROSTER, spots):
        put(p, ALTAR)
        placed.append({"boss": boss, "name": label, "orb": "artifact" if souls < 300 else "heirloom" if souls < 700 else "esoteric", "pos": list(p)})   # souls is only the roster's order and its old orb cut-offs
    sets(pieces, thrones)
    lords = [p for (b, _, _), p in zip(ROSTER, spots) if b in THRONED]
    lords.sort(key=lambda p: abs(p[0] - FLAME[0]))
    build_thrones(lords, *thrones)
    altar_lights(spots, W)
    graves(B)
    bonfire_glow(B)
    cands = candelabras(W, spots + [v[0] for v in pieces.values()])
    dark_candles(B, spots + [v[0] for v in pieces.values()])
    B2 = twoway(FLAME)
    blocked = [c for c in cands if not any((c[0] + dx, c[1], c[2] + dz) in B2 for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)))]
    if blocked: raise SystemExit("candelabras cut off: %s" % blocked)
    lost = [r["name"] for r in placed if not any((r["pos"][0] + dx, r["pos"][1], r["pos"][2] + dz) in B2 for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)))]
    if lost: raise SystemExit("altars no longer reachable: %s" % lost)
    json.dump({"flame": list(FLAME), "shrines": placed}, open(WS + "memory_hall.json", "w"), indent=1)
    save(WS + "memory_hall.nbt")
    if "--install" in __import__("sys").argv[1:] or os.environ.get("HALL_INSTALL"):
        here = os.path.dirname(os.path.abspath(__file__))
        res = os.path.join(here, "..", "..", "src", "main", "resources", "data", "groidcinematics")
        shutil.copy(WS + "memory_hall.nbt", os.path.join(res, "structures", "memory", "hall.nbt"))
        hj = os.path.join(res, "memory", "hall.json")
        d = json.load(open(hj))
        pos = {r["name"]: r["pos"] for r in placed}
        for sh in d["shrines"]:
            if sh["name"] in pos: sh["pos"] = pos[sh["name"]]
        json.dump(d, open(hj, "w"), indent=1, ensure_ascii=False)
        print("installed: hall.nbt and", len(pos), "altar positions in hall.json")
