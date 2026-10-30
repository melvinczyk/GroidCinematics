package com.groid.cinematics.compat.roaring.kaizo;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import net.mcreator.roaring.entity.RoaringKnightEntity;
import net.mcreator.roaring.init.RoaringModParticleTypes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Locale;

/**
 * The Roaring Knight's second phase on the server: it waits for the Knight to come to half health, lets the attack in hand finish, and
 * changes it (220 ticks, its spawn animation); from then on the Knight is the Kaizo Knight. A tick of the Roaring mod's own procedures
 * runs for it, then this: the extra projectiles ({@link KaizoCombat}), the 1.7x pace, the parry, the Ultra Penumbra at 35%.
 */
public final class KaizoController {
    private static final String LAST_TARGET = "groidKaizoLastCombatTarget";
    private static final String HELD = "GroidCineHeld";

    private KaizoController() {}

    private static boolean live(LivingEntity e) {
        return e instanceof RoaringKnightEntity k && !k.level().isClientSide && k.isAlive() && CineConfig.on(CineConfig.KAIZO)
                && !k.getPersistentData().contains(HELD);
    }

    private static boolean dying(RoaringKnightEntity k) {
        return k.getEntityData().get(RoaringKnightEntity.RK_DYING);
    }

    // ---------------------------------------------------------------------------------------------------------------- the tick

    @SubscribeEvent
    public static void onTick(LivingEvent.LivingTickEvent event) {
        if (!live(event.getEntity())) return;
        RoaringKnightEntity k = (RoaringKnightEntity) event.getEntity();
        if (!(k.level() instanceof ServerLevel level)) return;
        CompoundTag s = KaizoPhase.state(k);
        if (dying(k)) {
            if (s.getBoolean(KaizoPhase.ULTRA_ACTIVE)) endUltra(k, s, false);
            s.putInt(KaizoPhase.ATTACK, 0);
            KaizoSync.update(k);
            return;
        }
        boolean phaseTwo = s.getInt(KaizoPhase.PHASE) >= 2;
        if (phaseTwo) disableOriginalStarWaves(k, s);

        LivingEntity target = k.getTarget();
        boolean hasTarget = target != null && target.isAlive() && k.distanceToSqr(target) <= 17424.0D;
        if (hasTarget) k.getPersistentData().putUUID(LAST_TARGET, target.getUUID());

        if (s.getInt(KaizoPhase.PARRY_TICKS) > 0) s.putInt(KaizoPhase.PARRY_TICKS, s.getInt(KaizoPhase.PARRY_TICKS) - 1);
        if (phaseTwo) KaizoCombat.maintainOwnedAttacks(k);

        if (phaseTwo && !s.getBoolean(KaizoPhase.TRANSFORMING) && k.getHealth() <= k.getMaxHealth() * 0.35F) {
            // near death the Kaizo Knight goes white (the Roaring mod's own powered skin)
            if (!"roaring_knight_power".equals(k.getTexture())) k.setTexture("roaring_knight_power");
            if (!s.getBoolean(KaizoPhase.ULTRA_USED) && k.tickCount % 100 == 0) {
                GroidCinematics.LOG.info("[cine] kaizo: low health, target={} ultraUsed=false", target);
            }
        }
        if (!phaseTwo && !s.getBoolean(KaizoPhase.QUEUED) && k.getHealth() <= k.getMaxHealth() * 0.5F) s.putBoolean(KaizoPhase.QUEUED, true);

        if (s.getBoolean(KaizoPhase.TRANSFORMING)) {
            tickTransformation(level, k, s);
        } else if (s.getBoolean(KaizoPhase.QUEUED) && !KaizoCombat.hasActiveOriginalAttack(k) && !s.getBoolean(KaizoPhase.ULTRA_ACTIVE)
                && s.getInt(KaizoPhase.PARRY_TICKS) <= 0) {
            beginTransformation(k, s);
            tickTransformation(level, k, s);
        } else if (s.getBoolean(KaizoPhase.ULTRA_ACTIVE)) {
            if (!hasTarget) {
                endUltra(k, s, false);
            } else {
                int steps = 1 + (consumeExtraStep(k) ? 1 : 0);
                for (int step = 0; step < steps; step++) {
                    s.putInt(KaizoPhase.ULTRA_TICKS, s.getInt(KaizoPhase.ULTRA_TICKS) + 1);
                    s.putInt(KaizoPhase.ATTACK, KaizoPhase.ATTACK_ULTRA_PENUMBRA);
                    s.putInt(KaizoPhase.ATTACK_TICK, s.getInt(KaizoPhase.ULTRA_TICKS));
                    if (KaizoCombat.tickUltra(k, s.getInt(KaizoPhase.ULTRA_TICKS))) {
                        endUltra(k, s, true);
                        break;
                    }
                }
            }
        } else if (phaseTwo) {
            tickStorm(level, k);
            if (!hasTarget) {
                syncAttackState(k, s);
            } else {
                stabilizeFlight(k, target);
                if (!s.getBoolean(KaizoPhase.ULTRA_USED) && k.getHealth() / k.getMaxHealth() <= 0.35F) {
                    s.putBoolean(KaizoPhase.ULTRA_USED, true);
                    s.putBoolean(KaizoPhase.ULTRA_ACTIVE, true);
                    s.putInt(KaizoPhase.ULTRA_TICKS, 0);
                    k.getPersistentData().putBoolean("star40Done", true);
                    GroidCinematics.LOG.info("[cine] kaizo: the Ultra Penumbra begins");
                    KaizoCombat.startUltra(k);
                }
                KaizoCombat.augmentOriginalAttack(k);
                KaizoCombat.tickPhaseTwoAcceleration(k);
                syncAttackState(k, s);
            }
        }
        KaizoSync.update(k);
    }

