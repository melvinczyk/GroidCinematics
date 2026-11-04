"""The Toxic Caves' overhaul (docs/delve/toxic.md, "The research facility"): a contaminated wasteland under the radrock and the facility that
made it so: a research operation that dug into the caves to study the uranium and the acid, and lost them. Scaffolding is the facility's
language: its people built frames round everything they meant to reach, study or hold back, and those frames are how a player crosses its
rooms now. No lanterns, no radon lamps (the set's rule): the light is the acid's, the uranium's, the waste's, and here and there a dead
facility's last emergency light.

Rooms: the Research Atrium (a three-storey lab block whose front fell away, a scaffold frame climbing its face to every storey and its roof),
the Containment Vault (a breached cylinder under an observation ring), the Toxic Reservoir (an acid lake crossed by scaffold catwalks, one
broken, to a pump station on stilts), the Processing Plant (vats and tanks under two levels of catwalk, a control room hung over them), the
Contaminated Dig (a scaffolded mine shaft round a uranium seam), the Quarantine Ward (sealed cells, decontamination, a breach), the Deep Bunker
(dormitory, mess, armoury, generator, a command room reached through a vent), the Observation Post, the Sample Store, the Reactor Hall (the
second boss arena). Alex's Caves' own toxic ruins (toxic_ruins_9, _10, _11) stand in the big caverns, set in whole. Ported from When Dungeons
Arise (2.1.58, used with the user's permission): its plague asylum's wards and its mining system's shafts, as the facility's.

    python tools/make_toxic_expanse.py [room ...] [--draft DIR]      (from GroidWorld/; ports and ruins need DELVE_REFS, the reference extract)
"""
import argparse, math, os, random, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_decor as dec
import delve_big as BG
import delve_port as DP
import make_toxic_rooms as MT
from make_toxic_rooms import TOX, X, ROCK, ACID, FOLDER, spill, drip, ruin, rack, catwalk
from delve_kit import Room, check, auto_markers, FACES

SCAF = X + "rusty_scaffolding"
PLATE = X + "rusty_scrap_metal_plate"
SCRAP = X + "rusty_scrap_metal"
REBAR = X + "rusty_rebar"
CIN = X + "cinder_block"
CINS, CINSL, CINW = X + "cinder_block_stairs", X + "cinder_block_slab", X + "cinder_block_wall"
RST, RSL = X + "radrock_stairs", X + "radrock_slab"
LABW = [("smooth_stone", 4), ("calcite", 3), ("polished_diorite", 1), ("cracked_stone_bricks", 1)]
LABF = [("smooth_stone", 4), ("white_terracotta", 2), ("polished_andesite", 2)]
DECK = [(PLATE, 5), (X + "scrap_metal_plate", 1)]
WDA = "wda/data/dungeons_arise/structures/"
AC = "ac/data/alexscaves/structures/"


def floor_y(R, x, z):
    for y in range(R.sy - 2, 0, -1):
        if R.is_air(x, y + 1, z) and not R.is_air(x, y, z): return y
    return None


def cave(W, H, D, seed, v):
    R = Room(W, H, D, seed, v, TOX); R.shell()
    return R


def scaf(R, x, z, y0, y1):
    """A climbable column of the facility's rusted scaffolding from floor y0 up to and level with floor y1."""
    for y in range(y0 + 1, y1 + 1): R.set(x, y, z, SCAF, bottom="false")
    for y in (y1 + 1, y1 + 2):
        if R.inside(x, y, z) and not R.get(x, y, z).endswith(("plate", "scaffolding")): R.air(x, y, z)


def leg(R, x, z, y_top):
    """A scaffold leg from under a deck at y_top down to the ground (the frames' posts)."""
    for y in range(y_top - 1, 0, -1):
        if not R.is_air(x, y, z) and R.get(x, y, z) != ACID: break
        R.set(x, y, z, SCAF, bottom="false")


def walk(R, x0, z0, x1, z1, y, legs=4, rail=True, gaps=(), broken=()):
    """A scaffold catwalk: a deck of rusted plate over the box at y, rebar posts along its open edges, legs at its corners and every {legs};
    {broken} cells left out (rusted through)."""
    xa, xb, za, zb = min(x0, x1), max(x0, x1), min(z0, z1), max(z0, z1)
    for x in range(xa, xb + 1):
        for z in range(za, zb + 1):
            if (x, z) in broken: continue
            R.mix(x, y, z, DECK)
            for yy in (y + 1, y + 2):
                if R.get(x, yy, z) not in (SCAF,): R.air(x, yy, z)
    if rail:
        for x in range(xa, xb + 1):
            for z in range(za, zb + 1):
                if (x, z) in broken or (x, z) in gaps or not (x in (xa, xb) or z in (za, zb)): continue
                for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, nz = x + dx, z + dz
                    if xa <= nx <= xb and za <= nz <= zb: continue
                    if R.inside(nx, y, nz) and R.is_air(nx, y, nz) and R.is_air(nx, y - 1, nz) and R.is_air(x, y + 1, z) and (x + z) % 2 == 0:
                        R.set(x, y + 1, z, REBAR); break
    if legs:
        for x in range(xa, xb + 1):
            for z in range(za, zb + 1):
                if (x, z) in broken: continue
                if (x in (xa, xb) and z in (za, zb)) or ((x - xa) % legs == 0 and z in (za, zb)) or ((z - za) % legs == 0 and x in (xa, xb)):
                    leg(R, x, z, y)


def pipe(R, x, z, y0, y1, axis="y"):
    for y in range(y0, y1 + 1): R.set(x, y, z, "lightning_rod", facing="up")


def bench(R, x0, z, x1, y, props=()):
    """A lab bench along x on floor y: cinder legs, a smooth-stone top, {props} [(x, block, props)] on it."""
    for x in range(x0, x1 + 1):
        R.set(x, y + 1, z, CIN if x in (x0, x1) else "smooth_stone_slab", **({} if x in (x0, x1) else {"type": "top"}))
    for (x, b, p) in props: R.set(x, y + 2, z, b, **p)


def siren(R, x, y, z, facing="down"):
    """A dead facility's emergency light, the one light it still has."""
    R.set(x, y, z, X + "siren_light", facing=facing)


def drums(R, cells, y, kind="waste_drum"):
    for (x, z) in cells:
        if R.is_air(x, y, z): R.set(x, y, z, X + kind, facing="up")


def acid_pool(R, cells):
    for (x, z) in cells:
        R.set(x, 1, z, ACID); R.set(x, 0, z, X + "acidic_radrock")
        for y in range(2, 4): R.air(x, y, z) if R.get(x, y, z) == ROCK else None


def paint_cave(R, layers, head):
    """A cave floor painted from shapes (delve_big.paint; 'A' cells are acid), carved and softened in radrock."""
    cells = BG.paint(R.sx, R.sz, layers)
    acid = [p for p, h in cells.items() if h == "A"]
    fl = {p: (1 if h == "A" else h) for p, h in cells.items()}
    for (x, z), h in fl.items():
        if h is None: continue
        for y in range(1, h): R.set(x, y, z, ROCK)
        R.set(x, h, z, ROCK)
        hh = head(x, z, h) if callable(head) else head
        for y in range(h + 1, min(R.sy - 1, h + 1 + hh)): R.air(x, y, z)
    acid_pool(R, acid)
    BG.soften(R, {p: (None if p in acid else h) for p, h in fl.items()}, RST, RSL)
    return fl


def stain(R, spots, rng):
    for (x, z, r) in spots: spill(R, x, z, r, rng)


