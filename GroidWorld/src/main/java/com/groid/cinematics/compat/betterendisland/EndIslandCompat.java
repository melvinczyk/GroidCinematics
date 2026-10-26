package com.groid.cinematics.compat.betterendisland;

import com.groid.cinematics.dragon.DragonBrain;
import com.yungnickyoung.minecraft.betterendisland.world.IDragonFight;
import net.minecraftforge.fml.ModList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import org.joml.Vector3f;

/**
 * YUNG's Better End Island: its exit portal carries a bell. Rung in the fight, it brings the dragon down out of the air
 * ({@link DragonBrain#bellStruck}); rung while it sleeps, it wakes it. Its summoning ritual calls a new dragon: its waking ({@code DragonBrain.adopt}). The dragon's own fight needs nothing else from the mod: its pillars
 * (of every height, caged or broken) are read through the game's spike list, which Better End Island fills.
 */
public final class EndIslandCompat {
    private static final Vector3f TOLL = new Vector3f(0.95F, 0.85F, 0.55F);

    private EndIslandCompat() {}

    public static boolean loaded() {
        return ModList.get().isLoaded("betterendisland");
    }

    /** Starts the mod's own summoning ritual (the crystals around the podium, the pillars rising, the dragon called): for testing. */
    public static boolean summon(ServerLevel level) {
        if (!(level.getDragonFight() instanceof IDragonFight f)) return false;
        f.betterendisland$initialRespawn();
        return true;
    }

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(EndIslandCompat::onUse);
    }

    private static void onUse(PlayerInteractEvent.RightClickBlock e) {
        if (!(e.getLevel() instanceof ServerLevel level) || level.dimension() != Level.END) return;
        BlockPos pos = e.getPos();
        if (!level.getBlockState(pos).is(Blocks.BELL)) return;
        for (DragonBrain b : DragonBrain.in(level)) {
            if (b.home().distanceTo(pos.getCenter()) > 24) continue;
            if (!b.bellStruck(e.getEntity())) continue;
            level.playSound(null, pos, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 6F, 0.5F);
            DustParticleOptions dust = new DustParticleOptions(TOLL, 2F);
            for (int r = 2; r <= 30; r += 4) {
                int n = r * 5;
                for (int i = 0; i < n; i++) {
                    double a = i * Math.PI * 2 / n;
                    level.sendParticles(dust, pos.getX() + 0.5 + Math.cos(a) * r, pos.getY() + 0.5, pos.getZ() + 0.5 + Math.sin(a) * r, 1, 0, 0.3, 0, 0);
                }
            }
        }
    }
}
