package com.groid.cinematics.added.slopstrocity.util;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.Nullable;

public final class MathUtil {
    private MathUtil() {
        throw new IllegalAccessError("Attempted to construct a Utility Class!");
    }

    public static double getRelativeAngleBetween(double x1, double z1, double x2, double z2) {
        return (Math.atan2(z2 - z1, x2 - x1) * 57.29577951308232 - 90.0) % 360.0;
    }

    public static double getRelativeAngleBetweenBlockPositions(BlockPos posA, BlockPos posB) {
        return MathUtil.getRelativeAngleBetween(posA.getX(), posA.getZ(), posB.getX(), posB.getZ());
    }

    public static double getRelativeAngleBetweenEntities(Entity first, Entity second) {
        return MathUtil.getRelativeAngleBetween(first.getX(), first.getZ(), second.getX(), second.getZ());
    }

    public static boolean isWithinAngleRestriction(double relAngle, double angleRestriction) {
        return relAngle <= angleRestriction / 2.0 && relAngle >= -angleRestriction / 2.0 || relAngle >= 360.0 - angleRestriction / 2.0 || relAngle <= -360.0 + angleRestriction / 2.0;
    }

    public static double getAngleBetweenEntities(Entity first, Entity second) {
        return Math.atan2(second.getZ() - first.getZ(), second.getX() - first.getX()) * 57.29577951308232 + 90.0;
    }

    public static boolean isBetween(int num, int min, int max) {
        return num >= min && num <= max;
    }

    public static boolean isBetween(double num, double min, double max) {
        return num >= min && num <= max;
    }

    public static boolean isBetween(float num, float min, float max) {
        return num >= min && num <= max;
    }

    public static boolean isBetween(long num, long min, long max) {
        return num >= min && num <= max;
    }

    public static ObjectArrayList<BlockPos> getDirectLineBetween(int startX, int startY, int startZ, int endX, int endY, int endZ) {
        ObjectArrayList bresenhamLine = new ObjectArrayList();
        int dx = endX - startX;
        int dy = endY - startY;
        int dz = endZ - startZ;
        int steps = Math.max(Math.max(Math.abs(dx), Math.abs(dy)), Math.abs(dz));
        double xIncrement = (double)dx / (double)steps;
        double yIncrement = (double)dy / (double)steps;
        double zIncrement = (double)dz / (double)steps;
        for (int i = 0; i <= steps; ++i) {
            int x = startX + (int)Math.round(xIncrement * (double)i);
            int y = startY + (int)Math.round(yIncrement * (double)i);
            int z = startZ + (int)Math.round(zIncrement * (double)i);
            bresenhamLine.add(BlockPos.containing((double)x, (double)y, (double)z));
        }
        return bresenhamLine;
    }

    public static ObjectArrayList<BlockPos> getDirectLineBetween(Vec3 start, Vec3 end) {
        return MathUtil.getDirectLineBetween((int)start.x, (int)start.y, (int)start.z, (int)end.x, (int)end.y, (int)end.z);
    }

    public static ObjectArrayList<BlockPos> getDirectLineBetween(BlockPos start, BlockPos end) {
        return MathUtil.getDirectLineBetween(start.getX(), start.getY(), start.getZ(), end.getX(), end.getY(), end.getZ());
    }

    public static Vec3 ground(Vec3 basePos, Level curLevel, boolean fullColumnCheck) {
        if (!curLevel.getBlockState(BlockPos.containing((Position)basePos)).getCollisionShape((BlockGetter)curLevel, BlockPos.containing((Position)basePos)).isEmpty() || !curLevel.getBlockState(BlockPos.containing((Position)basePos).below()).getCollisionShape((BlockGetter)curLevel, BlockPos.containing((Position)basePos)).isEmpty()) {
            return basePos;
        }
        ClipContext colliderCtx = fullColumnCheck ? new ClipContext(Vec3.atCenterOf((Vec3i)BlockPos.containing((double)basePos.x(), (double)curLevel.getMinBuildHeight(), (double)basePos.z())), Vec3.atCenterOf((Vec3i)BlockPos.containing((double)basePos.x(), (double)curLevel.getMaxBuildHeight(), (double)basePos.z())), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, (net.minecraft.world.entity.Entity)null) : new ClipContext(Vec3.atCenterOf((Vec3i)BlockPos.containing((Position)basePos)), Vec3.atCenterOf((Vec3i)BlockPos.containing((double)basePos.x(), (double)curLevel.getMinBuildHeight(), (double)basePos.z())), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, (net.minecraft.world.entity.Entity)null);
        BlockHitResult potentialHitResult = curLevel.clip(colliderCtx);
        return HitResult.Type.MISS.equals(potentialHitResult.getType()) ? basePos : potentialHitResult.getLocation();
    }

    public static double normalize(double value, double min, double max, double targetMin, double targetMax) {
        if (min == max) {
            throw new IllegalArgumentException("Input range min cannot equal max");
        }
        if (targetMin == targetMax) {
            throw new IllegalArgumentException("Target range min cannot equal max");
        }
        double normalizedValue = (value - min) / (max - min);
        return normalizedValue * (targetMax - targetMin) + targetMin;
    }

    public static double normalize(double value, double targetMin, double targetMax) {
        return MathUtil.normalize(value, Double.MIN_VALUE, Double.MAX_VALUE, targetMin, targetMax);
    }

