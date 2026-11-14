/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.FloatTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.NbtUtils
 *  net.minecraft.nbt.Tag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.entity.Display$BlockDisplay
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.LightLayer
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Quaternionf
 *  org.joml.Vector3f
 */
package com.groid.cinematics.added.bestiary.ability;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class PowerBlock
extends Display.BlockDisplay {
    private int life = 100;
    private BlockState shown;
    private boolean bright;
    private int blockLight = 15;
    private int skyLight = 15;

    public PowerBlock(EntityType<?> type, Level level) {
        super(type, level);
    }

    public static PowerBlock spawn(ServerLevel l, BlockState s, Vec3 at, int life) {
        return PowerBlock.spawn(l, s, at, life, new Quaternionf(), new Vector3f(1.0f), Pivot.CENTRE);
    }

    public static PowerBlock spawn(ServerLevel l, BlockState s, Vec3 at, int life, Quaternionf rot, Vector3f size, Pivot pivot) {
        PowerBlock b = (PowerBlock)com.groid.cinematics.added.bestiary.beasts.Beasts.POWER_BLOCK.get().create((Level)l);
        if (b == null) {
            return null;
        }
        b.life = life;
        b.shown = s;
        b.moveTo(at.x, at.y, at.z, 0.0f, 0.0f);
        BlockPos q = BlockPos.containing((Position)at);
        for (int i = 0; i < 4 && l.getBlockState(q).isSolidRender((BlockGetter)l, q); ++i) {
            q = q.above();
        }
        b.bright = true;
        b.blockLight = l.getBrightness(LightLayer.BLOCK, q);
        b.skyLight = l.getBrightness(LightLayer.SKY, q);
        b.apply(s, rot, size, pivot, 0);
        l.addFreshEntity((Entity)b);
        return b;
    }

    public PowerBlock pose(Quaternionf rot, Vector3f size, Pivot pivot, int ticks) {
        this.apply(this.shown, rot, size, pivot, ticks);
        return this;
    }

    public PowerBlock bright() {
        this.bright = true;
        this.skyLight = 15;
        this.blockLight = 15;
        this.readAdditionalSaveData(this.base());
        return this;
    }

    private CompoundTag base() {
        CompoundTag t = new CompoundTag();
        t.put("block_state", (Tag)NbtUtils.writeBlockState((BlockState)this.shown));
        if (this.bright) {
            CompoundTag br = new CompoundTag();
            br.putInt("block", this.blockLight);
            br.putInt("sky", this.skyLight);
            t.put("brightness", (Tag)br);
        }
        return t;
    }

    public PowerBlock block(BlockState s) {
        this.shown = s;
        return this;
    }

    public PowerBlock to(Vec3 at, int ticks) {
        CompoundTag t = this.base();
        t.putInt("teleport_duration", Math.max(0, Math.min(59, ticks)));
        this.readAdditionalSaveData(t);
        this.moveTo(at.x, at.y, at.z, this.getYRot(), this.getXRot());
        return this;
    }

    public PowerBlock glow(int colour) {
        this.setGlowingTag(true);
        CompoundTag t = this.base();
        t.putInt("glow_color_override", colour);
        this.readAdditionalSaveData(t);
        return this;
    }

    public void life(int ticks) {
        this.life = ticks;
    }

    private void apply(BlockState s, Quaternionf rot, Vector3f size, Pivot pivot, int ticks) {
        this.shown = s;
        Vector3f off = new Vector3f(-size.x / 2.0f, pivot == Pivot.BOTTOM ? 0.0f : -size.y / 2.0f, -size.z / 2.0f);
        rot.transform(off);
        CompoundTag tr = new CompoundTag();
        tr.put("translation", (Tag)PowerBlock.floats(off.x, off.y, off.z));
        tr.put("left_rotation", (Tag)PowerBlock.floats(rot.x, rot.y, rot.z, rot.w));
        tr.put("scale", (Tag)PowerBlock.floats(size.x, size.y, size.z));
        tr.put("right_rotation", (Tag)PowerBlock.floats(0.0f, 0.0f, 0.0f, 1.0f));
        CompoundTag t = this.base();
        t.put("transformation", (Tag)tr);
        t.putInt("interpolation_duration", ticks);
        t.putInt("start_interpolation", 0);
        t.putInt("teleport_duration", 2);
        t.putFloat("view_range", 2.0f);
        this.readAdditionalSaveData(t);
    }

    private static ListTag floats(float ... f) {
        ListTag l = new ListTag();
        for (float v : f) {
            l.add(FloatTag.valueOf((float)v));
        }
        return l;
    }

    public void tick() {
        super.tick();
        if (!this.level().isClientSide && --this.life <= 0) {
            this.discard();
        }
    }

    public boolean shouldBeSaved() {
        return false;
    }

    public static enum Pivot {
        CENTRE,
        BOTTOM;

    }
}

