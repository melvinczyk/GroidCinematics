package com.groid.cinematics;

import com.groid.cinematics.net.CineNetwork;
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
        com.groid.cinematics.lore.helvar.army.HostEntities.init(bus);
        com.groid.cinematics.lore.helvar.Brand.init(bus);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.Brand.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.bark.BarkDirector.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.LoreEvents.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.SanctumWatcher.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.Bearers.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.LoreCommand.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.army.HostDirector.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.army.Abilities.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.army.Aggro.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.army.SoulBlows.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.army.NoGrief.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.army.DeathTrace.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.RogueSummon.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.army.SoulRiders.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.Elite.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.clone.Ledger.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.army.Tithe.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.army.Fetching.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.wisp.Wisps.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.wisp.WispReactions.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.wisp.WispFights.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.wisp.WispWounds.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.wisp.WispSave.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.wisp.WispCare.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.wisp.WispMoods.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.wisp.WispJunk.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.wisp.WispDirector.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.army.Claims.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.eye.Regard.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.eye.Eye.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.eye.Dawn.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.eye.Herald.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.lore.helvar.eye.KingStirs.class);
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> {
            bus.addListener(com.groid.cinematics.client.LoreTooltips::registerReload);
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.client.LoreQuotes.class);
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(com.groid.cinematics.client.LoreTooltips::onTooltip);
        });
        if (ModList.get().isLoaded("cataclysm")) com.groid.cinematics.cataclysm.CataclysmCompat.init(bus);
        if (ModList.get().isLoaded("eeeabsmobs")) com.groid.cinematics.eeeab.EeeabCompat.init(bus);
        if (ModList.get().isLoaded("alexscaves")) com.groid.cinematics.alexscaves.AlexCavesCompat.init(bus);
        if (ModList.get().isLoaded("legendary_monsters")) com.groid.cinematics.legendary.LegendaryCompat.init(bus);
        if (ModList.get().isLoaded("roaring")) com.groid.cinematics.roaring.RoaringCompat.init(bus);
        if (ModList.get().isLoaded("netherman")) com.groid.cinematics.azazel.AzazelCompat.init(bus);
        if (ModList.get().isLoaded("hadean_breathe")) com.groid.cinematics.hadean.HadeanCompat.init(bus);
        if (ModList.get().isLoaded("dungeonnowloading")) com.groid.cinematics.dnl.DnlCompat.init(bus);
        if (ModList.get().isLoaded("block_factorys_bosses")) com.groid.cinematics.bfb.BfbCompat.init(bus);
        if (ModList.get().isLoaded("simplyswords")) com.groid.cinematics.simplyswords.SimplySwordsCompat.init();
        if (ModList.get().isLoaded("geckolib")) com.groid.cinematics.geckolib.host.HostMobs.init(bus);
        if (ModList.get().isLoaded("geckolib")) com.groid.cinematics.armor.GroidArmors.init(bus);
        if (ModList.get().isLoaded("mutantmonsters")) com.groid.cinematics.mutantmonsters.MutantCompat.init(bus);
        if (ModList.get().isLoaded("mutantmore") && ModList.get().isLoaded("geckolib")) com.groid.cinematics.mutantmore.MutantMoreCompat.init(bus);
        // the boss weapons (each registered by its boss's compat above); their moves run on the armor powers' beats (GroidArmors.init)
        if (ModList.get().isLoaded("geckolib") && com.groid.cinematics.weapon.Weapons.any()) {
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(com.groid.cinematics.weapon.Weapons.class);
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> com.groid.cinematics.weapon.client.WeaponClient.init(bus));
        }
    }

    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(CineNetwork::register);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
