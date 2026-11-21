package com.groid.cinematics.compat.azazel;

import com.google.common.collect.Multimap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * What a {@link GemCopy} fights with, and how its weapon's own mods make it swing and strike, as they do for its player:
 * <ul>
 * <li>its <b>weapon</b> is the hardest-hitting one its player carries (hands and inventory), not whatever is in their hand: a pickaxe or a
 *     shovel only if they carry nothing better, a bow or crossbow only if they carry no melee weapon at all ({@link #best});</li>
 * <li><b>Better Combat</b> (when installed): the weapon's own attacks, in combo order, with their reach, damage multiplier, the moment
 *     the blow lands (the upswing), their arc and sounds; the copy's renderer plays the same animations a player's swing does
 *     ({@link #kit});</li>
 * <li><b>Simply Swords</b> (when installed): a blow with one of its weapons goes through its own entity hit (its implicit, the unique
 *     weapon's on-hit power, socketed gems) and swings run its on-swing powers; its right-click power is used when the weapon can use
 *     it ({@link #ability}, as Simply Swords lets a mob).</li>
 * </ul>
 * Without those mods: a plain swing, the blow halfway through it.
 */
public final class CloneWeapons {
    static final boolean BC = ModList.get().isLoaded("bettercombat"), SS = ModList.get().isLoaded("simplyswords");

    private CloneWeapons() {}

    /** One swing: its animation (empty: the vanilla arm), damage multiplier, the share of it before the blow lands, its arc in degrees (0: straight ahead), sounds. */
    public record Attack(String anim, double mult, double upswing, double angle, String swingSound, float swingPitch, float swingVolume, String impactSound,
                         float impactPitch, float impactVolume) {
        static final Attack PLAIN = new Attack("", 1.0, 0.5, 0, "", 1F, 1F, "", 1F, 1F);
    }

    /** A weapon as the copy swings it: its reach, whether it takes both hands, its hold pose (Better Combat's, or empty) and its attacks in combo order. */
    public record Kit(double range, boolean twoHanded, String pose, List<Attack> attacks) {
        Attack attack(int combo) {
            return attacks.isEmpty() ? Attack.PLAIN : attacks.get(Math.floorMod(combo, attacks.size()));
        }
    }

    /** The kit of {@code weapon} held by {@code by} (its reach attribute past a player's 3 adds to the weapon's own, as for a player). */
    public static Kit kit(LivingEntity by, ItemStack weapon) {
        double extra = Math.max(0, by.getAttributeValue(net.minecraftforge.common.ForgeMod.ENTITY_REACH.get()) - 3.0);
        if (BC && !weapon.isEmpty()) {
            try {
                Kit k = Bc.kit(by, weapon, extra);
                if (k != null) return k;
            } catch (Throwable e) {
                com.groid.cinematics.GroidCinematics.LOG.warn("[azazel] Better Combat's attacks for {} could not be read: {}", weapon, e.toString());
            }
        }
        return new Kit(3.0 + extra, false, "", List.of());
    }

    // ------------------------------------------------------------------ which weapon

    /**
     * The weapon {@code p} would fight it with: of everything in their hands and inventory, the melee weapon with the highest damage as they
     * would swing it (their base, its own modifiers, Apotheosis's and other mods' included, and Sharpness); digging tools count only if
     * nothing else does; a bow or crossbow only with no melee weapon at all. Empty if they carry no weapon.
     */
    public static ItemStack best(ServerPlayer p) {
        List<ItemStack> all = new ArrayList<>();
        all.add(p.getMainHandItem());
        all.add(p.getOffhandItem());
        all.addAll(p.getInventory().items);
        double fist = p.getAttributeBaseValue(Attributes.ATTACK_DAMAGE);
        ItemStack weapon = ItemStack.EMPTY, tool = ItemStack.EMPTY, ranged = ItemStack.EMPTY;
        double wd = fist, td = fist;
        for (ItemStack s : all) {
            if (s.isEmpty()) continue;
            if (s.getItem() instanceof ProjectileWeaponItem) {
                if (ranged.isEmpty()) ranged = s;
                continue;
            }
            double d = damage(p, s);
            if (d <= fist) continue;
            if (digger(s)) {
                if (d > td) {
                    td = d;
                    tool = s;
                }
            } else if (d > wd) {
                wd = d;
                weapon = s;
            }
        }
        if (!weapon.isEmpty()) return weapon;
        if (!ranged.isEmpty()) return ranged;
        return tool;
    }

    /** A pickaxe, shovel or hoe (an axe is a weapon). */
    private static boolean digger(ItemStack s) {
        if (s.getItem() instanceof AxeItem || s.canPerformAction(ToolActions.SWORD_SWEEP)) return false;
        return s.getItem() instanceof DiggerItem || s.canPerformAction(ToolActions.PICKAXE_DIG) || s.canPerformAction(ToolActions.SHOVEL_DIG)
                || s.canPerformAction(ToolActions.HOE_DIG);
    }

    /** {@code p}'s attack damage with {@code s} in their main hand. */
    static double damage(ServerPlayer p, ItemStack s) {
        Multimap<Attribute, AttributeModifier> mods = s.getAttributeModifiers(EquipmentSlot.MAINHAND);
        double add = 0, base = 0, total = 1;
        for (AttributeModifier m : mods.get(Attributes.ATTACK_DAMAGE)) {
            switch (m.getOperation()) {
                case ADDITION -> add += m.getAmount();
                case MULTIPLY_BASE -> base += m.getAmount();
                case MULTIPLY_TOTAL -> total *= 1 + m.getAmount();
            }
        }
        return (p.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) + add) * (1 + base) * total + EnchantmentHelper.getDamageBonus(s, MobType.UNDEFINED);
    }

    // ------------------------------------------------------------------ Simply Swords

    /** Is {@code s} one of Simply Swords' (then its own hit and powers are used)? */
    static boolean simply(ItemStack s) {
        if (!SS || s.isEmpty()) return false;
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(s.getItem());
        return id != null && id.getNamespace().equals("simplyswords");
    }

    /** {@code by}'s blow with Simply Swords' {@code weapon} on {@code target} for {@code damage}: through its own entity hit. Did it land? */
    static boolean hit(ItemStack weapon, LivingEntity by, LivingEntity target, float damage) {
        try {
            return Ss.hit(weapon, by, target, damage);
        } catch (Throwable e) {
            com.groid.cinematics.GroidCinematics.LOG.warn("[azazel] Simply Swords' hit failed, a plain blow instead: {}", e.toString());
            return target.hurt(by.damageSources().mobAttack(by), damage);
        }
    }

    /** A swing of Simply Swords' {@code weapon}: its on-swing powers. */
    static void swung(ItemStack weapon, ServerLevel level, LivingEntity by) {
        if (!simply(weapon)) return;
        try {
            Ss.swung(weapon, level, by);
        } catch (Throwable ignored) {
            // its swing powers are a flourish; the blow still lands
        }
    }

    /** {@code by} uses its Simply Swords weapon's right-click power at {@code target}, if it can now. Was it used? */
    static boolean ability(ServerLevel level, ItemStack weapon, LivingEntity by, LivingEntity target) {
        if (!simply(weapon)) return false;
        try {
            return Ss.ability(level, weapon, by, target);
        } catch (Throwable e) {
            return false;
        }
    }

    /** {@code id} as a sound to play (any namespace: Better Combat's and Simply Swords' are registered on the client), or null. */
    static SoundEvent sound(String id) {
        if (id == null || id.isEmpty()) return null;
        ResourceLocation rl = ResourceLocation.tryParse(id);
        return rl == null ? null : SoundEvent.createVariableRangeEvent(rl);
    }

    /** Better Combat (compile only; loaded only when installed). */
    private static final class Bc {
        static Kit kit(LivingEntity by, ItemStack weapon, double extra) {
            net.bettercombat.api.WeaponAttributes a = net.bettercombat.logic.WeaponRegistry.getAttributes(weapon);
            if (a == null || a.attacks() == null || a.attacks().length == 0) return null;
            boolean offEmpty = by.getOffhandItem().isEmpty(), offShield = by.getOffhandItem().canPerformAction(ToolActions.SHIELD_BLOCK);
            List<Attack> out = new ArrayList<>();
            for (var at : a.attacks()) {
                if (at == null || !usable(at.conditions(), offEmpty, offShield)) continue;
                var sw = at.swingSound();
                var im = at.impactSound();
                out.add(new Attack(at.animation() == null ? "" : at.animation(), at.damageMultiplier() <= 0 ? 1.0 : at.damageMultiplier(),
                        at.upswing() <= 0 ? 0.5 : Math.min(0.9, at.upswing()), at.angle(), sw == null || sw.id() == null ? "" : sw.id(), sw == null ? 1F : sw.pitch(),
                        sw == null ? 1F : sw.volume(), im == null || im.id() == null ? "" : im.id(), im == null ? 1F : im.pitch(), im == null ? 1F : im.volume()));
            }
            if (out.isEmpty()) return null;
            return new Kit(a.attackRange() + extra, a.isTwoHanded(), a.pose() == null ? "" : a.pose(), out);
        }

        /** Its main hand's attacks only, as a player swings without dual wielding or a mount. */
        private static boolean usable(net.bettercombat.api.WeaponAttributes.Condition[] conds, boolean offEmpty, boolean offShield) {
            if (conds == null) return true;
            for (var c : conds) {
                boolean ok = switch (c) {
                    case NOT_DUAL_WIELDING, MAIN_HAND_ONLY, NOT_MOUNTED -> true;
                    case NO_OFFHAND_ITEM -> offEmpty;
                    case OFF_HAND_SHIELD -> offShield;
                    default -> false;               // dual wielding, the off hand, mounted
                };
                if (!ok) return false;
            }
            return true;
        }
    }

    /**
     * Simply Swords' entity API ({@code net.sweenus.simplyswords.api.SimplySwordsAPI}), called by name as {@code SimplySwordsCompat} calls
     * it: compiling against its jar changes which of the two Simply Tooltips copies the dev client loads, and that one fails.
     */
    private static final class Ss {
        private static final Class<?> API, CTX;
        private static final Object MOB;
        private static final java.lang.reflect.Method HIT, SWING, OF, CAN, TRY;

        static {
            try {
                API = Class.forName("net.sweenus.simplyswords.api.SimplySwordsAPI");
                CTX = Class.forName("net.sweenus.simplyswords.api.WeaponAbilityContext");
                Class<?> source = Class.forName("net.sweenus.simplyswords.api.WeaponAbilityActivationSource");
                MOB = source.getField("MOB").get(null);
                HIT = API.getMethod("applyEntityWeaponHit", ItemStack.class, LivingEntity.class, LivingEntity.class, float.class);
                SWING = API.getMethod("onWeaponSwing", ItemStack.class, ServerLevel.class, LivingEntity.class, InteractionHand.class);
                OF = CTX.getMethod("of", ServerLevel.class, ItemStack.class, LivingEntity.class, ServerPlayer.class, LivingEntity.class, InteractionHand.class, source);
                CAN = API.getMethod("canActivateWeaponAbility", CTX);
                TRY = API.getMethod("tryActivateWeaponAbility", CTX);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Simply Swords' entity API was not found", e);
            }
        }

        static boolean hit(ItemStack weapon, LivingEntity by, LivingEntity target, float damage) throws ReflectiveOperationException {
            return (boolean) HIT.invoke(null, weapon, by, target, damage);
        }

        static void swung(ItemStack weapon, ServerLevel level, LivingEntity by) throws ReflectiveOperationException {
            SWING.invoke(null, weapon, level, by, InteractionHand.MAIN_HAND);
        }

        static boolean ability(ServerLevel level, ItemStack weapon, LivingEntity by, LivingEntity target) throws ReflectiveOperationException {
            Object ctx = OF.invoke(null, level, weapon, by, null, target, InteractionHand.MAIN_HAND, MOB);
            return (boolean) CAN.invoke(null, ctx) && (boolean) TRY.invoke(null, ctx);
        }
    }
}
