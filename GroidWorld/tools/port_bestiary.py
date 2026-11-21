#!/usr/bin/env python3
"""Ports Vaskar's Bestiary's lair bosses (bestiary 0.3.1 by Jonas Hoelscher, All Rights Reserved; used on the owner's instruction for the private pack,
2026-11-14) into com.groid.cinematics.added.bestiary: Skarrn, the Sand Maw, the Deep Mother, the Ember Heart, the Ice Colossus and the Trap Crown as memory
bosses, with their own AI, models, animations, effects and sounds, and the NeoForge shim the mod runs on (neo/).

  java -jar cfr-0.1.1.jar vaskars-bestiary-forge-1.20.1-0.3.1.jar --outputdir <out>/src     (net.fabricmc:cfr from the Gradle cache)
  python tools/srg_to_moj.py --apply <out>/src
  java -jar forgeflower.jar <the jar's dev/ classes> <out>/ff; unzip it into <out>/ffsrc; python tools/srg_to_moj.py --apply <out>/ffsrc
  python tools/port_bestiary.py <out>/src [--clean] [--ff <out>/ffsrc]   code: the bosses' closure (ROOTS, stopping at STOP), renamed and patched;
                                                                          FF_FILES are taken from FernFlower where CFR mangled them
  python tools/port_bestiary.py <unzipped jar> --assets      assets/bestiary/ (the models, textures, sounds read by path) less what is cut

Registries move to groidcinematics:bs_<name> (one patch in the shim's DeferredRegister); resources keep the bestiary namespace, but blockstates and particle
definitions, which the game looks up by registry name, go to assets/groidcinematics/{blockstates,particles}/bs_<name>.json.
By hand (HAND, kept by --clean): the Beasts hub (only the six bosses, their projectiles and effects; no items, spawn eggs, discs, spawning, dens), SkarrnMod
(Skarrn's types, no items), BossTalk (an empty stand-in: no boss speaks), BsBoot (the shim's ForgeMain and ForgeClient, trimmed), client/BsClient.
Cut: items and the creative tab, the bestiary book and its tracker, every other creature, world generation and lairs, the Ledger of dens (one boss per
world: a memory boss is not in the world), boss talk and its screen, boss music, the intro, Discord and community screens, the telemetry (opt-in HTTP
statistics), the "<boss> defeated" title. No text tells the player anything.
"""
import json, os, re, shutil, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from port_exo import split_init, cfr, generic, L   # the CFR fixes the Exo port needed

HERE = os.path.dirname(os.path.abspath(__file__))
OLD, NEW = 'dev.jonas.skarrn', 'com.groid.cinematics.added.bestiary'
JAVA = os.path.join(HERE, '..', 'src', 'main', 'java', *NEW.split('.'))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources')
HAND = {'beasts/Beasts.java', 'SkarrnMod.java', 'beasts/BossTalk.java', 'BsBoot.java', 'beasts/client/BsClient.java'}

