"""The Sanctum (docs/delve/sanctum.md): the soul slate city of Jaden's Nether Expansion as a delve set. Its own pieces ported as they are (the streets,
the arenas, the crypt, the brazier rooms, the church) and new rooms spliced from them: a piece's walls, stairs and alcoves are cut out and set
together again into rooms the mod does not have, in the mod's own language.

    python tools/make_sanctum_rooms.py [room ...] [--draft DIR] [--keep-going]      (from GroidWorld/; needs DELVE_REFS, the reference extract, with
    Nether Expansion's data under jne/ and the other mods' under wda/, de/)
"""
import argparse, os, sys, zlib

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_port as DP
import room_check as rc
from delve_kit import Palette, Room, check, auto_markers, hop_ups, FACES, INWARD

X = "netherexp:"
BRICK, TILE, CHISEL = X + "soul_slate_bricks", X + "soul_slate_tiles", X + "chiseled_soul_slate_tiles"
PILLAR = (X + "soul_slate_brick_pillar", {"axis": "y"})
TSTAIR, TSLAB, TWALL = X + "soul_slate_tile_stairs", X + "soul_slate_tile_slab", X + "soul_slate_tile_wall"
BSTAIR, BSLAB, BWALL = X + "soul_slate_brick_stairs", X + "soul_slate_brick_slab", X + "soul_slate_brick_wall"
SLATE, PALE, PANEL, GLASS = X + "soul_slate", X + "pale_soul_slate", X + "inscribed_panel", X + "soul_glass"
GRATE, RUST, BONEF, MAGMA = X + "netherite_grate", X + "rusty_netherite_grate", X + "bone_fence", X + "soul_magma_block"
ECTO, IVY, CANDLE = X + "ectoplasm", X + "twisting_ivy", X + "soul_candle"
FOLDER = "sanctum/delve"
JNE = "jne/data/netherexp/structures/"
SAN_ = JNE + "sanctum/"

SAN = Palette(wall=BRICK, floor=TILE, trim=CHISEL, pillar=PILLAR, stairs=TSTAIR, slab=TSLAB, rail=TWALL, bars=BONEF, grate=GRATE, deck=TILE, lamp=GLASS,
              hanging="soul_lantern", chain="chain", door=dict(pillar=PILLAR, lintel=CHISEL, final=TILE, pool="sanctum/delve"),
              markers={"melee": "white_concrete", "ranged": "light_gray_concrete", "skirmisher": "gray_concrete", "brute": "black_concrete",
                       "flyer": "yellow_concrete", "support": "cyan_concrete"})


def clean(n, p, x, y, z):
    """What the delve cannot use from the mod's own pieces: its candle and brazier chests (they run the mod's own wave and loot), a respawn anchor,
    chests (the delve gives the loot), loose redstone."""
    s = n.split(":")[-1]
    if s == "treacherous_candle" or s in ("redstone_block", "wraithing_lesion", "sculk_grinder"): return None
    if s == "brazier_chest": return ("minecraft:soul_campfire", {"lit": "true", "signal_fire": "false", "facing": p.get("facing", "north"), "waterlogged": "false"})
    if s == "respawn_anchor": return ("minecraft:crying_obsidian", {})
    if s in ("chest", "ender_chest"): return ("minecraft:barrel", {"facing": "up", "open": "false"})
    return (n, p)


def seed(name):
    return zlib.crc32(name.encode()) % 100000


def top_box(path, y0=0):
    size, g, _, _, _ = rc.load(os.path.join(DP.REFS, path))
    return (0, y0, 0, size[0] - 1, min(size[1] - 1, max(p[1] for p in g) + 1), size[2] - 1)


def door_in(R, face, along, y, most=16):
    """A delve doorway at floor y, its way in cut until it meets the room's own open floor (a mod's round wall is thick in the middle)."""
    dx, dz = INWARD[face]
    x, z = {"north": (along, 0), "south": (along, R.sz - 1), "west": (0, along), "east": (R.sx - 1, along)}[face]
    d = 2
    while d < most:
        cx, cz = x + dx * d, z + dz * d
        if all(R.is_air(cx, y + k, cz) for k in (1, 2)) and d >= 3: break
        d += 1
    DP.door_through(R, face, along, y, depth=d + 1)


