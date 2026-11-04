"""Parts for the delve's large rooms (docs/delve/EXPANSION.md): halls 40 to 60 across, caverns with several storeys, landmarks and second
boss arenas. Every part is placed by the room maker at chosen coordinates (a loop runs a wall, a deck or a flight; nothing is laid at random), and
every climb is a flight whose top step is flush with what it reaches, a ladder, or scaffolding, so the rooms pass delve_kit.check.

Floors of caverns are painted from hand-laid shapes (paint), checked for steps of more than a block (step_check), carved (carve) and their
rises softened into a slab or a stair (soften), as make_toxic_rooms_2 draws the Toxic Caves.
"""
import math

from delve_kit import FACES, OPP

DIRS = ((1, 0, "east"), (-1, 0, "west"), (0, 1, "south"), (0, -1, "north"))


# ---- painted floors -----------------------------------------------------------------------------------------
def paint(W, D, layers, border=1):
    """A floor map {(x, z): height or None} from layers laid in order: ("ell", cx, cz, rx, rz, h), ("rect", x0, z0, x1, z1, h),
    ("disc", cx, cz, r, h), ("ring", cx, cz, r0, r1, h), ("line", x0, z0, x1, z1, half_width, h). None is rock. A later layer covers an earlier."""
    cells = {(x, z): None for x in range(W) for z in range(D)}
    for L in layers:
        k = L[0]
        for x in range(border, W - border):
            for z in range(border, D - border):
                if k == "ell": inside = ((x - L[1]) / L[3]) ** 2 + ((z - L[2]) / L[4]) ** 2 <= 1
                elif k == "rect": inside = min(L[1], L[3]) <= x <= max(L[1], L[3]) and min(L[2], L[4]) <= z <= max(L[2], L[4])
                elif k == "disc": inside = math.hypot(x - L[1], z - L[2]) <= L[3]
                elif k == "ring": inside = L[3] <= math.hypot(x - L[1], z - L[2]) <= L[4]
                elif k == "line": inside = _seg(x, z, L[1], L[2], L[3], L[4]) <= L[5]
                else: raise ValueError(k)
                if inside: cells[(x, z)] = L[-1]
    return cells


def _seg(x, z, x0, z0, x1, z1):
    vx, vz = x1 - x0, z1 - z0
    L2 = vx * vx + vz * vz
    t = 0 if L2 == 0 else max(0, min(1, ((x - x0) * vx + (z - z0) * vz) / L2))
    return math.hypot(x - (x0 + t * vx), z - (z0 + t * vz))


def step_check(cells):
    """Raises if two neighbouring floors are more than a block apart (a cliff that is not meant: use a flight there)."""
    bad = []
    for (x, z), h in cells.items():
        if h is None: continue
        for dx, dz in ((1, 0), (0, 1)):
            n = cells.get((x + dx, z + dz))
            if n is not None and abs(h - n) > 1: bad.append(((x, z), h, n))
    if bad: raise SystemExit(f"floors more than a block apart: {bad[:10]}")


def carve(R, cells, head, floor=None):
    """Air over each floor cell for its head room ({head}(x, z, h) or an int), the floor block set to {floor} (a block or a mix) when given."""
    for (x, z), h in cells.items():
        if h is None: continue
        hh = head(x, z, h) if callable(head) else head
        if floor is not None: R.mix(x, h, z, floor) if isinstance(floor, list) else R.set(x, h, z, floor)
        for y in range(h + 1, min(R.sy - 1, h + 1 + hh)): R.air(x, y, z)


def soften(R, cells, stairs, slab):
    """A bottom slab where a floor rises a block once, a stair facing up the run where it keeps rising (a slab under a slab is still a block)."""
    def higher(x, z, h):
        return [(x + dx, z + dz, f) for dx, dz, f in DIRS if cells.get((x + dx, z + dz)) == h + 1]
    rising = {(x, z) for (x, z), h in cells.items() if h is not None and higher(x, z, h)}
    for (x, z) in sorted(rising):
        h = cells[(x, z)]
        if not R.is_air(x, h + 1, z): continue
        run = [f for (nx, nz, f) in higher(x, z, h) if (nx, nz) in rising]
        if run: R.set(x, h + 1, z, stairs, facing=run[0], half="bottom")
        else: R.set(x, h + 1, z, slab, type="bottom")


def ceiling_of(R, x, z, y_from):
    for y in range(y_from, R.sy):
        if not R.is_air(x, y, z): return y
    return None


# ---- volumes --------------------------------------------------------------------------------------------------
def dome(R, cx, cz, rx, rz, y0, h, y_base=None):
    """Carves a half-ellipsoid of air: footprint rx by rz round (cx, cz), {h} high from y0 (a cavern's or a domed hall's volume)."""
    for x in range(R.sx):
        for z in range(R.sz):
            d = ((x - cx) / rx) ** 2 + ((z - cz) / rz) ** 2
            if d > 1: continue
            top = y0 + int(round(h * math.sqrt(max(0.0, 1 - d))))
            for y in range(y_base if y_base is not None else y0, top + 1): R.air(x, y, z)


def vault(R, x0, z0, x1, z1, y_spring, rise, axis="x"):
    """A barrel vault of air over the box: walls straight up to y_spring, then an arch {rise} high across the short way ({axis}: the run)."""
    span = (z1 - z0) if axis == "x" else (x1 - x0)
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            t = ((z - z0) if axis == "x" else (x - x0)) / max(1, span) * 2 - 1
            top = y_spring + int(round(rise * math.sqrt(max(0.0, 1 - t * t))))
            for y in range(1, top + 1): R.air(x, y, z)


