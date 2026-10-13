package com.groid.cinematics.lore.helvar.army;

import com.groid.cinematics.CineConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * A diagnostic for one-shots. When a player dies, one line goes to the server log saying what the game believed killed them, what
 * that thing was holding, and what its attack damage really was (base, total, and every modifier on it), beside the victim's own
 * health and armour. That is what tells an outside hand apart from this mod's army: the host caps a Soul Zombie's blow at about
 * seventeen, so any blow far past that was <b>not</b> the mod's doing (a datapack, a KubeJS stat script, a difficulty mod, a weapon
 * it picked up, or a maximum-health drain that made an ordinary blow fatal). Turn it off with {@code diagnostics.deathTrace = false}.
 */
public final class DeathTrace {
    private static final org.apache.logging.log4j.Logger LOG = org.apache.logging.log4j.LogManager.getLogger("groidcinematics");

    /** Each player's last blow: the raw amount before armour, the health they had going into it, the amount after armour, and when. */
    private static final Map<UUID, Blow> LAST = Collections.synchronizedMap(new WeakHashMap<>());

    private DeathTrace() {}

    private record Blow(float raw, float health, float afterArmour, long time) {}

    /** The blow before armour: {@code getAmount()} is still the raw number, and {@code getHealth()} the health it is about to take. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void hurt(LivingHurtEvent e) {
        if (e.getEntity() instanceof ServerPlayer p)
            LAST.put(p.getUUID(), new Blow(e.getAmount(), e.getEntity().getHealth(), 0F, e.getEntity().level().getGameTime()));
    }

    /** The same blow after armour (before absorption): the number that is actually taken off the health bar. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void damaged(LivingDamageEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var prev = LAST.get(p.getUUID());
        if (prev != null && e.getEntity().level().getGameTime() - prev.time() <= 1) LAST.put(p.getUUID(), new Blow(prev.raw(), prev.health(), e.getAmount(), prev.time()));
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        if (!CineConfig.DEATH_TRACE.get() || !(e.getEntity() instanceof ServerPlayer p)) return;
        DamageSource src = e.getSource();
        Blow last = LAST.remove(p.getUUID());
        // only the fatal blow: one from this tick, not a stale one from minutes ago
        boolean fresh = last != null && p.level().getGameTime() - last.time() <= 4;
        String blow = fresh ? num(last.raw()) + " raw / " + num(last.afterArmour()) + " after armour" : "?";
        String before = fresh ? num(last.health()) : "?";
        LOG.info("[death] {} (maxHealth {}, armour {}, toughness {}) at {} {} {} {}: {}; blow {}; health before {}; msg '{}' [{}]; killer {}; direct {}; holding {}; attack {}",
                p.getName().getString(), num(p.getMaxHealth()), p.getArmorValue(), num((float) p.getAttributeValue(Attributes.ARMOR_TOUGHNESS)),
                p.level().dimension().location(), (int) p.getX(), (int) p.getY(), (int) p.getZ(),
                src.getLocalizedDeathMessage(p).getString(), blow, before, src.getMsgId(),
                what(src.getEntity()), what(src.getDirectEntity()), holding(src.getEntity()), attack(src.getEntity()));
    }

    /** An entity as the log should name it: its id, its custom name if it has one, whether it is this mod's, and its uuid. */
    private static String what(Entity e) {
        if (e == null) return "-";
        ResourceLocation k = ForgeRegistries.ENTITY_TYPES.getKey(e.getType());
        String s = (k == null ? "?" : k.toString()) + " " + e.getUUID();
        if (e.hasCustomName()) s += " \"" + e.getCustomName().getString() + "\"";
        if (NoGrief.ours(e)) s += " (ours)";
        return s;
    }

    private static String holding(Entity e) {
        if (!(e instanceof LivingEntity le)) return "-";
        ItemStack s = le.getMainHandItem();
        if (s.isEmpty()) return "empty";
        ResourceLocation k = ForgeRegistries.ITEMS.getKey(s.getItem());
        return s.getCount() + "x " + (k == null ? "?" : k);
    }

    /** The killer's attack damage, base and total, with every modifier named: an outside hand shows up here as a big total. */
    private static String attack(Entity e) {
        if (!(e instanceof LivingEntity le)) return "-";
        AttributeInstance a = le.getAttribute(Attributes.ATTACK_DAMAGE);
        if (a == null) return "none";
        StringBuilder sb = new StringBuilder("base ").append(num((float) a.getBaseValue())).append(", total ").append(num((float) a.getValue()));
        for (AttributeModifier m : a.getModifiers()) {
            sb.append("; ").append(m.getName()).append(' ').append(num((float) m.getAmount())).append(' ').append(m.getOperation());
        }
        return sb.toString();
    }

    private static String num(float v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }
}
