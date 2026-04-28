package com.quantity.measurement.common;

public class Quantity<U extends IMeasurable> {

    private final double value;
    private final U unit;

    public Quantity(double value, U unit) {
        if (!Double.isFinite(value) || unit == null)
            throw new IllegalArgumentException();
        this.value = value;
        this.unit = unit;
    }

    private double base() {
        return unit.convertToBaseUnit(value);
    }

    private double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    public Quantity<U> convertTo(U targetUnit) {
        double base = base();
        return new Quantity<>(round(targetUnit.convertFromBaseUnit(base)), targetUnit);
    }

    public Quantity<U> add(Quantity<U> other, U targetUnit) {
        double sum = this.base() + other.base();
        return new Quantity<>(round(targetUnit.convertFromBaseUnit(sum)), targetUnit);
    }

    // 🔥 SUBTRACTION
    public Quantity<U> subtract(Quantity<U> other) {
        if (other == null) throw new IllegalArgumentException();
        if (this.unit.getClass() != other.unit.getClass())
            throw new IllegalArgumentException();

        double result = unit.convertFromBaseUnit(this.base() - other.base());
        return new Quantity<>(round(result), unit);
    }

    public Quantity<U> subtract(Quantity<U> other, U targetUnit) {
        if (other == null || targetUnit == null) throw new IllegalArgumentException();
        if (this.unit.getClass() != other.unit.getClass())
            throw new IllegalArgumentException();

        double result = targetUnit.convertFromBaseUnit(this.base() - other.base());
        return new Quantity<>(round(result), targetUnit);
    }

    // 🔥 DIVISION
    public double divide(Quantity<U> other) {
        if (other == null) throw new IllegalArgumentException();
        if (this.unit.getClass() != other.unit.getClass())
            throw new IllegalArgumentException();

        double divisor = other.base();
        if (divisor == 0.0) throw new ArithmeticException();

        return this.base() / divisor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Quantity<?> q = (Quantity<?>) o;

        if (this.unit.getClass() != q.unit.getClass()) return false;

        return Double.compare(this.base(), q.base()) == 0;
    }

    @Override
    public int hashCode() {
        return Double.hashCode(base());
    }

    @Override
    public String toString() {
        return "Quantity(" + value + ", " + unit.getUnitName() + ")";
    }
}