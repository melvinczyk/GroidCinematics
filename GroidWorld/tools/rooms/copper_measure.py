"""Measure one or more room files like room_meta.py does (clear square, head room, spot): python tools/rooms/copper_measure.py a.nbt b.nbt"""
import sys, os
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
import room_meta
for p in sys.argv[1:]:
    m = room_meta.measure(p); print(os.path.basename(p), "clear", m["clear"], "head", m["head"], "spot", (m["sx"], m["sy"], m["sz"]))
