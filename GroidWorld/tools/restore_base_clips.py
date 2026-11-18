"""Puts EVERY one of the mod's own clips back on a re-rigged beast (idle, walk, run, death, sleep, its attacks...), retargeted onto the re-rig with
only the bones the re-rig moved (beastrig.rig_moved), so they look exactly like the original; then the down set from its death.

    python tools/restore_base_clips.py uragaanremaster [khezuremaster ...]      # names under geo/m3h, sources in tools/refs/rig_src
    python tools/restore_base_clips.py --all                                    # every beast with a source snapshot
    python tools/restore_base_clips.py --check uragaanremaster                  # report only: are idle/walk/run the originals?

Why (2026-11-15, docs/beasts/BASE_CLIPS.md): the IK generators replaced idle/walk/run with their own, and every one came out wrong: the body sunk by the
default `base_crouch` plus each gait's `drop` (Uragaan 6-7 px, run 8-11 px, against the original's 0-3), and the legs whipped a full turn (Uragaan's
walk swings `leftleg` 9 -> 392 deg, the foot -360, each stride; the run folds the knee through 230 deg): an IK branch flip that `limit_limbs` spreads
over a few frames instead of removing. Restored clips are baked by `beastrig.retarget` (every source bone the re-rig still has, so a bone under a new
parent, e.g. Uragaan's neck now under `chest`, stays where the original put it). `sprint`, where a generator made one, becomes the original run.
The `<name>_src` copies (raw, un-retargeted originals) are dropped: the clip under the real name is now the original.
"""
import json, math, os, re, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beastrig as br

HERE = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(HERE, 'refs/rig_src')
BASE = ('idle', 'walk', 'run')
# 0.269: beasts whose attack slots hold OUR clips by design (the originals sit beside them as <name>_src): only these are restored. Zinogre: the
# Unnamed Monster's hit1-5 and roar are a jaw snap and a root spin (docs/beasts/ZINOGRE.md); its idle, walk, sprint and sleep come back.
ONLY = {'zinogre': ('idle', 'walk', 'sprint', 'sleep')}
LEGS = re.compile(r'leg|foot|arm|hand|wing', re.I)
NECK = re.compile(r'^(neck|head)', re.I)
TAIL = re.compile(r'^tail', re.I)


def down_set(A, death, tail_amp=8.0):
    """The Hunt's down state from the mod's own death (owner, 2026-11-15: our generated ones floated on their side, and deaths fell over like a mob):
    g_knockdown = the mod's death (its fall, as the mod drew it), g_down_struggle = its last pose held with the legs, head and tail struggling,
    g_get_up = that pose eased back to standing. Body on the ground exactly where the mod's death leaves it."""
    L = float(death.get('animation_length') or 1.0)
    pose = {}
    for b, chs in death.get('bones', {}).items():
        for ch in ('rotation', 'position', 'scale'):
            if ch in chs:
                pose[(b, ch)] = br._sample_channel(chs[ch], L)
    def clip(length, fn, loop):
        n = max(2, int(round(length * 20)))
        bones = {}
        for i in range(n + 1):
            t = length * i / n
            key = '%.4f' % t
            for (b, ch), v in pose.items():
                bones.setdefault(b, {}).setdefault(ch, {})[key] = [round(x, 3) for x in fn(b, ch, v, t)]
        out = {'animation_length': length, 'bones': bones}
        if loop:
            out['loop'] = True
        return out
    def struggle(b, ch, v, t):
        if ch != 'rotation':
            return v
        w = 2 * math.pi * t / 2.4
        env = math.sin(math.pi * t / 2.4) ** 2   # 0.271: the paddle eases to nothing at the loop's ends, so the held pose IS the death's (Barroth's folded legs, already
        # through the floor in the mod's own lying pose, were pushed deeper at the end frames and the lift floated the body 7.7 px)
        side = 1 if b.lower().startswith('left') or '_l' in b.lower() else -1
        if LEGS.search(b):
            return [v[0] + 5 * env * math.sin(w * 2 + (0 if side > 0 else math.pi)), v[1], v[2]]   # a weak paddle: big kicks went through the ground
        if NECK.match(b):
            return [v[0] - 6 * (0.5 - 0.5 * math.cos(w)), v[1], v[2]]
        if TAIL.match(b):
            return [v[0], v[1] + tail_amp * math.sin(w), v[2]]
        return v
    def getup(b, ch, v, t):
        k = 1 - br.smooth(t / 2.0)
        base = 1.0 if ch == 'scale' else 0.0
        return [base + (x - base) * k for x in v]
    A['g_knockdown'] = json.loads(json.dumps(death))
    A['g_knockdown'].pop('loop', None)
    A['g_down_struggle'] = clip(2.4, struggle, True)
    A['g_get_up'] = clip(2.0, getup, False)


