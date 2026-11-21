package com.groid.cinematics.added.archaion.entities;

import com.mojang.serialization.DynamicOps;
import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.registry.ACEntityTypes;
import com.groid.cinematics.added.archaion.registry.ACSounds;
import com.groid.cinematics.added.archaion.fx.AAALevel;
import com.groid.cinematics.added.archaion.fx.ParticleEmitterInfo;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class LODFallingBlock
extends Entity {
    private BlockState blockState = Blocks.SAND.defaultBlockState();
    private Entity owner;
    private boolean dealtDamage;
    private int time;
    private double gravity = 0.06;

    public LODFallingBlock(EntityType<? extends LODFallingBlock> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    public static void spawn(ServerLevel level, BlockState state, Vec3 pos, Entity owner) {
        LODFallingBlock entity = (LODFallingBlock)((EntityType)ACEntityTypes.LOD_FALLING_BLOCK.get()).create((Level)level);
        entity.blockState = state;
        entity.owner = owner;
        entity.gravity = 0.04 + level.getRandom().nextDouble() * 0.15;
        entity.setPos(pos);
        entity.setDeltaMovement(Vec3.ZERO);
        entity.xo = pos.x;
        entity.yo = pos.y;
        entity.zo = pos.z;
        level.addFreshEntity((Entity)entity);
    }

    public BlockState getBlockState() {
        return this.blockState;
    }

    
    protected void defineSynchedData() {
    }

    public void readAdditionalSaveData(CompoundTag input) {
        this.blockState = NbtUtils.readBlockState(this.level().holderLookup(net.minecraft.core.registries.Registries.BLOCK), input.getCompound("BlockState"));
        this.time = input.getInt("Time");
    }

    public void addAdditionalSaveData(CompoundTag output) {
        output.put("BlockState", NbtUtils.writeBlockState(this.blockState));
        output.putInt("Time", this.time);
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket((Entity)this, Block.getId((BlockState)this.getBlockState()));
    }

    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        this.blockState = Block.stateById((int)packet.getData());
        this.blocksBuilding = true;
    }

    public void tick() {
        if (this.blockState.isAir()) {
            this.discard();
        } else {
            ++this.time;
            if (!this.isNoGravity()) { this.setDeltaMovement(this.getDeltaMovement().add(0.0, -this.gravity, 0.0)); }
            this.move(MoverType.SELF, this.getDeltaMovement());
            if (!this.level().isClientSide() && (this.onGround() || this.time > 600)) {
                this.damageArea();
                this.discard();
            }
            this.setDeltaMovement(this.getDeltaMovement().scale(0.98));
        }
    }

    public boolean hurt(DamageSource source, float damage) {
        return false;
    }

    private void damageArea() {
        if (this.dealtDamage) {
            return;
        }
        this.dealtDamage = true;
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        Entity cause = this.owner != null ? this.owner : this;
        this.playSound((SoundEvent)ACSounds.LOD_BLOCK_FALL.get(), 1.0f, 0.4f + this.random.nextFloat() * 0.2f);
        AABB area = this.getBoundingBox().inflate(2.0, 1.0, 2.0);
        for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, area, e -> e != cause && e.isAlive() && this.canTarget((LivingEntity)e))) {
            target.hurt(serverLevel.damageSources().explosion((Entity)cause, (Entity)cause), 25.0f);
        }
        ParticleEmitterInfo info = new ParticleEmitterInfo(Archaion.prefix("lod_falling_block"));
        AAALevel.addParticle((Level)serverLevel, (ParticleEmitterInfo)info.position(this.position().add(0.0, 1.0, 0.0)).scale(2.5f));
    }

    private boolean canTarget(LivingEntity target) {
        Entity entity = this.owner;
        if (entity instanceof Mob) {
            Mob mob = (Mob)entity;
            return mob.canAttack(target);
        }
        return true;
    }
}

