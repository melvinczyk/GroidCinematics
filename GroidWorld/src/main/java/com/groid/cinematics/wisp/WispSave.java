package com.groid.cinematics.wisp;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * It saves their life. While their wisp is out (battle mode or not) a blow that would kill them spends a totem they are simply carrying -- in any slot of the pack or the hotbar, never
 * moved into a hand, never asked for ("wisp totem" is still there for that) -- exactly as a held totem would have been spent: one off the stack, health back
 * to one, the same effects and the same pop on every client. It tells them so ("I just saved you, thank me later"). It remembers: if they thank it once the
 * fight has passed, and name the save ("thanks for saving my life", "thanks for the totem"), it is touched; a bare "thanks" does not count, so it asks what
 * for and keeps waiting. If the quiet returns and they never name it, it takes it badly and says so, and their regard drops hard. The lines about it are in
 * {@code wisp_lines_battle.txt} ({@code battle_saved}, {@code saved_thanked}, {@code saved_what}).
 */
public final class WispSave {
    private WispSave() {}

    private static final String OWED = "GroidWispSaveOwed", AT = "GroidWispSaveAt";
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
     * The totem fires from where it lies: a killing blow while their wisp is out spends a totem found anywhere in their pack or hotbar, hands untouched,
     * and leaves them standing exactly as a held one would have. It runs last, so the fight and the wound memory have the blow first, and cancels it -- they
     * take the hit, they simply do not go down from it. Nothing fires for a wound that would not kill them, for a blow a held totem would have answered, or
     * for damage a totem cannot answer anyway ({@code BYPASSES_INVULNERABILITY}, the void and /kill among them).
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void lethal(LivingDamageEvent e) {
        if (e.isCanceled() || !(e.getEntity() instanceof ServerPlayer p)) return;
        if (e.getAmount() <= 0 || !p.isAlive() || p.isCreative() || p.isSpectator()) return;
        if (!(p.level() instanceof net.minecraft.server.level.ServerLevel lv) || Wisps.existing(lv, p) == null) return;   // only while their wisp is out, battle mode or not
        if (e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return; // no totem, held or packed, answers these
        if (p.getHealth() - e.getAmount() > 0) return;                        // a wound, not a killing blow: nothing to spend
        if (p.getMainHandItem().is(Items.TOTEM_OF_UNDYING) || p.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return;    // a held totem: vanilla's own
        Inventory inv = p.getInventory();
        int slot = -1;
        for (int i = 0; i < inv.items.size(); i++) {
            if (inv.items.get(i).is(Items.TOTEM_OF_UNDYING)) {
                slot = i;
                break;
            }
        }
        if (slot < 0) return;                                                 // no totem anywhere: they go down
        ItemStack stack = inv.items.get(slot);
        ItemStack spent = stack.copy();
        stack.shrink(1);                                                      // one off the stack, where it sat
        if (stack.isEmpty()) inv.items.set(slot, ItemStack.EMPTY);
        e.setCanceled(true);
        ServerLevel level = p.serverLevel();
        // what a held totem would have done, in the order it does it
        p.getCombatTracker().recordDamage(e.getSource(), e.getAmount());
        p.setHealth(1.0F);
        p.removeAllEffects();
        p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
        p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
        p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
        inv.setChanged();
        p.inventoryMenu.broadcastChanges();
        p.containerMenu.broadcastChanges();
        p.awardStat(Stats.ITEM_USED.get(Items.TOTEM_OF_UNDYING));
        CriteriaTriggers.USED_TOTEM.trigger(p, spent);
        level.broadcastEntityEvent(p, (byte) 35);                             // the pop itself: the petals, the sound and the totem on screen, on every client
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, p.getX(), p.getY() + 1.0, p.getZ(), 40, 0.4, 0.8, 0.4, 0.5);   // in case the client event is lost: the same petals, sent from here
        level.playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sounds.SoundEvents.TOTEM_USE, net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.0F);
        CompoundTag d = p.getPersistentData();
        d.putBoolean(OWED, true);
        d.putLong(AT, level.getGameTime());
        Wisp w = Wisps.existing(level, p);
        if (w != null) {
            w.emote(Wisp.NOD);
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, w.getX(), w.getY() + 0.4, w.getZ(), 14, 0.3, 0.3, 0.3, 0.05);
            String line = WispLines.say(p, "battle_saved");
            if (line != null) w.tell(line, true);
        }
        WispTrace.note("saved their life: the totem fired from their pack");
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
