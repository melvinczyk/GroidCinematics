package com.groid.cinematics.added.soulslike.nightlord.attack;

import com.mojang.logging.LogUtils;
import com.groid.cinematics.added.soulslike.nightlord.attack.Attack;
import com.groid.cinematics.added.soulslike.nightlord.attack.NightLordAttacks;
import com.groid.cinematics.added.soulslike.nightlord.config.NightLordConfig;
import com.groid.cinematics.added.soulslike.nightlord.entity.AttackRange;
import com.groid.cinematics.added.soulslike.nightlord.entity.Moveset;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import org.slf4j.Logger;

public class CombatAttackEvaluator {
    private static final Logger LOG = LogUtils.getLogger();
    private static final int MAX_COMBO = 5;
    private static final float EARLY_RECOVERY_CHANCE = 0.33f;
    private static final int JUMP_BACKS_BEFORE_KAMEHAMEHA = 3;
    private static final int ATTACKS_BETWEEN_TELEPORTS = 5;
    private final Random random = new Random();
    private final Map<String, Integer> readyAtTick = new HashMap<String, Integer>();
    private final Map<String, Integer> lastUsedTick = new HashMap<String, Integer>();
    private String previousAttackId;
    private int comboCount;
    private int consecutiveJumpBacks;
    private int attacksSinceTeleport = 5;
    private Attack forcedNextAttack;
    private static final int PHASE_1_COMBO = 1;
    private static final float THRUST_AFTER_BACKFLIP_CHANCE = 1.0f;
    private static final float LEAP_AFTER_JUMP_BACK_CHANCE = 1.0f;
    private static final Set<String> FOLLOW_UPS_AFTER_JUMP_BACK = Set.of("soc_gael", "aw_gael", "aw_gael2", "soc_lightning_jump", "soc_lightning_catch");

    public boolean hasForcedAttack() {
        return this.forcedNextAttack != null;
    }

    public void clearForcedAttack() {
        this.forcedNextAttack = null;
    }

    public void forceNextAttack(Attack attack) {
        this.forcedNextAttack = attack;
    }

    public Attack pickAttack(Moveset moveset, int phase, AttackRange range, int nowTick, double healthFraction) {
        if (this.forcedNextAttack != null) {
            Attack forced = this.forcedNextAttack;
            this.forcedNextAttack = null;
            if (forced.id().endsWith("_teleport_in")) {
                LOG.debug("[NightLord] teleport_in used: {} (attacks since last teleport: {})", forced.id(), this.attacksSinceTeleport);
            }
            return forced;
        }
        if (moveset == Moveset.SOC && this.consecutiveJumpBacks >= 3) {
            return this.findById("soc_jump_back_kamehameha");
        }
        List<Attack> eligible = NightLordAttacks.ALL.stream().filter(a -> a.appliesTo(moveset, phase, range, healthFraction)).filter(a -> a.weight() > 0.0).toList();
        List<Attack> pool = eligible.stream().filter(a -> nowTick >= this.readyAtTick.getOrDefault(a.id(), Integer.MIN_VALUE)).filter(a -> !a.id().equals(this.previousAttackId)).toList();
        if (!pool.isEmpty()) {
            return this.weightedPick(pool);
        }
        List<Attack> fallback = eligible.stream().filter(a -> !a.id().equals(this.previousAttackId)).toList();
        if (fallback.isEmpty()) {
            fallback = eligible;
        }
        if (fallback.isEmpty()) {
            return null;
        }
        return fallback.stream().min(Comparator.comparingInt(a -> this.lastUsedTick.getOrDefault(a.id(), Integer.MIN_VALUE))).orElse(null);
    }

    private Attack weightedPick(List<Attack> pool) {
        double totalWeight = pool.stream().mapToDouble(Attack::weight).sum();
        double roll = this.random.nextDouble() * totalWeight;
        double cumulative = 0.0;
        for (Attack attack : pool) {
            if (!(roll <= (cumulative += attack.weight()))) continue;
            return attack;
        }
        return pool.get(pool.size() - 1);
    }

    public void forceRandomTeleportIn(Moveset moveset, int phase) {
        List<Attack> options = NightLordAttacks.ALL.stream().filter(a -> a.id().endsWith("_teleport_in")).filter(a -> a.movesets().contains(moveset) && a.phases().contains(phase)).toList();
        if (options.isEmpty()) {
            return;
        }
        Attack pick = options.get(this.random.nextInt(options.size()));
        LOG.debug("[NightLord] teleport_in queued: {} (picked from {})", pick.id(), options.size());
        this.forceNextAttack(pick);
    }

    public boolean shouldContinueCombo(int phase) {
        int limit = phase == 1 ? 1 : (Integer)NightLordConfig.ATTACKS_PER_COMBO.get();
        return this.comboCount < limit;
    }

    public void markUsed(Attack attack, int nowTick) {
        this.readyAtTick.put(attack.id(), nowTick + (int)Math.round(attack.cooldownSeconds() * 20.0));
        this.lastUsedTick.put(attack.id(), nowTick);
    }

    private void maybeChainThrust(Attack finished) {
        if (!finished.id().contains("backflip")) {
            return;
        }
        Attack thrust = this.findById("soc_thrust");
        if (thrust != null) {
            this.forceNextAttack(thrust);
        }
    }

    private void maybeChainLeap(Attack finished, Moveset moveset, int phase) {
        if (!finished.id().endsWith("jump_back")) {
            return;
        }
        if (this.random.nextFloat() >= 1.0f) {
            return;
        }
        List<Attack> leaps = NightLordAttacks.ALL.stream().filter(a -> FOLLOW_UPS_AFTER_JUMP_BACK.contains(a.id())).filter(a -> a.weight() > 0.0 && a.movesets().contains(moveset) && a.phases().contains(phase)).toList();
        if (!leaps.isEmpty()) {
            Attack pick = leaps.get(this.random.nextInt(leaps.size()));
            LOG.debug("[NightLord] queued after jump_back: {}", pick.id());
            this.forceNextAttack(pick);
        }
    }

    public boolean mayTeleportOut(Attack attack) {
        return attack.hasTeleportOut() && this.attacksSinceTeleport >= 5;
    }

    public void markTeleportUsed() {
        this.attacksSinceTeleport = 0;
    }

    public void onAttackFinished(Attack attack, Moveset moveset, int phase) {
        ++this.attacksSinceTeleport;
        this.maybeChainLeap(attack, moveset, phase);
        this.maybeChainThrust(attack);
        this.previousAttackId = attack.id();
        this.comboCount = this.random.nextFloat() < 0.33f ? (Integer)NightLordConfig.ATTACKS_PER_COMBO.get() : this.comboCount + 1;
        int n = this.consecutiveJumpBacks = attack.id().endsWith("jump_back") ? this.consecutiveJumpBacks + 1 : 0;
        if (attack.id().equals("soc_jump_back_kamehameha")) {
            this.consecutiveJumpBacks = 0;
        }
    }

    public void resetCombo() {
        this.comboCount = 0;
    }

    public int comboCount() {
        return this.comboCount;
    }

    private Attack findById(String id) {
        return NightLordAttacks.ALL.stream().filter(a -> a.id().equals(id)).findFirst().orElse(null);
    }
}

