package com.groid.cinematics.compat.bfb;

import com.groid.cinematics.gear.armor.power.ArmorPower;
import com.groid.cinematics.gear.armor.power.Powers;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * <b>Sirok the Sandworm's head</b>, worn as a helm (Block Factory's Bosses). Its wearer fights as it does:
 * <ul>
 * <li><b>Poison Spit</b>: the mouth parts and three globs of its poison arc out where the wearer looks, each leaving a pool that poisons
 * what stands in it. Its own spit and pool are drawn on the client (its pool poisons anything, the wearer too); the power does the harm.</li>
 * <li><b>Burrow Charge</b>: dives into the ground and runs under it to the aimed foe (or point), out of reach while under, then bursts up
 * beneath it in a column of sand, throwing everything near into the air.</li>
 * <li><b>Devour</b> (third key): a lunge, the mouth flung wide and snapped shut on what is ahead; the wearer is healed by the bite.</li>
 * <li>Always: poison cannot harm them.</li>
 * </ul>
 */
public final class SandwormPower extends ArmorPower {
    private static final String BFB = "block_factorys_bosses:";
    /** The spit: when each glob leaves (the animation's thrusts), how far it reaches, how long a pool lasts and how wide it is. */
    private static final int[] GLOBS = {8, 12, 16};
    private static final double SPIT_REACH = 24, POOL_R = 2.5;
    private static final int POOL_TICKS = 60;
    /** The burrow: how far it runs, how fast (blocks a tick), and how wide the eruption throws. */
    private static final double BURROW_REACH = 20, BURROW_SPEED = 1.1, ERUPT_R = 3.5;
    /** Devour: when the jaws shut, and how far ahead they reach. */
    private static final int BITE = 5;
    private static final double BITE_REACH = 3.8;

    @Override
    public boolean has(int slot) {
        return slot == Powers.PRIMARY || slot == Powers.ULTIMATE || slot == Powers.THIRD;
    }

    @Override
    public int cooldown(int slot) {
        return slot == Powers.PRIMARY ? 120 : slot == Powers.ULTIMATE ? 400 : 200;
    }

    @Override
    public boolean use(ServerPlayer p, int slot, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        if (slot == Powers.PRIMARY) return spit(level, p);
        if (slot == Powers.ULTIMATE) return burrow(level, p, u);
        return bite(level, p);
    }

    @Override
    public void tick(ServerPlayer p, Powers.Use u) {
        if (p.hasEffect(MobEffects.POISON)) p.removeEffect(MobEffects.POISON);
        Long until = u.get("burrow");
        if (until != null && p.level().getGameTime() > until + 2) u.data.remove("burrow");  // cut short (a death): never left out of reach
    }

    @Override
    public float hurt(ServerPlayer p, DamageSource source, float amount, Powers.Use u) {
        // under the ground nothing reaches them
        Long until = u.get("burrow");
        return until != null && p.level().getGameTime() <= until ? 0 : amount;
    }

    /** The mouth: the middle of the face, a little ahead of it. */
    private static Vec3 mouth(ServerPlayer p) {
        return p.getEyePosition().add(p.getLookAngle().scale(0.7)).add(0, -0.15, 0);
    }

