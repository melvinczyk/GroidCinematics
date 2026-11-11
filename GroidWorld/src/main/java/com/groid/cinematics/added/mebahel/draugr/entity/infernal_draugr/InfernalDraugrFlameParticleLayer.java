package com.groid.cinematics.added.mebahel.draugr.entity.infernal_draugr;

import java.util.HashMap;
import java.util.Map;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.entity.custom.InfernalDraugrEntity;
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
public class InfernalDraugrFlameParticleLayer extends GeoRenderLayer<InfernalDraugrEntity> {
   private static final String BONE_RIGHT_HAND = "right_hand";
   private static final String BONE_SUMMON_HAND = "right_hand_summoning";
   private static final float NORMAL_SPAWN_CHANCE_PER_TICK = 0.12F;
   private static final double NORMAL_OFFSET_RADIUS_XZ = 0.1D;
   private static final double NORMAL_OFFSET_RADIUS_Y = 0.03D;
   private static final int NORMAL_PARTICLE_COUNT_MIN = 1;
   private static final int NORMAL_PARTICLE_COUNT_MAX = 2;
   private static final float SUMMON_SPAWN_CHANCE_PER_TICK = 0.75F;
   private static final double SUMMON_OFFSET_RADIUS_XZ = 0.35D;
   private static final double SUMMON_OFFSET_RADIUS_Y = 0.35D;
   private static final int SUMMON_PARTICLE_COUNT_MIN = 1;
   private static final int SUMMON_PARTICLE_COUNT_MAX = 2;
   private static final double NORMAL_DRIFT_XZ = 0.0012D;
   private static final double SUMMON_DRIFT_XZ = 0.0035D;
   private static final double NORMAL_FALL_MIN = -0.015D;
   private static final double NORMAL_FALL_VAR = 0.006D;
   private static final double SUMMON_FALL_MIN = -0.01D;
   private static final double SUMMON_FALL_VAR = 0.01D;
   private final Map<Long, Integer> lastTickProcessed = new HashMap();

   public InfernalDraugrFlameParticleLayer(GeoRenderer<InfernalDraugrEntity> renderer) {
      super(renderer);
   }

   public void renderForBone(PoseStack poseStack, InfernalDraugrEntity animatable, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
      Level world = animatable.level();
      if (world != null && world.isClientSide) {
         if (animatable.getHasSpawned()) {
            boolean summoning = this.isSummoning(animatable);
            String expectedBone = summoning ? "right_hand_summoning" : "right_hand";
            String name = bone.getName();
            if (expectedBone.equals(name)) {
               int tick = animatable.tickCount;
               long key = (long)animatable.getId() << 32 ^ (long)name.hashCode();
               Integer last = (Integer)this.lastTickProcessed.get(key);
               if (last == null || last != tick) {
                  this.lastTickProcessed.put(key, tick);
                  float chance = summoning ? 0.75F : 0.12F;
                  if (!(animatable.getRandom().nextFloat() > chance)) {
                     Vector3d wp = bone.getWorldPosition();
                     double x = wp.x;
                     double y = wp.y;
                     double z = wp.z;
                     this.spawnFlamesAroundBone(world, animatable, x, y, z, summoning);
                     if (this.lastTickProcessed.size() > 4096 && tick % 200 == 0) {
                        this.lastTickProcessed.entrySet().removeIf((e) -> tick - e.getValue() > 200);
                     }

                  }
               }
            }
         }
      }
   }

   private boolean isSummoning(InfernalDraugrEntity e) {
      return e.isShooting();
   }

   private void spawnFlamesAroundBone(Level world, InfernalDraugrEntity e, double bx, double by, double bz, boolean summoning) {
      double radiusXZ = summoning ? 0.35D : 0.1D;
      double radiusY = summoning ? 0.35D : 0.03D;
      int minCount = summoning ? 1 : 1;
      int maxCount = summoning ? 2 : 2;
      int count = maxCount <= minCount ? minCount : minCount + e.getRandom().nextInt(maxCount - minCount + 1);
      double driftXZ = summoning ? 0.0035D : 0.0012D;
      double fallMin = summoning ? -0.01D : -0.015D;
      double fallVar = summoning ? 0.01D : 0.006D;

      for(int i = 0; i < count; ++i) {
         double u = e.getRandom().nextDouble();
         double r = Math.sqrt(u) * radiusXZ;
         double theta = e.getRandom().nextDouble() * (Math.PI * 2D);
         double ox = Math.cos(theta) * r;
         double oz = Math.sin(theta) * r;
         double oy = (e.getRandom().nextDouble() - 0.5D) * radiusY;
         double px = bx + ox;
         double py = by + oy;
         double pz = bz + oz;
         double vx = (e.getRandom().nextDouble() - 0.5D) * driftXZ;
         double vz = (e.getRandom().nextDouble() - 0.5D) * driftXZ;
         double vy = fallMin - e.getRandom().nextDouble() * fallVar;
         world.addParticle(ModParticles.FLAME_ATRONACH_HAND_PARTICLE, px, py, pz, vx, vy, vz);
         float ashChance = summoning ? 0.08F : 0.02F;
         if (e.getRandom().nextFloat() < ashChance) {
            world.addParticle(ParticleTypes.ASH, px, py, pz, 0.0D, -0.02D, 0.0D);
         }
      }

   }
}
