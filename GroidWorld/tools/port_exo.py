#!/usr/bin/env python3
"""Ports Exo Mech 1.6.0 (modid exo_mech, All Rights Reserved; used on the owner's instruction for the private pack, 2026-11-14) into
com.groid.cinematics.added.exomech: the Exo Mechs (XF-09 Ares, XS-01 Artemis and XS-03 Apollo, XM-05 Thanatos) as one memory: their own rigs
(.bbmodel, read at run time), AI, projectiles, effects, boss bar, Draedon's hologram.

  java -jar cfr-0.1.1.jar exo_mech-1.6.0.jar --outputdir <out>/src   (net.fabricmc:cfr from the Gradle cache: FernFlower loses the generics)
  python tools/srg_to_moj.py --apply <out>/src
  python tools/port_exo.py <out>/src [--clean]             code
  python tools/port_exo.py <unzipped jar> --assets         assets/exo_mech/ as it is (the rigs read their own paths), less the music

Resources keep the exo_mech namespace (the rigs load /assets/exo_mech/models/native/*.bbmodel by path); registries move to groidcinematics:exo_<id>.
GeneratedMod is ours (HAND): the registries, its configs, no items (the relay's item, the music disc), no creative tab.
Cut in the copied code (GROID): every chat and action-bar line, Draedon's dialogue, the arrival words, the hit numbers, the boss HUD's name and figures,
the battle music, the model credits and entry notices at login. No text tells the player what to do.
"""
import os, re, shutil, sys, json

HERE = os.path.dirname(os.path.abspath(__file__))
OLD, NEW = 'cn.blockforge.generated.modid2324exomechi', 'com.groid.cinematics.added.exomech'
JAVA = os.path.join(HERE, '..', 'src', 'main', 'java', *NEW.split('.'))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources')
HAND = {'GeneratedMod.java', 'ExoBoot.java'}

RET = lambda sig: (r'(%s[^{]*\{)' % sig, r'\1\n      if (true) return;   // GROID: no text on screen')
PATCH = {
    'client/DraedonDialogue.java': [RET(r'public static void render\(RenderGuiEvent\.Post event\)'), RET(r'public static void accept\(SelectionNetwork\.Dialogue message\)')],
    'client/HitFeedback.java': [RET(r'public static void render\(RenderGuiEvent\.Post event\)')],
    'client/ArrivalTypography.java': [RET(r'static void render\(GuiGraphics g, Font font, float age\)')],
    'client/ClientEvents.java': [RET(r'public static void modelCredits\(ClientPlayerNetworkEvent\.LoggingIn event\)'),
                                 RET(r'public static void showEntryNotices\(TickEvent\.ClientTickEvent event\)')],
    'MechEntity.java': [(r'(public void abort\(\) \{\n\s*MechEntity l = this\.leader\(\);\n\s*if \(l != null && l != this\) \{\n\s*l\.abort\(\);\n\s*return;\n\s*\})',
                         r'\1\n        ExoBoot.ended(this, this.victoryDialogueSent || this.phase() == 8);   // GROID: tell the Memory Hall whether this was a win')],
    'client/MechBossHud.java': [(r'\n\s*g\.drawString\(mc\.font, \(Component\)title, 0, 0, -2497831, false\);', '   // GROID: no name'),
                                (r'\n\s*g\.drawString\(mc\.font, hp, 0, 0, -1776683, false\);', '   // GROID: no figures')],
    'client/EncounterPresentation.java': [(r'\n(\s*)if \(play\) \{\n\s*mc\.getMusicManager\(\)\.stopPlaying\(\);', r'\n\1if (false /* GROID: no music in a memory */) {\n\1   mc.getMusicManager().stopPlaying();')],
}
NOCHAT = (r'\n\s*\w+\.displayClientMessage\((?:\(Component\))?Component\.translatable\([^;]*\);', '')


def split_init(s):
    """FernFlower's split constructor ('A.B v = new A.B; ... v.<init>(a, b);'), dotted type names too: declare it, construct it where <init> was."""
    for t, v in set(re.findall(r'([\w.]+) (\w+) = new \1;', s)):
        s = s.replace('%s %s = new %s;' % (t, v, t), '%s %s;' % (t, v))
        s = s.replace('%s.<init>(' % v, '%s = new %s(' % (v, t))
    return s


