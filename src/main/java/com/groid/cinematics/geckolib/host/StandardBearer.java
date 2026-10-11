package com.groid.cinematics.geckolib.host;

import com.groid.cinematics.lore.helvar.army.Camps;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.EnumSet;

/**
 * The Standard-Bearer of Helvar: a crowned knight of his castle with the great standard. The host is his: while he stands, every one of
 * the kept within {@link #AURA} blocks is steeled (Resistance), and every so often he <b>rallies</b> them (the standard raised high: they
 * are healed, shaken free of what ails them, and you are thrown back from him). He fights with the pole like a mace.
 * <p>
 * Killing him on the march breaks the host (army/HostDirector). Leave him be, or run, and he <b>plants the standard</b>
 * ({@link #plant}): the camp is raised round him (army/Camps) and he kneels to it, warded while its soul-braziers burn.
 */
public class StandardBearer extends KeptMob implements com.groid.cinematics.lore.helvar.army.HostEntities.Planter {
    public static final int POLE_AT = 11, RALLY_AT = 12, PLANT_AT = 50, HORN_AT = 14, AURA = 14;
    private static final EntityDataAccessor<Boolean> PLANTED = SynchedEntityData.defineId(StandardBearer.class, EntityDataSerializers.BOOLEAN);
    private static final RawAnimation PLANTED_LOOP = loop("standard_bearer", "planted");
    private int strikeAt = -1, rallyAt = -1, plantAt = -1, hornAt = -1, nextRally = 160, nextStrike;

    public StandardBearer(EntityType<? extends Monster> type, Level level) {
        super(type, level, "standard_bearer");
        xpReward = 80;
    }

    public static AttributeSupplier.Builder attributes() {
        return kept(240, 16, 14, 0.24).add(Attributes.KNOCKBACK_RESISTANCE, 0.9);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(PLANTED, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new Fight());
    }

    @Override
    protected String[] moves() {
        return new String[]{"attack", "horn", "rally", "plant"};
    }

    @Nullable
    @Override
    protected RawAnimation holdLoop() {
        return planted() ? PLANTED_LOOP : null;
    }

    public boolean planted() {
        return entityData.get(PLANTED);
    }

    /** Sounds the war-horn (the host is sighted, or a camp sends out a patrol). */
    public void horn() {
        if (busy() || planted()) return;
        hornAt = tickCount + HORN_AT;
        play("horn", 58);
    }

    /** Drives the standard into the ground here: the camp is raised when it strikes ({@link #PLANT_AT}). */
    @Override
    public void plantStandard() {
        if (planted() || plantAt >= 0) return;
        plantAt = tickCount + PLANT_AT;
        play("plant", PLANT_AT + 20);
    }

