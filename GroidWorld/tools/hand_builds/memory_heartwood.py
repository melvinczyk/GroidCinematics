"""The Trap Crown's memory arena (memory/arena/hollow_stump), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Heartwood. The inside of a mangrove too old to be alive: a round hollow whose bark walls lean inward into a dome, shut at the
top but for a round eye the sky looks down through, rimmed in leaves and green froglights. The floor is the stump's own rings (stripped
logs, end-on) with mud and moss at the foot of the wall and three pools where the rot let the swamp in. Eight root buttresses climb out
of the floor into ribs up the wall, each a ledge to run up; froglights are set in the bark between them. In the north the Crown's bed:
a knot of roots with one green bud. The way in is a split in the trunk in the south, let down. Invisible barrier outside the shell and a
lid (arena_kit.contain).
Run from GroidWorld/: python tools/hand_builds/memory_heartwood.py <blank 61x40x61 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H, arena_kit as K
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
N = 61; C = 30; LID = 38; FL = 2
BARK = "mangrove_wood"; RING = "stripped_dark_oak_log[axis=y]"; ROOT = "mangrove_roots[waterlogged=false]"; MUDR = "muddy_mangrove_roots[axis=y]"
P = dict(wall=BARK, pier="stripped_dark_oak_log", base="dark_oak_planks", cap="stripped_dark_oak_wood", light="verdant_froglight", trim="dark_oak_stairs", slab="dark_oak_slab")
def r(x, z): return math.hypot(x - C, z - C)
def ang(x, z): return math.degrees(math.atan2(z - C, x - C)) % 360
def noise(x, z, a=0.21, b=0.14): return (math.sin(x * a + z * b + 1.1) + math.sin(x * b * 1.8 - z * a * 1.3 + 0.2) + math.sin((x + z) * 0.1 + 2.0)) / 3
def inner(x, z): return r(x, z) <= 22.0
def card(dx, dz): return ("east" if dx > 0 else "west") if abs(dx) >= abs(dz) else ("south" if dz > 0 else "north")
def stair(name, f, half="bottom"): return "%s[facing=%s,half=%s,shape=straight,waterlogged=false]" % (name, f, half)
def Rin(y):
    """The hollow's radius at a height: straight to 14, leaning in to 24, then closing to the eye (radius 8)."""
    if y <= 14: return 21.5
    if y <= 24: return 21.5 - (y - 14) * 0.35
    return max(8.0, 18.0 - ((y - 24) ** 1.4) * 0.5)
TOP = 37                                                                      # the shell's last course
def da(x, z, A): return ((ang(x, z) - A + 180) % 360) - 180

# --- the ground and the shell ---------------------------------------------------------------------------------------------------------
for x in range(N):
    for z in range(N):
        s(x, 0, z, "mud"); s(x, 1, z, "mud")
        if r(x, z) > 25.5: s(x, 2, z, "mud")
        d = r(x, z)
        if d <= Rin(FL) and False: pass
for x in range(N):
    for z in range(N):
        d = r(x, z)
        for y in range(2, TOP + 1):
            ri = Rin(y)
            if ri < d <= ri + 4.0: s(x, y, z, BARK)
# inlay: the floor is the stump's rings
for x in range(N):
    for z in range(N):
        d = r(x, z)
        if d > 21.5: continue
        st = RING
        n = noise(x, z, 0.16, 0.12)
        if d > 17.5 and n > 0.12: st = "moss_block"                           # moss in broad patches at the wall's foot
        elif n > 0.55: st = "mud"
        s(x, FL, z, st)
for (cx, cz, rad) in ((19, 29, 3.4), (42, 31, 3.8), (31, 41, 3.0)):          # three pools where the rot let the swamp in
    for x in range(N):
        for z in range(N):
            d = math.hypot(x - cx, z - cz)
            if d <= rad: s(x, FL, z, "water"); s(x, 1, z, "mud")
            elif d <= rad + 1.2 and r(x, z) <= 21.5: s(x, FL, z, "mud")
    for (dx, dz) in ((0, 0), (2, 1), (-1, -2)):
        if math.hypot(dx, dz) < rad - 0.8: s(cx + dx, FL + 1, cz + dz, "lily_pad")

