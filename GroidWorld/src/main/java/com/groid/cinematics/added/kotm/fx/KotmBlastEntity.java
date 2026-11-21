package com.groid.cinematics.added.kotm.fx;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: something going off: a sphere of the palette's pulse swelling out and fading, and for the great ones ({@code nuke}) a flash and Alex's Caves'
 * mushroom cloud rising over it, the ground blown out under it and a shockwave running out. It hits once, as it goes off: full at the middle, half at
 * its edge, everyone in it thrown out.
 * Synced: A = radius, B = 1 for a nuke.
 */
public class KotmBlastEntity extends KotmFxEntity {
    private float damage;

    public KotmBlastEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    void set(float radius, float damage, boolean nuke) {
        entityData.set(A, radius);
        entityData.set(B, nuke ? 1F : 0F);
        this.damage = damage;
    }

    public float radius() {
        return a();
    }

    public boolean nuke() {
        return b() > 0.5F;
    }

    /** The sphere's size now, 0..1 of its radius: out fast, held, then thinning. */
    public float swell(float pt) {
        float t = (tickCount + pt) / (nuke() ? 22F : 10F);
        return (float) (1 - Math.pow(1 - Mth.clamp(t, 0, 1), 3));
    }

    public float fade(float pt) {
        float sphereLife = nuke() ? 40F : life();
        return Mth.clamp(1F - (tickCount + pt - sphereLife * 0.45F) / (sphereLife * 0.55F), 0F, 1F);
    }

    @Override
    protected void serverTick() {
        if (tickCount != 1) return;
        ServerLevel s = (ServerLevel) level();
        Vec3 c = position();
        float r = radius();
        s.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, nuke() ? 8F : 2.5F + r * 0.2F, nuke() ? 0.45F : 0.8F);
        if (nuke()) s.playSound(null, c.x, c.y, c.z, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 6F, 0.5F);
        for (LivingEntity v : KotmFx.around(level(), owner, c, r)) {
            double k = 1 - 0.5 * Math.min(1, v.distanceTo(this) / Math.max(1, r));
            if (owner != null) KotmFx.hit(owner, v, (float) (damage * k), nuke());
            KotmFx.fling(v, c, 1.4 * k + 0.4, 0.7 * k + 0.3);
        }
        KotmFx.crater(s, c, nuke() ? Math.min(7, r * 0.45) : Math.min(3, r * 0.3), nuke() ? 30 : 6);
        if (nuke() && owner != null) KotmFx.wave(owner, c, r * 2.2, 1.3, 3.0, damage * 0.4F, palette());
        KotmFx.shake(s, c, r * 3 + 10, nuke() ? 2.2F : 0.6F + r * 0.04F, nuke() ? 40 : 12);
    }

    @Override
    protected void clientTick() {
        if (tickCount != 1 || !nuke()) return;
        KotmFx.screen.flashNear(position(), 120, palette().rgb, 0.85F, 0.035F);
    }
}
