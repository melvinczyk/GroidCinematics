package com.groid.cinematics.added.specialmobs.entity.slime;

import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.lib.Cfg.RegistryEntryList;
import com.groid.cinematics.added.specialmobs.lib.CrustMath;
import com.groid.cinematics.added.specialmobs.lib.NBTHelper;
import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.config.Config;
import com.groid.cinematics.added.specialmobs.config.species.PotionSlimeSpeciesConfig;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.SpecialMobs;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.ArrayList;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

@SpecialMob
public class PotionSlimeEntity extends _SpecialSlimeEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<PotionSlimeEntity> SPECIES;
   private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(PotionSlimeEntity.class, EntityDataSerializers.INT);
   private static final int EMPTY_POTION_COLOR = 3694022;
   private MobEffect potionEffect;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(11093797).weight(BestiaryInfo.DefaultWeight.LOW).theme(BestiaryInfo.Theme.FOREST).uniqueTextureWithOverlay().addExperience(2).addToAttribute(Attributes.MAX_HEALTH, 2.0D).multiplyAttribute(Attributes.MOVEMENT_SPEED, 1.2D);
   }

   @SpecialMob.ConfigSupplier
   public static SpeciesConfig createConfig(ConfigManager manager, MobFamily.Species<?> species) {
      return new PotionSlimeSpeciesConfig(manager, species);
   }

   public PotionSlimeSpeciesConfig getConfig() {
      return (PotionSlimeSpeciesConfig)this.getSpecies().config;
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<PotionSlimeEntity> getVariantFactory() {
      return PotionSlimeEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends PotionSlimeEntity> getSpecies() {
      return SPECIES;
   }

   public PotionSlimeEntity(EntityType<? extends _SpecialSlimeEntity> entityType, Level level) {
      super(entityType, level);
      this.setRandomPotionFill();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(COLOR, 3694022);
   }

   private void setRandomPotionFill() {
      Set<MobEffect> allowedPotions = ((RegistryEntryList)this.getConfig().POTION.allowedPotions.get()).getEntries();
      if (!allowedPotions.isEmpty()) {
         ArrayList<MobEffect> effects = new ArrayList(allowedPotions);
         if (!Config.MAIN.GENERAL.enableNausea.get()) {
            effects.remove(MobEffects.CONFUSION);
         }

         if (!effects.isEmpty()) {
            this.setPotionFill((MobEffect)effects.get(this.random.nextInt(effects.size())));
            return;
         }
      }

      this.setPotionFill((MobEffect)null);
   }

   private void setPotionFill(@Nullable MobEffect effect) {
      this.potionEffect = effect;
      this.entityData.set(COLOR, effect == null ? 3694022 : effect.getColor());
   }

   public int getPotionColor() {
      return this.entityData.get(COLOR);
   }

   protected void onVariantAttack(LivingEntity target) {
      if (this.potionEffect == null) {
         target.clearFire();
      } else {
         MobHelper.applyEffect(target, this.potionEffect);
      }

   }

   protected boolean spawnCustomParticles() {
      int color = this.getPotionColor();
      float r = CrustMath.getRed(color);
      float g = CrustMath.getGreen(color);
      float b = CrustMath.getBlue(color);
      int size = this.getSize();

      for(int i = 0; i < size * 8; ++i) {
         float angle = this.random.nextFloat() * 2.0F * (float)Math.PI;
         float distance = (this.random.nextFloat() * 0.25F + 0.25F) * (float)size;
         this.level().addParticle(this.getParticleType(), this.getX() + (double)(Mth.sin(angle) * distance), this.getY(), this.getZ() + (double)(Mth.cos(angle) * distance), (double)r, (double)g, (double)b);
      }

      return true;
   }

   protected ParticleOptions getParticleType() {
      return ParticleTypes.ENTITY_EFFECT;
   }

   public boolean canBeAffected(MobEffectInstance effect) {
      return effect.getEffect().getCategory() != MobEffectCategory.HARMFUL && super.canBeAffected(effect);
   }

   public void addVariantSaveData(CompoundTag saveTag) {
      saveTag.putString("Ammo", SpecialMobs.toString(ForgeRegistries.MOB_EFFECTS.getKey(this.potionEffect)));
   }

   public void readVariantSaveData(CompoundTag saveTag) {
      if (NBTHelper.containsString(saveTag, "FuseTime")) {
         this.setPotionFill((MobEffect)ForgeRegistries.MOB_EFFECTS.getValue(ResourceLocation.tryParse(saveTag.getString("Ammo"))));
      }

   }
}
