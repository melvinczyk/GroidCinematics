package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Coffer Mimic (Dwemer Ruin ambusher): a Dwemer coffer on folded spider legs. It sits still and silent until you come within reach (or its
 * squad is gone), then unfolds, flips its hatch open on a lit gut and bites. A bite leaves it gaping for a moment: its gut takes double.
 * Shut, its plate turns a share of every blow. Answer: strike a suspicious coffer first (woken by a blow, it reels), and punish the gape.
 * The hatch's rim of teeth shows on a careful look. It drops a little of what it swallowed.
 */
public class CofferMimic extends Kin {
    private static final EntityDataAccessor<Boolean> DORMANT = SynchedEntityData.defineId(CofferMimic.class, EntityDataSerializers.BOOLEAN);
    private float restYaw = Float.NaN;

    public CofferMimic(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("wake", "wake", 20, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t == 1) sound(SoundEvents.CHEST_OPEN, 1.0f, 0.6f);
            if (t == 12) {
                sound(SoundEvents.IRON_DOOR_OPEN, 1.0f, 0.7f);
                particles(ParticleTypes.SMOKE, position().add(0, 1.4, 0), 8, 0.2, 0.02);
            }
        });
        move("bite", "bite", 14, 24, 0, 4.5, 8, true, e -> true, (tg, t) -> {
            if (t < 4) track(tg);
            if (t == 4) dashTowards(facing(), 0.75);
            if (t == 7) {
                sound(SoundEvents.CHEST_CLOSE, 1.3f, 0.5f);
                hitArc(2.4, 50, dmg(), 0.5);
            }
        }, "gape");
        move("gape", "gape", 30, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t % 6 == 0) particles(ParticleTypes.FLAME, position().add(0, 1.35, 0), 1, 0.15, 0.01);
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.ARMOR, 6).add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.MOVEMENT_SPEED, 0.32).add(Attributes.KNOCKBACK_RESISTANCE, 0.5).add(Attributes.FOLLOW_RANGE, 20);
    }

    public boolean dormant() {
        return entityData.get(DORMANT);
    }

    private void wake(boolean struck) {
        entityData.set(DORMANT, false);
        if (struck) {
            sound(SoundEvents.CHEST_LOCKED, 1.2f, 0.6f);
            stagger(30);
            if (getTarget() != null) start("wake", getTarget());
        } else if (getTarget() != null) start("wake", getTarget());
    }

    @Override
    public void tick() {
        if (!level().isClientSide && dormant()) {
            if (Float.isNaN(restYaw)) restYaw = getYRot();
            setYRot(restYaw);
            yBodyRot = restYaw;
            yHeadRot = restYaw;
            getNavigation().stop();
            setDeltaMovement(0, getDeltaMovement().y, 0);
            LivingEntity tg = getTarget();
            if (tg != null && (distanceTo(tg) < 3.5 || tickCount % 20 == 0 && alone(tg))) wake(false);
        }
        super.tick();
    }

    /** Its squad is gone and someone is in the room: it gives itself up rather than hold a room shut. */
    private boolean alone(LivingEntity tg) {
        return distanceTo(tg) < 14 && level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(16),
                m -> m != this && m.isAlive() && friend(m) && !(m instanceof CofferMimic c && c.dormant())).isEmpty();
    }

    @Override
    protected boolean react(LivingEntity target, double dist) {
        return dormant();
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        if (!dormant()) super.approach(target, dist);
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (level().isClientSide) return super.hurt(src, amount);
        if (dormant() && src.getEntity() instanceof LivingEntity) {
            if (getTarget() == null && !(src.getEntity() instanceof Player p && p.isCreative())) setTarget((LivingEntity) src.getEntity());
            wake(true);
            return super.hurt(src, amount);
        }
        if ("gape".equals(doing())) {
            particles(ParticleTypes.LAVA, position().add(0, 1.3, 0), 3, 0.2, 0);
            return super.hurt(src, amount * 2f);
        }
        if (!staggered()) sound(SoundEvents.ANVIL_LAND, 0.4f, 1.6f);
        return super.hurt(src, staggered() ? amount : amount * 0.6f);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource src, int looting, boolean hit) {
        super.dropCustomDeathLoot(src, looting, hit);
        if (!(src.getEntity() instanceof Player)) return;
        spawnAtLocation(new ItemStack(Items.GOLD_NUGGET, 3 + random.nextInt(4 + looting)));
        if (random.nextFloat() < 0.35f + 0.1f * looting) spawnAtLocation(new ItemStack(Items.EMERALD));
    }

    @Override
    protected int tint() {
        return 0xE8A33A;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        if (dormant()) return raw("dormant");
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 28;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return dormant() ? null : SoundEvents.SPIDER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.COPPER_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.CHEST_CLOSE;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DORMANT, true);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Dormant", dormant());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Dormant")) entityData.set(DORMANT, tag.getBoolean("Dormant"));
    }
}
