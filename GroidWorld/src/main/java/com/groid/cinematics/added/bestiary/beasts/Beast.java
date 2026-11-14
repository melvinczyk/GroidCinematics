/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerBossEvent
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.tags.DamageTypeTags
 *  net.minecraft.util.Mth
 *  net.minecraft.world.BossEvent$BossBarColor
 *  net.minecraft.world.BossEvent$BossBarOverlay
 *  net.minecraft.world.DifficultyInstance
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.damagesource.DamageTypes
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.Entity$RemovalReason
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.MobSpawnType
 *  net.minecraft.world.entity.MoverType
 *  net.minecraft.world.entity.SpawnGroupData
 *  net.minecraft.world.entity.ai.attributes.AttributeInstance
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.monster.Monster
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.entity.projectile.Projectile
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.ProjectileWeaponItem
 *  net.minecraft.world.item.TridentItem
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.ServerLevelAccessor
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  org.jetbrains.annotations.Nullable
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.MobConfig;
import com.groid.cinematics.added.bestiary.beasts.Area;
import com.groid.cinematics.added.bestiary.beasts.BeastCorpse;
import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import com.groid.cinematics.added.bestiary.beasts.BeastPart;
import com.groid.cinematics.added.bestiary.beasts.Beasts;
import com.groid.cinematics.added.bestiary.beasts.BossVoice;
import com.groid.cinematics.added.bestiary.beasts.DeepMother;
import com.groid.cinematics.added.bestiary.beasts.FightLog;
import com.groid.cinematics.added.bestiary.beasts.Hooks;
import com.groid.cinematics.added.bestiary.beasts.Pillars;
import com.groid.cinematics.added.bestiary.beasts.SlowMo;
import com.groid.cinematics.added.bestiary.beasts.TrapCrown;
import com.groid.cinematics.added.bestiary.beasts.Unstuck;
import com.groid.cinematics.added.bestiary.beasts.WoundLog;
import com.groid.cinematics.added.bestiary.beasts.Wounded;
import com.groid.cinematics.added.bestiary.v21.SyncBuilder;
import com.groid.cinematics.added.bestiary.v21.V;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public abstract class Beast
extends Monster
implements BeastPart.Host,
Wounded {
    private static final EntityDataAccessor<Boolean> WARDED = SynchedEntityData.defineId(Beast.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> WARD_HIT = SynchedEntityData.defineId(Beast.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<CompoundTag> WOUNDS = SynchedEntityData.defineId(Beast.class, (EntityDataSerializer)EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(Beast.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(Beast.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> POSE_T = SynchedEntityData.defineId(Beast.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> HUNTING = SynchedEntityData.defineId(Beast.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> MOOD = SynchedEntityData.defineId(Beast.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DAZED = SynchedEntityData.defineId(Beast.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final ResourceLocation PARTY = new ResourceLocation("opus", "party");
    private int moodUntil;
    private float poise;
    private int poiseAt;
    private int poiseCooldown;
    private int party = 1;
    protected int lastRanged = -1000;
    protected final ServerBossEvent bar;
    protected BossVoice voice;
    public int stateStart;
    protected int lonely;
    private final Map<UUID, Integer> spared = new HashMap<UUID, Integer>();
    private final Unstuck unstuck = new Unstuck();
    private int lastHurtAt = -1000;
    @javax.annotation.Nullable
    private String hitPart;
    @javax.annotation.Nullable
    protected Pillars pillars;
    @javax.annotation.Nullable
    private UUID focus;
    private int focusUntil;
    private final Map<UUID, Float> threat = new HashMap<UUID, Float>();
    public static final double MAX_THROW = 0.38;
    protected boolean ledgered;

    protected Beast(EntityType<? extends Beast> type, Level level, BossEvent.BossBarColor colour) {
        super(type, level);
        this.bar = new ServerBossEvent(type.getDescription(), colour, BossEvent.BossBarOverlay.NOTCHED_10);
        this.setPersistenceRequired();
        this.xpReward = 400;
    }

    protected BossVoice voice() {
        if (this.voice == null) {
            this.voice = new BossVoice((LivingEntity)this, this.name());
        }
        return this.voice;
    }

    protected boolean greets() {
        return true;
    }

    public void answer(Player p, int choice) {
        this.voice().answer(p, choice);
    }

    public void spare(Player p, int ticks) {
        this.spared.put(p.getUUID(), this.tickCount + ticks);
        if (this.getTarget() == p) {
            this.setTarget(null);
        }
    }

    protected boolean spared(Player p) {
        Integer until = this.spared.get(p.getUUID());
        if (until == null) {
            return false;
        }
        if (until > this.tickCount) {
            return true;
        }
        this.spared.remove(p.getUUID());
        return false;
    }

    public float[] portrait() {
        return new float[]{3.0f, this.getBbHeight() * 0.8f};
    }

    protected abstract String name();

    protected abstract void step(ServerLevel var1, @javax.annotation.Nullable LivingEntity var2, int var3, int var4);

    @javax.annotation.Nullable
    protected LivingEntity foe(ServerLevel level) {
        LivingEntity by = this.getLastHurtByMob();
        if (by == null || by instanceof Player || !by.isAlive() || by.isRemoved() || by.level() != level) {
            return null;
        }
        if (this.tickCount - this.getLastHurtByMobTimestamp() > 600 || by.distanceToSqr((Entity)this) > 1024.0) {
            return null;
        }
        return by;
    }

    protected abstract void newPhase(ServerLevel var1, int var2);

    protected abstract List<ItemStack> loot();

    protected boolean shotsFindWeakSpots() {
        return true;
    }

    protected int bleedEvery() {
        return 6;
    }

    protected ParticleOptions blood() {
        return BeastFx.SPRAY.get().of(0x6A0A0A, 1.1f);
    }

    protected boolean breaksOut() {
        return !(this instanceof TrapCrown) && !(this instanceof DeepMother);
    }

    protected boolean wanders() {
        return true;
    }

    public void move(MoverType type, Vec3 by) {
        double k;
        if (type == MoverType.SELF && (k = MobConfig.pace(this)) != 1.0) {
            by = new Vec3(by.x * k, by.y, by.z * k);
        }
        super.move(type, by);
    }

    protected void defineSynchedData() {
        SyncBuilder b = new SyncBuilder(this.entityData);
        super.defineSynchedData();
        b.define(STATE, 0);
        b.define(PHASE, 1);
        b.define(POSE_T, Float.valueOf(-1.0f));
        b.define(HUNTING, false);
        b.define(MOOD, 0);
        b.define(DAZED, 0);
        b.define(WOUNDS, new CompoundTag());
        b.define(WARDED, false);
        b.define(WARD_HIT, -1000);
    }

    public boolean dazed() {
        return (Integer)this.entityData.get(DAZED) > 0;
    }

    protected void daze(ServerLevel level, int ticks) {
        this.voice().bark("dazed", 2);
        if (this.getTags().contains("debug")) {
            Beasts.LOG.info("{}: winded for {} (hp {})", new Object[]{this.name(), ticks, Float.valueOf(this.getHealth())});
        }
        this.entityData.set(DAZED, ticks);
        this.playSound(this.dazeSound(), 4.0f, 0.75f);
        BeastFx.burst(level, BeastFx.DUST, 14209216, 1.6f, this.position().add(0.0, 0.3, 0.0), 18, (double)this.getBbWidth() * 0.5, 0.12, 0.05);
    }

    protected SoundEvent dazeSound() {
        SoundEvent s = this.getAmbientSound();
        return s != null ? s : SoundEvents.RAVAGER_STUNNED;
    }

    protected boolean canStagger() {
        return true;
    }

    protected void dazedFx(ServerLevel level, int left) {
        double a = (double)this.tickCount * 0.35;
        double r = Math.max(1.2, (double)this.getBbWidth() * 0.3);
        Vec3 top = this.position().add(0.0, (double)this.getBbHeight() + 0.4, 0.0);
        for (int k = 0; k < 3; ++k) {
            double b = a + (double)k * Math.PI * 2.0 / 3.0;
            BeastFx.one(level, BeastFx.SPARK, 0xFFF0B0, 1.1f, top.add(Math.cos(b) * r, Math.sin((double)this.tickCount * 0.2 + (double)k) * 0.2, Math.sin(b) * r), Vec3.ZERO);
        }
    }

    protected boolean ranged(@javax.annotation.Nullable LivingEntity p) {
        if (this.tickCount - this.lastRanged < 200) {
            return true;
        }
        return p != null && (p.getMainHandItem().getItem() instanceof ProjectileWeaponItem || p.getMainHandItem().getItem() instanceof TridentItem);
    }

    protected void breakShield(LivingEntity e) {
        Player p;
        if (!(e instanceof Player) || !(p = (Player)e).isBlocking()) {
            return;
        }
        p.getCooldowns().addCooldown(p.getUseItem().getItem(), 100);
        p.stopUsingItem();
        this.level().broadcastEntityEvent((Entity)p, (byte)30);
    }

    private void party(ServerLevel level) {
        int n = level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(48.0), p -> !p.isSpectator() && !p.isCreative()).size();
        if (n <= this.party) {
            return;
        }
        float frac = this.getHealth() / this.getMaxHealth();
        AttributeInstance attr = this.getAttribute(Attributes.MAX_HEALTH);
        if (attr == null) {
            return;
        }
        attr.removeModifier(V.uuid(PARTY));
        attr.addPermanentModifier(V.modifier(PARTY, 0.5 * (double)(n - 1), AttributeModifier.Operation.MULTIPLY_BASE));
        this.setHealth(frac * this.getMaxHealth());
        this.party = n;
    }

    public boolean isPickable() {
        return !this.partsCoverBody() && super.isPickable();
    }

    protected boolean partsCoverBody() {
        return false;
    }

    protected Vec3 bodyPoint(double ahead, double left, double up) {
        float r = this.getYRot() * ((float)Math.PI / 180);
        Vec3 f = new Vec3((double)(-Mth.sin((float)r)), 0.0, (double)Mth.cos((float)r));
        Vec3 l = new Vec3(f.z, 0.0, -f.x);
        return this.position().add(f.scale(ahead)).add(l.scale(left)).add(0.0, up, 0.0);
    }

    @Override
    public boolean hurtPart(BeastPart part, DamageSource src, float amount) {
        Level level;
        this.hitPart = part.bone;
        boolean shot = src.getDirectEntity() instanceof Projectile;
        float weight = shot && !this.shotsFindWeakSpots() ? Math.min(1.0f, part.weight) : part.weight;
        boolean hit = this.hurt(src, amount * weight);
        this.hitPart = null;
        if (hit && weight > 1.0f && (level = this.level()) instanceof ServerLevel) {
            ServerLevel l = (ServerLevel)level;
            l.sendParticles((ParticleOptions)ParticleTypes.CRIT, part.getX(), part.getY() + (double)(part.getBbHeight() / 2.0f), part.getZ(), 18, 0.4, 0.4, 0.4, 0.3);
            l.playSound(null, part.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1.4f, 0.7f);
        }
        return hit;
    }

    public String stateName(int s) {
        return String.valueOf(s);
    }

    @javax.annotation.Nullable
    protected Pillars newPillars() {
        return null;
    }

    public static boolean stuckHurt(DamageSource src) {
        return src.is(DamageTypes.IN_WALL) || src.is(DamageTypes.CRAMMING) || src.is(DamageTypes.FALLING_BLOCK) || src.is(DamageTypes.FALLING_STALACTITE) || src.is(DamageTypes.SWEET_BERRY_BUSH) || src.is(DamageTypes.CACTUS);
    }

    public boolean isInvulnerableTo(DamageSource src) {
        return Beast.stuckHurt(src) || super.isInvulnerableTo(src);
    }

    public boolean hurt(DamageSource src, float amount) {
        Level level;
        if (this.greets()) {
            this.voice().struck(src);
        }
        if (this.dazed()) {
            amount *= 1.5f;
        }
        if (this.pillars != null && this.pillars.standing() && !src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            Level level2 = this.level();
            if (level2 instanceof ServerLevel) {
                ServerLevel l = (ServerLevel)level2;
                if (src.getEntity() != null && this.tickCount % 4 == 0) {
                    if (Hooks.WARD != null) {
                        Hooks.WARD.at(l, (Entity)this, src.getEntity(), 0xBFF0FF);
                    } else {
                        BeastFx.burst(l, BeastFx.SPARK, 0xBFF0FF, 1.2f, this.position().add(0.0, (double)this.getBbHeight() * 0.6, 0.0), 8, (double)this.getBbWidth() * 0.4, 0.1, 0.1);
                    }
                }
            }
            FightLog.row(this, "shielded", Beast.hitter(src), FightLog.f(amount));
            if (!this.level().isClientSide && src.getEntity() != null) {
                this.entityData.set(WARD_HIT, ((int)this.level().getGameTime()));
            }
            return false;
        }
        float before = this.getHealth();
        boolean hit = super.hurt(src, amount);
        if (hit) {
            this.lastHurtAt = this.tickCount;
        }
        if (FightLog.on) {
            String string;
            String string2 = hit ? "bdmg" : "bmiss";
            Object[] objectArray = new Object[5];
            objectArray[0] = Beast.hitter(src);
            objectArray[1] = src.getMsgId();
            objectArray[2] = this.hitPart == null ? "-" : this.hitPart;
            objectArray[3] = FightLog.f(before - this.getHealth());
            if (src.getEntity() instanceof LivingEntity le) {
                string = BuiltInRegistries.ITEM.getKey(le.getMainHandItem().getItem()).getPath();
            } else {
                string = "-";
            }
            objectArray[4] = string;
            FightLog.row(this, string2, objectArray);
        }
        if (hit && (level = this.level()) instanceof ServerLevel) {
            Entity entity;
            ServerLevel l = (ServerLevel)level;
            WoundLog.record((LivingEntity)this, WOUNDS, src, amount);
            if (src.getDirectEntity() instanceof Projectile) {
                this.lastRanged = this.tickCount;
            }
            if ((entity = src.getEntity()) instanceof Player) {
                Player by = (Player)entity;
                this.threat.merge(by.getUUID(), Float.valueOf(amount), Float::sum);
            }
            if (this.tickCount - this.poiseAt > 100) {
                this.poise = 0.0f;
                this.poiseAt = this.tickCount;
            }
            this.poise += amount;
            if (!this.dazed() && this.tickCount > this.poiseCooldown && this.poise > this.getMaxHealth() * 0.1f && this.canStagger() && this.isAlive()) {
                this.poise = 0.0f;
                this.poiseCooldown = this.tickCount + 500;
                this.daze(l, 45);
                FightLog.row(this, "daze", new Object[0]);
            }
        }
        return hit;
    }

    private boolean shieldHolds(@javax.annotation.Nullable DamageSource src) {
        return !this.level().isClientSide && this.pillars != null && this.pillars.standing() && this.isAlive() && (src == null || !src.is(DamageTypeTags.BYPASSES_INVULNERABILITY));
    }

    protected void actuallyHurt(DamageSource src, float amount) {
        if (this.shieldHolds(src)) {
            return;
        }
        super.actuallyHurt(src, amount);
    }

    public void setHealth(float health) {
        if (health < this.getHealth() && this.shieldHolds(null)) {
            return;
        }
        super.setHealth(health);
    }

    public float sinceWardHit(float pt) {
        return (float)((int)this.level().getGameTime() - (Integer)this.entityData.get(WARD_HIT)) + pt;
    }

    public boolean warded() {
        return (Boolean)this.entityData.get(WARDED);
    }

    @Override
    public CompoundTag wounds() {
        return (CompoundTag)this.entityData.get(WOUNDS);
    }

    public int state() {
        return (Integer)this.entityData.get(STATE);
    }

    public boolean hunting() {
        return (Boolean)this.entityData.get(HUNTING);
    }

    public int mood() {
        return (Integer)this.entityData.get(MOOD);
    }

    public int phase() {
        return (Integer)this.entityData.get(PHASE);
    }

    public float time(float pt) {
        float held = ((Float)this.entityData.get(POSE_T)).floatValue();
        return held >= 0.0f ? held : (float)(this.tickCount - this.stateStart) + pt;
    }

    protected void go(int s) {
        if (this.getTags().contains("debug")) {
            Beasts.LOG.info("{}: state {} -> {} at {} (phase {}, hp {})", new Object[]{this.name(), this.state(), s, this.blockPosition(), this.phase(), Float.valueOf(this.getHealth())});
        }
        FightLog.row(this, "state", this.stateName(s));
        this.entityData.set(STATE, s);
        this.stateStart = this.tickCount;
        this.refreshDimensions();
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (STATE.equals(key)) {
            this.stateStart = this.tickCount;
            this.refreshDimensions();
        }
    }

    @javax.annotation.Nullable
    protected Player hunt(ServerLevel level, double range) {
        ArrayList<Player> them = new ArrayList<Player>();
        for (Player p : level.players()) {
            if (p.isCreative() || p.isSpectator() || !p.isAlive() || !(p.distanceToSqr((Entity)this) < range * range) || this.spared(p)) continue;
            them.add(p);
        }
        if (them.isEmpty()) {
            return null;
        }
        if (them.size() == 1) {
            return (Player)them.get(0);
        }
        for (Player p : them) {
            if (!p.getUUID().equals(this.focus) || this.tickCount >= this.focusUntil) continue;
            return p;
        }
        Player pick = (Player)them.get(this.random.nextInt(them.size()));
        if (this.random.nextFloat() < 0.7f) {
            float best = -1.0f;
            for (Player p : them) {
                float t = this.threat.getOrDefault(p.getUUID(), Float.valueOf(0.0f)).floatValue() - (float)Math.sqrt(p.distanceToSqr((Entity)this)) * 0.3f;
                if (!(t > best)) continue;
                best = t;
                pick = p;
            }
        }
        this.threat.replaceAll((k, v) -> Float.valueOf(v.floatValue() * 0.5f));
        this.focus = pick.getUUID();
        this.focusUntil = this.tickCount + 160 + this.random.nextInt(140);
        return pick;
    }

    /*
     * Enabled aggressive block sorting
     */
    protected void customServerAiStep() {
        LivingEntity fight;
        int dz;
        int want;
        float frac;
        ServerLevel level = (ServerLevel)this.level();
        WoundLog.bleed(level, (LivingEntity)this, this.wounds(), this.blood(), this.bleedEvery());
        Player target = this.hunt(level, 64.0);
        if (this.hunting() != (target != null)) {
            this.entityData.set(HUNTING, target != null);
        }
        if (target == null && this.tickCount >= this.moodUntil) {
            this.moodUntil = this.tickCount + 300 + this.random.nextInt(500);
            this.entityData.set(MOOD, this.random.nextInt(4));
        }
        if (this.ledgered && this.tickCount % 100 == 0 && !Beasts.Ledger.claim(level, this.name(), this.getUUID())) {
            this.discard();
            return;
        }
        if (target != null && this.tickCount % 100 == 0) {
            this.party(level);
        }
        if (FightLog.on && this.tickCount % 10 == 0 && (target != null || this.tickCount - this.lastHurtAt < 200)) {
            FightLog.row(this, "sample", target == null ? "-" : target.getName().getString(), target == null ? "-" : FightLog.f(Math.sqrt(this.distanceToSqr((Entity)target))), target == null ? "-" : FightLog.f(target.getHealth()), FightLog.f(this.getX()) + " " + FightLog.f(this.getY()) + " " + FightLog.f(this.getZ()), FightLog.f(this.getDeltaMovement().horizontalDistance() * 20.0));
        }
        if ((frac = this.getHealth() / this.getMaxHealth()) < 0.15f && target != null) {
            this.voice().low();
        }
        want = frac < 0.33333334f ? 3 : frac < 0.6666667f ? 2 : 1;
        if (want > this.phase()) {
            this.entityData.set(DAZED, 0);
            this.voice().shout("phase" + want);
            this.entityData.set(PHASE, want);
            FightLog.row(this, "phase", want);
            this.newPhase(level, want);
            return;
        }
        if (this.greets()) {
            this.voice().look(level);
        }
        if (target == null && this.foe(level) == null) {
            if (++this.lonely > 2400 && this.wanders()) {
                this.lonely = 0;
                if (Beasts.Ledger.den(level, this.name()) == null) {
                    Beasts.Ledger.gone(level, this.name());
                    this.discard();
                    return;
                }
                Beasts.homeward((Mob)this, level, this.name());
            }
        } else {
            this.lonely = 0;
        }
        if ((dz = ((Integer)this.entityData.get(DAZED)).intValue()) > 0) {
            this.entityData.set(DAZED, (dz - 1));
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            if (this.tickCount % 3 == 0) {
                this.dazedFx(level, dz);
            }
            return;
        }
        if (this.voice().parley > 0) {
            this.voice().waitForAnswer();
            if (target != null) {
                this.face(target.position());
            }
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            return;
        }
        fight = target != null ? target : this.foe(level);
        if (this.breaksOut()) {
            this.unstuck.tick(level, (Mob)this, (Entity)fight, false, this.tickCount - this.lastHurtAt < 40);
        }
        this.step(level, (LivingEntity)fight, this.tickCount - this.stateStart, this.phase());
    }

    private static String hitter(DamageSource src) {
        return src.getEntity() != null ? src.getEntity().getName().getString() : src.getMsgId();
    }

    protected void hit(ServerLevel level, Area area, float dmg, double up, double out, int freeze) {
        if (FightLog.on) {
            for (Player p2 : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(32.0, 12.0, 32.0), p -> !p.isSpectator() && !p.isCreative())) {
                if (area.contains((Entity)p2)) continue;
                FightLog.row(this, "dodge", p2.getName().getString(), FightLog.f(dmg));
            }
            FightLog.row(this, "swing", FightLog.f(dmg));
        }
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(area.at(), area.at()).inflate(16.0, 6.0, 16.0))) {
            Vec3 d;
            Player p3;
            if (e == this || !area.contains((Entity)e) || e instanceof Player && ((p3 = (Player)e).isCreative() || p3.isSpectator())) continue;
            DamageSource src = this.damageSources().mobAttack((LivingEntity)this);
            boolean blocked = e.isDamageSourceBlocked(src);
            float hp = e.getHealth();
            boolean took = e.hurt(src, dmg);
            if (e instanceof Player) {
                Player pl = (Player)e;
                FightLog.row(this, "strike", pl.getName().getString(), FightLog.f(dmg), blocked ? "blocked" : (took ? "hit" : "immune"), FightLog.f(hp - e.getHealth()));
            }
            if (this.getTags().contains("debug")) {
                Beasts.LOG.info("{} hits {} for {}: {} (hp {})", new Object[]{this.name(), e.getName().getString(), Float.valueOf(dmg), took, Float.valueOf(e.getHealth())});
            }
            Vec3 vec3 = d = (d = e.position().subtract(area.at()).multiply(1.0, 0.0, 1.0)).lengthSqr() < 0.001 ? new Vec3(1.0, 0.0, 0.0) : d.normalize();
            if (blocked) {
                e.push(d.x * 0.3, 0.0, d.z * 0.3);
                e.hurtMarked = true;
                continue;
            }
            e.push(d.x * out, e.onGround() ? Math.min(up, 0.38) : 0.0, d.z * out);
            e.hurtMarked = true;
            if (freeze <= 0) continue;
            e.setTicksFrozen(Math.min(e.getTicksRequiredToFreeze() + freeze, e.getTicksFrozen() + freeze + 40));
            e.addEffect(new MobEffectInstance(V.effect(MobEffects.MOVEMENT_SLOWDOWN), freeze, 2));
        }
    }

    protected void face(Vec3 at) {
        float yaw = (float)(Math.atan2(at.z - this.getZ(), at.x - this.getX()) * 57.29577951308232) - 90.0f;
        this.setYRot(yaw);
        this.setYBodyRot(yaw);
        this.setYHeadRot(yaw);
    }

    protected double flatDistance(Vec3 p) {
        return Math.sqrt((p.x - this.getX()) * (p.x - this.getX()) + (p.z - this.getZ()) * (p.z - this.getZ()));
    }

    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(14.0, 10.0, 14.0);
    }

    protected boolean fighting() {
        return this.hunting() || this.tickCount - this.getLastHurtByMobTimestamp() < 200;
    }

    private void syncBar(ServerLevel level) {
        boolean on = this.fighting() && this.isAlive();
        for (ServerPlayer p : level.players()) {
            boolean in;
            double dy = Math.abs(p.getY() - this.getY());
            boolean bl = in = on && !p.isSpectator() && this.flatDistance(p.position()) < 40.0 && dy < 18.0;
            if (in && !this.bar.getPlayers().contains(p)) {
                this.bar.addPlayer(p);
                continue;
            }
            if (in || !this.bar.getPlayers().contains(p)) continue;
            this.bar.removePlayer(p);
        }
    }

    public void stopSeenByPlayer(ServerPlayer p) {
        super.stopSeenByPlayer(p);
        this.bar.removePlayer(p);
    }

    public void tick() {
        super.tick();
        Level level = this.level();
        if (level instanceof ServerLevel) {
            boolean warded;
            ServerLevel sl = (ServerLevel)level;
            this.bar.setProgress(this.getHealth() / this.getMaxHealth());
            if (this.fighting()) {
                SlowMo.watch((LivingEntity)this);
            }
            if (this.pillars != null && this.pillars.tick(sl) && this.isAlive()) {
                this.playSound(this.dazeSound(), 5.0f, 0.6f);
                this.level().playSound(null, this.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 5.0f, 0.5f);
                Vec3 mid = this.position().add(0.0, (double)this.getBbHeight() * 0.5, 0.0);
                BeastFx.burst(sl, BeastFx.SHARD, this.pillars.colour(), 1.4f, mid, 60, (double)this.getBbWidth() * 0.6, 0.45, 0.4);
                BeastFx.burst(sl, BeastFx.SPARK, this.pillars.colour(), 1.2f, mid, 50, (double)this.getBbWidth() * 0.5, 0.35, 0.3);
                Area.shake(sl, this.position(), 0.8f, 20.0f, 14);
                this.daze(sl, 70);
            }
            boolean bl = warded = this.pillars != null && this.pillars.standing();
            if ((Boolean)this.entityData.get(WARDED) != warded) {
                this.entityData.set(WARDED, warded);
            }
            if (this.pillars != null && this.pillars.standing() && !this.fighting() && this.tickCount - this.getLastHurtByMobTimestamp() > 1200) {
                this.pillars.crumble(sl);
            }
            if (this.tickCount % 10 == 0) {
                this.syncBar(sl);
            }
        }
        float f = this.getHealth() / this.getMaxHealth();
        Level level2 = this.level();
        if (level2 instanceof ServerLevel) {
            ServerLevel l = (ServerLevel)level2;
            if (this.isAlive() && f < 0.6666667f && this.tickCount % ((f < 0.33333334f ? 4 : 12) * this.bleedEvery() / 6) == 0) {
                l.sendParticles(this.blood(), this.getX() + (this.random.nextDouble() - 0.5) * (double)this.getBbWidth(), this.getY() + this.random.nextDouble() * (double)this.getBbHeight(), this.getZ() + (this.random.nextDouble() - 0.5) * (double)this.getBbWidth(), 2, 0.1, 0.1, 0.1, 0.0);
            }
        }
    }

    public boolean causeFallDamage(float d, float m, DamageSource s) {
        return false;
    }

    public boolean isPushable() {
        return false;
    }

    protected void dropCustomDeathLoot(DamageSource src, int looting_, boolean byPlayer) {
        ServerLevel level = (ServerLevel)this.level();
        super.dropCustomDeathLoot(src, looting_, byPlayer);
    }

    public void die(DamageSource src) {
        ServerLevel s;
        Level level;
        if (this.pillars != null && (level = this.level()) instanceof ServerLevel) {
            ServerLevel l = (ServerLevel)level;
            this.pillars.crumble(l);
        }
        super.die(src);
        FightLog.row(this, "death", Beast.hitter(src));
        this.voice().shout("death");
        level = this.level();
        if (level instanceof ServerLevel && Beasts.Ledger.counts(s = (ServerLevel)level, this.name(), this.getUUID(), this.ledgered)) {
            Beasts.Ledger.died(s, this.name());
        }
    }

    protected int deathColour() {
        return 16771232;
    }

    protected int dyingTicks() {
        return 60;
    }

    protected void tickDeath() {
        BeastFx.death((LivingEntity)this, this.deathTime + 1, this.dyingTicks(), this.deathColour());
        if (++this.deathTime >= this.dyingTicks() && !this.level().isClientSide && !this.isRemoved()) {
            BeastCorpse.leave((LivingEntity)this, this.name(), this.loot());
            this.level().broadcastEntityEvent((Entity)this, (byte)60);
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance d, MobSpawnType why, @javax.annotation.Nullable SpawnGroupData data, @Nullable CompoundTag tag_) {
        this.ledgered = why == MobSpawnType.STRUCTURE || why == MobSpawnType.EVENT;
        return super.finalizeSpawn(level, d, why, data, tag_);
    }

    public boolean killedEntity(ServerLevel level, LivingEntity e) {
        if (e instanceof Player) {
            this.voice().bark("kill", 2);
        }
        return super.killedEntity(level, e);
    }

    protected void special() {
        this.voice().bark("special", 2);
    }

    public void remove(Entity.RemovalReason why) {
        if (!this.level().isClientSide && why != Entity.RemovalReason.UNLOADED_TO_CHUNK && why != Entity.RemovalReason.UNLOADED_WITH_PLAYER) {
            Beasts.LOG.info("{} removed ({}) at {}", new Object[]{this.name(), why, this.blockPosition()});
        }
        if (!this.level().isClientSide) {
            FightLog.close(this);
        }
        super.remove(why);
    }

    public boolean removeWhenFarAway(double d) {
        return false;
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Phase", this.phase());
        tag.putBoolean("Ledgered", this.ledgered);
        if (this.pillars != null) {
            tag.put("Pillars", (Tag)this.pillars.save());
        }
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Phase")) {
            this.entityData.set(PHASE, tag.getInt("Phase"));
        }
        this.ledgered = tag.getBoolean("Ledgered");
        if (tag.contains("Pillars") && (this.pillars = this.newPillars()) != null) {
            this.pillars.load(tag.getCompound("Pillars"));
        }
        if (tag.contains("State")) {
            this.entityData.set(STATE, tag.getInt("State"));
        }
        if (tag.contains("PoseT")) {
            this.entityData.set(POSE_T, Float.valueOf(tag.getFloat("PoseT")));
        }
        if (this.hasCustomName()) {
            this.bar.setName(this.getDisplayName());
        }
    }

    public float getVoicePitch() {
        return 0.6f;
    }

    protected float getSoundVolume() {
        return 4.0f;
    }

    static Component title(String key) {
        return Component.translatable((String)key);
    }
}

