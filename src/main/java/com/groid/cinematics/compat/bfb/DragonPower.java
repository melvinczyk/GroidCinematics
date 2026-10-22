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
        return slot == Powers.PRIMARY || slot == Powers.ULTIMATE || slot == Powers.THIRD;
    }

    @Override
    public int cooldown(int slot) {
        return slot == Powers.PRIMARY ? 420 : slot == Powers.ULTIMATE ? 300 : 160;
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