def cfr(s, enums):
    """CFR's habits javac rejects: '(Object)' casts on generic arguments (entityData.set(X, (Object)v)), qualified enum case labels."""
    s = re.sub(r'\(Object\)(?!null\b)', '', s)
    if enums:
        e = '|'.join(sorted(enums))
        s = re.sub(r'(?m)^(\s*case )(.*?)(->|:)', lambda m: m.group(1) + re.sub(r'\b(?:\w+\.)*(?:%s)\.([A-Z_][A-Z0-9_]*)\b' % e, r'\1', m.group(2)) + m.group(3), s)
    return s


def L(old, new):
    """A literal (old, new) patch: every one must hit."""
    return (re.escape(old), lambda m: new)


ACCEPT = """        for (FarViewNetwork.Snapshot snapshot : frame.entities()) {   // GROID: by hand (CFR lost the switch's assignment; FernFlower's logic)
            RECEIVED.add(snapshot.id());
            Proxy proxy = PROXIES.get(snapshot.id());
            boolean fresh = proxy == null || !proxy.entity.getUUID().equals(snapshot.uuid());
            if (fresh) {
                Entity made = switch (snapshot.kind()) {
                    case 0 -> GeneratedMod.MECH.get().create(level);
                    case 1 -> GeneratedMod.PROJECTILE.get().create(level);
                    default -> GeneratedMod.EFFECT.get().create(level);
                };
                if (made == null) continue;
                made.setId(snapshot.id());
                made.setUUID(snapshot.uuid());
                made.moveTo(snapshot.x(), snapshot.y(), snapshot.z(), snapshot.yaw(), snapshot.pitch());
                made.setOldPosAndRot();
                proxy = new Proxy(made);
                PROXIES.put(snapshot.id(), proxy);
            }
            final Entity entity = proxy.entity;
            if (entity instanceof MechEntity mech) {
                mech.applyFarViewMetadata(snapshot.arena(), snapshot.maximum());
            }
            HashSet<Integer> current = new HashSet<Integer>();
            ArrayList<SynchedEntityData.DataValue<?>> values = new ArrayList<>(snapshot.data());
            for (SynchedEntityData.DataValue<?> value : snapshot.data()) {
                current.add(value.id());
                proxy.defaults.computeIfAbsent(value.id(), id -> FarViewClient.initial(entity, value));
            }
            for (int id2 : proxy.previous) {
                if (!current.contains(id2)) values.add(proxy.defaults.get(id2));
            }
            entity.getEntityData().assignValues(values);
            proxy.previous = current;
            proxy.updated = clock;
            if (fresh) {
                entity.tick();
                entity.setOldPosAndRot();
                if (entity instanceof MechEntity mech) {
                    for (MechPart part : mech.getParts()) part.setOldPosAndRot();
                }
                continue;
            }
            entity.lerpTo(snapshot.x(), snapshot.y(), snapshot.z(), snapshot.yaw(), snapshot.pitch(), 2, false);
        }
"""

IMPACT = """        Projectile projectile = event.getProjectile();   // GROID: by hand (CFR reused one slot for the projectile and the hit)
        if (!(projectile instanceof ThrownPotion potion) || potion.level().isClientSide || !(event.getRayTraceResult() instanceof EntityHitResult hit)) {
            return;
        }
        Entity entity = hit.getEntity();
        MechEntity mech = entity instanceof MechPart part ? (MechEntity)part.getParent() : (entity instanceof MechEntity m ? m : null);
"""