FOUR = [("north", 19, 1), ("south", 19, 1), ("west", 19, 1), ("east", 19, 1)]
# name: path, y0/y1 (the box's heights), doors ((face, along, floor y) in the box's frame; None: the mod's own connectors), main (the start room's way on)
PORTS = {
    # the guardian: the mod's arena with its three gates (45 wide), the bland floor and the pyramid floor
    "sanctum_arena": dict(path=SAN_ + "arena/bland_normal.nbt", outside=True),
    "sanctum_arena_b": dict(path=SAN_ + "arena/pyramid_normal.nbt", outside=True),
    "bland_court": dict(path=SAN_ + "arena/bland_adventure.nbt", outside=True, doors=FOUR),
    "bland_court_b": dict(path=SAN_ + "arena/bland_apocalypse.nbt", outside=True, doors=FOUR),
    "pyramid_court": dict(path=SAN_ + "arena/pyramid_adventure.nbt", outside=True, doors=FOUR),
    "pyramid_court_b": dict(path=SAN_ + "arena/pyramid_apocalypse.nbt", outside=True, doors=FOUR),
    "sinkhole_court": dict(path=SAN_ + "arena/sinkhole_adventure.nbt", outside=True, doors=FOUR),
    "sinkhole_court_b": dict(path=SAN_ + "arena/sinkhole_apocalypse.nbt", outside=True, doors=FOUR),
    # the same arenas under the mod's burning ceiling (soul fire on magma, seen through a grate): not a floor
    "burning_bland": dict(path=SAN_ + "arena/bland_treacherous.nbt", outside=True, burning=True, doors=FOUR[:2]),
    "burning_pyramid": dict(path=SAN_ + "arena/pyramid_treacherous.nbt", outside=True, burning=True, doors=FOUR[2:]),
    "burning_sinkhole": dict(path=SAN_ + "arena/sinkhole_treacherous.nbt", outside=True, burning=True, doors=[FOUR[0], FOUR[3]]),
    "arena_undercroft": dict(path=SAN_ + "arena/arena_basement.nbt", outside=True, doors=[("north", 19, 4), ("south", 19, 5)]),
    "sanctum_gate": dict(path=SAN_ + "street/street_cross_start.nbt", y0=9, head=5, main="south", fix=lambda R: cross_stairs(R)),
    "street_cross": dict(path=SAN_ + "street/street_cross.nbt", y0=9, head=5, fix=lambda R: cross_stairs(R)),
    "street_straight": dict(path=SAN_ + "street/street_straight.nbt", y0=9, head=5, fix=lambda R: straight_stairs(R)),
    "street_turn": dict(path=SAN_ + "street/street_turn.nbt", y0=9, head=5, fix=lambda R: turn_stairs(R)),
    "church": dict(path=SAN_ + "church_center.nbt", y1=40),
    "chapel": dict(path=JNE + "chapel.nbt", doors=[("south", 7, 1)]),
    "wart_room": dict(path=SAN_ + "crypt/wart_room.nbt"),
    "breaker_room": dict(path=SAN_ + "crypt/breaker_room.nbt", quiet=True),
    "brazier_stair": dict(path=SAN_ + "brazier_chests/staircase.nbt", quiet=True),
    "brazier_window": dict(path=SAN_ + "brazier_chests/window.nbt", quiet=True),
    "brazier_cellar": dict(path=SAN_ + "brazier_chests/window_basement.nbt", quiet=True),
    "brazier_vault": dict(path=SAN_ + "brazier_chests/bland.nbt", quiet=True),
    "brazier_hideout": dict(path=SAN_ + "brazier_chests/bland_secret.nbt", quiet=True),
    "crypt_tunnel": dict(path=SAN_ + "crypt/tunnel_straight.nbt", passage=True, doors=[("north", 3, 0), ("south", 3, 0)]),
    "crypt_turn": dict(path=SAN_ + "crypt/tunnel_turn.nbt", passage=True, doors=[("north", 3, 0), ("east", 3, 0)]),
    "crypt_cross": dict(path=SAN_ + "crypt/tunnel_cross.nbt", passage=True, doors=[("north", 4, 0), ("south", 4, 0), ("west", 4, 0), ("east", 4, 0)]),
    "crypt_stair": dict(path=SAN_ + "crypt/crypt_staircase.nbt", passage=True, doors=[("south", 3, 0), ("west", 3, 18)]),
}


def own_doors(p, near=1, gap=6):
    """The mod's connectors on the box's faces as doorways. They sit at foot height, the delve's doorway names the floor block under them."""
    R, out = p.room, []
    for (x, y, z, f) in p.src_jigsaws:
        off = {"north": z, "south": R.sz - 1 - z, "west": x, "east": R.sx - 1 - x}.get(f)
        if off is None or off > near: continue
        a = x if f in ("north", "south") else z
        if any(g == f and abs(b - a) < gap for g, b, _ in out): continue
        out.append((f, a, y - 1))
    return out


def fill_outside(R):
    """A round building in a square box: the ground and air outside its wall become solid, flooding in from the box's corners."""
    todo = [(x, y, z) for y in range(R.sy) for x in (1, R.sx - 2) for z in (1, R.sz - 2) if R.is_air(x, y, z)]
    seen = set(todo)
    while todo:
        x, y, z = todo.pop()
        R.set(x, y, z, BRICK)
        for q in ((x + 1, y, z), (x - 1, y, z), (x, y + 1, z), (x, y - 1, z), (x, y, z + 1), (x, y, z - 1)):
            if q not in seen and R.inside(*q) and R.is_air(*q) and 0 < q[0] < R.sx - 1 and 0 < q[2] < R.sz - 1 and 0 < q[1] < R.sy - 1:
                seen.add(q); todo.append(q)
    return len(seen)


def cap_burning(R):
    """The mod's burning ceiling is seen from below: everything over its fire is solid, so its top is not a floor."""
    cols = {(x, z): y for (x, y, z), (n, _) in R.b.items() if n.endswith(("soul_magma_block", "soul_fire")) and y > 8}
    for (x, z), y in cols.items():
        top = max(yy for (xx, yy, zz), (n, _) in R.b.items() if xx == x and zz == z and n.endswith(("soul_magma_block", "soul_fire")))
        for yy in range(top + 1, R.sy):
            if R.is_air(x, yy, z): R.set(x, yy, z, BRICK)


def force_steps(R, rounds=12):
    """The mod's low rims and benches (a block over the floor, reached by a jump): their blocks become bottom slabs, a half step up, the same line."""
    for _ in range(rounds):
        inner, seen, _, _, w = R.walk()
        hops = hop_ups(R, w, seen, inner)
        if not hops: return
        todo, got = [hops[0]], {hops[0]}
        while todo:
            x, y, z = todo.pop()
            for q in ((x + 1, y, z), (x - 1, y, z), (x, y, z + 1), (x, y, z - 1)):
                if q in inner and q not in seen and q not in got: got.add(q); todo.append(q)
        for (x, y, z) in got: R.set(x, y - 1, z, TSLAB, type="bottom")

