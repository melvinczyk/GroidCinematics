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
    TRIAL("Arena trial", "Up to three rounds. Claim after any, or fight on for more."),
    /** Survive until the time is up; what is left then crumbles. */
    HOLD("Hold", "Survive until the time is up."),
    /** Charge every circle by standing in it while foes press in. */
    RITUAL("Ritual", "Stand in each circle until it is charged."),
    /** Keep a pylon standing until the time is up; if it falls the fight goes on and the room pays nothing. */
    WARD("Ward", "Keep the pylon standing until the time is up."),
    /** A boss: its rule and phases on top of its own fight (never chosen for a room by {@link Plan}). */
    BOSS("Boss", "The end of the road.");

    public final String label, desc;

    Goal(String label, String desc) {
        this.label = label;
        this.desc = desc;
    }
}
