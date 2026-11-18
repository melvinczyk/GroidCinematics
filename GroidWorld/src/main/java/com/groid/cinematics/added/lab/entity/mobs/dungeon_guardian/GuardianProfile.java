package com.groid.cinematics.added.lab.entity.mobs.dungeon_guardian;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathAttackGoal.AttackType;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity.ShieldElement;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathAttackGoal.AttackType.*;
import static com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity.ShieldElement.*;

/**
 * How the Dungeon Guardian fights in one delve set (docs/delve/ENCOUNTERS.md, "The Dungeon Guardian"): its skin, which of Zaevorath's three element
 * pools each phase draws from (and so which shield, mini-ultimate and attacks), the colour of each phase's glow and effects, and how its attacks are
 * weighed (0 bans one). The set's id is the delve theme's.
 */
public record GuardianProfile(String id, ShieldElement[] pools, int[] colors, int lunar, Map<AttackType, Float> weights) {

    public static final String DEFAULT = "toxic";
    private static final Map<String, GuardianProfile> ALL = new LinkedHashMap<>();

    static {
        add("toxic", p(NATURE, FIRE, NATURE), c(0x7CFF3A, 0xE8F04A, 0x3BE8A0), 0xD8FFB0, w(LASER_BREATH, 1.6f, CATALYTIC_STRIKE, 0.6f));
        add("frozen", p(AQUA, NATURE, AQUA), c(0x9FD8FF, 0xD8F2FF, 0x4A8CFF), 0xF0FAFF, w(TAIL_STOMP, 1.6f, HEAD_SLAM, 1.3f, MAGMA_STOMP, 0f));
        add("tomb", p(FIRE, NATURE, AQUA), c(0xFFC84A, 0xE09A3A, 0x3FD6C8), 0xFFF0B0, w(CATALYTIC_STRIKE, 1.5f, SHOOT_CATALYTIC_BOLT, 1.4f));
        add("copper", p(FIRE, AQUA, FIRE), c(0xFF8A2A, 0x7FD4FF, 0xFFB347), 0xFFE2B0, w(CATALYTIC_STRIKE, 2.0f, LASER_BREATH, 1.2f));
        add("stone_labyrinth", p(NATURE, FIRE, AQUA), c(0x9FCF5A, 0xE07A3A, 0x9FB8D0), 0xE8E2D0, w(HEAD_SLAM, 1.5f, TAIL_STOMP, 1.5f, BASIC_RANGED, 0.6f));
        add("magnetic", p(AQUA, FIRE, AQUA), c(0x3B8CFF, 0xFF3B5C, 0x9A6BFF), 0xC8D8FF, w(LASER_BREATH, 1.5f, SHOOT_CATALYTIC_BOLT, 1.5f, HEAD_SLAM, 0.7f));
        add("archaion", p(NATURE, AQUA, AQUA), c(0x1FE0D0, 0x2AA8FF, 0x6FF7FF), 0xB0FFF8, w(HEAD_SLAM, 1.4f, BASIC_RANGED, 0.7f));
        add("asterion", p(FIRE, FIRE, NATURE), c(0xFF8A3A, 0xFFB24A, 0xD0E05A), 0xFFE6B0, w(HEAD_COMBO, 1.5f, HEAD_SLAM, 1.5f, BASIC_RANGED, 0.5f));
        add("draugr", p(AQUA, NATURE, AQUA), c(0xBFE8FF, 0x8AFFD0, 0xE8FBFF), 0xFFFFFF, w(TAIL_STOMP, 1.4f, SHOOT_CATALYTIC_BOLT, 1.3f, MAGMA_STOMP, 0f));
        add("dwemer", p(FIRE, AQUA, FIRE), c(0xFFC04A, 0xCFE9FF, 0xFF9A2A), 0xFFF0C8, w(MAGMA_STOMP, 1.8f, LASER_BREATH, 1.3f));
        add("sanctum", p(NATURE, AQUA, FIRE), c(0x49F0FF, 0x7FB8FF, 0x3BE0E0), 0xD0FFFF, w(SHOOT_CATALYTIC_BOLT, 1.6f, BASIC_RANGED, 1.3f, MAGMA_STOMP, 0f));
    }

    public static GuardianProfile of(String id) {
        GuardianProfile p = ALL.get(id);
        return p != null ? p : ALL.get(DEFAULT);
    }

    public static boolean known(String id) {
        return ALL.containsKey(id);
    }

    public static Iterable<String> ids() {
        return ALL.keySet();
    }

    /** The pool of phase {@code i} (0, 1, 2). */
    public ShieldElement pool(int i) {
        return pools[Math.max(0, Math.min(2, i))];
    }

    public int color(int i) {
        return colors[Math.max(0, Math.min(2, i))];
    }

    public int weigh(AttackType a, int weight) {
        Float f = weights.get(a);
        return f == null ? weight : Math.round(weight * f);
    }

    private static void add(String id, ShieldElement[] pools, int[] colors, int lunar, Map<AttackType, Float> weights) {
        ALL.put(id, new GuardianProfile(id, pools, colors, lunar, weights));
    }

    private static ShieldElement[] p(ShieldElement a, ShieldElement b, ShieldElement c) {
        return new ShieldElement[]{a, b, c};
    }

    private static int[] c(int a, int b, int c) {
        return new int[]{a, b, c};
    }

    private static Map<AttackType, Float> w(Object... kv) {
        Map<AttackType, Float> m = new EnumMap<>(AttackType.class);
        for (int i = 0; i < kv.length; i += 2) m.put((AttackType) kv[i], (Float) kv[i + 1]);
        return m;
    }
}
