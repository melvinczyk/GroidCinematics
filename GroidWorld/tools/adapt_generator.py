"""Adapts a generator copied by tools/new_beast.py from barioth_anims.py / arzuros_anims.py to a beast's own bone names (0.269).

    python tools/adapt_generator.py tools/<model>_anims.py tail=tail1 tail_b=tail1 tail2_b=tail2 lowerbody=pelvis --nofins

Replaces quoted bone names ('tail_b' -> 'tail1'), removes duplicate entries a merge leaves in bone lists, and with --nofins stubs the fin
helpers (Barioth's wing-fins) and drops their direct keys. Run once, right after new_beast.py; then fix N / LEGS / speeds by hand.
"""
import re, sys

path = sys.argv[1]
pairs = [a.split('=') for a in sys.argv[2:] if '=' in a]
s = open(path).read()
for old, new in sorted(pairs, key=lambda p: -len(p[0])):
    s = re.sub(r"(['\"])%s(['\":])" % re.escape(old), lambda m: m.group(1) + new + m.group(2), s)
    s = s.replace("'b:%s:" % old, "'b:%s:" % new)
if '--nofins' in sys.argv:
    s = re.sub(r"def finc\(c, t, out=0.0, side=0\):\n(    .*\n)+", "def finc(c, t, out=0.0, side=0):\n    pass   # no fins\n", s, count=1)
    s = re.sub(r"def flare\(L_beats, k=1.0\):\n(    .*\n)+", "def flare(L_beats, k=1.0):\n    return {}\n", s, count=1)
    s = re.sub(r"def flare1\(L_beats, side, k=1.0\):\n(    .*\n)+", "def flare1(L_beats, side, k=1.0):\n    return {}\n", s, count=1)
    s = re.sub(r"c\.add\('(right|left)wing', 'rotation', t, \d, -?\d+\), ", "", s)
# a lag list that now names one bone twice: keep the first
def dedup(m):
    seen, out = set(), []
    for item in re.findall(r"\('([a-z0-9_]+)', ([0-9.]+)\)", m.group(0)):
        if item[0] not in seen:
            seen.add(item[0])
            out.append("('%s', %s)" % item)
    return '(' + ', '.join(out) + ')'
s = re.sub(r"\((?:\('[a-z0-9_]+', [0-9.]+\),?\s*){3,}\)", dedup, s)
open(path, 'w').write(s)
print('adapted', path)
