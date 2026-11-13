package com.groid.cinematics.memory.delve.draugr;

import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.UUID;

/**
 * Skull Herald (Draugr Barrow miniboss, on the Skeleton Warrior): a champion with an Ancient Nord sword in each hand. Slashes that chain hand to
 * hand, a three-blow cross, a spinning cleave. At half health its head comes off and becomes a foe of its own ({@link HeraldHead}). The body is
 * then blind: it strikes wide where it last heard you (running, jumping, hitting, drinking all make noise; sneaking does not), and the head's
 * call tells it where you are. Kill the head and the body goes berserk (it sees again, faster, takes more harm); kill the body first and the
 * head flies off to take over one of the barrow's Skeleton Warriors.
 */
public class SkullHerald extends Barrow {
    private static final EntityDataAccessor<Boolean> HEADLESS = SynchedEntityData.defineId(SkullHerald.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> BERSERK = SynchedEntityData.defineId(SkullHerald.class, EntityDataSerializers.BOOLEAN);
    private static final UUID FURY = UUID.fromString("5b0c7a8e-2f61-4b8e-9a63-0f7c9a1d2e45");
    private int headId = -1;
    private Vec3 heard;
    private int heardAt = -999;

    public SkullHerald(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("slash", "slash_r", 18, 8, 0, 3.8, 7, false, e -> sees(), (tg, t) -> slash(tg, t, "slash_l"));
        move("slash_l", "slash_l", 18, 8, 0, 3.8, 0, false, e -> sees(), (tg, t) -> slash(tg, t, "slash"));
        move("twin_cross", "twin_cross", 32, 90, 0, 4, 4, true, e -> sees(), (tg, t) -> {
            if (t < 6) track(tg);
            if (t == 8 || t == 15 || t == 23) {
                if (tg != null) turnTowards(tg.position(), 25);
                dashTowards(facing(), 0.35);
                fx("cleave", position(), facing(), 1.0);
                sound(ModSounds.WEAPON_SWORD_SLASH, 1, 0.9f + t * 0.01f);
                for (LivingEntity e : arc(3.8, 60)) if (strike(e, dmg() * 0.75f, 0.5)) chill(e, 20, 0);
            }
        });
        move("spin_cleave", "spin_cleave", 29, 120, 0, 3.6, 3, true, e -> sees(), (tg, t) -> {
            if (t >= 9 && t <= 21 && (t - 9) % 4 == 0) {
                sound(ModSounds.WEAPON_SWORD_SLASH_RING, 1, 0.8f + t * 0.02f);
                if (t == 13) fx("cleave", position(), facing(), 1.2);
                hitAround(position(), 3.4, dmg() * 0.6f, 0.8);
            }
        });
        move("decapitate", "decapitate", 32, 0, 0, 64, 0, true, e -> true, (tg, t) -> {
            if (t == 6) sound(ModSounds.SKELETON_WARRIOR_HURT_3, 2, 0.6f);
            if (t == 16) loseHead(tg);
        });
        move("blind_swing", "blind_swing", 24, 14, 0, 64, 6, true, e -> blind() && heard != null && distanceToSqr(heard) < 16, (tg, t) -> {
            if (t < 9 && heard != null) turnTowards(heard, 14);
            if (t == 10) {
                fx("cleave", position(), facing(), 1.3);
                sound(ModSounds.WEAPON_SWORD_SLASH_RING, 1.3f, 0.7f);
                for (LivingEntity e : arc(4.0, 120)) strike(e, dmg() * 1.1f, 1.0);
            }
        });
        move("blind_listen", "blind_listen", 60, 40, 0, 64, 3, true, e -> blind() && tickCount - heardAt > 50, (tg, t) -> {
            if (heard != null) turnTowards(heard, 2);
        });
        move("intro", "intro", 48, 0, 0, 64, 0, true, e -> true, (tg, t) -> {
            if (t == 10) sound(ModSounds.WEAPON_SWORD_BLOCK, 1.5f, 0.7f);                 // the blades crossed
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 230).add(Attributes.ARMOR, 10).add(Attributes.ARMOR_TOUGHNESS, 2)
                .add(Attributes.ATTACK_DAMAGE, 10).add(Attributes.MOVEMENT_SPEED, 0.26).add(Attributes.FOLLOW_RANGE, 40)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6);
    }

    public boolean headless() {
        return entityData.get(HEADLESS);
    }

    public boolean berserk() {
        return entityData.get(BERSERK);
    }

    private boolean blind() {
        return headless() && !berserk();
    }

    private boolean sees() {
        return !blind();
    }

    private void slash(LivingEntity tg, int t, String other) {
        if (t < 6) track(tg);
        if (t == 8) {
            fx("cleave", position(), facing(), 0.9);
            sound(ModSounds.WEAPON_SWORD_SLASH, 1, 1);
            for (LivingEntity e : arc(3.8, 70)) if (strike(e, dmg(), 0.6)) chill(e, 20, 0);
        }
        if (t == 15 && tg != null && distanceTo(tg) < 3.8 && random.nextFloat() < 0.6f) {
            stopMove();
            start(other, tg);
        }
    }

    private void loseHead(LivingEntity tg) {
        entityData.set(HEADLESS, true);
        if (!(level() instanceof ServerLevel s)) return;
        HeraldHead h = DraugrFoes.HERALD_HEAD.get().create(s);
        if (h == null) return;
        Vec3 at = position().add(0, getBbHeight() * 0.9, 0);
        h.moveTo(at.x, at.y, at.z, getYRot(), 0);
        h.setBody(this);
        h.setTarget(tg);
        h.setDeltaMovement(facing().scale(-0.2).add(0, 0.45, 0));
        s.addFreshEntity(h);
        headId = h.getId();
        fx("wraith_smoke", at, null, 0.6);
        if (tg != null) reveal(tg.position(), 0);
    }

    /** Where it thinks you are: told by a noise you made or by its head. */
    void reveal(Vec3 at, int hold) {
        heard = at;
        heardAt = tickCount + hold;
    }

    /** The head is gone for good: the body sees again (it is all rage now), faster, and takes more harm. */
    void headDied() {
        if (berserk() || !isAlive()) return;
        entityData.set(BERSERK, true);
        sound(ModSounds.DRAUGR_TAUNT_2, 2, 0.6f);
        var speed = getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(FURY) == null)
            speed.addPermanentModifier(new AttributeModifier(FURY, "herald fury", 0.4, AttributeModifier.Operation.MULTIPLY_BASE));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (!headless() && !busy() && getHealth() <= getMaxHealth() * 0.5f && getTarget() != null) start("decapitate", getTarget());
        LivingEntity tg = getTarget();
        if (blind() && tg != null && distanceTo(tg) < 18) {
            boolean noisy = !tg.isShiftKeyDown() && (tg.isSprinting() || tg.swinging || tg.getDeltaMovement().horizontalDistanceSqr() > 0.004
                    || !tg.onGround() || tg.isUsingItem());
            if (noisy) reveal(tg.position(), 0);
        }
    }

