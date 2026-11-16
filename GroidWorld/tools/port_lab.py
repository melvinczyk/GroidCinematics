#!/usr/bin/env python3
"""Ports Travel Optics 7.2's Ancient Laboratory fights (modid traveloptics, All Rights Reserved; used on the owner's instruction for the private pack,
2026-11-16) into com.groid.cinematics.added.lab: Zaevorath (BMSL-01, the lab's final boss), the Confluct (the acid fox of the stone statues), and
every projectile, field, beam, visual, particle and packet their fights use. Nothing of Iron's Spellbooks comes with them.

  java -jar cfr-0.1.1.jar traveloptics-7.2.0-1.20.1.jar --outputdir <out>      (net.fabricmc:cfr from the Gradle cache)
  python tools/srg_to_moj.py --apply <out>
  python tools/port_lab.py <out> [--clean]           code: the closure of the two fights, renamed into added/lab
  python tools/port_lab.py <unzipped jar> --assets    assets/traveloptics/ (their geo, animations, textures, particles, sounds; no music)

What changes in the copied code:
- **Iron's Spellbooks is gone.** Its imports point at added/lab/iron, our own small classes of the same names: the spell-casting mob base is a
  plain GeckoLib PathfinderMob, the magic projectile a plain Projectile, its particle helpers vanilla particles, its "spell" damage sources
  vanilla magic damage, its camera shake ours. Each of Zaevorath's attacks is an entity of its own (beams, bolts, fields, magma, the moon, the
  tree) and keeps its own code; only the spell that named its damage is cut (LabSpells gives the same damage, typed magic or fire).
- Registries: groidcinematics:zaevorath, groidcinematics:confluct, groidcinematics:lab_<id> (LabEntities, LabParticles, LabEffects, LabSounds,
  generated from the mod's own init classes). Resources keep the traveloptics namespace (geo, animations, textures, sounds read from it).
- Cut: the lab computer and its screens, the boss info screen, the boss music, every chat and title line (boss messages, letterbox titles,
  "challenge complete"), the mod's config (fixed values in LabMod), its mana effect (Mana Wither becomes Weakness-like: no mana here).
"""
import json, os, re, shutil, sys

HERE = os.path.dirname(os.path.abspath(__file__))
OLD, NEW = "com.gametechbc.traveloptics", "com.groid.cinematics.added.lab"
JAVA = os.path.join(HERE, "..", "src", "main", "java", *NEW.split("."))
RES = os.path.join(HERE, "..", "src", "main", "resources")
CUT = ("lab_computer", "render.screen", "system_hack", "boss_screen", ".init.", "TravelopticsMod", ".config.", ".mixins.", "capability",
       "snow_fox", ".compat.", "spelllib")
HAND = ("iron/", "LabMod.java", "LabClient.java", "LabSpells.java", "LabMessages.java")