def sleep_set(A, sleep):
    """The Hunt's sleep from the mod's own `sleep` (the generated g_rest_down/g_sleep/g_wake floated or sank like the down set): g_rest_down = rest
    eased into its pose (2.4 s), g_sleep = the mod's sleep itself, looping, g_wake = its pose eased back to standing (1.6 s)."""
    L = float(sleep.get('animation_length') or 1.0)
    pose = {}
    for b, chs in sleep.get('bones', {}).items():
        for ch in ('rotation', 'position', 'scale'):
            if ch in chs:
                pose[(b, ch)] = br._sample_channel(chs[ch], 0.0)
    def blend(length, into):
        n = max(2, int(round(length * 20)))
        bones = {}
        for i in range(n + 1):
            t = length * i / n
            k = br.smooth(t / length) if into else 1 - br.smooth(t / length)
            for (b, ch), v in pose.items():
                base = 1.0 if ch == 'scale' else 0.0
                bones.setdefault(b, {}).setdefault(ch, {})['%.4f' % t] = [round(base + (x - base) * k, 3) for x in v]
        return {'animation_length': length, 'bones': bones}
    A['g_rest_down'] = blend(2.4, True)
    A['g_sleep'] = json.loads(json.dumps(sleep))
    A['g_sleep']['loop'] = True
    A['g_wake'] = blend(1.6, False)


def death_from_sleep(sleep, length=2.0):
    """A beast whose mod drew no death (the Unnamed Monster's Zinogre) dies into the mod's own lying pose: its sleep, eased in fast then settling
    (our generated death pushed a leg 15 px through the floor with the body 11 px up: owner, deaths must not fall over like a mob's)."""
    pose = {}
    for b, chs in sleep.get('bones', {}).items():
        for ch in ('rotation', 'position', 'scale'):
            if ch in chs:
                pose[(b, ch)] = br._sample_channel(chs[ch], 0.0)
    n = int(round(length * 20))
    bones = {}
    for i in range(n + 1):
        t = length * i / n
        k = br.smooth(min(1.0, t / (0.8 * length))) ** 0.7   # it gives way quickly, then settles
        for (b, ch), v in pose.items():
            base = 1.0 if ch == 'scale' else 0.0
            bones.setdefault(b, {}).setdefault(ch, {})['%.4f' % t] = [round(base + (x - base) * k, 3) for x in v]
    return {'loop': 'hold_on_last_frame', 'animation_length': length, 'bones': bones}


def sleep_from_death(death, length=3.0):
    """A beast whose mod drew no sleep lies down to sleep in its death's last pose, the chest rising and falling (our generated sleeps floated 10-17 px
    over the ground: the mod's own lying pose is the one that rests on it)."""
    L = float(death.get('animation_length') or 1.0)
    bones = {}
    for b, chs in death.get('bones', {}).items():
        for ch in ('rotation', 'position', 'scale'):
            if ch not in chs:
                continue
            v = br._sample_channel(chs[ch], L)
            keys = {}
            for i in range(13):
                t = length * i / 12
                w = math.sin(2 * math.pi * t / length)
                x = list(v)
                if ch == 'rotation' and NECK.match(b):
                    x[0] += 1.5 * w
                if ch == 'rotation' and re.match(r'^(body|chest)$', b):
                    x[0] += 0.8 * w
                keys['%.4f' % t] = [round(y, 3) for y in x]
            bones.setdefault(b, {})[ch] = keys
    return {'loop': True, 'animation_length': length, 'bones': bones}


def lift_get_up(A, geo, name='g_get_up', canon_name='death'):
    """Easing into or out of a lying pose can pass through the ground: lift the root just enough, frame by frame (never past the mod's own clip's dip)."""
    import beast_fidelity as bf
    model = bf.Model(geo)
    hidden = {b for b in model.bones if b.startswith('specialfx')}
    ground = model.lows(({}, {}), 0, hidden)[0]
    if canon_name is None:   # no canon: the clip rests ON the ground (a death built from a pose the mod itself drew sunk: Kinghog's sit has its belly 4 px under)
        canon, chead = 0.0, 1e9
    else:
        dclip, _ = bf.channels(A[canon_name])
        L = float(A[canon_name].get('animation_length') or 1.0)
        cl = [model.lows(dclip, L * i / 24, hidden) for i in range(25)]
        canon, chead = -min(c[0] for c in cl) + ground, -min(c[1] for c in cl) + ground   # the mod's own dip: of anything, and of the head
    root = next(n for n, b in model.bones.items() if b['parent'] is None and not n.startswith('specialfx'))
    g = A[name]
    clip, _ = bf.channels(g)
    pos = g['bones'].setdefault(root, {}).setdefault('position', {})
    for key in sorted(next(iter(g['bones'][b]['rotation'] for b in g['bones'] if 'rotation' in g['bones'][b])), key=float):
        lo, hlo = model.lows(clip, float(key), hidden)
        need = max(ground - lo - canon, ground - hlo - chead, 0.0)
        old = pos.get(key, [0, 0, 0])
        pos[key] = [old[0], round(old[1] + (need + 0.5 if need > 0 else 0.0), 3), old[2]]


