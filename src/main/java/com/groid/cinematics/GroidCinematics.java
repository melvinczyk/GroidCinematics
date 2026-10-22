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
 * Groid Cinematics: boss cutscenes for the Groid Pack, filmed the way Papon's are. The server decides when a scene runs
 * (a boss summoned, a phase changing, a death) and holds the boss still through it; every player near enough is sent the
 * scene's key and start time once, and their client works out each camera shot, effect and line from that clock.
 * <p>
 * Each boss mod is optional: its scenes live under {@code com.groid.cinematics.<mod>} and are only class-loaded when the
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
        com.groid.cinematics.helvar.army.HostEntities.init(bus);
        com.groid.cinematics.helvar.Brand.init(bus);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.helvar.Brand.class);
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
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.client.LoreQuotes.class);
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(com.groid.cinematics.lore.client.LoreTooltips::onTooltip);
        });
        com.groid.cinematics.dragon.GroidDragon.init(bus);
        if (ModList.get().isLoaded("betterendisland")) com.groid.cinematics.compat.betterendisland.EndIslandCompat.init();
        if (ModList.get().isLoaded("cataclysm")) com.groid.cinematics.compat.cataclysm.CataclysmCompat.init(bus);
        if (ModList.get().isLoaded("eeeabsmobs")) com.groid.cinematics.compat.eeeab.EeeabCompat.init(bus);
        if (ModList.get().isLoaded("alexscaves")) com.groid.cinematics.compat.alexscaves.AlexCavesCompat.init(bus);
        if (ModList.get().isLoaded("ydtwo")) com.groid.cinematics.compat.ydtwo.YdtwoCompat.init();
        if (ModList.get().isLoaded("benstitans")) com.groid.cinematics.compat.benstitans.BenstitansCompat.init();
        if (ModList.get().isLoaded("legendary_monsters")) com.groid.cinematics.compat.legendary.LegendaryCompat.init(bus);
        if (ModList.get().isLoaded("roaring")) com.groid.cinematics.compat.roaring.RoaringCompat.init(bus);
        if (ModList.get().isLoaded("netherman")) com.groid.cinematics.compat.azazel.AzazelCompat.init(bus);
        if (ModList.get().isLoaded("hadean_breathe")) com.groid.cinematics.compat.hadean.HadeanCompat.init(bus);
        if (ModList.get().isLoaded("dungeonnowloading")) com.groid.cinematics.compat.dnl.DnlCompat.init(bus);
        if (ModList.get().isLoaded("block_factorys_bosses")) com.groid.cinematics.compat.bfb.BfbCompat.init(bus);
        if (ModList.get().isLoaded("simplyswords")) com.groid.cinematics.compat.simplyswords.SimplySwordsCompat.init();
        if (ModList.get().isLoaded("geckolib")) com.groid.cinematics.helvar.host.HostMobs.init(bus);
        if (ModList.get().isLoaded("geckolib")) com.groid.cinematics.openhand.HandMobs.init(bus);
        if (ModList.get().isLoaded("illageandspillage")) com.groid.cinematics.compat.illage.IllageCompat.init(bus);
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
    }

    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(CineNetwork::register);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
