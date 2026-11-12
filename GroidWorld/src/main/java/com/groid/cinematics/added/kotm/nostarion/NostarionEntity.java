package com.groid.cinematics.added.kotm.nostarion;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import com.groid.cinematics.added.kotm.SlowRotMoveControl;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Nostarion (KOTM Kaiju Cherry, net.mcreator.kc). The AI timer, its numbers, the axe grudge, the sapling growth and the cherry log summon's flourish are kept; the rider's roar,
 * punch and flight are given to the AI. Not ported: taming, riding, sitting, the Royal Nectar summon itself, the rider's buffs, the twig, the rival target goals, natural spawns.
 */
public class NostarionEntity extends KotmBeast {
    private static final int GROUND = 0, CHARGE = 1, HOVER = 2;
    private static final double FLY_SPEED = 0.8D;
    private static final double CLIMB_PER_PITCH = -0.03D;
    /** The rider's pitch reached the body halved. */
    private static final float MAX_PITCH = 45.0F;
    private static final double HOVER_SPEED = 0.3D;
    private static final Block[] SAPLINGS = {Blocks.OAK_SAPLING, Blocks.SPRUCE_SAPLING, Blocks.BIRCH_SAPLING, Blocks.JUNGLE_SAPLING, Blocks.ACACIA_SAPLING, Blocks.DARK_OAK_SAPLING, Blocks.CHERRY_SAPLING};

    private int clock;
    private int flight = GROUND;
    private int flightCooldown;
    private int stuck;

    public NostarionEntity(EntityType<? extends NostarionEntity> type, Level level) {
        super(type, level);
        this.xpReward = 1925;
        this.moveControl = new SlowRotMoveControl(this);
        this.setMaxUpStep(4.5F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.MAX_HEALTH, 900.0D).add(Attributes.ARMOR, 8.0D).add(Attributes.ATTACK_DAMAGE, 32.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.5D).add(Attributes.ATTACK_KNOCKBACK, 1.5D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("gore", this::gore);
        moves.put("roar", this::roar);
        moves.put("ability", this::ability);
        moves.put("bellow", this::bellow);
        moves.put("punch", this::punch);
        moves.put("fly", () -> flight = CHARGE);
        moves.put("hover", () -> flight = HOVER);
        moves.put("gift", this::giftOfLife);
    }

    /**
     * GROID: the grove (docs/KOTM_OVERHAUL.md). It plants the fight: cherry trees grow where it wills, and each standing tree heals it and roots whoever
     * stands under it; an axe swung beside a tree fells it, and every tree felled leaves the Nostarion open. Its own gore, punch, bellow, mana and flying
     * charge; its antlers scoop and toss; a bank of petals crosses the field and blinds whoever is in it.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("gore", 8, 5, 50, 24, t -> { faceNow(t); gore(); }).then("antler_toss"));
        a.add(Attack.melee("antler_toss", 9, 3, 70, 20, t -> { faceNow(t); play("attack_1", 20); after(8, () -> { strike(ahead(4.5, 2, 0), 5, 30, 0.4, 1.6); sound(net.minecraft.sounds.SoundEvents.RAVAGER_ATTACK, 4F, 0.7F); }); }));
        a.add(Attack.melee("punch", 10, 4, 40, 20, t -> { faceNow(t); punch(); }));
        a.add(Attack.melee("bellow", 14, 1, 300, 40, t -> bellow()));
        a.add(Attack.ranged("mana", 6, 50, 4, 240, 80, t -> ability()));
        a.add(Attack.ranged("flying_charge", 14, 60, 6, 200, 60, t -> flight = CHARGE).when(t -> flight == GROUND));
        a.add(Attack.ranged("grove", 0, 50, 9, 260, 40, this::grove).when(t -> trees.size() < 3));
        a.add(Attack.ranged("petal_drift", 6, 50, 5, 220, 40, this::petalDrift));
    }

    private final java.util.List<com.groid.cinematics.added.kotm.fx.KotmPropEntity> trees = new java.util.ArrayList<>();

    /** Three saplings round the target. Eight seconds to grow; grown, each heals it a little every second and holds whoever stands beneath. */
    private void grove(LivingEntity t) {
        play("ability", 40);
        root(30);
        sound(net.minecraft.sounds.SoundEvents.CHERRY_SAPLING_PLACE, 6F, 0.6F);
        double start = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < 3; i++) {
            double an = start + Math.PI * 2 * i / 3, r = 5 + random.nextDouble() * 4;
            double x = t.getX() + Math.cos(an) * r, z = t.getZ() + Math.sin(an) * r;
            Vec3 at = new Vec3(x, KotmFx.groundY(level(), x, t.getY() + 2, z), z);
            after(8 + i * 6, () -> trees.add(KotmFx.prop(this, "cherry_tree", at, 0.4F, 800).fixedFacing(random.nextFloat() * 360, 0).tick(this::treeTick)));
        }
    }

