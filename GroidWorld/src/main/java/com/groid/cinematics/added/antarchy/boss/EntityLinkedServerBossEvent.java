package com.groid.cinematics.added.antarchy.boss;

import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;

public class EntityLinkedServerBossEvent extends ServerBossEvent {
   private final Supplier<UUID> entityId;

   public EntityLinkedServerBossEvent(Entity entity, Component name, BossEvent.BossBarColor color, BossEvent.BossBarOverlay overlay) {
      super(name, color, overlay);
      this.entityId = entity::getUUID;
   }

   public EntityLinkedServerBossEvent(UUID entityId, Component name, BossEvent.BossBarColor color, BossEvent.BossBarOverlay overlay) {
      super(name, color, overlay);
      this.entityId = () -> entityId;
   }

   public UUID getId() {
      return (UUID)this.entityId.get();
   }
}
