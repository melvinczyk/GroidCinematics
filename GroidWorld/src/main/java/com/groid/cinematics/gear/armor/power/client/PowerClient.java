package com.groid.cinematics.gear.armor.power.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;

/** The armor powers on the client: keys, HUD, and the wearer's animations (Player Animator, when it is installed). */
public final class PowerClient {
    private static final boolean ANIMATOR = ModList.get().isLoaded("playeranimator");

    private PowerClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(PowerKeys::register);
        modBus.addListener(com.groid.cinematics.memory.client.DelveKeys::register);
        MinecraftForge.EVENT_BUS.addListener(com.groid.cinematics.memory.client.DelveKeys::tick);
        modBus.addListener(PowerHud::register);
        MinecraftForge.EVENT_BUS.addListener(PowerKeys::tick);
        MinecraftForge.EVENT_BUS.addListener(com.groid.cinematics.gear.armor.power.PowerTips::foreign);
        MinecraftForge.EVENT_BUS.register(PowerActors.class);
        if (ANIMATOR) PowerAnims.init();
    }

    /** {@code anim} on the player with entity id {@code entity} ("" stops the looping one). */
    public static void anim(int entity, String anim) {
        var level = Minecraft.getInstance().level;
        if (level == null || !(level.getEntity(entity) instanceof AbstractClientPlayer p)) return;
        com.groid.cinematics.gear.armor.power.Moving.set(p, anim);
        if (ANIMATOR) PowerAnims.play(p, anim);
    }
}