def ported(name):
    sp = PORTS[name]
    path = sp["path"]
    box = list(top_box(path, sp.get("y0", 0)))
    if "y1" in sp: box[4] = min(box[4], sp["y1"])
    box[4] += sp.get("head", 0)
    p = DP.Port(path, seed(name), SAN, remap=clean, box=tuple(box))
    R = p.room
    if sp.get("burning"): cap_burning(R)
    p.seal(BRICK)
    if sp.get("outside"): fill_outside(R)
    doors = sp.get("doors") or own_doors(p)
    if not doors: raise SystemExit(f"{name}: no doorway")
    for d in doors:
        if sp.get("passage"): DP.door_through(R, *d)
        else: door_in(R, *d)
    if sp.get("main"):
        d = next(d for d in doors if d[0] == sp["main"])
        R.door(sp["main"], d[1], d[2], main=True)
    if sp.get("fix"): sp["fix"](R)
    force_steps(R)
    DP.finish(R, name)
    return R

# ---- the streets' roofs: the mod's players reached them by jumping; here an open stair climbs the street wall -----------------------------------
def cross_stairs(R):
    R.flight(6, 8, "north", 1, 9, width=2, name=TSTAIR)
    R.flight(14, 12, "south", 1, 9, width=2, name=TSTAIR)
    bridge(R, 8, 3, 12, 5, 9); bridge(R, 8, 15, 12, 17, 9)


def straight_stairs(R, z0=0):
    R.flight(6, z0 + 15, "north", 1, 16, width=2, name=TSTAIR)
    R.flight(14, z0 + 1, "south", 1, 16, width=2, name=TSTAIR)


def turn_stairs(R):
    R.flight(13, 18, "north", 1, 9, width=2, name=TSTAIR)
    R.flight(6, 8, "north", 1, 9, width=2, name=TSTAIR)


# ---- splicing: a box of one of the mod's pieces set into a new room --------------------------------------------------------------------------
_cache = {}


def load(path):
    if path not in _cache: _cache[path] = rc.load(os.path.join(DP.REFS, path))
    return _cache[path]


def splice(R, path, at, box=None, rot=0, air=True, remap=clean):
    """The MCP's copy_region as a part: the box of {path} (all of it by default) with its lowest corner at {at}, turned {rot} quarters clockwise.
    {air}: its empty cells clear the room too (a whole piece); otherwise only its blocks are set (a statue on a wall)."""
    size, g, props, _, _ = load(path)
    x0, y0, z0, x1, y1, z1 = box or (0, 0, 0, size[0] - 1, size[1] - 1, size[2] - 1)
    w, d = x1 - x0 + 1, z1 - z0 + 1
    ax, ay, az = at
    for x in range(x0, x1 + 1):
        for y in range(y0, y1 + 1):
            for z in range(z0, z1 + 1):
                tx, tz = DP._rot(x - x0, z - z0, w, d, rot)
                q = (ax + tx, ay + y - y0, az + tz)
                if not R.inside(*q): continue
                n = g.get((x, y, z))
                short = n.split(":")[-1] if n else ""
                if n is None or short in DP.DROP or short in DP.MARKER_CONCRETE:
                    if air: R.b.pop(q, None); R.nbt.pop(q, None)
                    continue
                out = remap(n, dict(props.get((x, y, z), {})), *q)
                if out is None:
                    if air: R.b.pop(q, None)
                    continue
                n, pr = out
                if rot % 4: pr = DP._rot_props(pr, rot)
                R.b[q] = (DP.full(n), {k: str(v).lower() for k, v in pr.items()})


def new(name, sx, sy, sz, shell=True):
    R = Room(sx, sy, sz, seed(name), 0, SAN)
    if shell: R.shell()
    return R


def lid(R, y=None):
    y = R.sy - 1 if y is None else y
    for x in range(R.sx):
        for z in range(R.sz): R.set(x, y, z, BRICK)


def bridge(R, x0, z0, x1, z1, y):
    """A deck across a street, its ends' parapets opened."""
    xa, xb, za, zb = min(x0, x1), max(x0, x1), min(z0, z1), max(z0, z1)
    R.balcony(xa, za, xb, zb, y, deck=TILE, posts=0)
    along_x = xb - xa >= zb - za
    for x in range(xa - (1 if along_x else 0), xb + (2 if along_x else 1)):
        for z in range(za - (0 if along_x else 1), zb + (1 if along_x else 2)):
            for yy in (y + 1, y + 2):
                if not (xa <= x <= xb and za <= z <= zb) and R.inside(x, yy, z): R.air(x, yy, z)


def floor_y(R, x, z, top=None):
    for y in range((top if top is not None else R.sy - 2), 0, -1):
        if R.is_air(x, y + 1, z) and not R.is_air(x, y, z): return y
    return None


GARGOYLES = ("ghoul", "ossified", "phase", "trample", "wretched")


def statue(R, i, x, y, z, rot):
    """One of the mod's five crypt statues (its candles with it) set in a niche: {rot} 1 for a north wall, 3 for a south wall, 0 east wall, 2 west wall."""
    splice(R, SAN_ + f"crypt/statue_{GARGOYLES[i % 5]}.nbt", (x, y, z), rot=rot, air=False)


# ---- rooms spliced from the mod's own pieces ------------------------------------------------------------------------------------------------
def wart_cloister(v=0):
    """Four of the mod's wart rooms sharing walls: a cloister whose four mounds are seen through each other's arches."""
    R = new("wart_cloister", 33, 14, 33, shell=False)
    for x, z in ((0, 0), (16, 0), (0, 16), (16, 16)): splice(R, SAN_ + "crypt/wart_room.nbt", (x, 0, z))
    R.door("north", 8, 0); R.door("south", 24, 0); R.door("west", 24, 0); R.door("east", 8, 0)
    return R


