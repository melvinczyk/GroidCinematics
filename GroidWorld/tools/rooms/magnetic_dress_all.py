"""Cave dressing for the Magnetic rooms: broad patches (packed galena, gravel, tuff), rock humps, wall bumps, stalactites; hand coordinates per room (clear of props and markers)."""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from toxic_dress import *
from magnetic_kit import R as GAL, PG, SL as GSL
import toxic_dress_all as TD
D = BASE + "/magnetic/delve/"
sw = lambda lst: [(a, b, c, d, PG if e == ACIDR_ else (GAL if e == R else e)) for (a, b, c, d, e) in lst]
for room, spec in TD.SPEC.items():
    if room in ("flow_court", "flow_court_b", "flow_court_c", "flow_entrance", "flow_guardian", "flow_boss", "boss_arena", "boss_arena_b"):
        src = D + room + ".nbt"
        if not os.path.exists(src): continue
        if len(sys.argv) > 1 and room not in sys.argv[1:]: continue
        sp = dict(spec); sp["patches"] = sw(spec["patches"]); sp["mounds"] = sw(spec["mounds"])
        dress(src, floor=("galena", "alexscaves:galena"), rock=GAL, slab=GSL, **sp); print("dressed", room)
