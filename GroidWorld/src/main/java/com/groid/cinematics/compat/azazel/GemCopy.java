package com.groid.cinematics.compat.azazel;

import com.groid.cinematics.helvar.clone.SoulClone;
import com.groid.cinematics.openhand.mob.OccultMob;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * A player made again out of gem dust by Azazel for his trial ({@link AzazelTrial}): their armour, both hands, every attribute they have
 * this moment (relics and other curios included, see {@link #stats}) and their effects, then ten times their health, five times their
 * armour and Resistance III. It fights the way {@link SoulClone} does, but only ever its own player: nothing else is its target, nothing
 * else can hurt it, and it hurts nothing else. It drops nothing and is not saved.
 */
public class GemCopy extends SoulClone {
    /** Gem dust's own colours (Apotheosis's gem_dust.png, as Paimon's second shape): indigo, periwinkle, blush. */
    static final DustParticleOptions INDIGO = new DustParticleOptions(new Vector3f(36 / 255F, 41 / 255F, 163 / 255F), 1.2F),
            PERIWINKLE = new DustParticleOptions(new Vector3f(137 / 255F, 130 / 255F, 194 / 255F), 1.2F),
            BLUSH = new DustParticleOptions(new Vector3f(231 / 255F, 198 / 255F, 197 / 255F), 1.0F);
    private static final UUID HEALTH = UUID.fromString("7c1d4a52-90b3-4f0e-a8c2-3b6e1d9f4a01"), ARMOR = UUID.fromString("7c1d4a52-90b3-4f0e-a8c2-3b6e1d9f4a02"),
            SPEED = UUID.fromString("7c1d4a52-90b3-4f0e-a8c2-3b6e1d9f4a03");
    /** Its melee goal's chase over its walking speed; and how fast it is to be over the player's walk (a sprint is 1.3, a sprint-jump about 1.6). */
    private static final double CHASE = 1.3, PACE = 1.6;

    public GemCopy(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        xpReward = 0;
        getPersistentData().putBoolean(OccultMob.TAG, true);           // Azazel's, not Helvar's: his systems never claim it
    }

    /** {@code p} again in gem dust at {@code at}, facing them, not yet in the world. */
    public static GemCopy make(ServerLevel level, ServerPlayer p, Vec3 at) {
        GemCopy c = AzazelFx.GEM_COPY.get().create(level);
        if (c == null) return null;
        Vec3 to = p.position().subtract(at);
        c.moveTo(at.x, at.y, at.z, (float) Math.toDegrees(Math.atan2(-to.x, to.z)), 0);
        CompoundTag snap = SoulClone.snapshot(p);
        snap.put("attrs", stats(p));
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
        c.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 2, false, false));
        c.setHealth(c.getMaxHealth());
        c.setCustomName(Component.literal(p.getGameProfile().getName()).withStyle(ChatFormatting.LIGHT_PURPLE));
        c.setCustomNameVisible(true);
        return c;
    }

    /**
     * Every attribute {@code p} has now, as {@code AttributeMap#load} reads it: the base and every modifier, the transient ones too (Curios
     * gives relics' and accessories' that way), but not those of the armour and hands (they come back when the copy wears them) nor those
     * of their effects (they come back with the effects).
     */
    static ListTag stats(ServerPlayer p) {
        Set<UUID> skip = new HashSet<>();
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

    /** Only its own player can hurt it (and /kill). */
    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (!src.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !isOwner(src.getEntity())) return false;
        return super.hurt(src, amount);
    }

    /**
     * Never stands off: its pathfinder gives up on an arena's broken floor (a path that only gets partway, then nothing), and it stood a
     * few blocks from its player doing nothing. When its path does not reach them it goes straight at them, jumping what is in the way.
     */
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity t = getTarget();
        if (t == null || !t.isAlive()) return;
        double reach = Math.max(2.5, getAttributeValue(net.minecraftforge.common.ForgeMod.ENTITY_REACH.get()));
        if (distanceToSqr(t) <= reach * reach || distanceToSqr(t) > 32 * 32) return;
        var path = getNavigation().getPath();
        if (path != null && !getNavigation().isDone() && path.canReach()) return;
        getMoveControl().setWantedPosition(t.getX(), t.getY(), t.getZ(), CHASE);
        getLookControl().setLookAt(t, 30F, 30F);
        if (horizontalCollision && onGround()) getJumpControl().jump();
    }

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
