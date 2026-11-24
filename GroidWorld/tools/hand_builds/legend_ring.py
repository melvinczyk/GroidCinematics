"""The ring every Legendary Boss arena keeps (LegendArena.buildOwn, docs/delve/MEMORY_HALL.md): the trial leashes the legend inside 15-20 blocks of the
middle, seals the fighter inside 21, and its Domain reshapes the floor inside 20, so a legend's own arena is a flat open floor of radius 20 at
y = FL with nothing over it up to FL + 16, the legend's alcove (u 20.5-28.5 along its angle, 7 across) open onto it with the statue's plinth at radius
25 (MonumentLayout.pedestal), and the player's way in on the south spoke (90 degrees, +z). Everything else (the walls, the set pieces) stands
outside radius 20.5. The template is 63 x 32 x 63 with its floor at y 6 (LegendArena.OWN_FLOOR), the middle at x = z = 31."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import hand_room as H, delve_kit as DK

N, HT, C, FL = 63, 32, 31, 6
ANGLE = {"herobrine": -18.0, "null": 126.0, "notch": -90.0}


def blank(src):
    """An empty 63 x 32 x 63 editor (any .nbt opens it; its contents are dropped)."""
    E = H.Ed(src)
    E.R = DK.Room(N, HT, N, 1)
    E.R.b.clear(); E.R.nbt.clear()
    return E


def r(x, z): return math.hypot(x - C, z - C)
def ang(x, z): return math.degrees(math.atan2(z - C, x - C))
def da(x, z, A): return ((ang(x, z) - A + 180) % 360) - 180


def uv(x, z, A):
    """Along the legend's axis (u, out from the middle) and across it (v)."""
    a = math.radians(A)
    dx, dz = x - C, z - C
    return dx * math.cos(a) + dz * math.sin(a), -dx * math.sin(a) + dz * math.cos(a)


def at(A, d):
    """The cell at distance d along angle A."""
    a = math.radians(A)
    return round(C + math.cos(a) * d), round(C + math.sin(a) * d)


def pedestal(A):
    a = math.radians(A)
    return C + int(round(math.cos(a) * 25)), C + int(round(math.sin(a) * 25))


def in_alcove(x, z, A, wide=3.5):
    u, v = uv(x, z, A)
    return 20.5 <= u <= 28.5 and abs(v) <= wide


def noise(x, z, a=0.2, b=0.13, s=1.3):
    return (math.sin(x * a + z * b + s) + math.sin(x * b * 1.8 - z * a * 1.1 + 0.7 * s) + math.sin((x + z) * 0.09 + 2.4 * s)) / 3


def h(n):
    """A fixed pseudo-random 0..1 for an integer."""
    n = (n * 374761393 + 668265263) & 0xFFFFFFFF
    n = ((n ^ (n >> 13)) * 1274126177) & 0xFFFFFFFF
    return (n & 0xFFFFFF) / 0xFFFFFF


def card(dx, dz): return ("east" if dx > 0 else "west") if abs(dx) >= abs(dz) else ("south" if dz > 0 else "north")


def check(E, A):
    """The ring is open: nothing over the floor inside radius 20.5 up to FL + 16, the plinth is there. Prints what is wrong."""
    bad = [(x, y, z) for (x, y, z), (n, _) in E.R.b.items() if FL < y <= FL + 16 and r(x, z) < 20.5 and not n.endswith(("air", "structure_void"))]
    px, pz = pedestal(A)
    if (px, FL + 1, pz) not in E.R.b: print("no plinth at", px, FL + 1, pz)
    print("ring clear" if not bad else "over the ring: %d cells, e.g. %s" % (len(bad), bad[:6]))
