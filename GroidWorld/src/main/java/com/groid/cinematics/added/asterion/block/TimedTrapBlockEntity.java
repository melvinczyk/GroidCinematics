package com.groid.cinematics.added.asterion.block;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.effect.GreekFireBurn;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The trap's timer and its burst: eight ticks of fire down a line up to seven blocks long (14 damage and Greek fire on the first), or of poison gas. */
public final class TimedTrapBlockEntity extends BlockEntity {
    private int seconds, remaining, burst;
    private boolean powered;

    public TimedTrapBlockEntity(BlockPos pos, BlockState state) {
        super(Asterion.TRAP_BLOCK_ENTITY, pos, state);
    }

    /** A redstone edge: fires when the signal comes on. */
    void power(boolean on) {
        if (on && !powered && burst == 0) fire();
        powered = on;
        setChanged();
    }

    private void fire() {
        burst = 8;
        if (level != null) {
            level.setBlock(worldPosition, getBlockState().setValue(TimedTrapBlock.ACTIVE, true), 3);
            level.playSound(null, worldPosition, ((TimedTrapBlock) getBlockState().getBlock()).gas() ? SoundEvents.FIRE_EXTINGUISH : SoundEvents.BLAZE_SHOOT, SoundSource.BLOCKS, 0.8f, 1.25f);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag out) {
        super.saveAdditional(out);
        out.putInt("PeriodSeconds", seconds);
        out.putInt("RemainingTicks", remaining);
        out.putInt("BurstTicks", burst);
        out.putBoolean("Powered", powered);
    }

    @Override
    public void load(CompoundTag in) {
        super.load(in);
        seconds = Mth.clamp(in.getInt("PeriodSeconds"), 0, 60);
        remaining = Mth.clamp(in.contains("RemainingTicks") ? in.getInt("RemainingTicks") : seconds * 20, 0, 1200);
        burst = Mth.clamp(in.getInt("BurstTicks"), 0, 8);
        powered = in.getBoolean("Powered");
    }

    public static void tick(Level world, BlockPos pos, BlockState state, TimedTrapBlockEntity trap) {
        if (!(world instanceof ServerLevel level)) return;
        if (trap.seconds > 0 && --trap.remaining <= 0) {
            trap.remaining = trap.seconds * 20;
            trap.fire();
            state = level.getBlockState(pos);
        }
        if (trap.burst <= 0) return;
        boolean gas = ((TimedTrapBlock) state.getBlock()).gas();
        Vec3 dir = Vec3.atLowerCornerOf(state.getValue(TimedTrapBlock.FACING).getNormal());
        Vec3 start = Vec3.atCenterOf(pos).add(dir.scale(0.56));
        boolean first = trap.burst == 8;
        if (gas) {
            for (int i = 0; i < 6; i++) {
                Vec3 v = dir.scale(0.25 + level.random.nextDouble() * 0.2).add(level.random.nextGaussian() * 0.06, level.random.nextGaussian() * 0.06, level.random.nextGaussian() * 0.06);
                level.sendParticles(ParticleTypes.SNEEZE, start.x, start.y, start.z, 0, v.x, v.y, v.z, 1.0);
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, start.x, start.y, start.z, 0, v.x * 0.5, v.y * 0.5, v.z * 0.5, 1.0);
            }
            if (trap.burst % 2 == 0) {
                AABB cloud = new AABB(start, start.add(dir.scale(4.5))).inflate(1.3);
                for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, cloud)) {
                    victim.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1));
                    victim.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0));
                }
            }
        } else {
            Vec3 end = level.clip(new ClipContext(start, start.add(dir.scale(7.0)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null)).getLocation();
            double length = start.distanceTo(end);
            for (double d = 0; d < length; d += 0.6) {
                Vec3 p = start.add(dir.scale(d));
                level.sendParticles(Asterion.GREEK_FIRE, p.x, p.y, p.z, 0, dir.x, dir.y, dir.z, 0.35);
            }
            if (first) {
                level.sendParticles(Asterion.GREEK_FIRE_SOOT, start.x, start.y, start.z, 5, 0.1, 0.1, 0.1, 0.01);
                for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(0.4)))
                    if (victim.getBoundingBox().inflate(0.3).clip(start, end).isPresent() || victim.getBoundingBox().inflate(0.3).contains(start)) {
                        victim.hurt(level.damageSources().inFire(), 14f);
                        GreekFireBurn.ignite(victim, 5f);
                    }
            }
        }
        if (--trap.burst == 0) level.setBlock(pos, state.setValue(TimedTrapBlock.ACTIVE, false), 3);
        trap.setChanged();
    }
}