# ---- the Research Atrium --------------------------------------------------------------------------------------------------------------
def lab_props(R, x0, x1, z0, z1, y, kind):
    """A lab's equipment on floor y, by what the lab was for."""
    if kind == "chem":
        bench(R, x0 + 1, z0 + 2, x1 - 1, y, [(x0 + 2, "brewing_stand", {}), (x0 + 4, "cauldron", {}), (x1 - 2, X + "waste_drum", {"facing": "up"})])
        bench(R, x0 + 1, z1 - 2, x1 - 1, y, [(x0 + 3, "brewing_stand", {}), (x1 - 3, "flower_pot", {})])
    elif kind == "office":
        for x in range(x0 + 1, x1, 3): R.set(x, y + 1, z0 + 2, "lectern", facing="south"); R.set(x + 1, y + 1, z0 + 3, "spruce_stairs", facing="north") if x + 1 < x1 else None
        R.set(x1 - 1, y + 1, z1 - 1, "barrel", facing="up"); R.set(x1 - 2, y + 1, z1 - 1, "barrel", facing="up")
    elif kind == "sample":
        for x in range(x0 + 1, x1, 2):
            R.set(x, y + 1, z0 + 1, X + "metal_barrel", facing="up"); R.set(x, y + 2, z0 + 1, X + "uranium_rod") if x % 4 == 1 else None
        bench(R, x0 + 2, z1 - 2, x1 - 2, y, [(x0 + 3, X + "hologram_projector", {}), (x1 - 3, X + "spelunkery_table", {})])
    elif kind == "store":
        rack(R, x0 + 1, x1 - 1, z0 + 1, y, shelf=2, posts=3)
        drums(R, [(x, z1 - 1) for x in range(x0 + 1, x1, 2)], y + 1)


def research_atrium(v=0):
    """The Research Atrium (a landmark; elite, vertical): a cavern 55 by 45 and 34 high, and in it the facility's main laboratory block, three
    storeys (labs at 1, 9 and 17, a roof at 25) of smooth stone and calcite, three labs to a storey behind glass partitions: chemistry, the
    sample labs, the offices and stores. Its whole front fell away when the floor under the cavern gave, and the researchers' scaffold frame
    still stands where the facade was: posts the full height, a catwalk at each storey, a scaffold climb at each end, a lift to the roof.
    Inside, a stair in the west labs and one in the east; the middle of each upper floor has collapsed into the one below. Before it, the acid
    the collapse let in, and a ruin of the town that was here first (toxic_ruins_9). Doors: south (the cavern), east (the first-storey catwalk),
    west (the second-storey catwalk)."""
    W, H, D = 55, 34, 45
    R = cave(W, H, D, 9501, v)
    rng = random.Random(9501 + v)
    BG.dome(R, 27, 24, 29, 26, 2, 31)
    paint_cave(R, [("ell", 27, 28, 26, 17, 1), ("ell", 27, 37, 11, 4, "A"), ("ell", 44, 36, 5, 4, 2), ("ell", 9, 37, 5, 4, 2)],
               lambda x, z, h: 34)
    X0, X1, Z0, Z1 = 8, 46, 4, 20
    S = (1, 9, 17, 25)
    for x in range(X0, X1 + 1):                                                         # the block: walls, floors, the roof
        for z in range(Z0, Z1 + 1):
            for y in range(1, S[3] + 1):
                edge = x in (X0, X1) or z == Z0
                if edge: R.mix(x, y, z, LABW)
                elif y in S: R.mix(x, y, z, LABF if y < S[3] else [(CIN, 3), ("smooth_stone", 1)])
                else: R.air(x, y, z)
    for x in range(X0, X1 + 1):                                                         # the fallen front: stubs of wall at the corners and piers
        for y in range(1, S[3] + 1):
            if x in (X0, X0 + 1, X1 - 1, X1) or (x - X0) % 13 == 0: R.mix(x, y, Z1, LABW)
            elif y in S: R.mix(x, y, Z1, LABF)
            else: R.air(x, y, Z1)
    for (xp,) in ((21,), (33,)):                                                         # partitions between the labs: walls with glass, a way through
        for z in range(Z0 + 1, Z1):
            for y in range(1, S[3]):
                if y in S: continue
                way = 10 <= z <= 12 and (y - 1) % 8 < 3
                if way: R.air(xp, y, z)
                else: R.set(xp, y, z, "glass_pane" if (y - 1) % 8 in (2, 3) and z % 3 else "smooth_stone")
    for (x0, x1, z0, z1, y) in ((25, 30, 12, 17, 9), (36, 41, 13, 18, 17)):              # collapsed middles of the upper floors
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                if (x + z) % 5: R.air(x, y, z)
        for (x, z) in ((x0 + 1, z0 + 2), (x0 + 3, z1 - 1), (x1 - 1, z0 + 1)): R.set(x, y - 7, z, SCRAP); R.set(x, y - 6, z, "cracked_stone_bricks")
    R.flight(10, 13, "north", 1, 9, width=2, name="smooth_stone_slab" if False else "stone_brick_stairs")       # the west stair, 1 -> 9
    R.flight(44, 7, "south", 9, 17, width=2, name="stone_brick_stairs")                 # the east stair, 9 -> 17
    for (lx0, lx1, kinds) in ((X0, 21, ("chem", "office", "store")), (21, 33, ("sample", "chem", "sample")), (33, X1, ("store", "sample", "office"))):
        for (y, k) in zip(S[:3], kinds): lab_props(R, lx0 + 1, lx1 - 1, Z0 + 1, Z1 - 1, y, k)
    # the scaffold frame where the facade was: posts at z 21 and 23, catwalks at each storey, climbs at the ends, a lift to the roof
    for y in (9, 17):
        walk(R, X0 - 2, 21, X1 + 2, 23, y, legs=4)
        for x in range(X0, X1 + 1):
            if R.is_air(x, y + 1, Z1) or R.get(x, y + 1, Z1).endswith("rebar"): R.air(x, y + 1, Z1)
    for x in range(X0 - 2, X1 + 3, 4):
        for z in (21, 23):
            for y in range(1, 26):
                if R.is_air(x, y, z): R.set(x, y, z, SCAF, bottom="false")
    for x in range(X1 + 3, W - 1):                                                       # the east catwalk runs on to the east door
        for z in (21, 22, 23): R.mix(x, 9, z, DECK); R.air(x, 10, z); R.air(x, 11, z)
    for x in range(1, X0 - 2):                                                           # and the upper one west to the west door
        for z in (21, 22, 23): R.mix(x, 17, z, DECK); R.air(x, 18, z); R.air(x, 19, z)
    scaf(R, X0 - 3, 22, floor_y(R, X0 - 3, 22) or 1, 9)                                  # the west climb, floor -> 9
    scaf(R, X1 + 3, 24, floor_y(R, X1 + 3, 24) or 1, 9) if False else None
    scaf(R, X1 + 2, 24, 9, 17) if False else None
    for y in range(10, 18): R.set(X1 + 3, y, 22, SCAF, bottom="false")                   # the east climb, 9 -> 17
    for y in (18, 19): R.air(X1 + 3, y, 22)
    R.mix(X1 + 3, 17, 21, DECK); R.mix(X1 + 3, 17, 23, DECK)
    for y in range(18, 26): R.set(27, y, 22, SCAF, bottom="false")                        # the lift to the roof
    for (x, z) in ((26, 21), (27, 21), (28, 21), (26, 22), (28, 22)): R.mix(x, 25, z, DECK)
    for x in range(X0 + 1, X1): R.set(x, 26, Z0 + 1, REBAR) if x % 3 == 0 else None
    # the cavern: the acid, a ruin of the old town, spills, drums the researchers stacked
    DP.stamp(R, AC + "toxic_ruins_9.nbt", 38, 1, 28)
    stain(R, [(14, 30, 2), (40, 26, 2), (20, 40, 2), (34, 40, 1)], rng)
    drums(R, [(3, 28), (4, 28), (3, 29), (5, 30), (50, 28), (51, 29)], 2)
    for (x, z) in ((12, 26), (24, 26), (32, 26), (46, 28)): drip(R, x, z, 3)
    for (x, y, z) in ((15, 7, 5), (27, 15, 5), (39, 23, 5)): siren(R, x, y, z, "south")
    for (x, z) in ((6, 30), (48, 33), (20, 34)): R.set(x, floor_y(R, x, z), z, X + "radrock_uranium_ore") if floor_y(R, x, z) else None
    R.door("south", 27, 1); R.door("east", 22, 9); R.door("west", 22, 17)
    for (x, y, z, w) in ((15, 2, 12, "melee"), (27, 10, 8, "melee"), (39, 18, 8, "ranged"), (27, 2, 26, "brute"), (12, 10, 22, "ranged"), (40, 18, 22, "skirmisher"),
                         (14, 18, 10, "ranged"), (30, 26, 10, "ranged")): R.marker(x, y, z, w)
    return R


