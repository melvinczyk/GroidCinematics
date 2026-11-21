package com.groid.cinematics.added.kotm.anguirus;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.KotmSig;
import com.groid.cinematics.added.kotm.KotmStrike;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * GROID: the Anguirus, Kaiju Calamity's Snifferous by kodyd, from its boss form: it sleeps in its cave pose until hit, wakes, and answers hits with thorns half the time. The 500 tick clock is
 * the original's, with the pit it opens under the target. The tameable form's ability (pits under all around it) and the rider's ball roll go to the AI. Not ported: taming, riding, the saddle, the scale drops.
 */
public class AnguirusEntity extends KotmBeast {
    // GROID: its own colours for its effects (vfx/kotm/anguirus/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0xA07850; }

    @Override
    public int vfxTint2() { return 0xC08CFF; }

    private static final EntityDataAccessor<Boolean> ASLEEP = SynchedEntityData.defineId(AnguirusEntity.class, EntityDataSerializers.BOOLEAN);

    private int clock;
    private boolean hasRoared;
    private int waking;

    public AnguirusEntity(EntityType<? extends AnguirusEntity> type, Level level) {
        super(type, level);
        this.xpReward = 1955;
        this.setMaxUpStep(1.5F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.35D).add(Attributes.MAX_HEALTH, 850.0D).add(Attributes.ARMOR, 25.0D).add(Attributes.ATTACK_DAMAGE, 28.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D).add(Attributes.KNOCKBACK_RESISTANCE, 20.0D).add(Attributes.ATTACK_KNOCKBACK, 4.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ASLEEP, true);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Asleep", entityData.get(ASLEEP));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(ASLEEP, tag.getBoolean("Asleep"));
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("tectonic", () -> { LivingEntity t = getTarget(); if (t != null) tectonic(t); });
        moves.put("spinestorm", () -> { LivingEntity t = getTarget(); if (t != null) spinestorm(t); });
        moves.put("wake", this::wake);
        moves.put("stomp", this::stomp);
        moves.put("slab_flip", () -> { LivingEntity t = getTarget(); if (t != null) slabFlip(t); });
        moves.put("roar", this::roar);
        moves.put("bash", this::bash);
        moves.put("pit", this::pit);
        moves.put("pits", this::pits);
        moves.put("tip", this::tip);
    }

