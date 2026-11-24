package com.groid.cinematics.added.kotm.titanoserpant;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.KotmSig;
import com.groid.cinematics.added.kotm.KotmStrike;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Titanoserpant (King Of The Mobsters, Caligan Beta Update, by kodyd): a clawed, tailed serpent. The wild one of the original answered the blows it took with a claw (15 at 34), the tail
 * whip (15 at 25), the spin (20 at 28) or the tail whip again; its sonar blast was the rider's key. The brain picks them now, each on its animation's own tick, and the sonar is its own. It
 * wakes the way the original's sleeping one did (awaken). The tamed forms' colours (blue, purple, green, orange, gray) are random skins here. Not ported: taming, riding, the armour set, the
 * absorb and defeated chain, the water forms, the sleeping and sitting.
 */
public class TitanoserpantEntity extends KotmBeast {
    // GROID: its own colours for its effects (vfx/kotm/titanoserpant/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0x3AF2B8; }

    @Override
    public int vfxTint2() { return 0x1A6BFF; }

    private static final String[] SKINS = {"titanoserpant", "titanoserpant", "titanoserpant_blue", "titanoserpant_purple", "titanoserpant_green", "titanoserpant_orange", "titanoserpant_gray"};
    /** awaken is 2.25 seconds. */
    private static final int RISE = 45;

    public TitanoserpantEntity(EntityType<? extends TitanoserpantEntity> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.setMaxUpStep(3.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.26D).add(Attributes.MAX_HEALTH, 1000.0D).add(Attributes.ARMOR, 8.0D).add(Attributes.ATTACK_DAMAGE, 22.0D)
                .add(Attributes.FOLLOW_RANGE, 96.0D).add(Attributes.KNOCKBACK_RESISTANCE, 3.0D).add(Attributes.ATTACK_KNOCKBACK, 4.0D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("constrict", () -> { LivingEntity t = getTarget(); if (t != null) constrict(t); });
        moves.put("whiplash", () -> { LivingEntity t = getTarget(); if (t != null) whiplash(t); });
        moves.put("undertow", () -> { LivingEntity t = getTarget(); if (t != null) undertow(t); });
        moves.put("tide_cage", () -> { LivingEntity t = getTarget(); if (t != null) tideCage(t); });
        moves.put("roar", this::roar);
    }

    /**
     * GROID 0.206 (docs/beasts/KOTM.md "Round five"): the serpent, all body. Its jaws are seven blocks before its middle (its old bite struck at
     * two and a half and missed whoever stood before its head): a quick bite, a striking lunge from a drawn-back neck, the claws; it coils round
     * what it catches and crushes it (hit it to break free); its thirty-block tail lashes round its flanks; it spins its whole length. The sonar and
     * the roar's shockwave are gone.
     */
    @Override
    protected boolean stomps() { return false; }

    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(combo("maul_combo", "g_maul", 0, 11, 6, 200, new double[] {0.5, 1.28, 2.06, 3.04}, "coil_burst", false, 1.0F, KotmBeast.PUNISH));
        a.add(combo("crush_coil", "g_crush_coil", 0, 10, 5, 260, new double[] {2.6}, null, false, 1.4F, KotmBeast.GUARD));
        a.add(breath("venom_jet", 14, 60, 7, 260, 30, 56, 1.5F, 2.0F, 2.4F));
        a.add(Attack.ranged("constrict", 4, 18, 4, 340, 76, this::constrict).tag(KotmBeast.PUNISH));
        a.add(Attack.ranged("whiplash", 3, 14, 4, 300, 52, this::whiplash).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("undertow", 4, 20, 5, 320, 52, this::undertow).tag(KotmBeast.CROWD | KotmBeast.PUNISH));
        a.add(Attack.ranged("tide_cage", 4, 22, 4, 400, 104, this::tideCage).tag(KotmBeast.CROWD | KotmBeast.PUNISH));
        a.add(blow("bite", 6, 16, biteStrike()).when(t -> Math.abs(bearing(t)) < 50).then("claw"));
        a.add(blow("claw", 4, 30, clawStrike()).when(t -> Math.abs(bearing(t)) < 60));
        a.add(blow("strike", 5, 50, lungeBite()).when(t -> Math.abs(bearing(t)) < 35).tag(KotmBeast.GAP));
        a.add(Attack.melee("coil", 8, 4, 160, 60, this::coil).when(t -> Math.abs(bearing(t)) < 50 && !holdingAny()).tag(KotmBeast.PUNISH));
        a.add(blow("tail_right", 5, 40, lash(1)).when(t -> bearing(t) > 60).tag(KotmBeast.CROWD));
        a.add(blow("tail_left", 5, 40, lash(-1)).when(t -> bearing(t) < -60).tag(KotmBeast.CROWD));
        a.add(blow("spin", 3, 100, spinStrike()).tag(KotmBeast.CROWD | KotmBeast.GUARD));
        a.add(Attack.ranged("strike_rush", 4, 30, 6, 240, 60, t -> { strike(t, lungeBite()); after(30, () -> { LivingEntity tt = getTarget(); if (tt != null && tt.isAlive()) strike(tt, lungeBite()); }); }).rage().tag(KotmBeast.GAP));
    }

