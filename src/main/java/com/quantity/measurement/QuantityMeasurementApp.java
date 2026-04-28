package com.quantity.measurement;

public class QuantityMeasurementApp {

    enum LengthUnit {
        FEET(1.0),
        INCH(1.0 / 12.0),
        YARD(3.0),
        CM(0.0328084);

        private final double toFeet;

        LengthUnit(double toFeet) {
            this.toFeet = toFeet;
        }

        public double toFeet(double value) {
            return value * toFeet;
        }

        public double fromFeet(double feetValue) {
            return feetValue / toFeet;
        }
    }

    public static class QuantityLength {
        private final double value;
        private final LengthUnit unit;

        public QuantityLength(double value, LengthUnit unit) {
            if (!Double.isFinite(value) || unit == null) {
                throw new IllegalArgumentException("Invalid input");
            }
            this.value = value;
            this.unit = unit;
        }

        private double toBaseUnit() {
            return unit.toFeet(value);
        }

        public QuantityLength convertTo(LengthUnit targetUnit) {
            double base = toBaseUnit();
            return new QuantityLength(targetUnit.fromFeet(base), targetUnit);
        }

        public static double convert(double value, LengthUnit source, LengthUnit target) {
            if (!Double.isFinite(value) || source == null || target == null) {
                throw new IllegalArgumentException("Invalid input");
            }
            double base = source.toFeet(value);
            return target.fromFeet(base);
        }

        public QuantityLength add(QuantityLength other) {
            if (other == null) {
                throw new IllegalArgumentException("Null operand");
            }
            double sumBase = this.toBaseUnit() + other.toBaseUnit();
            double result = this.unit.fromFeet(sumBase);
            return new QuantityLength(result, this.unit);
        }

        public static QuantityLength add(QuantityLength a, QuantityLength b, LengthUnit targetUnit) {
            if (a == null || b == null || targetUnit == null) {
                throw new IllegalArgumentException("Invalid input");
            }
            double sumBase = a.toBaseUnit() + b.toBaseUnit();
            double result = targetUnit.fromFeet(sumBase);
            return new QuantityLength(result, targetUnit);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            QuantityLength other = (QuantityLength) obj;
            return Double.compare(this.toBaseUnit(), other.toBaseUnit()) == 0;
        }

        @Override
        public int hashCode() {
            return Double.hashCode(toBaseUnit());
        }

        @Override
        public String toString() {
            return value + " " + unit;
        }
    }

    public static void main(String[] args) {

        QuantityLength a = new QuantityLength(1.0, LengthUnit.FEET);
        QuantityLength b = new QuantityLength(12.0, LengthUnit.INCH);

        System.out.println(a.add(b)); // 2 FEET

        QuantityLength c = new QuantityLength(12.0, LengthUnit.INCH);
        QuantityLength d = new QuantityLength(1.0, LengthUnit.FEET);

        System.out.println(c.add(d)); // 24 INCH

        System.out.println(QuantityLength.add(a, b, LengthUnit.YARD)); // in yards
    }
}