ROOTS = ['beasts.IceColossus', 'beasts.TrapCrown', 'beasts.SandMaw', 'beasts.EmberHeart', 'beasts.DeepMother', 'entity.SkarrnEntity', 'beasts.StormStrikes',
         'beasts.client.IceColossusRenderer', 'beasts.client.TrapCrownRenderer', 'beasts.client.SandMawRenderer', 'beasts.client.EmberHeartRenderer',
         'beasts.client.DeepMotherRenderer', 'beasts.client.DeepArmRenderer', 'beasts.client.MeteorRenderer', 'beasts.client.AcidBlobRenderer',
         'beasts.client.AcidSplatRenderer', 'beasts.client.BeastCorpseRenderer', 'beasts.client.IceShardRenderer', 'beasts.client.BeastParticle',
         'beasts.client.Chunks', 'beasts.client.Bolts', 'beasts.client.SkyFire', 'beasts.client.Wards', 'beasts.client.Telegraphs', 'beasts.client.ColossusFog',
         'beasts.client.RotmireFog', 'beasts.client.Shake', 'beasts.client.InkOverlay', 'client.render.SkarrnRenderer', 'client.render.LightningSpearRenderer',
         'client.render.SkarrnCorpseRenderer', 'client.fx.FxManager', 'ability.client.PowerBlockRenderer', 'neo.Bus', 'neo.ClientPlayer', 'neo.Server',
         'neo.neoforge.network.event.RegisterPayloadHandlersEvent', 'neo.neoforge.client.event.RegisterGuiLayersEvent',
         'neo.neoforge.client.event.RenderLevelStageEvent', 'neo.neoforge.client.event.ClientTickEvent', 'neo.neoforge.event.tick.ServerTickEvent',
         'neo.neoforge.event.tick.LevelTickEvent', 'neo.neoforge.event.tick.PlayerTickEvent', 'neo.neoforge.event.entity.living.LivingIncomingDamageEvent',
         'neo.neoforge.event.entity.living.LivingDamageEvent', 'neo.neoforge.client.gui.VanillaGuiLayers']
STOP = {'beasts.Beasts', 'SkarrnMod', 'telemetry.SkarrnTelemetry', 'telemetry.Telemetry', 'beasts.BossTalk', 'client.BossMusic', 'beasts.client.BossMusic',
        'beasts.client.BossTalkScreen', 'beasts.client.BeastsClient', 'client.SkarrnClient', 'ability.Abilities'}

