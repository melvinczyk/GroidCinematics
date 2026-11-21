#!/usr/bin/env python3
"""Updates the King Gumborah port (added/kotm/gumborah) from a newer King Gumborah jar (Slavien's, modid king_gumborah): its combat, not its taming.

The port is hostile (a KOTM Beast): the mod's taming and riding (GumTame, GumFollow, GumRide, the Totem of Control, chat commands: Obey, GumObey),
its altar and items (GumContent, gummy chunks), its own commands (GumCommands, EagleCmd), its riding camera (GumPov, the camera mixin) and its rules
against other mods' kaiju (GumBalance, GumborahVictory, GumWin, GumRivals' damage rule) stay out; their hooks in the combat code become false or nothing.

  1. java -jar forgeflower.jar <jar> <dec>;  unzip <dec>/<jar> -d <dec>/src
     ForgeFlower gives up on some methods ("Couldn't be decompiled"): decompile those classes again with fabric-fernflower into <ff>
  2. python tools/srg_to_moj.py --apply <copy of dec/src/com/slavien/kinggumborah>   (and over <ff>)
  3. python tools/port_gumborah.py <that copy> <out> [--ff <ff>]
     writes our versions of the combat classes to <out>, with the failed methods spliced in from <ff>
  4. after the merge, run fix() over the merged files too (python tools/port_gumborah.py --fix <files>): the merge takes the new decompile's clashing local names.
     The classes the port already had (KingGumborahEntity, BakedModel, client/*) carry our changes: three-way merge each with
     git merge-file <ours> <the same file at the port's first commit (6ae067df)> <out file>; the new ones are copied as they are.
  5. assets: the model (king-gumborah-models/king_gumborah.json -> kotm_gum_models/), entity textures (textures/kotm/gum/entities/) and sounds
     (sounds/kotm/gum/) are plain copies: copy the ones that changed.
"""
import os
import re
import sys

OLDPKG, NEWPKG = 'com.slavien.kinggumborah', 'com.groid.cinematics.added.kotm.gumborah'

# the combat classes, and what of the mod is not ported (see the docstring)
PORTED = ['KingGumborahEntity', 'BakedModel', 'EagleDrop', 'EagleFace', 'EagleFix', 'EagleTakeoff', 'EagleVictim', 'EdgeDist', 'GumBeamSound', 'GumCrush',
          'GumFlee', 'GumKick', 'GumKnock', 'GumKnockClient', 'GumRoar', 'GumToss', 'GumTossClient', 'GumWanderGoal',
          'client/GumBeamFx', 'client/GumGlow', 'client/GumParticle', 'client/KingGumborahRenderer', 'client/ModelDraw']


def call(s, name, repl):
    """Replaces each call {@code name(args)} with repl(args), args split at the top level."""
    out, i = [], 0
    while True:
        j = s.find(name + '(', i)
        if j < 0:
            return ''.join(out) + s[i:]
        k, depth, args, start = j + len(name) + 1, 1, [], j + len(name) + 1
        while depth:
            c = s[k]
            if c in '([{':
                depth += 1
            elif c in ')]}':
                depth -= 1
            elif c == ',' and depth == 1:
                args.append(s[start:k].strip())
                start = k + 1
            elif c == '"':
                k += 1
                while s[k] != '"':
                    k += 2 if s[k] == '\\' else 1
            k += 1
        args.append(s[start:k - 1].strip())
        out.append(s[i:j] + repl(args))
        i = k


