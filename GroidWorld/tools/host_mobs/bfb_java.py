"""Block Factory's Bosses' soul skeletons (the Soul Skeleton and the Soul Knight Wither Skeleton that guard Helvar's castle) are
plain Java models (createBodyLayer) with vanilla keyframe animations, shipped only as bytecode. This reads them back out of the
jar with javap:

* model_source(cls) -> the createBodyLayer() Java source (1.17 mojmaps style), which Blockbench's own Java model parser
  (Codecs.modded_entity) turns into a model we can edit and export as GeckoLib geometry;
* animations(cls) -> {name: {'length', 'loop', 'bones': {bone: {'rotation'|'position'|'scale': [(t, (x, y, z), 'linear'|'catmullrom')]}}}}
  in the values the Java code wrote (degrees for rotation, Java posVec units).

A tiny symbolic evaluator walks the bytecode (constants, locals, the handful of builder calls these classes use).
"""
import glob
import math
import os
import re
import subprocess

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))
JAVAP = os.environ.get('JAVAP') or next(iter(glob.glob(r'C:\Program Files\Eclipse Adoptium\jdk-17*\bin\javap.exe')), 'javap')

SRG = {
    'm_171576_': 'getRoot', 'm_171558_': 'create', 'm_171514_': 'texOffs', 'm_171488_': 'addBox', 'm_171599_': 'addOrReplaceChild',
    'm_171419_': 'offset', 'm_171423_': 'offsetAndRotation', 'm_171565_': 'LayerDefinition.create', 'm_171480_': 'mirror',
    'm_171555_': 'mirror', 'm_232275_': 'withLength', 'm_232274_': 'looping', 'm_232279_': 'addAnimation', 'm_232282_': 'build',
    'm_253186_': 'degreeVec', 'm_253126_': 'posVec', 'm_253004_': 'scaleVec',
    'f_232250_': 'POSITION', 'f_232251_': 'ROTATION', 'f_232252_': 'SCALE', 'f_232229_': 'linear', 'f_232230_': 'catmullrom',
}


MC_JAR = os.path.expanduser('~/.gradle/caches/forge_gradle/minecraft_user_repo/net/minecraftforge/forge/1.20.1-47.4.10_mapped_official_1.20.1/'
                            'forge-1.20.1-47.4.10_mapped_official_1.20.1.jar')


def javap(cls, jar=None):
    jar = jar or (MC_JAR if cls.startswith('net.minecraft.') else glob.glob(os.path.join(ROOT, '..', 'libs', 'block_factorys_bosses-*.jar'))[0])
    return subprocess.run([JAVAP, '-c', '-p', '-cp', jar, cls], capture_output=True, text=True, check=True).stdout


def method(code, header):
    lines = code.splitlines()
    start = next(i for i, l in enumerate(lines) if header in l)
    out = []
    for l in lines[start + 2:]:
        if not l.strip() or not re.match(r'\s+\d+:', l):
            break
        out.append(l)
    return out


INS = re.compile(r'\s+\d+:\s+(\w+)\s*([^/]*?)\s*(?://\s*(.*))?$')


def ops(lines):
    for l in lines:
        m = INS.match(l)
        if m:
            yield m.group(1), m.group(2).strip(), (m.group(3) or '').strip()


def const(comment):
    kind, _, val = comment.partition(' ')
    if kind == 'String':
        return val
    if kind in ('float', 'double'):
        return float(val.rstrip('fd'))
    if kind in ('int', 'long'):
        return int(val.rstrip('l'))
    raise ValueError(comment)


def member(comment):
    """'Method a/b/C.m_1_:(FF)V' -> ('C', 'name', argcount)."""
    ref = comment.split(' ', 1)[1]
    owner_name, _, desc = ref.partition(':')
    owner, _, name = owner_name.rpartition('.')
    args = re.findall(r'\[*(?:L[^;]+;|[ZBCSIFJD])', desc[1:desc.index(')')]) if desc.startswith('(') else []
    return owner.split('/')[-1], SRG.get(name, name), len(args)


