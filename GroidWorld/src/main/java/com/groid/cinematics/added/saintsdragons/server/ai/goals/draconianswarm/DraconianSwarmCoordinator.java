package com.groid.cinematics.added.saintsdragons.server.ai.goals.draconianswarm;

import com.groid.cinematics.added.saintsdragons.server.entity.draconianswarm.AbstractDraconianSwarmEntity;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class DraconianSwarmCoordinator {
    private static final int ATTACK_RESERVATION_TICKS = 80;
    private static final Map<UUID, DraconianSwarmCoordinator.AttackReservation> ATTACK_RESERVATIONS = new HashMap();
    private static final double MATH_TAU = (Math.PI * 2D);

    private DraconianSwarmCoordinator() {
    }

    public static DraconianSwarmCoordinator.OrbitSlot getOrbitSlot(AbstractDraconianSwarmEntity swarm, LivingEntity target) {
        List<AbstractDraconianSwarmEntity> members = swarm.level().getEntitiesOfClass(AbstractDraconianSwarmEntity.class, target.getBoundingBox().inflate(40.0D), (member) -> member.isAlive() && member.getTarget() == target);
        members.sort(Comparator.comparingInt(Entity::getId));
        int index = Math.max(0, members.indexOf(swarm));
        return new DraconianSwarmCoordinator.OrbitSlot(index, Math.max(1, members.size()));
    }

    public static boolean tryClaimAttack(AbstractDraconianSwarmEntity swarm, LivingEntity target) {
        long now = swarm.level().getGameTime();
        DraconianSwarmCoordinator.AttackReservation reservation;
        synchronized(ATTACK_RESERVATIONS) {
            reservation = (DraconianSwarmCoordinator.AttackReservation)ATTACK_RESERVATIONS.get(target.getUUID());
        }

        if (reservation != null && reservation.expiresAt > now && !reservation.attacker.equals(swarm.getUUID())) {
            return false;
        } else {
            synchronized(ATTACK_RESERVATIONS) {
                ATTACK_RESERVATIONS.put(target.getUUID(), new DraconianSwarmCoordinator.AttackReservation(swarm.getUUID(), now + 80L));
                return true;
            }
        }
    }

    public static boolean isAttackReservedByOther(AbstractDraconianSwarmEntity swarm, LivingEntity target) {
        DraconianSwarmCoordinator.AttackReservation reservation;
        synchronized(ATTACK_RESERVATIONS) {
            reservation = (DraconianSwarmCoordinator.AttackReservation)ATTACK_RESERVATIONS.get(target.getUUID());
        }

        return reservation != null && reservation.expiresAt > swarm.level().getGameTime() && !reservation.attacker.equals(swarm.getUUID());
    }

    public static void releaseAttack(AbstractDraconianSwarmEntity swarm) {
        UUID attacker = swarm.getUUID();
        synchronized(ATTACK_RESERVATIONS) {
            List<UUID> reservationsToRemove = new ArrayList();

            for(Map.Entry<UUID, DraconianSwarmCoordinator.AttackReservation> entry : ATTACK_RESERVATIONS.entrySet()) {
                if (((DraconianSwarmCoordinator.AttackReservation)entry.getValue()).attacker.equals(attacker)) {
                    reservationsToRemove.add((UUID)entry.getKey());
                }
            }

            reservationsToRemove.forEach(ATTACK_RESERVATIONS::remove);
        }
    }

    private static record AttackReservation(UUID attacker, long expiresAt) {
    }

    public static record OrbitSlot(int index, int count) {
        public double angleOffset() {
            return (double)this.index * (Math.PI * 2D) / (double)this.count;
        }
    }
}
