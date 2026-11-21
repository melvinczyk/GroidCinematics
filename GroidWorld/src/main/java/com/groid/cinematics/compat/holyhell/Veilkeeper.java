package com.groid.cinematics.compat.holyhell;

import com.dead_comedian.holyhell.entity.CherubEntity;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.openhand.HandCast;
import com.groid.cinematics.openhand.HandFx;
import com.groid.cinematics.openhand.mob.OccultMob;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * <b>The Veilkeeper</b> (HolyHell's Cherub, gilded): one of the four that hold an altar's veil ({@link Veil}). It hangs over its post outside the court, a thread of
 * gold from it to the top of the veil.
 * <ul>
 * <li><b>Kept.</b> Its Penitent kneels below it, a thread between them; while the Penitent lives, nothing touches the Veilkeeper.</li>
 * <li><b>The Hymn.</b> Rings open under whoever comes near; they burst a breath later and throw them out.</li>
 * <li>The land feeds it: every body of the cult still out on the altar's land mends it a little each second, and a fallen Veilkeeper comes back while any of them
 *     live ({@link Veil}).</li>
 * </ul>
 * HolyHell's own Cherub calls waves of its kind when struck; the Veilkeeper never does.
 */
public class Veilkeeper extends CherubEntity {
    private static final Field WAVE = wave();
    @Nullable private UUID keeper;
    private Vec3 post;
    private int hymnAt = -1, nextHymn = 60, deflectSound;
    private final List<Vec3> rings = new ArrayList<>();
    /** Which post of its altar's veil (0-3). */
    public int index;

    public Veilkeeper(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setNoGravity(true);
        xpReward = 80;
    }

    private static Field wave() {
        try {
            Field f = CherubEntity.class.getDeclaredField("wave_level");
            f.setAccessible(true);
            return f;
        } catch (ReflectiveOperationException e) {
            GroidCinematics.LOG.warn("[cult] HolyHell's Cherub has no wave_level: the Veilkeeper may call waves when struck");
            return null;
        }
    }

    public static AttributeSupplier.Builder attributes() {
        return OccultMob.stats(600, 20, 22, 0.3).add(Attributes.FLYING_SPEED, 0.5).add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    public void hold(Vec3 at, int index, @Nullable UUID penitent) {
        post = at;
        this.index = index;
        keeper = penitent;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return OccultMob.isHand(other) || super.isAlliedTo(other);
    }

    /** Its Penitent, if it lives and is near. */
    @Nullable
    public Penitent keptBy() {
        if (keeper == null || !(level() instanceof ServerLevel sl)) return null;
        return sl.getEntity(keeper) instanceof Penitent p && p.isAlive() && p.distanceToSqr(this) < 30 * 30 ? p : null;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) && keptBy() != null) {
            if (level() instanceof ServerLevel sl && tickCount >= deflectSound) {
                deflectSound = tickCount + 8;
                sl.playSound(null, blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.6F, 1.8F);
                HandCast.sendNear(sl, HandCast.IMPACT, position().add(0, 0.6, 0), position(), 0.9, 8);
                HandFx.line(sl, position().add(0, 0.5, 0), keptBy().position().add(0, 1.6, 0), HandFx.CRIMSON);
            }
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void tick() {
        try {
            if (WAVE != null) WAVE.setInt(this, 0);                                // HolyHell's waves never come from it
        } catch (IllegalAccessException ignored) {}
        super.tick();
        setNoGravity(true);
        if (!level().isClientSide()) Cult.orphaned(this);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel sl)) return;
        if (post == null) post = position();
        Vec3 want = post.add(0, Math.sin(tickCount * 0.06 + index) * 0.6, 0);
        Vec3 d = want.subtract(position());
        setDeltaMovement(d.length() > 0.3 ? d.normalize().scale(0.3) : d);
        Penitent p = keptBy();
        if (tickCount % 20 == index * 5) {
            if (p != null) HandFx.line(sl, position().add(0, 0.3, 0), p.position().add(0, 1.8, 0), HandFx.GOLD);
            Vec3 crown = Veil.crown(sl, this);
            if (crown != null) HandFx.line(sl, position().add(0, 0.6, 0), crown, HandFx.GOLD);
        }
        hymn(sl);
    }

    /** Rings under up to three players within 12; 22 ticks later they burst and throw them out. */
    private void hymn(ServerLevel sl) {
        if (hymnAt < 0) {
            if (tickCount < nextHymn) return;
            rings.clear();
            for (Player pl : Cult.players(sl, position(), 12, 12)) if (rings.size() < 3) rings.add(pl.position());
            if (rings.isEmpty()) {
                nextHymn = tickCount + 20;
                return;
            }
            for (Vec3 r : rings) HandCast.sendNear(sl, HandCast.SIGIL, r, r, 4.0, 24);
            sl.playSound(null, blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 3F, 0.6F);
            hymnAt = 0;
            return;
        }
        if (++hymnAt == 22) {
            for (Vec3 r : rings) {
                HandCast.sendNear(sl, HandCast.IMPACT, r, r, 4.0, 12);
                Cult.strike(this, r, 4.0, (float) (getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.9), 1.4, 0.5);
            }
            sl.playSound(null, blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 3F, 1.2F);
            hymnAt = -1;
            nextHymn = tickCount + 110 + random.nextInt(40);
        }
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        if (post != null) {
            t.putDouble("PostX", post.x);
            t.putDouble("PostY", post.y);
            t.putDouble("PostZ", post.z);
        }
        if (keeper != null) t.putUUID("Penitent", keeper);
        t.putInt("Post", index);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        if (t.contains("PostX")) post = new Vec3(t.getDouble("PostX"), t.getDouble("PostY"), t.getDouble("PostZ"));
        if (t.hasUUID("Penitent")) keeper = t.getUUID("Penitent");
        index = t.getInt("Post");
    }
}
