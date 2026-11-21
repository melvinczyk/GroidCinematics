package com.groid.cinematics.added.soulslike.nightlord.attack;

import com.mojang.logging.LogUtils;
import com.groid.cinematics.added.soulslike.nightlord.attack.Attack;
import com.groid.cinematics.added.soulslike.nightlord.attack.DamageWindow;
import com.groid.cinematics.added.soulslike.nightlord.attack.NightLordAttacks;
import com.groid.cinematics.added.soulslike.nightlord.attack.SoundCue;
import com.groid.cinematics.added.soulslike.nightlord.attack.TimedAction;
import com.groid.cinematics.added.soulslike.nightlord.entity.AttackRange;
import com.groid.cinematics.added.soulslike.nightlord.entity.Moveset;
import com.groid.cinematics.added.soulslike.nightlord.sound.ModSounds;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;

public final class RosterValidator {
    private static final Logger LOG = LogUtils.getLogger();

    public static void validate() {
        ArrayList<String> problems = new ArrayList<String>();
        RosterValidator.checkCoverage(problems);
        RosterValidator.checkEventTiming(problems);
        RosterValidator.checkSounds(problems);
        RosterValidator.checkDuplicateIds(problems);
        if (problems.isEmpty()) {
            LOG.info("[NightLord] Roster check passed: {} attacks, no issues.", NightLordAttacks.ALL.size());
            return;
        }
        LOG.warn("[NightLord] Roster check found {} issue(s):", problems.size());
        for (String p : problems) {
            LOG.warn("[NightLord]   {}", p);
        }
    }

    private static void checkCoverage(List<String> problems) {
        for (Moveset moveset : Moveset.values()) {
            for (int phase = 1; phase <= 2; ++phase) {
                for (AttackRange range : AttackRange.values()) {
                    int p = phase;
                    long count = NightLordAttacks.ALL.stream().filter(a -> a.appliesTo(moveset, p, range, 1.0)).filter(a -> a.weight() > 0.0).count();
                    if (count != 0L) continue;
                    problems.add("no selectable attack for " + String.valueOf(moveset) + " / phase " + phase + " / " + String.valueOf(range) + " - the boss will have nothing to do at that distance");
                }
            }
        }
    }

    private static void checkEventTiming(List<String> problems) {
        for (Attack a : NightLordAttacks.ALL) {
            double limit = a.animationLength() + a.extraTailSeconds();
            for (DamageWindow w : a.damageWindows()) {
                if (!(w.endSeconds() > limit)) continue;
                problems.add(a.id() + ": damage window ends at " + w.endSeconds() + "s, past the " + limit + "s the attack lasts");
            }
            for (SoundCue c : a.soundCues()) {
                if (!(c.atSeconds() > limit)) continue;
                problems.add(a.id() + ": sound cue at " + c.atSeconds() + "s never fires (limit " + limit + "s)");
            }
            for (TimedAction t : a.timedActions()) {
                if (!(t.atSeconds() > limit)) continue;
                problems.add(a.id() + ": timed action at " + t.atSeconds() + "s never fires (limit " + limit + "s)");
            }
        }
    }

    private static void checkSounds(List<String> problems) {
        for (Attack a : NightLordAttacks.ALL) {
            if (a.triggerSound() != null && ModSounds.get(a.triggerSound()) == null) {
                problems.add(a.id() + ": trigger sound '" + a.triggerSound() + "' is not registered");
            }
            for (SoundCue c : a.soundCues()) {
                if (ModSounds.get(c.soundId()) != null) continue;
                problems.add(a.id() + ": sound '" + c.soundId() + "' is not registered");
            }
        }
    }

    private static void checkDuplicateIds(List<String> problems) {
        ArrayList<String> seen = new ArrayList<String>();
        for (Attack a : NightLordAttacks.ALL) {
            if (seen.contains(a.id())) {
                problems.add("duplicate attack id '" + a.id() + "'");
            }
            seen.add(a.id());
        }
    }

    private RosterValidator() {
    }
}

