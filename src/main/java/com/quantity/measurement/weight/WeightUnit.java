package com.quantity.measurement.weight;

public enum WeightUnit {

    KILOGRAM(1.0),
    GRAM(0.001),
    POUND(0.453592);

    private final double toKgFactor;

    WeightUnit(double toKgFactor) {
        this.toKgFactor = toKgFactor;
    }

    public double convertToBase(double value) {
        return value * toKgFactor;
    }

    public double convertFromBase(double base) {
        return base / toKgFactor;
    }
}