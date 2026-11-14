/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.bestiary.client.rig;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

public final class Expr {
    private Expr() {
    }

    public static Node compile(String src, ToIntFunction<String> slots) {
        Parser p = new Parser(src, slots);
        Node n = p.expr();
        p.expect("end");
        return n;
    }

    public static Node constant(double v) {
        return new Const(v);
    }

    static double frac(double x) {
        return x - Math.floor(x);
    }

    static double hash(double x) {
        int n = (int)Math.floor(x);
        n = n ^ 0x3D ^ n >>> 16;
        n *= 9;
        n ^= n >>> 4;
        n *= 668265261;
        n ^= n >>> 15;
        return (double)((long)n & 0xFFFFFFFFL) / 4.294967296E9;
    }

    static double smooth(double x) {
        x = Math.min(1.0, Math.max(0.0, x));
        return x * x * (3.0 - 2.0 * x);
    }

    static double noise(double x) {
        double i = Math.floor(x);
        double f = x - i;
        double a = Expr.hash(i) * 2.0 - 1.0;
        double b = Expr.hash(i + 1.0) * 2.0 - 1.0;
        return a + (b - a) * Expr.smooth(f);
    }

    static double gaitSwing(double p, double duty) {
        if ((p = Expr.frac(p)) < duty) {
            return 1.0 - 2.0 * p / duty;
        }
        double s = (p - duty) / (1.0 - duty);
        return -Math.cos(s * Math.PI);
    }

    static double gaitLift(double p, double duty) {
        if ((p = Expr.frac(p)) < duty) {
            return 0.0;
        }
        double s = (p - duty) / (1.0 - duty);
        return Math.sin(s * Math.PI);
    }

    static double pulse(double p, double center, double width) {
        double d = Math.abs(Expr.frac(p - center + 0.5) - 0.5);
        if (d >= width) {
            return 0.0;
        }
        return 0.5 + 0.5 * Math.cos(d / width * Math.PI);
    }

    static double key(double t, double[] ts, double[] vs) {
        int n = ts.length;
        if (t <= ts[0]) {
            return vs[0];
        }
        if (t >= ts[n - 1]) {
            return vs[n - 1];
        }
        int i = 0;
        while (t >= ts[i + 1]) {
            ++i;
        }
        double h = ts[i + 1] - ts[i];
        double s = (t - ts[i]) / h;
        double s2 = s * s;
        double s3 = s2 * s;
        return (2.0 * s3 - 3.0 * s2 + 1.0) * vs[i] + (s3 - 2.0 * s2 + s) * h * Expr.tangent(ts, vs, i) + (-2.0 * s3 + 3.0 * s2) * vs[i + 1] + (s3 - s2) * h * Expr.tangent(ts, vs, i + 1);
    }

    private static double slope(double[] ts, double[] vs, int k) {
        double dt = ts[k + 1] - ts[k];
        return dt > 0.0 ? (vs[k + 1] - vs[k]) / dt : 0.0;
    }

    private static double tangent(double[] ts, double[] vs, int k) {
        double b;
        if (k == 0 || k == ts.length - 1) {
            return 0.0;
        }
        double a = Expr.slope(ts, vs, k - 1);
        if (a * (b = Expr.slope(ts, vs, k)) <= 0.0) {
            return 0.0;
        }
        double m = (a + b) / 2.0;
        double lim = 3.0 * Math.min(Math.abs(a), Math.abs(b));
        return Math.max(-lim, Math.min(lim, m));
    }

