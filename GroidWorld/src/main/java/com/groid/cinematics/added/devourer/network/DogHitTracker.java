package com.groid.cinematics.added.devourer.network;

import com.groid.cinematics.added.devourer.DogConfig;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;

public final class DogHitTracker {
    private static final Map<Claimant, Long> SWINGS = new HashMap<Claimant, Long>();
    private static final Map<Claimant, Long> ANY_HIT = new HashMap<Claimant, Long>();
    private static final Map<Entity, Map<Claimant, Long>> PART_HITS = new WeakHashMap<Entity, Map<Claimant, Long>>();

    private DogHitTracker() {
    }

    @Nullable
    public static Claimant attribute(DamageSource source) {
        Claimant direct = DogHitTracker.fromEntity(source.getEntity());
        return direct != null ? direct : DogHitTracker.fromEntity(source.getDirectEntity());
    }

    @Nullable
    private static Claimant fromEntity(@Nullable Entity entity) {
        Projectile projectile;
        OwnableEntity ownable;
        LivingEntity livingEntity;
        if (entity instanceof Player) {
            Player player = (Player)entity;
            return new Claimant(player.getUUID(), Actor.SELF);
        }
        if (entity instanceof OwnableEntity && (livingEntity = (ownable = (OwnableEntity)entity).getOwner()) instanceof Player) {
            Player owner = (Player)livingEntity;
            return new Claimant(owner.getUUID(), Actor.SUMMON);
        }
        if (entity instanceof Projectile && (projectile = (Projectile)entity).getOwner() != entity) {
            Claimant shooter = DogHitTracker.fromEntity(projectile.getOwner());
            return shooter == null ? null : new Claimant(shooter.player(), shooter.actor());
        }
        return null;
    }

    @Nullable
    public static UUID responsiblePlayer(DamageSource source) {
        Claimant claimant = DogHitTracker.attribute(source);
        return claimant == null ? null : claimant.player();
    }

    public static synchronized boolean claim(DamageSource source, Entity target) {
        boolean melee;
        Claimant claimant = DogHitTracker.attribute(source);
        if (claimant == null) {
            return true;
        }
        long now = target.level().getGameTime();
        int cooldown = (Integer)DogConfig.COMMON.bossHitCooldownTicks.get();
        if (cooldown > 0) {
            Long lastAny = ANY_HIT.get(claimant);
            if (lastAny != null && now - lastAny < (long)cooldown) {
                return false;
            }
            ANY_HIT.put(claimant, now);
            return true;
        }
        boolean bl = melee = source.getDirectEntity() == source.getEntity();
        if (melee && ((Boolean)DogConfig.COMMON.mergeMeleeSegmentHits.get()).booleanValue()) {
            Long last = SWINGS.get(claimant);
            if (last != null && last == now) {
                return false;
            }
            SWINGS.put(claimant, now);
            return true;
        }
        Map perClaimant = PART_HITS.computeIfAbsent(target, t -> new HashMap());
        Long last = (Long)perClaimant.get(claimant);
        if (last != null && last == now) {
            return false;
        }
        perClaimant.put(claimant, now);
        return true;
    }

    public static synchronized void forget(UUID player) {
        SWINGS.keySet().removeIf(c -> Objects.equals(c.player(), player));
        ANY_HIT.keySet().removeIf(c -> Objects.equals(c.player(), player));
        for (Map<Claimant, Long> perPart : PART_HITS.values()) {
            perPart.keySet().removeIf(c -> Objects.equals(c.player(), player));
        }
    }

    private record Claimant(UUID player, Actor actor) {
    }

    public static enum Actor {
        SELF,
        SUMMON;

    }
}

