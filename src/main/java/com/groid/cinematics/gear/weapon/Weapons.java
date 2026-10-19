package com.groid.cinematics.gear.weapon;

import com.groid.cinematics.gear.armor.power.Powers;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.cinema.scene.SceneManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingSwapItemsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The boss weapons: a boss's own weapon (the mod's item, as the boss drops it or as it is made) does his moves in its holder's hands.
 * Right-click is the weapon's first move, sneak + right-click its second (the item's own right-click is replaced); swap hands (F) turns a
 * weapon with forms (Helvar's) from one to the other. Cooldowns are each move's own, kept with the holder's power state
 * ({@link Powers#use}) and told to their HUD ({@link CineNetwork.WeaponCd}); the moves use the armor powers' helpers (what is a foe, a
 * blow, a beat on the animation).
 */
public final class Weapons {
    public static final int FIRST = 0, SECOND = 1, MOVES = 2;
    /** The form a weapon with forms is in, on the stack. */
    public static final String FORM = "GroidForm";

    private static final Map<ResourceLocation, WeaponArt> ARTS = new LinkedHashMap<>();

    /** What other mods' systems (Simply Swords' runic powers) do when a boss weapon lands a blow. */
    public interface StrikeHook {
        void struck(ServerPlayer p, ItemStack weapon, LivingEntity victim);
    }

    private static final java.util.List<StrikeHook> HOOKS = new java.util.concurrent.CopyOnWriteArrayList<>();

    private Weapons() {}

    public static void onStrike(StrikeHook hook) {
        HOOKS.add(hook);
    }

    /** Called by the boss mod's compat: {@code item} the boss mod's weapon. */
    public static void register(ResourceLocation item, WeaponArt art) {
        ARTS.put(item, art);
    }

    public static boolean any() {
        return !ARTS.isEmpty();
    }

    public static Map<ResourceLocation, WeaponArt> all() {
        return ARTS;
    }

    @Nullable
    public static WeaponArt art(ItemStack stack) {
        if (stack.isEmpty()) return null;
        return ARTS.get(ForgeRegistries.ITEMS.getKey(stack.getItem()));
    }

    public static ResourceLocation id(ItemStack stack) {
        return ForgeRegistries.ITEMS.getKey(stack.getItem());
    }

    /** The form {@code stack} is in (0 for a weapon without forms). */
    public static int form(ItemStack stack) {
        WeaponArt art = art(stack);
        if (art == null || art.forms() < 2 || !stack.hasTag()) return 0;
        return Math.floorMod(stack.getTag().getInt(FORM), art.forms());
    }

    /** What the HUD and the cooldown packet call one form of a weapon: "id#form". */
    public static String key(ItemStack stack) {
        return id(stack) + "#" + form(stack);
    }

    // ------------------------------------------------------------------ the moves

    /** Right-click with a boss weapon: its move instead of the item's own use. Both sides (the client must not start the item's own use). */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void rightClick(PlayerInteractEvent.RightClickItem e) {
        if (e.getHand() != InteractionHand.MAIN_HAND) return;
        ItemStack stack = e.getItemStack();
        WeaponArt art = art(stack);
        if (art == null) return;
        e.setCanceled(true);
        Player p = e.getEntity();
        int move = p.isShiftKeyDown() ? SECOND : FIRST;
        if (!(p instanceof ServerPlayer sp)) {
            Boolean ready = net.minecraftforge.fml.DistExecutor.unsafeCallWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> com.groid.cinematics.gear.weapon.client.WeaponHud.ready(key(stack), move));
            e.setCancellationResult(ready == null || ready ? InteractionResult.SUCCESS : InteractionResult.FAIL);
            return;
        }
        e.setCancellationResult(InteractionResult.SUCCESS);
        use(sp, stack, move);
    }

    /** {@code p} does {@code move} of the weapon {@code stack} (in their main hand), if it is ready: true if it began. */
    public static boolean use(ServerPlayer p, ItemStack stack, int move) {
        WeaponArt art = art(stack);
        if (art == null || !p.isAlive() || p.isSpectator() || SceneManager.watching(p)) return false;
        int form = form(stack);
        Powers.Use u = Powers.use(p);
        String cd = "weapon:" + key(stack) + ":" + move;
        long now = p.level().getGameTime();
        Long ready = u.get(cd);
        if (ready != null && now < ready) return false;
        String before = u.move;
        u.move = "weapon." + id(stack).getPath() + "." + form + "." + move;
        if (!art.use(p, stack, form, move, u)) {
            u.move = before;
            return false;
        }
        int ticks = art.cooldown(form, move);
        u.data.put(cd, now + ticks);
        CineNetwork.send(p, new CineNetwork.WeaponCd(key(stack), move, ticks));
        return true;
    }

    /** A weapon whose item's own use is not kept ({@link WeaponArt#itemUse}): it is never begun (the Soul Great Sword's parry). */
    @SubscribeEvent
    public static void useStart(net.minecraftforge.event.entity.living.LivingEntityUseItemEvent.Start e) {
        WeaponArt art = art(e.getItem());
        if (art != null && !art.itemUse()) e.setCanceled(true);
    }

    /** Swap hands with a weapon of forms in the main hand: it turns to its next form instead. */
    @SubscribeEvent
    public static void swap(LivingSwapItemsEvent.Hands e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        ItemStack stack = p.getMainHandItem();
        WeaponArt art = art(stack);
        if (art == null || art.forms() < 2) return;
        e.setCanceled(true);
        turn(p);
    }

    /** The weapon of forms in {@code p}'s main hand turns to its next form. */
    public static void turn(ServerPlayer p) {
        ItemStack stack = p.getMainHandItem();
        WeaponArt art = art(stack);
        if (art == null || art.forms() < 2 || SceneManager.watching(p)) return;
        Powers.Use u = Powers.use(p);
        long now = p.level().getGameTime();
        Long ready = u.get("weapon:form");
        if (ready != null && now < ready) return;
        u.data.put("weapon:form", now + 20);
        int to = (form(stack) + 1) % art.forms();
        stack.getOrCreateTag().putInt(FORM, to);
        art.formed(p, stack, to);
        // the HUD shows the new form's moves, with their own cooldowns
        for (int m = 0; m < MOVES; m++) {
            Long r = u.get("weapon:" + key(stack) + ":" + m);
            CineNetwork.send(p, new CineNetwork.WeaponCd(key(stack), m, r == null ? 0 : (int) Math.max(0, r - now)));
        }
    }

    /** Boss weapons whose blow is set here: the Soul Great Sword hits for 19, Helvar's sword for 25 (the hand's 1 and the blade's rest). */
    @SubscribeEvent
    public static void attributes(net.minecraftforge.event.ItemAttributeModifierEvent e) {
        if (e.getSlotType() != net.minecraft.world.entity.EquipmentSlot.MAINHAND) return;
        ResourceLocation id = id(e.getItemStack());
        double hit = id == null ? 0 : id.toString().equals("legendary_monsters:soul_great_sword") ? 19 : id.toString().equals("block_factorys_bosses:knight_sword") ? 25 : 0;
        if (hit == 0) return;
        e.removeAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        e.addModifier(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                java.util.UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF"), "Weapon modifier", hit - 1, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
    }

    /** A blow struck with a boss weapon in hand: the form's own edge. */
    @SubscribeEvent
    public static void hurt(LivingHurtEvent e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || e.getSource().getDirectEntity() != p || !e.getSource().is(DamageTypes.PLAYER_ATTACK)) return;
        ItemStack stack = p.getMainHandItem();
        WeaponArt art = art(stack);
        if (art == null) return;
        e.setAmount(art.strike(p, stack, form(stack), e.getEntity(), e.getAmount()));
        for (StrikeHook h : HOOKS) h.struck(p, stack, e.getEntity());
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || !p.isAlive()) return;
        ItemStack stack = p.getMainHandItem();
        WeaponArt art = art(stack);
        if (art == null) return;
        if (!art.itemUse() && p.isUsingItem() && p.getUseItem() == stack) p.stopUsingItem();
        art.held(p, stack, form(stack), Powers.use(p));
    }
}
