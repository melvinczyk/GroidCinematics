"""Preview: python prev.py <mob> <out.png> [stage]  (three views + mixel and below-ground checks)."""
import sys, os, importlib
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import cu, render, kit
from PIL import Image
if len(sys.argv) > 3: cu.STAGE[0] = int(sys.argv[3])
m = importlib.import_module(sys.argv[1]); P = m.build_parts()
if getattr(m, "REST", False):
    import mg; P = mg.rest(P, m.BONES)
pts = render.points(P)
print(sys.argv[1], len(P), "parts; min y", round(min(p[1] for p in pts), 2), "max y", round(max(p[1] for p in pts), 2), "mixels", len(kit.mixels([p for p in P if not p.get("double")])))
v = render.fit(P, (420, 420), 24)
s = Image.new("RGB", (420 * 3, 420))
for i, y in enumerate((-35, 180 + 35, 90)): s.paste(render.shot(P, y, (420, 420), v), (420 * i, 0))
s.save(sys.argv[2])
