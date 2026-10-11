package com.groid.cinematics.lore.helvar.wisp;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Questions it works out rather than looks up, read from the words alone ({@link WispReason} answers them in the world): sums ("what's 27 times 64",
 * "20% of 300"), stacks ("how many stacks is 300 cobblestone"), storage blocks ("how many blocks is 100 iron ingots"), Nether and Overworld coordinates
 * ("my nether coords", "800 -1200 in the nether"), and the way to a place ("how far is 100 64 -300").
 * Pure text: {@code java WispCalc "what is 64 times 9"}.
 */
final class WispCalc {
    private WispCalc() {}

    enum Kind {MATH, STACKS, ITEMS, BLOCKS, INGOTS, NETHER, OVERWORLD, DISTANCE}

    /** {@code what}: the item or gear asked about ("" if none); {@code nums}: the numbers it named (a sum's value for MATH). */
    record Q(Kind kind, String what, double[] nums) {}

    private static final String N = "(-?\\d+(?:\\.\\d+)?)";
    private static final String XYZ = N + "(?:,? " + N + ")?(?:,? " + N + ")?";

    private static String plain(String text) {
        return text.toLowerCase(Locale.ROOT).replace("'", "").replace("’", "").replace(",", " ").replace("×", "*").replace("÷", "/")
                .replaceAll("[^a-z0-9 .*/+()%^-]", " ").replaceAll("(?<=\\d)\\.(?!\\d)", " ").replaceAll("\\s+", " ").trim()
                .replaceAll("^(?:hey |yo |ok |so |um |wisp |please |quick question |quick )+", "").replaceAll(" (?:please|pls|wisp|lol|bro|real quick)$", "");
    }