    private static Node call(String name, List<Node> a, String src) {
        int n = a.size();
        switch (name) {
            case "key": {
                if (n < 3 || n % 2 == 0) {
                    throw new IllegalArgumentException("key takes t plus time/value pairs in '" + src + "'");
                }
                Node t = a.get(0);
                int k = (n - 1) / 2;
                Node[] kt = new Node[k];
                Node[] kv = new Node[k];
                for (int i = 0; i < k; ++i) {
                    kt[i] = a.get(1 + 2 * i);
                    kv[i] = a.get(2 + 2 * i);
                }
                boolean fixed = true;
                for (int i = 0; i < k; ++i) {
                    fixed &= kt[i] instanceof Const && kv[i] instanceof Const;
                }
                if (fixed) {
                    double[] ts = new double[k];
                    double[] vs = new double[k];
                    for (int i = 0; i < k; ++i) {
                        ts[i] = ((Const)kt[i]).v();
                        vs[i] = ((Const)kv[i]).v();
                    }
                    return e -> Expr.key(t.eval(e), ts, vs);
                }
                return e -> {
                    double[] ts = new double[k];
                    double[] vs = new double[k];
                    for (int i = 0; i < k; ++i) {
                        ts[i] = kt[i].eval(e);
                        vs[i] = kv[i].eval(e);
                    }
                    return Expr.key(t.eval(e), ts, vs);
                };
            }
            case "sin": {
                Expr.check(name, n, 1, src);
                Node x = a.get(0);
                return e -> Math.sin(Math.toRadians(x.eval(e)));
            }
            case "cos": {
                Expr.check(name, n, 1, src);
                Node x = a.get(0);
                return e -> Math.cos(Math.toRadians(x.eval(e)));
            }
            case "asin": {
                Expr.check(name, n, 1, src);
                Node x = a.get(0);
                return e -> Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, x.eval(e)))));
            }
            case "atan2": {
                Expr.check(name, n, 2, src);
                Node y = a.get(0);
                Node x = a.get(1);
                return e -> Math.toDegrees(Math.atan2(y.eval(e), x.eval(e)));
            }
            case "wave": {
                Expr.check(name, n, 1, src);
                Node x = a.get(0);
                return e -> Math.sin(x.eval(e) * 2.0 * Math.PI);
            }
            case "abs": {
                Expr.check(name, n, 1, src);
                Node x = a.get(0);
                return e -> Math.abs(x.eval(e));
            }
            case "sign": {
                Expr.check(name, n, 1, src);
                Node x = a.get(0);
                return e -> Math.signum(x.eval(e));
            }
            case "floor": {
                Expr.check(name, n, 1, src);
                Node x = a.get(0);
                return e -> Math.floor(x.eval(e));
            }
            case "frac": {
                Expr.check(name, n, 1, src);
                Node x = a.get(0);
                return e -> Expr.frac(x.eval(e));
            }
            case "sqrt": {
                Expr.check(name, n, 1, src);
                Node x = a.get(0);
                return e -> Math.sqrt(Math.max(0.0, x.eval(e)));
            }
            case "pow": {
                Expr.check(name, n, 2, src);
                Node x = a.get(0);
                Node y = a.get(1);
                return e -> Math.pow(x.eval(e), y.eval(e));
            }
            case "min": {
                Expr.check(name, n, 2, src);
                Node x = a.get(0);
                Node y = a.get(1);
                return e -> Math.min(x.eval(e), y.eval(e));
            }
            case "max": {
                Expr.check(name, n, 2, src);
                Node x = a.get(0);
                Node y = a.get(1);
                return e -> Math.max(x.eval(e), y.eval(e));
            }
            case "clamp": {
                Expr.check(name, n, 3, src);
                Node x = a.get(0);
                Node lo = a.get(1);
                Node hi = a.get(2);
                return e -> Math.min(hi.eval(e), Math.max(lo.eval(e), x.eval(e)));
            }
            case "lerp": {
                Expr.check(name, n, 3, src);
                Node x = a.get(0);
                Node y = a.get(1);
                Node t = a.get(2);
                return e -> {
                    double av = x.eval(e);
                    return av + (y.eval(e) - av) * t.eval(e);
                };
            }
            case "smooth": {
                Expr.check(name, n, 1, src);
                Node x = a.get(0);
                return e -> Expr.smooth(x.eval(e));
            }
            case "hash": {
                Expr.check(name, n, 1, src);
                Node x = a.get(0);
                return e -> Expr.hash(x.eval(e));
            }
            case "noise": {
                Expr.check(name, n, 1, src);
                Node x = a.get(0);
                return e -> Expr.noise(x.eval(e));
            }
            case "gait_swing": {
                Expr.check(name, n, 2, src);
                Node p = a.get(0);
                Node d = a.get(1);
                return e -> Expr.gaitSwing(p.eval(e), d.eval(e));
            }
            case "gait_lift": {
                Expr.check(name, n, 2, src);
                Node p = a.get(0);
                Node d = a.get(1);
                return e -> Expr.gaitLift(p.eval(e), d.eval(e));
            }
            case "pulse": {
                Expr.check(name, n, 3, src);
                Node p = a.get(0);
                Node c = a.get(1);
                Node w = a.get(2);
                return e -> Expr.pulse(p.eval(e), c.eval(e), w.eval(e));
            }
        }
        throw new IllegalArgumentException("unknown function " + name + " in '" + src + "'");
    }

    private static void check(String name, int got, int want, String src) {
        if (got != want) {
            throw new IllegalArgumentException(name + " takes " + want + " args in '" + src + "'");
        }
    }

    private static final class Parser {
        private final String src;
        private final ToIntFunction<String> slots;
        private final List<String[]> toks = new ArrayList<String[]>();
        private int i;

        Parser(String src, ToIntFunction<String> slots) {
            this.src = src;
            this.slots = slots;
            int k = 0;
            while (k < src.length()) {
                int j;
                char c = src.charAt(k);
                if (Character.isWhitespace(c)) {
                    ++k;
                    continue;
                }
                if (Character.isDigit(c) || c == '.') {
                    for (j = k; j < src.length() && (Character.isDigit(src.charAt(j)) || src.charAt(j) == '.'); ++j) {
                    }
                    this.toks.add(new String[]{"num", src.substring(k, j)});
                    k = j;
                    continue;
                }
                if (Character.isLetter(c) || c == '_') {
                    for (j = k; j < src.length() && (Character.isLetterOrDigit(src.charAt(j)) || src.charAt(j) == '_'); ++j) {
                    }
                    this.toks.add(new String[]{"id", src.substring(k, j)});
                    k = j;
                    continue;
                }
                if ("+-*/%^(),".indexOf(c) >= 0) {
                    this.toks.add(new String[]{String.valueOf(c), null});
                    ++k;
                    continue;
                }
                throw new IllegalArgumentException("bad character '" + c + "' in '" + src + "'");
            }
            this.toks.add(new String[]{"end", null});
        }

        String peek() {
            return this.toks.get(this.i)[0];
        }

        String[] take() {
            return this.toks.get(this.i++);
        }

        void expect(String kind) {
            if (!this.peek().equals(kind)) {
                throw new IllegalArgumentException("expected " + kind + " in '" + this.src + "'");
            }
            ++this.i;
        }

        Node expr() {
            Node n = this.term();
            while (this.peek().equals("+") || this.peek().equals("-")) {
                String op = this.take()[0];
                Node a = n;
                Node b = this.term();
                n = op.equals("+") ? e -> a.eval(e) + b.eval(e) : e -> a.eval(e) - b.eval(e);
            }
            return n;
        }

        Node term() {
            Node n = this.unary();
            block8: while (this.peek().equals("*") || this.peek().equals("/") || this.peek().equals("%")) {
                String op = this.take()[0];
                Node a = n;
                Node b = this.unary();
                switch (op) {
                    case "*": {
                        n = e -> a.eval(e) * b.eval(e);
                        continue block8;
                    }
                    case "/": {
                        n = e -> {
                            double d = b.eval(e);
                            return d != 0.0 ? a.eval(e) / d : 0.0;
                        };
                        continue block8;
                    }
                }
                n = e -> {
                    double d = b.eval(e);
                    double v = a.eval(e);
                    return d != 0.0 ? v - d * Math.floor(v / d) : 0.0;
                };
            }
            return n;
        }

        Node unary() {
            if (this.peek().equals("-")) {
                this.take();
                Node a = this.unary();
                if (a instanceof Const) {
                    Const c = (Const)a;
                    return Expr.constant(-c.v());
                }
                return e -> -a.eval(e);
            }
            return this.power();
        }

        Node power() {
            Node n = this.atom();
            if (this.peek().equals("^")) {
                this.take();
                Node a = n;
                Node b = this.unary();
                n = e -> Math.pow(a.eval(e), b.eval(e));
            }
            return n;
        }

        Node atom() {
            String[] t = this.take();
            switch (t[0]) {
                case "num": {
                    return Expr.constant(Double.parseDouble(t[1]));
                }
                case "(": {
                    Node n = this.expr();
                    this.expect(")");
                    return n;
                }
                case "id": {
                    String name = t[1];
                    if (this.peek().equals("(")) {
                        this.take();
                        ArrayList<Node> args = new ArrayList<Node>();
                        args.add(this.expr());
                        while (this.peek().equals(",")) {
                            this.take();
                            args.add(this.expr());
                        }
                        this.expect(")");
                        return Expr.call(name, args, this.src);
                    }
                    if (name.equals("pi")) {
                        return Expr.constant(Math.PI);
                    }
                    if (name.equals("tau")) {
                        return Expr.constant(Math.PI * 2);
                    }
                    int slot = this.slots.applyAsInt(name);
                    return e -> e[slot];
                }
            }
            throw new IllegalArgumentException("unexpected '" + t[0] + "' in '" + this.src + "'");
        }
    }

    @FunctionalInterface
    public static interface Node {
        public double eval(double[] var1);
    }

    record Const(double v) implements Node
    {
        @Override
        public double eval(double[] env) {
            return this.v;
        }
    }
}

