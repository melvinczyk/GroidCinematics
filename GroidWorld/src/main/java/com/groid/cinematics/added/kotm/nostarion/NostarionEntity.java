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
     * GROID: the combat brain's moves (KotmBeast.Attack): its own gore, punch and bellow; an antler charge and a rearing stomp of spikes up close; the mana beam, a blossom rain of lobbed petals and a leap at range; below half health, a bloom nova as a pink mushroom cloud. Animations: tools/gen_kotm_anims.py (k_*); effects: added/kotm/fx.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        // its own kit (2026-11-08): its own art (KotmPropEntity, tools/port_kotm_props.py); the shared moves below are rare fillers
        a.add(Attack.melee("antler_toss", 10, 9, 70, 30, t -> { play("k_lunge", 28); lungeAt(t, 8, 2.0, 3, 24); after(14, () -> { if (t.isAlive() && distanceTo(t) < getBbWidth() * 0.5 + 5) KotmFx.fling(t, position(), 1.0, 2.2); }); }));
        a.add(Attack.ranged("root_snare", 6, 44, 7, 150, 34, t -> rootSnare(t)));
        a.add(Attack.ranged("spring_bloom", 0, 40, 4, 260, 40, t -> { play("k_cast", 40); heal(getMaxHealth() * 0.03F); prop("nost/petal_sigil", onGround(position()), 7F, 0, 40, true); hitAt(position(), 10, dmg(14), 1.0, 0.4); }));
        a.add(Attack.ranged("eternal_spring", 0, 66, 7, 420, 80, t -> eternalSpring(t)).rage());
        // third wave: a stampede across the field, a mana black hole, a blink through a gate, a petal shield.
        a.add(Attack.ranged("stampede", 6, 44, 1, 170, 60, t -> { play("k_lunge", 24); for (int i = 0; i < 3; i++) after(i * 18, () -> { LivingEntity tt = getTarget(); if (tt != null) { play("k_lunge", 24); lungeAt(tt, 6, 2.6, 4, 28); } }); }));
        a.add(Attack.ranged("black_hole", 6, 44, 1, 260, 70, t -> { play("k_cast", 60); root(60); Vec3 c = t.position(); after(12, () -> KotmFx.vortex(this, c, 1.6F, 7, 0F, 52, dmg(10), palette())); for (int i = 0; i < 50; i += 2) after(12 + i, () -> { for (LivingEntity v : KotmFx.around(level(), this, c, 14)) { Vec3 d = c.subtract(v.position()); if (d.lengthSqr() > 2) { v.setDeltaMovement(v.getDeltaMovement().scale(0.5).add(d.normalize().scale(0.3))); v.hurtMarked = true; } } }); after(62, () -> KotmFx.blast(this, c, 7, dmg(44), false, palette())); }));
        a.add(Attack.ranged("gate_blink", 8, 60, 1, 180, 40, t -> { play("k_brace", 30); blink(t, 16, () -> { play("k_lunge", 24); lungeAt(t, 4, 1.8, 4, 30); }); }));
        a.add(Attack.ranged("petal_shield", 0, 64, 2, 400, 64, t -> { play("k_brace", 64); root(64); shield(60, 28); }).rage());
        // signature: the cherry grove. Cherry trunks erupt round the target, petals storm out in rings, mana falls from the sky.
        a.add(Attack.ranged("cherry_grove", 6, 44, 1, 140, 30, t -> move("k_stomp", 30, 12, () -> spikeCageOf(t, 7, 3.5F, 7, 26, net.minecraft.world.level.block.Blocks.CHERRY_LOG.defaultBlockState()))));
        a.add(Attack.melee("petal_storm", 14, 1, 130, 40, t -> { play("k_cast", 40); for (int i = 0; i < 3; i++) after(8 + i * 8, () -> { setYRot(getYRot() + 20); slashRing(10, 2, 8, 20); }); }));
        a.add(Attack.ranged("mana_fall", 8, 60, 1, 180, 50, t -> { play("k_cast", 50); skyBeams(t, 4, 5, 8, 1.2F, 46, 34); }));
        a.add(Attack.melee("gore", 8, 1, 40, 20, t -> { faceNow(t); gore(); }));
        a.add(Attack.melee("punch", 8, 1, 40, 20, t -> { faceNow(t); punch(); }));
        a.add(Attack.melee("rearing_stomp", 12, 1, 80, 30, t -> move("k_stomp", 30, 14, () -> { KotmFx.wave(this, position(), 18, 1.0, 2.4, dmg(24), palette()); spikeStar(5, 4, 2.4, 5, 22); })));
        a.add(Attack.ranged("antler_charge", 4, 26, 1, 90, 24, t -> { play("k_lunge", 24); lungeAt(t, 8, 2.3, 4.5, 34); }));
        a.add(Attack.ranged("mana_beam", 6, 56, 1, 200, 60, t -> { play("k_breath", 60); beamAt(3.0, 4.5, 14, 60, 1.2F, 56, 55, 2.2F); }));
        a.add(Attack.ranged("blossom_rain", 10, 60, 1, 160, 60, t -> { play("k_cast", 60); for (int i = 0; i < 4; i++) after(10 + i * 10, () -> lob(t, ahead(0, 8, 0), 3, 14, 0.9F, 16, 3.5F)); }));
        a.add(Attack.ranged("leap", 14, 44, 1, 180, 34, t -> move("k_leap", 32, 9, () -> leapAt(t, 10, 6, 38))));
        a.add(Attack.ranged("bellow", 0, 40, 1, 360, 80, t -> bellow()));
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
        return 1.0D;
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

    // ---- its own kit --------------------------------------------------------------------------------------------------------------------

    /** A sigil of blossom under the target; cherry vines whip up all round it and hold it. */
    private void rootSnare(LivingEntity t) {
        play("k_stomp", 30);
        Vec3 c = onGround(t.position());
        prop("nost/petal_sigil", c, 3.5F, 0, 40, true);
        for (int i = 0; i < 6; i++) { double a2 = Math.PI / 3 * i; Vec3 at = onGround(c.add(Math.cos(a2) * 3, 0, Math.sin(a2) * 3)); after(12 + i, () -> prop("nost/vine", at, 2.4F, (float) (-a2 * 180 / Math.PI) + 90, 50, false)); }
        after(16, () -> { hitAt(c, 3.5, dmg(16), 0, 0); for (LivingEntity v : KotmFx.around(level(), this, c, 3.5)) v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 60, 6)); });
    }

    /** The grove in full bloom: blossom sigils spread out in rings and cherry vines burst up through each, closing on the target. */
    private void eternalSpring(LivingEntity t) {
        play("k_cast", 80); root(70);
        prop("nost/petal_sigil", onGround(position()), 12F, 0, 80, true);
        for (int r = 0; r < 3; r++) { int rr = r; after(rr * 14, () -> { int n = 8 + rr * 4; for (int i = 0; i < n; i++) { double a2 = 2 * Math.PI * i / n; Vec3 at = onGround(position().add(Math.cos(a2) * (7 + rr * 6), 0, Math.sin(a2) * (7 + rr * 6))); prop("nost/vine", at, 3F, (float) (-a2 * 180 / Math.PI), 50, false); } hitAt(position(), 7 + rr * 6, dmg(20), 0.8, 1.0); }); }
        after(50, () -> { LivingEntity tt = getTarget(); if (tt != null) rootSnare(tt); });
    }

    @Override
    protected String[][] bodyBlows() {
        return new String[][] {
                {"antler_gore", "attack_1", "1.0", "0.5", "bite"},
                {"hoof_stomp", "attack_2", "1.0", "0.5", "slam"},
                {"rear_kick", "k_stomp", "1.5", "0.5", "around"}
        };
    }
}
