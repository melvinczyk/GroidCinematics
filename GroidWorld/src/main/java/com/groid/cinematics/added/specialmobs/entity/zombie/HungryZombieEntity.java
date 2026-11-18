package com.groid.cinematics.added.specialmobs.entity.zombie;

import com.groid.cinematics.added.specialmobs.bestiary.BestiaryInfo;
import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.util.References;
import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.event.ForgeEventFactory;

@SpecialMob
public class HungryZombieEntity extends _SpecialZombieEntity {
   @SpecialMob.SpeciesReference
   public static MobFamily.Species<HungryZombieEntity> SPECIES;

   @SpecialMob.BestiaryInfoSupplier
   public static void getBestiaryInfo(BestiaryInfo.Builder bestiaryInfo) {
      bestiaryInfo.color(11212056).uniqueTextureBaseOnly().addExperience(2).regen(30).disableRangedAttack().addToAttribute(Attributes.MAX_HEALTH, 10.0D).multiplyAttribute(Attributes.MOVEMENT_SPEED, 1.3D);
   }



   @SpecialMob.Factory
   public static EntityType.EntityFactory<HungryZombieEntity> getVariantFactory() {
      return HungryZombieEntity::new;
   }

   @SpecialMob.SpeciesSupplier
   public MobFamily.Species<? extends HungryZombieEntity> getSpecies() {
      return SPECIES;
   }

   public HungryZombieEntity(EntityType<? extends _SpecialZombieEntity> entityType, Level level) {
      super(entityType, level);
   }

   public void finalizeVariantSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, @Nullable MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
      this.setCanPickUpLoot(false);
   }


   protected void onVariantAttack(LivingEntity target) {
      if (!this.level().isClientSide()) {
         if (target instanceof Player) {
            Player player = (Player)target;
            if (ForgeEventFactory.getMobGriefingEvent(this.level(), this)) {
               ItemStack food = MobHelper.stealRandomFood(player);
               if (!food.isEmpty()) {
                  FoodProperties foodStats = food.getItem().getFoodProperties(food, this);
                  this.heal(Math.max(foodStats == null ? 0.0F : (float)foodStats.getNutrition(), 1.0F));
                  this.playSound(SoundEvents.PLAYER_BURP, 0.5F, this.random.nextFloat() * 0.1F + 0.9F);
                  return;
               }
            }
         }

         MobHelper.stealLife(this, target, 2.0F);
      }
   }
}
