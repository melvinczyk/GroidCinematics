package com.groid.cinematics.openhand.paimon;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.azazel.AzazelLedger;
import com.groid.cinematics.openhand.paimon.wop.PaimonContent;
import com.groid.cinematics.openhand.paimon.wop.WopBoot;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The True Paimon and Azazel's door (docs/PAIMON.md). Saved in the ledger ({@link AzazelLedger}) as {@link #ASH}:
 * <ul>
 * <li><b>Standing</b> (no flag): he holds the Nether Mansion. A player who has felled every Apex comes to its door and finds him there instead of the way in
 *     ({@code MansionSeal} asks {@link #open}; he is raised before the door by {@link #holdDoor}).</li>
 * <li><b>Ash</b> ({@code paimon_ash}): he has been broken. The door is open to those the Apex rule lets in.</li>
 * <li><b>Reborn</b>: a Calling completed at full strength ({@link #echo}) feeds the ash, and he stands again at the Mansion: the flag is cleared and the door is shut
 *     until he is broken again. Once the Divine Chariot has fallen there is no mind left to guard: the door stays open and he is no longer reborn.</li>
 * </ul>
 * Without GeckoLib there is no Paimon and the door is only the Apex rule.
 */
public final class PaimonGate {
    public static final String ASH = "paimon_ash";

    private PaimonGate() {}

    static net.minecraft.sounds.SoundEvent sfx(String name) {
        return net.minecraft.sounds.SoundEvent.createVariableRangeEvent(GroidCinematics.id("paimon." + name));
    }

    public static boolean exists() {
        return WopBoot.active && CineConfig.PAIMON.get();
    }

    /** May someone the Apex rule lets in pass the Mansion's door? */
    public static boolean open(MinecraftServer server) {
        return !exists() || AzazelLedger.has(server, ASH) || AzazelLedger.has(server, AzazelLedger.CHARIOT_DEAD);
    }

    /** On a Paimon raised in a Chariot's place: what was called and where (its entity type, x, y, z), so it can come once he is ash. */
    static final String CALLED = "GroidChariotCalled";

    /** The True Paimon is broken: ash, and the door opens. If he stood in a Chariot's place, the Chariot comes now, with its Descent. */
    public static void ashed(MinecraftServer server, PaimonEntity p) {
        AzazelLedger.set(server, ASH);
        if (p.level() instanceof ServerLevel level) chariotComes(level, p);
        for (ServerPlayer pl : server.getPlayerList().getPlayers())
            if (pl.level() == p.level() && pl.distanceToSqr(p) < 96 * 96)
                pl.displayClientMessage(Component.translatable("msg.groidcinematics.paimon.ash").withStyle(net.minecraft.ChatFormatting.GOLD), true);
        GroidCinematics.LOG.info("[cine] the True Paimon is ash; the Mansion's door is open");
    }

    /** A full-strength Calling: its power goes to the ash, and the True Paimon is reborn (nothing once the Chariot has fallen). */
    public static void reborn(MinecraftServer server) {
        if (!AzazelLedger.has(server, ASH) || AzazelLedger.has(server, AzazelLedger.CHARIOT_DEAD)) return;
        AzazelLedger.clear(server, ASH);
        ServerLevel nether = server.getLevel(Level.NETHER);
        for (ServerPlayer pl : server.getPlayerList().getPlayers()) {
            pl.displayClientMessage(Component.translatable("msg.groidcinematics.paimon.reborn").withStyle(net.minecraft.ChatFormatting.DARK_RED), true);
            if (pl.level() == nether) pl.playNotifySound(sfx("rebirth"), SoundSource.HOSTILE, 1F, 0.6F);
        }
        GroidCinematics.LOG.info("[cine] a Calling at full strength: the True Paimon is reborn; the Mansion's door is shut");
    }

    /**
     * A player the Apex rule lets in is at the Mansion's door and Paimon stands: he is raised before it (if none of him is already within 96), between the door and
     * the player. Called by {@code MansionSeal} when it turns them away.
     */
    public static void holdDoor(ServerPlayer player, BlockPos door) {
        if (!exists()) return;
        ServerLevel level = player.serverLevel();
        if (!level.getEntitiesOfClass(PaimonEntity.class, new AABB(door).inflate(96), PaimonEntity::isTruePaimon).isEmpty()) return;
        Vec3 d = player.position().subtract(Vec3.atBottomCenterOf(door)).multiply(1, 0, 1);
        Vec3 at = d.lengthSqr() < 1 ? player.position() : Vec3.atBottomCenterOf(door).add(d.normalize().scale(Math.min(5, d.length() * 0.5)));
        PaimonEntity p = raise(level, new Vec3(at.x, player.getY(), at.z), true);
        if (p != null) PaimonScenes.door(level, p);
    }

    /**
     * A Divine Chariot is coming into the world (the Blackstone Socle's rite, an egg, a command) while the True Paimon stands: he answers instead, risen where
     * it would have been with his Door (unless one of him is already within 96), and the Chariot is not let in. True if so (the caller cancels its joining).
     */
    public static boolean summonedInstead(net.minecraft.world.entity.Entity chariot) {
        if (!exists() || !(chariot.level() instanceof ServerLevel level) || open(level.getServer())) return false;
        Vec3 at = chariot.position();
        if (level.getEntitiesOfClass(PaimonEntity.class, new AABB(BlockPos.containing(at)).inflate(96), PaimonEntity::isTruePaimon).isEmpty()) {
            // after this join is cancelled: an entity cannot be added from inside another's joining
            String type = net.minecraft.world.entity.EntityType.getKey(chariot.getType()).toString();
            level.getServer().execute(() -> {
                PaimonEntity p = raise(level, at, true);
                if (p == null) return;
                net.minecraft.nbt.CompoundTag called = new net.minecraft.nbt.CompoundTag();
                called.putString("type", type);
                called.putDouble("x", at.x);
                called.putDouble("y", at.y);
                called.putDouble("z", at.z);
                p.getPersistentData().put(CALLED, called);
                PaimonScenes.door(level, p);
            });
        }
        GroidCinematics.LOG.info("[cine] a Chariot was called while Paimon stands: he answers instead");
        return true;
    }

    /** The Chariot he stood in place of is let into the world where it was called (its Descent catches it there, {@code AzazelDirector.onJoin}). */
    private static void chariotComes(ServerLevel level, PaimonEntity p) {
        if (!p.getPersistentData().contains(CALLED)) return;
        net.minecraft.nbt.CompoundTag called = p.getPersistentData().getCompound(CALLED);
        p.getPersistentData().remove(CALLED);
        var type = net.minecraft.world.entity.EntityType.byString(called.getString("type")).orElse(null);
        net.minecraft.world.entity.Entity chariot = type == null ? null : type.create(level);
        if (chariot == null) return;
        chariot.moveTo(called.getDouble("x"), called.getDouble("y"), called.getDouble("z"), p.getYRot(), 0);
        if (chariot instanceof net.minecraft.world.entity.Mob m)
            m.finalizeSpawn(level, level.getCurrentDifficultyAt(chariot.blockPosition()), MobSpawnType.EVENT, null, null);
        level.addFreshEntity(chariot);
        GroidCinematics.LOG.info("[cine] Paimon is ash: the Chariot he stood for comes at {}", chariot.blockPosition());
    }

    /** Raises a Paimon (True or an Echo) out of ash at a point, in the world, and returns it. */
    public static PaimonEntity raise(ServerLevel level, Vec3 at, boolean isTrue) {
        if (!exists()) return null;
        PaimonEntity p = (isTrue ? PaimonContent.paimon() : PaimonContent.paimonEcho()).create(level);
        if (p == null) return null;
        p.moveTo(at.x, at.y, at.z, level.random.nextFloat() * 360, 0);
        p.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(at)), MobSpawnType.EVENT, null, null);
        if (isTrue) p.makeTrue();
        level.addFreshEntity(p);
        level.playSound(null, BlockPos.containing(at), sfx("summon"), SoundSource.HOSTILE, 3F, 0.8F);
        return p;
    }

    /** What the Calling raises when its rite completes at full strength: an Echo of Paimon in the Hierophant's place, and the True Paimon is reborn. */
    public static PaimonEntity echo(ServerLevel level, Vec3 at) {
        PaimonEntity p = raise(level, at, false);
        if (p != null) {
            reborn(level.getServer());
            PaimonScenes.rebirth(level, p);
        }
        return p;
    }
}
