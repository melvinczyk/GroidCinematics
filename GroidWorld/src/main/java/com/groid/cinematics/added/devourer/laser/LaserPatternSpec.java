package com.groid.cinematics.added.devourer.laser;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.groid.cinematics.added.devourer.entity.projectile.DogLaserVolleyEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public final class LaserPatternSpec {
    private final Spawn spawn;
    private final List<Emitter> emitters;
    private final int weight;
    private final boolean phaseOne;
    private final boolean phaseTwo;
    private final float minHealth;
    private final float maxHealth;

    private LaserPatternSpec(Spawn spawn, List<Emitter> emitters, int weight, boolean phaseOne, boolean phaseTwo, float minHealth, float maxHealth) {
        this.spawn = spawn;
        this.emitters = emitters;
        this.weight = weight;
        this.phaseOne = phaseOne;
        this.phaseTwo = phaseTwo;
        this.minHealth = minHealth;
        this.maxHealth = maxHealth;
    }

    public Spawn spawn() {
        return this.spawn;
    }

    public int weight() {
        return this.weight;
    }

    public boolean eligible(boolean inPhaseTwo, float healthFraction) {
        if (this.weight <= 0) {
            return false;
        }
        if (!(!inPhaseTwo ? this.phaseOne : this.phaseTwo)) {
            return false;
        }
        return healthFraction >= this.minHealth && healthFraction <= this.maxHealth;
    }

    public List<DogLaserVolleyEntity.Beam> build(RandomSource random, Anchors anchors, int cap) {
        ArrayList<DogLaserVolleyEntity.Beam> beams = new ArrayList<DogLaserVolleyEntity.Beam>();
        for (Emitter emitter : this.emitters) {
            emitter.emit(beams, random, anchors, Vec3.ZERO, 0.0, cap);
            if (beams.size() < cap) continue;
            break;
        }
        return beams.size() > cap ? new ArrayList<DogLaserVolleyEntity.Beam>(beams.subList(0, cap)) : beams;
    }

    public static LaserPatternSpec parse(JsonObject json) {
        float maxHealth;
        float minHealth;
        Spawn spawn = switch (GsonHelper.getAsString((JsonObject)json, (String)"spawn", (String)"target").toLowerCase()) {
            case "caster" -> Spawn.CASTER;
            case "target" -> Spawn.TARGET;
            default -> throw new IllegalArgumentException("spawn must be \"target\" or \"caster\"");
        };
        JsonArray array = GsonHelper.getAsJsonArray((JsonObject)json, (String)"emitters");
        ArrayList<Emitter> emitters = new ArrayList<Emitter>(array.size());
        for (JsonElement element : array) {
            emitters.add(LaserPatternSpec.parseEmitter(GsonHelper.convertToJsonObject((JsonElement)element, (String)"emitter")));
        }
        int weight = GsonHelper.getAsInt((JsonObject)json, (String)"weight", (int)1);
        boolean phaseOne = true;
        boolean phaseTwo = true;
        if (json.has("phases")) {
            phaseOne = false;
            phaseTwo = false;
            for (JsonElement element : GsonHelper.getAsJsonArray((JsonObject)json, (String)"phases")) {
                int phase = element.getAsInt();
                if (phase == 1) {
                    phaseOne = true;
                    continue;
                }
                if (phase == 2) {
                    phaseTwo = true;
                    continue;
                }
                throw new IllegalArgumentException("phases may only contain 1 and 2");
            }
            if (!phaseOne && !phaseTwo) {
                throw new IllegalArgumentException("phases must not be empty");
            }
        }
        if ((minHealth = GsonHelper.getAsFloat((JsonObject)json, (String)"min_health", (float)0.0f)) > (maxHealth = GsonHelper.getAsFloat((JsonObject)json, (String)"max_health", (float)1.0f))) {
            throw new IllegalArgumentException("min_health must not be above max_health");
        }
        return new LaserPatternSpec(spawn, emitters, weight, phaseOne, phaseTwo, minHealth, maxHealth);
    }

    private static Emitter parseEmitter(JsonObject json) {
        String type = GsonHelper.getAsString((JsonObject)json, (String)"type");
        String path = type.substring(Math.max(type.lastIndexOf(':'), type.lastIndexOf('/')) + 1);   // GROID: "groidcinematics:devourer/cone" (his "dog:cone") is "cone"
        float length = GsonHelper.getAsFloat((JsonObject)json, (String)"length", (float)150.0f);
        float radius = GsonHelper.getAsFloat((JsonObject)json, (String)"radius", (float)0.0f);
        return switch (path) {
            case "ring" -> LaserPatternSpec.parseRing(json, length, radius);
            case "cone" -> LaserPatternSpec.parseCone(json, length, radius);
            case "lattice" -> LaserPatternSpec.parseLattice(json, length, radius);
            case "shell" -> LaserPatternSpec.parseShell(json, length, radius);
            case "converge" -> LaserPatternSpec.parseConverge(json, length, radius);
            case "custom" -> LaserPatternSpec.parseCustom(json, length, radius);
            case "repeat" -> LaserPatternSpec.parseRepeat(json);
            default -> throw new IllegalArgumentException("unknown emitter type \"" + type + "\"");
        };
    }

    private static Emitter parseRing(JsonObject json, float length, float radius) {
        int count = LaserPatternSpec.positive(GsonHelper.getAsInt((JsonObject)json, (String)"count", (int)12), "count");
        double ringRadius = GsonHelper.getAsDouble((JsonObject)json, (String)"radius_blocks", (double)20.0);
        double height = GsonHelper.getAsDouble((JsonObject)json, (String)"height", (double)0.0);
        int gaps = Math.max(0, GsonHelper.getAsInt((JsonObject)json, (String)"gaps", (int)0));
        boolean randomPhase = GsonHelper.getAsBoolean((JsonObject)json, (String)"random_phase", (boolean)false);
        PointRef aim = PointRef.parseDirection(json, "aim", new Vec3(0.0, -1.0, 0.0));
        return (out, random, anchors, offset, yaw, cap) -> {
            double phase = (randomPhase ? random.nextDouble() * Math.PI * 2.0 : 0.0) + yaw;
            int gapStart = gaps > 0 && gaps < count ? random.nextInt(count) : -1;
            for (int i = 0; i < count && out.size() < cap; ++i) {
                if (gapStart >= 0 && LaserPatternSpec.withinGap(i, gapStart, gaps, count)) continue;
                double angle = phase + Math.PI * 2 / (double)count * (double)i;
                Vec3 origin = new Vec3(Math.cos(angle) * ringRadius, height, Math.sin(angle) * ringRadius).add(offset);
                out.add(new DogLaserVolleyEntity.Beam(origin, aim.direction(anchors, origin, yaw), length, radius));
            }
        };
    }

    private static Emitter parseCone(JsonObject json, float length, float radius) {
        int pitchSteps = LaserPatternSpec.positive(GsonHelper.getAsInt((JsonObject)json, (String)"pitch_steps", (int)7), "pitch_steps");
        int yawSteps = LaserPatternSpec.positive(GsonHelper.getAsInt((JsonObject)json, (String)"yaw_steps", (int)13), "yaw_steps");
        double pitchSpan = GsonHelper.getAsDouble((JsonObject)json, (String)"pitch_span", (double)90.0);
        double yawSpan = GsonHelper.getAsDouble((JsonObject)json, (String)"yaw_span", (double)120.0);
        PointRef from = PointRef.parsePoint(json, "origin", PointRef.zero());
        PointRef towards = PointRef.parsePoint(json, "aim_at", PointRef.anchor(AnchorKind.TARGET_EYES));
        return (out, random, anchors, offset, yaw, cap) -> {
            Vec3 origin = from.point(anchors, yaw).add(offset);
            Vec3 base = towards.point(anchors, yaw).subtract(origin);
            if (base.lengthSqr() < 1.0E-6) {
                base = new Vec3(0.0, 0.0, 1.0);
            }
            base = base.normalize();
            float baseYaw = (float)Math.toDegrees(Math.atan2(-base.x, base.z));
            float basePitch = (float)Math.toDegrees(-Math.asin(base.y));
            for (int row = 0; row < pitchSteps && out.size() < cap; ++row) {
                float pitchOffset = (float)(LaserPatternSpec.step(row, pitchSteps) * pitchSpan);
                for (int i = 0; i < yawSteps && out.size() < cap; ++i) {
                    float yawOffset = (float)(LaserPatternSpec.step(i, yawSteps) * yawSpan);
                    Vec3 dir = Vec3.directionFromRotation((float)(basePitch + pitchOffset), (float)(baseYaw + yawOffset));
                    out.add(new DogLaserVolleyEntity.Beam(origin, dir.normalize(), length, radius));
                }
            }
        };
    }

    private static Emitter parseLattice(JsonObject json, float length, float radius) {
        int lanes = LaserPatternSpec.positive(GsonHelper.getAsInt((JsonObject)json, (String)"lanes", (int)5), "lanes");
        double spacing = GsonHelper.getAsDouble((JsonObject)json, (String)"spacing", (double)9.0);
        double distance = GsonHelper.getAsDouble((JsonObject)json, (String)"distance", (double)45.0);
        double height = GsonHelper.getAsDouble((JsonObject)json, (String)"height", (double)0.0);
        int sets = Math.max(1, GsonHelper.getAsInt((JsonObject)json, (String)"sets", (int)2));
        boolean bothSides = GsonHelper.getAsBoolean((JsonObject)json, (String)"both_sides", (boolean)false);
        boolean randomPhase = GsonHelper.getAsBoolean((JsonObject)json, (String)"random_phase", (boolean)false);
        boolean spread = GsonHelper.getAsBoolean((JsonObject)json, (String)"spread", (boolean)false);
        return (out, random, anchors, offset, yaw, cap) -> {
            double basePhase = (randomPhase ? random.nextDouble() * Math.PI * 2.0 : 0.0) + yaw;
            for (int set = 0; set < sets && out.size() < cap; ++set) {
                int side;
                double setYaw = basePhase + (double)set * (Math.PI / (double)sets);
                Vec3 axis = new Vec3(Math.cos(setYaw), 0.0, Math.sin(setYaw));
                Vec3 across = new Vec3(-Math.sin(setYaw), 0.0, Math.cos(setYaw));
                int n = side = bothSides ? -1 : 1;
                while (side <= 1 && out.size() < cap) {
                    Vec3 source = axis.scale(-distance * (double)side).add(0.0, height, 0.0).add(offset);
                    for (int i = 0; i < lanes && out.size() < cap; ++i) {
                        double lane = ((double)i - (double)(lanes - 1) / 2.0) * spacing;
                        if (spread) {
                            Vec3 aimPoint = across.scale(lane).add(0.0, height, 0.0).add(offset);
                            Vec3 dir = aimPoint.subtract(source);
                            if (dir.lengthSqr() < 1.0E-6) continue;
                            out.add(new DogLaserVolleyEntity.Beam(source, dir.normalize(), length, radius));
                            continue;
                        }
                        out.add(new DogLaserVolleyEntity.Beam(source.add(across.scale(lane)), axis.scale((double)side), length, radius));
                    }
                    side += 2;
                }
            }
        };
    }

    private static Emitter parseShell(JsonObject json, float length, float radius) {
        int count = LaserPatternSpec.positive(GsonHelper.getAsInt((JsonObject)json, (String)"count", (int)100), "count");
        double shellRadius = GsonHelper.getAsDouble((JsonObject)json, (String)"shell_radius", (double)100.0);
        double scatter = GsonHelper.getAsDouble((JsonObject)json, (String)"scatter", (double)35.0);
        return (out, random, anchors, offset, yaw, cap) -> {
            for (int i = 0; i < count && out.size() < cap; ++i) {
                Vec3 origin = LaserPatternSpec.randomUnit(random).scale(shellRadius).add(offset);
                Vec3 through = LaserPatternSpec.randomUnit(random).scale(random.nextDouble() * scatter).add(offset);
                Vec3 dir = through.subtract(origin);
                if (dir.lengthSqr() < 1.0E-6) continue;
                out.add(new DogLaserVolleyEntity.Beam(origin, dir.normalize(), length, radius));
            }
        };
    }

    private static Emitter parseConverge(JsonObject json, float length, float radius) {
        int count = LaserPatternSpec.positive(GsonHelper.getAsInt((JsonObject)json, (String)"count", (int)16), "count");
        double shellRadius = GsonHelper.getAsDouble((JsonObject)json, (String)"shell_radius", (double)70.0);
        PointRef focus = PointRef.parsePoint(json, "focus", PointRef.anchor(AnchorKind.TARGET_EYES));
        return (out, random, anchors, offset, yaw, cap) -> {
            Vec3 point = focus.point(anchors, yaw).add(offset);
            for (int i = 0; i < count && out.size() < cap; ++i) {
                Vec3 origin = point.add(LaserPatternSpec.randomUnit(random).scale(shellRadius));
                Vec3 dir = point.subtract(origin);
                if (dir.lengthSqr() < 1.0E-6) continue;
                out.add(new DogLaserVolleyEntity.Beam(origin, dir.normalize(), length, radius));
            }
        };
    }

    private static Emitter parseCustom(JsonObject json, float length, float radius) {
        JsonArray array = GsonHelper.getAsJsonArray((JsonObject)json, (String)"beams");
        ArrayList<CustomBeam> parsed = new ArrayList<CustomBeam>(array.size());
        for (JsonElement element : array) {
            JsonObject entry = GsonHelper.convertToJsonObject((JsonElement)element, (String)"beam");
            PointRef origin = PointRef.parsePoint(entry, "origin", PointRef.zero());
            PointRef aimAt = entry.has("aim_at") ? PointRef.parsePoint(entry, "aim_at", PointRef.zero()) : null;
            PointRef aim = aimAt == null ? PointRef.parseDirection(entry, "aim", new Vec3(0.0, -1.0, 0.0)) : null;
            parsed.add(new CustomBeam(origin, aim, aimAt, GsonHelper.getAsFloat((JsonObject)entry, (String)"length", (float)length), GsonHelper.getAsFloat((JsonObject)entry, (String)"radius", (float)radius)));
        }
        return (out, random, anchors, offset, yaw, cap) -> {
            for (CustomBeam beam : parsed) {
                Vec3 dir;
                if (out.size() >= cap) {
                    return;
                }
                Vec3 origin = beam.origin.point(anchors, yaw).add(offset);
                if (beam.aimAt != null) {
                    dir = beam.aimAt.point(anchors, yaw).add(offset).subtract(origin);
                    if (dir.lengthSqr() < 1.0E-6) continue;
                    dir = dir.normalize();
                } else {
                    dir = beam.aim.direction(anchors, origin, yaw);
                }
                out.add(new DogLaserVolleyEntity.Beam(origin, dir, beam.length, beam.radius));
            }
        };
    }

    private static Emitter parseRepeat(JsonObject json) {
        int count = LaserPatternSpec.positive(GsonHelper.getAsInt((JsonObject)json, (String)"count", (int)2), "count");
        double rotateY = Math.toRadians(GsonHelper.getAsDouble((JsonObject)json, (String)"rotate_y", (double)0.0));
        Vec3 translate = json.has("translate") ? LaserPatternSpec.readVec(json.get("translate"), "translate") : Vec3.ZERO;
        Emitter inner = LaserPatternSpec.parseEmitter(GsonHelper.getAsJsonObject((JsonObject)json, (String)"of"));
        return (out, random, anchors, offset, yaw, cap) -> {
            for (int i = 0; i < count && out.size() < cap; ++i) {
                Vec3 step = LaserPatternSpec.rotateY(translate.scale((double)i), yaw);
                inner.emit(out, random, anchors, offset.add(step), yaw + rotateY * (double)i, cap);
            }
        };
    }

    private static boolean withinGap(int index, int gapStart, int gaps, int count) {
        for (int g = 0; g < gaps; ++g) {
            if (index != (gapStart + g) % count) continue;
            return true;
        }
        return false;
    }

    private static double step(int i, int steps) {
        return steps <= 1 ? 0.0 : (double)i / (double)(steps - 1) - 0.5;
    }

    private static Vec3 rotateY(Vec3 vec, double yaw) {
        if (yaw == 0.0 || vec.lengthSqr() < 1.0E-12) {
            return vec;
        }
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        return new Vec3(vec.x * cos - vec.z * sin, vec.y, vec.x * sin + vec.z * cos);
    }

    private static Vec3 readVec(JsonElement element, String key) {
        JsonArray array = GsonHelper.convertToJsonArray((JsonElement)element, (String)key);
        if (array.size() != 3) {
            throw new IllegalArgumentException(key + " must be [x, y, z]");
        }
        return new Vec3(array.get(0).getAsDouble(), array.get(1).getAsDouble(), array.get(2).getAsDouble());
    }

    private static int positive(int value, String key) {
        if (value <= 0) {
            throw new IllegalArgumentException(key + " must be at least 1");
        }
        return value;
    }

    private static Vec3 randomUnit(RandomSource random) {
        double z;
        double y;
        double x;
        double lenSqr;
        while (!((lenSqr = (x = random.nextDouble() * 2.0 - 1.0) * x + (y = random.nextDouble() * 2.0 - 1.0) * y + (z = random.nextDouble() * 2.0 - 1.0) * z) > 1.0E-4) || !(lenSqr <= 1.0)) {
        }
        return new Vec3(x, y, z).scale(1.0 / Math.sqrt(lenSqr));
    }

    public static enum Spawn {
        TARGET,
        CASTER;

    }

    private static interface Emitter {
        public void emit(List<DogLaserVolleyEntity.Beam> var1, RandomSource var2, Anchors var3, Vec3 var4, double var5, int var7);
    }

    public record Anchors(Vec3 targetEyes, Vec3 targetFeet, Vec3 caster) {
    }

    private record PointRef(Vec3 literal, AnchorKind anchor) {
        static PointRef zero() {
            return new PointRef(Vec3.ZERO, null);
        }

        static PointRef anchor(AnchorKind kind) {
            return new PointRef(Vec3.ZERO, kind);
        }

        static PointRef parsePoint(JsonObject json, String key, PointRef fallback) {
            if (!json.has(key)) {
                return fallback;
            }
            JsonElement element = json.get(key);
            if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
                return new PointRef(Vec3.ZERO, PointRef.parseAnchor(element.getAsString(), key));
            }
            return new PointRef(LaserPatternSpec.readVec(element, key), null);
        }

        static PointRef parseDirection(JsonObject json, String key, Vec3 fallback) {
            if (!json.has(key)) {
                return new PointRef(fallback, null);
            }
            JsonElement element = json.get(key);
            if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
                String name;
                return switch (name = element.getAsString().toLowerCase()) {
                    case "down" -> new PointRef(new Vec3(0.0, -1.0, 0.0), null);
                    case "up" -> new PointRef(new Vec3(0.0, 1.0, 0.0), null);
                    default -> new PointRef(Vec3.ZERO, PointRef.parseAnchor(name, key));
                };
            }
            Vec3 vec = LaserPatternSpec.readVec(element, key);
            if (vec.lengthSqr() < 1.0E-6) {
                throw new IllegalArgumentException(key + " must not be a zero-length direction");
            }
            return new PointRef(vec.normalize(), null);
        }

        Vec3 point(Anchors anchors, double yaw) {
            return this.anchor == null ? LaserPatternSpec.rotateY(this.literal, yaw) : PointRef.resolve(anchors, this.anchor);
        }

        Vec3 direction(Anchors anchors, Vec3 origin, double yaw) {
            if (this.anchor == null) {
                return LaserPatternSpec.rotateY(this.literal, yaw);
            }
            Vec3 delta = PointRef.resolve(anchors, this.anchor).subtract(origin);
            return delta.lengthSqr() < 1.0E-6 ? new Vec3(0.0, -1.0, 0.0) : delta.normalize();
        }

        private static Vec3 resolve(Anchors anchors, AnchorKind kind) {
            return switch (kind) {
                case TARGET_EYES -> anchors.targetEyes();
                case TARGET_FEET -> anchors.targetFeet();
                case CASTER -> anchors.caster();
            };
        }

        private static AnchorKind parseAnchor(String name, String key) {
            return switch (name.toLowerCase()) {
                case "target_eyes" -> AnchorKind.TARGET_EYES;
                case "target_feet", "target" -> AnchorKind.TARGET_FEET;
                case "caster" -> AnchorKind.CASTER;
                default -> throw new IllegalArgumentException(key + ": unknown anchor \"" + name + "\"");
            };
        }
    }

    private static enum AnchorKind {
        TARGET_EYES,
        TARGET_FEET,
        CASTER;

    }

    private record CustomBeam(PointRef origin, PointRef aim, PointRef aimAt, float length, float radius) {
    }
}

