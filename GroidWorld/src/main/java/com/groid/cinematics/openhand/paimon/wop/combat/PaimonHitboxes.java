// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat;

import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import com.groid.cinematics.openhand.paimon.wop.realm.FallenRealm;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class PaimonHitboxes {
   private PaimonHitboxes() {
   }

   public static boolean enemy(LivingEntity entity) {
      if (entity instanceof Player p) {
         if (p.isAlive() && !p.isCreative() && !p.isSpectator()) {
            return true;
         }
      }

      return false;
   }

   public static Vec3 flat(Vec3 vector) {
      Vec3 flat = new Vec3(vector.x, 0.0D, vector.z);
      return flat.lengthSqr() < 1.0E-8D ? new Vec3(0.0D, 0.0D, 1.0D) : flat.normalize();
   }

   public static Vec3 rotate(Vec3 v, double radians) {
      double c = Math.cos(radians);
      double s = Math.sin(radians);
      return new Vec3(v.x * c - v.z * s, v.y, v.x * s + v.z * c);
   }

   public static boolean visible(PaimonEntity boss, Vec3 from, Vec3 to) {
      return boss.level().clip(new ClipContext(from, to, Block.COLLIDER, Fluid.NONE, boss)).getType() == Type.MISS;
   }

   /** GROID: his workings are magic (armor counts half), only his weapon swings (Royal Cleave, Severing Steps, Crown Breaker) are physical. */
   public static final ResourceKey<DamageType> MAGIC = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics", "paimon_magic"));

   /** GROID: a magic hit; the type bypasses armor, so armor and toughness are applied here at half strength. */
   public static boolean hurt(PaimonEntity boss, LivingEntity target, float damage) {
      DamageSource source = new DamageSource(boss.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(MAGIC), boss, boss);
      float armor = target.getArmorValue() * 0.5F;
      float toughness = (float)target.getAttributeValue(Attributes.ARMOR_TOUGHNESS) * 0.5F;
      return target.hurt(source, CombatRules.getDamageAfterAbsorb(scaled(boss, damage), armor, toughness));
   }

   /** GROID: his own attack damage (PaimonEntity's attributes): the number every working's damage was written against. */
   public static final float REF_ATTACK = 9.0F;

   /**
    * GROID: a written number as it lands: times his live attack damage (the pack's datapack and Auto Leveling) over {@link #REF_ATTACK}, never under
    * once. A kill (Kneel's) stays as it is.
    */
   public static float scaled(PaimonEntity boss, float damage) {
      if (damage >= 1.0E9F) return damage;
      return damage * Math.max(1.0F, (float)boss.getAttributeValue(Attributes.ATTACK_DAMAGE) / REF_ATTACK);
   }

   public static void strike(PaimonEntity boss, AABB bounds, Predicate<Player> shape, float damage, Set<UUID> hit, boolean flame) {
      strike(boss, bounds, shape, damage, hit, flame, true);
   }

   public static void strike(PaimonEntity boss, AABB bounds, Predicate<Player> shape, float damage, Set<UUID> hit, boolean flame, boolean magic) {
      if (!boss.level().isClientSide && boss.state().fighting()) {
         for(Player p : boss.level().getEntitiesOfClass(Player.class, bounds, (e) -> enemy(e))) {
            if (!boss.state().fighting()) {
               break;
            }

            if (!hit.contains(p.getUUID()) && shape.test(p)) {
               hit.add(p.getUUID());
               if (magic ? hurt(boss, p, damage) : p.hurt(boss.damageSources().mobAttack(boss), scaled(boss, damage))) {
                  if (flame) {
                     p.setSecondsOnFire(2);
                  }

                  Vec3 away = flat(p.position().subtract(boss.position()));
                  p.knockback(0.22D, -away.x, -away.z);
               }
            }
         }

      }
   }

   public static void capsule(PaimonEntity boss, Vec3 from, Vec3 to, double radius, float damage, Set<UUID> hit, boolean flame) {
      PaimonBlockBreaking.capsule(boss, from, to, radius);
      AABB broad = (new AABB(from, to)).inflate(radius + 1.0D);
      strike(boss, broad, (p) -> {
         AABB b = p.getBoundingBox();
         return CombatMath.segmentBox(from.x, from.y, from.z, to.x, to.y, to.z, b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, radius) && visible(boss, from, p.getBoundingBox().getCenter());
      }, damage, hit, flame);
   }

   public static void burst(PaimonEntity boss, Vec3 center, double radius, float damage, Set<UUID> hit) {
      burst(boss, center, radius, damage, hit, true);
   }

   public static void burst(PaimonEntity boss, Vec3 center, double radius, float damage, Set<UUID> hit, boolean magic) {
      PaimonBlockBreaking.burst(boss, center, radius);
      strike(boss, (new AABB(center, center)).inflate(radius + 1.0D), (p) -> {
         AABB b = p.getBoundingBox();
         double x = CombatMath.clamp(center.x, b.minX, b.maxX);
         double y = CombatMath.clamp(center.y, b.minY, b.maxY);
         double z = CombatMath.clamp(center.z, b.minZ, b.maxZ);
         return center.distanceToSqr(x, y, z) <= radius * radius && visible(boss, center, p.getBoundingBox().getCenter());
      }, damage, hit, true, magic);
   }

   public static void arc(PaimonEntity boss, Vec3 center, Vec3 direction, double radius, double halfAngle, float damage, Set<UUID> hit) {
      PaimonBlockBreaking.arc(boss, center, direction, radius, halfAngle);
      Vec3 d = flat(direction);
      strike(boss, (new AABB(center, center)).inflate(radius, 2.4D, radius), (p) -> {
         Vec3 delta = p.position().subtract(center);
         double reach = radius + (double)(p.getBbWidth() / 2.0F);
         return delta.horizontalDistanceSqr() <= reach * reach && p.getY() < center.y + 2.4D && p.getBoundingBox().maxY > center.y + 0.35D && flat(delta).dot(d) >= Math.cos(halfAngle) && visible(boss, center.add(0.0D, 1.4D, 0.0D), p.getBoundingBox().getCenter());
      }, damage, hit, true, false);
   }

   public static Vec3 ground(PaimonEntity boss, Vec3 wanted) {
      if (FallenRealm.contains(boss.level())) {
         return FallenRealm.ground(wanted);
      } else {
         BlockPos.MutableBlockPos pos = BlockPos.containing(wanted.x, wanted.y + 2.0D, wanted.z).mutable();
         int i = 0;

         while(i < 12) {
            if (!boss.level().hasChunkAt(pos)) {
               return wanted;
            }

            BlockState state = boss.level().getBlockState(pos);
            VoxelShape shape = state.getCollisionShape(boss.level(), pos);
            if (!shape.isEmpty()) {
               return new Vec3(wanted.x, (double)pos.getY() + shape.max(Axis.Y) + 0.035D, wanted.z);
            }

            ++i;
            pos.move(Direction.DOWN);
         }

         return wanted;
      }
   }

   public static Vec3 safeGround(PaimonEntity boss, Vec3 wanted, int seed) {
      for(int i = 0; i < 13; ++i) {
         double radius = i == 0 ? 0.0D : 0.75D + (double)((i - 1) / 4) * 0.9D;
         double angle = (double)(seed & 255) * 0.0245436926D + (double)(i - 1) * Math.PI / 2.0D;
         Vec3 probe = wanted.add(Math.cos(angle) * radius, 0.0D, Math.sin(angle) * radius);
         if (boss.level().hasChunkAt(BlockPos.containing(probe))) {
            Vec3 floor = ground(boss, probe);
            AABB moved = boss.getBoundingBox().move(floor.subtract(boss.position()));
            if (boss.level().noCollision(boss, moved.inflate(-0.04D, 0.0D, -0.04D))) {
               return floor;
            }
         }
      }

      return boss.position();
   }
}
