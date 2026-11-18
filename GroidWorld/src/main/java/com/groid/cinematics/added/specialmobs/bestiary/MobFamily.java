package com.groid.cinematics.added.specialmobs.bestiary;

import com.groid.cinematics.added.specialmobs.config.Config;
import com.groid.cinematics.added.specialmobs.config.family.CreeperFamilyConfig;
import com.groid.cinematics.added.specialmobs.config.family.FamilyConfig;
import com.groid.cinematics.added.specialmobs.config.family.GhastFamilyConfig;
import com.groid.cinematics.added.specialmobs.config.family.SilverfishFamilyConfig;
import com.groid.cinematics.added.specialmobs.config.family.SkeletonFamilyConfig;
import com.groid.cinematics.added.specialmobs.config.family.SlimeFamilyConfig;
import com.groid.cinematics.added.specialmobs.config.family.WitchFamilyConfig;
import com.groid.cinematics.added.specialmobs.config.species.SpeciesConfig;
import com.groid.cinematics.added.specialmobs.core.register.SMEntities;
import com.groid.cinematics.added.specialmobs.lib.Access;
import com.groid.cinematics.added.specialmobs.lib.Cfg.ConfigManager;
import com.groid.cinematics.added.specialmobs.util.AnnotationHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;

/**
 * The mob families and their species. GROID: only the species the Delve uses (and what they spawn: babies, cinders, minis, strays) are listed
 * (tools/port_specialmobs.py KEEP; docs/delve/SPECIAL_MOBS.md). A family's vanilla replacement (_SpecialXEntity) is still a species, since its
 * bestiary info is every variant's base, but it is not registered: no entity type, so nothing replaces vanilla mobs. No drowned or zombified
 * piglin families, no variant weights or chances (the replacer is cut), no spawn eggs.
 */
