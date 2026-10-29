package com.groid.cinematics.compat.azazel;

import com.groid.cinematics.helvar.clone.SoulClone;
import com.groid.cinematics.openhand.mob.OccultMob;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * A player made again out of gem dust by Azazel for his trial ({@link AzazelTrial}): their armour and offhand, their best weapon (not
 * whatever was in their hand: {@link CloneWeapons#best}), every attribute they have this moment ({@link #stats}), the curios and relics they
 * wear ({@link CloneCurios}) and their effects; then ten times their health, five times their armour and Resistance IV. Only ever its own
 * player: nothing else is its target, nothing else can hurt it, and it hurts nothing else. It drops nothing and is not saved.
 * <p>It fights as a player does ({@link Duel}): sprints at them and sprint-jumps the gap, circles them between swings, swings only at full
 * strength, its weapon's Better Combat attacks in combo order with their own reach, timing and animations (its renderer plays them),
 * jumps into some swings for the critical, raises its shield between swings and lowers it to swing, draws a bow and lets fly at full draw,
 * and uses its Simply Swords weapon's powers, the right-click one included.
 */
public class GemCopy extends SoulClone {
    /** Gem dust's own colours (Apotheosis's gem_dust.png, as Paimon's second shape): indigo, periwinkle, blush. */
    static final DustParticleOptions INDIGO = new DustParticleOptions(new Vector3f(36 / 255F, 41 / 255F, 163 / 255F), 1.2F),
            PERIWINKLE = new DustParticleOptions(new Vector3f(137 / 255F, 130 / 255F, 194 / 255F), 1.2F),
            BLUSH = new DustParticleOptions(new Vector3f(231 / 255F, 198 / 255F, 197 / 255F), 1.0F);
    private static final UUID HEALTH = UUID.fromString("7c1d4a52-90b3-4f0e-a8c2-3b6e1d9f4a01"), ARMOR = UUID.fromString("7c1d4a52-90b3-4f0e-a8c2-3b6e1d9f4a02"),
            SPEED = UUID.fromString("7c1d4a52-90b3-4f0e-a8c2-3b6e1d9f4a03");
    /** Its sprint over its walk (a player's, the sprint modifier); and how fast it is to be over the player's walk (a sprint is 1.3, a sprint-jump about 1.6). */
    private static final double CHASE = 1.3, PACE = 1.6;
    /** The swing playing (its animation, Better Combat's name; empty: the vanilla arm), counted so the same one twice is seen, and its length in hundredths of a tick. */
    private static final EntityDataAccessor<String> SWING_ANIM = SynchedEntityData.defineId(GemCopy.class, EntityDataSerializers.STRING),
            POSE = SynchedEntityData.defineId(GemCopy.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> SWING = SynchedEntityData.defineId(GemCopy.class, EntityDataSerializers.INT),
            SWING_LEN = SynchedEntityData.defineId(GemCopy.class, EntityDataSerializers.INT);
    /** Dev: every swing, blow and power in the log. */
    public static boolean trace;

    private CloneWeapons.Kit kit;
    private CloneWeapons.Attack swinging;
    private int combo, cooldown, hitIn = -1, lastSwing = -1000, strafeFor, strafeDir = 1, draw, repath, powerAt, jumpAt;
    private boolean critJump;
    /** Client: when the last swing began, in its own ticks. */
    private int swingStart = -1000;

    public GemCopy(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        xpReward = 0;
        getPersistentData().putBoolean(OccultMob.TAG, true);           // Azazel's, not Helvar's: his systems never claim it
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SWING_ANIM, "");
        entityData.define(POSE, "");
        entityData.define(SWING, 0);
        entityData.define(SWING_LEN, 0);
    }

    /** {@code p} again in gem dust at {@code at}, facing them, not yet in the world. */
    public static GemCopy make(ServerLevel level, ServerPlayer p, Vec3 at) {
        GemCopy c = AzazelFx.GEM_COPY.get().create(level);
        if (c == null) return null;
        Vec3 to = p.position().subtract(at);
        c.moveTo(at.x, at.y, at.z, (float) Math.toDegrees(Math.atan2(-to.x, to.z)), 0);
        c.setYHeadRot(c.getYRot());
        c.setLeftHanded(p.getMainArm() == HumanoidArm.LEFT);
        Set<UUID> worn = CloneCurios.dress(p, c);
        CompoundTag snap = SoulClone.snapshot(p);
        snap.put("attrs", stats(p, worn));
        arm(snap, p);
        c.dress(p.getUUID(), p.getGameProfile().getName(), snap);
        for (MobEffectInstance e : p.getActiveEffects()) c.addEffect(new MobEffectInstance(e));
        c.getAttribute(Attributes.MAX_HEALTH).addPermanentModifier(new AttributeModifier(HEALTH, "gem_copy_health", 9.0, AttributeModifier.Operation.MULTIPLY_TOTAL));
        AttributeInstance armor = c.getAttribute(Attributes.ARMOR);
        if (armor != null) armor.addPermanentModifier(new AttributeModifier(ARMOR, "gem_copy_armor", 4.0, AttributeModifier.Operation.MULTIPLY_TOTAL));
        // a mob's ground speed goes as its speed attribute squared (it is both the input and the scale), a player's as the attribute alone:
        // at the player's 0.1 it barely crept. Raised so that chasing it keeps up with the player sprint-jumping away: (s * CHASE)^2 = PACE * v.
        AttributeInstance speed = c.getAttribute(Attributes.MOVEMENT_SPEED);
        double v = speed == null ? 0 : speed.getValue();
        if (v > 1e-3) speed.addPermanentModifier(new AttributeModifier(SPEED, "gem_copy_speed", Math.sqrt(PACE * v) / CHASE / v - 1.0, AttributeModifier.Operation.MULTIPLY_TOTAL));
        // Resistance IV exactly, whatever theirs was (a copied Resistance V would leave it unkillable)
        c.removeEffect(MobEffects.DAMAGE_RESISTANCE);
        c.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 3, false, false));
        c.setHealth(c.getMaxHealth());
        c.setCustomName(Component.literal(p.getGameProfile().getName()).withStyle(ChatFormatting.LIGHT_PURPLE));
        c.setCustomNameVisible(true);
        c.kit();
        return c;
    }

    /**
     * Its hands in the snapshot: their best weapon in the main hand ({@link CloneWeapons#best}); their off hand as it is, unless that was
     * the weapon, or the weapon takes both hands (Better Combat's two-handed), or what they held was a weapon too (one weapon, as a player
     * without dual wielding fights).
     */
    private static void arm(CompoundTag snap, ServerPlayer p) {
        ItemStack weapon = CloneWeapons.best(p);
        ItemStack off = p.getOffhandItem();
        boolean twoHanded = !weapon.isEmpty() && CloneWeapons.kit(p, weapon).twoHanded();
        if (off == weapon || twoHanded || (!off.isEmpty() && CloneWeapons.damage(p, off) > p.getAttributeBaseValue(Attributes.ATTACK_DAMAGE)
                && !off.canPerformAction(ToolActions.SHIELD_BLOCK))) off = ItemStack.EMPTY;
        ListTag gear = snap.getList("gear", Tag.TAG_COMPOUND), kept = new ListTag();
        for (Tag g : gear) {
            String slot = ((CompoundTag) g).getString("Slot");
            if (!slot.equals(EquipmentSlot.MAINHAND.getName()) && !slot.equals(EquipmentSlot.OFFHAND.getName())) kept.add(g);
        }
        for (var e : new Object[][]{{EquipmentSlot.MAINHAND, weapon}, {EquipmentSlot.OFFHAND, off}}) {
            ItemStack s = (ItemStack) e[1];
            if (s.isEmpty()) continue;
            CompoundTag t = s.copy().save(new CompoundTag());
            t.putString("Slot", ((EquipmentSlot) e[0]).getName());
            kept.add(t);
        }
        snap.put("gear", kept);
        com.groid.cinematics.GroidCinematics.LOG.info("[azazel] {}'s gem copy takes up {} (held {}), off hand {}", p.getGameProfile().getName(), weapon, p.getMainHandItem(), off);
    }

    /**
     * Every attribute {@code p} has now, as {@code AttributeMap#load} reads it: the base and every modifier, the transient ones too (Curios
     * gives relics' and accessories' that way), but not those of the armour and hands (they come back when the copy wears them), of their
     * effects (they come back with the effects) nor of the curios the copy wears too ({@code worn}: Curios gives it those itself).
     */
    static ListTag stats(ServerPlayer p, Set<UUID> worn) {
        Set<UUID> skip = new HashSet<>(worn);
        for (EquipmentSlot s : EquipmentSlot.values()) for (AttributeModifier m : p.getItemBySlot(s).getAttributeModifiers(s).values()) skip.add(m.getId());
        for (MobEffectInstance e : p.getActiveEffects()) for (AttributeModifier m : e.getEffect().getAttributeModifiers().values()) skip.add(m.getId());
        ListTag out = new ListTag();
        for (Attribute a : ForgeRegistries.ATTRIBUTES.getValues()) {
            AttributeInstance i = p.getAttribute(a);
            var key = ForgeRegistries.ATTRIBUTES.getKey(a);
            if (i == null || key == null) continue;
            CompoundTag t = new CompoundTag();
            t.putString("Name", key.toString());
            t.putDouble("Base", i.getBaseValue());
            ListTag mods = new ListTag();
            for (AttributeModifier m : i.getModifiers()) {
                if (skip.contains(m.getId()) || com.groid.cinematics.helvar.Brand.NAME.equals(m.getName())) continue;
                mods.add(m.save());
            }
            t.put("Modifiers", mods);
            out.add(t);
        }
        return out;
    }

    // ------------------------------------------------------------------ who it is for

    @Override
    public boolean ledgered() {
        return false;
    }

    private Player ownerPlayer() {
        return owner() == null ? null : level().getPlayerByUUID(owner());
    }

    private boolean isOwner(Entity e) {
        return e != null && owner() != null && owner().equals(e.getUUID());
    }

    /** Only ever its own player. */
    @Override
    protected void choose() {
        Player p = ownerPlayer();
        if (p != null && p.isAlive() && getTarget() != p) setTarget(p);
    }

    @Override
    public void setTarget(LivingEntity t) {
        if (t == null || isOwner(t)) super.setTarget(t);
    }

    @Override
    public boolean canAttack(LivingEntity t) {
        return isOwner(t) && super.canAttack(t);
    }

    @Override
    public boolean doHurtTarget(Entity e) {
        return isOwner(e) && super.doHurtTarget(e);
    }

    /** Only its own player can hurt it (and /kill). A raised shield stops what comes from the front, as a player's does. */
    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (!src.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !isOwner(src.getEntity())) return false;
        return super.hurt(src, amount);
    }

    @Override
    protected boolean blocksByChance() {
        return false;
    }

    @Override
    protected boolean hops() {
        return false;
    }

    // ------------------------------------------------------------------ how it fights

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new Duel());
    }

    private CloneWeapons.Kit kit() {
        if (kit == null) {
            kit = CloneWeapons.kit(this, getMainHandItem());
            entityData.set(POSE, kit.pose());
        }
        return kit;
    }

    private boolean ranged() {
        return getMainHandItem().getItem() instanceof ProjectileWeaponItem;
    }

    /** Ticks between full-strength swings: a player's (20 over their attack speed). */
    private float swingTicks() {
        return Math.max(4F, 20F / (float) Math.max(0.25, getAttributeValue(Attributes.ATTACK_SPEED)));
    }

    /** From its eyes to the near side of {@code t}, as a player's reach is measured. */
    private double reachTo(LivingEntity t) {
        return Math.sqrt(t.getBoundingBox().distanceToSqr(getEyePosition()));
    }

    /** Its whole fight, one goal so moving, guarding and swinging never pull against each other. */
    private final class Duel extends Goal {
        Duel() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return getTarget() != null && getTarget().isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void stop() {
            setSprinting(false);
            if (isUsingItem()) stopUsingItem();
            getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity t = getTarget();
            if (t == null) return;
            getLookControl().setLookAt(t, 40F, 40F);
            if (ranged()) shooting(t);
            else melee(t);
        }
    }

    private void melee(LivingEntity t) {
        CloneWeapons.Kit k = kit();
        double d = reachTo(t), reach = k.range();
        boolean sees = hasLineOfSight(t);
        if (cooldown > 0) cooldown--;
        if (hitIn >= 0 && --hitIn < 0) land(t, k);
        boolean winding = hitIn >= 0;
        // its shield up between swings while they are close; down to swing, as a player cannot swing behind it
        if (getOffhandItem().canPerformAction(ToolActions.SHIELD_BLOCK)) {
            boolean guard = !winding && !critJump && cooldown > 5 && d < reach + 2.5;
            if (guard && !isUsingItem()) {
                startUsingItem(InteractionHand.OFF_HAND);
                if (trace) com.groid.cinematics.GroidCinematics.LOG.info("[azazel] copy raises its shield, {} from them", String.format("%.2f", d));
            }
            else if (!guard && isUsingItem() && getUsedItemHand() == InteractionHand.OFF_HAND) stopUsingItem();
        }
        if (d > reach - 0.4 || !sees) {
            // after them: sprinting (and sprint-jumping) when there is a gap, walking the last of it
            setSprinting(d > reach + 1.5 && !isUsingItem());
            if (--repath <= 0 || getNavigation().isDone()) {
                repath = 6;
                getNavigation().moveTo(t, isSprinting() ? 1.0 : 1.0 / CHASE);
            }
            if (isSprinting() && onGround() && d > reach + 4 && !horizontalCollision && random.nextInt(4) == 0) jumpFromGround();
        } else {
            getNavigation().stop();
            setSprinting(false);
            // circling them between swings, a step in to swing, a step back while it waits
            if (--strafeFor <= 0) {
                strafeFor = 12 + random.nextInt(28);
                strafeDir = random.nextBoolean() ? 1 : -1;
            }
            float fwd = cooldown <= 3 ? 0.5F : d < reach * 0.55 ? -0.45F : 0.05F;
            getMoveControl().strafe(fwd, 0.5F * strafeDir);
        }
        if (winding || cooldown > 0 || !sees) return;
        if (critJump) {
            // up into the swing; it comes down on them, for the critical
            if (!onGround() && getDeltaMovement().y < 0.05) {
                critJump = false;
                swing(t, k);
            } else if (onGround() && tickCount - jumpAt > 20) critJump = false;
            return;
        }
        if (d > reach) return;
        if (tryPower(t)) return;
        if (onGround() && !isUsingItem() && !isInWater() && random.nextFloat() < 0.4F) {
            critJump = true;
            jumpAt = tickCount;
            jumpFromGround();
            return;
        }
        swing(t, k);
    }

    /** A swing begins: its animation for every client, its sound, its weapon's swing powers; the blow lands at the end of its upswing. */
    private void swing(LivingEntity t, CloneWeapons.Kit k) {
        float len = swingTicks();
        if (tickCount - lastSwing > len * 2 + 10) combo = 0;
        swinging = k.attack(combo++);
        lastSwing = tickCount;
        if (isUsingItem()) stopUsingItem();
        setYRot(getYHeadRot());
        yBodyRot = getYHeadRot();
        show(swinging, len);
        play(swinging.swingSound(), swinging.swingPitch(), swinging.swingVolume(), SoundEvents.PLAYER_ATTACK_SWEEP);
        if (level() instanceof ServerLevel sl) CloneWeapons.swung(getMainHandItem(), sl, this);
        hitIn = Math.max(1, Math.round(len * (float) swinging.upswing()));
        cooldown = Mth.ceil(len);
        if (trace) com.groid.cinematics.GroidCinematics.LOG.info("[azazel] copy swings {} ({}), {} ticks, blow in {}, {} from them, airborne {}", swinging.anim(), combo - 1,
                String.format("%.1f", len), hitIn, String.format("%.2f", reachTo(t)), !onGround());
    }

    /** {@code a} played for every client over {@code len} ticks (Better Combat's animation, else the vanilla arm). */
    private void show(CloneWeapons.Attack a, float len) {
        entityData.set(SWING_ANIM, a.anim());
        entityData.set(SWING_LEN, Math.round(len * 100));
        entityData.set(SWING, entityData.get(SWING) + 1);
        if (a.anim().isEmpty()) swing(InteractionHand.MAIN_HAND);
    }

    /** Dev: its weapon's {@code n}th attack played where it stands, with no blow (autoshot's close-up of its swings); its animation's name. */
    public String showSwing(int n) {
        CloneWeapons.Attack a = kit().attack(n);
        show(a, swingTicks());
        return a.anim();
    }

    /** The blow: if they are still in its reach and its arc, it lands (a critical when it falls on them from a jump). */
    private void land(LivingEntity t, CloneWeapons.Kit k) {
        CloneWeapons.Attack a = swinging == null ? CloneWeapons.Attack.PLAIN : swinging;
        double d = reachTo(t);
        Vec3 look = Vec3.directionFromRotation(0, getYHeadRot()), to = t.position().subtract(position()).multiply(1, 0, 1);
        double off = to.lengthSqr() < 1e-4 ? 0 : Math.toDegrees(Math.acos(Mth.clamp(look.dot(to.normalize()), -1, 1)));
        double arc = a.angle() <= 0 ? 60 : a.angle() / 2 + 20;
        boolean in = d <= k.range() + 0.5 && off <= arc && hasLineOfSight(t);
        if (trace) com.groid.cinematics.GroidCinematics.LOG.info("[azazel] copy's blow: {} at {} off {} deg -> {}", a.anim(), String.format("%.2f", d), Math.round(off), in ? "lands" : "misses");
        if (!in) return;
        boolean crit = fallDistance > 0F && !onGround() && !onClimbable() && !isInWater();
        if (strike(t, (float) a.mult(), crit)) play(a.impactSound(), a.impactPitch(), a.impactVolume(), null);
    }

    /**
     * Its blow on {@code t}, as a player's: its attack damage (Strength and its weapon's in it) and Sharpness, the swing's multiplier,
     * x1.5 on a critical; Simply Swords' weapons through their own hit; then knockback (more off a sprint), Fire Aspect and the weapon's own
     * on-hit. Did it land?
     */
    private boolean strike(LivingEntity t, float mult, boolean crit) {
        ItemStack w = getMainHandItem();
        float dmg = ((float) getAttributeValue(Attributes.ATTACK_DAMAGE) + EnchantmentHelper.getDamageBonus(w, t.getMobType())) * mult * (crit ? 1.5F : 1F);
        boolean simply = CloneWeapons.simply(w);
        boolean hit = simply ? CloneWeapons.hit(w, this, t, dmg) : t.hurt(damageSources().mobAttack(this), dmg);
        if (!hit) return false;
        float kb = (float) getAttributeValue(Attributes.ATTACK_KNOCKBACK) + EnchantmentHelper.getKnockbackBonus(this) + (isSprinting() ? 1F : 0F);
        if (kb > 0) {
            t.knockback(kb * 0.5F, Mth.sin(getYRot() * Mth.DEG_TO_RAD), -Mth.cos(getYRot() * Mth.DEG_TO_RAD));
            setDeltaMovement(getDeltaMovement().multiply(0.6, 1, 0.6));
            setSprinting(false);
        }
        int fire = EnchantmentHelper.getFireAspect(this);
        if (fire > 0) t.setSecondsOnFire(fire * 4);
        if (!simply) {
            w.getItem().hurtEnemy(w, t, this);
            doEnchantDamageEffects(this, t);
        }
        setLastHurtMob(t);
        if (level() instanceof ServerLevel sl) {
            if (crit) {
                sl.sendParticles(ParticleTypes.CRIT, t.getX(), t.getY() + t.getBbHeight() * 0.6, t.getZ(), 12, 0.3, 0.3, 0.3, 0.2);
                sl.playSound(null, t.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1F, 1F);
            } else sl.playSound(null, t.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 0.8F, 1F);
        }
        if (trace) com.groid.cinematics.GroidCinematics.LOG.info("[azazel] copy hits {} for {} (x{}{}) with {}", t.getName().getString(), String.format("%.1f", dmg), mult, crit ? ", critical" : "", w);
        return true;
    }

    /** Its weapon's right-click power (Simply Swords'), now and then when it is ready and they are near. Used? */
    private boolean tryPower(LivingEntity t) {
        if (tickCount - powerAt < 30 || !(level() instanceof ServerLevel sl) || random.nextFloat() > 0.35F) return false;
        powerAt = tickCount;
        if (!CloneWeapons.ability(sl, getMainHandItem(), this, t)) return false;
        swing(InteractionHand.MAIN_HAND);
        cooldown = Mth.ceil(swingTicks());
        if (trace) com.groid.cinematics.GroidCinematics.LOG.info("[azazel] copy uses {}'s power", getMainHandItem());
        return true;
    }

    /**
     * Never stands off: its pathfinder gives up on an arena's broken floor (a path that only gets partway, then nothing), and it stood a
     * few blocks from its player doing nothing. When its path does not reach them it goes straight at them, jumping what is in the way.
     */
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity t = getTarget();
        if (t == null || !t.isAlive() || ranged()) return;
        double d = reachTo(t);
        if (d <= kit().range() - 0.4 || d > 32) return;
        var path = getNavigation().getPath();
        if (path != null && !getNavigation().isDone() && path.canReach()) return;
        getMoveControl().setWantedPosition(t.getX(), t.getY(), t.getZ(), isSprinting() ? 1.0 : 1.0 / CHASE);
        if (horizontalCollision && onGround()) getJumpControl().jump();
    }

    /** With a bow or crossbow: keeps its distance and circles, draws to full and looses, as a player does. */
    private void shooting(LivingEntity t) {
        double d = distanceTo(t);
        boolean sees = hasLineOfSight(t);
        if (--strafeFor <= 0) {
            strafeFor = 20 + random.nextInt(30);
            strafeDir = random.nextBoolean() ? 1 : -1;
        }
        if (d > 20 || !sees) {
            setSprinting(d > 24);
            if (--repath <= 0 || getNavigation().isDone()) {
                repath = 8;
                getNavigation().moveTo(t, isSprinting() ? 1.0 : 1.0 / CHASE);
            }
        } else {
            getNavigation().stop();
            setSprinting(false);
            getMoveControl().strafe(d < 7 ? -0.5F : d > 14 ? 0.3F : 0F, 0.5F * strafeDir);
        }
        ItemStack w = getMainHandItem();
        int full = w.getItem() instanceof CrossbowItem ? CrossbowItem.getChargeDuration(w) : 20;
        if (!isUsingItem()) {
            if (sees && d < 40 && --draw <= 0) startUsingItem(InteractionHand.MAIN_HAND);
        } else if (getUsedItemHand() == InteractionHand.MAIN_HAND) {
            int held = getTicksUsingItem();
            if (!sees && held > full + 40) {
                stopUsingItem();
                draw = 10;
            } else if (sees && held >= full) {
                stopUsingItem();
                loose(t, w);
                draw = w.getItem() instanceof CrossbowItem ? 12 : 4 + random.nextInt(10);
            }
        }
    }

    /** A full-draw arrow (a critical one, as a player's), of the kind its player carried. */
    private void loose(LivingEntity t, ItemStack w) {
        ItemStack kind = ammo().isEmpty() ? new ItemStack(Items.ARROW) : ammo();
        AbstractArrow arrow = ProjectileUtil.getMobArrow(this, kind, 1F);
        if (w.getItem() instanceof BowItem b) arrow = b.customArrow(arrow);
        arrow.setCritArrow(true);
        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
        double dx = t.getX() - getX(), dz = t.getZ() - getZ(), dy = t.getEyeY() - 0.2 - arrow.getY();
        arrow.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.07, dz, w.getItem() instanceof CrossbowItem ? 3.15F : 3.0F, 1F);
        playSound(w.getItem() instanceof CrossbowItem ? SoundEvents.CROSSBOW_SHOOT : SoundEvents.ARROW_SHOOT, 1F, 1F / (random.nextFloat() * 0.4F + 1.2F) + 0.5F);
        level().addFreshEntity(arrow);
        if (trace) com.groid.cinematics.GroidCinematics.LOG.info("[azazel] copy looses an arrow at {} blocks", String.format("%.1f", Math.sqrt(dx * dx + dz * dz)));
    }

    private void play(String id, float pitch, float volume, SoundEvent fallback) {
        SoundEvent s = CloneWeapons.sound(id);
        if (s == null) {
            if (fallback == null) return;
            s = fallback;
        }
        level().playSound(null, getX(), getY(), getZ(), s, SoundSource.HOSTILE, Math.max(0.3F, volume), pitch * (0.92F + random.nextFloat() * 0.16F));
    }

    /** A curio whose code fails on a copy (it expects a player) is taken off it, rather than stopping the server. */
    @Override
    public void tick() {
        try {
            super.tick();
        } catch (RuntimeException e) {
            if (!CloneCurios.strip(this, e)) throw e;
        }
    }

    // ------------------------------------------------------------------ what the client draws

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SWING.equals(key) && level().isClientSide()) swingStart = tickCount;
    }

    /** The swing animation playing (Better Combat's name), or empty. */
    public String swingAnim() {
        return entityData.get(SWING_ANIM);
    }

    /** How long its swing lasts, in ticks. */
    public float swingLength() {
        return entityData.get(SWING_LEN) / 100F;
    }

    /** How far into its swing it is, in ticks (client). */
    public float swingAge(float partial) {
        return tickCount + partial - swingStart;
    }

    /** Its weapon's hold pose (Better Combat's), or empty. */
    public String holdPose() {
        return entityData.get(POSE);
    }

    // ------------------------------------------------------------------ the rest

    /** It keeps the gear it was made with. */
    @Override
    public boolean canPickUpLoot() {
        return false;
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return false;
    }

    @Override
    protected void ambient() {
        if (random.nextInt(3) != 0) return;
        DustParticleOptions d = switch (random.nextInt(3)) {
            case 0 -> INDIGO;
            case 1 -> PERIWINKLE;
            default -> BLUSH;
        };
        level().addParticle(d, getRandomX(0.5), getY() + random.nextDouble() * 1.8, getRandomZ(0.5), 0, 0, 0);
    }

    /** It comes apart into the dust it was. */
    @Override
    public void die(DamageSource src) {
        super.die(src);
        if (level() instanceof ServerLevel sl) burst(sl, position());
    }

    static void burst(ServerLevel level, Vec3 at) {
        level.sendParticles(INDIGO, at.x, at.y + 1, at.z, 50, 0.4, 0.9, 0.4, 0.05);
        level.sendParticles(PERIWINKLE, at.x, at.y + 1, at.z, 50, 0.4, 0.9, 0.4, 0.05);
        level.sendParticles(BLUSH, at.x, at.y + 1, at.z, 30, 0.4, 0.9, 0.4, 0.05);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 2F, 0.6F);
    }
}
