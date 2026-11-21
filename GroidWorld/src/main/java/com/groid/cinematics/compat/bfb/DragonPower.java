package com.groid.cinematics.compat.bfb;

import com.groid.cinematics.gear.armor.power.ArmorPower;
import com.groid.cinematics.gear.armor.power.Powers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * <b>Ashlord, the Infernal Dragon's armor</b> (Block Factory's Bosses), in either of its looks. Its wearer fights as it does:
 * <ul>
 * <li><b>Fire Breath</b>: the jaw drops and fire pours out where the wearer looks for three seconds; what it touches burns. Places no fire.</li>
 * <li><b>Fireball Volley</b>: wings flared, three of its blazing fireballs at the aimed foe (or point). Its own fireball explodes and lights
 * the ground, so it is drawn on the client and the power does the burst.</li>
 * <li><b>Tail Swipe</b> (third key): a turn on the heel, the tail brought round: everything within five blocks struck and thrown.</li>
 * <li><b>Inferno Dive</b> (fourth key): its wings beat it up, then it dives on the aimed foe and strikes the ground in a burst of its fire,
 * rings of flame rolling out from it.</li>
 * <li>Always: its wings carry them (hold jump in the air, as the Harbinger's thrusters), and fire cannot burn them.</li>
 * </ul>
 */
public final class DragonPower extends ArmorPower {
    private static final String BFB = "block_factorys_bosses:";
    private static final int BREATH_TICKS = 60;
    private static final double BREATH_REACH = 9, BREATH_COS = Math.cos(Math.toRadians(25));
    /** When each fireball leaves (the animation's snaps), how far they reach, how fast they fly and how wide they burst. */
    private static final int[] BALLS = {10, 14, 18};
    private static final double VOLLEY_REACH = 28, BALL_SPEED = 1.6, BURST_R = 3;
    /** When the tail lands (as the Tremorzilla's) and how far it reaches. */
    private static final int SWIPE = 8;
    private static final double SWIPE_R = 5;

    @Override
    public boolean has(int slot) {
        return slot >= Powers.PRIMARY && slot <= Powers.FOURTH;
    }

    @Override
    public int cooldown(int slot) {
        return slot == Powers.PRIMARY ? 420 : slot == Powers.ULTIMATE ? 300 : slot == Powers.THIRD ? 160 : 400;
    }

    @Override
    public boolean jetpack() {
        return true;
    }

    @Override
    public String jetLoop() {
        return "dragon_fly";
    }

    @Override
    public boolean use(ServerPlayer p, int slot, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        if (slot == Powers.ULTIMATE) return volley(level, p);
        if (slot == Powers.THIRD) return swipe(level, p);
        if (slot == Powers.FOURTH) return dive(level, p, u);
        if (u.get("breathEnd") != null) return false;
        Powers.loop(p, "dragon_breath");
        Powers.sound(level, p.position(), BFB + "entity.dragon.firelayer", 1.6F, 1F);
        u.data.put("breathEnd", level.getGameTime() + BREATH_TICKS);
        return true;
    }

    @Override
    public void tick(ServerPlayer p, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        if (u.jet && u.jetTicks % 12 == 1) Powers.sound(level, p.position(), BFB + "entity.dragon.wing", 0.9F, 1.2F);
        Long end = u.get("breathEnd");
        if (end == null) return;
        long left = end - level.getGameTime();
        if (left <= 0 || !p.isAlive()) {
            u.data.remove("breathEnd");
            Powers.stopLoop(p);
            return;
        }
        breath(level, p, BREATH_TICKS - left);
    }

    @Override
    public float hurt(ServerPlayer p, DamageSource source, float amount, Powers.Use u) {
        if (source.is(DamageTypeTags.IS_FIRE)) {
            p.clearFire();
            return 0;
        }
        return amount;
    }

    /** The mouth: ahead of the face, at the snout. */
    private static Vec3 mouth(ServerPlayer p) {
        return p.getEyePosition().add(p.getLookAngle().scale(0.9)).add(0, -0.2, 0);
    }

    /** One tick of the breath: fire along the look; every fifth tick what stands in the cone burns. */
    private static void breath(ServerLevel level, ServerPlayer p, long t) {
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 1, false, false, false));
        Vec3 from = mouth(p);
        Vec3 dir = p.getLookAngle();
        if (t % 20 == 0) Powers.sound(level, from, BFB + "entity.dragon.firelayer", 1.2F, 1.1F);
        for (int i = 0; i < 7; i++) {
            Vec3 d = dir.add((level.random.nextDouble() - 0.5) * 0.45, (level.random.nextDouble() - 0.5) * 0.35, (level.random.nextDouble() - 0.5) * 0.45).normalize();
            double v = 0.5 + level.random.nextDouble() * 0.4;
            level.sendParticles(i % 4 == 0 ? ParticleTypes.LAVA : ParticleTypes.FLAME, from.x, from.y, from.z, 0, d.x, d.y, d.z, v);
        }
        if (t % 5 != 0) return;
        for (LivingEntity v : Powers.foes(p, from, BREATH_REACH, BREATH_REACH)) {
            Vec3 to = v.getBoundingBox().getCenter().subtract(from);
            if (to.length() > BREATH_REACH || to.normalize().dot(dir) < BREATH_COS) continue;
            if (Powers.hit(p, v, 3F, from, 0.2, 0.05)) v.setSecondsOnFire(5);
        }
    }

    /** Fireball Volley: three of its fireballs at the aimed foe, each bursting where it lands. */
    private static boolean volley(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "dragon_volley");
        Powers.sound(level, p.position(), BFB + "entity.dragon.roar", 1.4F, 1.1F);
        for (int i = 0; i < BALLS.length; i++) {
            int k = i;
            Powers.at(p, BALLS[i], () -> {
                Vec3 from = mouth(p);
                LivingEntity foe = Powers.aimed(p, VOLLEY_REACH);
                Vec3 to = foe != null ? foe.getBoundingBox().getCenter() : Powers.aimPoint(p, VOLLEY_REACH);
                Vec3 side = p.getLookAngle().cross(new Vec3(0, 1, 0)).normalize().scale((k - 1) * 0.8);
                to = to.add(side);
                Powers.sound(level, from, BFB + "entity.dragon.fireballs", 1.4F, 0.9F + k * 0.1F);
                int fly = Math.max(3, (int) (to.distanceTo(from) / BALL_SPEED));
                Powers.actor(level, BFB + "blazing_fire_ball", from, to, p.getYRot(), 0, fly, fly + 1, 1F);
                Vec3 at = to;
                Powers.at(p, fly, () -> burst(level, p, at));
            });
        }
        return true;
    }

    private static void burst(ServerLevel level, ServerPlayer p, Vec3 at) {
        level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 2, 0.3, 0.3, 0.3, 0);
        level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 30, 1.0, 0.6, 1.0, 0.08);
        level.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 8, 0.6, 0.3, 0.6, 0);
        Powers.sound(level, at, "minecraft:entity.generic.explode", 1.2F, 1.2F);
        Powers.shake(level, at, 6, 0.4F, 8);
        for (LivingEntity v : Powers.foes(p, at, BURST_R, BURST_R)) if (Powers.hit(p, v, 12F, at, 0.8, 0.35)) v.setSecondsOnFire(4);
    }

    /**
     * Inferno Dive: the wings beat it up (to tick 16 of dragon_dive), then it dives on the aimed foe (or point) and strikes the ground in a burst of
     * its fire, rings of flame rolling out (drawn; places no fire). It strikes when it lands, or at tick 40 wherever it is.
     */
    private static boolean dive(ServerLevel level, ServerPlayer p, Powers.Use u) {
        LivingEntity aim = Powers.aimed(p, 32);
        Vec3 mark = aim != null ? aim.position() : Powers.aimPoint(p, 24);
        Powers.loop(p, "dragon_dive");
        Powers.sound(level, p.position(), BFB + "entity.dragon.roar", 1.2F, 1.2F);
        u.noFallUntil = level.getGameTime() + 60;
        for (int t = 0; t < 16; t++) {
            int tt = t;
            Powers.at(p, t, () -> {
                p.setDeltaMovement(p.getDeltaMovement().multiply(0.6, 0, 0.6).add(0, tt < 10 ? 0.55 : 0.1, 0));
                p.hurtMarked = true;
                Powers.noKick(p);
                if (tt % 5 == 0) Powers.sound(level, p.position(), BFB + "entity.dragon.wing", 1.0F, 1.1F);
            });
        }
        Powers.at(p, 16, () -> u.data.put("dive", true));
        for (int t = 16; t <= 40; t++) {
            int tt = t;
            Powers.at(p, t, () -> {
                if (!Boolean.TRUE.equals(u.get("dive"))) return;
                if (p.onGround() && tt > 18 || tt == 40) {
                    u.data.remove("dive");
                    Powers.stopLoop(p);
                    Vec3 c = p.position();
                    burst(level, p, c.add(0, 0.5, 0));
                    for (int ring = 1; ring <= 3; ring++) {
                        double r = ring * 1.8;
                        Powers.at(p, ring * 3, () -> {
                            for (int i = 0; i < 24; i++) {
                                double a = i * Math.PI / 12;
                                Vec3 at = Powers.floor(level, c.add(Math.cos(a) * r, 0, Math.sin(a) * r));
                                level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.2, at.z, 3, 0.2, 0.2, 0.2, 0.03);
                            }
                            for (LivingEntity v : Powers.foes(p, c, r + 0.8, 2.5))
                                if (v.position().subtract(c).horizontalDistance() > r - 1.9 && Powers.hit(p, v, 8F, c, 0.6, 0.4)) v.setSecondsOnFire(5);
                        });
                    }
                    return;
                }
                Vec3 target = aim != null && aim.isAlive() ? aim.position() : mark;
                Vec3 to = target.subtract(p.position());
                Vec3 v = to.lengthSqr() < 1e-4 ? new Vec3(0, -1, 0) : to.normalize();
                p.setDeltaMovement(v.x * 1.4, Math.min(-0.8, v.y * 1.6), v.z * 1.4);
                p.hurtMarked = true;
                Powers.noKick(p);
                level.sendParticles(ParticleTypes.FLAME, p.getX(), p.getY() + 1, p.getZ(), 6, 0.3, 0.4, 0.3, 0.02);
            });
        }
        return true;
    }

    /** Tail Swipe: the tail brought round on the heel, everything near struck and thrown. */
    private static boolean swipe(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "dragon_swipe");
        Powers.at(p, SWIPE, () -> {
            Vec3 c = p.position();
            Powers.sound(level, c, BFB + "entity.dragon.tailswipe", 1.6F, 1F);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, c.x, c.y + 0.8, c.z, 6, 2.0, 0.2, 2.0, 0);
            for (LivingEntity v : Powers.foes(p, c, SWIPE_R, 2.5)) Powers.hit(p, v, 10F, c, 1.6, 0.5);
        });
        return true;
    }
}
