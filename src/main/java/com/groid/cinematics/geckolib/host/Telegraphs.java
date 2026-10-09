package com.groid.cinematics.geckolib.host;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * What the host warns you of before it lands: every one is drawn on the ground first, then strikes. A <b>volley mark</b> is a ring of
 * soul fire where the archers' arrows will come down ({@link #volley}); a <b>lane</b> is the straight line a Cavalier will charge
 * down (drawn by the Cavalier itself); {@link #fire} is soul fire left burning on the ground. Ticked here so a volley still falls if the
 * archer who loosed it is already dead. Holds no GeckoLib class: the mutants and the Charred use it too (registered by HostEntities).
 */
public final class Telegraphs {
    public static final int VOLLEY_WARN = 30;
    private static final List<Mark> MARKS = new ArrayList<>();

    private record Mark(ServerLevel level, Vec3 at, LivingEntity by, long lands, float damage) {}

    /** Soul fire left burning on the ground (a slam's wake, a scorch ring): it withers and slows what is not Helvar's, never his own. */
    private record Fire(ServerLevel level, Vec3 at, LivingEntity by, double radius, long until) {}

    private static final List<Fire> FIRES = new ArrayList<>();

    /** Soul fire burns at {@code at} (radius {@code r}) for {@code ticks}; vanilla effect clouds would wither their own makers. */
    public static void fire(ServerLevel level, LivingEntity by, Vec3 at, double r, int ticks) {
        FIRES.add(new Fire(level, at, by, r, level.getGameTime() + ticks));
    }

    private static void burn(Fire f, long now) {
        if (now % 3 == 0) for (int i = 0; i < 3; i++) {
            double a = f.level.random.nextDouble() * Math.PI * 2, d = Math.sqrt(f.level.random.nextDouble()) * f.radius;
            f.level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, f.at.x + Math.cos(a) * d, f.at.y + 0.1, f.at.z + Math.sin(a) * d, 1, 0, 0.02, 0, 0);
        }
        if (now % 10 != 0) return;
        for (LivingEntity v : f.level.getEntitiesOfClass(LivingEntity.class, new AABB(f.at, f.at).inflate(f.radius, 1.5, f.radius), v -> v.isAlive()
                && v != f.by && !(f.by != null && f.by.isAlliedTo(v)) && !com.groid.cinematics.lore.helvar.army.Abilities.helvars(v)
                && v.position().subtract(f.at).horizontalDistance() <= f.radius)) {
            v.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 1));
            v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2));
        }
    }

    private Telegraphs() {}

    /** Marks {@code n} spots round {@code target} (one under them, the rest where they would step) for a volley in {@link #VOLLEY_WARN} ticks. */
    public static void volley(ServerLevel level, LivingEntity by, LivingEntity target, int n, float damage) {
        Vec3 c = target.position();
        Vec3 lead = target.getDeltaMovement().multiply(1, 0, 1).scale(14);          // where they are going
        for (int i = 0; i < n; i++) {
            Vec3 at = i == 0 ? c : c.add(lead.scale(0.5 + level.random.nextDouble())).add((level.random.nextDouble() - 0.5) * 7, 0, (level.random.nextDouble() - 0.5) * 7);
            int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(at.x), (int) Math.floor(at.z));
            MARKS.add(new Mark(level, new Vec3(at.x, y, at.z), by, level.getGameTime() + VOLLEY_WARN + i * 2, damage));
        }
        level.playSound(null, target.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.5F, 0.5F);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        for (var it = FIRES.iterator(); it.hasNext(); ) {
            Fire f = it.next();
            long now = f.level.getGameTime();
            if (now >= f.until) it.remove();
            else burn(f, now);
        }
        if (MARKS.isEmpty()) return;
        for (var it = MARKS.iterator(); it.hasNext(); ) {
            Mark m = it.next();
            long now = m.level.getGameTime();
            long left = m.lands - now;
            if (left > 0) {
                float k = 1 - left / (float) VOLLEY_WARN;
                double r = 1.8 - k * 0.6;
                int pts = 14;
                for (int i = 0; i < pts; i++) {
                    if ((i + now) % 2 != 0) continue;
                    double a = i * Math.PI * 2 / pts + now * 0.08;
                    m.level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, m.at.x + Math.cos(a) * r, m.at.y + 0.1, m.at.z + Math.sin(a) * r, 1, 0, 0.01, 0, 0);
                }
                if (left == 8) m.level.playSound(null, net.minecraft.core.BlockPos.containing(m.at), SoundEvents.ARROW_SHOOT, SoundSource.HOSTILE, 1.2F, 0.5F);
                continue;
            }
            it.remove();
            // the arrows come down: three, steep, and whoever still stands in the ring is struck
            for (int i = 0; i < 3; i++) {
                Arrow a = new Arrow(m.level, m.at.x + (m.level.random.nextDouble() - 0.5), m.at.y + 14, m.at.z + (m.level.random.nextDouble() - 0.5));
                if (m.by != null && m.by.isAlive()) a.setOwner(m.by);
                a.setDeltaMovement((m.level.random.nextDouble() - 0.5) * 0.15, -2.6, (m.level.random.nextDouble() - 0.5) * 0.15);
                a.setBaseDamage(2.5);
                a.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
                a.pickup = AbstractArrow.Pickup.DISALLOWED;
                a.getPersistentData().putBoolean("GroidKeptArrow", true);
                m.level.addFreshEntity(a);
            }
            for (LivingEntity v : m.level.getEntitiesOfClass(LivingEntity.class, new AABB(m.at, m.at).inflate(1.6, 2, 1.6),
                    v -> !com.groid.cinematics.lore.helvar.army.Abilities.helvars(v) && v.isAlive() && !(m.by != null && m.by.isAlliedTo(v)))) {
                v.hurt(m.level.damageSources().mobProjectile(v, m.by), m.damage);
                v.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
            }
            m.level.sendParticles(ParticleTypes.SOUL, m.at.x, m.at.y + 0.3, m.at.z, 10, 0.6, 0.1, 0.6, 0.04);
        }
    }
}
