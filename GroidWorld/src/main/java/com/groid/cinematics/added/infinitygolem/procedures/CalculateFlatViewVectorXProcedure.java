package com.groid.cinematics.added.infinitygolem.procedures;

public class CalculateFlatViewVectorXProcedure {
    public static double execute(double wantedYaw) {
        return Math.sin(wantedYaw * (-Math.PI / 180));
    }
}

