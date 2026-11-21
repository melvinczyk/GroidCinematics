"""The blacksmith's shop (docs/delve/ROGUELIKE.md): one small dead-end room per set, in the set's own stone, that a floor hangs off a side path so the
player has to find it. A vestibule with a bench and barrels; a counter across the room with a gap at the east end; behind it the smith's workshop
(forge, anvil, smithing table, grindstone, a quench cauldron, hung lanterns). A data marker `smith` stands where he does (Delve.smith).

    python3 tools/make_smithies.py [set ...]        (from GroidWorld/)
Then: python3 tools/room_meta.py && ./gradlew test      (the themes.json entries are added here, once)
"""
import json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import delve_kit as K
from delve_kit import Room, build

W, H, D = 15, 9, 13
THEMES = os.path.join(K.HERE, "..", "src", "main", "resources", "data", "groidcinematics", "memory", "delve", "themes.json")


def palettes():
    import make_keep_rooms as keep, make_asterion_rooms as ast, make_copper_rooms as cu, make_frozen_rooms as frz, make_magnetic_rooms as mag
    import make_sanctum_rooms as san, make_stone_labyrinth_rooms as sl, make_tomb_rooms as tomb, make_toxic_rooms as tox, make_mebahel_rooms as meb
    return {"archaion": keep.KEEP, "asterion": ast.AST, "copper": cu.CU, "frozen": frz.FRZ, "magnetic": mag.MAG, "sanctum": san.SAN,
            "stone_labyrinth": sl.SL, "tomb": tomb.TOMB, "toxic": tox.TOX, "dwemer": meb.DWEMER, "draugr": meb.DRAUGR}


def smithy(P, seed):
    def fn(v):
        R = Room(W, H, D, seed, v, P)
        R.shell()
        R.carve(1, 1, 1, W - 2, H - 2, D - 2)
        R.floor(1, 1, W - 2, D - 2, 0)
        # the counter: a half wall across the room at z=7, open at the east end (x 11..13) where the smith lets a customer through
        for x in range(1, 11):
            R.set(x, 1, 7, P.rail)
            R.set(x, 2, 7, P.slab, type="bottom")
        for z in (6, 8):                                                           # posts at its ends
            R.set(10, 1, z, P.rail)
        # the workshop on the north side
        R.set(2, 1, 1, "blast_furnace", facing="south", lit="true")
        R.set(2, 2, 1, "blast_furnace", facing="south", lit="true")
        R.set(4, 1, 2, "anvil", facing="east")
        R.set(6, 1, 1, "smithing_table")
        R.set(8, 1, 1, "grindstone", face="floor", facing="north")
        R.set(10, 1, 1, "cauldron")
        R.set(12, 1, 1, "barrel", facing="up")
        R.set(13, 1, 2, "barrel", facing="west")
        R.set(13, 1, 5, "chest", facing="west")
        for x in (1, 5, 9, 13):                                                    # a lantern hung over each bench
            R.hang(x, H - 2, 3 if x != 13 else 4, 2)
        R.pillar(5, 6, 1, H - 2); R.pillar(9, 6, 1, H - 2)                         # two posts holding the roof over the counter
        # the vestibule: a bench, barrels, a rug of the trim, the door
        for x in (2, 3):
            R.set(x, 1, 11, P.stairs, facing="north", half="bottom")
        R.set(12, 1, 11, "barrel", facing="up"); R.set(13, 1, 10, "barrel", facing="north")
        for x in range(5, 10):
            for z in (9, 10):
                R.mix(x, 0, z, P.trim)
        R.door("south", 7, 0, main=False)
        R.event(5, 1, 4, "smith")                                                  # where he stands: between the anvil and the counter
        return R
    return fn


def run(only):
    pals = palettes()
    seed = 9100
    for s, P in pals.items():
        seed += 1
        if only and s not in only: continue
        folder = P.door["pool"].split("/")[0] + "/delve"
        build(folder, "smith_shop", smithy(P, seed), variants=1, show=("flat", "quiet"))
    th = json.load(open(THEMES))
    for t in th["themes"]:
        if only and t["id"] not in only: continue
        if any(r["id"] == "smith_shop" for r in t["rooms"]): continue
        folder = pals[t["id"]].door["pool"].split("/")[0]
        t["rooms"].append({"id": "smith_shop", "template": f"groidcinematics:{folder}/delve/smith_shop", "weight": 1, "max": 1, "kinds": ["smith"]})
    json.dump(th, open(THEMES, "w"), indent=1)


if __name__ == "__main__":
    run(sys.argv[1:])
