package com.groid.cinematics.added.devourer.entity.projectile;

import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import com.groid.cinematics.added.devourer.registry.ModDamageTypes;
import com.groid.cinematics.added.devourer.registry.ModEffects;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class DogFireballEntity
extends Projectile {
    private static final int LIFETIME_TICKS = 140;
    private static final Map<ResourceKey<Level>, LinkedHashSet<DogFireballEntity>> LIVE_PER_LEVEL = new HashMap<ResourceKey<Level>, LinkedHashSet<DogFireballEntity>>();

    public DogFireballEntity(EntityType<? extends DogFireballEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    protected void defineSynchedData() {
    }

    public void tick() {
        super.tick();
        Vec3 delta = this.getDeltaMovement();
        this.setPos(this.getX() + delta.x, this.getY() + delta.y, this.getZ() + delta.z);
        if (this.level().isClientSide) {
            return;
        }
        if (this.tickCount > 140) {
            this.discard();
            return;
        }
        AABB sweep = this.getBoundingBox().expandTowards(delta).inflate(0.3);
        List<LivingEntity> victims = this.level().getEntitiesOfClass(LivingEntity.class, sweep, e -> e != this.getOwner() && !DevourerHeadEntity.isBossPart((Entity)e) && e.isAlive());
        for (LivingEntity victim : victims) {
            float f;
            float damage = ((Double)DogConfig.COMMON.fireballDamage.get()).floatValue();
            Entity entity = this.getOwner();
            if (entity instanceof DevourerHeadEntity) {
                DevourerHeadEntity devourer = (DevourerHeadEntity)entity;
                f = devourer.damageMultiplier();
            } else {
                f = DevourerHeadEntity.globalDamageMultiplier();
            }
            if (!victim.hurt(ModDamageTypes.fireball(this.level(), this.getOwner()), damage *= f)) continue;
            victim.addEffect(new MobEffectInstance((MobEffect)ModEffects.COSMIC_FLAME.get(), ((Integer)DogConfig.COMMON.cosmicFlameDurationTicks.get()).intValue()));
            if (victim instanceof Player && (entity = this.getOwner()) instanceof DevourerHeadEntity) {
                DevourerHeadEntity taunter = (DevourerHeadEntity)entity;
                taunter.onDealtPlayerDamage();
            }
            this.discard();
            return;
        }
    }

    public boolean isPickable() {
        return false;
    }

    public boolean shouldRenderAtSqrDistance(double distanceSqr) {
        return distanceSqr < 65536.0;
    }

    protected boolean canHitEntity(Entity entity) {
        return false;
    }

    public static int liveCount(Level level) {
        LinkedHashSet<DogFireballEntity> live = LIVE_PER_LEVEL.get(level.dimension());
        return live == null ? 0 : live.size();
    }

    public static void makeRoomFor(Level level, int cap) {
        LinkedHashSet<DogFireballEntity> live = LIVE_PER_LEVEL.get(level.dimension());
        while (live != null && live.size() >= cap && !live.isEmpty()) {
            DogFireballEntity oldest = (DogFireballEntity)(live.iterator().next());
            live.remove(oldest);
            oldest.discard();
        }
    }

    public void onAddedToWorld() {
        super.onAddedToWorld();
        if (!this.level().isClientSide) {
            LIVE_PER_LEVEL.computeIfAbsent((ResourceKey<Level>)this.level().dimension(), key -> new LinkedHashSet()).add(this);
        }
    }

    public void onRemovedFromWorld() {
        super.onRemovedFromWorld();
        if (this.level().isClientSide) {
            return;
        }
        LinkedHashSet<DogFireballEntity> live = LIVE_PER_LEVEL.get(this.level().dimension());
        if (live != null) {
            live.remove(this);
            if (live.isEmpty()) {
                LIVE_PER_LEVEL.remove(this.level().dimension());
            }
        }
    }
}