    /** 0.7 of a tick more per tick: the Knight lives 1.7 times as fast. */
    static boolean consumeExtraStep(RoaringKnightEntity k) {
        CompoundTag s = KaizoPhase.state(k);
        int tenths = s.getInt(KaizoPhase.SPEED_TENTHS) + 7;
        if (tenths < 10) {
            s.putInt(KaizoPhase.SPEED_TENTHS, tenths);
            return false;
        }
        s.putInt(KaizoPhase.SPEED_TENTHS, tenths - 10);
        return true;
    }

    public static LivingEntity lastTarget(RoaringKnightEntity k, ServerLevel level) {
        LivingEntity current = k.getTarget();
        if (current != null && current.isAlive() && !current.isRemoved()) return current;
        CompoundTag data = k.getPersistentData();
        if (!data.hasUUID(LAST_TARGET)) return null;
        Entity remembered = level.getEntity(data.getUUID(LAST_TARGET));
        if (remembered instanceof LivingEntity living && living.isAlive() && !living.isRemoved()) return living;
        data.remove(LAST_TARGET);
        return null;
    }

    // ------------------------------------------------------------------------------------------------------ the change

    private static void beginTransformation(RoaringKnightEntity k, CompoundTag s) {
        GroidCinematics.LOG.info("[cine] kaizo: the Roaring Knight changes at {}", k.blockPosition());
        s.putBoolean(KaizoPhase.QUEUED, false);
        s.putInt(KaizoPhase.T_TICKS, 0);
        s.putInt(KaizoPhase.PHASE, 2);
        s.putBoolean(KaizoPhase.TRANSFORMING, true);
        s.putInt(KaizoPhase.ATTACK, KaizoPhase.ATTACK_TRANSFORM);
        s.putInt(KaizoPhase.ATTACK_TICK, 0);
        s.putInt(KaizoPhase.PARRY_TICKS, 0);
        KaizoCombat.cancelAllOriginalAttacks(k);
        k.setNoAi(true);
        k.setNoGravity(true);
        k.setDeltaMovement(Vec3.ZERO);
        k.getPersistentData().putBoolean("isBusy", true);
        k.animationprocedure = "animation.roaring_knight.spawn";
        k.setAnimation("animation.roaring_knight.spawn");
    }

    private static void tickTransformation(ServerLevel level, RoaringKnightEntity k, CompoundTag s) {
        int t = s.getInt(KaizoPhase.T_TICKS) + 1;
        s.putInt(KaizoPhase.T_TICKS, t);
        s.putInt(KaizoPhase.ATTACK_TICK, t);
        k.setDeltaMovement(Vec3.ZERO);
        tickStorm(level, k);
        if (t == 10) sound(level, k, "entity.knight.stretch", 1.5F, 1.0F);
        if (t == 70) {
            sound(level, k, "entity.knight.roar", 1.5F, 1.0F);
            level.sendParticles((SimpleParticleType) RoaringModParticleTypes.SHOCKWAVE.get(), k.getX(), k.getY() + 1.0D, k.getZ(), 1, 0, 0, 0, 0);
            becomeKaizo(k);
        }
        if (t == 205) sound(level, k, "entity.knight.draw_sword", 2.0F, 1.0F);
        if (t >= KaizoPhase.TRANSFORM_TICKS) {
            s.putBoolean(KaizoPhase.TRANSFORMING, false);
            s.putInt(KaizoPhase.ATTACK, 0);
            s.putInt(KaizoPhase.ATTACK_TICK, 0);
            k.setNoAi(false);
            k.setNoGravity(true);
            k.getPersistentData().putBoolean("isBusy", false);
            k.animationprocedure = "empty";
            k.setAnimation("undefined");
        }
    }