def restore(model, check=False):
    import beast_fidelity as bf
    fam, model = model.rsplit('/', 1) if '/' in model else ('m3h', model)   # 0.269: um/zinogre too (its clips are named animation.zinogre.<clip>)
    src_anim = os.path.join(SRC, model + '.animation.json')
    src_geo = os.path.join(SRC, model + '.geo.json')
    anim = os.path.join(br.RES, 'animations/%s/%s.animation.json' % (fam, model))
    geo = os.path.join(br.RES, 'geo/%s/%s.geo.json' % (fam, model))
    _, src = bf.unprefix(json.load(open(src_anim))['animations'])
    sit_alias = False
    if 'sleep' not in src and 'death' not in src and 'sit' in src:   # KOTM (Kinghog): the mod has no sleep or death, only a sitting loop: it sleeps (and dies) in that pose
        src = dict(src)
        src['sleep'] = src['sit']
        sit_alias = True
    data = json.load(open(anim))
    pfx, A = bf.unprefix(data['animations'])
    sb = {b['name'] for b in json.load(open(src_geo))['minecraft:geometry'][0]['bones']}
    db = {b['name'] for b in json.load(open(geo))['minecraft:geometry'][0]['bones']}
    fix = br.rig_moved(src_geo, geo)   # only the bones the re-rig moved: the rest keep the mod's channels verbatim (no Euler re-extraction flips)
    out = []
    names = BASE if check else [k for k in src if not k.startswith('g_') and not k.endswith('_src') and k in ONLY.get(model, (k,))]   # every one of the mod's own clips
    for name in names:
        if name not in src:
            continue
        if check:
            same = A.get(name, {}).get('animation_length') == src[name].get('animation_length') and not (set(A.get(name, {}).get('bones', {})) - sb)
            out.append('%s:%s' % (name, 'ORIGINAL' if same else 'REPLACED'))   # the source's length, and no bone the source lacks (no IK spine/pelvis keys)
            continue
        A[name] = br.retarget(src_geo, geo, src[name], fix, fps=40) if fix else json.loads(json.dumps(src[name]))
        A.pop(name + '_src', None)
        out.append(name)
    if not check:
        if 'death' not in src and 'sleep' in src:
            A['death'] = death_from_sleep(A['sleep'])
            lift_get_up(A, geo, 'death', None if sit_alias else 'sleep')   # standing -> lying passes the legs through the floor halfway: lifted, never past the sleep's own dip
            out.append('death from the mod\'s sleep')
        if 'death' in A:
            down_set(A, A['death'])
            # 0.271: a lying pose with the tail rolled turns a sideways sweep into a downward one (Barroth's tail went 23 px into the floor): the
            # sweep that stays out of the ground (as deep as the death's own pose, +1 px), or none
            gm = bf.Model(geo)
            g0 = gm.lows(({}, {}), 0, set())[0]
            low = lambda a, L: min(gm.lows(bf.channels(a)[0], L * i / 24, set())[0] for i in range(25)) - g0
            dlow = low(A['death'], float(A['death'].get('animation_length') or 1.0))
            for amp in (8.0, -8.0, 4.0, -4.0, 0.0):
                down_set(A, A['death'], amp)
                if low(A['g_down_struggle'], 2.4) >= dlow - 1.0:
                    break
            lift_get_up(A, geo)
            lift_get_up(A, geo, 'g_knockdown')   # KOTM 0.279: standing -> lying passes an ape's arms through the floor too
            lift_get_up(A, geo, 'g_down_struggle')   # its head paddle can dip past the death's own (Somnacanth 16.5 vs 15.3 px)
        if 'death' in A:
            A['g_death'] = json.loads(json.dumps(A['death']))   # the Hunt's death IS the mod's (owner: ours fell over like a mob)
        if 'sleep' not in src and 'death' in src:   # a mod with no sleep (the boars, Popo): it sleeps where its death lies, breathing
            A['sleep'] = sleep_from_death(A['death'])
            out.append('sleep from the mod\'s death')
        if 'sleep' in A:
            sleep_set(A, A['sleep'])
            lift_get_up(A, geo, 'g_rest_down', 'sleep')
            lift_get_up(A, geo, 'g_wake', 'sleep')
            out.append('sleep set from the mod\'s sleep')
            out.append('down set from the mod\'s death')
        if 'sprint' in A and 'run' in src:
            A['sprint'] = A['run']
            out.append('sprint=run')
        data['animations'] = bf.reprefix(pfx, A)
        json.dump(data, open(anim, 'w'), separators=(',', ':'))
    if not check and model == 'uragaanremaster':   # its rolling locomotion is cut from the mod's roll (leap): rebuild it from the restored leap
        import subprocess
        subprocess.run([sys.executable, os.path.join(HERE, 'uragaan_roll_clips.py')], check=True)
        out.append('roll clips')
    print(model, ' '.join(out))


if __name__ == '__main__':
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    if '--all' in sys.argv:
        args = sorted(f[:-len('.animation.json')] for f in os.listdir(SRC) if f.endswith('.animation.json'))
    for m in args:
        restore(m, check='--check' in sys.argv)
