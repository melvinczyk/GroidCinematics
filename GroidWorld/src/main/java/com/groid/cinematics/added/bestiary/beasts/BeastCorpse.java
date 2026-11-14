/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.StringTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.tags.FluidTags
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityDimensions
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.RecordItem
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.entity.PartEntity
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import com.groid.cinematics.added.bestiary.beasts.Beasts;
import com.groid.cinematics.added.bestiary.v21.SyncBuilder;
import com.groid.cinematics.added.bestiary.v21.V;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;

public class BeastCorpse
extends Entity {
    private static final EntityDataAccessor<String> KIND = SynchedEntityData.defineId(BeastCorpse.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> LOOTED = SynchedEntityData.defineId(BeastCorpse.class, (EntityDataSerializer)EntityDataSerializers.INT);
    public static final int CRUMBLE = 60;
    private final List<ItemStack> loot = new ArrayList<ItemStack>();
    private final Part[] parts = new Part[]{new Part(this, 2.6f, 1.8f, 6.2, 0.0), new Part(this, 3.6f, 2.4f, -3.6, 0.0), new Part(this, 2.6f, 1.6f, -7.4, 0.6)};
    public static final String DISCS = "bestiary_discs_looted";

    public BeastCorpse(EntityType<? extends BeastCorpse> type, Level level) {
        super(type, level);
        this.setId(ENTITY_COUNTER.getAndAdd(this.parts.length + 1) + 1);
    }

    public boolean isMultipartEntity() {
        return true;
    }

    public PartEntity<?>[] getParts() {
        return this.parts;
    }

    public void setId(int id) {
        super.setId(id);
        for (int i = 0; i < this.parts.length; ++i) {
            this.parts[i].setId(id + i + 1);
        }
    }

    boolean long_() {
        return "ice_colossus".equals(this.kind());
    }

    public static void leave(LivingEntity beast, String kind, List<ItemStack> loot) {
        Level level = beast.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel l = (ServerLevel)level;
        BeastCorpse c = (BeastCorpse)Beasts.CORPSE.get().create((Level)l);
        if (c == null) {
            return;
        }
        c.entityData.set(KIND, kind);
        c.moveTo(beast.getX(), beast.getY(), beast.getZ(), beast.getYRot(), 0.0f);
        c.loot.addAll(loot);
        c.refreshDimensions();
        for (Part p : c.parts) {
            p.refreshDimensions();
            p.place();
        }
        l.addFreshEntity((Entity)c);
    }

    protected void defineSynchedData() {
        SyncBuilder b = new SyncBuilder(this.entityData);
        b.define(KIND, "");
        b.define(LOOTED, -1);
    }

    public String kind() {
        return (String)this.entityData.get(KIND);
    }

    public float looted(float pt) {
        int at = (Integer)this.entityData.get(LOOTED);
        return at < 0 ? -1.0f : (float)(this.tickCount - at) + pt;
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (KIND.equals(key)) {
            this.refreshDimensions();
            for (Part p : this.parts) {
                p.refreshDimensions();
            }
        }
    }

    public EntityDimensions getDimensions(Pose pose) {
        return switch (this.kind()) {
            case "sand_maw" -> EntityDimensions.fixed((float)3.5f, (float)1.8f);
            case "ice_colossus" -> EntityDimensions.fixed((float)4.6f, (float)2.6f);
            case "deep_mother" -> EntityDimensions.fixed((float)5.0f, (float)2.5f);
            case "ember_heart" -> EntityDimensions.fixed((float)4.0f, (float)2.5f);
            case "trap_crown" -> EntityDimensions.fixed((float)4.5f, (float)2.0f);
            default -> EntityDimensions.fixed((float)2.0f, (float)1.0f);
        };
    }

    public boolean isPickable() {
        return !this.isRemoved();
    }

    public boolean canBeCollidedWith() {
        return this.looted(0.0f) < 0.0f;
    }

    public boolean hurt(DamageSource src, float amount) {
        return false;
    }

    private ParticleOptions dust() {
        return switch (this.kind()) {
            case "sand_maw" -> BeastFx.SAND.get().of(14204036, 1.3f);
            case "ice_colossus" -> BeastFx.FROST.get().of(0xDFF6FF, 1.1f);
            case "deep_mother" -> BeastFx.SPRAY.get().of(0xE6F6FF, 1.0f);
            case "trap_crown" -> BeastFx.DUST.get().of(6982190, 1.4f);
            default -> BeastFx.SMOKE.get().of(3814968, 2.5f);
        };
    }

    static void tookDisc(Player player, ItemStack disc) {
        CompoundTag kept = player.getPersistentData().getCompound("PlayerPersisted");
        ListTag discs = kept.getList(DISCS, 8);
        String id = BuiltInRegistries.ITEM.getKey(disc.getItem()).toString();
        for (int i = 0; i < discs.size(); ++i) {
            if (!discs.getString(i).equals(id)) continue;
            return;
        }
        discs.add(StringTag.valueOf((String)id));
        kept.put(DISCS, (Tag)discs);
        player.getPersistentData().put("PlayerPersisted", (Tag)kept);
    }

    public InteractionResult interact(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || this.looted(0.0f) >= 0.0f) {
            return InteractionResult.PASS;
        }
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return InteractionResult.SUCCESS;
        }
        ServerLevel l = (ServerLevel)level;
        for (ItemStack s : this.loot) {
            if (s.getItem() instanceof RecordItem) {
                BeastCorpse.tookDisc(player, s);
            }
            if (player.getInventory().add(s.copy())) continue;
            player.drop(s.copy(), false);
        }
        this.loot.clear();
        this.entityData.set(LOOTED, this.tickCount);
        l.sendParticles((ParticleOptions)BeastFx.SPARK.get().of(0xFFF0B0, 1.0f), this.getX(), this.getY() + 1.0, this.getZ(), 30, 1.0, 0.6, 1.0, 0.12);
        l.sendParticles(this.dust(), this.getX(), this.getY() + 1.0, this.getZ(), 80, (double)(this.getBbWidth() / 2.0f), 0.8, (double)(this.getBbWidth() / 2.0f), 0.02);
        l.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.NEUTRAL, 2.0f, 0.6f);
        l.playSound(null, this.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.NEUTRAL, 1.0f, 0.7f);
        return InteractionResult.CONSUME;
    }

    public void tick() {
        super.tick();
        for (Part p : this.parts) {
            p.place();
        }
        if ("deep_mother".equals(this.kind()) && !this.level().isClientSide) {
            this.float_();
        }
        if (!this.level().isClientSide) {
            Level level;
            float l = this.looted(0.0f);
            if (l >= 0.0f && (level = this.level()) instanceof ServerLevel) {
                ServerLevel s = (ServerLevel)level;
                if (this.tickCount % 3 == 0) {
                    s.sendParticles(this.dust(), this.getX(), this.getY() + 0.8, this.getZ(), 6, (double)(this.getBbWidth() / 2.0f), 0.5, (double)(this.getBbWidth() / 2.0f), 0.01);
                }
                if (l > 60.0f) {
                    this.discard();
                }
            } else if (this.tickCount % 40 == 0 && (level = this.level()) instanceof ServerLevel) {
                ServerLevel s = (ServerLevel)level;
                s.sendParticles((ParticleOptions)BeastFx.SPARK.get().of(0xFFF0B0, 0.9f), this.getX() + (this.random.nextDouble() - 0.5) * (double)this.getBbWidth(), this.getY() + (double)this.getBbHeight() * 0.8, this.getZ() + (this.random.nextDouble() - 0.5) * (double)this.getBbWidth(), 1, 0.0, 0.05, 0.0, 0.01);
            }
        }
    }

    private void float_() {
        BlockPos top = BlockPos.containing((double)this.getX(), (double)(this.getY() + (double)this.getBbHeight() * 0.7), (double)this.getZ());
        if (this.level().getFluidState(top).is(FluidTags.WATER)) {
            this.setPos(this.getX(), this.getY() + 0.12, this.getZ());
        } else if (!this.level().getFluidState(BlockPos.containing((double)this.getX(), (double)(this.getY() + (double)this.getBbHeight() * 0.3), (double)this.getZ())).is(FluidTags.WATER) && this.level().getFluidState(this.blockPosition().below()).is(FluidTags.WATER)) {
            this.setPos(this.getX(), this.getY() - 0.05, this.getZ());
        }
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(KIND, tag.getString("Kind"));
        this.loot.clear();
        for (Tag t : tag.getList("Loot", 10)) {
            V.parseStack(null, t).ifPresent(this.loot::add);
        }
        if (tag.getBoolean("Looted")) {
            this.entityData.set(LOOTED, this.tickCount);
        }
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putString("Kind", this.kind());
        ListTag l = new ListTag();
        for (ItemStack s : this.loot) {
            if (s.isEmpty()) continue;
            l.add(s.save(new CompoundTag()));
        }
        tag.put("Loot", (Tag)l);
        tag.putBoolean("Looted", this.looted(0.0f) >= 0.0f);
    }

    static final class Part
    extends PartEntity<BeastCorpse> {
        private final EntityDimensions size;
        private final double ahead;
        private final double side;

        Part(BeastCorpse parent, float w, float h, double ahead, double side) {
            super(parent);
            this.size = EntityDimensions.scalable((float)w, (float)h);
            this.ahead = ahead;
            this.side = side;
            this.refreshDimensions();
        }

        void place() {
            BeastCorpse c = (BeastCorpse)this.getParent();
            Vec3 f = Vec3.directionFromRotation((float)0.0f, (float)c.getYRot());
            Vec3 at = c.position().add(f.scale(this.ahead)).add(new Vec3(f.z, 0.0, -f.x).scale(this.side));
            this.setPos(at.x, c.getY(), at.z);
            this.xo = this.xOld = this.getX();
            this.yo = this.yOld = this.getY();
            this.zo = this.zOld = this.getZ();
        }

        public boolean isPickable() {
            return ((BeastCorpse)this.getParent()).long_() && ((BeastCorpse)this.getParent()).looted(0.0f) < 0.0f;
        }

        public InteractionResult interact(Player player, InteractionHand hand) {
            return ((BeastCorpse)this.getParent()).interact(player, hand);
        }

        public boolean hurt(DamageSource src, float amount) {
            return false;
        }

        public boolean is(Entity e) {
            return this == e || this.getParent() == e;
        }

        public EntityDimensions getDimensions(Pose pose) {
            return ((BeastCorpse)this.getParent()).long_() ? this.size : EntityDimensions.fixed((float)0.01f, (float)0.01f);
        }

        public boolean shouldBeSaved() {
            return false;
        }

        protected void defineSynchedData() {
            SyncBuilder b = new SyncBuilder(this.entityData);
        }

        protected void readAdditionalSaveData(CompoundTag tag) {
        }

        protected void addAdditionalSaveData(CompoundTag tag) {
        }
    }
}

