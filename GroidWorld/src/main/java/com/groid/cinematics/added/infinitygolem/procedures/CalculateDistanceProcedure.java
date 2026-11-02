package com.groid.cinematics.added.infinitygolem.procedures;

public class CalculateDistanceProcedure {
    public static double execute(double x0, double x1, double y0, double y1, double z0, double z1) {
        double z2 = 0.0;
        double y2 = 0.0;
        double x2 = 0.0;
        x2 = x0 - x1;
        y2 = y0 - y1;
        z2 = z0 - z1;
        return Math.sqrt(Math.pow(x2, 2.0) + Math.pow(y2, 2.0) + Math.pow(z2, 2.0));
    }
}

