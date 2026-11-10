package com.groid.cinematics.added.soulslike.melkor.attack;

import com.groid.cinematics.added.soulslike.melkor.attack.AttackRange;
import com.groid.cinematics.added.soulslike.melkor.attack.MelkorAttack;
import com.groid.cinematics.added.soulslike.melkor.attack.MelkorAttacks;
import com.groid.cinematics.added.soulslike.melkor.config.MelkorConfig;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

public final class MelkorCombatEvaluator {
    private static final double COMBO_BREAK_CHANCE = 0.33;
    private final MelkorEntity boss;
    private int comboMeter;
    @Nullable
    private String previousAttackId;
    private final Map<String, Integer> cooldowns = new HashMap<String, Integer>();
    private static final int SKIP_TIMER_AT_FIGHT_START = 460;
    private int timeSkipTimer = 460;
    private static final int SKIP_COOLDOWN_MIN = 300;
    private static final int SKIP_COOLDOWN_MAX = 400;
    private boolean forcedJumpSkip;

    public MelkorCombatEvaluator(MelkorEntity boss) {
        this.boss = boss;
    }

    public void tick() {
        this.cooldowns.replaceAll((id, ticks) -> ticks - 1);
        this.cooldowns.values().removeIf(ticks -> ticks <= 0);
        if (this.timeSkipTimer > 0) {
            --this.timeSkipTimer;
        }
    }

    public boolean isTimeSkipDue() {
        return this.timeSkipTimer <= 0;
    }

    @Nullable
    public MelkorAttack takeTimeSkip(RandomSource random, @Nullable LivingEntity target) {
        if (this.forcedJumpSkip) {
            this.forcedJumpSkip = false;
            this.timeSkipTimer = 300 + random.nextInt(101);
            return MelkorAttacks.byId("timeskip_jump");
        }
        if (target == null) {
            return null;
        }
        this.timeSkipTimer = 300 + random.nextInt(101);
        double distance = this.boss.distanceTo((Entity)target);
        ArrayList<String> pool = new ArrayList<String>();
        pool.add("timeskip_gael");
        pool.add("timeskip_heavy");
        if (distance >= 5.0 && distance <= 50.0) {
            pool.add("timeskip_light");
            pool.add("timeskip_jump");
            pool.add("timeskip_jump");
        }
        return MelkorAttacks.byId((String)pool.get(random.nextInt(pool.size())));
    }

    public int timeSkipTimer() {
        return this.timeSkipTimer;
    }

    public void setTimeSkipTimer(int ticks) {
        this.timeSkipTimer = ticks;
    }

    public void forceJumpTimeSkip() {
        this.forcedJumpSkip = true;
        this.timeSkipTimer = 0;
    }

    public void resetCombo() {
        this.comboMeter = 0;
    }

    public void resetForNewFight() {
        this.comboMeter = 0;
        this.forcedJumpSkip = false;
        this.previousAttackId = null;
        this.cooldowns.clear();
        this.timeSkipTimer = 460;
    }

    public int comboMeter() {
        return this.comboMeter;
    }

    public boolean continueCombo(RandomSource random) {
        if (random.nextDouble() < 0.15) {
            this.comboMeter = 0x7FFFFFFE;
        }
        ++this.comboMeter;
        return this.comboMeter < (Integer)MelkorConfig.ATTACKS_PER_COMBO.get() + 1;
    }

    @Nullable
    public MelkorAttack pick(RandomSource random, @Nullable LivingEntity target) {
        if (target == null) {
            return null;
        }
        double distance = this.boss.distanceTo((Entity)target);
        AttackRange range = AttackRange.fromDistance(distance);
        return switch (range) {
            case CLOSE -> this.pickClose(random);
            case MID -> this.pickMid(random);
            case FAR -> null;
        };
    }

    @Nullable
    private MelkorAttack pickClose(RandomSource random) {
        ArrayList<String> pool = new ArrayList<String>();
        pool.add("jump_back");
        pool.add("jump_back");
        if (!"light".equals(this.previousAttackId)) {
            pool.add("light");
        }
        if (!"heavy".equals(this.previousAttackId)) {
            pool.add("heavy");
        }
        return this.pickFrom(pool, random);
    }

    @Nullable
    private MelkorAttack pickMid(RandomSource random) {
        MelkorAttack chosen;
        boolean lastWasSkip = this.previousAttackId != null && this.previousAttackId.startsWith("timeskip");
        boolean lastWasGael = "gael".equals(this.previousAttackId);
        boolean skip = lastWasSkip ? false : (lastWasGael ? true : random.nextBoolean());
        if (skip && (chosen = this.takeTimeSkip(random, this.boss.getTarget())) != null) {
            return chosen;
        }
        return this.pickFrom(List.of("gael"), random);
    }

    @Nullable
    private MelkorAttack pickFrom(List<String> ids, RandomSource random) {
        ArrayList<MelkorAttack> usable = new ArrayList<MelkorAttack>();
        for (String id : ids) {
            MelkorAttack attack = MelkorAttacks.byId(id);
            if (attack == null || this.cooldowns.containsKey(id) || !attack.phases().contains(this.boss.getPhase())) continue;
            usable.add(attack);
        }
        if (usable.isEmpty()) {
            return null;
        }
        return (MelkorAttack)usable.get(random.nextInt(usable.size()));
    }

    @Nullable
    public MelkorAttack rollFireCracks(RandomSource random, @Nullable LivingEntity target) {
        if (this.boss.getPhase() != 2 || target == null) {
            return null;
        }
        double distance = this.boss.distanceTo((Entity)target);
        if (distance < 10.0 || distance > 50.0) {
            return null;
        }
        if (this.cooldowns.containsKey("fire_cracks_backwards")) {
            return null;
        }
        if (random.nextDouble() >= 0.5) {
            return null;
        }
        return MelkorAttacks.byId("fire_cracks_backwards");
    }

    public void markUsed(MelkorAttack attack) {
        this.previousAttackId = attack.id();
        if (attack.cooldownSeconds() > 0.0) {
            this.cooldowns.put(attack.id(), (int)Math.round(attack.cooldownSeconds() * 20.0));
        }
    }

    @Nullable
    public MelkorAttack pickAfterJumpBack(RandomSource random) {
        List<String> pool = this.boss.getPhase() == 2 ? MelkorAttacks.JUMP_BACK_FOLLOW_UPS_PHASE_2 : MelkorAttacks.JUMP_BACK_FOLLOW_UPS;
        return MelkorAttacks.byId(pool.get(random.nextInt(pool.size())));
    }
}

