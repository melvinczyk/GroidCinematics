package com.groid.cinematics.added.infinitygolem.procedures;

public class CalculateVectorYProcedure {
    public static double execute(double x1, double y1, double z1) {
        double z2 = 0.0;
        double y2 = 0.0;
        double x2 = 0.0;
        return y1 / Math.sqrt(Math.pow(x1, 2.0) + Math.pow(y1, 2.0) + Math.pow(z1, 2.0));
    }
}

