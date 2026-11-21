package com.groid.cinematics.memory.delve.dwemer;

import com.groid.cinematics.added.mebahel.dwarven.sound.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Brass Roller (Dwemer Ruin enemy, a slime of brass): a ball between two wheels, in three sizes. It rolls at you and rams, hops onto you, and
 * when a shooter of its own kind is about it rolls between you and the shooter, plants four feet, swings its wheels forward as shields and
 * raises its crest: a wall that stops arrows and shoves. A big one breaks into two smaller ones.
 */
public class BrassRoller extends Construct {
    private static final EntityDataAccessor<Integer> SIZE = SynchedEntityData.defineId(BrassRoller.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> WALL = SynchedEntityData.defineId(BrassRoller.class, EntityDataSerializers.BOOLEAN);
    private Vec3 post;
    /** Client: how far the ball has turned (radians), from the ground it covers; the renderer turns the body by it, so it never rolls back. */
    public float roll, rollO;

    public BrassRoller(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("ram", "ram", 16, 35, 2, 9, 6, false, e -> !wall(), (tg, t) -> {
            if (tg == null) return;
            if (t < 3) {
                track(tg);
                return;
            }
            dashTowards(lead(tg, 4).subtract(position()), 0.55 + 0.1 * size());
            if (hitArc(0.9 + 0.3 * size(), 90, 3f * size() + 2, 0.8 + 0.3 * size()) > 0) {
                sound(SoundEvents.ANVIL_LAND, 0.5f, 1.6f - 0.2f * size());
                stopMove();
            }
        });
        move("bounce", "bounce", 16, 30, 0, 6, 5, false, e -> !wall() && onGround(), (tg, t) -> {
            if (tg == null) return;
            if (t == 2) {
                Vec3 to = lead(tg, 8).subtract(position());
                double h = Math.max(0.5, to.horizontalDistance());
                setDeltaMovement(to.x / h * Math.min(0.7, h / 8), 0.55, to.z / h * Math.min(0.7, h / 8));
                hasImpulse = true;
            }
            if (t > 6 && onGround()) {
                hitAround(position(), 0.8 + 0.4 * size(), 2.5f * size() + 1, 0.5);
                particles(ParticleTypes.POOF, position(), 6, 0.4, 0.02);
                sound(ModSounds.DWARVEN_SPHERE_CLOSE, 0.6f, 1.3f);
                stopMove();
            }
        });
        move("post", "roll", 40, 60, 3, 18, 7, false, e -> !wall() && shooterNear() != null, (tg, t) -> {
            LivingEntity s = shooterNear();
            if (tg == null || s == null) {
                stopMove();
                return;
            }
            if (t == 0) {                                                    // a spot between the shooter and you, two blocks off the shooter
                Vec3 d = tg.position().subtract(s.position()).multiply(1, 0, 1);
                post = s.position().add(d.normalize().scale(Math.min(2.5, d.length() / 2)));
            }
            getNavigation().moveTo(post.x, post.y, post.z, 1.35);
            if (position().distanceTo(post) < 1.2 || t == 39) {
                stopMove();
                start("wall_form", tg);
            }
        });
        move("wall_form", "wall_form", 20, 0, 0, 64, 0, true, e -> true, (tg, t) -> {
            if (tg != null) track(tg);
            if (t == 10) setWall(true);
        });
        move("wall_hold", "wall_hold", 80, 10, 0, 64, 8, true, e -> wall(), (tg, t) -> {
            if (tg != null) turnTowards(tg.position(), 6);
            if (t == 79 && (shooterNear() == null || random.nextFloat() < 0.35f)) {
                stopMove();
                start("wall_break", tg);
            }
        });
        move("wall_shove", "wall_shove", 16, 40, 0, 3.2, 9, true, e -> wall(), (tg, t) -> {
            if (t < 6) track(tg);
            if (t == 9) {
                sound(SoundEvents.SHIELD_BLOCK, 1, 0.7f);
                hitArc(2.8 + 0.4 * size(), 70, 2f * size() + 2, 1.6);
            }
        });
        move("wall_break", "wall_break", 16, 0, 0, 64, 0, true, e -> true, (tg, t) -> {
            if (t == 8) setWall(false);
        });
        move("spin", "spin", 24, 110, 0, 2.6, 3, true, e -> !wall() && size() >= 2, (tg, t) -> {
            if (t >= 5 && t <= 20 && t % 4 == 1) {
                sound(ModSounds.SWING, 0.8f, 1.3f);
                hitAround(position(), 1.6 + 0.4 * size(), 2f * size(), 0.7);
            }
        });
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            rollO = roll;
            Vec3 d = new Vec3(getX() - xo, 0, getZ() - zo);
            if (!wall() && d.lengthSqr() > 1e-6) {
                float r = 0.5625f * (0.35f + 0.3f * size());        // the wheels' radius (9 px) at its render scale
                roll += (float) (Math.signum(d.dot(facing())) * d.length() / r);
            }
        }
    }

