/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.mojang.logging.LogUtils
 *  org.slf4j.Logger
 */
package com.groid.cinematics.added.bestiary.client.rig;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.groid.cinematics.added.bestiary.client.rig.Expr;
import com.groid.cinematics.added.bestiary.entity.SkarrnAction;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;
import org.slf4j.Logger;

public final class AnimSet {
    private static final Logger LOG = LogUtils.getLogger();
    public static final int T = 0;
    public static final int DIST = 1;
    public static final int SPEED = 2;
    public static final int HEAD_YAW = 3;
    public static final int HEAD_PITCH = 4;
    public static final int TROTTING = 5;
    public static final int GALLOPING = 6;
    public static final int TURN = 7;
    public static final int TURN_DIST = 8;
    private static final String[] BASE_INPUTS = new String[]{"t", "dist", "speed", "head_yaw", "head_pitch", "trotting", "galloping", "turn", "turn_dist"};
    public static final String[] CLIP_FIELDS = new String[]{"_t", "_len", "_w", "_seed", "_p"};
    private static final String[] INPUTS;
    private final double[] template;
    private final List<Var> vars;
    private final List<Layer> layers;
    public final List<String> boneNames;

    public static int clipSlot(int a, int field) {
        return BASE_INPUTS.length + (a - 1) * CLIP_FIELDS.length + field;
    }

    private AnimSet(double[] template, List<Var> vars, List<Layer> layers, List<String> boneNames) {
        this.template = template;
        this.vars = vars;
        this.layers = layers;
        this.boneNames = boneNames;
    }

    public static AnimSet parse(JsonObject json, String source) {
        LinkedHashMap<String, Integer> slots = new LinkedHashMap<String, Integer>();
        for (String in : INPUTS) {
            slots.put(in, slots.size());
        }
        ArrayList unknown = new ArrayList();
        ToIntFunction<String> resolve = name -> slots.computeIfAbsent((String)name, n -> {
            unknown.add(n);
            return slots.size();
        });
        LinkedHashMap<Integer, Double> constVals = new LinkedHashMap<Integer, Double>();
        if (json.has("consts")) {
            for (java.util.Map.Entry<String, JsonElement> e : json.getAsJsonObject("consts").entrySet()) {
                int s2 = slots.computeIfAbsent((String)e.getKey(), n -> slots.size());
                constVals.put(s2, ((JsonElement)e.getValue()).getAsDouble());
            }
        }
        ArrayList<Var> vars = new ArrayList<Var>();
        if (json.has("vars")) {
            for (Map.Entry e : json.getAsJsonObject("vars").entrySet()) {
                Expr.Node n2 = AnimSet.node((JsonElement)e.getValue(), resolve);
                int s3 = slots.computeIfAbsent((String)e.getKey(), k -> slots.size());
                unknown.remove(e.getKey());
                vars.add(new Var(s3, n2));
            }
        }
        ArrayList<String> boneNames = new ArrayList<String>();
        ArrayList<Layer> layers = new ArrayList<Layer>();
        if (json.has("layers")) {
            for (JsonElement le : json.getAsJsonArray("layers")) {
                JsonObject l = le.getAsJsonObject();
                ArrayList<Channel> chans = new ArrayList<Channel>();
                if (l.has("bones")) {
                    for (Map.Entry be : l.getAsJsonObject("bones").entrySet()) {
                        int bi = boneNames.indexOf(be.getKey());
                        if (bi < 0) {
                            bi = boneNames.size();
                            boneNames.add((String)be.getKey());
                        }
                        JsonObject ch = ((JsonElement)be.getValue()).getAsJsonObject();
                        Expr.Node[] nodes = new Expr.Node[6];
                        AnimSet.vec(ch, "rot", nodes, 0, resolve);
                        AnimSet.vec(ch, "pos", nodes, 3, resolve);
                        chans.add(new Channel(bi, nodes));
                    }
                }
                Expr.Node w = l.has("weight") ? AnimSet.node(l.get("weight"), resolve) : Expr.constant(1.0);
                layers.add(new Layer(l.has("name") ? l.get("name").getAsString() : "?", w, chans));
            }
        }
        if (!unknown.isEmpty()) {
            LOG.warn("[skarrn] {}: unknown variables read as 0: {}", source, unknown);
        }
        double[] template = new double[slots.size()];
        constVals.forEach((s, v) -> {
            template[s.intValue()] = v;
        });
        return new AnimSet(template, vars, layers, boneNames);
    }

    private static void vec(JsonObject ch, String key, Expr.Node[] out, int off, ToIntFunction<String> resolve) {
        if (!ch.has(key)) {
            return;
        }
        JsonArray a = ch.getAsJsonArray(key);
        for (int i = 0; i < 3; ++i) {
            JsonElement e = a.get(i);
            if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber() && e.getAsDouble() == 0.0) continue;
            out[off + i] = AnimSet.node(e, resolve);
        }
    }

    private static Expr.Node node(JsonElement e, ToIntFunction<String> resolve) {
        if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber()) {
            return Expr.constant(e.getAsDouble());
        }
        return Expr.compile(e.getAsString(), resolve);
    }

    public double[] newEnv() {
        return (double[])this.template.clone();
    }

    public void evaluate(double[] env, double[] out) {
        for (Var v : this.vars) {
            env[v.slot] = v.node.eval(env);
        }
        Arrays.fill(out, 0.0);
        for (Layer l : this.layers) {
            double w = l.weight.eval(env);
            if (w == 0.0) continue;
            for (Channel c : l.channels) {
                int base = c.bone * 6;
                for (int i = 0; i < 6; ++i) {
                    Expr.Node n = c.nodes[i];
                    if (n == null) continue;
                    int n2 = base + i;
                    out[n2] = out[n2] + w * n.eval(env);
                }
            }
        }
    }

    static {
        ArrayList<String> in = new ArrayList<String>(List.of(BASE_INPUTS));
        for (SkarrnAction a : SkarrnAction.values()) {
            if (a == SkarrnAction.NONE) continue;
            for (String f : CLIP_FIELDS) {
                in.add(a.clip + f);
            }
        }
        INPUTS = (String[])in.toArray(String[]::new);
    }

    private record Var(int slot, Expr.Node node) {
    }

    private record Channel(int bone, Expr.Node[] nodes) {
    }

    private record Layer(String name, Expr.Node weight, List<Channel> channels) {
    }
}

