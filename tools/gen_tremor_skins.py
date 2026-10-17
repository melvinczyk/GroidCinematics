"""Tremorzilla boss forms. Form 2 (dark, violet) is the angrytremorzilla addon's red-veined skin and Alex's Caves-style
glow/beam set turned violet; form 3 (ash-white) is the addon's desaturated skin and its spent variant, brightened to white.
Usage: python3 -I tools/gen_tremor_skins.py <extracted addon dir containing assets/angrytremorzilla/textures/entities>
The ash glow and beam (white) are already in the repo; the old red set is the source of the violet one."""
import os, sys
from PIL import Image

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'groidcinematics', 'textures', 'entity', 'tremorzilla')
SRC = os.path.join(sys.argv[1], 'assets', 'angrytremorzilla', 'textures', 'entities')


def hue(im, deg, sat=1.0, val=1.0):
    r, g, b, a = im.convert('RGBA').split()
    h, s, v = Image.merge('RGB', (r, g, b)).convert('HSV').split()
    h = h.point(lambda x: (x + int(deg / 360 * 256)) % 256)
    s = s.point(lambda x: min(255, int(x * sat)))
    v = v.point(lambda x: min(255, int(x * val)))
    out = Image.merge('HSV', (h, s, v)).convert('RGB')
    return Image.merge('RGBA', (*out.split(), a))


def white(im, gain=1.75, lift=30):
    r, g, b, a = im.convert('RGBA').split()
    f = lambda x: min(255, int(x * gain + lift))
    return Image.merge('RGBA', (r.point(f), g.point(lambda x: min(255, int(x * gain + lift - 1))), b.point(lambda x: min(255, int(x * gain + lift - 4))), a))


def p(n):
    return os.path.join(OUT, 'tremorzilla_' + n + '.png')


for n in ['ember', 'ember_empty', 'ember_glow', 'ember_glow_powered', 'ember_beam_inner', 'ember_beam_outer', 'ember_beam_end_0', 'ember_beam_end_1', 'ember_beam_end_2']:
    out = p(n.replace('ember', 'violet'))
    if not os.path.exists(out):
        hue(Image.open(p(n)), 275, 1.0, 1.0).save(out)
for src, dst in (('desaturatedtz', 'white'), ('tremorzillaemptysuit', 'white_empty')):
    if not os.path.exists(p(dst)):
        white(Image.open(os.path.join(SRC, src + '.png'))).save(p(dst))
print('done')
