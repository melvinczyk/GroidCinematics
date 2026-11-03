"""Why a room fails the stair rule: each place reached only by a jump, the block jumped onto and the cell jumped from.

    python3 tools/room_hops.py <maker module> <room> [variant]      (from GroidWorld/, e.g. make_toxic_rooms seep)
"""
import sys, os, importlib
sys.path.insert(0, os.path.join(os.getcwd(), "tools"))
import delve_kit
m = importlib.import_module(sys.argv[1]); fn = m.ROOMS[sys.argv[2]]
fn = fn[0] if isinstance(fn, tuple) else fn
R = fn(int(sys.argv[3]) if len(sys.argv) > 3 else 0)
inner, seen, _, _, w = R.walk()
for (x, y, z) in delve_kit.hop_ups(R, w, seen, inner):
    src = [((x - dx, y - 1, z - dz), R.get(x - dx, y - 2, z - dz)) for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)) if (x - dx, y - 1, z - dz) in seen]
    print((x, y, z), "onto", R.state(x, y - 1, z), "from", src[:2])
