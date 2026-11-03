"""Boss arenas for the delve sets, one drawn for each (not a shared layout), each as big as Archaion's (61 across) or bigger.

    python tools/make_boss_arenas.py [theme ...]          # copper (more to come: frozen stone_labyrinth magnetic tomb toxic)

Writes <set>/delve/boss_arena.nbt, the set's boss room (themes.json `boss_room` piece). One block for the mass and one for the floor, no random mixes; every
flight ends flush with what it reaches (tools/stair_check.py must find nothing). Run from GroidWorld/.
"""
import copy, math, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K
from delve_kit import Room

import make_copper_rooms as MC
import make_frozen_rooms as MF
import make_magnetic_rooms as MM
import make_stone_labyrinth_rooms as MS
import make_tomb_rooms as MT
import make_toxic_rooms as MX

FACE = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}


def dist(x, z, cx, cz):
    return math.hypot(x - cx, z - cz)


def cyl(R, cx, cz, r, y0, y1):
    """Carves a cylinder of air."""
    for x in range(R.sx):
        for z in range(R.sz):
            if dist(x, z, cx, cz) <= r:
                for y in range(y0, y1 + 1): R.air(x, y, z)


def disc(R, cx, cz, r0, r1, y, block):
    """Every cell between radius r0 and r1 set to {block} at y."""
    for x in range(R.sx):
        for z in range(R.sz):
            if r0 <= dist(x, z, cx, cz) <= r1: R.set(x, y, z, block) if isinstance(block, str) else R.mix(x, y, z, block)


def single(P):
    """A copy of the palette with one block for the mass and one for the floor."""
    P = copy.copy(P)
    P.wall = P.wall if isinstance(P.wall, str) else max(P.wall, key=lambda c: c[1])[0]
    P.floor = P.floor if isinstance(P.floor, str) else max(P.floor, key=lambda c: c[1])[0]
    return P


def toward(x, z, cx, cz):
    """The facing from (x, z) toward the centre."""
    dx, dz = cx - x, cz - z
    return ("east" if dx > 0 else "west") if abs(dx) >= abs(dz) else ("south" if dz > 0 else "north")


def tunnel(R, M, r, face="south"):
    """The way in: a corridor from the round hall's edge to the room's south wall, and the delve doorway (floor block y=1)."""
    for z in range(M + r - 3, R.sz):
        for x in range(M - 2, M + 3):
            for y in range(2, 6): R.air(x, y, z)
    R.door("south", M, 1, main=True)


