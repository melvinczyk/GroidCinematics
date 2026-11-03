"""Decoration for delve rooms: the small things that make a room lived in (sacks, urns, jars, candles, webs, banners, skull piles, shelves).

Every block from a mod outside the delve's own dependencies (Supplementaries, Amendments) is OPTIONAL: a structure template that names a block the
game does not know loads it as air (NbtUtils.readBlockState falls back to air and logs), so a pack without the mod loses the prop and nothing else.
So decor never carries anything a room needs: nothing walked on, nothing that holds a door shut, no spawn spot. Props are one block, set only on
air over a solid block, and chosen by hand at each room's coordinates (no scatter), a few per room: the player's route and the fight come first.
"""

SUP = "supplementaries:"
AM = "amendments:"
DIRS = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}


def _free(R, x, y, z):
    return R.inside(x, y, z) and R.is_air(x, y, z) and not R.is_air(x, y - 1, z)


def prop(R, x, y, z, name, **p):
    """One prop on the floor at (x, y, z) when that cell is free air over something solid. Returns whether it was set."""
    if not _free(R, x, y, z): return False
    R.set(x, y, z, name, **p)
    return True


def sack(R, x, y, z): return prop(R, x, y, z, SUP + "sack")
def urn(R, x, y, z): return prop(R, x, y, z, SUP + "urn")
def jar(R, x, y, z): return prop(R, x, y, z, SUP + "jar")
def goblet(R, x, y, z): return prop(R, x, y, z, SUP + "goblet", facing="north")
def hourglass(R, x, y, z): return prop(R, x, y, z, SUP + "hourglass")
def cage(R, x, y, z): return prop(R, x, y, z, SUP + "cage")
def skulls(R, x, y, z): return prop(R, x, y, z, AM + "skull_pile")
def doormat(R, x, y, z, facing="north"): return prop(R, x, y, z, SUP + "doormat", facing=facing)


def candles(R, x, y, z, n=3, lit=True):
    """A cluster of {n} candles (vanilla)."""
    return prop(R, x, y, z, "candle", candles=n, lit=str(lit).lower())


def holder(R, x, y, z, lit=True):
    """A Supplementaries candle holder on the floor or a ledge."""
    return prop(R, x, y, z, SUP + "candle_holder", lit=str(lit).lower(), facing="up")


def _wall(R, x, y, z, facing):
    dx, dz = DIRS[facing]
    return R.is_air(x, y, z) and not R.is_air(x - dx, y, z - dz)


def sconce(R, x, y, z, facing, soul=False):
    """A wall sconce at (x, y, z) against the block behind it ({facing} points away from the wall). Nothing without the mod."""
    if not _wall(R, x, y, z, facing): return False
    R.set(x, y, z, SUP + ("sconce_wall_soul" if soul else "sconce_wall"), facing=facing, lit="true")
    return True


def web(R, x, y, z):
    """Cobweb in a corner or hung under a lintel (vanilla; it slows, so keep it off routes)."""
    if R.inside(x, y, z) and R.is_air(x, y, z): R.set(x, y, z, "cobweb")


def shelf(R, x, y, z, facing, pattern=0):
    """A chiseled bookshelf against a wall, books half filled (vanilla)."""
    if not _wall(R, x, y, z, facing): return False
    R.set(x, y, z, "chiseled_bookshelf", facing=facing, **{f"slot_{i}_occupied": ("true" if (i + pattern) % 3 else "false") for i in range(6)})
    return True


def banner(R, x, y, z, facing, color="red"):
    """A wall banner against the block behind it."""
    if not _wall(R, x, y, z, facing): return False
    R.set(x, y, z, f"{color}_wall_banner", facing=facing)
    return True


def wall_lantern(R, x, y, z, facing):
    """Amendments' wall lantern (optional)."""
    if not _wall(R, x, y, z, facing): return False
    R.set(x, y, z, AM + "wall_lantern", facing=facing)
    return True


def bones(R, x, y, z):
    """A skull or a bone block on the floor (vanilla)."""
    if (x * 3 + z) % 2: return prop(R, x, y, z, "skeleton_skull", rotation=(x * 5 + z) % 16)
    return prop(R, x, y, z, "bone_block")


def crates(R, x, y, z, h=2):
    """A stack of barrels, a sack on top, {h} high."""
    for k in range(h):
        if not R.is_air(x, y + k, z) or (k == 0 and R.is_air(x, y - 1, z)): return False
    for k in range(h):
        if k == h - 1 and h > 1: R.set(x, y + k, z, SUP + "sack")
        else: R.set(x, y + k, z, "barrel", facing="up")
    return True
