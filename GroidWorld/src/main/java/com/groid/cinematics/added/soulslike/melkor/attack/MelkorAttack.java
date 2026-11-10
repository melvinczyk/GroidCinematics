package com.groid.cinematics.added.soulslike.melkor.attack;

import com.groid.cinematics.added.soulslike.melkor.attack.AttackRange;
import com.groid.cinematics.added.soulslike.melkor.attack.DamageWindow;
import com.groid.cinematics.added.soulslike.melkor.attack.SoundCue;
import com.groid.cinematics.added.soulslike.melkor.attack.TimedAction;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

public final class MelkorAttack {
    private final String id;
    private final String clip;
    private final double lengthSeconds;
    private final Set<AttackRange> ranges;
    private final Set<Integer> phases;
    private final double weight;
    private final double cooldownSeconds;
    private final List<DamageWindow> damageWindows;
    private final List<SoundCue> soundCues;
    private final List<TimedAction> timedActions;
    private final String triggerSound;
    private final List<FollowUp> followUps;
    private final boolean spinningTexture;
    private final String recoveryClip;
    private final int recoveryBlendTicks;
    private final boolean alwaysRecovers;
    private final double recoveryHoldSeconds;
    private final double[] rotationWindow;
    private final int blendTicks;
    private final double chaseUntilSeconds;
    private final double chaseSpeed;

    private MelkorAttack(Builder b) {
        this.id = b.id;
        this.clip = b.clip == null ? b.id : b.clip;
        this.lengthSeconds = b.lengthSeconds;
        this.ranges = b.ranges.isEmpty() ? EnumSet.allOf(AttackRange.class) : EnumSet.copyOf(b.ranges);
        this.phases = b.phases.isEmpty() ? Set.of(Integer.valueOf(1), Integer.valueOf(2)) : Set.copyOf(b.phases);
        this.weight = b.weight;
        this.cooldownSeconds = b.cooldownSeconds;
        this.damageWindows = List.copyOf(b.damageWindows);
        this.soundCues = List.copyOf(b.soundCues);
        this.timedActions = List.copyOf(b.timedActions);
        this.triggerSound = b.triggerSound;
        this.followUps = List.copyOf(b.followUps);
        this.spinningTexture = b.spinningTexture;
        this.recoveryClip = b.recoveryClip;
        this.recoveryBlendTicks = b.recoveryBlendTicks;
        this.alwaysRecovers = b.alwaysRecovers;
        this.recoveryHoldSeconds = b.recoveryHoldSeconds;
        this.rotationWindow = b.rotationWindow;
        this.blendTicks = b.blendTicks;
        this.chaseUntilSeconds = b.chaseUntilSeconds;
        this.chaseSpeed = b.chaseSpeed;
    }

    public String id() {
        return this.id;
    }

    public String clip() {
        return this.clip;
    }

    public double lengthSeconds() {
        return this.lengthSeconds;
    }

    public Set<AttackRange> ranges() {
        return Collections.unmodifiableSet(this.ranges);
    }

    public Set<Integer> phases() {
        return this.phases;
    }

    public double weight() {
        return this.weight;
    }

    public double cooldownSeconds() {
        return this.cooldownSeconds * 0.7;
    }

    public List<DamageWindow> damageWindows() {
        return this.damageWindows;
    }

    public List<SoundCue> soundCues() {
        return this.soundCues;
    }

    public List<TimedAction> timedActions() {
        return this.timedActions;
    }

    @Nullable
    public String triggerSound() {
        return this.triggerSound;
    }

    @Nullable
    public List<FollowUp> followUps() {
        return this.followUps;
    }

    public boolean spinningTexture() {
        return this.spinningTexture;
    }

    @Nullable
    public String recoveryClip() {
        return this.recoveryClip;
    }

    public int recoveryBlendTicks() {
        return this.recoveryBlendTicks;
    }

    public boolean alwaysRecovers() {
        return this.alwaysRecovers;
    }

    public double recoveryHoldSeconds() {
        return this.recoveryHoldSeconds;
    }

    public double[] rotationWindow() {
        return this.rotationWindow;
    }

    public int blendTicks() {
        return this.blendTicks;
    }

    public double chaseUntilSeconds() {
        return this.chaseUntilSeconds;
    }

    public double chaseSpeed() {
        return this.chaseSpeed;
    }

    public boolean appliesTo(int phase, AttackRange range) {
        return this.phases.contains(phase) && this.ranges.contains(range);
    }