def long_street(v=0):
    """Three lengths of the mod's street end to end: 49 long, its walls 15 high, a stair up each side to the roof walks, a way on from the roof."""
    R = new("long_street", 21, 26, 49, shell=False)
    p = SAN_ + "street/street_straight.nbt"
    for k in range(3): splice(R, p, (0, 0, k * 16), box=(0, 9, 0, 20, 29, 16))
    lid(R)
    for z in (0, 48):
        for x in range(21):
            for y in range(R.sy):
                if R.is_air(x, y, z) and not (8 <= x <= 12 and y <= 6): R.set(x, y, z, BRICK)
    for x in (0, 20):
        for z in range(49):
            for y in range(R.sy):
                if R.is_air(x, y, z): R.set(x, y, z, BRICK)
    straight_stairs(R, 0); straight_stairs(R, 32)
    R.door("north", 10, 1); R.door("south", 10, 1); R.door("east", 24, 16)
    return R


def quarter(v=0):
    """Four of the mod's crossroads: a block of the city, streets at the bottom, roofs joined by bridges over them, a gazebo on the middle roof."""
    R = new("sanctum_quarter", 41, 18, 41, shell=False)
    p = SAN_ + "street/street_cross.nbt"
    for x, z in ((0, 0), (20, 0), (0, 20), (20, 20)): splice(R, p, (x, 0, z), box=(0, 9, 0, 20, 21, 20))
    lid(R)
    for x in range(41):
        for z in range(41):
            if x in (0, 40) or z in (0, 40):
                for y in range(R.sy):
                    if R.is_air(x, y, z): R.set(x, y, z, BRICK)
    R.flight(6, 8, "north", 1, 9, width=2, name=TSTAIR)
    R.flight(34, 32, "south", 1, 9, width=2, name=TSTAIR)
    for x0, z0, x1, z1 in ((8, 3, 12, 5), (28, 3, 32, 5), (8, 35, 12, 37), (28, 35, 32, 37), (3, 8, 5, 12), (3, 28, 5, 32), (35, 8, 37, 12), (35, 28, 37, 32),
                           (8, 19, 12, 21), (28, 19, 32, 21), (19, 8, 21, 12), (19, 28, 21, 32)):
        bridge(R, x0, z0, x1, z1, 9)
    splice(R, SAN_ + "street/horned_gazebo.nbt", (19, 10, 18), air=False)
    for x, z in ((10, 4), (30, 36), (4, 30), (36, 10), (10, 20), (30, 20), (20, 10), (20, 30)): R.hang(x, 8, z, 2)
    for x, z in ((10, 10), (30, 10), (10, 30), (30, 30)): R.hang(x, 13, z, 6)
    R.door("north", 10, 1); R.door("south", 30, 1); R.door("west", 30, 1); R.door("east", 10, 1)
    return R


def ossuary_cross(v=0):
    """The crypt's tunnels round a sunken ossuary: four crossings and four straights, each straight's inner wall broken through to a gallery round the pit."""
    R = new("ossuary_cross", 37, 14, 37)
    Y = 6
    for x, z in ((0, 0), (28, 0), (0, 28), (28, 28)): splice(R, SAN_ + "crypt/tunnel_cross.nbt", (x, Y, z))
    for x in (1, 29): splice(R, SAN_ + "crypt/tunnel_straight.nbt", (x, Y, 9))
    for z in (1, 29): splice(R, SAN_ + "crypt/tunnel_straight.nbt", (9, Y, z), rot=1)
    R.carve(11, 1, 11, 25, 12, 25)
    R.floor(11, 11, 25, 25, 0, TILE)
    R.floor(14, 14, 22, 22, 0, X + "stacked_bones")
    for x in range(11, 26):
        for z in range(11, 26):
            if x in (11, 12, 24, 25) or z in (11, 12, 24, 25): R.set(x, 6, z, GRATE)
    R.railing(11, 11, 25, 25, 7)
    for x in range(13, 24):
        for z in range(13, 24):
            pass
    for a in (18,):
        for s in (-1, 0, 1):                                                                       # the four breaks from tunnel to gallery
            for y in (7, 8, 9):
                for d in range(8, 11):
                    R.air(d, y, a + s); R.air(36 - d, y, a + s); R.air(a + s, y, d); R.air(a + s, y, 36 - d)
            for d in range(8, 11):
                R.set(d, 6, a + s, TILE); R.set(36 - d, 6, a + s, TILE); R.set(a + s, 6, d, TILE); R.set(a + s, 6, 36 - d, TILE)
    R.flight(13, 19, "south", 0, 6, width=1, name=TSTAIR) if False else None
    # down from the gallery: two flights against the pit's walls
    for k in range(6):
        R.set(13 + k, 6 - k, 13, TSTAIR, facing="west", half="bottom")
        R.set(23 - k, 6 - k, 23, TSTAIR, facing="east", half="bottom")
        for yy in range(1, 6 - k): R.set(13 + k, yy, 13, BRICK); R.set(23 - k, yy, 23, BRICK)
    for x in range(13, 15): R.air(x, 7, 13)
    for x in range(22, 24): R.air(x, 7, 23)
    for x in range(13, 20): R.set(x, 7, 13, "air") if R.get(x, 7, 13).endswith("wall") else None
    # the dead: bone heaps either side of a candle, the statues watching from the corners
    for x, z in ((16, 18), (20, 18), (18, 16), (18, 20)):
        R.set(x, 1, z, X + "stacked_bones"); R.set(x, 2, z, X + "soul_skeleton_skull_candle")
    for x, z in ((12, 16), (24, 20)):
        R.set(x, 1, z, X + "ghoul_gargoyle_statue"); R.set(x, 2, z, BRICK) if False else None
    R.hang(18, 12, 18, 5)
    R.door("north", 4, Y); R.door("south", 32, Y); R.door("east", 4, Y); R.door("west", 32, Y)
    return R