# Fixes by hand, file by file (relative to added/lab): CFR's slips, and what is cut.
PATCH = {
    "entity/mobs/zaevorath_boss/ZaevorathBossEntity.java": [
        (r" \|\| entity instanceof SnowFoxEntity", ""),
        (r"Component\.translatable\(\(String\)key\)", "Component.empty()"),                 # its wrong-element line: no text here
        (r"(\n\s*)pushDir = new Vec3\(diff\.x, 0\.0, diff\.z\)", r"\1Vec3 pushDir = new Vec3(diff.x, 0.0, diff.z)"),
        (r"(\n\s*)pushDir = diff\.normalize\(\);", r"\1Vec3 pushDir = diff.normalize();"),
        # the snow fox that wakes Zaevorath again in Travel Optics: the lab's fight here is staged by Groid World (its arena)
        (r"if \(elapsed == 135 && !this\.level\(\)\.isClientSide\) \{.*?this\.level\(\)\.addFreshEntity\(fox\);\n\s*\}", "// GROID: no snow fox (Travel Optics' respawn); Groid World stages the fight"),
    ],
    "api/utils/TOGeneralUtils.java": [(r"player\.dead = true;", ""), (r"\n\s*player\.reapplyPosition\(\);", ""),
                                      (r"if \(!player\.isSpectator\(\)\) \{\n\s*\(\(LivingEntityAccessor\)player\)\.invokeDropAllDeathLoot\(source\);\n\s*\}", ""),
                                      (r"v0 = part\.getParent\(\);", "target = part.getParent();"), (r"v0 = target = entity;", "target = entity;"),
                                      (r"ItemStack pouch = TreasurePouchItem\.create\(\(Component\)pouchName, \(List\)loot\);\n\s*if \(!player\.getInventory\(\)\.add\(pouch\)\) \{\n\s*player\.drop\(pouch, false, false\);\n\s*\}",
                                       "for (Object o : loot) { ItemStack st = (ItemStack)o; if (!player.getInventory().add(st)) player.drop(st, false, false); }   // GROID: no treasure pouch"), (r"player\.dead\b", "player.isDeadOrDying()"),
                                      (r"player\.deathScore >= 0", "true"), (r"player\.deathScore", "0")],
    "api/client/shader/DirectPostShaderRenderer.java": [(r"this\.postChain\.passes", "com.groid.cinematics.added.lab.iron.PostChainAccess.passes(this.postChain)")],
    "util/TravelopticsClientHelper.java": [
        (r"(public static void openBossScreen\(String bossKey, int entityId\) \{).*?\n    \}", r"\1}   // GROID: no boss info screen"),
        (r"(public static void openLabComputerScreen\(boolean verified\) \{).*?\n    \}", r"\1}   // GROID: no lab computer")],
    "network/MessageUpdateBossBar.java": [(r"playerSided = LabMod\.PROXY\.getClientSidePlayer\(\);", "playerSided = null;")],
    "effects/WetEffect.java": [(r"\n\s*this\.addAttributeModifier\(\(Attribute\)AttributeRegistry\.\w+_MAGIC_RESIST\.get\(\)[^;]*;", "")],
    "effects/ManaWitherEffect.java": [(r"\(Attribute\)AttributeRegistry\.MAX_MANA\.get\(\)", "net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE")],     # no mana here: it weakens the blow instead
    "effects/LesserIrradiatedEffect.java": [(r"\n\s*this\.addAttributeModifier\(\(Attribute\)GSLAttributeRegistry\.[^;]*;", "")],
    # Its shields break to an element only Iron's spells dealt. Here (no spells): fire breaks Nature (a burning blade or arrow, Fire Aspect,
    # Flame), water breaks Fire (a trident, a blow struck from water or rain), lightning breaks Aqua (lightning, Channeling). Any other blow
    # still wears a shield down at its own 30%, as the mod has it.
    "entity/mobs/zaevorath_boss/ZaevorathShieldInteractionRegistry.java": [
        (r"case NATURE -> source\.is\(ISSDamageTypes\.FIRE_MAGIC\);", "case NATURE -> source.is(ISSDamageTypes.FIRE_MAGIC) || com.groid.cinematics.added.lab.iron.Elements.fire(source);"),
        (r"case FIRE -> source\.is\(TravelopticsDamageTypes\.AQUA_MAGIC\);", "case FIRE -> source.is(TravelopticsDamageTypes.AQUA_MAGIC) || com.groid.cinematics.added.lab.iron.Elements.water(source);"),
        (r"case AQUA -> source\.is\(ISSDamageTypes\.LIGHTNING_MAGIC\);", "case AQUA -> source.is(ISSDamageTypes.LIGHTNING_MAGIC) || com.groid.cinematics.added.lab.iron.Elements.lightning(source);")],
    "entity/mobs/zaevorath_boss/anti_cheese/ZaevorathContainmentHandler.java": [(r" \|\| entity instanceof SnowFoxEntity", "")],
    "entity/mobs/zaevorath_boss/ZaevorathAttackGoal.java": [
        (r"targetMob\.setNoAi\(", "((Mob)targetMob).setNoAi("),
        (r"\(directionToBoss = this\.target\) instanceof ServerPlayer\) \{\n(\s*)ServerPlayer serverPlayer = \(ServerPlayer\)directionToBoss;",
         r"this.target instanceof ServerPlayer) {\n\1ServerPlayer serverPlayer = (ServerPlayer)this.target;"),
        (r"directionToBoss = this\.target;\n(\s*)if \(directionToBoss instanceof ServerPlayer\) \{\n(\s*)ServerPlayer serverPlayer = \(ServerPlayer\)directionToBoss;",
         r"if (this.target instanceof ServerPlayer) {\n\2ServerPlayer serverPlayer = (ServerPlayer)this.target;"),
    ],
}


