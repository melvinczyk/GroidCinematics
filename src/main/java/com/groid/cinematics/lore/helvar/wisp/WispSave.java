package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * It saves their life. In battle mode, when they are about to go down and there is a totem anywhere in their pack, it trades it into their off hand
 * itself -- never spending the stack, only swapping it with whatever was there -- and tells them as much ("I just saved you, thank me later"). It
 * remembers: if they thank it once the fight has passed, and name the save ("thanks for saving my life", "thanks for the totem"), it is touched; a
 * bare "thanks" does not count, so it asks what for and keeps waiting. If the quiet returns and they never name it, it takes it badly and says so, and
 * their regard drops hard. The lines about it are in {@code wisp_lines_battle.txt} ({@code battle_saved}, {@code saved_thanked}, {@code saved_what}).
 */
final class WispSave {
    private WispSave() {}

    private static final String OWED = "GroidWispSaveOwed", AT = "GroidWispSaveAt";
    /** How low they must be (fraction of max health) before it reaches for the totem. */
    private static final double CRIT = 0.35;
    /** How long they have to thank it once the fight (and the battle mode) has passed (ticks), before it minds. */
    private static final long GRACE = 20L * 90;

    /** Is a thanks for a save still owed? */
    static boolean owes(ServerPlayer p) {
        return p.getPersistentData().getBoolean(OWED);
    }

    /** The words that actually name what it did -- a save, the totem, their life. A bare "thanks" is not one of them. */
    private static final java.util.regex.Pattern NAMED = java.util.regex.Pattern.compile(
            "\\b(?:save[ds]?|saving|saviour|savior|totem(?:s)?|li(?:fe|ves)|alive|di(?:e|ed|es|ing)|death|dead|resurrect(?:ed|ion)?|revive[ds]?|respawn(?:ed)?|survive[ds]?|off\\s*-?\\s*hand|(?:bring|brings|bringing|brought) me back|second chance|from the brink)\\b");

    /**
     * Does this thanks name the save (e.g. "thanks for saving my life") rather than just say "thanks"? A bare thanks must not clear the debt: it asks
     * what for, and keeps waiting.
     */
    static boolean named(String text) {
        return text != null && NAMED.matcher(text.toLowerCase(java.util.Locale.ROOT)).find();
    }

    /**
     * Every tick while it holds battle mode: if they are about to die with a totem on them, it moves it to the off hand. Cheap when nothing is wrong.
     */
    static void check(ServerLevel level, ServerPlayer p, Wisp w) {
        if (p.isCreative() || p.isSpectator() || !p.isAlive()) return;
        if (!WispBattle.on(p)) return;                                        // only the battle companion does this
        if (p.getHealth() / p.getMaxHealth() > CRIT) return;
        if (p.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return;            // already covered
        Inventory inv = p.getInventory();
        int slot = -1;
        for (int i = 0; i < inv.items.size(); i++) {
            if (inv.items.get(i).is(Items.TOTEM_OF_UNDYING)) {
                slot = i;
                break;
            }
        }
        if (slot < 0) return;                                                // no totem to reach for
        ItemStack want = inv.items.get(slot);                                // the totem comes to the off hand; the off-hand thing takes its slot
        inv.items.set(slot, inv.offhand.get(0));
        inv.offhand.set(0, want);
        inv.setChanged();
        p.inventoryMenu.broadcastChanges();
        p.containerMenu.broadcastChanges();
        CompoundTag d = p.getPersistentData();
        d.putBoolean(OWED, true);
        d.putLong(AT, level.getGameTime());
        if (w != null) {
            w.emote(Wisp.NOD);
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, w.getX(), w.getY() + 0.4, w.getZ(), 14, 0.3, 0.3, 0.3, 0.05);
            String line = WispLines.say(p, "battle_saved");
            if (line != null) w.tell(line, true);
        }
        WispTrace.note("saved their life: totem to off hand");
    }

    /** They thanked it. If a save was owed, that is what this is: the debt clears and it is touched. Returns its line, or null if nothing was owed. */
    static String thanked(ServerPlayer p, long now) {
        CompoundTag d = p.getPersistentData();
        if (!d.getBoolean(OWED)) return null;
        d.remove(OWED);
        d.remove(AT);
        WispFeelings.kindness(p, 4, now);                                     // a thank-you for a life is worth much more than for a chore
        WispTrace.note("thanked for the save");
        return WispLines.say(p, "saved_thanked");
    }

    /** They died anyway (the totem did not come through). Nothing to thank it for: the debt is dropped rather than held against them. */
    static void cleared(ServerPlayer p) {
        CompoundTag d = p.getPersistentData();
        d.remove(OWED);
        d.remove(AT);
    }

    /** Every couple of seconds: once the fight has passed with no thanks, it minds, hard. */
    static void tick(ServerLevel level, ServerPlayer p) {
        CompoundTag d = p.getPersistentData();
        if (!d.getBoolean(OWED)) return;
        long now = level.getGameTime();
        if (WispBattle.on(p) || WispFights.inFight(p, now)) {                 // still in it: the clock has not started
            d.putLong(AT, now);
            return;
        }
        if (now - d.getLong(AT) < GRACE) return;
        d.remove(OWED);
        d.remove(AT);
        WispFeelings.spurn(p, now);
        Wisp w = Wisps.existing(level, p);
        String line = WispLines.say(p, "saved_spurned");
        if (line != null && w != null && !w.leaving()) w.tell(line, false);
        WispTrace.note("spurned: never thanked for the save");
    }
}
