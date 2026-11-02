package com.groid.cinematics.added.asterion.physics;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import com.groid.cinematics.added.asterion.port.compat.MathCompat;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class ModelCollider {
    private static final Vec3[] WORLD = new Vec3[]{new Vec3(1.0, 0.0, 0.0), new Vec3(0.0, 1.0, 0.0), new Vec3(0.0, 0.0, 1.0)};
    private static final Map<String, ModelCollider> CACHE = new ConcurrentHashMap<String, ModelCollider>();
    private final List<Box> boxes;

    private ModelCollider(List<Box> boxes) {
        this.boxes = List.copyOf(boxes);
    }

    public static ModelCollider load(String name) {
        return CACHE.computeIfAbsent(name, ModelCollider::read);
    }

    /*
     * Enabled aggressive exception aggregation
     */
    private static ModelCollider read(String name) {
        String path = "/assets/asterion/geckolib/models/physics/" + name + ".geo.json";
        try (InputStream stream = Objects.requireNonNull(ModelCollider.class.getResourceAsStream((String)(ModelCollider.class.getResource(path) != null ? path : path.replace("geckolib/models/", "geo/"))), path);){
            ModelCollider modelCollider;
            try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8);){
                JsonArray bones = JsonParser.parseReader((Reader)reader).getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
                HashMap<String, JsonObject> definitions = new HashMap<String, JsonObject>();
                for (JsonElement entry : bones) {
                    JsonObject bone = entry.getAsJsonObject();
                    definitions.put(bone.get("name").getAsString(), bone);
                }
                HashMap<String, Matrix4f> transforms = new HashMap<String, Matrix4f>();
                ArrayList<Box> boxes = new ArrayList<Box>();
                for (JsonElement entry : bones) {
                    JsonObject bone = entry.getAsJsonObject();
                    if (!bone.has("cubes")) continue;
                    String boneName = bone.get("name").getAsString();
                    Matrix4f transform = ModelCollider.boneTransform(boneName, definitions, transforms);
                    for (JsonElement cubeEntry : bone.getAsJsonArray("cubes")) {
                        JsonObject cube = cubeEntry.getAsJsonObject();
                        Vec3 size = ModelCollider.vec(cube, "size");
                        Vec3 origin = ModelCollider.vec(cube, "origin");
                        double inflate = cube.has("inflate") ? cube.get("inflate").getAsDouble() : 0.0;
                        Vec3 half = size.scale(0.03125).add(inflate / 16.0, inflate / 16.0, inflate / 16.0);
                        if (size.z == 0.0 && size.x > 0.0 && size.y > 0.0 && boneName.toLowerCase(Locale.ROOT).contains("blade")) {
                            Matrix4f planeMatrix = new Matrix4f((Matrix4fc)transform);
                            ModelCollider.rotateAt(planeMatrix, cube);
                            ModelCollider.texturedBlade(boxes, name, cube, planeMatrix, origin, size);
                            continue;
                        }
                        if (half.x <= 0.0 || half.y <= 0.0 || half.z <= 0.0) continue;
                        Matrix4f matrix = new Matrix4f((Matrix4fc)transform);
                        ModelCollider.rotateAt(matrix, cube);
                        Vec3 center = new Vec3(-(origin.x + size.x / 2.0) / 16.0, (origin.y + size.y / 2.0) / 16.0, (origin.z + size.z / 2.0) / 16.0);
                        center = ModelCollider.position(matrix, center);
                        Vec3[] axes = new Vec3[3];
                        for (int i = 0; i < 3; ++i) {
                            axes[i] = ModelCollider.direction(matrix, WORLD[i]);
                        }
                        boxes.add(new Box(center, half, axes, boneName.toLowerCase(Locale.ROOT).contains("blade")));
                    }
                }
                if (boxes.isEmpty()) {
                    throw new IllegalStateException("Empty collider " + name);
                }
                modelCollider = new ModelCollider(boxes);
            }
            return modelCollider;
        }
        catch (Exception ex) {
            throw new IllegalStateException("Cannot load model collider " + name, ex);
        }
    }

    private static void texturedBlade(List<Box> boxes, String name, JsonObject cube, Matrix4f matrix, Vec3 origin, Vec3 size) throws Exception {
        BufferedImage image;
        JsonObject uv = cube.getAsJsonObject("uv").getAsJsonObject("north");
        JsonArray start = uv.getAsJsonArray("uv");
        JsonArray span = uv.getAsJsonArray("uv_size");
        int width = Math.abs(span.get(0).getAsInt());
        int height = Math.abs(span.get(1).getAsInt());
        try (InputStream stream = Objects.requireNonNull(ModelCollider.class.getResourceAsStream("/assets/asterion/textures/physics/" + name + ".png"));){
            image = ImageIO.read(stream);
        }
        Vec3[] axes = new Vec3[]{ModelCollider.direction(matrix, WORLD[0]), ModelCollider.direction(matrix, WORLD[1]), ModelCollider.direction(matrix, WORLD[2])};
        LinkedHashMap<Long, int[]> rectangles = new LinkedHashMap<Long, int[]>();
        ArrayList<int[]> finished = new ArrayList<int[]>();
        for (int row = 0; row < height; ++row) {
            HashSet<Long> hashSet = new HashSet<Long>();
            int col = 0;
            while (col < width) {
                if (!ModelCollider.opaque(image, start, span, col, row)) {
                    ++col;
                    continue;
                }
                int left = col;
                while (col < width && ModelCollider.opaque(image, start, span, col, row)) {
                    ++col;
                }
                long key = (long)left << 32 | (long)col;
                hashSet.add(key);
                int[] rect = (int[])rectangles.get(key);
                if (rect == null) {
                    rectangles.put(key, new int[]{left, col, row, row + 1});
                    continue;
                }
                rect[3] = row + 1;
            }
            Iterator<Map.Entry<Long, int[]>> iterator = rectangles.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<Long, int[]> entry = iterator.next();
                if (hashSet.contains(entry.getKey())) continue;
                finished.add((int[])entry.getValue());
                iterator.remove();
            }
        }
        finished.addAll(rectangles.values());
        for (int[] nArray : finished) {
            double x0 = origin.x + size.x * (double)nArray[0] / (double)width;
            double x1 = origin.x + size.x * (double)nArray[1] / (double)width;
            double y0 = origin.y + size.y * (1.0 - (double)nArray[3] / (double)height);
            double y1 = origin.y + size.y * (1.0 - (double)nArray[2] / (double)height);
            Vec3 center = ModelCollider.position(matrix, new Vec3(-(x0 + x1) / 32.0, (y0 + y1) / 32.0, origin.z / 16.0));
            boxes.add(new Box(center, new Vec3((x1 - x0) / 32.0, (y1 - y0) / 32.0, 0.015625), axes, true));
        }
    }

    private static boolean opaque(BufferedImage image, JsonArray start, JsonArray span, int col, int row) {
        int x = start.get(0).getAsInt() + (span.get(0).getAsInt() < 0 ? -col - 1 : col);
        int y = start.get(1).getAsInt() + (span.get(1).getAsInt() < 0 ? -row - 1 : row);
        return x >= 0 && y >= 0 && x < image.getWidth() && y < image.getHeight() && image.getRGB(x, y) >>> 24 >= 96;
    }

    private static Matrix4f boneTransform(String name, Map<String, JsonObject> bones, Map<String, Matrix4f> cache) {
        if (cache.containsKey(name)) {
            return cache.get(name);
        }
        JsonObject bone = bones.get(name);
        Matrix4f matrix = bone.has("parent") ? new Matrix4f((Matrix4fc)ModelCollider.boneTransform(bone.get("parent").getAsString(), bones, cache)) : new Matrix4f();
        ModelCollider.rotateAt(matrix, bone);
        cache.put(name, matrix);
        return matrix;
    }

    private static void rotateAt(Matrix4f matrix, JsonObject object) {
        Vec3 p = ModelCollider.vec(object, "pivot").multiply(-1.0, 1.0, 1.0).scale(0.0625);
        Vec3 r = ModelCollider.vec(object, "rotation").scale(Math.PI / 180);
        matrix.translate((float)p.x, (float)p.y, (float)p.z).rotateZ((float)r.z).rotateY((float)(-r.y)).rotateX((float)(-r.x)).translate((float)(-p.x), (float)(-p.y), (float)(-p.z));
    }

    private static Vec3 vec(JsonObject object, String key) {
        if (!object.has(key)) {
            return Vec3.ZERO;
        }
        JsonArray a = object.getAsJsonArray(key);
        return new Vec3(a.get(0).getAsDouble(), a.get(1).getAsDouble(), a.get(2).getAsDouble());
    }

    private static Vec3 position(Matrix4f m, Vec3 v) {
        Vector3f p = m.transformPosition(new Vector3f((float)v.x, (float)v.y, (float)v.z));
        return new Vec3((double)p.x, (double)p.y, (double)p.z);
    }

    private static Vec3 direction(Matrix4f m, Vec3 v) {
        Vector3f p = m.transformDirection(new Vector3f((float)v.x, (float)v.y, (float)v.z));
        return new Vec3((double)p.x, (double)p.y, (double)p.z).normalize();
    }

    public List<Box> world(Vec3 center, Quaternionf rotation, double scale, Vec3 modelCenter, double alignment) {
        Matrix4f matrix = new Matrix4f().rotate((Quaternionfc)rotation).scale((float)scale).translate((float)(-modelCenter.x), (float)(-modelCenter.y), (float)(-modelCenter.z)).rotateY((float)alignment);
        ArrayList<Box> result = new ArrayList<Box>(this.boxes.size());
        for (Box box : this.boxes) {
            Vec3[] axes = new Vec3[3];
            for (int i = 0; i < 3; ++i) {
                axes[i] = ModelCollider.direction(matrix, box.axes[i]);
            }
            result.add(new Box(ModelCollider.position(matrix, box.center).add(center), box.half.scale(scale), axes, box.blade));
        }
        return result;
    }

    public static AABB bounds(List<Box> boxes) {
        AABB bounds = boxes.get(0).bounds();
        for (int i = 1; i < boxes.size(); ++i) {
            bounds = bounds.minmax(boxes.get(i).bounds());
        }
        return bounds;
    }

    public static Contact contact(Box box, AABB other) {
        int i;
        Vec3 delta = other.getCenter().subtract(box.center);
        Vec3 half = new Vec3(other.getXsize() / 2.0, other.getYsize() / 2.0, other.getZsize() / 2.0);
        double depth = Double.POSITIVE_INFINITY;
        Vec3 normal = null;
        for (i = 0; i < 15; ++i) {
            Vec3 raw = i < 3 ? box.axes[i] : (i < 6 ? WORLD[i - 3] : box.axes[(i - 6) / 3].cross(WORLD[(i - 6) % 3]));
            if (raw.lengthSqr() < 1.0E-10) continue;
            Vec3 axis = raw.normalize();
            double overlap = ModelCollider.radius(box.half, box.axes, axis) + ModelCollider.radius(half, WORLD, axis) - Math.abs(delta.dot(axis));
            if (overlap <= 4.5E-4) {
                return null;
            }
            if (!(overlap < depth)) continue;
            depth = overlap;
            normal = axis.scale(delta.dot(axis) < 0.0 ? 1.0 : -1.0);
        }
        Vec3 point = box.center;
        double[] extents = new double[]{box.half.x, box.half.y, box.half.z};
        for (i = 0; i < 3; ++i) {
            double dot = box.axes[i].dot(normal);
            if (!(Math.abs(dot) > 0.001)) continue;
            point = point.add(box.axes[i].scale(-Math.signum(dot) * extents[i]));
        }
        point = new Vec3(MathCompat.clamp(point.x, other.minX, other.maxX), MathCompat.clamp(point.y, other.minY, other.maxY), MathCompat.clamp(point.z, other.minZ, other.maxZ));
        return new Contact(normal, depth, point, box.blade);
    }

    private static double radius(Vec3 h, Vec3[] axes, Vec3 dir) {
        return h.x * Math.abs(axes[0].dot(dir)) + h.y * Math.abs(axes[1].dot(dir)) + h.z * Math.abs(axes[2].dot(dir));
    }

    public record Box(Vec3 center, Vec3 half, Vec3[] axes, boolean blade) {
        public AABB bounds() {
            double x = ModelCollider.radius(this.half, this.axes, WORLD[0]);
            double y = ModelCollider.radius(this.half, this.axes, WORLD[1]);
            double z = ModelCollider.radius(this.half, this.axes, WORLD[2]);
            return new AABB(this.center.x - x, this.center.y - y, this.center.z - z, this.center.x + x, this.center.y + y, this.center.z + z);
        }
    }

    public record Contact(Vec3 normal, double depth, Vec3 point, boolean blade) {
    }
}

