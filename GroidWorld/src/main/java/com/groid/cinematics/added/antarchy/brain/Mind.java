package com.groid.cinematics.added.antarchy.brain;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.ToDoubleFunction;
import javax.annotation.Nullable;
import net.minecraft.util.RandomSource;

/**
 * GROID: how a boss picks its next move (docs/ANTARCHY_OVERHAUL.md, the brain). Each move scores its fit to the {@link TargetRead} (0: cannot), times
 * its weight, times its novelty (the last three moves score low); a move may name follow-ups that come next while they fit (combos). The best few are
 * drawn with the boss's temperature (high: erratic, low: deliberate). Between moves it has an intent: press, reposition after a run of moves, or
 * recover after a big one (an opening).
 */
public final class Mind {
    public enum Intent { PRESS, REPOSITION, RECOVER }

    /** Dev shots: the bosses pick nothing themselves (only forced moves), and the server shows their limbs' rig points. */
    public static volatile boolean devHold, devRig;
    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger("antarchy-brain");

    public static final class Move {
        final String name;
        final ToDoubleFunction<TargetRead> fit;
        final Consumer<TargetRead> start;
        double weight = 1;
        int cooldown = 60;
        final List<String> then = new ArrayList<>();
        final List<Double> thenChance = new ArrayList<>();

        Move(String name, ToDoubleFunction<TargetRead> fit, Consumer<TargetRead> start) {
            this.name = name;
            this.fit = fit;
            this.start = start;
        }

        public Move weight(double w) { this.weight = w; return this; }

        public Move cooldown(int ticks) { this.cooldown = ticks; return this; }

        /** After this move, {@code next} comes at once with this chance if it fits. */
        public Move then(String next, double chance) {
            then.add(next);
            thenChance.add(chance);
            return this;
        }

        public String name() { return name; }
    }

    private final RandomSource random;
    private final Map<String, Move> moves = new LinkedHashMap<>();
    private final Map<String, Integer> cooling = new HashMap<>();
    private final Deque<String> recent = new ArrayDeque<>();
    private double temperature;
    private @Nullable String queued;
    private int queuedFor, recover, reposition, runLength, run;
    private Intent intent = Intent.PRESS;
    private int repositionMin = 40, repositionSpread = 30;

    /** How long it breaks off after a run of moves: {@code min} to {@code min + spread} ticks. */
    public void breaks(int min, int spread) { repositionMin = min; repositionSpread = spread; }

    public Mind(RandomSource random, double temperature) {
        this.random = random;
        this.temperature = temperature;
    }

    public Move add(String name, ToDoubleFunction<TargetRead> fit, Consumer<TargetRead> start) {
        Move m = new Move(name, fit, start);
        moves.put(name, m);
        return m;
    }

    public void temperature(double t) { this.temperature = t; }

    /** Moves in a row before it breaks off to reposition: {@code min} to {@code max}. */
    public void runs(int min, int max) {
        this.runLength = min + random.nextInt(Math.max(1, max - min + 1));
    }

    public void tick() {
        cooling.replaceAll((k, v) -> v - 1);
        cooling.values().removeIf(v -> v <= 0);
        if (queuedFor > 0 && --queuedFor == 0) queued = null;
        if (recover > 0 && --recover == 0) intent = Intent.PRESS;
        if (reposition > 0 && --reposition == 0 && intent == Intent.REPOSITION) intent = Intent.PRESS;
    }

    public Intent intent() { return intent; }

    public boolean ready(String name) { return !cooling.containsKey(name); }

    public void cool(String name, int ticks) { cooling.merge(name, ticks, Math::max); }

    @Nullable
    public String last() { return recent.peekLast(); }

    /** An opening: no move for {@code ticks}. */
    public void recover(int ticks) {
        recover = Math.max(recover, ticks);
        intent = Intent.RECOVER;
    }

    public boolean recovering() { return recover > 0; }

