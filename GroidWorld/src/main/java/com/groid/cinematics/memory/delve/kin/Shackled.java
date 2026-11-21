package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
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
import org.joml.Vector3f;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Shackled (Frozen Prison; Fights &amp; Frights' Shackled, ported whole): the ghost of a prisoner still chained where it died. It cannot go more
 * than seven blocks from its anchor (an iron chain of frost shows from the anchor to it as it strains). Inside its reach it claws. When you
 * stand at the edge of its chain it hurls the free end at you: a line of frost runs out first; caught on it, you are hauled to it.
 * Answer: fight it from beyond its chain, or step off the line.
 */
public class Shackled extends Kin {
    private static final double LEASH = 7;
    private static final DustParticleOptions CHAIN = new DustParticleOptions(new Vector3f(0.62f, 0.7f, 0.78f), 0.9f);
    private BlockPos anchor;
    private Vec3 lineEnd;

    public Shackled(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("claw", "Attack", 10, 12, 0, 2.4, 8, true, e -> true, (tg, t) -> {
            if (t < 3) track(tg);
            if (t == 5) hitArc(2.4, 60, dmg(), 0.3);
        });
        move("yank", "yank", 20, 80, 3, 9, 6, true, e -> hasLineOfSight(e), (tg, t) -> {
            if (t < 9 && tg != null) {
                track(tg);
                lineEnd = position().add(tg.position().subtract(position()).multiply(1, 0, 1).normalize().scale(9));
            }
            if (lineEnd != null && t < 12) line(dust(1.0f), position().add(0, 0.9, 0), lineEnd.add(0, 0.9, 0), 0.5);
            if (t == 12 && lineEnd != null) {
                sound(SoundEvents.CHAIN_PLACE, 1.4f, 0.6f);
                line(CHAIN, position().add(0, 0.9, 0), lineEnd.add(0, 0.9, 0), 0.3);
                for (LivingEntity e : foes(position(), 10))
                    if (onLine(e)) {
                        e.hurt(damageSources().mobAttack(this), dmg() * 0.5f);
                        Vec3 pull = position().subtract(e.position()).multiply(1, 0, 1).normalize().scale(1.1);
                        e.setDeltaMovement(pull.x, 0.35, pull.z);
                        e.hurtMarked = true;
                    }
                lineEnd = null;
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 28).add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.FOLLOW_RANGE, 20);
    }

    private boolean onLine(LivingEntity e) {
        Vec3 d = lineEnd.subtract(position()).multiply(1, 0, 1);
        Vec3 dir = d.normalize();
        Vec3 to = e.position().subtract(position()).multiply(1, 0, 1);
        double along = to.dot(dir);
        return along > 0 && along < d.length() + 0.5 && to.subtract(dir.scale(along)).length() < 0.8 + e.getBbWidth() / 2;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (anchor == null) anchor = blockPosition();
        Vec3 a = Vec3.atBottomCenterOf(anchor);
        double d = position().distanceTo(a);
        if (d > LEASH) {                                                             // the chain holds it
            Vec3 back = a.subtract(position()).normalize().scale(0.15);
            setDeltaMovement(getDeltaMovement().add(back.x, 0, back.z));
        }
        if (d > 3 && tickCount % 6 == 0) line(CHAIN, a.add(0, 0.2, 0), position().add(0, 0.9, 0), 0.6);
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        Vec3 a = anchor == null ? position() : Vec3.atBottomCenterOf(anchor);
        Vec3 to = target.position();
        Vec3 off = to.subtract(a);
        if (off.horizontalDistance() > LEASH - 0.5) to = a.add(off.multiply(1, 0, 1).normalize().scale(LEASH - 0.5));
        if (position().distanceTo(to) > 1.2 && dist > preferredRange()) getNavigation().moveTo(to.x, to.y, to.z, dist > 4 ? 1.3 : 1.0);
        else getNavigation().stop();
    }

    @Override
    protected double preferredRange() {
        return 1.8;
    }

    @Override
    protected int tint() {
        return 0x9FD8F0;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? (getDeltaMovement().horizontalDistanceSqr() > 0.01 ? "Run" : "Walk") : "Idle");
    }

    @Override
    protected int deathTicks() {
        return 32;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.CHAIN_STEP;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.VEX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VEX_DEATH;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (anchor != null) tag.put("Anchor", NbtUtils.writeBlockPos(anchor));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Anchor")) anchor = NbtUtils.readBlockPos(tag.getCompound("Anchor"));
    }
}