    /** Planted on load or by the camp (no animation). */
    @Override
    public void setPlanted(boolean on) {
        entityData.set(PLANTED, on);
        if (on) getNavigation().stop();
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (!level().isClientSide() && !getPersistentData().getBoolean("GroidStandard") && !getPersistentData().getString("GroidHost").isEmpty()
                && com.groid.cinematics.lore.helvar.army.HostDirector.shielded(server().getServer(), getPersistentData().getString("GroidHost"))) {
            server().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1.5, getZ(), 8, 0.5, 0.8, 0.5, 0.02);      // his army holds him until a quarter of it has fallen
            sound(SoundEvents.SHIELD_BLOCK, 1F, 0.6F);
            return false;
        }
        if (!level().isClientSide() && planted() && Camps.warded(this)) {      // his banners hold him
            server().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1.5, getZ(), 8, 0.5, 0.8, 0.5, 0.02);
            sound(SoundEvents.SHIELD_BLOCK, 1F, 0.4F);
            return false;
        }
        if (planted() && !level().isClientSide()) {                            // unwarded and struck: he stands to fight for it
            setPlanted(false);
            beginStand();
        }
        return super.hurt(src, amount);
    }

    private void beginStand() {
        play("rally", 50);
        rallyAt = tickCount + RALLY_AT;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            if (random.nextInt(3) == 0) {         // the standard's skull burns
                double a = Math.toRadians(yBodyRot);
                level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getX() + Math.cos(a) * 0.6, getY() + 5.3, getZ() + Math.sin(a) * 0.6, 0, 0.03, 0);
            }
            return;
        }
        if (planted()) getNavigation().stop();
        if (tickCount % 40 == 0 && isAlive() && !isRising()) aura();
        if (strikeAt >= 0 && tickCount >= strikeAt) {
            strikeAt = -1;
            for (LivingEntity v : inArc(3.4, 70, yBodyRot)) {
                doHurtTarget(v);
                Vec3 away = v.position().subtract(position()).multiply(1, 0, 1).normalize();
                v.push(away.x, 0.45, away.z);
                v.hurtMarked = true;
            }
            server().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.2, getZ(), 30, 2, 0.1, 2, 0.05);
            sound(SoundEvents.ANVIL_LAND, 0.7F, 0.5F);
        }
        if (rallyAt >= 0 && tickCount >= rallyAt) {
            rallyAt = -1;
            rally();
        }
        if (hornAt >= 0 && tickCount >= hornAt) {
            hornAt = -1;
            server().playSound(null, blockPosition(), SoundEvents.RAID_HORN.get(), net.minecraft.sounds.SoundSource.HOSTILE, 12F, 0.6F);
        }
        if (plantAt >= 0 && tickCount >= plantAt) {
            plantAt = -1;
            setPlanted(true);
            Camps.plant(server(), this);
        }
    }

    private java.util.List<Mob> kept(double r) {
        return level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(r, 4, r), m -> m != this && m.isAlive() && isAlliedTo(m));
    }

    private void aura() {
        for (Mob m : kept(AURA)) m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, true, false));
        server().sendParticles(ParticleTypes.SOUL, getX(), getY() + 4.8, getZ(), 2, 0.4, 0.3, 0.4, 0.01);
    }

    private void rally() {
        for (Mob m : kept(AURA)) {
            m.heal(m.getMaxHealth() * 0.25F);
            m.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            m.removeEffect(MobEffects.WEAKNESS);
            m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0, true, false));
            server().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, m.getX(), m.getY() + 1, m.getZ(), 8, 0.3, 0.5, 0.3, 0.04);
        }
        for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(5, 2, 5), v -> !isAlliedTo(v) && v != this)) {
            Vec3 away = v.position().subtract(position()).multiply(1, 0, 1).normalize();
            v.push(away.x * 1.3, 0.4, away.z * 1.3);
            v.hurtMarked = true;
        }
        server().sendParticles(ParticleTypes.SONIC_BOOM, getX(), getY() + 1.5, getZ(), 1, 0, 0, 0, 0);
        sound(SoundEvents.WITHER_AMBIENT, 1.5F, 0.5F);
    }

    private final class Fight extends Goal {
        Fight() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = getTarget();
            return t != null && t.isAlive() && !planted();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = getTarget();
            if (t == null) return;
            getLookControl().setLookAt(t, 30F, 30F);
            if (busy()) {
                getNavigation().stop();
                return;
            }
            double d = distanceTo(t);
            if (tickCount >= nextRally && !kept(AURA).isEmpty()) {
                nextRally = tickCount + 500 + random.nextInt(140);
                rallyAt = tickCount + RALLY_AT;
                play("rally", 50);
                return;
            }
            if (d < 3.6 && tickCount >= nextStrike) {
                strikeAt = tickCount + POLE_AT;
                nextStrike = tickCount + 34;
                yBodyRot = yHeadRot;
                play("attack", 24);
                return;
            }
            if (tickCount % 10 == 0) getNavigation().moveTo(t, 0.95);
        }
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Planted", planted());
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setPlanted(tag.getBoolean("Planted"));
    }
}