    /** Break off and take a new angle for {@code ticks} (the boss's movement reads the intent); no moves meanwhile unless {@code fight}. */
    public void reposition(int ticks) {
        reposition = ticks;
        intent = Intent.REPOSITION;
    }

    /**
     * Picks and starts a move, or returns null (nothing fits, recovering, repositioning). {@code force}: a move by name (dev tools), started if it
     * exists whatever its fit.
     */
    @Nullable
    public String act(TargetRead read, @Nullable String force) {
        if (force != null) {
            Move m = moves.get(force);
            if (m == null) return null;
            start(m, read);
            return m.name;
        }
        if (intent != Intent.PRESS || devHold) return null;
        if (queued != null) {
            Move m = moves.get(queued);
            queued = null;
            if (m != null && m.fit.applyAsDouble(read) > 0) {
                start(m, read);
                return m.name;
            }
        }
        List<Move> pool = new ArrayList<>();
        List<Double> scores = new ArrayList<>();
        for (Move m : moves.values()) {
            if (cooling.containsKey(m.name)) continue;
            double s = m.fit.applyAsDouble(read);
            if (s <= 0) continue;
            s *= m.weight * novelty(m.name);
            pool.add(m);
            scores.add(s);
        }
        if (devRig && read.target() != null && (!pool.isEmpty() || read.boss().tickCount % 20 == 0)) {
            StringBuilder sb = new StringBuilder();
            for (Move m : moves.values()) sb.append(' ').append(m.name).append('=').append(cooling.containsKey(m.name) ? "cd" : String.format("%.1f", m.fit.applyAsDouble(read)));
            LOG.info("[antbrain] fits{} | edge {} dist {} h {} bearing {}", sb, (int) read.edge(), (int) read.distance(), (int) read.height(), read.bearing());
        }
        if (pool.isEmpty()) return null;
        // the best three, drawn by score^(1/temperature)
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < pool.size(); i++) order.add(i);
        order.sort((a, b) -> Double.compare(scores.get(b), scores.get(a)));
        int n = Math.min(3, order.size());
        double total = 0;
        double[] w = new double[n];
        for (int i = 0; i < n; i++) total += w[i] = Math.pow(scores.get(order.get(i)), 1 / Math.max(0.05, temperature));
        double roll = random.nextDouble() * total;
        int pick = order.get(0);
        for (int i = 0; i < n; i++) {
            roll -= w[i];
            if (roll <= 0) {
                pick = order.get(i);
                break;
            }
        }
        Move m = pool.get(pick);
        if (devRig) LOG.info("[antbrain] {} picks {} ({} fit, habit {}, dist {})", read.target() == null ? "?" : "boss", m.name, pool.size(), read.habit(), (int) read.distance());
        start(m, read);
        return m.name;
    }

    private void start(Move m, TargetRead read) {
        cool(m.name, m.cooldown);
        recent.addLast(m.name);
        while (recent.size() > 3) recent.removeFirst();
        queued = null;
        for (int i = 0; i < m.then.size(); i++)
            if (random.nextDouble() < m.thenChance.get(i)) {
                queued = m.then.get(i);
                queuedFor = 60;
                break;
            }
        if (queued == null && runLength > 0 && ++run >= runLength) {
            run = 0;
            runs(Math.max(1, runLength - 1), runLength + 1);
            reposition(repositionMin + random.nextInt(Math.max(1, repositionSpread)));
        }
        m.start.accept(read);
    }

    /** The follow-up waiting to come next, if any. */
    @Nullable
    public String queued() { return queued; }

    private double novelty(String name) {
        int i = 0;
        for (var it = recent.descendingIterator(); it.hasNext(); i++)
            if (it.next().equals(name)) return i == 0 ? 0.12 : i == 1 ? 0.45 : 0.8;
        return 1;
    }

    public java.util.Set<String> names() { return moves.keySet(); }
}
