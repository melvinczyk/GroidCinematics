package com.groid.cinematics.added.kotm.kinghog;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * GROID: the Kinghog (Hog Kong of KOTM Kaiju Calamity, by kodyd). The original's attack clock, its weakness out of the Nether and its turning of everything nearby are kept. What only a
 * rider or owner could start goes to the AI: the feral beat, the roar key, the mount punch, the sprint, the trample. Not ported: taming, riding, sitting, the netherite skin (an item), the gauntlet drop.
 */
public class KinghogEntity extends KotmBeast {
    private static final int CYCLE = 381;
    /** The rider's bar filled by 0.1 a tick to 100: the beat waits as long. */
    private static final int RAGE_READY = 1000;
    private static final double CHARGE_FROM = 24.0D;

    private int clock;
    private int rage;
    private int forcedCharge;

    public KinghogEntity(EntityType<? extends KinghogEntity> type, Level level) {
        super(type, level);
        this.xpReward = 1962;
        this.setMaxUpStep(3.0F);
        this.moveControl = new com.groid.cinematics.added.kotm.SlowRotMoveControl(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.MAX_HEALTH, 950.0D).add(Attributes.ARMOR, 12.0D).add(Attributes.ATTACK_DAMAGE, 34.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D).add(Attributes.KNOCKBACK_RESISTANCE, 12.0D).add(Attributes.ATTACK_KNOCKBACK, 8.0D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("swing", this::swing);
        moves.put("roar", this::roar);
        moves.put("fling", this::fling);
        moves.put("ferral", this::ferral);
        moves.put("bellow", this::bellow);
        moves.put("beat", this::beat);
        moves.put("punch", this::punch);
        moves.put("charge", () -> forcedCharge = 40);
        moves.put("chest_beat", this::chestBeat);
    }

    /**
     * GROID: the brawler (docs/KOTM_OVERHAUL.md). Everything is its fists and its weight: a jab, cross, overhand chain, each a fist's own hit; a grab that beats
     * the target on the ground twice before throwing it; a bull rush that breaks soft walls and is stopped cold by hard ones (it sits stunned: the opening);
     * a pillar torn from the ground and thrown, which stands where it lands until one of its own blows shatters it; a chest beat that is a stack of rage each
     * time. Enraged, the rampage: three rushes on end.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("jab", 8, 7, 30, 13, this::jab).then("cross"));
        a.add(Attack.melee("cross", 9, 2, 50, 15, this::cross).then("overhand"));
        a.add(Attack.melee("overhand", 10, 3, 70, 36, this::overhand));
        a.add(Attack.melee("grab_beat", 7, 4, 150, 62, this::grabBeat));
        a.add(Attack.melee("fling", 7, 2, 80, 16, t -> { faceNow(t); fling(); }).then("bull_rush"));     // it throws you, then comes after you
        a.add(Attack.melee("swing", 8, 2, 50, 30, t -> { faceNow(t); swing(); }));
        a.add(Attack.melee("ferral", 10, 1, 200, 60, t -> ferral()));
        a.add(Attack.melee("chest_beat", 26, 3, 240, 44, t -> chestBeat()).when(t -> stacks < 4));
        a.add(Attack.ranged("bull_rush", 6, 48, 7, 110, 56, this::bullRush));
        a.add(Attack.ranged("pillar_toss", 9, 52, 5, 130, 38, this::pillarToss));
        a.add(Attack.ranged("rampage", 6, 48, 8, 320, 150, t -> { rampage = 2; bullRush(t); }).rage());
    }

    private int stacks, rush, stunned, rampage;
    private Vec3 rushDir = Vec3.ZERO;
    private final java.util.List<com.groid.cinematics.added.kotm.fx.KotmPropEntity> pillars = new java.util.ArrayList<>();

    @Override
    protected boolean brainFree() {
        return stunned <= 0 && rush <= 0;
    }

    /** Every chest beat makes every blow a tenth heavier. */
    @Override
    public float dmg(float base) {
        return super.dmg(base) * (1F + 0.1F * stacks);
    }

    /** Whoever is within {@code r} of a fist at ({@code fwd} ahead, {@code side} to its right, chest high) is struck and thrown ({@code out} along its facing, {@code up}). */
    private boolean fist(double fwd, double side, double r, float damage, double out, double up, double across) {
        Vec3 at = ahead(fwd, 3.5, side), dir = Vec3.directionFromRotation(0, yBodyRot), right = new Vec3(-dir.z, 0, dir.x);
        boolean any = false;
        for (LivingEntity v : KotmFx.around(level(), this, at, r)) {
            if (!KotmFx.hit(this, v, dmg(damage), true)) continue;
            fling(v, dir.x * out + right.x * across, up, dir.z * out + right.z * across);
            server().sendParticles(ParticleTypes.CRIT, v.getX(), v.getY() + 1, v.getZ(), 14, 0.4, 0.5, 0.4, 0.3);
            any = true;
        }
        sound(KinghogReg.HIT.get(), 1.5F);
        shatterNear(at, r + 1.5);
        return any;
    }

    private void jab(LivingEntity t) {
        faceNow(t);
        play("attack_1", 13);
        after(6, () -> fist(5, 1.5, 4.5, 20, 0.5, 0.15, 0));
    }

    private void cross(LivingEntity t) {
        faceNow(t);
        play("attack_3", 15);
        after(7, () -> fist(5, -1.5, 5, 26, 0.6, 0.3, 1.1));
    }

    /** Both fists from overhead (k_slam: down at 15): the ground breaks where they land, whoever is under them is driven into it. */
    private void overhand(LivingEntity t) {
        faceNow(t);
        play("k_slam", 36);
        root(30);
        after(15, () -> {
            Vec3 at = ahead(5, 0, 0);
            for (LivingEntity v : KotmFx.around(level(), this, at, 5.5)) {
                if (!KotmFx.hit(this, v, dmg(42), true)) continue;
                fling(v, 0, -1.2, 0);
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 4, false, false));     // knocked flat
            }
            KotmFx.crater(server(), at, 3.5, 16);
            KotmFx.shake(server(), at, 34, 1.4F, 16);
            sound(net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, 3F, 0.5F);
            shatterNear(at, 7);
        });
    }

    /**
     * Its grab, no other beast's: within reach it snatches the target up (k_grab), beats it on the ground twice, each a crater, and throws it. Out of
     * reach the hand closes on nothing and it is left open for the length of the move.
     */
    private void grabBeat(LivingEntity t) {
        faceNow(t);
        play("k_grab", 44);
        root(60);
        after(10, () -> {
            if (!t.isAlive() || distanceTo(t) - getBbWidth() * 0.5 > 6.5) return;
            sound(KinghogReg.HIT.get(), 2F);
            for (int i = 0; i < 44; i++) {
                int k = i;
                after(i, () -> {
                    if (!t.isAlive()) return;
                    double cyc = (k % 18) / 18.0;                              // up over 12 ticks, down in 6: twice
                    double up = k >= 36 ? 6 : cyc < 0.66 ? 1 + 6 * (cyc / 0.66) : 7 - 7 * ((cyc - 0.66) / 0.34);
                    Vec3 at = ahead(getBbWidth() * 0.5 + 2, Math.max(0.2, up), 0);
                    if (t instanceof net.minecraft.server.level.ServerPlayer sp) sp.connection.teleport(at.x, at.y, at.z, sp.getYRot(), sp.getXRot());
                    else t.setPos(at);
                    t.setDeltaMovement(Vec3.ZERO);
                    t.fallDistance = 0;
                    if (k == 17 || k == 35) {
                        KotmFx.hit(this, t, dmg(20), true);
                        Vec3 g = ahead(getBbWidth() * 0.5 + 2, 0, 0);
                        KotmFx.crater(server(), g, 2.2, 8);
                        KotmFx.shake(server(), g, 26, 1.1F, 10);
                        sound(net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, 2.5F, 0.7F);
                    }
                });
            }
            after(44, () -> {
                if (!t.isAlive()) return;
                play("attack_3", 15);
                KotmFx.hit(this, t, dmg(16), true);
                Vec3 d = Vec3.directionFromRotation(0, yBodyRot);
                fling(t, d.x * 3.2, 1.3, d.z * 3.2);
                sound(KinghogReg.ROAR.get(), 1.5F);
            });
        });
    }

    /** A stack of rage: heavier blows (dmg), a faster stride, and a shove to all who stand near. Four at most. */
    private void chestBeat() {
        play("k_beat", 44);
        root(44);
        sound(KinghogReg.ROAR.get(), 2F);
        for (int i = 0; i < 4; i++) after(7 + i * 8, () -> {
            sound(net.minecraft.sounds.SoundEvents.RAVAGER_STEP, 5F, 0.5F);
            KotmFx.shake(server(), position(), 30, 0.7F, 6);
            for (LivingEntity v : KotmFx.around(level(), this, position(), 9)) KotmFx.fling(v, position(), 0.9, 0.3);
        });
        after(40, () -> {
            stacks++;
            addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 600, stacks - 1, false, false));
        });
    }

    /**
     * The bull rush: a lane is warned, then it comes down it at a gallop for up to 44 ticks, turning hardly at all. Soft blocks break before it; whoever it
     * meets is struck and thrown aside; a wall it cannot break stops it, and it sits stunned for four seconds, every blow against it half again.
     */
    private void bullRush(LivingEntity t) {
        faceNow(t);
        rushDir = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize();
        play("k_lunge", 24);
        root(10);
        KotmFx.lane(this, position(), getYRot(), Math.min(48, distanceTo(t) + 14), 5.5, 10, palette());
        sound(KinghogReg.ROAR.get(), 1.5F);
        after(10, () -> { rush = 44; setSprinting(true); });
    }

    private void tickRush() {
        if (stunned > 0) {
            stunned--;
            root(2);
            if (stunned % 10 == 0) server().sendParticles(ParticleTypes.CRIT, getX(), getY() + getBbHeight() + 0.5, getZ(), 12, 1.2, 0.3, 1.2, 0.1);
            return;
        }
        if (rush <= 0) return;
        rush--;
        LivingEntity t = getTarget();
        if (t != null) {
            Vec3 want = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize();
            rushDir = rushDir.add(want.subtract(rushDir).scale(0.045)).normalize();
        }
        float yaw = (float) (Mth.atan2(rushDir.z, rushDir.x) * Mth.RAD_TO_DEG) - 90F;
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
        carve(3, 9, 3.0F);
        setDeltaMovement(rushDir.x * 1.15, getDeltaMovement().y, rushDir.z * 1.15);
        hasImpulse = true;
        Vec3 right = new Vec3(-rushDir.z, 0, rushDir.x);
        for (LivingEntity v : KotmFx.around(level(), this, ahead(3, 2, 0), 4)) {
            if (!KotmFx.hit(this, v, dmg(34), false)) continue;
            double side = (v.getX() - getX()) * right.x + (v.getZ() - getZ()) * right.z >= 0 ? 1 : -1;
            fling(v, rushDir.x * 1.2 + right.x * side * 1.4, 0.9, rushDir.z * 1.2 + right.z * side * 1.4);
        }
        shatterNear(ahead(3, 2, 0), 5);
        if (rush % 3 == 0) { sound(net.minecraft.sounds.SoundEvents.HOGLIN_STEP, 5F, 0.5F); KotmFx.shake(server(), position(), 22, 0.5F, 4); }
        if (horizontalCollision && rush < 40) {            // a wall the carve could not open
            rush = 0;
            rampage = 0;
            stunned = 80;
            setSprinting(false);
            play("sit", 80);
            sound(net.minecraft.sounds.SoundEvents.ANVIL_LAND, 4F, 0.4F);
            sound(KinghogReg.HURT.get(), 2F);
            KotmFx.shake(server(), position(), 40, 1.5F, 16);
            KotmFx.crater(server(), ahead(3.5, 1, 0), 2.5, 14);
            return;
        }
        if (rush == 0) {
            setSprinting(false);
            if (rampage > 0 && t != null && t.isAlive()) { rampage--; after(8, () -> bullRush(t)); }
        }
    }

    /**
     * Tears a pillar of blackstone out of the ground (k_throw: it leaves the hand at 22) and throws it end first. It strikes what it meets and stands where
     * it lands for 15 seconds, until a fist, an overhand or a rush of its own shatters it into shrapnel.
     */
    private void pillarToss(LivingEntity t) {
        faceNow(t);
        play("k_throw", 38);
        root(30);
        after(4, () -> KotmFx.crater(server(), ahead(3.5, 0, 1.5), 1.8, 10));
        after(22, () -> {
            if (!t.isAlive()) return;
            Vec3 from = ahead(2, 8, 0), to = t.position().subtract(from);
            double flight = Mth.clamp(to.horizontalDistance() / 1.5, 8, 26), g = 0.06;
            KotmFx.ring(this, t.position(), 3.5, (int) flight, palette());
            KotmFx.prop(this, "blackstone_pillar", from, 2.4F, (int) flight + 300).falling(g)
                    .motion(new Vec3(to.x / flight, (to.y + 0.5 * g * flight * flight) / flight, to.z / flight))
                    .hit(1.8, (p, e) -> { if (KotmFx.hit(this, e, dmg(36), false)) KotmFx.fling(e, p.position(), 1.6, 0.6); })
                    .land(p -> {
                        pillars.add(p);
                        for (LivingEntity v : KotmFx.around(level(), this, p.position(), 3.5)) if (KotmFx.hit(this, v, dmg(30), false)) KotmFx.fling(v, p.position(), 1.2, 0.5);
                        KotmFx.crater(server(), p.position(), 2, 8);
                        KotmFx.shake(server(), p.position(), 24, 0.9F, 10);
                        level().playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sounds.SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.4F);
                    });
            sound(KinghogReg.HIT.get(), 2F);
        });
    }

    /** A standing pillar within {@code r} of one of its blows bursts: stone thrown all round, shrapnel for whoever sheltered by it. */
    private void shatterNear(Vec3 at, double r) {
        pillars.removeIf(Entity::isRemoved);
        for (var p : new java.util.ArrayList<>(pillars)) {
            if (p.position().distanceToSqr(at) > r * r) continue;
            pillars.remove(p);
            Vec3 c = p.position();
            p.discard();
            BlockState stone = net.minecraft.world.level.block.Blocks.BLACKSTONE.defaultBlockState();
            for (int i = 0; i < 14; i++) KotmFx.debris(server(), c.add(0, 1 + random.nextDouble() * 3, 0), stone, new Vec3(random.nextGaussian() * 0.5, 0.3 + random.nextDouble() * 0.5, random.nextGaussian() * 0.5));
            for (LivingEntity v : KotmFx.around(level(), this, c, 6.5)) if (KotmFx.hit(this, v, dmg(26), true)) KotmFx.fling(v, c, 1.4, 0.5);
            level().playSound(null, c.x, c.y, c.z, net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.8F);
        }
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        return super.hurt(s, stunned > 0 ? amount * 1.5F : amount);
    }

    @Override
    public FxPalette palette() {
        return FxPalette.RED;
    }

    @Override
    protected String roarAnim() {
        return "roar";
    }

    @Override
    protected String defaultTexture() {
        return "kinghog";
    }

    @Override
    protected String walkAnim() {
        return "walk2";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (isSprinting()) return "run";
        if (!moving) return idleAnim();
        return isAggressive() ? "run" : walkAnim();
    }

    @Override
    protected String meleeAnim() {
        return "attack_1";
    }

    @Override
    protected double meleeReachSqr(LivingEntity target) {
        return 64.0D;
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        // the original's filter
        return s.is(DamageTypes.IN_FIRE) || s.is(DamageTypes.FALL) || s.is(DamageTypes.WITHER) || s.is(DamageTypes.WITHER_SKULL);
    }

    @Override
    public SoundEvent getAmbientSound() {
        return KinghogReg.IDLE.get();
    }

    @Override
    public SoundEvent getHurtSound(DamageSource ds) {
        return KinghogReg.HURT.get();
    }

    @Override
    public SoundEvent getDeathSound() {
        return KinghogReg.ROAR.get();
    }

    @Override
    public void playStepSound(BlockPos pos, BlockState block) {
        playSound(KinghogReg.STEP.get(), 0.15F, 1.0F);
    }

    /** Both sides, as the original's tick event: a player's view only turns from the client. */
    @Override
    public void aiStep() {
        super.aiStep();
        turnNearby();
    }

    /** Everything within 7.5 is turned while it comes on. The original's nextDouble(0.5, -0.5) always gives 0.5, so a steady drift and no shake: kept as it was. */
    private void turnNearby() {
        if (!(getDeltaMovement().x > 0.0D || getLookAngle().z > 0.0D)) return;
        for (Entity e : level().getEntitiesOfClass(Entity.class, new AABB(position(), position()).inflate(7.5D), e -> e != this && !e.isPassenger())) {
            if (e instanceof Player p && p.getAbilities().instabuild) continue;
            e.setYRot(e.getYRot() + 0.5F);
            e.setXRot(e.getXRot() + 0.5F);
            e.setYBodyRot(e.getYRot());
            e.setYHeadRot(e.getYRot());
            e.yRotO = e.getYRot();
            e.xRotO = e.getXRot();
            if (e instanceof LivingEntity l) {
                l.yBodyRotO = l.getYRot();
                l.yHeadRotO = l.getYRot();
            }
        }
    }

    @Override
    protected void combatTick(LivingEntity target) {
        homeGround();
        if (rage < RAGE_READY) rage++;
        if (isInWaterOrBubble()) addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 10, 1, false, false));
        tickRush();
        if (rush <= 0) charge(target);
        if (!isAggressive()) return;
        // the rider's hog_air template, 7 by 9 by 8, while it hunts: soft blocks only here
        if (tickCount % 10 == 0 && !isInWaterOrBubble()) carve(3, 9, 3.0F);
        // the original's clock runs while aggressive and holds its place when it is not
        clock = clock + 1 >= CYCLE ? 0 : clock + 1;
        if (legacyClock()) switch (clock) {
            case 48 -> swing();
            case 96 -> roar();
            case 126 -> fling();
            case 160, 360 -> punch();
            case 192 -> ferral();
            case 288 -> { if (rage >= RAGE_READY) beat(); else bellow(); }
            default -> {}
        }
    }

    /** Weak in the Overworld, and clean of weakness, poison and wither in the Nether. */
    private void homeGround() {
        if (level().dimension().equals(Level.OVERWORLD)) {
            addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 3, false, false));
        } else if (level().dimension().equals(Level.NETHER)) {
            removeEffect(MobEffects.WEAKNESS);
            removeEffect(MobEffects.POISON);
            removeEffect(MobEffects.WITHER);
        }
    }

    /** The rider's sprint key, its speed and the run loop: the AI takes it to close a long gap. */
    private void charge(LivingEntity target) {
        if (forcedCharge > 0) forcedCharge--;
        boolean far = isAggressive() && target != null && distanceToSqr(target) > CHARGE_FROM * CHARGE_FROM;
        boolean on = (far || forcedCharge > 0) && !hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
        if (on) addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 5, 5, false, false));
        if (on != isSprinting()) setSprinting(on);
    }

    /** The original's second swing is only this: the hit comes from the melee goal. */
    private void swing() {
        play("attack_2", 30);
        after(12, () -> sound(KinghogReg.HIT.get(), 1.0F));
    }

    private void roar() {
        play("roar", 40);
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 6, false, false));
        sound(KinghogReg.HIT.get(), 1.0F);
        sicken();
    }

    private void fling() {
        play("attack_3", 15);
        after(7, () -> {
            sound(KinghogReg.HIT.get(), 1.0F);
            LivingEntity t = getTarget();
            // the original had no reach check, and missed players (no velocity packet). With the packet the check is needed: its melee reach
            if (t == null || !t.isAlive() || distanceToSqr(t) > 64.0D) return;
            double dx = t.getX() - getX(), dz = t.getZ() - getZ(), dist = Math.sqrt(dx * dx + dz * dz);
            if (dist == 0.0D) dist = 0.1D;
            fling(t, dx * 3.0D / dist, 3.0D, dz * 3.0D / dist);
        });
    }

    private void ferral() {
        play("ferral", 60);
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 6, false, false));
        sound(KinghogReg.HIT.get(), 1.0F);
        sicken();
        after(10, this::tornado);
    }

    private void tornado() {
        ServerLevel s = server();
        double step = getBbHeight() / 100.0D, base = getBbWidth() / 2.0D;
        for (int i = 0; i < 100; i++) {
            double a = i * Math.PI / 8.0D, r = base + Math.sin(i * 0.3D) * 2.0D;
            s.sendParticles(random.nextBoolean() ? ParticleTypes.CRIMSON_SPORE : ParticleTypes.FLAME, getX() + Math.cos(a) * r, getY() + i * step, getZ() + Math.sin(a) * r, 2, 0.0D, 0.0D, 0.0D, 0.01D);
        }
    }

    /** The roar key: the same animation with the real roar, no more than that. */
    private void bellow() {
        play("ferral", 60);
        sound(KinghogReg.ROAR.get(), 1.0F);
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 8, false, false));
    }

    /** The owner's feral beat: the rage. Resistance 6 stops all damage for its 15 seconds, so the bar's wait is kept. */
    private void beat() {
        rage = 0;
        play("ferral", 60);
        sound(KinghogReg.ROAR.get(), 1.0F);
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 96, 6, false, false));
        after(10, () -> {
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 425, 3, false, false));
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 300, 5, false, true));
            ServerLevel s = server();
            double step = getBbHeight() / 60.0D;
            for (int i = 0; i < 60; i++) {
                double a = i * Math.PI / 6.0D, r = 3.0D + random.nextDouble() * 3.0D;
                s.sendParticles(random.nextBoolean() ? ParticleTypes.CRIMSON_SPORE : ParticleTypes.FLAME, getX() + Math.cos(a) * r, getY() + i * step, getZ() + Math.sin(a) * r, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        });
    }

    /** The rider's left click: a light blow to all around that draws other mobs on it. */
    private void punch() {
        play("attack_1", 13);
        for (LivingEntity t : around(10.0D)) {
            t.hurt(hit(), 8.0F);
            if (t instanceof Mob m) m.setTarget(this);
        }
    }

    private void sicken() {
        for (LivingEntity t : around(6.0D)) t.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 180, 1, false, false));
    }

    /** The original measures from the body's box, not from its feet as {@link #foes} does. */
    private List<LivingEntity> around(double grow) {
        return level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(grow), e -> e != this && !(e instanceof KotmBeast) && !e.isSpectator() && e.isAlive());
    }
}
