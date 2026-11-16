package com.groid.cinematics.added.mhef;

import com.groid.cinematics.added.beast.BeastDamage;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID 0.254: Anjanath's props, made of real blocks (owner: no particle-only attacks; MOB_ART: the pack's own art, never drawn effects). One entity, three jobs:
 * <ul>
 * <li>{@link #DEBRIS}: a chunk of the actual ground, torn up by a Quake Stomp or a Ground Plow, flung, spinning; it lands as a burst of its own block's
 * crumbs and strikes whoever it falls on. The world keeps its blocks (nothing is dug out, nothing is placed).</li>
 * <li>{@link #PILLAR}: a column of magma, basalt and blackstone that bursts out of the ground (Magma Pillars, Inferno Ring, Burning Tail Slam), throws
 * up and burns whoever stands on it, stands as a burning obstacle, then sinks.</li>
 * <li>{@link #EMBER}: a spat lump of magma (Ember Volley) on an arc; where it lands it bursts into a small pillar.</li>
 * </ul>
 * Drawn by {@code BlockPropRenderer} with the game's own block models.
 */
public class BlockProp extends Entity {
    public static final int DEBRIS = 0, PILLAR = 1, EMBER = 2;
    /** GROID 0.258 (Rathalos): burning ground (the game's fire, a patch {@code size} blocks round that burns whoever stands in it) and a flying mass of
     * fire (its breath and fireballs: it strikes whoever it passes through and leaves burning ground where it lands; size over 1.5: a fireball that bursts). */
    public static final int FLAME = 3, JET = 4;

    private static final EntityDataAccessor<Integer> MODE = SynchedEntityData.defineId(BlockProp.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockState> BLOCK = SynchedEntityData.defineId(BlockProp.class, EntityDataSerializers.BLOCK_STATE);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(BlockProp.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(BlockProp.class, EntityDataSerializers.INT);

    /** A pillar's rise, stand and sink (ticks). */
    public static final int RISE = 5, SINK = 10;

    private UUID owner;
    private Entity ownerCache;
    private boolean struck;

    public BlockProp(EntityType<? extends BlockProp> type, Level level) {
        super(type, level);
        this.noCulling = true;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(MODE, DEBRIS);
        this.entityData.define(BLOCK, Blocks.STONE.defaultBlockState());
        this.entityData.define(SIZE, 1F);
        this.entityData.define(LIFE, 60);
    }

    // ---------------------------------------------------------------------------------------------------------------- spawning

    public static BlockProp debris(ServerLevel level, Entity owner, BlockState state, Vec3 at, Vec3 vel, float size) {
        return spawn(level, owner, DEBRIS, state, at, vel, size, 80);
    }

    public static BlockProp pillar(ServerLevel level, Entity owner, Vec3 at, float size, int stand) {
        return spawn(level, owner, PILLAR, Blocks.MAGMA_BLOCK.defaultBlockState(), at, Vec3.ZERO, size, RISE + stand + SINK);
    }

    /** GROID 0.258: a pillar of ice (Barioth's Permafrost Quake, Whiteout Pounce): the same prop, snow instead of flame, a freeze instead of a burn. */
    public static BlockProp icePillar(ServerLevel level, Entity owner, Vec3 at, float size, int stand) {
        return spawn(level, owner, PILLAR, Blocks.PACKED_ICE.defaultBlockState(), at, Vec3.ZERO, size, RISE + stand + SINK);
    }

    /** GROID 0.262: a spear of plain rock (Basarios's Stalagmite Burst): the same prop, deepslate, no flame and no frost: it throws up and blocks. */
    public static BlockProp stonePillar(ServerLevel level, Entity owner, Vec3 at, float size, int stand) {
        return spawn(level, owner, PILLAR, Blocks.DEEPSLATE.defaultBlockState(), at, Vec3.ZERO, size, RISE + stand + SINK);
    }

    /** GROID 0.267: a geyser of mud (Tetsucabra's Bog Geyser): the same prop, mud, a slow instead of a burn or a freeze; drawn as a bulging mud mound, not a spike. */
    public static BlockProp mudGeyser(ServerLevel level, Entity owner, Vec3 at, float size, int stand) {
        return spawn(level, owner, PILLAR, Blocks.MUD.defaultBlockState(), at, Vec3.ZERO, size, RISE + stand + SINK);
    }

    /** GROID 0.269: a geyser of water (Plesioth's Geyser Burst, Somnacanth's Abyss Tail): the same prop, a column of churning water-glass that slows and throws up. */
    public static BlockProp waterGeyser(ServerLevel level, Entity owner, Vec3 at, float size, int stand) {
        return spawn(level, owner, PILLAR, Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState(), at, Vec3.ZERO, size, RISE + stand + SINK);
    }

    public static BlockProp ember(ServerLevel level, Entity owner, Vec3 at, Vec3 vel) {
        return spawn(level, owner, EMBER, Blocks.MAGMA_BLOCK.defaultBlockState(), at, vel, 0.7F, 100);
    }

    /** Burning ground: a patch of fire {@code radius} round, burning for {@code life} ticks. */
    public static BlockProp flame(ServerLevel level, Entity owner, Vec3 at, float radius, int life) {
        return spawn(level, owner, FLAME, Blocks.FIRE.defaultBlockState(), at, Vec3.ZERO, radius, life);
    }

    /** A mass of fire flying with {@code vel}; {@code size} 0.6-1 a gout of its breath, 2+ a fireball. */
    public static BlockProp jet(ServerLevel level, Entity owner, Vec3 at, Vec3 vel, float size) {
        return spawn(level, owner, JET, Blocks.FIRE.defaultBlockState(), at, vel, size, 60);
    }

    private static BlockProp spawn(ServerLevel level, Entity owner, int mode, BlockState state, Vec3 at, Vec3 vel, float size, int life) {
        BlockProp p = new BlockProp(MhefBoot.BLOCK_PROP.get(), level);
        p.setPos(at.x, at.y, at.z);
        p.setDeltaMovement(vel);
        p.entityData.set(MODE, mode);
        p.entityData.set(BLOCK, state);
        p.entityData.set(SIZE, size);
        p.entityData.set(LIFE, life);
        p.owner = owner == null ? null : owner.getUUID();
        p.ownerCache = owner;
        level.addFreshEntity(p);
        return p;
    }

    public int mode() { return this.entityData.get(MODE); }
    public BlockState block() { return this.entityData.get(BLOCK); }
    public float size() { return this.entityData.get(SIZE); }
    public int life() { return this.entityData.get(LIFE); }

    /** A pillar's height out of the ground (0-1) at {@code age} ticks. */
    public float risen(float age) {
        int life = life();
        if (age < RISE) return Math.max(0F, age / RISE);
        if (age > life - SINK) return Math.max(0F, (life - age) / SINK);
        return 1F;
    }

    private Entity owner() {
        if (this.ownerCache == null && this.owner != null && this.level() instanceof ServerLevel sl) this.ownerCache = sl.getEntity(this.owner);
        return this.ownerCache;
    }

    // ---------------------------------------------------------------------------------------------------------------- life

    @Override
    public void tick() {
        super.tick();
        int mode = mode();
        if (mode == FLAME) {
            if (!this.level().isClientSide()) flameTick();
            else if (this.random.nextInt(3) == 0)
                this.level().addParticle(ParticleTypes.SMOKE, this.getX() + (this.random.nextDouble() - 0.5) * size() * 2, this.getY() + 0.8, this.getZ() + (this.random.nextDouble() - 0.5) * size() * 2, 0, 0.04, 0);
            if (this.tickCount >= life()) this.discard();
            return;
        }
        if (mode == PILLAR) {
            if (!this.level().isClientSide()) pillarTick();
            if (this.tickCount >= life()) this.discard();
            return;
        }
        // debris and embers fly
        Vec3 v = this.getDeltaMovement();
        this.setDeltaMovement(v.x * 0.99, v.y - (mode == JET ? 0.02 : mode == EMBER ? 0.045 : 0.06), v.z * 0.99);
        this.move(MoverType.SELF, this.getDeltaMovement());
        if (this.level().isClientSide()) {
            if (mode == EMBER) this.level().addParticle(ParticleTypes.FLAME, this.getX(), this.getY() + 0.3, this.getZ(), 0, 0.02, 0);
            return;
        }
        ServerLevel level = (ServerLevel) this.level();
        if (mode == DEBRIS && !this.struck && this.getDeltaMovement().y < 0) hitUnder(level, 0.9F, BeastDamage.Move.FOOT, 0.5, 0.35, false);
        if (mode == JET) jetTick(level);
        if (this.onGround() || this.horizontalCollision || this.tickCount >= life()) land(level);
    }

    private final java.util.Set<UUID> burnt = new java.util.HashSet<>();

    /** A mass of fire in flight: whoever it passes through is struck and set burning (once each). */
    private void jetTick(ServerLevel level) {
        Entity o = owner();
        float r = 0.6F + size() * 0.5F;
        for (Player v : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(r), q -> q.isAlive() && !q.isSpectator() && !q.isCreative())) {
            if (!this.burnt.add(v.getUUID())) continue;
            if (o instanceof LivingEntity lo && BeastDamage.hurtDirect(v, level.damageSources().mobAttack(lo), lo, size() > 1.5F ? BeastDamage.Move.SHOT : BeastDamage.Move.BREATH)) {
                v.setSecondsOnFire(6);
                Vec3 d = this.getDeltaMovement().normalize();
                v.setDeltaMovement(d.x * 0.6, 0.3, d.z * 0.6);
                v.hurtMarked = true;
            }
        }
        if (this.tickCount % 2 == 0) level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.3, this.getZ(), 2 + (int) size(), 0.2 * size(), 0.2 * size(), 0.2 * size(), 0.01);
    }

    /** Burning ground: whoever stands in it burns, and is struck every half second. */
    private void flameTick() {
        ServerLevel level = (ServerLevel) this.level();
        if (this.tickCount % 10 != 5) return;
        Entity o = owner();
        float r = size();
        AABB box = new AABB(this.getX() - r, this.getY() - 0.5, this.getZ() - r, this.getX() + r, this.getY() + 2.0, this.getZ() + r);
        for (Player v : level.getEntitiesOfClass(Player.class, box, q -> q.isAlive() && !q.isSpectator() && !q.isCreative())) {
            v.setSecondsOnFire(4);
            if (o instanceof LivingEntity lo) BeastDamage.hurtDirect(v, level.damageSources().inFire(), lo, BeastDamage.Move.FOOT);
        }
    }

    private void land(ServerLevel level) {
        if (mode() == JET) {
            float s = size();
            Vec3 at = new Vec3(this.getX(), Math.floor(this.getY() + 0.01), this.getZ());
            level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.4, at.z, (int) (12 * s), 0.6 * s, 0.3, 0.6 * s, 0.06);
            level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.3, at.z, (int) (3 * s), 0.4 * s, 0.2, 0.4 * s, 0);
            if (s > 1.5F) {   // a fireball bursts: it strikes all round and leaves a wide burning patch ringed with smaller fires
                level.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.0F, 0.8F);
                hitUnder(level, 1.4F * s, BeastDamage.Move.SHOT, 1.2, 0.6, true);
                flame(level, owner(), at, 0.9F * s, 120);
                for (int i = 0; i < 5; i++) {
                    double a = i * Math.PI * 2 / 5 + this.random.nextDouble();
                    flame(level, owner(), at.add(Math.cos(a) * 1.6 * s, 0, Math.sin(a) * 1.6 * s), 0.6F, 70 + this.random.nextInt(40));
                }
            } else {
                level.playSound(null, this.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 0.8F, 0.8F);
                flame(level, owner(), at, 1.1F, 90 + this.random.nextInt(30));
            }
            this.discard();
            return;
        }
        if (mode() == EMBER) {
            level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.2, this.getZ(), 10, 0.5, 0.2, 0.5, 0);
            level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.3, this.getZ(), 24, 0.8, 0.3, 0.8, 0.05);
            level.playSound(null, this.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.4F, 0.7F);
            hitUnder(level, 2.4F, BeastDamage.Move.SHOT, 0.8, 0.45, true);
            pillar(level, owner(), new Vec3(this.getX(), Math.floor(this.getY() + 0.01), this.getZ()), 0.6F, 30);
        } else {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, block()), this.getX(), this.getY() + 0.3, this.getZ(), 20, 0.4, 0.3, 0.4, 0.15);
            level.playSound(null, this.blockPosition(), block().getSoundType().getBreakSound(), SoundSource.HOSTILE, 1.0F, 0.7F);
        }
        this.discard();
    }

    private void pillarTick() {
        ServerLevel level = (ServerLevel) this.level();
        float s = size();
        if (this.tickCount == 1) {
            level.playSound(null, this.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.6F, 0.5F);
            level.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 0.8F, 0.6F);
            BlockState ground = level.getBlockState(BlockPos.containing(this.getX(), this.getY() - 0.5, this.getZ()));
            if (!ground.isAir())
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX(), this.getY() + 0.2, this.getZ(), 30, s, 0.2, s, 0.2);
        }
        if (this.tickCount == RISE - 1) hitUnder(level, 1.2F * s + 0.4F, BeastDamage.Move.SPIKE, 0.5, 1.05, true);   // the eruption throws up
        if (this.tickCount > RISE && this.tickCount < life() - SINK) {
            boolean fire = block().is(Blocks.MAGMA_BLOCK);
            if (this.tickCount % 3 == 0)
                level.sendParticles(fire ? ParticleTypes.FLAME : block().is(Blocks.PACKED_ICE) ? ParticleTypes.SNOWFLAKE : block().is(Blocks.LIGHT_BLUE_STAINED_GLASS) ? ParticleTypes.SPLASH : ParticleTypes.POOF, this.getX(), this.getY() + 3.5 * s * this.random.nextFloat(), this.getZ(), 3, 0.5 * s, 0.2, 0.5 * s, 0.01);
            if (this.tickCount % 10 == 0) {   // it burns (or freezes) to stand against
                AABB box = new AABB(this.getX() - 0.9 * s, this.getY(), this.getZ() - 0.9 * s, this.getX() + 0.9 * s, this.getY() + 4 * s, this.getZ() + 0.9 * s);
                for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, box, e -> e instanceof Player && e.isAlive())) {
                    if (fire) v.setSecondsOnFire(3);
                    else if (block().is(Blocks.PACKED_ICE)) v.setTicksFrozen(Math.min(v.getTicksRequiredToFreeze() + 40, v.getTicksFrozen() + 60));
                    else if (block().is(Blocks.LIGHT_BLUE_STAINED_GLASS)) v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                }
            }
        }
    }

    /** Strikes the players in a radius round it (once), with the owner's attack for that move. */
    private void hitUnder(ServerLevel level, float r, BeastDamage.Move move, double knock, double up, boolean burn) {
        Entity o = owner();
        AABB box = new AABB(this.getX() - r, this.getY() - 0.5, this.getZ() - r, this.getX() + r, this.getY() + 2.5, this.getZ() + r);
        for (Player v : level.getEntitiesOfClass(Player.class, box, q -> q.isAlive() && !q.isSpectator() && !q.isCreative())) {
            if (o instanceof LivingEntity lo && BeastDamage.hurtDirect(v, level.damageSources().mobAttack(lo), lo, move)) {
                Vec3 out = new Vec3(v.getX() - this.getX(), 0, v.getZ() - this.getZ());
                out = out.lengthSqr() < 1e-4 ? Vec3.ZERO : out.normalize();
                v.setDeltaMovement(out.x * knock, up, out.z * knock);
                v.hurtMarked = true;
                if (burn && block().is(Blocks.MAGMA_BLOCK)) v.setSecondsOnFire(4);
                else if (burn) v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
                this.struck = true;
            }
        }
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.discard();   // a prop never outlives its move
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}
}