    /** Poison Spit: three globs where the wearer looks, each a pool where it lands. */
    private static boolean spit(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "sandworm_spit");
        for (int i = 0; i < GLOBS.length; i++) {
            int k = i;
            Powers.at(p, GLOBS[i], () -> {
                Vec3 from = mouth(p);
                Vec3 aim = Powers.aimPoint(p, SPIT_REACH);
                // the three fan out a little: left of the aim, on it, right of it
                Vec3 side = p.getLookAngle().cross(new Vec3(0, 1, 0)).normalize().scale((k - 1) * 1.2);
                Vec3 to = Powers.floor(level, aim.add(side));
                Powers.sound(level, from, BFB + "entity.sandworm.poison_spit", 1.2F, 1.1F + k * 0.1F);
                int fly = Math.max(4, (int) (to.distanceTo(from) / 1.4));
                Powers.actor(level, BFB + "poison_spit_pr", from, to, p.getYRot(), 0, fly, fly + 1, 1F);
                Powers.at(p, fly, () -> pool(level, p, to));
            });
        }
        return true;
    }

    /** Where a glob lands: it splashes what it hits and leaves a pool that poisons for three seconds. */
    private static void pool(ServerLevel level, ServerPlayer p, Vec3 at) {
        Powers.actor(level, BFB + "poison_area", at, at, 0, POOL_TICKS, 0, POOL_TICKS, 1F);
        level.sendParticles(ParticleTypes.ITEM_SLIME, at.x, at.y + 0.3, at.z, 14, 0.6, 0.2, 0.6, 0.1);
        for (LivingEntity v : Powers.foes(p, at, 1.6, 2)) Powers.hit(p, v, 8F, at, 0.3, 0.1);
        for (int t = 10; t <= POOL_TICKS; t += 10) {
            Powers.at(p, t, () -> {
                level.sendParticles(ParticleTypes.ENTITY_EFFECT, at.x, at.y + 0.2, at.z, 6, POOL_R / 2, 0.1, POOL_R / 2, 0.4);
                for (LivingEntity v : Powers.foes(p, at, POOL_R, 1.5)) {
                    if (Powers.hit(p, v, 2F, at, 0, 0)) v.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
                }
            });
        }
    }

    /** Burrow Charge: under the ground to the aimed foe or point, then up beneath it. */
    private static boolean burrow(ServerLevel level, ServerPlayer p, Powers.Use u) {
        if (!p.onGround() || u.get("burrow") != null) return false;
        LivingEntity foe = Powers.aimed(p, BURROW_REACH);
        Vec3 start = p.position();
        Vec3 aim = foe != null ? foe.position() : Powers.aimPoint(p, BURROW_REACH);
        Vec3 flat = new Vec3(aim.x - start.x, 0, aim.z - start.z);
        if (flat.length() > BURROW_REACH) flat = flat.normalize().scale(BURROW_REACH);
        int ticks = Math.max(6, (int) Math.ceil(flat.length() / BURROW_SPEED));
        Vec3 run = flat;
        u.data.put("burrow", level.getGameTime() + ticks + 1);
        Powers.loop(p, "sandworm_dive");
        Powers.sound(level, start, BFB + "entity.sandworm.dive", 1.4F, 1F);
        BlockParticleOption sand = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState());
        level.sendParticles(sand, start.x, start.y + 0.2, start.z, 40, 0.6, 0.3, 0.6, 0.2);
        for (int t = 1; t <= ticks; t++) {
            double k = t / (double) ticks;
            Powers.at(p, t, () -> {
                Vec3 at = Powers.floor(level, start.add(run.scale(k)).add(0, 1, 0));
                p.teleportTo(at.x, at.y, at.z);
                p.fallDistance = 0;
                Powers.noKick(p);
                level.sendParticles(sand, at.x, at.y + 0.1, at.z, 8, 0.5, 0.1, 0.5, 0.15);
                if (Math.round(k * ticks) % 6 == 0) Powers.sound(level, at, BFB + "entity.sandworm.ambient", 0.6F, 1.3F);
            });
        }
        Powers.at(p, ticks + 1, () -> erupt(level, p, u));
        return true;
    }

    /** Up out of the ground in a column of sand: everything near is struck and thrown into the air. */
    private static void erupt(ServerLevel level, ServerPlayer p, Powers.Use u) {
        u.data.remove("burrow");
        Powers.stopLoop(p);
        Powers.anim(p, "sandworm_emerge");
        Vec3 at = p.position();
        Powers.actor(level, BFB + "sand_column", at, at, p.getYRot(), 24, 0, 24, 1F);
        Powers.sound(level, at, BFB + "entity.sandworm.emerge", 2F, 1F);
        Powers.sound(level, at, BFB + "entity.sandworm.impact", 1.6F, 1F);
        Powers.shake(level, at, 10, 0.8F, 14);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()), at.x, at.y + 0.5, at.z, 120, 1.2, 1.4, 1.2, 0.35);
        for (LivingEntity v : Powers.foes(p, at, ERUPT_R, 3)) Powers.hit(p, v, 16F, at, 0.6, 1.1);
        u.noFallUntil = level.getGameTime() + 40;
    }

    /** Devour: a lunge and a bite on what is ahead; the bite heals. */
    private static boolean bite(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "sandworm_bite");
        Vec3 look = p.getLookAngle();
        Vec3 dash = new Vec3(look.x, 0, look.z).normalize().scale(0.9);
        p.setDeltaMovement(dash.x, 0.15, dash.z);
        p.hurtMarked = true;
        Powers.at(p, BITE, () -> {
            Vec3 from = mouth(p);
            Vec3 dir = p.getLookAngle();
            Powers.sound(level, from, BFB + "entity.sandworm.bite", 1.5F, 1.1F);
            int bitten = 0;
            for (LivingEntity v : Powers.foes(p, from, BITE_REACH, 2.5)) {
                Vec3 to = v.getBoundingBox().getCenter().subtract(from);
                if (to.length() > BITE_REACH + v.getBbWidth() / 2 || to.normalize().dot(dir) < 0.4) continue;
                if (Powers.hit(p, v, 20F, from, 0.4, 0.2)) bitten++;
                level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, v.getX(), v.getY(0.6), v.getZ(), 6, 0.3, 0.3, 0.3, 0.1);
            }
            if (bitten > 0) p.heal(4F + 2F * bitten);
        });
        return true;
    }
}