def F(v):
    return ('%sF' % repr(float(v))).replace('.0F', '.0F')


# ---------------------------------------------------------------- the model

def model_source(cls, header='createBodyLayer()', params=None):
    code = javap(cls)
    st, loc, out = [], dict(params or {}), []
    names = {}
    for op, arg, com in ops(method(code, header)):
        if op in ('ldc', 'ldc_w', 'ldc2_w'):
            st.append(const(com))
        elif op.startswith('fconst_'):
            st.append(float(op[-1]))
        elif op.startswith('iconst_'):
            st.append(-1 if op.endswith('m1') else int(op[-1]))
        elif op in ('bipush', 'sipush'):
            st.append(int(arg))
        elif op == 'new':
            st.append(('new', com.split('/')[-1]))
        elif op == 'dup':
            st.append(st[-1])
        elif op.startswith('astore'):
            loc[int(arg) if arg else int(op[-1])] = st.pop()
        elif op.startswith('aload'):
            st.append(loc[int(arg) if arg else int(op[-1])])
        elif op == 'invokespecial':
            owner, name, n = member(com)
            args = [st.pop() for _ in range(n)][::-1]
            st.pop()
            obj = st.pop()
            if owner == 'CubeDeformation':
                st.append('new CubeDeformation(%s)' % ', '.join(F(a) for a in args))
            elif owner == 'MeshDefinition':
                st.append('meshdefinition')
        elif op in ('invokestatic', 'invokevirtual'):
            owner, name, n = member(com)
            args = [st.pop() for _ in range(n)][::-1]
            this = st.pop() if op == 'invokevirtual' else None
            if name == 'getRoot':
                st.append('partdefinition')
            elif name == 'create' and owner == 'CubeListBuilder':
                st.append('CubeListBuilder.create()')
            elif name == 'texOffs':
                st.append('%s.texOffs(%d, %d)' % (this, args[0], args[1]))
            elif name == 'addBox':
                a = [F(x) if isinstance(x, float) else ('true' if x == 1 else 'false') if isinstance(x, int) else x for x in args]
                st.append('%s.addBox(%s)' % (this, ', '.join(a)))
            elif name == 'mirror':
                st.append('%s.mirror(%s)' % (this, '' if not args else 'true' if args[0] else 'false'))
            elif name == 'offset':
                st.append('PartPose.offset(%s)' % ', '.join(F(a) for a in args))
            elif name == 'rotation' and owner == 'PartPose':
                st.append('PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, %s)' % ', '.join(F(a) for a in args))
            elif name == 'getChild':
                st.append(re.sub(r'\W', '_', args[0]))
            elif name == 'offsetAndRotation':
                st.append('PartPose.offsetAndRotation(%s)' % ', '.join(F(a) for a in args))
            elif name == 'addOrReplaceChild':
                var = re.sub(r'\W', '_', args[0])
                out.append('\t\tPartDefinition %s = %s.addOrReplaceChild("%s", %s, %s);' % (var, this, args[0], args[1], args[2]))
                names[var] = args[0]
                st.append(var)
            elif name == 'extend' and owner == 'CubeDeformation':
                base = float(re.search(r'\(([-\d.]+)F', this).group(1)) if isinstance(this, str) and 'CubeDeformation(' in this else 0.0
                st.append('new CubeDeformation(%s)' % F(base + float(args[0])))
            elif name == 'LayerDefinition.create':
                out.append('\t\treturn LayerDefinition.create(meshdefinition, %d, %d);' % (args[1], args[2]))
                st.append(None)
            else:
                raise ValueError('unhandled ' + com)
        elif op == 'getstatic':
            owner, name, _ = member(com)
            st.append({'f_171404_': 'PartPose.ZERO', 'f_171458_': 'CubeDeformation.NONE'}.get(com.split('.')[-1].split(':')[0], owner + '.' + name))
        elif op == 'checkcast':
            pass
        elif op in ('areturn', 'pop'):
            if st:
                st.pop()
        else:
            raise ValueError('unhandled op %s %s %s' % (op, arg, com))
    head = ('public class %s<T extends Entity> extends EntityModel<T> {\n\tpublic static LayerDefinition createBodyLayer() {\n'
            '\t\tMeshDefinition meshdefinition = new MeshDefinition();\n\t\tPartDefinition partdefinition = meshdefinition.getRoot();\n\n'
            % cls.split('.')[-1])
    return head + '\n'.join(out) + '\n\t}\n}\n'


