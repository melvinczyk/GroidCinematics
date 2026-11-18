package com.groid.cinematics.added.specialmobs.entity.creeper;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.util.ExplosionHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Explosion.BlockInteraction;
import net.minecraft.world.level.block.Blocks;

@SpecialMob
public class GravelCreeperEntity extends _SpecialCreeperEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<GravelCreeperEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(9472132).uniqueTextureBaseOnly().addExperience(1).burnImmune();
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<GravelCreeperEntity> getVariantFactory() {
      return GravelCreeperEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends GravelCreeperEntity> getSpecies() {
      return SPECIES;
   }

   public GravelCreeperEntity(EntityType<? extends _SpecialCreeperEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected float getVariantExplosionPower(float radius) {
      return super.getVariantExplosionPower(radius / 2.0F);
   }

   protected void makeVariantExplosion(float explosionPower) {
      Explosion.BlockInteraction explosionMode = ExplosionHelper.getMode(this);
      ExplosionHelper explosion = new ExplosionHelper(this, explosionPower, explosionMode, false);
      if (explosion.initializeExplosion()) {
         explosion.finalizeExplosion();
         if (explosionMode != BlockInteraction.KEEP && !this.level().isClientSide()) {
            float throwPower = explosionPower + 4.0F;
            int count = (int)Math.ceil((double)(throwPower * throwPower * 3.5F));

            for(int i = 0; i < count; ++i) {
               BlockPos pos = BlockPos.containing(this.getX(), this.getY() + (double)(this.getBbHeight() / 2.0F), this.getZ());
               FallingBlockEntity gravel = com.groid.cinematics.added.specialmobs.lib.Access.fallingBlock(this.level(), (double)pos.getX() + 0.5D, (double)pos.getY(), (double)pos.getZ() + 0.5D, Blocks.GRAVEL.defaultBlockState());
               gravel.time = 1;
               gravel.dropItem = false;
               gravel.fallDistance = 3.0F;
               float speed = (throwPower * 0.7F + this.random.nextFloat() * throwPower) / 20.0F;
               float pitch = this.random.nextFloat() * (float)Math.PI;
               float yaw = this.random.nextFloat() * 2.0F * (float)Math.PI;
               gravel.setDeltaMovement((double)(Mth.cos(yaw) * speed), (double)(Mth.sin(pitch) * (throwPower + this.random.nextFloat() * throwPower) / 18.0F), (double)(Mth.sin(yaw) * speed));
               this.level().addFreshEntity(gravel);
            }

            this.spawnAnim();
            this.playSound(SoundEvents.GRAVEL_BREAK, 1.0F, 1.0F / (this.random.nextFloat() * 0.4F + 0.8F));
         }
      }
   }

   public boolean hurt(DamageSource source, float amount) {
      return !source.is(DamageTypes.FALLING_BLOCK) && !source.is(DamageTypes.FALLING_ANVIL) ? super.hurt(source, amount) : true;
   }
}
