package com.groid.cinematics.added.antarchy.entity.royal;

import com.groid.cinematics.added.antarchy.entity.royal.attack.RoyalAttackLane;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.joml.Vector3f;

/**
 * GROID: the Hunt's wounds for the King and the Queen (docs/beasts/ANTARCHY.md, "King and Queen: wounds"). They keep their own multipart boxes (body, three
 * heads, two wings: {@link RoyalBossMultipartLayout}), so this reports into the same idea as {@code added/beast/Hunt} without its engine: every blow that
 * lands on a box is counted to that box as wound points; a box moves fresh, hurt, wounded, broken as they fill, and bleeds. A broken head cannot fire or bite
 * for a while (its attack lane is locked); a broken wing grounds a flier and slows the beast; either leaves the boss reeling and open. Broken parts mend
 * after {@link #MEND} ticks, wounds fade when a part is left alone. Server only: the blood is server particles, nothing is synced.
 */
public final class RoyalWounds implements com.groid.cinematics.added.beast.WoundBoxes {
    public static final int BODY = 0, LEFT_HEAD = 1, CENTER_HEAD = 2, RIGHT_HEAD = 3, LEFT_WING = 4, RIGHT_WING = 5, N = 6;
    public static final String[] NAMES = {"body", "left_head", "center_head", "right_head", "left_wing", "right_wing"};
    /** Share of the boss's health each box can take before it breaks (the body never breaks: it only bleeds). */
    private static final float[] POOL = {0.30F, 0.06F, 0.07F, 0.06F, 0.07F, 0.07F};
    public static final int MEND = 800, CALM = 120;
    private static final java.util.UUID SLOW = java.util.UUID.fromString("b3c5d1aa-4e0e-4f7a-8d11-6a1c0f4e7e02");

    private final RoyalBossEntity boss;
    private final float[] wound = new float[N];
    private final int[] brokenLeft = new int[N];
    private final int[] lastHit = new int[N];
    private boolean slowed;

    RoyalWounds(RoyalBossEntity boss) {
        this.boss = boss;
        java.util.Arrays.fill(lastHit, -9999);
    }

    @Override
    public int size() {
        return N;
    }

    @Override
    public java.util.List<String> bones(int i) {
        return java.util.List.of(BONES[i]);
    }

    private byte[] sent;

