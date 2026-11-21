package com.groid.cinematics.compat.bfb.helvar;

import com.groid.cinematics.gear.armor.power.Powers;
import com.groid.cinematics.helvar.army.SoulFx;
import com.groid.cinematics.gear.weapon.WeaponArt;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * <b>Helvar's sword</b> (Block Factory's Bosses' own drop), as he wields it: in steel, as the Lord of the Nether and the Undead fight with
 * it, and lit with souls, as the Echo does (his phase 2 blade). Swap hands (F) turns it from one to the other.
 * <ul>
 * <li>Steel, <b>Rending Fissure</b>: the sword raised in both hands and driven into the floor; the floor splits ahead of it, soul fire
 * erupting along the line.</li>
 * <li>Steel, <b>Leaping Ruin</b> (sneak): the Undead's leap: up and forward, and down sword first; a ring of soul fire rolls out over the
 * floor from where it lands (whatever is standing on the floor is burned by it).</li>
 * <li>Soul, <b>Soul Blades</b>: three soul blades hang over the holder, turned on their marks, and are thrown one after another.</li>
 * <li>Soul, <b>Spectral Lance</b> (sneak): the Echo's thrust runs on as a lance of souls, through everything on the line ahead.</li>
 * <li>Always: steel blows stagger; soul blows drink (a share of each mends the holder).</li>
 * </ul>
 * The shapes are those of his own fight ({@link HelvarAttacks}), drawn by {@link SoulFx}; what they strike is the holder's foes.
 */
public final class HelvarSwordArt extends WeaponArt {
    public static final int STEEL = 0, SOUL = 1;

    @Override
    public int forms() {
        return 2;
    }

    @Override
    public int cooldown(int form, int move) {
        if (form == STEEL) return move == 0 ? 120 : 240;
        return move == 0 ? 100 : 200;
    }

    @Override
    public boolean use(ServerPlayer p, ItemStack weapon, int form, int move, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        if (form == STEEL) return move == 0 ? fissure(level, p) : leap(level, p, u);
        return move == 0 ? blades(level, p) : lance(level, p);
    }

