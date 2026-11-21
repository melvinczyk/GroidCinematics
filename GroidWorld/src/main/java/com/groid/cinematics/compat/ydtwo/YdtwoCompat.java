package com.groid.cinematics.compat.ydtwo;

import com.groid.cine.client.ClientScenes;
import com.groid.cine.client.CullingCompat;
import com.groid.cinematics.compat.ydtwo.twisted.TwistedBeats;
import com.groid.cinematics.compat.ydtwo.twisted.TwistedCommands;
import com.groid.cinematics.compat.ydtwo.twisted.TwistedDirector;
import com.groid.cinematics.compat.ydtwo.twisted.TwistedFight;
import com.groid.cinematics.core.command.CineCommand;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Yazz's Dungeons: The Sequel (only loaded with it installed). The Twisted Warden's armor and its moves; the Twisted Warden itself (its intro scene and its fight). */
public final class YdtwoCompat {
    private YdtwoCompat() {}

    public static void init() {
        com.groid.cinematics.gear.armor.power.Powers.register("twisted", new TwistedPower());
        MinecraftForge.EVENT_BUS.register(TwistedDirector.class);
        MinecraftForge.EVENT_BUS.register(TwistedFight.class);
        // its own moves (spin, swipe, sonic ring, sonic shot) are written numbers on its own damage type; ours (TwistedFight) are mob attacks from its attack
        net.minecraft.resources.ResourceKey<net.minecraft.world.damagesource.DamageType> own = net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.DAMAGE_TYPE, new ResourceLocation("ydtwo", "twisted_warden_attack"));
        com.groid.cinematics.boss.BossScale.Moves moves = com.groid.cinematics.boss.BossScale.table(15F, 0.01875F, 41.67F, 0F, 22.5F, 0F, 30F, 0F, 5F, 0.025F);
        com.groid.cinematics.boss.BossScale.register("ydtwo:twisted_warden", 0F, (s, b, v, r) -> s.is(own) ? moves.share(s, b, v, r) : Float.NaN);
        CineCommand.branch(TwistedCommands::register);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> YdtwoCompat::client);
    }

    private static void client() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            ClientScenes.register(TwistedBeats.WAKE, com.groid.cinematics.compat.ydtwo.twisted.client.TwistedScript::new);
            CullingCompat.protect(new ResourceLocation("ydtwo", "twisted_warden"));
        }));
    }
}
