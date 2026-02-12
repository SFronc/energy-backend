package com.sfronc.energybackend.service;

public final class MathUtil {
    private MathUtil() {}

    public static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}