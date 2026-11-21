package com.groid.cinematics.added.kotm.lucimus;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.KotmSig;
import com.groid.cinematics.added.kotm.KotmStrike;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;

/**
 * GROID: the Lucimus (Kaiju Calamity by kodyd): a flier whose 380 tick clock stops while a move holds it still, with a bite, a shove that heals it, a burst and falling stars. Standing strength
 * and resistance are the original's; the rider's roar is the same i_roar its stars open with. Not ported: taming, riding, the Holy Gate (only the Luna Shield item opened it), the theme.
 */
public class LucimusEntity extends KotmBeast {
    // GROID: its own colours for its effects (vfx/kotm/lucimus/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0xFFF2B0; }

    @Override
    public int vfxTint2() { return 0x6A7BFF; }



    public LucimusEntity(EntityType<? extends LucimusEntity> type, Level level) {
        super(type, level);
        this.xpReward = 2023;
        this.moveControl = new FlyingMoveControl(this, 10, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.25D).add(Attributes.MAX_HEALTH, 1200.0D).add(Attributes.ARMOR, 15.0D).add(Attributes.ATTACK_DAMAGE, 30.0D)
                .add(Attributes.FOLLOW_RANGE, 112.0D).add(Attributes.KNOCKBACK_RESISTANCE, 5.0D).add(Attributes.ATTACK_KNOCKBACK, 6.0D).add(Attributes.FLYING_SPEED, 0.25D);
    }

    @Override
    protected PathNavigation createNavigation(Level world) {
        return new FlyingPathNavigation(this, world);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data, CompoundTag tag) {
        SpawnGroupData d = super.finalizeSpawn(world, difficulty, reason, data, tag);
        LucimusPart part = LucimusReg.PART.get().create(level());
        if (part != null) {
            part.moveTo(getX(), getY(), getZ() - 1.0D, getYRot(), 0.0F);
            world.addFreshEntity(part);
        }
        return d;
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("comet", () -> { LivingEntity t = getTarget(); if (t != null) comet(t); });
        moves.put("astral", () -> { LivingEntity t = getTarget(); if (t != null) astral(t); });
        moves.put("orrery", () -> { LivingEntity t = getTarget(); if (t != null) orrery(t); });
    }

