package com.groid.cinematics.helvar.clone;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.helvar.army.Aggro;
import com.groid.cinematics.helvar.army.HostEntities;
import net.minecraft.ChatFormatting;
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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * <b>A player Helvar has entered in his ledger</b>, stood up again. It is built from a snapshot taken the moment they died to his
 * soul-drinking ({@link #snapshot}): their <i>skin</i> (client), <i>armour and both hands</i>, every attribute they had (base values and permanent
 * modifiers: health, damage, speed, reach, and whatever other mods add; the gear's own modifiers come back on their own as it wears the gear),
 * the arrows they carried, and the food and potions they would have used.
 * <p>It fights the way the player would with what they held: swings the weapon at the player's attack speed with the player's reach, jumps
 * into a critical, raises a shield, draws a bow, eats and drinks when hurt. It drops nothing (the gear is a copy).
 * <p>A <i>hunter</i> is sent after its own player and never turns from them; a <i>battle</i> clone is called by a host's Standard-Bearer and
 * fights whichever player is near. Cut it down and the player is struck out of the ledger ({@link Ledger#died}).
 */
public class SoulClone extends PathfinderMob {
    public static final String HUNTER = "GroidCloneHunter";
    private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(SoulClone.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<String> OWNER_NAME = SynchedEntityData.defineId(SoulClone.class, EntityDataSerializers.STRING);
    private static final java.util.UUID CRIT = UUID.fromString("5b2c9a64-6a0e-4a3b-9d6e-1c1e7f0a2201");
    private static final EquipmentSlot[] SLOTS = EquipmentSlot.values();

    private ItemStack ammo = ItemStack.EMPTY;
    private final List<ItemStack> supplies = new ArrayList<>();
    private int shieldReady, nextEat, away;

    public SoulClone(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        xpReward = 25;
        setPersistenceRequired();
    }

    /** The player's own attribute set plus every attribute any mod has registered, at its default (the snapshot then overwrites what the player had). */
    public static AttributeSupplier.Builder attributes() {
        AttributeSupplier player = net.minecraft.world.entity.player.Player.createAttributes().build();
        AttributeSupplier.Builder b = new AttributeSupplier.Builder(player);
        for (var a : ForgeRegistries.ATTRIBUTES.getValues()) if (!player.hasAttribute(a)) b.add(a);
        b.add(Attributes.FOLLOW_RANGE, 64);
        return b;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(OWNER, Optional.empty());
        entityData.define(OWNER_NAME, "");
    }

    public UUID owner() {
        return entityData.get(OWNER).orElse(null);
    }

    public String ownerName() {
        return entityData.get(OWNER_NAME);
    }

    public boolean hunter() {
        return getPersistentData().getBoolean(HUNTER);
    }

    // ------------------------------------------------------------------ the snapshot

    /** Everything a clone needs of {@code p}, read at the moment of their death (so it must run before the inventory is dropped). */
    public static CompoundTag snapshot(ServerPlayer p) {
        CompoundTag t = new CompoundTag();
        ListTag gear = new ListTag();
        for (EquipmentSlot s : SLOTS) {
            ItemStack st = p.getItemBySlot(s);
            if (st.isEmpty()) continue;
            CompoundTag c = st.save(new CompoundTag());
            c.putString("Slot", s.getName());
            gear.add(c);
        }
        t.put("gear", gear);
        // base values and permanent modifiers only (the item-granted modifiers are transient); Helvar's own brand is not part of who they are
        ListTag attrs = p.getAttributes().save();
        for (Tag a : attrs) {
            if (!(a instanceof CompoundTag ac) || !ac.contains("Modifiers", Tag.TAG_LIST)) continue;
            ListTag mods = ac.getList("Modifiers", Tag.TAG_COMPOUND), keep = new ListTag();
            for (Tag m : mods) if (!(m instanceof CompoundTag mc && com.groid.cinematics.helvar.Brand.NAME.equals(mc.getString("Name")))) keep.add(m);
            ac.put("Modifiers", keep);
        }
        t.put("attrs", attrs);
        // the arrows and the healing they carried
        ListTag sup = new ListTag();
        for (ItemStack st : p.getInventory().items) {
            if (st.isEmpty()) continue;
            if (ammo(st) && !t.contains("ammo")) {
                ItemStack one = st.copy();
                one.setCount(1);
                t.put("ammo", one.save(new CompoundTag()));
            } else if (supply(st) && sup.size() < 5) {
                ItemStack one = st.copy();
                one.setCount(1);
                sup.add(one.save(new CompoundTag()));
            }
        }
        t.put("supplies", sup);
        return t;
    }

    private static boolean ammo(ItemStack s) {
        return s.is(net.minecraft.tags.ItemTags.ARROWS);
    }

    private static boolean supply(ItemStack s) {
        if (s.is(Items.POTION)) return PotionUtils.getMobEffects(s).stream().anyMatch(e -> e.getEffect().isBeneficial());
        FoodProperties f = s.getFoodProperties(null);
        return f != null && !f.getEffects().isEmpty();
    }

    /** A clone of {@code name} (account {@code owner}) from a snapshot, at {@code at}, not yet in the world. */
    public static SoulClone make(ServerLevel level, UUID owner, String name, CompoundTag snap, double x, double y, double z, boolean hunter) {
        SoulClone c = HostEntities.SOUL_CLONE.get().create(level);
        if (c == null) return null;
        c.moveTo(x, y, z, level.random.nextFloat() * 360F, 0);
        c.dress(owner, name, snap);
        c.getPersistentData().putBoolean(HUNTER, hunter);
        c.setCustomName(Component.literal(name).withStyle(ChatFormatting.AQUA));
        c.setCustomNameVisible(true);
        double k = CineConfig.CLONE_STRENGTH.get();
        if (k != 1.0) {
            scale(c, Attributes.MAX_HEALTH, k);
            scale(c, Attributes.ATTACK_DAMAGE, k);
        }
        c.setHealth(c.getMaxHealth());
        return c;
    }

    /** Becomes {@code name} (account {@code owner}) from a snapshot: the stats first (gear then adds its own modifiers on top, as it did on the player), the gear, the arrows and supplies. */
    protected void dress(UUID owner, String name, CompoundTag snap) {
        entityData.set(OWNER, Optional.of(owner));
        entityData.set(OWNER_NAME, name);
        getAttributes().load(snap.getList("attrs", Tag.TAG_COMPOUND));
        for (Tag g : snap.getList("gear", Tag.TAG_COMPOUND)) {
            CompoundTag gc = (CompoundTag) g;
            EquipmentSlot slot = EquipmentSlot.byName(gc.getString("Slot"));
            setItemSlot(slot, ItemStack.of(gc));
            setDropChance(slot, 0F);
        }
        if (snap.contains("ammo")) ammo = ItemStack.of(snap.getCompound("ammo"));
        for (Tag s : snap.getList("supplies", Tag.TAG_COMPOUND)) supplies.add(ItemStack.of((CompoundTag) s));
    }

    /** Is it Helvar's (in his ledger: cut it down and its player is struck out; what it kills is entered)? */
    public boolean ledgered() {
        return true;
    }

    private static void scale(SoulClone c, net.minecraft.world.entity.ai.attributes.Attribute a, double k) {
        AttributeInstance i = c.getAttribute(a);
        if (i != null) i.addPermanentModifier(new AttributeModifier(UUID.nameUUIDFromBytes(("clone_strength" + a.getDescriptionId()).getBytes()), "clone_strength", k - 1.0, AttributeModifier.Operation.MULTIPLY_TOTAL));
    }

    // ------------------------------------------------------------------ what it does

    private boolean ranged() {
        return getMainHandItem().getItem() instanceof ProjectileWeaponItem;
    }

    private boolean shielded() {
        return getOffhandItem().canPerformAction(ToolActions.SHIELD_BLOCK) || getMainHandItem().canPerformAction(ToolActions.SHIELD_BLOCK);
    }

    /** Does its shield stop a share of blows from the front on its own (it never raises it)? A clone that raises it for real says no. */
    protected boolean blocksByChance() {
        return true;
    }

    /** Does it hop now and then when close, into a swing? A clone that times its own jumps says no. */
    protected boolean hops() {
        return true;
    }

    /** The arrows its player carried (one, as a pattern), or empty. */
    protected ItemStack ammo() {
        return ammo;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new Shoot());
        goalSelector.addGoal(2, new Melee());
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12F));
    }

    /** Swings at the player's attack speed and from the player's reach, and sprints at it. */
    private final class Melee extends MeleeAttackGoal {
        Melee() {
            super(SoulClone.this, 1.3, true);
        }

        @Override
        public boolean canUse() {
            return !ranged() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !ranged() && super.canContinueToUse();
        }

        @Override
        protected int getAttackInterval() {
            return Math.max(5, (int) (20.0 / Math.max(0.5, getAttributeValue(Attributes.ATTACK_SPEED))));
        }

        @Override
        protected double getAttackReachSqr(LivingEntity t) {
            double reach = Math.max(2.5, getAttributeValue(ForgeMod.ENTITY_REACH.get()));
            return reach * reach + t.getBbWidth();
        }
    }

    /** With a bow or crossbow it keeps its distance and shoots what the player carried. */
    private final class Shoot extends Goal {
        private int cooldown, repath;

        Shoot() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return ranged() && getTarget() != null && getTarget().isAlive();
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
        public void tick() {
            LivingEntity t = getTarget();
            if (t == null) return;
            getLookControl().setLookAt(t, 30F, 30F);
            double d = distanceTo(t);
            boolean sees = hasLineOfSight(t);
            if (--repath <= 0) {
                repath = 8;
                if (d < 6) {
                    Vec3 away = position().subtract(t.position()).multiply(1, 0, 1).normalize().scale(8);
                    getNavigation().moveTo(getX() + away.x, getY(), getZ() + away.z, 1.3);
                } else if (d > 20 || !sees) getNavigation().moveTo(t, 1.2);
                else getNavigation().stop();
            }
            if (--cooldown <= 0 && sees && d < 32) {
                cooldown = 26;
                shoot(t);
            }
        }
    }

    private void shoot(LivingEntity t) {
        ItemStack bow = getMainHandItem();
        ItemStack arrowStack = ammo.isEmpty() ? new ItemStack(Items.ARROW) : ammo;
        AbstractArrow arrow = ProjectileUtil.getMobArrow(this, arrowStack, 1.0F);
        if (bow.getItem() instanceof net.minecraft.world.item.BowItem b) arrow = b.customArrow(arrow);
        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
        double dx = t.getX() - getX(), dz = t.getZ() - getZ(), dy = t.getEyeY() - 0.15 - arrow.getY();
        arrow.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.2, dz, 1.8F, 4F);
        playSound(SoundEvents.ARROW_SHOOT, 1F, 1F / (random.nextFloat() * 0.4F + 0.8F));
        level().addFreshEntity(arrow);
        swing(net.minecraft.world.InteractionHand.MAIN_HAND);
    }

    /** A swing that comes down from a jump is a critical, as it is for a player. */
    @Override
    public boolean doHurtTarget(Entity e) {
        var dmg = getAttribute(Attributes.ATTACK_DAMAGE);
        boolean crit = dmg != null && fallDistance > 0F && !onGround() && !isInWater() && e instanceof LivingEntity;
        if (crit) dmg.addTransientModifier(new AttributeModifier(CRIT, "clone_crit", 0.5, AttributeModifier.Operation.MULTIPLY_TOTAL));
        boolean hit;
        try {
            hit = super.doHurtTarget(e);
        } finally {
            if (crit) dmg.removeModifier(CRIT);
        }
        if (hit && crit && level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.CRIT, e.getX(), e.getY() + e.getBbHeight() * 0.6, e.getZ(), 12, 0.3, 0.3, 0.3, 0.2);
            sl.playSound(null, e.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1F, 1F);
        }
        return hit;
    }

    /** Raises its shield against what comes from the front. */
    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (!level().isClientSide() && amount > 0 && tickCount >= shieldReady && blocksByChance() && shielded() && src.getEntity() != null && !src.is(DamageTypeTags.BYPASSES_SHIELD)
                && random.nextFloat() < 0.65F) {
            Vec3 from = src.getSourcePosition();
            if (from != null) {
                Vec3 to = from.vectorTo(position()).multiply(1, 0, 1).normalize();
                if (to.dot(getViewVector(1F).multiply(1, 0, 1)) < 0) {
                    shieldReady = tickCount + 20;
                    level().playSound(null, blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1F, 0.8F + random.nextFloat() * 0.4F);
                    return false;
                }
            }
        }
        return super.hurt(src, amount);
    }

    /** Eats and drinks what the player carried when hurt. */
    private void mend() {
        if (supplies.isEmpty() || tickCount < nextEat || getHealth() > getMaxHealth() * 0.45F) return;
        nextEat = tickCount + 60;
        ItemStack s = supplies.remove(0);
        if (s.is(Items.POTION)) {
            for (MobEffectInstance e : PotionUtils.getMobEffects(s)) {
                MobEffect fx = e.getEffect();
                if (fx.isInstantenous()) heal(6F * (e.getAmplifier() + 1));            // (healing is a heal, not damage, whatever the body is)
                else addEffect(new MobEffectInstance(e));
            }
            playSound(SoundEvents.GENERIC_DRINK, 1F, 1F);
        } else {
            FoodProperties f = s.getFoodProperties(this);
            if (f != null) {
                heal(f.getNutrition());
                for (var pe : f.getEffects()) if (pe.getFirst() != null && random.nextFloat() < pe.getSecond()) addEffect(new MobEffectInstance(pe.getFirst()));
            }
            playSound(SoundEvents.GENERIC_EAT, 1F, 1F);
        }
        if (level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1.2, getZ(), 6, 0.3, 0.4, 0.3, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            ambient();
            return;
        }
        if (tickCount % 20 != 7) return;
        mend();
        // it hops into a swing, as a player does for the critical
        LivingEntity t = getTarget();
        if (hops() && t != null && onGround() && !ranged() && distanceToSqr(t) < 16 && random.nextInt(4) == 0) jumpFromGround();
        choose();
    }

    /** What it sheds as it moves (client). */
    protected void ambient() {
        if (random.nextInt(5) == 0) level().addParticle(ParticleTypes.SOUL, getRandomX(0.5), getY() + random.nextDouble() * 1.8, getRandomZ(0.5), 0, 0.03, 0);
    }

    /** A hunter keeps to its own player (and is gone if they are far or elsewhere for two minutes); a battle clone takes the nearest player. */
    protected void choose() {
        if (!(level() instanceof ServerLevel level)) return;
        Player prey = null;
        if (hunter()) {
            Player p = owner() == null ? null : level.getPlayerByUUID(owner());
            if (p != null && p.isAlive() && !p.isCreative() && !p.isSpectator() && distanceTo(p) < 160) prey = p;
            if (prey == null) {
                if (++away >= 6) discard();
                return;
            }
        } else {
            prey = Aggro.nearestPlayer(level, this, 64);
            if (prey == null) {
                if (++away >= 12) discard();           // nobody near the battle for a minute: back into the ledger
                return;
            }
        }
        away = 0;
        if (getTarget() != prey && (hunter() || getTarget() == null || !getTarget().isAlive())) setTarget(prey);
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return (other instanceof LivingEntity le && com.groid.cinematics.helvar.army.Abilities.helvars(le)) || super.isAlliedTo(other);
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return SoundEvents.PLAYER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PLAYER_DEATH;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        if (owner() != null) t.putUUID("CloneOwner", owner());
        t.putString("CloneName", ownerName());
        if (!ammo.isEmpty()) t.put("CloneAmmo", ammo.save(new CompoundTag()));
        ListTag l = new ListTag();
        for (ItemStack s : supplies) l.add(s.save(new CompoundTag()));
        t.put("CloneSupplies", l);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        if (t.hasUUID("CloneOwner")) entityData.set(OWNER, Optional.of(t.getUUID("CloneOwner")));
        entityData.set(OWNER_NAME, t.getString("CloneName"));
        if (t.contains("CloneAmmo")) ammo = ItemStack.of(t.getCompound("CloneAmmo"));
        supplies.clear();
        for (Tag s : t.getList("CloneSupplies", Tag.TAG_COMPOUND)) supplies.add(ItemStack.of((CompoundTag) s));
        if (!ownerName().isEmpty()) {
            setCustomName(Component.literal(ownerName()).withStyle(ChatFormatting.AQUA));
            setCustomNameVisible(true);
        }
    }
}
