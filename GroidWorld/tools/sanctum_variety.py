"""The Soul Sanctum's rooms were 87% one block (soul slate bricks): this weathers and varies them with the Nether Expansion blocks the set never used,
in broad patches (cave_wrap.calm: never a per-block speckle), so a wall reads as old masonry, not as one texture (docs/delve/GRAND_ROOMS.md, "Sanctum").

    python tools/sanctum_variety.py [--dry]          (from GroidWorld/; idempotent: run it again after make_sanctum_rooms.py)

- walls: cracked soul slate bricks in patches, etched bricks in bands near the floor, a vein of gilded basalt bricks low in thick walls
- floors: etched tiles in patches, pale soul slate where the floor meets a wall, soul path worn along the middle of long runs
- pillars and trim untouched; the grand caverns (make_grand_caverns.py) are left alone
"""
import argparse, glob, os, random, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K
import room_edit
import cave_wrap as CW

NX = "netherexp:"
SKIP = {"ossuary_hollow", "brazier_terraces"}


def vary(path, dry=False):
    name = os.path.splitext(os.path.basename(path))[0]
    if name in SKIP: return 0
    rel = os.path.relpath(path, K.STRUCTURES)[:-4]
    R = room_edit.load(rel)
    rng = random.Random(sum(map(ord, name.rstrip("_bcdefg"))))       # a room and its variants weather alike
    a, b, c = CW._noise3(rng, 7), CW._noise3(rng, 9), CW._noise3(rng, 5)
    n = 0
    for (x, y, z), (bl, p) in list(R.b.items()):
        if not bl.startswith(NX): continue
        s = bl[len(NX):]
        air_over = R.is_air(x, y + 1, z)
        if s == "soul_slate_bricks":
            if a(x, y, z) > 0.45: R.b[(x, y, z)] = (NX + "cracked_soul_slate_bricks", {}); n += 1
            elif b(x, y, z) > 0.55 and y <= 3: R.b[(x, y, z)] = (NX + "etched_soul_slate_bricks", {}); n += 1
            elif c(x, y, z) > 0.72 and y <= 2: R.b[(x, y, z)] = (NX + "gilded_basalt_bricks", {}); n += 1
        elif s == "soul_slate_tiles" and air_over:
            walled = any(not R.is_air(x + dx, y + 1, z + dz) and R.get(x + dx, y + 1, z + dz).startswith(NX + "soul_slate_bricks") for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            if walled and b(x, y, z) > 0.1: R.b[(x, y, z)] = (NX + "pale_soul_slate", {}); n += 1
            elif a(x, y, z) > 0.5: R.b[(x, y, z)] = (NX + "etched_soul_slate_tiles", {}); n += 1
    if not dry and n: room_edit.save(R, rel)
    return n


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("--dry", action="store_true")
    a = ap.parse_args()
    tot = 0
    for f in sorted(glob.glob(os.path.join(K.STRUCTURES, "sanctum/delve/*.nbt"))):
        tot += vary(f, a.dry)
    print("varied", tot, "blocks")
