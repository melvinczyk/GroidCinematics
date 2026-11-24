"""Re-measure only the Copper rooms this audit rebuilt and merge them into room_meta.json (room_meta.py measures all ~855 rooms, minutes; other sets' hand-built rooms are not re-measured here).
python tools/rooms/copper_meta.py"""
import sys, os, json
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import room_meta
ROOMS = ["flow_court", "flow_court_b", "flow_court_c", "flow_entrance", "flow_guardian", "flow_boss", "boss_arena", "slag_duct", "slag_well"]
data = json.load(open(room_meta.OUT, encoding="utf-8"))
for r in ROOMS:
    k = "groidcinematics:copper/delve/" + r
    data[k] = room_meta.measure(room_meta.STRUCT + "copper/delve/" + r + ".nbt")
    m = data[k]; print(r, "clear", m["clear"], "head", m["head"], "spot", (m["sx"], m["sy"], m["sz"]))
with open(room_meta.OUT, "w", encoding="utf-8", newline="\n") as f:
    json.dump(dict(sorted(data.items())), f, indent=0, sort_keys=True); f.write("\n")
