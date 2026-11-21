package com.groid.cinematics.added.kotm.caligan;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.KotmSig;
import com.groid.cinematics.added.kotm.KotmStrike;
import com.groid.cinematics.added.kotm.fx.FxPalette;
import com.groid.cinematics.added.kotm.fx.KotmFx;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Caligan (King Of The Mobsters, Caligan Beta Update, by kodyd): a twelve block saw-armed kaiju. In the original it answered every blow it took by counting down to one of
 * its moves (two claws, a double claw, the saw, the flying saw, the twister; its lazer and shotgun are gone, 0.206); here the brain picks them, each on its animation's own tick and with the original's
 * damage. It wakes from the mummy (the original's rise) and plates itself twice (the original's green and dark blue Caligans) as its health goes. Not ported: taming, sitting, the
 * saw drop, the item menus, the Caligan Green and Dark Blue as separate entities.
 */
public class CaliganEntity extends KotmBeast {
    // GROID: its own colours for its effects (vfx/kotm/caligan/, tools/gen_kotm_vfx.py)
    @Override
    public int vfxTint() { return 0xFF7A2A; }

    @Override
    public int vfxTint2() { return 0xF2E6C8; }

    /** The original's mummy rise takes 72 ticks. */
    private static final int RISE = 72;

    private int plates;
    private int sawing;

