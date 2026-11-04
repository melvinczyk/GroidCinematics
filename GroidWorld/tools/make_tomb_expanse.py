"""The Cursed Tomb's expansion (docs/delve/tomb.md, "Expansion"): the necropolis round the pyramid, the history of a people told in what they
buried. The Street of Tombs (a buried street of mausoleums with a terrace of rock-cut tombs over it), the King's Crypt (a domed cross with an
ambulatory round the king), the Mortuary Temple (a pylon, two colossi, a hypostyle and a sanctuary), the Treasure Vault (a sunken treasury
ringed by a walk, a bridge of falling tiles), the Deep Shaft (a columbarium three sides of stair high), the Catacombs (galleries of burial
niches on two levels, chambers off them, an ossuary walled up), the Sun Court (the second boss arena: the king's solar barque on its cradle),
and small rooms: the Priests' Quarters and the Serdab. Ported from Epic Structures' sand dungeon (Epic Structures: Dungeons 1.2.5, used with
the user's permission): the Sunken Courts, the Buried Halls, the Sand Ziggurat, the Desert Well, the Vaulted Crossing, the Pillared Gallery
and the Narrow Stair.

    python tools/make_tomb_expanse.py [room ...] [--draft DIR]      (from GroidWorld/; ports need DELVE_REFS, the reference extract)
"""
import argparse, math, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_decor as dec
import delve_big as BG
import delve_port as DP
import delve_parts
import make_tomb_rooms as T
from make_tomb_rooms import (TOMB, MASS, FLOOR, WORN, MUD, C, GY, new, hollow, frieze, column, stub, pier, coffin, brazier, lamp, mural, niche, heap,
                             dart)
from delve_kit import Room, check, auto_markers, FACES, OPP

FOLDER = "tomb/delve"
ST = "smooth_sandstone_stairs"
SLAB = "smooth_sandstone_slab"
WALL = "sandstone_wall"
EPIC = "epic/data/epic/structures/epic_dungeon/sand_dungeon/"


def top_air(R, x, z):
    y = R.sy - 2
    while y > 0 and not R.is_air(x, y, z): y -= 1
    return y


def hang(R, x, z, n=2):
    y = top_air(R, x, z)
    if y > 3: lamp(R, x, y, z, n)


def obelisk(R, x, z, fy, h):
    """An obelisk on a stepped base: a 3-square plinth, a shaft of cut sandstone tapering to a gilded tip."""
    for dx in (-1, 0, 1):
        for dz in (-1, 0, 1): R.set(x + dx, fy + 1, z + dz, "chiseled_sandstone" if dx == dz == 0 else SLAB, **({} if dx == dz == 0 else {"type": "bottom"}))
    for y in range(fy + 2, fy + h): R.set(x, y, z, "cut_sandstone" if y % 4 else "chiseled_red_sandstone")
    R.set(x, fy + h, z, "gold_block")


def mausoleum(R, x0, z0, w, d, fy, top, door_face, open_=True, gold=False):
    """A mausoleum on the street: walls of cut sandstone {w} by {d} from floor fy to a flat roof at {top} with a parapet, pilasters at its
    corners, a doorway on {door_face}; inside, a sarcophagus on a bier."""
    for x in range(x0, x0 + w):
        for z in range(z0, z0 + d):
            edge = x in (x0, x0 + w - 1) or z in (z0, z0 + d - 1)
            for y in range(fy + 1, top):
                if edge: R.set(x, y, z, "chiseled_sandstone" if (x in (x0, x0 + w - 1) and z in (z0, z0 + d - 1)) else ("cut_sandstone" if y != fy + 3 else C + "polished_sandstone"))
                else: R.air(x, y, z)
            R.mix(x, fy, z, FLOOR)
            R.set(x, top, z, "cut_sandstone" if edge else "smooth_sandstone")
            if edge and R.is_air(x, top + 1, z): R.set(x, top + 1, z, WALL)
    mx, mz = x0 + w // 2, z0 + d // 2
    dx, dz = FACES[door_face]
    px, pz = {"north": (mx, z0), "south": (mx, z0 + d - 1), "west": (x0, mz), "east": (x0 + w - 1, mz)}[door_face]
    side = (1, 0) if door_face in ("north", "south") else (0, 1)
    if open_:
        for k in (-1, 0, 1):
            for y in (fy + 1, fy + 2, fy + 3): R.air(px + side[0] * k, y, pz + side[1] * k)
        R.set(px, fy + 4, pz, "chiseled_red_sandstone")
    else:
        for k in (-1, 0, 1):
            for y in (fy + 1, fy + 2, fy + 3): R.set(px + side[0] * k, y, pz + side[1] * k, "sandstone" if (k + y) % 2 else "cut_red_sandstone")
    coffin(R, mx - 1 if door_face in ("north", "south") else mx, fy, mz if door_face in ("north", "south") else mz - 1,
           "east" if door_face in ("north", "south") else "south", gold=gold, open_=open_ and not gold)
    return (px, pz)


