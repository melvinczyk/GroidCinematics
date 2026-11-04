"""The Frozen Prison's expansion (docs/delve/frozen.md, "Expansion"): the glacier the prison was cut into, and what the glacier swallowed. Large
rooms first: the Heart of the Glacier (a crystal cavern round an ice spire), the Ice Rampart (the prison's curtain wall and two towers, from
inside), the Frozen Temple (a nave with a crypt under it and a reliquary hidden off the crypt), the Frozen Falls (a cascade climbed in five
storeys), the Crevasse Bridges (a chasm crossed three ways), the Glacier Throne (the second boss arena), and small rooms: the Hunters' Lodge
and the Oubliette. Ported from Epic Structures' ice dungeon (Epic Structures: Dungeons 1.2.5, used with the user's permission): the Buried
Hamlet, the Frost Colonnade, the Glacial Gorge, the Ice Vaults, the Frost Galleries and the Long Ice Hall.

    python tools/make_frozen_expanse.py [room ...] [--draft DIR]      (from GroidWorld/; ports need DELVE_REFS, the reference extract)
"""
import argparse, math, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_decor as dec
import delve_big as BG
import delve_port as DP
import make_frozen_rooms as F
from make_frozen_rooms import (room, post, beam, bars, lantern, brazier, icicle, drift, ice, cot, shackles, frame, glaciate, post_lamp, tiles,
                               STEEL, STAIR, TILE, BRICK, CA, FROST, PILLAR, BEAM, ICE, GLACIER, FRZ, FRoom)
from delve_kit import check, auto_markers, FACES

SLAB = CA + "frosted_stone_brick_slab"
WALL = CA + "frosted_stone_brick_wall"
SNOWF = [("snow_block", 5), ("packed_ice", 2), ("powder_snow", 0)]
CRYSTAL = [("blue_ice", 5), ("packed_ice", 3), ("ice", 1)]
EPIC = "epic/data/epic/structures/epic_dungeon/ice_dungeon/"


def cold_light(R, x, y_top, z, n=2):
    """A soul lantern on a chain from the vault (the glacier's light is low and cold)."""
    if R.is_air(x, y_top, z): lantern(R, x, y_top, z, n)


def top_air(R, x, z, below=None):
    y = (below or R.sy - 1) - 1
    while y > 0 and not R.is_air(x, y, z): y -= 1
    return y


def floor_y(R, x, z):
    for y in range(R.sy - 2, 0, -1):
        if R.is_air(x, y + 1, z) and not R.is_air(x, y, z): return y
    return None