FF_FILES = {'beasts/SandMaw.java'}   # CFR could not structure its tick
GUT = lambda *names: [(r'(\n([ \t]+)(?:(?:public|private|protected|static|final) )*void %s\([^)]*\) \{)' % n, r'\1\n\2    if (true) return;   // GROID: cut') for n in names]
PATCH = {   # GROID: (regex, replacement) per copied file; every one must hit
    'SkarrnConfig.java': GUT('statistics') + [L('Telemetry.allowed()', 'false'), (r'\n\s*Telemetry\.choose\([^;]*\);', lambda m: '')],
    'entity/SkarrnCorpseEntity.java': [(r'ItemEntity drop = new ItemEntity\([^;]*SkarrnMod\.LIGHTNING_ANTLER[^;]*;', lambda m: 'ItemEntity drop = null;   // GROID: no items')],
    # the shim's generics, which CFR could not carry
    'neo/Bus.java': [L('private synchronized void add(Class<Object> type, EventPriority priority, boolean receiveCanceled, Consumer<Object> listener)',
                       'private synchronized void add(Class type, EventPriority priority, boolean receiveCanceled, Consumer listener)'),
                     L('bus.addListener(priority, receiveCanceled, type, listener);', 'bus.addListener(priority, receiveCanceled, (Class) type, (Consumer) listener);')],
    'neo/neoforge/registries/NeoForgeRegistries.java': [L('ATTACHMENT_TYPES = ATTACHMENT_TYPES;', 'ATTACHMENT_TYPES = NeoForgeRegistries.ATTACHMENT_TYPES;')],
    'neo/neoforge/registries/DeferredHolder.java': [L('Holder h = (Holder)o;', 'Holder<?> h = (Holder<?>)o;')],
    'neo/neoforge/common/Tags.java': [(r'import net\.minecraftforge\.common\.Tags;\n', lambda m: ''), (r'= Tags\.', lambda m: '= net.minecraftforge.common.Tags.')],
    'neo/neoforge/network/PacketDistributor.java': [(r'import net\.minecraftforge\.network\.PacketDistributor;\n', lambda m: ''),
        L('new PacketDistributor.TargetPoint(', 'new net.minecraftforge.network.PacketDistributor.TargetPoint('),
        L('private static void send(PacketDistributor.PacketTarget to', 'private static void send(net.minecraftforge.network.PacketDistributor.PacketTarget to')],
    'neo/neoforge/attachment/Attach.java': [L('T old = LIVE.computeIfAbsent(e, k -> new HashMap()).put(type, value);', 'T old = (T) LIVE.computeIfAbsent(e, k -> new HashMap()).put(type, value);'),
        L('.ifPresent(t -> e.getPersistentData().put(type.key, t));', '.ifPresent(t -> e.getPersistentData().put(type.key, (net.minecraft.nbt.Tag) t));'),
        L('m.forEach((t, v) -> Attach.save(e, t, v));', 'm.forEach((t, v) -> Attach.save(e, (AttachmentType) t, v));')],
    'neo/neoforge/network/registration/PayloadRegistrar.java': [L('BY_ID.put(type.id(), new Entry(codec, handler));', 'BY_ID.put(type.id(), new Entry((StreamCodec) codec, (IPayloadHandler) handler));')],
    'neo/neoforge/registries/DeferredRegister.java': [
        (r'new ResourceLocation\(this\.modid, name\)', 'new ResourceLocation("bestiary".equals(this.modid) ? "groidcinematics" : this.modid, ("bestiary".equals(this.modid) ? "bs_" : "") + name)'),
        (r'new ResourceLocation\(this\.modid, name\)', 'new ResourceLocation("bestiary".equals(this.modid) ? "groidcinematics" : this.modid, ("bestiary".equals(this.modid) ? "bs_" : "") + name)'),
        L('this.entries.add(new Entry<I>(holder, make));', 'this.entries.add((Entry) new Entry(holder, make));'),
        L('if (this.registry == NeoForgeRegistries.ATTACHMENT_TYPES)', 'if ((Object) this.registry == NeoForgeRegistries.ATTACHMENT_TYPES)'),
        L('e.holder().value = value;', '((DeferredHolder) e.holder()).value = value;'),
        (r'if \(!event\.getRegistryKey\(\)\.equals\(r\.registry\)\) continue;\n(?:.*\n)*?            \}\n', lambda m: '''if (!event.getRegistryKey().equals(r.registry) || r.registry.equals(Registries.ITEM) || r.registry.equals(Registries.CREATIVE_MODE_TAB)) continue;   // GROID: no items
            for (Object o : r.entries) {
                Entry en = (Entry) o;
                event.register((net.minecraft.resources.ResourceKey) r.registry, en.holder().getId(), () -> {
                    Object v = en.make().get();
                    ((DeferredHolder) en.holder()).value = v;
                    return v;
                });
            }
'''),
        L('return this.register(name, () -> (Block)make.apply(props));', 'return this.register(name, () -> make.apply(props));')],
    'v21/codec/StreamCodec.java': [L('StreamCodec self = this;', 'StreamCodec<B, V> self = this;'), L('    default public <O extends B> StreamCodec<O, V> cast() {\n        return this;',
        '    default public <O extends B> StreamCodec<O, V> cast() {\n        return (StreamCodec<O, V>) (StreamCodec) this;')],
    'beasts/Beast.java': [(r'level = src\.getEntity\(\);\n(\s*)if \(level instanceof LivingEntity\) \{\n\s*LivingEntity le = \(LivingEntity\)level;', lambda m: 'if (src.getEntity() instanceof LivingEntity le) {'),
        L('Object object = fight = target != null ? target : this.foe(level);', 'fight = target != null ? target : this.foe(level);'), (r'\n(\s*)Player fight;\n', lambda m: '\n%sLivingEntity fight;\n' % m.group(1))],
    'entity/SkarrnEntity.java': [(r'\n\s*Telemetry\.count\([^;]*\);', lambda m: ''), (r'\n\s*Telemetry\.first\([^;]*\);', lambda m: ''),
        (r'k = Direction\.values\(\);\n(\s*)int n = \(\(Direction\[\]\)k\)\.length;', lambda m: 'Direction[] kd = Direction.values();\n' + m.group(1) + 'int n = kd.length;'), L('Direction d = k[i];', 'Direction d = kd[i];')],
    'entity/ai/combat/HoofStrikeAttack.java': [(r's0 = SkarrnFx\.surfaceBelow\(([^;]*)\);\n(\s*)SkarrnFx\.crack\(sl, \(Vec3\)s0, s0\.add\(', lambda m: 'Vec3 s0v = SkarrnFx.surfaceBelow(%s);\n%sSkarrnFx.crack(sl, s0v, s0v.add(' % (m.group(1), m.group(2)))],
    'beasts/FightLog.java': [L('NeoForge.EVENT_BUS.addListener(e -> {', 'NeoForge.EVENT_BUS.addListener((com.groid.cinematics.added.bestiary.neo.neoforge.event.entity.living.LivingDamageEvent.Post e) -> {')],
    'beasts/BeastFx.java': [L('NeoForge.EVENT_BUS.addListener(e -> {', 'NeoForge.EVENT_BUS.addListener((com.groid.cinematics.added.bestiary.neo.neoforge.event.tick.ServerTickEvent.Post e) -> {'),
        (r'ServerPlayer p;\n(\s*)p = mid\.add\(', lambda m: 'Vec3 p = mid.add('), L('for (Pending p : list)', 'for (Pending p : (List<Pending>) (List) list)'),
        (r'\n\s*ClientboundSetTitleTextPacket title = [^\n]*\n\s*ClientboundSetSubtitleTextPacket sub = [^\n]*\n\s*ClientboundSetTitlesAnimationPacket times = [^\n]*\n\s*for \(ServerPlayer p : l\.players\(\)\) \{\n[^\n]*\n[^\n]*\n[^\n]*\n[^\n]*\n\s*\}',
         lambda m: '\n            // GROID: no "<boss> defeated" title')],
    'ability/Casts.java': [(r'o = \(Player\)x;\n(\s*)return !o\.isCreative\(\) && p\.canHarmPlayer\(\(Player\)o\);', lambda m: 'Player o2 = (Player)x;\n' + m.group(1) + 'return !o2.isCreative() && p.canHarmPlayer(o2);')],
    'client/rig/AnimSet.java': [L('for (Object e : json.getAsJsonObject("consts").entrySet())', 'for (java.util.Map.Entry<String, JsonElement> e : json.getAsJsonObject("consts").entrySet())')],
    'client/render/LightningSpearRenderer.java': [(r'\n\s*Object p;\n', lambda m: '\n')] + [(r'(\n\s*)p = LightningSpearRenderer\.ring\(', lambda m: m.group(1) + 'Vec3 p = LightningSpearRenderer.ring(')] * 2,
    'block/SkarrnBlocks.java': [L('        return b;', '        return (DeferredBlock<T>) (Object) b;')],
    'client/render/SkarrnRenderer.java': [L('super(context, (EntityModel)new SkarrnModel(), 1.6f);', 'super(context, new SkarrnModel(), 1.6f);')],
    'beasts/client/EmberHeartRenderer.java': [L('(float)(wasDown ? true : true)', '1.0f')],
    'v21/V.java': [(r'case ArmorItem\.Type\.', lambda m: 'case '), (r'case ArmorItem\.Type\.', lambda m: 'case '), (r'case ArmorItem\.Type\.', lambda m: 'case '), (r'case ArmorItem\.Type\.', lambda m: 'case '),
        L('return (T)storage.computeIfAbsent(tag -> (SavedData)f.load().apply((CompoundTag)tag, (HolderLookup.Provider)null), f.make(), name);',
          'return storage.computeIfAbsent(tag -> f.load().apply(tag, (HolderLookup.Provider)null), f.make(), name);')],
    'Spawns.java': [L('for (String entry : (List)s.biomes().get())', 'for (String entry : (List<String>)(List)s.biomes().get())')],
    'beasts/TrapCrown.java': [L('List shown = (List)s[0];', 'List<Display.BlockDisplay> shown = (List<Display.BlockDisplay>)s[0];')],
    'beasts/client/TrapCrownRenderer.java': [L('for (ModelPart p : m.chain("u" + k))', 'for (ModelPart p : (java.util.List<ModelPart>) m.chain("u" + k))')],
    'beasts/client/WoundMarks.java': [L('for (ModelPart p : model.chain(b.bone()))', 'for (ModelPart p : (java.util.List<ModelPart>) model.chain(b.bone()))')],
    'beasts/client/BeastModel.java': [(r'(\n\s*)Object p;\n', lambda m: '\n'), L('p = BeastModel.floats(b.getAsJsonArray("pivot"));', 'float[] p = BeastModel.floats(b.getAsJsonArray("pivot"));'),
        L('for (JsonElement el : j.getAsJsonArray("parts")) {\n            p = el.getAsJsonObject();', 'for (JsonElement el : j.getAsJsonArray("parts")) {\n            JsonObject p = el.getAsJsonObject();')],
    'beasts/SandMaw.java': [   # FernFlower's: its raw types given back
        L('private final List blasts = new ArrayList();', 'private final List<Vec3> blasts = new ArrayList<>();'), L('private final List flying = new ArrayList();', 'private final List<Hurled> flying = new ArrayList<>();'),
        L('private final Map sinking = new HashMap();', 'private final Map<UUID, Integer> sinking = new HashMap<>();'), L('private final List falls = new ArrayList();', 'private final List<Vec3> falls = new ArrayList<>();'),
        (r'Level l = this\.level\(\);\n(\s*)if \(l instanceof ServerLevel\) \{\n\s*ServerLevel l = \(ServerLevel\)l;', lambda m: 'if (this.level() instanceof ServerLevel l) {'),
        (r'double a = \(double\)this\.tickCount \* 0\.35D;\n((?:[^\n]*\n){0,2}?[^\n]*)Math\.cos\(a\) \* r, 3\.5D, Math\.sin\(a\) \* r\)', lambda m: 'double a3 = (double)this.tickCount * 0.35D;\n%sMath.cos(a3) * r, 3.5D, Math.sin(a3) * r)' % m.group(1))],
    'beasts/Glow.java': [(r'private final Codec<Glow> codec = RecordCodecBuilder\.create\([^\n]*\);', lambda m: 'private final Codec<Glow> codec = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("colour").forGetter(Glow::colour), Codec.FLOAT.fieldOf("size").forGetter(Glow::size), Codec.FLOAT.optionalFieldOf("a", 0.0f).forGetter(Glow::a), Codec.FLOAT.optionalFieldOf("b", 0.0f).forGetter(Glow::b)).apply(i, (c, sz, a, b) -> new Glow(this, c, sz, a, b)));')],
    'client/rig/SkarrnAssets.java': [L('extends SimplePreparableReloadListener<Loaded> {', 'extends SimplePreparableReloadListener<SkarrnAssets.Loaded> {')],
    'beasts/client/EmberHeartRenderer.java#2': [L('((BeastModel)this.model).settle = EmberHeartRenderer::plant;', '((BeastModel<EmberHeart>)this.model).settle = EmberHeartRenderer::plant;')],
    'beasts/client/IceColossusRenderer.java': [L('((BeastModel)this.model).settle = IceColossusRenderer::plant;', '((BeastModel<IceColossus>)this.model).settle = IceColossusRenderer::plant;')],
    'v21/codec/ByteBufCodecs.java': [L('for (Object v : list) {', 'for (V v : list) {'), L('Collection out = (Collection)make.apply(n);', 'C out = make.apply(n);'),
        L('        return StreamCodec.of((b, list) -> {\n            ByteBufCodecs.f(b).writeVarInt(list.size());', '        return StreamCodec.<B, C>of((b, list) -> {\n            ByteBufCodecs.f(b).writeVarInt(list.size());')],
    'ability/PowerBlock.java': [L('Abilities.POWER_BLOCK.get()', 'com.groid.cinematics.added.bestiary.beasts.Beasts.POWER_BLOCK.get()')],
}


