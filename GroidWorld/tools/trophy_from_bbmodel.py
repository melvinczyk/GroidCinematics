#!/usr/bin/env python3
"""A trophy from one group of a .bbmodel (Blockbench MCP on :3000), registered as gen_trophies `add` does.
    python3 tools/trophy_from_bbmodel.py <boss id> "<Name>" <tier> <file.bbmodel> "<group name>" <texture png>"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gen_trophies as g

boss, name, tier, model, group, tex = sys.argv[1:7]
tid = g.slug(boss)
g.fresh(tid, 'free')
print(g.ev('''var fs = require("fs"); var d = JSON.parse(fs.readFileSync(%s, "utf8")); Codecs.project.load(d, {path: %s}); Project.name = %s; Cube.all.length + Mesh.all.length''' % (
    __import__('json').dumps(os.path.abspath(model)), __import__('json').dumps(os.path.abspath(model)), __import__('json').dumps(tid))))
print('kept', g.ev('var keep = Group.all.find(g => g.name === %s); Cube.all.concat(Mesh.all).forEach(c => { var p = c.parent, ok = false; while (p && p !== "root") { if (p === keep) { ok = true; break; } p = p.parent; } if (!ok) c.remove(); }); Canvas.updateAll(); Cube.all.length + Mesh.all.length' % __import__('json').dumps(group)))
obj, box = g.fit(g.ev('Codecs.obj.compile()'), tid)
g.write(os.path.join(g.MODELS, tid + '.obj'), obj)
g.write(os.path.join(g.MODELS, tid + '.mtl'), 'newmtl m0\nmap_Kd groidcinematics:block/trophy/%s\n' % tid)
os.makedirs(g.TEXTURES, exist_ok=True)
open(os.path.join(g.TEXTURES, tid + '.png'), 'wb').write(open(tex, 'rb').read())
old = next((r for r in g.table() if r['id'] == tid), {})
g.put(dict(old, id=tid, boss=boss, tier=int(tier), name=name, box=box, built='bbmodel %s %s' % (os.path.basename(model), group),
           sound=old.get('sound', ''), pitch=old.get('pitch', 1.0), particles=old.get('particles', ['minecraft:poof', 'minecraft:crit'])))
g.refresh()
print(tid, box)
