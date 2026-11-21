package com.groid.cinematics.compat.ydtwo;

import com.groid.cinematics.gear.armor.power.ArmorPower;
import com.groid.cinematics.gear.armor.power.Powers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * <b>The Twisted Warden's armor</b>: its jaws over the face, its open maw on the chest with the souls it swallowed churning in it. Its
 * wearer fights as it does:
 * <ul>
 * <li><b>Sonic Boom</b>: drawn back, then loosed: its sonic charge (the mod's own, drawn on the client) tears down the line of sight, striking
 * everything along it and throwing it back.</li>
 * <li><b>Roar</b>: reared up, arms flung wide: three waves roll out from the wearer, each striking and throwing what it reaches, and leave
 * every foe near in the dark, slowed and weakened.</li>
 * <li><b>Soul Vomit</b> (third key): the maw on the chest pours out the souls it holds for three seconds, a cone of soul fire where the wearer
 * looks; what it touches burns. Breaks and places nothing (the Warden's own leaves soul vomit on the ground).</li>
 * <li><b>Soul Pull</b> (fourth key): the move it pulls on those who fight it (TwistedFight): its arms flung out, every foe within
 * {@value #PULL_REACH} blocks dragged in toward the maw for {@value #PULL_RUN} ticks, its souls spiralling in, then the arms crashed together: a
 * crushing release that strikes and throws everything near, and leaves it in the dark. Drawn with the fight's own soul art ({@code TwistedFx}).</li>
 * <li>Always: the dark cannot blind them.</li>
 * </ul>
 */
public final class TwistedPower extends ArmorPower {
    /** When the boom is loosed (the animation's throw), how far it reaches and how near its line a foe has to be. */
    private static final int LOOSE = 14;
    private static final double BOOM_REACH = 24, BOOM_WIDTH = 1.4;
    /** When the roar begins, its waves, and how long the vomit pours, how far and how wide. */
    private static final int ROAR = 12, VOMIT_TICKS = 60;
    private static final double VOMIT_REACH = 9, VOMIT_COS = Math.cos(Math.toRadians(28));
    /** Soul Pull: how far it drags from and how long, and the crush's reach (the arms come together at tick 28 of twisted_pull). */
    private static final int PULL_FROM = 6, PULL_RUN = 20;
    private static final double PULL_REACH = 14, CRUSH = 5.5;

    @Override
    public boolean has(int slot) {
        return slot >= Powers.PRIMARY && slot <= Powers.FOURTH;
    }

    @Override
    public int cooldown(int slot) {
        return switch (slot) {
            case Powers.PRIMARY -> 140;
            case Powers.ULTIMATE -> 500;
            case Powers.THIRD -> 420;
            default -> 360;
        };
    }

    @Override
    public boolean use(ServerPlayer p, int slot, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        if (slot == Powers.PRIMARY) return sonic(level, p);
        if (slot == Powers.ULTIMATE) return roar(level, p);
        if (slot == Powers.FOURTH) return pull(level, p);
        if (u.get("vomitEnd") != null) return false;
        Powers.loop(p, "twisted_vomit");
        Powers.sound(level, p.position(), "ydtwo:twisted_warden.mouth_open", 1.3F, 1.1F);
        u.data.put("vomitEnd", level.getGameTime() + VOMIT_TICKS);
        return true;
    }

    @Override
    public void tick(ServerPlayer p, Powers.Use u) {
        if (p.hasEffect(MobEffects.DARKNESS)) p.removeEffect(MobEffects.DARKNESS);
        Long end = u.get("vomitEnd");
        if (end == null) return;
        ServerLevel level = p.serverLevel();
        long left = end - level.getGameTime();
        if (left <= 0 || !p.isAlive()) {
            u.data.remove("vomitEnd");
            Powers.stopLoop(p);
            return;
        }
        vomit(level, p, VOMIT_TICKS - left);
    }

    /** Where the maw on the chest is: the middle of the chest, a little ahead of it. */
    private static Vec3 maw(ServerPlayer p) {
        Vec3 flat = Vec3.directionFromRotation(0, p.getYRot());
        return p.position().add(0, 1.0, 0).add(flat.scale(0.45));
    }

    /** Sonic Boom: the charge drawn in, then loosed along the look at the throw of the animation. */
    private static boolean sonic(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "twisted_sonic");
        Powers.sound(level, p.position(), "minecraft:entity.warden.sonic_charge", 1.4F, 0.8F);
        for (int t = 2; t < LOOSE; t += 2) {
            int tt = t;
            Powers.at(p, t, () -> {
                Vec3 m = p.getEyePosition().add(p.getLookAngle().scale(0.6));
                level.sendParticles(ParticleTypes.SCULK_SOUL, m.x, m.y - 0.3, m.z, 1 + tt / 4, 0.5, 0.4, 0.5, 0.02);
            });
        }
        Powers.at(p, LOOSE, () -> {
            Vec3 from = p.getEyePosition().add(0, -0.25, 0);
            Vec3 dir = p.getLookAngle();
            HitResult hit = level.clip(new ClipContext(from, from.add(dir.scale(BOOM_REACH)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
            Vec3 to = hit.getType() == HitResult.Type.MISS ? from.add(dir.scale(BOOM_REACH)) : hit.getLocation();
            Powers.sound(level, from, "minecraft:entity.warden.sonic_boom", 3F, 0.75F);
            Powers.sound(level, to, "ydtwo:twisted_warden.soul_echoes", 1.2F, 1F);
            Powers.actor(level, "ydtwo:twisted_warden_sonic_projectile", from.add(dir.scale(0.8)), to, p.getYRot(), 0, 6, 9, 1F);
            double len = to.distanceTo(from);
            for (double d = 1; d < len; d += 1.0) {
                Vec3 at = from.add(dir.scale(d));
                level.sendParticles(ParticleTypes.SONIC_BOOM, at.x, at.y, at.z, 1, 0, 0, 0, 0);
            }
            level.sendParticles(ParticleTypes.SCULK_SOUL, to.x, to.y, to.z, 16, 0.6, 0.6, 0.6, 0.05);
            Powers.shake(level, to, 6, 0.4F, 8);
            for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(BOOM_WIDTH), v -> Powers.isFoe(p, v))) {
                Vec3 c = v.getBoundingBox().getCenter();
                double along = Mth.clamp(c.subtract(from).dot(dir), 0, len);
                if (c.distanceTo(from.add(dir.scale(along))) > BOOM_WIDTH + v.getBbWidth() / 2) continue;
                Powers.hit(p, v, 18F, from, 1.6, 0.4);
            }
        });
        return true;
    }

    /** Roar: three waves of the roar roll out from the wearer, striking, and every foe near is left in the dark. */
    private static boolean roar(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "twisted_roar");
        Powers.at(p, ROAR, () -> {
            Powers.sound(level, p.position(), "minecraft:entity.warden.roar", 3F, 0.7F);
            Powers.sound(level, p.position(), "ydtwo:twisted_warden.soul_whispers", 1.4F, 1F);
            Powers.shake(level, p.position(), 16, 0.9F, 28);
        });
        for (int w = 0; w < 3; w++) {
            double r = 4 + w * 4;
            Powers.at(p, ROAR + 4 + w * 8, () -> {
                Vec3 c = p.position();
                int n = (int) (r * 6);
                for (int i = 0; i < n; i++) {
                    double a = i * Math.PI * 2 / n;
                    Vec3 at = c.add(Math.cos(a) * r, 0.3, Math.sin(a) * r);
                    level.sendParticles(ParticleTypes.SCULK_SOUL, at.x, at.y, at.z, 1, 0.1, 0.2, 0.1, 0.01);
                    if (i % 3 == 0) level.sendParticles(ParticleTypes.SONIC_BOOM, at.x, at.y + 0.8, at.z, 1, 0, 0, 0, 0);
                }
                Powers.sound(level, c, "minecraft:entity.warden.sonic_boom", 0.8F, 1.4F);
                for (LivingEntity v : Powers.foes(p, c, r, 4)) {
                    if (v.position().subtract(c).horizontalDistance() < r - 4.5) continue;  // the wave before struck it
                    if (!Powers.hit(p, v, 8F, c, 1.1, 0.35)) continue;
                    v.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 200, 0, false, false, true));
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
                    v.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 1));
                }
            });
        }
        return true;
    }

    /** Soul Pull: everything near dragged in to the maw, then the crush. */
    private static boolean pull(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "twisted_pull");
        Powers.sound(level, p.position(), "ydtwo:twisted_warden.mouth_open", 1.4F, 0.8F);
        Powers.at(p, PULL_FROM, () -> {
            com.groid.cinematics.compat.ydtwo.twisted.TwistedFx.send(level, com.groid.cinematics.compat.ydtwo.twisted.TwistedFx.PULL, maw(p), maw(p),
                    PULL_RUN, (float) PULL_REACH);
            Powers.sound(level, p.position(), "ydtwo:twisted_warden.soul_wind", 1.6F, 0.7F);
            Powers.sound(level, p.position(), "ydtwo:twisted_warden.soul_whispers", 1.4F, 0.8F);
        });
        for (int i = 0; i < PULL_RUN; i++) {
            int k = i;
            Powers.at(p, PULL_FROM + i, () -> {
                Vec3 c = p.position();
                for (LivingEntity v : Powers.foes(p, c, PULL_REACH, 5)) {
                    Vec3 d = c.subtract(v.position()).multiply(1, 0, 1);
                    double dist = d.length();
                    if (dist < 1.8) continue;
                    double by = 0.12 + 0.14 * (1 - dist / PULL_REACH) + 0.1 * k / PULL_RUN;
                    Vec3 n = d.normalize();
                    v.setDeltaMovement(v.getDeltaMovement().multiply(0.8, 1, 0.8).add(n.x * by, v.onGround() ? 0.04 : 0, n.z * by));
                    v.hurtMarked = true;
                }
            });
        }
        Powers.at(p, PULL_FROM + PULL_RUN + 2, () -> {
            Vec3 c = p.position();
            Powers.sound(level, c, "minecraft:entity.warden.roar", 2F, 0.9F);
            Powers.sound(level, c, "minecraft:entity.warden.sonic_boom", 1.6F, 0.6F);
            com.groid.cinematics.compat.ydtwo.twisted.TwistedFx.send(level, com.groid.cinematics.compat.ydtwo.twisted.TwistedFx.RING, c, c, 12, (float) CRUSH + 1);
            com.groid.cinematics.compat.ydtwo.twisted.TwistedFx.send(level, com.groid.cinematics.compat.ydtwo.twisted.TwistedFx.BURST, maw(p), c, 12, (float) CRUSH);
            Powers.shake(level, c, 10, 0.7F, 12);
            for (LivingEntity v : Powers.foes(p, c, CRUSH, 3)) {
                if (!Powers.hit(p, v, 24F, c, 1.8, 0.6)) continue;
                v.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160, 0, false, false, true));
            }
        });
        return true;
    }

    /** One tick of Soul Vomit: souls and soul fire out of the maw, along the look; every fifth tick what stands in the cone burns. */
    private static void vomit(ServerLevel level, ServerPlayer p, long t) {
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 2, false, false, false));
        Vec3 from = maw(p);
        Vec3 dir = p.getLookAngle();
        if (t % 20 == 0) Powers.sound(level, from, "ydtwo:twisted_warden.soul_wind", 1.2F, 1F);
        for (int i = 0; i < 6; i++) {
            Vec3 d = dir.add((level.random.nextDouble() - 0.5) * 0.5, (level.random.nextDouble() - 0.5) * 0.4, (level.random.nextDouble() - 0.5) * 0.5).normalize();
            double v = 0.45 + level.random.nextDouble() * 0.35;
            level.sendParticles(i % 3 == 0 ? ParticleTypes.SCULK_SOUL : ParticleTypes.SOUL_FIRE_FLAME, from.x, from.y, from.z, 0, d.x, d.y, d.z, v);
        }
        if (t % 5 != 0) return;
        for (LivingEntity v : Powers.foes(p, from, VOMIT_REACH, VOMIT_REACH)) {
            Vec3 to = v.getBoundingBox().getCenter().subtract(from);
            if (to.length() > VOMIT_REACH || to.normalize().dot(dir) < VOMIT_COS) continue;
            if (Powers.hit(p, v, 3F, from, 0.25, 0.05)) v.setSecondsOnFire(4);
        }
    }
}