# ---- copper: the Heart Engine ------------------------------------------------------------------------------------------------------
def copper(v=0):
    """The Heart Engine: a round foundry hall, 81 across and 38 high. In the middle a crucible: an island of stepped copper in a moat of lava under an iron grate
    floor, reached by a broad flight on each side. A ring of flooring round it, two inlaid rings, eight copper-banded pillars. A gallery 13 up runs all round
    the wall behind iron bars, the wall behind it a bank of blast furnaces under pipe stacks; four long flights climb to it. Ceiling ribs, a crane chain over
    the crucible. The boss stands on the island; the fight roams the floor, the moat bridge and the gallery."""
    S, H, M, RR = 81, 38, 40, 37
    P = single(MC.CU)
    R = Room(S, H, S, 4400, v, P)
    R.shell()
    cyl(R, M, M, RR, 2, H - 3)
    disc(R, M, M, 0, RR, 1, P.floor)
    disc(R, M, M, 23.5, 24.5, 1, P.trim)                                              # two rings inlaid in the floor
    disc(R, M, M, 29.5, 30.5, 1, P.trim)
    # the crucible: an island of copper, a moat of lava under grate
    for x in range(S):
        for z in range(S):
            d = dist(x, z, M, M)
            if 8.5 < d <= 15.5:
                R.set(x, 0, z, "lava"); R.set(x, 1, z, MC.GRATE)
            elif d <= 8.5:
                R.set(x, 2, z, MC.cu("block", 1)); R.set(x, 3, z, MC.cu("cut", 0) if 6.5 < d else P.floor)
    for face, (dx, dz) in FACE.items():                                                 # a flight of five wide on each side, flush with the island
        rx, rz = (-dz, dx)
        R.flight(M - dx * 10 - rx * 2, M - dz * 10 - rz * 2, face, 1, 3, width=5)
    for (x, z) in ((M - 5, M - 5), (M + 5, M - 5), (M - 5, M + 5), (M + 5, M + 5)):      # four lightning-rod spikes on the island
        R.set(x, 4, z, "lightning_rod", facing="up")
    # eight pillars, banded with copper, a lamp in each
    for k in range(8):
        a = math.radians(45 * k)
        px, pz = round(M + 22 * math.cos(a)), round(M + 22 * math.sin(a))
        R.pillar(px, pz, 2, H - 4, w=2, cap=P.trim, lamp=True)
        for y in (9, 17, 25): R.fill(px, y, pz, px + 1, y, pz + 1, MC.cu("cut", 1))
    # the gallery 13 up, all round: grate deck, posts under it, iron bars on its inner edge, four long flights up from the floor
    gy = 14
    lanes = [(M + 18, M - 9, "east"), (M - 18, M + 9, "west"), (M + 9, M - 18, "north"), (M - 9, M + 18, "south")]
    gaps = set()
    for (x, z, f) in lanes:
        dx, dz = FACE[f]
        rx, rz = (-dz, dx)
        for k in range(12, 16):
            for w in range(3): gaps.add((x + dx * k + rx * w, z + dz * k + rz * w))
    for x in range(S):
        for z in range(S):
            d = dist(x, z, M, M)
            if 31 <= d <= 36.4: R.set(x, gy, z, MC.GRATE)
    for x in range(S):
        for z in range(S):
            d = dist(x, z, M, M)
            if 30 <= d < 31 and (x, z) not in gaps and R.is_air(x, gy + 1, z): R.set(x, gy + 1, z, P.rail)
            if 31 <= d <= 36.4 and (x + z) % 5 == 0 and (d < 32 or d > 35.4):
                for y in range(gy - 1, 1, -1):
                    if not R.is_air(x, y, z): break
                    R.set(x, y, z, P.pillar[0], **P.pillar[1])
    for (x, z, f) in lanes: R.flight(x, z, f, 1, gy, width=3)
    for (x, z, f) in lanes:                                                             # the lane's rail opened where it lands
        dx, dz = FACE[f]
        rx, rz = (-dz, dx)
        for k in range(12, 16):
            for w in range(3):
                for yy in (gy + 1, gy + 2): R.air(x + dx * k + rx * w, yy, z + dz * k + rz * w)
    # a bank of blast furnaces in the wall behind the gallery, each under a pipe stack to the ceiling
    for k in range(24):
        a = math.radians(7.5 + 15 * k)
        fx, fz = round(M + 37.4 * math.cos(a)), round(M + 37.4 * math.sin(a))
        if abs(fx - M) <= 5 and fz > M: continue                                           # not over the door
        R.set(fx, gy + 1, fz, "blast_furnace", facing=toward(fx, fz, M, M), lit="true")
        for y in range(gy + 2, gy + 14): R.set(fx, y, fz, "lightning_rod", facing="up") if y % 5 else R.set(fx, y, fz, MC.cu("cut", 0))
    # bands on the wall, ceiling ribs, the crane chain over the crucible
    for y in (8, 20, 30):
        disc(R, M, M, RR + 0.5, RR + 1.4, y, MC.cu("cut", 1))
    for k in range(M % 10, S, 10):
        for a in range(2, S - 2):
            if dist(k, a, M, M) <= RR and R.is_air(k, H - 3, a): R.set(k, H - 3, a, P.trim)
            if dist(a, k, M, M) <= RR and R.is_air(a, H - 3, k): R.set(a, H - 3, k, P.trim)
    R.hang(M, H - 4, M, 14, end=False)
    R.set(M, H - 18, M, MC.cu("block", 1))
    tunnel(R, M, RR)
    R.wall_lamps(10, step=8)
    return R


