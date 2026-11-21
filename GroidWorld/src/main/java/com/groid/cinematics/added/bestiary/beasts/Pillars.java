/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Vec3i
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.beasts.Area;
import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class Pillars {
    private final LivingEntity who;
    private final BlockState base;
    private final BlockState top;
    private final int colour;
    private final SoundEvent grow;
    private final SoundEvent broken;
    private final List<BlockPos> tops = new ArrayList<BlockPos>();
    private final List<BlockPos> placed = new ArrayList<BlockPos>();

    public Pillars(LivingEntity who, BlockState base, BlockState top, int colour, SoundEvent grow, SoundEvent broken) {
        this.who = who;
        this.base = base;
        this.top = top;
        this.colour = colour;
        this.grow = grow;
        this.broken = broken;
    }

    public int colour() {
        return this.colour;
    }

    public boolean standing() {
        return !this.tops.isEmpty();
    }

    public boolean holds(BlockPos p) {
        return this.placed.contains(p);
    }

    public void raise(ServerLevel level, Vec3 centre, int n, double r) {
        this.crumble(level);
        double turn = level.random.nextDouble() * Math.PI;
        for (int k = 0; k < n; ++k) {
            double a = turn + (double)k * Math.PI * 2.0 / (double)n;
            BlockPos p = this.floor(level, centre.add(Math.cos(a) * r, 0.0, Math.sin(a) * r));
            if (p == null) continue;
            BlockPos h = p.above();
            BlockPos t = p.above(2);
            level.setBlock(p, this.base, 3);
            level.setBlock(h, this.base, 3);
            level.setBlock(t, this.top, 3);
            level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, this.top), (double)t.getX() + 0.5, (double)t.getY() + 0.5, (double)t.getZ() + 0.5, 30, 0.4, 0.6, 0.4, 0.1);
            this.placed.add(p.immutable());
            this.placed.add(h.immutable());
            this.placed.add(t.immutable());
            this.tops.add(t.immutable());
            level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, this.base), (double)p.getX() + 0.5, (double)(p.getY() + 1), (double)p.getZ() + 0.5, 40, 0.5, 1.0, 0.5, 0.15);
            Area.circle(Vec3.atBottomCenterOf((Vec3i)p), 1.6f).show(level, 1200, this.colour);
            level.playSound(null, p, this.grow, SoundSource.HOSTILE, 2.5f, 0.7f);
        }
    }

    private BlockPos floor(ServerLevel level, Vec3 p) {
        BlockPos c = BlockPos.containing((double)p.x, (double)this.who.getY(), (double)p.z);
        for (int dy = 4; dy >= -6; --dy) {
            BlockPos q = c.above(dy);
            if (!level.getBlockState(q).isSolid() || !level.getBlockState(q.above()).isAir() || !level.getBlockState(q.above(2)).isAir() || !level.getBlockState(q.above(3)).isAir()) continue;
            return q.above();
        }
        return null;
    }

    public boolean tick(ServerLevel level) {
        if (this.tops.isEmpty()) {
            return false;
        }
        boolean fell = false;
        for (int i = this.tops.size() - 1; i >= 0; --i) {
            BlockPos t = this.tops.get(i);
            if (!level.getBlockState(t).is(this.top.getBlock())) {
                this.tops.remove(i);
                this.shatter(level, t);
                fell = true;
                continue;
            }
            if (this.who.tickCount % 5 != 0) continue;
            BeastFx.one(level, BeastFx.WARD, this.colour, this.who.getId(), Vec3.atCenterOf((Vec3i)t), Vec3.ZERO);
        }
        return fell && this.tops.isEmpty();
    }

    private void shatter(ServerLevel level, BlockPos t) {
        Vec3 a = Vec3.atCenterOf((Vec3i)t);
        Vec3 b = this.who.position().add(0.0, (double)this.who.getBbHeight() * 0.6, 0.0);
        BeastFx.burst(level, BeastFx.SHARD, this.colour, 1.3f, a, 30, 0.5, 0.35, 0.35);
        BeastFx.burst(level, BeastFx.SPARK, this.colour, 1.4f, a, 24, 0.4, 0.3, 0.25);
        for (int k = 0; k < 24; ++k) {
            Vec3 p = a.lerp(b, (double)k / 24.0);
            BeastFx.one(level, BeastFx.SPARK, this.colour, 1.1f, p, b.subtract(a).normalize().scale(0.25).add(0.0, 0.05, 0.0));
        }
        level.playSound(null, t, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.HOSTILE, 4.0f, 0.6f);
        Area.shake(level, a, 0.4f, 12.0f, 8);
        for (int dy = 0; dy >= -2; --dy) {
            BlockPos q = t.above(dy);
            if (!this.placed.remove(q)) continue;
            BlockState s = level.getBlockState(q);
            if (!s.isAir()) {
                level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, s), (double)q.getX() + 0.5, (double)q.getY() + 0.5, (double)q.getZ() + 0.5, 24, 0.3, 0.3, 0.3, 0.1);
            }
            level.setBlock(q, Blocks.AIR.defaultBlockState(), 3);
        }
        Area.clear(level, Vec3.atBottomCenterOf((Vec3i)t.below(2)), 2.0f);
        level.playSound(null, t, this.broken, SoundSource.HOSTILE, 3.0f, 0.8f);
    }

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putLongArray("Tops", this.tops.stream().mapToLong(BlockPos::asLong).toArray());
        t.putLongArray("Placed", this.placed.stream().mapToLong(BlockPos::asLong).toArray());
        return t;
    }

    public void load(CompoundTag t) {
        this.tops.clear();
        this.placed.clear();
        for (long l : t.getLongArray("Tops")) {
            this.tops.add(BlockPos.of((long)l));
        }
        for (long l : t.getLongArray("Placed")) {
            this.placed.add(BlockPos.of((long)l));
        }
    }

    public void crumble(ServerLevel level) {
        for (BlockPos t : new ArrayList<BlockPos>(this.tops)) {
            this.shatter(level, t);
        }
        this.tops.clear();
        for (BlockPos q : this.placed) {
            if (level.getBlockState(q).isAir()) continue;
            level.setBlock(q, Blocks.AIR.defaultBlockState(), 3);
        }
        this.placed.clear();
    }
}

