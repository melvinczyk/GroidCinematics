package com.groid.cine.sim.geo;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.groid.cine.sim.Simulator;

import java.io.BufferedOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Every actor's bones as GeckoLib posed them ({@link GeoSim.Actor#channels}), frame by frame, for the renderer: it draws these instead of
 * evaluating the animations itself, so the animatic's limbs are the game's. Two files: {@code <prefix>_poses.bin} (records: uint16 actor,
 * uint16 0, then per bone rot x y z (radians), pos x y z (px), scale x y z as little-endian float16, then a byte per bone, 1 = hidden) and
 * {@code <prefix>_poses.json} (the rigs' bone names, parents first; the actors; per frame its time, byte offset and record count).
 */
public final class PoseTrack implements Closeable {
    private final Path json;
    private final OutputStream bin;
    private final Map<String, List<String>> rigs = new LinkedHashMap<>();
    private final List<String[]> actors = new ArrayList<>();
    private final Map<String, Integer> index = new LinkedHashMap<>();
    private final JsonArray frames = new JsonArray();
    private long offset;
    private float t = Float.NaN;
    private int count;
    private long frameAt;

    public PoseTrack(Path dir, String prefix) throws IOException {
        Files.createDirectories(dir);
        this.json = dir.resolve(prefix + "_poses.json");
        this.bin = new BufferedOutputStream(Files.newOutputStream(dir.resolve(prefix + "_poses.bin")), 1 << 20);
    }

    /** An actor ({@code id}, as the frames name it) on a rig ({@code rig}: the model's name). */
    public void actor(String id, String rig, GeoSim.Actor a) {
        rigs.putIfAbsent(rig, a.bones());
        index.put(id, actors.size());
        actors.add(new String[]{id, rig});
    }

    /** Starts the frame at {@code time}. */
    public void frame(float time) {
        close(false);
        t = time;
        count = 0;
        frameAt = offset;
    }

    /** The actor's pose now (posed by the caller for this frame). */
    public void pose(String id, GeoSim.Actor a) throws IOException {
        Integer k = index.get(id);
        if (k == null) throw new IllegalArgumentException("no actor " + id);
        List<String> bones = rigs.get(actors.get(k)[1]);
        Map<String, float[]> ch = a.channels();
        ByteBuffer b = ByteBuffer.allocate(4 + bones.size() * 19).order(ByteOrder.LITTLE_ENDIAN);
        b.putShort((short) (int) k).putShort((short) 0);
        for (String n : bones) {
            float[] c = ch.get(n);
            for (int i = 0; i < 9; i++) b.putShort(half(c == null ? (i >= 6 ? 1 : 0) : c[i]));
        }
        for (String n : bones) {
            float[] c = ch.get(n);
            b.put((byte) (c != null && c[9] > 0 ? 1 : 0));
        }
        bin.write(b.array());
        offset += b.capacity();
        count++;
    }

    private void close(boolean last) {
        if (Float.isNaN(t)) return;
        JsonArray f = new JsonArray();
        f.add(t);
        f.add(frameAt);
        f.add(count);
        frames.add(f);
        t = Float.NaN;
    }

    @Override
    public void close() throws IOException {
        close(true);
        bin.close();
        JsonObject o = new JsonObject();
        JsonObject r = new JsonObject();
        for (Map.Entry<String, List<String>> e : rigs.entrySet()) {
            JsonArray names = new JsonArray();
            e.getValue().forEach(names::add);
            r.add(e.getKey(), names);
        }
        o.add("rigs", r);
        JsonArray as = new JsonArray();
        for (String[] a : actors) {
            JsonObject x = new JsonObject();
            x.addProperty("id", a[0]);
            x.addProperty("rig", a[1]);
            as.add(x);
        }
        o.add("actors", as);
        o.add("frames", frames);
        Simulator.Json.write(json, o);
    }

    /** IEEE half precision (rounded to nearest), as numpy's float16. */
    static short half(float f) {
        int bits = Float.floatToIntBits(f), sign = (bits >>> 16) & 0x8000, exp = ((bits >>> 23) & 0xff) - 127 + 15, mant = bits & 0x7fffff;
        if (exp >= 31) return (short) (sign | 0x7c00);
        if (exp <= 0) {
            if (exp < -10) return (short) sign;
            mant |= 0x800000;
            int shift = 14 - exp;
            int h = mant >> shift;
            if (((mant >> (shift - 1)) & 1) != 0) h++;
            return (short) (sign | h);
        }
        int h = sign | (exp << 10) | (mant >> 13);
        if ((mant & 0x1000) != 0) h++;
        return (short) h;
    }
}
