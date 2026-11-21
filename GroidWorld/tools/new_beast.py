#!/usr/bin/env python3
"""Starts a beast overhaul in one command (docs/beasts/BEAST_PLAYBOOK.md "The checklist, as one list"; status: docs/beasts/OVERHAUL_STATUS.md).

    python tools/new_beast.py <model> [--template arzuros|barioth|khezu|basarios] [--write]      e.g. blangongaremaster --template arzuros

Without --write it only AUDITS: the bone tree, which bones look like legs, arms, wings, neck, tail, the mod's own clips (these all stay: KEEP), the clips
whose bones the model lacks, and the kit moves it already has. With --write it also:
  1. snapshots the mod's own geo and animation file into tools/refs/rig_src/ (skipped if already there; refuses if the model is already re-rigged);
  2. writes tools/<model>_anims.py from the template generator: its movement, idles, reactions, hunt acts and world clips, helpers (pp, arm, step), the
     keep-the-originals main block (start_from_source / write_originals / --names), KEEP and RETARGET filled in, and an EMPTY attacks() to fill in.
The template's `N = br.Beast(...)` and LEGS lines name ITS bones: fix them for this model, delete the controls for parts this beast lacks, retune speed, drop and
spine, then follow the checklist. Nothing here replaces looking at the model.
"""
import glob
import json
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, '..', 'src/main/resources/assets/groidcinematics')
TEMPLATES = {'arzuros': 'arzuros_anims.py', 'barioth': 'barioth_anims.py', 'khezu': 'khezu_anims.py', 'basarios': 'basarios_anims.py'}
GUIDE = {'arzuros': 'stocky pillar-limbed quadruped or brute, IK legs, no tail (fast to generate)', 'barioth': 'sprawled cat or lizard quadruped, 3D fore limbs (slow: ~6 min)',
         'khezu': 'two-legged wyvern with wing-arms and a tail', 'basarios': 'heavy two-legged wyvern with wings (slow-gait tuning already done)'}


def load(model):
    fam, model = model.rsplit('/', 1) if '/' in model else ('m3h', model)   # um/<model>: the Unnamed Monster beasts (clips named animation.<model>.<clip>)
    geo = os.path.join(RES, 'geo', fam, model + '.geo.json')
    anim = os.path.join(RES, 'animations', fam, model + '.animation.json')
    return geo, anim


def mod_anim(model):
    """The mod's own animation dict: the current file, except KOTM (kotm/<sub>/<model>), whose files hold our smoothed copies and role poses: its originals are saved in tools/data/kotm_original."""
    geo, anim = load(model)
    fam, name = model.rsplit('/', 1)
    if fam.startswith('kotm/'):
        import gzip
        return json.load(gzip.open(os.path.join(HERE, 'data/kotm_original', fam[len('kotm/'):], name + '.animation.json.gz')))
    return json.load(open(anim))


def audit(model):
    geo, anim = load(model)
    g = json.load(open(geo))['minecraft:geometry'][0]['bones']
    A = mod_anim(model)['animations']
    names = [b['name'] for b in g]
    low = lambda s: s.lower()
    print('== %s: %d bones' % (model, len(names)))
    for b in g:
        d = 0
        p = b.get('parent')
        while p:
            d += 1
            p = next((x.get('parent') for x in g if x['name'] == p), None)
        if not b['name'].startswith('specialfx'):
            print('  %s%-22s pivot %-22s cubes %d%s' % ('  ' * d, b['name'], [round(x, 1) for x in b['pivot']], len(b.get('cubes', [])), '  ROT' if b.get('rotation') else ''))
    guess = lambda *keys: [n for n in names if any(k in low(n) for k in keys)]
    print('legs:', guess('leg', 'foot', 'thigh'), '\narms/wings:', guess('arm', 'wing', 'hand'), '\nneck/head:', guess('neck', 'head', 'jaw', 'mouth'), '\ntail:', guess('tail'))
    print('already re-rigged:', 'chest' in names, '| the specialfx trail bones:', [n for n in names if n.startswith('specialfx')])
    A = {k.split('.')[-1] if k.startswith('animation.') else k: v for k, v in A.items()}
    orig = [k for k in A if not k.startswith('g_') and not k.endswith('_src') and not k.startswith('zz')]
    print('the mod\'s own clips (KEEP):', [(k, round(float(A[k].get('animation_length', 0)), 1)) for k in orig])
    missing = {}
    for k in orig:
        for b in A[k].get('bones', {}):
            if b not in names:
                missing.setdefault(b, []).append(k)
    print('bones the clips key that the model lacks:', {b: v[:2] for b, v in missing.items()})
    kits = open(os.path.join(HERE, '../src/main/java/com/groid/cinematics/added/beast/BeastKits.java')).read()
    ent = re.sub(r'remaster|^um', '', model.split('/')[-1]).title().replace('_', '').capitalize()
    m = re.search(r'kit\(%sEntity\.class,(.*?)\);\n' % re.escape(ent), kits, re.S)
    print('kit moves it has now:', re.findall(r'move\("([^"]+)", (\w+), "([^"]+)"', m.group(1)) if m else '(none found: check the entity name)')
    return names, orig


