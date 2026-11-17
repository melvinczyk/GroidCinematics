import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.expanduser("~/.claude/skills/3dixel/core"))
import geoview, render
A = "/Users/nicholasburczyk/Developer/Coding/Minecraft/Groid Pack OG/GroidCinematics/.claude/worktrees/roller-draugr-redesign-8bc275/GroidWorld/src/main/resources/assets/traveloptics/"
variant = sys.argv[1] if len(sys.argv) > 1 else "nature"
signs = tuple(int(v) for v in sys.argv[2].split(",")) if len(sys.argv) > 2 else (-1, 1, -1)
name = sys.argv[3] if len(sys.argv) > 3 else "zaev"
parts = geoview.load(A + "geo/zaevorath.geo.json", A + f"textures/entity/zaevorath/zaevorath_{variant}.png", rot_sign=signs)
parts = [p for p in parts if min(p["from"][1], 0) > -1e9]
print(len(parts), "parts")
render.preview(parts, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "zaev"), name, shadow=0.5)