    private void treeTick(com.groid.cinematics.added.kotm.fx.KotmPropEntity p) {
        p.scale(0.4F + 2.4F * Math.min(1F, p.tickCount / 160F));
        for (Player pl : level().getEntitiesOfClass(Player.class, p.getBoundingBox().inflate(6)))       // the axe grudge has a reason now
            if (pl.swinging && pl.getMainHandItem().getItem() instanceof net.minecraft.world.item.AxeItem) {
                var log = Blocks.CHERRY_LOG.defaultBlockState();
                for (int i = 0; i < 10; i++) KotmFx.debris(server(), p.position().add(0, 1 + i * 0.4, 0), log, new Vec3(random.nextGaussian() * 0.25, 0.3, random.nextGaussian() * 0.25));
                level().playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sounds.SoundEvents.CHERRY_WOOD_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 0.6F);
                p.discard();
                expose(70);
                sound(NostarionReg.ROAR.get(), 3F, 1.6F);
                return;
            }
        if (p.tickCount < 160 || p.tickCount % 20 != 0) return;
        heal(getMaxHealth() * 0.004F);
        server().sendParticles(net.minecraft.core.particles.ParticleTypes.CHERRY_LEAVES, p.getX(), p.getY() + 5, p.getZ(), 12, 2.5, 1, 2.5, 0);
        for (LivingEntity v : KotmFx.around(level(), this, p.position(), 4.5)) {
            v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 5, false, false));
            KotmFx.hit(this, v, dmg(4), true);
        }
    }

    /** A bank of petals from it across the field and past the target, slow, 14 blocks wide: whoever is in it sees nothing. */
    private void petalDrift(LivingEntity t) {
        faceNow(t);
        play("roar", 40);
        Vec3 from = position(), dir = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize();
        for (int i = 0; i < 140; i += 2) {
            int k = i;
            after(10 + i, () -> {
                Vec3 at = from.add(dir.scale(4 + k * 0.32));
                server().sendParticles(net.minecraft.core.particles.ParticleTypes.CHERRY_LEAVES, at.x, at.y + 4, at.z, 90, 5, 3, 5, 0);
                for (LivingEntity v : KotmFx.around(level(), this, at, 7)) v.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false));
            });
        }
    }

    private void overhaulTick(LivingEntity t) {
        trees.removeIf(net.minecraft.world.entity.Entity::isRemoved);
    }

    @Override
    public FxPalette palette() {
        return FxPalette.PINK;
    }

    @Override
    protected String roarAnim() {
        return "roar";
    }

    @Override
    protected String defaultTexture() {
        return "nostarion";
    }

    @Override
    protected String deathAnim() {
        return "death";
    }

    @Override
    protected String meleeAnim() {
        return "attack_1";
    }

    @Override
    protected double meleeSpeed() {
        return 1.2D;
    }

    @Override
    protected double meleeReachSqr(LivingEntity target) {
        return 64.0D;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEFINED;
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        // the original's filter
        return s.getDirectEntity() instanceof ThrownPotion || s.getDirectEntity() instanceof AreaEffectCloud || s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.HORSE_BREATHE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR;
    }

    /** What the Royal Nectar on a cherry log showed as it grew one, without the item or the log. */
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data, CompoundTag tag) {
        SpawnGroupData d = super.finalizeSpawn(world, difficulty, reason, data, tag);
        setXRot(0.5F);
        if (level() instanceof ServerLevel s) s.sendParticles(ParticleTypes.WITCH, getX(), getY(), getZ(), 5, 1.0D, 1.0D, 1.0D, 1.0D);
        sound(SoundEvents.BEACON_ACTIVATE, 1.0F, 2.0F);
        return d;
    }

    @Override
    protected void combatTick(LivingEntity target) {
        overhaulTick(target);
        axeGrudge();
        if (tickCount % 100 == 0) giftOfLife();
        flightTick(target);
        // the original's clock: it only runs while aggressive and starts over the moment that ends. In the air the melee goal may have no path, so flying counts too.
        if (!isAggressive() && flight == GROUND) {
            clock = 0;
            return;
        }
        clock++;
        if (legacyClock()) switch (clock) {
            case 96 -> gore();
            case 192 -> roar();
            case 336 -> bellow();
            case 480 -> {
                ability();
                clock = 0;
            }
            case 48, 144, 288, 432 -> {
                if (target != null && distanceTo(target) <= 12.0D) punch();
            }
            default -> {}
        }
    }

    /** The original's axe holes: anyone holding an axe within 7.5 becomes the target, every tick; of several the last in order of distance wins, so the farthest. Players only here. */
    private void axeGrudge() {
        List<LivingEntity> near = new ArrayList<>(foes(7.5D));
        near.sort(Comparator.comparingDouble(this::distanceToSqr));
        LivingEntity grudge = null;
        for (LivingEntity e : near) {
            if (e instanceof Player p && !p.isCreative() && (p.getMainHandItem().is(ItemTags.AXES) || p.getOffhandItem().is(ItemTags.AXES))) grudge = e;
        }
        if (grudge != null && grudge != getTarget()) setTarget(grudge);
    }

    /** The original's gift of life: 4 to 8 saplings on its own level within 20 grow a step. Changes the world, so it answers to mobGriefing. */
    private void giftOfLife() {
        if (!level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        BlockPos o = blockPosition();
        List<BlockPos> saplings = new ArrayList<>();
        for (int dx = -20; dx <= 20; dx++) {
            for (int dz = -20; dz <= 20; dz++) {
                BlockPos p = o.offset(dx, 0, dz);
                for (Block b : SAPLINGS) {
                    if (level().getBlockState(p).is(b)) saplings.add(p);
                }
            }
        }
        int toGrow = 4 + random.nextInt(5);
        for (int i = 0; i < toGrow && !saplings.isEmpty(); i++) {
            BlockPos chosen = saplings.remove(random.nextInt(saplings.size()));
            if (level().getBlockState(chosen).getBlock() instanceof BonemealableBlock && BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), level(), chosen)) {
                level().levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, chosen, 0);   // the original's 2005 is no longer the bone meal event
            }
        }
    }

    /** Tick 96: the target takes it at once, however far off (the original has no range check), and the sound lands with the blow. */
    private void gore() {
        play("attack_2", 20);
        slowSelf(24, 6);
        LivingEntity t = getTarget();
        if (t == null) return;
        if (!t.isInvulnerable() && !t.isBlocking()) {
            t.hurt(thorns(), 40.0F);
            after(12, () -> sound(NostarionReg.HIT.get(), 1.0F));
        } else {
            after(12, () -> sound(SoundEvents.SHIELD_BLOCK, 1.0F));
        }
    }

    /** Tick 192: silent in the original's cycle. 55 ticks in, everything within 10 is slowed. */
    private void roar() {
        play("roar", 80);
        slowSelf(95, 6);
        after(55, () -> {
            for (LivingEntity e : foes(10.0D)) {
                witch(e);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 145, 2, false, false));
            }
        });
    }

    /** Tick 480, and the rider's ability: the same numbers in both. */
    private void ability() {
        play("ability", 80);
        slowSelf(95, 6);
        sound(NostarionReg.ABILITY.get(), 1.0F);
        for (LivingEntity e : foes(10.0D)) {
            e.hurt(thorns(), 5.0F);
            witch(e);
            e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 2, false, false));
            e.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 1, false, false));
        }
    }

    /** The rider's roar key: the voiced roar, nothing but the sound and its own slowness. */
    private void bellow() {
        play("roar", 80);
        slowSelf(95, 8);
        sound(NostarionReg.ROAR.get(), 1.0F);
    }

    /** The rider's left click: everything within 10 of the body takes 8, and a struck mob turns on it. */
    private void punch() {
        swing(InteractionHand.MAIN_HAND);
        play("attack_1", 20);
        for (LivingEntity t : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(10.0D), e -> e != this && !(e instanceof KotmBeast) && !e.isSpectator() && e.isAlive())) {
            t.hurt(hit(), 8.0F);
            if (t instanceof Mob m) m.setTarget(this);
        }
    }

    /**
     * The rider's flight, flown by the AI on the rider's numbers: forward at 0.8 with the climb read from the pitch, or the hover at 0.3 up or down. The velocity is set every tick as the
     * original's was, so gravity never gets a hold. It goes up for a target far off, out of step's reach above it, or that it has found no path to.
     */
    private void flightTick(LivingEntity target) {
        if (flightCooldown > 0) flightCooldown--;
        if (target == null || !target.isAlive()) {
            if (flight != GROUND) land();
            stuck = 0;
            return;
        }
        double dx = target.getX() - getX(), dz = target.getZ() - getZ(), dy = target.getY() - getY();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        if (flight == GROUND) {
            stuck = horizontal > 8.0D && (getNavigation().isDone() || getNavigation().isStuck()) ? stuck + 1 : 0;
            if (flightCooldown > 0 || !(horizontal > 24.0D || dy > 4.5D || stuck >= 40)) return;
            flight = horizontal > 8.0D ? CHARGE : HOVER;
        }
        if (flight == CHARGE && horizontal <= 8.0D) {
            if (dy <= 4.5D) {
                land();
                return;
            }
            flight = HOVER;
        }
        if (flight == HOVER) {
            if (horizontal > 8.0D) {
                flight = CHARGE;
            } else if (onGround() && dy <= 1.0D) {
                land();
                return;
            }
        }
        getNavigation().stop();
        if (flight == CHARGE) charge(dx, dz, dy, horizontal);
        else setDeltaMovement(0.0D, dy > 1.0D ? HOVER_SPEED : dy < -1.0D ? -HOVER_SPEED : 0.0D, 0.0D);
    }

    private void charge(double dx, double dz, double dy, double horizontal) {
        float yaw = Mth.approachDegrees(getYRot(), (float) (Mth.atan2(dz, dx) * (180F / (float) Math.PI)) - 90.0F, 10.0F);
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
        // cruises a little over the target's height, then comes down on it
        double climb = (dy + (horizontal > 16.0D ? 6.0D : 1.0D)) / Math.max(1.0D, horizontal / FLY_SPEED);
        float pitch = horizontalCollision ? -MAX_PITCH : Mth.clamp((float) (climb / CLIMB_PER_PITCH), -MAX_PITCH, MAX_PITCH);
        setXRot(pitch);
        double rad = (yaw + 90.0F) * (Math.PI / 180.0D);
        setDeltaMovement(new Vec3(FLY_SPEED * Math.cos(rad), pitch * CLIMB_PER_PITCH, FLY_SPEED * Math.sin(rad)));
    }

    private void land() {
        flight = GROUND;
        flightCooldown = 100;
        stuck = 0;
        setXRot(0.0F);
    }

    private void slowSelf(int ticks, int amplifier) {
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, amplifier, false, false));
    }

    private void witch(LivingEntity e) {
        server().sendParticles(ParticleTypes.WITCH, e.getX(), e.getY(), e.getZ(), 20, 1.0D, 1.0D, 1.0D, 0.6D);
    }

    /** The original's bare thorns source: no attacker on it. */
    private DamageSource thorns() {
        return new DamageSource(level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.THORNS));
    }
}