# ---- the Containment Vault ------------------------------------------------------------------------------------------------------------
def containment_vault(v=0):
    """The Containment Vault (elite, a landmark): a round vault 41 across where the facility held what it found. In the middle a containment
    cylinder of tinted glass in a cinder ring, burst open on its south side, its sludge of waste and acid spread across the floor; scaffold
    rigs up its sides from the cleanup that was abandoned. Round the vault's wall an observation ring eleven up behind armoured glass, reached
    by a cinder stair; two bulkheads stand sealed in the wall (iron doors that never opened again). Doors: south and west on the floor, north
    on the observation ring."""
    W, H, D = 41, 24, 41
    M = 20
    R = cave(W, H, D, 9502, v)
    rng = random.Random(9502 + v)
    for x in range(W):
        for z in range(D):
            d = math.hypot(x - M, z - M)
            if d <= 19:
                for y in range(2, H - 3): R.air(x, y, z)
                R.mix(x, 1, z, [(CIN, 3), ("smooth_stone", 2), (ROCK, 1)])
            if 18.5 < d <= 19.6:
                for y in range(1, H - 2): R.mix(x, y, z, [(CIN, 4), ("smooth_stone", 1)])
    OY = 11
    for x in range(W):                                                               # the observation ring: a deck round the wall behind glass
        for z in range(D):
            d = math.hypot(x - M, z - M)
            if 15.5 <= d <= 18.5:
                R.mix(x, OY, z, [(CIN, 2), (PLATE, 1)]); R.set(x, OY - 1, z, CINSL, type="top")
                for y in (OY + 1, OY + 2, OY + 3): R.air(x, y, z)
            elif 14.8 <= d < 15.5:
                R.set(x, OY, z, CIN); R.set(x, OY + 1, z, CINW); R.set(x, OY + 2, z, "tinted_glass" if (x + z) % 4 else "iron_bars"); R.set(x, OY + 3, z, CIN)
    for k in range(8):
        a = math.radians(45 * k + 22.5)
        BG.post_down(R, round(M + 16.5 * math.cos(a)), OY - 2, round(M + 16.5 * math.sin(a)), CIN)
    R.flight(5, 30, "north", 1, OY, width=2, name=CINS) if False else None
    for k in range(OY - 1):                                                          # the cinder stair: up the west wall, against the ring's foot
        for w in (2, 3):
            z = 29 - k
            R.set(w, 2 + k, z, CINS, facing="north")
            for y in range(2, 2 + k): R.set(w, y, z, CIN)
            for y in range(3 + k, 6 + k): R.air(w, y, z) if R.inside(w, y, z) else None
    for z in range(17, 20):
        for w in (2, 3, 4, 5): R.mix(w, OY, z, [(CIN, 2), (PLATE, 1)]); R.air(w, OY + 1, z); R.air(w, OY + 2, z)
    for y in (OY + 1, OY + 2):
        for z in (19, 20, 18): R.air(5, y, z); R.air(4, y, z)
    # the cylinder: a ring of cinder with tinted glass, burst on its south side; waste inside and spread out
    for x in range(W):
        for z in range(D):
            d = math.hypot(x - M, z - M)
            if 5 <= d < 6.2:
                burst = z > M + 2 and abs(x - M) <= 3
                for y in range(2, 13):
                    if burst and y < 9 - abs(x - M): continue
                    R.set(x, y, z, CIN if y in (2, 12) else "tinted_glass")
            elif d < 5:
                R.set(x, 1, z, X + "unrefined_waste" if (x + z) % 3 else ACID)
    for y in range(13, H - 3): R.set(M, y, M, "chain", axis="y") if False else None
    for (x, z) in ((M, M), (M - 2, M + 1), (M + 1, M - 2)): R.set(x, 2, z, X + "block_of_uranium") if (x, z) == (M, M) else R.set(x, 2, z, X + "uranium_rod")
    stain(R, [(M, M + 9, 3), (M - 4, M + 12, 2), (M + 5, M + 11, 2)], rng)
    # the cleanup rigs: scaffold frames up the cylinder's east and west faces, a deck across its top
    for (x0, x1) in ((M - 8, M - 6), (M + 6, M + 8)):
        for x in range(x0, x1 + 1):
            for z in range(M - 2, M + 3):
                if x in (x0, x1) and z in (M - 2, M + 2):
                    for y in range(2, 13): R.set(x, y, z, SCAF, bottom="false")
        walk(R, x0, M - 2, x1, M + 2, 7, legs=0)
    walk(R, M - 5, M - 1, M + 5, M + 1, 13, legs=0)
    scaf(R, M - 7, M, 7, 13); scaf(R, M - 7, M + 3, 1, 7)
    for (x, y, z) in ((M - 7, 14, M - 1), (M - 6, 14, M)): pass
    # sealed bulkheads in the wall, sirens, drums
    for (x, z, f) in ((M + 19, M, "west"), (M, 1, "south")):
        for y in (2, 3): R.set(x - (1 if f == "west" else 0), y, z + (1 if f == "south" else 0), "iron_door", facing=f, half="lower" if y == 2 else "upper", hinge="left", open="false")
    for k in range(6):
        a = math.radians(60 * k)
        siren(R, round(M + 18 * math.cos(a)), H - 4, round(M + 18 * math.sin(a)))
    drums(R, [(8, 8), (9, 8), (8, 9), (32, 32), (31, 32), (32, 31)], 2)
    R.door("south", M, 1); R.door("west", M + 6, 1); R.door("north", M, OY)
    for (x, y, z, w) in ((M + 9, 2, M - 3, "melee"), (M - 9, 2, M + 6, "melee"), (M, 2, M - 9, "brute"), (M + 17, OY + 1, M, "ranged"), (M, OY + 1, M - 17, "ranged"),
                         (M - 7, 8, M, "skirmisher"), (M, 14, M, "ranged")): R.marker(x, y, z, w)
    return R


