/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityDimensions
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.entity.PartEntity
 *  org.jetbrains.annotations.Nullable
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.v21.SyncBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import org.jetbrains.annotations.Nullable;

public class BeastPart
extends PartEntity<Mob> {
    final float weight;
    private final EntityDimensions size;
    @Nullable
    public String bone;
    public float bx;
    public float by;
    public float bz;

    public float weight() {
        return this.weight;
    }

    public BeastPart(Mob parent, float w, float h, float weight) {
        super(parent);
        this.size = EntityDimensions.scalable((float)w, (float)h);
        this.weight = weight;
        this.refreshDimensions();
    }

    public BeastPart on(String bone, float x, float y, float z) {
        this.bone = bone;
        this.bx = x;
        this.by = y;
        this.bz = z;
        return this;
    }

    public void centre(Vec3 c) {
        this.place(c.subtract(0.0, (double)(this.getBbHeight() / 2.0f), 0.0));
    }

    public void place(Vec3 at) {
        this.xo = this.getX();
        this.yo = this.getY();
        this.zo = this.getZ();
        this.xOld = this.xo;
        this.yOld = this.yo;
        this.zOld = this.zo;
        this.setPos(at);
    }

    public boolean hurt(DamageSource src, float amount) {
        Host h;
        Entity entity;
        return !this.isInvulnerableTo(src) && (entity = this.getParent()) instanceof Host && (h = (Host)entity).hurtPart(this, src, amount);
    }

    public boolean isPickable() {
        Host h;
        Entity entity;
        return ((Mob)this.getParent()).isAlive() && (!((entity = this.getParent()) instanceof Host) || (h = (Host)entity).partsPickable());
    }

    public boolean is(Entity e) {
        return this == e || this.getParent() == e;
    }

    public EntityDimensions getDimensions(Pose pose) {
        return this.size;
    }

    public boolean shouldBeSaved() {
        return false;
    }

    protected void defineSynchedData() {
        SyncBuilder b = new SyncBuilder(this.entityData);
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    public static interface Host {
        public boolean hurtPart(BeastPart var1, DamageSource var2, float var3);

        default public boolean partsPickable() {
            return true;
        }
    }
}

