package com.groid.cinematics.added.m3h;

import com.groid.cinematics.added.beast.BeastBody;
import com.groid.cinematics.added.beast.BeastDamage;
import com.groid.cinematics.added.beast.BeastKit;
import com.groid.cinematics.added.m3h.entity.NargacugaBulletEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * GROID 0.255: what Nargacuga's moves do beyond their blows (BeastKits has the moves, tools/nargacuga_anims.py their clips; docs/beasts/NARGACUGA.md).
 * Its spikes are its own projectile (M3H's {@link NargacugaBulletEntity}, the mod's own art), never particles.
 */
public final class NargacugaMoves {
    private NargacugaMoves() {}

    private static Vec3 tailTip(Mob mob) {
        Vec3 t = BeastKit.zone(mob, "tail_tip");
        return t != null ? t : mob.position().add(BeastBody.forward(mob).scale(-6)).add(0, 3, 0);
    }

    /** One of its spikes from `from` with velocity `v` (blocks a tick). */
    private static void spike(ServerLevel level, Mob mob, Vec3 from, Vec3 v, double dmg) {
        NargacugaBulletEntity b = new NargacugaBulletEntity(M3hEntities.NARGACUGA_BULLET.get(), mob, level);
        b.setPos(from.x, from.y, from.z);
        b.setDeltaMovement(v);
        b.setBaseDamage(dmg);
        b.setSilent(true);
        level.addFreshEntity(b);
    }

    private static double spikeDamage(Mob mob) {
        return BeastDamage.amount(mob, BeastDamage.Move.SHOT) / 2.2;   // an arrow deals about its speed x base: ~2.2 at these speeds
    }

    /** Tail Spike Fan: five spikes flicked off its tail in a fan at its prey. */
    public static void spikeFan(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level) || mob.getTarget() == null) return;
        Vec3 from = tailTip(mob), to = mob.getTarget().getEyePosition();
        Vec3 d = to.subtract(from).normalize();
        double yaw = Math.atan2(d.z, d.x);
        for (int i = -2; i <= 2; i++) {
            double a = yaw + Math.toRadians(11 * i);
            spike(level, mob, from, new Vec3(Math.cos(a) * 2.0, d.y * 2.0 + 0.08, Math.sin(a) * 2.0), spikeDamage(mob));
        }
        level.playSound(null, mob.blockPosition(), SoundEvents.ARROW_SHOOT, SoundSource.HOSTILE, 2.0F, 0.6F);
    }

    /** Spike Rain: a dozen spikes thrown high off its upturned tail, falling in a ring round where its prey stands and is going. */
    public static void spikeRain(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level) || mob.getTarget() == null) return;
        LivingEntity t = mob.getTarget();
        Vec3 from = tailTip(mob);
        Vec3 c = t.position().add(t.getDeltaMovement().multiply(1, 0, 1).scale(20));
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI * 2 / 12 + level.random.nextDouble() * 0.4, r = i == 0 ? 0 : 1.5 + level.random.nextDouble() * 4.5;
            Vec3 land = c.add(Math.cos(a) * r, 0, Math.sin(a) * r);
            double time = 34 + level.random.nextInt(10);
            Vec3 dv = land.subtract(from);
            spike(level, mob, from, new Vec3(dv.x / time, (dv.y + 0.5 * 0.05 * time * time) / time, dv.z / time), spikeDamage(mob));
        }
        level.playSound(null, mob.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.HOSTILE, 2.0F, 0.5F);
    }

    /** Tail Guillotine Barrage: each of its three slams scatters six spikes low along the ground (now, and two more slams on). */
    public static void barrage(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Runnable one = () -> {
            Vec3 tip = tailTip(mob);
            for (int i = 0; i < 6; i++) {
                double a = i * Math.PI / 3 + level.random.nextDouble() * 0.3;
                spike(level, mob, tip.add(0, 0.5, 0), new Vec3(Math.cos(a) * 1.4, 0.18, Math.sin(a) * 1.4), spikeDamage(mob));
            }
            com.groid.cinematics.added.kotm.fx.KotmFx.shake(level, tip, 24F, 0.5F, 8);
        };
        one.run();
        BeastKit.later(level, 9, one);    // the slams are 0.75 authored seconds apart: 9 ticks at the move tempo
        BeastKit.later(level, 18, one);
    }

    /** Shadow Spiral: a dash across its prey's front at each pass (its clip slashes on each), from one side to the other, four times. */
    public static void spiral(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        int[] at = {0, 6, 13, 19};
        for (int i = 0; i < at.length; i++) {
            int side = i % 2 == 0 ? 1 : -1;
            BeastKit.later(level, 1 + at[i], () -> {
                LivingEntity t = mob.getTarget();
                if (t == null) return;
                Vec3 to = new Vec3(t.getX() - mob.getX(), 0, t.getZ() - mob.getZ()).normalize();
                Vec3 across = new Vec3(-to.z * side, 0, to.x * side);
                BeastKit.push(mob, to.scale(0.55).add(across.scale(0.9)), 4);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getY() + 1.5, mob.getZ(), 12, 1.5, 0.8, 1.5, 0.02);
            });
        }
    }

    /** Silent Ambush: it vanishes in smoke; a second later it is behind its prey, and its pounce comes out of nothing. */
    public static void ambush(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        mob.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 26, 0, false, false));
        level.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getY() + 2, mob.getZ(), 60, 2.5, 1.5, 2.5, 0.03);
        level.playSound(null, mob.blockPosition(), SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 2.0F, 0.5F);
        BeastKit.later(level, 18, () -> {
            LivingEntity t = mob.getTarget();
            if (t == null || !mob.isAlive()) return;
            Vec3 look = t.getLookAngle().multiply(1, 0, 1).normalize();
            Vec3 behind = t.position().subtract(look.scale(7));
            mob.teleportTo(behind.x, t.getY(), behind.z);
            float yaw = (float) (Math.atan2(t.getZ() - behind.z, t.getX() - behind.x) * 180 / Math.PI) - 90F;
            mob.setYRot(yaw);
            mob.yBodyRot = yaw;
            mob.yHeadRot = yaw;
            level.sendParticles(ParticleTypes.LARGE_SMOKE, behind.x, t.getY() + 2, behind.z, 40, 2, 1.2, 2, 0.03);
            BeastKit.push(mob, look.scale(1.0), 5);   // the pounce's leap at its back
        });
        BeastKit.later(level, 24, () -> {           // the blades come down where it lands
            LivingEntity t = mob.getTarget();
            if (t == null || !mob.isAlive()) return;
            for (String z : new String[] {"right_blade", "left_blade", "head"}) {
                Vec3 c = BeastKit.zone(mob, z);
                if (c == null) continue;
                for (Player p : level.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(c, c).inflate(3.0), q -> q.isAlive() && !q.isSpectator())) {
                    if (BeastDamage.hurtDirect(p, level.damageSources().mobAttack(mob), mob, BeastDamage.Move.POUNCE)) {
                        Vec3 out = new Vec3(p.getX() - mob.getX(), 0, p.getZ() - mob.getZ()).normalize();
                        p.setDeltaMovement(out.x * 1.4, 0.6, out.z * 1.4);
                        p.hurtMarked = true;
                    }
                }
            }
        });
    }
}