def patch(rel, src):
    for a, b in PATCH.get(rel, ()):
        src2 = re.sub(a, b, src, flags=re.S)
        if src2 == src: print("PATCH missed:", rel, a[:60])
        src = src2
    return src


def sources(root):
    files = {}
    for d, _, fs in os.walk(os.path.join(root, "com", "gametechbc")):
        for f in fs:
            if f.endswith(".java"):
                p = os.path.join(d, f)
                files[os.path.relpath(p, root)[:-5].replace(os.sep, ".")] = open(p, encoding="utf8").read()
    return files


def closure(files):
    def deps(cls):
        src, out = files[cls], set()
        for m in re.findall(r"import (com\.gametechbc\.[\w.]+);", src):
            if m in files: out.add(m)
        pkg = cls.rsplit(".", 1)[0]
        for other in files:
            if other.rsplit(".", 1)[0] == pkg and other != cls and re.search(r"\b" + other.rsplit(".", 1)[1] + r"\b", src): out.add(other)
        return out
    start = [c for c in files if ".zaevorath_boss." in c or ".mobs.confluct." in c]
    seen, q = set(start), list(start)
    while q:
        c = q.pop()
        for d in deps(c):
            if any(k in d for k in CUT) or d in seen: continue
            seen.add(d); q.append(d)
    return seen


def used(files, seen, reg):
    out = set()
    for c in seen:
        out |= set(re.findall(reg + r"\.(\w+)", files[c]))
    return out


def decl(files, cls, field):
    """The original registry line of {field} in init/{cls}."""
    src = files[f"{OLD}.init.{cls}"]
    lines = src.splitlines()
    for i, line in enumerate(lines):
        if line.lstrip().startswith("public static final RegistryObject<") and (" " + field + " = ") in line:
            out, depth = [], 0
            for l in lines[i:]:
                out.append(l.strip())
                depth += l.count("{") + l.count("(") - l.count("}") - l.count(")")
                if depth <= 0 and l.rstrip().endswith(";"): break
            return " ".join(out) + "\n"
    return None


def classes_named(files, names):
    out = set()
    for n in names:
        for c in files:
            if c.endswith("." + n) and not any(k in c for k in CUT): out.add(c)
    return out


def fix(src):
    """The renames every copied file gets."""
    src = src.replace(OLD, NEW)
    src = re.sub(r"\bio\.redspace\.ironsspellbooks\.(?:[a-z_0-9]+\.)*([A-Z]\w*)", NEW + r".iron.\1", src)
    src = re.sub(r"import com\.gametechbc\.spelllib\.[\w.]+;\n", "", src)
    src = re.sub(r",\s*IKeepInventoryEntity\b", "", src)
    for a, b in (("TravelopticsEntities", "LabEntities"), ("TravelopticsParticles", "LabParticles"), ("TravelopticsEffects", "LabEffects"),
                 ("TravelopticsSounds", "LabSounds"), ("TravelopticsSpells", "LabSpells"), ("TravelopticsMessages", "LabMessages"),
                 ("TravelopticsMod", "LabMod"), ("ClientConfig", "LabMod"), ("TravelopticsBossScreens", "LabMod")):
        src = re.sub(r"\b" + a + r"\b", b, src)
    src = re.sub(r"import " + re.escape(NEW) + r"\.init\.(\w+);", lambda m: f"import {NEW}.{m.group(1)};", src)
    src = re.sub(r"import " + re.escape(NEW) + r"\.(LabMod|config\.LabMod);", f"import {NEW}.LabMod;", src)
    src = re.sub(r"^@Mod\.EventBusSubscriber\(.*\)$", "// GROID: registered by LabClient (or not at all: the music)", src, flags=re.M)
    src = re.sub(r"import " + re.escape(NEW) + r"\.(api\.render\.screen|api\.boss_screen|mixins\.common|entity\.mobs\.snow_fox|api\.render\.screen\.computer)\.\w+;\n", "", src)
    for _ in range(4):                                                                 # CFR's qualified enum labels (case A.B.X, A.B.Y ->)
        src = re.sub(r"(\bcase (?:[A-Z][A-Z_0-9]*, )*)(?:[A-Z]\w*\.)+([A-Z][A-Z_0-9]*)(?=\s*(?:,|->|:))", r"\1\2", src)
    for cast in ("(App)", "(Applicative)", "(Entity)", "(GeoAnimatable)"):                 # CFR's casts that break generics
        src = src.replace(cast, "")
    src = re.sub(r"^(\s*)List (\w+) = ", r"\1var \2 = ", src, flags=re.M)                  # raw lists: let the call's type stand
    src = src.replace("m_278653_()", "getLootData()")
    src = re.sub(r"\.add\(\(Attribute\)AttributeRegistry\.\w+\.get\(\)(?:, [\d.]+)?\)", "", src)       # Iron's spell attributes: none here
    src = src.replace("(Object)", "")                                               # CFR's casts that break generic calls (define, set)
    src = re.sub(r"EntityType\.Builder\.of\((\w+)::new", r"EntityType.Builder.<\1>of(\1::new", src)
    return src


