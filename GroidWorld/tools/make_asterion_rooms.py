"""The memory delve's second room set, the Labyrinth of Asterion: Asterion's own rooms (DarkFox and Kronoz, with permission), ported, and new rooms
built in its style (delve_kit).

    python tools/make_asterion_rooms.py [--jar <Asterion jar>] [room ...]      (from GroidWorld/)

A ported room keeps Asterion's blocks (ours carry an asterion_ prefix; the few we never ported are swapped for near ones), its doorways become the
delve's (a jigsaw in the floor under a 3 wide opening), its spawners spawn spots, its timed traps fire on the room's pulses, and any loft its
builders reached by a vine or a jump gets a ladder (delve_kit.reach_lofts). Asterion's style, read from its catacombs and forge: a wet floor of mud
and ancient stone between ancient-brick walls framed in mazesteel, a second storey of dead-wood lofts and galleries over it, chains, bars and
gates of mazesteel, Greek fire for light, lamenters and skeletons in the niches, barrels and chests stacked, fire traps in the walls. Rooms are
listed in data/groidcinematics/memory/delve/themes.json; structures go to structures/asterion/delve.
"""
import argparse, glob, gzip, io, math, os, sys, zipfile

from delve_kit import Room, Palette, G, C, S, I, build, check, reach_lofts, auto_markers, FACES, OPP
from port_mod_assets import _rd

FOLDER = "asterion/delve"
POOL = "asterion/delve"
STATES = "src/main/resources/assets/groidcinematics/blockstates"
VANILLA = glob.glob(os.path.expanduser("~/.gradle/caches/forge_gradle/minecraft_repo/versions/1.20.1/client-extra.jar"))
A = G + "asterion_"

# ---- the look --------------------------------------------------------------------------------
BRICK = [(A + "ancient_bricks", 12), (A + "ancient_mossy_bricks", 2), (A + "mossy_ancient_stone", 1), (A + "ancient_stone", 1)]
FLOOR = [(A + "ancient_stone", 6), (A + "ancient_bricks", 3), (A + "mossy_ancient_stone", 1)]
STEEL = A + "polished_mazesteel"
DOOR = dict(pillar=(STEEL, {}), lintel=A + "mazesteel_bricks", final=A + "ancient_stone", pool=POOL)
WOOD = [(A + "dead_wood_planks", 5), (A + "ancient_planks", 2)]
WET = [("mud", 4), (A + "ancient_stone", 3), ("packed_mud", 2), (A + "mossy_ancient_stone", 1)]
AST = Palette(
    wall=BRICK, floor=FLOOR, trim=A + "mazesteel_bricks", pillar=(A + "mazesteel_block", {}), stairs=A + "ancient_brick_stairs",
    slab=A + "ancient_brick_slab", rail=A + "ancient_brick_wall", bars=A + "mazesteel_bars", grate=WOOD, deck=WOOD, lamp=A + "greek_fire_lantern",
    hanging=A + "greek_fire_lantern", chain=A + "mazesteel_chain", door=DOOR,
    markers={"melee": "white_concrete", "ranged": "light_gray_concrete", "skirmisher": "gray_concrete", "brute": "black_concrete",
             "flyer": "yellow_concrete", "support": "cyan_concrete"})


def lantern(R, x, y, z, red=False):
    R.set(x, y, z, A + ("red_fire_lantern" if red else "greek_fire_lantern"))


def wall_torch(R, x, y, z, facing, color="greek"):
    R.set(x, y, z, A + color + "_fire_wall_torch", facing=facing, lit="true", top="true")


def vine(R, x, y_top, z, n):
    """A labyrinth vine hanging {n} down from the ceiling at {y_top}; it glows."""
    for i in range(n): R.set(x, y_top - i, z, A + "labyrinth_vine", facing="down", end="true" if i == n - 1 else "false")


def moss(R, cx, y, cz, rad, chance=0.5):
    for x in range(cx - rad, cx + rad + 1):
        for z in range(cz - rad, cz + rad + 1):
            if not R.inside(x, y, z) or math.hypot(x - cx, z - cz) > rad + R.v.uniform(-1, 0.5): continue
            if R.get(x, y, z) == "minecraft:air" or R.get(x, y + 1, z) != "minecraft:air": continue
            k = R.v.random()
            if k < chance * 0.5: R.set(x, y, z, A + "ancient_moss")
            elif k < chance: R.set(x, y + 1, z, A + "ancient_moss_carpet")
            elif k < chance * 1.2: R.set(x, y + 1, z, A + "short_grass")


def bones(R, x, y, z, facing="north"):
    R.set(x, y, z, A + "skeleton", facing=facing)


def trap(R, x, y, z, facing, every, phase, gas=False):
    """An Asterion wall face set in the masonry at (x, y, z) breathing toward {facing}; its pulse cell is the block behind it."""
    R.set(x, y, z, A + ("spewer" if gas else "fire_burst_trap"), facing=facing, triggered="false")
    R.nbt[(x, y, z)] = C({"id": S(A + "timed_trap"), "PeriodSeconds": I(0)})
    dx, dy, dz = {"north": (0, 0, -1), "south": (0, 0, 1), "west": (-1, 0, 0), "east": (1, 0, 0), "up": (0, 1, 0), "down": (0, -1, 0)}[facing]
    bx, by, bz = x - dx, y - dy, z - dz
    if R.is_air(bx, by, bz): R.set(bx, by, bz, A + "ancient_bricks")
    R.pulse(bx, by, bz, every, phase, 4)


