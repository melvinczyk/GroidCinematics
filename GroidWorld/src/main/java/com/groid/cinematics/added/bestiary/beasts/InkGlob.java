/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.tags.FluidTags
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.beasts.Area;
import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import com.groid.cinematics.added.bestiary.beasts.BeastSounds;
import com.groid.cinematics.added.bestiary.beasts.Beasts;
import com.groid.cinematics.added.bestiary.beasts.DeepMother;
import com.groid.cinematics.added.bestiary.beasts.Shots;
import com.groid.cinematics.added.bestiary.v21.SyncBuilder;
import com.groid.cinematics.added.bestiary.v21.V;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class InkGlob
extends Entity {
    private static final float GRAVITY = 0.05f;
    private int owner = -1;
    private int phase = 1;

    public InkGlob(EntityType<? extends InkGlob> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    static void spit(ServerLevel level, DeepMother mother, Vec3 from, Vec3 to, int flight, int phase) {
        InkGlob g = (InkGlob)Beasts.INK_GLOB.get().create((Level)level);
        if (g == null) {
            return;
        }
        g.owner = mother.getId();
        g.phase = phase;
        g.setPos(from);
        Vec3 d = to.subtract(from);
        boolean wet = level.getFluidState(BlockPos.containing((Position)from)).is(FluidTags.WATER);
        g.setDeltaMovement(d.x / (double)flight, (d.y + (wet ? 0.0 : (double)0.025f * (double)flight * (double)flight)) / (double)flight, d.z / (double)flight);
        level.addFreshEntity((Entity)g);
        Area.circle(to, 2.6f).show(level, flight, 3153984);
    }

    protected void defineSynchedData() {
        SyncBuilder b = new SyncBuilder(this.entityData);
    }

    public void tick() {
        boolean struck;
        super.tick();
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel level2 = (ServerLevel)level;
        Vec3 p = this.position();
        Vec3 v = this.getDeltaMovement();
        Vec3 n = p.add(v);
        boolean wet = level2.getFluidState(this.blockPosition()).is(FluidTags.WATER);
        BlockHitResult hit = level2.clip(new ClipContext(p, n, ClipContext.Block.COLLIDER, wet ? ClipContext.Fluid.NONE : ClipContext.Fluid.ANY, (Entity)this));
        boolean bl = struck = hit.getType() != HitResult.Type.MISS;
        if (!struck) {
            for (LivingEntity e2 : level2.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().expandTowards(v).inflate(0.5), e -> !(e instanceof DeepMother))) {
                Player pl;
                if (e2 instanceof Player && ((pl = (Player)e2).isCreative() || pl.isSpectator())) continue;
                if (Shots.shielded(e2, p.subtract(v.scale(3.0)))) {
                    BeastFx.burst(level2, BeastFx.INK, 1706526, 1.4f, p, 16, 0.4, 0.2, 0.2);
                    this.discard();
                    return;
                }
                struck = true;
                break;
            }
        }
        if (!struck && Shots.shotDown(level2, n, 0.9)) {
            BeastFx.burst(level2, BeastFx.INK, 1706526, 1.6f, n, 20, 0.5, 0.3, 0.2);
            this.discard();
            return;
        }
        if (struck || this.tickCount > 120) {
            this.burst(level2, struck && hit.getType() != HitResult.Type.MISS ? hit.getLocation() : n);
            return;
        }
        this.setPos(n);
        this.setDeltaMovement(v.x * 0.995, v.y - (double)(wet ? 0.0f : 0.05f), v.z * 0.995);
        BeastFx.one(level2, BeastFx.INK, 1706526, 2.6f, n, Vec3.ZERO);
        BeastFx.burst(level2, BeastFx.INK, 2757680, 1.0f, n, 2, 0.25, 0.01, 0.0);
    }

    private void burst(ServerLevel level, Vec3 at) {
        Entity m = level.getEntity(this.owner);
        for (LivingEntity e2 : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(2.8, 2.0, 2.8), e -> !(e instanceof DeepMother))) {
            DamageSource damageSource;
            Player pl;
            if (e2 instanceof Player && ((pl = (Player)e2).isCreative() || pl.isSpectator()) || e2.distanceToSqr(at) > 7.839999999999999) continue;
            if (m instanceof LivingEntity) {
                LivingEntity l = (LivingEntity)m;
                damageSource = this.damageSources().mobAttack(l);
            } else {
                damageSource = this.damageSources().generic();
            }
            e2.hurt(damageSource, (float)(4 + this.phase));
            e2.addEffect(new MobEffectInstance(V.effect(Beasts.INKED), 140 + 30 * this.phase));
        }
        BeastFx.burst(level, BeastFx.INK, 1706526, 2.2f, at.add(0.0, 0.3, 0.0), 36, 1.0, 0.2, 0.35);
        BeastFx.burst(level, BeastFx.INK, 3808840, 1.4f, at.add(0.0, 0.1, 0.0), 20, 1.8, 0.05, 0.05);
        level.playSound(null, at.x, at.y, at.z, BeastSounds.INK_SPLAT.get(), SoundSource.HOSTILE, 2.5f, 0.9f + this.random.nextFloat() * 0.2f);
        this.discard();
    }

    public boolean shouldBeSaved() {
        return false;
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}

