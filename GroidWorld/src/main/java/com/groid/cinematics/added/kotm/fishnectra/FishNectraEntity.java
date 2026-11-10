package com.groid.cinematics.added.kotm.fishnectra;

import com.groid.cinematics.added.kotm.KotmBeast;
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
        moves.put("hex", this::hex);
        moves.put("doom", () -> { LivingEntity t = getTarget(); if (t != null) doom(t); });
        moves.put("sting", this::sting);
        moves.put("roar", this::roar);
        moves.put("double", this::doubleHit);
        moves.put("rays", this::rays);
    }

    /**
     * GROID: the hexer (docs/KOTM_OVERHAUL.md): the queen's body, so nothing else is the queen's. Her hexes are sigils drawn on the ground: stand
     * in one and you are pinned; she draws three in a line and fires her rays down it. Her rays come from the two antenna tips and cross where she
     * looks. The mirror: three false queens beside her, alike but for the antennae (only the true one's are lit). Strike a false one and its hex
     * takes you; strike the true one among them and the mirror breaks and she reels: the opening. She keeps her distance, and steps away from a blade.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        if (decoy) return;
        a.add(Attack.melee("sting", 7, 3, 60, 25, t -> { faceNow(t); sting(); }));
        a.add(Attack.melee("double", 7, 3, 60, 16, t -> { faceNow(t); doubleHit(); }));
        a.add(Attack.ranged("sigils", 6, 50, 6, 180, 62, this::sigils));
        a.add(Attack.ranged("antenna_rays", 8, 60, 5, 200, 60, this::antennaRays));
        a.add(Attack.ranged("mirror", 0, 60, 5, 400, 32, this::mirror).when(t -> mirrored <= 0));
        a.add(Attack.ranged("hex", 0, 40, 2, 160, 31, t -> hex()));
        a.add(Attack.ranged("doom", 4, 48, 5, 300, 40, this::doom).then("antenna_rays"));
        a.add(Attack.ranged("grand_hex", 6, 60, 7, 320, 62, t -> { sigils(t); after(34, () -> { LivingEntity tt = getTarget(); if (tt != null) sigilsAt(tt, 90); }); }).rage());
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
        return !decoy && reeling <= 0;
    }

    @Override
    protected boolean ownMovement() {
        return true;
    }

    private final List<com.groid.cinematics.added.kotm.fx.KotmPropEntity> drawn = new java.util.ArrayList<>();

    private boolean inSigil(LivingEntity v) {
        drawn.removeIf(net.minecraft.world.entity.Entity::isRemoved);
        for (var p : drawn) if (p.position().distanceToSqr(v.getX(), p.getY(), v.getZ()) < 2.3 * 2.3 && Math.abs(v.getY() - p.getY()) < 2) return true;
        return false;
    }

    /**
     * The doom (k_doom): a rune of three rings hangs over the target's head and follows it, closing for three seconds; when it shuts it bursts on
     * the target for heavy harm that armour does not turn and a wither. One way out: be standing in one of her sigils when it shuts (she draws one
     * a few blocks off as she speaks it). The sigil holds you, and she follows the doom with the antenna rays: choose which to take.
     */
    private void doom(LivingEntity t) {
        faceNow(t);
        play("k_doom", 40);
        root(30);
        sound(SoundEvents.EVOKER_PREPARE_ATTACK, 4F, 0.6F);
        after(20, () -> {
            if (!t.isAlive()) return;
            Vec3 side = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize().yRot((random.nextBoolean() ? 1 : -1) * Mth.HALF_PI).scale(6);
            sigil(t.position().add(side));
            level().playSound(null, t.getX(), t.getY(), t.getZ(), SoundEvents.ELDER_GUARDIAN_CURSE, net.minecraft.sounds.SoundSource.HOSTILE, 1.5F, 1.4F);
            KotmFx.prop(this, "doom_rune", t.position().add(0, t.getBbHeight() + 1.4, 0), 1.6F, 60).anim("count").fixedFacing(0, 0).tick(p -> {
                if (!t.isAlive()) { p.discard(); return; }
                p.setPos(t.getX(), t.getY() + t.getBbHeight() + 1.4, t.getZ());
                if (p.tickCount % 20 == 0) level().playSound(null, t.getX(), t.getY(), t.getZ(), SoundEvents.NOTE_BLOCK_BELL.get(), net.minecraft.sounds.SoundSource.HOSTILE, 2F, 0.5F + p.tickCount / 40F);
            }).end(p -> {
                p.discard();
                if (!t.isAlive()) return;
                Vec3 at = t.position().add(0, t.getBbHeight() + 1.4, 0);
                if (inSigil(t)) {
                    server().sendParticles(ParticleTypes.ENCHANT, at.x, at.y, at.z, 40, 0.5, 0.5, 0.5, 0.6);
                    level().playSound(null, at.x, at.y, at.z, SoundEvents.ZOMBIE_VILLAGER_CURE, net.minecraft.sounds.SoundSource.HOSTILE, 2F, 1.6F);
                    return;
                }
                server().sendParticles(ParticleTypes.DRAGON_BREATH, at.x, at.y - 1, at.z, 80, 0.6, 1, 0.6, 0.1);
                server().sendParticles(ParticleTypes.FLASH, at.x, at.y, at.z, 1, 0, 0, 0, 0);
                level().playSound(null, at.x, at.y, at.z, SoundEvents.WITHER_SHOOT, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.5F);
                t.hurt(damageSources().indirectMagic(this, this), dmg(30));
                t.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
            });
        });
    }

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
                if (p.tickCount % 10 == 0) server().sendParticles(ParticleTypes.WITCH, v.getX(), v.getY() + 0.5, v.getZ(), 8, 0.3, 0.5, 0.3, 0.02);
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
        Vec3 from = c.subtract(dir.scale(16)).add(0, 1.2, 0);
        after(30, () -> KotmFx.lane(this, from, (float) (Mth.atan2(dir.z, dir.x) * Mth.RAD_TO_DEG) - 90F, 32, 3, 22, palette()));
        for (int i = 0; i < 8; i++) after(52 + i * 2, () -> ray(from, dir));
    }

    private void ray(Vec3 from, Vec3 dir) {
        ManaRay ray = new ManaRay(FishNectraReg.MANA_RAY.get(), level());
        ray.setOwner(this);
        ray.setBaseDamage(5.0D);
        ray.setKnockback(1);
        ray.setPos(from);
        ray.shoot(dir.x, dir.y, dir.z, 1.3F, 0.0F);
        level().addFreshEntity(ray);
    }

    /** The antenna rays (k_rays): for two seconds each antenna tip fires in turn, the two lines crossing at the target. */
    private void antennaRays(LivingEntity t) {
        faceNow(t);
        play("k_rays", 60);
        root(56);
        sound(FishNectraReg.ABILITY_P.get(), 1.0F);
        for (int i = 0; i < 20; i++) {
            int k = i;
            after(10 + i * 2, () -> {
                LivingEntity tt = getTarget();
                if (tt == null) return;
                faceSlow(tt, 4);
                Vec3 tip = ahead(4.2, 4.6, k % 2 == 0 ? 2.6 : -2.6);
                ray(tip, tt.getBoundingBox().getCenter().subtract(tip).normalize());
                server().sendParticles(ParticleTypes.END_ROD, tip.x, tip.y, tip.z, 4, 0.1, 0.1, 0.1, 0.05);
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
            server().sendParticles(ParticleTypes.FLASH, getX(), getY() + 3, getZ(), 1, 0, 0, 0, 0);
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
        server().sendParticles(ParticleTypes.WITCH, getX(), getY() + 3, getZ(), 60, 1.5, 1.5, 1.5, 0.1);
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
        if (r && reeling <= 0 && mirrored <= 0 && stepCooldown <= 0 && !isActing() && s.getEntity() instanceof LivingEntity l && s.getDirectEntity() == l) stepAway(l);
        return r;
    }

    /** She steps away from a blade: gone, and fourteen blocks off on the far side of whoever struck. */
    private void stepAway(LivingEntity from) {
        stepCooldown = 120;
        double an = random.nextDouble() * Math.PI * 2;
        Vec3 to = from.position().add(Math.cos(an) * 14, 5, Math.sin(an) * 14);
        server().sendParticles(ParticleTypes.WITCH, getX(), getY() + 3, getZ(), 50, 1.5, 1.5, 1.5, 0.1);
        teleportTo(to.x, to.y, to.z);
        sound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 3F, 1.0F);
        faceNow(from);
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
        if (mirrored > 0) { mirrorTick(t); return; }
        if (t == null) {
            Vec3 v = getDeltaMovement();
            setDeltaMovement(v.x * 0.8, isAggressive() ? 0 : -0.3D, v.z * 0.8);
            return;
        }
        if (isRooted()) return;
        // her stance: she hangs twelve blocks off and five up, drifting round the target; close with her and she backs away
        ringAngle += 0.01;
        double d = Math.sqrt(distanceToSqr(t.getX(), getY(), t.getZ()));
        Vec3 away = new Vec3(getX() - t.getX(), 0, getZ() - t.getZ()).normalize(), side = new Vec3(-away.z, 0, away.x);
        Vec3 v = side.scale(0.12).add(away.scale(d < 10 ? 0.3 : d > 15 ? -0.3 : 0)).add(0, Mth.clamp((t.getY() + 5 - getY()) * 0.15, -0.3, 0.3), 0);
        getNavigation().stop();
        setDeltaMovement(v);
        faceSlow(t, 10);
    }

    private LivingEntity near(double radius) {
        LivingEntity t = getTarget();
        return t != null && t.isAlive() && distanceTo(t) <= radius + getBbWidth() / 2 && !t.isBlocking() ? t : null;
    }

    /** attack2: 25 ticks in, the target is pinned for three seconds. No damage. */
    private void hex() {
        play("attack2", 31);
        LivingEntity t = getTarget();
        after(10, () -> {
            sound(SoundEvents.BEACON_ACTIVATE, 0.6F, 1.0F);
            server().sendParticles(ParticleTypes.ENCHANTED_HIT, getX(), getY(), getZ(), 5, 0.2D, 0.2D, 0.2D, 0.5D);
        });
        after(25, () -> {
            if (t == null) return;
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 6, false, false));
            level().playSound(null, t.blockPosition(), SoundEvents.BEACON_ACTIVATE, net.minecraft.sounds.SoundSource.HOSTILE, 0.6F, 0.6F);
            server().sendParticles(ParticleTypes.WHITE_ASH, t.getX(), t.getY(), t.getZ(), 20, 0.2D, 0.2D, 0.2D, 0.5D);
        });
    }

    /** attack3: poison and slowness on the target within 6, 15 ticks in. */
    private void sting() {
        play("attack3", 25);
        after(15, () -> {
            LivingEntity t = near(6.0D);
            if (t == null) return;
            sound(SoundEvents.BEE_STING, 2.0F, 0.5F);
            t.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 3));
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
        });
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

    /** attack4: 15, then 16 seven ticks after, if still unguarded. */
    private void doubleHit() {
        play("attack4", 16);
        LivingEntity first = near(6.0D);
        if (first == null) return;
        after(5, () -> {
            first.hurt(hit(), 15.0F);
            after(7, () -> {
                if (first.isBlocking()) return;
                first.invulnerableTime = 0;   // the second hit is its own blow
                first.hurt(hit(), 16.0F);
            });
        });
    }

    /** The ability: 40 mana rays down its line of sight, five ticks apart. */
    private void rays() {
        play("ability", 201);
        sound(FishNectraReg.ABILITY_P.get(), 1.0F);
        for (int i = 0; i < 40; i++) {
            after(i * 5, () -> {
                ManaRay ray = new ManaRay(FishNectraReg.MANA_RAY.get(), level());
                ray.setOwner(this);
                ray.setBaseDamage(5.0D);
                ray.setKnockback(1);
                ray.setPos(getX(), getEyeY() - 0.1D, getZ());
                LivingEntity t = getTarget();
                Vec3 d = t != null ? t.getEyePosition().subtract(getEyePosition()).normalize() : getLookAngle();   // a body this big barely tilts: its look alone shoots over a player's head
                ray.shoot(d.x, d.y, d.z, 1.0F, 0.0F);
                level().addFreshEntity(ray);
            });
        }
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
}
