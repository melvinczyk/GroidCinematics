package com.groid.cinematics.added.lab;

import com.mojang.logging.LogUtils;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

/**
 * GROID: in place of Travel Optics' mod class, proxy and client config for the lab's fights (tools/port_lab.py; docs/delve/SETS.md, "The Ancient
 * Laboratory"). Registers the lab's entities, particles, effects, sounds and its channel. Needs Cataclysm and Alex's Caves (their particles,
 * render types, effects and sounds are used), both in the pack.
 */
public final class LabMod {
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final Proxy PROXY = new Proxy();
    /** Travel Optics' client option: the impact frames stay on. */
    public static final Supplier<Boolean> enableImpactFrame = () -> true;

    private LabMod() {}

    public static ResourceLocation id(String path) { return new ResourceLocation("traveloptics", path); }

    public static void init(IEventBus bus) {
        LabEntities.ENTITIES.register(bus);
        LabParticles.PARTICLE_TYPES.register(bus);
        LabEffects.MOB_EFFECTS.register(bus);
        LabSounds.REGISTRY.register(bus);
        bus.addListener(LabMod::attributes);
        LabMessages.register();
        if (FMLEnvironment.dist.isClient()) LabClient.init(bus);
    }

    private static void attributes(net.minecraftforge.event.entity.EntityAttributeCreationEvent e) {
        e.put(LabEntities.ZAEVORATH_BOSS.get(), com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity.prepareAttributes().build());
        e.put(LabEntities.DUNGEON_GUARDIAN.get(), com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity.prepareAttributes().build());
        e.put(LabEntities.CONFLUCT_ACID.get(), com.groid.cinematics.added.lab.entity.mobs.confluct.ConfluctAcidEntity.prepareAttributes().build());
    }

    /** What the copied code asked of Travel Optics' proxy: the client player; its custom boss bars are not drawn (the vanilla bar is). */
    public static final class Proxy {
        public Player getClientSidePlayer() { return FMLEnvironment.dist.isClient() ? ClientOnly.player() : null; }

        public void setBossBarRender(java.util.UUID bar, int renderType) {}

        public void removeBossBarRender(java.util.UUID bar) {}

        public IClientMobEffectExtensions getMobEffectIconProperties(Object icon) { return new IClientMobEffectExtensions() {}; }
    }

    private static final class ClientOnly {
        static Player player() { return Minecraft.getInstance().player; }
    }
}
