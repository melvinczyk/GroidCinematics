/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.network.event;

import com.groid.cinematics.added.bestiary.neo.bus.api.Event;
import com.groid.cinematics.added.bestiary.neo.neoforge.network.registration.PayloadRegistrar;

public class RegisterPayloadHandlersEvent
extends Event {
    public PayloadRegistrar registrar(String version) {
        return PayloadRegistrar.INSTANCE;
    }
}

