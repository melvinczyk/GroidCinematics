package com.groid.cinematics.added.mhef;

import com.groid.cinematics.added.beast.BeastBody;
import com.groid.cinematics.added.beast.BeastKit;
import com.groid.cinematics.added.beast.BeastParts;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * GROID: Torvosaurus, Dinosauria's model, 17 hides and 20 clips (used with the owner's permission, private mod: docs/THIRD_PARTY.md), with our beast
 * engine's fight. A gem-fed beast: a hunter that seizes.
 * <p>
 * Its kit ({@code BeastKits} "Dino Torvosaurus"): a lunging bite, a clutch with its fore claws, a tail swing for whoever stands behind, a stomp, the
 * charge, a roar. Its own two:
 * <ul>
 * <li><b>Jaw grab</b> ("misc.grab_mouth", then "misc.grabbing_mouth_shake_around"): a target in front of its jaws is caught and held there 2 s while
 * it shakes its head (a hit each shake), then flung. Strike its head hard enough (a tenth of its health) and it lets go.</li>
 * <li><b>Smoke spit</b> ("attack.spit_smoke"): its throat pouch swells and it spits a cloud: in the cone, darkness and slowness; where it lands a cloud
 * hangs 8 s that blinds whoever walks in. The cue: the pouch's angry face, and the head drawn back.</li>
 * </ul>
 */
public class DinoTorvosaurus extends MhBeast implements BeastKit.Phased {
    public static final List<String> HIDES = List.of("brown", "olive", "green", "orange", "red", "yellow", "blue", "darkblue", "cyan", "purple", "pink",
            "golden", "goldenblack", "albino", "leucistic", "melanistic", "erythrism");

    private LivingEntity held;
    private int holdTicks, smokeAt = -1;
    private float healthAtGrab;

    public DinoTorvosaurus(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 800.0D).add(Attributes.ARMOR, 14.0D).add(Attributes.ATTACK_DAMAGE, 22.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D).add(Attributes.FOLLOW_RANGE, 48.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.8D);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance diff, MobSpawnType reason, SpawnGroupData data, CompoundTag tag) {
        // most are the common hides; the rare ones (golden, albino, leucistic, melanistic, erythrism) one in twenty
        int v = this.random.nextInt(20) == 0 ? 11 + this.random.nextInt(HIDES.size() - 11) : this.random.nextInt(11);
        this.setVariant(v);
        return super.finalizeSpawn(level, diff, reason, data, tag);
    }

    @Override
    public String texture(int variant) {
        return "dino/entities/torvosaurus_" + HIDES.get(Math.floorMod(variant, HIDES.size()));
    }

    @Override
    public boolean kitPaused() {
        return this.held != null;
    }

    // ---------------------------------------------------------------------------------------------------------------- the grab

    /** The kit's "Jaw Grab" impact: whoever stands before its jaws is caught. */
    public static void bite(Mob m) {
        if (!(m instanceof DinoTorvosaurus d) || !(m.level() instanceof ServerLevel)) return;
        LivingEntity t = d.quarry();
        if (t == null) return;
        Vec3 jaw = d.jaws();
        if (t.position().add(0, t.getBbHeight() * 0.5, 0).distanceTo(jaw) > 4.5) return;   // it snapped on nothing
        d.held = t;
        d.holdTicks = 0;
        d.healthAtGrab = d.getHealth();
        d.setAnimation("misc.grabbing_mouth_shake_around");
        d.voice(sound("torvo_bite1"), 0.9F);
    }

    private Vec3 jaws() {
        BeastBody.Profile p = BeastBody.of(this);
        double front = p == null ? 8 : p.front();
        return this.position().add(Vec3.directionFromRotation(0, this.yBodyRot).scale(front * 0.85)).add(0, this.getBbHeight() * 0.55, 0);
    }

    private void release(boolean fling) {
        LivingEntity t = this.held;
        this.held = null;
        if (t == null || !fling) return;
        Vec3 side = Vec3.directionFromRotation(0, this.yBodyRot + (this.random.nextBoolean() ? 90 : -90));
        t.setDeltaMovement(side.x * 1.8, 0.7, side.z * 1.8);
        t.hurtMarked = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel sl)) return;
        if (this.held != null) {
            LivingEntity t = this.held;
            if (!t.isAlive() || !this.isAlive() || this.healthAtGrab - this.getHealth() > this.getMaxHealth() * 0.1F) {   // struck loose
                this.release(false);
            } else if (++this.holdTicks > 40) {
                this.release(true);
            } else {
                Vec3 j = this.jaws().add(0, -t.getBbHeight() * 0.5, 0);
                t.teleportTo(j.x, j.y, j.z);
                t.setDeltaMovement(Vec3.ZERO);
                t.hurtMarked = true;
                if (this.holdTicks % 10 == 5) {   // each shake
                    t.hurt(this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.25F);
                    sl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, j.x, j.y + 1, j.z, 4, 0.3, 0.3, 0.3, 0.1);
                }
            }
        }
        if (this.smokeAt >= 0 && this.tickCount >= this.smokeAt) {   // the spit lands: a cloud where it struck
            this.smokeAt = -1;
            LivingEntity t = this.quarry();
            Vec3 at = t != null && t.distanceTo(this) < 20 ? t.position() : this.jaws().add(Vec3.directionFromRotation(0, this.yBodyRot).scale(6));
            AreaEffectCloud c = new AreaEffectCloud(sl, at.x, at.y, at.z);
            c.setOwner(this);
            c.setRadius(4.5F);
            c.setRadiusPerTick(-0.004F);
            c.setDuration(160);
            c.setParticle(ParticleTypes.LARGE_SMOKE);
            c.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0));
            c.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 40, 0));
            sl.addFreshEntity(c);
        }
    }

    @Override
    protected void onClip(String clip) {
        switch (clip) {
            case "misc.roar" -> this.voice(sound("torvo_roar"), 1.0F);
            case "misc.angry_roar" -> this.voice(sound("torvo_angryroar"), 1.0F);
            case "attack.bite", "misc.grab_mouth" -> this.voice(sound("torvo_bite1"), 1.0F);
            case "attack.spit_smoke" -> {
                this.voice(sound("torvo_angryroar"), 1.3F);
                this.smokeAt = this.tickCount + 26;
            }
            default -> {}
        }
    }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource source) {
        this.release(false);
        super.die(source);
    }

    static SoundEvent sound(String n) {
        return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics", "dino." + n));
    }

    @Override
    protected String deathClip() {
        return "death";
    }

    @Override
    protected SoundEvent idleSound() {
        return sound("torvo_idle1");
    }

    @Override
    protected SoundEvent painSound() {
        return sound(this.random.nextBoolean() ? "torvo_hurt1" : "torvo_hurt2");
    }

    @Override
    protected SoundEvent dieSound() {
        return sound("torvo_death1");
    }

    /** Enraged (a part broken, or under 40%): the angry roar, once. */
    private boolean roared;

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide() && !this.roared && BeastParts.enraged(this) && this.isAlive() && this.held == null && BeastKit.force(this, "Angry Roar"))
            this.roared = true;
    }
}
