package com.groid.cinematics.added.slopstrocity.content.entity.base;

import com.groid.cinematics.added.slopstrocity.content.entity.base.AnimatableMonster;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectObjectImmutablePair;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import org.apache.commons.lang3.tuple.Triple;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class AnimatableBoss
extends AnimatableMonster {
    protected final Object2ObjectOpenHashMap<ObjectObjectImmutablePair<Triple<ResourceLocation, ResourceLocation, ResourceLocation>, BiConsumer<Triple<ResourceLocation, ResourceLocation, ResourceLocation>, CustomizeGuiOverlayEvent.BossEventProgress>>, Predicate<AnimatableBoss>> textureCache = new Object2ObjectOpenHashMap();

    protected AnimatableBoss(EntityType<? extends AnimatableMonster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public abstract BossEvent getBossInfo();

    protected ServerBossEvent createBossEvent(Component name, BossEvent.BossBarColor color, BossEvent.BossBarOverlay overlay) {
        return new ServerBossEvent(name, color, overlay){

            @NotNull
            public UUID getId() {
                return AnimatableBoss.this.getUUID();
            }
        };
    }

    public void updateBossInfo() {
        if (this.getBossInfo() != null) {
            this.getBossInfo().setProgress(this.getHealth() / this.getMaxHealth());
        }
    }

    public void startSeenByPlayer(ServerPlayer pServerPlayer) {
        super.startSeenByPlayer(pServerPlayer);
        BossEvent bossEvent = this.getBossInfo();
        if (bossEvent instanceof ServerBossEvent) {
            ServerBossEvent serverBossInfo = (ServerBossEvent)bossEvent;
            serverBossInfo.addPlayer(pServerPlayer);
        }
    }

    public void stopSeenByPlayer(ServerPlayer pServerPlayer) {
        super.stopSeenByPlayer(pServerPlayer);
        BossEvent bossEvent = this.getBossInfo();
        if (bossEvent instanceof ServerBossEvent) {
            ServerBossEvent serverBossInfo = (ServerBossEvent)bossEvent;
            serverBossInfo.removePlayer(pServerPlayer);
        }
    }

    @Override
    public boolean canBeKnockedBack() {
        return false;
    }

    @Override
    public void tick() {
        this.updateBossInfo();
        super.tick();
    }

    public void setCustomName(@Nullable Component pName) {
        super.setCustomName(pName);
        if (this.getBossInfo() != null) {
            this.getBossInfo().setName(this.getDisplayName());
        }
    }

    public boolean removeWhenFarAway(double pDistanceToClosestPlayer) {
        return false;
    }

    public boolean isPersistenceRequired() {
        return true;
    }

    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    protected boolean canRide(Entity pVehicle) {
        return false;
    }

    public Object2ObjectOpenHashMap<ObjectObjectImmutablePair<Triple<ResourceLocation, ResourceLocation, ResourceLocation>, BiConsumer<Triple<ResourceLocation, ResourceLocation, ResourceLocation>, CustomizeGuiOverlayEvent.BossEventProgress>>, Predicate<AnimatableBoss>> getTextureCache() {
        return this.textureCache;
    }
}

