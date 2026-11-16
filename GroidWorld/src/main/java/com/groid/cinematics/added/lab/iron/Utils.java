package com.groid.cinematics.added.lab.iron;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** GROID: the few of Iron's utilities the lab's code calls, written again. */
public final class Utils {
    public static final RandomSource random = RandomSource.createThreadSafe();

    private Utils() {}

    public static Vec3 getRandomVec(double scale) {
        return new Vec3(random.nextGaussian() * scale, random.nextGaussian() * scale, random.nextGaussian() * scale);
    }

    public static Vec3 getRandomVec(float scale) { return getRandomVec((double) scale); }

    public static Vec3 getRandomVec3(double scale) { return getRandomVec(scale); }

    public static double getRandomScaled(double scale) { return (random.nextDouble() * 2 - 1) * scale; }

    public static String stringTruncation(double d, int places) { return String.format(java.util.Locale.ROOT, "%." + places + "f", d); }

    public static boolean hasLineOfSight(Level level, Vec3 start, Vec3 end, boolean checkForShields) {
        return level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null)).getType() == HitResult.Type.MISS;
    }

    public static Vec3 slerp(double t, Vec3 a, Vec3 b) {
        Vec3 na = a.normalize(), nb = b.normalize();
        double dot = Math.max(-1, Math.min(1, na.dot(nb)));
        double theta = Math.acos(dot) * t;
        Vec3 rel = nb.subtract(na.scale(dot));
        if (rel.lengthSqr() < 1e-8) return na;
        rel = rel.normalize();
        return na.scale(Math.cos(theta)).add(rel.scale(Math.sin(theta)));
    }

    public static BlockHitResult raycastForBlock(Level level, Vec3 start, Vec3 end, ClipContext.Fluid fluid) {
        return level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, fluid, null));
    }

    /** The ground's height near {pos}: the first collider within {maxSteps} blocks below or above, else pos.y. */
    public static float findRelativeGroundLevel(Level level, Vec3 pos, int maxSteps) {
        BlockPos.MutableBlockPos p = BlockPos.containing(pos).mutable();
        if (level.getBlockState(p).isAir() || !level.getBlockState(p).isCollisionShapeFullBlock(level, p)) {
            for (int i = 0; i < maxSteps; i++) {
                p.move(0, -1, 0);
                if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty()) return p.getY() + (float) level.getBlockState(p).getCollisionShape(level, p).max(net.minecraft.core.Direction.Axis.Y);
            }
            return (float) pos.y;
        }
        for (int i = 0; i < maxSteps; i++) {
            p.move(0, 1, 0);
            if (level.getBlockState(p).getCollisionShape(level, p).isEmpty()) return p.getY();
        }
        return (float) pos.y;
    }

    public static float findRelativeGroundLevel(Level level, Vec3 pos, double maxSteps) { return findRelativeGroundLevel(level, pos, (int) maxSteps); }

    static boolean unused(Entity e) { return false; }
}
