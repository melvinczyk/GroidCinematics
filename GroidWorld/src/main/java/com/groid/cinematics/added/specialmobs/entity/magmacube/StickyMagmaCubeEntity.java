package com.groid.cinematics.added.specialmobs.entity.magmacube;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.core.register.SMDamageTypes;
import com.groid.cinematics.added.specialmobs.util.References;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

@SpecialMob
public class StickyMagmaCubeEntity extends _SpecialMagmaCubeEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<StickyMagmaCubeEntity> SPECIES;
   private int grabTime;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(10318655).uniqueTextureBaseOnly().addExperience(2).addToAttribute(Attributes.MAX_HEALTH, 8.0D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<StickyMagmaCubeEntity> getVariantFactory() {
      return StickyMagmaCubeEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends StickyMagmaCubeEntity> getSpecies() {
      return SPECIES;
   }

   public StickyMagmaCubeEntity(EntityType<? extends _SpecialMagmaCubeEntity> entityType, Level level) {
      super(entityType, level);
   }

   protected void onVariantAttack(LivingEntity target) {
      if (this.grabTime <= -20 && this.getPassengers().isEmpty() && target.startRiding(this, true)) {
         this.grabTime = 20;
      }

   }

   public void tick() {
      super.tick();
      --this.grabTime;
      List<Entity> riders = this.getPassengers();
      if (this.grabTime <= 0 && !riders.isEmpty()) {
         for(Entity rider : riders) {
            if (rider instanceof LivingEntity) {
               rider.hurt(SMDamageTypes.of(this.level(), this, SMDamageTypes.GRAB), 1.0F);
               this.grabTime = 10;
            }
         }
      }

   }
}