    /** The Knight's skin and name (and so its boss bar) become the Kaizo Knight's. */
    private static void becomeKaizo(RoaringKnightEntity k) {
        k.setTexture("kaizo_knight");
        k.setCustomName(net.minecraft.network.chat.Component.translatable("entity.groidcinematics.kaizo_knight"));
        k.setCustomNameVisible(false);
    }

    /** The star waves of the Roaring mod are the first phase's; the second has the Ultra Penumbra instead. */
    private static void disableOriginalStarWaves(RoaringKnightEntity k, CompoundTag s) {
        CompoundTag data = k.getPersistentData();
        data.putBoolean("star70Done", true);
        data.putBoolean("star40Done", true);
        data.putBoolean("star5Done", true);
        if (!s.getBoolean(KaizoPhase.ULTRA_ACTIVE)) {
            data.putBoolean("preparingStarWave", false);
            data.putInt("starWavePrepTimer", 0);
            data.putBoolean("starWaveActive", false);
            data.putInt("starWaveTimer", 0);
        }
    }

    private static void endUltra(RoaringKnightEntity k, CompoundTag s, boolean completed) {
        GroidCinematics.LOG.info("[cine] kaizo: the Ultra Penumbra ends ({})", completed ? "completed" : "aborted");
        if (!completed) KaizoCombat.abortUltra(k);
        s.putBoolean(KaizoPhase.ULTRA_ACTIVE, false);
        s.putInt(KaizoPhase.ATTACK, 0);
        s.putInt(KaizoPhase.ATTACK_TICK, 0);
        k.setNoAi(false);
        k.setNoGravity(true);
        k.getPersistentData().putBoolean("isBusy", false);
        k.animationprocedure = "empty";
        k.setAnimation("undefined");
    }

    private static void tickStorm(ServerLevel level, RoaringKnightEntity k) {
        if (k.tickCount % 2 != 0) return;
        for (int i = 0; i < 14; i++) {
            double x = k.getX() + (k.getRandom().nextDouble() - 0.5D) * 32.0D;
            double y = k.getY() + 2.0D + k.getRandom().nextDouble() * 13.0D;
            double z = k.getZ() + (k.getRandom().nextDouble() - 0.5D) * 32.0D;
            level.sendParticles(KaizoParticles.BLIZZARD.get(), x, y, z, 1, 0, 0, 0, 0);
        }
    }

