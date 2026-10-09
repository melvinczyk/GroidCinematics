package com.groid.cinematics.lore.helvar;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.net.CineNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Helvar's standard-bearers: now and then an undead mob walks out of the dark with his banner (the closed eye) on its back. It is tougher,
 * empowers the undead near it, and raises more of the kept to fight beside it. When it falls, its soul puffs away, so does everything it
 * raised, and the fall is written in the ledger on the screen of whoever is near.
 */
public final class Bearers {
    public static final String TAG = "GroidBanner", KEPT = "GroidKept", KEPT_UNTIL = "GroidKeptUntil";
    private static final UUID HEALTH = UUID.fromString("5b2c9a64-6a0e-4a3b-9d6e-1c1e7f0a1101"), DAMAGE = UUID.fromString("5b2c9a64-6a0e-4a3b-9d6e-1c1e7f0a1102");
    private static final int MAX_KEPT = 6, KEPT_LIFE = 20 * 70;

    /** Entity types that may carry the banner (only those installed matter). */
    private static final Set<String> HOSTS = Set.of(
            "minecraft:zombie", "minecraft:skeleton", "minecraft:wither_skeleton", "minecraft:husk", "minecraft:stray", "minecraft:zombie_villager",
            "mutantmonsters:mutant_zombie", "mutantmonsters:mutant_skeleton", "mutantmore:mutant_wither_skeleton", "mutantmore:mutant_husk",
            "mutantmore:mutant_jungle_zombie", "mutantmore:mutant_frozen_zombie", "legendary_monsters:beheaded_knight", "legendary_monsters:resurrected_knight",
            "cataclysm:aptrgangr");

    private static final Set<Mob> BEARERS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Mob> KEPT_SET = Collections.newSetFromMap(new WeakHashMap<>());

    private Bearers() {}

    private static String id(LivingEntity e) {
        ResourceLocation k = ForgeRegistries.ENTITY_TYPES.getKey(e.getType());
        return k == null ? "" : k.toString();
    }

    public static boolean isBearer(LivingEntity e) {
        return e.getPersistentData().getBoolean(TAG);
    }

    @SubscribeEvent
    public static void spawned(MobSpawnEvent.FinalizeSpawn e) {
        MobSpawnType t = e.getSpawnType();
        if (t != MobSpawnType.NATURAL && t != MobSpawnType.CHUNK_GENERATION && t != MobSpawnType.STRUCTURE) return;
        Mob m = e.getEntity();
        if (!CineConfig.ENABLED.get() || e.getLevel().getDifficulty() == Difficulty.PEACEFUL || !HOSTS.contains(id(m))) return;
        double chance = CineConfig.BANNER_CHANCE.get() * (m.level().dimension() == Level.NETHER ? 2 : 1);
        if (chance <= 0 || m.getRandom().nextDouble() >= chance) return;
        raise(m);
    }

    /** Gives the mob the banner: tougher, and marked for the client. */
    public static void raise(Mob m) {
        m.getPersistentData().putBoolean(TAG, true);
        m.addEffect(new MobEffectInstance(HelvarEffects.BANNER.get(), MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
        var hp = m.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null && hp.getModifier(HEALTH) == null) {
            hp.addPermanentModifier(new AttributeModifier(HEALTH, "helvar_banner", 0.6, AttributeModifier.Operation.MULTIPLY_BASE));
            m.setHealth(m.getMaxHealth());
        }
        var dmg = m.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmg != null && dmg.getModifier(DAMAGE) == null) dmg.addPermanentModifier(new AttributeModifier(DAMAGE, "helvar_banner", 0.25, AttributeModifier.Operation.MULTIPLY_BASE));
        BEARERS.add(m);
    }