    public static List<Entity> ringAround(Level curLevel, BlockPos centerPos, int radius, int yOffset, BlockState ringState, boolean processEntities) {
        List<Entity> foundEntities = new ObjectArrayList<>();
        for (int x = -radius; x <= radius; ++x) {
            for (int z = -radius; z <= radius; ++z) {
                BlockPos targetPos;
                BlockPos groundPos;
                if (!MathUtil.isOnCircumference(x, z, radius) || (groundPos = MathUtil.findGroundPosition(targetPos = centerPos.offset(x, yOffset, z), 6, 6, pos -> curLevel.getBlockState(pos).isCollisionShapeFullBlock((BlockGetter)curLevel, pos) && curLevel.getBlockState(pos.above()).isAir())) == null) continue;
                curLevel.setBlockAndUpdate(groundPos.above(), ringState);
                if (!processEntities) continue;
                foundEntities = curLevel.getEntitiesOfClass(Entity.class, new AABB(groundPos.above()));
            }
        }
        return foundEntities;
    }

    public static void ringAround(Level curLevel, BlockPos centerPos, int radius, int yOffset, BlockState ringState) {
        MathUtil.ringAround(curLevel, centerPos, radius, yOffset, ringState, false);
    }

    public static List<Entity> reverseRingAround(Level curLevel, BlockPos centerPos, int radius, int yOffset, BlockState selectState, boolean processEntities) {
        List<Entity> foundEntities = new ObjectArrayList<>();
        for (int x = -radius; x <= radius; ++x) {
            for (int z = -radius; z <= radius; ++z) {
                BlockPos targetPos;
                BlockPos groundPos;
                if (!MathUtil.isOnCircumference(x, z, radius) || (groundPos = MathUtil.findGroundPosition(targetPos = centerPos.offset(x, yOffset, z), 6, 6, pos -> curLevel.getBlockState(pos).isCollisionShapeFullBlock((BlockGetter)curLevel, pos) && curLevel.getBlockState(pos.above()).is(selectState.getBlock()))) == null) continue;
                curLevel.removeBlock(groundPos.above(), false);
                if (!processEntities) continue;
                foundEntities = curLevel.getEntitiesOfClass(Entity.class, new AABB(groundPos.above()));
            }
        }
        return foundEntities;
    }

    public static void reverseRingAround(Level curLevel, BlockPos centerPos, int radius, BlockState selectState, int yOffset) {
        MathUtil.reverseRingAround(curLevel, centerPos, radius, yOffset, selectState, false);
    }

    public static List<Entity> ringAround(Level curLevel, BlockPos centerPos, int radius, int yOffset, Entity owner, BiConsumer<Entity, BlockPos> action, boolean processEntities) {
        List<Entity> foundEntities = new ObjectArrayList<>();
        for (int x = -radius; x <= radius; ++x) {
            for (int z = -radius; z <= radius; ++z) {
                BlockPos targetPos;
                BlockPos groundPos;
                if (!MathUtil.isOnCircumference(x, z, radius) || (groundPos = MathUtil.findGroundPosition(targetPos = centerPos.offset(x, yOffset, z), 6, 6, pos -> curLevel.getBlockState(pos).isCollisionShapeFullBlock((BlockGetter)curLevel, pos) && curLevel.getBlockState(pos.above()).isAir())) == null) continue;
                action.accept(owner, groundPos);
                if (!processEntities) continue;
                foundEntities = curLevel.getEntitiesOfClass(Entity.class, new AABB(groundPos.above()));
            }
        }
        return foundEntities;
    }

    @Nullable
    public static BlockPos findGroundPosition(BlockPos basePos, int minYFromBasePos, int maxYFromBasePos, Predicate<BlockPos> posValidator) {
        if (posValidator.test(basePos)) {
            return basePos;
        }
        BlockPos landPos = basePos.below(minYFromBasePos);
        while (landPos.getY() < basePos.above(maxYFromBasePos).getY() && !posValidator.test(landPos)) {
            landPos = landPos.above();
        }
        return posValidator.test(landPos) ? landPos : null;
    }

    public static boolean isOnCircumference(int x, int z, int radius) {
        double euclideanDist = Math.sqrt(x * x + z * z);
        return Math.abs(euclideanDist - (double)radius) < 0.5;
    }

    public static float smoothQuad(float tick, float startFadeTick, float fadeDuration, float incrementRate) {
        float normalizedTick = (tick - startFadeTick) / fadeDuration;
        float peakValue = 1.0f;
        float result = Mth.clamp((float)(tick <= startFadeTick ? tick / 100.0f * incrementRate : peakValue * (1.0f - normalizedTick * normalizedTick)), (float)0.0f, (float)peakValue);
        return result;
    }

    public static OscillationResult oscillate(OscillationResult result, float startValue, float endValue, float delta) {
        if (result.increasing) {
            result.value += delta;
            if (result.value >= endValue) {
                result.value = endValue;
                result.increasing = false;
            }
        } else {
            result.value -= delta;
            if (result.value <= startValue) {
                result.value = startValue;
                result.increasing = true;
            }
        }
        return result;
    }

    public static class OscillationResult {
        private float value;
        private boolean increasing;

        public OscillationResult(float value, boolean increasing) {
            this.value = value;
            this.increasing = increasing;
        }

        public float getValue() {
            return this.value;
        }

        public boolean isIncreasing() {
            return this.increasing;
        }

        public boolean isDecreasing() {
            return !this.increasing;
        }
    }
}

