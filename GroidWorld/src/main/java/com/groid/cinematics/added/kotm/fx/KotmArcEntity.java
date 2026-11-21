package com.groid.cinematics.added.kotm.fx;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: a lightning arc from where it stands to an end point (a strike from the sky, a bolt from a gun, a chain between victims): a jagged, flickering
 * line of light. It strikes the end at once, and with {@code chains} left leaps on from whoever it hit to the next foe within 10 blocks.
 * Synced: A, B, C = the end, relative to its position.
 */
public class KotmArcEntity extends KotmFxEntity {
    private float damage;
    private int chains;
    private Set<Integer> struck = new HashSet<>();

    public KotmArcEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    void set(Vec3 end, float damage, int chains, Set<Integer> struck) {
        Vec3 d = end.subtract(position());
        entityData.set(A, (float) d.x);
        entityData.set(B, (float) d.y);
        entityData.set(C, (float) d.z);
        this.damage = damage;
        this.chains = chains;
        if (struck != null) this.struck = struck;
    }

    public Vec3 end() {
        return new Vec3(a(), b(), c());
    }

    @Override
    protected void serverTick() {
        if (tickCount != 1 || owner == null) return;
        ServerLevel s = (ServerLevel) level();
        Vec3 at = position().add(end());
        s.playSound(null, at.x, at.y, at.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 2.5F, 1.2F + random.nextFloat() * 0.3F);
        LivingEntity hitOne = null;
        for (LivingEntity v : KotmFx.around(level(), owner, at, 1.8)) {
            if (struck.contains(v.getId())) continue;
            struck.add(v.getId());
            KotmFx.hit(owner, v, damage, true);
            hitOne = v;
        }
        if (chains > 0 && hitOne != null) {
            LivingEntity from = hitOne;
            LivingEntity next = KotmFx.around(level(), owner, from.position(), 10).stream().filter(v -> !struck.contains(v.getId())).findFirst().orElse(null);
            if (next != null) KotmFx.arc(owner, from.getBoundingBox().getCenter(), next.getBoundingBox().getCenter(), damage * 0.8F, chains - 1, palette(), struck);
        }
    }
}
