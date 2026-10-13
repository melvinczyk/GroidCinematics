package com.groid.cinematics.lore.helvar.wisp;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.lore.helvar.wisp.WispTalk.Intent;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingConversionEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * What the Wisp does about how it feels. Regard and grudge live in {@link WispFeelings}; this is where they turn into behaviour:
 * <ul>
 * <li><b>Refusing</b>: a cool Wisp sometimes won't fetch or fly errands ("get it yourself for once"); a hurt one mostly won't; a fed-up one won't do anything
 * for them at all, and stops healing them.</li>
 * <li><b>The silent treatment</b>: once it is fed up it stops talking (idle chatter, remarks, answers) until they apologise or make it up to it.</li>
 * <li><b>Revenge</b> (config {@code wispRevenge}): canon has it hiding them from Helvar (it is not in his ledger, and he does not know it is there). Pushed far
 * enough it stops: first it warns them, then it lets them shine (their heat rises), and at worst one of his envoys finds them.</li>
 * <li><b>Offences</b> it sees (its wisp is out): killing villagers, traders, golems, pets or babies, attacking or killing players, taking from another
 * player's chests. It cannot be hit, and summoner scrolls are not held against anyone. And the kindnesses: breeding animals, curing a zombie villager, a
 * gift given to it (said: "here, have a cookie", or tossed to it).</li>
 * <li><b>Changes of heart</b>, said when they happen: it starts to like them, it adores them, it is cooling, hurt, done.</li>
 * </ul>
 */
public final class WispMoods {
    private WispMoods() {}

    private static final String SILENT = "GroidWispSilent", WARNED = "GroidWispRevengeWarned", REVENGE_AT = "GroidWispRevengeAt", ENVOY_AT = "GroidWispEnvoyAt", TIER = "GroidWispTierWas",
            OFFENCE_AT = "GroidWispOffenceAt", AVENGED = "GroidWispAvenged", GIFT_AT = "GroidWispGiftAt",
            BAND_PENDING = "GroidWispBandPending", BAND_DIR = "GroidWispBandDir", BAND_AT = "GroidWispBandAt_";
    private static final double HYST = 4, BAND_GAP = 20L * 60 * 30;                     // how far inside a band, and how long between telling them of the same one

    /** Things it will always hear, whatever it feels: being told to stop or go, an apology, a cry for help (answered or not is another matter), its status. */
    private static final Set<Intent> ALWAYS = EnumSet.of(Intent.STOP, Intent.PAUSE, Intent.RESUME, Intent.GOODBYE, Intent.GO_AWAY, Intent.SILENCE, Intent.NEVER, Intent.SORRY, Intent.INSULT,
            Intent.STATUS, Intent.FEEL, Intent.FORGET, Intent.THANKS, Intent.HELP, Intent.SETTINGS, Intent.UNDO, Intent.PRESENT, Intent.JUNK);

    static boolean silent(ServerPlayer p) {
        return p.getPersistentData().getBoolean(SILENT);
    }

    /**
     * Whether it does what it was asked, given how it feels: null if it will, else what it says instead (which may be nothing at all: "").
     * Asked from {@link WispMind#hear} after the snub check.
     */
    static String refuse(ServerPlayer p, Intent in, long now) {
        if (ALWAYS.contains(in) || in == Intent.UNKNOWN || !SOCIAL.contains(in)) return null;     // a real request is always done: how it feels shows in how it answers (grumble)
        var tier = WispFeelings.tier(p, now);
        var r = p.getRandom();
        if (silent(p)) return r.nextInt(3) == 0 ? "" : WispLines.say(p, "silent_still");        // mostly a "...", sometimes nothing at all
        switch (tier) {
            case COOL -> {
                if (r.nextFloat() < 0.25F) return WispLines.say(p, "refuse_cool");
            }
            case HURT -> {
                if (r.nextFloat() < 0.6F) return WispLines.say(p, "refuse_hurt");
            }
            case FED_UP -> {
                return WispLines.say(p, "refuse_fed_up");
            }
            default -> {
            }
        }
        return null;
    }

