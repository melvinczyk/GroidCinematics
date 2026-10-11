package com.groid.cinematics.geckolib.host;

import com.groid.cinematics.lore.helvar.RogueSummon;
import com.groid.cinematics.lore.helvar.army.SoulFx;
import com.groid.cinematics.lore.helvar.army.SoulRiders;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.UUID;

/**
 * The Soul Rider on foot: thrown from its mount, the knight fights on, huge and unhurried, with a great chained flail. A boss of its own
 * ({@link RiderBoss}); every move is shown before it lands and followed by an opening:
 * <ul>
 * <li><b>The whirl</b> ({@link #SWEEP_WIND}): a ring on the ground, then he goes round once with the chain at full stretch. <b>Jump it</b> or be
 * outside the ring. He is open after.</li>
 * <li><b>The overhead</b> ({@link #SMASH_WIND}): a cone marked ahead of him; the ball buries itself and the ground burns. Step aside; he is
 * open after.</li>
 * <li><b>The hook</b> ({@link #HOOK_WIND}): the flail thrown down a line; if it catches you it drags you in and the overhead follows at once.
 * It misses if you are off the line <i>or behind something</i>.</li>
 * <li><b>The grave wave</b>: he drives the flail into the ground and a line of soul-fire lances runs away from him down the ground he faces,
 * one after another (two lines when he is enraged). <b>Step off the line</b> or jump the one that reaches you.</li>
 * <li><b>The guard</b>: he plants himself behind the flail. Hit him from the front and he answers with a riposte; hit him from behind, or wait it out.</li>
 * <li><b>The harvest</b> ({@link RiderBoss}'s drink): he lifts off the ground and takes your soul; he is open while he does.</li>
 * <li><b>The gravefall</b> ({@link #LEAP_WIND}+{@link #LEAP_FLY}): he crouches and leaps; a ring marks where he will come down, on you. <b>Be out of
 * it, or in the air when he lands.</b></li>
 * <li><b>The shade step</b> ({@link #STEP_WIND}): he is gone, and a mark opens on the ground behind you; he comes out of it and cuts. <b>Leave the mark.</b></li>
 * <li><b>The backhand</b>: after the overhead, if you ran in to take the opening, the flail comes back across at once.</li>
 * <li><b>The maw</b>: the flail drives into the ground at your feet and a well drags you in and bursts. <b>The brand</b> and <b>the rain</b>
 * as the Rider rode them (see {@link RiderBoss}).</li>
 * <li><b>The roar</b> at half health: he enrages (faster, shorter openings, burning ground), and calls the dead; in his last stand he does it again.</li>
 * </ul>
 * Everything he lands is soul-tearing ({@link RiderBoss#rend}): a share of your maximum health as true damage, after your absorption is gone.
 * He pays out on death: scrolls and focuses of Summoner Scrolls, netherite, and what he drank is paid back.
 */
public class RiderKnight extends RiderBoss {
    @Override
    protected String paleName() {
        return "The Pale Knight";
    }

    public static final int SWEEP_WIND = 24, SMASH_WIND = 22, HOOK_WIND = 14, RIPOSTE_WIND = 7, ROAR_WIND = 14, GUARD_TICKS = 40, LEAP_WIND = 10, LEAP_FLY = 20, STEP_WIND = 16, STEP_CUT = 6;
    private static final UUID RAGE = UUID.fromString("5b2c9a64-6a0e-4a3b-9d6e-1c1e7f0a110a");
    private static final RawAnimation GUARD = loop("soul_rider_knight", "guard"), SIPHON = loop("soul_rider_knight", "siphon");
    private int sweepAt = -1, smashAt = -1, hookAt = -1, riposteAt = -1, roarAt = -1, guardEnd = -1;
    private int nextSweep = 30, nextSmash = 20, nextHook = 60, nextGuard = 100, nextWave = 90, hookPull;
    private int leapAt = -1, leapLand = -1, stepEmerge = -1, stepCut = -1, wellAt = -1;
    private int nextLeap = 160, nextShade = 220, nextWell = 240, nextBrand = 380, nextRain = 300, nextSpecial = 80;
    private Vec3 leapFrom = Vec3.ZERO, leapTo = Vec3.ZERO, stepTo = Vec3.ZERO;
    private boolean enraged, desperate, vanished;
    private LivingEntity hooked, riposteOn;
    private float aim;

