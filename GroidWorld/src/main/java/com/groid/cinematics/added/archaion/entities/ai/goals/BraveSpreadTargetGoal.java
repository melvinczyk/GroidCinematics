package com.groid.cinematics.added.archaion.entities.ai.goals;

import com.groid.cinematics.added.archaion.entities.Brave;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.player.Player;

public class BraveSpreadTargetGoal
extends TargetGoal {
    private final Brave brave;
    private int recheckDelay;

    public BraveSpreadTargetGoal(Brave brave) {
        super((Mob)brave, false);
        this.brave = brave;
    }

    public boolean canUse() {
        return true;
    }

    public boolean canContinueToUse() {
        return true;
    }

    public void start() {
        this.recheckDelay = 0;
    }

    public void tick() {
        if (this.brave.level().isClientSide()) {
            return;
        }
        LivingEntity current = this.mob.getTarget();
        if (current != null && !this.isValidTarget(current)) {
            this.mob.setTarget(null);
        }
        if (--this.recheckDelay > 0) {
            return;
        }
        this.recheckDelay = 10;
        if (this.brave.isCharged() && this.brave.getOwnerUUID() != null) {
            this.spreadToOwnSlot();
        } else {
            Player nearest = this.nearestPlayer();
            if (nearest != null) {
                this.mob.setTarget((LivingEntity)nearest);
            }
        }
    }

    private boolean isValidTarget(LivingEntity target) {
        Player player;
        return target.isAlive() && !target.isSpectator() && !target.isInvulnerable() && (!(target instanceof Player) || !(player = (Player)target).isCreative()) && this.brave.canAttack(target);
    }

    private void spreadToOwnSlot() {
        LivingEntity owner = this.brave.getOwner();
        if (owner == null || !owner.isAlive()) {
            return;
        }
        List<Player> players = this.brave.level().getEntitiesOfClass(Player.class, this.brave.getBoundingBox().inflate(48.0), EntitySelector.NO_CREATIVE_OR_SPECTATOR);
        players.removeIf(p -> !p.isAlive() || !this.brave.canAttack((LivingEntity)p));
        if (players.isEmpty()) {
            return;
        }
        List owned = this.brave.level().getEntitiesOfClass(Brave.class, owner.getBoundingBox().inflate(512.0), b -> b.isAlive() && b.isCharged() && owner.getUUID().equals(b.getOwnerUUID()));
        owned.sort(Comparator.comparingInt(Entity::getId));
        int slot = owned.indexOf(this.brave);
        if (slot < 0) {
            return;
        }
        this.mob.setTarget((LivingEntity)players.get(slot % players.size()));
    }

    private Player nearestPlayer() {
        List<Player> players = this.brave.level().getEntitiesOfClass(Player.class, this.brave.getBoundingBox().inflate(48.0), EntitySelector.NO_CREATIVE_OR_SPECTATOR);
        Player nearest = null;
        double best = Double.MAX_VALUE;
        for (Player player : players) {
            double dist;
            if (!player.isAlive() || !this.brave.canAttack((LivingEntity)player) || !((dist = this.brave.distanceToSqr((Entity)player)) < best)) continue;
            best = dist;
            nearest = player;
        }
        return nearest;
    }
}