def rune(R, x0, y0, z0, n, along, facing):
    """One of Asterion's runes, a 3x3 panel of rune blocks on a wall: {along} is the way its columns run, {facing} the way it looks."""
    for col in range(3):
        for row in range(3):
            x, z = x0 + along[0] * col, z0 + along[1] * col
            R.set(x, y0 + 2 - row, z, A + f"rune_{n}", column=str(col), row=str(row), facing=facing, powered="true")


# ---- porting Asterion's own rooms --------------------------------------------------------------
_reg = None


def registered():
    global _reg
    if _reg is None: _reg = {f[len("asterion_"):-5] for f in os.listdir(STATES) if f.startswith("asterion_")}
    return _reg


_vanilla = None


def vanilla(name):
    global _vanilla
    if _vanilla is None:
        _vanilla = set()
        if VANILLA:
            for n in zipfile.ZipFile(VANILLA[0]).namelist():
                if n.startswith("assets/minecraft/blockstates/"): _vanilla.add(n[29:-5])
    return not _vanilla or name in _vanilla


SPAWN = "spawn"
SWAP = {                                                                                        # Asterion blocks we never ported: a near one, keeping its properties or not
    "heavy_water": ("minecraft:mud", False), "winch": (STEEL, False), "crucible": ("minecraft:lava_cauldron", False),   # heavy water puddles: real water leaves nowhere to stand
    "pedestal": (A + "polished_mazesteel_wall", False), "cursed_brazier_door": (A + "mazesteel_bars", False), "rune_zone_door": ("minecraft:air", False),
    "respawn_obelisk": (STEEL, False), "crystalized_pupae": ("minecraft:air", False), "challenge_spawner": (SPAWN, False), "reward_spawner": (SPAWN, False),
    "explosive_spawner": (SPAWN, False), "tarnished_gold_ore": (A + "shaded_shale_tarnished_gold_ore", False),
    "celestial_gold_ore": (A + "shaded_shale_celestial_gold_ore", False), "timed_trap": (A + "fire_burst_trap", True),
    "dead_wood_fence": ("minecraft:dark_oak_fence", True), **{f"rune_{c}": (A + "ancient_stone", False) for c in "abcdefghijklmnopqrstuvwx"},
}
MC_SWAP = {"pale_oak_button": "minecraft:stone_button", "waxed_weathered_copper_lantern": "minecraft:lantern", "short_grass": "minecraft:grass", "pale_oak_planks": "minecraft:birch_planks"}
EMPTY = {"Items", "LootTable", "LootTableSeed", "item", "components"}


def conv(t, v, fn):
    """A compound read by port_mod_assets (typed triples) in make_keep_rooms' form, every string through {fn}."""
    if t == 8: return fn(v)
    if t == 9: et, items = v; return (et, [conv(et, x, fn) for x in items])
    if t == 10: return {name: (ct, conv(ct, x, fn)) for ct, name, x in v}
    return v


def ours(s):
    if not s.startswith("asterion:"): return s
    p = s[9:]
    return G + "asterion/" + p if "/" in p else A + p


def load(jar, path):
    with zipfile.ZipFile(jar) as z: raw = gzip.decompress(z.read(path))
    f = io.BytesIO(raw); t = f.read(1)[0]; _rd(f, 8)
    return {name: (ct, x) for ct, name, x in _rd(f, t)}


def port(jar, parts, name, seed):
    """Asterion's room from one template, or several laid side by side: [(path, dx, dz), ...]. Returns the Room, its spawners and traps already handled,
    and the jigsaws it had: [(x, y, z, face)]."""
    roots = [(load(jar, p), dx, dz) for p, dx, dz in parts]
    sx = max(r["size"][1][1][0] + dx for r, dx, dz in roots); sy = max(r["size"][1][1][1] for r, _, _ in roots)
    sz = max(r["size"][1][1][2] + dz for r, dx, dz in roots)
    R = Room(sx, sy, sz, seed, 0, AST)
    jigs, spawns, traps, unknown = [], [], [], set()
    for r, dx, dz in roots:
        pal = [{n: (ct, x) for ct, n, x in e} for e in r["palette"][1][1]]
        for b in r["blocks"][1][1]:
            b = {n: (ct, x) for ct, n, x in b}
            x, y, z = b["pos"][1][1]; x += dx; z += dz
            e = pal[b["state"][1]]
            n = e["Name"][1]
            props = {k: x2 for _, k, x2 in e["Properties"][1]} if "Properties" in e else {}
            nb = b.get("nbt")
            ns, _, p = n.partition(":")
            if n == "minecraft:jigsaw":
                jigs.append((x, y, z, props["orientation"].split("_")[0])); R.air(x, y, z); continue
            if ns == "asterion":
                if p in registered(): n = A + p
                elif p in SWAP:
                    n, keep = SWAP[p]
                    if not keep: props = {}
                else: unknown.add(n); n, props = "minecraft:air", {}
            elif ns == "minecraft" and not vanilla(p):
                if p in MC_SWAP: n = MC_SWAP[p]
                else: unknown.add(n); n, props = "minecraft:air", {}
            if n == SPAWN: spawns.append((x, y, z)); n, props = STEEL, {}
            R.b[(x, y, z)] = (n, {k: str(v).lower() for k, v in props.items()})
            if nb is not None and n != "minecraft:air":
                d = conv(10, nb[1], ours)
                for k in EMPTY: d.pop(k, None)
                if d.get("id", (8, ""))[1] == A + "timed_trap":
                    d = {"id": (8, A + "timed_trap"), "PeriodSeconds": I(0)}
                    traps.append((x, y, z))
                R.nbt[(x, y, z)] = (10, d)
    if unknown: print(f"  {name}: no match for {sorted(unknown)}, left as air")
    for (x, y, z) in spawns:
        if R.get(x, y + 1, z) == "minecraft:air" and R.get(x, y + 2, z) == "minecraft:air": R.marker(x, y + 1, z, "melee")
    for i, (x, y, z) in enumerate(traps):                                                       # the traps fire on the room's pulses: the block behind each
        f = R.b[(x, y, z)][1].get("facing", "up")
        gas = R.get(x, y, z).endswith("spewer")
        dx, dy, dz = {"north": (0, 0, -1), "south": (0, 0, 1), "west": (-1, 0, 0), "east": (1, 0, 0), "up": (0, 1, 0), "down": (0, -1, 0)}[f]
        for (bx, by, bz) in [(x - dx, y - dy, z - dz)] + [(x + a, y + b2, z + c2) for a, b2, c2 in ((1, 0, 0), (-1, 0, 0), (0, 0, 1), (0, 0, -1), (0, -1, 0), (0, 1, 0)) if (a, b2, c2) != (dx, dy, dz)]:
            if R.inside(bx, by, bz) and R.get(bx, by, bz) not in ("minecraft:air", "minecraft:structure_block") and not R.get(bx, by, bz).endswith(("fire_burst_trap", "spewer")):
                R.pulse(bx, by, bz, 110 if gas else 70, (i * 13) % (110 if gas else 70), 4)
                break
    for (x, y, z, face) in jigs: convert_door(R, x, y, z, face)
    return R


