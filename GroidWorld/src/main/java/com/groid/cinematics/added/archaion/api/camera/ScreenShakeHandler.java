package com.groid.cinematics.added.archaion.api.camera;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraftforge.client.event.ViewportEvent;

public class ScreenShakeHandler {
    public static List<Instance> shakesList = new ObjectArrayList();

    public static void shakeLocal(float intensity, int duration, float frequency) {
        shakesList.add(new Instance(intensity, duration, frequency));
    }

    public static void clientTick() {
        Iterator<Instance> iterator = shakesList.iterator();
        while (iterator.hasNext()) {
            Instance instance = iterator.next();
            if (instance.isDone()) {
                iterator.remove();
                continue;
            }
            instance.tick();
        }
    }

    public static void modifyCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        for (Instance instance : shakesList) {
            float[] offsets = instance.getOffsets(event.getPartialTick());
            event.setPitch(event.getPitch() + offsets[0]);
            event.setYaw(event.getYaw() + offsets[1]);
        }
    }

    public static class Instance {
        public float intensity;
        public float maxDuration;
        public float duration;
        public float frequency;

        public Instance(float intensity, int duration, float frequency) {
            this.intensity = intensity;
            this.maxDuration = duration;
            this.duration = duration;
            this.frequency = frequency;
        }

        public boolean isDone() {
            return this.duration <= 0.0f;
        }

        public void tick() {
            this.duration -= 1.0f;
        }

        public float[] getOffsets(double partialTicks) {
            float currentTime = this.maxDuration - this.duration + (float)partialTicks;
            float fadeOut = this.duration / this.maxDuration;
            float pitchOffset = (float)(Math.sin((double)(currentTime * this.frequency) * 0.1) * (double)this.intensity * (double)fadeOut);
            float yawOffset = (float)(Math.cos((double)(currentTime * this.frequency) * 0.1 + 0.7853981633974483) * (double)this.intensity * (double)fadeOut);
            return new float[]{pitchOffset, yawOffset};
        }
    }
}