CFRFIX = {   # CFR's slips javac rejects, each checked against FernFlower's reading of the same method
    'MechEntity.java': [
        (r'LivingEntity living;\n\s*ServerLevel server;\n\s*Level level;\n(\s*)UUID id = this\.getCombatOwnerUUID\(\);\n\s*return [^\n]*;',
         lambda m: m.group(1) + 'UUID id = this.getCombatOwnerUUID();\n' + m.group(1) + 'return id != null && this.level() instanceof ServerLevel server && server.getEntity(id) instanceof LivingEntity living ? living : null;'),
        L('        double x = 0.0;\n        if (this.variant() == 0 && WrathArmRules.cannon(channel) >= 0) {', '        Vec3 q;\n        double x = 0.0;\n        if (this.variant() == 0 && WrathArmRules.cannon(channel) >= 0) {'),
        L('return new ArrayList<ServerPlayer>(controller.players(combatOnly));', 'return new ArrayList<LivingEntity>(controller.players(combatOnly));'),
        L('ArrayList<ServerPlayer> combatants = this.targets(true);', 'List<LivingEntity> combatants = this.targets(true);'),
        L('ArrayList<ServerPlayer> candidates = this.hasCustomTargets() ? combatants : (combatants.isEmpty() ? new ArrayList<ServerPlayer>(spectators) : combatants);',
          'List<LivingEntity> candidates = this.hasCustomTargets() ? combatants : (combatants.isEmpty() ? new ArrayList<LivingEntity>(spectators) : combatants);'),
        L('for (Object mech : group) {', 'for (MechEntity mech : group) {'),
        L('MechEntity body = index >= 0 ? this.parts[index] : this;', 'Entity body = index >= 0 ? this.parts[index] : this;'),
        (r'List<Object> group;\n(\s*)MechEntity controller;\n((?:.*\n){1,4}?)\s*if \(!VictoryRewardRules\.shouldDrop\(controller != null, controller != null && controller\.paid, \(group = \(controller = this\.leader\(\)\) == null \? List\.of\(\) : controller\.team\(\)\)\.size\(\),',
         lambda m: m.group(2).rstrip('\n').lstrip('\n') + '\n' + m.group(1) + 'MechEntity controller = this.leader();\n' + m.group(1) + 'List<MechEntity> group = controller == null ? List.of() : controller.team();\n'
                   + m.group(1) + 'if (!VictoryRewardRules.shouldDrop(controller != null, controller != null && controller.paid, group.size(),'),
        (r'int n = index;\n\s*this\.segmentChargeTicks\[n\] = this\.segmentChargeTicks\[n\] \+ 1;', lambda m: 'charge = this.segmentChargeTicks[index]++;'),
        L('TicketType.create((String)"starmech_battle", Comparator.naturalOrder(), (int)80)', 'TicketType.create("starmech_battle", Comparator.<UUID>naturalOrder(), 80)'),
    ],
    'MechPart.java': [L('super((Entity)parent);', 'super(parent);')],
    'NativeModelBindings.java': [L('Vector3f[] point = new AABB(', 'AABB point = new AABB(')],
    'FarViewNetwork.java': [L('ArrayList<SynchedEntityData.DataValue> values = new ArrayList<SynchedEntityData.DataValue>(count);',
                              'ArrayList<SynchedEntityData.DataValue<?>> values = new ArrayList<SynchedEntityData.DataValue<?>>(count);')],
    'MechEffectBridge.java': [(r'        MechEntity mech;\n        ThrownPotion potion;\n        Projectile projectile;\n(?:.*\n)*?(?=        if \(mech == null \|\| !mech\.isAlive\(\)\))', lambda m: IMPACT)],
    'client/NativeModelRenderer.java': [L('for (NativeGeometry.Face face : (List)entry.getValue())', 'for (NativeGeometry.Face face : (List<NativeGeometry.Face>)entry.getValue())')],
    'client/FarViewClient.java': [
        L('Object original = entity.getEntityData()', 'T original = entity.getEntityData()'),
        L('return new SynchedEntityData.DataValue(value.id()', 'return new SynchedEntityData.DataValue<T>(value.id()'),
        (r'        for \(FarViewNetwork\.Snapshot snapshot : frame\.entities\(\)\) \{\n(?:.*\n)*?            entity\.lerpTo\([^\n]*\n        \}\n', lambda m: ACCEPT),
        (r'\n    private static /\* synthetic \*/ [^\n]*lambda\$accept\$0\([^\n]*\{\n[^\n]*\n    \}\n', lambda m: ''),   # the old loop's lambda: javac makes its own of that name
        L('ArrayList ordered = new ArrayList(draw.values());', 'ArrayList<Entity> ordered = new ArrayList<Entity>(draw.values());'),
        L('ordered.sort(Comparator.comparingDouble(e -> ', 'ordered.sort(Comparator.<Entity>comparingDouble(e -> '),
    ],
}