def write(model, template, names, orig):
    geo, anim = load(model)
    if 'chest' in names:
        sys.exit('refusing: %s is already re-rigged (its own files must be snapshotted from git before the re-rig)' % model)
    fam, bare = model.rsplit('/', 1) if '/' in model else ('m3h', model)
    ref = os.path.join(HERE, 'refs/rig_src')
    os.makedirs(ref, exist_ok=True)
    for src, dst in ((geo, bare + '.geo.json'), (anim, bare + '.animation.json')):
        if not os.path.exists(os.path.join(ref, dst)):
            if dst.endswith('.animation.json') and fam.startswith('kotm/'):
                import beastrig as br
                json.dump(br.bake_animation_file(mod_anim(model)), open(os.path.join(ref, dst), 'w'), separators=(',', ':'))   # the mod's own clips (Molang baked to keys), not ours
            else:
                open(os.path.join(ref, dst), 'w').write(open(src).read())
            print('snapshot ->', 'tools/refs/rig_src/' + dst)
    t = open(os.path.join(HERE, TEMPLATES[template])).read()
    base = TEMPLATES[template].replace('_anims.py', '')
    cut = t.index('def attacks(')
    end = t.index('GROUPS = ')
    t = t[:cut] + 'def attacks():\n    a = {}\n    # TODO: the additions, in the originals\' style (pp() poses; stand-ups from the source\'s own poses: raw_clip), 2+ signature attacks, a counterweight tail.\n    return a\n\n\n' + t[end:]
    t = t.replace('geo/m3h/', 'geo/%s/' % fam).replace('animations/m3h/', 'animations/%s/' % fam)
    t = re.sub(r"%s\w*remaster" % base, bare, t)
    t = t.replace(base + '_anims.py', bare + '_anims.py')
    keep = [k for k in orig if k not in ('idle', 'walk', 'run')]
    movers = [n for n in names if re.search(r'^(body|neck|head|tail\d*|left\w*|right\w*)$', n) and not n.startswith('specialfx')]
    t = re.sub(r"KEEP = \[.*?\]", 'KEEP = %r' % keep, t, count=1, flags=re.S)
    t = re.sub(r"RETARGET = \[.*?\]", 'RETARGET = %r   # TODO: trim to the bones tools/rerig.py reparents or re-pivots' % movers, t, count=1, flags=re.S)
    t = '#!/usr/bin/env python3\n"""TODO %s: generated by tools/new_beast.py from %s. Fix N/LEGS for this model, delete controls for parts it lacks, retune speed/drop/spine,\nwrite the additions in attacks(), then docs/beasts/BEAST_PLAYBOOK.md "The checklist, as one list"."""\n' % (model, TEMPLATES[template]) + t[t.index('\nimport json'):]
    out = os.path.join(HERE, bare + '_anims.py')
    open(out, 'w').write(t)
    print('wrote', out)
    print('TODO: 1) tools/rerig.py recipe (Geo.carve) 2) fix N / LEGS / WALK in the generator 3) python tools/%s_anims.py --check 4) attacks() 5) gates 6) kit/zones/gait 7) test' % bare)


if __name__ == '__main__':
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    if not args:
        sys.exit(__doc__)
    template = sys.argv[sys.argv.index('--template') + 1] if '--template' in sys.argv else 'arzuros'
    args = [a for a in args if a != template]
    names, orig = audit(args[0])
    if '--write' in sys.argv:
        write(args[0], template, names, orig)
    else:
        print('\ntemplates:', GUIDE)
