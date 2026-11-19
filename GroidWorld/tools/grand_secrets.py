"""Grand rooms, 0.297.0: the loot pool, secret vaults, crypts and extra lairs, authored per room (docs/delve/GRAND_ROOMS.md, "0.297.0").

A grand room carries a dozen or more candidate loot spots (`spot` markers); each run Delve picks six to eight of them and rolls their tiers, so the
rewards are never where they were last time. Secrets: vaults (a chamber inside a terrace behind a crack a body wide) and crypts (a chamber sunk under
the floor, a stair down at the end of a dead-end alcove). `author(cave, name)` is called by grand_caverns.finish before the room is built."""
import math

DIR = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}
FACING = {"north": "north", "south": "south", "west": "west", "east": "east"}


def _crypt_ok(c, x, z, face, w, d, depth):
    dx, dz = DIR[face]
    hw, hd = w // 2, d // 2
    ext = (hw if dx else hd) + depth + 2                            # the shaft's length beyond the middle
    cells = [(x + a, z + b) for a in range(-hw - 1, hw + 2) for b in range(-hd - 1, hd + 2)]
    ex, ez = x + dx * ext, z + dz * ext
    for k in range(0, ext + 1):
        for s in (-2, -1, 0, 1, 2):
            cells.append((x + dx * k + (s if dz else 0), z + dz * k + (s if dx else 0)))
    for q in cells:
        if c.h.get(q) is None or q in c.fluid or q in c.keep or c.R._near_door(*q): return None
    gy = c.h[(ex, ez)]
    fy = gy - depth
    if fy < 1: return None
    return fy, gy, ext


def crypt(c, x, z, face, w=9, d=7, depth=4, wall="stone_bricks", dress=None):
    """A chamber sunk under open ground, {depth} down, a three-wide stair running out from its {face} side to the surface; a secret spot at its
    heart and one in its far corner. The spot is nearest valid ground to (x, z): the search widens until the chamber fits."""
    found = None
    for r in range(0, 16):
        for a in range(-r, r + 1):
            for b in range(-r, r + 1):
                if max(abs(a), abs(b)) != r: continue
                got = _crypt_ok(c, x + a, z + b, face, w, d, depth)
                if got: found = (x + a, z + b) + got; break
            if found: break
        if found: break
    if not found: raise SystemExit(f"crypt at ({x},{z}) {face}: no ground fits near it")
    x, z, fy, gy, ext = found
    dx, dz = DIR[face]
    hw, hd = w // 2, d // 2

    def go(cave):
        R = cave.R
        for a in range(-hw, hw + 1):                                  # the chamber
            for b in range(-hd, hd + 1):
                q = (x + a, z + b)
                R.mix(q[0], fy, q[1], [(wall, 3), (wall.replace("bricks", "tiles") if "bricks" in wall else wall, 1)])
                for y in range(fy + 1, fy + 4): R.air(q[0], y, q[1])
                for y in range(fy + 4, cave.h[q] + 1): R.set(q[0], y, q[1], cave.rock_at(q[0], y, q[1]))      # a roof where the ground sits low
                R.mix(q[0], fy + 4, q[1], [(wall, 1)]) if cave.h[q] >= fy + 4 and (abs(a) == hw or abs(b) == hd) else None
        for a, b in ((-hw + 1, -hd + 1), (hw - 1, -hd + 1), (-hw + 1, hd - 1), (hw - 1, hd - 1)):     # four pillars
            for y in range(fy + 1, fy + 4): R.set(x + a, y, z + b, wall)
            R.set(x + a, fy + 4, z + b, wall)
        cx = x - dx * (hw - 1 if dx else 0) - 0
        for k in range(1, depth + 1):                                 # the stair, out from the chamber's face side, rising as it goes
            ox = (hw if dx else hd) + k
            for s in range(-1, 2):
                px, pz = x + dx * ox + (s if dz else 0), z + dz * ox + (s if dx else 0)
                y = fy + k
                for u in range(y - 1, y):
                    R.set(px, u, pz, wall)
                for u in range(y + 1, y + 4): R.air(px, u, pz)
                R.set(px, y, pz, cave.stairs, facing=FACING[face], half="bottom", shape="straight")
        for k in range(1, depth + 2):                                  # the run-out onto the surface
            ox = (hw if dx else hd) + depth + k
            for s in range(-1, 2):
                px, pz = x + dx * ox + (s if dz else 0), z + dz * ox + (s if dx else 0)
                for u in range(fy + depth + 1, fy + depth + 4): R.air(px, u, pz)
        for s in (-2, 2):                                            # a post each side of the mouth
            px, pz = x + dx * ((hw if dx else hd) + depth + 1) + (s if dz else 0), z + dz * ((hw if dx else hd) + depth + 1) + (s if dx else 0)
            for y in range(cave.h[(px, pz)] + 1, cave.h[(px, pz)] + 4): R.set(px, y, pz, wall)
        # a bier of slabs and lit candles on the far wall
        far = (x - dx * (hw - 2) if dx else x, z - dz * (hd - 2) if dz else z)
        for s in (-1, 0, 1):
            fx, fz = far[0] + (s if dz else 0), far[1] + (s if dx else 0)
            R.set(fx, fy + 1, fz, wall.replace("bricks", "brick_slab") if "bricks" in wall else "stone_slab")
            if s == 0: R.set(fx, fy + 2, fz, "candle", candles="3", lit="true")
        if dress: dress(cave, x, fy, z, w, d)
        cave.events.append((x, fy + 1, z, "spot secret=1"))
        cave.events.append((x + (hw - 1) * (-dx if dx else 1), fy + 1, z + (hd - 1) * (-dz if dz else 1), "spot secret=1"))
    c.after.append(go)


