import os, sys
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.expanduser("~/.claude/skills/3dixel/core"))
import geoview as G, render
A = "/Users/nicholasburczyk/Developer/Coding/Minecraft/Groid Pack OG/GroidCinematics/.claude/worktrees/roller-draugr-redesign-8bc275/GroidWorld/src/main/resources/assets/traveloptics/"
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
TEX = A + "textures/entity/zaevorath/zaevorath_nature.png"
HEAD = ["Head", "Jaw", "hornRight", "hornLeft", "bone12", "Neck"]
CHEST = ["Chest"]
ARMS_UP = ["Arm", "Armmid", "bone", "Arm2", "Armmid2", "bone3"]
ARMS_LO = ["Arms", "bone2", "Arms2", "bone4"]
BODY = ["bodymainroot", "Bodymidlast", "Midbody"]
TAIL = ["bone5", "bone6", "bone7", "bone8", "bone9", "bone10", "bone11"]


def whelp():
    # mini Zaevorath: head, neck, chest, upper arms only (the lower pair gone), a short coil
    return G.load(A + "geo/zaevorath.geo.json", TEX, only=HEAD + CHEST + ARMS_UP + BODY + TAIL[:4])


def maw():
    # the head geo's own crouched pose: head dropped between four arms, stump below
    return G.load(A + "geo/zaevorath_head.geo.json", TEX, only=HEAD + CHEST + ARMS_UP + ARMS_LO + ["Midbody"])


def husk():
    # headless: neck stump open, all four arms, the tail arched up over the back
    return G.load(A + "geo/zaevorath.geo.json", TEX, only=["Neck"] + CHEST + ARMS_UP + ARMS_LO + BODY + TAIL[:5])


MOBS = {"whelp": whelp, "maw": maw, "husk": husk}
if __name__ == "__main__":
    for n in sys.argv[1:] or MOBS:
        ps = G.drop_to_ground(MOBS[n]())
        pts = render.points(ps)
        print(n, len(ps), "parts", (pts.max(0) - pts.min(0)).round())
        render.preview(ps, OUT, n + "_v1", shadow=0.5)