# --- root buttresses climbing into ribs, froglights in the bark -------------------------------------------------------------------------
H_ = {}
for k in range(8):
    A = 22.5 + 45 * k
    for x in range(N):
        for z in range(N):
            d = r(x, z)
            ri = Rin(FL + 1)
            if d < ri - 5.5 or d > ri + 0.5: continue
            t = (d - (ri - 5.5)) / 6.0                                       # 0 at the tip, 1 at the wall
            w = 1.2 + 1.8 * t
            if abs(d * math.radians(da(x, z, A))) <= w:
                H_[(x, z)] = max(H_.get((x, z), 0), 1 + int(3.4 * t))
for (x, z), h in H_.items():
    for y in range(FL + 1, FL + h + 1): s(x, y, z, BARK)
    f = card(x - C, z - C); dx, dz = {"east": (1, 0), "west": (-1, 0), "south": (0, 1), "north": (0, -1)}[f]
    if H_.get((x - dx, z - dz), 0) < h:
        s(x, FL + h, z, stair("dark_oak_stairs", f))
for k in range(8):                                                            # the rib: the buttress goes on up the wall
    A = 22.5 + 45 * k; top = 12 + (k * 5) % 4 * 3
    for y in range(FL + 4, top + 1):
        ri = Rin(y)
        w = 1.4 if y < top - 3 else 0.8
        for x in range(N):
            for z in range(N):
                d = r(x, z)
                if ri - 1.3 <= d <= ri and abs(d * math.radians(da(x, z, A))) <= w: s(x, y, z, BARK)
    ri = Rin(top)
    for x in range(N):
        for z in range(N):
            d = r(x, z)
            if ri - 1.3 <= d <= ri and abs(d * math.radians(da(x, z, A))) <= 0.8: s(x, top + 1, z, ROOT)
def surface(A, y, wcells=1.0):
    ri = Rin(y); out = []
    for x in range(N):
        for z in range(N):
            d = r(x, z)
            if ri < d <= ri + 1.0 and abs(d * math.radians(da(x, z, A))) <= wcells: out.append((x, z))
    return out
for k in range(8):                                                            # froglights between the ribs, three heights
    A = 45 * k
    if abs(A - 90) < 20: continue
    for y in (10, 17, 23):
        for (x, z) in surface(A, y): s(x, y, z, "verdant_froglight"); s(x, y + 1, z, "verdant_froglight")

# --- the Crown's bed in the north, the eye at the top ----------------------------------------------------------------------------------
for dx in range(-7, 8):
    for dz in range(0, 6):
        x, z = C + dx, 9 + dz
        if r(x, z) > 21.4: continue
        h = int(4.2 * (1 - math.hypot(dx / 7.5, (dz - 0.5) / 5.5)) + 0.5 * noise(x, z, 0.9, 0.7))
        for y in range(FL + 1, FL + 1 + h): s(x, y, z, ROOT if (x + z + y) % 3 else MUDR)
yy = FL + 1
while g(C, yy, 10) != "air": yy += 1
s(C, yy, 10, "verdant_froglight")                                          # the bud, on the knot's crown
for x in range(N):                                                            # the eye: froglights round its rim, a leafy collar
    for z in range(N):
        d = r(x, z)
        if 7.9 < d <= 9.0: s(x, TOP, z, "verdant_froglight" if (x + z) % 4 == 0 else "mangrove_leaves[distance=1,persistent=true,waterlogged=false]")
        if 9.0 < d <= 10.5 and g(x, TOP, z) != "air": s(x, TOP + 1, z, "mangrove_leaves[distance=1,persistent=true,waterlogged=false]") if (x * 3 + z) % 3 else None

# --- the split in the trunk (south): a gate, let down -------------------------------------------------------------------------------
K.gate(s, P, C, FL + 1, 52, "north", w=7, h=9)
for z in range(52, 58):
    for x in range(C - 3, C + 4):
        s(x, FL, z, "stripped_dark_oak_log[axis=z]"); s(x, FL - 1, z, "mud")
        if z >= 56:
            for y in range(FL + 1, FL + 10): s(x, y, z, "air")
K.portcullis(s, C, FL + 1, 52, "north", w=7, h=9)

K.joins(E)
K.contain(E, inner, LID)
E.save(sys.argv[2])
print("saved", sys.argv[2])
