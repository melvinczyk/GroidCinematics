import os, sys
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.expanduser("~/.claude/skills/3dixel/core"))
import geoview, render
A = "/Users/nicholasburczyk/Developer/Coding/Minecraft/Groid Pack OG/GroidCinematics/.claude/worktrees/roller-draugr-redesign-8bc275/GroidWorld/src/main/resources/assets/traveloptics/"
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "zaev")
parts = geoview.load(A + "geo/zaevorath.geo.json", A + "textures/entity/zaevorath/zaevorath_nature.png", rot_sign=(1, 1, 1))
bones = {}
for p in parts: bones.setdefault(p["bone"], []).append(p)
def cl(names, name, r, yaws=(0, -45, -90)):
    ps = sum((bones[n] for n in names if n in bones), [])
    pts = render.points(ps); c = (pts.min(0) + pts.max(0)) / 2
    print(name, c.round(1), (pts.max(0) - pts.min(0)).round(1))
    render.closeup(parts, tuple(c), r, size=(480, 420), yaws=yaws).save(os.path.join(OUT, name + ".png"))
cl(["Head", "Jaw", "hornRight", "hornLeft", "bone12", "Neck"], "z_head", 62)
cl(["Chest", "Arms", "bone2", "Arm", "Armmid", "bone", "Arm2", "Armmid2", "bone3", "Arms2", "bone4"], "z_chest", 95)
