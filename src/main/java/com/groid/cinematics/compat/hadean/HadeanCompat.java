package com.groid.cinematics.compat.hadean;

import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.cinema.client.CullingCompat;
import com.groid.cinematics.core.command.CineCommand;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Hadean Breathe (only loaded with it installed). So far: the Hadean Enforcer, Ignis's sworn sword, kept by Helvar under a blue candle. */
public final class HadeanCompat {
    private HadeanCompat() {}

    public static void init(IEventBus modBus) {
        MinecraftForge.EVENT_BUS.register(HadeanDirector.class);
        // the Enforcer's own armor (Hadean Breathe's set) carries his moves
        com.groid.cinematics.gear.armor.power.Powers.register("enforcer", new EnforcerPower(), new ResourceLocation("hadean_breathe", "enforcer_hood"),
                new ResourceLocation("hadean_breathe", "enforcer_chestplate"), new ResourceLocation("hadean_breathe", "enforcer_leggings"),
                new ResourceLocation("hadean_breathe", "enforcer_boots"));
        // Ember, his own sword: his blows with it
        ResourceLocation ember = new ResourceLocation("hadean_breathe", "ember");
        com.groid.cinematics.gear.weapon.Weapons.register(ember, new EmberArt());
        CineCommand.branch(HadeanCommands::register);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> client(modBus));
    }

    private static void client(IEventBus modBus) {
        // Ember at his scale in a player's hands
        com.groid.cinematics.gear.weapon.client.WeaponModels.json(new ResourceLocation("hadean_breathe", "ember"), com.groid.cinematics.GroidCinematics.id("item/weapon/ember"));
        com.groid.cinematics.gear.weapon.client.WeaponHud.marks("hadean_breathe:ember#0", "hadean_breathe:hadean_echo|minecraft:blaze_rod", "hadean_breathe:flame_explode_trap|minecraft:magma_block");
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.hadean.client.HadeanClientEvents.class);
        MinecraftForge.EVENT_BUS.addListener(com.groid.cinematics.compat.hadean.client.EnforcerTornado::render);
        if (com.groid.cinematics.cinema.dev.AutoShot.mode().startsWith("hadean")) {
            com.groid.cinematics.cinema.dev.AutoShot.otherPlan = com.groid.cinematics.compat.hadean.client.HadeanShots::plan;
            // a fresh world each run (delete run/saves/hadean_flat first): the Nether is the Nether whatever the overworld is
            com.groid.cinematics.cinema.dev.AutoShot.world = "hadean_flat";
            com.groid.cinematics.cinema.dev.AutoShot.flat = true;
        }
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            // enqueued: runs after the mod's own setup has registered its renderer, so ours replaces it
            var type = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("hadean_breathe", "hadean_enforcer"));
            if (type != null) net.minecraft.client.renderer.entity.EntityRenderers.register(
                    (net.minecraft.world.entity.EntityType<vzling.hadean.breathe.entity.mob.boss.HadeanEnforcerEntity>) type,
                    com.groid.cinematics.compat.hadean.client.HadeanCineRenderer::new);
            ClientScenes.register(HadeanBeats.WAKE, com.groid.cinematics.compat.hadean.client.HadeanWakeScript::new);
            ClientScenes.register(com.groid.cinematics.compat.hadean.client.HadeanLookScript.KEY, com.groid.cinematics.compat.hadean.client.HadeanLookScript::new);
            ClientScenes.register(HadeanBeats.DEATH, com.groid.cinematics.compat.hadean.client.HadeanDeathScript::new);
            CullingCompat.protect(new ResourceLocation("hadean_breathe", "hadean_enforcer"));
        }));
    }
}
