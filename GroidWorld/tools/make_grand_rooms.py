"""Grand rooms for the delve sets: a boss arena (61 wide, 30 high) and a grand hall for the elite fights (45 wide), after Archaion's arena.

    python tools/make_grand_rooms.py [theme ...]        # copper frozen stone_labyrinth magnetic tomb toxic (default: all)

Each theme's palette comes from its own room maker, so the arena is built of that set's blocks. The layout is shared (a sunken floor with a causeway cross and
inlaid rings, a stepped dais in the middle where the boss stands, a colonnade, a gallery all round three up behind a railing, four flights up to it) and each set
adds its own pieces (see THEMES). Run from GroidWorld/. Writes <set>/delve/grand_arena.nbt (+ _b, _c variants) and grand_hall.nbt (+ variants).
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


def cir(R, cx, cz, r0, r1, y, block, over=None):
    """Every cell between radius r0 and r1 of (cx, cz) set to {block} at y (only where {over} is true when given)."""
    for x in range(R.sx):
        for z in range(R.sz):
            d = math.hypot(x - cx, z - cz)
            if r0 <= d <= r1 and (over is None or over(R, x, y, z)): R.mix(x, y, z, block) if not isinstance(block, str) else R.set(x, y, z, block)


def main(choice):
    """The commonest block of a weighted mix (or the block itself)."""
    return choice if isinstance(choice, str) else max(choice, key=lambda c: c[1])[0]


def hall(P, seed, variant, size, tall, opts, arena=True):
    """The shared layout. {size}: 61 for the arena, 45 for the hall. {opts}: the set's own touches."""
    S = size
    M = S // 2
    P = copy.copy(P)                                                                    # one block for the mass and one for the floor: no random mixing
    P.wall = main(P.wall)
    P.floor = main(P.floor)
    R = Room(S, tall, S, seed, variant, P)
    R.shell()
    R.carve(2, 2, 2, S - 3, tall - 3, S - 3)
    R.floor(2, 2, S - 3, S - 3, 1)
    for x in range(2, S - 2):                                                           # a causeway cross, three wide, in the set's trim, and rings inlaid
        for z in (M - 1, M, M + 1):
            R.mix(x, 1, z, P.trim); R.mix(z, 1, x, P.trim)
    cir(R, M, M, 19.5, 20.5, 1, P.trim)
    cir(R, M, M, 12.5, 13.5, 1, P.trim)
    # the dais: a stepped round platform, two high, a flight on each side flush with its top
    for x in range(S):
        for z in range(S):
            if math.hypot(x - M, z - M) <= 8.5:
                for y in (2, 3): R.mix(x, y, z, P.wall if y == 2 else P.floor)
    cir(R, M, M, 7.5, 8.5, 3, P.trim)
    for face, (dx, dz) in FACE.items():
        rx, rz = (-dz, dx)
        sx, sz = M - dx * 10 - rx * 2, M - dz * 10 - rz * 2
        R.flight(sx, sz, face, 1, 3, width=5)
    # the colonnade: tall pillars round the floor, capped, a lamp in each
    ring = 17 if arena else 13
    near = 12 if arena else 9
    spots = [(M - ring, M), (M + ring, M), (M, M - ring), (M, M + ring), (M - near, M - near), (M + near, M - near), (M - near, M + near), (M + near, M + near)]
    for (px, pz) in spots:
        R.pillar(px, pz, 2, tall - 4, w=2, cap=P.trim, lamp=True)
        R.set(px, tall - 3, pz, P.trim); R.set(px + 1, tall - 3, pz, P.trim); R.set(px, tall - 3, pz + 1, P.trim); R.set(px + 1, tall - 3, pz + 1, P.trim)
    # the gallery all round, three up behind a railing, open under (cover and a second line of fire); a flight from the floor at each side's far end
    gy = 8
    w = 6
    for (x0, z0, x1, z1) in ((2, 2, S - 3, 2 + w - 1), (2, S - 3 - w + 1, S - 3, S - 3), (2, 2, 2 + w - 1, S - 3), (S - 3 - w + 1, 2, S - 3, S - 3)):
        R.balcony(x0, z0, x1, z1, gy, deck=P.deck, rail=False, posts=0)
    inner = 2 + w
    R.railing(inner - 1, inner - 1, S - 3 - w + 1, S - 3 - w + 1, gy + 1)
    for (x, z, f) in ((inner + 6, M - 8, "west"), (S - 3 - w - 6, M + 8, "east"), (M + 8, inner + 6, "north"), (M - 8, S - 3 - w - 6, "south")):
        R.flight(x, z, f, 1, gy, width=3)
    for c in range(2, S - 2, 8):                                                        # posts under the gallery, so it is held
        for (a, b) in ((c, inner - 1), (c, S - 3 - w + 1), (inner - 1, c), (S - 3 - w + 1, c)):
            if R.is_air(a, gy - 1, b) and R.is_air(a, gy - 2, b): R.column(a, b, 2, gy - 1)
    # the way in: south, at the middle
    R.door("south", M, 1, main=True)
    if opts.get("second_door"): R.door("north", M, 1)
    # the walls above the gallery: panels of the set's accent between piers every eight blocks, a band under and over them, a lamp in each pier
    band, panel = opts.get("band", P.trim), opts.get("panel", P.floor)
    top = tall - 4
    for a in range(1, S - 1):
        for y in range(gy + 2, top):
            for (x, z) in ((1, a), (S - 2, a), (a, 1), (a, S - 2)):
                R.mix(x, y, z, panel)
        for y in (gy + 1, top):
            for (x, z) in ((1, a), (S - 2, a), (a, 1), (a, S - 2)):
                R.set(x, y, z, band) if isinstance(band, str) else R.mix(x, y, z, band)
    for c in range(5, S - 6, 8):
        for (x0, z0) in ((c, 2), (c, S - 4), (2, c), (S - 4, c)):
            R.pillar(x0, z0, gy + 1, top, w=2, cap=P.trim)
        R.set(c, gy + 5, 3, P.lamp); R.set(c, gy + 5, S - 3, P.lamp); R.set(3, gy + 5, c, P.lamp); R.set(S - 3, gy + 5, c, P.lamp)
    for a in range(2, S - 2):                                                           # ribs across the ceiling, on the pillars' lines
        for k in range(M % 8, S, 8):
            if 2 <= k < S - 2 and R.is_air(k, tall - 3, a): R.set(k, tall - 3, a, band if isinstance(band, str) else P.trim)
            if 2 <= k < S - 2 and R.is_air(a, tall - 3, k): R.set(a, tall - 3, k, band if isinstance(band, str) else P.trim)
    for sx_, sz_ in ((M - 5, M - 5), (M + 5, M - 5), (M - 5, M + 5), (M + 5, M + 5)):          # four beacons on the dais, round the boss
        R.pillar(sx_, sz_, 4, 6, w=1, cap=P.trim)
        R.set(sx_, 7, sz_, P.lamp)
    for fn in opts.get("extras", ()): fn(R, S, M, gy)
    R.wall_lamps(gy + 4, step=7)
    return R


