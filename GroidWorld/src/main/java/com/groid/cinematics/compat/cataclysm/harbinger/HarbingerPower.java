package com.groid.cinematics.compat.cataclysm.harbinger;

import com.github.L_Ender.cataclysm.entity.projectile.Death_Laser_Beam_Entity;
import com.github.L_Ender.cataclysm.entity.projectile.Wither_Homing_Missile_Entity;
import com.github.L_Ender.cataclysm.init.ModEntities;
import com.groid.cinematics.gear.armor.power.ArmorPower;
import com.groid.cinematics.gear.armor.power.Powers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * <b>The Harbinger's armor</b>: the Builders' mechanical Wither, worn. Its own weapons, fired by its wearer:
 * <ul>
 * <li><b>Thrusters</b> (always): jump held in the air flies on the back's jets, for as long as the fuel lasts (client/PowerKeys).</li>
 * <li><b>Wither Missiles</b>: six of Cataclysm's own homing missiles out of the arm launchers, one at each foe ahead (killing blows mend
 * the wearer, as they mend him).</li>
 * <li><b>Death Laser</b>: his death laser, out of the chest, swept where the wearer looks for five seconds after its charge; in the air the
 * wearer hangs on the jets while it burns.</li>
 * <li><b>Overdrive Charge</b> (third key): his charge: hunched on the jets, then hurled along the look for {@value #CHARGE_TICKS} ticks, everything
 * in the way struck once and flung aside, a burst of the jets where it ends.</li>
 * </ul>
 */
public final class HarbingerPower extends ArmorPower {
    private static final int MISSILES = 6, LASER_TICKS = 100;
    /** The charge: when the jets fire (tick 5 of harbinger_charge), how long it runs and how fast. */
    private static final int CHARGE_FROM = 5, CHARGE_TICKS = 10;
    private static final double CHARGE_SPEED = 1.6;

    @Override
    public boolean has(int slot) {
        return slot == Powers.PRIMARY || slot == Powers.ULTIMATE || slot == Powers.THIRD;
    }

    @Override
    public int cooldown(int slot) {
        return slot == Powers.PRIMARY ? 200 : slot == Powers.ULTIMATE ? 600 : 240;
    }

    @Override
    public boolean jetpack() {
        return true;
    }

    @Override
    public boolean use(ServerPlayer p, int slot, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        if (slot == Powers.PRIMARY) return missiles(level, p);
        if (slot == Powers.THIRD) return charge(level, p, u);
        if (u.get("laser") instanceof Death_Laser_Beam_Entity old && old.isAlive()) return false;
        Powers.loop(p, "harbinger_laser");
        Powers.sound(level, p.position(), "cataclysm:harbinger_deathlaser_prepare", 1.2F, 1.1F);
        Vec3 at = mouth(p);
        Death_Laser_Beam_Entity beam = new Death_Laser_Beam_Entity(ModEntities.DEATH_LASER_BEAM.get(), level, p, at.x, at.y, at.z,
                yaw(p), pitch(p), LASER_TICKS, 7F, 3F);
        Powers.own(beam, p);
        level.addFreshEntity(beam);
        u.data.put("laser", beam);
        u.data.put("laserEnd", level.getGameTime() + 20 + LASER_TICKS + 4);
        Powers.at(p, 20, () -> Powers.sound(level, p.position(), "cataclysm:death_laser", 1.0F, 1.0F));
        return true;
    }

    private static boolean missiles(ServerLevel level, ServerPlayer p) {
        Vec3 look = p.getLookAngle();
        List<LivingEntity> targets = new ArrayList<>();
        LivingEntity aimed = Powers.aimed(p, 40);
        if (aimed != null) targets.add(aimed);
        List<LivingEntity> ahead = new ArrayList<>(Powers.foes(p, p.position(), 32, 16));
        ahead.removeIf(v -> v == aimed || v.getBoundingBox().getCenter().subtract(p.getEyePosition()).normalize().dot(look) < 0.35 || !p.hasLineOfSight(v));
        ahead.sort(Comparator.comparingDouble(v -> v.distanceToSqr(p)));
        targets.addAll(ahead);
        // a missile with no mark goes off where it is launched (Cataclysm's own rule): nothing to fire at, nothing fired
        if (targets.isEmpty()) return false;
        Powers.anim(p, "harbinger_barrage");
        Powers.sound(level, p.position(), "cataclysm:harbinger_prepare", 0.8F, 1.3F);
        for (int i = 0; i < MISSILES; i++) {
            final int n = i;
            LivingEntity target = targets.get(i % targets.size());
            Powers.at(p, 6 + i * 3, () -> {
                // out of the right launcher, then the left, arcing up before they turn on their marks
                Vec3 fwd = p.getLookAngle();
                Vec3 side = Vec3.directionFromRotation(0, p.getYRot() + (n % 2 == 0 ? 90 : -90));
                Vec3 at = p.getEyePosition().add(0, -0.5, 0).add(side.scale(0.55)).add(fwd.scale(0.7));
                double spread = (n - (MISSILES - 1) / 2.0) * 0.08;
                Vec3 vel = fwd.scale(0.7).add(side.scale(spread)).add(0, 0.35, 0);
                if (!target.isAlive()) return;
                Wither_Homing_Missile_Entity m = new Wither_Homing_Missile_Entity(p, vel, level, 8F, target);
                m.setPos(at);
                Powers.own(m, p);
                level.addFreshEntity(m);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 4, 0.1, 0.1, 0.1, 0.02);
                Powers.sound(level, at, "cataclysm:rocket_launch", 0.7F, 0.9F + n * 0.05F);
            });
        }
        return true;
    }

    /** Overdrive Charge: the jets light, then the wearer is hurled along the look; each thing in the way is struck once. */
    private static boolean charge(ServerLevel level, ServerPlayer p, Powers.Use u) {
        Powers.anim(p, "harbinger_charge");
        Powers.sound(level, p.position(), "cataclysm:harbinger_charge_prepare", 1.2F, 1.1F);
        Vec3 dir0 = p.getLookAngle();
        Vec3 dir = new Vec3(dir0.x, Mth.clamp(dir0.y, -0.25, 0.35), dir0.z).normalize();
        java.util.Set<java.util.UUID> struck = new java.util.HashSet<>();
        u.noFallUntil = level.getGameTime() + CHARGE_FROM + CHARGE_TICKS + 30;
        Powers.at(p, CHARGE_FROM, () -> Powers.sound(level, p.position(), "cataclysm:harbinger_charge", 1.4F, 1.1F));
        for (int i = 0; i < CHARGE_TICKS; i++) {
            Powers.at(p, CHARGE_FROM + i, () -> {
                p.setDeltaMovement(dir.scale(CHARGE_SPEED));
                p.hurtMarked = true;
                p.fallDistance = 0;
                Powers.noKick(p);
                Vec3 back = p.position().add(dir.scale(-0.6)).add(0, 0.9, 0);
                level.sendParticles(ParticleTypes.FLAME, back.x, back.y, back.z, 6, 0.15, 0.15, 0.15, 0.02);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, back.x, back.y, back.z, 2, 0.2, 0.2, 0.2, 0.01);
                for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(1.6), v -> Powers.isFoe(p, v))) {
                    if (!struck.add(v.getUUID())) continue;
                    Vec3 side = v.position().subtract(p.position()).multiply(1, 0, 1);
                    Powers.hit(p, v, 16F, p.position().subtract(side.scale(0.5)).subtract(dir), 1.4, 0.5);
                    Powers.sound(level, v.position(), "cataclysm:harbinger_stun", 0.6F, 1.4F);
                }
            });
        }
        Powers.at(p, CHARGE_FROM + CHARGE_TICKS, () -> {
            p.setDeltaMovement(p.getDeltaMovement().scale(0.2));
            p.hurtMarked = true;
            Vec3 c = p.position();
            level.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y + 1, c.z, 2, 0.4, 0.3, 0.4, 0);
            Powers.shake(level, c, 8, 0.4F, 8);
        });
        return true;
    }

    @Override
    public void tick(ServerPlayer p, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        if (u.jet) jets(level, p, u);
        if (!(u.get("laser") instanceof Death_Laser_Beam_Entity beam)) return;
        Long end = u.get("laserEnd");
        if (!beam.isAlive() || end == null || level.getGameTime() > end) {
            if (beam.isAlive()) beam.discard();
            u.data.remove("laser");
            Powers.stopLoop(p);
            return;
        }
        // the beam rides the chest and turns with the look, as it rides him
        Vec3 at = mouth(p);
        beam.setPos(at.x, at.y, at.z);
        beam.setYaw(yaw(p));
        beam.setPitch(pitch(p));
        if (!p.onGround()) {
            Vec3 v = p.getDeltaMovement();
            p.setDeltaMovement(v.x * 0.6, Math.max(v.y, -0.02), v.z * 0.6);
            p.hurtMarked = true;
            p.fallDistance = 0;
            Powers.noKick(p);
        }
        u.noFallUntil = level.getGameTime() + 20;
    }

    /** Fire and smoke from the two jets on the back. */
    private static void jets(ServerLevel level, ServerPlayer p, Powers.Use u) {
        float yaw = p.yBodyRot;
        Vec3 back = Vec3.directionFromRotation(0, yaw).scale(-0.35);
        for (int s = -1; s <= 1; s += 2) {
            Vec3 side = Vec3.directionFromRotation(0, yaw + 90).scale(0.22 * s);
            Vec3 at = p.position().add(back).add(side).add(0, 0.85, 0);
            level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 2, 0.04, 0.05, 0.04, 0.01);
            level.sendParticles(ParticleTypes.SMOKE, at.x, at.y - 0.2, at.z, 2, 0.06, 0.1, 0.06, 0.02);
            if (u.jetTicks % 3 == 0) level.sendParticles(ParticleTypes.SMALL_FLAME, at.x, at.y - 0.4, at.z, 1, 0.02, 0.0, 0.02, 0.0);
        }
        if (u.jetTicks % 6 == 1) level.playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.FIRECHARGE_USE, net.minecraft.sounds.SoundSource.PLAYERS, 0.25F, 0.6F + p.getRandom().nextFloat() * 0.2F);
    }

    private static Vec3 mouth(ServerPlayer p) {
        return p.position().add(0, p.getBbHeight() * 0.72, 0).add(Vec3.directionFromRotation(0, p.getYHeadRot()).scale(0.3));
    }

    private static float yaw(ServerPlayer p) {
        return (p.getYHeadRot() + 90F) * Mth.DEG_TO_RAD;
    }

    private static float pitch(ServerPlayer p) {
        return -p.getXRot() * Mth.DEG_TO_RAD;
    }
}
