package com.groid.cinematics.compat.alexscaves.tremorzilla;

import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * The summoning: a Tremorzilla egg set down by a player wakes the boss itself. The egg shakes and cracks for a few seconds, the
 * ground trembling around it, then bursts, and a grown Tremorzilla is there (facing whoever set it down), crowned by
 * {@link TremorBoss}: the land rise scene (the sea scene if it was set in deep water). Alex's Caves' own hatching (in a nuclear
 * blast, into a baby) is not reached: the egg is gone by then.
 */
public final class TremorEgg {
    private static final ResourceLocation EGG = new ResourceLocation("alexscaves", "tremorzilla_egg");
    /** From the egg set down to the boss there, in ticks. */
    private static final int HATCH = 80;

    private record Pending(ServerLevel level, BlockPos pos, long at, float yaw) {}

    private static final List<Pending> PENDING = new ArrayList<>();

    private TremorEgg() {}

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Player p)) return;
        if (!EGG.equals(ForgeRegistries.BLOCKS.getKey(event.getPlacedBlock().getBlock()))) return;
        // it faces whoever set it down
        float yaw = Mth.wrapDegrees(p.getYRot() + 180F);
        PENDING.add(new Pending(level, event.getPos().immutable(), level.getGameTime(), yaw));
        level.playSound(null, event.getPos(), TremorBoss.sound("tremorzilla_roar"), SoundSource.HOSTILE, 3F, 1.8F);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || PENDING.isEmpty()) return;
        for (Iterator<Pending> it = PENDING.iterator(); it.hasNext(); ) {
            Pending e = it.next();
            BlockState state = e.level.getBlockState(e.pos);
            if (!EGG.equals(ForgeRegistries.BLOCKS.getKey(state.getBlock()))) {
                // broken or taken back before it hatched
                it.remove();
                continue;
            }
            int t = (int) (e.level.getGameTime() - e.at);
            double x = e.pos.getX() + 0.5, y = e.pos.getY() + 0.5, z = e.pos.getZ() + 0.5;
            float k = Math.min(1F, t / (float) HATCH);
            // it shakes, harder and faster: cracks, the green coming through, the ground trembling
            if (t % Math.max(4, 20 - Math.round(16 * k)) == 0) {
                e.level.playSound(null, e.pos, SoundEvents.TURTLE_EGG_CRACK, SoundSource.BLOCKS, 1.5F + k, 0.6F + 0.3F * k);
                e.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), x, y, z, 8, 0.3, 0.3, 0.3, 0.05);
            }
            if (t % 3 == 0) e.level.sendParticles(ParticleTypes.GLOW, x, y, z, 1 + Math.round(6 * k), 0.4, 0.4, 0.4, 0.02 + 0.1 * k);
            if (t % 20 == 10) e.level.playSound(null, e.pos, SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 4F, 0.5F);
            if (t < HATCH) continue;
            it.remove();
            hatch(e);
        }
    }

    private static void hatch(Pending e) {
        ServerLevel level = e.level;
        BlockState egg = level.getBlockState(e.pos);
        level.removeBlock(e.pos, false);
        double x = e.pos.getX() + 0.5, y = e.pos.getY(), z = e.pos.getZ() + 0.5;
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, egg), x, y + 0.5, z, 60, 0.5, 0.5, 0.5, 0.2);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, y + 0.5, z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.GLOW, x, y + 0.5, z, 120, 1.5, 1.5, 1.5, 0.4);
        level.playSound(null, e.pos, SoundEvents.TURTLE_EGG_HATCH, SoundSource.BLOCKS, 3F, 0.5F);
        level.playSound(null, e.pos, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 6F, 0.5F);
        TremorzillaEntity m = ACEntityRegistry.TREMORZILLA.get().create(level);
        if (m == null) return;
        m.moveTo(x, y, z, e.yaw, 0F);
        m.setYBodyRot(e.yaw);
        m.setYHeadRot(e.yaw);
        m.finalizeSpawn(level, level.getCurrentDifficultyAt(e.pos), MobSpawnType.SPAWN_EGG, null, null);
        m.setAge(0);
        // TremorBoss crowns it on its next tick and plays its rise
        level.addFreshEntity(m);
    }
}