# ---- the Street of Tombs -----------------------------------------------------------------------------------------------------------
def street_of_tombs(v=0):
    """The Street of Tombs (a landmark; elite, combat): a buried street 55 long under the sand. A paved way runs east to west between rows of
    obelisks; on its south side stand four mausoleums of the great families, their flat roofs a terrace nine up joined by plank bridges (a
    stair climbs the west one); on its north side the cavern's cliff has been cut into a terrace eight up, a broad stair to it, and three
    rock-cut tombs behind their pillared facades. Drifts of sand have come down through the roof at the east end. Doors: west and east on
    the street, west on the cliff terrace."""
    W, H, D = 55, 24, 35
    R = new(W, H, D, 9301, v)
    R.carve(1, 2, 11, W - 2, H - 3, D - 2)
    for x in range(1, W - 1):
        for z in range(11, D - 1): R.mix(x, 1, z, WORN if z > 21 or z < 13 else FLOOR)
    for x in range(1, W - 1):
        for z in range(14, 21): R.set(x, 1, z, C + "polished_sandstone" if (x + z) % 5 else "cut_sandstone")
    TY = 8
    # the cliff terrace and its rock-cut tombs (z 1-10)
    for x in range(1, W - 1):
        for z in range(8, 11):
            R.mix(x, TY, z, FLOOR)
            for y in range(TY + 1, TY + 6): R.air(x, y, z)
        R.set(x, TY + 1, 11, WALL) if x % 4 else R.set(x, TY + 1, 11, "chiseled_sandstone")
        R.mix(x, TY, 11, MASS)
        for y in range(2, TY): R.mix(x, y, 11, MASS)
    for (x0, gold) in ((6, False), (23, True), (40, False)):
        R.carve(x0, TY + 1, 2, x0 + 8, TY + 5, 7)
        R.floor(x0, 2, x0 + 8, 7, TY, FLOOR)
        for x in range(x0 - 1, x0 + 10):                                                # the facade: pilasters, a lintel, the way in
            for y in range(TY + 1, TY + 6):
                if x in (x0 - 1, x0 + 9) or y == TY + 5: R.set(x, y, 7, "cut_sandstone" if y < TY + 5 else "cut_red_sandstone")
                elif x in (x0 + 1, x0 + 7): R.set(x, y, 7, "chiseled_sandstone" if y in (TY + 1, TY + 4) else "cut_sandstone")
                elif x0 + 3 <= x <= x0 + 5 and y <= TY + 3: R.air(x, y, 7)
                else: R.set(x, y, 7, "smooth_sandstone")
        mural(R, [(x, 7) for x in range(x0 + 2, x0 + 7)], [(TY + 4, "obyb" "o"[:1] if False else "obybo")], "south")
        coffin(R, x0 + 3, TY, 3, "east", gold=gold, open_=not gold)
        for x in (x0, x0 + 8):
            niche(R, x, TY + 1, 4, "east" if x == x0 else "west", "bones")
        brazier(R, x0 + 1, TY, 6); brazier(R, x0 + 7, TY, 6)
    R.flight(46, 21, "north", 1, TY, width=4)                                           # up to the cliff terrace from the street
    for x in range(46, 50): R.air(x, TY + 1, 11)
    for x in range(46, 50):
        for z in range(11, 14):
            if not R.get(x, 1 + (21 - z), z).endswith("stairs"): pass
    # the mausoleums on the south side, their roofs a terrace
    RY = 9
    doors = []
    for (i, x0) in enumerate((3, 16, 29, 42)):
        doors.append(mausoleum(R, x0, 23, 10, 10, 1, RY, "north", open_=(i != 2), gold=(i == 1)))
    for (xa, xb) in ((13, 15), (26, 28), (39, 41)):                                      # plank bridges between the roofs
        for x in range(xa, xb + 1):
            for z in range(26, 30): R.set(x, RY, z, "dark_oak_planks")
            R.set(x, RY + 1, 25, "dark_oak_fence"); R.set(x, RY + 1, 30, "dark_oak_fence")
        for x in (xa - 1, xb + 1):
            for z in range(26, 30): R.air(x, RY + 1, z)
    R.flight(1, 31, "north", 1, RY, width=2) if False else None
    for k in range(RY - 1):                                                              # the west stair onto the first roof: up the west wall
        for w in (1, 2):
            R.set(w, 2 + k, 32 - k, ST, facing="north")
            for y in range(2, 2 + k): R.mix(w, y, 32 - k, MASS)
            for y in range(3 + k, 6 + k): R.air(w, y, 32 - k)
    for w in (1, 2):
        for z in range(22, 25):
            R.mix(w, RY, z, FLOOR)
            for y in range(2, RY): R.mix(w, y, z, MASS)
            for y in range(RY + 1, RY + 4): R.air(w, y, z)
    for z in range(23, 33): R.air(3, RY + 1, z) if z < 25 else None
    for z in (25, 26, 27): R.air(3, RY + 1, z)
    # obelisks along the way, braziers, sand come down at the east end
    for x in (8, 20, 33, 45):
        obelisk(R, x, 13, 1, 9); obelisk(R, x, 21, 1, 9)
    for (x, z) in ((14, 17), (27, 17), (39, 17)): brazier(R, x, 1, z)
    heap(R, [(x, z, 1, max(0, 4 - abs(x - 50) // 2 - abs(z - 17) // 3)) for x in range(44, 54) for z in range(12, 22) if (x + z) % 3])
    for (x, z) in ((10, 17), (24, 15), (36, 19), (48, 15), (6, 9), (30, 9)): hang(R, x, z, 3)
    for (x, z) in ((5, 22), (52, 22)): dec.urn(R, x, 2, z)
    R.door("west", 17, 1); R.door("east", 17, 1); R.door("west", 9, TY)
    for (x, y, z, w) in ((14, 2, 16, "melee"), (30, 2, 18, "melee"), (40, 2, 16, "brute"), (27, TY + 1, 4, "ranged"), (10, TY + 1, 9, "ranged"),
                         (20, RY + 1, 28, "ranged"), (46, RY + 1, 27, "skirmisher"), (8, 2, 28, "melee")): R.marker(x, y, z, w)
    return R


# ---- the King's Crypt ------------------------------------------------------------------------------------------------------------------
def kings_crypt(v=0):
    """The King's Crypt (elite, a landmark): a cross of four burial arms nine wide meeting under a dome 19 across. The king lies at the
    crossing on a dais of three steps, gilded; his queens and princes lie in bays down the arms; round the dome runs an ambulatory eight up,
    reached by a flight in each arm, its rail hung with lamps, and painted murals of his reign on the dome's drum. Doors: at the end of each
    arm (south on the floor, north on the ambulatory's level by its stair)."""
    W, H, D = 41, 22, 41
    M = 20
    R = new(W, H, D, 9302, v)
    for x in range(M - 4, M + 5):
        for z in range(1, D - 1):
            for y in range(2, 9): R.air(x, y, z)
            R.mix(x, 1, z, FLOOR)
    for z in range(M - 4, M + 5):
        for x in range(1, W - 1):
            for y in range(2, 9): R.air(x, y, z)
            R.mix(x, 1, z, FLOOR)
    BG.dome(R, M, M, 10, 10, 2, 18)
    for x in range(W):
        for z in range(D):
            if math.hypot(x - M, z - M) <= 10: R.mix(x, 1, z, FLOOR)
    # the ambulatory at 8
    AY = 8
    for x in range(W):
        for z in range(D):
            d = math.hypot(x - M, z - M)
            if 7.5 <= d <= 10.2:
                R.mix(x, AY, z, FLOOR); R.set(x, AY - 1, z, SLAB, type="top") if R.is_air(x, AY - 1, z) else None
                for y in (AY + 1, AY + 2, AY + 3): R.air(x, y, z)
            elif 6.6 <= d < 7.5 and R.is_air(x, AY, z): R.set(x, AY + 1, z, WALL) if R.is_air(x, AY + 1, z) else None
    for x in range(W):
        for z in range(D):
            d = math.hypot(x - M, z - M)
            if 6.5 <= d < 7.5: R.set(x, AY, z, SLAB, type="top") if R.is_air(x, AY, z) else None
    for x in range(W):
        for z in range(D):
            if 6.5 <= math.hypot(x - M, z - M) < 7.5 and R.get(x, AY, z) == "minecraft:" + SLAB: R.set(x, AY + 1, z, WALL)
    R.flight(16, 4, "south", 1, AY, width=2)                                             # a flight in each arm up onto the ambulatory
    R.flight(24, 36, "north", 1, AY, width=2)
    R.flight(4, 24, "east", 1, AY, width=2)
    R.flight(36, 16, "west", 1, AY, width=2)
    for k in range(4):                                                                 # posts under the ambulatory
        a = math.radians(90 * k + 45)
        BG.post_down(R, round(M + 8.8 * math.cos(a)), AY - 2, round(M + 8.8 * math.sin(a)), ("cut_sandstone", {}))
    # the king's dais
    for (r, y) in ((5.5, 2), (4.2, 3), (3, 4)):
        for x in range(W):
            for z in range(D):
                if math.hypot(x - M, z - M) <= r: R.mix(x, y, z, FLOOR if r < 5 else MASS)
    for f, (dx, dz) in FACES.items():
        rx, rz = -dz, dx
        for k, y in ((6, 2), (5, 3), (4, 4)):
            for w in (-1, 0, 1): R.stairs(M - dx * k + rx * w, y, M - dz * k + rz * w, f, name=ST) if R.is_air(M - dx * k + rx * w, y + 1, M - dz * k + rz * w) else None
    coffin(R, M - 1, 4, M, "east", gold=True)
    for (a, b) in ((-2, -2), (2, -2), (-2, 2), (2, 2)): brazier(R, M + a, 4, M + b)
    # bays in the arms: sarcophagi on low biers against the arm walls
    for (x, z, al) in ((17, 3, "east"), (21, 3, "east"), (17, 37, "east"), (21, 37, "east"), (3, 17, "south"), (3, 21, "south"), (37, 17, "south"), (37, 21, "south")):
        coffin(R, x if al == "east" else x, 1, z, al, open_=(x + z) % 3 == 0)
    for z in range(2, 10, 3):
        for x in (M - 4, M + 4): niche(R, x - (1 if x < M else -1), 2, z, "east" if x < M else "west", "bones" if z % 2 else "urn")
    # murals round the dome's drum at 12
    for k in range(0, 360, 10):
        a = math.radians(k)
        x, z = round(M + 10.5 * math.cos(a)), round(M + 10.5 * math.sin(a))
        if not R.is_air(x, 12, z): R.set(x, 12, z, ("orange_glazed_terracotta", "blue_glazed_terracotta", "yellow_glazed_terracotta")[(k // 10) % 3], facing="north")
    for k in range(8):
        a = math.radians(45 * k)
        hang(R, round(M + 8.8 * math.cos(a)), round(M + 8.8 * math.sin(a)), 2)
    for (x, z) in ((M, 4), (M, D - 5), (4, M), (W - 5, M)): hang(R, x, z, 2)
    R.door("south", M, 1); R.door("west", M, 1); R.door("east", M, 1); R.door("north", M, 1)
    for (x, y, z, w) in ((M + 3, 5, M, "brute"), (M - 7, 2, M + 7, "melee"), (M + 7, 2, M - 7, "melee"), (M, AY + 1, M - 9, "ranged"), (M - 9, AY + 1, M, "ranged"),
                         (M + 9, AY + 1, M + 1, "ranged"), (M, 2, 6, "skirmisher")): R.marker(x, y, z, w)
    return R


# ---- the Mortuary Temple ---------------------------------------------------------------------------------------------------------------
def seated_king(R, x0, z0, fy, facing="east"):
    """A seated colossus of a king facing {facing} (east): a throne block, the body of sandstone, a headdress striped blue and gold, the
    hands on the knees; 12 high. (x0, z0): the back corner (west, north)."""
    for x in range(x0, x0 + 3):                                                          # throne and body
        for z in range(z0, z0 + 5):
            for y in range(fy + 1, fy + 5): R.set(x, y, z, "smooth_sandstone")
    for x in range(x0, x0 + 3):
        for z in range(z0 + 1, z0 + 4):
            for y in range(fy + 5, fy + 9): R.set(x, y, z, "sandstone")
    for x in range(x0 + 3, x0 + 6):                                                     # knees and shins
        for z in (z0, z0 + 1, z0 + 3, z0 + 4):
            for y in range(fy + 1, fy + 4): R.set(x, y, z, "sandstone" if x < x0 + 5 else "smooth_sandstone")
            R.set(x, fy + 4, z, SLAB, type="bottom") if x < x0 + 5 else None
    for x in range(x0, x0 + 3):                                                         # the head and its striped headdress
        for z in range(z0 + 1, z0 + 4):
            for y in range(fy + 9, fy + 12): R.set(x, y, z, "blue_terracotta" if (y + z) % 2 else "yellow_terracotta")
    R.set(x0 + 2, fy + 10, z0 + 2, "smooth_sandstone"); R.set(x0 + 2, fy + 12, z0 + 2, "gold_block")


def mortuary_temple(v=0):
    """The Mortuary Temple (a landmark; combat, elite): the king's temple of the dead, 45 long. Its pylon gate opens west onto a forecourt
    where two seated colossi of the king face the way in; beyond, a hypostyle of lotus columns four by six, its nave raised a step and its
    aisles under galleries eight up (a stair in each corner of the forecourt); at the east end a sanctuary up a flight of steps, where the
    barque of the king's soul rests on its cradle between two side chapels. Doors: west through the pylon, north and south onto the
    galleries, east behind the sanctuary."""
    W, H, D = 45, 22, 33
    R = new(W, H, D, 9303, v)
    R.carve(1, 2, 1, W - 2, H - 3, D - 2)
    R.floor(1, 1, W - 2, D - 2, 1, WORN)
    # the pylon: a massive gate wall at x 1-3 the full height, a gate 5 wide
    for x in range(1, 4):
        for z in range(1, D - 1):
            for y in range(2, H - 3): R.mix(x, y, z, MASS) if not (14 <= z <= 18 and y < 8) else R.air(x, y, z)
    for z in range(14, 19): R.set(2, 8, z, "cut_red_sandstone")
    mural(R, [(4, z) for z in range(5, 12)], [(6, "obybyoo"[:7]), (5, "ccccccc")], "east") if False else None
    # the forecourt x 4-14: two colossi facing west, flanking the way
    seated_king(R, 8, 5, 1, "west") if False else None
    seated_king(R, 9, 4, 1); seated_king(R, 9, 24, 1)
    for x in range(4, 15):
        for z in range(14, 19): R.set(x, 1, z, C + "polished_sandstone")
    # the hypostyle x 15-32: columns every 4, the nave (z 13-19) raised a step, galleries at 8 over the aisles
    for x in range(15, 33):
        for z in range(13, 20): R.set(x, 2, z, SLAB, type="bottom") if x == 15 else R.mix(x, 2, z, FLOOR)
    for z in range(13, 20): R.set(15, 2, z, ST, facing="east")
    GY_ = 8
    for x in range(15, 33):
        for z in list(range(1, 9)) + list(range(24, D - 1)):
            R.mix(x, GY_, z, FLOOR); R.set(x, GY_ - 1, z, SLAB, type="top") if R.is_air(x, GY_ - 1, z) else None
            for y in range(GY_ + 1, GY_ + 4): R.air(x, y, z)
        R.set(x, GY_ + 1, 9, WALL) if x % 4 != 1 else R.set(x, GY_ + 1, 9, "chiseled_sandstone")
        R.set(x, GY_ + 1, 23, WALL) if x % 4 != 1 else R.set(x, GY_ + 1, 23, "chiseled_sandstone")
    for x in range(17, 33, 4):
        for z in (5, 10, 22, 27):
            column(R, x, z, 1 if z in (5, 27) else 1, GY_ - 1 if z in (5, 27) else H - 5)
    R.flight(14, 2, "east", 1, GY_, width=2) if False else None
    R.flight(5, 1, "east", 1, GY_, width=2) if False else None
    R.flight(7, 2, "east", 1, GY_, width=2)                                              # forecourt -> north gallery
    R.flight(7, 30, "east", 1, GY_, width=2)                                             # forecourt -> south gallery
    for x in range(7, 15):
        for z in (1, 2, 30, 31):
            for y in range(2, R.sy - 3):
                pass
    for z in (1, 2): R.mix(15, GY_, z, FLOOR)
    # the sanctuary x 33-43: up a flight of steps to 5, the barque on its cradle, side chapels
    SY = 5
    for x in range(33, W - 1):
        for z in range(5, 28):
            for y in range(2, SY): R.mix(x, y, z, MASS)
            R.mix(x, SY, z, FLOOR)
    R.flight(29, 12, "east", 2, SY, width=9) if False else None
    for k in range(SY - 2):
        for z in range(12, 21): R.stairs(33 + k, 3 + k, z, "east", name=ST)
    for x in range(33, 36):
        for z in range(12, 21):
            for y in range(2, 3 + (x - 33)): R.mix(x, y, z, MASS)
    for x in range(36, 43):                                                             # the cradle and the barque
        for z in (15, 16, 17): R.set(x, SY + 1, z, "cut_red_sandstone") if x in (37, 41) else None
    for x in range(36, 43):
        for z in range(15, 18):
            R.set(x, SY + 2, z, "dark_oak_planks" if z == 16 else "dark_oak_slab", **({} if z == 16 else {"type": "top"}))
    R.set(36, SY + 3, 16, "dark_oak_fence"); R.set(42, SY + 3, 16, "dark_oak_fence"); R.set(39, SY + 3, 16, "gold_block")
    for y in (SY + 4, SY + 5): R.set(39, y, 16, "dark_oak_fence")
    for (z0, z1) in ((5, 10), (22, 27)):                                                # side chapels: walls, an offering table, urns
        for x in range(36, 43):
            for y in range(SY + 1, SY + 5): R.set(x, y, z1 + 1 if z0 == 5 else z0 - 1, "cut_sandstone") if x not in (39, 40) or y > SY + 3 else None
        R.set(41, SY + 1, (z0 + z1) // 2, "cut_red_sandstone"); dec.urn(R, 42, SY + 1, z0 + 1); dec.urn(R, 42, SY + 1, z1 - 1)
    for (x, z) in ((34, 11), (34, 21)): brazier(R, x, SY, z)
    for (x, z) in ((10, 16), (22, 16), (30, 16), (38, 9), (38, 24), (24, 4), (24, 28)): hang(R, x, z, 3)
    for x in range(17, 33, 4): R.set(x, 1, 16, "air") if False else None
    R.door("west", 16, 1); R.door("north", 24, GY_); R.door("south", 24, GY_); R.door("east", 16, SY)
    for (x, y, z, w) in ((12, 2, 16, "melee"), (24, 3, 16, "melee"), (39, SY + 1, 12, "brute"), (24, GY_ + 1, 4, "ranged"), (24, GY_ + 1, 28, "ranged"),
                         (20, 2, 25, "skirmisher"), (28, 2, 7, "melee")): R.marker(x, y, z, w)
    return R


# ---- the Treasure Vault ------------------------------------------------------------------------------------------------------------------
def treasure_vault(v=0):
    """The Treasure Vault (trap, treasure): the kings' treasury, 31 square. A walk four up runs round a sunken treasury where gold and the
    kings' chests lie between four piers; the quick way down is a bridge of glyph tiles across to the treasury's island, and every tile of it
    falls when stepped on (Cataclysm's falling trap over a sand pit), its safe way down a stair in each corner; dart eyes in the walk's wall
    fire across it on a pulse. Doors: west and east on the walk, south down in the treasury."""
    W, H, D = 31, 16, 31
    R = new(W, H, D, 9304, v)
    R.carve(1, 2, 1, W - 2, H - 3, D - 2)
    WY = 4
    for x in range(1, W - 1):
        for z in range(1, D - 1):
            ring = x < 6 or x > W - 7 or z < 6 or z > D - 7
            if ring:
                for y in range(1, WY): R.mix(x, y, z, MASS)
                R.mix(x, WY, z, FLOOR)
            else: R.mix(x, 1, z, FLOOR)
    for x in range(6, W - 6):
        for z in (5, D - 6):
            if not 13 <= x <= 17: R.set(x, WY + 1, z, WALL)
    for z in range(6, D - 6):
        for x in (5, W - 6):
            if not 13 <= z <= 17: R.set(x, WY + 1, z, WALL)
    for (x, z, f) in ((6, 9, "south"), (W - 7, D - 10, "north")):                       # corner stairs down into the treasury
        R.flight(x, z, f, 1, WY, width=2) if False else None
    R.flight(7, 6, "north", 1, WY, width=2) if False else None
    for (x, z, f) in ((6, 10, "north"), (W - 8, D - 11, "south")):
        for k in range(WY - 1):
            zz = z - k if f == "north" else z + k
            for w in (0, 1):
                R.set(x + w, 2 + k, zz, ST, facing=f)
                for y in range(2, 2 + k): R.mix(x + w, y, zz, MASS)
        for w in (0, 1): R.air(x + w, WY + 1, 5 if f == "north" else D - 6)
    # the island and the falling bridge (west walk -> island at x 6-11, z 14-16)
    for x in range(12, 19):
        for z in range(12, 19):
            R.mix(x, 2, z, MASS); R.mix(x, 3, z, MASS); R.mix(x, WY, z, FLOOR)
    for x in range(6, 12):
        for z in range(14, 17):
            R.set(x, WY, z, C + "sandstone_falling_trap"); R.air(x, 3, z); R.air(x, 2, z); R.set(x, 1, z, "sand")
    for z in range(14, 17): R.air(5, WY + 1, z)
    for x in range(12, 19):
        for z in (12, 18): R.set(x, WY + 1, z, WALL) if x not in (12,) else None
    R.flight(15, 19, "north", 1, WY, width=1) if False else None
    for k in range(WY - 1):                                                             # the island's own stair down to the treasury floor
        for w in (14, 15, 16):
            R.set(w, WY - k, 19 + k, ST, facing="north")
            for y in range(2, WY - k): R.mix(w, y, 19 + k, MASS)
        for w in (14, 15, 16): R.air(w, WY + 1, 18)
    # the treasure: gold, chests, urns, on the treasury floor and the island
    for (x, z) in ((8, 8), (22, 8), (8, 22), (22, 22)): T.pier(R, x, z, 1, H - 4)
    for (x, z) in ((15, 15),): R.set(x, WY + 1, z, "chest", facing="south")
    for (x, z) in ((13, 13), (17, 13), (13, 17), (17, 17)): R.set(x, WY + 1, z, "gold_block") if (x + z) % 4 else dec.urn(R, x, WY + 1, z)
    for (x, z) in ((7, 12), (23, 18), (12, 23), (18, 7)): R.set(x, 2, z, "gold_block"); R.set(x + 1, 2, z, "chest", facing="north") if R.is_air(x + 1, 2, z) else None
    for (x, z) in ((10, 20), (20, 10), (20, 20), (10, 10)): dec.urn(R, x, 2, z)
    for (x, z) in ((7, 23), (23, 7)): R.set(x, 2, z, "decorated_pot", facing="north")
    for z in (9, 21):                                                                   # dart eyes in the walk's walls, firing across
        dart(R, 1, WY + 2, z, "east", 50, (z * 3) % 50); dart(R, W - 2, WY + 2, z, "west", 50, (z * 7) % 50)
    for (x, z) in ((15, 3), (15, 27), (3, 15), (27, 15)): brazier(R, x, WY, z)
    for (x, z) in ((15, 9), (15, 21), (9, 15), (21, 15)): hang(R, x, z, 3)
    R.door("west", 22, WY); R.door("east", 8, WY); R.door("south", 22, 1)
    for (x, y, z, w) in ((10, 2, 18, "melee"), (20, 2, 12, "melee"), (15, WY + 1, 13, "brute"), (3, WY + 1, 3, "ranged"), (27, WY + 1, 27, "ranged"),
                         (27, WY + 1, 3, "skirmisher")): R.marker(x, y, z, w)
    return R


# ---- the Deep Shaft ----------------------------------------------------------------------------------------------------------------------
def deep_shaft(v=0):
    """The Deep Shaft (vertical): a burial shaft 19 square and forty high, a columbarium: every wall beside the stair is cut into niches of
    the dead, four rows of them on each wall of each flight. The stair turns about the open well in three long flights to a gallery at the
    top, then three more to a second; a bucket hangs on its rope down the well. Doors: the bottom (south), the first gallery (west), the top
    (north)."""
    W, H, D = 19, 44, 19
    R = new(W, H, D, 9305, v)
    R.carve(2, 2, 2, W - 3, H - 3, D - 3)
    R.floor(2, 2, W - 3, D - 3, 1, FLOOR)
    g1 = delve_parts.spiral(R, 2, 2, W - 3, D - 3, 1, 12, 7, 0, ST, FLOOR, MASS, rail=WALL) if False else None
    g1 = delve_parts.spiral(R, 2, 2, W - 3, D - 3, 1, 11, 10, 9, ST, FLOOR, MASS, rail=WALL)
    for x in range(4, W - 5):                                                         # a floor over the well at the first gallery, open in the middle
        for z in range(4, D - 5):
            if not (7 <= x <= 11 and 7 <= z <= 11) and R.is_air(x, g1, z): R.set(x, g1, z, "dark_oak_planks")
    for x in range(7, 12):
        for z in range(7, 12):
            if x in (7, 11) or z in (7, 11): R.set(x, g1 + 1, z, "dark_oak_fence")
    g2 = delve_parts.spiral(R, 2, 2, W - 3, D - 3, g1, 0, 0, 0, ST, FLOOR, MASS) if False else None
    for x in range(2, W - 2):
        for z in range(2, D - 2):
            for y in range(g1 + 1, g1 + 4): R.air(x, y, z) if not R.get(x, y, z).endswith(("fence", "wall")) else None
    for (x, z) in ((2, 2), (W - 3, D - 3)): pass
    R.flight(2, 12, "north", g1, g1 + 7, width=2) if False else None
    R.flight(3, 14, "north", g1, g1 + 8, width=2) if False else None
    # the second climb: straight flights up the west then north walls from the first gallery to the top floor
    TY = g1 + 9
    R.flight(5, 14, "north", g1, TY, width=2) if False else None
    R.flight(4, 15, "east", g1, g1 + 9, width=2) if False else None
    R.flight(14, 15, "north", g1, TY, width=2)                                           # x 14-15, z 15 to 7, onto the top landing
    for x in range(10, W - 2):
        for z in range(2, 7):
            for y in range(g1 + 1, TY): R.mix(x, y, z, MASS) if y < TY - 0 else None
            R.mix(x, TY, z, FLOOR)
            for y in range(TY + 1, TY + 4): R.air(x, y, z)
    for x in range(10, W - 2):
        R.set(x, TY + 1, 7, WALL) if not 14 <= x <= 15 else None
    # niches: the walls beside the stair, four rows
    for y in range(3, TY, 3):
        for (x, z, f) in [(x, 1, "south") for x in range(3, W - 3, 2)] + [(1, z, "east") for z in range(3, D - 3, 2)] + [(W - 2, z, "west") for z in range(3, D - 3, 2)]:
            ix, iz = x + FACES[f][0], z + FACES[f][1]
            if R.is_air(ix, y, iz) and R.is_air(ix, y + 1, iz) and not R.is_air(x, y - 1, z):
                niche(R, x, y, z, f, ("bones", "urn", "skull", "bones", "pot")[(x + y + z) % 5])
    for y in range(H - 4, 4, -1): R.set(9, y, 9, "chain", axis="y") if y > 6 else None
    R.set(9, 6, 9, "cauldron")
    for (x, z, y) in ((4, 4, g1), (14, 14, 1), (4, 14, TY)): hang(R, x, z, 2) if False else None
    for y in (8, 18, 28): R.set(2, y, 16, "soul_lantern") if R.is_air(2, y, 16) else None
    R.door("south", 9, 1); R.door("west", 9, g1); R.door("north", 13, TY)
    return R


# ---- the Catacombs ----------------------------------------------------------------------------------------------------------------------
def catacombs(v=0):
    """The Catacombs (large; combat, ambush): galleries three wide cut through the rock on a grid, their walls lined with burial niches two
    rows high, and burial chambers opening off them; a second level of galleries over the first, offset half a block of the grid, joined to it
    by two stairs; an ossuary behind a fallen wall, its way in a gap a body wide. Doors: west and east on the lower galleries, north and south
    on the upper."""
    W, H, D = 39, 15, 39
    R = new(W, H, D, 9306, v)
    LY, UY = 1, 7
    lower = [4, 13, 22, 31]
    for a in lower:
        for b in range(2, W - 2):
            for w in range(3):
                for (x, z) in ((a + w, b), (b, a + w)):
                    for y in range(LY + 1, LY + 4): R.air(x, y, z)
                    R.mix(x, LY, z, WORN)
    upper = [8, 17, 26]
    for a in upper:
        for b in range(2, W - 2):
            for w in range(3):
                for (x, z) in ((a + w, b), (b, a + w)):
                    if R.is_air(x, UY - 1, z): continue
                    for y in range(UY + 1, UY + 4): R.air(x, y, z)
                    R.mix(x, UY, z, FLOOR)
    for a in upper:                                                                    # where an upper gallery crosses over a lower, a slab floor
        for b in lower:
            for w in range(3):
                for k in range(3):
                    for (x, z) in ((a + w, b + k), (b + k, a + w)):
                        if R.is_air(x, LY + 1, z): R.set(x, UY, z, "dark_oak_planks"); R.set(x, UY - 1, z, "dark_oak_slab", type="top")
    R.flight(5, 30, "north", LY, UY, width=2) if False else None
    R.flight(31, 20, "south", LY, UY, width=3) if False else None
    for (x, z, f) in ((13, 33, "north"), (22, 3, "south")):                             # stairs between the levels, along a lower gallery
        dz = -1 if f == "north" else 1
        for k in range(UY - LY):
            for w in range(3):
                zz = z + dz * k
                R.set(x + w, LY + 1 + k, zz, ST, facing=f)
                for y in range(LY + 1, LY + 1 + k): R.mix(x + w, y, zz, MASS)
                for y in range(LY + 2 + k, LY + 5 + k): R.air(x + w, y, zz)
    # niches along the lower galleries' walls (two rows) and the upper's (one)
    for x in range(1, W - 1):
        for z in range(1, D - 1):
            if R.is_air(x, LY + 1, z) or R.is_air(x, UY + 1, z): continue
            for (y0, rows) in ((LY + 1, (0, 2)), (UY + 1, (0,))):
                for f, (dx, dz) in FACES.items():
                    ix, iz = x + dx, z + dz
                    if R.inside(ix, y0, iz) and R.is_air(ix, y0, iz) and R.is_air(ix, y0 + 1, iz) and not R.is_air(ix, y0 - 1, iz) and (x * 3 + z * 5) % 4 == 0:
                        for r in rows:
                            if R.is_air(x, y0 + r, z) or not R.is_air(x, y0 + r + 2, z): continue
                            niche(R, x, y0 + r, z, f, ("bones", "skull", "urn", "bones")[(x + z + r) % 4])
                        break
    # burial chambers off the galleries: hollowed blocks with a sarcophagus each
    for (x0, z0) in ((7, 7), (25, 16), (16, 25), (25, 25)):
        R.carve(x0, LY + 1, z0, x0 + 4, LY + 3, z0 + 4)
        R.floor(x0, z0, x0 + 4, z0 + 4, LY, FLOOR)
        coffin(R, x0 + 1, LY, z0 + 2, "east", open_=(x0 % 2 == 1))
        for y in range(LY + 1, LY + 4): R.air(x0 + 2, y, z0 - 1); R.air(x0 + 1, y, z0 - 1); R.air(x0 + 3, y, z0 - 1)
    # the ossuary behind a fallen wall at (34, 34): a gap one wide
    R.carve(34, LY + 1, 34, 37, LY + 3, 37)
    R.floor(34, 34, 37, 37, LY, "bone_block")
    for y in (LY + 1, LY + 2): R.air(35, y, 33)
    for (x, z) in ((34, 34), (37, 34), (34, 37), (37, 37), (36, 37)): dec.skulls(R, x, LY + 1, z)
    R.set(36, LY + 1, 36, "chest", facing="north")
    for (x, z) in ((5, 5), (32, 14), (14, 32), (23, 23), (9, 18), (27, 9)): hang(R, x, z, 1)
    R.door("west", 14, LY); R.door("east", 23, LY); R.door("north", 18, UY); R.door("south", 27, UY)
    for (x, y, z, w) in ((14, 2, 14, "melee"), (23, 2, 23, "melee"), (5, 2, 32, "skirmisher"), (32, 2, 5, "melee"), (18, UY + 1, 9, "ranged"), (9, UY + 1, 27, "ranged")): R.marker(x, y, z, w)
    return R


# ---- small rooms ------------------------------------------------------------------------------------------------------------------------
def priests_quarters(v=0):
    """The Priests' Quarters (small; rest): where the tomb's priests lived among their dead: sleeping mats, a scroll store on a loft, a hearth
    of mud brick, an offering table. Doors: south and west on the floor, north on the loft."""
    W, H, D = 15, 10, 15
    R = new(W, H, D, 9307, v)
    hollow(R, 1, 1, W - 2, D - 2, 1, H - 3, FLOOR)
    R.balcony(1, 1, W - 2, 4, 5, deck="dark_oak_planks", rail=True, posts=4, gaps=[(11, 4)])
    BG.ladder(R, 11, 5, 1, 5, "south", back="cut_sandstone")
    for (x, z) in ((3, 9), (3, 11), (6, 11)): R.set(x, 2, z, "white_carpet"); R.set(x + 1, 2, z, "white_carpet")
    for z in (8, 9, 10): R.set(W - 2, 2, z, "mud_bricks"); R.set(W - 2, 3, z, "mud_bricks")
    R.set(W - 3, 2, 9, "campfire", lit="false", facing="west")
    R.set(7, 2, 7, "cut_red_sandstone"); R.set(7, 3, 7, "decorated_pot", facing="north"); dec.candles(R, 8, 2, 7, 3)
    for x in (2, 4, 6, 8): R.set(x, 6, 2, "chiseled_bookshelf", facing="south")
    dec.urn(R, 3, 6, 3); R.set(9, 6, 2, "chest", facing="south")
    lamp(R, 7, H - 3, 10, 1)
    R.door("south", 7, 1); R.door("west", 10, 1); R.door("north", 6, 5)
    for (x, y, z, w) in ((5, 2, 8, "melee"), (10, 2, 11, "melee"), (5, 6, 3, "ranged"), (9, 2, 6, "skirmisher")): R.marker(x, y, z, w)
    return R


def serdab(v=0):
    """The Serdab (small, hidden; treasure, curse): the sealed room of the king's statue, built so his spirit could look out through a slot in
    the wall. The statue sits on a plinth; offerings lie before it; the slot looks into the way past. Doors: west and east."""
    W, H, D = 11, 10, 13
    R = new(W, H, D, 9308, v)
    hollow(R, 1, 1, W - 2, D - 2, 1, H - 3, FLOOR)
    R.platform(2, 1, 8, 4, 3, top=FLOOR, rail=True, gaps=[(5, 4)])
    R.flight(5, 6, "north", 1, 3, width=1, name=ST)
    for y in range(4, 8): R.set(5, y, 2, "sandstone" if y < 6 else "blue_terracotta")
    R.set(4, 4, 2, "smooth_sandstone"); R.set(6, 4, 2, "smooth_sandstone"); R.set(5, 8, 2, "gold_block")
    for (x, z) in ((3, 6), (7, 6)): R.set(x, 2, z, "decorated_pot", facing="north")
    R.set(8, 2, 9, "chest", facing="west"); dec.candles(R, 3, 2, 8, 2); dec.candles(R, 7, 2, 8, 3)
    for x in (4, 5, 6): R.air(x, 4, 0) if False else None
    lamp(R, 5, H - 3, 8, 1)
    R.door("west", 9, 1); R.door("east", 9, 1)
    for (x, y, z, w) in ((3, 2, 10, "melee"), (7, 2, 10, "melee"), (3, 4, 2, "brute"), (5, 2, 10, "skirmisher")): R.marker(x, y, z, w)
    return R


# ---- the Sun Court (boss_arena_b) ----------------------------------------------------------------------------------------------------------
def sun_court(v=0):
    """The Sun Court (the boss room's second form, boss_arena_b): the Royal Burial's box (75 square, a south doorway) as the court where the
    king's solar barque was laid up: the barque, 27 long, on a cradle of red sandstone three up in the middle, its cabin a shrine; a sunk
    channel round it (dry, its sides stepped); four obelisks at the quarters; colonnades along the walls with a gallery over them; the vault
    painted with stars of gold on lapis."""
    S, H, M = 75, 30, 37
    R = Room(S, H, S, 4504, v, TOMB)
    R.shell()
    R.carve(3, 2, 3, S - 4, H - 3, S - 4)
    R.floor(3, 3, S - 4, S - 4, 1, FLOOR)
    for x in range(S):                                                                # the sunk channel round the cradle: two below, stepped sides
        for z in range(S):
            if 12 <= abs(x - M) <= 16 and abs(z - M) <= 20 or 18 <= abs(z - M) <= 20 and abs(x - M) <= 16:
                R.air(x, 1, z); R.set(x, 0, z, "sand")
    for x in range(S):
        for z in range(S):
            if (abs(x - M) in (12, 16) and abs(z - M) <= 20) or (abs(z - M) in (18, 20) and abs(x - M) <= 16):
                if R.is_air(x, 1, z): R.set(x, 1, z, SLAB, type="bottom")
    for x in range(M - 11, M + 12):                                                    # the cradle platform
        for z in range(M - 17, M + 18):
            R.mix(x, 2, z, MASS); R.mix(x, 3, z, FLOOR)
    for f, (dx, dz) in FACES.items():                                                   # a flight from the court onto a bridge over the channel
        rx, rz = -dz, dx
        outer, inner = (16, 11) if f in ("west", "east") else (20, 17)
        R.flight(M - dx * (outer + 1) - rx * 2, M - dz * (outer + 1) - rz * 2, f, 1, 3, width=5)
        for k in range(inner + 1, outer):
            for w in range(-2, 3):
                x, z = M - dx * k + rx * w, M - dz * k + rz * w
                R.mix(x, 3, z, FLOOR); R.set(x, 2, z, SLAB, type="top")
                if w in (-2, 2) and R.is_air(x, 4, z): R.set(x, 4, z, WALL)
    for z in range(M - 13, M + 14):                                                    # the barque: a hull of dark oak on the cradle
        half = max(1, 4 - abs(z - M) // 4)
        for x in range(M - half, M + half + 1):
            R.set(x, 4, z, "dark_oak_planks")
        for x in (M - half - 1, M + half + 1): R.set(x, 5, z, "dark_oak_slab", type="bottom")
    for (z, f) in ((M - 14, "south"), (M + 14, "north")):                              # a step up onto the hull at bow and stern
        for x in (M - 1, M + 1): R.set(x, 4, z, ST, facing=f)
    for z in (M - 14, M + 14):
        for y in range(4, 9): R.set(M, y, z, "dark_oak_log", axis="y")
        R.set(M, 9, z, "gold_block")
    for x in range(M - 2, M + 3):                                                      # the cabin shrine amidships
        for z in range(M - 3, M + 4):
            edge = x in (M - 2, M + 2) or z in (M - 3, M + 3)
            for y in range(5, 9): R.set(x, y, z, "cut_red_sandstone" if edge and not (z in (M - 3, M + 3) and x == M and y < 8) else "air") if edge or y > 4 else None
            R.set(x, 9, z, "gold_block" if (x + z) % 3 == 0 else "cut_sandstone")
    for z in (M - 3, M + 3):
        for y in (5, 6, 7): R.air(M, y, z)
    for (x, z) in ((M - 1, M), (M + 1, M)): brazier(R, x, 4, z)
    for (x, z) in ((M - 24, M - 24), (M + 24, M - 24), (M - 24, M + 24), (M + 24, M + 24)): obelisk(R, x, z, 1, 16)
    GY_ = 9
    for (x0, z0, x1, z1) in ((3, 3, S - 4, 7), (3, S - 8, S - 4, S - 4), (3, 8, 7, S - 9), (S - 8, 8, S - 4, S - 9)):
        R.balcony(x0, z0, x1, z1, GY_, deck=FLOOR, rail=True, posts=6)
    for x in list(range(3, 8)) + list(range(S - 8, S - 3)):                            # the corners where the galleries meet: no rail between them
        for z in (7, S - 8): R.air(x, GY_ + 1, z)
    for x in range(8, S - 8, 6):
        for z in (8, S - 9): column(R, x, z, 1, GY_ - 1)
    R.flight(9, 16, "north", 1, GY_, width=3) if False else None
    R.flight(11, 15, "north", 1, GY_, width=3)                                         # onto the north gallery, between two columns
    R.flight(65, S - 16, "south", 1, GY_, width=3)                                      # onto the south gallery
    for x in range(8, 11): R.air(x, GY_ + 1, 8) if False else None
    for k in range(0, 200, 7):                                                          # stars on the vault
        x, z = 4 + (k * 13) % (S - 8), 4 + (k * 29) % (S - 8)
        y = top_air(R, x, z) + 1
        if R.inside(x, y, z): R.set(x, y, z, "gold_block" if k % 3 else "lapis_block")
    for x in range(4, S - 4):
        for z in range(4, S - 4):
            y = top_air(R, x, z) + 1
            if R.inside(x, y, z) and R.get(x, y, z) != "minecraft:gold_block" and (x + z) % 9 == 0: R.set(x, y, z, "lapis_block")
    for k in range(12):
        a = math.radians(30 * k)
        hang(R, round(M + 26 * math.cos(a)), round(M + 26 * math.sin(a)), 4)
    for z in range(S - 4, S):
        for x in range(M - 2, M + 3):
            for y in range(2, 6): R.air(x, y, z)
            R.mix(x, 1, z, FLOOR)
    R.door("south", M, 1, main=True)
    return R


# ---- ports from Epic Structures' sand dungeon --------------------------------------------------------------------------------------------
def tomb_remap(n, p, x, y, z):
    """Epic's sand dungeon as the tomb's: its trees and grass gone to sand and dead bush (nothing grows here), its logs become cut sandstone
    posts, its lights soul fire, a glyph tile worked into a third of its smooth floors."""
    s = n.split(":")[-1]
    if s.endswith("_leaves") or s in ("vine", "cave_vines", "cave_vines_plant", "azalea", "flowering_azalea", "moss_carpet", "hanging_roots"): return None
    if s in ("grass", "short_grass", "tall_grass", "fern", "large_fern") or s.endswith(("_flower", "tulip")) or s in ("poppy", "dandelion", "cornflower", "allium"):
        return ("minecraft:dead_bush", {}) if DP.h(x, y, z) < 0.2 else None
    if s in ("dirt", "grass_block", "rooted_dirt", "moss_block", "podzol"): return ("minecraft:sand", {}) if s != "rooted_dirt" else ("minecraft:coarse_dirt", {})
    if s.endswith("_log") or s.endswith("_wood"): return ("minecraft:cut_sandstone", {})
    if s == "torch": return ("minecraft:soul_torch", {})
    if s == "wall_torch": return ("minecraft:soul_wall_torch", p)
    if s == "lantern": return ("minecraft:soul_lantern", p)
    if s == "smooth_sandstone" and DP.h(x, y, z) < 0.15: return (C + "polished_sandstone", {})
    return (n, p)


PORTS = {
    "sunken_courts": EPIC + "large_sand_rooms/large_sand_room1.nbt",
    "buried_halls": EPIC + "large_sand_rooms/large_sand_room25.nbt",
    "sand_ziggurat": EPIC + "large_sand_rooms/large_sand_room20.nbt",
    "desert_well": EPIC + "large_sand_rooms/large_sand_room5.nbt",
    "pillared_gallery": EPIC + "medium_sand_rooms/medium_sand_room1.nbt",
    "narrow_stair": EPIC + "large_sand_rooms/large_sand_room14.nbt",
}


def trim_box(path):
    import room_check as rc
    size, g, _, _, _ = rc.load(os.path.join(DP.REFS, path))
    ys = [p[1] for p in g]
    return (0, 0, 0, size[0] - 1, min(size[1] - 1, max(ys) + 1), size[2] - 1)


def ported(name):
    path = PORTS[name]
    p = DP.Port(path, abs(hash(name)) % 10000, TOMB, remap=tomb_remap, box=trim_box(path))
    R = p.room
    p.seal(MASS)
    for d in DP.second_door(p, p.doorways_from_jigsaws()): DP.door_through(R, *d)
    DP.finish(R, name)
    return R


ROOMS = {"street_of_tombs": street_of_tombs, "kings_crypt": kings_crypt, "mortuary_temple": mortuary_temple, "treasure_vault": treasure_vault,
         "deep_shaft": deep_shaft, "catacombs": catacombs, "priests_quarters": priests_quarters, "serdab": serdab, "boss_arena_b": sun_court}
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