    /** Server: tell the clients each box's state (the Hunt's part states), for the wound skin. */
    private void sync() {
        byte[] now = new byte[N];
        boolean any = false;
        for (int i = 0; i < N; i++) {
            now[i] = (byte) state(i);
            any |= now[i] > 0;
        }
        boolean same = sent != null ? java.util.Arrays.equals(sent, now) : !any;
        if (same && !(any && boss.tickCount % 100 == 0)) return;
        sent = now;
        com.groid.cinematics.core.net.CineNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.TRACKING_ENTITY.with(() -> boss),
                new com.groid.cinematics.core.net.CineNetwork.HuntSync(boss.getId(), 0, 0, now, 0));
    }

    private float pool(int i) {
        return Math.max(1F, boss.getMaxHealth() * POOL[i]);
    }

    /** 0 fresh, 1 hurt, 2 wounded, 3 broken. */
    public int state(int i) {
        if (brokenLeft[i] > 0) return 3;
        float f = wound[i] / pool(i);
        return f >= 0.6F ? 2 : f >= 0.25F ? 1 : 0;
    }

    public boolean wingBroken() {
        return brokenLeft[LEFT_WING] > 0 || brokenLeft[RIGHT_WING] > 0;
    }

    public boolean headBroken(int part) {
        return brokenLeft[part] > 0;
    }

    /** A blow of {@code dealt} health lands on box {@code part} (server). */
    public void hit(int part, float dealt) {
        if (part < 0 || part >= N || dealt <= 0 || boss.level().isClientSide) return;
        lastHit[part] = boss.tickCount;
        if (brokenLeft[part] > 0) return;
        int before = state(part);
        wound[part] += dealt;
        if (part != BODY && wound[part] >= pool(part)) {
            brokenLeft[part] = MEND;
            wound[part] = pool(part);
            broke(part);
        } else if (state(part) > before && boss.level() instanceof ServerLevel level) {
            burst(level, part, 6 + 6 * state(part));
        }
    }

    private void broke(int part) {
        if (!(boss.level() instanceof ServerLevel level)) return;
        burst(level, part, 50);
        level.playSound(null, boss.getX(), boss.getY(), boss.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.4F, 0.6F);
        level.playSound(null, boss.getX(), boss.getY(), boss.getZ(), SoundEvents.IRON_GOLEM_DEATH, SoundSource.HOSTILE, 1.6F, 0.5F);
        if (part >= LEFT_HEAD && part <= RIGHT_HEAD) {
            RoyalAttackLane lane = part == LEFT_HEAD ? RoyalAttackLane.LEFT_HEAD : part == CENTER_HEAD ? RoyalAttackLane.CENTER_HEAD : RoyalAttackLane.RIGHT_HEAD;
            boss.attackScheduler.cancel(lane);
            boss.attackScheduler.lock(lane, MEND);
        } else if (part >= LEFT_WING) {
            if (boss.isRoyalFlying()) boss.setRoyalFlying(false);      // a flier comes down
        }
        boss.groid$expose(50);
        boss.triggerAnim("brain_action", "flinch_heavy");
        // the part drops to whoever broke it (its box is one of the six; the model's own bones are its icon)
        net.minecraft.world.entity.LivingEntity by = boss.getLastHurtByMob();
        com.groid.cinematics.added.beast.BeastLoot.partBroken(boss, new com.groid.cinematics.added.beast.BeastParts.Spec(NAMES[part],
                com.groid.cinematics.added.beast.BeastParts.Zone.NORMAL, 0, java.util.List.of(BONES[part])), by);
    }

    /** The model's bones each box covers, for the dropped part's icon. */
    private static final String[][] BONES = {{"Torso"}, {"L_neck", "L_neck2", "L_neck3", "L_head", "L_jaw"}, {"neck", "neck3", "neck4", "head", "jaw"},
            {"R_neck", "R_neck2", "R_neck3", "R_head", "R_jaw"}, {"L_wing", "L_wing2", "L_wing3", "L_wing4", "L_wing5", "L_wing6"},
            {"R_wing", "R_wing2", "R_wing3", "R_wing4", "R_wing5", "R_wing6"}};

    private static String label(int part) {
        return switch (part) {
            case LEFT_HEAD -> "Left head";
            case CENTER_HEAD -> "Crown head";
            case RIGHT_HEAD -> "Right head";
            case LEFT_WING -> "Left wing";
            case RIGHT_WING -> "Right wing";
            default -> "Body";
        };
    }

    /** Once a tick on the server. */
    void tick() {
        if (boss.level().isClientSide) return;
        int t = boss.tickCount;
        for (int i = 0; i < N; i++) {
            if (brokenLeft[i] > 0) {
                if (--brokenLeft[i] == 0) wound[i] = pool(i) * 0.35F;      // mended, but not whole
            } else if (wound[i] > 0 && t - lastHit[i] > CALM) {
                wound[i] = Math.max(0, wound[i] - pool(i) / 1000F);
            }
        }
        sync();
        if (t % 4 == 0 && boss.level() instanceof ServerLevel level) {
            for (int i = 0; i < N; i++) {
                int s = state(i);
                if (s > 0 && t % (s >= 3 ? 4 : s == 2 ? 8 : 16) == 0) burst(level, i, s >= 3 ? 3 : 1);
            }
        }
        boolean wantSlow = wingBroken();
        if (wantSlow != slowed) {
            slowed = wantSlow;
            for (var attr : new net.minecraft.world.entity.ai.attributes.Attribute[]{Attributes.MOVEMENT_SPEED, Attributes.FLYING_SPEED}) {
                AttributeInstance a = boss.getAttribute(attr);
                if (a == null) continue;
                a.removeModifier(SLOW);
                if (wantSlow) a.addTransientModifier(new AttributeModifier(SLOW, "broken wing", -0.35D, AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }
    }

    /** Blood (or ichor) from a box, at its own hitbox. */
    private void burst(ServerLevel level, int part, int n) {
        Entity[] parts = boss.anthology$getMultipartParts();
        double x = boss.getX(), y = boss.getY() + boss.getBbHeight() * 0.5, z = boss.getZ();
        if (parts != null && part < parts.length && parts[part] != null) {
            Entity e = parts[part];
            x = e.getX();
            y = e.getY() + e.getBbHeight() * 0.5;
            z = e.getZ();
        }
        Vector3f c = boss instanceof QueenEntity ? new Vector3f(0.5F, 0.1F, 0.8F) : new Vector3f(0.95F, 0.6F, 0.1F);
        level.sendParticles(new DustParticleOptions(c, 1.5F), x, y, z, n, 0.6, 0.6, 0.6, 0.02);
        if (n > 20) level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, n / 2, 0.8, 0.8, 0.8, 0.03);
    }

    public String describe() {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < N; i++) b.append(NAMES[i]).append('=').append(state(i)).append(String.format("(%.0f/%.0f) ", wound[i], pool(i)));
        return b.toString();
    }

    public static int index(String name) {
        for (int i = 0; i < N; i++) if (NAMES[i].equals(name)) return i;
        return -1;
    }

    void save(CompoundTag tag) {
        int[] left = brokenLeft.clone();
        tag.putIntArray("RoyalBroken", left);
        CompoundTag w = new CompoundTag();
        for (int i = 0; i < N; i++) w.putFloat(NAMES[i], wound[i]);
        tag.put("RoyalWounds", w);
    }

    void load(CompoundTag tag) {
        int[] left = tag.getIntArray("RoyalBroken");
        for (int i = 0; i < N && i < left.length; i++) brokenLeft[i] = left[i];
        CompoundTag w = tag.getCompound("RoyalWounds");
        for (int i = 0; i < N; i++) wound[i] = w.getFloat(NAMES[i]);
    }
}
