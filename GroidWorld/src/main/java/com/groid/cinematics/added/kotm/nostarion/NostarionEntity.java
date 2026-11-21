package com.groid.cinematics.added.kotm.nostarion;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.KotmSig;
import com.groid.cinematics.added.kotm.KotmStrike;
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
    // GROID: its own colours for its effects (vfx/kotm/nostarion/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0xFF9AD5; }

    @Override
    public int vfxTint2() { return 0x8CFF9A; }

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
        moves.put("stampede", () -> { LivingEntity t = getTarget(); if (t != null) stampede(t); });
        moves.put("groveburst", () -> { LivingEntity t = getTarget(); if (t != null) groveburst(t); });
        moves.put("bramble_wall", () -> { LivingEntity t = getTarget(); if (t != null) brambleWall(t); });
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
     * GROID: the grove (docs/beasts/KOTM.md): it plants the fight. Saplings it sets grow in eight seconds into cherry trees: each standing tree
     * mends it, and holds fast whoever stands under it. An axe fells a tree in three strokes (anything else in ten), and every tree felled staggers
     * it: the opening. Its antlers scoop and throw; roots hold the target until struck off; a bank of petals crosses the field and hides everything
     * in it. Enraged, it plants three at once.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(combo("quake", "g_quake", 0, 14, 7, 220, new double[] {0.5, 1.28, 2.31}, "root_burst", true, 1.0F, KotmBeast.CROWD | KotmBeast.PUNISH));
        a.add(combo("gore_combo", "g_gore", 0, 11, 6, 200, new double[] {0.5, 1.28, 1.96, 2.99}, null, false, 1.0F, KotmBeast.PUNISH));
        a.add(breath("grove_beam", 14, 60, 8, 260, 34, 56, 1.5F, 2.0F, 2.0F));
        a.add(Attack.ranged("stampede", 3, 22, 4, 300, 54, this::stampede).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("groveburst", 3, 16, 3, 300, 32, this::groveburst).tag(KotmBeast.CROWD));
        a.add(blow("gore", 3, 40, goreStrike()).when(t -> Math.abs(bearing(t)) < 45));       // GROID 0.206: its antlers' own band, on its pose's contact (it struck any range at once)
        a.add(blow("punch", 3, 30, hoofStrike()).when(t -> Math.abs(bearing(t)) < 60));
        a.add(Attack.melee("antler_toss", 9, 6, 60, 24, this::antlerToss).tag(KotmBeast.PUNISH|KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("sapling", 0, 60, 7, 160, 32, t -> plant(1)).when(t -> trees() < 5).tag(KotmBeast.GUARD));
        a.add(Attack.ranged("root_snare", 5, 44, 5, 180, 24, this::rootSnare).tag(KotmBeast.GAP));
        a.add(Attack.ranged("bramble_wall", 4, 30, 5, 320, 36, this::brambleWall).then("antler_toss").tag(KotmBeast.GAP));
        a.add(Attack.ranged("bellow", 0, 40, 1, 360, 80, t -> bellow()).tag(KotmBeast.GUARD|KotmBeast.CROWD));
        a.add(Attack.ranged("grove", 0, 60, 8, 300, 32, t -> plant(3)).when(t -> trees() < 4).rage());
    }

    private final List<com.groid.cinematics.added.kotm.fx.KotmPropEntity> grove = new ArrayList<>();
    private int reeling;

    @Override
    protected boolean brainFree() {
        return reeling <= 0;
    }

    private int trees() {
        grove.removeIf(net.minecraft.world.entity.Entity::isRemoved);
        return grove.size();
    }

    /**
     * Planting (k_plant: the hooves land at 14): {@code n} saplings set round it. Each grows for eight seconds, then stands for a minute: it
     * mends the Nostarion (a four-hundredth of its health a second) and whoever stands under it is held by the feet. Strokes against it within
     * three blocks fell it: three with an axe, ten without.
     */
    private void plant(int n) {
        play("k_plant", 32);
        root(28);
        after(14, () -> {
            KotmFx.shake(server(), position(), 20, 0.8F, 8);
            for (int i = 0; i < n; i++) {
                double an = random.nextDouble() * Math.PI * 2, rr = n == 1 ? 6 : 7 + random.nextDouble() * 5;
                Vec3 at = position().add(Math.cos(an) * rr, 0, Math.sin(an) * rr);
                Vec3 on = new Vec3(at.x, KotmFx.groundY(level(), at.x, getY() + 1, at.z), at.z);
                float[] hp = {30};
                boolean[] grown = {false};
                level().playSound(null, on.x, on.y, on.z, SoundEvents.CHERRY_SAPLING_PLACE, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.7F);
                var tree = KotmFx.prop(this, "cherry_tree", on, 4.5F, 160 + 1200).anim("grow").fixedFacing(random.nextFloat() * 360, 0);
                grove.add(tree);
                tree.tick(p -> {
                    if (hp[0] <= 0) return;
                    if (!grown[0] && p.tickCount >= 160) { grown[0] = true; p.anim("stand"); level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.CHERRY_LEAVES_PLACE, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.6F); }
                    for (LivingEntity v : KotmFx.around(level(), this, p.position(), 3.5)) {
                        if (v.swinging && v.swingTime == 1) {                 // a stroke at the trunk
                            boolean axe = v.getMainHandItem().is(ItemTags.AXES);
                            hp[0] -= axe ? 10 : 3;
                            level().playSound(null, p.getX(), p.getY(), p.getZ(), axe ? SoundEvents.AXE_STRIP : SoundEvents.WOOD_HIT, net.minecraft.sounds.SoundSource.HOSTILE, 2F, 0.8F);
                            fx("roots", on).send();
                            if (hp[0] <= 0) { fell(p); return; }
                        }
                        if (grown[0] && p.tickCount % 10 == 0) {
                            v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 14, 4, false, false));
                            server().sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.CHERRY_LOG.defaultBlockState()), v.getX(), v.getY() + 0.1, v.getZ(), 6, 0.3, 0.1, 0.3, 0.05);
                        }
                    }
                    if (grown[0] && p.tickCount % 20 == 0 && isAlive()) {
                        heal(getMaxHealth() / 400F);
                        server().sendParticles(ParticleTypes.CHERRY_LEAVES, p.getX(), p.getY() + 6, p.getZ(), 8, 2, 1, 2, 0);
                    }
                });
            }
        });
    }

    /** A tree of the grove felled: it falls where it stood and the Nostarion reels for two seconds, every blow counting half again. */
    private void fell(com.groid.cinematics.added.kotm.fx.KotmPropEntity tree) {
        grove.remove(tree);
        tree.anim("fall").life(tree.tickCount + 40);
        level().playSound(null, tree.getX(), tree.getY(), tree.getZ(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.6F);
        if (!isAlive()) return;
        reeling = 40;
        play("k_reel", 40);
        root(40);
        sound(SoundEvents.HORSE_HURT, 4F, 0.5F);
    }

    /** The antler toss (k_antler: the scoop lands at 10): whoever is before it within seven blocks is caught on the antlers and thrown straight up. */
    private void antlerToss(LivingEntity t) {
        fx("gore", position()).send();
        faceNow(t);
        play("k_antler", 24);
        root(20);
        after(10, () -> {
            sound(SoundEvents.GOAT_RAM_IMPACT, 4F, 0.5F);
            for (LivingEntity v : KotmFx.around(level(), this, ahead(4.5, 1.5, 0), 5)) {
                if (Math.abs(bearing(v)) > 60 || !KotmFx.hit(this, v, dmg(26), true)) continue;
                Vec3 f = Vec3.directionFromRotation(0, yBodyRot);
                fling(v, -f.x * 0.5, 1.5, -f.z * 0.5);              // up and over its back
            }
        });
    }

    /**
     * The root snare (k_snare: the hoof lands at 10): roots come up round the target and hold it for five seconds. Four strokes of anything in
     * the held one's hand, or one stroke of an axe by anyone beside them, break them.
     */
    /**
     * The bramble wall (k_rear): it rears and comes down on its forefeet, and a hedge of thorned cherry wood bursts up in an arc behind the target,
     * nine lengths of it round the far side, cutting off the way back. Walking into it tears and throws you back toward the stag, which comes on
     * with its antlers. It stands twelve seconds; an axe cuts a length down in two strokes, anything else in six.
     */
    private void brambleWall(LivingEntity t) {
        faceNow(t);
        play("k_rear", 36);
        root(30);
        sound(SoundEvents.RAVAGER_ROAR, 3F, 1.4F);
        after(16, () -> {
            KotmFx.shake(server(), position(), 30, 0.9F, 10);
            Vec3 c = t.position();
            double back = Math.atan2(c.z - getZ(), c.x - getX());
            for (int i = 0; i < 9; i++) {
                double an = back + Math.toRadians(-100 + 25 * i), r = 6;
                double x = c.x + Math.cos(an) * r, z = c.z + Math.sin(an) * r;
                Vec3 at = new Vec3(x, KotmFx.groundY(level(), x, c.y + 3, z), z);
                after(Math.abs(i - 4) * 2, () -> bramble(at, c));
            }
        });
    }

    private void bramble(Vec3 at, Vec3 c) {
        Vec3 in = new Vec3(c.x - at.x, 0, c.z - at.z).normalize();
        int[] hp = {6};
        level().playSound(null, at.x, at.y, at.z, SoundEvents.ROOTS_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.5F);
        fx("roots", at).send();
        for (LivingEntity v : KotmFx.around(level(), this, at, 2)) if (KotmFx.hit(this, v, dmg(14), false)) v.setDeltaMovement(in.x * 0.8, 0.9, in.z * 0.8);
        KotmFx.prop(this, "bramble", at, 2.2F, 240).anim("grow").fixedFacing((float) (Mth.atan2(in.x, in.z) * Mth.RAD_TO_DEG), 0).tick(p -> {
            if (p.tickCount == 14) p.anim("stir");
            for (LivingEntity v : KotmFx.around(level(), this, at.add(0, 1, 0), 2.2)) {
                if (v.swinging && v.swingTime == 1) {
                    hp[0] -= v.getMainHandItem().is(ItemTags.AXES) ? 3 : 1;
                    level().playSound(null, at.x, at.y, at.z, SoundEvents.CHERRY_WOOD_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 2F, 0.8F);
                    if (hp[0] <= 0) {
                        server().sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.CHERRY_LOG.defaultBlockState()), at.x, at.y + 1.5, at.z, 40, 1.2, 1, 1.2, 0.1);
                        p.discard();
                        return;
                    }
                }
                if (p.tickCount % 10 == 0) KotmFx.hit(this, v, dmg(6), true);
                Vec3 d = new Vec3(v.getX() - at.x, 0, v.getZ() - at.z);
                Vec3 push = d.dot(in) >= 0 ? in : in.scale(-1);     // thrown back to the side it came from
                v.setDeltaMovement(push.x * 0.7, 0.25, push.z * 0.7);
                v.hurtMarked = true;
                v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 30, 2));
            }
        });
    }

    private void rootSnare(LivingEntity t) {
        faceNow(t);
        play("k_snare", 24);
        root(20);
        Vec3 where = t.position();
        KotmFx.ring(this, where, 2.2, 10, palette());
        after(10, () -> {
            if (!t.isAlive() || t.position().distanceToSqr(where) > 2.6 * 2.6) return;      // stepped out of the ring in time
            Vec3 at = new Vec3(t.getX(), KotmFx.groundY(level(), t.getX(), t.getY(), t.getZ()), t.getZ());
            int[] left = {4};
            level().playSound(null, at.x, at.y, at.z, SoundEvents.ROOTS_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.6F);
            KotmFx.hit(this, t, dmg(10), true);
            KotmFx.prop(this, "root_snare", at, 2.6F, 100).anim("hold").fixedFacing(0, 0).tick(p -> {
                if (!t.isAlive()) { p.discard(); return; }
                if (t.position().distanceToSqr(at) > 0.04) {
                    if (t instanceof net.minecraft.server.level.ServerPlayer sp) sp.connection.teleport(at.x, at.y, at.z, sp.getYRot(), sp.getXRot());
                    else t.setPos(at);
                }
                t.setDeltaMovement(Vec3.ZERO);
                if (t.swinging && t.swingTime == 1) left[0]--;
                for (LivingEntity v : KotmFx.around(level(), this, at, 3)) if (v != t && v.swinging && v.swingTime == 1 && v.getMainHandItem().is(ItemTags.AXES)) left[0] = 0;
                if (p.tickCount % 20 == 10) KotmFx.hit(this, t, dmg(5), true);
                if (left[0] <= 0) {
                    level().playSound(null, at.x, at.y, at.z, SoundEvents.ROOTS_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 1.2F);
                    server().sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.CHERRY_LOG.defaultBlockState()), at.x, at.y + 0.8, at.z, 30, 0.6, 0.6, 0.6, 0.1);
                    p.discard();
                }
            });
        });
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        return super.hurt(s, reeling > 0 ? amount * 1.5F : amount);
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
    protected String stompAnim() {
        return "k_stomp";   // GROID 0.205: its body check for whoever is in under it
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
        axeGrudge();
        if (reeling > 0) reeling--;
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
        fx("gore", position()).send();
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
        fx("heal", e.position()).send();
    }

    /** The original's bare thorns source: no attacker on it. */
    private DamageSource thorns() {
        return new DamageSource(level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.THORNS));
    }

    // ---- GROID 0.206: its blows from the body (docs/beasts/KOTM.md "Round five") --------------------------------------------------------------

    /** attack_2: the antlers driven into what is before it (its contact, tick 7). */
    private KotmStrike goreStrike() {
        return KotmStrike.of("attack_2", 20, 7).band(-35, 35, 0, 8.5, -1, 7).live(2, false).damage(36).pierce().knock(1.6, 0.6, false).track(14, 0).step(0.35, 3, 4)
                .onContact(b -> sound(NostarionReg.HIT.get(), 1.0F));
    }

    /** attack_1: a forehoof struck down before it (tick 8). */
    private KotmStrike hoofStrike() {
        return KotmStrike.of("attack_1", 20, 8).band(-45, 45, 0, 7.5, -1, 5).live(2, false).damage(22).knock(1.0, 0.3, false).track(14, 0)
                .onContact(b -> sound(NostarionReg.HIT.get(), 1.0F, 1.2F));
    }

    /** In under it or at it: it rears and brings both forehooves down all round it (k_rear lands at 16). */
    @Override
    protected void answerHug(LivingEntity t, boolean behind) {
        strike(t, KotmStrike.of("k_rear", 36, 15).band(-180, 180, 0, 7, -1, 6).live(2, false).damage(30).knock(1.8, 0.7, false).track(0, 0).impact("blast", 1.0F)
                .onContact(b -> sound(SoundEvents.GENERIC_EXPLODE, 2F, 0.8F)));
    }

    /** Stampede: it rears and the roots answer: a burst at its feet, a lane of them tearing out ahead, and a great one under the quarry. (clip g_stampede, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void stampede(LivingEntity t) {
        faceNow(t);
        play("g_stampede", 54);
        root(52);
        after(15, () -> { KotmSig.slam(this, ahead(4, 0, 0), 6, 34, "root_burst", 1.0F, 1.2, 0.8); });
        after(31, () -> { KotmSig.lane(this, 0, 20, 4, 2, 0, "root_burst", 1.0F, 2.6, 28); });
        after(46, () -> { KotmSig.slam(this, ahead(5, 0, 0), 9, 48, "root_burst", 1.6F, 1.6, 1.0); });
    }

    /** Grove Burst: roots erupt in a ring round it, then in a wider ring and under the quarry. (clip g_groveburst, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void groveburst(LivingEntity t) {
        faceNow(t);
        play("g_groveburst", 32);
        root(30);
        after(10, () -> { KotmSig.ring(this, 8, 4, 0, 1, "root_burst", 0.9F, 3, 26); });
        after(25, () -> { KotmSig.ring(this, 12, 8, 0, 1, "root_burst", 1.2F, 3, 30);KotmSig.rain(this, t.position(), 6, 6, 0, 2, null, "root_burst", 1.0F, 2.6, 24); });
    }
}
