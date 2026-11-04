package com.groid.cinematics.memory.delve;

/** What an elite does besides hit you (docs/delve/FIGHTS.md): each changes how the fight is fought. {@link Fight} runs them. */
public enum Trait {
    SHIELDING("Shielding", "Shields the foes around it."),
    SPLITTING("Splitting", "Splits in two when it dies."),
    SUMMONER("Summoner", "Calls more foes."),
    MOLTEN("Molten", "Leaves burning ground behind it."),
    BLINK("Blink", "Steps through the air to your back."),
    WARDING("Warding", "Cannot be hurt while another foe stands near it."),
    VORTEX("Vortex", "Drags you to it."),
    JAILER("Jailer", "Roots you where you stand."),
    MORTAR("Mortar", "Lobs blasts where you stand."),
    CHARGER("Charger", "Charges down a line it marks on the floor."),
    NOVA("Nova", "Sends out a ring: jump it."),
    REFLECTING("Reflecting", "Shimmers; blows struck then come back at half.");

    public final String label, desc;

    Trait(String label, String desc) {
        this.label = label;
        this.desc = desc;
    }
}
