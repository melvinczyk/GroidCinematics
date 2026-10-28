package com.groid.cinematics.compat.eeeab;

import com.eeeab.eeeabsmobs.sever.entity.effect.EntityGuardianBlade;
import com.eeeab.eeeabsmobs.sever.entity.effect.EntityGuardianLaser;
import com.groid.cinematics.gear.armor.power.ArmorPower;
import com.groid.cinematics.gear.armor.power.Powers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * <b>The Nameless Guardian's armor</b>, the shell of a Builder guardian gone wrong. Its wearer fights with the guardian's own weapons
 * (EEEAB's own, which already know how to answer to a player):
 * <ul>
 * <li><b>Guardian Blades</b>: both fists brought down; the ground splits in three blades that run out ahead, twice, each striking as hard as
 * the wearer's own blow.</li>
 * <li><b>Guardian Laser</b>: the guardian's beam out of the eyes, for five seconds, where the wearer looks.</li>
 * <li><b>Guardian Pounce</b> (third key): its pounce: crouched, then launched at the aimed foe (or point), both fists brought down where it
 * lands; the ground splits in its blades all round.</li>
 * <li><b>Earthshaker</b> (fourth key): its ground shake: three stamps, each sending a wider ring of quaking ground out (5, 7, 9 blocks), striking
 * and throwing up what stands on it.</li>
 * </ul>
 */
public final class NamelessPower extends ArmorPower {
    /** The pounce: when it leaps (tick 6 of nameless_pounce), the latest it lands, how far it reaches and the slam's reach. */
    private static final int LEAP = 6, LAND_BY = 30;
    private static final double POUNCE_REACH = 18, SLAM = 4;
    /** The three stamps of nameless_quake. */
    private static final int[] STAMPS = {10, 22, 34};

    @Override
    public boolean has(int slot) {
        return slot >= Powers.PRIMARY && slot <= Powers.FOURTH;
    }

    @Override
    public int cooldown(int slot) {
        return switch (slot) {
            case Powers.PRIMARY -> 100;
            case Powers.ULTIMATE -> 500;
            case Powers.THIRD -> 240;
            default -> 400;
        };
    }

    @Override
    public boolean use(ServerPlayer p, int slot, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        if (slot == Powers.PRIMARY) {
            Powers.anim(p, "nameless_cleave");
            Powers.sound(level, p.position(), "eeeabsmobs:entity.nameless_guardian.pre_pounce", 0.9F, 1.1F);
            for (int wave = 0; wave < 2; wave++) {
                int w = wave;
                Powers.at(p, 8 + wave * 9, () -> {
                    Powers.sound(level, p.position(), "eeeabsmobs:entity.nameless_guardian.whoosh", 1F, 0.9F + w * 0.15F);
                    Powers.shake(level, p.position(), 6, 0.3F, 6);
                    for (int k = -1; k <= 1; k++) {
                        float yaw = p.getYRot() + k * (w == 0 ? 14 : 24);
                        Vec3 dir = Vec3.directionFromRotation(0, yaw);
                        Vec3 at = p.position().add(dir.scale(1.2));
                        EntityGuardianBlade blade = new EntityGuardianBlade(level, p, at.x, at.y, at.z, (yaw + 90) * Mth.DEG_TO_RAD, w == 1);
                        level.addFreshEntity(Powers.own(blade, p));
                    }
                });
            }
            return true;
        }
        if (slot == Powers.THIRD) return pounce(level, p, u);
        if (slot == Powers.FOURTH) return quake(level, p);
        if (u.get("laser") instanceof EntityGuardianLaser old && old.isAlive()) return false;
        Powers.loop(p, "nameless_laser");
        Powers.sound(level, p.position(), "eeeabsmobs:entity.nameless_guardian.accumulating", 1F, 1F);
        Vec3 eye = p.getEyePosition();
        EntityGuardianLaser laser = new EntityGuardianLaser(level, p, eye.x, eye.y, eye.z, 100);
        level.addFreshEntity(Powers.own(laser, p));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 130, 2, false, false));
        u.data.put("laser", laser);
        u.data.put("laserEnd", level.getGameTime() + 130);
        return true;
    }

    /** The pounce: launched in an arc at the mark, the slam struck the moment it is down again. */
    private static boolean pounce(ServerLevel level, ServerPlayer p, Powers.Use u) {
        if (!p.onGround()) return false;
        LivingEntity aim = Powers.aimed(p, POUNCE_REACH);
        Vec3 mark = aim != null ? aim.position() : Powers.aimPoint(p, 14);
        Powers.anim(p, "nameless_pounce");
        Powers.sound(level, p.position(), "eeeabsmobs:entity.nameless_guardian.pre_pounce", 1.2F, 1F);
        u.noFallUntil = level.getGameTime() + LAND_BY + 10;
        Powers.at(p, LEAP, () -> {
            Vec3 to = (aim != null && aim.isAlive() ? aim.position() : mark).subtract(p.position());
            double flat = Math.min(to.horizontalDistance(), POUNCE_REACH);
            Vec3 dir = to.multiply(1, 0, 1).lengthSqr() < 1e-4 ? Vec3.ZERO : to.multiply(1, 0, 1).normalize();
            // about 14 ticks in the air: up fast enough to land then, across the gap in that time
            p.setDeltaMovement(dir.x * flat / 12.0, 0.75 + Math.max(0, to.y) * 0.08, dir.z * flat / 12.0);
            p.hurtMarked = true;
            Powers.sound(level, p.position(), "eeeabsmobs:entity.nameless_guardian.whoosh", 1.2F, 0.8F);
            u.data.put("pounceSlam", false);
        });
        for (int t = LEAP + 4; t <= LAND_BY; t++) {
            int tt = t;
            Powers.at(p, t, () -> {
                if (!Boolean.FALSE.equals(u.get("pounceSlam")) || !p.onGround() && tt < LAND_BY) return;
                u.data.remove("pounceSlam");
                Vec3 c = p.position();
                Powers.sound(level, c, "minecraft:entity.generic.explode", 1.0F, 0.7F);
                Powers.sound(level, c, "eeeabsmobs:entity.nameless_guardian.creak", 1.4F, 0.8F);
                Powers.shake(level, c, 12, 0.8F, 14);
                for (int k = 0; k < 8; k++) {
                    float yaw = p.getYRot() + k * 45;
                    Vec3 d = Vec3.directionFromRotation(0, yaw);
                    Vec3 at = c.add(d.scale(1.2));
                    level.addFreshEntity(Powers.own(new EntityGuardianBlade(level, p, at.x, at.y, at.z, (yaw + 90) * Mth.DEG_TO_RAD, k % 2 == 1), p));
                }
                quakeRing(level, c, SLAM);
                for (LivingEntity v : Powers.foes(p, c, SLAM, 2.5)) Powers.hit(p, v, 20F, c, 1.0, 0.7);
            });
        }
        return true;
    }

    /** Earthshaker: three stamps, three rings of quaking ground, each wider; a foe is struck by each ring that passes under it on the ground. */
    private static boolean quake(ServerLevel level, ServerPlayer p) {
        if (!p.onGround()) return false;
        Powers.anim(p, "nameless_quake");
        Powers.sound(level, p.position(), "eeeabsmobs:entity.nameless_guardian.accumulating", 1F, 1.3F);
        for (int k = 0; k < STAMPS.length; k++) {
            double reach = 5 + 2 * k;
            int n = k;
            Powers.at(p, STAMPS[k], () -> {
                Vec3 c = p.position();
                Powers.sound(level, c, "minecraft:entity.generic.explode", 0.7F, 0.6F + n * 0.1F);
                Powers.sound(level, c, "eeeabsmobs:entity.nameless_guardian.step", 1.6F, 0.7F);
                Powers.shake(level, c, (float) reach * 2, 0.5F + n * 0.15F, 10);
                for (int r = 1; r <= (int) reach; r++) {
                    int ring = r;
                    Powers.at(p, r, () -> quakeRing(level, c, ring));
                }
                for (LivingEntity v : Powers.foes(p, c, reach, 2.5)) if (v.onGround() || n == 0) Powers.hit(p, v, 9F + n * 2F, c, 0.6, 0.75);
            });
        }
        return true;
    }

    /** A ring of quaking ground at {@code r} round {@code c}: the floor's own blocks thrown up, dust. */
    private static void quakeRing(ServerLevel level, Vec3 c, double r) {
        int n = Math.max(8, (int) (r * 5));
        for (int i = 0; i < n; i++) {
            double a = i * Math.PI * 2 / n;
            Vec3 at = Powers.floor(level, c.add(Math.cos(a) * r, 0, Math.sin(a) * r));
            var ground = level.getBlockState(net.minecraft.core.BlockPos.containing(at.x, at.y - 0.1, at.z));
            if (!ground.isAir())
                level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, ground),
                        at.x, at.y + 0.1, at.z, 5, 0.25, 0.1, 0.25, 0.2);
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y + 0.2, at.z, 1, 0.2, 0.1, 0.2, 0.01);
        }
    }

    @Override
    public void tick(ServerPlayer p, Powers.Use u) {
        if (!(u.get("laser") instanceof EntityGuardianLaser laser)) return;
        Long end = u.get("laserEnd");
        if (!laser.isAlive() || end == null || p.level().getGameTime() > end) {
            u.data.remove("laser");
            Powers.stopLoop(p);
        }
    }
}