    /** Blind, it walks to where it last heard you, not to you. */
    @Override
    protected void approach(LivingEntity target, double dist) {
        if (!blind()) {
            super.approach(target, dist);
            return;
        }
        if (heard != null && distanceToSqr(heard) > 6) getNavigation().moveTo(heard.x, heard.y, heard.z, 0.9);
        else getNavigation().stop();
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if ("decapitate".equals(doing())) return false;
        if (berserk()) amount *= 1.3f;
        if (src.getEntity() instanceof Player p && headless()) reveal(p.position(), 0);   // a blow tells it where you stand
        return super.hurt(src, amount);
    }

    @Override
    public void die(DamageSource src) {
        super.die(src);
        if (level().getEntity(headId) instanceof HeraldHead h && h.isAlive()) h.orphan();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(HEADLESS, false);
        entityData.define(BERSERK, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Headless", headless());
        tag.putBoolean("Berserk", berserk());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(HEADLESS, tag.getBoolean("Headless"));
        entityData.set(BERSERK, tag.getBoolean("Berserk"));
    }

    @Override
    protected String deathAnim() {
        return headless() ? "death_headless" : "death";
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return headless() ? null : ModSounds.SKELETON_WARRIOR_AMBIENT_1;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return ModSounds.SKELETON_WARRIOR_HURT_2;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SKELETON_WARRIOR_DEATH_1;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        if (berserk()) return raw(moving ? "berserk" : "blind_listen");
        if (headless()) return raw(moving ? "headless_walk" : "blind_listen");
        return gait(moving, "idle_tap");
    }

    /** Its flinch has a headless version (the head stays gone); headless, it reels listening. */
    @Override
    protected String clip(String anim) {
        if (!headless()) return anim;
        return switch (anim) {
            case "hurt" -> "hurt_headless";
            case "stagger" -> "blind_listen";
            default -> anim;
        };
    }
}
