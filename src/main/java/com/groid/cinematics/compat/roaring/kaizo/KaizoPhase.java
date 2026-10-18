package com.groid.cinematics.compat.roaring.kaizo;

import net.mcreator.roaring.entity.RoaringKnightEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * The Roaring Knight's second phase, which is the Kaizo Knight: at half health the Knight changes (its spawn animation, a snowstorm
 * over the arena) and fights on faster and harder. The state lives in the Knight's own persistent data, so it survives a restart,
 * and is mirrored to the clients by {@link KaizoSync}. Nothing here touches a Knight that is still in its first phase.
 */
public final class KaizoPhase {
    /** The compound in the Knight's persistent data. */
    private static final String KEY = "GroidKaizo";
    static final String PHASE = "phase", QUEUED = "queued", TRANSFORMING = "transforming", T_TICKS = "tTicks", ULTRA_USED = "ultraUsed",
            ULTRA_ACTIVE = "ultraActive", ULTRA_TICKS = "ultraTicks", PARRY_TICKS = "parryTicks", SPEED_TENTHS = "speedTenths", ATTACK = "attack",
            ATTACK_TICK = "attackTick";

    /** The speed of everything the Knight does and throws in its second phase. */
    public static final double PHASE_TWO_SPEED = 1.7D;
    public static final float PARRY_CHANCE = 0.1365F;
    /** The change, in ticks (its spawn animation), and the tick at which the sword is drawn. */
    public static final int TRANSFORM_TICKS = 220;

    public static final int ATTACK_IDLE = 0, ATTACK_BARRAGE = 1, ATTACK_PRISM_RAIN = 2, ATTACK_KNIFE_DANCE = 3, ATTACK_RAPID_CUT = 4, ATTACK_STAR_SHARD = 5,
            ATTACK_MELEE = 6, ATTACK_ULTRA_PENUMBRA = 7, ATTACK_PARRY = 9, ATTACK_TRANSFORM = 10, ATTACK_STAR_WAVE = 12, ATTACK_AIR_CUT = 13;

    private KaizoPhase() {}

    /** The Knight's state compound (made on first use). */
    static CompoundTag state(Entity knight) {
        CompoundTag data = knight.getPersistentData();
        if (!data.contains(KEY, 10)) data.put(KEY, new CompoundTag());
        return data.getCompound(KEY);
    }

    static boolean has(Entity knight) {
        return knight.getPersistentData().contains(KEY, 10);
    }

    public static boolean isPhaseTwo(Entity e) {
        return e instanceof RoaringKnightEntity && has(e) && state(e).getInt(PHASE) >= 2;
    }

    public static boolean isTransforming(Entity e) {
        return e instanceof RoaringKnightEntity && has(e) && state(e).getBoolean(TRANSFORMING);
    }

    static boolean isQueued(Entity e) {
        return has(e) && state(e).getBoolean(QUEUED);
    }

    static boolean isUltra(Entity e) {
        return has(e) && state(e).getBoolean(ULTRA_ACTIVE);
    }

    /** The Roaring mod's own tick (hover, teleport, the attacks) stands aside while the change or the Ultra Penumbra runs. */
    public static boolean suppressesRoaringCombat(Entity e) {
        if (!(e instanceof RoaringKnightEntity) || !has(e)) return false;
        CompoundTag s = state(e);
        return s.getBoolean(ULTRA_ACTIVE) || s.getInt(ATTACK) == ATTACK_ULTRA_PENUMBRA || s.getBoolean(TRANSFORMING);
    }

    /** No new attack is begun while the Knight waits to change, changes, or is in the Ultra Penumbra. */
    public static boolean blocksNewAttacks(Entity e) {
        if (!(e instanceof RoaringKnightEntity) || !has(e)) return false;
        CompoundTag s = state(e);
        return s.getBoolean(QUEUED) || s.getBoolean(TRANSFORMING) || s.getBoolean(ULTRA_ACTIVE);
    }

    /** 1.7 for anything a second-phase Knight throws (the projectile, or the Knight itself), else 1. */
    public static double projectileSpeedMultiplier(Entity ownerOrProjectile) {
        if (ownerOrProjectile == null) return 1.0D;
        Entity owner = ownerOrProjectile;
        if (!(ownerOrProjectile instanceof RoaringKnightEntity) && ownerOrProjectile.level() instanceof ServerLevel server
                && ownerOrProjectile.getPersistentData().hasUUID("ownerUUID")) {
            Entity resolved = server.getEntity(ownerOrProjectile.getPersistentData().getUUID("ownerUUID"));
            if (resolved != null) owner = resolved;
        }
        return isPhaseTwo(owner) ? PHASE_TWO_SPEED : 1.0D;
    }

    /** A projectile (or slash) a second-phase Knight made: flagged by {@link KaizoCombat} once it has seen it, or recognised by its owner. */
    public static boolean ownedByPhaseTwo(Entity e) {
        if (e == null || e.level().isClientSide) return false;
        if (KaizoCombat.isKaizoProjectile(e)) return true;
        if (!(e.level() instanceof ServerLevel server) || !e.getPersistentData().hasUUID("ownerUUID")) return false;
        return isPhaseTwo(server.getEntity(e.getPersistentData().getUUID("ownerUUID")));
    }

    /** True for a thing the second-phase Knight made (its own hits, its projectiles). */
    public static boolean isKaizoDamage(DamageSource source, LivingEntity victim) {
        Entity attacker = source.getEntity();
        Entity direct = source.getDirectEntity();
        if (isPhaseTwo(attacker) || KaizoCombat.isKaizoProjectile(direct)) return true;
        if (victim.level() instanceof ServerLevel level && "dark".equals(source.getMsgId())) {
            return !level.getEntitiesOfClass(RoaringKnightEntity.class, victim.getBoundingBox().inflate(6.0D),
                    k -> k.isAlive() && isPhaseTwo(k) && k.getPersistentData().getBoolean("isSlashing")).isEmpty();
        }
        return false;
    }

    /** The victim hurt with no invulnerability frames in the way (the second phase hits through them). */
    public static boolean hurtIgnoringIframes(LivingEntity victim, DamageSource source, float amount) {
        if (victim == null || !victim.isAlive()) return false;
        victim.invulnerableTime = 0;
        victim.hurtTime = 0;
        victim.hurtDuration = 0;
        boolean damaged = victim.hurt(source, amount);
        if (damaged) victim.invulnerableTime = 0;
        return damaged;
    }
}
