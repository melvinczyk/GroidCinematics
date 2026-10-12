package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * What the Wisp thinks, and what "it" is. Opinions are asked of four things: the player ("what do you think of me", "do you trust me", "am I annoying"),
 * something just talked about or in front of them ("what do you think about it", "is that dangerous"), where they are ("do you like my base"), or something
 * named ("what do you think of Nate", "...of the Wither"). "It" is the <b>topic</b>: the last mob, boss, player or thing that came up (named in their words, or
 * fought), else a boss nearby, else what they are looking at. Opinions of the player come from how it feels about them and what it remembers.
 * The topic also lets a question lean on the last one: "what does it drop" after talking of blazes is "what does a blaze drop".
 */
final class WispOpinion {
    private WispOpinion() {}

    // ---------------------------------------------------------------- the topic

    enum Kind {BOSS, HOSTILE, PASSIVE, PLAYER, LORE, ITEM}

    record Topic(Kind kind, String name, String id, long at) {}

    private static final Map<UUID, Topic> TOPIC = new HashMap<>();
    /** How long a topic stays "it": two minutes of talk, ten if nothing newer came up. */
    private static final long FRESH = 20 * 120, STALE = 20 * 60 * 10;

    static void note(ServerPlayer p, Kind kind, String name, String id) {
        TOPIC.put(p.getUUID(), new Topic(kind, name, id, p.level().getGameTime()));
    }

    static void note(ServerPlayer p, EntityType<?> type) {
        var id = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(type);
        note(p, kindOf(type), WispMind.nameOf(type), id == null ? "" : id.toString());
    }

    private static Kind kindOf(EntityType<?> type) {
        if (WispBosses.bossType(type)) return Kind.BOSS;
        return type.getCategory() == MobCategory.MONSTER ? Kind.HOSTILE : Kind.PASSIVE;
    }

    /** Words that are never the name of a mob, even when one is called that. */
    private static final java.util.Set<String> NOT_NAMES = java.util.Set.of("i", "a", "an", "the", "it", "is", "me", "my", "you", "your", "what", "how", "do", "does", "of", "about", "think", "that", "this", "and", "to",
            "in", "on", "for", "with", "be", "are", "was", "can", "will", "just", "so", "like", "love", "hate", "go", "get", "got", "no", "yes", "ok", "item", "player", "mob", "boss", "thing", "one", "who", "there", "here");

    private static Map<String, EntityType<?>> names;

    /** Every living kind of mob by its name and its id, as words ("wither skeleton", "blaze"): only a whole name counts ("ender" is not the Ender Dragon). */
    static Map<String, EntityType<?>> names() {
        if (names != null) return names;
        Map<String, EntityType<?>> m = new HashMap<>();
        for (EntityType<?> type : net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES) {
            if (!net.minecraft.world.entity.ai.attributes.DefaultAttributes.hasSupplier(type) || type == EntityType.PLAYER) continue;
            var id = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(type);
            for (String n : new String[]{WispKnowledge.words(type.getDescription().getString()), WispKnowledge.words(id.getPath().replace('_', ' '))})
                if (!n.isEmpty() && (!m.containsKey(n) || id.getNamespace().equals("minecraft"))) m.put(n, type);
        }
        return names = m;
    }

    /** What their message names: a mob or boss, another player, a lore topic. It becomes the topic. Cheap: a few lookups over the words. */
    static void noteFrom(ServerPlayer p, String text) {
        List<String> toks = WispTalk.tokens(text);
        ServerPlayer other = WispPlayers.named(p, toks);
        if (other != null) {
            note(p, Kind.PLAYER, other.getGameProfile().getName(), other.getStringUUID());
            return;
        }
        String topic = WispTalk.slotFor(WispTalk.Intent.LORE, text);
        if (!topic.isEmpty()) {
            note(p, Kind.LORE, topic, topic);
            return;
        }
        List<String> w = new ArrayList<>();
        for (String x : WispView.plain(text).split(" ")) w.add(x);
        for (int len = 3; len >= 1; len--)
            for (int i = 0; i + len <= w.size(); i++) {
                List<String> gram = w.subList(i, i + len);
                if (NOT_NAMES.contains(gram.get(0)) || NOT_NAMES.contains(gram.get(len - 1)) || len == 1 && gram.get(0).length() < 4) continue;
                EntityType<?> e = names().get(WispKnowledge.words(String.join(" ", gram)));
                if (e != null) {
                    note(p, e);
                    return;
                }
            }
    }

