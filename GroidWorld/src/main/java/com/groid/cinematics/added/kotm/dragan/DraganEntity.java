package com.groid.cinematics.added.kotm.dragan;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.KotmSig;
import com.groid.cinematics.added.kotm.KotmStrike;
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
 * original's. The rider's roar goes to the AI (its flying charge and eye laser are gone, 0.206). Not ported: taming, riding, the worn Dragan Arms (a player's item), repair items, drops.
 */
public class DraganEntity extends KotmBeast {
    // GROID: its own colours for its effects (vfx/kotm/dragan/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0xFF4FD8; }

    @Override
    public int vfxTint2() { return 0xE8D0FF; }

    private static final EntityDataAccessor<Boolean> GUARDING = SynchedEntityData.defineId(DraganEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> FLYING = SynchedEntityData.defineId(DraganEntity.class, EntityDataSerializers.BOOLEAN);

    private int teleportCooldown;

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
        moves.put("tempest", () -> { LivingEntity t = getTarget(); if (t != null) tempest(t); });
        moves.put("execution", () -> { LivingEntity t = getTarget(); if (t != null) execution(t); });
        moves.put("guillotine", () -> { LivingEntity t = getTarget(); if (t != null) guillotine(t); });
        moves.put("roar", this::roar);
        moves.put("wind", () -> wind(36));
    }

    /**
     * GROID 0.206 (docs/beasts/KOTM.md "Round five"): the duelist, all four blades. It presses (it no longer circles at sword's length) and every
     * cut is a blade's own band, landing on its pose's contact frame: the upper pair's cross-cut (wide, any height), the lower pair's scissor (low:
     * jump it, or be dragged in to its feet), the impale; a string of all three leaves it winded (the opening). It dashes through its quarry with all
     * four sabers out and comes round cutting; spins all four in a whirl; its guard parries and its riposte comes from behind. The saw and the upper
     * sabers are thrown (modelled, they come home); the guillotine drops it on an X. The eye laser and the flying charge are gone.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(combo("quake", "g_quake", 0, 14, 7, 220, new double[] {0.5, 1.28, 2.06}, "guillotine_burst", true, 1.0F, KotmBeast.CROWD | KotmBeast.PUNISH));
        a.add(combo("bladedance", "g_bladedance", 0, 10, 6, 200, new double[] {0.4, 1.13, 1.86, 2.59}, null, false, 0.9F, KotmBeast.GUARD));
        a.add(breath("saber_beam", 14, 70, 7, 240, 28, 50, 1.3F, 2.2F, 3.0F));
        a.add(Attack.ranged("tempest", 3, 10, 4, 260, 46, this::tempest).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("execution", 4, 14, 3, 340, 42, this::execution).tag(KotmBeast.PUNISH));
        a.add(Attack.melee("string_impale", upper().reachFromEdge(getBbWidth() * 0.5), 6, 90, 74, t -> string(t, 0)).when(t -> !sabersOut));
        a.add(Attack.melee("string_whirl", upper().reachFromEdge(getBbWidth() * 0.5), 4, 160, 92, t -> string(t, 1)).when(t -> !sabersOut).tag(KotmBeast.CROWD));
        a.add(blow("upper_cross", 5, 30, upper()).when(t -> !sabersOut && Math.abs(bearing(t)) < 80).then("lower_scissor"));
        a.add(blow("lower_scissor", 4, 40, lower()).when(t -> Math.abs(bearing(t)) < 45));
        a.add(blow("impale", 4, 60, impaleStrike()).when(t -> Math.abs(bearing(t)) < 30).tag(KotmBeast.PUNISH));
        a.add(Attack.melee("whirl", 7.5, 3, 140, 32, t -> whirl(t, 6)).tag(KotmBeast.CROWD));
        a.add(Attack.melee("parry", 12, 2, 170, 50, t -> parry = 50).when(t -> saw == null && !sabersOut).tag(KotmBeast.GUARD | KotmBeast.PUNISH));
        a.add(Attack.ranged("saber_dash", 4, 26, 7, 110, 36, this::saberDash).when(t -> !sabersOut).then("upper_cross").tag(KotmBeast.GAP));
        a.add(Attack.ranged("saw_disc", 6, 40, 4, 200, 34, this::sawThrow).when(t -> saw == null));
        a.add(Attack.ranged("saber_boomerang", 9, 44, 4, 150, 30, this::saberThrow).when(t -> !sabersOut).tag(KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("guillotine", 7, 30, 4, 240, 46, this::guillotine).when(t -> !sabersOut).tag(KotmBeast.GAP | KotmBeast.ANTI_AIR));
        a.add(Attack.melee("onslaught", 10, 7, 300, 150, this::onslaught).when(t -> !sabersOut).rage());
    }

    @Override
    protected double engageReach() {
        return 2.0;
    }

    /** k_upper: the upper pair cross in front of it at tick 9, wide, sweeping down at the quarry from out to in. */
    private KotmStrike upper() {
        return KotmStrike.of("k_upper", 20, 9).band(-72, 72, 0, 10.5, -1, 11).live(2, false).damage(20).pierce().knock(0.9, 0.35, false).track(16, 0).step(0.3, 4, 4)
                .onContact(b -> { sound(SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.5F); fx(random.nextBoolean() ? "cut_l" : "cut_r", position()).send(); });
    }

    /** k_lower: the lower pair's scissor, shut at tick 10, narrow and low (a jump clears it); what it catches is dragged in to its feet. */
    private KotmStrike lower() {
        return KotmStrike.of("k_lower", 20, 10).band(-36, 36, 0, 11, -1, 1.3).live(2, false).damage(16).pierce().knock(0, 0, false).track(14, 0)
                .onContact(b -> { sound(SoundEvents.SHEEP_SHEAR, 4F, 0.4F); fx("cut_low", position()).send(); })
                .onHit((b, v) -> {
                    Vec3 d = ahead(4.5, 0.2, 0).subtract(v.position());
                    fling(v, d.x * 0.3, 0.12, d.z * 0.3);
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 24, 3, false, false));
                });
    }

    /** attack3/attack4 (the original's): one saber driven straight through what is before it at tick 12. */
    private KotmStrike impaleStrike() {
        return KotmStrike.of(random.nextBoolean() ? "attack3" : "attack4", 26, 12).band(-20, 20, 0, 11.5, -1, 9).live(2, false).damage(40).pierce().knock(2.4, 0.45, false)
                .track(10, 0).step(0.35, 6, 5).impact("impale", 0.8F)
                .onContact(b -> sound(SoundEvents.TRIDENT_HIT, 4F, 0.5F))
                .onHit((b, v) -> {
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2, false, true));
                    v.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 1, false, true));
                    sound(SoundEvents.ANVIL_LAND, 2F, 0.7F);
                });
    }

    /** The whirl (attack6): all four sabers round it, a cut every four ticks for {@code cuts}, eight blocks round. */
    private void whirl(LivingEntity t, int cuts) {
        play("attack6", cuts * 4 + 10);
        root(cuts * 4 + 6);
        sound(SoundEvents.GRINDSTONE_USE, 5.0F, 0.25F);
        for (int i = 0; i < cuts; i++)
            strike(t, KotmStrike.of(null, 1, 4 + i * 4).band(-180, 180, 0, 8, -1, 8).live(1, false).damage(12).pierce().knock(1.4, 0.2, true).track(0, 0)
                    .onContact(b -> fx("whirl", position()).send()));
        after(cuts * 4 + 4, () -> sound(SoundEvents.ANVIL_LAND, 3.0F, 0.6F));
    }

    /**
     * The saber dash (k_dash): it sinks with all four blades swept back (0-0.5 s), then goes through where the quarry is going and on past it, a
     * blade's band live the whole way, and comes out of it turning; the cross-cut follows.
     */
    private void saberDash(LivingEntity t) {
        Vec3 aim = lead(t, 10);
        faceNow(aim.x, aim.z);
        KotmFx.lane(this, position(), getYRot(), Math.min(26, distanceTo(t) + 8), 5, 10, palette());
        sound(SoundEvents.TRIDENT_RIPTIDE_1, 4F, 0.8F);
        int ticks = (int) Mth.clamp((position().distanceTo(aim) + 7) / 1.4, 6, 18);
        strike(t, KotmStrike.of("k_dash", ticks + 16, 10).band(-65, 65, 0, 6.5, -1, 10).live(ticks, false).damage(26).pierce()
                .knock(1.2, 0.5, false).track(4, 0).step(1.4, 10, ticks)
                .onContact(b -> sound(SoundEvents.PLAYER_ATTACK_SWEEP, 5F, 0.6F)));
    }

    /** At its legs or behind it: all four blades spun round it (three cuts). */
    @Override
    protected void answerHug(LivingEntity t, boolean behind) {
        whirl(t, 3);
    }

    private com.groid.cinematics.added.kotm.fx.KotmPropEntity saw;
    private boolean sabersOut;
    private int parry, winded, riposteCooldown;

    @Override
    protected boolean brainFree() {
        return winded <= 0 && guill <= 0;
    }

    @Override
    protected boolean ownMovement() {
        return guill > 0;
    }

    /** A string: upper pair, lower pair, an ending (0 the impale, 1 the whirl), and then it is winded: it cannot guard, blink or strike, and blows count half again. */
    private void string(LivingEntity t, int ending) {
        strike(t, upper());
        after(18, () -> { if (t.isAlive()) strike(t, lower()); });
        after(36, () -> {
            if (!t.isAlive()) return;
            if (ending == 1) whirl(t, 6);
            else strike(t, impaleStrike());
        });
        after(36 + (ending == 1 ? 34 : 28), () -> wind(36));
    }

    private void wind(int ticks) {
        winded = ticks;
        play("k_winded", ticks + 4);
        root(ticks);
        sound(DraganReg.HURT.get(), 1.5F, 0.7F);
    }

    /** Enraged: a string's two cuts, a step through the dark to behind the target, and an impale from there; then the whirl where it stands. */
    private void onslaught(LivingEntity t) {
        strike(t, upper());
        after(18, () -> { if (t.isAlive()) strike(t, lower()); });
        after(38, () -> { if (t.isAlive()) { teleportBehind(t, 7); faceNow(t); strike(t, impaleStrike()); } });
        after(70, () -> whirl(t, 6));
        after(100, () -> wind(22));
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
                        fx("hit", at.add(0, 0.5, 0)).send();
                    } else {
                        p.setPos(next.x, gy - at.y < -1.5 ? at.y - 0.5 : gy, next.z);
                    }
                    if (p.tickCount % 2 == 0) {
                        BlockState g = KotmFx.ground(level(), at);
                    }
                    if (p.tickCount % 6 == 0) level().playSound(null, at.x, at.y, at.z, SoundEvents.GRINDSTONE_USE, SoundSource.HOSTILE, 2F, 1.5F);
                }
                for (LivingEntity v : KotmFx.around(level(), this, p.position(), 3.2)) {
                    if (Math.abs(v.getY() - p.getY()) > 2.5 || bitten.getOrDefault(v.getId(), -99) > p.tickCount - 6) continue;
                    bitten.put(v.getId(), p.tickCount);
                    if (!KotmFx.hit(this, v, dmg(9), true)) continue;
                    fling(v, vel[0].x * 0.7, 0.3, vel[0].z * 0.7);
                    fx("hit", v.position().add(0, 1, 0)).send();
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
        fx("parry", from.add(0, -3, 0)).send();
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
        strike(striker, KotmStrike.of("k_parry", 24, 10).band(-30, 30, 0, 11, -1, 9).live(2, false).damage(30).pierce().knock(3.5, 0.4, false).track(20, 0)
                .impact("impale", 0.8F).onContact(b -> sound(SoundEvents.TRIDENT_HIT, 4F, 0.5F)));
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
    protected String stompAnim() {
        return "k_stomp";   // GROID 0.205: its body check for whoever is in under it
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
                        fx("hit", new Vec3(at.x, gy + 1, at.z)).send();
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
        if (winded <= 0 && !isActing() && alive) faceSlow(target, 25F);      // it squares up between cuts; a cut tracks only in its own wind-up
        guard(alive ? target : null);
        if (guill > 0) guillotineTick();
    }

    private void updateSkin() {
        float hp = getHealth();
        setTexture(hp >= 400.0F ? "dragan" : hp >= 201.0F ? "dragan_better_75" : hp >= 101.0F ? "dragan_better_50" : "dragan_better_25");
    }

    /** Beyond 15 blocks it walks in with its guard up, and it raises it in the parry; never while a blade is away or it is winded. */
    private void guard(LivingEntity t) {
        boolean on = t != null && saw == null && !sabersOut && winded <= 0 && (parry > 0 || (distanceTo(t) > 15.0D && !isActing()));
        if (on == entityData.get(GUARDING)) return;
        entityData.set(GUARDING, on);
        if (!on && !isActing()) play("blocking_stop", 20);
    }

    private void teleportBehind(Entity attacker, double back) {
        Vec3 look = attacker.getLookAngle().multiply(1, 0, 1);
        Vec3 p = attacker.position().subtract((look.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : look.normalize()).scale(back));
        fx("blink", position()).send();
        sound(SoundEvents.ENDERMAN_TELEPORT, 3.0F, 0.8F);
        teleportTo(p.x, KotmFx.groundY(level(), p.x, attacker.getY() + 2, p.z), p.z);
        fx("blink", position()).send();
        sound(SoundEvents.ENDERMAN_TELEPORT, 3.0F, 1.2F);
    }

    /** The rider's roar. */
    private void roar() {
        play("roar", 80);
        sound(DraganReg.ROAR.get(), 3.0F);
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

    /** Saber Tempest: three cutting sweeps, the second throwing a line of cuts out ahead, the third wide. (clip g_tempest, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void tempest(LivingEntity t) {
        faceNow(t);
        play("g_tempest", 46);
        root(44);
        after(8, () -> { KotmSig.cone(this, 9, 70, 30, 1.2, 0.4, 0, "saber_arc", 4, 2); });
        after(23, () -> { KotmSig.cone(this, 9, 70, 34, 1.2, 0.4, 0, "saber_arc", 4, 2);KotmSig.lane(this, 0, 16, 3, 1, 0, "saber_cut", 1.0F, 2, 16); });
        after(37, () -> { KotmSig.cone(this, 11, 110, 44, 2.0, 0.6, 0, "saber_arc", 4, 2); });
    }

    /** Execution: a dash in on the quarry, then the guillotine blow. (clip g_execution, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void execution(LivingEntity t) {
        faceNow(t);
        play("g_execution", 42);
        root(40);
        after(10, () -> { setDeltaMovement(Vec3.directionFromRotation(0, getYRot()).scale(1.5).add(0, 0.2, 0)); hurtMarked = true; });
        after(34, () -> { KotmSig.slam(this, ahead(3, 0, 0), 6, 60, "guillotine_burst", 1.6F, 1.5, 1.0); });
    }
}