    public CaliganEntity(EntityType<? extends CaliganEntity> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.setMaxUpStep(7.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.25D).add(Attributes.MAX_HEALTH, 1050.0D).add(Attributes.ARMOR, 10.0D).add(Attributes.ATTACK_DAMAGE, 26.0D)
                .add(Attributes.FOLLOW_RANGE, 112.0D).add(Attributes.KNOCKBACK_RESISTANCE, 5.0D).add(Attributes.ATTACK_KNOCKBACK, 6.0D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("sawstorm", () -> { LivingEntity t = getTarget(); if (t != null) sawstorm(t); });
        moves.put("scrapnel", () -> { LivingEntity t = getTarget(); if (t != null) scrapnel(t); });
        moves.put("roar", this::roar);
        moves.put("plate", this::plate);
    }

    /**
     * GROID 0.206 (docs/beasts/KOTM.md "Round five"): the saw. Every blow lands on its pose's own contact frame (the originals' were off by up to
     * ten ticks): a claw into a slash, the double slash (13 and 48), the saw ground into what is before it, a lunge behind the spinning saw, the
     * twister, the leap that brings the saw down on a marked spot. Its saw is thrown (a modelled disc, flat, out and back like a boomerang, biting
     * whatever it crosses both ways; a wall stops it and it sticks there a while). The head cannon's bolts, the shotgun's pellets and the roar's
     * shockwave are gone.
     */
    @Override
    protected void registerAttacks(List<Attack> a) {
        a.add(combo("quake", "g_quake", 0, 14, 7, 220, new double[] {0.5, 1.28, 2.06}, "saw_burst", true, 1.0F, KotmBeast.CROWD | KotmBeast.PUNISH));
        a.add(combo("sawblender", "g_sawblender", 0, 11, 6, 200, new double[] {0.5, 1.28, 2.06, 3.14}, null, false, 0.9F, KotmBeast.CROWD));
        a.add(breath("arc_cutter", 14, 60, 7, 240, 30, 50, 1.2F, 2.2F, 3.0F));
        a.add(Attack.ranged("sawstorm", 3, 14, 4, 300, 48, this::sawstorm).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("scrapnel", 3, 12, 3, 300, 36, this::scrapnel).tag(KotmBeast.CROWD));
        a.add(blow("claw", 6, 20, clawStrike()).when(t -> Math.abs(bearing(t)) < 70).then("slash"));
        a.add(blow("slash", 5, 30, slashStrike()).when(t -> Math.abs(bearing(t)) < 60));
        a.add(Attack.melee("double_slash", 8.5, 4, 80, 60, this::doubleSlash).when(t -> Math.abs(bearing(t)) < 60));
        a.add(Attack.melee("buzz_saw", 7, 3, 160, 80, this::buzzSaw).when(t -> Math.abs(bearing(t)) < 40).tag(KotmBeast.PUNISH));
        a.add(blow("saw_lunge", 5, 70, sawLunge()).when(t -> Math.abs(bearing(t)) < 40 && !sawOut).tag(KotmBeast.GAP | KotmBeast.PUNISH));
        a.add(Attack.melee("twister", 9, 3, 200, 82, this::twister).tag(KotmBeast.CROWD));
        a.add(Attack.ranged("saw_throw", 6, 30, 6, 120, 28, this::sawThrow).when(t -> !sawOut).tag(KotmBeast.ANTI_AIR | KotmBeast.GAP));
        a.add(Attack.ranged("flying_saw", 6, 40, 4, 220, 100, this::flyingSaw).when(t -> !sawOut).tag(KotmBeast.GAP));
        a.add(Attack.ranged("saw_frenzy", 0, 30, 6, 360, 60, t -> { sawThrow(t); after(30, () -> { LivingEntity tt = getTarget(); if (tt != null && tt.isAlive()) twister(tt); }); }).when(t -> !sawOut).rage());
    }

    @Override
    protected double engageReach() {
        return 2.0;
    }

    /** attack: the right claw raked across from its right (its contact frame, tick 20). */
    private KotmStrike clawStrike() {
        return KotmStrike.of("attack", 30, 19).band(45, -30, 0, 8.2, -1, 11).live(3, true).damage(24).knock(0.9, 0.3, true).track(10, 0).step(0.25, 12, 4)
                .onContact(b -> sound(SoundEvents.PLAYER_ATTACK_STRONG, 2F, 0.5F));
    }

    /** attack2: the slash straight down its front (tick 13). */
    private KotmStrike slashStrike() {
        return KotmStrike.of("attack2", 30, 13).band(-38, 38, 0, 8.6, -1, 11).live(2, false).damage(30).knock(1.2, 0.4, false).track(12, 0).step(0.3, 7, 4)
                .onContact(b -> sound(SoundEvents.PLAYER_ATTACK_STRONG, 2F, 0.6F));
    }

    /** attack3: two slashes, one from each side (its pose's two cuts, 13 and 48). */
    private void doubleSlash(LivingEntity t) {
        strike(t, KotmStrike.of("attack3", 60, 13).band(45, -20, 0, 8.6, -1, 11).live(3, true).damage(26).knock(0.9, 0.35, true).track(12, 0)
                .onContact(b -> sound(SoundEvents.PLAYER_ATTACK_STRONG, 2F, 0.5F)));
        strike(t, KotmStrike.of(null, 60, 48).band(-45, 20, 0, 8.6, -1, 11).live(3, true).damage(30).knock(1.3, 0.4, true).track(8, 0)
                .onContact(b -> sound(SoundEvents.PLAYER_ATTACK_STRONG, 2F, 0.6F)));
    }

    /** The saw out in front (buzz-saw): ground into whoever stands before it, a bite every five ticks from 20 to 70; it chews the ground. */
    private void buzzSaw(LivingEntity t) {
        fxOn("saw", 2, 5, 0).send();
        play("buzz-saw", 80);
        root(76);
        sawing = 76;
        sound(CaliganReg.SAW.get(), 3F, 1F);
        for (int k = 20; k <= 70; k += 5)
            strike(t, KotmStrike.of(null, 1, k).band(-35, 35, 0, 8, -1, 7).live(1, false).damage(6).pierce().knock(0.3, 0.1, false).track(3, 0)
                    .onContact(b -> { fx("hit", ahead(5.5, 3, 0)).send(); sound(SoundEvents.GRINDSTONE_USE, 3F, 0.7F); }));
        after(76, () -> sawing = 0);
    }

    /** k_sawlunge: it sinks back with the saw spun up, then throws itself forward behind it (four blocks) and bites at tick 13. */
    private KotmStrike sawLunge() {
        return KotmStrike.of("k_sawlunge", 28, 13).band(-30, 30, 0, 8, -1, 7).live(4, false).damage(34).pierce().knock(1.6, 0.4, false).track(12, 0).step(0.7, 8, 6)
                .impact("hit", 0.6F).onContact(b -> { sound(CaliganReg.SAW.get(), 4F, 1.3F); KotmFx.crater(server(), ahead(6, 0, 0), 1.4, 4); });
    }

    /** Under it or behind it: the waist saw and tail swung round low in a full turn (k_sawsweep: it passes its back at 10). */
    @Override
    protected void answerHug(LivingEntity t, boolean behind) {
        strike(t, KotmStrike.of("k_sawsweep", 24, 7).band(-180, 180, 0, 8, -1, 3.5).live(6, false).damage(28).pierce().knock(1.8, 0.5, true).track(0, 0)
                .onContact(b -> sound(CaliganReg.SAW.get(), 4F, 1.1F)));
    }

    private boolean sawOut;

    /**
     * The saw thrown (k_sawthrow: it leaves the hand at 12): a modelled disc flung flat at where the quarry will be. It flies out eighteen blocks,
     * biting whatever it crosses (each once a third of a second), and comes back to its waist the same way; a wall stops it: it sticks there two
     * seconds, then tears free and comes home. Until it is back it has no saw for its lunge or another throw.
     */
    private void sawThrow(LivingEntity t) {
        faceNow(t);
        play("k_sawthrow", 28);
        root(22);
        sawOut = true;
        after(12, () -> {
            hideBone("saw", true);
            sound(CaliganReg.SAW.get(), 4F, 1.4F);
            Vec3 from = ahead(3, 5, 1.5), aim = lead(t, 8).add(0, 1, 0), dir = aim.subtract(from).normalize();
            double reach = Math.max(10, Math.min(20, from.distanceTo(aim) + 4));
            int[] st = {0, 0};               // 0 out, 1 stuck, 2 home; the tick it stuck
            Vec3[] at = {from};
            java.util.Map<Integer, Integer> bitten = new java.util.HashMap<>();
            KotmFx.prop(this, "caligan_saw", from, 1.6F, 200).anim("spin").fixedFacing(getYRot(), 0).end(p -> sawHome()).tick(p -> {
                int i = p.tickCount;
                if (st[0] == 0) {
                    Vec3 next = at[0].add(dir.scale(1.4));
                    var h = level().clip(new net.minecraft.world.level.ClipContext(at[0], next, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p));
                    if (h.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                        at[0] = h.getLocation();
                        st[0] = 1;
                        st[1] = i;
                        p.anim("stuck");
                        level().playSound(null, at[0].x, at[0].y, at[0].z, SoundEvents.ANVIL_PLACE, net.minecraft.sounds.SoundSource.HOSTILE, 2.5F, 1.5F);
                        fx("hit", at[0]).send();
                    } else at[0] = next;
                    if (at[0].distanceTo(from) >= reach) st[0] = 2;
                } else if (st[0] == 1) {
                    if (i - st[1] > 40) { st[0] = 2; p.anim("spin"); }
                } else {
                    Vec3 home = ahead(2, 4, 0), d = home.subtract(at[0]);
                    if (d.lengthSqr() < 4) { p.discard(); sawHome(); return; }
                    at[0] = at[0].add(d.normalize().scale(1.6));
                }
                p.setPos(at[0]);
                if (i % 5 == 0) level().playSound(null, at[0].x, at[0].y, at[0].z, SoundEvents.GRINDSTONE_USE, net.minecraft.sounds.SoundSource.HOSTILE, 2F, 1.6F);
                if (st[0] == 1) return;
                for (LivingEntity v : KotmFx.around(level(), this, at[0], 2.0)) {
                    if (bitten.getOrDefault(v.getId(), -99) > i - 7) continue;
                    bitten.put(v.getId(), i);
                    if (KotmFx.hit(this, v, dmg(18), true)) KotmFx.fling(v, at[0], 0.7, 0.3);
                }
            });
        });
    }

    private void sawHome() {
        if (!sawOut) return;
        sawOut = false;
        hideBone("saw", false);
        sound(SoundEvents.ANVIL_LAND, 2F, 1.5F);
    }

    @Override
    protected boolean brainFree() {
        return sawing <= 0;
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return age() < RISE || s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.CRAMMING) || s.is(DamageTypes.IN_WALL) || s.is(DamageTypes.DROWN);
    }