# ---- the Toxic Reservoir --------------------------------------------------------------------------------------------------------------
def toxic_reservoir(v=0):
    """The Toxic Reservoir (large; elite, combat): the cavern where the facility drew its water, now a lake of acid 51 by 41. A pump station
    stands on stilts in the middle (a shed of cinder and scrap, a control desk, the pumps' valves); three scaffold catwalks cross the lake to it
    eight up, from the west shore, the north ledge and the east, and the east one has rusted through in the middle (the gap is a drop into the
    acid). An observation station of cinder looks down from a ledge on the north side. Doors: south and west on the shore, north on the ledge."""
    W, H, D = 51, 26, 41
    R = cave(W, H, D, 9503, v)
    rng = random.Random(9503 + v)
    BG.dome(R, 25, 20, 27, 22, 2, 23)
    paint_cave(R, [("ell", 25, 21, 24, 19, 1), ("ell", 25, 21, 18, 13, "A"), ("rect", 10, 1, 40, 6, 8), ("ell", 6, 34, 5, 5, 2), ("ell", 44, 34, 6, 5, 2)],
               lambda x, z, h: 22)
    for x in range(10, 41):                                                          # the north ledge's face
        for y in range(2, 8): R.set(x, y, 7, ROCK) if R.is_air(x, y, 7) else None
    R.flight(41, 13, "north", 1, 8, width=3) if False else None
    R.flight(9, 15, "north", 1, 8, width=2)                                           # up onto the ledge from the west shore
    for z in range(7, 9):
        for x in (9, 10): R.set(x, 8, z, ROCK); R.air(x, 9, z); R.air(x, 10, z)
    CY = 8
    # the pump station on stilts in the middle
    for x in range(21, 30):
        for z in range(17, 26):
            R.mix(x, CY, z, DECK)
            if x in (21, 29) and z in (17, 25): leg(R, x, z, CY)
    for x in range(22, 29):
        for z in range(18, 25):
            edge = x in (22, 28) or z in (18, 24)
            if edge and not (z == 21 and x in (22, 28)) and not (x == 25 and z in (18, 24)):
                for y in (CY + 1, CY + 2, CY + 3): R.set(x, y, z, CIN if y < CY + 3 else "glass_pane" if (x + z) % 2 else CIN)
            R.set(x, CY + 4, z, SCRAP if edge else PLATE)
    bench(R, 23, 23, 27, CY, [(24, X + "copper_valve", {}), (26, X + "hologram_projector", {})])
    for (x, z) in ((23, 19), (27, 19)): R.set(x, CY + 1, z, X + "nuclear_furnace_component") if False else R.set(x, CY + 1, z, X + "metal_barrel", facing="up")
    for (x, z) in ((25, 17), (25, 25)):
        pipe(R, x, z, 2, CY - 1)
    # three catwalks to it: west, north, east (east broken)
    walk(R, 2, 20, 20, 22, CY, legs=5)
    walk(R, 24, 7, 26, 16, CY, legs=4)
    walk(R, 30, 20, 49, 22, CY, legs=5, broken=[(x, z) for x in (37, 38) for z in (20, 21, 22)])
    scaf(R, 2, 23, 1, CY) if False else None
    for y in range(2, CY + 1): R.set(1, y, 23, SCAF, bottom="false")
    R.air(1, CY + 1, 23); R.air(1, CY + 2, 23); R.mix(1, CY, 22, DECK) if False else None
    for y in range(2, CY + 1): R.set(46, y, 23, SCAF, bottom="false")
    R.air(46, CY + 1, 23); R.air(46, CY + 2, 23)
    # the observation station on the ledge
    for x in range(30, 39):
        for z in range(1, 6):
            edge = x in (30, 38) or z in (1, 5)
            for y in (9, 10, 11):
                if edge and not (z == 5 and 33 <= x <= 35 and y < 11) and not (x == 30 and z == 3 and y < 11): R.set(x, y, z, "tinted_glass" if (z == 5 and y == 10) else CIN)
            R.set(x, 12, z, CINSL, type="bottom")
    R.set(32, 9, 2, "lectern", facing="south"); R.set(36, 9, 2, X + "spelunkery_table"); R.set(34, 9, 2, "barrel", facing="up")
    stain(R, [(8, 30, 2), (42, 33, 2), (14, 4, 1)], rng)
    drums(R, [(4, 36), (5, 36), (4, 37), (45, 37), (46, 36)], 3)
    for (x, z) in ((15, 15), (35, 28), (25, 32), (40, 12)): drip(R, x, z, 3)
    siren(R, 25, CY + 3, 21, "down")
    R.door("south", 25, 1) if False else R.door("south", 8, 2)
    R.door("west", 33, 2); R.door("north", 25, CY)
    for (x, y, z, w) in ((25, CY + 1, 21, "brute"), (10, CY + 1, 21, "melee"), (40, CY + 1, 21, "melee"), (34, 9, 3, "ranged"), (16, 9, 3, "ranged"),
                         (6, 3, 34, "skirmisher"), (44, 3, 34, "melee")): R.marker(x, y, z, w)
    return R


# ---- the Processing Plant -------------------------------------------------------------------------------------------------------------
def vat(R, x0, z0, s, y):
    """A processing vat: a cinder basin {s} square on floor y, acid in it a block deep, a pipe down into it from the catwalks."""
    for x in range(x0, x0 + s):
        for z in range(z0, z0 + s):
            edge = x in (x0, x0 + s - 1) or z in (z0, z0 + s - 1)
            R.set(x, y + 1, z, CIN if edge else ACID)
            if edge: R.set(x, y + 2, z, CINSL, type="bottom") if (x + z) % 2 else R.set(x, y + 2, z, CINW)
            else: R.set(x, y, z, CIN)


def processing_plant(v=0):
    """The Processing Plant (large; combat, elite): the facility's chemical works, a hall 49 by 37 cut square in the radrock. Six vats of acid
    in two rows down the floor, tanks of waste drums between them, a conveyor of rail along the south wall; over all of it two levels of
    scaffold catwalk (seven and thirteen up) on frames between the vats, and the control room hung at the east end over the floor, reached
    from the upper catwalk. Doors: west and east on the floor, north on the lower catwalk, south on the upper."""
    W, H, D = 49, 26, 37
    R = cave(W, H, D, 9504, v)
    rng = random.Random(9504 + v)
    R.carve(1, 2, 1, W - 2, H - 3, D - 2)
    R.floor(1, 1, W - 2, D - 2, 1, [(CIN, 3), ("smooth_stone", 2), (ROCK, 1)])
    for x in range(1, W - 1):
        for y in range(2, H - 3):
            if y % 6 == 0: R.set(x, y, 0, CIN)
    for (x0, z0) in ((5, 6), (17, 6), (29, 6), (5, 24), (17, 24), (29, 24)): vat(R, x0, z0, 7, 1)
    for (x, z) in ((14, 9), (14, 27), (26, 9), (26, 27)):                            # tank racks of waste drums between the vats
        drums(R, [(x, z), (x + 1, z), (x, z + 1), (x + 1, z + 1)], 2); drums(R, [(x, z), (x + 1, z + 1)], 3, "metal_barrel")
    for x in range(2, 40): R.set(x, 2, D - 3, "rail", shape="east_west")
    for x in range(4, 40, 5): R.set(x, 2, D - 2, X + "metal_barrel", facing="up")
    L1, L2 = 7, 13
    walk(R, 3, 15, 41, 21, L1, legs=6)                                               # the lower catwalk: down the hall's middle
    walk(R, 12, 2, 14, 14, L1, legs=4)                                               # and across between the vats
    walk(R, 24, 22, 26, D - 3, L1, legs=4)
    walk(R, 3, 3, 41, 5, L2, legs=0)                                                 # the upper: along the north, down the east, round the south
    walk(R, 39, 6, 41, 33, L2, legs=0)
    walk(R, 3, 31, 38, 33, L2, legs=0)
    for x in range(3, 42, 6):
        for z in (3, 33): BG.post_down(R, x, L2 - 1, z, (SCAF, {"bottom": "false"}))
    for z in range(6, 31, 6): BG.post_down(R, 41, L2 - 1, z, (SCAF, {"bottom": "false"}))
    for (x, z) in ((5, 14), (33, 22)): scaf(R, x, z, 1, L1)                          # climbs: floor -> lower; lower -> upper
    for (x, z) in ((40, 14), (8, 30)): scaf(R, x, z, L1, L2) if False else None
    for y in range(L1 + 1, L2 + 1): R.set(40, y, 22, SCAF, bottom="false"); R.set(8, y, 22, SCAF, bottom="false") if False else None
    for y in (L2 + 1, L2 + 2): R.air(40, y, 22)
    for y in range(2, L1 + 1): R.set(42, y, 18, SCAF, bottom="false")
    R.air(42, L1 + 1, 18); R.air(42, L1 + 2, 18); R.mix(42, L1, 17, DECK)
    for x in (12, 24):                                                               # pipes from the catwalks into the vats
        for z in (9, 27): pipe(R, x - 3, z, 3, L1 - 1) if False else None
    for (x, z) in ((8, 9), (20, 9), (32, 9), (8, 27), (20, 27), (32, 27)): pipe(R, x, z, 3, L1 + 3)
    # the control room at the east end, over the floor
    for x in range(42, W - 1):
        for z in range(10, 27):
            R.mix(x, L2, z, [(CIN, 2), (PLATE, 1)])
            edge = x == 42 or z in (10, 26) or x == W - 2
            for y in (L2 + 1, L2 + 2, L2 + 3):
                if edge and not (x == 42 and 17 <= z <= 19 and y < L2 + 3): R.set(x, y, z, "glass_pane" if (y == L2 + 2 and x == 42) else CIN)
                elif not edge: R.air(x, y, z)
            R.set(x, L2 + 4, z, CIN)
    for z in range(11, 26, 4): BG.post_down(R, 43, L2 - 1, z, CIN)
    bench(R, 44, 12, 46, L2, [(45, X + "hologram_projector", {})])
    bench(R, 44, 24, 46, L2, [(44, "lectern", {"facing": "west"}), (46, X + "copper_valve", {})])
    R.set(46, L2 + 1, 18, X + "nuclear_siren")
    for x in range(41, 43):
        for z in range(17, 20): R.mix(x, L2, z, DECK); R.air(x, L2 + 1, z); R.air(x, L2 + 2, z)
    stain(R, [(12, 20, 2), (34, 13, 2), (22, 32, 2)], rng)
    for (x, z) in ((10, 12), (22, 30), (34, 20)): siren(R, x, H - 4, z)
    R.door("west", 18, 1); R.door("east", 30, 1); R.door("north", 13, L1) if False else R.door("north", 25, L2)
    R.door("south", 13, L1) if False else None
    for (x, y, z, w) in ((10, 2, 18, "melee"), (30, 2, 18, "melee"), (20, L1 + 1, 18, "ranged"), (36, L1 + 1, 19, "skirmisher"), (20, L2 + 1, 4, "ranged"),
                         (40, L2 + 1, 28, "ranged"), (45, L2 + 1, 18, "brute")): R.marker(x, y, z, w)
    return R