def pool(c, pts):
    for p in pts:
        c.spot(p[0], p[1], y=p[2] if len(p) > 2 else None)


AUTHOR = {}


def author(c, name):
    spec = AUTHOR.get(name)
    if not spec: return
    pool(c, spec.get("spots", ()))
    for v in spec.get("vaults", ()): c.vault(*v)
    for k in spec.get("crypts", ()): crypt(c, *k[:3], **(k[3] if len(k) > 3 else {}))
    for l in spec.get("lairs", ()): c.lair(*l)
    for h in spec.get("hazards", ()): c.hazard(*h)


AC, NX = "alexscaves:", "netherexp:"
AUTHOR.update({
    "acid_sump": dict(
        spots=[(10, 10), (30, 90), (96, 50), (92, 68), (76, 86), (94, 20), (72, 17), (28, 40), (8, 50), (58, 88), (20, 62), (98, 86), (44, 12), (36, 20)],
        vaults=[(31, 27, 6, 6, "south"), (84, 12, 7, 7, "south")],
        crypts=[(46, 88, "north", dict(wall=AC + "radrock"))],
        lairs=[(88, 62, "special", 8)]),
    "ossuary_hollow": dict(
        spots=[(8, 90), (96, 90), (96, 48), (40, 12), (28, 30), (70, 56), (64, 66), (40, 62), (96, 66), (8, 36), (50, 92), (86, 44), (34, 90)],
        vaults=[(30, 60, 5, 5, "east"), (64, 10, 7, 7, "south")],
        crypts=[(38, 36, "east", dict(wall="polished_blackstone_bricks"))],
        lairs=[(20, 34, "special", 8)]),
    "brazier_terraces": dict(
        spots=[(94, 10), (90, 30), (20, 26), (8, 54), (28, 60), (50, 60), (54, 90), (10, 94), (90, 92), (96, 70), (70, 80), (34, 76), (86, 44)],
        vaults=[(36, 22, 6, 6, "south"), (32, 52, 7, 7, "north")],
        crypts=[(70, 88, "north", dict(wall="polished_blackstone_bricks"))],
        lairs=[(24, 92, "special", 8)]),
    "lodestone_chasm": dict(
        spots=[(8, 8), (50, 8), (92, 8), (94, 48), (8, 46), (90, 92), (50, 92), (28, 62), (74, 58), (60, 24), (36, 12), (90, 62), (12, 92)],
        vaults=[(30, 30, 6, 6, "south")],
        crypts=[(60, 62, "west", dict(wall=AC + "scrap_metal_plate"))],
        lairs=[(90, 52, "special", 8)]),
    "field_hollow_deep": dict(
        spots=[(8, 8), (86, 8), (8, 86), (88, 88), (47, 8), (47, 88), (8, 47), (88, 47), (30, 30), (64, 30), (30, 64), (64, 64), (47, 33), (47, 62)],
        vaults=[],
        crypts=[(34, 47, "west", dict(wall=AC + "scrap_metal_plate"))],
        lairs=[(76, 20, "special", 8)]),
    "buried_pyramid": dict(
        spots=[(8, 8), (96, 10), (98, 50), (96, 96), (60, 96), (30, 90), (36, 12), (50, 10), (40, 50), (30, 30), (96, 70), (12, 98), (80, 40), (26, 68)],
        vaults=[(12, 40, 7, 7, "east")],
        crypts=[(30, 70, "north", dict(wall="sandstone_bricks" if False else "cut_sandstone")), (92, 40, "west", dict(wall="cut_sandstone"))],
        lairs=[(24, 92, "special", 9)]),
    "necropolis_steps": dict(
        spots=[(8, 8), (50, 8), (90, 8), (8, 30), (92, 30), (8, 46), (92, 46), (30, 46), (70, 46), (20, 90), (86, 70), (60, 90), (50, 28)],
        vaults=[(50, 12, 7, 7, "south"), (50, 30, 7, 7, "south")],
        crypts=[(20, 74, "north", dict(wall="cut_sandstone"))],
        lairs=[(84, 30, "special", 9)]),
    "copper_vein": dict(
        spots=[(8, 8), (50, 8), (8, 50), (10, 90), (50, 90), (90, 90), (84, 48), (84, 30), (42, 56), (60, 70), (20, 40), (46, 24), (66, 12)],
        vaults=[(85, 45, 7, 7, "west")],
        crypts=[(46, 76, "north", dict(wall="cut_copper"))],
        lairs=[(16, 56, "special", 8)]),
    "broken_maze": dict(
        spots=[(8, 8), (50, 8), (92, 8), (92, 30), (8, 52), (8, 90), (50, 90), (92, 90), (40, 44), (60, 40), (28, 80), (66, 52), (20, 28), (80, 70)],
        vaults=[(14, 22, 7, 7, "south"), (86, 66, 7, 7, "west")],
        crypts=[(46, 66, "north", dict(wall="mossy_stone_bricks"))],
        lairs=[(80, 82, "special", 9)]),
    "fallen_keep": dict(
        spots=[(8, 8), (50, 8), (92, 8), (92, 40), (8, 50), (8, 90), (50, 90), (74, 56), (50, 56), (40, 20), (66, 20), (20, 62), (88, 56)],
        vaults=[(84, 88, 7, 7, "west")],
        crypts=[(52, 66, "north", dict(wall="deepslate_bricks"))],
        lairs=[(16, 14, "special", 8)]),
    "bull_pit": dict(
        spots=[(8, 8), (50, 8), (92, 8), (94, 50), (8, 44), (94, 90), (52, 90), (30, 54), (74, 54), (66, 12), (30, 12), (80, 42), (40, 82)],
        vaults=[(30, 28, 6, 6, "south")],
        crypts=[(80, 56, "north", dict(wall="stone_bricks"))],
        lairs=[(40, 90, "special", 8)]),
    "glacier_gorge": dict(
        spots=[(8, 8), (30, 14), (96, 36), (94, 90), (8, 60), (40, 90), (70, 92), (50, 78), (10, 30), (84, 52), (60, 10), (30, 40), (66, 50)],
        vaults=[(80, 12, 7, 7, "south")],
        crypts=[(14, 52, "east", dict(wall="stone_bricks"))],
        lairs=[(90, 46, "special", 8)]),
    "sunken_nave": dict(
        spots=[(8, 8), (51, 10), (96, 8), (96, 46), (8, 90), (51, 88), (96, 90), (30, 56), (72, 40), (20, 30), (82, 56), (51, 30), (51, 66)],
        vaults=[(30, 40, 6, 6, "west"), (74, 62, 6, 6, "east")],
        crypts=[(51, 20, "south", dict(wall="deepslate_bricks"))],
        lairs=[(12, 56, "special", 8)]),
    "horn_court": dict(
        spots=[(8, 8), (50, 10), (92, 8), (94, 60), (8, 46), (50, 90), (92, 90), (36, 56), (64, 36), (22, 80), (80, 58), (36, 24), (64, 70)],
        vaults=[(22, 30, 5, 5, "east")],
        crypts=[(60, 84, "north", dict(wall="stone_bricks"))],
        lairs=[(14, 84, "special", 8)]),
    "smelter_gallery": dict(
        spots=[(8, 8), (50, 8), (94, 8), (94, 30), (8, 30), (50, 40), (94, 90), (10, 90), (60, 66), (30, 60), (80, 60), (66, 30), (20, 84)],
        vaults=[(60, 12, 7, 7, "south")],
        crypts=[(46, 88, "north", dict(wall="cut_copper"))],
        lairs=[(24, 44, "special", 8)]),
    "rime_hall": dict(
        spots=[(8, 48), (50, 8), (94, 8), (94, 90), (8, 90), (50, 70), (36, 38), (64, 60), (84, 60), (20, 60), (34, 90), (66, 90), (66, 30)],
        vaults=[(26, 56, 5, 5, "east")],
        crypts=[(60, 40, "west", dict(wall="packed_ice"))],
        lairs=[(88, 56, "special", 8)]),
    "warders_court": dict(
        spots=[(8, 50), (50, 8), (92, 50), (50, 92), (20, 50), (80, 50), (50, 66), (50, 34), (34, 62), (66, 36), (8, 8), (92, 8), (8, 94), (92, 92)],
        vaults=[(28, 10, 6, 6, "south"), (72, 88, 6, 6, "north")],
        crypts=[(30, 50, "east", dict(wall="stone_bricks"))],
        lairs=[(12, 12, "special", 8)]),
})
