package com.groid.cinematics.added.kotm.fishnectra;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.KotmSig;
import com.groid.cinematics.added.kotm.KotmStrike;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: Kaiju Calamity's Nectra by kodyd, the doc's "Nectra (fish)": a flier with a 600 tick clock that only runs while it hunts, a pinning hex, a sting, a double hit and 40 mana rays. It
 * sinks to the ground when it has nothing to fight. Not ported: taming, riding and the rider's buffs, pollinating crops, the honey block drop, the theme.
 */
public class FishNectraEntity extends KotmBeast {
    // GROID: its own colours for its effects (vfx/kotm/fishnectra/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0x9D6BFF; }

    @Override
    public int vfxTint2() { return 0x6BE8FF; }

    public FishNectraEntity(EntityType<? extends FishNectraEntity> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.setMaxUpStep(0.6F);
        this.moveControl = new FlyingMoveControl(this, 10, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.35D).add(Attributes.MAX_HEALTH, 750.0D).add(Attributes.ARMOR, 4.0D).add(Attributes.ATTACK_DAMAGE, 24.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D).add(Attributes.KNOCKBACK_RESISTANCE, 5.0D).add(Attributes.ATTACK_KNOCKBACK, 12.0D).add(Attributes.FLYING_SPEED, 0.35D);
    }

    @Override
    protected PathNavigation createNavigation(Level world) {
        return new FlyingPathNavigation(this, world);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("sigilstorm", () -> { LivingEntity t = getTarget(); if (t != null) sigilstorm(t); });
        moves.put("pinning", () -> { LivingEntity t = getTarget(); if (t != null) pinning(t); });
        moves.put("roar", this::roar);
    }

    /**
     * GROID 0.206 (docs/beasts/KOTM.md "Round five"): the hexer, in close. She hangs low and near (no longer twelve blocks off, backing from a
     * blade) and fights with her body: a stinger jab and a two-claw rake; a dive that drives her stinger in from above; a drop onto the quarry that
     * pins it under her six legs while she stings it. Her hexes are sigils drawn on the ground (modelled: they pin whoever stands in them) that a
     * moment later burst up into spikes. Her mirror (three false queens) stays. The antenna rays, the hex and the doom are gone, and struck she no
     * longer blinks away: she rises and dives back at whoever struck her.
     */
    @Override
    protected boolean stomps() { return false; }

    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(combo("skewer", "g_skewer", 0, 10, 6, 200, new double[] {0.4, 0.98, 2.16}, "pin_burst", false, 1.0F, KotmBeast.PUNISH));
        a.add(combo("hex_flurry", "g_hex_flurry", 0, 10, 6, 200, new double[] {0.3, 1.28, 2.36}, null, false, 0.9F, KotmBeast.CROWD));
        a.add(Attack.ranged("sigilstorm", 6, 22, 3, 380, 56, this::sigilstorm).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("pinning", 3, 12, 3, 300, 32, this::pinning).tag(KotmBeast.PUNISH));
        if (decoy) return;
        a.add(blow("sting", 6, 25, stingStrike()).when(t -> Math.abs(bearing(t)) < 60));
        a.add(Attack.melee("double", 6.5, 5, 30, 18, this::doubleHit).when(t -> Math.abs(bearing(t)) < 70).then("sting"));
        a.add(Attack.melee("leg_pin", 6, 4, 140, 48, this::legPin).tag(KotmBeast.PUNISH));
        a.add(Attack.ranged("stinger_dive", 4, 34, 7, 90, 32, this::stingerDive).tag(KotmBeast.GAP | KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("sigil_spikes", 5, 40, 5, 180, 40, this::sigils).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("mirror", 0, 60, 3, 400, 32, this::mirror).when(t -> mirrored <= 0).tag(KotmBeast.GUARD));
        a.add(Attack.ranged("grand_hex", 4, 50, 7, 320, 62, t -> { sigils(t); after(30, () -> { LivingEntity tt = getTarget(); if (tt != null) sigilsAt(tt, 90); }); }).rage());
    }

