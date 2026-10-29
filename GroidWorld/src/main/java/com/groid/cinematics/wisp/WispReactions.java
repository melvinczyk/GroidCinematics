package com.groid.cinematics.wisp;

import com.groid.cinematics.helvar.army.SoulRiders;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.AnimalTameEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingUseTotemEvent;
import net.minecraftforge.event.entity.player.PlayerDestroyItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerXpEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * What the Wisp notices without being asked, beyond what {@link Wisps} already does: the things that happen to a player (a new dimension, a boss down, a
 * totem popped, a tool broken, a rare thing crafted) and the slow things (a pack that is full, gear nearly worn out, a stomach that is empty, a soul being
 * drunk away). Every one goes through {@link Wisps#remark}, so it speaks only if it is out, not away and not asked to be quiet, and not over what it just said.
 */
public final class WispReactions {
    private static final Map<UUID, Long> GEAR = new HashMap<>();                   // player -> when it may mention their gear again

    private WispReactions() {}

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        WispLore.dimension(p, e.getTo());
        if (e.getTo() != Level.OVERWORLD && p.getRandom().nextInt(3) == 0) WispCare.later(p, "tip_prepare");
        String known = WispKnow.entering(p.serverLevel(), p.serverLevel().random);
        if (known != null) {
            Wisps.remark(p, 0.7, 120, known);
            return;
        }
        if (e.getTo() == Level.NETHER) Wisps.remark(p, 0.7, 120, "The Nether. Everything here is on fire or about to be. Stay close.", "Hot. Watch the ceilings, the lava and the ghasts. In that order.");
        else if (e.getTo() == Level.END) Wisps.remark(p, 0.2, 120, "The End. I don't think I'm allowed past here. Good luck.");
        else if (e.getTo() == Level.OVERWORLD && e.getFrom() != Level.OVERWORLD) Wisps.remark(p, 0.7, 120, "Back under a sky. I missed it. Mostly the light.", "Home, or near enough.");
    }

    @SubscribeEvent
    public static void crafted(PlayerEvent.ItemCraftedEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var key = ForgeRegistries.ITEMS.getKey(e.getCrafting().getItem());
        if (key == null) return;
        String n = key.getPath();
        if ((n.startsWith("netherite_") || n.startsWith("diamond_")) && !n.endsWith("scrap") && !n.endsWith("ingot") && !n.endsWith("block") && !n.endsWith("upgrade_smithing_template")) WispNews.add(p, "upgrade", "a " + n.replace('_', ' '));
        if (n.equals("beacon") || n.equals("conduit")) Wisps.remark(p, 0.6, 180, "A " + n + "! Now we're getting somewhere. A bit of light, a lot of ego.");
        else if (n.startsWith("netherite_") && !n.endsWith("scrap")) Wisps.remark(p, 0.5, 180, "Netherite. I'd say shiny, but it's mostly dark. Very smart, though.");
        else if (n.equals("enchanting_table") || n.equals("anvil") || n.equals("smithing_table")) Wisps.remark(p, 0.3, 240, "Ooh. Proper tools. Please don't hit your thumb. Mine are imaginary.");
        else if (n.equals("totem_of_undying") || n.equals("elytra")) Wisps.remark(p, 0.5, 240, "That looks expensive.");
    }

    @SubscribeEvent
    public static void broke(PlayerDestroyItemEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && !p.isCreative() && !e.getOriginal().isEmpty())
            Wisps.remark(p, 0.2, 90, "There goes your " + e.getOriginal().getHoverName().getString() + ". I'd say sorry, but it wasn't me.", "Snap. Have a spare? Please say you have a spare.");
    }

    @SubscribeEvent
    public static void totem(LivingUseTotemEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) Wisps.remark(p, 0.9, 20, "THAT WAS CLOSE. I'm taking some of the credit.", "Don't do that to me. I'm all glow, I have no nerves, and I still felt it.");
    }

    @SubscribeEvent
    public static void level(PlayerXpEvent.LevelChange e) {
        if (e.getEntity() instanceof ServerPlayer p && e.getLevels() > 0 && p.experienceLevel > 0 && p.experienceLevel % 10 == 0)
            Wisps.remark(p, 0.2, 300, "Level " + p.experienceLevel + ". Look at you.", "Level " + p.experienceLevel + ". Spend it on something good. Or hoard it. I'd hoard it.");
    }

    @SubscribeEvent
    public static void tamed(AnimalTameEvent e) {
        if (!(e.getTamer() instanceof ServerPlayer p)) return;
        WispFeelings.kindness(p, 2, p.level().getGameTime());                           // a friend made: it likes them for it
        String line = WispLines.say(p, "kind_tame");
        Wisps.remark(p, 0.6, 120, line != null ? line : "A friend! I'm not jealous. A little jealous.");
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void died(LivingDeathEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) {                                 // they died anyway: nothing to thank a totem-grab for
            WispSave.cleared(sp);
            return;
        }
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || e.getEntity() instanceof ServerPlayer) return;
        if (e.getEntity() instanceof com.groid.cinematics.helvar.host.RiderKnight rk && rk.isPale()) {
            Wisps.remark(p, 1.0, 20, "The Pale Rider's DOWN. I... you actually did it. I'm going to need a moment.", "Pale Rider, felled. Whatever he sends next, it'll have heard about that.");
            return;
        }
        if (e.getEntity() instanceof com.groid.cinematics.helvar.host.RiderKnight) {
            Wisps.remark(p, 1.0, 20, "The Rider falls. ...I'm not sure I'm allowed to cheer. I'm cheering.", "He's down. Your soul's yours again. Helvar will have noticed.");
            return;
        }
        WispLore.killed(p, e.getEntity());
        if (WispFights.bossDown(p, e.getEntity())) return;
        var key = ForgeRegistries.ENTITY_TYPES.getKey(e.getEntity().getType());
        if (key == null) return;
        switch (key.getPath()) {
            case "wither" -> Wisps.remark(p, 0.9, 20, "The Wither. Down. I did nothing. Supportively.");
            case "ender_dragon" -> Wisps.remark(p, 0.2, 20, "The dragon. Done. I'd say 'that's the end' but I'll be tactful.");
            case "warden" -> Wisps.remark(p, 0.9, 20, "The Warden... is down?! I'm going to need a moment.");
            case "elder_guardian" -> Wisps.remark(p, 0.6, 20, "Elder guardian. Gone. My glow stopped shaking. A little.");
            default -> {
            }
        }
    }

    /** Every two seconds per player (called from {@link Wisps}): the slow things. */
    static void tick(ServerLevel level, ServerPlayer p) {
        if (p.isCreative() || p.isSpectator()) return;
        WispFights.tick(level, p);
        WispSave.tick(level, p);
        WispCare.autopsy(level, p);
        WispCare.armor(level, p);
        WispCare.relics(level, p);
        WispCare.dive(level, p);
        WispWhispers.tick(level, p);
        WispLore.tick(level, p);
        WispKnow.tick(level, p);
        long now = level.getGameTime();
        int debt = p.getPersistentData().getInt(SoulRiders.DEBT);
        if (debt >= 3) {
            Wisps.remark(p, 0.9, 40, "Your soul's draining. That's your maximum health going. Kill the knight and it all comes back.", "It's drinking you. Every heart it takes comes back when he falls.");
            return;
        }
        if (now < GEAR.getOrDefault(p.getUUID(), 0L)) return;
        boolean hostile = !level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(14), m -> m instanceof Enemy && m.isAlive() && m.getTarget() == p).isEmpty();
        if (hostile) return;
        for (ItemStack s : p.getAllSlots()) {
            if (!s.isDamageableItem() || s.getMaxDamage() < 100 || s.getDamageValue() < s.getMaxDamage() * 0.92F) continue;
            GEAR.put(p.getUUID(), now + 20 * 150);
            Wisps.remark(p, 0.4, 60, "Your " + s.getHoverName().getString() + " is nearly gone. Mend it, or say goodbye.", "That " + s.getHoverName().getString() + " is on its last legs. It has legs?");
            return;
        }
        int free = 0;
        for (ItemStack s : p.getInventory().items) if (s.isEmpty()) free++;
        if (free >= 1 && free <= 2 && now >= GEAR.getOrDefault(p.getUUID(), 0L)) {
            int d = WispStash.nearestChest(level, p);
            if (d >= 0) {
                GEAR.put(p.getUUID(), now + 20 * 240);
                Wisps.remark(p, 0.3, 60, "Your pack is nearly full. One of your chests is " + d + " blocks away: say 'put my stuff away' and I'll top them up.", "Only " + free + " slot" + (free == 1 ? "" : "s") + " free. A chest of yours is close (" + d + " blocks). 'Put my stuff away' and I'll see to it.");
                return;
            }
        }
        if (free == 0) {
            GEAR.put(p.getUUID(), now + 20 * 150);
            Wisps.remark(p, 0.3, 60, "Your pockets are completely full. Anything you pick up now falls out of the sky. Figuratively.", "No room. At all. I'd carry something, but I'm a light.");
        } else if (p.getFoodData().getFoodLevel() <= 5) {
            GEAR.put(p.getUUID(), now + 20 * 120);
            Wisps.remark(p, 0.4, 60, "Your stomach is filing a complaint. Eat something.", "You can't sprint hungry. You can't do much hungry. Eat.");
        }
    }
}
