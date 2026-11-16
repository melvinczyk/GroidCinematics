package com.groid.cinematics.added.lab.iron;
/** GROID: Groid World's own stand-in for an Iron's Spellbooks class of the same name (tools/port_lab.py): Travel Optics' lab fights without Iron's. */
public interface IClientEventEntity {
    void handleClientEvent(byte eventId);

    /** Sends {eventId} to every client tracking this entity, which runs handleClientEvent there. */
    default void serverTriggerEvent(byte eventId) {
        if (this instanceof net.minecraft.world.entity.Entity e && !e.level().isClientSide) PacketDistributor.sendToPlayersTrackingEntity(e, new EntityEventPacket(e, eventId));
    }
}
