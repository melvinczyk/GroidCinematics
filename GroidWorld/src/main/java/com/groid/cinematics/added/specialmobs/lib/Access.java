package com.groid.cinematics.added.specialmobs.lib;

import com.google.common.collect.ImmutableSet;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

/**
 * GROID: Special Mobs opened these vanilla members with an access transformer; Groid World has none (and its mixins are for other things), so they are
 * reached by reflection, SRG-named (ObfuscationReflectionHelper maps them to the dev names). Looked up once, on first use.
 */
public final class Access {
   private Access() {}

   /** In the game, by its SRG name (remapped to the dev name in a dev run); with no mod launcher (unit tests), by either name directly. */
   private static Field field(Class<?> owner, String srg, String moj) {
      try {
         return ObfuscationReflectionHelper.findField(owner, srg);
      } catch (RuntimeException e) {
         for (String name : new String[] {moj, srg}) {
            try {
               Field f = owner.getDeclaredField(name);
               f.setAccessible(true);
               return f;
            } catch (NoSuchFieldException ignored) {
            }
         }
         throw e;
      }
   }

   private static Method method(Class<?> owner, String srg, String moj, Class<?>... params) {
      try {
         return ObfuscationReflectionHelper.findMethod(owner, srg, params);
      } catch (RuntimeException e) {
         for (String name : new String[] {moj, srg}) {
            try {
               Method m = owner.getDeclaredMethod(name, params);
               m.setAccessible(true);
               return m;
            } catch (NoSuchMethodException ignored) {
            }
         }
         throw e;
      }
   }

   private static final class Holder {
      static final Field IMMUNE_TO = field(EntityType.class, "f_20537_", "immuneTo");
      static final Field PRIORITY = field(WrappedGoal.class, "f_25995_", "priority");
      static final Field DATA_IS_POWERED = field(Creeper.class, "f_32274_", "DATA_IS_POWERED");
      static final Field DATA_IS_IGNITED = field(Creeper.class, "f_32275_", "DATA_IS_IGNITED");
      static final Field EXPLOSION_RADIUS = field(Creeper.class, "f_32272_", "explosionRadius");
      static final Field SWELL = field(Creeper.class, "f_32270_", "swell");
      static final Field MAX_SWELL = field(Creeper.class, "f_32271_", "maxSwell");
      static final Method ENDER_TELEPORT = method(EnderMan.class, "m_32543_", "teleport", double.class, double.class, double.class);
      static final Field USING_TIME = field(Witch.class, "f_34129_", "usingTime");
      static final Method BLAZE_SET_CHARGED = method(Blaze.class, "m_32240_", "setCharged", boolean.class);
      static final java.lang.reflect.Constructor<FallingBlockEntity> FALLING_BLOCK = fallingBlockConstructor();

      private static java.lang.reflect.Constructor<FallingBlockEntity> fallingBlockConstructor() {
         try {
            java.lang.reflect.Constructor<FallingBlockEntity> c = FallingBlockEntity.class.getDeclaredConstructor(Level.class, double.class, double.class, double.class, BlockState.class);
            c.setAccessible(true);
            return c;
         } catch (NoSuchMethodException e) {
            throw new IllegalStateException(e);
         }
      }
   }

   /** FallingBlockEntity's private constructor (the gravel creeper throws gravel without taking blocks from the world). */
   public static FallingBlockEntity fallingBlock(Level level, double x, double y, double z, BlockState state) {
      try {
         return Holder.FALLING_BLOCK.newInstance(level, x, y, z, state);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   @SuppressWarnings("unchecked")
   public static ImmutableSet<Block> immuneTo(EntityType<?> type) {
      try {
         return (ImmutableSet<Block>) Holder.IMMUNE_TO.get(type);
      } catch (IllegalAccessException e) {
         throw new IllegalStateException(e);
      }
   }

   /** WrappedGoal's priority is final; Special Mobs shifts it (AIHelper). */
   public static void setPriority(WrappedGoal goal, int priority) {
      try {
         Holder.PRIORITY.setInt(goal, priority);
      } catch (IllegalAccessException e) {
         throw new IllegalStateException(e);
      }
   }

   @SuppressWarnings("unchecked")
   public static EntityDataAccessor<Boolean> creeperPowered() {
      try {
         return (EntityDataAccessor<Boolean>) Holder.DATA_IS_POWERED.get(null);
      } catch (IllegalAccessException e) {
         throw new IllegalStateException(e);
      }
   }

   @SuppressWarnings("unchecked")
   public static EntityDataAccessor<Boolean> creeperIgnited() {
      try {
         return (EntityDataAccessor<Boolean>) Holder.DATA_IS_IGNITED.get(null);
      } catch (IllegalAccessException e) {
         throw new IllegalStateException(e);
      }
   }

   public static int explosionRadius(Creeper creeper) {
      return getInt(Holder.EXPLOSION_RADIUS, creeper);
   }

   public static int swell(Creeper creeper) {
      return getInt(Holder.SWELL, creeper);
   }

   public static int maxSwell(Creeper creeper) {
      return getInt(Holder.MAX_SWELL, creeper);
   }

   /** EnderMan's private teleport(x, y, z): the checks, the event, the sound. */
   public static boolean enderTeleport(EnderMan enderman, double x, double y, double z) {
      try {
         return (Boolean) Holder.ENDER_TELEPORT.invoke(enderman, x, y, z);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   public static void setUsingTime(Witch witch, int ticks) {
      try {
         Holder.USING_TIME.setInt(witch, ticks);
      } catch (IllegalAccessException e) {
         throw new IllegalStateException(e);
      }
   }

   public static void setCharged(Blaze blaze, boolean charged) {
      try {
         Holder.BLAZE_SET_CHARGED.invoke(blaze, charged);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private static int getInt(Field f, Object o) {
      try {
         return f.getInt(o);
      } catch (IllegalAccessException e) {
         throw new IllegalStateException(e);
      }
   }
}