def code(root, clean):
    files = sources(root)
    seen = closure(files)
    # the particles' client classes (registered by LabClient) and the effects' classes
    parts = used(files, seen, "TravelopticsParticles")
    rend = files[f"{OLD}.render.TravelopticsRenderers"]
    pcls = set()
    for p in parts:
        m = re.search(r"TravelopticsParticles\." + p + r"\.get\(\), (?:\(ParticleProvider\)new )?(\w+)\.Provider", rend)
        if m: pcls.add(m.group(1))
    effects = used(files, seen, "TravelopticsEffects")
    ecls = set()
    for e in effects:
        d = decl(files, "TravelopticsEffects", e)
        m = re.search(r"register\(\"\w+\", (\w+)::new\)", d or "")
        if m: ecls.add(m.group(1))
    ents = used(files, seen, "TravelopticsEntities")
    rcls = set()
    for e in ents:
        for m in re.finditer(r"TravelopticsEntities\." + e + r"\.get\(\), (?:\w+ -> new )?(\w+)(?:::new|\()", rend):
            rcls.add(m.group(1))
    extra = classes_named(files, pcls | ecls | rcls)
    q = list(extra - seen)
    seen |= extra
    while q:   # what those need
        c = q.pop()
        for m in re.findall(r"import (com\.gametechbc\.[\w.]+);", files[c]):
            if m in files and m not in seen and not any(k in m for k in CUT): seen.add(m); q.append(m)
        pkg = c.rsplit(".", 1)[0]
        for o in files:
            if o.rsplit(".", 1)[0] == pkg and o not in seen and re.search(r"\b" + o.rsplit(".", 1)[1] + r"\b", files[c]): seen.add(o); q.append(o)
    if clean and os.path.isdir(JAVA):
        for d, _, fs in os.walk(JAVA):
            for f in fs:
                p = os.path.join(d, f)
                if not any(h in os.path.relpath(p, JAVA).replace(os.sep, "/") for h in HAND): os.remove(p)
    for c in sorted(seen):
        rel = c[len(OLD) + 1:].replace(".", os.sep) + ".java"
        out = os.path.join(JAVA, rel)
        os.makedirs(os.path.dirname(out), exist_ok=True)
        open(out, "w", encoding="utf8").write(patch(rel.replace(os.sep, "/"), fix(files[c])))
    # registries, from the mod's own init lines
    reg = {}
    for cls, fields in (("TravelopticsEntities", ents), ("TravelopticsParticles", parts), ("TravelopticsEffects", effects),
                        ("TravelopticsSounds", used(files, seen, "TravelopticsSounds"))):
        lines = []
        for f in sorted(fields):
            d = decl(files, cls, f)
            if d: lines.append(fix(d))
            else: print("no decl", cls, f)
        reg[cls] = lines
    registries(files, reg)
    imp = sorted({c for c in seen})
    json.dump({"classes": imp, "particle_classes": sorted(pcls), "renderer_classes": sorted(rcls),
               "renderer_lines": [l.strip() for l in rend.splitlines() if any(f"TravelopticsEntities.{e}.get()" in l for e in ents) or any(f"TravelopticsParticles.{p}.get()" in l for p in parts)]},
              open(os.path.join(root, "closure.json"), "w"), indent=1)
    print(len(seen), "classes copied to", JAVA)