def well_of_souls(v=0):
    """A vertical room: the mod's crypt well at the bottom of a shaft, a square stair three flights up its walls to a gallery of inscribed panels."""
    import delve_parts as DPT
    R = new("well_of_souls", 23, 30, 23)
    R.carve(3, 2, 3, 19, 28, 19)
    R.floor(3, 3, 19, 19, 1, TILE)
    top = DPT.spiral(R, 3, 3, 19, 19, 1, 9, 8, 8, TSTAIR, TILE, BRICK, rail=TWALL)
    splice(R, SAN_ + "crypt/crypt_well.nbt", (8, 2, 8), air=False)
    for y in range(2, 26, 6):
        for k in (6, 11, 16):
            R.set(k, y + 2, 2, GLASS); R.set(k, y + 2, 20, GLASS); R.set(2, y + 2, k, GLASS); R.set(20, y + 2, k, GLASS)
    for x in range(3, 20):
        R.set(x, 28, 2, PANEL); R.set(x, 28, 20, PANEL)
    R.hang(11, 28, 11, 12)
    door_in(R, "south", 11, 1); door_in(R, "north", 11, top)
    return R


def gargoyle_gallery(v=0):
    """A long hall of the mod's crypt statues in niches between pillars, walks over the aisles, soul glass lancets in the wall behind them."""
    R = new("gargoyle_gallery", 39, 16, 19)
    R.carve(2, 2, 2, 36, 13, 16)
    R.floor(2, 2, 36, 16, 1, TILE)
    R.floor(2, 8, 36, 10, 1, CHISEL)
    for i, x in enumerate(range(5, 34, 6)):
        statue(R, i, x + 2, 1, 0, 1)
        statue(R, i + 2, x + 2, 1, 17, 3)
        for z in (5, 13):
            R.column(x, z, 2, 7, PILLAR)
    R.balcony(2, 2, 36, 5, 8, deck=TILE, posts=0, rail=True, gaps=[(x, 5) for x in range(5, 12)])
    R.balcony(2, 13, 36, 16, 8, deck=TILE, posts=0, rail=True, gaps=[(x, 13) for x in range(27, 34)])
    R.balcony(18, 5, 20, 13, 8, deck=GRATE, posts=0)
    for x in range(18, 21):
        for z in (5, 13): R.air(x, 9, z)
    R.flight(12, 6, "west", 1, 8, width=1, name=TSTAIR)
    R.flight(26, 12, "east", 1, 8, width=1, name=TSTAIR)
    for x in range(5, 34, 6):
        for y in (10, 11, 12):
            R.set(x + 3, y, 1, GLASS); R.set(x + 3, y, 17, GLASS)
    for x in (9, 19, 29): R.hang(x, 13, 9, 3)
    R.door("west", 9, 1); R.door("east", 9, 1); R.door("south", 19, 8)
    return R


def cipher_archive(v=0):
    """The mod's ciphers as a place: walls of inscribed panel, shelves on two walks round a reading floor, one panel lit on the lectern's wall."""
    R = new("cipher_archive", 27, 19, 27)
    R.carve(2, 2, 2, 24, 16, 24)
    R.floor(2, 2, 24, 24, 1, TILE)
    for y in (7, 12):
        for x in range(2, 25):
            for z in range(2, 25):
                if x <= 4 or x >= 22 or z <= 4 or z >= 22: R.set(x, y, z, TILE)
        R.railing(5, 5, 21, 21, y + 1) if False else None
        for x in range(5, 22):
            if x not in (12, 13, 14): R.set(x, y + 1, 4, TWALL); R.set(x, y + 1, 22, TWALL); R.set(4, y + 1, x, TWALL); R.set(22, y + 1, x, TWALL)
    for k in (4, 22):
        R.column(k, 4, 2, 6, PILLAR); R.column(k, 22, 2, 6, PILLAR)
    # flights: floor to the first walk up the west side, first to second up the east
    R.flight(5, 12, "north", 1, 7, width=2, name=TSTAIR)
    R.flight(20, 15, "south", 7, 12, width=2, name=TSTAIR)
    for x, z in ((5, 7), (6, 7)): R.air(x, 8, z) if R.get(x, 8, z).endswith("wall") else None
    # shelves against the walls of each walk, inscribed panel above them
    for y0 in (2, 8, 13):
        for k in range(3, 24):
            if k in (12, 13, 14): continue
            for y in (y0, y0 + 1):
                R.set(k, y, 2, "bookshelf"); R.set(k, y, 24, "bookshelf"); R.set(2, y, k, "bookshelf"); R.set(24, y, k, "bookshelf")
    for x in range(1, 26):
        for y in (5, 6, 10, 11, 15, 16):
            for z in (1, 25):
                R.set(x, y, z, PANEL); R.set(z, y, x, PANEL)
    # the reading floor: a dais, a lectern, the mod's cipher set out in the floor
    R.platform(10, 10, 16, 16, 2, top=CHISEL, rail=False)
    for x in range(10, 17):
        R.set(x, 2, 9, TSTAIR, facing="south", half="bottom"); R.set(x, 2, 17, TSTAIR, facing="north", half="bottom")
    for z in range(10, 17):
        R.set(9, 2, z, TSTAIR, facing="east", half="bottom"); R.set(17, 2, z, TSTAIR, facing="west", half="bottom")
    R.set(13, 3, 13, "lectern", facing="south")
    for x, z in ((10, 10), (16, 10), (10, 16), (16, 16)): R.set(x, 3, z, X + "soul_skeleton_skull_candle")
    R.hang(13, 16, 13, 6)
    R.door("south", 13, 1); R.door("north", 13, 7); R.door("west", 13, 12)
    return R


