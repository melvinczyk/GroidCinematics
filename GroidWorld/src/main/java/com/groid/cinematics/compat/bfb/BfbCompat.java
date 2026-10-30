package com.groid.cinematics.compat.bfb;

import com.groid.cinematics.compat.bfb.helvar.HelvarCommands;
import com.groid.cinematics.compat.bfb.helvar.HelvarDirector;
import com.groid.cinematics.core.command.CineCommand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;

/** Block Factory's Bosses (only loaded with it installed). Helvar, the Underworld Knight; the Sandworm's and the Infernal Dragon's armor. */
public final class BfbCompat {
    private BfbCompat() {}

    public static void init(IEventBus modBus) {
        MinecraftForge.EVENT_BUS.register(HelvarDirector.class);
        // the Underworld Knight's sword waves are a written number; his blows are his attack, ours (HelvarAttacks) are mob attacks from it
        com.groid.cinematics.boss.BossScale.register("block_factorys_bosses:underworld_knight", 0F, (s, b, v, r) ->
                s.getDirectEntity() instanceof net.unusual.block_factorys_bosses.entity.projectile.SwordWaveEntity ? 0F : Float.NaN);
        com.groid.cinematics.gear.armor.power.Powers.register("helvar", new com.groid.cinematics.compat.bfb.helvar.HelvarPower());
        // Sirok's head and Ashlord's armor (both looks share the dragon's power)
        com.groid.cinematics.gear.armor.power.Powers.register("sandworm", new SandwormPower());
        com.groid.cinematics.gear.armor.power.Powers.register("dragon", new DragonPower());
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.bfb.helvar.HelvarFight.class);
        // his own sword, as he drops it: his moves, in steel and in souls
        com.groid.cinematics.gear.weapon.Weapons.register(new net.minecraft.resources.ResourceLocation("block_factorys_bosses", "knight_sword"),
                new com.groid.cinematics.compat.bfb.helvar.HelvarSwordArt());
        CineCommand.branch(HelvarCommands::register);
        com.groid.cinematics.core.command.BossReset.register("helvar", HelvarDirector::resetAll, net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity.class, HelvarDirector::reset);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> BfbClient.init(modBus));
    }
}
