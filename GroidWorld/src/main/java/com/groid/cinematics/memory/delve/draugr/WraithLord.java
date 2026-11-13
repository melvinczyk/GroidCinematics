package com.groid.cinematics.memory.delve.draugr;

import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Wraith Lord (Draugr Barrow miniboss, on the Skeleton Warrior): a barrow lord gone to mist, floating a hand above the floor. Claw rakes and a
 * lunge, a grave chill that slows everything round it, and the wall-walk: it sinks into the floor and steps out of a wall behind you. The wall
 * it will use frosts over first; strike it as it steps out (the first 8 ticks) and it reels.
 */
public class WraithLord extends Barrow {
    private Vec3 exit, wallFace;
    private Vec3 lungeDir;

    public WraithLord(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setNoGravity(true);
        move("claw_rake", "claw_rake", 22, 12, 0, 3.6, 7, false, e -> true, (tg, t) -> {
            if (t < 9) track(tg);
            if (t == 11) {
                fx("cleave", position(), facing(), 0.9);
                sound(ModSounds.WEAPON_SWORD_SLASH, 1, 1.3f);
                for (LivingEntity e : arc(3.6, 70)) if (strike(e, dmg(), 0.5)) chill(e, 50, 1);
            }
        });
        move("claw_lunge", "claw_lunge", 20, 60, 3, 8, 4, false, e -> hasLineOfSight(e), (tg, t) -> {
            if (t < 7) track(tg);
            if (t == 7) lungeDir = tg == null ? facing() : lead(tg, 4).subtract(position()).multiply(1, 0, 1).normalize();
            if (t >= 7 && t <= 11 && lungeDir != null) {
                dashTowards(lungeDir, 0.9);
                if (t == 10) for (LivingEntity e : foes(position().add(lungeDir.scale(1.2)), 1.8)) if (strike(e, dmg() * 1.2f, 0.8)) chill(e, 40, 1);
            }
        });
        move("wall_walk", "wall_sink", 24, 220, 3, 16, 5, true, e -> findExit(e), (tg, t) -> {
            if (t == 2) {
                fx("wall_frost", exit.add(wallFace.scale(-0.45)).add(0, 1.2, 0), wallFace, 1.0);    // the tell: its exit frosts over
                sound(ModSounds.FROST_CHARGE, 1.5f, 0.6f);
            }
            if (t == 14) fx("wraith_smoke", position(), null, 1.0);
            if (t == 20) {
                setInvisible(true);
                noPhysics = true;
            }
            if (t == 23) {
                moveTo(exit.x, exit.y + 0.4, exit.z, getYRot(), 0);
                if (tg != null) track(tg);
            }
        }, "wall_emerge");
        move("wall_emerge", "wall_emerge", 24, 0, 0, 64, 0, true, e -> true, (tg, t) -> {
            if (t == 0) {
                setInvisible(false);
                noPhysics = false;
                fx("wraith_smoke", position(), null, 1.0);
                sound(SoundEvents.SOUL_ESCAPE, 2, 0.6f);
            }
            if (t < 8) track(tg);
            if (t == 12) {
                fx("cleave", position(), facing(), 1.1);
                for (LivingEntity e : arc(3.8, 80)) if (strike(e, dmg() * 1.3f, 0.9)) chill(e, 60, 2);
            }
        });
        move("grave_chill", "grave_chill", 40, 200, 0, 7, 3, true, e -> true, (tg, t) -> {
            if (t == 10) {
                fx("chill", position(), null, 1.2);
                sound(ModSounds.DRAUGR_FROST_SPELL, 1.6f, 0.7f);
            }
            if (t >= 10 && t <= 32 && t % 4 == 2)
                for (LivingEntity e : foes(position(), 6)) if (e.hurt(damageSources().indirectMagic(this, this), dmg() * 0.25f)) chill(e, 40, 2);
        });
        move("intro", "intro", 48, 0, 0, 64, 0, true, e -> true, (tg, t) -> {
            if (t == 12) fx("chill", position(), null, 0.8);
        });
        cool("wall_walk", 100);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 200).add(Attributes.ARMOR, 6).add(Attributes.ATTACK_DAMAGE, 9)
                .add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.KNOCKBACK_RESISTANCE, 0.6);
    }

    /** An air space against a wall behind the target (or to its side), with floor under it: where it will step out. */
    private boolean findExit(LivingEntity tg) {
        Vec3 look = Vec3.directionFromRotation(0, tg.getYRot());
        Vec3[] dirs = {look.scale(-1), new Vec3(-look.z, 0, look.x), new Vec3(look.z, 0, -look.x)};
        for (Vec3 d : dirs) {
            for (int k = 2; k <= 5; k++) {
                BlockPos p = BlockPos.containing(tg.position().add(d.scale(k)));
                if (!open(p) || level().getBlockState(p.below()).isAir()) continue;
                for (Direction face : Direction.Plane.HORIZONTAL) {
                    if (level().getBlockState(p.relative(face)).isSolidRender(level(), p.relative(face))
                            && level().getBlockState(p.relative(face).above()).isSolidRender(level(), p.relative(face).above())) {
                        exit = Vec3.atBottomCenterOf(p);
                        wallFace = new Vec3(-face.getStepX(), 0, -face.getStepZ());      // out of the wall, into the room
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean open(BlockPos p) {
        return level().getBlockState(p).getCollisionShape(level(), p).isEmpty() && level().getBlockState(p.above()).getCollisionShape(level(), p.above()).isEmpty();
    }

    /** Floats about half a block over the floor (sinking only when it walks into a wall). */
    @Override
    public void aiStep() {
        super.aiStep();
        if (noPhysics || level().isClientSide) return;
        double floor = getY();
        BlockPos p = blockPosition();
        for (int i = 0; i < 4 && level().getBlockState(p.below()).getCollisionShape(level(), p.below()).isEmpty(); i++) p = p.below();
        floor = p.getY();
        double want = floor + 0.5 + Math.sin(tickCount * 0.08) * 0.15;
        Vec3 v = getDeltaMovement();
        setDeltaMovement(v.x, (want - getY()) * 0.2, v.z);
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (noPhysics) return false;                                           // inside the stone
        if ("wall_emerge".equals(doing()) && moveTick() < 8 && src.getEntity() instanceof LivingEntity && amount >= 3) {
            boolean hit = super.hurt(src, amount);
            if (hit && isAlive()) stagger(getTarget());                        // caught stepping out
            return hit;
        }
        return super.hurt(src, amount);
    }

    /** Ground paths, followed while it hovers: vanilla's ground navigation only advances a path on the ground, so it never came for you. */
    @Override
    protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(Level level) {
        return new net.minecraft.world.entity.ai.navigation.GroundPathNavigation(this, level) {
            @Override
            protected boolean canUpdatePath() {
                return !noPhysics;
            }
        };
    }

    @Override
    public boolean causeFallDamage(float d, float m, DamageSource s) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.SKELETON_WARRIOR_AMBIENT_2;
    }

    @Override
    protected double preferredRange() {
        return 2.8;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return gait(moving, "idle_beckon");
    }
}