def spike(R, x, z, y0, h, wide=False):
    """An ice spike standing from the floor: a core of blue ice tapering (packed ice skin at its foot when wide)."""
    for k in range(h): R.mix(x, y0 + 1 + k, z, CRYSTAL)
    if wide:
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            for k in range(max(1, h // 3)): R.set(x + dx, y0 + 1 + k, z + dz, "packed_ice")
    icicle(R, x, y0 + 1 + h, z, 2, up=True)


# ---- Heart of the Glacier ---------------------------------------------------------------------------------------------------------
def glacier_heart(v=0):
    """The Heart of the Glacier (a landmark, elite): a domed cavern of blue and packed ice 45 across round a spire of crystal ice that rises from
    the floor to the vault. A terrace climbs the cavern wall from the south door all the way round to the west at nine up, a block a step; at
    the top, a bridge of frosted brick on ice piers crosses to a ring ledge round the spire, and a ladder on the spire's south face comes back
    down. Ice spikes stand about the floor as cover; the old prison's surveyors left a hut on the north terrace. Doors: south (floor), west
    (terrace top), east (half way up)."""
    W, H, D = 45, 32, 45
    cx = cz = 22
    R = room(W, H, D, 9101, v, shell=GLACIER)
    BG.dome(R, cx, cz, 25, 25, 2, 28)
    cells = {}
    for x in range(1, W - 1):
        for z in range(1, D - 1):
            d = math.hypot(x - cx, z - cz)
            if d > 21.3: continue
            if d < 14.5: cells[(x, z)] = 1; continue
            th = math.degrees(math.atan2(x - cx, z - cz)) % 360                  # 0 = south, 90 = east, 180 = north, 270 = west
            if th >= 345: cells[(x, z)] = None; continue                          # the rock rib between the climb's start and its top
            cells[(x, z)] = min(10, 1 + int(th // 33))
    for (x, z), h in cells.items():
        if h is None:
            for y in range(1, 20): R.mix(x, y, z, GLACIER)
            continue
        for y in range(1, h): R.mix(x, y, z, GLACIER)
        R.mix(x, h, z, SNOWF if h > 1 else [("snow_block", 3), ("packed_ice", 2), ("blue_ice", 1)])
        for y in range(h + 1, h + 4): R.air(x, y, z)
    BG.soften(R, cells, STAIR, SLAB)
    for (x, z), h in cells.items():                                                 # a rail where the terrace drops to the floor
        if h is None or h < 3: continue
        if any(cells.get((x + dx, z + dz)) == 1 for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))) and R.is_air(x, h + 1, z): R.set(x, h + 1, z, WALL)
    # the spire
    BG.column_disc(R, cx, cz, 3.2, 2, 29, CRYSTAL)
    for (a, y0, n) in ((20, 6, 5), (110, 12, 6), (200, 17, 5), (290, 21, 4), (60, 24, 4), (250, 4, 3)):     # crystal arms
        dx, dz = math.sin(math.radians(a)), math.cos(math.radians(a))
        for k in range(n): R.mix(round(cx + dx * (3 + k)), y0 + k // 2, round(cz + dz * (3 + k)), CRYSTAL)
    # the ring ledge round the spire at 9, the bridge from the west terrace, the ladder down
    for x in range(W):
        for z in range(D):
            if 3.2 < math.hypot(x - cx, z - cz) <= 6.2:
                R.set(x, 9, z, "packed_ice" if (x + z) % 3 else FROST)
                for y in (10, 11, 12): R.air(x, y, z)
    BG.deck_line(R, 6, cz - 1, 16, cz - 1, 9, 3, [(FROST, 3), ("stone_bricks", 2)], rail=WALL, legs=5, leg="packed_ice")
    for x in range(W):
        for z in range(D):
            d = math.hypot(x - cx, z - cz)
            if 6.2 < d < 7.2 and R.is_air(x, 9, z) and R.is_air(x, 10, z) and R.get(x, 9, z) == "minecraft:air" and not (abs(z - cz) <= 1 and x < cx):
                if any(R.get(x + a, 9, z + b) in ("minecraft:packed_ice", "cataclysm:frosted_stone_bricks") for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    R.set(x, 10, z, WALL) if False else None
    BG.ladder(R, cx, cz + 4, 1, 9, "south")
    R.set(cx, 9, cz + 4, "ladder", facing="south")
    # the surveyors' hut on the north terrace (h 6-7 there)
    hy = cells[(cx, 4)]
    for x in range(cx - 3, cx + 4):
        for z in (2, 6):
            for y in (hy + 1, hy + 2): R.set(x, y, z, "spruce_planks") if not (z == 6 and x in (cx, cx + 1)) else None
    for z in range(2, 7):
        for x in (cx - 3, cx + 3):
            for y in (hy + 1, hy + 2): R.set(x, y, z, "spruce_planks") if R.is_air(x, y, z) else None
    for x in range(cx - 3, cx + 4):
        for z in range(2, 7): R.set(x, hy + 3, z, "spruce_slab", type="bottom")
    R.set(cx - 2, hy + 1, 3, "barrel", facing="up"); R.set(cx + 2, hy + 1, 3, "cartography_table"); R.set(cx - 2, hy + 1, 5, "spruce_stairs", facing="east")
    dec.candles(R, cx + 2, hy + 2, 3, 2) if R.is_air(cx + 2, hy + 2, 3) else None
    # spikes on the floor (cover), icicles, lamps
    for (x, z, h, w) in ((13, 22, 5, True), (31, 18, 6, True), (22, 32, 4, True), (17, 13, 3, False), (28, 29, 4, False), (12, 30, 3, False),
                         (33, 26, 3, False), (25, 12, 5, True)):
        spike(R, x, z, 1, h, w)
    for (x, z, n) in ((10, 10, 4), (34, 12, 3), (14, 34, 4), (30, 34, 3), (22, 8, 2), (8, 22, 3), (36, 22, 3)):
        icicle(R, x, top_air(R, x, z), z, n)
    for (x, z) in ((16, 16), (28, 16), (16, 28), (28, 28)): cold_light(R, x, top_air(R, x, z), z, 3)
    for (x, z) in ((4, 30), (38, 30), (38, 12)):
        y = cells.get((x, z))
        if y: R.set(x, y + 1, z, "soul_campfire", lit="true", facing="north")
    R.door("south", cx, 1)
    R.door("west", cz, cells[(1, cz)])
    R.door("east", cz, cells[(W - 2, cz)])
    for (x, z, w) in ((16, 24, "melee"), (27, 20, "melee"), (22, 27, "brute"), (cx - 5, cz + 1, "ranged"), (36, 16, "ranged"), (8, 14, "skirmisher")):
        y = floor_y(R, x, z)
        if y: R.marker(x, y + 1, z, w)
    return R


# ---- the Ice Rampart ---------------------------------------------------------------------------------------------------------------
def tower(R, x0, z0, s, y0, top, door_faces=()):
    """A square tower of frosted masonry, {s} on a side, from floor y0 to its roof at {top}; inside, a spiral stair to a floor at its top;
    {door_faces}: [(face, y)] doorways cut through its walls."""
    for x in range(x0, x0 + s):
        for z in range(z0, z0 + s):
            edge = x in (x0, x0 + s - 1) or z in (z0, z0 + s - 1)
            for y in range(y0 + 1, top + 1):
                if edge: R.mix(x, y, z, BRICK)
                else: R.air(x, y, z)
            R.mix(x, y0, z, TILE)
    gy = __import__("delve_parts").spiral(R, x0 + 1, z0 + 1, x0 + s - 2, z0 + s - 2, y0, s - 5, s - 6, s - 6, STAIR, TILE, BRICK, rail=WALL)
    for (face, y) in door_faces:
        mx, mz = x0 + s // 2, z0 + s // 2
        x, z = {"north": (mx, z0), "south": (mx, z0 + s - 1), "west": (x0, mz), "east": (x0 + s - 1, mz)}[face]
        side = (1, 0) if face in ("north", "south") else (0, 1)
        for k in (-1, 0, 1):
            for up in (1, 2, 3): R.air(x + side[0] * k, y + up, z + side[1] * k)
    for k in (0, s - 1):
        for j in (0, s - 1): post(R, x0 + k, z0 + j, y0 + 1, top)
    return gy


def ice_rampart(v=0):
    """The Ice Rampart (large, elite): the prison's curtain wall from the inside, where the glacier has broken over it. A court of trodden snow
    49 long, the wall along its north side with a wall-walk eleven up between two towers; each tower holds a spiral stair from the court to the
    walk. Between the towers the gatehouse: a portcullis of black steel let down, its winch room on the walk. The glacier has poured over the
    wall's east end and buried the court's corner in ice. South of the court, a lean-to of the old guard (racks, a brazier, crates). Doors:
    south (court), west (wall-walk), east (court, past the ice)."""
    W, H, D = 49, 22, 37
    R = room(W, H, D, 9102, v)
    R.carve(1, 2, 1, W - 2, H - 3, D - 2)
    for x in range(1, W - 1):
        for z in range(1, D - 1):
            R.mix(x, 1, z, [("snow_block", 4), ("gravel", 1), (CA + "stone_tiles", 1)] if z > 12 else TILE)
    WY = 11
    # the curtain wall: solid from the floor to the walk (z 1-7), the walk on top (z 3-7) with a parapet at z 8 (the court side)
    for x in range(1, W - 1):
        for z in range(1, 8):
            for y in range(2, WY): R.mix(x, y, z, BRICK)
            R.mix(x, WY, z, TILE)
        R.set(x, WY + 1, 8, WALL) if x % 4 else R.set(x, WY + 1, 8, FROST)
        R.mix(x, WY, 8, BRICK)
        for y in range(2, WY): R.mix(x, y, 8, BRICK) if (x % 6) else R.set(x, y, 8, PILLAR, axis="y")
    for x in range(1, W - 1):
        for z in range(1, 3): R.mix(x, WY + 1, z, BRICK); R.set(x, WY + 2, z, WALL) if x % 2 else None
    # two towers astride the wall, spirals from the court to the walk
    t1 = tower(R, 6, 5, 9, 1, WY + 6, door_faces=[("south", 1), ("east", WY), ("west", WY)])
    t2 = tower(R, 34, 5, 9, 1, WY + 6, door_faces=[("south", 1), ("west", WY)])
    for (x0,) in ((6,), (34,)):                                                        # the tower floor at the walk's height round the spiral's top
        pass
    # the gatehouse between the towers: a passage through the wall, its portcullis let down, a winch room on the walk
    for x in range(21, 28):
        for z in range(1, 9):
            for y in range(2, 7): R.air(x, y, z)
            R.mix(x, 1, z, TILE)
    for x in range(21, 28): R.set(x, 6, 8, BEAM, axis="x")
    for x in range(22, 27):
        for y in range(2, 6): R.set(x, y, 7, STEEL)
    for x in range(21, 28):
        for z in range(1, 9): R.mix(x, 7, z, BRICK)
    for x in (21, 27):
        for z in range(1, 9):
            for y in range(2, 7): R.mix(x, y, z, BRICK)
    for (x, z) in ((23, 3), (25, 3)): R.set(x, 2, z, "barrel", facing="up")
    R.set(24, 2, 2, "grindstone", face="floor", facing="north")
    for x in range(22, 27):
        for z in range(3, 7): R.air(x, WY + 1, z); R.air(x, WY + 2, z)
    for y in range(WY + 1, WY + 4):
        for x in (21, 27): R.mix(x, y, 3, BRICK); R.mix(x, y, 6, BRICK)
    for x in range(21, 28): R.mix(x, WY + 4, 3, BRICK); R.mix(x, WY + 4, 6, BRICK)
    R.set(24, WY + 1, 4, "chain", axis="y") if False else None
    for y in range(WY - 3, WY + 1): R.set(24, y, 7, "chain", axis="y") if R.is_air(24, y, 7) else None
    R.set(24, WY + 1, 5, "spruce_log", axis="x"); R.set(23, WY + 1, 5, "spruce_fence"); R.set(25, WY + 1, 5, "spruce_fence")
    # the glacier over the east end: ice heaped from the walk down into the court's corner, a slope a player walks down from the walk
    cells = BG.paint(W, D, [("ell", 44, 13, 7, 6, 8)], border=1)
    for (x, z), h in cells.items():
        if h is None: continue
        d = ((x - 44) / 7.0) ** 2 + ((z - 13) / 6.0) ** 2
        hh = max(1, int(round(WY - 1 - d * 9)))
        for y in range(2, hh + 1): R.mix(x, y, z, ICE)
    for (x, z, n) in ((40, 10, 3), (46, 16, 2), (43, 12, 4)): icicle(R, x, top_air(R, x, z), z, n)
    # the guards' lean-to on the court's south side
    for x in range(14, 30):
        R.set(x, 6, 32, "spruce_slab", type="bottom") if True else None
        for y in range(2, 6): R.set(x, y, 35, "spruce_planks") if x % 5 else R.set(x, y, 35, "spruce_log", axis="y")
    for x in range(14, 30, 5):
        for y in range(2, 6): R.set(x, y, 31, "spruce_fence")
    for x in range(14, 30):
        for z in range(31, 35): R.set(x, 6, z, "spruce_slab", type="bottom")
    for x in (16, 18, 20): R.set(x, 2, 34, "barrel", facing="up")
    dec.crates(R, 26, 2, 34, 2); dec.crates(R, 28, 2, 33, 1)
    brazier(R, 23, 2, 33)
    for z in (33, 34): cot(R, 15, 1, z, "x") if z == 33 else None
    for x in range(14, 30, 2): R.set(x, 4, 34, "iron_trapdoor", facing="north", half="top", open="true") if x % 4 == 0 else None
    # the court: stocks, a dead fire, sleds, drifts against the wall, lamp posts
    for (x, z) in ((12, 20), (36, 22), (24, 26)): post_lamp(R, x, 1, z, 3)
    for (x, z) in ((30, 18), (31, 18)): R.set(x, 2, z, "spruce_slab", type="bottom")
    R.set(18, 2, 24, "campfire", lit="false", facing="north")
    for (x, z, h) in ((2, 10, 2), (3, 11, 1), (16, 9, 1), (30, 9, 2), (31, 10, 1), (2, 34, 3), (3, 35, 2), (46, 34, 2)): drift(R, x, 1, z, h)
    for (x, z) in ((10, 28), (38, 28), (24, 16)): spike(R, x, z, 1, 3, True)
    for (x, z) in ((12, 14), (36, 14), (24, 30), (6, 26), (42, 26)): cold_light(R, x, H - 3, z, 3)
    R.door("south", 24, 1); R.door("east", 26, 1); R.door("west", 4, WY)
    for (x, y, z, w) in ((24, 2, 20, "melee"), (14, 2, 24, "melee"), (34, 2, 26, "brute"), (16, WY + 1, 5, "ranged"), (30, WY + 1, 5, "ranged"), (24, WY + 1, 5, "support"),
                         (40, 2, 30, "skirmisher")): R.marker(x, y, z, w)
    return R


# ---- the Frozen Temple -------------------------------------------------------------------------------------------------------------
def frozen_temple(v=0):
    """The Frozen Temple (large; combat, treasure): a temple older than the prison, half swallowed by the glacier. A nave 41 long under a vault,
    aisles behind colonnades of ice-cased pillars with galleries over them, an apse at the east end where an altar stands on a stepped dais under
    the glacier's light; under the nave a crypt of low vaults reached by a stair from each aisle, and off the crypt, behind a fallen screen, a
    reliquary the prison's builders never found (its own stair down from a cracked tomb). Doors: west (the nave), north (the north gallery),
    south (the crypt)."""
    W, H, D = 41, 22, 31
    R = room(W, H, D, 9103, v, shell=[("stone_bricks", 4), (FROST, 3), ("packed_ice", 2), ("cracked_stone_bricks", 1)])
    NY, CY = 6, 1                                                                       # nave floor, crypt floor
    # the crypt: low vaults under the whole nave, piers every 4
    R.carve(2, CY + 1, 4, 34, NY - 1, 26)
    tiles(R, 2, 4, 34, 26, CY)
    for x in range(4, 34, 4):
        for z in range(6, 26, 4):
            for y in range(CY + 1, NY): R.set(x, y, z, PILLAR, axis="y")
    for x in range(3, 34, 4):
        for z in (5, 25):
            R.set(x, CY + 1, z, "spruce_slab", type="bottom") if False else None
    for (x, z, al) in ((6, 8, "x"), (14, 8, "x"), (22, 8, "x"), (6, 22, "x"), (14, 22, "x"), (22, 22, "x"), (30, 12, "z"), (30, 18, "z")):
        for k in range(3):
            xx, zz = (x + k, z) if al == "x" else (x, z + k)
            R.set(xx, CY + 1, zz, "polished_andesite")
        R.set(x + (1 if al == "x" else 0), CY + 2, z + (0 if al == "x" else 1), "skeleton_skull", rotation=4) if (x + z) % 3 == 0 else None
    # the nave floor over it
    for x in range(1, W - 1):
        for z in range(1, D - 1):
            for y in range(NY + 1, H - 2): R.air(x, y, z)
    for x in range(1, W - 1):
        for z in range(1, D - 1): R.mix(x, NY, z, TILE) if 9 <= z <= 21 else R.mix(x, NY, z, BRICK if x > 34 else TILE)
    BG.vault(R, 1, 9, W - 2, 21, 13, 6, axis="x")
    for x in range(1, W - 1):
        for z in range(1, D - 1):
            if R.is_air(x, H - 2, z): R.mix(x, H - 2, z, BRICK)
    # colonnades: ice-cased pillars at z 8 and 22, galleries at 12 over the aisles (z 1-7, 23-29)
    for x in range(3, 36, 4):
        for z in (8, 22):
            for y in range(NY + 1, 13): R.set(x, y, z, PILLAR, axis="y")
            for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                for y in range(NY + 1, NY + 3): R.set(x + dx, y, z + dz, "packed_ice") if (x + dz) % 2 == 0 else None
    for (z0, z1, rz) in ((1, 7, 8), (23, 29, 22)):
        for x in range(1, 36):
            for z in range(z0, z1 + 1): R.mix(x, 12, z, TILE)
            for y in range(13, 16):
                for z in range(z0, z1 + 1): R.air(x, y, z)
            R.set(x, 13, rz, WALL) if x % 4 != 3 else None
            R.mix(x, 12, rz, BRICK) if x % 4 != 3 else None
    for x in range(1, 36):
        for z in (7, 23):
            pass
    R.flight(33, 2, "west", NY, 12, width=3, name=STAIR)                                   # north aisle up to its gallery
    R.flight(27, 26, "east", NY, 12, width=3, name=STAIR)                                  # south aisle up to its gallery
    for x in range(27, 33):
        for z in range(26, 29):
            for y in range(NY + 1, 12):
                if not R.get(x, y, z).endswith("stairs"): R.mix(x, y, z, BRICK) if y < NY + 1 + (x - 26) else None
    # the stairs down to the crypt: from each aisle's west end
    R.flight(9, 3, "west", CY, NY, width=3, name=STAIR) if False else None
    for (sx, sz, f) in ((10, 3, "west"), (10, 25, "west")):
        dx = -1
        for k in range(NY - CY):
            for w in range(3):
                x, z = sx + dx * k, sz + w
                R.set(x, NY - k, z, STAIR, facing="east")
                for y in range(NY - k + 1, NY + 3): R.air(x, y, z)
                for y in range(CY + 1, NY - k): R.mix(x, y, z, BRICK)
        for w in range(3):
            x, z = sx + dx * (NY - CY), sz + w
            R.set(x, CY, z, CA + "stone_tiles")
            for y in range(CY + 1, CY + 4): R.air(x, y, z)
        for x in range(sx - (NY - CY) - 1, sx + 1):
            for w in range(3):
                for y in range(CY + 1, NY - (sx - x)):
                    pass
    for x in range(3, 11):
        for z in (3, 4, 5, 25, 26, 27):
            for y in range(CY + 1, CY + 4):
                if R.get(x, y, z) in ("minecraft:stone_bricks", FROST, "minecraft:packed_ice", "minecraft:cracked_stone_bricks") and x <= 10 - (NY - CY) + 0:
                    R.air(x, y, z)
    # the apse: the east end, a dais of three steps, the altar, glacier ice pouring in behind it
    for x in range(35, W - 1):
        for z in range(9, 22): R.mix(x, NY, z, TILE)
    R.platform(35, 11, 38, 19, NY + 1, top=TILE, rail=False)
    R.platform(36, 13, 38, 17, NY + 2, top=TILE, rail=False)
    for z in range(11, 20): R.stairs(34, NY + 1, z, "east", name=STAIR)
    for z in range(13, 18): R.stairs(35, NY + 2, z, "east", name=STAIR)
    R.set(37, NY + 3, 15, CA + "chiseled_stone_brick_pillar", axis="y"); R.set(37, NY + 4, 15, "soul_campfire", lit="true", facing="west")
    for (x, z) in ((37, 13), (37, 17)): R.set(x, NY + 3, z, "candle", candles=3, lit="true")
    for z in range(9, 22):
        for y in range(NY + 1, NY + 12): R.mix(W - 2, y, z, ICE)
    for z in range(10, 21, 3): ice(R, W - 3, NY + 3, NY + 9, z)
    # the reliquary: off the crypt's south-east, behind a fallen screen; its way is a gap in the screen and a short stair down
    R.carve(30, CY - 0, 26, 36, CY + 3, 29) if False else None
    for x in range(33, 38):
        for z in range(23, 29):
            for y in range(CY + 1, CY + 4): R.air(x, y, z)
            R.mix(x, CY, z, TILE)
    for x in range(33, 38): R.mix(x, CY + 1, 22, BRICK) if x != 35 else None
    for x in range(33, 38):
        for y in (CY + 2, CY + 3): R.mix(x, y, 22, BRICK) if x not in (35,) else None
    for z in range(23, 29): R.mix(32, CY + 1, z, BRICK) if z != 26 else None
    R.set(35, CY + 1, 27, "chest", facing="north"); R.set(34, CY + 1, 28, "barrel", facing="up"); R.set(36, CY + 1, 28, "barrel", facing="up")
    dec.urn(R, 33, CY + 1, 24); dec.candles(R, 37, CY + 1, 24, 3); dec.skulls(R, 37, CY + 1, 27)
    for x in (34, 36): R.set(x, CY + 1, 22, "cracked_stone_bricks")
    # lights: lanterns down the nave, candles on gallery rails, icicles from the vault
    for x in range(5, 34, 7): cold_light(R, x, top_air(R, x, 15), 15, 3)
    for (x, z) in ((6, 15), (20, 15), (28, 11), (14, 24)): cold_light(R, x, NY - 1, z if z < 20 else 16, 1) if False else None
    for x in range(6, 34, 8): R.set(x, CY + 3, 15, "soul_lantern", hanging="true") if R.is_air(x, CY + 3, 15) else None
    for (x, z, n) in ((12, 12, 3), (24, 18, 4), (30, 13, 2), (18, 16, 2)): icicle(R, x, top_air(R, x, z), z, n)
    for (x, z) in ((5, 3), (20, 27)): dec.web(R, x, 15, z)
    R.door("west", 15, NY); R.door("north", 20, 12); R.door("south", 16, CY)
    for (x, y, z, w) in ((18, NY + 1, 15, "melee"), (28, NY + 1, 13, "melee"), (37, NY + 3, 14, "brute"), (12, 13, 4, "ranged"), (22, 13, 26, "ranged"),
                         (16, CY + 1, 15, "melee"), (26, CY + 1, 11, "skirmisher")): R.marker(x, y, z, w)
    return R


# ---- the Frozen Falls ------------------------------------------------------------------------------------------------------------------
def frozen_falls(v=0):
    """The Frozen Falls (vertical): a shaft 27 across where a river froze as it fell. The fall is a ribbon of ice down the north wall; round
    the other walls, five terraces of packed snow on the shaft's masonry ledges climb it, each joined to the next by a flight that starts on
    the terrace below (south strip at 8, west at 15, north at 22, east at 29, south again at 36). At the bottom a frozen pool. Doors: south at
    the bottom and at the top, west on the second terrace, north on the third."""
    W, H, D = 27, 44, 27
    R = room(W, H, D, 9104, v, shell=GLACIER)
    R.carve(2, 2, 2, W - 3, H - 3, D - 3)
    for x in range(2, W - 2):
        for z in range(2, D - 2): R.mix(x, 1, z, [("packed_ice", 2), ("blue_ice", 1), ("ice", 2)])
    terr = [(8, (2, 19, 24, 24)), (15, (2, 2, 7, 18)), (22, (8, 2, 24, 7)), (29, (19, 8, 24, 24)), (36, (8, 19, 18, 24))]
    for (y, (x0, z0, x1, z1)) in terr:                                                    # each a ledge three thick on the shaft's wall
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                for yy in range(y - 2, y): R.mix(x, yy, z, BRICK)
                R.mix(x, y, z, SNOWF)
        for x in range(x0, x1 + 1):                                                       # the ledge's lip, a corbel course under it
            for z in range(z0, z1 + 1):
                edge = [(x + a, z + b) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)) if 2 <= x + a <= 24 and 2 <= z + b <= 24 and not (x0 <= x + a <= x1 and z0 <= z + b <= z1)]
                if edge and R.is_air(x, y - 3, z): R.set(x, y - 3, z, STAIR, facing={(1, 0): "west", (-1, 0): "east", (0, 1): "north", (0, -1): "south"}[(edge[0][0] - x, edge[0][1] - z)], half="top")
    for x in range(9, 18):                                                                 # the fall
        for y in range(2, 21): R.mix(x, y, 2, CRYSTAL)
        for y in range(2, 6): R.mix(x, y, 3, CRYSTAL) if x % 2 else None
    R.flight(10, 12, "south", 1, 8, width=2, name=STAIR)                                   # floor -> south terrace
    R.flight(5, 23, "north", 8, 15, width=2, name=STAIR)                                   # south -> west terrace
    R.flight(3, 3, "east", 15, 22, width=2, name=STAIR)                                    # west -> north terrace
    R.flight(22, 3, "south", 22, 29, width=2, name=STAIR)                                  # north -> east terrace
    R.flight(23, 20, "west", 29, 36, width=2, name=STAIR)                                  # east -> the top
    for (x, z) in ((13, 13), (8, 12), (18, 14)): cold_light(R, x, H - 4, z, 3)
    for (x, z, n) in ((12, 12, 4), (16, 16, 4), (10, 9, 3)): icicle(R, x, H - 4, z, n)
    for (y, (x0, z0, x1, z1)) in terr:
        for (x, z) in ((x0, z0), (x1, z1)):
            if R.is_air(x, y + 1, z) and R.is_air(x, y + 2, z): R.set(x, y + 1, z, "soul_campfire", lit="true", facing="north")
    for (x, z) in ((14, 6), (6, 14), (20, 16)): spike(R, x, z, 1, 3)
    R.door("south", 13, 1); R.door("south", 13, 36); R.door("west", 10, 15); R.door("north", 15, 22)
    return R


# ---- the Crevasse Bridges ----------------------------------------------------------------------------------------------------------
def crevasse_bridges(v=0):
    """The Crevasse Bridges (large, vertical, elite): a crack in the glacier 51 long and 25 deep. Ledges of the prison's masonry run along both
    sides at fifteen up; three bridges cross between them: a frosted-brick arch, a spruce trestle, and one that fell, its stub on each side. A
    long ramp of packed snow comes down the west end to the crevasse floor, where a frozen stream runs between boulders, and a stair climbs
    back up the east end. Doors: west and east on the north ledge, south at the floor's middle."""
    W, H, D = 51, 30, 25
    R = room(W, H, D, 9105, v, shell=GLACIER)
    LY = 15
    for x in range(1, W - 1):
        for z in range(1, D - 1):
            for y in range(2, H - 3): R.air(x, y, z)
            if z <= 6 or z >= 18:
                for y in range(1, LY): R.mix(x, y, z, GLACIER)
                R.mix(x, LY, z, TILE if z <= 6 else SNOWF)
            else:
                R.mix(x, 1, z, [("packed_ice", 3), ("blue_ice", 1), ("ice", 2)] if 11 <= z <= 13 else SNOWF)
    for x in range(1, W - 1):                                                            # the ledges' masonry faces and rails
        for y in range(5, LY + 1): R.mix(x, y, 6, BRICK); R.mix(x, y, 18, GLACIER)
        R.set(x, LY + 1, 7, WALL) if x % 6 else R.set(x, LY + 1, 7, PILLAR, axis="y")
        R.mix(x, LY, 7, BRICK)
    # the arch bridge (x 12-14), the trestle (x 28-30), the fallen bridge's stubs (x 40-42)
    for x in range(12, 15):
        for z in range(7, 18):
            R.mix(x, LY, z, BRICK)
            d = abs(z - 12.5)
            for y in range(LY - 1, LY - 4 + int(d // 2), -1): R.mix(x, y, z, BRICK)
    for z in range(7, 18): R.set(11, LY + 1, z, WALL); R.set(15, LY + 1, z, WALL)
    for x in range(28, 31):
        for z in range(7, 18): R.set(x, LY, z, "spruce_planks")
    for z in range(7, 18): R.set(27, LY + 1, z, "spruce_fence"); R.set(31, LY + 1, z, "spruce_fence")
    for z in (9, 12, 15):
        for x in (28, 30): BG.post_down(R, x, LY - 1, z, ("spruce_log", {"axis": "y"}))
    for x in range(40, 43):
        for z in (7, 8, 17): R.mix(x, LY, z, BRICK)
    for (x, z) in ((40, 10), (42, 12), (41, 14), (39, 11)): R.mix(x, 2, z, BRICK); R.mix(x, 3, z, BRICK) if (x + z) % 2 else None
    for x in (11, 15, 27, 31, 39, 43): R.air(x, LY + 1, 7); R.air(x, LY + 1, 18) if False else None
    for x in range(12, 15): R.air(x, LY + 1, 7)
    for x in range(28, 31): R.air(x, LY + 1, 7)
    # the ramp down the west end: from the north ledge at x 2-4, along z 8-10 eastward down to the floor
    for k in range(LY - 1):
        for z in (8, 9, 10):
            x = 2 + k
            R.set(x, LY - k, z, STAIR, facing="west")
            for y in range(2, LY - k): R.mix(x, y, z, GLACIER)
            for y in range(LY - k + 1, LY - k + 4): R.air(x, y, z)
    for x in range(2, 5): R.air(x, LY + 1, 7); R.mix(x, LY, 7, TILE)
    for z in (8, 9, 10): R.mix(1, LY, z, TILE)
    # the stair up the east end: from the floor to the south ledge, climbing east along z 14-16
    R.flight(34, 15, "east", 1, LY, width=2, name=STAIR)
    for x in range(34, 49):
        for z in (15, 16):
            for y in range(1, R.sy - 3):
                pass
    for x in range(48, 50):
        for z in range(15, 18): R.mix(x, LY, z, SNOWF)
    # the floor: a frozen stream, boulders, the bones of something that fell
    for (x, z, r) in ((20, 10, 1), (36, 13, 1), (24, 15, 1), (8, 15, 1), (45, 10, 1)):
        for dx in range(-r, r + 1):
            for dz in range(-r, r + 1): R.mix(x + dx, 2, z + dz, GLACIER); R.mix(x, 3, z, GLACIER)
    dec.bones(R, 41, 2, 12); dec.skulls(R, 22, 2, 9)
    for (x, z) in ((6, 3), (20, 3), (34, 3), (46, 3), (10, 21), (24, 21), (40, 21)): post_lamp(R, x, LY, z, 2)
    for (x, z, n) in ((18, 12, 4), (33, 11, 3), (44, 14, 4), (9, 12, 3)): icicle(R, x, H - 4, z, n)
    for (x, z) in ((5, 3), (45, 4)): dec.crates(R, x, LY + 1, z, 2)
    R.door("west", 4, LY); R.door("east", 4, LY); R.door("south", 25, LY)
    for (x, y, z, w) in ((20, 2, 12, "melee"), (30, 2, 11, "brute"), (13, LY + 1, 12, "melee"), (29, LY + 1, 12, "skirmisher"), (8, LY + 1, 3, "ranged"),
                         (38, LY + 1, 21, "ranged"), (24, LY + 1, 20, "ranged")): R.marker(x, y, z, w)
    return R


# ---- small rooms ---------------------------------------------------------------------------------------------------------------------
def hunters_lodge(v=0):
    """The Hunters' Lodge (small; rest, treasure): the cabin of the people who hunted on the glacier before the prison, buried whole. Spruce
    walls, a cold hearth of stone, bunks under a loft, pelts on the floor, a rack of spears; the loft (reached by a ladder) is the store.
    Doors: south (floor), west (floor), north (loft)."""
    W, H, D = 15, 11, 15
    R = room(W, H, D, 9106, v, shell=GLACIER)
    R.carve(2, 2, 2, 12, 8, 12)
    for x in range(2, 13):
        for z in range(2, 13): R.set(x, 1, z, "spruce_planks")
    for x in range(2, 13):
        for y in range(2, 8): R.set(x, y, 2, "spruce_log", axis="y") if x in (2, 12) else R.set(x, y, 2, "spruce_planks")
    for z in range(2, 13):
        for y in range(2, 8): R.set(12, y, z, "spruce_planks") if z not in (2, 12) else None
    R.balcony(2, 2, 12, 5, 5, deck="spruce_planks", rail=True, posts=5)
    BG.ladder(R, 11, 6, 1, 5, "south", back="spruce_planks")
    for (x, z) in ((3, 3), (5, 3)): R.set(x, 6, z, "barrel", facing="up")
    dec.crates(R, 9, 6, 3, 2); dec.sack(R, 7, 6, 3)
    for z in (8, 9, 10): R.mix(12, 2, z, "cobblestone"); R.mix(12, 3, z, "cobblestone")
    R.set(11, 2, 9, "campfire", lit="false", facing="west")
    for y in range(4, 8): R.set(12, y, 9, "cobblestone")
    for (x, z) in ((4, 9), (5, 9), (4, 10), (5, 10), (7, 11), (8, 11)): R.set(x, 2, z, "white_carpet")
    cot(R, 3, 1, 7, "x"); cot(R, 3, 1, 12 - 1, "x")
    for z in (8, 9): R.set(2, 3, z, "iron_trapdoor", facing="east", half="top", open="true")
    R.set(9, 2, 8, "spruce_stairs", facing="west"); R.set(8, 2, 8, "spruce_slab", type="top"); R.set(8, 3, 8, "soul_lantern")
    dec.urn(R, 3, 2, 12 - 2)
    lantern(R, 7, 8, 7, 1)
    R.door("south", 7, 1); R.door("west", 9, 1); R.door("north", 8, 5)
    for (x, y, z, w) in ((6, 2, 8, "melee"), (9, 2, 10, "melee"), (4, 6, 4, "ranged"), (10, 2, 5, "skirmisher")): R.marker(x, y, z, w)
    return R


def oubliette(v=0):
    """The Oubliette (small, hidden: treasure, curse): a forgotten cell the prison dropped prisoners into, a bottle-shaped pit under a grate.
    The way down is a ladder its last keeper hung; at the bottom, a chest of what was taken from them, bones, shackles. Doors: north and east
    at the grate's level, west at the bottom."""
    W, H, D = 11, 15, 11
    R = room(W, H, D, 9107, v)
    R.carve(1, 9, 1, 9, 12, 9)
    tiles(R, 1, 1, 9, 9, 8)
    for x in range(3, 8):
        for z in range(3, 8):
            for y in range(2, 9): R.air(x, y, z)
    for x in range(2, 9):
        for z in range(2, 9):
            if x in (2, 8) or z in (2, 8):
                for y in range(2, 6): R.air(x, y, z)
    tiles(R, 2, 2, 8, 8, 1)
    for x in range(4, 7):
        for z in range(4, 7): R.set(x, 8, z, "iron_bars")
    R.set(5, 8, 3, "air")
    BG.ladder(R, 5, 3, 1, 8, "south", back=FROST)
    for (x, z, f) in ((2, 4, "east"), (8, 6, "west"), (6, 8, "north"), (4, 2, "south")): shackles(R, x, 1, z, f)
    R.set(7, 2, 7, "chest", facing="west"); dec.bones(R, 3, 2, 7); dec.skulls(R, 7, 2, 3); dec.candles(R, 3, 2, 3, 2)
    lantern(R, 5, 12, 5, 2)
    R.door("north", 5, 8); R.door("east", 5, 8); R.door("west", 5, 1)
    for (x, y, z, w) in ((5, 2, 5, "brute"), (3, 9, 3, "melee"), (7, 9, 7, "melee"), (3, 2, 5, "melee")): R.marker(x, y, z, w)
    return R


# ---- the Glacier Throne (boss_arena_b) ------------------------------------------------------------------------------------------------
def glacier_throne(v=0):
    """The Glacier Throne (the boss room's second form, boss_arena_b): the same 81-square box and south doorway as the Frozen Chapel, drawn as
    a glacier cavern. Three terraces of trodden snow ring a frozen lake; in the lake an island of the prison's masonry holds a throne of ice
    under a hanging crown of icicles. Eight ice spires stand on the terraces (cover from the boss's casts), the lake's ice is broken into floes
    near the island (a swim), and a ring of black-steel braziers lights the throne. Every terrace is reached by a broad flight."""
    S, H, M = 81, 34, 40
    P = FRZ
    R = FRoom(S, H, S, 4501, v, P)
    for x in range(S):
        for y in range(H):
            for z in range(S): R.set(x, y, z, "packed_ice" if (x * 7 + y * 3 + z * 5) % 11 else "blue_ice")
    BG.dome(R, M, M, 42, 42, 2, 30)
    for x in range(S):
        for z in range(S):
            d = math.hypot(x - M, z - M)
            if d > 38: continue
            h = 1 if d < 22 else 3 if d < 28 else 5 if d < 33 else 7
            for y in range(1, h): R.set(x, y, z, "packed_ice")
            R.set(x, h, z, "snow_block" if d >= 22 else ("packed_ice" if (x + z) % 4 else "blue_ice"))
            for y in range(h + 1, h + 5): R.air(x, y, z)
            if 13 < d < 17 and (x * 3 + z) % 5 == 0: R.set(x, 1, z, "water")
    for (r, y0) in ((22, 1), (28, 3), (33, 5)):
        for face, (dx, dz) in FACES.items():
            for side in (-9, 9):
                rx, rz = -dz, dx
                sx, sz = M + dx * (r - 2) * (-1) * -1 + rx * side, M + dz * (r - 2) * (-1) * -1 + rz * side
                sx, sz = M + dx * (r - 1) + rx * side, M + dz * (r - 1) + rz * side
                f = {"north": "north", "south": "south", "west": "west", "east": "east"}[face]
                R.flight(sx - dx * 1 - rx * 1, sz - dz * 1 - rz * 1, f, y0, y0 + 2, width=3, name=STAIR)
    # the island and the throne
    for x in range(S):
        for z in range(S):
            d = math.hypot(x - M, z - M)
            if d <= 9.5:
                R.mix(x, 2, z, BRICK); R.mix(x, 3, z, TILE if d <= 8.5 else BRICK)
    for face, (dx, dz) in FACES.items():
        rx, rz = -dz, dx
        R.flight(M - dx * 11 - rx * 1, M - dz * 11 - rz * 1, face, 1, 3, width=3, name=STAIR)
    for z in range(M - 2, M - 5, -1):
        for x in range(M - 1, M + 2): R.mix(x, 4, z, CRYSTAL)
    R.set(M, 4, M - 1, STAIR, facing="north")
    for y in range(5, 9): R.mix(M - 1, y, M - 3, CRYSTAL); R.mix(M + 1, y, M - 3, CRYSTAL)
    for y in range(5, 11): R.mix(M, y, M - 3, CRYSTAL)
    for k in range(8):
        a = math.radians(45 * k)
        bx, bz = round(M + 7 * math.cos(a)), round(M + 7 * math.sin(a))
        if abs(bx - M) <= 1 or abs(bz - M) <= 1: continue
        brazier(R, bx, 4, bz)
    # eight spires on the terraces
    for k in range(8):
        a = math.radians(45 * k + 22.5)
        sx, sz = round(M + 30.5 * math.cos(a)), round(M + 30.5 * math.sin(a))
        fy = floor_y(R, sx, sz)
        if fy: BG.column_disc(R, sx, sz, 1.6, fy + 1, fy + 14, CRYSTAL); icicle(R, sx, fy + 15, sz, 3, up=True)
    for k in range(12):                                                               # the crown of icicles over the throne
        a = math.radians(30 * k)
        x, z = round(M + 5 * math.cos(a)), round(M + 5 * math.sin(a))
        icicle(R, x, top_air(R, x, z), z, 4)
    for k in range(16):
        a = math.radians(22.5 * k)
        x, z = round(M + 24 * math.cos(a)), round(M + 24 * math.sin(a))
        cold_light(R, x, top_air(R, x, z), z, 4)
    for z in range(S - 4, S):
        for x in range(M - 2, M + 3):
            for y in range(2, 6): R.air(x, y, z)
            R.set(x, 1, z, CA + "stone_tiles")
    R.flight(M - 1, S - 3, "north", 1, 7, width=3, name=STAIR)                        # the way in climbs onto the outer terrace
    R.door("south", M, 1, main=True)
    return R


# ---- ports from Epic Structures' ice dungeon -----------------------------------------------------------------------------------------
def frost_remap(n, p, x, y, z):
    """Epic's ice dungeon as the Frozen Prison's: its stone bricks take frosted bricks through them, its lights go cold (soul fire), water
    freezes, powder snow (an unmarked fall) becomes packed snow, its flowers and grass are gone under the ice."""
    s = n.split(":")[-1]
    if s == "stone_bricks": return (DP.pick(BRICK, x, y, z), {})
    if s == "cracked_stone_bricks": return (DP.pick([("cracked_stone_bricks", 3), (FROST, 1)], x, y, z), {})
    if s in ("torch",): return ("minecraft:soul_torch", {})
    if s == "wall_torch": return ("minecraft:soul_wall_torch", p)
    if s == "lantern": return ("minecraft:soul_lantern", p)
    if s == "campfire": return ("minecraft:soul_campfire", p)
    if s == "water": return ("minecraft:ice", {})
    if s == "powder_snow": return ("minecraft:snow_block", {})
    if s in ("grass", "short_grass", "tall_grass", "fern", "large_fern", "dandelion", "poppy"): return None
    if s == "polished_andesite" and DP.h(x, y, z) < 0.3: return (CA + "stone_tiles", {})
    return (n, p)


PORTS = {
    # name: (file, box or None, extra doors [(face, along, y)], role note)
    "buried_hamlet": (EPIC + "large_ice_rooms/large_ice_room7.nbt", (0, 0, 0, 47, 32, 47), []),      # the glacier's top cut off: the cavity is the room
    "frost_colonnade": (EPIC + "large_ice_rooms/large_ice_room10.nbt", None, []),
    "glacial_gorge": (EPIC + "large_ice_rooms/large_ice_room6.nbt", None, []),
    "ice_vaults": (EPIC + "medium_ice_rooms/medium_ice_room2.nbt", None, []),
    "long_ice_hall": (EPIC + "large_ice_rooms/large_ice_room14.nbt", None, []),
}


def trim_box(path):
    """The box of a template's blocks, a block of margin kept at the top for the seal."""
    import room_check as rc
    size, g, _, _, _ = rc.load(os.path.join(DP.REFS, path))
    ys = [p[1] for p in g]
    return (0, 0, 0, size[0] - 1, min(size[1] - 1, max(ys) + 1), size[2] - 1)


def ported(name):
    path, box, extra = PORTS[name]
    p = DP.Port(path, abs(hash(name)) % 10000, FRZ, remap=frost_remap, box=box or trim_box(path), room_cls=FRoom)
    R = p.room
    p.seal(GLACIER)
    doors = DP.second_door(p, p.doorways_from_jigsaws()) + list(extra)
    for d in doors: DP.door_through(R, *d)
    DP.finish(R, name)
    return R


ROOMS = {"glacier_heart": glacier_heart, "ice_rampart": ice_rampart, "frozen_temple": frozen_temple, "frozen_falls": frozen_falls,
         "crevasse_bridges": crevasse_bridges, "hunters_lodge": hunters_lodge, "oubliette": oubliette, "boss_arena_b": glacier_throne}
CHECK = {"boss_arena_b": dict(max_open=1.0, min_reach=0.8, show=("flat",)), "glacier_heart": dict(max_open=0.35), "ice_rampart": dict(max_open=0.3),
         "frozen_temple": dict(max_open=0.3), "crevasse_bridges": dict(max_open=0.3), "frozen_falls": dict(max_open=0.3)}
PORT_CHECK = dict(max_open=0.3, min_reach=0.85)


def make(name, draft=None):
    if name in PORTS:
        R = ported(name); chk = PORT_CHECK
    else:
        R = ROOMS[name](0); chk = {"max_open": 0.25, **CHECK.get(name, {})}
    F.connect(R)
    auto_markers(R)
    check(R, name, **chk)
    R.write(F.FOLDER, name, path=os.path.join(draft, name + ".nbt") if draft else None)
    return R


if __name__ == "__main__":
    a = argparse.ArgumentParser(); a.add_argument("rooms", nargs="*"); a.add_argument("--draft"); a.add_argument("--keep-going", action="store_true")
    o = a.parse_args()
    if o.draft: os.makedirs(o.draft, exist_ok=True)
    bad = []
    for name in (o.rooms or list(ROOMS) + list(PORTS)):
        try: make(name, o.draft)
        except SystemExit as e:
            if not o.keep_going: raise
            print(f"!! {name}: {str(e)[-600:]}"); bad.append(name)
    if bad: raise SystemExit(f"failed: {bad}")
