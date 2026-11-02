package com.groid.cinematics.added.archaion.entities.ai.goals;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

public class LODAttackableRandomTargetGoal
extends TargetGoal {
    private int cycleDelay;

    public LODAttackableRandomTargetGoal(Mob mob) {
        super(mob, true);
    }

    public boolean canUse() {
        return true;
    }

    public boolean canContinueToUse() {
        return true;
    }

    public boolean requiresUpdateEveryTick() {
        return true;
    }

    public void start() {
        this.cycleDelay = 100 + this.mob.getRandom().nextInt(40);
    }

    public void tick() {
        if (this.mob.level().isClientSide()) {
            return;
        }
        LivingEntity current = this.mob.getTarget();
        if (current != null && !this.isValidTarget(current)) {
            this.mob.setTarget(null);
        }
        if (this.mob.getTarget() == null || this.cycleDelay-- <= 0) {
            this.setTarget();
            this.cycleDelay = 100 + this.mob.getRandom().nextInt(40);
        }
    }

    private boolean isValidTarget(LivingEntity target) {
        Player player;
        if (!target.isAlive() || target.isSpectator()) {
            return false;
        }
        return !(target instanceof Player) || !(player = (Player)target).isCreative();
    }

    private void setTarget() {
        List<LivingEntity> candidates = this.nearbyVisibleTargets();
        if (candidates.isEmpty()) {
            this.mob.setTarget(null);
        } else {
            this.mob.setTarget(candidates.get(this.mob.getRandom().nextInt(candidates.size())));
        }
    }

    private List<LivingEntity> nearbyVisibleTargets() {
        ArrayList<LivingEntity> result = new ArrayList<LivingEntity>();
        AABB range = this.mob.getBoundingBox().inflate(64.0);
        Predicate<LivingEntity> predicate = this::isValidTarget;
        result.addAll(this.mob.level().getEntitiesOfClass(Player.class, range, predicate));
        result.addAll(this.mob.level().getEntitiesOfClass(IronGolem.class, range, predicate));
        return result;
    }
}

