package com.groid.cinematics.compat.benstitans;

import com.groid.cinematics.core.command.CineCommand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.DistExecutor;

/** Ben's Titans (only loaded with it installed): Dagonzilla, the Mythic Titan of the deep ocean. */
public final class BenstitansCompat {
    private BenstitansCompat() {}

    public static void init() {
        MinecraftForge.EVENT_BUS.register(DagonBoss.class);
        MinecraftForge.EVENT_BUS.register(DagonAttacks.class);
        com.groid.cinematics.boss.BossScale.listed("benstitans:dagonzilla");   // its titan stomps scale themselves (Titans)
        // Evolved's grab (5 a tick, 60), slam (60), beam (30, struck again as our titan_beam while it fires) and pulses (5, 10) are written numbers;
        // its scratches and tail are its attack damage. Our pillars scale themselves (DagonAttacks.hit).
        com.groid.cinematics.boss.BossScale.Moves moves = com.groid.cinematics.boss.BossScale.table(5F, 0F, 10F, 0F, 30F, 0F, 60F, 0F);
        com.groid.cinematics.boss.BossScale.register("benstitans:dagonzillaevolved", 0F, (s, b, v, r) ->
                s.is(net.minecraft.world.damagesource.DamageTypes.MOB_ATTACK) || s.is(DagonAttacks.BEAM) ? moves.share(s, b, v, r) : Float.NaN);
        DagonBoss.registerTitan();
        MinecraftForge.EVENT_BUS.register(DagonSpawner.class);
        CineCommand.branch(DagonCommands::register);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            MinecraftForge.EVENT_BUS.register(com.groid.cinematics.compat.benstitans.client.DagonRender.class);
            com.groid.cinematics.compat.benstitans.client.DagonBolts.register();
        });
    }
}
