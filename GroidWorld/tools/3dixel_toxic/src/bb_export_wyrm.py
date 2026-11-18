"""python3 bb_export_wyrm.py   Sump Wyrm: build the 3dixel model, key its clips in Blockbench, export geo + animations + texture into assets (run from anywhere)."""
import json, os, shutil, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import bb_render, bb_mcp
import bb_variants as V
import bb_dwemer as D
from dwemer_anims import blockbench

A = os.path.abspath(os.path.join(HERE, "..", "..", "..", "src", "main", "resources", "assets", "groidcinematics"))
ID = "sump_wyrm"
m, (gp, tp) = bb_render.build_export("wyrm", ID)
V.load_files(ID, gp, tp)
for cname, length, loop, bones in m.ANIMS():
    D.ev('var a = new Animation({name: %s, length: %s, loop: %s, snapping: 20}).add(); var K = %s; '
         'for (var b in K) { var g = Group.all.find(g => g.name == b); if (!g) continue; var an = a.getBoneAnimator(g); '
         'K[b].forEach(k => an.addKeyframe(k)); } true' % (json.dumps("animation.sump_wyrm." + cname), length, json.dumps(loop), json.dumps(blockbench(bones))))
print(bb_mcp.tool("geckolib_export_model", {"mode": "compile", "path": os.path.join(A, "geo", "delve", ID + ".geo.json"), "overwrite": True, "max_content_length": 0})[:100])
print(bb_mcp.tool("geckolib_export_animations", {"mode": "compile", "path": os.path.join(A, "animations", "delve", ID + ".animation.json"), "overwrite": True, "max_content_length": 0})[:100])
tdir = os.path.join(A, "textures", "entity", "delve")
shutil.copy(tp, os.path.join(tdir, ID + ".png"))
shutil.copy(tp.replace(".png", "_glowmask.png"), os.path.join(tdir, ID + "_glowmask.png"))
D.ev("ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true")