def generic(s):
    """CFR's raw locals and its 'v0' stack slot, wherever they turn up."""
    s = re.sub(r'for \(([\w.]+) (\w+) : new ArrayList\(', r'for (\1 \2 : new ArrayList<\1>(', s)
    s = re.sub(r'\bList (\w+) = (\w+)\.level\.getEntitiesOfClass\((\w+)\.class', r'List<\3> \1 = \2.level.getEntitiesOfClass(\3.class', s)
    s = re.sub(r'\blevel = (\w+)\.getEntity\(([^;\n]*)\);\n(\s*)if \(!\(level instanceof (\w+)\)\) return null;\n(.*?)\(\4\)level;',
               r'Entity _ent = \1.getEntity(\2);\n\3if (!(_ent instanceof \4)) return null;\n\5(\4)_ent;', s)
    def ternary(m):   # 'T fake = c ? a : (real = b);' is 'real = c ? a : b;' (the fake is never read); the '(real = b)' must close the line
        body, real = m.group(2), m.group(3)
        depth, rest = 1, m.group(4)
        for i, ch in enumerate(rest):
            depth += {'(': 1, ')': -1}.get(ch, 0)
            if depth == 0:
                break
        opens = []   # the body's unclosed parens: each must be a ternary branch's grouping ('? (' or ': ('), as must '(real ='
        for j, ch in enumerate(body):
            if ch == '(':
                opens.append(j)
            elif ch == ')' and opens:
                opens.pop()
        branch = lambda j: body[max(0, j - 2):j] in ('? ', ': ')
        if (depth or not re.fullmatch(r'\)*;', rest[i + 1:]) or not branch(len(body)) or not all(branch(j) for j in opens)
                or not re.search(r'\b[\w.<>]+ %s;' % real.split('.')[-1], s)):
            return m.group(0)
        return m.group(1) + real + ' = ' + body + rest[:i] + rest[i + 1:]
    s = re.sub(r'(?m)^(\s*)[\w.<>]+ \w+ = ([^\n]*\? [^\n]*?)\(((?:this\.)?\w+) = ([^\n]*)$', ternary, s)
    names = set(re.findall(r'\bv0 = (\w+) = ', s))
    if len(names) == 1:
        n = names.pop()
        s = re.sub(r'\bv0 = (?:%s = )?' % n, n + ' = ', s)
    return s


def code(root, clean):
    if clean and os.path.isdir(JAVA):
        for dp, _, fs in os.walk(JAVA):
            for f in fs:
                if os.path.relpath(os.path.join(dp, f), JAVA) not in HAND:
                    os.remove(os.path.join(dp, f))
    src = os.path.join(root, *OLD.split('.'))
    enums = {m for dp, _, fs in os.walk(src) for f in fs if f.endswith('.java')
             for m in re.findall(r'\benum (\w+)', open(os.path.join(dp, f), encoding='utf-8').read())}
    n = 0
    for dp, _, fs in os.walk(src):
        for f in fs:
            rel = os.path.relpath(os.path.join(dp, f), src).replace(os.sep, '/')
            if not f.endswith('.java') or rel in HAND:
                continue
            s = open(os.path.join(dp, f), encoding='utf-8').read().replace(OLD, NEW)
            s = re.sub(r'modid\s*=\s*"exo_mech"', 'modid="groidcinematics"', s)   # its event subscribers load with Groid World
            s = re.sub(NOCHAT[0], NOCHAT[1], s)
            s = s.replace('.orElse((Object)null)', '.orElse(null)')
            s = split_init(s)
            s = re.sub(r'\bvoid (var\d+_\d+);', r'int \1 = 0;', s)   # CFR's untyped loop counter (NativeModelBindings' emitters)
            s = generic(cfr(s, enums))
            for a, b in CFRFIX.get(rel, ()):
                s2 = re.sub(a, b, s, count=1)
                if s2 == s:
                    raise SystemExit('cfr fix missed: %s %s' % (rel, a[:80]))
                s = s2
            for a, b in PATCH.get(rel, ()):
                s2 = re.sub(a, b, s, count=1)
                if s2 == s:
                    raise SystemExit('patch missed: %s %s' % (rel, a))
                s = s2
            out = os.path.join(JAVA, rel)
            os.makedirs(os.path.dirname(out), exist_ok=True)
            open(out, 'w', encoding='utf-8').write(s)
            n += 1
    print(n, 'classes ->', os.path.normpath(JAVA))


def assets(root):
    a = os.path.join(root, 'assets', 'exo_mech')
    dst = os.path.join(RES, 'assets', 'exo_mech')
    if os.path.isdir(dst):
        shutil.rmtree(dst)
    shutil.copytree(a, dst, ignore=shutil.ignore_patterns('exo_battle.ogg', 'lang', '*_phase2.bbmodel', '*_thruster.bbmodel'))   # the twins' unused rigs
    sj = json.load(open(os.path.join(dst, 'sounds.json'), encoding='utf-8'))
    sj.pop('exo_battle', None)
    for v in sj.values():
        v.pop('subtitle', None)
    json.dump(sj, open(os.path.join(dst, 'sounds.json'), 'w'), indent=2)
    for sub in ('models/item', 'textures/item', 'blockstates', 'models/block', 'textures/block'):
        p = os.path.join(dst, sub)
        if os.path.isdir(p):
            shutil.rmtree(p)
    total = sum(os.path.getsize(os.path.join(d, f)) for d, _, fs in os.walk(dst) for f in fs)
    print('assets/exo_mech: %.1f MB' % (total / 1e6))


if __name__ == '__main__':
    if '--assets' in sys.argv:
        assets(sys.argv[1])
    else:
        code(sys.argv[1], '--clean' in sys.argv)
