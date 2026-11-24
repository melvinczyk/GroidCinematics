"""Static audit of the KOTM calamities' animations (docs/beasts/CALAMITY_REDO.md): run from GroidWorld/.

For each calamity: every clip its Java plays (play("x", n), KotmStrike/combo clips), checked against its animation json:
  MISSING   the clip is not in the json (the move plays nothing: the beast stands frozen)
  SHORT     the clip ends well before the move does (it freezes on its last pose)
  LONG      the clip runs far past the move (the next move interrupts it mid-pose)
  STILL     the clip barely moves any bone (reads as frozen)
  SHARED    one clip used by several moves (the same animation for different attacks)
Usage: python tools/kotm_anim_audit.py [beast ...]   (writes docs/beasts/CALAMITY_ANIM_AUDIT.md with --write)
"""
import json, os, re, sys, glob, math

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, 'src/main/java/com/groid/cinematics/added/kotm')
RES = os.path.join(ROOT, 'src/main/resources/assets/groidcinematics')
PARTS = os.path.join(ROOT, 'src/main/java/com/groid/cinematics/added/beast/BeastParts.java')

def anim_files():
    """beast dir -> animation json path (from BeastParts' put(...) lines)."""
    s = open(PARTS, encoding='utf-8').read()
    out = {}
    for m in re.finditer(r'kotm\.(\w+)\.\w+Entity\.class, "geo/[^"]+", "(animations/[^"]+)"', s):
        out[m.group(1)] = os.path.join(RES, m.group(2))
    return out

def amp(clip):
    """Largest rotation/position swing of any bone channel in the clip (degrees or units)."""
    best = 0.0
    for b in clip.get('bones', {}).values():
        for ch in ('rotation', 'position'):
            v = b.get(ch)
            if v is None:
                continue
            vals = []
            if isinstance(v, dict):
                for kf in v.values():
                    if isinstance(kf, dict):
                        kf = kf.get('vector', kf.get('post', kf.get('pre')))
                    if isinstance(kf, list) and all(isinstance(x, (int, float)) for x in kf):
                        vals.append(kf)
            elif isinstance(v, list) and all(isinstance(x, (int, float)) for x in v):
                vals.append(v)
            if len(vals) >= 2:
                for i in range(3):
                    col = [x[i] for x in vals]
                    best = max(best, max(col) - min(col))
    return best

def used(beast):
    """(clip, ticks or None, source line) for every play()/clip string in the beast's package."""
    out = []
    for f in glob.glob(os.path.join(SRC, beast, '*.java')) + glob.glob(os.path.join(SRC, beast, '**/*.java'), recursive=True):
        for n, line in enumerate(open(f, encoding='utf-8', errors='ignore'), 1):
            for m in re.finditer(r'play\("([\w]+)",\s*(\d+)', line):
                out.append((m.group(1), int(m.group(2)), os.path.basename(f) + ':' + str(n)))
            for m in re.finditer(r'combo\("(\w+)",\s*"(\w+)"', line):
                out.append((m.group(2), None, os.path.basename(f) + ':' + str(n)))
    return out

def audit(beast, path):
    d = json.load(open(path))['animations']
    rows, shared = [], {}
    for clip, ticks, src in used(beast):
        shared.setdefault(clip, set()).add(src)
        if clip not in d:
            rows.append(('MISSING', clip, src, ''))
            continue
        c = d[clip]
        length = c.get('animation_length', 0) * 20
        if ticks:
            if length and ticks > length + 14 and not c.get('loop'):
                rows.append(('SHORT', clip, src, 'clip %dt, move %dt: freezes %dt' % (length, ticks, ticks - length)))
            elif length > ticks * 2.2 and ticks >= 10:
                rows.append(('LONG', clip, src, 'clip %dt, move %dt: cut at %d%%' % (length, ticks, 100 * ticks // length)))
        a = amp(c)
        if a < 6 and not c.get('loop'):
            rows.append(('STILL', clip, src, 'max swing %.1f' % a))
    for clip, srcs in shared.items():
        if len(srcs) >= 4 and clip in d:
            rows.append(('SHARED', clip, ', '.join(sorted(srcs))[:80], '%d plays' % len(srcs)))
    seen, uniq = set(), []
    for r in rows:
        if r[:2] + r[2:3] not in seen:
            seen.add(r[:2] + r[2:3]); uniq.append(r)
    return uniq, len(d), len({u[0] for u in used(beast)})

if __name__ == '__main__':
    files = anim_files()
    want = [a for a in sys.argv[1:] if not a.startswith('--')] or sorted(files)
    out = ['# Calamity animation audit (tools/kotm_anim_audit.py)\n']
    for b in want:
        if b not in files:
            continue
        rows, n, k = audit(b, files[b])
        out.append('## %s: %d clips in the json, %d played by its code, %d findings' % (b, n, k, len(rows)))
        for kind, clip, src, note in rows:
            out.append('- %s `%s` (%s) %s' % (kind, clip, src, note))
        out.append('')
    text = '\n'.join(out)
    print(text)
    if '--write' in sys.argv:
        open(os.path.join(ROOT, 'docs/beasts/CALAMITY_ANIM_AUDIT.md'), 'w', encoding='utf-8').write(text + '\n')
