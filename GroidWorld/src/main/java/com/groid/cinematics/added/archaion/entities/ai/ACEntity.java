package com.groid.cinematics.added.archaion.entities.ai;

import com.groid.cinematics.added.archaion.api.client.animation.EntityAnimationManager;
import com.groid.cinematics.added.archaion.api.entity.ActionManager;
import com.groid.cinematics.added.archaion.network.ACNetwork;
import com.groid.cinematics.added.archaion.network.BossBarDataOutput;
import com.groid.cinematics.added.archaion.network.s2c.RemoveBossBarDataPacket;
import com.groid.cinematics.added.archaion.network.s2c.SyncBossBarDataPacket;
import it.unimi.dsi.fastutil.Pair;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public interface ACEntity<L extends LivingEntity> {
    default public float getRotationFreedom() {
        return 1.0f;
    }

    default public EntityAnimationManager getAnimationManager() {
        return null;
    }

    default public List<ActionManager<L>> getActionManagers() {
        return List.of();
    }

    default public boolean attackTarget(Entity target, float damageModifier, Operation operation) {
        boolean flag = false;
        Mob mob = this.acSelf();
        if (target == null) {
            return false;
        }
        // GROID: the standalone mod mixed a damage modifier into Mob#doHurtTarget; a transient attack-damage modifier does the same.
        var attr = mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        java.util.UUID id = java.util.UUID.fromString("5c0a1f2e-3d4b-4e6f-8a7b-9c0d1e2f3a4b");
        if (attr != null) {
            attr.removeModifier(id);
            attr.addTransientModifier(operation == Operation.ADD
                ? new net.minecraft.world.entity.ai.attributes.AttributeModifier(id, "ac_damage", damageModifier, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION)
                : new net.minecraft.world.entity.ai.attributes.AttributeModifier(id, "ac_damage", damageModifier - 1.0f, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
        try {
            return mob.doHurtTarget(target);
        } finally {
            if (attr != null) {
                attr.removeModifier(id);
            }
        }
    }

    default public void addBossBarPlayer(ServerBossEvent bossEvent, ServerPlayer player, int bossIdx) {
        this.addBossBarPlayer(bossEvent, player, bossIdx, this.bossBarValues());
    }

    default public void addBossBarPlayer(ServerBossEvent bossEvent, ServerPlayer player, int bossIdx, Map<String, Integer> values) {
        bossEvent.addPlayer(player);
        ACNetwork.sendToPlayer(player, new SyncBossBarDataPacket(bossEvent.getId(), bossIdx, values));
    }

    default public Map<String, Integer> bossBarValues() {
        BossBarDataOutput output = new BossBarDataOutput();
        this.writeBossBarData(output);
        return output.build();
    }

    default public void writeBossBarData(BossBarDataOutput output) {
    }

    default public void syncBossBarData(ServerBossEvent bossEvent, int bossIdx) {
        this.syncBossBarData(bossEvent, bossIdx, this.bossBarValues());
    }

    default public void syncBossBarData(ServerBossEvent bossEvent, int bossIdx, Map<String, Integer> values) {
        SyncBossBarDataPacket packet = new SyncBossBarDataPacket(bossEvent.getId(), bossIdx, values);
        for (ServerPlayer player : bossEvent.getPlayers()) {
            ACNetwork.sendToPlayer(player, packet);
        }
    }

    default public void removeBossBarPlayer(ServerBossEvent bossEvent, ServerPlayer player) {
        bossEvent.removePlayer(player);
        ACNetwork.sendToPlayer(player, new RemoveBossBarDataPacket(bossEvent.getId()));
    }

    default public Mob acSelf() {
        return (Mob)this;
    }

    public static enum Operation {
        MULTIPLY,
        ADD;

    }
}

