package com.groid.cinematics.lore.helvar.army;

import com.groid.cinematics.CineConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The Drummers. Every Dirge Drummer in the world beats war drums that everything of Helvar's within {@code drumRange} blocks fights harder to:
 * Strength III, Haste II and Regeneration II, renewed every two seconds while the drummer lives. Drummers stack nothing (the effects are the
 * same) but a host with eight of them is never out of reach of one; the answer is to find them and kill them first.
 */
public final class Drums {
    private static final Set<Mob> DRUMMERS = Collections.newSetFromMap(new WeakHashMap<>());

    private Drums() {}

    public static void join(Mob m) {
        if ("drummer".equals(m.getPersistentData().getString(Units.KIND))) DRUMMERS.add(m);
    }

    /** Every two seconds. */
    public static void tick(ServerLevel level) {
        for (Mob d : new ArrayList<>(DRUMMERS)) {
            if (d.isRemoved() || !d.isAlive()) { DRUMMERS.remove(d); continue; }
            if (d.level() != level) continue;
            for (Mob m : level.getEntitiesOfClass(Mob.class, new AABB(d.blockPosition()).inflate(CineConfig.DRUM_RANGE.get(), 12, CineConfig.DRUM_RANGE.get()), m -> m.isAlive() && !(m instanceof HostEntities.Ephemeral)
                    && !"banner".equals(m.getPersistentData().getString(Units.KIND)) && Aggro.hosts(m))) {
                m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 70, 2, true, false));
                m.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 70, 1, true, false));
                m.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 70, 1, true, false));
            }
            level.sendParticles(ParticleTypes.NOTE, d.getX(), d.getY() + d.getBbHeight() + 0.4, d.getZ(), 2, 0.5, 0.3, 0.5, 1);
            if (level.random.nextInt(2) == 0 && level.getNearestPlayer(d, 220) != null) HostSfx.boom(level, d.position(), 6F, 0.8F + level.random.nextFloat() * 0.2F);
        }
    }
}