public class MobFamily<T extends Mob, V extends FamilyConfig> {
   private static final ArrayList<MobFamily<?, ?>> FAMILY_LIST = new ArrayList<>();
   private static final List<MobFamily.Species<?>> SPECIES_LIST;
   public static final MobFamily<Creeper, CreeperFamilyConfig> CREEPER = new MobFamily<>(CreeperFamilyConfig::new, "Creeper", "creepers", 894731, new EntityType<?>[]{EntityType.CREEPER}, "Dark", "Gravel", "Imploding", "Lightning", "Mini", "Sand", "Snow", "Splitting");
   public static final MobFamily<Zombie, FamilyConfig> ZOMBIE = new MobFamily<>(FamilyConfig::newLessSpecial, "Zombie", "zombies", 44975, new EntityType<?>[]{EntityType.ZOMBIE, EntityType.HUSK}, "Brute", "Fire", "Frozen", "Hungry", "MadScientist", "Plague");
   public static final MobFamily<AbstractSkeleton, SkeletonFamilyConfig> SKELETON = new MobFamily<>(SkeletonFamilyConfig::new, "Skeleton", "skeletons", 12698049, new EntityType<?>[]{EntityType.SKELETON, EntityType.STRAY}, "Fire", "Gatling", "Knight", "Ninja", "Sniper", "Spitfire", "Stray", "Weathered");
   public static final MobFamily<AbstractSkeleton, SkeletonFamilyConfig> WITHER_SKELETON = new MobFamily<>(SkeletonFamilyConfig::new, "WitherSkeleton", "wither skeletons", 1315860, new EntityType<?>[]{EntityType.WITHER_SKELETON}, "Gatling", "Knight", "Ninja", "Spitfire");
   public static final MobFamily<Slime, SlimeFamilyConfig> SLIME = new MobFamily<>(SlimeFamilyConfig::new, "Slime", "slimes", 5349438, new EntityType<?>[]{EntityType.SLIME}, "Frozen", "Potion");
   public static final MobFamily<MagmaCube, FamilyConfig> MAGMA_CUBE = new MobFamily<>(FamilyConfig::newMoreSpecial, "MagmaCube", "magma cubes", 3407872, new EntityType<?>[]{EntityType.MAGMA_CUBE}, "Hardened", "Sticky", "Volatile");
   public static final MobFamily<Spider, FamilyConfig> SPIDER = new MobFamily<>(FamilyConfig::newMoreSpecial, "Spider", "spiders", 3419431, new EntityType<?>[]{EntityType.SPIDER}, "Baby", "Desert", "Flying", "Mother", "Pale", "Poison", "Web");
   public static final MobFamily<CaveSpider, FamilyConfig> CAVE_SPIDER = new MobFamily<>(FamilyConfig::newMoreSpecial, "CaveSpider", "cave spiders", 803406, new EntityType<?>[]{EntityType.CAVE_SPIDER}, "Baby", "Desert", "Mother", "Web");
   public static final MobFamily<Silverfish, SilverfishFamilyConfig> SILVERFISH = new MobFamily<>(SilverfishFamilyConfig::new, "Silverfish", "silverfish", 7237230, new EntityType<?>[]{EntityType.SILVERFISH}, "Blinding", "Desiccated", "Fire", "Tough");
   public static final MobFamily<EnderMan, FamilyConfig> ENDERMAN = new MobFamily<>(FamilyConfig::new, "Enderman", "endermen", 1447446, new EntityType<?>[]{EntityType.ENDERMAN}, "Blinding", "Icy", "Lightning", "Mirage", "Runic");
   public static final MobFamily<Witch, WitchFamilyConfig> WITCH = new MobFamily<>(WitchFamilyConfig::new, "Witch", "witches", 3407872, new EntityType<?>[]{EntityType.WITCH}, "Ice", "Shadows", "Undead");
   public static final MobFamily<Ghast, GhastFamilyConfig> GHAST = new MobFamily<>(GhastFamilyConfig::new, "Ghast", "ghasts", 16382457, new EntityType<?>[]{EntityType.GHAST}, "Baby");
   public static final MobFamily<Blaze, FamilyConfig> BLAZE = new MobFamily<>(FamilyConfig::new, "Blaze", "blazes", 16167425, new EntityType<?>[]{EntityType.BLAZE}, "Armored", "Cinder", "Conflagration", "Hellfire", "Inferno", "Jolt", "Wildfire");
   public final String name;
   public final String configName;
   public final int eggBaseColor;
   public final EntityType<?>[] replaceableTypes;
   public final MobFamily.Species<? extends T> vanillaReplacement;
   public final MobFamily.Species<? extends T>[] variants;
   public final V config;

   /** Loads the families (and so registers every species' entity type with {@link SMEntities}); called once from SpecialMobsBoot. */
   public static void initBestiary() {
   }

   public static List<MobFamily<?, ?>> getAll() {
      return Collections.unmodifiableList(FAMILY_LIST);
   }

   public static List<MobFamily.Species<?>> getAllSpecies() {
      return SPECIES_LIST;
   }

   @SuppressWarnings("unchecked")
   private MobFamily(BiFunction<ConfigManager, MobFamily<?, ?>, V> configSupplier, String familyName, String readableName, int eggColor, EntityType<?>[] replaceable, String... variantNames) {
      this.name = familyName;
      this.configName = readableName.toLowerCase(Locale.ROOT);
      this.eggBaseColor = eggColor;
      this.replaceableTypes = replaceable;
      if (replaceable.length < 1) {
         throw new IllegalArgumentException(familyName + " family must have at least one replaceable type!");
      }
      String packageRoot = "com.groid.cinematics.added.specialmobs.entity." + this.name.toLowerCase(Locale.ROOT);
      this.vanillaReplacement = new MobFamily.Species<>(this, packageRoot, null);
      this.variants = new MobFamily.Species[variantNames.length];
      for (int i = 0; i < this.variants.length; ++i) {
         this.variants[i] = new MobFamily.Species<>(this, packageRoot, variantNames[i]);
      }
      this.config = configSupplier.apply(Config.MANAGER, this);
      FAMILY_LIST.add(this);
   }

   static {
      FAMILY_LIST.trimToSize();
      ArrayList<MobFamily.Species<?>> allSpecies = new ArrayList<>();
      for (MobFamily<?, ?> family : FAMILY_LIST) {
         allSpecies.add(family.vanillaReplacement);
         allSpecies.addAll(Arrays.asList(family.variants));
      }
      allSpecies.trimToSize();
      SPECIES_LIST = Collections.unmodifiableList(allSpecies);
   }

