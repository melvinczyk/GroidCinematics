package com.groid.cinematics.geckolib.host;

import com.groid.cinematics.lore.helvar.army.HostSfx;
import com.groid.cinematics.lore.helvar.army.Land;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * The Soul Rider, mounted: one of Helvar's top knights on a nightmare of black bone twice a horse's height, under a cloak that pours
 * to the ground. It hunts one player and never stops ({@link RiderBoss}). Its moves, each shown before it lands:
 * <ul>
 * <li><b>The charge</b>: it wheels, couches the glaive and a lane of cold fire is drawn ahead of it ({@link #CHARGE_WIND} ticks); then it
 * rides the whole lane and cannot turn. Whatever is in it is run down. Step out of the line, and <b>let it hit something</b>: a rider
 * that crashes into a wall is staggered, and open.</li>
 * <li><b>The reaping</b>: it rears and a ring of cold fire shows how far the glaive will go ({@link #REAP_WIND} ticks); the blade then rings
 * round the horse on the ground. <b>Jump it</b>, or be outside the ring.</li>
 * <li><b>The lunge</b>: quick, a line ahead of it; sidestep.</li>
 * <li><b>The lances</b>: it rears and the ground is marked under you, round you, and where you are running to; a moment later lances of soul
 * fire stand up out of every mark. <b>Keep moving, and change direction.</b></li>
 * <li><b>The drink</b> (see {@link RiderBoss}): its cloak opens to take it and it is open while it does.</li>
 * <li><b>The circling</b>: it gallops a ring round you, leaving soul fire in its wake and marking the ground as it goes, then breaks inward
 * in a charge (and doubles back for a second when it is frenzied). <b>Never stand still; do not run in a straight line.</b></li>
 * <li><b>The dirge</b>: it rears and lances rain down all round the field, the first at you and the second where you are running.</li>
 * <li><b>The hollow</b>: it stamps and a well opens under you (and where you are going, when it is frenzied) that drags you in and bursts.
 * <b>Get out of the ring, or be airborne when it bursts.</b></li>
 * <li><b>The brand</b>: it points the glaive and a brand burns into you; in six seconds it detonates for a third of your health. <b>Stagger the
 * rider and it breaks.</b></li>
 * <li><b>The roar</b> at two-thirds, one-third and in its last stand: it rears and shouts and the dead rise round it (and the lances rain).</li>
 * </ul>
 * Everything it lands is soul-tearing ({@link RiderBoss#rend}): a share of your maximum health as true damage, after your absorption is gone.
 * Felled, the mount dies and the knight is thrown clear: {@link RiderKnight}.
 */
public class SoulRider extends RiderBoss {
    public static final int REAP_WIND = 22, THRUST_WIND = 11, CHARGE_WIND = 24, CHARGE_RIDE = 30, ROAR_WIND = 14, DEATH_THROW = 14;
    private static final RawAnimation CHARGE = loop("soul_rider", "charge"), GALLOP = loop("soul_rider", "gallop"), SIPHON = loop("soul_rider", "siphon");
    public static final int ORBIT_TICKS = 72, STOMP_WIND = 12;
    private int reapAt = -1, thrustAt = -1, chargeAt = -1, chargeEnd = -1, roarAt = -1, orbitEnd = -1, orbitAt, orbitDir, stompAt = -1;
    private int nextReap = 40, nextThrust = 60, nextCharge = 80, nextKick, nextLances = 120, nextOrbit = 220, nextRain = 160, nextWell = 260, nextBrand = 360, nextSpecial = 100;
    private double orbitAng, orbitR;
    private int roars;
    private Vec3 lane = Vec3.ZERO, laneFrom = Vec3.ZERO;
    private float aimYaw;
    private final java.util.Set<Integer> trampled = new java.util.HashSet<>();

    public SoulRider(EntityType<? extends Monster> type, Level level) {
        super(type, level, "soul_rider", Component.literal("Soul Rider").withStyle(ChatFormatting.AQUA));
        setMaxUpStep(1.6F);
        xpReward = 0;
    }

    public static AttributeSupplier.Builder attributes() {
        return kept(650, 20, 10, 0.34).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 128).add(Attributes.ARMOR_TOUGHNESS, 5);
    }

    // ------------------------------------------------------------------ what it is

    @Override
    protected float shroud() {
        return 0.3F;
    }

    @Override
    protected float poiseMax() {
        return 120F;
    }

    @Override
    protected int staggerTicks() {
        return 44;
    }

    @Override
    protected float interruptAt() {
        return 90F;
    }

    @Override
    protected void cancelMoves() {
        reapAt = thrustAt = chargeAt = chargeEnd = roarAt = orbitEnd = stompAt = -1;
    }

    @Override
    protected String[] moves() {
        return new String[]{"reap", "thrust", "roar", "stagger", "attack", "brand", "stomp"};
    }

    @Nullable
    @Override
    protected RawAnimation holdLoop() {
        return switch (state()) {
            case S_CHANNEL -> SIPHON;
            case S_CHARGE -> CHARGE;
            default -> walkAnimation.speed() > 0.55F ? GALLOP : null;
        };
    }

    @Override
    protected int deathTicks() {
        return 46;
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
            return;
        }
        if (chargeAt >= 0) {
            // the lane, drawn on the ground ahead of it; it still turns its head to you, not its body
            if (now % 2 == 0) for (int i = 2; i < 34; i += 2) {
                Vec3 p = laneFrom.add(lane.scale(i));
                int y = level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(p.x), (int) Math.floor(p.z));
                server().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, Math.max(y, getY() - 1) + 0.1, p.z, 1, 0.9, 0, 0.9, 0);
            }
            setYRot(yawOf(lane));
            yBodyRot = getYRot();
            getNavigation().stop();
            if (now >= chargeAt) {
                chargeAt = -1;
                chargeEnd = now + CHARGE_RIDE;
                trampled.clear();
                sound(HostSfx.RIDER_CHARGE, 3F, 1F);
            }
            return;
        }
        if (chargeEnd >= 0) {
            setDeltaMovement(lane.x * 0.9, getDeltaMovement().y, lane.z * 0.9);
            setYRot(yawOf(lane));
            yBodyRot = getYRot();
            for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.9, 0.3, 0.9), v -> v != this && !isAlliedTo(v) && v.isAlive())) {
                if (!trampled.add(v.getId())) continue;
                rend(v, 0.22F, true);
                v.push(lane.x * 1.5, 0.7, lane.z * 1.5);
                v.hurtMarked = true;
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
            }
            if (now % 2 == 0) server().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.2, getZ(), 6, 1.0, 0.1, 1.0, 0.05);
            boolean blocked = horizontalCollision && getDeltaMovement().horizontalDistanceSqr() < 0.12 && now - (chargeEnd - CHARGE_RIDE) > 6;
            if (now >= chargeEnd || blocked) {
                chargeEnd = -1;
                setState(S_IDLE);
                if (blocked) {                                        // it hit something: your opening
                    sound(SoundEvents.ANVIL_LAND, 2F, 0.4F);
                    sound(SoundEvents.GENERIC_EXPLODE, 1.5F, 0.6F);
                    server().sendParticles(ParticleTypes.EXPLOSION, getX() + lane.x * 2, getY() + 1.5, getZ() + lane.z * 2, 2, 0.6, 0.6, 0.6, 0);
                    stagger();
                } else {
                    busyUntil = now + 24;                             // it wheels
                    nextCharge = now + (frenzied() ? 20 * 5 : 20 * 7);
                    if (frenzied() && random.nextFloat() < 0.7F) {     // and it doubles back for a second run
                        lane = t.position().subtract(position()).multiply(1, 0, 1).normalize();
                        laneFrom = position();
                        chargeAt = now + 16;
                        setState(S_CHARGE);
                        sound(HostSfx.RIDER_NEIGH, 2.5F, 1.1F);
                    }
                }
            }
            return;
        }
        if (orbitEnd >= 0) {
            tickOrbit(t);
            return;
        }
        if (stompAt >= 0 && now >= stompAt) {
            stompAt = -1;
            hollow(t);
        }
        if (reapAt >= 0) {
            turnTo(t, Math.max(2F, (reapAt - now) * 1.5F));          // it tracks you, then commits
            if (now >= reapAt) reap();
            return;
        }
        if (thrustAt >= 0) {
            if (now % 2 == 0) lunge(1, false);
            if (now >= thrustAt) lunge(1, true);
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
        // the roars: two-thirds and one-third of its health
        if ((roars == 0 && getHealth() < getMaxHealth() * 0.66F) || (roars == 1 && getHealth() < getMaxHealth() * 0.33F) || (roars == 2 && getHealth() < getMaxHealth() * 0.12F)) {
            roars++;
            roarAt = now + ROAR_WIND;
            play("roar", ROAR_WIND + 36);
            sound(HostSfx.RIDER_ROAR, 3F, 1F);
            return;
        }
        float cd = (frenzied() ? 0.55F : 0.85F) * (isPale() ? 0.8F : 1F);
        boolean sight = hasLineOfSight(t);
        if (d > 3 && d < 22 && sight && now >= nextSiphon && facing(t, 0.2)) {
            beginChannel(t);
            return;
        }
        if (d < 7.2 && now >= nextReap) {
            reapAt = now + REAP_WIND;
            nextReap = now + (int) (20 * 6 * cd) + random.nextInt(30);
            play("reap", REAP_WIND + 24);
            sound(HostSfx.RIDER_NEIGH, 3F, 1F);
            SoulFx.decal(server(), position(), 7.6F, REAP_WIND);
            return;
        }
        if (d > 3.5 && d < 12 && now >= nextThrust && sight && facing(t, 0.8)) {
            thrustAt = now + THRUST_WIND;
            nextThrust = now + (int) (20 * 4 * cd) + random.nextInt(30);
            play("thrust", THRUST_WIND + 18);
            sound(SoundEvents.WITHER_SHOOT, 1.4F, 0.5F);
            return;
        }
        if (now >= nextSpecial && sight && d > 6 && d < 32) {
            float hp = getHealth() / getMaxHealth();
            if (now >= nextOrbit && d < 28) {                           // the circling
                beginOrbit(t);
                nextOrbit = now + (int) (20 * 22 * cd);
                nextSpecial = now + 50;
                return;
            }
            if (now >= nextBrand && hp < 0.92F && !branded()) {         // the brand
                play("brand", 34);
                brand(t, 120);
                nextBrand = now + (int) (20 * 34 * cd);
                nextSpecial = now + 60;
                return;
            }
            if (now >= nextWell) {                                      // the hollow
                play("stomp", 40);
                stompAt = now + STOMP_WIND;
                sound(HostSfx.RIDER_NEIGH, 2.4F, 0.7F);
                nextWell = now + (int) (20 * 17 * cd);
                nextSpecial = now + 50;
                return;
            }
            if (now >= nextRain) {                                      // the dirge
                play("roar", 44);
                sound(HostSfx.RIDER_ROAR, 2.4F, 1.3F);
                soulRain(t, frenzied() ? 16 : 11, frenzied() ? 13F : 10F);
                nextRain = now + (int) (20 * 18 * cd);
                nextSpecial = now + 50;
                return;
            }
        }
        if (d > 5 && d < 34 && now >= nextLances && sight) {
            lances(t);
            nextLances = now + (int) (20 * 11 * cd) + random.nextInt(40);
            return;
        }
        if (d > 11 && d < 36 && now >= nextCharge && sight) {
            lane = t.position().subtract(position()).multiply(1, 0, 1).normalize();
            laneFrom = position();
            chargeAt = now + CHARGE_WIND;
            setState(S_CHARGE);
            getNavigation().stop();
            sound(HostSfx.RIDER_NEIGH, 2.5F, 0.9F);
            return;
        }
        if (d < 2.8 && now >= nextKick) {                           // anyone under its hooves
            rend(t, 0.06F, false);
            t.push(Vec3.directionFromRotation(0, getYRot()).scale(0.9).x, 0.4, Vec3.directionFromRotation(0, getYRot()).scale(0.9).z);
            t.hurtMarked = true;
            nextKick = now + 30;
        }
        chase(t, d > 16 ? 1.5 : 1.2, 70);
    }

    /** The lances: one under you, one where your stride is taking you, and a ring round you (five when it is frenzied, three otherwise). */
    private void lances(LivingEntity t) {
        play("roar", 40);
        sound(HostSfx.RIDER_ROAR, 2.2F, 1.2F);
        Vec3 at = t.position(), run = t.getDeltaMovement().multiply(1, 0, 1);
        lance(at, 26, 0.12F);
        lance(at.add(run.scale(18)), 24, 0.12F);
        int ring = frenzied() ? 5 : 3;
        double a0 = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < ring; i++) {
            double a = a0 + Math.PI * 2 * i / ring;
            lance(at.add(Math.cos(a) * 3.4, 0, Math.sin(a) * 3.4), 16 + i * 6, 0.09F);
        }
    }

    /** The circling: it rides a ring round you at a gallop, soul fire in its wake, a lance marked on you as it goes, and then it breaks inward. */
    private void beginOrbit(LivingEntity t) {
        Vec3 off = position().subtract(t.position());
        orbitAng = Math.atan2(off.z, off.x);
        orbitR = Math.max(11, Math.min(16, off.multiply(1, 0, 1).length()));
        orbitDir = random.nextBoolean() ? 1 : -1;
        orbitAt = tickCount;
        orbitEnd = tickCount + ORBIT_TICKS;
        setState(S_CHARGE);
        getNavigation().stop();
        sound(HostSfx.RIDER_NEIGH, 3F, 0.8F);
    }

    private void tickOrbit(LivingEntity t) {
        int now = tickCount;
        orbitAng += orbitDir * 0.07;
        Vec3 c = t.position();
        Vec3 to = new Vec3(c.x + Math.cos(orbitAng) * orbitR, getY(), c.z + Math.sin(orbitAng) * orbitR).subtract(position()).multiply(1, 0, 1);
        double len = to.length();
        Vec3 mv = len > 0.95 ? to.scale(0.95 / len) : to;
        setDeltaMovement(mv.x, getDeltaMovement().y, mv.z);
        if (mv.lengthSqr() > 1.0E-3) {
            setYRot(yawOf(mv));
            yBodyRot = getYRot();
            yHeadRot = getYRot();
        }
        if (now % 5 == 0) Telegraphs.fire(server(), this, position(), 1.7, 20 * 5);
        if ((now - orbitAt) % 22 == 8) lance(c.add(t.getDeltaMovement().multiply(1, 0, 1).scale(13)), 24, 0.09F);
        if (now % 2 == 0) server().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.2, getZ(), 4, 0.9, 0.1, 0.9, 0.04);
        boolean stuck = horizontalCollision && now - orbitAt > 8 && getDeltaMovement().horizontalDistanceSqr() < 0.1;
        if (now >= orbitEnd || stuck) {
            orbitEnd = -1;
            lane = c.subtract(position()).multiply(1, 0, 1).normalize();
            laneFrom = position();
            chargeAt = now + 14;
            setState(S_CHARGE);
            sound(HostSfx.RIDER_NEIGH, 3F, 1.1F);
        }
    }

    /** The hollow: a well opens under you, and (when it is frenzied) where you are going. */
    private void hollow(LivingEntity t) {
        sound(SoundEvents.ANVIL_LAND, 2.2F, 0.4F);
        server().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.2, getZ(), 40, 1.6, 0.1, 1.6, 0.15);
        well(t.position(), 5.5F, 50, 0.24F);
        if (frenzied()) well(t.position().add(t.getDeltaMovement().multiply(1, 0, 1).scale(22)), 4.5F, 62, 0.2F);
    }

    private static float yawOf(Vec3 v) {
        return (float) Math.toDegrees(Math.atan2(-v.x, v.z));
    }

    /** The reaping: the blade rings round the horse; whoever is on the ground within the ring is struck, whoever left it is not. */
    private void reap() {
        reapAt = -1;
        ServerLevel l = server();
        sound(SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.4F);
        sound(SoundEvents.GENERIC_EXPLODE, 1.6F, 0.5F);
        for (int i = 0; i < 48; i++) {
            double a = Math.PI * 2 * i / 48;
            l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX() + Math.cos(a) * 7.4, getY() + 0.3, getZ() + Math.sin(a) * 7.4, 1, 0, 0.1, 0, 0.02);
            if (i % 3 == 0) l.sendParticles(ParticleTypes.SWEEP_ATTACK, getX() + Math.cos(a) * 6.4, getY() + 0.8, getZ() + Math.sin(a) * 6.4, 1, 0, 0, 0, 0);
        }
        for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(8, 3, 8), v -> v != this && !isAlliedTo(v) && v.isAlive())) {
            Vec3 to = v.position().subtract(position());
            if (to.multiply(1, 0, 1).length() > 7.8) continue;
            if (v.getY() - getY() > 0.8 && !v.onGround()) {                 // leapt it
                l.sendParticles(ParticleTypes.CRIT, v.getX(), v.getY(), v.getZ(), 8, 0.3, 0.1, 0.3, 0.1);
                continue;
            }
            rend(v, 0.20F, true);
            v.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
            Vec3 out = to.multiply(1, 0, 1).normalize();
            v.push(out.x * 1.2, 0.55, out.z * 1.2);
            v.hurtMarked = true;
        }
        openUntil = tickCount + 18;
    }

    /** The lunge: a line ahead of it (drawn while it coils), then it surges and the blade runs out along it. */
    private void lunge(int step, boolean strike) {
        Vec3 f = Vec3.directionFromRotation(0, getYRot());
        if (!strike) {
            for (int i = 1; i < 10; i++) server().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX() + f.x * i, getY() + 0.2, getZ() + f.z * i, 1, 0.5, 0, 0.5, 0);
            turnTo(getTarget(), 4F);
            return;
        }
        thrustAt = -1;
        sound(SoundEvents.PLAYER_ATTACK_STRONG, 3F, 0.5F);
        setDeltaMovement(f.x * 1.1, 0.1, f.z * 1.1);
        for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(9.5), v -> v != this && !isAlliedTo(v) && v.isAlive())) {
            Vec3 to = v.position().subtract(position()).multiply(1, 0, 1);
            double along = to.dot(f);
            if (along < 0 || along > 9.5 || to.subtract(f.scale(along)).length() > 1.6) continue;
            rend(v, 0.18F, false);
            v.push(f.x * 1.1, 0.35, f.z * 1.1);
            v.hurtMarked = true;
        }
        openUntil = tickCount + 14;
        nextCharge = Math.max(nextCharge, tickCount + 30);
    }

    /** The roar: the earth heaves, you are thrown back, and the dead rise. */
    private void roar() {
        roarAt = -1;
        ServerLevel l = server();
        l.sendParticles(ParticleTypes.SONIC_BOOM, getX(), getY() + 2, getZ(), 1, 0, 0, 0, 0);
        l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.3, getZ(), 80, 4, 0.1, 4, 0.2);
        sound(HostSfx.RIDER_ROAR, 3.5F, 1F);
        for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(9, 3, 9), v -> v != this && !isAlliedTo(v) && v.isAlive())) {
            Vec3 out = v.position().subtract(position()).multiply(1, 0, 1).normalize();
            v.push(out.x * 1.4, 0.5, out.z * 1.4);
            v.hurtMarked = true;
            v.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0));
        }
        summonShades(isPale() ? 4 : 3, roars >= 2 ? 6 : 3);
        if (isPale()) toll(0.5F, 72);
        if ((roars >= 2 || isPale()) && getTarget() != null) soulRain(getTarget(), (roars >= 3 ? 20 : 12) + (isPale() ? 6 : 0), 11F);
        heal(getMaxHealth() * 0.01F);
    }

    // ------------------------------------------------------------------ felled: the knight is thrown clear

    @Override
    protected void tickDeath() {
        super.tickDeath();
        if (deathTime == DEATH_THROW && !level().isClientSide()) dismount();
    }

    private void dismount() {
        var type = ForgeRegistries.ENTITY_TYPES.getValue(new net.minecraft.resources.ResourceLocation(isPale() ? SoulRiders.PALE_KNIGHT : SoulRiders.KNIGHT));
        ServerLevel l = server();
        if (type == null || !(type.create(l) instanceof RiderKnight k)) return;
        if (isPale()) k.makePale();                                         // wear the pale size before we measure where it fits
        Vec3 f = Vec3.directionFromRotation(0, getYRot());
        Vec3 spot = Land.stand(l, k, getX() + f.x * 3.2, getY(), getZ() + f.z * 3.2, 8);
        if (spot == null) spot = Land.stand(l, k, getX(), getY() + 1, getZ(), 8);
        if (spot != null) {
            k.moveTo(spot.x, spot.y, spot.z, getYRot(), 0);
        } else {
            k.moveTo(getX() + f.x * 3.2, getY(), getZ() + f.z * 3.2, getYRot(), 0);
            for (int up = 0; up < 3 && !l.noCollision(k); up++) k.moveTo(k.getX(), k.getY() + 1, k.getZ());
        }
        k.finalizeSpawn(l, l.getCurrentDifficultyAt(blockPosition()), MobSpawnType.TRIGGERED, null, null);
        k.beginRise();
        k.setPersistenceRequired();
        k.getPersistentData().putBoolean(SoulRiders.TAG, true);
        k.getPersistentData().putString(SoulRiders.TARGET, getPersistentData().getString(SoulRiders.TARGET));
        k.setTarget(getTarget());
        l.addFreshEntity(k);
        if (getTarget() instanceof net.minecraft.world.entity.player.Player p) SoulRiders.claim(p, k);
        if (getTarget() instanceof ServerPlayer sp) com.groid.cinematics.lore.helvar.wisp.Wisps.warn(sp, com.groid.cinematics.lore.helvar.wisp.Wisps.Kind.RIDERDOWN);
        l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, k.getX(), k.getY() + 1, k.getZ(), 60, 1.0, 1.5, 1.0, 0.1);
        sound(SoundEvents.WITHER_BREAK_BLOCK, 1.6F, 0.6F);
    }

    @Override
    protected void dropAllDeathLoot(DamageSource src) {}                // the knight is the prize

    // ------------------------------------------------------------------ body

    @Override
    protected void clientFx() {
        if (isDeadOrDying()) return;
        if (getDeltaMovement().horizontalDistanceSqr() > 0.004 && random.nextInt(2) == 0)          // soul fire off its hooves
            for (int i = 0; i < 2; i++) level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getRandomX(1.0), getY() + 0.1, getRandomZ(1.0), 0, 0.03, 0);
        if (random.nextInt(3) == 0) level().addParticle(ParticleTypes.SOUL, getRandomX(0.9), getY() + getBbHeight() * (0.2 + random.nextDouble() * 0.7), getRandomZ(0.9), 0, 0.04, 0);
        if (state() == S_CHANNEL) for (int i = 0; i < 3; i++)
            level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getRandomX(1.4), getY() + getBbHeight() * 0.9, getRandomZ(1.4), 0, 0.08, 0);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(getDeltaMovement().horizontalDistanceSqr() > 0.04 ? SoundEvents.HORSE_GALLOP : SoundEvents.HORSE_STEP, 1.0F, 0.45F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return HostSfx.RIDER_NEIGH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return HostSfx.RIDER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return HostSfx.RIDER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 1.0F;
    }
}