    @Override
    protected double engageReach() {
        return 2.5;
    }

    /** bite: a quick snap of the jaws at the end of its neck (live 3 to 5). */
    private KotmStrike biteStrike() {
        return KotmStrike.of("bite", 14, 3).band(-30, 30, 0, 8.8, -1, 5).live(3, false).damage(16).knock(0.5, 0.2, false).track(20, 6)
                .onContact(b -> sound(SoundEvents.RAVAGER_ATTACK, 2F, 0.9F));
    }

    /** claw: both forelimbs raked down before it (its stroke at 19-21). */
    private KotmStrike clawStrike() {
        return KotmStrike.of("claw", 36, 19).band(40, -40, 0, 5.8, -1, 5).live(3, true).damage(24).knock(0.8, 0.3, true).track(10, 0)
                .onContact(b -> sound(SoundEvents.RAVAGER_ATTACK, 2F, 0.7F));
    }

    /** k_lungebite: the neck drawn back into an S (0.45 s), then the forebody thrown out and the jaws shut at full stretch (tick 12). */
    private KotmStrike lungeBite() {
        return KotmStrike.of("k_lungebite", 26, 12).band(-22, 22, 0, 11, -1, 5).live(2, false).damage(30).pierce().knock(1.0, 0.3, false).track(12, 0).step(0.55, 8, 5)
                .onContact(b -> sound(SoundEvents.EVOKER_FANGS_ATTACK, 3F, 0.7F));
    }