   public static class Species<T extends Mob> {
      private static final Map<EntityType<?>, MobFamily.Species<?>> TYPE_TO_SPECIES_MAP = new HashMap<>();
      public final MobFamily<? super T, ?> family;
      public final String specialVariantName;
      public final String name;
      public final Class<T> entityClass;
      public final BestiaryInfo bestiaryInfo;
      /** groidcinematics:sm_&lt;name&gt;; null for a family's vanilla replacement (GROID: not registered). */
      @Nullable
      public final RegistryObject<EntityType<T>> entityType;
      public final SpeciesConfig config;
      private Boolean isNotGiant;
      private float heightScale = -1.0F;

      @Nullable
      public static MobFamily.Species<?> of(EntityType<?> entityType) {
         if (TYPE_TO_SPECIES_MAP.isEmpty()) {
            for (MobFamily.Species<?> s : SPECIES_LIST) {
               if (s.entityType != null) TYPE_TO_SPECIES_MAP.put(s.entityType.get(), s);
            }
         }
         return TYPE_TO_SPECIES_MAP.get(entityType);
      }

      private Species(MobFamily<? super T, ?> parentFamily, String packageRoot, @Nullable String variantName) {
         boolean vanillaReplacement = variantName == null;
         this.family = parentFamily;
         this.specialVariantName = variantName;
         this.name = vanillaReplacement ? parentFamily.name : variantName + parentFamily.name;
         this.entityClass = this.findClass(vanillaReplacement ? "%s._Special%sEntity" : "%s.%sEntity", packageRoot);
         EntityType.Builder<T> entityTypeBuilder = this.makeEntityTypeBuilder(parentFamily.replaceableTypes[0]);
         this.bestiaryInfo = AnnotationHelper.getBestiaryInfo(this, BestiaryInfo.of(this, entityTypeBuilder)).build();
         this.entityType = vanillaReplacement ? null : SMEntities.register(this.name.toLowerCase(Locale.ROOT), entityTypeBuilder);
         this.config = AnnotationHelper.createConfig(Config.MANAGER, this);
         AnnotationHelper.injectSpeciesReference(this);
         AnnotationHelper.verifySpeciesSupplier(this);
      }

      @SuppressWarnings("unchecked")
      private Class<T> findClass(String format, String packageRoot) {
         try {
            return (Class<T>) Class.forName(String.format(format, packageRoot, this.name));
         } catch (ClassNotFoundException e) {
            throw new RuntimeException("Failed to find entity class for mob species " + this.name, e);
         }
      }

      private EntityType.Builder<T> makeEntityTypeBuilder(EntityType<?> original) {
         EntityType.EntityFactory<T> factory = AnnotationHelper.getEntityFactory(this);
         EntityType.Builder<T> clone = EntityType.Builder.of(factory, original.getCategory());
         if (!original.canSummon()) clone.noSummon();
         if (!original.canSerialize()) clone.noSave();
         if (original.fireImmune()) clone.fireImmune();
         if (original.canSpawnFarFromPlayer()) clone.canSpawnFarFromPlayer();
         return clone.sized(original.getWidth(), original.getHeight()).immuneTo(Access.immuneTo(original).toArray(new Block[0])).clientTrackingRange(original.clientTrackingRange()).updateInterval(original.updateInterval()).setShouldReceiveVelocityUpdates(original.trackDeltas());
      }

      public boolean isNotGiant() {
         if (this.isNotGiant == null) {
            this.isNotGiant = Mth.ceil(this.height()) <= Mth.ceil(this.family.replaceableTypes[0].getHeight());
         }
         return this.isNotGiant;
      }

      public float getHeightScale() {
         if (this.heightScale < 0.0F) {
            this.heightScale = this.height() / this.family.replaceableTypes[0].getHeight();
         }
         return this.heightScale;
      }

      private float height() {
         return this.entityType == null ? this.family.replaceableTypes[0].getHeight() : this.entityType.get().getHeight();
      }
   }
}
