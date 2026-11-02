package com.groid.cinematics.added.archaion.entities.ai.actions;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.api.entity.ManagedAction;
import com.groid.cinematics.added.archaion.entities.LODFallingBlock;
import com.groid.cinematics.added.archaion.entities.LastOfDeepslate;
import com.groid.cinematics.added.archaion.entities.ai.ACEntity;
import com.groid.cinematics.added.archaion.registry.ACSounds;
import java.util.List;
import com.groid.cinematics.added.archaion.fx.AAALevel;
import com.groid.cinematics.added.archaion.fx.ParticleEmitterInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class LODSmashGroundAction
extends ManagedAction<LastOfDeepslate> {
    public LODSmashGroundAction(LastOfDeepslate entity) {
        super(entity);
    }

    @Override
    public boolean canStart() {
        LivingEntity target = ((LastOfDeepslate)this.entity).getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (((LastOfDeepslate)this.entity).getY() + 3.0 < target.getY()) {
            return false;
        }
        float r = 1.5f;
        if (((LastOfDeepslate)this.entity).getArchaicSystem().getPhasesTriggered() >= 1) {
            r = 8.0f;
        }
        return ((LastOfDeepslate)this.entity).distanceTo((Entity)target) <= ((LastOfDeepslate)this.entity).getBbWidth() * r;
    }

    @Override
    public void onStart() {
        this.timer = 0;
        ((LastOfDeepslate)this.entity).smashGroundAnim.start();
        ((LastOfDeepslate)this.entity).playSound((SoundEvent)ACSounds.LOD_ACTION_START.get(), 3.0f, 1.0f);
    }

    @Override
    public boolean onTick() {
        boolean isHard;
        ++this.timer;
        Difficulty difficulty = ((LastOfDeepslate)this.entity).level().getDifficulty();
        boolean bl = isHard = difficulty == Difficulty.HARD;
        if (this.timer == 27) {
            this.applySmashDamage(isHard ? 1.075f : 1.0f);
        }
        if (this.timer > 18 && ((LastOfDeepslate)this.entity).getTarget() != null) {
            ((LastOfDeepslate)this.entity).getLookControl().setLookAt((Entity)((LastOfDeepslate)this.entity).getTarget(), 30.0f, 30.0f);
        }
        return this.timer < (isHard ? 50 : 60);
    }

    private void applyBlockFalling() {
        Level level = ((LastOfDeepslate)this.entity).level();
        BlockPos basePos = ((LastOfDeepslate)this.entity).blockPosition();
        int hRad = 32;
        int scanRange = 64;
        for (int xx = -hRad; xx <= hRad; ++xx) {
            for (int zz = -hRad; zz <= hRad; ++zz) {
                int x = basePos.getX() + xx;
                int z = basePos.getZ() + zz;
                BlockPos.MutableBlockPos scanPos = new BlockPos.MutableBlockPos(x, basePos.getY(), z);
                boolean found = false;
                for (int i = 0; i < scanRange; ++i) {
                    scanPos.move(Direction.UP);
                    if (level.isEmptyBlock((BlockPos)scanPos)) continue;
                    found = true;
                    break;
                }
                if (!found || !((double)level.getRandom().nextFloat() < 0.01)) continue;
                BlockPos fallingPos = scanPos.immutable();
                LODFallingBlock.spawn((ServerLevel)level, level.getBlockState(fallingPos), new Vec3((double)fallingPos.getX() + 0.5, (double)fallingPos.getY() - 0.5, (double)fallingPos.getZ() + 0.5), this.entity);
                BlockPos.MutableBlockPos groundPos = new BlockPos.MutableBlockPos(x, basePos.getY(), z);
                while (level.isEmptyBlock((BlockPos)groundPos) && groundPos.getY() > level.getMinBuildHeight()) {
                    groundPos.move(Direction.DOWN);
                }
                ParticleEmitterInfo info = new ParticleEmitterInfo(Archaion.prefix("lod_falling_block_indicator"));
                AAALevel.addParticle((Level)level, (ParticleEmitterInfo)info.position(Vec3.atBottomCenterOf((Vec3i)groundPos)).scale(1.5f));
            }
        }
    }

    private void applySmashDamage(float attackMultiplier) {
        Level level = ((LastOfDeepslate)this.entity).level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        ((LastOfDeepslate)this.entity).playSound((SoundEvent)ACSounds.LOD_SMASH.get(), 3.0f, 1.0f);
        if (((LastOfDeepslate)this.entity).getArchaicSystem().getPhasesTriggered() >= 1) {
            this.applyBlockFalling();
        }
        float yaw = ((LastOfDeepslate)this.entity).getYHeadRot() * ((float)Math.PI / 180);
        Vec3 flatLook = new Vec3((double)(-Mth.sin((float)yaw)), 0.0, (double)Mth.cos((float)yaw));
        Vec3 center = ((LastOfDeepslate)this.entity).position().add(flatLook.yRot(0.1308997f).scale(7.5));
        ParticleEmitterInfo info = new ParticleEmitterInfo(Archaion.prefix("lod_boom_ground"));
        AAALevel.addParticle((Level)serverLevel, (ParticleEmitterInfo)info.position(center.add(0.0, 0.2, 0.0)).scale(3.0f));
        AABB area = AABB.ofSize((Vec3)center, (double)9.0, (double)6.0, (double)9.0);
        List<LivingEntity> targets = ((LastOfDeepslate)this.entity).level().getEntitiesOfClass(LivingEntity.class, area, e -> e != this.entity && e.isAlive() && ((LastOfDeepslate)this.entity).canAttack((LivingEntity)e));
        for (LivingEntity target : targets) {
            if (!((LastOfDeepslate)this.entity).attackTarget((Entity)target, attackMultiplier, ACEntity.Operation.MULTIPLY)) continue;
            Vec3 knockback = target.position().subtract(center).normalize().scale(1.5).add(0.0, 0.35, 0.0);
            target.setDeltaMovement(target.getDeltaMovement().add(knockback));
            target.hurtMarked = true;
        }
    }

    @Override
    public void onStop() {
        ((LastOfDeepslate)this.entity).smashGroundAnim.stop();
    }
}

