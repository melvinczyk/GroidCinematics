"""The Sanctum (docs/delve/sanctum.md): the soul slate city of Jaden's Nether Expansion as a delve set. Its own pieces ported as they are (the streets,
the arenas, the crypt, the brazier rooms, the church) and new rooms spliced from them: a piece's walls, stairs and alcoves are cut out and set
together again into rooms the mod does not have, in the mod's own language.

    python tools/make_sanctum_rooms.py [room ...] [--draft DIR] [--keep-going]      (from GroidWorld/; needs DELVE_REFS, the reference extract, with
    Nether Expansion's data under jne/ and the other mods' under wda/, de/, epic/, d2/)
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
    # the guardian: the mod's arena with its three gates (45 wide) and its bland floor (one floor: the pyramid floors are combat rooms, not arenas)
    "sanctum_arena": dict(path=SAN_ + "arena/bland_normal.nbt", outside=True, main="north"),            # north: the way in from the start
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


def force_steps(R, rounds=48):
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
    DP.fix_hops(R, rounds=16, stairs=TSTAIR)                                                     # the pyramid floors' diagonal rims: a stair where a slab will not do
    DP.finish(R, name)
    return R

# ---- the streets' roofs: the mod's players reached them by jumping; here an open stair climbs the street wall -----------------------------------
def cross_stairs(R):
    """A flight up the wall of each of the crossroads' four roof blocks (the mod's roofs are four separate blocks)."""
    R.flight(6, 8, "north", 1, 9, width=2, name=TSTAIR)
    R.flight(14, 12, "south", 1, 9, width=2, name=TSTAIR)
    R.flight(14, 8, "north", 1, 9, width=2, name=TSTAIR)
    R.flight(6, 12, "south", 1, 9, width=2, name=TSTAIR)
    bridge(R, 8, 3, 12, 5, 9); bridge(R, 8, 15, 12, 17, 9)


def cross_stairs_at(R, x0, z0):
    """cross_stairs for a crossroads spliced at (x0, z0): its four flights, no bridges (the block's own bridges join them)."""
    for x, z, f in ((6, 8, "north"), (14, 12, "south"), (14, 8, "north"), (6, 12, "south")):
        R.flight(x0 + x, z0 + z, f, 1, 9, width=2, name=TSTAIR)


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
    for k in (0, 20):                                                                              # each crossroads' four roofs: a flight to each
        for j in (0, 20):
            cross_stairs_at(R, k, j)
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


# ---- the big rooms, drawn for their fights: two boss arenas 105 across, three miniboss arenas 51-63 across, a reliquary --------------------------
import math
import make_boss_arenas as BA

BOSS_S, BOSS_H = 105, 44                                                                          # both boss arenas: one box, one doorway (south, floor y1)
GARGOYLE = SAN_ + "other/ghoul_gargoyle_statue.nbt"


def cflight(R, cx, cz, facing, y0, y1, width=5, name=TSTAIR):
    """A flight {width} wide centred on (cx, cz) across its run, starting there and climbing {facing} from floor y0 to floor y1."""
    dx, dz = FACES[facing]
    rx, rz = -dz, dx
    return R.flight(cx - rx * (width // 2), cz - rz * (width // 2), facing, y0, y1, width=width, name=name)


def outward(x, z, cx, cz):
    dx, dz = x - cx, z - cz
    return ("east" if dx > 0 else "west") if abs(dx) >= abs(dz) else ("south" if dz > 0 else "north")


def turn(M, x, z, k):
    """(x, z) turned k quarters clockwise round (M, M)."""
    for _ in range(k % 4): x, z = M - (z - M), M + (x - M)
    return x, z


def turn_face(f, k):
    order = ["north", "east", "south", "west"]
    return order[(order.index(f) + k) % 4]


def turn_box(M, x0, z0, x1, z1, k):
    a, b = turn(M, x0, z0, k), turn(M, x1, z1, k)
    return min(a[0], b[0]), min(a[1], b[1]), max(a[0], b[0]), max(a[1], b[1])


def lancets(R, cells, y0, y1):
    for x, z in cells:
        for y in range(y0, y1 + 1): R.set(x, y, z, GLASS)


# The arenas (boss and miniboss) follow Archaion's final room (structures/archaion/ancient_keep/arena): one wide floor with nothing standing on it and no way
# up to another level; an inlaid floor (a cross, nested frames, lights set flush); the grandeur in the walls (a buttress every few blocks, a low dado at
# their foot, lit niches, tall lancets), chains and lanterns hung from a high ceiling, a great gate where you come in and a throne at the far end.
LIT_GLASS = (GLASS, {"lit": "true"})


def inlay_light(R, x, y, z):
    R.set(x, y, z, LIT_GLASS[0], **LIT_GLASS[1])


def relief_square(R, x0, z0, x1, z1, y0, y1, every=8, skip=()):
    """The walls round the open floor x0..x1, z0..z1 (floor block y0-1): a buttress of brick pillar every {every}, standing out one block, capped and
    corbelled at {y1}; a dado of tile wall at their foot between them; a soul lantern in a niche and a soul glass lancet between each pair.
    {skip}: (face, along) of doorways, kept clear for three either side."""
    sides = (("north", [(x, z0) for x in range(x0, x1 + 1)], (0, -1)), ("south", [(x, z1) for x in range(x0, x1 + 1)], (0, 1)),
             ("west", [(x0, z) for z in range(z0, z1 + 1)], (-1, 0)), ("east", [(x1, z) for z in range(z0, z1 + 1)], (1, 0)))
    for face, cells, (ox, oz) in sides:
        for i, (x, z) in enumerate(cells):
            along = x if face in ("north", "south") else z
            if any(f == face and abs(along - a) <= 3 for f, a in skip): continue
            if R.is_air(x + ox, y0, z + oz): continue                                            # no wall here (a crossing opens on another arm)
            k = i % every
            if k == 0 and 0 < i < len(cells) - 1:
                R.column(x, z, y0, y1, PILLAR)
                R.set(x, y1 + 1, z, CHISEL)
                if R.inside(x - ox, y1 + 2, z - oz) and R.is_air(x - ox, y1 + 2, z - oz):                          # a corbel over it
                    R.set(x - ox, y1 + 2, z - oz, BSTAIR, facing={"north": "south", "south": "north", "west": "east", "east": "west"}[face], half="top")
            elif k == every // 2:
                R.set(x + ox, y0 + 3, z + oz, "soul_lantern", hanging="false")                    # the niche: the wall cut back, a lantern in it
                for y in range(y0 + 8, y1 - 2): R.set(x + ox, y, z + oz, GLASS)
            else:
                R.set(x, y0, z, TWALL)


def relief_round(R, M, r, y0, y1, step=12, skip=()):
    """The same for a round wall of radius {r} (the last floor ring): buttresses every {step} degrees, dado, niches and lancets between."""
    for a10 in range(0, 3600, 5):
        a = a10 / 10
        if any(abs(((a - s + 180) % 360) - 180) < 6 for s in skip): continue
        x, z = round(M + r * math.cos(math.radians(a))), round(M + r * math.sin(math.radians(a)))
        wx, wz = round(M + (r + 1.5) * math.cos(math.radians(a))), round(M + (r + 1.5) * math.sin(math.radians(a)))
        k = a % step
        if k < 0.5:
            R.column(x, z, y0, y1, PILLAR); R.set(x, y1 + 1, z, CHISEL)
        elif abs(k - step / 2) < 0.5:
            R.set(wx, y0 + 3, wz, "soul_lantern", hanging="false")
            for y in range(y0 + 8, y1 - 2): R.set(wx, y, wz, GLASS)
        elif R.is_air(x, y0, z): R.set(x, y0, z, TWALL)


def inlay_square(R, x0, z0, x1, z1, y, frames=(6, 12, 18)):
    """The floor of Archaion's arena in soul slate: tile, a cross of chiseled tile three wide, nested square frames round the middle, lit glass flush where they cross."""
    mx, mz = (x0 + x1) // 2, (z0 + z1) // 2
    R.floor(x0, z0, x1, z1, y, TILE)
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if abs(x - mx) <= 1 or abs(z - mz) <= 1: R.set(x, y, z, CHISEL)
            if max(abs(x - mx), abs(z - mz)) in frames: R.set(x, y, z, PALE)
    for d in frames:
        for sx in (-1, 0, 1):
            for sz in (-1, 0, 1):
                if (sx, sz) != (0, 0): inlay_light(R, mx + sx * d, y, mz + sz * d)
    inlay_light(R, mx, y, mz)


def inlay_round(R, M, r, y, rings=(8, 16, 24, 32, 40)):
    """A round floor: tile, rings of pale slate, eight spokes of chiseled tile, lit glass where a spoke crosses a ring."""
    for x in range(R.sx):
        for z in range(R.sz):
            d = BA.dist(x, z, M, M)
            if d > r: continue
            R.set(x, y, z, TILE)
            if any(abs(d - q) < 0.6 for q in rings if q <= r): R.set(x, y, z, PALE)
            a = math.degrees(math.atan2(z - M, x - M)) % 45
            if d > 3 and min(a, 45 - a) * math.pi / 180 * d < 1.0: R.set(x, y, z, CHISEL)
    for q in rings:
        if q > r: continue
        for k in range(8):
            inlay_light(R, round(M + q * math.cos(math.radians(k * 45))), y, round(M + q * math.sin(math.radians(k * 45))))
    inlay_light(R, M, y, M)


def gate(R, face, along, y, h=9, half=4):
    """The great gate inside a doorway: pillars {h} high either side, a lintel of chiseled tile, a portcullis of netherite grate hung over the way in."""
    ox, oz = 0, 0                                                                                 # on the floor's edge row, inside the doorway
    x, z = {"north": (along, 2), "south": (along, R.sz - 3), "west": (2, along), "east": (R.sx - 3, along)}[face]
    sx, sz = (1, 0) if face in ("north", "south") else (0, 1)
    for s in (-half, half):
        for yy in range(y + 1, y + h + 1): R.set(x + sx * s + ox, yy, z + sz * s + oz, PILLAR[0], **PILLAR[1])
    for s in range(-half, half + 1):
        R.set(x + sx * s + ox, y + h + 1, z + sz * s + oz, CHISEL)
        for yy in range(y + 5, y + h + 1):
            if abs(s) < half: R.set(x + sx * s + ox, yy, z + sz * s + oz, RUST)


def throne(R, x, y, z, facing):
    """The boss's seat against the far wall: a stair seat on a chiseled plinth set into the floor's line (no step up), skull candles either side, a lancet over it."""
    R.set(x, y, z, TSTAIR, facing=facing, half="bottom")
    ox, oz = FACES[facing]
    sx, sz = abs(oz), abs(ox)
    for s in (-1, 1):
        R.set(x + sx * s, y, z + sz * s, CHISEL)
        R.set(x + sx * s, y + 1, z + sz * s, X + "soul_skeleton_skull_candle")
        R.column(x + sx * 2 * s, z + sz * 2 * s, y, y + 6, PILLAR)
    R.set(x, y + 1, z, "air")


def ceiling(R, spots, top, length):
    for x, z in spots: R.hang(x, top, z, length)


def boss_ring(v=0):
    """The Treacherous Ring: the Sanctum's last room, round, 105 across and 44 high, one floor 100 across. Its floor is the mod's burning arena laid flat: rings of
    pale slate and eight spokes inlaid, lit glass where they cross, and a ring of soul magma burning with soul fire (four ways across it) round the sigil in the
    middle. Sixteen pillars stand off the wall carrying the vault, a buttress, dado, niche and lancet in every bay; three of the mod's great gargoyles watch from
    the wall; the great gate at the south; the throne at the north. Over the middle the mod's burning ceiling, soul magma seen through grate; chains and lanterns."""
    S, H, M = BOSS_S, BOSS_H, BOSS_S // 2
    R = new("boss_arena", S, H, S)
    BA.cyl(R, M, M, 50, 2, 37)
    inlay_round(R, M, 50, 1)
    for x in range(S):
        for z in range(S):
            d = BA.dist(x, z, M, M)
            if 13.5 <= d <= 17.5 and min(abs(x - M), abs(z - M)) > 2:
                R.set(x, 1, z, MAGMA)
                if (x * 3 + z) % 4 == 0: R.set(x, 2, z, "soul_fire")
    for x, z in ((M - 3, M - 3), (M + 3, M - 3), (M - 3, M + 3), (M + 3, M + 3)): R.set(x, 2, z, X + "soul_skeleton_skull_candle")
    for k in range(16):
        px, pz = round(M + 44 * math.cos(math.radians(k * 22.5 + 11.25))), round(M + 44 * math.sin(math.radians(k * 22.5 + 11.25)))
        for dx in (0, 1):
            for dz in (0, 1): R.column(px + dx, pz + dz, 2, 37, PILLAR)
    relief_round(R, M, 49, 2, 30, step=11.25, skip=(90, 270))
    for x in range(S):
        for z in range(S):
            if BA.dist(x, z, M, M) < 24: R.set(x, 38, z, GRATE); R.set(x, 39, z, MAGMA)
    for rot, (gx, gz) in ((0, (S - 6, M - 2)), (2, (4, M - 2))):                                  # gargoyles east and west, the throne north
        splice(R, GARGOYLE, (gx, 2, gz), rot=rot, air=False)
    throne(R, M, 2, 4, "south")
    ceiling(R, [(round(M + q * math.cos(math.radians(a))), round(M + q * math.sin(math.radians(a)))) for q in (30, 38) for a in range(0, 360, 30)], 37, 8)
    BA.tunnel(R, M, 50)
    gate(R, "south", M, 1, h=11, half=4)
    return R


def boss_nave(v=0):
    """The Nave (boss_arena_b, the same box and doorway): the Sanctum's church grown to a cathedral, a cross 97 long each way and 33 wide under a vault 34 up and a
    dome over the crossing, all one floor. Down every arm a colonnade and Archaion's inlay (a carpet of chiseled tile, nested frames at the crossing, lit glass);
    the side walls in bays of buttress, dado, niche and lancet; the throne at the north end under the rose window, a great gargoyle at the end of each transept,
    soul campfires ringing the crossing, burning patches of soul magma in the transept floors; the great gate at the south."""
    S, H, M, W = BOSS_S, BOSS_H, BOSS_S // 2, 16
    R = new("boss_arena_b", S, H, S)
    R.carve(M - W, 2, 3, M + W, 34, S - 4)
    R.carve(3, 2, M - W, S - 4, 34, M + W)
    for x in range(S):
        for z in range(S):
            d = BA.dist(x, z, M, M)
            for y in range(35, 42):
                if d <= (W + 2) * math.sqrt(max(0.0, 1 - ((y - 34) / 8) ** 2)): R.air(x, y, z)
    nave = lambda x, z: abs(x - M) <= W and 3 <= z <= S - 4
    tran = lambda x, z: abs(z - M) <= W and 3 <= x <= S - 4
    for x in range(S):
        for z in range(S):
            if nave(x, z) or tran(x, z): R.set(x, 1, z, TILE)
    inlay_square(R, M - W, M - W, M + W, M + W, 1, frames=(6, 12))
    for x in range(S):
        for z in range(S):
            if (nave(x, z) or tran(x, z)) and (abs(x - M) <= 2 or abs(z - M) <= 2):
                R.set(x, 1, z, CHISEL)
                if (abs(x - M) == 0 and z % 8 == 0) or (abs(z - M) == 0 and x % 8 == 0): inlay_light(R, x, 1, z)
    for z in list(range(9, M - W - 1, 8)) + list(range(M + W + 3, S - 6, 8)):
        for x in (M - 10, M + 9):
            for dx in (0, 1):
                for dz in (0, 1): R.column(x + dx, z + dz, 2, 33, PILLAR)
    for x in list(range(9, M - W - 1, 8)) + list(range(M + W + 3, S - 6, 8)):
        for z in (M - 10, M + 9):
            for dx in (0, 1):
                for dz in (0, 1): R.column(x + dx, z + dz, 2, 33, PILLAR)
    relief_square(R, M - W, 3, M + W, S - 4, 2, 28, every=8, skip=(("south", M), ("north", M), ("west", M), ("east", M)))
    relief_square(R, 3, M - W, S - 4, M + W, 2, 28, every=8, skip=(("south", M), ("north", M), ("west", M), ("east", M)))
    throne(R, M, 2, 4, "south")
    splice(R, GARGOYLE, (4, 2, M - 2), rot=0, air=False)
    splice(R, GARGOYLE, (S - 6, 2, M - 2), rot=2, air=False)
    for a in range(0, 360, 45):
        cx, cz = round(M + 13 * math.cos(math.radians(a + 22.5))), round(M + 13 * math.sin(math.radians(a + 22.5)))
        R.set(cx, 2, cz, "soul_campfire", lit="true", facing="north")
    for x0 in (22, S - 26):
        for z0 in (M - 8, M + 6):
            for x in range(x0, x0 + 3):
                for z in range(z0, z0 + 3): R.set(x, 1, z, MAGMA)
    for x in range(M - 9, M + 10):
        for y in range(14, 33):
            if 5 <= math.hypot(x - M, y - 23) <= 9 or (x == M and abs(y - 23) <= 9) or (y == 23 and abs(x - M) <= 9): R.set(x, y, 2, GLASS)
    ceiling(R, [(M, z) for z in range(15, S - 10, 12) if abs(z - M) > 4] + [(x, M) for x in range(15, S - 10, 12) if abs(x - M) > 4], 34, 8)
    ceiling(R, [(M - 6, M - 6), (M + 6, M - 6), (M - 6, M + 6), (M + 6, M + 6)], 40, 14)
    BA.tunnel(R, M, 50)
    gate(R, "south", M, 1, h=11, half=4)
    return R


def colosseum(v=0):
    """Miniboss arena, the Ossified Colosseum: round, 63 across, one floor. A pit of soul soil 30 across inlaid with rings and spokes, a ring of soul magma flush
    round it, then the tile floor to the wall. The cavea is the wall itself: an ossuary of stacked bone in the bays between buttresses, skull candles in its
    niches, lancets over it. Four gates (one a great gate), chains and lanterns from the vault."""
    S, H, M = 63, 28, 31
    R = new("ossified_colosseum", S, H, S)
    BA.cyl(R, M, M, 29, 2, 25)
    inlay_round(R, M, 29, 1, rings=(8, 15, 22))
    BA.disc(R, M, M, 0, 13.5, 1, "minecraft:soul_soil")
    for k in range(4):
        for q in (5, 10): inlay_light(R, round(M + q * math.cos(math.radians(k * 90 + 45))), 1, round(M + q * math.sin(math.radians(k * 90 + 45))))
    for x in range(S):
        for z in range(S):
            if 14 <= BA.dist(x, z, M, M) <= 15.2 and min(abs(x - M), abs(z - M)) > 1: R.set(x, 1, z, MAGMA)
    for x in range(S):                                                                            # the ossuary in the wall
        for z in range(S):
            d = BA.dist(x, z, M, M)
            if 29 < d <= 30.5:
                for y in range(2, 20):
                    if y % 4 == 1: R.set(x, y, z, X + "stacked_bones")
                    elif y % 4 == 2 and (x + z) % 3 == 0: R.set(x, y, z, X + "soul_skeleton_skull_candle")
    relief_round(R, M, 28, 2, 21, step=15, skip=(0, 90, 180, 270))
    for f in ("north", "south", "west", "east"):
        ox, oz = FACES[f]
        for k in range(28, S // 2 + 1):
            for w in (-1, 0, 1):
                x, z = M + ox * k + abs(oz) * w, M + oz * k + abs(ox) * w
                R.set(x, 1, z, TILE)
                for y in (2, 3, 4): R.air(x, y, z)
        R.door(f, M, 1)
    gate(R, "south", M, 1, h=8, half=3)
    ceiling(R, [(round(M + 18 * math.cos(math.radians(a))), round(M + 18 * math.sin(math.radians(a)))) for a in range(0, 360, 45)], 25, 7)
    R.hang(M, 25, M, 10)
    return R


def cistern(v=0):
    """Miniboss arena, the Ectoplasm Cistern: square, 57 across, one floor. Channels of the mod's ectoplasm run flush through it (a square round the middle and a
    cross out to the walls, each three wide and a block deep), grate bridges where the walks cross them; Archaion's frames and lights in the tile between.
    The walls in bays: buttress, dado, a spout of rusted grate over a lancet, the vault 20 up hung with chains. Four doorways, a great gate at the south."""
    S, H, M = 57, 24, 28
    R = new("ectoplasm_cistern", S, H, S)
    R.carve(2, 2, 2, S - 3, 20, S - 3)
    inlay_square(R, 2, 2, S - 3, S - 3, 1, frames=(4, 18))
    for x in range(2, S - 2):
        for z in range(2, S - 2):
            ring = 9 <= max(abs(x - M), abs(z - M)) <= 11
            cross = (abs(x - M) <= 1 and abs(z - M) >= 13 and abs(z - M) <= 22) or (abs(z - M) <= 1 and abs(x - M) >= 13 and abs(x - M) <= 22)
            if ring or cross:
                R.set(x, 0, z, "minecraft:soul_soil"); R.set(x, 1, z, ECTO, level="0")
            bridge = ring and (abs(x - M) <= 2 or abs(z - M) <= 2)
            if bridge or (cross and abs(abs(x - M) + abs(z - M) - 17) <= 1): R.set(x, 1, z, GRATE)
    relief_square(R, 2, 2, S - 3, S - 3, 2, 17, every=9, skip=(("north", M), ("south", M), ("west", M), ("east", M)))
    for k in range(4):                                                                            # the spouts: ectoplasm runs from the wall over the lancets
        for dd in (-9, 9):
            gx, gz = turn(M, M + dd, 1, k)
            R.set(gx, 8, gz, RUST)
    R.set(M, 2, M, "soul_campfire", lit="true", facing="north")
    for x, z in ((M - 2, M - 2), (M + 2, M - 2), (M - 2, M + 2), (M + 2, M + 2)): R.set(x, 2, z, X + "soul_skeleton_skull_candle")
    ceiling(R, [(x, z) for x in (M - 14, M, M + 14) for z in (M - 14, M, M + 14) if (x, z) != (M, M)], 20, 7)
    for f in ("north", "south", "west", "east"): R.door(f, M, 1)
    gate(R, "south", M, 1, h=8, half=3)
    return R


def gargoyle_court(v=0):
    """Miniboss arena, the Gargoyle Court: an open court 55 by 47 under a vault 26 up, one floor. Archaion's inlay; the mod's fountain gazebo in the middle in a
    ring of ectoplasm set flush; two of its great gargoyles against the east and west walls facing each other over it; four of its roof braziers lighting the
    corners; the walls in bays of buttress, dado, niche and lancet; the great gate at the south; chains and lanterns. Four doorways, all on the floor."""
    SX, H, SZ = 59, 30, 51
    MX, MZ = SX // 2, SZ // 2
    R = new("gargoyle_court", SX, H, SZ)
    R.carve(2, 2, 2, SX - 3, 27, SZ - 3)
    inlay_square(R, 2, 2, SX - 3, SZ - 3, 1, frames=(9, 16))
    for x in range(SX):
        for z in range(SZ):
            if 3.5 < BA.dist(x, z, MX, MZ) < 6.5: R.set(x, 0, z, "minecraft:soul_soil"); R.set(x, 1, z, ECTO, level="0")
    splice(R, SAN_ + "street/fountain_gazebo.nbt", (MX - 2, 2, MZ - 2), air=False)
    relief_square(R, 2, 2, SX - 3, SZ - 3, 2, 22, every=8, skip=(("north", MX), ("south", MX), ("west", MZ), ("east", MZ)))
    splice(R, GARGOYLE, (3, 2, MZ - 9), rot=0, air=False)
    splice(R, GARGOYLE, (SX - 5, 2, MZ + 5), rot=2, air=False)
    for x0, z0 in ((6, 6), (SX - 11, 6), (6, SZ - 11), (SX - 11, SZ - 11)):
        splice(R, SAN_ + "street/roof_brazier.nbt", (x0, 2, z0), air=False)
    ceiling(R, [(MX - 12, MZ), (MX + 12, MZ), (MX, MZ - 12), (MX, MZ + 12), (MX - 12, MZ - 12), (MX + 12, MZ + 12), (MX - 12, MZ + 12), (MX + 12, MZ - 12)], 27, 9)
    R.door("south", MX, 1); R.door("north", MX, 1); R.door("east", MZ, 1); R.door("west", MZ, 1)
    gate(R, "south", MX, 1, h=10, half=4)
    return R


def reliquary(v=0):
    """A treasure room, the Reliquary: a vaulted walk round a sealed strongroom, the mod's crypt statues in its niches. The strongroom has no door: behind the
    north statue a slot of a passage climbs two steps into it, where the relics lie on a raised floor under a hanging lantern."""
    S = 23
    R = new("reliquary", S, 13, S)
    R.carve(2, 2, 2, S - 3, 7, S - 3)
    R.floor(2, 2, S - 3, S - 3, 1, TILE)
    R.fill(7, 1, 7, 15, 10, 15, BRICK)
    R.carve(9, 4, 9, 13, 8, 13)
    R.floor(9, 9, 13, 13, 3, CHISEL)
    R.set(11, 2, 7, TSTAIR, facing="south", half="bottom"); R.air(11, 3, 7); R.air(11, 4, 7)
    R.set(11, 3, 8, TSTAIR, facing="south", half="bottom"); R.air(11, 4, 8); R.air(11, 5, 8)
    R.set(11, 2, 8, BRICK)
    statue(R, 0, 8, 2, 5, 1)                                                                      # beside the slot: the ghoul hides it
    statue(R, 2, 13, 2, 5, 1)
    statue(R, 1, 8, 2, 16, 3); statue(R, 3, 13, 2, 16, 3)
    for x, z in ((9, 9), (13, 9), (9, 13), (13, 13)): R.set(x, 4, z, "barrel", facing="up")
    R.set(11, 4, 13, X + "soul_skeleton_skull_candle"); R.set(10, 4, 13, "barrel", facing="up"); R.set(12, 4, 13, "barrel", facing="up")
    R.hang(11, 8, 11, 2)
    for x, z in ((3, 3), (19, 3), (3, 19), (19, 19)): R.set(x, 2, z, CANDLE, candles="3", lit="true")
    R.door("south", 11, 1)
    return R


# ---- rooms ported from the reference mods, in soul slate ---------------------------------------------------------------------------------------
def soulify(n, p, x, y, z):
    """Another mod's room in the Sanctum's own block: masonry to soul slate, its timber to dark slate, its white to pale slate, lights to soul light,
    its water to ectoplasm, its plants and structure gel gone. Props stay."""
    s = n.split(":")[-1]
    if s.endswith("_gel") or "gel" in n.split(":")[0] or n.split(":")[0] in ("dungeons2", "dungeonblocks"): return None
    if s in ("cobweb", "vine", "fern", "grass", "short_grass", "tall_grass", "large_fern", "seagrass", "tall_seagrass", "kelp", "kelp_plant", "dead_bush", "moss_carpet",
             "lily_pad", "glow_lichen", "small_dripleaf", "big_dripleaf", "big_dripleaf_stem", "azalea", "flowering_azalea", "sugar_cane", "mangrove_propagule", "sea_pickle",
             "brown_mushroom", "red_mushroom", "pumpkin", "carved_pumpkin", "jack_o_lantern", "snow", "rose_bush", "blue_orchid", "composter", "note_block",
             "amethyst_cluster", "small_amethyst_bud", "medium_amethyst_bud", "large_amethyst_bud", "budding_amethyst", "rail", "spawner") \
            or s.endswith(("_leaves", "_sapling", "_door", "_banner", "_wall_banner", "_button", "_pressure_plate", "_bed", "_carpet", "_flower", "_tulip")): return None
    if s in ("chest", "trapped_chest", "ender_chest"): return ("minecraft:barrel", {"facing": "up", "open": "false"})
    if s == "water": return None
    # the Sanctum stands in a soul sand valley: no ice, snow, sand, grass or lava in it. Ice and snow are its slate, sand and soil its soul soil, lava its ectoplasm,
    # copper its rusted netherite, ore and treasure scatter its plain slate
    if s in ("ice", "packed_ice", "frosted_ice"): return (TILE, {})
    if s in ("blue_ice", "snow_block", "powder_snow", "calcite"): return (PALE, {})
    if s in ("sand", "suspicious_sand", "red_sand", "gravel", "suspicious_gravel", "podzol", "grass_block", "mycelium", "mangrove_roots", "muddy_mangrove_roots", "rooted_dirt",
             "crimson_nylium", "warped_nylium", "coarse_dirt", "dirt", "mud", "moss_block", "farmland", "dirt_path"): return ("minecraft:soul_soil", {})
    if s == "lava": return (ECTO, {"level": "0"})
    if s in ("magma_block",): return (MAGMA, {})
    if s in ("obsidian", "smooth_basalt", "coal_block", "netherrack") or s.endswith("_ore") or s.startswith("raw_") or s in ("ancient_debris", "gold_block", "iron_block",
                                                                                                                   "diamond_block", "emerald_block", "lapis_block"): return (SLATE, {})
    if "copper" in s: return (RUST, {}) if not s.endswith(("_slab", "_stairs")) else (BSLAB if s.endswith("_slab") else BSTAIR, p)
    if s in ("amethyst_block", "crying_obsidian") or (s.endswith("_stained_glass") and "pane" not in s) or s == "glass": return (GLASS, {})
    if s.endswith("_glass_pane") or s == "glass_pane": return ("minecraft:iron_bars", {k: v for k, v in p.items() if k in ("north", "south", "east", "west", "waterlogged")})
    if s.endswith("_wool"): return (TILE, {})
    if s.endswith("_trapdoor") and "iron" not in s: return ("minecraft:warped_trapdoor", p)
    if s.endswith("_fence_gate"): return ("minecraft:warped_fence_gate", p)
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
EP = "epic/data/epic/structures/epic_dungeon/"
REF_PORTS = {
    "pillared_crypt": dict(path=DE + "deep_crypt/root.nbt", two=True, doors=[("north", 10, 1), ("south", 10, 1)]),
    "tomb_hall": dict(path=DE + "deep_crypt/tombs.nbt", two=True, doors=[("west", 9, 1), ("east", 9, 1)]),
    "relic_store": dict(path=DE + "deep_crypt/treasure.nbt", quiet=True, doors=[("south", 7, 1)]),
    "soul_brewery": dict(path=DE + "monster_maze/brewery.nbt"),
    "warren": dict(path=DE + "ice_pit/var3.nbt", doors=[("north", 21, 1), ("south", 21, 1), ("west", 21, 1), ("east", 21, 1)]),
    "dormitory": dict(path=WD + "infested_temple/infested_temple_level_0.nbt", doors=[("north", 19, 0), ("south", 19, 0)], two=True),
    "refectory": dict(path=WD + "infested_temple/infested_temple_level_2.nbt", doors=[("west", 19, 0), ("east", 19, 0)], two=True, check=dict(min_reach=0.8)),
    # round 2 (the full library): every room-scale piece of the five reference libraries was put through soulify and the walk check (271 tried, 86 passed); these
    # are the ones that are each something the Sanctum did not have. Their own jigsaws are their doorways.
    "soul_citadel": dict(path=DE + "black_citadel/main.nbt"),                                   # 45x47x45: a keep of thirty storeys round a broken core
    "ossuary_spire": dict(path=DE + "black_citadel/tower/normal.nbt"),                          # 17x48x17: a tower climbed floor by floor
    "broken_spire": dict(path=DE + "black_citadel/tower/broken.nbt"),                           # 17x35x17: the same, fallen in
    "drowned_temple": dict(path=WD + "abandoned_temple/abandoned_temple_1.nbt"),                # 31x48x31: a temple of four storeys round a shaft
    "hollow_basilica": dict(path=EP + "rooms/room21.nbt", check=dict(max_open=0.5)),          # 48 cubed: a ruined nave, terraces up all four walls
    "tiered_hall": dict(path=EP + "rooms/room1.nbt"),                                          # 33x31x33: four floors round a light well
    "shaft_of_echoes": dict(path=EP + "rooms/room16.nbt"),                                     # 25x48x25: vertical
    "slate_cavern": dict(path=EP + "ice_dungeon/large_ice_rooms/large_ice_room10.nbt"),        # 48 cubed: a quarry cavern, galleries at 12 and 38
    "ring_of_ash": dict(path=EP + "ice_dungeon/large_ice_rooms/large_ice_room17.nbt"),         # 46x34x46: a ring terrace round a sunken floor (elite)
    "terrace_court": dict(path=EP + "sand_dungeon/large_sand_rooms/large_sand_room20.nbt"),    # 31x30x31: three terraces
    "soul_tower": dict(path=EP + "sand_dungeon/large_sand_rooms/large_sand_room5.nbt"),        # 21x48x21: vertical
    "echo_well": dict(path=EP + "ice_dungeon/medium_ice_rooms/medium_ice_room7.nbt"),          # 25x43x25: vertical
    "crossroads_hall": dict(path=EP + "ice_dungeon/medium_ice_rooms/medium_ice_room2.nbt"),    # 30x23x30: eight ways out
    "stepped_gallery": dict(path=EP + "ice_dungeon/large_ice_rooms/large_ice_room21.nbt"),     # 32x29x19: sixteen floor heights
    "long_gallery": dict(path=EP + "ice_dungeon/large_ice_rooms/large_ice_room16.nbt"),        # 48x19x13: a long hall with a gallery
    "ectoplasm_court": dict(path=EP + "plains_dungeon/medium_plains_rooms/medium_plains_room11.nbt"),   # 41x8x41: a flooded court, ectoplasm now
    "colonnade": dict(path=EP + "plains_dungeon/medium_plains_rooms/medium_plains_room1.nbt"),  # 25x10x33
    "long_crypt": dict(path=EP + "sand_dungeon/medium_sand_rooms/medium_sand_room1.nbt"),      # 17x11x35
    "furnace_hall": dict(path=WD + "foundry/foundry_corridor_3_passages.nbt", check=dict(max_open=0.5)),   # 31 cubed: soul furnaces behind tall windows
    "triple_crossing": dict(path=WD + "foundry/foundry_corridor_crossing_2.nbt", check=dict(max_open=0.5)),
    "fungal_mine": dict(path=WD + "mushroom_mines/mushroom_mines_part_4.nbt"),                 # 32x28x32: wart caps on stalks over a mine
    "rampart": dict(path=WD + "infested_temple/infested_temple_base_part_0.nbt"),               # 39x32x12: a wall walk over a gate passage
    "hanging_cell": dict(path=WD + "thornborn_towers/thornborn_towers_hanging_big_0_main.nbt"),
    "cell_block": dict(path=WD + "plague_asylum/plague_asylum_room_3_cells.nbt"),
    "infirmary": dict(path=WD + "plague_asylum/plague_asylum_room_2_double.nbt"),
    "bone_throne": dict(path="d2/data/dungeons2/structures/end_rooms/classic/large_boss_1.nbt"),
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
         "sunken_undercroft": sunken_undercroft, "anchor_shrine": anchor_shrine, "boss_arena": boss_ring, "boss_arena_b": boss_nave,
         "ossified_colosseum": colosseum, "ectoplasm_cistern": cistern, "gargoyle_court": gargoyle_court, "reliquary": reliquary}
BUILT_CHECK = {"boss_arena": dict(max_open=1.0, min_reach=0.8, show=("flat",)), "boss_arena_b": dict(max_open=1.0, min_reach=0.8, show=("flat",)),
               "ossified_colosseum": dict(max_open=1.0, show=("flat",)), "ectoplasm_cistern": dict(max_open=1.0, show=("flat",)), "gargoyle_court": dict(max_open=1.0, show=("flat",)), "reliquary": dict(show=("quiet",)), "anchor_shrine": dict(show=("flat", "quiet")), "wart_cloister": dict(show=("flat",))}


def last_steps(R, rounds=8):
    """What is still a hop once the room is joined up (the pyramid floors' one-wide diagonal rims): each such cell's block becomes a bottom slab."""
    for _ in range(rounds):
        inner, seen, _, _, w = R.walk()
        hops = hop_ups(R, w, seen, inner)
        if not hops: return
        for (x, y, z) in hops: R.set(x, y - 1, z, TSLAB, type="bottom")


def make(name, draft=None):
    import make_frozen_rooms as F
    if name in BUILT:
        R = BUILT[name](0); sp = {}
        chk = {"max_open": 0.4, **BUILT_CHECK.get(name, {})}
        force_steps(R)
    elif name in REF_PORTS:
        R = ref_ported(name); sp = REF_PORTS[name]
        chk = {"max_open": 0.4, **sp.get("check", {})}
    else:
        R = ported(name); sp = PORTS[name]
        chk = {"max_open": 0.4, **sp.get("check", {})}
    if sp.get("passage") or sp.get("quiet"): chk["show"] = ("flat", "quiet")
    if sp.get("two"): chk["show"] = ("flat",)
    if os.environ.get("LOOSE"): chk["min_reach"] = 0.0
    F.connect(R)
    if not (sp.get("passage") or sp.get("quiet")): auto_markers(R)
    last_steps(R)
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
