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
public record GuardianProfile(String id, String name, float pitch, ShieldElement[] pools, int[] colors, int lunar, Map<AttackType, Float> weights) {

    public static final String DEFAULT = "toxic";
    private static final Map<String, GuardianProfile> ALL = new LinkedHashMap<>();

    static {
        // name (its set's own: "Keeper of the <set>"), pitch of its sounds, its three phases' element pools, colours, attack weights (0 bans one)
        add("toxic", "Keeper of the Toxic Caves", 1.0f, p(NATURE, FIRE, NATURE), c(0x7CFF3A, 0xE8F04A, 0x3BE8A0), 0xD8FFB0,
                w(LASER_BREATH, 2.0f, SHOOT_CATALYTIC_BOLT, 1.5f, CATALYTIC_STRIKE, 0.4f, HEAD_COMBO, 0.5f));
        add("frozen", "Keeper of the Frozen Prison", 0.85f, p(AQUA, NATURE, AQUA), c(0x9FD8FF, 0xD8F2FF, 0x4A8CFF), 0xF0FAFF,
                w(TAIL_STOMP, 2.2f, HEAD_SLAM, 1.6f, MAGMA_STOMP, 0f, BASIC_RANGED, 0.5f));
        add("tomb", "Keeper of the Cursed Tomb", 0.9f, p(FIRE, NATURE, AQUA), c(0xFFC84A, 0xE09A3A, 0x3FD6C8), 0xFFF0B0,
                w(CATALYTIC_STRIKE, 2.0f, SHOOT_CATALYTIC_BOLT, 1.8f, LASER_BREATH, 0.5f));
        add("copper", "Keeper of the Copper Works", 1.1f, p(FIRE, AQUA, FIRE), c(0xFF8A2A, 0x7FD4FF, 0xFFB347), 0xFFE2B0,
                w(CATALYTIC_STRIKE, 3.0f, LASER_BREATH, 1.4f, HEAD_SWIPE_LEFT, 0.6f, HEAD_SWIPE_RIGHT, 0.6f));
        add("stone_labyrinth", "Keeper of the Stone Labyrinth", 0.75f, p(NATURE, FIRE, AQUA), c(0x9FCF5A, 0xE07A3A, 0x9FB8D0), 0xE8E2D0,
                w(HEAD_SLAM, 2.2f, TAIL_STOMP, 2.0f, BASIC_RANGED, 0.3f, SHOOT_CATALYTIC_BOLT, 0.3f));
        add("magnetic", "Keeper of the Magnetic Caves", 1.15f, p(AQUA, FIRE, AQUA), c(0x3B8CFF, 0xFF3B5C, 0x9A6BFF), 0xC8D8FF,
                w(LASER_BREATH, 2.2f, SHOOT_CATALYTIC_BOLT, 2.0f, HEAD_SLAM, 0.4f, TAIL_STOMP, 0.4f));
        add("archaion", "Keeper of the Ancient Keep", 0.8f, p(NATURE, AQUA, AQUA), c(0x1FE0D0, 0x2AA8FF, 0x6FF7FF), 0xB0FFF8,
                w(HEAD_SLAM, 1.8f, HEAD_COMBO, 1.6f, BASIC_RANGED, 0.4f));
        add("asterion", "Keeper of the Labyrinth of Asterion", 0.7f, p(FIRE, FIRE, NATURE), c(0xFF8A3A, 0xFFB24A, 0xD0E05A), 0xFFE6B0,
                w(HEAD_COMBO, 2.5f, HEAD_SLAM, 2.0f, BASIC_RANGED, 0f, SHOOT_CATALYTIC_BOLT, 0.3f, LASER_BREATH, 0.4f));
        add("draugr", "Keeper of the Draugr Barrow", 0.8f, p(AQUA, NATURE, AQUA), c(0xBFE8FF, 0x8AFFD0, 0xE8FBFF), 0xFFFFFF,
                w(TAIL_STOMP, 1.8f, SHOOT_CATALYTIC_BOLT, 1.6f, MAGMA_STOMP, 0f, LASER_BREATH, 0.5f));
        add("dwemer", "Keeper of the Dwemer Ruin", 1.05f, p(FIRE, AQUA, FIRE), c(0xFFC04A, 0xCFE9FF, 0xFF9A2A), 0xFFF0C8,
                w(MAGMA_STOMP, 2.5f, LASER_BREATH, 1.6f, HEAD_SWIPE_LEFT, 0.5f, HEAD_SWIPE_RIGHT, 0.5f));
        add("sanctum", "Keeper of the Soul Sanctum", 1.25f, p(NATURE, AQUA, FIRE), c(0x49F0FF, 0x7FB8FF, 0x3BE0E0), 0xD0FFFF,
                w(SHOOT_CATALYTIC_BOLT, 2.2f, BASIC_RANGED, 1.8f, MAGMA_STOMP, 0f, HEAD_SLAM, 0.5f));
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

    private static void add(String id, String name, float pitch, ShieldElement[] pools, int[] colors, int lunar, Map<AttackType, Float> weights) {
        ALL.put(id, new GuardianProfile(id, name, pitch, pools, colors, lunar, weights));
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
