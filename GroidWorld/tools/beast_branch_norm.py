"""Puts every rotation channel of a beast file on the branch nearest zero: each channel is moved by whole turns so its FIRST key is within +-180 deg.

    python tools/beast_branch_norm.py m3h/nargacugaremaster       # or --all (every model with a snapshot in tools/refs/rig_src)

Why (owner, 2026-11-15: "Nargacuga's right leg snaps, drastically moves from one spot to another"): `unwrap_anims.py` keeps channels continuous and
then put every clip of a bone on one shared branch, so our clips started at 336-363 deg where the mod's (and the rest pose) sit near 0. GeckoLib's
transition into a clip lerps from the pose on screen to the clip's first key, and BeastPose mixed clips as plain numbers: a full-turn sweep on every
cross-fade. A whole-turn shift changes nothing within a clip; only how clips meet. BeastPose also mixes the shortest way round now (`nearest`).
A clip that winds a full turn INSIDE itself is a real spin: `beast_fidelity.py` SPIN fails it. docs/beasts/BASE_CLIPS.md.
"""
import json, math, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beast_fidelity as bf

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics', 'animations')
SRC = os.path.join(HERE, 'refs', 'rig_src')


def isnum(k):
    try:
        float(k)
        return True
    except ValueError:
        return False


def vecs(entry):
    """The [x, y, z] lists inside one key (plain, {'vector'}, {'pre', 'post'})."""
    if isinstance(entry, list):
        return [entry]
    if isinstance(entry, dict):
        return [entry[k] for k in ('vector', 'pre', 'post') if isinstance(entry.get(k), list)]
    return []


def quat(v):
    """File degrees -> GeckoLib's rotation (x, y negated; R = Rz Ry Rx) as {w, x, y, z}."""
    x, y, z = -math.radians(v[0]), -math.radians(v[1]), math.radians(v[2])
    cx, sx, cy, sy, cz, sz = math.cos(x / 2), math.sin(x / 2), math.cos(y / 2), math.sin(y / 2), math.cos(z / 2), math.sin(z / 2)
    return (cz * cy * cx + sz * sy * sx, cz * cy * sx - sz * sy * cx, cz * sy * cx + sz * cy * sx, sz * cy * cx - cz * sy * sx)


def qangle(a, b):
    qa, qb = quat(a), quat(b)
    d = abs(sum(qa[i] * qb[i] for i in range(4)))
    return math.degrees(2 * math.acos(min(1.0, d)))


def twin_continuous(ch):
    """GROID 0.269: one rotation has two Euler triples (file degrees: x, y, z and x+180, 180-y, z+180). A channel that switches triple mid-clip is the same
    pose on screen but GeckoLib interpolates the numbers, so it swings a limb half a turn between the two keys (Khezu's arms: 18 -> 167 on x AND z).
    Every key takes the triple (and whole turns) nearest the key before it: the rotation never changes."""
    if not isinstance(ch, dict) or any(k in ch for k in ('vector', 'pre', 'post')):
        return 0
    keys = sorted((k for k in ch if isnum(k)), key=float)
    prev, moved = None, 0
    for k in keys:
        vs = vecs(ch[k])
        if not vs or not all(isinstance(x, (int, float)) for v in vs for x in v):
            prev = None
            continue
        for v in vs:
            if prev is not None:
                best = None
                for c in ([v[0], v[1], v[2]], [v[0] + 180.0, 180.0 - v[1], v[2] + 180.0]):
                    c = [c[i] + 360.0 * round((prev[i] - c[i]) / 360.0) for i in range(3)]
                    d = sum(abs(c[i] - prev[i]) for i in range(3))
                    if best is None or d < best[0]:
                        best = (d, c)
                c = best[1]
                if abs(math.cos(math.radians(c[1]))) < 0.4:   # near gimbal lock x and z turn about nearly one axis: shift them together (keeping the
                    for sg in (1, -1):                        # rotation within 3 degrees) when that brings the key nearer the one before (Khezu's wings)
                        dl = prev[0] - c[0]
                        cand = [c[0] + dl, c[1], c[2] + sg * dl]
                        if qangle(cand, v) < 3.0 and sum(abs(cand[i] - prev[i]) for i in range(3)) < sum(abs(c[i] - prev[i]) for i in range(3)):
                            c = cand
                    best = (0, c)
                if any(abs(best[1][i] - v[i]) > 1e-6 for i in range(3)):
                    moved += 1
                    v[0], v[1], v[2] = [round(x, 3) for x in best[1]]
            prev = list(v)
    return moved


def norm_channel(ch):
    keys = sorted((k for k in ch if isnum(k)), key=float) if isinstance(ch, dict) and not any(k in ch for k in ('vector', 'pre', 'post')) else None
    lists = [v for k in keys for v in vecs(ch[k])] if keys else vecs(ch)
    if not lists:
        return 0
    first = (vecs(ch[keys[0]]) or lists)[0] if keys else lists[0]   # 0.271: a first key that is not a vector (UM: a bare number)
    moved = 0
    for a in range(3):
        if not isinstance(first[a], (int, float)):
            continue   # a molang string: left alone
        shift = 360.0 * round(first[a] / 360.0)
        if shift:
            for v in lists:
                if isinstance(v[a], (int, float)):
                    v[a] = round(v[a] - shift, 3)
            moved += 1
    return moved


def run(fm):
    path = os.path.join(RES, fm + '.animation.json')
    data = json.load(open(path))
    sp = os.path.join(SRC, fm.rsplit('/', 1)[-1] + '.animation.json')
    mods = set(json.load(open(sp))['animations']) if os.path.exists(sp) else set()
    moved = 0
    for k, clip in data['animations'].items():
        # the mod's own clips play exactly as drawn: the twin pass re-picks each key's triple and whole turns, which REVERSED their deliberate
        # 200-degree swings between two keys (Basarios' attack6 went 3.6 -> 19.9 px into the ground). Only whole-turn shifts of the channel.
        ours = not bf.mod_clip(fm.rsplit('/', 1)[-1], k.rsplit('.', 1)[-1], {m.rsplit('.', 1)[-1] for m in mods})
        for chs in clip.get('bones', {}).values():
            if 'rotation' in chs:
                if ours:
                    moved += twin_continuous(chs['rotation'])
                moved += norm_channel(chs['rotation'])
    json.dump(data, open(path, 'w'), separators=(',', ':'))
    print('%s: %d channel axes moved by whole turns' % (fm, moved))


if __name__ == '__main__':
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    if '--all' in sys.argv:
        args = ['m3h/' + f[:-len('.animation.json')] for f in sorted(os.listdir(SRC)) if f.endswith('.animation.json')]
    for m in args:
        run(m)
