package com.groid.cinematics.added.kotm.kinghog;

import net.minecraft.sounds.SoundEvents;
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
    }

    /**
     * GROID: the combat brain's moves (KotmBeast.Attack): its own swing, punch, fling, feral beat and roar; a ground pound, magma fists (crescents both hands) and an eruption line of the ground's spikes up close; a charging lunge, a leap and a fireball barrage at range; below half health, an inferno called down as a mushroom cloud. Animations: tools/gen_kotm_anims.py (k_*); effects: added/kotm/fx.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        // its own kit (2026-11-08): its own art (KotmPropEntity, tools/port_kotm_props.py); the shared moves below are rare fillers
        a.add(Attack.ranged("royal_decree", 0, 60, 4, 500, 40, t -> { play("ferral", 40); sound(net.minecraft.sounds.SoundEvents.PIGLIN_BRUTE_ANGRY, 6F, 0.6F); after(20, () -> brutes(t, 3)); }));
        a.add(Attack.ranged("gold_hurl", 8, 44, 6, 140, 38, t -> { faceNow(t); play("k_throw", 38); boulderAt(t, 22, 6, 1.8F, dmg(30), 5, net.minecraft.world.level.block.Blocks.GOLD_BLOCK.defaultBlockState()); }));
        a.add(Attack.melee("twin_fists", 10, 9, 60, 34, t -> twinFists(t)));
        a.add(Attack.ranged("nether_throne", 0, 66, 7, 420, 80, t -> netherThrone(t)).rage());
        // third wave: a bull rush across the field three times, a grab and throw, a magma fissure, slams marching on the target.
        a.add(Attack.ranged("bull_rush", 6, 44, 1, 170, 60, t -> { play("k_lunge", 24); for (int i = 0; i < 3; i++) after(i * 18, () -> { LivingEntity tt = getTarget(); if (tt != null) { play("k_lunge", 24); lungeAt(tt, 6, 2.8, 4.5, 32); } }); }));
        a.add(Attack.melee("grab_throw", 7, 1, 140, 46, t -> { play("k_grab", 44); grab(t, 6, 7, 30, 34); }));
        a.add(Attack.ranged("magma_fissure", 6, 40, 1, 140, 34, t -> move("k_stomp", 30, 6, () -> { fissure(t, 32, 12, 28, net.minecraft.world.level.block.Blocks.MAGMA_BLOCK.defaultBlockState()); after(16, () -> KotmFx.zone(this, t.position(), 4, 100, 3, 6, palette())); })));
        a.add(Attack.ranged("marching_fists", 8, 44, 1, 170, 50, t -> { play("k_slam", 36); march(t, 5, 5, 6, 4.5, 32); }));
        // signature: the nether brute. It hurls boulders of the ground, beats its chest in quakes, and the ground under the target erupts in magma.
        a.add(Attack.ranged("boulder_hurl", 6, 48, 1, 120, 38, t -> { faceNow(t); play("k_throw", 38); root(30); boulderAt(t, 22, 8, 2.0F, 38, 6, net.minecraft.world.level.block.Blocks.BLACKSTONE.defaultBlockState()); }));
        a.add(Attack.melee("chest_beat", 18, 1, 200, 44, t -> {
            play("k_beat", 44);
            root(44);
            addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST, 300, 1));
            for (int i = 0; i < 4; i++) { int k = i; after(7 + k * 8, () -> { KotmFx.wave(this, position(), 10 + k * 5, 1.1, 2.2, dmg(16), palette()); sound(net.minecraft.sounds.SoundEvents.RAVAGER_STEP, 5F, 0.5F); }); }
        }));
        a.add(Attack.ranged("magma_eruption", 6, 44, 1, 170, 30, t -> move("k_stomp", 30, 12, () -> { spikeCageOf(t, 6, 3.5F, 6, 26, net.minecraft.world.level.block.Blocks.MAGMA_BLOCK.defaultBlockState()); KotmFx.zone(this, t.position(), 5, 120, 3, 6, palette()); })));
        a.add(Attack.melee("swing", 8, 1, 40, 30, t -> { faceNow(t); swing(); }));
        a.add(Attack.melee("punch", 7, 1, 30, 14, t -> { faceNow(t); punch(); }));
        a.add(Attack.melee("fling", 7, 1, 70, 16, t -> { faceNow(t); fling(); }));
        a.add(Attack.melee("ferral", 10, 1, 160, 60, t -> ferral()));
        a.add(Attack.melee("ground_pound", 11, 1, 70, 36, t -> { faceNow(t); play("k_slam", 36); slamAt(ahead(5, 0, 0), 15, 5.5, 36, 16); }));
        a.add(Attack.melee("magma_fists", 10, 1, 70, 24, t -> { play("k_swipe", 24); after(8, () -> slashFan(t, 2, 24, 3.5, 9, 24)); }));
        a.add(Attack.ranged("eruption_line", 6, 40, 1, 110, 30, t -> move("k_stomp", 30, 13, () -> spikeLine(t, 10, 3.0, 2, 6, 26))));
        a.add(Attack.ranged("charge_lunge", 4, 24, 1, 90, 24, t -> { play("k_lunge", 24); lungeAt(t, 8, 2.2, 5, 34); }));
        a.add(Attack.ranged("leap", 14, 44, 1, 180, 34, t -> move("k_leap", 32, 9, () -> leapAt(t, 10, 7, 42))));
        a.add(Attack.ranged("fireball_barrage", 10, 56, 1, 160, 50, t -> { play("k_cast", 50); for (int i = 0; i < 3; i++) after(10 + i * 10, () -> lob(t, ahead(1, 8, 0), 3, 10, 1.2F, 20, 4)); }));
        a.add(Attack.ranged("roar", 0, 64, 1, 400, 40, t -> roar()));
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
        return "walk";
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
        charge(target);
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
        if (on) addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 5, 1, false, false));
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

    // ---- its own kit --------------------------------------------------------------------------------------------------------------------

    /** Brutes of his court: each steps out of a soul-flame sigil, sworn to him (they do not turn to zombies here). */
    private void brutes(LivingEntity t, int n) {
        for (int i = 0; i < n; i++) {
            double a2 = 2 * Math.PI * i / n;
            Vec3 at = onGround(position().add(Math.cos(a2) * 5, 0, Math.sin(a2) * 5));
            prop("king/soul_sigil", at, 2F, 0, 40, true);
            after(14, () -> {
                var b = net.minecraft.world.entity.EntityType.PIGLIN_BRUTE.create(level());
                if (b == null) return;
                b.moveTo(at.x, at.y, at.z, getYRot(), 0);
                b.setImmuneToZombification(true);
                b.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLDEN_AXE));
                b.setTarget(t);
                level().addFreshEntity(b);
            });
        }
    }

    /** Both fists down, left then right: each sends a fire wave rolling out ahead. */
    private void twinFists(LivingEntity t) {
        faceNow(t);
        play("k_slam", 34);
        for (int s = -1; s <= 1; s += 2) {
            int side = s;
            after(12 + (side + 1) * 3, () -> {
                for (int i = 0; i < 4; i++) { int ii = i; after(ii * 2, () -> { Vec3 at = onGround(ahead(4 + ii * 3.5, 0, side * 2.5)); prop("king/fire_wave", at, 1.6F, getYRot(), 20, true); hitAt(at, 2.6, dmg(ii == 0 ? 30 : 14), 0.6, 0.6); }); }
                KotmFx.crater(server(), ahead(4, 0, side * 2.5), 2, 8);
                KotmFx.shake(server(), position(), 30, 1.2F, 8);
            });
        }
    }

    /** His throne: a great soul sigil under him, blackstone columns rising round the arena as walls, his court, and four pounds that send fire waves out in a ring. */
    private void netherThrone(LivingEntity t) {
        play("k_beat", 44); root(70);
        sound(net.minecraft.sounds.SoundEvents.PIGLIN_BRUTE_ANGRY, 8F, 0.4F);
        prop("king/soul_sigil", onGround(position()), 9F, 0, 80, true);
        for (int i = 0; i < 12; i++) { double a2 = 2 * Math.PI * i / 12; Vec3 at = onGround(position().add(Math.cos(a2) * 18, 0, Math.sin(a2) * 18)); after(i * 2, () -> prop("king/column", at, 2.5F, 0, 160, false)); }
        after(20, () -> brutes(t, 4));
        for (int p = 0; p < 4; p++) after(30 + p * 10, () -> {
            for (int i = 0; i < 16; i++) { float yaw = i * 22.5F; double r = Math.toRadians(yaw); prop("king/fire_wave", onGround(position().add(-Math.sin(r) * 7, 0, Math.cos(r) * 7)), 1.8F, yaw, 20, true); }
            hitAt(position(), 12, dmg(24), 1.4, 0.6);
            KotmFx.shake(server(), position(), 50, 1.8F, 10);
        });
    }

    @Override
    protected String[][] bodyBlows() {
        return new String[][] {
                {"jab", "attack_1", "0.6", "0.5", "bite"},
                {"haymaker", "attack_2", "1.5", "0.55", "slam"},
                {"hook", "attack_3", "0.8", "0.5", "swipe"},
                {"stomp_down", "k_stomp", "1.5", "0.5", "around"}
        };
    }
}