def inside(s, sw, at):
    """Is {@code at} inside the braces of the switch at {@code sw}?"""
    i = s.index('{', sw)
    depth = 0
    for k in range(i, len(s)):
        depth += {'{': 1, '}': -1}.get(s[k], 0)
        if depth == 0:
            return at < k
    return False


def concat(s):
    """CFR's string concatenation left as its bootstrap call: (String)(StringConcatFactory.makeConcatWithConstants("makeConcatWithConstants", new Object[]{"a\u0001b"}, x))."""
    key = '(String)(StringConcatFactory.makeConcatWithConstants("makeConcatWithConstants", new Object[]{"'
    while key in s:
        i = s.index(key)
        j = i + len(key)
        k = j
        while s[k] != '"' or s[k - 1] == '\\':
            k += 1
        recipe = s[j:k]
        assert s[k:k + 3] == '"},', s[k:k + 10]
        a, depth, m = k + 3, 0, k + 3
        args, cur = [], ''
        while True:
            ch = s[m]
            if ch in '([{':
                depth += 1
            elif ch in ')]}':
                if depth == 0:
                    break
                depth -= 1
            if ch == ',' and depth == 0:
                args.append(cur.strip()); cur = ''
            else:
                cur += ch
            m += 1
        args.append(cur.strip())
        assert s[m:m + 2] == '))', s[m:m + 5]
        parts = recipe.split('\\u0001')
        expr = ' + '.join(['"%s"' % parts[0]] + [x for n, p in enumerate(parts[1:]) for x in ('(%s)' % args[n], '"%s"' % p)])
        s = s[:i] + '(' + expr + ')' + s[m + 2:]
    return s


