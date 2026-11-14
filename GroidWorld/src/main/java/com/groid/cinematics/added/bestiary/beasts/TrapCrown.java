/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.FloatTag
 *  net.minecraft.nbt.ListTag
 *  net.minecraft.nbt.NbtUtils
 *  net.minecraft.nbt.Tag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.tags.DamageTypeTags
 *  net.minecraft.util.Mth
 *  net.minecraft.world.BossEvent$BossBarColor
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.damagesource.DamageTypes
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Display$BlockDisplay
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.Entity$RemovalReason
 *  net.minecraft.world.entity.EntityDimensions
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.entity.ai.attributes.AttributeSupplier$Builder
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.item.ItemEntity
 *  net.minecraft.world.entity.monster.Monster
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.entity.projectile.AbstractArrow
 *  net.minecraft.world.entity.projectile.Projectile
 *  net.minecraft.world.entity.projectile.ThrownTrident
 *  net.minecraft.world.item.AxeItem
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.Items
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.minecraft.world.phys.shapes.VoxelShape
 *  net.minecraftforge.entity.PartEntity
 *  org.joml.Quaternionf
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.ability.PowerBlock;
import com.groid.cinematics.added.bestiary.beasts.AcidBlob;
import com.groid.cinematics.added.bestiary.beasts.AcidSplat;
import com.groid.cinematics.added.bestiary.beasts.Area;
import com.groid.cinematics.added.bestiary.beasts.Beast;
import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import com.groid.cinematics.added.bestiary.beasts.BeastPart;
import com.groid.cinematics.added.bestiary.beasts.BeastSounds;
import com.groid.cinematics.added.bestiary.beasts.Beasts;
import com.groid.cinematics.added.bestiary.beasts.CrownRoot;
import com.groid.cinematics.added.bestiary.beasts.HollowFlora;
import com.groid.cinematics.added.bestiary.beasts.RootFx;
import com.groid.cinematics.added.bestiary.v21.SyncBuilder;
import com.groid.cinematics.added.bestiary.v21.V;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.entity.PartEntity;
import org.joml.Quaternionf;

