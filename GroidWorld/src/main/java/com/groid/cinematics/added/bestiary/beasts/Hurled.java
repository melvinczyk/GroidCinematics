/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Holder
 *  net.minecraft.core.Holder$Reference
 *  net.minecraft.core.Position
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.FloatTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.NbtUtils
 *  net.minecraft.nbt.Tag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.damagesource.DamageTypes
 *  net.minecraft.world.entity.Display$BlockDisplay
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.beasts.Area;
import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import com.groid.cinematics.added.bestiary.beasts.Shots;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Position;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Hurled {
    public static final String TAG = "skarrn_beast_flung";
    private final Display.BlockDisplay shown;
    private final Entity owner;
    private final BlockState block;
    private final Vec3 from;
    private final Vec3 to;
    private final int ticks;
    private final double arc;
    private final float damage;
    private final float spin;
    private int t;
    private int dust = 14204036;

    public Hurled dust(int colour) {
        this.dust = colour;
        return this;
    }

    public Vec3 now() {
        return this.at(Math.min(1.0, (double)this.t / (double)this.ticks));
    }

    private Hurled(Display.BlockDisplay shown, Entity owner, BlockState block, Vec3 from, Vec3 to, int ticks, double arc, float damage, float spin) {
        this.shown = shown;
        this.owner = owner;
        this.block = block;
        this.from = from;
        this.to = to;
        this.ticks = ticks;
        this.arc = arc;
        this.damage = damage;
        this.spin = spin;
    }

    public static Hurled toss(ServerLevel level, Entity owner, BlockState block, Vec3 from, Vec3 to, int ticks, double arc, float damage, float size, int markColour) {
        Display.BlockDisplay d = (Display.BlockDisplay)EntityType.BLOCK_DISPLAY.create((Level)level);
        if (d == null) {
            return null;
        }
        CompoundTag tag = new CompoundTag();
        tag.put("block_state", (Tag)NbtUtils.writeBlockState((BlockState)block));
        tag.putInt("teleport_duration", 1);
        CompoundTag tr = new CompoundTag();
        tr.put("translation", (Tag)Hurled.floats(-size / 2.0f, -size / 2.0f, -size / 2.0f));
        tr.put("scale", (Tag)Hurled.floats(size, size, size));
        tr.put("left_rotation", (Tag)Hurled.floats(0.0f, 0.0f, 0.0f, 1.0f));
        tr.put("right_rotation", (Tag)Hurled.floats(0.0f, 0.0f, 0.0f, 1.0f));
        tag.put("transformation", (Tag)tr);
        d.load(tag);
        d.addTag(TAG);
        d.moveTo(from.x, from.y, from.z, level.random.nextFloat() * 360.0f, 0.0f);
        level.addFreshEntity((Entity)d);
        Area.circle(to, 1.4f).show(level, ticks, markColour);
        return new Hurled(d, owner, block, from, to, Math.max(4, ticks), arc, damage, 14.0f + level.random.nextFloat() * 22.0f);
    }

    private static ListTag floats(float ... f) {
        ListTag l = new ListTag();
        for (float v : f) {
            l.add(FloatTag.valueOf((float)v));
        }
        return l;
    }

    public Vec3 at(double k) {
        return this.from.lerp(this.to, k).add(0.0, this.arc * 4.0 * k * (1.0 - k), 0.0);
    }

    public boolean tick(ServerLevel level) {
        if (!this.shown.isAlive()) {
            return true;
        }
        ++this.t;
        double k = (double)this.t / (double)this.ticks;
        Vec3 p = this.at(Math.min(1.0, k));
        this.shown.moveTo(p.x, p.y, p.z, this.shown.getYRot() + this.spin, this.shown.getXRot() + this.spin * 0.7f);
        if (this.t % 2 == 0) {
            level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.FALLING_DUST, this.block), p.x, p.y, p.z, 2, 0.2, 0.2, 0.2, 0.0);
        }
        if (k < 1.0 && Shots.shotDown(level, p, 0.9)) {
            this.land(level, p);
            return true;
        }
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(0.7), this::hurts)) {
            if (!this.strike(level, e, p)) continue;
            this.land(level, p);
            return true;
        }
        if (this.t >= this.ticks) {
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(this.to, this.to).inflate(1.6, 1.5, 1.6), this::hurts)) {
                if (!Area.circle(this.to, 1.4f).contains((Entity)e)) continue;
                this.strike(level, e, this.to.add(0.0, 0.5, 0.0));
            }
            this.land(level, this.to);
            return true;
        }
        return false;
    }

    private boolean hurts(LivingEntity e) {
        Player p;
        return e != this.owner && e.isAlive() && (!(e instanceof Player) || !(p = (Player)e).isCreative() && !p.isSpectator());
    }

    private boolean strike(ServerLevel level, LivingEntity e, Vec3 where) {
        if (Shots.shielded(e, where.subtract(this.now().subtract(this.at(Math.max(0.0, (double)(this.t - 2) / (double)this.ticks))).scale(3.0)))) {
            return true;
        }
        Holder.Reference type = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_PROJECTILE);
        e.hurt(new DamageSource((Holder)type, null, this.owner, where), this.damage);
        return true;
    }

    private void land(ServerLevel level, Vec3 p) {
        level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, this.block), p.x, p.y + 0.3, p.z, 30, 0.5, 0.3, 0.5, 0.15);
        level.sendParticles((ParticleOptions)BeastFx.SAND.get().of(this.dust, 1.2f), p.x, p.y + 0.3, p.z, 8, 0.6, 0.2, 0.6, 0.05);
        level.playSound(null, BlockPos.containing((Position)p), this.block.getSoundType().getBreakSound(), SoundSource.HOSTILE, 1.4f, 0.8f);
        this.shown.discard();
    }

    public void drop() {
        this.shown.discard();
    }

    public static void tickAll(ServerLevel level, List<Hurled> all) {
        all.removeIf(h -> h.tick(level));
    }
}