    public static Builder builder(String id) {
        return new Builder(id);
    }

    public static final class Builder {
        private final String id;
        private String clip;
        private double lengthSeconds;
        private final Set<AttackRange> ranges = EnumSet.noneOf(AttackRange.class);
        private final Set<Integer> phases = new HashSet<Integer>();
        private double weight = 1.0;
        private double cooldownSeconds = 0.0;
        private final List<DamageWindow> damageWindows = new ArrayList<DamageWindow>();
        private final List<SoundCue> soundCues = new ArrayList<SoundCue>();
        private final List<TimedAction> timedActions = new ArrayList<TimedAction>();
        private String triggerSound;
        private final List<FollowUp> followUps = new ArrayList<FollowUp>();
        private boolean spinningTexture;
        private String recoveryClip;
        private int recoveryBlendTicks = -1;
        private boolean alwaysRecovers;
        private double recoveryHoldSeconds;
        private double[] rotationWindow = new double[]{0.0, Double.MAX_VALUE};
        private int blendTicks = -1;
        private double chaseUntilSeconds;
        private double chaseSpeed = 0.8;

        private Builder(String id) {
            this.id = id;
        }

        public Builder animation(String clipName, double seconds) {
            this.clip = clipName;
            this.lengthSeconds = seconds;
            return this;
        }

        public Builder ranges(AttackRange ... values) {
            this.ranges.addAll(Arrays.asList(values));
            return this;
        }

        public Builder phases(Integer ... values) {
            this.phases.addAll(Arrays.asList(values));
            return this;
        }

        public Builder weight(double value) {
            this.weight = value;
            return this;
        }

        public Builder cooldown(double seconds) {
            this.cooldownSeconds = seconds;
            return this;
        }

        public Builder damage(DamageWindow ... windows) {
            this.damageWindows.addAll(Arrays.asList(windows));
            return this;
        }

        public Builder sounds(SoundCue ... cues) {
            this.soundCues.addAll(Arrays.asList(cues));
            return this;
        }

        public Builder actions(TimedAction ... actions) {
            this.timedActions.addAll(Arrays.asList(actions));
            return this;
        }

        public Builder triggerSound(String soundId) {
            this.triggerSound = soundId;
            return this;
        }

        public Builder followUp(FollowUp followUp) {
            this.followUps.add(followUp);
            return this;
        }

        public Builder spinningTexture() {
            this.spinningTexture = true;
            return this;
        }

        public Builder recovery(String clipName) {
            this.recoveryClip = clipName;
            return this;
        }

        public Builder recoveryHold(double seconds) {
            this.recoveryHoldSeconds = seconds;
            return this;
        }

        public Builder alwaysRecover() {
            this.alwaysRecovers = true;
            return this;
        }

        public Builder recoveryBlend(int ticks) {
            this.recoveryBlendTicks = ticks;
            return this;
        }

        public Builder rotationWindow(double fromSeconds, double toSeconds) {
            this.rotationWindow = new double[]{fromSeconds, toSeconds};
            return this;
        }

        public Builder rotationUntil(double toSeconds) {
            return this.rotationWindow(0.0, toSeconds);
        }

        public Builder lockFacing() {
            this.rotationWindow = new double[]{0.0, 0.0};
            return this;
        }

        public Builder blend(int ticks) {
            this.blendTicks = ticks;
            return this;
        }

        public Builder chaseUntil(double seconds) {
            this.chaseUntilSeconds = seconds;
            return this;
        }

        public MelkorAttack build() {
            return new MelkorAttack(this);
        }
    }

    public record FollowUp(double atSeconds, double chance, double minDistance, double maxDistance, String nextId) {
        public static FollowUp chance(double atSeconds, double chance, String nextId) {
            return new FollowUp(atSeconds, chance, 0.0, 0.0, nextId);
        }

        public static FollowUp always(double atSeconds, String nextId) {
            return new FollowUp(atSeconds, 1.0, 0.0, 0.0, nextId);
        }

        public static FollowUp withinDistance(double atSeconds, double min, double max, String nextId) {
            return new FollowUp(atSeconds, 1.0, min, max, nextId);
        }

        public boolean distanceMatches(double distance) {
            if (this.maxDistance <= 0.0) {
                return true;
            }
            return distance >= this.minDistance && distance <= this.maxDistance;
        }
    }
}

