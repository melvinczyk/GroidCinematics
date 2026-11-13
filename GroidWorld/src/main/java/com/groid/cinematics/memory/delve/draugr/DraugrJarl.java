package com.groid.cinematics.memory.delve.draugr;

import com.groid.cinematics.added.mebahel.draugr.entity.ModEntities;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.ArrayList;
import java.util.List;

/**
 * Draugr Jarl (Draugr Barrow miniboss, on the Draugr Wight): a barrow-king with an ebony axe in each hand. Chops that chain hand to hand, a cross
 * cleave, an axe hook that drags you in and knocks your shield down, the war horn (two of his dead rise to it, once a fight, and the dead near him
 * take heart), and the shieldwall: his dead form up in front of him and he fights over them. Answer: flank the wall; kill the wall and he staggers.
 */
public class DraugrJarl extends Barrow {
    private boolean hornBlown;
    private final List<Integer> wall = new ArrayList<>();
    private int wallUntil;

    public DraugrJarl(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("chop", "chop_r", 20, 10, 0, 3.8, 7, false, e -> true, (tg, t) -> chop(tg, t, "chop_l"));
        move("chop_l", "chop_l", 20, 10, 0, 3.8, 0, false, e -> true, (tg, t) -> chop(tg, t, "chop"));
        move("cross_cleave", "cross_cleave", 25, 80, 0, 4.2, 4, true, e -> true, (tg, t) -> {
            if (t < 8) track(tg);
            if (t == 9) sound(ModSounds.WEAPON_SWORD_SLASH_RING, 1.3f, 0.75f);
            if (t == 12) {
                fx("cleave", position(), facing(), 1.3);
                sound(ModSounds.WEAPON_SWORD_IMPACT, 1.4f, 0.8f);
                for (LivingEntity e : arc(4.2, 60)) if (strike(e, dmg() * 1.4f, 1.2)) chill(e, 60, 1);
            }
        });
        move("axe_hook", "axe_hook", 26, 120, 2, 4.8, 3, true, e -> true, (tg, t) -> {
            if (t < 7) track(tg);
            if (t == 9) {
                sound(ModSounds.SWING, 1.2f, 0.7f);
                for (LivingEntity e : arc(4.8, 25)) {
                    if (!strike(e, dmg() * 0.7f, 0)) continue;
                    Vec3 in = position().subtract(e.position()).multiply(1, 0, 1).normalize().scale(1.1);
                    e.push(in.x, 0.25, in.z);                                 // dragged in onto the next blow
                    e.hurtMarked = true;
                    if (e instanceof Player p && p.isBlocking()) p.disableShield(true);
                }
            }
            if (t == 20 && tg != null && distanceTo(tg) < 3.8) {
                stopMove();
                start("chop", tg);
            }
        });
        move("horn_call", "horn_call", 52, 500, 0, 64, 5, true, e -> !hornBlown, (tg, t) -> {
            if (t == 14) {
                hornBlown = true;
                sound(SoundEvents.RAID_HORN.value(), 3, 0.7f);
                fx("horn", position(), null, 1.2);
                for (int i = 0; i < 2; i++) raise(i == 0 ? -1 : 1);
                for (Mob m : level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(12), m -> m != this && friend(m)))
                    m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 240, 0));
            }
        });
        move("shieldwall", "shieldwall", 30, 360, 0, 16, 4, true, e -> allies(12).size() >= 1, (tg, t) -> {
            if (t == 12 && tg != null) {
                sound(ModSounds.DRAUGR_TAUNT_2, 2, 0.8f);
                wall.clear();
                Vec3 to = tg.position().subtract(position()).multiply(1, 0, 1).normalize();
                Vec3 side = new Vec3(-to.z, 0, to.x);
                int k = 0;
                for (Mob m : allies(12)) {
                    if (k >= 2) break;
                    Vec3 spot = position().add(to.scale(2.2)).add(side.scale(k == 0 ? -1.1 : 1.1));
                    m.getNavigation().moveTo(spot.x, spot.y, spot.z, 1.2);
                    m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 1));
                    wall.add(m.getId());
                    k++;
                }
                wallUntil = tickCount + 200;
            }
        });
        move("intro", "intro", 48, 0, 0, 64, 0, true, e -> true, (tg, t) -> {
            if (t == 12) fx("horn", position(), null, 0.6);
        });
        cool("horn_call", 200);
        cool("shieldwall", 160);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 240).add(Attributes.ARMOR, 12).add(Attributes.ARMOR_TOUGHNESS, 4)
                .add(Attributes.ATTACK_DAMAGE, 10).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.FOLLOW_RANGE, 40)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
    }

    /** A chop on the strike frame (0.5 s), then often the other hand, re-aimed at where you went. */
    private void chop(LivingEntity tg, int t, String other) {
        if (t < 8) track(tg);
        if (t == 10) {
            fx("cleave", position(), facing(), 1.0);
            sound(ModSounds.WEAPON_SWORD_SLASH, 1, 0.85f + random.nextFloat() * 0.2f);
            for (LivingEntity e : arc(3.8, 40)) if (strike(e, dmg(), 0.7)) chill(e, 30, 0);
        }
        if (t == 18 && tg != null && distanceTo(tg) < 3.8 && random.nextFloat() < 0.6f) {
            stopMove();
            start(other, tg);
        }
    }

    private List<Mob> allies(double r) {
        return level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(r), m -> m != this && m.isAlive() && friend(m) && !(m instanceof Barrow));
    }

    /** One of the barrow's dead pulls itself out of the floor beside him. */
    private void raise(int side) {
        if (!(level() instanceof ServerLevel s) || ModEntities.DRAUGR == null) return;
        Mob d = ModEntities.DRAUGR.create(s);
        if (d == null) return;
        Vec3 f = facing();
        Vec3 at = position().add(new Vec3(-f.z, 0, f.x).scale(2.0 * side)).add(f.scale(0.5));
        d.moveTo(at.x, at.y, at.z, getYRot(), 0);
        DifficultyInstance di = s.getCurrentDifficultyAt(blockPosition());
        d.finalizeSpawn(s, di, MobSpawnType.MOB_SUMMONED, null, null);
        d.setTarget(getTarget());
        s.addFreshEntity(d);
        fx("slam", at, null, 0.6);
        sound(ModSounds.MUMMY_SPAWN, 1.2f, 0.8f);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || wall.isEmpty()) return;
        boolean up = false;
        for (int id : wall) if (level().getEntity(id) instanceof Mob m && m.isAlive()) up = true;
        if (!up) {                                                             // the wall fell before its time: he reels
            wall.clear();
            if (tickCount < wallUntil) stagger(getTarget());
        } else if (tickCount >= wallUntil) wall.clear();
    }

    /** Behind his wall, shots from in front of him glance off it. */
    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (!wall.isEmpty() && src.getDirectEntity() instanceof Projectile p) {
            Vec3 from = p.position().subtract(position()).multiply(1, 0, 1);
            if (from.lengthSqr() > 0.01 && from.normalize().dot(facing()) > 0.3) amount *= 0.25f;
        }
        return super.hurt(src, amount);
    }

    @Override
    protected double preferredRange() {
        return 3.0;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return gait(moving, "idle_survey");
    }
}