    @Override
    public void formed(ServerPlayer p, ItemStack weapon, int form) {
        ServerLevel level = p.serverLevel();
        Powers.anim(p, "helvar_sword_form");
        Vec3 hand = p.getEyePosition().add(p.getLookAngle().scale(0.8)).add(0, -0.4, 0);
        if (form == SOUL) {
            // the souls come into the blade
            SoulFx.spawn(level, SoulFx.BURST, hand, 14, 0.8F, 0, 0);
            SoulFx.follow(level, SoulFx.ORBIT, p, 24, 1.2F, 6);
            level.playSound(null, p.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 2F, 0.6F);
            level.playSound(null, p.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.7F, 1.4F);
        } else {
            // and go out of it
            SoulFx.spawn(level, SoulFx.BURST, hand, 10, 0.5F, 0, 0);
            level.playSound(null, p.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.7F, 1.2F);
            level.playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.PLAYERS, 1F, 0.7F);
        }
    }

    @Override
    public float strike(ServerPlayer p, ItemStack weapon, int form, LivingEntity v, float amount) {
        if (form == SOUL) {
            p.heal(amount * 0.12F);
            SoulFx.stream(p.serverLevel(), v, p, 12);
        } else if (p.getAttackStrengthScale(0.5F) > 0.9F) {
            v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2, false, false));
        }
        return amount;
    }

    // ------------------------------------------------------------------ steel

    /** The sword comes down at tick 10; the split runs out from it, a step every two ticks. */
    private static boolean fissure(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "helvar_sword_rend");
        Powers.sound(level, p.position(), "block_factorys_bosses:entity.knight.heavy_attack", 1.2F, 1F);
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 16, 3, false, false));
        Vec3 fwd = Vec3.directionFromRotation(0, p.getYRot());
        Vec3 from = p.position();
        Powers.at(p, 10, () -> {
            Set<UUID> hit = new HashSet<>();
            Vec3 floor = Powers.floor(level, from.add(fwd.scale(1.5)));
            level.playSound(null, BlockPos.containing(floor), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1F, 0.7F);
            Powers.shake(level, floor, 10, 0.7F, 10);
            int reach = 0;
            for (int k = 0; k < 9; k++) {
                Vec3 at = Powers.floor(level, from.add(fwd.scale(2.5 + k * 1.8)));
                if (Math.abs(at.y - floor.y) > 3) break;
                reach = k;
                Powers.at(p, 2 + k * 2, () -> {
                    level.playSound(null, BlockPos.containing(at), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.8F, 0.5F);
                    for (LivingEntity v : Powers.foes(p, at, 1.8, 2.5)) if (hit.add(v.getUUID())) Powers.hit(p, v, 15F, at, 0.2, 0.75);
                });
            }
            SoulFx.spawn(level, SoulFx.FISSURE, floor, 2 + 2 * reach + 30, 1, (float) (1 + 1.8 * reach), p.getYRot());
        });
        return true;
    }

    /** Up and forward; down sword first, the ring of soul fire rolling out from where it lands. */
    private static boolean leap(ServerLevel level, ServerPlayer p, Powers.Use u) {
        if (!p.onGround()) return false;
        Powers.anim(p, "helvar_sword_leap");
        Powers.sound(level, p.position(), "block_factorys_bosses:entity.knight.jumpspin_1", 1F, 1F);
        Vec3 fwd = Vec3.directionFromRotation(0, p.getYRot());
        Powers.at(p, 4, () -> {
            p.setDeltaMovement(fwd.x * 1.1, 0.95, fwd.z * 1.1);
            p.hurtMarked = true;
            u.data.put("helvarLeap", level.getGameTime());
        });
        u.noFallUntil = level.getGameTime() + 100;
        return true;
    }

    @Override
    public void held(ServerPlayer p, ItemStack weapon, int form, Powers.Use u) {
        Long up = u.get("helvarLeap");
        if (up == null) return;
        ServerLevel level = p.serverLevel();
        long since = level.getGameTime() - up;
        Powers.noKick(p);
        if (since == 9) {
            // the top of it: down, sword first
            p.setDeltaMovement(p.getDeltaMovement().x * 0.5, -1.4, p.getDeltaMovement().z * 0.5);
            p.hurtMarked = true;
        }
        // landed: it has been off the ground (the server may not have seen it leave yet), and is on it again
        if (!p.onGround()) u.data.put("helvarAir", true);
        if (since > 9 && (p.onGround() && u.data.containsKey("helvarAir") || since > 60)) {
            u.data.remove("helvarLeap");
            u.data.remove("helvarAir");
            land(level, p);
        }
    }

    private static void land(ServerLevel level, ServerPlayer p) {
        Vec3 c = Powers.floor(level, p.position());
        Powers.anim(p, "helvar_sword_land");
        Powers.sound(level, c, "block_factorys_bosses:entity.knight.jumpspin_3", 1.2F, 1F);
        level.playSound(null, BlockPos.containing(c), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.3F, 0.6F);
        Powers.shake(level, c, 14, 0.9F, 14);
        for (LivingEntity v : Powers.foes(p, c, 2.5, 2)) Powers.hit(p, v, 14F, c, 0.9, 0.5);
        int reach = 12;
        Set<UUID> hit = new HashSet<>();
        SoulFx.spawn(level, SoulFx.WAVE, c, reach + 4, 1, reach, 0);
        for (int k = 0; k <= reach; k++) {
            double r = 1.5 + k * 0.9;
            Powers.at(p, k, () -> {
                for (LivingEntity v : Powers.foes(p, c, r + 0.8, 1.6)) {
                    double d = v.position().subtract(c).horizontalDistance();
                    if (d < r - 0.8 || !v.onGround() || !hit.add(v.getUUID())) continue;
                    Powers.hit(p, v, 10F, c, 0.5, 0.55);
                }
            });
        }
    }

    // ------------------------------------------------------------------ soul

    /** The blades come up over the holder; each is thrown at tick 10, 13, 16. */
    private static boolean blades(ServerLevel level, ServerPlayer p) {
        List<LivingEntity> marks = new ArrayList<>();
        LivingEntity aimed = Powers.aimed(p, 32);
        if (aimed != null) marks.add(aimed);
        for (LivingEntity v : Powers.foes(p, p.position(), 24, 8))
            if (!marks.contains(v) && p.hasLineOfSight(v)) marks.add(v);
        marks.sort((a, b) -> a == aimed ? -1 : b == aimed ? 1 : Double.compare(a.distanceToSqr(p), b.distanceToSqr(p)));
        Powers.anim(p, "helvar_sword_blades");
        level.playSound(null, p.blockPosition(), SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 2F, 0.5F);
        for (int i = 0; i < 3; i++) {
            LivingEntity v = marks.isEmpty() ? null : marks.get(i % marks.size());
            double a = (i - 1) * 0.6;
            Vec3 start = p.position().add(Vec3.directionFromRotation(0, p.getYRot() + 90).scale(Math.sin(a) * 1.6)).add(0, 2.9 + Math.cos(a) * 0.4, 0);
            Vec3 dir = v != null ? v.getBoundingBox().getCenter().subtract(start).normalize() : p.getLookAngle();
            int hover = 10 + i * 3;
            SoulFx fx = SoulFx.blade(level, start, dir.scale(1.4), hover + 32);
            fx.setParam(hover);
            Powers.at(p, hover, () -> {
                level.playSound(null, BlockPos.containing(start), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.4F, 0.6F);
                fly(level, p, fx, start, dir, 0);
            });
        }
        return true;
    }

    /** One soul blade in flight: 1.4 blocks a tick, until it strikes something or a wall, or has gone 40 blocks. */
    private static void fly(ServerLevel level, ServerPlayer p, SoulFx fx, Vec3 at, Vec3 dir, int step) {
        Vec3 next = at.add(dir.scale(1.4));
        if (step > 28 || !level.getBlockState(BlockPos.containing(next)).getCollisionShape(level, BlockPos.containing(next)).isEmpty()) {
            fx.discard();
            SoulFx.spawn(level, SoulFx.BURST, at, 12, 0.6F, 0, 0);
            return;
        }
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, next).inflate(0.8), v -> Powers.isFoe(p, v))) {
            Powers.hit(p, v, 11F, at, 0.4, 0.2);
            p.heal(1.5F);
            fx.discard();
            SoulFx.spawn(level, SoulFx.BURST, next, 14, 0.9F, 0, 0);
            return;
        }
        Powers.at(p, 1, () -> fly(level, p, fx, next, dir, step + 1));
    }

    /** Drawn back, then the thrust at tick 8: the lance shows along the line and strikes through it at tick 12. */
    private static boolean lance(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "helvar_sword_lance");
        Powers.sound(level, p.position(), "block_factorys_bosses:entity.knight.thrust", 1.2F, 1F);
        // level, as his lance is drawn
        Vec3 fwd = Vec3.directionFromRotation(0, p.getYRot());
        Vec3 from = p.position().add(0, 1.2, 0);
        double len = 1;
        while (len < 20 && level.getBlockState(BlockPos.containing(from.add(fwd.scale(len + 0.5)))).getCollisionShape(level, BlockPos.containing(from.add(fwd.scale(len + 0.5)))).isEmpty()) len += 0.5;
        double reach = len;
        Vec3 dir = fwd;
        float yaw = p.getYRot();
        Powers.at(p, 8, () -> {
            SoulFx.spawn(level, SoulFx.LANCE, from, 14, 4, (float) reach, yaw);      // struck through 4 ticks on, as it hits
            p.setDeltaMovement(p.getDeltaMovement().add(dir.multiply(0.6, 0, 0.6)));
            p.hurtMarked = true;
        });
        Powers.at(p, 12, () -> {
            Set<UUID> hit = new HashSet<>();
            level.playSound(null, p.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_3, SoundSource.PLAYERS, 1.6F, 0.6F);
            for (double k = 1; k <= reach; k += 0.5) {
                Vec3 at = from.add(dir.scale(k));
                for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(1.0), v -> Powers.isFoe(p, v)))
                    if (hit.add(v.getUUID()) && Powers.hit(p, v, 18F, p.position(), 0.9, 0.2)) {
                        p.heal(2F);
                        SoulFx.spawn(level, SoulFx.BURST, v.getBoundingBox().getCenter(), 12, 0.7F, 0, 0);
                    }
            }
        });
        return true;
    }
}