def column_disc(R, cx, cz, r, y0, y1, block):
    """A round column (or a drum, a pier, a stalagmite cluster's core) of {block} radius r from y0 to y1."""
    for x in range(int(cx - r) - 1, int(cx + r) + 2):
        for z in range(int(cz - r) - 1, int(cz + r) + 2):
            if math.hypot(x - cx, z - cz) <= r:
                for y in range(y0, y1 + 1): R.mix(x, y, z, block) if isinstance(block, list) else R.set(x, y, z, block)


# ---- walks ------------------------------------------------------------------------------------------------------
def deck_line(R, x0, z0, x1, z1, y, width, deck, rail=None, legs=0, leg=None, keep=()):
    """A straight deck (a bridge, a catwalk, a gallery run) from (x0, z0) to (x1, z1) at y, {width} wide to the right of its run (east or south),
    railed along both long edges where they drop, legs under it every {legs} down to the floor. {keep}: rail cells left open [(x, z)]."""
    horiz = z0 == z1
    a0, a1 = (min(x0, x1), max(x0, x1)) if horiz else (min(z0, z1), max(z0, z1))
    cells = []
    for a in range(a0, a1 + 1):
        for w in range(width):
            x, z = (a, z0 + w) if horiz else (x0 + w, a)
            cells.append((x, z))
            R.mix(x, y, z, deck) if isinstance(deck, list) else R.set(x, y, z, deck)
            for yy in (y + 1, y + 2):
                if not R.is_air(x, yy, z) and not R.get(x, yy, z).endswith(("ladder", "scaffolding")): R.air(x, yy, z)
    if rail:
        for (x, z) in cells:
            for dx, dz, _ in DIRS:
                nx, nz = x + dx, z + dz
                if (nx, nz) in cells or (nx, nz) in keep: continue
                if (x, z) in keep: continue
                if R.inside(nx, y, nz) and R.is_air(nx, y, nz) and R.is_air(nx, y - 1, nz) and R.is_air(x, y + 1, z):
                    if (horiz and dz != 0) or (not horiz and dx != 0): R.set(x, y + 1, z, rail)
    if legs and leg:
        for a in range(a0, a1 + 1, legs):
            for w in (0, width - 1):
                x, z = (a, z0 + w) if horiz else (x0 + w, a)
                post_down(R, x, y - 1, z, leg)
    return cells


def post_down(R, x, y, z, block, stop=None):
    """A post from y down to whatever is under it."""
    for yy in range(y, 0, -1):
        if not R.is_air(x, yy, z) and not R.get(x, yy, z).endswith(("water", "lava", "acid")): break
        if stop is not None and yy < stop: break
        R.set(x, yy, z, block[0], **block[1]) if isinstance(block, tuple) else R.set(x, yy, z, block)


def scaffold(R, x, z, y0, y1, block="scaffolding", props=None):
    """A climbable column of scaffolding from floor y0 (its first block at y0+1) up to and level with floor y1 (a player climbs out onto y1)."""
    props = props or {}
    for y in range(y0 + 1, y1 + 1): R.set(x, y, z, block, **props)
    for y in (y1 + 1, y1 + 2):
        if R.inside(x, y, z): R.air(x, y, z)


def ladder(R, x, z, y0, y1, facing, back=None):
    """A ladder from floor y0 to floor y1 against the block behind it (set to {back} where that is air)."""
    dx, dz = FACES[OPP[facing]]
    for y in range(y0 + 1, y1 + 1):
        if back and R.is_air(x + dx, y, z + dz): R.set(x + dx, y, z + dz, back)
        R.set(x, y, z, "ladder", facing=facing)
    for y in (y1 + 1, y1 + 2): R.air(x, y, z)


def ring_gallery(R, cx, cz, r0, r1, y, deck, rail, posts=None, post=None, skip=()):
    """A round gallery at y between radii r0 and r1, a rail on its inner edge, posts under it every {posts} degrees. {skip}: (x, z) of rail kept open."""
    for x in range(R.sx):
        for z in range(R.sz):
            d = math.hypot(x - cx, z - cz)
            if r0 <= d <= r1:
                R.mix(x, y, z, deck) if isinstance(deck, list) else R.set(x, y, z, deck)
                for yy in (y + 1, y + 2): R.air(x, yy, z)
    for x in range(R.sx):
        for z in range(R.sz):
            d = math.hypot(x - cx, z - cz)
            if r0 <= d < r0 + 1 and (x, z) not in skip and not any(abs(x - a) <= 1 and abs(z - b) <= 1 for a, b in skip): R.set(x, y + 1, z, rail)
    if posts and post:
        for k in range(0, 360, posts):
            a = math.radians(k)
            px, pz = round(cx + (r0 + 0.5) * math.cos(a)), round(cz + (r0 + 0.5) * math.sin(a))
            post_down(R, px, y - 1, pz, post)


def open_rail(R, x, y, z, rail_names=("_wall", "fence", "bars", "rebar")):
    """Opens a rail where a stair or ladder arrives."""
    if any(R.get(x, y, z).endswith(k) for k in rail_names): R.air(x, y, z)


def clear_head(R, x, z, y, n=3):
    for yy in range(y + 1, y + 1 + n): R.air(x, yy, z)
