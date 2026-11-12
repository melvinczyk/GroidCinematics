package com.groid.cinematics.added.kotm.grumpzilla;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.SlowRotMoveControl;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: Grumpzilla (KOTM Kaiju Chronicles), from its hostile form BossGrumpzilla. The attack clock, the atomic breath, the echo beam, the sculk corruption and the night strength are kept,
 * every block change under mobGriefing. The rider's roar and sprint are given to the AI. Not ported: taming, riding, sitting, rival targeting, the Grumpy baby and its growth, the hide drop.
 */
public class GrumpzillaEntity extends KotmBeast {
    // GROID: its own colours for its effects (vfx/kotm/grumpzilla/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0x2FE6D8; }

    @Override
    public int vfxTint2() { return 0xA8FFF4; }

    // the original reset at 430, so its attack_4 on 477 never ran: the clock now reaches it, one tick after the beam ends
    private static final int CYCLE = 478;
    private static final int BEAM_TICKS = 95;
    private static final int BEAM_CHARGE = 10;
    private static final double SPRINT_FROM = 32.0D;

    private int clock;
    private boolean beamActive;
    private int beamTimer;
    private int beamCharge;
    private int sprintTicks;

    public GrumpzillaEntity(EntityType<? extends GrumpzillaEntity> type, Level level) {
        super(type, level);
        this.xpReward = 1954;
        this.moveControl = new SlowRotMoveControl(this);
        this.setMaxUpStep(4.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.25D).add(Attributes.MAX_HEALTH, 1250.0D).add(Attributes.ARMOR, 20.0D).add(Attributes.ATTACK_DAMAGE, 38.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D).add(Attributes.KNOCKBACK_RESISTANCE, 10.0D).add(Attributes.ATTACK_KNOCKBACK, 8.0D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("smash", this::smash);
        moves.put("sculk_bells", () -> { LivingEntity t = getTarget(); if (t != null) sowBells(t); });
        moves.put("crush", this::crush);
        moves.put("shove", this::shove);
        moves.put("roar", this::roar);
        moves.put("bellow", this::bellow);
        moves.put("atomic", this::atomic);
        moves.put("breath", this::breath);
        moves.put("beam", this::riderBeam);
        moves.put("sprint", () -> sprintTicks = 100);
    }

    /**
     * GROID: the thing that hears you (docs/KOTM_OVERHAUL.md). Its own blows in front; its tail for whoever is at its flank or behind, on that side; its
     * tongue for whoever stands off, reeled into the bite; the atomic breath, whose charge can be broken; a blackout roar. It listens the whole time
     * ({@link #listen}): running and jumping near it draw a sonic boom to the sound. Enraged, the original's echo beam and breath together.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("smash", 8, 4, 40, 20, t -> { faceNow(t); smash(); bite(t, 10, 30, 7.5); }).when(this::ahead).then("crush"));
        a.add(Attack.melee("crush", 8, 3, 60, 25, t -> { faceNow(t); crush(); bite(t, 12, 36, 7.5); }).when(this::ahead).then("shove").tag(KotmBeast.PUNISH));
        a.add(Attack.melee("shove", 8, 3, 70, 25, t -> { faceNow(t); shove(); }).when(this::ahead).tag(KotmBeast.GUARD));
        a.add(Attack.melee("tail_right", 17, 12, 50, 30, t -> tail(1)).when(t -> bearing(t) > 65).tag(KotmBeast.CROWD));
        a.add(Attack.melee("tail_left", 17, 12, 50, 30, t -> tail(-1)).when(t -> bearing(t) < -65).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("tongue_lash", 7, 19, 7, 110, 36, this::tongue).when(this::ahead).tag(KotmBeast.GAP));
        a.add(Attack.ranged("atomic_breath", 6, 60, 6, 200, 98, this::breathAttack).tag(KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("sculk_bells", 5, 40, 5, 360, 40, this::sowBells).when(t -> { bells.removeIf(b -> b.isRemoved()); return bells.size() < 2; }));
        a.add(Attack.ranged("blackout", 0, 48, 3, 420, 60, t -> blackout()).when(t -> blackout <= 0).tag(KotmBeast.GUARD));
        a.add(Attack.ranged("echo_breath", 0, 64, 6, 380, 120, t -> { faceNow(t); atomic(); }).rage());
    }

    private int noise, deaf, blackout, charging, staggered;
    private float chargeHurt;
    private com.groid.cinematics.added.kotm.fx.KotmBeamEntity breathBeam;

    private boolean ahead(LivingEntity t) {
        return Math.abs(bearing(t)) < 70;
    }

    @Override
    protected boolean brainFree() {
        return staggered <= 0;
    }

    /** The blow of one of its own swings (the originals were poses over the melee goal): whoever is before its chest {@code at} ticks in. */
    private void bite(LivingEntity t, int at, float damage, double reach) {
        after(at, () -> {
            for (LivingEntity v : KotmFx.around(level(), this, ahead(5.5, 2, 0), reach)) if (KotmFx.hit(this, v, dmg(damage), false)) KotmFx.fling(v, position(), 1.0, 0.35);
        });
    }

    /**
     * The tail brought round one flank (k_tail_l / k_tail_r: it lands at 12 ticks). It is 16 blocks of tail: everything on that side of it out to 17, from
     * its flank round to behind, is struck and thrown the way the tail travels; the ground it rakes is thrown up.
     */
    private void tail(int side) {
        play(side > 0 ? "k_tail_r" : "k_tail_l", 30);
        root(24);
        sound(GrumpzillaReg.HIT.get(), 2F, 0.4F);
        after(12, () -> {
            Vec3 fwd = Vec3.directionFromRotation(0, yBodyRot);
            for (LivingEntity v : foes(18)) {
                float b = bearing(v) * side;
                if (b < 40 || v.getY() - getY() > 5) continue;
                if (!KotmFx.hit(this, v, dmg(34), true)) continue;
                fling(v, fwd.x * 2.2, 0.9, fwd.z * 2.2);        // the tip is coming forward when it meets them
            }
            for (int i = 0; i < 9; i++) {
                double ang = Math.toRadians(yBodyRot + side * (100 + i * 8)), r = 6 + i * 1.2;
                Vec3 at = position().add(-Math.sin(ang) * r, 0, Math.cos(ang) * r);
                KotmFx.debris(server(), at.add(0, 0.6, 0), KotmFx.ground(level(), at), new Vec3(fwd.x * 0.4, 0.5 + random.nextDouble() * 0.3, fwd.z * 0.4));
            }
            KotmFx.shake(server(), position(), 34, 1.0F, 10);
            sound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP, 5F, 0.4F);
        });
    }