def soul_forge(v=0):
    """What fed the braziers: a magma channel under grate bridges, the mod's roof braziers on the floor as hearths, a forge wall, a walk over it all."""
    R = new("soul_forge", 35, 19, 29)
    R.carve(2, 2, 2, 32, 15, 26)
    R.floor(2, 2, 32, 26, 1, TILE)
    R.floor(7, 12, 27, 16, 0, MAGMA)
    for x in range(7, 28):
        for z in range(12, 17):
            R.air(x, 1, z); R.set(x, 0, z, MAGMA)
            if (x + z) % 3 == 0: R.set(x, 1, z, "soul_fire")
    for x0 in (11, 22):
        for x in range(x0, x0 + 3):
            for z in range(12, 17): R.set(x, 1, z, GRATE)
    for x, z in ((4, 4), (26, 4), (4, 20), (26, 20)):
        splice(R, SAN_ + "street/roof_brazier.nbt", (x, 2, z), air=False)
    # the forge wall: furnaces in the north wall either side of a chimney, an anvil at the end of the line
    for x in range(10, 25):
        if x in (16, 17, 18): continue
        R.set(x, 2, 2, "blast_furnace" if x % 3 == 0 else "furnace", facing="south")
        R.set(x, 3, 2, BSLAB, type="bottom")
    for x in (16, 17, 18):
        for y in range(2, 15): R.set(x, y, 2, MAGMA if y == 2 else X + "cracked_soul_slate_bricks")
    R.set(13, 2, 5, "anvil", facing="east")
    # the walk: over the south side, 8 up, a flight at each end
    R.balcony(2, 22, 32, 26, 8, deck=GRATE, posts=5)
    R.flight(11, 21, "west", 1, 8, width=1, name=TSTAIR)
    for x in range(4, 8): R.air(x, 9, 22)
    R.flight(23, 21, "east", 1, 8, width=1, name=TSTAIR)
    for x in range(27, 31): R.air(x, 9, 22)
    R.door("west", 8, 1); R.door("east", 8, 1); R.door("south", 17, 8)
    return R


def brazier_bastion(v=0):
    """The mod's roof forts on towers in a walled court: four towers joined by bridges 8 up, a fort on each, the secret one in the middle."""
    R = new("brazier_bastion", 41, 21, 41)
    R.carve(2, 2, 2, 38, 18, 38)
    R.floor(2, 2, 38, 38, 1, TILE)
    fort = SAN_ + "street/roof_brazier_fort.nbt"
    T = 9
    for x0, z0 in ((4, 4), (28, 4), (4, 28), (28, 28)):
        R.fill(x0, 2, z0, x0 + 8, T, z0 + 8, BRICK)
        R.floor(x0, z0, x0 + 8, z0 + 8, T, CHISEL)
        splice(R, fort, (x0 + 1, T + 1, z0 + 1), air=False)
    splice(R, SAN_ + "street/roof_brazier_fort_secret.nbt", (17, 2, 17), air=False)
    for x0, z0, x1, z1 in ((13, 7, 27, 9), (13, 31, 27, 33), (7, 13, 9, 27), (31, 13, 33, 27)):
        R.balcony(x0, z0, x1, z1, T, deck=TILE, posts=7)
    # up: a flight along the inner face of two towers
    R.flight(13, 12, "west", 1, T, width=2, name=TSTAIR) if False else None
    R.flight(13 + 8 - 1, 13, "west", 1, T, width=2, name=TSTAIR)
    R.flight(27 - 8 + 1, 27, "east", 1, T, width=2, name=TSTAIR)
    R.door("north", 20, 1); R.door("south", 20, 1); R.door("east", 20, 1); R.door("west", 20, 1)
    return R


def sunken_undercroft(v=0):
    """The mod's sinkhole arena on its own basement, which is how it was built to stand: the two storeys joined by a ladder down the sink's throat."""
    R = new("sunken_undercroft", 39, 26, 39, shell=False)
    splice(R, SAN_ + "arena/arena_basement.nbt", (0, 0, 0))
    splice(R, SAN_ + "arena/sinkhole_adventure.nbt", (0, 11, 0))
    lid(R)
    for x in range(39):
        for z in range(39):
            if x in (0, 38) or z in (0, 38):
                for y in range(R.sy):
                    if R.is_air(x, y, z): R.set(x, y, z, BRICK)
    fill_outside(R)
    door_in(R, "north", 19, 12); door_in(R, "south", 19, 5)
    return R


def anchor_shrine(v=0):
    """The crypt's dead anchor (a respawn anchor gone to crying obsidian) in a shrine of its own."""
    R = new("anchor_shrine", 15, 12, 15)
    R.carve(2, 2, 2, 12, 9, 12)
    R.floor(2, 2, 12, 12, 1, TILE)
    splice(R, SAN_ + "crypt/respawn_anchor.nbt", (5, 2, 5), air=False)
    for x, z in ((3, 3), (11, 3), (3, 11), (11, 11)):
        R.set(x, 2, z, BRICK); R.set(x, 3, z, CANDLE, candles=3, lit="true")
    R.door("south", 7, 1)
    return R


