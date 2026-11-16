"""Puts every rotation channel of a beast file on the branch nearest zero: each channel is moved by whole turns so its FIRST key is within +-180 deg.

    python tools/beast_branch_norm.py m3h/nargacugaremaster       # or --all (every model with a snapshot in tools/refs/rig_src)

Why (owner, 2026-11-15: "Nargacuga's right leg snaps, drastically moves from one spot to another"): `unwrap_anims.py` keeps channels continuous and
then put every clip of a bone on one shared branch, so our clips started at 336-363 deg where the mod's (and the rest pose) sit near 0. GeckoLib's
transition into a clip lerps from the pose on screen to the clip's first key, and BeastPose mixed clips as plain numbers: a full-turn sweep on every
cross-fade. A whole-turn shift changes nothing within a clip; only how clips meet. BeastPose also mixes the shortest way round now (`nearest`).
A clip that winds a full turn INSIDE itself is a real spin: `beast_fidelity.py` SPIN fails it. docs/beasts/BASE_CLIPS.md.
"""
import json, os, sys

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


def norm_channel(ch):
    keys = sorted((k for k in ch if isnum(k)), key=float) if isinstance(ch, dict) and not any(k in ch for k in ('vector', 'pre', 'post')) else None
    lists = [v for k in keys for v in vecs(ch[k])] if keys else vecs(ch)
    if not lists:
        return 0
    first = vecs(ch[keys[0]])[0] if keys else lists[0]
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
    moved = 0
    for clip in data['animations'].values():
        for chs in clip.get('bones', {}).values():
            if 'rotation' in chs:
                moved += norm_channel(chs['rotation'])
    json.dump(data, open(path, 'w'), separators=(',', ':'))
    print('%s: %d channel axes moved by whole turns' % (fm, moved))


if __name__ == '__main__':
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    if '--all' in sys.argv:
        args = ['m3h/' + f[:-len('.animation.json')] for f in sorted(os.listdir(SRC)) if f.endswith('.animation.json')]
    for m in args:
        run(m)