def state(R, x, y, z):
    n, p = R.b.get((x, y, z), ("minecraft:air", {}))
    return n + ("[" + ",".join(f"{k}={v}" for k, v in sorted(p.items())) + "]" if p else "")


def convert_door(R, x, y, z, face):
    """Asterion's jigsaw stands in the doorway at foot height; ours lies in the floor under it. The opening is closed down to 3 wide (bars and seals
    cover a 5 by 4 frame)."""
    R.doorway(x, y - 1, z, face, state(R, x, y - 1, z), POOL)
    R.doors.append((face, x if face in ("north", "south") else z, y - 1))
    side = (1, 0) if face in ("north", "south") else (0, 1)
    wall = {}
    for s in range(-6, 7):
        for up in range(0, 10):
            n = R.get(x + side[0] * s, y + up, z + side[1] * s)
            if n != "minecraft:air" and abs(s) > 1: wall[n] = wall.get(n, 0) + 1
    fill = max(wall, key=wall.get) if wall else A + "ancient_bricks"
    inward = {"north": (0, 1), "south": (0, -1), "west": (1, 0), "east": (-1, 0)}[face]
    for d in range(0, 3):                                                                       # Asterion hangs gates and barrel doors in its doorways: the way in is kept clear
        for s in (-1, 0, 1):
            for up in range(0, 3):
                xx, zz = x + side[0] * s + inward[0] * d, z + side[1] * s + inward[1] * d
                if R.inside(xx, y + up, zz): R.air(xx, y + up, zz); R.nbt.pop((xx, y + up, zz), None)
    for s in range(-5, 6):
        for up in range(0, 9):
            xx, zz = x + side[0] * s, z + side[1] * s
            if (abs(s) <= 1 and up <= 3) or not R.inside(xx, y + up, zz): continue
            if R.get(xx, y + up, zz) == "minecraft:air" and (abs(s) <= 3 or up <= 6): R.set(xx, y + up, zz, fill)