public class TrapCrown
extends Beast {
    public static final String NAME = "trap_crown";
    public static final int IDLE = 0;
    public static final int SNAP = 1;
    public static final int LASH = 2;
    public static final int SPIT = 3;
    public static final int SPORES = 4;
    public static final int TRIPLE = 5;
    public static final int HOLD = 6;
    public static final int ROAR = 7;
    public static final int BURROW = 8;
    public static final int EMERGE = 9;
    public static final int ROOT_LINE = 10;
    public static final int ROOT_RING = 11;
    public static final int POLLEN = 12;
    public static final int POLLEN_HIT = 24;
    public static final int POLLEN_T = 50;
    public static final int POLLEN_LAST = 140;
    private static final float POLLEN_R = 9.0f;
    public static final int SINK_T = 16;
    public static final int TRAVEL_T = 46;
    public static final int EMERGE_T = 30;
    public static final int LINE_ON = 16;
    public static final int LINE_T = 52;
    public static final int RING_ON = 18;
    public static final int RING_T = 40;
    public static final int SNAP_LOCK = 10;
    public static final int SNAP_STILL = 15;
    public static final int SNAP_HIT = 22;
    public static final int SNAP_UP = 44;
    public static final int SNAP_T = 54;
    public static final int LASH_RISE = 14;
    public static final int LASH_HIT = 18;
    public static final int LASH_T = 34;
    public static final int SPIT_ON = 16;
    public static final int SPIT_T = 44;
    public static final int SPORE_HIT = 26;
    public static final int SPORE_T = 46;
    public static final int TRIPLE_GAP = 14;
    public static final int TRIPLE_T = 82;
    public static final int HOLD_T = 70;
    public static final int ROAR_T = 44;
    private static final int SAP = 11846202;
    private static final int LEAF = 6195758;
    private static final int SPORE = 14080106;
    private static final int ACID = 10288954;
    public static final float LASH_R = 6.4f;
    private static final float SPORE_R = 7.5f;
    private static final float REACH = 11.0f;
    public static final double[][] HEAD = new double[][]{{0.0, 5.36, 0.59}, {-2.67, 3.47, 1.08}, {2.8, 2.97, 0.95}};
    public static final float[] HEAD_YAW = new float[]{0.0f, -28.8f, 31.0f};
    public static final float[] TRAP_L = new float[]{1.9f, 1.5f, 1.5f};
    private static final EntityDataAccessor<Integer> ACTIVE = SynchedEntityData.defineId(TrapCrown.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> AIM_D = SynchedEntityData.defineId(TrapCrown.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> AIM_Y = SynchedEntityData.defineId(TrapCrown.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> CUT = SynchedEntityData.defineId(TrapCrown.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private final float[] headHurt = new float[3];
    private int regrowNext = -1;
    private int regrowAt = -1;
    private int pollenUntil = -1;
    @Nullable
    private BlockPos regrowBud;
    private final Map<UUID, Integer> drowsy = new HashMap<UUID, Integer>();
    private final BeastPart[] heads = new BeastPart[]{new BeastPart((Mob)this, 2.2f, 1.8f, 1.25f), new BeastPart((Mob)this, 1.8f, 1.5f, 1.25f), new BeastPart((Mob)this, 1.8f, 1.5f, 1.25f)};
    private final BeastPart[] stalks = new BeastPart[]{new BeastPart((Mob)this, 1.0f, 1.6f, 0.8f), new BeastPart((Mob)this, 0.9f, 1.3f, 0.8f), new BeastPart((Mob)this, 0.9f, 1.3f, 0.8f)};
    private final BeastPart[] parts = new BeastPart[]{this.heads[0], this.heads[1], this.heads[2], this.stalks[0], this.stalks[1], this.stalks[2]};
    private int blows;
    private int last = -1;
    private int burrowAt = -1000;
    private boolean stuckHurt;
    private final int[] catchCd = new int[3];
    public final int[] caught = new int[]{-100, -100, -100};
    @Nullable
    private Vec3 home;
    @Nullable
    private Vec3 burrowTo;
    private final List<Object[]> tangled = new ArrayList<Object[]>();
    @Nullable
    private LivingEntity snapAt;
    private final List<Object[]> spikes = new ArrayList<Object[]>();
    @Nullable
    private Vec3 lock;
    private final Vec3[] tripleLock = new Vec3[3];
    @Nullable
    private LivingEntity held;
    private int heldHits;
    private final List<Object[]> clouds = new ArrayList<Object[]>();
    public static final double[][] ROOT = new double[][]{{0.0, 0.625, -0.125}, {-0.3125, 0.625, 0.125}, {0.3125, 0.625, 0.125}};
    public static final float[] FWD = new float[3];
    public static final float[] UP = new float[3];
    private static final double[][] SIDE = new double[3][2];
    public static final float SINK_DEPTH = 5.5f;
    public static final int[] TRIPLE_ORDER;

    public TrapCrown(EntityType<? extends TrapCrown> type, Level level) {
        super(type, level, BossEvent.BossBarColor.GREEN);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 380.0).add(Attributes.ARMOR, 6.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 64.0).add(Attributes.ATTACK_DAMAGE, 12.0).add(Attributes.MOVEMENT_SPEED, 0.0);
    }

    @Override
    protected void defineSynchedData() {
        SyncBuilder b = new SyncBuilder(this.entityData);
        super.defineSynchedData();
        b.define(ACTIVE, 0);
        b.define(AIM_D, Float.valueOf(4.0f));
        b.define(AIM_Y, Float.valueOf(-3.0f));
        b.define(CUT, 0);
    }

    @Override
    protected String name() {
        return NAME;
    }

    @Override
    protected void special() {
    }

    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable((float)3.6f, (float)3.4f);
    }

    @Override
    protected boolean wanders() {
        return false;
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

    public boolean cut(int k) {
        return ((Integer)this.entityData.get(CUT) & 1 << k) != 0;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Cut", ((Integer)this.entityData.get(CUT)).intValue());
    }

    public int active() {
        return (Integer)this.entityData.get(ACTIVE);
    }

    public float aimDist() {
        return ((Float)this.entityData.get(AIM_D)).floatValue();
    }

    public float aimDrop() {
        return ((Float)this.entityData.get(AIM_Y)).floatValue();
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Active")) {
            this.entityData.set(ACTIVE, tag.getInt("Active"));
        }
        if (tag.contains("Cut")) {
            this.entityData.set(CUT, tag.getInt("Cut"));
        }
        if (tag.contains("AimD")) {
            this.entityData.set(AIM_D, Float.valueOf(tag.getFloat("AimD")));
        }
        if (tag.contains("AimY")) {
            this.entityData.set(AIM_Y, Float.valueOf(tag.getFloat("AimY")));
        }
    }

    private Vec3 local(double x, double y, double z) {
        float a = this.getYRot() * ((float)Math.PI / 180);
        double lx = Math.cos(a);
        double lz = Math.sin(a);
        double fx = -Math.sin(a);
        double fz = Math.cos(a);
        return this.position().add(lx * x + fx * z, y, lz * x + fz * z);
    }

    private Vec3 hinge(int k) {
        return this.local(HEAD[k][0], HEAD[k][1], HEAD[k][2]);
    }

    private Vec3 facing(int k) {
        return Vec3.directionFromRotation((float)0.0f, (float)(this.getYRot() - HEAD_YAW[k]));
    }

    public static float fall(int k, float drop) {
        float want = UP[k] + drop;
        float best = 0.0f;
        float err = Float.MAX_VALUE;
        for (float a = 0.0f; a <= 1.6f; a += 0.02f) {
            float e = Math.abs(UP[k] * Mth.cos((float)a) - FWD[k] * Mth.sin((float)a) - want);
            if (!(e < err)) continue;
            err = e;
            best = a;
        }
        return best;
    }

    public static float ahead(int k, float a) {
        return FWD[k] * Mth.cos((float)a) + UP[k] * Mth.sin((float)a) - FWD[k];
    }

    public static float stretch(int k, float dist, float a) {
        return Mth.clamp((float)(dist - TrapCrown.ahead(k, a)), (float)0.0f, (float)3.2f);
    }

    public static float dive(int state, int active, int k, float t) {
        if (state == 1 || state == 6) {
            if (k != active) {
                return 0.0f;
            }
            if (state == 6) {
                return Mth.clamp((float)(1.0f - t / 14.0f), (float)0.35f, (float)1.0f);
            }
            return TrapCrown.snapDive(t);
        }
        if (state == 5) {
            return TrapCrown.snapDive(t - (float)(TRIPLE_ORDER[k] * 14));
        }
        return 0.0f;
    }

    public static float sunk(int state, float t) {
        if (state == 8) {
            return TrapCrown.smooth(t / 16.0f);
        }
        if (state == 9) {
            return 1.0f - TrapCrown.smooth((t - 2.0f) / 10.0f);
        }
        return 0.0f;
    }

    private static float snapDive(float t) {
        if (t < 15.0f) {
            return -0.25f * TrapCrown.smooth(t / 15.0f);
        }
        if (t < 18.0f) {
            return -0.25f;
        }
        if (t < 22.0f) {
            return -0.25f + 1.25f * TrapCrown.smooth((t - 22.0f + 4.0f) / 4.0f);
        }
        if (t < 44.0f) {
            return 1.0f;
        }
        return 1.0f - TrapCrown.smooth((t - 44.0f) / 10.0f);
    }

    static float smooth(float x) {
        x = Mth.clamp((float)x, (float)0.0f, (float)1.0f);
        return x * x * (3.0f - 2.0f * x);
    }

    private void placeParts() {
        float t = this.time(0.0f);
        for (int k = 0; k < 3; ++k) {
            float d = Math.max(0.0f, TrapCrown.dive(this.state(), this.active(), k, t));
            float a = TrapCrown.fall(k, this.aimDrop() + 0.9f) * d;
            Vec3 f = this.facing(k);
            Vec3 up = new Vec3(0.0, 1.0, 0.0);
            Vec3 root = this.local(ROOT[k][0] + SIDE[k][0], ROOT[k][1], ROOT[k][2] + SIDE[k][1]);
            double fw = (double)FWD[k] * Math.cos(a) + (double)UP[k] * Math.sin(a) + (double)(TrapCrown.stretch(k, this.aimDist(), TrapCrown.fall(k, this.aimDrop() + 0.9f)) * d);
            double uw = (double)UP[k] * Math.cos(a) - (double)FWD[k] * Math.sin(a);
            double tl = (double)TRAP_L[k] * 0.5;
            double ta = Math.min((double)a, Math.asin(Math.min(1.0, 0.9 / (double)TRAP_L[k])) + ((double)a - Math.asin(Math.min(1.0, 0.9 / (double)TRAP_L[k]))) * (double)(1.0f - d * d));
            Vec3 at = root.add(f.scale(fw + tl * Math.cos(ta))).add(up.scale(uw - tl * Math.sin(ta) - 0.7));
            if (d > 0.0f) {
                at = new Vec3(at.x, Math.max(at.y, this.hinge((int)k).y + (double)this.aimDrop() - 0.1), at.z);
            }
            Vec3 hingeAt = root.add(f.scale(fw)).add(up.scale(uw));
            Vec3 mid = root.add(hingeAt).scale(0.5);
            if (this.cut(k)) {
                at = mid = root;
            }
            Vec3 down = new Vec3(0.0, (double)(-5.5f * TrapCrown.sunk(this.state(), t)), 0.0);
            this.heads[k].place(at.add(down));
            this.stalks[k].centre(mid.add(down));
        }
    }

    public void aiStep() {
        super.aiStep();
        this.placeParts();
    }

    @Override
    public void tick() {
        super.tick();
        this.yBodyRot = this.yBodyRotO = this.getYRot();
        this.yHeadRot = this.yHeadRotO = this.getYRot();
        Level level = this.level();
        if (level instanceof ServerLevel) {
            ServerLevel l = (ServerLevel)level;
            this.catchArrows(l);
            this.clouds(l);
            this.pollen(l);
            this.regrow(l);
            this.spikes(l);
            this.tangled(l);
            if (this.home == null) {
                this.home = this.position();
            }
            if (this.isOnFire() && this.tickCount % 4 == 0) {
                BeastFx.burst(l, BeastFx.DUST, 6965802, 1.2f, this.position().add(0.0, 2.5, 0.0), 3, 2.5, 0.05, 0.06);
                BeastFx.burst(l, BeastFx.SMOKE, 3814962, 1.6f, this.position().add(0.0, 3.0, 0.0), 2, 2.0, 0.03, 0.08);
            }
            if (this.tickCount % 7 == 0 && this.isAlive()) {
                int k = this.random.nextInt(3);
                BeastFx.one(l, BeastFx.SPRAY, 13172570, 0.7f, this.hinge(k).add(this.facing(k).scale((double)TRAP_L[k] * 0.5)).add(0.0, -0.4, 0.0), new Vec3(0.0, -0.12, 0.0));
            }
        }
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        Level level;
        boolean hit;
        boolean shot;
        LivingEntity by;
        boolean axe;
        boolean fire = src.is(DamageTypeTags.IS_FIRE);
        Entity entity = src.getDirectEntity();
        boolean bl = axe = entity instanceof LivingEntity && (by = (LivingEntity)entity).getMainHandItem().getItem() instanceof AxeItem;
        if (TrapCrown.sunk(this.state(), this.time(0.0f)) > 0.6f && !src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        if (src.is(DamageTypes.IN_WALL)) {
            this.stuckHurt = true;
            return false;
        }
        if (!this.level().isClientSide && this.stuck(this.position())) {
            this.stuckHurt = true;
        }
        boolean bl2 = shot = src.getDirectEntity() instanceof Projectile && !fire;
        if (fire) {
            amount *= 1.6f;
        }
        if (axe) {
            amount *= 1.3f;
        }
        if (shot) {
            amount *= 0.6f;
        }
        if ((hit = super.hurt(src, amount)) && (level = this.level()) instanceof ServerLevel) {
            Vec3 at;
            ServerLevel l = (ServerLevel)level;
            Vec3 vec3 = at = src.getSourcePosition() != null ? src.getSourcePosition() : this.position().add(0.0, 2.0, 0.0);
            if (axe) {
                l.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_LEAVES.defaultBlockState()), at.x, at.y + 1.0, at.z, 18, 0.4, 0.4, 0.4, 0.1);
                l.playSound(null, BlockPos.containing((Position)at), SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.HOSTILE, 2.0f, 0.7f);
            }
            if (fire && this.tickCount % 8 == 0) {
                this.playSound(BeastSounds.CROWN_HURT.get(), 3.0f, 1.4f);
            }
            if (shot) {
                l.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.AZALEA_LEAVES.defaultBlockState()), at.x, at.y, at.z, 8, 0.2, 0.2, 0.2, 0.05);
            }
        }
        return hit;
    }

    @Override
    public boolean hurtPart(BeastPart part, DamageSource src, float amount) {
        Level level;
        boolean hit;
        boolean open;
        int k = 0;
        for (int i = 0; i < this.parts.length; ++i) {
            if (this.parts[i] != part) continue;
            k = i % 3;
        }
        boolean stalk = part != this.heads[k];
        float d = TrapCrown.dive(this.state(), this.active(), k, this.time(0.0f));
        boolean bl = open = !stalk && d > 0.9f && this.state() != 6;
        if (open) {
            amount *= 1.6f;
        }
        if ((hit = super.hurtPart(part, src, amount)) && k > 0 && !this.cut(k)) {
            int n = k;
            float f = this.headHurt[n] = this.headHurt[n] + amount;
            if (f > this.getMaxHealth() * 0.09f && (level = this.level()) instanceof ServerLevel) {
                ServerLevel l = (ServerLevel)level;
                this.cutOff(l, k);
                return true;
            }
        }
        if (hit && this.state() == 6 && k == this.active()) {
            ++this.heldHits;
        }
        if (hit && (open || this.state() == 6) && (level = this.level()) instanceof ServerLevel) {
            ServerLevel l = (ServerLevel)level;
            BeastFx.burst(l, BeastFx.SPRAY, 13172570, 1.4f, part.position().add(0.0, 0.6, 0.0), 16, 0.5, 0.25, 0.3);
            l.playSound(null, part.blockPosition(), BeastSounds.CROWN_HURT.get(), SoundSource.HOSTILE, 3.0f, 1.35f);
        }
        return hit;
    }

    @Override
    protected ParticleOptions blood() {
        return BeastFx.SPRAY.get().of(11846202, 1.1f);
    }

    @Override
    public int woundStyle() {
        return 1;
    }

    @Override
    protected SoundEvent dazeSound() {
        return BeastSounds.CROWN_CREAK.get();
    }

    @Override
    protected void dazedFx(ServerLevel level, int left) {
        super.dazedFx(level, left);
        if (left % 6 == 0) {
            BeastFx.burst(level, BeastFx.DUST, 6195758, 1.2f, this.position().add(0.0, 3.0, 0.0), 3, 2.5, 0.04, 0.02);
        }
    }

    @Override
    protected boolean canStagger() {
        return this.state() != 6 && this.state() != 7 && this.state() != 8 && this.state() != 9;
    }

    @Override
    protected void newPhase(ServerLevel level, int phase) {
        this.release();
        this.lock = null;
        this.go(7);
        if (phase == 2) {
            Vec3 dig = this.local(-0.78, 1.6, -1.7);
            level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()), dig.x, dig.y, dig.z, 30, 0.4, 0.4, 0.4, 0.2);
            for (int i = 0; i < 4; ++i) {
                ItemEntity item = new ItemEntity((Level)level, dig.x, dig.y, dig.z, new ItemStack((ItemLike)(i < 3 ? Items.BONE : Items.ROTTEN_FLESH)));
                item.setDeltaMovement(this.random.nextGaussian() * 0.15, 0.3, this.random.nextGaussian() * 0.15 - 0.2);
                level.addFreshEntity((Entity)item);
            }
            this.playSound(BeastSounds.CROWN_SPIT.get(), 5.0f, 0.5f);
        }
    }

    private int choose(LivingEntity target, int ph) {
        Player p;
        double d = this.flatDistance(target.position());
        boolean far = this.ranged((LivingEntity)(target instanceof Player ? (p = (Player)target) : null)) || d > 13.0;
        ArrayList m = new ArrayList();
        ArrayList w = new ArrayList();
        BiConsumer<Integer, Float> add = (s, x) -> {
            m.add(s);
            w.add(Float.valueOf(s == this.last ? x.floatValue() * 0.35f : x.floatValue()));
        };
        if (d < (double)6.4f) {
            add.accept(2, Float.valueOf(d < 3.5 ? 3.0f : 1.2f));
        }
        if (d < 12.5) {
            add.accept(1, Float.valueOf(2.2f));
        }
        add.accept(3, Float.valueOf(far ? 1.6f : 0.6f));
        add.accept(10, Float.valueOf(far ? 2.4f : (d > 5.0 ? 0.9f : 0.2f)));
        if (d < 5.5) {
            add.accept(11, Float.valueOf(d < 3.5 ? 2.6f : 1.4f));
        }
        if (far && this.tickCount - this.burrowAt > 400 && d > 9.0) {
            add.accept(8, Float.valueOf(2.2f));
        }
        if (ph >= 2) {
            add.accept(4, Float.valueOf(d < 7.5 ? 1.1f : 0.3f));
        }
        if (ph >= 3 && d < 12.5 && (Integer)this.entityData.get(CUT) == 0) {
            add.accept(5, Float.valueOf(1.6f));
        }
        if (ph >= 2 && d < 11.0 && this.tickCount > this.pollenUntil + 400) {
            add.accept(12, Float.valueOf(0.9f));
        }
        float sum = 0.0f;
        Iterator iterator = w.iterator();
        while (iterator.hasNext()) {
            float x2 = ((Float)iterator.next()).floatValue();
            sum += x2;
        }
        float roll = this.random.nextFloat() * sum;
        for (int i = 0; i < m.size(); ++i) {
            roll -= ((Float)w.get(i)).floatValue();
            if (!(roll <= 0.0f)) continue;
            this.last = (Integer)m.get(i);
            return this.last;
        }
        this.last = (Integer)m.get(m.size() - 1);
        return this.last;
    }

    private int headFor(LivingEntity target) {
        Vec3 to = target.position().subtract(this.position());
        float yaw = (float)(Mth.atan2((double)to.z, (double)to.x) * 57.2957763671875) - 90.0f;
        float rel = Mth.wrapDegrees((float)(this.getYRot() - yaw));
        if (rel > 22.0f && !this.cut(2)) {
            return 2;
        }
        if (rel < -22.0f && !this.cut(1)) {
            return 1;
        }
        return 0;
    }

    private void turnHead(int k, Vec3 p, float step) {
        Vec3 to = p.subtract(this.position());
        float want = (float)(Mth.atan2((double)to.z, (double)to.x) * 57.2957763671875) - 90.0f + HEAD_YAW[k];
        this.setYRot(this.getYRot() + Mth.clamp((float)Mth.wrapDegrees((float)(want - this.getYRot())), (float)(-step), (float)step));
    }

    private void aimAt(int k, Vec3 p) {
        Vec3 h = this.hinge(k);
        double dist = Math.min(11.0, Math.sqrt((p.x - h.x) * (p.x - h.x) + (p.z - h.z) * (p.z - h.z)));
        this.entityData.set(AIM_D, Float.valueOf((float)dist));
        this.entityData.set(AIM_Y, Float.valueOf((float)(p.y - h.y)));
    }

    private Vec3 mark(int k, LivingEntity target) {
        Vec3 h = this.hinge(k);
        Vec3 p = target.position();
        Vec3 flat = new Vec3(p.x - h.x, 0.0, p.z - h.z);
        if (flat.length() > 11.0) {
            p = new Vec3(h.x, p.y, h.z).add(flat.normalize().scale(11.0));
        }
        return p;
    }

    @Override
    protected void step(ServerLevel level, @Nullable LivingEntity target, int t, int ph) {
        if (target == null) {
            if (this.state() != 0) {
                this.go(0);
            }
            this.release();
            return;
        }
        int tt = t;
        if (this.stuckHurt && this.state() != 8 && this.state() != 9 && this.state() != 6 && this.state() != 7) {
            this.stuckHurt = false;
            this.burrowAt = this.tickCount;
            this.burrowTo = this.emergeAt(level, target);
            this.playSound(BeastSounds.CROWN_ROAR.get(), 5.0f, 0.7f);
            this.go(8);
            return;
        }
        switch (this.state()) {
            case 0: {
                this.turnHead(this.headFor(target), target.position(), 3.0f);
                if (t < (ph >= 3 ? 14 : 22)) {
                    return;
                }
                int next = this.choose(target, ph);
                int k = next == 3 ? 0 : this.headFor(target);
                this.entityData.set(ACTIVE, k);
                switch (next) {
                    case 1: {
                        this.playSound(BeastSounds.CROWN_RUSTLE.get(), 3.0f, 0.8f);
                        break;
                    }
                    case 2: {
                        this.playSound(BeastSounds.CROWN_RUSTLE.get(), 4.0f, 0.6f);
                        break;
                    }
                    case 3: {
                        this.playSound(BeastSounds.CROWN_CREAK.get(), 4.0f, 1.2f);
                        break;
                    }
                    case 4: {
                        this.playSound(BeastSounds.CROWN_SPORES.get(), 4.0f, 0.7f);
                        break;
                    }
                    case 5: {
                        this.playSound(BeastSounds.CROWN_ROAR.get(), 4.0f, 1.3f);
                        break;
                    }
                    case 12: {
                        this.playSound(BeastSounds.CROWN_RUSTLE.get(), 5.0f, 0.5f);
                        break;
                    }
                    case 10: 
                    case 11: {
                        this.playSound(BeastSounds.CROWN_CREAK.get(), 5.0f, 0.6f);
                        break;
                    }
                    case 8: {
                        this.burrowAt = this.tickCount;
                        this.burrowTo = this.emergeAt((ServerLevel)this.level(), target);
                        this.playSound(BeastSounds.CROWN_ROAR.get(), 5.0f, 0.7f);
                        break;
                    }
                }
                this.go(next);
                break;
            }
            case 1: {
                this.snap(level, this.snapAt != null && this.snapAt.isAlive() ? this.snapAt : target, this.active(), tt, ph, true);
                break;
            }
            case 5: {
                for (int k = 0; k < 3; ++k) {
                    this.snap(level, target, k, tt - TRIPLE_ORDER[k] * 14, ph, false);
                }
                if (tt < 82) break;
                this.done();
                break;
            }
            case 6: {
                this.hold(level, ph, t);
                break;
            }
            case 2: {
                this.lash(level, tt, ph);
                break;
            }
            case 3: {
                this.spit(level, target, tt, ph);
                break;
            }
            case 4: {
                this.spores(level, tt, ph);
                break;
            }
            case 12: {
                if (tt < 24 && tt % 2 == 0) {
                    for (int k = 0; k < 3; ++k) {
                        if (this.cut(k)) continue;
                        BeastFx.burst(level, BeastFx.DUST, 15913562, 1.0f, this.hinge(k), 3, 0.5, 0.1, 0.05);
                    }
                }
                if (tt == 24) {
                    this.pollenUntil = this.tickCount + 140;
                    this.drowsy.clear();
                    this.playSound(BeastSounds.CROWN_SPORES.get(), 5.0f, 0.6f);
                }
                if (tt < 50) break;
                this.done();
                break;
            }
            case 10: {
                this.rootLine(level, target, tt, ph);
                break;
            }
            case 11: {
                this.rootRing(level, tt, ph);
                break;
            }
            case 8: {
                this.burrow(level, target, tt, ph);
                break;
            }
            case 9: {
                this.emerge(level, tt, ph);
                break;
            }
            case 7: {
                if (t == 2) {
                    this.playSound(BeastSounds.CROWN_ROAR.get(), 6.0f, ph >= 3 ? 0.8f : 1.0f);
                }
                if (t % 4 == 0) {
                    BeastFx.burst(level, BeastFx.DUST, t % 8 == 0 ? 6195758 : 14080106, 1.5f, this.position().add(0.0, 3.0, 0.0), 10, 3.0, 0.2, 0.15);
                }
                if (t == 20) {
                    Area.shake(level, this.position(), 0.5f, 20.0f, 16);
                    for (LivingEntity e : this.victims(level, 5.0)) {
                        if (!(this.flatDistance(e.position()) < 5.0)) continue;
                        this.push(e, 0.6, 0.3);
                    }
                }
                if (t < 44) break;
                this.go(0);
                break;
            }
            default: {
                this.go(0);
            }
        }
    }

    private void done() {
        Level level;
        ++this.blows;
        this.lock = null;
        this.go(0);
        if (this.blows >= 6 + this.phase() && (level = this.level()) instanceof ServerLevel) {
            ServerLevel l = (ServerLevel)level;
            this.blows = 0;
            this.daze(l, 40);
        }
    }

    private void snap(ServerLevel level, LivingEntity target, int k, int t, int ph, boolean alone) {
        Vec3 m;
        if (t < 0) {
            return;
        }
        if (t < 10) {
            if (alone) {
                this.turnHead(k, target.position(), 6.0f);
            }
            m = this.mark(k, target);
            this.aimAt(k, m);
            if (alone) {
                this.lock = m;
            } else {
                this.tripleLock[k] = m;
            }
            if (t % 3 == 0) {
                BeastFx.one(level, BeastFx.SPRAY, 13172570, 1.0f, this.hinge(k), this.facing(k).scale(0.05).add(0.0, -0.1, 0.0));
            }
        }
        if (t == 10) {
            this.playSound(BeastSounds.CROWN_CREAK.get(), 3.0f, 1.5f);
            BeastFx.burst(level, BeastFx.DUST, 6195758, 1.0f, this.hinge(k), 6, 0.6, 0.06, 0.05);
        }
        if (t == 22) {
            Vec3 vec3 = m = alone ? this.lock : this.tripleLock[k];
            if (m == null) {
                m = this.mark(k, target);
            }
            this.playSound(BeastSounds.CROWN_SNAP.get(), 5.0f, k == 0 ? 0.85f : 1.05f);
            BlockState ground = level.getBlockState(BlockPos.containing((Position)m).below());
            if (!ground.isAir()) {
                level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, ground), m.x, m.y + 0.2, m.z, 40, 0.9, 0.2, 0.9, 0.25);
            }
            BeastFx.burst(level, BeastFx.SPRAY, 13172570, 1.0f, m.add(0.0, 0.6, 0.0), 10, 0.8, 0.15, 0.2);
            Area.shake(level, m, 0.55f, 12.0f, 8);
            for (LivingEntity e : this.victims(level, 15.0)) {
                if (e.position().distanceTo(m) > 2.0 + (double)e.getBbWidth() * 0.5) continue;
                this.breakShield(e);
                e.hurt(this.damageSources().mobAttack((LivingEntity)this), (float)(6 + 2 * ph));
                this.untangle(e);
                if (alone && ph >= 2 && this.held == null && e.isAlive()) {
                    this.held = e;
                    this.heldHits = 0;
                    this.go(6);
                    return;
                }
                this.push(e, 0.3, 0.15);
            }
        }
        if (alone && t >= 54) {
            this.snapAt = null;
            this.done();
        }
    }

    private void entangle(ServerLevel level, LivingEntity e) {
        for (Object[] t : this.tangled) {
            if (t[0] != e) continue;
            return;
        }
        Vec3 at = e.position();
        ArrayList<PowerBlock> roots = new ArrayList<PowerBlock>(RootFx.coil(level, at, e.getBbWidth(), 200));
        int drag = (int)Math.max(0.0, (this.flatDistance(at) - 9.5) / 0.4);
        this.tangled.add(new Object[]{e, at, this.tickCount + 50 + drag, roots});
        level.playSound(null, e.blockPosition(), SoundEvents.ROOTED_DIRT_PLACE, SoundSource.HOSTILE, 2.0f, 0.6f);
        level.playSound(null, e.blockPosition(), BeastSounds.CROWN_CREAK.get(), SoundSource.HOSTILE, 2.0f, 1.4f);
        if (this.snapAt == null && this.state() != 1 && this.state() != 6 && this.state() != 8 && this.state() != 9 && this.isAlive()) {
            this.snapAt = e;
            if (this.flatDistance(at) <= 9.5) {
                this.biteTangled(e);
            }
        }
    }

    private void biteTangled(LivingEntity e) {
        this.entityData.set(ACTIVE, this.headFor(e));
        this.playSound(BeastSounds.CROWN_RUSTLE.get(), 4.0f, 1.2f);
        this.go(1);
    }

    private void untangle(LivingEntity e) {
        Iterator<Object[]> it = this.tangled.iterator();
        while (it.hasNext()) {
            Object[] t = it.next();
            if (t[0] != e) continue;
            for (Object d : (List)t[3]) {
                if (!(d instanceof Entity)) continue;
                Entity en = (Entity)d;
                en.discard();
            }
            it.remove();
        }
    }

    private void tangled(ServerLevel level) {
        Iterator<Object[]> it = this.tangled.iterator();
        while (it.hasNext()) {
            BlockState g;
            Vec3 d;
            Object[] t = it.next();
            LivingEntity e = (LivingEntity)t[0];
            Vec3 at = (Vec3)t[1];
            if (!e.isAlive() || this.tickCount >= (Integer)t[2] || e.distanceToSqr(at) > 9.0) {
                for (Object d2 : (List)t[3]) {
                    if (!(d2 instanceof Entity)) continue;
                    Entity en = (Entity)d2;
                    en.discard();
                }
                it.remove();
                continue;
            }
            if (e == this.snapAt && this.state() != 1 && this.state() != 6) {
                Vec3 in = this.position().subtract(at).multiply(1.0, 0.0, 1.0);
                if (in.length() > 9.5) {
                    Vec3 step = in.normalize().scale(0.4);
                    at = at.add(step);
                    t[1] = at;
                    for (Object d3 : (List)t[3]) {
                        if (!(d3 instanceof Entity)) continue;
                        Entity en = (Entity)d3;
                        en.moveTo(en.getX() + step.x, en.getY(), en.getZ() + step.z, en.getYRot(), 0.0f);
                    }
                    if (this.tickCount % 3 == 0) {
                        level.playSound(null, BlockPos.containing((Position)at), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 1.5f, 0.7f);
                    }
                } else {
                    this.biteTangled(e);
                }
            }
            if ((d = at.subtract(e.position())).lengthSqr() > 2.25) {
                e.teleportTo(at.x, at.y, at.z);
            } else {
                e.setDeltaMovement(d.x * 0.5, Math.min(0.0, d.y * 0.5), d.z * 0.5);
            }
            e.hurtMarked = true;
            if (this.tickCount % 6 != 0 || (g = level.getBlockState(BlockPos.containing((Position)at).below())).isAir()) continue;
            level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, g), at.x, at.y + 0.2, at.z, 3, 0.3, 0.1, 0.3, 0.02);
        }
    }

    private void hold(ServerLevel level, int ph, int t) {
        Player p;
        LivingEntity livingEntity;
        int k = this.active();
        if (this.held == null || !this.held.isAlive() || this.held.isSpectator() || (livingEntity = this.held) instanceof Player && (p = (Player)livingEntity).isCreative()) {
            this.release();
            this.done();
            return;
        }
        float lift = Math.min(1.0f, (float)t / 14.0f);
        Vec3 h = this.hinge(k);
        Vec3 m = this.lock != null ? this.lock : h;
        Vec3 mouth = m.lerp(h.add(this.facing(k).scale((double)TRAP_L[k] * 0.6)).add(0.0, -1.2, 0.0), (double)lift);
        Vec3 pull = mouth.subtract(this.held.position()).scale(0.35);
        this.held.setDeltaMovement(pull.x, pull.y + 0.08, pull.z);
        this.held.hurtMarked = true;
        this.held.fallDistance = 0.0f;
        if (t % 12 == 6) {
            this.held.hurt(this.damageSources().mobAttack((LivingEntity)this), (float)(3 + ph));
            this.playSound(BeastSounds.CROWN_SNAP.get(), 2.0f, 1.5f);
            BeastFx.burst(level, BeastFx.SPRAY, 13172570, 0.9f, mouth.add(0.0, 0.5, 0.0), 6, 0.4, 0.1, 0.1);
        }
        if (this.heldHits >= 3) {
            this.push(this.held, 0.6, 0.3);
            this.release();
            this.playSound(BeastSounds.CROWN_HURT.get(), 4.0f, 0.8f);
            this.lock = null;
            this.go(0);
            this.daze(level, 50);
            return;
        }
        if (t >= 70) {
            this.push(this.held, 0.6, 0.3);
            this.release();
            this.done();
        }
    }

    private void release() {
        this.held = null;
        this.heldHits = 0;
    }

    private void lash(ServerLevel level, int t, int ph) {
        if (t < 14 && t % 2 == 0) {
            for (int s = -1; s <= 1; s += 2) {
                Vec3 p = this.local((double)s * (1.0 + this.random.nextDouble() * (double)5.4f), 0.3, -0.2);
                BeastFx.one(level, BeastFx.DUST, 6969914, 1.2f, p, new Vec3(0.0, 0.08, 0.0));
            }
        }
        if (t == 14) {
            this.playSound(BeastSounds.CROWN_LASH.get(), 5.0f, 1.0f);
        }
        if (t == 18) {
            Vec3 look = this.facing(0);
            for (int i = 0; i <= 12; ++i) {
                float a = ((float)i / 12.0f - 0.5f) * (float)Math.PI;
                Vec3 d = look.yRot(a);
                Vec3 p = this.position().add(d.scale(2.0 + this.random.nextDouble() * (double)4.4f));
                BlockState g = level.getBlockState(BlockPos.containing((Position)p).below());
                if (g.isAir()) continue;
                level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, g), p.x, p.y + 0.2, p.z, 6, 0.4, 0.1, 0.4, 0.15);
            }
            Area.shake(level, this.position(), 0.4f, 10.0f, 8);
            for (LivingEntity e : this.victims(level, 7.4f)) {
                Vec3 to = e.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
                if (to.length() > (double)6.4f + (double)e.getBbWidth() * 0.5 || e.getY() > this.getY() + 2.5 || to.lengthSqr() > 1.0 && to.normalize().dot(look) < -0.1) continue;
                e.hurt(this.damageSources().mobAttack((LivingEntity)this), (float)(5 + 2 * ph));
                this.push(e, 0.75, 0.3);
            }
        }
        if (t >= 34) {
            this.done();
        }
    }

    private void spit(ServerLevel level, LivingEntity target, int t, int ph) {
        int shots;
        int k = this.active();
        this.turnHead(k, target.position(), 4.0f);
        shots = ph >= 3 ? 5 : ph == 2 ? 3 : 2;
        if (t < 16 && t % 2 == 0) {
            level.sendParticles((ParticleOptions)ParticleTypes.ITEM_SLIME, this.hinge((int)k).x, this.hinge((int)k).y + 0.6, this.hinge((int)k).z, 2, 0.3, 0.2, 0.3, 0.02);
        }
        for (int i = 0; i < shots; ++i) {
            if (t != 16 + i * (ph >= 3 ? 4 : 6)) continue;
            Vec3 lead = target.getDeltaMovement().multiply(1.0, 0.0, 1.0).scale(12.0);
            Vec3 to = target.position().add(lead).add(i == 0 ? Vec3.ZERO : new Vec3(this.random.nextGaussian() * 2.5, 0.0, this.random.nextGaussian() * 2.5));
            Vec3 from = this.hinge(k).add(this.facing(k).scale((double)TRAP_L[k] * 0.8)).add(0.0, 0.4, 0.0);
            int flight = 18 + (int)(from.distanceTo(to) * 1.1);
            Vec3 v = to.subtract(from).scale(1.0 / (double)flight).add(0.0, 0.04 * (double)flight / 2.0, 0.0);
            AcidBlob.spit(level, this, from, v, flight + 10);
            this.playSound(BeastSounds.CROWN_SPIT.get(), 3.0f, 0.9f + (float)i * 0.06f);
            level.sendParticles((ParticleOptions)ParticleTypes.ITEM_SLIME, from.x, from.y, from.z, 8, 0.2, 0.2, 0.2, 0.1);
        }
        if (t >= 44 + (shots - 2) * 5) {
            this.done();
        }
    }

    private static Display.BlockDisplay display(ServerLevel level, BlockState block, Vec3 at, float sx, float sy, float sz, boolean centred) {
        return TrapCrown.display(level, block, at, sx, sy, sz, centred, 0.0f, 0.0f);
    }

    private static Display.BlockDisplay display(ServerLevel level, BlockState block, Vec3 at, float sx, float sy, float sz, boolean centred, float tiltX, float tiltZ) {
        Display.BlockDisplay d = (Display.BlockDisplay)EntityType.BLOCK_DISPLAY.create((Level)level);
        if (d == null) {
            return null;
        }
        CompoundTag tag = new CompoundTag();
        tag.put("block_state", (Tag)NbtUtils.writeBlockState((BlockState)block));
        tag.putInt("teleport_duration", 3);
        CompoundTag tr = new CompoundTag();
        tr.put("translation", (Tag)TrapCrown.floats(-sx / 2.0f, centred ? -sy / 2.0f : 0.0f, -sz / 2.0f));
        tr.put("scale", (Tag)TrapCrown.floats(sx, sy, sz));
        Quaternionf q = new Quaternionf().rotateX(tiltX * ((float)Math.PI / 180)).rotateZ(tiltZ * ((float)Math.PI / 180));
        tr.put("left_rotation", (Tag)TrapCrown.floats(q.x, q.y, q.z, q.w));
        tr.put("right_rotation", (Tag)TrapCrown.floats(0.0f, 0.0f, 0.0f, 1.0f));
        tag.put("transformation", (Tag)tr);
        d.load(tag);
        d.addTag("skarrn_beast_flung");
        d.moveTo(at.x, at.y, at.z, level.random.nextFloat() * 360.0f, 0.0f);
        level.addFreshEntity((Entity)d);
        return d;
    }

    private static ListTag floats(float ... f) {
        ListTag l = new ListTag();
        for (float v : f) {
            l.add(FloatTag.valueOf((float)v));
        }
        return l;
    }

    void burst(ServerLevel level, Vec3 at, int ph) {
        level.playSound(null, at.x, at.y, at.z, BeastSounds.CROWN_SPIT.get(), SoundSource.HOSTILE, 2.5f, 0.6f);
        level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SLIME_BLOCK.defaultBlockState()), at.x, at.y + 0.2, at.z, 30, 0.6, 0.2, 0.6, 0.2);
        for (int i = 0; i < 12; ++i) {
            double ang = this.random.nextDouble() * Math.PI * 2.0;
            BeastFx.one(level, BeastFx.SPRAY, i % 3 == 0 ? 15531930 : 9227306, 1.1f, at.add(0.0, 0.2, 0.0), new Vec3(Math.cos(ang) * 0.18, 0.25 + this.random.nextDouble() * 0.15, Math.sin(ang) * 0.18));
        }
        for (LivingEntity e2 : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(2.2), e -> e != this && e.isAlive())) {
            Player p;
            if (e2 instanceof Player && ((p = (Player)e2).isCreative() || p.isSpectator()) || !(e2.distanceToSqr(at) < 4.840000000000001)) continue;
            e2.hurt(this.damageSources().mobAttack((LivingEntity)this), (float)(4 + ph));
            e2.addEffect(new MobEffectInstance(V.effect(MobEffects.POISON), 50, 0));
        }
        AcidSplat.lay(level, AcidSplat.floor(level, at), 90, 2.4f + this.random.nextFloat() * 0.6f).owner((Entity)this);
    }

    private void spores(ServerLevel level, int t, int ph) {
        if (t < 26 && t % 2 == 0) {
            for (int k = 0; k < 3; ++k) {
                Vec3 h = this.hinge(k);
                level.sendParticles((ParticleOptions)ParticleTypes.FALLING_SPORE_BLOSSOM, h.x, h.y - 0.3, h.z, 1 + t / 8, 0.4, 0.2, 0.4, 0.0);
            }
        }
        if (t == 26) {
            this.playSound(BeastSounds.CROWN_SPORES.get(), 5.0f, 1.1f);
            this.clouds.add(new Object[]{this.position().add(0.0, 1.5, 0.0), this.tickCount + 60, ph});
        }
        if (t >= 46) {
            this.done();
        }
    }

    private void pollen(ServerLevel level) {
        int left = this.pollenUntil - this.tickCount;
        if (left <= 0) {
            return;
        }
        float r = 9.0f * Math.min(1.0f, (float)(140 - left) / 40.0f);
        for (int i = 0; i < 10; ++i) {
            double a = this.random.nextDouble() * Math.PI * 2.0;
            double q = (double)r * Math.sqrt(this.random.nextDouble());
            Vec3 p = this.position().add(Math.cos(a) * q, 0.3 + this.random.nextDouble() * 2.6, Math.sin(a) * q);
            BeastFx.one(level, BeastFx.DUST, i % 3 == 0 ? 16771226 : 14858312, 0.9f, p, new Vec3(this.random.nextGaussian() * 0.01, -0.005, this.random.nextGaussian() * 0.01));
        }
        if (left % 5 != 0) {
            return;
        }
        for (LivingEntity e : this.victims(level, r + 1.0f)) {
            Player p;
            if (!(e instanceof Player) || this.flatDistance((p = (Player)e).position()) > (double)r || p.hasEffect(V.effect(MobEffects.BLINDNESS))) continue;
            int in = this.drowsy.merge(p.getUUID(), 5, Integer::sum);
            p.addEffect(new MobEffectInstance(V.effect(MobEffects.MOVEMENT_SLOWDOWN), 20, 1, false, false));
            if (in < 40) continue;
            this.drowsy.remove(p.getUUID());
            p.addEffect(new MobEffectInstance(V.effect(MobEffects.MOVEMENT_SLOWDOWN), 60, 6, false, false));
            p.addEffect(new MobEffectInstance(V.effect(MobEffects.BLINDNESS), 60, 0, false, false));
            p.addEffect(new MobEffectInstance(V.effect(MobEffects.CONFUSION), 120, 0, false, false));
            level.playSound(null, p.blockPosition(), SoundEvents.FOX_SLEEP, SoundSource.HOSTILE, 1.5f, 0.6f);
        }
    }

    private void cutOff(ServerLevel level, int k) {
        this.entityData.set(CUT, ((Integer)this.entityData.get(CUT) | 1 << k));
        this.headHurt[k] = 0.0f;
        Vec3 h = this.hinge(k);
        level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.AZALEA_LEAVES.defaultBlockState()), h.x, h.y, h.z, 40, 0.6, 0.6, 0.6, 0.2);
        BeastFx.burst(level, BeastFx.SPRAY, 13172570, 1.6f, h, 30, 0.6, 0.4, 0.3);
        this.playSound(BeastSounds.CROWN_HURT.get(), 6.0f, 0.7f);
        if (this.regrowNext < 0) {
            this.regrowNext = this.tickCount + 80;
        }
        this.release();
        this.lock = null;
        this.go(7);
    }

    private void regrow(ServerLevel level) {
        int cutMask = (Integer)this.entityData.get(CUT);
        if (cutMask == 0 || !this.isAlive()) {
            this.regrowNext = -1;
            this.regrowBud = null;
            return;
        }
        if (this.tickCount % 4 == 0) {
            for (int k = 1; k < 3; ++k) {
                if (!this.cut(k)) continue;
                BeastFx.one(level, BeastFx.SPRAY, 13172570, 0.9f, this.hinge(k), new Vec3(0.0, -0.12, 0.0));
            }
        }
        if (this.regrowBud == null) {
            if (this.regrowNext < 0) {
                this.regrowNext = this.tickCount + 80;
            }
            if (this.tickCount < this.regrowNext) {
                return;
            }
            this.regrowNext = this.tickCount + 200;
            this.regrowBud = this.findBud(level);
            Beasts.LOG.info("crown regrow: cut {} bud {}", cutMask, this.regrowBud);
            this.regrowAt = this.tickCount;
            if (this.regrowBud != null) {
                this.playSound(BeastSounds.CROWN_CREAK.get(), 5.0f, 0.5f);
            }
            return;
        }
        if (!level.getBlockState(this.regrowBud).is((Block)HollowFlora.SNAP_BUD.get())) {
            this.playSound(BeastSounds.CROWN_HURT.get(), 4.0f, 1.4f);
            this.regrowBud = null;
            return;
        }
        int t = this.tickCount - this.regrowAt;
        Vec3 bud = Vec3.atCenterOf((Vec3i)this.regrowBud);
        Vec3 to = this.position().add(0.0, 1.5, 0.0);
        if (t % 2 == 0) {
            for (int i = 0; i < 4; ++i) {
                double f = ((double)t * 0.02 + (double)i * 0.25) % 1.0;
                Vec3 p = bud.lerp(to, f).add(0.0, Math.sin(f * Math.PI) * 1.2, 0.0);
                BeastFx.one(level, BeastFx.SPRAY, i % 2 == 0 ? 13172570 : 7248436, 1.0f, p, Vec3.ZERO);
            }
            level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, ((HollowFlora.SnapBud)(HollowFlora.SNAP_BUD.get())).defaultBlockState()), bud.x, bud.y, bud.z, 2, 0.2, 0.2, 0.2, 0.05);
        }
        if (t % 20 == 0) {
            level.playSound(null, this.regrowBud, BeastSounds.CROWN_SNAP.get(), SoundSource.HOSTILE, 1.5f, 0.6f + (float)t / 200.0f);
        }
        if (t >= 100) {
            level.destroyBlock(this.regrowBud, false);
            this.regrowBud = null;
            int k = this.cut(1) ? 1 : 2;
            this.entityData.set(CUT, (cutMask & ~(1 << k)));
            this.heal(this.getMaxHealth() * 0.04f);
            Vec3 h = this.hinge(k);
            BeastFx.burst(level, BeastFx.SPRAY, 13172570, 1.6f, h, 30, 0.6, 0.4, 0.3);
            level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.AZALEA_LEAVES.defaultBlockState()), h.x, h.y, h.z, 30, 0.6, 0.6, 0.6, 0.1);
            this.playSound(BeastSounds.CROWN_ROAR.get(), 5.0f, 1.2f);
            this.regrowNext = this.tickCount + 160;
        }
    }

    @Nullable
    private BlockPos findBud(ServerLevel level) {
        BlockPos c = this.blockPosition();
        BlockPos best = null;
        double bd = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed((BlockPos)c.offset(-16, -4, -16), (BlockPos)c.offset(16, 4, 16))) {
            if (!level.getBlockState(p).is((Block)HollowFlora.SNAP_BUD.get()) || !(p.distSqr((Vec3i)c) < bd)) continue;
            bd = p.distSqr((Vec3i)c);
            best = p.immutable();
        }
        return best;
    }

    private void clouds(ServerLevel level) {
        Iterator<Object[]> it = this.clouds.iterator();
        while (it.hasNext()) {
            Object[] c = it.next();
            Vec3 at = (Vec3)c[0];
            int left = (Integer)c[1] - this.tickCount;
            int ph = (Integer)c[2];
            if (left <= 0) {
                it.remove();
                continue;
            }
            float grow = Math.min(1.0f, (float)(60 - left) / 6.0f);
            for (int i = 0; i < 14; ++i) {
                Vec3 d = new Vec3(this.random.nextGaussian(), this.random.nextGaussian() * 0.5, this.random.nextGaussian()).normalize();
                double r = (double)(7.5f * grow) * (i < 9 ? 0.92 + this.random.nextDouble() * 0.08 : this.random.nextDouble());
                Vec3 p = at.add(d.scale(r));
                if (p.y < this.getY()) {
                    p = new Vec3(p.x, this.getY() + 0.2 + this.random.nextDouble() * 0.5, p.z);
                }
                level.sendParticles((ParticleOptions)(i % 3 == 0 ? ParticleTypes.SPORE_BLOSSOM_AIR : ParticleTypes.FALLING_SPORE_BLOSSOM), p.x, p.y, p.z, 1, 0.1, 0.1, 0.1, 0.0);
            }
            if (left % 10 != 0) continue;
            for (LivingEntity e : this.victims(level, 8.5)) {
                if (!(e.position().add(0.0, 1.0, 0.0).distanceTo(at) < 7.5)) continue;
                e.addEffect(new MobEffectInstance(V.effect(MobEffects.POISON), 50 + 10 * ph, 0));
                e.addEffect(new MobEffectInstance(V.effect(MobEffects.WEAKNESS), 60, 0));
            }
        }
    }

    private void spike(ServerLevel level, Vec3 p, int delay, float height) {
        int k;
        BlockPos g = BlockPos.containing((Position)p);
        for (k = 0; k < 4 && !level.getBlockState(g).getCollisionShape((BlockGetter)level, g).isEmpty(); ++k) {
            g = g.above();
        }
        for (k = 0; k < 10 && !level.getBlockState(g.below()).isFaceSturdy((BlockGetter)level, g.below(), Direction.UP); ++k) {
            g = g.below();
        }
        if (!(level.getBlockState(g.below()).isFaceSturdy((BlockGetter)level, g.below(), Direction.UP) && level.getBlockState(g).getCollisionShape((BlockGetter)level, g).isEmpty() && level.getFluidState(g).isEmpty())) {
            return;
        }
        Vec3 at = new Vec3(p.x, (double)g.getY(), p.z);
        this.spikes.add(new Object[]{new ArrayList(), at, this.tickCount + delay, this.tickCount + delay + 26, false, Float.valueOf(height)});
    }

    private void spikes(ServerLevel level) {
        Iterator<Object[]> it = this.spikes.iterator();
        while (it.hasNext()) {
            Object[] s = it.next();
            List<Display.BlockDisplay> shown = (List<Display.BlockDisplay>)s[0];
            Vec3 at = (Vec3)s[1];
            int rise = (Integer)s[2];
            int end = (Integer)s[3];
            float h = ((Float)s[5]).floatValue();
            BlockState ground = level.getBlockState(BlockPos.containing((Position)at).below());
            if (this.tickCount < rise) {
                if ((rise - this.tickCount) % 2 != 0 || ground.isAir()) continue;
                level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, ground), at.x, at.y + 0.1, at.z, 4, 0.3, 0.05, 0.3, 0.05);
                continue;
            }
            if (this.tickCount == rise) {
                float lean = this.random.nextFloat() * 20.0f - 10.0f;
                float tx = this.random.nextFloat() * 16.0f - 8.0f;
                float tz = this.random.nextFloat() * 16.0f - 8.0f;
                float ph = h / 3.0f;
                shown.add(TrapCrown.display(level, CrownRoot.part(0), at, 1.0f, ph, 1.0f, false, tx, tz));
                shown.add(TrapCrown.display(level, CrownRoot.part(1), at, 0.85f, ph, 0.85f, false, tx * 1.5f, tz * 1.5f));
                shown.add(TrapCrown.display(level, CrownRoot.part(2), at, 0.8f, ph, 0.8f, false, tx * 2.0f, tz * 2.0f));
                float[] off = new float[]{0.0f, ph * 0.95f, ph * 1.9f};
                for (int i = 0; i < shown.size(); ++i) {
                    if (shown.get(i) == null) continue;
                    ((Display.BlockDisplay)shown.get(i)).moveTo(at.x, at.y + (double)off[i] - (double)h, at.z, lean * 9.0f, 0.0f);
                }
                if (!ground.isAir()) {
                    level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, ground), at.x, at.y + 0.2, at.z, 14, 0.4, 0.2, 0.4, 0.15);
                }
                level.playSound(null, BlockPos.containing((Position)at), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 1.6f, 0.6f);
            }
            if (this.tickCount == rise + 1) {
                for (Display.BlockDisplay d : shown) {
                    if (d == null) continue;
                    d.moveTo(d.getX(), d.getY() + (double)h, d.getZ(), d.getYRot(), 0.0f);
                }
            }
            if (this.tickCount >= rise && this.tickCount <= rise + 3 && !((Boolean)s[4]).booleanValue()) {
                for (LivingEntity e2 : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(0.9, (double)h, 0.9), e -> {
                    Player pl;
                    return e != this && e.isAlive() && (!(e instanceof Player) || !(pl = (Player)e).isCreative() && !pl.isSpectator());
                })) {
                    e2.hurt(this.damageSources().mobAttack((LivingEntity)this), (float)(3 + this.phase()));
                    this.entangle(level, e2);
                    s[4] = true;
                }
            }
            if (this.tickCount == end - 6) {
                for (Display.BlockDisplay d : shown) {
                    if (d == null) continue;
                    d.moveTo(d.getX(), d.getY() - (double)h, d.getZ(), d.getYRot(), 0.0f);
                }
            }
            if (this.tickCount < end) continue;
            for (Display.BlockDisplay d : shown) {
                if (d == null) continue;
                d.discard();
            }
            it.remove();
        }
    }

    private void rootLine(ServerLevel level, LivingEntity target, int t, int ph) {
        if (t < 16) {
            BlockState g;
            this.turnHead(0, target.position(), 5.0f);
            if (t % 3 == 0 && !(g = level.getBlockState(this.blockPosition().below())).isAir()) {
                level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, g), this.getX(), this.getY() + 0.2, this.getZ(), 10, 1.5, 0.1, 1.5, 0.1);
            }
        }
        if (t == 16) {
            Area.shake(level, this.position(), 0.4f, 16.0f, 10);
            Vec3 to = target.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
            Vec3 dir = to.lengthSqr() < 0.001 ? this.facing(0) : to.normalize();
            int lines = ph >= 2 ? 3 : 1;
            double len = Math.min(22.0, to.length() + 4.0);
            for (int l = 0; l < lines; ++l) {
                Vec3 d = dir.yRot(((float)l - (float)(lines - 1) / 2.0f) * 0.35f);
                for (double r = 2.5; r <= len; r += 1.3) {
                    this.spike(level, this.position().add(d.scale(r)), 6 + (int)(r * 1.1), 1.8f + (float)r * 0.04f);
                }
            }
        }
        if (t >= 52) {
            this.done();
        }
    }

    private void rootRing(ServerLevel level, int t, int ph) {
        if (t < 18 && t % 2 == 0) {
            for (int i = 0; i < 6; ++i) {
                double a = this.random.nextDouble() * Math.PI * 2.0;
                double r = 2.0 + this.random.nextDouble() * 3.0;
                BlockState g = level.getBlockState(BlockPos.containing((double)(this.getX() + Math.cos(a) * r), (double)(this.getY() - 0.5), (double)(this.getZ() + Math.sin(a) * r)));
                if (g.isAir()) continue;
                level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, g), this.getX() + Math.cos(a) * r, this.getY() + 0.1, this.getZ() + Math.sin(a) * r, 2, 0.1, 0.05, 0.1, 0.05);
            }
        }
        if (t == 12) {
            for (int ring = 0; ring < 2; ++ring) {
                double r = ring == 0 ? 2.6 : 4.4;
                int n = ring == 0 ? 8 : 12;
                for (int i = 0; i < n; ++i) {
                    double a = ((double)i + (double)ring * 0.5) / (double)n * Math.PI * 2.0;
                    this.spike(level, this.position().add(Math.cos(a) * r, 0.0, Math.sin(a) * r), 6 + ring * 3, 2.2f);
                }
            }
            Area.shake(level, this.position(), 0.5f, 12.0f, 14);
        }
        if (t >= 40) {
            this.done();
        }
    }

    private Vec3 emergeAt(ServerLevel level, LivingEntity target) {
        if (this.home == null) {
            this.home = this.position();
        }
        Vec3 from = target.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
        Vec3 p = target.position().subtract(from.lengthSqr() < 0.001 ? Vec3.ZERO : from.normalize().scale(4.0));
        Vec3 h = p.subtract(this.home).multiply(1.0, 0.0, 1.0);
        if (h.length() > 22.0) {
            p = this.home.add(h.normalize().scale(22.0));
        }
        for (int ring = 0; ring < 4; ++ring) {
            for (int i = 0; i < (ring == 0 ? 1 : 8); ++i) {
                double a = (double)i / 8.0 * Math.PI * 2.0;
                Vec3 q = p.add(Math.cos(a) * (double)ring * 2.5, 0.0, Math.sin(a) * (double)ring * 2.5);
                for (int dy = 0; dy <= 8; ++dy) {
                    for (int sg = -1; sg <= 1; sg += 2) {
                        Vec3 at = new Vec3(q.x, Math.floor(target.getY()) + (double)(sg * dy), q.z);
                        BlockPos below = BlockPos.containing((Position)at).below();
                        if (!level.getBlockState(below).isFaceSturdy((BlockGetter)level, below, Direction.UP) || this.stuck(at)) continue;
                        return at;
                    }
                }
            }
        }
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing((Position)p).getX(), BlockPos.containing((Position)p).getZ());
        return new Vec3(p.x, (double)y, p.z);
    }

    private boolean stuck(Vec3 at) {
        AABB body = new AABB(at.x - 1.4, at.y + 0.5, at.z - 1.4, at.x + 1.4, at.y + 4.5, at.z + 1.4);
        for (BlockPos b : BlockPos.betweenClosed((BlockPos)BlockPos.containing((double)body.minX, (double)body.minY, (double)body.minZ), (BlockPos)BlockPos.containing((double)body.maxX, (double)body.maxY, (double)body.maxZ))) {
            VoxelShape shape = this.level().getBlockState(b).getCollisionShape((BlockGetter)this.level(), b);
            if (shape.isEmpty() || !shape.bounds().move(b).intersects(body)) continue;
            return true;
        }
        return false;
    }

    private void catchArrows(ServerLevel level) {
        if (this.getHealth() > this.getMaxHealth() * 0.5f || TrapCrown.sunk(this.state(), this.time(0.0f)) > 0.1f || this.deathTime > 0) {
            return;
        }
        for (int k = 1; k < 3; ++k) {
            Vec3 h;
            Iterator iterator;
            if (this.cut(k) || this.catchCd[k] > this.tickCount || TrapCrown.dive(this.state(), this.active(), k, this.time(0.0f)) != 0.0f || !(iterator = level.getEntitiesOfClass(AbstractArrow.class, new AABB(h = this.heads[k].position().add(0.0, (double)(this.heads[k].getBbHeight() / 2.0f), 0.0), h).inflate(4.5), a -> a.isAlive() && !(a instanceof ThrownTrident) && a.getOwner() != this && a.getDeltaMovement().lengthSqr() > 0.09 && a.getDeltaMovement().dot(h.subtract(a.position())) > 0.0).iterator()).hasNext()) continue;
            AbstractArrow a2 = (AbstractArrow)iterator.next();
            this.catchCd[k] = this.tickCount + 10;
            if (this.random.nextFloat() > 0.7f) continue;
            level.sendParticles((ParticleOptions)ParticleTypes.CRIT, a2.getX(), a2.getY(), a2.getZ(), 6, 0.2, 0.2, 0.2, 0.2);
            BeastFx.burst(level, BeastFx.DUST, 11846202, 1.0f, a2.position(), 4, 0.2, 0.1, 0.05);
            level.playSound(null, a2.blockPosition(), BeastSounds.CROWN_SNAP.get(), SoundSource.HOSTILE, 1.6f, 1.4f);
            level.broadcastEntityEvent((Entity)this, (byte)(70 + k));
            a2.discard();
        }
    }

    public void handleEntityEvent(byte id) {
        if (id >= 70 && id < 73) {
            this.caught[id - 70] = this.tickCount;
        } else {
            super.handleEntityEvent(id);
        }
    }

    private void burrow(ServerLevel level, LivingEntity target, int t, int ph) {
        BlockState g;
        if (this.burrowTo == null) {
            this.burrowTo = this.emergeAt(level, target);
        }
        if (t < 16 && t % 2 == 0 && !(g = level.getBlockState(this.blockPosition().below())).isAir()) {
            level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, g), this.getX(), this.getY() + 0.3, this.getZ(), 16, 1.8, 0.3, 1.8, 0.1);
        }
        if (t >= 16 && t < 46) {
            Vec3 p = this.position().lerp(this.burrowTo, (double)(t - 16) / 30.0);
            BlockState g2 = level.getBlockState(BlockPos.containing((Position)p).below());
            if (!g2.isAir()) {
                level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, g2), p.x, p.y + 0.2, p.z, 8, 0.6, 0.15, 0.6, 0.12);
            }
            if (t % 5 == 0) {
                level.playSound(null, BlockPos.containing((Position)p), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 2.0f, 0.5f);
            }
        }
        if (t == 46) {
            this.setPos(this.burrowTo.x, this.burrowTo.y, this.burrowTo.z);
            this.turnHead(0, target.position(), 360.0f);
            this.go(9);
        }
    }

    private void emerge(ServerLevel level, int t, int ph) {
        if (t == 2) {
            this.playSound(BeastSounds.CROWN_ROAR.get(), 6.0f, 0.9f);
            Area.shake(level, this.position(), 0.7f, 18.0f, 14);
            BlockState g = level.getBlockState(this.blockPosition().below());
            if (!g.isAir()) {
                level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, g), this.getX(), this.getY() + 0.5, this.getZ(), 60, 2.0, 0.6, 2.0, 0.3);
            }
            for (LivingEntity e : this.victims(level, 5.0)) {
                if (!(this.flatDistance(e.position()) < 4.5)) continue;
                e.hurt(this.damageSources().mobAttack((LivingEntity)this), (float)(6 + 2 * ph));
                this.push(e, 0.8, 0.4);
            }
            for (int i = 0; i < 8; ++i) {
                double a = (double)i / 8.0 * Math.PI * 2.0;
                this.spike(level, this.position().add(Math.cos(a) * 3.2, 0.0, Math.sin(a) * 3.2), 4, 2.0f);
            }
        }
        if (t >= 30) {
            this.burrowTo = null;
            this.done();
        }
    }

    private void push(LivingEntity e, double out, double up) {
        Vec3 d = e.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
        d = d.lengthSqr() < 0.001 ? new Vec3(1.0, 0.0, 0.0) : d.normalize();
        e.push(d.x * out, e.onGround() ? Math.min(up, 0.38) : 0.0, d.z * out);
        e.hurtMarked = true;
    }

    private List<LivingEntity> victims(ServerLevel level, double r) {
        return level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 4.0, r), e -> {
            Player p;
            return e != this && e.isAlive() && (!(e instanceof Player) || !(p = (Player)e).isCreative() && !p.isSpectator());
        });
    }

    @Override
    public void remove(Entity.RemovalReason why) {
        for (Object[] sp : this.spikes) {
            for (Object d : (List)sp[0]) {
                if (!(d instanceof Entity)) continue;
                Entity e = (Entity)d;
                e.discard();
            }
        }
        this.spikes.clear();
        for (Object[] t : this.tangled) {
            for (Object d : (List)t[3]) {
                if (!(d instanceof Entity)) continue;
                Entity en = (Entity)d;
                en.discard();
            }
        }
        this.tangled.clear();
        super.remove(why);
    }

    public static void lore(ItemStack st, List<Component> l) {
        String key = st.getDescriptionId() + ".desc";
        if (!Screen.hasShiftDown()) {
            l.add((Component)Component.translatable((String)"bestiary.tooltip.shift").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        for (String line : Component.translatable((String)key).getString().split("\n")) {
            l.add((Component)Component.literal((String)line).withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    protected int deathColour() {
        return 14217338;
    }

    @Override
    protected int dyingTicks() {
        return 90;
    }

    @Override
    protected void tickDeath() {
        Level level = this.level();
        if (level instanceof ServerLevel) {
            ServerLevel l = (ServerLevel)level;
            int t = this.deathTime + 1;
            for (int k = 0; k < 3; ++k) {
                if (t != 8 + k * 18) continue;
                l.playSound(null, this.blockPosition(), BeastSounds.CROWN_CREAK.get(), SoundSource.HOSTILE, 4.0f, 0.6f + (float)k * 0.1f);
                BeastFx.burst(l, BeastFx.DUST, 6195758, 1.4f, this.hinge(k), 16, 1.0, 0.1, 0.05);
            }
            if (t == 2) {
                l.playSound(null, this.blockPosition(), BeastSounds.CROWN_DEATH.get(), SoundSource.HOSTILE, 6.0f, 1.0f);
            }
            if (t % 5 == 0) {
                BeastFx.burst(l, BeastFx.DUST, t % 10 == 0 ? 9071162 : 6195758, 1.2f, this.position().add(0.0, 2.5, 0.0), 4, 2.5, 0.05, 0.02);
            }
        }
        super.tickDeath();
    }

    @Override
    protected List<ItemStack> loot() {
        return Beasts.withDisc(List.of(new ItemStack((ItemLike)Beasts.CROWN_LOBE.get()), new ItemStack((ItemLike)Beasts.CROWN_NECTAR.get(), 2 + this.random.nextInt(2))), Beasts.DISC_TRAP_CROWN, this.random);
    }

    protected SoundEvent getAmbientSound() {
        return BeastSounds.CROWN_RUSTLE.get();
    }

    protected SoundEvent getHurtSound(DamageSource s) {
        return BeastSounds.CROWN_HURT.get();
    }

    protected SoundEvent getDeathSound() {
        return BeastSounds.CROWN_DEATH.get();
    }

    @Override
    public float getVoicePitch() {
        return 1.0f;
    }

    static {
        for (int k = 0; k < 3; ++k) {
            double a = Math.toRadians(HEAD_YAW[k]);
            double dx = Math.sin(a);
            double dz = Math.cos(a);
            double rx = HEAD[k][0] - ROOT[k][0];
            double rz = HEAD[k][2] - ROOT[k][2];
            double f = rx * dx + rz * dz;
            TrapCrown.FWD[k] = (float)f;
            TrapCrown.UP[k] = (float)(HEAD[k][1] - ROOT[k][1]);
            TrapCrown.SIDE[k][0] = rx - f * dx;
            TrapCrown.SIDE[k][1] = rz - f * dz;
        }
        TRIPLE_ORDER = new int[]{2, 0, 1};
    }
}

