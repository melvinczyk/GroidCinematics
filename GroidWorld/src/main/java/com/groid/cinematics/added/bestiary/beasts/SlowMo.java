/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.damagesource.CombatRules
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.entity.projectile.AbstractArrow
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.entity.PartEntity
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.beasts.Beast;
import com.groid.cinematics.added.bestiary.v21.TickRate;
import com.groid.cinematics.added.bestiary.v21.V;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;

public final class SlowMo {
    private static final float RATE = 3.5f;
    private static long until;
    private static boolean slowed;
    private static LivingEntity foreseen;

    private SlowMo() {
    }

    public static void watch(LivingEntity boss) {
        ServerLevel l;
        block9: {
            block8: {
                Level level = boss.level();
                if (!(level instanceof ServerLevel)) break block8;
                l = (ServerLevel)level;
                if (boss.isAlive() && !slowed && boss.tickCount % 2 == 0) break block9;
            }
            return;
        }
        float hp = boss.getHealth() + boss.getAbsorptionAmount();
        AABB box = boss.getBoundingBox().inflate(0.6);
        if (boss.isMultipartEntity() && boss.getParts() != null) {
            for (PartEntity p : boss.getParts()) {
                box = box.minmax(p.getBoundingBox().inflate(0.6));
            }
        }
        for (AbstractArrow a2 : l.getEntitiesOfClass(AbstractArrow.class, box.inflate(14.0), a -> a.getOwner() instanceof Player)) {
            Vec3 v = a2.getDeltaMovement();
            if (v.lengthSqr() < 0.09 || a2.onGround() || box.clip(a2.position(), a2.position().add(v.scale(10.0))).isEmpty() && !box.contains(a2.position())) continue;
            double d = Math.ceil(v.length() * a2.getBaseDamage());
            double d2 = a2.isCritArrow() ? 1.5 : 1.0;
            double dmg = d * d2;
            if (!(SlowMo.after(boss, (float)dmg, boss.damageSources().arrow(a2, a2.getOwner())) >= hp)) continue;
            SlowMo.begin(l, boss, 2600000000L);
            return;
        }
        for (Player p : l.getEntitiesOfClass(Player.class, box.inflate(5.0))) {
            double reach;
            Vec3 look;
            Vec3 eye;
            if (p.isSpectator() || p.getAttackStrengthScale(0.5f) < 0.95f || box.clip(eye = p.getEyePosition(), eye.add((look = p.getViewVector(1.0f)).scale(reach = p.getEntityReach() + 0.5))).isEmpty()) continue;
            float dmg = (float)p.getAttributeValue(Attributes.ATTACK_DAMAGE);
            DamageSource src = boss.damageSources().playerAttack(p);
            dmg = V.modifyDamage(l, p.getMainHandItem(), (Entity)boss, src, dmg);
            if (p.fallDistance > 0.0f && !p.onGround()) {
                dmg *= 1.5f;
            }
            if (!(SlowMo.after(boss, dmg, src) >= hp)) continue;
            SlowMo.begin(l, boss, 1600000000L);
            return;
        }
    }

    private static float after(LivingEntity boss, float dmg, DamageSource src) {
        Beast b;
        float d = CombatRules.getDamageAfterAbsorb((float)dmg, (float)boss.getArmorValue(), (float)((float)boss.getAttributeValue(Attributes.ARMOR_TOUGHNESS)));
        if (boss instanceof Beast && (b = (Beast)boss).dazed()) {
            d *= 1.5f;
        }
        return d;
    }

    public static void died(LivingEntity boss) {
        Level level = boss.level();
        if (level instanceof ServerLevel) {
            ServerLevel l = (ServerLevel)level;
            SlowMo.begin(l, null, 2800000000L);
        }
    }

    private static void begin(ServerLevel l, LivingEntity boss, long nanos) {
        MinecraftServer s = l.getServer();
        TickRate tr = TickRate.of(s);
        if (!slowed && tr.tickrate() != 20.0f) {
            return;
        }
        Vec3 at = boss != null ? boss.position() : null;
        for (ServerPlayer p : s.getPlayerList().getPlayers()) {
            if (p.level() == l && (at == null || !(p.position().distanceToSqr(at) > 9216.0))) continue;
            return;
        }
        tr.setTickRate(3.5f);
        slowed = true;
        foreseen = boss;
        until = Math.max(until, System.nanoTime() + nanos);
    }

    static void tick(MinecraftServer s) {
        if (!slowed) {
            return;
        }
        if (foreseen != null && foreseen.isAlive() && SlowMo.foreseen.hurtTime >= 8) {
            until = 0L;
        }
        if (foreseen != null && foreseen.isDeadOrDying()) {
            foreseen = null;
            until = Math.max(until, System.nanoTime() + 2400000000L);
        }
        if (System.nanoTime() < until) {
            return;
        }
        foreseen = null;
        float now = TickRate.of(s).tickrate();
        TickRate.of(s).setTickRate(Math.min(20.0f, now + 1.5f));
        if (now + 1.5f >= 20.0f) {
            slowed = false;
        }
    }
}