# ---------------------------------------------------------------- the animations

def animations(cls):
    code = javap(cls)
    fields = re.findall(r'public static final \S+AnimationDefinition (\w+);', code)
    st, out, done = [], {}, []
    cur = None
    for op, arg, com in ops(method(code, 'static {};')):
        if op in ('ldc', 'ldc_w', 'ldc2_w'):
            st.append(const(com))
        elif op.startswith('fconst_'):
            st.append(float(op[-1]))
        elif op.startswith('iconst_'):
            st.append(-1 if op.endswith('m1') else int(op[-1]))
        elif op in ('bipush', 'sipush'):
            st.append(int(arg))
        elif op == 'new':
            st.append(['new', com.split('/')[-1]])
        elif op == 'dup':
            st.append(st[-1])
        elif op == 'anewarray':
            n = st.pop()
            st.append([None] * n)
        elif op == 'aastore':
            v = st.pop()
            i = st.pop()
            a = st.pop()
            a[i] = v
        elif op == 'getstatic':
            st.append(SRG.get(com.split('.')[-1].split(':')[0], com))
        elif op == 'invokespecial':
            owner, name, n = member(com)
            args = [st.pop() for _ in range(n)][::-1]
            obj = st.pop()                       # the receiver; its dup stays on the stack, filled in place
            if owner == 'Keyframe':
                obj[:] = ['kf', args[0], args[1], args[2]]
            elif owner == 'AnimationChannel':
                obj[:] = ['ch', args[0], args[1]]
        elif op in ('invokestatic', 'invokevirtual'):
            owner, name, n = member(com)
            args = [st.pop() for _ in range(n)][::-1]
            this = st.pop() if op == 'invokevirtual' else None
            if name in ('degreeVec', 'posVec', 'scaleVec'):
                st.append((name, tuple(args)))
            elif name == 'withLength':
                cur = {'length': args[0], 'loop': False, 'bones': {}}
                st.append(cur)
            elif name == 'looping':
                this['loop'] = True
                st.append(this)
            elif name == 'addAnimation':
                bone, ch = args
                target = {'ROTATION': 'rotation', 'POSITION': 'position', 'SCALE': 'scale'}[ch[1]]
                keys = [(kf[1], kf[2][1], kf[3]) for kf in ch[2]]
                this['bones'].setdefault(bone, {})[target] = keys
                st.append(this)
            elif name == 'build':
                st.append(this)
            else:
                raise ValueError('unhandled ' + com)
        elif op == 'putstatic':
            out[com.split('.')[-1].split(':')[0].split()[-1]] = st.pop()
        elif op in ('return',):
            break
        else:
            raise ValueError('unhandled op %s %s %s' % (op, arg, com))
    return {k.lower(): v for k, v in out.items()}


if __name__ == '__main__':
    import json
    import sys
    base = 'net.unusual.block_factorys_bosses.client.'
    for n in sys.argv[1:] or ['soul_skeleton', 'soul_knight_wither_skeleton']:
        print(model_source(base + 'model.Model' + n))
        a = animations(base + 'animation.' + n + 'Animation')
        print({k: (v['length'], v['loop'], {b: list(c) for b, c in v['bones'].items()}) for k, v in a.items()})


# ---------------------------------------------------------------- to GeckoLib (Bedrock) geometry and animations

