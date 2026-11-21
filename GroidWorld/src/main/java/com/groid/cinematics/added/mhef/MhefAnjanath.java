package com.groid.cinematics.added.mhef;

import com.groid.cinematics.added.beast.BeastParts;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

/**
 * GROID: Anjanath, MHEF's model and its 25 hand-made clips (CC0), with our beast engine's fight (its kit: {@code BeastKits}, "MHEF Anjanath").
 * <p>
 * What it is: a brute that wins up close. Bites left and right, headbutts, a hip check, kicks and tail swipes for whoever stands behind it, a full tail
 * sweep, a leaping body slam. Its fire is the threat at range: the nose flares and it breathes a long cone, or sneezes embers in a line. Calm, its sails
 * lie folded ("sails_hidden"); enraged (a part broken, or under 40%), it roars, the sails stand and its nose smokes, and it comes on faster.
 * Its parts: the head and nose (weak, breakable), the body, the legs, the tail (its tip breakable).
 */
public class MhefAnjanath extends MhBeast {
    private static final EntityDataAccessor<Boolean> RAGE = SynchedEntityData.defineId(MhefAnjanath.class, EntityDataSerializers.BOOLEAN);
    private static final RawAnimation SAILS_DOWN = RawAnimation.begin().thenLoop("sails_hidden");
    private boolean wasEnraged;

    public MhefAnjanath(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 60;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1000.0D).add(Attributes.ARMOR, 20.0D).add(Attributes.ATTACK_DAMAGE, 34.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.FOLLOW_RANGE, 48.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.9D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(RAGE, false);
    }

    public boolean raging() {
        return this.entityData.get(RAGE);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel sl) {
            boolean rage = BeastParts.enraged(this) && this.isAlive();
            if (rage != this.raging()) this.entityData.set(RAGE, rage);
            if (rage && !this.wasEnraged) this.voice(sound("roar"), 0.85F);   // the sails come up with a roar
            this.wasEnraged = rage;
            if (rage && this.tickCount % 4 == 0) {   // its nose smoulders while it is enraged
                Vec3 nose = this.position().add(Vec3.directionFromRotation(0, this.yBodyRot).scale(6.0 * 1.75)).add(0, 5.0, 0);
                sl.sendParticles(ParticleTypes.SMOKE, nose.x, nose.y, nose.z, 2, 0.3, 0.2, 0.3, 0.01);
                sl.sendParticles(ParticleTypes.FLAME, nose.x, nose.y, nose.z, 1, 0.2, 0.1, 0.2, 0.005);
            }
        }
    }

    @Override
    protected void extraControllers(AnimatableManager.ControllerRegistrar data) {
        // the sails: folded while calm (a looping pose over whatever else it plays), up when enraged
        data.add(new AnimationController<>(this, "sails", 20, e -> this.raging() || this.isDeadOrDying() ? PlayState.STOP : e.setAndContinue(SAILS_DOWN)));
    }

    @Override
    protected void onClip(String clip) {
        switch (clip) {
            case "roar", "enraged_roar" -> this.voice(sound("roar"), clip.equals("roar") ? 1.0F : 0.85F);
            case "fire" -> this.voice(sound("fire"), 1.0F);
            case "sneeze" -> this.voice(sound("miniroar"), 1.2F);
            case "slime_sneeze" -> {   // the nose flares before it blasts: the tell
                this.voice(sound("miniroar"), 0.9F);
                flare(this);
            }
            case "right_bite", "left_bite", "headbutt_left", "headbutt_right" -> this.voice(sound("bite"), 1.0F);
            case "jump_attack", "tail_sweep" -> this.voice(sound("charge"), 1.0F);
            default -> {}
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return !source.is(DamageTypes.IN_FIRE) && !source.is(DamageTypes.ON_FIRE) && super.hurt(source, amount);
    }

    static SoundEvent sound(String n) {
        return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics", "um_entity.anjanath." + n));
    }

    @Override
    protected String deathClip() {
        return "g_death";   // GROID 0.254: its own death (tools/anjanath_anims.py): a choked roar, the legs fold, it crashes onto its side
    }

    @Override
    protected int corpseTicks() {
        return 100;          // the 3.4 s fall, then it lies still a moment
    }

    @Override
    public String texture(int variant) {
        return "mhef/entities/anjanath";
    }

    @Override
    protected SoundEvent idleSound() {
        return sound("living");
    }

    @Override
    protected SoundEvent painSound() {
        return sound("hurt");
    }

    @Override
    protected SoundEvent dieSound() {
        return sound("die");
    }

    /** The nose flaring before its nose blast (the kit's SHOCK from the mouth follows). */
    static void flare(Mob m) {
        if (m.level() instanceof ServerLevel sl) {
            Vec3 f = Vec3.directionFromRotation(0, m.yBodyRot);
            Vec3 n = m.position().add(f.scale(6.0 * 1.75)).add(0, 4.5, 0);
            sl.sendParticles(ParticleTypes.FLAME, n.x, n.y, n.z, 30, 0.6, 0.4, 0.6, 0.08);
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, n.x, n.y, n.z, 10, 0.5, 0.3, 0.5, 0.03);
        }
    }
}
