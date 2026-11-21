package com.groid.cinematics.compat.eeeab;

import com.eeeab.eeeabsmobs.sever.entity.effect.EntityFallingBlock;
import com.groid.cinematics.gear.armor.power.ArmorPower;
import com.groid.cinematics.gear.armor.power.Powers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * <b>The Realm Warden's armor</b>, plating from a Builder guardian gone wrong, with the booster on its back. Its wearer fights as the
 * Warden does:
 * <ul>
 * <li><b>Booster Charge</b>: the booster fires and the wearer is a battering ram for twelve blocks: whatever is in the way is struck and
 * thrown aside.</li>
 * <li><b>Realm Breaker</b>: the booster throws the wearer high; at the top they turn and drive down both fists, and the ground breaks in
 * rings round where they land (EEEAB's own rupture), throwing everything on it.</li>
 * <li><b>EMP Overload</b> (third key): a charge, then a discharge: the guardians' electromagnetic shockwaves roll out on every side, the
 * Warden's surges spring up in rings, and what is near is left electrified.</li>
 * <li>They take no fall from their own leaps.</li>
 * <li><b>Gauntlet Sweep</b> (fourth key): its heavy swing: the gauntlet hauled back and swung round through everything ahead, hurling it away.</li>
 * </ul>
 */
public final class RealmPower extends ArmorPower {
    private static final int CHARGE_TICKS = 9;

    @Override
    public boolean has(int slot) {
        return true;
    }

    @Override
    public int cooldown(int slot) {
        return slot == Powers.PRIMARY ? 140 : slot == Powers.ULTIMATE ? 500 : slot == Powers.THIRD ? 400 : 200;
    }

    /**
     * EMP Overload: the frame crackles as it charges, then discharges: eight of the guardians' electromagnetic shockwaves roll out along the
     * ground, the Warden's own surges spring up in three rings, and everything near is struck and left electrified.
     */
    private static boolean emp(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "realm_emp");
        Powers.sound(level, p.position(), "eeeabsmobs:entity.realm_warden.hum", 1.2F, 1.2F);
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 22, 4, false, false));
        for (int t = 0; t < 20; t += 2) {
            int tt = t;
            Powers.at(p, t, () -> {
                Vec3 c = p.position().add(0, 1.2, 0);
                level.sendParticles(com.eeeab.eeeabsmobs.sever.init.ParticleInit.GUARDIAN_SPARK.get(), c.x, c.y, c.z, 3 + tt / 4, 0.5, 0.7, 0.5, 0.05);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 4 + tt / 3, 0.6, 0.8, 0.6, 0.2);
            });
        }
        Powers.at(p, 20, () -> {
            Vec3 c = p.position();
            Powers.sound(level, c, "eeeabsmobs:entity.realm_warden.shock", 1.5F, 1F);
            Powers.sound(level, c, "eeeabsmobs:entity.realm_warden.blast", 1.2F, 1.2F);
            Powers.shake(level, c, 14, 0.8F, 16);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y + 1, c.z, 60, 2.5, 1, 2.5, 0.5);
            for (int i = 0; i < 8; i++) {
                float yaw = p.getYRot() + i * 45;
                com.eeeab.eeeabsmobs.sever.entity.effect.EntityElectromagnetic.shoot(level, p, c.add(Vec3.directionFromRotation(0, yaw).scale(1.2)), 2F, 9, 2, yaw, false);
            }
            for (int ring = 0; ring < 3; ring++) {
                double r = 2.5 + ring * 2;
                int n = 8 + ring * 5;
                for (int i = 0; i < n; i++) {
                    float a = (float) (i * Math.PI * 2 / n);
                    Vec3 at = Powers.floor(level, c.add(Mth.cos(a) * r, 0, Mth.sin(a) * r));
                    level.addFreshEntity(Powers.own(new com.eeeab.eeeabsmobs.sever.entity.effect.EntitySurge(level, at.x, at.y, at.z, a, ring * 5, p), p));
                }
            }
            for (LivingEntity v : Powers.foes(p, c, 7, 4)) {
                if (!Powers.hit(p, v, 8F, c, 0.9, 0.3)) continue;
                v.addEffect(new net.minecraft.world.effect.MobEffectInstance(com.eeeab.eeeabsmobs.sever.init.EffectInit.ELECTRIFIED_EFFECT.get(), 200, 0, false, false, true));
                v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 60, 3));
            }
        });
        return true;
    }

    /**
     * Gauntlet Sweep: its heavy swing. The gauntlet drawn back (to tick 12 of realm_sweep), then swung round through the half circle ahead at tick 14:
     * everything within seven blocks there is struck and hurled away.
     */
    private static boolean sweep(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "realm_sweep");
        Powers.sound(level, p.position(), "eeeabsmobs:entity.realm_warden.hum", 1.2F, 0.8F);
        Powers.at(p, 14, () -> {
            Vec3 c = p.position(), face = Vec3.directionFromRotation(0, p.getYRot());
            Powers.sound(level, c, "eeeabsmobs:entity.realm_warden.whoosh", 1.6F, 0.7F);
            Powers.sound(level, c, "eeeabsmobs:entity.realm_warden.attack", 1.4F, 0.8F);
            Powers.shake(level, c, 10, 0.45F, 8);
            for (int i = -6; i <= 6; i++) {
                Vec3 d = Vec3.directionFromRotation(0, p.getYRot() + i * 15);
                for (double r = 2; r <= 7; r += 2.5) {
                    Vec3 at = c.add(d.scale(r)).add(0, 1, 0);
                    level.sendParticles(net.minecraft.core.particles.ParticleTypes.SWEEP_ATTACK, at.x, at.y, at.z, 1, 0, 0, 0, 0);
                }
            }
            for (LivingEntity v : Powers.foes(p, c, 7, 3)) {
                Vec3 to = v.position().subtract(c).multiply(1, 0, 1);
                if (to.lengthSqr() > 1 && to.normalize().dot(face) < -0.05) continue;
                Powers.hit(p, v, 16F, c, 2.6, 0.7);
            }
        });
        return true;
    }

    @Override
    public boolean use(ServerPlayer p, int slot, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        if (slot == Powers.THIRD) return emp(level, p);
        if (slot == Powers.FOURTH) return sweep(level, p);
        if (slot == Powers.PRIMARY) {
            Powers.anim(p, "realm_charge");
            Powers.sound(level, p.position(), "eeeabsmobs:entity.realm_warden.launch", 1F, 1.1F);
            Vec3 look = p.getLookAngle();
            u.data.put("charge", new Vec3(look.x, 0, look.z).normalize());
            u.data.put("chargeLeft", CHARGE_TICKS + 3);
            u.data.put("chargeHit", new HashSet<UUID>());
            u.noFallUntil = level.getGameTime() + 40;
            return true;
        }
        Powers.anim(p, "realm_smash");
        Powers.sound(level, p.position(), "eeeabsmobs:entity.realm_warden.leap", 1.1F, 1F);
        // a crouch, then the booster throws them
        Powers.at(p, 6, () -> {
            p.setDeltaMovement(p.getDeltaMovement().x * 0.3, 1.45, p.getDeltaMovement().z * 0.3);
            p.hurtMarked = true;
            booster(level, p, 14);
            u.data.put("smash", 1);
            u.data.put("smashAt", level.getGameTime());
        });
        u.noFallUntil = level.getGameTime() + 20 * 8;
        return true;
    }

    @Override
    public void tick(ServerPlayer p, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        if (u.get("charge") instanceof Vec3 dir) charge(level, p, u, dir);
        Integer smash = u.get("smash");
        if (smash == null) return;
        long since = level.getGameTime() - (Long) u.get("smashAt");
        Powers.noKick(p);
        if (smash == 1 && (since > 9 && p.getDeltaMovement().y < 0.15 || since > 30)) {
            // the top: turn and drive down
            u.data.put("smash", 2);
            Vec3 look = p.getLookAngle();
            p.setDeltaMovement(look.x * 0.4, -2.4, look.z * 0.4);
            p.hurtMarked = true;
            Powers.sound(level, p.position(), "eeeabsmobs:entity.realm_warden.whoosh", 1.2F, 0.8F);
            booster(level, p, 10);
        } else if (smash == 2) {
            level.sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + 1.6, p.getZ(), 3, 0.2, 0.2, 0.2, 0.02);
            if (p.onGround() || p.isInWater() || since > 80) {
                u.data.remove("smash");
                breaker(level, p);
            }
        }
    }

    private static void charge(ServerLevel level, ServerPlayer p, Powers.Use u, Vec3 dir) {
        int left = u.get("chargeLeft");
        Set<UUID> hit = u.get("chargeHit");
        if (left <= 0 || p.horizontalCollision && left < CHARGE_TICKS) {
            u.data.remove("charge");
            if (p.horizontalCollision) Powers.shake(level, p.position(), 5, 0.4F, 8);
            return;
        }
        u.data.put("chargeLeft", left - 1);
        if (left <= CHARGE_TICKS) {
            p.setDeltaMovement(dir.x * 1.35, Math.min(p.getDeltaMovement().y, 0.1), dir.z * 1.35);
            p.hurtMarked = true;
            booster(level, p, 4);
            for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(1.3).move(dir.scale(0.8)), v -> Powers.isFoe(p, v))) {
                if (!hit.add(v.getUUID())) continue;
                Powers.hit(p, v, 12F, p.position().subtract(dir), 1.8, 0.5);
                Powers.sound(level, v.position(), "eeeabsmobs:entity.realm_warden.attack", 1F, 1F);
                Powers.shake(level, v.position(), 4, 0.35F, 6);
            }
        }
    }

    /** Fire and smoke out of the back's booster. */
    private static void booster(ServerLevel level, ServerPlayer p, int n) {
        Vec3 back = Vec3.directionFromRotation(0, p.yBodyRot).scale(-0.45);
        Vec3 at = p.position().add(back).add(0, 1.1, 0);
        level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, n, 0.1, 0.12, 0.1, 0.03);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y - 0.2, at.z, n / 2 + 1, 0.1, 0.1, 0.1, 0.02);
        Powers.sound(level, at, "eeeabsmobs:entity.realm_warden.airflow", 0.5F, 1.2F);
    }

    /** The landing: rings of the ground itself thrown up round them, and everything standing on it struck and thrown. */
    private static void breaker(ServerLevel level, ServerPlayer p) {
        Vec3 c = p.position();
        Powers.anim(p, "realm_slam");
        Powers.sound(level, c, "eeeabsmobs:entity.realm_warden.shake_ground", 1.5F, 1F);
        Powers.sound(level, c, "eeeabsmobs:entity.realm_warden.blast", 1.2F, 0.9F);
        Powers.shake(level, c, 16, 1.0F, 24);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + 0.3, c.z, 1, 0, 0, 0, 0);
        Set<UUID> hit = new HashSet<>();
        for (int k = 1; k <= 8; k++) {
            int ring = k;
            Powers.at(p, k, () -> {
                int n = Math.max(6, Math.round(4.5F * ring));
                for (int i = 0; i < n; i++) {
                    float a = (float) (i * Math.PI * 2 / n);
                    double x = c.x + Mth.cos(a) * ring, z = c.z + Mth.sin(a) * ring;
                    BlockPos top = BlockPos.containing(x, c.y - 0.5, z);
                    for (int dy = 0; dy < 3 && level.getBlockState(top).isAir(); dy++) top = top.below();
                    BlockState state = level.getBlockState(top);
                    if (state.isAir() || state.getRenderShape() != RenderShape.MODEL) continue;
                    EntityFallingBlock rupture = new EntityFallingBlock(level, state, 0.35F + level.random.nextFloat() * 0.25F * (1 - ring / 10F));
                    rupture.setPos(top.getX() + 0.5, top.getY() + 1, top.getZ() + 0.5);
                    level.addFreshEntity(rupture);
                }
                for (LivingEntity v : Powers.foes(p, c, ring + 0.8, 2.5)) {
                    if (v.position().subtract(c).horizontalDistance() < ring - 1.2 || !hit.add(v.getUUID())) continue;
                    Powers.hit(p, v, 18F - ring, c, 0.6, 0.9);
                }
            });
        }
    }
}