# ---- the Contaminated Dig ---------------------------------------------------------------------------------------------------------------
def contaminated_dig(v=0):
    """The Contaminated Dig (vertical): the shaft the facility sank on the uranium, 31 square and 38 of climb. A seam of uranium ore runs up
    the middle as a ragged column; the miners' scaffold frame wraps it: decks at 10, 19, 28 and 37 on four sides of the seam, joined by
    scaffold climbs and short flights; the frame's north-east corner has fallen and its decks there are broken stubs. Ore carts on rails at
    the bottom, drums and spoil heaps. Doors: south at the bottom, west at 10, east at 28, north at the top."""
    W, H, D = 31, 44, 31
    M = 15
    R = cave(W, H, D, 9505, v)
    rng = random.Random(9505 + v)
    for x in range(W):
        for z in range(D):
            d = math.hypot(x - M, z - M)
            if d <= 13.5:
                for y in range(2, H - 3): R.air(x, y, z)
                R.set(x, 1, z, ROCK)
    BG.column_disc(R, M, M, 3.2, 2, H - 3, [(ROCK, 3), (X + "radrock_uranium_ore", 2), (X + "acidic_radrock", 1)])
    levels = (10, 19, 28, 37)
    for i, y in enumerate(levels):
        for x in range(M - 9, M + 10):
            for z in range(M - 9, M + 10):
                d = max(abs(x - M), abs(z - M))
                if 4 <= d <= 7:
                    if i >= 1 and x > M + 2 and z < M - 2 and (x + z + y) % 3: continue          # the fallen corner
                    R.mix(x, y, z, DECK)
                    for yy in (y + 1, y + 2): R.air(x, yy, z)
                elif d == 8 and R.is_air(x, y, z) and R.is_air(x, y + 1, z) and (x + z) % 2 == 0 and not (abs(x - M) <= 1 or abs(z - M) <= 1):
                    R.set(x, y + 1, z, REBAR)
        for (x, z) in ((M - 7, M - 7), (M + 7, M + 7), (M - 7, M + 7), (M + 7, M - 7)): leg(R, x, z, y)
    for (x, z, y0, y1) in ((M - 6, M + 8, 1, 10), (M + 8, M + 6, 10, 19), (M - 8, M - 6, 19, 28), (M + 6, M + 8, 28, 37)):
        for y in range(y0 + 1, y1 + 1): R.set(x, y, z, SCAF, bottom="false")
        for y in (y1 + 1, y1 + 2): R.air(x, y, z)
        for (a, b) in ((x, z - 1) if abs(z - M) == 8 else (x - 1 if x > M else x + 1, z),):
            R.mix(a, y1, b, DECK)
    for (x, z) in ((M - 8, M + 8), (M + 8, M + 8)): pass
    for x in range(3, 28): R.set(x, 2, M + 11, "rail", shape="east_west") if R.is_air(x, 2, M + 11) else None
    for (x, z) in ((8, 26), (22, 26), (5, 8), (25, 6)): drums(R, [(x, z), (x + 1, z)], 2)
    for (x, z) in ((6, 22), (24, 22)):
        for k in range(3): R.set(x + k, 2, z, "gravel"); R.set(x + 1, 3, z, "gravel")
    stain(R, [(M, M + 7, 2), (M - 8, M, 2)], rng)
    for y in (6, 15, 24, 33): siren(R, M + 4, y, M, "east") if R.is_air(M + 4, y, M) else None
    for x in range(W):                                                                # tunnels in at each door's level
        pass
    for (face, along, y) in (("south", M, 1), ("west", M, 10), ("east", M, 28), ("north", M, 37)):
        dx, dz = {"south": (0, -1), "west": (1, 0), "east": (-1, 0), "north": (0, 1)}[face]
        x, z = {"south": (along, D - 1), "west": (0, along), "east": (W - 1, along), "north": (along, 0)}[face]
        for k in range(0, 9):
            for s in (-1, 0, 1):
                xx, zz = x + dx * k + (s if dz else 0), z + dz * k + (s if dx else 0)
                if math.hypot(xx - M, zz - M) <= 13.5 and k > 0 and max(abs(xx - M), abs(zz - M)) <= 7: break
                R.mix(xx, y, zz, DECK if y > 1 else [(ROCK, 1)])
                for up in (1, 2, 3): R.air(xx, y + up, zz)
        R.door(face, along, y)
    for (x, y, z, w) in ((M + 8, 2, M, "melee"), (M - 8, 2, M + 2, "melee"), (M, 11, M - 6, "ranged"), (M + 6, 20, M + 2, "skirmisher"), (M - 6, 29, M, "ranged"),
                         (M, 38, M + 6, "brute")): R.marker(x, y, z, w)
    return R