    public RiderKnight(EntityType<? extends Monster> type, Level level) {
        super(type, level, "soul_rider_knight", Component.literal("Soul Rider, Unhorsed").withStyle(ChatFormatting.AQUA));
        setMaxUpStep(1.2F);
        xpReward = 700;
    }

    public static AttributeSupplier.Builder attributes() {
        return kept(850, 24, 12, 0.27).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 128).add(Attributes.ARMOR_TOUGHNESS, 6);
    }

    @Override
    protected float shroud() {
        return 0.5F;
    }

    @Override
    protected float poiseMax() {
        return 190F;
    }

    @Override
    protected int staggerTicks() {
        return 42;
    }

    @Override
    protected float openMult() {
        return 1.35F;
    }

    @Override
    protected float interruptAt() {
        return 100F;
    }

    @Override
    protected int drinkTicks() {
        return 50;
    }

    @Override
    protected void cancelMoves() {
        sweepAt = smashAt = hookAt = riposteAt = roarAt = guardEnd = leapAt = leapLand = stepEmerge = stepCut = wellAt = -1;
        if (vanished) {
            vanished = false;
            setInvisible(false);
        }
        hooked = null;
        hookPull = 0;
    }

    @Override
    protected String[] moves() {
        return new String[]{"sweep", "smash", "hook", "riposte", "roar", "stagger", "attack", "leap", "shade"};
    }

    @Nullable
    @Override
    protected RawAnimation holdLoop() {
        return switch (state()) {
            case S_CHANNEL -> SIPHON;
            case S_GUARD -> GUARD;
            default -> null;
        };
    }

    @Override
    protected int deathTicks() {
        return 62;
    }

    @Override
    protected boolean guarding() {
        return state() == S_GUARD;
    }

    /** Gone between the vanishing and the shade step's end: nothing touches what is not there. */
    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return vanished && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(source);
    }

    /** Hit from the front in his guard: the flail lashes back. */
    @Override
    protected void onGuarded(LivingEntity by) {
        if (riposteAt >= 0 || by == this) return;
        riposteAt = tickCount + RIPOSTE_WIND;
        riposteOn = by;
        guardEnd = tickCount;                                    // the guard is spent
        act("riposte");
        sound(SoundEvents.ANVIL_LAND, 1.8F, 1.6F);
        if (level() instanceof ServerLevel l) l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 2, getZ(), 24, 0.7, 0.8, 0.7, 0.2);
    }

    // ------------------------------------------------------------------ the fight

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || !tickBoss()) return;
        LivingEntity t = prey();
        if (t == null) return;
        int now = tickCount;
        if (channeling()) {
            tickChannel();
            if (!channeling()) afterRecovery(20);
            return;
        }
        if (!vanished && isInvisible() && !hasEffect(MobEffects.INVISIBILITY)) setInvisible(false);     // never left unseen by a reload
        if (leapLand >= 0) {
            tickLeap(t);
            return;
        }
        if (stepEmerge >= 0 || stepCut >= 0) {
            tickStep(t);
            return;
        }
        if (wellAt >= 0 && now >= wellAt) {
            wellAt = -1;
            sound(SoundEvents.ANVIL_LAND, 2.2F, 0.4F);
            well(t.position(), 5.0F, 46, 0.25F);
            if (enraged) well(t.position().add(t.getDeltaMovement().multiply(1, 0, 1).scale(20)), 4.2F, 58, 0.2F);
        }
        // the guard
        if (guardEnd >= 0) {
            turnTo(t, 6F);
            getNavigation().stop();
            if (now >= guardEnd) {
                guardEnd = -1;
                if (state() == S_GUARD) setState(S_IDLE);
                busyUntil = now + 6;
                nextGuard = now + (enraged ? 20 * 8 : 20 * 12);
            }
            return;
        }
        if (riposteAt >= 0) {
            if (now >= riposteAt) riposte();
            return;
        }
        // the hook, thrown and pulling
        if (hookAt >= 0) {
            turnTo(t, Math.max(1.5F, (hookAt - now) * 1.2F));
            if (now >= hookAt) hook(t);
            return;
        }
        if (hooked != null) {
            pullHooked();
            return;
        }
        if (sweepAt >= 0) {
            turnTo(t, Math.max(2F, (sweepAt - now) * 1.2F));
            if (now >= sweepAt) sweep();
            return;
        }
        if (smashAt >= 0) {
            turnTo(t, Math.max(1.5F, (smashAt - now) * 1.2F));
            if (now % 2 == 0) cone(false);
            if (now >= smashAt) smash();
            return;
        }
        if (roarAt >= 0) {
            if (now >= roarAt) roar();
            return;
        }
        if (busy()) {
            getNavigation().stop();
            getLookControl().setLookAt(t, 30F, 30F);
            return;
        }

        double d = distanceTo(t);
        boolean sight = hasLineOfSight(t);
        float cd = desperate ? 0.5F : enraged ? 0.6F : 0.9F;
        if (!enraged && getHealth() < getMaxHealth() * 0.5F) {
            enrage();
            return;
        }
        if (enraged && !desperate && getHealth() < getMaxHealth() * 0.2F) {          // his last stand
            desperate = true;
            roarAt = now + ROAR_WIND;
            play("roar", ROAR_WIND + 32);
            sound(SoundEvents.RAVAGER_ROAR, 3F, 0.3F);
            return;
        }
        if (d > 4 && d < 22 && sight && now >= nextSiphon && facing(t, 0.2) && !frenzyHeld()) {
            beginChannel(t);
            return;
        }
        if (d < 9 && now >= nextGuard && random.nextInt(4) == 0) {
            guardEnd = now + GUARD_TICKS;
            setState(S_GUARD);
            sound(SoundEvents.CHAIN_PLACE, 2F, 0.5F);
            sound(SoundEvents.IRON_GOLEM_REPAIR, 1.4F, 0.6F);
            return;
        }
        if (d < 7.4 && now >= nextSweep) {
            sweepAt = now + SWEEP_WIND;
            nextSweep = now + (int) (20 * 7 * cd) + random.nextInt(30);
            play("sweep", SWEEP_WIND + 24);
            SoulFx.decal(server(), position(), 7.4F, SWEEP_WIND);
            sound(SoundEvents.CHAIN_PLACE, 2F, 0.4F);
            return;
        }
        if (d < 6 && now >= nextSmash && facing(t, 0.7)) {
            smashAt = now + SMASH_WIND;
            nextSmash = now + (int) (20 * 5 * cd) + random.nextInt(30);
            play("smash", SMASH_WIND + 24);
            sound(SoundEvents.CHAIN_PLACE, 2F, 0.5F);
            return;
        }
        if (sight && now >= nextSpecial && d > 4) {
            float hp = getHealth() / getMaxHealth();
            if (d > 7 && d < 24 && now >= nextLeap) {                                   // the gravefall
                beginLeap(t);
                nextLeap = now + (int) (20 * 13 * cd) + random.nextInt(40);
                nextSpecial = now + 50;
                return;
            }
            if (d < 30 && now >= nextShade && hp < 0.92F) {                             // the shade step
                if (beginStep(t)) {
                    nextShade = now + (int) (20 * 15 * cd) + random.nextInt(40);
                    nextSpecial = now + 50;
                    return;
                }
                nextShade = now + 60;
            }
            if (d < 22 && now >= nextWell && hp < 0.85F) {                              // the maw
                play("smash", SMASH_WIND + 24);
                wellAt = now + SMASH_WIND - 4;
                sound(SoundEvents.CHAIN_PLACE, 2F, 0.5F);
                nextWell = now + (int) (20 * 18 * cd) + random.nextInt(40);
                nextSpecial = now + 50;
                return;
            }
            if (d < 32 && now >= nextBrand && hp < 0.8F && !branded()) {                // the brand
                play("hook", HOOK_WIND + 20);
                brand(t, 120);
                nextBrand = now + (int) (20 * 34 * cd);
                nextSpecial = now + 60;
                return;
            }
            if (enraged && d < 30 && now >= nextRain) {                                 // the rain
                play("roar", ROAR_WIND + 32);
                sound(SoundEvents.RAVAGER_ROAR, 2.4F, 0.7F);
                soulRain(t, desperate ? 18 : 12, desperate ? 13F : 10F);
                nextRain = now + (int) (20 * 19 * cd);
                nextSpecial = now + 50;
                return;
            }
        }
        if (d > 4 && d < 20 && sight && now >= nextWave && facing(t, 0.85)) {
            graveWave();
            nextWave = now + (int) (20 * 9 * cd) + random.nextInt(50);
            return;
        }
        if (d > 5.5 && d < 18 && sight && now >= nextHook && facing(t, 0.85)) {
            hookAt = now + HOOK_WIND;
            nextHook = now + (int) (20 * 9 * cd) + random.nextInt(60);
            play("hook", HOOK_WIND + 20);
            sound(SoundEvents.CHAIN_FALL, 2F, 0.5F);
            return;
        }
        chase(t, d > 14 ? 1.35 : 1.05, 60);
    }

    /** The grave wave: lances rise down the lane he faces, a pair of blocks apart, each a little after the last. */
    private void graveWave() {
        play("smash", 40);
        sound(SoundEvents.ANVIL_LAND, 2F, 0.4F);
        for (float turn : enraged ? new float[]{-22F, 22F} : new float[]{0F}) {
            Vec3 f = Vec3.directionFromRotation(0, getYRot() + turn);
            for (int i = 2; i <= 18; i += 2) lance(position().add(f.scale(i)), 14 + i, 0.09F);
        }
    }

    private boolean frenzyHeld() {
        return false;
    }

    private void afterRecovery(int ticks) {
        openUntil = tickCount + ticks;
    }

    // ------------------------------------------------------------------ the moves

    /** The whirl: the chain at full stretch all the way round. On the ground within the ring is struck; a jump clears it. */
    private void sweep() {
        sweepAt = -1;
        ServerLevel l = server();
        sound(SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.35F);
        sound(SoundEvents.CHAIN_BREAK, 2F, 0.5F);
        for (int i = 0; i < 52; i++) {
            double a = Math.PI * 2 * i / 52;
            l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX() + Math.cos(a) * 7.0, getY() + 0.5, getZ() + Math.sin(a) * 7.0, 1, 0, 0.05, 0, 0.03);
            if (i % 4 == 0) l.sendParticles(ParticleTypes.SWEEP_ATTACK, getX() + Math.cos(a) * 6.2, getY() + 1.0, getZ() + Math.sin(a) * 6.2, 1, 0, 0, 0, 0);
        }
        for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(8, 3, 8), v -> v != this && !isAlliedTo(v) && v.isAlive())) {
            Vec3 to = v.position().subtract(position());
            if (to.multiply(1, 0, 1).length() > 7.6) continue;
            if (v.getY() - getY() > 0.8 && !v.onGround()) continue;
            rend(v, 0.22F, true);
            v.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
            Vec3 out = to.multiply(1, 0, 1).normalize();
            v.push(out.x * 1.3, 0.5, out.z * 1.3);
            v.hurtMarked = true;
        }
        if (enraged) com.groid.cinematics.geckolib.host.Telegraphs.fire(l, this, position(), 3.4, 20 * 5);
        afterRecovery(24);
    }

    /** The overhead: a cone marked ahead, the ball buries itself, soul fire is left burning. */
    private void smash() {
        smashAt = -1;
        ServerLevel l = server();
        Vec3 f = Vec3.directionFromRotation(0, getYRot());
        Vec3 at = position().add(f.scale(3.4));
        sound(SoundEvents.GENERIC_EXPLODE, 2.2F, 0.5F);
        sound(SoundEvents.ANVIL_LAND, 2F, 0.4F);
        l.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.3, at.z, 3, 0.8, 0.2, 0.8, 0);
        l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y + 0.2, at.z, 40, 1.4, 0.1, 1.4, 0.2);
        cone(true);
        for (LivingEntity v : inArc(6.0, 42, getYRot())) {
            rend(v, 0.26F, true);
            v.push(f.x * 0.8, 0.7, f.z * 0.8);
            v.hurtMarked = true;
        }
        com.groid.cinematics.geckolib.host.Telegraphs.fire(l, this, at, 2.6, 20 * 4);
        afterRecovery(24);
        LivingEntity greedy = getTarget();                       // you ran in to take the opening: the flail comes back across at once
        if (greedy != null && greedy.isAlive() && distanceTo(greedy) < 4.8F && random.nextFloat() < (enraged ? 0.8F : 0.5F)) {
            riposteOn = greedy;
            riposteAt = tickCount + RIPOSTE_WIND + 3;
            act("riposte");
            busyUntil = tickCount + 20;
            sound(SoundEvents.CHAIN_BREAK, 2F, 0.5F);
        }
    }

    /** The overhead's cone, drawn on the ground while he raises the flail (full = the strike). */
    private void cone(boolean full) {
        for (int i = 0; i <= 12; i++) {
            double a = Math.toRadians(getYRot() + (-42 + 84 * (i / 12.0)));
            for (double r : full ? new double[]{2.5, 4.5, 6.0} : new double[]{6.0}) {
                Vec3 p = position().add(-Math.sin(a) * r, 0.25, Math.cos(a) * r);
                server().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 1, 0, 0.02, 0, 0);
            }
        }
    }

    /** The hook: thrown down a line; it catches only what is on the line with nothing between. */
    private void hook(LivingEntity t) {
        hookAt = -1;
        ServerLevel l = server();
        Vec3 f = Vec3.directionFromRotation(0, getYRot());
        Vec3 to = t.position().subtract(position()).multiply(1, 0, 1);
        double along = to.dot(f);
        boolean caught = along > 0 && along < 19 && to.subtract(f.scale(along)).length() < 1.5 && hasLineOfSight(t);
        for (int i = 1; i < (caught ? (int) along : 16); i += 1)
            l.sendParticles(ParticleTypes.CRIT, getX() + f.x * i, getY() + 1.4, getZ() + f.z * i, 1, 0.05, 0.05, 0.05, 0);
        sound(SoundEvents.CHAIN_BREAK, 2F, 0.6F);
        if (!caught) {
            sound(SoundEvents.CHAIN_FALL, 2F, 0.4F);
            afterRecovery(30);                                  // a miss: you are owed the opening
            return;
        }
        hooked = t;
        hookPull = 0;
        rend(t, 0.08F, false);
        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1));
        SoulFx.stream(l, this, t, 14);
        sound(SoundEvents.ANVIL_LAND, 1.8F, 1.5F);
    }

    private void pullHooked() {
        LivingEntity t = hooked;
        hookPull++;
        if (t == null || !t.isAlive() || distanceTo(t) < 2.8 || hookPull > 16) {
            hooked = null;
            if (t != null && t.isAlive() && distanceTo(t) < 6 && getTarget() != null) {      // and the overhead follows at once
                smashAt = tickCount + SMASH_WIND - 6;
                play("smash", SMASH_WIND + 18);
            } else afterRecovery(20);
            return;
        }
        Vec3 pull = position().subtract(t.position()).multiply(1, 0, 1).normalize().scale(0.6);
        t.setDeltaMovement(pull.x, Math.max(0, t.getDeltaMovement().y), pull.z);
        t.hurtMarked = true;
        turnTo(t, 20F);
    }

    /** Parried: the flail lashes back at whoever struck it. */
    private void riposte() {
        riposteAt = -1;
        LivingEntity by = riposteOn;
        riposteOn = null;
        if (state() == S_GUARD) setState(S_IDLE);
        sound(SoundEvents.PLAYER_ATTACK_CRIT, 2F, 0.5F);
        if (by == null || !by.isAlive() || distanceTo(by) > 8) return;
        rend(by, 0.16F, true);
        by.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
        Vec3 out = by.position().subtract(position()).multiply(1, 0, 1).normalize();
        by.push(out.x * 1.2, 0.5, out.z * 1.2);
        by.hurtMarked = true;
        busyUntil = tickCount + 14;
        afterRecovery(14);
    }

    private void enrage() {
        enraged = true;
        roarAt = tickCount + ROAR_WIND;
        play("roar", ROAR_WIND + 32);
        sound(SoundEvents.RAVAGER_ROAR, 3F, 0.4F);
        var speed = getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(RAGE) == null) speed.addPermanentModifier(new AttributeModifier(RAGE, "rider_rage", 0.25, AttributeModifier.Operation.MULTIPLY_BASE));
    }

    private void roar() {
        roarAt = -1;
        ServerLevel l = server();
        l.sendParticles(ParticleTypes.SONIC_BOOM, getX(), getY() + 2.5, getZ(), 1, 0, 0, 0, 0);
        l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.3, getZ(), 80, 4, 0.1, 4, 0.2);
        sound(SoundEvents.ENDER_DRAGON_GROWL, 3F, 0.45F);
        for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(9, 3, 9), v -> v != this && !isAlliedTo(v) && v.isAlive())) {
            Vec3 out = v.position().subtract(position()).multiply(1, 0, 1).normalize();
            v.push(out.x * 1.5, 0.5, out.z * 1.5);
            v.hurtMarked = true;
        }
        summonShades(3, 6);
        com.groid.cinematics.geckolib.host.Telegraphs.fire(l, this, position(), 3.0, 20 * 6);
    }

    // ------------------------------------------------------------------ the gravefall

    /** The floor under (or at) {@code at}: the first solid block downward within ten, else {@code at}. */
    private Vec3 floorAt(Vec3 at) {
        BlockPos b = BlockPos.containing(at);
        for (int i = 0; i < 10; i++) {
            BlockPos c = b.below(i);
            if (!level().getBlockState(c).getCollisionShape(level(), c).isEmpty()) return new Vec3(at.x, c.getY() + 1, at.z);
        }
        return at;
    }

    /** He crouches, then leaps; the ring on the ground is where he will land (on you, as you stood). */
    private void beginLeap(LivingEntity t) {
        leapFrom = position();
        leapTo = floorAt(t.position());
        leapAt = tickCount + LEAP_WIND;
        leapLand = leapAt + LEAP_FLY;
        play("leap", LEAP_WIND + LEAP_FLY + 30);
        SoulFx.decal(server(), leapTo, 5.8F, LEAP_WIND + LEAP_FLY);
        sound(SoundEvents.CHAIN_PLACE, 2F, 0.4F);
        sound(SoundEvents.IRON_GOLEM_REPAIR, 1.6F, 0.5F);
    }

    private void tickLeap(LivingEntity t) {
        int now = tickCount;
        getNavigation().stop();
        if (now < leapAt) {
            turnTo(t, 18F);
            setDeltaMovement(0, Math.min(0, getDeltaMovement().y), 0);
            return;
        }
        double u = (now - leapAt) / (double) LEAP_FLY;
        if (u >= 1) {
            land();
            return;
        }
        Vec3 p = leapFrom.lerp(leapTo, u);
        double y = p.y + 7.0 * 4 * u * (1 - u);
        if (!level().noCollision(this, getBoundingBox().move(p.x - getX(), y - getY(), p.z - getZ()))) y = Math.max(p.y, getY() - 0.4);
        setPos(p.x, y, p.z);
        setDeltaMovement(Vec3.ZERO);
        fallDistance = 0;
        float yaw = yawTo(leapTo);
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
        if (now % 2 == 0) server().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.3, getZ(), 5, 0.5, 0.2, 0.5, 0.04);
        if (now == leapAt) sound(SoundEvents.RAVAGER_ROAR, 2.4F, 0.5F);
    }

    /** He comes down: whoever is on the ground within the ring is torn, whoever was in the air is not. */
    private void land() {
        leapLand = leapAt = -1;
        ServerLevel l = server();
        setPos(leapTo.x, leapTo.y, leapTo.z);
        for (int up = 0; up < 3 && !l.noCollision(this); up++) setPos(getX(), getY() + 1, getZ());
        sound(SoundEvents.GENERIC_EXPLODE, 3F, 0.5F);
        sound(SoundEvents.ANVIL_LAND, 2.4F, 0.4F);
        l.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.4, getZ(), 4, 1.4, 0.2, 1.4, 0);
        for (int i = 0; i < 56; i++) {
            double a = Math.PI * 2 * i / 56;
            l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX() + Math.cos(a) * 5.6, getY() + 0.3, getZ() + Math.sin(a) * 5.6, 1, 0, 0.1, 0, 0.05);
        }
        for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(7, 3, 7), v -> v != this && !isAlliedTo(v) && v.isAlive())) {
            Vec3 to = v.position().subtract(position()).multiply(1, 0, 1);
            if (to.length() > 5.8) continue;
            if (v.getY() - getY() > 0.8 && !v.onGround()) {
                l.sendParticles(ParticleTypes.CRIT, v.getX(), v.getY(), v.getZ(), 8, 0.3, 0.1, 0.3, 0.1);
                continue;
            }
            rend(v, 0.25F, true);
            Vec3 out = to.length() < 0.3 ? Vec3.ZERO : to.normalize();
            v.push(out.x * 1.3, 0.6, out.z * 1.3);
            v.hurtMarked = true;
        }
        Telegraphs.fire(l, this, position(), 3.2, 20 * 5);
        busyUntil = tickCount + 18;
        afterRecovery(34);
    }

    // ------------------------------------------------------------------ the shade step

    /** He is gone, and a mark opens on the ground behind you. False if there was no ground to open it on. */
    private boolean beginStep(LivingEntity t) {
        Vec3 look = Vec3.directionFromRotation(0, t.getYRot());
        for (int tries = 0; tries < 6; tries++) {
            Vec3 at = floorAt(t.position().subtract(look.scale(3.4)).add(tries == 0 ? Vec3.ZERO : look.yRot((float) (tries * 1.05)).scale(1.2)));
            if (Math.abs(at.y - t.getY()) > 3) continue;
            var box = getBoundingBox().move(at.x - getX(), at.y - getY(), at.z - getZ());
            if (!level().noCollision(this, box)) continue;
            stepTo = at;
            ServerLevel l = server();
            l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1.5, getZ(), 70, 0.7, 1.5, 0.7, 0.1);
            l.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1.5, getZ(), 30, 0.7, 1.5, 0.7, 0.15);
            sound(SoundEvents.WARDEN_SONIC_BOOM, 1.2F, 0.6F);
            SoulFx.decal(l, stepTo, 3.0F, STEP_WIND);
            vanished = true;
            setInvisible(true);
            getNavigation().stop();
            stepEmerge = tickCount + STEP_WIND;
            busyUntil = stepEmerge + STEP_CUT + 20;
            return true;
        }
        return false;
    }

    private void tickStep(LivingEntity t) {
        int now = tickCount;
        getNavigation().stop();
        setDeltaMovement(0, Math.min(0, getDeltaMovement().y), 0);
        ServerLevel l = server();
        if (stepEmerge >= 0) {
            if (now % 3 == 0) l.sendParticles(ParticleTypes.SOUL, stepTo.x, stepTo.y + 0.2, stepTo.z, 3, 0.8, 0.1, 0.8, 0.02);
            if (now < stepEmerge) return;
            stepEmerge = -1;
            moveTo(stepTo.x, stepTo.y, stepTo.z, yawTo(t.position()), 0);
            vanished = false;
            setInvisible(false);
            l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1.5, getZ(), 70, 0.7, 1.5, 0.7, 0.1);
            sound(SoundEvents.WARDEN_EMERGE, 1.6F, 0.7F);
            sound(SoundEvents.CHAIN_BREAK, 2F, 0.6F);
            act("shade");
            stepCut = now + STEP_CUT;
            return;
        }
        turnTo(t, 40F);
        if (now < stepCut) return;
        stepCut = -1;
        sound(SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.4F);
        sound(SoundEvents.PLAYER_ATTACK_CRIT, 2F, 0.5F);
        Vec3 f = Vec3.directionFromRotation(0, getYRot());
        for (int i = -4; i <= 4; i++) {
            double a = Math.toRadians(getYRot() + i * 16);
            l.sendParticles(ParticleTypes.SWEEP_ATTACK, getX() - Math.sin(a) * 3.0, getY() + 1.2, getZ() + Math.cos(a) * 3.0, 1, 0, 0, 0, 0);
        }
        for (LivingEntity v : inArc(4.8, 75, getYRot())) {
            rend(v, 0.24F, true);
            v.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
            v.push(f.x * 1.3, 0.5, f.z * 1.3);
            v.hurtMarked = true;
        }
        busyUntil = now + 16;
        afterRecovery(30);
    }

    // ------------------------------------------------------------------ his end

    @Override
    public void die(DamageSource src) {
        super.die(src);
        if (level() instanceof ServerLevel l) {
            SoulRiders.forgive(l.getServer());
            for (ServerPlayer p : l.players()) if (p.distanceToSqr(this) < 120 * 120)
                p.displayClientMessage(Component.literal("The Rider falls.").withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC), true);
        }
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource src, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(src, looting, recentlyHit);
        if (!(level() instanceof ServerLevel l) || !(src.getEntity() instanceof ServerPlayer)) return;
        for (ItemStack s : RogueSummon.bounty(random, 3, 3, 1F)) l.addFreshEntity(new ItemEntity(l, getX(), getY() + 0.5, getZ(), s));
        l.addFreshEntity(new ItemEntity(l, getX(), getY() + 0.5, getZ(), new ItemStack(Items.NETHERITE_INGOT, 2)));
        l.addFreshEntity(new ItemEntity(l, getX(), getY() + 0.5, getZ(), new ItemStack(Items.NETHERITE_SCRAP, 4)));
    }

    // ------------------------------------------------------------------ body

    @Override
    protected void clientFx() {
        if (isDeadOrDying()) return;
        if (random.nextInt(3) == 0) level().addParticle(ParticleTypes.SOUL, getRandomX(0.8), getY() + getBbHeight() * (0.1 + random.nextDouble() * 0.8), getRandomZ(0.8), 0, 0.04, 0);
        if (random.nextInt(5) == 0) level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getRandomX(0.6), getY() + getBbHeight() * 0.95, getRandomZ(0.6), 0, 0.02, 0);
        if (state() == S_CHANNEL) for (int i = 0; i < 3; i++)
            level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getRandomX(1.2), getY() + getBbHeight() * 0.8, getRandomZ(1.2), 0, 0.09, 0);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.NETHERITE_BLOCK_STEP, 1.2F, 0.5F);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return SoundEvents.WITHER_SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.35F;
    }
}
