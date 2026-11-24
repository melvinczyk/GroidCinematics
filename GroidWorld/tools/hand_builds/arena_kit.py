"""Pieces for the memory bosses' hand-built arenas (tools/hand_builds/memory_*.py). What makes a boss arena (after Archaion's final room):
a bounded fighting floor with one strong inlaid figure, walls in a rhythm of tall piers (plinth, shaft, a light set in it, capital,
cornice) with treated bays between, a monumental gate on the player's side and a raised focal piece (throne, idol, altar) opposite.
Each arena still draws its own plan and story; these only place the repeated parts so every pier of one arena matches.
A palette is a dict: wall, pier, base, cap, light, trim (a stair block name without the state), slab."""
import math


def stair(P, facing, half="bottom"):
    return "%s[facing=%s,half=%s,shape=straight,waterlogged=false]" % (P["trim"], facing, half)


def slab(P, t="bottom"):
    return "%s[type=%s,waterlogged=false]" % (P["slab"], t)


OUT = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}
SIDE = {"north": ("west", "east"), "south": ("east", "west"), "west": ("south", "north"), "east": ("north", "south")}


def pier(s, P, x, y, z, face, h, light=True):
    """A pier 3 wide and 2 deep standing against a wall, its front toward `face` (the room). y = the floor it stands on."""
    fx, fz = OUT[face]
    lx, lz = (abs(fz), abs(fx))                     # along the wall
    cells = [(x + lx * i, z + lz * i) for i in (-1, 0, 1)]
    for k, (cx, cz) in enumerate(cells):
        for d in (0, 1):
            px, pz = cx - fx * d, cz - fz * d
            s(px, y, pz, P["base"]); s(px, y + 1, pz, P["base"])
            for yy in range(y + 2, y + h): s(px, yy, pz, P["pier"] if k == 1 or d == 1 else P["wall"])
            s(px, y + h, pz, P["cap"])
    # plinth step and the shaft's face
    for (cx, cz) in cells:
        s(cx + fx, y, cz + fz, stair(P, _opp(face)))
    if light:
        s(x, y + h // 2, z, P["light"]); s(x, y + h // 2 + 1, z, P["light"])
    # cornice: upside-down stairs under the cap on the front, a slab on top
    for (cx, cz) in cells:
        s(cx + fx, y + h, cz + fz, stair(P, _opp(face), "top"))
        s(cx, y + h + 1, cz, slab(P))
    s(x, y + h + 1, z, P["cap"]); s(x, y + h + 2, z, slab(P))


def _opp(f): return {"north": "south", "south": "north", "east": "west", "west": "east"}[f]


def gate(s, P, x, y, z, face, w=7, h=9):
    """The way in: an opening `w` wide and `h` high in a wall, with heavy jambs, a stepped arch, a lintel band and a raised portcullis.
    (x, z) = the middle of the opening at the wall's inner face; `face` points into the room. Clears the opening through 3 cells."""
    fx, fz = OUT[face]
    lx, lz = (abs(fz), abs(fx))
    half = w // 2
    for d in range(-3, 1):                                     # the passage through the wall (d < 0: outward)
        for i in range(-half, half + 1):
            for yy in range(y, y + h): s(x + lx * i + fx * d, yy, z + lz * i + fz * d, "air")
            s(x + lx * i + fx * d, y - 1, z + lz * i + fz * d, P["base"])
    for d in range(-2, 2):                                     # jambs, 2 thick each side, standing proud by one
        for side in (-1, 1):
            for j in (half + 1, half + 2):
                for yy in range(y, y + h + 3):
                    s(x + lx * side * j + fx * d, yy, z + lz * side * j + fz * d, P["pier"] if j == half + 1 else P["wall"])
            s(x + lx * side * (half + 1) + fx * 1, y + h // 2, z + lz * side * (half + 1) + fz * 1, P["light"])
    for d in range(-2, 2):                                     # the arch: corners stepped in, then the lintel band
        for side in (-1, 1):
            s(x + lx * side * half + fx * d, y + h - 1, z + lz * side * half + fz * d, stair(P, _side(face, side), "top"))
            s(x + lx * side * (half - 1) + fx * d, y + h - 1, z + lz * side * (half - 1) + fz * d, slab(P, "top"))
        for i in range(-half - 2, half + 3):
            for yy in (y + h, y + h + 1): s(x + lx * i + fx * d, yy, z + lz * i + fz * d, P["base"] if yy == y + h else P["cap"])
    for i in range(-half, half + 1):                           # the raised portcullis: its teeth show under the lintel
        s(x + lx * i - fx * 1, y + h - 1, z + lz * i - fz * 1, "iron_bars[north=%s,south=%s,east=%s,west=%s,waterlogged=false]" % (
            ("true", "true", "false", "false") if lx == 0 else ("false", "false", "true", "true")))
    s(x, y + h + 2, z + 0, P["light"])


def _side(face, side):
    """The facing of an arch corner stair on that side of the opening: its back against the jamb (outward along the wall)."""
    fx, fz = OUT[face]
    if fz: return "west" if side < 0 else "east"          # opening runs along x
    return "north" if side < 0 else "south"


def dais(s, P, x0, z0, x1, z1, y, steps=2, top=None):
    """A raised stage: `steps` broad steps up to a top floor at y + steps. Stairs on every edge, the top in `top` (default base)."""
    for k in range(steps + 1):
        for x in range(x0 + k, x1 - k + 1):
            for z in range(z0 + k, z1 - k + 1):
                inner = x0 + k < x < x1 - k and z0 + k < z < z1 - k
                yy = y + k
                if k == steps: s(x, yy, z, top or P["base"]); continue
                if inner: s(x, yy, z, P["base"]); continue
                f = "south" if z == z0 + k else "north" if z == z1 - k else "east" if x == x0 + k else "west"
                if (x in (x0 + k, x1 - k)) and (z in (z0 + k, z1 - k)): s(x, yy, z, P["base"]); continue
                s(x, yy, z, stair(P, f))                   # back toward the stage: you walk up into it


def ring(s, cx, cz, r0, r1, y, st, only=None, g=None):
    for x in range(int(cx - r1 - 1), int(cx + r1 + 2)):
        for z in range(int(cz - r1 - 1), int(cz + r1 + 2)):
            d = math.hypot(x - cx, z - cz)
            if r0 <= d <= r1 and (only is None or g(x, y, z) in only): s(x, y, z, st)


def contain(E, inner, top):
    """Isolation (owner: neither the boss nor the player may ever leave the arena): every empty cell of every column outside the fighting
    footprint `inner(x, z)` becomes invisible barrier from the ground to `top` (the gate's passage, the wall tops, gaps in a broken wall,
    the space round a backdrop), and a barrier lid closes the footprint at `top`. Columns with nothing in them at all are left to the
    Hall's own box seal. Call it last."""
    R = E.R
    cols = {}
    for (x, y, z) in R.b: cols.setdefault((x, z), []).append(y)
    for x in range(R.sx):
        for z in range(R.sz):
            if inner(x, z):
                if (x, top, z) not in R.b or E.g(x, top, z) == "air": E.s(x, top, z, "barrier")
                continue
            if (x, z) not in cols: continue
            for y in range(1, top + 1):
                if (x, y, z) not in R.b or E.g(x, y, z) in ("air", "cave_air"): E.s(x, y, z, "barrier")


def portcullis(s, x, y, z, face, w=7, h=9):
    """The gate let down: iron bars across the whole opening one cell out from its inner face (the gate() call's d = -1)."""
    fx, fz = OUT[face]
    lx, lz = (abs(fz), abs(fx))
    st = "iron_bars[north=%s,south=%s,east=%s,west=%s,waterlogged=false]" % (("false", "false", "true", "true") if lx else ("true", "true", "false", "false"))
    for i in range(-(w // 2), w // 2 + 1):
        for yy in range(y, y + h): s(x + lx * i - fx, yy, z + lz * i - fz, st)


JOINS = ("iron_bars", "_fence", "_pane", "glass_pane")
def joins(E):
    """Every bars/fence/pane cell's north/south/east/west from what is really next to it: another of its kind, or a full solid block.
    Placement has no block updates (flag 2), so a state written by hand is what the player sees."""
    R = E.R
    NOT_FULL = ("air", "water", "barrier", "chain", "lantern", "soul_lantern", "candle", "torch", "slab", "stairs", "trapdoor", "carpet",
                "skull", "door", "button", "sign", "banner", "vine", "ladder", "rail", "campfire", "fire", "leaves", "scaffolding", "kelp", "seagrass", "coral")
    def connects(n, other):
        o = other.split(":")[-1]
        if any(k in o for k in JOINS): return ("fence" in n) == ("fence" in o) or "bars" in n and "pane" in o or "pane" in n and "bars" in o
        return not any(k in o for k in NOT_FULL)
    for (x, y, z), (n, pr) in list(R.b.items()):
        sn = n.split(":")[-1]
        if not any(k in sn for k in JOINS): continue
        for d, (dx, dz) in (("north", (0, -1)), ("south", (0, 1)), ("east", (1, 0)), ("west", (-1, 0))):
            q = (x + dx, y, z + dz)
            pr[d] = "true" if q in R.b and connects(sn, R.b[q][0]) else "false"
