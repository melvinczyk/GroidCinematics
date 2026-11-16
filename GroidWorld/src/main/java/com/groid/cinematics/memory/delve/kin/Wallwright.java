package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.ArrayList;
import java.util.List;

/**
 * Wallwright (Stone Labyrinth, new): a mason construct of mossy stone brick with a trowel and a hod of bricks. It lifts both arms and slams
 * the ground: mossy brick walls three high rise round you on three sides (behind you and to either side), open only toward it, for eight
 * seconds. Up close it swings its trowel. Answer: when its arms go up, step aside (the walls rise where you stood); or break out through the
 * open side and fight it there. The walls only fill air and crumble back to air.
 */
public class Wallwright extends Kin {
    private static final BlockState WALL = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
    private final List<BlockPos> raised = new ArrayList<>();
    private int raisedAt;

    public Wallwright(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("swipe", "swipe", 16, 20, 0, 3.4, 10, true, e -> true, (tg, t) -> {
            if (tg != null && t < 7) getLookControl().setLookAt(tg);
            if (t == 9) {
                sound(SoundEvents.STONE_HIT, 1.2f, 0.7f);
                hitArc(3.4, 60, dmg(), 0.7);
            }
        });
        move("raise", "raise", 32, 220, 3, 12, 8, true, e -> raised.isEmpty(), (tg, t) -> {
            if (tg != null && t < 12) getLookControl().setLookAt(tg);
            if (t < 15 && tg != null) ring(tg.position(), 2.5, t / 15.0);
            if (t == 15 && tg != null) build(tg);
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 48).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.FOLLOW_RANGE, 24);
    }

    /** Three wall segments round the target's spot (behind and both sides as seen from here), five long and three high, air only. */
    private void build(LivingEntity tg) {
        Vec3 d = position().subtract(tg.position()).multiply(1, 0, 1);
        if (d.lengthSqr() < 1e-3) d = facing();
        int fx, fz;                                                     // toward the Wallwright, snapped to an axis
        if (Math.abs(d.x) > Math.abs(d.z)) { fx = (int) Math.signum(d.x); fz = 0; } else { fx = 0; fz = (int) Math.signum(d.z); }
        int px = -fz, pz = fx;
        BlockPos c = tg.blockPosition();
        List<BlockPos> spots = new ArrayList<>();
        for (int i = -2; i <= 2; i++) {
            spots.add(c.offset(-2 * fx + i * px, 0, -2 * fz + i * pz));                  // behind
            if (i > -2) {
                spots.add(c.offset(2 * px + i * fx, 0, 2 * pz + i * fz));               // the sides, from the back corner forward
                spots.add(c.offset(-2 * px + i * fx, 0, -2 * pz + i * fz));
            }
        }
        for (BlockPos b : spots)
            for (int y = 0; y < 3; y++) {
                BlockPos p = b.above(y);
                if (level().getBlockState(p).isAir() && level().getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(p)).isEmpty()) {
                    level().setBlock(p, WALL, 3);
                    raised.add(p);
                    if (y == 0) particles(new BlockParticleOption(ParticleTypes.BLOCK, WALL), Vec3.atCenterOf(p), 6, 0.4, 0.1);
                }
            }
        raisedAt = tickCount;
        sound(SoundEvents.STONE_PLACE, 1.4f, 0.6f);
        sound(SoundEvents.GENERIC_EXPLODE, 0.5f, 1.6f);
    }

    private void crumble() {
        for (BlockPos p : raised)
            if (level().getBlockState(p).is(WALL.getBlock())) {
                level().setBlock(p, Blocks.AIR.defaultBlockState(), 3);
                particles(new BlockParticleOption(ParticleTypes.BLOCK, WALL), Vec3.atCenterOf(p), 4, 0.4, 0.05);
            }
        if (!raised.isEmpty()) sound(SoundEvents.STONE_BREAK, 1.0f, 0.7f);
        raised.clear();
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && !raised.isEmpty() && tickCount - raisedAt > 160) crumble();
    }

    @Override
    public void die(DamageSource src) {
        if (!level().isClientSide) crumble();
        super.die(src);
    }

    @Override
    public void remove(RemovalReason r) {
        if (!level().isClientSide) crumble();
        super.remove(r);
    }

    @Override
    protected double preferredRange() {
        return 2.6;
    }

    @Override
    protected int tint() {
        return 0x9A9A8E;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 28;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.STONE_STEP;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.STONE_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.STONE_BREAK;
    }
}
