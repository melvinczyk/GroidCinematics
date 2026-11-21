package com.groid.cinematics.added.beast;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.function.Consumer;

/**
 * GROID: a breath, spit or beam that really leaves the beast's mouth. The original Unnamed breath started at the box's eye (the middle of a 17-block
 * body) and reached 2-4 blocks, with every flame a particle at a block corner. Here the mouth is the posed head zone ({@link BeastParts}, which
 * follows the animation's own bones), the breath is a cone along the way the head points, and its flames, hits and reach are the same cone:
 * a victim is hit where the cone is, not where a particle was.
 * <p>Damage is the beast's attack attribute times {@link BeastDamage.Move}; a victim is hit at most once every {@code interval} ticks.</p>
 */
public final class BeastBreath {
    private BeastBreath() {}

    /** The mouth, in the world: the head zone's front, or out along the facing at the head's height for a beast with no zones. */
    public static Vec3 mouth(Entity mob) {
        Vec3 f = BeastBody.forward(mob);
        BeastParts bp = BeastParts.get(mob);
        if (bp != null) {
            for (var p : bp.parts()) {
                if (p instanceof BeastPart bpart && bpart.partName().equals("head")) {
                    AABB b = bpart.getBoundingBox();
                    double half = Math.max(b.getXsize(), b.getZsize()) * 0.5;
                    return b.getCenter().add(f.scale(half * 0.7)).add(0, -b.getYsize() * 0.15, 0);
                }
            }
        }
        BeastBody.Profile prof = BeastBody.of(mob);
        double out = prof == null ? mob.getBbWidth() : prof.front() * 0.95;
        return mob.position().add(f.scale(out)).add(0, mob.getBbHeight() * 0.8, 0);
    }

    /** Where the breath points: the beast's facing, tilted toward its target's chest so it cannot sail over or under. */
    public static Vec3 aim(Entity mob, Vec3 from) {
        Vec3 f = BeastBody.forward(mob);
        if (mob instanceof net.minecraft.world.entity.Mob m && m.getTarget() != null) {
            LivingEntity t = m.getTarget();
            Vec3 to = t.position().add(0, t.getBbHeight() * 0.5, 0).subtract(from);
            double hor = Math.sqrt(to.x * to.x + to.z * to.z);
            if (hor > 0.5) f = new Vec3(f.x, Mth.clamp(to.y / hor, -0.6, 0.4), f.z).normalize();
        }
        return f;
    }

    /**
     * One tick of breath: flames along the cone, and its victims hurt (and burning, via {@code onHit}). Call each tick the breath is on.
     * @param length how far it reaches from the mouth; @param radius the cone's half width at its end (it starts at a fifth of that)
     */
    public static void tick(ServerLevel level, Entity mob, ParticleOptions flame, double length, double radius, BeastDamage.Move move, int interval,
                            Consumer<LivingEntity> onHit) {
        tick(level, mob, flame, length, radius, move, interval, onHit, level.damageSources().onFire());
    }

    /** As above with the damage's own source (a frost or water breath is not fire). */
    public static void tick(ServerLevel level, Entity mob, ParticleOptions flame, double length, double radius, BeastDamage.Move move, int interval,
                            Consumer<LivingEntity> onHit, DamageSource src) {
        Vec3 o = mouth(mob), d = aim(mob, o);
        for (int i = 0; i < 14; i++) {   // flames leave the mouth at speed, spreading with the cone
            double t = level.random.nextDouble();
            double spread = (0.2 + 0.8 * t) * radius * 0.35;
            Vec3 p = o.add(d.scale(t * 1.2));
            level.sendParticles(flame, p.x, p.y, p.z, 0, d.x + level.random.nextGaussian() * spread * 0.15, d.y + level.random.nextGaussian() * spread * 0.15,
                    d.z + level.random.nextGaussian() * spread * 0.15, 0.9 + level.random.nextDouble() * 0.5);
        }
        AABB box = new AABB(o, o.add(d.scale(length))).inflate(radius);
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != mob && e.isAlive() && !BeastParts.isBeast(e))) {
            Vec3 c = v.position().add(0, v.getBbHeight() * 0.5, 0);
            double along = c.subtract(o).dot(d);
            if (along < 0 || along > length + v.getBbWidth()) continue;
            double off = c.subtract(o.add(d.scale(along))).length();
            double width = radius * (0.2 + 0.8 * Math.min(1, along / length)) + v.getBbWidth() * 0.5 + v.getBbHeight() * 0.25;
            if (off > width) continue;
            var tag = v.getPersistentData();
            String key = "BeastBreath" + mob.getId();
            if (v.tickCount - tag.getInt(key) < interval && tag.contains(key)) continue;   // hit once per interval, however the cones overlap
            tag.putInt(key, v.tickCount);
            onHit.accept(v);
            BeastDamage.hurt(v, src, mob, move);
            if (v.isBlocking()) {   // a breath is not blocked: it breaks the guard
                if (v instanceof Player p) {
                    var item = p.getUseItem();
                    if (item.getItem() instanceof ShieldItem) p.getCooldowns().addCooldown(item.getItem(), 100);
                }
                v.stopUsingItem();
            }
        }
    }
}