def classes(root):
    out = {}
    for dp, _, fs in os.walk(root):
        for f in fs:
            if f.endswith('.java'):
                k = os.path.relpath(os.path.join(dp, f), root)[:-5].replace(os.sep, '.')
                out[k] = open(os.path.join(dp, f), encoding='utf-8').read()
    return out


def closure(cls):
    """Every class the roots reach (imports, same-package names, qualified names), not going past STOP."""
    pkgs = {}
    for k in cls:
        pkgs.setdefault(k.rsplit('.', 1)[0] if '.' in k else '', []).append(k)
    def deps(k):
        s, out = cls[k], set()
        for m in re.findall(r'\b%s\.([\w.]+)' % re.escape(OLD), s):
            while m and m not in cls and '.' in m:
                m = m.rsplit('.', 1)[0]
            if m in cls:
                out.add(m)
        for kk in pkgs.get(k.rsplit('.', 1)[0] if '.' in k else '', ()):
            if kk != k and re.search(r'\b%s\b' % kk.split('.')[-1], s):
                out.add(kk)
        return out
    seen, todo = set(ROOTS), list(ROOTS)
    while todo:
        for d in deps(todo.pop()):
            if d not in seen and d not in STOP:
                seen.add(d)
                todo.append(d)
    return sorted(seen)


