package com.groid.cinematics.added.kotm.dragan;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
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
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Dragan (KOTM Sharp Sweet by Kody P). Its lock-on, teleport behind whoever hits it hard, buzzsaws, impales and shotgun laser are the
 * original's. The rider's roar and flying charge go to the AI. The custom power particle is an electric spark here. Not ported: taming, riding, the worn Dragan Arms (a player's item), repair items, drops.
 */
public class DraganEntity extends KotmBeast {
    private static final EntityDataAccessor<Boolean> GUARDING = SynchedEntityData.defineId(DraganEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> FLYING = SynchedEntityData.defineId(DraganEntity.class, EntityDataSerializers.BOOLEAN);
    private static final double EYE = 12.5D;

    private int teleportCooldown;
    private boolean charging;
    private int chargeTicks;

    public DraganEntity(EntityType<? extends DraganEntity> type, Level level) {
        super(type, level);
        this.xpReward = 300;
        this.setMaxUpStep(6.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.MAX_HEALTH, 1100.0D).add(Attributes.ARMOR, 12.0D).add(Attributes.ATTACK_DAMAGE, 26.0D)
                .add(Attributes.FOLLOW_RANGE, 112.0D).add(Attributes.KNOCKBACK_RESISTANCE, 4.0D).add(Attributes.ATTACK_KNOCKBACK, 6.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(GUARDING, false);
        entityData.define(FLYING, false);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("swipe", this::swipe);
        moves.put("guillotine", () -> { LivingEntity t = getTarget(); if (t != null) guillotine(t); });
        moves.put("impale", this::impale);
        moves.put("buzzsaw", this::buzzsaw);
        moves.put("whirl", this::whirl);
        moves.put("laser", this::laser);
        moves.put("roar", this::roar);
        moves.put("charge", this::startCharge);
        moves.put("wind", () -> wind(36));
    }

    /**
     * GROID: the duelist (docs/KOTM_OVERHAUL.md). Everything it does is a blade. Three strings of the four sabers (the upper pair's cross-cut, the lower
     * pair's scissor that drags the target in, then an impale, the whirl or the saw) that leave it winded: the opening. Its guard is a parry: arrows come
     * back, a blade is answered from behind. The saw at its waist is thrown and runs the ground, off the walls and home again; the upper sabers are
     * thrown and return. While either is away it has neither its guard nor its blink. Enraged, the onslaught: a string, a blink, a string.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("string_impale", 9, 6, 90, 74, t -> string(t, 0)).when(t -> !sabersOut));
        a.add(Attack.melee("string_whirl", 9, 4, 160, 100, t -> string(t, 1)).when(t -> !sabersOut && saw == null));
        a.add(Attack.melee("string_saw", 9, 4, 130, 92, t -> string(t, 2)).when(t -> !sabersOut && saw == null));
        a.add(Attack.melee("swipe", 8, 2, 50, 34, t -> { faceNow(t); swipe(); }));
        a.add(Attack.melee("impale", 8, 2, 60, 30, t -> { faceNow(t); impale(); }));
        a.add(Attack.melee("parry", 12, 3, 170, 50, t -> parry = 50).when(t -> saw == null && !sabersOut));
        a.add(Attack.ranged("saw_disc", 5, 40, 6, 200, 34, this::sawThrow).when(t -> saw == null));
        a.add(Attack.ranged("saber_boomerang", 8, 44, 6, 150, 30, this::saberThrow).when(t -> !sabersOut));
        a.add(Attack.ranged("guillotine", 7, 30, 5, 240, 46, this::guillotine).when(t -> !sabersOut));
        a.add(Attack.ranged("laser", 16, 60, 2, 260, 80, t -> laser()));
        a.add(Attack.ranged("charge", 20, 70, 2, 240, 40, t -> startCharge()));
        a.add(Attack.melee("onslaught", 10, 7, 300, 150, this::onslaught).when(t -> !sabersOut).rage());
    }

    private com.groid.cinematics.added.kotm.fx.KotmPropEntity saw;
    private boolean sabersOut;
    private int parry, winded, riposteCooldown;

    @Override
    protected boolean brainFree() {
        return winded <= 0 && chargeTicks <= 0 && guill <= 0;
    }

    @Override
    protected boolean ownMovement() {
        return circling || guill > 0;
    }

    private boolean circling;

    /** Foes within {@code reach} of its middle and {@code half} degrees of the way it faces. */
    private List<LivingEntity> arc(double reach, float half) {
        return KotmFx.around(level(), this, position().add(0, 3, 0), reach).stream().filter(v -> Math.abs(bearing(v)) <= half).toList();
    }

    /** The upper pair's cross-cut (k_upper: the blades meet at 8): wide, at chest height, throwing what it cuts aside. */
    private void upperCut() {
        play("k_upper", 20);
        after(8, () -> {
            sound(SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.5F);
            Vec3 f = Vec3.directionFromRotation(0, yBodyRot), right = new Vec3(-f.z, 0, f.x);
            for (LivingEntity v : arc(12, 70)) {
                if (!KotmFx.hit(this, v, dmg(18), true)) continue;
                double side = bearing(v) >= 0 ? 1 : -1;
                fling(v, right.x * side * 0.9 + f.x * 0.3, 0.35, right.z * side * 0.9 + f.z * 0.3);
                server().sendParticles(ParticleTypes.SWEEP_ATTACK, v.getX(), v.getY() + 1.2, v.getZ(), 2, 0.4, 0.3, 0.4, 0);
            }
        });
    }

    /** The lower pair's scissor (k_lower: shut at 9): narrow and low, so a jump clears it; what it catches is dragged in to its feet and held a moment. */
    private void lowerCut() {
        play("k_lower", 20);
        after(9, () -> {
            sound(SoundEvents.SHEEP_SHEAR, 4F, 0.4F);
            Vec3 to = ahead(5.5, 0.2, 0);
            for (LivingEntity v : arc(13, 36)) {
                if (v.getY() - getY() > 1.6 || !KotmFx.hit(this, v, dmg(14), true)) continue;
                Vec3 d = to.subtract(v.position());
                fling(v, d.x * 0.3, 0.12, d.z * 0.3);
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 24, 3, false, false));
                server().sendParticles(ParticleTypes.CRIT, v.getX(), v.getY() + 0.6, v.getZ(), 16, 0.4, 0.3, 0.4, 0.2);
            }
        });
    }

    /** A string: upper pair, lower pair, an ending (0 the impale, 1 the whirl, 2 the saw), and then it is winded: it cannot guard, blink or strike, and blows count half again. */
    private void string(LivingEntity t, int ending) {
        faceNow(t);
        root(40);
        upperCut();
        after(18, this::lowerCut);
        int end = switch (ending) { case 1 -> 58; case 2 -> 50; default -> 32; };
        after(36, () -> {
            if (ending == 1) whirl(22);
            else if (ending == 2) buzzsaw();
            else impale();
        });
        after(36 + end, () -> wind(36));
    }

    private void wind(int ticks) {
        winded = ticks;
        play("k_winded", ticks + 4);
        root(ticks);
        sound(DraganReg.HURT.get(), 1.5F, 0.7F);
    }

    /** Enraged: a string's two cuts, a step through the dark to behind the target, and an impale from there; then the whirl where it stands. */
    private void onslaught(LivingEntity t) {
        faceNow(t);
        root(40);
        upperCut();
        after(18, this::lowerCut);
        after(38, () -> { if (t.isAlive()) { teleportBehind(t, 7); faceNow(t); impale(); } });
        after(70, () -> whirl(22));
        after(128, () -> wind(22));
    }

    /**
     * The saw thrown from its waist (k_saw_throw: it leaves at 12). It runs the ground at the target, biting whatever it crosses again and again, turns
     * off every wall it meets, and after three walls or four seconds comes home to be caught. Until then the Dragan has no saw, no guard and no blink.
     */
    private void sawThrow(LivingEntity t) {
        faceNow(t);
        play("k_saw_throw", 32);
        root(24);
        sound(SoundEvents.GRINDSTONE_USE, 4F, 0.5F);
        after(12, () -> {
            hideBone("buzz_saw", true);
            Vec3 from = ahead(4, 1.2, 0);
            Vec3[] vel = {new Vec3(t.getX() - from.x, 0, t.getZ() - from.z).normalize().scale(0.95)};
            int[] st = {0, 0};                                   // walls met, 1 once it is coming home
            Map<Integer, Integer> bitten = new java.util.HashMap<>();
            saw = KotmFx.prop(this, "dragan_saw", from, 2.0F, 400).fixedFacing(0, 0).anim("run").end(p -> sawHome(false)).tick(p -> {
                Vec3 at = p.position();
                if (st[1] == 0 && (st[0] >= 3 || p.tickCount > 80)) st[1] = 1;
                if (st[1] == 1) {
                    Vec3 home = position().add(0, 6.5, 0), d = home.subtract(at);
                    if (d.lengthSqr() < 16) { p.discard(); sawHome(true); return; }
                    p.setPos(at.add(d.normalize().scale(1.25)));
                } else {
                    LivingEntity tt = getTarget();
                    if (tt != null) vel[0] = vel[0].add(new Vec3(tt.getX() - at.x, 0, tt.getZ() - at.z).normalize().scale(0.035)).normalize().scale(0.95);
                    Vec3 next = at.add(vel[0]);
                    var h = level().clip(new net.minecraft.world.level.ClipContext(at.add(0, 0.6, 0), next.add(vel[0].scale(1.6)).add(0, 0.6, 0),
                            net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p));
                    double gy = KotmFx.groundY(level(), next.x, at.y + 1.6, next.z) + 0.35;
                    if (h.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK && gy - at.y > 1.3) {      // a wall, not a step: off it
                        var n = h.getDirection().getNormal();
                        Vec3 v = vel[0];
                        vel[0] = new Vec3(n.getX() != 0 ? -v.x : v.x, 0, n.getZ() != 0 ? -v.z : v.z);
                        if (n.getX() == 0 && n.getZ() == 0) vel[0] = v.scale(-1);
                        st[0]++;
                        level().playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 2.5F, 1.6F);
                        server().sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 0.5, at.z, 30, 0.6, 0.4, 0.6, 0.4);
                    } else {
                        p.setPos(next.x, gy - at.y < -1.5 ? at.y - 0.5 : gy, next.z);
                    }
                    if (p.tickCount % 2 == 0) {
                        BlockState g = KotmFx.ground(level(), at);
                        server().sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, g), at.x, at.y, at.z, 10, 1.2, 0.1, 1.2, 0.2);
                        server().sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 0.2, at.z, 4, 1.2, 0.1, 1.2, 0.3);
                    }
                    if (p.tickCount % 6 == 0) level().playSound(null, at.x, at.y, at.z, SoundEvents.GRINDSTONE_USE, SoundSource.HOSTILE, 2F, 1.5F);
                }
                for (LivingEntity v : KotmFx.around(level(), this, p.position(), 3.2)) {
                    if (Math.abs(v.getY() - p.getY()) > 2.5 || bitten.getOrDefault(v.getId(), -99) > p.tickCount - 6) continue;
                    bitten.put(v.getId(), p.tickCount);
                    if (!KotmFx.hit(this, v, dmg(9), true)) continue;
                    fling(v, vel[0].x * 0.7, 0.3, vel[0].z * 0.7);
                    server().sendParticles(ParticleTypes.CRIMSON_SPORE, v.getX(), v.getY() + 1, v.getZ(), 20, 0.5, 0.6, 0.5, 0.1);
                    level().playSound(null, v.getX(), v.getY(), v.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 2F, 0.4F);
                }
            });
        });
    }

    private void sawHome(boolean caught) {
        saw = null;
        hideBone("buzz_saw", false);
        if (caught) {
            sound(SoundEvents.ANVIL_LAND, 2F, 1.4F);
            if (!isActing()) play("k_catch", 16);
        }
    }

    /**
     * The upper sabers thrown (k_saber_throw: they leave the hands at 10): each wheels out on its own side in a wide curve, the two cross where the
     * target stood, and each comes home down the other's side. While they are away it has no strings, no guard and no blink.
     */
    private void saberThrow(LivingEntity t) {
        faceNow(t);
        play("k_saber_throw", 28);
        root(22);
        after(10, () -> {
            sabersOut = true;
            hideBone("l_saber2", true);
            hideBone("r_saber2", true);
            sound(SoundEvents.TRIDENT_THROW, 4F, 0.5F);
            Vec3 aim = t.position().add(0, 1.2, 0);
            int[] back = {0};
            for (int k = 0; k < 2; k++) {
                double side = k == 0 ? 1 : -1;
                Vec3 from = ahead(3, 10, side * 5);
                Vec3 f = aim.subtract(from).multiply(1, 0, 1).normalize(), right = new Vec3(-f.z, 0, f.x);
                Map<Integer, Integer> cut = new java.util.HashMap<>();
                KotmFx.prop(this, "dragan_saber", from, 2.0F, 60).anim("spin").end(p -> { if (++back[0] == 2) sabersHome(); }).tick(p -> {
                    double u = p.tickCount / 24.0;
                    Vec3 at;
                    if (u <= 1) at = from.lerp(aim, u).add(right.scale(side * 8 * Math.sin(Math.PI * u)));
                    else {
                        double w = Math.min(1, (u - 1) * 24.0 / 22.0);
                        Vec3 hand = ahead(3, 10, side * 5);
                        at = aim.lerp(hand, w).add(right.scale(-side * 8 * Math.sin(Math.PI * w)));
                        if (w >= 1) { p.discard(); if (++back[0] == 2) sabersHome(); return; }
                    }
                    Vec3 d = at.subtract(p.position());
                    if (d.horizontalDistanceSqr() > 1e-4) p.setYRot((float) (Mth.atan2(d.x, d.z) * Mth.RAD_TO_DEG));
                    p.setPos(at);
                    if (p.tickCount % 4 == 0) level().playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.5F, 1.6F);
                    for (LivingEntity v : KotmFx.around(level(), this, at, 2.6)) {
                        if (cut.getOrDefault(v.getId(), -99) > p.tickCount - 8) continue;
                        cut.put(v.getId(), p.tickCount);
                        if (!KotmFx.hit(this, v, dmg(16), true)) continue;
                        KotmFx.fling(v, at, 0.8, 0.3);
                        server().sendParticles(ParticleTypes.SWEEP_ATTACK, v.getX(), v.getY() + 1.2, v.getZ(), 2, 0.3, 0.3, 0.3, 0);
                    }
                });
            }
        });
    }

    private void sabersHome() {
        sabersOut = false;
        hideBone("l_saber2", false);
        hideBone("r_saber2", false);
        sound(SoundEvents.ANVIL_LAND, 2F, 1.6F);
        if (!isActing()) play("k_catch", 16);
    }

    /** Its guard is up: beyond 15 blocks as it comes in, or in the parry; never while a blade is away or it is winded. */
    private boolean guarding() {
        return entityData.get(GUARDING);
    }

    /** An arrow turned back the way it came. */
    private void deflect(LivingEntity shooter) {
        sound(SoundEvents.SHIELD_BLOCK, 3F, 1.4F);
        Vec3 from = position().add(0, 8, 0).add(Vec3.directionFromRotation(0, yBodyRot).scale(3));
        server().sendParticles(ParticleTypes.ELECTRIC_SPARK, from.x, from.y, from.z, 14, 0.5, 0.5, 0.5, 0.3);
        after(1, () -> {
            var arrow = new net.minecraft.world.entity.projectile.Arrow(level(), this);
            arrow.setPos(from);
            Vec3 d = shooter.getBoundingBox().getCenter().subtract(from);
            arrow.shoot(d.x, d.y + d.horizontalDistance() * 0.04, d.z, 2.6F, 0.5F);
            arrow.setBaseDamage(5);
            level().addFreshEntity(arrow);
        });
    }

    /** A blade met by its guard: it is gone, behind whoever struck, and the lower pair comes straight through them (k_parry: at 10). */
    private void riposte(LivingEntity striker) {
        riposteCooldown = 70;
        parry = 0;
        sound(SoundEvents.SHIELD_BLOCK, 3F, 0.7F);
        teleportBehind(striker, 7);
        faceNow(striker);
        play("k_parry", 24);
        root(24);
        after(10, () -> {
            sound(SoundEvents.TRIDENT_HIT, 4F, 0.5F);
            for (LivingEntity v : arc(13, 30)) {
                if (!KotmFx.hit(this, v, dmg(30), true)) continue;
                knock(v, 3.5, 0.4);
                server().sendParticles(ParticleTypes.CRIT, v.getX(), v.getY() + 1, v.getZ(), 30, 0.5, 0.5, 0.5, 0.3);
            }
        });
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
        return "dragan";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (entityData.get(FLYING)) return "fly";
        if (entityData.get(GUARDING)) return "blocking";
        if (moving) return isAggressive() ? "run" : "walk";
        return "idle";
    }

    @Override
    protected String meleeAnim() {
        return "attack";
    }

    @Override
    protected double meleeSpeed() {
        return 1.2D;
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.getDirectEntity() instanceof net.minecraft.world.entity.projectile.ThrownPotion || s.getDirectEntity() instanceof net.minecraft.world.entity.AreaEffectCloud
                || s.is(DamageTypes.IN_FIRE) || s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.LIGHTNING_BOLT) || s.is(DamageTypes.DRAGON_BREATH);
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        if (level().isClientSide || s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(s, amount);
        Entity who = s.getEntity(), direct = s.getDirectEntity();
        if (guarding() && who instanceof LivingEntity l && who != this) {
            if (direct instanceof net.minecraft.world.entity.projectile.Projectile) {
                deflect(l);
                return false;
            }
            if (direct == who && riposteCooldown <= 0 && (parry > 0 || !isActing())) {
                riposte(l);
                return false;
            }
            amount *= 0.5F;
        }
        if (winded > 0) amount *= 1.5F;
        boolean r = super.hurt(s, amount);
        if (r && amount >= 20.0F && who != null && teleportCooldown <= 0 && winded <= 0 && saw == null && !sabersOut && !isActing()) {
            teleportBehind(who, 10);
            teleportCooldown = 100;
        }
        return r;
    }

    // ---- the guillotine -------------------------------------------------------------------------------------------------------------------------

    private int guill;
    private Vec3 guillFrom = Vec3.ZERO, guillAt = Vec3.ZERO;
    private float guillYaw;
    private com.groid.cinematics.added.kotm.fx.KotmPropEntity cross;

    /**
     * The guillotine (k_guillotine): it cuts an X into the ground under the target, rises on its wings with all four sabers crossed over its head,
     * hangs over the mark, and drops onto it (at 28 ticks) with the four blades. A moment after it lands the cuts run out along the four arms of
     * the X, twelve blocks each: the quarters between the arms are safe, the arms are not. Its wings are spread wide over the mark the whole time,
     * so its shadow says where it will fall.
     */
    private void guillotine(LivingEntity t) {
        faceNow(t);
        play("k_guillotine", 44);
        guill = 44;
        guillFrom = position();
        guillYaw = getYRot();
        guillAt = new Vec3(t.getX(), KotmFx.groundY(level(), t.getX(), t.getY() + 2, t.getZ()), t.getZ());
        setNoGravity(true);
        sound(net.minecraft.sounds.SoundEvents.ENDER_DRAGON_FLAP, 5F, 1.3F);
        cross = KotmFx.prop(this, "dragan_cross", guillAt.add(0, 0.05, 0), 3.0F, 70).anim("mark").fixedFacing(-guillYaw, 0);     // a prop's yaw turns the other way to an entity's
        KotmFx.ring(this, guillAt, 4, 28, palette());
        level().playSound(null, guillAt.x, guillAt.y, guillAt.z, net.minecraft.sounds.SoundEvents.TRIDENT_RIPTIDE_1, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 1.6F);
    }

    private void guillotineTick() {
        int i = 44 - guill--;
        fallDistance = 0;
        if (i < 26) {                                  // up and over the mark
            double u = Math.min(1, i / 20.0), k = u * u * (3 - 2 * u);
            Vec3 want = guillFrom.lerp(guillAt, k).add(0, 10 * Math.sin(Math.min(1, i / 12.0) * Math.PI / 2), 0);
            setDeltaMovement(want.subtract(position()).scale(0.5));
            if (i % 3 == 0) server().sendParticles(ParticleTypes.CLOUD, getX(), getY(), getZ(), 4, 1, 0.2, 1, 0.02);
        } else if (i < 28) {                           // the drop
            setDeltaMovement(guillAt.subtract(position()).scale(0.55).add(0, -1.5, 0));
        } else if (i == 28) {
            setPos(guillAt.x, guillAt.y, guillAt.z);
            setDeltaMovement(Vec3.ZERO);
            setNoGravity(false);
            for (LivingEntity v : KotmFx.around(level(), this, guillAt, 4.5)) if (KotmFx.hit(this, v, dmg(32), true)) KotmFx.fling(v, guillAt, 1.4, 0.6);
            KotmFx.crater(server(), guillAt, 3, 14);
            KotmFx.shake(server(), guillAt, 40, 1.4F, 14);
            sound(net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE, 4F, 0.7F);
            sound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP, 5F, 0.5F);
        } else if (i == 34) {                          // the cuts run out along the X
            if (cross != null && !cross.isRemoved()) cross.anim("cut");
            java.util.Set<Integer> struck = new java.util.HashSet<>();
            for (int arm = 0; arm < 4; arm++) {
                double a = Math.toRadians(guillYaw + 45 + arm * 90);
                Vec3 d = new Vec3(-Math.sin(a), 0, Math.cos(a));
                for (int k = 1; k <= 6; k++) {
                    int kk = k;
                    after(k, () -> {
                        Vec3 at = guillAt.add(d.scale(kk * 2.0));
                        double gy = KotmFx.groundY(level(), at.x, at.y + 3, at.z);
                        server().sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, gy + 1, at.z, 2, 0.6, 0.2, 0.6, 0);
                        server().sendParticles(ParticleTypes.END_ROD, at.x, gy + 0.5, at.z, 6, 0.4, 0.4, 0.4, 0.05);
                        for (LivingEntity v : KotmFx.around(level(), this, new Vec3(at.x, gy, at.z), 1.8))
                            if (struck.add(v.getId()) && KotmFx.hit(this, v, dmg(24), true)) v.setDeltaMovement(v.getDeltaMovement().add(d.scale(0.8)).add(0, 0.4, 0));
                    });
                }
            }
            sound(net.minecraft.sounds.SoundEvents.TRIDENT_THROW, 5F, 0.6F);
        }
        hasImpulse = true;
        if (guill <= 0) setNoGravity(false);
    }

    @Override
    protected void combatTick(LivingEntity target) {
        updateSkin();
        if (teleportCooldown > 0) teleportCooldown--;
        if (riposteCooldown > 0) riposteCooldown--;
        if (parry > 0) parry--;
        if (winded > 0) winded--;
        if (saw != null && saw.isRemoved()) sawHome(false);
        if (tickCount % 10 == 0 && level().getFluidState(blockPosition()).isEmpty()) carve(5, 10, 3.0F);
        boolean alive = target != null && target.isAlive();
        if (winded <= 0) lockOn(alive ? target : null);
        guard(alive ? target : null);
        if (chargeTicks > 0) chargeTick(alive ? target : null);
        if (guill > 0) guillotineTick();
        circle(alive ? target : null);
    }

    /**
     * Its stance: within 16 blocks it does not walk at the target, it goes round it at blade's length (about 9), always facing it, changing its way
     * every few seconds or when something is in its path.
     */
    private void circle(LivingEntity t) {
        circling = t != null && !isActing() && !isRooted() && chargeTicks <= 0 && winded <= 0 && distanceTo(t) < 16 && onGround();
        if (circling) orbit(t, 9, enraged() ? 0.34 : 0.26);
    }

    private void updateSkin() {
        float hp = getHealth();
        setTexture(hp >= 400.0F ? "dragan" : hp >= 201.0F ? "dragan_better_75" : hp >= 101.0F ? "dragan_better_50" : "dragan_better_25");
    }

    /** It always faces what it hunts. */
    private void lockOn(LivingEntity t) {
        if (t == null) return;
        float yaw = (float) (Mth.atan2(t.getZ() - getZ(), t.getX() - getX()) * (180D / Math.PI)) - 90.0F;
        setYRot(yaw);
        yRotO = yaw;
        yBodyRot = yaw;
        yHeadRot = yaw;
        setXRot(0.0F);
        xRotO = 0.0F;
    }

    /** Beyond 15 blocks it walks in with its guard up, and it raises it in the parry; never while a blade is away or it is winded. */
    private void guard(LivingEntity t) {
        boolean on = t != null && saw == null && !sabersOut && winded <= 0 && chargeTicks <= 0 && (parry > 0 || (distanceTo(t) > 15.0D && !isActing()));
        if (on == entityData.get(GUARDING)) return;
        entityData.set(GUARDING, on);
        if (!on && !isActing()) play("blocking_stop", 20);
    }

    private void teleportBehind(Entity attacker, double back) {
        Vec3 look = attacker.getLookAngle().multiply(1, 0, 1);
        Vec3 p = attacker.position().subtract((look.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : look.normalize()).scale(back));
        server().sendParticles(ParticleTypes.PORTAL, getX(), getY() + 1.0D, getZ(), 80, 1.0D, 1.0D, 1.0D, 0.5D);
        server().sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 1.0D, getZ(), 30, 1.0D, 1.0D, 1.0D, 0.2D);
        sound(SoundEvents.ENDERMAN_TELEPORT, 3.0F, 0.8F);
        teleportTo(p.x, KotmFx.groundY(level(), p.x, attacker.getY() + 2, p.z), p.z);
        server().sendParticles(ParticleTypes.PORTAL, getX(), getY() + 1.0D, getZ(), 120, 1.5D, 1.5D, 1.5D, 0.5D);
        server().sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 1.0D, getZ(), 50, 1.0D, 1.0D, 1.0D, 0.3D);
        sound(SoundEvents.ENDERMAN_TELEPORT, 3.0F, 1.2F);
    }

    private boolean facing(Entity t, double range, double dot) {
        return distanceTo(t) <= range && getLookAngle().normalize().dot(t.position().subtract(position()).normalize()) >= dot;
    }

    private void blocked(LivingEntity t, float volume, float pitch) {
        level().playSound(null, t.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, volume, pitch);
        server().sendParticles(ParticleTypes.CRIT, t.getX(), t.getY() + t.getBbHeight() * 0.6D, t.getZ(), 20, 0.4D, 0.4D, 0.4D, 0.1D);
    }

    private void at(LivingEntity t, SoundEvent s, float volume, float pitch) {
        level().playSound(null, t.blockPosition(), s, SoundSource.HOSTILE, volume, pitch);
    }

    private void knock(LivingEntity t, double strength, double lift) {
        Vec3 push = t.position().subtract(position()).normalize();
        t.knockback(strength, -push.x, -push.z);
        t.setDeltaMovement(t.getDeltaMovement().add(0.0D, lift, 0.0D));
        t.hurtMarked = true;
    }

    /** attack2: 15 and a heavy shove, 12 ticks in, within 12 and in front. */
    private void swipe() {
        play("attack2", 34);
        after(12, () -> {
            LivingEntity t = getTarget();
            if (t == null || !t.isAlive() || !facing(t, 12.0D, 0.5D)) return;
            if (t.isBlocking()) {
                blocked(t, 2.0F, 0.8F);
                return;
            }
            t.hurt(hit(), 15.0F);
            knock(t, 2.5D, 0.35D);
            at(t, SoundEvents.PLAYER_ATTACK_SWEEP, 3.0F, 0.35F);
            at(t, SoundEvents.ANVIL_LAND, 1.5F, 0.8F);
            double y = t.getY() + t.getBbHeight() * 0.6D;
            server().sendParticles(ParticleTypes.EXPLOSION, t.getX(), y, t.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            server().sendParticles(ParticleTypes.CRIT, t.getX(), y, t.getZ(), 35, 0.5D, 0.5D, 0.5D, 0.2D);
            server().sendParticles(ParticleTypes.DAMAGE_INDICATOR, t.getX(), y, t.getZ(), 10, 0.4D, 0.4D, 0.4D, 0.1D);
            server().sendParticles(ParticleTypes.POOF, t.getX(), y, t.getZ(), 15, 0.5D, 0.5D, 0.5D, 0.05D);
        });
    }

    /** attack3 or attack4: 45, slowness and weakness and a throw, 12 ticks in, within 12 and in front. */
    private void impale() {
        play(random.nextBoolean() ? "attack3" : "attack4", 26);
        after(12, () -> {
            LivingEntity t = getTarget();
            if (t == null || !t.isAlive() || !facing(t, 12.0D, 0.5D)) return;
            if (t.isBlocking()) {
                blocked(t, 2.0F, 0.8F);
                return;
            }
            t.hurt(hit(), 45.0F);
            at(t, SoundEvents.PLAYER_ATTACK_CRIT, 3.0F, 0.45F);
            at(t, SoundEvents.ANVIL_LAND, 2.0F, 0.7F);
            at(t, SoundEvents.GENERIC_HURT, 2.0F, 0.4F);
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 2, false, true));
            t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 1, false, true));
            knock(t, 4.0D, 0.45D);
            double y = t.getY() + t.getBbHeight() * 0.5D;
            server().sendParticles(ParticleTypes.EXPLOSION, t.getX(), y, t.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            server().sendParticles(ParticleTypes.CRIMSON_SPORE, t.getX(), y, t.getZ(), 35, 0.5D, 0.5D, 0.5D, 0.1D);
            server().sendParticles(ParticleTypes.CRIT, t.getX(), y, t.getZ(), 30, 0.5D, 0.5D, 0.5D, 0.2D);
            server().sendParticles(ParticleTypes.DAMAGE_INDICATOR, t.getX(), y, t.getZ(), 10, 0.4D, 0.4D, 0.4D, 0.1D);
        });
    }

    /** attack5: 8 cuts three ticks apart, 10 each, to a target in front within 16. */
    private void buzzsaw() {
        play("attack5", 45);
        sound(SoundEvents.GRINDSTONE_USE, 4.0F, 0.35F);
        sound(SoundEvents.WITHER_SHOOT, 3.0F, 0.7F);
        for (int i = 0; i < 8; i++) {
            after(i * 3, () -> {
                for (int p = 0; p < 30; p++) {
                    double a = random.nextDouble() * Math.PI * 2.0D, r = 3.5D + random.nextDouble();
                    server().sendParticles(ParticleTypes.CRIT, getX() + Math.cos(a) * r, getY() + 6.0D, getZ() + Math.sin(a) * r, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                    server().sendParticles(ParticleTypes.SMOKE, getX() + Math.cos(a) * r, getY() + 6.0D, getZ() + Math.sin(a) * r, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }
                LivingEntity t = getTarget();
                if (t == null || !facing(t, 16.0D, 0.35D)) return;
                if (t.isBlocking()) {
                    at(t, SoundEvents.SHIELD_BLOCK, 2.5F, 0.6F);
                    return;
                }
                t.invulnerableTime = 0;   // three ticks apart: vanilla's hit timer would swallow most of the cuts
                t.hurt(hit(), 10.0F);
                at(t, SoundEvents.PLAYER_ATTACK_CRIT, 3.0F, 0.3F);
                server().sendParticles(ParticleTypes.CRIMSON_SPORE, t.getX(), t.getY() + 1.0D, t.getZ(), 35, 0.6D, 0.8D, 0.6D, 0.1D);
                server().sendParticles(ParticleTypes.DAMAGE_INDICATOR, t.getX(), t.getY() + 1.0D, t.getZ(), 12, 0.4D, 0.5D, 0.4D, 0.1D);
            });
        }
    }

    /** attack6: the long spin, 35 turns two ticks apart, 16 to all within 6 of its box, each thrown; a blast of flame to end. */
    private void whirl() {
        whirl(35);
    }

    private void whirl(int turns) {
        play("attack6", turns * 2 + 32);
        root(turns * 2);
        sound(SoundEvents.GRINDSTONE_USE, 5.0F, 0.25F);
        sound(SoundEvents.WITHER_SHOOT, 4.0F, 0.5F);
        for (int i = 0; i < turns; i++) {
            int turn = i;
            after(i * 2, () -> {
                double rot = turn * 0.8D;
                for (int p = 0; p < 24; p++) {
                    double a = rot + p * Math.PI * 2.0D / 24.0D;
                    server().sendParticles(ParticleTypes.FALLING_OBSIDIAN_TEAR, getX() + Math.cos(a) * 5.0D, getY() + 5.0D + Math.sin(rot * 2.0D + p) * 1.2D, getZ() + Math.sin(a) * 5.0D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }
                server().sendParticles(ParticleTypes.SMOKE, getX(), getY() + 3.0D, getZ(), 60, 5.0D, 2.0D, 5.0D, 0.08D);
                for (LivingEntity t : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(6.0D), e -> e != this && !(e instanceof KotmBeast) && !e.isSpectator() && e.isAlive())) {
                    if (t.isBlocking()) {
                        at(t, SoundEvents.SHIELD_BLOCK, 3.0F, 0.5F);
                        continue;
                    }
                    t.hurt(hit(), 16.0F);
                    knock(t, 3.5D, 0.0D);
                    at(t, SoundEvents.PLAYER_ATTACK_CRIT, 3.5F, 0.3F);
                    double y = t.getY() + t.getBbHeight() / 2.0F;
                    server().sendParticles(ParticleTypes.CRIMSON_SPORE, t.getX(), y, t.getZ(), 30, 0.5D, 0.5D, 0.5D, 0.1D);
                    server().sendParticles(ParticleTypes.EXPLOSION, t.getX(), y, t.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
                    server().sendParticles(ParticleTypes.CRIT, t.getX(), y, t.getZ(), 20, 0.5D, 0.5D, 0.5D, 0.2D);
                }
            });
        }
        after(turns * 2, () -> {
            sound(SoundEvents.ANVIL_LAND, 5.0F, 0.4F);
            server().sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 2.0D, getZ(), 15, 3.0D, 2.0D, 3.0D, 0.2D);
            server().sendParticles(ParticleTypes.FLAME, getX(), getY() + 3.0D, getZ(), 100, 4.0D, 3.0D, 4.0D, 0.1D);
            server().sendParticles(ParticleTypes.SMOKE, getX(), getY() + 4.0D, getZ(), 80, 4.0D, 3.0D, 4.0D, 0.08D);
        });
    }

    /** The shotgun laser: 45 ticks of charge, then three beams from the eye, each landing 24 away with a crater and 24 damage in 8. */
    private void laser() {
        charging = true;
        play("ability", 80);
        server().sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + EYE, getZ(), 12, 0.15D, 0.15D, 0.15D, 0.05D);
        server().sendParticles(ParticleTypes.END_ROD, getX(), getY() + EYE, getZ(), 8, 0.1D, 0.1D, 0.1D, 0.01D);
        sound(SoundEvents.BEACON_ACTIVATE, 2.0F, 1.5F);
        sound(DraganReg.BEAM.get(), 1.0F);
        after(45, () -> {
            charging = false;
            LivingEntity t = getTarget();
            if (t == null || !t.isAlive()) return;
            Vec3 eye = new Vec3(getX(), getY() + EYE, getZ());
            Vec3 dir = t.position().subtract(eye).normalize();
            sound(SoundEvents.WITHER_SHOOT, 4.0F, 0.7F);
            sound(SoundEvents.ENDER_DRAGON_SHOOT, 3.0F, 0.8F);
            beam(eye, dir, 0.0D);
            beam(eye, dir, -0.25D);
            beam(eye, dir, 0.25D);
        });
    }

    private void beam(Vec3 origin, Vec3 direction, double spread) {
        Vec3 side = direction.cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 d = direction.add(side.scale(spread)).normalize();
        for (int i = 0; i < 35; i++) {
            Vec3 p = origin.add(d.scale(i * 0.7D));
            server().sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 3, 0.08D, 0.08D, 0.08D, 0.02D);
            server().sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.05D, 0.05D, 0.05D, 0.01D);
        }
        Vec3 hit = origin.add(d.scale(24.0D));
        BlockPos hitPos = BlockPos.containing(hit);
        level().playSound(null, hitPos, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3.5F, 0.7F);
        server().sendParticles(ParticleTypes.EXPLOSION, hit.x, hit.y, hit.z, 8, 1.0D, 1.0D, 1.0D, 0.1D);
        server().sendParticles(ParticleTypes.ELECTRIC_SPARK, hit.x, hit.y, hit.z, 50, 1.5D, 1.5D, 1.5D, 0.15D);
        crater(hit);
        for (int ring = 1; ring <= 8; ring++) {
            double r = ring * 2;
            for (int p = 0; p < 18; p++) {
                double a = 0.3490658503988659D * p;
                server().sendParticles(ParticleTypes.EXPLOSION, hit.x + Math.cos(a) * r, hit.y + 0.2D, hit.z + Math.sin(a) * r, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                server().sendParticles(ParticleTypes.SMOKE, hit.x + Math.cos(a) * r, hit.y + 0.5D, hit.z + Math.sin(a) * r, 5, 0.3D, 0.3D, 0.3D, 0.02D);
            }
        }
        after(10, () -> {
            level().playSound(null, hitPos, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 5.0F, 0.45F);
            server().sendParticles(ParticleTypes.EXPLOSION, hit.x, hit.y + 1.0D, hit.z, 12, 2.0D, 1.0D, 2.0D, 0.2D);
            server().sendParticles(ParticleTypes.FLAME, hit.x, hit.y + 1.0D, hit.z, 60, 2.0D, 1.0D, 2.0D, 0.05D);
        });
        for (LivingEntity t : level().getEntitiesOfClass(LivingEntity.class, new AABB(hit, hit).inflate(8.0D), e -> e != this && !(e instanceof KotmBeast) && e.isAlive())) {
            if (t.isBlocking()) {
                at(t, SoundEvents.SHIELD_BLOCK, 2.5F, 0.8F);
                continue;
            }
            t.invulnerableTime = 0;   // three beams land at once
            t.hurt(hit(), 24.0F);
            t.knockback(1.8D, hit.x - t.getX(), hit.z - t.getZ());
            t.hurtMarked = true;
            at(t, SoundEvents.GENERIC_EXPLODE, 1.8F, 0.9F);
            server().sendParticles(ParticleTypes.EXPLOSION, t.getX(), t.getY() + 1.0D, t.getZ(), 3, 0.5D, 0.5D, 0.5D, 0.1D);
        }
    }

    /** A radius 6 disc 5 deep, gone with its drops; the mobGriefing rule decides. */
    private void crater(Vec3 c) {
        if (!level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                if (Math.sqrt(x * x + z * z) > 6.0D) continue;
                for (int y = -2; y <= 2; y++) {
                    BlockPos p = BlockPos.containing(c.x + x, c.y + y, c.z + z);
                    BlockState s = level().getBlockState(p);
                    if (!s.isAir() && !s.is(BlockTags.WITHER_IMMUNE)) level().destroyBlock(p, true, this);
                }
            }
        }
    }

    /** The rider's roar. */
    private void roar() {
        play("roar", 80);
        sound(DraganReg.ROAR.get(), 3.0F);
    }

    /** The rider's flight, given to the AI: four seconds in the air straight at the target, 10 a touch to its sides and under it. */
    private void startCharge() {
        chargeTicks = 80;
        entityData.set(FLYING, true);
        setNoGravity(true);
    }

    private void chargeTick(LivingEntity t) {
        if (t != null) {
            Vec3 want = t.position().add(0.0D, 3.0D, 0.0D).subtract(position());
            Vec3 d = want.lengthSqr() > 1.0D ? want.normalize().scale(0.8D) : Vec3.ZERO;
            setDeltaMovement(d);
            hasImpulse = true;
        }
        AABB sides = getBoundingBox().inflate(2.0D, 0.0D, 2.0D);
        AABB below = new AABB(getX() - 2.0D, getY() - 10.0D, getZ() - 2.0D, getX() + 2.0D, getY(), getZ() + 2.0D);
        for (AABB box : new AABB[]{sides, below}) {
            for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, box, e -> e != this && !(e instanceof KotmBeast) && !e.isSpectator())) v.hurt(hit(), 10.0F);
        }
        if (--chargeTicks <= 0) {
            entityData.set(FLYING, false);
            setNoGravity(false);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return DraganReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return DraganReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return DraganReg.ROAR.get();
    }
}
