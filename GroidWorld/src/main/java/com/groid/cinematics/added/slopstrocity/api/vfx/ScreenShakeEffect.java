package com.groid.cinematics.added.slopstrocity.api.vfx;

import com.groid.cinematics.added.slopstrocity.network.s2c.ScreenShakePayload;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public record ScreenShakeEffect(ShakeData data) {
    private static final ConcurrentLinkedQueue<ScreenShakeEffect> SHAKES = new ConcurrentLinkedQueue();

    public ScreenShakeEffect(BlockPos originPos, double range, float magnitude, float duration, float fadeOut) {
        this(new ShakeData(originPos, range, magnitude, duration, fadeOut));
    }

    public void enqueue(Level curLevel) {
        if (curLevel == null || curLevel.isClientSide()) {
            SHAKES.add(this);
        }
        if (curLevel != null && !curLevel.isClientSide()) {
            com.groid.cinematics.added.slopstrocity.network.SlopNet.all(new ScreenShakePayload(this.data.getOriginPos(), this.data.getRange(), this.data.getMagnitude(), this.data.getDuration(), this.data.getFadeOut()));
        }
    }

    public static ConcurrentLinkedQueue<ScreenShakeEffect> getEnqueuedShakes() {
        return SHAKES;
    }

    public static class ShakeData {
        private final BlockPos originPos;
        private final double range;
        private final float magnitude;
        private float duration;
        private final float fadeOut;

        public ShakeData(BlockPos originPos, double range, float magnitude, float duration, float fadeOut) {
            this.originPos = originPos;
            this.range = range;
            this.magnitude = magnitude;
            this.duration = duration;
            this.fadeOut = fadeOut;
        }

        public BlockPos getOriginPos() {
            return this.originPos;
        }

        public double getRange() {
            return this.range;
        }

        public float getMagnitude() {
            return this.magnitude;
        }

        public float getDuration() {
            return this.duration;
        }

        public float getFadeOut() {
            return this.fadeOut;
        }

        public void setDuration(float duration) {
            this.duration = duration;
        }
    }
}

