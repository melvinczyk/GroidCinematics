/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.tags.DamageTypeTags
 *  net.minecraft.tags.FluidTags
 *  net.minecraft.util.Mth
 *  net.minecraft.world.BossEvent$BossBarColor
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeSupplier$Builder
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.monster.Monster
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.Items
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.LevelReader
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.HalfTransparentBlock
 *  net.minecraft.world.level.block.SnowLayerBlock
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.common.ForgeMod
 *  net.minecraftforge.entity.PartEntity
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.ability.Frost;
import com.groid.cinematics.added.bestiary.beasts.Area;
import com.groid.cinematics.added.bestiary.beasts.Beast;
import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import com.groid.cinematics.added.bestiary.beasts.BeastPart;
import com.groid.cinematics.added.bestiary.beasts.Beasts;
import com.groid.cinematics.added.bestiary.beasts.ColossusIce;
import com.groid.cinematics.added.bestiary.beasts.ColossusSounds;
import com.groid.cinematics.added.bestiary.beasts.FightLog;
import com.groid.cinematics.added.bestiary.beasts.Glaze;
import com.groid.cinematics.added.bestiary.beasts.Hooks;
import com.groid.cinematics.added.bestiary.beasts.Pillars;
import com.groid.cinematics.added.bestiary.neo.neoforge.event.EventHooks;
import com.groid.cinematics.added.bestiary.v21.SyncBuilder;
import com.groid.cinematics.added.bestiary.v21.V;
import com.groid.cinematics.added.bestiary.world.grand.LairBlocks;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.entity.PartEntity;