    /**
     * GROID: the digger (docs/beasts/KOTM.md): armour and earth. It does not come to you; the ground does. It sniffs the target out, tunnels to
     * it (the ground caves in along its way) and comes up behind it. What it digs out it throws: a geode that splits into amethyst shards where it
     * lands. Its carapace turns blows from before and above it; whoever goes behind it gets its back spines. The pits are the original's, and the
     * way in: a pit opened while the target stands against it takes its own feet, and it lies on its back with its belly showing.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(combo("quake", "g_quake", 0, 14, 7, 220, new double[] {0.5, 1.28, 2.06}, "spine_burst", true, 1.0F, KotmBeast.CROWD | KotmBeast.PUNISH));
        a.add(combo("rollcrash", "g_rollcrash", 0, 12, 6, 200, new double[] {0.45, 1.23, 2.21}, null, false, 1.0F, KotmBeast.PUNISH));
        a.add(breath("seismic_beam", 14, 60, 8, 260, 40, 56, 1.7F, 2.0F, 1.8F));
        a.add(Attack.ranged("tectonic", 3, 22, 4, 300, 54, this::tectonic).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("spinestorm", 3, 12, 3, 300, 40, this::spinestorm).tag(KotmBeast.CROWD));
        a.add(blow("stomp", 4, 30, stompStrike()).when(t -> Math.abs(bearing(t)) < 70));      // GROID 0.206: its own bands, on its poses' contact frames
        a.add(blow("bash", 4, 50, bashStrike()).when(t -> Math.abs(bearing(t)) < 50).tag(KotmBeast.PUNISH));
        a.add(Attack.melee("back_spines", 10, 12, 50, 24, t -> backSpines()).when(t -> Math.abs(bearing(t)) > 115).tag(KotmBeast.CROWD|KotmBeast.GUARD));
        a.add(Attack.ranged("pit", 0, 40, 4, 160, 31, t -> pit()));
        a.add(Attack.ranged("pits", 4, 30, 2, 260, 30, t -> pits()).rage());
        a.add(Attack.ranged("slab_flip", 7, 26, 6, 200, 34, this::slabFlip).then("bash").tag(KotmBeast.GAP));
        a.add(Attack.ranged("spoil", 8, 56, 6, 110, 36, this::spoil).tag(KotmBeast.ANTI_AIR));
        a.add(Attack.ranged("sniff_and_dig", 8, 60, 6, 220, 120, this::sniffAndDig).tag(KotmBeast.GAP));
    }

    private int tipped;
    private boolean under;

    @Override
    protected boolean brainFree() {
        return tipped <= 0 && !under && !entityData.get(ASLEEP) && waking <= 0;
    }

    /** {@code n} amethyst shards from {@code at}, one down each of the yaws from {@code yaw0} stepping {@code step}, pitched {@code pitch} up. */
    private void shards(Vec3 at, int n, float yaw0, float step, float pitch, float damage) {
        for (int i = 0; i < n; i++) {
            Vec3 d = Vec3.directionFromRotation(-pitch, yaw0 + i * step);
            KotmFx.prop(this, "amethyst_shard", at.add(d.scale(1.2)), 2.2F, 50).anim("fly").falling(0.03).motion(d.scale(1.25))
                    .hit(0.9, (p, v) -> { if (KotmFx.hit(this, v, dmg(damage), true)) p.discard(); })
                    .land(p -> { server().sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.AMETHYST_BLOCK.defaultBlockState()), p.getX(), p.getY() + 0.2, p.getZ(), 8, 0.3, 0.2, 0.3, 0.1); p.life(p.tickCount + 40); });
        }
        level().playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.HOSTILE, 3F, 0.7F);
    }

    /** The spoil (k_spoil: the geode leaves its nose at 22): a boulder dug out and lobbed at the target; where it lands it bursts and eight shards go out all round, low. */
    /**
     * The slab flip (k_heave): it shoves its nose under the ground and a crack runs out from it to the target; then the ground the target stands on,
     * a slab five blocks long hinged on the side nearer the beast, is heaved over, and everyone on it is thrown up and over the hinge to land at
     * its feet, where its bash is waiting. Stepping off the slab sideways before it goes is the answer.
     */
    private void slabFlip(LivingEntity t) {
        faceNow(t);
        play("k_heave", 32);
        root(30);
        sound(SoundEvents.ROOTED_DIRT_BREAK, 4F, 0.5F);
        Vec3 away = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ()).normalize();
        Vec3 hinge = t.position().subtract(away.scale(2.5));
        hinge = new Vec3(hinge.x, KotmFx.groundY(level(), hinge.x, t.getY() + 2, hinge.z), hinge.z);
        Vec3 mid = hinge.add(away.scale(2.5));
        Vec3 h = hinge;
        for (int i = 0; i < 10; i++) {             // the crack running out to it
            Vec3 at = position().lerp(h, i / 10.0);
            after(i, () -> server().sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, KotmFx.ground(level(), at)), at.x, KotmFx.groundY(level(), at.x, at.y + 3, at.z) + 0.2, at.z, 10, 0.4, 0.1, 0.4, 0.1));
        }
        KotmFx.ring(this, mid, 3, 12, palette());
        after(12, () -> {
            KotmFx.prop(this, "earth_slab", h, 2.5F, 40).anim("heave").fixedFacing((float) (Mth.atan2(away.x, away.z) * Mth.RAD_TO_DEG), 0);
            KotmFx.shake(server(), mid, 24, 0.9F, 8);
            level().playSound(null, mid.x, mid.y, mid.z, SoundEvents.GRASS_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 0.5F);
            level().playSound(null, mid.x, mid.y, mid.z, SoundEvents.GENERIC_EXPLODE, net.minecraft.sounds.SoundSource.HOSTILE, 2F, 0.6F);
            Vec3 land = ahead(5, 0, 0);
            for (LivingEntity v : KotmFx.around(level(), this, mid, 3.4)) {
                if (!KotmFx.hit(this, v, dmg(12), false)) continue;
                Vec3 d = new Vec3(land.x - v.getX(), 0, land.z - v.getZ());
                v.setDeltaMovement(d.x / 20, 1.15, d.z / 20);
                v.hurtMarked = true;
            }
            server().sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, KotmFx.ground(level(), mid)), mid.x, mid.y + 0.5, mid.z, 60, 2, 0.5, 2, 0.2);
        });
    }

    private void spoil(LivingEntity t) {
        faceNow(t);
        play("k_spoil", 36);
        root(30);
        sound(SoundEvents.GRAVEL_BREAK, 3F, 0.6F);
        after(22, () -> {
            if (!t.isAlive()) return;
            Vec3 from = ahead(4, 3.5, 0), to = t.position().subtract(from);
            double flight = Mth.clamp(to.horizontalDistance() / 1.3, 10, 30), g = 0.06;
            KotmFx.ring(this, t.position(), 3, (int) flight, palette());
            KotmFx.prop(this, "geode", from, 2.6F, (int) flight + 40).anim("tumble").falling(g).motion(new Vec3(to.x / flight, (to.y + 0.5 * g * flight * flight) / flight, to.z / flight))
                    .hit(1.5, (p, v) -> KotmFx.hit(this, v, dmg(24), false))
                    .land(p -> {
                        Vec3 at = p.position();
                        for (LivingEntity v : KotmFx.around(level(), this, at, 3)) if (KotmFx.hit(this, v, dmg(20), false)) KotmFx.fling(v, at, 0.8, 0.5);
                        KotmFx.crater(server(), at, 1.6, 8);
                        KotmFx.shake(server(), at, 18, 0.8F, 8);
                        level().playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2F, 1.2F);
                        shards(at.add(0, 0.8, 0), 8, random.nextFloat() * 45, 45, 8, 12);
                        p.discard();
                    });
        });
    }

    /** The back spines (k_backspines: they go at 9): for whoever stands behind it, five shards thrown backward in a fan. */
    private void backSpines() {
        fxOn("spines", 0, 0, 0).fixedDir().yaw(yBodyRot + 180).send();
        play("k_backspines", 24);
        root(20);
        after(9, () -> {
            shards(position().add(0, 3.5, 0), 5, getYRot() + 180 - 36, 18, 10, 14);
            for (LivingEntity v : KotmFx.around(level(), this, ahead(-4, 1, 0), 4.5)) if (KotmFx.hit(this, v, dmg(18), true)) KotmFx.fling(v, position(), 1.2, 0.5);
        });
    }

    /**
     * Sniff and dig (k_sniff, k_under, k_surface): it snuffles the target out (they glow to it), goes under, and tunnels to them: the ground caves
     * in along its way. It comes up behind where they are looking and brings both front feet down.
     */
    private void sniffAndDig(LivingEntity t) {
        fx("sniff", ahead(3, 1, 0)).send();
        faceNow(t);
        play("k_sniff", 32);
        root(116);
        after(8, () -> { t.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0, false, false)); sound(AnguirusReg.IDLE.get(), 2F, 1.5F); });
        after(32, () -> { play("k_under", 24); sound(SoundEvents.GRAVEL_BREAK, 4F, 0.5F); });
        Vec3[] at = {position()};
        after(54, () -> { under = true; setInvisible(true); at[0] = position(); });
        for (int i = 0; i < 44; i++) {
            int k = i;
            after(54 + i, () -> {
                LivingEntity tt = getTarget();
                if (tt != null) {
                    Vec3 look = tt.getLookAngle().multiply(1, 0, 1);
                    Vec3 goal = tt.position().subtract((look.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : look.normalize()).scale(5));
                    Vec3 d = new Vec3(goal.x - at[0].x, 0, goal.z - at[0].z);
                    at[0] = at[0].add(d.length() > 1.0 ? d.normalize().scale(1.0) : d);
                }
                double gy = KotmFx.groundY(level(), at[0].x, getY() + 1, at[0].z);
                Vec3 m = new Vec3(at[0].x, gy, at[0].z);
                fx("dig", position()).send();
                if (k % 3 == 0) { KotmFx.crater(server(), m, 1.4, 3); level().playSound(null, m.x, m.y, m.z, SoundEvents.GRAVEL_STEP, SoundSource.HOSTILE, 3F, 0.5F); KotmFx.shake(server(), m, 12, 0.4F, 4); }
            });
        }
        after(92, () -> KotmFx.ring(this, at[0], 4.5, 8, palette()));
        after(100, () -> {
            double gy = KotmFx.groundY(level(), at[0].x, getY() + 2, at[0].z);
            teleportTo(at[0].x, gy, at[0].z);
            under = false;
            setInvisible(false);
            LivingEntity tt = getTarget();
            if (tt != null) faceNow(tt);
            play("k_surface", 28);
            KotmFx.crater(server(), position(), 2.5, 14);
            sound(SoundEvents.GENERIC_EXPLODE, 2.5F, 0.7F);
        });
        after(110, () -> {
            for (LivingEntity v : KotmFx.around(level(), this, ahead(4, 0, 0), 5)) if (KotmFx.hit(this, v, dmg(34), true)) KotmFx.fling(v, position(), 1.5, 0.6);
            KotmFx.shake(server(), position(), 30, 1.3F, 12);
        });
    }

    /** Its own pit took its feet: on its back for four and a half seconds, belly up, every blow counting three quarters again. */
    private void tip() {
        tipped = 90;
        play("k_tipped", 90);
        root(90);
        sound(AnguirusReg.HURT.get(), 3F, 0.7F);
        KotmFx.shake(server(), position(), 30, 1.2F, 12);
    }

    @Override
    public FxPalette palette() {
        return FxPalette.VIOLET;
    }

    @Override
    protected String roarAnim() {
        return "roar";
    }

    @Override
    protected String defaultTexture() {
        return "snifferous";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (entityData.get(ASLEEP)) return "cave";
        if (isSprinting()) return "ball";
        return moving ? (isAggressive() ? "run" : "walk") : "idle";
    }

    @Override
    protected String deathAnim() {
        return "roar";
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
        return 0.8D;
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.FALLING_ANVIL);
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        if (!level().isClientSide) {
            if (under && !s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
            net.minecraft.world.entity.Entity e = s.getEntity();
            if (tipped > 0) amount *= 1.75F;
            else if (e != null && e != this && !entityData.get(ASLEEP)) {          // the carapace: plated before and above
                float want = (float) (Mth.atan2(e.getZ() - getZ(), e.getX() - getX()) * Mth.RAD_TO_DEG) - 90F;
                float off = Math.abs(Mth.wrapDegrees(want - yBodyRot));
                boolean above = e.getY() > getY() + getBbHeight() * 0.8;
                if (above || off < 70) { amount *= 0.4F; sound(SoundEvents.AMETHYST_BLOCK_HIT, 2F, 0.6F); }
                else if (off < 115) amount *= 0.8F;
            }
        }
        boolean r = super.hurt(s, amount);
        if (r && !level().isClientSide && s.getEntity() != null) {
            if (entityData.get(ASLEEP)) wake();
            else if (waking <= 0 && tipped <= 0 && random.nextFloat() < 0.5F) s.getEntity().hurt(damageSources().thorns(this), 1.0F + random.nextFloat() * 4.0F);
        }
        return r;
    }

    @Override
    protected void combatTick(LivingEntity target) {
        if (entityData.get(ASLEEP)) {
            root(5);
            return;
        }
        if (waking > 0) {
            if (--waking == 0) sound(SoundEvents.GENERIC_EXPLODE, 1.5F);
            root(1);
            return;
        }
        if (tickCount % 10 == 0 && level().getFluidState(blockPosition()).isEmpty()) carve(3, 5, 3.0F);
        boolean far = target != null && distanceTo(target) > 16.0D && !isActing();
        setSprinting(far);
        if (far) addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20, 3, false, false));
        if (target != null && !hasRoared) {
            // the first time it sets on a target it stops to roar at it
            hasRoared = true;
            play("roar", 134);
            root(160);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 75, 3));
        }
        if (tipped > 0) tipped--;
        if (!isAggressive()) return;
        clock++;
        if (legacyClock()) switch (clock) {
            case 180 -> stomp();
            case 250 -> roar();
            case 340 -> pits();
            case 425 -> bash();
            case 500 -> {
                pit();
                clock = 0;
            }
            default -> {}
        }
    }

    private void wake() {
        entityData.set(ASLEEP, false);
        waking = 50;
        play("awaken", 40);
    }

    private LivingEntity near(double radius) {
        LivingEntity t = getTarget();
        return t != null && t.isAlive() && distanceTo(t) <= radius + getBbWidth() / 2 && !t.isBlocking() ? t : null;
    }

    /** attack2: 12 to the target within reach, 15 ticks in. */
    private void stomp() {
        play("attack2", 16);
        root(20);
        after(12, () -> sound(AnguirusReg.WALK.get(), 1.0F, 1.2F));
        after(15, () -> {
            LivingEntity t = near(4.0D);
            if (t != null) t.hurt(hit(), 12.0F);
            fx("blast", position()).send();
        });
    }

    /** Roars: weakness and slowness on the target. */
    private void roar() {
        play("roar", 134);
        root(160);
        after(15, () -> {
            LivingEntity t = getTarget();
            if (t == null) return;
            t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1));
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
        });
        after(28, () -> sound(AnguirusReg.ROAR.get(), 1.0F, 1.2F));
    }

    /** attack3: 15 to the target within reach, 22 ticks in. */
    private void bash() {
        play("attack3", 30);
        after(18, () -> sound(SoundEvents.GENERIC_EXPLODE, 1.0F, 1.2F));
        after(22, () -> {
            LivingEntity t = near(4.0D);
            if (t != null) t.hurt(hit(), 15.0F);
            fx("hit", ahead(3, 1, 0)).send();
        });
    }

    /** attack2 again: the ground opens under the target. */
    private void pit() {
        play("attack2", 31);
        root(20);
        after(12, () -> sound(AnguirusReg.WALK.get(), 1.0F, 1.2F));
        after(22, () -> {
            LivingEntity t = getTarget();
            if (t == null) return;
            level().playSound(null, t.blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 1.0F, 1.0F);
            fx("pit", t.position()).send();
            boolean own = distanceTo(t) - getBbWidth() * 0.5 < 3.5;      // opened against its own body: it takes its feet
            hole(t);
            if (own) tip();
        });
    }

    /** The tamed form's ability: everything within 20 falls into its own pit. */
    private void pits() {
        play("attack3", 30);
        root(30);
        after(10, () -> {
            sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.0F);
            for (LivingEntity t : foes(20.0D)) {
                after(5, () -> {
                    fx("pit", t.position()).send();
                    hole(t);
                });
            }
        });
    }

    /** The kaiju_hole template: 8 by 8, from 20 below the feet to 3 above. Answers to mobGriefing. */
    private void hole(LivingEntity t) {
        if (!level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        BlockPos o = BlockPos.containing(t.getX() - 4.0D, t.getY() - 20.0D, t.getZ() - 4.0D);
        for (BlockPos p : BlockPos.betweenClosed(o, o.offset(7, 23, 7))) {
            BlockState s = level().getBlockState(p);
            if (!s.isAir() && !s.is(BlockTags.WITHER_IMMUNE) && s.getBlock().getExplosionResistance() < 1200.0F) level().setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return entityData.get(ASLEEP) ? null : AnguirusReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return AnguirusReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return AnguirusReg.ROAR.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        playSound(AnguirusReg.WALK.get(), 0.15F, 1.0F);
    }

    // ---- GROID 0.206: its blows from the body (docs/beasts/KOTM.md "Round five") --------------------------------------------------------------

    /** attack2: a forefoot stamped down before it (tick 9). */
    private KotmStrike stompStrike() {
        return KotmStrike.of("attack2", 16, 9).band(-45, 45, 0, 6.5, -1, 4).live(2, false).damage(22).knock(1.0, 0.5, false).track(14, 0)
                .onContact(b -> { sound(AnguirusReg.WALK.get(), 1.5F, 1.0F); fx("blast", ahead(3, 0, 0)).scale(0.6).send(); });
    }

    /** attack3: its armoured head driven into what is before it (tick 22). */
    private KotmStrike bashStrike() {
        return KotmStrike.of("attack3", 30, 22).band(-30, 30, 0, 7, -1, 5).live(2, false).damage(28).knock(2.2, 0.5, false).track(10, 0).step(0.4, 16, 5)
                .onContact(b -> sound(SoundEvents.GENERIC_EXPLODE, 1.0F, 1.2F));
    }

    /** At its back: the spines; in under it: it heaves its spined shell up and round (k_stomp lands at 14). */
    @Override
    protected void answerHug(LivingEntity t, boolean behind) {
        if (behind) {
            backSpines();
            return;
        }
        strike(t, KotmStrike.of("k_stomp", 26, 13).band(-180, 180, 0, 6, -1, 5).live(2, false).damage(24).knock(1.8, 0.7, false).track(0, 0).impact("blast", 0.8F)
                .onContact(b -> sound(SoundEvents.GENERIC_EXPLODE, 1.5F, 1.0F)));
    }

    /** Tectonic Heave: fault lines run out ahead then to both sides, and the ground tears open at its feet. (clip g_tectonic, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void tectonic(LivingEntity t) {
        faceNow(t);
        play("g_tectonic", 54);
        root(52);
        after(10, () -> { KotmSig.lane(this, 0, 24, 4, 2, 0, "tremor", 0.8F, 3, 28); });
        after(26, () -> { KotmSig.lane(this, 0.45, 22, 4, 2, 0, "tremor", 0.8F, 3, 28);KotmSig.lane(this, -0.45, 22, 4, 2, 0, "tremor", 0.8F, 3, 28); });
        after(45, () -> { KotmSig.slam(this, ahead(5, 0, 0), 9, 54, "tremor", 1.6F, 1.8, 1.0); });
    }

    /** Spine Storm: it bristles, then its spines go up in a ring round it, wide and then close. (clip g_spinestorm, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void spinestorm(LivingEntity t) {
        faceNow(t);
        play("g_spinestorm", 40);
        root(38);
        after(24, () -> { KotmSig.ring(this, 10, 8, 0, 1, "spine_burst", 1.0F, 3, 26); });
        after(33, () -> { KotmSig.ring(this, 6, 4, 0, 1, "spine_burst", 1.0F, 3, 30); });
    }
}