    /** The whole body spins with the saw out (twister, 40 at tick 35): a ring that flings everything near it away. */
    private void twister(LivingEntity t) {
        faceNow(t);
        play("twister", 82);
        root(82);
        KotmFx.ring(this, position(), 8.5, 44, FxPalette.ORANGE);
        // its pose spins hardest at 43-46: the saw comes round then, and twice more as it slows
        strike(t, KotmStrike.of(null, 1, 43).band(-180, 180, 0, 8.5, -1, 8).live(4, false).damage(44).pierce().knock(2.0, 0.55, true).track(0, 0)
                .onContact(b -> {
                    fx("twister", position()).send();
                    KotmFx.shake(server(), position(), 30, 1.0F, 14);
                    sound(SoundEvents.GENERIC_EXPLODE, 3F, 0.6F);
                }));
        for (int k = 52; k <= 64; k += 12)
            strike(t, KotmStrike.of(null, 1, k).band(-180, 180, 0, 7.5, -1, 7).live(2, false).damage(10).pierce().knock(0.9, 0.2, true).track(0, 0));
        sound(CaliganReg.SAW.get(), 3F, 0.8F);
    }

    /** The flying saw (flying-buzz-saw, 20 at tick 65): rises, comes down on the spot the target was marked on, and saws it through. */
    private void flyingSaw(LivingEntity t) {
        faceNow(t);
        Vec3 mark = t.position();
        play("flying-buzz-saw", 100);
        root(40);
        KotmFx.ring(this, mark, 6.5, 48, FxPalette.ORANGE);
        sound(CaliganReg.SAW.get(), 3F, 1.2F);
        after(36, () -> {
            Vec3 d = mark.subtract(position());
            double power = Math.min(2.4, d.horizontalDistance() / 14.0 + 0.4);
            Vec3 h = new Vec3(d.x, 0, d.z).normalize().scale(power);
            setDeltaMovement(h.x, 1.1, h.z);
            hasImpulse = true;
        });
        strike(t, KotmStrike.of(null, 1, 65).band(-180, 180, 0, 7, -1, 6).live(2, false).damage(34).pierce().knock(1.2, 0.5, false).track(0, 0)
                .onContact(b -> {
                    KotmFx.crater(server(), position(), 4, 14);
                    KotmFx.shake(server(), position(), 36, 1.3F, 16);
                    sound(SoundEvents.GENERIC_EXPLODE, 3F, 0.5F);
                }));
        for (int k = 85; k <= 95; k += 5)       // the saw driven into what it landed on: its pose's last stroke
            strike(t, KotmStrike.of(null, 1, k).band(-40, 40, 0, 8, -1, 6).live(1, false).damage(8).pierce().knock(0.3, 0.1, false).track(4, 0));
    }

