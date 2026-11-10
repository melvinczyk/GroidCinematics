package com.groid.cinematics.added.soulslike.nightlord.attack;

import com.groid.cinematics.added.soulslike.nightlord.attack.AttackTuning;
import com.groid.cinematics.added.soulslike.nightlord.attack.DamageWindow;
import com.groid.cinematics.added.soulslike.nightlord.attack.SoundCue;
import com.groid.cinematics.added.soulslike.nightlord.attack.TimedAction;
import com.groid.cinematics.added.soulslike.nightlord.entity.AttackRange;
import com.groid.cinematics.added.soulslike.nightlord.entity.Moveset;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public final class Attack {
    public static final double DEFAULT_COOLDOWN_SECONDS = 12.0;
    private final String id;
    private final String animationName;
    private final double animationLength;
    private final Set<Moveset> movesets;
    private final Set<Integer> phases;
    private final Set<AttackRange> ranges;
    private final double weight;
    private final List<DamageWindow> damageWindows;
    private final String triggerSound;
    private final List<SoundCue> soundCues;
    private final List<TimedAction> timedActions;
    private final boolean hitParticle;
    private final double cooldownSeconds;
    private final double lastEventTime;
    private final boolean trimTail;
    private final int blendTicks;
    private final double chaseUntilSeconds;
    private final double chaseSpeed;
    private final double extraTailSeconds;
    private final boolean lockFacing;
    private final int endsRotated;
    private final int textureSet;
    private final double healthBelow;
    private final int lightningBone;
    private final double textureSetFrom;
    private final double textureSetUntil;
    private final String teleportOutAnimation;
    private final double teleportOutLength;
    private final double teleportVisualAt;
    private final double[] rotationWindow;
    private final double rotationLead;
    private final boolean rotationPitch;

    private Attack(Builder b) {
        this.id = b.id;
        this.animationName = b.animationName;
        this.animationLength = b.animationLength;
        this.movesets = EnumSet.copyOf(b.movesets);
        this.phases = Set.copyOf(b.phases);
        this.ranges = EnumSet.copyOf(b.ranges);
        this.weight = b.weight;
        this.damageWindows = List.copyOf(b.damageWindows);
        this.triggerSound = b.triggerSound;
        this.soundCues = List.copyOf(b.soundCues);
        this.timedActions = List.copyOf(b.timedActions);
        this.hitParticle = b.hitParticle;
        this.cooldownSeconds = b.cooldownSeconds;
        double last = 0.0;
        for (DamageWindow w : this.damageWindows) {
            last = Math.max(last, w.endSeconds());
        }
        for (SoundCue c : this.soundCues) {
            last = Math.max(last, c.atSeconds());
        }
        for (TimedAction a : this.timedActions) {
            last = Math.max(last, a.atSeconds());
        }
        this.lastEventTime = last;
        this.trimTail = b.trimTail;
        this.blendTicks = b.blendTicks;
        this.chaseUntilSeconds = b.chaseUntilSeconds;
        this.chaseSpeed = b.chaseSpeed;
        this.extraTailSeconds = b.extraTailSeconds;
        this.lockFacing = b.lockFacing;
        this.endsRotated = b.endsRotated;
        this.textureSet = b.textureSet;
        this.healthBelow = b.healthBelow;
        this.lightningBone = b.lightningBone;
        this.textureSetFrom = b.textureSetFrom;
        this.textureSetUntil = b.textureSetUntil;
        this.teleportOutAnimation = b.teleportOutAnimation;
        this.teleportOutLength = b.teleportOutLength;
        this.teleportVisualAt = b.teleportVisualAt;
        this.rotationWindow = b.rotationWindow;
        this.rotationLead = b.rotationLead;
        this.rotationPitch = b.rotationPitch;
    }

    public String id() {
        return this.id;
    }

    public String animationName() {
        return this.animationName;
    }

    public double animationLength() {
        return AttackTuning.get(this.id, "length", this.animationLength);
    }

    public Set<Moveset> movesets() {
        return this.movesets;
    }

    public Set<Integer> phases() {
        return this.phases;
    }

    public Set<AttackRange> ranges() {
        return this.ranges;
    }

    public double weight() {
        return AttackTuning.get(this.id, "weight", this.weight);
    }

    public List<DamageWindow> damageWindows() {
        double shift = AttackTuning.get(this.id, "damageShift", 0.0);
        double dmg = AttackTuning.get(this.id, "damage", -1.0);
        double reach = AttackTuning.get(this.id, "reach", -1.0);
        if (shift == 0.0 && dmg < 0.0 && reach < 0.0) {
            return this.damageWindows;
        }
        ArrayList<DamageWindow> out = new ArrayList<DamageWindow>(this.damageWindows.size());
        for (DamageWindow w : this.damageWindows) {
            out.add(new DamageWindow(w.startSeconds() + shift, w.endSeconds() + shift, dmg >= 0.0 ? dmg : w.damage(), reach >= 0.0 ? reach : w.reach(), w.phase()));
        }
        return out;
    }

    public String triggerSound() {
        return this.triggerSound;
    }

    public List<SoundCue> soundCues() {
        return this.soundCues;
    }

    public List<TimedAction> timedActions() {
        return this.timedActions;
    }

    public boolean hitParticle() {
        return this.hitParticle;
    }

    public double cooldownSeconds() {
        return AttackTuning.get(this.id, "cooldown", this.cooldownSeconds * 0.7);
    }

    public double lastEventTime() {
        return this.lastEventTime;
    }

    public boolean trimTail() {
        return this.trimTail;
    }

    public int blendTicks() {
        return AttackTuning.getInt(this.id, "blend", this.blendTicks);
    }

    public double chaseUntilSeconds() {
        return AttackTuning.get(this.id, "chaseUntil", this.chaseUntilSeconds);
    }

    public double chaseSpeed() {
        return AttackTuning.get(this.id, "chaseSpeed", this.chaseSpeed);
    }

    public double extraTailSeconds() {
        return AttackTuning.get(this.id, "tail", this.extraTailSeconds);
    }

    public boolean lockFacing() {
        return this.lockFacing;
    }

    public double[] rotationWindow() {
        return this.rotationWindow;
    }

    public String teleportOutAnimation() {
        return this.teleportOutAnimation;
    }

    public boolean hasTeleportOut() {
        return this.teleportOutAnimation != null;
    }

    public double teleportOutLength() {
        return this.teleportOutLength;
    }

    public double teleportVisualAt() {
        return this.teleportVisualAt;
    }

    public double rotationLead() {
        return AttackTuning.get(this.id, "rotationLead", this.rotationLead);
    }

    public boolean rotationPitch() {
        return this.rotationPitch;
    }

    public int endsRotated() {
        return this.endsRotated;
    }

    public boolean requiresRecovery() {
        return this.endsRotated != 0;
    }

    public int textureSet() {
        return this.textureSet;
    }

    public int lightningBone() {
        return this.lightningBone;
    }

    public double textureSetFrom() {
        return this.textureSetFrom;
    }

    public double textureSetUntil() {
        return this.textureSetUntil;
    }

    public double healthBelow() {
        return this.healthBelow;
    }

    public boolean appliesTo(Moveset moveset, int phase, AttackRange range, double healthFraction) {
        return this.movesets.contains(moveset) && this.phases.contains(phase) && this.ranges.contains(range) && healthFraction < this.healthBelow;
    }

    public static Builder builder(String id) {
        return new Builder(id);
    }

    public static final class Builder {
        private final String id;
        private String animationName;
        private double animationLength = 1.0;
        private Set<Moveset> movesets = EnumSet.allOf(Moveset.class);
        private Set<Integer> phases = Set.of(Integer.valueOf(1), Integer.valueOf(2));
        private Set<AttackRange> ranges = EnumSet.of(AttackRange.CLOSE);
        private double weight = 1.0;
        private List<DamageWindow> damageWindows = List.of();
        private String triggerSound;
        private List<SoundCue> soundCues = List.of();
        private List<TimedAction> timedActions = List.of();
        private boolean hitParticle = true;
        private double cooldownSeconds = 12.0;
        private boolean trimTail = true;
        private int blendTicks = -1;
        private double chaseUntilSeconds = 0.0;
        private double chaseSpeed = 0.22;
        private double extraTailSeconds = 0.0;
        private boolean lockFacing = false;
        private int endsRotated = 0;
        private int textureSet = 0;
        private double healthBelow = Double.MAX_VALUE;
        private int lightningBone = 0;
        private double textureSetFrom = 0.0;
        private double textureSetUntil = Double.MAX_VALUE;
        private String teleportOutAnimation;
        private double teleportOutLength;
        private double teleportVisualAt;
        private double[] rotationWindow = new double[]{0.0, Double.MAX_VALUE};
        private double rotationLead = 5.0;
        private boolean rotationPitch = false;

        private Builder(String id) {
            this.id = id;
            this.animationName = id;
        }

        public Builder animation(String animationName, double lengthSeconds) {
            this.animationName = animationName;
            this.animationLength = lengthSeconds;
            return this;
        }

        public Builder movesets(Moveset ... movesets) {
            this.movesets = EnumSet.copyOf(List.of(movesets));
            return this;
        }

        public Builder phases(Integer ... phases) {
            this.phases = Set.of(phases);
            return this;
        }

        public Builder ranges(AttackRange ... ranges) {
            this.ranges = EnumSet.copyOf(List.of(ranges));
            return this;
        }

        public Builder weight(double weight) {
            this.weight = weight;
            return this;
        }

        public Builder damageWindow(double startSeconds, double endSeconds, double damage, double reach) {
            this.damageWindows = List.of(new DamageWindow(startSeconds, endSeconds, damage, reach));
            return this;
        }

        public Builder damageWindows(DamageWindow ... windows) {
            this.damageWindows = List.of(windows);
            return this;
        }

        public Builder triggerSound(String soundId) {
            this.triggerSound = soundId;
            return this;
        }

        public Builder soundCues(SoundCue ... cues) {
            this.soundCues = List.of(cues);
            return this;
        }

        public Builder timedActions(TimedAction ... actions) {
            this.timedActions = List.of(actions);
            return this;
        }

        public Builder tail(double seconds) {
            this.extraTailSeconds = seconds;
            this.trimTail = false;
            return this;
        }

        public Builder endsRotated(int degrees) {
            this.endsRotated = degrees;
            return this;
        }

        public Builder teleportOut(String clip, double lengthSeconds, double visualAt) {
            this.teleportOutAnimation = clip;
            this.teleportOutLength = lengthSeconds;
            this.teleportVisualAt = visualAt;
            return this;
        }

        public Builder rotationWindow(double fromSeconds, double toSeconds) {
            this.rotationWindow = new double[]{fromSeconds, toSeconds};
            return this;
        }

        public Builder rotationUntil(double toSeconds) {
            return this.rotationWindow(0.0, toSeconds);
        }

        public Builder rotationBeam() {
            this.rotationLead = 45.0;
            this.rotationPitch = true;
            return this;
        }

        public Builder lockFacing() {
            this.lockFacing = true;
            this.rotationWindow = new double[]{0.0, 0.0};
            return this;
        }

        public Builder chaseTarget(double untilSeconds) {
            this.chaseUntilSeconds = untilSeconds;
            return this;
        }

        public Builder chaseTarget(double untilSeconds, double blocksPerTick) {
            this.chaseUntilSeconds = untilSeconds;
            this.chaseSpeed = blocksPerTick;
            return this;
        }

        public Builder blend(int ticks) {
            this.blendTicks = ticks;
            return this;
        }

        public Builder keepFullLength() {
            this.trimTail = false;
            return this;
        }

        public Builder cooldown(double seconds) {
            this.cooldownSeconds = seconds;
            return this;
        }

        public Builder healthBelow(double fraction) {
            this.healthBelow = fraction;
            return this;
        }

        public Builder lightningBone(int bone) {
            this.lightningBone = bone;
            return this;
        }

        public Builder textureSet(int set) {
            this.textureSet = set;
            return this;
        }

        public Builder textureSet(int set, double untilSeconds) {
            return this.textureSet(set, 0.0, untilSeconds);
        }

        public Builder textureSet(int set, double fromSeconds, double untilSeconds) {
            this.textureSet = set;
            this.textureSetFrom = fromSeconds;
            this.textureSetUntil = untilSeconds;
            return this;
        }

        public Builder noHitParticle() {
            this.hitParticle = false;
            return this;
        }

        public Attack build() {
            return new Attack(this);
        }
    }
}

