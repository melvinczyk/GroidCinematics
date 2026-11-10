package com.groid.cinematics.added.kotm.nectra;

import com.groid.cinematics.added.kotm.KotmBeast;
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
 * GROID: the Nectra (KOTM Sharp Sweet by Kody P): a flier. Its 800 tick clock, scratch, sting, spin, the poison cloud and the last laugh at its killer are the original's. Not ported: taming,
 * riding, the hive and honey blocks, healing items, the Royal Nectar drops, the theme. Its "invincible" flag was never read by anything in the original, so the cloud grants no invincibility.
 */
public class NectraEntity extends KotmBeast {
    private static final int CYCLE = 800;
    private static final int CLOUD_TICKS = 240;

    private int cloud;
    private Entity killer;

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
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new FlyAtTarget());
    }

    /** Flies straight at the target's eyes and hits on touching it. */
    private final class FlyAtTarget extends Goal {
        FlyAtTarget() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return getTarget() != null && !getMoveControl().hasWanted() && !isRooted() && dive <= 0;
        }

        @Override
        public boolean canContinueToUse() {
            return getMoveControl().hasWanted() && getTarget() != null && getTarget().isAlive() && !isRooted() && dive <= 0;
        }

        @Override
        public void start() {
            Vec3 v = getTarget().getEyePosition(1.0F);
            moveControl.setWantedPosition(v.x, v.y, v.z, 4.0D);
        }

        @Override
        public void tick() {
            LivingEntity t = getTarget();
            if (getBoundingBox().intersects(t.getBoundingBox())) {
                doHurtTarget(t);
            } else if (distanceToSqr(t) < 38.0D) {
                Vec3 v = t.getEyePosition(1.0F);
                moveControl.setWantedPosition(v.x, v.y, v.z, 4.0D);
            }
        }
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("scratch", this::scratch);
        moves.put("hive_mound", () -> { LivingEntity t = getTarget(); if (t != null) hiveMound(t); });
        moves.put("sting", this::sting);
        moves.put("spin", this::spin);
        moves.put("cloud", this::cloud);
        moves.put("roar", this::roar);
    }

    /**
     * GROID: the hive (docs/KOTM_OVERHAUL.md): she does not fight alone and she does not fight clean. Her drones fly in order: a ring that closes on
     * where the target stood, with one gap in it, and a column that hunts the target like a snake. She seals the target in a cell of comb (struck
     * open from inside, or by a friend) and follows it with the sting dive: the stinger stays in the ground seeping poison until she comes back
     * for it, and without it she cannot sting and every blow counts for more: the opening. Enraged, ring and column together.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("scratch", 8, 4, 40, 31, t -> { faceNow(t); scratch(); }));
        a.add(Attack.melee("spin", 8, 3, 60, 16, t -> { faceNow(t); spin(); }));
        a.add(Attack.melee("sting", 8, 4, 50, 25, t -> { faceNow(t); sting(); }).when(t -> stinger == null));
        a.add(Attack.ranged("comb_cell", 4, 40, 5, 200, 28, this::combCell).then("sting_dive"));
        a.add(Attack.ranged("sting_dive", 5, 44, 5, 160, 40, this::stingDive).when(t -> stinger == null));
        a.add(Attack.ranged("drone_ring", 4, 50, 5, 220, 40, t -> { command(); after(12, () -> droneRing(t)); }));
        a.add(Attack.ranged("drone_column", 6, 60, 5, 220, 40, t -> { command(); after(12, () -> droneColumn(t)); }));
        a.add(Attack.ranged("cloud", 0, 30, 1, 500, 60, t -> cloud()));
        a.add(Attack.ranged("hive_mound", 0, 50, 4, 500, 48, this::hiveMound).when(t -> hive == null || hive.isRemoved()));
        a.add(Attack.ranged("royal_guard", 4, 60, 8, 320, 40, t -> { command(); after(12, () -> { droneRing(t); droneColumn(t); }); }).rage());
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
            server().sendParticles(ParticleTypes.DRIPPING_HONEY, at.x, at.y + 2, at.z, 30, 1.5, 1, 1.5, 0);
            int[] hp = {6};
            hive = KotmFx.prop(this, "hive_mound", at, 2.6F, 600).anim("breathe").fixedFacing(random.nextFloat() * 360, 0);
            hive.tick(p -> {
                int i = p.tickCount;
                if (i % 10 == 0) server().sendParticles(ParticleTypes.FALLING_HONEY, at.x, at.y + 2.5, at.z, 3, 1.2, 0.6, 1.2, 0);
                if (i % 40 == 0 && distanceToSqr(at) < 8 * 8 && getHealth() < getMaxHealth()) {
                    heal(getMaxHealth() * 0.012F);
                    server().sendParticles(ParticleTypes.HEART, getX(), getY() + 2, getZ(), 2, 0.6, 0.6, 0.6, 0);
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
                for (LivingEntity v : KotmFx.around(level(), this, g, 3.2)) if (KotmFx.hit(this, v, dmg(30), true)) v.addEffect(new MobEffectInstance(MobEffects.POISON, 160, 2, false, true));
                KotmFx.crater(server(), g, 1.8, 8);
                KotmFx.shake(server(), g, 22, 1.0F, 10);
                sound(SoundEvents.TRIDENT_HIT_GROUND, 4F, 0.5F);
                hideBone("stinger", true);
                stingerAge = 0;
                stinger = KotmFx.prop(this, "nectra_stinger", g.add(0, 1.0, 0), 3.0F, 400).anim("seep").fixedFacing(random.nextFloat() * 360, -84);
                KotmFx.zone(this, g, 4.5, 200, 1, 4, palette());
                setDeltaMovement(0, 0.7, 0);
            }
        }
        hasImpulse = true;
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
        if (cloud > 0) cloudTick();
        if (dive > 0) diveTick();
        stingerTick();
    }

    /** The original lifts every player it does not hit a little: the wind of the blow. */
    private void lift(Entity target, double range, double others, double self) {
        for (Player p : server().players()) {
            if (p == target) p.setDeltaMovement(p.getDeltaMovement().x, self, p.getDeltaMovement().z);
            else if (p.distanceTo(this) <= range) p.setDeltaMovement(p.getDeltaMovement().x, others, p.getDeltaMovement().z);
            else continue;
            p.hurtMarked = true;
        }
    }

    /** The rider's roar (the original plays the Dragan's roar for it), given to the AI like the Dragan's. */
    private void roar() {
        play("roar", 40);
        sound(com.groid.cinematics.added.kotm.dragan.DraganReg.ROAR.get(), 3.0F);
    }

    private void scratch() {
        play("attack2", 31);
        sound(SoundEvents.ENDER_DRAGON_GROWL, 3.0F, 1.2F);
        server().sendParticles(ParticleTypes.ENCHANT, getX(), getY() + 2.0D, getZ(), 40, 2.0D, 1.0D, 2.0D, 0.2D);
        after(8, () -> {
            LivingEntity t = getTarget();
            if (t == null) return;
            t.hurt(hit(), 12.0F);
            server().sendParticles(ParticleTypes.CRIT, t.getX(), t.getY() + 1.0D, t.getZ(), 40, 1.0D, 1.0D, 1.0D, 0.3D);
            level().playSound(null, t.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 4.0F, 0.5F);
            lift(t, 20.0D, 0.3D, 1.2D);
        });
    }

    private void sting() {
        play("attack3", 25);
        server().sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + 2.0D, getZ(), 40, 1.0D, 1.0D, 1.0D, 0.1D);
        sound(SoundEvents.SPIDER_AMBIENT, 3.0F, 0.6F);
        after(16, () -> {
            LivingEntity t = getTarget();
            if (t == null) return;
            t.hurt(hit(), 18.0F);
            t.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 2, false, true));
            server().sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, t.getX(), t.getY() + 1.0D, t.getZ(), 60, 1.0D, 1.0D, 1.0D, 0.2D);
            server().sendParticles(ParticleTypes.CRIT, t.getX(), t.getY() + 1.0D, t.getZ(), 25, 0.5D, 0.5D, 0.5D, 0.2D);
            level().playSound(null, t.blockPosition(), SoundEvents.GENERIC_HURT, SoundSource.HOSTILE, 4.0F, 0.5F);
            lift(t, 18.0D, 0.25D, 1.0D);
        });
    }

    private void spin() {
        play("attack4", 16);
        sound(SoundEvents.ENDER_DRAGON_FLAP, 5.0F, 0.6F);
        server().sendParticles(ParticleTypes.CLOUD, getX(), getY() + 1.0D, getZ(), 80, 3.0D, 1.0D, 3.0D, 0.2D);
        after(6, () -> {
            LivingEntity t = getTarget();
            if (t == null) return;
            t.hurt(hit(), 8.0F);
            Vec3 d = t.position().subtract(position()).normalize();
            fling(t, d.x * 2.5D, 0.8D, d.z * 2.5D);
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 3));
            server().sendParticles(ParticleTypes.EXPLOSION, t.getX(), t.getY() + 1.0D, t.getZ(), 5, 1.0D, 1.0D, 1.0D, 0.0D);
            server().sendParticles(ParticleTypes.CLOUD, t.getX(), t.getY(), t.getZ(), 60, 2.0D, 1.0D, 2.0D, 0.2D);
            level().playSound(null, t.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 4.0F, 0.8F);
            lift(t, 25.0D, 0.35D, 1.0D);
            addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 2));
        });
    }

    /** The ability: a 25 block poison cloud for 12 seconds; strength, resistance, regeneration to itself. */
    private void cloud() {
        play("ability", 201);
        sound(SoundEvents.BEACON_ACTIVATE, 5.0F, 0.6F);
        sound(SoundEvents.ENDER_DRAGON_FLAP, 5.0F, 0.5F);
        sound(NectraReg.ROAR.get(), 1.0F, 0.8F);
        sound(NectraReg.ABILITY.get(), 1.0F);
        cloud = CLOUD_TICKS;
        after(22, () -> {
            cloudParticles(800, 0.4D, 0.8D, 0.05D, 3);
            sound(SoundEvents.EVOKER_PREPARE_ATTACK, 6.0F, 0.5F);
            removeAllEffects();
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 240, 1));
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 240, 2));
            addEffect(new MobEffectInstance(MobEffects.REGENERATION, 240, 2));
            addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 240, 0));
            for (LivingEntity t : foes(25.0D)) {
                t.addEffect(new MobEffectInstance(MobEffects.POISON, 240, 2));
                t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 240, 3));
                t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 240, 3));
                t.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 160, 0));
                t.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 240, 3));
                t.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 0));
                t.addEffect(new MobEffectInstance(MobEffects.HUNGER, 240, 2));
                t.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0));
            }
        });
    }

    private void cloudTick() {
        cloud--;
        cloudParticles(40, 0.3D, 0.5D, 0.03D, 2);
        for (LivingEntity t : foes(25.0D)) {
            t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 2, false, false));
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2, false, false));
            t.addEffect(new MobEffectInstance(MobEffects.POISON, 40, 1, false, false));
        }
    }

    private void cloudParticles(int n, double spread, double rise, double speed, int count) {
        ServerLevel s = server();
        for (int i = 0; i < n; i++) {
            double a = Math.random() * Math.PI * 2.0D, r = Math.random() * 25.0D;
            double x = getX() + Math.cos(a) * r, y = getY() + Math.random() * 20.0D, z = getZ() + Math.sin(a) * r;
            s.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, x, y, z, 2, spread, spread, spread, speed);
            s.sendParticles(ParticleTypes.END_ROD, x, y, z, count, spread, rise, spread, 0.05D);
        }
    }

    @Override
    public void die(DamageSource source) {
        killer = source.getEntity();
        super.die(source);
    }

    /** The last laugh: a second after it dies a line of flame runs to whoever killed it, and half a second on a blast and 100 damage land on them. */
    @Override
    protected int deathTicks() {
        return killer != null ? 31 : 20;
    }

    @Override
    protected void tickDeath() {
        super.tickDeath();
        if (level().isClientSide || killer == null) return;
        if (deathTime == 20) {
            sound(NectraReg.ROAR.get(), 3.0F, 0.5F);
            Vec3 start = new Vec3(getX(), getY() + 2.0D, getZ());
            Vec3 d = killer.position().subtract(start).normalize();
            ServerLevel s = server();
            for (int i = 0; i < 45; i++) {
                Vec3 b = start.add(d.scale(i));
                s.sendParticles(ParticleTypes.FLAME, b.x, b.y, b.z, 60, 1.3D, 1.3D, 1.3D, 0.15D);
                s.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, b.x, b.y, b.z, 30, 0.8D, 0.8D, 0.8D, 0.1D);
                s.sendParticles(ParticleTypes.LARGE_SMOKE, b.x - d.x, b.y, b.z - d.z, 20, 0.8D, 0.8D, 0.8D, 0.05D);
                s.sendParticles(ParticleTypes.CRIT, b.x, b.y, b.z, 10, 1.0D, 1.0D, 1.0D, 0.1D);
            }
        } else if (deathTime == 30) {
            level().explode(null, killer.getX(), killer.getY(), killer.getZ(), 20.0F, Level.ExplosionInteraction.MOB);
            killer.hurt(damageSources().mobAttack(this), 100.0F);
            ServerLevel s = server();
            s.sendParticles(ParticleTypes.EXPLOSION_EMITTER, killer.getX(), killer.getY(), killer.getZ(), 3, 0.0D, 0.0D, 0.0D, 0.0D);
            s.sendParticles(ParticleTypes.FLAME, killer.getX(), killer.getY(), killer.getZ(), 150, 2.0D, 2.0D, 2.0D, 0.3D);
            s.sendParticles(ParticleTypes.ASH, killer.getX(), killer.getY(), killer.getZ(), 100, 2.0D, 2.0D, 2.0D, 0.2D);
        }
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
}
