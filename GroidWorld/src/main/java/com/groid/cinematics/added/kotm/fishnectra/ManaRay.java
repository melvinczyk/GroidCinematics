package com.groid.cinematics.added.kotm.fishnectra;

import com.groid.cinematics.added.kotm.KotmBeast;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

/** GROID: the Kaiju Nectra's mana ray (Kaiju Calamity by kodyd): a weightless bolt that bursts on what it hits, or by itself after 13 seconds. Seen by its particles (the original drew an item). */
public class ManaRay extends AbstractArrow {
    private int fly;

    public ManaRay(EntityType<? extends ManaRay> type, Level level) {
        super(type, level);
        setNoGravity(true);
        setSilent(true);
    }

    @Override
    protected ItemStack getPickupItem() {
        return ItemStack.EMPTY;
    }

    private void burst(float power, Level.ExplosionInteraction how) {
        if (getOwner() instanceof KotmBeast b && how == Level.ExplosionInteraction.MOB) b.blast(getX(), getY(), getZ(), power);
        else level().explode(getOwner(), getX(), getY(), getZ(), power, how);
    }

    @Override
    protected void onHitEntity(EntityHitResult r) {
        super.onHitEntity(r);
        if (!level().isClientSide) {
            burst(6.0F, Level.ExplosionInteraction.MOB);
            discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult r) {
        super.onHitBlock(r);
        if (level().isClientSide) return;
        BlockPos p = r.getBlockPos();
        for (BlockPos b : BlockPos.betweenClosed(p.offset(-1, 0, -1), p.offset(1, 0, 1))) level().levelEvent(2005, b, 0);   // bonemeal sparkles
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (level() instanceof ServerLevel s) {
            s.sendParticles(ParticleTypes.END_ROD, getX(), getY(), getZ(), 2, 0.15D, 0.15D, 0.15D, 0.05D);
            s.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY(), getZ(), 1, 0.1D, 0.1D, 0.1D, 0.02D);
        }
        if (inGround) {
            discard();
        } else if (++fly >= 260) {
            burst(4.0F, Level.ExplosionInteraction.NONE);
            discard();
        }
    }
}