    /**
     * GROID 0.206 (docs/beasts/KOTM.md "Round five"): the constellation, hunting. It no longer hangs high and far: it holds a short, low circle round
     * its quarry and comes in. A diving bite, all of it behind its jaws, that leaves it on the ground a moment (the opening); its front tentacles
     * seize, lift and slam the quarry into the ground; lashed all round it, they clear anyone under it. Stars fall for it: each a modelled star
     * that comes down on a warned spot, strikes what it meets and craters where it lands. The worlds of its orrery roll on the ground. The gate
     * beams, the burning fence of the constellation and the eclipse's burn are gone.
     */
    @Override
    protected boolean stomps() { return false; }

    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(combo("rend", "g_rend", 0, 12, 6, 200, new double[] {0.15, 1.13, 2.61}, "star_burst", false, 1.0F, KotmBeast.CROWD));
        a.add(combo("seize_crush", "g_seize_crush", 0, 11, 6, 200, new double[] {0.4, 2.18}, null, false, 1.1F, KotmBeast.PUNISH));
        a.add(breath("star_beam", 14, 80, 8, 260, 40, 64, 1.8F, 2.0F, 2.4F));
        a.add(Attack.ranged("comet", 8, 40, 3, 400, 22, this::comet).tag(KotmBeast.PUNISH));
        a.add(Attack.ranged("astral", 5, 30, 3, 380, 60, this::astral).tag(KotmBeast.CROWD));
        a.add(blow("bite", 6, 30, biteStrike()).when(t -> Math.abs(bearing(t)) < 50));
        a.add(blow("tentacle_lash", 4, 70, lash()).tag(KotmBeast.CROWD | KotmBeast.GUARD));
        a.add(Attack.melee("tentacles", 9, 5, 140, 50, this::tentacles).when(t -> Math.abs(bearing(t)) < 60).tag(KotmBeast.PUNISH));
        a.add(Attack.ranged("dive_bite", 5, 34, 7, 100, 40, this::diveBite).tag(KotmBeast.GAP | KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("starfall", 6, 60, 4, 200, 50, t -> starfall(t, 7, 6)).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("orrery", 0, 60, 3, 420, 60, this::orrery).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("meteor_storm", 0, 70, 8, 400, 80, t -> { for (LivingEntity v : KotmFx.around(level(), this, t.position(), 50)) v.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 140, 0, false, false)); starfall(t, 14, 9); }).rage());
    }

    @Override
    protected double engageReach() {
        return 2.5;
    }

    /** attack: its jaws snapped down and forward from where it hangs (contact 3-5: it is quick). */
    private KotmStrike biteStrike() {
        return KotmStrike.of("attack", 20, 3).band(-35, 35, 0, 9.5, -8, 10).live(3, false).damage(30).knock(1.0, 0.4, false).track(18, 6)
                .onContact(b -> sound(SoundEvents.EVOKER_FANGS_ATTACK, 4F, 0.6F));
    }

    /** attack3: its tentacles lashed out all round it (live 58 to 62, its pose's sweep), ten blocks round and down to the ground below it. */
    private KotmStrike lash() {
        return KotmStrike.of("attack3", 70, 58).band(-180, 180, 0, 10, -9, 8).live(5, false).damage(20).knock(2.2, 0.6, false).track(4, 0)
                .onContact(b -> sound(SoundEvents.SQUID_SQUIRT, 4F, 0.4F));
    }

    /** Under it or at it from behind: the tentacles lash all round at once (a short lash: its bite pose, the tentacles thrown wide). */
    @Override
    protected void answerHug(LivingEntity t, boolean behind) {
        strike(t, KotmStrike.of("attack", 20, 4).band(-180, 180, 0, 9, -10, 8).live(2, false).damage(20).knock(2.2, 0.7, false).track(0, 0)
                .onContact(b -> sound(SoundEvents.SQUID_SQUIRT, 4F, 0.5F)));
    }

    private int dive, grounded;
    private Vec3 diveTo = Vec3.ZERO;

    /**
     * The diving bite (k_divebite): it rears up and back (0.5 s), then throws itself down at where the quarry is going, jaws first, and bites as it
     * arrives (the jaws shut at 0.8, tick 16); it hits the ground with the bite and lies there a second and a half before it can rise.
     */
    private void diveBite(LivingEntity t) {
        faceNow(t);
        diveTo = lead(t, 16);
        KotmFx.ring(this, diveTo, 5, 16, palette());
        play("k_divebite", 40);
        sound(LucimusReg.ROAR.get(), 2F, 1.2F);
        dive = 16;
    }

    private void diveTick(LivingEntity t) {
        dive--;
        fallDistance = 0;
        if (dive > 6) {                               // the rear
            setDeltaMovement(0, 0.15, 0);
            if (t != null) { diveTo = diveTo.lerp(lead(t, dive), 0.3); faceNow(diveTo.x, diveTo.z); }
        } else {                                      // the dive: arrives on 0
            Vec3 d = diveTo.add(0, 1, 0).subtract(position());
            setDeltaMovement(d.scale(1.0 / Math.max(1, dive + 1)));
        }
        hasImpulse = true;
        if (dive <= 0) {
            setDeltaMovement(Vec3.ZERO);
            strike(t, KotmStrike.of(null, 1, 0).band(-60, 60, 0, 8, -3, 8).live(2, false).damage(38).pierce().knock(1.6, 0.6, false).track(0, 0).impact("blast", 1.2F));
            KotmFx.crater(server(), position(), 2.5, 10);
            sound(SoundEvents.GENERIC_EXPLODE, 3F, 0.7F);
            grounded = 30;
            setNoGravity(false);
            root(30);
        }
    }

    /**
     * Stars fall for it: {@code n} of them over about two seconds, each on a spot near where the quarry will be ({@code spread} round it), warned by
     * a ring a second before. A star is a modelled thing with a real fall: it strikes whatever it meets on the way down and craters where it lands,
     * striking all within three.
     */
    private void starfall(LivingEntity t, int n, double spread) {
        play("i_roar", 50);
        root(40);
        sound(LucimusReg.ROAR.get(), 1.0F, 0.5F);
        for (int i = 0; i < n; i++) {
            after(10 + i * 4, () -> {
                LivingEntity tt = getTarget() != null ? getTarget() : t;
                if (!tt.isAlive()) return;
                Vec3 c = lead(tt, 24).add((random.nextDouble() - 0.5) * spread * 2, 0, (random.nextDouble() - 0.5) * spread * 2);
                double gy = KotmFx.groundY(level(), c.x, tt.getY() + 2, c.z);
                Vec3 ground = new Vec3(c.x, gy, c.z);
                KotmFx.ring(this, ground, 3.2, 24, palette());
                java.util.Set<Integer> struck = new java.util.HashSet<>();
                KotmFx.prop(this, "star_node", ground.add(0, 36, 0), 2.2F, 80).anim("fall").fixedFacing(random.nextFloat() * 360, 0).motion(new Vec3(0, -1.5, 0))
                        .hit(1.4, (p, v) -> { if (struck.add(v.getId()) && KotmFx.hit(this, v, dmg(22), false)) KotmFx.fling(v, p.position(), 0.6, -0.4); })
                        .land(p -> {
                            for (LivingEntity v : KotmFx.around(level(), this, p.position(), 3.2))
                                if (struck.add(v.getId()) && KotmFx.hit(this, v, dmg(26), false)) KotmFx.fling(v, p.position(), 1.1, 0.6);
                            KotmFx.crater(server(), p.position(), 1.8, 6);
                            fx("hit", p.position().add(0, 0.5, 0)).send();
                            level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 0.5F);
                            level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.GENERIC_EXPLODE, net.minecraft.sounds.SoundSource.HOSTILE, 2F, 1.2F);
                            p.anim("shine");
                            after(30, p::discard);
                        });
            });
        }
    }



    @Override
    protected boolean brainFree() {
        return grounded <= 0 && dive <= 0 && !holdingAny();
    }

    @Override
    protected boolean ownMovement() {
        return true;          // it flies its own circle; its moves move it
    }

    /**
     * The orrery (k_orrery): three worlds set turning on the ground round where the target stood, at five, ten and fifteen blocks: the inner one
     * quick, the middle one the other way, the outer one slow. A world that rolls over you throws you out of its way, hard. For ten seconds; then
     * the three are drawn in to the middle and meet there in a burst of light. Read the spacing to cross the rings; be out before they meet.
     */
    private void orrery(LivingEntity t) {
        faceNow(t);
        play("k_orrery", 60);
        root(40);
        sound(SoundEvents.BEACON_POWER_SELECT, 5F, 0.5F);
        Vec3 c = new Vec3(t.getX(), KotmFx.groundY(level(), t.getX(), t.getY() + 2, t.getZ()), t.getZ());
        KotmFx.ring(this, c, 5, 40, palette());
        KotmFx.ring(this, c, 10, 40, palette());
        KotmFx.ring(this, c, 15, 40, palette());
        double[][] worlds = {{5, 0.075, 0}, {10, -0.045, 2.1}, {15, 0.028, 4.2}};      // radius, turn per tick, starting angle
        for (int w = 0; w < 3; w++) {
            double r0 = worlds[w][0], speed = worlds[w][1], a0 = worlds[w][2];
            int life = 240;
            java.util.Map<Integer, Integer> struck = new java.util.HashMap<>();
            after(20 + w * 6, () -> {
                level().playSound(null, c.x, c.y, c.z, SoundEvents.AMETHYST_CLUSTER_PLACE, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 0.4F);
                KotmFx.prop(this, "lucimus_planet", c.add(Math.cos(a0) * r0, 2.2, Math.sin(a0) * r0), 3.4F, life).anim("orbit").fixedFacing(0, 0).tick(p -> {
                    int i = p.tickCount;
                    double pull = i < life - 40 ? 1 : Math.max(0, (life - i) / 40.0);       // drawn in over the last two seconds
                    double an = a0 + speed * i * (2 - pull), r = r0 * pull;
                    Vec3 at = c.add(Math.cos(an) * r, 2.2 + Math.sin(i * 0.1) * 0.3, Math.sin(an) * r);
                    p.setPos(at);
                    if (i % 4 == 0) server().sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 2, 0.8, 0.8, 0.8, 0.01);
                    for (LivingEntity v : KotmFx.around(level(), this, at, 2.6)) {
                        if (struck.getOrDefault(v.getId(), -99) > i - 20) continue;
                        struck.put(v.getId(), i);
                        if (!KotmFx.hit(this, v, dmg(20), false)) continue;
                        Vec3 out = new Vec3(v.getX() - c.x, 0, v.getZ() - c.z).normalize(), along = new Vec3(-Math.sin(an), 0, Math.cos(an)).scale(Math.signum(speed));
                        v.setDeltaMovement(out.add(along).normalize().scale(1.8).add(0, 0.7, 0));
                        v.hurtMarked = true;
                        level().playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_RESONATE, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.5F);
                    }
                }).end(p -> {
                    p.discard();
                    if (r0 != 5) return;                // where the three worlds meet: all within seven struck, the ground broken
                    for (LivingEntity v : KotmFx.around(level(), this, c.add(0, 1, 0), 7)) if (KotmFx.hit(this, v, dmg(40), false)) KotmFx.fling(v, c, 1.8, 0.8);
                    KotmFx.crater(server(), c, 3.5, 14);
                    KotmFx.shake(server(), c, 40, 1.4F, 14);
                    fx("blast", c.add(0, 2, 0)).scale(1.5).send();
                    level().playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE, net.minecraft.sounds.SoundSource.HOSTILE, 5F, 0.5F);
                });
            });
        }
    }

    /**
     * The tentacles (k_seize: they close at 9): whoever is before it within nine blocks is seized, lifted high before its jaws (a second), and
     * slammed down into the ground before it. Thirty harm done to it while it holds makes it let go.
     */
    private void tentacles(LivingEntity t) {
        faceNow(t);
        play("k_seize", 68);
        root(50);
        after(9, () -> {
            if (!t.isAlive() || distanceTo(t) - getBbWidth() * 0.5 > 9.5 || Math.abs(bearing(t)) > 70) return;
            sound(SoundEvents.SQUID_SQUIRT, 4F, 0.5F);
            KotmFx.hit(this, t, dmg(10), true);
            Vec3 from = t.position();
            grip(t, 22, k -> {
                Vec3 hold = ahead(getBbWidth() * 0.5 + 3, 6, 0);
                double u = Math.min(1, k / 12.0);
                return from.lerp(hold, u * u * (3 - 2 * u));
            }, 30, held -> {
                if (!held || !t.isAlive()) return;
                Vec3 down = ahead(getBbWidth() * 0.5 + 4, 0, 0);
                double gy = KotmFx.groundY(level(), down.x, getY() + 2, down.z);
                if (t instanceof net.minecraft.server.level.ServerPlayer sp) sp.connection.teleport(down.x, gy + 0.1, down.z, sp.getYRot(), sp.getXRot());
                else t.setPos(down.x, gy + 0.1, down.z);
                KotmFx.hit(this, t, dmg(34), true);
                t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 3));
                KotmFx.crater(server(), new Vec3(down.x, gy, down.z), 2.2, 8);
                KotmFx.shake(server(), position(), 30, 1.2F, 10);
                sound(SoundEvents.GENERIC_EXPLODE, 3F, 0.6F);
            });
        });
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        return super.hurt(s, grounded > 0 ? amount * 1.5F : amount);
    }

    @Override
    public FxPalette palette() {
        return FxPalette.GOLD;
    }

    @Override
    protected String roarAnim() {
        return "i_roar";
    }

    @Override
    protected String defaultTexture() {
        return "lucitex_fixed";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (isInWaterOrBubble()) return "swim";
        if (onGround()) return moving ? "sneak" : "idle";
        return isAggressive() ? "fly" : "soaring";
    }

    @Override
    protected String deathAnim() {
        return "i_roar";
    }

    @Override
    protected String meleeAnim() {
        return "attack";
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.DROWN) || s.is(DamageTypes.EXPLOSION);
    }

    @Override
    protected void combatTick(LivingEntity target) {
        if (tickCount % 20 == 0) {
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60, 2, false, false));
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 2, false, false));
        }
        if (tickCount % 10 == 0 && !isInWaterOrBubble()) carve(4, 7, 3.0F);
        LivingEntity tt = target != null && target.isAlive() ? target : null;
        setAggressive(tt != null);          // it steers itself (no chase goal to set it): its hunting flight reads it
        if (dive > 0) {
            diveTick(tt);
            return;
        }
        if (grounded > 0) {           // down after its dive: the opening
            if (--grounded == 0) setNoGravity(true);
            return;
        }
        LivingEntity t = target != null && target.isAlive() ? target : null;
        if (t == null) {
            Vec3 v = getDeltaMovement();
            setDeltaMovement(v.x * 0.8, isAggressive() ? 0 : -0.3D, v.z * 0.8);
            return;
        }
        if (isRooted() || holdingAny()) return;
        // GROID 0.206: its stance: low and close, a slow circle round the quarry at its jaws' reach (it used to hang at eighteen blocks and nine up)
        double want = getBbWidth() * 0.5 + 5, up = 3;
        double d = Math.sqrt(distanceToSqr(t.getX(), getY(), t.getZ()));
        Vec3 away = new Vec3(getX() - t.getX(), 0, getZ() - t.getZ()).normalize(), side = new Vec3(-away.z, 0, away.x);
        double in = d > want + 12 ? -0.75 : d > want + 2 ? -0.45 : d < want - 2 ? 0.25 : 0;      // far off it comes on hard
        Vec3 v = side.scale(d < want + 4 ? 0.1 : 0).add(away.scale(in)).add(0, Mth.clamp((t.getY() + up - getY()) * 0.12, -0.35, 0.35), 0);
        getNavigation().stop();
        setDeltaMovement(v);
        faceSlow(t, 8);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return LucimusReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return SoundEvents.ENDER_DRAGON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return LucimusReg.ROAR.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        playSound(LucimusReg.WALK.get(), 0.15F, 1.0F);
    }

    /** Comet: it drops on the quarry like a falling star. (clip g_comet, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void comet(LivingEntity t) {
        faceNow(t);
        play("g_comet", 22);
        root(20);
        after(14, () -> { KotmSig.slam(this, t.position(), 8, 56, "comet_burst", 1.8F, 1.8, 1.2); });
    }

    /** Astral Fall: a blow, then twelve stars called down on the quarry, marked first, and a last ring. (clip g_astral, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void astral(LivingEntity t) {
        faceNow(t);
        play("g_astral", 60);
        root(58);
        after(6, () -> { KotmSig.slam(this, ahead(4, 0, 0), 5, 30, "star_burst", 1.0F, 1.0, 0.8); });
        after(24, () -> { KotmSig.rain(this, t.position(), 12, 12, 0, 3, "star_mark", "star_burst", 1.0F, 3, 28); });
        after(48, () -> { KotmSig.ring(this, 10, 8, 0, 1, "star_burst", 1.2F, 3, 30); });
    }
}
