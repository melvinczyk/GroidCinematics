package com.groid.cinematics.added.mebahel.draugr.entity.flame_atronach;

import java.util.HashMap;
import java.util.Map;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.FlameAtronachEntity;
import com.groid.cinematics.added.mebahel.draugr.particle.ModParticles;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.Level;
import net.minecraft.core.particles.ParticleTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Vector3d;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

@OnlyIn(Dist.CLIENT)
public class FlameAtronachFlameParticleLayer extends GeoRenderLayer<FlameAtronachEntity> {
   private static final String BONE_RIGHT_ARM = "fx_right_arm";
   private static final String BONE_LEFT_ARM = "fx_left_arm";
   private static final String BONE_LEGS_1 = "fx_legs_1";
   private static final String BONE_LEGS_2 = "fx_legs_2";
   private static final float SPAWN_CHANCE_PER_TICK = 0.12F;
   private static final double OFFSET_RADIUS_XZ = 0.25D;
   private static final double OFFSET_RADIUS_Y = 0.03D;
   private static final int LOG_EVERY_N_TICKS = 60;
   private final Map<Long, Integer> lastTickProcessed = new HashMap();

   public FlameAtronachFlameParticleLayer(GeoRenderer<FlameAtronachEntity> renderer) {
      super(renderer);
   }

   public void renderForBone(PoseStack poseStack, FlameAtronachEntity animatable, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
      Level world = animatable.level();
      if (world != null && world.isClientSide) {
         if (animatable.getHasSpawned()) {
            String name = bone.getName();
            if ("fx_right_arm".equals(name) || "fx_left_arm".equals(name) || "fx_legs_1".equals(name) || "fx_legs_2".equals(name)) {
               int tick = animatable.tickCount;
               long key = (long)animatable.getId() << 32 ^ (long)name.hashCode();
               Integer last = (Integer)this.lastTickProcessed.get(key);
               if (last == null || last != tick) {
                  this.lastTickProcessed.put(key, tick);
                  if (!(animatable.getRandom().nextFloat() > 0.12F)) {
                     Vector3d wp = bone.getWorldPosition();
                     double x = wp.x;
                     double y = wp.y;
                     double z = wp.z;
                     if ("fx_legs_1".equals(name)) {
                        y -= 0.12D;
                     } else {
                        y -= 0.06D;
                     }

                     this.spawnSoftFallingFlameAroundBone(world, animatable, x, y, z, name);
                     if (this.lastTickProcessed.size() > 4096 && tick % 200 == 0) {
                        this.lastTickProcessed.entrySet().removeIf((e) -> tick - e.getValue() > 200);
                     }

                  }
               }
            }
         }
      }
   }

   private void spawnSoftFallingFlameAroundBone(Level world, FlameAtronachEntity e, double bx, double by, double bz, String boneName) {
      double radiusXZ = 0.25D;
      double radiusY = 0.03D;
      if ("fx_legs_1".equals(boneName)) {
         radiusXZ *= 1.15D;
         radiusY *= 0.85D;
      }

      double u = e.getRandom().nextDouble();
      double r = Math.sqrt(u) * radiusXZ;
      double theta = e.getRandom().nextDouble() * (Math.PI * 2D);
      double ox = Math.cos(theta) * r;
      double oz = Math.sin(theta) * r;
      double oy = (e.getRandom().nextDouble() - 0.5D) * radiusY;
      double px = bx + ox;
      double py = by + oy;
      double pz = bz + oz;
      double vx = (e.getRandom().nextDouble() - 0.5D) * 0.0012D;
      double vz = (e.getRandom().nextDouble() - 0.5D) * 0.0012D;
      double vy = -0.015D - e.getRandom().nextDouble() * 0.006D;
      world.addParticle(ModParticles.FLAME_ATRONACH_HAND_PARTICLE, px, py, pz, vx, vy, vz);
      if (e.getRandom().nextFloat() < 0.02F) {
         world.addParticle(ParticleTypes.ASH, px, py, pz, 0.0D, -0.025D, 0.0D);
      }

   }

   private static double round3(double v) {
      return (double)Math.round(v * 1000.0D) / 1000.0D;
   }
}
