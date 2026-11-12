package com.groid.cinematics.added.kotm.vissiyah;

import net.minecraft.sounds.SoundEvents;
import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import com.groid.cinematics.added.kotm.SlowRotMoveControl;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: Vissiyah, from Kaiju Calamity's boss form by kodyd: a 500 tick clock while it hunts, regeneration every 12 seconds, the end of the chain {@link VissiyahPhase} hatches. The tamed form's
 * beam and the rider's sky blasts go to the AI. The beam stops at its first solid block (the original set off a power 12 blast on all of its 90 steps each tick, too slow to keep), and aims at the
 * target (it had a rider's look). Not ported: taming, riding, flight (only a rider flew it), the red fog (it read a flag no client ever had), the camera shake, the drops, the theme.
 */
public class VissiyahEntity extends KotmBeast {
    private int clock;
    private int regen;
    private int beam;

    public VissiyahEntity(EntityType<? extends VissiyahEntity> type, Level level) {
        super(type, level);
        this.xpReward = 1995;
        this.moveControl = new SlowRotMoveControl(this);
        this.setMaxUpStep(3.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.MAX_HEALTH, 1750.0D).add(Attributes.ARMOR, 20.0D).add(Attributes.ATTACK_DAMAGE, 36.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D).add(Attributes.KNOCKBACK_RESISTANCE, 3.0D).add(Attributes.ATTACK_KNOCKBACK, 6.0D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("sweep", this::sweep);
        moves.put("roar", this::roar);
        moves.put("skyblasts", this::skyBlasts);
        moves.put("slam", this::slam);
        moves.put("beam", this::startBeam);
        moves.put("quake", this::quake);
    }

    /**
     * GROID: the combat brain's moves (KotmBeast.Attack): her own sweep, slam, quake and sky blasts; a titan slam, a tail whip of crescents, an eruption of spikes round her and a meteor leap up close; the atomic breath (Alex's Caves' tectonic beam) and a firestorm of lobbed fire at range; below half health, an inferno called down as a mushroom cloud. Animations: tools/gen_kotm_anims.py (k_*); effects: added/kotm/fx.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        // its own kit (2026-11-08): its own art (KotmPropEntity, tools/port_kotm_props.py); the shared moves below are rare fillers
        a.add(Attack.ranged("phoenix_dive", 10, 48, 7, 160, 46, t -> phoenixDive(t)));
        a.add(Attack.ranged("searing_wingbeat", 4, 32, 7, 100, 30, t -> searingWingbeat(t)));
        a.add(Attack.melee("magma_tail_lash", 12, 6, 80, 30, t -> magmaTailLash()));
        a.add(Attack.ranged("fire_volley", 8, 56, 6, 120, 40, t -> fireVolley(t)));
        a.add(Attack.ranged("sun_breath", 6, 56, 5, 200, 70, t -> { play("k_breath", 70); beamAt(4, 9, 16, 70, 2.2F, 64, 60, 2.0F); }));
        a.add(Attack.ranged("solar_flare", 0, 72, 7, 420, 100, t -> solarFlare(t)).rage());
        // third wave: hatchlings called from her brood, fire tornadoes, the breath swept round, a wing buffet that hurls everything back.
        a.add(Attack.ranged("brood", 0, 50, 1, 500, 40, t -> { play("roar", 40); for (int i = 0; i < 3; i++) after(10 + i * 5, () -> { var h = VissiyahReg.ONE.get().create(level()); if (h != null) { h.moveTo(ahead(3, 0, (random.nextDouble() - 0.5) * 8)); h.setTarget(t); level().addFreshEntity(h); KotmFx.blast(this, h.position(), 2, 0, false, palette()); } }); }));
        a.add(Attack.ranged("fire_tornadoes", 6, 56, 1, 240, 50, t -> { play("k_rise", 50); after(16, () -> tornadoes(2, 2.5F, 16, 160, 28)); }));
        a.add(Attack.ranged("inferno_sweep", 0, 40, 1, 260, 92, t -> { play("k_breath", 92); spinBeam(3.6, 9.4, 18, 92, 1.6F, 40, 60, 5F); }));
        a.add(Attack.melee("wing_buffet", 14, 1, 140, 40, t -> { play("k_brace", 40); after(30, () -> { for (LivingEntity v : KotmFx.around(level(), this, position(), 16)) { KotmFx.hit(this, v, dmg(20), false); KotmFx.fling(v, position(), 3.0, 1.0); } KotmFx.wave(this, position(), 20, 1.4, 3, dmg(14), palette()); }); }));
        // signature: fire from the sky. She rises on her wings and beams of fire fall round the target; she spits lava that pools; walls of flame roll out.
        a.add(Attack.ranged("sky_fire", 6, 60, 1, 200, 60, t -> { play("k_rise", 60); root(60); skyBeams(t, 7, 9, 6, 1.4F, 50, 40); }));
        a.add(Attack.ranged("lava_spit", 8, 56, 1, 150, 50, t -> { play("k_breath", 50); root(50); for (int i = 0; i < 5; i++) after(14 + i * 6, () -> { var o = KotmFx.orb(this, ahead(3.6, 9.4, 0), Vec3.ZERO, 1.2F, dmg(18), 3.5F, palette()); lobOrb(o, t, 8); o.pool(3); }); }));
        a.add(Attack.melee("flame_walls", 22, 1, 120, 36, t -> { play("k_swipe", 24); walls(t, 3, 7, 14, 1.0F, 30); }));
        a.add(Attack.melee("sweep", 10, 1, 60, 40, t -> { faceNow(t); sweep(); }));
        a.add(Attack.melee("slam", 10, 1, 80, 26, t -> { faceNow(t); slam(); after(12, () -> KotmFx.wave(this, ahead(5, 0, 0), 14, 0.9, 2.4, dmg(24), palette())); }));
        a.add(Attack.melee("quake", 14, 1, 140, 40, t -> quake()));
        a.add(Attack.melee("titan_slam", 13, 1, 70, 36, t -> { faceNow(t); play("k_slam", 36); slamAt(ahead(7, 0, 0), 15, 6.5, 40, 18); }));
        a.add(Attack.melee("tail_whip", 9, 1, 90, 26, t -> { play("k_spin", 26); after(6, () -> spinFor(14)); after(9, () -> { slashRing(8, 2.5, 8, 26); KotmFx.wave(this, position(), 12, 1.0, 2.2, dmg(22), palette()); }); }));
        a.add(Attack.melee("eruption", 16, 1, 150, 30, t -> move("k_stomp", 30, 13, () -> { spikeStar(6, 5, 2.6, 7, 26); KotmFx.wave(this, position(), 18, 1.0, 2.6, dmg(20), palette()); })));
        a.add(Attack.ranged("atomic_breath", 6, 64, 1, 220, 92, t -> { play("k_breath", 92); beamAt(3.6, 9.4, 18, 92, 2.0F, 72, 80, 1.3F); sound(VissiyahReg.ROAR.get(), 5F, 0.8F); }));
        a.add(Attack.ranged("sky_blasts", 10, 50, 1, 240, 120, t -> skyBlasts()));
        a.add(Attack.ranged("firestorm", 10, 60, 1, 170, 70, t -> { play("k_cast", 70); for (int i = 0; i < 3; i++) after(14 + i * 14, () -> lob(t, ahead(2, 12, 0), 4, 12, 1.4F, 22, 4.5F)); }));
        a.add(Attack.ranged("meteor_leap", 16, 48, 1, 200, 34, t -> move("k_leap", 32, 9, () -> leapAt(t, 11, 7.5, 46))));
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
        return "des_four";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (!onGround()) return "fly";
        if (moving) return isAggressive() ? "run" : "walk";
        return "idle";
    }

    @Override
    protected String deathAnim() {
        return "hurt";
    }

    @Override
    protected String meleeAnim() {
        return "attack_1";
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.EXPLOSION) || s.is(DamageTypes.WITHER) || s.is(DamageTypes.WITHER_SKULL);
    }

    @Override
    protected void combatTick(LivingEntity target) {
        if (tickCount % 10 == 0 && level().getFluidState(blockPosition()).isEmpty()) carve(4, 11, 3.0F);
        if (++regen == 80) {
            addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 3));
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 1));
        } else if (regen == 240) {
            regen = 0;
        }
        if (beam > 0) beamTick();
        if (!isAggressive()) return;
        clock++;
        if (legacyClock()) switch (clock) {
            case 144 -> sweep();
            case 192 -> roar();
            case 288 -> slam();
            case 340 -> skyBlasts();
            case 440 -> startBeam();
            case 500 -> {
                quake();
                clock = 0;
            }
            default -> {}
        }
    }

    private void throwFrom(LivingEntity t, double horizontal, double vertical) {
        Vec3 d = t.position().subtract(position()).normalize();
        fling(t, d.x * horizontal * 0.5D, d.y * horizontal * 0.5D + vertical, d.z * horizontal * 0.5D);
    }

    /** attack_2: throws the target. */
    private void sweep() {
        play("attack_2", 40);
        after(10, () -> {
            LivingEntity t = getTarget();
            if (t == null || !t.isAlive()) return;
            throwFrom(t, 3.0D, 0.5D);
            server().sendParticles(ParticleTypes.ENCHANTED_HIT, t.getX(), t.getY() + 1.0D, t.getZ(), 20, 1.0D, 1.0D, 1.0D, 1.0D);
        });
    }

    /** Roars: wither on the target, regeneration and strength to itself. */
    private void roar() {
        play("roar", 160);
        LivingEntity t = getTarget();
        if (t != null) t.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
        addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0));
        addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120, 0));
        after(30, () -> sound(VissiyahReg.ROAR.get(), 1.0F));
    }

    /** attack_3: 12 and thrown to all within 12, 12 ticks in. */
    private void slam() {
        play("attack_3", 25);
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 6, false, false));
        after(12, () -> {
            for (LivingEntity t : foes(12.0D)) {
                t.hurt(hit(), 12.0F);
                throwFrom(t, 3.0D, 3.0D);
            }
            server().sendParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 20, 1.0D, 1.0D, 1.0D, 1.0D);
        });
    }

    /** attack_4: throws all within 20 skyward. */
    private void quake() {
        play("attack_4", 40);
        for (LivingEntity t : foes(20.0D)) throwFrom(t, 3.0D, 3.0D);
    }

    /** ability_fly (the rider's): small blasts just in front of it for almost four seconds. */
    private void skyBlasts() {
        play("ability_fly", 120);
        root(95);
        after(20, () -> {
            for (int i = 0; i < 75; i += 2) {
                after(i, () -> {
                    Vec3 l = getLookAngle();
                    blast(getX() + l.x * 4.0D, getY() + l.y * 4.0D, getZ() + l.z * 4.0D, 4.0F);
                });
            }
        });
    }

    /** ability (the tamed form's): three seconds of beam, 90 long, 30 magic a touch, burning what it lands on. */
    private void startBeam() {
        play("ability", 120);
        root(60);
        sound(VissiyahReg.ROAR.get(), 1.0F);
        beam = 60;
    }

    private void beamTick() {
        beam--;
        LivingEntity t = getTarget();
        Vec3 eye = getEyePosition(1.0F);
        Vec3 look = t != null ? t.getEyePosition(1.0F).subtract(eye).normalize() : getLookAngle().normalize();
        ServerLevel s = server();
        for (double d = 0.0D; d <= 90.0D; d++) {
            Vec3 p = eye.add(look.scale(d));
            s.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 3, 0.02D, 0.02D, 0.02D, 0.0D);
            s.sendParticles(ParticleTypes.LAVA, p.x, p.y, p.z, 2, 0.02D, 0.02D, 0.02D, 0.0D);
            s.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 2, 0.1D, 0.1D, 0.1D, 0.01D);
            for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, new AABB(p.x - 0.5D, p.y - 0.5D, p.z - 0.5D, p.x + 0.5D, p.y + 0.5D, p.z + 0.5D), e -> e != this && !(e instanceof KotmBeast))) {
                e.hurt(damageSources().magic(), 30.0F);
            }
            if (d > 6.0D && !level().getBlockState(BlockPos.containing(p)).isAir()) {
                if (beam % 2 == 0) blast(p.x, p.y, p.z, 12.0F);
                break;
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return VissiyahReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return VissiyahReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return VissiyahReg.ROAR.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        playSound(VissiyahReg.WALK.get(), 0.15F, 1.0F);
    }

    // ---- its own kit --------------------------------------------------------------------------------------------------------------------

    /** A sigil of fire burns where she will land; she bounds up on her wings and comes down on it in a crown of fire pillars. */
    private void phoenixDive(LivingEntity t) {
        faceNow(t);
        Vec3 at = onGround(t.position());
        prop("viss/sigil", at, 4F, 0, 40, true);
        play("k_leap", 40);
        after(8, () -> { Vec3 d = at.subtract(position()); setDeltaMovement(d.x / 18, 1.1, d.z / 18); hasImpulse = true; });
        after(26, () -> {
            for (int i = 0; i < 6; i++) { double a2 = Math.PI / 3 * i; prop("viss/fire_pillar", onGround(at.add(Math.cos(a2) * 4, 0, Math.sin(a2) * 4)), 1.6F, 0, 40, true); }
            prop("viss/fire_pillar", at, 2.4F, 0, 40, true);
            hitAt(at, 6, dmg(40), 1.2, 1.0);
            KotmFx.shake(server(), at, 40, 1.6F, 14);
            KotmFx.crater(server(), at, 3, 20);
        });
    }

    /** One beat of her wings: a fan of fire waves runs over the ground ahead. */
    private void searingWingbeat(LivingEntity t) {
        faceNow(t);
        play("k_swipe", 28);
        after(10, () -> {
            sound(SoundEvents.BLAZE_SHOOT, 5F, 0.5F);
            for (int f = -2; f <= 2; f++) for (int i = 1; i <= 4; i++) {
                int ff = f, ii = i;
                after(ii * 2, () -> {
                    float yaw = getYRot() + ff * 14;
                    double r = Math.toRadians(yaw);
                    Vec3 at = onGround(position().add(-Math.sin(r) * (4 + ii * 4), 0, Math.cos(r) * (4 + ii * 4)));
                    prop("viss/fire_wave", at, 1.4F, yaw, 21, true);
                    hitAt(at, 2.4, dmg(14), 0.6, 0.4);
                });
            }
        });
    }

    /** A full turn, the molten tail low: a ring of fire waves running out from her. */
    private void magmaTailLash() {
        play("k_spin", 30);
        after(6, () -> spinFor(14));
        after(10, () -> { for (int i = 0; i < 12; i++) { float yaw = i * 30; double r = Math.toRadians(yaw); Vec3 at = onGround(position().add(-Math.sin(r) * (getBbWidth() * 0.5 + 4), 0, Math.cos(r) * (getBbWidth() * 0.5 + 4))); prop("viss/fire_wave", at, 1.6F, yaw, 21, true); }
            hitAt(position(), getBbWidth() * 0.5 + 6, dmg(24), 1.6, 0.5); });
    }

    /** Five fireballs spat in a stream, each bursting into a fire pillar where it lands. */
    private void fireVolley(LivingEntity t) {
        faceNow(t);
        play("k_breath", 40);
        for (int i = 0; i < 5; i++) after(10 + i * 5, () -> { LivingEntity tt = getTarget(); if (tt == null) return; faceNow(tt);
            propShot("viss/fireball", ahead(getBbWidth() * 0.5 + 2, getBbHeight() * 0.7, 0), tt, 1.4, 1.6F, true, at -> { Vec3 g = onGround(at); prop("viss/fire_pillar", g, 1.4F, 0, 30, true); hitAt(g, 3, dmg(18), 0.5, 0.8); }); });
    }

    /** Rises on her wings and calls the sun down: sigils of fire burn into the ground all round the target, each erupting into a pillar, then one great pillar on the target. */
    private void solarFlare(LivingEntity t) {
        play("k_rise", 100); root(100);
        sound(SoundEvents.BLAZE_SHOOT, 6F, 0.4F);
        Vec3 c = onGround(t.position());
        for (int i = 0; i < 10; i++) {
            double a2 = 2 * Math.PI * i / 10, rr = 6 + (i % 2) * 6;
            Vec3 at = onGround(c.add(Math.cos(a2) * rr, 0, Math.sin(a2) * rr));
            after(i * 4, () -> prop("viss/sigil", at, 3F, 0, 30, true));
            after(i * 4 + 24, () -> { prop("viss/fire_pillar", at, 2F, 0, 40, true); hitAt(at, 3.5, dmg(26), 0.4, 1.2); });
        }
        after(40, () -> prop("viss/sigil", c, 8F, 0, 50, true));
        after(84, () -> { prop("viss/fire_pillar", c, 4.5F, 0, 40, true); hitAt(c, 8, dmg(60), 1.6, 1.6); KotmFx.shake(server(), c, 60, 2.2F, 30); KotmFx.crater(server(), c, 5, 30); });
    }

    @Override
    protected String[][] bodyBlows() {
        return new String[][] {
                {"fang_bite", "attack_1", "2.0", "0.5", "bite"},
                {"wing_smash", "attack_2", "2.0", "0.55", "slam"},
                {"talon_rake", "attack_3", "1.2", "0.5", "swipe"},
                {"tail_sweep_v", "attack_4", "2.0", "0.5", "around"}
        };
    }
}
