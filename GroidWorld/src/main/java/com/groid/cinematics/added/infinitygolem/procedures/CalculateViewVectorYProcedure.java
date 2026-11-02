package com.groid.cinematics.added.infinitygolem.procedures;

public class CalculateViewVectorYProcedure {
    public static double execute(double wantedPitch, double wantedYaw) {
        double f = 0.0;
        double f1 = 0.0;
        double f2 = 0.0;
        double f3 = 0.0;
        double f4 = 0.0;
        double f5 = 0.0;
        f = wantedPitch * (Math.PI / 180);
        f1 = wantedYaw * (-Math.PI / 180);
        f2 = Math.cos(f1);
        f3 = Math.sin(f1);
        f4 = Math.cos(f);
        f5 = Math.sin(f);
        return f5 * -1.0;
    }
}

