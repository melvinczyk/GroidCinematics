package com.groid.cinematics.added.infinitygolem.procedures;

public class CalculateFlatViewVectorZProcedure {
    public static double execute(double wantedYaw) {
        return Math.cos(wantedYaw * (Math.PI / 180));
    }
}

