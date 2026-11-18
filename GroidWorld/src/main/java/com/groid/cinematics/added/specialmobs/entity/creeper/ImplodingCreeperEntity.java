package com.groid.cinematics.added.specialmobs.entity.creeper;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.species.ImplodingCreeperSpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.core.register.SMSounds;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

@SpecialMob
public class ImplodingCreeperEntity extends _SpecialCreeperEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<ImplodingCreeperEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(10320547).uniqueTextureBaseOnly().addExperience(1);
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new ImplodingCreeperSpeciesConfig(manager, species, false, false, false, 2.5D, 7.5D);
   }

   public ImplodingCreeperSpeciesConfig getConfig() {
      return (ImplodingCreeperSpeciesConfig)this.getSpecies().config;
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<ImplodingCreeperEntity> getVariantFactory() {
      return ImplodingCreeperEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends ImplodingCreeperEntity> getSpecies() {
      return SPECIES;
   }

   public ImplodingCreeperEntity(EntityType<? extends _SpecialCreeperEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected float getVariantExplosionPower(float radius) {
      return radius * (this.isSupercharged() ? 4.0F : (this.isPowered() ? 2.0F : 1.0F));
   }

   protected void makeVariantExplosion(float explosionPower) {
      float implosionStrength = this.getVariantExplosionPower(this.getConfig().IMPLODING.basePullStrength.getFloat());
      float implosionRadius = this.getVariantExplosionPower(this.getConfig().IMPLODING.basePullRadius.getFloat());

      for(Entity entity : this.level().getEntitiesOfClass(Entity.class, (new AABB(this.blockPosition())).inflate((double)implosionRadius))) {
         if (!(entity.distanceTo(this) > implosionRadius)) {
            if (entity instanceof Player) {
               Player player = (Player)entity;
               if (player.isCreative()) {
                  continue;
               }
            }

            HitResult bottomHit = this.level().clip(new ClipContext(new Vec3(this.position().x, this.position().y, this.position().z), entity.position(), Block.COLLIDER, Fluid.NONE, (Entity)null));
            HitResult topHit = this.level().clip(new ClipContext(new Vec3(this.position().x, this.position().y + (double)this.getBbHeight(), this.position().z), entity.position(), Block.COLLIDER, Fluid.NONE, (Entity)null));
            if (bottomHit.getType() != Type.BLOCK || topHit.getType() != Type.BLOCK) {
               Vec3 vec3 = new Vec3(this.getX() - entity.getX(), this.getY() - entity.getY(), this.getZ() - entity.getZ());
               vec3 = vec3.normalize().multiply((double)implosionStrength, (double)implosionStrength, (double)implosionStrength);
               entity.setDeltaMovement(entity.getDeltaMovement().add(vec3));
               entity.hasImpulse = true;
               if (entity instanceof ServerPlayer) {
                  ServerPlayer serverPlayer = (ServerPlayer)entity;
                  serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(entity));
               }
            }
         }
      }

      this.playSound((SoundEvent)SMSounds.IMPLODING_CREEPER_IMPLODE.get(), 4.0F, 1.0F + this.random.nextFloat() * 0.2F);
   }
}