def convert(s):
    s = s.replace(OLDPKG, NEWPKG)
    s = re.sub(r'import %s\.(tame|altar|mixin)[\w.]*;\n' % re.escape(NEWPKG), '', s)
    s = re.sub(r'import %s\.(KingGumborahMod|GumRegistry|GumObey|Obey);\n' % re.escape(NEWPKG), '', s)
    s = re.sub(r'\b(KingGumborahMod|GumRegistry)\.', 'GumborahReg.', s)
    s = s.replace('modid = "king_gumborah"', 'modid = "groidcinematics"')
    s = s.replace('new ResourceLocation("king_gumborah", "textures/entity/', 'new ResourceLocation("groidcinematics", "textures/kotm/gum/entities/')
    s = s.replace('new ResourceLocation("king_gumborah", "laugh_roar")', 'new ResourceLocation("groidcinematics", "kotm_gum_laugh_roar")')
    s = s.replace('"king-gumborah-models/"', '"assets/groidcinematics/kotm_gum_models/"')
    s = re.sub(r'for\(byte (var\d+) :', r'for(int \1 :', s)          # the decompiler's type for an int array's element
    # taming and riding: never tamed, nobody is its owner, no rider steers it
    s = call(s, 'GumTame.tamed', lambda a: 'false')
    s = call(s, 'GumTame.isOwner', lambda a: 'false')
    s = call(s, 'GumTame.staying', lambda a: 'false')
    s = call(s, 'GumTame.owner', lambda a: 'null')
    s = re.sub(r'\n\s*GumTame\.serverTick\(this\);', '', s)
    s = call(s, 'GumFollow.clientController', lambda a: 'null')
    s = re.sub(r'\(GumRideClient\.down \|\| GumRideClient\.descending\)', 'false', s)
    s = s.replace('GumRideClient.up', 'false')
    s = call(s, 'GumKoFx.bound', lambda a: 'GumborahReg.lightning(%s)' % a[0])   # the bound heads' sparks: its lightning, as before
    s = s.replace('GumKoFx.stun()', 'GumborahReg.STUN')
    s = re.sub(r'\n\s*GumObey\.pre\([^;]*\);', '', s)                  # a tamer's commands
    s = call(s, 'GumObey.focus', lambda a: a[0])
    # the knockout's totems shaken free, and the gummy chunks it drops: items not ported
    s = re.sub(r'\n( *)if \(!var1 && var2 > 0\) \{\n\s*ItemStack var3 = new ItemStack\(\(ItemLike\)GumContent\.TOTEM_OF_CONTROL\.get\(\), var2\);.*?\n\1\}', '', s, flags=re.S)
    s = re.sub(r'\n( *)Item3\[\] var4 = new Item3\[\].*?\n\1for\(int var7 = 0; var7 < var6; \+\+var7\) \{.*?\n\1\}', '', s, flags=re.S)
    s = re.sub(r'\n   private static final class Item3 \{\n.*?\n   \}\n', '\n', s, flags=re.S)
    # the decompiler's bridge methods (the renderer's untyped overloads)
    s = re.sub(r'\n   public ResourceLocation getTextureLocation\(Entity var1\) \{\n.*?\n   \}\n', '\n', s, flags=re.S)
    s = re.sub(r'\n   public void render\(Entity var1, .*?\n   \}\n', '\n', s, flags=re.S)
    return s


# the classes the other decompiler's methods name without importing them
IMPORTS = {'Iterator': 'java.util.Iterator', 'JsonElement': 'com.google.gson.JsonElement', 'JsonObject': 'com.google.gson.JsonObject',
           'ExperienceOrb': 'net.minecraft.world.entity.ExperienceOrb', 'Player': 'net.minecraft.world.entity.player.Player',
           'AABB': 'net.minecraft.world.phys.AABB', 'Vec3': 'net.minecraft.world.phys.Vec3', 'ItemEntity': 'net.minecraft.world.entity.item.ItemEntity',
           'ServerLevel': 'net.minecraft.server.level.ServerLevel', 'ServerPlayer': 'net.minecraft.server.level.ServerPlayer',
           'Component': 'net.minecraft.network.chat.Component', 'ResourceLocation': 'net.minecraft.resources.ResourceLocation',
           'ParticleOptions': 'net.minecraft.core.particles.ParticleOptions', 'Entity': 'net.minecraft.world.entity.Entity',
           'LivingEntity': 'net.minecraft.world.entity.LivingEntity'}


