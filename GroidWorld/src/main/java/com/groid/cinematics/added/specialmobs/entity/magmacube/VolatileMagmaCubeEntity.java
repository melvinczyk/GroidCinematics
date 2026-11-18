package com.groid.cinematics.added.specialmobs.entity.magmacube;

import com.groid.cinematics.added.specialmobs.lib.NBTHelper;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.entity.ai.IExplodingMob;
import com.groid.cinematics.added.specialmobs.entity.ai.goal.SpecialSwellGoal;
import com.groid.cinematics.added.specialmobs.util.ExplosionHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

@SpecialMob
public class VolatileMagmaCubeEntity extends _SpecialMagmaCubeEntity implements IExplodingMob {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<VolatileMagmaCubeEntity> SPECIES;
   private static final byte MAX_FUSE = 30;
   private int fuse = 0;
   private boolean ignited = false;
   private int swellDir = 0;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(3346739).uniqueTextureBaseOnly().addExperience(2).addToAttribute(Attributes.MAX_HEALTH, 2.0D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<VolatileMagmaCubeEntity> getVariantFactory() {
      return VolatileMagmaCubeEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends VolatileMagmaCubeEntity> getSpecies() {
      return SPECIES;
   }

   public VolatileMagmaCubeEntity(EntityType<? extends _SpecialMagmaCubeEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected void registerVariantGoals() {
      this.goalSelector.addGoal(0, new SpecialSwellGoal(this));
   }

   public void tick() {
      if (this.isAlive() && !this.level().isClientSide()) {
         if (this.ignited) {
            this.setSwellDir(1);
         }

         if (this.getSwellDir() > 0) {
            if (this.fuse == 0) {
               this.playSound(SoundEvents.CREEPER_PRIMED, 1.0F, 0.5F);
            } else if (this.fuse >= 30) {
               this.dead = true;
               ExplosionHelper.explode(this, (float)this.getSize() + 0.5F, true, false);
               this.discard();
               this.spawnLingeringCloud();
            }

            this.changeFuse(1);
         } else if (this.getSwellDir() < 0 && this.fuse > 0) {
            this.changeFuse(-1);
            if (this.fuse <= 0) {
               this.setSwellDir(0);
            }
         }
      }

      super.tick();
   }

   private void changeFuse(int change) {
      this.fuse += change;
      this.getSpecialData().setRenderScale(this.getSpecialData().getRenderScale() + (float)change * 0.014F);
   }

   protected void spawnLingeringCloud() {
      List<MobEffectInstance> effects = new ArrayList(this.getActiveEffects());
      if (!effects.isEmpty()) {
         AreaEffectCloud potionCloud = new AreaEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
         potionCloud.setRadius((float)this.getSize() + 0.5F);
         potionCloud.setRadiusOnUse(-0.5F);
         potionCloud.setWaitTime(10);
         potionCloud.setDuration(potionCloud.getDuration() / 2);
         potionCloud.setRadiusPerTick(-potionCloud.getRadius() / (float)potionCloud.getDuration());

         for(MobEffectInstance effect : effects) {
            potionCloud.addEffect(new MobEffectInstance(effect));
         }

         this.level().addFreshEntity(potionCloud);
      }

   }

   public int getMaxFallDistance() {
      return this.getTarget() == null ? 3 : 3 + (int)(this.getHealth() - 1.0F);
   }

   public boolean causeFallDamage(float distance, float damageMultiplier, DamageSource damageSource) {
      boolean success = super.causeFallDamage(distance, damageMultiplier, damageSource);
      if (this.calculateFallDamage(distance, damageMultiplier) > 0) {
         this.changeFuse((int)(distance * 1.5F));
         if (this.fuse > 25) {
            this.changeFuse(25 - this.fuse);
         }
      }

      return success;
   }

   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      ItemStack item = player.getItemInHand(hand);
      if (item.getItem() == Items.FLINT_AND_STEEL) {
         this.level().playSound(player, this.getX(), this.getY(), this.getZ(), SoundEvents.FLINTANDSTEEL_USE, this.getSoundSource(), 1.0F, this.random.nextFloat() * 0.4F + 0.8F);
         if (!this.level().isClientSide) {
            this.ignited = true;
            item.hurtAndBreak(1, player, (entity) -> entity.broadcastBreakEvent(hand));
         }

         return InteractionResult.sidedSuccess(this.level().isClientSide);
      } else {
         return super.mobInteract(player, hand);
      }
   }

   public void addVariantSaveData(CompoundTag saveTag) {
      saveTag.putByte("FuseTime", (byte)this.fuse);
   }

   public void readVariantSaveData(CompoundTag saveTag) {
      if (NBTHelper.containsNumber(saveTag, "FuseTime")) {
         this.fuse = saveTag.getByte("FuseTime");
      }

   }

   protected ParticleOptions getParticleType() {
      return ParticleTypes.SMOKE;
   }

   public void setSwellDir(int value) {
      this.swellDir = value;
   }

   public int getSwellDir() {
      return this.swellDir;
   }

   public double getExtraRange() {
      return (double)((float)(this.getSize() - 1) * 2.0F);
   }
}