def _nm(n):
    return {"zaevorath": "zaevorath", "confluct_acid": "confluct"}.get(n, "lab_" + n)


def _rename(l, kind):
    l = re.sub(r'register\("(\w+)"', lambda m: 'register("%s"' % _nm(m.group(1)), l)
    l = re.sub(r'ResourceLocation\.fromNamespaceAndPath\(\(String\)"traveloptics", \(String\)"(\w+)"\)\.toString\(\)', lambda m: '"groidcinematics:%s"' % _nm(m.group(1)), l)
    if kind == "sounds":
        l = re.sub(r'\(ResourceLocation\)ResourceLocation\.fromNamespaceAndPath\(\(String\)"traveloptics", \(String\)"([\w.]+)"\)', r'new ResourceLocation("traveloptics", "\1")', l)
    return l.replace("(MobCategory)", "").strip()


def registries(files, reg):
    """LabEntities, LabParticles, LabEffects, LabSounds: the mod's own registry lines for what the fights use, ids moved into groidcinematics."""
    def imports_for(lines, init):
        src = files[f"{OLD}.init.{init}"]
        out = set()
        for l in lines:
            for name in set(re.findall(r"\b([A-Z]\w+)\b", l)):
                m = re.search(r"import (com\.gametechbc\.traveloptics\.[\w.]+\." + name + ");", src)
                if m: out.add(m.group(1).replace(OLD, NEW))
        return out
    base = ["net.minecraft.resources.ResourceLocation", "net.minecraftforge.registries.DeferredRegister", "net.minecraftforge.registries.ForgeRegistries",
            "net.minecraftforge.registries.RegistryObject"]
    ent = [l for l in reg["TravelopticsEntities"] if "SnowFox" not in l] + [decl(files, "TravelopticsEntities", "CONFLUCT_ACID"),
        'public static final RegistryObject<EntityType<TargetedAreaEntity>> TARGET_AREA = ENTITIES.register("lab_target_area", () -> EntityType.Builder.<TargetedAreaEntity>of(TargetedAreaEntity::new, MobCategory.MISC).sized(1.0f, 0.1f).noSave().clientTrackingRange(64).build("groidcinematics:lab_target_area"));']
    snd = [l for l in reg["TravelopticsSounds"] if "MUSIC" not in l] + [
        'public static final RegistryObject<SoundEvent> %s = REGISTRY.register("lab_%s", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "silence")));' % (f, f.lower())
        for f in ("ZAEVORATH_MUSIC_START", "ZAEVORATH_MUSIC_LOOP")]
    spec = [("LabEntities", "TravelopticsEntities", ent, "entities", "public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, \"groidcinematics\");",
             ["net.minecraft.world.entity.EntityType", "net.minecraft.world.entity.MobCategory", NEW + ".iron.TargetedAreaEntity"]),
            ("LabParticles", "TravelopticsParticles", reg["TravelopticsParticles"], "particles", "public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, \"groidcinematics\");",
             ["net.minecraft.core.particles.ParticleType", "net.minecraft.core.particles.SimpleParticleType", "com.mojang.serialization.Codec"]),
            ("LabEffects", "TravelopticsEffects", reg["TravelopticsEffects"], "effects", "public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, \"groidcinematics\");",
             ["net.minecraft.world.effect.MobEffect"]),
            ("LabSounds", "TravelopticsSounds", snd, "sounds", "public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, \"groidcinematics\");",
             ["net.minecraft.sounds.SoundEvent"])]
    for cls, init, lines, kind, regdecl, imps in spec:
        imps = sorted(set(base + imps) | imports_for(lines, init))
        body = "\n".join("    " + _rename(fix(l), kind) for l in lines)
        open(os.path.join(JAVA, cls + ".java"), "w", encoding="utf8").write(
            f"package {NEW};\n\n" + "\n".join(f"import {i};" for i in imps) +
            f"\n\n/** GROID: generated by tools/port_lab.py from Travel Optics' {init}: only what the lab's fights use, ids moved into groidcinematics. */\n"
            f"public final class {cls} {{\n    {regdecl}\n{body}\n\n    private {cls}() {{}}\n}}\n")


