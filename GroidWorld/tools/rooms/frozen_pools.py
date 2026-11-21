"""Frozen water pools for the Frozen Prison rooms (the new fluid groidcinematics:frozen_water: freezes and slows whoever stands in it).
Each pool is placed by hand (centre, radii, layer) in the room it belongs to; a pool is sealed: every neighbour of a pool cell on its own layer that is not water is
made packed ice (so the fluid never runs), and the cell under it is made solid. Spawn markers are kept two cells clear."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
from hand_kit import *
os.environ["GROID_REGEN_HAND"] = "1"
FW = "groidcinematics:frozen_water"; ICE = "minecraft:packed_ice"

def pools(path, spec, fluid=FW + "[level=0]", base=ICE, rim=ICE):
    E = Ed(path); B = E.R.b
    marks = [p for p, v in B.items() if v[0].endswith("_concrete")]
    cells = set()
    for (cx, cz, rx, rz, y) in spec:
        for x in range(int(cx - rx) - 1, int(cx + rx) + 2):
            for z in range(int(cz - rz) - 1, int(cz + rz) + 2):
                if ((x - cx) / rx) ** 2 + ((z - cz) / rz) ** 2 > 1: continue
                if any(abs(x - m[0]) <= 2 and abs(z - m[2]) <= 2 for m in marks): continue
                if E.g(x, y + 1, z) != "air" and (x, y + 1, z) in B: continue        # a prop stands there
                if (x, y - 1, z) not in B: continue
                cells.add((x, y, z))
    for (x, y, z) in cells:
        E.s(x, y, z, fluid); E.s(x, y - 1, z, base)
    for (x, y, z) in list(cells):
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            n = (x + dx, y, z + dz)
            if n not in cells and (n not in B or B[n][0].endswith("air")): E.s(*n, rim)
    E.save(path); return len(cells)

D = BASE + "/frozen/delve/"
if __name__ == "__main__":
    CX, CZ = 40, 38
    print("cistern", pools(D + "flow_court_c.nbt", [(17, 32, 3, 3, 1), (36, 20, 4, 3, 1), (8, 8, 3, 3, 1)]))
    for r in ("boss_arena", "boss_arena_b"):
        print(r, pools(D + r + ".nbt", [(CX + 12, CZ + 10, 6, 5, 1), (CX - 14, CZ - 9, 4.5, 4, 1), (CX - 8, CZ + 20, 4, 3, 1)]))
    print("chapel font", pools(D + "flow_boss.nbt", [(22.5, 52.5, 1.2, 1.2, 2)]))

# The Toxic pools (acid sumps in the floors of more rooms), run once on 2026-11-19 after the cave dressing:
TOXIC_POOLS = {"flow_entrance": [(6, 10, 2, 1.5, 1), (22, 22, 1.8, 1.5, 1)], "flow_court_b": [(27, 24, 2.5, 2, 1), (5, 25, 2, 2, 1)],
    "flow_court": [(28, 34, 3, 2, 1), (6, 16, 2, 2, 1)], "flow_guardian": [(8, 20, 2, 3, 1), (36, 26, 2, 2.5, 1), (22, 36, 3, 1.5, 1)],
    "flow_boss": [(14, 55, 4, 3, 1), (56, 14, 4, 3, 1), (58, 40, 3, 4, 1)], "boss_arena": [(14, 30, 4, 3, 1), (62, 26, 4, 3, 1), (20, 58, 3, 3, 1)],
    "boss_arena_b": [(14, 30, 4, 3, 1), (62, 26, 4, 3, 1), (20, 58, 3, 3, 1)]}
