"""Walkable floors in the hub: floors(x0,z0,x1,z1) -> list of (x,y,z) where a solid block has 3 air above."""
import sys, pickle, os
sys.path.insert(0, __import__("os").path.join(__import__("os").path.dirname(__file__), ".."))
import fastnbt
P = sys.argv[1] if len(sys.argv) > 1 else __import__("os").path.expanduser("~/minecraft-structures/memory_hub_raw.nbt")
size, pal, blocks, ents = fastnbt.structure(P)
W, H, L = size
SOFT = ("air", "water", "carpet", "torch", "candle", "banner", "button", "pressure_plate", "fan", "dead_bush", "kelp", "coral", "lantern", "campfire", "ladder")
g = {}
for x, y, z, s, n in blocks:
    name = pal[s][0].split(":")[1]
    g[(x, y, z)] = name
def solid(x, y, z):
    n = g.get((x, y, z))
    return n is not None and not any(k in n for k in SOFT)
def free(x, y, z):
    n = g.get((x, y, z))
    return n is None or n in ("air",) or any(k in n for k in ("carpet", "torch", "candle", "button", "pressure_plate", "dead_bush"))
def floors(x0, z0, x1, z1, ymin=0, ymax=95):
    out = []
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            for y in range(ymin, ymax):
                if solid(x, y, z) and free(x, y + 1, z) and free(x, y + 2, z) and free(x, y + 3, z): out.append((x, y, z))
    return out
if __name__ == "__main__":
    import collections
    for name, box in [("hall", (44, 52, 86, 90)), ("thrones", (55, 36, 73, 52)), ("gate", (44, 90, 84, 115)), ("oldtower", (5, 4, 46, 46)), ("fartower", (80, 9, 113, 52)), ("path", (0, 100, 116, 154))]:
        f = floors(*box)
        ys = collections.Counter(y for _, y, _ in f)
        print(name, "levels(y:count):", sorted(((y, c) for y, c in ys.items() if c >= 12)))