def fix(s):
    """What javac refuses in the decompiled code: imports the spliced methods need, raw generics, and locals ForgeFlower named twice in one method."""
    body = re.sub(r'"(?:[^"\\]|\\.)*"', '""', s)
    for name, full in IMPORTS.items():
        if re.search(r'\b%s\b' % name, body.split('\npublic ', 1)[-1]) and not re.search(r'import [\w.]+\.%s;' % name, s) \
                and not re.search(r'\bclass %s\b' % name, s) and full.rsplit('.', 1)[0] != re.search(r'package ([\w.]+);', s).group(1):
            s = re.sub(r'\n(import )', '\nimport %s;\n\\1' % full, s, count=1)
    # ForgeFlower moves a field's initialiser into the constructor it could not decompile: back on the field
    s = s.replace('public final Map<String, BakedModel.Anim> anims;', 'public final Map<String, BakedModel.Anim> anims = new HashMap<>();')
    s = s.replace('private static final Map TUMBLES = new WeakHashMap();', 'private static final Map<LivingEntity, GumTossClient.Tumble> TUMBLES = new WeakHashMap<>();')
    s = re.sub(r'SoundEvent var1 = \(SoundEvent\)GumborahReg\.ALPHA_ROAR\.get\(\);(\s*this\.level\(\)\.playSound\(\(Player\)null, this\.getX\(\), this\.getY\(\), this\.getZ\(\), )var1,',
               r'SoundEvent roarSound = (SoundEvent)GumborahReg.ALPHA_ROAR.get();\1roarSound,', s)
    s = re.sub(r'if \(var2 instanceof ServerLevel var1\) \{(\s*)this\.landingShock\(var1\);', r'if (var2 instanceof ServerLevel sl) {\1this.landingShock(sl);', s)
    # the bite's pose and mouth (var2, var3 shadow the method's own inside its lambda): pose and mouth through the block they live in
    for m in reversed(list(re.finditer(r'Matrix4f\[\] (?:var2|pose) = this\.serverPose\(\);\s*Vec3 (?:var3|mouth) = this\.mouthWorld\((?:var2|pose), var1\);', s))):
        i, depth = m.end(), 0
        while depth >= 0:
            depth += {'{': 1, '}': -1}.get(s[i], 0)
            i += 1
        seg = re.sub(r'\bvar2\b', 'pose', s[m.start():i])
        s = s[:m.start()] + re.sub(r'\bvar3\b', 'mouth', seg) + s[i:]
    return s


def main():
    if sys.argv[1] == '--fix':
        for p in sys.argv[2:]:
            t = open(p, encoding='utf8').read()
            with open(p, 'w', encoding='utf8', newline='\n') as f:
                f.write(fix(t))
        return
    src, out = sys.argv[1], sys.argv[2]
    ff = sys.argv[sys.argv.index('--ff') + 1] if '--ff' in sys.argv else None
    if ff:
        sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    for rel in PORTED:
        p = os.path.join(src, rel + '.java')
        s = open(p, encoding='utf8').read()
        if "Couldn't be decompiled" in s and ff:
            s = splice(s, open(os.path.join(ff, os.path.basename(rel) + '.java'), encoding='utf8').read())
        if "Couldn't be decompiled" in s:
            print('still undecompiled:', rel)
        d = os.path.join(out, rel + '.java')
        os.makedirs(os.path.dirname(d), exist_ok=True)
        with open(d, 'w', encoding='utf8', newline='\n') as f:
            f.write(fix(convert(s)))
    print(len(PORTED), 'files')


def methods(s):
    """(name, argument count) -> (start, end) of each method."""
    found = {}
    for m in re.finditer(r'\n(   |    )((?:public |private |protected |static |final |synchronized )*[\w<>\[\], .]+ (\w+)\(([^)]*)\)( throws [\w, .]+)? \{)', s):
        i, depth = m.end(), 1
        while depth:
            c = s[i]
            if s.startswith('//', i):
                i = s.index('\n', i)
                continue
            if s.startswith('/*', i):
                i = s.index('*/', i) + 2
                continue
            if c == '{':
                depth += 1
            elif c == '}':
                depth -= 1
            elif c in '"\'':
                i += 1
                while s[i] != c:
                    i += 2 if s[i] == '\\' else 1
            i += 1
        found.setdefault((m.group(3), 0 if not m.group(4).strip() else m.group(4).count(',') + 1), (m.start() + 1, i))
    return found


def splice(s, other):
    """Each method ForgeFlower gave up on, from the other decompiler's output of the same class."""
    mine, theirs = methods(s), methods(other)
    for key, (a, b) in sorted(mine.items(), key=lambda kv: -kv[1][0]):
        if "Couldn't be decompiled" in s[a:b] and key in theirs:
            ra, rb = theirs[key]
            s = s[:a] + other[ra:rb] + s[b:]
    return s


if __name__ == '__main__':
    main()