    /** attack3: the stinger jabbed forward and down from where she hangs (tick 12): poison. */
    private KotmStrike stingStrike() {
        return KotmStrike.of("attack3", 25, 12).band(-40, 40, 0, 7, -7, 4).live(2, false).damage(20).knock(0.7, 0.2, false).track(16, 4).step(0.25, 6, 5)
                .onContact(b -> sound(SoundEvents.BEE_STING, 3F, 0.5F))
                .onHit((b, v) -> v.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 2)));
    }

    /** attack4: the forelegs raked in turn (ticks 5 and 12), each its own blow. */
    private void doubleHit(LivingEntity t) {
        strike(t, KotmStrike.of("attack4", 18, 5).band(40, -20, 0, 6.5, -7, 4).live(2, true).damage(15).knock(0.6, 0.2, true).track(18, 0));
        strike(t, KotmStrike.of(null, 18, 12).band(-40, 20, 0, 6.5, -7, 4).live(2, true).damage(16).pierce().knock(0.9, 0.3, true).track(14, 0));
    }

    private int dive;
    private Vec3 diveTo = Vec3.ZERO;

    /** The stinger dive (k_stingdive): up and over (nine ticks), then down on where the quarry is going, stinger first; it lands at 15. */
    private void stingerDive(LivingEntity t) {
        faceNow(t);
        play("k_stingdive", 32);
        diveTo = lead(t, 15);
        KotmFx.ring(this, diveTo, 3.5, 15, palette());
        sound(SoundEvents.BEE_LOOP_AGGRESSIVE, 4F, 0.5F);
        dive = 15;
    }

    private void diveTick(LivingEntity t) {
        dive--;
        if (dive > 6) {
            setDeltaMovement(0, 0.35, 0);
            if (t != null) { diveTo = diveTo.lerp(lead(t, dive), 0.3); faceNow(diveTo.x, diveTo.z); }
        } else setDeltaMovement(diveTo.add(0, 0.5, 0).subtract(position()).scale(1.0 / Math.max(1, dive + 1)));
        hasImpulse = true;
        if (dive <= 0) {
            setDeltaMovement(Vec3.ZERO);
            root(12);
            strike(t, KotmStrike.of(null, 1, 0).band(-50, 50, 0, 6, -3, 5).live(2, false).damage(30).pierce().knock(1.2, 0.5, false).track(0, 0).impact("hit", 0.8F)
                    .onHit((b, v) -> v.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 2))));
            KotmFx.crater(server(), position(), 1.6, 6);
            sound(SoundEvents.BEE_STING, 4F, 0.4F);
        }
    }

    /**
     * The leg pin (k_pin): she drops onto the quarry with her legs spread; they snap shut round it at tick 8 and hold it pinned under her while her
     * stinger stabs three times (15, 23, 31). Thirty harm done to her lets it go.
     */
    private void legPin(LivingEntity t) {
        faceNow(t);
        play("k_pin", 48);
        root(46);
        Vec3 over = t.position();
        setDeltaMovement(over.add(0, 1.5, 0).subtract(position()).scale(0.25));
        hasImpulse = true;
        after(8, () -> {
            if (!t.isAlive() || t.position().distanceToSqr(getX(), t.getY(), getZ()) > 5.5 * 5.5) return;
            sound(SoundEvents.SPIDER_AMBIENT, 4F, 0.5F);
            KotmFx.hit(this, t, dmg(10), true);
            Vec3 pin = t.position();
            grip(t, 30, k -> pin, 30, held -> { if (t.isAlive()) KotmFx.fling(t, position(), 1.2, 0.5); });
            for (int i = 0; i < 3; i++) after(7 + i * 8, () -> {
                if (!holding(t)) return;
                if (KotmFx.hit(this, t, dmg(12), true)) t.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 2));
                sound(SoundEvents.BEE_STING, 3F, 0.6F);
            });
        });
    }

    /** Under her or at her back: her abdomen swung round, the stinger raking all round under her. */
    @Override
    protected void answerHug(LivingEntity t, boolean behind) {
        strike(t, KotmStrike.of("attack3", 25, 10).band(-180, 180, 0, 6, -8, 3).live(3, false).damage(20).knock(1.6, 0.5, false).track(0, 0)
                .onHit((b, v) -> v.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1))));
    }

    private boolean decoy;
    private int mirrored, reeling, stepCooldown;
    private FishNectraEntity queen;
    private final List<FishNectraEntity> images = new java.util.ArrayList<>();
    private double ringAngle;

    @Override
    protected boolean hasBossBar() {
        return !decoy;
    }

    /** An image never goes to disk: its flag is not saved, so it would come back as a second queen. */
    @Override
    public boolean shouldBeSaved() {
        return !decoy && super.shouldBeSaved();
    }

    @Override
    protected boolean brainFree() {
        return !decoy && reeling <= 0 && dive <= 0 && !holdingAny();
    }

    @Override
    protected boolean ownMovement() {
        return true;
    }

    private final List<com.groid.cinematics.added.kotm.fx.KotmPropEntity> drawn = new java.util.ArrayList<>();

    /** A sigil on the ground at {@code at} for eight seconds: whoever stands in it is pinned there. */
    private void sigil(Vec3 at) {
        Vec3 g = new Vec3(at.x, KotmFx.groundY(level(), at.x, at.y + 1, at.z) + 0.06, at.z);
        level().playSound(null, g.x, g.y, g.z, SoundEvents.BEACON_ACTIVATE, net.minecraft.sounds.SoundSource.HOSTILE, 1.5F, 1.6F);
        drawn.removeIf(net.minecraft.world.entity.Entity::isRemoved);
        drawn.add(KotmFx.prop(this, "hex_sigil", g, 2.6F, 160).anim("turn").fixedFacing(random.nextFloat() * 360, 0).tick(p -> {
            for (LivingEntity v : KotmFx.around(level(), this, p.position(), 2.3)) {
                if (Math.abs(v.getY() - p.getY()) > 2) continue;
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 12, 7, false, false));
                v.addEffect(new MobEffectInstance(MobEffects.JUMP, 12, 128, false, false));
                v.setDeltaMovement(0, Math.min(0, v.getDeltaMovement().y), 0);
                v.hurtMarked = true;
                if (p.tickCount % 60 == 0) fxOn(v, "hexed", 0, 0, 0).send();
            }
        }));
    }

    /** The sigils (k_sigil): three drawn in a line through the target, a third of a second apart; a second and a half later eight rays go down that line. */
    private void sigils(LivingEntity t) {
        faceNow(t);
        play("k_sigil", 32);
        root(30);
        sigilsAt(t, 0);
    }

    private void sigilsAt(LivingEntity t, float turn) {
        Vec3 dir = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize().yRot(turn * Mth.DEG_TO_RAD), c = t.position();
        for (int i = -1; i <= 1; i++) {
            int k = i;
            after(8 + (i + 1) * 6, () -> sigil(c.add(dir.scale(k * 5.5))));
        }
        // a second and a half on, each sigil bursts up into a cluster of hex spikes: the one standing pinned in it is thrown out
        for (int i = -1; i <= 1; i++) {
            Vec3 at = c.add(dir.scale(i * 5.5));
            after(38 + (i + 1) * 4, () -> {
                KotmFx.pillarOf(this, at, 3.4F, 0.9F, 0, dmg(24), net.minecraft.world.level.block.Blocks.LAPIS_BLOCK.defaultBlockState());
                for (int k = 0; k < 3; k++) {
                    double an = Math.PI * 2 * k / 3 + random.nextDouble();
                    KotmFx.pillarOf(this, at.add(Math.cos(an) * 1.6, 0, Math.sin(an) * 1.6), 2.4F, 0.6F, 2, dmg(14), net.minecraft.world.level.block.Blocks.LAPIS_BLOCK.defaultBlockState());
                }
            });
        }
    }

    /**
     * The mirror (k_mirror: the flash at 8): three images of her stand with her at the four quarters round the target, turning slowly, for ten
     * seconds. The images' antennae are dark. An image struck bursts and its hex pins the striker; the true queen struck among them loses the
     * mirror, takes the blow twice over and reels for two seconds.
     */
    private void mirror(LivingEntity t) {
        play("k_mirror", 32);
        root(20);
        after(8, () -> {
            mirrored = 200;
            ringAngle = Math.atan2(getZ() - t.getZ(), getX() - t.getX());
            sound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 4F, 0.6F);
            fx("mirror", position()).send();
            for (int i = 0; i < 3; i++) {
                FishNectraEntity img = FishNectraReg.FISH_NECTRA.get().create(level());
                if (img == null) continue;
                img.decoy = true;
                img.queen = this;
                img.moveTo(getX(), getY(), getZ(), getYRot(), 0);
                img.setTarget(t);
                img.hideBone("l_beam", true);
                img.hideBone("right_beam", true);
                level().addFreshEntity(img);
                images.add(img);
            }
        });
    }

    private void mirrorTick(LivingEntity t) {
        mirrored--;
        images.removeIf(i -> !i.isAlive());
        if (mirrored <= 0 || t == null) { endMirror(); return; }
        ringAngle += 0.012;
        for (int i = 0; i < 4; i++) {
            FishNectraEntity e = i == 0 ? this : i - 1 < images.size() ? images.get(i - 1) : null;
            if (e == null) continue;
            double an = ringAngle + Math.PI / 2 * i;
            Vec3 want = new Vec3(t.getX() + Math.cos(an) * 12, t.getY() + 4, t.getZ() + Math.sin(an) * 12), d = want.subtract(e.position());
            e.getNavigation().stop();
            if (!e.isRooted()) e.setDeltaMovement(d.length() > 0.9 ? d.normalize().scale(0.9) : d);
            e.faceNow(t);
        }
    }

    private void endMirror() {
        mirrored = 0;
        for (FishNectraEntity i : images) if (i.isAlive()) i.puff();
        images.clear();
    }

    private void puff() {
        fx("mirror", position()).send();
        sound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 2F, 1.4F);
        discard();
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        if (level().isClientSide || s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(s, amount);
        if (decoy) {
            if (s.getEntity() instanceof LivingEntity l && !(l instanceof FishNectraEntity)) {       // the image's hex takes the striker
                l.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 6, false, false));
                l.hurt(damageSources().indirectMagic(this, queen), 8);
                puff();
            }
            return false;
        }
        if (mirrored > 0 && s.getEntity() instanceof LivingEntity) {
            amount *= 2;
            endMirror();
            reeling = 40;
            play("no", 40);
            root(40);
            sound(FishNectraReg.HURT.get(), 3F, 0.6F);
        } else if (reeling > 0) amount *= 1.5F;
        boolean r = super.hurt(s, amount);
        // struck by a blade between moves: she lifts off it and comes straight back down on whoever struck her, stinger first
        if (r && reeling <= 0 && mirrored <= 0 && stepCooldown <= 0 && !isActing() && dive <= 0 && s.getEntity() instanceof LivingEntity l && s.getDirectEntity() == l) {
            stepCooldown = 140;
            stingerDive(l);
        }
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
        return "nectra_queen";
    }

    @Override
    protected String loopAnim(boolean moving) {
        return moving || isAggressive() ? "fly" : "idle";
    }

    @Override
    protected String deathAnim() {
        return "roar";
    }

    @Override
    protected String meleeAnim() {
        return "attack";
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.FALL) || s.is(DamageTypes.LIGHTNING_BOLT) || s.is(DamageTypes.FALLING_ANVIL);
    }

    @Override
    protected void combatTick(LivingEntity target) {
        if (decoy) {
            if (queen == null || !queen.isAlive() || queen.mirrored <= 0) puff();
            return;
        }
        if (reeling > 0) reeling--;
        if (stepCooldown > 0) stepCooldown--;
        LivingEntity t = target != null && target.isAlive() ? target : null;
        setAggressive(t != null);
        if (mirrored > 0) { mirrorTick(t); return; }
        if (t == null) {
            Vec3 v = getDeltaMovement();
            setDeltaMovement(v.x * 0.8, isAggressive() ? 0 : -0.3D, v.z * 0.8);
            return;
        }
        if (dive > 0) { diveTick(t); return; }
        if (isRooted() || holdingAny()) return;
        // GROID 0.206: her stance: low and close (three up, at her sting's reach), a slow drift round the quarry; far off she comes on hard
        double want = getBbWidth() * 0.5 + 3.5;
        double d = Math.sqrt(distanceToSqr(t.getX(), getY(), t.getZ()));
        Vec3 away = new Vec3(getX() - t.getX(), 0, getZ() - t.getZ()).normalize(), side = new Vec3(-away.z, 0, away.x);
        double in = d > want + 10 ? -0.7 : d > want + 1.5 ? -0.4 : d < want - 1.5 ? 0.2 : 0;
        Vec3 v = side.scale(d < want + 3 ? 0.08 : 0).add(away.scale(in)).add(0, Mth.clamp((t.getY() + 3 - getY()) * 0.15, -0.35, 0.35), 0);
        getNavigation().stop();
        setDeltaMovement(v);
        faceSlow(t, 10);
    }

    /** Roars: regeneration and strength. */
    private void roar() {
        play("roar", 40);
        sound(FishNectraReg.ROAR.get(), 1.0F);
        after(22, () -> {
            addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 2, false, true));
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 240, 3, false, true));
        });
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return FishNectraReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return FishNectraReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return FishNectraReg.ROAR.get();
    }

    /** Sigil Storm: sigils flare on the ground, marked first, then in a ring and a last great ring. (clip g_sigilstorm, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void sigilstorm(LivingEntity t) {
        faceNow(t);
        play("g_sigilstorm", 56);
        root(54);
        after(14, () -> { KotmSig.rain(this, t.position(), 8, 8, 0, 3, "sigil_mark", "sigil_burst", 1.0F, 3, 24); });
        after(26, () -> { KotmSig.ring(this, 8, 6, 0, 1, "sigil_burst", 1.0F, 3, 26); });
        after(52, () -> { KotmSig.ring(this, 14, 11, 0, 0, "sigil_burst", 1.3F, 3.5, 30); });
    }

    /** Pinning Sting: two stings, the second pinning (slowing) whatever it catches. (clip g_pinning, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void pinning(LivingEntity t) {
        faceNow(t);
        play("g_pinning", 32);
        root(30);
        after(8, () -> { KotmSig.slam(this, ahead(4, 0, 0), 3, 30, "pin_burst", 0.9F, 0.6, 0.5); });
        after(24, () -> { KotmSig.slam(this, ahead(5, 0, 0), 5, 40, "pin_burst", 1.3F, 0.8, 0.6);for (LivingEntity v : com.groid.cinematics.added.kotm.fx.KotmFx.around(level(), this, position(), 6)) v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 60, 3, false, true)); });
    }
}