    /**
     * The tongue (k_tongue: out by 13 ticks, reeling from 16 to 26, the jaws shut at 28). It goes down the line to where the target stood when the mouth
     * opened: step off that line and it misses. Caught, the target is drawn in under the jaws and bitten.
     */
    private void tongue(LivingEntity t) {
        faceNow(t);
        play("k_tongue", 36);
        root(34);
        Vec3 mark = t.position();
        KotmFx.lane(this, position(), getYRot(), Math.min(21, distanceTo(t) + 3), 2.2, 11, palette());
        sound(net.minecraft.sounds.SoundEvents.FROG_TONGUE, 6F, 0.4F);
        after(12, () -> {
            if (!t.isAlive() || t.position().distanceToSqr(mark) > 3.5 * 3.5 || distanceTo(t) > 23) return;
            sound(net.minecraft.sounds.SoundEvents.SLIME_ATTACK, 4F, 0.5F);
            KotmFx.hit(this, t, dmg(10), true);
            Vec3 from = t.position();
            for (int i = 0; i <= 12; i++) {
                int k = i;
                after(3 + i, () -> {
                    if (!t.isAlive()) return;
                    Vec3 to = ahead(6, 0.4, 0), at = from.add(to.subtract(from).scale(k / 12.0)).add(0, Math.sin(k / 12.0 * Math.PI) * 2.5, 0);
                    if (t instanceof net.minecraft.server.level.ServerPlayer sp) sp.connection.teleport(at.x, at.y, at.z, sp.getYRot(), sp.getXRot());
                    else t.setPos(at);
                    t.setDeltaMovement(Vec3.ZERO);
                    t.fallDistance = 0;
                });
            }
            after(17, () -> {
                if (!t.isAlive() || distanceTo(t) > 11) return;
                KotmFx.hit(this, t, dmg(40), true);
                KotmFx.fling(t, position(), 1.6, 0.6);
                sound(net.minecraft.sounds.SoundEvents.EVOKER_FANGS_ATTACK, 5F, 0.4F);
                fx("tongue", ahead(4, 7, 0)).to(t).send();
            });
        });
    }