    /**
     * The coil (k_coil): it lunges low (tick 8 it has the quarry) and throws its length round it, then crushes it in slow heaves for two seconds, a
     * squeeze every half second; forty harm done to it makes it let go. At the end it uncoils and flings the quarry off.
     */
    private void coil(LivingEntity t) {
        faceNow(t);
        play("k_coil", 60);
        root(56);
        sound(SoundEvents.RAVAGER_ROAR, 2F, 1.4F);
        after(8, () -> {
            if (!t.isAlive() || distanceTo(t) - getBbWidth() * 0.5 > 7.5 || Math.abs(bearing(t)) > 60) return;
            KotmFx.hit(this, t, dmg(10), true);
            Vec3 at = ahead(5.5, 0.4, 1.2);
            grip(t, 44, k -> at.add(0, Math.sin(k * 0.35) * 0.15, 0), 40, held -> { if (t.isAlive()) KotmFx.fling(t, position(), held ? 2.0 : 1.0, 0.6); });
            for (int i = 0; i < 4; i++) after(10 + i * 10, () -> {
                if (!holding(t)) return;
                KotmFx.hit(this, t, dmg(9), true);
                t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 3, false, false));
                sound(SoundEvents.RAVAGER_STEP, 2F, 0.5F);
            });
        });
    }

    /** k_tlash_r / k_tlash_l: its tail, thirty blocks of it, cracked round one flank to behind (live 9 to 13). */
    private KotmStrike lash(int side) {
        return KotmStrike.of(side > 0 ? "k_tlash_r" : "k_tlash_l", 26, 9).band(side * 60F, side * 180F, 3, 26, -1, 5).live(5, true).damage(26).pierce()
                .knock(2.0, 0.6, true).track(0, 0).onContact(b -> { sound(SoundEvents.PLAYER_ATTACK_SWEEP, 4F, 0.5F); KotmFx.shake(server(), position(), 30, 0.8F, 8); });
    }

    /** spin: its whole length comes round at once (its pose spins hardest at 10-12): everything round it out to its tail goes flying. */
    private KotmStrike spinStrike() {
        return KotmStrike.of("spin", 34, 9).band(-180, 180, 0, 18, -1, 5).live(4, false).damage(30).pierce().knock(1.8, 0.5, true).track(0, 0)
                .impact("blast", 0.8F).onContact(b -> sound(SoundEvents.GENERIC_EXPLODE, 2F, 0.8F));
    }

    /** Behind it: the tail on that side. Under or beside it: the spin. */
    @Override
    protected void answerHug(LivingEntity t, boolean behind) {
        if (behind) strike(t, lash(bearing(t) > 0 ? 1 : -1));
        else strike(t, spinStrike());
    }

    /** The roar: the ground shakes and those near are slowed (a roar is not a blow: no harm in it). */
    private void roar() {
        play("roar", 66);
        root(60);
        sound(TitanoserpantReg.ROAR.get(), 5F);
        KotmFx.shake(server(), position(), 36, 1.0F, 30);
        after(14, () -> { for (LivingEntity v : KotmFx.around(level(), this, position(), 16)) v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1, false, false)); });
    }

    @Override
    protected void combatTick(LivingEntity target) {
        if (target != null && tickCount % 10 == 0 && !isActing()) carve(2, 5, 2.0F);
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return age() < RISE || s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.CRAMMING) || s.is(DamageTypes.IN_WALL) || s.is(DamageTypes.DROWN);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data, net.minecraft.nbt.CompoundTag tag) {
        setTexture(SKINS[random.nextInt(SKINS.length)]);
        return super.finalizeSpawn(world, difficulty, reason, data, tag);
    }

    @Override
    protected String defaultTexture() {
        return "titanoserpant";
    }

    @Override
    protected String walkAnim() {
        return "walk";
    }

    @Override
    public String ownLoop() {
        return isInWaterOrBubble() ? "swiming" : null;
    }

    @Override
    protected String loopAnim(boolean moving) {
        return isInWaterOrBubble() ? "swiming" : moving ? "walk" : "idle";
    }

    @Override
    protected String birthAnim() {
        return "awaken";
    }

    @Override
    protected int birthAnimTicks() {
        return RISE;
    }

    @Override
    protected String deathAnim() {
        return "dead";
    }

    @Override
    protected int deathTicks() {
        return 40;
    }

    @Override
    protected String roarAnim() {
        return "roar";
    }

    @Override
    protected String meleeAnim() {
        return "bite";
    }

    @Override
    public FxPalette palette() {
        return FxPalette.BLUE;
    }

    @Override
    protected double meleeReachSqr(LivingEntity target) {
        return 20.0D + target.getBbWidth();
    }

    @Override
    public SoundEvent getAmbientSound() {
        return TitanoserpantReg.IDLE.get();
    }

    @Override
    public SoundEvent getHurtSound(DamageSource ds) {
        return TitanoserpantReg.HURT.get();
    }

    @Override
    public SoundEvent getDeathSound() {
        return TitanoserpantReg.DEAD.get();
    }

    @Override
    public void playStepSound(BlockPos pos, BlockState block) {
        playSound(SoundEvents.RAVAGER_STEP, 0.4F, 0.8F);
    }

    /** Constrict: a strike, then it coils, drags everything in and crushes. (clip g_constrict, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void constrict(LivingEntity t) {
        faceNow(t);
        play("g_constrict", 76);
        root(74);
        after(10, () -> { KotmSig.slam(this, ahead(4, 0, 0), 4, 30, "coil_burst", 0.9F, 0.8, 0.6); });
        after(50, () -> { KotmSig.pull(this, 12, 0.5); });
        after(58, () -> { KotmSig.ring(this, 10, 3, 0, 1, "coil_burst", 0.9F, 3, 24); });
        after(69, () -> { KotmSig.slam(this, position(), 8, 50, "coil_burst", 1.6F, 1.4, 1.0); });
    }

    /** Whiplash: the tail cracks twice, then the claw drives down. (clip g_whiplash, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void whiplash(LivingEntity t) {
        faceNow(t);
        play("g_whiplash", 52);
        root(50);
        after(10, () -> { KotmSig.cone(this, 14, 40, 30, 1.6, 0.4, 0, "coil_burst", 5, 1); });
        after(26, () -> { KotmSig.cone(this, 14, 40, 34, 1.6, 0.4, 0, "coil_burst", 5, 1); });
        after(45, () -> { KotmSig.slam(this, ahead(5, 0, 0), 7, 46, "coil_burst", 1.5F, 1.4, 0.9); });
    }

    private float base() { return baseDamage(); }

    /**
     * Undertow (clip g_undertow, 2.6 s: head slams down at 1.0 s, heaves up at 1.55 s): a whirlpool opens under where the quarry stands at the slam, drags in and lifts
     * what it catches (a swarm of water droplets, KSwarm.water), then bursts as a geyser. The vortex lives 42 ticks; its swarm grinds for 11 then heaves, matching the clip.
     */
    private void undertow(LivingEntity t) {
        faceNow(t);
        play("g_undertow", 52);
        root(50);
        sound(SoundEvents.WARDEN_SONIC_CHARGE, 3F, 0.6F);
        after(20, () -> {
            Vec3 at = t.isAlive() ? t.position() : ahead(8, 0, 0);
            KotmFx.vortex(this, at, 4F, 9F, 0F, 42, base() * 0.5F, FxPalette.BLUE);
            KotmSig.slam(this, ahead(6, 0, 0), 5, 20, "coil_burst", 0.9F, 0.8, 0.6);
            KotmFx.shake(server(), at, 24, 0.5F, 14);
            level().playSound(null, at.x, at.y, at.z, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 0.6F);
        });
        after(31, () -> {
            Vec3 at = t.isAlive() ? t.position() : position();
            KotmSig.slam(this, at, 6, 36, "coil_burst", 1.5F, 1.8, 1.0);
            level().playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_SPLASH, net.minecraft.sounds.SoundSource.HOSTILE, 4F, 0.5F);
        });
    }

    // ---- Tide Cage (docs/beasts/CALAMITY_NEW_MOVES.md; clip g_tide_cage, 5.2 s, tools/titanoserpant_fk.py) -------------------------------------------------------

    /** The circle it slithers round (blocks from the cage's middle), the walls' ring, where they stop closing, how many walls, their size. */
    private static final double CAGE_PATH = 8.5, CAGE_WALL = 6.0, CAGE_SHUT = 2.6;
    private static final int CAGE_WALLS = 10;
    private static final float WALL_SCALE = 1.3F;
    /** Clip times in ticks: the slither 7-57, the walls close 66-82, the roar's peak (they crash) 82, the burst's length, the forefeet down 95. */
    private static final int SLITHER_FROM = 7, SLITHER_TO = 57, CLOSE_FROM = 66, CRASH = 82, BURST_TICKS = 14;

    /**
     * Tide Cage: it slithers a full circle round the quarry (the quarry on its left, head turned in), and as it passes each tenth of the ring a wall of water heaves up
     * out of the ground between it and the quarry (KotmPropEntity "tide_wall", drawn see-through). The ring holds whoever is inside: a wall throws them back in. Then it
     * gathers, rears and roars; the walls slide in on the middle and at the roar's peak crash down on it and burst in a geyser (KotmFx.vortex, the water swarm).
     */
    private void tideCage(LivingEntity t) {
        faceNow(t);
        play("g_tide_cage", 104);
        root(104);
        sound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, 4F, 0.5F);
        Vec3 mid = new Vec3(t.getX(), KotmFx.groundY(level(), t.getX(), t.getY(), t.getZ()), t.getZ());
        double start = Math.atan2(getZ() - mid.z, getX() - mid.x), from = Math.max(3.0, Math.hypot(getX() - mid.x, getZ() - mid.z));
        boolean[] raised = new boolean[CAGE_WALLS];
        for (int k = SLITHER_FROM; k <= SLITHER_TO; k++) {
            int tick = k;
            after(k, () -> {
                double u = (tick - SLITHER_FROM) / (double) (SLITHER_TO - SLITHER_FROM);
                double ang = start - u * Math.PI * 2 * 1.04;                    // a little past a full turn, so the last wall closes the ring
                double r = Mth.lerp(Math.min(1.0, u * 6), from, CAGE_PATH);     // it swings out (or in) onto its circle in the first steps
                Vec3 want = new Vec3(mid.x + Math.cos(ang) * r, getY(), mid.z + Math.sin(ang) * r);
                Vec3 v = want.subtract(position());
                setDeltaMovement(v.x, getDeltaMovement().y, v.z);
                hasImpulse = true;
                // heading along the circle with the middle on its left: facing f = (-c.z, c.x) for c toward the middle, so yaw = atan2(c.z, c.x)
                Vec3 c = new Vec3(mid.x - want.x, 0, mid.z - want.z).normalize();
                float yaw = (float) (Mth.atan2(c.z, c.x) * Mth.RAD_TO_DEG);
                setYRot(yaw);
                yBodyRot = yaw;
                yHeadRot = yaw;
                // a wall at each tenth of the ring it has passed, rising behind it
                double passed = (start - ang) / (Math.PI * 2);
                for (int w = 0; w < CAGE_WALLS; w++) {
                    if (raised[w] || passed < (w + 0.35) / CAGE_WALLS) continue;
                    raised[w] = true;
                    raiseWall(mid, start - (w + 0.5) / CAGE_WALLS * Math.PI * 2, tick);
                }
                if (tick % 6 == 0) sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2.5F, 0.55F);
            });
        }
        after(78, () -> sound(TitanoserpantReg.ROAR.get(), 6F));
        after(CRASH, () -> {
            double reach = CAGE_SHUT + 2.5;
            for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(mid, mid).inflate(reach, 4, reach), KotmFx.foe(this))) {
                if (Math.hypot(v.getX() - mid.x, v.getZ() - mid.z) > reach || !KotmFx.hit(this, v, dmg(base() * 2.2F), false)) continue;
                KotmFx.fling(v, mid.add(0, -1, 0), 0.4, 1.1);
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 2, false, false));
            }
            KotmFx.vortex(this, mid, 3.2F, 8F, 0F, 26, base() * 0.4F, FxPalette.BLUE);
            KotmFx.shake(server(), mid, 30, 0.7F, 16);
            level().playSound(null, mid.x, mid.y, mid.z, SoundEvents.GENERIC_SPLASH, net.minecraft.sounds.SoundSource.HOSTILE, 5F, 0.45F);
            level().playSound(null, mid.x, mid.y, mid.z, SoundEvents.GENERIC_EXPLODE, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.7F);
        });
        after(95, () -> KotmFx.shake(server(), position(), 24, 0.4F, 8));
    }

    /** One wall of the cage at angle {@code ang} round {@code mid}, made at clip tick {@code made}: it rises, surges, holds the ring, slides in from CLOSE_FROM and crashes at CRASH. */
    private void raiseWall(Vec3 mid, double ang, int made) {
        double x = mid.x + Math.cos(ang) * CAGE_WALL, z = mid.z + Math.sin(ang) * CAGE_WALL;
        double baseY = KotmFx.groundY(level(), x, mid.y + 2, z);
        float face = (float) (Mth.atan2(mid.x - x, mid.z - z) * Mth.RAD_TO_DEG);       // its face (the model's nose) toward the middle
        level().playSound(null, x, baseY, z, SoundEvents.GENERIC_SPLASH, net.minecraft.sounds.SoundSource.HOSTILE, 3F, 0.6F);
        KotmFx.prop(this, "tide_wall", new Vec3(x, baseY, z), WALL_SCALE, CRASH - made + BURST_TICKS).fixedFacing(face, 0).anim("!rise").tick(w -> {
            int k = made + w.tickCount;                                       // the clip tick now
            if (w.tickCount == 14) w.anim("surge");
            if (k == CRASH) w.anim("!burst");
            double r = k < CLOSE_FROM ? CAGE_WALL : Mth.lerp(Math.min(1.0, (k - CLOSE_FROM) / (double) (CRASH - CLOSE_FROM)), CAGE_WALL, CAGE_SHUT);
            w.setPos(mid.x + Math.cos(ang) * r, baseY, mid.z + Math.sin(ang) * r);
            if (k >= CRASH || w.tickCount < 6) return;
            // the ring holds: whoever inside comes up against a wall is thrown back in and slowed
            for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, w.getBoundingBox().inflate(4, 3, 4), KotmFx.foe(this))) {
                double d = Math.hypot(v.getX() - mid.x, v.getZ() - mid.z);
                double off = Math.abs(Mth.wrapDegrees((Math.atan2(v.getZ() - mid.z, v.getX() - mid.x) - ang) * Mth.RAD_TO_DEG));
                if (off > 200.0 / CAGE_WALLS || d < r - 1.6 || d > r + 1.2) continue;
                Vec3 back = new Vec3(mid.x - v.getX(), 0, mid.z - v.getZ()).normalize().scale(0.9);
                v.setDeltaMovement(back.x, 0.25, back.z);
                v.hurtMarked = true;
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1, false, false));
                if (v.invulnerableTime == 0) KotmFx.hit(this, v, dmg(base() * 0.25F), false);
            }
        });
    }
}