def ported(jar, only=()):
    """Asterion's own rooms: (name, parts, seed, check overrides). The parkour room is jumps by design (one block at most, the walk says)."""
    C_ = "data/asterion/structures/catacombs/"; F_ = "data/asterion/structures/forge/"
    rooms = [
        ("ossuary", [(C_ + "ossuary_01.nbt", 0, 0)], 101, {}),
        ("bone_climb", [(C_ + "parkour.nbt", 0, 0)], 102, {}),
        ("puzzle_vault", [(C_ + "puzzleroom.nbt", 0, 0)], 103, {"show": ("quiet",), "min_reach": 0.65}),   # its puzzle's ledges
        ("brazier_crossing", [(C_ + "crossing_01.nbt", 0, 0)], 104, {}),
        ("vine_crossing", [(C_ + "crossing_02.nbt", 0, 0)], 105, {}),
        ("catacomb_cross", [(C_ + "corridor_cross_02.nbt", 0, 0)], 109, {}),
        ("catacomb_fork", [(C_ + "corridor_t_02.nbt", 0, 0)], 110, {"min_reach": 0.75}),
        ("catacomb_niche", [(C_ + "corridor_deadend_02.nbt", 0, 0)], 111, {}),
        ("forge", [(F_ + "forge.nbt", 0, 0)], 106, {}),
        ("gold_reserves", [(F_ + "gold_reserves.nbt", 0, 0)], 107, {}),
        ("brazier_hall", [(C_ + f"cursed_brazier_room_part{i + 1}.nbt", (i % 2) * 25, (i // 2) * 25) for i in range(4)], 108, {}),
        ("stair_tower", [(F_ + "staircase.nbt", 0, 0)], 112, {}),
    ]
    for name, parts, seed, chk in rooms:
        if only and name not in only: continue
        R = port(jar, parts, name, seed)
        k = reach_lofts(R, label=name)
        m = auto_markers(R)
        if name == "ossuary": R.event(9, 4, 9, "lights at=2 flicker=true", R.state(9, 4, 9))
        try:
            check(R, name, **{"min_reach": 0.8, "max_open": 0.3, **chk})
        except SystemExit as e:
            print(e); continue
        if k or m: print(f"  ({k} ladders, {m} spawn spots added)")
        R.write(FOLDER, name)



def room(sx, sy, sz, seed, v, fy, top):
    """A room's mass of ancient brick, its hollow from x/z 1 to the far wall less one, floor at fy, air up to top."""
    R = Room(sx, sy, sz, seed, v, AST); R.shell()
    R.carve(1, fy + 1, 1, sx - 2, top, sz - 2)
    R.floor(1, 1, sx - 2, sz - 2, fy, [(A + "ancient_bricks", 5), (A + "ancient_stone", 3), (A + "mossy_ancient_stone", 1)])
    return R


MAZE = A + "mazesteel_block"


def frame_walls(R, fy, top, step=4, skip=()):
    """Asterion frames its brick walls: a mazesteel post every {step} along each face, a mazesteel-brick band at the ceiling."""
    sx, sz = R.sx, R.sz
    cells = [(x, 1) for x in range(1, sx - 1)] + [(x, sz - 2) for x in range(1, sx - 1)] + [(1, z) for z in range(2, sz - 2)] + [(sx - 2, z) for z in range(2, sz - 2)]
    for (x, z) in cells:
        if any(abs(x - a) <= 2 and abs(z - b) <= 2 for a, b in skip): continue
        along = x if z in (1, sz - 2) else z
        if (along - 1) % step == 0:
            for y in range(fy + 1, top + 1): R.set(x, y, z, MAZE)
        elif R.is_air(x, top, z): R.set(x, top, z, A + "mazesteel_bricks")


def torches(R, y, step=5):
    """Greek fire on the walls at y, every {step} (Asterion lights its halls low, but lights them)."""
    for x in range(3, R.sx - 3, step):
        for (z, f) in ((1, "south"), (R.sz - 2, "north")):
            if R.is_air(x, y, z) and not R.is_air(x, y, z + (-1 if f == "south" else 1)) and not R._near_door(x, z): wall_torch(R, x, y, z, f)
    for z in range(3, R.sz - 3, step):
        for (x, f) in ((1, "east"), (R.sx - 2, "west")):
            if R.is_air(x, y, z) and not R.is_air(x + (-1 if f == "east" else 1), y, z) and not R._near_door(x, z): wall_torch(R, x, y, z, f)


def loft(R, x0, z0, x1, z1, y, bars_edge=None, posts=()):
    """A loft deck of mazesteel slabs at y over (x0, z0)-(x1, z1), mazesteel bars along its open edge [(x, z), ...], posts under it."""
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            R.set(x, y, z, A + "mazesteel_slab", type="top")
            for yy in (y + 1, y + 2): R.air(x, yy, z) if R.get(x, yy, z) == "minecraft:air" or True else None
    for (x, z) in (bars_edge or ()):
        if R.is_air(x, y + 1, z): R.set(x, y + 1, z, A + "mazesteel_bars")
    for (x, z) in posts:
        for yy in range(y - 1, 0, -1):
            if not R.is_air(x, yy, z): break
            R.set(x, yy, z, MAZE)


def niche(R, x, y, z, facing):
    """A burial niche cut in a wall: a skeleton or a lamenter in it, Greek fire now and then."""
    R.air(x, y, z); R.air(x, y + 1, z)
    R.set(x, y, z, A + R.v.choice(["skeleton", "skeleton", "lamenter"]), facing=facing)
    if R.v.random() < 0.25: R.set(x, y + 1, z, A + "greek_fire_floor_torch", lit="true")


def bones(R, x, y, z, n=1):
    for k in range(n): R.set(x, y + k, z, A + "skeleton", facing=R.r.choice(["north", "east", "south", "west"]))


def clutter(R, x, y, z, kind):
    if kind == "barrel": R.set(x, y, z, "barrel", facing=R.r.choice(["up", "north", "east"]))
    elif kind == "chest": R.set(x, y, z, "chest", facing=R.r.choice(["north", "east", "south", "west"]))
    elif kind == "gold": R.set(x, y, z, A + "tarnished_gold_block")
    elif kind == "crate": R.set(x, y, z, A + "dead_wood_planks"); R.set(x, y + 1, z, A + "dead_wood_slab", type="bottom") if R.is_air(x, y + 1, z) else None


def gate_hall(v=0):
    """The Labyrinth Gate (a floor's entrance): a vestibule under mazesteel arches, a stepped dais with a Greek brazier in the middle, wet stone
    either side, and lofts behind mazesteel bars over the east and west walls, a ladder to each. The way to the guardian is the north gate."""
    R = room(21, 11, 19, 601, v, fy=2, top=8)
    frame_walls(R, 2, 8, step=4, skip={(10, 0), (10, 18), (0, 9), (20, 9)})
    for z in range(1, 18):                                                                          # the processional: polished mazesteel down the middle
        for x in (9, 10, 11): R.set(x, 2, z, A + "polished_mazesteel" if x == 10 else A + "ancient_stone")
    for x in range(8, 13):
        for z in range(7, 12):
            if 9 <= x <= 11 and 8 <= z <= 10: R.set(x, 3, z, A + "mazesteel_bricks")
            else: R.set(x, 3, z, A + "ancient_brick_slab", type="bottom")
    R.set(10, 4, 9, A + "greek_brazier", lit="true")
    for (z,) in ((5,), (13,)):                                                                      # arches over the processional
        for x in (7, 13):
            for y in range(3, 8): R.set(x, y, z, MAZE)
        for x in range(7, 14): R.set(x, 8, z, A + "mazesteel_bricks")
        R.set(8, 7, z, A + "mazesteel_stairs", facing="west", half="top"); R.set(12, 7, z, A + "mazesteel_stairs", facing="east", half="top")
    for x in range(2, 7):                                                                           # wet stone either side
        for z in range(3, 16, 4): R.set(x, 2, z, "mud")
    loft(R, 1, 3, 4, 15, 5, bars_edge=[(4, z) for z in range(3, 16)], posts=((4, 3), (4, 9), (4, 15)))
    loft(R, 16, 3, 19, 15, 5, bars_edge=[(16, z) for z in range(3, 16)], posts=((16, 3), (16, 9), (16, 15)))
    for (x, z, f) in ((5, 7, "west"), (15, 11, "east")):
        for y in range(3, 6): R.set(x, y, z, "ladder", facing=f)
        R.air(4 if x == 5 else 16, 6, z)
    for (x, z) in ((2, 4), (2, 5), (3, 14), (18, 4), (18, 14), (17, 14)): clutter(R, x, 6, z, R.r.choice(["barrel", "chest", "crate"]))
    for (x, z) in ((2, 10), (18, 8)): bones(R, x, 6, z, 2)
    for (x, z) in ((10, 3), (10, 15)): R.set(x, 8, z, A + "mazesteel_chain", axis="y"); R.set(x, 7, z, A + "greek_fire_lantern", hanging="true") if False else R.set(x, 7, z, A + "greek_fire_lantern")
    moss(R, 5, 2, 4, 2, 0.4); moss(R, 15, 2, 14, 2, 0.4)
    torches(R, 4)
    R.door("north", 10, 2, main=True); R.door("south", 10, 2); R.door("west", 9, 2); R.door("east", 9, 2)
    return R


def bone_store(v=0):
    """The Bone Store: Asterion's ossuary at room size. A wet aisle between walls of burial niches, a loft of mazesteel over each side behind bars
    with bones stacked and barrels, a ladder to each loft and a dead-wood stair at the far end; vines hanging in the aisle."""
    R = room(17, 12, 21, 602, v, fy=2, top=9)
    frame_walls(R, 2, 9, step=4, skip={(8, 0), (8, 20), (16, 10)})
    for z in range(1, 20):
        for x in (7, 8, 9): R.mix(x, 2, z, WET)
    for z in range(2, 19, 2):                                                                        # niches in the side walls under the lofts
        for (x, f) in ((1, "east"), (15, "west")):
            if z % 4 == 0: continue
            niche(R, x, 3, z, f)
    loft(R, 1, 2, 5, 18, 5, bars_edge=[(5, z) for z in range(2, 19)], posts=((5, 2), (5, 7), (5, 12), (5, 18)))
    loft(R, 11, 2, 15, 18, 5, bars_edge=[(11, z) for z in range(2, 19)], posts=((11, 2), (11, 7), (11, 12), (11, 18)))
    for z in range(3, 18, 3):
        bones(R, 2, 6, z, 1 + (z % 2)); bones(R, 14, 6, z + 1, 1 + ((z + 1) % 2))
        clutter(R, 3, 6, z + 1, "barrel"); clutter(R, 13, 6, z, R.r.choice(["chest", "barrel"]))
    for (x, z, f) in ((6, 9, "west"), (10, 9, "east")):
        for y in range(3, 6): R.set(x, y, z, "ladder", facing=f)
        R.air(5 if x == 6 else 11, 6, z)
    R.flight(6, 17, "north", 2, 5, width=1, name=A + "dead_wood_stairs")
    for (x, z) in ((8, 4), (8, 11), (7, 16)): vine(R, x, 9, z, R.r.randint(2, 4))
    for (x, z) in ((8, 7), (8, 14)): R.set(x, 9, z, A + "mazesteel_chain", axis="y"); R.set(x, 8, z, A + "greek_fire_lantern")
    moss(R, 8, 2, 10, 3, 0.3)
    R.door("north", 8, 2); R.door("south", 8, 2); R.door("east", 10, 5)
    for (x, y, z, w) in ((3, 6, 10, "ranged"), (13, 6, 6, "ranged"), (8, 3, 6, "melee"), (8, 3, 15, "melee"), (8, 3, 10, "skirmisher")): R.marker(x, y, z, w)
    return R


def counting_house(v=0):
    """The Counting House: Asterion's gold, kept: a counting floor of tables with gold on them, a cage of mazesteel bars holding the hoard in one
    corner, chests and barrels stacked, and the steward's office on a loft over the door behind bars."""
    R = room(19, 11, 17, 603, v, fy=2, top=8)
    frame_walls(R, 2, 8, step=4, skip={(9, 0), (0, 8), (18, 8)})
    for x in range(12, 18):                                                                          # the hoard's cage
        for z in range(10, 16):
            if x == 12 or z == 10:
                for y in (3, 4, 5): R.set(x, y, z, A + "mazesteel_bars")
            elif (x + z) % 3: clutter(R, x, 3, z, "gold"); clutter(R, x, 4, z, "gold") if (x * z) % 4 == 0 else None
    for y in (3, 4): R.air(12, y, 13)
    R.set(12, 3, 13, A + "mazesteel_gate", facing="east", open="true") if False else None
    for (x0, z) in ((3, 6), (3, 10), (8, 6)):                                                       # counting tables, gold and a lantern on each
        for k in range(3):
            R.set(x0 + k, 3, z, A + "dead_wood_slab", type="top")
            R.set(x0 + k, 3, z + 1, A + "dead_wood_stairs", facing="north") if k != 1 else None
        R.set(x0, 4, z, A + "tarnished_gold_block") if False else R.set(x0 + 1, 4, z, "gold_nugget") if False else None
        R.set(x0 + 2, 4, z, A + "greek_fire_floor_torch", lit="true")
    for (x, z) in ((2, 14), (3, 14), (2, 13), (5, 15), (9, 15), (10, 15)): clutter(R, x, 3, z, R.r.choice(["chest", "barrel", "barrel"]))
    loft(R, 6, 1, 12, 4, 5, bars_edge=[(x, 4) for x in range(6, 13)], posts=((6, 4), (12, 4)))
    R.flight(14, 6, "north", 2, 5, width=1, name=A + "dead_wood_stairs") if False else None
    R.flight(13, 7, "north", 2, 5, width=1, name=A + "dead_wood_stairs")
    for x in range(7, 12): R.air(x, 6, 4) if x == 12 else None
    R.set(7, 6, 2, A + "dead_wood_slab", type="top"); R.set(8, 6, 2, "lectern", facing="south"); R.set(10, 6, 2, "chest", facing="south"); R.set(11, 6, 3, "barrel", facing="up")
    R.air(12, 6, 4); R.air(12, 6, 3)
    for (x, z) in ((6, 9), (14, 6)): R.set(x, 8, z, A + "mazesteel_chain", axis="y"); R.set(x, 7, z, A + "greek_fire_lantern")
    torches(R, 4)
    R.door("north", 9, 5); R.door("west", 8, 2); R.door("east", 8, 2)
    for (x, y, z, w) in ((9, 6, 3, "ranged"), (6, 3, 12, "melee"), (10, 3, 9, "melee"), (15, 3, 6, "brute"), (4, 3, 4, "skirmisher")): R.marker(x, y, z, w)
    return R


def bull_stalls(v=0):
    """The Bull Stalls: stalls behind mazesteel bars down both sides, hay and mud in them and a few gates hanging open, a feed loft of dead wood
    over the aisle's north end up a stair, troughs and chains."""
    R = room(19, 10, 19, 604, v, fy=2, top=7)
    frame_walls(R, 2, 7, step=4, skip={(9, 0), (9, 18)})
    for side, (x0, x1, front) in enumerate(((1, 5, 5), (13, 17, 13))):
        for i, z0 in enumerate((3, 8, 13)):
            for x in range(x0, x1 + 1):                                                              # walls between stalls
                for y in range(3, 6):
                    if x != front: R.mix(x, y, z0 - 1, BRICK)
                for z in range(z0, z0 + 4):
                    if x != front: R.set(x, 2, z, "mud" if (x + z) % 3 else "coarse_dirt")
            open_ = (i + side + v) % 3 == 1
            for z in range(z0, z0 + 4):
                for y in (3, 4):
                    if not open_ or z in (z0, z0 + 3): R.set(front, y, z, A + "mazesteel_bars")
                R.set(front, 5, z, A + "mazesteel_bricks")
            inner = x0 + 1 if side == 0 else x1 - 1
            R.set(inner, 3, z0 + 1, "hay_block"); R.set(inner, 3, z0 + 2, "cauldron") if i != 1 else R.set(inner, 3, z0 + 2, "hay_block")
            if open_: R.marker(inner + (1 if side == 0 else -1), 3, z0 + 2, "brute")
        for y in range(3, 6):
            for x in range(x0, x1 + 1):
                if x != front: R.mix(x, y, 17, BRICK)
        R.fill(x0, 6, 1, x1, 7, 17, A + "ancient_bricks")
    loft(R, 6, 1, 12, 6, 5, bars_edge=[(x, 6) for x in range(6, 13) if x != 9])
    R.flight(9, 9, "north", 2, 5, width=1, name=A + "dead_wood_stairs")
    for (x, z) in ((7, 2), (8, 2), (11, 3)): R.set(x, 6, z, "hay_block")
    for z in (8, 13): R.set(9, 7, z, A + "mazesteel_chain", axis="y"); R.set(9, 6, z, A + "greek_fire_lantern")
    R.door("south", 9, 2); R.door("north", 9, 5)
    for (x, y, z, w) in ((10, 6, 3, "ranged"), (9, 3, 11, "melee"), (8, 3, 15, "melee")): R.marker(x, y, z, w)
    return R


def lamenters_crypt(v=0):
    """The Lamenters' Crypt: a low crypt of three bays under mazesteel ribs, lamenters weeping in alcoves round the walls, sarcophagi of ancient
    brick in the bays, a mazesteel lattice screening the inner bay, vines through the ribs."""
    R = room(19, 9, 15, 605, v, fy=2, top=6)
    for x in (6, 12):                                                                                # ribs across, splitting three bays, a way through each
        for z in range(1, 14):
            if z in (6, 7, 8): continue
            for y in range(3, 7): R.set(x, y, z, MAZE if z in (1, 13) or y == 6 else A + "mazesteel_bars")
        for z in range(1, 14): R.set(x, 6, z, MAZE)
    for (x, z, f) in ((1, 4, "east"), (1, 10, "east"), (17, 4, "west"), (17, 10, "west"), (3, 1, "south"), (9, 1, "south"), (15, 1, "south"),
                      (3, 13, "north"), (15, 13, "north")):
        R.air(x, 3, z); R.air(x, 4, z); R.set(x, 3, z, A + "lamenter", facing=f)
    for (x0, z0) in ((2, 6), (8, 3), (8, 10), (14, 6)):                                              # sarcophagi
        for k in range(3): R.set(x0 + k, 3, z0, A + "ancient_brick_slab", type="top") if k != 1 else R.set(x0 + k, 3, z0, A + "ancient_bricks")
        R.set(x0 + 1, 4, z0, A + "skeleton", facing="north") if (x0 + z0) % 2 else None
    for (x, z) in ((4, 4), (10, 7), (15, 10), (3, 11)): vine(R, x, 6, z, 2)
    for z in (4, 10): R.set(9, 6, z, A + "mazesteel_chain", axis="y") if False else R.set(9, 5, z, A + "greek_fire_lantern")
    moss(R, 9, 2, 7, 4, 0.3)
    R.door("west", 7, 2); R.door("east", 7, 2)
    for (x, y, z, w) in ((9, 3, 7, "support"), (3, 3, 8, "melee"), (15, 3, 5, "melee"), (10, 3, 12, "ranged")): R.marker(x, y, z, w)
    return R


def fire_works(v=0):
    """The Fire Works: where Greek fire was brewed: a lava grill under mazesteel bars in the middle, cauldrons and brewing stands on benches round
    the walls, a gallery behind bars over the south side where it was watched, braziers, barrels of it stacked."""
    R = room(19, 11, 17, 606, v, fy=2, top=8)
    frame_walls(R, 2, 8, step=4, skip={(9, 0), (0, 8), (18, 8)})
    for x in range(7, 12):
        for z in range(6, 11):
            R.set(x, 2, z, A + "mazesteel_bars") if False else R.set(x, 2, z, "iron_bars") if False else None
            R.set(x, 1, z, "lava"); R.set(x, 2, z, A + "mazesteel_slab", type="bottom") if (x + z) % 2 else R.set(x, 2, z, "iron_bars")
    for x in range(6, 13):
        for z in (5, 11): R.set(x, 2, z, A + "mazesteel_bricks")
    for (x, z) in ((2, 3), (2, 4), (2, 5), (16, 3), (16, 4), (16, 5)): R.set(x, 3, z, A + "dead_wood_slab", type="top")
    for (x, z) in ((2, 3), (16, 4)): R.set(x, 4, z, "brewing_stand")
    for (x, z) in ((2, 5), (16, 3)): R.set(x, 4, z, "cauldron")
    for (x, z) in ((5, 2), (13, 2)): R.set(x, 3, z, A + "greek_brazier", lit="true")
    for (x, z) in ((3, 12), (4, 12), (3, 11), (15, 12), (14, 11)): clutter(R, x, 3, z, "barrel")
    loft(R, 1, 13, 17, 15, 5, bars_edge=[(x, 13) for x in range(1, 18) if x not in (2, 16)], posts=((4, 13), (9, 13), (14, 13)))
    R.flight(2, 10, "south", 2, 5, width=1, name=A + "dead_wood_stairs") if False else None
    R.flight(16, 10, "south", 2, 5, width=1, name=A + "dead_wood_stairs")
    R.flight(2, 10, "south", 2, 5, width=1, name=A + "dead_wood_stairs")
    for (x, z) in ((9, 3), (9, 13)): R.set(x, 8, z, A + "mazesteel_chain", axis="y")
    torches(R, 4)
    R.door("north", 9, 2); R.door("west", 7, 2); R.door("east", 7, 2)
    for (x, y, z, w) in ((6, 6, 14, "ranged"), (12, 6, 14, "ranged"), (5, 3, 8, "melee"), (13, 3, 8, "melee"), (9, 3, 3, "support")): R.marker(x, y, z, w)
    return R


def threshing_floor(v=0):
    """The Threshing Floor (a floor's guardian): a round pit a step and a half down, a ring of mazesteel posts round its rim carrying a gallery of
    mazesteel slabs on three sides behind bars, fire traps in the pit wall on a pulse, braziers. One way in."""
    import math
    R = room(29, 13, 29, 607, v, fy=3, top=10)
    c = 14
    for x in range(1, 28):
        for z in range(1, 28):
            d = math.hypot(x - c, z - c)
            if d > 13.2:
                for y in range(4, 11): R.mix(x, y, z, BRICK)
            elif d < 8.5:
                R.air(x, 3, z); R.air(x, 2, z); R.mix(x, 1, z, [("mud", 2), (A + "ancient_stone", 3), ("coarse_dirt", 1)])
            elif d < 9.5: R.set(x, 3, z, A + "mazesteel_bricks")
    for (x0, z0, f) in ((c - 1, c + 8, "north"), (c - 1, c - 10, "south"), (c + 8, c - 1, "west"), (c - 10, c - 1, "east")):
        for w in range(3):
            if f in ("north", "south"):
                x, z1, z2 = x0 + w, (c + 8 if f == "north" else c - 8), (c + 7 if f == "north" else c - 7)
                R.stairs(x, 3, z1, f); R.stairs(x, 2, z2, f)
            else:
                z, x1, x2 = z0 + w, (c + 8 if f == "west" else c - 8), (c + 7 if f == "west" else c - 7)
                R.stairs(x1, 3, z, f); R.stairs(x2, 2, z, f)
    for a in range(0, 360, 30):
        x, z = round(c + 10.5 * math.cos(math.radians(a + 15))), round(c + 10.5 * math.sin(math.radians(a + 15)))
        for y in range(4, 11): R.set(x, y, z, MAZE)
    for x in range(1, 28):
        for z in range(1, 28):
            d = math.hypot(x - c, z - c)
            ang = (math.degrees(math.atan2(z - c, x - c)) + 360) % 360
            if 10.6 <= d < 13.2 and not (60 < ang < 120): R.set(x, 7, z, A + "mazesteel_slab", type="top")
            elif 10 <= d < 10.6 and not (60 < ang < 120) and R.is_air(x, 8, z): R.set(x, 8, z, A + "mazesteel_bars")
    for (x, z, f) in ((3, c, "east"), (25, c, "west"), (c, 3, "south")):
        for y in range(4, 8): R.set(x, y, z, "ladder", facing=f)
        R.air(x, 8, z)
    for i, a in enumerate(range(45, 360, 90)):
        x, z = round(c + 8.5 * math.cos(math.radians(a))), round(c + 8.5 * math.sin(math.radians(a)))
        f = ("west" if x > c else "east") if abs(x - c) >= abs(z - c) else ("north" if z > c else "south")
        trap(R, x, 2, z, f, 80, i * 20)
    for (x, z) in ((c - 11, c - 6), (c + 11, c + 6), (c + 6, c - 11)): R.set(x, 4, z, A + "greek_brazier", lit="true")
    for (x, z) in ((5, 22), (22, 5), (23, 22), (6, 6)): clutter(R, x, 4, z, R.r.choice(["barrel", "crate", "chest"]))
    R.door("south", c, 3, main=True)
    for (x, y, z, w) in ((c, 2, c - 2, "brute"), (c + 12, 8, c, "ranged"), (c - 12, 8, c, "ranged"), (c - 3, 2, c + 3, "melee"), (c + 3, 2, c + 3, "melee")): R.marker(x, y, z, w)
    return R


def bull_gate(v=0):
    """The Bull Gate (the last floor's end): the antechamber of the Minotaur's arena, its great door shut in the north wall under a lintel of
    mazesteel, horns of mazesteel stairs over it, lamenters either side, braziers; the Minotaur fights in its own arena (MinotaurBout)."""
    R = room(19, 12, 19, 608, v, fy=2, top=9)
    frame_walls(R, 2, 9, step=3, skip={(9, 18)})
    for x in range(6, 13):
        for y in range(3, 10): R.set(x, y, 1, MAZE if x in (6, 12) or y >= 8 else A + "mazesteel_bricks")
    for x in range(7, 12):
        for y in range(3, 8): R.set(x, y, 1, A + "polished_mazesteel")
    R.set(5, 9, 2, A + "mazesteel_stairs", facing="west", half="top"); R.set(13, 9, 2, A + "mazesteel_stairs", facing="east", half="top")
    R.platform(4, 2, 14, 5, 3, top=A + "mazesteel_bricks", rail=False)
    for x in range(5, 14): R.stairs(x, 3, 6, "south", name=A + "ancient_brick_stairs")
    for (x, f) in ((3, "east"), (15, "west")): R.set(x, 4, 3, A + "lamenter", facing=f)
    for (x, z) in ((4, 9), (14, 9), (4, 14), (14, 14)): R.set(x, 3, z, A + "greek_brazier", lit="true")
    for z in range(8, 17): R.set(9, 2, z, A + "polished_mazesteel")
    for (x, z) in ((2, 16), (16, 16), (2, 10)): bones(R, x, 3, z, 2)
    R.door("south", 9, 2, main=True)
    for (x, y, z, w) in ((9, 4, 4, "brute"), (6, 3, 11, "melee"), (12, 3, 11, "melee"), (9, 3, 13, "ranged")): R.marker(x, y, z, w)
    return R


def maze_corridor(v=0):
    """A maze corridor (a passage): ancient brick between mazesteel frames every three blocks, a wet floor, a vine and a Greek-fire torch."""
    R = room(7, 8, 13, 620, v, fy=1, top=4)
    for z in range(1, 12):
        R.mix(3, 1, z, WET)
        if z % 3 == 1:
            for x in (1, 5):
                for y in range(2, 5): R.set(x, y, z, MAZE)
            for x in range(1, 6): R.set(x, 4, z, A + "mazesteel_bricks") if R.is_air(x, 4, z) else None
    vine(R, 3, 4, 6, 1)
    wall_torch(R, 1, 3, 8, "east")
    R.door("north", 3, 1); R.door("south", 3, 1)
    return R


def maze_stair(v=0):
    """A maze stair (a passage): a stair of ancient brick climbing four between mazesteel walls, a landing with bones on it."""
    R = room(7, 12, 13, 621, v, fy=1, top=9)
    R.flight(2, 10, "north", 1, 3, width=3, name=A + "ancient_brick_stairs")
    for x in range(2, 5):
        for z in range(5, 8): R.set(x, 3, z, A + "ancient_stone")
    R.flight(2, 4, "north", 3, 5, width=3, name=A + "ancient_brick_stairs")
    for x in range(1, 6):
        for z in range(1, 3):
            for y in range(1, 6): R.mix(x, y, z, BRICK)
            R.set(x, 5, z, A + "ancient_stone")
    for z in (3, 7, 11):
        for x in (1, 5):
            for y in range(2, 10): R.set(x, y, z, MAZE)
    bones(R, 4, 4, 6, 1)
    R.door("north", 3, 5); R.door("south", 3, 1)
    return R


NEW = {"gate_hall": gate_hall, "bone_store": bone_store, "counting_house": counting_house, "bull_stalls": bull_stalls, "lamenters_crypt": lamenters_crypt,
       "fire_works": fire_works, "threshing_floor": threshing_floor, "bull_gate": bull_gate, "maze_corridor": maze_corridor, "maze_stair": maze_stair}
PASSAGES = {"maze_corridor", "maze_stair"}
CHECK = {"gate_hall": dict(show=("quiet",)), "lamenters_crypt": dict(show=("flat",)), "threshing_floor": dict(max_open=0.25), "bull_stalls": dict(min_reach=0.7),
         **{p: dict(show=("quiet", "flat"), max_open=1.0) for p in PASSAGES}}

if __name__ == "__main__":
    a = argparse.ArgumentParser()
    a.add_argument("--jar", default=(sorted(glob.glob(os.path.expanduser("~/Documents/curseforge/minecraft/Instances/*/mods/Asterion-*.jar*"))) or [None])[0])
    a.add_argument("--draft")
    a.add_argument("rooms", nargs="*")
    o = a.parse_args()
    if not o.draft:
        if o.jar: ported(o.jar, o.rooms)
        else: print("no Asterion jar found (--jar): its own rooms are left as they are")
    for name in (o.rooms or NEW):
        if name not in NEW: continue
        R = NEW[name](0)
        if "quiet" not in CHECK.get(name, {}).get("show", ()): auto_markers(R)
        check(R, name, **{"max_open": 0.15, **CHECK.get(name, {})})
        R.write(FOLDER, name, path=os.path.join(o.draft, name + ".nbt") if o.draft else None)