    /** Chatter, tricks and shows: the only things a cold Wisp turns down. Errands, answers and help it always gives (an assistant that sulks is useless). */
    static final Set<Intent> SOCIAL = EnumSet.of(Intent.CHAT, Intent.JOKE, Intent.HOWRU, Intent.LAUGH, Intent.HELLO, Intent.WHO, Intent.OPINION, Intent.TRICK, Intent.IMPRESSION, Intent.PHOTO,
            Intent.COLOR, Intent.ACK, Intent.LORE, Intent.MORE);

    private static final String[] GRUMBLE_COOL = {"Fine.", "Mm. Doing it.", "Since you asked.", "Okay. Not because I like you right now.", "Sure. Whatever."};
    private static final String[] GRUMBLE_HURT = {"I'll do it. I'm still sore, though.", "Doing it. Don't think this means we're fine.", "Fine. You could say sorry, you know.", "...Okay. For you. Again.",
            "I'm doing this with a frown. You can't see it. It's there."};
    private static final String[] GRUMBLE_FED = {"I'm only doing this because it's my job.", "Here. Don't talk to me.", "...Fine. Sorry would help, by the way.", "Doing it. Silently judging.", "*does it, dimly*"};

    /** What a cold Wisp mutters as it does a favour anyway (null when it feels fine, and most of the time when only cool). */
    static String grumble(ServerPlayer p, Intent in, long now) {
        if (ALWAYS.contains(in) || in == Intent.UNKNOWN || SOCIAL.contains(in)) return null;
        var r = p.getRandom();
        return switch (WispFeelings.tier(p, now)) {
            case COOL -> r.nextInt(3) == 0 ? GRUMBLE_COOL[r.nextInt(GRUMBLE_COOL.length)] : null;
            case HURT -> r.nextBoolean() ? GRUMBLE_HURT[r.nextInt(GRUMBLE_HURT.length)] : null;
            case FED_UP -> GRUMBLE_FED[r.nextInt(GRUMBLE_FED.length)];
            default -> null;
        };
    }

    /** Will it heal or save them right now (its reflexes and gifts)? A hurt Wisp half the time, a fed-up one not at all (it says so, now and then). */
    static boolean willHelp(ServerPlayer p, long now) {
        var tier = WispFeelings.tier(p, now);
        if (tier == WispFeelings.Tier.FED_UP || tier == WispFeelings.Tier.HURT && p.getRandom().nextBoolean()) {
            if (p.getRandom().nextInt(4) == 0) Wisps.remark(p, 0, 30, WispLines.say(p, "refuse_heal"));
            return false;
        }
        return true;
    }

    // ---------------------------------------------------------------- changes of heart, the silence, revenge (every few seconds per player, from Wisps.tick)

    static void tick(ServerLevel level, ServerPlayer p) {
        long now = level.getGameTime();
        CompoundTag d = p.getPersistentData();
        var tier = WispFeelings.tier(p, now);
        int was = d.contains(TIER) ? d.getInt(TIER) : tier.ordinal();
        d.putInt(TIER, tier.ordinal());
        if (tier.ordinal() != was) begin(p, was, tier);
        milestone(level, p, tier, now);
        // the silence ends once it is no longer fed up, or they said sorry
        if (silent(p) && (tier.ordinal() < WispFeelings.Tier.HURT.ordinal() || WispFeelings.apologisedLately(p, now))) d.remove(SILENT);
        if (d.getBoolean(AVENGED) && tier.ordinal() <= WispFeelings.Tier.NEUTRAL.ordinal()) {
            d.remove(AVENGED);
            say(level, p, WispLines.say(p, "forgive_after"));
        }
        revenge(level, p, now);
    }

    /**
     * A band was crossed. Nothing is said of it just yet: it waits until the regard is well inside the new band ({@link #settled}), so a number
     * wobbling over an edge does not make it fall for them and cool again every few minutes. Going quiet when done is the exception: that happens now.
     */
    private static void begin(ServerPlayer p, int from, WispFeelings.Tier to) {
        CompoundTag d = p.getPersistentData();
        if (to == WispFeelings.Tier.FED_UP) d.putBoolean(SILENT, true);
        d.putInt(BAND_PENDING, to.ordinal());
        d.putInt(BAND_DIR, to.ordinal() > from ? 1 : -1);                       // 1 cooling, -1 warming
    }

