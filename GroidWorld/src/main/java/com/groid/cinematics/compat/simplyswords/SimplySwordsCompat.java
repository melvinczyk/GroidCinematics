package com.groid.cinematics.compat.simplyswords;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.gear.weapon.Weapons;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ItemStackedOnOtherEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Simply Swords (only loaded with it installed): the boss weapons take its gem sockets and its awakening, through its own code (called by
 * name, so nothing here is compiled against it). Since 1.70 the mod keeps neither {@code runic_power} on the stack nor the old runic methods;
 * a power is a {@code GemPowerComponent} data component, and its own hooks only serve the weapons it lists in its config, so each half is
 * wired here on the boss weapons' behalf:
 * <ul>
 * <li><b>Gems</b>: right-click a Runefused or Netherfused Gem onto a boss weapon: Simply Swords' own socket code fills the weapon's empty
 * runic or nether slot, spends the gem and hands back any gem it displaced.</li>
 * <li><b>Power at work</b>: each blow the weapon lands runs the socketed powers' post-hit, and the weapon it is held in ticks their
 * passives (Simply Swords' own path for its uniques).</li>
 * <li><b>Awakening</b>: a boss weapon is registered with a profile of its own (no dormant penalty, its moves never sealed), so the Runic
 * Forge takes it and levels it 0&ndash;8 with Runic Tablets; its gem powers scale with the level as Simply Swords scales its own.</li>
 * <li><b>Legacy</b>: a weapon still carrying the old pre-1.70 {@code runic_power} tag has it turned into the matching socket component the
 * first time it is held or strikes.</li>
 * </ul>
 * Gem powers that are a held right-click of their own are not given to boss weapons: their right-click is the weapon's first move.
 */
public final class SimplySwordsCompat {
    private static final String API = "net.sweenus.simplyswords.api.SimplySwordsAPI";
    private static final String PROFILES = "net.sweenus.simplyswords.api.AwakeningProfileRegistry";
    private static final String PROFILE = "net.sweenus.simplyswords.api.AwakeningProfile";
    private static final String AWAKENING = "net.sweenus.simplyswords.api.AwakeningApi";
    private static final String FILLER = "net.sweenus.simplyswords.power.GemPowerFiller";
    private static final String POWER = "net.sweenus.simplyswords.power.GemPower";
    private static final String POWERS = "net.sweenus.simplyswords.registry.GemPowerRegistry";
    private static final String COMPONENT = "net.sweenus.simplyswords.power.GemPowerComponent";
    private static final String KEYS = "net.sweenus.simplyswords.registry.ComponentTypeRegistry";
    private static final String POWER_TYPE = "net.sweenus.simplyswords.power.PowerType";
    /** The pre-1.70 tag: a power's name on the stack. */
    private static final String LEGACY = "runic_power";

    private static boolean on;
    private static Class<?> filler;
    private static Method postHit, socketed, tips, component, registerProfile, levels, awakenable, tickPower, filledRunic, filledNether;
    private static Constructor<?> profileCtor;
    private static Method resolve, applicable, runic, nether, powerEmpty, keySet, componentEmpty;
    private static Method hasRunic, hasNether, runicId, netherId;
    private static Constructor<?> componentCtor;
    private static Object gemKey, netherType;

    private SimplySwordsCompat() {}

    /**
     * Called from the mod's constructor, before any item exists: the profiles wait for common setup, when the boss weapons are in the
     * registry (until then every id there resolves to air).
     */
    public static void init(net.minecraftforge.eventbus.api.IEventBus bus) {
        try {
            Class<?> api = Class.forName(API);
            Class<?> profiles = Class.forName(PROFILES);
            Class<?> profile = Class.forName(PROFILE);
            Class<?> awakening = Class.forName(AWAKENING);
            Class<?> comp = Class.forName(COMPONENT);
            Class<?> power = Class.forName(POWER);
            Class<?> type = Class.forName(POWER_TYPE);
            filler = Class.forName(FILLER);
            postHit = api.getMethod("postHitGemSocketLogic", ItemStack.class, LivingEntity.class, LivingEntity.class);
            socketed = api.getMethod("onClickedGemSocketLogic", ItemStack.class, ItemStack.class, Player.class, SlotAccess.class);
            tips = api.getMethod("appendTooltipGemSocketLogic", ItemStack.class, Level.class, List.class, TooltipFlag.class);
            component = api.getMethod("getComponent", ItemStack.class);
            registerProfile = profiles.getMethod("register", Item.class, profile);
            profileCtor = profile.getConstructor(float.class, float.class, int.class);
            levels = awakening.getMethod("getLevel", ItemStack.class);
            awakenable = profiles.getMethod("isAwakenable", ItemStack.class);
            tickPower = comp.getMethod("inventoryTick", ItemStack.class, Level.class, LivingEntity.class, int.class, boolean.class);
            filledRunic = comp.getMethod("hasRunicSlotFilled");
            filledNether = comp.getMethod("hasNetherSlotFilled");
            componentEmpty = comp.getMethod("isEmpty");
            runic = comp.getMethod("runic", ResourceLocation.class);
            nether = comp.getMethod("nether", ResourceLocation.class);
            hasRunic = comp.getMethod("hasRunicPower");
            hasNether = comp.getMethod("hasNetherPower");
            runicId = comp.getMethod("runicPower");
            netherId = comp.getMethod("netherPower");
            componentCtor = comp.getConstructor(boolean.class, boolean.class, ResourceLocation.class, ResourceLocation.class);
            resolve = Class.forName(POWERS).getMethod("resolve", ResourceLocation.class);
            applicable = power.getMethod("applicableTypes");
            powerEmpty = power.getMethod("isEmpty");
            netherType = type.getField("NETHER").get(null);
            Class<?> keys = Class.forName(KEYS);
            gemKey = keys.getField("GEM_POWER").get(null);
            keySet = gemKey.getClass().getMethod("set", ItemStack.class, Object.class);
        } catch (ReflectiveOperationException | LinkageError e) {
            GroidCinematics.LOG.warn("[simplyswords] its gem and awakening code was not found; no compat", e);
            return;
        }
        Weapons.onStrike(SimplySwordsCompat::struck);
        MinecraftForge.EVENT_BUS.register(SimplySwordsCompat.class);
        AwakenedAura.init();
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> MinecraftForge.EVENT_BUS.addListener(SimplySwordsCompat::tooltip));
        on = true;
        bus.addListener((net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork(SimplySwordsCompat::profiles));
    }

    /**
     * Every boss weapon is awakened the Simply Swords way: level 0 to 8, at its Runic Forge. Its profile keeps it whole while dormant (its
     * attributes and speed are not cut) and its own moves are not sealed, since they are not Simply Swords' ability.
     */
    private static void profiles() {
        int count = 0;
        try {
            Object profile = profileCtor.newInstance(1F, 1F, 0);
            for (ResourceLocation id : Weapons.all().keySet()) {
                Item item = ForgeRegistries.ITEMS.getValue(id);
                if (item == null || item == net.minecraft.world.item.Items.AIR) continue;
                registerProfile.invoke(null, item, profile);
                count++;
            }
        } catch (ReflectiveOperationException e) {
            GroidCinematics.LOG.warn("[simplyswords] could not register the boss weapons for awakening", e);
        }
        GroidCinematics.LOG.info("[simplyswords] gem sockets and awakening on {} boss weapons", count);
    }

    // ------------------------------------------------------------------ the gems

    private static boolean isGem(ItemStack stack) {
        return filler.isInstance(stack.getItem());
    }

    /** A gem onto a boss weapon (or the other way round): Simply Swords fills its socket and spends the gem. */
    @SubscribeEvent
    public static void stacked(ItemStackedOnOtherEvent e) {
        if (e.getClickAction() != ClickAction.SECONDARY) return;
        ItemStack carried = e.getCarriedItem(), under = e.getStackedOnItem();
        ItemStack weapon;
        ItemStack gem;
        if (Weapons.art(under) != null && isGem(carried)) {
            weapon = under;
            gem = carried;
        } else if (Weapons.art(carried) != null && isGem(under)) {
            weapon = carried;
            gem = under;
        } else {
            return;
        }
        if (!on) return;
        Player p = e.getPlayer();
        if (p.level().isClientSide) {
            e.setCanceled(true);
            return;
        }
        // the click is only taken when a socket really took the gem: a failed one falls through to the game's own behaviour
        if (socket(p, weapon, gem)) e.setCanceled(true);
    }

    /** {@code gem} into {@code weapon} through Simply Swords' own socket code: true when a socket took it (the gem is spent). */
    static boolean socket(Player p, ItemStack weapon, ItemStack gem) {
        try {
            legacy(weapon);
            open(weapon);
            Object before = component.invoke(null, weapon);
            boolean hadRunic = (Boolean) filledRunic.invoke(before), hadNether = (Boolean) filledNether.invoke(before);
            socketed.invoke(null, weapon, gem, p, SlotAccess.NULL);
            Object after = component.invoke(null, weapon);
            return ((Boolean) filledRunic.invoke(after) && !hadRunic) || ((Boolean) filledNether.invoke(after) && !hadNether);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            GroidCinematics.LOG.warn("[simplyswords] could not socket the gem", ex);
            return false;
        }
    }

    /** How awakened {@code weapon} is (0 to 8); 8 when it takes no awakening. */
    static int level(ItemStack weapon) {
        if (!on) return 8;
        try {
            return (Integer) levels.invoke(null, weapon);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return 8;
        }
    }

    /** True when {@code weapon} takes the mod's awakening: it was registered with a profile at {@link #init}. */
    static boolean awakenable(ItemStack weapon) {
        if (!on) return false;
        try {
            return (Boolean) awakenable.invoke(null, weapon);
        } catch (ReflectiveOperationException | RuntimeException e) {
            GroidCinematics.LOG.warn("[simplyswords] could not read whether the weapon takes awakening", e);
            return false;
        }
    }

    static void struck(ServerPlayer p, ItemStack weapon, LivingEntity victim) {
        if (!on) return;
        try {
            legacy(weapon);
            postHit.invoke(null, weapon, p, victim);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            GroidCinematics.LOG.debug("[simplyswords] its gem power failed on a blow", ex);
        }
    }

    /** The powers that live in the weapon while it is held (the same two slots Simply Swords ticks on its own uniques). */
    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !on || !(e.player instanceof ServerPlayer p) || !p.isAlive()) return;
        ItemStack main = p.getMainHandItem();
        if (Weapons.art(main) != null) held(p, main, EquipmentSlot.MAINHAND);
        ItemStack off = p.getOffhandItem();
        if (off != main && Weapons.art(off) != null) held(p, off, EquipmentSlot.OFFHAND);
    }

    private static void held(ServerPlayer p, ItemStack weapon, EquipmentSlot slot) {
        try {
            legacy(weapon);
            Object power = component.invoke(null, weapon);
            if ((Boolean) componentEmpty.invoke(power)) return;
            tickPower.invoke(power, weapon, p.level(), p, slot.getIndex(), p.getMainHandItem() == weapon);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            GroidCinematics.LOG.debug("[simplyswords] its gem power failed while held", ex);
        }
    }

    /**
     * A stack from before 1.70 carries its power as a name ({@code runic_power}); the mod now keeps it as a component. The name is looked up
     * among its powers and put in the slot its kind belongs to. Nothing is taken away on a failure: a name this version does not know, a slot
     * that already holds a power, or a lookup that throws all leave the stack exactly as it was (the tag then simply stays).
     */
    private static void legacy(ItemStack weapon) {
        CompoundTag tag = weapon.getTag();
        if (tag == null || !tag.contains(LEGACY, Tag.TAG_STRING)) return;
        String name = tag.getString(LEGACY);
        if (name.isEmpty()) {
            trim(weapon, LEGACY);
            return;
        }
        try {
            ResourceLocation id = new ResourceLocation("simplyswords", name);
            Object power = resolve.invoke(null, id);
            if (power == null || (Boolean) powerEmpty.invoke(power)) return;
            boolean netherPower = ((List<?>) applicable.invoke(power)).contains(netherType);
            Object current = component.invoke(null, weapon);
            ResourceLocation taken = (ResourceLocation) (netherPower ? netherId : runicId).invoke(current);
            boolean filled = (Boolean) (netherPower ? filledNether : filledRunic).invoke(current);
            if (filled && taken != null) return; // a socket already holds a power: never overwrite it
            Object fresh = (netherPower ? nether : runic).invoke(null, id);
            if (fresh == null) return;
            keySet.invoke(gemKey, weapon, fresh);
            open(weapon);
            trim(weapon, LEGACY);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            GroidCinematics.LOG.debug("[simplyswords] could not carry over the old power {}", name, ex);
        }
    }

    /** Drops one key from the stack's own tag (a copy, so the change is written back and saved), leaving every other key alone. */
    private static void trim(ItemStack weapon, String key) {
        CompoundTag tag = weapon.getTag();
        if (tag == null || !tag.contains(key)) return;
        CompoundTag copy = tag.copy();
        copy.remove(key);
        weapon.setTag(copy.isEmpty() ? null : copy);
    }

    /**
     * A gem needs a socket to go in, and a stack that never held one has neither open (Simply Swords opens them itself only for the items it
     * lists). Both are opened here, keeping any power already in a slot.
     */
    private static void open(ItemStack weapon) throws ReflectiveOperationException {
        Object current = component.invoke(null, weapon);
        if ((Boolean) hasRunic.invoke(current) && (Boolean) hasNether.invoke(current)) return;
        Object both = componentCtor.newInstance(true, true, runicId.invoke(current), netherId.invoke(current));
        keySet.invoke(gemKey, weapon, both);
    }

    // ------------------------------------------------------------------ what the weapon says

    private static void tooltip(ItemTooltipEvent e) {
        if (!on) return;
        ItemStack stack = e.getItemStack();
        if (Weapons.art(stack) == null) return;
        List<Component> tip = e.getToolTip();
        try {
            Player p = e.getEntity();
            tips.invoke(null, stack, p == null ? null : p.level(), tip, e.getFlags());
            int awake = level(stack);
            tip.add(Component.translatable("tooltip.simplyswords.awakening", awake, 8).withStyle(ChatFormatting.DARK_PURPLE));
            if (awake < 8) tip.add(Component.translatable("tooltip.simplyswords.awakening.upgrade_at_forge").withStyle(ChatFormatting.GRAY));
        } catch (ReflectiveOperationException | RuntimeException ex) {
            GroidCinematics.LOG.debug("[simplyswords] could not read the weapon's sockets", ex);
        }
    }
}
