package com.groid.cinematics.added.kotm.nectra;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.KotmSig;
import com.groid.cinematics.added.kotm.KotmStrike;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Nectra (KOTM Sharp Sweet by Kody P): a flier. Its poison cloud and its last laugh (a line of flame) are gone (0.206); its blows are its own. Not ported: taming,
 * riding, the hive and honey blocks, healing items, the Royal Nectar drops, the theme.
 */
public class NectraEntity extends KotmBeast {
    // GROID: its own colours for its effects (vfx/kotm/nectra/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0xFFC23A; }

    @Override
    public int vfxTint2() { return 0xB6FF3A; }

    private static final int CYCLE = 800;


    public NectraEntity(EntityType<? extends NectraEntity> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.moveControl = new FlyingMoveControl(this, 10, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.MAX_HEALTH, 800.0D).add(Attributes.ARMOR, 5.0D).add(Attributes.ATTACK_DAMAGE, 28.0D)
                .add(Attributes.FOLLOW_RANGE, 82.0D).add(Attributes.KNOCKBACK_RESISTANCE, 5.0D).add(Attributes.ATTACK_KNOCKBACK, 12.0D).add(Attributes.FLYING_SPEED, 0.3D);
    }

    @Override
    protected PathNavigation createNavigation(Level world) {
        return new FlyingPathNavigation(this, world);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("swarm", () -> { LivingEntity t = getTarget(); if (t != null) swarm(t); });
        moves.put("decree", () -> { LivingEntity t = getTarget(); if (t != null) decree(t); });
        moves.put("hive_mound", () -> { LivingEntity t = getTarget(); if (t != null) hiveMound(t); });
        moves.put("roar", this::roar);
    }

    /**
     * GROID 0.206 (docs/beasts/KOTM.md "Round five"): the hive, and its queen's own sting. She comes in (her old flight goal hit on touch and lifted
     * every player within twenty blocks: gone) and fights with her body: a rake of her forelegs, a stinger jab, a buffet of her wings all round; the
     * sting dive drives her stinger in from above and leaves it there: in the quarry, poisoning it, if it struck, else in the ground; until she
     * tears it back she cannot sting and every blow on her counts for more (the opening). Her comb cell walls the quarry in, her drones fly in a
     * ring and a column, her hive mound looses them. The poison cloud, the dive's poison pool and the death's line of flame are gone.
     */
    @Override
    protected boolean stomps() { return false; }

    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(combo("barrage", "g_barrage", 0, 12, 6, 200, new double[] {0.45, 1.23, 1.81, 2.89}, "swarm_burst", false, 0.9F, KotmBeast.CROWD));
        a.add(combo("hive_crush", "g_hive_crush", 0, 10, 6, 200, new double[] {0.25, 1.53}, null, false, 1.1F, KotmBeast.PUNISH));
        a.add(breath("hive_ray", 14, 70, 7, 260, 30, 56, 1.4F, 2.0F, 2.8F));
        a.add(Attack.ranged("swarm", 3, 16, 4, 300, 54, this::swarm).tag(KotmBeast.PUNISH));
        a.add(Attack.ranged("decree", 6, 20, 3, 360, 44, this::decree).tag(KotmBeast.CROWD));
        a.add(blow("rake", 6, 20, rakeStrike()).when(t -> Math.abs(bearing(t)) < 70).then("sting"));
        a.add(blow("sting", 5, 40, jabStrike()).when(t -> stinger == null && Math.abs(bearing(t)) < 45));
        a.add(blow("buffet", 3, 80, buffetStrike()).tag(KotmBeast.CROWD | KotmBeast.GUARD));
        a.add(Attack.ranged("comb_cell", 4, 30, 5, 200, 28, this::combCell).then("sting_dive").tag(KotmBeast.PUNISH));
        a.add(Attack.ranged("sting_dive", 4, 40, 6, 140, 40, this::stingDive).when(t -> stinger == null).tag(KotmBeast.GAP | KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("drone_ring", 6, 50, 4, 240, 40, t -> { command(); after(12, () -> droneRing(t)); }).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("drone_column", 8, 60, 4, 240, 40, t -> { command(); after(12, () -> droneColumn(t)); }));
        a.add(Attack.ranged("hive_mound", 0, 50, 3, 500, 48, this::hiveMound).when(t -> hive == null || hive.isRemoved()).tag(KotmBeast.GUARD));
        a.add(Attack.ranged("royal_guard", 4, 60, 8, 320, 40, t -> { command(); after(12, () -> { droneRing(t); droneColumn(t); }); }).rage());
    }