def code(root, clean, ff=None):
    src = os.path.join(root, *OLD.split('.'))
    cls = classes(src)
    if ff:
        ffc = classes(os.path.join(ff, *OLD.split('.')))
        for f in FF_FILES:
            cls[f[:-5].replace('/', '.')] = ffc[f[:-5].replace('/', '.')]
    cls = {k: s.replace(OLD + '.', '\0') for k, s in cls.items()}   # shorten for the closure scan
    cls = {k: s.replace('\0', OLD + '.') for k, s in cls.items()}
    keep = closure(cls)
    enums = {m for s in cls.values() for m in re.findall(r'\benum (\w+)', s)}
    done = {}
    for k in keep:
        rel = k.replace('.', '/') + '.java'
        if rel in HAND:
            continue
        s = cls[k].replace(OLD, NEW)
        s = re.sub(r'\n\s*\w+\.displayClientMessage\([^;]*\);', '', s)
        s = s.replace('.orElse((Object)null)', '.orElse(null)')
        s = split_init(s)
        s = re.sub(r'\bvoid (var\d+_\d+);', r'int \1 = 0;', s)
        s = generic(cfr(s, enums))
        s = s.replace('(DynamicOps)NbtOps.INSTANCE', 'NbtOps.INSTANCE')
        s = re.sub(r'super\.(render|setupRotations)\(\((?:Mob|Entity|LivingEntity)\)(\w+),', r'super.\1(\2,', s)   # CFR's upcast of a renderer's own entity
        s = re.sub(r'super\(\((?:Entity|Mob)\)parent\)', 'super(parent)', s)
        s = re.sub(r'new FxPayload\((\d+),', r'new FxPayload((byte)\1,', s)
        s = concat(s)
        s = re.sub(r'(?:float|double|int) (\w+);\n(\s*)(\w+(?:\.\w+)*) (-=|\+=) ([^;\n]*);\n(\s*)if \(!\(\1 ',   # 'float f; roll -= w; if (!(f <= 0))': f is the new roll
                   lambda m: '%s %s %s;\n%sif (!(%s ' % (m.group(3), m.group(4), m.group(5), m.group(6), m.group(3)), s)
        for m in reversed(list(re.finditer(r'\n([ \t]*)(int|float|double|long) (\w+) = (\w+) = ([^;\n]*);', s))):   # a switch whose cases set a
            if not re.search(r'\n\s*%s %s;' % (m.group(2), m.group(4)), s[:m.start()]):   # variable CFR lost: 'T n = x; break;' in each case is 'v = x;'
                continue
            sw = s.rfind('switch (', 0, m.start())
            if sw < 0 or not inside(s, sw, m.start()):
                continue
            body = re.sub(r'\b%s %s = ' % (m.group(2), m.group(3)), m.group(4) + ' = ', s[sw:m.start()])
            body = re.sub(r'\n[ \t]*%s %s;' % (m.group(2), m.group(3)), '', body)                     # a case that sets it in branches
            body = re.sub(r'(?<![\w.])%s = ' % m.group(3), m.group(4) + ' = ', body)
            s = s[:sw] + body + '\n%s%s = %s;' % (m.group(1), m.group(4), m.group(5)) + s[m.end():]
        s = re.sub(r'EntityDataAccessor (\w+) = SynchedEntityData\.defineId\((\w+)\.class, EntityDataSerializers\.(INT|FLOAT|BOOLEAN|COMPOUND_TAG)\)',
                   lambda m: 'EntityDataAccessor<%s> %s = SynchedEntityData.defineId(%s.class, EntityDataSerializers.%s)' % ({'INT': 'Integer', 'FLOAT': 'Float', 'BOOLEAN': 'Boolean', 'COMPOUND_TAG': 'net.minecraft.nbt.CompoundTag'}[m.group(3)], m.group(1), m.group(2), m.group(3)), s)
        for n, t in (('a', 'T1'), ('b', 'T2'), ('c', 'T3'), ('d', 'T4'), ('e', 'T5'), ('f', 'T6')):   # StreamCodec.composite's decoded parts
            s = re.sub(r'Object %s = StreamCodec\.dec\(c(\d), buf\);' % n, lambda m: '%s %s = StreamCodec.dec(c%s, buf);' % ('T' + m.group(1), n, m.group(1)), s)
        for acc in re.findall(r'EntityDataAccessor<Boolean> (\w+)', s):   # CFR's (cond ? 1 : 0) for a boolean
            s = re.sub(r'\.set\(%s, \((.*?) \? 1 : 0\)\)' % acc, r'.set(%s, \1)' % acc, s)
        for a, b in list(PATCH.get(rel, ())) + list(PATCH.get(rel + '#2', ())):
            s2 = re.sub(a, b, s, count=1)
            if s2 == s:
                raise SystemExit('patch missed: %s %s' % (rel, a if isinstance(a, str) else a))
            s = s2
        done[rel] = s
    if clean and os.path.isdir(JAVA):
        for dp, _, fs in os.walk(JAVA):
            for f in fs:
                if os.path.relpath(os.path.join(dp, f), JAVA).replace(os.sep, '/') not in HAND:
                    os.remove(os.path.join(dp, f))
    have = {k for k in keep} | {h[:-5].replace('/', '.') for h in HAND}
    for rel, t in done.items():   # imports of what was cut; written only once every patch hit
        t = re.sub(r'import %s\.([\w.]+);\n' % re.escape(NEW), lambda m: m.group(0) if m.group(1) in have or m.group(1).rsplit('.', 1)[0] in have else '', t)
        out = os.path.join(JAVA, rel)
        os.makedirs(os.path.dirname(out), exist_ok=True)
        open(out, 'w', encoding='utf-8').write(t)
    missed = [p for p in PATCH if p.split('#')[0].replace('/', '.')[:-5] not in keep]
    if missed:
        raise SystemExit('patched files not in the closure: %s' % missed)
    print(len(keep), 'classes ->', os.path.normpath(JAVA))