# ---- shared pieces ---------------------------------------------------------------------------------------------------------------
def dais(R, M, r_out, top, P, steps_from=1, width=5):
    """A round dais of radius {r_out} whose top is block y={top}, a flight of {width} wide on each side flush with it; the mass under it."""
    for x in range(R.sx):
        for z in range(R.sz):
            if dist(x, z, M, M) <= r_out:
                for y in range(steps_from + 1, top): R.mix(x, y, z, P.wall)
                R.mix(x, top, z, P.floor)
    n = top - steps_from
    for face, (dx, dz) in FACE.items():
        rx, rz = (-dz, dx)
        R.flight(M - dx * (int(r_out) + n) - rx * (width // 2), M - dz * (int(r_out) + n) - rz * (width // 2), face, steps_from, top, width=width)


def round_gallery(R, M, gy, r0, r1, deck, P, rail=None, off=9, skip=()):
    """A deck from radius r0 to r1 at gy all round, posts under it, a rail on its inner edge, four straight flights up to it from the floor (floor block y=1)."""
    rail = rail or P.rail
    n = gy - 1
    d0 = r0 - n
    lanes = [l for l in ((M + d0, M - off, "east"), (M - d0, M + off, "west"), (M + off, M - d0, "north"), (M - off, M + d0, "south")) if l[2] not in skip]
    gaps = set()
    for (x, z, f) in lanes:
        dx, dz = FACE[f]
        rx, rz = (-dz, dx)
        for k in range(n - 2, n + 3):
            for w in range(3): gaps.add((x + dx * k + rx * w, z + dz * k + rz * w))
    for x in range(R.sx):
        for z in range(R.sz):
            d = dist(x, z, M, M)
            if r0 <= d <= r1: R.mix(x, gy, z, deck)
    for x in range(R.sx):
        for z in range(R.sz):
            d = dist(x, z, M, M)
            if r0 - 1 <= d < r0 and (x, z) not in gaps and R.is_air(x, gy + 1, z) and R.is_air(x, gy, z): R.set(x, gy + 1, z, rail)
            if r0 <= d <= r1 and (x + z) % 5 == 0 and (d < r0 + 1 or d > r1 - 1):
                for y in range(gy - 1, 1, -1):
                    if not R.is_air(x, y, z): break
                    R.set(x, y, z, P.pillar[0], **P.pillar[1])
    for (x, z, f) in lanes: R.flight(x, z, f, 1, gy, width=3)
    for (x, z, f) in lanes:
        dx, dz = FACE[f]
        rx, rz = (-dz, dx)
        for k in range(n - 2, n + 3):
            for w in range(3):
                for yy in (gy + 1, gy + 2): R.air(x + dx * k + rx * w, yy, z + dz * k + rz * w)
    return lanes


def ribs(R, M, r, y, block, step=10):
    for k in range(M % step, R.sx, step):
        for a in range(2, R.sx - 2):
            if dist(k, a, M, M) <= r and R.is_air(k, y, a): R.set(k, y, a, block)
            if dist(a, k, M, M) <= r and R.is_air(a, y, k): R.set(a, y, k, block)


# ---- frozen: the Frozen Chapel -----------------------------------------------------------------------------------------------------
def frozen(v=0):
    """The Frozen Chapel: a cross-shaped nave, 81 from end to end and 25 across each arm, under a vault 34 high. The crossing is a round dais two up, a flight on each
    side, the boss on it. A carpet of polished stone runs down every arm, rows of tall pillars flank it, and a gallery 8 up lines each side of each arm, each reached
    by its own flight. Doorway at the south end of the nave."""
    S, H, M = 81, 34, 40
    P = single(MF.FRZ)
    R = Room(S, H, S, 4401, v, P)
    R.shell()
    for x in range(M - 12, M + 13):
        for z in range(3, S - 3):
            for y in range(2, H - 2): R.air(x, y, z)
    for z in range(M - 12, M + 13):
        for x in range(3, S - 3):
            for y in range(2, H - 2): R.air(x, y, z)
    for x in range(S):
        for z in range(S):
            if R.is_air(x, 2, z): R.set(x, 1, z, P.floor)
    for x in range(M - 2, M + 3):
        for z in range(3, S - 3): R.set(x, 1, z, P.trim)
    for z in range(M - 2, M + 3):
        for x in range(3, S - 3): R.set(x, 1, z, P.trim)
    dais(R, M, 8.5, 3, P)
    for off in range(22, M - 6, 9):
        for sgn in (-1, 1):
            for (a, b) in ((M + sgn * 8, M - off), (M + sgn * 8, M + off), (M - off, M + sgn * 8), (M + off, M + sgn * 8)):
                if R.is_air(a, 2, b) and R.is_air(a + 1, 2, b + 1): R.pillar(a, b, 2, H - 4, w=2, cap=P.trim, lamp=True)
    gy = 9
    for (x0, z0, x1, z1) in ((M - 12, 3, M - 9, M - 20), (M + 9, 3, M + 12, M - 20), (M - 12, M + 20, M - 9, S - 4), (M + 9, M + 20, M + 12, S - 4),
                              (3, M - 12, M - 23, M - 9), (3, M + 9, M - 23, M + 12), (M + 23, M - 12, S - 4, M - 9), (M + 23, M + 9, S - 4, M + 12)):
        R.balcony(x0, z0, x1, z1, gy, deck=P.deck, rail=True, posts=4)
    R.flight(M - 12, M - 12, "north", 1, gy, width=3); R.flight(M + 10, M - 12, "north", 1, gy, width=3)
    R.flight(M - 10, M + 12, "south", 1, gy, width=3); R.flight(M + 12, M + 12, "south", 1, gy, width=3)
    R.flight(M - 15, M - 10, "west", 1, gy, width=3); R.flight(M - 15, M + 12, "west", 1, gy, width=3)
    R.flight(M + 15, M - 12, "east", 1, gy, width=3); R.flight(M + 15, M + 10, "east", 1, gy, width=3)
    ribs(R, M, 200, H - 3, P.trim, step=8)
    for z in range(S - 4, S):
        for x in range(M - 2, M + 3):
            for y in range(2, 6): R.air(x, y, z)
    R.door("south", M, 1, main=True)
    R.wall_lamps(11, step=8)
    return R


# ---- stone labyrinth: the Throne of Duality ----------------------------------------------------------------------------------------
def stone(v=0):
    """The Throne of Duality: a round hall 73 across, split down the middle: light brick on the west, dark on the east, a causeway of chiseled brick between. In the
    middle a dais with two thrones facing each other; sixteen pillars, light and dark to match their side; a gallery 9 up all round."""
    S, H, M, RR = 73, 30, 36, 33
    P = single(MS.SL)
    R = Room(S, H, S, 4402, v, P)
    R.shell()
    cyl(R, M, M, RR, 2, H - 3)
    LIGHT, DARK = "stone_bricks", "deepslate_bricks"
    for x in range(S):
        for z in range(S):
            if dist(x, z, M, M) <= RR: R.set(x, 1, z, LIGHT if x < M else DARK)
    for x in range(M - 2, M + 3):
        for z in range(S):
            if dist(x, z, M, M) <= RR: R.set(x, 1, z, P.trim)
    disc(R, M, M, 21.5, 22.5, 1, P.trim)
    dais(R, M, 9.5, 3, P)
    for x in range(S):
        for z in range(S):
            if dist(x, z, M, M) <= 9.5 and x >= M: R.set(x, 3, z, DARK)
    R.stairs(M - 6, 4, M, "west", half="top", name="stone_brick_stairs")
    R.stairs(M + 6, 4, M, "east", half="top", name="deepslate_brick_stairs")
    for k in range(16):
        a = math.radians(22.5 * k)
        px, pz = round(M + 26 * math.cos(a)), round(M + 26 * math.sin(a))
        blk = ("stone_bricks", {}) if px < M else ("deepslate_bricks", {})
        for (ox, oz) in ((0, 0), (1, 0), (0, 1), (1, 1)): R.column(px + ox, pz + oz, 2, H - 4, blk)
        R.set(px, 5, pz, P.lamp)
    round_gallery(R, M, 9, 28, 32, P.deck, P)
    ribs(R, M, RR, H - 3, P.trim, step=12)
    tunnel(R, M, RR)
    R.wall_lamps(8, step=8)
    return R


# ---- magnetic: the Magnet Foundry --------------------------------------------------------------------------------------------------
def magnetic(v=0):
    """The Magnet Foundry: an eight-sided hall 77 across. Rings of galena and scrap plate, four wide each, run out from a central dais like a field's lines; four coil
    towers of galena banded with energy blocks rise to the vault at the diagonals; a gallery of scrap plate 12 up all round."""
    S, H, M = 77, 32, 38
    P = single(MM.MAG)
    R = Room(S, H, S, 4403, v, P)
    R.shell()
    inside = lambda x, z: max(abs(x - M), abs(z - M), (abs(x - M) + abs(z - M)) / 1.4142) <= 34
    for x in range(S):
        for z in range(S):
            if inside(x, z):
                for y in range(2, H - 2): R.air(x, y, z)
                R.set(x, 1, z, MM.GAL if int(dist(x, z, M, M) // 4) % 2 else "alexscaves:scrap_metal_plate")
    dais(R, M, 9.5, 3, P)
    for (cx, cz) in ((M - 17, M - 17), (M + 15, M - 17), (M - 17, M + 15), (M + 15, M + 15)):
        for x in range(cx, cx + 3):
            for z in range(cz, cz + 3):
                for y in range(2, H - 2):
                    if y % 6: R.set(x, y, z, "alexscaves:galena_pillar", axis="y", shape="3")
                    else: R.set(x, y, z, P.lamp)
    round_gallery(R, M, 12, 29, 33, P.deck, P)
    ribs(R, M, 34, H - 3, P.trim, step=12)
    for x in range(M - 2, M + 3):
        for z in range(M + 33, S):
            for y in range(2, 6): R.air(x, y, z)
    R.door("south", M, 1, main=True)
    R.wall_lamps(9, step=8)
    return R


# ---- tomb: the Royal Burial ----------------------------------------------------------------------------------------------------------
def tomb(v=0):
    """The Royal Burial: a square hall 75 across and 30 high, a three-tier ziggurat in the middle (a flight of five on each side of each tier), the boss on its top
    platform, a colonnade of cut sandstone all round, a gallery 8 up along the west and east walls."""
    S, H, M = 75, 30, 37
    P = single(MT.TOMB)
    R = Room(S, H, S, 4404, v, P)
    R.shell()
    R.carve(3, 2, 3, S - 4, H - 3, S - 4)
    R.floor(3, 3, S - 4, S - 4, 1)
    for (half, top) in ((19, 3), (14, 5), (9, 7)):
        for x in range(M - half, M + half + 1):
            for z in range(M - half, M + half + 1):
                for y in range(2, top): R.mix(x, y, z, P.wall)
                R.mix(x, top, z, P.floor)
        for face, (dx, dz) in FACE.items():
            rx, rz = (-dz, dx)
            R.flight(M - dx * (half + 2) - rx * 2, M - dz * (half + 2) - rz * 2, face, top - 2, top, width=5)
    for k in range(-4, 5):
        for (a, b) in ((M + k * 8, 8), (M + k * 8, S - 9), (8, M + k * 8), (S - 9, M + k * 8)):
            if 6 < a < S - 7 and 6 < b < S - 7 and R.is_air(a, 3, b): R.pillar(a, b, 2, H - 4, w=2, cap=P.trim, lamp=True)
    gy = 8
    for (x0, z0, x1, z1) in ((3, 14, 8, S - 15), (S - 9, 14, S - 4, S - 15)):
        R.balcony(x0, z0, x1, z1, gy, deck=P.deck, rail=True, posts=4)
    R.flight(8 + gy - 1, S - 17, "west", 1, gy, width=3)
    R.flight(S - 9 - gy + 1, 16, "east", 1, gy, width=3)
    ribs(R, M, 200, H - 3, P.trim, step=12)
    for z in range(S - 4, S):
        for x in range(M - 2, M + 3):
            for y in range(2, 6): R.air(x, y, z)
    R.door("south", M, 1, main=True)
    R.wall_lamps(10, step=8)
    return R


# ---- toxic: the Meltdown -----------------------------------------------------------------------------------------------------------
def toxic(v=0):
    """The Meltdown: a round reactor hall 77 across over a sump of acid. The floor is gone but for a web of rusted catwalks (about four wide) at the floor line: a ring
    at 14, a ring at 26, eight spokes, a round platform in the middle for the boss. Fall in and you swim, and climb out onto the deck's edge."""
    S, H, M, RR = 77, 34, 38, 34
    P = single(MX.TOX)
    R = Room(S, H, S, 4405, v, P)
    R.shell()
    cyl(R, M, M, RR, 1, H - 3)
    DECK = "alexscaves:rusty_scrap_metal_plate"
    for x in range(S):
        for z in range(S):
            if dist(x, z, M, M) <= RR:
                R.set(x, 0, z, P.wall); R.set(x, 1, z, MX.ACID)
    def web(x, z):
        d = dist(x, z, M, M)
        if d <= 8.5: return True
        if abs(d - 14) <= 2 or abs(d - 26) <= 2: return True
        a = math.degrees(math.atan2(z - M, x - M)) % 45
        return d <= 33 and min(a, 45 - a) * math.pi / 180 * d <= 2
    for x in range(S):
        for z in range(S):
            if dist(x, z, M, M) <= RR and web(x, z): R.set(x, 1, z, DECK)
    for k in range(8):
        a = math.radians(45 * k + 22.5)
        px, pz = round(M + 26 * math.cos(a)), round(M + 26 * math.sin(a))
        R.pillar(px, pz, 2, H - 4, w=2, cap=P.trim, lamp=False)
        R.set(px, 8, pz, P.lamp)
    round_gallery(R, M, 11, 29, 33, DECK, P, rail="iron_bars", off=1, skip=("south",))
    ribs(R, M, RR, H - 3, P.trim, step=12)
    tunnel(R, M, RR)
    R.wall_lamps(9, step=8)
    return R


ARENAS = {"copper": (copper, "copper/delve"), "frozen": (frozen, "frozen/delve"), "stone_labyrinth": (stone, "stone_labyrinth/delve"),
          "magnetic": (magnetic, "magnetic/delve"), "tomb": (tomb, "tomb/delve"), "toxic": (toxic, "toxic/delve")}


def build(theme):
    fn, folder = ARENAS[theme]
    K.build(folder, "boss_arena", fn, variants=1, max_open=1.0, min_reach=0.8, show=("flat",))


if __name__ == "__main__":
    for n in (sys.argv[1:] or list(ARENAS)): build(n)
