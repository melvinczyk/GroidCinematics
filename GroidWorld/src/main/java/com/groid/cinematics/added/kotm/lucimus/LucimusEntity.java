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
     * GROID: the combat brain's moves (KotmBeast.Attack): its own bite, healing shove, burst and falling stars; wing crescents up close; the holy beam (a gold Tremorzilla beam), a dive strike and a starfall of lobbed light at range; below half health, a supernova as a mushroom cloud. Animations: tools/gen_kotm_anims.py (k_*); effects: added/kotm/fx.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        // its own kit (2026-11-08): its own art (KotmPropEntity, tools/port_kotm_props.py); the shared moves below are rare fillers
        a.add(Attack.ranged("judgement", 6, 60, 8, 140, 44, t -> judgement(t)));
        a.add(Attack.ranged("radiance", 0, 30, 5, 180, 40, t -> radiance()));
        a.add(Attack.ranged("dawnbreaker", 0, 72, 7, 420, 90, t -> dawnbreaker(t)).rage());
        // third wave: holy lightning, the holy beam swept round, a blink through a gate of light, a celestial shield, a vortex of light.
        a.add(Attack.ranged("holy_lightning", 6, 64, 1, 170, 44, t -> { play("k_rise", 44); lightning(t, 8, 9, 4, 28, 2); }));
        a.add(Attack.ranged("holy_sweep", 0, 44, 1, 240, 80, t -> { play("k_breath", 80); spinBeam(4.0, 6.0, 16, 80, 1.4F, 44, 56, 5F); }));
        a.add(Attack.ranged("light_blink", 8, 64, 1, 180, 40, t -> { play("k_brace", 30); blink(t, 16, () -> { play("k_swipe", 24); after(8, () -> slashFan(t, 3, 60, 5, 11, 30)); }); }));
        a.add(Attack.ranged("celestial_shield", 0, 72, 2, 400, 64, t -> { play("k_brace", 64); root(64); shield(60, 36); }).rage());
        a.add(Attack.ranged("light_vortex", 6, 56, 1, 240, 40, t -> { play("k_rise", 40); after(14, () -> tornadoes(2, 2.6F, 18, 160, 26)); }));
        // signature: the heavens. A constellation of beams falls in a ring and then the middle, a halo of light runs out, meteors fall burning.
        a.add(Attack.ranged("constellation", 6, 64, 1, 200, 70, t -> {
            play("k_rise", 70);
            root(60);
            Vec3 c = t.position();
            for (int i = 0; i < 6; i++) { double an = Math.PI * 2 * i / 6; after(i * 4, () -> KotmFx.skyBeam(this, c.add(Math.cos(an) * 6, 0, Math.sin(an) * 6), 30, 16, 40, 1.2F, dmg(44), palette())); }
            after(28, () -> skyBeams(t, 1, 0, 0, 2.4F, 70, 46));
        }));
        a.add(Attack.melee("halo", 20, 1, 140, 40, t -> { play("k_cast", 40); after(14, () -> { KotmFx.wave(this, position(), 30, 1.2, 4, dmg(30), palette()); slashRing(12, 3, 10, 22); }); }));
        a.add(Attack.ranged("meteor_shower", 8, 64, 1, 200, 50, t -> { play("k_rise", 50); skyRain(t, 9, 9, 40, 1.4F, 26, 4.5F, net.minecraft.world.level.block.Blocks.MAGMA_BLOCK.defaultBlockState(), 3); }));
        a.add(Attack.melee("bite", 9, 1, 40, 45, t -> { faceNow(t); bite(); }));
        a.add(Attack.melee("shove", 9, 1, 140, 80, t -> { faceNow(t); shove(); }));
        a.add(Attack.melee("burst", 10, 1, 80, 45, t -> burst()));
        a.add(Attack.melee("wing_crescents", 12, 1, 60, 24, t -> { play("k_swipe", 24); after(8, () -> slashFan(t, 3, 50, 5, 11, 26)); }));
        a.add(Attack.ranged("stars", 6, 50, 1, 260, 120, t -> stars()));
        a.add(Attack.ranged("holy_beam", 8, 64, 1, 200, 80, t -> { play("k_breath", 80); beamAt(4.0, 6.0, 16, 80, 1.6F, 66, 66, 1.8F); }));
        a.add(Attack.ranged("dive", 12, 50, 1, 160, 32, t -> { play("k_dive", 32); diveAt(t, 8, 1.8, 6.5, 40); }));
        a.add(Attack.ranged("starfall", 8, 64, 1, 170, 70, t -> { play("k_cast", 70); for (int i = 0; i < 4; i++) after(12 + i * 10, () -> lob(t, ahead(0, 12, 0), 4, 14, 1.1F, 20, 4)); }));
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

    // ---- its own kit --------------------------------------------------------------------------------------------------------------------

    /** Small suns kindle in the sky round the target, then each brings down a beam; the last and biggest on the target. */
    private void judgement(LivingEntity t) {
        play("k_cast", 44);
        Vec3 c = onGround(t.position());
        for (int i = 0; i < 6; i++) { double a2 = Math.PI / 3 * i; Vec3 at = c.add(Math.cos(a2) * 5, 0, Math.sin(a2) * 5);
            prop("luci/sun", at.add(0, 18, 0), 2F, 0, 40, true);
            after(18 + i * 2, () -> KotmFx.skyBeam(this, at, 18, 0, 16, 2F, dmg(24), palette())); }
        prop("luci/sun", c.add(0, 20, 0), 4F, 0, 50, true);
        after(34, () -> KotmFx.skyBeam(this, c, 20, 0, 20, 3.5F, dmg(40), palette()));
    }

    /** A sun blazes up in its chest: everyone near is blinded and burned. */
    private void radiance() {
        play("k_brace", 40);
        var s = prop("luci/sun", position().add(0, getBbHeight() * 0.5, 0), 3F, 0, 40, true);
        if (s != null) s.ride(new Vec3(0, getBbHeight() * 0.5, 1));
        after(16, () -> { for (LivingEntity v : KotmFx.around(level(), this, position(), 30)) v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.BLINDNESS, 50, 0));
            hitAt(position(), 10, dmg(30), 1.4, 0.6); });
    }

    /** Gathers the dawn: a sun swelling above it, then one vast beam of light onto the target. */
    private void dawnbreaker(LivingEntity t) {
        play("k_rise", 90); root(90);
        var s = prop("luci/sun", position().add(0, getBbHeight() + 8, 0), 10F, 0, 80, true);
        if (s != null) s.ride(new Vec3(0, getBbHeight() + 8, 0));
        after(50, () -> { LivingEntity tt = getTarget(); if (tt == null) return; Vec3 c = tt.position(); KotmFx.skyBeam(this, c, 80, 20, 40, 9F, dmg(60), palette());
            after(22, () -> hitAt(c, 14, dmg(30), 1.6, 0.8)); });
    }

    @Override
    protected String[][] bodyBlows() {
        return new String[][] {
                {"holy_bite", "attack", "1.0", "0.5", "bite"},
                {"wing_cleave", "attack2", "2.2", "0.5", "swipe"},
                {"tail_smite", "k_swipe", "1.2", "0.5", "around"}
        };
    }
}
