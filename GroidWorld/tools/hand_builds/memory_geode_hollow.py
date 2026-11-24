"""The Deepest Spawn's memory arena (memory/arena/deepest_basin), built by hand (docs/delve/ROOM_AUDIT.md method, docs/delve/MEMORY_HALL.md).
Story: the Broken Geode. A geode the size of a cathedral far under the deepslate, its skin smooth basalt, then calcite, then amethyst,
crystals growing in from every face. The Deepest Spawn grew in its middle (it never walks: movement speed 0 in its own code), in a nest
of calcite ringed by eight great crystal spires, the cover a player fights from. Miners broke in through the south: their track runs in
through the crack to a buffer, a cart left on it, their lantern post and a crate of tools beside it; one spire was cut down to a stump
and its pieces stacked. Closed above (the geode's own dome); invisible barrier outside the floor and a lid.
Run from GroidWorld/: python tools/hand_builds/memory_geode_hollow.py <blank 67x44x67 .nbt> <out.nbt>"""
import sys, os, math; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H, arena_kit as K
E = H.Ed(sys.argv[1]); s = E.s; g = E.g; R = E.R
R.b.clear(); R.nbt.clear()
N = 67; C = 33; RX = 28.5; RY = 30.0; LID = 42
AM = "amethyst_block"; BA = "budding_amethyst"; CA = "calcite"; SB = "smooth_basalt"; DS = "deepslate"
P = dict(wall=DS, pier="polished_deepslate", base="polished_deepslate", cap="chiseled_deepslate", light="pearlescent_froglight",
         trim="polished_deepslate_stairs", slab="polished_deepslate_slab")
def e(x, y, z): return ((x - C) / RX) ** 2 + ((z - C) / RX) ** 2 + ((y - 1) / RY) ** 2
def inner(x, z): return math.hypot(x - C, z - C) <= RX - 1.5
def is_air(x, y, z): return (x, y, z) not in R.b or g(x, y, z) == "air"

# --- the geode: air inside, then amethyst, calcite, two of smooth basalt -------------------------------------------------------
for x in range(N):
    for z in range(N):
        s(x, 0, z, DS) if math.hypot(x - C, z - C) <= RX + 4 else None
        for y in range(1, 36):
            v = e(x, y, z)
            if v <= 1 and y >= 2: s(x, y, z, "air")
            elif v <= 1.09: s(x, y, z, AM)
            elif v <= 1.19: s(x, y, z, CA)
            elif v <= 1.42: s(x, y, z, SB)
# the floor (y 1): smooth basalt, a calcite ring round the nest, amethyst in broad aprons where the walls come down
for x in range(N):
    for z in range(N):
        d = math.hypot(x - C, z - C)
        if d > RX + 1: continue
        s(x, 1, z, SB)
        if 6 <= d <= 7.2: s(x, 1, z, CA)
        if d <= 5.5: s(x, 1, z, CA if d > 3 else "smooth_basalt")
        if d >= RX - 3.5: s(x, 1, z, AM)
# budding blocks in the shell, sparse, and clusters growing out of the inner face into the air (each faces away from its block)
FACES = {(1, 0, 0): "east", (-1, 0, 0): "west", (0, 1, 0): "up", (0, -1, 0): "down", (0, 0, 1): "south", (0, 0, -1): "north"}
for (x, y, z), (n, pr) in list(R.b.items()):
    if not n.endswith("amethyst_block") or (x * 7 + y * 13 + z * 5) % 11: continue
    s(x, y, z, BA)
    for (dx, dy, dz), f in FACES.items():
        q = (x + dx, y + dy, z + dz)
        if q in R.b and g(*q) == "air" and (x + y + z + dx) % 3 != 1:
            size = ("amethyst_cluster", "large_amethyst_bud", "medium_amethyst_bud")[(x + z) % 3]
            s(*q, "%s[facing=%s,waterlogged=false]" % (size, f))

# --- the nest and the eight spires ------------------------------------------------------------------------------------------
SPIRES = [(0, 9, 7), (45, 10, 5), (90, 9, 8), (135, 11, 4), (180, 9, 9), (225, 10, 6), (270, 9, 0), (315, 11, 7)]   # (bearing, distance, height)
for (deg, dist, h) in SPIRES:
    a = math.radians(deg)
    px, pz = round(C + dist * math.cos(a)), round(C + dist * math.sin(a))
    if h == 0:                                                                    # the one the miners cut down: a stump, its pieces stacked
        for (dx, dz) in ((0, 0), (1, 0), (0, 1), (1, 1)): s(px + dx, 2, pz + dz, AM)
        for (x, z, n) in ((px - 3, pz + 2, 2), (px - 3, pz + 3, 1), (px - 2, pz + 3, 1)):
            for y in range(2, 2 + n): s(x, y, z, AM)
        continue
    for (dx, dz) in ((0, 0), (1, 0), (0, 1), (1, 1)):
        hh = h - ((dx + dz) % 2) * 2 - (dx * dz)                                    # the four faces of the spire stand to different heights
        for y in range(2, 2 + hh): s(px + dx, y, pz + dz, AM)
        s(px + dx, 2 + hh, pz + dz, "amethyst_cluster[facing=up,waterlogged=false]")
for (deg) in (22, 112, 202, 292):                                                  # froglights set in the calcite ring between the spires
    a = math.radians(deg)
    s(round(C + 6.6 * math.cos(a)), 1, round(C + 6.6 * math.sin(a)), "pearlescent_froglight")

# --- the miners' way in (south): the crack, their track, cart, lantern post, tool crate --------------------------------------------
GZ = round(C + RX) - 1
K.gate(s, P, C, 2, GZ, "north", w=5, h=7)
for z in range(GZ - 12, N):
    for x in range(C - 2, C + 3):
        if z >= GZ - 1: s(x, 1, z, "polished_deepslate")
for z in range(GZ - 12, GZ + 1): s(C + 1, 2, z, "rail[shape=north_south,waterlogged=false]")
s(C + 1, 2, GZ - 13, "barrel[facing=north,open=false]")                             # the buffer at the track's end
s(C + 1, 2, GZ - 6, "chest[facing=west,type=single,waterlogged=false]")             # the cart they left (a chest on the rails)
s(C - 2, 2, GZ - 4, "spruce_fence[east=false,north=false,south=false,west=false,waterlogged=false]")
s(C - 2, 3, GZ - 4, "spruce_fence[east=false,north=false,south=false,west=false,waterlogged=false]")
s(C - 2, 4, GZ - 4, "lantern[hanging=false,waterlogged=false]")
s(C - 3, 2, GZ - 6, "barrel[facing=up,open=true]"); s(C - 3, 2, GZ - 7, "barrel[facing=up,open=false]"); s(C - 3, 3, GZ - 7, "barrel[facing=up,open=false]")
s(C - 4, 2, GZ - 6, "anvil[facing=north]")

# crystals whose block was cut away (the crack, the gate) go with it
BACK = {"east": (-1, 0, 0), "west": (1, 0, 0), "up": (0, -1, 0), "down": (0, 1, 0), "south": (0, 0, -1), "north": (0, 0, 1)}
for (x, y, z), (n, pr) in list(R.b.items()):
    if n.endswith(("amethyst_cluster", "amethyst_bud")):
        b = BACK[pr["facing"]]
        if is_air(x + b[0], y + b[1], z + b[2]): s(x, y, z, "air")

# --- isolation -----------------------------------------------------------------------------------------------------------
K.portcullis(s, C, 2, GZ, "north", w=5, h=7)
K.joins(E)
K.contain(E, inner, LID)

E.save(sys.argv[2])
print("saved", sys.argv[2])