def treacherous_ring(v=0):
    """The boss room: the mod's arena grown to 75 across. A floor round a pyramid over a burning moat, a walk 12 up behind the pillars, its burning ceiling over the middle."""
    import make_boss_arenas as BA
    S, M, H = 75, 37, 31
    R = new("boss_arena", S, H, S)
    BA.cyl(R, M, M, 34, 2, 25)
    BA.disc(R, M, M, 0, 34, 1, TILE)
    BA.disc(R, M, M, 24, 25, 1, CHISEL)
    # the moat and the four causeways
    for x in range(S):
        for z in range(S):
            d = BA.dist(x, z, M, M)
            if 11 <= d <= 15 and min(abs(x - M), abs(z - M)) > 2:
                R.air(x, 1, z); R.set(x, 0, z, MAGMA)
                if (x + z) % 4 == 0: R.set(x, 1, z, "soul_fire")
    # the pyramid: three tiers, a flight up each side
    for tier, half in enumerate((9, 6, 3)):
        y = 2 + tier * 2
        R.fill(M - half, 2, M - half, M + half, y + 1, M + half, BRICK)
        R.floor(M - half, M - half, M + half, M + half, y + 1, CHISEL if tier == 2 else TILE)
    for f, (dx, dz) in (("north", (0, 1)), ("south", (0, -1)), ("west", (1, 0)), ("east", (-1, 0))):
        rx, rz = abs(dz), abs(dx)
        for k in range(6):
            half = 9 - k + 1 if False else None
        for tier, (half, y0) in enumerate(((9, 1), (6, 3), (3, 5))):
            for k in range(2):
                sx, sz = M - dx * (half + 1 - k + 0), M - dz * (half + 1 - k + 0)
                for w in (-1, 0, 1):
                    R.set(sx + rx * w, y0 + 1 + k, sz + rz * w, TSTAIR, facing=f if False else {"north": "south", "south": "north", "west": "east", "east": "west"}[f], half="bottom")
                    for yy in (y0 + 2 + k, y0 + 3 + k): R.air(sx + rx * w, yy, sz + rz * w)
    for x, z in ((M - 2, M - 2), (M + 2, M - 2), (M - 2, M + 2), (M + 2, M + 2)):
        R.set(x, 8, z, X + "soul_skeleton_skull_candle")
    # the gallery on its pillars, with flights rising along the wall
    gy = 13
    BA.disc(R, M, M, 29, 34, gy, TILE)
    for x in range(S):
        for z in range(S):
            d = BA.dist(x, z, M, M)
            if 28.5 <= d < 29.6 and (x + z) % 2 == 0 and R.get(x, gy, z) == DP.full(TILE): R.set(x, gy + 1, z, TWALL)
    for a in range(0, 360, 30):
        import math
        px, pz = round(M + 27 * math.cos(math.radians(a + 15))), round(M + 27 * math.sin(math.radians(a + 15)))
        for dx in (0, 1):
            for dz in (0, 1):
                R.column(px + dx, pz + dz, 2, 25, PILLAR)
        wx, wz = round(M + 35 * math.cos(math.radians(a))), round(M + 35 * math.sin(math.radians(a)))
        for y in range(15, 22): R.set(wx, y, wz, GLASS)
    for x0, z0, f, c in ((M - 9, M - 27, "west", None), (M + 9, M + 27, "east", None), ):
        R.flight(x0, z0, f, 1, gy, width=3, name=TSTAIR)
        for k in range(1, gy):
            pass
    R.flight(M - 27, M + 9, "south", 1, gy, width=3, name=TSTAIR)
    R.flight(M + 27, M - 9, "north", 1, gy, width=3, name=TSTAIR)
    # the burning ceiling, seen through grate
    for x in range(S):
        for z in range(S):
            d = BA.dist(x, z, M, M)
            if d < 22:
                R.set(x, 26, z, GRATE); R.air(x, 27, z)
                if (x + z) % 2 == 0: R.set(x, 27, z, "soul_fire")
                R.set(x, 26 + 0, z, GRATE)
                R.set(x, 28, z, MAGMA) if False else None
    for x in range(S):
        for z in range(S):
            if BA.dist(x, z, M, M) < 22: R.set(x, 28, z, BRICK)
    # cover: the mod's statues on plinths in the ring, a brazier fort at each diagonal
    for a in (45, 135, 225, 315):
        import math
        fx, fz = round(M + 20 * math.cos(math.radians(a))), round(M + 20 * math.sin(math.radians(a)))
        splice(R, SAN_ + "street/roof_brazier_fort.nbt", (fx - 3, 2, fz - 3), air=False)
    BA.tunnel(R, M, 34)
    return R


