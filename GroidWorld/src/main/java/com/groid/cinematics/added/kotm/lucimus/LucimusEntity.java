package com.groid.cinematics.added.kotm.lucimus;

import com.groid.cinematics.added.kotm.KotmBeast;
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
    private int clock;
    private int frozen;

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
        moves.put("bite", this::bite);
        moves.put("shove", this::shove);
        moves.put("burst", this::burst);
        moves.put("stars", this::stars);
    }

    /**
     * GROID: the constellation (docs/KOTM_OVERHAUL.md). Its own bite, shove, burst and falling stars; the constellation (five stars fall round the target
     * and stay, lines of light join them into a fence that burns to cross, and after nine seconds the figure closes on its middle); its tentacles, which
     * lift what they catch and feed on it; a gate (it fires into one and the beam comes out of another, beside the target). Enraged, the eclipse.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(Attack.melee("bite", 8, 5, 50, 20, t -> { faceNow(t); bite(); }).then("shove"));
        a.add(Attack.melee("shove", 8, 3, 80, 45, t -> { faceNow(t); shove(); }));
        a.add(Attack.melee("burst", 10, 2, 140, 40, t -> burst()));
        a.add(Attack.melee("tentacle_grab", 8, 5, 150, 50, this::tentacleGrab));
        a.add(Attack.ranged("stars", 8, 60, 4, 240, 80, t -> stars()));
        a.add(Attack.ranged("constellation", 0, 60, 8, 320, 70, this::constellation).when(t -> nodes.isEmpty()));
        a.add(Attack.ranged("gate", 8, 60, 6, 170, 60, this::gate));
        a.add(Attack.ranged("eclipse", 0, 60, 8, 420, 70, t -> {
            play("roar", 70);
            sound(net.minecraft.sounds.SoundEvents.WITHER_SPAWN, 5F, 0.5F);
            for (LivingEntity v : KotmFx.around(level(), this, position(), 60)) v.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 220, 0, false, false));
            after(20, () -> skyBeams(t, 9, 12, 6, 1.4F, 40, 30));
        }).rage());
    }

    private final java.util.List<com.groid.cinematics.added.kotm.fx.KotmPropEntity> nodes = new java.util.ArrayList<>();
    private Vec3 figure = Vec3.ZERO;
    private int figureFor;

    private void constellation(LivingEntity t) {
        play("k_cast", 70);
        figure = new Vec3(t.getX(), KotmFx.groundY(level(), t.getX(), t.getY() + 1, t.getZ()), t.getZ());
        figureFor = 0;
        double start = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < 5; i++) {
            double an = start + Math.PI * 2 * i / 5;
            Vec3 g = figure.add(Math.cos(an) * 9.5, 0, Math.sin(an) * 9.5);
            double gy = KotmFx.groundY(level(), g.x, g.y + 3, g.z);
            after(8 + i * 5, () -> {
                KotmFx.ring(this, new Vec3(g.x, gy, g.z), 2.5, 18, palette());
                nodes.add(KotmFx.prop(this, "star_node", new Vec3(g.x, gy + 28, g.z), 2.4F, 280).fixedFacing(0, 0).anim("spin").motion(new Vec3(0, -1.5, 0))
                        .land(p -> {
                            for (LivingEntity v : KotmFx.around(level(), this, p.position(), 2.8)) if (KotmFx.hit(this, v, dmg(18), true)) KotmFx.fling(v, p.position(), 0.8, 0.5);
                            p.setPos(p.getX(), p.getY() + 1.6, p.getZ());
                            level().playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME, net.minecraft.sounds.SoundSource.HOSTILE, 5F, 0.5F);
                            KotmFx.shake(server(), p.position(), 16, 0.6F, 6);
                        }));
            });
        }
    }

    /** The front tentacles (attack2): what they catch is lifted for a second and a half and fed on (it heals a hundredth of itself three times), then dropped away. */
    private void tentacleGrab(LivingEntity t) {
        faceNow(t);
        play("attack2", 45);
        root(45);
        after(10, () -> {
            if (!t.isAlive() || distanceTo(t) - getBbWidth() * 0.5 > 8) return;
            for (int i = 0; i < 30; i++) {
                int k = i;
                after(i, () -> {
                    if (!t.isAlive()) return;
                    hold(t, ahead(4.5, 5 + Math.sin(k * 0.4) * 0.5, 0));
                    if (k % 10 == 5) { KotmFx.hit(this, t, dmg(8), true); heal(getMaxHealth() * 0.01F); server().sendParticles(net.minecraft.core.particles.ParticleTypes.HEART, getX(), getY() + 6, getZ(), 4, 1.5, 1, 1.5, 0); }
                });
            }
            after(30, () -> { if (t.isAlive()) { KotmFx.hit(this, t, dmg(14), true); KotmFx.fling(t, position(), 2.2, 0.8); } });
        });
    }

    /** It fires into a gate before it, and the beam comes out of another beside the target, across it, for two seconds. */
    private void gate(LivingEntity t) {
        faceNow(t);
        play("k_rise", 60);
        root(60);
        Vec3 in = ahead(6, 4, 0);
        double an = random.nextDouble() * Math.PI * 2;
        Vec3 out = t.position().add(Math.cos(an) * 12, 4, Math.sin(an) * 12);
        KotmFx.portal(this, in, 5, 66, false);
        KotmFx.portal(this, out, 5, 66, false);
        sound(net.minecraft.sounds.SoundEvents.END_PORTAL_SPAWN, 3F, 1.4F);
        after(20, () -> {
            Vec3 mouth = ahead(2, 5, 0), a0 = in.subtract(mouth), a1 = t.getBoundingBox().getCenter().subtract(out);
            KotmFx.beam(this, 0, 0, 2, 42, 1.2F, (float) a0.length(), 0, 0, palette()).fixed(mouth, yawOf(a0), pitchOf(a0));
            KotmFx.beam(this, 0, 0, 2, 42, 1.4F, 34, dmg(50), 0, palette()).fixed(out, yawOf(a1), pitchOf(a1));
            sound(net.minecraft.sounds.SoundEvents.WARDEN_SONIC_BOOM, 4F, 1.3F);
        });
    }

    private static float yawOf(Vec3 d) {
        return (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
    }

    private static float pitchOf(Vec3 d) {
        return (float) -(Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG);
    }

    private void overhaulTick(LivingEntity t) {
        nodes.removeIf(net.minecraft.world.entity.Entity::isRemoved);
        if (nodes.isEmpty()) return;
        figureFor++;
        if (figureFor % 10 == 0) {                             // the lines of the figure: light from star to star, burning whoever crosses one
            for (int i = 0; i < nodes.size(); i++) {
                var n0 = nodes.get(i);
                var n1 = nodes.get((i + 1) % nodes.size());
                if (n0 == n1 || !n0.landed() || !n1.landed()) continue;
                Vec3 p0 = n0.position(), seg = n1.position().subtract(p0);
                KotmFx.arc(this, p0, n1.position(), 0, 0, palette(), null);
                for (LivingEntity v : foes(figure.x, figure.y, figure.z, 16)) {
                    Vec3 r = v.getBoundingBox().getCenter().subtract(p0);
                    double u = Mth.clamp(r.dot(seg) / seg.lengthSqr(), 0, 1);
                    if (r.subtract(seg.scale(u)).lengthSqr() < 1.6 * 1.6 + 1) KotmFx.hit(this, v, dmg(12), true);
                }
            }
        }
        if (figureFor >= 200) {                                // the figure closes on its middle
            for (var n : nodes) { KotmFx.arc(this, n.position(), figure.add(0, 1, 0), 0, 0, palette(), null); n.discard(); }
            nodes.clear();
            KotmFx.skyBeam(this, figure, 30, 0, 20, 3F, 0, palette());
            for (LivingEntity v : KotmFx.around(level(), this, figure, 7.5)) if (KotmFx.hit(this, v, dmg(38), true)) KotmFx.fling(v, figure, 1.5, 0.8);
            KotmFx.shake(server(), figure, 40, 1.4F, 16);
            level().playSound(null, figure.x, figure.y, figure.z, net.minecraft.sounds.SoundEvents.TRIDENT_THUNDER, net.minecraft.sounds.SoundSource.HOSTILE, 6F, 1.2F);
        }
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
        overhaulTick(target);
        if (tickCount % 20 == 0) {
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60, 2, false, false));
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 2, false, false));
        }
        if (tickCount % 10 == 0 && !isInWaterOrBubble()) carve(4, 7, 3.0F);
        if (!isAggressive()) {
            Vec3 v = getDeltaMovement();
            setDeltaMovement(v.x, -0.3D, v.z);
            return;
        }
        if (frozen > 0) {
            frozen--;
            root(1);
            return;
        }
        clock++;
        if (legacyClock()) switch (clock) {
            case 40 -> bite();
            case 111 -> shove();
            case 250 -> burst();
            case 320 -> stars();
            default -> {}
        }
        if (clock >= 380) clock = 0;
    }

    private AABB around() {
        return new AABB(getX() - 10.0D, getY() - 5.0D, getZ() - 10.0D, getX() + 10.0D, getY() + 5.0D, getZ() + 10.0D);
    }

    private java.util.List<LivingEntity> inBox() {
        return level().getEntitiesOfClass(LivingEntity.class, around(), e -> e != this && !(e instanceof KotmBeast) && !(e instanceof LucimusPart) && !e.isSpectator() && e.isAlive());
    }

    /** attack2: 30 to the nearest within 12, 24 ticks in. */
    private void bite() {
        play("attack2", 45);
        frozen = 54;
        after(24, () -> {
            LivingEntity best = null;
            double bestD = Double.MAX_VALUE;
            for (LivingEntity l : foes(12.0D)) {
                if (l instanceof LucimusPart) continue;
                double d = l.distanceToSqr(this);
                if (d < bestD) {
                    bestD = d;
                    best = l;
                }
            }
            if (best == null) return;
            server().sendParticles(ParticleTypes.CRIT, best.getX(), best.getY() + 1.0D, best.getZ(), 20, 0.5D, 1.0D, 0.5D, 0.1D);
            best.hurt(hit(), 30.0F);
        });
    }

    /** attack3: throws all around it, 10 each, then springs back and heals 12. */
    private void shove() {
        play("attack3", 80);
        frozen = 96;
        for (LivingEntity t : inBox()) {
            double dx = t.getX() - getX(), dz = t.getZ() - getZ(), dist = Math.sqrt(dx * dx + dz * dz);
            if (dist == 0.0D) continue;
            t.hurt(hit(), 10.0F);
            fling(t, dx / dist * 2.5D, 0.6D, dz / dist * 2.5D);
        }
        setDeltaMovement(-getLookAngle().x * 1.2D, 0.4D, -getLookAngle().z * 1.2D);
        hurtMarked = true;
        setHealth(Math.min(getMaxHealth(), getHealth() + 12.0F));
    }

    /** attack2: 20 to all around it. */
    private void burst() {
        play("attack2", 45);
        frozen = 54;
        for (LivingEntity t : inBox()) {
            t.hurt(hit(), 20.0F);
            server().sendParticles(ParticleTypes.EXPLOSION, t.getX(), t.getY(), t.getZ(), 1, 0.3D, 0.3D, 0.3D, 0.01D);
        }
    }

    /** i_roar: three stars over each thing within 15, each falling from 36 to 40 up, within the next four seconds. */
    private void stars() {
        play("i_roar", 120);
        sound(LucimusReg.ROAR.get(), 1.0F, 0.5F);
        after(20, () -> server().sendParticles(ParticleTypes.CLOUD, getX(), getY(), getZ(), 20, 3.0D, 3.0D, 3.0D, 1.0D));
        for (LivingEntity t : foes(15.0D)) {
            if (t instanceof LucimusPart || t instanceof FallingStar) continue;
            for (int i = 0; i < 3; i++) {
                after(20 + random.nextInt(60), () -> LucimusReg.STAR.get().spawn(server(), BlockPos.containing(t.getX(), t.getY() + 36.0D + random.nextDouble() * 4.0D, t.getZ()), MobSpawnType.MOB_SUMMONED));
            }
        }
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
}
