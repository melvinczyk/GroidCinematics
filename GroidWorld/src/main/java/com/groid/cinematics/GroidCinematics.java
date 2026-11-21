package com.groid.cinematics;

import com.groid.cinematics.core.net.CineNetwork;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Groid World (modid {@code groidcinematics}, kept from when it was Groid Cinematics: renaming it would empty every world of its items): the
 * Groid Pack's lore mod. Boss cutscenes (filmed with Cinematic Engine, {@code com.groid.cine}: the server decides when a scene runs and holds
 * the boss still through it, every viewer's client films it from the scene's clock), the Wisp, Helvar's world, boss gear and the world mechanics.
 * <p>
 * Each boss mod is optional: its scenes live under {@code com.groid.cinematics.compat.<mod>} and are only class-loaded when the
 * mod is installed.
 */
@Mod(GroidCinematics.MOD_ID)
public final class GroidCinematics {
    public static final String MOD_ID = "groidcinematics";
    public static final Logger LOG = LogUtils.getLogger();

    public GroidCinematics() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CineConfig.SPEC);
        bus.addListener(this::setup);
        // the scene engine: our voice banks (assets/groidcinematics/voice), and our own setting for how near a scene's viewers must be
        com.groid.cine.scene.VoiceBank.register(MOD_ID);
        com.groid.cine.scene.SceneManager.defaultRange(() -> CineConfig.RANGE.get());
        com.groid.cinematics.boss.SummonQuiet.init();
        com.groid.cine.scene.SceneManager.followers(com.groid.cinematics.view.BattleView::watchers);
        com.groid.cinematics.helvar.army.HostEntities.init(bus);
        com.groid.cinematics.helvar.Brand.init(bus);
        com.groid.cinematics.memory.FrozenWater.init(bus);
        com.groid.cinematics.core.command.CineCommand.branch(com.groid.cinematics.view.BattleView::devCommand);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.Brand.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.farland.FarPressure.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.bark.BarkDirector.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.LoreEvents.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.SanctumWatcher.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.Bearers.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.army.HostDirector.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.army.Abilities.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.army.Aggro.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.army.SoulBlows.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.army.NoGrief.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.army.DeathTrace.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.RogueSummon.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.army.SoulRiders.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.Elite.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.clone.Ledger.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.army.Tithe.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.army.Fetching.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.solo.SoloBoard.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.boss.BossRoster.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.boss.BossFights.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.boss.BossScale.class);
        com.groid.cinematics.boss.BossScale.listed("groidcinematics:paimon");   // his workings scale themselves (PaimonHitboxes.scaled)
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.boss.BossFix.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.boss.BossGates.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.wisp.Wisps.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.wisp.WispReactions.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.wisp.WispFights.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.wisp.WispWounds.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.wisp.WispSave.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.wisp.WispCare.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.wisp.WispMoods.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.wisp.WispJunk.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.wisp.WispDirector.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.army.Claims.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.eye.Regard.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.eye.Eye.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.eye.Dawn.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.eye.Herald.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.eye.KingStirs.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.openhand.calling.Calling.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.openhand.HandPeace.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.openhand.caravan.Caravan.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.openhand.AgeSigns.class);
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> {
            bus.addListener(com.groid.cinematics.lore.client.LoreTooltips::registerReload);
            // the Divine Chariot's fight barks are signed with his title, not a name
            com.groid.cine.client.CineSound.speakerKey("azazel", "title");
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.client.LoreQuotes.class);
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(com.groid.cinematics.lore.client.LoreTooltips::onTooltip);
        });
        com.groid.cinematics.dragon.GroidDragon.init(bus);
        com.groid.cinematics.memory.Orbs.init(bus);
        com.groid.cinematics.ecology.den.Dens.init(bus);                                                  // beast dens in the far-out lands (docs/proposals/BEAST_ECOLOGY.md)
        com.groid.cinematics.ecology.Roaming.init();                                                      // gem-fed beasts roam the far-out lands (docs/proposals/BEAST_ECOLOGY.md)
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.memory.OrbBossDrops.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.memory.MemoryEvents.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.memory.delve.DelveEvents.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.memory.delve.Bonds.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.memory.delve.Levels.class);                 // no Auto Leveling in the memory realm
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.memory.delve.SkillHold.class);              // the skill tree sleeps in a delve
        // the Void Worm's bite is a written number (its attack is never read); its shot is a projectile
        if (ModList.get().isLoaded("alexsmobs")) com.groid.cinematics.boss.BossScale.register("alexsmobs:void_worm", 0F, com.groid.cinematics.boss.BossScale.ALL);
        if (ModList.get().isLoaded("betterendisland"))com.groid.cinematics.compat.betterendisland.EndIslandCompat.init();
        com.groid.cinematics.memory.delve.dwemer.DwemerConstructs.init(bus);                              // the Dwemer Ruin's constructs (docs/delve/SETS.md)
        com.groid.cinematics.memory.delve.draugr.DraugrFoes.init(bus);                                    // the Draugr Barrow's mobs of ours
        com.groid.cinematics.memory.delve.kin.KinFoes.init(bus);                                          // the Delve's wave-3 set mobs (docs/delve/MOBS.md)
        if (ModList.get().isLoaded("cataclysm") && ModList.get().isLoaded("alexscaves")) com.groid.cinematics.added.lab.LabMod.init(bus);   // Travel Optics' lab: Zaevorath and the Confluct (tools/port_lab.py)
        com.groid.cinematics.memory.delve.VariantTypes.init(bus);                                         // Delve boss variants: their own ids (docs/delve/ENCOUNTERS.md)
        com.groid.cinematics.added.specialmobs.SpecialMobsBoot.init(bus);                               // Special Mobs' curated species, sm_* (ported, added/specialmobs; docs/delve/SPECIAL_MOBS.md)
        if (ModList.get().isLoaded("cataclysm")) com.groid.cinematics.compat.cataclysm.delve.DelveVariants.init(bus);
        if (ModList.get().isLoaded("legendary_monsters")) com.groid.cinematics.compat.legendary.delve.DelveVariants.init(bus);
        if (ModList.get().isLoaded("eeeabsmobs")) com.groid.cinematics.compat.eeeab.delve.DelveVariants.init(bus);
        if (ModList.get().isLoaded("mutantmonsters")) com.groid.cinematics.compat.mutantmonsters.delve.DelveVariants.init(bus);
        if (ModList.get().isLoaded("cataclysm")) com.groid.cinematics.compat.cataclysm.CataclysmCompat.init(bus);
        if (ModList.get().isLoaded("eeeabsmobs")) com.groid.cinematics.compat.eeeab.EeeabCompat.init(bus);
        if (ModList.get().isLoaded("alexscaves")) com.groid.cinematics.compat.alexscaves.AlexCavesCompat.init(bus);
        if (ModList.get().isLoaded("ydtwo")) com.groid.cinematics.compat.ydtwo.YdtwoCompat.init();
        if (ModList.get().isLoaded("benstitans")) com.groid.cinematics.compat.benstitans.BenstitansCompat.init();
        if (ModList.get().isLoaded("skarrier_mobs")) com.groid.cinematics.compat.skarrier.SkarrierCompat.init();
        if (ModList.get().isLoaded("travelersbackpack")) com.groid.cinematics.compat.travelers.KeepBackpack.init();
        if (ModList.get().isLoaded("legendary_monsters")) com.groid.cinematics.compat.legendary.LegendaryCompat.init(bus);
        if (ModList.get().isLoaded("roaring")) com.groid.cinematics.compat.roaring.RoaringCompat.init(bus);
        if (ModList.get().isLoaded("netherman")) com.groid.cinematics.compat.azazel.AzazelCompat.init(bus);
        if (ModList.get().isLoaded("hadean_breathe")) com.groid.cinematics.compat.hadean.HadeanCompat.init(bus);
        if (ModList.get().isLoaded("vzling")) com.groid.cinematics.compat.vzling.wraith.WraithCompat.init(bus);           // the Ancient Wraith (ported from Anka Mobs; docs/THIRD_PARTY.md)
        if (ModList.get().isLoaded("dungeonnowloading")) com.groid.cinematics.compat.dnl.DnlCompat.init(bus);
        if (ModList.get().isLoaded("block_factorys_bosses")) com.groid.cinematics.compat.bfb.BfbCompat.init(bus);
        if (ModList.get().isLoaded("simplyswords")) com.groid.cinematics.compat.simplyswords.SimplySwordsCompat.init(bus);
        if (ModList.get().isLoaded("geckolib")) com.groid.cinematics.helvar.host.HostMobs.init(bus);
        if (ModList.get().isLoaded("geckolib")) com.groid.cinematics.openhand.HandMobs.init(bus);
        if (ModList.get().isLoaded("illageandspillage")) com.groid.cinematics.compat.illage.IllageCompat.init(bus);
        if (ModList.get().isLoaded("holyhell")) com.groid.cinematics.compat.holyhell.HolyHellCompat.init(bus);
        com.groid.cinematics.added.beast.BeastLoot.init(bus);   // beast parts, element gems, calamity templates (docs/proposals/ENDGAME_REWARDS.md)
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.gear.gem.ElementGems.class);   // the element gems' auras and abilities (docs/proposals/ENDGAME_REWARDS.md section 12)
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.gear.gem.ElementGemTooltip.class);
        com.groid.cinematics.core.command.CineCommand.branch(com.groid.cinematics.gear.gem.ElementGems::command);
        com.groid.cinematics.core.command.CineCommand.branch(com.groid.cinematics.added.beast.BeastLoot::command);
        com.groid.cinematics.gear.armor.ArmorVariantRecipe.init(bus);
        com.groid.cinematics.gear.armor.ApexSwapRecipe.init(bus);
        if (ModList.get().isLoaded("geckolib")) com.groid.cinematics.gear.armor.GroidArmors.init(bus);
        if (ModList.get().isLoaded("mutantmonsters")) com.groid.cinematics.compat.mutantmonsters.MutantCompat.init(bus);
        if (ModList.get().isLoaded("mutantmore") && ModList.get().isLoaded("geckolib")) com.groid.cinematics.compat.mutantmore.MutantMoreCompat.init(bus);
        // the boss weapons (each registered by its boss's compat above); their moves run on the armor powers' beats (GroidArmors.init)
        if (ModList.get().isLoaded("geckolib") && com.groid.cinematics.gear.weapon.Weapons.any()) {
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.gear.weapon.Weapons.class);
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> com.groid.cinematics.gear.weapon.client.WeaponClient.init(bus));
        }
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> bus.addListener(com.groid.cinematics.solo.client.SoloHud::register));
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> com.groid.cinematics.vfx.client.VfxClient.init(bus));   // the effect library (docs/VFX.md)
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> bus.addListener(com.groid.cinematics.memory.client.ui.DelveHud::register));
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> bus.addListener(com.groid.cinematics.compat.legendary.obliterator.hunt.client.MarkHud::register));
        com.groid.cinematics.trophy.Trophies.init(bus);
        com.groid.cinematics.board.Boards.init(bus);
    }

    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(CineNetwork::register);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
