package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerXpEvent;
import net.minecraftforge.event.entity.player.TradeWithVillagerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * The Wisp noticing things without being told: the sun going down, a biome it has never seen them in, three nights without sleep, Bad Omen and raids,
 * freezing, a dark night with no light in hand, a storm rolling in, hours of play, a pack full of valuables, a tired elytra, a skeleton drawing on them, a friend
 * hurt or killed, a trade, an enchantment, a brew, a catch, a spawner, sunrise after a long night. Each has its own long wait so none of it nags; all of it goes
 * through {@link Wisps#remarkAs} (so "stop commenting" and a quiet or sulking Wisp silence it). Also: a welcome back after time away, and now and then
 * something the player once told it ({@link WispRecall#callback}).
 */
public final class WispDirector {
    private WispDirector() {}

    private static final String CD = "GroidWispDir_", BIOMES = "GroidWispBiomes", WAS_NIGHT = "GroidWispDirNight", WAS_THUNDER = "GroidWispDirThunder", SPAWNER_AT = "GroidWispDirSpawner",
            ADORE_AT = "GroidWispAdoreAt";
    private static final Map<UUID, Long> JOINED = new HashMap<>(), WELCOME = new HashMap<>();
    private static final Map<UUID, String> WELCOME_LINE = new HashMap<>();

    /** Says the line for {@code id} if its own wait is over (game minutes); true if it was said. */
    private static boolean once(ServerPlayer p, String id, int minutes, String... vars) {
        CompoundTag d = p.getPersistentData();
        long now = p.level().getGameTime();
        if (now < d.getLong(CD + id)) return false;
        String line = WispLines.say(p, id, vars);
        if (line == null || !Wisps.remarkAs(WispBrain.QUIPS, p, 0.15, 45, line)) return false;
        d.putLong(CD + id, now + 20L * 60 * minutes);
        return true;
    }

    /** Every two seconds per player (from {@link Wisps#tick}). */
    static void tick(ServerLevel level, ServerPlayer p) {
        if (p.isCreative() || WispMoods.silent(p)) return;
        long now = level.getGameTime();
        CompoundTag d = p.getPersistentData();
        // a welcome back, a little after they arrive
        Long w = WELCOME.get(p.getUUID());
        if (w != null && System.currentTimeMillis() >= w) {
            WELCOME.remove(p.getUUID());
            String line = WELCOME_LINE.remove(p.getUUID());
            if (line != null) Wisps.remarkAs(WispBrain.CHATTER, p, 0.9, 20, line);
            return;
        }
        boolean surface = level.canSeeSky(p.blockPosition());
        long day = level.getDayTime() % 24000;
        boolean night = day >= 12800 && day < 23200;
        // the sun going down, and coming back up after they lasted the night
        if (level.dimension() == Level.OVERWORLD) {
            boolean wasNight = d.getBoolean(WAS_NIGHT);
            if (night != wasNight) {
                d.putBoolean(WAS_NIGHT, night);
                if (night && surface && day < 13600) once(p, "dir_nightfall", 60);
                else if (!night && surface) once(p, "dir_good_morning", 60);
            }
            boolean thunder = level.isThundering();
            if (thunder && !d.getBoolean(WAS_THUNDER) && surface) once(p, "dir_thunder", 30);
            d.putBoolean(WAS_THUNDER, thunder);
            if (night && surface && level.getBrightness(LightLayer.BLOCK, p.blockPosition()) < 3 && !holdsLight(p)) once(p, "dir_dark_night", 90);
            if (p.getStats().getValue(Stats.CUSTOM.get(Stats.TIME_SINCE_REST)) > 72000 && night) once(p, "dir_phantoms", 120);
        }
        // a biome it has not seen them in before
        ResourceLocation biome = level.getBiome(p.blockPosition()).unwrapKey().map(k -> k.location()).orElse(null);
        if (biome != null) {
            var seen = d.getList(BIOMES, net.minecraft.nbt.Tag.TAG_STRING);
            String b = biome.toString();
            boolean known = false;
            for (int i = 0; i < seen.size() && !known; i++) known = seen.getString(i).equals(b);
            if (!known) {
                if (seen.size() < 400) seen.add(net.minecraft.nbt.StringTag.valueOf(b));
                d.put(BIOMES, seen);
                if (seen.size() > 1) {
                    String key = "biome." + biome.getNamespace() + "." + biome.getPath(), name = net.minecraft.network.chat.Component.translatable(key).getString();
                    once(p, "dir_new_biome", 3, "biome", name.equals(key) ? biome.getPath().replace('_', ' ') : name);
                }
            }
        }
        if (p.hasEffect(MobEffects.BAD_OMEN)) once(p, "dir_bad_omen", 60);
        if (level.getRaidAt(p.blockPosition()) != null) once(p, "dir_raid", 30);
        if (p.isInPowderSnow && p.getTicksFrozen() > 60) once(p, "dir_powder_snow", 10);
        ItemStack chest = p.getItemBySlot(EquipmentSlot.CHEST);
        if (chest.is(Items.ELYTRA) && chest.getMaxDamage() - chest.getDamageValue() < 40) once(p, "dir_elytra", 20);
        for (AbstractSkeleton s : level.getEntitiesOfClass(AbstractSkeleton.class, p.getBoundingBox().inflate(16), s -> s.getTarget() == p && s.isAggressive())) {
            once(p, "dir_skeleton", 15);
            break;
        }
        // hours of play (this session)
        Long joined = JOINED.get(p.getUUID());
        if (joined != null && System.currentTimeMillis() - joined > 2 * 3_600_000L) once(p, "dir_long_session", 120);
        // carrying a fortune
        int diamonds = 0, netherite = 0;
        for (ItemStack s : p.getInventory().items) {
            if (s.is(Items.DIAMOND) || s.is(Items.DIAMOND_BLOCK)) diamonds += s.is(Items.DIAMOND_BLOCK) ? s.getCount() * 9 : s.getCount();
            if (s.is(Items.NETHERITE_INGOT) || s.is(Items.ANCIENT_DEBRIS) || s.is(Items.NETHERITE_SCRAP)) netherite += s.getCount();
        }
        if (diamonds >= 24) once(p, "dir_rich", 60, "item", "diamonds");
        else if (netherite >= 4) once(p, "dir_rich", 60, "item", "netherite");
        // a spawner close by (looked for every half minute)
        if (now >= d.getLong(SPAWNER_AT)) {
            d.putLong(SPAWNER_AT, now + 600);
            BlockPos at = p.blockPosition();
            outer:
            for (int x = -12; x <= 12; x += 2) for (int y = -6; y <= 6; y += 2) for (int z = -12; z <= 12; z += 2)
                if (level.getBlockEntity(at.offset(x, y, z)) instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity) {
                    once(p, "dir_spawner", 30);
                    break outer;
                }
        }
        // a friend near and hurt
        for (ServerPlayer o : level.players()) if (o != p && o.isAlive() && o.distanceTo(p) < 24 && o.getHealth() < o.getMaxHealth() * 0.3F) {
            once(p, "dir_friend_hurt", 10, "you", o.getGameProfile().getName());
            break;
        }
        if (level.getServer().getPlayerCount() == 1 && joined != null && System.currentTimeMillis() - joined > 15 * 60_000L) once(p, "dir_alone", 240);
        // something they told it, once in a long while, at a quiet moment
        if (p.getRandom().nextInt(90) == 0 && !WispFights.inFight(p, now)) {
            String m = WispRecall.callback(p);
            if (m != null) Wisps.remarkAs(WispBrain.CHATTER, p, 0.1, 60, m);
        }
        adoring(level, p, d, now);
    }

    /**
     * Now and then, for a player it adores, a small thing done for no reason at all: a kindness nobody asked for. Never while they are fighting or badly hurt,
     * and rarely enough that it stays a surprise.
     */
    private static void adoring(ServerLevel level, ServerPlayer p, CompoundTag d, long now) {
        if (now < d.getLong(ADORE_AT) || p.getRandom().nextInt(300) != 0) return;
        if (WispFeelings.tier(p, now) != WispFeelings.Tier.ADORES) return;
        if (WispFights.inFight(p, now) || p.getHealth() < p.getMaxHealth() * 0.5F) return;
        Wisp w = Wisps.existing(level, p);
        if (w == null || w.busy()) return;
        if (p.getRandom().nextInt(4) == 3) {
            ItemStack s = new ItemStack(switch (p.getRandom().nextInt(4)) { case 0 -> Items.POPPY; case 1 -> Items.DANDELION; case 2 -> Items.TORCH; default -> Items.SWEET_BERRIES; });
            if (!p.getInventory().add(s)) return;                                                               // no room: it lets the moment go
            w.tell(WispLines.say(p, "adore_gift", "value", s.getHoverName().getString()), true);
        } else {
            if (p.getRandom().nextBoolean()) level.sendParticles(net.minecraft.core.particles.ParticleTypes.HEART, w.getX(), w.getY() + 0.4, w.getZ(), 5, 0.3, 0.3, 0.3, 0.02);
            w.tell(WispLines.say(p, "adore_act"), true);
        }
        d.putLong(ADORE_AT, now + 20L * 60 * (10 + p.getRandom().nextInt(20)));
    }

    private static boolean holdsLight(ServerPlayer p) {
        for (ItemStack s : new ItemStack[]{p.getMainHandItem(), p.getOffhandItem()}) {
            var id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(s.getItem());
            if (id != null && (id.getPath().contains("torch") || id.getPath().contains("lantern") || id.getPath().contains("glowstone") || id.getPath().contains("shroomlight") || id.getPath().contains("light")))
                return true;
        }
        return false;
    }

    // ---------------------------------------------------------------- events

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        JOINED.put(p.getUUID(), System.currentTimeMillis());
        long seen = WispRecall.lastSeen(p);
        if (seen > 0) {
            String line = WispRecall.welcome(p, System.currentTimeMillis() - seen);
            if (line != null) {
                WELCOME.put(p.getUUID(), System.currentTimeMillis() + 15_000L);
                WELCOME_LINE.put(p.getUUID(), line);
            }
        }
        WispRecall.seen(p);
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) WispRecall.seen(p);
        JOINED.remove(e.getEntity().getUUID());
        WELCOME.remove(e.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void someoneDied(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer dead) || !(dead.level() instanceof ServerLevel level)) return;
        for (ServerPlayer o : level.players()) if (o != dead && o.distanceTo(dead) < 64) once(o, "dir_friend_died", 5, "you", dead.getGameProfile().getName());
        // its own player: dying again and again worries it
        String by = e.getSource().getEntity() == null ? null : e.getSource().getEntity().getName().getString();
        WispRecall.event(dead, "death", "you died" + (by != null ? " to " + by : ""));
        WispDeeds.record(dead, "death", by != null ? by : "something", dead.blockPosition());       // where it happened, for later
        long recent = 0;
        for (var n : WispRecall.notes(dead)) if (n.kind().equals("EVENT") && n.key().equals("death") && System.currentTimeMillis() - n.at() < 30 * 60_000L) recent++;
        if (recent >= 3) once(dead, "wisp_worried", 30);
    }

    @SubscribeEvent
    public static void traded(TradeWithVillagerEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) once(p, "dir_trade", 40);
    }

    @SubscribeEvent
    public static void fished(ItemFishedEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && !e.getDrops().isEmpty()) once(p, "dir_fish", 20, "item", e.getDrops().get(0).getHoverName().getString());
    }

    @SubscribeEvent
    public static void brewed(net.minecraftforge.event.brewing.PlayerBrewedPotionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) once(p, "dir_brew", 40);
    }

    /** Levels spent at an enchanting table: an enchantment. */
    @SubscribeEvent
    public static void enchanted(PlayerXpEvent.LevelChange e) {
        if (e.getLevels() < 0 && e.getEntity() instanceof ServerPlayer p && p.containerMenu instanceof net.minecraft.world.inventory.EnchantmentMenu m) {
            ItemStack it = m.getSlot(0).getItem();
            once(p, "dir_enchant", 20, "item", it.isEmpty() ? "that" : it.getHoverName().getString());
        }
    }
}