    /** Once it has settled into the band it crossed into, it says so: but not the same band more than once a half hour. */
    private static void milestone(ServerLevel level, ServerPlayer p, WispFeelings.Tier t, long now) {
        CompoundTag d = p.getPersistentData();
        if (!d.contains(BAND_PENDING)) return;
        if (d.getInt(BAND_PENDING) != t.ordinal()) {
            d.putInt(BAND_PENDING, -1);                                         // wobbled back out before settling: never mind
            return;
        }
        if (!settled(p, t, now)) return;
        boolean cooling = d.getInt(BAND_DIR) > 0;
        String id = switch (t) {
            case ADORES -> cooling ? null : "bond_adores";
            case FRIENDLY -> cooling ? null : "bond_friendly";
            case COOL -> cooling ? "tier_cool" : null;
            case HURT -> cooling ? "tier_hurt" : null;
            case FED_UP -> "tier_fed_up";
            default -> null;
        };
        d.putInt(BAND_PENDING, -1);
        if (id == null) return;
        String key = BAND_AT + t.name();
        // going quiet is never held back: a silence nobody explained is worse than one said twice
        if (t != WispFeelings.Tier.FED_UP && d.contains(key) && now - d.getLong(key) < BAND_GAP) return;
        d.putLong(key, now);
        say(level, p, WispLines.say(p, id));
        if (t == WispFeelings.Tier.FED_UP) {
            say(level, p, WispLines.say(p, "silent_start"));
            WispRecall.event(p, "fed_up", "you pushed me too far");
        }
        if (t == WispFeelings.Tier.ADORES) WispRecall.event(p, "adores", "the day I knew you were my favourite");
    }

    /** Some way inside the band, not right on its edge where the next point either way crosses back. */
    private static boolean settled(ServerPlayer p, WispFeelings.Tier t, long now) {
        double r = WispFeelings.regard(p, now);
        return switch (t) {
            case ADORES -> r >= 76 + HYST;
            case FRIENDLY -> r >= 26 + HYST;
            case NEUTRAL -> r >= -25 + HYST && r <= 25 - HYST;
            case COOL -> r <= -25 - HYST && r >= -50 + HYST;
            case HURT -> r <= -50 - HYST && r >= -75 + HYST;
            case FED_UP -> r <= -75 - HYST;
        };
    }

    /** Said by its wisp if it is out (raised for it if not, unless that would be absurd), else as a line in their action bar. */
    private static void say(ServerLevel level, ServerPlayer p, String line) {
        if (line == null || line.isEmpty()) return;
        Wisp w = Wisps.existing(level, p);
        if (w != null && !w.leaving()) w.tell(line, false);
        else p.displayClientMessage(Component.literal("Wisp: " + line).withStyle(ChatFormatting.AQUA), true);
    }

