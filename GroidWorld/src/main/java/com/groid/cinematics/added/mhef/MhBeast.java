package com.groid.cinematics.added.mhef;

import com.groid.cinematics.added.beast.BeastAnimSync;
import com.groid.cinematics.added.beast.BeastEngageGoal;
import com.groid.cinematics.added.beast.BeastGait;
import com.groid.cinematics.added.beast.BeastMoveControl;
import com.groid.cinematics.added.beast.BeastParts;
import com.groid.cinematics.added.m3h.M3hCombat;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationController.State;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * GROID: the shared body of the gem-fed beasts taken from MHEF (Monster Hunter Endless Frontier, CC0: Anjanath, Rathalos) and Dinosauria (Torvosaurus).
 * Their models and hand-made clips are the originals'; what they do is ours: the beast engine of the M3H and Unnamed ports ({@code added/beast}).
 * <ul>
 * <li>Fight: {@link BeastEngageGoal} walks it in to its jaws, {@code BeastKit} picks its moves (each one of its own clips, the blow on that clip's own
 * peak), {@code BeastParts} gives it hit zones on its own bones (weak head, breakable parts, a flinch), {@code BeastGait} its walk, trot and run at the
 * speed its feet move, turning, side-steps, back-steps and six idles.</li>
 * <li>Clips: a move sets {@link #ANIMATION} (synced); {@link BeastAnimSync} hands it to {@link #animationprocedure} on both sides, which the "procedure"
 * controller plays once at {@link M3hCombat#TEMPO}. The "movement" controller plays the gait when no move is.</li>
 * <li>It dies on its own death clip, then lies still {@link #corpseTicks} before it goes.</li>
 * </ul>
 */
public abstract class MhBeast extends Monster implements GeoEntity, BeastParts.BeastPartsHolder {
    public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(MhBeast.class, EntityDataSerializers.STRING);
    public static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(MhBeast.class, EntityDataSerializers.INT);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    /** The move clip playing ("empty" between moves): read by BeastParts and BeastGait (by name, both sides). */
    public String animationprocedure = "empty";
    private String prevAnim = "empty";
    private String heard = "empty";

    protected MhBeast(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.moveControl = new BeastMoveControl(this);   // it swings round, it does not snap
        this.setMaxUpStep(2.0F);
        this.setPersistenceRequired();
    }

    // ---------------------------------------------------------------------------------------------------------------- what each beast says

    /** Its death clip (played once, then held). */
    protected abstract String deathClip();

    /** Ticks it lies dead after the death clip starts. */
    protected int corpseTicks() {
        return 60;
    }

    /** Its texture's path under {@code textures/}, for {@code variant}. */
    public abstract String texture(int variant);

    protected abstract SoundEvent idleSound();

    protected abstract SoundEvent painSound();

    protected abstract SoundEvent dieSound();

    // ---------------------------------------------------------------------------------------------------------------- state

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ANIMATION, "undefined");
        this.entityData.define(VARIANT, 0);
    }

    public String getSyncedAnimation() {
        return this.entityData.get(ANIMATION);
    }

    /** A move clip (the beast engine calls this by name). */
    public void setAnimation(String clip) {
        this.entityData.set(ANIMATION, clip);
    }

    public int variant() {
        return this.entityData.get(VARIANT);
    }

    public void setVariant(int v) {
        this.entityData.set(VARIANT, v);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Variant", this.variant());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Variant")) this.setVariant(tag.getInt("Variant"));
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new BeastEngageGoal(this, 1.1D, false) {
            @Override
            public boolean canUse() {
                return MhBeast.this.grounded() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return MhBeast.this.grounded() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true, false));
    }

    @Override
    public void tick() {
        super.tick();
        BeastAnimSync.sync(this, this::getSyncedAnimation, this::setAnimation, c -> this.animationprocedure = c);
        if (!this.level().isClientSide() && !this.animationprocedure.equals(this.heard)) {
            this.heard = this.animationprocedure;
            if (!this.heard.equals("empty")) this.onClip(this.heard);
        }
    }

    /** Server: a move clip has just begun (its voice, its effects). */
    protected void onClip(String clip) {}

    /** A sound from where it stands, as loud as {@link #getSoundVolume}. */
    protected void voice(SoundEvent s, float pitch) {
        if (s != null) this.level().playSound(null, this.getX(), this.getY(), this.getZ(), s, this.getSoundSource(), this.getSoundVolume(), pitch);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.idleSound();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.painSound();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.dieSound();
    }

    @Override
    protected float getSoundVolume() {
        return 3.0F;   // a beast this size is heard from across a cave
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    @Override
    protected void tickDeath() {
        if (++this.deathTime >= this.corpseTicks() && !this.level().isClientSide()) {
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public boolean isPushable() {
        return false;   // a giant: players do not shove it
    }

    // ---------------------------------------------------------------------------------------------------------------- hit zones

    private final BeastParts groidParts = BeastParts.of(this);

    @Override
    public BeastParts groid$parts() {
        return this.groidParts;
    }

    @Override
    public boolean isMultipartEntity() {
        return this.groidParts != null;
    }

    @Override
    public net.minecraftforge.entity.PartEntity<?>[] getParts() {
        return this.groidParts == null ? null : this.groidParts.parts();
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        if (this.groidParts != null) this.groidParts.setIds(id);
    }

    @Override
    public boolean isPickable() {
        return this.groidParts == null && super.isPickable();   // the zones take the hits
    }

    // ---------------------------------------------------------------------------------------------------------------- animation

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar data) {
        data.add(new BeastGait.Controller<>(this, "movement", 7, e -> {
            if (this.isDeadOrDying()) return e.setAndContinue(RawAnimation.begin().thenPlayAndHold(this.deathClip()));
            String air = this.airClip();
            if (air != null) return "empty".equals(this.animationprocedure) ? e.setAndContinue(RawAnimation.begin().thenLoop(air)) : PlayState.STOP;
            return BeastGait.movement(this, e);
        }));
        data.add(new AnimationController<>(this, "procedure", 6, this::procedure).setAnimationSpeed(M3hCombat.TEMPO));
        this.extraControllers(data);
    }

    /** False while it fights in a way of its own (Rathalos in the air): the walking fight goal stands down. */
    protected boolean grounded() {
        return true;
    }

    /** Its loop while it flies (Rathalos), or null on the ground: it stands in for the gait. */
    protected String airClip() {
        return null;
    }

    /** More controllers (Anjanath's sails). */
    protected void extraControllers(AnimatableManager.ControllerRegistrar data) {}

    private PlayState procedure(AnimationState<MhBeast> event) {
        if (this.isDeadOrDying()) return PlayState.STOP;
        String a = this.animationprocedure;
        if (!a.equals("empty") && event.getController().getAnimationState() == State.STOPPED || !a.equals(this.prevAnim) && !a.equals("empty")) {
            if (!a.equals(this.prevAnim)) event.getController().forceAnimationReset();
            event.getController().setAnimation(RawAnimation.begin().thenPlay(a));
            if (event.getController().getAnimationState() == State.STOPPED) {
                this.animationprocedure = "empty";
                event.getController().forceAnimationReset();
            }
        } else if (a.equals("empty")) {
            this.prevAnim = "empty";
            return PlayState.STOP;
        }
        this.prevAnim = a;
        return PlayState.CONTINUE;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    /** For a move's callback: its current target, alive, or null. */
    protected LivingEntity quarry() {
        LivingEntity t = this.getTarget();
        return t != null && t.isAlive() ? t : null;
    }
}