    /**
     * The atomic breath, with a way in: for the second and a half it charges, 45 damage dealt to it breaks the breath in its throat and it reels for
     * three seconds (k_stagger), hurt half again.
     */
    private void breathAttack(LivingEntity t) {
        faceNow(t);
        play("k_breath", 98);
        root(98);
        charging = 30;
        chargeHurt = 0;
        sound(net.minecraft.sounds.SoundEvents.WARDEN_SONIC_CHARGE, 6F, 0.5F);
        breathBeam = KotmFx.beam(this, 4.2, 7.6, 30, 98, 1.6F, 64, dmg(70), 1.7F, palette());
        fxOn("dorsal", -2, 6, 0).send();      // the plates light front to back
        after(30, () -> { if (staggered <= 0) sound(GrumpzillaReg.ROAR.get(), 4F, 0.8F); });
    }

    private void stagger() {
        charging = 0;
        staggered = 60;
        if (breathBeam != null) breathBeam.discard();
        breathBeam = null;
        play("k_stagger", 60);
        root(60);
        sound(GrumpzillaReg.HURT.get(), 4F, 0.5F);
        sound(net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, 3F, 1.4F);
        Vec3 m = ahead(4.2, 8, 0);
        fx("blast", m).scale(1.2).send();
    }

    /** The light goes out for all within 40 for 12 seconds, and for that long it hears twice as well. */
    private void blackout() {
        fxOn("blackout", 0, 4, 0).send();
        play("roar", 60);
        root(40);
        blackout = 240;
        sound(net.minecraft.sounds.SoundEvents.WARDEN_ROAR, 6F, 0.5F);
        for (LivingEntity v : KotmFx.around(level(), this, position(), 40)) v.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 240, 0, false, false));
    }

    /**
     * It listens. A target within 40 that sprints, jumps or lands a blow makes noise; sneaking and standing let it fade. Enough of it (a second and a half
     * of running; half that in the blackout) and it turns its head to the sound: a sonic boom to where the noise was, through walls, a second later.
     */
    private void listen(LivingEntity t) {
        if (blackout > 0) blackout--;
        if (charging > 0) charging--;
        if (staggered > 0) staggered--;
        if (deaf > 0) { deaf--; return; }
        if (t == null || !t.isAlive() || distanceTo(t) > 40) { noise = 0; return; }
        boolean loud = !t.isShiftKeyDown() && (t.isSprinting() || (!t.onGround() && t.getDeltaMovement().y > 0.1) || t.swinging);
        noise = loud ? noise + 1 : Math.max(0, noise - 2);
        if (noise < (blackout > 0 ? 15 : 30) || isActing() || staggered > 0) return;
        noise = 0;
        deaf = 90;
        Vec3 heard = t.getBoundingBox().getCenter();
        sound(net.minecraft.sounds.SoundEvents.WARDEN_SONIC_CHARGE, 6F, 1.0F);
        lookAt(t, 180, 90);
        level().playSound(null, heard.x, heard.y, heard.z, net.minecraft.sounds.SoundEvents.SCULK_CLICKING, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.6F);
        KotmFx.ring(this, new Vec3(heard.x, KotmFx.groundY(level(), heard.x, heard.y, heard.z), heard.z), 3.5, 20, palette());
        after(20, () -> {
            Vec3 from = ahead(4.2, 8, 0), d = heard.subtract(from);
            int n = (int) Math.ceil(d.length() / 1.5);
            for (int i = 1; i <= n; i++) {
                Vec3 at = from.add(d.scale(i / (double) n));
                fx("echo", at).send();
            }
            sound(net.minecraft.sounds.SoundEvents.WARDEN_SONIC_BOOM, 6F, 0.8F);
            for (LivingEntity v : KotmFx.around(level(), this, heard, 3.5)) {
                if (!KotmFx.hit(this, v, dmg(30), true)) continue;
                KotmFx.fling(v, from, 1.8, 0.6);
            }
        });
    }

    private final List<com.groid.cinematics.added.kotm.fx.KotmPropEntity> bells = new java.util.ArrayList<>();

    /**
     * Sculk bells: it drives its fists into the ground (k_sow) and three bells of sculk come up round the target, one between them. Each listens
     * for twenty seconds: whoever runs, jumps or swings within seven blocks of one sets it ringing, and a moment later it shrieks at them
     * itself, and the Grumpzilla turns to the sound. Three blows beside a bell break it; sneaking past one is safe.
     */
    private void sowBells(LivingEntity t) {
        faceNow(t);
        play("k_sow", 36);
        root(36);
        sound(net.minecraft.sounds.SoundEvents.SCULK_SHRIEKER_SHRIEK, 5F, 0.5F);
        after(13, () -> {
            KotmFx.shake(server(), position(), 24, 0.6F, 10);
            Vec3 c = t.position();
            double base = Math.atan2(getZ() - c.z, getX() - c.x);
            for (int i = 0; i < 3; i++) {
                double an = base + Math.PI * 2 * i / 3 + (random.nextDouble() - 0.5) * 0.5, r = i == 0 ? 5 : 8;
                double x = c.x + Math.cos(an) * r, z = c.z + Math.sin(an) * r;
                bell(new Vec3(x, KotmFx.groundY(level(), x, c.y + 2, z), z), i * 4);
            }
        });
    }

    private void bell(Vec3 at, int delay) {
        after(delay, () -> {
            fx("hit", at.add(0, 0.5, 0)).dir(new Vec3(0, 1, 0)).send();
            level().playSound(null, at.x, at.y, at.z, net.minecraft.sounds.SoundEvents.SCULK_CATALYST_BLOOM, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.6F);
            int[] st = {3, 0, 0};          // blows left, ringing (ticks to the shriek), rest
            LivingEntity[] heard = {null};
            var b = KotmFx.prop(this, "sculk_bell", at, 2.4F, 400).anim("listen").fixedFacing(random.nextFloat() * 360, 0);
            b.tick(p -> {
                if (p.tickCount % 10 == 0) server().sendParticles(ParticleTypes.SCULK_CHARGE_POP, p.getX(), p.getY() + 0.3, p.getZ(), 4, 1.2, 0.1, 1.2, 0.01);
                for (LivingEntity v : KotmFx.around(level(), this, p.position(), 2.6)) {
                    if (!(v.swinging && v.swingTime == 1)) continue;
                    level().playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sounds.SoundEvents.SCULK_SENSOR_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.8F);
                    if (--st[0] <= 0) {
                        server().sendParticles(ParticleTypes.SCULK_SOUL, p.getX(), p.getY() + 1, p.getZ(), 30, 0.5, 0.8, 0.5, 0.1);
                        bells.remove(p);
                        p.discard();
                        return;
                    }
                    st[1] = 0;
                    p.anim("listen");
                }
                if (st[2] > 0) st[2]--;
                if (st[1] > 0) {
                    if (--st[1] == 0 && heard[0] != null) shriek(p, heard[0]);
                    return;
                }
                if (st[2] > 0) return;
                for (LivingEntity v : KotmFx.around(level(), this, p.position(), 7)) {
                    if (v.isShiftKeyDown() || !(v.isSprinting() || (!v.onGround() && v.getDeltaMovement().y > 0.1) || (v.swinging && v.swingTime == 1))) continue;
                    heard[0] = v;
                    st[1] = 14;
                    st[2] = 50;
                    p.anim("ring");
                    level().playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sounds.SoundEvents.SCULK_SHRIEKER_SHRIEK, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 1.2F);
                    if (!isActing()) lookAt(v, 180, 90);
                    break;
                }
            }).end(p -> { bells.remove(p); server().sendParticles(ParticleTypes.SCULK_SOUL, p.getX(), p.getY() + 1, p.getZ(), 12, 0.4, 0.6, 0.4, 0.05); p.discard(); });
            bells.add(b);
        });
    }

    /** A bell's shriek: a line of sonic rings from its mouth to where the sound was, harming whoever is on it. */
    private void shriek(com.groid.cinematics.added.kotm.fx.KotmPropEntity p, LivingEntity v) {
        p.anim("listen");
        Vec3 from = p.position().add(0, 2.4, 0), to = v.getBoundingBox().getCenter(), d = to.subtract(from);
        int n = Math.max(1, (int) Math.ceil(d.length() / 1.2));
        for (int i = 1; i <= n; i++) {
            Vec3 at = from.add(d.scale(i / (double) n));
            fx("echo", at).send();
        }
        level().playSound(null, from.x, from.y, from.z, net.minecraft.sounds.SoundEvents.WARDEN_SONIC_BOOM, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 1.3F);
        for (LivingEntity e : KotmFx.around(level(), this, to, 1.8)) if (KotmFx.hit(this, e, dmg(16), true)) KotmFx.fling(e, from, 1.0, 0.4);
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        boolean r = super.hurt(s, staggered > 0 ? amount * 1.5F : amount);
        if (r && !level().isClientSide && charging > 0 && (chargeHurt += amount) >= 45) stagger();
        return r;
    }

    @Override
    public FxPalette palette() {
        return FxPalette.BLUE;
    }

    @Override
    protected String roarAnim() {
        return "roar";
    }

    @Override
    protected String defaultTexture() {
        return "grumpzilla";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (!moving) return idleAnim();
        return isAggressive() || isSprinting() ? "run" : walkAnim();
    }

    @Override
    protected String deathAnim() {
        return "roar";
    }

    @Override
    protected int deathTicks() {
        return 20;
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
    protected BossEvent.BossBarColor barColor() {
        return BossEvent.BossBarColor.BLUE;
    }

    @Override
    protected double meleeSpeed() {
        return 1.4D;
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
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        // the original's filter
        return s.is(DamageTypes.IN_FIRE) || s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.DROWN) || s.is(DamageTypes.FALLING_ANVIL);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return GrumpzillaReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return GrumpzillaReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return GrumpzillaReg.ROAR.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        playSound(GrumpzillaReg.WALK.get(), 0.15F, 1.0F);
    }

    /** The tameable form's entrance (the boss form had none): no root, it walks while it roars, as there. */
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data, CompoundTag tag) {
        SpawnGroupData d = super.finalizeSpawn(world, difficulty, reason, data, tag);
        play("roar", 80);
        sound(SoundEvents.WARDEN_ROAR, 1.0F);
        return d;
    }

    @Override
    protected void combatTick(LivingEntity target) {
        passives();
        listen(target);
        tickSprint(target);
        tickBeam();
    }

    /** GrumpIdle and the walking procedure: regeneration, strength by night, dolphin's grace, the body clearing its way, the ground going to sculk. */
    private void passives() {
        if (tickCount % 60 == 0) addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1, false, false));
        if (level().isDay()) removeEffect(MobEffects.DAMAGE_BOOST);
        else if (tickCount % 20 == 0 || !hasEffect(MobEffects.DAMAGE_BOOST)) addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 1, false, false));
        if (isInWaterOrBubble()) addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 100, 3, false, false));
        // the original's grumpair template: 9 wide, 10 tall of air every tick; soft blocks every half second here
        else if (tickCount % 10 == 0) carve(4, 10, 3.0F);
        if (tickCount % 25 == 0) corrupt();
    }

    private boolean griefing() {
        return level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    /** What none of its sculk may replace. The wither tag holds the bedrock of the original's list and the other blocks that must never go. */
    private static boolean hardened(BlockState s) {
        return s.isAir() || s.is(BlockTags.WITHER_IMMUNE) || s.is(Blocks.OBSIDIAN) || s.is(Blocks.CRYING_OBSIDIAN);
    }

    private void corrupt() {
        if (!griefing()) return;
        ServerLevel s = server();
        BlockPos base = blockPosition();
        for (int i = 0; i < 20; i++) {
            BlockPos p = base.offset(random.nextInt(17) - 8, random.nextInt(3) - 1, random.nextInt(17) - 8);
            BlockState state = s.getBlockState(p);
            if (hardened(state) || !state.getFluidState().isEmpty() || state.is(Blocks.SCULK) || state.is(Blocks.SCULK_CATALYST)) continue;
            // GROID: catalysts kept rare (2 in 100): each one runs vanilla sculk spreading on every death near it, and at the original's 30 in 100 a
            // fought-over field stalled the server for seconds at a time (seen in the kotmall films, 2026-11-10)
            s.setBlock(p, random.nextInt(100) < 98 ? Blocks.SCULK.defaultBlockState() : Blocks.SCULK_CATALYST.defaultBlockState(), 3);
            double px = p.getX() + 0.5D + (random.nextDouble() - 0.5D), py = p.getY() + 0.5D + (random.nextDouble() - 0.5D), pz = p.getZ() + 0.5D + (random.nextDouble() - 0.5D);
            s.sendParticles(ParticleTypes.SCULK_SOUL, px, py, pz, 4, 0.2D, 0.2D, 0.2D, 0.02D);
            s.sendParticles(ParticleTypes.SOUL, px, py, pz, 3, 0.15D, 0.15D, 0.15D, 0.03D);
            if (random.nextFloat() < 0.3F) s.sendParticles(ParticleTypes.ASH, px, py, pz, 3, 0.25D, 0.2D, 0.25D, 0.02D);
        }
    }

    /** The rider's sprint key, given to the AI: its speed V and sprint flag, to close on a far target. */
    private void tickSprint(LivingEntity target) {
        if (target != null && target.isAlive() && isAggressive() && !hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && distanceTo(target) > SPRINT_FROM) sprintTicks = Math.max(sprintTicks, 5);
        if (sprintTicks > 0) {
            sprintTicks--;
            addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 5, 5, false, false));
            setSprinting(true);
        } else if (isSprinting()) {
            setSprinting(false);
        }
    }

    private void slowed(int ticks, int amplifier) {
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, amplifier, false, false));
    }

    private void smash() {
        play("attack_2", 20);
        slowed(24, 6);
        fx("blast", position()).scale(0.9).send();
        sound(GrumpzillaReg.HIT.get(), 1.0F, 0.5F);
    }

    private void crush() {
        play("attack_3", 25);
        slowed(30, 1);
        fx("blast", position()).scale(1.1).send();
        sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.0F, 0.5F);
    }

    private void shove() {
        play("attack_4", 25);
        slowed(24, 6);
        double x = getX(), y = getY(), z = getZ();
        fx("blast", position()).scale(0.8).send();
        sound(GrumpzillaReg.HIT.get(), 1.0F, 0.5F);
        AABB box = new AABB(x - 6.0D, y, z - 6.0D, x + 6.0D, y + 3.0D, z + 6.0D);
        for (LivingEntity t : foes(6.0D)) {
            if (!t.getBoundingBox().intersects(box)) continue;
            Vec3 knock = new Vec3(t.getX() - x, 0.5D, t.getZ() - z).normalize().scale(3.5D);
            fling(t, knock.x, knock.y, knock.z);
        }
    }

    private void roar() {
        play("roar", 80);
        sound(SoundEvents.WARDEN_ROAR, 1.0F, 0.5F);
        LivingEntity t = getTarget();
        if (t != null) {
            t.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 1));
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
        }
    }

    /** The rider's roar key, given to the AI: it plants itself and bellows. */
    private void bellow() {
        play("roar", 80);
        sound(GrumpzillaReg.ROAR.get(), 1.0F);
        slowed(95, 8);
    }

    /** Clock tick 381: two procedures fire together, the beam at once and the breath 35 ticks in. */
    private void atomic() {
        play("roar", 80);
        sound(SoundEvents.WARDEN_SONIC_CHARGE, 1.0F);
        startBeam();
        after(35, this::breath);
    }

    /** The rider's ability key: the same beam on its own, with the roar sound. The clock's atomic already fires it, so it holds no slot of its own. */
    private void riderBeam() {
        play("roar", 80);
        sound(GrumpzillaReg.ROAR.get(), 1.0F);
        startBeam();
    }

    /** One burst along the look, out to 80: a blast at every step, 15 of dragon's breath, sculk around it. */
    private void breath() {
        ServerLevel s = server();
        Vec3 eye = getEyePosition(1.0F);
        Vec3 look = getLookAngle().normalize();
        boolean grief = griefing();
        for (double d = 0.0D; d < 80.0D; d += 0.6D) {
            Vec3 at = eye.add(look.scale(d));
            s.sendParticles(ParticleTypes.SONIC_BOOM, at.x, at.y, at.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
            s.sendParticles(ParticleTypes.SCULK_SOUL, at.x, at.y, at.z, 2, 0.02D, 0.02D, 0.02D, 0.0D);
            s.sendParticles(ParticleTypes.SOUL, at.x, at.y, at.z, 2, 0.03D, 0.03D, 0.03D, 0.0D);
            for (LivingEntity t : foes(at.x, at.y, at.z, 0.6D)) t.hurt(damageSources().dragonBreath(), 15.0F);
            blast(at.x, at.y, at.z, 1.5F);
            if (!grief) continue;
            BlockPos here = BlockPos.containing(at);
            for (int i = 0; i < 5; i++) {
                BlockPos p = here.offset(random.nextInt(9) - 4, random.nextInt(5) - 2, random.nextInt(9) - 4);
                if (hardened(s.getBlockState(p))) continue;
                int pick = random.nextInt(100);
                s.setBlock(p, (pick < 55 ? Blocks.SCULK : pick < 88 ? Blocks.SCULK_VEIN : pick < 98 ? Blocks.SCULK_SENSOR : Blocks.SCULK_CATALYST).defaultBlockState(), 3);
            }
        }
    }

    private void startBeam() {
        if (beamActive) return;
        beamActive = true;
        beamTimer = BEAM_TICKS;
        beamCharge = BEAM_CHARGE;
    }

    /** The echo beam: half a second of charge at the mouth, then 85 ticks of a line along the look, out to 90. */
    private void tickBeam() {
        if (!beamActive) return;
        ServerLevel s = server();
        Vec3 mouth = getEyePosition(1.0F).add(getLookAngle());
        if (beamTimer <= 0) {
            beamActive = false;
            s.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, mouth.x, mouth.y, mouth.z, 20, 0.3D, 0.3D, 0.3D, 0.01D);
            s.sendParticles(ParticleTypes.SMOKE, mouth.x, mouth.y, mouth.z, 30, 0.4D, 0.4D, 0.4D, 0.01D);
            return;
        }
        beamTimer--;
        if (beamCharge > 0) {
            beamCharge--;
            s.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, mouth.x, mouth.y, mouth.z, 12, 0.5D, 0.5D, 0.5D, 0.02D);
            s.sendParticles(ParticleTypes.SCULK_CHARGE_POP, mouth.x, mouth.y, mouth.z, 8, 0.5D, 0.5D, 0.5D, 0.02D);
            return;
        }
        Vec3 eye = getEyePosition(1.0F);
        Vec3 look = getLookAngle().normalize();
        boolean grief = griefing();
        int step = 0;
        for (double d = 0.0D; d <= 90.0D; d++) {
            step++;
            Vec3 at = eye.add(look.scale(d));
            s.sendParticles(ParticleTypes.SOUL, at.x, at.y, at.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
            s.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y, at.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
            if (step % 5 == 0) {
                for (int i = 0; i < 6; i++) {
                    double a = (Math.PI / 3.0D) * i;
                    double ox = at.x + Math.cos(a) * 0.6D, oy = at.y + (random.nextDouble() - 0.5D) * 0.3D, oz = at.z + Math.sin(a) * 0.6D;
                    s.sendParticles(ParticleTypes.SONIC_BOOM, ox, oy, oz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                    s.sendParticles(ParticleTypes.SCULK_CHARGE_POP, ox, oy, oz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }
            }
            for (LivingEntity t : foes(at.x, at.y, at.z, 0.5D)) t.hurt(damageSources().generic(), 15.0F);
            BlockPos here = BlockPos.containing(at);
            if (step % 2 == 0 && !s.getBlockState(here).isAir()) {
                blast(at.x, at.y, at.z, 5.0F);
                if (grief) sculkPatch(s, here);
            }
        }
    }

    /** Where the beam lands: 11 wide, 3 tall, every solid block to sculk (two in three) or vein. */
    private void sculkPatch(ServerLevel s, BlockPos centre) {
        for (BlockPos p : BlockPos.betweenClosed(centre.offset(-5, -1, -5), centre.offset(5, 1, 5))) {
            BlockState b = s.getBlockState(p);
            if (hardened(b) || b.is(Blocks.SCULK_SENSOR) || b.is(Blocks.SCULK_SHRIEKER)) continue;
            s.setBlock(p, random.nextInt(3) == 1 ? Blocks.SCULK_VEIN.defaultBlockState() : Blocks.SCULK.defaultBlockState(), 3);
        }
    }
}
