package com.groid.cinematics.memory.delve.draugr;

import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Cairnbearer (Draugr Barrow brute and support, on the Draugr with Mebahel's barrow chest): a hunched giant carrying its own burial chest, its
 * fists bound in cairn stones. Two-fist slams that crack the floor, swipes; and it sets the chest down: the chest opens and breathes a grave mist
 * that mends the dead round it ({@link CairnChest}). Smash the chest and the Cairnbearer reels; leave it and it shoulders it again later.
 */
public class Cairnbearer extends Barrow {
    private static final EntityDataAccessor<Boolean> PACKED = SynchedEntityData.defineId(Cairnbearer.class, EntityDataSerializers.BOOLEAN);
    private int chestId = -1, liftAt;

    public Cairnbearer(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("fist_slam", "fist_slam", 32, 50, 0, 3.6, 5, true, e -> true, (tg, t) -> {
            if (t < 10) track(tg);
            if (t == 18) {
                Vec3 at = position().add(facing().scale(1.8));
                fx("slam", at, null, 1.0);
                sound(ModSounds.WEAPON_GROUND_IMPACT, 1.6f, 0.7f);
                sound(ModSounds.WEAPON_CRACKED_GROUND, 1.2f, 0.8f);
                for (LivingEntity e : foes(at, 3.2)) {
                    if (!e.hurt(damageSources().mobAttack(this), dmg() * 1.4f)) continue;
                    Vec3 away = e.position().subtract(at).multiply(1, 0, 1).normalize().scale(1.1);
                    e.push(away.x, 0.45, away.z);
                    e.hurtMarked = true;
                    chill(e, 40, 1);
                }
            }
        });
        move("swipe", "swipe_r", 24, 12, 0, 3.8, 6, false, e -> true, (tg, t) -> swipe(tg, t, "swipe_l"));
        move("swipe_l", "swipe_l", 24, 12, 0, 3.8, 0, false, e -> true, (tg, t) -> swipe(tg, t, "swipe"));
        move("set_cairn", "set_cairn", 44, 600, 0, 64, 6, true, e -> packed() && (getHealth() < getMaxHealth() * 0.8f || hurtAllies()), (tg, t) -> {
            if (t == 8) sound(SoundEvents.ARMOR_EQUIP_LEATHER, 1.5f, 0.7f);
            if (t == 34) setDown();
        });
        move("lift_cairn", "lift_cairn", 44, 0, 0, 64, 4, true, e -> chestNear(2.5), (tg, t) -> {
            if (t == 10 && chest() instanceof CairnChest c) {
                c.discard();
                chestId = -1;
                entityData.set(PACKED, true);
                sound(SoundEvents.ARMOR_EQUIP_CHAIN, 1.5f, 0.6f);
            }
        });
        move("intro", "intro", 52, 0, 0, 64, 0, true, e -> true, (tg, t) -> {
            if (t == 14) fx("slam", position().add(facing().scale(1.5)), null, 0.6);
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 120).add(Attributes.ARMOR, 8).add(Attributes.ARMOR_TOUGHNESS, 2)
                .add(Attributes.ATTACK_DAMAGE, 11).add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.FOLLOW_RANGE, 32)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9);
    }

    public boolean packed() {
        return entityData.get(PACKED);
    }

    private void swipe(LivingEntity tg, int t, String other) {
        if (t < 8) track(tg);
        if (t == 11) {
            sound(ModSounds.SWING, 1.2f, 0.6f);
            for (LivingEntity e : arc(3.8, 80)) strike(e, dmg(), 1.0);
        }
        if (t == 20 && tg != null && distanceTo(tg) < 3.6 && random.nextFloat() < 0.5f) {
            stopMove();
            start(other, tg);
        }
    }

    private boolean hurtAllies() {
        return !level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(10),
                m -> m != this && friend(m) && m.getHealth() < m.getMaxHealth() * 0.6f).isEmpty();
    }

    private Mob chest() {
        return chestId >= 0 && level().getEntity(chestId) instanceof CairnChest c && c.isAlive() ? c : null;
    }

    private boolean chestNear(double r) {
        Mob c = chest();
        return !packed() && c != null && tickCount >= liftAt && distanceTo(c) < r;
    }

    /** The chest slides off his back and stands in the room behind him, open. */
    private void setDown() {
        if (!(level() instanceof ServerLevel s)) return;
        CairnChest c = DraugrFoes.CAIRN_CHEST.get().create(s);
        if (c == null) return;
        Vec3 at = position().subtract(facing().scale(2.0));
        c.moveTo(at.x, getY(), at.z, getYRot() + 180, 0);
        c.setOwner(this);
        s.addFreshEntity(c);
        chestId = c.getId();
        liftAt = tickCount + 400;
        entityData.set(PACKED, false);
        sound(ModSounds.WEAPON_GROUND_IMPACT, 1.4f, 0.5f);
        fx("slam", at, null, 0.7);
    }

    /** Its chest was smashed: it reels, and fights on without it. */
    void chestBroken() {
        chestId = -1;
        if (isAlive()) stagger(getTarget());
    }

    /** With the chest down and its time come, it goes back for it. */
    @Override
    protected void approach(LivingEntity target, double dist) {
        Mob c = chest();
        if (!packed() && c != null && tickCount >= liftAt) {
            getNavigation().moveTo(c, 1.0);
            return;
        }
        super.approach(target, dist);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(PACKED, true);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Packed", packed());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(PACKED, !tag.contains("Packed") || tag.getBoolean("Packed"));
    }

    @Override
    protected double preferredRange() {
        return 2.8;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return gait(moving, "idle_shrug");
    }
}