CUT_ASSETS = ('intro', 'sounds/music', 'models/item', 'textures/item', 'textures/gui', 'lang', 'patchouli_books', 'bestiary')


def assets(root):
    a = os.path.join(root, 'assets', 'bestiary')
    dst = os.path.join(RES, 'assets', 'bestiary')
    if os.path.isdir(dst):
        shutil.rmtree(dst)
    shutil.copytree(a, dst)
    for sub in CUT_ASSETS:
        p = os.path.join(dst, sub)
        if os.path.isdir(p):
            shutil.rmtree(p)
    sj = json.load(open(os.path.join(dst, 'sounds.json'), encoding='utf-8'))
    for k in [k for k in sj if k.startswith('music')]:   # its battle and boss music (Skarrn's music_1-3): no music in a memory
        del sj[k]
    for v in sj.values():
        v.pop('subtitle', None)
    json.dump(sj, open(os.path.join(dst, 'sounds.json'), 'w'), indent=1)
    used = {(x if isinstance(x, str) else x['name']).split(':')[-1] for v in sj.values() for x in v.get('sounds', ())}
    for d, _, fs in os.walk(os.path.join(dst, 'sounds')):   # a sound no entry plays
        for f in fs:
            if os.path.relpath(os.path.join(d, f), os.path.join(dst, 'sounds'))[:-4].replace(os.sep, '/') not in used:
                os.remove(os.path.join(d, f))
    g = os.path.join(RES, 'assets', 'groidcinematics')
    for sub in ('blockstates', 'particles'):   # looked up by registry name: groidcinematics:bs_<name>
        for f in os.listdir(os.path.join(g, sub)) if os.path.isdir(os.path.join(g, sub)) else ():
            if f.startswith('bs_'):
                os.remove(os.path.join(g, sub, f))
        p = os.path.join(dst, sub)
        if not os.path.isdir(p):
            continue
        os.makedirs(os.path.join(g, sub), exist_ok=True)
        for f in os.listdir(p):
            s = open(os.path.join(p, f), encoding='utf-8').read()
            open(os.path.join(g, sub, 'bs_' + f), 'w', encoding='utf-8').write(s)
        shutil.rmtree(p)
    total = sum(os.path.getsize(os.path.join(d, f)) for d, _, fs in os.walk(dst) for f in fs)
    print('assets/bestiary: %.1f MB' % (total / 1e6))


if __name__ == '__main__':
    if '--assets' in sys.argv:
        assets(sys.argv[1])
    else:
        if '--ff' not in sys.argv:
            raise SystemExit('--ff <FernFlower source> is needed: FF_FILES come from it')
        code(sys.argv[1], '--clean' in sys.argv, sys.argv[sys.argv.index('--ff') + 1])
