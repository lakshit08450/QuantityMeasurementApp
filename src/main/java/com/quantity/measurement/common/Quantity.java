package com.quantity.measurement.common;

public class Quantity<U extends IMeasurable> {

    private final double value;
    private final U unit;

    public Quantity(double value, U unit) {
        if (!Double.isFinite(value) || unit == null)
            throw new IllegalArgumentException("Invalid input");
        this.value = value;
        this.unit = unit;
    }

    private double base() {
        return unit.convertToBaseUnit(value);
    }

    private double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    // 🔥 ENUM FOR OPERATIONS
    private enum ArithmeticOperation {
        ADD {
            double apply(double a, double b) { return a + b; }
        },
        SUBTRACT {
            double apply(double a, double b) { return a - b; }
        },
        DIVIDE {
            double apply(double a, double b) {
                if (b == 0.0) throw new ArithmeticException("Division by zero");
                return a / b;
            }
        };

        abstract double apply(double a, double b);
    }

    // 🔥 CENTRALIZED VALIDATION
    private void validate(Quantity<U> other, U targetUnit, boolean requireTarget) {
        if (other == null)
            throw new IllegalArgumentException("Operand cannot be null");

        if (this.unit.getClass() != other.unit.getClass())
            throw new IllegalArgumentException("Different measurement categories");

        if (!Double.isFinite(other.value))
            throw new IllegalArgumentException("Invalid numeric value");

        if (requireTarget && targetUnit == null)
            throw new IllegalArgumentException("Target unit required");
    }

    // 🔥 CORE HELPER (DRY)
    private double perform(Quantity<U> other, ArithmeticOperation op) {
        double a = this.base();
        double b = other.base();
        return op.apply(a, b);
    }

    // ===================== PUBLIC API =====================

    public Quantity<U> convertTo(U targetUnit) {
        double base = base();
        return new Quantity<>(round(targetUnit.convertFromBaseUnit(base)), targetUnit);
    }

    // 🔹 ADD
    public Quantity<U> add(Quantity<U> other) {
        validate(other, null, false);
        double result = perform(other, ArithmeticOperation.ADD);
        return new Quantity<>(round(unit.convertFromBaseUnit(result)), unit);
    }

    public Quantity<U> add(Quantity<U> other, U targetUnit) {
        validate(other, targetUnit, true);
        double result = perform(other, ArithmeticOperation.ADD);
        return new Quantity<>(round(targetUnit.convertFromBaseUnit(result)), targetUnit);
    }

    // 🔹 SUBTRACT
    public Quantity<U> subtract(Quantity<U> other) {
        validate(other, null, false);
        double result = perform(other, ArithmeticOperation.SUBTRACT);
        return new Quantity<>(round(unit.convertFromBaseUnit(result)), unit);
    }

    public Quantity<U> subtract(Quantity<U> other, U targetUnit) {
        validate(other, targetUnit, true);
        double result = perform(other, ArithmeticOperation.SUBTRACT);
        return new Quantity<>(round(targetUnit.convertFromBaseUnit(result)), targetUnit);
    }

    // 🔹 DIVIDE
    public double divide(Quantity<U> other) {
        validate(other, null, false);
        return perform(other, ArithmeticOperation.DIVIDE);
    }

    // ===================== OBJECT METHODS =====================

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