# ---- the Quarantine Ward ---------------------------------------------------------------------------------------------------------------
def quarantine_ward(v=0):
    """The Quarantine Ward (combat, ambush): where the facility kept its own when the contamination reached them. A corridor down the middle,
    cells either side behind iron bars (cots, a bucket, scratched notes on lecterns), a decontamination hall at the east end (shower heads of
    rods over drains), a nurses' station on a raised floor; at the west the cave has broken in through the wall and acid seeps over the
    floor, a barricade of scrap and drums thrown up against it. Doors: east, north (the station), west (through the breach)."""
    W, H, D = 37, 13, 29
    R = cave(W, H, D, 9506, v)
    rng = random.Random(9506 + v)
    R.carve(2, 2, 2, W - 3, 8, D - 3)
    R.floor(2, 2, W - 3, D - 3, 1, LABF)
    for x in range(2, W - 2):
        for y in range(2, 9):
            for z in (1, D - 2): R.mix(x, y, z, LABW)
    CZ0, CZ1 = 11, 17
    for x in range(4, 26):                                                           # cell fronts along both sides of the corridor
        for (z, cz) in ((CZ0 - 1, CZ0 - 1), (CZ1 + 1, CZ1 + 1)):
            for y in range(2, 6): R.set(x, y, z, "iron_bars" if (x - 4) % 5 else "smooth_stone")
            R.set(x, 6, z, "smooth_stone")
    for x in range(4, 27, 5):                                                        # cell walls, a door gap in each front
        for z in list(range(2, CZ0 - 1)) + list(range(CZ1 + 2, D - 2)):
            for y in range(2, 7): R.mix(x, y, z, LABW)
    for x in range(6, 26, 5):
        for z in (CZ0 - 1, CZ1 + 1): R.air(x, 2, z); R.air(x, 3, z)
    for x in range(5, 26, 5):                                                        # each cell: a cot, a bucket
        for (z1, z2) in ((3, 4), (D - 5, D - 4)):
            R.set(x + 1, 2, z1, "white_carpet"); R.set(x + 2, 2, z1, "white_carpet")
        R.set(x + 3, 2, 3, "cauldron"); R.set(x + 3, 2, D - 4, "lectern", facing="north") if x % 2 else None
    for x in range(4, 27):
        for z in range(2, CZ0 - 1): R.set(x, 7, z, "smooth_stone")
        for z in range(CZ1 + 2, D - 2): R.set(x, 7, z, "smooth_stone")
    # the decontamination hall at the east: drains under shower rods
    for x in range(28, W - 3):
        for z in range(4, D - 4, 3):
            if x % 3 == 0: R.set(x, 1, z, X + "drain"); R.set(x, 8, z, "lightning_rod", facing="down")
    for z in range(3, D - 3): R.set(27, 2, z, CINW) if not 12 <= z <= 16 else None
    # the nurses' station on a raised floor at the north-east
    R.platform(28, 2, W - 3, 7, 3, top=LABF, rail=True, gaps=[(30, 7), (31, 7)])
    R.flight(30, 10, "north", 1, 3, width=2, name="stone_brick_stairs")
    bench(R, 29, 3, 33, 3, [(30, X + "hologram_projector", {}), (32, "brewing_stand", {})]); R.set(W - 4, 4, 5, "barrel", facing="up")
    # the breach at the west: the wall gone, the cave in, acid on the floor, the barricade
    for z in range(8, 21):
        for y in range(2, 9): R.air(1, y, z); R.air(2, y, z)
        R.set(1, 1, z, ROCK)
    for (x, z) in ((2, 12), (3, 13), (2, 14), (3, 15), (2, 16), (4, 14)): R.set(x, 1, z, ACID) if (x + z) % 2 else R.set(x, 1, z, X + "unrefined_waste")
    for (x, z, b) in ((6, 11, SCRAP), (6, 12, X + "waste_drum"), (6, 16, X + "rusty_barrel"), (6, 17, SCRAP), (7, 11, SCRAP)):
        R.set(x, 2, z, b, **({"facing": "up"} if "drum" in b or "barrel" in b else {}))
    R.set(6, 3, 11, PLATE); R.set(6, 3, 17, PLATE)
    stain(R, [(15, 14, 2), (22, 13, 1)], rng)
    for x in (8, 18, 30): siren(R, x, 8, 14)
    R.door("east", 14, 1); R.door("north", 31, 3); R.door("west", 14, 1)
    for (x, y, z, w) in ((12, 2, 14, "melee"), (20, 2, 14, "melee"), (31, 4, 4, "ranged"), (8, 2, 4, "skirmisher"), (17, 2, D - 4, "melee"), (32, 2, 20, "brute")): R.marker(x, y, z, w)
    return R


# ---- the Deep Bunker --------------------------------------------------------------------------------------------------------------------
def deep_bunker(v=0):
    """The Deep Bunker (a multi-room complex): the facility's shelter, cinder-walled rooms off a corridor: a dormitory of bunks, the mess, the
    armoury racks, the generator room round a nuclear furnace (still warm), and the command room, sealed from inside: its only way in now is
    the air vent, a crawl from the generator room's ceiling. Doors: west and east on the corridor, south from the generator room."""
    W, H, D = 33, 14, 33
    R = cave(W, H, D, 9507, v)
    for x in range(1, W - 1):
        for z in range(1, D - 1):
            for y in range(1, 10): R.mix(x, y, z, [(CIN, 5), ("smooth_stone", 1)])
    def room_box(x0, z0, x1, z1):
        R.carve(x0, 2, z0, x1, 5, z1)
        R.floor(x0, z0, x1, z1, 1, [("smooth_stone", 3), ("polished_andesite", 1)])
    room_box(1, 14, W - 2, 18)                                                        # the corridor east-west
    rooms = {"dorm": (2, 2, 14, 12), "mess": (18, 2, 30, 12), "armoury": (2, 20, 14, 30), "generator": (18, 20, 30, 30)}
    for k, (x0, z0, x1, z1) in rooms.items():
        room_box(x0, z0, x1, z1)
        mx = (x0 + x1) // 2
        dz = z1 + 1 if z1 < 14 else z0 - 1
        for s in (-1, 0, 1):
            for y in (2, 3, 4): R.air(mx + s, y, dz)
    d = rooms["dorm"]
    for x in range(d[0] + 1, d[2], 3):
        for z in (d[1] + 1, d[3] - 1):
            R.set(x, 2, z, "white_carpet"); R.set(x, 3, z, "spruce_slab", type="bottom") if False else None
            R.set(x, 4, z, "spruce_slab", type="bottom")
            for y in (2, 3, 4): R.set(x - 1, y, z, "iron_bars") if x - 1 > d[0] else None
    m = rooms["mess"]
    for z in (m[1] + 3, m[1] + 7):
        for x in range(m[0] + 2, m[2] - 1): R.set(x, 2, z, "spruce_slab", type="top") if x % 4 else R.set(x, 2, z, CIN)
    R.set(m[2] - 1, 2, m[1] + 1, "smoker", facing="west", lit="false"); R.set(m[2] - 1, 2, m[1] + 2, "cauldron")
    a = rooms["armoury"]
    for x in range(a[0] + 1, a[2]):
        for y in (3, 4): R.set(x, y, a[3], "iron_bars") if x % 2 else R.set(x, y, a[3], "dark_oak_planks")
    R.set(a[0] + 2, 2, a[1] + 2, X + "metal_barrel", facing="up"); R.set(a[0] + 3, 2, a[1] + 2, X + "metal_barrel", facing="up"); R.set(a[2] - 2, 2, a[1] + 2, "smithing_table")
    g = rooms["generator"]
    gx, gz = (g[0] + g[2]) // 2, (g[1] + g[3]) // 2 + 1
    for dx in (-1, 0, 1):
        for dz in (-1, 0, 1):
            R.set(gx + dx, 2, gz + dz, X + ("nuclear_furnace" if dx == dz == 0 else "nuclear_furnace_component"), **({"facing": "north"} if dx == dz == 0 else {}))
    for (x, z) in ((g[0] + 1, g[1] + 1), (g[2] - 1, g[1] + 1)): pipe(R, x, z, 2, 5)
    # the command room: a raised room over the generator's south half, its door bricked, reached only by a vent
    R.carve(20, 7, 22, 28, 9, 29)
    R.floor(20, 22, 28, 29, 6, [("smooth_stone", 1)])
    bench(R, 21, 28, 27, 6, [(22, X + "hologram_projector", {}), (24, "lectern", {"facing": "north"}), (26, X + "nuclear_siren", {})])
    R.set(27, 7, 23, "chest", facing="west"); R.set(21, 7, 23, X + "metal_barrel", facing="up")
    for y in range(6, 8): R.air(19, y, 21) if False else None
    for x in range(14, 20):                                                           # the vent: a crawl one high from over the generator
        R.air(x, 6, 25); R.set(x, 5, 25, X + "scrap_metal_plate"); R.set(x, 7, 25, X + "scrap_metal_plate")
    BG.ladder(R, 14, 24, 1, 5, "south", back=CIN)
    R.air(14, 6, 24); R.air(14, 6, 25)
    for x in range(1, W - 1, 6): siren(R, x, 5, 16) if R.is_air(x, 5, 16) else None
    R.door("west", 16, 1); R.door("east", 16, 1); R.door("south", 24, 1)
    for (x, y, z, w) in ((8, 2, 16, "melee"), (24, 2, 16, "melee"), (8, 2, 7, "melee"), (24, 2, 7, "ranged"), (8, 2, 25, "skirmisher"), (24, 2, 26, "brute"),
                         (23, 7, 25, "ranged")): R.marker(x, y, z, w)
    return R