def assets(root):
    """Only what the ported code reads, from the unzipped jar {root}: geo, animations and textures its strings name (a folder named is copied
    whole: renderers build file names from an element or a frame), its particles (as groidcinematics:lab_<id>) and its sounds (no music)."""
    src = os.path.join(root, "assets", "traveloptics")
    dst = os.path.join(RES, "assets", "traveloptics")
    code = ""
    for d, _, fs in os.walk(JAVA):
        for f in fs:
            if f.endswith(".java"): code += open(os.path.join(d, f), encoding="utf8").read()
    strings = set(re.findall(r'"([a-z0-9_/.\-]+)"', code))
    want = set()
    for sub in ("geo", "animations", "textures"):
        base = os.path.join(src, sub)
        for d, _, fs in os.walk(base):
            for f in fs:
                rel = os.path.relpath(os.path.join(d, f), src).replace(os.sep, "/")
                folder = os.path.dirname(rel)
                stem = f.split(".")[0]
                deep = folder.count("/") >= 2                                                    # textures/entity/<thing>: named as a folder
                if rel in strings or (deep and any(s_.startswith(folder + "/") or s_.rstrip("/") == folder for s_ in strings)) or \
                        (sub in ("geo", "animations") and stem in strings) or (sub == "textures" and folder.startswith("textures/particle")):
                    want.add(rel)
    # the particles' json, renamed to their registry ids, and the textures they name
    reg = open(os.path.join(JAVA, "LabParticles.java"), encoding="utf8").read()
    pdst = os.path.join(RES, "assets", "groidcinematics", "particles")
    os.makedirs(pdst, exist_ok=True)
    for name in re.findall(r'register\("lab_(\w+)"', reg):
        pj = os.path.join(src, "particles", name + ".json")
        if os.path.exists(pj): shutil.copy2(pj, os.path.join(pdst, "lab_" + name + ".json"))
        else: print("no particle json", name)
    # the sounds the code plays (LabSounds names traveloptics:<event>)
    sj = json.load(open(os.path.join(src, "sounds.json")))
    events = set(re.findall(r'new ResourceLocation\("traveloptics", "([\w.]+)"\)', open(os.path.join(JAVA, "LabSounds.java"), encoding="utf8").read()))
    keep = {k: v for k, v in sj.items() if k in events and "music" not in k}
    for v in keep.values():
        for snd in v.get("sounds", []):
            n = snd if isinstance(snd, str) else snd["name"]
            want.add("sounds/" + n.split(":", 1)[-1] + ".ogg")
    for rel in sorted(want):
        s_ = os.path.join(src, rel)
        if not os.path.exists(s_): print("missing", rel); continue
        os.makedirs(os.path.dirname(os.path.join(dst, rel)), exist_ok=True)
        shutil.copy2(s_, os.path.join(dst, rel))
    json.dump(keep, open(os.path.join(dst, "sounds.json"), "w"), indent=1)
    # their damage types (traveloptics:<id>), read by the copied code
    ddst = os.path.join(RES, "data", "traveloptics", "damage_type")
    os.makedirs(ddst, exist_ok=True)
    for f in os.listdir(os.path.join(root, "data", "traveloptics", "damage_type")):
        shutil.copy2(os.path.join(root, "data", "traveloptics", "damage_type", f), os.path.join(ddst, f))
    print(len(want), "asset files,", len(keep), "sound events")


if __name__ == "__main__":
    a = sys.argv[1:]
    if "--assets" in a: assets(a[0])
    else: code(a[0], "--clean" in a)