# ---- each set's own touches ---------------------------------------------------------------------
def moat(liquid_over):
    """A trench of the set's liquid round the dais under a flush grate, so the glow shows through: the floor is walked on as ever."""
    def f(R, S, M, gy):
        P = R.P
        for x in range(S):
            for z in range(S):
                d = math.hypot(x - M, z - M)
                if 15.5 <= d <= 17.5 and not (abs(x - M) <= 2 or abs(z - M) <= 2) and R.get(x, 1, z) != P.pillar:
                    R.set(x, 0, z, P.liquid)
                    R.mix(x, 1, z, P.grate)
    return f


THEMES = {
    "copper": dict(P=MC.CU, tall=30, extras=[moat(True)], boss="heart_engine", band="waxed_exposed_cut_copper",
                   panel="waxed_weathered_cut_copper"),
    "frozen": dict(P=MF.FRZ, tall=30, extras=[], boss="frozen_chapel", band="packed_ice",
                   panel="cataclysm:frosted_stone_bricks"),
    "stone_labyrinth": dict(P=MS.SL, tall=30, extras=[], boss="duality_throne", band="mossy_stone_bricks",
                            panel="mossy_stone_bricks"),
    "magnetic": dict(P=MM.MAG, tall=30, extras=[moat(True)], boss="magnet_foundry", band="alexscaves:scrap_metal_plate",
                     panel="alexscaves:galena_bricks"),
    "tomb": dict(P=MT.TOMB, tall=30, extras=[], boss="royal_burial", band="chiseled_sandstone",
                 panel="cataclysm:polished_sandstone"),
    "toxic": dict(P=MX.TOX, tall=30, extras=[moat(True)], boss="meltdown", band="alexscaves:rusty_scrap_metal_plate",
                  panel="alexscaves:radrock_chiseled"),
}


def build(theme):
    T = THEMES[theme]
    folder = theme + "/delve"
    arena = lambda v: hall(T["P"], 9100 + sum(map(ord, theme)), v, 61, T["tall"], dict(extras=T["extras"], band=T["band"], panel=T["panel"]))
    K.build(folder, "grand_arena", arena, variants=1, max_open=0.95, min_reach=0.8, show=("flat",))
    grand = lambda v: hall(T["P"], 9300 + sum(map(ord, theme)), v, 45, 24, dict(extras=[], band=T["band"], panel=T["panel"]), arena=False)
    K.build(folder, "grand_hall", grand, variants=1, max_open=0.95, min_reach=0.8, show=("flat",))


if __name__ == "__main__":
    names = sys.argv[1:] or list(THEMES)
    for n in names:
        build(n)