    /** Whether the renderer turns the ball by the ground covered (not while it is a wall, spins, or breaks apart). */
    public boolean rolling() {
        String a = action();
        return !wall() && !a.startsWith("wall") && !a.equals("spin") && !a.equals("split");
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 16).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.KNOCKBACK_RESISTANCE, 0.3);
    }

    public int size() {
        return entityData.get(SIZE);
    }

    public boolean wall() {
        return entityData.get(WALL);
    }

    public void setSize(int s) {
        entityData.set(SIZE, s);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(14 * s * s - 2 * s + 4);   // 16, 56, 124
        getAttribute(Attributes.ARMOR).setBaseValue(4 + 4 * s);
        setHealth(getMaxHealth());
        xpReward = 4 * s;
        refreshDimensions();
    }

    private void setWall(boolean w) {
        entityData.set(WALL, w);
        getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(w ? 1.0 : 0.3);
        refreshDimensions();
        sound(w ? SoundEvents.IRON_DOOR_CLOSE : SoundEvents.IRON_DOOR_OPEN, 1, 0.7f);
    }

    /** A shooter of its own kind within 12 blocks (a Ballista, or a Sphere Prime keeping its distance). */
    @Nullable
    private LivingEntity shooterNear() {
        List<Construct> c = level().getEntitiesOfClass(Construct.class, getBoundingBox().inflate(12),
                e -> e != this && e.isAlive() && (e instanceof SteamBallista || e instanceof SpherePrime));
        return c.isEmpty() ? null : c.get(0);
    }

    /** Rolls straight at you unless it is a wall. */
    @Override
    protected void approach(LivingEntity target, double dist) {
        if (!wall()) getNavigation().moveTo(target, 1.2);
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (wall() && src.getSourcePosition() != null) {
            Vec3 from = src.getSourcePosition().subtract(position()).multiply(1, 0, 1);
            if (from.lengthSqr() > 1e-4 && from.normalize().dot(facing()) > 0.3) {
                sound(SoundEvents.SHIELD_BLOCK, 1, 1.1f);
                amount *= src.getDirectEntity() instanceof Projectile ? 0.05f : 0.5f;
            }
        }
        return super.hurt(src, amount);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide && reason == RemovalReason.KILLED && size() > 1 && isDeadOrDying()) {
            for (int i = 0; i < 2; i++) {
                BrassRoller r = (BrassRoller) getType().create(level());
                if (r == null) continue;
                r.setSize(size() - 1);
                double a = (i == 0 ? -1 : 1) * 0.4;
                r.moveTo(getX() + a, getY() + 0.3, getZ() + a, random.nextFloat() * 360, 0);
                r.setDeltaMovement(a, 0.3, -a);
                if (getTarget() != null) r.setTarget(getTarget());
                level().addFreshEntity(r);
            }
        }
        super.remove(reason);
    }

    @Override
    protected String deathAnim() {
        return "split";
    }

    @Override
    protected int deathTicks() {
        return size() > 1 ? 16 : 24;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        float s = 0.45f + 0.3f * size();
        return wall() ? EntityDimensions.scalable(2.0f * s, 1.5f * s) : EntityDimensions.scalable(1.05f * s, 1.0f * s);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SIZE.equals(key) || WALL.equals(key)) refreshDimensions();
    }

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance diff, MobSpawnType type, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        SpawnGroupData out = super.finalizeSpawn(level, diff, type, data, tag);
        if (size() == 1 && type != MobSpawnType.MOB_SUMMONED) setSize(1 + random.nextInt(3));
        return out;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SIZE, 1);
        entityData.define(WALL, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Size", size());
        tag.putBoolean("Wall", wall());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Size")) entityData.set(SIZE, Math.max(1, Math.min(3, tag.getInt("Size"))));
        entityData.set(WALL, tag.getBoolean("Wall"));
        refreshDimensions();
    }

    @Override
    public boolean isPushable() {
        return !wall();
    }

    @Override
    protected void doPush(Entity e) {
        if (!wall()) super.doPush(e);
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        if (wall()) return raw("wall_hold");
        return raw(moving ? "roll" : "idle");
    }
}