# ---- small rooms ----------------------------------------------------------------------------------------------------------------------
def observation_post(v=0):
    """The Observation Post (small; combat, treasure): a cinder booth with a glass front on scaffold stilts over a pit of waste, the
    researchers' instruments still on its bench; a scaffold climbs to it, a catwalk runs from it to the far door. Doors: south on the floor,
    north on the catwalk."""
    W, H, D = 17, 14, 15
    R = cave(W, H, D, 9508, v)
    R.carve(1, 2, 1, W - 2, H - 3, D - 2)
    R.floor(1, 1, W - 2, D - 2, 1, ROCK)
    for x in range(4, 13):
        for z in range(5, 11): R.set(x, 1, z, X + "unrefined_waste" if (x + z) % 3 else ACID)
    PY = 6
    for x in range(5, 12):
        for z in range(1, 6):
            R.mix(x, PY, z, [(CIN, 2), (PLATE, 1)])
            edge = x in (5, 11) or z == 1
            if (x in (5, 11) and z in (1, 5)): leg(R, x, z, PY)
            for y in (PY + 1, PY + 2, PY + 3):
                if edge and not (x == 8 and z == 1 and y < PY + 3): R.set(x, y, z, CIN)
                elif z == 5 and y == PY + 2 and not edge: R.set(x, y, z, "glass_pane")
            R.set(x, PY + 4, z, CINSL, type="bottom")
    bench(R, 6, 4, 10, PY, [(7, X + "spelunkery_table", {}), (9, "lectern", {"facing": "south"})]) if False else None
    R.set(7, PY + 1, 2, X + "hologram_projector"); R.set(9, PY + 1, 2, "chest", facing="south"); R.set(10, PY + 1, 3, "barrel", facing="up")
    scaf(R, 13, 3, 1, PY)
    R.mix(12, PY, 3, DECK)
    for x in (11,):
        for y in (PY + 1, PY + 2): R.air(x, y, 3)
    for z in range(0, 1): pass
    R.door("south", 8, 1); R.door("north", 8, PY)
    for (x, y, z, w) in ((3, 2, 12, "melee"), (13, 2, 12, "melee"), (8, PY + 1, 3, "ranged"), (14, 2, 7, "skirmisher")): R.marker(x, y, z, w)
    return R


def sample_store(v=0):
    """The Sample Store (small, hidden; treasure, curse): a cold store of the samples the researchers took: racks of barrels and rods, a sealed
    cabinet, waste leaking from one drum. Doors: west and north."""
    W, H, D = 11, 9, 11
    R = cave(W, H, D, 9509, v)
    R.carve(1, 2, 1, W - 2, H - 3, D - 2)
    R.floor(1, 1, W - 2, D - 2, 1, LABF)
    R.platform(1, 1, 4, 9, 2, top=LABF, rail=True, gaps=[(4, 5)])
    R.stairs(5, 2, 5, "west", name="stone_brick_stairs")
    rack(R, 6, 9, 1, 1, shelf=2, posts=3)
    for z in (2, 4, 7, 8): R.set(1, 3, z, X + "metal_barrel", facing="up"); R.set(1, 4, z, X + "uranium_rod") if z % 2 else None
    R.set(2, 3, 9, "chest", facing="north"); R.set(8, 2, 8, X + "waste_drum", facing="up"); R.set(8, 1, 7, X + "unrefined_waste")
    siren(R, 5, H - 3, 5)
    R.door("west", 7, 1) if False else R.door("north", 7, 1)
    R.door("south", 7, 1)
    for (x, y, z, w) in ((7, 2, 5, "melee"), (3, 3, 3, "ranged"), (6, 2, 8, "melee"), (3, 3, 7, "skirmisher")): R.marker(x, y, z, w)
    return R


