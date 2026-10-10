package com.groid.cinematics.lore.helvar.army;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * <b>Soul Hounds</b>, wherever they come from: the scent-hounds a Soul Rider sends ahead of itself ({@link SoulRiders#track}) and the packs of the
 * Fetching ({@link Fetching}). Found by registry name like the riders, so without GeckoLib there are no hounds. A hound is told whom to hunt
 * ({@link #FOR}, or any player), and a scent-hound has a life ({@link #UNTIL}).
 */
public final class Hounds {
    public static final String ID = "groidcinematics:soul_hound";
    public static final String TAG = "GroidHound", FOR = "GroidHoundFor", UNTIL = "GroidHoundUntil", EVENT = "GroidHoundEvent";

    private Hounds() {}

    /** Is the hound's body here (GeckoLib is loaded)? */
    public static boolean available() {
        return ForgeRegistries.ENTITY_TYPES.containsKey(new ResourceLocation(ID));
    }

    /**
     * One hound out of the ground {@code near} to {@code far} blocks from {@code p}, on open floor, hunting {@code p} (or any player, if
     * {@code only} is false). {@code life} ticks if it is a scent-hound, 0 for none. Null if no floor could be found.
     */
    public static Mob spawn(ServerLevel level, ServerPlayer p, double near, double far, long life, boolean event, boolean only) {
        var key = new ResourceLocation(ID);
        if (!ForgeRegistries.ENTITY_TYPES.containsKey(key)) return null;
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(key);
        for (int tries = 0; tries < 24; tries++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = near + level.random.nextDouble() * (far - near);
            int x = (int) Math.floor(p.getX() + Math.cos(a) * r), z = (int) Math.floor(p.getZ() + Math.sin(a) * r);
            BlockPos at = floor(level, p, x, z);
            if (at == null || !(type.create(level) instanceof Mob m)) continue;
            m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, (float) (Math.toDegrees(Math.atan2(p.getZ() - at.getZ(), p.getX() - at.getX())) - 90), 0);
            if (!level.noCollision(m)) continue;
            m.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.TRIGGERED, null, null);
            m.setPersistenceRequired();
            var tag = m.getPersistentData();
            tag.putBoolean(TAG, true);
            if (event) tag.putBoolean(EVENT, true);
            if (only) tag.putString(FOR, p.getStringUUID());
            if (life > 0) tag.putLong(UNTIL, level.getGameTime() + life);
            m.setTarget(p);
            level.addFreshEntity(m);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, m.getX(), m.getY() + 0.6, m.getZ(), 26, 0.4, 0.6, 0.4, 0.07);
            level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 0.6, m.getZ(), 14, 0.4, 0.6, 0.4, 0.1);
            level.playSound(null, at, SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 0.9F, 0.8F);
            return m;
        }
        return null;
    }

    /** Where a hound can stand near (x, z): the surface in the Overworld, any open floor within reach of the player elsewhere. */
    private static BlockPos floor(ServerLevel level, ServerPlayer p, int x, int z) {
        if (level.dimension() == Level.OVERWORLD) {
            level.getChunk(x >> 4, z >> 4);
            BlockPos s = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            return ok(level, s) ? s : null;
        }
        for (int y = p.getBlockY() + 8; y > p.getBlockY() - 12; y--) {
            BlockPos b = new BlockPos(x, y, z);
            if (ok(level, b)) return b;
        }
        return null;
    }

    private static boolean ok(ServerLevel level, BlockPos b) {
        return level.getFluidState(b.below()).isEmpty() && !level.getBlockState(b.below()).getCollisionShape(level, b.below()).isEmpty()
                && level.getBlockState(b).getCollisionShape(level, b).isEmpty() && level.getBlockState(b.above()).getCollisionShape(level, b.above()).isEmpty();
    }
}
