package com.groid.cinematics.added.saintsdragons.server.entity.draconianswarm;

import com.groid.cinematics.added.saintsdragons.SwarmSounds;
import com.groid.cinematics.added.saintsdragons.server.ai.goals.draconianswarm.LatcherBiteGoal;
import com.groid.cinematics.added.saintsdragons.server.ai.goals.draconianswarm.LatcherPursuitGoal;
import com.groid.cinematics.added.saintsdragons.util.animation.EntityAnimationController;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

public class Latcher extends AbstractDraconianSwarmEntity {
    private static final double BITE_EXTRA_REACH = 1.25D;
    private static final String MOVEMENT_CONTROLLER = "movement";
    public static final String ACTION_CONTROLLER = "action";
    public static final String BITE_TRIGGER = "bite";
    public static final String BITE_MOVE_TRIGGER = "bite_move";
    public static final String DIE_TRIGGER = "die";
    public static final String SPAWN_TRIGGER = "spawn";
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("latcher.animation.idle");
    private static final RawAnimation MOVE = RawAnimation.begin().thenLoop("latcher.animation.move");
    private static final RawAnimation BITE = RawAnimation.begin().thenPlay("latcher.animation.bite");
    private static final RawAnimation BITE_MOVE = RawAnimation.begin().thenPlay("latcher.animation.bite_move");
    private static final RawAnimation DIE = RawAnimation.begin().thenPlay("latcher.animation.die");
    private static final RawAnimation SPAWN = RawAnimation.begin().thenPlay("latcher.animation.spawn");

    public Latcher(EntityType<? extends Latcher> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, swarmHealth("latcher", 12.0D)).add(Attributes.MOVEMENT_SPEED, 0.25D).add(Attributes.FOLLOW_RANGE, 64.0D).add(Attributes.ATTACK_DAMAGE, swarmAbilityDamage("latcher_bite", 4.0D)).add(Attributes.ARMOR, swarmArmor("latcher", 0.0D));
    }

    protected double getConfiguredMaxHealth() {
        return swarmHealth("latcher", 12.0D);
    }

    protected double getConfiguredArmor() {
        return swarmArmor("latcher", 0.0D);
    }

    protected double getConfiguredAttackDamage() {
        return swarmAbilityDamage("latcher_bite", 4.0D);
    }

    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new LatcherBiteGoal(this));
    }

    protected Goal createCombatMovementGoal() {
        return new LatcherPursuitGoal(this);
    }

    protected double getWanderFlightSpeed() {
        return 0.34D;
    }

    protected double getChaseFlightSpeed() {
        return swarmChaseSpeed("latcher", 0.8D);
    }

    public double getCombatOrbitRadius() {
        return 5.5D;
    }

    public double getCombatOrbitHeight() {
        return 0.75D;
    }

    public int getOrbitDurationTicks() {
        return 30 + this.getRandom().nextInt(30);
    }

    public double getCombatRetreatDistance() {
        return 7.0D;
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController[]{new EntityAnimationController(this, "movement", 4, (state) -> {
            state.setAndContinue(this.isMovingForAnimation() ? MOVE : IDLE);
            return PlayState.CONTINUE;
        })});
        controllers.add(new AnimationController[]{(new EntityAnimationController(this, "action", 1, (state) -> PlayState.STOP)).triggerableAnim("bite", BITE).triggerableAnim("bite_move", BITE_MOVE).triggerableAnim("spawn", SPAWN).triggerableAnim("die", DIE)});
    }

    public void performBiteAnimation(boolean moving) {
        this.triggerAnim("action", moving ? "bite_move" : "bite");
        this.playSound((SoundEvent)SwarmSounds.LATCHER_BITE.get(), 1.0F, 0.95F + this.getRandom().nextFloat() * 0.1F);
    }

    public boolean isInBiteRange(LivingEntity target) {
        double reach = (double)this.getBbWidth() * 0.5D + (double)target.getBbWidth() * 0.5D + 1.25D;
        return this.distanceToSqr(target) <= reach * reach;
    }

    public void playSpawnAnimation() {
        this.triggerAnim("action", "spawn");
    }

    protected void playDeathAnimation() {
        this.triggerAnim("action", "die");
    }

    public boolean isMovingForAnimation() {
        return this.getDeltaMovement().lengthSqr() > 0.003D;
    }
}
