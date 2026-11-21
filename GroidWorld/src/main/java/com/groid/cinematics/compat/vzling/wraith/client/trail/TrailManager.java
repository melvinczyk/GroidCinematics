package com.groid.cinematics.compat.vzling.wraith.client.trail;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class TrailManager {
    private static final List<TrailManager.Instance<?>> INSTANCES = new ArrayList();

    public static <T extends Entity> void add(T entity, TrailEmitter<T> emitter) {
        INSTANCES.removeIf((instance) -> instance.entity == entity && instance.emitter.key().equals(emitter.key()));
        INSTANCES.add(new TrailManager.Instance<>(entity, emitter));
    }

    public static void tick(ClientLevel level) {
        if (level == null) {
            INSTANCES.clear();
        } else {
            INSTANCES.removeIf((instance) -> {
                instance.tick();
                return instance.shouldRemove();
            });
        }
    }

    public static void render(MultiBufferSource.BufferSource source, PoseStack stack, Camera camera, float partialTicks) {
        if (!INSTANCES.isEmpty()) {
            Vec3 cameraPos = camera.getPosition();
            stack.pushPose();
            stack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

            for(TrailManager.Instance<?> instance : INSTANCES) {
                instance.render(source, stack, partialTicks);
            }

            stack.popPose();
        }
    }

    private static class Instance<T extends Entity> {
        private final T entity;
        private final TrailEmitter<T> emitter;
        private final Trail trail = new Trail();

        private Instance(T entity, TrailEmitter<T> emitter) {
            this.entity = entity;
            this.emitter = emitter;
        }

        private void tick() {
            this.emitter.tick(this.entity, this.trail);
        }

        private boolean shouldRemove() {
            return this.emitter.shouldRemove(this.entity, this.trail);
        }

        private void render(MultiBufferSource.BufferSource source, PoseStack stack, float partialTicks) {
            this.emitter.frame(this.entity, this.trail, partialTicks);
            this.trail.prepareRender();
            RenderType renderType = this.emitter.getRenderType(this.entity, this.trail);
            VertexConsumer consumer = source.getBuffer(renderType);
            TrailRenderer.render(this.trail, consumer, stack, this.emitter.getLight(this.entity));
            source.endBatch(renderType);
        }
    }
}