def to_geo(cls, ident, header='createBodyLayer()', params=None, tex=None):
    """The Java model as a Bedrock/GeckoLib geo: x is kept, y = 24 - y (Java's y runs down), z is kept; rotations keep their
    degrees and signs (Blockbench's own Java parser and Bedrock codec compose to exactly this)."""
    src = model_source(cls, header, params)
    m = re.search(r'LayerDefinition.create\(meshdefinition, (\d+), (\d+)\)', src)
    tw, th = map(int, m.groups()) if m else tex
    bones, abs_ = [], {'partdefinition': (0.0, 0.0, 0.0)}
    for line in src.splitlines():
        m = re.match(r'\s*PartDefinition (\w+) = (\w+)\.addOrReplaceChild\("([^"]+)", (.*), (PartPose\.\w+\((.*?)\)|PartPose\.ZERO)\);$', line)
        if not m:
            continue
        var, parent, name, cubes, pose = m.group(1), m.group(2), m.group(3), m.group(4), m.group(6)
        nums = [float(x.rstrip('F')) for x in pose.split(', ')] if pose else [0, 0, 0]
        off, rot = nums[:3], (nums[3:] + [0, 0, 0])[:3]
        P = tuple(a + b for a, b in zip(abs_[parent], off))
        abs_[var] = P
        b = {'name': name, 'pivot': [round(P[0], 4), round(24 - P[1], 4), round(P[2], 4)]}
        if parent != 'partdefinition':
            b['parent'] = next(x['name'] for x in bones if x['_var'] == parent)
        if any(rot):
            b['rotation'] = [round(math.degrees(r), 4) for r in rot]
        cl = []
        uv = (0, 0)
        mirror = False
        for call in re.findall(r'\.(texOffs|addBox|mirror)\(([^()]*(?:\([^()]*\))?[^()]*)\)', cubes):
            kind, args = call
            if kind == 'texOffs':
                uv = tuple(int(x) for x in args.split(', '))
            elif kind == 'mirror':
                mirror = args.strip() != 'false'
            else:
                g = re.search(r'new CubeDeformation\(([-\d.]+)F', args)
                v = [float(x.rstrip('F')) for x in args.split(', ')[:6]]
                c = {'origin': [round(P[0] + v[0], 4), round(24 - (P[1] + v[1] + v[4]), 4), round(P[2] + v[2], 4)],
                     'size': [v[3], v[4], v[5]], 'uv': list(uv)}
                if g and float(g.group(1)):
                    c['inflate'] = float(g.group(1))
                if mirror:
                    c['mirror'] = True
                cl.append(c)
        if cl:
            b['cubes'] = cl
        b['_var'] = var
        bones.append(b)
    for b in bones:
        del b['_var']
    return {'format_version': '1.12.0', 'minecraft:geometry': [{'description': {
        'identifier': 'geometry.' + ident, 'texture_width': tw, 'texture_height': th,
        'visible_bounds_width': 4, 'visible_bounds_height': 4, 'visible_bounds_offset': [0, 1.5, 0]}, 'bones': bones}]}


def to_anims(cls, ident, rename=None):
    """The vanilla AnimationDefinitions as a GeckoLib animation file (values as the Java code wrote them)."""
    out = {}
    for name, a in animations(cls).items():
        name = (rename or {}).get(name, name)
        bones = {}
        for bone, chans in a['bones'].items():
            bb = {}
            for ch, keys in chans.items():
                frames = {}
                for t, v, interp in keys:
                    k = {'vector': [round(x, 4) for x in v]}
                    if interp == 'catmullrom':
                        k['lerp_mode'] = 'catmullrom'
                    frames['%g' % round(t, 4)] = k
                bb[ch] = frames
            bones[bone] = bb
        out['animation.%s.%s' % (ident, name)] = {'loop': True if a['loop'] else 'hold_on_last_frame', 'animation_length': a['length'], 'bones': bones}
    return out
