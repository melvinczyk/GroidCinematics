/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.exomech;

public enum WrathAttack {
    NONE(0, 0, "none"),
    AIMED_LASER_BURSTS(1, 144, "aimed_laser_bursts"),
    LARGE_TESLA_ORB_BLAST(1, 220, "large_tesla_orb_blast"),
    NUKE_AND_PLASMA(1, 156, "nuke_and_plasma"),
    KATANA_CYCLONE_DASHES(1, 202, "katana_cyclone_dashes"),
    BACKGROUND_CORE_LASERS(1, 288, "background_core_lasers"),
    PERPENDICULAR_BODY_LASERS(4, 208, "perpendicular_body_lasers"),
    CONTINUOUS_LASER_BARRAGE(4, 248, "continuous_laser_barrage"),
    MINE_BARRAGES(4, 240, "mine_barrages"),
    MISSILE_LUNGES(4, 308, "missile_lunges"),
    MISSILE_TAIL_SNAPS(4, 248, "missile_tail_snaps"),
    EXO_ENERGY_BLAST(4, 308, "exo_energy_blast"),
    FOCUSED_LASER_BURSTS(2, 224, "focused_laser_bursts"),
    LOOP_DASH_BOMBARDMENT(2, 272, "loop_dash_bombardment"),
    DASHES_AND_LASERS(2, 224, "dashes_and_lasers"),
    CLOSE_SHOTS(2, 260, "close_shots"),
    MACHINE_GUN_LASERS(2, 296, "machine_gun_lasers"),
    EXOTHERMAL_OVERLOAD(2, 318, "exothermal_overload"),
    ENTER_SECOND_PHASE(2, 56, "enter_second_phase"),
    PULSE_CANNON_CAGE(5, 260, "pulse_cannon_cage"),
    SUPERCHARGED_TURBODASHES(5, 312, "supercharged_turbodashes"),
    ELECTRIC_SUPERCHARGE(3, 356, "electric_supercharge"),
    PLASMA_CHASE_SEQUENCE(3, 272, "plasma_chase_sequence"),
    HOLOGRAPHIC_RUSH(6, 320, "holographic_rush"),
    EXOELECTRIC_PORTAL_DASHES(6, 350, "exoelectric_portal_dashes"),
    EXO_FLURRY(7, 300, "exo_flurry");

    public final int mask;
    public final int ticks;
    public final String key;

    private WrathAttack(int mask, int ticks, String key) {
        this.mask = mask;
        this.ticks = ticks;
        this.key = key;
    }

    public boolean combo() {
        return Integer.bitCount(this.mask) > 1;
    }

    public boolean katana() {
        return this == KATANA_CYCLONE_DASHES || this == EXO_FLURRY;
    }

    public static WrathAttack byId(int id) {
        return id >= 0 && id < WrathAttack.values().length ? WrathAttack.values()[id] : NONE;
    }
}