# ---- the Reactor Hall (boss_arena_b) -----------------------------------------------------------------------------------------------------
def reactor_hall(v=0):
    """The Reactor Hall (the boss room's second form, boss_arena_b): the Meltdown's box (77 square, a south doorway) as the facility's reactor
    hall before the sump took it: the reactor in the middle (a core of nuclear furnace parts in a cinder drum, rods standing out of it, its
    shield half torn), a flooded trench of acid round it crossed by four plate bridges, a ring of scaffold towers on the floor beyond with a
    catwalk ring twelve up joining them, and cooling pipes up the walls. The boss holds the reactor's deck."""
    S, H, M = 77, 34, 38
    R = cave(S, H, S, 4505, v)
    for x in range(S):
        for z in range(S):
            d = math.hypot(x - M, z - M)
            if d <= 35:
                for y in range(2, H - 3): R.air(x, y, z)
                R.mix(x, 1, z, [(CIN, 3), (ROCK, 2), ("smooth_stone", 1)])
            if 13 <= d <= 17:
                R.set(x, 1, z, ACID); R.set(x, 0, z, X + "acidic_radrock")
    for x in range(S):
        for z in range(S):
            d = math.hypot(x - M, z - M)
            if d <= 12.5: R.set(x, 2, z, CIN); R.mix(x, 3, z, [(CIN, 2), (PLATE, 1)])
    for f, (dx, dz) in FACES.items():                                                 # a flight off the deck and a bridge over the acid each way
        rx, rz = -dz, dx
        for k in range(13, 18):
            for w in (-1, 0, 1): R.mix(M - dx * k + rx * w, 2, M - dz * k + rz * w, DECK)
        for w in (-1, 0, 1):
            R.set(M - dx * 13 + rx * w, 3, M - dz * 13 + rz * w, X + "radrock_stairs", facing=f)
    for x in range(S):                                                                # the core: a drum of cinder, parts and rods inside, its shield torn
        for z in range(S):
            d = math.hypot(x - M, z - M)
            if 4.5 <= d < 5.5:
                a = math.degrees(math.atan2(z - M, x - M)) % 360
                h = 14 if not 200 < a < 290 else 6
                for y in range(4, 4 + h): R.set(x, y, z, CIN if y % 4 else "tinted_glass")
            elif d < 2.5:
                for y in range(4, 10): R.set(x, y, z, X + "nuclear_furnace_component" if (x + y + z) % 2 else X + "block_of_uranium")
    for (x, z) in ((M - 3, M), (M + 3, M), (M, M - 3), (M, M + 3)):
        for y in range(4, 12): R.set(x, y, z, X + "uranium_rod") if y % 2 else None
    TY = 12
    for k in range(8):                                                                # scaffold towers and the catwalk ring
        a = math.radians(45 * k + 22.5)
        tx, tz = round(M + 25 * math.cos(a)), round(M + 25 * math.sin(a))
        for dx in (0, 2):
            for dz in (0, 2):
                for y in range(2, TY): R.set(tx + dx - 1, y, tz + dz - 1, SCAF, bottom="false")
        scaf(R, tx, tz, 1, TY)
    BG.ring_gallery(R, M, M, 23.5, 26.5, TY, DECK, REBAR)
    for k in range(8):
        a = math.radians(45 * k + 22.5)
        tx, tz = round(M + 25 * math.cos(a)), round(M + 25 * math.sin(a))
        for y in (TY + 1, TY + 2): R.air(tx, y, tz)
        R.set(tx, TY, tz, SCAF, bottom="false")
    for k in range(16):                                                               # cooling pipes up the walls
        a = math.radians(22.5 * k)
        px, pz = round(M + 34 * math.cos(a)), round(M + 34 * math.sin(a))
        for y in range(2, H - 4): R.set(px, y, pz, "lightning_rod", facing="up") if R.is_air(px, y, pz) else None
    for (x, z) in ((M - 20, M - 8), (M + 20, M + 8), (M - 8, M + 20), (M + 8, M - 20), (M - 22, M + 14), (M + 22, M - 14)):
        drums(R, [(x, z), (x + 1, z), (x, z + 1)], 2); R.set(x, 3, z, X + "waste_drum", facing="up")
    for k in range(16):                                                               # cover: cinder barricades the crews threw up, toppled scaffold
        a = math.radians(22.5 * k + 11)
        r = 20.5 if k % 2 else 30.5
        bx, bz = round(M + r * math.cos(a)), round(M + r * math.sin(a))
        tx, tz = -math.sin(a), math.cos(a)
        for j in range(-2, 3):
            x, z = round(bx + tx * j), round(bz + tz * j)
            if not R.is_air(x, 2, z): continue
            if k % 4 == 3: R.set(x, 2, z, SCAF, bottom="false"); R.set(x, 3, z, SCAF, bottom="false") if j % 2 else None
            else: R.set(x, 2, z, CIN if abs(j) < 2 else CINSL, **({} if abs(j) < 2 else {"type": "bottom"})); R.set(x, 3, z, CINW) if j == 0 else None
    for k in range(6):
        a = math.radians(60 * k)
        siren(R, round(M + 30 * math.cos(a)), H - 4, round(M + 30 * math.sin(a)))
    for z in range(S - 4, S):
        for x in range(M - 2, M + 3):
            for y in range(2, 6): R.air(x, y, z)
            R.set(x, 1, z, CIN)
    R.door("south", M, 1, main=True)
    return R


# ---- ports from WDA's plague asylum and mining system -----------------------------------------------------------------------------------
def facility_remap(n, p, x, y, z):
    """WDA's asylum wards and mine shafts as the facility's: their stone becomes radrock and cinder, timber the facility's rusted scaffold and
    plate, their lamps gone dark (the set has no lanterns), their water acid."""
    s = n.split(":")[-1]
    if s in ("lantern", "soul_lantern", "torch", "wall_torch", "soul_torch", "soul_wall_torch", "sea_lantern", "glowstone", "shroomlight", "redstone_lamp", "jack_o_lantern"):
        return (X + "radrock_uranium_ore", {}) if s in ("glowstone", "shroomlight", "sea_lantern", "redstone_lamp") else None
    if s == "water": return (ACID, {})
    if s in ("stone", "cobblestone", "andesite", "tuff", "deepslate", "cobbled_deepslate", "blackstone", "basalt", "smooth_basalt", "dirt", "coarse_dirt", "gravel_x"):
        return (ROCK, {})
    if s in ("stone_bricks", "mossy_stone_bricks", "polished_andesite", "deepslate_bricks", "deepslate_tiles", "polished_blackstone_bricks", "polished_deepslate"):
        return (DP.pick([(CIN, 3), ("cracked_stone_bricks", 1), ("smooth_stone", 1)], x, y, z), {})
    if s.endswith(("_planks",)) or s.endswith(("_log", "_wood")): return (DP.pick([(PLATE, 2), (SCRAP, 1)], x, y, z), {})
    if s.endswith("_fence"): return (REBAR, {})
    if s.endswith(("_leaves",)) or s in ("vine", "moss_block", "moss_carpet", "grass", "tall_grass", "fern"): return None
    if s.endswith("_slab") and any(w in s for w in ("oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry")): return (CINSL, {"type": p.get("type", "bottom")})
    if s.endswith("_stairs") and any(w in s for w in ("oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry")): return (CINS, p)
    if s in ("stone_brick_stairs", "cobblestone_stairs", "stone_stairs", "deepslate_brick_stairs", "cobbled_deepslate_stairs", "andesite_stairs"): return (CINS, p)
    if s in ("stone_brick_slab", "cobblestone_slab", "stone_slab", "deepslate_brick_slab", "cobbled_deepslate_slab", "andesite_slab"): return (CINSL, p)
    if s.endswith("_wall") and not s.endswith("_banner"): return (CINW, p)
    return (n, p)


PORTS = {
    "split_ward": WDA + "plague_asylum/plague_asylum_room_1_double.nbt",
    "infirmary": WDA + "plague_asylum/plague_asylum_room_2_double.nbt",
    "cell_wing": WDA + "plague_asylum/plague_asylum_room_3_cells.nbt",
    "shaft_junction": WDA + "mining_system/mining_system_triple_0.nbt",
    "shaft_bend": WDA + "mining_system/mining_system_turn_0.nbt",
}


def trim_box(path):
    import room_check as rc
    size, g, _, _, _ = rc.load(os.path.join(DP.REFS, path))
    ys = [p[1] for p in g]
    return (0, 0, 0, size[0] - 1, min(size[1] - 1, max(ys) + 1), size[2] - 1)


def ported(name):
    path = PORTS[name]
    p = DP.Port(path, abs(hash(name)) % 10000, TOX, remap=facility_remap, box=trim_box(path))
    R = p.room
    p.seal(ROCK)
    for d in DP.second_door(p, p.doorways_from_jigsaws()): DP.door_through(R, *d)
    DP.finish(R, name)
    rng = random.Random(len(name))
    cells = [(x, z) for x in range(3, R.sx - 3, 5) for z in range(3, R.sz - 3, 5)]
    for (x, z) in cells[::4]: spill(R, x, z, 1, rng)                                  # every room fouled (the set's rule)
    return R


ROOMS = {"research_atrium": research_atrium, "containment_vault": containment_vault, "toxic_reservoir": toxic_reservoir, "processing_plant": processing_plant,
         "contaminated_dig": contaminated_dig, "quarantine_ward": quarantine_ward, "deep_bunker": deep_bunker, "observation_post": observation_post,
         "sample_store": sample_store, "boss_arena_b": reactor_hall}
CHECK = {"boss_arena_b": dict(max_open=1.0, min_reach=0.8, show=("flat",))}


def make(name, draft=None):
    if name in PORTS: R = ported(name); chk = dict(max_open=0.3)
    else: R = ROOMS[name](0); chk = {"max_open": 0.3, **CHECK.get(name, {})}
    import make_frozen_rooms as F
    F.connect(R)
    auto_markers(R)
    check(R, name, **chk)
    R.write(FOLDER, name, path=os.path.join(draft, name + ".nbt") if draft else None)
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
            print(f"!! {name}: {str(e)[-700:]}"); bad.append(name)
    if bad: raise SystemExit(f"failed: {bad}")
