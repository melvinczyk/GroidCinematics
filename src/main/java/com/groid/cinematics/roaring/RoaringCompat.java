package com.groid.cinematics.roaring;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** The Roaring Knight mod (only loaded with it installed). */
public final class RoaringCompat {
    private RoaringCompat() {}

    public static void init(IEventBus modBus) {
        MinecraftForge.EVENT_BUS.register(RoaringDirector.class);
        com.groid.cinematics.armor.power.Powers.register("roaring", new RoaringPower());
        // the blade forged from what he leaves: his slashes
        net.minecraft.resources.ResourceLocation blade = new net.minecraft.resources.ResourceLocation("roaring", "roaring_blade_tool");
        com.groid.cinematics.weapon.Weapons.register(blade, new RoaringBladeArt());
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            com.groid.cinematics.weapon.client.WeaponModels.json(blade, com.groid.cinematics.GroidCinematics.id("item/weapon/roaring_blade"));
            com.groid.cinematics.weapon.client.WeaponHud.marks("roaring:roaring_blade_tool#0", "minecraft:netherite_sword", "minecraft:wither_rose");
        });
        com.groid.cinematics.command.CineCommand.branch(RoaringCommands::register);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> MinecraftForge.EVENT_BUS.register(com.groid.cinematics.roaring.client.RoaringClientEvents.class));
        // registered after the mod's own (mods.toml: AFTER), so ours is the one kept
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modBus.addListener(net.minecraftforge.eventbus.api.EventPriority.LOWEST,
                (net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(
                        net.mcreator.roaring.init.RoaringModEntities.ROARING_KNIGHT.get(), com.groid.cinematics.roaring.client.RoaringCineRenderer::new)));
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            com.groid.cinematics.client.ClientScenes.register(RoaringBeats.UNSEAL, com.groid.cinematics.roaring.client.RoaringUnsealScript::new);
            com.groid.cinematics.client.CullingCompat.protect(new net.minecraft.resources.ResourceLocation("roaring", "roaring_knight"));
        })));
    }
}
