package com.groid.cinematics.lore.helvar.army;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

/**
 * One of Helvar's Treacherous Candles, set burning in his hall in his first life: the Sanctum's own candle (Jaden's Nether Expansion's
 * model, drawn by client/TreacherousCandleRenderer; a blue candle without that mod), its blue flame chained to a challenger. Not a block:
 * nothing of his hall is touched. Three blows put it out, or a hand pinching the wick; then it is gone, and the fight knows it.
 */
public class TreacherousCandle extends Entity implements HostEntities.Ephemeral {
    public static final int HOLDS = 3;
    private static final EntityDataAccessor<Integer> STRUCK = SynchedEntityData.defineId(TreacherousCandle.class, EntityDataSerializers.INT);
    private int lastStruck = -100;

    public TreacherousCandle(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(STRUCK, 0);
    }

    /** Blows taken, 0..{@link #HOLDS}. */
    public int struck() {
        return entityData.get(STRUCK);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean isAttackable() {
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide() || isRemoved() || !(source.getEntity() instanceof Player)) return false;
        if (tickCount - lastStruck < 6) return false;                // one blow a swing
        lastStruck = tickCount;
        strike(1);
        return true;
    }

    @Override
    public InteractionResult interact(Player p, InteractionHand hand) {
        if (level().isClientSide()) return InteractionResult.SUCCESS;
        strike(HOLDS);                                               // pinched out
        return InteractionResult.CONSUME;
    }

    private void strike(int n) {
        int k = Math.min(HOLDS, struck() + n);
        entityData.set(STRUCK, k);
        level().playSound(null, blockPosition(), SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.HOSTILE, 1.6F, 0.5F + 0.2F * k);
        if (k >= HOLDS) {
            level().playSound(null, blockPosition(), SoundEvents.CANDLE_EXTINGUISH, SoundSource.HOSTILE, 2F, 0.6F);
            if (level() instanceof ServerLevel sl) {
                SoulFx.spawn(sl, SoulFx.BURST, position().add(0, 1.3, 0), 18, 1.6F, 0, 0);
                sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.5, getZ(), 6, 0.1, 0.2, 0.1, 0.02);
            }
            discard();
        }
    }

    @Override
    public void tick() {
        super.tick();
        setDeltaMovement(0, 0, 0);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {}

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
