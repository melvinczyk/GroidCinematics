package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.UUID;

/**
 * Patina Warden (Copper Works miniboss): a golem cast in copper that weathers as it fights, as copper blocks do. It starts bright: fast and
 * soft. Every twelve seconds its plates turn a stage (exposed, weathered, oxidized: four textures): more armour, slower, and its slams leave
 * patina on you (slowness that stacks with the stage). An axe blow scrapes it back a stage (the wax-off sparks), exactly as on a copper
 * block. Fully oxidized, it raises the lightning rod on its back: two seconds of gathering storm, then the strike lands on it and round it
 * (stand clear) and resets it to bright copper. Answer: keep it bright with an axe (dangerous, but soft), or let it weather and fight it slow.
 */
public class PatinaWarden extends Kin {
    private static final EntityDataAccessor<Integer> STAGE = SynchedEntityData.defineId(PatinaWarden.class, EntityDataSerializers.INT);
    private static final UUID PLATES = UUID.fromString("5d6c1b6e-2f6b-4a3e-9c0b-7b8e2f1c9a41");
    private int weatherAt = 240, scrapedAt = -100, oxidizedAt = -1;

    public PatinaWarden(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("slam", "slam", 22, 36, 0, 3.6, 8, true, e -> true, (tg, t) -> {
            if (t < 8) track(tg);
            if (t == 12) {
                sound(SoundEvents.COPPER_BREAK, 1.4f, 0.6f);
                sound(SoundEvents.IRON_GOLEM_ATTACK, 1.2f, 0.8f);
                particles(ParticleTypes.CRIT, position().add(facing().scale(2.2)), 14, 0.6, 0.1);
                for (LivingEntity e : foes(position().add(facing().scale(2.0)), 2.4))
                    if (strike(e, dmg(), 1.0) && stage() > 0) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, stage() - 1));
            }
        });
        move("swing", "swing", 16, 20, 0, 3.4, 8, true, e -> true, (tg, t) -> {
            if (t < 5) track(tg);
            if (t == 8) hitArc(3.4, 80, dmg() * 0.8f, 1.4);
        });
        move("weather", "weather", 20, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t == 4) {
                sound(SoundEvents.COPPER_PLACE, 1.4f, 0.5f);
                particles(ParticleTypes.WAX_ON, position().add(0, 1.6, 0), 20, 0.8, 0.05);
            }
        });
        move("raise", "raise", 50, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t < 40) {
                ring(position(), 4.5, t / 40.0);
                if (t % 4 == 0) particles(ParticleTypes.ELECTRIC_SPARK, position().add(0, 3.4, 0.4), 6, 0.3, 0.1);
                if (t % 10 == 0) sound(SoundEvents.BEACON_AMBIENT, 1.2f, 1.6f);
            }
            if (t == 40) {
                sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 2.0f, 1.0f);
                sound(SoundEvents.LIGHTNING_BOLT_IMPACT, 2.0f, 0.9f);
                line(ParticleTypes.ELECTRIC_SPARK, position().add(0, 12, 0), position().add(0, 3.4, 0), 0.3);
                particles(ParticleTypes.ELECTRIC_SPARK, position().add(0, 1, 0), 60, 2.0, 0.3);
                for (LivingEntity e : foes(position(), 4.5))
                    if (e.hurt(damageSources().lightningBolt(), 10)) e.setSecondsOnFire(3);
                setStage(0);
                particles(ParticleTypes.WAX_OFF, position().add(0, 1.6, 0), 30, 0.8, 0.1);
            }
        });
        move("stagger", "stagger", 30, 0, 0, 99, 0, true, e -> false, (tg, t) -> {});
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 300).add(Attributes.ARMOR, 4).add(Attributes.ATTACK_DAMAGE, 12)
                .add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 32);
    }

    /** Waxed by a Coppersmith: its plates hold their stage a while (the wax-on shimmer). */
    public void wax(int ticks) {
        weatherAt = Math.max(weatherAt, tickCount + ticks);
        if (oxidizedAt >= 0) oxidizedAt += ticks;
        particles(ParticleTypes.WAX_ON, position().add(0, 1.6, 0), 16, 0.8, 0.05);
    }

    /** 0 copper, 1 exposed, 2 weathered, 3 oxidized. */
    public int stage() {
        return entityData.get(STAGE);
    }

    private void setStage(int s) {
        entityData.set(STAGE, s);
        var armor = getAttribute(Attributes.ARMOR);
        var speed = getAttribute(Attributes.MOVEMENT_SPEED);
        armor.removeModifier(PLATES);
        speed.removeModifier(PLATES);
        if (s > 0) {
            armor.addTransientModifier(new AttributeModifier(PLATES, "patina", 5.0 * s, AttributeModifier.Operation.ADDITION));
            speed.addTransientModifier(new AttributeModifier(PLATES, "patina", -0.035 * s, AttributeModifier.Operation.ADDITION));
        }
        weatherAt = tickCount + 240;
        oxidizedAt = s == 3 ? tickCount : -1;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || getTarget() == null || isDeadOrDying()) return;
        if (!busy() && stage() < 3 && tickCount >= weatherAt) {
            setStage(stage() + 1);
            start("weather", getTarget());
        }
        if (!busy() && oxidizedAt >= 0 && tickCount - oxidizedAt > 120) {
            oxidizedAt = -1;
            sound(SoundEvents.TRIDENT_THUNDER, 1.6f, 1.2f);
            start("raise", getTarget());
        }
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (!level().isClientSide && src.getEntity() instanceof LivingEntity a && a.getMainHandItem().getItem() instanceof AxeItem
                && src.getDirectEntity() == a && stage() > 0 && tickCount - scrapedAt > 40 && !"raise".equals(doing())) {
            scrapedAt = tickCount;
            setStage(stage() - 1);
            sound(SoundEvents.AXE_SCRAPE, 1.4f, 1.0f);
            particles(ParticleTypes.SCRAPE, position().add(0, 1.6, 0), 24, 0.8, 0.1);
            stagger(30);
        }
        return super.hurt(src, amount);
    }

    @Override
    protected boolean hasClip(String move) {
        return "stagger".equals(move);
    }

    @Override
    protected String intro() {
        return "weather";
    }

    @Override
    protected int tint() {
        return 0xD0703A;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 36;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.IRON_GOLEM_STEP;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.COPPER_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(STAGE, 0);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Patina", stage());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setStage(tag.getInt("Patina"));
    }
}
