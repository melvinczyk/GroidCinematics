package com.groid.cinematics.memory;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkHooks;

/**
 * The orb laid on an altar in the Memory Hall: the picture only (docs/delve/MEMORY_HALL.md). It is drawn on the client ({@code client/OrbFx}): it rises from the
 * stone, turns, bobs and wears its tier's light, with two rings turning round it and motes drifting up; taken back it lifts and flares out. The server
 * only places it, tags it and sends the end ({@link #vanish}).
 */
public final class OrbDisplay extends Entity {
    public static final int RISE = 18, VANISH = 12;
    private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(OrbDisplay.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(OrbDisplay.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ENDING = SynchedEntityData.defineId(OrbDisplay.class, EntityDataSerializers.INT);   // the age it began to vanish; -1 while it lies

    public OrbDisplay(EntityType<? extends OrbDisplay> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(ITEM, ItemStack.EMPTY);
        entityData.define(COLOR, 0xC9A0DC);
        entityData.define(ENDING, -1);
    }

    public ItemStack item() {
        return entityData.get(ITEM);
    }

    public void setItem(ItemStack s) {
        entityData.set(ITEM, s.copyWithCount(1));
    }

    public int color() {
        return entityData.get(COLOR);
    }

    public void setColor(int rgb) {
        entityData.set(COLOR, rgb);
    }

    /** Age at which it began to vanish, or -1. */
    public int endingAt() {
        return entityData.get(ENDING);
    }

    /** Lifts and flares out; gone a moment later. */
    public void vanish() {
        if (endingAt() < 0) entityData.set(ENDING, tickCount);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.memory.client.OrbFx.motes(this));
        else if (endingAt() >= 0 && tickCount >= endingAt() + VANISH + 1) discard();
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected AABB makeBoundingBox() {
        return new AABB(getX() - 0.2, getY(), getZ() - 0.2, getX() + 0.2, getY() + 0.8, getZ() + 0.2);
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {}

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
