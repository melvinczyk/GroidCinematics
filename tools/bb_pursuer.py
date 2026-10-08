#!/usr/bin/env python3
"""The Annihilation Pursuer in Blockbench, the same way bb_obliterator.py does the Obliterator (MCP plugin live on :3000).

  python tools/bb_pursuer.py list
  python tools/bb_pursuer.py sheet <out.png> <anim>:<t> [...]      e.g. sleep:0 awaken:1.2 stomp_combo:0.5
Needs tools/.cache/pursuer/{dec,classes} (its model and animation classes, decompiled the same way). VIEW, MID, COLS as there.
"""
import os
import re
import sys

import bb_mcp
import bb_obliterator as o

o.CACHE = os.path.join(o.ROOT, 'tools', '.cache', 'pursuer')
o.TEX = 'assets/legendary_monsters/textures/entity/flameborn/annihilation_pursuer/annihilation_pursuer.png'
DEC = os.path.join(o.CACHE, 'dec')
o.decompile = lambda: DEC
o.SETUP = re.compile(r'm_233385_\(entity\.getAnimationState\("(\w+)"\), (\w+)\.(\w+), ageInTicks')


def model_source():
    s = open(os.path.join(DEC, 'AnnihilationPursuerModel.java')).read()
    for k, v in o.NAMES.items():
        s = s.replace(k, v)
    return s


def anim_definitions():
    s = open(os.path.join(DEC, 'AnnihilationPursuerModel.java')).read()
    return {m.group(1): (m.group(2), m.group(3)) for m in o.SETUP.finditer(s)}


o.model_source = model_source
o.anim_definitions = anim_definitions

if __name__ == '__main__':
    os.environ.setdefault('BB_SID', '/tmp/bb_mcp.sid')
    os.environ.setdefault('BB_SHOTS', '/tmp/bb_shots')
    bb_mcp.SID_FILE = os.environ['BB_SID']
    bb_mcp.SHOTS = os.environ['BB_SHOTS']
    # the texture is read from the jar by open_model; the sleep/awake/glow skins sit beside it
    cmd = sys.argv[1]
    if cmd == 'sheet':
        o.sheet(sys.argv[2], sys.argv[3:])
    elif cmd == 'list':
        for n, (c, f) in sorted(anim_definitions().items()):
            print(n, c, f, o.parse_animation(c, f)[0])
