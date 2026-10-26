package com.groid.cinematics.compat.simplyswords;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.gear.weapon.Weapons;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ItemStackedOnOtherEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Simply Swords (only loaded with it installed). Its runic powers work on the boss weapons as they do on its own runic blades, through its
 * own code (called by name, so nothing here is compiled against it): a power lives on the weapon as {@code runic_power}.
 * <ul>
 * <li><b>Runic Tablet</b>: right-click it onto a boss weapon in an inventory and the weapon is identified: a power of the tablet's kind,
 * chosen as Simply Swords chooses one. The tablet is spent.</li>
 * <li><b>Runefused and Netherfused Gems</b>: right-click one onto a boss weapon: the gem's power is set into the weapon (the gem's own,
 * or a fresh one if it has not been identified), and the gem is spent. A weapon already holding a power is refitted (the old one is lost).</li>
 * <li>Each blow the weapon lands then does what its power does (Simply Swords' own post-hit), and its tooltip tells the power in
 * Simply Swords' own words.</li>
 * </ul>
 */
public final class SimplySwordsCompat {
    private static final String POWER = "runic_power";
    private static Class<?> helper, runic;
    private static final Map<String, Method> HITS = new HashMap<>();

    private SimplySwordsCompat() {}

    public static void init() {
        try {
            helper = Class.forName("net.sweenus.simplyswords.util.HelperMethods");
            runic = Class.forName("net.sweenus.simplyswords.util.RunicMethods");
        } catch (ClassNotFoundException e) {
            GroidCinematics.LOG.warn("[simplyswords] its runic code was not found; no runic compat", e);
            return;
        }
        for (Method m : runic.getDeclaredMethods()) {
            if (m.getName().startsWith("postHitRunic") || m.getName().startsWith("postHitNether")) HITS.put(m.getName().toLowerCase(Locale.ROOT), m);
        }
        Weapons.onStrike(SimplySwordsCompat::struck);
        MinecraftForge.EVENT_BUS.register(SimplySwordsCompat.class);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> MinecraftForge.EVENT_BUS.addListener(SimplySwordsCompat::tooltip));
    }

    private static String simple(ItemStack s) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(s.getItem());
        return id != null && id.getNamespace().equals("simplyswords") ? id.getPath() : "";
    }

    private static String choose(String method) {
        try {
            return (String) helper.getMethod(method).invoke(null);
        } catch (ReflectiveOperationException e) {
            return "";
        }
    }

    // ------------------------------------------------------------------ the tablet and the gems

    /** A tablet or a gem on a boss weapon (right-click, either one on the cursor): the power is set into the weapon. */
    @SubscribeEvent
    public static void stacked(ItemStackedOnOtherEvent e) {
        if (e.getClickAction() != ClickAction.SECONDARY) return;
        ItemStack carried = e.getCarriedItem(), under = e.getStackedOnItem();
        ItemStack weapon, mod;
        if (Weapons.art(under) != null && !simple(carried).isEmpty()) {
            weapon = under;
            mod = carried;
        } else if (Weapons.art(carried) != null && !simple(under).isEmpty()) {
            weapon = carried;
            mod = under;
        } else {
            return;
        }
        String power = switch (simple(mod)) {
            case "runic_tablet" -> choose("chooseRunicPower");
            case "runefused_gem" -> given(mod, "chooseRunefusedPower");
            case "netherfused_gem" -> given(mod, "chooseNetherfusedPower");
            default -> "";
        };
        if (power.isEmpty()) return;
        e.setCanceled(true);
        if (e.getPlayer().level().isClientSide) return;
        weapon.getOrCreateTag().putString(POWER, power);
        mod.shrink(1);
        e.getPlayer().level().playSound(null, e.getPlayer().blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1F, 0.8F);
        e.getPlayer().displayClientMessage(Component.translatable("item.simplyswords.uniquesworditem.runefused_power." + base(power)).withStyle(style("runic")), true);
    }

    /** The gem's own power, or (it has not been identified) a fresh one. */
    private static String given(ItemStack gem, String chooser) {
        String own = gem.hasTag() ? gem.getTag().getString(POWER) : "";
        return own.isEmpty() ? choose(chooser) : own;
    }

    private static String base(String power) {
        return power.startsWith("greater_") ? power.substring(8) : power;
    }

    // ------------------------------------------------------------------ the power at work

    private static void struck(ServerPlayer p, ItemStack weapon, LivingEntity victim) {
        String power = weapon.hasTag() ? weapon.getTag().getString(POWER) : "";
        if (power.isEmpty()) return;
        String key = "posthit" + (power.startsWith("echo") || power.startsWith("berserk") || power.startsWith("radiance") || power.startsWith("onslaught")
                || power.startsWith("nullification") ? "nether" : "runic") + power.replace("_", "").toLowerCase(Locale.ROOT);
        Method m = HITS.get(key);
        if (m == null) return;
        try {
            Class<?>[] t = m.getParameterTypes();
            Object[] a = t.length == 1 ? new Object[] {p} : t.length == 2 ? new Object[] {victim, p} : new Object[] {weapon, victim, p};
            m.invoke(null, a);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            GroidCinematics.LOG.debug("[simplyswords] {} failed", key, ex);
        }
    }

    // ------------------------------------------------------------------ what the weapon says

    private static Style style(String name) {
        try {
            return (Style) helper.getMethod("getStyle", String.class).invoke(null, name);
        } catch (ReflectiveOperationException e) {
            return Style.EMPTY.withColor(ChatFormatting.LIGHT_PURPLE);
        }
    }

    private static void tooltip(ItemTooltipEvent e) {
        ItemStack s = e.getItemStack();
        if (!s.hasTag() || Weapons.art(s) == null) return;
        String power = s.getTag().getString(POWER);
        if (power.isEmpty()) return;
        Style runic = style("runic"), text = style("text");
        e.getToolTip().add(Component.literal(""));
        if (power.startsWith("greater_")) e.getToolTip().add(Component.translatable("item.simplyswords.greater_runic_power").withStyle(runic));
        String b = base(power);
        Supplier<Component> name = () -> Component.translatable("item.simplyswords.uniquesworditem.runefused_power." + b).withStyle(runic);
        if (net.minecraft.locale.Language.getInstance().has("item.simplyswords.uniquesworditem.runefused_power." + b)) e.getToolTip().add(name.get());
        else e.getToolTip().add(Component.literal(Character.toUpperCase(b.charAt(0)) + b.substring(1).replace('_', ' ')).withStyle(runic));
        for (String line : new String[] {"item.simplyswords." + b.replace("_", "") + "sworditem.tooltip2", "item.simplyswords." + b.replace("_", "") + "sworditem.tooltip3"})
            if (net.minecraft.locale.Language.getInstance().has(line)) e.getToolTip().add(Component.translatable(line).withStyle(text));
    }
}