    @Override
    protected double engageReach() {
        return 1.8;
    }

    /** attack: her forelegs raked down across what is before her (live 6 to 8). */
    private KotmStrike rakeStrike() {
        return KotmStrike.of("attack", 18, 6).band(40, -40, 0, 6.5, -5, 4).live(3, true).damage(16).knock(0.7, 0.3, true).track(16, 0)
                .onContact(b -> sound(SoundEvents.PLAYER_ATTACK_STRONG, 2.5F, 0.6F));
    }

    /** k_jab: the abdomen drawn up behind her and swung under, the stinger driven into what is before and below her at tick 10. */
    private KotmStrike jabStrike() {
        return KotmStrike.of("k_jab", 24, 10).band(-35, 35, 0, 6.8, -6, 3).live(2, false).damage(22).pierce().knock(0.5, 0.2, false).track(14, 0).step(0.3, 5, 4)
                .onContact(b -> sound(SoundEvents.BEE_STING, 4F, 0.5F))
                .onHit((b, v) -> v.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 2, false, true)));
    }

    /** attack4: her wings beaten hard all round her (live 3 to 6): what is near her is struck and thrown off. */
    private KotmStrike buffetStrike() {
        return KotmStrike.of("attack4", 18, 3).band(-180, 180, 0, 7, -6, 5).live(4, false).damage(14).knock(1.8, 0.5, false).track(0, 0)
                .onContact(b -> sound(SoundEvents.ENDER_DRAGON_FLAP, 5.0F, 0.6F));
    }

    /** Under her or at her back: the wing buffet. */
    @Override
    protected void answerHug(LivingEntity t, boolean behind) {
        strike(t, buffetStrike());
    }

    private com.groid.cinematics.added.kotm.fx.KotmPropEntity stinger;
    private int stingerAge, dive;
    private Vec3 diveAt = Vec3.ZERO;

    @Override
    protected boolean brainFree() {
        return dive <= 0;
    }

    private void command() {
        play("k_command", 40);
        root(30);
        sound(SoundEvents.BEEHIVE_EXIT, 4F, 0.5F);
        sound(NectraReg.ROAR.get(), 1.5F, 1.4F);
    }

    private com.groid.cinematics.added.kotm.fx.KotmPropEntity drone(Vec3 at, int life) {
        return KotmFx.prop(this, "bee_drone", at, 2.4F, life).anim("buzz");
    }

    private void droneSting(com.groid.cinematics.added.kotm.fx.KotmPropEntity p, Map<Integer, Integer> stung, float damage) {
        for (LivingEntity v : KotmFx.around(level(), this, p.position(), 1.1)) {
            if (stung.getOrDefault(v.getId(), -99) > p.tickCount - 12) continue;
            stung.put(v.getId(), p.tickCount);
            if (!KotmFx.hit(this, v, dmg(damage), true)) continue;
            v.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 1, false, true));
            level().playSound(null, v.blockPosition(), SoundEvents.BEE_STING, SoundSource.HOSTILE, 2F, 1F);
        }
    }

    private com.groid.cinematics.added.kotm.fx.KotmPropEntity hive;

    /**
     * The hive mound (k_build): she hangs over the ground and pumps out a dome of comb. For thirty seconds it looses a drone every two and a half
     * seconds at the nearest foe (a straight dart that stings and poisons), and mends her while she is near it. Six blows break it, and breaking
     * it brings her down on the breaker.
     */
    private void hiveMound(LivingEntity t) {
        play("k_build", 48);
        root(48);
        sound(SoundEvents.BEEHIVE_WORK, 4F, 0.6F);
        after(30, () -> {
            Vec3 at = new Vec3(getX(), KotmFx.groundY(level(), getX(), getY(), getZ()), getZ());
            level().playSound(null, at.x, at.y, at.z, SoundEvents.HONEY_BLOCK_PLACE, SoundSource.HOSTILE, 4F, 0.5F);
            fx("blast", at).scale(0.6).send();
            int[] hp = {6};
            hive = KotmFx.prop(this, "hive_mound", at, 2.6F, 600).anim("breathe").fixedFacing(random.nextFloat() * 360, 0);
            hive.tick(p -> {
                int i = p.tickCount;
                if (i % 10 == 0) server().sendParticles(ParticleTypes.FALLING_HONEY, at.x, at.y + 2.5, at.z, 3, 1.2, 0.6, 1.2, 0);
                if (i % 40 == 0 && distanceToSqr(at) < 8 * 8 && getHealth() < getMaxHealth()) {
                    heal(getMaxHealth() * 0.012F);
                }
                for (LivingEntity v : KotmFx.around(level(), this, at.add(0, 1, 0), 3.2)) {
                    if (!(v.swinging && v.swingTime == 1)) continue;
                    level().playSound(null, at.x, at.y, at.z, SoundEvents.BEEHIVE_SHEAR, SoundSource.HOSTILE, 3F, 0.7F);
                    if (--hp[0] <= 0) {
                        server().sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.HONEYCOMB_BLOCK.defaultBlockState()), at.x, at.y + 1, at.z, 50, 1.2, 0.8, 1.2, 0.2);
                        sound(NectraReg.ROAR.get(), 4F, 0.7F);
                        setTarget(v);
                        p.discard();
                        return;
                    }
                }
                if (i % 50 == 25) {
                    LivingEntity foe = KotmFx.around(level(), this, at, 24).stream().min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(at))).orElse(null);
                    if (foe != null) { p.anim("burst"); after(8, () -> { if (!p.isRemoved()) p.anim("breathe"); }); dart(at.add(0, 2.4, 0), foe); }
                }
            }).end(p -> { server().sendParticles(ParticleTypes.FALLING_HONEY, at.x, at.y + 1, at.z, 30, 1, 0.5, 1, 0); p.discard(); });
        });
    }

    /** A drone out of the hive: straight at its foe, turning a little, stinging once on the way. */
    private void dart(Vec3 from, LivingEntity foe) {
        Vec3[] vel = {foe.getBoundingBox().getCenter().subtract(from).normalize().scale(0.8)};
        Map<Integer, Integer> stung = new java.util.HashMap<>();
        level().playSound(null, from.x, from.y, from.z, SoundEvents.BEE_LOOP_AGGRESSIVE, SoundSource.HOSTILE, 2F, 1.3F);
        drone(from, 60).tick(p -> {
            if (foe.isAlive()) vel[0] = vel[0].add(foe.getBoundingBox().getCenter().subtract(p.position()).normalize().scale(0.05)).normalize().scale(0.8);
            Vec3 at = p.position().add(vel[0]);
            p.setYRot((float) (Mth.atan2(vel[0].x, vel[0].z) * Mth.RAD_TO_DEG));
            p.setXRot((float) (Mth.atan2(vel[0].y, vel[0].horizontalDistance()) * Mth.RAD_TO_DEG));
            p.setPos(at);
            droneSting(p, stung, 7);
            if (!stung.isEmpty()) { server().sendParticles(ParticleTypes.POOF, at.x, at.y, at.z, 4, 0.1, 0.1, 0.1, 0.02); p.discard(); }
        });
    }

    /** The ring: twelve places round where the target stands, eleven drones (one place is left open). It turns and closes for three and a half seconds; then they sting inward and are spent. */
    private void droneRing(LivingEntity t) {
        fxOn("drones", 0, 2, 0).send();
        Vec3 c = t.position().add(0, 1, 0);
        int gap = random.nextInt(12);
        Map<Integer, Integer> stung = new java.util.HashMap<>();
        KotmFx.ring(this, t.position(), 11, 70, palette());
        for (int i = 0; i < 12; i++) {
            if (i == gap) continue;
            double a0 = Math.PI * 2 * i / 12;
            drone(c.add(Math.cos(a0) * 11, 0, Math.sin(a0) * 11), 76).tick(p -> {
                double u = Math.min(1, p.tickCount / 70.0), r = 11 - 9.6 * u, an = a0 + p.tickCount * 0.02;
                Vec3 at = c.add(Math.cos(an) * r, Math.sin(p.tickCount * 0.3 + a0) * 0.3, Math.sin(an) * r);
                p.setYRot((float) (Mth.atan2(c.x - at.x, c.z - at.z) * Mth.RAD_TO_DEG));
                p.setPos(at);
                droneSting(p, stung, 6);
                if (p.tickCount == 72) for (LivingEntity v : KotmFx.around(level(), this, c, 2.2)) { KotmFx.hit(this, v, dmg(4), true); v.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 2, false, true)); }
            });
        }
    }

    /** The column: nine drones nose to tail, the first hunting the target, the rest in its track, for six seconds. */
    private void droneColumn(LivingEntity t) {
        java.util.List<Vec3> track = new java.util.ArrayList<>();
        Vec3[] head = {position().add(0, 2, 0)};
        Vec3[] vel = {t.position().subtract(head[0]).normalize().scale(0.5)};
        Map<Integer, Integer> stung = new java.util.HashMap<>();
        for (int i = 0; i < 9; i++) {
            int k = i;
            drone(head[0], 120).tick(p -> {
                if (k == 0) {
                    LivingEntity tt = getTarget();
                    if (tt != null) vel[0] = vel[0].add(tt.getBoundingBox().getCenter().subtract(head[0]).normalize().scale(0.07)).normalize().scale(0.5);
                    head[0] = head[0].add(vel[0]);
                    track.add(0, head[0]);
                    if (track.size() > 40) track.remove(track.size() - 1);
                }
                Vec3 at = track.isEmpty() ? head[0] : track.get(Math.min(track.size() - 1, k * 3));
                Vec3 d = at.subtract(p.position());
                if (d.lengthSqr() > 1e-4) { p.setYRot((float) (Mth.atan2(d.x, d.z) * Mth.RAD_TO_DEG)); p.setXRot((float) (Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG)); }
                p.setPos(at);
                droneSting(p, stung, 5);
            });
        }
    }

    /**
     * The comb cell (k_seal: it sets at 12): a ring where the target stands; whoever is still in it is walled into a cell of comb for five seconds,
     * smothering. Five strokes from inside, or two from anyone beside it, break it.
     */
    private void combCell(LivingEntity t) {
        fx("cell", t.position()).send();
        faceNow(t);
        play("k_seal", 28);
        root(20);
        Vec3 where = t.position();
        KotmFx.ring(this, where, 2.4, 12, palette());
        after(12, () -> {
            if (!t.isAlive() || t.position().distanceToSqr(where) > 2.8 * 2.8) return;
            Vec3 at = t.position();
            int[] left = {5};
            level().playSound(null, at.x, at.y, at.z, SoundEvents.HONEY_BLOCK_PLACE, SoundSource.HOSTILE, 3F, 0.6F);
            KotmFx.prop(this, "honey_cell", at, 2.4F, 100).anim("set").fixedFacing(0, 0).tick(p -> {
                if (!t.isAlive()) { p.discard(); return; }
                if (t.position().distanceToSqr(at) > 0.04) {
                    if (t instanceof net.minecraft.server.level.ServerPlayer sp) sp.connection.teleport(at.x, at.y, at.z, sp.getYRot(), sp.getXRot());
                    else t.setPos(at);
                }
                t.setDeltaMovement(Vec3.ZERO);
                if (t.swinging && t.swingTime == 1) left[0]--;
                for (LivingEntity v : KotmFx.around(level(), this, at, 3.5)) if (v != t && v.swinging && v.swingTime == 1) left[0] -= 3;
                if (p.tickCount % 20 == 10) KotmFx.hit(this, t, dmg(4), true);
                if (left[0] <= 0) {
                    level().playSound(null, at.x, at.y, at.z, SoundEvents.HONEY_BLOCK_BREAK, SoundSource.HOSTILE, 3F, 0.8F);
                    server().sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.HONEYCOMB_BLOCK.defaultBlockState()), at.x, at.y + 1, at.z, 40, 0.7, 1, 0.7, 0.1);
                    p.discard();
                }
            });
        });
    }

    /**
     * The sting dive (k_stingdive): she climbs for half a second and comes down stinger first on where the target stood. The stinger stays in
     * the ground, seeping a pool of poison, for ten seconds; then she goes back for it. Until she has it she cannot sting, and blows against her
     * count two fifths again.
     */
    private void stingDive(LivingEntity t) {
        faceNow(t);
        play("k_stingdive", 32);
        diveAt = t.position();
        dive = 30;
        KotmFx.ring(this, diveAt, 3, 26, palette());
        sound(NectraReg.ROAR.get(), 2F, 1.5F);
    }

    private void diveTick() {
        dive--;
        getNavigation().stop();
        if (dive > 20) setDeltaMovement(0, 0.5, 0);
        else {
            Vec3 d = diveAt.add(0, 1.5, 0).subtract(position());
            setDeltaMovement(d.length() > 1.6 ? d.normalize().scale(1.6) : d);
            if (d.lengthSqr() < 6 || dive == 0) {
                dive = 0;
                Vec3 g = new Vec3(diveAt.x, KotmFx.groundY(level(), diveAt.x, diveAt.y + 1, diveAt.z), diveAt.z);
                LivingEntity[] in = {null};
                strike(getTarget(), KotmStrike.of(null, 1, 0).band(-180, 180, 0, 4.5, -4, 3).live(1, false).damage(30).pierce().knock(0.4, 0.2, false).track(0, 0)
                        .onHit((b, v) -> { v.addEffect(new MobEffectInstance(MobEffects.POISON, 160, 2, false, true)); if (in[0] == null) in[0] = v; }));
                KotmFx.crater(server(), g, 1.8, 8);
                KotmFx.shake(server(), g, 22, 1.0F, 10);
                sound(SoundEvents.TRIDENT_HIT_GROUND, 4F, 0.5F);
                after(1, () -> leaveStinger(g, in[0]));
                setDeltaMovement(0, 0.7, 0);
            }
        }
        hasImpulse = true;
    }

    /**
     * The stinger left behind: in the one it struck (it rides them, poisoning them twice a second, and comes out on its own after ten seconds or
     * when she tears it back), or in the ground where it went in.
     */
    private void leaveStinger(Vec3 ground, LivingEntity in) {
        hideBone("stinger", true);
        stingerAge = 0;
        Vec3 at = in != null && in.isAlive() ? in.position().add(0, in.getBbHeight() * 0.6, 0) : ground.add(0, 1.0, 0);
        stinger = KotmFx.prop(this, "nectra_stinger", at, in != null ? 1.4F : 3.0F, 400).anim("seep").fixedFacing(random.nextFloat() * 360, -84);
        if (in != null) {
            stinger.tick(p -> {
                if (!in.isAlive() || p.tickCount > 200) { p.discard(); return; }
                p.setPos(in.getX(), in.getY() + in.getBbHeight() * 0.6, in.getZ());
                if (p.tickCount % 10 == 0) { KotmFx.hit(this, in, dmg(2), true); in.addEffect(new MobEffectInstance(MobEffects.POISON, 30, 1, false, true)); }
            });
            sound(SoundEvents.BEE_STING, 4F, 0.4F);
        }
    }

    private void stingerTick() {
        if (stinger == null) return;
        stingerAge++;
        if (stinger.isRemoved()) { stinger = null; hideBone("stinger", false); return; }
        if (stingerAge < 200 || isActing() || dive > 0) return;
        Vec3 d = stinger.position().add(0, 2, 0).subtract(position());              // she goes back for it
        getNavigation().stop();
        setDeltaMovement(d.length() > 0.9 ? d.normalize().scale(0.9) : d);
        hasImpulse = true;
        if (d.lengthSqr() < 16) {
            stinger.discard();
            stinger = null;
            hideBone("stinger", false);
            sound(SoundEvents.BEEHIVE_ENTER, 3F, 0.6F);
        }
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        return super.hurt(s, stinger != null ? amount * 1.4F : amount);
    }

    @Override
    public FxPalette palette() {
        return FxPalette.GOLD;
    }

    @Override
    protected String roarAnim() {
        return "roar";
    }

    @Override
    protected String defaultTexture() {
        return "nectra";
    }

    @Override
    protected String loopAnim(boolean moving) {
        return moving ? "fly" : "idle";
    }

    @Override
    protected String meleeAnim() {
        return "attack";
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.getDirectEntity() instanceof net.minecraft.world.entity.projectile.ThrownPotion || s.getDirectEntity() instanceof net.minecraft.world.entity.AreaEffectCloud
                || s.is(DamageTypes.FALL) || s.is(DamageTypes.DRAGON_BREATH);
    }

    @Override
    protected void combatTick(LivingEntity target) {
        if (tickCount % 5 == 0 && level().getFluidState(blockPosition()).isEmpty()) carve(3, 6, 1.0F);
        if (dive > 0) diveTick();
        stingerTick();
    }

    /** The rider's roar (the original plays the Dragan's roar for it), given to the AI like the Dragan's. */
    private void roar() {
        play("roar", 40);
        sound(com.groid.cinematics.added.kotm.dragan.DraganReg.ROAR.get(), 3.0F);
    }

    /** Her death: the stinger she still has is flung at whoever killed her (a modelled thing, a real blow: it can be dodged). */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level().isClientSide || stinger != null || !(source.getEntity() instanceof LivingEntity k) || !k.isAlive()) return;
        Vec3 from = position().add(0, 2.5, 0), d = k.getBoundingBox().getCenter().subtract(from).normalize().scale(1.6);
        hideBone("stinger", true);
        sound(NectraReg.ROAR.get(), 3.0F, 0.5F);
        KotmFx.prop(this, "nectra_stinger", from, 2.0F, 60).anim("seep").motion(d)
                .hit(1.0, (p, v) -> { if (KotmFx.hit(this, v, 30, true)) v.addEffect(new MobEffectInstance(MobEffects.POISON, 160, 2)); p.discard(); })
                .land(p -> p.discard());
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return NectraReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return NectraReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return NectraReg.HURT.get();
    }

    /** Swarm: a sting, a cone of the swarm and a plunge, the drones bursting at each. (clip g_swarm, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void swarm(LivingEntity t) {
        faceNow(t);
        play("g_swarm", 54);
        root(52);
        after(9, () -> { KotmSig.slam(this, ahead(4, 0, 0), 4, 26, "swarm_burst", 0.9F, 1.0, 0.6); });
        after(25, () -> { KotmSig.cone(this, 10, 70, 30, 1.4, 0.5, 0, "swarm_burst", 4, 2); });
        after(46, () -> { KotmSig.slam(this, ahead(5, 0, 0), 6, 44, "swarm_burst", 1.5F, 1.4, 0.9); });
    }

    /** Royal Decree: the queen commands, and the drones erupt in a ring round her and over the quarry. (clip g_decree, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void decree(LivingEntity t) {
        faceNow(t);
        play("g_decree", 44);
        root(42);
        after(32, () -> { KotmSig.ring(this, 10, 7, 0, 1, "drone_burst", 1.0F, 3, 24); });
        after(38, () -> { KotmSig.rain(this, t.position(), 6, 6, 0, 2, null, "drone_burst", 1.0F, 2.6, 26); });
    }
}
