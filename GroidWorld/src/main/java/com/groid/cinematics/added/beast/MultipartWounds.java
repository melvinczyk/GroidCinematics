package com.groid.cinematics.added.beast;

import java.util.List;
import java.util.UUID;
import java.util.function.IntFunction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: part breaks for a beast whose hit boxes are not {@link BeastParts} zones (the Kraken's Anthology multipart boxes, King Gumborah's own boxes):
 * every blow that lands on a box counts to it as wound points; a box that takes its share of the beast's health breaks once, drops its part to
 * whoever hurt the beast last (the part carries the model's bones as its icon) and mends after {@link #MEND} ticks. Wounds fade when a box is left
 * alone. A hurt box bleeds, a broken one gushes, and each broken box slows the beast and takes a share off its blows ({@link #tick}, {@link #blowCut}):
 * the light Hunt's weakening for beasts without {@link BeastParts} zones (docs/beasts/HUNT.md section 5).
 */
public final class MultipartWounds implements WoundBoxes {
    public static final int MEND = 1200, CALM = 200;

    private final Mob mob;
    private final String[] names;
    private final String[][] bones;
    private final float[] pool;   // the share of the beast's health a box takes before it breaks (0: never)
    private final float[] wound;
    private final int[] brokenUntil, lastHit;
    private IntFunction<Vec3> where;
    private static final UUID SLOW = UUID.fromString("6b1c1e1a-6f0e-4d2b-9d7d-2b7c4c1a7e11");
    private boolean slowed, clientBlood;

    public MultipartWounds(Mob mob, String[] names, String[][] bones, float[] pool) {
        this.mob = mob;
        this.names = names;
        this.bones = bones;
        this.pool = pool;
        this.wound = new float[names.length];
        this.brokenUntil = new int[names.length];
        this.lastHit = new int[names.length];
    }

    /** Where box {@code i} is in the world (for its blood); the beast's middle where unset or null. */
    public MultipartWounds at(IntFunction<Vec3> where) {
        this.where = where;
        return this;
    }

    /** The blood is drawn by the client on the posed model (a beast whose boxes do not follow its pose, King Gumborah): no server blood or gush. */
    public MultipartWounds clientBlood() {
        this.clientBlood = true;
        return this;
    }

    /** The multiplier on this beast's blows: every broken box takes 8% off, never past 35% off in all. */
    public float blowCut() {
        int n = 0;
        for (int i = 0; i < this.names.length; i++) if (broken(i)) n++;
        return Math.max(0.65F, (float) Math.pow(0.92, n));
    }

    /** 0 fresh, 1 hurt, 2 wounded, 3 broken. */
    public int state(int i) {
        if (this.pool[i] <= 0) return 0;
        if (broken(i)) return 3;
        float f = this.wound[i] / (this.pool[i] * this.mob.getMaxHealth());
        return f >= 0.6F ? 2 : f >= 0.25F ? 1 : 0;
    }

    private Vec3 spot(int i) {
        Vec3 v = this.where == null ? null : this.where.apply(i);
        return v != null ? v : this.mob.position().add(0, this.mob.getBbHeight() * 0.5, 0);
    }

    /** Server, each tick: blood from every hurt box (as {@link BeastBreaks#bleed}) and the slowing a broken box costs. */
    public void tick() {
        if (this.mob.level().isClientSide() || !(this.mob.level() instanceof ServerLevel level)) return;
        int now = this.mob.tickCount, broken = 0;
        for (int i = 0; i < this.names.length; i++) {
            int st = state(i);
            if (st == 3) broken++;
            if (this.clientBlood || st <= 0 || (now + i * 3) % (st == 1 ? 14 : st == 2 ? 5 : 2) != 0) continue;
            com.groid.cinematics.vfx.Vfx.at(level, st >= 3 ? "beast/bleed_heavy" : "beast/bleed", spot(i)).send();
        }
        sync();
        boolean want = broken > 0;
        if (want || this.slowed) {
            for (Attribute at : new Attribute[] {Attributes.MOVEMENT_SPEED, Attributes.FLYING_SPEED}) {
                AttributeInstance a = this.mob.getAttribute(at);
                if (a == null) continue;
                AttributeModifier cur = a.getModifier(SLOW);
                double v = -Math.min(0.35, broken * 0.05);
                if (want && (cur == null || cur.getAmount() != v)) {
                    if (cur != null) a.removeModifier(SLOW);
                    a.addTransientModifier(new AttributeModifier(SLOW, "groid break", v, AttributeModifier.Operation.MULTIPLY_TOTAL));
                } else if (!want && cur != null) a.removeModifier(SLOW);
            }
            this.slowed = want;
        }
    }

    /** The model bones box {@code i} covers. */
    @Override
    public List<String> bones(int i) {
        return List.of(this.bones[i]);
    }

    private byte[] sent;

    /** Server: tell the clients which boxes are hurt, wounded or broken (the Hunt's part states, for the wound skin). */
    private void sync() {
        byte[] now = new byte[this.names.length];
        boolean any = false;
        for (int i = 0; i < now.length; i++) {
            now[i] = (byte) state(i);
            any |= now[i] > 0;
        }
        boolean same = this.sent != null ? java.util.Arrays.equals(this.sent, now) : !any;
        if (same && !(any && this.mob.tickCount % 100 == 0)) return;
        this.sent = now;
        com.groid.cinematics.core.net.CineNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.TRACKING_ENTITY.with(() -> this.mob),
                new com.groid.cinematics.core.net.CineNetwork.HuntSync(this.mob.getId(), 0, 0, now, 0));
    }

    @Override
    public int size() {
        return this.names.length;
    }

    public String name(int i) {
        return this.names[i];
    }

    public boolean broken(int i) {
        return this.mob.tickCount < this.brokenUntil[i];
    }

    /** Server: a blow of {@code dealt} health landed on box {@code i}. Returns true if it broke the box. */
    public boolean hit(int i, float dealt) {
        if (i < 0 || i >= this.names.length || dealt <= 0 || this.mob.level().isClientSide() || this.pool[i] <= 0 || this.broken(i)) return false;
        int now = this.mob.tickCount;
        if (now - this.lastHit[i] > CALM) this.wound[i] = Math.max(0, this.wound[i] - (now - this.lastHit[i] - CALM) * 0.002F * this.pool[i] * this.mob.getMaxHealth());
        this.lastHit[i] = now;
        this.wound[i] += dealt;
        if (this.wound[i] < this.pool[i] * this.mob.getMaxHealth()) return false;
        this.wound[i] = 0;
        this.brokenUntil[i] = now + MEND;
        if (this.mob.level() instanceof ServerLevel level) {
            if (!this.clientBlood) BeastBreaks.gush(level, spot(i));
        }
        BeastLoot.partBroken(this.mob, new BeastParts.Spec(this.names[i], BeastParts.Zone.NORMAL, 0, List.of(this.bones[i])), this.mob.getLastHurtByMob());
        return true;
    }
}