    private static final Pattern[] STACKS = {Pattern.compile("how many (?:full )?stacks (?:is|are|in|of|for|does|do|would|will|make|makes|that|from)?(?: it| that)?(?: take| be| make)?(?: for| to hold| to fit)? ?" + N + "(?: (.+?))?(?: make| be| take| fill)?$"),
            Pattern.compile("^" + N + " (?:(.+?) )?(?:is how many|in|into|to|as) stacks$"), Pattern.compile("^" + N + " (?:(.+?) )?(?:is|are|makes|equals) how many stacks$")};
    private static final Pattern[] ITEMS = {Pattern.compile("how many (?:items|things|blocks) (?:is|are|in|make up) " + N + " (?:full )?stacks?(?: of (.+))?"), Pattern.compile("^(?:what is|whats) " + N + " stacks?(?: of (.+))? in (?:items|total)$")};
    private static final Pattern[] BLOCKS = {Pattern.compile("how many (?:(.+?) )?blocks (?:is|are|from|can i make from|can i make with|can i get from|do i get from|would|will|make|in) " + N + "(?: (.+?))?(?: make| give me| be)?$")};
    private static final Pattern[] INGOTS = {Pattern.compile("how many (ingots|diamonds|emeralds|nuggets|items|pieces|coal|redstone|lapis|gold|iron|copper|netherite) (?:is|are|in|from|do i get from|would i get from) " + N + " (?:(.+?) )?blocks?$")};
    private static final Pattern[] NETHER = {Pattern.compile("(?:my |the |what are my |whats my |what is my |what are the |give me my )?nether (?:coords|coordinates|coordinate|position|location|pos)(?: for| of| at)?(?: " + XYZ + ")?(?: here| now| from here)?$"),
            Pattern.compile("(?:convert|translate|change|switch)(?: this| that| my coords| my coordinates| these coords| these| it| here| my position)? (?:to|into|for) (?:the )?nether(?: coords| coordinates)?$"),
            Pattern.compile("where (?:am i|is this|is here|would i be|would this be|would that be|does this go) in (?:the )?nether$"),
            Pattern.compile("^(?:convert |translate )?" + XYZ + " (?:in|to|into|for) (?:the )?nether$"), Pattern.compile("(?:where|what) (?:is|would be|are) " + XYZ + " in (?:the )?nether$")};
    private static final Pattern[] OVERWORLD = {Pattern.compile("(?:my |the |what are my |whats my |what is my |what are the |give me my )?overworld (?:coords|coordinates|coordinate|position|location|pos)(?: for| of| at)?(?: " + XYZ + ")?(?: here| now| from here)?$"),
            Pattern.compile("(?:convert|translate|change|switch)(?: this| that| my coords| my coordinates| these coords| these| it| here| my position)? (?:to|into|for) (?:the )?overworld(?: coords| coordinates)?$"),
            Pattern.compile("where (?:am i|is this|is here|would i be|would this be|would that be|does this go) in (?:the )?overworld$"),
            Pattern.compile("^(?:convert |translate )?" + XYZ + " (?:in|to|into|for) (?:the )?overworld$"), Pattern.compile("(?:where|what) (?:is|would be|are) " + XYZ + " in (?:the )?overworld$")};
    private static final Pattern[] DISTANCE = {Pattern.compile("(?:how far|how many blocks)(?: away)? (?:is|are|to|from here to|am i from|away is|till|until)(?: the coords| coords| coordinates)? " + XYZ + "(?: from here| from me)?$"),
            Pattern.compile("(?:which way|what way|what direction|which direction) (?:is|to|for)(?: the coords| coords| coordinates)? " + XYZ + "$"),
            Pattern.compile("(?:distance|direction|directions|way) (?:to|for) " + XYZ + "$"), Pattern.compile("^where is " + XYZ + "$"), Pattern.compile("^(?:take me|guide me|lead me|point me|get me) to " + XYZ + "$")};
    /** The question this is, or null. */
    static Q read(String text) {
        String t = plain(text);
        Q q;
        if ((q = match(t, STACKS, Kind.STACKS, 1, 2)) != null) return q;
        if ((q = match(t, ITEMS, Kind.ITEMS, 1, 2)) != null) return q;
        if ((q = match(t, INGOTS, Kind.INGOTS, 2, 1)) != null) return q;
        if ((q = match(t, BLOCKS, Kind.BLOCKS, 2, 1)) != null) return q;
        if ((q = coords(t, NETHER, Kind.NETHER)) != null) return q;
        if ((q = coords(t, OVERWORLD, Kind.OVERWORLD)) != null) return q;
        if ((q = coords(t, DISTANCE, Kind.DISTANCE)) != null && q.nums.length >= 2) return q;
        Double v = sum(t);
        return v == null ? null : new Q(Kind.MATH, "", new double[]{v});
    }

