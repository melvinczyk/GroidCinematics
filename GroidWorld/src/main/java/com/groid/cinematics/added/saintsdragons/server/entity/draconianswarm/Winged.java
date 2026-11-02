package com.groid.cinematics.added.saintsdragons.server.entity.draconianswarm;

import com.groid.cinematics.added.saintsdragons.server.ai.goals.draconianswarm.WingedDiveBombGoal;
import com.groid.cinematics.added.saintsdragons.server.ai.goals.draconianswarm.WingedPullAttackGoal;
import com.groid.cinematics.added.saintsdragons.util.animation.EntityAnimationController;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

public class Winged extends AbstractDraconianSwarmEntity {
    private static final String MOVEMENT_CONTROLLER = "movement";
    public static final String ACTION_CONTROLLER = "action";
    public static final String ATTACK_TRIGGER = "attack";
    public static final String SWOOP_TRIGGER = "attack2";
    public static final String DIE_TRIGGER = "die";
    public static final String SPAWN_TRIGGER = "spawn";
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("winged.animation.idle");
    private static final RawAnimation MOVE = RawAnimation.begin().thenLoop("winged.animation.move");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("winged.animation.attack");
    private static final RawAnimation SWOOP = RawAnimation.begin().thenPlay("winged.animation.attack2");
    private static final RawAnimation DIE = RawAnimation.begin().thenPlay("winged.animation.die");
    private static final RawAnimation SPAWN = RawAnimation.begin().thenPlay("winged.animation.spawn");
    private boolean swooping;
    private int pullAttackHits;

    public Winged(EntityType<? extends Winged> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, swarmHealth("winged", 6.0D)).add(Attributes.MOVEMENT_SPEED, 0.5D).add(Attributes.FOLLOW_RANGE, 64.0D).add(Attributes.ATTACK_DAMAGE, swarmAbilityDamage("winged_attack", 1.5D)).add(Attributes.ARMOR, swarmArmor("winged", 0.0D));
    }

    protected double getConfiguredMaxHealth() {
        return swarmHealth("winged", 6.0D);
    }

    protected double getConfiguredArmor() {
        return swarmArmor("winged", 0.0D);
    }

    protected double getConfiguredAttackDamage() {
        return swarmAbilityDamage("winged_attack", 1.5D);
    }

    public double getDiveBombDamage() {
        return swarmAbilityDamage("winged_attack2", 2.025D);
    }

    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new WingedDiveBombGoal(this));
        this.goalSelector.addGoal(2, new WingedPullAttackGoal(this));
    }

    protected double getWanderFlightSpeed() {
        return 0.43D;
    }

    protected double getChaseFlightSpeed() {
        return swarmChaseSpeed("winged", 1.0D);
    }

    protected boolean retreatsAfterTakingDamage() {
        return true;
    }

    public double getCombatOrbitRadius() {
        return 8.0D;
    }

    public double getCombatOrbitHeight() {
        return 3.0D;
    }

    public int getOrbitDurationTicks() {
        return 25 + this.getRandom().nextInt(25);
    }

    public double getCombatRetreatDistance() {
        return 9.0D;
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController[]{(new EntityAnimationController(this, "movement", 4, (state) -> {
            state.setAndContinue(this.isMovingForAnimation() ? MOVE : IDLE);
            return PlayState.CONTINUE;
        })).triggerableAnim("attack", ATTACK).triggerableAnim("attack2", SWOOP)});
        controllers.add(new AnimationController[]{(new EntityAnimationController(this, "action", 4, (state) -> PlayState.STOP)).triggerableAnim("spawn", SPAWN).triggerableAnim("die", DIE)});
    }

    public boolean isMovingForAnimation() {
        return this.getDeltaMovement().lengthSqr() > 0.003D;
    }

    public void performPullAttackAnimation() {
        this.triggerAnim("movement", "attack");
    }

    public void recordPullAttackHit() {
        this.pullAttackHits = Math.min(2, this.pullAttackHits + 1);
    }

    public boolean isDiveBombReady() {
        return this.pullAttackHits >= 2;
    }

    public void consumeDiveBomb() {
        this.pullAttackHits = 0;
    }

    public void performSwoopAnimation() {
        this.triggerAnim("movement", "attack2");
    }

    public boolean isSwooping() {
        return this.swooping;
    }

    public void setSwooping(boolean swooping) {
        this.swooping = swooping;
    }

    public void playSpawnAnimation() {
        this.triggerAnim("action", "spawn");
    }

    protected void playDeathAnimation() {
        this.triggerAnim("action", "die");
    }

    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("PullAttackHits", this.pullAttackHits);
    }

    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.pullAttackHits = Mth.clamp(tag.getInt("PullAttackHits"), 0, 2);
    }
}
