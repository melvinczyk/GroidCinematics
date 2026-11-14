"""The Labyrinth's monster body: the model, textures, animations and screams of The Shy Guy mod (Academic Free License 3.0; credits in docs/notices/SHY_GUY_NOTICE.txt),
copied under our namespace. Only the assets: the mod's code is not used (the monster's behaviour is ours, memory/ShyGuy.java and memory/Labyrinth.java).
Run from GroidWorld/:  python tools/gen_shyguy.py [path/to/ShyGuy-forge-1.20.1-3.7.jar]
"""
import json, sys, zipfile
from pathlib import Path

JAR = sys.argv[1] if len(sys.argv) > 1 else "/Users/nicholasburczyk/Documents/curseforge/minecraft/Instances/test/mods/ShyGuy-forge-1.20.1-3.7.jar"
RES = Path(__file__).resolve().parents[1] / "src/main/resources/assets/groidcinematics"
SOUNDS = {                       # our event: (source oggs, attenuation distance)
    "shy_guy.cry": (["idle1", "idle2", "idle3"], 56),
    "shy_guy.scream": (["chase"], 128),
    "shy_guy.spawn": (["spawn"], 128),
    "shy_guy.trigger": (["trigger"], 128),
    "shy_guy.rage": (["anger"], 128),
    "shy_guy.kill": (["kill", "kill2"], 40),
}


def main():
    z = zipfile.ZipFile(JAR)

    def put(src, dst):
        dst.parent.mkdir(parents=True, exist_ok=True)
        dst.write_bytes(z.read(src))

    put("assets/shy_guy/geo/scp-096.geo.json", RES / "geo/entity/labyrinth/shy_guy.geo.json")
    put("assets/shy_guy/animations/scp-096.animation.json", RES / "animations/entity/labyrinth/shy_guy.animation.json")
    put("assets/shy_guy/textures/entities/scp-096.png", RES / "textures/entity/labyrinth/shy_guy.png")
    put("assets/shy_guy/textures/entities/scp-096-bag.png", RES / "textures/entity/labyrinth/shy_guy_bag.png")
    sj = RES / "sounds.json"
    text = sj.read_text()
    lines = []
    for event, (names, dist) in SOUNDS.items():
        for n in names:
            put(f"assets/shy_guy/sounds/shy_guy.{n}.ogg", RES / f"sounds/labyrinth/{n}.ogg")
        if f'"{event}"' not in text:                                  # appended in the file's own one-line style, once
            sounds = ", ".join('{"name": "groidcinematics:labyrinth/%s", "attenuation_distance": %d}' % (n, dist) for n in names)
            lines.append('  "%s": {"sounds": [%s]}' % (event, sounds))
    if lines:
        body = text.rstrip()
        assert body.endswith("}")
        sj.write_text(body[:-1].rstrip() + ",\n" + ",\n".join(lines) + "\n}\n")
    print("shy guy assets written")


if __name__ == "__main__":
    main()
