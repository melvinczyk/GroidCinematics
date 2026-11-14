/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.tags.BlockTags
 *  net.minecraft.tags.FluidTags
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.BossEvent$BossBarColor
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityDimensions
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.MobSpawnType
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.entity.ai.attributes.AttributeSupplier$Builder
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.monster.Drowned
 *  net.minecraft.world.entity.monster.Monster
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.entity.projectile.ThrownTrident
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.Items
 *  net.minecraft.world.item.TridentItem
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.GameRules
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.entity.PartEntity
 *  net.minecraftforge.fluids.FluidType
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.beasts.Area;
import com.groid.cinematics.added.bestiary.beasts.Beast;
import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import com.groid.cinematics.added.bestiary.beasts.BeastPart;
import com.groid.cinematics.added.bestiary.beasts.BeastSounds;
import com.groid.cinematics.added.bestiary.beasts.Beasts;
import com.groid.cinematics.added.bestiary.beasts.DeepArm;
import com.groid.cinematics.added.bestiary.beasts.InkGlob;
import com.groid.cinematics.added.bestiary.beasts.Unstuck;
import com.groid.cinematics.added.bestiary.v21.V;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.fluids.FluidType;

public class DeepMother
extends Beast {
    public static final String NAME = "deep_mother";
    public static final int IDLE = 0;
    public static final int SLAM = 1;
    public static final int GRAB = 2;
    public static final int INK = 3;
    public static final int SINK = 4;
    public static final int RISE = 5;
    public static final int JET = 6;
    public static final int WHIRL = 7;
    public static final int SWEEP = 8;
    public static final int SPIT = 9;
    public static final int REACH = 10;
    public static final int GEYSER = 11;
    public static final int WAVE = 12;
    public static final int LUNGE = 13;
    public static final int LAND = 14;
    public static final int CLAP = 15;
    public static final int JET_ON = 18;
    public static final int JET_T = 46;
    public static final int WHIRL_T = 90;
    public static final int SLAM_HIT = 26;
    public static final int SLAM_T = 42;
    public static final int GRAB_ON = 20;
    public static final int GRAB_T = 70;
    public static final int INK_ON = 16;
    public static final int INK_T = 36;
    public static final int SINK_T = 26;
    public static final int RISE_T = 26;
    public static final int SWEEP_HIT = 20;
    public static final int SWEEP_T = 36;
    public static final int SPIT_T = 44;
    public static final int REACH_ON = 14;
    public static final int REACH_T = 64;
    public static final int GEYSER_T = 58;
    public static final int WAVE_HIT = 26;
    public static final int WAVE_T = 64;
    public static final int LUNGE_GO = 16;
    public static final int LUNGE_T = 46;
    public static final int LAND_HIT = 24;
    public static final int LAND_T = 44;
    public static final int CLAP_HIT = 16;
    public static final int CLAP_T = 34;
    private static final int SEA = 4896968;
    private static final int BLOW = 16738864;
    private static final int INKY = 3153984;
    private static final float WAVE_R = 22.0f;
    private static final double CRUISE = 0.14;
    private static final double DART = 0.5;
    private int blows;
    private int held;
    private int last = -1;
    private int round = 1;
    @Nullable
    private LivingEntity caught;
    private float lastHurt;
    private boolean byArm;
    private final List<Object[]> geysers = new ArrayList<Object[]>();
    private final Set<Integer> waveHit = new HashSet<Integer>();
    @Nullable
    private Vec3 cloud;
    @Nullable
    private Vec3 lungeDir;
    private int cloudUntil;
    private Vec3 vel = Vec3.ZERO;
    public float lean;
    private double orbitTilt;
    private final Unstuck unstuck = new Unstuck();
    private final BeastPart crown = new BeastPart((Mob)this, 3.6f, 3.4f, 1.5f).on("body", 0.0f, -45.0f, 17.0f);
    private final BeastPart root = new BeastPart((Mob)this, 3.6f, 3.2f, 1.0f).on("body", 0.0f, -16.0f, 17.0f);
    private final BeastPart[] arms = new BeastPart[8];
    private final BeastPart[] upper = new BeastPart[8];
    private final BeastPart[] parts;
    private int nextCall;
    private int nextWhirl;
    private int whirl;
    private int nextInk;
    private int bites;
    private static final int WHIRL_ON = 60;

    public DeepMother(EntityType<? extends DeepMother> type, Level level) {
        super(type, level, BossEvent.BossBarColor.PURPLE);
        for (int k = 0; k < 8; ++k) {
            this.arms[k] = new BeastPart((Mob)this, 1.1f, 1.1f, 0.8f).on("t" + k + "_3", 0.0f, -6.0f, 0.0f);
            this.upper[k] = new BeastPart((Mob)this, 0.9f, 0.9f, 0.6f).on("t" + k + "_5", 0.0f, -6.0f, 0.0f);
        }
        this.parts = new BeastPart[18];
        this.parts[0] = this.crown;
        this.parts[1] = this.root;
        System.arraycopy(this.arms, 0, this.parts, 2, 8);
        System.arraycopy(this.upper, 0, this.parts, 10, 8);
        this.nextCall = 400;
        this.nextWhirl = 600;
        this.whirl = -1;
        this.nextInk = 700;
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setId(ENTITY_COUNTER.getAndAdd(this.parts.length + 1) + 1);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 360.0).add(Attributes.ARMOR, 4.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 64.0).add(Attributes.ATTACK_DAMAGE, 12.0);
    }

    @Override
    public int woundStyle() {
        return 1;
    }

    @Override
    protected String name() {
        return NAME;
    }

    public boolean isInWall() {
        return false;
    }

    public boolean isPushedByFluid() {
        return false;
    }

    public boolean canDrownInFluidType(FluidType type) {
        return false;
    }

    @Override
    protected ParticleOptions blood() {
        return BeastFx.INK.get().of(1706526, 1.6f);
    }

    @Override
    public float[] portrait() {
        return new float[]{5.0f, 2.6f};
    }

    public boolean under() {
        return false;
    }

    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable((float)5.5f, (float)5.5f);
    }

    private Vec3 core() {
        return this.position().add(0.0, 2.6, 0.0);
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit;
        Player p;
        Entity entity;
        Vec3 d;
        Vec3 from = src.getSourcePosition();
        if (from != null && !this.byArm && (d = from.subtract(this.core())).lengthSqr() > 0.001 && d.normalize().dot(this.look()) > 0.45) {
            amount *= 1.4f;
        }
        if (src.getDirectEntity() instanceof ThrownTrident || (entity = src.getDirectEntity()) instanceof Player && (p = (Player)entity).getMainHandItem().getItem() instanceof TridentItem) {
            amount *= 1.6f;
        }
        if ((hit = super.hurt(src, amount)) && !this.level().isClientSide) {
            this.lastHurt += amount;
            if (this.caught != null && this.lastHurt > 18.0f) {
                this.release();
            }
        }
        return hit;
    }

    void struckArm(DamageSource src, float amount) {
        this.byArm = true;
        this.invulnerableTime = 0;
        this.hurt(src, amount * 0.6f);
        this.byArm = false;
    }

    private Vec3 look() {
        return Vec3.directionFromRotation((float)this.getXRot(), (float)this.getYRot());
    }

    @Override
    public void tick() {
        this.setDeltaMovement(Vec3.ZERO);
        super.tick();
        this.yBodyRot = this.yBodyRotO = this.getYRot();
        this.yHeadRot = this.yHeadRotO = this.getYRot();
        Level level = this.level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel)level;
            if (this.tickCount % 40 == 1 && !this.free(level2, this.position())) {
                for (int k = 1; k <= 24; ++k) {
                    if (!this.free(level2, this.position().add(0.0, (double)(-k), 0.0))) continue;
                    this.setPos(this.position().add(0.0, (double)(-k), 0.0));
                    break;
                }
            }
            this.placeParts();
            this.ink(level2);
            if (this.tickCount % 20 == 0) {
                this.breath(level2);
            }
            Player prey = level2.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 48.0, p -> {
                Player pl;
                return p instanceof Player && !(pl = (Player)p).isCreative() && !pl.isSpectator();
            });
            this.unstuck.tick(level2, (Mob)this, (Entity)prey, true);
            this.callDrowned(level2, prey);
            this.whirlpool(level2, prey);
            this.inkNight(level2, prey);
        }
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
        if (this.parts != null) {
            for (int i = 0; i < this.parts.length; ++i) {
                this.parts[i].setId(id + i + 1);
            }
        }
    }

    private void placeParts() {
        this.crown.centre(this.bodyPoint(0.0, 0.0, 3.6));
        this.root.centre(this.bodyPoint(0.0, 0.0, 1.8));
        for (int k = 0; k < 8; ++k) {
            double a = (double)k * Math.PI / 4.0;
            this.arms[k].centre(this.bodyPoint(Math.cos(a) * 2.2, Math.sin(a) * 2.2, 0.4));
            this.upper[k].centre(this.bodyPoint(Math.cos(a) * 2.8, Math.sin(a) * 2.8, -0.6));
        }
    }

    private void whirlpool(ServerLevel level, Player prey) {
        Vec3 top;
        if (this.whirl < 0) {
            if (prey == null || this.state() != 0 || --this.nextWhirl > 0 || !prey.isInWater() || this.distanceToSqr((Entity)prey) > 324.0) {
                return;
            }
            this.nextWhirl = (this.phase() >= 2 ? 700 : 1000) + this.random.nextInt(300);
            this.whirl = 0;
            this.bites = 0;
            this.playSound(BeastSounds.DEEP_WHIRL.get(), 6.0f, 0.8f);
            this.playSound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, 5.0f, 0.5f);
        }
        int t = this.whirl++;
        Vec3 c = this.position().add(0.0, 2.6, 0.0);
        this.setYRot(this.getYRot() + (t < 60 ? 2.0f + 4.0f * (float)t / 60.0f : 6.0f));
        float hold = t < 60 ? 0.0f : Math.min(1.0f, (float)(t - 60) / 40.0f);
        int n = t < 60 ? 10 : 16;
        for (int k = 0; k < n; ++k) {
            double a = (double)t * 0.22 + (double)k * Math.PI * 2.0 / (double)n;
            double r = 3.0 + (double)(k * 7 % 13) * (t < 60 ? 1.0 - 0.3 * (double)t / 60.0 : 0.7);
            Vec3 at = c.add(Math.cos(a) * r, (double)(k % 5 - 2) * 0.8, Math.sin(a) * r);
            Vec3 v = new Vec3(-Math.sin(a), 0.0, Math.cos(a)).scale(0.3).add(c.subtract(at).normalize().scale(0.15));
            if (k % 2 == 0) {
                BeastFx.one(level, BeastFx.SPRAY, 0xE6F6FF, 1.1f, at, v.scale(0.6));
            } else {
                BeastFx.one(level, BeastFx.INK, 3153984, 1.3f, at, v.scale(0.4));
            }
            level.sendParticles((ParticleOptions)ParticleTypes.BUBBLE, at.x, at.y, at.z, 0, v.x, v.y, v.z, 1.0);
        }
        if (t % 8 == 0 && (top = DeepMother.surface(level, c)) != null) {
            for (int k = 0; k < 12; ++k) {
                double a = (double)t * 0.1 + (double)k * Math.PI / 6.0;
                double r = 4.0f + 6.0f * (1.0f - hold);
                BeastFx.one(level, BeastFx.SPRAY, 0xFFFFFF, 1.4f, top.add(Math.cos(a) * r, 0.1, Math.sin(a) * r), new Vec3(-Math.sin(a), 0.02, Math.cos(a)).scale(0.2));
            }
        }
        if (t >= 60) {
            for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(18.0))) {
                Vec3 to;
                double d;
                if (p.isCreative() || p.isSpectator() || !p.isInWater() || (d = (to = c.subtract(p.position())).length()) < 0.5) continue;
                Vec3 in = to.scale(1.0 / d);
                Vec3 round = new Vec3(-in.z, 0.0, in.x);
                double pull = (0.035 + 0.01 * (double)this.phase()) * (double)hold * Mth.clamp((double)(1.6 - d / 12.0), (double)0.5, (double)1.2);
                p.push(in.x * pull + round.x * 0.04 * (double)hold, in.y * 0.04 * (double)hold, in.z * pull + round.z * 0.04 * (double)hold);
                p.hurtMarked = true;
                if (!(d < 3.5) || t % 30 != 0 || this.bites >= 3) continue;
                ++this.bites;
                p.hurt(this.damageSources().mobAttack((LivingEntity)this), (float)(4 + this.phase()));
                p.push(-in.x * 0.9, 0.3, -in.z * 0.9);
                this.playSound(SoundEvents.EVOKER_FANGS_ATTACK, 2.0f, 0.6f);
            }
            if (t % 20 == 0) {
                this.playSound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, 3.0f, 0.6f);
            }
        }
        if (t >= 170) {
            this.whirl = -1;
        }
    }

    private void inkNight(ServerLevel level, Player prey) {
        if (prey == null || this.phase() < 2 || --this.nextInk > 0 || this.distanceToSqr((Entity)prey) > 576.0) {
            return;
        }
        this.nextInk = 900 + this.random.nextInt(400);
        this.playSound(SoundEvents.SQUID_SQUIRT, 5.0f, 0.4f);
        this.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 3.0f, 0.4f);
        Vec3 c = this.position().add(0.0, 2.6, 0.0);
        for (int k = 0; k < 6; ++k) {
            level.sendParticles((ParticleOptions)ParticleTypes.SQUID_INK, c.x, c.y, c.z, 60, (double)(4 + k), 2.0 + (double)k * 0.5, (double)(4 + k), 0.02);
        }
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(24.0))) {
            if (p.isCreative() || p.isSpectator()) continue;
            p.addEffect(new MobEffectInstance(V.effect(MobEffects.BLINDNESS), 160, 0, false, false));
            p.addEffect(new MobEffectInstance(V.effect(MobEffects.DARKNESS), 200, 0, false, false));
        }
        this.nextCall = 0;
        this.callDrowned(level, prey);
    }

    private void callDrowned(ServerLevel level, Player prey) {
        if (prey == null || --this.nextCall > 0) {
            return;
        }
        this.nextCall = 500 + this.random.nextInt(200);
        if (!prey.isInWater() && this.distanceToSqr((Entity)prey) > 576.0) {
            return;
        }
        int about = level.getEntitiesOfClass(Drowned.class, this.getBoundingBox().inflate(32.0)).size();
        int n = Math.min(6 - about, 1 + this.phase());
        for (int k = 0; k < n; ++k) {
            Drowned d;
            double a = this.random.nextDouble() * Math.PI * 2.0;
            double r = 4.0 + this.random.nextDouble() * 4.0;
            BlockPos at = BlockPos.containing((double)(prey.getX() + Math.cos(a) * r), (double)(prey.getY() - 2.0), (double)(prey.getZ() + Math.sin(a) * r));
            for (int dy = 0; dy < 6 && !level.getFluidState(at).is(FluidTags.WATER); ++dy) {
                at = at.above();
            }
            if (!level.getFluidState(at).is(FluidTags.WATER) || (d = (Drowned)EntityType.DROWNED.spawn(level, at, MobSpawnType.MOB_SUMMONED)) == null) continue;
            d.setTarget((LivingEntity)prey);
            if (this.random.nextInt(3) == 0) {
                d.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack((ItemLike)Items.TRIDENT));
            }
            level.sendParticles((ParticleOptions)ParticleTypes.BUBBLE_COLUMN_UP, (double)at.getX() + 0.5, (double)at.getY(), (double)at.getZ() + 0.5, 30, 0.4, 0.8, 0.4, 0.1);
            level.sendParticles((ParticleOptions)ParticleTypes.SQUID_INK, (double)at.getX() + 0.5, (double)at.getY() + 0.5, (double)at.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0.02);
        }
        if (n > 0) {
            this.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 3.0f, 0.6f);
        }
    }

    private boolean free(ServerLevel level, Vec3 p) {
        double hw = (double)this.getBbWidth() * 0.4;
        for (double dy : new double[]{0.3, 2.6, 5.0}) {
            for (double[] o : new double[][]{{0.0, 0.0}, {hw, 0.0}, {-hw, 0.0}, {0.0, hw}, {0.0, -hw}}) {
                BlockPos b = BlockPos.containing((double)(p.x + o[0]), (double)(p.y + dy), (double)(p.z + o[1]));
                if (level.getBlockState(b).getCollisionShape((BlockGetter)level, b).isEmpty()) continue;
                return false;
            }
        }
        return level.getFluidState(BlockPos.containing((double)p.x, (double)(p.y + 2.6), (double)p.z)).is(FluidTags.WATER);
    }

    private void swimTo(ServerLevel level, Vec3 to, double speed, double grip) {
        Vec3 want = to.subtract(this.position());
        want = want.lengthSqr() > 1.0E-4 ? want.normalize().scale(Math.min(speed, want.length() * 0.25)) : Vec3.ZERO;
        this.vel = this.vel.lerp(want, grip);
        Vec3 next = this.position().add(this.vel);
        if (!this.free(level, next)) {
            Vec3[] tries = new Vec3[]{new Vec3(this.vel.x, 0.0, this.vel.z), new Vec3(0.0, this.vel.y, 0.0), new Vec3(this.vel.x, -Math.abs(this.vel.y) - 0.05, this.vel.z)};
            boolean moved = false;
            for (Vec3 v : tries) {
                if (!this.free(level, this.position().add(v))) continue;
                this.vel = v;
                moved = true;
                break;
            }
            if (!moved) {
                this.vel = this.vel.scale(-0.3);
                this.round = -this.round;
                return;
            }
            next = this.position().add(this.vel);
        }
        this.setPos(next);
        if (this.vel.lengthSqr() > 1.0E-4) {
            float yaw = (float)(Mth.atan2((double)this.vel.z, (double)this.vel.x) * 57.2957763671875) - 90.0f;
            this.setYRot(this.getYRot() + Mth.clamp((float)Mth.wrapDegrees((float)(yaw - this.getYRot())), (float)-4.0f, (float)4.0f));
            float pitch = (float)(-Mth.atan2((double)this.vel.y, (double)this.vel.horizontalDistance()) * 57.2957763671875);
            this.setXRot(Mth.lerp((float)0.1f, (float)this.getXRot(), (float)Mth.clamp((float)pitch, (float)-50.0f, (float)50.0f)));
        }
        if (this.tickCount % 4 == 0 && this.vel.lengthSqr() > 0.004) {
            level.sendParticles((ParticleOptions)ParticleTypes.BUBBLE, this.getX() - this.vel.x * 8.0, this.getY() + 3.0, this.getZ() - this.vel.z * 8.0, 4, 0.8, 0.8, 0.8, 0.02);
        }
    }

    private void turnTo(Vec3 p, float step) {
        Vec3 d = p.subtract(this.core());
        float yaw = (float)(Mth.atan2((double)d.z, (double)d.x) * 57.2957763671875) - 90.0f;
        float pitch = (float)(-Mth.atan2((double)d.y, (double)d.horizontalDistance()) * 57.2957763671875);
        this.setYRot(this.getYRot() + Mth.clamp((float)Mth.wrapDegrees((float)(yaw - this.getYRot())), (float)(-step), (float)step));
        this.setXRot(this.getXRot() + Mth.clamp((float)(pitch - this.getXRot()), (float)(-step), (float)step));
    }

    private void circle(ServerLevel level, LivingEntity target) {
        Vec3 c = target.position().add(0.0, 0.5, 0.0);
        Vec3 off = this.position().subtract(c);
        Vec3 flat = off.multiply(1.0, 0.0, 1.0);
        double d = flat.length();
        Vec3 vec3 = flat = d < 0.001 ? new Vec3(1.0, 0.0, 0.0) : flat.scale(1.0 / d);
        double want = !target.isInWater() ? 5.0 : (this.ranged(target) ? 7.0 : 10.0);
        Vec3 round = new Vec3(-flat.z, 0.0, flat.x).scale((double)this.round);
        double y = Math.sin((double)this.tickCount * 0.02 + this.orbitTilt) * 3.0 - 2.6;
        Vec3 to = c.add(flat.scale(want)).add(round.scale(6.0)).add(0.0, y, 0.0);
        this.swimTo(level, to, 0.14, 0.04);
        if (this.random.nextInt(300) == 0) {
            this.round = -this.round;
        }
    }

    private void breath(ServerLevel level) {
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(40.0, 30.0, 40.0))) {
            if (p.isSpectator() || !p.isInWater()) continue;
            p.addEffect(new MobEffectInstance(V.effect(MobEffects.WATER_BREATHING), 80, 0, true, true));
        }
    }

    @Override
    protected void newPhase(ServerLevel level, int phase) {
        this.playSound(BeastSounds.DEEP_GROAN.get(), 5.0f, 0.9f);
        this.release();
        this.geysers.clear();
        this.go(3);
    }

    private static int pick(RandomSource r, int[] moves, float[] w) {
        float sum = 0.0f;
        for (float x : w) {
            sum += x;
        }
        float roll = r.nextFloat() * sum;
        for (int i = 0; i < moves.length; ++i) {
            roll -= w[i];
            if (!(roll <= 0.0f)) continue;
            return moves[i];
        }
        return moves[moves.length - 1];
    }

    @Override
    protected boolean canStagger() {
        return this.state() != 12 && this.state() != 13;
    }

    @Override
    protected void dazedFx(ServerLevel level, int left) {
        super.dazedFx(level, left);
        BeastFx.burst(level, BeastFx.INK, 1706526, 1.4f, this.core(), 2, 2.5, 0.02, 0.02);
        if (this.free(level, this.position().add(0.0, -0.03, 0.0))) {
            this.setPos(this.position().add(0.0, -0.03, 0.0));
        }
    }

    private int choose(double d, int ph) {
        double flat;
        float[] w;
        int[] m;
        if (d <= 9.0) {
            if (ph == 1) {
                m = new int[]{13, 8, 1, 9};
                w = new float[]{0.35f, 0.3f, 0.25f, 0.1f};
            } else if (ph == 2) {
                m = new int[]{13, 8, 1, 2, 3, 11};
                w = new float[]{0.2f, 0.2f, 0.15f, 0.2f, 0.15f, 0.1f};
            } else {
                m = new int[]{13, 8, 2, 12, 7, 3};
                w = new float[]{0.2f, 0.15f, 0.15f, 0.2f, 0.15f, 0.15f};
            }
        } else if (ph == 1) {
            m = new int[]{9, 6, 10, 13};
            w = new float[]{0.35f, 0.3f, 0.2f, 0.15f};
        } else if (ph == 2) {
            m = new int[]{10, 9, 11, 6, 13};
            w = new float[]{0.3f, 0.25f, 0.15f, 0.15f, 0.15f};
        } else {
            m = new int[]{10, 9, 11, 12, 6, 13};
            w = new float[]{0.25f, 0.15f, 0.15f, 0.2f, 0.1f, 0.15f};
        }
        Player p = this.hunt((ServerLevel)this.level(), 64.0);
        if (p != null && !p.isInWater() && p.isAlive() && (flat = Math.sqrt(Mth.square((double)(p.getX() - this.getX())) + Mth.square((double)(p.getZ() - this.getZ())))) <= 13.0 && p.getY() - this.getY() < 9.0 && this.random.nextFloat() < 0.65f) {
            this.last = 14;
            return 14;
        }
        if (d <= 7.0 && ph >= 1 && this.random.nextFloat() < 0.3f && this.last != 15) {
            this.last = 15;
            return 15;
        }
        boolean far = this.ranged((LivingEntity)p);
        boolean shield = p != null && p.isBlocking();
        for (int i = 0; i < m.length; ++i) {
            if (far && (m[i] == 10 || m[i] == 13 || m[i] == 9)) {
                int n = i;
                w[n] = w[n] * 2.0f;
            }
            if (!shield || m[i] != 2 && m[i] != 11 && m[i] != 10) continue;
            int n = i;
            w[n] = w[n] * 2.5f;
        }
        int k = DeepMother.pick(this.random, m, w);
        if (k == this.last) {
            k = DeepMother.pick(this.random, m, w);
        }
        this.last = k;
        return this.last;
    }

    private void bubbles(ServerLevel level, Vec3 from, Vec3 to, int n) {
        for (int i = 0; i < n; ++i) {
            Vec3 p = from.lerp(to, this.random.nextDouble());
            level.sendParticles((ParticleOptions)ParticleTypes.BUBBLE, p.x, p.y, p.z, 1, 0.2, 0.2, 0.2, 0.01);
            BeastFx.one(level, BeastFx.SPARK, 8388584, 1.1f, from.lerp(to, ((double)i + 0.5) / (double)n), Vec3.ZERO);
        }
    }

    private void ringOf(ServerLevel level, Vec3 at, double r, int n) {
        for (int i = 0; i < n; ++i) {
            double a = (double)i * Math.PI * 2.0 / (double)n;
            level.sendParticles((ParticleOptions)ParticleTypes.BUBBLE_COLUMN_UP, at.x + Math.cos(a) * r, at.y + 0.2, at.z + Math.sin(a) * r, 1, 0.0, 0.0, 0.0, 0.05);
        }
    }

    private boolean inCone(LivingEntity e, double r, double cos) {
        Vec3 d = e.position().add(0.0, (double)(e.getBbHeight() / 2.0f), 0.0).subtract(this.core());
        double len = d.length();
        return len <= r && (len < 1.5 || d.scale(1.0 / len).dot(this.look()) >= cos);
    }

    private boolean onLine(LivingEntity e, Vec3 a, Vec3 b, double r) {
        double t;
        Vec3 ab;
        Vec3 p = e.position().add(0.0, (double)(e.getBbHeight() / 2.0f), 0.0);
        return p.distanceTo(a.add((ab = b.subtract(a)).scale(t = Mth.clamp((double)(p.subtract(a).dot(ab) / Math.max(1.0E-6, ab.lengthSqr())), (double)0.0, (double)1.0)))) <= r;
    }

    private boolean sees(ServerLevel level, Vec3 from, LivingEntity e) {
        Vec3 to = e.position().add(0.0, (double)(e.getBbHeight() / 2.0f), 0.0);
        return level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this)).getType() == HitResult.Type.MISS;
    }

    private void strike(LivingEntity e, float dmg, Vec3 push) {
        e.hurt(this.damageSources().mobAttack((LivingEntity)this), dmg);
        e.push(push.x, push.y, push.z);
        e.hurtMarked = true;
    }

    @Override
    protected void step(ServerLevel level, @Nullable LivingEntity target, int t, int ph) {
        this.geysers(level, ph);
        if (target == null) {
            BlockPos den;
            if (this.state() != 0) {
                this.go(0);
            }
            if ((den = Beasts.Ledger.den(level, NAME)) != null) {
                this.swimTo(level, Vec3.atBottomCenterOf((Vec3i)den).add(0.0, -8.0, 0.0), 0.084, 0.02);
            }
            return;
        }
        Vec3 tp = target.position().add(0.0, (double)(target.getBbHeight() / 2.0f), 0.0);
        switch (this.state()) {
            case 0: {
                if (this.whirl >= 0) {
                    return;
                }
                this.circle(level, target);
                double d = this.core().distanceTo(tp);
                if (t < (ph >= 3 ? 12 : 18)) {
                    return;
                }
                if (this.blows >= 6 + ph) {
                    this.blows = 0;
                    this.go(3);
                    return;
                }
                int next = this.choose(d, ph);
                switch (next) {
                    case 6: {
                        this.playSound(BeastSounds.DEEP_INHALE.get(), 5.0f, 1.0f);
                        break;
                    }
                    case 7: {
                        this.playSound(BeastSounds.DEEP_WHIRL.get(), 5.0f, 1.0f);
                        break;
                    }
                    case 3: {
                        this.playSound(BeastSounds.DEEP_INHALE.get(), 5.0f, 0.8f);
                        break;
                    }
                    case 2: {
                        this.lastHurt = 0.0f;
                        break;
                    }
                    case 12: {
                        this.waveHit.clear();
                        this.special();
                        this.playSound(BeastSounds.DEEP_INHALE.get(), 6.0f, 0.6f);
                        break;
                    }
                    case 9: {
                        this.playSound(BeastSounds.DEEP_INHALE.get(), 4.0f, 1.2f);
                        break;
                    }
                    default: {
                        this.playSound(BeastSounds.DEEP_GROAN.get(), 4.0f, 1.1f);
                    }
                }
                this.go(next);
                break;
            }
            case 13: {
                if (t < 16) {
                    this.turnTo(tp, 6.0f);
                    this.swimTo(level, this.position().subtract(this.look().scale(3.0)), 0.05, 0.1);
                    if (t % 3 == 0) {
                        this.bubbles(level, this.core(), this.core().add(this.look().scale(14.0)), 6);
                    }
                } else if (t < 28) {
                    if (this.lungeDir == null) {
                        this.lungeDir = tp.subtract(this.core()).normalize();
                        this.playSound(BeastSounds.DEEP_JET.get(), 5.0f, 1.3f);
                    }
                    Vec3 before = this.core();
                    this.vel = this.lungeDir.scale(0.5);
                    if (this.free(level, this.position().add(this.vel))) {
                        this.setPos(this.position().add(this.vel));
                    }
                    for (LivingEntity e : this.victims(level, 6.0)) {
                        if (!this.onLine(e, before, this.core().add(this.lungeDir.scale(2.5)), 2.6) || this.waveHit.contains(e.getId())) continue;
                        this.waveHit.add(e.getId());
                        this.breakShield(e);
                        this.strike(e, 7 + 2 * ph, this.lungeDir.scale(1.0).add(0.0, 0.2, 0.0));
                    }
                    level.sendParticles((ParticleOptions)ParticleTypes.BUBBLE, this.getX(), this.getY() + 2.6, this.getZ(), 10, 1.2, 1.2, 1.2, 0.05);
                } else {
                    this.lungeDir = null;
                    this.vel = this.vel.scale(0.85);
                    if (this.free(level, this.position().add(this.vel))) {
                        this.setPos(this.position().add(this.vel));
                    }
                }
                if (t == 0) {
                    this.waveHit.clear();
                }
                if (t < 46) break;
                ++this.blows;
                this.go(0);
                break;
            }
            case 14: {
                this.turnTo(tp, t < 18 ? 6.0f : 0.0f);
                if (t < 24 && t % 3 == 0) {
                    Vec3 edge = this.core().add(this.look().multiply(1.0, 0.0, 1.0).normalize().scale(4.0));
                    level.sendParticles((ParticleOptions)ParticleTypes.BUBBLE_COLUMN_UP, edge.x, edge.y + 2.0, edge.z, 8, 1.5, 0.5, 1.5, 0.1);
                    BeastFx.burst(level, BeastFx.SPRAY, 12115184, 1.0f, edge.add(0.0, 2.5, 0.0), 3, 1.5, 0.15, 0.05);
                }
                if (t == 24) {
                    Vec3 at = tp.subtract(0.0, (double)(target.getBbHeight() / 2.0f), 0.0);
                    double r = 2.6 + 0.4 * (double)ph;
                    for (LivingEntity e : this.victims(level, 16.0)) {
                        Vec3 ep = e.position();
                        if (!(Math.sqrt(Mth.square((double)(ep.x - at.x)) + Mth.square((double)(ep.z - at.z))) <= r + 0.5) || !(Math.abs(ep.y - at.y) < 3.0)) continue;
                        this.breakShield(e);
                        this.strike(e, 7 + ph, ep.subtract(this.core()).multiply(1.0, 0.0, 1.0).normalize().scale(0.9).add(0.0, 0.6, 0.0));
                    }
                    this.smashLand(level, at, r);
                    for (int k = 0; k < 12; ++k) {
                        BeastFx.burst(level, BeastFx.SPRAY, 12115184, 1.4f, at.add(this.random.nextGaussian() * r * 0.6, 0.5, this.random.nextGaussian() * r * 0.6), 4, 0.5, 0.2, 0.1);
                    }
                    this.playSound(BeastSounds.DEEP_SLAM.get(), 6.0f, 0.7f);
                    Area.shake(level, at, 0.6f, 14.0f, 14);
                    ++this.blows;
                }
                if (t < 44) break;
                this.go(0);
                break;
            }
            case 15: {
                this.turnTo(tp, t < 13 ? 7.0f : 0.0f);
                Vec3 side = this.look().cross(new Vec3(0.0, 1.0, 0.0)).normalize();
                if (t < 16 && t % 2 == 0) {
                    for (int k = -1; k <= 1; k += 2) {
                        Vec3 from = this.core().add(this.look().scale(4.0)).add(side.scale((double)k * 5.5));
                        BeastFx.one(level, BeastFx.SPRAY, 12115184, 0.9f, from, side.scale((double)(-k) * 0.25));
                        this.bubbles(level, from, from.add(this.look().scale(2.0)), 2);
                    }
                }
                if (t == 16) {
                    for (LivingEntity e : this.victims(level, 8.0)) {
                        if (!this.inCone(e, 7.0, 0.6)) continue;
                        this.breakShield(e);
                        Vec3 d = e.position().subtract(this.core());
                        double s = d.dot(side);
                        this.strike(e, 6 + ph, side.scale(-Math.signum(s) * 0.5).add(this.look().scale(-0.6)).add(0.0, 0.25, 0.0));
                    }
                    Vec3 at = this.core().add(this.look().scale(4.0));
                    for (int k = -6; k <= 6; ++k) {
                        BeastFx.one(level, BeastFx.SPRAY, 0xE6F6FF, 1.3f, at.add(side.scale((double)k * 0.4)), this.look().scale(0.2));
                    }
                    level.sendParticles((ParticleOptions)ParticleTypes.BUBBLE, at.x, at.y, at.z, 24, 1.2, 1.2, 1.2, 0.08);
                    this.playSound(BeastSounds.DEEP_SLAM.get(), 5.0f, 1.4f);
                    ++this.blows;
                }
                if (t < 34) break;
                this.go(0);
                break;
            }
            case 1: {
                this.turnTo(tp, t < 20 ? 5.0f : 0.0f);
                if (t < 26 && t % 4 == 0) {
                    this.bubbles(level, this.core(), this.core().add(this.look().scale(12.0)), 8);
                }
                if (t == 26) {
                    Vec3 a = this.core();
                    Vec3 b = this.core().add(this.look().scale(12.0));
                    for (LivingEntity e : this.victims(level, 14.0)) {
                        if (!this.onLine(e, a, b, 2.4)) continue;
                        this.breakShield(e);
                        this.strike(e, 8 + 2 * ph, this.look().scale(0.6).add(0.0, -0.4, 0.0));
                    }
                    for (int k = 2; k <= 12; k += 2) {
                        BeastFx.burst(level, BeastFx.SPRAY, 12115184, 1.2f, a.add(this.look().scale((double)k)), 6, 0.6, 0.1, 0.1);
                    }
                    this.playSound(BeastSounds.DEEP_SLAM.get(), 5.0f, 1.0f);
                    ++this.blows;
                }
                if (t < 42) break;
                this.go(0);
                break;
            }
            case 8: {
                if (t < 16) {
                    this.turnTo(tp, 6.0f);
                }
                if (t == 20) {
                    Vec3 side = this.look().cross(new Vec3(0.0, 1.0, 0.0)).normalize();
                    for (LivingEntity e : this.victims(level, 10.0)) {
                        if (!this.inCone(e, 9.0, 0.35)) continue;
                        this.strike(e, 6 + 2 * ph, side.scale(1.1).add(this.look().scale(0.3)));
                    }
                    for (int k = -7; k <= 7; ++k) {
                        Vec3 dir = this.look().yRot((float)k * 0.18f);
                        BeastFx.one(level, BeastFx.SPRAY, 12115184, 1.6f, this.core().add(dir.scale(7.0)), side.scale(0.3));
                    }
                    this.playSound(BeastSounds.DEEP_SLAM.get(), 4.0f, 1.25f);
                    ++this.blows;
                }
                if (t < 36) break;
                this.go(0);
                break;
            }
            case 9: {
                this.turnTo(tp, 6.0f);
                int shots = (ph >= 2 ? 4 : 3) + (this.core().distanceTo(tp) > 12.0 ? 1 : 0);
                for (int k = 0; k < shots; ++k) {
                    if (t != 14 + k * 5) continue;
                    Vec3 lead = target.getDeltaMovement().scale(10.0);
                    Vec3 to = tp.add(lead).add(k == 0 ? Vec3.ZERO : new Vec3(this.random.nextGaussian() * 2.0, this.random.nextGaussian(), this.random.nextGaussian() * 2.0));
                    Vec3 mouth = this.core().add(this.look().scale(2.2));
                    InkGlob.spit(level, this, mouth, to, 14 + (int)(mouth.distanceTo(to) * 1.2), ph);
                    BeastFx.burst(level, BeastFx.INK, 1706526, 1.8f, mouth, 10, 0.4, 0.08, 0.1);
                    this.playSound(BeastSounds.DEEP_SPIT.get(), 4.0f, 0.9f + (float)k * 0.08f);
                }
                if (t < 44) break;
                ++this.blows;
                this.go(0);
                break;
            }
            case 6: {
                this.turnTo(tp, t < 18 ? 5.0f : 1.5f);
                Vec3 a = this.core().add(this.look().scale(2.5));
                Vec3 far = a.add(this.look().scale(22.0));
                BlockHitResult stop = level.clip(new ClipContext(a, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this));
                Vec3 b = stop.getType() == HitResult.Type.MISS ? far : stop.getLocation();
                Vec3 dir = this.look();
                Vec3 side = dir.cross(new Vec3(0.0, 1.0, 0.0)).lengthSqr() < 0.001 ? new Vec3(1.0, 0.0, 0.0) : dir.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
                Vec3 up = side.cross(dir).normalize();
                if (t < 18) {
                    if (t % 3 == 0) {
                        this.bubbles(level, a, b, 6);
                    }
                    for (int i = 0; i < 6; ++i) {
                        double ang = this.random.nextDouble() * Math.PI * 2.0;
                        double r = 2.5 + this.random.nextDouble() * 3.0;
                        Vec3 from = a.add(side.scale(Math.cos(ang) * r)).add(up.scale(Math.sin(ang) * r)).add(dir.scale(this.random.nextDouble() * 2.0));
                        BeastFx.one(level, BeastFx.SPRAY, 12115184, 0.9f, from, a.subtract(from).scale(0.12));
                    }
                    BeastFx.one(level, BeastFx.SPARK, 8388584, 0.6f + 1.2f * (float)t / 18.0f, a, Vec3.ZERO);
                }
                if (t >= 18 && t < 46) {
                    int i;
                    double len = a.distanceTo(b);
                    for (int i2 = 0; i2 < 14; ++i2) {
                        double k = this.random.nextDouble() * len;
                        Vec3 p2 = a.add(dir.scale(k)).add(side.scale(this.random.nextGaussian() * 0.25)).add(up.scale(this.random.nextGaussian() * 0.25));
                        BeastFx.one(level, BeastFx.SPRAY, i2 % 3 == 0 ? 0xFFFFFF : 0xE6F6FF, 1.1f + this.random.nextFloat() * 0.6f, p2, dir.scale(0.9));
                    }
                    double spin = (double)t * 0.7;
                    for (i = 0; i < 10; ++i) {
                        double k = ((double)i / 10.0 + (double)(t % 5) / 50.0) * len;
                        double ang = spin + k * 0.9;
                        double r = 0.6 + k * 0.03;
                        Vec3 p3 = a.add(dir.scale(k)).add(side.scale(Math.cos(ang) * r)).add(up.scale(Math.sin(ang) * r));
                        level.sendParticles((ParticleOptions)ParticleTypes.BUBBLE, p3.x, p3.y, p3.z, 1, 0.05, 0.05, 0.05, 0.02);
                        BeastFx.one(level, BeastFx.SPRAY, 10275040, 0.8f, p3, dir.scale(0.5));
                    }
                    for (i = 0; i < 5; ++i) {
                        BeastFx.one(level, BeastFx.SPRAY, 0xFFFFFF, 1.4f, b, dir.scale(-0.3).add(new Vec3(this.random.nextGaussian(), this.random.nextGaussian(), this.random.nextGaussian()).scale(0.25)));
                    }
                    level.sendParticles((ParticleOptions)ParticleTypes.BUBBLE_COLUMN_UP, b.x, b.y, b.z, 4, 0.4, 0.4, 0.4, 0.1);
                    if (t % 8 == 0) {
                        for (LivingEntity e : this.victims(level, 24.0)) {
                            if (!this.onLine(e, a, b, 1.7)) continue;
                            this.strike(e, 4 + ph, dir.scale(0.7));
                        }
                    }
                    if (t == 18) {
                        this.playSound(BeastSounds.DEEP_JET.get(), 5.0f, 0.9f);
                    }
                }
                if (t < 46) break;
                ++this.blows;
                this.go(0);
                break;
            }
            case 7: {
                this.setYRot(this.getYRot() + 6.0f);
                for (Player p4 : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(14.0))) {
                    Vec3 d;
                    double len;
                    if (p4.isCreative() || p4.isSpectator() || (len = (d = this.core().subtract(p4.position())).length()) < 0.5 || len > 15.0) continue;
                    Vec3 in = d.normalize();
                    Vec3 round = in.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
                    double pull = 0.05 * (double)Math.min(1.0f, (float)t / 30.0f) * Mth.clamp((double)(1.6 - len / 12.0), (double)0.5, (double)1.2);
                    p4.push(in.x * pull + round.x * 0.06, in.y * 0.05, in.z * pull + round.z * 0.06);
                    p4.hurtMarked = true;
                    if (!(len < 3.5) || t % 30 != 0) continue;
                    p4.hurt(this.damageSources().mobAttack((LivingEntity)this), (float)(4 + ph));
                    p4.push(-in.x * 0.9, 0.3, -in.z * 0.9);
                }
                for (int i = 0; i < 10; ++i) {
                    double a = (double)t * 0.25 + (double)i * 0.63;
                    double r = 2.0 + ((double)i * 1.3 + (double)t * 0.15) % 11.0;
                    level.sendParticles((ParticleOptions)ParticleTypes.BUBBLE, this.getX() + Math.cos(a) * r, this.getY() + 1.0 + (double)(i % 5), this.getZ() + Math.sin(a) * r, 1, 0.0, 0.0, 0.0, 0.0);
                }
                if (t % 60 == 0) {
                    this.playSound(BeastSounds.DEEP_WHIRL.get(), 4.0f, 0.9f);
                }
                if (t < 90) break;
                ++this.blows;
                this.go(0);
                break;
            }
            case 10: {
                this.swimTo(level, this.position().add(0.0, 1.0, 0.0), 0.04, 0.05);
                int arms = ph >= 3 ? 5 : 3;
                for (int k = 0; k < arms; ++k) {
                    if (t != 14 + k * 6) continue;
                    List hunted = level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(30.0), p -> !p.isCreative() && !p.isSpectator() && p.isAlive());
                    LivingEntity p5 = hunted.isEmpty() ? target : (LivingEntity)hunted.get(k % hunted.size());
                    Vec3 at = p5.position();
                    if (k >= hunted.size()) {
                        at = at.add(this.random.nextGaussian() * 3.5, 0.0, this.random.nextGaussian() * 3.5);
                    }
                    DeepArm.rise(level, this, DeepMother.floor(level, at), ph);
                }
                if (t < 64) break;
                ++this.blows;
                this.go(0);
                break;
            }
            case 11: {
                this.circle(level, target);
                int n = ph >= 3 ? 4 : 3;
                for (int k = 0; k < n; ++k) {
                    if (t != 12 + k * 10) continue;
                    Vec3 at = DeepMother.floor(level, target.position().add(target.getDeltaMovement().scale(6.0)));
                    Area.circle(at, 2.3f).show(level, 12, 4896968);
                    this.ringOf(level, at, 2.3, 16);
                    this.geysers.add(new Object[]{at, this.tickCount + 12});
                }
                if (t < 58) break;
                ++this.blows;
                this.go(0);
                break;
            }
            case 12: {
                if (t < 26 && t % 2 == 0) {
                    for (int k = 0; k < 10; ++k) {
                        Vec3 d = new Vec3(this.random.nextGaussian(), this.random.nextGaussian() * 0.6, this.random.nextGaussian()).normalize();
                        BeastFx.one(level, BeastFx.SPRAY, 0xE6F6FF, 0.8f, this.core().add(d.scale(12.0)), d.scale(-0.5));
                    }
                }
                if (t == 26) {
                    this.playSound(BeastSounds.DEEP_WAVE.get(), 6.0f, 1.0f);
                    Area.shake(level, this.position(), 0.9f, 30.0f, 30);
                }
                if (t >= 26 && t < 50) {
                    float r = 2.0f + (float)(t - 26) * 20.0f / 24.0f;
                    for (int k = 0; k < 40; ++k) {
                        Vec3 d = new Vec3(this.random.nextGaussian(), this.random.nextGaussian() * 0.7, this.random.nextGaussian()).normalize();
                        BeastFx.one(level, BeastFx.SPRAY, k % 3 == 0 ? 0xE6F6FF : 10275040, 1.5f, this.core().add(d.scale((double)r)), d.scale(0.2));
                    }
                    for (LivingEntity e : this.victims(level, 24.0)) {
                        double dd = e.position().add(0.0, (double)(e.getBbHeight() / 2.0f), 0.0).distanceTo(this.core());
                        if (Math.abs(dd - (double)r) > 1.6 || !this.waveHit.add(e.getId()) || !this.sees(level, this.core(), e)) continue;
                        Vec3 out = e.position().subtract(this.core()).normalize();
                        this.strike(e, 6 + 2 * ph, out.scale(1.4));
                    }
                }
                if (t < 64) break;
                ++this.blows;
                this.go(0);
                this.daze(level, 70);
                break;
            }
            case 2: {
                this.turnTo(tp, 6.0f);
                if (t < 20 && t % 3 == 0) {
                    this.bubbles(level, this.core(), this.core().add(this.look().scale(13.0)), 6);
                }
                if (t == 20 && this.inCone(target, 13.0, 0.85)) {
                    this.caught = target;
                    this.held = 0;
                    this.playSound(BeastSounds.DEEP_GROAN.get(), 4.0f, 1.3f);
                }
                if (this.caught != null) {
                    ++this.held;
                    Vec3 mouth = this.core().add(this.look().scale(3.0));
                    Vec3 pull = mouth.subtract(this.caught.position());
                    this.caught.setDeltaMovement(pull.scale(0.12));
                    this.caught.hurtMarked = true;
                    if (this.held % 12 == 0) {
                        this.caught.hurt(this.damageSources().mobAttack((LivingEntity)this), (float)(3 + ph));
                    }
                    if (!this.caught.isAlive() || this.caught.isSpectator()) {
                        this.release();
                    }
                }
                if (t < 70) break;
                this.release();
                ++this.blows;
                this.go(0);
                break;
            }
            case 3: {
                if (t == 16) {
                    this.cloud = this.core();
                    this.cloudUntil = this.tickCount + 220;
                    for (LivingEntity e : this.victims(level, 8.0)) {
                        if (!(e.distanceTo((Entity)this) < 8.0f)) continue;
                        e.hurt(this.damageSources().mobAttack((LivingEntity)this), (float)(4 + ph));
                        e.addEffect(new MobEffectInstance(V.effect(Beasts.INKED), 160));
                    }
                    BeastFx.burst(level, BeastFx.INK, 1706526, 4.5f, this.core(), 80, 5.0, 0.18, 0.12);
                    this.playSound(BeastSounds.DEEP_INK.get(), 5.0f, 0.8f);
                }
                if (t > 16) {
                    Vec3 away = this.core().subtract(tp).normalize();
                    this.swimTo(level, this.position().add(away.scale(4.0)).add(away.cross(new Vec3(0.0, 1.0, 0.0)).scale((double)(3 * this.round))), 0.3, 0.08);
                }
                if (t < 56) break;
                this.go(0);
                break;
            }
            default: {
                this.go(0);
            }
        }
    }

    private void smashLand(ServerLevel level, Vec3 at, double r) {
        if (!level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            return;
        }
        int broken = 0;
        BlockPos c = BlockPos.containing((Position)at);
        int dx = (int)(-r);
        while ((double)dx <= r) {
            int dz = (int)(-r);
            while ((double)dz <= r) {
                if (!((double)(dx * dx + dz * dz) > r * r)) {
                    for (int dy = 1; dy >= -1 && broken < 60; --dy) {
                        BlockPos b = c.offset(dx, dy, dz);
                        BlockState st = level.getBlockState(b);
                        float hard = st.getDestroySpeed((BlockGetter)level, b);
                        if (st.isAir() || hard < 0.0f || hard > 2.5f || !st.getFluidState().isEmpty() || (double)b.getY() <= this.getY() + 1.0 || st.is(BlockTags.MINEABLE_WITH_PICKAXE) || st.hasBlockEntity()) continue;
                        level.destroyBlock(b, this.random.nextInt(3) == 0);
                        ++broken;
                    }
                }
                ++dz;
            }
            ++dx;
        }
    }

    private static Vec3 floor(ServerLevel level, Vec3 p) {
        BlockPos.MutableBlockPos m = BlockPos.containing((Position)p).mutable();
        for (int i = 0; i < 40 && !level.getBlockState((BlockPos)m).isSolid() && m.getY() > level.getMinBuildHeight(); ++i) {
            m.move(0, -1, 0);
        }
        return new Vec3(p.x, (double)(m.getY() + 1), p.z);
    }

    private void geysers(ServerLevel level, int ph) {
        Iterator<Object[]> it = this.geysers.iterator();
        while (it.hasNext()) {
            Object[] g = it.next();
            Vec3 at = (Vec3)g[0];
            int when = (Integer)g[1];
            if (this.tickCount < when) {
                level.sendParticles((ParticleOptions)ParticleTypes.BUBBLE_COLUMN_UP, at.x, at.y + 0.2, at.z, 4, 1.0, 0.1, 1.0, 0.05);
                continue;
            }
            level.sendParticles((ParticleOptions)ParticleTypes.BUBBLE_COLUMN_UP, at.x, at.y + 3.0, at.z, 120, 0.7, 3.0, 0.7, 0.4);
            for (int k = 0; k < 30; ++k) {
                BeastFx.one(level, BeastFx.SPRAY, k % 4 == 0 ? 0xE6F6FF : 12115184, 1.5f + this.random.nextFloat(), at.add(this.random.nextGaussian() * 0.6, this.random.nextDouble() * 1.5, this.random.nextGaussian() * 0.6), new Vec3(this.random.nextGaussian() * 0.05, 0.6 + this.random.nextDouble() * 0.5, this.random.nextGaussian() * 0.05));
            }
            for (LivingEntity e2 : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(2.3, 8.0, 2.3), e -> e != this)) {
                Player p;
                if (e2 instanceof Player && ((p = (Player)e2).isCreative() || p.isSpectator()) || !(e2.distanceToSqr(at.x, e2.getY(), at.z) < 5.289999999999999)) continue;
                e2.hurt(this.damageSources().mobAttack((LivingEntity)this), (float)(4 + 2 * ph));
                e2.setDeltaMovement(e2.getDeltaMovement().x, 0.7, e2.getDeltaMovement().z);
                e2.hurtMarked = true;
            }
            level.playSound(null, at.x, at.y, at.z, BeastSounds.DEEP_GEYSER.get(), SoundSource.HOSTILE, 3.0f, 0.9f + this.random.nextFloat() * 0.2f);
            it.remove();
        }
    }

    private void ink(ServerLevel level) {
        if (this.cloud == null) {
            return;
        }
        if (this.tickCount >= this.cloudUntil) {
            this.cloud = null;
            return;
        }
        float fade = Math.min(1.0f, (float)(this.cloudUntil - this.tickCount) / 60.0f);
        for (int k = 0; k < (int)(16.0f * fade) + 2; ++k) {
            Vec3 d = new Vec3(this.random.nextGaussian(), this.random.nextGaussian() * 0.6, this.random.nextGaussian()).normalize().scale(Math.cbrt(this.random.nextDouble()) * 10.0);
            BeastFx.one(level, BeastFx.INK, k % 3 == 0 ? 2757680 : 1706526, 3.5f + this.random.nextFloat() * 2.0f, this.cloud.add(d), new Vec3(this.random.nextGaussian() * 0.01, 0.003, this.random.nextGaussian() * 0.01));
        }
        if (this.tickCount % 10 == 0) {
            for (Player p : level.getEntitiesOfClass(Player.class, new AABB(this.cloud, this.cloud).inflate(10.0))) {
                if (p.isSpectator() || !(p.distanceToSqr(this.cloud) < 100.0)) continue;
                p.addEffect(new MobEffectInstance(V.effect(Beasts.INKED), 50));
            }
        }
    }

    private List<LivingEntity> victims(ServerLevel level, double r) {
        return level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r), e -> {
            Player p;
            return e != this && e.isAlive() && (!(e instanceof Player) || !(p = (Player)e).isCreative() && !p.isSpectator());
        });
    }

    private void release() {
        this.caught = null;
        this.held = 0;
    }

    @Nullable
    static Vec3 surface(ServerLevel level, Vec3 p) {
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.containing((Position)p));
        if (!level.getFluidState(top.below()).is(FluidTags.WATER)) {
            return null;
        }
        return new Vec3(p.x, (double)top.getY(), p.z);
    }

    @Override
    protected int deathColour() {
        return 9109472;
    }

    @Override
    protected List<ItemStack> loot() {
        return Beasts.withDisc(List.of(new ItemStack((ItemLike)Beasts.DEEP_EYE.get()), new ItemStack((ItemLike)Beasts.DEEP_INK.get())), Beasts.DISC_DEEP_MOTHER, this.random);
    }

    protected SoundEvent getAmbientSound() {
        return BeastSounds.DEEP_GROAN.get();
    }

    protected SoundEvent getHurtSound(DamageSource s) {
        return BeastSounds.DEEP_INK.get();
    }

    protected SoundEvent getDeathSound() {
        return BeastSounds.DEEP_GROAN.get();
    }
}

