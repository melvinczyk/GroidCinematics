package com.groid.cinematics.compat.roaring;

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
        // the Knight's spells (5 to 18, its MCreator procedures and our Kaizo ones) are written numbers; its blows are mob attacks from its attack
        com.groid.cinematics.boss.BossScale.register("roaring:roaring_knight", 0F, (s, b, v, r) ->
                s.is(net.minecraft.world.damagesource.DamageTypes.MOB_ATTACK) ? Float.NaN : 0F);
        // the second phase: the Kaizo Knight
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.roaring.kaizo.KaizoController.class);
        com.groid.cinematics.compat.roaring.kaizo.KaizoParticles.register(modBus);
        modBus.addListener((net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork(com.groid.cinematics.compat.roaring.kaizo.KaizoSync::register));
        // the armor (it is made only with GeckoLib, as every boss set is)
        if (net.minecraftforge.fml.ModList.get().isLoaded("geckolib")) {
            MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.roaring.armor.RoaringArmorEvents.class);
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.roaring.armor.client.RoaringArmorHud.class);
                MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.roaring.armor.client.KaizoParryInput.class);
                if (net.minecraftforge.fml.ModList.get().isLoaded("playeranimator")) {
                    MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.roaring.armor.client.RoaringArmorPlayerParts.class);
                    MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.roaring.armor.client.RoaringStance.class);
                    com.groid.cinematics.compat.roaring.armor.client.RoaringStance.registerAnimationLayer();
                }
            });
        }
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.roaring.kaizo.client.KaizoClient.class);
            MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.roaring.kaizo.client.KaizoBossBar.class);
            modBus.addListener((net.minecraftforge.client.event.RegisterParticleProvidersEvent e) -> e.registerSpriteSet(
                    com.groid.cinematics.compat.roaring.kaizo.KaizoParticles.BLIZZARD.get(), com.groid.cinematics.compat.roaring.kaizo.client.BlizzardParticle.Provider::new));
        });
        com.groid.cinematics.gear.armor.power.Powers.register("roaring", new RoaringPower());
        com.groid.cinematics.gear.armor.power.Powers.register("kaizo", new KaizoPower());
        // the blade forged from what he leaves: his slashes
        net.minecraft.resources.ResourceLocation blade = new net.minecraft.resources.ResourceLocation("roaring", "roaring_blade_tool");
        com.groid.cinematics.gear.weapon.Weapons.register(blade, new RoaringBladeArt());
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            com.groid.cinematics.gear.weapon.client.WeaponModels.json(blade, com.groid.cinematics.GroidCinematics.id("item/weapon/roaring_blade"));
            com.groid.cinematics.gear.weapon.client.WeaponHud.marks("roaring:roaring_blade_tool#0", "gui:dark_fan", "gui:void_slash");
        });
        com.groid.cinematics.core.command.CineCommand.branch(RoaringCommands::register);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.roaring.client.RoaringClientEvents.class));
        // registered after the mod's own (mods.toml: AFTER), so ours is the one kept
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modBus.addListener(net.minecraftforge.eventbus.api.EventPriority.LOWEST,
                (net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(
                        net.mcreator.roaring.init.RoaringModEntities.ROARING_KNIGHT.get(), com.groid.cinematics.compat.roaring.client.RoaringCineRenderer::new)));
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            com.groid.cine.client.ClientScenes.register(RoaringBeats.UNSEAL, com.groid.cinematics.compat.roaring.client.RoaringUnsealScript::new);
            com.groid.cine.client.CullingCompat.protect(new net.minecraft.resources.ResourceLocation("roaring", "roaring_knight"));
        })));
    }
}
