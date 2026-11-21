package com.groid.cinematics.added.m3h;

import com.groid.cinematics.added.beast.BeastBody;
import com.groid.cinematics.added.beast.BeastDamage;
import com.groid.cinematics.added.beast.BeastKit;
import com.groid.cinematics.added.mhef.BlockProp;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID 0.259: the helpers every beast's moves class needs (they were private copies in BariothMoves): authored seconds to ticks, facing, the real
 * ground under a point, flung chunks of it ({@link BlockProp#debris}), a burst of them, a hurt in a radius, the thud of a heavy blow. New beasts use
 * these instead of copying BariothMoves.
 */
public final class M3hFx {
    private M3hFx() {}

    /** Authored seconds to game ticks (moves play at the M3H tempo). */
    public static int at(double secs) {
        return Math.max(1, (int) Math.round(secs * 20 / M3hCombat.TEMPO));
    }

    public static Vec3 toTarget(Mob mob) {
        LivingEntity t = mob.getTarget();
        return t == null ? BeastBody.forward(mob) : new Vec3(t.getX() - mob.getX(), 0, t.getZ() - mob.getZ()).normalize();
    }

    public static void faceDir(Mob mob, Vec3 d) {
        float yaw = (float) (Math.atan2(d.z, d.x) * 180 / Math.PI) - 90F;
        mob.setYRot(yaw);
        mob.yBodyRot = yaw;
        mob.yHeadRot = yaw;
    }

    public static Vec3 turned(Vec3 d, double deg) {
        double a = Math.toRadians(deg), c = Math.cos(a), s = Math.sin(a);
        return new Vec3(d.x * c - d.z * s, 0, d.x * s + d.z * c);
    }

    public static BlockPos ground(ServerLevel level, double x, double y, double z) {
        BlockPos.MutableBlockPos p = BlockPos.containing(x, y + 2, z).mutable();
        for (int i = 0; i < 7; i++, p.move(0, -1, 0)) {
            BlockState s = level.getBlockState(p);
            if (!s.isAir() && s.isSolidRender(level, p) && !s.hasBlockEntity()) return p.immutable();
        }
        return null;
    }

    /** A chunk of the real ground at (x, z) flung with {@code vel}. */
    public static void fling(ServerLevel level, Mob mob, double x, double z, Vec3 vel, float size) {
        BlockPos g = ground(level, x, mob.getY(), z);
        if (g == null) return;
        BlockProp.debris(level, mob, level.getBlockState(g), new Vec3(x, g.getY() + 1.05, z), vel, size);
    }

    public static void burst(ServerLevel level, Mob mob, Vec3 c, int n, double r0, double r1, double up) {
        for (int i = 0; i < n; i++) {
            double a = (i + level.random.nextDouble() * 0.6) * Math.PI * 2 / n, r = r0 + level.random.nextDouble() * (r1 - r0);
            Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a)).scale(0.12 + level.random.nextDouble() * 0.22);
            fling(level, mob, c.x + Math.cos(a) * r, c.z + Math.sin(a) * r, out.add(0, up + level.random.nextDouble() * 0.35, 0), 0.5F + level.random.nextFloat() * 0.45F);
        }
    }

    public static void hurtNear(ServerLevel level, Mob mob, Vec3 c, double r, BeastDamage.Move m, double knock, double up) {
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(c, c).inflate(r, 2.0, r), q -> q.isAlive() && !q.isSpectator())) {
            if (BeastDamage.hurtDirect(p, level.damageSources().mobAttack(mob), mob, m) && (knock > 0 || up > 0)) {
                Vec3 out = new Vec3(p.getX() - c.x, 0, p.getZ() - c.z).normalize();
                p.setDeltaMovement(out.x * knock, up, out.z * knock);
                p.hurtMarked = true;
            }
        }
    }

    public static void thud(ServerLevel level, Vec3 c, float mag) {
        com.groid.cinematics.added.kotm.fx.KotmFx.shake(level, c, 28F, mag, 8);
        level.playSound(null, BlockPos.containing(c), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
        level.playSound(null, BlockPos.containing(c), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.4F, 0.6F);
    }

}