    /** Its roar (no harm in it: a roar is not an attack). */
    private void roar() {
        play("roar", 60);
        root(50);
        sound(CaliganReg.ROAR.get(), 5F, 0.8F);
        KotmFx.shake(server(), position(), 40, 1.1F, 30);
        fx("enrage", position()).send();
    }

    /** The original's plating (the green, then the dark blue Caligan): a new skin and four more armour, with a roar and a dome while it settles. */
    private void plate() {
        plates++;
        setTexture(plates == 1 ? "fw_caligan" : "showa_caligan");
        var armor = getAttribute(Attributes.ARMOR);
        if (armor != null) armor.addPermanentModifier(new AttributeModifier(java.util.UUID.nameUUIDFromBytes(("kotm_caligan_plate" + plates).getBytes()), "kotm plating", 4.0, AttributeModifier.Operation.ADDITION));
        play("roar", 60);
        root(60);
        shield(50, 0F);
        sound(CaliganReg.ROAR.get(), 5F, 0.6F);
        sound(SoundEvents.ANVIL_PLACE, 4F, 0.5F);
        fx("enrage", position().add(0, 6, 0)).send();
    }

    @Override
    protected void combatTick(LivingEntity target) {
        if (sawing > 0) sawing--;
        if (age() == RISE) setTexture("caligan");
        if (age() > RISE) {
            if (plates == 0 && getHealth() < getMaxHealth() * 0.66F) plate();
            else if (plates == 1 && getHealth() < getMaxHealth() * 0.33F) plate();
        }
        if (target != null && tickCount % 8 == 0 && !isActing()) carve(3, 11, 2.5F);
    }

    @Override
    protected String defaultTexture() {
        return "mummified_caligan";
    }

    @Override
    protected String walkAnim() {
        return "walking";
    }

    @Override
    protected String birthAnim() {
        return "mummy-awake";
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
        return 50;
    }

    @Override
    protected String roarAnim() {
        return "roar";
    }

    @Override
    protected String meleeAnim() {
        return "attack";
    }

    @Override
    public FxPalette palette() {
        return FxPalette.ORANGE;
    }

    @Override
    protected double meleeReachSqr(LivingEntity target) {
        return 49.0D + target.getBbWidth();
    }

    @Override
    public SoundEvent getAmbientSound() {
        return CaliganReg.IDLE.get();
    }

    @Override
    public SoundEvent getHurtSound(DamageSource ds) {
        return SoundEvents.BLAZE_HURT;
    }

    @Override
    public SoundEvent getDeathSound() {
        return CaliganReg.DEAD.get();
    }

    @Override
    public void playStepSound(BlockPos pos, BlockState block) {
        playSound(CaliganReg.STEP.get(), 0.4F, 0.7F);
    }

    /** Sawstorm: a sweep of the saw, a line of cuts torn out ahead, and a last great blow. (clip g_sawstorm, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void sawstorm(LivingEntity t) {
        faceNow(t);
        play("g_sawstorm", 48);
        root(46);
        after(10, () -> { KotmSig.cone(this, 9, 80, 34, 1.4, 0.4, 0, "saw_arc", 4, 2); });
        after(26, () -> { KotmSig.lane(this, 0, 20, 3, 1, 0, "saw_burst", 1.0F, 2.4, 22); });
        after(41, () -> { KotmSig.slam(this, ahead(5, 0, 0), 6, 46, "saw_burst", 1.5F, 1.4, 0.9); });
    }

    /** Scrapnel: it throws shrapnel in a ring, then a wide sweep. (clip g_scrapnel, tools/kotm_clips.py; docs/beasts/KOTM_OVERHAUL.md) */
    private void scrapnel(LivingEntity t) {
        faceNow(t);
        play("g_scrapnel", 36);
        root(34);
        after(10, () -> { KotmSig.ring(this, 8, 6, 0, 1, "scrap_burst", 1.0F, 3, 26); });
        after(30, () -> { KotmSig.cone(this, 12, 100, 40, 2.0, 0.5, 0, "saw_arc", 4, 2); });
    }
}