    /**
     * What "it" most likely is right now, or null. "That" / "this" point: what they look at, else a boss nearby, else the topic. "It" / "him" / "them"
     * refer back: the topic of the last two minutes, else a boss nearby, else what they look at, else an older topic.
     */
    static Topic it(ServerLevel level, ServerPlayer p, String word) {
        long now = level.getGameTime();
        Topic t = TOPIC.get(p.getUUID()), seen;
        boolean pointing = word != null && word.matches("that|this|that thing|this thing|that guy|this guy|that one|this one|that boss|this boss|that mob|this mob|the boss");
        if (pointing) {
            if ((seen = looked(level, p, now)) != null || (seen = boss(level, p, now)) != null) return seen;
            return t != null && now - t.at <= STALE ? t : null;
        }
        if (t != null && now - t.at <= FRESH) return t;
        if ((seen = boss(level, p, now)) != null || (seen = looked(level, p, now)) != null) return seen;
        return t != null && now - t.at <= STALE ? t : null;
    }

    /** The nearest boss within 64 blocks, as a topic; or null. */
    private static Topic boss(ServerLevel level, ServerPlayer p, long now) {
        LivingEntity boss = null;
        double best = 64 * 64;
        for (Entity e : level.getEntities((Entity) null, new AABB(p.blockPosition()).inflate(64), e -> e instanceof LivingEntity le && le.isAlive() && WispBosses.bossLike(le))) {
            double d = e.distanceToSqr(p);
            if (d < best) {
                best = d;
                boss = (LivingEntity) e;
            }
        }
        return boss == null ? null : new Topic(Kind.BOSS, boss.getName().getString(), String.valueOf(net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(boss.getType())), now);
    }

    /** The living thing they are looking at, within 24 blocks, as a topic; or null. */
    private static Topic looked(ServerLevel level, ServerPlayer p, long now) {
        var eye = p.getEyePosition();
        var end = eye.add(p.getViewVector(1F).scale(24));
        var hit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(level, p, eye, end, p.getBoundingBox().expandTowards(p.getViewVector(1F).scale(24)).inflate(1),
                e -> e instanceof LivingEntity && !(e instanceof Wisp) && e.isAlive());
        if (hit != null) {
            Entity e = hit.getEntity();
            if (e instanceof ServerPlayer o) return new Topic(Kind.PLAYER, o.getGameProfile().getName(), o.getStringUUID(), now);
            return new Topic(kindOf(e.getType()), e.getName().getString(), String.valueOf(net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(e.getType())), now);
        }
        return null;
    }

    /** The message with "it" / "that" / "them" put as the topic, when that makes it a question the game answers ("what does it drop" after blazes); else null. */
    static String lean(ServerLevel level, ServerPlayer p, String text) {
        Topic top = TOPIC.get(p.getUUID());
        if (top == null || level.getGameTime() - top.at > FRESH || top.kind == Kind.PLAYER || top.kind == Kind.LORE) return null;
        String t = WispView.plain(text);
        String out = t.replaceFirst("\\b(?:it|that|them|they|those|this|him|her)\\b", Matcher.quoteReplacement(top.name.toLowerCase(Locale.ROOT)));
        return out.equals(t) || !WispAsk.asks(out) ? null : out;
    }

    // ---------------------------------------------------------------- answering

    static List<String> answer(ServerLevel level, ServerPlayer p, String text) {
        WispView.Ask a = WispView.read(text);
        if (a == null) return null;
        long now = level.getGameTime();
        return switch (a.about()) {
            case ME -> me(level, p, a.aspect(), now);
            case HERE -> here(level, p, a.what());
            case REF -> {
                Topic t = it(level, p, a.what());
                yield t == null ? WispMind.L(WispLines.say(p, "op_what")) : topic(level, p, t, a.aspect());
            }
            case NAMED -> named(level, p, a);
        };
    }

    private static List<String> me(ServerLevel level, ServerPlayer p, WispView.Aspect aspect, long now) {
        String id = switch (aspect) {
            case LOVE -> "op_me_love";
            case TRUST -> "op_me_trust";
            case ANNOY -> "op_me_annoy";
            case GOOD -> "op_me_good";
            case MAD -> "op_me_mad";
            default -> "op_me";
        };
        List<String> out = new ArrayList<>();
        out.add(WispLines.say(p, id));
        String why = because(p, now);
        if (why != null) out.add(why);
        return out;
    }

