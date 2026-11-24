package com.groid.cinematics.memory.delve;

/**
 * The Fragment bank between runs (docs/delve/GRAND_ROOMS.md, "Economy"). Pure numbers, so {@code BankTest} can hold it to its rules:
 * <ul>
 * <li>Every run, however it ends, banks a quarter of the Fragments it still holds (rounded down); the other three quarters are gone with the run.
 * The bank adds up across runs and is only ever spent at the starting shop.</li>
 * <li>Points (Echoes, the purple gem) are not here: they are kept whole between runs ({@link Remembrance.Record#echoes}).</li>
 * <li>A purchase is taken from the bank before what it buys is given, and only when the bank holds its whole price: never below zero, never twice.</li>
 * </ul>
 */
public final class Bank {
    private Bank() {}

    /** The share of a run's Fragments the bank keeps. */
    public static final double SHARE = 0.25;
    /** The share kept by a run that took the deep stair at least once (Plan.Route#deep). */
    public static final double DEEP_SHARE = 0.35;

    /** What the starting shop sells, its price in banked Fragments. {@code PURSE} draws Fragments out of the bank into the run, up to its price. */
    public enum Offer {
        BOON("Boon", 30), GEAR("Gear", 45), RELIC("Relic", 70), PURSE("Purse", 50);

        public final String label;
        public final int price;

        Offer(String label, int price) {
            this.label = label;
            this.price = price;
        }
    }

    /** What a run holding {@code fragments} adds to the bank when it ends. */
    public static int carry(int fragments) {
        return carry(fragments, false);
    }

    /** As {@link #carry(int)}; {@code deep}: the run took the deep stair, the bank keeps {@link #DEEP_SHARE}. */
    public static int carry(int fragments, boolean deep) {
        return fragments <= 0 ? 0 : (int) Math.floor(fragments * (deep ? DEEP_SHARE : SHARE));
    }

    /** The bank after a run that ends holding {@code fragments}. */
    public static int afterRun(int bank, int fragments) {
        return afterRun(bank, fragments, false);
    }

    public static int afterRun(int bank, int fragments, boolean deep) {
        return afterRun(bank, fragments, deep, false);
    }

    /** As {@link #afterRun(int, int, boolean)}; {@code unquiet}: an Unquiet orb's run banks every Fragment it holds, however it ends (a death loses none). */
    public static int afterRun(int bank, int fragments, boolean deep, boolean unquiet) {
        return Math.max(0, bank) + (unquiet ? Math.max(0, fragments) : carry(fragments, deep));
    }

    /** Whether {@code o} is on offer to a bank of {@code bank}: the whole price for a buy, anything at all for the purse. */
    public static boolean affords(int bank, Offer o) {
        return o == Offer.PURSE ? bank > 0 : bank >= o.price;
    }

    /** What {@code o} takes from a bank of {@code bank}: its price, or for the purse what is there up to its price; 0 when it is not affordable. */
    public static int cost(int bank, Offer o) {
        if (!affords(bank, o)) return 0;
        return o == Offer.PURSE ? Math.min(bank, o.price) : o.price;
    }
}
