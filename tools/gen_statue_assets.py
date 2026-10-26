#!/usr/bin/env python3
"""The altar's statues of Azazel: the Cult of Azazel's own statue (MIT; libs/cultofazazelforge-*.jar; NOTICE-occult.txt), copied as it is.

  python tools/gen_statue_assets.py    # writes assets/groidcinematics/{geo,animations,textures}/entity/hand/statue*

Never hand-edit the outputs.
"""
import glob
import os
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "GroidWorld/src/main/resources/assets/groidcinematics")
CULT = sorted(glob.glob(os.path.join(ROOT, "libs/cultofazazelforge-*.jar")))[-1]
COPY = {"geo/statue_entity.geo.json": "geo/entity/hand/statue.geo.json",
        "animations/statue_entity.animation.json": "animations/entity/hand/statue.animation.json",
        "textures/entity/statue_entity.png": "textures/entity/hand/statue.png"}

with zipfile.ZipFile(CULT) as z:
    for src, dst in COPY.items():
        out = os.path.join(OUT, dst)
        os.makedirs(os.path.dirname(out), exist_ok=True)
        with open(out, "wb") as f:
            f.write(z.read("assets/netherman/" + src))
        print(dst)
