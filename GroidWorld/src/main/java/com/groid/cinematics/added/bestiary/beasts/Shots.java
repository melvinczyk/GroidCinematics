/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.entity.projectile.AbstractArrow
 *  net.minecraft.world.entity.projectile.Projectile
 *  net.minecraft.world.entity.projectile.ThrownTrident
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.v21.V;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Shots {
    private Shots() {
    }

    public static boolean shielded(LivingEntity e, Vec3 from) {
        Player p;
        if (!(e instanceof Player) || !(p = (Player)e).isBlocking()) {
            return false;
        }
        Vec3 in = from.vectorTo(p.position()).multiply(1.0, 0.0, 1.0);
        Vec3 look = p.getViewVector(1.0f).multiply(1.0, 0.0, 1.0);
        if (in.lengthSqr() > 1.0E-6 && in.normalize().dot(look.normalize()) >= 0.0) {
            return false;
        }
        ItemStack use = p.getUseItem();
        Level level = p.level();
        if (level instanceof ServerLevel) {
            ServerLevel l = (ServerLevel)level;
            use.hurtAndBreak(4, (LivingEntity)p, x_ -> x_.broadcastBreakEvent(V.slotForHand(p.getUsedItemHand())));
            l.playSound(null, p.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0f, 0.8f + l.random.nextFloat() * 0.2f);
            l.playSound(null, p.blockPosition(), SoundEvents.SHIELD_BREAK, SoundSource.PLAYERS, 0.8f, 0.8f);
        }
        p.getCooldowns().addCooldown(use.getItem(), 100);
        p.stopUsingItem();
        return true;
    }

    public static boolean shotDown(ServerLevel level, Vec3 p, double r) {
        for (Projectile pr : level.getEntitiesOfClass(Projectile.class, new AABB(p, p).inflate(r), x -> x.isAlive() && x.getOwner() instanceof Player && x.getDeltaMovement().lengthSqr() > 0.04)) {
            AbstractArrow a;
            if (pr instanceof AbstractArrow && (a = (AbstractArrow)pr).getDeltaMovement().lengthSqr() < 0.04) continue;
            if (!(pr instanceof ThrownTrident)) {
                pr.discard();
            } else {
                pr.setDeltaMovement(pr.getDeltaMovement().scale(-0.1));
            }
            level.playSound(null, BlockPos.containing((Position)p), SoundEvents.ARROW_HIT, SoundSource.HOSTILE, 1.0f, 1.2f);
            return true;
        }
        return false;
    }
}

