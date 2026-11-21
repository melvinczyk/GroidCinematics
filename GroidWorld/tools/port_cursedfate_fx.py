#!/usr/bin/env python3
"""The beasts' hit effects, from Cursed Fate and its Kashimo addon (tools/port_cursedfate_fx.py, run from GroidWorld/).

Those mods draw their effects with Photon (.fx files), which the Groid pack does not have; their particle sprites are plain sprite strips. This cuts the
eight strips we use into frames, makes each one white (luminance kept, colour dropped) so the game can tint it to the beast's own colour, and writes
assets/groidcinematics/textures/particle/cfx/<effect>_<n>.png and particles/cfx_<effect>.json (the frames, in order). Code: added/beast/fx/.

    python tools/port_cursedfate_fx.py [<mods dir>]     # default: the Test modpack instance's mods/

Never runs anything from a jar: it only reads PNGs out of them (zip). Credits: docs/THIRD_PARTY.md.
"""
import io, json, os, sys, zipfile
from PIL import Image

MODS = sys.argv[1] if len(sys.argv) > 1 else os.path.expanduser('~/curseforge/minecraft/Instances/Test modpack/mods')
CF, KA = 'cursedfate-1.0.39.jar', 'cursedfate_kashimo-2.5.4-forge-1.20.1.jar'
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'groidcinematics')

# effect: (jar, path in the jar, layout 'v' (frames stacked) or 'h' (side by side), first frame, frames used)
EFFECTS = {
    'impact': (CF, 'assets/craftkaisen/textures/particle/punchimpact.png', 'v', 0, 8),     # a disc that breaks into rings
    'slash': (CF, 'assets/craftkaisen/textures/particle/sliceanim.png', 'v', 2, 9),        # a crescent cut drawn and fading (its first two are empty)
    'ring': (CF, 'assets/craftkaisen/textures/particle/huring.png', 'h', 0, 1),           # a thin ring (grown and laid flat in code)
    'spark': (CF, 'assets/craftkaisen/textures/particle/whitespark.png', 'h', 0, 5),       # a spark burst
    'clash': (CF, 'assets/cursedfate/textures/particle/clash.png', 'h', 0, 5),            # the flash of a heavy blow
    'puff': (CF, 'assets/craftkaisen/textures/particle/whitesmoke.png', 'h', 0, 4),        # a puff of dust
    'bolt': (KA, 'assets/kashimo/textures/particle/lightning2.png', 'v', 0, 6),           # a crackle of lightning
    'cross': (KA, 'assets/kashimo/textures/particle/slash2.png', 'h', 0, 4),              # an X cut
}


def white(im):
    """Colour dropped, brightness kept as the alpha's partner: the game's tint gives it the beast's colour."""
    im = im.convert('RGBA')
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            l = max(r, g, b)
            v = int(160 + 95 * l / 255)          # never dark: a dim edge stays a soft edge, not a grey one
            px[x, y] = (v, v, v, a)
    return im


def main():
    jars = {j: zipfile.ZipFile(os.path.join(MODS, j)) for j in (CF, KA)}
    os.makedirs(os.path.join(OUT, 'textures', 'particle', 'cfx'), exist_ok=True)
    os.makedirs(os.path.join(OUT, 'particles'), exist_ok=True)
    for name, (jar, path, lay, first, count) in EFFECTS.items():
        im = Image.open(io.BytesIO(jars[jar].read(path))).convert('RGBA')
        s = im.width if lay == 'v' else im.height
        frames = []
        for i in range(first, first + count):
            box = (0, i * s, s, (i + 1) * s) if lay == 'v' else (i * s, 0, (i + 1) * s, s)
            f = white(im.crop(box))
            if f.width > 128:
                f = f.resize((128, 128), Image.LANCZOS)
            fn = f'{name}_{i - first}'
            f.save(os.path.join(OUT, 'textures', 'particle', 'cfx', fn + '.png'), optimize=True)
            frames.append('groidcinematics:cfx/' + fn)
        with open(os.path.join(OUT, 'particles', 'cfx_' + name + '.json'), 'w', encoding='utf-8', newline='\n') as fh:
            json.dump({'textures': frames}, fh, indent=2)
            fh.write('\n')
        print(name, len(frames), 'frames', s, 'px')


if __name__ == '__main__':
    main()
