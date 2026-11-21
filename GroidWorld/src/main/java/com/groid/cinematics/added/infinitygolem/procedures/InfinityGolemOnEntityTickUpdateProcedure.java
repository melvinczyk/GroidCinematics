package com.groid.cinematics.added.infinitygolem.procedures;

import com.groid.cinematics.added.infinitygolem.entity.InfinityGolemEntity;
import com.groid.cinematics.added.infinitygolem.init.InfinitygolemModAttributes;
import com.groid.cinematics.added.infinitygolem.procedures.InfinityGolemActionProgressProcedure;
import com.groid.cinematics.added.infinitygolem.procedures.InfinityGolemActionTriggerProcedure;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.level.LevelAccessor;

public class InfinityGolemOnEntityTickUpdateProcedure {
    public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (entity == null) {
            return;
        }
        String currentAnim = "";
        String progressAnim = "";
        double actionstate = 0.0;
        if (!world.isClientSide()) {
            if (entity.isAlive()) {
                LivingEntity _livingEntity2;
                actionstate = entity instanceof LivingEntity && (_livingEntity2 = (LivingEntity)entity).getAttributes().hasAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get()) ? _livingEntity2.getAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get()).getBaseValue() : 0.0;
                InfinityGolemActionTriggerProcedure.execute(world, x, y, z, entity, actionstate);
                progressAnim = InfinityGolemActionProgressProcedure.execute(world, x, y, z, entity, actionstate);
                String string = currentAnim = progressAnim.isEmpty() ? ((InfinityGolemEntity)entity).animationprocedure : progressAnim;
                if (entity instanceof InfinityGolemEntity) {
                    ((InfinityGolemEntity)entity).setAnimation(currentAnim);
                }
            } else {
                ServerLevel _level;
                if (world instanceof ServerLevel) {
                    _level = (ServerLevel)world;
                    _level.sendParticles((ParticleOptions)ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y + (double)entity.getBbHeight() * 0.5, z, 5, (double)entity.getBbWidth() * 0.5, (double)entity.getBbHeight() * 0.5, (double)entity.getBbWidth() * 0.5, 0.0);
                }
                if (world instanceof ServerLevel) {
                    _level = (ServerLevel)world;
                    _level.sendParticles((ParticleOptions)ParticleTypes.EXPLOSION, x, y + (double)entity.getBbHeight() * 0.5, z, 1, (double)entity.getBbWidth() * 0.5, (double)entity.getBbHeight() * 0.5, (double)entity.getBbWidth() * 0.5, 0.0);
                }
                Entity _ent = entity;
                _ent.setYRot((float)((double)entity.getYRot() + (Math.random() - 0.5) * 40.0));
                _ent.setXRot((float)((double)entity.getXRot() + (Math.random() - 0.5) * 40.0));
                _ent.setYBodyRot(_ent.getYRot());
                _ent.setYHeadRot(_ent.getYRot());
                _ent.yRotO = _ent.getYRot();
                _ent.xRotO = _ent.getXRot();
                if (_ent instanceof LivingEntity) {
                    LivingEntity _entity = (LivingEntity)_ent;
                    _entity.yBodyRotO = _entity.getYRot();
                    _entity.yHeadRotO = _entity.getYRot();
                }
                _ent = entity;
                _ent.teleportTo(x + (Math.random() - 0.5) * 0.1, y - 0.03, z + (Math.random() - 0.5) * 0.1);
                if (_ent instanceof ServerPlayer) {
                    ServerPlayer _serverPlayer = (ServerPlayer)_ent;
                    _serverPlayer.connection.teleport(x + (Math.random() - 0.5) * 0.1, y - 0.03, z + (Math.random() - 0.5) * 0.1, _ent.getYRot(), _ent.getXRot());
                }
                if (entity instanceof InfinityGolemEntity) {
                    ((InfinityGolemEntity)entity).setAnimation("died");
                }
            }
        }
    }
}