    @SubscribeEvent
    public static void joined(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide() || !(e.getEntity() instanceof Mob m)) return;
        if (isBearer(m)) BEARERS.add(m);
        if (m.getPersistentData().contains(KEPT_UNTIL)) KEPT_SET.add(m);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        for (Mob m : new ArrayList<>(BEARERS)) {
            if (m.isRemoved() || !m.isAlive()) { BEARERS.remove(m); continue; }
            if (m.tickCount % 40 != 7 || !(m.level() instanceof ServerLevel level) || !(m.getTarget() instanceof Player p) || !p.isAlive()) continue;
            empower(level, m);
            long now = level.getGameTime();
            if (now >= m.getPersistentData().getLong("GroidNextRaise") && m.distanceToSqr(p) < 24 * 24) {
                if (raiseKept(level, m, p)) m.getPersistentData().putLong("GroidNextRaise", now + 20 * (14 + m.getRandom().nextInt(10)));
            }
        }
        for (Mob m : new ArrayList<>(KEPT_SET)) {
            if (m.isRemoved() || !m.isAlive()) { KEPT_SET.remove(m); continue; }
            if (m.level() instanceof ServerLevel level && level.getGameTime() >= m.getPersistentData().getLong(KEPT_UNTIL)) puff(level, m);
        }
    }

    /** The bearer's presence: undead near it hit harder and take less. */
    private static void empower(ServerLevel level, Mob bearer) {
        for (Mob o : level.getEntitiesOfClass(Mob.class, bearer.getBoundingBox().inflate(10, 4, 10), o -> o != bearer && o.getMobType() == MobType.UNDEAD && o.isAlive())) {
            o.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120, 0, true, false));
            o.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 0, true, false));
        }
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, bearer.getX(), bearer.getY() + bearer.getBbHeight() + 0.4, bearer.getZ(), 3, 0.2, 0.1, 0.2, 0.01);
    }

    /** The scroll: raises a few of the kept beside the bearer (undead only), up to a cap. */
    private static boolean raiseKept(ServerLevel level, Mob bearer, Player target) {
        UUID me = bearer.getUUID();
        long mine = KEPT_SET.stream().filter(k -> k.isAlive() && me.toString().equals(k.getPersistentData().getString("GroidKeptBy"))).count();
        if (mine >= MAX_KEPT) return false;
        boolean nether = level.dimension() == Level.NETHER;
        String[] pool = nether ? new String[]{"minecraft:wither_skeleton", "minecraft:wither_skeleton", "minecraft:skeleton"} : new String[]{"minecraft:zombie", "minecraft:skeleton", "minecraft:zombie"};
        int n = Math.min(2 + (nether ? 1 : 0), (int) (MAX_KEPT - mine));
        int made = 0;
        for (int i = 0; i < n; i++) {
            EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(pool[bearer.getRandom().nextInt(pool.length)]));
            if (type == null || !(type.create(level) instanceof Mob k)) continue;
            double a = bearer.getRandom().nextDouble() * Math.PI * 2, r = 2 + bearer.getRandom().nextDouble() * 2;
            BlockPos at = BlockPos.containing(bearer.getX() + Math.cos(a) * r, bearer.getY(), bearer.getZ() + Math.sin(a) * r);
            if (!level.getBlockState(at).getCollisionShape(level, at).isEmpty() || !level.getBlockState(at.above()).getCollisionShape(level, at.above()).isEmpty()) at = bearer.blockPosition();
            k.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, bearer.getRandom().nextFloat() * 360F, 0);
            k.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.MOB_SUMMONED, null, null);
            k.getPersistentData().putBoolean(KEPT, true);
            k.getPersistentData().putString("GroidKeptBy", me.toString());
            k.getPersistentData().putLong(KEPT_UNTIL, level.getGameTime() + KEPT_LIFE);
            k.setTarget(target);
            k.setPersistenceRequired();
            level.addFreshEntity(k);
            KEPT_SET.add(k);
            level.sendParticles(ParticleTypes.SOUL, k.getX(), k.getY() + 0.2, k.getZ(), 12, 0.3, 0.1, 0.3, 0.06);
            made++;
        }
        if (made > 0) {
            level.playSound(null, bearer.blockPosition(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 0.8F, 0.6F);
            level.sendParticles(ParticleTypes.ENCHANT, bearer.getX(), bearer.getY() + 1, bearer.getZ(), 30, 0.6, 0.8, 0.6, 0.4);
        }
        return made > 0;
    }

    private static void puff(ServerLevel level, Mob m) {
        level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + m.getBbHeight() * 0.6, m.getZ(), 14, 0.25, 0.4, 0.25, 0.07);
        KEPT_SET.remove(m);
        m.discard();
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof Mob m) || !(m.level() instanceof ServerLevel level)) return;
        if (isBearer(m)) {
            level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 1, m.getZ(), 28, 0.35, 0.7, 0.35, 0.09);
            level.playSound(null, m.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.2F, 0.7F);
            String me = m.getUUID().toString();
            for (Mob k : new ArrayList<>(KEPT_SET)) if (me.equals(k.getPersistentData().getString("GroidKeptBy")) && k.isAlive()) puff(level, k);
            ledger(level, m, false);
        }
    }

    /** Writes a fall in the ledger on the screen of every player near it. */
    public static void ledger(ServerLevel level, LivingEntity m, boolean rogue) {
        int place = level.dimension() == Level.NETHER ? 1 : level.dimension() == Level.END ? 2 : 0;
        for (ServerPlayer p : level.players())
            if (!p.isSpectator() && p.distanceToSqr(m) < 32 * 32) CineNetwork.send(p, new CineNetwork.LedgerWrite(m.getType().getDescriptionId(), place, rogue));
    }

    /** Raised souls leave nothing behind (no farming the banner), and no experience. */
    @SubscribeEvent
    public static void noLoot(LivingDropsEvent e) {
        if (e.getEntity().getPersistentData().getBoolean(KEPT)) e.getDrops().clear();
    }

    @SubscribeEvent
    public static void noXp(LivingExperienceDropEvent e) {
        if (e.getEntity().getPersistentData().getBoolean(KEPT)) e.setDroppedExperience(0);
    }
}