    /** One thing it remembers that its opinion rests on: a boss beaten together, a gift, a run of deaths, a cruelty, how new they are. */
    private static String because(ServerPlayer p, long now) {
        var r = p.getRandom();
        List<String> why = new ArrayList<>();
        String boss = null, gift = null, offence = null;
        int deaths = 0;
        for (var n : WispRecall.notes(p)) {
            if (!n.kind().equals("EVENT")) continue;
            switch (n.key()) {
                case "boss" -> boss = n.value();
                case "gift" -> gift = n.value();
                case "death" -> deaths++;
                default -> {
                    if (n.key().startsWith("off_")) offence = n.value();
                }
            }
        }
        if (boss != null) why.add(WispLines.say(p, "op_why_boss", "boss", boss));
        if (gift != null) why.add(WispLines.say(p, "op_why_gift", "item", gift.replaceFirst("^you gave me ", "")));
        if (deaths >= 3) why.add(WispLines.say(p, "op_why_deaths", "count", String.valueOf(deaths)));
        if (offence != null && WispFeelings.grudge(p, now) > 5) why.add(WispLines.say(p, "op_why_offence", "what", offence));
        long hours = p.getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.PLAY_TIME)) / 72000L;
        if (hours >= 10) why.add(WispLines.say(p, "op_why_time", "hours", String.valueOf(hours)));
        else if (hours < 2 && why.isEmpty() && r.nextFloat() < 0.3) why.add(WispLines.say(p, "op_why_new"));
        why.removeIf(java.util.Objects::isNull);
        return why.isEmpty() || r.nextFloat() < 0.25 ? null : why.get(r.nextInt(why.size()));
    }

    private static List<String> topic(ServerLevel level, ServerPlayer p, Topic t, WispView.Aspect aspect) {
        String name = t.name;
        switch (t.kind) {
            case PLAYER -> {
                return WispMind.L(WispLines.say(p, "op_player", "name", name));
            }
            case LORE, ITEM -> {
                String qa = WispQA.answer("what do you think about " + name, WispLines.temper(p), 0.7);
                return WispMind.L(qa != null ? qa.replace("{me}", WispRecall.call(p)) : WispLines.say(p, "op_thing", "name", name));
            }
            case BOSS -> {
                boolean beaten = false;
                try {
                    var type = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(net.minecraft.resources.ResourceLocation.parse(t.id));
                    beaten = type != null && WispProgress.felled(p, net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(type).getPath());
                } catch (RuntimeException ignored) {
                }
                return WispMind.L(WispLines.say(p, beaten ? "op_boss_beaten" : "op_boss", "name", name));
            }
            case HOSTILE -> {
                return WispMind.L(WispLines.say(p, "op_hostile", "name", name));
            }
            default -> {
                return WispMind.L(WispLines.say(p, aspect == WispView.Aspect.DANGER ? "op_harmless" : "op_passive", "name", name));
            }
        }
    }

    private static List<String> here(ServerLevel level, ServerPlayer p, String what) {
        if (what != null && what.matches("my .*|this build|the view|this view")) return WispMind.L(WispLines.say(p, what.contains("view") ? "op_view" : "op_build", "what", what.replaceFirst("^my ", "your ")));
        var biome = level.getBiome(p.blockPosition()).unwrapKey().map(k -> k.location()).orElse(null);
        String b = biome == null ? "here" : biomeName(biome);
        String id = level.dimension() == net.minecraft.world.level.Level.NETHER ? "op_here_nether" : level.dimension() == net.minecraft.world.level.Level.END ? "op_here_end"
                : p.getY() < 40 && !level.canSeeSky(p.blockPosition()) ? "op_here_cave" : "op_here";
        return WispMind.L(WispLines.say(p, id, "biome", b));
    }

    private static String biomeName(net.minecraft.resources.ResourceLocation id) {
        String key = "biome." + id.getNamespace() + "." + id.getPath();
        String s = net.minecraft.network.chat.Component.translatable(key).getString();
        return s.equals(key) ? id.getPath().replace('_', ' ') : s;
    }

    private static List<String> named(ServerLevel level, ServerPlayer p, WispView.Ask a) {
        ServerPlayer other = WispPlayers.named(p, WispTalk.tokens(a.what()));
        if (other != null) {
            note(p, Kind.PLAYER, other.getGameProfile().getName(), other.getStringUUID());
            String heard = WispHeart.opinion(p, other);                                       // what their wisp has told it
            return WispMind.L(heard != null ? heard : WispLines.say(p, "op_player", "name", other.getGameProfile().getName()));
        }
        EntityType<?> e = WispKnowledge.entity(a.what());
        if (e != null && e != EntityType.PLAYER) {
            note(p, e);
            String qa = WispQA.answer("what do you think about " + a.what(), WispLines.temper(p), 0.85);   // a written opinion of it, if there is one
            if (qa != null) return WispMind.L(qa.replace("{me}", WispRecall.call(p)));
            return topic(level, p, TOPIC.get(p.getUUID()), a.aspect());
        }
        return null;                                                                          // a thing it has no reading of: the Q&A may have a written one
    }

}
