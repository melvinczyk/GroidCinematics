package com.groid.cinematics.added.infinitygolem.procedures;

import com.groid.cinematics.added.infinitygolem.entity.MagmaBlastEntity;
import com.groid.cinematics.added.infinitygolem.init.InfinitygolemModAttributes;
import com.groid.cinematics.added.infinitygolem.init.InfinitygolemModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Comparator;
import java.util.List;

/**
 * GROID: the decompiler could not structure this MCreator procedure (jumps, unresolved lambdas), so it is written out by hand from the same logic: the Golem's
 * splash, a roar then a fire burst that hurts and ignites everything close and sends a ring of twelve magma blasts outward.
 */
public class IGSplashProcedure {
    public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, double actionProgress, double actionTicks) {
        if (entity == null) {
            return;
        }
        if (actionTicks == 4.0 && actionProgress == 0.0) {
            entity.getPersistentData().putDouble("actionProgress", 1.0);
            sound(world, x, y, z, "entity.zombie_villager.converted", 1.0f, 0.5f);
        } else if (actionTicks == 20.0 && actionProgress == 1.0) {
            entity.getPersistentData().putDouble("actionProgress", 2.0);
            sound(world, x, y, z, "entity.warden.sonic_boom", 1.0f, 2.0f);
            sound(world, x, y, z, "entity.warden.sonic_charge", 1.0f, 2.0f);
            sound(world, x, y, z, "entity.blaze.shoot", 1.0f, 0.5f);
            double damage = entity instanceof LivingEntity le && le.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? le.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0.0;
            if (world instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.FLASH, x, y + (double) entity.getBbWidth(), z, 1, 0.0, 0.0, 0.0, 0.0);
            }
            final Vec3 center = new Vec3(x, y + (double) entity.getBbWidth(), z);
            List<Entity> found = world.getEntitiesOfClass(Entity.class, new AABB(center, center).inflate((double) (2.0f * entity.getBbWidth()) / 2.0), e -> true).stream()
                    .sorted(Comparator.comparingDouble(e -> e.distanceToSqr(center))).toList();
            for (Entity hit : found) {
                if (hit == entity) continue;
                hit.hurt(new DamageSource((Holder) world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_ATTACK), entity), (float) damage);
                hit.setSecondsOnFire(15);
            }
            for (double num1 = 0.0; num1 < 12.0; num1 += 1.0) {
                if (!(world instanceof ServerLevel serverLevel)) continue;
                Entity blast = InfinitygolemModEntities.MAGMA_BLAST.get().create(serverLevel, null, null, BlockPos.containing((double) x, (double) (y + 3.0), (double) z), MobSpawnType.MOB_SUMMONED, false, false);
                if (blast == null) continue;
                blast.setYRot(world.getRandom().nextFloat() * 360.0f);
                blast.setYRot((float) ((double) entity.getYRot() + num1 * 30.0));
                blast.setXRot(0.0f);
                blast.setYBodyRot(blast.getYRot());
                blast.setYHeadRot(blast.getYRot());
                blast.yRotO = blast.getYRot();
                blast.xRotO = blast.getXRot();
                if (blast instanceof LivingEntity living) {
                    living.yBodyRotO = living.getYRot();
                    living.yHeadRotO = living.getYRot();
                }
                blast.getPersistentData().putDouble("attackDamage", damage);
                blast.getPersistentData().putString("owneruuid", entity.getStringUUID());
                if (blast instanceof MagmaBlastEntity mb) {
                    mb.getEntityData().set(MagmaBlastEntity.DATA_maxLifeTime, 20);
                }
                IGTeams.copyTeam(entity, blast);
                serverLevel.addFreshEntity(blast);
            }
        } else if (actionTicks == 31.0 && actionProgress == 2.0) {
            entity.getPersistentData().putDouble("actionProgress", 0.0);
            entity.getPersistentData().putDouble("actionTicks", 0.0);
            if (entity instanceof LivingEntity le && le.getAttributes().hasAttribute((Attribute) InfinitygolemModAttributes.ACTION_STATE.get())) {
                le.getAttribute((Attribute) InfinitygolemModAttributes.ACTION_STATE.get()).setBaseValue(0.0);
            }
        }
    }

    static void sound(LevelAccessor world, double x, double y, double z, String id, float volume, float pitch) {
        if (world instanceof Level level) {
            SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(id));
            if (!level.isClientSide()) {
                level.playSound(null, BlockPos.containing((double) x, (double) y, (double) z), s, SoundSource.HOSTILE, volume, pitch);
            } else {
                level.playLocalSound(x, y, z, s, SoundSource.HOSTILE, volume, pitch, false);
            }
        }
    }
}
