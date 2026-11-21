package com.groid.cinematics.memory;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * <b>The Shy Guy</b>, the Labyrinth's hunter. Its body is the Shy Guy mod's (model, animations, screams: docs/notices/SHY_GUY_NOTICE.txt); everything it does is ours and none of it is the
 * mod's. It has no AI of its own and no gravity: {@link Labyrinth} tells it where to go and how fast, in blocks a second, and it walks there in a straight line (the maze's
 * corridors are). It cannot be hurt, pushed or made to stop. {@link #mode}: 0 still, 1 stalking (head bagged), 2 chasing (the bag off).
 */
public final class ShyGuy extends Mob implements GeoEntity {
    private static final EntityDataAccessor<Integer> MODE = SynchedEntityData.defineId(ShyGuy.class, EntityDataSerializers.INT);
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.SCP-096.idle"), WALK = RawAnimation.begin().thenLoop("animation.SCP-096.walk"),
            RUN = RawAnimation.begin().thenLoop("animation.SCP-096.aggressiv");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private Vec3 goal;
    private double speed;

    public ShyGuy(EntityType<? extends ShyGuy> type, Level level) {
        super(type, level);
        setNoGravity(true);
        setPersistenceRequired();
        xpReward = 0;
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 100).add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.FOLLOW_RANGE, 128).add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(MODE, 0);
    }

    public int mode() {
        return entityData.get(MODE);
    }

    public void mode(int m) {
        entityData.set(MODE, m);
    }

    /** Walk toward {@code to} at {@code blocksPerSecond}; null to stand. */
    public void go(Vec3 to, double blocksPerSecond) {
        goal = to;
        speed = blocksPerSecond;
    }

    public Vec3 goal() {
        return goal;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || goal == null) return;
        Vec3 d = new Vec3(goal.x - getX(), 0, goal.z - getZ());
        double len = d.length();
        if (len < 0.02) return;
        double step = Math.min(len, speed / 20.0);
        Vec3 dir = d.scale(1.0 / len);
        move(MoverType.SELF, dir.scale(step));
        setDeltaMovement(Vec3.ZERO);
        float yaw = (float) (Mth.atan2(dir.z, dir.x) * (180.0 / Math.PI)) - 90.0F;
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("mode", mode());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        mode(tag.getInt("mode"));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "body", 4, state -> state.setAndContinue(mode() == 2 ? RUN : mode() == 1 ? WALK : IDLE)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
