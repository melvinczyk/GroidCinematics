package com.groid.cinematics.compat.illage;

import com.groid.cinematics.openhand.HandFx;
import com.groid.cinematics.openhand.calling.Calling;
import com.groid.cinematics.openhand.mob.OccultMob;
import com.yellowbrossproductions.illageandspillage.entities.SpiritcallerEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * <b>The Hierophant.</b> The cult's high priest: Illage and Spillage's Spiritcaller, taken into Azazel's service. It keeps everything the Spiritcaller does (its soul laser,
 * imps, spirit hands, stolen souls) and is much harder; on top of that it has four workings of the cult's own, each shown on the ground before it lands:
 * <ul>
 * <li><b>The Open Hand</b>: its arms rise, a ring closes on a player, and a great gilded hand comes down (damage, thrown up, set alight).</li>
 * <li><b>The Gate</b>: crimson rifts open about the players and the cult's soldiers climb out of Gehinnom.</li>
 * <li><b>Crimson Rain</b>: a field of marked columns, three waves, each a pillar of red fire.</li>
 * <li><b>The Closing Hand</b>: everything near is pulled to it, and the pull ends in a blast.</li>
 * </ul>
 * It is the altar's own: while one of the altar's seals stands it takes a fraction of every blow ({@link Calling#wardFactor}); it cannot leave the altar's ground; and
 * it stays loud: no boss music (that is the Spiritcaller's own), the sky, the bells and the bar tell the story. Its work is only the Calling's: see
 * {@code openhand.calling.Calling}.
 */
public class Hierophant extends SpiritcallerEntity implements GeoEntity {
    private enum Art { NONE, HAND, GATE, RAIN, CLOSE }

    private static final double BASE_DAMAGE = 24;
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.hierophant.idle"), WALK = RawAnimation.begin().thenLoop("animation.hierophant.walk"),
            CAST = RawAnimation.begin().thenLoop("animation.hierophant.attack_loop"), SLAM = RawAnimation.begin().thenLoop("animation.hierophant.attack"),
            WINGS = RawAnimation.begin().thenLoop("animation.hierophant.wings");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private Art art = Art.NONE;
    private int artTicks, nextArt = 100, lastArt = -1, wave;
    private final List<Vec3> marks = new ArrayList<>();
    private Vec3 handAt = Vec3.ZERO;

    public Hierophant(EntityType<? extends Hierophant> type, Level level) {
        super(type, level);
        bossEvent.setName(Component.translatable("entity.groidcinematics.hierophant"));
        bossEvent.setColor(BossEvent.BossBarColor.RED);
        xpReward = 0;
    }

    public static AttributeSupplier.Builder attributes() {
        return SpiritcallerEntity.createAttributes().add(Attributes.MAX_HEALTH, 2600).add(Attributes.ARMOR, 14).add(Attributes.ARMOR_TOUGHNESS, 6)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 96);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance diff, MobSpawnType how, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        SpawnGroupData out = super.finalizeSpawn(level, diff, how, data, tag);
        getPersistentData().putBoolean(OccultMob.TAG, true);
        OccultMob.harden(this);
        setActive(true);
        return out;
    }

    /** It never needs illagers about it, and never leaves on its own (the Spiritcaller does both when no raid is near). */
    @Override
    public boolean areIllagersNearby() {
        return true;
    }

    @Override
    public boolean shouldRemoveItself() {
        return false;
    }

    /** Its own boss music is the Spiritcaller's; the altar has its own bells. */
    @Override
    public boolean canPlayerHearMusic(Player player) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return false;
    }

    // ------------------------------------------------------------------ the body (the Cult of Azazel's Manipulator with Azazel's own wings; see tools/gen_hand_assets.py)

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "body", 5, s -> {
            if (isClap()) return s.setAndContinue(SLAM);
            if (isArmsUpward() || isRitual() || isChargingLaser() || isShootingLaser() || isCharging()) return s.setAndContinue(CAST);
            return s.setAndContinue(s.isMoving() ? WALK : IDLE);
        }));
        controllers.add(new AnimationController<>(this, "wings", 8, s -> s.setAndContinue(WINGS)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    /** The Spiritcaller's own spirit wings are not drawn: it wears Azazel's. */
    @Override
    public float getWingsAnimationScale(float partial) {
        return 0F;
    }

    @Override
    public int getWingsFrames() {
        return 0;
    }

    // ------------------------------------------------------------------ the ward

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(source, amount);          // /kill and the void are never turned aside
        float f = Calling.wardFactor(this);
        if (f < 1F && level() instanceof ServerLevel sl) {
            sl.sendParticles(HandFx.GOLD, getX(), getY() + 1.6, getZ(), 10, 0.6, 0.9, 0.6, 0.02);
            if (tickCount % 6 == 0) sl.playSound(null, blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.5F, 1.6F);
        }
        // no single blow takes more than a twentieth of it, ward or not
        float cap = getMaxHealth() * 0.05F;
        return super.hurt(source, Math.min(cap, amount * f));
    }

    // ------------------------------------------------------------------ its workings

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel sl)) return;
        LivingEntity t = getTarget();
        if (art == Art.NONE) {
            if (t != null && t.isAlive() && tickCount >= nextArt && isActive()) begin(sl, t);
            return;
        }
        artTicks++;
        switch (art) {
            case HAND -> tickHand(sl);
            case GATE -> tickGate(sl);
            case RAIN -> tickRain(sl);
            case CLOSE -> tickClose(sl);
            default -> {}
        }
    }

    private void begin(ServerLevel sl, LivingEntity t) {
        Art[] pool = {Art.HAND, Art.GATE, Art.RAIN, Art.CLOSE};
        Art pick;
        int guard = 0;
        do {
            pick = pool[random.nextInt(pool.length)];
        } while (pick.ordinal() == lastArt && ++guard < 6);
        if (pick == Art.GATE && !Calling.guardRoom(this)) pick = Art.RAIN;
        art = pick;
        lastArt = pick.ordinal();
        artTicks = 0;
        wave = 0;
        marks.clear();
        List<Player> ps = players(sl, 40);
        switch (pick) {
            case HAND -> {
                Player p = ps.isEmpty() ? null : ps.get(random.nextInt(ps.size()));
                Vec3 lead = p == null ? t.position() : p.position().add(p.getDeltaMovement().multiply(1, 0, 1).scale(14));
                handAt = new Vec3(lead.x, (p == null ? t : p).getY(), lead.z);
                setArmsUpward(true);
                sl.playSound(null, blockPosition(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 2F, 0.5F);
            }
            case GATE -> {
                int n = Math.max(2, Math.min(4, ps.size() + 1));
                for (int i = 0; i < n; i++) {
                    double a = random.nextDouble() * Math.PI * 2, r = 5 + random.nextDouble() * 5;
                    Vec3 c = (ps.isEmpty() ? position() : ps.get(i % ps.size()).position()).add(Math.cos(a) * r, 0, Math.sin(a) * r);
                    marks.add(c);
                }
                setArmsUpward(true);
                sl.playSound(null, blockPosition(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 2F, 0.4F);
            }
            case RAIN -> {
                setArmsUpward(true);
                sl.playSound(null, blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2F, 0.4F);
            }
            case CLOSE -> {
                setArmsUpward(true);
                sl.playSound(null, blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 2F, 0.6F);
            }
            default -> {}
        }
    }

    private void finish(int cooldownMin) {
        art = Art.NONE;
        artTicks = 0;
        setArmsUpward(false);
        setClap(false);
        float hp = getHealth() / getMaxHealth();
        nextArt = tickCount + (int) ((cooldownMin + random.nextInt(50)) * (0.6 + 0.4 * hp));
    }

    private List<Player> players(ServerLevel sl, double r) {
        return sl.getEntitiesOfClass(Player.class, getBoundingBox().inflate(r, 30, r), p -> p.isAlive() && !p.isCreative() && !p.isSpectator());
    }

    /** Its workings strike through armour, as the rest of the cult's do. */
    private net.minecraft.world.damagesource.DamageSource working() {
        return new net.minecraft.world.damagesource.DamageSource(level().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE)
                .getHolderOrThrow(com.groid.cinematics.openhand.mob.LadderBoss.WORKING), this);
    }

    private float dmg(double mult) {
        return (float) (getAttributeValue(Attributes.ATTACK_DAMAGE) * mult);
    }

    private void strike(ServerLevel sl, Vec3 c, double r, double mult, double up, int fireSeconds) {
        for (Player p : sl.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(c, c).inflate(r, 4, r),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && p.position().subtract(c).multiply(1, 0, 1).length() <= r)) {
            p.hurt(working(), dmg(mult));
            if (up > 0) p.setDeltaMovement(p.getDeltaMovement().add(0, up, 0));
            p.hurtMarked = true;
            if (fireSeconds > 0) p.setSecondsOnFire(fireSeconds);
        }
    }

    /** The Open Hand: 34 ticks of warning, then the hand. */
    private void tickHand(ServerLevel sl) {
        HandFx.ring(sl, handAt, 4.2, 40, HandFx.CRIMSON);
        HandFx.fill(sl, handAt, 4.2, 10, HandFx.GOLD);
        if (artTicks == 34) {
            setClap(true);
            HandFx.column(sl, handAt, 3.2, 6);
            sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, handAt.x, handAt.y + 0.5, handAt.z, 1, 0, 0, 0, 0);
            sl.playSound(null, BlockPos.containing(handAt), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3F, 0.6F);
            HandFx.bell(sl, BlockPos.containing(handAt), 2F, 0.5F);
            strike(sl, handAt, 4.2, 1.6, 0.9, 5);
        }
        if (artTicks >= 46) finish(70);
    }

    /** The Gate: 40 ticks, then the cult climbs out of every rift. */
    private void tickGate(ServerLevel sl) {
        for (Vec3 c : marks) {
            HandFx.ring(sl, c, 2.3, 24, HandFx.CRIMSON);
            HandFx.ring(sl, c, 1.2, 12, HandFx.GOLD);
            sl.sendParticles(HandFx.DEEP, c.x, c.y + 0.5, c.z, 4, 0.8, 0.5, 0.8, 0.01);
        }
        if (artTicks == 40) {
            for (Vec3 c : marks) {
                HandFx.column(sl, c, 1.6, 4);
                BlockPos at = BlockPos.containing(c);
                Calling.summon(this, "occultore", at, 1.5);
                Calling.summon(this, "occultore", at, 1.5);
                sl.playSound(null, at, SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 1.5F, 0.6F);
            }
        }
        if (artTicks >= 50) finish(110);
    }

    /** Crimson Rain: three waves of marked columns over the players. */
    private void tickRain(ServerLevel sl) {
        if (artTicks % 30 == 1 && wave < 3) {
            marks.clear();
            List<Player> ps = players(sl, 40);
            int n = 7 + 2 * wave;
            for (int i = 0; i < n; i++) {
                Vec3 base = ps.isEmpty() ? position() : ps.get(i % ps.size()).position();
                double a = random.nextDouble() * Math.PI * 2, r = i < ps.size() ? 0 : 2 + random.nextDouble() * 9;       // the first mark is on each player; the rest around them
                marks.add(new Vec3(base.x + Math.cos(a) * r, base.y, base.z + Math.sin(a) * r));
            }
            wave++;
            lastWave = artTicks;
        }
        if (!marks.isEmpty()) {
            for (Vec3 c : marks) {
                HandFx.ring(sl, c, 1.7, 14, HandFx.CRIMSON);
                HandFx.fill(sl, c, 1.7, 2, HandFx.DEEP);
            }
            if (artTicks - lastWave == 22) {
                for (Vec3 c : marks) {
                    HandFx.column(sl, c, 1.2, 5);
                    strike(sl, c, 1.7, 1.1, 0.4, 5);
                }
                sl.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.4F, 0.9F);
                marks.clear();
            }
        }
        if (wave >= 3 && marks.isEmpty() && artTicks - lastWave > 26) finish(100);
    }

    private int lastWave;

    /** The Closing Hand: everything near is dragged to it for 30 ticks, then the blast. */
    private void tickClose(ServerLevel sl) {
        Vec3 c = position();
        HandFx.ring(sl, c, 7, 36, HandFx.CRIMSON);
        HandFx.ring(sl, c, 18, 60, HandFx.DEEP);
        if (artTicks < 30) {
            for (Player p : players(sl, 18)) {
                Vec3 to = c.subtract(p.position()).multiply(1, 0, 1);
                if (to.length() > 3) p.setDeltaMovement(p.getDeltaMovement().add(to.normalize().scale(0.1)));
                p.hurtMarked = true;
            }
        } else if (artTicks == 30) {
            setClap(true);
            HandFx.column(sl, c, 6, 7);
            sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + 1, c.z, 2, 2, 0.3, 2, 0);
            sl.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3.5F, 0.5F);
            HandFx.bell(sl, blockPosition(), 3F, 0.4F);
            for (Player p : players(sl, 7)) {
                p.hurt(working(), dmg(1.7));
                Vec3 out = p.position().subtract(c).multiply(1, 0, 1).normalize();
                p.setDeltaMovement(out.x * 1.4, 0.7, out.z * 1.4);
                p.hurtMarked = true;
                p.setSecondsOnFire(4);
            }
        }
        if (artTicks >= 44) finish(130);
    }
}