# ---- rooms ported from the reference mods, in soul slate ---------------------------------------------------------------------------------------
def soulify(n, p, x, y, z):
    """Another mod's room in the Sanctum's own block: masonry to soul slate, its timber to dark slate, its white to pale slate, lights to soul light,
    its water to ectoplasm, its plants and structure gel gone. Props stay."""
    s = n.split(":")[-1]
    if s.endswith("_gel") or "gel" in n.split(":")[0]: return None
    if s in ("cobweb", "vine", "fern", "grass", "tall_grass", "seagrass", "kelp", "kelp_plant", "dead_bush", "moss_carpet", "lily_pad") or s.endswith(("_leaves", "_sapling", "_door", "_banner", "_wall_banner", "_button", "_pressure_plate")): return None
    if s in ("chest", "trapped_chest", "ender_chest"): return ("minecraft:barrel", {"facing": "up", "open": "false"})
    if s == "water": return None
    if s in ("torch", "lantern", "campfire", "wall_torch", "fire"):
        return ("minecraft:" + {"torch": "soul_torch", "wall_torch": "soul_wall_torch", "lantern": "soul_lantern", "campfire": "soul_campfire", "fire": "soul_fire"}[s], p)
    if s in ("glowstone", "shroomlight", "sea_lantern", "redstone_lamp", "ochre_froglight", "pearlescent_froglight", "verdant_froglight"): return (GLASS, {})
    if s.endswith("_stairs"): return (BSTAIR if any(k in s for k in ("stone", "brick", "deepslate", "tuff", "blackstone", "andesite", "diorite", "granite", "sand", "quartz", "cobble")) else X + "soul_slate_stairs", p)
    if s.endswith("_slab"): return (BSLAB if any(k in s for k in ("stone", "brick", "deepslate", "tuff", "blackstone", "andesite", "diorite", "granite", "sand", "quartz", "cobble")) else X + "soul_slate_slab", p)
    if s.endswith("_wall") and "sign" not in s and "torch" not in s: return (BWALL, p)
    if s.endswith("_fence"): return (BONEF, p)
    if s.endswith(("_planks", "_wood", "_log", "_hyphae", "_stem")) or s == "packed_mud": return (SLATE, {})
    if any(k in s for k in ("white", "calcite", "quartz", "smooth_stone", "bone_block")) and not s.endswith(("carpet", "bed")): return (PALE, {})
    if s.endswith(("_pillar",)) or s.startswith("chiseled_"): return (CHISEL if s.startswith("chiseled_") else PILLAR[0], {"axis": p.get("axis", "y")} if s.endswith("_pillar") else {})
    if any(k in s for k in ("stone", "brick", "deepslate", "tuff", "cobble", "andesite", "diorite", "granite", "terracotta", "concrete", "dirt", "gravel", "clay", "mud", "sandstone", "moss_block", "prismarine")):
        if s == "redstone_block" or s.endswith("_ore"): return None
        return (BRICK if (x + y * 3 + z) % 5 else TILE, {})
    return (n, p)


DE = "de/data/dungeons_enhanced/structures/"
WD = "wda/data/dungeons_arise/structures/"
REF_PORTS = {
    "pillared_crypt": dict(path=DE + "deep_crypt/root.nbt", two=True),
    "tomb_hall": dict(path=DE + "deep_crypt/tombs.nbt", two=True),
    "relic_store": dict(path=DE + "deep_crypt/treasure.nbt", quiet=True),
    "soul_brewery": dict(path=DE + "monster_maze/brewery.nbt"),
    "warren": dict(path=DE + "ice_pit/var3.nbt", doors=[("north", 21, 1), ("south", 21, 1), ("west", 21, 1), ("east", 21, 1)]),
    "dormitory": dict(path=WD + "infested_temple/infested_temple_level_0.nbt", doors=[("north", 19, 0), ("south", 19, 0)], two=True),
    "refectory": dict(path=WD + "infested_temple/infested_temple_level_2.nbt", doors=[("west", 19, 0), ("east", 19, 0)], two=True),
}


def ref_ported(name):
    sp = REF_PORTS[name]
    box = top_box(sp["path"])
    p = DP.Port(sp["path"], seed(name), SAN, remap=soulify, box=box)
    R = p.room
    p.seal(BRICK)
    doors = sp.get("doors") or DP.second_door(p, p.doorways_from_jigsaws())
    for d in doors: door_in(R, *d)
    force_steps(R)
    DP.finish(R, name)
    return R


BUILT = {"wart_cloister": wart_cloister, "long_street": long_street, "sanctum_quarter": quarter, "ossuary_cross": ossuary_cross, "well_of_souls": well_of_souls,
         "gargoyle_gallery": gargoyle_gallery, "cipher_archive": cipher_archive, "soul_forge": soul_forge, "brazier_bastion": brazier_bastion,
         "sunken_undercroft": sunken_undercroft, "anchor_shrine": anchor_shrine, "boss_arena": treacherous_ring}
BUILT_CHECK = {"boss_arena": dict(max_open=1.0, min_reach=0.8, show=("flat",)), "anchor_shrine": dict(show=("flat", "quiet")), "wart_cloister": dict(show=("flat",))}


def make(name, draft=None):
    import make_frozen_rooms as F
    if name in BUILT:
        R = BUILT[name](0); sp = {}
        chk = {"max_open": 0.4, **BUILT_CHECK.get(name, {})}
        force_steps(R)
    elif name in REF_PORTS:
        R = ref_ported(name); sp = REF_PORTS[name]
        chk = dict(max_open=0.4)
    else:
        R = ported(name); sp = PORTS[name]
        chk = dict(max_open=0.4, **sp.get("check", {}))
    if sp.get("passage") or sp.get("quiet"): chk["show"] = ("flat", "quiet")
    if sp.get("two"): chk["show"] = ("flat",)
    if os.environ.get("LOOSE"): chk["min_reach"] = 0.0
    F.connect(R)
    if not (sp.get("passage") or sp.get("quiet")): auto_markers(R)
    check(R, name, **chk)
    R.write(FOLDER, name, path=os.path.join(draft, name + ".nbt") if draft else None)
    return R


if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="*"); a.add_argument("--draft"); a.add_argument("--keep-going", action="store_true")
    o = a.parse_args()
    if o.draft: os.makedirs(o.draft, exist_ok=True)
    bad = []
    for name in (o.rooms or list(PORTS) + list(BUILT) + list(REF_PORTS)):
        try: make(name, o.draft)
        except SystemExit as e:
            if not o.keep_going: raise
            print(f"!! {name}: {str(e)[-420:]}"); bad.append(name)
    if bad: raise SystemExit(f"failed: {bad}")
