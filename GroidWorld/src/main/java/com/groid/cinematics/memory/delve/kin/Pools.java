package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** Waste pools a Toxic Caves mob leaves on the floor: shown by their particles, a bite of damage and poison every second to whoever stands in one. */
final class Pools {
    private record Pool(Vec3 at, double r, int until, float dmg, Predicate<LivingEntity> hits) {}

    private final Kin owner;
    private final ParticleOptions look;
    private final List<Pool> pools = new ArrayList<>();

    Pools(Kin owner, ParticleOptions look) {
        this.owner = owner;
        this.look = look;
    }

    void add(Vec3 at, double r, int ticks, float dmg, Predicate<LivingEntity> hits) {
        pools.add(new Pool(at, r, owner.tickCount + ticks, dmg, hits));
    }

    void tick() {
        if (!(owner.level() instanceof ServerLevel s) || pools.isEmpty()) return;
        int now = owner.tickCount;
        pools.removeIf(p -> now >= p.until());
        for (Pool p : pools) {
            if (now % 3 == 0)
                s.sendParticles(look, p.at().x, p.at().y + 0.1, p.at().z, (int) Math.max(2, p.r() * 2), p.r() * 0.5, 0.02, p.r() * 0.5, 0.01);
            if (now % 20 != 0) continue;
            for (LivingEntity e : s.getEntitiesOfClass(LivingEntity.class, new AABB(p.at(), p.at()).inflate(p.r(), 1.0, p.r()),
                    e -> e.isAlive() && p.hits().test(e) && e.position().distanceToSqr(p.at()) <= p.r() * p.r() + 0.5)) {
                if (e.hurt(owner.damageSources().magic(), p.dmg())) e.addEffect(new MobEffectInstance(MobEffects.POISON, 50, 0));
            }
        }
    }
}
