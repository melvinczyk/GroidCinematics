package com.groid.cinematics.memory.delve;

/** What a fight room asks of you (docs/delve/FIGHTS.md); shown on its door. {@link Fight} runs it. */
public enum Goal {
    /** Waves, each overlapping the last: kill them all. */
    PURGE("Purge", "Kill them all."),
    /** Cursed nests keep making foes until they are struck apart; what they made dies with the last. */
    NEST("Spawner nest", "Strike the nests apart; what they made dies with them."),
    /** One marked foe whose escort keeps coming while it lives; its death ends the fight. */
    HUNT("Champion hunt", "Kill the marked one; its escort falls with it."),
    /** Rounds, each harder: claim the spoils after any of them, or fight on for more. */
    TRIAL("Arena trial", "Up to three rounds. Claim after any, or fight on for more.");

    public final String label, desc;

    Goal(String label, String desc) {
        this.label = label;
        this.desc = desc;
    }
}