public class IceColossus
extends Beast {
    public static final String NAME = "ice_colossus";
    public static final int WALK = 0;
    public static final int WAKE = 1;
    public static final int STOMP = 2;
    public static final int SWEEP = 3;
    public static final int BREATH = 4;
    public static final int REAR = 5;
    public static final int VOLLEY = 6;
    public static final int CHARGE = 7;
    public static final int ROAR = 8;
    public static final int AVALANCHE = 9;
    public static final int LINE = 10;
    public static final int CLUB = 11;
    public static final int GLAZE = 12;
    public static final int WAKE_T = 64;
    public static final int STOMP_HIT = 20;
    public static final int STOMP_T = 42;
    public static final int SWEEP_HIT = 22;
    public static final int SWEEP_T = 46;
    public static final int BREATH_ON = 28;
    public static final int BREATH_OFF = 104;
    public static final int BREATH_T = 120;
    public static final int REAR_HIT = 30;
    public static final int REAR_RING = 40;
    public static final int REAR_T = 72;
    public static final int VOLLEY_THROW = 22;
    public static final int VOLLEY_LAND = 46;
    public static final int VOLLEY_T = 66;
    public static final int REGROW_T = 240;
    public static final int CHARGE_GO = 30;
    public static final int CHARGE_RUN = 36;
    public static final int ROAR_HIT = 16;
    public static final int ROAR_T = 50;
    public static final int AVA_ON = 40;
    public static final int AVA_T = 70;
    public static final int LINE_ON = 24;
    public static final int LINE_LEN = 22;
    public static final int LINE_T = 60;
    public static final int CLUB_HIT = 32;
    public static final int CLUB_T = 58;
    public static final int GLAZE_HIT = 26;
    public static final int GLAZE_T = 52;
    public static final float GAIT = 0.075f;
    private static final int FROST = 10283263;
    private static final int BLOW = 15267583;
    private static final int SNOW = 16054524;
    private static final EntityDataAccessor<Boolean> ASLEEP = SynchedEntityData.defineId(IceColossus.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> THROWN = SynchedEntityData.defineId(IceColossus.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FOOT = SynchedEntityData.defineId(IceColossus.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ANGRY = SynchedEntityData.defineId(IceColossus.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> FOG = SynchedEntityData.defineId(IceColossus.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private int calmIn;
    private final List<Vec3> marks = new ArrayList<Vec3>();
    private final List<double[]> icicles = new ArrayList<double[]>();
    private final Set<Integer> rammed = new HashSet<Integer>();
    private final ArrayDeque<BlockPos> raised = new ArrayDeque();
    private static final int MAX_SPIKES = 160;
    private static final int SPIKE_LIFE = 200;
    private int blows;
    private int forced = -1;
    private int last = -1;
    private int before = -1;
    private float lastGait;
    private float stride;
    @Nullable
    private Vec3 gaitAt;
    private Vec3 aim = Vec3.ZERO;
    private Vec3 start = Vec3.ZERO;
    private static final String[] STATES = new String[]{"walk", "wake", "stomp", "sweep", "breath", "rear", "volley", "charge", "roar", "avalanche", "line", "club", "glaze"};
    private final Set<UUID> foughtBy = new HashSet<UUID>();
    private final Set<UUID> welcomed = new HashSet<UUID>();
    private int welcomedAt;
    private final BeastPart head = new BeastPart((Mob)this, 3.0f, 2.7f, 2.0f).on("head", 0.0f, -3.3f, -3.8f);
    private final BeastPart neck = new BeastPart((Mob)this, 2.4f, 2.1f, 1.0f).on("neck", 0.0f, -1.1f, -16.9f);
    private final BeastPart chest = new BeastPart((Mob)this, 3.8f, 3.3f, 1.0f).on("body", 0.0f, -12.7f, -52.0f);
    private final BeastPart hips = new BeastPart((Mob)this, 3.6f, 3.2f, 1.0f).on("body", 0.0f, -12.7f, -12.0f);
    private final BeastPart tailPart = new BeastPart((Mob)this, 1.9f, 1.9f, 1.0f).on("tail1", 0.0f, 1.4f, 12.0f);
    private final BeastPart clubPart = new BeastPart((Mob)this, 3.0f, 3.0f, 1.0f).on("club", -0.7f, -2.9f, 13.4f);
    private final BeastPart legFL = new BeastPart((Mob)this, 1.5f, 2.4f, 1.0f).on("legFL1", 0.8f, 9.7f, -2.0f);
    private final BeastPart legFR = new BeastPart((Mob)this, 1.5f, 2.4f, 1.0f).on("legFR1", -0.8f, 9.7f, -2.0f);
    private final BeastPart legHL = new BeastPart((Mob)this, 1.4f, 2.2f, 1.0f).on("legHL1", 0.0f, 11.2f, 6.6f);
    private final BeastPart legHR = new BeastPart((Mob)this, 1.4f, 2.2f, 1.0f).on("legHR1", 0.0f, 11.2f, 6.6f);
    private final BeastPart thighFL = new BeastPart((Mob)this, 1.8f, 1.9f, 1.0f).on("legFL0", 4.2f, 14.0f, -2.8f);
    private final BeastPart thighFR = new BeastPart((Mob)this, 1.8f, 1.9f, 1.0f).on("legFR0", -4.2f, 14.0f, -2.8f);
    private final BeastPart thighHL = new BeastPart((Mob)this, 1.8f, 1.7f, 1.0f).on("legHL0", 4.2f, 11.2f, -5.6f);
    private final BeastPart thighHR = new BeastPart((Mob)this, 1.8f, 1.7f, 1.0f).on("legHR0", -4.2f, 11.2f, -5.6f);
    private final BeastPart tail2Part = new BeastPart((Mob)this, 1.7f, 1.7f, 1.0f).on("tail2", 0.0f, 2.0f, 8.0f);
    private final BeastPart tail3Part = new BeastPart((Mob)this, 1.5f, 1.5f, 1.0f).on("tail3", 0.0f, 2.0f, 12.0f);
    private final BeastPart tail4Part = new BeastPart((Mob)this, 1.3f, 1.3f, 1.0f).on("tail4", 0.0f, 0.6f, 8.0f);
    private final BeastPart[] parts = new BeastPart[]{this.head, this.neck, this.chest, this.hips, this.tailPart, this.clubPart, this.legFL, this.legFR, this.legHL, this.legHR, this.thighFL, this.thighFR, this.thighHL, this.thighHR, this.tail2Part, this.tail3Part, this.tail4Part};
    private boolean chain;
    private boolean following;
    private int keptOff;
    private int sinceBreath;
    private int sinceClub;
    @Nullable
    private Vec3 lineAt;

    @Override
    public String stateName(int s) {
        return s >= 0 && s < STATES.length ? STATES[s] : super.stateName(s);
    }

    public IceColossus(EntityType<? extends IceColossus> type, Level level) {
        super(type, level, BossEvent.BossBarColor.BLUE);
        this.xpReward = 500;
        this.setId(ENTITY_COUNTER.getAndAdd(this.parts.length + 1) + 1);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 650.0).add(Attributes.ARMOR, 12.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 48.0).add(Attributes.ATTACK_DAMAGE, 16.0).add(Attributes.MOVEMENT_SPEED, 0.2).add((Attribute)ForgeMod.STEP_HEIGHT_ADDITION.get(), 0.9);
    }

    @Override
    protected void defineSynchedData() {
        SyncBuilder b = new SyncBuilder(this.entityData);
        super.defineSynchedData();
        b.define(ASLEEP, false);
        b.define(THROWN, -100000);
        b.define(FOOT, 1);
        b.define(ANGRY, false);
        b.define(FOG, 0);
    }

    public float fog() {
        return Math.min(1.0f, (float)((Integer)this.entityData.get(FOG)).intValue() / 300.0f);
    }

    public boolean angry() {
        return (Boolean)this.entityData.get(ANGRY);
    }

    public void anger(ServerLevel level) {
        if (this.angry()) {
            return;
        }
        this.entityData.set(ANGRY, true);
        if (this.asleep()) {
            this.entityData.set(ASLEEP, false);
        }
        this.voice().shout("angry");
        this.go(8);
    }

    protected InteractionResult mobInteract(Player p, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || this.angry() || !this.isAlive()) {
            return InteractionResult.PASS;
        }
        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (this.asleep()) {
            this.wake();
        } else if (Hooks.COLOSSUS != null && p instanceof ServerPlayer) {
            ServerPlayer sp = (ServerPlayer)p;
            if (this.state() == 0) {
                this.face(p.position());
                Hooks.COLOSSUS.hello(sp, this);
            }
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void answer(Player p, int choice) {
        Level level;
        if (Hooks.COLOSSUS != null) {
            if (p instanceof ServerPlayer) {
                ServerPlayer sp = (ServerPlayer)p;
                if (choice >= 0 && !this.angry() && this.isAlive() && this.distanceToSqr((Entity)p) < 576.0) {
                    Hooks.COLOSSUS.answer(sp, this, choice);
                }
            }
            return;
        }
        super.answer(p, choice);
        if (!this.spared(p) && this.isAlive() && (level = this.level()) instanceof ServerLevel) {
            ServerLevel l = (ServerLevel)level;
            this.anger(l);
            this.setTarget((LivingEntity)p);
        }
    }

    public boolean asleep() {
        return (Boolean)this.entityData.get(ASLEEP);
    }

    public void roused() {
        if (this.asleep()) {
            this.wake();
        }
    }

    public void sleep() {
        this.entityData.set(ASLEEP, true);
    }

    public float sinceThrown(float pt) {
        return (float)(this.level().getGameTime() - (long)((Integer)this.entityData.get(THROWN)).intValue()) + pt;
    }

    public int foot() {
        return (Integer)this.entityData.get(FOOT);
    }

    private boolean ridgeWhole() {
        return this.sinceThrown(0.0f) > 240.0f;
    }

    @Override
    public int woundStyle() {
        return 3;
    }

    @Override
    protected String name() {
        return NAME;
    }

    @Override
    protected boolean greets() {
        return Hooks.COLOSSUS == null;
    }

    @Override
    protected boolean wanders() {
        return false;
    }

    @Override
    public float[] portrait() {
        return new float[]{3.4f, 3.2f};
    }

    @Override
    protected ParticleOptions blood() {
        return BeastFx.SMOKE.get().of(0xDDF4FF, 0.55f);
    }

    @Override
    protected boolean shotsFindWeakSpots() {
        return false;
    }

    @Override
    protected int bleedEvery() {
        return 22;
    }

    @Override
    protected List<ItemStack> loot() {
        return Beasts.withDisc(List.of(new ItemStack((ItemLike)Beasts.COLOSSUS_HEART.get()), new ItemStack((ItemLike)Items.BLUE_ICE, 6 + this.random.nextInt(6))), Beasts.DISC_ICE_COLOSSUS, this.random);
    }

    @Override
    protected int deathColour() {
        return 0xBFF0FF;
    }

    protected SoundEvent getAmbientSound() {
        return ColossusSounds.SNORT.get();
    }

    protected SoundEvent getHurtSound(DamageSource src) {
        return ColossusSounds.HURT.get();
    }

    protected SoundEvent getDeathSound() {
        return ColossusSounds.DEATH.get();
    }

    public int getAmbientSoundInterval() {
        return 160;
    }

    public boolean canFreeze() {
        return false;
    }

    @Override
    protected int dyingTicks() {
        return 80;
    }

    @Override
    protected void tickDeath() {
        Level level = this.level();
        if (level instanceof ServerLevel) {
            ServerLevel l = (ServerLevel)level;
            int d = this.deathTime + 1;
            if (d == 2) {
                this.sound(l, this.position(), ColossusSounds.ROAR.get(), 6.0f, 0.7f);
            }
            if (d == 30) {
                this.impact(l, this.at(3.0, 0.0), 0.9f, 3.5);
                this.sound(l, this.position(), ColossusSounds.SLAM.get(), 5.0f, 0.8f);
            }
            if (d == 44) {
                this.impact(l, this.at(0.0, -2.0), 1.3f, 5.0);
                this.sound(l, this.position(), ColossusSounds.CRASH.get(), 6.0f, 0.7f);
                for (int k = 0; k < 6; ++k) {
                    BeastFx.burst(l, BeastFx.SHARD, 10283263, 1.3f, this.at(-1.0 + (double)k * 0.8, -1.5).add(0.0, 1.5, 0.0), 6, 0.6, 0.3, 0.5);
                }
            }
        }
        super.tickDeath();
    }

    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    protected boolean partsCoverBody() {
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

    public void aiStep() {
        super.aiStep();
        this.placeParts();
    }

    private float pitch(float t) {
        return switch (this.state()) {
            case 5 -> {
                if (t < 22.0f) {
                    yield 36.0f * IceColossus.smooth(t / 22.0f);
                }
                if (t < 28.0f) {
                    yield 36.0f + 4.0f * (t - 22.0f) / 6.0f;
                }
                if (t < 30.0f) {
                    yield Mth.lerp((float)((t - 28.0f) / 2.0f), (float)40.0f, (float)-7.0f);
                }
                yield -7.0f * (1.0f - IceColossus.smooth((t - 30.0f) / 42.0f));
            }
            case 9 -> {
                if (t < 26.0f) {
                    yield 30.0f * IceColossus.smooth(t / 26.0f);
                }
                if (t < 34.0f) {
                    yield 30.0f + 3.0f * (t - 26.0f) / 8.0f;
                }
                if (t < 38.0f) {
                    yield Mth.lerp((float)((t - 34.0f) / 4.0f), (float)33.0f, (float)-6.0f);
                }
                yield -6.0f * (1.0f - IceColossus.smooth((t - 38.0f) / 32.0f));
            }
            default -> 0.0f;
        };
    }

    private float tailSwing(float t) {
        if (this.state() != 3) {
            return 0.0f;
        }
        return t < 15.0f ? -55.0f * IceColossus.smooth(t / 15.0f) : (t < 22.0f ? -66.0f : (t < 30.0f ? Mth.lerp((float)((t - 22.0f) / 8.0f), (float)-66.0f, (float)135.0f) : 135.0f * (1.0f - IceColossus.smooth((t - 30.0f) / 16.0f))));
    }

    private static float smooth(float x) {
        x = Mth.clamp((float)x, (float)0.0f, (float)1.0f);
        return x * x * (3.0f - 2.0f * x);
    }

    private float down() {
        if (this.deathTime > 0) {
            return IceColossus.smooth((float)this.deathTime / 50.0f);
        }
        return this.asleep() ? 1.0f : 0.0f;
    }

    private void placeParts() {
        float t = this.time(0.0f);
        float dn = this.down();
        double p = Math.toRadians(this.pitch(t));
        double hip = -2.9;
        BiFunction<Double, Double, Vec3> body = (ahead, up) -> {
            double a = ahead - hip;
            return this.at(hip + a * Math.cos(p), 0.0).add(0.0, up + a * Math.sin(p), 0.0);
        };
        if (this.level().isClientSide) {
            return;
        }
        this.head.place(body.apply(5.2 + 0.8 * (double)dn, 1.7 - 1.6 * (double)dn));
        this.neck.place(body.apply(3.6 + 0.6 * (double)dn, 2.0 - 1.6 * (double)dn));
        this.legFL.place(this.bodyPoint(3.0, 1.6, 0.0));
        this.legFR.place(this.bodyPoint(3.0, -1.6, 0.0));
        this.legHL.place(this.bodyPoint(-2.4, 1.5, 0.0));
        this.legHR.place(this.bodyPoint(-2.4, -1.5, 0.0));
        this.chest.place(body.apply(2.2, 0.8 - 1.5 * (double)dn));
        this.hips.place(this.at(-2.0, 0.0).add(0.0, 0.6 - 1.4 * (double)dn, 0.0));
        double sw = Math.toRadians(this.tailSwing(t)) + (double)dn * 0.5;
        Vec3 root = this.at(-2.9, 0.0);
        Vec3 back = this.fwd().scale(-1.0);
        Vec3 dir = new Vec3(back.x * Math.cos(sw) - back.z * Math.sin(sw), 0.0, back.x * Math.sin(sw) + back.z * Math.cos(sw));
        this.tailPart.place(root.add(dir.scale(2.6)).add(0.0, 1.4 - 1.0 * (double)dn, 0.0));
        this.clubPart.place(root.add(dir.scale(5.6)).add(0.0, 0.4 - 0.4 * (double)dn, 0.0));
        this.thighFL.place(this.bodyPoint(3.2, 1.7, 1.4 - 1.2 * (double)dn));
        this.thighFR.place(this.bodyPoint(3.2, -1.7, 1.4 - 1.2 * (double)dn));
        this.thighHL.place(this.bodyPoint(-2.2, 1.6, 1.2 - 1.0 * (double)dn));
        this.thighHR.place(this.bodyPoint(-2.2, -1.6, 1.2 - 1.0 * (double)dn));
        this.tail2Part.place(root.add(dir.scale(3.6)).add(0.0, 1.1 - 0.9 * (double)dn, 0.0));
        this.tail3Part.place(root.add(dir.scale(4.4)).add(0.0, 0.8 - 0.7 * (double)dn, 0.0));
        this.tail4Part.place(root.add(dir.scale(5.0)).add(0.0, 0.6 - 0.5 * (double)dn, 0.0));
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        Level level;
        if (src.is(DamageTypeTags.IS_FREEZING)) {
            return false;
        }
        if (src.is(DamageTypeTags.IS_FIRE)) {
            amount *= 1.5f;
        }
        float before = this.getHealth() / this.getMaxHealth();
        boolean hit = super.hurt(src, amount);
        if (hit && (level = this.level()) instanceof ServerLevel) {
            ServerLevel l = (ServerLevel)level;
            Entity object = src.getEntity();
            if (object instanceof Player) {
                Player pl = (Player)object;
                this.foughtBy.add(pl.getUUID());
                if (this.voice().waitingOn(pl)) {
                    this.answer(pl, 1);
                }
                this.anger(l);
            }
            float after = this.getHealth() / this.getMaxHealth();
            for (float at : new float[]{0.8f, 0.6f, 0.4f, 0.2f}) {
                if (!(before >= at) || !(after < at)) continue;
                Vec3 back = this.position().add(0.0, 5.0, 0.0).add(this.fwd().scale(-1.0 + this.random.nextDouble() * 2.0));
                BeastFx.burst(l, BeastFx.SHARD, 10283263, 1.4f, back, 24, 0.8, 0.35, 0.6);
                l.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLUE_ICE.defaultBlockState()), back.x, back.y, back.z, 30, 0.6, 0.4, 0.6, 0.3);
                this.sound(l, back, ColossusSounds.CRYSTAL.get(), 4.0f, 0.8f);
            }
        }
        return hit;
    }

    private void wake() {
        this.entityData.set(ASLEEP, false);
        this.go(1);
    }

    private Vec3 fwd() {
        return Vec3.directionFromRotation((float)0.0f, (float)this.getYRot());
    }

    private Vec3 left() {
        Vec3 f = this.fwd();
        return new Vec3(f.z, 0.0, -f.x);
    }

    private boolean dropAhead(ServerLevel level, double ahead) {
        for (double side : new double[]{-1.8, 0.0, 1.8}) {
            Vec3 q = this.at(ahead, side);
            BlockPos b = BlockPos.containing((double)q.x, (double)(this.getY() - 0.5), (double)q.z);
            boolean floor = false;
            for (int dy = 0; dy <= 4 && !floor; ++dy) {
                floor = !level.getBlockState(b.below(dy)).getCollisionShape((BlockGetter)level, b.below(dy)).isEmpty();
            }
            if (floor) continue;
            return true;
        }
        return false;
    }

    private Vec3 at(double ahead, double side) {
        return this.position().add(this.fwd().scale(ahead)).add(this.left().scale(side));
    }

    private Vec3 breathDir(Vec3 tp) {
        Vec3 m = this.mouth();
        double flat = Math.max(2.0, Math.sqrt((tp.x - m.x) * (tp.x - m.x) + (tp.z - m.z) * (tp.z - m.z)));
        double drop = Mth.clamp((double)((tp.y + 1.2 - m.y) / flat), (double)-0.4, (double)0.4);
        return this.fwd().add(0.0, drop, 0.0).normalize();
    }

    private void breathBite(ServerLevel level, Vec3 m, Vec3 dir, int ph) {
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(m, m).inflate(17.0))) {
            double cos;
            Vec3 to;
            double d;
            Player p;
            if (e == this || e instanceof Player && ((p = (Player)e).isCreative() || p.isSpectator()) || (d = (to = e.position().add(0.0, (double)e.getBbHeight() * 0.5, 0.0).subtract(m)).length()) > 16.5 || d < 0.5 || (cos = to.scale(1.0 / d).dot(dir)) < Math.cos(0.38 + 0.6 / d) || !level.clip(new ClipContext(m, e.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this)).getType().equals(HitResult.Type.MISS) && !level.clip(new ClipContext(m, e.position().add(0.0, 0.3, 0.0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this)).getType().equals(HitResult.Type.MISS)) continue;
            DamageSource src = this.damageSources().mobAttack((LivingEntity)this);
            boolean blocked = e.isDamageSourceBlocked(src);
            e.hurt(src, (float)(4 + ph));
            if (blocked) continue;
            e.setTicksFrozen(Math.min(e.getTicksRequiredToFreeze() + 80, e.getTicksFrozen() + 30));
            e.addEffect(new MobEffectInstance(V.effect(MobEffects.MOVEMENT_SLOWDOWN), 40, 1));
        }
    }

    private void freeze(ServerLevel level, Vec3 m, Vec3 dir) {
        if (!EventHooks.canEntityGrief((Level)level, (Entity)this)) {
            return;
        }
        for (int k = 0; k < 3; ++k) {
            Vec3 d = dir.add(this.random.nextGaussian() * 0.12, this.random.nextGaussian() * 0.06, this.random.nextGaussian() * 0.12).normalize();
            BlockHitResult hit = level.clip(new ClipContext(m, m.add(d.scale(15.0)), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, (Entity)this));
            if (hit.getType() != HitResult.Type.BLOCK) continue;
            BlockPos p = hit.getBlockPos();
            BlockState st = level.getBlockState(p);
            BlockState above = level.getBlockState(p.above());
            if (!above.isAir() && above.canBeReplaced() && above.getFluidState().isEmpty()) {
                level.destroyBlock(p.above(), false);
            }
            if (st.is(Blocks.WATER) || st.getFluidState().isSource() && st.getFluidState().is(FluidTags.WATER)) {
                level.setBlockAndUpdate(p, Blocks.ICE.defaultBlockState());
            } else if (st.is(Blocks.LAVA)) {
                level.setBlockAndUpdate(p, Blocks.OBSIDIAN.defaultBlockState());
            } else {
                if (st.is(Blocks.ICE) || st.is(Blocks.PACKED_ICE) || st.is(Blocks.BLUE_ICE) || !Beasts.soft((BlockGetter)level, p, st) || !st.isCollisionShapeFullBlock((BlockGetter)level, p) || !(st.getDestroySpeed((BlockGetter)level, p) < 5.0f)) continue;
                level.setBlockAndUpdate(p, this.random.nextInt(4) == 0 ? Blocks.PACKED_ICE.defaultBlockState() : Blocks.ICE.defaultBlockState());
            }
            BeastFx.burst(level, BeastFx.FROST, 15399167, 1.0f, Vec3.atCenterOf((Vec3i)p).add(0.0, 0.6, 0.0), 3, 0.4, 0.04, 0.05);
        }
    }

    private Vec3 mouth() {
        return this.at(4.7, 0.0).add(0.0, 1.8, 0.0);
    }

    private Vec3 paw(int foot) {
        return this.at(2.6, 1.8 * (double)foot);
    }

    private Vec3 club() {
        return this.at(-9.0, 0.0);
    }

    private static float yawOf(Vec3 d) {
        return (float)(Math.atan2(d.z, d.x) * 57.29577951308232) - 90.0f;
    }

    private Vec3 ground(ServerLevel level, Vec3 p) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor((double)p.x), Mth.floor((double)p.z));
        if (Math.abs((double)y - this.getY()) > 4.0) {
            y = Mth.floor((double)this.getY());
        }
        return new Vec3(p.x, (double)y, p.z);
    }

    private void impact(ServerLevel level, Vec3 p, float power, double radius) {
        Area.shake(level, p, power, 10.0f + (float)radius * 2.0f, (int)(8.0f + power * 10.0f));
        BeastFx.ring(level, 16054524, p, radius, (int)(12.0 + radius * 4.0));
        BeastFx.burst(level, BeastFx.SHARD, 10283263, 1.2f, p.add(0.0, 0.4, 0.0), (int)(10.0 + radius * 4.0), radius * 0.4, 0.22, 0.5);
        BeastFx.burst(level, BeastFx.FROST, 15267583, 1.2f, p.add(0.0, 0.6, 0.0), 6, radius * 0.5, 0.06, 0.12);
        level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SNOW_BLOCK.defaultBlockState()), p.x, p.y + 0.3, p.z, (int)(14.0 + radius * 6.0), radius * 0.4, 0.3, radius * 0.4, 0.25);
        level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), p.x, p.y + 0.3, p.z, (int)(8.0 + radius * 3.0), radius * 0.3, 0.3, radius * 0.3, 0.3);
    }

    private void snow(ServerLevel level, Vec3 from, Vec3 dir, int n, double speed, double spread) {
        Vec3 d = dir.normalize();
        for (int i = 0; i < n; ++i) {
            Vec3 v = d.add(this.random.nextGaussian() * spread, this.random.nextGaussian() * spread * 0.6, this.random.nextGaussian() * spread).scale(speed * (0.6 + this.random.nextDouble() * 0.6));
            BeastFx.one(level, BeastFx.FROST, 0xF4FAFF, 1.0f, from, v);
        }
    }

    private void sound(ServerLevel level, Vec3 p, SoundEvent s, float vol, float pitch) {
        level.playSound(null, BlockPos.containing((Position)p), s, SoundSource.HOSTILE, vol, pitch * (0.94f + this.random.nextFloat() * 0.12f));
    }

    private void spike(ServerLevel level, Vec3 p, int h) {
        ArrayList<BlockPos> fresh = new ArrayList<BlockPos>();
        ColossusIce.stabCluster(level, this.ground(level, p), h, this.random, fresh);
        this.raised.addAll(fresh);
        ColossusIce.passIn(level, fresh, 200 + this.random.nextInt(60));
        while (this.raised.size() > 160) {
            BlockPos q = this.raised.pollFirst();
            if (!level.getBlockState(q).is((Block)ColossusIce.SPIKE.get())) continue;
            level.destroyBlock(q, false);
        }
    }

    private void smash(ServerLevel level) {
        Vec3 ahead = this.getDeltaMovement().multiply(3.0, 0.0, 3.0);
        int broke = 0;
        for (AABB part : new AABB[]{this.getBoundingBox(), this.chest.getBoundingBox(), this.hips.getBoundingBox()}) {
            AABB box = new AABB(part.minX, this.getY() + 0.6, part.minZ, part.maxX, this.getY() + 3.2, part.maxZ).expandTowards(ahead).inflate(0.4, 0.0, 0.4);
            for (BlockPos q : BlockPos.betweenClosed((BlockPos)BlockPos.containing((double)box.minX, (double)box.minY, (double)box.minZ), (BlockPos)BlockPos.containing((double)box.maxX, (double)box.maxY, (double)box.maxZ))) {
                if (broke >= 24 || !ColossusIce.brittle(level.getBlockState(q)) || this.pillars != null && this.pillars.holds(q)) continue;
                level.destroyBlock(q, false, (Entity)this);
                ++broke;
            }
        }
        if (broke > 0) {
            this.sound(level, this.position(), ColossusSounds.CRYSTAL.get(), 1.5f + (float)broke * 0.2f, 1.2f);
        }
    }

    @Override
    protected void go(int s) {
        if (s != 0 && s != this.last) {
            this.before = this.last;
            this.last = s;
        }
        int was = this.state();
        super.go(s);
        if (s != 0) {
            return;
        }
        boolean heavy = was == 2 || was == 11 || was == 3 || was == 5;
        this.chain = this.phase() >= 3 && heavy && !this.following;
        this.following = false;
    }

    @Override
    protected void daze(ServerLevel level, int ticks) {
        super.daze(level, ticks);
        this.marks.clear();
        if (this.state() != 0) {
            this.go(0);
        }
    }

    @Override
    @Nullable
    protected Player hunt(ServerLevel level, double range) {
        if (this.getTags().contains("test")) {
            return level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), range, p -> true);
        }
        if (!this.angry()) {
            if (Hooks.COLOSSUS == null && !this.asleep()) {
                Player back = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 20.0, q -> {
                    Player pl;
                    return q instanceof Player && this.foughtBy.contains((pl = (Player)q).getUUID()) && !pl.isCreative() && !pl.isSpectator() && pl.isAlive() && !this.spared(pl);
                });
                if (back != null && this.welcomed.add(back.getUUID())) {
                    this.welcomedAt = this.tickCount;
                    this.face(back.position());
                    this.voice().again(back);
                } else if (back != null && this.voice().parley <= 0 && this.tickCount - this.welcomedAt > 210) {
                    this.anger(level);
                    return back;
                }
            }
            return null;
        }
        Player p2 = super.hunt(level, range);
        if (p2 != null) {
            this.calmIn = 0;
        } else if (++this.calmIn > 900) {
            this.calmIn = 0;
            this.entityData.set(ANGRY, false);
            this.welcomed.clear();
        }
        return p2;
    }

    @Override
    protected Pillars newPillars() {
        return new Pillars((LivingEntity)this, ((HalfTransparentBlock)LairBlocks.CLEAR_ICE.get()).defaultBlockState(), ((Block)LairBlocks.FROST_WARD.get()).defaultBlockState(), 10283263, ColossusSounds.CRYSTAL.get(), SoundEvents.GLASS_BREAK);
    }

    @Override
    protected void newPhase(ServerLevel level, int phase) {
        this.go(8);
        if (phase == 2) {
            if (this.pillars == null) {
                this.pillars = this.newPillars();
            }
            this.pillars.raise(level, this.position(), 3, 11.0);
            this.voice().shout("pillars");
        }
    }

    @Override
    public void tick() {
        Level level;
        super.tick();
        if (this.getTags().contains("film")) {
            this.setYBodyRot(this.getYRot());
            this.setYHeadRot(this.getYRot());
            this.yBodyRotO = this.yRotO = this.getYRot();
        }
        if (!this.level().isClientSide && (Integer)this.entityData.get(FOG) > 0 && this.tickCount % 2 == 0) {
            this.entityData.set(FOG, ((Integer)this.entityData.get(FOG) - 1));
        }
        if ((level = this.level()) instanceof ServerLevel) {
            ServerLevel l = (ServerLevel)level;
            if (!this.icicles.isEmpty()) {
                this.icicles(l);
            }
        }
        if (this.level().isClientSide && this.isAlive() && this.phase() >= 3 && !this.asleep() && this.random.nextFloat() < 0.5f) {
            this.level().addParticle((ParticleOptions)BeastFx.FROST.get().of(10283263, 0.7f), this.getX() + (this.random.nextDouble() - 0.5) * 4.0, this.getY() + 2.0 + this.random.nextDouble() * 2.5, this.getZ() + (this.random.nextDouble() - 0.5) * 4.0, 0.0, 0.04, 0.0);
        }
        if (this.level().isClientSide && this.isAlive() && this.walkAnimation.speed() > 0.1f && this.random.nextFloat() < 0.35f) {
            this.level().addParticle((ParticleOptions)BeastFx.FROST.get().of(0xF4FAFF, 0.8f), this.getX() + (this.random.nextDouble() - 0.5) * 3.0, this.getY() + 3.5 + this.random.nextDouble(), this.getZ() + (this.random.nextDouble() - 0.5) * 3.0, 0.0, -0.05, 0.0);
        }
    }

    @Override
    protected void step(ServerLevel level, @Nullable LivingEntity target, int t, int ph) {
        Vec3 tp;
        if (!this.asleep() && (this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4 || this.walkAnimation.speed() > 0.05f || this.state() == 7)) {
            this.smash(level);
        }
        this.footfalls(level);
        Player near = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 20.0, p -> {
            Player pl;
            return !p.isSpectator() && (!(p instanceof Player) || !(pl = (Player)p).isCreative());
        });
        if (this.asleep()) {
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            if (this.tickCount % 40 == 0) {
                BeastFx.burst(level, BeastFx.SMOKE, 0xEEF6FF, 0.9f, this.mouth().add(0.0, -2.0, 0.0), 2, 0.2, 0.01, 0.01);
            }
            if (near != null && this.flatDistance(near.position()) < 14.0) {
                this.wake();
            }
            return;
        }
        if (target == null && this.state() != 1 && this.state() != 8) {
            if (this.state() != 0) {
                this.go(0);
            }
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            if (near != null) {
                this.turn(near.position(), 2.0f);
            }
            return;
        }
        Vec3 vec3 = tp = target != null ? target.position() : this.position().add(this.fwd());
        if (this.forced >= 0 && target != null && this.state() == 0) {
            switch (this.forced) {
                case 2: {
                    this.startStomp(level, tp);
                    break;
                }
                case 3: {
                    this.startSweep(level);
                    break;
                }
                case 4: {
                    this.startBreath(level, tp);
                    break;
                }
                case 5: {
                    this.startRear(level);
                    break;
                }
                case 6: {
                    this.volley(level, tp, ph);
                    break;
                }
                case 7: {
                    this.startCharge(level, tp);
                    break;
                }
                case 9: {
                    this.avalanche(level, tp);
                    break;
                }
                case 10: {
                    this.startLine(level, tp);
                    break;
                }
                case 11: {
                    this.startClub(level, tp);
                    break;
                }
                case 12: {
                    this.startGlaze(level);
                    break;
                }
                case 8: {
                    this.go(8);
                    break;
                }
            }
            this.forced = -1;
            return;
        }
        switch (this.state()) {
            case 1: {
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                if (t == 4) {
                    this.sound(level, this.position(), ColossusSounds.WAKE.get(), 4.0f, 1.0f);
                }
                if (t >= 30 && t < 46 && t % 3 == 0) {
                    BeastFx.burst(level, BeastFx.FROST, 16054524, 1.4f, this.position().add(0.0, 4.0, 0.0), 5, 2.2, 0.15, 0.2);
                }
                if (t == 46) {
                    if (this.angry()) {
                        this.roar(level, 1);
                    } else {
                        this.sound(level, this.position(), ColossusSounds.ROAR.get(), 5.0f, 1.05f);
                        BeastFx.burst(level, BeastFx.FROST, 16054524, 1.2f, this.position().add(0.0, 2.0, 0.0), 10, 3.0, 0.2, 0.1);
                        Area.shake(level, this.position(), 0.5f, 20.0f, 16);
                    }
                }
                if (t < 64) break;
                this.go(0);
                break;
            }
            case 0: {
                this.walk(level, target, tp, t, ph);
                break;
            }
            case 2: {
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                if (t < 14 && target != null) {
                    this.turn(tp, 4.0f);
                }
                Vec3 p2 = this.at(3.4, 1.4 * (double)this.foot());
                if (t == 20) {
                    this.hit(level, Area.circle(p2, 4.2f), 9 + 2 * ph, 0.5, 0.8, 60);
                    this.impact(level, p2, 0.8f, 3.4);
                    this.sound(level, p2, ColossusSounds.STOMP.get(), 4.0f, 1.0f);
                    for (int k = 0; k < 5; ++k) {
                        double a = this.random.nextDouble() * Math.PI * 2.0;
                        double r = 2.0 + this.random.nextDouble() * 1.4;
                        this.spike(level, p2.add(Math.cos(a) * r, 0.0, Math.sin(a) * r), 1 + this.random.nextInt(3));
                    }
                    ++this.blows;
                }
                if (t < 42) break;
                this.go(0);
                break;
            }
            case 3: {
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                if (t == 16) {
                    this.sound(level, this.club(), ColossusSounds.SWEEP.get(), 4.0f, 1.0f);
                }
                if (t < 14 && target != null) {
                    this.turn(this.position().add(this.position().subtract(tp)), 3.0f);
                }
                if (t == 22) {
                    Area a = Area.cone(this.position(), this.getYRot() + 180.0f, 10.0f, 1.45f);
                    this.hit(level, a, 10 + 2 * ph, 0.6, 1.5, 40);
                    for (int k = -4; k <= 4; ++k) {
                        Vec3 d = this.fwd().scale(-1.0).yRot((float)((double)k * 0.32));
                        Vec3 p3 = this.position().add(d.scale(8.0));
                        BeastFx.burst(level, BeastFx.SHARD, 10283263, 1.0f, p3.add(0.0, 0.8, 0.0), 4, 0.6, 0.2, 0.3);
                        BeastFx.one(level, BeastFx.DUST, 16054524, 2.0f, p3.add(0.0, 0.3, 0.0), d.yRot(1.5707964f).scale(0.25));
                    }
                    Area.shake(level, this.club(), 0.4f, 14.0f, 8);
                    ++this.blows;
                }
                if (t < 46) break;
                this.go(0);
                break;
            }
            case 4: {
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                Vec3 m = this.mouth();
                if (t < 28) {
                    this.turn(tp, 3.0f);
                } else if (t < 104) {
                    this.turn(tp, 1.8f + 0.4f * (float)ph);
                    if (t == 28) {
                        this.sound(level, m, ColossusSounds.BREATH.get(), 5.0f, 1.0f);
                        FightLog.row(this, "swing", "breath");
                    }
                    this.entityData.set(FOG, Math.min(700, (Integer)this.entityData.get(FOG) + 7));
                    Vec3 dir = this.breathDir(tp);
                    BlockHitResult stop = level.clip(new ClipContext(m, m.add(dir.scale(16.0)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this));
                    double reach = stop.getType() == HitResult.Type.MISS ? 16.0 : Math.max(2.0, stop.getLocation().distanceTo(m));
                    Frost.tornado(level, m, dir, t - 28, reach, 1);
                    if (t % 3 == 0) {
                        Vec3 g = this.ground(level, m.add(dir.multiply(1.0, 0.0, 1.0).normalize().scale(3.0 + this.random.nextDouble() * 7.0)));
                        BeastFx.burst(level, BeastFx.FROST, 15399167, 1.0f, g.add(0.0, 0.2, 0.0), 2, 0.6, 0.03, 0.02);
                    }
                    if (t % 5 == 0) {
                        this.breathBite(level, m, dir, ph);
                    }
                    if (t % 2 == 0) {
                        this.freeze(level, m, dir);
                    }
                }
                if (t < 120) break;
                ++this.blows;
                this.go(0);
                break;
            }
            case 5: {
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                if (t < 22 && target != null) {
                    this.turn(tp, 3.0f);
                }
                Vec3 p4 = this.at(3.6, 0.0);
                if (t == 6) {
                    this.sound(level, this.position(), ColossusSounds.ROAR.get(), 3.0f, 1.25f);
                }
                if (t == 30) {
                    this.hit(level, Area.circle(p4, 5.0f), 22 + 4 * ph, 0.9, 1.0, 60);
                    this.impact(level, p4, 1.2f, 5.0);
                    this.sound(level, p4, ColossusSounds.SLAM.get(), 5.0f, 1.0f);
                    Area.ring(p4, 5.0f, 10.0f).show(level, 10, 10283263);
                }
                if (t == 40) {
                    this.hit(level, Area.ring(p4, 5.0f, 10.0f), 7 + ph, 0.9, 0.4, 40);
                    for (int k = 0; k < 18; ++k) {
                        double a = (double)k * Math.PI * 2.0 / 18.0 + this.random.nextDouble() * 0.2;
                        double r = 6.5 + this.random.nextDouble() * 2.5;
                        Vec3 q = p4.add(Math.cos(a) * r, 0.0, Math.sin(a) * r);
                        this.spike(level, q, 2 + this.random.nextInt(2));
                        BeastFx.burst(level, BeastFx.SHARD, 10283263, 1.0f, this.ground(level, q).add(0.0, 0.5, 0.0), 3, 0.3, 0.15, 0.5);
                    }
                    this.sound(level, p4, ColossusSounds.CRYSTAL.get(), 4.0f, 0.7f);
                    Area.shake(level, p4, 0.5f, 16.0f, 10);
                    ++this.blows;
                }
                if (t < 72) break;
                this.go(0);
                break;
            }
            case 6: {
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                Vec3 back = this.position().add(0.0, 5.5, 0.0).add(this.fwd().scale(-0.5));
                if (t < 22 && t % 3 == 0) {
                    BeastFx.burst(level, BeastFx.SHARD, 0xDFFAFF, 0.7f, back, 3, 1.8, 0.04, 0.05);
                }
                if (t == 22) {
                    this.entityData.set(THROWN, ((int)level.getGameTime()));
                    this.sound(level, back, ColossusSounds.VOLLEY.get(), 4.0f, 1.0f);
                    BeastFx.jet(level, BeastFx.SHARD, 10283263, 1.2f, back, new Vec3(0.0, 1.0, 0.0), 10, 0.9, 0.35);
                    double T = 24.0;
                    for (Vec3 q : this.marks) {
                        Vec3 from = back.add((this.random.nextDouble() - 0.5) * 2.0, 0.0, (this.random.nextDouble() - 0.5) * 2.0);
                        Vec3 d = q.add(0.0, 0.3, 0.0).subtract(from);
                        Vec3 v = new Vec3(d.x / T, (d.y + 0.025 * T * (T + 1.0)) / T, d.z / T);
                        ColossusIce.IceShard.throwFrom(level, from, v, false, true, (int)T + 4);
                    }
                    BeastFx.burst(level, BeastFx.FROST, 16054524, 1.3f, back, 6, 1.5, 0.08, 0.2);
                }
                if (t == 46) {
                    for (Vec3 q : this.marks) {
                        this.hit(level, Area.circle(q, 2.2f), 8 + ph, 0.5, 0.6, 60);
                        this.impact(level, q, 0.35f, 2.2);
                        this.spike(level, q, 2 + this.random.nextInt(2));
                    }
                    if (!this.marks.isEmpty()) {
                        this.sound(level, this.marks.get(0), ColossusSounds.CRYSTAL.get(), 4.0f, 1.0f);
                    }
                    this.marks.clear();
                    ++this.blows;
                }
                if (t < 66) break;
                this.go(0);
                break;
            }
            case 7: {
                this.charge(level, t, ph);
                break;
            }
            case 10: {
                int step;
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                if (t < 24) {
                    this.turn(this.position().add(this.aim), 1.0f);
                }
                if (t == 24) {
                    this.impact(level, this.paw(1), 0.6f, 2.0);
                    this.sound(level, this.paw(1), ColossusSounds.STOMP.get(), 4.0f, 1.1f);
                }
                if ((step = t - 24) == 0) {
                    Vec3 lead = target != null ? tp.add(target.getDeltaMovement().multiply(6.0, 0.0, 6.0)) : this.position().add(this.aim.scale(10.0));
                    Vec3 d = lead.subtract(this.position()).multiply(1.0, 0.0, 1.0);
                    if (d.lengthSqr() > 0.001) {
                        this.aim = d.normalize();
                    }
                    this.lineAt = this.position().add(this.aim.scale(3.0));
                }
                if (step >= 0 && step < 22 && this.lineAt != null) {
                    Vec3 want;
                    if (target != null && (want = tp.subtract(this.lineAt).multiply(1.0, 0.0, 1.0)).lengthSqr() > 1.0) {
                        double turn = Mth.clamp((float)Mth.wrapDegrees((float)((float)(Math.toDegrees(Math.atan2(want.z, want.x)) - Math.toDegrees(Math.atan2(this.aim.z, this.aim.x))))), (float)-6.0f, (float)6.0f);
                        this.aim = this.aim.yRot((float)Math.toRadians(-turn)).normalize();
                    }
                    this.lineAt = this.lineAt.add(this.aim.scale(1.35));
                    Vec3 p5 = this.ground(level, this.lineAt);
                    Vec3 side = new Vec3(this.aim.z, 0.0, -this.aim.x).scale((this.random.nextDouble() - 0.5) * 0.8);
                    this.spike(level, p5.add(side), step % 3 == 0 ? 3 : 2);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(p5, p5).inflate(2.2, 3.0, 2.2))) {
                        if (e == this || !Area.circle(p5, 1.9f).contains((Entity)e)) continue;
                        for (int k = 0; k < 5; ++k) {
                            double a = (double)k * Math.PI * 2.0 / 5.0 + this.random.nextDouble();
                            this.spike(level, this.ground(level, e.position().add(Math.cos(a) * 1.3, 0.0, Math.sin(a) * 1.3)), 2);
                        }
                    }
                    this.hit(level, Area.circle(p5, 1.9f), 6 + ph, 1.0, 0.3, 40);
                    if (step % 2 == 0) {
                        this.sound(level, p5, ColossusSounds.CRYSTAL.get(), 2.5f, 0.8f + (float)step * 0.02f);
                    }
                }
                if (t < 60) break;
                ++this.blows;
                this.go(0);
                break;
            }
            case 11: {
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                if (target != null && t < 26) {
                    this.turn(this.position().add(this.position().subtract(tp)), t < 16 ? 12.0f : 2.5f);
                }
                if (t == 18) {
                    Area.circle(this.clubAt(), 3.6f).show(level, 14, 15267583);
                    this.sound(level, this.club(), ColossusSounds.SWEEP.get(), 4.0f, 0.7f);
                }
                if (t == 32) {
                    Vec3 p6 = this.ground(level, this.clubAt());
                    this.hit(level, Area.circle(p6, 4.2f), 11 + 2 * ph, 1.1, 0.5, 60);
                    this.impact(level, p6, 1.3f, 4.0);
                    this.sound(level, p6, ColossusSounds.SLAM.get(), 5.0f, 0.85f);
                    ++this.blows;
                }
                if (t < 58) break;
                this.go(0);
                break;
            }
            case 12: {
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                if (t == 26) {
                    this.impact(level, this.at(3.2, 0.0), 1.0f, 4.0);
                    this.sound(level, this.position(), ColossusSounds.SLAM.get(), 5.0f, 1.2f);
                    this.sound(level, this.position(), ColossusSounds.CRYSTAL.get(), 4.0f, 1.4f);
                    this.hit(level, Area.circle(this.at(3.2, 0.0), 4.0f), 7 + ph, 0.6, 0.6, 80);
                }
                if (t >= 26 && t < 38) {
                    this.glaze(level, t - 26);
                }
                if (t < 52) break;
                this.go(0);
                break;
            }
            case 8: {
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                if (t == 2) {
                    this.sound(level, this.position(), ColossusSounds.ROAR.get(), 6.0f, 0.9f);
                }
                if (t == 16) {
                    this.roar(level, ph);
                    FightLog.row(this, "swing", "roar");
                }
                if (t < 50) break;
                if (ph >= 3) {
                    this.avalanche(level, tp);
                    break;
                }
                this.go(0);
                break;
            }
            case 9: {
                this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                if (t < 40) {
                    for (Vec3 q : this.marks) {
                        if (!(this.random.nextFloat() < 0.5f)) continue;
                        level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SNOW_BLOCK.defaultBlockState()), q.x, q.y + 7.0 + this.random.nextDouble() * 3.0, q.z, 3, 1.0, 0.4, 1.0, 0.02);
                    }
                }
                if (t == 40) {
                    for (Vec3 q : this.marks) {
                        this.hit(level, Area.circle(q, 2.6f), 9 + ph, 0.3, 0.4, 80);
                        this.impact(level, q, 0.4f, 2.6);
                    }
                    if (!this.marks.isEmpty()) {
                        this.sound(level, this.position(), ColossusSounds.AVALANCHE.get(), 6.0f, 1.0f);
                    }
                    this.marks.clear();
                }
                if (t < 70) break;
                this.go(0);
                break;
            }
            default: {
                this.go(0);
            }
        }
    }

    @Override
    protected void face(Vec3 at) {
        if (!this.getTags().contains("film")) {
            super.face(at);
        }
    }

    private float turn(Vec3 at, float max) {
        if (this.getTags().contains("film")) {
            this.setYBodyRot(this.getYRot());
            this.setYHeadRot(this.getYRot());
            return 0.0f;
        }
        float want = IceColossus.yawOf(at.subtract(this.position()));
        float d = Mth.wrapDegrees((float)(want - this.getYRot()));
        float yaw = this.getYRot() + Mth.clamp((float)d, (float)(-max), (float)max);
        this.setYRot(yaw);
        this.setYBodyRot(yaw);
        this.setYHeadRot(want);
        return Math.abs(Mth.wrapDegrees((float)(want - yaw)));
    }

    private void walk(ServerLevel level, @Nullable LivingEntity target, Vec3 tp, int t, int ph) {
        int pick;
        boolean far;
        float off = this.turn(tp, (3.0f + 1.2f * (float)ph) * (ph >= 3 ? 1.3f : 1.0f));
        double d = this.flatDistance(tp);
        if (this.chain && target != null && t < 4) {
            this.chain = false;
            this.following = true;
            if (off > 100.0f && d < 9.0) {
                this.startSweep(level);
            } else if (d < 7.0) {
                this.startStomp(level, tp);
            } else if (d < 13.0) {
                this.startClub(level, tp);
            } else if (d < 24.0) {
                this.startLine(level, tp);
            } else {
                this.following = false;
            }
            if (this.following) {
                return;
            }
        }
        if (d > 5.5 && !this.dropAhead(level, 4.5) && !this.getTags().contains("film")) {
            double sp = (0.11 + 0.025 * (double)ph) * (ph >= 3 ? 1.2 : 1.0) * Mth.clamp((double)(1.0f - (off - 30.0f) / 60.0f), (double)0.15, (double)1.0);
            Vec3 dir = this.fwd().scale(sp);
            this.setDeltaMovement(dir.x, this.getDeltaMovement().y, dir.z);
        } else {
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
        }
        if (target == null || t < (ph >= 3 ? 14 : (ph == 2 ? 20 : 28))) {
            return;
        }
        if (!(!(off > 40.0f) || d < 13.0 && off > 100.0f)) {
            return;
        }
        boolean bl = far = d >= 12.0 || this.ranged(target) && d >= 8.0;
        this.keptOff = far ? Math.min(400, this.keptOff + (ph >= 3 ? 14 : 20)) : Math.max(0, this.keptOff - 40);
        float press = 1.0f + (float)this.keptOff / 100.0f;
        float[] w = new float[13];
        if (d < 7.0) {
            w[2] = 3.0f;
        }
        if (ph >= 2 && d < 9.0) {
            w[5] = 2.0f;
        }
        if (d < 9.0 && off > 100.0f) {
            w[3] = 4.0f;
        }
        if (d >= 4.0 && d < 17.0) {
            w[4] = 2.0f * (1.0f + 0.35f * (float)this.sinceBreath);
        }
        if (d >= 7.0 && d < 24.0) {
            w[10] = 1.2f;
        }
        if (far && this.ridgeWhole()) {
            w[6] = 2.0f * press;
        }
        if (far && (ph >= 2 || this.keptOff >= 200)) {
            w[7] = 2.5f * press;
        }
        if (far && w[10] > 0.0f) {
            w[10] = w[10] * (1.0f + (press - 1.0f) * 0.5f);
        }
        if (ph >= 3 && this.blows >= 5) {
            w[9] = 6.0f;
        }
        if (d >= 4.0 && d < 13.0) {
            w[11] = 2.2f * (1.0f + 0.35f * (float)this.sinceClub);
        }
        if (off > 40.0f) {
            for (int s2 = 0; s2 < w.length; ++s2) {
                if (s2 == 3 || s2 == 11) continue;
                w[s2] = 0.0f;
            }
        }
        if (ph >= 2 && d < 16.0 && !this.glazed(level)) {
            w[12] = 2.0f;
        }
        float sum = 0.0f;
        for (int s = 0; s < w.length; ++s) {
            if (s == this.last) {
                int n = s;
                w[n] = w[n] * 0.2f;
            } else if (s == this.before) {
                int n = s;
                w[n] = w[n] * 0.55f;
            }
            sum += w[s];
        }
        if (sum <= 0.0f) {
            return;
        }
        float r = this.random.nextFloat() * sum;
        for (pick = 0; pick < w.length - 1; ++pick) {
            r -= w[pick];
            if (!(r > 0.0f)) break;
        }
        if (w[pick] <= 0.0f) {
            return;
        }
        this.sinceBreath = pick == 4 ? 0 : this.sinceBreath + 1;
        this.sinceClub = pick == 11 ? 0 : this.sinceClub + 1;
        switch (pick) {
            case 2: {
                this.startStomp(level, tp);
                break;
            }
            case 5: {
                this.startRear(level);
                break;
            }
            case 3: {
                this.startSweep(level);
                break;
            }
            case 4: {
                this.startBreath(level, tp);
                break;
            }
            case 10: {
                this.startLine(level, tp);
                break;
            }
            case 6: {
                this.volley(level, tp, ph);
                break;
            }
            case 7: {
                this.startCharge(level, tp);
                break;
            }
            case 9: {
                this.blows = 0;
                this.avalanche(level, tp);
                break;
            }
            case 11: {
                this.startClub(level, tp);
                break;
            }
            case 12: {
                this.startGlaze(level);
                break;
            }
        }
    }

    private Vec3 clubAt() {
        return this.at(-8.6, 0.0);
    }

    private void startClub(ServerLevel level, Vec3 tp) {
        this.go(11);
    }

    private void startGlaze(ServerLevel level) {
        Area.circle(this.position(), 12.0f).show(level, 26, 10283263);
        this.sound(level, this.position(), ColossusSounds.ROAR.get(), 4.0f, 1.4f);
        this.go(12);
    }

    private boolean glazed(ServerLevel level) {
        int n = 0;
        for (int k = 0; k < 8; ++k) {
            double a = (double)k * Math.PI / 4.0;
            BlockPos q = BlockPos.containing((Position)this.ground(level, this.position().add(Math.cos(a) * 7.0, 0.0, Math.sin(a) * 7.0)));
            if (!level.getBlockState(q).is((Block)ColossusIce.GLAZE.get())) continue;
            ++n;
        }
        return n >= 3;
    }

    private void glaze(ServerLevel level, int ring) {
        if (!EventHooks.canEntityGrief((Level)level, (Entity)this)) {
            return;
        }
        double r0 = ring;
        double r1 = ring + 1;
        int x = (int)(-r1);
        while ((double)x <= r1) {
            int z = (int)(-r1);
            while ((double)z <= r1) {
                double d = Math.sqrt(x * x + z * z);
                if (!(d < r0) && !(d >= r1) && this.random.nextInt(9) != 0) {
                    BlockPos q = BlockPos.containing((Position)this.ground(level, this.position().add((double)x, 0.0, (double)z)));
                    for (int dy = 1; dy >= -2; --dy) {
                        BlockPos p = q.above(dy);
                        BlockState here = level.getBlockState(p);
                        if (!here.isAir() && (!here.is(Blocks.SNOW) || (Integer)here.getValue((Property)SnowLayerBlock.LAYERS) != 1) || !((Glaze)(ColossusIce.GLAZE.get())).defaultBlockState().canSurvive((LevelReader)level, p)) continue;
                        level.setBlockAndUpdate(p, ((Glaze)(ColossusIce.GLAZE.get())).defaultBlockState());
                        if (this.random.nextInt(4) != 0) break;
                        BeastFx.one(level, BeastFx.FROST, 15399167, 0.5f, Vec3.atBottomCenterOf((Vec3i)p).add(0.0, 0.2, 0.0), new Vec3(0.0, 0.03, 0.0));
                        break;
                    }
                }
                ++z;
            }
            ++x;
        }
    }

    private void startStomp(ServerLevel level, Vec3 tp) {
        int foot = this.left().dot(tp.subtract(this.position())) >= 0.0 ? 1 : -1;
        this.entityData.set(FOOT, foot);
        Area.circle(this.paw(foot), 3.4f).show(level, 20, 15267583);
        this.go(2);
    }

    private void startSweep(ServerLevel level) {
        Area.cone(this.position(), this.getYRot() + 180.0f, 10.0f, 1.45f).show(level, 22, 15267583);
        this.go(3);
    }

    private void startBreath(ServerLevel level, Vec3 tp) {
        Area.cone(this.position(), this.getYRot(), 16.0f, 0.6f).show(level, 28, 10283263);
        this.sound(level, this.mouth(), ColossusSounds.INHALE.get(), 4.0f, 1.0f);
        this.go(4);
    }

    private void startRear(ServerLevel level) {
        Area.circle(this.at(3.4, 0.0), 5.0f).show(level, 30, 15267583);
        this.go(5);
    }

    private void volley(ServerLevel level, Vec3 tp, int ph) {
        this.marks.clear();
        this.marks.add(this.ground(level, tp));
        for (int k = 0; k < 4 + 2 * ph; ++k) {
            double a = this.random.nextDouble() * Math.PI * 2.0;
            double r = 2.5 + this.random.nextDouble() * 4.5;
            this.marks.add(this.ground(level, tp.add(Math.cos(a) * r, 0.0, Math.sin(a) * r)));
        }
        for (Vec3 q : this.marks) {
            Area.circle(q, 2.2f).show(level, 46, 10283263);
        }
        this.go(6);
    }

    private void startLine(ServerLevel level, Vec3 tp) {
        this.aim = tp.subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize();
        Area.line(this.position().add(this.aim.scale(3.0)), IceColossus.yawOf(this.aim), 22.0f, 2.4f).show(level, 24, 10283263);
        this.sound(level, this.position(), ColossusSounds.ROAR.get(), 3.0f, 1.3f);
        this.go(10);
    }

    private void startCharge(ServerLevel level, Vec3 tp) {
        this.aim = this.fwd();
        Area.line(this.position(), IceColossus.yawOf(this.aim), 20.0f, 3.2f).show(level, 30, 15267583);
        this.rammed.clear();
        this.go(7);
    }

    private void charge(ServerLevel level, int t, int ph) {
        boolean wall;
        if (t < 30) {
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            this.setYRot(IceColossus.yawOf(this.aim));
            this.setYBodyRot(this.getYRot());
            if (t == 6 || t == 16) {
                this.sound(level, this.paw(1), ColossusSounds.SCRAPE.get(), 3.0f, 1.0f);
                BeastFx.burst(level, BeastFx.DUST, 16054524, 1.8f, this.paw(1).add(0.0, 0.2, 0.0), 8, 0.6, 0.12, 0.1);
                level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SNOW_BLOCK.defaultBlockState()), this.paw((int)1).x, this.paw((int)1).y + 0.2, this.paw((int)1).z, 12, 0.5, 0.1, 0.5, 0.2);
            }
            if (t == 22) {
                BeastFx.burst(level, BeastFx.SMOKE, 0xEEF6FF, 1.1f, this.mouth().add(0.0, -0.6, 0.0), 8, 0.3, 0.06, 0.02);
            }
            if (t == 29) {
                this.start = this.position();
                this.sound(level, this.position(), ColossusSounds.CHARGE.get(), 5.0f, 1.0f);
            }
            return;
        }
        double speed = 0.62 + 0.06 * (double)ph;
        this.setDeltaMovement(this.aim.x * speed, this.getDeltaMovement().y, this.aim.z * speed);
        if (t % 4 == 0) {
            Area.shake(level, this.position(), 0.35f, 12.0f, 6);
            BeastFx.ring(level, 16054524, this.position(), 1.5, 8);
        }
        Area front = Area.circle(this.at(3.8, 0.0), 3.2f);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.0, 2.0, 3.0))) {
            if (e == this || !front.contains((Entity)e) || !this.rammed.add(e.getId())) continue;
            this.hit(level, Area.circle(e.position(), 0.5f), 18 + 3 * ph, 0.7, 2.2, 0);
            this.sound(level, e.position(), ColossusSounds.CRASH.get(), 3.0f, 1.3f);
        }
        boolean bl = wall = this.horizontalCollision && t > 33;
        if (!wall && this.dropAhead(level, 5.5)) {
            BeastFx.burst(level, BeastFx.DUST, 16054524, 2.2f, this.at(2.5, 0.0).add(0.0, 0.2, 0.0), 14, 1.2, 0.2, 0.1);
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            this.go(0);
            return;
        }
        if (wall) {
            Vec3 p = this.at(3.5, 0.0);
            this.impact(level, p.add(0.0, 1.0, 0.0), 1.2f, 3.5);
            this.sound(level, p, ColossusSounds.CRASH.get(), 6.0f, 0.8f);
            this.setDeltaMovement(-this.aim.x * 0.3, 0.2, -this.aim.z * 0.3);
            this.go(0);
            this.daze(level, 90);
        } else if (t >= 66 || this.position().distanceTo(this.start) > 22.0) {
            BeastFx.burst(level, BeastFx.DUST, 16054524, 2.2f, this.at(2.5, 0.0).add(0.0, 0.2, 0.0), 14, 1.2, 0.2, 0.1);
            this.setDeltaMovement(this.aim.x * 0.15, this.getDeltaMovement().y, this.aim.z * 0.15);
            this.go(0);
        }
    }

    private void roar(ServerLevel level, int ph) {
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(16.0, 8.0, 16.0))) {
            Vec3 out;
            double d;
            if (p.isCreative() || p.isSpectator() || (d = (out = p.position().subtract(this.position()).multiply(1.0, 0.0, 1.0)).length()) > 16.0) continue;
            out = d < 0.001 ? new Vec3(1.0, 0.0, 0.0) : out.scale(1.0 / d);
            double f = 0.9 * (1.0 - d / 20.0);
            p.push(out.x * f, 0.25, out.z * f);
            p.hurtMarked = true;
        }
        this.shakeIcicles(level, ph);
        this.hit(level, Area.circle(this.position(), 6.0f), 4 + ph, 0.4, 0.8, 40);
        Area.shake(level, this.position(), 1.0f, 28.0f, 26);
        level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SNOW_BLOCK.defaultBlockState()), this.getX(), this.getY() + 1.0, this.getZ(), 60, 3.0, 0.8, 3.0, 0.3);
        BeastFx.burst(level, BeastFx.FROST, 16054524, 1.2f, this.position().add(0.0, 2.0, 0.0), 12, 3.0, 0.25, 0.1);
        BeastFx.ring(level, 16054524, this.position(), 4.0, 36);
        for (int k = 0; k < 12; ++k) {
            double a = (double)k * Math.PI * 2.0 / 12.0 + this.random.nextDouble() * 0.3;
            double r = 5.5 + this.random.nextDouble() * 1.5;
            this.spike(level, this.position().add(Math.cos(a) * r, 0.0, Math.sin(a) * r), 1 + this.random.nextInt(3));
        }
    }

    private void shakeIcicles(ServerLevel level, int ph) {
        BlockPos c = this.blockPosition();
        ArrayList<BlockPos> tips = new ArrayList<BlockPos>();
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int dx = -18; dx <= 18; ++dx) {
            block1: for (int dz = -18; dz <= 18; ++dz) {
                if (dx * dx + dz * dz > 324) continue;
                for (int dy = 2; dy <= 28; ++dy) {
                    m.set(c.getX() + dx, c.getY() + dy, c.getZ() + dz);
                    BlockState st = level.getBlockState((BlockPos)m);
                    if (!Hooks.ICICLE_TIP.test(st)) continue;
                    tips.add(m.immutable());
                    continue block1;
                }
            }
        }
        Collections.shuffle(tips, new Random(this.random.nextLong()));
        int n = 0;
        for (BlockPos tip : tips) {
            if (n >= 22) break;
            BlockPos q = tip;
            while (Hooks.ICICLE.test(level.getBlockState(q))) {
                level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
                q = q.above();
            }
            this.drop(level, Vec3.atCenterOf((Vec3i)tip), 4 + this.random.nextInt(22));
            ++n;
        }
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(20.0, 8.0, 20.0))) {
            if (p.isCreative() || p.isSpectator() || n >= 30) continue;
            for (int k = 0; k < 3; ++k) {
                double a = this.random.nextDouble() * Math.PI * 2.0;
                double r = k == 0 ? 0.5 : 1.5 + this.random.nextDouble() * 3.0;
                BlockPos at = BlockPos.containing((double)(p.getX() + Math.cos(a) * r), (double)(p.getY() + 2.0), (double)(p.getZ() + Math.sin(a) * r));
                for (int dy = 0; dy < 22; ++dy) {
                    if (level.getBlockState(at.above(dy)).isAir()) continue;
                    if (dy <= 2) break;
                    this.drop(level, Vec3.atCenterOf((Vec3i)at.above(dy - 1)), 6 + this.random.nextInt(18));
                    break;
                }
                ++n;
            }
        }
    }

    private void drop(ServerLevel level, Vec3 from, int delay) {
        Vec3 floor = this.ground(level, from.subtract(0.0, 1.0, 0.0));
        double h = Math.max(1.0, from.y - floor.y);
        int fall = (int)Math.ceil((-0.15 + Math.sqrt(0.0225 + 0.1 * h)) / 0.05);
        Area.circle(floor, 1.4f).show(level, delay + fall, 16054524);
        this.icicles.add(new double[]{from.x, from.y, from.z, floor.y, this.tickCount + delay, this.tickCount + delay + fall});
    }

    private void icicles(ServerLevel level) {
        int ph = this.phase();
        Iterator<double[]> it = this.icicles.iterator();
        while (it.hasNext()) {
            double[] i = it.next();
            if ((double)this.tickCount < i[4]) {
                if (this.tickCount % 4 != 0) continue;
                BeastFx.burst(level, BeastFx.FROST, 0xF4FAFF, 0.8f, new Vec3(i[0], i[1] - 0.3, i[2]), 2, 0.15, 0.005, 0.0);
                continue;
            }
            if (this.tickCount == (int)i[4]) {
                ColossusIce.IceShard.throwFrom(level, new Vec3(i[0], i[1] - 0.4, i[2]), new Vec3(0.0, -0.15, 0.0), false, true, 80).asIcicle();
                level.playSound(null, BlockPos.containing((double)i[0], (double)i[1], (double)i[2]), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 0.8f, 1.6f);
            }
            if (!((double)this.tickCount >= i[5])) continue;
            Vec3 at = new Vec3(i[0], i[3], i[2]);
            for (LivingEntity e2 : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(1.4, 2.5, 1.4), e -> e != this)) {
                Player p;
                if (e2 instanceof Player && ((p = (Player)e2).isCreative() || p.isSpectator())) continue;
                e2.hurt(this.damageSources().mobAttack((LivingEntity)this), (float)(5 + ph));
                e2.setTicksFrozen(Math.min(e2.getTicksRequiredToFreeze() + 40, e2.getTicksFrozen() + 60));
            }
            level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), at.x, at.y + 0.3, at.z, 18, 0.4, 0.2, 0.4, 0.2);
            BeastFx.burst(level, BeastFx.FROST, 16054524, 0.9f, at.add(0.0, 0.3, 0.0), 6, 0.6, 0.12, 0.15);
            it.remove();
        }
    }

    private void avalanche(ServerLevel level, Vec3 tp) {
        this.marks.clear();
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(24.0, 8.0, 24.0))) {
            if (p.isCreative() || p.isSpectator()) continue;
            this.marks.add(this.ground(level, p.position()));
        }
        while (this.marks.size() < 9) {
            double a = this.random.nextDouble() * Math.PI * 2.0;
            double r = 4.0 + this.random.nextDouble() * 12.0;
            this.marks.add(this.ground(level, tp.add(Math.cos(a) * r, 0.0, Math.sin(a) * r)));
        }
        for (Vec3 q : this.marks) {
            Area.circle(q, 2.6f).show(level, 40, 16054524);
        }
        this.sound(level, this.position(), ColossusSounds.ROAR.get(), 6.0f, 0.8f);
        this.go(9);
    }

    private void footfalls(ServerLevel level) {
        double moved = this.gaitAt == null ? 0.0 : Math.sqrt((this.getX() - this.gaitAt.x) * (this.getX() - this.gaitAt.x) + (this.getZ() - this.gaitAt.z) * (this.getZ() - this.gaitAt.z));
        this.gaitAt = this.position();
        this.stride += (float)Math.min(moved, 0.25) * 4.0f;
        float g = this.stride * 0.075f;
        if (moved > 0.0125 && this.state() != 7) {
            float[] ph = new float[]{0.0f, 0.25f, 0.5f, 0.75f};
            double[][] feet = new double[][]{{-2.4, 1.7}, {2.6, 1.8}, {-2.4, -1.7}, {2.6, -1.8}};
            for (int i = 0; i < 4; ++i) {
                if (Mth.floor((float)(g + ph[i])) <= Mth.floor((float)(this.lastGait + ph[i]))) continue;
                Vec3 p = this.at(feet[i][0], feet[i][1]);
                this.sound(level, p, ColossusSounds.STEP.get(), 3.0f, 1.0f);
                BeastFx.ring(level, 16054524, p, 1.2, 6);
                Area.shake(level, p, 0.12f, 9.0f, 4);
            }
        }
        this.lastGait = g;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Asleep", this.asleep());
        tag.putBoolean("Angry", this.angry());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(ASLEEP, tag.getBoolean("Asleep"));
        this.entityData.set(ANGRY, tag.getBoolean("Angry"));
        if (tag.contains("Force")) {
            this.forced = tag.getInt("Force");
        }
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(12.0, 8.0, 12.0);
    }
}

