package com.groid.cinematics.legendary;

import com.groid.cinematics.client.ClientScenes;
import com.groid.cinematics.client.CullingCompat;
import com.groid.cinematics.command.CineCommand;
import com.groid.cinematics.legendary.obliterator.ObliteratorBeats;
import com.groid.cinematics.legendary.obliterator.client.ObliteratorDeathScript;
import com.groid.cinematics.legendary.obliterator.client.ObliteratorFreedScript;
import com.groid.cinematics.legendary.obliterator.client.ObliteratorPhaseScript;
import com.groid.cinematics.legendary.obliterator.client.ObliteratorWakeScript;
import net.minecraft.resources.ResourceLocation;
import com.groid.cinematics.legendary.obliterator.ObliteratorCommands;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Legendary Monsters (only loaded with it installed). So far: the Obliterator, tyrant of the End's sea of nothing. */
public final class LegendaryCompat {
    private LegendaryCompat() {}

    public static void init(IEventBus modBus) {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.legendary.obliterator.ObliteratorDirector.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.legendary.paladin.PaladinDirector.class);
        com.groid.cinematics.armor.power.Powers.register("paladin", new com.groid.cinematics.legendary.paladin.PaladinPower());
        // the Soul Great Sword, his own: his spin and his smash
        com.groid.cinematics.weapon.Weapons.register(new ResourceLocation("legendary_monsters", "soul_great_sword"),
                new com.groid.cinematics.legendary.paladin.SoulGreatSwordArt());
        // the Knight's Sword, the old Paladin's blade: his old combo, and the stab
        com.groid.cinematics.weapon.Weapons.register(new ResourceLocation("legendary_monsters", "knights_sword"),
                new com.groid.cinematics.legendary.paladin.KnightSwordArt());
        com.groid.cinematics.legendary.host.BeastHost.init(modBus);
        com.groid.cinematics.legendary.host.CharredHost.init(modBus);
        if (System.getProperty("groidcine.debug") != null) net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(ObliteratorCommands.class);
        CineCommand.branch(ObliteratorCommands::register);
        CineCommand.branch(com.groid.cinematics.legendary.paladin.PaladinCommands::register);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> client(modBus));
    }

    private static void client(IEventBus modBus) {
        // a fresh world each run (delete run/saves/obliterator_end first): the End, the real Space Station placed in it
        if (com.groid.cinematics.client.dev.AutoShot.mode().startsWith("obliterator")) com.groid.cinematics.client.dev.AutoShot.world = "obliterator_end";
        if (com.groid.cinematics.client.dev.AutoShot.mode().startsWith("paladin")) {
            com.groid.cinematics.client.dev.AutoShot.otherPlan = com.groid.cinematics.legendary.paladin.client.PaladinShots::plan;
            // a fresh superflat each run (delete run/saves/paladin_arena first): his real boss room placed in it
            com.groid.cinematics.client.dev.AutoShot.world = "paladin_arena";
            com.groid.cinematics.client.dev.AutoShot.flat = true;
        }
        // the Soul Great Sword in its two states (the mod's own model; the Omen's red and lit), at the mod's own size in a player's hands
        com.groid.cinematics.weapon.client.WeaponModels.json(new ResourceLocation("legendary_monsters", "soul_great_sword"),
                com.groid.cinematics.GroidCinematics.id("item/weapon/soul_great_sword"), com.groid.cinematics.GroidCinematics.id("item/weapon/soul_great_sword_omen"));
        com.groid.cinematics.weapon.client.WeaponHud.marks("legendary_monsters:soul_great_sword#0", "minecraft:soul_lantern", "minecraft:anvil");
        com.groid.cinematics.weapon.client.WeaponHud.marks("legendary_monsters:soul_great_sword#1", "minecraft:redstone_torch", "minecraft:arrow");
        com.groid.cinematics.weapon.client.WeaponHud.marks("legendary_monsters:knights_sword#0", "minecraft:iron_sword", "minecraft:iron_chain");
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.legendary.paladin.client.PaladinClientEvents.class);
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            // enqueued: runs after the mod's own setup has registered its renderer, so ours replaces it
            var type = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("legendary_monsters", "the_obliterator"));
            if (type != null) net.minecraft.client.renderer.entity.EntityRenderers.register((net.minecraft.world.entity.EntityType<net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.TheObliterator.TheObliteratorEntity>) type,
                    com.groid.cinematics.legendary.obliterator.client.ObliteratorCineRenderer::new);
            ClientScenes.register(ObliteratorBeats.WAKE, () -> new ObliteratorWakeScript(true));
            ClientScenes.register(ObliteratorBeats.WAKE_SHORT, () -> new ObliteratorWakeScript(false));
            ClientScenes.register(ObliteratorBeats.PHASE2, () -> new ObliteratorPhaseScript(true));
            ClientScenes.register(ObliteratorBeats.PHASE3, () -> new ObliteratorPhaseScript(false));
            ClientScenes.register(ObliteratorBeats.DEATH, ObliteratorDeathScript::new);
            ClientScenes.register(ObliteratorBeats.FREED, ObliteratorFreedScript::new);
            CullingCompat.protect(new ResourceLocation("legendary_monsters", "the_obliterator"));
            CullingCompat.protect(new ResourceLocation("legendary_monsters", "annihilation_pursuer"));
            var paladin = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("legendary_monsters", "posessed_paladin"));
            if (paladin != null) net.minecraft.client.renderer.entity.EntityRenderers.register((net.minecraft.world.entity.EntityType<net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.PossessedPaladin.PossessedPaladinEntity>) paladin,
                    com.groid.cinematics.legendary.paladin.client.PaladinCineRenderer::new);
            ClientScenes.register(com.groid.cinematics.legendary.paladin.PaladinBeats.WAKE, () -> new com.groid.cinematics.legendary.paladin.client.PaladinWakeScript(true));
            ClientScenes.register(com.groid.cinematics.legendary.paladin.PaladinBeats.WAKE_SHORT, () -> new com.groid.cinematics.legendary.paladin.client.PaladinWakeScript(false));
            ClientScenes.register(com.groid.cinematics.legendary.paladin.PaladinBeats.PHASE2, com.groid.cinematics.legendary.paladin.client.PaladinPhaseScript::new);
            ClientScenes.register(com.groid.cinematics.legendary.paladin.PaladinBeats.DEATH, com.groid.cinematics.legendary.paladin.client.PaladinDeathScript::new);
            CullingCompat.protect(new ResourceLocation("legendary_monsters", "posessed_paladin"));
        }));
    }
}
