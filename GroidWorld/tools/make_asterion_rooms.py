"""The memory delve's second room set, the Labyrinth of Asterion: catacomb rooms ported from Asterion (DarkFox and Kronoz, with permission) and new ones in
its style (ancient bricks, mazesteel, Greek fire, dead wood, vines and bones).

    python tools/make_asterion_rooms.py [--jar <Asterion jar>]      (from GroidWorld/)

Writes src/main/resources/data/groidcinematics/structures/asterion/delve/<room>.nbt; the set is listed in data/groidcinematics/memory/delve/themes.json.
A ported room keeps Asterion's blocks (ours carry an asterion_ prefix; the few we never ported are swapped for near ones), its doorways become the delve's
(a jigsaw in the floor under a 3 wide opening), its chests and barrels are emptied (the delve hands out its own rewards), its spawners become spawn
markers, and its fire burst traps and spewers lose their timers and are fired by the room's pulses instead (memory/delve/RoomEvents).
The room builder, markers and events are tools/make_keep_rooms.py's.
"""
import argparse, glob, gzip, io, math, os, sys, zipfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import make_keep_rooms as K
from make_keep_rooms import Room, G, C, S, I
from port_mod_assets import _rd

OUT = "src/main/resources/data/groidcinematics/structures/asterion/delve"
POOL = "asterion/delve"
STATES = "src/main/resources/assets/groidcinematics/blockstates"
VANILLA = glob.glob(os.path.expanduser("~/.gradle/caches/forge_gradle/minecraft_repo/versions/1.20.1/client-extra.jar"))
A = G + "asterion_"

# ---- the look --------------------------------------------------------------------------------
BRICK = [(A + "ancient_bricks", 12), (A + "ancient_mossy_bricks", 2), (A + "mossy_ancient_stone", 1), (A + "ancient_stone", 1)]
FLOOR = [(A + "ancient_stone", 6), (A + "ancient_bricks", 3), (A + "mossy_ancient_stone", 1)]
STEEL = A + "polished_mazesteel"
DOOR = dict(pillar=(STEEL, {}), lintel=A + "mazesteel_bricks", final=A + "ancient_stone", pool=POOL)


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
            if not R.inside(x, y, z) or math.hypot(x - cx, z - cz) > rad + R.r.uniform(-1, 0.5): continue
            if R.get(x, y, z) == "minecraft:air" or R.get(x, y + 1, z) != "minecraft:air": continue
            k = R.r.random()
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
    R.pulse(bx, by, bz, every, phase, 4, base=R.get(bx, by, bz) if R.get(bx, by, bz) != "minecraft:air" else A + "ancient_bricks")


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
    R = Room(sx, sy, sz, seed)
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
        if R.get(x, y + 1, z) == "minecraft:air" and R.get(x, y + 2, z) == "minecraft:air": R.marker(x, y + 1, z, "slated")
    for i, (x, y, z) in enumerate(traps):                                                       # the traps fire on the room's pulses: the block behind each
        f = R.b[(x, y, z)][1].get("facing", "up")
        gas = R.get(x, y, z).endswith("spewer")
        dx, dy, dz = {"north": (0, 0, -1), "south": (0, 0, 1), "west": (-1, 0, 0), "east": (1, 0, 0), "up": (0, 1, 0), "down": (0, -1, 0)}[f]
        for (bx, by, bz) in [(x - dx, y - dy, z - dz)] + [(x + a, y + b2, z + c2) for a, b2, c2 in ((1, 0, 0), (-1, 0, 0), (0, 0, 1), (0, 0, -1), (0, -1, 0), (0, 1, 0)) if (a, b2, c2) != (dx, dy, dz)]:
            if R.inside(bx, by, bz) and R.get(bx, by, bz) not in ("minecraft:air", "minecraft:structure_block") and not R.get(bx, by, bz).endswith(("fire_burst_trap", "spewer")):
                R.pulse(bx, by, bz, 110 if gas else 70, (i * 13) % (110 if gas else 70), 4, base=state(R, bx, by, bz))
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