    /** Fed up and still being wronged: it warns once, then lets them shine for him; pushed further, an envoy. Rare, and each step has a long wait after it. */
    private static void revenge(ServerLevel level, ServerPlayer p, long now) {
        if (!CineConfig.WISP_REVENGE.get() || p.isCreative()) return;
        CompoundTag d = p.getPersistentData();
        var tier = WispFeelings.tier(p, now);
        double grudge = WispFeelings.grudge(p, now);
        boolean fresh = now - d.getLong(OFFENCE_AT) < 20L * 60 * 10;            // only while the wrong is recent: it is not a timer that goes off by itself
        if (!fresh || tier.ordinal() < WispFeelings.Tier.HURT.ordinal()) return;
        if (!d.getBoolean(WARNED)) {
            d.putBoolean(WARNED, true);
            say(level, p, WispLines.say(p, "revenge_warn"));
            return;
        }
        if (tier != WispFeelings.Tier.FED_UP || grudge < 50 || now - d.getLong(REVENGE_AT) < 20L * 60 * 20) return;
        if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD && level.dimension() != net.minecraft.world.level.Level.NETHER) return;     // his reach
        d.putLong(REVENGE_AT, now);
        d.putBoolean(AVENGED, true);
        if (grudge >= 75 && now - d.getLong(ENVOY_AT) > 20L * 60 * 60 * 2 && com.groid.cinematics.lore.helvar.RogueSummon.summon(level, p)) {
            d.putLong(ENVOY_AT, now);
            say(level, p, WispLines.say(p, "revenge_envoy"));
            WispRecall.event(p, "off_revenge", "I let him see you");
            return;
        }
        com.groid.cinematics.lore.helvar.army.SoulRiders.heat(p, 10 + p.getRandom().nextInt(10));
        say(level, p, WispLines.say(p, "revenge_heat"));
    }

    // ---------------------------------------------------------------- what it sees them do

    private static final Map<UUID, Long> NEXT = new HashMap<>();

    /** It saw them do something it hates: regard and grudge down, it says so, and it remembers. {@code sev}: 1 a wrong, 2 a cruelty. */
    static void offence(ServerPlayer p, String id, int sev, String memory, String... vars) {
        if (!(p.level() instanceof ServerLevel level) || p.isCreative()) return;
        long now = level.getGameTime();
        Long next = NEXT.get(p.getUUID());
        Wisp w = Wisps.existing(level, p);
        if (w == null || w.leaving()) return;                                         // it only knows what it sees
        p.getPersistentData().putLong(OFFENCE_AT, now);
        WispFeelings.wound(p, sev, now);
        if (memory != null) WispRecall.event(p, "off_" + id, memory);
        if (next != null && now < next) return;                                      // it said its piece a moment ago
        NEXT.put(p.getUUID(), now + 20 * 8);
        String line = WispLines.say(p, "off_" + id, vars);
        if (line != null) w.tell(line, true);
    }

    static void kind(ServerPlayer p, String id, double by, String... vars) {
        if (!(p.level() instanceof ServerLevel level)) return;
        Wisp w = Wisps.existing(level, p);
        if (w == null || w.leaving()) return;
        WispFeelings.kindness(p, by, level.getGameTime());
        Long next = NEXT.get(p.getUUID());
        if (next != null && level.getGameTime() < next) return;
        NEXT.put(p.getUUID(), level.getGameTime() + 20 * 30);
        String line = WispLines.say(p, "kind_" + id, vars);
        if (line != null) w.tell(line, false);
    }

    private static ServerPlayer culprit(Entity e) {
        return e instanceof ServerPlayer sp ? sp : e instanceof net.minecraft.world.entity.projectile.Projectile pr && pr.getOwner() instanceof ServerPlayer sp ? sp : null;
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        ServerPlayer p = culprit(e.getSource().getEntity());
        LivingEntity v = e.getEntity();
        if (p == null || v == p) return;
        if (v instanceof ServerPlayer other) offence(p, "pvp_kill", 2, "you killed " + other.getGameProfile().getName(), "you", other.getGameProfile().getName());
        else if (v instanceof Villager vi && !vi.isBaby()) offence(p, "villager", 2, "you killed a villager");
        else if (v instanceof Villager) offence(p, "baby", 2, "you killed a baby villager");
        else if (v instanceof WanderingTrader) offence(p, "trader", 1, "you killed a wandering trader");
        else if (v instanceof AbstractGolem g && g.getType() != net.minecraft.world.entity.EntityType.SHULKER && g.getTarget() != p)        // not one that was trying to kill them
            offence(p, "golem", 1, "you killed a golem");
        else if (v instanceof TamableAnimal t && t.isTame()) offence(p, "pet", 2, "you killed someone's " + t.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT));
        else if (v instanceof Animal a && a.isBaby()) offence(p, "baby", 1, "you killed a baby " + a.getType().getDescription().getString().toLowerCase(java.util.Locale.ROOT));
        else if (v instanceof net.minecraft.world.entity.animal.allay.Allay || v instanceof net.minecraft.world.entity.animal.axolotl.Axolotl && v.hasCustomName()) offence(p, "cruel", 1, "you killed something harmless");
    }

    private static final Map<UUID, Long> HIT = new HashMap<>();

    @SubscribeEvent
    public static void attacked(LivingAttackEvent e) {
        ServerPlayer p = culprit(e.getSource().getEntity());
        if (p == null || e.getEntity() == p || p.level().isClientSide) return;
        long now = p.level().getGameTime();
        Long last = HIT.get(p.getUUID());
        if (last != null && now - last < 20 * 6) return;                                      // one swing counts once, not every tick of it
        if (e.getEntity() instanceof ServerPlayer other && !other.isCreative() && other.isAlive()) {
            HIT.put(p.getUUID(), now);
            offence(p, "pvp_hit", 1, null, "you", other.getGameProfile().getName());
        }
    }

    @SubscribeEvent
    public static void bred(BabyEntitySpawnEvent e) {
        if (e.getCausedByPlayer() instanceof ServerPlayer p) kind(p, "breed", 1);
    }

    @SubscribeEvent
    public static void cured(LivingConversionEvent.Post e) {
        if (!(e.getEntity() instanceof net.minecraft.world.entity.monster.ZombieVillager) || !(e.getOutcome() instanceof Villager) || !(e.getEntity().level() instanceof ServerLevel level)) return;
        Player p = level.getNearestPlayer(e.getEntity(), 16);
        if (p instanceof ServerPlayer sp) {
            kind(sp, "cure", 4);
            WispRecall.event(sp, "kind_cure", "you cured a zombie villager");
        }
    }

    /** Things it takes as a gift (by item path). Once every ten minutes it takes one and is touched. */
    private static final Set<String> GIFTS = Set.of("poppy", "dandelion", "blue_orchid", "allium", "azure_bluet", "red_tulip", "orange_tulip", "white_tulip", "pink_tulip", "oxeye_daisy", "cornflower", "lily_of_the_valley",
            "sunflower", "lilac", "rose_bush", "peony", "torchflower", "pitcher_plant", "pink_petals", "spore_blossom", "glow_berries", "sweet_berries", "cookie", "cake", "glowstone_dust", "glowstone", "amethyst_shard",
            "honeycomb", "honey_bottle", "diamond", "emerald", "glow_ink_sac", "lantern", "soul_lantern", "torch", "sea_lantern", "shroomlight", "pumpkin_pie", "golden_apple", "nether_star", "heart_of_the_sea", "music_disc_cat");
    private static final Set<String> FLOWER_WORDS = Set.of("flower", "flowers", "bouquet", "blossom", "petal", "petals");

    /** Treats from any mod, by a word in the item's id: sweets, cakes, candies, glowing and soulful things ("banshee powder"). */
    private static final java.util.List<String> TREAT_WORDS = java.util.List.of("cookie", "cake", "candy", "candies", "sweet", "chocolate", "pie", "muffin", "donut", "doughnut", "cupcake", "lollipop", "toffee", "fudge",
            "caramel", "marshmallow", "pudding", "tart", "honey", "berry", "berries", "glow", "banshee", "ecto", "soul_", "wisp", "lumen", "firefly", "crystal", "star", "macaron", "brownie", "icecream", "ice_cream", "sundae", "jelly");

    static boolean isGift(net.minecraft.world.item.ItemStack s) {
        var id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(s.getItem());
        if (s.isEmpty() || id == null) return false;
        if (GIFTS.contains(id.getPath()) || s.is(net.minecraft.tags.ItemTags.FLOWERS)) return true;
        if (s.isDamageableItem()) return false;                                               // "crystal sword" is not a treat
        for (String w : TREAT_WORDS) if (id.getPath().contains(w)) return true;
        return false;
    }

    /** What they just dropped near it (theirs, on the ground, within 6 blocks, in the last half minute), newest first. */
    static java.util.List<net.minecraft.world.entity.item.ItemEntity> dropped(ServerPlayer p) {
        var l = p.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(6), it -> it.isAlive() && it.tickCount < 20 * 30 && it.getOwner() == p && !it.getItem().isEmpty());
        l.sort((a, b) -> Integer.compare(a.tickCount, b.tickCount));
        return l;
    }

    /** Right-clicked holding something it likes (rarely possible, as it floats beside them; saying it or tossing it is the usual way). */
    static boolean gift(Wisp w, ServerPlayer p) {
        var held = p.getMainHandItem();
        if (!isGift(held) || !p.getUUID().equals(w.owner())) return false;
        w.tell(accept(w, p, held, !p.isCreative()), true);
        return true;
    }

    /**
     * A gift said: "here, have a cookie", "this is for you", "I brought you a flower". The thing named (a flower, a cookie, a diamond in their inventory),
     * else what they hold. Something it cannot take is thanked for and left with them.
     */
    static java.util.List<String> present(Wisp w, ServerPlayer p, String text) {
        java.util.List<String> toks = WispTalk.tokens(text);
        net.minecraft.world.item.ItemStack pick = null;
        boolean flower = false;
        for (String t : toks) flower |= FLOWER_WORDS.contains(t) || FLOWER_WORDS.contains(t + "s");
        var inv = p.getInventory();
        java.util.List<net.minecraft.world.item.ItemStack> order = new java.util.ArrayList<>();
        order.add(p.getMainHandItem());
        order.add(p.getOffhandItem());
        order.addAll(inv.items);
        for (var s : order) {
            if (!isGift(s)) continue;
            if (flower && s.is(net.minecraft.tags.ItemTags.FLOWERS)) { pick = s; break; }
            java.util.List<String> q = new java.util.ArrayList<>();
            for (String t : toks) if (t.length() >= 4 && WispItems.matches(s.getItem(), java.util.List.of(t))) q.add(t);
            if (!q.isEmpty()) { pick = s; break; }
        }
        var held = p.getMainHandItem();
        if (pick == null && isGift(held)) pick = held;
        if (pick == null) {                                                                    // dropped for it: "here wisp, this is for you"
            var ground = dropped(p);
            for (var it : ground) {
                if (!isGift(it.getItem())) continue;
                var stack = it.getItem();
                String line = accept(w, p, stack, true);
                if (stack.isEmpty()) it.discard();
                else it.setItem(stack);
                return java.util.List.of(line);
            }
            if (!ground.isEmpty()) {
                String name = ground.get(0).getItem().getHoverName().getString().toLowerCase(java.util.Locale.ROOT);
                return java.util.List.of(pick(p.getRandom(), "Thanks, but I don't want that. The " + name + " is all yours.", "Aw. That's sweet. But a " + name + "? No. Treats, flowers, shiny things.",
                        "I'm going to leave the " + name + " where it is. Try a cookie."));
            }
        }
        if (pick == null) {
            if (held.isEmpty()) return java.util.List.of(p.getRandom().nextBoolean() ? "That's sweet. But your hands are empty. Is it an invisible gift?" : "For me? ...I don't see anything. Hold it, or toss it to me.");
            String name = held.getHoverName().getString().toLowerCase(java.util.Locale.ROOT);
            return java.util.List.of(p.getRandom().nextBoolean() ? "That's kind of you. But I can't hold a " + name + ". Something that glows? A flower? A cookie?" : "Thank you, really. Keep the " + name + ", though. I like shiny things, flowers and cookies.");
        }
        return java.util.List.of(accept(w, p, pick, !p.isCreative()));
    }

    /** What it says to a gift; {@code take}: one is taken from that stack (a tossed one is taken from the ground). */
    static String accept(Wisp w, ServerPlayer p, net.minecraft.world.item.ItemStack held, boolean take) {
        long now = p.level().getGameTime();
        long wait = WispFeelings.tier(p, now) == WispFeelings.Tier.ADORES ? 20L * 60 * 6 : 20L * 60 * 10;          // a treat now and then, not a feeding machine
        if (now - p.getPersistentData().getLong(GIFT_AT) < wait)
            return p.getRandom().nextBoolean() ? "You already gave me something. Keep that one. I'm still glowing about the last." : "Save it. I'm still admiring the other one.";
        p.getPersistentData().putLong(GIFT_AT, now);
        String name = held.getHoverName().getString();
        net.minecraft.world.item.ItemStack given = held.copy();
        if (take) held.shrink(1);
        boolean unprompted = WispHeart.treated(p, now);                                       // given before it hinted: that means more
        WispFeelings.kindness(p, unprompted ? 3 : 1.8, now);
        if (WispFeelings.grudge(p, now) > 0) WispFeelings.apology(p, now);                  // a gift is a kind of sorry
        WispRecall.event(p, "gift", "you gave me " + name.toLowerCase(java.util.Locale.ROOT));
        ((ServerLevel) p.level()).sendParticles(net.minecraft.core.particles.ParticleTypes.HEART, w.getX(), w.getY() + 0.5, w.getZ(), 5, 0.3, 0.3, 0.3, 0.02);
        w.show(given, 20 * 6);                                                                  // holds it up for all to see
        if (!w.busy()) w.trick("dance");                                                     // a little dance for it
        String line = unprompted && p.getRandom().nextBoolean() ? WispLines.say(p, "treat_unprompted", "item", name.toLowerCase(java.util.Locale.ROOT)) : WispLines.say(p, "kind_gift", "item", name);
        return line != null ? line : "For me? ...Thank you. I'll keep it. Somewhere. I don't have pockets.";
    }

    private static String pick(net.minecraft.util.RandomSource r, String... s) {
        return s[r.nextInt(s.length)];
    }

    private record Toss(net.minecraft.world.entity.item.ItemEntity item, UUID player, long until) {}

    private static final java.util.List<Toss> TOSSED = new java.util.ArrayList<>();

    /** A gift tossed to it (dropped while looking at it, within a few blocks): it catches it. Anything else dropped is none of its business. */
    @SubscribeEvent
    public static void tossed(net.minecraftforge.event.entity.item.ItemTossEvent e) {
        if (!(e.getPlayer() instanceof ServerPlayer p) || !(p.level() instanceof ServerLevel level) || !isGift(e.getEntity().getItem())) return;
        Wisp w = Wisps.existing(level, p);
        if (w == null || w.leaving()) return;
        var eye = p.getEyePosition();
        var to = w.position().add(0, w.getBbHeight() / 2, 0).subtract(eye);
        double d = to.length();
        if (d > 6 || d < 1e-3 || p.getLookAngle().dot(to.scale(1 / d)) < Math.cos(Math.toRadians(d < 2 ? 40 : 25))) return;
        TOSSED.add(new Toss(e.getEntity(), p.getUUID(), level.getGameTime() + 20));
    }

    /** Catches what was tossed to it (a moment after, so the throw is seen). From the server tick. */
    static void catches(net.minecraft.server.MinecraftServer server) {
        if (TOSSED.isEmpty()) return;
        for (var it = TOSSED.iterator(); it.hasNext(); ) {
            Toss t = it.next();
            if (t.item.tickCount < 4 && t.item.isAlive()) continue;
            it.remove();
            ServerPlayer p = server.getPlayerList().getPlayer(t.player);
            if (p == null || !t.item.isAlive() || t.item.level() != p.level() || p.level().getGameTime() > t.until) continue;
            Wisp w = Wisps.existing((ServerLevel) p.level(), p);
            if (w == null || w.leaving()) continue;
            var stack = t.item.getItem();
            String line = accept(w, p, stack, true);
            if (stack.isEmpty()) t.item.discard();
            else t.item.setItem(stack);
            w.reply(java.util.List.of(line));
        }
    }

    // taking from another player's chests: counted when it was opened and when it is closed again
    private record Peek(BlockPos pos, UUID owner, int count, long at) {}

    private static final Map<UUID, Peek> PEEK = new HashMap<>();

    @SubscribeEvent
    public static void opened(PlayerInteractEvent.RightClickBlock e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(p.level() instanceof ServerLevel level) || p.isShiftKeyDown()) return;
        BlockEntity be = level.getBlockEntity(e.getPos());
        if (be == null || !WispItems.storage(be)) return;
        UUID owner = WispOwned.get(level).owner(level, e.getPos());
        if (owner == null || owner.equals(p.getUUID())) return;
        PEEK.put(p.getUUID(), new Peek(e.getPos().immutable(), owner, count(be), level.getGameTime()));
    }

    @SubscribeEvent
    public static void closed(PlayerContainerEvent.Close e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(p.level() instanceof ServerLevel level)) return;
        Peek pk = PEEK.remove(p.getUUID());
        if (pk == null || level.getGameTime() - pk.at > 20 * 60 * 5) return;
        BlockEntity be = level.getBlockEntity(pk.pos);
        if (be == null || count(be) >= pk.count) return;
        ServerPlayer owner = level.getServer().getPlayerList().getPlayer(pk.owner);
        String name = owner != null ? owner.getGameProfile().getName() : "someone";
        offence(p, "steal", 1, "you took from " + name + "'s chest", "you", name);
    }

    private static int count(BlockEntity be) {
        var h = WispItems.handler(be);
        int n = 0;
        if (h != null) for (int i = 0; i < h.getSlots(); i++) n += h.getStackInSlot(i).getCount();
        return n;
    }
}
