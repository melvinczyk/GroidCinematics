/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.Holder
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.damagesource.DamageTypes
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LightningBolt
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.monster.Creeper
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.entity.ai.combat;

import com.groid.cinematics.added.bestiary.SkarrnConfig;
import com.groid.cinematics.added.bestiary.entity.SkarrnEntity;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class Hits {
    private Hits() {
    }

    public static DamageSource lightning(Entity causing, Vec3 from) {
        return new DamageSource((Holder)causing.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.LIGHTNING_BOLT), null, causing, from);
    }

    public static boolean applyFresh(LivingEntity e, DamageSource src, float damage, Vec3 push, double lift, boolean breaksShield) {
        e.invulnerableTime = 0;
        return Hits.apply(e, src, damage, push, lift, breaksShield);
    }

    public static boolean apply(LivingEntity e, DamageSource src, float damage, Vec3 push, double lift, boolean breaksShield) {
        Hits.electrify(e, src);
        if (src.getEntity() instanceof SkarrnEntity) {
            damage *= (float)SkarrnConfig.damage();
        }
        if (e.isDamageSourceBlocked(src)) {
            Player p;
            e.hurt(src, damage);
            if (breaksShield && e instanceof Player && (p = (Player)e).isBlocking()) {
                p.disableShield(true);
            }
            e.setDeltaMovement(e.getDeltaMovement().add(push.x * 0.35, 0.1, push.z * 0.35));
            e.hurtMarked = true;
            return false;
        }
        if (!e.hurt(src, damage)) {
            return false;
        }
        double kb = 1.0 - e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        e.setDeltaMovement(e.getDeltaMovement().add(push.x * kb, lift * kb, push.z * kb));
        e.hurtMarked = true;
        return true;
    }

    private static void electrify(LivingEntity e, DamageSource src) {
        Creeper creeper;
        if (!src.is(DamageTypes.LIGHTNING_BOLT)) {
            return;
        }
        if (!(e instanceof Creeper) || (creeper = (Creeper)e).isPowered()) {
            return;
        }
        Level level = e.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel sl = (ServerLevel)level;
        LightningBolt bolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create((Level)sl);
        if (bolt == null) {
            return;
        }
        bolt.setVisualOnly(true);
        bolt.moveTo(creeper.position());
        int fire = creeper.getRemainingFireTicks();
        boolean wasInvulnerable = creeper.isInvulnerable();
        creeper.setInvulnerable(true);
        creeper.thunderHit(sl, bolt);
        creeper.setInvulnerable(wasInvulnerable);
        creeper.setRemainingFireTicks(fire);
    }
}