    /** {@code num}: the group holding the number; {@code name}: the group holding what it is of (either may hold the other, by pattern). */
    private static Q match(String t, Pattern[] ps, Kind k, int num, int name) {
        for (Pattern p : ps) {
            Matcher m = p.matcher(t);
            if (!m.find()) continue;
            String n = m.group(num), what = name <= m.groupCount() && m.group(name) != null ? m.group(name).trim() : "";
            if (k == Kind.BLOCKS && what.isEmpty() && m.groupCount() >= 3 && m.group(3) != null) what = m.group(3).trim();
            try {
                return new Q(k, what.replaceAll("^(?:of |worth of )", ""), new double[]{Double.parseDouble(n)});
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private static Q coords(String t, Pattern[] ps, Kind k) {
        for (Pattern p : ps) {
            Matcher m = p.matcher(t);
            if (!m.find()) continue;
            List<Double> n = new ArrayList<>();
            for (int g = 1; g <= m.groupCount(); g++) if (m.group(g) != null) n.add(Double.parseDouble(m.group(g)));
            double[] a = new double[n.size()];
            for (int i = 0; i < a.length; i++) a[i] = n.get(i);
            return new Q(k, "", a);
        }
        return null;
    }

    // ---------------------------------------------------------------- sums

    /** The value of a sum asked in the sentence ("what's 27 times 64", "12 squared", "20% of 300", "square root of 81"), or null if there is none. */
    static Double sum(String text) {
        String t = " " + plain(text) + " ";
        t = t.replaceAll("(?<=\\d)\\s*x\\s*(?=-?\\d)", " * ").replaceAll(" (?:times|multiplied by|multiply by) ", " * ").replaceAll(" (?:plus|added to|and) (?=-?\\d)", " + ")
                .replaceAll(" (?:minus|take away|less) ", " - ").replaceAll(" (?:divided by|over|split into|split by) ", " / ").replaceAll(" (?:to the power of|power) ", " ^ ")
                .replaceAll(" (\\d+(?:\\.\\d+)?) ?(?:percent|%) of ", " ( $1 / 100 ) * ").replaceAll(" (?:squared) ", " ^ 2 ").replaceAll(" (?:cubed) ", " ^ 3 ")
                .replaceAll(" (?:the )?square root of (\\d+(?:\\.\\d+)?) ", " sqrt $1 ");
        t = t.replaceAll("^ (?:(?:what is|whats|what does|how much is|how much does|calculate|compute|work out|solve|do the math|math|quick math|can you do|can you calculate|what do you get for|what do i get for|what would) )+", " ")
                .replaceAll(" (?:equal|equals|make|come to|be|is)\\s*$", " ").trim();
        if (!t.matches("[-+*/^().\\d\\s]*(?:sqrt[-+*/^().\\d\\s]*)*") || t.isEmpty()) return null;
        int numbers = 0, ops = 0;
        Matcher m = Pattern.compile("\\d+(?:\\.\\d+)?").matcher(t);
        while (m.find()) numbers++;
        for (char c : t.replaceAll("^\\s*-", "").toCharArray()) if ("+-*/^".indexOf(c) >= 0) ops++;
        if (t.contains("sqrt")) ops++;
        if (numbers < 1 || ops < 1 || numbers < 2 && !t.contains("sqrt") && !t.contains("^")) return null;
        try {
            Calc c = new Calc(t.replace("sqrt", "s"));
            double v = c.expr();
            if (c.at < c.s.length() || Double.isNaN(v) || Double.isInfinite(v)) return null;
            return v;
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** A small sum reader: + - * / ^, brackets, and s (square root). */
    private static final class Calc {
        final String s;
        int at;

        Calc(String s) {
            this.s = s.replaceAll("\\s+", "");
        }

        double expr() {
            double v = term();
            while (at < s.length() && (s.charAt(at) == '+' || s.charAt(at) == '-')) v = s.charAt(at++) == '+' ? v + term() : v - term();
            return v;
        }

        double term() {
            double v = power();
            while (at < s.length() && (s.charAt(at) == '*' || s.charAt(at) == '/')) v = s.charAt(at++) == '*' ? v * power() : v / power();
            return v;
        }

        double power() {
            double v = unary();
            if (at < s.length() && s.charAt(at) == '^') {
                at++;
                v = Math.pow(v, power());
            }
            return v;
        }

        double unary() {
            if (at < s.length() && s.charAt(at) == '-') {
                at++;
                return -unary();
            }
            if (at < s.length() && s.charAt(at) == 's') {
                at++;
                return Math.sqrt(unary());
            }
            if (at < s.length() && s.charAt(at) == '(') {
                at++;
                double v = expr();
                if (at >= s.length() || s.charAt(at++) != ')') throw new IllegalStateException();
                return v;
            }
            int from = at;
            while (at < s.length() && (Character.isDigit(s.charAt(at)) || s.charAt(at) == '.')) at++;
            if (from == at) throw new IllegalStateException();
            return Double.parseDouble(s.substring(from, at));
        }
    }

    /** A number as it would be said: whole if it is whole, else to two places. */
    static String say(double v) {
        if (Math.abs(v - Math.rint(v)) < 1e-9) return String.format(Locale.ROOT, "%,d", (long) Math.rint(v));
        return String.format(Locale.ROOT, "%,.2f", v).replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    public static void main(String[] args) {
        for (String a : args) {
            Q q = read(a);
            System.out.println(a + "  ->  " + (q == null ? "null" : q.kind + " '" + q.what + "' " + java.util.Arrays.toString(q.nums)));
        }
    }
}