def ported(jar):
    C_ = "data/asterion/structures/catacombs/"; F_ = "data/asterion/structures/forge/"
    R = port(jar, [(C_ + "ossuary_01.nbt", 0, 0)], "ossuary", 101)
    R.event(9, 4, 9, "lights at=2 flicker=true", state(R, 9, 4, 9))
    R.write("ossuary", OUT)
    port(jar, [(C_ + "parkour.nbt", 0, 0)], "parkour", 102).write("bone_climb", OUT)
    port(jar, [(C_ + "puzzleroom.nbt", 0, 0)], "puzzleroom", 103).write("puzzle_vault", OUT)
    port(jar, [(C_ + "crossing_01.nbt", 0, 0)], "crossing_01", 104).write("brazier_crossing", OUT)
    port(jar, [(C_ + "crossing_02.nbt", 0, 0)], "crossing_02", 105).write("vine_crossing", OUT)
    port(jar, [(F_ + "forge.nbt", 0, 0)], "forge", 106).write("forge", OUT)
    R = port(jar, [(F_ + "gold_reserves.nbt", 0, 0)], "gold_reserves", 107)
    R.write("gold_reserves", OUT)
    R = port(jar, [(C_ + f"cursed_brazier_room_part{i + 1}.nbt", (i % 2) * 25, (i // 2) * 25) for i in range(4)], "cursed_brazier_room", 108)
    R.write("brazier_hall", OUT)


# ---- new rooms ---------------------------------------------------------------------------------
def gate():
    """The Labyrinth Gate, where each floor starts: a walled court open to a dark sky, a dry fountain under four green fires, runes on the walls. Its
    north door (the main way) is barred until the floor's fights are won."""
    R = Room(31, 16, 31, 201); R.shell(brick=BRICK); fy = 2; c = 15
    R.carve(1, fy + 1, 1, 29, 15, 29)
    R.floor(1, 1, 29, 29, fy, FLOOR)
    for x in range(c - 4, c + 5):                                                               # the fountain: a ring of steel, dry, bones in it
        for z in range(c - 4, c + 5):
            d = math.hypot(x - c, z - c)
            if 3.2 < d < 4.6: R.set(x, fy + 1, z, A + "mazesteel_slab", type="bottom")
            elif d <= 3.2: R.set(x, fy, z, A + "slick_catacomb_stone")
    R.pillar(c, c, fy + 1, fy + 4, cap=False)
    for y in range(fy + 1, fy + 5): R.set(c, y, c, STEEL)
    lantern(R, c, fy + 5, c, red=True)
    bones(R, c - 2, fy + 1, c + 1, "east"); bones(R, c + 2, fy + 1, c - 2, "west")
    for (x, z) in ((5, 5), (25, 5), (5, 25), (25, 25)):                                         # four columns with green fire
        for y in range(fy + 1, fy + 7): R.set(x, y, z, STEEL if y in (fy + 1, fy + 6) else A + "mazesteel_bricks")
        lantern(R, x, fy + 7, z)
    for z0 in (8, 19):                                                                          # runes on the side walls
        rune(R, 1, fy + 3, z0, 7, (0, 1), "east"); rune(R, 29, fy + 3, z0 + 2, 4, (0, -1), "west")
    for x in range(1, 30):                                                                      # the court is roofless: a ragged top course, vines over it
        for z in (1, 29):
            for y in range(fy + 8 + R.r.randint(0, 2), 16): R.air(x, y, z)
    for k in range(9): vine(R, R.r.randint(3, 27), 14, R.r.randint(3, 27), R.r.randint(2, 6))
    moss(R, 8, fy, 22, 5); moss(R, 22, fy, 9, 4)
    for x in range(2, 29, 6): R.set(x, fy + 1, 2, A + "ancient_brick_wall")
    wall_torch(R, c - 3, fy + 3, 2, "south"); wall_torch(R, c + 3, fy + 3, 2, "south")
    R.door("north", c, fy, main=True, **DOOR); R.door("west", c, fy, **DOOR); R.door("east", c, fy, **DOOR); R.door("south", c, fy, **DOOR)
    R.write("labyrinth_gate", OUT)


def heart():
    """The Heart of the Maze, the guardian's room: a round arena of mazesteel, eight columns round a sunken floor, and in each column a face that breathes
    Greek fire across it, two at a time, round and round."""
    R = Room(45, 24, 45, 202); R.shell(brick=BRICK); c = 22; fy = 3; pit = 1
    for x in range(45):
        for z in range(45):
            d = math.hypot(x - c, z - c)
            if d < 21.5:
                top = 22 - int(max(0, d - 10) * 0.45)
                for y in range(fy + 1, top): R.air(x, y, z)
                R.mix(x, fy, z, FLOOR)
                if d < 13:
                    R.air(x, fy, z); R.air(x, fy - 1, z); R.set(x, pit, z, A + "mazesteel_block" if int(d) % 3 else STEEL)
                if 13 <= d < 14: R.set(x, fy, z, A + "polished_mazesteel_slab", type="bottom")
    for i in range(8):                                                                          # steps down into the pit
        a = math.radians(i * 45 + 22.5)
        for rr in (12.0, 12.8):
            x, z = c + round(rr * math.cos(a)), c + round(rr * math.sin(a))
            R.set(x, pit + 1, z, A + "mazesteel_stairs", facing={0: "west", 1: "north", 2: "north", 3: "east", 4: "east", 5: "south", 6: "south", 7: "west"}[i])
    for i in range(8):                                                                          # the columns and their faces, none in front of the door
        a = math.radians(i * 45 + 22.5)
        x, z = c + round(15.5 * math.cos(a)), c + round(15.5 * math.sin(a))
        for dx in (0, 1):
            for dz in (0, 1):
                for y in range(fy + 1, 20): R.set(x + dx, y, z + dz, A + "mazesteel_bricks" if y % 5 else STEEL)
        inward = ("west" if math.cos(a) > 0.5 else "east" if math.cos(a) < -0.5 else "north" if math.sin(a) > 0 else "south")
        fx, fz = {"west": (x, z), "east": (x + 1, z), "north": (x, z), "south": (x, z + 1)}[inward]          # the column's face toward the pit
        trap(R, fx, fy + 2, fz, inward, 80, (i % 4) * 20)
        lantern(R, x, 20, z, red=i % 2 == 0)
        bx, bz = {"west": (x + 2, z), "east": (x - 1, z), "north": (x, z + 2), "south": (x, z - 1)}[inward]   # a green fire on the column's back, at eye height
        wall_torch(R, bx, fy + 4, bz, {"west": "east", "east": "west", "north": "south", "south": "north"}[inward])
    for k in range(12): vine(R, c + R.r.randint(-15, 15), 19, c + R.r.randint(-15, 15), R.r.randint(2, 5))
    for (x, z) in ((c - 4, c + 3), (c + 5, c - 2), (c + 1, c + 6)): bones(R, x, pit + 1, z, "north")
    moss(R, c - 15, fy, c + 10, 4); moss(R, c + 12, fy, c - 14, 3)
    lantern(R, c, 21, c)
    for t in range(0, 360, 30):                                                                 # red fires round the pit's lip
        x, z = c + round(13.5 * math.cos(math.radians(t + 15))), c + round(13.5 * math.sin(math.radians(t + 15)))
        R.set(x, fy + 1, z, A + "red_fire_floor_torch", facing="north", lit="true", top="true")
    R.event(c, pit, c, "lights at=3 flicker=true", STEEL)
    R.door("south", c, fy, main=True, **DOOR)                                                   # the guardian's one door takes the start room's main way
    R.write("heart_of_the_maze", OUT)


def gauntlet():
    """The Fire Gauntlet: a long colonnade whose walls are set with faces that breathe Greek fire across it, rank after rank in a running wave; bamboo
    spikes line the pits between the columns, so stepping aside is no escape."""
    R = Room(21, 14, 45, 203); R.shell(brick=BRICK); fy = 2; c = 10
    R.carve(1, fy + 1, 1, 19, 11, 43)
    R.floor(1, 1, 19, 43, fy, FLOOR)
    for z in range(1, 44): R.set(c, fy, z, STEEL)
    for k, z in enumerate(range(5, 41, 4)):                                                     # the ranks: a face either side at chest and knee height
        trap(R, 1, fy + 2, z, "east", 90, (k * 9) % 90); trap(R, 19, fy + 1, z + 2, "west", 90, (k * 9 + 45) % 90)
        for x in (4, 16):                                                                       # columns, and pits of spikes between them
            for y in range(fy + 1, 11): R.set(x, y, z + 1, A + "mazesteel_bricks" if y % 3 else STEEL)
        for x in (3, 17):
            R.set(x, fy, z + 3, "air"); R.set(x, fy - 1, z + 3, A + "ancient_bricks")
            R.set(x, fy, z + 3, "supplementaries:bamboo_spikes", facing="up", tipped="false")
    for z in range(3, 44, 8): lantern(R, c, 11, z, red=True)
    for z in range(7, 41, 8): vine(R, c + (3 if z % 16 else -3), 10, z, 3)
    for z in (10, 30): bones(R, 2, fy + 1, z, "east")
    moss(R, 14, fy, 20, 3)
    R.marker(c, fy + 1, 22, "slated"); R.marker(c - 2, fy + 1, 36, "slated"); R.marker(c + 2, fy + 1, 10, "slated")
    R.door("north", c, fy, **DOOR); R.door("south", c, fy, **DOOR); R.door("west", 22, fy, **DOOR)
    R.write("fire_gauntlet", OUT)


def crypt():
    """The Spewer Crypt: a low vault of tombs. Faces in the ceiling breathe poison down between the rows of the dead; on the second wave the green fires go
    out and only stutter."""
    R = Room(33, 11, 33, 204); R.shell(brick=BRICK); fy = 1
    R.carve(1, fy + 1, 1, 31, 7, 31)
    R.floor(1, 1, 31, 31, fy, [(A + "ancient_stone", 4), ("minecraft:mud", 2), ("minecraft:packed_mud", 1)])
    for x in range(1, 32):                                                                      # ribs across a low vault
        for z in range(1, 32):
            if (x % 6 == 3) and R.r.random() < 0.95: R.set(x, 7, z, A + "ancient_brick_slab", type="top")
    i = 0
    for x0 in range(4, 29, 6):                                                                  # tombs in rows, some broken open
        for z0 in range(4, 29, 8):
            if (x0, z0) == (16, 12): continue
            for x in range(x0, x0 + 2):
                for z in range(z0, z0 + 4):
                    R.set(x, fy + 1, z, A + "dead_wood", axis="z")
                    if R.r.random() < 0.7: R.set(x, fy + 2, z, A + "ancient_plank_slab", type="bottom")
                    else: bones(R, x, fy + 2, z, "south")
            trap(R, x0 + 3, 8, z0 + 2, "down", 120, (i * 17) % 120, gas=True); i += 1
    for (x, z) in ((2, 2), (30, 2), (2, 30), (30, 30), (16, 16)): lantern(R, x, 7, z)
    for z in range(5, 30, 6): wall_torch(R, 1, fy + 3, z, "east"); wall_torch(R, 31, fy + 3, z + 2, "west")
    for k in range(10): vine(R, R.r.randint(2, 30), 6, R.r.randint(2, 30), R.r.randint(1, 3))
    moss(R, 10, fy, 24, 5, 0.6); moss(R, 24, fy, 8, 4, 0.6)
    R.set(16, fy + 1, 14, A + "lamenter", facing="south")
    R.event(16, fy, 2, "lights at=2 flicker=true", A + "ancient_stone")
    R.marker(16, fy + 1, 20, "slated"); R.marker(8, fy + 1, 13, "slated"); R.marker(26, fy + 1, 22, "slated")
    R.door("north", 16, fy, **DOOR); R.door("east", 18, fy, **DOOR); R.door("west", 10, fy, **DOOR)
    R.write("spewer_crypt", OUT)


def amphitheatre():
    """The Amphitheatre: a ruined theatre, tiers of stone seats round a stage. On the second wave the stage gives way into the cells under it; ramps at its
    wings climb back out."""
    R = Room(41, 22, 35, 205); R.shell(brick=BRICK); fy = 8; lo = 2; cx = 20; cz = 4
    R.carve(1, lo + 1, 1, 39, 20, 33)
    R.floor(1, 1, 39, 33, lo, FLOOR)
    for x in range(1, 40):
        for z in range(1, 34):
            d = math.hypot(x - cx, z - cz)
            if d < 10:                                                                          # the stage: a floor over the cells
                R.mix(x, fy, z, [(A + "shale_bricks", 4), (A + "shale", 1)])
            else:                                                                               # the tiers climb away from it
                tier = min(7, int((d - 10) / 2.4))
                for y in range(lo + 1, fy + tier): R.mix(x, y, z, BRICK)
                if int(d * 10) % 24 < 12: R.set(x, fy + tier, z, A + "ancient_stone_slab", type="bottom")
    for (x, z) in ((cx - 9, 2), (cx + 9, 2)):                                                   # ramps from the cells up to the stage's wings
        for k in range(6):
            for w in (0, 1, 2): R.stairs(x + (w if x < cx else -w), lo + 1 + k, z + 1 + k, "south", name=A + "ancient_stone_stairs")
            for w in (0, 1, 2):
                for y in range(lo + 1, lo + 1 + k): R.mix(x + (w if x < cx else -w), y, z + 1 + k, BRICK)
    for (x, z) in ((cx - 4, 2), (cx + 5, 3), (cx, 6), (cx - 7, 6)): R.pillar(x, z, lo + 1, fy - 1, cap=False)
    for x in range(cx - 8, cx + 9, 4): bones(R, x, lo + 1, 3, "south")
    for (x, z) in ((6, 24), (34, 22), (20, 31), (12, 30)):                                     # broken columns among the seats
        for y in range(fy + 6, fy + 6 + R.r.randint(2, 6)): R.set(x, y, z, STEEL)
    for x in range(cx - 6, cx + 7, 3): lantern(R, x, 20, 8, red=x % 2 == 0)
    for (x, z) in ((4, 30), (36, 30), (20, 33)): lantern(R, x, fy + 9, z)
    for t in range(200, 341, 20):                                                               # fires along the top tier
        x, z = cx + round(26 * math.cos(math.radians(t - 180))), cz + round(26 * abs(math.sin(math.radians(t - 180))))
        if R.inside(x, fy + 8, z) and R.get(x, fy + 8, z) == "minecraft:air": R.set(x, fy + 8, z, A + "orange_fire_floor_torch", facing="north", lit="true", top="true")
    for x in (cx - 9, cx + 9): lantern(R, x, lo + 4, 1)
    for rr in (13, 19):                                                                         # braziers among the seats
        for t in range(15, 166, 25):
            x, z = cx + round(rr * math.cos(math.radians(t))), cz + round(rr * math.sin(math.radians(t)))
            for y in range(lo + 1, 21):
                if R.inside(x, y, z) and R.get(x, y, z) == "minecraft:air" and R.get(x, y - 1, z) != "minecraft:air":
                    R.set(x, y, z, A + "orange_fire_floor_torch", facing="north", lit="true", top="true"); break
    for k in range(8): vine(R, R.r.randint(5, 35), 19, R.r.randint(12, 30), R.r.randint(2, 5))
    moss(R, 30, fy + 5, 26, 5)
    R.event(cx, fy, cz + 3, "crumble r=6 depth=1 at=2", A + "shale_bricks")
    R.marker(cx, fy + 1, cz + 3, "slated"); R.marker(10, fy + 6, 26, "wight"); R.marker(30, fy + 6, 26, "wight"); R.marker(cx + 4, fy + 1, cz, "slated")
    R.door("north", cx, fy, **DOOR); R.door("west", 26, fy + 7, **DOOR); R.door("east", 26, fy + 7, **DOOR)
    R.write("amphitheatre", OUT)


def baths():
    """The Baths: a columned hall round a great dry basin. Fight long enough and the sluices open: the basin fills, then the hall, up to your knees."""
    R = Room(35, 16, 29, 206); R.shell(brick=BRICK); fy = 3
    R.carve(1, fy + 1, 1, 33, 13, 27)
    R.floor(1, 1, 33, 27, fy, [(A + "ancient_stone", 3), (A + "shale_bricks", 1)])
    for x in range(8, 27):                                                                      # the basin, two deep, tiled in shale
        for z in range(7, 22):
            R.air(x, fy, z); R.air(x, fy - 1, z); R.set(x, fy - 2, z, A + "shale_bricks" if (x + z) % 2 else A + "shaded_shale_bricks")
    for x in range(8, 27): R.stairs(x, fy - 1, 7, "south", name=A + "shale_brick_stairs"); R.stairs(x, fy - 1, 21, "north", name=A + "shale_brick_stairs")
    for x in range(5, 31, 5):                                                                   # colonnades
        for z in (4, 24):
            for y in range(fy + 1, 13): R.set(x, y, z, STEEL if y in (fy + 1, 12) else A + "ancient_bricks")
            lantern(R, x, 12, z + (1 if z == 4 else -1))
    for (x, z) in ((17, 14),):                                                                  # a statue in the middle of it
        for y in range(fy - 1, fy + 3): R.set(x, y, z, STEEL)
        R.set(x, fy + 3, z, A + "lamenter", facing="north")
    for x in (3, 31):                                                                           # warm grates along the ends
        for z in range(6, 23, 4): R.set(x, fy, z, "campfire", lit="true", signal_fire="false")
    for k in range(6): vine(R, R.r.randint(3, 31), 12, R.r.randint(3, 25), R.r.randint(2, 4))
    moss(R, 5, fy, 14, 3); moss(R, 30, fy, 10, 3)
    R.event(17, fy - 1, 10, "rise fluid=water h=3 r=19 every=180 from=1")
    R.marker(12, fy - 1, 12, "slated"); R.marker(22, fy - 1, 16, "slated"); R.marker(17, fy + 1, 2, "wight"); R.marker(30, fy + 1, 20, "slated")
    R.door("west", 14, fy, **DOOR); R.door("east", 14, fy, **DOOR); R.door("north", 26, fy, **DOOR)
    R.write("baths", OUT)


def quarry():
    """The Shale Quarry: a cut in dark stone, terraces down to a pit, scaffolds of dead wood on chains over it, a seam of tarnished gold. The upper
    scaffold falls on the second wave."""
    R = Room(39, 24, 31, 207)
    R.shell(brick=[(A + "shale", 8), (A + "shaded_shale", 4), (A + "shale_bricks", 1)]); top = 14; lo = 2
    R.carve(1, lo + 1, 1, 37, 21, 29)
    for x in range(1, 38):                                                                      # terraces down from the doors to the pit
        for z in range(1, 30):
            d = min(x - 1, 37 - x, z - 1, 29 - z)
            h = lo + max(0, min(12, (d < 4) * 12 + (4 <= d < 8) * 8 + (8 <= d < 11) * 4))
            for y in range(lo + 1, h + 1): R.mix(x, y, z, [(A + "shale", 6), (A + "shaded_shale", 3)])
            if R.r.random() < 0.06 and h > lo: R.set(x, h, z, A + "shaded_shale_tarnished_gold_ore")
    for (x, z) in ((12, 4), (26, 26), (5, 15), (33, 12)):                                       # ramps between terraces
        for k in range(4):
            for w in (0, 1): R.stairs(x + w, lo + 9 + k - 4, z + (k if z < 15 else -k), "south" if z < 15 else "north", name=A + "shale_brick_stairs")
    for x in range(1, 38):                                                                      # the scaffold across the pit
        for z in (14, 15, 16):
            if 9 <= x <= 29: R.set(x, top, z, A + "dead_wood_planks"); R.set(x, top - 1, z, A + "dead_wood_slab", type="top")
    for x in range(9, 30, 5):
        for z in (13, 17):
            for y in range(top + 1, 21): R.set(x, y, z, A + "mazesteel_chain", axis="y")
            R.set(x, top + 1, z, A + "ancient_brick_wall")
    for x in range(12, 27, 4): R.set(x, lo + 1, 15, "dungeonnowloading:spikes")
    for z in range(8, 23): R.set(15, lo + 1, z, "minecraft:rail", shape="north_south")
    for x in range(4, 36, 7): lantern(R, x, 20, 4, red=True); lantern(R, x + 2, 20, 26)
    for (x, z) in ((19, 15), (11, 15), (27, 15)): R.set(x, top + 1, z, "lantern")
    for k in range(6): vine(R, R.r.randint(10, 28), 20, R.r.randint(8, 22), R.r.randint(2, 6))
    R.event(19, top, 15, "crumble r=6 depth=2 at=2", A + "dead_wood_planks")
    R.marker(19, top + 1, 15, "slated"); R.marker(19, lo + 1, 10, "slated"); R.marker(5, lo + 13, 5, "wight"); R.marker(33, lo + 13, 25, "wight")
    R.door("west", 15, lo + 12, **DOOR); R.door("east", 15, lo + 12, **DOOR); R.door("south", 19, lo + 12, **DOOR)
    R.write("shale_quarry", OUT)


def rune_vault():
    """The Rune Vault, a quiet room: the labyrinth's treasury, gold heaped round a lantern on a column, the walls written over with runes."""
    R = Room(23, 14, 23, 208); R.shell(brick=BRICK); fy = 1; c = 11
    R.carve(1, fy + 1, 1, 21, 11, 21)
    R.floor(1, 1, 21, 21, fy, [(STEEL, 3), (A + "mazesteel_bricks", 2)])
    for k, (x0, z0, al, f) in enumerate(((1, 4, (0, 1), "east"), (1, 14, (0, 1), "east"), (21, 6, (0, -1), "west"), (21, 16, (0, -1), "west"), (6, 21, (1, 0), "north"), (14, 21, (1, 0), "north"))):
        rune(R, x0, fy + 3, z0, [1, 4, 7, 11, 21, 24][k], al, f)
    for y in range(fy + 1, fy + 4): R.set(c, y, c, STEEL)
    lantern(R, c, fy + 4, c, red=True)
    for (x, z) in ((c - 2, c), (c + 2, c), (c, c - 2), (c, c + 2), (c - 1, c - 2), (c + 2, c + 1)):
        R.set(x, fy + 1, z, A + "tarnished_gold_block" if (x + z) % 2 else "minecraft:raw_gold_block")
    for (x, z) in ((3, 3), (19, 3), (3, 19), (19, 19)): R.set(x, fy + 1, z, "minecraft:barrel", facing="up"); lantern(R, x, 10, z)
    R.door("south", c, fy, **DOOR); R.door("north", c, fy, **DOOR)
    R.write("rune_vault", OUT)


def sanctuary():
    """The Sanctuary, a quiet room: a hearth of green fire, benches of dead wood, statues weeping round it, vines down the walls."""
    R = Room(25, 13, 25, 209); R.shell(brick=BRICK); fy = 1; c = 12
    R.carve(1, fy + 1, 1, 23, 10, 23)
    R.floor(1, 1, 23, 23, fy, [(A + "ancient_planks", 4), (A + "dead_wood_planks", 1)])
    for x in range(c - 2, c + 3):
        for z in range(c - 2, c + 3):
            if max(abs(x - c), abs(z - c)) == 2: R.set(x, fy + 1, z, A + "mazesteel_slab", type="bottom")
    R.set(c, fy + 1, c, "campfire", lit="true"); lantern(R, c, 10, c)
    for (x, z, f) in ((c - 5, c, "east"), (c + 5, c, "west"), (c, c - 5, "south"), (c, c + 5, "north")):
        R.set(x, fy + 1, z, A + "lamenter", facing=f)
    for (x0, z0) in ((4, 4), (17, 4), (4, 17), (17, 17)):
        for k in range(3): R.stairs(x0 + k, fy + 1, z0, "south", name=A + "dead_wood_stairs")
    for z in range(3, 22, 4): vine(R, 1 + 1, 9, z, 4); vine(R, 22, 9, z + 2, 3)
    for z in (6, 18): wall_torch(R, 1, fy + 3, z, "east"); wall_torch(R, 23, fy + 3, z, "west")
    moss(R, c, fy, c, 9, 0.35)
    R.door("west", c, fy, **DOOR); R.door("east", c, fy, **DOOR)
    R.write("sanctuary", OUT)


if __name__ == "__main__":
    a = argparse.ArgumentParser()
    a.add_argument("--jar", default=(sorted(glob.glob(os.path.expanduser("~/Documents/curseforge/minecraft/Instances/*/mods/Asterion-*.jar*"))) or [None])[0])
    o = a.parse_args()
    if o.jar: ported(o.jar)
    else: print("no Asterion jar found (--jar): its own rooms are left as they are")
    for f in (gate, heart, gauntlet, crypt, amphitheatre, baths, quarry, rune_vault, sanctuary): f()