    private static void sound(ServerLevel level, RoaringKnightEntity k, String path, float volume, float pitch) {
        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("roaring", path));
        if (sound != null) level.playSound(null, k.blockPosition(), sound, SoundSource.HOSTILE, volume, pitch);
    }

    /** Held to a height just over its target while it is busy; never drifting up or down on its own. */
    private static void stabilizeFlight(RoaringKnightEntity k, LivingEntity target) {
        Vec3 movement = k.getDeltaMovement();
        if (k.getPersistentData().getBoolean("isBusy")) {
            double bob = Math.sin((double) (k.level().getGameTime() + (long) k.getId()) * 0.1D) * 0.05D;
            double error = target.getY() + 2.5D + bob - k.getY();
            double correctedY = k.getY() + Mth.clamp(error * 0.12D, -0.28D, 0.28D);
            if (Math.abs(error) > 0.02D) k.setPos(k.getX(), correctedY, k.getZ());
            movement = k.getDeltaMovement();
        }
        k.setDeltaMovement(movement.x, 0.0D, movement.z);
    }

    /** Which of the Roaring mod's attacks is running, as a number the clients can read (see {@link KaizoSync}), and its animation. */
    private static void syncAttackState(RoaringKnightEntity k, CompoundTag s) {
        CompoundTag data = k.getPersistentData();
        int attack, timer;
        if (data.getBoolean("crystalBarrageActive")) {
            attack = KaizoPhase.ATTACK_BARRAGE;
            timer = data.getInt("crystal_timer");
        } else if (data.getBoolean("prismRainActive")) {
            attack = KaizoPhase.ATTACK_PRISM_RAIN;
            timer = data.getInt("prismRainTimer");
        } else if (data.getBoolean("knifeDanceActive")) {
            attack = KaizoPhase.ATTACK_KNIFE_DANCE;
            timer = data.getInt("knifeDanceTimer");
        } else if (data.getBoolean("rappidCutActive")) {
            attack = KaizoPhase.ATTACK_RAPID_CUT;
            timer = data.getInt("rappidCutTimer");
        } else if (data.getBoolean("airCutActive")) {
            attack = KaizoPhase.ATTACK_AIR_CUT;
            timer = data.getInt("airCutTimer");
        } else if (data.getBoolean("homingPrismActive")) {
            attack = KaizoPhase.ATTACK_STAR_SHARD;
            timer = data.getInt("homing_timer");
        } else if (data.getBoolean("starWaveActive")) {
            attack = KaizoPhase.ATTACK_STAR_WAVE;
            timer = data.getInt("starWaveTimer");
        } else if (data.getBoolean("isSlashing")) {
            attack = KaizoPhase.ATTACK_MELEE;
            timer = data.getInt("slash_timer");
        } else {
            attack = 0;
            timer = 0;
        }
        s.putInt(KaizoPhase.ATTACK, attack);
        s.putInt(KaizoPhase.ATTACK_TICK, timer);
        syncAnimation(k, data, attack, timer);
    }

    private static void syncAnimation(RoaringKnightEntity k, CompoundTag data, int attack, int timer) {
        String animation = switch (attack) {
            case KaizoPhase.ATTACK_BARRAGE -> "animation.roaring_knight.point";
            case KaizoPhase.ATTACK_PRISM_RAIN, KaizoPhase.ATTACK_KNIFE_DANCE -> "animation.roaring_knight.summon";
            case KaizoPhase.ATTACK_RAPID_CUT, KaizoPhase.ATTACK_ULTRA_PENUMBRA -> "animation.roaring_knight.ultra_slash_prepare";
            case KaizoPhase.ATTACK_STAR_SHARD -> "animation.roaring_knight.prism_summon";
            case KaizoPhase.ATTACK_MELEE -> timer >= 20 ? "animation.roaring_knight.slash" : "animation.roaring_knight.slash_prepare";
            case KaizoPhase.ATTACK_STAR_WAVE -> "animation.roaring_knight.finale";
            case KaizoPhase.ATTACK_AIR_CUT -> airCutAnimation(k, timer, data);
            default -> "animation.roaring_knight.idle";
        };
        if (!animation.equals(data.getString("groidKaizoAnimation")) || data.getInt("groidKaizoAnimationAttack") != attack) {
            data.putString("groidKaizoAnimation", animation);
            data.putInt("groidKaizoAnimationAttack", attack);
            k.setAnimation(animation);
        }
    }

    private static String airCutAnimation(RoaringKnightEntity k, int timer, CompoundTag data) {
        String synced = k.getSyncedAnimation();
        if (data.getInt("groidKaizoAnimationAttack") == KaizoPhase.ATTACK_AIR_CUT
                && ("animation.roaring_knight.swing".equals(synced) || "animation.roaring_knight.swing2".equals(synced))) return synced;
        if (timer >= 20) return data.getBoolean("airCutNextIsFirstAnim") ? "animation.roaring_knight.swing2" : "animation.roaring_knight.swing";
        return "animation.roaring_knight.idle";
    }

    /** A Knight killed after its change leaves the Kaizo Knight's template (the armor's upgrade) with its other drops. */
    @SubscribeEvent
    public static void onDrops(net.minecraftforge.event.entity.living.LivingDropsEvent event) {
        if (!(event.getEntity() instanceof RoaringKnightEntity k) || k.level().isClientSide || !KaizoPhase.isPhaseTwo(k)) return;
        net.minecraft.world.item.Item template = com.groid.cinematics.gear.armor.GroidArmors.template("kaizo");
        if (template != null) event.getDrops().add(new net.minecraft.world.entity.item.ItemEntity(k.level(), k.getX(), k.getY() + 0.5, k.getZ(), new ItemStack(template)));
    }

    @SubscribeEvent
    public static void onStartTracking(net.minecraftforge.event.entity.player.PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof RoaringKnightEntity k && event.getEntity() instanceof net.minecraft.server.level.ServerPlayer p) KaizoSync.startTracking(k, p);
    }

    // ----------------------------------------------------------------------------------------------------------- the damage

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onAttack(LivingAttackEvent event) {
        if (!live(event.getEntity()) || !KaizoPhase.isPhaseTwo(event.getEntity())) return;
        RoaringKnightEntity k = (RoaringKnightEntity) event.getEntity();
        if (dying(k)) return;
        CompoundTag s = KaizoPhase.state(k);
        DamageSource source = event.getSource();
        if (source.is(net.minecraft.world.damagesource.DamageTypes.GENERIC_KILL)) return;
        // the change, the Rapid Cut and an Infinity hit cannot be hurt
        if (s.getBoolean(KaizoPhase.TRANSFORMING) || s.getInt(KaizoPhase.ATTACK) == KaizoPhase.ATTACK_RAPID_CUT || isInfinityDamage(source)) {
            event.setCanceled(true);
            return;
        }
        if (s.getInt(KaizoPhase.PARRY_TICKS) > 0) {
            parryFeedback(k);
            event.setCanceled(true);
            return;
        }
        if (k.getRandom().nextFloat() < KaizoPhase.PARRY_CHANCE) {
            s.putInt(KaizoPhase.PARRY_TICKS, 20);
            parryFeedback(k);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!live(event.getEntity()) || !KaizoPhase.isPhaseTwo(event.getEntity())) return;
        RoaringKnightEntity k = (RoaringKnightEntity) event.getEntity();
        // a blow of more than 30 lands as 15 to 30
        if (event.getAmount() > 30.0F) event.setAmount(15.0F + k.getRandom().nextFloat() * 15.0F);
        // the Infinity gear cannot bring the Knight lower while it is near
        if (hasNearbyInfinityEquipmentUser(k)) event.setCanceled(true);
    }

    private static void parryFeedback(RoaringKnightEntity k) {
        if (!(k.level() instanceof ServerLevel level)) return;
        CompoundTag data = k.getPersistentData();
        if (data.getInt("groidKaizoLastParrySoundTick") == k.tickCount) return;
        data.putInt("groidKaizoLastParrySoundTick", k.tickCount);
        KaizoEffects.parry(level, k);
    }

    private static boolean isInfinityDamage(DamageSource source) {
        if (source == null) return false;
        if (source.getMsgId().toLowerCase(Locale.ROOT).contains("infinity")) return true;
        Entity direct = source.getDirectEntity();
        if (direct != null) {
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(direct.getType());
            if (id != null && id.getPath().contains("infinity_spell")) return true;
            if (direct.getPersistentData().contains("BielGGInfinitySpell")) return true;
        }
        return source.getEntity() instanceof LivingEntity attacker && holdsInfinityEquipment(attacker);
    }

    private static boolean hasNearbyInfinityEquipmentUser(RoaringKnightEntity k) {
        return k.level() instanceof ServerLevel level
                && !level.getEntitiesOfClass(Player.class, k.getBoundingBox().inflate(12.0D), KaizoController::holdsInfinityEquipment).isEmpty();
    }

    private static boolean holdsInfinityEquipment(LivingEntity living) {
        for (ItemStack stack : living.getAllSlots()) {
            if (stack.isEmpty()) continue;
            ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
            if (id != null && "avaritia".equals(id.getNamespace()) && id.getPath().contains("infinity")) return true;
        }
        return false;
    }

    // ---------------------------------------------------------------------------------------------- what it does to others

    /** The second phase's hits ignore invulnerability frames. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void bypassIframes(LivingAttackEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim instanceof RoaringKnightEntity || !KaizoPhase.isKaizoDamage(event.getSource(), victim)) return;
        victim.invulnerableTime = 0;
        victim.hurtTime = 0;
        victim.hurtDuration = 0;
    }

    /** Roaring's own attack damage for the Knight: the number its spell damage (5 to 18) was written against. */
    static final float REF_ATTACK = 20F;

    /**
     * ...and hurt three times as much. Its spells (written numbers, not its attack) also times its live attack damage (the pack's datapack) over
     * {@link #REF_ATTACK}, never under once; its own blows already come from attack damage and are only tripled.
     */
    @SubscribeEvent
    public static void tripleDamage(LivingHurtEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide || victim instanceof RoaringKnightEntity || !KaizoPhase.isKaizoDamage(event.getSource(), victim)) return;
        float scale = 1F;
        if (!event.getSource().is(DamageTypes.MOB_ATTACK) && knight(event.getSource()) instanceof RoaringKnightEntity k)
            scale = Math.max(1F, (float) k.getAttributeValue(Attributes.ATTACK_DAMAGE) / REF_ATTACK);
        event.setAmount(event.getAmount() * 3.0F * scale);
    }

    /** The Knight behind a blow: the source's owner, or the owner a projectile carries. */
    private static Entity knight(DamageSource source) {
        if (source.getEntity() instanceof RoaringKnightEntity k) return k;
        Entity direct = source.getDirectEntity();
        if (direct == null || !(direct.level() instanceof ServerLevel level) || !direct.getPersistentData().hasUUID("ownerUUID")) return null;
        return level.getEntity(direct.getPersistentData().getUUID("ownerUUID"));
    }
}
