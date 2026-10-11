package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * The state they are in, read at a glance, so its small talk fits the moment: "how are you" while they are on two hearts is answered about them, "what
 * should I do" is answered by what they need most right now (heal, eat, sleep, empty their pockets, mend their armour, then the next boss), and a
 * hello at night in a cave sounds like it.
 */
final class WispSituation {
    private WispSituation() {}

    enum State {HURT, HUNGRY, FIGHTING, NETHER, END, CAVE, NIGHT, STORM, RAIN, DAWN, CALM}

    /** The most pressing thing about where they are and how they are. */
    static State of(ServerLevel level, ServerPlayer p) {
        long now = level.getGameTime();
        if (p.getHealth() <= 6) return State.HURT;
        if (WispFights.inFight(p, now)) return State.FIGHTING;
        if (p.getFoodData().getFoodLevel() <= 6) return State.HUNGRY;
        if (level.dimension() == Level.NETHER) return State.NETHER;
        if (level.dimension() == Level.END) return State.END;
        if (p.getY() < 40 && !level.canSeeSky(p.blockPosition())) return State.CAVE;
        long t = level.getDayTime() % 24000;
        if (level.isThundering()) return State.STORM;
        if (t >= 13000 && t < 23000) return State.NIGHT;
        if (level.isRaining()) return State.RAIN;
        if (t >= 23000 || t < 1000) return State.DAWN;
        return State.CALM;
    }

    /** "How are you", fitted to the moment half the time; null to use the ordinary answers. */
    static String howAreYou(ServerLevel level, ServerPlayer p) {
        State s = of(level, p);
        if (s == State.CALM || p.getRandom().nextFloat() < 0.35 && s != State.HURT && s != State.FIGHTING) return null;
        return WispLines.say(p, "howru_" + s.name().toLowerCase(java.util.Locale.ROOT));
    }

    /** A hello that notices the moment (now and then); null for the ordinary ones. */
    static String hello(ServerLevel level, ServerPlayer p) {
        State s = of(level, p);
        if (s == State.CALM || p.getRandom().nextFloat() < 0.6) return null;
        return WispLines.say(p, "hi_" + s.name().toLowerCase(java.util.Locale.ROOT));
    }

    /** "What should I do": what they need most, first; then what is next for them; then something to try. */
    static List<String> advice(ServerLevel level, ServerPlayer p) {
        List<String> out = new ArrayList<>();
        long t = level.getDayTime() % 24000;
        int free = 0;
        for (ItemStack s : p.getInventory().items) if (s.isEmpty()) free++;
        ItemStack worn = ItemStack.EMPTY;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack a = p.getItemBySlot(slot);
            if (a.isDamageableItem() && a.getMaxDamage() - a.getDamageValue() < a.getMaxDamage() / 8) worn = a;
        }
        if (p.getHealth() <= 8) out.add(WispLines.say(p, "advice_heal"));
        else if (p.getFoodData().getFoodLevel() <= 8) out.add(WispLines.say(p, "advice_eat"));
        else if (level.dimension() == Level.OVERWORLD && t >= 12500 && t < 23000 && level.canSeeSky(p.blockPosition())) out.add(WispLines.say(p, "advice_night"));
        else if (free <= 3) out.add(WispLines.say(p, "advice_full"));
        else if (!worn.isEmpty()) out.add(WispLines.say(p, "advice_mend", "item", worn.getHoverName().getString()));
        if (out.isEmpty() || p.getRandom().nextBoolean()) {
            List<String> next = WispProgress.next(p);
            if (!next.isEmpty() && p.getRandom().nextFloat() < 0.6) out.add(next.get(0));
            else out.add(WispLines.say(p, "advice_idle"));
        }
        out.removeIf(java.util.Objects::isNull);
        return out.isEmpty() ? WispMind.L("Wander somewhere you haven't been. I'll come.") : out;
    }
}
